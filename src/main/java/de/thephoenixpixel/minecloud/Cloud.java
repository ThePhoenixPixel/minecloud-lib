package de.thephoenixpixel.minecloud;

import de.thephoenixpixel.minecloud.adapter.Adapter;
import de.thephoenixpixel.minecloud.adapter.ProxyAdapter;
import de.thephoenixpixel.minecloud.config.ServiceConfig;
import de.thephoenixpixel.minecloud.types.ServiceInfo;
import de.thephoenixpixel.minecloud.event.Events;
import de.thephoenixpixel.minecloud.network.CloudConnection;
import de.thephoenixpixel.minecloud.network.CloudRequest;
import de.thephoenixpixel.minecloud.types.SoftwareType;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


public class Cloud {

    private final Adapter adapter;
    private ProxyAdapter proxyAdapter;

    private CloudLogger cloudLogger;
    private CloudConnection cloudConnection;
    private ServiceConfig serviceConfig;
    private Events events;
    private CloudRequest requests;

    private List<ServiceInfo> serviceList;

    private volatile boolean isShuttingDown = false;


    public Cloud(Adapter adapter) {
        this.adapter = adapter;
    }

    public boolean start() {
        try {
            Path servicepath = Path.of("").toAbsolutePath().resolve(".minecloud");
            this.cloudLogger = new CloudLogger(this.adapter, servicepath);
        } catch (IOException e) {
            System.out.println("[ERROR]! Cant create CloudLogger");
            return false;
        }

        cloudLogger.info("Start MineCloud Plugin");

        this.serviceList = new ArrayList<>();
        this.events = new Events(this);

        Optional<ServiceConfig> config = ServiceConfig.load(this);
        if (config.isEmpty()) {
            cloudLogger.error("ServiceConfig are empty!");
            return false;
        }
        this.serviceConfig = config.get();

        try {
            this.cloudConnection = new CloudConnection(this);
            this.requests = new CloudRequest(this, this.cloudConnection);
        } catch (URISyntaxException e) {
            this.cloudLogger.error("Cant get the WS URL \n" + e.getMessage());
            return false;
        }

        cloudConnection.connect();
        cloudConnection.awaitConnection().thenAccept(connected -> {

            if (!connected) {
                cloudLogger.error("Could not authenticate with MineCloud Node");
                return;
            }

            cloudLogger.info("Successfully connected to MineCloud Node");

            if (serviceConfig.config().software().typ() == SoftwareType.Proxy) {
                requests.getOnlineBackendServer().thenAccept(servers -> {

                    for (ServiceInfo server : servers) {
                        addServer(server);
                    }

                    this.cloudLogger.info("Received " + servers.size() + " backend servers");

                }).exceptionally(error -> {
                    this.cloudLogger.error("Could not get backend servers: " + error.getMessage());
                    return null;
                });
            }
        }).exceptionally(error -> {
            cloudLogger.error("Connection to MineCloud Node failed: " + error.getMessage());

            return null;
        });

        return true;
    }

    public ServiceConfig getServiceConfig() {
        return this.serviceConfig;
    }

    public synchronized void shutdown(String msg) {
        if (isShuttingDown) return;
        isShuttingDown = true;

        this.cloudLogger.info("Goodbye");
        this.cloudConnection.sendServiceShutdown();
        this.cloudConnection.shutdownConnection();

        adapter.shutdown(msg);
    }

    public Adapter getAdapter() {
        return this.adapter;
    }

    public ProxyAdapter getProxyAdapter() {
        return this.proxyAdapter;
    }

    public void addServer(ServiceInfo server) {
        serviceList.removeIf(existing -> existing.id().equals(server.id()));

        serviceList.add(server);

        if (proxyAdapter != null) {
            proxyAdapter.addServer(server);
        }

        this.cloudLogger.info("New Server Registered: " + server.name());
    }

    public void removeServer(ServiceInfo serviceInfo) {
        serviceList.removeIf(server -> server.id().equals(serviceInfo.id()));

        if (proxyAdapter != null) {
            proxyAdapter.removeServer(serviceInfo.name());
        }

        this.cloudLogger.info("Server '" + serviceInfo.name() + "' unregistered");
    }

    public List<ServiceInfo> getServiceList() {
        return this.serviceList;
    }

    public void setProxyAdapter(ProxyAdapter registerServerAdapter) {
        this.proxyAdapter = registerServerAdapter;
    }

    public Events getEvents() {
        return this.events;
    }

    public CloudConnection getCloudConnection() {
        return this.cloudConnection;
    }

    public CloudRequest getRequests() {
        return this.requests;
    }

    public CloudLogger getCloudLogger() {
        return this.cloudLogger;
    }
}
