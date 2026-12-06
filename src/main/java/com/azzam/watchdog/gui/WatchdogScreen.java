package com.azzam.watchdog.gui;

import com.azzam.watchdog.config.WatchdogConfig;
import com.azzam.watchdog.tracker.PlayerEncounter;
import com.azzam.watchdog.tracker.WatchdogIncident;
import com.azzam.watchdog.tracker.WatchdogTracker;
import com.azzam.watchdog.util.WatchdogLogger;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.KeybindsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.CyclingButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

import java.util.ArrayList;
import java.util.List;

public class WatchdogScreen extends Screen {
    public enum Tab {
        RADAR("Radar & Players"),
        HISTORY("Incident Log"),
        SETTINGS("Settings");

        public final String title;
        Tab(String title) { this.title = title; }
    }

    private final Screen parent;
    private final WatchdogConfig config;
    private Tab activeTab = Tab.RADAR;
    private int historyPage = 0;
    private static final int ENTRIES_PER_PAGE = 5;

    public WatchdogScreen(Screen parent) {
        super(Text.literal("Afk WatchDog"));
        this.parent = parent;
        this.config = WatchdogConfig.getInstance();
    }

    @Override
    protected void init() {
        super.init();
        rebuildWidgets();
    }

    private void rebuildWidgets() {
        this.clearChildren();

        int centerX = this.width / 2;
        int topY = 24;
        int tabBtnWidth = 90;
        int tabBtnHeight = 20;

        // Top Navigation Tabs
        this.addDrawableChild(
                ButtonWidget.builder(Text.literal((activeTab == Tab.RADAR ? "§a• " : "") + Tab.RADAR.title), button -> {
                    activeTab = Tab.RADAR;
                    rebuildWidgets();
                }).dimensions(centerX - 145, topY, tabBtnWidth, tabBtnHeight).build()
        );

        this.addDrawableChild(
                ButtonWidget.builder(Text.literal((activeTab == Tab.HISTORY ? "§6• " : "") + Tab.HISTORY.title), button -> {
                    activeTab = Tab.HISTORY;
                    historyPage = 0;
                    rebuildWidgets();
                }).dimensions(centerX - 45, topY, tabBtnWidth, tabBtnHeight).build()
        );

        this.addDrawableChild(
                ButtonWidget.builder(Text.literal((activeTab == Tab.SETTINGS ? "§b• " : "") + Tab.SETTINGS.title), button -> {
                    activeTab = Tab.SETTINGS;
                    rebuildWidgets();
                }).dimensions(centerX + 55, topY, tabBtnWidth, tabBtnHeight).build()
        );

        if (activeTab == Tab.SETTINGS) {
            initSettingsWidgets(centerX);
        } else if (activeTab == Tab.HISTORY) {
            initHistoryWidgets(centerX);
        }

        // Bottom Done Button
        this.addDrawableChild(
                ButtonWidget.builder(ScreenTexts.DONE, button -> {
                    config.save();
                    this.close();
                }).dimensions(centerX - 75, this.height - 28, 150, 20).build()
        );
    }

    private void initSettingsWidgets(int centerX) {
        int buttonWidth = 145;
        int buttonHeight = 20;
        int leftCol = centerX - buttonWidth - 5;
        int rightCol = centerX + 5;
        int startY = 56;
        int rowGap = 24;

        // Row 1: Master Enable & Sound Alert
        this.addDrawableChild(
                CyclingButtonWidget.onOffBuilder(config.enabled)
                        .build(leftCol, startY, buttonWidth, buttonHeight, Text.literal("Afk WatchDog"),
                                (button, value) -> config.enabled = value)
        );

        this.addDrawableChild(
                CyclingButtonWidget.onOffBuilder(config.alertSound)
                        .build(rightCol, startY, buttonWidth, buttonHeight, Text.literal("Sound Alarm"),
                                (button, value) -> config.alertSound = value)
        );

        // Row 2: Chat Alerts & Close Proximity Alert (<6m)
        this.addDrawableChild(
                CyclingButtonWidget.onOffBuilder(config.chatAlerts)
                        .build(leftCol, startY + rowGap, buttonWidth, buttonHeight, Text.literal("Chat Alerts"),
                                (button, value) -> config.chatAlerts = value)
        );

        this.addDrawableChild(
                CyclingButtonWidget.onOffBuilder(config.closeProximityAlert)
                        .build(rightCol, startY + rowGap, buttonWidth, buttonHeight, Text.literal("Close Contact (<6m)"),
                                (button, value) -> config.closeProximityAlert = value)
        );

        // Row 3: Inventory Tamper Tracking & On-Screen HUD Overlay
        this.addDrawableChild(
                CyclingButtonWidget.onOffBuilder(config.inventoryTracking)
                        .build(leftCol, startY + rowGap * 2, buttonWidth, buttonHeight, Text.literal("Inventory Monitor"),
                                (button, value) -> config.inventoryTracking = value)
        );

        this.addDrawableChild(
                CyclingButtonWidget.onOffBuilder(config.showHud)
                        .build(rightCol, startY + rowGap * 2, buttonWidth, buttonHeight, Text.literal("Screen HUD"),
                                (button, value) -> config.showHud = value)
        );

        // Row 4: Detection Radius Slider & File Logging
        this.addDrawableChild(
                new RadiusSliderWidget(leftCol, startY + rowGap * 3, buttonWidth, buttonHeight, config)
        );

        this.addDrawableChild(
                CyclingButtonWidget.onOffBuilder(config.logToFile)
                        .build(rightCol, startY + rowGap * 3, buttonWidth, buttonHeight, Text.literal("Log to File"),
                                (button, value) -> config.logToFile = value)
        );

        // Row 5: Configure Keybinds Button
        this.addDrawableChild(
                ButtonWidget.builder(Text.literal("Change Keybinds..."), button -> {
                    config.save();
                    if (this.client != null) {
                        this.client.setScreen(new KeybindsScreen(this, this.client.options));
                    }
                }).dimensions(centerX - 75, startY + rowGap * 4 + 2, 150, buttonHeight).build()
        );
    }

    private void initHistoryWidgets(int centerX) {
        int listY = this.height - 52;

        // Prev Page
        this.addDrawableChild(
                ButtonWidget.builder(Text.literal("← Prev"), button -> {
                    if (historyPage > 0) {
                        historyPage--;
                    }
                }).dimensions(centerX - 150, listY, 65, 20).build()
        );

        // Next Page
        this.addDrawableChild(
                ButtonWidget.builder(Text.literal("Next →"), button -> {
                    List<WatchdogIncident> list = WatchdogTracker.getIncidentHistory();
                    if ((historyPage + 1) * ENTRIES_PER_PAGE < list.size()) {
                        historyPage++;
                    }
                }).dimensions(centerX + 85, listY, 65, 20).build()
        );

        // Clear History
        this.addDrawableChild(
                ButtonWidget.builder(Text.literal("Clear"), button -> {
                    WatchdogTracker.clearHistory();
                    historyPage = 0;
                }).dimensions(centerX - 80, listY, 75, 20).build()
        );

        // Open Log File in Notepad
        this.addDrawableChild(
                ButtonWidget.builder(Text.literal("Open Log"), button -> {
                    Util.getOperatingSystem().open(WatchdogLogger.getLogFile());
                }).dimensions(centerX + 0, listY, 80, 20).build()
        );
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        context.drawCenteredTextWithShadow(this.textRenderer, "✦ AFK WatchDog - Sentry Control Panel", this.width / 2, 8, 0xFF55FFFF);

        if (activeTab == Tab.RADAR) {
            renderRadarTab(context);
        } else if (activeTab == Tab.HISTORY) {
            renderHistoryTab(context);
        } else if (activeTab == Tab.SETTINGS) {
            renderSettingsTab(context);
        }
    }

    private void renderRadarTab(DrawContext context) {
        List<PlayerEncounter> players = new ArrayList<>(WatchdogTracker.getActiveEncounters().values());
        int centerX = this.width / 2;
        int startY = 56;

        if (players.isEmpty()) {
            context.fill(centerX - 160, startY + 20, centerX + 160, startY + 80, 0x66000000);
            context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("§a✔ No players detected within " + config.detectionRadius + "m radius."), centerX, startY + 40, 0xFF55FF55);
            context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("§7Your mob farm and AFK spot are currently safe."), centerX, startY + 54, 0xFFAAAAAA);
            return;
        }

        int cardHeight = 36;
        int cardWidth = 320;
        int maxVisible = 4;

        for (int i = 0; i < Math.min(players.size(), maxVisible); i++) {
            PlayerEncounter p = players.get(i);
            int cardY = startY + i * (cardHeight + 4);

            int bgColor = (p.getCurrentDistance() <= 6.0) ? 0x99440000 : 0x77000000;
            context.fill(centerX - cardWidth / 2, cardY, centerX + cardWidth / 2, cardY + cardHeight, bgColor);

            // Draw player skin face
            if (p.getSkinTextures() != null) {
                PlayerSkinDrawer.draw(context, p.getSkinTextures(), centerX - cardWidth / 2 + 4, cardY + 4, 28);
            }

            // Info lines
            int textX = centerX - cardWidth / 2 + 38;
            String nameFormatted = (p.isWhitelisted() ? "§a" : (p.getCurrentDistance() <= 6.0 ? "§c" : "§e")) + p.getName();
            String distText = String.format(" §f(%.1fm away - Closest: %.1fm)", p.getCurrentDistance(), p.getMinDistance());
            context.drawText(this.textRenderer, Text.literal(nameFormatted + distText), textX, cardY + 4, 0xFFFFFFFF, true);

            String equipText = String.format("§7Held: §f%s §7| Armor: §f%s", p.getMainHandItem(), p.getArmorSummary());
            context.drawText(this.textRenderer, Text.literal(equipText), textX, cardY + 16, 0xFFAAAAAA, true);

            String stayText = String.format("§7Dwell Time: §e%ds", p.getDurationSeconds());
            context.drawText(this.textRenderer, Text.literal(stayText), textX, cardY + 26, 0xFFAAAAAA, true);
        }

        if (players.size() > maxVisible) {
            context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("§7+ " + (players.size() - maxVisible) + " more player(s) nearby..."), centerX, startY + maxVisible * (cardHeight + 4) + 4, 0xFFAAAAAA);
        }
    }

    private void renderHistoryTab(DrawContext context) {
        List<WatchdogIncident> history = WatchdogTracker.getIncidentHistory();
        int centerX = this.width / 2;
        int startY = 54;

        if (history.isEmpty()) {
            context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("§7No incidents recorded yet this session."), centerX, startY + 30, 0xFFAAAAAA);
            return;
        }

        int totalPages = Math.max(1, (int) Math.ceil((double) history.size() / ENTRIES_PER_PAGE));
        if (historyPage >= totalPages) historyPage = totalPages - 1;

        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("§7Page " + (historyPage + 1) + " of " + totalPages + " (" + history.size() + " events)"), centerX, startY - 6, 0xFFAAAAAA);

        int startIndex = historyPage * ENTRIES_PER_PAGE;
        int endIndex = Math.min(startIndex + ENTRIES_PER_PAGE, history.size());

        int rowHeight = 26;
        int boxWidth = 320;

        for (int i = startIndex; i < endIndex; i++) {
            WatchdogIncident inc = history.get(i);
            int rowY = startY + 8 + (i - startIndex) * (rowHeight + 2);

            context.fill(centerX - boxWidth / 2, rowY, centerX + boxWidth / 2, rowY + rowHeight, 0x66000000);

            // Skin face
            if (inc.getSkinTextures() != null) {
                PlayerSkinDrawer.draw(context, inc.getSkinTextures(), centerX - boxWidth / 2 + 3, rowY + 3, 20);
            }

            int textX = centerX - boxWidth / 2 + 28;
            String header = String.format("§7[%s] %s §f%s", inc.getFormattedTime(), inc.getType().label, inc.getPlayerName());
            context.drawText(this.textRenderer, Text.literal(header), textX, rowY + 3, inc.getType().color, true);

            String detail = inc.getDetails();
            if (detail.length() > 50) {
                detail = detail.substring(0, 47) + "...";
            }
            context.drawText(this.textRenderer, Text.literal("§8" + detail), textX, rowY + 14, 0xFFAAAAAA, true);
        }
    }

    private void renderSettingsTab(DrawContext context) {
        int centerX = this.width / 2;
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("§7Configure detection radius, alarms, and inventory tamper monitoring."),
                centerX,
                this.height - 44,
                0xFFAAAAAA
        );
    }

    @Override
    public void close() {
        config.save();
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }

    private static class RadiusSliderWidget extends SliderWidget {
        private final WatchdogConfig config;
        private static final int MIN = 8;
        private static final int MAX = 128;

        public RadiusSliderWidget(int x, int y, int width, int height, WatchdogConfig config) {
            super(x, y, width, height, Text.empty(), clampProgress((config.detectionRadius - MIN) / (double) (MAX - MIN)));
            this.config = config;
            this.updateMessage();
        }

        private static double clampProgress(double val) {
            return Math.max(0.0, Math.min(1.0, val));
        }

        @Override
        protected void updateMessage() {
            this.setMessage(Text.literal("Radius: " + config.detectionRadius + "m"));
        }

        @Override
        protected void applyValue() {
            config.detectionRadius = (int) Math.round(MIN + this.value * (MAX - MIN));
        }
    }
}
