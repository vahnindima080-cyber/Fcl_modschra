package dev.fclvisual.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.LinkedHashMap;
import java.util.Map;

public final class FclVisualScreen extends Screen {
    private static final String[] CATEGORIES = {"PvP", "Move", "Render", "Misc", "Visual"};
    private static final Map<String, String[]> MODULES = new LinkedHashMap<>();
    private static final Map<String, String> DESCRIPTIONS = new LinkedHashMap<>();
    private final Map<String, Boolean> enabled = new LinkedHashMap<>();
    private String category = "Render";
    private String selected = "";
    private float openProgress = 0.0f;

    static {
        MODULES.put("PvP", new String[]{"Kill Aura (Practice)", "Aim (Practice)", "Trigger Bot (Practice)", "Target HUD", "Aim Indicator", "Crosshair Target"});
        MODULES.put("Move", new String[]{"Auto Sprint"});
        MODULES.put("Render", new String[]{"Interface", "Potion HUD", "Armor HUD", "Remove Hurt Camera", "Remove Fire Overlay", "Remove Particles"});
        MODULES.put("Misc", new String[]{"Auto Totem (Alert)", "Sound", "Elytra Helper", "Auto Armor"});
        MODULES.put("Visual", new String[]{"Array List", "Coordinates", "Crosshair", "Hit Marker", "Save Config", "Reset Toggles"});
        DESCRIPTIONS.put("Kill Aura (Practice)", "Singleplayer-only nearest-target practice module. Multiplayer worlds are blocked.");
        DESCRIPTIONS.put("Aim (Practice)", "Singleplayer-only smoothness-free practice aim at the nearest living entity. No attack.");
        DESCRIPTIONS.put("Trigger Bot (Practice)", "Singleplayer-only attack when a living entity is under your crosshair.");
        DESCRIPTIONS.put("Target HUD", "Shows the selected target and its health.");
        DESCRIPTIONS.put("Save Config", "Configuration persistence will be added in a later update.");
        DESCRIPTIONS.put("Reset Toggles", "Turn off all module switches.");
        DESCRIPTIONS.put("Aim Indicator", "Visual indicator for the entity under your crosshair. No automatic aiming.");
        DESCRIPTIONS.put("Crosshair Target", "Highlights the entity currently under your crosshair.");
        DESCRIPTIONS.put("Auto Sprint", "Automatically sprint while moving forward and not crouching.");
        DESCRIPTIONS.put("Remove Hurt Camera", "Disable camera hurt tilt. Rendering hook is not wired in this build.");
        DESCRIPTIONS.put("Remove Fire Overlay", "Hide the fire overlay. Rendering hook is not wired in this build.");
        DESCRIPTIONS.put("Remove Particles", "Reduce particle effects. Rendering hook is not wired in this build.");
        DESCRIPTIONS.put("Interface", "Displays player health and coordinates in the WOLFDLC HUD.");
        DESCRIPTIONS.put("Array List", "Displays enabled modules in a compact list.");
        DESCRIPTIONS.put("Coordinates", "Coordinates are displayed in the Interface HUD.");
        DESCRIPTIONS.put("Crosshair", "Crosshair visual settings.");
        DESCRIPTIONS.put("Hit Marker", "Hit marker visual settings.");
        DESCRIPTIONS.put("Armor HUD", "Shows your armor pieces and their remaining durability.");
        DESCRIPTIONS.put("Potion HUD", "Shows active status effects and their duration.");
        DESCRIPTIONS.put("Sound", "Client-side sound customization.");
        DESCRIPTIONS.put("Auto Totem (Alert)", "Low-health and totem inventory alert. Automatic offhand swapping is not implemented yet.");
        DESCRIPTIONS.put("Elytra Helper", "Quick-swap helper for elytra and chestplate.");
        DESCRIPTIONS.put("Auto Armor", "Armor management helper. More settings will be added later.");
        DESCRIPTIONS.put("Save Config", "Save the current WOLFDLC settings.");
        DESCRIPTIONS.put("Reset Toggles", "Turn off all module switches.");
    }

    public FclVisualScreen() {
        super(Component.literal("WOLFDLC"));
        for (String[] names : MODULES.values()) {
            for (String name : names) enabled.put(name, false);
        }
        enabled.put("Kill Aura (Practice)", PracticeCombat.isKillAuraEnabled());
        enabled.put("Aim (Practice)", PracticeCombat.isAimEnabled());
        enabled.put("Trigger Bot (Practice)", PracticeCombat.isTriggerBotEnabled());
        enabled.put("Auto Sprint", WoldModules.autoSprint);
        enabled.put("Interface", WoldModules.interfaceHud);
        enabled.put("Armor HUD", WoldModules.armorHud);
        enabled.put("Potion HUD", WoldModules.potionHud);
        enabled.put("Elytra Helper", WoldModules.elytraHelper);
        enabled.put("Auto Armor", WoldModules.autoArmor);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        openProgress = Math.min(1.0f, openProgress + 0.16f);
        int w = Math.min(590, this.width - 20);
        int h = Math.min(330, this.height - 20);
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2 + (int)((1.0f - openProgress) * 18);
        int split = x + 205;
        int bottom = y + h;

        g.fill(0, 0, this.width, this.height, 0x99000000);
        g.fill(x, y, x + w, bottom, 0xF0181818);
        g.fill(x, y, x + w, y + 2, 0xFF777777);
        g.drawString(this.font, "WOLFDLC", x + 14, y + 12, 0xFFFFFFFF, false);
        g.drawString(this.font, "CLIENT  /  0.3.0", x + w - 112, y + 12, 0xFF999999, false);
        g.fill(x + 12, y + 31, x + w - 12, y + 32, 0xFF454545);

        int tabX = x + 12;
        int tabY = y + 42;
        for (String tab : CATEGORIES) {
            int tw = tab.equals("Render") ? 72 : 65;
            boolean active = tab.equals(category);
            g.fill(tabX, tabY, tabX + tw - 4, tabY + 22, active ? 0xFF666666 : 0xFF292929);
            g.drawCenteredString(this.font, tab, tabX + (tw - 4) / 2, tabY + 7, active ? 0xFFFFFFFF : 0xFFAAAAAA);
            tabX += tw;
        }

        int contentTop = y + 76;
        g.fill(x + 10, contentTop, split - 5, bottom - 12, 0xFF202020);
        g.fill(split, contentTop, x + w - 10, bottom - 12, 0xFF202020);
        g.drawString(this.font, selected.isEmpty() ? "MODULE SETTINGS" : selected.toUpperCase(), x + 21, contentTop + 12, 0xFFCCCCCC, false);

        if (selected.isEmpty()) {
            g.drawString(this.font, "Select a module", x + 21, contentTop + 39, 0xFFFFFFFF, false);
            g.drawString(this.font, "to view its settings.", x + 21, contentTop + 52, 0xFF999999, false);
            g.drawString(this.font, "All modules start disabled.", x + 21, contentTop + 78, 0xFF999999, false);
        } else {
            String description = DESCRIPTIONS.getOrDefault(selected, "WOLFDLC module settings.");
            drawWrapped(g, description, x + 21, contentTop + 39, 166, 0xFFBBBBBB);
            boolean state = enabled.getOrDefault(selected, false);
            g.fill(x + 20, contentTop + 100, split - 16, contentTop + 124, state ? 0xFF686868 : 0xFF353535);
            g.drawCenteredString(this.font, state ? "ENABLED" : "DISABLED", (x + 20 + split - 16) / 2, contentTop + 108, 0xFFFFFFFF);
            if (selected.startsWith("Kill Aura") || selected.startsWith("Aim") || selected.startsWith("Trigger Bot")) {
                g.drawString(this.font, "Range: " + PracticeCombat.getRange() + "  [-] [+]", x + 21, contentTop + 142, 0xFFE0E0E0, false);
                g.drawString(this.font, "APS: " + PracticeCombat.getAps() + "  [-] [+]", x + 21, contentTop + 158, 0xFFE0E0E0, false);
                g.drawString(this.font, "Singleplayer only", x + 21, contentTop + 176, 0xFF999999, false);
            } else {
                g.drawString(this.font, "Module settings", x + 21, contentTop + 139, 0xFF888888, false);
            }
        }

        g.drawString(this.font, category.toUpperCase() + " MODULES", split + 13, contentTop + 12, 0xFFCCCCCC, false);
        String[] names = MODULES.getOrDefault(category, new String[0]);
        int rowY = contentTop + 32;
        for (String name : names) {
            boolean state = enabled.getOrDefault(name, false);
            boolean isSelected = name.equals(selected);
            int rowLeft = split + 10;
            int rowRight = x + w - 20;
            g.fill(rowLeft, rowY, rowRight, rowY + 27, isSelected ? 0xFF414141 : 0xFF2B2B2B);
            g.drawString(this.font, name, rowLeft + 9, rowY + 10, 0xFFE5E5E5, false);
            int toggleColor = state ? 0xFFAAAAAA : 0xFF555555;
            g.fill(rowRight - 35, rowY + 7, rowRight - 9, rowY + 20, toggleColor);
            g.fill(state ? rowRight - 18 : rowRight - 33, rowY + 9, state ? rowRight - 11 : rowRight - 26, rowY + 18, 0xFFFFFFFF);
            rowY += 32;
        }
        g.drawString(this.font, "RIGHT SHIFT  •  CLOSE", x + 14, bottom - 22, 0xFF777777, false);
        super.render(g, mouseX, mouseY, partialTick);
    }

    private void drawWrapped(GuiGraphics g, String text, int x, int y, int maxWidth, int color) {
        StringBuilder line = new StringBuilder();
        int yy = y;
        for (String word : text.split(" ")) {
            String candidate = line.isEmpty() ? word : line + " " + word;
            if (this.font.width(candidate) > maxWidth && !line.isEmpty()) {
                g.drawString(this.font, line.toString(), x, yy, color, false);
                line = new StringBuilder(word);
                yy += 12;
            } else {
                line = new StringBuilder(candidate);
            }
        }
        if (!line.isEmpty()) g.drawString(this.font, line.toString(), x, yy, color, false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubleClick) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();
        if (button != 0) return super.mouseClicked(click, doubleClick);
        int w = Math.min(590, this.width - 20);
        int h = Math.min(330, this.height - 20);
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2;
        int tabX = x + 12;
        int tabY = y + 42;
        for (String tab : CATEGORIES) {
            int tw = tab.equals("Render") ? 72 : 65;
            if (mouseX >= tabX && mouseX <= tabX + tw - 4 && mouseY >= tabY && mouseY <= tabY + 22) {
                category = tab;
                selected = "";
                return true;
            }
            tabX += tw;
        }

        int split = x + 205;
        int contentTop = y + 76;
        String[] names = MODULES.getOrDefault(category, new String[0]);
        int rowY = contentTop + 32;
        for (String name : names) {
            if (mouseX >= split + 10 && mouseX <= x + w - 20 && mouseY >= rowY && mouseY <= rowY + 27) {
                selected = name;
                if (mouseX >= x + w - 65) {
                    if (name.equals("Save Config")) {
                        WoldModules.save();
                    } else if (name.equals("Reset Toggles")) {
                        enabled.replaceAll((key, value) -> false);
                        WoldModules.reset();
                    } else if (!name.equals("Save Config")) {
                        enabled.put(name, !enabled.getOrDefault(name, false));
                        WoldModules.set(name, enabled.get(name));
                    }
                }
                return true;
            }
            rowY += 32;
        }

        if (!selected.isEmpty() && mouseX >= x + 20 && mouseX <= split - 16
                && mouseY >= contentTop + 100 && mouseY <= contentTop + 124) {
            enabled.put(selected, !enabled.getOrDefault(selected, false));
            WoldModules.set(selected, enabled.get(selected));
            return true;
        }
        if ((selected.startsWith("Kill Aura") || selected.startsWith("Trigger Bot")) && mouseX >= x + 20 && mouseX <= split - 16) {
            if (mouseY >= contentTop + 132 && mouseY <= contentTop + 148) {
                PracticeCombat.adjustRange(mouseX < x + 105 ? -0.5 : 0.5);
                return true;
            }
            if (mouseY >= contentTop + 149 && mouseY <= contentTop + 166) {
                PracticeCombat.adjustAps(mouseX < x + 105 ? -1 : 1);
                return true;
            }
        }
        return super.mouseClicked(click, doubleClick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
