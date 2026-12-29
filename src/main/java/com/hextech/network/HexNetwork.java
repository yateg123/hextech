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
import net.minecraftforge.network.NetworkDirection;

import java.util.Optional;
import net.minecraftforge.network.simple.SimpleChannel;

/**
 * 网络通道。
 */
public final class HexNetwork {

    private static final String PROTOCOL = "2";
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
                OpenSelectionPacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++,
                OpenRequestPacket.class,
                OpenRequestPacket::encode,
                OpenRequestPacket::decode,
                OpenRequestPacket::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(id++,
                SelectHexPacket.class,
                SelectHexPacket::encode,
                SelectHexPacket::decode,
                SelectHexPacket::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(id++,
                CancelSelectionPacket.class,
                CancelSelectionPacket::encode,
                CancelSelectionPacket::decode,
                CancelSelectionPacket::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(id++,
                HexToastPacket.class,
                HexToastPacket::encode,
                HexToastPacket::decode,
                HexToastPacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++,
                SyncPlayerHexPacket.class,
                SyncPlayerHexPacket::encode,
                SyncPlayerHexPacket::decode,
                SyncPlayerHexPacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    private HexNetwork() {
    }
}
