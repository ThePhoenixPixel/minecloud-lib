package de.thephoenixpixel.minecloud.adapter;

import de.thephoenixpixel.minecloud.types.CloudPlayer;
import de.thephoenixpixel.minecloud.types.ServiceInfo;

public interface ProxyAdapter {

    void addServer(ServiceInfo server);

    void removeServer(String name);

    void kickAllPlayersFromServer(String name, String message);

    void sendPlayerToServer(CloudPlayer player, ServiceInfo service);

}
