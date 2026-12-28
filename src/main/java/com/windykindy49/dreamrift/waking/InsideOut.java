package com.windykindy49.dreamrift.waking;

import com.windykindy49.dreamrift.core.Ground;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import net.minecraft.block.BarrelBlock;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.LanternBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.LightBlock;
import net.minecraft.block.PaneBlock;
import net.minecraft.block.PillarBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.AbstractGlassBlock;
import net.minecraft.block.enums.BedPart;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.entity.decoration.painting.PaintingVariant;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.packet.s2c.play.GameStateChangeS2CPacket;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeKeys;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.PalettedContainer;

/**
 * The fourth of them: inside out. Over the bed there is sky, and rain falls on the chests, and grass grows between the floorboards; and out of doors,
 * as far as one can see, it is indoors: one hall after another of one's own walls and shelves, one's own beds by the dozen, one's own paintings. On one
 * painting in each hall one's house is seen, standing in a hall: in some it is a speck, in others one can make out the door. Where it is nearer on the
 * painting it is nearer. At last it stands there, whole, with its roof on, in the largest of the halls. One goes into it, from outside; and that is out.
 */
final class InsideOut extends Scene implements HomeShot.Ground {
    /** One hall is so wide, wall to wall; and so high, unless it holds the house. */
    static final int WIDE = 16, HIGH = 7;
    /** And so high close about the rooms. */
    private static final int LOW = 5;
    /** The gap between two halls: from here to here along the wall, and so high. */
    private static final int GAP = 5, GAP_TO = 10, GAP_HIGH = 5;
    static final int SHELVES = 0, GALLERY = 1, BEDS = 2, TABLES = 3, STORES = 4, RAIN = 5, DOORS = 6;
    private static final int KINDS = 7;
    /** So many steps of nearness can be told apart on the paintings. */
    static final int STEPS = 8;

    private HomeShot shot;
    private long seed;
    /** The height of the floor, the corner of the middle hall, how many halls there are to each side. */
    private int floorY, ox, oz, reach;
    private BlockState floor, upper, lower, beam, ceiling, door, bed, foot, stairs, fence, shelf, carpet;
    /** The columns that are laid by hand: the rooms under the sky, and the house in the hall. */
    private final Set<Long> byHand = new HashSet<>();
    /** The columns close about the rooms, where no wall of the halls stands in the way of their door. */
    private final Set<Long> clear = new HashSet<>();
    /** Where the house stands: how far from where it stood; the halls it takes up; how high they are; the free spots in it. */
    private BlockPos by = BlockPos.ORIGIN;
    private int[] taken = new int[4];
    private int tall = 14;
    private final Set<BlockPos> within = new HashSet<>();
    /** How many halls it is from each hall to the one with the house, and which way one goes. */
    private final Map<Long, Integer> steps = new HashMap<>();
    private final Map<Long, Direction> next = new HashMap<>();
    private RegistryEntry<Biome> air;
    private Registry<Biome> airs;

    /** Something that hangs on a wall: a painting of one's own, or the one the house is on. */
    private record Hang(BlockPos at, Direction out, Identifier what, int nearness) {
    }

    private final List<Hang> hangs = new ArrayList<>();
    private final Set<Hang> hung = new HashSet<>();
    private Passage out;
    private int[] front = new int[0];
    private int frontWide, inFor;
    private boolean closed;
    private int door0 = -1;

    // ------------------------------------------------------------------------------------------------ what it is made of

    private static BlockState common(Home h, List<BlockPos> of, BlockState otherwise) {
        Map<BlockState, Integer> n = new HashMap<>();
        for (BlockPos p : of) {
            BlockState st = h.at(p);
            if (st.isOpaqueFullCube(h.shot, p) && !st.hasBlockEntity() && !(st.getBlock() instanceof LeavesBlock) && !st.isIn(BlockTags.DIRT)) {
                n.merge(st, 1, Integer::sum);
            }
        }
        return n.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(otherwise);
    }

    private static Block named(String name, Block otherwise) {
        Identifier id = new Identifier("minecraft", name);
        return Registries.BLOCK.containsId(id) ? Registries.BLOCK.get(id) : otherwise;
    }

    private void stuff(Home h, Random r) {
        this.lower = common(h, h.walls.stream().map(Home.Wall::at).toList(), Blocks.OAK_PLANKS.getDefaultState());
        this.upper = common(h, h.walls.stream().map(w -> w.at().up()).toList(), this.lower);
        this.floor = h.floorState();
        if (this.floor.isIn(BlockTags.DIRT) || this.floor.isOf(Blocks.FARMLAND)) {
            this.floor = Blocks.OAK_PLANKS.getDefaultState();
        }
        List<BlockPos> over = new ArrayList<>();
        for (BlockPos p : h.rooms) {
            if (!h.room(p.up())) {
                over.add(p.up());
            }
        }
        this.ceiling = common(h, over, this.floor);
        // the wood of it: after the floor, or the door, or oak
        String wood = "oak";
        for (BlockState st : new BlockState[]{this.upper, this.floor}) {
            String n = Registries.BLOCK.getId(st.getBlock()).getPath();
            if (n.endsWith("_planks") || st.isIn(BlockTags.WOODEN_SLABS)) {
                wood = n.substring(0, n.lastIndexOf('_'));
            }
        }
        this.door = named(wood + "_door", Blocks.OAK_DOOR).getDefaultState();
        for (Home.Door d : h.doors) {
            BlockState st = h.at(d.at());
            if (st.isIn(BlockTags.WOODEN_DOORS)) {
                this.door = st.getBlock().getDefaultState();
            }
        }
        this.beam = named(wood + "_log", named(wood + "_stem", Blocks.OAK_LOG)).getDefaultState();
        for (BlockPos p : BlockPos.iterate(h.low.add(-1, 0, -1), h.high.add(1, 1, 1))) {
            if (h.at(p).isIn(BlockTags.LOGS) && h.at(p).contains(PillarBlock.AXIS)) {
                this.beam = h.at(p).getBlock().getDefaultState();
                break;
            }
        }
        this.stairs = named(wood + "_stairs", Blocks.OAK_STAIRS).getDefaultState();
        this.fence = named(wood + "_fence", Blocks.OAK_FENCE).getDefaultState();
        this.shelf = Blocks.BOOKSHELF.getDefaultState();
        BlockState lies = h.at(h.bed);
        this.bed = lies.getBlock() instanceof BedBlock && Registries.BLOCK.getId(lies.getBlock()).getNamespace().equals("minecraft") ? lies.getBlock().getDefaultState() : Blocks.RED_BED.getDefaultState();
        this.foot = this.bed.with(BedBlock.PART, BedPart.FOOT);
        DyeColor colour = this.bed.getBlock() instanceof BedBlock b ? b.getColor() : DyeColor.RED;
        this.carpet = named(colour.getName() + "_carpet", Blocks.RED_CARPET).getDefaultState();
    }

    // ------------------------------------------------------------------------------------------------ how it is laid out

    private static long key(int cx, int cz) {
        return ChunkPos.toLong(cx, cz);
    }

    private static int hash(long seed, int a, int b, int c) {
        long h = seed ^ a * 0x9E3779B97F4A7C15L ^ b * 0xC2B2AE3D27D4EB4FL ^ c * 0x165667B19E3779F9L;
        h = (h ^ h >>> 30) * 0xBF58476D1CE4E5B9L;
        h = (h ^ h >>> 27) * 0x94D049BB133111EBL;
        return (int)((h ^ h >>> 31) >>> 33);
    }

    private int cell(int v, int from) {
        return Math.floorDiv(v - from, WIDE);
    }

    private boolean big(int cx, int cz) {
        return cx >= this.taken[0] && cx <= this.taken[2] && cz >= this.taken[1] && cz <= this.taken[3];
    }

    int high(int cx, int cz) {
        return this.big(cx, cz) ? this.tall : HIGH + (hash(this.seed, cx, cz, 5) % 5 == 0 ? 3 : 0);
    }

    int kind(int cx, int cz) {
        return hash(this.seed, cx, cz, 1) % KINDS;
    }

    /** Whether one can go from this hall to the one before it along this axis: through the wall at its own beginning. */
    private boolean gap(int cx, int cz, boolean alongX) {
        int px = alongX ? cx - 1 : cx, pz = alongX ? cz : cz - 1;
        if (this.big(cx, cz) && this.big(px, pz)) {
            return true;
        }
        // what is on the way is open; of the rest most
        Direction way = alongX ? Direction.WEST : Direction.NORTH;
        if (this.next.get(key(cx, cz)) == way || this.next.get(key(px, pz)) == way.getOpposite()) {
            return true;
        }
        if (this.out != null && (this.out.out().getAxis() == Direction.Axis.X ? alongX && cz == 0 : !alongX && cx == 0)) {
            return true;
        }
        return hash(this.seed, cx, cz, alongX ? 2 : 3) % 4 != 0;
    }

    @Override
    void bake(Morning m) {
        Home h = m.home;
        Random r = m.random;
        this.shot = m.shot;
        this.seed = r.nextLong();
        this.stuff(h, r);
        BlockPos stand = Way.bedside(h, 3);
        this.out = h.housed() && stand != null ? Passage.find(h, stand, r, false) : null;
        this.floorY = this.out != null ? this.out.outer().getY() - 1 : h.bed.getY() - 1;
        boolean housed = h.housed() && this.out != null;
        BlockPos lo = housed ? h.low : h.bed.add(-3, 0, -3), hi = housed ? h.high : h.bed.add(3, 2, 3);
        this.ox = (lo.getX() + hi.getX()) / 2 - WIDE / 2;
        this.oz = (lo.getZ() + hi.getZ()) / 2 - WIDE / 2;
        if (this.out != null) {
            // whoever opens the door looks through one gap after another as far as there are any
            if (this.out.out().getAxis() == Direction.Axis.Z) {
                this.ox = this.out.at().getX() - 8;
            } else {
                this.oz = this.out.at().getZ() - 8;
            }
        }
        this.reach = Math.max(1, (this.shot.radius * 16 - 8) / WIDE);
        this.airs = m.into.getRegistryManager().get(RegistryKeys.BIOME);
        this.air = this.airs.entryOf(BiomeKeys.PLAINS);
        this.rooms(h, housed, lo, hi, r);
        this.aboutTheRooms();
        this.house(h, housed, r);
        this.ways();
        this.paintings(h, r);
        this.shot.ground = this;
    }

    /** The rooms one wakes in: as they are, but the ceiling is gone, and the floor has grass on it. */
    private void rooms(Home h, boolean housed, BlockPos lo, BlockPos hi, Random r) {
        Map<Long, int[]> inside = new HashMap<>();
        if (housed) {
            for (BlockPos p : h.rooms) {
                int[] t = inside.computeIfAbsent(ChunkPos.toLong(p.getX(), p.getZ()), k -> new int[]{p.getY(), p.getY()});
                t[0] = Math.min(t[0], p.getY());
                t[1] = Math.max(t[1], p.getY());
            }
        } else {
            for (BlockPos p : BlockPos.iterate(lo, hi.withY(lo.getY()))) {
                inside.put(ChunkPos.toLong(p.getX(), p.getZ()), new int[]{h.bed.getY(), h.bed.getY() + 2});
            }
        }
        int top = 0;
        for (int[] t : inside.values()) {
            top = Math.max(top, t[1]);
        }
        int sky = this.floorY + 1 + LOW + 1;
        top = Math.max(top + 1, this.floorY + 4);
        Block[] flowers = {Blocks.POPPY, Blocks.DANDELION, Blocks.OXEYE_DAISY, Blocks.CORNFLOWER, Blocks.AZURE_BLUET};
        for (Map.Entry<Long, int[]> e : inside.entrySet()) {
            int x = ChunkPos.getPackedX(e.getKey()), z = ChunkPos.getPackedZ(e.getKey());
            int[] t = e.getValue();
            this.byHand.add(e.getKey());
            for (int y = Math.min(t[0] - 2, this.floorY); y <= t[1] + 1; y++) {
                BlockPos p = new BlockPos(x, y, z);
                BlockState st = h.at(p);
                if (y < t[0]) {
                    // a floor one stands on is a meadow; what stands in the place of a floor stays what it is
                    boolean ground = st.isOpaqueFullCube(h.shot, p) && !st.hasBlockEntity();
                    this.shot.put(p, ground || st.isAir() ? y == t[0] - 1 ? Blocks.GRASS_BLOCK.getDefaultState() : Blocks.DIRT.getDefaultState() : st, this.shot.thingAt(p));
                } else if (y > t[1]) {
                    this.shot.put(p, Blocks.AIR.getDefaultState());
                } else if (y == t[0] && st.isAir() && h.at(p.down()).isOpaqueFullCube(h.shot, p.down())) {
                    int k = r.nextInt(20);
                    this.shot.put(p, k < 7 ? Blocks.GRASS.getDefaultState() : k == 7 ? flowers[r.nextInt(flowers.length)].getDefaultState() : st);
                } else {
                    this.shot.put(p, housed || p.equals(h.bed) || h.at(p).getBlock() instanceof BedBlock ? st : Blocks.AIR.getDefaultState(), this.shot.thingAt(p));
                }
            }
        }
        // the walls about them, up to where the hall ends: from within one sees sky and nothing else
        for (long at : new ArrayList<>(inside.keySet())) {
            for (int dz = -1; dz <= 1; dz++) {
                for (int dx = -1; dx <= 1; dx++) {
                    int x = ChunkPos.getPackedX(at) + dx, z = ChunkPos.getPackedZ(at) + dz;
                    if (inside.containsKey(ChunkPos.toLong(x, z)) || !this.byHand.add(ChunkPos.toLong(x, z))) {
                        continue;
                    }
                    for (int y = Math.min(lo.getY(), this.floorY) - 1; y <= sky; y++) {
                        BlockPos p = new BlockPos(x, y, z);
                        BlockState st = h.at(p);
                        boolean wall = y >= top || !housed;
                        boolean opening = !wall && (st.getBlock() instanceof DoorBlock || st.getBlock() instanceof PaneBlock || st.getBlock() instanceof AbstractGlassBlock || this.out != null && !this.out.leaf() && x == this.out.at().getX() && z == this.out.at().getZ());
                        if (!housed && x == h.bed.getX() && z == lo.getZ() - 1 + (hi.getZ() - lo.getZ() + 2) && y > this.floorY && y <= this.floorY + 3) {
                            // one way out of a room that never was one
                            this.shot.put(p, Blocks.AIR.getDefaultState());
                        } else if (opening) {
                            this.shot.put(p, st, this.shot.thingAt(p));
                        } else if (wall || !st.isOpaqueFullCube(h.shot, p) || st.isIn(BlockTags.DIRT)) {
                            this.shot.put(p, y <= this.floorY + 1 ? this.lower : this.upper);
                        } else {
                            this.shot.put(p, st, this.shot.thingAt(p));
                        }
                    }
                }
            }
        }
    }

    private void aboutTheRooms() {
        for (long at : this.byHand) {
            for (int dz = -3; dz <= 3; dz++) {
                for (int dx = -3; dx <= 3; dx++) {
                    this.clear.add(ChunkPos.toLong(ChunkPos.getPackedX(at) + dx, ChunkPos.getPackedZ(at) + dz));
                }
            }
        }
    }

    /** The house as it is seen from the outside, standing in a hall; or, where there is no house, one such as there might have been. */
    private void house(Home h, boolean housed, Random r) {
        BlockPos lo, hi;
        Map<BlockPos, BlockState> built = new HashMap<>();
        Map<BlockPos, NbtCompound> things = new HashMap<>();
        Set<BlockPos> free = new HashSet<>();
        BlockPos before;
        Direction faces;
        int base;
        if (housed && h.high.getX() - h.low.getX() <= 34 && h.high.getZ() - h.low.getZ() <= 34) {
            lo = h.low.add(-2, 0, -2);
            hi = h.high.add(2, 0, 2);
            base = this.floorY;
            int roof = h.high.getY() + 1;
            Set<Long> columns = new HashSet<>();
            for (BlockPos p : h.rooms) {
                for (int dz = -2; dz <= 2; dz++) {
                    for (int dx = -2; dx <= 2; dx++) {
                        columns.add(ChunkPos.toLong(p.getX() + dx, p.getZ() + dz));
                    }
                }
            }
            for (long c : columns) {
                roof = Math.max(roof, Math.min(h.high.getY() + 14, h.top(ChunkPos.getPackedX(c), ChunkPos.getPackedZ(c))));
            }
            for (long c : columns) {
                int x = ChunkPos.getPackedX(c), z = ChunkPos.getPackedZ(c);
                for (int y = base; y <= roof; y++) {
                    BlockPos p = new BlockPos(x, y, z);
                    BlockState st = h.shot.was(p);
                    if (y == base) {
                        st = st.isOpaqueFullCube(h.shot, p) && !st.isIn(BlockTags.DIRT) ? st : this.floor;
                    } else if (st.getBlock() instanceof LeavesBlock || !st.getFluidState().isEmpty() || st.isIn(BlockTags.LOGS) && this.tree(h, p) || y > base && st.isIn(BlockTags.DIRT) && !h.room(p.up())) {
                        st = Blocks.AIR.getDefaultState();
                    } else if (st.isOf(Blocks.GRASS) || st.isOf(Blocks.TALL_GRASS) || st.isIn(BlockTags.FLOWERS) || st.isIn(BlockTags.CROPS) || st.isIn(BlockTags.FENCES) && !h.room(p) && !h.furniture.contains(p)) {
                        st = Blocks.AIR.getDefaultState();
                    }
                    built.put(p, st);
                    NbtCompound thing = this.pristine(p);
                    if (thing != null && !st.isAir()) {
                        things.put(p, thing);
                    }
                }
            }
            free.addAll(h.rooms);
            if (this.out.leaf()) {
                // (a door a dream has put there is there from the outside too)
                built.put(this.out.at(), h.at(this.out.at()));
                built.put(this.out.at().up(), h.at(this.out.at().up()));
            }
            hi = hi.withY(roof);
            before = this.out.outer();
            faces = this.out.out();
        } else {
            // seven by six, a door, four windows, a roof with a gable
            base = this.floorY;
            lo = new BlockPos(h.bed.getX() - 3, base, h.bed.getZ() - 3);
            hi = lo.add(6, 9, 6);
            for (int x = 0; x <= 6; x++) {
                for (int z = 0; z <= 6; z++) {
                    boolean wall = x == 0 || x == 6 || z == 0 || z == 6, corner = (x == 0 || x == 6) && (z == 0 || z == 6);
                    built.put(lo.add(x, 0, z), this.floor);
                    for (int y = 1; y <= 3; y++) {
                        built.put(lo.add(x, y, z), corner ? this.beam : !wall ? Blocks.AIR.getDefaultState() : y == 2 && (x == 3 && z == 0 || (x == 0 || x == 6) && z == 3) ? Blocks.GLASS.getDefaultState() : y == 1 ? this.lower : this.upper);
                        if (!wall) {
                            free.add(lo.add(x, y, z));
                        }
                    }
                }
            }
            for (int k = 0; k <= 4; k++) {
                for (int z = -1; z <= 7; z++) {
                    built.put(lo.add(-1 + k, 4 + k, z), this.stairs.with(StairsBlock.FACING, Direction.EAST));
                    built.put(lo.add(7 - k, 4 + k, z), this.stairs.with(StairsBlock.FACING, Direction.WEST));
                    if (z == 0 || z == 6) {
                        for (int x = k; x <= 6 - k; x++) {
                            built.put(lo.add(x, 4 + k, z), this.upper);
                        }
                    }
                }
            }
            for (int half = 0; half < 2; half++) {
                built.put(lo.add(3, 1 + half, 6), this.door.with(DoorBlock.FACING, Direction.NORTH).with(DoorBlock.HALF, half == 0 ? DoubleBlockHalf.LOWER : DoubleBlockHalf.UPPER).with(DoorBlock.HINGE, DoorHinge.LEFT));
            }
            before = lo.add(3, 1, 7);
            faces = Direction.SOUTH;
        }
        this.tall = Math.max(HIGH + 3, hi.getY() - base + 4);
        int wide = (hi.getX() - lo.getX()) / WIDE + 1, deep = (hi.getZ() - lo.getZ()) / WIDE + 1;
        // not where one looks first, and as far off as there is ground for it
        int far = MathHelper.clamp(this.reach - 1 - Math.max(wide, deep), 2, 5);
        Direction ahead = this.out != null ? this.out.out() : Direction.SOUTH, side = r.nextBoolean() ? ahead.rotateYClockwise() : ahead.rotateYCounterclockwise();
        int a = Math.max(1, far - 1 - r.nextInt(2)), b = Math.max(2, far - r.nextInt(2));
        int cx = ahead.getOffsetX() * a + side.getOffsetX() * b, cz = ahead.getOffsetZ() * a + side.getOffsetZ() * b;
        // (told by its corner to the north and the west: on that side of where one wakes it has to be put off by as much as it is large, or it would stand nearer than on the other)
        cx -= cx < 0 ? wide : 0;
        cz -= cz < 0 ? deep : 0;
        this.taken = new int[]{cx, cz, cx + wide, cz + deep};
        int mx = this.ox + cx * WIDE + ((wide + 1) * WIDE - (hi.getX() - lo.getX())) / 2 - lo.getX(), mz = this.oz + cz * WIDE + ((deep + 1) * WIDE - (hi.getZ() - lo.getZ())) / 2 - lo.getZ();
        this.by = new BlockPos(mx, 0, mz);
        this.picture(built, lo, hi, base, before, faces);
        int peak = hi.getY();
        built.forEach((p, st) -> {
            BlockPos to = p.add(this.by);
            if (this.byHand.add(ChunkPos.toLong(to.getX(), to.getZ()))) {
                // over the house the hall goes on
                for (int y = peak + 1; y <= base + 1 + this.tall; y++) {
                    this.shot.put(new BlockPos(to.getX(), y, to.getZ()), y == base + 1 + this.tall ? this.ceiling : Blocks.AIR.getDefaultState());
                }
                this.shot.put(new BlockPos(to.getX(), base - 1, to.getZ()), this.floor);
            }
            this.shot.put(to, st, things.get(p));
        });
        for (BlockPos p : free) {
            this.within.add(p.add(this.by));
        }
        this.outerDoor = before.add(this.by);
        this.faces = faces;
    }

    private BlockPos outerDoor = BlockPos.ORIGIN;
    private Direction faces = Direction.SOUTH;

    private NbtCompound pristine(BlockPos p) {
        NbtCompound n = this.shot.wasThing(p);
        return n == null ? null : n;
    }

    private boolean tree(Home h, BlockPos log) {
        for (BlockPos q : BlockPos.iterate(log.add(-2, -1, -2), log.add(2, 3, 2))) {
            if (h.shot.was(q).getBlock() instanceof LeavesBlock) {
                return true;
            }
        }
        return false;
    }

    /** From the hall with the house outwards: how many halls it is, and which way one goes from each. */
    private void ways() {
        ArrayDeque<long[]> todo = new ArrayDeque<>();
        for (int cz = this.taken[1]; cz <= this.taken[3]; cz++) {
            for (int cx = this.taken[0]; cx <= this.taken[2]; cx++) {
                this.steps.put(key(cx, cz), 0);
                todo.add(new long[]{cx, cz});
            }
        }
        List<Direction> round = new ArrayList<>(List.of(Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST));
        while (!todo.isEmpty()) {
            long[] c = todo.poll();
            int cx = (int)c[0], cz = (int)c[1], n = this.steps.get(key(cx, cz));
            java.util.Collections.shuffle(round, new Random(hash(this.seed, cx, cz, 9)));
            for (Direction d : round) {
                int qx = cx + d.getOffsetX(), qz = cz + d.getOffsetZ();
                if (Math.abs(qx) > this.reach || Math.abs(qz) > this.reach || this.steps.containsKey(key(qx, qz))) {
                    continue;
                }
                this.steps.put(key(qx, qz), n + 1);
                this.next.put(key(qx, qz), d.getOpposite());
                todo.add(new long[]{qx, qz});
            }
        }
    }

    /** What the house looks like from before its door, dot by dot, for the one who paints it: nought where there is nothing of it. */
    private void picture(Map<BlockPos, BlockState> built, BlockPos lo, BlockPos hi, int base, BlockPos before, Direction faces) {
        Direction right = faces.rotateYCounterclockwise();
        int from = Integer.MAX_VALUE, to = Integer.MIN_VALUE, near = Integer.MIN_VALUE, deep = Integer.MAX_VALUE;
        for (BlockPos p : built.keySet()) {
            int u = p.getX() * right.getOffsetX() + p.getZ() * right.getOffsetZ(), w = p.getX() * faces.getOffsetX() + p.getZ() * faces.getOffsetZ();
            from = Math.min(from, u);
            to = Math.max(to, u);
            near = Math.max(near, w);
            deep = Math.min(deep, w);
        }
        int wide = Math.min(64, to - from + 1), high = Math.min(40, hi.getY() - base);
        this.frontWide = wide;
        this.front = new int[wide * high];
        this.door0 = before.getX() * right.getOffsetX() + before.getZ() * right.getOffsetZ() - from;
        for (int v = 0; v < high; v++) {
            for (int u = 0; u < wide; u++) {
                int along = from + u;
                for (int w = near; w >= deep; w--) {
                    BlockPos p = new BlockPos(along * right.getOffsetX() + w * faces.getOffsetX(), base + 1 + v, along * right.getOffsetZ() + w * faces.getOffsetZ());
                    BlockState st = built.get(p);
                    if (st == null || st.isAir() || st.getBlock() instanceof net.minecraft.block.TorchBlock) {
                        continue;
                    }
                    int c = st.getBlock() instanceof PaneBlock || st.getBlock() instanceof AbstractGlassBlock ? 0xF2DC96 : st.getMapColor(this.shot, p).color;
                    float shade = 1.04F - 0.05F * Math.min(8, near - w);
                    if (st.getBlock() instanceof DoorBlock) {
                        shade *= 0.72F;
                    } else if (st.getBlock() instanceof StairsBlock) {
                        shade *= 0.9F + 0.07F * (v & 1);
                    }
                    this.front[(high - 1 - v) * wide + u] = 0xFF000000 | tone(c >> 16 & 255, shade) << 16 | tone(c >> 8 & 255, shade) << 8 | tone(c & 255, shade);
                    break;
                }
            }
        }
    }

    private static int tone(int c, float by) {
        return MathHelper.clamp(Math.round(c * by), 0, 255);
    }

    private void paintings(Home h, Random r) {
        List<Identifier> own = new ArrayList<>();
        for (Home.Soul s : h.folk("painting")) {
            Identifier id = Identifier.tryParse(s.n().getString("variant"));
            if (id != null && Registries.PAINTING_VARIANT.containsId(id) && Registries.PAINTING_VARIANT.get(id).getWidth() <= 48 && Registries.PAINTING_VARIANT.get(id).getHeight() <= 64) {
                own.add(id);
            }
        }
        if (own.isEmpty()) {
            for (String n : new String[]{"kebab", "plant", "wasteland", "wanderer", "graham", "sea", "sunset", "pool"}) {
                own.add(new Identifier(n));
            }
        }
        for (Map.Entry<Long, Integer> e : this.steps.entrySet()) {
            int cx = ChunkPos.getPackedX(e.getKey()), cz = ChunkPos.getPackedZ(e.getKey());
            if (Math.abs(cx) > this.reach - 1 || Math.abs(cz) > this.reach - 1 || this.big(cx, cz)) {
                continue;
            }
            Direction way = this.next.get(e.getKey());
            for (Direction d : Direction.Type.HORIZONTAL) {
                // on the wall to that side, right of the gap as one looks at it
                BlockPos at = this.spot(cx, cz, d, true), other = this.spot(cx, cz, d, false);
                boolean first = this.wall(at, d), second = this.wall(other, d);
                if (d == way && first) {
                    this.hangs.add(new Hang(at, d.getOpposite(), null, Math.min(STEPS - 1, e.getValue())));
                }
                if (second && hash(this.seed, cx * 4 + d.getHorizontal(), cz, 6) % 3 != 0) {
                    this.hangs.add(new Hang(other, d.getOpposite(), own.get(hash(this.seed, cx * 4 + d.getHorizontal(), cz, 7) % own.size()), -1));
                }
            }
        }
    }

    /** Whether there is wall behind all of what would hang there, and nothing of the rooms before it. */
    private boolean wall(BlockPos at, Direction to) {
        for (int k = -1; k <= 1; k++) {
            BlockPos p = at.offset(to.rotateYClockwise(), k), q = p.offset(to);
            if (this.byHand.contains(ChunkPos.toLong(p.getX(), p.getZ())) || this.clear.contains(ChunkPos.toLong(q.getX(), q.getZ()))) {
                return false;
            }
        }
        return true;
    }

    /** The middle of the bare wall beside the gap on that side of a hall, at the height of the eyes, as the spot before the wall. */
    private BlockPos spot(int cx, int cz, Direction d, boolean right) {
        int x0 = this.ox + cx * WIDE, z0 = this.oz + cz * WIDE;
        int k = right ? 13 : 2;
        // seen from within, right is one way on two of the walls and the other way on the others
        int along = d == Direction.NORTH || d == Direction.EAST ? k : WIDE - 1 - k + 1;
        return switch (d) {
            case NORTH -> new BlockPos(x0 + along, this.floorY + 3, z0 + 1);
            case SOUTH -> new BlockPos(x0 + along, this.floorY + 3, z0 + WIDE - 1);
            case WEST -> new BlockPos(x0 + 1, this.floorY + 3, z0 + along);
            default -> new BlockPos(x0 + WIDE - 1, this.floorY + 3, z0 + along);
        };
    }

    // ------------------------------------------------------------------------------------------------ laying it, on the threads that make chunks

    @Override
    public void lay(HomeShot of, Chunk chunk, ChunkPos home) {
        ChunkSection[] into = chunk.getSectionArray();
        for (int s = 0; s < into.length; s++) {
            into[s] = new ChunkSection(new PalettedContainer<>(Block.STATE_IDS, Blocks.AIR.getDefaultState(), PalettedContainer.PaletteProvider.BLOCK_STATE), new PalettedContainer<>(this.airs.getIndexedEntries(), this.air, PalettedContainer.PaletteProvider.BIOME));
        }
        for (int z = 0; z < 16; z++) {
            for (int x = 0; x < 16; x++) {
                int wx = home.getStartX() + x, wz = home.getStartZ() + z;
                if (!this.byHand.contains(ChunkPos.toLong(wx, wz))) {
                    this.column(of, chunk, into, wx, wz);
                }
            }
        }
        of.over(chunk, home);
    }

    private void put(HomeShot of, Chunk chunk, ChunkSection[] into, int x, int y, int z, BlockState state) {
        if (state.isAir()) {
            return;
        }
        int s = ChunkSectionPos.getSectionCoord(y) - chunk.getBottomSectionCoord();
        if (s < 0 || s >= into.length) {
            return;
        }
        into[s].setBlockState(x & 15, y & 15, z & 15, state, false);
        if (state.hasBlockEntity() && !HomeShot.keepsNothing(state, new BlockPos(x + of.shift, y, z))) {
            NbtCompound n = new NbtCompound();
            n.putInt("x", x + of.shift);
            n.putInt("y", y);
            n.putInt("z", z);
            n.putString("id", "DUMMY");
            chunk.addPendingBlockEntityNbt(n);
        }
    }

    private void column(HomeShot of, Chunk chunk, ChunkSection[] into, int x, int z) {
        int cx = this.cell(x, this.ox), cz = this.cell(z, this.oz), lx = x - this.ox - cx * WIDE, lz = z - this.oz - cz * WIDE;
        int f = this.floorY;
        boolean end = Math.abs(cx) > this.reach || Math.abs(cz) > this.reach || !this.steps.containsKey(key(cx, cz));
        int high = end ? HIGH : this.high(cx, cz);
        this.put(of, chunk, into, x, f - 1, z, this.floor);
        if (end) {
            for (int y = 0; y <= high + 1; y++) {
                this.put(of, chunk, into, x, f + y, z, this.upper);
            }
            return;
        }
        boolean wallX = lx == 0 && !(this.big(cx, cz) && this.big(cx - 1, cz)), wallZ = lz == 0 && !(this.big(cx, cz) && this.big(cx, cz - 1));
        if (lx == 0 && this.steps.containsKey(key(cx - 1, cz))) {
            high = Math.max(high, this.high(cx - 1, cz));
        }
        if (lz == 0 && this.steps.containsKey(key(cx, cz - 1))) {
            high = Math.max(high, this.high(cx, cz - 1));
        }
        if (this.clear.contains(ChunkPos.toLong(x, z))) {
            // close about the rooms it is low, and nothing stands in the way of their door
            this.put(of, chunk, into, x, f, z, this.floor);
            for (int y = LOW; y <= high; y++) {
                this.put(of, chunk, into, x, f + 1 + y, z, y == LOW ? this.ceiling : this.upper);
            }
            if ((x & 3) == 1 && (z & 3) == 1) {
                this.put(of, chunk, into, x, f + 4, z, Blocks.LIGHT.getDefaultState().with(LightBlock.LEVEL_15, 14));
            }
            return;
        }
        int kind = this.big(cx, cz) ? -1 : this.kind(cx, cz);
        boolean rain = kind == RAIN && lx >= 5 && lx <= 11 && lz >= 5 && lz <= 11;
        this.put(of, chunk, into, x, f, z, rain ? Blocks.GRASS_BLOCK.getDefaultState() : this.floor);
        if (!rain) {
            // beams along the walls and across the middle
            boolean along = (lx == 0 || lx == 8) && !(lz == 0 || lz == 8);
            this.put(of, chunk, into, x, f + 1 + high, z, this.ceiling);
            if (lx == 0 || lz == 0 || lx == 8 && !this.big(cx, cz)) {
                this.put(of, chunk, into, x, f + high, z, this.beam.contains(PillarBlock.AXIS) ? this.beam.with(PillarBlock.AXIS, along || lx == 8 ? Direction.Axis.Z : Direction.Axis.X) : this.beam);
            }
        }
        if (wallX || wallZ) {
            boolean corner = wallX && wallZ;
            int at = wallX ? lz : lx;
            boolean gap = !corner && this.gap(cx, cz, wallX), post = corner || gap && (at == GAP - 1 || at == GAP_TO + 1);
            for (int y = 1; y < high; y++) {
                boolean open = gap && at >= GAP && at <= GAP_TO && (y < GAP_HIGH || y == GAP_HIGH && at > GAP && at < GAP_TO);
                if (!open) {
                    boolean pane = !gap && !corner && y >= 2 && y <= 3 && (at == 7 || at == 8) && hash(this.seed, cx, cz, wallX ? 11 : 12) % 2 == 0;
                    BlockState st = post ? this.beam : pane ? Blocks.GLASS.getDefaultState() : y == 1 ? this.lower : this.upper;
                    this.put(of, chunk, into, x, f + y, z, st);
                }
            }
            return;
        }
        if (kind < 0) {
            // the great hall: only light in it, and the house
            if (lx % 8 == 4 && lz % 8 == 4) {
                int hang = 2 + hash(this.seed, x, z, 13) % 3;
                for (int k = 0; k < hang; k++) {
                    this.put(of, chunk, into, x, f + high - k, z, Blocks.CHAIN.getDefaultState());
                }
                this.put(of, chunk, into, x, f + high - hang, z, Blocks.LANTERN.getDefaultState().with(LanternBlock.HANGING, true));
                this.put(of, chunk, into, x, f + 4, z, Blocks.LIGHT.getDefaultState().with(LightBlock.LEVEL_15, 13));
            }
            if (lx >= 7 && lx <= 8 && cx == this.cell(this.outerDoor.getX(), this.ox) || lz >= 7 && lz <= 8 && cz == this.cell(this.outerDoor.getZ(), this.oz)) {
                this.put(of, chunk, into, x, f + 1, z, this.carpet);
            }
            return;
        }
        if ((lx == 3 || lx == 13) && (lz == 3 || lz == 13)) {
            this.put(of, chunk, into, x, f + 4, z, Blocks.LIGHT.getDefaultState().with(LightBlock.LEVEL_15, 14));
        }
        if (lx == 8 && lz == 8 && !rain) {
            this.put(of, chunk, into, x, f + high - 1, z, Blocks.LANTERN.getDefaultState().with(LanternBlock.HANGING, true));
        }
        boolean cross = lx >= 7 && lx <= 9 || lz >= 7 && lz <= 9;
        if (rain) {
            if (lx >= 7 && lx <= 8 && lz >= 8 && lz <= 9) {
                this.put(of, chunk, into, x, f, z, Blocks.WATER.getDefaultState());
            } else {
                int k = hash(this.seed, x, z, 14) % 16;
                this.put(of, chunk, into, x, f + 1, z, (k < 6 ? Blocks.GRASS : k == 6 ? Blocks.POPPY : k == 7 ? Blocks.OXEYE_DAISY : Blocks.AIR).getDefaultState());
            }
            return;
        }
        if (cross) {
            if ((lx == 8 || lz == 8) && kind != RAIN) {
                this.put(of, chunk, into, x, f + 1, z, this.carpet);
            }
            return;
        }
        // four corners, one like another; the one before a painting with the house on it is left bare
        int qx = lx < 8 ? lx - 1 : 15 - lx, qz = lz < 8 ? lz - 1 : 15 - lz;
        Direction way = this.next.get(key(cx, cz));
        if (way != null && this.before(cx, cz, way, lx, lz) || qx < 0 || qz < 0) {
            return;
        }
        this.corner(of, chunk, into, x, z, f, kind, qx, qz, lx < 8, lz < 8, hash(this.seed, cx, cz, 20 + (lx < 8 ? 1 : 0) + (lz < 8 ? 2 : 0)));
    }

    /** Whether this spot lies in the corner of the hall where that painting hangs. */
    private boolean before(int cx, int cz, Direction way, int lx, int lz) {
        BlockPos at = this.spot(cx, cz, way, true);
        int px = at.getX() - this.ox - cx * WIDE, pz = at.getZ() - this.oz - cz * WIDE;
        return px < 8 == lx < 8 && pz < 8 == lz < 8;
    }

    /** One corner of a hall, five by five, counted from the walls inwards. */
    private void corner(HomeShot of, Chunk chunk, ChunkSection[] into, int x, int z, int f, int kind, int qx, int qz, boolean west, boolean north, int h) {
        Direction inX = west ? Direction.EAST : Direction.WEST, inZ = north ? Direction.SOUTH : Direction.NORTH;
        switch (kind) {
            case SHELVES -> {
                // two rows of shelves, a way between them
                if (qx >= 1 && qx <= 4 && (qz == 1 || qz == 4)) {
                    int tall = 3 - (qx == 4 && h % 3 == 0 ? 1 : 0);
                    for (int y = 1; y <= tall; y++) {
                        this.put(of, chunk, into, x, f + y, z, this.shelf);
                    }
                }
            }
            case GALLERY -> {
                if (qx == 3 && (qz == 2 || qz == 3)) {
                    this.put(of, chunk, into, x, f + 1, z, this.stairs.with(StairsBlock.FACING, inX).with(StairsBlock.HALF, BlockHalf.BOTTOM));
                } else if (qx == 4 && qz == 4) {
                    this.put(of, chunk, into, x, f + 1, z, this.fence);
                    this.put(of, chunk, into, x, f + 2, z, new BlockState[]{Blocks.POTTED_FERN.getDefaultState(), Blocks.POTTED_RED_TULIP.getDefaultState(), Blocks.POTTED_AZURE_BLUET.getDefaultState()}[h % 3]);
                }
            }
            case BEDS -> {
                // one's own bed, and again, and again
                if (qx == 1 || qx == 4) {
                    if (qz == 1) {
                        this.put(of, chunk, into, x, f + 1, z, this.bed.with(BedBlock.FACING, inZ.getOpposite()).with(BedBlock.PART, BedPart.HEAD));
                    } else if (qz == 2) {
                        this.put(of, chunk, into, x, f + 1, z, this.foot.with(BedBlock.FACING, inZ.getOpposite()));
                    }
                } else if (qx == 2 && qz == 1) {
                    this.put(of, chunk, into, x, f + 1, z, Blocks.BARREL.getDefaultState().with(BarrelBlock.FACING, Direction.UP));
                    this.put(of, chunk, into, x, f + 2, z, h % 2 == 0 ? Blocks.POTTED_RED_TULIP.getDefaultState() : Blocks.LANTERN.getDefaultState());
                }
            }
            case TABLES -> {
                if (qx == 2 && qz == 2) {
                    this.put(of, chunk, into, x, f + 1, z, this.fence);
                    this.put(of, chunk, into, x, f + 2, z, Blocks.OAK_PRESSURE_PLATE.getDefaultState());
                } else if (qx == 1 && qz == 2) {
                    this.put(of, chunk, into, x, f + 1, z, this.stairs.with(StairsBlock.FACING, inX.getOpposite()));
                } else if (qx == 3 && qz == 2) {
                    this.put(of, chunk, into, x, f + 1, z, this.stairs.with(StairsBlock.FACING, inX));
                } else if (qx == 0 && qz == 0) {
                    this.put(of, chunk, into, x, f + 1, z, Blocks.CRAFTING_TABLE.getDefaultState());
                }
            }
            case STORES -> {
                if (qz == 1 && qx >= 1 && qx <= 4) {
                    this.put(of, chunk, into, x, f + 1, z, Blocks.BARREL.getDefaultState().with(BarrelBlock.FACING, inZ));
                    if (qx != 1 + h % 4) {
                        this.put(of, chunk, into, x, f + 2, z, Blocks.BARREL.getDefaultState().with(BarrelBlock.FACING, inZ));
                    }
                } else if (qz == 4 && (qx == 1 || qx == 3)) {
                    this.put(of, chunk, into, x, f + 1, z, Blocks.CHEST.getDefaultState().with(ChestBlock.FACING, inZ.getOpposite()));
                }
            }
            case DOORS -> {
                // a door that stands by itself and leads from here to here
                if (qz == 3 && qx >= 1 && qx <= 3) {
                    if (qx == 2) {
                        BlockState d = this.door.with(DoorBlock.FACING, inZ).with(DoorBlock.HINGE, h % 2 == 0 ? DoorHinge.LEFT : DoorHinge.RIGHT).with(DoorBlock.OPEN, h % 3 == 0);
                        this.put(of, chunk, into, x, f + 1, z, d.with(DoorBlock.HALF, DoubleBlockHalf.LOWER));
                        this.put(of, chunk, into, x, f + 2, z, d.with(DoorBlock.HALF, DoubleBlockHalf.UPPER));
                        this.put(of, chunk, into, x, f + 3, z, this.upper);
                    } else {
                        for (int y = 1; y <= 3; y++) {
                            this.put(of, chunk, into, x, f + y, z, this.upper);
                        }
                    }
                }
            }
            default -> {
                // about a hall it rains in: a bench, and what one leaves by a door
                if (qx == 1 && (qz == 2 || qz == 3)) {
                    this.put(of, chunk, into, x, f + 1, z, this.stairs.with(StairsBlock.FACING, inX.getOpposite()));
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ while it lasts

    private int colour(BlockState st) {
        return st.getMapColor(this.shot, BlockPos.ORIGIN).color;
    }

    @Override
    NbtCompound told(Morning m) {
        NbtCompound n = new NbtCompound();
        n.putIntArray("front", this.front);
        n.putInt("frontWide", this.frontWide);
        n.putInt("door", this.door0);
        n.putInt("floor", this.colour(this.floor));
        n.putInt("wall", this.colour(this.upper));
        n.putInt("low", this.colour(this.lower));
        n.putInt("ceiling", this.colour(this.ceiling));
        n.putInt("carpet", this.colour(this.carpet));
        NbtList l = new NbtList();
        for (Hang h : this.hangs) {
            if (h.what == null) {
                NbtCompound one = new NbtCompound();
                one.putLong("at", this.shot.dreamt(h.at).asLong());
                one.putByte("out", (byte)h.out.getId());
                one.putByte("far", (byte)h.nearness);
                l.add(one);
            }
        }
        n.put("canvases", l);
        n.putBoolean("glow", true);
        return n;
    }

    /** How strong the rain is that falls into the rooms. */
    private static final float RAINS = 0.75F;

    @Override
    void begin(Morning m, ServerPlayerEntity p) {
        p.networkHandler.sendPacket(new GameStateChangeS2CPacket(GameStateChangeS2CPacket.RAIN_STARTED, 0.0F));
        p.networkHandler.sendPacket(new GameStateChangeS2CPacket(GameStateChangeS2CPacket.RAIN_GRADIENT_CHANGED, RAINS));
        this.hung.clear();
        this.closed = false;
        this.inFor = 0;
        // those who live about the house stand about the halls
        ServerWorld world = p.getServerWorld();
        for (java.util.UUID id : m.folk.values()) {
            var e = world.getEntity(id);
            if (e == null) {
                continue;
            }
            Vec3d at = e.getPos().add(-m.shot.shift, 0.0, 0.0);
            if (e instanceof net.minecraft.entity.LivingEntity && !m.home.room(BlockPos.ofFloored(at)) && !m.home.room(BlockPos.ofFloored(at).up())) {
                BlockPos free = this.free(BlockPos.ofFloored(at));
                e.refreshPositionAndAngles(free.getX() + 0.5 + m.shot.shift, this.floorY + 1.1, free.getZ() + 0.5, e.getYaw(), 0.0F);
            } else if (e instanceof net.minecraft.entity.decoration.AbstractDecorationEntity && !this.byHand.contains(ChunkPos.toLong(e.getBlockX() - m.shot.shift, e.getBlockZ()))) {
                e.discard();
            }
        }
    }

    /** A spot of the halls near this one that nothing stands in: by the middle of the hall it is in. */
    private BlockPos free(BlockPos p) {
        int cx = MathHelper.clamp(this.cell(p.getX(), this.ox), -this.reach + 1, this.reach - 1), cz = MathHelper.clamp(this.cell(p.getZ(), this.oz), -this.reach + 1, this.reach - 1);
        if (cx == 0 && cz == 0) {
            cx = this.out != null ? this.out.out().getOffsetX() : 0;
            cz = this.out != null ? this.out.out().getOffsetZ() : 1;
        }
        BlockPos at = new BlockPos(this.ox + cx * WIDE + 7 + Math.floorMod(p.getX(), 3), this.floorY + 1, this.oz + cz * WIDE + 7 + Math.floorMod(p.getZ(), 3));
        for (int k = 0; k < 12 && this.byHand.contains(ChunkPos.toLong(at.getX(), at.getZ())); k++) {
            at = at.offset(this.out != null ? this.out.out() : Direction.SOUTH, 3);
        }
        return at;
    }

    @Override
    void tick(Morning m, ServerPlayerEntity p) {
        ServerWorld world = p.getServerWorld();
        if (m.ticks % 10 == 0) {
            for (Hang h : this.hangs) {
                if (h.what != null && !this.hung.contains(h) && this.shot.dreamt(h.at).isWithinDistance(p.getPos(), 52.0) && Ground.lies(world, this.shot.dreamt(h.at))) {
                    this.hung.add(h);
                    RegistryEntry<PaintingVariant> variant = Registries.PAINTING_VARIANT.getEntry(net.minecraft.registry.RegistryKey.of(RegistryKeys.PAINTING_VARIANT, h.what)).orElse(null);
                    if (variant != null) {
                        PaintingEntity painting = new PaintingEntity(world, this.shot.dreamt(h.at), h.out, variant);
                        if (painting.canStayAttached()) {
                            world.spawnEntity(painting);
                        }
                    }
                }
            }
        }
        BlockPos at = this.shot.home(p.getBlockPos());
        // the door one came out by is not there any more when one looks round
        if (!this.closed && this.out != null && m.ticks % 10 == 5 && at.getManhattanDistance(this.out.at()) > 14 && !Noticing.inSight(p, new net.minecraft.util.math.Box(this.shot.dreamt(this.out.at())).stretch(0.0, 1.0, 0.0))) {
            this.closed = true;
            BlockPos d = this.shot.dreamt(this.out.at());
            for (int y = 0; y < 2; y++) {
                world.setBlockState(d.up(y), y == 0 ? this.lower : this.upper, Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
            }
        }
        this.inFor = this.within.contains(at) || this.within.contains(at.up()) ? this.inFor + 1 : 0;
        if (this.inFor == 9) {
            m.seenThrough(p);
        }
    }

    @Override
    void end(Morning m) {
    }

    /** For checks and pictures. */
    BlockPos houseBy() {
        return this.by;
    }

    BlockPos before() {
        return this.outerDoor;
    }

    Direction faces() {
        return this.faces;
    }

    Set<BlockPos> within() {
        return this.within;
    }

    int stepsFrom(BlockPos home) {
        return this.steps.getOrDefault(key(this.cell(home.getX(), this.ox), this.cell(home.getZ(), this.oz)), -1);
    }

    int floorAt() {
        return this.floorY;
    }

    int[] cornerOf(int cx, int cz) {
        return new int[]{this.ox + cx * WIDE, this.oz + cz * WIDE};
    }

    int reaches() {
        return this.reach;
    }

    Direction nextFrom(int cx, int cz) {
        return this.next.get(key(cx, cz));
    }

    int canvases() {
        int n = 0;
        for (Hang h : this.hangs) {
            n += h.what == null ? 1 : 0;
        }
        return n;
    }

    /** A painting with the house so many halls off: where its middle is, and which way it faces. */
    Vec3d[] canvasAt(int far) {
        for (Hang h : this.hangs) {
            if (h.what == null && h.nearness == far) {
                return new Vec3d[]{Vec3d.ofCenter(h.at), Vec3d.of(h.out.getVector())};
            }
        }
        return null;
    }

    /** A hall of this kind: where one would stand in it, and what one would look at. */
    Vec3d[] hallOf(int kind) {
        for (int far = 1; far < this.reach * 2; far++) {
            for (Map.Entry<Long, Integer> e : this.steps.entrySet()) {
                int cx = ChunkPos.getPackedX(e.getKey()), cz = ChunkPos.getPackedZ(e.getKey());
                if (Math.abs(cx) + Math.abs(cz) == far && Math.max(Math.abs(cx), Math.abs(cz)) < this.reach && !this.big(cx, cz) && this.kind(cx, cz) == kind && !this.clear.contains(ChunkPos.toLong(this.ox + cx * WIDE + 8, this.oz + cz * WIDE + 8))) {
                    double x = this.ox + cx * WIDE, z = this.oz + cz * WIDE;
                    return new Vec3d[]{new Vec3d(x + 14.0, this.floorY + 3.6, z + 14.4), new Vec3d(x + 4.0, this.floorY + 1.6, z + 3.0)};
                }
            }
        }
        return null;
    }

    boolean doorGone() {
        return this.closed;
    }
}
