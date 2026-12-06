package com.azzam.watchdog.tracker;

import com.azzam.watchdog.config.WatchdogConfig;
import com.azzam.watchdog.util.WatchdogLogger;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Vec3d;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class WatchdogTracker {
    private static final Map<UUID, PlayerEncounter> activeEncounters = new ConcurrentHashMap<>();
    private static final List<WatchdogIncident> incidentHistory = new CopyOnWriteArrayList<>();
    private static final Set<UUID> closeProximityNotified = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static Map<String, Integer> lastInventorySnapshot = null;
    private static int tickCounter = 0;

    public static Map<UUID, PlayerEncounter> getActiveEncounters() {
        return activeEncounters;
    }

    public static List<WatchdogIncident> getIncidentHistory() {
        return incidentHistory;
    }

    public static void clearHistory() {
        incidentHistory.clear();
        closeProximityNotified.clear();
    }

    public static void onClientTick(MinecraftClient client) {
        if (client.player == null || client.world == null) {
            activeEncounters.clear();
            closeProximityNotified.clear();
            lastInventorySnapshot = null;
            return;
        }

        WatchdogConfig config = WatchdogConfig.getInstance();
        if (!config.enabled) {
            return;
        }

        tickCounter++;
        // Check every 10 ticks (0.5s)
        if (tickCounter % 10 != 0) {
            return;
        }

        Vec3d myPos = client.player.getEntityPos();
        Set<UUID> currentSeenUuids = new HashSet<>();

        for (AbstractClientPlayerEntity other : client.world.getPlayers()) {
            if (other.getUuid().equals(client.player.getUuid())) {
                continue; // Skip self
            }

            double distance = client.player.distanceTo(other);
            if (distance <= config.detectionRadius) {
                currentSeenUuids.add(other.getUuid());
                boolean isWhitelisted = config.isWhitelisted(other.getName().getString());

                if (!activeEncounters.containsKey(other.getUuid())) {
                    // New Arrival
                    PlayerEncounter encounter = new PlayerEncounter(other, distance, isWhitelisted);
                    activeEncounters.put(other.getUuid(), encounter);

                    String detail = String.format("Entered range at %.1fm (Holding: %s, Armor: %s)",
                            distance, encounter.getMainHandItem(), encounter.getArmorSummary());
                    recordIncident(WatchdogIncident.Type.ARRIVAL, other.getName().getString(), other.getSkin(), distance, detail);

                    WatchdogLogger.log("ARRIVAL", String.format("Player '%s' arrived at %.1fm (Pos: %.0f, %.0f, %.0f). Holding: %s",
                            other.getName().getString(), distance, other.getX(), other.getY(), other.getZ(), encounter.getMainHandItem()));

                    if (!isWhitelisted) {
                        if (config.alertSound) {
                            client.player.playSound(SoundEvents.BLOCK_NOTE_BLOCK_BELL.value(), 1.0f, 1.2f);
                        }
                        if (config.chatAlerts) {
                            client.player.sendMessage(
                                    Text.literal("§6[WatchDog] §ePlayer §c" + other.getName().getString() + " §eentered range (§f" + String.format("%.1f", distance) + "m§e)"),
                                    false
                            );
                        }
                    }
                } else {
                    // Update existing encounter
                    PlayerEncounter encounter = activeEncounters.get(other.getUuid());
                    encounter.update(other, distance, isWhitelisted);
                }

                // Check Close Proximity Alert (< 6m)
                if (distance <= 6.0 && !closeProximityNotified.contains(other.getUuid())) {
                    closeProximityNotified.add(other.getUuid());
                    if (!isWhitelisted) {
                        String detail = String.format("Approached within arm's reach: %.1fm (Holding: %s)",
                                distance, other.getMainHandStack().isEmpty() ? "Empty" : other.getMainHandStack().getName().getString());
                        recordIncident(WatchdogIncident.Type.CLOSE_PROXIMITY, other.getName().getString(), other.getSkin(), distance, detail);

                        WatchdogLogger.log("CLOSE_CONTACT", String.format("SUSPICIOUS: Player '%s' came within %.1fm of you!", other.getName().getString(), distance));

                        if (config.closeProximityAlert) {
                            if (config.alertSound) {
                                client.player.playSound(SoundEvents.BLOCK_NOTE_BLOCK_BELL.value(), 1.0f, 0.7f);
                            }
                            if (config.chatAlerts) {
                                client.player.sendMessage(
                                        Text.literal("§4§l[WatchDog ALERT] §cPlayer §e" + other.getName().getString() + " §cis right next to you! (§f" + String.format("%.1f", distance) + "m§c)"),
                                        false
                                );
                            }
                        }
                    }
                } else if (distance > 8.0) {
                    closeProximityNotified.remove(other.getUuid());
                }
            }
        }

        // Check for departed players
        Iterator<Map.Entry<UUID, PlayerEncounter>> it = activeEncounters.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, PlayerEncounter> entry = it.next();
            if (!currentSeenUuids.contains(entry.getKey())) {
                PlayerEncounter enc = entry.getValue();
                String detail = String.format("Departed after %ds (Closest: %.1fm)",
                        enc.getDurationSeconds(), enc.getMinDistance());
                recordIncident(WatchdogIncident.Type.DEPARTURE, enc.getName(), enc.getSkinTextures(), enc.getCurrentDistance(), detail);

                WatchdogLogger.log("DEPARTURE", String.format("Player '%s' left detection zone. Total stay: %ds, closest: %.1fm",
                        enc.getName(), enc.getDurationSeconds(), enc.getMinDistance()));

                if (config.chatAlerts && !enc.isWhitelisted()) {
                    client.player.sendMessage(
                            Text.literal("§6[WatchDog] §7Player §f" + enc.getName() + " §7left range (Stayed: §e" + enc.getDurationSeconds() + "s§7)"),
                            false
                    );
                }

                closeProximityNotified.remove(entry.getKey());
                it.remove();
            }
        }

        // Inventory Tamper Monitoring
        if (config.inventoryTracking) {
            checkInventoryChanges(client);
        } else {
            lastInventorySnapshot = null;
        }
    }

    private static void checkInventoryChanges(MinecraftClient client) {
        Map<String, Integer> currentInv = new HashMap<>();
        int invSize = client.player.getInventory().size();
        for (int i = 0; i < invSize; i++) {
            ItemStack stack = client.player.getInventory().getStack(i);
            if (!stack.isEmpty()) {
                String name = stack.getName().getString();
                currentInv.put(name, currentInv.getOrDefault(name, 0) + stack.getCount());
            }
        }

        if (lastInventorySnapshot != null) {
            List<String> added = new ArrayList<>();
            List<String> removed = new ArrayList<>();

            for (Map.Entry<String, Integer> entry : currentInv.entrySet()) {
                int previous = lastInventorySnapshot.getOrDefault(entry.getKey(), 0);
                if (entry.getValue() > previous) {
                    added.add("+" + (entry.getValue() - previous) + " " + entry.getKey());
                }
            }

            for (Map.Entry<String, Integer> entry : lastInventorySnapshot.entrySet()) {
                int current = currentInv.getOrDefault(entry.getKey(), 0);
                if (current < entry.getValue()) {
                    removed.add("-" + (entry.getValue() - current) + " " + entry.getKey());
                }
            }

            if (!added.isEmpty() || !removed.isEmpty()) {
                StringBuilder changeText = new StringBuilder();
                if (!added.isEmpty()) changeText.append("Added: [").append(String.join(", ", added)).append("] ");
                if (!removed.isEmpty()) changeText.append("Removed: [").append(String.join(", ", removed)).append("]");

                PlayerEncounter closest = getClosestActivePlayer();
                String suspectName = (closest != null) ? closest.getName() : "Unknown/Dropped";
                double suspectDist = (closest != null) ? closest.getCurrentDistance() : -1;

                String logDetail = changeText.toString();
                if (closest != null) {
                    logDetail += String.format(" (Suspect: %s at %.1fm)", suspectName, suspectDist);
                }

                recordIncident(WatchdogIncident.Type.INVENTORY_ALTERED, suspectName, (closest != null ? closest.getSkinTextures() : null), suspectDist, logDetail);
                WatchdogLogger.log("INVENTORY_TAMPER", logDetail);

                if (WatchdogConfig.getInstance().chatAlerts) {
                    client.player.sendMessage(
                            Text.literal("§e§l[WatchDog INVENTORY] §f" + changeText.toString() + (closest != null ? " §c(Near: " + suspectName + " " + String.format("%.1fm", suspectDist) + ")" : "")),
                            false
                    );
                }
            }
        }

        lastInventorySnapshot = currentInv;
    }

    private static PlayerEncounter getClosestActivePlayer() {
        PlayerEncounter closest = null;
        for (PlayerEncounter enc : activeEncounters.values()) {
            if (closest == null || enc.getCurrentDistance() < closest.getCurrentDistance()) {
                closest = enc;
            }
        }
        return closest;
    }

    private static void recordIncident(WatchdogIncident.Type type, String playerName, net.minecraft.entity.player.SkinTextures skin, double dist, String details) {
        incidentHistory.add(0, new WatchdogIncident(type, playerName, skin, dist, details));
        // Keep list bounded to 150 entries in memory
        if (incidentHistory.size() > 150) {
            incidentHistory.remove(incidentHistory.size() - 1);
        }
    }
}
