package org.cloudea.craftjs;

import org.cloudea.craftjs.client.renderer.CraftJSWorkbenchRenderer;
import org.cloudea.craftjs.init.ModBlockEntities;
import org.cloudea.craftjs.init.ModMenuTypes;
import org.cloudea.craftjs.screen.CraftJSWorkbenchScreen;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@Mod(value = CraftJS.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = CraftJS.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public class CraftJSClient {
    public CraftJSClient(ModContainer container) {
        CraftJS.LOGGER.info("CraftJS client initialized");
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.CRAFTJS_WORKBENCH.get(), CraftJSWorkbenchScreen::new);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.CRAFTJS_WORKBENCH.get(), CraftJSWorkbenchRenderer::new);
    }
}
