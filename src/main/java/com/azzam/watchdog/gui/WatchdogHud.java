package com.azzam.watchdog.gui;

import com.azzam.watchdog.config.WatchdogConfig;
import com.azzam.watchdog.tracker.PlayerEncounter;
import com.azzam.watchdog.tracker.WatchdogTracker;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.util.Collection;

public class WatchdogHud {
    public static final int COLOR_TITLE = 0xFF55FFFF;   // Aqua
    public static final int COLOR_WHITE = 0xFFFFFFFF;
    public static final int COLOR_GREEN = 0xFF55FF55;
    public static final int COLOR_GOLD  = 0xFFFFAA00;
    public static final int COLOR_RED   = 0xFFFF5555;
    public static final int COLOR_GRAY  = 0xFFAAAAAA;

    public static void render(DrawContext context, MinecraftClient client) {
        WatchdogConfig config = WatchdogConfig.getInstance();
        if (!config.enabled || !config.showHud || client.options.hudHidden || client.player == null) {
            return;
        }

        Collection<PlayerEncounter> encounters = WatchdogTracker.getActiveEncounters().values();
        TextRenderer textRenderer = client.textRenderer;

        int x = config.hudX;
        int y = config.hudY;
        int lineHeight = textRenderer.fontHeight + 2;

        int maxDisplayPlayers = 4;
        int displayCount = Math.min(encounters.size(), maxDisplayPlayers);

        int boxWidth = 150;
        int boxHeight = (displayCount == 0) ? (lineHeight * 2 + 6) : (lineHeight * (2 + displayCount) + 6);

        // Dark translucent background box
        context.fill(x - 4, y - 4, x + boxWidth, y + boxHeight, 0x88000000);

        // Title
        context.drawText(textRenderer, "✦ AFK WatchDog", x, y, COLOR_TITLE, true);
        y += lineHeight;

        if (encounters.isEmpty()) {
            context.drawText(textRenderer, "✓ Area Safe (" + config.detectionRadius + "m)", x, y, COLOR_GREEN, true);
        } else {
            context.drawText(textRenderer, "⚠ Nearby: " + encounters.size() + " player" + (encounters.size() > 1 ? "s" : ""), x, y, COLOR_GOLD, true);
            y += lineHeight;

            int rendered = 0;
            for (PlayerEncounter enc : encounters) {
                if (rendered >= maxDisplayPlayers) break;

                int nameColor;
                if (enc.isWhitelisted()) {
                    nameColor = COLOR_GREEN;
                } else if (enc.getCurrentDistance() <= 6.0) {
                    nameColor = COLOR_RED;
                } else if (enc.getCurrentDistance() <= 16.0) {
                    nameColor = COLOR_GOLD;
                } else {
                    nameColor = COLOR_WHITE;
                }

                String line = String.format("• %s (%.0fm)", enc.getName(), enc.getCurrentDistance());
                context.drawText(textRenderer, line, x + 2, y, nameColor, true);
                y += lineHeight;
                rendered++;
            }
        }
    }
}
