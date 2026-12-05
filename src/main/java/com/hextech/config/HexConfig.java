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
    public static final ForgeConfigSpec.IntValue SELECTION_TIMEOUT_SECONDS;
    public static final ForgeConfigSpec.IntValue CANCEL_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.IntValue INVULNERABLE_SECONDS;

    // ---- progress ----
    public static final ForgeConfigSpec.IntValue ESSENCE_MAX;
    public static final ForgeConfigSpec.IntValue POWER_BUDGET_MAX;

    // ---- balance ----
    public static final ForgeConfigSpec.DoubleValue ALPHA;
    public static final ForgeConfigSpec.DoubleValue BETA;
    public static final ForgeConfigSpec.DoubleValue G;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();

        b.comment("海克斯选择相关").push("selection");
        PENDING_LIMIT = b.comment("最多可累积的待选次数")
                .defineInRange("pendingLimit", 3, 1, 10);
        FIRST_TRIGGER_TICKS = b.comment("首次触发所需 tick 数（12000 = 10 分钟）")
                .defineInRange("firstTriggerTicks", 12000, 200, 200000);
        INTERVAL_TICKS = b.comment("之后每次触发的间隔 tick 数（18000 = 15 分钟）")
                .defineInRange("intervalTicks", 18000, 200, 200000);
        SELECTION_TIMEOUT_SECONDS = b.comment("单轮三选一的超时秒数，超时自动选第一个")
                .defineInRange("selectionTimeoutSeconds", 60, 5, 600);
        CANCEL_COOLDOWN_SECONDS = b.comment("一个都没选就取消后，多少秒内不能再次打开")
                .defineInRange("cancelCooldownSeconds", 1, 0, 60);
        INVULNERABLE_SECONDS = b.comment("会话中至少选了 1 个后，关闭时获得的无敌秒数（只给一次）")
                .defineInRange("invulnerableSeconds", 2, 0, 10);
        b.pop();

        b.comment("进度相关").push("progress");
        ESSENCE_MAX = b.comment("触发额外三选一所需的精华")
                .defineInRange("essenceMax", 100, 10, 10000);
        POWER_BUDGET_MAX = b.comment("玩家已选海克斯的总强度点数上限")
                .defineInRange("powerBudgetMax", 200, 10, 1000);
        b.pop();

        b.comment("平衡相关").push("balance");
        ALPHA = b.comment("普通怪物战力相对玩家的上限比例")
                .defineInRange("alpha", 0.85, 0.1, 2.0);
        BETA = b.comment("精英怪物战力相对玩家的上限比例")
                .defineInRange("beta", 1.15, 0.1, 3.0);
        G = b.comment("怪物随进度成长的系数，必须小于玩家成长指数")
                .defineInRange("g", 0.6, 0.0, 2.0);
        b.pop();

        SPEC = b.build();
    }

    private HexConfig() {
    }
}
