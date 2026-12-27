package com.windykindy49.dreamrift.hotel.entity;

import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelNet;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Tremble;
import com.windykindy49.dreamrift.hotel.block.Fittings;
import com.windykindy49.dreamrift.hotel.room.Staff;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * The Paperer: a flat figure out of the pattern of the wallpaper. He slides along the walls and round their corners, two blocks of whole paper high,
 * and cannot come off them. The pattern runs in ripples where he is. Whoever walks close to the wall is caught and held to it until they tear loose.
 * Over a torn strip he cannot go.
 */
public class PapererEntity extends HotelStaff {
    /** Blocks a tick, calm and after somebody; from how far he reaches off the wall; how long he takes to reach; how many pulls it takes to get free. */
    public static float SLIDE = 0.07F, HASTE = 0.15F, REACH = 1.3F;
    public static int WARNS = 13, PULLS = 9;
    public static final int SLIDES = 0, REACHES = 1, HOLDS = 2, SULKS = 3;
    private static final TrackedData<Integer> STATE = DataTracker.registerData(PapererEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> FACE = DataTracker.registerData(PapererEntity.class, TrackedDataHandlerRegistry.INTEGER);

    /** A place on a wall: a block of paper, its fellow above it, and the side of them one sees. */
    private record Place(BlockPos wall, Direction face) {
        Vec3d middle() {
            return new Vec3d(this.wall.getX() + 0.5 + this.face.getOffsetX() * 0.5, this.wall.getY(), this.wall.getZ() + 0.5 + this.face.getOffsetZ() * 0.5);
        }

        /** The side of the paper towards which one goes with {@code right}, seen from in front of it. */
        Direction along(boolean right) {
            return right ? this.face.rotateYCounterclockwise() : this.face.rotateYClockwise();
        }
    }

    private Place at;
    private Place next;
    private double step;
    private int since;
    private boolean lesson;
    private Lodger held;
    private Vec3d heldAt;
    private int pulls, pulled;
    private boolean sneaked, swung;
    /** For the eyes: ticks in the present state, and how he leans into his way. */
    public int stateAge;
    public float leans;
    private int stateSeen;

    public PapererEntity(EntityType<? extends PapererEntity> type, World world) {
        super(type, world);
        this.noClip = true;
        this.setNoGravity(true);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(STATE, SLIDES);
        this.dataTracker.startTracking(FACE, Direction.SOUTH.getHorizontal());
    }

    @Override
    protected void initGoals() {
    }

    public int state() {
        return this.dataTracker.get(STATE);
    }

    private void state(int s) {
        this.dataTracker.set(STATE, s);
        this.since = 0;
    }

    /** The side of the wall he is seen on. */
    public Direction face() {
        return Direction.fromHorizontal(this.dataTracker.get(FACE));
    }

    // ------------------------------------------------------------------------------------------------ the walls

    static boolean whole(World w, BlockPos p) {
        BlockState st = w.getBlockState(p);
        return st.getBlock() instanceof Fittings.Wallpaper && !st.get(Fittings.Wallpaper.TORN);
    }

    /** Whether there is room for him here: two whole blocks of paper, one over the other, that can be seen from this side. */
    static boolean fits(World w, BlockPos wall, Direction face) {
        BlockPos before = wall.offset(face);
        return whole(w, wall) && whole(w, wall.up()) && !w.getBlockState(before).isOpaqueFullCube(w, before) && !w.getBlockState(before.up()).isOpaqueFullCube(w, before.up());
    }

    /** Where he comes to that way: on along the wall, round an inner corner, or round an outer one; null if nowhere. */
    private Place beside(Place p, boolean right) {
        Direction t = p.along(right);
        BlockPos inner = p.wall.offset(p.face).offset(t);
        World w = this.getWorld();
        if (fits(w, inner, t.getOpposite())) {
            return new Place(inner, t.getOpposite());
        }
        BlockPos on = p.wall.offset(t);
        if (fits(w, on, p.face)) {
            return new Place(on, p.face);
        }
        BlockPos before = on.offset(p.face);
        if (!w.getBlockState(on).isOpaqueFullCube(w, on) && !w.getBlockState(before).isOpaqueFullCube(w, before) && fits(w, p.wall, t)) {
            return new Place(p.wall, t);
        }
        return null;
    }

    /** Puts him on a wall. Returns false if he does not fit there. */
    public boolean settle(BlockPos wall, Direction face, boolean lesson) {
        if (!fits(this.getWorld(), wall, face)) {
            return false;
        }
        this.at = new Place(wall.toImmutable(), face);
        this.lesson = lesson;
        this.dataTracker.set(FACE, face.getHorizontal());
        Vec3d m = this.at.middle();
        this.refreshPositionAndAngles(m.x, m.y, m.z, face.asRotation(), 0.0F);
        return true;
    }

    /** The first step of the shortest way over the paper to where he would be nearest to this point; the place itself if he is there. */
    private Place towards(Vec3d p) {
        Map<Place, Place> from = new HashMap<>();
        Deque<Place> open = new ArrayDeque<>();
        open.add(this.at);
        from.put(this.at, null);
        Place best = this.at;
        double d = this.at.middle().squaredDistanceTo(p.x, this.at.middle().y, p.z);
        while (!open.isEmpty() && from.size() < 260) {
            Place a = open.poll();
            double q = a.middle().squaredDistanceTo(p.x, a.middle().y, p.z);
            if (q < d - 0.05) {
                d = q;
                best = a;
            }
            for (boolean right : new boolean[]{true, false}) {
                Place b = this.beside(a, right);
                if (b != null && !from.containsKey(b)) {
                    from.put(b, a);
                    open.add(b);
                }
            }
        }
        Place s = best;
        while (from.get(s) != null && !this.at.equals(from.get(s))) {
            s = from.get(s);
        }
        return s;
    }

    /** All the places he could come to from here. */
    public List<Vec3d> reachable() {
        List<Vec3d> out = new ArrayList<>();
        Map<Place, Boolean> seen = new HashMap<>();
        Deque<Place> open = new ArrayDeque<>();
        open.add(this.at);
        seen.put(this.at, true);
        while (!open.isEmpty() && seen.size() < 260) {
            Place a = open.poll();
            out.add(a.middle());
            for (boolean right : new boolean[]{true, false}) {
                Place b = this.beside(a, right);
                if (b != null && seen.putIfAbsent(b, true) == null) {
                    open.add(b);
                }
            }
        }
        return out;
    }

    // ------------------------------------------------------------------------------------------------ what he does

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            if (this.state() != this.stateSeen) {
                this.stateSeen = this.state();
                this.stateAge = 0;
            } else {
                this.stateAge++;
            }
            return;
        }
        this.setVelocity(Vec3d.ZERO);
        if (this.at == null) {
            this.lookForWall();
            return;
        }
        if (this.frozen()) {
            return;
        }
        this.since++;
        if (!fits(this.getWorld(), this.at.wall, this.at.face) && this.next == null) {
            // the paper has been torn from under him
            this.letGo(false);
            if (!this.escape()) {
                this.playSound(HotelSounds.PAPERER_LETS_GO, 1.0F, 0.8F);
                this.discard();
                return;
            }
        }
        switch (this.state()) {
            case SLIDES -> this.slide();
            case REACHES -> {
                Lodger l = this.prey(REACH + 0.25);
                if (this.since >= Math.max(9, com.windykindy49.dreamrift.hotel.Further.patience(WARNS, this))) {
                    if (l == null) {
                        this.state(SLIDES);
                    } else {
                        this.grab(l);
                    }
                }
            }
            case HOLDS -> this.hold();
            default -> {
                if (this.since > 90) {
                    this.state(SLIDES);
                }
            }
        }
    }

    private void lookForWall() {
        for (BlockPos p : BlockPos.iterate(this.getBlockPos().add(-4, -1, -4), this.getBlockPos().add(4, 2, 4))) {
            for (Direction d : Direction.Type.HORIZONTAL) {
                if (this.settle(p.toImmutable(), d, false)) {
                    return;
                }
            }
        }
        if (this.age > 40) {
            this.discard();
        }
    }

    /** To any whole paper beside the torn. */
    private boolean escape() {
        for (BlockPos p : BlockPos.iterate(this.at.wall.add(-3, -1, -3), this.at.wall.add(3, 1, 3))) {
            for (Direction d : Direction.Type.HORIZONTAL) {
                if (fits(this.getWorld(), p, d) && p.getY() == this.at.wall.getY()) {
                    boolean was = this.lesson;
                    return this.settle(p.toImmutable(), d, was);
                }
            }
        }
        return false;
    }

    /** Whoever stands so near to his wall, right in front of him. */
    private Lodger prey(double reach) {
        com.windykindy49.dreamrift.hotel.Stay s = this.stay();
        if (s == null) {
            return null;
        }
        Vec3d here = this.getPos();
        Direction f = this.face();
        Lodger best = null;
        double d = 99.0;
        for (Lodger l : s.lodgers.values()) {
            ServerPlayerEntity p = l.player();
            if (p == null || l.hidden || l.heldBy != null || p.isCreative() || p.isSpectator() || l.crossing() || p.getY() > this.getY() + 1.8 || p.getY() < this.getY() - 2.6) {
                continue;
            }
            double off = (p.getX() - here.x) * f.getOffsetX() + (p.getZ() - here.z) * f.getOffsetZ();
            double aside = Math.abs((p.getX() - here.x) * f.getOffsetZ()) + Math.abs((p.getZ() - here.z) * f.getOffsetX());
            if (off > -0.2 && off < reach && aside < 0.8 && off < d) {
                d = off;
                best = l;
            }
        }
        return best;
    }

    private void slide() {
        Lodger l = this.guest(22.0);
        boolean after = l != null && !l.hidden && l.heldBy == null && l.room != null && l.room.contains(this.getPos());
        if (this.age % 26 == 0 && after) {
            this.playSound(HotelSounds.PAPERER_RIPPLES, 0.9F, 0.95F + this.random.nextFloat() * 0.1F);
        }
        if (this.next == null) {
            if (after) {
                if (this.prey(REACH) != null) {
                    this.state(REACHES);
                    this.playSound(HotelSounds.PAPERER_RIPPLES, 1.3F, 1.3F);
                    Staff.met(this.prey(REACH).player(), "paperer");
                    return;
                }
                Place s = this.towards(l.player().getPos());
                this.next = s.equals(this.at) ? null : s;
            } else if (this.random.nextInt(50) == 0) {
                this.next = this.beside(this.at, this.random.nextBoolean());
            }
            this.step = 0.0;
        }
        if (this.next == null) {
            return;
        }
        // along the paper to the edge, and from the edge on: at a corner he folds with it
        this.step += after ? HASTE : SLIDE;
        Vec3d a = this.at.middle(), b = this.next.middle();
        Vec3d edge = this.next.face == this.at.face ? a.lerp(b, 0.5) : corner(this.at, this.next);
        double first = a.distanceTo(edge), whole = first + edge.distanceTo(b);
        Vec3d p = this.step < first ? a.lerp(edge, this.step / first) : edge.lerp(b, Math.min(1.0, (this.step - first) / Math.max(1.0E-3, whole - first)));
        Direction f = this.step < first ? this.at.face : this.next.face;
        this.setPosition(p.x, p.y, p.z);
        if (f != this.face()) {
            this.dataTracker.set(FACE, f.getHorizontal());
        }
        this.setYaw(f.asRotation());
        this.setBodyYaw(f.asRotation());
        this.setHeadYaw(f.asRotation());
        if (this.step >= whole) {
            this.at = this.next;
            this.next = null;
        }
    }

    /** The edge where two sides meet. */
    private static Vec3d corner(Place a, Place b) {
        Vec3d m = a.middle();
        if (a.wall.equals(b.wall)) {
            return m.add(b.face.getOffsetX() * 0.5, 0.0, b.face.getOffsetZ() * 0.5);
        }
        return m.add(-b.face.getOffsetX() * 0.5, 0.0, -b.face.getOffsetZ() * 0.5);
    }

    // ---- holding

    private void grab(Lodger l) {
        ServerPlayerEntity p = l.player();
        this.held = l;
        l.heldBy = this;
        Direction f = this.face();
        this.heldAt = new Vec3d(this.getX() + f.getOffsetX() * 0.42, p.getY(), this.getZ() + f.getOffsetZ() * 0.42);
        this.pulls = 0;
        this.sneaked = p.isSneaking();
        p.stopRiding();
        p.networkHandler.requestTeleport(this.heldAt.x, this.heldAt.y, this.heldAt.z, p.getYaw(), p.getPitch(), java.util.EnumSet.of(net.minecraft.network.packet.s2c.play.PositionFlag.X_ROT, net.minecraft.network.packet.s2c.play.PositionFlag.Y_ROT));
        this.state(HOLDS);
        this.playSound(HotelSounds.PAPERER_GRABS, 1.4F, 1.0F);
        Tremble.fright(l, 22.0F);
        HotelNet.struggle(p, 0);
    }

    private void hold() {
        Lodger l = this.held;
        ServerPlayerEntity p = l == null ? null : l.player();
        if (p == null || l.heldBy != this || p.getWorld() != this.getWorld()) {
            this.letGo(false);
            return;
        }
        p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 6, 9, true, false, false));
        p.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 6, 128, true, false, false));
        if (p.squaredDistanceTo(this.heldAt) > 0.4) {
            p.networkHandler.requestTeleport(this.heldAt.x, this.heldAt.y, this.heldAt.z, p.getYaw(), p.getPitch(), java.util.EnumSet.of(net.minecraft.network.packet.s2c.play.PositionFlag.X_ROT, net.minecraft.network.packet.s2c.play.PositionFlag.Y_ROT));
        }
        // every ducking and every blow is a pull; so is every other key, of which the guest's game tells
        boolean sneaks = p.isSneaking(), swings = p.handSwinging && p.handSwingTicks <= 1;
        if (sneaks && !this.sneaked || swings && !this.swung) {
            this.pull(p);
        }
        this.sneaked = sneaks;
        this.swung = swings;
        if (this.since % 30 == 0 && this.pulls > 0) {
            this.pulls--;
        }
        if (this.since % 20 == 0) {
            Tremble.fright(l, 6.0F);
            if (this.since >= 60 && !this.lesson && this.since % 40 == 0 && p.getHealth() > 3.0F) {
                p.damage(this.getDamageSources().mobAttack(this), 1.0F);
            }
        }
        if (this.pulls >= PULLS || this.lesson && this.since > 44) {
            boolean self = this.pulls >= PULLS;
            this.letGo(true);
            if (self) {
                Hotel.grant(p, "tore_loose");
            }
        }
    }

    /** The guest he holds has thrown themselves to a side. */
    public void pull(ServerPlayerEntity p) {
        if (this.held == null || this.held.player() != p || this.state() != HOLDS || this.age - this.pulled < 3) {
            return;
        }
        this.pulled = this.age;
        this.pulls++;
        this.playSound(HotelSounds.PAPER_TEARS, 0.5F, 1.2F + this.pulls * 0.05F);
        HotelNet.struggle(p, Math.min(100, this.pulls * 100 / PULLS));
    }

    private void letGo(boolean push) {
        Lodger l = this.held;
        this.held = null;
        if (l != null && l.heldBy == this) {
            l.heldBy = null;
            ServerPlayerEntity p = l.player();
            if (p != null) {
                p.removeStatusEffect(StatusEffects.SLOWNESS);
                p.removeStatusEffect(StatusEffects.JUMP_BOOST);
                HotelNet.struggle(p, -1);
                if (push) {
                    Direction f = this.face();
                    p.setVelocity(f.getOffsetX() * 0.5, 0.22, f.getOffsetZ() * 0.5);
                    p.velocityModified = true;
                }
            }
        }
        if (this.state() != SLIDES) {
            this.playSound(HotelSounds.PAPERER_LETS_GO, 1.0F, 1.0F);
            this.state(SULKS);
        }
        this.lesson = false;
    }

    /** A blow makes him let go of whom he holds. */
    @Override
    public boolean handleAttack(Entity attacker) {
        if (!this.getWorld().isClient() && this.state() == HOLDS && this.held != null && !this.held.is(attacker)) {
            this.letGo(true);
        }
        return this.onDuty();
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!this.getWorld().isClient() && this.held != null) {
            this.letGo(false);
        }
        super.remove(reason);
    }

    public boolean holding() {
        return this.held != null;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canHit() {
        return this.state() == HOLDS && super.canHit();
    }
}
