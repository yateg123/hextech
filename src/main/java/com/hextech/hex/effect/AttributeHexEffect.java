package com.hextech.hex.effect;

import com.hextech.hex.HexEffect;
import com.hextech.hex.HexInstance;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * 通用属性型效果：给玩家挂一个固定 UUID 的属性修改器。
 *
 * <p>onTick 会检查 modifier 是否还在，不在了就补上，防止同步/重载导致丢失。</p>
 */
public class AttributeHexEffect implements HexEffect {

    private final Attribute attribute;
    private final double amount;
    private final AttributeModifier.Operation operation;
    private final String id;

    public AttributeHexEffect(String id, Attribute attribute, double amount, AttributeModifier.Operation operation) {
        this.id = id;
        this.attribute = attribute;
        this.amount = amount;
        this.operation = operation;
    }

    @Override
    public void onApply(ServerPlayer player, HexInstance instance) {
        apply(player, instance);
    }

    @Override
    public void onTick(ServerPlayer player, HexInstance instance) {
        // 只修复丢失或层数变化的属性。
        apply(player, instance);
    }

    @Override
    public void onRemove(ServerPlayer player, HexInstance instance) {
        var attr = player.getAttribute(attribute);
        if (attr != null) {
            attr.removeModifier(uuid(player, instance));
        }
    }

    private void apply(ServerPlayer player, HexInstance instance) {
        var attr = player.getAttribute(attribute);
        if (attr == null) {
            return;
        }
        UUID uuid = uuid(player, instance);
        var current = attr.getModifier(uuid);
        if (current != null && current.getAmount() == amount * instance.stacks()
                && current.getOperation() == operation) return;
        if (current != null) attr.removeModifier(uuid);
        attr.addPermanentModifier(new AttributeModifier(
                uuid,
                "hextech:" + id,
                amount * instance.stacks(),
                operation
        ));

        if (attribute == Attributes.MAX_HEALTH) {
            player.setHealth(Math.min(player.getHealth(), player.getMaxHealth()));
        }
    }

    private UUID uuid(ServerPlayer player, HexInstance instance) {
        String key = player.getUUID() + ":" + instance.hexId() + ":" + id;
        return UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8));
    }
}
