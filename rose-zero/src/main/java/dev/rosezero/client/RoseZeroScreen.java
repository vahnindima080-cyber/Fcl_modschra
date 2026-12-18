package dev.rosezero.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Style;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class RoseZeroScreen extends Screen {
    private static final int PANEL_W = 570;
    private static final int PANEL_H = 340;
    private static final Identifier FONT = Identifier.of("rosezero", "default");
    private static final List<String> CATEGORIES = List.of("Combat", "Render", "HUD", "Utility", "NoRender", "Misc", "Config");

    private final Map<String, String> values = new HashMap<>();
    private String category = "Render";
    private String selected = "";
    private int panelX, panelY;
    private boolean dragging, adjustingSlider;
    private String adjustingSetting = "";

    public RoseZeroScreen() {
        super(Text.literal("ROSE / ZERO"));
        values.putAll(RoseZeroConfig.load());
    }

    private void label(DrawContext ctx, String value, int x, int y, int color) {
        Text text = Text.literal(value).setStyle(Style.EMPTY.withFont(new StyleSpriteSource.Font(FONT)));
        ctx.drawText(textRenderer, text, x, y, color, false);
    }

    private String categoryIcon(String category) {
        return switch (category) {
            case "Combat" -> "⚔";
            case "Render" -> "▣";
            case "HUD" -> "▥";
            case "Utility" -> "⚙";
            case "NoRender" -> "◉";
            case "Misc" -> "•••";
            default -> "▰";
        };
    }

    private String moduleIcon(String module) {
        if (module.contains("ESP")) return "⊕";
        if (module.contains("Fullbright")) return "☼";
        if (module.contains("Tracer")) return "↗";
        if (module.contains("Name")) return "◆";
        if (module.contains("Glow")) return "✦";
        if (module.contains("Chams")) return "◇";
        if (module.contains("Hit")) return "♢";
        if (module.contains("Trail")) return "∿";
        return "✧";
    }

    private boolean enabled(String module) {
        return Boolean.parseBoolean(values.getOrDefault("enabled." + module, "false"));
    }

    private void set(String key, String value) {
        values.put(key, value);
        RoseZeroConfig.save(values);
    }

    private int number(String key, int fallback) {
        try { return Integer.parseInt(values.getOrDefault(key, Integer.toString(fallback))); }
        catch (NumberFormatException ignored) { return fallback; }
    }

    @Override
    protected void init() {
        int w = Math.min(PANEL_W, width - 16), h = Math.min(PANEL_H, height - 16);
        panelX = Math.max(8, (width - w) / 2);
        panelY = Math.max(8, (height - h) / 2);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x66090010);
        int w = Math.min(PANEL_W, width - 16), h = Math.min(PANEL_H, height - 16);
        int x = Math.max(8, Math.min(panelX, width - w - 8));
        int y = Math.max(8, Math.min(panelY, height - h - 8));
        panelX = x; panelY = y;

        ctx.fill(x - 3, y - 3, x + w + 3, y + h + 3, 0x44F2A9CC);
        ctx.fill(x, y, x + w, y + h, 0xE817171E);
        ctx.fill(x, y, x + w, y + 38, 0xEE211D27);
        ctx.fill(x, y, x + w, y + 1, 0x99F1C9DD);
        label(ctx, "✿", x + 13, y + 7, 0xFFFFB8D7);
        label(ctx, "ROSE / ZERO", x + 43, y + 7, 0xFFF7EAF1);
        label(ctx, "CLIENT / 0.2.0", x + 44, y + 22, 0xFFBBAAB7);
        label(ctx, "RIGHT SHIFT  ·  CLOSE  ×", x + w - 166, y + 13, 0xFFF0DCE7);

        int sideW = Math.min(132, w / 3);
        ctx.fill(x + 8, y + 46, x + sideW, y + h - 10, 0x553B303D);
        int cy = y + 55;
        for (String cat : CATEGORIES) {
            boolean active = cat.equals(category);
            if (active) {
                ctx.fill(x + 13, cy - 5, x + sideW - 5, cy + 19, 0x99C979A2);
                ctx.fill(x + 13, cy - 5, x + 16, cy + 19, 0xFFFFD8E9);
                ctx.fill(x + 17, cy - 4, x + sideW - 6, cy - 2, 0x33FFFFFF);
            }
            label(ctx, categoryIcon(cat), x + 22, cy + 1, active ? 0xFFFFE7F1 : 0xFFBEB5C2);
            label(ctx, cat, x + 43, cy + 2, active ? 0xFFFFFFFF : 0xFFBDB4BF);
            cy += 30;
        }
        label(ctx, "✿", x + w - 34, y + 104, 0x99F08AB9);
        label(ctx, "·  ·  ✿", x + w - 62, y + 119, 0x88F3A5C8);

        int contentX = x + sideW + 12;
        int contentW = w - sideW - 24;
        if (!selected.isEmpty() && !selected.equals("Config")) {
            renderSettings(ctx, contentX, contentW, y, h, mouseX, mouseY);
        } else {
            label(ctx, category, contentX + 4, y + 52, 0xFFFFF3F8);
            label(ctx, "Select a card to open its settings", contentX + 4, y + 67, 0xFFB7AAB5);
            List<String> modules = modulesFor(category);
            int cardW = (contentW - 8) / 2;
            int rowH = 54, startY = y + 86;
            for (int i = 0; i < modules.size(); i++) {
                int col = i % 2, row = i / 2;
                int cx = contentX + col * (cardW + 8), top = startY + row * rowH;
                String name = modules.get(i);
                boolean on = enabled(name);
                ctx.fill(cx - 1, top - 1, cx + cardW + 1, top + 48, 0x443F3541);
                ctx.fill(cx, top, cx + cardW, top + 47, on ? 0xCC493B4A : 0xBB292630);
                ctx.fill(cx + 1, top + 1, cx + cardW - 1, top + 2, 0x22FFFFFF);
                ctx.fill(cx, top, cx + 2, top + 47, on ? 0xFFFFC9E0 : 0x665E5360);
                label(ctx, moduleIcon(name), cx + 10, top + 12, 0xFFE7DDE6);
                label(ctx, name, cx + 34, top + 7, 0xFFF8F1F6);
                label(ctx, on ? "ON" : "OFF", cx + 34, top + 26, on ? 0xFFFFCDE2 : 0xFFB8ABB6);
                ctx.fill(cx + cardW - 34, top + 15, cx + cardW - 12, top + 28, on ? 0xFFE8B6CF : 0xFF5A505C);
                ctx.fill(on ? cx + cardW - 21 : cx + cardW - 31, top + 17,
                        on ? cx + cardW - 13 : cx + cardW - 23, top + 25, 0xFFF9F2F6);
                label(ctx, "›", cx + cardW - 49, top + 15, 0xFFD8C9D3);
            }
        }

        int footerY = y + h - 25;
        ctx.fill(contentX, footerY - 5, x + w - 12, footerY + 18, 0x662D2731);
        label(ctx, "ROSE / ZERO   ·   TOUCH READY", contentX + 10, footerY + 2, 0xFFEAC6D9);
        label(ctx, "✿", x + 12, y + h - 22, 0x99F08AB9);
        label(ctx, "✿", x + w - 25, y + h - 22, 0x99F08AB9);
        super.render(ctx, mouseX, mouseY, delta);
    }

    private void renderSettings(DrawContext ctx, int contentX, int contentW, int y, int h, int mouseX, int mouseY) {
        label(ctx, "‹  BACK", contentX + 4, y + 52, 0xFFFFC9E0);
        label(ctx, selected, contentX + 4, y + 76, 0xFFFFF3F8);
        label(ctx, "MODULE SETTINGS  ·  CUSTOMIZE", contentX + 4, y + 91, 0xFFB7AAB5);
        int rowY = y + 116;
        boolean on = enabled(selected);
        ctx.fill(contentX + 4, rowY, contentX + contentW - 4, rowY + 34, on ? 0xCC473747 : 0xAA292630);
        label(ctx, "Module enabled", contentX + 14, rowY + 12, 0xFFF8F1F6);
        label(ctx, on ? "ON" : "OFF", contentX + contentW - 48, rowY + 12, 0xFFFFD8E9);

        String[] specs = settingSpecs(selected);
        int i = 0;
        for (String spec : specs) {
            int top = rowY + 44 + i * 48;
            String[] parts = spec.split("\\|", 3);
            String key = selected + "." + parts[0];
            label(ctx, parts[0], contentX + 10, top + 2, 0xFFF4EAF0);
            if (parts[1].equals("slider")) {
                int min = Integer.parseInt(parts[2].split(":")[0]);
                int max = Integer.parseInt(parts[2].split(":")[1]);
                int value = number(key, min);
                label(ctx, Integer.toString(value), contentX + contentW - 34, top + 2, 0xFFFFCDE2);
                int sx = contentX + 10, ex = contentX + contentW - 12;
                ctx.fill(sx, top + 24, ex, top + 29, 0xFF514650);
                int knob = sx + (int)((long)(value - min) * (ex - sx) / Math.max(1, max - min));
                ctx.fill(sx, top + 23, knob, top + 30, 0xFFE8B6CF);
                ctx.fill(knob - 3, top + 20, knob + 3, top + 33, 0xFFFFF4FA);
            } else {
                String[] options = parts[2].split(",");
                String current = values.getOrDefault(key, options[0]);
                label(ctx, "‹  " + current + "  ›", contentX + contentW - 112, top + 2, 0xFFFFCDE2);
                ctx.fill(contentX + 6, top - 4, contentX + contentW - 4, top + 30, 0x332D2731);
            }
            i++;
        }
    }

    private String[] settingSpecs(String module) {
        if (module.contains("ESP") || module.equals("Tracers") || module.equals("Glow"))
            return new String[]{"Range|slider|4:64", "Opacity|slider|20:100", "Color|choice|White,Pink,Red"};
        if (module.equals("Fullbright"))
            return new String[]{"Brightness|slider|100:300", "Mode|choice|Gamma,Night Vision"};
        if (module.equals("Nametags") || module.equals("TargetHUD"))
            return new String[]{"Scale|slider|75:150", "Position|choice|Top Left,Top Right,Bottom"};
        if (module.equals("AutoTotem"))
            return new String[]{"Health|slider|4:20", "Slot|choice|Offhand,Hotbar"};
        if (module.equals("TriggerBot"))
            return new String[]{"Delay|slider|0:500", "Target|choice|Players,All entities"};
        if (module.equals("AutoEat"))
            return new String[]{"Food level|slider|1:20", "Mode|choice|Always,When safe"};
        if (category.equals("HUD"))
            return new String[]{"Scale|slider|75:150", "Position|choice|Top Left,Top Right,Bottom"};
        return new String[]{"Range|slider|3:32", "Mode|choice|Default,Soft,Strong"};
    }

    private List<String> modulesFor(String c) {
        return switch (c) {
            case "Combat" -> List.of("TriggerBot", "Jump Reset", "WTap", "ReachSwap");
            case "Render" -> List.of("Target ESP", "Fullbright", "Tracers", "Nametags", "Glow", "Chams", "HitColor", "Trail");
            case "HUD" -> List.of("Watermark", "ArrayList", "Coordinates", "TargetHUD", "Armor HUD", "FPS / Ping");
            case "Utility" -> List.of("AutoEat", "AutoTotem", "AutoSprint", "AutoRespawn", "AutoTool");
            case "NoRender" -> List.of("Fire Overlay", "Hurt Camera", "Particles", "Rain / Snow", "Fog", "Explosion Flash", "Underwater Overlay");
            case "Misc" -> List.of("ClickGUI", "Profiles", "Keybinds");
            default -> List.of("Save Config", "Load Config", "Reset Config");
        };
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        int w = Math.min(PANEL_W, width - 16), h = Math.min(PANEL_H, height - 16);
        int x = panelX, y = panelY;
        if (click.button() == 0 && my >= y && my <= y + 38 && mx >= x && mx <= x + w) {
            dragging = true; return true;
        }
        int sideW = Math.min(132, w / 3);
        if (click.button() == 0 && mx >= x + 8 && mx <= x + sideW && my >= y + 48 && my <= y + h - 30) {
            int index = Math.max(0, Math.min(CATEGORIES.size() - 1, ((int)my - (y + 55)) / 30));
            category = CATEGORIES.get(index); selected = ""; return true;
        }
        int contentX = x + sideW + 12, contentW = w - sideW - 24;
        if (!selected.isEmpty()) {
            if (click.button() == 0 && my >= y + 48 && my <= y + 66) { selected = ""; return true; }
            int rowY = y + 116;
            if (click.button() == 0 && my >= rowY && my <= rowY + 34) {
                set("enabled." + selected, Boolean.toString(!enabled(selected))); return true;
            }
            String[] specs = settingSpecs(selected);
            for (int i = 0; i < specs.length; i++) {
                String[] p = specs[i].split("\\|", 3);
                int top = rowY + 44 + i * 48;
                if (click.button() == 0 && my >= top - 5 && my <= top + 34) {
                    if (p[1].equals("slider")) {
                        adjustingSlider = true;
                        adjustingSetting = p[0];
                        updateSelectedSlider(mx, contentX, contentW, p);
                    } else {
                        String[] opts = p[2].split(",");
                        String key = selected + "." + p[0];
                        String cur = values.getOrDefault(key, opts[0]);
                        int idx = 0;
                        for (int j = 0; j < opts.length; j++) if (opts[j].equals(cur)) idx = j;
                        set(key, opts[(idx + 1) % opts.length]);
                    }
                    return true;
                }
            }
        } else if (click.button() == 0) {
            List<String> modules = modulesFor(category);
            int cardW = (contentW - 8) / 2;
            int col = ((int)mx - contentX) / (cardW + 8);
            int row = ((int)my - (y + 86)) / 54;
            int idx = row * 2 + col;
            if (mx >= contentX && col >= 0 && col < 2 && row >= 0 && my >= y + 86 && idx >= 0 && idx < modules.size()) {
                String module = modules.get(idx);
                int cx = contentX + col * (cardW + 8);
                if (mx >= cx + cardW - 42) set("enabled." + module, Boolean.toString(!enabled(module)));
                else selected = module;
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    private void updateSelectedSlider(double mx, int contentX, int contentW, String[] p) {
        String[] bounds = p[2].split(":");
        int min = Integer.parseInt(bounds[0]), max = Integer.parseInt(bounds[1]);
        int sx = contentX + 10, ex = contentX + contentW - 12;
        int v = min + (int)Math.round(Math.max(0, Math.min(1, (mx - sx) / (double)(ex - sx))) * (max - min));
        set(selected + "." + p[0], Integer.toString(v));
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (dragging && click.button() == 0) { panelX += (int)Math.round(offsetX); panelY += (int)Math.round(offsetY); return true; }
        if (adjustingSlider && !selected.isEmpty()) {
            int sideW = Math.min(132, Math.min(PANEL_W, width - 16) / 3);
            int contentX = panelX + sideW + 12, contentW = Math.min(PANEL_W, width - 16) - sideW - 24;
            for (String spec : settingSpecs(selected)) {
                String[] p = spec.split("\\|", 3);
                if (p[0].equals(adjustingSetting)) {
                    updateSelectedSlider(click.x(), contentX, contentW, p);
                    return true;
                }
            }
        }
        return super.mouseDragged(click, offsetX, offsetY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (click.button() == 0) { dragging = false; adjustingSlider = false; adjustingSetting = ""; }
        return super.mouseReleased(click);
    }

    @Override public boolean shouldPause() { return false; }
}
