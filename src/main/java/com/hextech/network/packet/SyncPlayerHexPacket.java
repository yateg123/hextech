package com.hextech.network.packet;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * S→C：同步玩家数据快照。
 */
public record SyncPlayerHexPacket(CompoundTag data) {

    public static void encode(SyncPlayerHexPacket msg, FriendlyByteBuf buf) {
        buf.writeNbt(msg.data());
    }

    public static SyncPlayerHexPacket decode(FriendlyByteBuf buf) {
        CompoundTag tag = buf.readNbt();
        return new SyncPlayerHexPacket(tag == null ? new CompoundTag() : tag);
    }

    public static void handle(SyncPlayerHexPacket msg, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> com.hextech.client.HexClient.updateLocalData(msg.data())));
        context.setPacketHandled(true);
    }
}
