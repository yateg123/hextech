package com.hextech.client;

import com.hextech.core.HexRegistry;
import com.hextech.event.HexEvents;
import com.hextech.hex.HexChoice;
import net.minecraft.network.chat.Component;

/** 卡面展示每次选择的效果。装备、药水和叠层后的实值由常驻面板显示。 */
public record CardText(Component first, Component second, String story, Component level) {
    private static final int GAIN = 0x86FF87;
    private static final int COST = 0xFF8280;
    private static final int NOTE = 0xD2CADA;

    public static CardText of(HexChoice choice, int stacks) {
        String[] parts = choice.description().getString().split("\\n\\s*\\n", 2);
        String story = parts.length == 2 ? parts[1].strip() : "";
        int limit = HexRegistry.getPlayerHex(choice.id()).map(hex -> hex.maxStacks()).orElse(0);
        var level = Component.literal("选后 " + (stacks + 1) + (limit > 0 ? " / " + limit : "") + " 层");
        Component first;
        Component second = Component.empty();
        switch (choice.id().getPath()) {
            case "glass_cannon" -> {
                first = effect("攻击", "+8");
                second = effect("最大生命", "-4");
            }
            case "diamond_blade" -> {
                first = effect("攻击", "+4");
                second = colored("仅主手持剑时生效", NOTE);
            }
            case "vampire" -> {
                first = effect("最大生命", "+2");
                second = effect("击杀敌对生物", "回血 " + HexEvents.KILL_HEAL + " 点");
            }
            case "greed" -> {
                first = effect("敌对生物战利品", "×2");
                second = colored("不含携带的装备", NOTE);
            }
            case "two_jump" -> {
                first = effect("跳跃高度", "提升");
                second = colored("正常起跳时生效", NOTE);
            }
            default -> {
                int plus = parts[0].lastIndexOf('+');
                first = plus > 0 ? effect(parts[0].substring(0, plus).strip().replace("攻击力", "攻击"),
                        parts[0].substring(plus)) : Component.literal(parts[0]);
            }
        }
        return new CardText(first, second, story, level);
    }

    private static Component effect(String label, String value) {
        return Component.literal(label + " ").append(colored(value, value.startsWith("-") ? COST : GAIN));
    }

    private static Component colored(String message, int color) {
        return Component.literal(message).withStyle(s -> s.withColor(color));
    }
}
