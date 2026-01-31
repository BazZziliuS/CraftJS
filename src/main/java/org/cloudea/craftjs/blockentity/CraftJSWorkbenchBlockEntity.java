package org.cloudea.craftjs.blockentity;

import org.cloudea.craftjs.init.ModBlockEntities;
import org.cloudea.craftjs.menu.CraftJSWorkbenchMenu;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

public class CraftJSWorkbenchBlockEntity extends BlockEntity implements MenuProvider {
    public static final int CRAFTING_SLOTS = 9;
    public static final int RESULT_SLOTS = 1;
    public static final int TOTAL_SLOTS = CRAFTING_SLOTS + RESULT_SLOTS;

    private final NonNullList<ItemStack> craftingSlots = NonNullList.withSize(CRAFTING_SLOTS, ItemStack.EMPTY);
    private final NonNullList<ItemStack> resultSlots = NonNullList.withSize(RESULT_SLOTS, ItemStack.EMPTY);
    private final boolean[] tagMode = new boolean[CRAFTING_SLOTS];
    private boolean shapedMode = true;
    private boolean overrideMode = false;

    public CraftJSWorkbenchBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CRAFTJS_WORKBENCH.get(), pos, state);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.craftjs.workbench");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new CraftJSWorkbenchMenu(containerId, playerInventory, this);
    }

    public ItemStack getCraftingItem(int slot) {
        if (slot >= 0 && slot < CRAFTING_SLOTS) {
            return craftingSlots.get(slot);
        }
        return ItemStack.EMPTY;
    }

    public void setCraftingItem(int slot, ItemStack stack) {
        if (slot >= 0 && slot < CRAFTING_SLOTS) {
            craftingSlots.set(slot, stack);
            setChanged();
        }
    }

    public ItemStack getResultItem() {
        return resultSlots.getFirst();
    }

    public void setResultItem(ItemStack stack) {
        resultSlots.set(0, stack);
        setChanged();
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
            setChanged();
        }
    }

    public void toggleTagMode(int slot) {
        if (slot >= 0 && slot < CRAFTING_SLOTS) {
            tagMode[slot] = !tagMode[slot];
            setChanged();
        }
    }

    public boolean isShapedMode() {
        return shapedMode;
    }

    public void setShapedMode(boolean shaped) {
        this.shapedMode = shaped;
        setChanged();
    }

    public void toggleShapedMode() {
        this.shapedMode = !this.shapedMode;
        setChanged();
    }

    public boolean[] getAllTagModes() {
        return tagMode.clone();
    }

    public boolean isOverrideMode() {
        return overrideMode;
    }

    public void setOverrideMode(boolean override) {
        this.overrideMode = override;
        setChanged();
    }

    public void toggleOverrideMode() {
        this.overrideMode = !this.overrideMode;
        setChanged();
    }

    public NonNullList<ItemStack> getDroppableInventory() {
        NonNullList<ItemStack> items = NonNullList.create();
        items.addAll(craftingSlots);
        items.addAll(resultSlots);
        return items;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);

        CompoundTag craftingTag = new CompoundTag();
        ContainerHelper.saveAllItems(craftingTag, craftingSlots, registries);
        tag.put("CraftingSlots", craftingTag);

        CompoundTag resultTag = new CompoundTag();
        ContainerHelper.saveAllItems(resultTag, resultSlots, registries);
        tag.put("ResultSlots", resultTag);

        byte[] tagModeBytes = new byte[CRAFTING_SLOTS];
        for (int i = 0; i < CRAFTING_SLOTS; i++) {
            tagModeBytes[i] = (byte) (tagMode[i] ? 1 : 0);
        }
        tag.putByteArray("TagMode", tagModeBytes);
        tag.putBoolean("ShapedMode", shapedMode);
        tag.putBoolean("OverrideMode", overrideMode);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);

        if (tag.contains("CraftingSlots")) {
            ContainerHelper.loadAllItems(tag.getCompound("CraftingSlots"), craftingSlots, registries);
        }

        if (tag.contains("ResultSlots")) {
            ContainerHelper.loadAllItems(tag.getCompound("ResultSlots"), resultSlots, registries);
        }

        if (tag.contains("TagMode")) {
            byte[] tagModeBytes = tag.getByteArray("TagMode");
            for (int i = 0; i < Math.min(tagModeBytes.length, CRAFTING_SLOTS); i++) {
                tagMode[i] = tagModeBytes[i] != 0;
            }
        }

        shapedMode = tag.getBoolean("ShapedMode");
        if (!tag.contains("ShapedMode")) {
            shapedMode = true;
        }

        overrideMode = tag.getBoolean("OverrideMode");
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        return tag;
    }
}
