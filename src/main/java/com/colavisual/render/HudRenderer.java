package com.colavisual.render;

import com.colavisual.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;

public class HudRenderer {
    public static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;

        int screenW = client.getWindow().getScaledWidth();
        int screenH = client.getWindow().getScaledHeight();

        if (ModuleManager.isEnabled("Dynamic Island")) {
            String info = "COLA VISUAL  |  " + client.getCurrentFps() + " FPS";
            int boxW = client.textRenderer.getWidth(info) + 20;
            int boxX = (screenW - boxW) / 2;
            context.fill(boxX, 6, boxX + boxW, 22, 0xDD140906);
            context.fill(boxX, 6, boxX + boxW, 8, 0xFFE61A27);
            context.drawCenteredTextWithShadow(client.textRenderer, info, screenW / 2, 11, 0xFFFFFFFF);
        }

        if (ModuleManager.isEnabled("Coordinates")) {
            String coords = String.format("XYZ: %d, %d, %d",
                    client.player.getBlockX(), client.player.getBlockY(), client.player.getBlockZ());
            context.fill(6, 6, client.textRenderer.getWidth(coords) + 14, 20, 0xBB140906);
            context.drawTextWithShadow(client.textRenderer, coords, 10, 9, 0xFFD98A3C);
        }

        if (ModuleManager.isEnabled("Keystrokes")) {
            int kx = 10, ky = 28;
            drawKey(context, client, "W", kx + 20, ky, 18, client.options.forwardKey.isPressed());
            drawKey(context, client, "A", kx, ky + 20, 18, client.options.leftKey.isPressed());
            drawKey(context, client, "S", kx + 20, ky + 20, 18, client.options.backKey.isPressed());
            drawKey(context, client, "D", kx + 40, ky + 20, 18, client.options.rightKey.isPressed());
            drawKey(context, client, "LMB", kx, ky + 40, 28, client.options.attackKey.isPressed());
            drawKey(context, client, "RMB", kx + 30, ky + 40, 28, client.options.useKey.isPressed());
        }

        if (ModuleManager.isEnabled("Target HUD") && client.targetedEntity instanceof LivingEntity target) {
            int tx = screenW / 2 + 15;
            int ty = screenH / 2 + 10;
            float ratio = Math.min(1.0f, Math.max(0.0f, target.getHealth() / target.getMaxHealth()));
            context.fill(tx, ty, tx + 110, ty + 32, 0xDD140906);
            context.drawTextWithShadow(client.textRenderer, target.getName().getString(), tx + 6, ty + 5, 0xFFFFFFFF);
            context.fill(tx + 6, ty + 18, tx + 104, ty + 25, 0xFF3A1A15);
            context.fill(tx + 6, ty + 18, tx + 6 + (int) (98 * ratio), ty + 25, 0xFFE61A27);
        }

        if (ModuleManager.isEnabled("Custom Crosshair")) {
            int cx = screenW / 2, cy = screenH / 2;
            context.fill(cx - 4, cy, cx + 5, cy + 1, 0xFFE61A27);
            context.fill(cx, cy - 4, cx + 1, cy + 5, 0xFFE61A27);
        }

        if (ModuleManager.isEnabled("Armor HUD")) {
            int ax = screenW / 2 + 10;
            int ay = screenH - 55;
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            for (EquipmentSlot slot : slots) {
                ItemStack armor = client.player.getEquippedStack(slot);
                if (!armor.isEmpty()) {
                    context.drawItem(armor, ax, ay);
                    context.drawStackOverlay(client.textRenderer, armor, ax, ay);
                    ax += 18;
                }
            }
        }

        if (ModuleManager.isEnabled("Potion HUD")) {
            int py = screenH / 2 - 30;
            for (StatusEffectInstance effect : client.player.getStatusEffects()) {
                String name = effect.getEffectType().value().getName().getString() + " (" + (effect.getDuration() / 20) + "s)";
                int w = client.textRenderer.getWidth(name) + 10;
                context.fill(screenW - w - 6, py, screenW - 6, py + 14, 0xBB140906);
                context.drawTextWithShadow(client.textRenderer, name, screenW - w - 1, py + 3, 0xFFD98A3C);
                py += 16;
            }
        }
    }

    private static void drawKey(DrawContext ctx, MinecraftClient client, String label, int x, int y, int w, boolean pressed) {
        ctx.fill(x, y, x + w, y + 18, pressed ? 0xFFE61A27 : 0xBB140906);
        ctx.drawCenteredTextWithShadow(client.textRenderer, label, x + w / 2, y + 5, 0xFFFFFFFF);
    }
}
