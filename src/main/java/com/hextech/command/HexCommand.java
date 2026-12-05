package com.hextech.command;

import com.hextech.core.HexRegistry;
import com.hextech.hex.HexEffectRegistry;
import com.hextech.player.HexSelectionManager;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * /hextech 命令。
 */
public final class HexCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("hextech")
                .then(Commands.literal("trigger").executes(HexCommand::trigger))
                .then(Commands.literal("open").executes(HexCommand::open))
                .then(Commands.literal("list").executes(HexCommand::list))
                .then(Commands.literal("reset").executes(HexCommand::reset))
                .then(Commands.literal("clear").executes(HexCommand::clear))
                .then(Commands.literal("debug").executes(HexCommand::debug)));
    }

    private static int trigger(CommandContext<CommandSourceStack> ctx) {
        ServerPlayer player = ctx.getSource().getPlayer();
        if (player == null) {
            return 0;
        }
        HexSelectionManager.tryTrigger(player);
        return 1;
    }

    private static int open(CommandContext<CommandSourceStack> ctx) {
        ServerPlayer player = ctx.getSource().getPlayer();
        if (player == null) {
            return 0;
        }
        HexSelectionManager.open(player);
        return 1;
    }

    private static int list(CommandContext<CommandSourceStack> ctx) {
        ServerPlayer player = ctx.getSource().getPlayer();
        if (player == null) {
            return 0;
        }
        var data = HexSelectionManager.getData(player);
        player.sendSystemMessage(Component.literal(
                "已选=" + data.hexes()
                        + " 精华=" + data.essence()
                        + " 待选=" + data.pendingSelections()
                        + " 选择中=" + data.inSelection()));
        return 1;
    }

    private static int reset(CommandContext<CommandSourceStack> ctx) {
        ServerPlayer player = ctx.getSource().getPlayer();
        if (player == null) {
            return 0;
        }
        HexSelectionManager.reset(player);
        player.sendSystemMessage(Component.literal("HexTech 状态已重置"));
        return 1;
    }

    private static int clear(CommandContext<CommandSourceStack> ctx) {
        ServerPlayer player = ctx.getSource().getPlayer();
        if (player == null) {
            return 0;
        }
        HexSelectionManager.clear(player);
        player.sendSystemMessage(Component.literal("已清空所有海克斯"));
        return 1;
    }

    private static int debug(CommandContext<CommandSourceStack> ctx) {
        ServerPlayer player = ctx.getSource().getPlayer();
        if (player == null) {
            return 0;
        }
        var data = HexSelectionManager.getData(player);
        player.sendSystemMessage(Component.literal("=== HexTech 调试 ==="));
        player.sendSystemMessage(Component.literal(
                "攻击=" + String.format("%.1f", player.getAttributeValue(Attributes.ATTACK_DAMAGE))
                        + " 生命=" + String.format("%.1f", player.getMaxHealth())
                        + " 护甲=" + String.format("%.1f", player.getAttributeValue(Attributes.ARMOR))
                        + " 移速=" + String.format("%.2f", player.getAttributeValue(Attributes.MOVEMENT_SPEED))));
        if (data.hexes().isEmpty()) {
            player.sendSystemMessage(Component.literal("（没有已选海克斯）"));
        }
        for (var entry : data.hexes().entrySet()) {
            var hex = HexRegistry.getPlayerHex(entry.getKey()).orElse(null);
            if (hex == null) {
                player.sendSystemMessage(Component.literal(entry.getKey() + " -> 未找到定义"));
                continue;
            }
            boolean hasEffect = HexEffectRegistry.get(hex.effectId()).isPresent();
            String status = hasEffect ? "已注册"
                    : (hex.id().getPath().equals("greed") ? "事件型" : "缺失!");
            player.sendSystemMessage(Component.literal(
                    hex.name().getString() + " x" + entry.getValue()
                            + " | effect=" + hex.effectId() + " | " + status));
        }
        return 1;
    }

    private HexCommand() {
    }
}
