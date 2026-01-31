package org.cloudea.craftjs.network;

import org.cloudea.craftjs.menu.CraftJSWorkbenchMenu;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SyncSlotTagModePacket(int slot, boolean tagMode) implements CustomPacketPayload {
    public static final Type<SyncSlotTagModePacket> TYPE = new Type<>(ModPackets.id("sync_slot_tag_mode"));

    public static final StreamCodec<ByteBuf, SyncSlotTagModePacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, SyncSlotTagModePacket::slot,
            ByteBufCodecs.BOOL, SyncSlotTagModePacket::tagMode,
            SyncSlotTagModePacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncSlotTagModePacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer serverPlayer) {
                if (serverPlayer.containerMenu instanceof CraftJSWorkbenchMenu menu) {
                    menu.setTagMode(packet.slot(), packet.tagMode());
                }
            }
        });
    }
}
