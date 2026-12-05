package com.hextech.network.packet;

import com.hextech.client.HexClient;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * S→C：显示一条属性变化提示（经验条上方，淡出）。
 */
public record HexToastPacket(String text, int color) {

    public static void encode(HexToastPacket msg, FriendlyByteBuf buf) {
        buf.writeUtf(msg.text());
        buf.writeInt(msg.color());
    }

    public static HexToastPacket decode(FriendlyByteBuf buf) {
        return new HexToastPacket(buf.readUtf(), buf.readInt());
    }

    public static void handle(HexToastPacket msg, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> HexClient.showToast(msg.text(), msg.color())));
        context.setPacketHandled(true);
    }
}
