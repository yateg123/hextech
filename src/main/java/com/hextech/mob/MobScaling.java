package com.hextech.mob;

import com.hextech.player.HexSelectionManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * 怪物强度缩放：按玩家平均海克斯强度提升血量与攻击，但成长速度低于玩家。
 */
public final class MobScaling {

    /** 玩家平均进度 0~1（总强度点数 / 200）。 */
    public static double progress(ServerLevel level) {
        double sum = 0;
        int count = 0;
        for (var player : level.players()) {
            sum += HexSelectionManager.getData(player).totalPowerCost();
            count++;
        }
        if (count == 0) {
            return 0;
        }
        return Math.min(1.0, sum / count / 200.0);
    }

    /**
     * 血量倍率：1 → 4（二次曲线，后期更肉）。
     * 攻击倍率：1 → 1.8（线性，威胁缓慢上升）。
     */
    public static void apply(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) {
            return;
        }
        double progress = progress(level);

        var health = mob.getAttribute(Attributes.MAX_HEALTH);
        if (health != null) {
            double base = health.getBaseValue();
            double scaled = base * (1.0 + 3.0 * progress * progress);
            health.setBaseValue(scaled);
            mob.setHealth((float) scaled);
        }

        var attack = mob.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attack != null) {
            attack.setBaseValue(attack.getBaseValue() * (1.0 + 0.8 * progress));
        }
    }

    private MobScaling() {
    }
}
