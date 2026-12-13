package de.thephoenixpixel.minecloud.types;

import com.google.gson.annotations.SerializedName;


public enum PlayerAction {
    @SerializedName("join")
    Join,

    @SerializedName("leave")
    Leave,

    @SerializedName("switch_server")
    SwitchServer,
}
