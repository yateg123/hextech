package com.hextech.item;

import com.hextech.player.HexReminder;
import com.hextech.player.HexSelectionManager;
import com.hextech.player.PlayerHexData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 海克斯卷轴：右键获得一次三选一机会。
 */
public class HexScrollItem extends Item {

    public HexScrollItem() {
        super(new Item.Properties().stacksTo(16));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            PlayerHexData data = HexSelectionManager.getData(serverPlayer);
            data.addPendingSelection();
            HexReminder.notifyAvailable(serverPlayer);
            HexSelectionManager.sync(serverPlayer, data);

            if (!serverPlayer.isCreative()) {
                stack.shrink(1);
            }
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
