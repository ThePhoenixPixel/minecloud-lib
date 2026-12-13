package de.thephoenixpixel.minecloud.network.dtos;

import com.google.gson.annotations.SerializedName;


public enum IncomingMessageType {
    @SerializedName("error")
    Error,

    @SerializedName("response")
    Response,

    @SerializedName("response_null")
    ResponseNull,

    @SerializedName("shutdown")
    Shutdown,

    @SerializedName("register_server")
    AddServer,

    @SerializedName("remove_server")
    RemoveServer,

    @SerializedName("connect_player_to_server")
    ConnectPlayerToServer
}
