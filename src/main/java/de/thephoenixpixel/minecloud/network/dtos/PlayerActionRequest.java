package de.thephoenixpixel.minecloud.network.dtos;

import com.google.gson.annotations.SerializedName;
import de.thephoenixpixel.minecloud.types.CloudPlayer;
import de.thephoenixpixel.minecloud.types.ServiceInfo;
import de.thephoenixpixel.minecloud.types.PlayerAction;

import java.util.UUID;

public record PlayerActionRequest(
        @SerializedName("action")
        PlayerAction action,

        @SerializedName("service_uuid")
        UUID serviceUuid,

        @SerializedName("service_name")
        String serviceName,

        @SerializedName("player_uuid")
        UUID playerUuid,

        @SerializedName("player_name")
        String playerName
) {

    public PlayerActionRequest(PlayerAction action, ServiceInfo service, CloudPlayer player) {
        this(action, service.id(), service.name(), player.uuid(), player.name());
    }
}