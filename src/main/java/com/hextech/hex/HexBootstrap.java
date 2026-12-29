package com.hextech.hex;

import com.hextech.event.HexEvents;
import com.hextech.mob.MobHexDistributor;
import com.hextech.mob.MobScaling;
import com.hextech.condition.Condition;
import com.hextech.condition.ConditionType;
import com.hextech.core.Activation;
import com.hextech.core.HexCategory;
import com.hextech.core.HexRegistry;
import com.hextech.core.HexTier;
import com.hextech.hex.effect.AttributeHexEffect;
import com.hextech.hex.effect.DiamondBladeEffect;
import com.hextech.hex.effect.GlassCannonEffect;
import com.hextech.util.HexIds;
import com.google.gson.JsonObject;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * 内置海克斯的定义与属性效果。
 */
public final class HexBootstrap {

    public static void registerAll() {
        HexRegistry.clear();
        HexEffectRegistry.clear();

        // 效果
        HexEffectRegistry.register(HexIds.id("sharp"), new AttributeHexEffect(
                "sharp", Attributes.ATTACK_DAMAGE, 2.0, AttributeModifier.Operation.ADDITION));
        HexEffectRegistry.register(HexIds.id("swift"), new AttributeHexEffect(
                "swift", Attributes.MOVEMENT_SPEED, 0.08, AttributeModifier.Operation.MULTIPLY_TOTAL));
        HexEffectRegistry.register(HexIds.id("tough"), new AttributeHexEffect(
                "tough", Attributes.ARMOR, 2.0, AttributeModifier.Operation.ADDITION));
        HexEffectRegistry.register(HexIds.id("fast"), new AttributeHexEffect(
                "fast", Attributes.ATTACK_SPEED, 0.10, AttributeModifier.Operation.MULTIPLY_TOTAL));
        HexEffectRegistry.register(HexIds.id("glass_cannon"), new GlassCannonEffect());
        HexEffectRegistry.register(HexIds.id("vampire"), new AttributeHexEffect(
                "vampire", Attributes.MAX_HEALTH, 2.0, AttributeModifier.Operation.ADDITION));
        HexEffectRegistry.register(HexIds.id("diamond_blade"), new DiamondBladeEffect());
        HexEffectRegistry.register(HexIds.id("berserk"), new AttributeHexEffect(
                "berserk", Attributes.ATTACK_DAMAGE, 6.0, AttributeModifier.Operation.ADDITION));

        // 银
        register("sharp", HexTier.SILVER, HexCategory.STAT, 10, 5, 100,
                Activation.ALWAYS, null, "锋利",
                "攻击力 +2\n\n「铁匠说，钝剑不配叫剑。」");
        register("swift", HexTier.SILVER, HexCategory.STAT, 10, 3, 100,
                Activation.ALWAYS, null, "轻装",
                "移动速度 +8%\n\n「跑得快的人，才配看风景。」");
        register("tough", HexTier.SILVER, HexCategory.STAT, 10, 5, 100,
                Activation.ALWAYS, null, "坚韧",
                "护甲 +2\n\n「疼，说明还活着。」");
        register("fast", HexTier.SILVER, HexCategory.COMBAT, 10, 3, 100,
                Activation.ALWAYS, null, "快手",
                "攻击速度 +10%\n\n「天下武功，唯快不破。」");

        // 金
        register("diamond_blade", HexTier.GOLD, HexCategory.COMBAT, 20, 3, 100,
                Activation.CONDITIONAL, heldBlade(), "钻石剑！",
                "手持剑类时攻击力 +4（每层）\n\n「钻石不是最硬的，但一定是最贵的。」");
        register("glass_cannon", HexTier.GOLD, HexCategory.RULE, 20, 2, 80,
                Activation.ALWAYS, null, "玻璃大炮",
                "最大生命 -4，攻击力 +8\n\n「要么一击毙命，要么粉身碎骨。」");
        register("vampire", HexTier.GOLD, HexCategory.COMBAT, 20, 2, 80,
                Activation.ALWAYS, null, "吸血",
                "最大生命 +2，击杀敌对生物回复 " + HexEvents.KILL_HEAL + " 点生命（每层）\n\n「血液是最甜的酒。」");
        register("two_jump", HexTier.GOLD, HexCategory.SPECIAL, 20, 1, 60,
                Activation.ALWAYS, null, "弹跳",
                "跳跃高度提升\n\n「没人告诉你，空气也能踩。」");

        // 棱彩
        register("berserk", HexTier.PRISMA, HexCategory.COMBAT, 35, 2, 40,
                Activation.ALWAYS, null, "狂暴",
                "攻击力 +6\n\n「理智，是弱者的借口。」");
        register("greed", HexTier.PRISMA, HexCategory.RULE, 35, 1, 30,
                Activation.ALWAYS, null, "贪婪",
                "击杀敌对生物时，战利品翻倍，不含携带的装备\n\n「越多越好，永远不够。」");

        // 怪物池
        registerMonster("monster_wither_aura", HexTier.GOLD, 20, 100,
                "凋零光环", "攻击附带凋零Ⅰ，持续 " + MobHexDistributor.WITHER_SECONDS + " 秒\n\n「连呼吸都在腐烂。」");
        registerMonster("monster_armored", HexTier.SILVER, 10, 100,
                "硬化", "护甲 +" + MobScaling.ARMOR_BONUS + "\n\n「打不穿的，才叫墙。」");
    }

    private static Condition heldBlade() {
        JsonObject json = new JsonObject();
        json.addProperty("type", "item_held");
        json.addProperty("slot", "mainhand");
        json.addProperty("tag", "hextech:blade");
        return ConditionType.fromJson(json);
    }

    private static void register(String path, HexTier tier, HexCategory category, int cost,
                                 int maxStacks, int weight, Activation activation,
                                 Condition condition, String name, String desc) {
        ResourceLocation id = HexIds.id(path);
        HexRegistry.register(new Hex(
                id, tier, category, cost, maxStacks, weight, activation, condition,
                HexIds.id(path),
                Component.literal(name),
                Component.literal(desc),
                false
        ));
    }

    private static void registerMonster(String path, HexTier tier, int cost, int weight,
                                        String name, String desc) {
        ResourceLocation id = HexIds.id(path);
        HexRegistry.register(new Hex(
                id, tier, HexCategory.SPECIAL, cost, 1, weight, Activation.ALWAYS, null,
                HexIds.id(path),
                Component.literal(name),
                Component.literal(desc),
                true
        ));
    }

    private HexBootstrap() {
    }
}
