package dev.wolf.fps;

import net.minecraft.client.CloudStatus;
import net.minecraft.client.GraphicsPreset;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class WolfFpsBoostScreen extends Screen {
    private final Screen parent;

    public WolfFpsBoostScreen(Screen parent) {
        super(Component.literal("WOLF FPS BOOST"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        int startY = this.height / 2 - 34;

        this.addRenderableWidget(Button.builder(Component.literal("МАКСИМУМ"), button -> apply(Level.MAX))
            .bounds(center - 100, startY, 200, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("СРЕДНЕ"), button -> apply(Level.MEDIUM))
            .bounds(center - 100, startY + 26, 200, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("МИНИМУМ"), button -> apply(Level.MIN))
            .bounds(center - 100, startY + 52, 200, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("НАЗАД"), button -> this.minecraft.setScreen(parent))
            .bounds(center - 100, startY + 84, 200, 20).build());
    }

    private void apply(Level level) {
        Minecraft client = this.minecraft;
        var options = client.options;

        switch (level) {
            case MAX -> {
                options.renderDistance().set(5);
                options.simulationDistance().set(4);
                options.entityDistanceScaling().set(0.5);
                options.graphicsPreset().set(GraphicsPreset.FAST);
                options.cloudStatus().set(CloudStatus.OFF);
                // Particle quality is left unchanged for 1.21.11 API compatibility.
                options.biomeBlendRadius().set(0);
                options.mipmapLevels().set(0);
                options.enableVsync().set(false);
                options.framerateLimit().set(260);
            }
            case MEDIUM -> {
                options.renderDistance().set(8);
                options.simulationDistance().set(5);
                options.entityDistanceScaling().set(0.75);
                options.graphicsPreset().set(GraphicsPreset.FAST);
                options.cloudStatus().set(CloudStatus.OFF);
                // Particle quality is left unchanged for 1.21.11 API compatibility.
                options.biomeBlendRadius().set(2);
                options.mipmapLevels().set(2);
                options.enableVsync().set(false);
                options.framerateLimit().set(260);
            }
            case MIN -> {
                options.renderDistance().set(12);
                options.simulationDistance().set(8);
                options.entityDistanceScaling().set(1.0);
                options.graphicsPreset().set(GraphicsPreset.FANCY);
                options.cloudStatus().set(CloudStatus.FANCY);
                // Particle quality is left unchanged for 1.21.11 API compatibility.
                options.biomeBlendRadius().set(5);
                options.mipmapLevels().set(4);
                options.enableVsync().set(false);
                options.framerateLimit().set(260);
            }
        }

        options.save();
        if (client.player != null) {
            String label = switch (level) {
                case MAX -> "МАКСИМУМ";
                case MEDIUM -> "СРЕДНЕ";
                case MIN -> "МИНИМУМ";
            };
            client.player.displayClientMessage(Component.literal("WOLF FPS BOOST: " + label), true);
        }
        client.setScreen(parent);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 65, 0xFFFFFF);
        graphics.drawCenteredString(this.font,
            Component.literal("Выбери силу оптимизации производительности"),
            this.width / 2, this.height / 2 - 51, 0xAAAAAA);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private enum Level { MAX, MEDIUM, MIN }
}
