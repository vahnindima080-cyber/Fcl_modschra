package dev.fclvisual.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class FclVisualScreen extends Screen {
    public FclVisualScreen() {
        super(Component.literal("FCL Visual Client"));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int panelWidth = Math.min(360, this.width - 32);
        int panelHeight = Math.min(230, this.height - 32);
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;
        int right = left + panelWidth;
        int bottom = top + panelHeight;

        graphics.fill(0, 0, this.width, this.height, 0x99060912);
        graphics.fill(left, top, right, bottom, 0xFF111827);
        graphics.fill(left, top, right, top + 3, 0xFF2583F5);

        graphics.drawString(this.font, "FCL VISUAL CLIENT", left + 18, top + 17, 0xFFFFFFFF, false);
        graphics.drawString(this.font, "Version 0.1.1  |  Right Shift - close", left + 18, top + 34, 0xFF9CA3AF, false);
        graphics.fill(left + 16, top + 55, right - 16, top + 56, 0xFF334155);

        graphics.drawString(this.font, "VISUAL SETTINGS", left + 18, top + 70, 0xFF60A5FA, false);
        graphics.drawString(this.font, "Weather override", left + 22, top + 96, 0xFFE5E7EB, false);
        graphics.drawString(this.font, "Coming soon", right - 105, top + 96, 0xFF9CA3AF, false);
        graphics.drawString(this.font, "Sky customization", left + 22, top + 122, 0xFFE5E7EB, false);
        graphics.drawString(this.font, "Coming soon", right - 105, top + 122, 0xFF9CA3AF, false);
        graphics.drawString(this.font, "Hand position", left + 22, top + 148, 0xFFE5E7EB, false);
        graphics.drawString(this.font, "Coming soon", right - 105, top + 148, 0xFF9CA3AF, false);

        graphics.fill(left + 16, bottom - 42, right - 16, bottom - 41, 0xFF334155);
        graphics.drawCenteredString(this.font, "Client-side visual mod for Fabric", this.width / 2, bottom - 27, 0xFF9CA3AF);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
