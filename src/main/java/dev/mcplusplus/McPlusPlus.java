package dev.mcplusplus;

import dev.mcplusplus.core.Features;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class McPlusPlus implements ModInitializer {
    public static final String MOD_ID = "mcplusplus";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        var features = new Features();
        features.add("copper", dev.mcplusplus.copper.Copper::register);
        features.initialize();
        LOGGER.info("Common features loaded: {}", features.ids());
    }
}
