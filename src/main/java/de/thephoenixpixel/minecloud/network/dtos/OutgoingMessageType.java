package de.thephoenixpixel.minecloud.network.dtos;

import com.google.gson.annotations.SerializedName;

public enum OutgoingMessageType {
    @SerializedName("auth")
    Auth,

    @SerializedName("get_online_backend_service")
    GetOnlineBackendServices,

    @SerializedName("service_notify_online")
    ServiceOnline,

    @SerializedName("shutdown")
    Shutdown,

    @SerializedName("player_action")
    PlayerAction
}
