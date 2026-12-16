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
    private static KeyMapping openMenuKey;\n    private static KeyMapping openDistanceKey;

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

        openDistanceKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(\n                "key.fclvisualclient.open_distances",\n                InputConstants.Type.KEYSYM,\n                GLFW.GLFW_KEY_F6,\n                category\n        ));\n\n        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            WoldModules.tick(client);
            PracticeCombat.tick(client);
            while (openDistanceKey.consumeClick()) {\n                if (client.screen == null) {\n                    client.setScreen(new DistanceSettingsScreen());\n                }\n            }\n            while (openMenuKey.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new FclVisualScreen());
                } else if (client.screen instanceof FclVisualScreen) {
                    client.setScreen(null);
                }
            }
        });

        LOGGER.info("WOLFDLC 0.3.0 loaded. Press Right Shift to open the menu.");
    }
}
