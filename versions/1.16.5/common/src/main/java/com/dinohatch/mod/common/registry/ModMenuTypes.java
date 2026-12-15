package com.dinohatch.mod.common.registry;

import com.dinohatch.mod.common.menu.DinoMenu;
import com.dinohatch.mod.common.menu.FeedingTroughMenu;
import com.dinohatch.mod.common.menu.IncubatorMenu;
import com.dinohatch.mod.platform.Services;
import net.minecraft.inventory.container.ContainerType;

import java.util.function.Supplier;

public class ModMenuTypes {
    public static final Supplier<ContainerType<IncubatorMenu>> INCUBATOR_MENU =
            Services.REGISTRY.registerPosMenu("incubator_menu", IncubatorMenu::new);

    public static final Supplier<ContainerType<FeedingTroughMenu>> FEEDING_TROUGH_MENU =
            Services.REGISTRY.registerPosMenu("feeding_trough_menu", FeedingTroughMenu::new);

    public static final Supplier<ContainerType<DinoMenu>> DINO_MENU =
            Services.REGISTRY.registerEntityMenu("dino_menu", DinoMenu::new);

    public static void init() {
    }
}
