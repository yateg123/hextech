package com.hextech.hex;

import com.hextech.core.HexRegistry;
import com.hextech.player.PlayerHexData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.List;

/**
 * 三选一抽取逻辑。
 */
public final class HexRoller {

    /**
     * 从玩家池抽 {@code count} 个不重复海克斯。
     */
    public static List<Hex> roll(ServerPlayer player, PlayerHexData data, int count, RandomSource random) {
        List<Hex> candidates = new ArrayList<>();
        for (Hex hex : HexRegistry.playerHexes()) {
            if (hex.maxStacks() > 0 && data.stacksOf(hex.id()) >= hex.maxStacks()) {
                continue;
            }
            candidates.add(hex);
        }

        List<Hex> result = new ArrayList<>();
        for (int i = 0; i < count && !candidates.isEmpty(); i++) {
            Hex picked = weightedPick(candidates, random);
            candidates.remove(picked);
            result.add(picked);
        }
        return result;
    }

    private static Hex weightedPick(List<Hex> candidates, RandomSource random) {
        int total = 0;
        for (Hex hex : candidates) {
            total += Math.max(1, hex.weight());
        }
        int roll = random.nextInt(total);
        int cursor = 0;
        for (Hex hex : candidates) {
            cursor += Math.max(1, hex.weight());
            if (roll < cursor) {
                return hex;
            }
        }
        return candidates.get(candidates.size() - 1);
    }

    private HexRoller() {
    }
}
