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
 * 玻璃大炮：最大生命 -4，攻击力 +8（每层）。
 */
public class GlassCannonEffect implements HexEffect {

    @Override
    public void onApply(ServerPlayer player, HexInstance instance) {
        apply(player, instance, Attributes.MAX_HEALTH, -4.0, "health");
        apply(player, instance, Attributes.ATTACK_DAMAGE, 8.0, "damage");
        player.setHealth(Math.min(player.getHealth(), player.getMaxHealth()));
    }

    @Override
    public void onRemove(ServerPlayer player, HexInstance instance) {
        remove(player, instance, Attributes.MAX_HEALTH, "health");
        remove(player, instance, Attributes.ATTACK_DAMAGE, "damage");
    }

    @Override
    public void onTick(ServerPlayer player, HexInstance instance) {
        ensure(player, instance, Attributes.MAX_HEALTH, -4.0, "health");
        ensure(player, instance, Attributes.ATTACK_DAMAGE, 8.0, "damage");
    }

    private void ensure(ServerPlayer player, HexInstance instance, Attribute attribute, double amount, String suffix) {
        var attr = player.getAttribute(attribute);
        if (attr == null) {
            return;
        }
        if (attr.getModifier(uuid(player, instance, suffix)) == null) {
            apply(player, instance, attribute, amount, suffix);
        }
    }

    private void apply(ServerPlayer player, HexInstance instance, Attribute attribute, double amount, String suffix) {
        var attr = player.getAttribute(attribute);
        if (attr == null) {
            return;
        }
        UUID uuid = uuid(player, instance, suffix);
        attr.removeModifier(uuid);
        attr.addPermanentModifier(new AttributeModifier(
                uuid,
                "hextech:glass_cannon_" + suffix,
                amount * instance.stacks(),
                AttributeModifier.Operation.ADDITION
        ));
    }

    private void remove(ServerPlayer player, HexInstance instance, Attribute attribute, String suffix) {
        var attr = player.getAttribute(attribute);
        if (attr != null) {
            attr.removeModifier(uuid(player, instance, suffix));
        }
    }

    private UUID uuid(ServerPlayer player, HexInstance instance, String suffix) {
        String key = player.getUUID() + ":" + instance.hexId() + ":" + suffix;
        return UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8));
    }
}
