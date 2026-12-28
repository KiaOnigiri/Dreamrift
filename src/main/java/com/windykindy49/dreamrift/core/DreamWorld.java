package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.entity.DreamMoteEntity;
import com.windykindy49.dreamrift.entity.ShadeEntity;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEntities;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.enums.BedPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * The dimension that holds personal dreams. Every dreamer owns a plot far from the others; before each sleep the plot is cleared and the
 * dream is put together anew: the room with the bed in the middle, the most lived-in places as islands around it, and what the day brought.
 */
public final class DreamWorld {
    public static final RegistryKey<World> DREAMS = RegistryKey.of(RegistryKeys.WORLD, Dreamrift.id("dreams"));
    public static final int PLOT = 1024;
    public static final int BASE_Y = 100;
    /** How far from the middle of the dream its edge lies. */
    public static final int EDGE = 52;
    public static final int FALL_BELOW = BASE_Y - 44;
    private static final int FLAGS = Block.NOTIFY_LISTENERS | Block.FORCE_STATE;

    private DreamWorld() {
    }

    /** Keeps the whole of a dream alive while its dreamer is in it, however little of the world the server keeps around a player. */
    private static final net.minecraft.server.world.ChunkTicketType<java.util.UUID> HELD = net.minecraft.server.world.ChunkTicketType.create("dreamrift_dream", java.util.UUID::compareTo);
    private static final java.util.Map<java.util.UUID, Ground> HOLDING = new java.util.HashMap<>();
    /** Chunks from the middle of a plot that a dream reaches, and two more for what lives at its rim. */
    private static final int HELD_RADIUS = 9;

    private static void hold(java.util.Map<java.util.UUID, Ground> all, MinecraftServer server, java.util.UUID dreamer, int plot) {
        ServerWorld world = world(server);
        if (world != null && plot >= 0) {
            net.minecraft.util.math.ChunkPos middle = new net.minecraft.util.math.ChunkPos(origin(plot));
            all.put(dreamer, Ground.keep(world, HELD, middle, middle, HELD_RADIUS, dreamer));
        }
    }

    private static void letGo(java.util.Map<java.util.UUID, Ground> all, java.util.UUID dreamer) {
        Ground ground = all.remove(dreamer);
        if (ground != null) {
            ground.letGo();
        }
    }

    /** The dreamer is in the dream on this plot: all of it stays alive until {@link #release}. */
    public static void hold(MinecraftServer server, java.util.UUID dreamer, int plot) {
        releaseAway(server, dreamer);
        AHEAD.remove(dreamer);
        Ground has = HOLDING.get(dreamer);
        if (has != null && plot >= 0 && has.about(new net.minecraft.util.math.ChunkPos(origin(plot)))) {
            return;
        }
        letGo(HOLDING, dreamer);
        hold(HOLDING, server, dreamer, plot);
    }

    /** Whose ground is being made ready although they do not sleep yet. */
    private static final java.util.Set<java.util.UUID> AHEAD = new java.util.HashSet<>();

    /** Somebody has lain down: by the time their eyes are shut the bare ground of their dream is there, and nobody on the server has to wait for it while the dream is laid out. */
    static void ahead(MinecraftServer server, Dreamer d, java.util.UUID dreamer) {
        if (HOLDING.containsKey(dreamer)) {
            // (their last dream is still standing, with guests in it)
            return;
        }
        if (d.plot < 0) {
            d.plot = DreamerState.of(server).claimPlot();
        }
        hold(HOLDING, server, dreamer, d.plot >= com.windykindy49.dreamrift.plane.Plane.AWAY ? d.plot - com.windykindy49.dreamrift.plane.Plane.AWAY : d.plot);
        AHEAD.add(dreamer);
    }

    /** They have got up again. */
    static void notAhead(java.util.UUID dreamer) {
        if (AHEAD.remove(dreamer)) {
            letGo(HOLDING, dreamer);
        }
    }

    private static final java.util.Map<java.util.UUID, Ground> HOLDING_AWAY = new java.util.HashMap<>();

    /** The dreamer has gone into another dream and left their own standing: that other plot is kept alive as well, until {@link #releaseAway} or {@link #release}. */
    public static void holdAway(MinecraftServer server, java.util.UUID dreamer, int plot) {
        releaseAway(server, dreamer);
        hold(HOLDING_AWAY, server, dreamer, plot);
    }

    public static void releaseAway(MinecraftServer server, java.util.UUID dreamer) {
        letGo(HOLDING_AWAY, dreamer);
    }

    /** Once a tick: what is held grows to its whole size, ring after ring. */
    static void tickHolds() {
        HOLDING.values().forEach(Ground::tick);
        HOLDING_AWAY.values().forEach(Ground::tick);
    }

    /** The server is going down, and its worlds with it. */
    public static void forgetHolds() {
        HOLDING.clear();
        AHEAD.clear();
        HOLDING_AWAY.clear();
    }

    public static void release(MinecraftServer server, java.util.UUID dreamer) {
        releaseAway(server, dreamer);
        AHEAD.remove(dreamer);
        letGo(HOLDING, dreamer);
    }

    public static boolean isDreamWorld(World world) {
        return world.getRegistryKey() == DREAMS;
    }

    public static ServerWorld world(MinecraftServer server) {
        return server.getWorld(DREAMS);
    }

    public static BlockPos origin(int plot) {
        return new BlockPos(plot * PLOT + 8, BASE_Y, 8);
    }

    /** What a finished dream hands back: where the dreamer stands and what the day left in it. */
    public record Built(Vec3d spawn, boolean stormy, int islands, int motes, int events) {
    }

    /** For checks: to which piece of ground each block of a dream belongs, while somebody is looking, and how many have been laid over a block of another piece. */
    public static java.util.Map<BlockPos, Integer> LAID;
    public static int overlaid;

    static final class Plan {
        final ServerWorld world;
        final List<int[]> boxes = new ArrayList<>();
        final List<BlockPos> spots = new ArrayList<>();
        final Random random;
        int motes, asked;

        Plan(ServerWorld world, long seed) {
            this.world = world;
            this.random = new Random(seed);
        }

        void set(BlockPos pos, BlockState state) {
            if (LAID != null) {
                this.note(pos, state);
            }
            this.world.setBlockState(pos, state, FLAGS);
        }

        private static int pieces;
        private int piece;

        /** From here on it is a piece of ground of its own that is laid, until {@link #laid()}. */
        void begin() {
            this.piece = ++pieces;
        }

        void laid() {
            this.piece = 0;
        }

        private void note(BlockPos pos, BlockState state) {
            if (this.piece > 0 && !state.isAir()) {
                Integer was = LAID.put(pos.toImmutable(), this.piece);
                if (was != null && was != this.piece) {
                    overlaid++;
                }
            }
        }

        void box(BlockPos a, BlockPos b) {
            this.boxes.add(new int[]{Math.min(a.getX(), b.getX()), Math.min(a.getY(), b.getY()), Math.min(a.getZ(), b.getZ()),
                Math.max(a.getX(), b.getX()), Math.max(a.getY(), b.getY()), Math.max(a.getZ(), b.getZ())});
        }
    }

    public static Built build(MinecraftServer server, Dreamer d, long seed, BlockState bed) {
        return build(server, d, seed, bed, null);
    }

    public static Built build(MinecraftServer server, Dreamer d, long seed, BlockState bed, net.minecraft.server.network.ServerPlayerEntity player) {
        ServerWorld world = world(server);
        if (d.plot < 0) {
            d.plot = DreamerState.of(server).claimPlot();
        }
        BlockPos o = origin(d.plot);
        clear(world, d, o);
        Plan plan = new Plan(world, seed);
        LANDINGS.clear();

        // the room with the bed
        List<BlockPos> centre = new ArrayList<>();
        if (d.bedroom != null) {
            island(plan, o, d.bedroom, 5, centre);
            // under a roof one comes to oneself by the bed, and not on the roof
            List<BlockPos> under = inside(plan, o, centre);
            if (!under.isEmpty()) {
                centre.clear();
                centre.addAll(under);
            }
        }
        if (centre.isEmpty()) {
            pad(plan, o.down(), 3, ModBlocks.DREAMSTONE.getDefaultState());
            centre.add(o);
        }
        if (bed != null && bed.getBlock() instanceof BedBlock) {
            Direction facing = bed.get(BedBlock.FACING);
            plan.set(o, bed.with(BedBlock.PART, BedPart.HEAD).with(BedBlock.OCCUPIED, false));
            plan.set(o.offset(facing.getOpposite()), bed.with(BedBlock.PART, BedPart.FOOT).with(BedBlock.OCCUPIED, false));
            plan.set(o.up(), Blocks.AIR.getDefaultState());
            plan.set(o.offset(facing.getOpposite()).up(), Blocks.AIR.getDefaultState());
            if (!world.getBlockState(o.down()).isSolidBlock(world, o.down())) {
                plan.set(o.down(), ModBlocks.DREAMSTONE.getDefaultState());
                plan.set(o.offset(facing.getOpposite()).down(), ModBlocks.DREAMSTONE.getDefaultState());
            }
        }
        // of the room only the part one can walk about in counts, from where the dreamer will stand: not the top of a cupboard, not the far
        // side of a wall. Everything else in the dream is joined to that part, so nothing is put where it cannot be walked to
        BlockPos first = null;
        double nearest = Double.MAX_VALUE;
        for (BlockPos c : centre) {
            double q = c.getSquaredDistance(o);
            if (q >= 2.0 && q < nearest) {
                nearest = q;
                first = c;
            }
        }
        if (first != null) {
            java.util.Set<BlockPos> walk = PlayerDreams.reach(world, List.of(first), o);
            List<BlockPos> walked = new ArrayList<>();
            for (BlockPos c : centre) {
                if (walk.contains(c)) {
                    walked.add(c);
                }
            }
            if (!walked.isEmpty()) {
                centre.clear();
                centre.addAll(walked);
            }
        }
        plan.spots.addAll(centre);

        // the places the dreamer lives in
        List<Visits.Place> places = new ArrayList<>();
        for (Visits.Place p : Visits.top(d, Visits.ISLANDS)) {
            if (p.snapshot != null) {
                places.add(p);
            }
        }
        List<BlockPos> islandOrigins = new ArrayList<>();
        d.isles.clear();
        List<List<BlockPos>> placeSpots = new ArrayList<>();
        List<Double> placeAngles = new ArrayList<>();
        double turn = plan.random.nextDouble() * Math.PI * 2.0;
        // the islands that came off the loom stand in the same ring, after the places
        int woven = Loom.isles(d).size();
        int slots = Math.max(places.size() + woven + 1, 4);
        for (int i = 0; i < places.size(); i++) {
            double a = turn + Math.PI * 2.0 * i / slots;
            int dist = 24 + plan.random.nextInt(7);
            BlockPos at = o.add((int)Math.round(Math.cos(a) * dist), (i % 3 - 1) * 3, (int)Math.round(Math.sin(a) * dist));
            List<BlockPos> spots = new ArrayList<>();
            island(plan, at, places.get(i).snapshot, Visits.RADIUS, spots);
            if (!spots.isEmpty()) {
                bridgeTo(plan, centre, spots);
                plan.spots.addAll(spots);
                islandOrigins.add(at);
                d.isles.add(new long[]{at.getX(), at.getY(), at.getZ(), places.get(i).key()});
                placeSpots.add(spots);
                placeAngles.add(a);
                if (places.get(i).pinned) {
                    // the head of the fastener that holds this place in the dream
                    BlockPos head = spots.get(0);
                    for (BlockPos sp : spots) {
                        if (sp.getSquaredDistance(at) < head.getSquaredDistance(at)) {
                            head = sp;
                        }
                    }
                    if (world.getBlockState(head).isAir()) {
                        plan.set(head, ModBlocks.MEMORY_PIN.getDefaultState());
                    }
                }
            }
        }

        Loom.lay(plan, d, o, centre, turn, slots, places.size());

        // what the day left behind
        boolean stormy = false;
        int events = 0;
        double free = turn + Math.PI * 2.0 * (places.size() + woven) / slots;
        if (player != null) {
            // (what the day's advancements have to say is written down now, at the last moment of the day)
            DiaryEvents.poll(player, d);
        }
        for (NbtCompound event : DayDiary.take(d)) {
            String type = event.getString("type");
            events++;
            if (type.equals(DiaryEvents.TYPE)) {
                // an event described by data: an islet of its own at the rim, with what the data puts on it
                free += DiaryEvents.lay(plan, player, o, event, free, centre);
                continue;
            }
            if (type.equals(DayDiary.KILLED_BY)) {
                BlockPos at = pick(plan, islandOrigins.isEmpty() ? centre : spotsNear(plan, islandOrigins.get(plan.random.nextInt(islandOrigins.size()))));
                shade(plan, at, DayDiary.mob(event), true);
            } else if (type.equals(DayDiary.FALL) || type.equals(DayDiary.NEAR_DEATH)) {
                BlockPos at = berth(plan, o, free, 17, 0, 5, 14, 3, true);
                chasm(plan, at);
                bridgeTo(plan, centre, o, at, 5);
                free += 0.9;
            } else if (type.equals(DayDiary.ORE)) {
                // up to five lodes in the ground of the dream, away from the bed: wherever there is such ground, at least one
                List<BlockPos> ground = new ArrayList<>();
                for (BlockPos spot : plan.spots) {
                    BlockPos at = spot.down();
                    if (!(world.getBlockState(at).getBlock() instanceof BedBlock) && at.getSquaredDistance(o) > 6.0) {
                        ground.add(at);
                    }
                }
                for (int i = 0; i < 5 && !ground.isEmpty(); i++) {
                    plan.set(ground.get(plan.random.nextInt(ground.size())), ModBlocks.DREAM_LODE.getDefaultState());
                }
            } else if (type.equals(DayDiary.OTHER_WORLD)) {
                BlockPos under = islandOrigins.isEmpty() ? o : islandOrigins.get(plan.random.nextInt(islandOrigins.size()));
                boolean nether = event.getString("data").contains("nether");
                shard(plan, under.up(10), nether);
                shade(plan, pick(plan, spotsNear(plan, under)), nether ? EntityType.ZOMBIFIED_PIGLIN : EntityType.ENDERMAN, false);
            } else if (type.equals(DayDiary.STORM)) {
                stormy = true;
            } else if (player != null) {
                free += DreamLife.event(plan, player, d, o, event, free, centre);
            }
        }

        // one island more, out of the dream of the creature whose essence hangs in the mobile over the bed
        if (d.essence != null) {
            EntityType<?> of = EntityType.get(d.essence).orElse(null);
            if (of != null) {
                BlockPos at = berth(plan, o, free, 25, 2, 6, 9, 6, true);
                List<BlockPos> spots = new ArrayList<>();
                small(plan, at, MobDreams.of(of), 6, spots);
                bridgeTo(plan, centre, spots);
                plan.spots.addAll(spots);
                islandOrigins.add(at);
                free += 0.9;
            }
        }

        // a dream storm sews dreams together by two: in this one stand islands out of the dream of another sleeper, each out beyond a place of
        // the dreamer's own and joined to it; whoever sleeps alone gets them out of the dreams of creatures
        d.memory.remove("sewn");
        if (player != null && com.windykindy49.dreamrift.plane.Nights.is(server, com.windykindy49.dreamrift.plane.Nights.STORM)) {
            List<NbtCompound> theirs = new ArrayList<>();
            String whose = null;
            for (net.minecraft.server.network.ServerPlayerEntity other : server.getPlayerManager().getPlayerList()) {
                if (other == player) {
                    continue;
                }
                for (Visits.Place p : Visits.top(DreamerState.of(other), 2)) {
                    if (p.snapshot != null) {
                        theirs.add(p.snapshot);
                    }
                }
                if (!theirs.isEmpty()) {
                    whose = other.getGameProfile().getName();
                    break;
                }
            }
            int sewn = 0;
            // a sewn island is joined to a place of the dreamer's own, and the path sets out from a spot of that place that the dreamer can walk
            // to: a place has spots that cannot be, a roof, a walled yard, and a path that began on one of them would lead to no one
            java.util.Set<BlockPos> walked = PlayerDreams.reach(world, centre, o);
            for (int n = 0; n < 2; n++) {
                double a = n < placeAngles.size() ? placeAngles.get(n) : turn - 0.9 * (n + 1);
                List<BlockPos> from = new ArrayList<>();
                for (BlockPos spot : n < placeSpots.size() ? placeSpots.get(n) : centre) {
                    if (walked.contains(spot)) {
                        from.add(spot);
                    }
                }
                if (from.isEmpty()) {
                    from = centre;
                }
                BlockPos at = berth(plan, o, a, 44, n < placeSpots.size() ? (n % 3 - 1) * 3 : 0, 5, 8, 8, false);
                List<BlockPos> spots = new ArrayList<>();
                if (n < theirs.size()) {
                    island(plan, at, theirs.get(n), 5, spots);
                } else {
                    small(plan, at, MobDreams.any(plan.random), 5, spots);
                }
                if (!spots.isEmpty()) {
                    bridgeTo(plan, from, spots);
                    plan.spots.addAll(spots);
                    islandOrigins.add(at);
                    sewn++;
                }
            }
            if (sewn > 0) {
                d.memory.putInt("sewn", sewn);
                d.memory.putString("sewn_of", whose == null ? "" : whose);
                Sonnik.learn(player, "dream_storm");
            }
        }

        if (player != null) {
            net.minecraft.server.world.ServerWorld from = server.getWorld(net.minecraft.registry.RegistryKey.of(net.minecraft.registry.RegistryKeys.WORLD, new net.minecraft.util.Identifier(d.bodyWorld)));
            DreamLife.furnish(plan, player, d, o, from, BlockPos.ofFloored(d.bodyX, d.bodyY, d.bodyZ));
            PlayerDreams.furnish(plan, player, d, centre, islandOrigins);
            Onirite.furnish(plan, player, d, o, centre);
            // what has faded out of this dream since the last is kept as forgotten; and if a ruin of this dreamer's has come back from the plane, so do its notes
            java.util.Set<Long> shown = new java.util.HashSet<>();
            for (long[] isle : d.isles) {
                shown.add(isle[3]);
            }
            com.windykindy49.dreamrift.plane.Ruins.faded(d, shown);
            com.windykindy49.dreamrift.plane.Ruins.furnish(plan.world, player, d);
            Garden.furnish(plan.world, player, d);
            Loom.furnish(plan, player, d, o, centre);
            // what was loyal and was lost with its owner's life waits here to be found
            for (net.minecraft.item.ItemStack waits : com.windykindy49.dreamrift.forge.ForgeEffects.waiting(d)) {
                BlockPos at = centre.get(plan.random.nextInt(centre.size()));
                net.minecraft.entity.ItemEntity item = new net.minecraft.entity.ItemEntity(world, at.getX() + 0.5, at.getY() + 0.4, at.getZ() + 0.5, waits, 0.0, 0.0, 0.0);
                item.setNeverDespawn();
                item.setOwner(player.getUuid());
                item.setGlowing(true);
                world.spawnEntity(item);
            }
            com.windykindy49.dreamrift.block.BedsideBlocks.WatchMirror.reflect(world, player, d, centre, plan.random);
            // the door with the number 1, for whoever has been out on the plane and not yet behind it. A nightmare is no time for it
            BlockPos lone = d.nightmare.isEmpty() ? com.windykindy49.dreamrift.hotel.Hotel.furnish(world, player, d, centre, plan.spots, o) : null;
            if (lone != null) {
                plan.box(lone, lone.up());
            }
        }

        // a nightmare adds its stage and what its rule needs
        Vec3d elsewhere = null;
        List<Fear> fears = Fear.parse(d.nightmare);
        if (!fears.isEmpty() && player != null) {
            elsewhere = Nightmares.build(plan, player, d, o, free + 0.5, fears, centre);
        }

        // what no waking place has: something great and calm far off, and a few small things that are not as they should be
        if (player != null) {
            free = Wonders.lay(plan, player, d, o, centre, free);
        }

        // dreams to gather
        int want = 8 + islandOrigins.size() * 2;
        if (d.deep) {
            want += want / 2;
        }
        if (d.seeped >= Seepage.STRONG) {
            want += want / 4;
        }
        for (int i = 0; i < want && !plan.spots.isEmpty(); i++) {
            mote(plan, Vec3d.ofBottomCenter(plan.spots.get(plan.random.nextInt(plan.spots.size()))).add(0.0, 1.1 + plan.random.nextDouble() * 0.8, 0.0));
        }

        // the drift of the dream: small things that hang in the air about it, over the islands and under them
        Drifts.scatter(plan, o, seed, 40);

        d.built = new int[plan.boxes.size() * 6];
        for (int i = 0; i < plan.boxes.size(); i++) {
            System.arraycopy(plan.boxes.get(i), 0, d.built, i * 6, 6);
        }
        BlockPos stand = centre.get(0);
        double best = Double.MAX_VALUE;
        for (BlockPos c : centre) {
            double q = c.getSquaredDistance(o);
            if (q >= 2.0 && q < best) {
                best = q;
                stand = c;
            }
        }
        return new Built(elsewhere != null ? elsewhere : Vec3d.ofBottomCenter(stand), stormy, islandOrigins.size(), plan.motes, events);
    }

    /**
     * Builds a dream that was bottled to be run, in the plot of the one who runs it. One comes to oneself on a round of dream stone;
     * the islands of the trial stand in an arc about it, the first due east and each next one further round to the south, in the order
     * their author wove them, each joined to the one before by a path, with their traps set and a guardian at each post. If the trial
     * carries rules, the stage of its nightmare stands to the west.
     */
    public static Built buildTrial(MinecraftServer server, Dreamer d, long seed, Trials.Trial trial, net.minecraft.server.network.ServerPlayerEntity player) {
        ServerWorld world = world(server);
        if (d.plot < 0) {
            d.plot = DreamerState.of(server).claimPlot();
        }
        BlockPos o = origin(d.plot);
        clear(world, d, o);
        Plan plan = new Plan(world, seed);
        LANDINGS.clear();
        d.isles.clear();
        d.wovenAt.clear();
        d.wovenPath.clear();
        d.wove = false;
        for (int dz = -4; dz <= 4; dz++) {
            for (int dx = -4; dx <= 4; dx++) {
                double far = Math.sqrt(dx * dx + dz * dz);
                if (far <= 4.3) {
                    plan.set(o.add(dx, -1, dz), far > 3.0 ? ModBlocks.CLOUD_WOOL.getDefaultState() : ModBlocks.DREAMSTONE.getDefaultState());
                    if (far <= 3.0) {
                        plan.set(o.add(dx, -2, dz), far > 1.8 ? ModBlocks.CLOUD_WOOL.getDefaultState() : ModBlocks.DREAMSTONE.getDefaultState());
                    }
                }
            }
        }
        plan.box(o.add(-4, -2, -4), o.add(4, 3, 4));
        List<BlockPos> centre = new ArrayList<>();
        for (int dz = -2; dz <= 2; dz++) {
            for (int dx = -2; dx <= 2; dx++) {
                if (dx * dx + dz * dz <= 5) {
                    centre.add(o.add(dx, 0, dz));
                }
            }
        }
        plan.spots.addAll(centre);
        List<BlockPos> from = centre, posts = new ArrayList<>();
        int stood = 0;
        for (int k = 0; k < trial.isles.size(); k++) {
            BlockPos at = Trials.isleAt(o, k);
            List<BlockPos> spots = new ArrayList<>();
            island(plan, at, trial.isles.getCompound(k).getCompound("snap"), Loom.R, spots);
            if (spots.isEmpty()) {
                continue;
            }
            bridgeTo(plan, from, spots);
            from = spots;
            stood++;
            for (BlockPos p : BlockPos.iterate(at.add(-Loom.R, -Loom.DOWN, -Loom.R), at.add(Loom.R, Loom.UP, Loom.R))) {
                if (world.getBlockState(p).isOf(ModBlocks.GUARDIAN_POST)) {
                    posts.add(p.toImmutable());
                }
            }
        }
        for (int k = 0; k < posts.size() && k < Loom.GUARDIANS; k++) {
            Loom.guardian(world, Trials.HOST, posts.get(k));
        }
        Vec3d elsewhere = null;
        List<Fear> fears = Fear.parse(d.nightmare);
        if (!fears.isEmpty() && player != null) {
            elsewhere = Nightmares.build(plan, player, d, o, Math.PI, fears, centre);
        }
        Drifts.scatter(plan, o, seed, 40);
        d.built = new int[plan.boxes.size() * 6];
        for (int i = 0; i < plan.boxes.size(); i++) {
            System.arraycopy(plan.boxes.get(i), 0, d.built, i * 6, 6);
        }
        return new Built(elsewhere != null ? elsewhere : Vec3d.ofBottomCenter(o), false, stood, 0, 0);
    }

    /** A small island in the manner of some creature's dream: its ground, what grows on it, a tree or a stone. */
    private static void small(Plan plan, BlockPos at, MobDreams.Template t, int r, List<BlockPos> spots) {
        for (int dz = -r; dz <= r; dz++) {
            for (int dx = -r; dx <= r; dx++) {
                double dist = Math.sqrt(dx * dx + dz * dz);
                if (dist > r + 0.3) {
                    continue;
                }
                plan.set(at.add(dx, -1, dz), t.ground());
                int depth = 2 + (int)Math.round((r - dist) * 0.7);
                for (int k = 2; k <= depth; k++) {
                    plan.set(at.add(dx, -k, dz), k == depth && dist > r - 1.6 ? ModBlocks.CLOUD_WOOL.getDefaultState() : k <= 3 ? t.soil() : ModBlocks.DREAMSTONE.getDefaultState());
                }
                boolean taken = false;
                if (dist < r - 0.5 && dist > 1.5) {
                    for (MobDreams.Scatter sc : t.scatter()) {
                        if (plan.random.nextFloat() < sc.chance()) {
                            plan.set(at.add(dx, 0, dz), sc.block());
                            taken = true;
                            break;
                        }
                    }
                }
                if (!taken && dist < r - 1) {
                    spots.add(at.add(dx, 0, dz));
                }
            }
        }
        BlockState post = t.log() != null ? t.log() : t.pillar();
        if (post != null) {
            BlockPos foot = at.add(r - 3, 0, -1);
            for (int y = 0; y < 3; y++) {
                plan.set(foot.up(y), post);
            }
            if (t.log() != null && t.leaves() != null) {
                BlockState leaf = t.leaves().contains(net.minecraft.block.LeavesBlock.PERSISTENT) ? t.leaves().with(net.minecraft.block.LeavesBlock.PERSISTENT, true) : t.leaves();
                for (BlockPos q : BlockPos.iterate(foot.add(-1, 2, -1), foot.add(1, 3, 1))) {
                    if (plan.world.getBlockState(q).isAir()) {
                        plan.set(q, leaf);
                    }
                }
            }
            spots.remove(foot);
        }
        plan.box(at.add(-r, -r - 3, -r), at.add(r, 8, r));
    }

    /**
     * Builds the dream of a creature in the visitor's plot: one island made as the creature's dream is described, with dreams to gather,
     * shades if the dream is a dark one, and, somewhere far from where the visitor steps in, the scrap of the dream itself.
     */
    public static Built buildMobDream(MinecraftServer server, Dreamer d, long seed, EntityType<?> host, net.minecraft.nbt.NbtCompound hostData, boolean withFragment) {
        return buildMobDream(server, d, seed, host, hostData, withFragment, null);
    }

    public static Built buildMobDream(MinecraftServer server, Dreamer d, long seed, EntityType<?> host, net.minecraft.nbt.NbtCompound hostData, boolean withFragment,
                                      net.minecraft.server.network.ServerPlayerEntity player) {
        ServerWorld world = world(server);
        if (d.plot < 0) {
            d.plot = DreamerState.of(server).claimPlot();
        }
        BlockPos o = origin(d.plot);
        clear(world, d, o);
        // a villager's dream is a lasting one: the same islet every night, laid by who the villager is, and it grows with the villager's
        // trade: a block wider and two dreams richer for every level above the first, with the bench of the profession at the stall
        int grown = 0;
        BlockState bench = null;
        if (host == EntityType.VILLAGER && hostData != null && d.template == null) {
            if (hostData.containsUuid("UUID")) {
                seed = hostData.getUuid("UUID").getLeastSignificantBits() ^ 0x5EEDL;
            }
            net.minecraft.nbt.NbtCompound trade = hostData.getCompound("VillagerData");
            grown = net.minecraft.util.math.MathHelper.clamp(trade.getInt("level"), 1, 5) - 1;
            bench = VillageStory.bench(trade.getString("profession"));
        }
        Plan plan = new Plan(world, seed);
        LANDINGS.clear();
        MobDreams.Template named = d.template == null ? null : MobDreams.byName(d.template);
        MobDreams.Template t = named != null ? named : MobDreams.of(host == null ? EntityType.PIG : host);
        int r = t.radius() + grown;
        boolean[][] taken = new boolean[r * 2 + 1][r * 2 + 1];
        for (int dz = -r; dz <= r; dz++) {
            for (int dx = -r; dx <= r; dx++) {
                double dist = Math.sqrt(dx * dx + dz * dz);
                if (dist > r + 0.3) {
                    continue;
                }
                boolean pool = t.pool() != null && dist <= 2.6;
                plan.set(o.add(dx, -1, dz), pool ? t.pool() : t.ground());
                int depth = 2 + (int)Math.round((r - dist) * 0.7);
                for (int k = 2; k <= depth; k++) {
                    boolean rim = k == depth && dist > r - 1.6;
                    plan.set(o.add(dx, -k, dz), rim ? ModBlocks.CLOUD_WOOL.getDefaultState() : k <= 3 ? t.soil() : ModBlocks.DREAMSTONE.getDefaultState());
                }
                taken[dx + r][dz + r] = pool;
                if (!pool && dist < r - 0.5) {
                    for (MobDreams.Scatter sc : t.scatter()) {
                        if (plan.random.nextFloat() < sc.chance()) {
                            plan.set(o.add(dx, 0, dz), sc.block());
                            taken[dx + r][dz + r] = true;
                            break;
                        }
                    }
                }
            }
        }
        plan.box(o.add(-r, -r - 3, -r), o.add(r, 12, r));
        for (int i = 0; i < t.trees() && t.log() != null; i++) {
            int dx = plan.random.nextInt(r * 2 - 5) - r + 3, dz = plan.random.nextInt(r * 2 - 5) - r + 3;
            if (dx * dx + dz * dz > (r - 3) * (r - 3) || dx * dx + dz * dz < 9 || taken[dx + r][dz + r]) {
                continue;
            }
            int h = 3 + plan.random.nextInt(3);
            for (int y = 0; y < h; y++) {
                plan.set(o.add(dx, y, dz), t.log());
            }
            if (t.leaves() != null) {
                BlockState leaf = t.leaves().contains(net.minecraft.block.LeavesBlock.PERSISTENT) ? t.leaves().with(net.minecraft.block.LeavesBlock.PERSISTENT, true) : t.leaves();
                for (int ly = h - 2; ly <= h + 1; ly++) {
                    int lr = ly >= h ? 1 : 2;
                    for (int lx = -lr; lx <= lr; lx++) {
                        for (int lz = -lr; lz <= lr; lz++) {
                            if ((Math.abs(lx) != lr || Math.abs(lz) != lr || plan.random.nextBoolean()) && world.getBlockState(o.add(dx + lx, ly, dz + lz)).isAir()) {
                                plan.set(o.add(dx + lx, ly, dz + lz), leaf);
                            }
                        }
                    }
                }
            }
            taken[dx + r][dz + r] = true;
        }
        for (int i = 0; i < t.pillars() && t.pillar() != null; i++) {
            int dx = plan.random.nextInt(r * 2 - 3) - r + 2, dz = plan.random.nextInt(r * 2 - 3) - r + 2;
            if (dx * dx + dz * dz > (r - 2) * (r - 2) || dx * dx + dz * dz < 6 || taken[dx + r][dz + r]) {
                continue;
            }
            int h = 1 + plan.random.nextInt(Math.max(1, t.pillarHeight()));
            for (int y = 0; y < h; y++) {
                plan.set(o.add(dx, y, dz), t.pillar());
            }
            taken[dx + r][dz + r] = true;
        }
        if (t.stall() && host != null) {
            // a market stall, and behind it the dreamer of this dream
            for (int dx = -1; dx <= 1; dx++) {
                plan.set(o.add(dx, 0, 3), Blocks.SPRUCE_PLANKS.getDefaultState());
                plan.set(o.add(dx, 3, 3), dx == 0 ? Blocks.WHITE_WOOL.getDefaultState() : Blocks.RED_WOOL.getDefaultState());
                plan.set(o.add(dx, 3, 4), dx == 0 ? Blocks.RED_WOOL.getDefaultState() : Blocks.WHITE_WOOL.getDefaultState());
                taken[dx + r][3 + r] = true;
                taken[dx + r][4 + r] = true;
            }
            for (int y = 1; y <= 2; y++) {
                plan.set(o.add(-1, y, 4), Blocks.SPRUCE_FENCE.getDefaultState());
                plan.set(o.add(1, y, 4), Blocks.SPRUCE_FENCE.getDefaultState());
            }
            plan.set(o.add(-1, 0, 4), Blocks.SPRUCE_FENCE.getDefaultState());
            plan.set(o.add(1, 0, 4), Blocks.SPRUCE_FENCE.getDefaultState());
            if (bench != null) {
                // the bench the villager works at stands at the end of the counter
                plan.set(o.add(-1, 0, 3), bench);
            }
            net.minecraft.entity.Entity keeper = host.create(world);
            if (keeper instanceof net.minecraft.entity.mob.MobEntity mob) {
                if (hostData != null) {
                    hostData.remove("UUID");
                    hostData.remove("Brain");
                    hostData.remove("SleepingX");
                    hostData.remove("SleepingY");
                    hostData.remove("SleepingZ");
                    hostData.remove("Pos");
                    mob.readNbt(hostData);
                }
                mob.refreshPositionAndAngles(o.getX() + 0.5, o.getY(), o.getZ() + 4.5, 180.0F, 0.0F);
                mob.setAiDisabled(true);
                mob.setInvulnerable(true);
                mob.setPersistent();
                mob.addCommandTag(DREAM_KEEPER);
                mob.clearSleepingPosition();
                world.spawnEntity(mob);
            }
        }
        for (int dz = -r + 1; dz < r; dz++) {
            for (int dx = -r + 1; dx < r; dx++) {
                if (dx * dx + dz * dz <= (r - 1) * (r - 1) && !taken[dx + r][dz + r]) {
                    plan.spots.add(o.add(dx, 0, dz));
                }
            }
        }
        BlockPos stand = o.add(0, 0, -r + 2);
        BlockPos far = o.add(0, 0, r - 2);
        double bestStand = Double.MAX_VALUE, bestFar = Double.MAX_VALUE;
        for (BlockPos s : plan.spots) {
            double a = s.getSquaredDistance(o.add(0, 0, -r + 2)), b = s.getSquaredDistance(o.add(0, 0, r - 2));
            if (a < bestStand) {
                bestStand = a;
                stand = s;
            }
            if (b < bestFar) {
                bestFar = b;
                far = s;
            }
        }
        for (int i = 0; i < t.motes() + grown * 2 && !plan.spots.isEmpty(); i++) {
            mote(plan, Vec3d.ofBottomCenter(plan.spots.get(plan.random.nextInt(plan.spots.size()))).add(0.0, 1.1 + plan.random.nextDouble() * 0.8, 0.0));
        }
        EntityType<?> shadeOf = Registries.ENTITY_TYPE.containsId(t.shade()) ? Registries.ENTITY_TYPE.get(t.shade()) : host == null ? EntityType.ZOMBIE : host;
        for (int i = 0; i < t.shades() && !plan.spots.isEmpty(); i++) {
            // well away from where the visitor steps in
            for (int tries = 0; tries < 12; tries++) {
                BlockPos at = plan.spots.get(plan.random.nextInt(plan.spots.size()));
                if (at.getSquaredDistance(stand) > 36.0) {
                    shade(plan, at, shadeOf, false);
                    break;
                }
            }
        }
        if (player != null) {
            VillageStory.furnish(plan, player, d, o, far);
            Crypt.furnish(plan, player, d, o, far);
            GreatDreams.furnish(plan, player, d, far);
            Uninvited.furnish(plan, player, d, o, far);
            Figures.furnishMob(plan, player, d, o, stand);
            Remembered.furnish(plan, player, d, far);
        }
        // and once in a while a creature's dream has a second rift in it
        if (withFragment && host != null) {
            net.minecraft.item.ItemStack scrap = com.windykindy49.dreamrift.item.DreamFragmentItem.of(host);
            net.minecraft.entity.ItemEntity lying = new net.minecraft.entity.ItemEntity(world, far.getX() + 0.5, far.getY() + 0.3, far.getZ() + 0.5, scrap, 0.0, 0.0, 0.0);
            lying.setNeverDespawn();
            lying.setPickupDelay(10);
            world.spawnEntity(lying);
        }
        // the creature dreams badly: its nightmare stands at the end of a bridge, with a rule of its own
        Vec3d elsewhere = null;
        List<Fear> fears = Fear.parse(d.nightmare);
        if (!fears.isEmpty() && player != null) {
            List<BlockPos> middle = new ArrayList<>(plan.spots);
            if (middle.isEmpty()) {
                middle.add(stand);
            }
            elsewhere = Nightmares.build(plan, player, d, o, plan.random.nextDouble() * Math.PI * 2.0, fears, middle);
        }
        Inner.furnish(plan, player, d, o, far, stand, host, t);
        // a creature's dream has its drift too, nearer in
        Drifts.scatter(plan, o, seed, 28);
        d.built = new int[plan.boxes.size() * 6];
        for (int i = 0; i < plan.boxes.size(); i++) {
            System.arraycopy(plan.boxes.get(i), 0, d.built, i * 6, 6);
        }
        return new Built(elsewhere != null ? elsewhere : Vec3d.ofBottomCenter(stand), false, 1, plan.motes, 0);
    }

    /** The mark on the figure of the dreamer that stands in its own dream. */
    public static final String DREAM_KEEPER = "dreamrift.dream_keeper";

    /** Empties what the last dream built and removes everything that lived in it. */
    public static void clear(ServerWorld world, Dreamer d, BlockPos o) {
        BlockPos.Mutable p = new BlockPos.Mutable();
        for (int i = 0; i + 5 < d.built.length; i += 6) {
            for (int y = d.built[i + 1]; y <= d.built[i + 4]; y++) {
                for (int z = d.built[i + 2]; z <= d.built[i + 5]; z++) {
                    for (int x = d.built[i]; x <= d.built[i + 3]; x++) {
                        p.set(x, y, z);
                        if (!world.getBlockState(p).isAir()) {
                            world.setBlockState(p, Blocks.AIR.getDefaultState(), FLAGS);
                        }
                    }
                }
            }
        }
        d.built = new int[0];
        for (Entity e : world.getEntitiesByClass(Entity.class, new Box(o).expand(EDGE + 40, 120.0, EDGE + 40), e -> !(e instanceof PlayerEntity))) {
            e.discard();
        }
    }

    /** Puts a remembered place down as a floating island and lists the spots where one can stand on it. */
    static void island(Plan plan, BlockPos at, NbtCompound snapshot, int r, List<BlockPos> spots) {
        plan.begin();
        int side = r * 2 + 1;
        int[] lowest = new int[side * side];
        java.util.Arrays.fill(lowest, Integer.MAX_VALUE);
        int limit = r * r + r;
        Snapshot.each(snapshot, (dx, dy, dz, state) -> {
            if (dx * dx + dz * dz > limit || Math.abs(dx) > r || Math.abs(dz) > r || !Snapshot.dreamable(state)) {
                return;
            }
            plan.set(at.add(dx, dy, dz), state);
            int k = (dz + r) * side + dx + r;
            if (dy < lowest[k]) {
                lowest[k] = dy;
            }
        });
        int floor = 0;
        for (int dz = -r; dz <= r; dz++) {
            for (int dx = -r; dx <= r; dx++) {
                int low = lowest[(dz + r) * side + dx + r];
                if (low == Integer.MAX_VALUE) {
                    continue;
                }
                double dist = Math.sqrt(dx * dx + dz * dz);
                int depth = 1 + (int)Math.round((r - dist) * 0.8);
                for (int k = 1; k <= depth; k++) {
                    boolean rim = k == depth && dist > r - 1.6;
                    plan.set(at.add(dx, low - k, dz), rim ? ModBlocks.CLOUD_WOOL.getDefaultState() : k == 3 && depth >= 6 ? Blocks.CALCITE.getDefaultState() : ModBlocks.DREAMSTONE.getDefaultState());
                }
                // under it, like the islands of the plane: roots of stone, some with a crystal at the tip
                long h = com.windykindy49.dreamrift.plane.PlaneField.hash(at.asLong() + 31, dx, dz);
                int more = 0;
                if ((h >>> 4 & 15) == 0 && depth >= 3 && dist < r - 1.6) {
                    more = 2 + (int)(h >>> 8 & 3) + depth / 4;
                    for (int k = 1; k <= more; k++) {
                        plan.set(at.add(dx, low - depth - k, dz), ModBlocks.DREAMSTONE.getDefaultState());
                    }
                    if ((h >>> 10 & 1) == 0) {
                        more++;
                        plan.set(at.add(dx, low - depth - more, dz), Blocks.AMETHYST_CLUSTER.getDefaultState().with(net.minecraft.block.AmethystClusterBlock.FACING, Direction.DOWN));
                    }
                }
                floor = Math.min(floor, low - depth - more);
            }
        }
        plan.box(at.add(-r, floor, -r), at.add(r, 12, r));
        BlockPos.Mutable p = new BlockPos.Mutable();
        for (int dz = -r + 1; dz < r; dz++) {
            for (int dx = -r + 1; dx < r; dx++) {
                if (dx * dx + dz * dz > (r - 1) * (r - 1)) {
                    continue;
                }
                for (int dy = 6; dy >= -4; dy--) {
                    p.set(at.getX() + dx, at.getY() + dy, at.getZ() + dz);
                    BlockState below = plan.world.getBlockState(p.down());
                    if (below.isSolidBlock(plan.world, p.down())) {
                        if (plan.world.getBlockState(p).getCollisionShape(plan.world, p).isEmpty() && plan.world.getBlockState(p.up()).getCollisionShape(plan.world, p.up()).isEmpty()
                            && plan.world.getFluidState(p).isEmpty()) {
                            spots.add(p.toImmutable());
                        }
                        break;
                    }
                }
            }
        }
    }

    /** Of a bedroom whose bed has a ceiling over it: the places to stand on that are as high as the bed, or nearly; none if one sleeps under the sky. */
    private static List<BlockPos> inside(Plan plan, BlockPos bed, List<BlockPos> found) {
        List<BlockPos> out = new ArrayList<>();
        boolean roof = false;
        for (int dy = 2; dy <= 5 && !roof; dy++) {
            roof = plan.world.getBlockState(bed.up(dy)).isSolidBlock(plan.world, bed.up(dy));
        }
        if (!roof) {
            return out;
        }
        for (BlockPos top : found) {
            for (int dy : new int[]{0, -1, 1}) {
                BlockPos p = new BlockPos(top.getX(), bed.getY() + dy, top.getZ());
                if (plan.world.getBlockState(p.down()).isSolidBlock(plan.world, p.down()) && plan.world.getBlockState(p).getCollisionShape(plan.world, p).isEmpty() && plan.world.getBlockState(p.up()).getCollisionShape(plan.world, p.up()).isEmpty()
                    && plan.world.getFluidState(p).isEmpty()) {
                    out.add(p);
                    break;
                }
            }
        }
        // (a corner behind the bed is no room)
        return out.size() < 3 ? List.of() : out;
    }

    static void pad(Plan plan, BlockPos middle, int r, BlockState state) {
        for (int dz = -r; dz <= r; dz++) {
            for (int dx = -r; dx <= r; dx++) {
                if (dx * dx + dz * dz <= r * r + 1) {
                    plan.set(middle.add(dx, 0, dz), state);
                }
            }
        }
        plan.box(middle.add(-r, 0, -r), middle.add(r, 0, r));
    }

    /** A place to stand at or near {@code pos}: air two high over something to stand on. */
    public static BlockPos standNear(ServerWorld world, BlockPos pos) {
        for (int r = 1; r <= 4; r++) {
            for (BlockPos p : BlockPos.iterate(pos.add(-r, -1, -r), pos.add(r, 1, r))) {
                if (!p.equals(pos) && !world.getBlockState(p.down()).getCollisionShape(world, p.down()).isEmpty() && world.getBlockState(p).getCollisionShape(world, p).isEmpty()
                    && world.getBlockState(p.up()).getCollisionShape(world, p.up()).isEmpty()) {
                    return p.toImmutable();
                }
            }
        }
        return pos;
    }

    /** Where the paths of the last dream built come ashore; kept so that a walk along every one of them can be checked. */
    public static final List<BlockPos> LANDINGS = new ArrayList<>();

    /**
     * A path of light between two islands that ends, on either shore, at a spot where one can stand: never in a wall, never under a ledge.
     * {@code from} and {@code to} are the standable spots of the two islands. What stands in the way within the islands is opened two blocks high.
     */
    static void bridgeTo(Plan plan, List<BlockPos> from, List<BlockPos> to) {
        plan.laid();
        if (from.isEmpty() || to.isEmpty()) {
            return;
        }
        double cx = 0.0, cz = 0.0;
        for (BlockPos p : to) {
            cx += p.getX();
            cz += p.getZ();
        }
        cx /= to.size();
        cz /= to.size();
        BlockPos a = from.get(0), b = to.get(0);
        double best = Double.MAX_VALUE;
        for (BlockPos p : from) {
            double q = (p.getX() - cx) * (p.getX() - cx) + (p.getZ() - cz) * (p.getZ() - cz);
            if (q < best) {
                best = q;
                a = p;
            }
        }
        for (int pass = 0; pass < 2; pass++) {
            best = Double.MAX_VALUE;
            for (BlockPos p : to) {
                double q = p.getSquaredDistance(a);
                if (q < best) {
                    best = q;
                    b = p;
                }
            }
            best = Double.MAX_VALUE;
            for (BlockPos p : from) {
                double q = p.getSquaredDistance(b);
                if (q < best) {
                    best = q;
                    a = p;
                }
            }
        }
        double dx = b.getX() - a.getX(), dz = b.getZ() - a.getZ();
        double len = Math.max(Math.sqrt(dx * dx + dz * dz), 0.001);
        double ux = dx / len, uz = dz / len;
        int steps = (int)Math.ceil(len * 2.0);
        int lastY = a.getY() - 1;
        BlockPos[] before = new BlockPos[2];
        for (int i = 0; i <= steps; i++) {
            double t = len * i / Math.max(steps, 1);
            int y = (int)Math.round(MathHelper.lerp(t / len, a.getY() - 1, b.getY() - 1));
            // never more than one block of step at a time
            y = MathHelper.clamp(y, lastY - 1, lastY + 1);
            lastY = y;
            for (int w = 0; w <= 1; w++) {
                BlockPos p = BlockPos.ofFloored(a.getX() + 0.5 + ux * t - uz * w, y, a.getZ() + 0.5 + uz * t + ux * w), last = before[w];
                if (last != null && last.getX() != p.getX() && last.getZ() != p.getZ()) {
                    // (from corner to corner nobody walks: of the two blocks beside the step the one nearer the middle of the path is laid as well)
                    BlockPos one = new BlockPos(p.getX(), y, last.getZ()), other = new BlockPos(last.getX(), y, p.getZ());
                    glaze(plan, aside(one, a, ux, uz) <= aside(other, a, ux, uz) ? one : other, ux, uz);
                }
                before[w] = p;
                glaze(plan, p, ux, uz);
            }
        }
        plan.box(new BlockPos(Math.min(a.getX(), b.getX()) - 2, Math.min(a.getY(), b.getY()) - 3, Math.min(a.getZ(), b.getZ()) - 2),
            new BlockPos(Math.max(a.getX(), b.getX()) + 2, Math.max(a.getY(), b.getY()) + 4, Math.max(a.getZ(), b.getZ()) + 2));
        LANDINGS.add(b.toImmutable());
    }

    /** One block of a path, and room for whoever walks on it. */
    private static void glaze(Plan plan, BlockPos p, double ux, double uz) {
        BlockState there = plan.world.getBlockState(p);
        if (there.getCollisionShape(plan.world, p).isEmpty() || !there.isFullCube(plan.world, p)) {
            // (its light runs away from the bed: a way leads one on)
            plan.set(p, com.windykindy49.dreamrift.block.PlaneBlocks.Glaze.towards(p.getX(), p.getZ(), ux, uz));
        }
        for (int h = 1; h <= 2; h++) {
            BlockPos q = p.up(h);
            BlockState over = plan.world.getBlockState(q);
            if (!over.isAir() && !(over.getBlock() instanceof BedBlock)) {
                plan.set(q, Blocks.AIR.getDefaultState());
            }
        }
    }

    /** How far a block lies from the middle of a path two blocks wide that sets out from here in this direction. */
    private static double aside(BlockPos p, BlockPos from, double ux, double uz) {
        return Math.abs((p.getZ() - from.getZ()) * ux - (p.getX() - from.getX()) * uz - 0.5);
    }

    /**
     * Where an islet of this reach may lie, so far out from the bed and as near as can be to the side it is wanted on: a place where there is nothing yet, from
     * so far below its ground to so far above, and to which a path can be laid without cutting through what is there. If all is taken at that distance it lies
     * farther out, and if there is no such place at all, where it is least in the way.
     */
    static BlockPos berth(Plan plan, BlockPos o, double angle, int out, int dy, int r, int below, int above, boolean way) {
        BlockPos best = null;
        int least = Integer.MAX_VALUE;
        for (int far = out; least > 0 && (far == out || far + r < EDGE); far += 6) {
            for (int k = 0; k < 28 && least > 0; k++) {
                double a = angle + (k + 1) / 2 * (Math.PI / 14.0) * (k % 2 == 0 ? 1 : -1);
                BlockPos at = o.add((int)Math.round(Math.cos(a) * far), dy, (int)Math.round(Math.sin(a) * far));
                int n = crowd(plan, o, at, r + 1, below, above, way, least);
                if (n < least) {
                    least = n;
                    best = at;
                }
            }
        }
        plan.begin();
        return best;
    }

    /** How much stands where an islet would lie and where the path to it would go; counted no farther than to this many. */
    private static int crowd(Plan plan, BlockPos o, BlockPos at, int r, int below, int above, boolean way, int enough) {
        int n = 0;
        for (BlockPos p : BlockPos.iterate(at.add(-r, -below, -r), at.add(r, above, r))) {
            int dx = p.getX() - at.getX(), dz = p.getZ() - at.getZ();
            if (dx * dx + dz * dz <= r * r && !plan.world.getBlockState(p).isAir() && ++n >= enough) {
                return n;
            }
        }
        double dx = at.getX() - o.getX(), dz = at.getZ() - o.getZ(), len = Math.sqrt(dx * dx + dz * dz);
        // (near the room the paths all draw together, and there is nothing yet to cut through)
        for (double t = 10.0; way && t < len - r; t += 1.0) {
            BlockPos on = o.add((int)Math.round(dx / len * t), (int)Math.round((at.getY() - o.getY()) * t / len), (int)Math.round(dz / len * t));
            for (BlockPos p : BlockPos.iterate(on.add(-1, -1, -1), on.add(1, 2, 1))) {
                if (!plan.world.getBlockState(p).isAir() && ++n >= enough) {
                    return n;
                }
            }
        }
        return n;
    }

    /** As above, towards something round and flat of radius {@code r} around {@code at}: the path comes ashore at its near rim. */
    static void bridgeTo(Plan plan, List<BlockPos> from, BlockPos o, BlockPos at, int r) {
        double dx = o.getX() - at.getX(), dz = o.getZ() - at.getZ();
        double len = Math.max(Math.sqrt(dx * dx + dz * dz), 0.001);
        List<BlockPos> shore = new ArrayList<>();
        shore.add(at.add((int)Math.round(dx / len * (r - 1)), 0, (int)Math.round(dz / len * (r - 1))));
        bridgeTo(plan, from, shore);
    }

    /** The pit a fall leaves in a dream: a shaft with a stair of stone around it and dreams lying on the soft floor. */
    private static void chasm(Plan plan, BlockPos top) {
        int depth = 12;
        BlockState stone = ModBlocks.DREAMSTONE.getDefaultState();
        for (int dy = -1; dy >= -depth - 1; dy--) {
            for (int dz = -4; dz <= 4; dz++) {
                for (int dx = -4; dx <= 4; dx++) {
                    int q = dx * dx + dz * dz;
                    boolean wall = q > 9 && q <= 18;
                    boolean rim = dy == -1 && q > 5 && q <= 18;
                    boolean floor = dy == -depth - 1 && q <= 9;
                    if (wall || rim || floor) {
                        plan.set(top.add(dx, dy, dz), stone);
                    }
                }
            }
        }
        // a winding stair hugging the wall
        int[][] ring = {{3, 0}, {3, 1}, {2, 2}, {1, 3}, {0, 3}, {-1, 3}, {-2, 2}, {-3, 1}, {-3, 0}, {-3, -1}, {-2, -2}, {-1, -3}, {0, -3}, {1, -3}, {2, -2}, {3, -1}};
        for (int i = 0; i < depth; i++) {
            int[] c = ring[i % ring.length];
            plan.set(top.add(c[0], -depth + i, c[1]), stone);
            int[] n = ring[(i + 1) % ring.length];
            plan.set(top.add(n[0], -depth + i, n[1]), stone);
        }
        for (int dz = -2; dz <= 2; dz++) {
            for (int dx = -2; dx <= 2; dx++) {
                if (dx * dx + dz * dz <= 5) {
                    plan.set(top.add(dx, -depth, dz), ModBlocks.CLOUD_WOOL.getDefaultState());
                }
            }
        }
        plan.box(top.add(-4, -depth - 1, -4), top.add(4, 2, 4));
        for (int i = 0; i < 5; i++) {
            mote(plan, Vec3d.ofBottomCenter(top.add(plan.random.nextInt(3) - 1, -depth + 1, plan.random.nextInt(3) - 1)).add(0.0, 0.6, 0.0));
        }
    }

    /** A piece of another world hanging over an island. */
    private static void shard(Plan plan, BlockPos middle, boolean nether) {
        for (int dy = -2; dy <= 2; dy++) {
            for (int dz = -3; dz <= 3; dz++) {
                for (int dx = -3; dx <= 3; dx++) {
                    double q = dx * dx + dz * dz + dy * dy * 2.6;
                    if (q <= 7.5 + plan.random.nextDouble() * 2.5) {
                        BlockState st = nether
                            ? (plan.random.nextInt(7) == 0 ? Blocks.GLOWSTONE : plan.random.nextInt(5) == 0 ? Blocks.NETHER_QUARTZ_ORE : Blocks.NETHERRACK).getDefaultState()
                            : (plan.random.nextInt(6) == 0 ? Blocks.PURPUR_BLOCK : Blocks.END_STONE).getDefaultState();
                        plan.set(middle.add(dx, dy, dz), st);
                    }
                }
            }
        }
        plan.box(middle.add(-3, -2, -3), middle.add(3, 2, 3));
        for (int i = 0; i < 4; i++) {
            mote(plan, Vec3d.ofBottomCenter(middle.add(plan.random.nextInt(5) - 2, -4, plan.random.nextInt(5) - 2)));
        }
    }

    static void mote(Plan plan, Vec3d at) {
        // while a Great Nightmare is abroad there are fewer dreams in every dream
        if (Invasion.takes(plan.world.getServer(), plan.asked++)) {
            return;
        }
        DreamMoteEntity mote = new DreamMoteEntity(ModEntities.DREAM_MOTE, plan.world);
        mote.setPosition(at);
        plan.world.spawnEntity(mote);
        plan.motes++;
    }

    static void shade(Plan plan, BlockPos at, EntityType<?> of, boolean fromDiary) {
        ShadeEntity shade = new ShadeEntity(ModEntities.SHADE, plan.world);
        shade.setSource(of);
        shade.setFromDiary(fromDiary);
        shade.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, plan.random.nextFloat() * 360.0F, 0.0F);
        shade.setPersistent();
        plan.world.spawnEntity(shade);
    }

    private static List<BlockPos> spotsNear(Plan plan, BlockPos middle) {
        List<BlockPos> near = new ArrayList<>();
        for (BlockPos s : plan.spots) {
            if (s.getSquaredDistance(middle) <= 81.0) {
                near.add(s);
            }
        }
        return near.isEmpty() ? plan.spots : near;
    }

    static BlockPos pick(Plan plan, List<BlockPos> from) {
        return from.get(plan.random.nextInt(from.size()));
    }
}
