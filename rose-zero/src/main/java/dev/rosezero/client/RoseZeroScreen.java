package dev.rosezero.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class RoseZeroScreen extends Screen {
    private static final int PANEL_W = 620;
    private static final int PANEL_H = 390;
    private static final List<String> CATEGORIES = List.of(
            "Combat", "Render", "HUD", "Utility", "NoRender", "Misc", "Config"
    );

    private static final Map<String, String> DESCRIPTIONS = Map.ofEntries(
            Map.entry("TriggerBot", "Practice trigger helper (toggle only in this build)."),
            Map.entry("Jump Reset", "Practice movement helper."),
            Map.entry("WTap", "Practice sprint-reset helper."),
            Map.entry("ReachSwap", "Switches configured reach profiles."),
            Map.entry("Target ESP", "Highlights nearby player entities."),
            Map.entry("Fullbright", "Raises world brightness."),
            Map.entry("Tracers", "Draws lines toward player entities."),
            Map.entry("Nametags", "Improves player name labels."),
            Map.entry("Glow", "Adds an outline to selected entities."),
            Map.entry("Chams", "Changes entity rendering style."),
            Map.entry("HitColor", "Changes the hit flash color."),
            Map.entry("Trail", "Shows a short movement trail."),
            Map.entry("Watermark", "Displays the ROSE / ZERO watermark."),
            Map.entry("ArrayList", "Shows enabled modules on screen."),
            Map.entry("Coordinates", "Displays current coordinates."),
            Map.entry("TargetHUD", "Displays information about a selected target."),
            Map.entry("Armor HUD", "Displays equipped armor."),
            Map.entry("FPS / Ping", "Displays performance and connection data."),
            Map.entry("AutoEat", "Food reminder / automatic eating setting."),
            Map.entry("AutoTotem", "Totem status helper."),
            Map.entry("AutoSprint", "Sprint convenience setting."),
            Map.entry("AutoRespawn", "Respawn convenience setting."),
            Map.entry("AutoTool", "Tool selection helper."),
            Map.entry("Fire Overlay", "Hides the fire overlay."),
            Map.entry("Hurt Camera", "Reduces hurt-camera shake."),
            Map.entry("Particles", "Reduces selected particle effects."),
            Map.entry("Rain / Snow", "Hides weather rendering."),
            Map.entry("Fog", "Reduces fog rendering."),
            Map.entry("Explosion Flash", "Hides explosion flash effects."),
            Map.entry("Underwater Overlay", "Reduces underwater overlay effects.")
    );

    private final Map<String, Boolean> enabled = new HashMap<>();
    private String category = "Render";
    private String selected = "";
    private int panelX;
    private int panelY;
    private int dragX;
    private int dragY;
    private boolean dragging;

    public RoseZeroScreen() {
        super(Text.literal("ROSE / ZERO"));
        enabled.putAll(RoseZeroConfig.load());
    }

    @Override
    protected void init() {
        int w = Math.min(PANEL_W, width - 16);
        int h = Math.min(PANEL_H, height - 16);
        panelX = Math.max(8, (width - w) / 2);
        panelY = Math.max(8, (height - h) / 2);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x66090010);
        int w = Math.min(PANEL_W, width - 16);
        int h = Math.min(PANEL_H, height - 16);
        int x = Math.max(8, Math.min(panelX, width - w - 8));
        int y = Math.max(8, Math.min(panelY, height - h - 8));
        panelX = x;
        panelY = y;

        ctx.fill(x - 3, y - 3, x + w + 3, y + h + 3, 0x44F2A9CC);
        ctx.fill(x, y, x + w, y + h, 0xE817171E);
        ctx.fill(x, y, x + w, y + 42, 0xEE211D27);
        ctx.fill(x, y, x + w, y + 1, 0x99F1C9DD);
        ctx.drawText(textRenderer, "✿  ROSE / ZERO", x + 16, y + 14, 0xFFF7EAF1, false);
        ctx.drawText(textRenderer, "VISUAL CLIENT  ·  0.1.0", x + 150, y + 15, 0xFFBBAAB7, false);
        ctx.drawText(textRenderer, "RIGHT SHIFT  ·  CLOSE", x + w - 145, y + 15, 0xFFF0DCE7, false);

        int sideW = Math.min(148, w / 3);
        ctx.fill(x + 8, y + 50, x + sideW, y + h - 12, 0x663B303D);
        int cy = y + 62;
        for (String cat : CATEGORIES) {
            boolean active = cat.equals(category);
            if (active) {
                ctx.fill(x + 13, cy - 5, x + sideW - 5, cy + 19, 0x88D58BAF);
                ctx.fill(x + 13, cy - 5, x + 16, cy + 19, 0xFFFFD8E9);
            }
            ctx.drawText(textRenderer, cat, x + 25, cy + 2,
                    active ? 0xFFEAC6D9 : 0xFFBDB4BF, false);
            cy += 34;
        }

        int contentX = x + sideW + 12;
        int contentW = w - sideW - 24;
        ctx.drawText(textRenderer, category, contentX + 4, y + 57, 0xFFFFF3F8, false);
        ctx.drawText(textRenderer, "Tap a card to enable / disable", contentX + 4, y + 72, 0xFFB7AAB5, false);

        List<String> modules = modulesFor(category);
        int cardW = (contentW - 16) / 2;
        int rowH = 62;
        int startY = y + 96;
        String hovered = null;
        for (int i = 0; i < modules.size(); i++) {
            int col = i % 2;
            int row = i / 2;
            int cx = contentX + col * (cardW + 8);
            int top = startY + row * rowH;
            String name = modules.get(i);
            boolean on = enabled.getOrDefault(name, false);
            boolean over = mouseX >= cx && mouseX <= cx + cardW
                    && mouseY >= top && mouseY <= top + 54;
            if (over) hovered = name;

            ctx.fill(cx, top, cx + cardW, top + 54, on ? 0xCC473747 : 0xAA292630);
            ctx.fill(cx, top, cx + 2, top + 54, on ? 0xFFFFD8E9 : 0x665E5360);
            ctx.drawText(textRenderer, name, cx + 12, top + 9, 0xFFF8F1F6, false);
            ctx.drawText(textRenderer, on ? "ENABLED" : "DISABLED", cx + 12, top + 29,
                    on ? 0xFFFFCDE2 : 0xFFB8ABB6, false);
            ctx.fill(cx + cardW - 34, top + 18, cx + cardW - 12, top + 31,
                    on ? 0xFFE8B6CF : 0xFF5A505C);
            ctx.fill(on ? cx + cardW - 21 : cx + cardW - 31, top + 20,
                    on ? cx + cardW - 13 : cx + cardW - 23, top + 29, 0xFFF9F2F6);
        }

        int footerY = y + h - 30;
        ctx.fill(contentX, footerY - 5, x + w - 12, footerY + 18, 0x662D2731);
        ctx.drawText(textRenderer, "ROSE / ZERO  ·  TOUCH READY", contentX + 10, footerY + 2,
                0xFFEAC6D9, false);

        if (hovered != null) {
            String description = DESCRIPTIONS.getOrDefault(hovered, "Client module setting.");
            int tipW = Math.min(textRenderer.getWidth(description) + 14, width - 12);
            int tipX = Math.max(6, Math.min(mouseX + 10, width - tipW - 6));
            int tipY = Math.max(6, Math.min(mouseY + 12, height - 24));
            ctx.fill(tipX, tipY, tipX + tipW, tipY + 18, 0xF02B252F);
            ctx.drawText(textRenderer, description, tipX + 7, tipY + 5, 0xFFF7EAF1, false);
        }
        super.render(ctx, mouseX, mouseY, delta);
    }

    private List<String> modulesFor(String c) {
        return switch (c) {
            case "Combat" -> List.of("TriggerBot", "Jump Reset", "WTap", "ReachSwap");
            case "Render" -> List.of("Target ESP", "Fullbright", "Tracers", "Nametags",
                    "Glow", "Chams", "HitColor", "Trail");
            case "HUD" -> List.of("Watermark", "ArrayList", "Coordinates", "TargetHUD",
                    "Armor HUD", "FPS / Ping");
            case "Utility" -> List.of("AutoEat", "AutoTotem", "AutoSprint", "AutoRespawn", "AutoTool");
            case "NoRender" -> List.of("Fire Overlay", "Hurt Camera", "Particles", "Rain / Snow",
                    "Fog", "Explosion Flash", "Underwater Overlay");
            case "Misc" -> List.of("ClickGUI", "Profiles", "Keybinds");
            default -> List.of("Save Config", "Load Config", "Reset Config");
        };
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();
        int w = Math.min(PANEL_W, width - 16);
        int h = Math.min(PANEL_H, height - 16);
        int x = panelX;
        int y = panelY;
        if (button == 0 && mouseY >= y && mouseY <= y + 42 && mouseX >= x && mouseX <= x + w) {
            dragging = true;
            dragX = (int) mouseX - x;
            dragY = (int) mouseY - y;
            return true;
        }

        int sideW = Math.min(148, w / 3);
        if (button == 0 && mouseX >= x + 8 && mouseX <= x + sideW
                && mouseY >= y + 55 && mouseY <= y + h - 35) {
            int index = Math.max(0, Math.min(CATEGORIES.size() - 1, ((int) mouseY - (y + 57)) / 34));
            category = CATEGORIES.get(index);
            selected = "";
            return true;
        }

        if (button == 0) {
            int contentX = x + sideW + 12;
            int contentW = w - sideW - 24;
            int cardW = (contentW - 16) / 2;
            int col = ((int) mouseX - contentX) / (cardW + 8);
            int row = ((int) mouseY - (y + 96)) / 62;
            int index = row * 2 + col;
            List<String> modules = modulesFor(category);
            if (mouseX >= contentX && col >= 0 && col < 2 && row >= 0
                    && mouseY >= y + 96 && index >= 0 && index < modules.size()) {
                String module = modules.get(index);
                enabled.put(module, !enabled.getOrDefault(module, false));
                RoseZeroConfig.save(enabled);
                selected = module;
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (dragging && click.button() == 0) {
            panelX += (int) Math.round(offsetX);
            panelY += (int) Math.round(offsetY);
            return true;
        }
        return super.mouseDragged(click, offsetX, offsetY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (click.button() == 0) dragging = false;
        return super.mouseReleased(click);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
