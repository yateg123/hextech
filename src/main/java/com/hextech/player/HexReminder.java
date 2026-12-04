package com.hextech.player;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * 提醒：只发消息 / HUD 提示，不打开界面。
 */
public final class HexReminder {

    public static void notifyAvailable(ServerPlayer player) {
        player.displayClientMessage(
                Component.translatable("message.hextech.available", "H"),
                true
        );
    }

    private HexReminder() {
    }
}
