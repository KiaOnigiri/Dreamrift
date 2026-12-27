package com.windykindy49.dreamrift.quiet.entity;

import com.windykindy49.dreamrift.guard.Mind;
import com.windykindy49.dreamrift.quiet.Duty;
import com.windykindy49.dreamrift.quiet.QuietThings;
import com.windykindy49.dreamrift.quiet.Stride;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * The moth that eats. It has a napkin about its neck and goes from plant to plant, and the more it has eaten the lower it flies. It cannot leave a lamp alone: one that hangs somewhat aside keeps it busy for a good while. A blow with
 * a pillow lays it on its back.
 */
public class MothEntity extends NightEntity {
    /** How long it is at one mouthful, in ticks; after how many it can hardly fly; how far off it sees a lamp, and for how long one keeps it. */
    public static int CHEWS = 38, FULL = 6, SEES = 12, KEPT = 170, DOWN = 46;
    public static final byte FLIES = 0, EATS = 1, LIES = 2;
    private static final TrackedData<Byte> STATE = DataTracker.registerData(MothEntity.class, TrackedDataHandlerRegistry.BYTE);
    private static final TrackedData<Byte> FED = DataTracker.registerData(MothEntity.class, TrackedDataHandlerRegistry.BYTE);
    private final float way;
    private Vec3d meal, lamp;
    private int chewed, lured, down, shut, squeezes;
    /** On the side of whoever looks: how far its wings are folded, how far it lies on its back, how round it has grown; and where in the beat its wings are. */
    public float folds, foldsBefore, lies, liesBefore, fed, fedBefore, beat, beatBefore, roll, rollBefore;

    public MothEntity(EntityType<? extends MothEntity> type, World world) {
        super(type, world);
        this.way = this.random.nextFloat() * 6.28F;
        this.setNoGravity(true);
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return made(9.0, 0.2).add(EntityAttributes.GENERIC_FLYING_SPEED, 0.2);
    }

    @Override
    protected Stride goes() {
        return Stride.inAir(this);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(STATE, FLIES);
        this.dataTracker.startTracking(FED, (byte)0);
    }

    public byte state() {
        return this.dataTracker.get(STATE);
    }

    private void state(byte now) {
        if (this.state() != now) {
            this.dataTracker.set(STATE, now);
        }
    }

    /** How much it has in it, 0 to 1. */
    public float fed() {
        return MathHelper.clamp(this.dataTracker.get(FED) / (float)FULL, 0.0F, 1.0F);
    }

    private double pace() {
        return this.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED) / 0.2 * MathHelper.lerp(this.fed(), 1.0F, 0.5F);
    }

    /** It lies on its back, and kicks. */
    private boolean lies() {
        if (this.down <= 0) {
            return false;
        }
        this.down--;
        this.state(LIES);
        this.there(false);
        this.setVelocity(this.getVelocity().multiply(0.8, 1.0, 0.8).add(0.0, this.isOnGround() ? 0.0 : -0.05, 0.0));
        if (this.down == 0) {
            this.setVelocity(0.0, 0.3, 0.0);
            this.state(FLIES);
        }
        return true;
    }

    @Override
    protected void comes(Duty duty) {
        if (this.lies()) {
            return;
        }
        // ---- a lamp
        if (this.lured > 0) {
            this.lured--;
            BlockState s = this.getWorld().getBlockState(BlockPos.ofFloored(this.lamp));
            if (s.getLuminance() < 9) {
                this.lured = 0;
            }
            this.circles(this.lamp);
            return;
        }
        if (this.age % 30 == this.getId() % 30 && this.random.nextInt(2) == 0) {
            this.lamp = this.shines(duty);
            if (this.lamp != null) {
                this.lured = KEPT + this.random.nextInt(80);
                return;
            }
        }
        // ---- a meal
        if (this.age % 20 == this.getId() % 20 || this.meal == null) {
            Vec3d was = this.meal;
            this.meal = duty.piece(this);
            if (was != null && !was.equals(this.meal)) {
                this.chewed = 0;
            }
        }
        if (this.meal == null) {
            this.circles(duty.head());
            return;
        }
        Vec3d to = this.meal.add(0.0, 0.5, 0.0).subtract(this.getPos());
        double far = to.length();
        if (far < 0.55) {
            this.state(EATS);
            this.there(true);
            this.noClip = false;
            this.setVelocity(to.multiply(0.3));
            if (++this.chewed % 9 == 4) {
                this.playSound(QuietThings.MUNCHES, 0.6F, 1.0F + this.random.nextFloat() * 0.2F);
            }
            if (this.chewed >= CHEWS) {
                this.chewed = 0;
                if (duty.bites(this.meal)) {
                    this.dataTracker.set(FED, (byte)Math.min(FULL, this.dataTracker.get(FED) + 1));
                }
                this.meal = null;
            }
            return;
        }
        this.state(FLIES);
        this.there(false);
        this.goesTo(duty, to, far);
    }

    /** By the ways the air goes; the last bit of it straight. Where everything is shut it flutters at the wall for a moment, and then it is through: they get into any cupboard. */
    private void goesTo(Duty duty, Vec3d to, double far) {
        if (far > 3.0 && this.squeezes <= 0) {
            Vec3d next = this.stride.drifts(duty);
            if (next != null) {
                this.shut = 0;
                Vec3d off = next.add(0.0, 1.0, 0.0).subtract(this.getPos());
                this.flies(off, far);
                return;
            }
            if (!this.stride.arrived(duty) && ++this.shut < 12) {
                this.flies(new Vec3d((this.random.nextDouble() - 0.5) * 2.0, (this.random.nextDouble() - 0.4) * 2.0, (this.random.nextDouble() - 0.5) * 2.0), 1.0);
                return;
            }
            if (this.shut >= 12) {
                this.shut = 0;
                this.squeezes = 70;
            }
        }
        if (this.squeezes > 0) {
            this.squeezes--;
        }
        this.noClip = this.squeezes > 0;
        this.flies(to, far);
    }

    private void flies(Vec3d to, double far) {
        float t = this.age * 0.17F + this.way;
        double pace = this.pace(), loose = MathHelper.clamp((far - 0.6) / 4.0, 0.0, 1.0);
        Vec3d flat = new Vec3d(-to.z, 0.0, to.x);
        flat = flat.lengthSquared() < 1.0E-4 ? Vec3d.ZERO : flat.normalize();
        // (they never fly straight: up at every beat, and down between)
        Vec3d aim = to.normalize().multiply(0.16 * pace).add(flat.multiply(MathHelper.sin(t) * 0.10 * loose)).add(0.0, (MathHelper.sin(t * 2.3F) * 0.07 + 0.02) * loose - 0.03 * this.fed(), 0.0);
        this.setVelocity(this.getVelocity().lerp(aim, 0.2));
        this.faces(this.getPos().add(this.getVelocity()), 14.0F);
    }

    /** Round and round it. */
    private void circles(Vec3d about) {
        this.state(FLIES);
        this.there(false);
        this.noClip = false;
        float t = this.age * 0.14F + this.way;
        Vec3d to = about.add(MathHelper.cos(t) * 1.0, 0.35 + MathHelper.sin(t * 1.9F) * 0.4, MathHelper.sin(t) * 1.0).subtract(this.getPos());
        this.setVelocity(this.getVelocity().lerp(to.length() > 1.4 ? to.normalize().multiply(0.17 * this.pace()) : to.multiply(0.12), 0.25));
        this.faces(about, 20.0F);
    }

    /** A lamp it can see, that hangs aside from what it has come for. */
    private Vec3d shines(Duty duty) {
        Vec3d best = null, bed = duty.head();
        double least = SEES * SEES;
        for (int n = 0; n < 90; n++) {
            BlockPos p = this.getBlockPos().add(this.random.nextInt(2 * SEES + 1) - SEES, this.random.nextInt(9) - 5, this.random.nextInt(2 * SEES + 1) - SEES);
            if (this.getWorld().getBlockState(p).getLuminance() < 10) {
                continue;
            }
            Vec3d at = Vec3d.ofCenter(p);
            double far = at.squaredDistanceTo(this.getPos());
            if (far < least && at.squaredDistanceTo(bed) > 5.0 * 5.0) {
                least = far;
                best = at;
            }
        }
        return best;
    }

    @Override
    protected void kept(Duty duty) {
        if (!this.lies()) {
            this.state(FLIES);
        }
    }

    /** A blow with something soft lays it on its back. */
    @Override
    public void takeKnockback(double strength, double x, double z) {
        super.takeKnockback(strength, x, z);
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        boolean soft = source.getAttacker() instanceof PlayerEntity p && source.getSource() == p && p.getMainHandStack().isOf(QuietThings.PILLOW) || source.getSource() instanceof PillowShotEntity;
        boolean hurt = super.damage(source, this.down > 0 ? amount * 1.6F : amount);
        if (hurt && this.isAlive()) {
            this.chewed = 0;
            this.squeezes = 0;
            this.lured = 0;
            if (soft) {
                this.noClip = false;
                this.down = DOWN;
            }
        }
        return hurt;
    }

    @Override
    public float yields(Mind.Way way) {
        return way == Mind.Way.CALLED ? 1.6F : 1.0F;
    }

    @Override
    public void heads(Vec3d to, double pace) {
        Vec3d off = to.add(0.0, 1.0, 0.0).subtract(this.getPos());
        this.noClip = false;
        if (off.lengthSquared() < 2.6) {
            this.circles(to.add(0.0, 0.8, 0.0));
        } else {
            this.flies(off, off.length());
        }
    }

    @Override
    public void stays() {
        this.setVelocity(this.getVelocity().multiply(0.6));
    }

    @Override
    public int light() {
        return 1 + (this.fed() >= 1.0F ? 2 : 0);
    }

    @Override
    public void travel(Vec3d movementInput) {
        if (this.isLogicalSideForUpdatingMovement()) {
            this.move(net.minecraft.entity.MovementType.SELF, this.getVelocity());
        }
        this.updateLimbs(false);
    }

    @Override
    public void tick() {
        boolean sleeps = com.windykindy49.dreamrift.core.Slumber.sleeps(this);
        if (sleeps && !this.getWorld().isClient()) {
            this.setVelocity(this.getVelocity().multiply(0.7, 0.9, 0.7).add(0.0, -0.03, 0.0));
            this.state(EATS);
        }
        super.tick();
        if (this.getWorld().isClient()) {
            this.foldsBefore = this.folds;
            this.liesBefore = this.lies;
            this.fedBefore = this.fed;
            this.beatBefore = this.beat;
            this.rollBefore = this.roll;
            byte s = this.state();
            this.folds += ((s == EATS ? 1.0F : 0.0F) - this.folds) * 0.18F;
            this.lies += ((s == LIES ? 1.0F : 0.0F) - this.lies) * 0.3F;
            this.fed += (this.fed() - this.fed) * 0.1F;
            this.beat += s == FLIES ? 0.95F - 0.2F * this.fed : s == LIES ? 1.5F : 0.0F;
            this.roll += (MathHelper.clamp(MathHelper.wrapDegrees(this.getYaw() - this.prevYaw) * 2.0F, -24.0F, 24.0F) - this.roll) * 0.2F;
            if (s == FLIES && this.age % 9 == this.getId() % 9) {
                // the dust off its wings
                this.getWorld().addParticle(QuietThings.FLUFF, this.getX(), this.getY() + 0.3, this.getZ(), 0.0, -0.01, 0.0);
            }
        }
    }

    @Override
    protected void updatePostDeath() {
        this.noClip = false;
        if (!this.getWorld().isClient()) {
            this.setVelocity(this.getVelocity().multiply(0.8).add(0.0, -0.05, 0.0));
            this.move(net.minecraft.entity.MovementType.SELF, this.getVelocity());
        }
        super.updatePostDeath();
    }

    @Override
    protected void fall(double heightDifference, boolean onGround, BlockState state, BlockPos landedPosition) {
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected MoveEffect getMoveEffect() {
        return MoveEffect.NONE;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.state() == FLIES ? QuietThings.FLUTTERS : null;
    }

    @Override
    public int getMinAmbientSoundDelay() {
        return 34;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return QuietThings.MOTH_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return QuietThings.MOTH_DUST;
    }
}
