package de.thephoenixpixel.minecloud.network.dtos;

import com.google.gson.JsonElement;
import com.google.gson.annotations.SerializedName;

import java.util.UUID;


public record IncomingMessage (
        @SerializedName("request_id")
        UUID requestId,

        @SerializedName("type")
        IncomingMessageType type,

        @SerializedName("success")
        boolean success,

        @SerializedName("data")
        JsonElement data,

        @SerializedName("error")
        String error
) {}