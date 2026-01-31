package org.cloudea.craftjs.util;

import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.item.ItemStack;

public class NBTHelper {
    public static String serializeComponents(ItemStack stack) {
        if (stack.isEmpty()) {
            return "";
        }

        DataComponentPatch patch = stack.getComponentsPatch();
        if (patch.isEmpty()) {
            return "";
        }

        // In 1.21+, components are serialized differently
        // For KubeJS, we need to output component-based format
        StringBuilder sb = new StringBuilder();
        sb.append("{");

        // TODO: Implement proper component serialization for KubeJS
        // For now, we'll just indicate that custom data exists

        sb.append("}");
        return sb.toString();
    }

    public static String formatComponentsForKubeJS(ItemStack stack) {
        if (!hasCustomComponents(stack)) {
            return "";
        }
        // KubeJS 1.21 uses a different syntax for components
        // For basic usage, we can skip complex component serialization
        return "";
    }

    public static boolean hasCustomComponents(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return !stack.getComponentsPatch().isEmpty();
    }
}
