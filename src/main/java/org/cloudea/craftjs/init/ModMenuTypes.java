package org.cloudea.craftjs.init;

import org.cloudea.craftjs.CraftJS;
import org.cloudea.craftjs.menu.CraftJSWorkbenchMenu;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENU_TYPES =
            DeferredRegister.create(Registries.MENU, CraftJS.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<CraftJSWorkbenchMenu>> CRAFTJS_WORKBENCH =
            MENU_TYPES.register("craftjs_workbench",
                    () -> IMenuTypeExtension.create(CraftJSWorkbenchMenu::new));

    public static void register(IEventBus modEventBus) {
        MENU_TYPES.register(modEventBus);
    }
}
