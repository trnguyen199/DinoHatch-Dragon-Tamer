package com.dinohatch.mod.platform;

import com.dinohatch.mod.DinoHatchMod;
import com.dinohatch.mod.platform.services.IPlatformHelper;
import com.dinohatch.mod.platform.services.IRegistryHelper;

import java.util.Iterator;
import java.util.ServiceLoader;

public class Services {
    public static final IPlatformHelper PLATFORM = load(IPlatformHelper.class);
    public static final IRegistryHelper REGISTRY = load(IRegistryHelper.class);

    public static <T> T load(Class<T> clazz) {
        Iterator<T> iterator = ServiceLoader.load(clazz).iterator();
        if (!iterator.hasNext()) {
            throw new NullPointerException("Failed to load service for " + clazz.getName());
        }
        final T loadedService = iterator.next();
        DinoHatchMod.LOGGER.debug("Loaded {} for service {}", loadedService, clazz);
        return loadedService;
    }
}
