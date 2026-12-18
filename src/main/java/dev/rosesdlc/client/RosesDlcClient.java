package dev.rosesdlc.client;

import dev.rosesdlc.client.config.ClientConfig;
import dev.rosesdlc.client.gui.ClickGuiScreen;
import dev.rosesdlc.client.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

public final class RosesDlcClient implements ClientModInitializer {
    public static final String MOD_ID = "rosesdlc";
    private static KeyMapping openGui;

    @Override
    public void onInitializeClient() {
        ModuleManager.registerDefaults();
        ClientConfig.load();
        openGui = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.rosesdlc.open_gui",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyMapping.Category.MISC
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGui.consumeClick()) {
                Minecraft.getInstance().setScreen(new ClickGuiScreen());
            }
        });
    }
}
