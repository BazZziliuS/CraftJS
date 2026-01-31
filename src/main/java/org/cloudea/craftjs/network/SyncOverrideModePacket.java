package org.cloudea.craftjs.network;

import org.cloudea.craftjs.menu.CraftJSWorkbenchMenu;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SyncOverrideModePacket(boolean overrideMode) implements CustomPacketPayload {
    public static final Type<SyncOverrideModePacket> TYPE = new Type<>(ModPackets.id("sync_override_mode"));

    public static final StreamCodec<ByteBuf, SyncOverrideModePacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, SyncOverrideModePacket::overrideMode,
            SyncOverrideModePacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncOverrideModePacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer serverPlayer) {
                if (serverPlayer.containerMenu instanceof CraftJSWorkbenchMenu menu) {
                    menu.setOverrideMode(packet.overrideMode());
                }
            }
        });
    }
}
