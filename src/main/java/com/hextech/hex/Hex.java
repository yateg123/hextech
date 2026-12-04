package com.hextech.hex;

import com.hextech.condition.Condition;
import com.hextech.core.Activation;
import com.hextech.core.HexCategory;
import com.hextech.core.HexTier;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * 一个海克斯的不可变定义。
 *
 * @param id          唯一标识
 * @param tier        品质
 * @param category    类别
 * @param powerCost   强度点数（用于预算）
 * @param maxStacks   最多可叠几层；0 表示无限
 * @param weight      抽取权重
 * @param activation  常驻 / 条件型
 * @param condition   条件（activation 为 ALWAYS 时为 null）
 * @param effectId    效果实现的注册 ID
 * @param name        显示名
 * @param description 描述
 * @param monsterOnly 是否只属于怪物池
 */
public record Hex(
        ResourceLocation id,
        HexTier tier,
        HexCategory category,
        int powerCost,
        int maxStacks,
        int weight,
        Activation activation,
        Condition condition,
        ResourceLocation effectId,
        Component name,
        Component description,
        boolean monsterOnly
) {

    public boolean isConditional() {
        return activation == Activation.CONDITIONAL && condition != null;
    }

    public boolean infiniteStacks() {
        return maxStacks == 0;
    }
}
