package dev.aicheatclient;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AiCheatClient implements ModInitializer {
    public static final String MOD_ID = "aicheatclient";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("AiCheatClient base initialized.");
    }
}
