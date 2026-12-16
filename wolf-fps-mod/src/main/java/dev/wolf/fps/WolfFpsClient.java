package dev.wolf.fps;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.options.VideoSettingsScreen;
import net.minecraft.network.chat.Component;

public final class WolfFpsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof VideoSettingsScreen) {
                // Register the widget with Screen itself so it participates in
                // rendering, narration, focus and mouse input on all launchers.
                screen.addRenderableWidget(Button.builder(
                    Component.literal("WOLF FPS BOOST"),
                    button -> client.setScreen(new WolfFpsBoostScreen(screen))
                ).bounds(scaledWidth / 2 - 100, scaledHeight - 54, 200, 20).build());
            }
        });
    }
}
