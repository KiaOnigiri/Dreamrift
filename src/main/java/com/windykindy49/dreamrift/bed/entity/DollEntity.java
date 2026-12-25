package com.windykindy49.dreamrift.bed.entity;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.House;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.block.BlockState;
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
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * The mistress of the doll's house. By light she is a doll of porcelain in a chair by the fire. In the dark she gets up and goes from room to room, her
 * hands before her: she had two buttons for eyes and has one, and cannot see with it either. She goes by what she hears and by what she touches; whoever
 * stands still she passes by. When she has been through the house she goes out of it and to the bed, for there is somebody there who has two.
 */
public class DollEntity extends Foe {
    private static final TrackedData<Boolean> SITS = DataTracker.registerData(DollEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Integer> HOLDS = DataTracker.registerData(DollEntity.class, TrackedDataHandlerRegistry.INTEGER);
    /** How long she looks through her house before she goes out of it, in ticks. */
    public static int SEARCHES = 2600;
    /** From how far she hears one who runs, and one who walks upright, in blocks; and how near one has to be for her to touch them. */
    public static double RUNS = 16.0, WALKS = 5.0, TOUCHES = 1.0;
    /** How long she holds whom she has caught, in ticks; and for how long after that she does not want them. */
    public static int HOLD = 18, LETS_BE = 70;
    /** The rooms of her house in the order she goes through them: each front room, and what is behind it. */
    private static final double[][] ROUND = {{186.0, 2, 18.0}, {186.0, 2, 6.5}, {175.0, 2, 7.5}, {164.0, 2, 6.5}, {164.0, 2, 19.0}, {174.5, 2, 17.0}, {173.0, 2, 7.5}, {177.5, 10, 7.5}, {186.0, 10, 6.5}, {184.0, 10, 18.5}, {175.0, 10, 16.0},
        {162.5, 10, 19.0}, {164.0, 10, 6.5}, {173.0, 10, 7.5}, {177.5, 18, 7.5}, {186.0, 18, 6.5}, {184.0, 18, 18.5}, {175.0, 18, 16.0}, {162.0, 18, 19.0}, {164.0, 18, 6.5}, {177.5, 18, 7.5}, {173.0, 10, 7.5}, {177.5, 10, 7.5}, {173.0, 2, 7.5}};
    private final Map<UUID, Long> heard = new HashMap<>(), notThis = new HashMap<>();
    private final Map<UUID, Vec3d> were = new HashMap<>();
    private Vec3d sound;
    private int goes, stands, been, holding, stuck;
    private LivingEntity held;
    /** For the client: how far her hands are stretched out before her. */
    public float feels, feelsWas;

    public DollEntity(EntityType<? extends DollEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 70.0).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.22).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 6.0).add(EntityAttributes.GENERIC_ARMOR, 6.0)
            .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.7).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 64.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(SITS, false);
        this.dataTracker.startTracking(HOLDS, 0);
    }

    /** Whether she is in her chair by the fire. */
    public boolean sits() {
        return this.dataTracker.get(SITS);
    }

    public void sit() {
        this.dataTracker.set(SITS, true);
    }

    /** Whom she holds by the face just now, for the client. */
    public int held() {
        return this.dataTracker.get(HOLDS);
    }

    @Override
    public float dread() {
        return 1.3F * this.size();
    }

    /** She has to go through doors. */
    @Override
    protected float grows() {
        return 0.35F;
    }

    @Override
    protected void gotUp() {
        this.dataTracker.set(SITS, false);
        this.playSound(BedSounds.DOLL_UP, 1.0F, 1.0F);
    }

    /** Something was loud: she goes to where it was. */
    public void hears(Vec3d where, float loud) {
        if (!this.thing() && where.squaredDistanceTo(this.getPos()) < MathHelper.square(RUNS * (0.6 + loud))) {
            this.sound = where;
        }
    }

    // ------------------------------------------------------------------ what she knows of whoever is there
    private void listens() {
        long now = this.getWorld().getTime();
        for (PlayerEntity p : this.getWorld().getPlayers()) {
            Vec3d was = this.were.put(p.getUuid(), p.getPos());
            if (was == null || p.isSpectator() || p.isCreative() || p.squaredDistanceTo(this) > RUNS * RUNS || this.notThis.getOrDefault(p.getUuid(), 0L) > now) {
                continue;
            }
            double way = was.multiply(1.0, 0.0, 1.0).distanceTo(p.getPos().multiply(1.0, 0.0, 1.0)), far = Math.sqrt(p.squaredDistanceTo(this));
            boolean soft = com.windykindy49.dreamrift.bed.item.Toys3.Slippers.on(p);
            boolean loud = !soft && (p.isSprinting() && way > 0.5 || !p.isSneaking() && way > 0.3 && far < WALKS) || p.getY() - was.y > 0.4 && !p.isClimbing() && far < WALKS * 2.0 || p.handSwinging && far < WALKS * 2.0;
            if (loud) {
                this.heard.put(p.getUuid(), now + 45L);
                this.sound = p.getPos();
            }
        }
        for (Iterator<Map.Entry<UUID, Long>> it = this.heard.entrySet().iterator(); it.hasNext();) {
            if (it.next().getValue() < now) {
                it.remove();
            }
        }
    }

    /** Whoever makes no sound is not there, unless her fingers come upon them. */
    @Override
    protected boolean hidden(LivingEntity who) {
        if (super.hidden(who) || this.notThis.getOrDefault(who.getUuid(), 0L) > this.getWorld().getTime()) {
            return true;
        }
        if (!(who instanceof PlayerEntity)) {
            return who.squaredDistanceTo(this) > 9.0;
        }
        double near = TOUCHES + this.getWidth() * 0.5 + who.getWidth() * 0.5;
        return !this.heard.containsKey(who.getUuid()) && who.squaredDistanceTo(this) > near * near;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            this.feelsWas = this.feels;
            this.feels = MathHelper.clamp(this.feels + (this.thing() ? -0.12F : 0.06F), 0.0F, 1.0F);
            return;
        }
        if (this.age % 5 == 0 && !this.thing()) {
            this.listens();
        }
        if (this.held != null) {
            this.keepsHold();
        }
    }

    private void keepsHold() {
        LivingEntity who = this.held;
        if (this.thing() || !who.isAlive() || who.isRemoved() || who.squaredDistanceTo(this) > 12.0) {
            this.letsGo();
            return;
        }
        Vec3d at = this.getPos().add(Vec3d.fromPolar(0.0F, this.getYaw()).multiply(this.getWidth() * 0.5 + who.getWidth() * 0.5 + 0.35));
        who.setVelocity(at.subtract(who.getPos()).multiply(0.5, 0.0, 0.5).add(0.0, Math.min(0.0, who.getVelocity().y), 0.0));
        who.velocityModified = true;
        if (--this.holding <= 0) {
            // not this one: it has nobody else's eye in it
            who.damage(this.getDamageSources().mobAttack(this), this.blow());
            Vec3d push = Vec3d.fromPolar(0.0F, this.getYaw()).multiply(0.7);
            who.setVelocity(push.x, 0.28, push.z);
            who.velocityModified = true;
            this.playSound(BedSounds.DOLL_NO, 0.9F, 1.0F);
            this.letsGo();
        }
    }

    private void letsGo() {
        if (this.held != null) {
            this.notThis.put(this.held.getUuid(), this.getWorld().getTime() + LETS_BE);
            this.heard.remove(this.held.getUuid());
        }
        this.held = null;
        this.sound = null;
        this.stands = 30;
        this.dataTracker.set(HOLDS, 0);
    }

    // ------------------------------------------------------------------ where she goes
    /** Whether a place, in the measure of the room, is in her house or on the way out of it. */
    private static boolean indoors(Vec3d p) {
        return p.x > House.X0 - 1 && p.x < House.X1 + 2 && p.z < House.Z1 + 6 && p.y > 0.5;
    }

    @Override
    protected void march() {
        NightRun run = this.run();
        if (run == null) {
            return;
        }
        Vec3d here = Rooms.local(this.getPos());
        this.goes++;
        if (this.stands > 0) {
            this.stands--;
            this.getNavigation().stop();
            // she turns about, and feels
            this.setYaw(this.getYaw() + MathHelper.sin(this.age * 0.11F) * 3.2F);
            this.bodyYaw = this.getYaw();
            return;
        }
        if (this.sound != null) {
            if (this.sound.squaredDistanceTo(this.getPos()) < 4.0 || this.gets(this.sound, 1.25)) {
                this.sound = null;
                this.stands = 36;
                this.playSound(BedSounds.DOLL_FEELS, 0.8F, 0.95F + this.random.nextFloat() * 0.1F);
            }
            return;
        }
        if (indoors(here)) {
            if (this.goes > SEARCHES) {
                this.gets(run.at(175.0, 0.0, House.Z1 + 9.0), 0.9);
                return;
            }
            double[] next = ROUND[this.been % ROUND.length];
            if (this.gets(run.at(next[0], next[1], next[2]), 1.15)) {
                this.been++;
                if (this.random.nextInt(3) > 0) {
                    this.stands = 24 + this.random.nextInt(30);
                    this.playSound(BedSounds.DOLL_FEELS, 0.7F, 0.95F + this.random.nextFloat() * 0.1F);
                }
            }
            return;
        }
        super.march();
    }

    /** Goes to a place through rooms and over stairs. True when she has come to it, or cannot. */
    private boolean gets(Vec3d to, double pace) {
        if (to.squaredDistanceTo(this.getPos()) < 2.6) {
            this.stuck = 0;
            return true;
        }
        if (this.getNavigation().isIdle() || this.age % 20 == 0) {
            boolean way = this.getNavigation().startMovingTo(to.x, to.y, to.z, pace);
            this.stuck = way && !this.getNavigation().isIdle() ? Math.max(0, this.stuck - 1) : this.stuck + 1;
        }
        if (this.stuck > 6) {
            this.stuck = 0;
            return true;
        }
        return false;
    }

    @Override
    protected void go(Vec3d to, boolean hunts) {
        if (this.held != null) {
            return;
        }
        if (indoors(Rooms.local(this.getPos())) || Rooms.local(to).y > 1.0) {
            if (this.age % 5 == 0 || this.getNavigation().isIdle()) {
                this.getNavigation().startMovingTo(to.x, to.y, to.z, hunts ? 1.3 : 0.9);
            }
            return;
        }
        this.getNavigation().stop();
        this.face(to, hunts ? 14.0F : 8.0F);
        double pace = hunts ? 0.26 : 0.19;
        Vec3d ahead = Vec3d.fromPolar(0.0F, this.getYaw()).multiply(pace);
        this.setVelocity(ahead.x, this.horizontalCollision && this.isOnGround() ? 0.42 : this.getVelocity().y, ahead.z);
    }

    @Override
    protected double reach() {
        return 0.7;
    }

    @Override
    protected int pause() {
        return 40;
    }

    /** She takes them by the face, and feels it. */
    @Override
    protected void bite(LivingEntity target) {
        this.held = target;
        this.holding = HOLD;
        this.dataTracker.set(HOLDS, target.getId());
        this.getNavigation().stop();
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, HOLD + 4, 4, false, false, false));
        this.playSound(BedSounds.DOLL_GRAB, 1.0F, 1.0F);
        if (target instanceof ServerPlayerEntity sp) {
            this.playSound(BedSounds.DOLL_FEELS, 0.8F, 1.1F);
            com.windykindy49.dreamrift.bed.night.BedLearn.met(sp, this);
        }
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        boolean hurt = super.damage(source, amount);
        if (hurt && this.held != null && source.getAttacker() != null && this.random.nextInt(3) > 0) {
            this.letsGo();
        }
        if (hurt && source.getAttacker() instanceof PlayerEntity p) {
            this.sound = p.getPos();
        }
        return hurt;
    }

    // ------------------------------------------------------------------ her eye
    /** What she is given she takes between her fingers and knows what it is. */
    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        if (stack.isOf(BedItems.BUTTON)) {
            if (!this.getWorld().isClient()) {
                this.playSound(BedSounds.DOLL_NO, 0.8F, 1.1F);
            }
            return ActionResult.success(this.getWorld().isClient());
        }
        if (!stack.isOf(BedItems.BLACK_BUTTON) || !this.isAlive()) {
            return super.interactMob(player, hand);
        }
        NightRun run = this.run();
        if (!this.getWorld().isClient() && run != null && player instanceof ServerPlayerEntity sp) {
            if (!player.getAbilities().creativeMode) {
                stack.decrement(1);
            }
            this.letsGo();
            run.house.sees(this, sp);
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    @Override
    protected void turnsUnseen(NightRun run) {
        // (in her chair she sits as she was set)
        if (!this.sits()) {
            super.turnsUnseen(run);
        }
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(BedSounds.DOLL_STEP, 0.55F, 0.95F + this.random.nextFloat() * 0.1F);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.thing() ? null : BedSounds.DOLL_IDLE;
    }

    @Override
    public int getMinAmbientSoundDelay() {
        return 170;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return BedSounds.DOLL_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return BedSounds.DOLL_FALLS;
    }

    @Override
    protected void dropLoot(DamageSource source, boolean causedByPlayer) {
        this.dropStack(new ItemStack(BedItems.SCRAP, 1 + this.random.nextInt(2)));
        this.dropStack(new ItemStack(BedItems.BUTTON, 1 + this.random.nextInt(2)));
    }
}
