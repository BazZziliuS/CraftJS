package org.cloudea.craftjs.api;

import java.util.Collection;

import net.minecraft.resources.ResourceLocation;

public final class CraftJSAPI {
    private CraftJSAPI() {
        // Utility class
    }

    public static void registerWorkbench(IWorkbenchType type) {
        WorkbenchRegistry.register(type);
    }

    public static IWorkbenchType getWorkbench(ResourceLocation id) {
        return WorkbenchRegistry.get(id);
    }

    public static Collection<IWorkbenchType> getAllWorkbenches() {
        return WorkbenchRegistry.getAll();
    }

    public static boolean isWorkbenchRegistered(ResourceLocation id) {
        return WorkbenchRegistry.contains(id);
    }
}
