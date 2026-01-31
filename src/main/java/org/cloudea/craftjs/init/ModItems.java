package org.cloudea.craftjs.init;

import org.cloudea.craftjs.CraftJS;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CraftJS.MODID);

    public static final DeferredItem<BlockItem> CRAFTJS_WORKBENCH = ITEMS.registerSimpleBlockItem(
            "craftjs_workbench",
            ModBlocks.CRAFTJS_WORKBENCH
    );

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
