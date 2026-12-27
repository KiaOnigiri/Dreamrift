package com.windykindy49.dreamrift.hotel.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Two shadows waltzing as one. While the music plays they see only one another; when it stops they stand, and look at whoever does not. */
public class DancerEntity extends HotelStaff {
    public static final int DANCES = 0, STANDS = 1, LOOKS = 2;
    private static final TrackedData<Integer> STATE = DataTracker.registerData(DancerEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> LOOK = DataTracker.registerData(DancerEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private Vec3d centre = Vec3d.ZERO;
    private double wide, deep, turn, pace = 0.035;
    /** Where they look on from when they have left the floor, and what at. */
    private Vec3d gallery, middle;
    private static final double GLIDES = 0.27;
    /** For the eyes: the turn of the couple about itself. */
    public float spin, spinBefore;

    public DancerEntity(EntityType<? extends DancerEntity> type, World world) {
        super(type, world);
        this.noClip = true;
        this.setNoGravity(true);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(STATE, DANCES);
        this.dataTracker.startTracking(LOOK, 0);
    }

    @Override
    protected void initGoals() {
    }

    public int state() {
        return this.dataTracker.get(STATE);
    }

    /** Which of the couples of the world it is: what the two wear goes by it. */
    public int look() {
        return this.dataTracker.get(LOOK);
    }

    /** Has them go round a point on an oval, each couple at its own place on it. */
    public void dance(Vec3d centre, double wide, double deep, double turn, double pace, int look) {
        this.centre = centre;
        this.wide = wide;
        this.deep = deep;
        this.turn = turn;
        this.pace = pace;
        this.dataTracker.set(LOOK, look);
        this.place();
        this.prevX = this.getX();
        this.prevZ = this.getZ();
    }

    private void place() {
        this.setPosition(this.centre.x + Math.cos(this.turn) * this.wide, this.centre.y, this.centre.z + Math.sin(this.turn) * this.deep);
    }

    public void music(boolean plays) {
        if (plays) {
            // (and back to the floor, if they have left it)
            this.gallery = null;
        }
        this.dataTracker.set(STATE, plays ? DANCES : STANDS);
    }

    /** They make room: up they glide to a place over the floor, and look down from there till there is music again. */
    public void leaves(Vec3d to, Vec3d middle) {
        this.music(false);
        this.gallery = to;
        this.middle = middle;
    }

    /** One of them has seen somebody move. */
    public void looksAt(Entity e) {
        this.dataTracker.set(STATE, LOOKS);
        this.face(e.getPos(), 180.0F);
    }

    /** Glides up to somebody it has seen, a little every tick. */
    public void glide(Vec3d to, double by) {
        Vec3d d = to.subtract(this.getPos());
        double l = d.horizontalLength();
        if (l > 0.01) {
            this.setPosition(this.getX() + d.x / l * Math.min(by, l), this.getY(), this.getZ() + d.z / l * Math.min(by, l));
            this.face(to, 40.0F);
        }
    }

    @Override
    public void tick() {
        this.spinBefore = this.spin;
        super.tick();
        this.setVelocity(Vec3d.ZERO);
        if (this.getWorld().isClient()) {
            if (this.state() == DANCES) {
                this.spin += 7.0F;
            }
            return;
        }
        if (this.gallery != null && this.state() == STANDS && !this.frozen()) {
            Vec3d d = this.gallery.subtract(this.getPos());
            double l = d.length();
            this.setPosition(l <= GLIDES ? this.gallery : this.getPos().add(d.multiply(GLIDES / l)));
            this.face(this.middle, 9.0F);
        }
        if (this.state() == DANCES && !this.frozen()) {
            // back to its place on the oval without a jump
            this.turn += this.pace;
            Vec3d to = new Vec3d(this.centre.x + Math.cos(this.turn) * this.wide, this.centre.y, this.centre.z + Math.sin(this.turn) * this.deep);
            Vec3d d = to.subtract(this.getPos());
            double l = d.length(), by = Math.max(0.16, this.pace * Math.max(this.wide, this.deep) * 1.6);
            this.setPosition(l <= by ? to : this.getPos().add(d.multiply(by / l)));
        }
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean handleAttack(Entity attacker) {
        return true;
    }
}
