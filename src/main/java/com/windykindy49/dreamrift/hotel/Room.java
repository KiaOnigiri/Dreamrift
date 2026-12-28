package com.windykindy49.dreamrift.hotel;

import com.windykindy49.dreamrift.hotel.block.Connects;
import com.windykindy49.dreamrift.hotel.block.HotelDoorBlock;
import com.windykindy49.dreamrift.hotel.block.HotelLamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.PaneBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.entity.Entity;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** One room as it stands tonight: a plan, dressed, laid at a place, with its doors, its hiding places and whoever runs it. */
public final class Room {
    /** A spot of the plan where it came to be in the world. */
    public record Place(BlockPos pos, Direction facing, String arg) {
        public Vec3d floor() {
            return Vec3d.ofBottomCenter(this.pos);
        }
    }

    public final Stay stay;
    /** The chain it is a link of; null for the lobby and the landings, which belong to the whole company. */
    public final Lane lane;
    public final int order, number;
    public final RoomPlan plan;
    public final Decor decor;
    public final boolean flip;
    /** Its lowest corner. */
    public final BlockPos at;
    public final RoomKind kind;
    public final Random random;
    public final List<RoomDoor> doors = new ArrayList<>();
    /** The door that leads on; null if this room has none of its own. */
    public RoomDoor exit;
    public final List<BlockPos> lamps = new ArrayList<>();
    /** What stands in the room that can be looked into, and what is in it. */
    public final Map<BlockPos, Stash> stashes = new HashMap<>();
    public final List<Unseen.Watch> watches = new ArrayList<>();
    /** Who of the staff is to come here tonight, "" for nobody. */
    public String visitor = "";
    /** When they are to come, by the age of the room; and what has been set going. */
    public int visitAt = -1;
    public com.windykindy49.dreamrift.hotel.room.Staff.Run run, also;
    /** Whoever is at the door with a supper, or is thought to be; null as long as nobody has come. */
    RoomService service;
    /** What is untrue here besides the room's own; only beyond the hundredth number. */
    public final List<com.windykindy49.dreamrift.hotel.wing.Twist> twists = new ArrayList<>();
    /** Whether the way on is locked and the key lies here. */
    public boolean wantsKey;
    /** The night on which this room was gone through before, if it is one of yesterday's; and whose rule out of the Book of fears holds in it, "" for none. */
    public Trace.Visit past;
    public String fear = "";
    /** If its lamps burn only where somebody has been: whoever sees to that. */
    public com.windykindy49.dreamrift.hotel.room.Trail trail;
    /** On the last floor: what the home of a guest looks like, which this room is dressed in more and more; null elsewhere. */
    public HomeLook home;
    /** What it has been drawn with. */
    public final long seed;
    boolean ready, visited, closed;
    /** Ticks somebody has been in it. */
    public int age;
    private Works.Job build;
    private final List<BlockPos> joints = new ArrayList<>();
    /** Lamps that are to be lit once more, and how long the room has stood. */
    private final List<BlockPos> again = new ArrayList<>();
    private int stood;

    Room(Stay stay, Lane lane, int order, int number, RoomPlan plan, Decor decor, boolean flip, BlockPos at, long seed) {
        this.stay = stay;
        this.lane = lane;
        this.order = order;
        this.number = number;
        this.plan = plan;
        this.decor = decor;
        this.flip = flip;
        this.at = at;
        this.seed = seed;
        this.random = new Random(seed);
        if (net.minecraft.util.JsonHelper.getString(plan.args, "lamps", "").equals("trail")) {
            this.trail = new com.windykindy49.dreamrift.hotel.room.Trail(this);
        }
        this.kind = RoomKinds.create(plan.kind);
        this.kind.room = this;
    }

    public ServerWorld world() {
        return this.stay.world;
    }

    void twist(FloorPlan.Choice c) {
        if (c != null && c.plan == this.plan) {
            com.windykindy49.dreamrift.hotel.wing.Twists.put(this, c.twists);
        }
    }

    int[] box() {
        return new int[]{this.at.getX(), this.at.getY(), this.at.getZ(), this.at.getX() + this.plan.sx - 1, this.at.getY() + this.plan.sy - 1, this.at.getZ() + this.plan.sz - 1};
    }

    /** All of the room but its far wall: that one stays standing as the back of the next room, and goes with it. */
    int[] body() {
        int[] b = this.box();
        b[5]--;
        return b;
    }

    int[] wall() {
        int[] b = this.box();
        b[2] = b[5];
        return b;
    }

    public Box space() {
        return new Box(this.at.getX(), this.at.getY(), this.at.getZ(), this.at.getX() + this.plan.sx, this.at.getY() + this.plan.sy, this.at.getZ() + this.plan.sz);
    }

    public boolean contains(Vec3d p) {
        return p.x >= this.at.getX() && p.x < this.at.getX() + this.plan.sx && p.y >= this.at.getY() - 1.0 && p.y < this.at.getY() + this.plan.sy && p.z >= this.at.getZ()
            && p.z < this.at.getZ() + this.plan.sz;
    }

    /** Whether a cell lies between the walls of the room, and not in them or behind them. */
    public boolean within(BlockPos p) {
        return p.getX() > this.at.getX() && p.getX() < this.at.getX() + this.plan.sx - 1 && p.getY() >= this.at.getY() && p.getY() < this.at.getY() + this.plan.sy && p.getZ() > this.at.getZ()
            && p.getZ() < this.at.getZ() + this.plan.sz - 1;
    }

    // ------------------------------------------------------------------------------------------------ from the plan to the world

    public BlockPos pos(int x, int y, int z) {
        return this.at.add(this.flip ? this.plan.sx - 1 - x : x, y, z);
    }

    public Direction turn(Direction d) {
        return this.flip && d.getAxis() == Direction.Axis.X ? d.getOpposite() : d;
    }

    public List<Place> spots(String id) {
        List<Place> out = new ArrayList<>();
        for (RoomPlan.Spot s : this.plan.spots) {
            if (s.id().equals(id)) {
                out.add(new Place(this.pos(s.x(), s.y(), s.z()), this.turn(s.facing()), s.arg()));
            }
        }
        return out;
    }

    /** The first spot of this name, or null. */
    public Place spot(String id) {
        List<Place> all = this.spots(id);
        return all.isEmpty() ? null : all.get(0);
    }

    /** The place just inside the way in. */
    public BlockPos entrance() {
        RoomPlan.Spot s = this.plan.in;
        return s == null ? this.at.add(this.plan.sx / 2, 1, 1) : this.pos(s.x(), s.y(), s.z() + 1);
    }

    // ------------------------------------------------------------------------------------------------ building

    private static final class Build extends Works.Job {
        private final Room room;
        private int cell;

        Build(Room room) {
            super(room.box());
            this.room = room;
        }

        @Override
        int work(ServerWorld world, int budget) {
            RoomPlan plan = this.room.plan;
            int did = 0, looked = 0;
            if (this.cell == 0) {
                // a server that went down in the middle of a night may have kept what stood here and forgotten that it did
                Works.sweep(world, this.box);
            }
            while (this.cell < plan.cells.length && did < budget && looked < budget * 20L) {
                int i = this.cell++;
                looked++;
                short c = plan.cells[i];
                BlockState st = c == 0 ? null : this.room.decor.state(plan.palette[c]);
                BlockPos p = this.room.pos(i % plan.sx, i / (plan.sx * plan.sz), i / plan.sx % plan.sz);
                if (this.room.home != null && st != null) {
                    st = this.room.home.dress(st, plan.palette[c], i % plan.sx, i / (plan.sx * plan.sz), i / plan.sx % plan.sz, this.room.number, this.room.seed);
                }
                if (st == null || st.isAir()) {
                    if (!world.getBlockState(p).isAir()) {
                        world.setBlockState(p, Works.air(), Works.FLAGS);
                        did++;
                    }
                    continue;
                }
                if (this.room.flip) {
                    st = st.mirror(BlockMirror.FRONT_BACK);
                }
                if (st.getBlock() instanceof HotelLamp) {
                    this.room.lamps.add(p.toImmutable());
                    if (this.room.trail != null && HotelLamp.lit(st, false) != st) {
                        this.room.trail.out(p.toImmutable(), 0);
                        st = HotelLamp.lit(st, false);
                    }
                    if (world.getBlockState(p) == st && HotelLamp.lit(st, false) != st) {
                        // the very lamp that a crash has left here: set again it would light nothing, on neither side. It is put out, and lit when that has been seen
                        this.room.again.add(p.toImmutable());
                        st = HotelLamp.lit(st, false);
                    }
                }
                world.setBlockState(p, st, Works.FLAGS);
                if (joins(st)) {
                    this.room.joints.add(p.toImmutable());
                }
                net.minecraft.nbt.NbtCompound kept = plan.kept.get(i);
                if (Stash.holds(st) || kept != null && Stash.kept(world, p, kept)) {
                    this.room.stashes.put(p.toImmutable(), new Stash(this.room, p.toImmutable(), kept));
                } else if (kept != null && world.getBlockEntity(p) != null) {
                    // the words on a sign, the pattern of a banner, whose head it is
                    world.getBlockEntity(p).readNbt(kept.copy());
                    world.getBlockEntity(p).markDirty();
                }
                did++;
            }
            if (this.cell >= plan.cells.length) {
                this.done = true;
                this.room.finish();
            }
            return did + looked / 20;
        }
    }

    /** Puts up something small that is no room of its own, at once. The lamps of it are added to the list. */
    public static void lay(ServerWorld world, RoomPlan plan, Decor decor, BlockPos at, List<BlockPos> lamps) {
        List<BlockPos> joints = new ArrayList<>();
        for (int i = 0; i < plan.cells.length; i++) {
            BlockState st = plan.cells[i] == 0 ? null : decor.state(plan.palette[plan.cells[i]]);
            if (st == null || st.isAir()) {
                continue;
            }
            BlockPos p = at.add(i % plan.sx, i / (plan.sx * plan.sz), i / plan.sx % plan.sz);
            world.setBlockState(p, st, Works.FLAGS);
            if (st.getBlock() instanceof HotelLamp) {
                lamps.add(p);
            }
            if (joins(st)) {
                joints.add(p);
            }
        }
        for (BlockPos p : joints) {
            world.setBlockState(p, joined(world, p), Works.FLAGS);
        }
    }

    /** Whether how a block looks hangs on what stands beside it: the house's own that run along a wall, and the game's fences, panes and stairs. */
    static boolean joins(BlockState st) {
        return st.getBlock() instanceof Connects || st.getBlock() instanceof FenceBlock || st.getBlock() instanceof PaneBlock || st.getBlock() instanceof WallBlock || st.getBlock() instanceof StairsBlock;
    }

    /** The block that stands here, as it is beside its neighbours (nothing that is laid in the hotel tells them of itself). */
    static BlockState joined(ServerWorld world, BlockPos p) {
        BlockState st = world.getBlockState(p);
        return st.getBlock() instanceof Connects c ? c.connected(st, world, p) : joins(st) ? Block.postProcessState(st, world, p) : st;
    }

    /** Has the builders put the room up; with {@code now}, at once. */
    void build(boolean now) {
        if (this.build == null && !this.ready) {
            HotelState state = HotelState.of(this.world().getServer());
            for (Works.Job job : Works.touching(this.box())) {
                Works.finish(this.world(), job);
                state.cleared(job.box);
            }
            if (this.lane == null) {
                state.standing(this.box());
            } else {
                state.standing(this.body());
                state.standing(this.wall());
            }
            Works.hold(this.world(), this.box());
            this.build = new Build(this);
            Works.addFirst(this.build);
        }
        if (now && !this.ready) {
            Works.finish(this.world(), this.build);
        }
    }

    public boolean ready() {
        return this.ready;
    }

    /** Whether it is over: being taken down, or gone. */
    public boolean closed() {
        return this.closed;
    }

    private void finish() {
        for (BlockPos p : this.joints) {
            BlockState to = joined(this.world(), p);
            if (to != this.world().getBlockState(p)) {
                this.world().setBlockState(p, to, Works.FLAGS);
            }
        }
        this.joints.clear();
        // the way on
        RoomPlan.Spot out = this.plan.out;
        if (out != null && !this.plan.kind.equals("passage")) {
            // (it may hang before the end of the room, with a passage behind it)
            RoomPlan.Spot at = this.plan.spot("exit_door") != null ? this.plan.spot("exit_door") : out;
            this.exit = this.door(this.pos(at.x(), at.y(), at.z()), Direction.SOUTH, RoomDoor.Role.ON, this.stay.says(this));
        }
        for (Place p : this.spots("shut")) {
            // (a door may bear the number of the room itself)
            this.door(p.pos, p.facing, RoomDoor.Role.SHUT, p.arg.equals("=") ? Integer.toString(this.number) : Further.sign(this.number, p.arg));
        }
        for (RoomShape.Folk f : this.plan.folk) {
            this.lodge(f);
        }
        Stash.fill(this);
        this.kind.built();
        if (this.wantsKey && this.exit != null) {
            Stash.hideKey(this);
        }
        com.windykindy49.dreamrift.hotel.room.Staff.settle(this);
        com.windykindy49.dreamrift.hotel.room.Yesterday.settle(this);
        com.windykindy49.dreamrift.hotel.room.Fears.settle(this);
        com.windykindy49.dreamrift.hotel.room.Yours.settle(this);
        com.windykindy49.dreamrift.hotel.room.Luggage.settle(this);
        com.windykindy49.dreamrift.hotel.wing.Wing.built(this);
        for (RoomDoor d : this.doors) {
            d.show();
        }
        this.ready = true;
    }

    /** Whatever was in a structure that is no block is in the room: a picture on its nail, a thing in a frame, whoever stands there. */
    private void lodge(RoomShape.Folk f) {
        net.minecraft.nbt.NbtCompound n = f.nbt().copy();
        n.remove("UUID");
        Vec3d at = new Vec3d(this.at.getX() + (this.flip ? this.plan.sx - f.at().x : f.at().x), this.at.getY() + f.at().y, this.at.getZ() + f.at().z);
        net.minecraft.nbt.NbtList pos = new net.minecraft.nbt.NbtList();
        for (double d : new double[]{at.x, at.y, at.z}) {
            pos.add(net.minecraft.nbt.NbtDouble.of(d));
        }
        n.put("Pos", pos);
        // (what hangs on a wall remembers the block it hung in, and complains when that is somewhere else)
        BlockPos in = BlockPos.ofFloored(at);
        n.putInt("TileX", in.getX());
        n.putInt("TileY", in.getY());
        n.putInt("TileZ", in.getZ());
        net.minecraft.entity.EntityType.getEntityFromNbt(n, this.world()).ifPresent(e -> {
            e.refreshPositionAndAngles(at.x, at.y, at.z, this.flip ? e.applyMirror(BlockMirror.FRONT_BACK) : e.getYaw(), e.getPitch());
            if (e instanceof net.minecraft.entity.mob.MobEntity mob) {
                mob.setPersistent();
            }
            this.world().spawnEntityAndPassengers(e);
        });
    }

    /** Hangs a door in this room's own wood. */
    public RoomDoor door(BlockPos pos, Direction facing, RoomDoor.Role role, String number) {
        RoomDoor d = new RoomDoor(this, pos, facing, role, number);
        this.doors.add(d);
        Block kind = Registries.BLOCK.get(new Identifier("dreamrift", "hotel_door_" + this.decor.value("door")));
        d.hang(kind instanceof HotelDoorBlock ? kind : HotelBlocks.DOOR_MAHOGANY, this.flip ? DoorHinge.RIGHT : DoorHinge.LEFT);
        return d;
    }

    public RoomDoor doorAt(BlockPos pos) {
        for (RoomDoor d : this.doors) {
            if (d.hangs() && (d.pos.equals(pos) || d.pos.up().equals(pos))) {
                return d;
            }
        }
        return null;
    }

    /** Has it taken down. The room itself is over from this moment. */
    void raze(boolean whole) {
        if (this.closed) {
            return;
        }
        this.closed = true;
        com.windykindy49.dreamrift.hotel.room.Fears.forget(this);
        com.windykindy49.dreamrift.hotel.room.Yours.forget(this);
        this.kind.closed();
        this.twists.forEach(t -> t.closed());
        if (this.service != null) {
            this.service.end();
        }
        if (this.build != null && !this.ready) {
            this.build.done = true;
        }
        if (this.lane == null || whole) {
            Works.add(new Works.Clear(this.box()));
        } else {
            Works.add(new Works.Clear(this.body()));
        }
    }

    // ------------------------------------------------------------------------------------------------ for whoever runs it

    /** Whoever has come to the door of this room with a supper; null if nobody has. */
    public RoomService service() {
        return this.service;
    }

    public List<Lodger> here() {
        List<Lodger> out = new ArrayList<>();
        for (Lodger l : this.stay.lodgers.values()) {
            if (l.room == this && l.player() != null) {
                out.add(l);
            }
        }
        return out;
    }

    /** Watches a box of the room for as long as the room stands: whether anybody has it before their eyes. */
    public Unseen.Watch watch(Box box) {
        Unseen.Watch w = new Unseen.Watch(this, box);
        this.watches.add(w);
        return w;
    }

    public void sound(Vec3d at, SoundEvent sound, SoundCategory category, float volume, float pitch) {
        this.world().playSound(null, at.x, at.y, at.z, sound, category, volume, pitch);
    }

    public void set(BlockPos pos, BlockState st) {
        this.world().setBlockState(pos, st, Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
    }

    /** Puts one of the hotel's own into the room. */
    public <T extends Entity> T spawn(net.minecraft.entity.EntityType<T> type, Vec3d at, float yaw) {
        T e = type.create(this.world());
        if (e == null) {
            return null;
        }
        e.refreshPositionAndAngles(at.x, at.y, at.z, yaw, 0.0F);
        if (e instanceof net.minecraft.entity.mob.MobEntity mob) {
            mob.setPersistent();
            mob.setHeadYaw(yaw);
            mob.setBodyYaw(yaw);
        }
        this.world().spawnEntity(e);
        return e;
    }

    /** Every tick the room stands, whoever is in it. */
    void stands() {
        if (!this.again.isEmpty() && ++this.stood > 4) {
            this.again.forEach(p -> this.light(p, true));
            this.again.clear();
        }
        if (this.trail != null) {
            this.trail.tick();
        }
    }

    /** All the lamps of the room, on or off. */
    public void light(boolean on) {
        for (BlockPos p : this.lamps) {
            this.light(p, on);
        }
    }

    public void light(BlockPos p, boolean on) {
        BlockState st = this.world().getBlockState(p);
        if (st.getBlock() instanceof HotelLamp) {
            BlockState to = HotelLamp.lit(st, on);
            if (to != st) {
                this.world().setBlockState(p, to, Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            }
        }
    }

    /** Gives a found thing to the guest: into the hands if there is room, else at their feet. */
    public void give(ServerPlayerEntity player, net.minecraft.item.ItemStack stack) {
        if (!player.getInventory().insertStack(stack) && !stack.isEmpty()) {
            net.minecraft.entity.ItemEntity drop = player.dropItem(stack, false);
            if (drop != null) {
                drop.resetPickupDelay();
            }
        }
    }

    @Override
    public String toString() {
        return this.plan.name() + "#" + this.number + (this.lane == null ? "" : "@" + this.lane.index + "." + this.order);
    }
}
