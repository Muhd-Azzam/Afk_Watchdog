package com.azzam.watchdog.tracker;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3d;

import java.util.UUID;

public class PlayerEncounter {
    private final UUID uuid;
    private final String name;
    private double currentDistance;
    private double minDistance;
    private Vec3d lastPos;
    private final long firstSeenTime;
    private long lastSeenTime;

    private String mainHandItem = "Empty";
    private String offHandItem = "Empty";
    private String armorSummary = "None";
    private SkinTextures skinTextures;
    private boolean whitelisted;

    public PlayerEncounter(AbstractClientPlayerEntity player, double distance, boolean whitelisted) {
        this.uuid = player.getUuid();
        this.name = player.getName().getString();
        this.currentDistance = distance;
        this.minDistance = distance;
        this.lastPos = player.getEntityPos();
        this.firstSeenTime = System.currentTimeMillis();
        this.lastSeenTime = this.firstSeenTime;
        this.whitelisted = whitelisted;
        this.skinTextures = player.getSkin();
        updateEquipment(player);
    }

    public void update(AbstractClientPlayerEntity player, double distance, boolean whitelisted) {
        this.currentDistance = distance;
        if (distance < this.minDistance) {
            this.minDistance = distance;
        }
        this.lastPos = player.getEntityPos();
        this.lastSeenTime = System.currentTimeMillis();
        this.whitelisted = whitelisted;
        this.skinTextures = player.getSkin();
        updateEquipment(player);
    }

    private void updateEquipment(AbstractClientPlayerEntity player) {
        ItemStack main = player.getEquippedStack(EquipmentSlot.MAINHAND);
        this.mainHandItem = main.isEmpty() ? "Empty" : main.getName().getString();

        ItemStack off = player.getEquippedStack(EquipmentSlot.OFFHAND);
        this.offHandItem = off.isEmpty() ? "Empty" : off.getName().getString();

        StringBuilder sb = new StringBuilder();
        EquipmentSlot[] armorSlots = new EquipmentSlot[]{
                EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
        };
        for (EquipmentSlot slot : armorSlots) {
            ItemStack piece = player.getEquippedStack(slot);
            if (!piece.isEmpty()) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(piece.getName().getString());
            }
        }
        this.armorSummary = sb.length() == 0 ? "None" : sb.toString();
    }

    public UUID getUuid() { return uuid; }
    public String getName() { return name; }
    public double getCurrentDistance() { return currentDistance; }
    public double getMinDistance() { return minDistance; }
    public Vec3d getLastPos() { return lastPos; }
    public long getFirstSeenTime() { return firstSeenTime; }
    public long getLastSeenTime() { return lastSeenTime; }
    public String getMainHandItem() { return mainHandItem; }
    public String getOffHandItem() { return offHandItem; }
    public String getArmorSummary() { return armorSummary; }
    public SkinTextures getSkinTextures() { return skinTextures; }
    public boolean isWhitelisted() { return whitelisted; }

    public long getDurationSeconds() {
        return Math.max(1, (lastSeenTime - firstSeenTime) / 1000);
    }
}
