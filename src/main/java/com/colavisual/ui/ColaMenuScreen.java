package com.colavisual.ui;

import com.colavisual.module.Category;
import com.colavisual.module.Module;
import com.colavisual.module.ModuleManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.List;

public class ColaMenuScreen extends Screen {
    private Category selectedCategory = Category.HUD;
    private final int guiWidth = 420;
    private final int guiHeight = 250;
    private final int sidebarWidth = 115;

    public ColaMenuScreen() {
        super(Text.literal("Cola Visual"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int x = (this.width - guiWidth) / 2;
        int y = (this.height - guiHeight) / 2;

        context.fill(0, 0, this.width, this.height, 0x77000000);
        context.fill(x, y, x + guiWidth, y + guiHeight, 0xF2140906);
        drawBorder(context, x, y, guiWidth, guiHeight, 0xFFD98A3C);

        context.fill(x + 1, y + 1, x + sidebarWidth, y + guiHeight - 1, 0xFF0E0504);
        context.fill(x + sidebarWidth, y + 1, x + sidebarWidth + 1, y + guiHeight - 1, 0x55D98A3C);

        context.fill(x + 12, y + 14, x + 28, y + 30, 0xFFE61A27);
        context.drawTextWithShadow(this.textRenderer, "§lCOLA", x + 34, y + 14, 0xFFFFFFFF);
        context.drawTextWithShadow(this.textRenderer, "VISUAL 1.21.11", x + 34, y + 24, 0xFFD98A3C);

        int catY = y + 48;
        for (Category cat : Category.values()) {
            boolean active = (cat == selectedCategory);
            if (active) {
                context.fill(x + 8, catY - 3, x + sidebarWidth - 8, catY + 15, 0x33E61A27);
                context.fill(x + 8, catY - 3, x + 11, catY + 15, 0xFFE61A27);
            }
            int textColor = active ? 0xFFFFFFFF : 0xFFAAAAAA;
            context.drawTextWithShadow(this.textRenderer, cat.label, x + 16, catY + 2, textColor);
            catY += 24;
        }

        List<Module> modules = ModuleManager.getByCategory(selectedCategory);
        int contentX = x + sidebarWidth + 12;
        int contentY = y + 14;
        int cardW = 138;
        int cardH = 38;

        for (int i = 0; i != modules.size(); i++) {
            Module mod = modules.get(i);
            int col = i % 2;
            int row = i / 2;
            int cardX = contentX + col * (cardW + 8);
            int cardY = contentY + row * (cardH + 8);

            boolean hovered = mouseX >= cardX && mouseX <= cardX + cardW && mouseY >= cardY && mouseY <= cardY + cardH;
            int bg = mod.enabled ? 0xFF26100B : (hovered ? 0xFF1D0D09 : 0xFF180A07);

            context.fill(cardX, cardY, cardX + cardW, cardY + cardH, bg);
            drawBorder(context, cardX, cardY, cardW, cardH, mod.enabled ? 0xFFE61A27 : 0x44D98A3C);

            context.drawTextWithShadow(this.textRenderer, mod.name, cardX + 8, cardY + 7, 0xFFFFFFFF);

            int pillX = cardX + cardW - 24;
            int pillY = cardY + 7;
            context.fill(pillX, pillY, pillX + 16, pillY + 8, mod.enabled ? 0xFFE61A27 : 0xFF3A2520);
            int knobX = mod.enabled ? pillX + 9 : pillX + 1;
            context.fill(knobX, pillY + 1, knobX + 6, pillY + 7, 0xFFFFFFFF);

            String shortDesc = mod.description.length() > 22 ? mod.description.substring(0, 21) + "..." : mod.description;
            context.drawTextWithShadow(this.textRenderer, shortDesc, cardX + 8, cardY + 22, 0xFF9E8B82);
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int x = (this.width - guiWidth) / 2;
            int y = (this.height - guiHeight) / 2;

            int catY = y + 48;
            for (Category cat : Category.values()) {
                if (mouseX >= x + 8 && mouseX <= x + sidebarWidth - 8 && mouseY >= catY - 3 && mouseY <= catY + 15) {
                    selectedCategory = cat;
                    return true;
                }
                catY += 24;
            }

            List<Module> modules = ModuleManager.getByCategory(selectedCategory);
            int contentX = x + sidebarWidth + 12;
            int contentY = y + 14;
            int cardW = 138;
            int cardH = 38;

            for (int i = 0; i != modules.size(); i++) {
                int col = i % 2;
                int row = i / 2;
                int cardX = contentX + col * (cardW + 8);
                int cardY = contentY + row * (cardH + 8);

                if (mouseX >= cardX && mouseX <= cardX + cardW && mouseY >= cardY && mouseY <= cardY + cardH) {
                    modules.get(i).toggle();
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void drawBorder(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x, y, x + w, y + 1, color);
        ctx.fill(x, y + h - 1, x + w, y + h, color);
        ctx.fill(x, y, x + 1, y + h, color);
        ctx.fill(x + w - 1, y, x + w, y + h, color);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
