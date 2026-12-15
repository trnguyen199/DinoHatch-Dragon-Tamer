package com.dinohatch.mod;

import com.dinohatch.mod.common.registry.ModArmorMaterials;
import com.dinohatch.mod.common.registry.ModBlockEntities;
import com.dinohatch.mod.common.registry.ModBlocks;
import com.dinohatch.mod.common.registry.ModCreativeTabs;
import com.dinohatch.mod.common.registry.ModDataComponents;
import com.dinohatch.mod.common.registry.ModEntities;
import com.dinohatch.mod.common.registry.ModItems;
import com.dinohatch.mod.common.registry.ModLootFunctions;
import com.dinohatch.mod.common.registry.ModMenuTypes;
import com.dinohatch.mod.common.registry.ModMobEffects;
import com.dinohatch.mod.platform.Services;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DinoHatchMod {
    public static final String MOD_ID = "dinohatch";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static void init() {
        DinoHatchConfig.load();
        ModDataComponents.init();
        ModMobEffects.init();
        ModArmorMaterials.init();
        ModBlocks.init();
        ModItems.init();
        ModBlockEntities.init();
        ModEntities.init();
        ModMenuTypes.init();
        ModLootFunctions.init();
        ModCreativeTabs.init();

        LOGGER.info("DinoHatch initialized on platform: {}", Services.PLATFORM.getPlatformName());
    }
}
