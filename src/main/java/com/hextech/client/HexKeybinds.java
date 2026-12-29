package com.hextech.client;

import com.hextech.HexTech;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

/**
 * H 打开选卡，J 切换左侧面板。两者均可在控制设置中改绑。
 */
@Mod.EventBusSubscriber(modid = HexTech.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class HexKeybinds {

    public static final KeyMapping OPEN = new KeyMapping(
            "key.hextech.open",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_H,
            "key.categories.hextech"
    );

    public static final KeyMapping TOGGLE_LEFT_HUD = new KeyMapping(
            "key.hextech.toggle_left_hud",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_J,
            "key.categories.hextech"
    );

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(OPEN);
        event.register(TOGGLE_LEFT_HUD);
    }

    private HexKeybinds() {
    }
}
