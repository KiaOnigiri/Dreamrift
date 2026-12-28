package com.windykindy49.dreamrift.deep;

import static com.windykindy49.dreamrift.DevDeepDoor.after;
import static com.windykindy49.dreamrift.DevDeepDoor.check;
import static com.windykindy49.dreamrift.DevDeepDoor.note;
import static com.windykindy49.dreamrift.DevDeepDoor.until;
import static com.windykindy49.dreamrift.deep.DevDeep6.at;
import static com.windykindy49.dreamrift.deep.DevDeep6.done;
import static com.windykindy49.dreamrift.deep.DevDeep6.look;
import static com.windykindy49.dreamrift.deep.DevDeep6.put;
import static com.windykindy49.dreamrift.deep.DevDeep6.sleep;
import static com.windykindy49.dreamrift.deep.DevDeep6.use;

import com.windykindy49.dreamrift.DevDeepDoor;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.deep.block.BottomBlocks;
import com.windykindy49.dreamrift.deep.entity.BundleEntity;
import com.windykindy49.dreamrift.deep.entity.StatueEntity;
import com.windykindy49.dreamrift.deep.entity.TrainEntity;
import com.windykindy49.dreamrift.deep.vigil.Breath;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** The ninth sitting: the sea under the sea. The lower skin of the water, the plain and its holes; those who come nearer when nobody looks; four letters, a fifth and one's own; the train; and what stays in one's hand when one dies in a dream. */
public final class DevDeep9 {
    private static ServerPlayerEntity p;
    private static ServerWorld deep;
    private static Ocean ocean;
    private static StatueEntity one;
    private static TrainEntity train;
    private static Vec3d was;
    private static float before;
    private static double x;

    private DevDeep9() {
    }

    private static <T extends Entity> List<T> all(Class<T> kind, double r) {
        return deep.getEntitiesByClass(kind, new Box(p.getPos(), p.getPos()).expand(r), e -> !e.isRemoved());
    }

    private static StatueEntity who(int who) {
        return all(StatueEntity.class, 140.0).stream().filter(s -> s.who() == who).findFirst().orElse(null);
    }

    private static void well() {
        p.setHealth(p.getMaxHealth());
        p.timeUntilRegen = 0;
        p.hurtTime = 0;
        p.getHungerManager().setFoodLevel(20);
        Diver.of(p).memory = Diver.of(p).most();
    }

    /** One looks there: with the head, and with the body. */
    static void eyes(ServerPlayerEntity who, Vec3d to) {
        Vec3d d = to.subtract(who.getEyePos());
        float yaw = (float)(MathHelper.atan2(d.z, d.x) * 180.0 / Math.PI) - 90.0F, pitch = (float)-(MathHelper.atan2(d.y, d.horizontalLength()) * 180.0 / Math.PI);
        who.setYaw(yaw);
        who.setPitch(pitch);
        who.setHeadYaw(yaw);
        who.prevYaw = yaw;
        who.prevPitch = pitch;
    }

    /** So much memory goes in a minute where one is. */
    private static float minute() {
        Diver d = Diver.of(p);
        float then = d.memory = 60.0F;
        Memory.tick(p, d, 1200);
        float now = d.memory;
        d.memory = d.most();
        d.losing = 0;
        return now - then;
    }

    private static int has(net.minecraft.item.Item what) {
        int n = 0;
        for (int i = 0; i < p.getInventory().size(); i++) {
            n += p.getInventory().getStack(i).isOf(what) ? p.getInventory().getStack(i).getCount() : 0;
        }
        return n;
    }

    private static ItemStack letter(int who) {
        for (int i = 0; i < p.getInventory().size(); i++) {
            if (Post.who(p.getInventory().getStack(i)) == who) {
                return p.getInventory().getStack(i);
            }
        }
        return ItemStack.EMPTY;
    }

    static void begins(MinecraftServer server) {
        after(5, () -> {
            p = DevDeepDoor.player();
            DevDeep6.p = p;
            DevDeepDoor.listens(p, "deep_kept", "deep_sleepers", "deep_warm");
            DevDeepDoor.told(p);
            deep = Deep.world(server);
            DevDeep6.deep = deep;
            if (SleepManager.isAsleep(p)) {
                SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            com.windykindy49.dreamrift.core.DreamerState.of(p).bump(com.windykindy49.dreamrift.plane.Nest.WINS, 1);
            DevDeepDoor.night();
            p.getInventory().clear();
            p.clearStatusEffects();
            sleep(p);
            ocean = Ocean.of(p);
            DevDeep6.ocean = ocean;
            Diver d = Diver.of(p);
            d.newNight(p);
            d.kept = null;
        });
    }

    public static void script(MinecraftServer server) {
        begins(server);
        after(1, () -> {
            Diver.of(p).deeds &= ~(1 << White.LAYER);
            ocean.post = 0;
            ocean.gone = false;
            put(p, 0.5, White.TOP + 30, 14.5);
        });
        DevDeepDoor.there(3);
        ground(server);
        waits(server);
        letters(server);
        keeps(server);
        after(5, () -> {
            Diver d = Diver.of(p);
            d.deeds = d.parts = 0;
            d.kept = null;
            d.save();
            ocean.post = 0;
            ocean.gone = false;
            p.getInventory().clear();
            p.stopRiding();
            if (SleepManager.isAsleep(p)) {
                SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            }
        });
    }

    // ---- the place
    private static void ground(MinecraftServer server) {
        after(1, () -> check("in two thousand oceans whoever waits there has the plain under their feet, and so has every letter", () -> {
            java.util.Random random = new java.util.Random(91225L);
            for (int k = 0; k < 2000; k++) {
                long seed = random.nextLong();
                for (int[] at : White.STAND) {
                    if (White.sheet(seed, at[0], at[1]) == null) {
                        note("nothing bears whoever stands at " + at[0] + " " + at[1] + " in " + seed);
                        return false;
                    }
                }
                for (int[] at : White.LETTERS) {
                    if (White.sheet(seed, at[0], at[1]) == null) {
                        note("nothing bears the letter at " + at[0] + " " + at[1] + " in " + seed);
                        return false;
                    }
                }
            }
            return true;
        }));
        after(10, () -> {
            check("the lowest layers begin and end where they are told to", () -> Deep.layer(White.SKIN + 5) == White.LAYER && Deep.layer(White.TOP + 20) == White.LAYER && Deep.layer(White.WATER - 1) == Sleeper.LAYER && Deep.LAYERS == 7 && Deep.END == 900);
            check("over the lower skin of the sea there is water, under it air", () -> look(40, White.SKIN + 3, 20).isAir() && look(40, White.SKIN - 3, 20).isAir() && Deep.wet(deep, at(40, White.SKIN + 3, 20)) && !Deep.wet(deep, at(40, White.SKIN - 3, 20)));
            int firm = 0, open = 0;
            for (int dx = -40; dx <= 40; dx += 4) {
                for (int dz = -40; dz <= 24; dz += 4) {
                    boolean hole = java.util.Arrays.stream(White.HOLES).anyMatch(h -> false);
                    double near = Double.MAX_VALUE;
                    for (double[] h : White.HOLES) {
                        near = Math.min(near, Math.hypot(dx - h[0], dz - h[1]) - h[2]);
                    }
                    boolean ground = false;
                    for (int y = White.TOP + 4; y >= White.WATER; y--) {
                        ground |= !look(dx, y, dz).isAir() && !look(dx, y, dz).isOf(DeepThings.CHAIN);
                    }
                    firm += near > 3.0 && ground ? 1 : 0;
                    open += near > 3.0 && !ground ? 1 : 0;
                }
            }
            int f = firm, o = open;
            note("of the plain " + firm + " spots bear one, " + open + " do not");
            check("the plain bears whoever comes down on it", () -> f > 200 && o == 0);
            check("in the middle hole there is water, and in it the chain goes on", () -> look(4, White.WATER, 2).isOf(Blocks.AIR) && Deep.wet(deep, at(4, White.WATER, 2)) && look(0, White.WATER - 4, 0).isOf(DeepThings.CHAIN));
        });
        after(1, () -> {
            put(p, 40.5, White.SKIN + 6, 20.5);
            float black = minute();
            put(p, 40.5, White.TOP + 20, 20.5);
            float air = minute();
            put(p, 3.5, White.WATER - 14, 3.5);
            float gold = minute();
            note("memory goes by " + black + " in the black water, by " + air + " in the air, by " + gold + " in the gold");
            check("the black water takes most of all, the air nothing, and the second sea gives back", () -> Math.abs(black + Memory.LAST_TAKES) < 1.0F && Math.abs(air) < 0.01F && Math.abs(gold - Memory.SLEEPER_GIVES) < 1.0F);
            check("he breathes in for less than half of his breath, and out for the rest", () -> Breath.flow(70, 0.0F) < -0.9F && Breath.flow(250, 0.0F) > 0.9F && Breath.flow(160, 0.0F) == 0.0F && Breath.flow(390, 0.0F) == Breath.flow(70, 0.0F));
            check("it bears one up over a hole, and nowhere else", () -> Breath.lifts(0.0, White.TOP + 10, 0.0) == 1.0 && Breath.lifts(34.0, White.TOP + 10, 20.0) == 0.0 && Breath.lifts(0.0, White.SKIN + 6, 0.0) == 0.0);
            put(p, 0.5, White.TOP + 2, 14.5);
        });
        DevDeepDoor.there(5);
    }

    // ---- those who wait
    private static void waits(MinecraftServer server) {
        until("those whom nobody remembers stand there", 200, () -> all(StatueEntity.class, 140.0).size() == 6);
        after(1, () -> {
            note("there stand: " + all(StatueEntity.class, 140.0).stream().map(s -> s.who() + " at " + (int)(s.getX() - ocean.x()) + " " + (int)(s.getZ() - ocean.z())).toList());
            check("each of them once, and one that is oneself", () -> all(StatueEntity.class, 140.0).stream().map(StatueEntity::who).distinct().count() == 6);
            check("a train stands at the halt, and what one runs against stands in it", () -> !all(TrainEntity.class, 140.0).isEmpty() && look(TrainEntity.STANDS, White.TOP + 3, White.RAILS).isOf(DeepThings.BEARS));
            train = all(TrainEntity.class, 140.0).get(0);
            check("its engine is at the end it goes to", () -> MathHelper.wrapDegrees(train.getYaw() + 90.0F) == 0.0F);
            check("nobody sits in it", () -> java.util.stream.IntStream.range(0, 6).noneMatch(i -> train.aboard(i, 0.0F)));
            one = who(Post.GIRL);
            well();
            // sixteen blocks from her, with one's eyes on her, and no dune between
            for (int turn = 0; turn < 16; turn++) {
                double a = 2.36 + turn * Math.PI / 8.0;
                int dx = (int)Math.round(White.STAND[0][0] + 16.0 * Math.cos(a)), dz = (int)Math.round(White.STAND[0][1] + 16.0 * Math.sin(a)), y = White.TOP + 8;
                while (y > White.TOP - 1 && look(dx, y, dz).isAir()) {
                    y--;
                }
                put(p, dx + 0.5, y + 1.0, dz + 0.5);
                eyes(p, one.getPos().add(0.0, 1.0, 0.0));
                if (p.canSee(one) && y >= White.TOP) {
                    break;
                }
            }
            was = one.getPos();
        });
        after(60, () -> check("while one looks at her she does not stir", () -> one.getPos().squaredDistanceTo(was) < 0.001));
        after(1, () -> eyes(p, p.getEyePos().subtract(one.getPos().subtract(p.getEyePos()))));
        until("when one looks away she comes nearer", 300, () -> one.getPos().distanceTo(was) > 3.0);
        after(1, () -> {
            before = Diver.of(p).memory;
            p.timeUntilRegen = 0;
        });
        until("she stands behind one, and takes a tenth of what one remembers", 900, () -> Diver.of(p).memory < before - StatueEntity.TAKES + 3.0F || one.face() == p.getId());
        after(1, () -> {
            note("she stands " + one.distanceTo(p) + " blocks from one's back");
            check("and has one's own face for it", () -> one.face() == p.getId());
            check("it has cost no blood", () -> p.getHealth() == p.getMaxHealth());
        });
    }

    // ---- the letters
    /** One goes to one of them. */
    private static void to(int who) {
        after(1, () -> put(p, White.STAND[who][0] + 1.5, White.TOP + 2, White.STAND[who][1] + 0.5));
        DevDeepDoor.there(1);
        until("there stands number " + who, 100, () -> who(who) != null);
        after(1, () -> put(p, who(who).getX() - ocean.x() + 1.0, who(who).getY(), who(who).getZ() - ocean.z()));
    }

    private static void gives(int who) {
        // (in the other hand: what is in the first might be one of the letters)
        p.setStackInHand(Hand.OFF_HAND, letter(who).copyAndEmpty());
        who(who).interact(p, Hand.OFF_HAND);
    }

    private static void letters(MinecraftServer server) {
        after(5, () -> {
            check("four letters lie about on the plain", () -> java.util.stream.IntStream.range(0, 4).allMatch(i -> deep.getBlockState(Post.spot(ocean, i)).isOf(DeepThings.ENVELOPE) && deep.getBlockState(Post.spot(ocean, i)).get(BottomBlocks.Envelope.WHO) == i));
            check("and there is nothing in the box yet", () -> !deep.getBlockState(Post.box(ocean)).get(BottomBlocks.Mailbox.FULL));
            BlockPos dug = p.getBlockPos().add(4, 0, 0).withY(White.TOP);
            for (int y = -4; y <= 7; y++) {
                deep.setBlockState(dug.up(y), net.minecraft.block.Blocks.CAVE_AIR.getDefaultState());
            }
            StatueEntity over = DeepThings.STATUE.create(deep);
            over.stand(Post.GIRL, ocean, dug.getX() - ocean.x() + 0.5, dug.getZ() - ocean.z() + 0.5, 0.0F);
            check("they have a place to stand where somebody has dug the ground away", () -> Double.isFinite(over.getY()) && over.getY() > White.TOP);
            put(p, White.LETTERS[0][0] + 1.5, White.TOP + 2, White.LETTERS[0][1] + 0.5);
            use(Post.spot(ocean, 0));
            check("one picks it up", () -> !letter(0).isEmpty() && !deep.getBlockState(Post.spot(ocean, 0)).isOf(DeepThings.ENVELOPE));
        });
        after(45, () -> check("while one has it it lies there no more", () -> !deep.getBlockState(Post.spot(ocean, 0)).isOf(DeepThings.ENVELOPE)));
        after(1, () -> letter(0).setCount(0));
        until("a letter that was lost lies where it lay", 100, () -> deep.getBlockState(Post.spot(ocean, 0)).isOf(DeepThings.ENVELOPE));
        after(1, () -> {
            for (int i = 0; i < 4; i++) {
                use(Post.spot(ocean, i));
            }
            check("one has all four", () -> java.util.stream.IntStream.range(0, 4).noneMatch(i -> letter(i).isEmpty()));
        });
        to(Post.WOMAN);
        after(1, () -> {
            p.setStackInHand(Hand.OFF_HAND, letter(Post.FISHER).copyAndEmpty());
            who(Post.WOMAN).interact(p, Hand.OFF_HAND);
            check("whoever it is not for does not take it", () -> Post.who(p.getOffHandStack()) == Post.FISHER && !Post.given(ocean, Post.WOMAN) && !Post.given(ocean, Post.FISHER));
        });
        to(Post.FISHER);
        after(1, () -> {
            gives(Post.FISHER);
            check("whoever it is for does", () -> p.getOffHandStack().isEmpty() && Post.given(ocean, Post.FISHER) && who(Post.FISHER).woken(0.0F) > 0.0F);
            check("there is a deed for it", () -> done(server, "deep/letter"));
        });
        until("he who remembers is gone to the train", StatueEntity.WAKES + 40, () -> who(Post.FISHER) == null);
        for (int i : new int[]{Post.GIRL, Post.LAMPLIGHTER, Post.WOMAN}) {
            to(i);
            after(1, () -> {
                int lanterns = has(Items.LANTERN);
                gives(i);
                if (i == Post.LAMPLIGHTER) {
                    check("the lamplighter leaves his light to whoever is by", () -> has(Items.LANTERN) == lanterns + 1);
                }
            });
            if (i == Post.LAMPLIGHTER) {
                after(1, () -> note("the third of the lamps: " + White.dark(ocean) + " " + deep.getBlockState(White.dark(ocean)) + ", loaded " + deep.isChunkLoaded(White.dark(ocean)) + ", one stands at " + p.getBlockPos()));
                until("the third of the lamps burns", 60, () -> deep.getBlockState(White.dark(ocean)).isOf(DeepThings.LAMP));
            }
            until("and that one is gone too: " + i, StatueEntity.WAKES + 40, () -> who(i) == null);
        }
        to(Post.POSTMAN);
        until("now there is something in the box", 100, () -> deep.getBlockState(Post.box(ocean)).get(BottomBlocks.Mailbox.FULL));
        after(1, () -> {
            train = all(TrainEntity.class, 90.0).get(0);
            check("all four sit in the train", () -> java.util.stream.IntStream.range(0, 4).allMatch(i -> train.aboard(i, 0.0F)) && !train.aboard(Post.POSTMAN, 0.0F));
            use(Post.box(ocean));
            check("what was in the box is for the postman, and the flag goes down", () -> !letter(Post.POSTMAN).isEmpty() && !deep.getBlockState(Post.box(ocean)).get(BottomBlocks.Mailbox.FULL));
            gives(Post.POSTMAN);
            check("he gives one one's own for it", () -> !letter(Post.SELF).isEmpty());
            check("in it stands who one is", () -> letter(Post.SELF).getNbt().getString("Name").equals(p.getGameProfile().getName()) && letter(Post.SELF).getNbt().contains("Walked"));
            check("the train does not go yet", () -> train.goes() == 0 && !ocean.gone);
        });
        // whoever wakes before they have read it has it at home, and there it is of no use
        after(45, () -> {
            check("while one has it there is none in the box", () -> !deep.getBlockState(Post.box(ocean)).get(BottomBlocks.Mailbox.FULL));
            letter(Post.SELF).decrement(1);
        });
        until("one's own waits in the box when one has it no more", 100, () -> deep.getBlockState(Post.box(ocean)).get(BottomBlocks.Mailbox.FULL));
        after(1, () -> {
            use(Post.box(ocean));
            check("and there it is, with who one is in it", () -> !letter(Post.SELF).isEmpty() && letter(Post.SELF).getNbt().getString("Name").equals(p.getGameProfile().getName()));
            p.setStackInHand(Hand.OFF_HAND, letter(Post.SELF).copyAndEmpty());
            p.getOffHandStack().use(deep, p, Hand.OFF_HAND);
            check("when it has been read the train makes ready", () -> train.goes() < 0);
            x = train.getX();
        });
        until("it goes, to the side its engine is on", Post.LEAVES + 160, () -> train.getX() > x + 6.0);
        after(1, () -> check("where it stood one can walk now", () -> !look(TrainEntity.STANDS, White.TOP + 3, White.RAILS).isOf(DeepThings.BEARS)));
        until("nobody waits there any more", 260, () -> ocean.gone);
        after(45, () -> {
            check("whoever has seen them off has the gift of the layer", () -> Diver.of(p).gift(White.LAYER) && done(server, "deep/gift_5"));
            check("and there is nobody left on the plain, not even oneself", () -> all(StatueEntity.class, 140.0).isEmpty());
            check("nothing of it has been said aloud", () -> DevDeepDoor.told(p).stream().noneMatch(s -> !s.isEmpty() && !s.startsWith("over the hotbar")));
            // as it is for one who has read their letter so far away that no train was there to go
            TrainEntity.bears(deep, ocean, true);
        });
        until("nothing that is not to be seen stands on the rails when the train is gone", 100, () -> !look(TrainEntity.STANDS, White.TOP + 3, White.RAILS).isOf(DeepThings.BEARS));
    }

    // ---- what one keeps
    private static List<ItemStack> found() {
        return new ArrayList<>(List.of(new ItemStack(DeepThings.SCRAP, 5), new ItemStack(DeepThings.PEARL, 3), new ItemStack(DeepThings.BRASS, 2)));
    }

    /** So many of it lie in the pockets of the dream, while one is awake. */
    private static int dreams(net.minecraft.item.Item what) {
        net.minecraft.entity.player.PlayerInventory inv = new net.minecraft.entity.player.PlayerInventory(p);
        inv.readNbt(com.windykindy49.dreamrift.core.DreamerState.of(p).dreamInventory);
        return inv.count(what);
    }

    private static int among(net.minecraft.item.Item what) {
        List<ItemStack> all = Kept.among(Diver.of(p));
        return java.util.stream.IntStream.range(0, all.size()).filter(i -> all.get(i).isOf(what)).findFirst().orElse(-1);
    }

    private static void forgets() {
        Diver.of(p).memory = 0.4F;
        Diver.of(p).losing = 1;
    }

    private static void again() {
        after(1, () -> {
            DevDeepDoor.night();
            sleep(p);
            put(p, 6.5, White.TOP + 2, 20.5);
        });
        DevDeepDoor.there(2);
    }

    private static void keeps(MinecraftServer server) {
        after(5, () -> {
            DevDeepDoor.heard(p);
            all(BundleEntity.class, 200.0).forEach(Entity::discard);
            p.getInventory().clear();
            found().forEach(s -> p.getInventory().insertStack(s));
            p.getInventory().insertStack(new ItemStack(Items.IRON_SWORD));
            forgets();
        });
        until("one has forgotten the way, and wakes", 200, () -> !SleepManager.isAsleep(p));
        after(1, () -> {
            check("what was found is out of the pockets of the dream, the rest is not", () -> dreams(DeepThings.SCRAP) + dreams(DeepThings.PEARL) + dreams(DeepThings.BRASS) + has(DeepThings.BRASS) == 0 && dreams(Items.IRON_SWORD) == 1);
            check("but one is still to say which of it one keeps", () -> Diver.of(p).kept != null && Kept.among(Diver.of(p)).size() == 3);
        });
        until("and is asked, once one is awake", 60, () -> DevDeepDoor.heard(p).contains("packet dreamrift:deep_kept"));
        after(1, () -> {
            Kept.choose(p, among(DeepThings.PEARL));
            check("what one has named one has, all of it, and where it can be: a pearl in the pockets of the dream", () -> dreams(DeepThings.PEARL) == 3 && has(DeepThings.PEARL) == 0 && dreams(DeepThings.SCRAP) == 0 && dreams(Items.IRON_SWORD) == 1);
            Kept.choose(p, 0);
            check("and cannot name a second thing", () -> dreams(DeepThings.SCRAP) + dreams(DeepThings.BRASS) + has(DeepThings.BRASS) == 0 && Diver.of(p).kept == null);
        });
        again();
        until("the rest lies at the bottom in a bundle", 200, () -> !all(BundleEntity.class, 200.0).isEmpty());
        after(1, () -> {
            check("the pearls are with one again", () -> has(DeepThings.PEARL) == 3 && has(DeepThings.SCRAP) == 0);
            BundleEntity b = all(BundleEntity.class, 200.0).get(0);
            b.interact(p, Hand.MAIN_HAND);
            check("in the bundle is what one has not kept", () -> has(DeepThings.SCRAP) == 5 && has(DeepThings.BRASS) == 2 && has(DeepThings.PEARL) == 3);
            forgets();
        });
        until("one wakes a second time", 200, () -> !SleepManager.isAsleep(p));
        after(1, () -> {
            Kept.choose(p, among(DeepThings.BRASS));
            check("brass goes into waking, so it is in one's hand", () -> has(DeepThings.BRASS) == 2 && dreams(DeepThings.BRASS) + dreams(DeepThings.PEARL) == 0);
        });
        again();
        after(1, () -> {
            // with one thing only there is nothing to choose; and there may be no room for it but in the hand it is in
            p.getInventory().clear();
            for (int i = 0; i < 36; i++) {
                p.getInventory().setStack(i, new ItemStack(Items.IRON_SWORD));
            }
            p.setStackInHand(Hand.OFF_HAND, new ItemStack(DeepThings.PEARL, 2));
            forgets();
        });
        until("one wakes a third time", 200, () -> !SleepManager.isAsleep(p));
        after(2, () -> check("if there was only one thing one simply has it", () -> dreams(DeepThings.PEARL) == 2 && Diver.of(p).kept == null));
    }
}
