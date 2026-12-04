package com.hextech;

import com.hextech.config.HexConfig;
import com.hextech.event.HexEvents;
import com.hextech.mob.MobHexCapability;
import com.hextech.network.HexNetwork;
import com.hextech.player.HexCapability;
import com.hextech.registry.ModItems;
import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(HexTech.MODID)
public class HexTech {

    public static final String MODID = "hextech";
    public static final Logger LOGGER = LogUtils.getLogger();

    public HexTech() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, HexConfig.SPEC);

        ModItems.register(modBus);
        HexNetwork.register();

        modBus.addListener(this::commonSetup);
        modBus.addListener(HexCapability::register);
        modBus.addListener(MobHexCapability::register);

        MinecraftForge.EVENT_BUS.register(HexEvents.class);
        MinecraftForge.EVENT_BUS.register(HexCapability.class);
        MinecraftForge.EVENT_BUS.register(MobHexCapability.class);

        LOGGER.info("[HexTech] mod constructed");
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        com.hextech.hex.HexBootstrap.registerAll();
        LOGGER.info("[HexTech] common setup complete, hexes={}", com.hextech.core.HexRegistry.size());
    }
}
