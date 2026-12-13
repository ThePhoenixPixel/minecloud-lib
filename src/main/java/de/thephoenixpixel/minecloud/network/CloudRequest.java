package de.thephoenixpixel.minecloud.network;

import java.lang.reflect.Type;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import com.google.gson.reflect.TypeToken;
import de.thephoenixpixel.minecloud.Cloud;
import de.thephoenixpixel.minecloud.types.CloudPlayer;
import de.thephoenixpixel.minecloud.types.ServiceInfo;
import de.thephoenixpixel.minecloud.network.dtos.OutgoingMessageType;
import de.thephoenixpixel.minecloud.network.dtos.PlayerActionRequest;
import de.thephoenixpixel.minecloud.types.PlayerAction;

public class CloudRequest {

    private final Cloud cloud;
    private final CloudConnection connection;
    private final Gson gson = new Gson();

    public CloudRequest(Cloud cloud, CloudConnection connection) {
        this.cloud = cloud;
        this.connection = connection;
    }

    /**
     * Informiert die Cloud,
     * dass der Service beendet wurde.
     */
    public void shutdown() {
        JsonObject data = new JsonObject();
        connection.sendMessage(OutgoingMessageType.Shutdown, data);
    }

    /**
     * Informiert die Cloud,
     * dass der Service bereit ist.
     */
    public void sendServiceOnline() {
        JsonObject data = new JsonObject();

        this.connection.sendMessage(OutgoingMessageType.ServiceOnline, data);
    }

    /**
     * Fordert von der Cloud
     * Online Backend Server an.
     * <p>
     */
    public CompletableFuture<List<ServiceInfo>> getOnlineBackendServer() {
        JsonObject data = new JsonObject();

        return connection.request(OutgoingMessageType.GetOnlineBackendServices, data).thenApply(response -> {
            if (response == null || !response.isJsonArray()) {
                throw new IllegalStateException("Expected backend server array from MineCloud Node");
            }

            Type type = new TypeToken<List<ServiceInfo>>() {
            }.getType();

            return gson.fromJson(response, type);
        });
    }

    public CompletableFuture<ServiceInfo> findServerForPlayer(CloudPlayer player) {
        PlayerActionRequest request = new PlayerActionRequest(PlayerAction.Join, cloud.getServiceConfig().getServiceInfo(), player);

        JsonObject data = gson.toJsonTree(request).getAsJsonObject();

        return connection.request(OutgoingMessageType.PlayerAction, data).thenApply(response -> {
            if (response == null || !response.isJsonObject()) {
                throw new IllegalStateException("Expected ServiceInfo from MineCloud Node");
            }

            return gson.fromJson(response, ServiceInfo.class);
        });
    }

    /**
     * Spieleraktion an Cloud senden
     */
    public void sendPlayerAction(PlayerAction action, CloudPlayer player) {
        PlayerActionRequest request = new PlayerActionRequest(action, cloud.getServiceConfig().getServiceInfo(), player);

        JsonObject data = gson.toJsonTree(request).getAsJsonObject();

        connection.sendMessage(OutgoingMessageType.PlayerAction, data);
    }

}