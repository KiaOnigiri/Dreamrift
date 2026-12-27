package com.windykindy49.dreamrift.quiet.entity;

import com.windykindy49.dreamrift.guard.Mind;
import com.windykindy49.dreamrift.quiet.Duty;
import com.windykindy49.dreamrift.quiet.QuietThings;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * The snail that has brought its cottage along. It is in no hurry. Struck, it goes in, draws the door shut after it and closes the shutters, and then one may knock as long as one likes. But one can take it up in both arms, house and all,
 * and carry it off, and there is a rim to the island. A pillow turns it over, and then it lies there and has nothing to say for itself.
 */
public class SnailEntity extends NightEntity {
    /** How long it is at one mouthful, how long it stays indoors after a blow, and how long it lies on its back, in ticks. */
    public static int CHEWS = 46, INDOORS = 80, TURNED = 110;
    public static final byte CREEPS = 0, EATS = 1, HIDES = 2, LIES = 3, HELD = 4, THROWN = 5;
    private static final TrackedData<Byte> STATE = DataTracker.registerData(SnailEntity.class, TrackedDataHandlerRegistry.BYTE);
    private static final TrackedData<Integer> BY = DataTracker.registerData(SnailEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private int indoors, turned, chewed, flown;
    private PlayerEntity threw;
    /** On the side of whoever looks: how far it has gone in, how far it is turned over, how far its head is down at what it eats; and how far it has crept. */
    public float in, inBefore, over, overBefore, eats, eatsBefore, crept, creptBefore;

    public SnailEntity(EntityType<? extends SnailEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return made(14.0, 0.085).add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.5);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(STATE, CREEPS);
        this.dataTracker.startTracking(BY, 0);
    }

    public byte state() {
        return this.dataTracker.get(STATE);
    }

    private void state(byte now) {
        if (this.state() != now) {
            this.dataTracker.set(STATE, now);
        }
    }

    // ------------------------------------------------------------------------------------------------ in somebody's arms

    private PlayerEntity bearer() {
        int id = this.dataTracker.get(BY);
        return id == 0 ? null : this.getWorld().getEntityById(id) instanceof PlayerEntity p && p.isAlive() && !p.isSpectator() ? p : null;
    }

    /** The one somebody carries; null if they carry none. */
    public static SnailEntity in(PlayerEntity player) {
        List<SnailEntity> all = player.getWorld().getEntitiesByClass(SnailEntity.class, new Box(player.getBlockPos()).expand(4.0), s -> s.isAlive() && s.dataTracker.get(BY) == player.getId());
        return all.isEmpty() ? null : all.get(0);
    }

    /** Away with it, as far as one can throw a house. */
    public void thrown(PlayerEntity by) {
        if (this.getWorld().isClient()) {
            return;
        }
        this.dataTracker.set(BY, 0);
        this.threw = by;
        this.state(THROWN);
        this.flown = 0;
        Vec3d look = by.getRotationVec(1.0F);
        this.setNoGravity(false);
        this.setVelocity(look.multiply(0.72).add(0.0, 0.24, 0.0));
        this.velocityModified = true;
        this.playSound(QuietThings.THROWN, 0.9F, 0.7F);
    }

    private void borne(PlayerEntity by) {
        Vec3d look = by.getRotationVec(1.0F), to = by.getEyePos().add(look.multiply(1.02)).add(0.0, -0.98, 0.0);
        this.setVelocity(Vec3d.ZERO);
        this.fallDistance = 0.0F;
        this.setPosition(to);
        this.setYaw(by.getYaw() + 78.0F);
        this.bodyYaw = this.headYaw = this.getYaw();
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND || !this.isAlive()) {
            return ActionResult.PASS;
        }
        if (this.dataTracker.get(BY) == player.getId()) {
            this.thrown(player);
            return ActionResult.success(this.getWorld().isClient());
        }
        if (this.dataTracker.get(BY) != 0 || !player.getMainHandStack().isEmpty() && !player.getMainHandStack().isOf(QuietThings.PILLOW) || in(player) != null) {
            return ActionResult.PASS;
        }
        if (player instanceof ServerPlayerEntity) {
            this.stride.leaves();
            this.dataTracker.set(BY, player.getId());
            this.state(HELD);
            this.there(false);
            this.setNoGravity(true);
            this.turned = 0;
            this.playSound(QuietThings.SNAIL_PLOP, 0.9F, 0.9F);
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    // ------------------------------------------------------------------------------------------------ what it does of itself

    @Override
    protected void mobTick() {
        PlayerEntity by = this.bearer();
        if (this.dataTracker.get(BY) != 0) {
            Duty duty = Duty.of(this);
            if (by == null || duty == null) {
                this.dataTracker.set(BY, 0);
                this.setNoGravity(false);
                this.state(HIDES);
                this.indoors = INDOORS;
            } else {
                if (by instanceof ServerPlayerEntity p) {
                    duty.hands(p);
                }
                by.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 6, 1, false, false, false));
                return;
            }
        }
        if (this.state() == THROWN) {
            Duty duty = Duty.of(this);
            if (++this.flown > 6 && (this.isOnGround() || this.isTouchingWater()) || this.flown > 200) {
                this.playSound(QuietThings.SNAIL_KNOCK, 1.0F, 0.9F);
                this.state(HIDES);
                this.indoors = INDOORS;
                this.stride.moved();
            } else if (duty != null && this.getY() < duty.head().y - 26.0) {
                // over the rim, house and all
                com.windykindy49.dreamrift.quiet.QuietLearn.by(this.threw, "snail");
                duty.fell(this);
                this.discard();
            }
            return;
        }
        if (this.turned > 0) {
            this.turned--;
            this.state(this.turned == 0 ? HIDES : LIES);
            this.indoors = 24;
            this.stays();
            this.there(false);
            return;
        }
        if (this.indoors > 0) {
            this.indoors--;
            this.state(this.indoors == 0 ? CREEPS : HIDES);
            this.stays();
            this.there(false);
            return;
        }
        super.mobTick();
    }

    @Override
    protected void comes(Duty duty) {
        boolean by = this.stride.tick(duty, 1.0);
        Vec3d meal = by ? duty.piece(this) : null;
        if (meal != null && meal.squaredDistanceTo(this.getPos()) < 1.9 * 1.9) {
            this.state(EATS);
            this.there(true);
            this.faces(meal, 6.0F);
            if (++this.chewed % 12 == 5) {
                this.playSound(QuietThings.MUNCHES, 0.7F, 0.75F + this.random.nextFloat() * 0.12F);
            }
            if (this.chewed >= CHEWS) {
                this.chewed = 0;
                duty.bites(meal);
            }
            return;
        }
        this.state(CREEPS);
        this.there(false);
        if (this.age % 46 == this.getId() % 46) {
            this.playSound(QuietThings.SNAIL_SLIDES, 0.5F, 0.9F + this.random.nextFloat() * 0.2F);
        }
        if (this.age % 5 == 0 && this.isOnGround() && this.getWorld() instanceof ServerWorld w) {
            w.spawnParticles(QuietThings.WET, this.getX(), this.getY() + 0.02, this.getZ(), 1, 0.12, 0.0, 0.12, 0.0);
        }
    }

    @Override
    protected void kept(Duty duty) {
        this.state(CREEPS);
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (nothing(source, amount) || this.state() == HELD) {
            return false;
        }
        boolean kills = source.isOf(DamageTypes.GENERIC_KILL) || source.isIn(net.minecraft.registry.tag.DamageTypeTags.BYPASSES_INVULNERABILITY);
        boolean soft = source.getAttacker() instanceof PlayerEntity p && source.getSource() == p && p.getMainHandStack().isOf(QuietThings.PILLOW) || source.getSource() instanceof PillowShotEntity;
        if (!kills && !this.getWorld().isClient()) {
            if (soft && this.turned <= 0) {
                // over it goes
                this.turned = TURNED;
                this.indoors = 0;
                this.stride.leaves();
                this.playSound(QuietThings.SNAIL_KNOCK, 0.9F, 1.1F);
                return super.damage(source, 0.5F);
            }
            if (this.turned <= 0) {
                boolean shut = this.indoors > 0 && this.state() == HIDES;
                if (shut) {
                    // (nobody at home)
                    this.playSound(QuietThings.SNAIL_KNOCK, 0.8F, 1.0F + this.random.nextFloat() * 0.2F);
                    this.indoors = Math.max(this.indoors, INDOORS / 2);
                    return false;
                }
                this.indoors = INDOORS;
                this.playSound(QuietThings.SNAIL_HIDES, 0.9F, 1.0F);
                return super.damage(source, amount * 0.5F);
            }
        }
        return super.damage(source, amount * 1.7F);
    }

    /** It is slow in the head as well: what one tells it, it sticks to. */
    @Override
    public float yields(Mind.Way way) {
        return this.dataTracker.get(BY) != 0 || this.turned > 0 ? 0.0F : way == Mind.Way.TURNED || way == Mind.Way.CALLED ? 1.3F : 1.0F;
    }

    @Override
    public int light() {
        return 3;
    }

    @Override
    public void tick() {
        super.tick();
        PlayerEntity by = this.bearer();
        if (by != null) {
            this.borne(by);
        }
        if (this.getWorld().isClient()) {
            this.inBefore = this.in;
            this.overBefore = this.over;
            this.eatsBefore = this.eats;
            this.creptBefore = this.crept;
            byte s = this.state();
            this.in += ((s == HIDES || s == HELD || s == THROWN || s == LIES ? s == LIES ? 0.35F : 1.0F : 0.0F) - this.in) * (s == HIDES ? 0.4F : 0.10F);
            this.over += ((s == LIES ? 1.0F : s == THROWN ? 0.6F : 0.0F) - this.over) * 0.2F;
            this.eats += ((s == EATS ? 1.0F : 0.0F) - this.eats) * 0.15F;
            double x = this.getX() - this.prevX, z = this.getZ() - this.prevZ;
            this.crept += (float)Math.min(0.2, Math.sqrt(x * x + z * z)) * 6.0F;
            if (s != HIDES && s != THROWN && this.random.nextInt(11) == 0) {
                // somebody is at home: there is smoke from the chimney
                float a = this.bodyYaw * 0.017453292F;
                this.getWorld().addParticle(ParticleTypes.SMOKE, this.getX() + MathHelper.sin(a) * 0.3, this.getY() + 1.25, this.getZ() - MathHelper.cos(a) * 0.3, 0.0, 0.015, 0.0);
            }
        }
    }

    @Override
    public void travel(Vec3d movementInput) {
        if (this.dataTracker.get(BY) != 0) {
            return;
        }
        if (this.state() == THROWN && this.isLogicalSideForUpdatingMovement()) {
            this.move(MovementType.SELF, this.getVelocity());
            this.setVelocity(this.getVelocity().multiply(this.isOnGround() ? 0.6 : 0.99).add(0.0, -0.06, 0.0));
            return;
        }
        super.travel(movementInput);
    }

    @Override
    public boolean isPushable() {
        return this.dataTracker.get(BY) == 0 && super.isPushable();
    }

    @Override
    protected void pushAway(net.minecraft.entity.Entity entity) {
        if (this.dataTracker.get(BY) == 0) {
            super.pushAway(entity);
        }
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
    }

    @Override
    public void onDeath(DamageSource source) {
        this.dataTracker.set(BY, 0);
        super.onDeath(source);
        if (this.getWorld() instanceof ServerWorld w) {
            w.spawnParticles(new net.minecraft.particle.BlockStateParticleEffect(ParticleTypes.BLOCK, net.minecraft.block.Blocks.BRICKS.getDefaultState()), this.getX(), this.getBodyY(0.6), this.getZ(), 24, 0.3, 0.3, 0.3, 0.05);
        }
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return QuietThings.SNAIL_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return QuietThings.SNAIL_FALLS_IN;
    }
}
