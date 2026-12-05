package com.hextech.network.packet;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * S→C：同步玩家数据快照 + 服务端权威属性值。
 */
public record SyncPlayerHexPacket(
        CompoundTag data,
        double attack,
        double health,
        double armor,
        double speed,
        double attackSpeed
) {

    public static void encode(SyncPlayerHexPacket msg, FriendlyByteBuf buf) {
        buf.writeNbt(msg.data());
        buf.writeDouble(msg.attack());
        buf.writeDouble(msg.health());
        buf.writeDouble(msg.armor());
        buf.writeDouble(msg.speed());
        buf.writeDouble(msg.attackSpeed());
    }

    public static SyncPlayerHexPacket decode(FriendlyByteBuf buf) {
        CompoundTag tag = buf.readNbt();
        return new SyncPlayerHexPacket(
                tag == null ? new CompoundTag() : tag,
                buf.readDouble(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readDouble()
        );
    }

    public static void handle(SyncPlayerHexPacket msg, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> com.hextech.client.HexClient.updateLocalData(
                        msg.data(), msg.attack(), msg.health(), msg.armor(), msg.speed(), msg.attackSpeed())));
        context.setPacketHandled(true);
    }
}
