package dev.fclvisual.client;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class FclVisualClient implements ClientModInitializer {
    public static final String MOD_ID = "fclvisualclient";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        LOGGER.info("FCL Visual Client 0.1.0 loaded.");
    }
}
