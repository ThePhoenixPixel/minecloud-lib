package de.thephoenixpixel.minecloud.network.dtos;

import com.google.gson.JsonObject;
import com.google.gson.annotations.SerializedName;

import java.util.UUID;


public record OutgoingMessage (
        @SerializedName("request_id")
        UUID requestId,

        @SerializedName("type")
        OutgoingMessageType type,

        @SerializedName("service_id")
        UUID serviceId,

        @SerializedName("data")
        JsonObject data
) {}