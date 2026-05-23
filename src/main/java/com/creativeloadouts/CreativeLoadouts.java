package com.creativeloadouts;

import com.creativeloadouts.preset.PresetManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Environment(EnvType.CLIENT)
public class CreativeLoadouts implements ClientModInitializer {

    public static final String MOD_ID = "creative_loadouts";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        // Load presets from disk on startup so they are ready when the screen opens.
        PresetManager.getInstance().load();
        LOGGER.info("Creative Loadouts initialised.");
    }
}
