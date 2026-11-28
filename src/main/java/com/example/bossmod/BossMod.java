package com.example.bossmod;

import com.example.bossmod.entity.ModEntities;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BossMod implements ModInitializer {
    public static final String MOD_ID = "bossmod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModEntities.registerEntities();
        LOGGER.info("BossMod inicializado para Fabric 1.21.4");
    }
}
