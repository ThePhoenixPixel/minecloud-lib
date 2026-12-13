package de.thephoenixpixel.minecloud;

import de.thephoenixpixel.minecloud.adapter.Adapter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class CloudLogger {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final Adapter adapter;
    private final boolean developmentMode;
    private final Path logFile;

    public CloudLogger(Adapter adapter, Path servicePath) throws IOException {
        this.adapter = adapter;
        this.developmentMode = Boolean.parseBoolean(System.getProperty("minecloud.dev", "false"));

        Files.createDirectories(servicePath);

        this.logFile = servicePath.resolve("service.log");

        if (!Files.exists(logFile)) {
            Files.createFile(logFile);
        }

    }

    public void info(String message) {
        write("INFO", message);

        if (developmentMode) {
            adapter.logger_info(message);
        }
    }

    public void warning(String message) {
        write("WARN", message);

        if (developmentMode) {
            adapter.logger_warning(message);
        }
    }

    public void error(String message) {
        write("ERROR", message);

        if (developmentMode) {
            adapter.logger_error(message);
        }
    }

    private synchronized void write(String level, String message) {
        String timestamp = LocalDateTime.now().format(DATE_FORMAT);

        String line = String.format("[%s] [%s] %s%n", timestamp, level, message);

        try {
            Files.writeString(logFile, line, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
