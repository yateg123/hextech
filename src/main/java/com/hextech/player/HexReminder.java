package com.hextech.player;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class HexReminder {
    private static Component key() {
        return Component.keybind("key.hextech.open");
    }

    public static void notifyAvailable(ServerPlayer player) {
        player.displayClientMessage(Component.translatable("message.hextech.available", key()), true);
    }

    public static void notifyFull(ServerPlayer player, boolean complete) {
        player.displayClientMessage(complete ? Component.literal("所有海克斯均已满层")
                : Component.literal("待选次数已满，按 ").append(key()).append(" 选择"), true);
    }

    private HexReminder() {}
}
