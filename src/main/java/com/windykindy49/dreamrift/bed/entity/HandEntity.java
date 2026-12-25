package com.windykindy49.dreamrift.bed.entity;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.block.Fort;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.night.BedLearn;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Room;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * The hand under the bed. In the evening a lost glove lies on the floor by the edge of it, a little farther out than one would like. In the dark there is
 * somebody's arm in it, black and shaggy, and it feels for whoever comes nearer than ten blocks to the edge. It does not like to have its fingers shone at.
 */
public class HandEntity extends Foe {
    /** 0 lies there; 1 goes about on its fingers; 2 has got hold of somebody; 3 is a fist and draws back. */
    private static final TrackedData<Byte> HOW = DataTracker.registerData(HandEntity.class, TrackedDataHandlerRegistry.BYTE);
    private static final TrackedData<Integer> HOLDS = DataTracker.registerData(HandEntity.class, TrackedDataHandlerRegistry.INTEGER);
    /** How far out it reaches, in blocks from the edge of the bed; how fast it goes along it and out, in blocks a tick; how long it drags one, in ticks; how long it stays away when it has been shone at. */
    public static double REACHES = 10.0, SLIDES = 0.40, LUNGES = 0.42;
    public static int DRAGS = 16, SHY = 110;
    /** Its way along the bed: the foot of it, from west to east, and round the corner its long side. */
    private static final double FOOT = 41.0, WHOLE = 135.0;
    private double along = 62.0, out = 1.6;
    private int flees, rests, holding, taps;
    private boolean torn;
    private LivingEntity held;
    /** For the client: how far its fingers are closed. */
    public float shuts, shutsWas;

    public HandEntity(EntityType<? extends HandEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
        this.noClip = true;
        this.ignoreCameraFrustum = true;
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 60.0).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.2).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 5.0).add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(HOW, (byte)0);
        this.dataTracker.startTracking(HOLDS, 0);
    }

    public int how() {
        return this.dataTracker.get(HOW);
    }

    private void how(int how) {
        if (this.how() != how) {
            this.dataTracker.set(HOW, (byte)how);
        }
    }

    public int held() {
        return this.dataTracker.get(HOLDS);
    }

    /** Lies down somewhere by the edge: so far along it. */
    public void lie(double along) {
        this.along = MathHelper.clamp(along, 1.0, WHOLE - 1.0);
        this.out = 1.6;
        this.stand();
    }

    @Override
    protected float grows() {
        return 0.2F;
    }

    @Override
    public float dread() {
        return this.out > -2.0 ? 0.9F : 0.3F;
    }

    // ------------------------------------------------------------------ where it is
    /** The point of the edge it is at, in the measure of the room, and which way is out from there: x, z, and x, z again. */
    private static double[] edge(double along) {
        return along < FOOT ? new double[]{6.0 + along, Room.BED_Z0, 0.0, -1.0} : new double[]{Room.BED_X1 + 1.0, 150.0 + along - FOOT, 1.0, 0.0};
    }

    /** How far along the edge this place is, and how far out from there: the nearer of the two sides counts. */
    private static double[] from(Vec3d p) {
        double east = p.x - Room.BED_X1 - 1.0, north = Room.BED_Z0 - p.z;
        if (east >= north) {
            return new double[]{FOOT + MathHelper.clamp(p.z - 150.0, 0.0, WHOLE - FOOT), east, p.z < 148.0 ? 148.0 - p.z : 0.0};
        }
        return new double[]{MathHelper.clamp(p.x - 6.0, 0.0, FOOT), north, p.x > 48.0 ? p.x - 48.0 : 0.0};
    }

    private void stand() {
        NightRun run = this.run();
        if (run == null) {
            return;
        }
        double[] e = edge(this.along);
        Vec3d at = run.at(e[0] + e[2] * this.out, 0.0, e[1] + e[3] * this.out);
        this.setPosition(at);
        float yaw = e[2] > 0.0 ? -90.0F : 180.0F;
        this.setYaw(yaw);
        this.bodyYaw = yaw;
        this.setVelocity(Vec3d.ZERO);
    }

    private void out(double to, double pace) {
        this.out = this.out < to ? Math.min(to, this.out + pace) : Math.max(to, this.out - pace);
    }

    // ------------------------------------------------------------------ what it does
    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            this.shutsWas = this.shuts;
            float to = this.how() >= 2 ? 1.0F : 0.0F;
            this.shuts += MathHelper.clamp(to - this.shuts, -0.12F, 0.22F);
        }
    }

    @Override
    protected void mobTick() {
        NightRun run = this.run();
        if (run == null) {
            return;
        }
        if (!run.dark()) {
            this.lets();
            this.how(run.phase() == NightRun.Phase.EVENING ? 0 : 3);
            if (run.phase() != NightRun.Phase.EVENING) {
                this.out(-7.0, 0.3);
                this.stand();
            }
            return;
        }
        if (this.thing() && run.ticks() < this.wakes) {
            return;
        }
        if (this.rests > 0) {
            this.rests--;
        }
        if (this.shone() || this.thing()) {
            if (this.flees <= 0) {
                this.playSound(BedSounds.HAND_SHRINKS, 1.6F, 1.0F);
            }
            this.flees = SHY;
            this.lets();
        }
        if (this.flees > 0) {
            this.flees--;
            this.how(3);
            this.out(-7.0, 0.55);
            this.stand();
            return;
        }
        if (this.held != null) {
            this.drags(run);
            return;
        }
        PlayerEntity prey = null;
        double near = Double.MAX_VALUE;
        double[] there = null;
        for (PlayerEntity p : run.players()) {
            Vec3d l = Rooms.local(p.getPos());
            double[] f = from(l);
            if (p.isCreative() || p.isSpectator() || l.y > 7.0 || f[1] > REACHES || f[1] < -8.0 || f[2] > 3.0 || Fort.hides(p)) {
                continue;
            }
            double q = Math.abs(f[0] - this.along) + Math.max(0.0, f[1]);
            if (q < near) {
                near = q;
                prey = p;
                there = f;
            }
        }
        if (prey == null) {
            // under there it waits; and now and then it feels about at the edge
            boolean peeps = this.age % 260 < 90;
            this.out(peeps ? 1.2 : -4.5, 0.12);
            this.along += peeps ? 0.0 : MathHelper.sin(this.age * 0.004F + this.getId()) * 0.06;
            this.along = MathHelper.clamp(this.along, 1.0, WHOLE - 1.0);
            this.how(1);
            this.steps(peeps ? 40 : 0);
            this.stand();
            return;
        }
        double off = there[0] - this.along;
        this.along += MathHelper.clamp(off, -SLIDES, SLIDES);
        this.how(1);
        if (Math.abs(off) > 5.0) {
            // first along under the edge, then out
            this.out(Math.min(this.out, 1.0), LUNGES);
            this.steps(7);
        } else {
            this.out(Math.min(REACHES, there[1] - 0.4), this.rests > 0 ? 0.05 : LUNGES * (0.55 + 0.45 * Math.min(1.0, near / 5.0)));
            this.steps(5);
        }
        this.stand();
        if (this.rests <= 0 && prey.squaredDistanceTo(this) < MathHelper.square(1.5 + prey.getWidth() * 0.5) && prey.getY() - this.getY() < 2.6) {
            this.held = prey;
            this.holding = DRAGS;
            this.how(2);
            this.dataTracker.set(HOLDS, prey.getId());
            this.playSound(BedSounds.HAND_GRABS, 1.6F, 1.0F);
            prey.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, DRAGS + 3, 4, false, false, false));
            if (prey instanceof ServerPlayerEntity sp) {
                BedLearn.met(sp, this);
            }
        }
    }

    /** Its fingers on the boards: like somebody who drums on a table. */
    private void steps(int every) {
        if (every > 0 && ++this.taps % every == 0) {
            this.playSound(BedSounds.HAND_STEP, 0.6F, 0.9F + this.random.nextFloat() * 0.2F);
        }
    }

    private void drags(NightRun run) {
        LivingEntity who = this.held;
        if (!who.isAlive() || who.isRemoved() || who.squaredDistanceTo(this) > 16.0) {
            // (whoever has torn free of it has a moment before it feels for them again)
            this.lets();
            this.rests = 30;
            return;
        }
        this.out(-1.0, 0.34);
        this.stand();
        who.setVelocity(this.getPos().subtract(who.getPos()).multiply(0.45));
        who.velocityModified = true;
        if (--this.holding <= 0) {
            who.damage(this.getDamageSources().mobAttack(this), this.blow());
            double[] e = edge(this.along);
            who.setVelocity(e[2] * 0.75, 0.32, e[3] * 0.75);
            who.velocityModified = true;
            this.lets();
            this.rests = 70;
            this.flees = 34;
        }
    }

    private void lets() {
        if (this.held != null) {
            this.held = null;
            this.dataTracker.set(HOLDS, 0);
        }
    }

    // (all of this it does in its own way)
    @Override
    protected void go(Vec3d to, boolean hunts) {
    }

    @Override
    protected void bite(LivingEntity target) {
    }

    @Override
    protected void turnsUnseen(NightRun run) {
    }

    /** It cannot be killed: nobody knows what it belongs to. Whoever strikes it is let go; and when it has had enough it stays away for a while, and is whole again. */
    @Override
    public boolean damage(DamageSource source, float amount) {
        if (source.isOf(net.minecraft.entity.damage.DamageTypes.GENERIC_KILL)) {
            return super.damage(source, amount);
        }
        NightRun run = this.run();
        if (run != null && (!run.dark() || this.flees > 0)) {
            // a glove; and under the bed nobody gets at it
            return false;
        }
        boolean hurt = super.damage(source, Math.min(amount, this.getHealth() - 0.5F));
        if (hurt && this.held != null) {
            this.lets();
            this.rests = 30;
        }
        if (hurt && !this.getWorld().isClient() && this.getHealth() <= 2.0F) {
            this.setHealth(this.getMaxHealth());
            this.flees = SHY * 3;
            this.playSound(BedSounds.HAND_SHRINKS, 1.8F, 0.8F);
            if (!this.torn) {
                // (what stays between one's fingers is black, and shaggy)
                this.torn = true;
                this.dropStack(new ItemStack(BedItems.FUR, 1 + this.random.nextInt(2)));
                this.dropStack(new ItemStack(BedItems.SCRAP, 2));
            }
        }
        return hurt;
    }

    @Override
    protected void updatePostDeath() {
        this.out(-9.0, 0.6);
        this.stand();
        if (++this.deathTime >= 20 && !this.getWorld().isClient()) {
            this.discard();
        }
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isInsideWall() {
        return false;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return BedSounds.HAND_SHRINKS;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return BedSounds.HAND_SHRINKS;
    }
}
