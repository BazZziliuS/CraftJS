package org.cloudea.craftjs.api;

import java.util.List;

import net.minecraft.resources.ResourceLocation;

public interface IWorkbenchType {
    ResourceLocation getId();

    int getGridWidth();

    int getGridHeight();

    int getResultSlots();

    default List<SlotDefinition> getExtraSlots() {
        return List.of();
    }

    IRecipeExporter getExporter();

    default String getDisplayName() {
        return getId().getPath();
    }
}
