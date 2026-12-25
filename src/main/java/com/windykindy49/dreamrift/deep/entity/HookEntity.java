package com.windykindy49.dreamrift.deep.entity;

import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.Memory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * The hook of the Anchorman on its chain. Whoever it has caught is wound in, slowly; and before them hangs the one link of the chain that is weak: three blows on it, by them or by anybody, and it
 * gives, and the anchor the crab had lifted with it comes down on the crab.
 */
public class HookEntity extends Thrown {
    /** How many blows the link bears. */
    public static int LINK = 3;
    private static final TrackedData<Integer> HITS = DataTracker.registerData(HookEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private int rest;

    public HookEntity(EntityType<? extends HookEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(HITS, 0);
    }

    /** How many blows the link has had. */
    public int hits() {
        return this.dataTracker.get(HITS);
    }

    @Override
    public Vec3d root(Entity owner, float delta) {
        return owner instanceof AnchormanEntity crab ? crab.claw(delta) : owner.getLerpedPos(delta).add(0.0, 1.0, 0.0);
    }

    @Override
    protected double reach() {
        return AnchormanEntity.REACHES + 4.0;
    }

    @Override
    protected double speed() {
        return 1.25;
    }

    /** It wants somebody who swims about by themselves: not one in a bell, nor one under a dome. */
    static boolean fair(Entity who) {
        return who instanceof PlayerEntity p && !p.isCreative() && !p.isSpectator() && !p.hasVehicle() && (!Deep.is(p.getWorld()) || Deep.wet(p.getWorld(), BlockPos.ofFloored(p.getEyePos())));
    }

    @Override
    protected boolean takes(Entity who) {
        return fair(who);
    }

    @Override
    protected void holds(Entity who) {
        this.getWorld().playSound(null, this.getBlockPos(), DeepSounds.HOOK_CATCH, SoundCategory.HOSTILE, 1.2F, 1.0F);
        who.damage(this.getDamageSources().thrown(this, this.owner()), 2.0F);
        if (this.owner() instanceof AnchormanEntity crab) {
            crab.caught();
        }
    }

    @Override
    protected void wall(BlockHitResult at) {
        this.getWorld().playSound(null, this.getBlockPos(), DeepSounds.HOOK_CLANG, SoundCategory.HOSTILE, 1.0F, 0.95F + this.random.nextFloat() * 0.1F);
        this.comeBack();
    }

    @Override
    protected void pull(Entity owner, Entity who) {
        if (this.rest > 0) {
            this.rest--;
        }
        if (!fair(who) || this.since > AnchormanEntity.HOLDS_FOR || who.squaredDistanceTo(owner) > 44.0 * 44.0) {
            this.comeBack();
            return;
        }
        Vec3d root = this.root(owner, 1.0F), eye = who.getPos().add(0.0, who.getHeight() * 0.72, 0.0), way = root.subtract(eye);
        double far = way.length();
        Vec3d to = way.multiply(1.0 / Math.max(0.01, far));
        // it hangs before them, an arm's length off, on the side of the crab
        this.middle(eye.add(to.multiply(Math.min(1.45, far * 0.5))));
        this.face(to.negate());
        if (far > 2.6) {
            Vec3d v = who.getVelocity(), along = to.multiply(0.20 + Math.min(0.06, this.since * 0.0006));
            who.setVelocity(v.multiply(0.55).add(along.multiply(0.75)));
            who.velocityModified = true;
            who.fallDistance = 0.0F;
        }
        if (this.since % 16 == 0) {
            this.getWorld().playSound(null, this.getBlockPos(), DeepSounds.HOOK_WIND, SoundCategory.HOSTILE, 0.8F, 0.95F + this.random.nextFloat() * 0.1F);
        }
    }

    /** A blow on the link. While it still flies one is enough to turn it aside. */
    @Override
    public boolean damage(DamageSource source, float amount) {
        if (this.getWorld().isClient() || this.isRemoved() || this.state() == BACK || source.getAttacker() == this.owner() || amount < 0.5F) {
            return false;
        }
        if (this.state() == FLIES) {
            this.getWorld().playSound(null, this.getBlockPos(), DeepSounds.HOOK_CLANG, SoundCategory.HOSTILE, 1.1F, 1.1F);
            this.comeBack();
            return true;
        }
        if (this.rest > 0) {
            return false;
        }
        this.rest = 7;
        int hits = this.hits() + 1;
        this.dataTracker.set(HITS, hits);
        ServerWorld world = (ServerWorld)this.getWorld();
        Vec3d at = this.middle();
        world.spawnParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 6 + hits * 4, 0.15, 0.15, 0.15, 0.25);
        if (hits < LINK) {
            world.playSound(null, this.getBlockPos(), DeepSounds.LINK_HIT, SoundCategory.HOSTILE, 1.1F, 0.86F + 0.14F * hits);
            return true;
        }
        world.playSound(null, this.getBlockPos(), DeepSounds.LINK_SNAP, SoundCategory.HOSTILE, 1.5F, 1.0F);
        world.spawnParticles(new net.minecraft.particle.BlockStateParticleEffect(ParticleTypes.BLOCK, DeepThings.ANCHOR_IRON.getDefaultState()), at.x, at.y, at.z, 16, 0.2, 0.2, 0.2, 0.05);
        if (this.owner() instanceof AnchormanEntity crab) {
            crab.struck(source.getAttacker());
        }
        this.discard();
        return true;
    }

    @Override
    public boolean canHit() {
        return this.state() != BACK;
    }

    @Override
    public float getTargetingMargin() {
        return this.state() == FLIES ? 0.5F : 0.15F;
    }

    static void bites(AnchormanEntity crab, Entity who) {
        who.damage(crab.getDamageSources().mobAttack(crab), AnchormanEntity.PINCHES);
        if (who instanceof ServerPlayerEntity p) {
            Memory.take(p, AnchormanEntity.TAKES);
        }
    }
}
