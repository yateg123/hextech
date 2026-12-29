package com.hextech.config;

import net.minecraftforge.common.ForgeConfigSpec;

/** 客户端本地偏好，切换不需要服务器发包。 */
public final class HexClientConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue SHOW_LEFT_HUD;

    static {
        var builder = new ForgeConfigSpec.Builder();
        SHOW_LEFT_HUD = builder.comment("同时显示左侧属性与已选海克斯，可在游戏中按键切换")
                .define("showLeftHud", true);
        SPEC = builder.build();
    }

    private HexClientConfig() {}
}
