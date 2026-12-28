package com.windykindy49.dreamrift.waking;

import com.windykindy49.dreamrift.core.Ground;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.block.AbstractGlassBlock;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.PaneBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.SnowBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.block.enums.SlabType;
import net.minecraft.fluid.Fluids;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;

/**
 * What kind of home it is: which rooms belong to the bed, where the walls, doors and windows of them are, what stands in them, what lies about the
 * house and who lives there. It is found out once for each false morning, from the shot of the home, going from the bed through every opening one
 * could walk through until there is sky overhead.
 */
final class Home {
    /** How far from the bed rooms are looked for, how high and low, and how many free spots they may have between them. */
    private static final int WIDE = 26, TALL = 14, MOST = 7000;
    /** How far about the bed the yard is looked over. */
    static final int YARD = 36;

    /** A piece of wall with nothing on it: where it stands and which way the room lies from it. */
    record Wall(BlockPos at, Direction in) {
    }

    record Door(BlockPos at, boolean outer, Direction out) {
    }

    /** One who lives here: who it is in the waking world, and what is written of them. */
    record Soul(java.util.UUID id, NbtCompound n) {
        Vec3d pos() {
            return Home.pos(this.n);
        }

        boolean is(String... kinds) {
            for (String k : kinds) {
                if (this.n.getString("id").equals("minecraft:" + k)) {
                    return true;
                }
            }
            return false;
        }
    }

    final HomeShot shot;
    final BlockPos bed;
    Direction bedFacing = Direction.NORTH;
    /** The free spots of the rooms. */
    final Set<BlockPos> rooms = new LinkedHashSet<>();
    /** Those of them one can stand on. */
    final List<BlockPos> floor = new ArrayList<>();
    final Set<BlockPos> feet = new java.util.HashSet<>();
    final List<Wall> walls = new ArrayList<>();
    final List<Door> doors = new ArrayList<>();
    /** Panes and glass with the room on one side and the open on the other; each with the way out. */
    final Map<BlockPos, Direction> windows = new LinkedHashMap<>();
    /** What stands against or in the rooms, by itself: found once each. */
    final Set<BlockPos> furniture = new LinkedHashSet<>();
    // the yard
    final List<BlockPos> fences = new ArrayList<>(), gates = new ArrayList<>(), crops = new ArrayList<>(), trunks = new ArrayList<>(), water = new ArrayList<>(), signs = new ArrayList<>(), fires = new ArrayList<>();
    /** Open ground about the house: the free spot over the grass. */
    final List<BlockPos> open = new ArrayList<>();
    final List<Soul> folk = new ArrayList<>();
    BlockPos low, high;
    private final Map<Long, Integer> tops = new HashMap<>();
    private Set<BlockPos> afoot;

    private Home(HomeShot shot) {
        this.shot = shot;
        this.bed = shot.bed;
        this.low = this.high = shot.bed;
    }

    int top(int x, int z) {
        return this.tops.computeIfAbsent((long)x << 32 | z & 0xFFFFFFFFL, k -> this.shot.top(x, z));
    }

    BlockState at(BlockPos p) {
        return this.shot.getBlockState(p);
    }

    /** Whether something lies flat on the floor here, as a rug does: one stands on it, and is no higher for it. */
    boolean flat(BlockPos p) {
        return Ground.open(this.shot, p) && !this.at(p).getCollisionShape(this.shot, p).isEmpty();
    }

    /** Whether nothing stands here: for whatever hangs in the air or goes by, a rug may lie there. */
    boolean clear(BlockPos p) {
        return this.empty(p) || this.flat(p);
    }

    /** Whether something can be set down here as the game itself lets one set it down: there is nothing, or a little snow, which gives way. A rug does not. */
    boolean empty(BlockPos p) {
        BlockState st = this.at(p);
        return st.isAir() || st.isOf(Blocks.SNOW) && st.get(SnowBlock.LAYERS) == 1;
    }

    /** Whether there is a roof over this spot. */
    boolean covered(BlockPos p) {
        return p.getY() < this.top(p.getX(), p.getZ());
    }

    boolean free(BlockPos p) {
        return this.at(p).getFluidState().isEmpty() && Ground.open(this.shot, p);
    }

    boolean solid(BlockPos p) {
        return this.at(p).isOpaqueFullCube(this.shot, p);
    }

    /** Whether a thing stands level on this, over all of it. (A path is a hair lower than what lies about it, and a floor all the same.) */
    boolean bears(BlockPos p) {
        return this.at(p).isSideSolidFullSquare(this.shot, p, Direction.UP) || this.at(p).isOf(Blocks.DIRT_PATH);
    }

    /** Whether this spot is out of doors: under the sky, or under no more than an eave or a doorway with the sky a step or two away. */
    boolean outdoors(BlockPos p) {
        if (!this.covered(p)) {
            return true;
        }
        for (Direction d : Direction.Type.HORIZONTAL) {
            BlockPos q = p.offset(d);
            if (this.free(q) && (!this.covered(q) || this.free(q.offset(d)) && !this.covered(q.offset(d)))) {
                return true;
            }
        }
        return false;
    }

    /**
     * Whether one can stand in this spot: free to the height of a man, with something under the feet. Whoever stands on a rug is in the spot the rug lies in, and not in the one over it; and a rug bears
     * one by itself, whatever it has been laid over. At the height of one's head it is in the way like anything else.
     */
    boolean stands(BlockPos p) {
        BlockState over = this.at(p.up()), under = this.at(p.down());
        return this.free(p) && over.getFluidState().isEmpty() && over.getCollisionShape(this.shot, p.up()).isEmpty() && (this.flat(p) || !Ground.open(this.shot, p.down()) && under.getFluidState().isEmpty());
    }

    boolean room(BlockPos p) {
        return this.rooms.contains(p);
    }

    /** A home in which there is a room about the bed at all. */
    boolean housed() {
        return this.floor.size() >= 4;
    }

    Vec3d middle() {
        return Vec3d.ofCenter(this.low).add(Vec3d.ofCenter(this.high)).multiply(0.5);
    }

    static Home read(HomeShot shot) {
        Home h = new Home(shot);
        h.house();
        h.yard();
        shot.folk().forEach((id, n) -> h.folk.add(new Soul(id, n)));
        return h;
    }

    private void house() {
        BlockState lies = this.at(this.bed);
        if (lies.getBlock() instanceof BedBlock) {
            this.bedFacing = lies.get(BedBlock.FACING);
        }
        ArrayDeque<BlockPos> next = new ArrayDeque<>();
        BlockPos foot = this.bed.offset(this.bedFacing.getOpposite());
        for (BlockPos from : new BlockPos[]{this.bed.up(), foot.up()}) {
            if (this.free(from) && this.covered(from)) {
                this.rooms.add(from);
                next.add(from);
            }
        }
        Set<BlockPos> doored = new LinkedHashSet<>();
        while (!next.isEmpty() && this.rooms.size() < MOST) {
            BlockPos p = next.poll();
            for (Direction d : Direction.values()) {
                BlockPos q = p.offset(d);
                if (Math.abs(q.getX() - this.bed.getX()) > WIDE || Math.abs(q.getZ() - this.bed.getZ()) > WIDE || Math.abs(q.getY() - this.bed.getY()) > TALL || this.rooms.contains(q)) {
                    continue;
                }
                BlockState st = this.at(q);
                if (st.getBlock() instanceof DoorBlock) {
                    BlockPos lower = st.get(DoorBlock.HALF) == DoubleBlockHalf.LOWER ? q : q.down();
                    if (d.getAxis().isHorizontal() && doored.add(lower)) {
                        BlockPos past = lower.offset(d);
                        boolean outer = this.free(past) && this.outdoors(past);
                        this.doors.add(new Door(lower, outer, d));
                        if (!outer && this.free(past)) {
                            this.rooms.add(past);
                            next.add(past);
                        }
                    }
                    continue;
                }
                if (this.free(q) || st.getBlock() instanceof TrapdoorBlock || st.getBlock() instanceof FenceGateBlock) {
                    if (!this.outdoors(q)) {
                        this.rooms.add(q);
                        next.add(q);
                    }
                    continue;
                }
                if (d.getAxis().isHorizontal() && (st.getBlock() instanceof PaneBlock || st.getBlock() instanceof AbstractGlassBlock)) {
                    BlockPos past = q.offset(d);
                    if (!this.solid(past) && this.outdoors(past)) {
                        this.windows.putIfAbsent(q, d);
                    }
                    continue;
                }
                this.furniture.add(q);
            }
        }
        for (BlockPos p : this.rooms) {
            this.low = new BlockPos(Math.min(this.low.getX(), p.getX()), Math.min(this.low.getY(), p.getY()), Math.min(this.low.getZ(), p.getZ()));
            this.high = new BlockPos(Math.max(this.high.getX(), p.getX()), Math.max(this.high.getY(), p.getY()), Math.max(this.high.getZ(), p.getZ()));
            if (this.stands(p)) {
                this.floor.add(p);
                this.feet.add(p);
                for (Direction d : Direction.Type.HORIZONTAL) {
                    BlockPos w = p.offset(d);
                    if (this.solid(w) && this.solid(w.up()) && this.rooms.contains(p.up())) {
                        this.walls.add(new Wall(w, d.getOpposite()));
                    }
                }
            }
            // what stands freely in a room and stops nobody is part of it too: a torch, a carpet, a pot does not stop one, or hardly
            if (!this.at(p).isAir()) {
                this.furniture.add(p);
            }
        }
    }

    private void yard() {
        BlockPos.Mutable p = new BlockPos.Mutable();
        for (int z = -YARD; z <= YARD; z++) {
            for (int x = -YARD; x <= YARD; x++) {
                int wx = this.bed.getX() + x, wz = this.bed.getZ() + z;
                if (!this.shot.seen(p.set(wx, 0, wz))) {
                    continue;
                }
                int top = this.top(wx, wz);
                if (Math.abs(top - this.bed.getY()) > 24) {
                    continue;
                }
                p.set(wx, top - 1, wz);
                BlockState ground = this.at(p);
                BlockPos over = new BlockPos(wx, top, wz);
                BlockState on = this.at(over);
                if (ground.getFluidState().isIn(FluidTags.WATER) && ground.getFluidState().isStill()) {
                    this.water.add(p.toImmutable());
                } else if (ground.isIn(BlockTags.FENCES) || ground.isIn(BlockTags.WALLS)) {
                    this.fences.add(p.toImmutable());
                } else if (ground.isIn(BlockTags.FENCE_GATES)) {
                    this.gates.add(p.toImmutable());
                } else if (ground.isIn(BlockTags.LOGS) && this.crown(over)) {
                    this.trunks.add(p.toImmutable());
                } else if (on.isIn(BlockTags.CROPS)) {
                    this.crops.add(over);
                } else if ((ground.isIn(BlockTags.DIRT) || ground.isIn(BlockTags.SAND) || ground.isOf(Blocks.DIRT_PATH) || ground.isOf(Blocks.GRAVEL) || ground.isOf(Blocks.SNOW_BLOCK)) && this.free(over)) {
                    this.open.add(over);
                }
                if (ground.isIn(BlockTags.CAMPFIRES)) {
                    this.fires.add(p.toImmutable());
                }
            }
        }
        this.shot.things(YARD).forEach((at, n) -> {
            if (this.at(at).isIn(BlockTags.ALL_SIGNS)) {
                this.signs.add(at);
            }
        });
    }

    /** Whether this log is part of a tree, and not of a wall: there are leaves about it. */
    private boolean crown(BlockPos over) {
        for (BlockPos q : BlockPos.iterate(over.add(-2, -2, -2), over.add(2, 2, 2))) {
            if (this.at(q).getBlock() instanceof LeavesBlock) {
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------------------------------------------ asking it things

    /** All in and about the rooms that is this kind of thing. */
    List<BlockPos> inside(java.util.function.Predicate<BlockState> what) {
        List<BlockPos> out = new ArrayList<>();
        for (BlockPos p : this.furniture) {
            if (what.test(this.at(p))) {
                out.add(p);
            }
        }
        return out;
    }

    /** Those who live here and are of one of these kinds. */
    List<Soul> folk(String... kinds) {
        List<Soul> out = new ArrayList<>();
        for (Soul s : this.folk) {
            if (s.is(kinds) && this.near(s)) {
                out.add(s);
            }
        }
        return out;
    }

    /** How near to the bed anybody has to be to belong to the house, in blocks. */
    private static final double BY = 28.0;

    /** Whether this one lives by the house. A sheep over the hill is nobody's, and nobody would find what is wrong with it. */
    boolean near(Soul s) {
        Vec3d to = s.pos().subtract(Vec3d.ofCenter(this.bed));
        return to.horizontalLengthSquared() < BY * BY && Math.abs(to.y) < BY * 0.5;
    }

    static Vec3d pos(NbtCompound creature) {
        NbtList at = creature.getList("Pos", NbtElement.DOUBLE_TYPE);
        return new Vec3d(at.getDouble(0), at.getDouble(1), at.getDouble(2));
    }

    /** What the walls of the house are mostly made of, or stone bricks. */
    BlockState wallState() {
        return this.common(this.walls.stream().map(Wall::at).toList(), Blocks.OAK_PLANKS.getDefaultState());
    }

    BlockState floorState() {
        return this.common(this.floor.stream().map(BlockPos::down).toList(), Blocks.OAK_PLANKS.getDefaultState());
    }

    /** Two slabs in one for a slab: so much of what a floor is made of. */
    static BlockState whole(BlockState st) {
        return st.getBlock() instanceof SlabBlock ? st.with(SlabBlock.TYPE, SlabType.DOUBLE).with(SlabBlock.WATERLOGGED, false) : st;
    }

    /** The planks a hatch is made of, if it is of wood. */
    private static BlockState planks(BlockState st) {
        Identifier id = Registries.BLOCK.getId(st.getBlock());
        return Registries.BLOCK.getOrEmpty(id.withPath(id.getPath().replace("_trapdoor", "_planks"))).map(Block::getDefaultState).orElse(st);
    }

    private BlockState common(List<BlockPos> of, BlockState otherwise) {
        Map<BlockState, Integer> n = new HashMap<>();
        for (BlockPos p : of) {
            BlockState st = this.at(p).getBlock() instanceof TrapdoorBlock ? planks(this.at(p)) : whole(this.at(p));
            if (st.isOpaqueFullCube(this.shot, p) && !st.hasBlockEntity()) {
                n.merge(st, 1, Integer::sum);
            }
        }
        return n.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(otherwise);
    }

    /** Open ground near this distance from the house, level with it: somewhere a thing could stand and be seen. */
    BlockPos ground(java.util.Random r, double least, double most) {
        Vec3d mid = this.middle();
        List<BlockPos> fit = new ArrayList<>();
        for (BlockPos p : this.open) {
            double far = Math.sqrt(p.getSquaredDistance(mid.x, p.getY(), mid.z));
            if (far >= least && far <= most && Math.abs(p.getY() - this.bed.getY()) <= 8) {
                fit.add(p);
            }
        }
        return fit.isEmpty() ? null : fit.get(r.nextInt(fit.size()));
    }

    /** Where one can go on foot in the house, from the bed and from every door of it: up a step and onto a counter, but not onto a shelf. With no house, about the bed. */
    Set<BlockPos> afoot() {
        if (this.afoot == null) {
            this.afoot = new java.util.HashSet<>();
            java.util.function.Predicate<BlockPos> may = this.housed() ? q -> this.room(q) || Way.leaf(this.at(q)) : q -> q.isWithinDistance(this.bed, 16.0);
            List<BlockPos> from = new ArrayList<>();
            from.add(Way.bedside(this, 3));
            for (Door d : this.doors) {
                from.add(d.at().offset(d.out()));
                from.add(d.at().offset(d.out().getOpposite()));
            }
            for (BlockPos p : from) {
                if (p != null && !this.afoot.contains(p) && this.stands(p) && may.test(p)) {
                    this.afoot.addAll(Way.reach(this, p, may, true, 90).keySet());
                }
            }
        }
        return this.afoot;
    }

    /** A free spot of floor, not right by the bed and not in a doorway: bare floor, for something is to stand there. */
    BlockPos corner(java.util.Random r) {
        return this.spot(r, p -> this.empty(p) && this.bears(p.down()));
    }

    /** The same for what hangs there and has nothing to do with the floor: a rug may lie under it. */
    BlockPos nook(java.util.Random r) {
        return this.spot(r, p -> this.clear(p) && Way.floor(this, p));
    }

    private BlockPos spot(java.util.Random r, java.util.function.Predicate<BlockPos> what) {
        List<BlockPos> fit = new ArrayList<>();
        for (BlockPos p : this.floor) {
            boolean ok = p.getSquaredDistance(this.bed) > 4.0 && this.at(p.up()).isAir() && what.test(p);
            for (Door d : this.doors) {
                ok &= d.at().getManhattanDistance(p) > 1;
            }
            if (ok) {
                fit.add(p);
            }
        }
        return fit.isEmpty() ? null : fit.get(r.nextInt(fit.size()));
    }

    static VoxelShape shape(HomeShot shot, BlockPos p) {
        return shot.getBlockState(p).getOutlineShape(shot, p);
    }

    static boolean isWater(BlockState st) {
        return st.getFluidState().getFluid() == Fluids.WATER;
    }

    static Block block(BlockState st) {
        return st.getBlock();
    }
}
