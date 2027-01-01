package com.colavisual;

import com.colavisual.module.ModuleManager;
import com.colavisual.render.HudRenderer;
import com.colavisual.ui.ColaMenuScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.util.Random;

public class ColaVisualMod implements ClientModInitializer {
    public static KeyBinding openMenuKey;
    private static final Random random = new Random();
    private static boolean wasOnGround = true;

    private static final DustParticleEffect COLA_RED = new DustParticleEffect(0xE61A27, 1.1f);
    private static final DustParticleEffect COLA_CARAMEL = new DustParticleEffect(0xD98A3C, 0.9f);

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
                if (ModuleManager.isEnabled("Fullbright")) {
                    client.options.getGamma().setValue(15.0);
                }

                if (ModuleManager.isEnabled("Ambient Fireflies")) {
                    double px = client.player.getX() + (random.nextDouble() - 0.5) * 12;
                    double py = client.player.getY() + random.nextDouble() * 4;
                    double pz = client.player.getZ() + (random.nextDouble() - 0.5) * 12;
                    client.world.addParticle(ParticleTypes.END_ROD, px, py, pz, 0, 0.02, 0);
                }

                // Jump Circles
                if (wasOnGround && !client.player.isOnGround() && client.player.getVelocity().y > 0) {
                    if (ModuleManager.isEnabled("Jump Circles")) {
                        Vec3d p = client.player.getPos();
                        for (int i = 0; i != 36; i++) {
                            double angle = i * Math.PI * 2 / 36;
                            double rx = Math.cos(angle) * 1.1;
                            double rz = Math.sin(angle) * 1.1;
                            client.world.addParticle(COLA_RED, p.x + rx, p.y + 0.05, p.z + rz, rx * 0.15, 0.01, rz * 0.15);
                        }
                    }
                }
                wasOnGround = client.player.isOnGround();

                // Trails
                if (ModuleManager.isEnabled("Trails")) {
                    Vec3d p = client.player.getPos();
                    client.world.addParticle(COLA_RED, p.x, p.y + 0.2, p.z, 0, 0.01, 0);
                    client.world.addParticle(COLA_CARAMEL, p.x, p.y + 0.5, p.z, 0, 0.01, 0);
                }

                // Target ESP
                if (ModuleManager.isEnabled("Target ESP") && client.targetedEntity != null) {
                    Entity target = client.targetedEntity;
                    double offsetY = (Math.sin(System.currentTimeMillis() / 200.0) + 1.0) * 0.5 * target.getHeight();
                    for (int i = 0; i != 24; i++) {
                        double angle = i * Math.PI * 2 / 24;
                        double r = target.getWidth() * 0.8 + 0.2;
                        client.world.addParticle(COLA_CARAMEL,
                                target.getX() + Math.cos(angle) * r,
                                target.getY() + offsetY,
                                target.getZ() + Math.sin(angle) * r,
                                0, 0, 0);
                    }
                }

                // China Hat
                if (ModuleManager.isEnabled("China Hat") && !client.options.getPerspective().isFirstPerson()) {
                    Vec3d head = client.player.getPos().add(0, client.player.getHeight() + 0.15, 0);
                    for (int i = 0; i != 20; i++) {
                        double angle = i * Math.PI * 2 / 20;
                        client.world.addParticle(COLA_RED,
                                head.x + Math.cos(angle) * 0.45,
                                head.y,
                                head.z + Math.sin(angle) * 0.45,
                                0, 0, 0);
                    }
                }
            }
        });

        HudRenderCallback.EVENT.register((context, tickCounter) -> HudRenderer.render(context));
    }
}
