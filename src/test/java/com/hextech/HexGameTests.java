package com.hextech;

import com.hextech.compat.HexTags;
import com.hextech.client.CardText;
import com.hextech.client.StatPulse;
import com.hextech.hex.HexChoice;
import com.hextech.network.packet.*;
import com.hextech.core.HexRegistry;
import com.hextech.hex.HexRoller;
import com.hextech.mob.*;
import com.hextech.player.*;
import com.hextech.progress.HexEssence;
import com.hextech.registry.ModItems;
import com.mojang.authlib.GameProfile;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.HashSet;
import java.util.List;
import java.util.UUID;

import static com.hextech.player.HexSelectionManager.*;
import static com.hextech.util.HexIds.id;
import static net.minecraft.world.level.storage.loot.parameters.LootContextParams.*;

@GameTestHolder("hextech")
@PrefixGameTestTemplate(false)
public final class HexGameTests {
    private static ServerPlayer player(GameTestHelper t) {
        return new FakePlayer(t.getLevel(), new GameProfile(UUID.randomUUID(), "HexTester"));
    }

    private static UUID token(PlayerHexData data) {
        try {
            var field = PlayerHexData.class.getDeclaredField("round");
            field.setAccessible(true);
            return (UUID) field.get(data);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    @GameTest(template = "check")
    public static void selection(GameTestHelper t) {
        var p = player(t);
        var d = getData(p);
        t.assertTrue(tryTrigger(p) && tryTrigger(p), "grants");
        open(p);
        var ids = d.candidates();
        var first = token(d);
        t.assertTrue(first != null && ids.size() == 3, "opening");
        cancel(p, first);
        open(p);
        t.assertTrue(ids.equals(d.candidates()) && d.pendingSelections() == 2, "cancel must retain choices");
        var old = d.save();
        old.putBoolean("inSelection", true);
        d.load(old);
        restore(p);
        t.assertTrue(!d.inSelection() && ids.equals(d.candidates()), "reconnect must restore only candidates");
        open(p);
        select(p, first, ids.get(0));
        t.assertTrue(d.pendingSelections() == 2, "ignore stale round");
        var second = token(d);
        select(p, second, ids.get(0));
        cancel(p, second);
        t.assertTrue(d.pendingSelections() == 1 && d.inSelection() && d.has(ids.get(0)), "next round");
        clear(p);
        t.assertTrue(d.candidates().isEmpty() && !d.inSelection() && d.hexes().isEmpty(), "clear");
        t.succeed();
    }

    @GameTest(template = "check")
    public static void capacity(GameTestHelper t) {
        var p = player(t);
        var d = getData(p);
        for (var h : HexRegistry.playerHexes()) d.put(h.id(), h.maxStacks());
        d.put(id("sharp"), 4);
        d.setPendingSelections(2);
        open(p);
        t.assertTrue(d.candidates().equals(List.of(id("sharp"))) && d.pendingSelections() == 1, "last layer");
        select(p, token(d), id("sharp"));
        t.assertTrue(d.remainingLevels() == 0 && !d.inSelection() && d.pendingSelections() == 0
                && d.candidates().isEmpty() && !tryTrigger(p), "exhausted pool");
        ItemStack scroll = new ItemStack(ModItems.HEX_SCROLL.get());
        p.setItemInHand(InteractionHand.MAIN_HAND, scroll);
        scroll.use(t.getLevel(), p, InteractionHand.MAIN_HAND);
        t.assertTrue(scroll.getCount() == 1, "full pool consumed scroll");
        clear(p);
        d.setPendingSelections(3);
        d.setEssence(99);
        var mob = new MobHexData();
        mob.hexes().add(MobHexDistributor.ARMORED);
        HexEssence.onKill(p, mob);
        t.assertTrue(d.essence() == 100 && d.pendingSelections() == 3, "bank essence");
        open(p);
        select(p, token(d), d.candidates().get(0));
        t.assertTrue(d.essence() == 0 && d.pendingSelections() == 3, "redeem once");
        t.succeed();
    }

    @GameTest(template = "check")
    public static void rolls(GameTestHelper t) {
        var p = player(t);
        for (int seed = 0; seed < 100; seed++) {
            var d = new PlayerHexData();
            var random = RandomSource.create(seed);
            for (int i = 0; i < 27; i++) {
                var options = HexRoller.roll(p, d, 3, random);
                t.assertTrue(!options.isEmpty() && new HashSet<>(options).size() == options.size(), "duplicates");
                for (var choice : options) t.assertTrue(!choice.monsterOnly() && d.canChoose(choice), "illegal roll");
                var card = options.get(random.nextInt(options.size()));
                d.put(card.id(), d.stacksOf(card.id()) + 1);
            }
            t.assertTrue(d.remainingLevels() == 0 && d.totalPowerCost() == 425
                    && HexRoller.roll(p, d, 3, random).isEmpty(), "full pool");
        }
        t.succeed();
    }

    @GameTest(template = "check")
    public static void mobEffects(GameTestHelper t) {
        var cow = t.spawn(EntityType.COW, 1, 2, 1);
        var villager = t.spawn(EntityType.VILLAGER, 2, 2, 1);
        t.assertTrue(!MobHexDistributor.eligible(cow) && !MobHexDistributor.eligible(villager)
                && !cow.getCapability(MobHexCapability.MOB_HEX).orElseThrow(IllegalStateException::new).allocated(), "friendly mob");
        var z = EntityType.ZOMBIE.create(t.getLevel());
        z.setHealth(6);
        z.setCustomName(Component.literal("Keep"));
        z.setPos(cow.position());
        t.getLevel().addFreshEntity(z);
        var md = z.getCapability(MobHexCapability.MOB_HEX).orElseThrow(IllegalStateException::new);
        t.assertTrue(md.allocated() && z.getHealth() == 6 && z.getName().getString().equals("Keep"), "spawn");
        double armor = z.getAttributeValue(Attributes.ARMOR);
        MobScaling.apply(z, 1);
        MobScaling.apply(z, 1);
        t.assertTrue(z.getHealth() == 24 && z.getMaxHealth() == 80, "wound ratio or double scaling");
        if (!md.hexes().contains(MobHexDistributor.ARMORED)) {
            MobScaling.harden(z);
            armor += 4;
        }
        MobScaling.harden(z);
        t.assertTrue(z.getAttributeValue(Attributes.ARMOR) == armor, "stacked armor");
        md.hexes().add(MobHexDistributor.WITHER);
        cow.hurt(z.damageSources().mobAttack(z), 1);
        var effect = cow.getEffect(MobEffects.WITHER);
        t.assertTrue(effect != null && effect.getDuration() == 60 && effect.getAmplifier() == 0, "wither");
        t.succeed();
    }

    @GameTest(template = "check")
    public static void playerEffects(GameTestHelper t) {
        var p = player(t);
        var d = getData(p);
        p.jumpFromGround();
        double base = p.getDeltaMovement().y;
        d.put(id("two_jump"), 1);
        p.jumpFromGround();
        t.assertTrue(Math.abs(p.getDeltaMovement().y - base - .2) < .00001, "jump velocity");
        d.put(id("vampire"), 2);
        d.put(id("glass_cannon"), 2);
        d.put(id("swift"), 3);
        refreshEffects(p, d);
        refreshEffects(p, d);
        t.assertTrue(p.getMaxHealth() == 16 && p.getAttributeValue(Attributes.ATTACK_DAMAGE) == 17, "attributes");
        t.assertTrue(Math.abs(p.getAttributeValue(Attributes.MOVEMENT_SPEED) - .124) < .00001, "speed");
        p.setHealth(4);
        var z = t.spawn(EntityType.ZOMBIE, 1, 2, 1);
        z.hurt(p.damageSources().playerAttack(p), 100);
        t.assertTrue(p.getHealth() == 8, "vampire");
        clear(p);
        t.assertTrue(p.getMaxHealth() == 20 && p.getAttributeValue(Attributes.ATTACK_DAMAGE) == 1, "remove");
        ItemStack sword = new ItemStack(Items.IRON_SWORD);
        t.assertTrue(sword.is(HexTags.BLADE), "sword tag failed to load");
        p.setItemInHand(InteractionHand.MAIN_HAND, sword);
        d.setCandidates(List.of(id("diamond_blade")));
        d.setPendingSelections(1);
        open(p);
        select(p, token(d), id("diamond_blade"));
        t.assertTrue(p.getAttributeValue(Attributes.ATTACK_DAMAGE) == 5, "conditional at selection");
        p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        refreshEffects(p, d);
        t.assertTrue(p.getAttributeValue(Attributes.ATTACK_DAMAGE) == 1, "conditional disable");
        t.succeed();
    }

    private static List<ItemStack> loot(ServerPlayer player, Entity target) {
        var level = player.serverLevel();
        var table = level.getServer().getLootData().getLootTable(new ResourceLocation("hextech", "check"));
        var params = new LootParams.Builder(level).withParameter(THIS_ENTITY, target)
                .withParameter(ORIGIN, target.position()).withParameter(KILLER_ENTITY, player)
                .withParameter(DAMAGE_SOURCE, player.damageSources().playerAttack(player))
                .create(LootContextParamSets.ENTITY);
        return table.getRandomItems(params);
    }

    @GameTest(template = "check")
    public static void greed(GameTestHelper t) {
        var p = player(t);
        var zombie = t.spawn(EntityType.ZOMBIE, 1, 2, 1);
        t.assertTrue(loot(p, zombie).size() == 3, "baseline loot");
        getData(p).put(id("greed"), 1);
        var drops = loot(p, zombie);
        t.assertTrue(drops.size() == 6 && drops.stream().mapToInt(ItemStack::getCount).sum() == 162
                && drops.stream().allMatch(s -> s.getCount() <= s.getMaxStackSize()), "loot multiplier");
        t.assertTrue(loot(p, player(t)).size() == 3 && loot(p, t.spawn(EntityType.COW, 2, 2, 1)).size() == 3,
                "no player or animal multiplier");
        t.succeed();
    }

    @GameTest(template = "check")
    public static void saveAndClock(GameTestHelper t) {
        var d = new PlayerHexData();
        t.assertTrue(!d.advanceTimer(90000, 3, 4), "late join is not immediate");
        t.assertTrue(!d.advanceTimer(90001, 3, 4) && d.advanceTimer(90002, 3, 4), "first timer");
        d.timerGranted();
        d.advanceTimer(90003, 3, 4);
        var loaded = new PlayerHexData();
        loaded.load(d.save());
        t.assertTrue(!loaded.advanceTimer(900000, 3, 4) && !loaded.advanceTimer(900001, 3, 4)
                && loaded.advanceTimer(900002, 3, 4), "offline time cannot earn rewards");
        var old = new net.minecraft.nbt.CompoundTag();
        old.putLong("lastTriggerTick", 500);
        old.putBoolean("inSelection", true);
        old.putInt("pendingSelections", 2);
        old.putInt("essence", 30);
        var provider = new HexProvider();
        var early = provider.getCapability(HexCapability.PLAYER_HEX, null).orElseThrow(IllegalStateException::new);
        provider.deserializeNBT(old);
        t.assertTrue(early.essence() == 30 && !early.inSelection() && early.pendingSelections() == 2,
                "old save must be visible even after early access");
        t.assertTrue(!early.advanceTimer(502, 3, 4) && early.advanceTimer(503, 3, 4), "migrate timer");
        var mp = new MobHexProvider();
        var cached = mp.getCapability(MobHexCapability.MOB_HEX, null).orElseThrow(IllegalStateException::new);
        old.putBoolean("allocated", true);
        mp.deserializeNBT(old);
        t.assertTrue(cached.allocated(), "mob data not updated");
        t.succeed();
    }

    @GameTest(template = "check")
    public static void respawn(GameTestHelper t) {
        var old = player(t);
        var next = player(t);
        var before = getData(old);
        before.put(id("sharp"), 2);
        before.setEssence(89);
        tryTrigger(old);
        open(old);
        old.invalidateCaps();
        com.hextech.event.HexEvents.onClone(new net.minecraftforge.event.entity.player.PlayerEvent.Clone(next, old, true));
        restore(next);
        var after = getData(next);
        t.assertTrue(after.essence() == 89 && after.pendingSelections() == 1 && !after.inSelection()
                && after.candidates().equals(before.candidates()) && after.stacksOf(id("sharp")) == 2,
                "death copy");
        var attack = next.getAttribute(Attributes.ATTACK_DAMAGE);
        var modifier = attack.getModifiers().stream()
                .filter(m -> "hextech:sharp".equals(m.getName())).findFirst().orElseThrow();
        refreshEffects(next, after);
        t.assertTrue(attack.getModifier(modifier.getId()) == modifier, "stable modifier was recreated");
        attack.removeModifier(modifier.getId());
        refreshEffects(next, after);
        t.assertTrue(attack.getValue() == 5, "missing modifier not restored");
        next.setInvulnerable(true);
        open(next);
        cancel(next, token(after));
        reset(next);
        clear(next);
        t.assertTrue(next.isInvulnerable(), "unrelated entity flag was cleared");
        t.succeed();
    }

    @GameTest(template = "check")
    public static void permissions(GameTestHelper t) {
        var p = player(t);
        var basic = p.createCommandSourceStack().withPermission(0);
        var op = p.createCommandSourceStack().withPermission(2);
        var root = t.getLevel().getServer().getCommands().getDispatcher().getRoot().getChild("hextech");
        for (var restricted : List.of("trigger", "clear", "debug")) {
            t.assertTrue(!root.getChild(restricted).canUse(basic) && root.getChild(restricted).canUse(op),
                    "test permission " + restricted);
        }
        for (var allowed : List.of("open", "list", "reset")) {
            t.assertTrue(root.getChild(allowed).canUse(basic), "player command " + allowed);
        }
        t.succeed();
    }

    @GameTest(template = "check")
    public static void protocol(GameTestHelper t) {
        var token = UUID.randomUUID();
        var hex = HexRegistry.getPlayerHex(id("swift")).orElseThrow();
        var card = new com.hextech.hex.HexChoice(hex.id(), hex.name(), hex.description(), hex.tier());
        var buf = new net.minecraft.network.FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
        try {
            OpenSelectionPacket.encode(new OpenSelectionPacket(token, List.of(card)), buf);
            var open = OpenSelectionPacket.decode(buf);
            t.assertTrue(open.round().equals(token) && open.choices().get(0).id().equals(hex.id()), "open packet");
            var pick = new SelectHexPacket(token, hex.id());
            SelectHexPacket.encode(pick, buf);
            t.assertTrue(SelectHexPacket.decode(buf).equals(pick), "selection packet");
            var cancel = new CancelSelectionPacket(token);
            CancelSelectionPacket.encode(cancel, buf);
            t.assertTrue(CancelSelectionPacket.decode(buf).equals(cancel) && !buf.isReadable(), "cancel packet");
        } finally {
            buf.release();
        }
        t.succeed();
    }

    @GameTest(template = "check")
    public static void layout(GameTestHelper t) {
        var standard = com.hextech.client.CardLayout.fit(427, 240, 3);
        t.assertTrue(standard.x(0) == 8 && standard.x(1) == 147 && standard.x(2) == 286
                && standard.top() == 38 && standard.height() == 170 && standard.width() == 133, "Original slots");
        for (int n = 1; n <= 3; n++) {
            for (int[] size : new int[][]{{320,240},{360,240},{391,240},{392,240},{427,240},{451,240},
                    {452,240},{640,360},{960,540},{1280,720},{1920,1080},{3440,1440},{480,854}}) {
                int w = size[0], h = size[1];
                var layout = com.hextech.client.CardLayout.fit(w, h, n);
                t.assertTrue(layout.left() >= 2 && layout.x(n-1) + layout.width() + 2 <= w, "horizontal bounds");
                t.assertTrue(layout.top() >= 34 && layout.top() + layout.height() + 2 <= h, "vertical bounds");
                t.assertTrue(Math.abs(layout.left() + layout.x(n-1) + layout.width() - w) <= 1, "center");
                int cy = layout.top() + layout.height()/2;
                for (int i = 0; i < n; i++) {
                    int x = layout.x(i);
                    t.assertTrue(layout.indexAt(x + layout.width()/2, cy) == i, "hit target");
                    t.assertTrue(layout.indexAt(x + layout.width(), cy) == -1, "gap must not select");
                }
            }
        }
        t.succeed();
    }

    @GameTest(template = "check")
    public static void cardBonuses(GameTestHelper t) {
        for (var h : HexRegistry.playerHexes()) {
            var choice = new HexChoice(h.id(), h.name(), h.description(), h.tier());
            CardText first = CardText.of(choice, 0);
            String a = first.first().getString(), b = first.second().getString();
            t.assertTrue(!a.isBlank() && !first.story().isBlank() && !(a + b).contains("→"), "card text " + h.id());
            for (int n = 0; n < h.maxStacks(); n++) {
                CardText card = CardText.of(choice, n);
                t.assertTrue(card.first().getString().equals(a) && card.second().getString().equals(b)
                        && card.level().getString().contains((n + 1) + " / " + h.maxStacks()), "per-level bonus");
            }
            switch (h.id().getPath()) {
                case "diamond_blade" -> t.assertTrue(a.equals("攻击 +4") && b.contains("持剑"), "blade");
                case "glass_cannon" -> t.assertTrue(a.equals("攻击 +8") && b.equals("最大生命 -4"), "glass");
                case "swift" -> t.assertTrue(a.equals("移动速度 +8%") && b.isEmpty(), "speed");
                case "vampire" -> t.assertTrue(b.contains("回血 2 点"), "healing");
            }
        }
        t.succeed();
    }

    @GameTest(template = "check")
    public static void statPulse(GameTestHelper t) {
        var atk = new StatPulse();
        var hp = new StatPulse();
        atk.accept(1, 0);
        hp.accept(20, 0);
        t.assertTrue(atk.value().equals("1") && atk.change().isEmpty(), "no login delta");
        atk.accept(4, 10);
        hp.accept(16, 10);
        atk.display(5000);
        hp.display(5000);
        t.assertTrue(atk.value().equals("1") && atk.change().equals("+3")
                && atk.changeColor() == StatPulse.POSITIVE, "gain");
        t.assertTrue(hp.value().equals("20") && hp.change().equals("-4")
                && hp.changeColor() == StatPulse.NEGATIVE, "loss");
        atk.accept(4, 6222);
        atk.display(6499);
        t.assertTrue(atk.change().equals("+3"), "should last 1500ms of visible HUD");
        atk.display(6500);
        hp.display(6500);
        t.assertTrue(atk.value().equals("4") && hp.value().equals("16") && atk.change().isEmpty()
                && hp.change().isEmpty() && StatPulse.NORMAL == 0xFF000000, "final value");
        t.succeed();
    }

    @GameTest(template = "check")
    public static void chainedStats(GameTestHelper t) {
        var move = new StatPulse();
        move.accept(.10000000149, 0);
        move.accept(.108000002, 1);
        move.accept(.116, 4000);
        move.display(8000);
        t.assertTrue(move.value().equals("0.1") && move.change().equals("+0.016"), "chain before display");
        move.accept(.1, 8500);
        t.assertTrue(move.change().isEmpty(), "net zero");
        move.accept(.108, 8800);
        move.display(8800);
        move.accept(.116, 10400);
        t.assertTrue(move.value().equals("0.108") && move.change().equals("+0.008"), "previous pulse expired");
        move.skip();
        t.assertTrue(move.change().isEmpty() && move.value().equals("0.116"), "no stale changes on HUD toggle");
        move.reset();
        move.accept(.15, 10700);
        t.assertTrue(move.value().equals("0.15") && move.change().isEmpty(), "clean reconnect");
        t.succeed();
    }
}
