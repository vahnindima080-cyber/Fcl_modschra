package dev.fclvisual.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Small touch-friendly controls for vanilla render-distance options. */
public final class DistanceSettingsScreen extends Screen {
    private static final int PANEL_WIDTH = 300;
    private static final int PANEL_HEIGHT = 190;

    public DistanceSettingsScreen() {
        super(Component.literal("WOLFDLC - Distances"));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        int x = (width - PANEL_WIDTH) / 2;
        int y = (height - PANEL_HEIGHT) / 2;
        int right = x + PANEL_WIDTH;

        g.fill(0, 0, width, height, 0xAA000000);
        g.fill(x, y, right, y + PANEL_HEIGHT, 0xF0181818);
        g.fill(x, y, right, y + 2, 0xFF888888);
        g.drawString(font, "WOLFDLC  /  DISTANCE CONTROL", x + 14, y + 13, 0xFFFFFFFF, false);
        g.drawString(font, "Изменения применяются сразу и сохраняются Minecraft.", x + 14, y + 32, 0xFFAAAAAA, false);

        drawSetting(g, x, y + 61, "Дальность чанков", mc.options.renderDistance().get() + " чанков");
        drawSetting(g, x, y + 96, "Дальность существ", Math.round(mc.options.entityDistanceScaling().get() * 100) + "%");
        drawSetting(g, x, y + 131, "Дальность симуляции", mc.options.simulationDistance().get() + " чанков");

        g.drawString(font, "Нажми - или +. ESC — закрыть.", x + 14, y + 169, 0xFF888888, false);
        super.render(g, mouseX, mouseY, partialTick);
    }

    private void drawSetting(GuiGraphics g, int x, int y, String label, String value) {
        g.fill(x + 12, y, x + PANEL_WIDTH - 12, y + 27, 0xFF292929);
        g.drawString(font, label, x + 20, y + 9, 0xFFE8E8E8, false);
        g.drawString(font, value, x + 158, y + 9, 0xFFCCCCCC, false);
        drawButton(g, x + PANEL_WIDTH - 65, y + 4, "-");
        drawButton(g, x + PANEL_WIDTH - 36, y + 4, "+");
    }

    private void drawButton(GuiGraphics g, int x, int y, String text) {
        g.fill(x, y, x + 22, y + 19, 0xFF555555);
        g.drawCenteredString(font, text, x + 11, y + 6, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubleClick) {
        if (click.button() != 0) return super.mouseClicked(click, doubleClick);
        Minecraft mc = Minecraft.getInstance();
        int x = (width - PANEL_WIDTH) / 2;
        int y = (height - PANEL_HEIGHT) / 2;
        double mx = click.x();
        double my = click.y();
        int[] rows = {y + 61, y + 96, y + 131};
        for (int i = 0; i < rows.length; i++) {
            int rowY = rows[i];
            if (my < rowY || my > rowY + 27) continue;
            boolean plus = mx >= x + PANEL_WIDTH - 36 && mx <= x + PANEL_WIDTH - 14;
            boolean minus = mx >= x + PANEL_WIDTH - 65 && mx <= x + PANEL_WIDTH - 43;
            if (!plus && !minus) continue;
            int delta = plus ? 1 : -1;
            switch (i) {
                case 0 -> mc.options.renderDistance().set(
                        Math.max(2, Math.min(32, mc.options.renderDistance().get() + delta)));
                case 1 -> mc.options.entityDistanceScaling().set(
                        Math.max(0.5, Math.min(5.0, mc.options.entityDistanceScaling().get() + delta * 0.25)));
                case 2 -> mc.options.simulationDistance().set(
                        Math.max(5, Math.min(32, mc.options.simulationDistance().get() + delta)));
            }
            return true;
        }
        return super.mouseClicked(click, doubleClick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
