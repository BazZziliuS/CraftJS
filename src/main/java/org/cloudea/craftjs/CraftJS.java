package org.cloudea.craftjs;

import org.cloudea.craftjs.init.ModBlockEntities;
import org.cloudea.craftjs.init.ModBlocks;
import org.cloudea.craftjs.init.ModCreativeTabs;
import org.cloudea.craftjs.init.ModItems;
import org.cloudea.craftjs.init.ModMenuTypes;
import org.cloudea.craftjs.network.ModPackets;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod(CraftJS.MODID)
public class CraftJS {
    public static final String MODID = "craftjs";
    public static final Logger LOGGER = LogUtils.getLogger();

    public CraftJS(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);

        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModMenuTypes.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        ModPackets.register(modEventBus);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        LOGGER.info("CraftJS initialized");
    }
}
