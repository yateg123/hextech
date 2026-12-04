package com.hextech.progress;

import com.hextech.config.HexConfig;
import com.hextech.core.HexRegistry;
import com.hextech.hex.Hex;
import com.hextech.mob.MobHexData;
import com.hextech.player.HexReminder;
import com.hextech.player.HexSelectionManager;
import com.hextech.player.PlayerHexData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/**
 * 精华进度与满进度奖励。
 */
public final class HexEssence {

    public static void onKill(ServerPlayer killer, MobHexData mobData) {
        PlayerHexData data = HexSelectionManager.getData(killer);

        int gain = 0;
        for (ResourceLocation id : mobData.hexes()) {
            Hex hex = HexRegistry.get(id).orElse(null);
            if (hex != null) {
                gain += hex.tier().essence();
            }
        }
        if (gain <= 0) {
            gain = 1;
        }

        data.addEssence(gain);

        int max = HexConfig.ESSENCE_MAX.get();
        while (data.essence() >= max) {
            data.setEssence(data.essence() - max);
            data.addPendingSelection();
            HexReminder.notifyAvailable(killer);
        }

        HexSelectionManager.sync(killer, data);
    }

    private HexEssence() {
    }
}
