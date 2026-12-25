package com.windykindy49.dreamrift.deep.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

/** What is thrown on a chain and stays on it: it flies, takes hold of somebody or of a wall, and comes back when it has let go. The game of whoever looks draws the chain from its owner to it. */
public abstract class Thrown extends Entity {
    public static final byte FLIES = 0, HOLDS = 1, WALL = 2, BACK = 3;
    private static final TrackedData<Integer> OWNER = DataTracker.registerData(Thrown.class, TrackedDataHandlerRegistry.INTEGER), CAUGHT = DataTracker.registerData(Thrown.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Byte> STATE = DataTracker.registerData(Thrown.class, TrackedDataHandlerRegistry.BYTE);
    /** Ticks since it began to do what it does now. */
    protected int since;
    // where it is on its way to, on the game of whoever looks
    private int steps;
    private double toX, toY, toZ;

    protected Thrown(EntityType<? extends Thrown> type, World world) {
        super(type, world);
        this.setNoGravity(true);
        this.noClip = true;
        this.ignoreCameraFrustum = true;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(OWNER, -1);
        this.dataTracker.startTracking(CAUGHT, -1);
        this.dataTracker.startTracking(STATE, FLIES);
    }

    // ---- who and what
    public Entity owner() {
        return this.dataTracker.get(OWNER) < 0 ? null : this.getWorld().getEntityById(this.dataTracker.get(OWNER));
    }

    public Entity caught() {
        return this.dataTracker.get(CAUGHT) < 0 ? null : this.getWorld().getEntityById(this.dataTracker.get(CAUGHT));
    }

    public byte state() {
        return this.dataTracker.get(STATE);
    }

    protected void state(byte state) {
        this.dataTracker.set(STATE, state);
        this.since = 0;
    }

    protected void belongs(Entity owner) {
        this.dataTracker.set(OWNER, owner.getId());
    }

    /** Where on its owner the chain begins, as it stands between two ticks. */
    public abstract Vec3d root(Entity owner, float delta);

    /** How far it flies, how fast (blocks a tick), and how fast it is pulled back. */
    protected abstract double reach();

    protected abstract double speed();

    /** Whether it takes hold of this one. */
    protected abstract boolean takes(Entity who);

    /** It has taken hold. */
    protected abstract void holds(Entity who);

    /** It has gone into a wall. */
    protected abstract void wall(BlockHitResult at);

    /** One tick of holding. */
    protected abstract void pull(Entity owner, Entity who);

    protected void pullWall(Entity owner) {
        this.comeBack();
    }

    /** It lets go, and is wound in. */
    public void comeBack() {
        this.dataTracker.set(CAUGHT, -1);
        this.state(BACK);
    }

    public void hold(Entity who) {
        this.dataTracker.set(CAUGHT, who.getId());
        this.state(HOLDS);
        this.holds(who);
    }

    /** Off it goes. */
    public void fling(Entity owner, Vec3d from, Vec3d way) {
        this.belongs(owner);
        this.refreshPositionAndAngles(from.x, from.y - this.getHeight() / 2.0, from.z, 0.0F, 0.0F);
        this.setVelocity(way.normalize().multiply(this.speed()));
        this.face(way);
    }

    protected void face(Vec3d way) {
        double flat = Math.sqrt(way.x * way.x + way.z * way.z);
        this.setYaw((float)(MathHelper.atan2(way.x, way.z) * 180.0 / Math.PI));
        this.setPitch((float)(MathHelper.atan2(way.y, flat) * 180.0 / Math.PI));
    }

    public Vec3d middle() {
        return this.getPos().add(0.0, this.getHeight() / 2.0, 0.0);
    }

    protected void middle(Vec3d at) {
        this.setPosition(at.x, at.y - this.getHeight() / 2.0, at.z);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            if (this.steps > 0) {
                this.setPosition(this.getX() + (this.toX - this.getX()) / this.steps, this.getY() + (this.toY - this.getY()) / this.steps, this.getZ() + (this.toZ - this.getZ()) / this.steps);
                this.steps--;
            }
            return;
        }
        Entity owner = this.owner();
        if (owner == null || owner.isRemoved() || owner.getWorld() != this.getWorld() || !owner.isAlive()) {
            this.discard();
            return;
        }
        this.since++;
        Vec3d root = this.root(owner, 1.0F);
        switch (this.state()) {
            case FLIES -> this.fly(owner, root);
            case HOLDS -> {
                Entity who = this.caught();
                if (who == null || who.isRemoved() || !who.isAlive()) {
                    this.comeBack();
                } else {
                    this.pull(owner, who);
                }
            }
            case WALL -> this.pullWall(owner);
            default -> {
                Vec3d way = root.subtract(this.middle());
                if (way.lengthSquared() < 2.2 || this.since > 60) {
                    this.discard();
                } else {
                    this.middle(this.middle().add(way.normalize().multiply(Math.min(way.length(), this.speed() * 1.25))));
                }
            }
        }
    }

    private void fly(Entity owner, Vec3d root) {
        Vec3d from = this.middle(), to = from.add(this.getVelocity());
        BlockHitResult block = this.getWorld().raycast(new RaycastContext(from, to, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, this));
        Vec3d end = block.getType() == HitResult.Type.MISS ? to : block.getPos();
        Entity first = null;
        double near = Double.MAX_VALUE;
        for (Entity e : this.getWorld().getOtherEntities(this, new Box(from, end).expand(1.0), e -> e != owner && !e.isSpectator() && e.isAlive() && !(e instanceof Thrown) && this.takes(e))) {
            Box box = e.getBoundingBox().expand(0.35);
            double d = box.contains(from) ? 0.0 : box.raycast(from, end).map(p -> p.squaredDistanceTo(from)).orElse(Double.MAX_VALUE);
            if (d < near) {
                near = d;
                first = e;
            }
        }
        if (first != null) {
            this.middle(first.getBoundingBox().getCenter());
            this.hold(first);
        } else if (block.getType() != HitResult.Type.MISS) {
            this.middle(end);
            this.state(WALL);
            this.wall(block);
        } else {
            this.middle(end);
            if (end.squaredDistanceTo(root) > this.reach() * this.reach()) {
                this.comeBack();
            }
        }
    }

    // ---- what a thing is that is no creature
    @Override
    public void updateTrackedPositionAndAngles(double x, double y, double z, float yaw, float pitch, int steps, boolean interpolate) {
        this.toX = x;
        this.toY = y;
        this.toZ = z;
        this.steps = 2;
        this.setRotation(yaw, pitch);
    }

    @Override
    public boolean shouldRender(double distance) {
        return distance < 128.0 * 128.0;
    }

    @Override
    public boolean shouldSave() {
        return false;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
    }

    @Override
    public Packet<ClientPlayPacketListener> createSpawnPacket() {
        return new EntitySpawnS2CPacket(this);
    }

    @Override
    public boolean isPushedByFluids() {
        return false;
    }

    /** Whether the way from here to there is free of ground and walls. */
    protected boolean open(Vec3d from, Vec3d to) {
        return this.getWorld().raycast(new RaycastContext(from, to, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, this)).getType() == HitResult.Type.MISS;
    }

    protected boolean solid(BlockPos at) {
        return !this.getWorld().getBlockState(at).getCollisionShape(this.getWorld(), at).isEmpty();
    }
}
