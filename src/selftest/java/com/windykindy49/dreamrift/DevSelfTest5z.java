package com.windykindy49.dreamrift;

import static com.windykindy49.dreamrift.DevSelfTest.Y;
import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.d;
import static com.windykindy49.dreamrift.DevSelfTest.ow;
import static com.windykindy49.dreamrift.DevSelfTest.p;

import com.windykindy49.dreamrift.core.DayDiary;
import com.windykindy49.dreamrift.core.DiaryEvents;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.core.Loom;
import com.windykindy49.dreamrift.core.Snapshot;
import com.windykindy49.dreamrift.core.Visits;
import com.windykindy49.dreamrift.plane.Nights;
import com.windykindy49.dreamrift.plane.PlaneField;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** Ground that lies where chance has put it: no piece of it lies over another, neither on the plane nor in a dream, however much a dream has to hold; and one can walk to all of it. */
public final class DevSelfTest5z {
    private static final BlockState BED = Blocks.PURPLE_BED.getDefaultState().with(BedBlock.FACING, Direction.NORTH);
    private static final int PLANES = 30, DREAMS = 60;
    private static final Map<Long, Visits.Place> places = new HashMap<>();
    private static final List<NbtCompound> diary = new ArrayList<>();
    private static final List<NbtCompound> shots = new ArrayList<>();
    private static NbtElement isles;
    private static String essence, nightmare;
    private static int over, worst, paths, lost, islets, done;
    private static long told;

    private DevSelfTest5z() {
    }

    static void script(MinecraftServer server) {
        after(1, () -> {
            long salt = PlaneField.salt;
            int all = 0, lie = 0, near = 0, kinds = 0;
            try {
                for (long n = 1; n <= PLANES; n++) {
                    PlaneField.salt = n * 7919L;
                    // (the mazes lie only far up the streams)
                    int wide = n <= 5 ? 2700 : 1600;
                    List<PlaneField.Island> is = PlaneField.islands(-wide, -wide, wide, wide);
                    all += is.size();
                    for (int i = 0; i < is.size(); i++) {
                        PlaneField.Island a = is.get(i);
                        kinds |= 1 << a.kind();
                        for (int j = i + 1; j < is.size(); j++) {
                            PlaneField.Island b = is.get(j);
                            double dx = b.x() - a.x(), dz = b.z() - a.z(), far = Math.sqrt(dx * dx + dz * dz);
                            if (far > (a.radius() + b.radius()) * 1.1 + 4.0) {
                                continue;
                            }
                            boolean both = false, close = false;
                            for (BlockPos q : BlockPos.iterate(a.x() - 20, 0, a.z() - 20, a.x() + 20, 0, a.z() + 20)) {
                                if (a.covers(q.getX(), q.getZ())) {
                                    both |= b.covers(q.getX(), q.getZ());
                                    close |= b.covers(q.getX() + 1, q.getZ()) || b.covers(q.getX() - 1, q.getZ()) || b.covers(q.getX(), q.getZ() + 1) || b.covers(q.getX(), q.getZ() - 1);
                                }
                            }
                            lie += both ? 1 : 0;
                            near += close ? 1 : 0;
                        }
                    }
                }
            } finally {
                PlaneField.salt = salt;
            }
            Dreamrift.LOG.info("SELFTEST note: ground: " + PLANES + " planes, islands " + all + ", pairs that lie over one another " + lie + ", that touch " + near + ", kinds " + Integer.bitCount(kinds));
            check("no island of the plane lies over another, or against one", all > 1000 && lie == 0 && near == 0);
            check("and there are islands of every kind yet", Integer.bitCount(kinds) == 11);
        });
        after(2, () -> {
            Dreamer d = d();
            places.clear();
            places.putAll(d.places);
            diary.clear();
            diary.addAll(d.diary);
            isles = d.memory.get(Loom.ISLES_KEY);
            essence = d.essence;
            nightmare = d.nightmare;
            // three houses to be remembered by: one low and wide, one tall, one on a hill
            shots.clear();
            for (int k = 0; k < 3; k++) {
                BlockPos at = new BlockPos(40 + k * 24, Y, -40);
                for (BlockPos q : BlockPos.iterate(at.add(-5, 0, -5), at.add(5, 3 + k * 2, 5))) {
                    boolean wall = Math.max(Math.abs(q.getX() - at.getX()), Math.abs(q.getZ() - at.getZ())) == 5, door = q.getX() == at.getX() && q.getY() < at.getY() + 2;
                    ow.setBlockState(q, wall && !door ? Blocks.OAK_PLANKS.getDefaultState() : Blocks.AIR.getDefaultState(), 2);
                }
                shots.add(Snapshot.capture(ow, at, Visits.RADIUS, 4, 8));
                for (BlockPos q : BlockPos.iterate(at.add(-5, 0, -5), at.add(5, 3 + k * 2, 5))) {
                    ow.setBlockState(q, Blocks.AIR.getDefaultState(), 2);
                }
            }
            over = worst = paths = lost = islets = done = 0;
            told = System.nanoTime();
        });
        for (int n = 0; n < 5; n++) {
            int k = n;
            after(1, () -> bedroom(server, k));
        }
        for (int n = 0; n < DREAMS; n++) {
            int k = n;
            after(1, () -> dream(server, k));
        }
        after(1, () -> {
            Dreamer d = d();
            d.places.clear();
            d.places.putAll(places);
            d.diary.clear();
            d.diary.addAll(diary);
            if (isles == null) {
                d.memory.remove(Loom.ISLES_KEY);
            } else {
                d.memory.put(Loom.ISLES_KEY, isles);
            }
            d.essence = essence;
            d.nightmare = nightmare;
            Nights.forced = -1;
            DreamWorld.LAID = null;
            Dreamrift.LOG.info("SELFTEST note: ground: " + done + " dreams in " + (System.nanoTime() - told) / 1000000L + " ms, paths " + paths + ", of them without a way on foot " + lost + "; blocks laid over another piece " + over
                + ", most in one dream " + worst);
            check("in " + DREAMS + " dreams as full as they get no piece of ground lies over another", done == DREAMS && over == 0);
            check("and one can walk to every one of them", paths > DREAMS * 3 && lost == 0);
            p.teleport(ow, 0.5, Y, 0.5, 0.0F, 0.0F);
            p.setVelocity(Vec3d.ZERO);
            p.clearStatusEffects();
            p.setHealth(20.0F);
        });
    }

    /** What people sleep in: a carpet from wall to wall, a floor and a roof of slabs, slabs under foot and glass overhead, a trodden path under glass, a closet; and more trophies than the ring about the bed has room for. */
    private static void bedroom(MinecraftServer server, int kind) {
        Dreamer d = d();
        BlockPos at = new BlockPos(40, Y + 2, 40);
        int wx = kind == 4 ? 2 : 4, wz = kind == 4 ? 3 : 4;
        BlockState low = Blocks.SPRUCE_SLAB.getDefaultState(), high = low.with(net.minecraft.block.SlabBlock.TYPE, net.minecraft.block.enums.SlabType.TOP);
        BlockState floor = kind == 1 ? high : kind == 2 ? low : kind == 3 ? Blocks.DIRT_PATH.getDefaultState() : Blocks.OAK_PLANKS.getDefaultState();
        BlockState roof = kind == 1 ? high : kind == 2 || kind == 3 ? Blocks.GLASS.getDefaultState() : Blocks.OAK_PLANKS.getDefaultState();
        for (BlockPos q : BlockPos.iterate(at.add(-6, -1, -6), at.add(6, 4, 6))) {
            int dx = Math.abs(q.getX() - at.getX()), dy = q.getY() - at.getY(), dz = Math.abs(q.getZ() - at.getZ() - 1);
            boolean in = dx < wx && dz < wz, wall = !in && dx <= wx && dz <= wz;
            ow.setBlockState(q, dy == -1 ? in ? floor : Blocks.GRASS_BLOCK.getDefaultState() : wall && dy < 3 ? Blocks.OAK_PLANKS.getDefaultState() : dy == 3 && (in || wall) ? roof
                : in && dy == 0 && (kind == 0 || kind == 4) ? Blocks.WHITE_CARPET.getDefaultState() : Blocks.AIR.getDefaultState(), 2 | 16);
        }
        NbtCompound was = d.bedroom;
        d.bedroom = Snapshot.capture(ow, at, 5, 1, 5);
        List<String> won = new ArrayList<>(d.known.stream().filter(e -> e.startsWith("trophy.")).toList()), all = new ArrayList<>();
        d.known.removeAll(won);
        for (String e : new String[]{"minecraft:wither", "minecraft:ender_dragon", "minecraft:warden", "minecraft:elder_guardian", "dreamrift:night_terror", "dreamrift:hotel_manager", "dreamrift:bed_bogey", "dreamrift:waking_double",
            "dreamrift:deep_insomnia"}) {
            all.add("trophy." + e);
        }
        d.known.addAll(all);
        d.places.clear();
        d.diary.clear();
        d.memory.remove(Loom.ISLES_KEY);
        d.essence = null;
        d.nightmare = "";
        Nights.forced = 0;
        DreamWorld.Built made = DreamWorld.build(server, d, 91L + kind, BED, p);
        ServerWorld dw = DreamWorld.world(server);
        BlockPos o = DreamWorld.origin(d.plot);
        Vec3d in = made.spawn().subtract(Vec3d.ofBottomCenter(o));
        int pillars = 0, cells = 0, cut = 0;
        java.util.Set<BlockPos> on = com.windykindy49.dreamrift.core.PlayerDreams.reach(dw, List.of(BlockPos.ofFloored(made.spawn())), o);
        for (BlockPos q : BlockPos.iterate(o.add(-6, -1, -6), o.add(6, 3, 7))) {
            pillars += dw.getBlockState(q).isOf(Blocks.QUARTZ_PILLAR) ? 1 : 0;
            boolean room = Math.abs(q.getX() - o.getX()) < wx && Math.abs(q.getZ() - o.getZ() - 1) < wz && q.getY() >= o.getY() && q.getY() < o.getY() + 2;
            if (room && Ground.open(dw, q) && Ground.open(dw, q.up()) && !Ground.open(dw, q.down()) && !(dw.getBlockState(q.down()).getBlock() instanceof BedBlock) && !dw.getBlockState(q.down()).isOf(Blocks.QUARTZ_PILLAR)) {
                cells++;
                cut += on.contains(q) ? 0 : 1;
            }
        }
        StringBuilder map = new StringBuilder();
        for (int z = -6; z <= 7; z++) {
            map.append(z == -6 ? "" : " / ");
            for (int x = -6; x <= 6; x++) {
                BlockState st = dw.getBlockState(o.add(x, 0, z));
                map.append(st.isOf(Blocks.QUARTZ_PILLAR) ? dw.getBlockState(o.add(x, 1, z)).isOf(Blocks.QUARTZ_PILLAR) ? 'I' : 'P' : st.getBlock() instanceof BedBlock ? 'B' : on.contains(o.add(x, 0, z)) ? '.' : Ground.open(dw, o.add(x, 0, z)) ? ',' : st.isOf(Blocks.OAK_PLANKS) ? '#' : 'x');
            }
        }
        Dreamrift.LOG.info("SELFTEST note: ground: bedroom " + kind + ": " + map);
        String what = new String[]{"with a carpet from wall to wall", "of slabs, floor and roof", "with half slabs under foot and glass overhead", "with a trodden path under glass", "no larger than a closet"}[kind];
        check("in a bedroom " + what + " one comes to oneself inside, by the bed (" + String.format("%.1f %.1f %.1f", in.x, in.y, in.z) + ")", Math.abs(in.x) < wx && in.z > -wz + 1 && in.z < wz + 1 && in.y > -0.6 && in.y < 1.6);
        check("the insomniac hangs on hers, and all nine trophies have a pillar there, and none cuts the room in two (" + pillars + ", " + cut + " of " + cells + ")", pillars == all.size() + 1 && cells > 2 && cut == 0);
        d.known.removeAll(all);
        if (kind == 0) {
            // and with nothing won, for somebody whose twin chest stands in another room at home
            NbtCompound twin = d.memory.contains("twin_at") ? d.memory.getCompound("twin_at") : null, far = new NbtCompound();
            far.putString("world", "minecraft:overworld");
            far.putLong("pos", new BlockPos(400, Y, 400).asLong());
            d.memory.put("twin_at", far);
            DreamWorld.build(server, d, 191L, BED, p);
            int twins = 0;
            for (BlockPos q : BlockPos.iterate(o.add(-wx, 0, -wz + 1), o.add(wx, 1, wz + 1))) {
                twins += dw.getBlockState(q).isOf(com.windykindy49.dreamrift.registry.ModBlocks.TWIN_CHEST) ? 1 : 0;
            }
            int n = twins;
            check("in a bedroom with a carpet from wall to wall the twin of one's chest has its place by the bed", n == 1);
            if (twin == null) {
                d.memory.remove("twin_at");
            } else {
                d.memory.put("twin_at", twin);
            }
        }
        d.known.addAll(won);
        d.bedroom = was;
        for (BlockPos q : BlockPos.iterate(at.add(-6, -1, -6), at.add(6, 4, 6))) {
            ow.setBlockState(q, Blocks.AIR.getDefaultState(), 2 | 16);
        }
        DreamWorld.build(server, d, 1L, BED, p);
    }

    private static void dream(MinecraftServer server, int k) {
        Random random = new Random(k * 31L + 5L);
        Dreamer d = d();
        d.places.clear();
        d.diary.clear();
        for (int i = 0, many = k % 3 == 0 ? 5 : random.nextInt(6); i < many; i++) {
            Visits.Place at = new Visits.Place();
            at.x = 1000 + i * 40;
            at.y = Y;
            at.z = 1000;
            at.count = 50 - i;
            at.snapshot = shots.get(random.nextInt(shots.size()));
            d.places.put(at.key(), at);
        }
        NbtList woven = new NbtList();
        for (int i = 0, many = k % 3 == 0 ? 3 : random.nextInt(4); i < many; i++) {
            NbtCompound isle = new NbtCompound();
            isle.put("snap", Loom.fresh());
            woven.add(isle);
        }
        d.memory.put(Loom.ISLES_KEY, woven);
        List<NbtCompound> events = new ArrayList<>();
        events.add(event(DayDiary.FALL, ""));
        events.add(event(DayDiary.TRADED, "minecraft:villager"));
        NbtCompound built = event(DayDiary.BUILT, "");
        built.put("snap", shots.get(0));
        events.add(built);
        events.add(event(DiaryEvents.TYPE, "dreamrift:spawner"));
        events.add(event(DiaryEvents.TYPE, "dreamrift:stronghold"));
        events.add(event(DiaryEvents.TYPE, "dreamrift:witch"));
        events.add(event(DayDiary.OTHER_WORLD, "minecraft:the_nether"));
        events.add(event(DayDiary.KILLED_BY, "minecraft:zombie"));
        java.util.Collections.shuffle(events, random);
        d.diary.addAll(events.subList(0, DayDiary.PER_DREAM));
        d.essence = random.nextBoolean() ? "minecraft:cow" : null;
        d.nightmare = "";
        Nights.forced = k % 4 == 1 ? Nights.STORM : 0;
        DreamWorld.LAID = new HashMap<>();
        DreamWorld.overlaid = 0;
        DreamWorld.Built made = DreamWorld.build(server, d, 7000L + k * 13L, BED, p);
        ServerWorld dw = DreamWorld.world(server);
        int here = DreamWorld.overlaid;
        over += here;
        worst = Math.max(worst, here);
        done++;
        BlockPos from = BlockPos.ofFloored(made.spawn());
        StringBuilder no = new StringBuilder();
        for (BlockPos landing : DreamWorld.LANDINGS) {
            paths++;
            if (!DevSelfTest3b.walkable(dw, from, landing)) {
                lost++;
                no.append(' ').append(landing.toShortString());
            }
        }
        if (here > 0 || no.length() > 0) {
            Dreamrift.LOG.info("SELFTEST note: ground: dream " + k + " at " + DreamWorld.origin(d.plot).toShortString() + ": places " + d.places.size() + ", woven " + woven.size() + ", events " + events.subList(0, DayDiary.PER_DREAM).stream()
                .map(e -> e.getString("type") + " " + e.getString("data")).toList() + ", essence " + d.essence + ", storm " + (Nights.forced == Nights.STORM) + ": blocks laid over " + here + (no.length() == 0 ? "" : ", no way to" + no));
        }
        if (k == DREAMS - 1) {
            // the last of them is taken away again: the dream is left as it was found, empty
            d.places.clear();
            d.memory.remove(Loom.ISLES_KEY);
            d.essence = null;
            Nights.forced = 0;
            DreamWorld.LAID = null;
            DreamWorld.build(server, d, 1L, BED, p);
        }
    }

    private static NbtCompound event(String type, String data) {
        NbtCompound e = new NbtCompound();
        e.putString("type", type);
        e.putString("data", data);
        e.putInt("weight", 50);
        return e;
    }
}
