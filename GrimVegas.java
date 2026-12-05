package com.example.grimvegas;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.api.ModInitializer;

public class GrimVegas implements ModInitializer {
    public static final String MOD_ID = "grimvegas";
    public static final Logger LOG = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        Config.load();
        ModData.init();
        ModEffects.init();
        ModItems.init();
        Events.init();
        LOG.info("Grim Vegas загружен. Азартные игры вредят вашему кошельку.");
    }
}
