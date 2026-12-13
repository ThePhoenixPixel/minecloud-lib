package de.thephoenixpixel.minecloud.types;

import com.google.gson.annotations.SerializedName;

import java.util.UUID;


public record CloudPlayer (
    @SerializedName("uuid")
    UUID uuid,

    @SerializedName("name")
    String name

) {}
