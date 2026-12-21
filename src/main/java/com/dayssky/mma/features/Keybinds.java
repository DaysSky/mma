package com.dayssky.mma.features;

import com.dayssky.mma.MMAClient;
import com.dayssky.mma.features.cz.ZenithModule;
import com.dayssky.mma.util.ChatUtil;
import com.mojang.blaze3d.platform.InputConstants.Type;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.lwjgl.glfw.GLFW;

public class Keybinds {
    private static final KeyMapping keyBindingMeow = new KeyMapping("key.mma.meow", Type.KEYSYM, -1, "category.mma");
    private static final KeyMapping keyBindingPS = new KeyMapping("key.mma.playerstats", Type.MOUSE, 2, "category.mma");

    public static final KeyMapping copyHoveredCharmBinding = new KeyMapping("key.mma.cz_copy_stats", Type.KEYSYM, GLFW.GLFW_KEY_SEMICOLON, "category.mma");
    public static final KeyMapping copyAllCharmsBinding = new KeyMapping("key.mma.cz_copy_all_stats", Type.KEYSYM, GLFW.GLFW_KEY_APOSTROPHE, "category.mma");

    private static final KeyMapping togglePlayerHpIndicator = new KeyMapping("key.mma.togglePlayerHpIndicator", Type.KEYSYM, 66, "category.mma");
    private static long meowMsNext = System.currentTimeMillis();

    public static void init() {
        KeyBindingHelper.registerKeyBinding(keyBindingMeow);
        KeyBindingHelper.registerKeyBinding(keyBindingPS);
        KeyBindingHelper.registerKeyBinding(togglePlayerHpIndicator);
        KeyBindingHelper.registerKeyBinding(copyHoveredCharmBinding);
        KeyBindingHelper.registerKeyBinding(copyAllCharmsBinding);

        // Screen keybind handlers
        ScreenEvents.BEFORE_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            ScreenKeyboardEvents.allowKeyPress(screen).register((s, key, scancode, modifiers) -> {
                if (!copyAllCharmsBinding.matches(key, scancode)) return true;

                ZenithModule.onCopyAllPressed();
                return false;
            });
        });
    }

    public static void tick() {
        if (keyBindingMeow.consumeClick()) onPressedMeow();
        if (keyBindingPS.consumeClick()) onPressedPS();

        if (togglePlayerHpIndicator.consumeClick()) {
            boolean value = MMAClient.config().hpIndicator.enableGlowingPlayer = !MMAClient.config().hpIndicator.enableGlowingPlayer;
            ChatUtil.send(Component.literal("player HP glowing: " + (value ? "enabled" : "disabled")));
        }
    }

    private static void onPressedMeow() {
        long current = System.currentTimeMillis();
        if (meowMsNext <= current) {
            meowMsNext = current + 3000L;
            ChatUtil.sendCommand(String.format("chat say %s %s", MMAClient.config().chat.meowingChannel, MMAClient.config().chat.meowingText));
        }
    }

    private static void onPressedPS() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.crosshairPickEntity == null) {
            mc.gameRenderer.pick(0.0F);
        }

        if (mc.crosshairPickEntity instanceof Player player) {
            ChatUtil.sendCommand("ps " + player.getScoreboardName());
        }
    }
}
