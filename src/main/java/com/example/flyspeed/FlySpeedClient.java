package com.example.flyspeed;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.Locale;

public class FlySpeedClient implements ClientModInitializer {
    private static final float VANILLA_SPEED = 0.05f;

    private static FlySpeedConfig config;
    private static KeyBinding speedUp;
    private static KeyBinding speedDown;
    private static KeyBinding reset;

    @Override
    public void onInitializeClient() {
        config = FlySpeedConfig.load();

        KeyBinding.Category category =
                KeyBinding.Category.create(Identifier.of("flyspeed", "main"));

        speedUp = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.flyspeed.up", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_BRACKET, category));
        speedDown = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.flyspeed.down", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_BRACKET, category));
        reset = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.flyspeed.reset", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_BACKSLASH, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            boolean changed = false;
            while (speedUp.wasPressed()) {
                config.multiplier += config.step;
                changed = true;
            }
            while (speedDown.wasPressed()) {
                config.multiplier -= config.step;
                changed = true;
            }
            while (reset.wasPressed()) {
                config.multiplier = 1.0f;
                changed = true;
            }

            if (changed) {
                config.clampSpeed();
                config.save();
                announce(client);
            }

            // applied every tick: the game resets it on respawn / game mode change
            client.player.getAbilities().setFlySpeed(VANILLA_SPEED * config.multiplier);
        });
    }

    private static void announce(MinecraftClient client) {
        client.player.sendMessage(
                Text.literal(String.format(Locale.ROOT, "Fly speed: %.1fx", config.multiplier)), true);
    }
}
