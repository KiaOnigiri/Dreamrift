package com.windykindy49.dreamrift;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.countItem;
import static com.windykindy49.dreamrift.DevSelfTest.d;

import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Fear;
import com.windykindy49.dreamrift.core.Nightmares;
import com.windykindy49.dreamrift.core.Rules;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.core.Stars;
import com.windykindy49.dreamrift.core.Weaver;
import com.windykindy49.dreamrift.entity.RiftEntity;
import com.windykindy49.dreamrift.entity.WanderingNightmareEntity;
import com.windykindy49.dreamrift.plane.Anchor;
import com.windykindy49.dreamrift.plane.Nest;
import com.windykindy49.dreamrift.plane.NestRun;
import com.windykindy49.dreamrift.plane.Nights;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.plane.PlaneField;
import com.windykindy49.dreamrift.plane.PlaneLife;
import com.windykindy49.dreamrift.plane.Source;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;

/**
 * The checks of the seventh stage, first part: the step of the Weaver and the rule a Weaver gives a seed; the anchor of a dream, where
 * it can be set down, whose it is, how one falls asleep to it and comes and goes by it, and when it does not hold; the Source, its veil
 * and whom the veil turns back, its reaches, what its beasts are and leave, how much onirite lies in it, and how deep each has gone.
 */
final class DevSelfTest7 {
    private static ServerPlayerEntity p;
    private static ServerWorld ow, plane;
    private static int Y, level, rankBefore, starsBefore;
    private static BlockPos home, first, second, own, below, inside, deep;
    private static boolean ok, calm;
    private static NbtCompound memoryBefore;

    private DevSelfTest7() {
    }

    private static void force(double x, double z, int rad, boolean on) {
        int cx = MathHelper.floor(x) >> 4, cz = MathHelper.floor(z) >> 4;
        for (int dz = -rad; dz <= rad; dz++) {
            for (int dx = -rad; dx <= rad; dx++) {
                plane.setChunkForced(cx + dx, cz + dz, on);
                if (on) {
                    plane.getChunk(cx + dx, cz + dz);
                }
            }
        }
    }

    private static void stand(BlockPos on) {
        p.teleport(plane, on.getX() + 0.5, com.windykindy49.dreamrift.plane.PlaneField.level(net.minecraft.util.math.MathHelper.floor(on.getX() + 0.5), net.minecraft.util.math.MathHelper.floor(on.getZ() + 0.5)) + 1.0, on.getZ() + 0.5, 0.0F, 0.0F);
        p.setOnGround(true);
    }

    private static void sleepAt(ServerWorld world, double x, double y, double z) {
        p.teleport(world, x, y, z, 0.0F, 0.0F);
        p.removeStatusEffect(ModEffects.WEARINESS);
        SleepManager.fallAsleep(p, false);
    }

    private static void wake() {
        if (SleepManager.isAsleep(p)) {
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
        }
        p.removeStatusEffect(ModEffects.WEARINESS);
    }

    /** A block of a stream near a spot, and far enough from another. */
    private static BlockPos stream(int x, int z, BlockPos apartFrom, double apart) {
        for (int ring = 0; ring <= 12; ring++) {
            for (int k = 0; k < Math.max(1, ring * 6); k++) {
                double a = k * Math.PI * 2.0 / Math.max(1, ring * 6);
                BlockPos at = PlaneField.nearestStream(x + (int)Math.round(Math.cos(a) * ring * 14), z + (int)Math.round(Math.sin(a) * ring * 14), 40);
                if (at != null && (apartFrom == null || Math.hypot(at.getX() - apartFrom.getX(), at.getZ() - apartFrom.getZ()) >= apart)
                    && plane.getBlockState(at).isOf(ModBlocks.DREAM_GLAZE) && plane.getBlockState(at.up()).isAir() && !Nest.kept(at)) {
                    return at;
                }
            }
        }
        return null;
    }

    /** A block of a stream near a spot whose distance from the middle of the plane lies between two bounds. */
    private static BlockPos streamAt(int x, int z, double nearest, double furthest) {
        for (int ring = 0; ring <= 14; ring++) {
            for (int k = 0; k < Math.max(1, ring * 6); k++) {
                double a = k * Math.PI * 2.0 / Math.max(1, ring * 6);
                BlockPos at = PlaneField.nearestStream(x + (int)Math.round(Math.cos(a) * ring * 12), z + (int)Math.round(Math.sin(a) * ring * 12), 40);
                if (at == null) {
                    continue;
                }
                double far = Math.hypot(at.getX() + 0.5, at.getZ() + 0.5);
                if (far >= nearest && far <= furthest && plane.getBlockState(at).isOf(ModBlocks.DREAM_GLAZE) && plane.getBlockState(at.up()).isAir() && !Nest.kept(at)) {
                    return at;
                }
            }
        }
        return null;
    }

    private static boolean place(BlockPos on) {
        p.setStackInHand(Hand.MAIN_HAND, new ItemStack(ModItems.DREAM_ANCHOR));
        p.interactionManager.interactBlock(p, plane, p.getMainHandStack(), Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(on).add(0.0, 0.5, 0.0), Direction.UP, on, false));
        return plane.getBlockState(on.up()).isOf(ModBlocks.DREAM_ANCHOR);
    }

    static void script(MinecraftServer server) {
        final NbtList[] put = new NbtList[1];
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(s -> {
            if (calm && plane != null && p != null && p.getWorld() == plane) {
                for (WanderingNightmareEntity beast : plane.getEntitiesByClass(WanderingNightmareEntity.class, new Box(p.getBlockPos()).expand(160.0, 80.0, 160.0), b -> !b.getCommandTags().contains("selftest"))) {
                    beast.discard();
                }
            }
        });
        after(5, () -> {
            p = DevSelfTest.p;
            ow = DevSelfTest.ow;
            Y = DevSelfTest.Y;
            home = DevSelfTest.home;
            level = PlaneField.LEVEL;
            plane = Plane.world(server);
            wake();
            p.clearStatusEffects();
            DevSelfTest.day();
            Rules.set(Rules.Mode.WAR);
            Nights.forced = 0;
            Nightmares.quiet = true;
            calm = true;
            NestRun.reset();
            Dreamer d = d();
            rankBefore = d.rank;
            memoryBefore = d.memory.copy();
            d.badDream = false;
            d.nightmare = "";
            d.memory.remove(Anchor.KEY);
            d.counters.remove(Source.FAR);
            d.counters.remove("anchor_sleeps");
            d.counters.remove("source_beasts");
            d.known.removeIf(k -> k.startsWith("starred.source.") || k.equals("starred.zone.3") || k.equals("entry.weaver") || k.equals("entry.anchor") || k.equals("entry.source") || k.startsWith("fear."));
            d.rank = Dreamer.RANK_WALKER;
            put[0] = p.getInventory().writeNbt(new NbtList());
            p.getInventory().clear();
            ok = true;

            // ---- what is written down, and what is made
            check("the book has pages for the Weaver, the anchor and the Source, and the anchor has its recipe", Sonnik.ENTRIES.containsAll(List.of("weaver", "anchor", "source"))
                && server.getRecipeManager().get(Dreamrift.id("dream_anchor")).isPresent() && new ItemStack(ModItems.DREAM_ANCHOR).isIn(net.minecraft.registry.tag.TagKey.of(
                    net.minecraft.registry.RegistryKeys.ITEM, Dreamrift.id("crosses_layers"))) && ModBlocks.DREAM_ANCHOR.getDefaultState().isIn(com.windykindy49.dreamrift.registry.ModTags.PLANE_PLACEABLE));

            // ---- the seed and its rule
            ItemStack seed = new ItemStack(ModItems.NIGHTMARE_SEED);
            p.setStackInHand(Hand.MAIN_HAND, seed);
            boolean notYet = !Weaver.turn(p, seed) && Weaver.ruleOf(seed) == null;
            d.rank = Dreamer.RANK_WEAVER;
            boolean nothing = Weaver.turn(p, seed) && Weaver.ruleOf(seed) == null;
            d.known.add("fear." + Fear.DOORS.id);
            d.known.add("fear." + Fear.CHASE.id);
            List<Fear> mine = Weaver.rules(d);
            Weaver.turn(p, seed);
            Fear one = Weaver.ruleOf(seed);
            Weaver.turn(p, seed);
            Fear two = Weaver.ruleOf(seed);
            Weaver.turn(p, seed);
            Fear none = Weaver.ruleOf(seed);
            check("only a Weaver gives a seed its rule, and only a rule of their own Book of fears: each in turn, and after the last the seed chooses for itself again", notYet && nothing
                && mine.size() == 2 && one == mine.get(0) && two == mine.get(1) && none == null && !seed.hasNbt());
            ItemStack handful = new ItemStack(ModItems.NIGHTMARE_SEED, 3);
            p.setStackInHand(Hand.MAIN_HAND, handful);
            Weaver.turn(p, handful);
            int ruled = 0, plain = 0;
            for (int i = 0; i < p.getInventory().size(); i++) {
                ItemStack s = p.getInventory().getStack(i);
                if (s.isOf(ModItems.NIGHTMARE_SEED)) {
                    ruled += Weaver.ruleOf(s) != null ? s.getCount() : 0;
                    plain += Weaver.ruleOf(s) == null ? s.getCount() : 0;
                }
            }
            check("of a handful one seed takes the rule and the rest stay as they were", ruled == 1 && plain == 2);
            p.getInventory().clear();
            ItemStack chase = new ItemStack(ModItems.NIGHTMARE_SEED);
            chase.getOrCreateNbt().putString("Rule", Fear.CHASE.id);
            ItemStack falling = new ItemStack(ModItems.NIGHTMARE_SEED);
            falling.getOrCreateNbt().putString("Rule", Fear.FALLING.id);
            Set<String> byWeaver = new HashSet<>(), unsolved = new HashSet<>(), byOther = new HashSet<>();
            for (int n = 0; n < 80; n++) {
                byWeaver.add(Weaver.sown(p, chase));
                unsolved.add(Weaver.sown(p, falling));
            }
            d.rank = Dreamer.RANK_WALKER;
            for (int n = 0; n < 80; n++) {
                byOther.add(Weaver.sown(p, chase));
            }
            check("the rule holds in the hand of a Weaver who has solved it; a rule they have not solved, or the hand of anyone else, and the seed chooses for itself",
                byWeaver.equals(Set.of(Fear.CHASE.id)) && unsolved.size() > 3 && byOther.size() > 3);

            // ---- the step is taken
            Weaver.become(p);
            boolean taken = d.rank == Dreamer.RANK_WEAVER && Sonnik.knows(d, "weaver") && Sonnik.knows(d, "source");
            d.rank = Dreamer.RANK_WALKER;
            d.known.remove("entry.source");
            check("one who has beaten the Eater is a Weaver, and the book says so", taken);
            check("an anchor is not set down awake", "not_plane".equals(Anchor.cannotSet(p, home.up())));
            sleepAt(ow, home.getX() + 0.5, Y, home.getZ() + 0.5);
        });
        after(30, () -> {
            // a seed with a rule, left in one's own dream
            Dreamer d = d();
            d.rank = Dreamer.RANK_WEAVER;
            ItemStack doors = new ItemStack(ModItems.NIGHTMARE_SEED);
            doors.getOrCreateNbt().putString("Rule", Fear.DOORS.id);
            p.setStackInHand(Hand.MAIN_HAND, doors);
            p.setSneaking(false);
            doors.use(p.getWorld(), p, Hand.MAIN_HAND);
            check("planted by its Weaver, the seed sows the rule it was told", d.badDream && Fear.DOORS.id.equals(d.badRule) && p.getMainHandStack().isEmpty());
            d.badDream = false;
            d.badRule = "";
            d.rank = Dreamer.RANK_WALKER;
            ok = Plane.enter(p, d);
        });
        after(70, () -> {
            ok &= Plane.is(p.getWorld()) && SleepManager.isDreaming(p);
            check("the dreamer is out on the plane", ok);
            if (!ok) {
                return;
            }
            // ---- the anchor is set down
            Dreamer d = d();
            own = Plane.ownRift(p.getUuid());
            force(own.getX(), own.getZ(), 6, true);
            first = stream(own.getX() + 30, own.getZ(), own, 16.0);
            second = first == null ? null : stream(first.getX() + 30, first.getZ() + 20, first, 12.0);
            ok = first != null && second != null;
            if (!ok) {
                check("there are streams to set an anchor on", false);
                return;
            }
            stand(first.east());
            boolean set = place(first);
            first = first.up();
            check("an anchor is set down on the plane by one who dreams: it is theirs, the book knows it, and it has gone out of the hand", set && first.equals(Anchor.at(d))
                && p.getUuid().equals(Anchor.ownerOf(server, first)) && Sonnik.knows(d, "anchor") && countItem(ModItems.DREAM_ANCHOR) == 0 && first.equals(Anchor.standing(server, d)));
            Nest.Spot nest = Nest.spot(0);
            check("not on the threshold of a nest", nest != null && "nest".equals(Anchor.cannotSet(p, nest.middle().up())) && Anchor.cannotSet(p, second.up()) == null);
            // ---- down into one's own dream by it
            Anchor.use(p, first);
        });
        after(10, () -> {
            if (!ok) {
                return;
            }
            Dreamer d = d();
            ServerWorld dreams = DreamWorld.world(server);
            RiftEntity way = Plane.riftOf(dreams, p.getUuid(), RiftEntity.RETURN);
            ok = way != null;
            check("used, the anchor lets its owner down into their own dream, and the way out stands there", DreamWorld.isDreamWorld(p.getWorld()) && !d.onPlane && d.viaAnchor && way != null);
        });
        after(70, () -> {
            if (!ok) {
                return;
            }
            Plane.step(p, Plane.riftOf(DreamWorld.world(server), p.getUuid(), RiftEntity.RETURN));
        });
        after(10, () -> {
            if (!ok) {
                return;
            }
            Dreamer d = d();
            check("and that way leads back to the anchor, not to one's rift", Plane.is(p.getWorld()) && d.onPlane && p.getBlockPos().getSquaredDistance(first) <= 12.0
                && p.getBlockPos().getSquaredDistance(own) > 100.0);
        });
        after(70, () -> {
            if (!ok) {
                return;
            }
            // by one's own rift, and back out: that way leads to the rift
            RiftEntity mine = Plane.riftOf(plane, p.getUuid(), RiftEntity.TO_DREAM);
            ok = mine != null;
            if (ok) {
                Plane.step(p, mine);
            }
        });
        after(20, () -> {
            if (!ok) {
                return;
            }
            RiftEntity way = Plane.riftOf(DreamWorld.world(server), p.getUuid(), RiftEntity.RETURN);
            ok = DreamWorld.isDreamWorld(p.getWorld()) && !d().viaAnchor && way != null;
            Dreamrift.LOG.info("SELFTEST note: home by one's own rift: stands at " + p.getPos() + ", the way out at " + (way == null ? null : way.getPos()));
            check("one's own rift leads into the dream too, and the way out stands a little apart from where one is set down", ok && way.getPos().distanceTo(p.getPos()) > 1.5);
        });
        after(60, () -> {
            if (!ok) {
                return;
            }
            RiftEntity way = Plane.riftOf(DreamWorld.world(server), p.getUuid(), RiftEntity.RETURN);
            if (DreamWorld.isDreamWorld(p.getWorld()) && way != null) {
                Plane.step(p, way);
            }
            check("and the way out of it then leads back to the rift, not to the anchor", Plane.is(p.getWorld()) && p.getBlockPos().getSquaredDistance(own) <= 12.0);
        });
        after(70, () -> {
            if (!ok) {
                return;
            }
            // ---- one anchor
            Dreamer d = d();
            stand(second.east());
            boolean set = place(second);
            second = second.up();
            check("a second anchor set down lets the first one go: it crumbles where it stood", set && second.equals(Anchor.at(d)) && plane.getBlockState(first).isAir()
                && Anchor.ownerOf(server, first) == null);
            // someone else's anchor is not taken up
            UUID stranger = UUID.randomUUID();
            Dreamer theirs = new Dreamer();
            theirs.memory.putLong(Anchor.KEY, second.asLong());
            DreamerState.of(server).all().put(stranger, theirs);
            d.memory.remove(Anchor.KEY);
            boolean kept = !p.interactionManager.tryBreakBlock(second) && plane.getBlockState(second).isOf(ModBlocks.DREAM_ANCHOR) && stranger.equals(Anchor.ownerOf(server, second));
            Anchor.use(p, second);
            boolean stays = Plane.is(p.getWorld());
            DreamerState.of(server).all().remove(stranger);
            d.memory.putLong(Anchor.KEY, second.asLong());
            check("the anchor of another is not taken up, and does not let one down into anything", kept && stays);
            p.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            boolean raised = p.interactionManager.tryBreakBlock(second);
            List<ItemEntity> fell = plane.getEntitiesByClass(ItemEntity.class, new Box(second).expand(3.0), e -> e.getStack().isOf(ModItems.DREAM_ANCHOR));
            check("its owner takes it up, with a bare hand if need be: it is in the world to be picked up, and holds no one any more", raised && fell.size() == 1 && Anchor.at(d) == null
                && plane.getBlockState(second).isAir());
            fell.forEach(ItemEntity::discard);
            second = second.down();
            ok = place(second);
            second = second.up();
            wake();
        });
        after(10, () -> {
            if (!ok) {
                return;
            }
            // ---- falling asleep to it
            sleepAt(ow, home.getX() + 0.5, Y, home.getZ() + 0.5);
            // where a beast of the Source will be looked at later: the ground has to be awake by then
            force(8500.0, 0.0, 1, true);
        });
        after(30, () -> {
            if (!ok) {
                return;
            }
            Dreamer d = d();
            Dreamrift.LOG.info("SELFTEST note: asleep to the anchor at " + second + ": on the plane " + Plane.is(p.getWorld()) + ", onPlane " + d.onPlane + ", by the anchor " + d.viaAnchor + ", the dreamer at " + p.getBlockPos()
                + ", sleeps to it " + d.count("anchor_sleeps") + ", their own rift at " + Plane.ownRift(p.getUuid()) + ", the body at " + d.bodyX + ", " + d.bodyZ
                + (Plane.ownRift(p.getUuid()) == null ? "" : "; the rift's spot lies adrift " + com.windykindy49.dreamrift.plane.PlaneField.adrift(Plane.ownRift(p.getUuid()).getX(), Plane.ownRift(p.getUuid()).getZ())));
            check("one whose anchor stands falls asleep straight to it: on the plane, beside it, with nothing paid, and their own rift open where the body lies", Plane.is(p.getWorld())
                && d.onPlane && d.viaAnchor && p.getBlockPos().getSquaredDistance(second) <= 12.0 && d.count("anchor_sleeps") == 1 && Plane.ownRift(p.getUuid()) != null
                // (the rift is where the body lies, not where the anchor stands; the two may happen to be near one another, and then it is told by the body)
                && (Plane.ownRift(p.getUuid()).getSquaredDistance(second) > 100.0 || Plane.ownRift(p.getUuid()).getSquaredDistance(d.bodyX, Plane.ownRift(p.getUuid()).getY(), d.bodyZ) <= 16.0));
            wake();
            d.badDream = true;
            d.badRule = Fear.CHASE.id;
        });
        after(10, () -> {
            if (!ok) {
                return;
            }
            sleepAt(ow, home.getX() + 0.5, Y, home.getZ() + 0.5);
        });
        after(30, () -> {
            if (!ok) {
                return;
            }
            Dreamer d = d();
            check("a nightmare is not skipped that way: on such a night one wakes to the nightmare", DreamWorld.isDreamWorld(p.getWorld()) && Nightmares.of(p.getUuid()) != null && !d.viaAnchor
                && d.count("anchor_sleeps") == 1);
            wake();
            d.badDream = false;
            d.badRule = "";
            d.nightmare = "";
            // the anchor is gone while its owner is away: it is forgotten, and the sleep is an ordinary one
            plane.setBlockState(second, net.minecraft.block.Blocks.AIR.getDefaultState());
        });
        after(10, () -> {
            if (!ok) {
                return;
            }
            sleepAt(ow, home.getX() + 0.5, Y, home.getZ() + 0.5);
        });
        after(30, () -> {
            if (!ok) {
                return;
            }
            Dreamer d = d();
            check("an anchor that is no longer there holds no one: the sleep begins in one's own dream, and the anchor is forgotten", DreamWorld.isDreamWorld(p.getWorld()) && Anchor.at(d) == null);
            force(own.getX(), own.getZ(), 6, false);
            wake();

            // ---- the Source: its measure
            check("the Source is measured from six thousand blocks out, in reaches of a thousand, and grows no harder after the twelfth", Source.depth(6000.0, 0.0) == 0 && Source.level(5999.0, 0.0) == 0
                && Source.depth(0.0, -6500.0) == 500 && Source.level(0.0, -6500.0) == 1 && Source.level(7000.5, 0.0) == 2 && Source.level(30000.0, 0.0) == Source.DEEPEST
                && Source.level(4300.0, 4300.0) == 1);
            check("its beasts: a quarter more life and a point more of bite with every reach, more of them about a walker, more dreams left and the essence oftener",
                Source.life(1) == 1.25 && Source.life(12) == 4.0 && Source.bite(3) == 3.0 && Source.more(1) == 0 && Source.more(2) == 1 && Source.more(4) == 2 && Source.more(6) == 3
                    && Source.more(12) == 3 && Source.dreams(1) == 1 && Source.dreams(2) == 2 && Source.dreams(4) == 3 && Source.dreams(12) == 7 && Math.abs(Source.essence(1) - 0.06) < 1.0e-9
                    && Math.abs(Source.essence(12) - 0.28) < 1.0e-9);
            // ---- how much onirite lies where
            double[] share = new double[3];
            int[] centre = {4500, 7500, 10600};
            for (int k = 0; k < 3; k++) {
                int with = 0, all = 0;
                // (in a wide strip right across the plane, not in one square of it: a couple of hundred islands are too few to tell a half from two in five)
                for (int strip = -4; strip <= 4; strip++) {
                    for (int sign = -1; sign <= 1; sign += 2) {
                        int x0 = sign * centre[k] - 1300, z0 = strip * 1000 - 500;
                        for (PlaneField.Island island : PlaneField.islands(x0, z0, x0 + 2600, z0 + 999)) {
                            if (island.z() < z0 || island.z() > z0 + 999 || island.x() < x0 || island.x() > x0 + 2600) {
                                continue;
                            }
                            double far = Math.hypot(island.x(), island.z());
                            boolean in = k == 0 ? far < PlaneField.UPPER && far >= PlaneField.MIDDLE + 200 : k == 1 ? far > PlaneField.UPPER + 100 && far < PlaneField.UPPER + PlaneField.SOURCE_RICH - 100
                                : far > PlaneField.UPPER + PlaneField.SOURCE_RICH + 100;
                            if (in && island.kind() != PlaneField.ODDITY && island.kind() != PlaneField.RIDDLE && island.kind() != PlaneField.MAZE) {
                                all++;
                                with += island.onirite() ? 1 : 0;
                            }
                        }
                    }
                }
                share[k] = all == 0 ? -1.0 : with / (double)all;
                Dreamrift.LOG.info("SELFTEST note: onirite under " + with + " of " + all + " islands about " + centre[k]);
            }
            check("onirite lies under one island in four of the upper reaches, under every second in the Source, and deep in it under three of four", Math.abs(share[0] - 0.25) < 0.07
                && Math.abs(share[1] - 0.5) < 0.07 && Math.abs(share[2] - 0.75) < 0.07);

            // ---- a beast of the Source
            BlockPos lair = new BlockPos(8500, com.windykindy49.dreamrift.plane.PlaneField.level(8500, 0) + 1, 0);
            WanderingNightmareEntity beast = PlaneLife.wanderer(plane, lair, false);
            beast.addCommandTag("selftest");
            WanderingNightmareEntity tame = PlaneLife.wanderer(plane, new BlockPos(5000, com.windykindy49.dreamrift.plane.PlaneField.level(5000, 0) + 1, 0), false);
            boolean plainBelow = tame.sourceLevel == 0 && tame.getMaxHealth() == 40.0F;
            tame.discard();
            boolean hard = beast.sourceLevel == 3 && Math.abs(beast.getMaxHealth() - 70.0F) < 0.01F && Math.abs(beast.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE) - 9.0) < 0.01
                && beast.getHealth() == beast.getMaxHealth();
            NbtCompound kept = beast.writeNbt(new NbtCompound());
            beast.damage(plane.getDamageSources().playerAttack(p), 1000.0F);
            int dreams = 0;
            for (ItemEntity e : plane.getEntitiesByClass(ItemEntity.class, new Box(lair).expand(6.0), e -> e.getStack().isOf(ModItems.DREAM))) {
                dreams += e.getStack().getCount();
                e.discard();
            }
            plane.getEntitiesByClass(ItemEntity.class, new Box(lair).expand(6.0), e -> true).forEach(ItemEntity::discard);
            Dreamrift.LOG.info("SELFTEST note: a beast of the third reach: life " + beast.getMaxHealth() + ", bite " + beast.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE) + ", left " + dreams + " dreams");
            check("a wandering nightmare that comes to be in the third reach has seventy points of life and bites for nine; it remembers its reach; killed, it leaves the dreams of its reach",
                plainBelow && hard && kept.getInt("SourceLevel") == 3 && !beast.isAlive() && dreams >= Source.dreams(3) && d.count("source_beasts") == 1);
            force(8500.0, 0.0, 1, false);

            // ---- the veil
            below = streamAt(PlaneField.UPPER - 20, 0, PlaneField.UPPER - Source.VEIL_SEEN + 4.0, PlaneField.UPPER - 3.0);
            inside = streamAt(PlaneField.UPPER + 150, 0, PlaneField.UPPER + 40.0, PlaneField.UPPER + 500.0);
            deep = streamAt(PlaneField.UPPER + 1150, 0, PlaneField.UPPER + Source.REACH + 10.0, PlaneField.UPPER + Source.REACH + 600.0);
            ok = below != null && inside != null && deep != null && Source.depth(below.getX(), below.getZ()) == 0 && Source.depth(inside.getX(), inside.getZ()) > 0
                && Source.depth(deep.getX(), deep.getZ()) >= Source.REACH;
            if (!ok) {
                Dreamrift.LOG.info("SELFTEST note: streams about the veil: " + below + " " + inside + " " + deep);
                check("there are streams on both sides of the veil", false);
                return;
            }
            sleepAt(ow, home.getX() + 0.5, Y, home.getZ() + 0.5);
        });
        after(30, () -> {
            if (ok) {
                ok = Plane.enter(p, d());
            }
        });
        after(70, () -> {
            if (!ok) {
                return;
            }
            force(below.getX(), below.getZ(), 3, true);
            force(inside.getX(), inside.getZ(), 3, true);
            force(deep.getX(), deep.getZ(), 3, true);
            stand(below);
        });
        after(15, () -> {
            if (!ok) {
                return;
            }
            check("one who is no Weaver, come up to the veil, learns of the Source", Sonnik.knows(d(), "source") && Plane.is(p.getWorld()));
            stand(inside);
        });
        after(15, () -> {
            if (!ok) {
                return;
            }
            Dreamer d = d();
            check("stepping through, they are set back where they last stood below it; nothing of the Source is counted for them, and no star given",
                p.getPos().distanceTo(new Vec3d(below.getX() + 0.5, PlaneField.level(below.getX(), below.getZ()) + 1.0, below.getZ() + 0.5)) < 0.5 && d.count(Source.FAR) == 0 && !d.known.contains("starred.zone.3"));
            // ---- a Weaver goes through
            d.rank = Dreamer.RANK_WEAVER;
            starsBefore = d.count("stars_earned");
            stand(inside);
        });
        after(25, () -> {
            if (!ok) {
                return;
            }
            Dreamer d = d();
            int depth = Source.depth(inside.getX() + 0.5, inside.getZ() + 0.5);
            check("a Weaver is let through: how deep they stand is kept, and the Source is a new reach of the streams to them", p.getBlockPos().getSquaredDistance(inside.up()) <= 2.0
                && d.count(Source.FAR) == depth && d.known.contains("starred.zone.3") && !d.known.contains("starred.source.1"));
            starsBefore = d.count("stars_earned");
            stand(deep);
        });
        after(25, () -> {
            if (!ok) {
                return;
            }
            Dreamer d = d();
            int depth = Source.depth(deep.getX() + 0.5, deep.getZ() + 0.5);
            check("the first time a thousand blocks deeper is a star, once", d.count(Source.FAR) == depth && d.known.contains("starred.source.1") && !d.known.contains("starred.source.2")
                && d.count("stars_earned") == starsBefore + 1);
            stand(inside);
        });
        after(25, () -> {
            if (!ok) {
                return;
            }
            Dreamer d = d();
            List<Source.Mark> board = Source.board(server, 5);
            String note = Source.note(server, d).getString();
            Dreamrift.LOG.info("SELFTEST note: the board of the Source: " + board);
            check("coming back up loses nothing of what was reached; the server keeps who has gone how deep", d.count(Source.FAR) == Source.depth(deep.getX() + 0.5, deep.getZ() + 0.5)
                && d.count("stars_earned") == starsBefore + 1 && board.size() == 1 && board.get(0).depth() == d.count(Source.FAR) && board.get(0).name().equals(p.getGameProfile().getName())
                && !note.isEmpty());
            force(below.getX(), below.getZ(), 3, false);
            force(inside.getX(), inside.getZ(), 3, false);
            force(deep.getX(), deep.getZ(), 3, false);
            wake();
            // ---- one whose body lies under the Source
            d.rank = Dreamer.RANK_WALKER;
            int x = PlaneField.UPPER + 260, z = 40;
            ow.getChunk(x >> 4, z >> 4);
            sleepAt(ow, x + 0.5, ow.getTopY(Heightmap.Type.MOTION_BLOCKING, x, z) + 1.0, z + 0.5);
        });
        after(30, () -> {
            if (ok) {
                ok = SleepManager.isAsleep(p) && Plane.enter(p, d());
                if (!ok) {
                    check("one can fall asleep far out in the waking world", false);
                }
            }
        });
        after(70, () -> {
            if (!ok) {
                return;
            }
            own = Plane.ownRift(p.getUuid());
            ok = own != null && Source.depth(own.getX(), own.getZ()) > 0;
            if (!ok) {
                check("the rift of one who sleeps that far out hangs in the Source", false);
                return;
            }
            force(own.getX(), own.getZ(), 10, true);
            p.setOnGround(true);
        });
        after(15, () -> {
            if (!ok) {
                return;
            }
            boolean stays = p.getBlockPos().getSquaredDistance(own) <= 16.0;
            BlockPos far = stream(own.getX() + Source.SHORE + 40, own.getZ(), own, Source.SHORE + 12.0);
            ok = far != null && Source.depth(far.getX(), far.getZ()) > 0;
            check("one who is no Weaver, whose rift hangs in the Source, may stand by it", stays && ok);
            if (ok) {
                stand(far);
            }
        });
        after(15, () -> {
            if (!ok) {
                return;
            }
            Dreamer d = d();
            check("but no further than a little way about it: beyond that they are set back by their rift", p.getBlockPos().getSquaredDistance(own) <= 16.0 && SleepManager.isDreaming(p));
            force(own.getX(), own.getZ(), 10, false);
        });
        after(10, () -> {
            // tidying up
            calm = false;
            wake();
            Dreamer d = d();
            d.rank = rankBefore;
            if (memoryBefore != null) {
                d.memory = memoryBefore;
            }
            d.badDream = false;
            d.badRule = "";
            d.nightmare = "";
            d.counters.remove(Source.FAR);
            d.counters.remove("anchor_sleeps");
            d.counters.remove("source_beasts");
            d.counters.remove("stars");
            d.counters.remove("stars_earned");
            d.known.removeIf(k -> k.startsWith("starred.") || k.startsWith("fear."));
            Stars.sync(p);
            p.getInventory().clear();
            p.getInventory().readNbt(put[0]);
            p.clearStatusEffects();
            p.setHealth(20.0F);
            p.teleport(ow, home.getX() + 0.5, Y, home.getZ() + 0.5, 0.0F, 0.0F);
            DevSelfTest.day();
        });
    }
}
