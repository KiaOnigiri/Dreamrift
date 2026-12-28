package com.windykindy49.dreamrift.hotel.own;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.fabricmc.fabric.api.dimension.v1.FabricDimensions;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ChunkTicketType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.TeleportTarget;

import com.windykindy49.dreamrift.core.SleepManager;

/**
 * A door of one's own while a key is turned in it: it and the door on the inside of the number are one door then, and stand open together. Whoever walks through the one
 * comes out of the other in the same step. It is an ordinary door again as soon as nobody is in the way.
 */
final class Gate {
    /** The ground at both ends, for as long as the door stands open. */
    private static final ChunkTicketType<ChunkPos> HELD = ChunkTicketType.create("dreamrift_own_room", Comparator.comparingLong(ChunkPos::toLong), 60);
    /** How long it waits for the ground at the other end, how long it stands open when nobody goes, and when somebody has gone; in ticks. */
    static int PATIENCE = 200, STANDS = 100, BEHIND = 24;
    /** So near to the door somebody is before it who may still go through; and so near whoever has gone through already is in its way. */
    private static final double NEAR = 1.9, WITHIN = 0.95;
    /** From how far off the others see it stand open. */
    private static final double SEEN = 48.0;
    private static final List<Gate> ALL = new ArrayList<>();
    private static int next = 1;

    final int id = next++;
    final Suite suite;
    final Own.Place place;
    /** The way one walks who comes in, and how far one is turned by it. */
    final Direction in;
    private final float turn;
    private final UUID by;
    /** Whether it is opened from within. */
    private final boolean within;
    /** Whether it is the way of those who have been up to the thousandth number: out by another of one's doors than the one one came by. */
    private final boolean service;
    boolean open;
    private boolean passed, over;
    private int ticks, idle;
    private Sight room, yard;
    private final Set<UUID> told = new HashSet<>(), light = new HashSet<>(), gone = new HashSet<>();
    private Map<Integer, Vec3d> outside = new HashMap<>(), inside = new HashMap<>();

    private Gate(Own.Place place, Direction in, ServerPlayerEntity by, boolean within, boolean service) {
        this.suite = place.suite();
        this.place = place;
        this.in = in;
        this.turn = MathHelper.wrapDegrees(Direction.SOUTH.asRotation() - in.asRotation());
        this.by = by.getUuid();
        this.within = within;
        this.service = service;
    }

    // ------------------------------------------------------------------------------------------------ all of them

    static Collection<Gate> all() {
        return ALL;
    }

    static Gate of(Suite s) {
        for (Gate g : ALL) {
            if (g.suite == s) {
                return g;
            }
        }
        return null;
    }

    static Gate at(ServerWorld world, BlockPos door) {
        for (Gate g : ALL) {
            if (g.place.world() == world && g.place.pos().equals(door)) {
                return g;
            }
        }
        return null;
    }

    /** A key is turned, or the door is tried from within: it gives as soon as there is something behind it. */
    static void ask(Own.Place place, Direction in, ServerPlayerEntity by, boolean within, boolean service) {
        Gate now = of(place.suite());
        if (now != null) {
            if (now.place.pos().equals(place.pos()) && now.place.world() == place.world() && now.in == in) {
                return;
            }
            // the number has one door on its inside: it leads to one place at a time
            now.close(true);
        }
        Gate g = new Gate(place, in, by, within, service);
        ALL.add(g);
        g.hold();
        g.tick();
    }

    static void tickAll() {
        for (Gate g : new ArrayList<>(ALL)) {
            g.tick();
        }
        ALL.removeIf(g -> g.over);
    }

    static void closeAll() {
        for (Gate g : new ArrayList<>(ALL)) {
            g.close(false);
        }
        ALL.clear();
    }

    // ------------------------------------------------------------------------------------------------ the ground

    private ServerWorld room() {
        return Own.world(this.place.world().getServer());
    }

    private void hold() {
        int[] b = this.suite.shell(Math.max(this.suite.size, Math.max(0, this.suite.laid)));
        ServerWorld room = this.room();
        for (int cx = b[0] >> 4; cx <= b[3] >> 4; cx++) {
            for (int cz = b[2] >> 4; cz <= b[5] >> 4; cz++) {
                room.getChunkManager().addTicket(HELD, new ChunkPos(cx, cz), 1, new ChunkPos(cx, cz));
            }
        }
        ChunkPos at = new ChunkPos(this.place.pos());
        this.place.world().getChunkManager().addTicket(HELD, at, this.within ? 4 : 3, at);
    }

    /** What of the world before the door is told to those inside. */
    private int[] before() {
        Direction out = this.in.getOpposite(), right = out.rotateYClockwise();
        BlockPos d = this.place.pos(), a = d.offset(out, Sight.AHEAD).offset(right, Sight.ASIDE), b = d.offset(out, -Sight.BEHIND).offset(right, -Sight.ASIDE);
        return new int[]{Math.min(a.getX(), b.getX()), 0, Math.min(a.getZ(), b.getZ()), Math.max(a.getX(), b.getX()), 0, Math.max(a.getZ(), b.getZ())};
    }

    private boolean ready() {
        // (the number itself has to be there, as large as it is to be, or as it is for as long as somebody is inside or nobody knows how to make it larger; of the world outside what is near is enough when it takes too long)
        return Own.fitted(this.suite) && (this.suite.laid == this.suite.size || Own.lodges(this.suite) || !Fitters.can(this.suite)) && Sight.there(this.room(), this.suite.shell(this.suite.laid))
            && this.place.world().getChunkManager().getWorldChunk(this.place.pos().getX() >> 4, this.place.pos().getZ() >> 4) != null && (this.ticks > 40 || Sight.there(this.place.world(), this.before()));
    }

    // ------------------------------------------------------------------------------------------------ open and shut

    private void tick() {
        if (this.over) {
            return;
        }
        this.ticks++;
        if (this.ticks % 20 == 0) {
            this.hold();
        }
        if (!this.open) {
            Own.fit(this.suite);
            ServerPlayerEntity p = this.place.world().getServer().getPlayerManager().getPlayer(this.by);
            if (p == null || this.ticks > PATIENCE || !this.waits(p)) {
                this.over = true;
            } else if (this.ready()) {
                this.open();
            }
            return;
        }
        if (!(this.place.world().getBlockState(this.place.pos()).getBlock() instanceof DoorBlock)) {
            // (what becomes of those inside is seen to by whoever has noticed that the door is gone)
            this.close(false);
            return;
        }
        if (!Own.night(this.place.world().getServer())) {
            // there is no thirteenth hour any more: it falls shut, whoever stands before it
            this.close(true);
            return;
        }
        this.tell();
        boolean near = this.watch(this.place.world(), this.place.pos(), this.in, true);
        near |= this.watch(this.room(), this.suite.door(), Direction.SOUTH, false);
        this.idle = near ? 0 : this.idle + 1;
        if (this.over) {
            return;
        }
        if (this.idle > (this.passed ? BEHIND : STANDS)) {
            this.close(true);
        }
    }

    /** Whoever has turned the key is still there and wants to go in, or out. */
    private boolean waits(ServerPlayerEntity p) {
        Vec3d at = Vec3d.ofBottomCenter(this.within ? this.suite.door() : this.place.pos());
        return p.getWorld() == (this.within ? this.room() : this.place.world()) && p.squaredDistanceTo(at) < 64.0;
    }

    private void open() {
        this.open = true;
        this.ticks = 0;
        ServerWorld world = this.place.world(), room = this.room();
        BlockPos pos = this.place.pos(), door = this.suite.door();
        BlockState st = world.getBlockState(pos);
        if (!(st.getBlock() instanceof DoorBlock leaf)) {
            this.over = true;
            return;
        }
        Fitters.mend(this.suite, room);
        // the inner side is that of this very door, hung the same way as seen by whoever comes through
        wear(room, door, st, this.in, this.suite, true);
        this.room = Sight.room(room, this.suite);
        this.yard = Sight.yard(world, pos, this.in.getOpposite());
        this.tell();
        if (!st.get(DoorBlock.OPEN)) {
            leaf.setOpen(null, world, st, pos, true);
        }
        world.playSound(null, pos, OwnThings.OPENS, SoundCategory.BLOCKS, 0.9F, 1.0F);
        room.playSound(null, door, OwnThings.OPENS, SoundCategory.BLOCKS, 0.9F, 1.0F);
        Own.lodged(this.suite);
    }

    /** Makes the door on the inside look like the one outside. */
    static void wear(ServerWorld room, BlockPos door, BlockState outer, Direction in, Suite s, boolean open) {
        BlockState look = outer.with(DoorBlock.OPEN, false).with(DoorBlock.POWERED, false).with(DoorBlock.HALF, DoubleBlockHalf.LOWER);
        BlockState st = OwnThings.DOOR.getDefaultState().with(DoorBlock.FACING, outer.get(DoorBlock.FACING) == in ? Direction.SOUTH : Direction.NORTH).with(DoorBlock.HINGE, outer.get(DoorBlock.HINGE)).with(DoorBlock.OPEN, open);
        set(room, door, st);
        if (room.getBlockEntity(door) instanceof InnerDoor.Leaf l) {
            l.wear(look, Integer.toString(s.number));
        }
    }

    private static void set(ServerWorld room, BlockPos door, BlockState st) {
        room.setBlockState(door, st.with(DoorBlock.HALF, DoubleBlockHalf.LOWER), Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.REDRAW_ON_MAIN_THREAD);
        room.setBlockState(door.up(), st.with(DoorBlock.HALF, DoubleBlockHalf.UPPER), Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.REDRAW_ON_MAIN_THREAD);
    }

    /** It falls shut, and is a door like any other again. */
    void close(boolean heard) {
        if (this.over) {
            return;
        }
        this.over = true;
        if (!this.open) {
            return;
        }
        this.open = false;
        ServerWorld world = this.place.world(), room = this.room();
        for (UUID id : this.told) {
            ServerPlayerEntity p = world.getServer().getPlayerManager().getPlayer(id);
            if (p != null) {
                OwnNet.shut(p, this.id);
            }
        }
        BlockPos pos = this.place.pos(), door = this.suite.door();
        if (world.getChunkManager().getWorldChunk(pos.getX() >> 4, pos.getZ() >> 4) != null) {
            BlockState st = world.getBlockState(pos);
            if (st.getBlock() instanceof DoorBlock leaf && st.get(DoorBlock.OPEN)) {
                leaf.setOpen(null, world, st, pos, false);
            }
            if (heard) {
                world.playSound(null, pos, OwnThings.SHUTS, SoundCategory.BLOCKS, 0.9F, 1.0F);
            }
        }
        if (room != null && room.getChunkManager().getWorldChunk(door.getX() >> 4, door.getZ() >> 4) != null) {
            BlockState st = room.getBlockState(door);
            if (st.isOf(OwnThings.DOOR)) {
                set(room, door, st.with(DoorBlock.OPEN, false));
            }
            if (heard) {
                room.playSound(null, door, OwnThings.SHUTS, SoundCategory.BLOCKS, 0.9F, 1.0F);
            }
        }
        Own.lodged(this.suite);
    }

    /** Those who see it stand open learn what is behind it: whoever may go in sees it, everybody else sees that there is light. */
    private void tell() {
        for (boolean out : new boolean[]{true, false}) {
            ServerWorld w = out ? this.place.world() : this.room();
            BlockPos at = out ? this.place.pos() : this.suite.door();
            for (ServerPlayerEntity p : w.getPlayers()) {
                if (p.squaredDistanceTo(at.toCenterPos()) > SEEN * SEEN || !this.told.add(p.getUuid())) {
                    continue;
                }
                boolean may = this.may(p, out);
                if (may) {
                    OwnNet.sight(p, this.room);
                    OwnNet.sight(p, this.yard);
                } else {
                    this.light.add(p.getUuid());
                }
                OwnNet.open(p, this.id, this.place.world().getRegistryKey(), this.place.pos(), this.in, this.suite.door(), may ? this.room.id : 0, may ? this.yard.id : 0);
            }
        }
    }

    /** Whether this one may go through: into the number by a key to it, out of it by the door they came by. */
    private boolean may(ServerPlayerEntity p, boolean outer) {
        if (outer) {
            return Own.may(p, this.suite);
        }
        Suite.Visit v = Own.visit(p, this.suite);
        return v != null && (v.door.equals(this.place.pos()) && v.world.equals(Own.id(this.place.world())) || this.service && p.getUuid().equals(this.by));
    }

    // ------------------------------------------------------------------------------------------------ through it

    /** A way as it is after a turn to the right by so many degrees. */
    static Vec3d turned(Vec3d v, float degrees) {
        double a = Math.toRadians(degrees), c = Math.cos(a), s = Math.sin(a);
        return new Vec3d(v.x * c - v.z * s, v.y, v.x * s + v.z * c);
    }

    private static Vec3d middle(BlockPos door) {
        return new Vec3d(door.getX() + 0.5, door.getY(), door.getZ() + 0.5);
    }

    /** Whether the way from one point to another, both seen from the threshold, goes through the opening in this direction. */
    private static boolean crosses(Vec3d a, Vec3d b, Direction f) {
        double sa = a.x * f.getOffsetX() + a.z * f.getOffsetZ(), sb = b.x * f.getOffsetX() + b.z * f.getOffsetZ();
        if (sa >= 0.0 || sb < 0.0) {
            return false;
        }
        Vec3d p = a.lerp(b, sa / (sa - sb));
        return Math.abs(p.x * f.getOffsetZ() - p.z * f.getOffsetX()) < 0.56 && p.y > -0.6 && p.y < 1.6;
    }

    /** Looks at everybody near one of the two ends; {@code in} is the way into the number there. Returns whether somebody is about to go through. */
    private boolean watch(ServerWorld w, BlockPos door, Direction in, boolean outer) {
        Vec3d m = middle(door);
        Map<Integer, Vec3d> before = outer ? this.outside : this.inside, now = new HashMap<>();
        Direction way = outer ? in : in.getOpposite();
        boolean near = false;
        for (Entity e : w.getOtherEntities(null, new Box(door).stretch(0.0, 1.0, 0.0).expand(4.0, 1.0, 4.0), e -> !e.isSpectator() && !e.hasVehicle() && !e.hasPassengers() && (e instanceof PlayerEntity || e instanceof ItemEntity))) {
            Vec3d at = e.getPos(), from = before.get(e.getId());
            if (from == null && !(e instanceof PlayerEntity)) {
                from = new Vec3d(e.prevX, e.prevY, e.prevZ);
            }
            boolean through = from != null && crosses(from.subtract(m), at.subtract(m), way);
            if (e instanceof ServerPlayerEntity p) {
                boolean may = this.may(p, outer);
                if (may && p.isAlive() && !p.isSleeping()) {
                    if (outer && Own.struck(p) && p.squaredDistanceTo(m) < NEAR * NEAR) {
                        // not out of a fight
                        this.close(true);
                        return false;
                    }
                    double reach = this.gone.contains(p.getUuid()) ? WITHIN : NEAR;
                    near |= p.squaredDistanceTo(m) < reach * reach;
                    if (through) {
                        this.pass(p, at.subtract(m), outer);
                        near = true;
                        continue;
                    }
                } else if (through) {
                    // whoever has no key gets no farther than the threshold; and out of a number everybody goes by the door they came by
                    p.requestTeleport(from.x, from.y, from.z);
                    p.setVelocity(new Vec3d(-way.getOffsetX() * 0.25, 0.05, -way.getOffsetZ() * 0.25));
                    p.velocityModified = true;
                    w.playSound(null, door, OwnThings.STUCK, SoundCategory.BLOCKS, 0.7F, 1.2F);
                    now.put(e.getId(), from);
                    continue;
                }
            } else if (through && e instanceof ItemEntity item && this.place.kind() == Own.Kind.TRUE) {
                // what is thrown through the door lies on the other side
                Vec3d to = this.over(at.subtract(m), outer);
                Entity there = FabricDimensions.teleport(item, outer ? this.room() : this.place.world(), new TeleportTarget(to, turned(item.getVelocity(), outer ? this.turn : -this.turn), item.getYaw(), item.getPitch()));
                if (there != null) {
                    (outer ? this.inside : this.outside).put(there.getId(), to);
                }
                continue;
            }
            now.put(e.getId(), at);
        }
        if (outer) {
            this.outside = now;
        } else {
            now.putAll(this.come);
            this.come.clear();
            this.inside = now;
        }
        return near;
    }

    /** Who has come in this very tick, and where they were set down. */
    private final Map<Integer, Vec3d> come = new HashMap<>();

    /** Where somebody is on the other side who is here, seen from the middle of the threshold. */
    private Vec3d over(Vec3d rel, boolean outer) {
        return middle(outer ? this.suite.door() : this.place.pos()).add(turned(rel, outer ? this.turn : -this.turn));
    }

    private void pass(ServerPlayerEntity p, Vec3d rel, boolean outer) {
        Vec3d to = this.over(rel, outer);
        float yaw = MathHelper.wrapDegrees(p.getYaw() + (outer ? this.turn : -this.turn));
        ServerWorld from = p.getServerWorld();
        boolean asleep = SleepManager.isAsleep(p);
        List<MobEntity> along = asleep ? List.of() : from.getEntitiesByClass(MobEntity.class, new Box(p.getBlockPos()).expand(6.0, 3.0, 6.0), m -> with(m, p));
        this.passed = true;
        this.gone.add(p.getUuid());
        if (!this.told.contains(p.getUuid())) {
            this.tell();
        }
        OwnNet.cross(p, this.id, outer);
        if (outer) {
            Own.in(p, this.place, this.in, to, yaw);
        } else {
            Own.out(p, this.suite, this.place.world(), to, yaw, this.service);
        }
        (outer ? this.come : this.outside).put(p.getId(), to);
        // the animals that are with them come after, a step behind
        ServerWorld there = p.getServerWorld();
        if (there != from) {
            Direction back = outer ? Direction.SOUTH : this.in.getOpposite();
            int n = 0;
            for (MobEntity m : along) {
                if (n++ >= 8) {
                    break;
                }
                boolean leashed = m.getHoldingEntity() == p;
                Vec3d beside = to.add(back.getOffsetX() * 0.6 + (n % 3 - 1) * 0.3 * back.getOffsetZ(), 0.0, back.getOffsetZ() * 0.6 + (n % 3 - 1) * 0.3 * back.getOffsetX());
                Entity e = FabricDimensions.teleport(m, there, new TeleportTarget(beside, Vec3d.ZERO, yaw, 0.0F));
                if (leashed && e instanceof MobEntity led) {
                    led.attachLeash(p, true);
                }
            }
        }
    }

    /** Whether an animal goes with this player: it is theirs and follows them, or they have it on a leash. */
    private static boolean with(MobEntity m, ServerPlayerEntity p) {
        return m.isAlive() && !m.hasVehicle() && !m.hasPassengers() && (m.getHoldingEntity() == p || m instanceof com.windykindy49.dreamrift.hotel.wing.ThirteenCat c && c.follows(p) || m instanceof TameableEntity t && t.isTamed() && p.getUuid().equals(t.getOwnerUuid()) && !t.isSitting() && !m.isLeashed());
    }
}
