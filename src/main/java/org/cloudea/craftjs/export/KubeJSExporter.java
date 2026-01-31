package org.cloudea.craftjs.export;

import net.minecraft.world.item.ItemStack;

public abstract class KubeJSExporter {
    public abstract ExportResult export(ItemStack[] craftingGrid, boolean[] tagModes, ItemStack result);

    public abstract String getRecipeType();

    protected boolean isGridEmpty(ItemStack[] grid) {
        for (ItemStack stack : grid) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    protected boolean hasAnyIngredient(ItemStack[] grid) {
        return !isGridEmpty(grid);
    }
}
