package dev.wolf.fps;

import com.mojang.brigadier.Command;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.ParticleStatus;
import net.minecraft.network.chat.Component;

import static net.minecraft.commands.Commands.literal;

public final class WolfFpsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(literal("wolf_fps")
                .then(literal("max").executes(context -> applyPreset(Preset.MAX)))
                .then(literal("balanced").executes(context -> applyPreset(Preset.BALANCED)))
                .then(literal("quality").executes(context -> applyPreset(Preset.QUALITY)))
            )
        );
    }

    private static int applyPreset(Preset preset) {
        Minecraft client = Minecraft.getInstance();
        var options = client.options;
        switch (preset) {
            case MAX -> {
                options.renderDistance().set(6);
                options.simulationDistance().set(4);
                options.entityDistanceScaling().set(0.5);
                options.graphicsMode().set(GraphicsStatus.FAST);
                options.cloudStatus().set(CloudStatus.OFF);
                options.particles().set(ParticleStatus.MINIMAL);
                options.biomeBlendRadius().set(0);
                options.mipmapLevels().set(0);
                options.enableVsync().set(false);
                options.framerateLimit().set(260);
            }
            case BALANCED -> {
                options.renderDistance().set(8);
                options.simulationDistance().set(5);
                options.entityDistanceScaling().set(0.75);
                options.graphicsMode().set(GraphicsStatus.FAST);
                options.cloudStatus().set(CloudStatus.OFF);
                options.particles().set(ParticleStatus.DECREASED);
                options.biomeBlendRadius().set(2);
                options.mipmapLevels().set(2);
                options.enableVsync().set(false);
                options.framerateLimit().set(260);
            }
            case QUALITY -> {
                options.renderDistance().set(12);
                options.simulationDistance().set(8);
                options.entityDistanceScaling().set(1.0);
                options.graphicsMode().set(GraphicsStatus.FANCY);
                options.cloudStatus().set(CloudStatus.FANCY);
                options.particles().set(ParticleStatus.ALL);
                options.biomeBlendRadius().set(5);
                options.mipmapLevels().set(4);
                options.enableVsync().set(false);
                options.framerateLimit().set(260);
            }
        }
        options.save();
        if (client.player != null) {
            client.player.displayClientMessage(
                Component.literal("WOLF FPS: " + preset.name() + " preset applied"), true);
        }
        return Command.SINGLE_SUCCESS;
    }

    private enum Preset { MAX, BALANCED, QUALITY }
}
