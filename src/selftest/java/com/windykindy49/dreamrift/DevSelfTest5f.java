package com.windykindy49.dreamrift;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.countItem;
import static com.windykindy49.dreamrift.DevSelfTest.d;

import com.windykindy49.dreamrift.block.PlaceBlocks;
import com.windykindy49.dreamrift.block.PlaneThings;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Gaze;
import com.windykindy49.dreamrift.core.Gifts;
import com.windykindy49.dreamrift.core.NightSpawns;
import com.windykindy49.dreamrift.core.Rules;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.core.Visits;
import com.windykindy49.dreamrift.entity.DreamMothEntity;
import com.windykindy49.dreamrift.entity.SandmanEntity;
import com.windykindy49.dreamrift.entity.SkyWhaleEntity;
import com.windykindy49.dreamrift.entity.WanderingNightmareEntity;
import com.windykindy49.dreamrift.item.DreamItems;
import com.windykindy49.dreamrift.plane.Fair;
import com.windykindy49.dreamrift.plane.Nights;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.plane.PlaneField;
import com.windykindy49.dreamrift.plane.PlaneLife;
import com.windykindy49.dreamrift.plane.PlanePlaces;
import com.windykindy49.dreamrift.plane.Rapids;
import com.windykindy49.dreamrift.plane.SandmanShop;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.loot.LootTable;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.village.TradeOfferList;

/**
 * The checks of the places of the plane and of its nights: backwaters, lighthouses, shoals of the lost and their trader, reading rooms,
 * mirror lakes; starfall, full and new moon, the migration of whales, the dream storm and the gathering. Every place is walked to.
 */
final class DevSelfTest5f {
    private static ServerPlayerEntity p, q;
    private static ServerWorld ow, plane, dreams;
    private static int Y, level;
    private static boolean onPlane, hunted;
    private static PlaneField.Island shoal, lake, lighthouse, reading;
    private static PlaneField.Backwater pool;
    private static BlockPos heap, outside, lode, flowers, star;
    private static WanderingNightmareEntity nightmare;
    private static SkyWhaleEntity whale;
    private static long whaleKey;
    private static boolean whaleMigrant;
    private static double slow;
    private static BlockPos cut;
    private static int lostBefore, plainMoths, shutOffTotal;

    private DevSelfTest5f() {
    }

    private static void force(ServerWorld world, double x, double z, int r) {
        int cx = MathHelper.floor(x) >> 4, cz = MathHelper.floor(z) >> 4;
        for (int dz = -r; dz <= r; dz++) {
            for (int dx = -r; dx <= r; dx++) {
                world.setChunkForced(cx + dx, cz + dz, true);
                world.getChunk(cx + dx, cz + dz);
            }
        }
    }

    private static void unforce(ServerWorld world, double x, double z, int r) {
        int cx = MathHelper.floor(x) >> 4, cz = MathHelper.floor(z) >> 4;
        for (int dz = -r; dz <= r; dz++) {
            for (int dx = -r; dx <= r; dx++) {
                world.setChunkForced(cx + dx, cz + dz, false);
            }
        }
    }

    /** The island of this kind nearest the middle of the plane on which what it is meant to bear stands. */
    private static PlaneField.Island nearest(int kind, int reach) {
        PlaneField.Island best = null;
        double least = Double.MAX_VALUE;
        for (PlaneField.Island i : PlaneField.islands(-reach, -reach, reach, reach)) {
            double far = (double)i.x() * i.x() + (double)i.z() * i.z();
            if (i.kind() == kind && PlanePlaces.stands(i) && far < least) {
                least = far;
                best = i;
            }
        }
        return best;
    }

    private static int count(PlaneField.Island i, java.util.function.Predicate<BlockState> what, int y0, int y1) {
        int n = 0;
        for (BlockPos pos : BlockPos.iterate(i.x() - i.radius() - 1, com.windykindy49.dreamrift.plane.PlaneField.level(i) + y0, i.z() - i.radius() - 1, i.x() + i.radius() + 1, com.windykindy49.dreamrift.plane.PlaneField.level(i) + y1, i.z() + i.radius() + 1)) {
            n += what.test(plane.getBlockState(pos)) ? 1 : 0;
        }
        return n;
    }

    /** Whether the island can be walked onto from the stream it lies against, as far as the given spot on it. */
    private static boolean walk(PlaneField.Island i, int dx, int dz) {
        BlockPos bank = DevSelfTest.bankOf(i);
        if (bank == null) {
            return false;
        }
        BlockPos to = new BlockPos(i.x() + dx, com.windykindy49.dreamrift.plane.PlaneField.level(i.x() + dx, i.z() + dz) + 1, i.z() + dz);
        if (DevSelfTest3b.walkable(plane, bank.up(), to)) {
            return true;
        }
        // (something may stand on that very spot of the bank: then one steps onto the place beside it)
        StringBuilder there = new StringBuilder();
        for (int dy = 3; dy >= -2; dy--) {
            there.append(' ').append(net.minecraft.registry.Registries.BLOCK.getId(plane.getBlockState(bank.up(dy)).getBlock()).getPath());
        }
        boolean beside = false;
        for (BlockPos from : BlockPos.iterateOutwards(bank.up(), 3, 0, 3)) {
            beside |= PlaneField.stream(from.getX(), from.getZ()) && DevSelfTest3b.walkable(plane, from.toImmutable(), to);
        }
        Dreamrift.LOG.info("SELFTEST note: from the bank " + bank.toShortString() + " the place at " + i.x() + "," + i.z() + " is not come to: over the bank, from above," + there + "; from beside it: " + beside);
        return beside;
    }

    /** How many places on the island where one could stand cannot be walked to from the stream it lies against. */
    private static int shutOff(PlaneField.Island i) {
        BlockPos bank = DevSelfTest.bankOf(i);
        if (bank == null) {
            return 999;
        }
        java.util.Set<BlockPos> seen = new java.util.HashSet<>();
        java.util.ArrayDeque<BlockPos> queue = new java.util.ArrayDeque<>();
        queue.add(bank.up());
        seen.add(bank.up());
        int reach = i.radius() + 3;
        while (!queue.isEmpty()) {
            BlockPos at = queue.poll();
            for (net.minecraft.util.math.Direction dir : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
                BlockPos next = at.offset(dir);
                // on the flat: every place of the plane is level with its stream, and the heaps of a shoal are low enough to step over
                // (nor is the plank of a wreck a wall: a slab lying on the ground and a stair are stepped over like a heap)
                boolean heap = plane.getBlockState(next).isOf(ModBlocks.LOST_HEAP) || plane.getBlockState(next).getBlock() instanceof net.minecraft.block.StairsBlock
                    || plane.getBlockState(next).getBlock() instanceof net.minecraft.block.SlabBlock && plane.getBlockState(next).get(net.minecraft.block.SlabBlock.TYPE) == net.minecraft.block.enums.SlabType.BOTTOM;
                boolean free = (heap || plane.getBlockState(next).getCollisionShape(plane, next).isEmpty()) && plane.getBlockState(next.up()).getCollisionShape(plane, next.up()).isEmpty()
                    && !plane.getBlockState(next.down()).getCollisionShape(plane, next.down()).isEmpty();
                boolean near = Math.abs(next.getX() - i.x()) <= reach && Math.abs(next.getZ() - i.z()) <= reach
                    || Math.abs(next.getX() - bank.getX()) <= 3 && Math.abs(next.getZ() - bank.getZ()) <= 3 || PlaneField.stream(next.getX(), next.getZ()) && next.getSquaredDistance(bank) < 70.0 * 70.0;
                if (free && near && seen.add(next)) {
                    queue.add(next);
                }
            }
        }
        int shut = 0;
        boolean drawn = false;
        if (Boolean.getBoolean("dreamrift.selftest.ground") && i.kind() == PlaneField.LIGHTHOUSE) {
            java.util.Map<String, Integer> other = new java.util.TreeMap<>();
            for (int dz = -22; dz <= 22; dz++) {
                for (int dx = -22; dx <= 22; dx++) {
                    BlockPos q = new BlockPos(i.x() + dx, com.windykindy49.dreamrift.plane.PlaneField.level(i.x() + dx, i.z() + dz), i.z() + dz);
                    if (!plane.getBlockState(q).isAir() && !PlaneField.stream(q.getX(), q.getZ()) && dx * dx + dz * dz > (i.radius() + 0.5) * (i.radius() + 0.5)) {
                        other.merge(net.minecraft.registry.Registries.BLOCK.getId(plane.getBlockState(q).getBlock()).getPath() + " under "
                            + net.minecraft.registry.Registries.BLOCK.getId(plane.getBlockState(q.up()).getBlock()).getPath(), 1, Integer::sum);
                    }
                }
            }
            Dreamrift.LOG.info("SELFTEST ground: by the lighthouse at " + i.x() + "," + i.z() + ": " + other + "; entities " + plane.getOtherEntities(null, new net.minecraft.util.math.Box(new BlockPos(i.x(), com.windykindy49.dreamrift.plane.PlaneField.level(i.x(), i.z()), i.z())).expand(22.0, 12.0, 22.0)).stream()
                .map(e -> net.minecraft.registry.Registries.ENTITY_TYPE.getId(e.getType()).getPath() + "@" + e.getBlockPos().toShortString()).toList());
        }
        for (BlockPos pos : BlockPos.iterate(i.x() - i.radius() - 1, com.windykindy49.dreamrift.plane.PlaneField.level(i) + 1, i.z() - i.radius() - 1, i.x() + i.radius() + 1, com.windykindy49.dreamrift.plane.PlaneField.level(i) + 1, i.z() + i.radius() + 1)) {
            boolean heap = plane.getBlockState(pos).isOf(ModBlocks.LOST_HEAP);
            boolean standable = (heap || plane.getBlockState(pos).getCollisionShape(plane, pos).isEmpty()) && plane.getBlockState(pos.up()).getCollisionShape(plane, pos.up()).isEmpty()
                && !plane.getBlockState(pos.down()).getCollisionShape(plane, pos.down()).isEmpty();
            // a stream that runs by without touching the place is no part of it: only the place's own ground is asked about, and whatever of a stream lies inside its rim
            // (the rim is no circle: where it draws in, another stream may come nearer the middle than the place is wide, with a gap between the two)
            boolean foreign = PlaneField.stream(pos.getX(), pos.getZ()) && !i.covers(pos.getX(), pos.getZ());
            // (a ledge by the wayside is not a spot of the place: it hangs on the stream, and what stands on it may leave a corner of it that is come to only aslant)
            if (standable && !foreign && !seen.contains(pos.toImmutable()) && !com.windykindy49.dreamrift.plane.Waysides.stands(pos.getX(), pos.getZ())) {
                shut++;
                // what stands round a spot that cannot be come to, so that the log tells why
                StringBuilder round = new StringBuilder();
                for (int dz = -2; dz <= 2; dz++) {
                    round.append(" /");
                    for (int dx = -2; dx <= 2; dx++) {
                        BlockPos q = pos.add(dx, 0, dz);
                        String id = net.minecraft.registry.Registries.BLOCK.getId(plane.getBlockState(q).getBlock()).getPath();
                        String under = net.minecraft.registry.Registries.BLOCK.getId(plane.getBlockState(q.down()).getBlock()).getPath();
                        round.append(' ').append(id.equals("air") ? (under.equals("air") ? "void" : seen.contains(q) ? "walk" : "AIR") : id);
                    }
                }
                if (!drawn) {
                    // and the whole of the place from above, once: # the place itself, ~ a stream, o another island, + ground that is none of these, . nothing; capitals where the walk came
                    drawn = true;
                    for (int dz = -22; dz <= 22; dz++) {
                        StringBuilder row = new StringBuilder();
                        for (int dx = -22; dx <= 22; dx++) {
                            BlockPos q = new BlockPos(i.x() + dx, com.windykindy49.dreamrift.plane.PlaneField.level(i.x() + dx, i.z() + dz) + 1, i.z() + dz);
                            boolean ground = !plane.getBlockState(q.down()).isAir();
                            boolean own = i.covers(q.getX(), q.getZ());
                            boolean other = false;
                            for (PlaneField.Island o : PlaneField.islands(q.getX() - 20, q.getZ() - 20, q.getX() + 20, q.getZ() + 20)) {
                                double ox = q.getX() - o.x(), oz = q.getZ() - o.z();
                                other |= (o.x() != i.x() || o.z() != i.z()) && ox * ox + oz * oz <= (o.radius() + 0.5) * (o.radius() + 0.5);
                            }
                            char c = !ground ? '.' : own ? '#' : PlaneField.stream(q.getX(), q.getZ()) ? '~' : other ? 'o' : '+';
                            row.append(seen.contains(q) ? (c == '#' ? 'H' : c == '~' ? 'S' : c == 'o' ? 'O' : 'P') : c);
                        }
                        Dreamrift.LOG.info("SELFTEST map: " + row);
                    }
                    // what the ground that is neither place nor stream is made of, and what stands on it
                    java.util.Map<String, Integer> made = new java.util.TreeMap<>();
                    for (int dz = -22; dz <= 22; dz++) {
                        for (int dx = -22; dx <= 22; dx++) {
                            BlockPos q = new BlockPos(i.x() + dx, com.windykindy49.dreamrift.plane.PlaneField.level(i.x() + dx, i.z() + dz), i.z() + dz);
                            if (!plane.getBlockState(q).isAir() && !PlaneField.stream(q.getX(), q.getZ()) && dx * dx + dz * dz > (i.radius() + 0.5) * (i.radius() + 0.5)) {
                                made.merge(net.minecraft.registry.Registries.BLOCK.getId(plane.getBlockState(q).getBlock()).getPath() + " under "
                                    + net.minecraft.registry.Registries.BLOCK.getId(plane.getBlockState(q.up()).getBlock()).getPath(), 1, Integer::sum);
                            }
                        }
                    }
                    Dreamrift.LOG.info("SELFTEST map: other ground " + made + "; entities " + plane.getOtherEntities(null, new net.minecraft.util.math.Box(new BlockPos(i.x(), com.windykindy49.dreamrift.plane.PlaneField.level(i.x(), i.z()), i.z())).expand(22.0, 12.0, 22.0)).stream()
                        .map(e -> net.minecraft.registry.Registries.ENTITY_TYPE.getId(e.getType()).getPath() + "@" + e.getBlockPos().toShortString()).toList());
                }
                Dreamrift.LOG.info("SELFTEST note: a spot shut off at " + pos.toShortString() + " on the place at " + i.x() + "," + i.z() + " kind " + i.kind() + " r " + i.radius() + ", bank "
                    + bank.toShortString() + ":" + round);
            }
        }
        return shut;
    }

    private static void stand(double x, double z) {
        p.teleport(plane, x, com.windykindy49.dreamrift.plane.PlaneField.level(net.minecraft.util.math.MathHelper.floor(x), net.minecraft.util.math.MathHelper.floor(z)) + 1.0, z, 0.0F, 0.0F);
        p.setOnGround(true);
    }

    private static int dreamsNear(BlockPos pos, double reach) {
        int n = 0;
        for (ItemEntity e : plane.getEntitiesByClass(ItemEntity.class, new Box(pos).expand(reach), e -> e.getStack().isOf(ModItems.DREAM))) {
            n += e.getStack().getCount();
        }
        return n;
    }

    private static int charted(Dreamer d) {
        int n = 0;
        for (NbtElement e : PlaneThings.Waypost.known(d)) {
            n += ((NbtCompound)e).getString("name").startsWith("@") ? 1 : 0;
        }
        return n;
    }

    static void script(MinecraftServer server) {
        final NbtList[] put = new NbtList[1];
        after(5, () -> {
            p = DevSelfTest.p;
            ow = DevSelfTest.ow;
            Y = DevSelfTest.Y;
            level = PlaneField.LEVEL;
            plane = Plane.world(server);
            dreams = DreamWorld.world(server);
            if (SleepManager.isAsleep(p)) {
                SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            p.removeStatusEffect(ModEffects.WEARINESS);
            p.clearStatusEffects();
            DevSelfTest.day();
            Rules.set(Rules.Mode.WAR);
            Nights.forced = 0;
            Fair.forced = 0;
            SandmanShop.fixed = null;
            d().badDream = false;
            d().nightmare = "";
            d().memory = new NbtCompound();
            d().diary.clear();
            d().earned.clear();
            d().counters.keySet().removeIf(k -> k.startsWith("sandman") || List.of("lighthouses_lit", "rooms_read", "gardens_picked", "lost_reclaimed", "stars_seen", "lakes_looked").contains(k));
            d().known.removeIf(k -> k.startsWith("read.") || k.startsWith("lit."));
            for (String e : List.of("backwater", "lighthouse", "shoal", "lost_trader", "reading_room", "mirror_lake", "starfall", "full_moon", "new_moon", "migration", "dream_storm", "gathering")) {
                d().known.remove("entry." + e);
            }
            DreamerState.of(server).lostDreams = 0;
            put[0] = p.getInventory().writeNbt(new NbtList());
            p.getInventory().clear();
            p.teleport(ow, DevSelfTest.home.getX() + 0.5, Y, DevSelfTest.home.getZ() + 0.5, 0.0F, 0.0F);
            q = DevSelfTest.fake(server, "Keeper");
            DreamerState.of(q).awakened = true;
            q.teleport(ow, DevSelfTest.home.getX() + 2.5, Y, DevSelfTest.home.getZ() + 0.5, 0.0F, 0.0F);

            // ---- what is written down
            check("the book has pages for the places and the nights", Sonnik.ENTRIES.containsAll(List.of("backwater", "lighthouse", "shoal", "lost_trader", "reading_room", "mirror_lake", "starfall",
                "full_moon", "new_moon", "migration", "dream_storm", "gathering")));
            check("what stands at the places of the plane cannot be dug out", List.of(ModBlocks.LIGHTHOUSE_HEARTH, ModBlocks.LIGHTHOUSE_LAMP, ModBlocks.WHISPERING_SHELF, ModBlocks.MIRROR_WATER, ModBlocks.LOST_HEAP)
                .stream().allMatch(b -> b.getHardness() < 0.0F));
            check("what a heap of the lost holds is written down", server.getLootManager().getLootTable(Dreamrift.id("gameplay/lost_heap")) != LootTable.EMPTY);

            // ---- the lie of the places
            int[] kinds = new int[16];
            boolean zones = true;
            for (PlaneField.Island i : PlaneField.islands(-3200, -3200, 3200, 3200)) {
                kinds[i.kind()]++;
                zones &= (i.kind() != PlaneField.LIGHTHOUSE && i.kind() != PlaneField.READING) || i.zone() >= 1;
                zones &= i.kind() != PlaneField.SHOAL || i.zone() == 0;
            }
            Dreamrift.LOG.info("SELFTEST note: islands by kind " + java.util.Arrays.toString(kinds));
            check("lighthouses and reading rooms stand from the middle reaches up, shoals of the lost in the lower reaches, mirror lakes anywhere", zones && kinds[PlaneField.LIGHTHOUSE] > 3
                && kinds[PlaneField.READING] > 3 && kinds[PlaneField.LAKE] >= 2 && kinds[PlaneField.SHOAL] >= 2);
            List<PlaneField.Backwater> pools = PlaneField.backwaters(-3200, -3200, 3200, 3200);
            boolean lie = true, still = true;
            for (PlaneField.Backwater b : pools) {
                if (!(PlaneField.zone(b.x(), b.z()) <= 1 && (double)b.x() * b.x() + (double)b.z() * b.z() >= 150.0 * 150.0 && PlaneField.stream(b.x(), b.z()) && b.radius() >= 8 && b.radius() <= 11)) {
                    Dreamrift.LOG.error("SELFTEST note: backwater out of place: " + b + " zone " + PlaneField.zone(b.x(), b.z()) + " stream " + PlaneField.stream(b.x(), b.z()));
                }
                lie &= PlaneField.zone(b.x(), b.z()) <= 1 && (double)b.x() * b.x() + (double)b.z() * b.z() >= 150.0 * 150.0 && PlaneField.stream(b.x(), b.z()) && b.radius() >= 8 && b.radius() <= 11;
                still &= PlaneField.flow(b.x() + 0.5, b.z() + 0.5).lengthSquared() == 0.0 && PlaneField.stream(b.x() + b.radius() - 1, b.z()) && PlaneField.stream(b.x(), b.z() - b.radius() + 1);
            }
            Dreamrift.LOG.info("SELFTEST note: backwaters " + pools.size());
            check("quiet backwaters lie on streams of the lower and middle reaches, away from where all streams meet", pools.size() >= 6 && lie);
            check("in a backwater the stream spreads wide and stands still", still);
            int courses = 0, clear = 0;
            for (int x = -1500; x <= 1500; x += 250) {
                for (int z = -1500; z <= 1500; z += 250) {
                    for (Rapids.Course c : Rapids.near(x, z)) {
                        courses++;
                        boolean ok = true;
                        for (int i = 0; i < c.length(); i += 2) {
                            ok &= PlaneField.backwaterNear(c.at(i).x, c.at(i).z, 2.0) == null;
                        }
                        clear += ok ? 1 : 0;
                    }
                }
            }
            Dreamrift.LOG.info("SELFTEST note: rapids courses looked at " + courses);
            check("no rapids run through a backwater: there is no current there to ride", courses > 10 && clear == courses);
            int[] tonight = SandmanShop.tonightKinds(p), theirs = SandmanShop.tonightKinds(q);
            check("three of the Sandman's five kinds of order are asked each night", tonight.length == 3 && tonight[0] < tonight[1] && tonight[1] < tonight[2] && tonight[2] < SandmanShop.KINDS
                && theirs.length == 3 && SandmanShop.KINDS == 5);
            pool = null;
            double least = Double.MAX_VALUE;
            for (PlaneField.Backwater b : pools) {
                double far = (double)b.x() * b.x() + (double)b.z() * b.z();
                // (a backwater on a stream that lies adrift cannot be walked to; what is tried here is tried on one that can)
                if (far < least && (Boolean.getBoolean("dreamrift.test.adriftpool") || !PlaneField.adrift(b.x(), b.z()))) {
                    least = far;
                    pool = b;
                }
            }
            boolean some = false, none = false;
            for (long night = 0; night < 40 && pool != null; night++) {
                some |= PlaneLife.sandmanComes(pool, night);
                none |= !PlaneLife.sandmanComes(pool, night);
            }
            check("the Sandman comes to a backwater on some nights and not on others", some && none);

            flowers = DevSelfTest.home.add(9, 0, 9);
            // (what is tried from here on is tried on calm nights: a chance nightmare lets no one out onto the plane)
            com.windykindy49.dreamrift.core.Nightmares.quiet = true;
        });
        after(45, () -> {
            // ---- moths of a starfall, in the waking world
            for (BlockPos f : BlockPos.iterate(flowers.add(-6, 0, -6), flowers.add(6, 0, 6))) {
                if (ow.getBlockState(f).isAir() && ow.getBlockState(f.down()).isSolidBlock(ow, f.down())) {
                    ow.setBlockState(f, Blocks.POPPY.getDefaultState());
                }
            }
            ow.getEntitiesByClass(DreamMothEntity.class, new Box(flowers).expand(64.0), e -> true).forEach(e -> e.discard());
            for (int n = 0; n < 12; n++) {
                NightSpawns.moths(ow, flowers);
            }
            plainMoths = ow.getEntitiesByClass(DreamMothEntity.class, new Box(flowers).expand(48.0, 24.0, 48.0), e -> e.isAlive()).size();
            Nights.forced = Nights.STARFALL;
        });
        after(45, () -> {
            int before = plainMoths;
            for (int n = 0; n < 12; n++) {
                NightSpawns.moths(ow, flowers);
            }
            int starry = ow.getEntitiesByClass(DreamMothEntity.class, new Box(flowers).expand(48.0, 24.0, 48.0), e -> e.isAlive()).size();
            Dreamrift.LOG.info("SELFTEST note: moths " + before + " on a plain night, " + starry + " in a starfall");
            check("moths come to flowers, and on a night of falling stars twice as many", before >= 3 && before <= NightSpawns.MOTHS_NEAR + 1 && starry > NightSpawns.MOTHS_NEAR + 1
                && starry <= NightSpawns.MOTHS_NEAR * 2 + 1 && Nights.is(server, Nights.STARFALL));
            ow.getEntitiesByClass(DreamMothEntity.class, new Box(flowers).expand(64.0), e -> true).forEach(e -> e.discard());
            for (BlockPos f : BlockPos.iterate(flowers.add(-6, 0, -6), flowers.add(6, 0, 6))) {
                if (ow.getBlockState(f).isOf(Blocks.POPPY)) {
                    ow.setBlockState(f, Blocks.AIR.getDefaultState());
                }
            }
            Nights.forced = 0;
            SleepManager.fallAsleep(p, false);
        });
        after(10, () -> {
            BlockPos o = DreamWorld.origin(d().plot);
            check("on a plain night nothing is sewn into the dream", SleepManager.isAsleep(p) && !d().memory.contains("sewn"));
            p.teleport(dreams, o.getX() + 0.5 + DreamWorld.EDGE - 3.0, o.getY() + 2.0, o.getZ() + 0.5, 0.0F, 0.0F);
            p.getInventory().insertStack(new ItemStack(ModItems.DREAM, Plane.BREACH_DREAMS));
            Plane.breach(p);
        });
        after(130, () -> {
            onPlane = Plane.is(p.getWorld());
            check("the dreamer is out on the plane", onPlane);
            if (!onPlane) {
                return;
            }
            DevSelfTest.clear(ModItems.DREAM);
            // ---- the shoal of the lost
            shoal = nearest(PlaneField.SHOAL, 1000);
            check("there is a shoal of the lost in the lower reaches", shoal != null);
            if (shoal == null) {
                onPlane = false;
                return;
            }
            force(plane, shoal.x(), shoal.z(), 2);
            stand(shoal.x() + 0.5, shoal.z() + 1.5);
        });
        after(5, () -> {
            if (!onPlane) {
                return;
            }
            int heaps = count(shoal, s -> s.isOf(ModBlocks.LOST_HEAP), 1, 1);
            Dreamrift.LOG.info("SELFTEST note: shoal at " + shoal.x() + "," + shoal.z() + " r " + shoal.radius() + " heaps " + heaps);
            check("a shoal is a pale beach with heaps of what others let fall", heaps >= 3 && count(shoal, s -> s.isOf(Blocks.SMOOTH_SANDSTONE), 0, 0) > 40);
            check("the shoal can be walked onto from its stream, and about among the heaps: no spot of it is shut off", walk(shoal, 0, 0) && shutOff(shoal) == 0);
            heap = null;
            for (BlockPos pos : BlockPos.iterate(shoal.x() - 10, com.windykindy49.dreamrift.plane.PlaneField.level(shoal) + 1, shoal.z() - 10, shoal.x() + 10, com.windykindy49.dreamrift.plane.PlaneField.level(shoal) + 1, shoal.z() + 10)) {
                if (plane.getBlockState(pos).isOf(ModBlocks.LOST_HEAP)) {
                    heap = pos.toImmutable();
                    break;
                }
            }
            if (heap != null) {
                List<ItemStack> got = PlanePlaces.rummage(p, heap, plane.getBlockState(heap));
                BlockState after = plane.getBlockState(heap);
                List<ItemStack> again = PlanePlaces.rummage(p, heap, after);
                Dreamrift.LOG.info("SELFTEST note: heap at " + heap + " gave " + got + " then " + again + ", is " + after + ", lying by it "
                    + plane.getEntitiesByClass(ItemEntity.class, new Box(heap).expand(1.5), e -> true).size());
                check("a heap gone through gives what it held, and then nothing", !got.isEmpty() && !after.get(PlaceBlocks.LostHeap.FULL) && again.isEmpty() && Sonnik.knows(d(), "shoal")
                    && !plane.getEntitiesByClass(ItemEntity.class, new Box(heap).expand(1.5), e -> true).isEmpty());
                for (int n = 0; n < 600 && !plane.getBlockState(heap).get(PlaceBlocks.LostHeap.FULL); n++) {
                    plane.getBlockState(heap).randomTick(plane, heap, plane.random);
                }
                check("in time the stream fills the heap again", plane.getBlockState(heap).get(PlaceBlocks.LostHeap.FULL));
                plane.getEntitiesByClass(ItemEntity.class, new Box(heap).expand(3.0), e -> true).forEach(e -> e.discard());
            }
            // a thing and some dreams go over the edge
            ItemStack pick = new ItemStack(Items.DIAMOND_PICKAXE);
            pick.setCustomName(Text.literal("Old Faithful"));
            ItemEntity thing = new ItemEntity(plane, shoal.x() + 0.5, PlaneField.fallBelow(shoal.x(), shoal.z()) - 8.0, shoal.z() + 0.5, pick, 0.0, 0.0, 0.0);
            thing.setNoGravity(true);
            thing.setThrower(p.getUuid());
            plane.spawnEntity(thing);
            ItemEntity few = new ItemEntity(plane, shoal.x() + 1.5, PlaneField.fallBelow(shoal.x(), shoal.z()) - 8.0, shoal.z() + 0.5, new ItemStack(ModItems.DREAM, 6), 0.0, 0.0, 0.0);
            few.setNoGravity(true);
            plane.spawnEntity(few);
        });
        after(50, () -> {
            if (!onPlane) {
                return;
            }
            BlockPos middle = new BlockPos(shoal.x(), com.windykindy49.dreamrift.plane.PlaneField.level(shoal.x(), shoal.z()) + 1, shoal.z());
            List<SandmanEntity> traders = plane.getEntitiesByClass(SandmanEntity.class, new Box(middle).expand(16.0), SandmanEntity::tradesLost);
            check("the trader of the lost stands on the shoal, and is called so", traders.size() == 1 && traders.get(0).getName().getContent() instanceof TranslatableTextContent t
                && t.getKey().equals("entity.dreamrift.lost_trader") && traders.get(0).getBlockPos().getSquaredDistance(middle) <= 9.0);
            List<ItemStack> mine = PlanePlaces.lostOf(d());
            DreamerState state = DreamerState.of(server);
            // some of what washed down may have been laid on the shoal already; and some on another shoal, if one lies near enough to the walker: they wash up on whichever
            java.util.Set<ItemEntity> ashore = new java.util.HashSet<>(plane.getEntitiesByClass(ItemEntity.class, new Box(middle).expand(14.0), e -> e.getStack().isOf(ModItems.DREAM)));
            for (PlaneField.Island other : PlaneField.islands(p.getBlockX() - 90, p.getBlockZ() - 90, p.getBlockX() + 90, p.getBlockZ() + 90)) {
                if (other.kind() == PlaneField.SHOAL) {
                    ashore.addAll(plane.getEntitiesByClass(ItemEntity.class, new Box(new BlockPos(other.x(), PlaneField.level(other) + 1, other.z())).expand(14.0), e -> e.getStack().isOf(ModItems.DREAM)));
                }
            }
            int washed = state.lostDreams + ashore.stream().mapToInt(e -> e.getStack().getCount()).sum();
            TradeOfferList offers = PlanePlaces.lostOffers(p);
            Dreamrift.LOG.info("SELFTEST note: lost things " + mine + " washed " + washed + " offers " + offers.size() + (offers.isEmpty() ? "" : " for " + offers.get(0).getOriginalFirstBuyItem())
                + "; still to wash up " + state.lostDreams + ", the dreamer at " + p.getPos() + " holds " + p.getInventory().count(ModItems.DREAM) + " dreams, the shoal at " + middle + " r " + shoal.radius()
                + ", dreams lying within forty blocks: " + plane.getEntitiesByClass(ItemEntity.class, new Box(middle).expand(40.0, 60.0, 40.0), e -> e.getStack().isOf(ModItems.DREAM)).stream()
                    .map(e -> e.getStack().getCount() + " at " + e.getBlockPos() + (PlaneField.stream(e.getBlockX(), e.getBlockZ()) ? " on a stream" : "")).toList());
            check("what falls off the plane is not gone: a thing goes to the trader in the name of whoever let it fall, dreams wash down to the shoals",
                mine.size() == 1 && mine.get(0).isOf(Items.DIAMOND_PICKAXE) && mine.get(0).hasCustomName() && washed == 6
                && plane.getEntitiesByClass(ItemEntity.class, new Box(middle).expand(12.0, 80.0, 12.0), e -> e.getY() < PlaneField.fallBelow(e.getBlockX(), e.getBlockZ())).isEmpty());
            check("he sells each their own back and shows it to no one else; a thing that was worked on costs more", offers.size() == 1 && offers.get(0).getSellItem().isOf(Items.DIAMOND_PICKAXE)
                && offers.get(0).getOriginalFirstBuyItem().isOf(ModItems.DREAM) && offers.get(0).getOriginalFirstBuyItem().getCount() == PlanePlaces.price(new ItemStack(Items.DIAMOND_PICKAXE)) + 2
                && PlanePlaces.lostOffers(q).isEmpty() && Sonnik.knows(d(), "lost_trader"));
            if (traders.size() == 1 && offers.size() == 1) {
                SandmanEntity trader = traders.get(0);
                trader.interactMob(p, Hand.MAIN_HAND);
                boolean shown = trader.getCustomer() == p && trader.getOffers().size() == 1;
                trader.trade(trader.getOffers().get(0));
                trader.setCustomer(null);
                check("bought back, the thing is his no longer", shown && PlanePlaces.lostOf(d()).isEmpty() && d().count("lost_reclaimed") == 1);
                trader.interactMob(q, Hand.MAIN_HAND);
                check("he has nothing for one who has lost nothing", trader.getCustomer() == null);
            }
            plane.getEntitiesByClass(ItemEntity.class, new Box(middle).expand(14.0), e -> true).forEach(e -> e.discard());
            state.lostDreams = 6;
            int laid = 0;
            for (int n = 0; n < 40 && laid == 0; n++) {
                laid = PlanePlaces.strew(plane, shoal);
            }
            check("the dreams that washed down lie on the shoal for whoever comes first", laid >= 2 && state.lostDreams == 6 - laid && dreamsNear(middle, 12.0) == laid);
            plane.getEntitiesByClass(ItemEntity.class, new Box(middle).expand(14.0), e -> true).forEach(e -> e.discard());
            state.lostDreams = 0;
            unforce(plane, shoal.x(), shoal.z(), 2);

            // ---- the mirror lake
            lake = nearest(PlaneField.LAKE, 3200);
            check("there is a mirror lake", lake != null);
            if (lake == null) {
                return;
            }
            force(plane, lake.x(), lake.z(), 2);
            stand(lake.x() + 0.5, lake.z() + 0.5);
            int water = count(lake, s -> s.isOf(ModBlocks.MIRROR_WATER), 0, 0);
            BlockPos surface = new BlockPos(lake.x(), com.windykindy49.dreamrift.plane.PlaneField.level(lake.x(), lake.z()), lake.z());
            Dreamrift.LOG.info("SELFTEST note: lake at " + lake.x() + "," + lake.z() + " water " + water);
            check("a mirror lake is still water set into an island, with sleep grass on its banks", water >= 25 && plane.getBlockState(surface).isOf(ModBlocks.MIRROR_WATER)
                && count(lake, s -> s.isOf(ModBlocks.SLEEP_GRASS), 1, 1) >= 3);
            check("the water bears whoever steps on it: the lake can be walked onto and across", !plane.getBlockState(surface).getCollisionShape(plane, surface).isEmpty() && walk(lake, 0, 0)
                && walk(lake, 2, 0) && shutOff(lake) == 0);
            boolean looks = PlanePlaces.lookDown(p, surface);
            check("whoever looks into it sees the waking world under the island, from a height", looks && Gaze.looking(p) && d().count("lakes_looked") == 1 && Sonnik.knows(d(), "mirror_lake")
                && !PlanePlaces.lookDown(p, surface));
            Gaze.end(p);
        });
        after(10, () -> {
            if (!onPlane || lake == null) {
                return;
            }
            check("and is back on the bank after", Plane.is(p.getWorld()) && !Gaze.looking(p) && SleepManager.isAsleep(p));
            unforce(plane, lake.x(), lake.z(), 2);

            // ---- the lighthouse
            lighthouse = nearest(PlaneField.LIGHTHOUSE, 2600);
            check("there is a lighthouse in the middle reaches", lighthouse != null);
            if (lighthouse == null) {
                return;
            }
            force(plane, lighthouse.x(), lighthouse.z(), 2);
            stand(lighthouse.x() + 0.5, lighthouse.z() + 3.5);
            BlockPos hearth = new BlockPos(lighthouse.x(), com.windykindy49.dreamrift.plane.PlaneField.level(lighthouse.x(), lighthouse.z() + 1) + 1, lighthouse.z() + 1), lamp = new BlockPos(lighthouse.x(), com.windykindy49.dreamrift.plane.PlaneField.level(lighthouse.x(), lighthouse.z()) + 10, lighthouse.z());
            Dreamrift.LOG.info("SELFTEST note: lighthouse at " + lighthouse.x() + "," + lighthouse.z() + " r " + lighthouse.radius());
            // the tower: stone at its foot to either side of the door, a roof of green copper over the lamp
            boolean tower = plane.getBlockState(hearth.add(-1, 0, 2)).isOf(ModBlocks.DREAMSTONE) || plane.getBlockState(hearth.add(-1, 0, 0)).isOf(ModBlocks.DREAMSTONE);
            boolean roof = false;
            for (int up = 1; up <= 5; up++) {
                roof |= plane.getBlockState(lamp.up(up)).isOf(net.minecraft.block.Blocks.OXIDIZED_CUT_COPPER) || plane.getBlockState(lamp.up(up)).isOf(net.minecraft.block.Blocks.OXIDIZED_CUT_COPPER_SLAB);
            }
            Dreamrift.LOG.info("SELFTEST note: lighthouse tower " + tower + " roof " + roof + " round " + com.windykindy49.dreamrift.plane.PlaneChunkGenerator.roomy(lighthouse, 3));
            check("a lighthouse is a dark tower with a hearth at its foot and a lamp at its head", plane.getBlockState(hearth).isOf(ModBlocks.LIGHTHOUSE_HEARTH) && !plane.getBlockState(hearth).get(PlaceBlocks.LIT)
                && plane.getBlockState(lamp).isOf(ModBlocks.LIGHTHOUSE_LAMP) && !plane.getBlockState(lamp).get(PlaceBlocks.LIT) && plane.getBlockEntity(lamp) instanceof PlaceBlocks.LampEntity
                && tower && roof && lamp.equals(PlanePlaces.lampOver(plane, hearth)) && plane.getLuminance(lamp) == 0);
            check("the island of a lighthouse can be walked onto and round the tower to the hearth", walk(lighthouse, 0, 2) && walk(lighthouse, 0, -2) && walk(lighthouse, 2, 0) && walk(lighthouse, -2, 0)
                && shutOff(lighthouse) == 0);
            check("the hearth wants eight dreams", !PlanePlaces.light(p, hearth) && !PlanePlaces.lit(plane, hearth));
            p.getInventory().insertStack(new ItemStack(ModItems.DREAM, PlanePlaces.LIGHT_COST + 1));
            SandmanShop.fixed = new int[]{SandmanShop.GUIDE, SandmanShop.HUNT, SandmanShop.LIGHTHOUSE};
            d().counters.keySet().removeIf(k -> k.startsWith("sandman"));
            boolean undone = SandmanShop.board(p) == 0 && !SandmanShop.isDone(p, SandmanShop.LIGHTHOUSE);
            boolean lit = PlanePlaces.light(p, hearth);
            check("eight dreams in the hearth light the lamp, for all to see from afar", lit && countItem(ModItems.DREAM) == 1 && plane.getBlockState(hearth).get(PlaceBlocks.LIT)
                && plane.getBlockState(lamp).get(PlaceBlocks.LIT) && plane.getBlockState(lamp).getLuminance() == 15 && plane.getBlockTickScheduler().isQueued(hearth, ModBlocks.LIGHTHOUSE_HEARTH));
            int places = charted(d());
            boolean near = true;
            for (NbtElement e : PlaneThings.Waypost.known(d())) {
                near &= BlockPos.fromLong(((NbtCompound)e).getLong("pos")).getSquaredDistance(hearth) <= (PlanePlaces.CHARTS + 2.0) * (PlanePlaces.CHARTS + 2.0);
            }
            Dreamrift.LOG.info("SELFTEST note: the lighthouse charted " + places + ": " + PlaneThings.Waypost.known(d()));
            Dreamrift.LOG.info("SELFTEST note: lit: near " + near + ", lit count " + d().count("lighthouses_lit") + ", inspired " + d().earned.contains(Gifts.INSPIRATION) + ", zone known "
                + d().known.contains("lit.zone" + PlaneField.zone(hearth.getX(), hearth.getZ())) + ", book " + Sonnik.knows(d(), "lighthouse") + ", earned " + d().earned);
            check("it writes the places about it onto the moon compass of whoever lit it, and they wake inspired", places >= 1 && near && d().count("lighthouses_lit") == 1
                && d().earned.contains(Gifts.INSPIRATION) && d().known.contains("lit.zone" + PlaneField.zone(hearth.getX(), hearth.getZ())) && Sonnik.knows(d(), "lighthouse"));
            check("a lighthouse that burns takes no more", !PlanePlaces.light(p, hearth) && countItem(ModItems.DREAM) == 1);
            DevSelfTest.clear(ModItems.DREAM);
            check("lighting one is an order of the Sandman's done", undone && SandmanShop.board(p) == 1 && SandmanShop.isDone(p, SandmanShop.LIGHTHOUSE) && countItem(ModItems.WAYPOST) == 1
                && countItem(ModItems.DREAM) == 12);
            SandmanShop.fixed = null;
            // the compass turns to what was charted, and does not let go of it for want of a waypost there
            ItemStack compass = new ItemStack(ModItems.MOON_COMPASS);
            DevSelfTest.hold(compass);
            p.setSneaking(true);
            compass.use(plane, p, Hand.MAIN_HAND);
            p.setSneaking(false);
            int slot = (20 - p.age % 20) % 20;
            compass.inventoryTick(plane, p, slot, true);
            NbtCompound first = PlaneThings.Waypost.known(d()).getCompound(0);
            check("the moon compass leads to a charted place as to a waypost", compass.hasNbt() && compass.getNbt().getInt("Post") == 1 && compass.getNbt().getString("PostName").startsWith("@")
                && compass.getNbt().getInt("What") == 3 && BlockPos.fromLong(first.getLong("pos")).equals(DreamItems.MoonCompass.target(compass)) && charted(d()) == places
                && PlanePlaces.nameOf(first.getString("name")).getContent() instanceof TranslatableTextContent);
            DevSelfTest.hold(ItemStack.EMPTY);
            PlanePlaces.goOut(plane, hearth);
            check("after three days it goes out", !plane.getBlockState(hearth).get(PlaceBlocks.LIT) && !plane.getBlockState(lamp).get(PlaceBlocks.LIT) && PlanePlaces.BURNS == 72000);
            p.getInventory().clear();
            unforce(plane, lighthouse.x(), lighthouse.z(), 2);

            // ---- the reading room
            reading = nearest(PlaneField.READING, 2600);
            check("there is a reading room in the middle reaches", reading != null);
            if (reading == null) {
                return;
            }
            force(plane, reading.x(), reading.z(), 2);
            stand(reading.x() + 0.5, reading.z() + 1.5);
            BlockPos shelf = new BlockPos(reading.x(), com.windykindy49.dreamrift.plane.PlaneField.level(reading.x(), reading.z()) + 1, reading.z());
            int shelves = count(reading, s -> s.isOf(Blocks.BOOKSHELF), 1, 2);
            Dreamrift.LOG.info("SELFTEST note: reading room at " + reading.x() + "," + reading.z() + " shelves " + shelves);
            check("a reading room is shelves standing in the open on a floor of sleep wood, and one of them whispers", plane.getBlockState(shelf).isOf(ModBlocks.WHISPERING_SHELF) && shelves >= 1
                && plane.getBlockState(shelf.down().north()).isOf(ModBlocks.SLEEP_PLANKS));
            check("every aisle of it can be walked into from the stream: no row of shelves shuts any of it off", walk(reading, 0, 1) && walk(reading, 0, -1) && shutOff(reading) == 0);
            int known = d().known.size();
            String learnt = PlanePlaces.read(p, shelf);
            check("the shelf writes a page the dreamer did not have into their book", learnt != null && !learnt.isEmpty() && Sonnik.knows(d(), learnt) && Sonnik.knows(d(), "reading_room")
                && d().count("rooms_read") == 1 && d().known.size() >= known + 2);
            int after = d().known.size();
            check("each room speaks to each dreamer once", PlanePlaces.read(p, shelf) == null && d().known.size() == after);
            Dreamer dq = DreamerState.of(q);
            Sonnik.ENTRIES.forEach(e -> dq.known.add("entry." + e));
            String full = PlanePlaces.read(q, shelf);
            check("to one whose book is full it gives a loose page to carry to another", "".equals(full) && q.getInventory().count(ModItems.SONNIK_PAGE) == 1);
            unforce(plane, reading.x(), reading.z(), 2);

            // ---- every one of a number of places of each kind, further out, is walked to
            int walked = 0, tried = 0;
            for (int kind : new int[]{PlaneField.LIGHTHOUSE, PlaneField.READING, PlaneField.LAKE, PlaneField.SHOAL}) {
                List<PlaneField.Island> all = new ArrayList<>();
                for (PlaneField.Island i : PlaneField.islands(-2600, -2600, 2600, 2600)) {
                    if (i.kind() == kind && PlanePlaces.stands(i)) {
                        all.add(i);
                    }
                }
                all.sort(java.util.Comparator.comparingDouble(i -> (double)i.x() * i.x() + (double)i.z() * i.z()));
                for (PlaneField.Island i : all.subList(0, Math.min(kind == PlaneField.READING ? 12 : 6, all.size()))) {
                    force(plane, i.x(), i.z(), 2);
                    int shut = shutOff(i);
                    boolean ok = shut == 0 && (kind == PlaneField.LIGHTHOUSE ? walk(i, 0, 2) && walk(i, 0, -2) && plane.getBlockState(new BlockPos(i.x(), com.windykindy49.dreamrift.plane.PlaneField.level(i.x(), i.z() + 1) + 1, i.z() + 1)).isOf(ModBlocks.LIGHTHOUSE_HEARTH)
                        : kind == PlaneField.READING ? walk(i, 0, 1) && walk(i, 0, -1) && plane.getBlockState(new BlockPos(i.x(), com.windykindy49.dreamrift.plane.PlaneField.level(i.x(), i.z()) + 1, i.z())).isOf(ModBlocks.WHISPERING_SHELF)
                        : kind == PlaneField.LAKE ? walk(i, 0, 0) && plane.getBlockState(new BlockPos(i.x(), com.windykindy49.dreamrift.plane.PlaneField.level(i.x(), i.z()), i.z())).isOf(ModBlocks.MIRROR_WATER) : walk(i, 0, 0));
                    shutOffTotal += shut;
                    if (!ok) {
                        Dreamrift.LOG.error("SELFTEST note: the place of kind " + kind + " at " + i.x() + "," + i.z() + " r " + i.radius() + " cannot be walked onto");
                    }
                    tried++;
                    walked += ok ? 1 : 0;
                    unforce(plane, i.x(), i.z(), 2);
                }
            }
            Dreamrift.LOG.info("SELFTEST note: places walked onto " + walked + " of " + tried + ", spots on them that cannot be reached " + shutOffTotal);
            check("more places of each kind, further out, stand whole and can be walked onto from their streams", tried >= 10 && walked == tried);

            // ---- the quiet backwater
            force(plane, pool.x(), pool.z(), 3);
            int glaze = 0, posts = 0, inChannel = 0;
            for (BlockPos pos : BlockPos.iterate(pool.x() - 12, com.windykindy49.dreamrift.plane.PlaneField.level(pool), pool.z() - 12, pool.x() + 12, com.windykindy49.dreamrift.plane.PlaneField.level(pool), pool.z() + 12)) {
                if (pool.covers(pos.getX() + 0.5, pos.getZ() + 0.5)) {
                    glaze += plane.getBlockState(pos).isOf(ModBlocks.DREAM_GLAZE) ? 1 : 0;
                    if (plane.getBlockState(pos.up(2)).isOf(ModBlocks.MOON_GLASS) && (plane.getBlockState(pos.up()).isOf(ModBlocks.DREAMSTONE) || plane.getBlockState(pos.up()).isOf(Blocks.CHISELED_QUARTZ_BLOCK))) {
                        posts++;
                        inChannel += PlaneField.channel(pos.getX(), pos.getZ(), 1.0) ? 1 : 0;
                    }
                }
            }
            double area = Math.PI * pool.radius() * pool.radius();
            Dreamrift.LOG.info("SELFTEST note: backwater at " + pool.x() + "," + pool.z() + " r " + pool.radius() + " glaze " + glaze + " of " + (int)area + " posts " + posts);
            int ringed = 0, bare = 0, planned = 0;
            for (PlaneField.Backwater b : PlaneField.backwaters(-3200, -3200, 3200, 3200)) {
                long h = PlaneField.hash(PlaneField.salt + 613, b.x(), b.z());
                double turn = (h >>> 8 & 255) / 255.0 * Math.PI / 5.0;
                int stand = 0;
                for (int n = 0; n < 10; n++) {
                    double a = turn + n * Math.PI / 5.0;
                    int x = b.x() + (int)Math.round(Math.cos(a) * (b.radius() - 1.5)), z = b.z() + (int)Math.round(Math.sin(a) * (b.radius() - 1.5));
                    stand += b.covers(x + 0.5, z + 0.5) && !PlaneField.channel(x, z, 1.5) ? 1 : 0;
                }
                planned = b == pool ? stand : planned;
                ringed += stand >= 2 ? 1 : 0;
                bare += stand == 0 ? 1 : 0;
            }
            Dreamrift.LOG.info("SELFTEST note: backwaters with two posts or more " + ringed + ", with none " + bare);
            check("a backwater is a wide round of still water ringed with posts of moon glass, none of them in the way of the stream", glaze >= area * 0.9 && posts <= planned
                && posts >= Math.min(1, planned) && inChannel == 0 && ringed >= PlaneField.backwaters(-3200, -3200, 3200, 3200).size() * 3 / 4);
            // a spot on the stream beyond the still water
            outside = null;
            for (int r = pool.radius() + 8; r <= pool.radius() + 13 && outside == null; r++) {
                for (int a = 0; a < 72 && outside == null; a++) {
                    int x = pool.x() + (int)Math.round(Math.cos(a * Math.PI / 36.0) * r), z = pool.z() + (int)Math.round(Math.sin(a * Math.PI / 36.0) * r);
                    if (PlaneField.channel(x, z, -1.0) && plane.getBlockState(new BlockPos(x, com.windykindy49.dreamrift.plane.PlaneField.level(x, z), z)).isOf(ModBlocks.DREAM_GLAZE) && plane.getBlockState(new BlockPos(x, com.windykindy49.dreamrift.plane.PlaneField.level(x, z) + 1, z)).isAir()) {
                        outside = new BlockPos(x, com.windykindy49.dreamrift.plane.PlaneField.level(x, z) + 1, z);
                    }
                }
            }
            slow = outside == null ? 0.0 : PlaneField.flow(outside.getX() + 0.5, outside.getZ() + 0.5).length();
            {
                // (told in full, for the day it fails: what was looked at for a spot of running stream beyond the still water, and what was found there)
                int looked = 0, channel = 0, glazed = 0, open = 0;
                StringBuilder seen = new StringBuilder();
                for (int r = pool.radius() + 8; r <= pool.radius() + 13; r++) {
                    for (int a = 0; a < 72; a++) {
                        int x = pool.x() + (int)Math.round(Math.cos(a * Math.PI / 36.0) * r), z = pool.z() + (int)Math.round(Math.sin(a * Math.PI / 36.0) * r);
                        int here = com.windykindy49.dreamrift.plane.PlaneField.level(x, z);
                        looked++;
                        if (PlaneField.channel(x, z, -1.0)) {
                            channel++;
                            boolean isGlaze = plane.getBlockState(new BlockPos(x, here, z)).isOf(ModBlocks.DREAM_GLAZE), isOpen = plane.getBlockState(new BlockPos(x, here + 1, z)).isAir();
                            glazed += isGlaze ? 1 : 0;
                            open += isGlaze && isOpen ? 1 : 0;
                            if (seen.length() < 300 && !(isGlaze && isOpen)) {
                                seen.append(' ').append(x).append(',').append(here).append(',').append(z).append('=').append(net.minecraft.registry.Registries.BLOCK.getId(plane.getBlockState(new BlockPos(x, here, z)).getBlock()).getPath())
                                    .append('/').append(net.minecraft.registry.Registries.BLOCK.getId(plane.getBlockState(new BlockPos(x, here + 1, z)).getBlock()).getPath());
                            }
                        }
                    }
                }
                Dreamrift.LOG.info("SELFTEST note: beyond the still water at " + pool.x() + "," + pool.z() + " r " + pool.radius() + " (its height " + com.windykindy49.dreamrift.plane.PlaneField.level(pool) + "): spots looked at " + looked
                    + ", in the channel " + channel + ", glaze there " + glazed + ", and open over it " + open + "; taken " + outside + ", the stream there runs " + slow + seen);
            }
            check("the stream runs up to the still water, and one can walk in from it to the middle", outside != null && slow > 0.0
                && DevSelfTest3b.walkable(plane, outside, new BlockPos(pool.x(), com.windykindy49.dreamrift.plane.PlaneField.level(pool.x(), pool.z()) + 1, pool.z())));
            if (outside == null) {
                return;
            }
            stand(pool.x() + 0.5, pool.z() + 0.5);
            nightmare = PlaneLife.wanderer(plane, outside, false);
        });
        after(50, () -> {
            if (!onPlane || nightmare == null) {
                return;
            }
            check("a nightmare does not hunt one who stands in a backwater, nor comes in", nightmare.isAlive() && nightmare.getTarget() == null
                && PlaneField.backwaterNear(nightmare.getX(), nightmare.getZ(), 0.0) == null && Sonnik.knows(d(), "backwater"));
            boolean comes = PlaneLife.sandmanComes(pool, Nights.night(server));
            int there = plane.getEntitiesByClass(SandmanEntity.class, new Box(new BlockPos(pool.x(), com.windykindy49.dreamrift.plane.PlaneField.level(pool.x(), pool.z()) + 1, pool.z())).expand(pool.radius() + 6.0), s -> s.getCommandTags().contains(PlaneLife.AT_BACKWATER)).size();
            Dreamrift.LOG.info("SELFTEST note: the Sandman " + (comes ? "comes" : "does not come") + " to this backwater tonight; there: " + there);
            check("on a night when he comes the Sandman stands on the still water, on another he does not", there == (comes ? 1 : 0));
            nightmare.refreshPositionAndAngles(outside.getX() + 0.5, outside.getY(), outside.getZ() + 0.5, 0.0F, 0.0F);
            stand(outside.getX() + 0.5 + Math.signum(outside.getX() - pool.x()) * 3.0, outside.getZ() + 0.5 + Math.signum(outside.getZ() - pool.z()) * 3.0);
        });
        for (int look = 0; look < 3; look++) {
            // it may take it a moment to notice; the dreamer is kept whole meanwhile
            after(35, () -> {
                if (onPlane && nightmare != null) {
                    hunted |= nightmare.isAlive() && nightmare.getTarget() == p;
                    p.setHealth(p.getMaxHealth());
                }
            });
        }
        after(2, () -> {
            if (!onPlane || nightmare == null) {
                return;
            }
            check("out on the stream it hunts as ever", hunted && SleepManager.isAsleep(p));
            stand(pool.x() + 0.5, pool.z() + 0.5);
        });
        after(30, () -> {
            if (!onPlane || nightmare == null) {
                return;
            }
            check("and lets go of whoever reaches a backwater", nightmare.getTarget() == null);
            nightmare.discard();
            plane.getEntitiesByClass(WanderingNightmareEntity.class, new Box(outside).expand(96.0), e -> true).forEach(e -> e.discard());

            // ---- the nights: a starfall
            lode = new BlockPos(pool.x() + 2, com.windykindy49.dreamrift.plane.PlaneField.level(pool.x() + 2, pool.z() + 2) + 1, pool.z() + 2);
            plane.getEntitiesByClass(ItemEntity.class, new Box(lode).expand(48.0), e -> true).forEach(e -> e.discard());
            plane.setBlockState(lode, ModBlocks.DREAM_LODE.getDefaultState());
            DevSelfTest.hold(new ItemStack(ModItems.DREAMSTONE_PICKAXE));
            p.interactionManager.tryBreakBlock(lode);
            lostBefore = dreamsNear(lode, 3.0);
            plane.getEntitiesByClass(ItemEntity.class, new Box(lode).expand(48.0), e -> true).forEach(e -> e.discard());
            d().counters.remove("stars_seen");
            Nights.forced = Nights.STARFALL;
        });
        after(45, () -> {
            if (!onPlane || lode == null) {
                return;
            }
            plane.getEntitiesByClass(ItemEntity.class, new Box(lode).expand(48.0), e -> true).forEach(e -> e.discard());
            star = null;
            for (int n = 0; n < 6 && star == null; n++) {
                star = Nights.star(plane, p);
            }
            check("on a night of falling stars the walker is told, and a dream comes down out of the sky", Nights.is(server, Nights.STARFALL) && Sonnik.knows(d(), "starfall") && star != null
                && d().count("stars_seen") >= 1 && !plane.getEntitiesByClass(ItemEntity.class, new Box(star.up(18)).expand(3.0), e -> e.getStack().isOf(ModItems.DREAM) && e.isGlowing()).isEmpty());
        });
        after(120, () -> {
            if (!onPlane || lode == null || star == null) {
                return;
            }
            // (the stream carries what lies on it, a fallen star too: it is looked for a good way downstream as well)
            // (and on a plane that rises and falls it carries it down a terrace, or bears it up one: it is looked for a few blocks lower and a few higher too)
            List<ItemEntity> landed = plane.getEntitiesByClass(ItemEntity.class, new Box(star).expand(16.0, 6.0, 16.0), e -> e.getStack().isOf(ModItems.DREAM));
            Dreamrift.LOG.info("SELFTEST note: the star was to land at " + star + "; dreams lying near: " + landed.stream().map(e -> e.getPos().toString()).toList() + "; any dream within sixty blocks, high or low: "
                + plane.getEntitiesByClass(ItemEntity.class, new Box(star).expand(60.0, 120.0, 60.0), e -> e.getStack().isOf(ModItems.DREAM)).stream().map(e -> e.getPos() + (e.isOnGround() ? " lying" : " falling")).toList()
                + "; under where it was to land: " + plane.getBlockState(star.down()) + " / " + plane.getBlockState(star));
            check("it lands on a stream, to be picked up by whoever gets there", !landed.isEmpty() && Math.abs(landed.get(0).getY() - star.getY()) <= 6.1
                && PlaneField.stream(star.getX(), star.getZ()));
            plane.getEntitiesByClass(ItemEntity.class, new Box(lode).expand(48.0), e -> true).forEach(e -> e.discard());
            plane.setBlockState(lode, ModBlocks.DREAM_LODE.getDefaultState());
            p.interactionManager.tryBreakBlock(lode);
            int twice = dreamsNear(lode, 3.0);
            Dreamrift.LOG.info("SELFTEST note: a lode gave " + lostBefore + " on a plain night, " + twice + " in a starfall");
            check("and the lodes of the plane give twice", lostBefore >= 2 && lostBefore <= 3 && twice >= 4 && twice <= 6);
            plane.getEntitiesByClass(ItemEntity.class, new Box(lode).expand(48.0), e -> true).forEach(e -> e.discard());
            DevSelfTest.hold(ItemStack.EMPTY);
            Nights.forced = Nights.FULL_MOON;
        });
        after(45, () -> {
            if (!onPlane || outside == null) {
                return;
            }
            double fast = PlaneField.flow(outside.getX() + 0.5, outside.getZ() + 0.5).length();
            check("under a full moon the streams run twice as fast, and still stand in the backwaters", Nights.is(server, Nights.FULL_MOON) && PlaneField.fast && Math.abs(fast - slow * 2.0) < 1.0e-6
                && PlaneField.flow(pool.x() + 0.5, pool.z() + 0.5).lengthSquared() == 0.0 && Sonnik.knows(d(), "full_moon"));
            Nights.forced = Nights.NEW_MOON;
        });
        after(45, () -> {
            if (!onPlane || outside == null) {
                return;
            }
            check("under a new moon the streams run as ever, and the nightmares are the stronger kind that leave trophies", !PlaneField.fast && WanderingNightmareEntity.newMoon(plane)
                && Sonnik.knows(d(), "new_moon") && Math.abs(PlaneField.flow(outside.getX() + 0.5, outside.getZ() + 0.5).length() - slow) < 1.0e-6);
            // ---- the migration: a part of the plane with no whale of its own, where one can come through
            whale = null;
            BlockPos[] way = null;
            int own = 0, guests = 0;
            for (int rx = -6; rx <= 6; rx++) {
                for (int rz = -6; rz <= 6; rz++) {
                    long key = PlaneLife.region(rx * 192 + 96, rz * 192 + 96);
                    BlockPos[] regular = PlaneLife.route(key), migrant = PlaneLife.migrantRoute(key);
                    own += regular != null ? 1 : 0;
                    guests += migrant != null ? 1 : 0;
                    if (regular != null && migrant != null) {
                        guests = -1000;
                    }
                    // the whale of a part of the plane comes for one who walks in that part: a way whose near end lies in its own part is the one to stand at
                    if (migrant != null && way == null && PlaneLife.region(migrant[0].getX(), migrant[0].getZ()) == key) {
                        way = migrant;
                        whaleKey = key;
                    }
                }
            }
            Dreamrift.LOG.info("SELFTEST note: whale ways " + own + ", ways of a migration besides " + guests);
            check("in a migration whales have ways through the parts of the plane that have none of their own", own >= 2 && guests > own);
            if (way != null) {
                // a whale is somewhere along its way at any moment, and comes into the world only where the world is awake: the whole way is woken, not its near end alone
                force(plane, way[0].getX(), way[0].getZ(), 3);
                force(plane, way[1].getX(), way[1].getZ(), 3);
                force(plane, (way[0].getX() + way[1].getX()) / 2, (way[0].getZ() + way[1].getZ()) / 2, 3);
                plane.getEntitiesByClass(SkyWhaleEntity.class, new Box(way[0]).expand(300.0), e -> true).forEach(e -> e.discard());
                stand(way[0].getX() + 0.5, way[0].getZ() + 0.5);
                outside = way[0];
            }
            Nights.forced = Nights.MIGRATION;
        });
        after(130, () -> {
            if (!onPlane || outside == null) {
                return;
            }
            List<SkyWhaleEntity> whales = plane.getEntitiesByClass(SkyWhaleEntity.class, new Box(outside).expand(260.0, 60.0, 260.0), e -> e.isAlive());
            // (a whale of the next part of the plane, one that comes every night, may be passing within sight of the place as well)
            whale = whales.stream().filter(e -> e.migrant).findFirst().orElse(whales.isEmpty() ? null : whales.get(0));
            Dreamrift.LOG.info("SELFTEST note: migration " + Nights.is(server, Nights.MIGRATION) + ", whales by " + outside + ": " + whales.size() + (whale == null ? "" : ", migrant " + whale.migrant + ", garden " + whale.garden()
                + ", at " + whale.getBlockPos()) + ", the dreamer at " + p.getBlockPos() + " in " + p.getWorld().getRegistryKey().getValue() + ", asleep " + com.windykindy49.dreamrift.core.SleepManager.isAsleep(p));
            check("on the night of a migration a whale comes through here too, with a garden on its back", Nights.is(server, Nights.MIGRATION) && whale != null && whale.migrant
                && whale.garden() == SkyWhaleEntity.GARDEN_FULL);
            if (whale == null) {
                return;
            }
            List<ItemStack> picked = new ArrayList<>();
            for (int n = 0; n < SkyWhaleEntity.GARDEN_FULL + 1; n++) {
                picked.add(whale.pick(p));
            }
            boolean right = picked.subList(0, SkyWhaleEntity.GARDEN_FULL).stream().allMatch(s -> s.isOf(ModItems.SLEEP_GRASS) || s.isOf(ModItems.SLEEP_FISH) || s.isOf(ModItems.SLEEP_SAPLING));
            check("the garden gives six pickings and then no more that night", right && picked.get(SkyWhaleEntity.GARDEN_FULL).isEmpty() && whale.garden() == 0 && d().count("gardens_picked") == SkyWhaleEntity.GARDEN_FULL
                && countItem(ModItems.SLEEP_GRASS) + countItem(ModItems.SLEEP_FISH) + countItem(ModItems.SLEEP_SAPLING) >= SkyWhaleEntity.GARDEN_FULL && Sonnik.knows(d(), "migration"));
            // the migration ends while the dreamer stands by it, and it is under way
            p.stopRiding();
            whale.setRoute(whale.getFrom(), whale.getTo(), plane.getTime() - SkyWhaleEntity.DOCK - 20);
            Nights.forced = 0;
        });
        after(90, () -> {
            if (!onPlane || outside == null || whale == null) {
                return;
            }
            check("when the migration is over its garden is gone, but the whale is not taken from under one who is by it", !Nights.is(server, Nights.MIGRATION) && !whale.isRemoved()
                && whale.garden() == 0);
            // it comes to a bank, and no one is near
            p.stopRiding();
            stand(pool.x() + 0.5, pool.z() + 0.5);
            whale.setRoute(whale.getFrom(), whale.getTo(), plane.getTime() - 5);
        });
        after(90, () -> {
            if (!onPlane || outside == null) {
                return;
            }
            check("the whales that came with the migration go when they next lie at a bank with no one by", whale != null && whale.isRemoved());
            unforce(plane, outside.getX(), outside.getZ(), 3);
            p.getInventory().clear();

            // ---- the gathering
            force(plane, 72.0, 72.0, 5);
            stand(pool.x() + 0.5, pool.z() + 0.5);
            Fair.forced = 4;
        });
        after(150, () -> {
            if (!onPlane) {
                return;
            }
            BlockPos centre = Fair.centre();
            check("when enough sleep at once a fair rises on the plane, on the stream nearest to where all streams begin", Fair.up() && centre != null && centre.getSquaredDistance(72.0, centre.getY(), 72.0) <= 100.0 * 100.0
                && Nights.is(server, Nights.GATHERING) && DreamerState.of(server).fair.length > 0);
            if (centre == null) {
                return;
            }
            List<SandmanEntity> stalls = plane.getEntitiesByClass(SandmanEntity.class, new Box(centre).expand(Fair.radius() + 4.0), s -> s.getCommandTags().contains("dreamrift.fair"));
            boolean reached = !stalls.isEmpty();
            BlockPos bank = null;
            for (int r = Fair.radius() + 3; r <= Fair.radius() + 12 && bank == null; r++) {
                for (int a = 0; a < 72 && bank == null; a++) {
                    int x = centre.getX() + (int)Math.round(Math.cos(a * Math.PI / 36.0) * r), z = centre.getZ() + (int)Math.round(Math.sin(a * Math.PI / 36.0) * r);
                    if (PlaneField.channel(x, z, -1.0) && plane.getBlockState(new BlockPos(x, com.windykindy49.dreamrift.plane.PlaneField.level(x, z), z)).isOf(ModBlocks.DREAM_GLAZE) && plane.getBlockState(new BlockPos(x, com.windykindy49.dreamrift.plane.PlaneField.level(x, z) + 1, z)).isAir()) {
                        bank = new BlockPos(x, com.windykindy49.dreamrift.plane.PlaneField.level(x, z) + 1, z);
                    }
                }
            }
            for (SandmanEntity s : stalls) {
                reached &= bank != null && DevSelfTest3b.walkable(plane, bank, s.getBlockPos());
            }
            Dreamrift.LOG.info("SELFTEST note: fair at " + centre + " r " + Fair.radius() + " stalls " + stalls.size() + " bank " + bank);
            check("it has its stalls, and each can be walked to from the stream", stalls.size() >= 1 && reached);
            int away = SandmanShop.offers(p).get(0).getOriginalFirstBuyItem().getCount();
            stand(centre.getX() + 0.5, centre.getZ() + 0.5);
            p.teleport(plane, centre.getX() + 0.5, centre.getY() + 1.0, centre.getZ() + 0.5, 0.0F, 0.0F);
            int here = SandmanShop.offers(p).get(0).getOriginalFirstBuyItem().getCount();
            check("at the fair the Sandman asks a quarter less", Fair.at(p) && away == 4 && here == 3 && Sonnik.knows(d(), "gathering"));
            Fair.forced = 0;
            Fair.close(plane);
            check("when the sleepers wake the fair folds, and nothing of it is left", !Fair.up() && DreamerState.of(server).fair.length == 0
                && plane.getEntitiesByClass(SandmanEntity.class, new Box(centre).expand(40.0), s -> s.getCommandTags().contains("dreamrift.fair")).isEmpty()
                && plane.getBlockState(centre.up()).isAir());
            unforce(plane, 72.0, 72.0, 5);

            // ---- a fair that the end of the game cuts short
            boolean stood = Fair.open(plane, 4);
            cut = stood ? Fair.centre() : null;
            stood &= plane.getForcedChunks().contains(net.minecraft.util.math.ChunkPos.toLong(cut.getX() >> 4, cut.getZ() >> 4));
            check("a fair keeps its ground awake while it stands", stood);
            Fair.forget();
            Fair.forced = 0;
        });
        // (its Sandmen go at their next breath, or lie down with that ground: which of the two is a matter of how fast the ground is let go of)
        DevSelfTest.until("one that the end of the game cut short is taken down when it begins again, and its ground is kept awake no longer", 900, () -> cut != null && !Fair.up() && DreamerState.of(server).fair.length == 0
            && !plane.getForcedChunks().contains(net.minecraft.util.math.ChunkPos.toLong(cut.getX() >> 4, cut.getZ() >> 4))
            && plane.getEntitiesByClass(SandmanEntity.class, new Box(cut).expand(40.0), s -> s.getCommandTags().contains("dreamrift.fair")).isEmpty());
        after(2, () -> {
            // (the middle of the plane, which the sittings keep awake for themselves, lies too near and has gone with it)
            for (int cz = -4; cz <= 4; cz++) {
                for (int cx = -4; cx <= 4; cx++) {
                    plane.setChunkForced(cx, cz, true);
                }
            }

            // ---- what falls with its dreamer
            stand(pool.x() + 0.5, pool.z() + 0.5);
            p.getInventory().clear();
            p.getInventory().insertStack(new ItemStack(ModItems.DREAM, 10));
            DreamerState.of(server).lostDreams = 0;
            SleepManager.wake(p, SleepManager.Wake.FALL, 0.0F, null);
        });
        after(10, () -> {
            check("half of the dreams of one who fell off the plane wash down to the shoals", !SleepManager.isAsleep(p) && DreamerState.of(server).lostDreams == 5);
            DreamerState.of(server).lostDreams = 0;
            unforce(plane, pool.x(), pool.z(), 3);
            p.removeStatusEffect(ModEffects.WEARINESS);
            p.clearStatusEffects();
            // ---- the dream storm
            Nights.forced = Nights.STORM;
        });
        after(45, () -> {
            p.teleport(ow, DevSelfTest.home.getX() + 0.5, Y, DevSelfTest.home.getZ() + 0.5, 0.0F, 0.0F);
            p.removeStatusEffect(ModEffects.WEARINESS);
            SleepManager.fallAsleep(p, false);
        });
        after(10, () -> {
            BlockPos o = DreamWorld.origin(d().plot);
            // what can be walked to from the bed, out where the sewn islands stand: there must be ground in two places far from one another
            List<BlockPos> far = new ArrayList<>();
            for (BlockPos pos : com.windykindy49.dreamrift.core.PlayerDreams.reach(dreams, List.of(p.getBlockPos()), o)) {
                double dx = pos.getX() - o.getX(), dz = pos.getZ() - o.getZ(), dist = Math.sqrt(dx * dx + dz * dz);
                if (dist >= 40.0 && dist <= 49.0) {
                    far.add(pos);
                }
            }
            BlockPos one = far.isEmpty() ? null : far.get(0), other = null;
            for (BlockPos f : far) {
                if (one != null && f.getSquaredDistance(one) > 20.0 * 20.0) {
                    other = f;
                    break;
                }
            }
            Dreamrift.LOG.info("SELFTEST note: sewn " + d().memory.getInt("sewn") + " of '" + d().memory.getString("sewn_of") + "', ground out there " + far.size());
            check("when it thunders in the waking world two islands of another dream are sewn into this one; with no one else asleep, out of the dreams of beasts",
                SleepManager.isAsleep(p) && d().memory.getInt("sewn") == 2 && d().memory.getString("sewn_of").isEmpty() && Sonnik.knows(d(), "dream_storm"));
            // (and every path of this dream, told one by one: which of them, if any, cannot be walked to its end)
            int ashore = 0;
            for (BlockPos landing : DreamWorld.LANDINGS) {
                boolean walked = DevSelfTest3b.walkable(dreams, p.getBlockPos(), landing);
                ashore += walked ? 1 : 0;
                if (!walked) {
                    Dreamrift.LOG.error("SELFTEST note: storm dream: no way on foot from " + p.getBlockPos() + " to where a path comes ashore at " + landing + " (the middle of the dream at " + o + "); there "
                        + dreams.getBlockState(landing.down()) + " / " + dreams.getBlockState(landing) + " / " + dreams.getBlockState(landing.up()));
                    // the lie of the land about that end, from above: for every column the highest thing that can be stood on, as its height over the landing (a = one under, b = two under...), '.' where nothing is; '!' where the head is not free
                    for (int dz = -9; dz <= 9; dz++) {
                        StringBuilder row = new StringBuilder();
                        for (int dx = -9; dx <= 9; dx++) {
                            char mark = '.';
                            for (int dy = 4; dy >= -5 && mark == '.'; dy--) {
                                BlockPos at = landing.add(dx, dy, dz);
                                if (!dreams.getBlockState(at.down()).getCollisionShape(dreams, at.down()).isEmpty() && dreams.getBlockState(at).getCollisionShape(dreams, at).isEmpty()) {
                                    mark = !dreams.getBlockState(at.up()).getCollisionShape(dreams, at.up()).isEmpty() ? '!' : dy >= 0 ? (char)('0' + dy) : (char)('a' - dy - 1);
                                }
                            }
                            row.append(dx == 0 && dz == 0 ? '@' : mark);
                        }
                        Dreamrift.LOG.error("SELFTEST note: storm dream:   " + row);
                    }
                }
            }
            Dreamrift.LOG.info("SELFTEST note: storm dream: paths " + DreamWorld.LANDINGS.size() + ", walked to their ends " + ashore + "; far ground, first " + one + ", another " + other);
            check("both can be walked to from the bed", one != null && other != null && far.size() >= 30 && ashore == DreamWorld.LANDINGS.size());
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            // the other sleeper has a place of their own now
            q.setOnGround(true);
            Dreamer dq = DreamerState.of(q);
            for (int i = 0; i < 30; i++) {
                Visits.mark(q, dq, ow.getTimeOfDay() / 24000L);
            }
        });
        after(10, () -> {
            p.removeStatusEffect(ModEffects.WEARINESS);
            p.clearStatusEffects();
            SleepManager.fallAsleep(p, false);
        });
        after(10, () -> {
            check("with another who has a place of their own, the islands are theirs", SleepManager.isAsleep(p) && d().memory.getInt("sewn") >= 1 && "Keeper".equals(d().memory.getString("sewn_of")));
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            // tidying up
            Nights.forced = 0;
            Fair.forced = 0;
            SandmanShop.fixed = null;
            q.networkHandler.onDisconnected(Text.literal("done"));
            p.getInventory().clear();
            p.getInventory().readNbt(put[0]);
            p.clearStatusEffects();
            p.setHealth(20.0F);
            d().memory = new NbtCompound();
            d().badDream = false;
            d().earned.clear();
            p.teleport(ow, DevSelfTest.home.getX() + 0.5, Y, DevSelfTest.home.getZ() + 0.5, 0.0F, 0.0F);
            DevSelfTest.day();
        });
    }
}
