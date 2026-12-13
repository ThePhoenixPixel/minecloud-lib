package de.thephoenixpixel.minecloud.config;

import com.google.gson.annotations.SerializedName;
import de.thephoenixpixel.minecloud.types.Software;

public record ServiceConfigSub(
        @SerializedName("software")
        Software software

) {}
