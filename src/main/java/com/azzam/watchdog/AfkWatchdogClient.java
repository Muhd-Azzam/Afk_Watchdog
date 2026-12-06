package com.azzam.watchdog;

import com.azzam.watchdog.config.WatchdogConfig;
import com.azzam.watchdog.gui.WatchdogHud;
import com.azzam.watchdog.gui.WatchdogScreen;
import com.azzam.watchdog.tracker.WatchdogTracker;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AfkWatchdogClient implements ClientModInitializer {
    public static final String MOD_ID = "afk_watchdog";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static KeyBinding guiKey;
    private static KeyBinding toggleKey;

    @Override
    public void onInitializeClient() {
        LOGGER.info("Initializing Afk WatchDog mod...");

        // Load configuration
        WatchdogConfig.getInstance();

        // Register Keybindings: HOME for GUI, END for Toggle
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of(MOD_ID, "general"));

        guiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.afk_watchdog.open_gui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_HOME,
                category
        ));

        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.afk_watchdog.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_END,
                category
        ));

        // Client Tick Event
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            WatchdogConfig config = WatchdogConfig.getInstance();

            // Check Home Key (Open GUI)
            while (guiKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new WatchdogScreen(null));
                }
            }

            // Check End Key (Quick Toggle)
            while (toggleKey.wasPressed()) {
                config.enabled = !config.enabled;
                config.save();
                if (client.player != null) {
                    client.player.sendMessage(
                            Text.literal("§6[WatchDog] §fMod is now " + (config.enabled ? "§aENABLED" : "§cDISABLED")),
                            true
                    );
                }
            }

            // Run Tracker logic
            WatchdogTracker.onClientTick(client);
        });

        // Register In-Game HUD
        HudRenderCallback.EVENT.register((drawContext, renderTickCounter) -> {
            WatchdogHud.render(drawContext, MinecraftClient.getInstance());
        });

        // Register Client Commands: /watchdog
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("watchdog")
                    .executes(context -> {
                        MinecraftClient client = MinecraftClient.getInstance();
                        client.send(() -> client.setScreen(new WatchdogScreen(null)));
                        return 1;
                    })
                    .then(ClientCommandManager.literal("gui").executes(context -> {
                        MinecraftClient client = MinecraftClient.getInstance();
                        client.send(() -> client.setScreen(new WatchdogScreen(null)));
                        return 1;
                    }))
                    .then(ClientCommandManager.literal("toggle").executes(context -> {
                        WatchdogConfig config = WatchdogConfig.getInstance();
                        config.enabled = !config.enabled;
                        config.save();
                        context.getSource().sendFeedback(
                                Text.literal("§6[WatchDog] §fMod is now " + (config.enabled ? "§aENABLED" : "§cDISABLED"))
                        );
                        return 1;
                    }))
                    .then(ClientCommandManager.literal("clear").executes(context -> {
                        WatchdogTracker.clearHistory();
                        context.getSource().sendFeedback(
                                Text.literal("§6[WatchDog] §eCleared session incident history.")
                        );
                        return 1;
                    }))
                    .then(ClientCommandManager.literal("radius")
                            .then(ClientCommandManager.argument("blocks", IntegerArgumentType.integer(8, 256))
                                    .executes(context -> {
                                        int blocks = IntegerArgumentType.getInteger(context, "blocks");
                                        WatchdogConfig config = WatchdogConfig.getInstance();
                                        config.detectionRadius = blocks;
                                        config.save();
                                        context.getSource().sendFeedback(
                                                Text.literal("§6[WatchDog] §aDetection radius set to " + blocks + "m.")
                                        );
                                        return 1;
                                    })
                            )
                    )
            );
        });

        LOGGER.info("Afk WatchDog mod loaded! Press [HOME] to open control panel, [END] to toggle.");
    }
}
