package dev.wolf.fps;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.VideoSettingsScreen;
import net.minecraft.network.chat.Component;

public final class WolfFpsClient implements ClientModInitializer {
    private static final int BUTTON_WIDTH = 200;
    private static final int BUTTON_HEIGHT = 20;
    private static final int BUTTON_BOTTOM_OFFSET = 54;

    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!(screen instanceof VideoSettingsScreen)) {
                return;
            }

            int buttonX = scaledWidth / 2 - BUTTON_WIDTH / 2;
            int buttonY = scaledHeight - BUTTON_BOTTOM_OFFSET;

            // Normal widget path: works with the standard Minecraft screen input system.
            Screens.getButtons(screen).add(Button.builder(
                Component.literal("WOLF FPS BOOST"),
                button -> openBoostScreen(client, screen)
            ).bounds(buttonX, buttonY, BUTTON_WIDTH, BUTTON_HEIGHT).build());

            // Fallback path for launchers/touch input systems that draw the injected
            // button but fail to route the click to its widget.
            ScreenMouseEvents.afterMouseClick(screen).register((clickedScreen, click, consumed) -> {
                if (consumed || click.button() != 0) {
                    return false;
                }

                double mouseX = click.x();
                double mouseY = click.y();
                boolean insideButton = mouseX >= buttonX
                    && mouseX <= buttonX + BUTTON_WIDTH
                    && mouseY >= buttonY
                    && mouseY <= buttonY + BUTTON_HEIGHT;

                if (insideButton) {
                    openBoostScreen(client, screen);
                    return true;
                }

                return false;
            });
        });
    }

    private static void openBoostScreen(net.minecraft.client.Minecraft client, Screen parent) {
        client.setScreen(new WolfFpsBoostScreen(parent));
    }
}
