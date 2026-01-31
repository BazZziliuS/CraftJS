package org.cloudea.craftjs.api;

import org.cloudea.craftjs.export.ExportResult;

import net.minecraft.world.item.ItemStack;

public interface IRecipeExporter {
    ExportResult export(ExportContext context);

    String getRecipeType();

    record ExportContext(
            ItemStack[] craftingGrid,
            boolean[] tagModes,
            ItemStack result,
            ItemStack[] extraSlots
    ) {
        public ExportContext(ItemStack[] craftingGrid, boolean[] tagModes, ItemStack result) {
            this(craftingGrid, tagModes, result, new ItemStack[0]);
        }
    }
}
