package org.cloudea.craftjs.menu;

import org.cloudea.craftjs.blockentity.CraftJSWorkbenchBlockEntity;
import org.cloudea.craftjs.init.ModBlocks;
import org.cloudea.craftjs.init.ModMenuTypes;
import org.cloudea.craftjs.menu.slot.CraftingSlot;
import org.cloudea.craftjs.menu.slot.ResultSlot;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class CraftJSWorkbenchMenu extends AbstractContainerMenu {
    private static final int CRAFTING_SLOTS = 9;
    private static final int RESULT_SLOTS = 1;
    private static final int PLAYER_INVENTORY_SLOTS = 27;
    private static final int PLAYER_HOTBAR_SLOTS = 9;

    private static final int CRAFTING_SLOT_START = 0;
    private static final int CRAFTING_SLOT_END = CRAFTING_SLOTS;
    private static final int RESULT_SLOT = CRAFTING_SLOTS;
    private static final int PLAYER_INVENTORY_START = CRAFTING_SLOTS + RESULT_SLOTS;
    private static final int PLAYER_INVENTORY_END = PLAYER_INVENTORY_START + PLAYER_INVENTORY_SLOTS;
    private static final int PLAYER_HOTBAR_START = PLAYER_INVENTORY_END;
    private static final int PLAYER_HOTBAR_END = PLAYER_HOTBAR_START + PLAYER_HOTBAR_SLOTS;

    private final CraftJSWorkbenchBlockEntity blockEntity;
    private final ContainerLevelAccess access;
    private final Container craftingContainer;
    private final Container resultContainer;

    private final boolean[] tagMode = new boolean[CRAFTING_SLOTS];
    private boolean shapedMode = true;
    private boolean overrideMode = false;

    public CraftJSWorkbenchMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, getBlockEntity(playerInventory, extraData));
    }

    private static CraftJSWorkbenchBlockEntity getBlockEntity(Inventory playerInventory, FriendlyByteBuf extraData) {
        BlockPos pos = extraData.readBlockPos();
        if (playerInventory.player.level().getBlockEntity(pos) instanceof CraftJSWorkbenchBlockEntity be) {
            return be;
        }
        throw new IllegalStateException("Block entity not found at " + pos);
    }

    public CraftJSWorkbenchMenu(int containerId, Inventory playerInventory, CraftJSWorkbenchBlockEntity blockEntity) {
        super(ModMenuTypes.CRAFTJS_WORKBENCH.get(), containerId);
        this.blockEntity = blockEntity;
        this.access = ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos());

        this.craftingContainer = new SimpleContainer(CRAFTING_SLOTS) {
            @Override
            public ItemStack getItem(int slot) {
                return blockEntity.getCraftingItem(slot);
            }

            @Override
            public void setItem(int slot, ItemStack stack) {
                blockEntity.setCraftingItem(slot, stack);
            }

            @Override
            public ItemStack removeItem(int slot, int amount) {
                ItemStack current = getItem(slot);
                if (current.isEmpty()) return ItemStack.EMPTY;
                ItemStack removed = current.split(amount);
                setItem(slot, current);
                return removed;
            }

            @Override
            public ItemStack removeItemNoUpdate(int slot) {
                ItemStack current = getItem(slot);
                setItem(slot, ItemStack.EMPTY);
                return current;
            }

            @Override
            public void setChanged() {
                blockEntity.setChanged();
            }
        };

        this.resultContainer = new SimpleContainer(RESULT_SLOTS) {
            @Override
            public ItemStack getItem(int slot) {
                return blockEntity.getResultItem();
            }

            @Override
            public void setItem(int slot, ItemStack stack) {
                blockEntity.setResultItem(stack);
            }

            @Override
            public ItemStack removeItem(int slot, int amount) {
                ItemStack current = getItem(slot);
                if (current.isEmpty()) return ItemStack.EMPTY;
                ItemStack removed = current.split(amount);
                setItem(slot, current);
                return removed;
            }

            @Override
            public ItemStack removeItemNoUpdate(int slot) {
                ItemStack current = getItem(slot);
                setItem(slot, ItemStack.EMPTY);
                return current;
            }

            @Override
            public void setChanged() {
                blockEntity.setChanged();
            }
        };

        // Sync tag and shaped mode from block entity
        for (int i = 0; i < CRAFTING_SLOTS; i++) {
            tagMode[i] = blockEntity.isTagMode(i);
        }
        shapedMode = blockEntity.isShapedMode();
        overrideMode = blockEntity.isOverrideMode();

        // Crafting grid (3x3)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                int slotIndex = col + row * 3;
                CraftingSlot slot = new CraftingSlot(craftingContainer, slotIndex, 30 + col * 18, 17 + row * 18);
                slot.setTagMode(tagMode[slotIndex]);
                this.addSlot(slot);
            }
        }

        // Result slot
        this.addSlot(new ResultSlot(resultContainer, 0, 124, 35));

        // Player inventory
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }

        // Player hotbar
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }
    }

    public CraftJSWorkbenchBlockEntity getBlockEntity() {
        return blockEntity;
    }

    public boolean isTagMode(int slot) {
        if (slot >= 0 && slot < CRAFTING_SLOTS) {
            return tagMode[slot];
        }
        return false;
    }

    public void setTagMode(int slot, boolean mode) {
        if (slot >= 0 && slot < CRAFTING_SLOTS) {
            tagMode[slot] = mode;
            if (slots.get(slot) instanceof CraftingSlot craftingSlot) {
                craftingSlot.setTagMode(mode);
            }
            blockEntity.setTagMode(slot, mode);
        }
    }

    public void toggleTagMode(int slot) {
        if (slot >= 0 && slot < CRAFTING_SLOTS) {
            setTagMode(slot, !tagMode[slot]);
        }
    }

    public boolean isShapedMode() {
        return shapedMode;
    }

    public void setShapedMode(boolean shaped) {
        this.shapedMode = shaped;
        blockEntity.setShapedMode(shaped);
    }

    public void toggleShapedMode() {
        setShapedMode(!shapedMode);
    }

    public boolean[] getAllTagModes() {
        return tagMode.clone();
    }

    public ItemStack[] getCraftingItems() {
        ItemStack[] items = new ItemStack[CRAFTING_SLOTS];
        for (int i = 0; i < CRAFTING_SLOTS; i++) {
            items[i] = blockEntity.getCraftingItem(i);
        }
        return items;
    }

    public ItemStack getResultItem() {
        return blockEntity.getResultItem();
    }

    public boolean isOverrideMode() {
        return overrideMode;
    }

    public void setOverrideMode(boolean override) {
        this.overrideMode = override;
        blockEntity.setOverrideMode(override);
    }

    public void toggleOverrideMode() {
        setOverrideMode(!overrideMode);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);

        if (slot.hasItem()) {
            ItemStack slotStack = slot.getItem();
            result = slotStack.copy();

            if (slotIndex < PLAYER_INVENTORY_START) {
                // From workbench to player inventory
                if (!this.moveItemStackTo(slotStack, PLAYER_INVENTORY_START, PLAYER_HOTBAR_END, true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                // From player inventory to workbench
                // Find empty crafting slot
                boolean moved = false;
                for (int i = CRAFTING_SLOT_START; i < CRAFTING_SLOT_END; i++) {
                    if (!slots.get(i).hasItem()) {
                        ItemStack singleItem = slotStack.copyWithCount(1);
                        slots.get(i).set(singleItem);
                        slotStack.shrink(1);
                        moved = true;
                        break;
                    }
                }
                if (!moved) {
                    return ItemStack.EMPTY;
                }
            }

            if (slotStack.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }

        return result;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.CRAFTJS_WORKBENCH.get());
    }
}
