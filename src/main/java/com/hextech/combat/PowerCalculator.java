package com.hextech.combat;

import com.hextech.config.HexConfig;
import com.hextech.core.HexRegistry;
import com.hextech.hex.Hex;
import com.hextech.mob.MobHexData;
import com.hextech.player.PlayerHexData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * 战力计算。Phase 1 用简单公式，Phase 2 再细化。
 */
public final class PowerCalculator {

    public static double playerPower(ServerPlayer player, PlayerHexData data) {
        double level = player.experienceLevel;
        double gear = gearScore(player);
        double hexPower = 0;
        for (var entry : data.hexes().entrySet()) {
            Hex hex = HexRegistry.getPlayerHex(entry.getKey()).orElse(null);
            if (hex != null) {
                hexPower += hex.powerCost() * entry.getValue();
            }
        }
        double status = player.getActiveEffects().size() * 0.2;
        return 1.0 * level + 0.5 * gear + 0.8 * hexPower + 0.2 * status;
    }

    public static double mobPower(Mob mob, MobHexData data) {
        double base = mob.getAttributeValue(Attributes.MAX_HEALTH)
                + mob.getAttributeValue(Attributes.ATTACK_DAMAGE) * 4
                + mob.getAttributeValue(Attributes.ARMOR) * 2;
        double hexBonus = 0;
        for (ResourceLocation id : data.hexes()) {
            Hex hex = HexRegistry.get(id).orElse(null);
            if (hex != null) {
                hexBonus += hex.powerCost();
            }
        }
        return base * (1 + 0.05 * hexBonus);
    }

    private static double gearScore(ServerPlayer player) {
        double score = 0;
        for (var stack : player.getArmorSlots()) {
            if (!stack.isEmpty()) {
                score += 2;
            }
        }
        if (!player.getMainHandItem().isEmpty()) {
            score += 2;
        }
        return score;
    }

    private PowerCalculator() {
    }
}
