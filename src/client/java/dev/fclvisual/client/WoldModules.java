package dev.fclvisual.client;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Runtime module state and small persistent client configuration. */
public final class WoldModules {
    private static final Path CONFIG = FabricLoader.getInstance().getConfigDir().resolve("wolfdlc.properties");
    private static final Properties VALUES = new Properties();
    private static int totemAlertCooldown;

    public static boolean autoSprint;
    public static boolean armorHud;
    public static boolean potionHud;
    public static boolean totemAlert;
    public static boolean aimIndicator;
    public static boolean crosshairTarget;
    public static boolean interfaceHud;
    public static boolean removeHurtCamera;
    public static boolean removeFireOverlay;
    public static boolean removeParticles;
    public static boolean soundTweaks;
    public static boolean elytraHelper;
    public static boolean autoArmor;

    private WoldModules() {}

    public static void load() {
        if (Files.exists(CONFIG)) {
            try (Reader reader = Files.newBufferedReader(CONFIG)) {
                VALUES.load(reader);
            } catch (IOException exception) {
                FclVisualClient.LOGGER.error("Could not read WOLFDLC config", exception);
            }
        }
        autoSprint = get("autoSprint", false);
        armorHud = get("armorHud", false);
        potionHud = get("potionHud", false);
        totemAlert = get("totemAlert", false);
        aimIndicator = get("aimIndicator", false);
        crosshairTarget = get("crosshairTarget", false);
        interfaceHud = get("interfaceHud", false);
        removeHurtCamera = get("removeHurtCamera", false);
        removeFireOverlay = get("removeFireOverlay", false);
        removeParticles = get("removeParticles", false);
        soundTweaks = get("soundTweaks", false);
        elytraHelper = get("elytraHelper", false);
        autoArmor = get("autoArmor", false);
        PracticeCombat.setKillAuraEnabled(get("killAuraPractice", false));
        PracticeCombat.setAimEnabled(get("aimPractice", false));
        PracticeCombat.setTriggerBotEnabled(get("triggerBotPractice", false));
    }

    private static boolean get(String key, boolean fallback) {
        return Boolean.parseBoolean(VALUES.getProperty(key, Boolean.toString(fallback)));
    }

    public static void save() {
        VALUES.setProperty("autoSprint", Boolean.toString(autoSprint));
        VALUES.setProperty("armorHud", Boolean.toString(armorHud));
        VALUES.setProperty("potionHud", Boolean.toString(potionHud));
        VALUES.setProperty("totemAlert", Boolean.toString(totemAlert));
        VALUES.setProperty("aimIndicator", Boolean.toString(aimIndicator));
        VALUES.setProperty("crosshairTarget", Boolean.toString(crosshairTarget));
        VALUES.setProperty("interfaceHud", Boolean.toString(interfaceHud));
        VALUES.setProperty("removeHurtCamera", Boolean.toString(removeHurtCamera));
        VALUES.setProperty("removeFireOverlay", Boolean.toString(removeFireOverlay));
        VALUES.setProperty("removeParticles", Boolean.toString(removeParticles));
        VALUES.setProperty("soundTweaks", Boolean.toString(soundTweaks));
        VALUES.setProperty("elytraHelper", Boolean.toString(elytraHelper));
        VALUES.setProperty("autoArmor", Boolean.toString(autoArmor));
        VALUES.setProperty("killAuraPractice", Boolean.toString(PracticeCombat.isKillAuraEnabled()));
        VALUES.setProperty("aimPractice", Boolean.toString(PracticeCombat.isAimEnabled()));
        VALUES.setProperty("triggerBotPractice", Boolean.toString(PracticeCombat.isTriggerBotEnabled()));
        try {
            Files.createDirectories(CONFIG.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG)) {
                VALUES.store(writer, "WOLFDLC client settings");
            }
        } catch (IOException exception) {
            FclVisualClient.LOGGER.error("Could not save WOLFDLC config", exception);
        }
    }

    public static void set(String module, boolean value) {
        switch (module) {
            case "Kill Aura (Practice)" -> PracticeCombat.setKillAuraEnabled(value);
            case "Aim (Practice)" -> PracticeCombat.setAimEnabled(value);
            case "Trigger Bot (Practice)" -> PracticeCombat.setTriggerBotEnabled(value);
            case "Auto Sprint" -> autoSprint = value;
            case "Interface" -> interfaceHud = value;
            case "Armor HUD" -> armorHud = value;
            case "Potion HUD" -> potionHud = value;
            case "Totem Alert", "Auto Totem (Alert)" -> totemAlert = value;
            case "Aim Indicator" -> aimIndicator = value;
            case "Crosshair Target" -> crosshairTarget = value;
            case "Sound" -> soundTweaks = value;
            case "Elytra Helper" -> elytraHelper = value;
            case "Auto Armor" -> autoArmor = value;
            case "Remove Hurt Camera" -> removeHurtCamera = value;
            case "Remove Fire Overlay" -> removeFireOverlay = value;
            case "Remove Particles" -> removeParticles = value;
            default -> { }
        }
        save();
    }

    public static void reset() {
        autoSprint = armorHud = potionHud = totemAlert = aimIndicator = crosshairTarget = false;
        interfaceHud = removeHurtCamera = removeFireOverlay = removeParticles = false;
        soundTweaks = elytraHelper = autoArmor = false;
        PracticeCombat.setKillAuraEnabled(false);
        PracticeCombat.setAimEnabled(false);
        PracticeCombat.setTriggerBotEnabled(false);
        save();
    }

    public static void tick(Minecraft client) {
        if (client.player == null) return;
        if (autoSprint && client.player.input.hasForwardImpulse() && !client.player.isCrouching()) {
            client.player.setSprinting(true);
        }
        if (totemAlertCooldown > 0) totemAlertCooldown--;
        if (totemAlert && totemAlertCooldown == 0 && client.player.getHealth() <= 8.0F) {
            boolean hasTotem = client.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING);
            for (int slot = 0; slot < 36 && !hasTotem; slot++) {
                hasTotem = client.player.getInventory().getItem(slot).is(Items.TOTEM_OF_UNDYING);
            }
            if (hasTotem) {
                client.player.displayClientMessage(Component.literal("WOLFDLC: low health - Totem available"), true);
                totemAlertCooldown = 100;
            }
        }
    }
}
