package org.cloudea.craftjs.util;

import java.util.Optional;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ItemStackHelper {
    public static String getItemId(ItemStack stack) {
        if (stack.isEmpty()) {
            return "";
        }
        ResourceLocation key = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return key.toString();
    }

    public static Optional<TagKey<Item>> getFirstTag(ItemStack stack) {
        if (stack.isEmpty()) {
            return Optional.empty();
        }
        return stack.getTags().findFirst();
    }

    public static String getTagString(ItemStack stack) {
        return getFirstTag(stack)
                .map(tag -> "#" + tag.location().toString())
                .orElse(getItemId(stack));
    }

    public static boolean hasItemTag(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return stack.getTags().findAny().isPresent();
    }

    public static String formatForKubeJS(ItemStack stack, boolean useTag) {
        if (stack.isEmpty()) {
            return "";
        }

        if (useTag) {
            Optional<TagKey<Item>> tag = getFirstTag(stack);
            if (tag.isPresent()) {
                return "'#" + tag.get().location().toString() + "'";
            }
        }

        String itemId = getItemId(stack);

        // In 1.21+, check for custom components instead of NBT
        if (NBTHelper.hasCustomComponents(stack)) {
            return "Item.of('" + itemId + "'" + NBTHelper.formatComponentsForKubeJS(stack) + ")";
        }

        return "'" + itemId + "'";
    }

    public static String formatResultForKubeJS(ItemStack stack) {
        if (stack.isEmpty()) {
            return "";
        }

        String itemId = getItemId(stack);

        if (NBTHelper.hasCustomComponents(stack)) {
            String components = NBTHelper.formatComponentsForKubeJS(stack);
            if (stack.getCount() > 1) {
                return "Item.of('" + itemId + "'" + components + ").withCount(" + stack.getCount() + ")";
            }
            return "Item.of('" + itemId + "'" + components + ")";
        }

        if (stack.getCount() > 1) {
            return "Item.of('" + itemId + "', " + stack.getCount() + ")";
        }

        return "Item.of('" + itemId + "')";
    }
}
