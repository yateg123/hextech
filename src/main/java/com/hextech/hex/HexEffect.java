package com.hextech.hex;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/**
 * 海克斯效果。所有具体效果实现这个接口，并按 ID 注册。
 *
 * <p>注意：所有回调都发生在服务端。</p>
 */
public interface HexEffect {

    /** 海克斯被添加时调用一次。 */
    default void onApply(ServerPlayer player, HexInstance instance) {
    }

    /** 海克斯被移除时调用一次，必须清理自己加过的所有修改器。 */
    default void onRemove(ServerPlayer player, HexInstance instance) {
    }

    /** 条件状态变化时调用（true = 激活，false = 失效）。 */
    default void onConditionChanged(ServerPlayer player, HexInstance instance, boolean active) {
    }

    /** 每 10 tick 的维护回调（可选）。 */
    default void onTick(ServerPlayer player, HexInstance instance) {
    }

    /** 玩家造成伤害时调用，可返回修正后的伤害。 */
    default float onHurt(ServerPlayer player, LivingEntity target, float amount) {
        return amount;
    }
}
