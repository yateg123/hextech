package com.hextech.player;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * 玩家数据的 Capability 注册与挂载。
 */
public final class HexCapability {

    public static final Capability<PlayerHexData> PLAYER_HEX =
            CapabilityManager.get(new CapabilityToken<>() {
            });

    @SubscribeEvent
    public static void register(RegisterCapabilitiesEvent event) {
        event.register(PlayerHexData.class);
    }

    @SubscribeEvent
    public static void attach(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            var provider = new HexProvider();
            event.addCapability(HexProvider.ID, provider);
            event.addListener(provider::invalidate);
        }
    }

    private HexCapability() {
    }
}
