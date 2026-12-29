package com.hextech.hex.effect;

import com.hextech.mob.MobHexDistributor;
import com.hextech.player.HexSelectionManager;
import com.hextech.util.HexIds;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import org.jetbrains.annotations.NotNull;

/** 在战利品表生成时复制一份，避开玩家背包和生物捡起的装备。 */
public final class GreedLootModifier extends LootModifier {
    public static final Codec<GreedLootModifier> CODEC =
            RecordCodecBuilder.create(instance -> codecStart(instance).apply(instance, GreedLootModifier::new));

    private GreedLootModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        if (!(context.getParamOrNull(LootContextParams.THIS_ENTITY) instanceof Mob mob)
                || !MobHexDistributor.eligible(mob)
                || !(context.getParamOrNull(LootContextParams.KILLER_ENTITY) instanceof ServerPlayer player)
                || !HexSelectionManager.getData(player).has(HexIds.id("greed"))) return loot;
        ObjectArrayList<ItemStack> doubled = new ObjectArrayList<>();
        for (ItemStack item : loot) {
            if (item.isEmpty()) continue;
            int limit = Math.max(1, item.getMaxStackSize());
            for (int n = item.getCount(); n > 0; n -= limit) {
                var part = item.copyWithCount(Math.min(n, limit));
                doubled.add(part);
                doubled.add(part.copy());
            }
        }
        return doubled;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
