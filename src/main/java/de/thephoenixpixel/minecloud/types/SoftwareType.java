package de.thephoenixpixel.minecloud.types;

import com.google.gson.annotations.SerializedName;

public enum SoftwareType {
    @SerializedName("proxy")
    Proxy,

    @SerializedName("backend")
    Backend,
}
