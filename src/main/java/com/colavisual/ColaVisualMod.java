package com.colavisual;

import com.colavisual.module.ModuleManager;
import com.colavisual.render.HudRenderer;
import com.colavisual.ui.ColaMenuScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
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

        KeyBinding.Category colaCategory = KeyBinding.Category.create(Identifier.of("colavisual", "main"));
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.colavisual.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                colaCategory
        ));

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient()) {
                if (ModuleManager.isEnabled("Hit Particles")) {
                    for (int i = 0; i != 12; i++) {
                        world.addParticleClient(ParticleTypes.FLAME,
                                entity.getX(), entity.getY() + entity.getHeight() * 0.5, entity.getZ(),
                                (random.nextDouble() - 0.5) * 0.3, random.nextDouble() * 0.2, (random.nextDouble() - 0.5) * 0.3);
                    }
                }
                if (ModuleManager.isEnabled("Hit Sound")) {
                    MinecraftClient mc = MinecraftClient.getInstance();
                    if (mc.player != null) {
                        mc.player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.4f);
                    }
                }
            }
            return ActionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                client.setScreen(new ColaMenuScreen());
            }

            if (client.player != null && client.world != null) {
                double px = client.player.getX();
                double py = client.player.getY();
                double pz = client.player.getZ();

                if (ModuleManager.isEnabled("Fullbright")) {
                    client.options.getGamma().setValue(15.0);
                }

                if (ModuleManager.isEnabled("Ambient Fireflies")) {
                    double fx = px + (random.nextDouble() - 0.5) * 12;
                    double fy = py + random.nextDouble() * 4;
                    double fz = pz + (random.nextDouble() - 0.5) * 12;
                    client.world.addParticleClient(ParticleTypes.END_ROD, fx, fy, fz, 0, 0.02, 0);
                }

                if (wasOnGround && !client.player.isOnGround() && client.player.getVelocity().y > 0) {
                    if (ModuleManager.isEnabled("Jump Circles")) {
                        for (int i = 0; i != 36; i++) {
                            double angle = i * Math.PI * 2 / 36;
                            double rx = Math.cos(angle) * 1.1;
                            double rz = Math.sin(angle) * 1.1;
                            client.world.addParticleClient(COLA_RED, px + rx, py + 0.05, pz + rz, rx * 0.15, 0.01, rz * 0.15);
                        }
                    }
                }
                wasOnGround = client.player.isOnGround();

                if (ModuleManager.isEnabled("Trails")) {
                    client.world.addParticleClient(COLA_RED, px, py + 0.2, pz, 0, 0.01, 0);
                    client.world.addParticleClient(COLA_CARAMEL, px, py + 0.5, pz, 0, 0.01, 0);
                }

                if (ModuleManager.isEnabled("Target ESP") && client.targetedEntity != null) {
                    Entity target = client.targetedEntity;
                    double offsetY = (Math.sin(System.currentTimeMillis() / 200.0) + 1.0) * 0.5 * target.getHeight();
                    for (int i = 0; i != 24; i++) {
                        double angle = i * Math.PI * 2 / 24;
                        double r = target.getWidth() * 0.8 + 0.2;
                        client.world.addParticleClient(COLA_CARAMEL,
                                target.getX() + Math.cos(angle) * r,
                                target.getY() + offsetY,
                                target.getZ() + Math.sin(angle) * r,
                                0, 0, 0);
                    }
                }

                if (ModuleManager.isEnabled("China Hat") && !client.options.getPerspective().isFirstPerson()) {
                    double headY = py + client.player.getHeight() + 0.15;
                    for (int i = 0; i != 20; i++) {
                        double angle = i * Math.PI * 2 / 20;
                        client.world.addParticleClient(COLA_RED,
                                px + Math.cos(angle) * 0.45,
                                headY,
                                pz + Math.sin(angle) * 0.45,
                                0, 0, 0);
                    }
                }
            }
        });

        HudElementRegistry.addLast(Identifier.of("colavisual", "hud"), (context, tickCounter) -> HudRenderer.render(context));
    }
}
