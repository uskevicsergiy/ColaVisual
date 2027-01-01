package com.colavisual;

import com.colavisual.module.ModuleManager;
import com.colavisual.render.HudRenderer;
import com.colavisual.render.WorldEffectsRenderer;
import com.colavisual.ui.ColaMenuScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;

import java.util.Random;

public class ColaVisualMod implements ClientModInitializer {
    public static KeyBinding openMenuKey;
    private static final Random random = new Random();

    @Override
    public void onInitializeClient() {
        ModuleManager.init();

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.colavisual.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.colavisual"
        ));

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient) {
                if (ModuleManager.isEnabled("Hit Particles")) {
                    for (int i = 0; i != 12; i++) {
                        world.addParticle(ParticleTypes.FLAME,
                                entity.getX(), entity.getY() + entity.getHeight() * 0.5, entity.getZ(),
                                (random.nextDouble() - 0.5) * 0.3, random.nextDouble() * 0.2, (random.nextDouble() - 0.5) * 0.3);
                    }
                }
                if (ModuleManager.isEnabled("Hit Sound")) {
                    player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.4f);
                }
            }
            return ActionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                client.setScreen(new ColaMenuScreen());
            }

            if (client.player != null && client.world != null) {
                WorldEffectsRenderer.tick(client);

                if (ModuleManager.isEnabled("Fullbright")) {
                    client.options.getGamma().setValue(15.0);
                }

                if (ModuleManager.isEnabled("Ambient Fireflies")) {
                    double px = client.player.getX() + (random.nextDouble() - 0.5) * 12;
                    double py = client.player.getY() + random.nextDouble() * 4;
                    double pz = client.player.getZ() + (random.nextDouble() - 0.5) * 12;
                    client.world.addParticle(ParticleTypes.END_ROD, px, py, pz, 0, 0.02, 0);
                }
            }
        });

        HudRenderCallback.EVENT.register((context, tickCounter) -> HudRenderer.render(context));
        WorldRenderEvents.AFTER_ENTITIES.register(WorldEffectsRenderer::render);
    }
}
