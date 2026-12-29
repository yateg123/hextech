package com.hextech.config;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * 全局配置。所有可调数值集中在这里，方便整合包调参。
 */
public final class HexConfig {

    public static final ForgeConfigSpec SPEC;

    // ---- selection ----
    public static final ForgeConfigSpec.IntValue PENDING_LIMIT;
    public static final ForgeConfigSpec.IntValue FIRST_TRIGGER_TICKS;
    public static final ForgeConfigSpec.IntValue INTERVAL_TICKS;

    // ---- progress ----
    public static final ForgeConfigSpec.IntValue ESSENCE_MAX;

    // ---- balance ----
    public static final ForgeConfigSpec.DoubleValue G;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();

        b.comment("海克斯选择相关").push("selection");
        PENDING_LIMIT = b.comment("最多可累积的待选次数")
                .defineInRange("pendingLimit", 3, 1, 10);
        FIRST_TRIGGER_TICKS = b.comment("首次触发所需个人在线 tick 数（12000 = 10 分钟）")
                .defineInRange("firstTriggerTicks", 12000, 200, 200000);
        INTERVAL_TICKS = b.comment("之后每次触发的在线间隔 tick 数（18000 = 15 分钟）")
                .defineInRange("intervalTicks", 18000, 200, 200000);
        b.pop();

        b.comment("进度相关").push("progress");
        ESSENCE_MAX = b.comment("触发额外三选一所需的精华")
                .defineInRange("essenceMax", 100, 10, 10000);
        b.pop();

        b.comment("平衡相关").push("balance");
        G = b.comment("怪物海克斯分配预算随进度增长的系数")
                .defineInRange("g", 0.6, 0.0, 2.0);
        b.pop();

        SPEC = b.build();
    }

    private HexConfig() {
    }
}
