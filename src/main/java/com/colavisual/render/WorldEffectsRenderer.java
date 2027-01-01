package com.colavisual.render;

import com.colavisual.module.ModuleManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

public class WorldEffectsRenderer {
    private static final List<JumpCircle> circles = new ArrayList<>();
    private static final List<TrailPoint> trail = new ArrayList<>();
    private static boolean wasOnGround = true;

    public static void tick(MinecraftClient client) {
        if (client.player == null) return;

        if (wasOnGround && !client.player.isOnGround() && client.player.getVelocity().y > 0) {
            if (ModuleManager.isEnabled("Jump Circles")) {
                circles.add(new JumpCircle(client.player.getPos(), System.currentTimeMillis()));
            }
        }
        wasOnGround = client.player.isOnGround();

        if (ModuleManager.isEnabled("Trails")) {
            trail.add(new TrailPoint(client.player.getPos().add(0, 0.1, 0), System.currentTimeMillis()));
        }

        long now = System.currentTimeMillis();
        circles.removeIf(c -> now - c.time > 1200);
        trail.removeIf(t -> now - t.time > 800);
    }

    public static void render(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        MatrixStack matrices = context.matrixStack();
        Vec3d cam = context.camera().getPos();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);

        if (ModuleManager.isEnabled("Jump Circles")) {
            for (JumpCircle c : circles) {
                float progress = (System.currentTimeMillis() - c.time) / 1200.0f;
                float radius = 0.3f + progress * 1.6f;
                float alpha = 1.0f - progress;
                drawRing(matrices, cam, c.pos.add(0, 0.02, 0), radius, 0.9f, 0.1f, 0.15f, alpha);
            }
        }

        if (ModuleManager.isEnabled("Target ESP") && client.targetedEntity != null) {
            Entity target = client.targetedEntity;
            double offsetY = (Math.sin(System.currentTimeMillis() / 250.0) + 1.0) * 0.5 * target.getHeight();
            drawRing(matrices, cam, target.getPos().add(0, offsetY, 0), target.getWidth() * 0.8f + 0.2f, 0.85f, 0.54f, 0.23f, 0.9f);
        }

        if (ModuleManager.isEnabled("China Hat") && !client.options.getPerspective().isFirstPerson()) {
            Vec3d headPos = client.player.getPos().add(0, client.player.getHeight() + 0.05, 0);
            drawCone(matrices, cam, headPos, 0.55f, 0.3f);
        }

        if (ModuleManager.isEnabled("Trails") && trail.size() > 1) {
            drawTrail(matrices, cam);
        }

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    private static void drawRing(MatrixStack matrices, Vec3d cam, Vec3d pos, float radius, float r, float g, float b, float a) {
        matrices.push();
        matrices.translate(pos.x - cam.x, pos.y - cam.y, pos.z - cam.z);
        Matrix4f mat = matrices.peek().getPositionMatrix();

        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.begin(VertexFormat.DrawMode.DEBUG_LINE_STRIP, VertexFormats.POSITION_COLOR);
        for (int i = 0; i != 41; i++) {
            double angle = i * Math.PI * 2 / 40;
            buf.vertex(mat, (float) (Math.cos(angle) * radius), 0, (float) (Math.sin(angle) * radius)).color(r, g, b, a);
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
        matrices.pop();
    }

    private static void drawCone(MatrixStack matrices, Vec3d cam, Vec3d pos, float radius, float height) {
        matrices.push();
        matrices.translate(pos.x - cam.x, pos.y - cam.y, pos.z - cam.z);
        Matrix4f mat = matrices.peek().getPositionMatrix();

        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.begin(VertexFormat.DrawMode.TRIANGLE_FAN, VertexFormats.POSITION_COLOR);
        buf.vertex(mat, 0, height, 0).color(0.9f, 0.1f, 0.15f, 0.85f);
        for (int i = 0; i != 33; i++) {
            double angle = i * Math.PI * 2 / 32;
            buf.vertex(mat, (float) (Math.cos(angle) * radius), 0, (float) (Math.sin(angle) * radius)).color(0.85f, 0.54f, 0.23f, 0.65f);
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
        matrices.pop();
    }

    private static void drawTrail(MatrixStack matrices, Vec3d cam) {
        Matrix4f mat = matrices.peek().getPositionMatrix();
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.begin(VertexFormat.DrawMode.DEBUG_LINE_STRIP, VertexFormats.POSITION_COLOR);
        long now = System.currentTimeMillis();

        for (TrailPoint p : trail) {
            float alpha = 1.0f - ((now - p.time) / 800.0f);
            buf.vertex(mat, (float) (p.pos.x - cam.x), (float) (p.pos.y - cam.y), (float) (p.pos.z - cam.z))
               .color(0.9f, 0.1f, 0.15f, Math.max(0, alpha));
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
    }

    private record JumpCircle(Vec3d pos, long time) {}
    private record TrailPoint(Vec3d pos, long time) {}
}
