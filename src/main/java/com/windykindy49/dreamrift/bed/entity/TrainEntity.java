package com.windykindy49.dreamrift.bed.entity;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.night.BedLearn;
import com.windykindy49.dreamrift.bed.room.Track;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * One car of the toy train: the engine, or one of the three it draws. Where the train is, is one number, how far along the line it has come;
 * the engine keeps it and the others are told, so that they hang together whatever happens. Both sides of the game reckon it and it moves
 * without a jerk.
 */
public class TrainEntity extends Entity {
    private static final TrackedData<Byte> CAR = DataTracker.registerData(TrainEntity.class, TrackedDataHandlerRegistry.BYTE);
    private static final TrackedData<Float> ALONG = DataTracker.registerData(TrainEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> PACE = DataTracker.registerData(TrainEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Boolean> WOUND = DataTracker.registerData(TrainEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    /** How many cars there are with the engine, and how far each hangs behind the one before. */
    public static final int CARS = 4;
    public static final double GAP = 5.2;
    /** How fast the train goes, in blocks a tick. */
    public static double FASTEST = 0.45;
    /** How long it goes when it has been wound, in ticks. */
    public static int WINDS = 3200;
    /** How long it stands at a halt, in ticks. */
    public static int STOPS = 70;
    private int wound, stands;
    private double along, pace;
    public float wheels, wheelsWas;

    public TrainEntity(EntityType<? extends TrainEntity> type, World world) {
        super(type, world);
        this.noClip = true;
        this.setNoGravity(true);
        this.intersectionChecked = true;
    }

    public void place(int car, double along) {
        this.dataTracker.set(CAR, (byte)car);
        this.along = along;
        this.dataTracker.set(ALONG, (float)along);
        this.settle();
    }

    public int car() {
        return this.dataTracker.get(CAR);
    }

    public double pace() {
        return this.pace;
    }

    public boolean wound() {
        return this.dataTracker.get(WOUND);
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(CAR, (byte)0);
        this.dataTracker.startTracking(ALONG, 0.0F);
        this.dataTracker.startTracking(PACE, 0.0F);
        this.dataTracker.startTracking(WOUND, false);
    }

    @Override
    public boolean canHit() {
        return !this.isRemoved();
    }

    @Override
    public boolean isCollidable() {
        return false;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.car() > 0 && this.getPassengerList().size() < 2;
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (hand == Hand.OFF_HAND) {
            return ActionResult.PASS;
        }
        if (this.getWorld().isClient()) {
            return ActionResult.SUCCESS;
        }
        if (this.car() == 0) {
            if (player.getStackInHand(hand).isOf(BedItems.KEY)) {
                this.wind(player);
            } else if (this.wound > 0) {
                this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(), BedSounds.TRAIN_WHISTLE, SoundCategory.PLAYERS, 1.2F, 1.0F);
                com.windykindy49.dreamrift.bed.night.Child.loud(this, 1.5F);
                this.stands = Math.min(this.stands, 5);
            } else {
                // there is a hole in its side for a key
                player.sendMessage(Text.translatable("message.dreamrift.bed.train_key").formatted(Formatting.GRAY), true);
            }
            return ActionResult.CONSUME;
        }
        return !player.shouldCancelInteraction() && player.startRiding(this) ? ActionResult.CONSUME : ActionResult.PASS;
    }

    public void wind(PlayerEntity by) {
        this.wound = WINDS;
        this.dataTracker.set(WOUND, true);
        this.stands = 30;
        this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(), BedSounds.CAR_WIND, SoundCategory.PLAYERS, 1.0F, 0.7F);
        if (by instanceof ServerPlayerEntity sp) {
            BedLearn.learn(sp, "bed_town");
        }
    }

    @Override
    protected void updatePassengerPosition(Entity passenger, PositionUpdater updater) {
        int n = this.getPassengerList().indexOf(passenger);
        Vec3d ahead = Vec3d.fromPolar(0.0F, this.getYaw());
        double off = this.getPassengerList().size() > 1 ? n == 0 ? 0.7 : -0.7 : 0.0;
        updater.accept(passenger, this.getX() + ahead.x * off, this.getY() + 0.72 + passenger.getHeightOffset(), this.getZ() + ahead.z * off);
        if (passenger instanceof LivingEntity) {
            float by = MathHelper.wrapDegrees(this.getYaw() - this.prevYaw);
            if (Math.abs(by) < 40.0F) {
                passenger.setYaw(passenger.getYaw() + by);
                passenger.setHeadYaw(passenger.getHeadYaw() + by);
            }
        }
    }

    /** Stands where its number says. */
    private void settle() {
        int plot = Rooms.is(this.getWorld()) ? Rooms.plotAt(this.getX()) : 0;
        double[] p = Track.at(this.along - this.car() * GAP), front = Track.at(this.along - this.car() * GAP + 1.4), rear = Track.at(this.along - this.car() * GAP - 1.4);
        Vec3d at = Rooms.at(plot, p[0], Track.HIGH, p[1]);
        this.setPosition(at);
        float yaw = (float)(Math.atan2(front[1] - rear[1], front[0] - rear[0]) * 180.0 / Math.PI) - 90.0F;
        this.setYaw(this.prevYaw + MathHelper.wrapDegrees(yaw - this.prevYaw));
    }

    private TrainEntity engine() {
        if (this.car() == 0) {
            return this;
        }
        for (TrainEntity t : this.getWorld().getEntitiesByClass(TrainEntity.class, this.getBoundingBox().expand(GAP * CARS + 4.0), t -> t.car() == 0)) {
            return t;
        }
        return null;
    }

    @Override
    public void tick() {
        super.tick();
        if (!Rooms.is(this.getWorld())) {
            if (!this.getWorld().isClient()) {
                this.discard();
            }
            return;
        }
        this.wheelsWas = this.wheels;
        if (this.getWorld().isClient()) {
            this.pace = this.dataTracker.get(PACE);
            double told = this.dataTracker.get(ALONG);
            this.along += this.pace;
            // what the server says is a little old: only a real difference is put right, and gently
            double off = Math.IEEEremainder(told - this.along, Track.LONG);
            this.along += Math.abs(off) > 4.0 ? off : off * 0.12;
        } else {
            this.drive();
        }
        this.wheels += (float)this.pace * 75.0F;
        this.settle();
    }

    private void drive() {
        if (this.car() > 0) {
            TrainEntity e = this.engine();
            if (e != null) {
                this.along = e.along;
                this.pace = e.pace;
            }
        } else {
            double goal = 0.0;
            if (this.wound > 0) {
                this.wound--;
                if (this.stands > 0) {
                    if (--this.stands == 0) {
                        this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(), BedSounds.TRAIN_WHISTLE, SoundCategory.PLAYERS, 1.0F, 1.0F);
                        com.windykindy49.dreamrift.bed.night.Child.loud(this, 1.5F);
                        this.pace = 0.02;
                    }
                } else {
                    goal = FASTEST;
                    for (double stop : Track.STOPS) {
                        double to = (stop - this.along % Track.LONG + Track.LONG) % Track.LONG;
                        if (to < 8.0 && to > 0.05) {
                            goal = Math.max(0.05, FASTEST * to / 8.0);
                        } else if (to <= 0.05 || to > Track.LONG - Math.max(0.06, this.pace)) {
                            if (this.pace < 0.2) {
                                this.stands = STOPS;
                                goal = 0.0;
                                this.pace = 0.0;
                                this.along += 0.12;
                            }
                        }
                    }
                }
                if (this.wound == 0) {
                    this.dataTracker.set(WOUND, false);
                }
            }
            this.pace += MathHelper.clamp(goal - this.pace, -0.03, 0.008);
            this.along = (this.along + this.pace) % Track.LONG;
            if (this.pace > 0.05 && this.age % 16 == 0) {
                this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(), BedSounds.TRAIN_GO, SoundCategory.PLAYERS, 0.6F, 0.7F + (float)(this.pace / FASTEST) * 0.35F);
            }
            // whoever of those that get up in the dark stands on the line is thrown off it
            if (this.pace > 0.12) {
                List<Foe> hit = this.getWorld().getEntitiesByClass(Foe.class, this.getBoundingBox().expand(0.5, 0.2, 0.5), LivingEntity::isAlive);
                for (Foe f : hit) {
                    if (f.damage(this.getDamageSources().generic(), 8.0F)) {
                        double[] p = Track.at(this.along);
                        f.addVelocity(p[2] * 0.4 - p[3] * 0.6, 0.4, p[3] * 0.4 + p[2] * 0.6);
                    }
                }
            }
        }
        if (this.age % 5 == 0) {
            this.dataTracker.set(ALONG, (float)this.along);
        }
        if (Math.abs(this.dataTracker.get(PACE) - this.pace) > 0.004 || this.pace == 0.0) {
            this.dataTracker.set(PACE, (float)this.pace);
        }
    }

    @Override
    public void updateTrackedPositionAndAngles(double x, double y, double z, float yaw, float pitch, int steps, boolean interpolate) {
        // it is reckoned here; what is told of it is only how far along it is
    }

    @Override
    public ItemStack getPickBlockStack() {
        return ItemStack.EMPTY;
    }

    /** The room remembers how far the train has come, and sets it on the line again. */
    @Override
    public boolean shouldSave() {
        return false;
    }

    public void restore(double along, int wound) {
        this.along = along;
        this.wound = wound;
        this.dataTracker.set(WOUND, wound > 0);
        this.dataTracker.set(ALONG, (float)along);
        this.settle();
    }

    public double along() {
        return this.along;
    }

    public int left() {
        return this.wound;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
    }
}
