package de.thephoenixpixel.minecloud.event;

import de.thephoenixpixel.minecloud.Cloud;
import de.thephoenixpixel.minecloud.types.CloudPlayer;
import de.thephoenixpixel.minecloud.types.PlayerAction;

public class Events {

    private final Cloud cloud;

    public Events(Cloud cloud) {
        this.cloud = cloud;
    }

    public void onPlayerJoinServerEvent(CloudPlayer player) {
        this.cloud.getRequests().sendPlayerAction(PlayerAction.Join, player);
    }

    public void onPlayerLeaveServerEvent(CloudPlayer player) {
        this.cloud.getRequests().sendPlayerAction(PlayerAction.Leave, player);
    }

}
