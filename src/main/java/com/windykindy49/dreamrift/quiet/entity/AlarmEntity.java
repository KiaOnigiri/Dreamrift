package com.windykindy49.dreamrift.quiet.entity;

import com.windykindy49.dreamrift.guard.Mind;
import com.windykindy49.dreamrift.quiet.Duty;
import com.windykindy49.dreamrift.quiet.PillowItem;
import com.windykindy49.dreamrift.quiet.QuietThings;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * It is five, and in a moment it will ring. An alarm clock on two feet that runs for the bed as fast as they will carry it. Where it gets there it rings, and where it is broken it rings as well: the only thing to
 * do is to knock it over, far from the bed, and to put the pillow on it.
 */
public class AlarmEntity extends NightEntity {
    /** How much its ringing takes of the depth of a sleep right by the bed, in all; how long it rings, and how long it lies on its back when it has been knocked over, in ticks. */
    public static double RINGS = 34.0;
    public static int RING = 44, LIES = 70;
    private static final TrackedData<Byte> STATE = DataTracker.registerData(AlarmEntity.class, TrackedDataHandlerRegistry.BYTE);
    public static final byte RUNS = 0, OVER = 1, RINGING = 2;
    private int left, smothered;
    /** On the side of whoever looks: how far it has been knocked over, and how it shakes. */
    public float over, overBefore, rings, ringsBefore;

    public AlarmEntity(EntityType<? extends AlarmEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return made(8.0, 0.30);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(STATE, RUNS);
    }

    public byte state() {
        return this.dataTracker.get(STATE);
    }

    @Override
    protected void comes(Duty duty) {
        switch (this.state()) {
            case OVER -> {
                this.lies();
                return;
            }
            case RINGING -> {
                this.rings(duty);
                return;
            }
            default -> {
            }
        }
        boolean there = this.stride.tick(duty, 1.0);
        if (there) {
            this.ring();
            return;
        }
        // it ticks, and the nearer it comes the faster
        double far = Math.sqrt(this.squaredDistanceTo(duty.head()));
        int every = (int)MathHelper.lerp(MathHelper.clamp(far / 24.0, 0.0, 1.0), 4.0, 14.0);
        if (this.age % every == 0) {
            this.playSound(this.age / every % 2 == 0 ? QuietThings.TICK : QuietThings.TOCK, 0.75F, 1.0F + (float)(1.0 - Math.min(1.0, far / 24.0)) * 0.25F);
        }
    }

    @Override
    protected void kept(Duty duty) {
        if (this.state() == RINGING) {
            this.rings(duty);
        } else if (this.state() == OVER) {
            this.lies();
        }
    }

    private void lies() {
        this.stride.stays();
        if (this.age % 9 == 0) {
            this.playSound(QuietThings.TICK, 0.5F, 1.35F);
        }
        if (--this.left <= 0) {
            this.dataTracker.set(STATE, RUNS);
            this.setVelocity(0.0, 0.32, 0.0);
        }
    }

    private void ring() {
        if (this.state() == RINGING) {
            return;
        }
        this.dataTracker.set(STATE, RINGING);
        this.left = RING;
        this.playSound(QuietThings.RINGS, 2.2F, 1.0F);
    }

    /** It is heard all over the island; right by the bed nobody sleeps through it, and from the rim they hear half as much. */
    private void rings(Duty duty) {
        this.stride.stays();
        double far = Math.sqrt(this.squaredDistanceTo(duty.head()));
        duty.heard((float)(RINGS / RING * MathHelper.clampedLerp(1.0, 0.18, (far - 2.0) / 22.0)), this.getPos(), this);
        if (this.age % 6 == 0) {
            this.setVelocity((this.random.nextDouble() - 0.5) * 0.3, 0.14, (this.random.nextDouble() - 0.5) * 0.3);
        }
        if (--this.left <= 0) {
            ServerWorld world = (ServerWorld)this.getWorld();
            world.playSound(null, this.getX(), this.getY(), this.getZ(), QuietThings.SPRING, SoundCategory.HOSTILE, 0.8F, 1.0F);
            world.spawnParticles(new net.minecraft.particle.ItemStackParticleEffect(net.minecraft.particle.ParticleTypes.ITEM, new net.minecraft.item.ItemStack(net.minecraft.item.Items.CLOCK)), this.getX(), this.getBodyY(0.5), this.getZ(), 9, 0.15, 0.15, 0.15, 0.09);
            duty.gone(this);
            this.discard();
        }
    }

    /** Knocked over, it lies on its back and kicks. */
    public void topples() {
        if (this.state() == RUNS) {
            this.dataTracker.set(STATE, OVER);
            this.left = LIES;
            this.playSound(QuietThings.CLATTER, 0.7F, 0.95F + this.random.nextFloat() * 0.1F);
        }
    }

    /** The pillow is put on it, and that is the end of it: all one hears is that something hums under there for a while. */
    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (!player.getStackInHand(hand).isOf(QuietThings.PILLOW) || !this.isAlive()) {
            return ActionResult.PASS;
        }
        if (player instanceof ServerPlayerEntity && this.getWorld() instanceof ServerWorld world) {
            Duty duty = Duty.of(this);
            world.playSound(null, this.getX(), this.getY(), this.getZ(), QuietThings.SMOTHERED, SoundCategory.PLAYERS, 0.9F, 1.0F);
            com.windykindy49.dreamrift.quiet.QuietLearn.by(player, "smother");
            world.spawnParticles(QuietThings.FEATHER, this.getX(), this.getBodyY(0.6), this.getZ(), 6, 0.2, 0.1, 0.2, 0.03);
            if (duty != null) {
                duty.fell(this);
            }
            this.discard();
        }
        return ActionResult.success(player.getWorld().isClient());
    }

    @Override
    public int light() {
        return 3;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (nothing(source, amount)) {
            return false;
        }
        if (source.getAttacker() instanceof PlayerEntity && PillowItem.soft(source)) {
            // a pillow does it no harm: it goes head over heels
            this.topples();
            return !this.getWorld().isClient();
        }
        return super.damage(source, amount);
    }

    @Override
    public void onDeath(DamageSource source) {
        // broken: and now it rings
        if (!this.getWorld().isClient() && this.state() != RINGING && Duty.of(this) != null && !source.isOf(net.minecraft.entity.damage.DamageTypes.GENERIC_KILL)) {
            this.setHealth(1.0F);
            this.dead = false;
            this.ring();
            return;
        }
        super.onDeath(source);
    }

    /** Whoever stands guard with a blade or a light lets it be: broken it rings as well. */
    @Override
    public boolean feels(Blow with) {
        return with == Blow.DOWN;
    }

    /** It has been wound up: nothing makes it sleep, and it does not know how to forget. */
    @Override
    public float yields(Mind.Way way) {
        return way == Mind.Way.ASLEEP || way == Mind.Way.LOST ? 0.0F : this.state() == RINGING ? 0.0F : 1.0F;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            this.overBefore = this.over;
            this.ringsBefore = this.rings;
            this.over += ((this.state() == OVER ? 1.0F : 0.0F) - this.over) * 0.3F;
            this.rings += ((this.state() == RINGING ? 1.0F : 0.0F) - this.rings) * 0.4F;
        }
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return QuietThings.CLATTER;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return QuietThings.SPRING;
    }
}
