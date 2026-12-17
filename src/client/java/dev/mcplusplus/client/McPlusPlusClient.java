package dev.mcplusplus.client;

import dev.mcplusplus.McPlusPlus;
import dev.mcplusplus.core.Features;
import net.fabricmc.api.ClientModInitializer;

public final class McPlusPlusClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        var features = new Features();
        features.add("copper", dev.mcplusplus.client.copper.CopperClient::register);
        features.initialize();
        McPlusPlus.LOGGER.info("Client features loaded: {}", features.ids());
    }
}
