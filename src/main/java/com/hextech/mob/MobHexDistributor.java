package com.hextech.mob;

import com.hextech.compat.HexTags;
import com.hextech.util.HexIds;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;

public final class MobHexDistributor {
    public static final ResourceLocation WITHER = HexIds.id("monster_wither_aura");
    public static final ResourceLocation ARMORED = HexIds.id("monster_armored");
    public static final int WITHER_SECONDS = 3;

    public static boolean eligible(Mob mob) {
        return mob instanceof Enemy && !(mob instanceof OwnableEntity pet && pet.getOwnerUUID() != null);
    }

    public static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)
                || !(event.getEntity() instanceof Mob mob) || !eligible(mob)) return;

        MobHexData data = mob.getCapability(MobHexCapability.MOB_HEX).orElse(null);
        if (data == null) return;
        // 0.3.1 的已分配实体可能已经改写过基础值，不能再乘一次。
        if (!data.allocated()) {
            data.setAllocated(true);
            double progress = MobScaling.progress(level);
            MobScaling.apply(mob, progress);
            if (mob.getRandom().nextDouble() < HexTags.spawnChance(mob)) {
                int budget = MobPowerBudget.budgetFor(mob, progress);
                int spent = 0;
                for (var hex : MobPowerBudget.fill(budget, mob.getRandom())) {
                    data.hexes().add(hex.id());
                    spent += hex.powerCost();
                }
                data.setBudgetSpent(spent);
                if (data.isHexed() && !mob.hasCustomName()) {
                    mob.setCustomName(mob.getName().copy().append(" ✦"));
                }
            }
        }
        if (data.hexes().contains(ARMORED)) MobScaling.harden(mob);
    }

    private MobHexDistributor() {}
}
