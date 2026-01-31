package org.cloudea.craftjs.init;

import org.cloudea.craftjs.CraftJS;
import org.cloudea.craftjs.blockentity.CraftJSWorkbenchBlockEntity;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, CraftJS.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CraftJSWorkbenchBlockEntity>> CRAFTJS_WORKBENCH =
            BLOCK_ENTITIES.register("craftjs_workbench",
                    () -> BlockEntityType.Builder.of(
                            CraftJSWorkbenchBlockEntity::new,
                            ModBlocks.CRAFTJS_WORKBENCH.get()
                    ).build(null));

    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITIES.register(modEventBus);
    }
}
