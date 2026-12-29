package com.hextech.mob;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;

/**
 * 怪物数据的 Capability。
 */
public final class MobHexCapability {

    public static final Capability<MobHexData> MOB_HEX =
            CapabilityManager.get(new CapabilityToken<>() {
            });

    @SubscribeEvent
    public static void register(RegisterCapabilitiesEvent event) {
        event.register(MobHexData.class);
    }

    @SubscribeEvent
    public static void attach(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Mob) {
            var provider = new MobHexProvider();
            event.addCapability(MobHexProvider.ID, provider);
            event.addListener(provider::invalidate);
        }
    }

    private MobHexCapability() {
    }
}
