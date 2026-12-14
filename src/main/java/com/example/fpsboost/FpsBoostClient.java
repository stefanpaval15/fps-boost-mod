package com.example.fpsboost;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/**
 * Press J (rebindable in Controls) to toggle low-cost video settings.
 * Your original settings are remembered and restored when you toggle off.
 */
public class FpsBoostClient implements ClientModInitializer {

    private static KeyBinding toggleKey;
    private static boolean active = false;
    private static final List<Runnable> restore = new ArrayList<>();

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.fpsboost.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_J,
                "key.categories.fpsboost"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                toggle(client);
            }
        });
    }

    /** Changes a setting and remembers the old value so it can be restored. */
    private static <T> void set(SimpleOption<T> opt, T value) {
        T old = opt.getValue();
        opt.setValue(value);
        restore.add(() -> opt.setValue(old));
    }

    /** Sets an enum setting to its last value (for particles, that is MINIMAL). */
    private static <E extends Enum<E>> void setLast(SimpleOption<E> opt) {
        E[] all = opt.getValue().getDeclaringClass().getEnumConstants();
        set(opt, all[all.length - 1]);
    }

    private static void toggle(MinecraftClient client) {
        GameOptions o = client.options;

        if (!active) {
            restore.clear();
            set(o.getViewDistance(), 8);
            set(o.getSimulationDistance(), 5);
            setLast(o.getParticles());
            set(o.getGraphicsMode(), GraphicsMode.FAST);
            set(o.getEntityShadows(), false);
            set(o.getAo(), false);
            set(o.getBiomeBlendRadius(), 0);
            set(o.getCloudRenderMode(), CloudRenderMode.OFF);
            set(o.getEntityDistanceScaling(), 0.5);
            set(o.getMaxFps(), 260); // 260 = unlimited
            set(o.getEnableVsync(), false);
            set(o.getMipmapLevels(), 0);
            active = true;
        } else {
            for (Runnable r : restore) {
                r.run();
            }
            restore.clear();
            active = false;
        }

        o.write();

        if (client.player != null) {
            client.player.sendMessage(
                    Text.translatable(active ? "message.fpsboost.on" : "message.fpsboost.off"),
                    true);
        }
    }
}
