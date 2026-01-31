package org.cloudea.craftjs.api;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.cloudea.craftjs.CraftJS;

import net.minecraft.resources.ResourceLocation;

public class WorkbenchRegistry {
    private static final Map<ResourceLocation, IWorkbenchType> REGISTRY = new ConcurrentHashMap<>();

    public static void register(IWorkbenchType workbenchType) {
        ResourceLocation id = workbenchType.getId();
        if (REGISTRY.containsKey(id)) {
            CraftJS.LOGGER.warn("Workbench type {} is already registered, overwriting", id);
        }
        REGISTRY.put(id, workbenchType);
        CraftJS.LOGGER.info("Registered workbench type: {}", id);
    }

    public static IWorkbenchType get(ResourceLocation id) {
        return REGISTRY.get(id);
    }

    public static boolean contains(ResourceLocation id) {
        return REGISTRY.containsKey(id);
    }

    public static Collection<IWorkbenchType> getAll() {
        return Collections.unmodifiableCollection(REGISTRY.values());
    }

    public static void unregister(ResourceLocation id) {
        REGISTRY.remove(id);
    }

    public static void clear() {
        REGISTRY.clear();
    }
}
