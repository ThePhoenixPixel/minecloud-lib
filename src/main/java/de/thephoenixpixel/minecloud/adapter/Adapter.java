package de.thephoenixpixel.minecloud.adapter;

public interface Adapter {

    // System
    void shutdown(String msg);

    // Logger
    void logger_info(String msg);
    void logger_warning(String msg);
    void logger_error(String msg);


}
