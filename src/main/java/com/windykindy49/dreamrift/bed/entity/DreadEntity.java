package com.windykindy49.dreamrift.bed.entity;

import com.windykindy49.dreamrift.bed.room.Dread;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.joml.Vector3f;

/**
 * What another child is afraid of, as it goes about its room: she who stands in the dark under the floor, he who lives where water goes out, he who comes with the thunder, she who lies down on whatever
 * sounds. None of them can be struck, any more than one's own fears can. What they do is reckoned where the night of that room is (see {@link com.windykindy49.dreamrift.bed.other.Visit}); here they are seen.
 */
public class DreadEntity extends Entity {
    private static final TrackedData<Byte> KIND = DataTracker.registerData(DreadEntity.class, TrackedDataHandlerRegistry.BYTE), STATE = DataTracker.registerData(DreadEntity.class, TrackedDataHandlerRegistry.BYTE), NEAR = DataTracker.registerData(DreadEntity.class, TrackedDataHandlerRegistry.BYTE),
        RECOILS = DataTracker.registerData(DreadEntity.class, TrackedDataHandlerRegistry.BYTE);
    private static final TrackedData<Vector3f> AIM = DataTracker.registerData(DreadEntity.class, TrackedDataHandlerRegistry.VECTOR3F);
    /** For whoever looks: when it began what it does; where its head is, on the way to where it wants to be; how it has come along. */
    public int since, recoiled = -1000;
    public Vec3d head = Vec3d.ZERO, headWas = Vec3d.ZERO;
    public float gone, goneWas, swing, swingWas;
    private int steps;
    private double toX, toY, toZ, toYaw;

    public DreadEntity(EntityType<? extends DreadEntity> type, World world) {
        super(type, world);
        this.noClip = true;
        this.setNoGravity(true);
        this.ignoreCameraFrustum = true;
    }

    public void of(Dread kind) {
        this.dataTracker.set(KIND, (byte)kind.ordinal());
        this.calculateDimensions();
    }

    public Dread kind() {
        return Dread.of(this.dataTracker.get(KIND));
    }

    public int state() {
        return this.dataTracker.get(STATE);
    }

    public void state(int state) {
        this.dataTracker.set(STATE, (byte)state);
    }

    /** How near the bed he has come, in steps. */
    public int near() {
        return this.dataTracker.get(NEAR);
    }

    public void near(int steps) {
        this.dataTracker.set(NEAR, (byte)steps);
    }

    public void recoils() {
        this.dataTracker.set(RECOILS, (byte)(this.dataTracker.get(RECOILS) + 1));
    }

    /** Where its head wants to be, from where it stands. */
    public Vector3f aim() {
        return this.dataTracker.get(AIM);
    }

    public void aim(double x, double y, double z) {
        this.dataTracker.set(AIM, new Vector3f((float)x, (float)y, (float)z));
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(KIND, (byte)0);
        this.dataTracker.startTracking(STATE, (byte)0);
        this.dataTracker.startTracking(NEAR, (byte)0);
        this.dataTracker.startTracking(RECOILS, (byte)0);
        this.dataTracker.startTracking(AIM, new Vector3f(0.0F, 3.0F, 4.0F));
    }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (KIND.equals(data)) {
            this.calculateDimensions();
        } else if (STATE.equals(data)) {
            this.since = this.age;
        } else if (RECOILS.equals(data)) {
            this.recoiled = this.age;
        }
    }

    @Override
    public EntityDimensions getDimensions(EntityPose pose) {
        return switch (this.dataTracker == null ? Dread.HEIGHT : this.kind()) {
            case HEIGHT -> EntityDimensions.fixed(6.0F, 12.0F);
            case WATER -> EntityDimensions.fixed(6.0F, 4.0F);
            case STORM -> EntityDimensions.fixed(8.0F, 26.0F);
            case SILENCE -> EntityDimensions.fixed(3.4F, 8.0F);
        };
    }

    @Override
    public void updateTrackedPositionAndAngles(double x, double y, double z, float yaw, float pitch, int steps, boolean interpolate) {
        this.toX = x;
        this.toY = y;
        this.toZ = z;
        this.toYaw = yaw;
        this.steps = 4;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient()) {
            return;
        }
        if (this.steps > 0) {
            this.setPosition(this.getX() + (this.toX - this.getX()) / this.steps, this.getY() + (this.toY - this.getY()) / this.steps, this.getZ() + (this.toZ - this.getZ()) / this.steps);
            this.setYaw(this.getYaw() + MathHelper.wrapDegrees((float)this.toYaw - this.getYaw()) / this.steps);
            this.steps--;
        }
        Vector3f a = this.aim();
        this.headWas = this.head;
        double quick = this.kind() == Dread.HEIGHT ? this.state() == 3 ? 0.42 : 0.11 : 0.2;
        this.head = this.head.lerp(new Vec3d(a.x, a.y, a.z), quick);
        this.goneWas = this.gone;
        double by = Math.hypot(this.getX() - this.prevX, this.getZ() - this.prevZ);
        this.gone += (float)Math.min(2.0, by);
        this.swingWas = this.swing;
        this.swing += (float)(0.10 + Math.min(0.9, by) * 0.7);
    }

    @Override
    public boolean canHit() {
        return false;
    }

    @Override
    protected Text getDefaultName() {
        return Text.translatable("entity.dreamrift.bed_dread." + this.kind().id);
    }

    @Override
    public Box getVisibilityBoundingBox() {
        return this.getBoundingBox().expand(40.0);
    }

    @Override
    public boolean shouldRender(double distance) {
        return true;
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
}
