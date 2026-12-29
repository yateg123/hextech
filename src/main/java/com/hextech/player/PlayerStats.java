package com.hextech.player;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** 五项服务端数值。比较原始值，显示精度由客户端决定。 */
record PlayerStats(double attack, double health, double armor, double speed, double attackSpeed) {
    static PlayerStats read(ServerPlayer player) {
        return new PlayerStats(player.getAttributeValue(Attributes.ATTACK_DAMAGE),
                player.getMaxHealth(), player.getAttributeValue(Attributes.ARMOR),
                player.getAttributeValue(Attributes.MOVEMENT_SPEED),
                player.getAttributeValue(Attributes.ATTACK_SPEED));
    }
}
