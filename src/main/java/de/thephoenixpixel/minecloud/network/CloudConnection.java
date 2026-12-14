package de.thephoenixpixel.minecloud.network;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;

import java.net.URISyntaxException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import de.thephoenixpixel.minecloud.Cloud;
import de.thephoenixpixel.minecloud.network.dtos.IncomingMessage;
import de.thephoenixpixel.minecloud.network.dtos.OutgoingMessage;
import de.thephoenixpixel.minecloud.network.dtos.OutgoingMessageType;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

public class CloudConnection extends WebSocketClient {

    private static final long RECONNECT_DELAY_SECONDS = 5;

    private final Cloud cloud;
    private final Gson gson = new Gson();
    private final CloudHandler cloudHandler;

    private final Map<UUID, CompletableFuture<JsonElement>> requests = new ConcurrentHashMap<>();

    private final CompletableFuture<Boolean> connectionFuture = new CompletableFuture<>();

    private final ScheduledExecutorService reconnectExecutor = Executors.newSingleThreadScheduledExecutor(runnable -> {
        Thread thread = new Thread(runnable, "MineCloud-Reconnect");
        thread.setDaemon(true);
        return thread;
    });

    private volatile boolean authenticated = false;
    private volatile boolean reconnectScheduled = false;
    private volatile boolean shuttingDown = false;

    private int reconnectAttempts = 0;

    public CloudConnection(Cloud cloud) throws URISyntaxException {
        super(cloud.getServiceConfig().getCloudListenerURI());

        this.cloud = cloud;
        this.cloudHandler = new CloudHandler(cloud);
    }

    @Override
    public void onOpen(ServerHandshake handshake) {
        cloud.getCloudLogger().info("[Cloud] Connected");

        authenticated = false;
        reconnectAttempts = 0;

        authenticate();
    }

    @Override
    public void onClose(int code, String reason, boolean remote) {
        authenticated = false;

        cloud.getCloudLogger().warning("[Cloud] Disconnected: " + reason);

        RuntimeException exception = new RuntimeException("Cloud connection closed: " + reason);

        /*
         * Alle noch offenen Requests können nicht mehr beantwortet werden.
         */
        requests.forEach((id, future) -> future.completeExceptionally(exception));

        requests.clear();

        /*
         * Nur der initiale Verbindungsaufbau darf hier
         * endgültig fehlschlagen.
         *
         * Danach übernimmt der Reconnect.
         */
        if (!connectionFuture.isDone()) {
            connectionFuture.completeExceptionally(exception);
        }

        if (!shuttingDown) {
            scheduleReconnect();
        }
    }

    @Override
    public void onError(Exception ex) {
        cloud.getCloudLogger().error("[Cloud] Connection error: " + ex.getMessage());
    }

    @Override
    public void onMessage(String message) {
        cloud.getCloudLogger().info("[Cloud] <- " + message);

        IncomingMessage msg;

        try {
            msg = gson.fromJson(message, IncomingMessage.class);
        } catch (JsonSyntaxException e) {
            cloud.getCloudLogger().error("[Cloud] Can't parse message from Node: " + message + " Error: " + e.getMessage());
            return;
        }

        if (msg == null) {
            cloud.getCloudLogger().error("[Cloud] Received empty message from Node");
            return;
        }

        /*
         * Response auf einen Request.
         */
        if (msg.requestId() != null) {
            CompletableFuture<JsonElement> future = requests.remove(msg.requestId());

            if (future != null) {

                if (msg.success()) {
                    future.complete(msg.data());
                } else {
                    String errorMessage = msg.error() != null ? msg.error() : "Unknown error from MineCloud Node";

                    future.completeExceptionally(new RuntimeException(errorMessage));
                }

                return;
            }
        }

        /*
         * Nachrichten ohne offenen Request werden
         * an den Handler weitergegeben.
         */
        switch (msg.type()) {
            case Shutdown -> cloudHandler.handleShutdown(msg);

            case ConnectPlayerToServer -> cloudHandler.handleConnectPlayerToServer(msg);

            case AddServer -> cloudHandler.handleRegisterNewServer(msg);

            case RemoveServer -> cloudHandler.handleRemoveServer(msg);
        }
    }

    public CompletableFuture<Boolean> awaitConnection() {
        return connectionFuture;
    }

    private void authenticate() {
        JsonObject data = new JsonObject();

        request(OutgoingMessageType.Auth, data).thenAccept(response -> {

            authenticated = true;
            reconnectAttempts = 0;

            cloud.getCloudLogger().info("[Cloud] Service authenticated");

            /*
             * Initiale Verbindung erfolgreich.
             */
            if (!connectionFuture.isDone()) {
                connectionFuture.complete(true);
            }

            /*
             * Nach jedem erfolgreichen Connect/
             * Reconnect dem Node erneut mitteilen,
             * dass der Service online ist.
             */
            this.cloud.getRequests().sendServiceOnline();

            cloud.getCloudLogger().info("[Cloud] Service online status sent");
        }).exceptionally(error -> {

            authenticated = false;

            cloud.getCloudLogger().error("[Cloud] Authentication failed: " + error.getMessage());

            /*
             * Initialen Start nicht blockieren.
             * Der Reconnect übernimmt.
             */
            if (!connectionFuture.isDone()) {
                connectionFuture.completeExceptionally(error);
            }

            if (!shuttingDown) {
                scheduleReconnect();
            }

            /*
             * Verbindung nach fehlgeschlagener
             * Authentifizierung schließen.
             */
            try {
                close();
            } catch (Exception ignored) {
            }

            return null;
        });
    }

    private synchronized void scheduleReconnect() {
        if (shuttingDown) {
            return;
        }

        if (authenticated) {
            return;
        }

        if (reconnectScheduled) {
            return;
        }

        reconnectScheduled = true;

        reconnectAttempts++;

        /*
         * Einfacher Backoff:
         *
         * Versuch 1 -> 5 Sekunden
         * Versuch 2 -> 10 Sekunden
         * Versuch 3 -> 15 Sekunden
         * ...
         *
         * maximal 30 Sekunden.
         */
        long delay = Math.min(RECONNECT_DELAY_SECONDS * reconnectAttempts, 30);

        cloud.getCloudLogger().info("[Cloud] Reconnect scheduled in " + delay + " seconds");

        reconnectExecutor.schedule(() -> {

            reconnectScheduled = false;

            if (shuttingDown || authenticated) {
                return;
            }

            try {
                cloud.getCloudLogger().info("[Cloud] Trying to reconnect...");

                reconnect();

            } catch (Exception e) {
                cloud.getCloudLogger().error("[Cloud] Reconnect failed: " + e.getMessage());

                scheduleReconnect();
            }

        }, delay, TimeUnit.SECONDS);
    }

    public void sendMessage(OutgoingMessageType type, JsonObject data) {
        if (!isOpen()) {
            cloud.getCloudLogger().warning("[Cloud] Can't send message '" + type + "': connection is not open");
            return;
        }

        try {
            OutgoingMessage msg = new OutgoingMessage(null, type, cloud.getServiceConfig().id(), data);

            send(gson.toJson(msg));

        } catch (Exception e) {
            cloud.getCloudLogger().error("[Cloud] Could not send message '" + type + "': " + e.getMessage());
        }
    }

    public CompletableFuture<JsonElement> request(OutgoingMessageType type, JsonObject data) {
        CompletableFuture<JsonElement> future = new CompletableFuture<>();

        if (!isOpen()) {
            future.completeExceptionally(new IllegalStateException("Cloud connection is not open"));

            return future;
        }

        UUID requestId = UUID.randomUUID();

        requests.put(requestId, future);
        future.orTimeout(5, TimeUnit.SECONDS).whenComplete((r, e) -> requests.remove(requestId));

        try {
            OutgoingMessage msg = new OutgoingMessage(requestId, type, cloud.getServiceConfig().id(), data);

            send(gson.toJson(msg));

        } catch (Exception e) {
            requests.remove(requestId);
            future.completeExceptionally(e);
        }

        return future;
    }



    public void sendServiceShutdown() {
        JsonObject data = new JsonObject();

        sendMessage(OutgoingMessageType.Shutdown, data);
    }

    /**
     * Wird beim endgültigen Shutdown von MineCloud aufgerufen.
     * <p>
     * Verhindert, dass nach dem Shutdown ein Reconnect
     * gestartet wird.
     */
    public void shutdownConnection() {
        shuttingDown = true;
        authenticated = false;

        reconnectExecutor.shutdownNow();

        RuntimeException exception = new RuntimeException("Cloud connection shutting down");

        requests.forEach((id, future) -> future.completeExceptionally(exception));

        requests.clear();

        try {
            close();
        } catch (Exception ignored) {
        }
    }

    public boolean isAuthenticated() {
        return authenticated;
    }
}