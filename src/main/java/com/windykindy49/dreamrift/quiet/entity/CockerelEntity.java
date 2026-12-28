package com.windykindy49.dreamrift.quiet.entity;

import com.windykindy49.dreamrift.bed.BedNet;
import com.windykindy49.dreamrift.quiet.Daybreak;
import com.windykindy49.dreamrift.quiet.Duty;
import com.windykindy49.dreamrift.quiet.QuietThings;
import com.windykindy49.dreamrift.quiet.block.SpentLightBlock;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * The First Cockerel. He is the end of the night: he has swallowed the sun, and when he crows for the third time there is no more sleeping for anybody. He sits down on the roof and draws breath, and all that
 * while nothing harms him; it is the crow itself that has to be stopped: with a pillow in his beak, with a thread about his neck, with a cloth over his head. Then he comes down off the roof like a sack, and for
 * a while one can get at him. In between he is down there himself, and pecks, and stamps, and beats his wings so that every lamp goes out.
 */
public class CockerelEntity extends HostileEntity {
    /** How much life he has, and how much more for each who watches besides the first; what his beak does, and his foot. */
    public static double LIFE = 280.0, MORE = 160.0, PECK = 7.0, STOMP = 6.0;
    /** For how long he draws breath the first time (each time a little less), for how long he lies there afterwards, and for how long he fights on the ground, in ticks. */
    public static int BREATH = 104, DAZED = 120, FIGHTS = 520;
    /** What part of his life each crow gives back to him that nobody has stopped. */
    public static double REVIVES = 0.3;
    /** How often he has to crow. */
    public static int THIRD = 3;
    /** How long a crow lasts, and from when on it is too late to stop it. */
    public static final int CROW = 66, COUNTS = 40;

    public static final byte COMES = 0, PERCHES = 1, BREATHES = 2, CROWS = 3, CHOKES = 4, FALLS = 5, LIES = 6, RISES = 7, STANDS = 8, PECKS = 9, STOMPS = 10, FLAPS = 11, FLIES = 12, BEATEN = 13;
    /** How long it takes till he has given the sun back, and is no larger than a cock should be; and when, in that, it leaves him, and when he crows with a voice of his own. */
    public static final int GIVES = 176, SUN = 58, SMALL = 104, OWN = 136;

    /** By what a crow is stopped. */
    public enum By {
        PILLOW, THREAD, CLOTH
    }

    private static final TrackedData<Byte> STATE = DataTracker.registerData(CockerelEntity.class, TrackedDataHandlerRegistry.BYTE), CROWED = DataTracker.registerData(CockerelEntity.class, TrackedDataHandlerRegistry.BYTE);
    private static final TrackedData<Integer> NOOSE = DataTracker.registerData(CockerelEntity.class, TrackedDataHandlerRegistry.INTEGER), CLOTH = DataTracker.registerData(CockerelEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Boolean> STUFFED = DataTracker.registerData(CockerelEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    private final ServerBossBar bar = new ServerBossBar(this.getDisplayName(), BossBar.Color.YELLOW, BossBar.Style.PROGRESS);
    /** Whoever has struck him, or stopped him. */
    public final Set<UUID> fought = new HashSet<>();
    /** For how long he has been doing what he does. */
    public int since;
    private Vec3d perch, from = Vec3d.ZERO, to = Vec3d.ZERO, aim = Vec3d.ZERO;
    private int whole = 20, fight, rest, still, dazed, stuffs, cloths, pulled, tight, slack, row;
    private double high;
    private By last;
    private boolean dry = true, given;

    /** On the side of whoever looks: how he holds himself, each now and a tick ago. */
    public static final int WINGS = 0, NECK = 1, BEAK = 2, CROUCH = 3, LIE = 4, CHEST = 5, SUNK = 6, TUCK = 7, HEAT = 8, ALL = 9;
    public final float[] pose = new float[ALL], poseBefore = new float[ALL], shines = new float[3], shinesBefore = new float[3];
    public float beats, beatsBefore, spins, spinsBefore;

    public CockerelEntity(EntityType<? extends CockerelEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 0;
        this.setStepHeight(1.6F);
        this.setPersistent();
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return HostileEntity.createHostileAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 280.0).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 7.0).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.30)
            .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48.0).add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0).add(EntityAttributes.GENERIC_ARMOR, 8.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(STATE, COMES);
        this.dataTracker.startTracking(CROWED, (byte)0);
        this.dataTracker.startTracking(NOOSE, 0);
        this.dataTracker.startTracking(CLOTH, 0);
        this.dataTracker.startTracking(STUFFED, false);
    }

    @Override
    protected void initGoals() {
    }

    public byte state() {
        return this.dataTracker.get(STATE);
    }

    private void now(byte state) {
        this.dataTracker.set(STATE, state);
        this.since = 0;
    }

    /** How often he has crowed. */
    public int crowed() {
        return this.dataTracker.get(CROWED);
    }

    /** Whether a pillow sticks in his beak. */
    public boolean stuffed() {
        return this.dataTracker.get(STUFFED);
    }

    /** Who has a thread about his neck; null if nobody has. */
    public Entity puller() {
        int id = this.dataTracker.get(NOOSE);
        return id == 0 ? null : this.getWorld().getEntityById(id - 1);
    }

    /** What colour the cloth is that has been thrown over his head; -1 if there is none. */
    public int cloth() {
        return this.dataTracker.get(CLOTH) - 1;
    }

    /** For how long he draws breath now. */
    public int breath() {
        return Math.max(56, BREATH - this.crowed() * 14);
    }

    /** Whether he may still be stopped. */
    public boolean crowing() {
        return this.state() == BREATHES && this.since > 6 || this.state() == CROWS && this.since < COUNTS;
    }

    /** Where his beak is. */
    public Vec3d beak() {
        float yaw = this.bodyYaw * 0.017453292F;
        double up = this.state() == LIES ? 0.9 : this.state() == CROWS ? 4.5 : 4.0, far = this.state() == LIES ? -2.4 : 1.2;
        return this.getPos().add(-MathHelper.sin(yaw) * far, up, MathHelper.cos(yaw) * far);
    }

    // ------------------------------------------------------------------------------------------------ how he comes

    /** He sets out from where it dawns, and makes for the highest place there is. */
    public void sets(Vec3d from, Vec3d perch, int watchers) {
        double life = LIFE + MORE * Math.max(0, watchers - 1);
        this.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(life);
        this.setHealth((float)life);
        this.perch = perch;
        this.refreshPositionAndAngles(from.x, from.y, from.z, 90.0F, 0.0F);
        this.goes(COMES, perch, 96, 4.0);
    }

    private void goes(byte state, Vec3d to, int ticks, double high) {
        this.from = this.getPos();
        this.to = to;
        this.whole = Math.max(1, ticks);
        this.high = high;
        this.setNoGravity(true);
        this.noClip = true;
        this.now(state);
        double x = to.x - this.from.x, z = to.z - this.from.z;
        if (x * x + z * z > 1.0) {
            this.turns((float)(MathHelper.atan2(z, x) * 57.2957795) - 90.0F, 180.0F);
        }
    }

    /** One tick farther on his way through the air; true when he is there. */
    private boolean flies() {
        float t = Math.min(1.0F, this.since / (float)this.whole), u = this.state() == FALLS ? t : t * t * (3.0F - 2.0F * t);
        this.setVelocity(Vec3d.ZERO);
        this.fallDistance = 0.0F;
        this.setPosition(this.from.lerp(this.to, u).add(0.0, 4.0 * this.high * u * (1.0F - u), 0.0));
        if (this.state() != FALLS && this.since % 10 == 3) {
            this.playSound(QuietThings.COCK_WINGS, 1.6F, 0.9F + this.random.nextFloat() * 0.15F);
        }
        return this.since >= this.whole;
    }

    private void turns(float yaw, float quick) {
        this.setYaw(MathHelper.stepUnwrappedAngleTowards(this.getYaw(), yaw, quick));
        this.bodyYaw = this.headYaw = this.getYaw();
    }

    private void faces(Vec3d at, float quick) {
        double x = at.x - this.getX(), z = at.z - this.getZ();
        if (x * x + z * z > 0.04) {
            this.turns((float)(MathHelper.atan2(z, x) * 57.2957795) - 90.0F, quick);
        }
    }

    private ServerPlayerEntity nearest(Duty duty) {
        ServerPlayerEntity best = null;
        double least = Double.MAX_VALUE;
        for (ServerPlayerEntity p : duty.inside()) {
            double far = p.squaredDistanceTo(this);
            if (p.isAlive() && !p.isSpectator() && far < least) {
                least = far;
                best = p;
            }
        }
        return best;
    }

    // ------------------------------------------------------------------------------------------------ what he does

    @Override
    protected void mobTick() {
        Duty duty = Duty.of(this);
        if (duty == null || this.perch == null) {
            return;
        }
        ServerWorld world = (ServerWorld)this.getWorld();
        this.since++;
        if (this.age % 10 == 1) {
            this.told(duty);
        }
        this.bar.setPercent(MathHelper.clamp(this.getHealth() / this.getMaxHealth(), 0.0F, 1.0F));
        this.noosed();
        if (this.state() == PECKS || this.state() == STOMPS || this.state() == FLAPS) {
            // (he has only so much time down here, whatever he does with it)
            this.fight--;
        }
        switch (this.state()) {
            case COMES, FLIES -> {
                if (!this.flies()) {
                    return;
                }
                if (this.onto) {
                    this.onto = this.noClip = false;
                    this.setNoGravity(false);
                    this.playSound(QuietThings.COCK_LANDS, 1.4F, 1.1F);
                    this.dust(world, 40, 1.4);
                    this.now(STANDS);
                } else {
                    this.sits(duty, world);
                }
            }
            case PERCHES -> {
                this.stays();
                if (this.since >= 18) {
                    this.stuffs = this.cloths = 0;
                    this.now(BREATHES);
                    this.playSound(QuietThings.COCK_BREATH, 2.4F, 96.0F / this.breath() * 1.02F);
                }
            }
            case BREATHES -> this.breathes(duty);
            case CROWS -> this.crows(duty, world);
            case CHOKES -> {
                this.stays();
                if (this.since % 4 == 1) {
                    Vec3d b = this.beak();
                    world.spawnParticles(QuietThings.PLUME, b.x, b.y - 0.5, b.z, 4, 0.3, 0.4, 0.3, 0.08);
                }
                if (this.since >= 17) {
                    this.comesDown(duty);
                }
            }
            case FALLS -> {
                if (this.flies()) {
                    this.lands(duty, world);
                }
            }
            case LIES -> {
                this.stays();
                if (this.since >= this.dazed) {
                    this.dataTracker.set(CLOTH, 0);
                    this.now(RISES);
                    this.playSound(QuietThings.COCK_CLUCK, 1.6F, 0.9F);
                }
            }
            case RISES -> {
                this.stays();
                if (this.since >= 24) {
                    this.fight = this.dry ? FIGHTS - this.crowed() * 40 : 0;
                    this.rest = 16;
                    this.now(STANDS);
                }
            }
            case STANDS -> this.walks(duty);
            case PECKS -> this.pecks(world);
            case STOMPS -> this.stomps(duty, world);
            case FLAPS -> this.flaps(duty, world);
            case BEATEN -> this.gives(duty, world);
            default -> {
            }
        }
    }

    private void stays() {
        this.setVelocity(this.noClip ? Vec3d.ZERO : new Vec3d(0.0, this.getVelocity().y, 0.0));
        this.fallDistance = 0.0F;
    }

    /** He sits down on the roof, and everybody in the house hears that. */
    private void sits(Duty duty, ServerWorld world) {
        this.setPosition(this.to);
        this.now(PERCHES);
        this.playSound(QuietThings.COCK_LANDS, 2.0F, 1.0F);
        this.shakes(0.7F);
        duty.heard(2.5F, this.getPos(), this);
        BlockState on = world.getBlockState(BlockPos.ofFloored(this.getX(), this.getY() - 0.2, this.getZ()));
        if (!on.isAir()) {
            world.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, on), this.getX(), this.getY() + 0.1, this.getZ(), 46, 0.9, 0.1, 0.9, 0.15);
        }
        Daybreak.opens(duty, this);
    }

    private void shakes(float hard) {
        Duty duty = Duty.of(this);
        if (duty != null && !duty.inside().isEmpty()) {
            BedNet.shakes(duty.inside().get(0), hard, this.getPos());
        }
    }

    /** He draws breath, and the sun comes up his throat. */
    private void breathes(Duty duty) {
        this.stays();
        ServerPlayerEntity p = this.nearest(duty);
        if (p != null) {
            this.faces(p.getPos(), 5.0F);
        }
        if (this.since >= this.breath()) {
            this.now(CROWS);
            this.playSound(QuietThings.COCK_CROWS, 5.0F, 1.0F);
        }
    }

    private void crows(Duty duty, ServerWorld world) {
        this.stays();
        if (this.since == COUNTS) {
            this.dataTracker.set(CROWED, (byte)(this.crowed() + 1));
            this.heal((float)(this.getMaxHealth() * REVIVES));
            this.shakes(1.0F);
            Daybreak.crowed(duty, this, this.crowed());
        }
        if (this.since > COUNTS && this.since % 3 == 0) {
            Vec3d b = this.beak();
            float yaw = this.bodyYaw * 0.017453292F;
            world.spawnParticles(QuietThings.STREAK, b.x, b.y, b.z, 0, -MathHelper.sin(yaw) + (this.random.nextDouble() - 0.5) * 0.7, 0.25 + this.random.nextDouble() * 0.4, MathHelper.cos(yaw) + (this.random.nextDouble() - 0.5) * 0.7, 0.8);
        }
        if (this.since >= CROW && this.crowed() < THIRD) {
            // and now he comes down himself
            Vec3d down = Daybreak.ground(duty, this, null);
            this.dry = down != null && Daybreak.dry(duty, down);
            if (down == null || !this.dry) {
                this.now(PERCHES);
                return;
            }
            this.fight = FIGHTS - this.crowed() * 40;
            this.rest = 20;
            this.onto = true;
            this.goes(FLIES, down, 34, 1.6);
        }
    }

    /** Whether he is on his way to the ground, and not to the roof. */
    private boolean onto;

    /** Where he sits, if it is not where he meant to. */
    public void perch(Vec3d at) {
        this.perch = at;
        this.setPosition(at);
    }

    /** Off the roof he comes, any way up. */
    private void comesDown(Duty duty) {
        Vec3d down = Daybreak.ground(duty, this, this.last == By.THREAD ? this.puller() : null);
        this.dry = down != null && Daybreak.dry(duty, down);
        this.dataTracker.set(NOOSE, 0);
        this.goes(FALLS, down == null ? this.getPos() : down, 21, this.last == By.CLOTH ? 0.4 : 1.4);
    }

    private void lands(Duty duty, ServerWorld world) {
        this.setPosition(this.to);
        this.dataTracker.set(STUFFED, false);
        this.now(LIES);
        this.playSound(QuietThings.COCK_FALLS, 2.2F, 1.0F);
        this.shakes(1.0F);
        this.dust(world, 60, 1.6);
        world.spawnParticles(QuietThings.PLUME, this.getX(), this.getY() + 0.8, this.getZ(), 34, 0.9, 0.5, 0.9, 0.14);
        this.noClip = !this.dry || Daybreak.tight(duty, this);
        this.setNoGravity(this.noClip);
    }

    private void dust(ServerWorld world, int many, double wide) {
        BlockState on = world.getBlockState(BlockPos.ofFloored(this.getX(), this.getY() - 0.2, this.getZ()));
        if (!on.isAir()) {
            world.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, on), this.getX(), this.getY() + 0.1, this.getZ(), many, wide, 0.1, wide, 0.2);
        }
    }

    // ------------------------------------------------------------------------------------------------ on the ground

    private void walks(Duty duty) {
        this.noClip = false;
        this.setNoGravity(false);
        this.rest--;
        if (--this.fight <= 0) {
            this.playSound(QuietThings.COCK_CLUCK, 1.6F, 1.05F);
            this.goes(FLIES, this.perch, 40, 3.0);
            return;
        }
        ServerPlayerEntity p = this.nearest(duty);
        if (p == null) {
            this.fight -= 3;
            return;
        }
        double far = Math.sqrt((p.getX() - this.getX()) * (p.getX() - this.getX()) + (p.getZ() - this.getZ()) * (p.getZ() - this.getZ()));
        this.faces(p.getPos(), 11.0F);
        if (far > 3.4 && Daybreak.holds(duty, this.getPos().add(p.getPos().subtract(this.getPos()).multiply(1.0, 0.0, 1.0).normalize().multiply(1.5)))) {
            this.getMoveControl().moveTo(p.getX(), p.getY(), p.getZ(), far > 9.0 ? 1.35 : 1.0);
        }
        if (this.horizontalCollision && this.isOnGround()) {
            // over whatever is in his way he hops; and where that will not do he has soon had enough of it
            this.still++;
            this.setVelocity(this.getVelocity().x, 0.62, this.getVelocity().z);
            this.fight -= 6;
        }
        if (this.age % 44 == 0) {
            this.playSound(QuietThings.COCK_CLUCK, 1.3F, 0.85F + this.random.nextFloat() * 0.2F);
        }
        if (this.age % 9 == 0 && this.getVelocity().horizontalLengthSquared() > 0.004) {
            this.playSound(QuietThings.COCK_STEP, 1.0F, 0.9F + this.random.nextFloat() * 0.2F);
        }
        if (this.rest > 0) {
            return;
        }
        double up = p.getY() - this.getY();
        int what = this.random.nextInt(10);
        if (far < 5.4 && Math.abs(up) < 3.4 && what < 6) {
            this.aim = p.getPos();
            this.now(PECKS);
            this.playSound(QuietThings.COCK_AIMS, 1.2F, 1.0F);
        } else if (far < 11.0 && what < 8 && Math.abs(up) < 4.0) {
            this.aim = Daybreak.under(duty, p.getPos());
            if (this.aim != null) {
                this.now(STOMPS);
                this.playSound(QuietThings.COCK_AIMS, 1.4F, 0.8F);
            }
        } else if (far < 13.0) {
            this.now(FLAPS);
        }
    }

    /** His neck goes back; and then it is there, where one stood. */
    private void pecks(ServerWorld world) {
        this.stays();
        if (this.since < 10) {
            LivingEntity p = this.getWorld().getClosestPlayer(this.aim.x, this.aim.y, this.aim.z, 4.0, false);
            if (p != null) {
                this.aim = this.aim.lerp(p.getPos(), 0.35);
            }
            this.faces(this.aim, 16.0F);
        }
        if (this.since == 15) {
            Vec3d off = this.aim.subtract(this.getPos());
            double far = Math.max(1.8, Math.min(5.2, off.horizontalLength()));
            float yaw = this.bodyYaw * 0.017453292F;
            Vec3d at = this.getPos().add(-MathHelper.sin(yaw) * far, 0.2 + MathHelper.clamp(off.y, -1.5, 3.0), MathHelper.cos(yaw) * far);
            this.playSound(QuietThings.COCK_PECKS, 1.5F, 0.95F + this.random.nextFloat() * 0.1F);
            BlockState on = world.getBlockState(BlockPos.ofFloored(at.x, at.y - 0.7, at.z));
            if (!on.isAir()) {
                world.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, on), at.x, at.y, at.z, 22, 0.25, 0.1, 0.25, 0.18);
            }
            for (ServerPlayerEntity p : world.getEntitiesByClass(ServerPlayerEntity.class, new net.minecraft.util.math.Box(at, at).expand(1.35, 1.8, 1.35), p -> !p.isSpectator())) {
                if (p.damage(this.getDamageSources().mobAttack(this), (float)PECK)) {
                    p.takeKnockback(0.9, this.getX() - p.getX(), this.getZ() - p.getZ());
                    p.velocityModified = true;
                }
            }
        }
        if (this.since >= 28) {
            this.rest = 9 + this.random.nextInt(12);
            this.now(STANDS);
        }
    }

    /** Up, and down again with both feet. On anything soft nobody hears it. */
    private void stomps(Duty duty, ServerWorld world) {
        if (this.since < 9) {
            this.stays();
            this.faces(this.aim, 20.0F);
            return;
        }
        if (this.since == 9) {
            this.from = this.getPos();
            this.setNoGravity(true);
            this.noClip = true;
            this.playSound(QuietThings.COCK_WINGS, 1.4F, 1.2F);
        }
        if (this.since <= 24) {
            float t = (this.since - 9) / 15.0F;
            this.setVelocity(Vec3d.ZERO);
            this.setPosition(this.from.lerp(this.aim, t).add(0.0, 4.0 * 3.4 * t * (1.0F - t), 0.0));
            if (this.since < 24) {
                return;
            }
            this.noClip = false;
            this.setNoGravity(false);
            boolean soft = world.getBlockState(BlockPos.ofFloored(this.getX(), this.getY() - 0.1, this.getZ())).isIn(BlockTags.DAMPENS_VIBRATIONS) || world.getBlockState(this.getBlockPos()).isIn(BlockTags.DAMPENS_VIBRATIONS);
            this.playSound(QuietThings.COCK_LANDS, soft ? 0.5F : 1.8F, 1.1F);
            if (!soft) {
                duty.heard(3.5F, this.getPos(), this);
            }
            this.shakes(0.8F);
            this.dust(world, 70, 1.9);
            for (ServerPlayerEntity p : world.getEntitiesByClass(ServerPlayerEntity.class, this.getBoundingBox().expand(3.6, 0.6, 3.6), p -> !p.isSpectator() && p.getY() < this.getY() + 1.1 && (p.isOnGround() || p.squaredDistanceTo(this) < 4.0))) {
                double near = 1.0 - Math.min(1.0, Math.sqrt(p.squaredDistanceTo(this)) / 5.2);
                if (p.damage(this.getDamageSources().mobAttack(this), (float)(STOMP * (0.5 + 0.7 * near)))) {
                    Vec3d off = p.getPos().subtract(this.getPos()).multiply(1.0, 0.0, 1.0).normalize();
                    p.setVelocity(off.x * 0.5, 0.52, off.z * 0.5);
                    p.velocityModified = true;
                }
            }
            return;
        }
        this.stays();
        if (this.since >= 38) {
            this.rest = 22 + this.random.nextInt(14);
            this.now(STANDS);
        }
    }

    /** He beats his wings: whoever stands before him is blown away, and whatever burns is blown out. */
    private void flaps(Duty duty, ServerWorld world) {
        this.stays();
        ServerPlayerEntity to = this.nearest(duty);
        if (to != null && this.since < 14) {
            this.faces(to.getPos(), 9.0F);
        }
        if (this.since < 12) {
            return;
        }
        if (this.since <= 46 && this.since % 8 == 4) {
            this.playSound(QuietThings.COCK_WINGS, 2.0F, 0.75F + this.random.nextFloat() * 0.1F);
        }
        float yaw = this.bodyYaw * 0.017453292F;
        Vec3d way = new Vec3d(-MathHelper.sin(yaw), 0.0, MathHelper.cos(yaw));
        if (this.since <= 48) {
            for (ServerPlayerEntity p : duty.inside()) {
                Vec3d off = p.getPos().subtract(this.getPos());
                double far = off.horizontalLength();
                if (far < 12.0 && far > 0.1 && Math.abs(off.y) < 5.0 && off.multiply(1.0, 0.0, 1.0).normalize().dotProduct(way) > 0.35) {
                    double hard = 0.115 * (1.0 - far / 13.0) * (p.isSneaking() ? 0.35 : 1.0);
                    p.addVelocity(way.x * hard, 0.012, way.z * hard);
                    p.velocityModified = true;
                }
            }
            for (int k = 0; k < 2; k++) {
                double side = (this.random.nextDouble() - 0.5) * 5.0, up = 0.4 + this.random.nextDouble() * 2.6;
                world.spawnParticles(QuietThings.STREAK, this.getX() + way.x * 1.6 - way.z * side, this.getY() + up, this.getZ() + way.z * 1.6 + way.x * side, 0, way.x, 0.02, way.z, 0.95);
            }
            if (this.since % 5 == 0) {
                Daybreak.blows(duty, this, way);
            }
        }
        if (this.since >= 56) {
            this.rest = 16 + this.random.nextInt(16);
            this.now(STANDS);
        }
    }

    // ------------------------------------------------------------------------------------------------ how a crow is stopped

    /** How often one has to do it to him, if it is what he has just had done to him: he is a bird, but he is no fool. */
    private int need(By by) {
        return by == this.last ? Math.min(3, 1 + this.row) : 1;
    }

    private void chokes(By by, ServerPlayerEntity p) {
        this.row = by == this.last ? this.row + 1 : 1;
        this.last = by;
        this.fought.add(p.getUuid());
        com.windykindy49.dreamrift.quiet.QuietLearn.grant(p, by == By.PILLOW ? "cock_pillow" : by == By.THREAD ? "cock_thread" : "cock_cloth");
        this.dazed = (int)(DAZED * switch (by) {
            case PILLOW -> 1.0;
            case THREAD -> 1.2;
            case CLOTH -> 1.6;
        });
        this.now(CHOKES);
        this.playSound(by == By.CLOTH ? QuietThings.COCK_DROWSES : QuietThings.COCK_CHOKES, 2.2F, 1.0F);
    }

    /** A pillow comes flying at him. Into his beak, while that is open: true if it stays there. */
    public boolean stuff(ServerPlayerEntity by, Vec3d at) {
        if (!this.crowing() || at.y < this.getY() + 2.3) {
            return false;
        }
        this.fought.add(by.getUuid());
        if (++this.stuffs >= this.need(By.PILLOW)) {
            this.dataTracker.set(STUFFED, true);
            this.chokes(By.PILLOW, by);
            return true;
        }
        // he spits it out; but that has cost him some of his breath
        this.playSound(QuietThings.COCK_SPITS, 1.6F, 1.0F);
        if (this.state() == BREATHES) {
            this.since = Math.max(7, this.since - 16);
            this.getWorld().sendEntityStatus(this, SPAT);
        }
        return false;
    }

    private static final byte SPAT = 77;

    /** A thread is thrown about his neck; true if it is there. */
    public boolean noose(ServerPlayerEntity by) {
        if (!this.crowing() || this.dataTracker.get(NOOSE) != 0 || by.squaredDistanceTo(this) > 20.0 * 20.0) {
            return false;
        }
        this.dataTracker.set(NOOSE, by.getId() + 1);
        this.tight = this.slack = 0;
        this.pulled = 8;
        this.fought.add(by.getUuid());
        this.playSound(QuietThings.COCK_NOOSE, 1.4F, 1.0F);
        return true;
    }

    /** Whoever has it pulls: for as long as they do. */
    public boolean pulls(ServerPlayerEntity by) {
        if (this.dataTracker.get(NOOSE) != by.getId() + 1) {
            return false;
        }
        this.pulled = 8;
        this.slack = 0;
        Duty duty = Duty.of(this);
        if (duty != null) {
            duty.hands(by);
        }
        return true;
    }

    private void noosed() {
        if (this.dataTracker.get(NOOSE) == 0 || this.state() == CHOKES) {
            return;
        }
        Entity by = this.puller();
        if (!this.crowing() || !(by instanceof ServerPlayerEntity p) || !p.isAlive() || p.squaredDistanceTo(this) > 24.0 * 24.0 || ++this.slack > 26) {
            this.dataTracker.set(NOOSE, 0);
            return;
        }
        if (this.pulled > 0) {
            this.pulled--;
            if (++this.tight >= 22 * this.need(By.THREAD)) {
                this.chokes(By.THREAD, p);
            }
        }
    }

    /** Something is thrown over his head, and it is night again for him. */
    public boolean covers(ServerPlayerEntity by, int colour) {
        if (!this.crowing() || this.cloth() >= 0 || by.getEyePos().distanceTo(this.getPos().add(0.0, 3.6, 0.0)) > 7.0) {
            return false;
        }
        this.fought.add(by.getUuid());
        if (++this.cloths >= this.need(By.CLOTH)) {
            this.dataTracker.set(CLOTH, colour + 1);
            this.chokes(By.CLOTH, by);
        } else {
            this.playSound(QuietThings.COCK_SPITS, 1.6F, 0.9F);
            this.since = Math.max(7, this.since - 16);
        }
        return true;
    }

    // ------------------------------------------------------------------------------------------------ what harms him, and what does not

    /** Whether a blow does anything to him now. */
    public boolean open() {
        return switch (this.state()) {
            case LIES, RISES, STANDS, PECKS, STOMPS, FLAPS -> true;
            default -> false;
        };
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (source.isOf(DamageTypes.GENERIC_KILL) || source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.damage(source, amount);
        }
        // whatever stands guard is quiet before him, and whatever else would harm him does not: he is a matter for those who watch
        if (this.getWorld().isClient() || amount <= 0.0F || source.isIn(DamageTypeTags.IS_EXPLOSION) || !(source.getAttacker() instanceof ServerPlayerEntity p)) {
            return false;
        }
        this.fought.add(p.getUuid());
        if (!this.open()) {
            if (this.timeUntilRegen <= 0 && this.state() != BEATEN) {
                this.timeUntilRegen = 10;
                this.playSound(QuietThings.COCK_RUFFLES, 1.0F, 1.0F);
                ((ServerWorld)this.getWorld()).spawnParticles(QuietThings.PLUME, this.getX(), this.getBodyY(0.5), this.getZ(), 3, 0.7, 0.7, 0.7, 0.05);
            }
            return false;
        }
        boolean hurt = super.damage(source, amount * (this.state() == LIES ? 1.6F : 0.75F));
        if (hurt) {
            ((ServerWorld)this.getWorld()).spawnParticles(QuietThings.PLUME, this.getX(), this.getBodyY(0.55), this.getZ(), 5, 0.6, 0.6, 0.6, 0.09);
        }
        return hurt;
    }

    @Override
    public void onDeath(DamageSource source) {
        if (this.getWorld().isClient() || source.isOf(DamageTypes.GENERIC_KILL) || this.perch == null || Duty.of(this) == null) {
            super.onDeath(source);
            return;
        }
        this.setHealth(1.0F);
        this.dead = false;
        if (this.state() != BEATEN) {
            this.setPose(net.minecraft.entity.EntityPose.STANDING);
            this.dataTracker.set(STUFFED, false);
            this.dataTracker.set(NOOSE, 0);
            this.dataTracker.set(CLOTH, 0);
            this.now(BEATEN);
            this.playSound(QuietThings.COCK_BEATEN, 2.4F, 1.0F);
        }
    }

    /** He has had enough. The sun comes up on him; it goes where it belongs, and what is left is a cock of quite the usual size, who looks about, and crows as cocks do. */
    private void gives(Duty duty, ServerWorld world) {
        this.stays();
        if (!this.given) {
            this.given = true;
            this.noClip = false;
            this.setNoGravity(false);
            Daybreak.won(duty, this);
        }
        if (this.since == SUN) {
            this.playSound(QuietThings.COCK_SUN, 3.0F, 1.0F);
        }
        if (this.since == SMALL) {
            world.spawnParticles(QuietThings.PLUME, this.getX(), this.getY() + 1.0, this.getZ(), 50, 0.8, 0.9, 0.8, 0.12);
        }
        if (this.since == OWN) {
            this.playSound(QuietThings.COCK_OWN, 1.6F, 1.0F);
        }
        if (this.since >= GIVES) {
            duty.dawns();
        }
    }

    private void told(Duty duty) {
        for (ServerPlayerEntity p : java.util.List.copyOf(this.bar.getPlayers())) {
            if (!duty.inside().contains(p)) {
                this.bar.removePlayer(p);
            }
        }
        if (this.state() != BEATEN) {
            duty.inside().forEach(this.bar::addPlayer);
        } else {
            this.bar.clearPlayers();
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        this.bar.clearPlayers();
        super.remove(reason);
    }

    @Override
    public void onStoppedTrackingBy(ServerPlayerEntity player) {
        super.onStoppedTrackingBy(player);
        this.bar.removePlayer(player);
    }

    // ------------------------------------------------------------------------------------------------ how he holds himself, for whoever looks

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (STATE.equals(data) && this.getWorld().isClient()) {
            this.since = 0;
        }
    }

    @Override
    public void handleStatus(byte status) {
        if (status == SPAT) {
            this.since = Math.max(7, this.since - 16);
            this.pose[BEAK] = 1.0F;
        } else {
            super.handleStatus(status);
        }
    }

    private void goes(int what, float to, float quick) {
        this.pose[what] += (to - this.pose[what]) * quick;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient()) {
            return;
        }
        this.since++;
        System.arraycopy(this.pose, 0, this.poseBefore, 0, ALL);
        System.arraycopy(this.shines, 0, this.shinesBefore, 0, this.shines.length);
        this.beatsBefore = this.beats;
        this.spinsBefore = this.spins;
        int s = this.since;
        byte state = this.state();
        float wings = 0.0F, neck = 0.15F, beak = 0.0F, crouch = 0.0F, lie = 0.0F, chest = 0.0F, tuck = 0.0F, heat = 0.10F, quick = 0.22F, beat = 0.0F, up = -1.0F;
        switch (state) {
            case COMES, FLIES -> {
                wings = 1.0F;
                beat = 0.62F;
                tuck = 1.0F;
                neck = 0.55F;
            }
            case PERCHES -> {
                crouch = s < 6 ? 0.8F : 0.1F;
                wings = s < 9 ? 0.7F : 0.0F;
                beat = s < 9 ? 0.5F : 0.0F;
            }
            case BREATHES -> {
                float u = Math.min(1.0F, s / (float)this.breath());
                chest = u;
                neck = 0.2F + 0.6F * u;
                beak = 0.12F + 0.34F * u * u;
                wings = 0.10F + 0.16F * u;
                heat = 0.2F + 0.8F * u;
                up = u * 2.2F;
            }
            case CROWS -> {
                boolean loud = s < CROW - 10;
                chest = loud ? 0.5F : 0.0F;
                neck = loud ? 1.35F : 0.4F;
                beak = loud ? (s < 10 || s > 15 && s < 24 || s > 28 ? 1.0F : 0.35F) : 0.2F;
                wings = loud ? 0.42F : 0.0F;
                heat = 1.0F;
                up = 2.4F;
                quick = 0.4F;
            }
            case CHOKES -> {
                wings = this.cloth() >= 0 ? 0.0F : 0.8F;
                beat = this.cloth() >= 0 ? 0.0F : 1.1F;
                neck = this.cloth() >= 0 ? -0.5F : 0.5F;
                beak = this.stuffed() ? 0.85F : 0.4F;
                heat = 0.9F;
                up = 1.3F + MathHelper.sin(s * 1.6F) * 0.5F;
            }
            case FALLS -> {
                wings = this.cloth() >= 0 ? 0.2F : 0.9F;
                beat = this.cloth() >= 0 ? 0.0F : 0.9F;
                neck = 0.5F;
                beak = this.stuffed() ? 0.85F : 0.5F;
                tuck = 0.4F;
                lie = Math.min(1.0F, s / 18.0F);
                quick = 0.4F;
            }
            case LIES -> {
                lie = 1.0F;
                wings = 0.55F;
                neck = -0.3F;
                beak = 0.25F + 0.15F * MathHelper.sin(s * 0.3F);
                heat = 0.25F;
            }
            case RISES -> {
                wings = s > 10 ? 0.6F : 0.3F;
                beat = s > 10 ? 0.8F : 0.0F;
                quick = 0.16F;
            }
            case PECKS -> {
                neck = s < 13 ? -0.9F : s < 18 ? 2.0F : 0.0F;
                beak = s > 9 && s < 14 ? 0.5F : 0.0F;
                quick = s >= 13 && s < 18 ? 0.8F : 0.3F;
            }
            case STOMPS -> {
                crouch = s < 9 ? 1.0F : s < 24 ? 0.0F : s < 30 ? 1.0F : 0.2F;
                wings = s >= 9 && s < 25 ? 0.95F : 0.1F;
                beat = s >= 9 && s < 18 ? 0.8F : 0.0F;
                tuck = s >= 12 && s < 20 ? 0.7F : 0.0F;
                quick = 0.42F;
            }
            case FLAPS -> {
                wings = 1.0F;
                beat = s < 12 ? 0.0F : s < 49 ? 0.80F : 0.2F;
                neck = 0.7F;
                chest = 0.4F;
            }
            case BEATEN -> {
                // three hiccups, each of them larger than the last; the sun out; and then he shakes himself
                boolean hic = s % 17 < 4 && s < SUN - 4;
                neck = s < SUN - 6 ? hic ? 0.9F : -0.1F : s < SUN + 22 ? 1.2F : s > OWN - 4 && s < OWN + 26 ? 1.1F : 0.1F;
                beak = s < SUN - 6 ? hic ? 0.8F : 0.1F : s < SUN + 22 ? 1.0F : s > OWN && s < OWN + 24 ? 0.9F : 0.0F;
                chest = s < SUN ? 0.5F : 0.0F;
                heat = s < SUN + 10 ? 1.0F : 0.0F;
                up = s < SUN ? 0.4F + 1.9F * s / SUN : 9.0F;
                wings = s > SMALL && s < SMALL + 14 ? 0.7F : 0.0F;
                beat = s > SMALL && s < SMALL + 14 ? 1.0F : 0.0F;
                quick = 0.32F;
            }
            default -> {
            }
        }
        this.goes(WINGS, wings, quick);
        this.goes(NECK, neck, quick);
        this.goes(BEAK, beak, 0.5F);
        this.goes(CROUCH, crouch, 0.45F);
        this.goes(LIE, lie, state == RISES ? 0.16F : 0.4F);
        this.goes(CHEST, chest, 0.14F);
        this.goes(TUCK, tuck, 0.2F);
        this.goes(HEAT, heat, 0.12F);
        this.beats += beat;
        this.spins = state == FALLS && this.cloth() < 0 ? Math.min(1.0F, s / 19.0F) : 0.0F;
        if (state != FALLS) {
            this.spinsBefore = 0.0F;
        }
        // the sun in him: down in the crop it sleeps, and comes up length after length
        for (int i = 0; i < this.shines.length; i++) {
            float at = up < 0.0F ? i == 0 ? 0.45F : 0.0F : up > 8.0F ? 0.0F
                : this.pose[HEAT] * (state == CROWS ? 0.75F + 0.25F * MathHelper.sin(s * 0.9F - i * 2.0F) : MathHelper.clamp(1.25F - Math.abs(up - i) * 1.3F, i < up ? 0.28F : 0.0F, 1.0F));
            this.shines[i] += (at - this.shines[i]) * 0.3F;
        }
        if (state == LIES && s % 7 == 0) {
            float yaw = this.bodyYaw * 0.017453292F, a = s * 0.35F;
            this.getWorld().addParticle(QuietThings.MOON, this.getX() + MathHelper.sin(yaw) * 2.2 + MathHelper.cos(a) * 0.8, this.getY() + 1.6, this.getZ() - MathHelper.cos(yaw) * 2.2 + MathHelper.sin(a) * 0.8, 0.0, 0.02, 0.0);
        }
    }

    /** How large he is, beside what he was: at the end no more than any other. */
    public float size(float delta) {
        if (this.state() != BEATEN) {
            return 1.0F;
        }
        float u = MathHelper.clamp((this.since + delta - SMALL + 12) / 16.0F, 0.0F, 1.0F);
        return MathHelper.lerp(u * u * (3.0F - 2.0F * u), 1.0F, 0.24F);
    }

    /** How far the sun has got on its way out of him and up, 0 to 1; below nought it is still in him. */
    public float sun(float delta) {
        return this.state() != BEATEN ? -1.0F : (this.since + delta - SUN) / 74.0F;
    }

    // ------------------------------------------------------------------------------------------------ and what he is

    @Override
    public void takeKnockback(double strength, double x, double z) {
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushAway(Entity entity) {
    }

    @Override
    public boolean canBreatheInWater() {
        return true;
    }

    @Override
    public boolean isPushedByFluids() {
        return false;
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }

    @Override
    protected boolean isDisallowedInPeaceful() {
        return false;
    }

    @Override
    public boolean shouldDropXp() {
        return false;
    }

    @Override
    protected MoveEffect getMoveEffect() {
        return MoveEffect.NONE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return QuietThings.COCK_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return QuietThings.COCK_BEATEN;
    }

    @Override
    public SoundCategory getSoundCategory() {
        return SoundCategory.HOSTILE;
    }

    @Override
    protected float getSoundVolume() {
        return 1.6F;
    }

    /** What burns can be blown out by him: whatever a draught could. */
    static boolean burns(BlockState s) {
        return SpentLightBlock.burns(s);
    }
}
