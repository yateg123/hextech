package com.hextech.player;

import com.hextech.config.HexConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/**
 * 死亡双复活。
 */
public final class ReviveManager {

    public static void recordDeath(ServerPlayer player) {
        PlayerHexData data = HexSelectionManager.getData(player);
        data.setDeathPos(player.blockPosition());
        HexSelectionManager.sync(player, data);
    }

    public static boolean reviveInPlace(ServerPlayer player) {
        PlayerHexData data = HexSelectionManager.getData(player);
        BlockPos pos = data.deathPos();
        if (pos == null) {
            return false;
        }

        int cost = (int) Math.ceil(HexConfig.ESSENCE_MAX.get() * 0.1);
        if (data.essence() < cost) {
            player.displayClientMessage(
                    net.minecraft.network.chat.Component.translatable("message.hextech.not_enough_essence"),
                    true
            );
            return false;
        }

        data.addEssence(-cost);
        data.setDeathPos(null);

        ServerLevel level = player.serverLevel();
        player.teleportTo(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5,
                player.getYRot(), player.getXRot());
        player.setHealth(player.getMaxHealth() * 0.5f);

        HexSelectionManager.sync(player, data);
        return true;
    }

    private ReviveManager() {
    }
}
