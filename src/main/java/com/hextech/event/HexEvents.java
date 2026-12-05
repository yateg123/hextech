package com.hextech.event;

import com.hextech.command.HexCommand;
import com.hextech.config.HexConfig;
import com.hextech.mob.MobHexCapability;
import com.hextech.mob.MobHexData;
import com.hextech.mob.MobHexDistributor;
import com.hextech.player.HexCapability;
import com.hextech.player.HexSelectionManager;
import com.hextech.player.PlayerHexData;
import com.hextech.player.ReviveManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * 全局事件入口。
 */
public final class HexEvents {

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        HexCommand.register(event.getDispatcher());
    }

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        MobHexDistributor.onJoin(event);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        if (player.tickCount % 10 != 0) {
            return;
        }

        PlayerHexData data = HexSelectionManager.getData(player);
        long now = player.level().getGameTime();

        // 关闭后的短无敌到期处理
        if (player.isInvulnerable() && !data.inSelection()
                && data.invulnerableUntil() > 0 && now >= data.invulnerableUntil()) {
            player.setInvulnerable(false);
            data.setInvulnerableUntil(0);
        }

        long next = data.lastTriggerTick() == 0
                ? HexConfig.FIRST_TRIGGER_TICKS.get()
                : data.lastTriggerTick() + HexConfig.INTERVAL_TICKS.get();

        if (now >= next) {
            data.setLastTriggerTick(now);
            HexSelectionManager.tryTrigger(player);
        }

        // 维护所有已选海克斯的效果
        for (var entry : data.hexes().entrySet()) {
            var hexOpt = com.hextech.core.HexRegistry.getPlayerHex(entry.getKey());
            if (hexOpt.isEmpty()) {
                continue;
            }
            var hex = hexOpt.get();
            var instance = new com.hextech.hex.HexInstance(hex.id(), entry.getValue());
            com.hextech.hex.HexEffectRegistry.get(hex.effectId()).ifPresent(effect -> {
                if (hex.isConditional()) {
                    effect.onConditionChanged(player, instance, hex.condition().test(player));
                }
                effect.onTick(player, instance);
            });
        }
    }

    @SubscribeEvent
    public static void onDrops(LivingDropsEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!HexSelectionManager.getData(player).has(com.hextech.util.HexIds.id("greed"))) {
            return;
        }
        for (var drop : event.getDrops()) {
            drop.getItem().setCount(drop.getItem().getCount() * 2);
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        event.getOriginal().reviveCaps();
        event.getOriginal().getCapability(HexCapability.PLAYER_HEX).ifPresent(old ->
                event.getEntity().getCapability(HexCapability.PLAYER_HEX).ifPresent(newData ->
                        newData.copyFrom(old)));
        event.getOriginal().invalidateCaps();
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ReviveManager.recordDeath(player);
            return;
        }
        if (!(event.getEntity() instanceof net.minecraft.world.entity.Mob mob)) {
            return;
        }
        MobHexData data = mob.getCapability(MobHexCapability.MOB_HEX).orElse(null);
        if (data == null || !data.isHexed()) {
            return;
        }
        if (event.getSource().getEntity() instanceof ServerPlayer killer) {
            com.hextech.progress.HexEssence.onKill(killer, data);
        }
    }
}
