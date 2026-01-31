package org.cloudea.craftjs.init;

import org.cloudea.craftjs.CraftJS;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CraftJS.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> CRAFTJS_TAB = CREATIVE_MODE_TABS.register(
            "craftjs_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.craftjs"))
                    .withTabsBefore(CreativeModeTabs.COMBAT)
                    .icon(() -> ModItems.CRAFTJS_WORKBENCH.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.CRAFTJS_WORKBENCH.get());
                    })
                    .build()
    );

    public static void register(IEventBus modEventBus) {
        CREATIVE_MODE_TABS.register(modEventBus);
    }
}
