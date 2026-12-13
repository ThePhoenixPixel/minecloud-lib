package de.thephoenixpixel.minecloud.types;

import com.google.gson.annotations.SerializedName;

import java.net.InetSocketAddress;


public record Address (
    @SerializedName("ip")
    String ip,

    @SerializedName("port")
    int port

) {
    @Override
    public String toString() {
        return (this.ip + ":" + this.port);
    }

    public InetSocketAddress getInetSocketAddress() {
        return new InetSocketAddress(this.ip, this.port);
    }
}
