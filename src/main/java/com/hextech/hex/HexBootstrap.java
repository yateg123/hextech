package com.hextech.hex;

import com.hextech.condition.Condition;
import com.hextech.condition.ConditionType;
import com.hextech.core.Activation;
import com.hextech.core.HexCategory;
import com.hextech.core.HexRegistry;
import com.hextech.core.HexTier;
import com.hextech.hex.effect.AttributeHexEffect;
import com.hextech.hex.effect.DiamondBladeEffect;
import com.hextech.util.HexIds;
import com.google.gson.JsonObject;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * Phase 1 内置海克斯。后续替换为 datapack 加载。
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
        HexEffectRegistry.register(HexIds.id("glass_cannon"), new AttributeHexEffect(
                "glass_cannon", Attributes.MAX_HEALTH, -4.0, AttributeModifier.Operation.ADDITION));
        HexEffectRegistry.register(HexIds.id("vampire"), new AttributeHexEffect(
                "vampire", Attributes.MAX_HEALTH, 2.0, AttributeModifier.Operation.ADDITION));
        HexEffectRegistry.register(HexIds.id("diamond_blade"), new DiamondBladeEffect());

        // 银
        register("sharp", HexTier.SILVER, HexCategory.STAT, 10, 5, 100,
                Activation.ALWAYS, null, "锋利", "攻击力 +2");
        register("swift", HexTier.SILVER, HexCategory.STAT, 10, 3, 100,
                Activation.ALWAYS, null, "轻装", "移动速度 +8%");
        register("tough", HexTier.SILVER, HexCategory.STAT, 10, 5, 100,
                Activation.ALWAYS, null, "坚韧", "护甲 +2");
        register("fast", HexTier.SILVER, HexCategory.COMBAT, 10, 3, 100,
                Activation.ALWAYS, null, "快手", "攻击速度 +10%");

        // 金
        register("diamond_blade", HexTier.GOLD, HexCategory.COMBAT, 20, 3, 100,
                Activation.CONDITIONAL, heldBlade(), "钻石剑！", "手持剑类时攻击力 +4（每层）");
        register("glass_cannon", HexTier.GOLD, HexCategory.RULE, 20, 2, 80,
                Activation.ALWAYS, null, "玻璃大炮", "最大生命 -4，攻击力 +8");
        register("vampire", HexTier.GOLD, HexCategory.COMBAT, 20, 2, 80,
                Activation.ALWAYS, null, "吸血", "最大生命 +2，击杀回复");
        register("two_jump", HexTier.GOLD, HexCategory.SPECIAL, 20, 1, 60,
                Activation.ALWAYS, null, "二段跳", "空中可再跳一次（Phase 2 实现）");

        // 棱彩
        register("berserk", HexTier.PRISMA, HexCategory.COMBAT, 35, 2, 40,
                Activation.ALWAYS, null, "狂暴", "攻击力 +6");
        register("greed", HexTier.PRISMA, HexCategory.RULE, 35, 1, 30,
                Activation.ALWAYS, null, "贪婪", "掉落翻倍（Phase 2 实现）");

        // 怪物池
        registerMonster("monster_wither_aura", HexTier.GOLD, 20, 100,
                "凋零光环", "攻击附带凋零");
        registerMonster("monster_armored", HexTier.SILVER, 10, 100,
                "硬化", "护甲提升");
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
