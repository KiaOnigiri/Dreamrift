package com.windykindy49.dreamrift.plane;

import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Garden;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.core.Visits;
import com.windykindy49.dreamrift.entity.RiftEntity;
import com.windykindy49.dreamrift.item.DreamVialItem;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.PointedDripstoneBlock;
import net.minecraft.block.enums.Thickness;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * The nest of the Eater of Dreams, and the way to it. The Eater lives far up the streams, and on its way down to where the sleepers are
 * it bites the rifts it passes. What is left of them hangs over the streams of the middle and upper reaches, and the dark that still
 * runs out of each runs towards the nest: so it is found. At the nest is a threshold ringed with teeth, a bowl, and a maw. The maw
 * opens to one who has put into the bowl what the Eater is owed: a ripe crystal of onirite, sixty-four dreams out of a vial, and, the
 * first time, an island of their own dream, which is then gone from that dream for good.
 *
 * <p>There are eight nests in a world, one to each eighth of the upper reaches, so that no dreamer is a world away from one. Where they
 * lie is worked out from the world's number, like everything else on the plane.
 */
public final class Nest {
    /** How many nests there are, how wide the threshold is, and how far from the middle of the plane they are looked for. */
    public static final int SITES = 8, RADIUS = 9, NEAR = 3300, SPAN = 900;
    /** Bitten rifts hang on a lattice of this size: about one cell in four has one, and within DENSE blocks of a nest one in two. */
    public static final int TRAIL_CELL = 96;
    public static final double DENSE = 500.0;
    /** How many dreams the bowl takes out of a vial. */
    public static final int DREAMS = 64;
    /** How long one has to say yes to giving an island, in ticks. */
    public static final int ASK = 300;
    public static final String KEY = "nest", WINS = "wins.dream_eater";

    /** A nest: the middle of its threshold, the block of the stream's bank it lies against, and the way from the bank to the maw. */
    public record Spot(int index, BlockPos middle, BlockPos bank, Direction out) {
        public double reach(double dx, double dz) {
            return RADIUS * (0.94 + 0.06 * Math.sin(Math.atan2(dz, dx) * 5.0 + this.index));
        }

        public boolean covers(int x, int z) {
            double dx = x - this.middle.getX(), dz = z - this.middle.getZ(), reach = this.reach(dx, dz);
            return dx * dx + dz * dz <= reach * reach;
        }

        public int depth(int x, int z) {
            double dx = x - this.middle.getX(), dz = z - this.middle.getZ();
            double q = (dx * dx + dz * dz) / (double)(RADIUS * RADIUS);
            return q > 1.0 ? 1 : 2 + (int)Math.round((1.0 - q) * 6.0);
        }

        /** The block the bowl is. */
        public BlockPos bowl() {
            return this.middle.up();
        }

        /** Where the maw hangs: beyond the bowl, at the far side of the threshold. */
        public Vec3d maw() {
            BlockPos at = this.middle.offset(this.out, 5).up();
            return new Vec3d(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
        }

        /** Where one stands on coming back out of the nest: between the bowl and the bank. */
        public Vec3d back() {
            BlockPos at = this.middle.offset(this.out, -4).up();
            return new Vec3d(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
        }

        public double far(double x, double z) {
            return Math.hypot(x - (this.middle.getX() + 0.5), z - (this.middle.getZ() + 0.5));
        }
    }

    @SuppressWarnings("unchecked")
    private static final Optional<Spot>[] SPOTS = new Optional[SITES];
    private static final List<Hidden.Put>[] PUTS = new List[SITES];
    private static volatile long SPOTS_FOR;
    private static final Map<Long, Optional<BlockPos>> BITTEN = new ConcurrentHashMap<>();
    /** What hangs on the plane now: the remains of rifts by their cell, and the maws by their nest. */
    private static final Map<Long, RiftEntity> REMAINS = new HashMap<>();
    private static final Map<Integer, RiftEntity> MAWS = new HashMap<>();

    private Nest() {
    }

    public static void init() {
        // a threshold lies level, and the stream at its bank with it
        PlaneField.FLATS.add((x0, z0, x1, z1, into) -> {
            if (Math.max(Math.max(Math.abs(x0), Math.abs(x1)), Math.max(Math.abs(z0), Math.abs(z1))) < NEAR / 2) {
                return;
            }
            for (int k = 0; k < SITES; k++) {
                Spot spot = spot(k);
                if (spot != null && spot.middle().getX() >= x0 - 16 && spot.middle().getX() <= x1 + 16 && spot.middle().getZ() >= z0 - 16 && spot.middle().getZ() <= z1 + 16) {
                    into.add(new PlaneField.Flat(spot.middle().getX() + 0.5, spot.middle().getZ() + 0.5, RADIUS + 1.0, spot.middle().getY()));
                }
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(Nest::tick);
        // a threshold is not to be dug away, nor the nest above it while someone is in it: only the seams inside the Eater tear
        net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, be) -> {
            if (!Plane.is(world) || player.isCreative() || state.isOf(ModBlocks.BELLY_SEAM)) {
                return true;
            }
            if (!kept(pos)) {
                return true;
            }
            if (player instanceof ServerPlayerEntity sp) {
                sp.sendMessage(Text.translatable("message.dreamrift.nest.kept").formatted(Formatting.GRAY), true);
            }
            return false;
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            REMAINS.clear();
            MAWS.clear();
        });
    }

    /** Whether a block of the plane belongs to a threshold, or to a nest that stands over one just now. */
    public static boolean kept(BlockPos pos) {
        Spot spot = nearest(pos.getX(), pos.getZ());
        if (spot == null) {
            return false;
        }
        if (spot.far(pos.getX(), pos.getZ()) <= RADIUS + 2.5 && Math.abs(pos.getY() - spot.middle().getY()) <= 12) {
            return true;
        }
        NestRun run = NestRun.at(spot);
        return run != null && run.holds(pos);
    }

    private static void fresh() {
        if (SPOTS_FOR != PlaneField.salt) {
            synchronized (Nest.class) {
                if (SPOTS_FOR != PlaneField.salt) {
                    java.util.Arrays.fill(SPOTS, null);
                    java.util.Arrays.fill(PUTS, null);
                    BITTEN.clear();
                    SPOTS_FOR = PlaneField.salt;
                }
            }
        }
    }

    /** The nest of one eighth of the upper reaches; null if no room was found for it, which does not happen. */
    public static Spot spot(int index) {
        fresh();
        int k = Math.floorMod(index, SITES);
        Optional<Spot> known = SPOTS[k];
        if (known == null) {
            synchronized (Nest.class) {
                known = SPOTS[k];
                if (known == null) {
                    known = Optional.ofNullable(think(k));
                    SPOTS[k] = known;
                }
            }
        }
        return known.orElse(null);
    }

    private static Spot think(int k) {
        long h = PlaneField.hash(PlaneField.salt + 1201, k, 17);
        double turn = (k + 0.2 + (h & 0xFF) / 255.0 * 0.6) * (Math.PI * 2.0 / SITES), far0 = NEAR + (h >>> 8 & 0xFF) / 255.0 * SPAN;
        for (int n = 0; n < 4000; n++) {
            double a = turn + ((n & 1) == 0 ? 1.0 : -1.0) * (n / 2) * 0.0007, far = far0 + (n * 41) % 240 - 120;
            double[] c = PlaneField.centre(Math.cos(a) * far, Math.sin(a) * far);
            if (c == null) {
                continue;
            }
            int cx = MathHelper.floor(c[0]), cz = MathHelper.floor(c[1]);
            // a nest lies against a stream that can be walked to: not against one that lies adrift
            if (PlaneField.adrift(cx, cz) || PlaneField.tearNear(cx, cz, PlaneField.FLAT_FROM_TEAR) != null) {
                continue;
            }
            for (Direction out : Direction.Type.HORIZONTAL) {
                int steps = 0;
                while (steps < 8 && PlaneField.stream(cx + out.getOffsetX() * steps, cz + out.getOffsetZ() * steps)) {
                    steps++;
                }
                if (steps == 0 || steps >= 8) {
                    continue;
                }
                // the threshold lies against the bank: its rim is the first block that is not stream
                int bx = cx + out.getOffsetX() * steps, bz = cz + out.getOffsetZ() * steps;
                BlockPos bank = new BlockPos(bx, PlaneField.relief ? (int)Math.round(PlaneField.lie(bx + 0.5, bz + 0.5)) : PlaneField.LEVEL, bz);
                BlockPos middle = bank.offset(out, RADIUS - 1);
                Spot spot = new Spot(k, middle, bank, out);
                if (free(spot)) {
                    return spot;
                }
            }
        }
        return null;
    }

    /** Nothing else may be where the threshold is to lie, and no stream but the one it lies against may come near it. */
    private static boolean free(Spot spot) {
        BlockPos m = spot.middle();
        Direction out = spot.out();
        int clear = RADIUS + 6;
        for (int dz = -clear; dz <= clear; dz++) {
            for (int dx = -clear; dx <= clear; dx++) {
                if (dx * dx + dz * dz <= clear * clear && PlaneField.stream(m.getX() + dx, m.getZ() + dz)) {
                    int along = (m.getX() + dx - spot.bank().getX()) * out.getOffsetX() + (m.getZ() + dz - spot.bank().getZ()) * out.getOffsetZ();
                    if (along > 0) {
                        return false;
                    }
                }
            }
        }
        // the way from the bank to the bowl is the threshold's own ground
        for (int along = 0; along < RADIUS; along++) {
            BlockPos p = spot.bank().offset(out, along);
            if (PlaneField.stream(p.getX(), p.getZ()) || !spot.covers(p.getX(), p.getZ())) {
                return false;
            }
        }
        BlockPos foot = spot.bank().offset(out, -1);
        if (!PlaneField.stream(foot.getX(), foot.getZ())) {
            return false;
        }
        int reach = RADIUS + 34;
        return PlaneField.islands(m.getX() - reach, m.getZ() - reach, m.getX() + reach, m.getZ() + reach).isEmpty() && PlaneField.backwaterNear(m.getX(), m.getZ(), reach) == null;
    }

    /** The nest nearest to a spot. */
    public static Spot nearest(double x, double z) {
        int k = MathHelper.floor(Math.atan2(z, x) / (Math.PI * 2.0 / SITES));
        Spot best = null;
        double bestFar = Double.MAX_VALUE;
        for (int n = -1; n <= 1; n++) {
            Spot s = spot(k + n);
            if (s != null && s.far(x, z) < bestFar) {
                bestFar = s.far(x, z);
                best = s;
            }
        }
        return best;
    }

    // ------------------------------------------------------------------------------------------------ what the generator lays

    /** Everything of one threshold that the generator lays. */
    public static List<Hidden.Put> puts(Spot spot) {
        fresh();
        List<Hidden.Put> puts = PUTS[spot.index()];
        if (puts == null) {
            puts = build(spot);
            PUTS[spot.index()] = puts;
        }
        return puts;
    }

    /** The same, for one chunk. */
    public static List<Hidden.Put> blocks(int chunkX, int chunkZ) {
        double x = (chunkX << 4) + 8.0, z = (chunkZ << 4) + 8.0, far = Math.hypot(x, z);
        if (far < NEAR - 200 || far > NEAR + SPAN + 300) {
            return List.of();
        }
        Spot spot = nearest(x, z);
        if (spot == null || Math.abs(x - spot.middle().getX()) > 40 || Math.abs(z - spot.middle().getZ()) > 40) {
            return List.of();
        }
        List<Hidden.Put> out = new ArrayList<>();
        for (Hidden.Put p : puts(spot)) {
            if (p.x() >> 4 == chunkX && p.z() >> 4 == chunkZ) {
                out.add(p);
            }
        }
        return out;
    }

    private static void tooth(List<Hidden.Put> puts, int x, int top, int z, int height) {
        for (int y = 0; y < height; y++) {
            puts.add(new Hidden.Put(x, top + y, z, Blocks.BONE_BLOCK.getDefaultState()));
        }
        puts.add(new Hidden.Put(x, top + height, z, Blocks.POINTED_DRIPSTONE.getDefaultState().with(PointedDripstoneBlock.VERTICAL_DIRECTION, Direction.UP).with(PointedDripstoneBlock.THICKNESS, Thickness.TIP)));
    }

    private static List<Hidden.Put> build(Spot spot) {
        List<Hidden.Put> puts = new ArrayList<>();
        int level = spot.middle().getY(), top = level + 1, mx = spot.middle().getX(), mz = spot.middle().getZ();
        Direction out = spot.out(), side = out.rotateYClockwise();
        BlockState stone = ModBlocks.DREAMSTONE.getDefaultState(), gnawed = ModBlocks.GNAWED_DREAMSTONE.getDefaultState();
        for (int dz = -RADIUS - 1; dz <= RADIUS + 1; dz++) {
            for (int dx = -RADIUS - 1; dx <= RADIUS + 1; dx++) {
                int x = mx + dx, z = mz + dz;
                if (!spot.covers(x, z) || PlaneField.stream(x, z)) {
                    continue;
                }
                int depth = spot.depth(x, z);
                for (int d = 0; d < depth; d++) {
                    // what is left of dreams that were eaten here, trodden hard; under it, plain stone of dreams
                    puts.add(new Hidden.Put(x, level - d, z, d == 0 || d == depth - 1 && depth > 2 ? gnawed : stone));
                }
                // under it the nest is a jaw too: teeth of bone hang from the stone, long ones in the middle, short ones at the rim
                long h = PlaneField.hash(PlaneField.salt + 79, x, z);
                if ((h >>> 3 & 7) == 0 && depth >= 2) {
                    int fang = 1 + (int)(h >>> 6 & 1) + depth / 2;
                    for (int d = 0; d < fang; d++) {
                        puts.add(new Hidden.Put(x, level - depth - d, z, Blocks.BONE_BLOCK.getDefaultState()));
                    }
                    puts.add(new Hidden.Put(x, level - depth - fang, z, Blocks.POINTED_DRIPSTONE.getDefaultState().with(PointedDripstoneBlock.VERTICAL_DIRECTION, Direction.DOWN)
                        .with(PointedDripstoneBlock.THICKNESS, Thickness.TIP)));
                }
            }
        }
        // a ring of teeth about the rim, open towards the stream
        for (int n = 0; n < 14; n++) {
            double a = n * Math.PI * 2.0 / 14.0 + 0.2;
            int dx = (int)Math.round(Math.cos(a) * (RADIUS - 1.6)), dz = (int)Math.round(Math.sin(a) * (RADIUS - 1.6));
            int along = dx * out.getOffsetX() + dz * out.getOffsetZ(), across = dx * side.getOffsetX() + dz * side.getOffsetZ();
            if (along < -2 && Math.abs(across) <= 4 || !spot.covers(mx + dx, mz + dz) || PlaneField.stream(mx + dx, mz + dz)) {
                continue;
            }
            tooth(puts, mx + dx, top, mz + dz, 2 + (int)(PlaneField.hash(PlaneField.salt + 77, mx + dx, mz + dz) & 3));
        }
        // the jaws about the maw: two great fangs, a lintel of bone across them, and smaller teeth hanging from it
        BlockPos maw = spot.middle().offset(out, 5);
        for (int s : new int[]{-2, 2}) {
            BlockPos foot = maw.offset(side, s);
            tooth(puts, foot.getX(), top, foot.getZ(), 6);
        }
        for (int s = -1; s <= 1; s++) {
            BlockPos over = maw.offset(side, s);
            puts.add(new Hidden.Put(over.getX(), top + 5, over.getZ(), Blocks.BONE_BLOCK.getDefaultState()));
            if (s != 0) {
                puts.add(new Hidden.Put(over.getX(), top + 4, over.getZ(), Blocks.POINTED_DRIPSTONE.getDefaultState().with(PointedDripstoneBlock.VERTICAL_DIRECTION, Direction.DOWN)
                    .with(PointedDripstoneBlock.THICKNESS, Thickness.TIP)));
            }
        }
        puts.add(new Hidden.Put(mx, top, mz, ModBlocks.OFFERING_BOWL.getDefaultState()));
        return puts;
    }

    // ------------------------------------------------------------------------------------------------ the trail

    /** Where the remains of a bitten rift hang in a cell of the trail's lattice; null if the cell has none. */
    public static BlockPos bitten(int cx, int cz) {
        fresh();
        return BITTEN.computeIfAbsent(((long)cx << 32) ^ (cz & 0xFFFFFFFFL), key -> {
            long h = PlaneField.hash(PlaneField.salt + 1301, cx, cz);
            double x = cx * TRAIL_CELL + 8 + (h & 0x7F) / 127.0 * (TRAIL_CELL - 16), z = cz * TRAIL_CELL + 8 + (h >>> 8 & 0x7F) / 127.0 * (TRAIL_CELL - 16);
            // the Eater does not come down as far as the lower reaches
            if (PlaneField.zone(x, z) < 1) {
                return Optional.empty();
            }
            Spot spot = nearest(x, z);
            if (spot == null || spot.far(x, z) < RADIUS + 24) {
                return Optional.empty();
            }
            int pick = (int)(h >>> 20 & 3);
            if (pick != 0 && !(spot.far(x, z) < DENSE && pick == 1)) {
                return Optional.empty();
            }
            BlockPos on = PlaneField.nearestStream(MathHelper.floor(x), MathHelper.floor(z), 24);
            return on == null || PlaneField.backwaterNear(on.getX() + 0.5, on.getZ() + 0.5, 2.0) != null ? Optional.empty() : Optional.of(on.up());
        }).orElse(null);
    }

    /** Which way the nest lies from a spot, as the yaw of one who looks that way. */
    public static float bearing(double x, double z) {
        Spot spot = nearest(x, z);
        return spot == null ? 0.0F : (float)(MathHelper.atan2(spot.middle().getZ() + 0.5 - z, spot.middle().getX() + 0.5 - x) * 180.0 / Math.PI) - 90.0F;
    }

    /** The eight winds, for telling which way the marks of teeth point. */
    public static String wind(float yaw) {
        String[] winds = {"south", "south_west", "west", "north_west", "north", "north_east", "east", "south_east"};
        return winds[Math.floorMod(Math.round(yaw / 45.0F), 8)];
    }

    private static void tick(MinecraftServer server) {
        ServerWorld plane = Plane.world(server);
        if (server.getTicks() % 20 == 13) {
            // which island of their own dream a dreamer stood on last: that is the one the bowl will ask for
            ServerWorld dreams = DreamWorld.world(server);
            if (dreams != null) {
                for (ServerPlayerEntity player : dreams.getPlayers()) {
                    Dreamer d = DreamerState.of(player);
                    if (!Garden.inOwn(player, d) || !player.isOnGround()) {
                        continue;
                    }
                    for (long[] isle : d.isles) {
                        double dx = player.getX() - (isle[0] + 0.5), dz = player.getZ() - (isle[2] + 0.5);
                        if (dx * dx + dz * dz <= (Visits.RADIUS + 2.0) * (Visits.RADIUS + 2.0) && Math.abs(player.getY() - isle[1]) < 12.0) {
                            d.lastIsle = isle[3];
                        }
                    }
                }
            }
        }
        if (plane == null || server.getTicks() % 40 != 23) {
            return;
        }
        List<ServerPlayerEntity> walkers = new ArrayList<>();
        for (ServerPlayerEntity p : plane.getPlayers()) {
            if (SleepManager.isAsleep(p) && !p.isSpectator()) {
                walkers.add(p);
            }
        }
        for (ServerPlayerEntity p : walkers) {
            if (PlaneField.zone(p.getX(), p.getZ()) < 1) {
                continue;
            }
            int pcx = Math.floorDiv(p.getBlockX(), TRAIL_CELL), pcz = Math.floorDiv(p.getBlockZ(), TRAIL_CELL);
            for (int dz = -1; dz <= 1; dz++) {
                for (int dx = -1; dx <= 1; dx++) {
                    long key = ((long)(pcx + dx) << 32) ^ ((pcz + dz) & 0xFFFFFFFFL);
                    BlockPos at = bitten(pcx + dx, pcz + dz);
                    RiftEntity has = REMAINS.get(key);
                    if (at == null || has != null && !has.isRemoved() || at.getSquaredDistance(p.getX(), at.getY(), p.getZ()) > 112.0 * 112.0 || !plane.isChunkLoaded(at.getX() >> 4, at.getZ() >> 4)) {
                        continue;
                    }
                    RiftEntity rift = ModEntities.RIFT.create(plane);
                    rift.setup(null, "", RiftEntity.REMAINS);
                    rift.setLook(RiftEntity.BITTEN);
                    rift.setBearing(bearing(at.getX() + 0.5, at.getZ() + 0.5));
                    rift.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0.0F, 0.0F);
                    plane.spawnEntity(rift);
                    REMAINS.put(key, rift);
                }
            }
            Spot spot = nearest(p.getX(), p.getZ());
            if (spot != null && spot.far(p.getX(), p.getZ()) < 112.0) {
                RiftEntity maw = MAWS.get(spot.index());
                Vec3d at = spot.maw();
                if ((maw == null || maw.isRemoved()) && plane.isChunkLoaded(MathHelper.floor(at.x) >> 4, MathHelper.floor(at.z) >> 4)) {
                    maw = ModEntities.RIFT.create(plane);
                    maw.setup(null, Integer.toString(spot.index()), RiftEntity.MAW);
                    maw.setLook(RiftEntity.BITTEN);
                    maw.refreshPositionAndAngles(at.x, at.y, at.z, 0.0F, 0.0F);
                    plane.spawnEntity(maw);
                    MAWS.put(spot.index(), maw);
                }
                if (spot.far(p.getX(), p.getZ()) < RADIUS + 6.0) {
                    Sonnik.learn(p, "nest");
                }
            }
        }
        // what no walker is near is not there to be seen
        for (Iterator<RiftEntity> it = java.util.stream.Stream.concat(REMAINS.values().stream(), MAWS.values().stream()).toList().iterator(); it.hasNext();) {
            RiftEntity rift = it.next();
            boolean near = false;
            for (ServerPlayerEntity p : walkers) {
                near |= p.squaredDistanceTo(rift) < 150.0 * 150.0;
            }
            if (!near && !rift.isRemoved()) {
                rift.discard();
            }
        }
        REMAINS.values().removeIf(r -> r.isRemoved());
        MAWS.values().removeIf(r -> r.isRemoved());
    }

    /** Someone looks into what is left of a bitten rift. */
    public static void look(ServerPlayerEntity player, RiftEntity rift) {
        if (rift.getKind() == RiftEntity.MAW) {
            NbtCompound n = DreamerState.of(player).memory.getCompound(KEY);
            player.sendMessage(Text.translatable(n.getBoolean("open") ? "message.dreamrift.nest.maw_open" : "message.dreamrift.nest.maw_shut").formatted(Formatting.DARK_RED), true);
            Sonnik.learn(player, "nest");
            return;
        }
        player.sendMessage(Text.translatable("message.dreamrift.nest.bitten", Text.translatable("message.dreamrift.wind." + wind(rift.getBearing()))).formatted(Formatting.DARK_RED), true);
        Sonnik.learn(player, "eater_trail");
    }

    // ------------------------------------------------------------------------------------------------ the bowl

    private static boolean eaten(Dreamer d, long key) {
        for (long l : d.memory.getCompound(KEY).getLongArray("eaten")) {
            if (l == key) {
                return true;
            }
        }
        return false;
    }

    /** Whether this place was given to the Eater: such a place is never an island of this dreamer's dream again. */
    public static boolean given(Dreamer d, long placeKey) {
        return d.memory.contains(KEY) && eaten(d, placeKey);
    }

    /** What the bowl still wants of this dreamer before the maw opens to them. */
    public static List<String> owed(Dreamer d) {
        NbtCompound n = d.memory.getCompound(KEY);
        List<String> out = new ArrayList<>();
        if (!n.getBoolean("onirite")) {
            out.add("onirite");
        }
        if (!n.getBoolean("dreams")) {
            out.add("dreams");
        }
        if (!n.getBoolean("island")) {
            out.add("island");
        }
        return out;
    }

    public static boolean open(Dreamer d) {
        return d.memory.getCompound(KEY).getBoolean("open");
    }

    private static void taken(ServerPlayerEntity player, BlockPos bowl, String what) {
        ServerWorld world = player.getServerWorld();
        world.playSound(null, bowl, ModSounds.OFFERING_TAKEN, SoundCategory.BLOCKS, 0.9F, 1.0F);
        world.spawnParticles(ModParticles.NIGHTMARE_DUST, bowl.getX() + 0.5, bowl.getY() + 0.6, bowl.getZ() + 0.5, 24, 0.2, 0.3, 0.2, 0.03);
        player.sendMessage(Text.translatable("message.dreamrift.nest.took_" + what).formatted(Formatting.DARK_RED), false);
    }

    /** A dreamer uses the bowl with what they hold. */
    public static void offer(ServerPlayerEntity player, Hand hand, BlockPos bowl) {
        Dreamer d = DreamerState.of(player);
        if (!SleepManager.isAsleep(player) || !Plane.is(player.getWorld())) {
            return;
        }
        Sonnik.learn(player, "offerings");
        NbtCompound n = d.memory.getCompound(KEY);
        if (n.getBoolean("open")) {
            player.sendMessage(Text.translatable("message.dreamrift.nest.maw_open").formatted(Formatting.DARK_RED), true);
            return;
        }
        ItemStack held = player.getStackInHand(hand);
        long now = player.getServer().getOverworld().getTime();
        boolean changed = false;
        if (held.isOf(ModItems.MATURE_ONIRITE) && !n.getBoolean("onirite")) {
            held.decrement(1);
            n.putBoolean("onirite", true);
            taken(player, bowl, "onirite");
            changed = true;
        } else if (held.isOf(ModItems.DREAM_VIAL) && !n.getBoolean("dreams")) {
            int has = DreamVialItem.dreams(held);
            if (has < DREAMS) {
                player.sendMessage(Text.translatable("message.dreamrift.nest.vial_short", has, DREAMS).formatted(Formatting.GRAY), true);
                return;
            }
            DreamVialItem.setDreams(held, has - DREAMS);
            n.putBoolean("dreams", true);
            taken(player, bowl, "dreams");
            changed = true;
        } else if (n.getBoolean("onirite") && n.getBoolean("dreams") && !n.getBoolean("island")) {
            // the third thing is not carried: it is the island of their own dream they stood on last
            Visits.Place place = d.lastIsle == 0L ? null : d.places.get(d.lastIsle);
            long body = Visits.cell(d.bodyWorld, MathHelper.floor(d.bodyX) >> 4, MathHelper.floor(d.bodyZ) >> 4);
            if (place == null) {
                player.sendMessage(Text.translatable("message.dreamrift.nest.no_island").formatted(Formatting.GRAY), false);
                return;
            }
            if (place.key() == body) {
                player.sendMessage(Text.translatable("message.dreamrift.nest.island_home").formatted(Formatting.GRAY), false);
                return;
            }
            if (n.getLong("ask") != place.key() || now - n.getLong("ask_t") > ASK) {
                n.putLong("ask", place.key());
                n.putLong("ask_t", now);
                d.memory.put(KEY, n);
                player.sendMessage(Text.translatable("message.dreamrift.nest.ask_island", place.x, place.z, new net.minecraft.util.Identifier(place.world).getPath()).formatted(Formatting.DARK_RED), false);
                return;
            }
            d.places.remove(place.key());
            long[] was = n.getLongArray("eaten"), grown = java.util.Arrays.copyOf(was, was.length + 1);
            grown[was.length] = place.key();
            n.putLongArray("eaten", grown);
            n.remove("ask");
            n.putBoolean("island", true);
            d.lastIsle = 0L;
            taken(player, bowl, "island");
            changed = true;
        } else {
            List<String> owed = owed(d);
            if (!owed.isEmpty()) {
                player.sendMessage(Text.translatable("message.dreamrift.nest.wants_" + owed.get(0)).formatted(Formatting.GRAY), true);
            }
        }
        if (changed) {
            if (n.getBoolean("onirite") && n.getBoolean("dreams") && n.getBoolean("island")) {
                n.putBoolean("open", true);
                player.getWorld().playSound(null, bowl, ModSounds.MAW_OPENS, SoundCategory.BLOCKS, 1.2F, 1.0F);
                player.sendMessage(Text.translatable("message.dreamrift.nest.opens").formatted(Formatting.DARK_RED), false);
                Sonnik.learn(player, "nest");
            }
            d.memory.put(KEY, n);
        }
    }

    /** Someone steps into a maw. It lets in only those it has been fed by. */
    public static void step(ServerPlayerEntity player, RiftEntity maw) {
        Dreamer d = DreamerState.of(player);
        if (!SleepManager.isAsleep(player) || !Plane.is(player.getWorld())) {
            return;
        }
        int index;
        try {
            index = Integer.parseInt(maw.getOwnerName());
        } catch (NumberFormatException e) {
            return;
        }
        Spot spot = spot(index);
        NbtCompound n = d.memory.getCompound(KEY);
        if (spot == null) {
            return;
        }
        if (!n.getBoolean("open")) {
            player.sendMessage(Text.translatable("message.dreamrift.nest.maw_shut").formatted(Formatting.DARK_RED), true);
            return;
        }
        if (NestRun.enter(player, spot)) {
            // what was put into the bowl is spent; the island, once given, is not asked for again
            n.putBoolean("open", false);
            n.putBoolean("onirite", false);
            n.putBoolean("dreams", false);
            d.memory.put(KEY, n);
        }
    }
}
