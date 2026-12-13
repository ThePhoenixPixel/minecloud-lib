package de.thephoenixpixel.minecloud.types;

import com.google.gson.annotations.SerializedName;


public enum Installer {
    @SerializedName("install_all")
    InstallAll,

    @SerializedName("install_all_desc")
    InstallAllDesc,

    @SerializedName("install_random")
    InstallRandom,

    @SerializedName("install_random_with_priority")
    InstallRandomWithPriority,
}
