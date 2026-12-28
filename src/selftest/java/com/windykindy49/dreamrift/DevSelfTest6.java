package com.windykindy49.dreamrift;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.countItem;
import static com.windykindy49.dreamrift.DevSelfTest.d;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.Nightmares;
import com.windykindy49.dreamrift.core.Rules;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.core.Stars;
import com.windykindy49.dreamrift.core.Visits;
import com.windykindy49.dreamrift.entity.DreamEaterEntity;
import com.windykindy49.dreamrift.entity.RiftEntity;
import com.windykindy49.dreamrift.entity.SleepingBodyEntity;
import com.windykindy49.dreamrift.entity.WanderingNightmareEntity;
import com.windykindy49.dreamrift.item.DreamVialItem;
import com.windykindy49.dreamrift.item.EaterItems;
import com.windykindy49.dreamrift.plane.Nest;
import com.windykindy49.dreamrift.plane.NestRun;
import com.windykindy49.dreamrift.plane.Nights;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.plane.PlaneField;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * The checks of the sixth stage: where the nests lie and that each can be walked onto; the trail of bitten rifts and where it points;
 * the three things the bowl takes, and the island that is gone for good; the way through the nest and how it falls away behind; the
 * Eater's hide, the seed, the bitten floor, the dreams it feeds on, the small dream inside it and the way out of that; what it leaves,
 * to whom and when; and its things.
 */
final class DevSelfTest6 {
    private static ServerPlayerEntity p;
    private static ServerWorld ow, plane;
    private static int Y, level;
    private static BlockPos home;
    private static Nest.Spot spot;
    private static BlockPos hollow;
    private static int hung;
    private static NestRun run;
    private static DreamEaterEntity eater;
    private static RiftEntity remains, maw;
    private static BlockPos trail;
    private static boolean ok;
    private static int starsBefore, fellBefore;
    private static float life;
    private static double bodyFromX, bodyFromZ, bodyFar;
    private static int rankBefore;
    private static Map<Long, Visits.Place> places;

    private DevSelfTest6() {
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

    /** (one walks over a carpet and a rail as over nothing) */
    private static boolean open(BlockPos pos) {
        net.minecraft.util.shape.VoxelShape shape = plane.getBlockState(pos).getCollisionShape(plane, pos);
        return shape.isEmpty() || shape.getMax(Direction.Axis.Y) <= 0.2;
    }

    private static boolean standable(BlockPos pos) {
        return open(pos) && open(pos.up()) && !open(pos.down());
    }

    /** An arrow of the player's flies at a spot, on the level, from four blocks off towards the middle of the nest. */
    private static void shoot(BlockPos at) {
        Vec3d to = Vec3d.ofCenter(at), in = run.middle().subtract(to).multiply(1.0, 0.0, 1.0).normalize();
        net.minecraft.entity.projectile.ArrowEntity arrow = new net.minecraft.entity.projectile.ArrowEntity(plane, p);
        arrow.refreshPositionAndAngles(to.x + in.x * 4.0, to.y + 0.3, to.z + in.z * 4.0, 0.0F, 0.0F);
        arrow.setVelocity(in.multiply(-2.0));
        plane.spawnEntity(arrow);
    }

    private static void stand(double x, double y, double z) {
        p.teleport(plane, x, y, z, 0.0F, 0.0F);
        p.setOnGround(true);
    }

    /** Every spot that can be walked to from one, a step at a time on the flat, within so far of a middle. */
    private static Set<BlockPos> walk(BlockPos from, BlockPos middle, int within, boolean leaps, Direction along) {
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(from);
        seen.add(from);
        while (!queue.isEmpty()) {
            BlockPos at = queue.poll();
            for (Direction dir : Direction.Type.HORIZONTAL) {
                BlockPos next = at.offset(dir);
                if (!standable(next) && leaps && dir == along && open(next) && open(next.up())) {
                    // a step that is missing is leapt
                    next = next.offset(dir);
                }
                if (standable(next) && Math.abs(next.getX() - middle.getX()) <= within && Math.abs(next.getZ() - middle.getZ()) <= within && seen.add(next)) {
                    queue.add(next);
                }
            }
        }
        return seen;
    }

    private static void sleepAndGoOut() {
        p.teleport(ow, home.getX() + 0.5, Y, home.getZ() + 0.5, 0.0F, 0.0F);
        p.removeStatusEffect(ModEffects.WEARINESS);
        SleepManager.fallAsleep(p, false);
    }

    private static NbtCompound nest() {
        return d().memory.getCompound(Nest.KEY);
    }

    private static void fed() {
        NbtCompound n = nest();
        n.putBoolean("open", true);
        d().memory.put(Nest.KEY, n);
    }

    private static boolean pending(net.minecraft.item.Item item) {
        String id = net.minecraft.registry.Registries.ITEM.getId(item).toString();
        for (NbtElement e : d().pending) {
            if (e instanceof NbtCompound c && id.equals(c.getString("id"))) {
                return true;
            }
        }
        return false;
    }

    /** While this is set, the beasts of the upper reaches are kept off the dreamer: packs of them roam there, and one once killed the dreamer in the middle of a check. */
    private static boolean calm;

    static void script(MinecraftServer server) {
        final NbtList[] put = new NbtList[1];
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(s -> {
            if (calm && plane != null && p != null && p.getWorld() == plane) {
                for (WanderingNightmareEntity beast : plane.getEntitiesByClass(WanderingNightmareEntity.class, new Box(p.getBlockPos()).expand(160.0, 80.0, 160.0), b -> !b.isWeak() && !b.isGreat())) {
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
            if (SleepManager.isAsleep(p)) {
                SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            p.clearStatusEffects();
            DevSelfTest.day();
            Rules.set(Rules.Mode.WAR);
            Nights.forced = 0;
            Nightmares.quiet = true;
            calm = true;
            NestRun.reset();
            Dreamer d = d();
            rankBefore = d.rank;
            d.rank = Dreamer.RANK_WALKER;
            d.badDream = false;
            d.nightmare = "";
            d.memory = new NbtCompound();
            d.pending = new NbtList();
            d.counters.remove(Nest.WINS);
            d.counters.remove("stars");
            d.counters.remove("stars_earned");
            d.known.removeIf(k -> k.startsWith("starred.") || k.startsWith("entry.eater") || k.equals("entry.nest") || k.equals("entry.offerings") || k.startsWith("story."));
            places = new HashMap<>(d.places);
            put[0] = p.getInventory().writeNbt(new NbtList());
            p.getInventory().clear();

            // ---- what is written down
            check("the book has pages for the trail, the bowl, the nest, the Eater and its things", Sonnik.ENTRIES.containsAll(List.of("eater_trail", "offerings", "nest", "eater", "eater_things")));

            // ---- where the nests lie
            int found = 0, upper = 0, apart = 0;
            List<Nest.Spot> all = new ArrayList<>();
            for (int k = 0; k < Nest.SITES; k++) {
                Nest.Spot s = Nest.spot(k);
                if (s == null) {
                    continue;
                }
                found++;
                all.add(s);
                double far = Math.hypot(s.middle().getX(), s.middle().getZ());
                upper += PlaneField.zone(s.middle().getX(), s.middle().getZ()) == 2 && far > Nest.NEAR - 140 && far < Nest.NEAR + Nest.SPAN + 140 ? 1 : 0;
                BlockPos foot = s.bank().offset(s.out(), -1);
                apart += PlaneField.stream(foot.getX(), foot.getZ()) && !PlaneField.stream(s.bank().getX(), s.bank().getZ()) && !PlaneField.stream(s.middle().getX(), s.middle().getZ())
                    && PlaneField.islands(s.middle().getX() - 30, s.middle().getZ() - 30, s.middle().getX() + 30, s.middle().getZ() + 30).isEmpty() ? 1 : 0;
            }
            double least = Double.MAX_VALUE;
            for (Nest.Spot a : all) {
                for (Nest.Spot b : all) {
                    if (a != b) {
                        least = Math.min(least, a.far(b.middle().getX(), b.middle().getZ()));
                    }
                }
            }
            Dreamrift.LOG.info("SELFTEST note: nests found " + found + ", in the upper reaches " + upper + ", clear of everything " + apart + ", the nearest two " + least + " apart");
            check("there are eight nests, each in the upper reaches, each against a stream and clear of every island, and far from one another", found == Nest.SITES && upper == Nest.SITES
                && apart == Nest.SITES && least > 900.0);
            spot = Nest.spot(0);
            ok = spot != null;
            if (!ok) {
                return;
            }
            check("from anywhere near it, the nearest nest is that one", Nest.nearest(spot.middle().getX() + 200, spot.middle().getZ() - 150) == spot);
            force(spot.middle().getX(), spot.middle().getZ(), 8, true);

            // ---- its threshold, as the generator laid it
            BlockPos m = spot.middle();
            Set<BlockPos> walked = walk(spot.bank().offset(spot.out(), -1).up(), m, Nest.RADIUS + 3, false, null);
            BlockPos beforeBowl = m.offset(spot.out(), -1).up(), beforeMaw = BlockPos.ofFloored(spot.maw());
            int teeth = 0;
            for (BlockPos q : BlockPos.iterate(m.add(-Nest.RADIUS, 1, -Nest.RADIUS), m.add(Nest.RADIUS, 7, Nest.RADIUS))) {
                teeth += plane.getBlockState(q).isOf(ModBlocks.NEST_FANG) && plane.getBlockState(q).get(com.windykindy49.dreamrift.block.NestBlocks.Fang.THICK) == com.windykindy49.dreamrift.block.NestBlocks.Thick.TIP ? 1 : 0;
            }
            check("the threshold is a floor of gnawed dreamstone with the bowl in the middle of it and teeth about it", plane.getBlockState(spot.bowl()).isOf(ModBlocks.OFFERING_BOWL)
                && plane.getBlockState(m.offset(spot.out(), 2)).isOf(ModBlocks.GNAWED_DREAMSTONE) && plane.getBlockState(m.down(2)).isOf(ModBlocks.DREAMSTONE) && teeth >= 8);
            check("it is walked onto from its stream: to the bowl, round it, and on to where the maw hangs", walked.contains(beforeBowl) && walked.contains(beforeMaw) && walked.contains(BlockPos.ofFloored(spot.back())));
            // the head over the maw: hollow where the gullet runs, closed behind it
            Direction across = spot.out().rotateYClockwise();
            boolean hollow = true, closed = true;
            for (int c = -2; c <= 2; c++) {
                for (int u = 1; u <= 3; u++) {
                    for (int a = 5; a <= 7; a++) {
                        hollow &= Math.abs(c) == 2 && a == 5 || plane.getBlockState(m.offset(spot.out(), a).offset(across, c).up(u)).isAir();
                    }
                    closed &= !plane.getBlockState(m.offset(spot.out(), 8).offset(across, c).up(u)).isAir();
                }
            }
            check("nothing stands in the gullet of its maw, and the head about it is closed from behind", hollow && closed);
            // one laid by an older version, of bone and dripstone
            int flags = net.minecraft.block.Block.NOTIFY_LISTENERS | net.minecraft.block.Block.FORCE_STATE;
            for (com.windykindy49.dreamrift.plane.Hidden.Put laid : Nest.puts(spot)) {
                String made = net.minecraft.registry.Registries.BLOCK.getId(laid.state().getBlock()).getPath();
                if (made.startsWith("nest_") || made.equals("matted_dream")) {
                    plane.setBlockState(new BlockPos(laid.x(), laid.y(), laid.z()), Blocks.AIR.getDefaultState(), flags);
                }
            }
            for (int c = -2; c <= 2; c += 4) {
                for (int u = 1; u <= 6; u++) {
                    plane.setBlockState(m.offset(spot.out(), 5).offset(across, c).up(u), Blocks.BONE_BLOCK.getDefaultState(), flags);
                }
                plane.setBlockState(m.offset(spot.out(), 5).offset(across, c).up(7), Blocks.POINTED_DRIPSTONE.getDefaultState(), flags);
            }
            boolean done = Nest.renew(plane, spot), like = true;
            for (com.windykindy49.dreamrift.plane.Hidden.Put laid : Nest.puts(spot)) {
                like &= plane.getBlockState(new BlockPos(laid.x(), laid.y(), laid.z())).isOf(laid.state().getBlock());
            }
            int bones = 0;
            for (BlockPos q : BlockPos.iterate(m.add(-Nest.RADIUS, -12, -Nest.RADIUS), m.add(Nest.RADIUS, 9, Nest.RADIUS))) {
                bones += plane.getBlockState(q).isOf(Blocks.BONE_BLOCK) || plane.getBlockState(q).isOf(Blocks.POINTED_DRIPSTONE) ? 1 : 0;
            }
            check("a threshold that an older version laid is woven like the others when somebody comes to it again", done && like && bones == 0);

            // ---- the trail
            int cells = 0, on = 0, towards = 0;
            int ccx = Math.floorDiv(m.getX(), Nest.TRAIL_CELL), ccz = Math.floorDiv(m.getZ(), Nest.TRAIL_CELL);
            trail = null;
            for (int dz = -5; dz <= 5; dz++) {
                for (int dx = -5; dx <= 5; dx++) {
                    BlockPos at = Nest.bitten(ccx + dx, ccz + dz);
                    if (at == null) {
                        continue;
                    }
                    cells++;
                    on += PlaneField.stream(at.getX(), at.getZ()) && at.getY() == PlaneField.level(at.getX(), at.getZ()) + 1 && PlaneField.zone(at.getX(), at.getZ()) >= 1 ? 1 : 0;
                    float bearing = Nest.bearing(at.getX() + 0.5, at.getZ() + 0.5);
                    Vec3d way = new Vec3d(-Math.sin(bearing * Math.PI / 180.0), 0.0, Math.cos(bearing * Math.PI / 180.0));
                    Vec3d to = new Vec3d(m.getX() - at.getX(), 0.0, m.getZ() - at.getZ()).normalize();
                    towards += way.dotProduct(to) > 0.99 ? 1 : 0;
                    if (spot.far(at.getX(), at.getZ()) > 30.0 && (trail == null || spot.far(at.getX(), at.getZ()) < spot.far(trail.getX(), trail.getZ()))) {
                        trail = at;
                    }
                }
            }
            int low = 0;
            for (int dz = -4; dz <= 4; dz++) {
                for (int dx = -4; dx <= 4; dx++) {
                    low += Nest.bitten(dx, dz) == null ? 0 : 1;
                }
            }
            Dreamrift.LOG.info("SELFTEST note: of 121 stretches about the nest " + cells + " have a bitten rift, " + on + " of them on a stream; in the lower reaches " + low + "; one near the threshold at " + trail);
            check("about a nest roughly every other stretch of stream has a bitten rift, each over a stream, each pointing at the nest; in the lower reaches there are none", cells >= 15 && cells <= 85
                && on == cells && towards == cells && low == 0);
            check("the winds are told right", Nest.wind(0.0F).equals("south") && Nest.wind(90.0F).equals("west") && Nest.wind(180.0F).equals("north") && Nest.wind(-90.0F).equals("east")
                && Nest.wind(-45.0F).equals("south_east"));
            sleepAndGoOut();
        });
        after(30, () -> {
            if (ok) {
                Plane.enter(p, d());
            }
        });
        after(70, () -> {
            ok &= SleepManager.isDreaming(p) && Plane.is(p.getWorld());
            check("the dreamer is out on the plane", ok);
            if (!ok) {
                return;
            }
            // ---- what hangs there when a walker comes near
            BlockPos near = trail != null ? trail : BlockPos.ofFloored(spot.back());
            // the nearest of the trail may lie beyond what is held about the nest
            force(near.getX(), near.getZ(), 2, true);
            // (on the stream itself, as high as it runs there: where the plane rises and falls that may be thirty blocks above its level)
            stand(near.getX() + 0.5, near.getY(), near.getZ() + 0.5);
        });
        after(95, () -> {
            if (!ok) {
                return;
            }
            List<RiftEntity> rifts = plane.getEntitiesByClass(RiftEntity.class, new Box(p.getBlockPos()).expand(140.0, 30.0, 140.0), r -> !r.isRemoved());
            remains = rifts.stream().filter(r -> r.getKind() == RiftEntity.REMAINS).min(java.util.Comparator.comparingDouble(r -> r.squaredDistanceTo(p))).orElse(null);
            boolean hangs = trail == null || remains != null && remains.getLook() == RiftEntity.BITTEN && remains.getBlockPos().equals(trail) && !remains.shouldSave()
                && Math.abs(MathHelper.wrapDegrees(remains.getBearing() - Nest.bearing(trail.getX() + 0.5, trail.getZ() + 0.5))) < 0.01F;
            check("near a walker the remains of a bitten rift hang where the trail has them, and are not taken for a sleeper's rift and closed", hangs && trail != null);
            if (remains != null) {
                remains.interact(p, Hand.MAIN_HAND);
            }
            check("one who looks into a bitten rift learns of the trail", Sonnik.knows(d(), "eater_trail"));
            if (trail != null) {
                force(trail.getX(), trail.getZ(), 2, false);
                force(spot.middle().getX(), spot.middle().getZ(), 8, true);
            }
            stand(spot.back().x, spot.back().y, spot.back().z);
        });
        after(60, () -> {
            if (!ok) {
                return;
            }
            List<RiftEntity> rifts = plane.getEntitiesByClass(RiftEntity.class, new Box(spot.middle()).expand(140.0, 30.0, 140.0), r -> !r.isRemoved());
            maw = rifts.stream().filter(r -> r.getKind() == RiftEntity.MAW).findFirst().orElse(null);
            check("and at the nest the maw hangs beyond the bowl", maw != null && maw.getPos().distanceTo(spot.maw()) < 0.1 && maw.getLook() == RiftEntity.BITTEN);
            ok &= maw != null;
            if (!ok) {
                return;
            }
            // ---- the threshold is not to be dug away
            BlockPos floor = spot.middle().offset(spot.out(), 2);
            boolean dug = p.interactionManager.tryBreakBlock(floor);
            check("the floor of a threshold cannot be dug away, though a block of the plane beside it can", !dug && plane.getBlockState(floor).isOf(ModBlocks.GNAWED_DREAMSTONE)
                && Nest.kept(spot.bowl()) && !Nest.kept(spot.middle().offset(spot.out(), -(Nest.RADIUS + 12))));
            // ---- the bowl
            Dreamer d = d();
            BlockPos bowl = spot.bowl();
            stand(spot.back().x, spot.back().y, spot.back().z);
            Plane.step(p, maw);
            boolean shut = NestRun.of(p.getUuid()) == null;
            Nest.offer(p, Hand.MAIN_HAND, bowl);
            boolean nothing = Nest.owed(d).size() == 3;
            p.setStackInHand(Hand.MAIN_HAND, new ItemStack(ModItems.RAW_ONIRITE));
            Nest.offer(p, Hand.MAIN_HAND, bowl);
            boolean raw = Nest.owed(d).size() == 3 && countItem(ModItems.RAW_ONIRITE) == 1;
            p.setStackInHand(Hand.MAIN_HAND, new ItemStack(ModItems.MATURE_ONIRITE, 2));
            Nest.offer(p, Hand.MAIN_HAND, bowl);
            Nest.offer(p, Hand.MAIN_HAND, bowl);
            boolean ripe = Nest.owed(d).equals(List.of("dreams", "island")) && countItem(ModItems.MATURE_ONIRITE) == 1;
            ItemStack vial = new ItemStack(ModItems.DREAM_VIAL);
            DreamVialItem.setDreams(vial, 10);
            p.setStackInHand(Hand.MAIN_HAND, vial);
            Nest.offer(p, Hand.MAIN_HAND, bowl);
            boolean little = Nest.owed(d).size() == 2 && DreamVialItem.dreams(p.getMainHandStack()) == 10;
            ItemStack deep = new ItemStack(ModItems.DREAM_VIAL);
            deep.getOrCreateNbt().putBoolean("Deep", true);
            DreamVialItem.setDreams(deep, 80);
            p.setStackInHand(Hand.MAIN_HAND, deep);
            Nest.offer(p, Hand.MAIN_HAND, bowl);
            boolean poured = Nest.owed(d).equals(List.of("island")) && DreamVialItem.dreams(p.getMainHandStack()) == 16;
            Dreamrift.LOG.info("SELFTEST note: bowl " + shut + nothing + raw + ripe + little + poured + " owed " + Nest.owed(d));
            check("the maw is shut to one who has given nothing; the bowl takes ripe onirite, one crystal and not raw, and sixty-four dreams out of a vial that has them", shut && nothing && raw
                && ripe && little && poured && Sonnik.knows(d, "offerings"));
            // ---- the island
            p.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            d.lastIsle = 0L;
            Nest.offer(p, Hand.MAIN_HAND, bowl);
            boolean none = Nest.owed(d).equals(List.of("island"));
            String world = plane.getRegistryKey().getValue().toString();
            Visits.Place lived = new Visits.Place(), slept = new Visits.Place();
            lived.world = world;
            lived.x = p.getBlockX();
            lived.z = p.getBlockZ();
            lived.count = 50.0F;
            slept.world = d.bodyWorld;
            slept.x = MathHelper.floor(d.bodyX);
            slept.z = MathHelper.floor(d.bodyZ);
            slept.count = 90.0F;
            d.places.put(lived.key(), lived);
            d.places.put(slept.key(), slept);
            d.lastIsle = slept.key();
            Nest.offer(p, Hand.MAIN_HAND, bowl);
            boolean notHome = Nest.owed(d).equals(List.of("island")) && d.places.containsKey(slept.key());
            d.lastIsle = lived.key();
            Nest.offer(p, Hand.MAIN_HAND, bowl);
            boolean asked = Nest.owed(d).equals(List.of("island")) && d.places.containsKey(lived.key()) && !Nest.open(d);
            Nest.offer(p, Hand.MAIN_HAND, bowl);
            boolean gone = Nest.owed(d).isEmpty() && !d.places.containsKey(lived.key()) && Nest.given(d, lived.key()) && Nest.open(d);
            Visits.mark(p, d, 0L);
            boolean forgotten = !d.places.containsKey(lived.key());
            check("the third thing is the island of one's own dream stood on last: not the one the body lies on; named first, and taken at the second asking; gone for good, and the place is never remembered again",
                none && notHome && asked && gone && forgotten && Sonnik.knows(d, "nest"));
            // ---- through the maw: a moment later, for it has only just turned them away
        });
        after(70, () -> {
            if (!ok) {
                return;
            }
            Plane.step(p, maw);
            Dreamer d = d();
            run = NestRun.of(p.getUuid());
            ok = run != null;
            check("the maw lets in one it has been fed by; what was in the bowl is spent, but the island is not asked for again", ok && Nest.owed(d).equals(List.of("onirite", "dreams")) && !Nest.open(d)
                && p.getPos().distanceTo(run.start()) < 1.0 && p.getY() > level + NestRun.UP - 2);
            if (!ok) {
                return;
            }
            // ---- the way, as it was built
            run.finish();
            eater = run.eater();
            BlockPos start = BlockPos.ofFloored(run.start()), hall = BlockPos.ofFloored(run.hall()), mid = BlockPos.ofFloored(run.middle());
            Set<BlockPos> way = walk(start, start.offset(spot.out(), 70), 80, true, spot.out());
            boolean barrel = false, pale = false;
            for (BlockPos q : BlockPos.iterate(hall.add(-5, 0, -5), hall.add(5, 1, 5))) {
                barrel |= plane.getBlockState(q).isOf(Blocks.BARREL);
            }
            pale = !plane.getEntitiesByClass(RiftEntity.class, new Box(hall).expand(6.0), r -> r.getKind() == RiftEntity.WAY_OUT).isEmpty();
            int pests = plane.getEntitiesByClass(WanderingNightmareEntity.class, new Box(start, hall).expand(12.0), w -> w.isWeak()).size();
            Dreamrift.LOG.info("SELFTEST note: the way has " + run.columns().size() + " columns, " + way.size() + " spots walked, " + pests + " pests; the round floor " + run.floor().size());
            Dreamrift.LOG.info("SELFTEST note: the nest was built in " + run.took() + " ms, of " + run.size() + " blocks, with " + run.swept() + " in the way of it: " + run.sweptOf());
            check("the nest hangs in empty air: nothing of the plane was in the way of it", run.swept() == 0);
            check("behind the maw: a start, four rooms out of other dreams with ways between them, a hall with a barrel and a pale rift; all of it can be walked, leaping the steps that are missing",
                way.contains(hall) && way.contains(mid) && barrel && pale && pests == NestRun.ROOMS - 1 && run.columns().size() > 500 && run.phase() == NestRun.WAY);
            check("at the end is the round floor, and on it the Eater, asleep, whom nothing wakes but a step onto its floor", eater != null && eater.asleep() && eater.getPos().distanceTo(run.middle()) < 0.5
                && run.floor().size() > 550 && !eater.damage(plane.getDamageSources().playerAttack(p), 50.0F) && eater.getHealth() == eater.getMaxHealth());
            // ---- the way falls behind
            BlockPos in = start.offset(spot.out(), 40);
            for (BlockPos q : way) {
                if (run.along(q.getX() + 0.5, q.getZ() + 0.5) == 40) {
                    in = q;
                }
            }
            stand(in.getX() + 0.5, in.getY(), in.getZ() + 0.5);
        });
        after(80, () -> {
            if (!ok) {
                return;
            }
            BlockPos start = BlockPos.ofFloored(run.start());
            boolean fell = plane.getBlockState(start.down()).isAir() && plane.getBlockState(start.offset(spot.out(), 14).down()).isAir() && run.front() == 40 && run.fallen() > 100;
            boolean stands = !plane.getBlockState(p.getBlockPos().down()).isAir() && !plane.getBlockState(BlockPos.ofFloored(run.hall()).down()).isAir();
            int behind = 0;
            for (int[] c : run.columns().subList(0, run.fallen())) {
                behind = Math.max(behind, c[0]);
            }
            Dreamrift.LOG.info("SELFTEST note: fallen " + run.fallen() + " columns, the furthest of them " + behind + " along, the foremost walker at " + run.front());
            check("what is ten blocks behind the foremost walker falls into the void; what is nearer, and the hall, stands", fell && stands && behind == 40 - NestRun.BEHIND - 1);
            // ---- a fall out of the nest: the mantle catches its wearer, and they are out of the nest
            d().mantled = 1;
            p.teleport(plane, p.getX(), run.start().y - 20.0, p.getZ(), 0.0F, 0.0F);
        });
        after(10, () -> {
            if (!ok) {
                return;
            }
            Dreamer d = d();
            check("one who falls out of the nest in the mantle is set down on the threshold, awake to the dream still, and the mantle has done its catching for this sleep", SleepManager.isDreaming(p)
                && p.getPos().distanceTo(spot.back()) < 1.0 && d.mantled == 0 && NestRun.of(p.getUuid()) == null && NestRun.at(spot) == run);
            // ---- in again, beside no one: the start is gone, and so the run is too when it is found empty; a new one is built
            fed();
        });
        after(230, () -> {
            if (!ok) {
                return;
            }
            check("a nest no one is left in is as it was before anyone came", NestRun.at(spot) == null && plane.getBlockState(BlockPos.ofFloored(run.hall()).down()).isAir() && eater.isRemoved());
            Plane.step(p, maw);
            run = NestRun.of(p.getUuid());
            ok = run != null;
            if (!ok) {
                check("the nest is built anew for the next who comes", false);
                return;
            }
            run.finish();
            eater = run.eater();
            NestRun.still = true;
            p.getInventory().clear();
            // ---- onto the round floor
            Vec3d hall = run.hall();
            stand(hall.x, hall.y, hall.z);
        });
        after(10, () -> {
            if (!ok) {
                return;
            }
            check("in the hall the Eater sleeps on", run.phase() == NestRun.WAY && eater.asleep());
            BlockPos underHall = BlockPos.ofFloored(run.hall()).down();
            check("nor can the nest itself, while it stands", !p.interactionManager.tryBreakBlock(underHall) && !plane.getBlockState(underHall).isAir() && Nest.kept(underHall));
            check("the nest holds its own ground awake to its far end, whatever the server sees of it", plane.shouldTickEntity(BlockPos.ofFloored(run.middle()))
                && plane.shouldTickEntity(BlockPos.ofFloored(run.spotAt(NestRun.FLOOR + NestRun.FLOOR_R, 0, 0))) && plane.shouldTickEntity(BlockPos.ofFloored(run.spotAt(NestRun.FLOOR, NestRun.FLOOR_R, 0)))
                && plane.shouldTickEntity(BlockPos.ofFloored(run.spotAt(0, 0, 0))));
            Vec3d mid = run.middle();
            stand(mid.x - spot.out().getOffsetX() * 9.0, mid.y, mid.z - spot.out().getOffsetZ() * 9.0);
            starsBefore = Stars.stars(d());
        });
        after(10, () -> {
            if (!ok) {
                return;
            }
            life = eater.getHealth();
            check("a step onto the round floor wakes it: with its full life, at its first strength", run.phase() == NestRun.FIGHT && !eater.asleep() && life == NestRun.LIFE && eater.level() == 1
                && Sonnik.knows(d(), "eater"));
            // ---- its hide
            boolean fall = eater.damage(plane.getDamageSources().fall(), 100.0F);
            eater.damage(plane.getDamageSources().playerAttack(p), 40.0F);
            float afterBlow = eater.getHealth();
            check("its hide turns three quarters of a blow, and nothing harms it but a blow; whoever struck it is one of those who fought", !fall && Math.abs(life - afterBlow - 40.0F * NestRun.HIDE) < 0.01F
                && run.fighters().contains(p.getUuid()));
            // ---- the seed
            p.setStackInHand(Hand.MAIN_HAND, new ItemStack(ModItems.NIGHTMARE_SEED, 3));
            eater.interact(p, Hand.MAIN_HAND);
            boolean stunned = eater.stunned() && countItem(ModItems.NIGHTMARE_SEED) == 2;
            eater.interact(p, Hand.MAIN_HAND);
            boolean notTwice = countItem(ModItems.NIGHTMARE_SEED) == 2;
            eater.timeUntilRegen = 0;
            eater.damage(plane.getDamageSources().playerAttack(p), 40.0F);
            check("a seed of nightmare put into its mouth stuns it, one seed at a time; while it is stunned a blow lands whole", stunned && notTwice && Math.abs(afterBlow - eater.getHealth() - 40.0F) < 0.01F);
            life = eater.getHealth();
        });
        after(NestRun.STUN_SEED + 10, () -> {
            if (!ok) {
                return;
            }
            boolean awake = !eater.stunned() && !eater.asleep();
            eater.interact(p, Hand.MAIN_HAND);
            Dreamrift.LOG.info("SELFTEST note: eater awake " + awake + " seeds " + countItem(ModItems.NIGHTMARE_SEED) + " stunned " + eater.stunned() + " age " + eater.age + " alive " + eater.isAlive() + " removed " + eater.isRemoved());
            check("it comes to after eight seconds, and will not take another seed at once", awake && countItem(ModItems.NIGHTMARE_SEED) == 2 && !eater.stunned());
            // the way back is gone by now
            BlockPos bridge = BlockPos.ofFloored(run.hall()).offset(spot.out(), NestRun.HALL_R + 3).down();
            check("a few breaths after it wakes the way back to the hall is gone", plane.getBlockState(bridge).isAir());
            // ---- it bites the floor
            fellBefore = run.floor().size();
            run.bite(p.getX(), p.getZ());
        });
        after(5, () -> {
            if (!ok) {
                return;
            }
            check("the place it will bite smokes first, and is still there", run.floor().size() == fellBefore && !plane.getBlockState(p.getBlockPos().down()).isAir() && eater.jaw() > 0.5F);
        });
        after(NestRun.BITE_WARNS + 5, () -> {
            if (!ok) {
                return;
            }
            int bitten = fellBefore - run.floor().size();
            BlockPos mid = BlockPos.ofFloored(run.middle()).down();
            boolean core = true;
            for (BlockPos q : BlockPos.iterate(mid.add(-2, 0, -2), mid.add(2, 0, 2))) {
                core &= !plane.getBlockState(q).isAir();
            }
            boolean through = true;
            for (int y = 1; y < 30; y++) {
                through &= plane.getBlockState(p.getBlockPos().down(y)).isAir();
            }
            check("a bite goes through floor and basket: under it there is nothing down to the void", through);
            Dreamrift.LOG.info("SELFTEST note: the Eater bit " + bitten + " blocks of floor out from under the dreamer");
            check("then it is gone, floor and what was under it, a piece five blocks across; the middle of the floor it leaves", bitten >= 15 && bitten <= 25 && plane.getBlockState(p.getBlockPos().down()).isAir()
                && plane.getBlockState(p.getBlockPos().down(2)).isAir() && core);
            // ---- one who has come down inside the basket falls through it
            d().mantled = 0;
            BlockPos inside = null;
            // (there are holes in the basket: the first spot of its bottom that is none)
            for (int n = 0; n < 60 && inside == null; n++) {
                BlockPos q = BlockPos.ofFloored(run.spotAt(NestRun.FLOOR + 3 - n % 6, -5 + n / 6, -5 - n % 7));
                inside = plane.getBlockState(q).isAir() && plane.getBlockState(q.up()).isAir() && !plane.getBlockState(q.down()).isAir() ? q : null;
            }
            hollow = inside;
            if (inside != null) {
                p.teleport(plane, inside.getX() + 0.5, inside.getY(), inside.getZ() + 0.5, 0.0F, 0.0F);
                p.setOnGround(true);
            }
        });
        after(2, () -> {
            if (!ok) {
                return;
            }
            check("one who has come down inside the basket finds no floor there: it gives way", hollow != null && plane.getBlockState(hollow.down()).isAir() && SleepManager.isDreaming(p));
            // ---- what hangs from its long teeth is shot down
            Vec3d by = run.spotAt(NestRun.FLOOR - 2, 2, 1);
            stand(by.x, by.y, by.z);
            hung = run.hung().size();
            life = eater.getHealth();
            BlockPos lamp = run.hung().stream().filter(q -> !plane.getBlockState(q).isOf(ModBlocks.DREAM_MOBILE) && !plane.getBlockState(q).isAir()).findFirst().orElse(null);
            check("lamps and mobiles hang from the nine long teeth", hung == 9 && lamp != null);
            if (lamp != null) {
                eater.refreshPositionAndAngles(lamp.getX() + 0.5, run.middle().y, lamp.getZ() + 0.5, 0.0F, 0.0F);
                shoot(lamp);
            }
        });
        after(60, () -> {
            if (!ok) {
                return;
            }
            Dreamrift.LOG.info("SELFTEST note: a lamp fell: " + (life - eater.getHealth()) + " hurt, stunned " + eater.stunned() + ", " + run.hung().size() + " hang still");
            check("a lamp whose chain an arrow has cut falls on the one under it: it is hurt, hide or no hide, and stunned", run.hung().size() == hung - 1 && Math.abs(life - eater.getHealth() - NestRun.LAMP_HURTS) < 0.01F && eater.stunned());
        });
        after(NestRun.LAMP_STUNS + 10, () -> {
            if (!ok) {
                return;
            }
            life = eater.getHealth();
            boolean awake = !eater.stunned();
            BlockPos mobile = run.hung().stream().filter(q -> plane.getBlockState(q).isOf(ModBlocks.DREAM_MOBILE)).findFirst().orElse(null);
            check("it comes to after three seconds", awake && mobile != null);
            if (mobile != null) {
                shoot(mobile);
            }
        });
        after(8, () -> {
            if (!ok) {
                return;
            }
            check("a mobile that is shot down rings, and it stands and listens, unhurt", eater.stunned() && eater.getHealth() == life && run.hung().size() == hung - 2);
        });
        after(NestRun.MOBILE_STUNS + 5, () -> {
            if (!ok) {
                return;
            }
            Vec3d back = run.middle();
            eater.refreshPositionAndAngles(back.x, back.y, back.z, 0.0F, 0.0F);
            // ---- it feeds on dreams
            Vec3d mid2 = run.middle();
            stand(mid2.x + spot.out().getOffsetX() * 6.0, mid2.y, mid2.z + spot.out().getOffsetZ() * 6.0);
            p.getInventory().clear();
            p.getInventory().insertStack(new ItemStack(ModItems.DREAM, 5));
            ItemStack vial = new ItemStack(ModItems.DREAM_VIAL);
            DreamVialItem.setDreams(vial, 20);
            p.getInventory().insertStack(vial);
            float before = eater.getHealth();
            int had = run.feed(p);
            int inVial = 0;
            for (int i = 0; i < p.getInventory().size(); i++) {
                ItemStack s = p.getInventory().getStack(i);
                inVial += s.isOf(ModItems.DREAM_VIAL) ? DreamVialItem.dreams(s) : 0;
            }
            check("it feeds on the dreams a fighter carries, eight at a time, the loose ones first and then out of the vial, and each heals it", had == NestRun.SIP && countItem(ModItems.DREAM) == 0
                && inVial == 17 && Math.abs(eater.getHealth() - before - NestRun.SIP * NestRun.SIP_HEALS) < 0.01F);
            p.getInventory().clear();
            check("one who carries none it gets nothing from", run.feed(p) == 0);
            // ---- it swallows
            life = eater.getHealth();
            run.swallow(p);
        });
        after(5, () -> {
            if (!ok) {
                return;
            }
            List<BlockPos> seams = run.seamsOf(p.getUuid());
            BlockPos at = p.getBlockPos();
            boolean reached = true;
            for (BlockPos seam : seams) {
                reached &= java.util.Arrays.stream(Direction.values()).anyMatch(w -> open(seam.offset(w)) && open(seam.offset(w, 2)) && seam.offset(w, 2).getManhattanDistance(at) < seam.getManhattanDistance(at));
            }
            check("nothing of what lies about in there stands before a seam", reached && open(at) && open(at.up()));
            boolean shut = true;
            for (Direction dir : Direction.values()) {
                BlockPos q = at;
                for (int n = 0; n < 8 && !plane.getBlockState(q).isOf(ModBlocks.BELLY_WALL) && !plane.getBlockState(q).isOf(ModBlocks.BELLY_SEAM); n++) {
                    q = q.offset(dir);
                }
                shut &= plane.getBlockState(q).isOf(ModBlocks.BELLY_WALL) || plane.getBlockState(q).isOf(ModBlocks.BELLY_SEAM);
            }
            check("the one it swallows is in a small dream inside it, shut on every side, with three seams in its walls", run.swallowed(p.getUuid()) && seams.size() == NestRun.SEAMS && shut
                && run.prey().isEmpty());
            p.interactionManager.tryBreakBlock(seams.get(0));
            p.interactionManager.tryBreakBlock(seams.get(1));
            boolean still = run.swallowed(p.getUuid()) && run.seamsOf(p.getUuid()).size() == 1;
            p.interactionManager.tryBreakBlock(seams.get(2));
            BlockPos out = p.getBlockPos();
            Dreamrift.LOG.info("SELFTEST note: burst still " + still + " swallowed " + run.swallowed(p.getUuid()) + " standable " + standable(out) + " floor " + run.floor().contains(out.down()) + " hurt " + (life - eater.getHealth()) + " stunned " + eater.stunned() + " seam " + plane.getBlockState(seams.get(0)) + " left " + run.seamsOf(p.getUuid()).size() + " at " + out);
            check("two seams torn, one is still inside; the third torn, the small dream bursts: one is out on the floor that is left, and the Eater is hurt, hide or no hide, and stunned", still
                && !run.swallowed(p.getUuid()) && standable(out) && run.floor().contains(out.down()) && Math.abs(life - eater.getHealth() - NestRun.BURST_HURTS) < 0.01F && eater.stunned()
                && plane.getBlockState(seams.get(0)).isAir());
            // ---- out of it by a way that does not lead through its seams
            run.swallow(p);
            still = run.swallowed(p.getUuid());
            com.windykindy49.dreamrift.core.SleepManager.move(p, plane, out.getX() + 0.5, out.getY(), out.getZ() + 0.5, 0.0F, 0.0F);
            check("it can swallow one again", still);
        });
        after(3, () -> {
            if (!ok) {
                return;
            }
            check("and whoever has got out by some other way is not digested any more", !run.swallowed(p.getUuid()));
            // ---- it falls
            d().counters.remove(Nest.WINS);
            p.getInventory().clear();
            eater.timeUntilRegen = 0;
            eater.damage(plane.getDamageSources().playerAttack(p), 5000.0F);
        });
        after(30, () -> {
            if (!ok) {
                return;
            }
            Dreamer d = d();
            int onirite = countItem(ModItems.MATURE_ONIRITE);
            boolean page = false;
            for (NbtElement e : d.pending) {
                page |= e instanceof NbtCompound c && c.getString("id").equals("dreamrift:story_page");
            }
            check("the Eater is beaten: the first time it leaves its heart and a page of the story, for the waking; ripe onirite, one to three, in the hand at once", run.phase() == NestRun.OVER && !eater.isAlive()
                && pending(ModItems.EATER_HEART) && page && onirite >= 1 && onirite <= 3 && d.count(Nest.WINS) == 1 && countItem(ModItems.EATER_HEART) == 0);
            check("the first Eater beaten is a star for the constellations, and its things are known", Stars.stars(d) == starsBefore + 1 && d.known.contains("starred.boss.eater") && Sonnik.knows(d, "eater_things"));
            check("and whoever beat it is a Weaver from then on", d.rank == Dreamer.RANK_WEAVER && Sonnik.knows(d, "weaver"));
            // what it leaves after the first time, and a thing one has already
            p.getInventory().insertStack(new ItemStack(ModItems.SLEEPWALKER_MASK));
            int hearts = 0, trophies = 0, masks = 0, mantles = 0, fangs = 0, essences = 0;
            for (int n = 0; n < 200; n++) {
                for (ItemStack s : NestRun.loot(p, plane, run.middle())) {
                    hearts += s.isOf(ModItems.EATER_HEART) ? 1 : 0;
                    trophies += s.isOf(ModItems.NIGHTMARE_TROPHY) ? s.getCount() : 0;
                    masks += s.isOf(ModItems.SLEEPWALKER_MASK) ? 1 : 0;
                    mantles += s.isOf(ModItems.WEAVER_MANTLE) ? 1 : 0;
                    fangs += s.isOf(ModItems.EATER_FANG) ? 1 : 0;
                    essences += s.isOf(ModItems.DREAM_ESSENCE) ? 1 : 0;
                }
            }
            // the first victory may itself have left a mantle or a fang for the waking: then those too come as trophies
            boolean hadMantle = pending(ModItems.WEAVER_MANTLE) || countItem(ModItems.WEAVER_MANTLE) > 0, hadFang = pending(ModItems.EATER_FANG) || countItem(ModItems.EATER_FANG) > 0;
            int again = 60 + (hadMantle ? 50 : 0) + (hadFang ? 40 : 0);
            Dreamrift.LOG.info("SELFTEST note: of two hundred later victories: trophies " + trophies + ", mantles " + mantles + ", fangs " + fangs + ", essences " + essences);
            check("after the first time there is no heart but three trophies; a thing one has already comes as a trophy; the mantle falls about one time in four, the fang one in five, an essence three in ten",
                hearts == 0 && masks == 0 && Math.abs(trophies - 600 - again) <= 30 && (hadMantle ? mantles == 0 : mantles >= 30 && mantles <= 72)
                    && (hadFang ? fangs == 0 : fangs >= 22 && fangs <= 60) && essences >= 38 && essences <= 84);
            p.getInventory().clear();
            // ---- what is left of the nest may be taken apart; the threshold under it may not
            BlockPos woven = BlockPos.ofFloored(run.spotAt(NestRun.FLOOR + NestRun.FLOOR_R + 1, 0, -2));
            boolean stood = !plane.getBlockState(woven).isAir();
            check("once the Eater is beaten its nest can be taken apart, and not before; the threshold cannot", stood && !Nest.kept(woven) && p.interactionManager.tryBreakBlock(woven) && plane.getBlockState(woven).isAir()
                && Nest.kept(spot.middle()));
            // ---- and out
            List<RiftEntity> pale = plane.getEntitiesByClass(RiftEntity.class, new Box(BlockPos.ofFloored(run.middle())).expand(3.0), r -> r.getKind() == RiftEntity.WAY_OUT);
            boolean rift = pale.size() == 1;
            if (rift) {
                Plane.step(p, pale.get(0));
            }
            check("where it lay a pale rift leads back to the threshold", rift && p.getPos().distanceTo(spot.back()) < 1.0 && NestRun.of(p.getUuid()) == null);
        });
        after(130, () -> {
            if (!ok) {
                return;
            }
            check("and the nest is as it was before anyone came", NestRun.at(spot) == null && plane.getBlockState(BlockPos.ofFloored(run.middle()).down()).isAir());
            NestRun.still = false;
            // ---- the mantle on the plane, and the stream stood on last
            Dreamer d = d();
            BlockPos on = PlaneField.nearestStream(spot.bank().getX(), spot.bank().getZ(), 20);
            stand(on.getX() + 0.5, on.getY() + 1.0, on.getZ() + 0.5);
        });
        after(25, () -> {
            if (!ok) {
                return;
            }
            Dreamer d = d();
            boolean kept = d.lastStream != null && d.lastStream.getX() == p.getBlockX() && d.lastStream.getZ() == p.getBlockZ();
            BlockPos last = d.lastStream;
            d.mantled = 2;
            p.teleport(plane, p.getX() + 40.0, PlaneField.fallBelow(p.getBlockX() + 40, p.getBlockZ()) - 3.0, p.getZ(), 0.0F, 0.0F);
            ok = kept && last != null;
            if (!ok) {
                check("the stream a walker stood on last is kept", false);
            }
        });
        after(5, () -> {
            if (!ok) {
                return;
            }
            Dreamer d = d();
            check("a fall into the void of the plane does not wake the wearer of the mantle: they are back on the stream they stood on last, and it has one catch fewer in it", SleepManager.isDreaming(p)
                && d.mantled == 1 && d.lastStream != null && Math.abs(p.getX() - (d.lastStream.getX() + 0.5)) < 0.1 && Math.abs(p.getY() - (d.lastStream.getY() + 1.0)) < 0.1);
            d.mantled = 0;
            p.teleport(plane, p.getX() + 40.0, PlaneField.FALL_BELOW - 3.0, p.getZ(), 0.0F, 0.0F);
        });
        after(5, () -> {
            if (!ok) {
                return;
            }
            check("with no catch left in it, or without it, a fall wakes as it always did", !SleepManager.isAsleep(p) && p.hasStatusEffect(ModEffects.WEARINESS));
            check("what the Eater left is in the hands of the one who has woken", countItem(ModItems.EATER_HEART) == 1 && countItem(ModItems.STORY_PAGE) == 1 && d().pending.isEmpty());
            // ---- the things: what is worn at lying down counts for the sleep
            Dreamer d = d();
            p.getInventory().clear();
            p.removeStatusEffect(ModEffects.WEARINESS);
            p.equipStack(EquipmentSlot.HEAD, new ItemStack(ModItems.SLEEPWALKER_MASK));
            p.equipStack(EquipmentSlot.CHEST, new ItemStack(ModItems.WEAVER_MANTLE));
            d.counters.put(Nest.WINS, 2);
            sleepAndGoOut();
        });
        after(30, () -> {
            if (!ok) {
                return;
            }
            Dreamer d = d();
            check("one who lies down in the mask and the mantle has them for that sleep: the mantle with as many catches as it has levels", d.masked && d.mantled == 2 && EaterItems.level(p) == 2
                && Sonnik.knows(d, "eater_things"));
            Plane.enter(p, d);
        });
        after(70, () -> {
            if (!ok) {
                return;
            }
            Dreamer d = d();
            SleepingBodyEntity body = SleepManager.body(p.getUuid());
            Dreamrift.LOG.info("SELFTEST note: the masked one came out onto the plane at " + p.getPos() + " in " + p.getWorld().getRegistryKey().getValue() + ", the body lies at " + body.getPos());
            stand(p.getX() + 12.0, level + 1.0, p.getZ());
            bodyFar = Math.hypot(body.getX() - p.getX(), body.getZ() - p.getZ());
            bodyFromX = body.getX();
            bodyFromZ = body.getZ();
            boolean led = EaterItems.lead(p, d);
            double want = Math.atan2(p.getZ() - body.getZ(), p.getX() - body.getX());
            ok = led && body.isWalking() && body.pace == 3;
            check("the body of one who sleeps in the mask gets up and goes towards where they stand on the plane, the faster the more the mask has grown", ok);
        });
        after(40, () -> {
            if (!ok) {
                return;
            }
            Dreamer d = d();
            SleepingBodyEntity body = SleepManager.body(p.getUuid());
            double gone = Math.hypot(body.getX() - bodyFromX, body.getZ() - bodyFromZ), left = Math.hypot(body.getX() - p.getX(), body.getZ() - p.getZ());
            Dreamrift.LOG.info("SELFTEST note: the masked body has gone " + gone + " in forty ticks and has " + left + " to go");
            // (one comes out onto the plane over one's body where a stream is near, and at the nearest stream where none is: so how far the body has to go is as it falls out)
            check("it gets nearer", gone > 1.5 && left < bodyFar - 1.5);
            // ---- the fang
            p.getInventory().clear();
            p.setStackInHand(Hand.MAIN_HAND, new ItemStack(ModItems.EATER_FANG));
            WanderingNightmareEntity pest = ModEntities.WANDERING_NIGHTMARE.create(plane);
            pest.refreshPositionAndAngles(p.getX() + 1.5, p.getY(), p.getZ(), 0.0F, 0.0F);
            pest.weaken(p.getBlockPos());
            plane.spawnEntity(pest);
            // the fang is of the second level here: a creature has three dreams in it
            int[] got = new int[5];
            for (int n = 0; n < 5; n++) {
                pest.setHealth(pest.getMaxHealth());
                pest.timeUntilRegen = 0;
                p.attack(pest);
                got[n] = countItem(ModItems.DREAM);
            }
            Dreamrift.LOG.info("SELFTEST note: the fang drew " + java.util.Arrays.toString(got) + " dreams in five blows, level " + EaterItems.level(p));
            check("every blow of the fang in a dream takes a dream out of what it lands on, and a creature has one more in it than the fang has levels", got[0] == 1 && got[1] == 2 && got[2] == 3
                && got[3] == 3 && got[4] == 3 && EaterItems.Fang.holds(1) == 2 && EaterItems.Fang.holds(3) == 4);
            p.getInventory().clear();
            p.setStackInHand(Hand.MAIN_HAND, new ItemStack(ModItems.EATER_FANG));
            ItemStack theirs = new ItemStack(ModItems.DREAM, 3);
            int drained = NestRun.drain(p, 2);
            p.getInventory().insertStack(theirs);
            ItemStack vialOf = new ItemStack(ModItems.DREAM_VIAL);
            DreamVialItem.setDreams(vialOf, 10);
            p.getInventory().insertStack(vialOf);
            int first = NestRun.drain(p, 2), second = NestRun.drain(p, 2), inVial = 0;
            for (int i = 0; i < p.getInventory().size(); i++) {
                ItemStack st = p.getInventory().getStack(i);
                inVial += st.isOf(ModItems.DREAM_VIAL) ? DreamVialItem.dreams(st) : 0;
            }
            check("from a dreamer it is the dreams they carry that go, loose ones first and then out of the vial", drained == 0 && first == 2 && second == 2 && countItem(ModItems.DREAM) == 0
                && inVial == 9);
            pest.discard();
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
        });
        after(10, () -> {
            // tidying up
            calm = false;
            NestRun.still = false;
            NestRun.reset();
            if (spot != null) {
                force(spot.middle().getX(), spot.middle().getZ(), 8, false);
            }
            Dreamer d = d();
            d.rank = rankBefore;
            d.places.clear();
            if (places != null) {
                d.places.putAll(places);
            }
            d.memory = new NbtCompound();
            d.pending = new NbtList();
            d.counters.remove(Nest.WINS);
            d.counters.remove("stars");
            d.counters.remove("stars_earned");
            d.known.removeIf(k -> k.startsWith("starred.") || k.startsWith("story."));
            Stars.sync(p);
            p.equipStack(EquipmentSlot.HEAD, ItemStack.EMPTY);
            p.equipStack(EquipmentSlot.CHEST, ItemStack.EMPTY);
            p.getInventory().clear();
            p.getInventory().readNbt(put[0]);
            p.clearStatusEffects();
            p.setHealth(20.0F);
            p.teleport(ow, home.getX() + 0.5, Y, home.getZ() + 0.5, 0.0F, 0.0F);
            DevSelfTest.day();
        });
    }
}
