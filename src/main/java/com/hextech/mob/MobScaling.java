package com.hextech.mob;

import com.hextech.player.HexSelectionManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.UUID;

public final class MobScaling {
    private static final UUID HEALTH = UUID.fromString("f436b98f-e777-4b59-b966-bba1f5cb5130");
    private static final UUID DAMAGE = UUID.fromString("65ef87f4-87e5-4b44-9671-643c8c0a5784");
    private static final UUID ARMOR = UUID.fromString("e1c56c7b-a95d-48b4-9db3-a3567bb0a3d4");
    public static final int ARMOR_BONUS = 4;

    public static double progress(ServerLevel level) {
        double sum = 0;
        int count = 0;
        for (var player : level.players()) {
            sum += HexSelectionManager.getData(player).totalPowerCost();
            count++;
        }
        return count == 0 ? 0.0 : Math.min(1.0, sum / count / 200.0);
    }

    /** 只给首次分配的敌对生物添加加成，不覆盖基础属性或抹掉已有伤势。 */
    public static void apply(Mob mob, double progress) {
        if (progress <= 0) return;
        var health = mob.getAttribute(Attributes.MAX_HEALTH);
        if (health != null && health.getModifier(HEALTH) == null) {
            float before = mob.getMaxHealth();
            float fraction = before <= 0 ? 0 : mob.getHealth() / before;
            add(health, HEALTH, "health", health.getBaseValue() * 3.0 * progress * progress);
            mob.setHealth(fraction * mob.getMaxHealth());
        }
        var attack = mob.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attack != null) add(attack, DAMAGE, "damage", attack.getBaseValue() * 0.8 * progress);
    }

    public static void harden(Mob mob) {
        add(mob.getAttribute(Attributes.ARMOR), ARMOR, "armor", ARMOR_BONUS);
    }

    private static void add(AttributeInstance attr, UUID uuid, String key, double amount) {
        if (attr != null && amount != 0 && attr.getModifier(uuid) == null) {
            attr.addPermanentModifier(new AttributeModifier(uuid, "hextech:mob_" + key, amount,
                    AttributeModifier.Operation.ADDITION));
        }
    }

    private MobScaling() {}
}
