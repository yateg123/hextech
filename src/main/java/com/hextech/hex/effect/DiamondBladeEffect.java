package com.hextech.hex.effect;

import com.hextech.hex.HexEffect;
import com.hextech.hex.HexInstance;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * “钻石剑！”：手持剑类时攻击力提升。
 *
 * <p>只有激活状态或层数改变时才修改属性。</p>
 */
public class DiamondBladeEffect implements HexEffect {

    @Override
    public void onConditionChanged(ServerPlayer player, HexInstance instance, boolean active) {
        var attr = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attr == null) {
            return;
        }
        UUID uuid = uuid(player, instance);
        var current = attr.getModifier(uuid);
        if (active && current != null && current.getAmount() == 4.0 * instance.stacks()
                && current.getOperation() == AttributeModifier.Operation.ADDITION) return;
        if (current != null) attr.removeModifier(uuid);
        if (active) {
            attr.addTransientModifier(new AttributeModifier(
                    uuid,
                    "hextech:diamond_blade",
                    4.0 * instance.stacks(),
                    AttributeModifier.Operation.ADDITION
            ));
        }
    }

    @Override
    public void onRemove(ServerPlayer player, HexInstance instance) {
        var attr = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attr != null) {
            attr.removeModifier(uuid(player, instance));
        }
    }

    private UUID uuid(ServerPlayer player, HexInstance instance) {
        String key = player.getUUID() + ":" + instance.hexId() + ":diamond_blade";
        return UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8));
    }
}
