package org.cloudea.craftjs.menu.slot;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class CraftingSlot extends Slot {
    private final int slotIndex;
    private boolean tagMode = false;

    public CraftingSlot(Container container, int slot, int x, int y) {
        super(container, slot, x, y);
        this.slotIndex = slot;
    }

    public int getSlotIndex() {
        return slotIndex;
    }

    public boolean isTagMode() {
        return tagMode;
    }

    public void setTagMode(boolean tagMode) {
        this.tagMode = tagMode;
    }

    public void toggleTagMode() {
        this.tagMode = !this.tagMode;
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public int getMaxStackSize(ItemStack stack) {
        return 1;
    }
}
