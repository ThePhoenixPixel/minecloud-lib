package de.thephoenixpixel.minecloud.types;

import com.google.gson.annotations.SerializedName;


public enum ServiceStatus {
    @SerializedName("failed")
    Failed,

    @SerializedName("starting")
    Starting,

    @SerializedName("running")
    Running,

    @SerializedName("stopping")
    Stopping,

    @SerializedName("stopped")
    Stopped;

}
