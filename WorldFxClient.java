package dev.worldfx.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class WorldFxClient implements ClientModInitializer {
    private static final WorldFxEngine ENGINE = new WorldFxEngine();
    private static KeyBinding openGui;

    @Override
    public void onInitializeClient() {
        WorldFxSettings.load();
        openGui = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.worldfx.open_gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.worldfx"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGui.wasPressed()) {
                if (client.currentScreen instanceof WorldFxScreen) client.setScreen(null);
                else if (client.currentScreen == null) client.setScreen(new WorldFxScreen());
            }
            ENGINE.tick(client);
        });
        WorldRenderEvents.AFTER_ENTITIES.register(ENGINE::render);
    }

    public static void onAttack(Entity target) {
        ENGINE.onAttack(target);
    }

    public static void onTotem(Entity target) {
        ENGINE.onTotem(target);
    }

    public static MinecraftClient minecraft() {
        return MinecraftClient.getInstance();
    }
}
