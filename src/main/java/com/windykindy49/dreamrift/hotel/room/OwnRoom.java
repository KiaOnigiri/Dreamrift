package com.windykindy49.dreamrift.hotel.room;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.core.Snapshot;
import com.windykindy49.dreamrift.core.Visits;
import com.windykindy49.dreamrift.hotel.HotelBlocks;
import com.windykindy49.dreamrift.hotel.HotelEntities;
import com.windykindy49.dreamrift.hotel.HotelNet;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.RoomDoor;
import com.windykindy49.dreamrift.hotel.RoomKind;
import com.windykindy49.dreamrift.hotel.Tremble;
import com.windykindy49.dreamrift.hotel.entity.SleeperEntity;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FluidBlock;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ChunkTicketType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.property.Properties;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/**
 * Behind the curtain is one's own bedroom, with oneself asleep in the bed. The house has copied it well, as far as one can see from there; only one thing in it is not as it is at home. Whoever finds
 * it and lays a hand on it has it as it was, and then there is a door. The waking world is read for this and nothing else: what is kept in its chests nobody looks at, and nothing there is changed.
 */
public final class OwnRoom extends RoomKind {
    /** How much is copied: so far to every side of the bed, so far down and up. A plan that says otherwise is for another place: one the dream remembers (Visits), as it looked then. */
    private int side = 9, down = 1, up = 8;
    private Map<BlockPos, BlockState> memory;
    /** Blocks that are copied in one tick, and for how long the house waits for the ground they stand on. */
    private static final int AT_ONCE = 420, WAITS = 100;
    /** So many wrong guesses, and the thing gives itself away with a sound. */
    public static int GUESSES = 4;
    private static final ChunkTicketType<ChunkPos> LOOKS = ChunkTicketType.create("dreamrift_hotel_looks", java.util.Comparator.comparingLong(ChunkPos::toLong), 200);
    private ServerWorld from;
    private BlockPos body;
    private int cell, waited, guesses, found;
    private boolean copied;
    /** Where one comes to oneself, what is wrong and what it ought to be. */
    private BlockPos stand, odd;
    private BlockState right;
    private RoomDoor way;
    private SleeperEntity self;

    @Override
    protected boolean visited() {
        return false;
    }

    // ------------------------------------------------------------------------------------------------ copying

    @Override
    protected void built() {
        this.side = JsonHelper.getInt(this.room.plan.args, "side", this.side);
        this.down = JsonHelper.getInt(this.room.plan.args, "down", this.down);
        this.up = JsonHelper.getInt(this.room.plan.args, "up", this.up);
    }

    /** A place one of the company is often in, and which has not been a room tonight. */
    private boolean remembered() {
        for (Lodger l : this.room.stay.lodgers.values()) {
            ServerPlayerEntity p = l.player();
            if (p == null) {
                continue;
            }
            Dreamer d = DreamerState.of(p);
            for (Visits.Place v : Visits.top(d, 12)) {
                if (v.snapshot == null || !this.room.stay.places.add(v.key())) {
                    continue;
                }
                this.memory = new HashMap<>();
                Snapshot.each(v.snapshot, (dx, dy, dz, st) -> this.memory.put(new BlockPos(dx, dy, dz), tame(st)));
                return true;
            }
        }
        return false;
    }

    /** Whose home it is: the first of the company who has one to lie in. */
    private boolean whose() {
        for (Lodger l : this.room.stay.lodgers.values()) {
            ServerPlayerEntity p = l.player();
            if (p == null) {
                continue;
            }
            Dreamer d = DreamerState.of(p);
            Identifier id = Identifier.tryParse(d.bodyWorld);
            ServerWorld w = id == null ? null : p.getServer().getWorld(RegistryKey.of(RegistryKeys.WORLD, id));
            if (w == null) {
                continue;
            }
            this.from = w;
            this.body = BlockPos.ofFloored(d.bodyX, d.bodyY + 0.05, d.bodyZ);
            Room.Place a = this.room.spot("home");
            this.self = HotelEntities.SLEEPER.create(this.room.world());
            BlockState bed = null;
            if (Ground.lies(w, this.body)) {
                bed = w.getBlockState(this.body);
            }
            BlockPos at = a.pos().add(this.side, 0, this.side);
            float yaw = bed != null && bed.getBlock() instanceof BedBlock ? bed.get(BedBlock.FACING).asRotation() : d.bodyYaw;
            this.self.refreshPositionAndAngles(at.getX() + 0.5, at.getY() + 0.5625, at.getZ() + 0.5, yaw, 0.0F);
            this.self.setOwner(l.id, p.getGameProfile().getName());
            this.self.setKey(false);
            return true;
        }
        return false;
    }

    @Override
    protected void stands() {
        if (this.copied) {
            return;
        }
        if (this.memory == null && this.from == null && !(JsonHelper.getString(this.room.plan.args, "of", "bed").equals("place") && this.remembered()) && !this.whose()) {
            this.done();
            return;
        }
        if (this.memory != null) {
            this.recall();
            return;
        }
        ChunkPos a = new ChunkPos(this.body.add(-this.side, 0, -this.side)), b = new ChunkPos(this.body.add(this.side, 0, this.side));
        boolean all = true;
        for (int cx = a.x; cx <= b.x; cx++) {
            for (int cz = a.z; cz <= b.z; cz++) {
                if (!Ground.lies(this.from, cx, cz)) {
                    all = false;
                    this.from.getChunkManager().addTicket(LOOKS, new ChunkPos(cx, cz), 1, new ChunkPos(cx, cz));
                }
            }
        }
        if (!all && ++this.waited < WAITS) {
            return;
        }
        int w = this.side * 2 + 1, h = this.down + this.up + 1;
        BlockPos to = this.room.spot("home").pos().down(this.down);
        for (int n = 0; n < AT_ONCE && this.cell < w * h * w; n++, this.cell++) {
            BlockPos d = new BlockPos(this.cell % w, this.cell / (w * w), this.cell / w % w), p = this.body.add(d.getX() - this.side, d.getY() - this.down, d.getZ() - this.side);
            BlockState st = Ground.lies(this.from, p) ? tame(this.from.getBlockState(p)) : Blocks.AIR.getDefaultState();
            if (d.getY() < this.down && st.isAir()) {
                continue;
            }
            BlockPos q = to.add(d);
            this.room.set(q, st);
            if (st.hasBlockEntity() && Ground.lies(this.from, p)) {
                BlockEntity be = this.from.getBlockEntity(p), copy = this.room.world().getBlockEntity(q);
                // (what a sign says and what is on a banner; never what is in a chest)
                if (copy != null && be != null && (be instanceof SignBlockEntity || be instanceof BannerBlockEntity || be instanceof SkullBlockEntity) && be.getType() == copy.getType()) {
                    copy.readNbt(be.createNbt());
                    copy.markDirty();
                    this.room.world().getChunkManager().markForUpdate(q);
                }
            }
        }
        if (this.cell >= w * h * w) {
            this.done();
        }
    }

    /** The same, for a place that is only remembered: it is there as it was when it was last looked at. */
    private void recall() {
        int w = this.side * 2 + 1, h = this.down + this.up + 1;
        BlockPos to = this.room.spot("home").pos().down(this.down);
        for (int n = 0; n < AT_ONCE && this.cell < w * h * w; n++, this.cell++) {
            BlockPos d = new BlockPos(this.cell % w, this.cell / (w * w), this.cell / w % w);
            BlockState st = this.memory.getOrDefault(new BlockPos(d.getX() - this.side, d.getY() - this.down, d.getZ() - this.side), Blocks.AIR.getDefaultState());
            if (!(d.getY() < this.down && st.isAir()) && !(st.getBlock() instanceof BedBlock)) {
                this.room.set(to.add(d), st);
            }
        }
        if (this.cell >= w * h * w) {
            this.done();
        }
    }

    /** A block as it may stand in a dream: water and fire stay at home, and so does whatever does something by itself. */
    private static BlockState tame(BlockState st) {
        Block b = st.getBlock();
        if (b instanceof FluidBlock || b == Blocks.FIRE || b == Blocks.SOUL_FIRE || b == Blocks.NETHER_PORTAL || b == Blocks.END_PORTAL || b == Blocks.END_GATEWAY || b == Blocks.SPAWNER || b == Blocks.MOVING_PISTON
            || b == Blocks.COMMAND_BLOCK || b == Blocks.CHAIN_COMMAND_BLOCK || b == Blocks.REPEATING_COMMAND_BLOCK || b == Blocks.STRUCTURE_BLOCK || b == Blocks.JIGSAW || b == Blocks.BUBBLE_COLUMN) {
            return Blocks.AIR.getDefaultState();
        }
        return st.contains(Properties.WATERLOGGED) ? st.with(Properties.WATERLOGGED, false) : st;
    }

    /** It is all there: now one thing of it is changed, one that can be come up to and seen. */
    private void done() {
        this.copied = true;
        BlockPos bed = this.room.spot("home").pos().add(this.side, 0, this.side);
        this.stand = this.beside(bed);
        if (this.stand == null) {
            return;
        }
        if (this.self != null) {
            this.room.world().spawnEntity(this.self);
        }
        // (what might stand there instead is thought of once for each of them, and that is what will stand there)
        Map<BlockPos, BlockState> can = new LinkedHashMap<>();
        for (BlockPos p : this.about(this.stand)) {
            BlockState st = this.room.world().getBlockState(p);
            BlockState other = st.getBlock() instanceof BedBlock || p.getSquaredDistance(this.stand) <= 3.0 ? null : wrong(st, this.room.random);
            if (other != null) {
                can.put(p, other);
            }
        }
        // what one knows best is what one has set down oneself: first what has a front, a colour or a use, and only then the walls
        List<BlockPos> dear = new ArrayList<>(can.keySet());
        dear.removeIf(p -> this.room.world().getBlockState(p).isOpaqueFullCube(this.room.world(), p) && !this.room.world().getBlockState(p).contains(Properties.HORIZONTAL_FACING));
        List<BlockPos> from = dear.isEmpty() ? new ArrayList<>(can.keySet()) : dear;
        if (from.isEmpty()) {
            return;
        }
        this.odd = from.get(this.room.random.nextInt(from.size()));
        this.right = this.room.world().getBlockState(this.odd);
        this.room.set(this.odd, can.get(this.odd));
    }

    /** Another block in place of this one, near enough to be overlooked; null if nothing comes to mind. */
    private static BlockState wrong(BlockState st, java.util.Random random) {
        if (st.isAir() || st.getRenderType() == BlockRenderType.INVISIBLE || st.contains(Properties.DOUBLE_BLOCK_HALF)) {
            return null;
        }
        List<BlockState> out = new ArrayList<>();
        if (st.contains(Properties.HORIZONTAL_FACING)) {
            // it looks the other way
            out.add(st.with(Properties.HORIZONTAL_FACING, st.get(Properties.HORIZONTAL_FACING).getOpposite()));
        }
        Identifier id = Registries.BLOCK.getId(st.getBlock());
        for (DyeColor c : DyeColor.values()) {
            String head = c.asString() + "_";
            if (id.getPath().startsWith(head) && !(c == DyeColor.BLUE && id.getPath().startsWith("blue_ice"))) {
                List<String> others = new ArrayList<>();
                for (int i = 3; i < 12; i++) {
                    others.add(DyeColor.byId((c.getId() + i) % 16).asString() + "_" + id.getPath().substring(head.length()));
                }
                one(out, st, id.getNamespace(), others, random);
                break;
            }
        }
        String[] woods = {"dark_oak", "oak", "spruce", "birch", "jungle", "acacia", "mangrove", "cherry", "crimson", "warped"};
        for (String w : woods) {
            if (id.getPath().contains(w)) {
                List<String> others = new ArrayList<>();
                for (String o : woods) {
                    if (!o.equals(w)) {
                        others.add(id.getPath().replace(w, o));
                    }
                }
                one(out, st, id.getNamespace(), others, random);
                break;
            }
        }
        if (st.isOf(Blocks.CHEST) || st.isOf(Blocks.BARREL)) {
            out.add(HotelBlocks.SUITCASE_LARGE.getDefaultState());
        } else if (st.isOf(Blocks.CRAFTING_TABLE)) {
            out.add(Blocks.CARTOGRAPHY_TABLE.getDefaultState());
        } else if (st.isOf(Blocks.TORCH)) {
            out.add(Blocks.SOUL_TORCH.getDefaultState());
        } else if (st.isOf(Blocks.LANTERN)) {
            out.add(Blocks.SOUL_LANTERN.getDefaultState());
        } else if (st.isOf(Blocks.BOOKSHELF)) {
            out.add(HotelBlocks.WALLPAPERS.get("damask_red").getDefaultState());
        }
        out.removeIf(o -> o == st);
        return out.isEmpty() ? null : out.get(random.nextInt(out.size()));
    }

    /** One of the blocks of these names, of those there are, with all the states of this one that it has too. */
    private static void one(List<BlockState> out, BlockState st, String space, List<String> names, java.util.Random random) {
        List<Identifier> there = new ArrayList<>();
        for (String n : names) {
            if (Registries.BLOCK.containsId(new Identifier(space, n))) {
                there.add(new Identifier(space, n));
            }
        }
        if (!there.isEmpty()) {
            BlockState to = Registries.BLOCK.get(there.get(random.nextInt(there.size()))).getDefaultState();
            for (net.minecraft.state.property.Property<?> p : st.getProperties()) {
                to = same(to, st, p);
            }
            out.add(to);
        }
    }

    private static <T extends Comparable<T>> BlockState same(BlockState to, BlockState st, net.minecraft.state.property.Property<T> p) {
        return to.contains(p) ? to.with(p, st.get(p)) : to;
    }

    private boolean free(BlockPos p) {
        ServerWorld w = this.room.world();
        return w.getBlockState(p).getCollisionShape(w, p).isEmpty() && w.getBlockState(p.up()).getCollisionShape(w, p.up()).isEmpty() && !w.getBlockState(p.down()).getCollisionShape(w, p.down()).isEmpty();
    }

    private boolean within(BlockPos p) {
        BlockPos a = this.room.spot("home").pos(), b = this.room.spot("home_to").pos();
        return p.getX() >= a.getX() && p.getX() <= b.getX() && p.getY() >= a.getY() && p.getY() <= a.getY() + this.up - 1 && p.getZ() >= a.getZ() && p.getZ() <= b.getZ();
    }

    /** The nearest place beside the bed to stand on. */
    private BlockPos beside(BlockPos bed) {
        BlockPos best = null;
        for (BlockPos p : BlockPos.iterate(bed.add(-4, -2, -4), bed.add(4, 2, 4))) {
            if (this.within(p) && this.free(p) && (best == null || p.getSquaredDistance(bed) < best.getSquaredDistance(bed))) {
                best = p.toImmutable();
            }
        }
        return best;
    }

    /** Everything that can be laid a hand on from where one can walk to. */
    private Set<BlockPos> about(BlockPos from) {
        Set<BlockPos> seen = new LinkedHashSet<>();
        for (BlockPos p : this.walk(from)) {
            for (int y = 0; y < 3; y++) {
                for (Direction d : Direction.values()) {
                    BlockPos q = p.up(y).offset(d);
                    if (this.within(q) && !this.room.world().getBlockState(q).isAir()) {
                        seen.add(q);
                    }
                }
            }
        }
        return seen;
    }

    /** Wherever one can walk to from there, the nearest first; through no wall and no door. */
    private Set<BlockPos> walk(BlockPos from) {
        Set<BlockPos> walked = new LinkedHashSet<>();
        Deque<BlockPos> open = new ArrayDeque<>();
        open.add(from);
        walked.add(from);
        while (!open.isEmpty() && walked.size() < 260) {
            BlockPos p = open.poll();
            for (Direction d : Direction.Type.HORIZONTAL) {
                for (int y = -1; y <= 1; y++) {
                    BlockPos q = p.offset(d).up(y);
                    if (this.within(q) && !walked.contains(q) && this.free(q)) {
                        walked.add(q);
                        open.add(q);
                        break;
                    }
                }
            }
        }
        return walked;
    }

    // ------------------------------------------------------------------------------------------------ at home

    @Override
    protected void left(Lodger l) {
        if (l.player() != null && l.room != null && l.room.order > this.room.order) {
            Untrue.solved(l, this.memory != null ? "memory" : "own");
        }
    }

    @Override
    protected void tick() {
        for (Lodger l : this.room.here()) {
            ServerPlayerEntity p = l.player();
            if (l.crossing()) {
                continue;
            }
            // through the curtain, and one is beside one's bed
            if (this.copied && p.getZ() > this.room.at.getZ() + 3.2 && p.getZ() < this.room.at.getZ() + 4.4 && Math.abs(p.getX() - this.room.at.getX() - this.room.plan.sx / 2.0) < 1.2) {
                if (this.stand == null) {
                    // there is nothing to stand on at home: the house shrugs, and shows the way out
                    this.leave(l);
                } else {
                    p.playSound(HotelSounds.CURTAIN, SoundCategory.PLAYERS, 0.8F, 1.0F);
                    l.stay.carry(l, this.room, Vec3d.ofBottomCenter(this.stand), this.self == null ? 0.0F : face(this.stand, this.self.getPos()), HotelNet.CURTAIN, null);
                }
            }
        }
        if (this.stand != null && this.odd == null && this.way == null && this.copied) {
            this.hang();
        }
        if (this.odd != null && this.guesses >= GUESSES && this.room.age % 60 == 0) {
            this.room.sound(this.odd.toCenterPos(), HotelSounds.CREAK, SoundCategory.BLOCKS, 0.9F, 1.4F);
        }
        if (this.way != null && this.way.open) {
            for (Lodger l : this.room.here()) {
                ServerPlayerEntity p = l.player();
                if (!l.crossing() && p.squaredDistanceTo(Vec3d.ofBottomCenter(this.way.pos)) < 0.7) {
                    this.leave(l);
                }
            }
        }
    }

    private static float face(BlockPos from, Vec3d to) {
        Vec3d d = to.subtract(Vec3d.ofBottomCenter(from));
        return (float)(net.minecraft.util.math.MathHelper.atan2(d.z, d.x) * 180.0 / Math.PI) - 90.0F;
    }

    private void leave(Lodger l) {
        Room next = this.room.lane.after(this.room);
        if (next != null) {
            l.player().playSound(HotelSounds.CURTAIN, SoundCategory.PLAYERS, 0.8F, 1.0F);
            l.stay.carry(l, next, Vec3d.ofBottomCenter(next.entrance()), 0.0F, HotelNet.CURTAIN, null);
        }
    }

    /** The way out stands in the middle of the room, by itself, as doors do in dreams: a step or two from the bed, and never on the other side of a wall. */
    private void hang() {
        BlockPos at = this.stand;
        double best = 1.0E9;
        for (BlockPos p : this.walk(this.stand)) {
            // (on the floor rather than on a chest or up a step)
            BlockPos ground = p.down();
            double d = Math.abs(Math.sqrt(p.getSquaredDistance(this.stand)) - 2.4) + 1.6 * Math.abs(p.getY() - this.stand.getY())
                + (this.room.world().getBlockState(ground).isSideSolidFullSquare(this.room.world(), ground, Direction.UP) ? 0.0 : 3.0);
            boolean somebody = this.room.here().stream().anyMatch(l -> l.player().squaredDistanceTo(Vec3d.ofBottomCenter(p)) < 1.6);
            if (!somebody && d < best && this.room.world().getBlockState(p).isAir() && this.room.world().getBlockState(p.up()).isAir()) {
                best = d;
                at = p;
            }
        }
        this.way = this.room.door(at, Direction.fromRotation(face(this.stand, Vec3d.ofBottomCenter(at))), RoomDoor.Role.SIDE, this.room.exit.number);
        this.way.hang(Garden.leaf(this.room).with(DoorBlock.HINGE, net.minecraft.block.enums.DoorHinge.LEFT));
        this.way.glow = true;
        this.way.show();
        this.way.sound(HotelSounds.DOOR_CLOSES, 1.0F, 1.0F);
    }

    @Override
    protected boolean used(Lodger l, BlockPos pos, BlockState state, BlockHitResult hit, Hand hand) {
        if (!this.within(pos) || this.odd == null) {
            return false;
        }
        if (pos.equals(this.odd)) {
            this.room.set(this.odd, this.right);
            this.room.sound(pos.toCenterPos(), HotelSounds.RIGHT, SoundCategory.AMBIENT, 1.0F, 1.0F);
            this.odd = null;
            this.found = this.room.age;
            this.hang();
            return true;
        }
        if (this.room.age - this.found > 12 && !(state.getBlock() instanceof BedBlock)) {
            this.found = this.room.age;
            this.guesses++;
            this.room.sound(pos.toCenterPos(), HotelSounds.WRONG, SoundCategory.AMBIENT, 0.5F, 1.2F);
            Tremble.fright(l, 5.0F);
        }
        return true;
    }

    public BlockPos odd() {
        return this.odd;
    }

    public RoomDoor way() {
        return this.way;
    }

    public boolean copied() {
        return this.copied;
    }

    public BlockPos stand() {
        return this.stand;
    }
}
