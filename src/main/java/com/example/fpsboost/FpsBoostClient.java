package com.example.fpsboost;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/**
 * Press J (rebindable in Controls) to toggle low-cost video settings.
 * Your original settings are remembered and restored when you toggle off.
 */
public class FpsBoostClient implements ClientModInitializer {

    private static KeyBinding toggleKey;
    private static boolean active = false;
    private static Saved saved;

    /** Snapshot of the settings we change, so we can restore them. */
    private record Saved(
            int viewDistance,
            int simulationDistance,
            ParticlesMode particles,
            GraphicsMode graphics,
            boolean entityShadows,
            boolean ao,
            int biomeBlend,
            CloudRenderMode clouds,
            double entityDistance,
            int maxFps,
            boolean vsync,
            int mipmaps
    ) {}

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

    private static void toggle(MinecraftClient client) {
        GameOptions o = client.options;

        if (!active) {
            saved = new Saved(
                    o.getViewDistance().getValue(),
                    o.getSimulationDistance().getValue(),
                    o.getParticles().getValue(),
                    o.getGraphicsMode().getValue(),
                    o.getEntityShadows().getValue(),
                    o.getAo().getValue(),
                    o.getBiomeBlendRadius().getValue(),
                    o.getCloudRenderMode().getValue(),
                    o.getEntityDistanceScaling().getValue(),
                    o.getMaxFps().getValue(),
                    o.getEnableVsync().getValue(),
                    o.getMipmapLevels().getValue()
            );

            o.getViewDistance().setValue(8);
            o.getSimulationDistance().setValue(5);
            o.getParticles().setValue(ParticlesMode.MINIMAL);
            o.getGraphicsMode().setValue(GraphicsMode.FAST);
            o.getEntityShadows().setValue(false);
            o.getAo().setValue(false);
            o.getBiomeBlendRadius().setValue(0);
            o.getCloudRenderMode().setValue(CloudRenderMode.OFF);
            o.getEntityDistanceScaling().setValue(0.5);
            o.getMaxFps().setValue(260); // 260 = unlimited
            o.getEnableVsync().setValue(false);
            o.getMipmapLevels().setValue(0);
            active = true;
        } else {
            if (saved != null) {
                o.getViewDistance().setValue(saved.viewDistance());
                o.getSimulationDistance().setValue(saved.simulationDistance());
                o.getParticles().setValue(saved.particles());
                o.getGraphicsMode().setValue(saved.graphics());
                o.getEntityShadows().setValue(saved.entityShadows());
                o.getAo().setValue(saved.ao());
                o.getBiomeBlendRadius().setValue(saved.biomeBlend());
                o.getCloudRenderMode().setValue(saved.clouds());
                o.getEntityDistanceScaling().setValue(saved.entityDistance());
                o.getMaxFps().setValue(saved.maxFps());
                o.getEnableVsync().setValue(saved.vsync());
                o.getMipmapLevels().setValue(saved.mipmaps());
            }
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
