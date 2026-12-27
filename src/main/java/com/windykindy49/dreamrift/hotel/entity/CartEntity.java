package com.windykindy49.dreamrift.hotel.entity;

import com.windykindy49.dreamrift.hotel.FloorPlan;
import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelNet;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.RoomDoor;
import com.windykindy49.dreamrift.hotel.Tremble;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * The luggage cart, with a lantern, and nobody behind it. It comes in by the way in and goes out by the way out, along the middle of the room, and
 * takes along what stands there. Niches, cupboards and side rooms it does not look into, and it does not go where the sign asks not to disturb.
 */
public class CartEntity extends HotelStaff {
    /** Blocks it covers in a tick, and how near to its middle one has to stand to be taken. */
    public static float SPEED = 0.52F, REACH = 1.05F;
    private static final TrackedData<Boolean> TURNED = DataTracker.registerData(CartEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private final List<Vec3d> way = new ArrayList<>();
    private Room room;
    private boolean lesson;
    private double gone;
    private double length;
    private int carrying;
    private boolean stopped;
    private int waited;
    /** For the eyes: how far its wheels have turned. */
    public float roll, rollBefore;

    public CartEntity(EntityType<? extends CartEntity> type, World world) {
        super(type, world);
        this.noClip = true;
        this.setNoGravity(true);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(TURNED, false);
    }

    /** It belongs to those whose room it is sent through, also while it is still in the doorway. */
    @Override
    protected com.windykindy49.dreamrift.hotel.Stay stay() {
        return this.room != null ? this.room.stay : super.stay();
    }

    /** Sends it through a room. In a first meeting it only pushes one aside. */
    public void run(Room room, List<Vec3d> way, boolean lesson) {
        this.room = room;
        this.way.addAll(way);
        this.lesson = lesson;
        for (int i = 1; i < way.size(); i++) {
            this.length += way.get(i).distanceTo(way.get(i - 1));
        }
        this.place(0.0);
        this.prevX = this.getX();
        this.prevY = this.getY();
        this.prevZ = this.getZ();
    }

    /** Whose hall it runs across, if it has been rung for: it takes nobody along there, but whoever stands in its way it runs down, and the one who has rung for it is no exception. */
    private com.windykindy49.dreamrift.hotel.room.Fight hall;
    private final java.util.Set<java.util.UUID> down = new java.util.HashSet<>();

    public void across(Room room, List<Vec3d> way, com.windykindy49.dreamrift.hotel.room.Fight hall) {
        this.hall = hall;
        this.run(room, way, false);
    }

    private void across() {
        this.gone += SPEED * 1.2;
        if (this.gone >= this.length) {
            this.discard();
            return;
        }
        this.place(this.gone);
        Vec3d along = Vec3d.fromPolar(0.0F, this.getYaw());
        for (Lodger l : this.room.here()) {
            ServerPlayerEntity p = l.player();
            double dx = p.getX() - this.getX(), dz = p.getZ() - this.getZ();
            if (!p.isCreative() && !p.isSpectator() && Math.abs(p.getY() - this.getY()) < 1.7 && dx * dx + dz * dz < 1.3 * 1.3 && this.down.add(l.id)) {
                this.playSound(HotelSounds.CART_TAKES, 1.4F, 1.0F);
                this.hall.run(p, along);
            }
        }
        Entity boss = this.hall.boss();
        if (boss != null && this.squaredDistanceTo(boss) < 5.3 && this.down.add(boss.getUuid())) {
            this.playSound(HotelSounds.CART_TAKES, 2.0F, 0.8F);
            this.hall.felled();
        }
    }

    private void place(double at) {
        double left = at;
        for (int i = 1; i < this.way.size(); i++) {
            Vec3d a = this.way.get(i - 1), b = this.way.get(i);
            double l = a.distanceTo(b);
            if (left <= l || i == this.way.size() - 1) {
                Vec3d p = a.lerp(b, l == 0.0 ? 1.0 : Math.min(1.0, left / l));
                Vec3d d = b.subtract(a);
                float yaw = (float)(MathHelper.atan2(d.z, d.x) * 180.0 / Math.PI) - 90.0F;
                float turn = this.age < 2 ? 180.0F : 14.0F;
                yaw = this.getYaw() + MathHelper.clamp(MathHelper.wrapDegrees(yaw - this.getYaw()), -turn, turn);
                this.setPosition(p.x, p.y, p.z);
                this.setYaw(yaw);
                this.setBodyYaw(yaw);
                this.setHeadYaw(yaw);
                return;
            }
            left -= l;
        }
    }

    @Override
    public void tick() {
        this.rollBefore = this.roll;
        super.tick();
        if (this.getWorld().isClient()) {
            double dx = this.getX() - this.prevX, dz = this.getZ() - this.prevZ;
            this.roll += (float)Math.sqrt(dx * dx + dz * dz) * 3.0F * (this.dataTracker.get(TURNED) ? -1.0F : 1.0F);
            return;
        }
        if (this.room == null) {
            // (sent by nobody, it has no business in the hotel)
            if (this.onDuty() && this.goneSoon == 0 && this.age > 40) {
                this.discard();
            }
            return;
        }
        if (this.room.closed()) {
            this.discard();
            return;
        }
        if (this.frozen()) {
            return;
        }
        if (this.age % 7 == 0) {
            this.playSound(HotelSounds.CART_ROLLS, 1.4F, 0.95F + this.random.nextFloat() * 0.1F);
        }
        if (this.hall != null) {
            this.across();
            return;
        }
        if (this.stopped) {
            // the sign: it stands before it for a moment, and rolls back the way it came
            if (++this.waited > 26) {
                this.dataTracker.set(TURNED, true);
                this.gone -= SPEED;
                this.place(Math.max(0.0, this.gone));
                if (this.gone <= 0.0) {
                    this.discard();
                }
            }
            return;
        }
        this.gone += SPEED;
        if (this.gone >= this.length) {
            this.leave();
            return;
        }
        this.place(this.gone);
        if (this.room.trail != null) {
            this.room.trail.passed(this.getPos());
        }
        RoomDoor out = this.room.exit;
        if (out != null) {
            double to = this.getPos().distanceTo(out.middle().subtract(0.0, 1.0, 0.0));
            if (out.sign.equals("quiet") && to < 2.6) {
                this.stopped = true;
                this.playSound(HotelSounds.CART_SQUEAKS, 1.0F, 1.3F);
                for (Lodger l : this.room.here()) {
                    Hotel.grant(l.player(), "not_disturbed");
                }
                return;
            }
            if (to < 3.0 && !out.open) {
                out.open();
                // (it shuts again behind the cart; whoever is quick can slip through after it)
                out.openFor = Math.max(0, Hotel.DOOR_WAITS - 24);
            }
        }
        if (this.hasPassengers()) {
            if (++this.carrying > 14) {
                this.leave();
            }
            return;
        }
        for (Lodger l : this.room.here()) {
            ServerPlayerEntity p = l.player();
            if (l.hidden || p.isCreative() || p.isSpectator() || Math.abs(p.getY() - this.getY()) > 1.7) {
                continue;
            }
            double dx = p.getX() - this.getX(), dz = p.getZ() - this.getZ();
            if (dx * dx + dz * dz < REACH * REACH) {
                this.meets(l, p);
                return;
            }
        }
    }

    private void meets(Lodger l, ServerPlayerEntity p) {
        this.playSound(HotelSounds.CART_TAKES, 1.4F, 1.0F);
        if (this.lesson) {
            // thrown against the wall, and nothing worse
            Vec3d side = Vec3d.fromPolar(0.0F, this.getYaw() + 90.0F);
            double s = Math.signum((p.getX() - this.getX()) * side.x + (p.getZ() - this.getZ()) * side.z);
            p.setVelocity(side.x * (s == 0.0 ? 1.0 : s) * 0.55, 0.3, side.z * (s == 0.0 ? 1.0 : s) * 0.55);
            p.velocityModified = true;
            Tremble.fright(l, 30.0F);
            this.lesson = false;
            this.gone += 1.2;
            this.carrying = -9999;
            return;
        }
        if (this.carrying < 0) {
            return;
        }
        l.heldBy = this;
        p.startRiding(this, true);
        Tremble.fright(l, 25.0F);
        this.carrying = 0;
    }

    /** Out through the door, or away with whoever is on it. */
    private void leave() {
        for (Entity e : new ArrayList<>(this.getPassengerList())) {
            Lodger l = com.windykindy49.dreamrift.hotel.Stay.lodger(e);
            if (l == null) {
                continue;
            }
            l.stay.back(l, FloorPlan.back(l.number, Hotel.CART_BACK), HotelNet.SHEET, () -> {
                l.heldBy = null;
                Hotel.grant(l.player(), "by_cart");
            });
            this.room = null;
            this.goneSoon = 12;
        }
        if (this.goneSoon == 0) {
            this.discard();
        }
    }

    private int goneSoon;

    @Override
    public void baseTick() {
        super.baseTick();
        if (!this.getWorld().isClient() && this.goneSoon > 0 && --this.goneSoon == 0) {
            this.discard();
        }
    }

    @Override
    public double getMountedHeightOffset() {
        return 0.42;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void initGoals() {
    }

    @Override
    public boolean handleAttack(Entity attacker) {
        return true;
    }

    /** Which way the wheels turn when it backs away. */
    public boolean turned() {
        return this.dataTracker.get(TURNED);
    }
}
