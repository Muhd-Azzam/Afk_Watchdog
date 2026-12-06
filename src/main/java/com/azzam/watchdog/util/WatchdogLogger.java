package com.azzam.watchdog.util;

import com.azzam.watchdog.config.WatchdogConfig;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class WatchdogLogger {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static File logFile;

    public static File getLogFile() {
        if (logFile == null) {
            File logsDir = FabricLoader.getInstance().getGameDir().resolve("logs").toFile();
            if (!logsDir.exists()) {
                logsDir.mkdirs();
            }
            logFile = new File(logsDir, "afk_watchdog.log");
        }
        return logFile;
    }

    public static synchronized void log(String level, String message) {
        if (!WatchdogConfig.getInstance().logToFile) return;

        String timestamp = LocalDateTime.now().format(FORMATTER);
        String line = String.format("[%s] [%s] %s", timestamp, level, message);

        try (FileWriter fw = new FileWriter(getLogFile(), true);
             PrintWriter pw = new PrintWriter(fw)) {
            pw.println(line);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
