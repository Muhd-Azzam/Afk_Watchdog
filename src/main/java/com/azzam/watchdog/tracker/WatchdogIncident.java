package com.azzam.watchdog.tracker;

import net.minecraft.entity.player.SkinTextures;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class WatchdogIncident {
    public enum Type {
        ARRIVAL("ARRIVAL", 0xFF55FF55),              // Green
        DEPARTURE("DEPARTURE", 0xFFAAAAAA),          // Gray
        CLOSE_PROXIMITY("CLOSE CONTACT", 0xFFFF5555), // Red
        INVENTORY_ALTERED("INVENTORY", 0xFFFFAA00);  // Gold

        public final String label;
        public final int color;

        Type(String label, int color) {
            this.label = label;
            this.color = color;
        }
    }

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final Type type;
    private final long timestamp;
    private final String playerName;
    private final SkinTextures skinTextures;
    private final double distance;
    private final String details;

    public WatchdogIncident(Type type, String playerName, SkinTextures skinTextures, double distance, String details) {
        this.type = type;
        this.timestamp = System.currentTimeMillis();
        this.playerName = playerName;
        this.skinTextures = skinTextures;
        this.distance = distance;
        this.details = details;
    }

    public Type getType() { return type; }
    public long getTimestamp() { return timestamp; }
    public String getPlayerName() { return playerName; }
    public SkinTextures getSkinTextures() { return skinTextures; }
    public double getDistance() { return distance; }
    public String getDetails() { return details; }

    public String getFormattedTime() {
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(timestamp), ZoneId.systemDefault()).format(TIME_FORMAT);
    }
}
