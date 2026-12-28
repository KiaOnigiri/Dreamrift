package com.windykindy49.dreamrift.plane;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.MobDreams;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.core.Stars;
import com.windykindy49.dreamrift.entity.DreamEaterEntity;
import com.windykindy49.dreamrift.entity.RiftEntity;
import com.windykindy49.dreamrift.entity.WanderingNightmareEntity;
import com.windykindy49.dreamrift.item.DreamEssenceItem;
import com.windykindy49.dreamrift.item.DreamVialItem;
import com.windykindy49.dreamrift.item.EaterItems;
import com.windykindy49.dreamrift.item.StoryPageItem;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * The way through a nest, and the fight at the end of it. Behind the maw the nest hangs high over its threshold: a start, four rooms
 * put together out of dreams the Eater did not finish, the narrow ways between them, a hall where nothing crumbles, and the round floor
 * the Eater lies on. Whatever is behind the foremost walker falls away into the void. On the round floor the Eater wakes.
 *
 * <p>It eats the floor from under those who fight it; it feeds on the dreams they carry; it swallows one of them, who has to break out
 * of the small dream inside it; and a seed of nightmare put into its mouth stuns it. Its hide turns most of a blow: the time to hurt it
 * is while it is stunned.
 */
public final class NestRun {
    /** How high over the threshold the nest hangs. */
    public static final int UP = 44;
    /** Along its way, in blocks from the start: the rooms, the hall, the round floor. */
    public static final int ROOMS = 4, ROOM_R = 7, FIRST_ROOM = 14, ROOM_STEP = 22, HALL = 104, HALL_R = 5, FLOOR = 129, FLOOR_R = 14;
    /** The ground falls away this far behind the foremost walker, so many columns a tick. */
    public static final int BEHIND = 10, FALLS_A_TICK = 5;
    /** The fight begins when someone steps past this; the way back is gone this long after. */
    public static int WAKES_AT = 113, SHUTS_AFTER = 100;
    /** The Eater: its life, how much more for each fighter beyond the first, and what part of a blow gets through its hide. */
    public static float LIFE = 400.0F, LIFE_MORE = 150.0F, HIDE = 0.25F;
    /** It bites the floor so often (by its level), with this much warning, a piece this wide; the middle of the floor it leaves. */
    public static final int[] BITES_EVERY = {160, 130, 100};
    public static int BITE_WARNS = 40, CORE = 4;
    public static double BITE_R = 2.6;
    /** It sips the dreams of a fighter so often, so many at once, and each heals it this much. */
    public static int SIPS_EVERY = 100, SIP = 8;
    public static float SIP_HEALS = 5.0F;
    /** It swallows so often (by its level); the small dream inside has this many seams; out of it, the Eater is hurt and stunned. */
    public static final int[] SWALLOWS_EVERY = {520, 440, 360};
    public static int SEAMS = 3, DIGESTS_AFTER = 200, STUN_BURST = 100, STUN_SEED = 160, SEED_AGAIN = 100;
    public static float BURST_HURTS = 60.0F;
    /** What hangs from the long teeth can be shot down. A lamp that falls on it hurts it so much and stuns it so long; a mobile rings as it breaks, and it listens so long, wherever it is. */
    public static float LAMP_HURTS = 20.0F;
    public static int LAMP_STUNS = 60, MOBILE_STUNS = 60;
    public static final Identifier LOOT = Dreamrift.id("bosses/dream_eater");
    /** For the tests: the Eater does nothing of itself. */
    public static boolean still;
    private static final Map<Integer, NestRun> RUNS = new HashMap<>();

    public static final int WAY = 0, FIGHT = 1, OVER = 2;

    private final Nest.Spot spot;
    private final ServerWorld world;
    private final BlockPos origin;
    private final Direction out, side;
    private final Set<UUID> party = new HashSet<>(), fighters = new HashSet<>();
    private final List<BlockPos> placed = new ArrayList<>();
    /** The columns of the way, nearest the start first: where each is and how far along. */
    private final List<int[]> columns = new ArrayList<>();
    private final Set<BlockPos> floor = new HashSet<>();
    /** What it is woven of about the floor, by the block of each column that lies level with the floor: it can be bitten away as the floor can. And what no bite takes: the long teeth, and what hangs from them. */
    private final Set<BlockPos> brim = new HashSet<>(), kept = new HashSet<>();
    private final Map<BlockPos, Integer> hung = new HashMap<>();
    private final Map<net.minecraft.entity.FallingBlockEntity, UUID> falling = new HashMap<>();
    private final long seed;
    private final Map<UUID, Belly> bellies = new HashMap<>();
    private final List<BlockPos> bitten = new ArrayList<>();
    private int phase = WAY, fallen, front, began, biteAt = -1, nextBite, nextSip, nextSwallow, empty, level = 1;
    private final List<Woven> before = new ArrayList<>();
    private int swept;
    private final Map<String, Integer> sweptOf = new java.util.TreeMap<>();
    private long took;
    private UUID swallowing;
    private int swallowAt = -1;
    private DreamEaterEntity eater;
    private RiftEntity wayOut;

    private record Belly(BlockPos corner, List<BlockPos> blocks, int[] seams, int since) {
        boolean holds(ServerPlayerEntity p) {
            return new Box(this.corner, this.corner.add(7, 6, 7)).contains(p.getPos());
        }
    }

    private NestRun(Nest.Spot spot, ServerWorld world) {
        this.spot = spot;
        this.world = world;
        this.origin = spot.middle().up(UP);
        this.out = spot.out();
        this.side = spot.out().rotateYClockwise();
        this.seed = PlaneField.salt ^ spot.index() * 7919L ^ world.getTime();
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (NestRun run : new ArrayList<>(RUNS.values())) {
                run.tick(server);
            }
        });
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            for (NestRun run : new ArrayList<>(RUNS.values())) {
                run.close();
            }
        });
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, be) -> {
            if (state.isOf(ModBlocks.BELLY_SEAM) && player instanceof ServerPlayerEntity sp) {
                for (NestRun run : new ArrayList<>(RUNS.values())) {
                    run.seam(sp, pos);
                }
            }
        });
    }

    // ------------------------------------------------------------------------------------------------ where things are

    private BlockPos at(int along, int across, int up) {
        return this.origin.offset(this.out, along).offset(this.side, across).up(up);
    }

    /** A spot of the nest by how far along its way it is, how far to the side and how high: for those who look at it from outside the game. */
    public Vec3d spotAt(int along, int across, int up) {
        return Vec3d.ofBottomCenter(this.at(along, across, up));
    }

    /** How far along the way a spot is. */
    public int along(double x, double z) {
        return (int)Math.floor((x - (this.origin.getX() + 0.5)) * this.out.getOffsetX() + (z - (this.origin.getZ() + 0.5)) * this.out.getOffsetZ() + 0.5);
    }

    public Vec3d start() {
        return Vec3d.ofBottomCenter(this.at(0, 0, 1));
    }

    public Vec3d hall() {
        return Vec3d.ofBottomCenter(this.at(HALL, 0, 1));
    }

    public Vec3d middle() {
        return Vec3d.ofBottomCenter(this.at(FLOOR, 0, 1));
    }

    public int phase() {
        return this.phase;
    }

    public DreamEaterEntity eater() {
        return this.eater;
    }

    public Set<UUID> party() {
        return this.party;
    }

    public Set<UUID> fighters() {
        return this.fighters;
    }

    public int front() {
        return this.front;
    }

    public int fallen() {
        return this.fallen;
    }

    public List<int[]> columns() {
        return this.columns;
    }

    public Set<BlockPos> floor() {
        return this.floor;
    }

    public boolean swallowed(UUID who) {
        return this.bellies.containsKey(who);
    }

    public List<BlockPos> seamsOf(UUID who) {
        Belly b = this.bellies.get(who);
        List<BlockPos> out = new ArrayList<>();
        if (b != null) {
            for (BlockPos p : b.blocks) {
                if (this.world.getBlockState(p).isOf(ModBlocks.BELLY_SEAM)) {
                    out.add(p);
                }
            }
        }
        return out;
    }

    /** The run a player is in, if any. */
    public static NestRun of(UUID player) {
        for (NestRun run : RUNS.values()) {
            if (run.party.contains(player)) {
                return run;
            }
        }
        return null;
    }

    public static NestRun at(Nest.Spot spot) {
        return RUNS.get(spot.index());
    }

    /** How far it all reaches: behind the start and beyond the round floor, to the sides, under it and over it. What the Eater has inside it is at the top. */
    private static final int BACK = 10, AHEAD = FLOOR + FLOOR_R + 34, ASIDE = 28, BELOW = NestBowl.DEEP + 14, ABOVE = 46;

    /** The air a nest over this threshold would hang in: from where to where, x y z and x y z. */
    static int[] air(Nest.Spot spot) {
        BlockPos o = spot.middle().up(UP);
        Direction out = spot.out(), side = out.rotateYClockwise();
        BlockPos a = o.offset(out, -BACK).offset(side, -ASIDE), b = o.offset(out, AHEAD).offset(side, ASIDE);
        return new int[]{Math.min(a.getX(), b.getX()), o.getY() - BELOW, Math.min(a.getZ(), b.getZ()), Math.max(a.getX(), b.getX()), o.getY() + ABOVE, Math.max(a.getZ(), b.getZ())};
    }

    private BlockPos low() {
        return this.at(-BACK, -ASIDE, -BELOW);
    }

    private BlockPos high() {
        return this.at(AHEAD, ASIDE, ABOVE);
    }

    /** Whether a block lies in what this nest is built of, the small dreams inside the Eater among it. Once the Eater is beaten nobody minds what is taken from it. */
    public boolean holds(BlockPos pos) {
        return this.phase != OVER && new Box(this.low(), this.high()).expand(1.0).contains(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
    }

    public static boolean inside(ServerPlayerEntity player) {
        return of(player.getUuid()) != null;
    }

    /** Whether something that reaches so far to the sides, up and down from a spot of the plane would be in the air this nest is hung in. */
    public static boolean air(Nest.Spot spot, double x, double y, double z, double reach, double up, double down) {
        double dx = x - (spot.middle().getX() + 0.5), dz = z - (spot.middle().getZ() + 0.5), over = y - (spot.middle().getY() + UP);
        double along = dx * spot.out().getOffsetX() + dz * spot.out().getOffsetZ(), aside = Math.abs(dx * spot.out().getOffsetZ() + dz * spot.out().getOffsetX());
        return over + up > -BELOW - 2 && over - down < ABOVE + 2 && along + reach > -BACK - 2 && along - reach < AHEAD + 2 && aside - reach < ASIDE + 2;
    }

    /** Whether a point lies in the nest that hangs over this threshold, wherever its way leads: known to both sides. */
    public static boolean about(Nest.Spot spot, double x, double y, double z) {
        double dx = x - (spot.middle().getX() + 0.5), dz = z - (spot.middle().getZ() + 0.5), up = y - (spot.middle().getY() + UP);
        double along = dx * spot.out().getOffsetX() + dz * spot.out().getOffsetZ(), aside = Math.abs(dx * spot.out().getOffsetZ() + dz * spot.out().getOffsetX());
        return up > -30.0 && up < 48.0 && along > -16.0 && along < AHEAD && aside < ASIDE;
    }

    // ------------------------------------------------------------------------------------------------ building

    private void put(BlockPos pos, BlockState state) {
        this.world.setBlockState(pos, state, Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
        this.placed.add(pos.toImmutable());
    }

    private void column(int along, int across, BlockState top, BlockState under, int deep) {
        this.put(this.at(along, across, 0), top);
        for (int d = 1; d < deep; d++) {
            this.put(this.at(along, across, -d), under);
        }
        this.columns.add(new int[]{along, across, deep});
    }

    /** The words the nest is told in, as blocks. */
    private static final Map<String, BlockState> WORDS = new java.util.concurrent.ConcurrentHashMap<>();

    static BlockState word(String state) {
        return WORDS.computeIfAbsent(state, text -> {
            try {
                return net.minecraft.command.argument.BlockArgumentParser.block(Registries.BLOCK.getReadOnlyWrapper(), text, false).blockState();
            } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
                throw new IllegalArgumentException("the nest: " + text, e);
            }
        });
    }

    /** The turn that makes a way that runs east run the way this one does. */
    static net.minecraft.util.BlockRotation turn(Direction out) {
        return switch (out) {
            case SOUTH -> net.minecraft.util.BlockRotation.CLOCKWISE_90;
            case WEST -> net.minecraft.util.BlockRotation.CLOCKWISE_180;
            case NORTH -> net.minecraft.util.BlockRotation.COUNTERCLOCKWISE_90;
            default -> net.minecraft.util.BlockRotation.NONE;
        };
    }

    private BlockState turned(String state) {
        return word(state).rotate(turn(this.out));
    }

    /** What is told about a spot of the way: set down there, and falling with it if it is told to. */
    private NestWay.Put about(int along, int across, int up) {
        return new NestWay.Put() {
            @Override
            public void put(int a, int c, int u, String state) {
                NestRun.this.put(NestRun.this.at(along + a, across + c, up + u), NestRun.this.turned(state));
            }

            @Override
            public void column(int a, int c, String ground, String under, int deep) {
                NestRun.this.column(along + a, across + c, NestRun.this.turned(ground), NestRun.this.turned(under), deep);
            }
        };
    }

    /**
     * The whole of the nest is kept awake while anyone is in it, however short the server's sight: the Eater and the pale rift are not
     * written down with their chunks, and a chunk let go before the walker reached it would come back without them.
     */
    private void hold() {
        for (int a = 0; a <= FLOOR + FLOOR_R; a += 16) {
            net.minecraft.util.math.ChunkPos chunk = new net.minecraft.util.math.ChunkPos(this.at(a, 0, 0));
            this.world.getChunkManager().addTicket(com.windykindy49.dreamrift.entity.SleepingBodyEntity.TICKET, chunk, 3, chunk);
        }
        net.minecraft.util.math.ChunkPos end = new net.minecraft.util.math.ChunkPos(this.at(FLOOR + FLOOR_R, 0, 0));
        this.world.getChunkManager().addTicket(com.windykindy49.dreamrift.entity.SleepingBodyEntity.TICKET, end, 3, end);
    }

    /** A block without the water that is in it; none if it is water, or grows in it. (A dream that has been bitten open would run out.) */
    private static BlockState dry(BlockState state) {
        BlockState out = state.contains(net.minecraft.state.property.Properties.WATERLOGGED) ? state.with(net.minecraft.state.property.Properties.WATERLOGGED, false) : state;
        return out.getFluidState().isEmpty() ? out : null;
    }

    private void build() {
        java.util.Random random = new java.util.Random(this.seed);
        this.hold();
        // a server that fell over in the middle of a fight left its nest standing: nothing of that is left in the way of this one
        this.sweep();
        BlockState gnawed = ModBlocks.GNAWED_DREAMSTONE.getDefaultState(), stone = ModBlocks.DREAMSTONE.getDefaultState();
        // where one comes in: over the lip of the maw
        NestWay.start(this.seed, this.about(0, 0, 0));
        // the rooms: each a piece of some creature's dream, with bites out of it; the way through the middle of each is whole
        int from = 3;
        int[] kinds = java.util.stream.IntStream.range(0, NestWay.KINDS).toArray();
        for (int n = kinds.length - 1; n > 0; n--) {
            int o = random.nextInt(n + 1), was = kinds[n];
            kinds[n] = kinds[o];
            kinds[o] = was;
        }
        for (int k = 0; k < ROOMS; k++) {
            int mid = FIRST_ROOM + k * ROOM_STEP;
            // between one dream and the next a piece of somebody's way; one step is missing from every one but the first: it is jumped
            NestWay.path(this.seed, kinds[k], from, mid - ROOM_R, k > 0 ? mid - ROOM_R - 4 : Integer.MIN_VALUE, this.about(0, 0, 0));
            MobDreams.Template t = MobDreams.any(random);
            List<int[]> bites = new ArrayList<>();
            for (int n = 0; n < 3; n++) {
                int ba = random.nextInt(ROOM_R * 2 - 3) - ROOM_R + 2, bc = (3 + random.nextInt(ROOM_R - 3)) * (random.nextBoolean() ? 1 : -1);
                bites.add(new int[]{ba, bc, 2 + random.nextInt(2)});
            }
            for (int a = -ROOM_R; a <= ROOM_R; a++) {
                for (int c = -ROOM_R; c <= ROOM_R; c++) {
                    double far = Math.sqrt(a * a + c * c);
                    if (far > ROOM_R + 0.3) {
                        continue;
                    }
                    boolean way = c >= -1 && c <= 0;
                    double least = 9.0;
                    for (int[] b : bites) {
                        least = Math.min(least, Math.hypot(a - b[0], c - b[1]) - b[2]);
                    }
                    if (least <= 0.0 && !way) {
                        continue;
                    }
                    // (where it has been bitten the marks of teeth are still in it)
                    boolean marks = least < 1.0 && !way;
                    this.column(mid + a, c, marks || dry(t.ground()) == null ? gnawed : dry(t.ground()), marks ? gnawed : far > ROOM_R - 1.4 ? ModBlocks.CLOUD_WOOL.getDefaultState() : t.soil(), 2 + (int)Math.round((ROOM_R - far) * 0.55 + random.nextDouble() * 0.9));
                    if (!way && Math.abs(c) >= 2 && far < ROOM_R - 0.6) {
                        for (MobDreams.Scatter sc : t.scatter()) {
                            if (random.nextFloat() < sc.chance() * 1.5F && dry(sc.block()) != null) {
                                this.put(this.at(mid + a, c, 1), dry(sc.block()));
                                break;
                            }
                        }
                    }
                }
            }
            // something of that dream still stands in it
            for (int n = 0; n < 2; n++) {
                int a = random.nextInt(ROOM_R * 2 - 5) - ROOM_R + 3, c = (3 + random.nextInt(ROOM_R - 4)) * (n == 0 ? 1 : -1);
                BlockPos foot = this.at(mid + a, c, 1);
                if (this.world.getBlockState(foot.down()).isAir() || !this.world.getBlockState(foot).isAir()) {
                    continue;
                }
                BlockState trunk = t.log() != null ? t.log() : t.pillar() != null ? t.pillar() : stone;
                int h = 2 + random.nextInt(3);
                for (int y = 0; y < h; y++) {
                    this.put(foot.up(y), trunk);
                }
                if (t.log() != null && t.leaves() != null) {
                    BlockState leaf = t.leaves().contains(net.minecraft.block.LeavesBlock.PERSISTENT) ? t.leaves().with(net.minecraft.block.LeavesBlock.PERSISTENT, true) : t.leaves();
                    for (BlockPos l : BlockPos.iterate(foot.add(-1, h - 1, -1), foot.add(1, h, 1))) {
                        // half-eaten: some of the crown is not there
                        if (this.world.getBlockState(l).isAir() && random.nextInt(3) != 0 && this.along(l.getX() + 0.5, l.getZ() + 0.5) >= mid - ROOM_R) {
                            this.put(l.toImmutable(), leaf);
                        }
                    }
                }
            }
            if (k > 0) {
                // and something that came to finish what the Eater left
                WanderingNightmareEntity pest = ModEntities.WANDERING_NIGHTMARE.create(this.world);
                BlockPos home = this.at(mid, 0, 1);
                pest.refreshPositionAndAngles(home.getX() + 0.5 + this.side.getOffsetX() * 3.0, home.getY(), home.getZ() + 0.5 + this.side.getOffsetZ() * 3.0, 0.0F, 0.0F);
                pest.weaken(home);
                this.world.spawnEntity(pest);
            }
            from = mid + ROOM_R + 1;
        }
        NestWay.path(this.seed, kinds[ROOMS], from, HALL - HALL_R, Integer.MIN_VALUE, this.about(0, 0, 0));
        java.util.Collections.sort(this.columns, Comparator.comparingInt(c -> c[0]));
        // the hall: nothing falls here, and here one leaves what the Eater would feed on
        NestWay.hall(this.seed, this.about(HALL, 0, 0));
        // the nest itself, and the tongue that leads onto its floor
        this.nest();
        for (int a = HALL + HALL_R + 1; a < FLOOR - FLOOR_R; a++) {
            NestWay.tongue(this.seed, a, this.about(0, 0, 0));
        }
        // what has fallen out of its mouth hangs about on both sides of the way, and beyond the nest
        int first = random.nextInt(NestWay.LOST);
        for (int n = 0; n < 12; n++) {
            int side = (n & 1) == 0 ? 1 : -1, a = n < 8 ? 6 + n * 12 + random.nextInt(5) : FLOOR + FLOOR_R + 10 + (n - 8) / 2 * 6 + random.nextInt(3);
            int c = n < 8 ? 14 + random.nextInt(7) : 6 + (n - 8) * 4 + random.nextInt(4), u = n < 8 ? random.nextInt(15) - 7 : random.nextInt(9) - 3;
            NestWay.lost(this.seed, first + n, this.about(a, c * side, u));
        }
        // the way back out, for one who thinks better of it
        this.wayOut = this.rift(this.at(HALL, -3, 1));
        // and the Eater, asleep on what it has not eaten yet
        this.eater = ModEntities.DREAM_EATER.create(this.world);
        Vec3d mid = this.middle();
        this.eater.refreshPositionAndAngles(mid.x, mid.y, mid.z, this.out.getOpposite().asRotation(), 0.0F);
        this.eater.setBodyYaw(this.out.getOpposite().asRotation());
        this.eater.setHeadYaw(this.out.getOpposite().asRotation());
        this.eater.bind(this);
        this.world.spawnEntity(this.eater);
    }

    /** The round floor and all that is woven about it. */
    private void nest() {
        NestBowl.Laid laid = NestBowl.build(this.seed, (a, c, u, state) -> {
            BlockPos at = this.at(FLOOR + a, c, u);
            boolean floor = a * a + c * c <= FLOOR_R * FLOOR_R + 3;
            if (floor && u >= -1 && u <= 0) {
                this.put(at, this.turned(state));
            } else {
                // (nobody is near it for a while yet: it is woven over the next few ticks, so that no server stands still for it)
                this.unwoven.add(new Woven(at.toImmutable(), this.turned(state)));
            }
            if (floor) {
                if (u == 0) {
                    this.floor.add(at.toImmutable());
                }
            } else if (u >= -2) {
                this.brim.add(this.at(FLOOR + a, c, 0).toImmutable());
            }
        });
        for (long k : laid.kept()) {
            this.kept.add(this.at(FLOOR + NestBowl.along(k), NestBowl.across(k), NestBowl.up(k)).toImmutable());
        }
        laid.hung().forEach((k, links) -> this.hung.put(this.at(FLOOR + NestBowl.along(k), NestBowl.across(k), NestBowl.up(k)).toImmutable(), links));
    }

    private record Woven(BlockPos at, BlockState state) {
    }

    /** What of the nest is told already and not there yet; and how much of it is laid in a tick. */
    private final java.util.ArrayDeque<Woven> unwoven = new java.util.ArrayDeque<>();
    private static final int WEAVES = 2500;

    private void weave(int most) {
        for (int n = 0; n < most && !this.unwoven.isEmpty(); n++) {
            Woven w = this.unwoven.poll();
            this.put(w.at, w.state);
        }
    }

    /** All of it is there at once: for those who cannot wait. */
    public void finish() {
        this.weave(Integer.MAX_VALUE);
    }

    /**
     * Whatever is in the air the nest is to hang in is gone, and whoever is in it but the players. What was there comes back when the nest goes, unless it was a nest itself, that a server left
     * standing when it fell over.
     */
    private void sweep() {
        com.windykindy49.dreamrift.core.DreamerState all = com.windykindy49.dreamrift.core.DreamerState.of(this.world.getServer());
        int bit = 1 << this.spot.index();
        boolean ruin = (all.nests & bit) != 0;
        all.nests |= bit;
        all.markDirty();
        BlockPos a = this.low(), b = this.high();
        int x0 = Math.min(a.getX(), b.getX()), x1 = Math.max(a.getX(), b.getX()), z0 = Math.min(a.getZ(), b.getZ()), z1 = Math.max(a.getZ(), b.getZ()), y0 = a.getY(), y1 = b.getY();
        BlockPos.Mutable p = new BlockPos.Mutable();
        for (int cx = x0 >> 4; cx <= x1 >> 4; cx++) {
            for (int cz = z0 >> 4; cz <= z1 >> 4; cz++) {
                net.minecraft.world.chunk.WorldChunk chunk = this.world.getChunk(cx, cz);
                for (int cy = y0 >> 4; cy <= y1 >> 4; cy++) {
                    int section = this.world.sectionCoordToIndex(cy);
                    // (it hangs in the air, and nearly all of this is empty: only what is not is looked through)
                    if (section < 0 || section >= chunk.getSectionArray().length || chunk.getSection(section).isEmpty()) {
                        continue;
                    }
                    for (int x = Math.max(x0, cx << 4); x <= Math.min(x1, (cx << 4) + 15); x++) {
                        for (int z = Math.max(z0, cz << 4); z <= Math.min(z1, (cz << 4) + 15); z++) {
                            for (int y = Math.max(y0, cy << 4); y <= Math.min(y1, (cy << 4) + 15); y++) {
                                BlockState was = chunk.getBlockState(p.set(x, y, z));
                                if (!was.isAir()) {
                                    if (!ruin) {
                                        this.before.add(new Woven(p.toImmutable(), was));
                                    }
                                    this.world.setBlockState(p, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                                    this.swept++;
                                    this.sweptOf.merge(net.minecraft.registry.Registries.BLOCK.getId(was.getBlock()).getPath() + " at y " + (y - this.spot.middle().getY() - UP), 1, Integer::sum);
                                }
                            }
                        }
                    }
                }
            }
        }
        for (net.minecraft.entity.Entity e : this.world.getOtherEntities(null, new Box(a, b), e -> !(e instanceof net.minecraft.entity.player.PlayerEntity))) {
            e.discard();
        }
    }

    /** For checks: how many blocks were in the way of it when it was built, how many it is built of, and how long that took, in milliseconds. */
    public int swept() {
        return this.swept;
    }

    /** And of what they were, by how high over its floor they hung. */
    public Map<String, Integer> sweptOf() {
        return this.sweptOf;
    }

    public int size() {
        return this.placed.size() + this.unwoven.size();
    }

    public long took() {
        return this.took;
    }

    private RiftEntity rift(BlockPos at) {
        RiftEntity rift = ModEntities.RIFT.create(this.world);
        rift.setup(null, Integer.toString(this.spot.index()), RiftEntity.WAY_OUT);
        rift.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0.0F, 0.0F);
        this.world.spawnEntity(rift);
        return rift;
    }

    // ------------------------------------------------------------------------------------------------ coming and going

    /** Through the maw. False if the nest will not have them now. */
    public static boolean enter(ServerPlayerEntity player, Nest.Spot spot) {
        ServerWorld world = player.getServerWorld();
        NestRun run = RUNS.get(spot.index());
        if (run != null && run.phase != WAY) {
            player.sendMessage(Text.translatable("message.dreamrift.nest.feeding"), true);
            return false;
        }
        if (run == null) {
            run = new NestRun(spot, world);
            RUNS.put(spot.index(), run);
            long from = System.nanoTime();
            run.build();
            run.took = (System.nanoTime() - from) / 1000000L;
        }
        Vec3d to = run.start();
        // one who comes after others comes out beside the foremost of them: the way behind is gone
        for (UUID id : run.party) {
            ServerPlayerEntity ahead = world.getServer().getPlayerManager().getPlayer(id);
            if (ahead != null && run.along(ahead.getX(), ahead.getZ()) >= run.front - 1 && ahead.isOnGround()) {
                to = ahead.getPos();
            }
        }
        run.party.add(player.getUuid());
        world.spawnParticles(ModParticles.NIGHT_DUST, player.getX(), player.getY() + 1.0, player.getZ(), 40, 0.4, 0.8, 0.4, 0.04);
        player.teleport(world, to.x, to.y, to.z, spot.out().asRotation(), 0.0F);
        player.fallDistance = 0.0F;
        world.playSound(null, player.getBlockPos(), ModSounds.RIFT_PASS, SoundCategory.PLAYERS, 0.9F, 0.6F);
        Sonnik.learn(player, "nest");
        return true;
    }

    /** Out by the pale rift: back to the threshold. */
    public static void leave(ServerPlayerEntity player, RiftEntity rift) {
        NestRun run = of(player.getUuid());
        if (run == null || run.swallowed(player.getUuid())) {
            return;
        }
        run.out(player);
    }

    private void out(ServerPlayerEntity player) {
        this.party.remove(player.getUuid());
        Vec3d to = this.spot.back();
        player.teleport(this.world, to.x, to.y, to.z, this.out.getOpposite().asRotation(), 0.0F);
        player.fallDistance = 0.0F;
        player.setVelocity(Vec3d.ZERO);
        player.velocityModified = true;
        this.world.playSound(null, player.getBlockPos(), ModSounds.RIFT_PASS, SoundCategory.PLAYERS, 0.9F, 1.0F);
        if (this.eater != null) {
            this.eater.unsee(player);
        }
    }

    /** The sleeper wakes, however it came about: they are in no nest any more. */
    public static void onWake(ServerPlayerEntity player) {
        NestRun run = of(player.getUuid());
        if (run != null) {
            run.party.remove(player.getUuid());
            Belly belly = run.bellies.remove(player.getUuid());
            if (belly != null) {
                run.clear(belly);
            }
            if (run.eater != null) {
                run.eater.unsee(player);
            }
        }
    }

    private List<ServerPlayerEntity> here() {
        List<ServerPlayerEntity> out = new ArrayList<>();
        for (UUID id : this.party) {
            ServerPlayerEntity p = this.world.getServer().getPlayerManager().getPlayer(id);
            if (p != null && p.getWorld() == this.world && SleepManager.isAsleep(p)) {
                out.add(p);
            }
        }
        return out;
    }

    /** Those on the round floor whom the Eater can get at: of the party, awake to it, not inside it. */
    public List<ServerPlayerEntity> prey() {
        List<ServerPlayerEntity> out = new ArrayList<>();
        for (ServerPlayerEntity p : this.here()) {
            if (!this.bellies.containsKey(p.getUuid()) && this.along(p.getX(), p.getZ()) >= FLOOR - FLOOR_R - 2 && !p.isCreative() && !p.isSpectator()) {
                out.add(p);
            }
        }
        return out;
    }

    // ------------------------------------------------------------------------------------------------ every tick

    /** A column of the nest, floor or brim, goes with everything on it and under it, but not the long teeth. */
    private void gnaw(BlockPos top) {
        this.crumbs(top, this.world.getBlockState(top));
        for (int y = 13; y > -BELOW; y--) {
            BlockPos p = top.up(y);
            if (!this.world.getBlockState(p).isAir() && !this.kept.contains(p)) {
                this.world.setBlockState(p, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            }
        }
    }

    private void crumble(BlockPos top, int deep) {
        this.crumbs(top, this.world.getBlockState(top));
        for (int y = 6; y > -deep; y--) {
            BlockPos p = top.up(y);
            if (!this.world.getBlockState(p).isAir()) {
                this.world.setBlockState(p, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            }
        }
    }

    private void crumbs(BlockPos top, BlockState was) {
        if (!was.isAir()) {
            // (of many blocks that go at once every second is seen to go, and one in eight is heard)
            int k = Math.floorMod(top.getX() * 3 + top.getZ() * 5, 8);
            if (k == 0) {
                this.world.syncWorldEvent(2001, top, Block.getRawIdFromState(was));
            } else if ((k & 1) == 0) {
                this.world.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, was), top.getX() + 0.5, top.getY() + 0.5, top.getZ() + 0.5, 24, 0.28, 0.28, 0.28, 0.05);
            }
            this.world.spawnParticles(ModParticles.NIGHT_DUST, top.getX() + 0.5, top.getY() + 0.2, top.getZ() + 0.5, 2, 0.3, 0.1, 0.3, 0.01);
        }
    }

    /** Whoever has come down inside the basket does not stay there: it gives way under them. */
    private void givesWay(ServerPlayerEntity p) {
        int under = MathHelper.floor(p.getY() - 0.2) - this.origin.getY();
        if (under > -2 || under <= -BELOW || !p.isOnGround() || this.along(p.getX(), p.getZ()) < HALL + HALL_R) {
            return;
        }
        for (BlockPos b : BlockPos.iterate(p.getBlockPos().add(-1, 0, -1), p.getBlockPos().add(1, 0, 1))) {
            this.gnaw(new BlockPos(b.getX(), this.origin.getY(), b.getZ()));
            this.floor.remove(new BlockPos(b.getX(), this.origin.getY(), b.getZ()));
        }
        this.world.playSound(null, p.getBlockPos(), ModSounds.NEST_CRUMBLES, SoundCategory.BLOCKS, 1.0F, 1.0F);
    }

    private void tick(MinecraftServer server) {
        this.weave(WEAVES);
        if (server.getTicks() % 20 == 0) {
            this.hold();
        }
        List<ServerPlayerEntity> here = this.here();
        // one who has dropped out of the nest is out of sleep, as off any edge; the mantle brings its wearer back to the threshold instead
        for (ServerPlayerEntity p : here) {
            if (this.phase != WAY) {
                this.givesWay(p);
            }
            if (p.getY() < this.origin.getY() - 14 && !this.bellies.containsKey(p.getUuid())) {
                if (EaterItems.caught(p, this.spot.back())) {
                    this.party.remove(p.getUuid());
                    if (this.eater != null) {
                        this.eater.unsee(p);
                    }
                } else {
                    SleepManager.wake(p, SleepManager.Wake.FALL, 0.0F, null);
                }
            }
        }
        here = this.here();
        if (here.isEmpty()) {
            // no one is left in it: a little later it is as if no one had come
            if (++this.empty > (this.phase == OVER ? 100 : 200)) {
                this.close();
            }
            return;
        }
        this.empty = 0;
        if (this.phase == WAY) {
            for (ServerPlayerEntity p : here) {
                if (p.isOnGround()) {
                    this.front = Math.max(this.front, Math.min(this.along(p.getX(), p.getZ()), HALL - HALL_R));
                }
                if (this.along(p.getX(), p.getZ()) >= WAKES_AT) {
                    this.wake(server);
                    break;
                }
            }
            // behind the foremost of them the way falls into the void
            int edge = this.front - BEHIND;
            for (int n = 0; n < FALLS_A_TICK && this.fallen < this.columns.size() && this.columns.get(this.fallen)[0] < edge; n++) {
                int[] c = this.columns.get(this.fallen++);
                this.crumble(this.at(c[0], c[1], 0), c[2]);
                if (this.fallen % 12 == 0) {
                    this.world.playSound(null, this.at(c[0], c[1], 0), ModSounds.NEST_CRUMBLES, SoundCategory.BLOCKS, 0.8F, 0.8F + this.world.random.nextFloat() * 0.4F);
                }
            }
            return;
        }
        if (this.phase != FIGHT || this.eater == null || !this.eater.isAlive()) {
            return;
        }
        int now = server.getTicks() - this.began;
        if (now == SHUTS_AFTER) {
            // the way back is gone, and with it the pale rift in the hall
            for (int a = HALL + HALL_R + 1; a < FLOOR - FLOOR_R; a++) {
                for (int c = -2; c <= 2; c++) {
                    this.crumble(this.at(a, c, 0), 2);
                }
            }
            this.world.playSound(null, this.at(FLOOR - FLOOR_R, 0, 0), ModSounds.NEST_CRUMBLES, SoundCategory.BLOCKS, 1.2F, 0.7F);
        }
        List<ServerPlayerEntity> prey = this.prey();
        com.windykindy49.dreamrift.waking.Hindrance.fight(this, prey);
        this.lamps(server);
        // those inside it
        for (Iterator<Map.Entry<UUID, Belly>> it = this.bellies.entrySet().iterator(); it.hasNext();) {
            Map.Entry<UUID, Belly> e = it.next();
            ServerPlayerEntity in = server.getPlayerManager().getPlayer(e.getKey());
            // (there are ways out that are not through its seams: the watch of the manager puts one back to where one stood before, and the staff of the hotel have a door everywhere)
            if (in == null || !SleepManager.isAsleep(in) || in.getWorld() != this.world || !e.getValue().holds(in)) {
                this.clear(e.getValue());
                it.remove();
            } else if (server.getTicks() - e.getValue().since > DIGESTS_AFTER && server.getTicks() % 20 == 0) {
                in.damage(this.world.getDamageSources().magic(), 2.0F);
            }
        }
        // what it has begun it finishes; but stunned, or told to keep still, it begins nothing
        boolean idle = still || this.eater.stunned();
        // it bites the floor out from under them
        if (this.biteAt >= 0 && now >= this.biteAt) {
            this.biteAt = -1;
            for (BlockPos top : this.bitten) {
                this.gnaw(top);
                this.floor.remove(top);
                this.brim.remove(top);
            }
            if (!this.bitten.isEmpty()) {
                this.world.playSound(null, this.bitten.get(0), ModSounds.EATER_BITES, SoundCategory.HOSTILE, 1.6F, 1.0F);
            }
            this.bitten.clear();
            this.eater.jaw(0.0F);
        } else if (this.biteAt >= 0 && server.getTicks() % 4 == 0) {
            for (BlockPos top : this.bitten) {
                BlockPos.Mutable up = top.mutableCopy();
                while (!this.world.getBlockState(up.setY(up.getY() + 1)).isAir() && up.getY() < top.getY() + 12) {
                }
                this.world.spawnParticles(ModParticles.NIGHT_DUST, up.getX() + 0.5, up.getY() + 0.05, up.getZ() + 0.5, 1, 0.3, 0.02, 0.3, 0.0);
            }
        } else if (!idle && this.biteAt < 0 && now >= this.nextBite && !prey.isEmpty() && this.swallowAt < 0) {
            ServerPlayerEntity at = prey.get(this.world.random.nextInt(prey.size()));
            this.bite(at.getX(), at.getZ());
        }
        // it feeds on the dreams they carry
        if (!idle && now >= this.nextSip) {
            this.nextSip = now + SIPS_EVERY;
            for (ServerPlayerEntity p : prey) {
                if (this.feed(p) > 0) {
                    break;
                }
            }
        }
        // it swallows one of them
        if (this.swallowAt >= 0 && now >= this.swallowAt) {
            ServerPlayerEntity who = this.swallowing == null ? null : server.getPlayerManager().getPlayer(this.swallowing);
            this.swallowAt = -1;
            this.swallowing = null;
            this.eater.jaw(0.0F);
            if (who != null && prey.contains(who) && who.squaredDistanceTo(this.eater) < 9.0 * 9.0) {
                this.swallow(who, server.getTicks());
            }
        } else if (this.swallowAt >= 0) {
            ServerPlayerEntity who = this.swallowing == null ? null : server.getPlayerManager().getPlayer(this.swallowing);
            if (who != null && server.getTicks() % 2 == 0) {
                // it draws its breath, and them with it
                Vec3d pull = this.eater.getPos().subtract(who.getPos()).multiply(1.0, 0.0, 1.0);
                if (pull.lengthSquared() > 4.0) {
                    pull = pull.normalize().multiply(0.16);
                    who.addVelocity(pull.x, 0.0, pull.z);
                    who.velocityModified = true;
                }
            }
        } else if (!idle && now >= this.nextSwallow && this.biteAt < 0 && !prey.isEmpty()) {
            this.nextSwallow = now + SWALLOWS_EVERY[this.level - 1];
            ServerPlayerEntity nearest = null;
            for (ServerPlayerEntity p : prey) {
                if (p.squaredDistanceTo(this.eater) < 12.0 * 12.0 && (nearest == null || p.squaredDistanceTo(this.eater) < nearest.squaredDistanceTo(this.eater))) {
                    nearest = p;
                }
            }
            if (nearest != null) {
                this.swallowing = nearest.getUuid();
                this.swallowAt = now + 30;
                this.eater.jaw(1.0F);
                this.world.playSound(null, this.eater.getBlockPos(), ModSounds.EATER_INHALES, SoundCategory.HOSTILE, 1.6F, 1.0F);
            }
        }
    }

    /** For checks: what hangs from the teeth still. */
    public Set<BlockPos> hung() {
        return this.hung.keySet();
    }

    /** Whether something shot goes through what hangs on a chain; and what comes of it. */
    private void lamps(MinecraftServer server) {
        for (Iterator<Map.Entry<net.minecraft.entity.FallingBlockEntity, UUID>> it = this.falling.entrySet().iterator(); it.hasNext();) {
            Map.Entry<net.minecraft.entity.FallingBlockEntity, UUID> e = it.next();
            net.minecraft.entity.FallingBlockEntity lamp = e.getKey();
            boolean on = this.eater.isAlive() && lamp.getBoundingBox().expand(0.6, 0.3, 0.6).intersects(this.eater.getBoundingBox());
            if (on || lamp.isRemoved() || lamp.getY() < this.origin.getY() - 20) {
                Vec3d at = lamp.getPos();
                this.world.playSound(null, at.x, at.y, at.z, net.minecraft.sound.SoundEvents.BLOCK_GLASS_BREAK, SoundCategory.BLOCKS, 1.6F, 0.7F);
                this.world.spawnParticles(ParticleTypes.FLAME, at.x, at.y + 0.3, at.z, 24, 0.5, 0.3, 0.5, 0.05);
                this.world.spawnParticles(ModParticles.DREAM_DUST, at.x, at.y + 0.4, at.z, 40, 0.7, 0.4, 0.7, 0.05);
                lamp.discard();
                it.remove();
                ServerPlayerEntity by = server.getPlayerManager().getPlayer(e.getValue());
                if (on && by != null) {
                    this.eater.torn(LAMP_HURTS, by);
                    this.eater.stun(LAMP_STUNS);
                }
            }
        }
        if (this.hung.isEmpty()) {
            return;
        }
        for (net.minecraft.entity.projectile.ProjectileEntity shot : this.world.getEntitiesByClass(net.minecraft.entity.projectile.ProjectileEntity.class,
            new Box(this.at(FLOOR, 0, 0)).expand(FLOOR_R, 0.0, FLOOR_R).stretch(0.0, 24.0, 0.0), s -> s.getOwner() instanceof ServerPlayerEntity by && this.party.contains(by.getUuid()))) {
            Vec3d from = new Vec3d(shot.prevX, shot.prevY, shot.prevZ), to = shot.getPos().add(shot.getVelocity().multiply(0.25));
            for (Map.Entry<BlockPos, Integer> e : this.hung.entrySet()) {
                BlockPos p = e.getKey();
                // how near its way in this tick comes to the chain, as one sees both from above
                double x = p.getX() + 0.5, z = p.getZ() + 0.5, dx = to.x - from.x, dz = to.z - from.z, d = dx * dx + dz * dz;
                double k = d < 1.0E-6 ? 0.0 : MathHelper.clamp(((x - from.x) * dx + (z - from.z) * dz) / d, 0.0, 1.0), y = MathHelper.lerp(k, from.y, to.y);
                if (Math.hypot(from.x + dx * k - x, from.z + dz * k - z) < 0.5 && y > p.getY() - 0.3 && y < p.getY() + e.getValue() + 1.0) {
                    this.cut(p, e.getValue(), (ServerPlayerEntity)shot.getOwner());
                    this.hung.remove(p);
                    return;
                }
            }
        }
    }

    /** The chain is cut: a lamp falls, a mobile rings once more and breaks. */
    private void cut(BlockPos at, int links, ServerPlayerEntity by) {
        BlockState lamp = this.world.getBlockState(at);
        for (int n = 1; n <= links; n++) {
            this.world.setBlockState(at.up(n), Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
        }
        this.world.playSound(null, at, net.minecraft.sound.SoundEvents.BLOCK_CHAIN_BREAK, SoundCategory.BLOCKS, 1.4F, 0.8F);
        if (lamp.isOf(ModBlocks.DREAM_MOBILE)) {
            this.world.setBlockState(at, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            this.world.playSound(null, at, ModSounds.MOBILE_RING, SoundCategory.BLOCKS, 3.0F, 0.9F);
            this.world.syncWorldEvent(2001, at, Block.getRawIdFromState(lamp));
            this.eater.stun(MOBILE_STUNS);
            this.fighters.add(by.getUuid());
        } else if (!lamp.isAir()) {
            net.minecraft.entity.FallingBlockEntity fall = net.minecraft.entity.FallingBlockEntity.spawnFromBlock(this.world, at, lamp);
            fall.dropItem = false;
            fall.setDestroyedOnLanding();
            this.falling.put(fall, by.getUuid());
        }
    }

    /** The Eater marks a piece of the floor about a spot; in a moment it is gone. */
    public void bite(double x, double z) {
        int now = this.world.getServer().getTicks() - this.began;
        this.nextBite = now + BITES_EVERY[this.level - 1];
        this.bitten.clear();
        BlockPos mid = this.at(FLOOR, 0, 0);
        for (Set<BlockPos> of : List.of(this.floor, this.brim)) {
            for (BlockPos top : of) {
                double dx = top.getX() + 0.5 - x, dz = top.getZ() + 0.5 - z;
                if (dx * dx + dz * dz <= BITE_R * BITE_R && top.getSquaredDistance(mid) > CORE * CORE) {
                    this.bitten.add(top);
                }
            }
        }
        if (this.bitten.isEmpty()) {
            return;
        }
        this.biteAt = now + BITE_WARNS;
        this.eater.jaw(0.7F);
        this.world.playSound(null, this.eater.getBlockPos(), ModSounds.EATER_ROARS, SoundCategory.HOSTILE, 1.4F, 1.1F);
    }

    /** It feeds on what one fighter carries, and is the better for it. Returns how many dreams it had. */
    public int feed(ServerPlayerEntity p) {
        int had = this.sip(p);
        if (had > 0) {
            this.eater.heal(had * SIP_HEALS);
            this.world.playSound(null, this.eater.getBlockPos(), ModSounds.EATER_SIPS, SoundCategory.HOSTILE, 1.2F, 1.0F);
            Vec3d from = p.getPos().add(0.0, 1.0, 0.0), to = this.eater.getPos().add(0.0, 1.6, 0.0);
            for (int n = 0; n <= 10; n++) {
                Vec3d at = from.lerp(to, n / 10.0);
                this.world.spawnParticles(ModParticles.DREAM_DUST, at.x, at.y, at.z, 2, 0.1, 0.1, 0.1, 0.0);
            }
        }
        return had;
    }

    /** Takes up to a mouthful of the dreams a fighter carries, loose ones first and then out of a vial. Returns how many. */
    public int sip(ServerPlayerEntity p) {
        return drain(p, SIP);
    }

    /** Takes up to so many of the dreams someone carries, loose ones first and then out of a vial. Returns how many. */
    public static int drain(ServerPlayerEntity p, int most) {
        int want = most;
        for (int i = 0; i < p.getInventory().size() && want > 0; i++) {
            ItemStack s = p.getInventory().getStack(i);
            if (s.isOf(ModItems.DREAM)) {
                int take = Math.min(want, s.getCount());
                s.decrement(take);
                want -= take;
            }
        }
        for (int i = 0; i < p.getInventory().size() && want > 0; i++) {
            ItemStack s = p.getInventory().getStack(i);
            if (s.isOf(ModItems.DREAM_VIAL) && DreamVialItem.dreams(s) > 0) {
                int take = Math.min(want, DreamVialItem.dreams(s));
                DreamVialItem.setDreams(s, DreamVialItem.dreams(s) - take);
                want -= take;
            }
        }
        return most - want;
    }

    /** Someone has stepped onto the round floor: the Eater wakes. */
    public void wake(MinecraftServer server) {
        if (this.phase != WAY) {
            return;
        }
        this.phase = FIGHT;
        this.began = server.getTicks();
        List<ServerPlayerEntity> here = this.here();
        int wins = 0;
        for (ServerPlayerEntity p : here) {
            wins = Math.max(wins, DreamerState.of(p).count(Nest.WINS));
            Sonnik.learn(p, "eater");
        }
        this.level = MathHelper.clamp(wins + 1, 1, 3);
        float life = (LIFE + LIFE_MORE * Math.max(0, here.size() - 1)) * (1.0F + 0.35F * (this.level - 1));
        this.eater.rouse(life, this.level);
        this.nextBite = 80;
        this.nextSip = 60;
        this.nextSwallow = SWALLOWS_EVERY[this.level - 1] / 2;
        // whatever still stands of the way is let go
        while (this.fallen < this.columns.size()) {
            int[] c = this.columns.get(this.fallen++);
            this.crumble(this.at(c[0], c[1], 0), c[2]);
        }
        this.world.playSound(null, this.eater.getBlockPos(), ModSounds.EATER_ROARS, SoundCategory.HOSTILE, 3.0F, 0.8F);
    }

    /** A blow has landed on the Eater. */
    public void fought(ServerPlayerEntity by) {
        if (this.party.contains(by.getUuid())) {
            this.fighters.add(by.getUuid());
        }
    }

    // ------------------------------------------------------------------------------------------------ inside it

    /** It swallows this one, now. */
    public void swallow(ServerPlayerEntity who) {
        this.swallow(who, this.world.getServer().getTicks());
    }

    private void swallow(ServerPlayerEntity who, int ticks) {
        // (the first place that is free: whoever was swallowed before somebody else may have got out before them, and a small dream laid over theirs would go out from under their feet)
        int n = 0;
        while (this.taken(this.at(FLOOR - 3 + n * 10, -3, 34))) {
            n++;
        }
        BlockPos corner = this.at(FLOOR - 3 + n * 10, -3, 34);
        List<BlockPos> blocks = new ArrayList<>();
        List<BlockPos> walls = new ArrayList<>();
        for (int x = 0; x < 7; x++) {
            for (int y = 0; y < 6; y++) {
                for (int z = 0; z < 7; z++) {
                    boolean shell = x == 0 || x == 6 || y == 0 || y == 5 || z == 0 || z == 6;
                    if (!shell) {
                        continue;
                    }
                    BlockPos p = corner.add(x, y, z);
                    this.world.setBlockState(p, ModBlocks.BELLY_WALL.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                    blocks.add(p);
                    boolean edge = (x == 0 || x == 6 ? 1 : 0) + (y == 0 || y == 5 ? 1 : 0) + (z == 0 || z == 6 ? 1 : 0) > 1;
                    if (!edge && y >= 1 && y <= 2) {
                        walls.add(p);
                    }
                }
            }
        }
        // some of a dream it has swallowed before; no seam is behind any of it
        NestWay.inside(this.world.random.nextInt(NestWay.INSIDES), new NestWay.Put() {
            @Override
            public void put(int x, int z, int y, String state) {
                BlockPos p = corner.add(x, y, z);
                NestRun.this.world.setBlockState(p, word(state), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                blocks.add(p);
                walls.removeIf(w -> w.getManhattanDistance(p) <= 1);
            }

            @Override
            public void column(int x, int z, String ground, String under, int deep) {
            }
        });
        int[] seams = {SEAMS};
        for (int k = 0; k < SEAMS && !walls.isEmpty(); k++) {
            BlockPos seam = walls.remove(this.world.random.nextInt(walls.size()));
            this.world.setBlockState(seam, ModBlocks.BELLY_SEAM.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
        }
        this.bellies.put(who.getUuid(), new Belly(corner, blocks, seams, ticks));
        this.fighters.add(who.getUuid());
        this.world.playSound(null, this.eater.getBlockPos(), ModSounds.EATER_SWALLOWS, SoundCategory.HOSTILE, 1.6F, 1.0F);
        who.teleport(this.world, corner.getX() + 3.5, corner.getY() + 1.0, corner.getZ() + 3.5, who.getYaw(), 0.0F);
        who.fallDistance = 0.0F;
        who.setVelocity(Vec3d.ZERO);
        who.velocityModified = true;
        Sonnik.learn(who, "eater");
    }

    private boolean taken(BlockPos corner) {
        return this.bellies.values().stream().anyMatch(b -> b.corner.equals(corner));
    }

    private void clear(Belly belly) {
        for (BlockPos p : belly.blocks) {
            this.world.setBlockState(p, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
        }
    }

    /** A seam of the small dream inside the Eater has been broken. */
    private void seam(ServerPlayerEntity by, BlockPos pos) {
        Belly belly = this.bellies.get(by.getUuid());
        if (belly == null || !belly.blocks.contains(pos)) {
            return;
        }
        this.world.playSound(null, pos, ModSounds.SEAM_TEARS, SoundCategory.BLOCKS, 1.0F, 0.9F + 0.15F * (SEAMS - belly.seams[0]));
        if (--belly.seams[0] > 0) {
            return;
        }
        this.burst(by);
    }

    /** The small dream is broken from inside: its prisoner is out on the floor again, and the Eater is hurt and stunned. */
    public void burst(ServerPlayerEntity who) {
        Belly belly = this.bellies.remove(who.getUuid());
        if (belly == null) {
            return;
        }
        this.clear(belly);
        Vec3d to = this.middle();
        // out beside it, on floor that is still there
        BlockPos best = null;
        for (BlockPos top : this.floor) {
            if (best == null || top.getSquaredDistance(this.eater.getBlockPos().down()) < best.getSquaredDistance(this.eater.getBlockPos().down())) {
                if (top.getSquaredDistance(this.eater.getBlockPos().down()) >= 9.0) {
                    best = top;
                }
            }
        }
        if (best != null) {
            to = Vec3d.ofBottomCenter(best.up());
        }
        who.teleport(this.world, to.x, to.y, to.z, who.getYaw(), 0.0F);
        who.fallDistance = 0.0F;
        if (this.eater != null && this.eater.isAlive()) {
            this.eater.torn(BURST_HURTS, who);
            this.eater.stun(STUN_BURST);
        }
        this.world.playSound(null, this.eater == null ? who.getBlockPos() : this.eater.getBlockPos(), ModSounds.EATER_BURSTS, SoundCategory.HOSTILE, 1.8F, 1.0F);
        this.world.spawnParticles(ModParticles.DREAM_DUST, to.x, to.y + 1.0, to.z, 60, 0.8, 0.8, 0.8, 0.06);
    }

    // ------------------------------------------------------------------------------------------------ how it ends

    private static boolean owns(ServerPlayerEntity player, Dreamer d, net.minecraft.item.Item item) {
        if (player.getEnderChestInventory().containsAny(Set.of(item)) || player.getInventory().containsAny(Set.of(item))) {
            return true;
        }
        String id = Registries.ITEM.getId(item).toString();
        for (NbtElement e : d.pending) {
            if (e instanceof NbtCompound c && id.equals(c.getString("id"))) {
                return true;
            }
        }
        if (d.asleep && d.realInventory != null) {
            for (NbtElement e : d.realInventory) {
                if (e instanceof NbtCompound c && id.equals(c.getString("id"))) {
                    return true;
                }
            }
        }
        return false;
    }

    /** What one who fought takes from it. A thing of the Eater the player has already comes as a trophy of nightmare instead. */
    public static List<ItemStack> loot(ServerPlayerEntity player, ServerWorld world, Vec3d at) {
        Dreamer d = DreamerState.of(player);
        List<ItemStack> out = new ArrayList<>();
        if (d.count(Nest.WINS) == 0) {
            out.add(new ItemStack(ModItems.EATER_HEART));
            ItemStack page = StoryPageItem.next(d);
            if (page != null && !page.isEmpty()) {
                out.add(page);
            }
        } else {
            out.add(new ItemStack(ModItems.NIGHTMARE_TROPHY, 3));
        }
        LootTable table = world.getServer().getLootManager().getLootTable(LOOT);
        LootContextParameterSet params = new LootContextParameterSet.Builder(world).add(LootContextParameters.ORIGIN, at).add(LootContextParameters.THIS_ENTITY, player).build(LootContextTypes.GIFT);
        if (d.count(Nest.WINS) == 0) {
            // its head for certain the first time, and by chance after that
            out.add(new ItemStack(ModItems.EATER_TROPHY));
        }
        for (ItemStack stack : table.generateLoot(params)) {
            if (d.count(Nest.WINS) == 0 && stack.isOf(ModItems.EATER_TROPHY)) {
                continue;
            }
            boolean thing = stack.isOf(ModItems.SLEEPWALKER_MASK) || stack.isOf(ModItems.WEAVER_MANTLE) || stack.isOf(ModItems.EATER_FANG);
            out.add(thing && owns(player, d, stack.getItem()) ? new ItemStack(ModItems.NIGHTMARE_TROPHY) : stack);
        }
        if (player.getRandom().nextInt(10) < 3) {
            List<EntityType<?>> rare = new ArrayList<>();
            Registries.ENTITY_TYPE.getEntryList(TagKey.of(RegistryKeys.ENTITY_TYPE, Dreamrift.id("rare_dreams"))).ifPresent(list -> list.forEach(entry -> rare.add(entry.value())));
            out.add(DreamEssenceItem.of(rare.isEmpty() ? EntityType.ENDERMAN : rare.get(player.getRandom().nextInt(rare.size()))));
        }
        return out;
    }

    /** The Eater is beaten. Everyone who struck it, or was inside it, takes their own spoils when they wake. */
    public void won() {
        if (this.phase != FIGHT) {
            return;
        }
        this.phase = OVER;
        MinecraftServer server = this.world.getServer();
        for (UUID id : new ArrayList<>(this.bellies.keySet())) {
            ServerPlayerEntity in = server.getPlayerManager().getPlayer(id);
            Belly belly = this.bellies.remove(id);
            this.clear(belly);
            if (in != null) {
                Vec3d to = this.middle();
                in.teleport(this.world, to.x, to.y, to.z, in.getYaw(), 0.0F);
            }
        }
        // the floor is whole again under those who are left standing on what is left of it
        BlockPos mid = this.at(FLOOR, 0, 0);
        for (int a = -CORE - 2; a <= CORE + 2; a++) {
            for (int c = -CORE - 2; c <= CORE + 2; c++) {
                if (a * a + c * c <= (CORE + 2) * (CORE + 2)) {
                    this.mend(a, c);
                }
            }
        }
        // and the way back to the hall, where what was left in the barrel is waiting
        for (int a = HALL + HALL_R + 1; a < FLOOR - FLOOR_R; a++) {
            NestWay.tongue(this.seed, a, this.about(0, 0, 0));
        }
        for (int a = -FLOOR_R; a <= 0; a++) {
            for (int c = -1; c <= 1; c++) {
                this.mend(a, c);
            }
        }
        for (UUID id : this.fighters) {
            ServerPlayerEntity p = server.getPlayerManager().getPlayer(id);
            if (p == null) {
                continue;
            }
            Dreamer d = DreamerState.of(p);
            List<ItemStack> loot = loot(p, this.world, this.middle());
            d.bump(Nest.WINS, 1);
            com.windykindy49.dreamrift.forge.ForgeEffects.bossBeaten(p);
            com.windykindy49.dreamrift.core.Weaver.become(p);
            for (ItemStack stack : loot) {
                // things of the waking world wait for the waking; what is of dreams is in the hand at once
                if (d.asleep && !stack.isIn(TagKey.of(RegistryKeys.ITEM, Dreamrift.id("crosses_layers"))) && !stack.isOf(ModItems.NIGHTMARE_TROPHY)) {
                    d.pending.add(stack.writeNbt(new NbtCompound()));
                } else if (!p.getInventory().insertStack(stack)) {
                    p.dropItem(stack, false);
                }
            }
            com.windykindy49.dreamrift.core.DayDiary.note(p, com.windykindy49.dreamrift.core.DayDiary.VICTORY, "dreamrift:dream_eater", 95);
            Sonnik.learn(p, "eater");
            Sonnik.learn(p, "eater_things");
            if (d.known.add("starred.boss.eater")) {
                Stars.earn(p, "eater");
            }
        }
        this.wayOut = this.rift(mid.up());
        this.world.playSound(null, mid, ModSounds.EATER_DIES, SoundCategory.HOSTILE, 3.0F, 1.0F);
    }

    /** A spot of the round floor is there again. */
    private void mend(int a, int c) {
        this.put(this.at(FLOOR + a, c, 0), this.turned(NestBowl.floor(this.seed, a, c)));
        this.put(this.at(FLOOR + a, c, -1), ModBlocks.NEST_WATTLE.getDefaultState());
        this.floor.add(this.at(FLOOR + a, c, 0).toImmutable());
    }

    /** The nest is as it was before anyone came: what was built for this run is gone. */
    public void close() {
        RUNS.remove(this.spot.index());
        if (this.eater != null && !this.eater.isRemoved()) {
            this.eater.discard();
        }
        if (this.wayOut != null) {
            this.wayOut.discard();
        }
        for (Belly belly : this.bellies.values()) {
            this.clear(belly);
        }
        this.bellies.clear();
        this.unwoven.clear();
        this.hung.clear();
        this.falling.keySet().forEach(net.minecraft.entity.Entity::discard);
        this.falling.clear();
        for (BlockPos p : this.placed) {
            if (!this.world.getBlockState(p).isAir()) {
                this.world.setBlockState(p, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            }
        }
        BlockPos a = this.low(), b = this.high();
        for (net.minecraft.entity.Entity e : this.world.getOtherEntities(null, new Box(a, b), e -> !(e instanceof net.minecraft.entity.player.PlayerEntity))) {
            e.discard();
        }
        this.placed.clear();
        for (Woven w : this.before) {
            this.world.setBlockState(w.at, w.state, Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
        }
        this.before.clear();
        com.windykindy49.dreamrift.core.DreamerState all = com.windykindy49.dreamrift.core.DreamerState.of(this.world.getServer());
        all.nests &= ~(1 << this.spot.index());
        all.markDirty();
        this.party.clear();
    }

    public static void reset() {
        for (NestRun run : new ArrayList<>(RUNS.values())) {
            run.close();
        }
    }
}
