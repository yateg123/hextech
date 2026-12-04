package com.hextech.mob;

import com.hextech.config.HexConfig;
import com.hextech.core.HexRegistry;
import com.hextech.hex.Hex;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;

import java.util.ArrayList;
import java.util.List;

/**
 * 怪物海克斯预算：从怪物池按点数抽取。
 */
public final class MobPowerBudget {

    public static int budgetFor(Mob mob, double playerProgress) {
        int base = (int) (10 + 30 * clamp01(playerProgress));
        return Math.max(0, (int) (base * (1 + HexConfig.G.get() * clamp01(playerProgress))));
    }

    public static List<Hex> fill(int budget, RandomSource random) {
        List<Hex> candidates = new ArrayList<>(HexRegistry.monsterHexes());
        List<Hex> result = new ArrayList<>();
        int remaining = budget;

        while (!candidates.isEmpty()) {
            Hex picked = candidates.remove(random.nextInt(candidates.size()));
            if (picked.powerCost() > remaining) {
                continue;
            }
            result.add(picked);
            remaining -= picked.powerCost();
        }
        return result;
    }

    private static double clamp01(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }

    private MobPowerBudget() {
    }
}
