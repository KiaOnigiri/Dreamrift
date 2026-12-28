package com.windykindy49.dreamrift.guard.strange;

import com.windykindy49.dreamrift.core.Deeds;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.guard.Mind;
import com.windykindy49.dreamrift.guard.Muster;
import com.windykindy49.dreamrift.guard.Through;
import com.windykindy49.dreamrift.guard.watch.HollowGuardEntity;
import com.windykindy49.dreamrift.guard.watch.Owls;
import com.windykindy49.dreamrift.quiet.Duty;
import com.windykindy49.dreamrift.quiet.QuietMore;
import com.windykindy49.dreamrift.quiet.QuietWorld;
import com.windykindy49.dreamrift.quiet.Stripes;
import com.windykindy49.dreamrift.registry.ModParticles;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Tameable;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.GolemEntity;
import net.minecraft.entity.passive.MerchantEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.GlobalPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * What a door to nowhere does. When it leads somewhere and is not locked there is light under it. Whoever comes for something hears three knocks from inside, and goes there, for that is where somebody seems to
 * be; it opens, they go in, and a long way off a door falls shut. They come out where the other one stands, and do not know any more what they came for. After that both are locked for half a minute.
 */
public class NowhereDoorEntity extends StrangeBlockEntity {
    /** How far the door notices an enemy, in blocks. */
    public static double REACH = 12.0;
    /** How long it is locked after a guest, and after it has been set up, in ticks. */
    public static int LOCKED = 600;
    /** Whoever is wider or taller than this does not go through a door. */
    static final double WIDEST = 1.2, HIGHEST = 3.0;

    /** In a dream nobody comes out nearer to it than so, in blocks. */
    static final double NO_NEARER = 10.0;
    static final int KNOCKS = 1, OPENS = 2, RATTLES = 3;
    /** For how long whoever has come out of one that has learnt it does not know what they came for, in ticks. */
    private static final int WONDERS = 240;
    /** So long somebody who has been called may take to come; so long whoever has not come is let be; so long from the opening to the moment they are gone; and so long it stands open in all. */
    private static final int PATIENT = 200, SHY = 400, STEPS = 11, OPEN = 20;
    /** And so long whoever is on the threshold waits at the most for the ground on the other side. */
    private static final int SHUT_AT = 100;

    // ---- what the server knows
    /** The hour at which the lock turns back, by the time of the world. */
    private long until;
    private MobEntity guest;
    private boolean enters;
    private int since;
    private final Map<UUID, Long> shy = new HashMap<>();
    // ---- how it is seen: how far it stands open, how it shakes, who seems to stand behind it, how strong the light is
    private float open, wasOpen, light, wasLight;
    private int opening, shaking, knocking, towards = 1;
    private boolean narrow, met;

    public NowhereDoorEntity(BlockPos pos, BlockState state) {
        super(Strange.NOWHERE_DOOR_ENTITY, pos, state);
    }

    @Override
    Vec3d eyes() {
        return new Vec3d(this.pos.getX() + 0.5, this.pos.getY() + 1.5, this.pos.getZ() + 0.5);
    }

    private Direction facing() {
        return this.getCachedState().get(NowhereDoorBlock.FACING);
    }

    /** For how many ticks yet it is locked. */
    int left() {
        return this.world == null ? 0 : (int)MathHelper.clamp(this.until - this.world.getTime(), 0L, LOCKED);
    }

    // ------------------------------------------------------------------------------------------------ two of them

    /** It has just been set up: by whom, and which one it belongs with. */
    void hung(ServerWorld world, UUID by) {
        this.setOwner(by);
        this.until = world.getTime() + (this.kept >= 0 && Muster.won(world.getServer(), by, Muster.Won.BOGEY) ? this.kept : LOCKED);
        this.kept = -1;
        if (alone(world)) {
            if (QuietWorld.is(world)) {
                this.enroll(world);
            }
            return;
        }
        NowhereDoors doors = NowhereDoors.of(world.getServer());
        for (NowhereDoors.Leaf l = doors.lone(by); l != null; l = doors.lone(by)) {
            // (one that has gone without a word is struck off first)
            ServerWorld there = l.in(world.getServer());
            if (there != null && (!Ground.lies(there, l.pos) || stands(there.getBlockState(l.pos)))) {
                break;
            }
            doors.drop(l);
            if (there != null) {
                Muster.leave(there, l.pos);
            }
        }
        NowhereDoors.Leaf with = doors.hang(world, this.pos, by);
        this.enroll(world);
        if (with != null) {
            // both of them say that they have found each other
            say(world, this.pos, Strange.DOOR_LOCKS, 0.8F, 0.9F);
            ServerWorld there = with.in(world.getServer());
            if (there != null && Ground.lies(there, with.pos)) {
                say(there, with.pos, Strange.DOOR_LOCKS, 0.8F, 0.9F);
            }
        }
    }

    /** Where one door is enough: in a dream, and on the island of a watch. Whoever goes in at it comes out at the very edge, and there is no pair of them there, for the second would lead out of the dream. */
    static boolean alone(ServerWorld world) {
        return Owls.dreamt(world) || QuietWorld.is(world);
    }

    private static boolean stands(BlockState state) {
        return state.getBlock() instanceof NowhereDoorBlock && state.get(NowhereDoorBlock.HALF) == DoubleBlockHalf.LOWER;
    }

    /**
     * Two of them have one line on the roll. If one of them stands here and the line is that of the other, this is where that one is: null for any that has a line of its own, and for whatever is no door. What
     * is written down of a pair is written down there.
     */
    public static GlobalPos line(ServerWorld world, BlockPos pos) {
        NowhereDoors doors = NowhereDoors.of(world.getServer());
        NowhereDoors.Leaf l = doors.at(world, pos), other = l == null || l.counts() ? null : doors.other(world, pos);
        ServerWorld there = other == null ? null : other.in(world.getServer());
        return there == null ? null : GlobalPos.create(there.getRegistryKey(), other.pos);
    }

    /** Those that stand so near a spot while their line on the roll is somewhere else. */
    public static List<Muster.Stand> strays(ServerWorld world, BlockPos about, double reach) {
        return NowhereDoors.of(world.getServer()).about(world, about, reach).stream().filter(l -> !l.counts()).map(l -> new Muster.Stand(l.pos, l.owner, "block.dreamrift.nowhere_door")).toList();
    }

    /** The one that stood here is gone, however that has come about. The one it leaves behind stands on the roll in its place. */
    static void gone(ServerWorld world, BlockPos pos) {
        Muster.leave(world, pos);
        NowhereDoors.Leaf left = NowhereDoors.of(world.getServer()).take(world, pos);
        ServerWorld there = left == null ? null : left.in(world.getServer());
        if (there != null) {
            Muster.enter(there, left.pos, left.owner, "block.dreamrift.nowhere_door");
        }
    }

    @Override
    void enroll(ServerWorld world) {
        NowhereDoors.Leaf l = this.owner() == null ? null : NowhereDoors.of(world.getServer()).at(world, this.pos);
        if (l != null && l.counts() || QuietWorld.is(world)) {
            Muster.enter(world, this.pos, this.owner(), "block.dreamrift.nowhere_door");
        }
    }

    // ------------------------------------------------------------------------------------------------ on watch

    static void watches(World w, BlockPos pos, BlockState state, NowhereDoorEntity door) {
        ServerWorld world = (ServerWorld)w;
        long now = world.getTime() + (pos.asLong() * 31L & 63L);
        boolean awake = door.stirs(world, now);
        if (now % 5 == 3) {
            door.lock(world, state, awake);
        }
        if (!awake) {
            return;
        }
        if (door.guest != null) {
            door.receive(world);
        } else if (now % 10 == 5 && door.free(world)) {
            door.look(world);
        }
    }

    @Override
    void lies(ServerWorld world) {
        this.dismiss(false);
    }

    private boolean leads(ServerWorld world) {
        return alone(world) || NowhereDoors.of(world.getServer()).other(world, this.pos) != null;
    }

    /** There is light under it when it leads somewhere, is not locked, and is awake. */
    private void lock(ServerWorld world, BlockState state, boolean awake) {
        boolean lit = awake && world.getTime() >= this.until && this.leads(world);
        if (lit != state.get(NowhereDoorBlock.LIT) && stands(state)) {
            world.setBlockState(this.pos, state.with(NowhereDoorBlock.LIT, lit), Block.NOTIFY_ALL);
            world.updateComparators(this.pos, state.getBlock());
            world.updateComparators(this.pos.up(), state.getBlock());
            if (lit) {
                say(world, this.pos, Strange.DOOR_UNLOCKS, 0.6F, 0.96F + world.random.nextFloat() * 0.08F);
            }
        }
    }

    /** Whether it would let somebody in at this very moment. */
    private boolean free(ServerWorld world) {
        return this.getCachedState().get(NowhereDoorBlock.LIT) && world.getTime() >= this.until;
    }

    /** From now on it is locked, and there is no light under it. */
    private void locked(ServerWorld world) {
        this.until = world.getTime() + LOCKED;
        this.markDirty();
        this.lock(world, world.getBlockState(this.pos), false);
    }

    /** Whoever it lets in at all: no people, nobody who serves, no boss, and nobody who is too large for a door. */
    private static boolean fits(MobEntity m) {
        return m.isAlive() && !Foes.boss(m) && m.getWidth() <= WIDEST && m.getHeight() <= HIGHEST && !m.hasVehicle() && !m.isAiDisabled() && !(m instanceof MerchantEntity) && !(m instanceof GolemEntity)
            && !(m instanceof HollowGuardEntity) && !Sway.has(m);
    }

    private void look(ServerWorld world) {
        double r = REACH * this.keen();
        long now = world.getTime();
        boolean dream = Owls.dreamt(world);
        Vec3d eyes = this.eyes();
        this.shy.values().removeIf(t -> t < now);
        LivingEntity e = Foes.first(world, eyes, r, o -> o instanceof MobEntity m && (Foes.monster(m) || dream && Foes.uninvited(m)) && fits(m) && Sway.walks(m) && !this.shy.containsKey(m.getUuid())
            && Math.abs(m.getY() - this.pos.getY()) < 5.0 && (Foes.marked(m) || Through.sees(world, eyes, m)));
        if (e instanceof MobEntity m) {
            this.guest = m;
            this.enters = false;
            this.since = 0;
            world.addSyncedBlockEvent(this.pos, this.getCachedState().getBlock(), KNOCKS, 0);
            say(world, this.pos, Strange.DOOR_KNOCKS, 1.0F, 0.96F + world.random.nextFloat() * 0.08F);
        }
    }

    /** On which side of the door somebody is: 1 before it, -1 behind it. */
    private int side(Vec3d at) {
        Direction f = this.facing();
        return (at.x - this.pos.getX() - 0.5) * f.getOffsetX() + (at.z - this.pos.getZ() - 0.5) * f.getOffsetZ() >= 0.0 ? 1 : -1;
    }

    private Vec3d before(int side, double far) {
        Direction f = this.facing();
        return new Vec3d(this.pos.getX() + 0.5 + f.getOffsetX() * side * far, this.pos.getY(), this.pos.getZ() + 0.5 + f.getOffsetZ() * side * far);
    }

    private void receive(ServerWorld world) {
        MobEntity m = this.guest;
        this.since++;
        if (!m.isAlive() || m.isRemoved() || m.getWorld() != world) {
            this.dismiss(this.enters);
            return;
        }
        if (this.enters) {
            // (the frame is shut for everybody, and so it does not walk in: it is taken in)
            int side = this.side(m.getPos());
            Vec3d at = m.getPos().lerp(this.before(side, m.getWidth() * 0.5 + 0.06), 0.24);
            Direction f = side > 0 ? this.facing().getOpposite() : this.facing();
            m.refreshPositionAndAngles(at.x, m.getY(), at.z, f.asRotation(), 0.0F);
            m.setHeadYaw(f.asRotation());
            if (this.since % 10 == 0) {
                Sway.hold(m, STEPS + 4);
            }
            if (this.since >= STEPS && (this.since > SHUT_AT || this.ready(world))) {
                this.pass(world, m);
            }
            return;
        }
        Vec3d front = this.before(this.side(m.getPos()), 0.95);
        if (this.since % 10 == 1) {
            Sway.call(m, front, 20);
        }
        double dx = m.getX() - front.x, dz = m.getZ() - front.z;
        if (dx * dx + dz * dz < 1.1 * 1.1 && Math.abs(m.getY() - front.y) < 1.3) {
            this.enter(world, m);
        } else if (this.since > PATIENT || m.squaredDistanceTo(front) > 40.0 * 40.0) {
            this.shy.put(m.getUuid(), world.getTime() + SHY);
            this.dismiss(false);
        }
    }

    /** It opens for them. */
    private void enter(ServerWorld world, MobEntity m) {
        this.guest = m;
        this.enters = true;
        this.since = 0;
        Sway.hold(m, STEPS + 4);
        this.ready(world);
        world.addSyncedBlockEvent(this.pos, this.getCachedState().getBlock(), OPENS, this.side(m.getPos()) > 0 ? 0 : 1);
        say(world, this.pos, Strange.DOOR_OPENS, 0.9F, 0.95F + world.random.nextFloat() * 0.1F);
    }

    private void dismiss(boolean shuts) {
        if (this.guest != null) {
            Sway.release(this.guest);
        }
        this.guest = null;
        this.enters = false;
    }

    /** Whether the ground before the other one lies there. It is asked for from the moment this one opens, and nobody has to stand still for it but whoever is on the threshold. */
    private boolean ready(ServerWorld world) {
        NowhereDoors.Leaf l = alone(world) ? null : NowhereDoors.of(world.getServer()).other(world, this.pos);
        ServerWorld into = l == null ? null : l.in(world.getServer());
        return into == null || Ground.comes(into, l.pos, 1);
    }

    /** They are through. Where they come out they stand before the other one, with its light in their back. */
    private void pass(ServerWorld world, MobEntity m) {
        this.dismiss(false);
        MinecraftServer server = world.getServer();
        ServerWorld into = world;
        Vec3d to = null;
        float yaw = m.getYaw();
        NowhereDoorEntity other = null;
        if (alone(world)) {
            to = this.edge(world, m);
        } else {
            NowhereDoors.Leaf l = NowhereDoors.of(server).other(world, this.pos);
            into = l == null ? null : l.in(server);
            if (into != null) {
                into.getChunk(l.pos);
                if (into.getBlockEntity(l.pos) instanceof NowhereDoorEntity d && stands(into.getBlockState(l.pos))) {
                    other = d;
                    for (int side : new int[]{1, -1}) {
                        to = to != null ? to : d.out(into, m, side);
                        yaw = to != null && other.side(to) == side ? (side > 0 ? d.facing() : d.facing().getOpposite()).asRotation() : yaw;
                    }
                } else {
                    gone(into, l.pos);
                }
            }
        }
        if (to == null) {
            // there is no room for them on the other side: it shuts again, and they have to find another way in
            this.shy.put(m.getUuid(), world.getTime() + SHY);
            return;
        }
        m.detachLeash(true, true);
        Vec3d was = m.getPos();
        boolean foe = Foes.monster(m) || Foes.uninvited(m);
        MobEntity there = Sway.move(m, into, to, yaw);
        if (there == null) {
            return;
        }
        there.setVelocity(there.getRotationVector().multiply(0.18, 0.0, 0.18));
        if (foe && Stripes.knows(world, this.pos)) {
            // (behind one that has learnt it they stand about for a good while longer)
            Mind.of(there).forget(WONDERS);
        }
        if (foe && Stripes.grimly(world, this.pos)) {
            // (and one that goes about it grimly falls shut on their heels)
            Through.presses(there, into.getDamageSources().create(QuietMore.GRIM), (float)Stripes.PINCHES);
        }
        // (both at once: or whoever has just come out would be asked in again)
        this.locked(world);
        world.spawnParticles(ModParticles.NIGHT_DUST, was.x, was.y + 0.9, was.z, 14, 0.2, 0.5, 0.2, 0.02);
        world.playSound(null, this.pos, Strange.DOOR_FAR, SoundCategory.BLOCKS, 0.9F, 0.94F + world.random.nextFloat() * 0.1F);
        if (other != null) {
            other.locked(into);
            into.addSyncedBlockEvent(other.pos, other.getCachedState().getBlock(), OPENS, other.side(to) > 0 ? 0 : 1);
            say(into, other.pos, Strange.DOOR_OPENS, 0.9F, 1.0F);
            into.spawnParticles(ModParticles.NIGHT_DUST, to.x, to.y + 0.9, to.z, 14, 0.2, 0.5, 0.2, 0.02);
        }
        ServerPlayerEntity host = this.owner() == null ? null : server.getPlayerManager().getPlayer(this.owner());
        if (host != null && foe) {
            Deeds.grant(host, "wrong_address");
        }
    }

    /** How far above or below the threshold somebody may find the floor there: as it is, or with a carpet or two layers of snow on it, or a slab. */
    private static final double[] FLOORS = {0.0, 0.14, 0.52, 1.0, 1.14, -1.0, -0.86, -0.48};

    /** A place before the door, on this side of it, where somebody can stand; null if there is none. */
    private Vec3d out(ServerWorld world, MobEntity m, int side) {
        for (double far : new double[]{1.0, 1.5, 2.2}) {
            for (double up : FLOORS) {
                Vec3d at = this.before(side, far).add(0.0, up, 0.0);
                Box b = m.getDimensions(m.getPose()).getBoxAt(at).contract(0.02);
                if (world.isSpaceEmpty(null, b) && !world.isSpaceEmpty(null, b.offset(0.0, -0.6, 0.0))) {
                    return at;
                }
            }
        }
        return null;
    }

    /** In a dream there is no other door: whoever goes in at this one finds themselves at the very edge of it, and has all the way before them again. */
    private Vec3d edge(ServerWorld world, MobEntity m) {
        if (QuietWorld.is(world)) {
            Duty duty = Duty.at(world, this.pos.getX());
            return duty == null ? null : duty.gate();
        }
        ServerPlayerEntity host = Owls.dreamer(world, this.pos);
        if (host == null) {
            return null;
        }
        BlockPos o = DreamWorld.origin(com.windykindy49.dreamrift.core.DreamerState.of(host).home());
        Vec3d best = null;
        double far = NO_NEARER * NO_NEARER;
        // (there is a great deal of nothing in a dream: with fewer looks one seldom finds more than the other end of the isle the door stands on)
        for (int i = 0; i < 600; i++) {
            double a = world.random.nextDouble() * Math.PI * 2.0, r = 8.0 + world.random.nextDouble() * (DreamWorld.EDGE - 12.0);
            BlockPos at = BlockPos.ofFloored(o.getX() + 0.5 + Math.cos(a) * r, o.getY() + 14.0, o.getZ() + 0.5 + Math.sin(a) * r);
            for (int k = 0; k < 30 && !world.getBlockState(at.down()).isSideSolidFullSquare(world, at.down(), Direction.UP); k++) {
                at = at.down();
            }
            Vec3d p = Vec3d.ofBottomCenter(at);
            double d = p.squaredDistanceTo(Vec3d.ofBottomCenter(this.pos));
            if (d > far && world.getBlockState(at.down()).isSideSolidFullSquare(world, at.down(), Direction.UP) && world.isSpaceEmpty(null, m.getDimensions(m.getPose()).getBoxAt(p).contract(0.02))) {
                far = d;
                best = p;
            }
        }
        return best;
    }

    // ------------------------------------------------------------------------------------------------ hands laid on it

    /** One of the people tries it, from where they stand. */
    void tried(ServerWorld world, Vec3d from) {
        if (this.guest == null) {
            boolean lit = this.getCachedState().get(NowhereDoorBlock.LIT);
            world.addSyncedBlockEvent(this.pos, this.getCachedState().getBlock(), RATTLES, !lit ? 0 : this.side(from) > 0 ? 1 : 2);
            say(world, this.pos, lit ? Strange.DOOR_SHUTS : Strange.DOOR_LOCKS, 0.8F, 0.96F + world.random.nextFloat() * 0.08F);
        }
    }

    /** Somebody stands right against it. A monster goes in; a beast does if it is no one's, or is led. */
    void touched(ServerWorld world, Entity e) {
        if (this.sleeps() || this.enters || !(e instanceof MobEntity m) || !this.free(world) || this.guest != null && this.guest != m) {
            return;
        }
        if (m == this.guest || fits(m) && (m.isLeashed() || !(m instanceof Tameable t && t.getOwnerUuid() != null))) {
            this.enter(world, m);
        }
    }

    private static void say(ServerWorld world, BlockPos pos, SoundEvent what, float loud, float pitch) {
        world.playSound(null, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, what, SoundCategory.BLOCKS, loud, pitch);
    }

    // ------------------------------------------------------------------------------------------------ what is kept

    /** What it has brought out of a pocket: for how long it was to stay locked yet; -1 for nothing. */
    private int kept = -1;

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putLong("Until", this.until);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Until")) {
            this.until = nbt.getLong("Until");
        }
        this.kept = nbt.contains("Left") ? nbt.getInt("Left") : -1;
    }

    // ------------------------------------------------------------------------------------------------ how it is seen

    @Override
    public boolean onSyncedBlockEvent(int type, int data) {
        switch (type) {
            case KNOCKS -> this.knocking = 26;
            case OPENS -> {
                this.opening = OPEN;
                this.narrow = false;
                this.towards = data == 0 ? 1 : -1;
            }
            case RATTLES -> {
                if (data > 0) {
                    this.opening = 7;
                    this.narrow = true;
                    this.towards = data == 1 ? 1 : -1;
                } else {
                    this.shaking = 10;
                }
            }
            default -> {
                return super.onSyncedBlockEvent(type, data);
            }
        }
        return true;
    }

    static void shown(World world, BlockPos pos, BlockState state, NowhereDoorEntity door) {
        door.move(world, state);
    }

    private void move(World world, BlockState state) {
        boolean lit = state.get(NowhereDoorBlock.LIT);
        if (!this.met) {
            this.met = true;
            this.light = lit ? 1.0F : 0.0F;
        }
        this.wasOpen = this.open;
        this.wasLight = this.light;
        this.light += ((lit || this.opening > 0 ? 1.0F : 0.0F) - this.light) * 0.2F;
        float to = this.opening > 0 ? this.narrow ? 0.13F : 1.0F : 0.0F;
        if (to > this.open) {
            this.open = Math.min(to, this.open + (to - this.open) * 0.34F + 0.02F);
        } else if (this.open > 0.0F) {
            // it falls shut faster than it opened
            float before = this.open;
            this.open = Math.max(0.0F, this.open - 0.10F - (1.0F - this.open) * 0.20F);
            if (this.open == 0.0F) {
                this.shaking = 6;
                if (before > 0.0F && !this.narrow) {
                    world.playSoundAtBlockCenter(this.pos, Strange.DOOR_SHUTS, SoundCategory.BLOCKS, 0.9F, 0.96F + world.random.nextFloat() * 0.08F, false);
                }
            }
        }
        this.opening = Math.max(0, this.opening - 1);
        this.shaking = Math.max(0, this.shaking - 1);
        if (this.knocking > 0) {
            this.knocking--;
            if (this.knocking == 18 || this.knocking == 12 || this.knocking == 6) {
                this.shaking = 4;
            }
        }
    }

    public float open(float delta) {
        return MathHelper.lerp(delta, this.wasOpen, this.open);
    }

    /** To which side it opens: 1 for its front, -1 for its back. It is always the one on which somebody stands. */
    public int towards() {
        return this.towards;
    }

    /** How strong the light behind it is, 0 to 1. */
    public float light(float delta) {
        return MathHelper.lerp(delta, this.wasLight, this.light);
    }

    /** By how much the leaf trembles in its frame, in degrees. */
    public float shakes(float delta) {
        return this.shaking <= 0 ? 0.0F : MathHelper.sin((this.shaking - delta) * 2.4F) * 1.3F * MathHelper.clamp((this.shaking - delta) / 4.0F, 0.0F, 1.0F);
    }

    /** Whether somebody seems to stand behind it: 0 to 1. */
    public float stands(float delta) {
        return MathHelper.clamp(Math.min(26.0F - this.knocking + delta, this.knocking - delta) / 4.0F, 0.0F, 1.0F);
    }
}
