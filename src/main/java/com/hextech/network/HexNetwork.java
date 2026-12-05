package com.hextech.network;

import com.hextech.HexTech;
import com.hextech.network.packet.CancelSelectionPacket;
import com.hextech.network.packet.HexToastPacket;
import com.hextech.network.packet.OpenRequestPacket;
import com.hextech.network.packet.OpenSelectionPacket;
import com.hextech.network.packet.SelectHexPacket;
import com.hextech.network.packet.SyncPlayerHexPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

/**
 * 网络通道。
 */
public final class HexNetwork {

    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(HexTech.MODID, "main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals
    );

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++,
                OpenSelectionPacket.class,
                OpenSelectionPacket::encode,
                OpenSelectionPacket::decode,
                OpenSelectionPacket::handle);
        CHANNEL.registerMessage(id++,
                OpenRequestPacket.class,
                OpenRequestPacket::encode,
                OpenRequestPacket::decode,
                OpenRequestPacket::handle);
        CHANNEL.registerMessage(id++,
                SelectHexPacket.class,
                SelectHexPacket::encode,
                SelectHexPacket::decode,
                SelectHexPacket::handle);
        CHANNEL.registerMessage(id++,
                CancelSelectionPacket.class,
                CancelSelectionPacket::encode,
                CancelSelectionPacket::decode,
                CancelSelectionPacket::handle);
        CHANNEL.registerMessage(id++,
                HexToastPacket.class,
                HexToastPacket::encode,
                HexToastPacket::decode,
                HexToastPacket::handle);
        CHANNEL.registerMessage(id++,
                SyncPlayerHexPacket.class,
                SyncPlayerHexPacket::encode,
                SyncPlayerHexPacket::decode,
                SyncPlayerHexPacket::handle);
    }

    private HexNetwork() {
    }
}
