package com.hextech.mob;

import com.hextech.core.HexRegistry;
import com.hextech.hex.Hex;
import com.hextech.compat.HexTags;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;

import java.util.List;

/**
 * 怪物生成时分配海克斯。
 */
public final class MobHexDistributor {

    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) {
            return;
        }
        if (!(event.getEntity() instanceof Mob mob)) {
            return;
        }

        MobHexData data = mob.getCapability(MobHexCapability.MOB_HEX).orElse(null);
        if (data == null || data.allocated()) {
            return;
        }
        data.setAllocated(true);

        double progress = 0.5;
        double chance = HexTags.spawnChance(mob);
        if (mob.getRandom().nextDouble() > chance) {
            return;
        }

        int budget = MobPowerBudget.budgetFor(mob, progress);
        List<Hex> picked = MobPowerBudget.fill(budget, mob.getRandom());
        int spent = 0;
        for (Hex hex : picked) {
            data.hexes().add(hex.id());
            spent += hex.powerCost();
        }
        data.setBudgetSpent(spent);

        if (!picked.isEmpty()) {
            mob.setCustomName(mob.getName().copy().append(" ✦"));
        }
    }

    private MobHexDistributor() {
    }
}
