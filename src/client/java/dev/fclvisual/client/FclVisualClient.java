package dev.fclvisual.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class FclVisualClient implements ClientModInitializer {
    public static final String MOD_ID = "fclvisualclient";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static KeyMapping openMenuKey;

    @Override
    public void onInitializeClient() {
        WoldModules.load();
        WoldHud.register();
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "main")
        );
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.fclvisualclient.open_menu",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            WoldModules.tick(client);
            PracticeCombat.tick(client);
            while (openMenuKey.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new FclVisualScreen());
                } else if (client.screen instanceof FclVisualScreen) {
                    client.setScreen(null);
                }
            }
        });

        LOGGER.info("WOLFDLC 0.2.0 loaded. Press Right Shift to open the menu.");
    }
}
