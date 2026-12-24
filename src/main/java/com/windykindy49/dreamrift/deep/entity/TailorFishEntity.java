package com.windykindy49.dreamrift.deep.entity;

import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepBuild;
import com.windykindy49.dreamrift.deep.DeepField;
import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.Diver;
import com.windykindy49.dreamrift.deep.Domes;
import com.windykindy49.dreamrift.deep.Memory;
import com.windykindy49.dreamrift.deep.Ocean;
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
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LightType;
import net.minecraft.world.World;

/**
 * A scissor-fish: flat as a cut of cloth, with scissors for fins. It cuts whatever is tied or stretched: leads, bootlaces, the glass of a passage, the garden
 * on the ribs of the whale. It cannot bear light.
 */
public class TailorFishEntity extends Drifter {
    /** From this much light on it keeps away. */
    public static int FEARS = 9;
    /** Laces that have been cut are not tied again for so many ticks, and till then there is nothing on one for any of them to cut. */
    public static int TIES = 240;
    private static final java.util.Map<PlayerEntity, Long> CUT = new java.util.WeakHashMap<>();
    /** Ticks since it closed its scissors, for the picture. */
    private static final TrackedData<Integer> SNIP = DataTracker.registerData(TailorFishEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private Vec3d to;
    private int rest = 60, afraid;

    public TailorFishEntity(EntityType<? extends TailorFishEntity> type, World world) {
        super(type, world);
        this.glides = 0.88;
        this.experiencePoints = 3;
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 9.0).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 2.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(SNIP, 0);
    }

    public int snip() {
        return this.dataTracker.get(SNIP);
    }

    public boolean afraid() {
        return this.afraid > 0;
    }

    private void cut() {
        this.dataTracker.set(SNIP, 8);
        this.playSound(DeepSounds.TAILOR_SNIP, 1.0F, 0.95F + this.random.nextFloat() * 0.15F);
        this.rest = 60 + this.random.nextInt(60);
    }

    /** How light it is about it. */
    public int light() {
        return this.light(this.getPos());
    }

    private int light(Vec3d at) {
        return this.getWorld().getLightLevel(LightType.BLOCK, BlockPos.ofFloored(at));
    }

    @Override
    protected void mobTick() {
        ServerWorld world = (ServerWorld)this.getWorld();
        if (this.snip() > 0) {
            this.dataTracker.set(SNIP, this.snip() - 1);
        }
        if (this.rest > 0) {
            this.rest--;
        }
        if (this.afraid > 0) {
            this.afraid--;
        }
        if (this.age % 5 == 0 && this.light(this.getPos()) >= FEARS) {
            this.flee(world);
        }
        PlayerEntity p = world.getClosestPlayer(this.getX(), this.getY(), this.getZ(), 20.0, e -> !e.isSpectator() && !((PlayerEntity)e).isCreative() && !(e.getVehicle() instanceof BellEntity));
        if (this.afraid == 0 && this.rest == 0) {
            if (p != null && tied(p) && this.light(p.getEyePos()) < FEARS && !(p instanceof ServerPlayerEntity sp && Memory.sheltered(sp))) {
                // it circles first, and then darts
                Vec3d at = p.getPos().add(0.0, 0.5, 0.0);
                this.to = at;
                this.push(at, 0.055);
                if (this.getBoundingBox().expand(0.45).intersects(p.getBoundingBox())) {
                    this.cut(p);
                }
            } else if (this.age % 20 == 0) {
                this.seek(world);
            }
        } else if (p != null && this.afraid == 0 && this.age % 12 == 0) {
            double a = this.age * 0.05 + this.getId();
            this.to = p.getPos().add(Math.cos(a) * 7.0, 1.0 + Math.sin(a * 0.7) * 2.0, Math.sin(a) * 7.0);
        }
        if (this.to == null || this.squaredDistanceTo(this.to) < 1.5 || this.random.nextInt(100) == 0) {
            this.to = this.wander(12.0, 4.0);
        }
        this.push(this.to, this.afraid > 0 ? 0.045 : 0.016);
        this.heed(this.getVelocity(), 14.0F);
        if (this.age % 70 == this.getId() % 70) {
            this.playSound(DeepSounds.TAILOR_SWIM, 0.4F, 0.9F + this.random.nextFloat() * 0.2F);
        }
    }

    private void flee(ServerWorld world) {
        this.afraid = 60;
        Vec3d best = this.getPos();
        int least = 99;
        for (int i = 0; i < 8; i++) {
            Vec3d at = this.wander(14.0, 5.0);
            int l = this.light(at);
            if (l < least) {
                least = l;
                best = at;
            }
        }
        this.to = best;
    }

    /** Whether there is anything tied about this one that they have not cut yet. */
    private static boolean tied(PlayerEntity p) {
        Long cut = CUT.get(p);
        return cut == null || p.getWorld().getTime() - cut >= TIES || p.getWorld().getTime() < cut;
    }

    /** What it does to one: it nicks, and it cuts the laces. */
    private void cut(PlayerEntity p) {
        this.cut();
        CUT.put(p, p.getWorld().getTime());
        p.damage(this.getDamageSources().mobAttack(this), (float)this.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE));
        p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 1, false, false, true));
        this.push(p.getPos(), -0.4);
        for (MobEntity tied : this.getWorld().getEntitiesByClass(MobEntity.class, this.getBoundingBox().expand(8.0), m -> m.getHoldingEntity() == p)) {
            tied.detachLeash(true, true);
        }
        if (p instanceof ServerPlayerEntity sp) {
            Diver.log(sp, "deep_whales");
        }
    }

    /** With nobody about it looks for something else that is stretched: a passage between domes, and the garden of the whale. */
    private void seek(ServerWorld world) {
        if (!Deep.is(world)) {
            return;
        }
        BlockPos glass = Domes.glassNear(world, this.getBlockPos(), 24);
        if (glass != null && this.light(Vec3d.ofCenter(glass)) < FEARS + 2) {
            this.to = Vec3d.ofCenter(glass).add(0.0, 1.0, 0.0);
            if (this.squaredDistanceTo(Vec3d.ofCenter(glass)) < 5.0 && Domes.snip(world, glass)) {
                this.cut();
                this.rest = 600;
            }
            return;
        }
        Ocean ocean = Ocean.at(this.getX());
        if (ocean != null && ocean.tufts != 0 && this.random.nextInt(30) == 0) {
            Vec3d whale = new Vec3d(ocean.x() + DeepBuild.WHALE_X, DeepField.GROUND[2] + 7.0, ocean.z() + DeepBuild.WHALE_Z);
            if (this.squaredDistanceTo(whale) < 26 * 26) {
                this.to = whale;
                if (this.squaredDistanceTo(whale) < 60.0 && ocean.nibble(this.random)) {
                    this.cut();
                    this.rest = 1200;
                }
            }
        }
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        boolean hurt = super.damage(source, amount);
        if (hurt && !this.getWorld().isClient() && this.isAlive()) {
            this.flee((ServerWorld)this.getWorld());
        }
        return hurt;
    }

    @Override
    public boolean canTarget(LivingEntity target) {
        return true;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return DeepSounds.TAILOR_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return DeepSounds.TAILOR_DEATH;
    }

    @Override
    public SoundCategory getSoundCategory() {
        return SoundCategory.HOSTILE;
    }
}
