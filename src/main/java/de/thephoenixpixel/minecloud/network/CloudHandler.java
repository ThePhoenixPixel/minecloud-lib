package de.thephoenixpixel.minecloud.network;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;

import de.thephoenixpixel.minecloud.Cloud;
import de.thephoenixpixel.minecloud.types.CloudPlayer;
import de.thephoenixpixel.minecloud.types.ServiceInfo;
import de.thephoenixpixel.minecloud.network.dtos.IncomingMessage;

import java.util.UUID;


public class CloudHandler {

    private final Cloud cloud;
    private final Gson gson = new Gson();

    public CloudHandler(Cloud cloud) {
        this.cloud = cloud;
    }

    protected void handleConnectPlayerToServer(IncomingMessage msg) {
        if (msg.data() == null || !msg.data().isJsonObject()) {
            cloud.getCloudLogger().warning("[Cloud] Invalid ConnectPlayerToServer data");
            return;
        }

        JsonObject data = msg.data().getAsJsonObject();

        if (!data.has("player_uuid") || !data.has("player_name") || !data.has("service_uuid")) {

            cloud.getCloudLogger().warning("[Cloud] ConnectPlayerToServer message is missing required data");
            return;
        }

        try {
            UUID playerUuid = UUID.fromString(data.get("player_uuid").getAsString());
            String playerName = data.get("player_name").getAsString();
            UUID serviceUuid = UUID.fromString(data.get("service_uuid").getAsString());
            CloudPlayer player = new CloudPlayer(playerUuid, playerName);
            ServiceInfo service = null;

            for (ServiceInfo registeredService : cloud.getServiceList()) {
                if (registeredService.id().equals(serviceUuid)) {
                    service = registeredService;
                    break;
                }
            }

            if (service == null) {
                cloud.getCloudLogger().warning("[Cloud] Can't find target server: " + serviceUuid);
                return;
            }

            cloud.getCloudLogger().info("[Cloud] Switching player '" + playerName + "' to server '" + service.name() + "'");

            cloud.getProxyAdapter().sendPlayerToServer(player, service);

        } catch (IllegalArgumentException e) {
            cloud.getCloudLogger().error("[Cloud] Invalid ConnectPlayerToServer data: " + e.getMessage());
        }
    }

    protected void handleShutdown(IncomingMessage msg) {
        if (msg.data() == null || !msg.data().isJsonObject()) {
            cloud.getCloudLogger().warning("[Cloud] Invalid shutdown message data");
            return;
        }

        JsonObject data = msg.data().getAsJsonObject();
        String reason = data.has("msg") ? data.get("msg").getAsString() : "Shutdown";
        cloud.getCloudLogger().info("[Cloud] Shutdown request: " + reason);
        cloud.shutdown(reason);
    }

    protected void handleRegisterNewServer(IncomingMessage msg) {
        if (msg.data() == null || !msg.data().isJsonObject()) {
            cloud.getCloudLogger().warning("[Cloud] Invalid register_server data");
            return;
        }

        try {
            ServiceInfo serviceInfo = gson.fromJson(msg.data(), ServiceInfo.class);

            if (serviceInfo == null) {
                cloud.getCloudLogger().error("[Cloud] register_server returned empty data");
                return;
            }

            cloud.addServer(serviceInfo);

        } catch (JsonSyntaxException e) {
            cloud.getCloudLogger().error("[Cloud] Can't parse register_server data: " + e.getMessage());
        }
    }

    protected void handleRemoveServer(IncomingMessage msg) {
        if (msg.data() == null || !msg.data().isJsonObject()) {
            cloud.getCloudLogger().warning("[Cloud] Invalid remove_server data");
            return;
        }

        try {
            ServiceInfo serviceInfo = gson.fromJson(msg.data(), ServiceInfo.class);

            if (serviceInfo == null) {
                cloud.getCloudLogger().error("[Cloud] remove_server returned empty data");
                return;
            }

            cloud.removeServer(serviceInfo);

        } catch (JsonSyntaxException e) {
            cloud.getCloudLogger().error("[Cloud] Can't parse remove_server data: " + e.getMessage());
        }
    }

}
