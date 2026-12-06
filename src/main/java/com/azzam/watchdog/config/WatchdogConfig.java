package com.azzam.watchdog.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class WatchdogConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File CONFIG_FILE = FabricLoader.getInstance().getConfigDir().resolve("afk_watchdog.json").toFile();

    private static WatchdogConfig INSTANCE;

    // Feature Toggles & Settings
    public boolean enabled = true;
    public int detectionRadius = 64;           // 8 to 128 blocks
    public boolean alertSound = true;          // Play chime when player appears
    public boolean chatAlerts = true;          // Private chat logs
    public boolean inventoryTracking = true;    // Alert if inventory changes while AFK
    public boolean closeProximityAlert = true; // Extra alert if someone comes within 6m
    public boolean showHud = true;             // On-screen overlay
    public boolean logToFile = true;           // Persistent file logging
    public int hudX = 10;
    public int hudY = 10;

    public List<String> whitelist = new ArrayList<>();

    public static WatchdogConfig getInstance() {
        if (INSTANCE == null) {
            INSTANCE = load();
        }
        return INSTANCE;
    }

    public static WatchdogConfig load() {
        if (CONFIG_FILE.exists()) {
            try (FileReader reader = new FileReader(CONFIG_FILE)) {
                WatchdogConfig config = GSON.fromJson(reader, WatchdogConfig.class);
                if (config != null) {
                    if (config.whitelist == null) {
                        config.whitelist = new ArrayList<>();
                    }
                    return config;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        WatchdogConfig newConfig = new WatchdogConfig();
        newConfig.save();
        return newConfig;
    }

    public void save() {
        try {
            if (CONFIG_FILE.getParentFile() != null && !CONFIG_FILE.getParentFile().exists()) {
                CONFIG_FILE.getParentFile().mkdirs();
            }
            try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
                GSON.toJson(this, writer);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public boolean isWhitelisted(String playerName) {
        if (playerName == null || whitelist == null) return false;
        for (String trusted : whitelist) {
            if (trusted.equalsIgnoreCase(playerName)) return true;
        }
        return false;
    }
}
