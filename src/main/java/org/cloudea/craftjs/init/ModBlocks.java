package org.cloudea.craftjs.init;

import org.cloudea.craftjs.CraftJS;
import org.cloudea.craftjs.block.CraftJSWorkbenchBlock;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(CraftJS.MODID);

    public static final DeferredBlock<CraftJSWorkbenchBlock> CRAFTJS_WORKBENCH = BLOCKS.register(
            "craftjs_workbench",
            () -> new CraftJSWorkbenchBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(2.5F)
                    .noOcclusion())
    );

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
}
