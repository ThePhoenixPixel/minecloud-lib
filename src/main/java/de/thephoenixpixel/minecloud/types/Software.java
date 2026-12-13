package de.thephoenixpixel.minecloud.types;

import com.google.gson.annotations.SerializedName;


public record Software (
        @SerializedName("typ")
        SoftwareType typ,

        @SerializedName("name")
        String name,

        @SerializedName("version")
        String version

){}
