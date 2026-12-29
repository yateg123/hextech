package com.hextech.event;

import com.hextech.command.HexCommand;
import com.hextech.config.HexConfig;
import com.hextech.mob.MobHexCapability;
import com.hextech.mob.MobHexDistributor;
import com.hextech.player.*;
import com.hextech.progress.HexEssence;
import com.hextech.util.HexIds;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class HexEvents {
    public static final int KILL_HEAL = 2;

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
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)
                || !player.isAlive()) return;
        PlayerHexData data = HexSelectionManager.getData(player);
        boolean due = data.advanceTimer(player.level().getGameTime(),
                HexConfig.FIRST_TRIGGER_TICKS.get(), HexConfig.INTERVAL_TICKS.get());
        if (player.tickCount % 10 == 0) {
            HexSelectionManager.refreshEffects(player, data);
            if (due && data.canGrant(HexConfig.PENDING_LIMIT.get()) && HexSelectionManager.tryTrigger(player)) {
                data.timerGranted();
            }
            HexSelectionManager.syncIfChanged(player, data);
        }
    }

    @SubscribeEvent
    public static void onEquipmentChange(LivingEquipmentChangeEvent event) {
        if (event.getSlot() == EquipmentSlot.MAINHAND && event.getEntity() instanceof ServerPlayer player) {
            // Forge 在原版替换武器属性之前通知，面板由本次更新之后的快照同步。
            PlayerHexData data = HexSelectionManager.getData(player);
            if (data.has(HexIds.id("diamond_blade"))) HexSelectionManager.refreshEffects(player, data);
        }
    }

    @SubscribeEvent
    public static void onJump(LivingEvent.LivingJumpEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        // 本地预测和服务端使用各自的能力数据，不引用客户端类。
        player.getCapability(HexCapability.PLAYER_HEX).ifPresent(data -> {
            if (data.has(HexIds.id("two_jump"))) {
                player.setDeltaMovement(player.getDeltaMovement().add(0, 0.2, 0));
            }
        });
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDamage(LivingDamageEvent event) {
        if (event.getAmount() <= 0 || event.getEntity().level().isClientSide()
                || !(event.getSource().getEntity() instanceof Mob mob) || !MobHexDistributor.eligible(mob)) return;
        mob.getCapability(MobHexCapability.MOB_HEX).ifPresent(data -> {
            if (data.hexes().contains(MobHexDistributor.WITHER)) {
                event.getEntity().addEffect(new MobEffectInstance(MobEffects.WITHER,
                        20 * MobHexDistributor.WITHER_SECONDS, 0), mob);
            }
        });
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) HexSelectionManager.restore(player);
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) HexSelectionManager.restore(player);
    }

    @SubscribeEvent
    public static void onChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) HexSelectionManager.restore(player);
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        event.getOriginal().reviveCaps();
        try {
            event.getOriginal().getCapability(HexCapability.PLAYER_HEX).ifPresent(old ->
                    event.getEntity().getCapability(HexCapability.PLAYER_HEX).ifPresent(data -> data.copyFrom(old)));
        } finally {
            event.getOriginal().invalidateCaps();
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            HexSelectionManager.getData(player).closeRound();
            ReviveManager.recordDeath(player);
            return;
        }
        if (!(event.getEntity() instanceof Mob mob) || !MobHexDistributor.eligible(mob)
                || !(event.getSource().getEntity() instanceof ServerPlayer killer)) return;
        int layers = HexSelectionManager.getData(killer).stacksOf(HexIds.id("vampire"));
        if (layers > 0 && killer.isAlive()) killer.heal(KILL_HEAL * layers);
        mob.getCapability(MobHexCapability.MOB_HEX).ifPresent(data -> {
            if (data.isHexed()) HexEssence.onKill(killer, data);
        });
    }
}
