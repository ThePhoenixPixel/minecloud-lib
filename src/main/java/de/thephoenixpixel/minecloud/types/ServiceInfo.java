package de.thephoenixpixel.minecloud.types;

import com.google.gson.annotations.SerializedName;

import java.util.UUID;

public record ServiceInfo (
        @SerializedName("id")
        UUID id,

        @SerializedName("name")
        String name,

        @SerializedName("address")
        Address address,

        @SerializedName("join_permission")
        String joinPermission
){}
