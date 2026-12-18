package dev.rosesdlc.client.gui;

import dev.rosesdlc.client.config.ClientConfig;
import dev.rosesdlc.client.module.ClientModule;
import dev.rosesdlc.client.module.ModuleCategory;
import dev.rosesdlc.client.module.ModuleManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class ClickGuiScreen extends Screen {
    private static final int PANEL = 0xE91A1019;
    private static final int CARD = 0xD92A1A29;
    private static final int ACCENT = 0xFFE85A9B;
    private static final int TEXT = 0xFFF7EAF1;
    private static final int MUTED = 0xFFB99AAA;
    private static final int COLUMN_WIDTH = 132;
    private static final int COLUMN_GAP = 9;
    private static final int TOP = 54;
    private static final int ROW_HEIGHT = 23;

    public ClickGuiScreen() {
        super(Component.literal("ROSESDLC"));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        renderBackground(graphics, mouseX, mouseY, delta);
        int panelWidth = 5 * COLUMN_WIDTH + 4 * COLUMN_GAP + 32;
        int panelHeight = Math.min(height - 48, 430);
        int left = (width - panelWidth) / 2;
        int top = (height - panelHeight) / 2;

        graphics.fill(left, top, left + panelWidth, top + panelHeight, PANEL);
        graphics.fill(left, top, left + panelWidth, top + 2, ACCENT);
        graphics.drawString(font, "rosesdlc", left + 15, top + 13, TEXT, false);
        graphics.drawString(font, "1.21.11", left + 91, top + 13, MUTED, false);
        graphics.drawString(font, "Inventory", left + panelWidth - 72, top + 13, TEXT, false);

        int contentTop = top + TOP;
        int availableHeight = panelHeight - TOP - 39;
        for (int c = 0; c < ModuleCategory.values().length; c++) {
            ModuleCategory category = ModuleCategory.values()[c];
            int x = left + 16 + c * (COLUMN_WIDTH + COLUMN_GAP);
            graphics.drawString(font, category.title(), x + 4, top + 36, ACCENT, false);
            List<ClientModule> modules = ModuleManager.in(category);
            int visible = Math.min(modules.size(), Math.max(0, (availableHeight - 8) / ROW_HEIGHT));
            for (int i = 0; i < visible; i++) {
                ClientModule module = modules.get(i);
                int y = contentTop + i * ROW_HEIGHT;
                graphics.fill(x, y, x + COLUMN_WIDTH, y + 19, module.enabled() ? 0xE65A2945 : CARD);
                graphics.drawString(font, module.name(), x + 7, y + 6, module.enabled() ? TEXT : MUTED, false);
                if (module.enabled()) graphics.fill(x + COLUMN_WIDTH - 5, y + 5, x + COLUMN_WIDTH - 2, y + 14, ACCENT);
            }
        }
        graphics.drawString(font, "Поиск", left + 16, top + panelHeight - 22, MUTED, false);
        graphics.drawString(font, "Доп. возможности — CTRL + G (удержать)", left + 84, top + panelHeight - 22, MUTED, false);
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int panelWidth = 5 * COLUMN_WIDTH + 4 * COLUMN_GAP + 32;
        int panelHeight = Math.min(height - 48, 430);
        int left = (width - panelWidth) / 2;
        int top = (height - panelHeight) / 2;
        int contentTop = top + TOP;
        int availableHeight = panelHeight - TOP - 39;
        for (int c = 0; c < ModuleCategory.values().length; c++) {
            int x = left + 16 + c * (COLUMN_WIDTH + COLUMN_GAP);
            List<ClientModule> modules = ModuleManager.in(ModuleCategory.values()[c]);
            int visible = Math.min(modules.size(), Math.max(0, (availableHeight - 8) / ROW_HEIGHT));
            for (int i = 0; i < visible; i++) {
                int y = contentTop + i * ROW_HEIGHT;
                if (mouseX >= x && mouseX <= x + COLUMN_WIDTH && mouseY >= y && mouseY <= y + 19) {
                    if (button == 0) {
                        modules.get(i).toggle();
                        ClientConfig.save();
                    }
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void onClose() {
        ClientConfig.save();
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
