package org.cloudea.craftjs.network;

import org.cloudea.craftjs.CraftJS;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = CraftJS.MODID, bus = EventBusSubscriber.Bus.MOD)
public class ModPackets {
    public static void register(IEventBus modEventBus) {
        // Registration happens via @SubscribeEvent
    }

    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(CraftJS.MODID).versioned("1.0.0");

        registrar.playToServer(
                SyncSlotTagModePacket.TYPE,
                SyncSlotTagModePacket.STREAM_CODEC,
                SyncSlotTagModePacket::handle
        );

        registrar.playToServer(
                SyncShapedModePacket.TYPE,
                SyncShapedModePacket.STREAM_CODEC,
                SyncShapedModePacket::handle
        );

        registrar.playToServer(
                SyncOverrideModePacket.TYPE,
                SyncOverrideModePacket.STREAM_CODEC,
                SyncOverrideModePacket::handle
        );
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(CraftJS.MODID, path);
    }
}
