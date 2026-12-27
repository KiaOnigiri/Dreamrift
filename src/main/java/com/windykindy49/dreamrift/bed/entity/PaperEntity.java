package com.windykindy49.dreamrift.bed.entity;

import com.windykindy49.dreamrift.bed.other.Elsewhere;
import com.windykindy49.dreamrift.bed.other.Tale;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/** Whoever and whatever there is in a book: cut out of paper, and as flat as paper is. */
public class PaperEntity extends Entity {
    public enum Kind {
        HARE(4.0F, 5.0F, false), WOLF(8.0F, 7.0F, false), TAB(3.0F, 5.0F, true), FLAP(9.0F, 9.0F, true), DOOR(13.0F, 12.0F, true), FOUND(4.0F, 6.0F, false), WAX(3.0F, 3.0F, true), ERASER(6.0F, 5.0F, false);

        final float wide, high;
        final boolean touched;

        Kind(float wide, float high, boolean touched) {
            this.wide = wide;
            this.high = high;
            this.touched = touched;
        }
    }

    private static final TrackedData<Byte> KIND = DataTracker.registerData(PaperEntity.class, TrackedDataHandlerRegistry.BYTE), LOOK = DataTracker.registerData(PaperEntity.class, TrackedDataHandlerRegistry.BYTE), STATE = DataTracker.registerData(PaperEntity.class, TrackedDataHandlerRegistry.BYTE);
    /** For whoever looks: since when it does what it does; how far a flap stands open; how far it has gone. */
    public int since = -1000;
    public float open, openWas, gone, goneWas;
    /** What it is to the book: which of the flaps, which of the tabs. */
    public int number;
    private int steps, busy;
    private double toX, toY, toZ, toYaw;

    public PaperEntity(EntityType<? extends PaperEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
        this.noClip = true;
    }

    public PaperEntity of(Kind kind, int look) {
        this.dataTracker.set(KIND, (byte)kind.ordinal());
        this.dataTracker.set(LOOK, (byte)look);
        this.calculateDimensions();
        return this;
    }

    public Kind kind() {
        return Kind.values()[Math.floorMod(this.dataTracker.get(KIND), Kind.values().length)];
    }

    /** Which picture it has: of the five who hide, of what is painted on the flap. */
    public int look() {
        return this.dataTracker.get(LOOK);
    }

    public void look(int n) {
        this.dataTracker.set(LOOK, (byte)n);
    }

    public int state() {
        return this.dataTracker.get(STATE);
    }

    public void state(int state) {
        this.dataTracker.set(STATE, (byte)state);
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(KIND, (byte)0);
        this.dataTracker.startTracking(LOOK, (byte)0);
        this.dataTracker.startTracking(STATE, (byte)0);
    }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (KIND.equals(data)) {
            this.calculateDimensions();
            this.setBoundingBox(this.calculateBoundingBox());
        } else if (STATE.equals(data)) {
            this.since = this.age;
        }
    }

    @Override
    public EntityDimensions getDimensions(EntityPose pose) {
        Kind k = this.dataTracker == null ? Kind.TAB : this.kind();
        return EntityDimensions.fixed(k.wide, k.high);
    }

    /** It is flat: a flap lies in the front of its house, and what rides in a slot is no thicker than the slot. */
    @Override
    protected Box calculateBoundingBox() {
        if (this.dataTracker == null) {
            return super.calculateBoundingBox();
        }
        Kind k = this.kind();
        double half = k.wide * 0.5;
        return switch (k) {
            case FLAP, DOOR -> new Box(this.getX() - 0.3, this.getY(), this.getZ() - half, this.getX() + 0.1, this.getY() + k.high, this.getZ() + half);
            case HARE, WOLF -> new Box(this.getX() - half, this.getY(), this.getZ() - 0.3, this.getX() + half, this.getY() + k.high, this.getZ() + 0.3);
            default -> super.calculateBoundingBox();
        };
    }

    @Override
    public boolean canHit() {
        return !this.isRemoved() && this.kind().touched;
    }

    @Override
    public void updateTrackedPositionAndAngles(double x, double y, double z, float yaw, float pitch, int steps, boolean interpolate) {
        this.toX = x;
        this.toY = y;
        this.toZ = z;
        this.toYaw = yaw;
        this.steps = 3;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.busy > 0) {
            this.busy--;
        }
        if (!this.getWorld().isClient()) {
            return;
        }
        if (this.steps > 0) {
            this.setPosition(this.getX() + (this.toX - this.getX()) / this.steps, this.getY() + (this.toY - this.getY()) / this.steps, this.getZ() + (this.toZ - this.getZ()) / this.steps);
            this.setYaw(this.getYaw() + MathHelper.wrapDegrees((float)this.toYaw - this.getYaw()) / this.steps);
            this.steps--;
        }
        this.openWas = this.open;
        this.open += ((this.state() > 0 ? 1.0F : 0.0F) - this.open) * 0.24F;
        this.goneWas = this.gone;
        this.gone += (float)Math.min(2.0, Math.hypot(this.getX() - this.prevX, this.getZ() - this.prevZ));
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (hand == Hand.OFF_HAND) {
            return ActionResult.PASS;
        }
        if (player instanceof ServerPlayerEntity sp && this.busy == 0) {
            this.busy = 5;
            Tale t = Elsewhere.tale(this);
            if (t != null) {
                t.touched(this, sp);
            }
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    @Override
    public boolean handleAttack(Entity attacker) {
        return true;
    }

    @Override
    public Box getVisibilityBoundingBox() {
        return this.getBoundingBox().expand(8.0);
    }

    @Override
    public boolean shouldRender(double distance) {
        return distance < 180.0 * 180.0;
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
