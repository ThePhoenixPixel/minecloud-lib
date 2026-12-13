package de.thephoenixpixel.minecloud.config;

import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;
import java.util.UUID;

import de.thephoenixpixel.minecloud.Cloud;
import de.thephoenixpixel.minecloud.types.*;
import de.thephoenixpixel.minecloud.types.ServiceInfo;
import de.thephoenixpixel.minecloud.types.Address;


public record ServiceConfig (
    @SerializedName("id")
    UUID id,

    @SerializedName("name")
    String name,

    @SerializedName("status")
    ServiceStatus status,

    @SerializedName("cloud_listener")
    Address cloudListener,

    @SerializedName("server_listener")
    Address serverListener,

    @SerializedName("join_permission")
    String joinPermission,

    @SerializedName("config")
    ServiceConfigSub config

) {
    public static Optional<ServiceConfig> load(Cloud cloud) {
        File file = new File(".minecloud/service_config.json");

        if (!file.exists()) {
            cloud.getCloudLogger().error("Service Config not found: " + file.getAbsolutePath());
            return Optional.empty();
        }

        try (FileReader reader = new FileReader(file)) {

            ServiceConfig config = new Gson().fromJson(reader, ServiceConfig.class);

            if (config == null) {
                cloud.getCloudLogger().error("Service Config is empty");
                return Optional.empty();
            }

            return Optional.of(config);

        } catch (IOException | RuntimeException e) {
            cloud.getCloudLogger().error("Could not load Service Config: " + e.getMessage());
            return Optional.empty();
        }
    }

    public URI getCloudListenerURI() throws URISyntaxException {
        return new URI("ws://" + this.cloudListener.toString() + "/internal");
    }

    public ServiceInfo getServiceInfo() {
        return new ServiceInfo(id, name, serverListener, joinPermission);
    }
}