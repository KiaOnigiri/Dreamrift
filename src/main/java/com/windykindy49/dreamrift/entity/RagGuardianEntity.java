package com.windykindy49.dreamrift.entity;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.UUID;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * The rag guardian as it is in its owner's dream: a doll that walks at the heels of whoever came unasked, with a bell sewn into it.
 * It does not fight. But a guest it follows is heard wherever they go.
 */
public class RagGuardianEntity extends PathAwareEntity {
    private static final TrackedData<Boolean> ALARMED = DataTracker.registerData(RagGuardianEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private UUID owner;
    private int lost;

    public RagGuardianEntity(EntityType<? extends RagGuardianEntity> type, World world) {
        super(type, world);
        this.setStepHeight(1.0F);
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 10.0).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.34).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 96.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(ALARMED, false);
    }

    public void setOwner(UUID owner) {
        this.owner = owner;
    }

    /** Whether it has someone to follow. */
    public boolean isAlarmed() {
        return this.dataTracker.get(ALARMED);
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        if (this.age % 10 != 0 || !(this.getWorld() instanceof ServerWorld world) || this.owner == null) {
            return;
        }
        ServerPlayerEntity stranger = null;
        double best = 96.0 * 96.0;
        for (ServerPlayerEntity p : world.getPlayers()) {
            Dreamer d = DreamerState.peek(world.getServer(), p.getUuid());
            if (d != null && d.asleep && d.intruder && this.owner.equals(d.guestOf) && p.squaredDistanceTo(this) < best && !p.isSpectator()) {
                best = p.squaredDistanceTo(this);
                stranger = p;
            }
        }
        // and the guest the game leads is a stranger like any other
        net.minecraft.entity.LivingEntity quarry = stranger;
        UninvitedEntity uninvited = com.windykindy49.dreamrift.core.Uninvited.walker(this.owner);
        if (uninvited != null && uninvited.getWorld() == world && uninvited.getState() != UninvitedEntity.FLEEING && uninvited.squaredDistanceTo(this) < best) {
            best = uninvited.squaredDistanceTo(this);
            quarry = uninvited;
        }
        if (this.isAlarmed() != (quarry != null)) {
            this.dataTracker.set(ALARMED, quarry != null);
        }
        if (quarry == null) {
            this.getNavigation().stop();
            return;
        }
        if (best > 2.5 * 2.5) {
            this.getNavigation().startMovingTo(quarry, 1.0);
            if (quarry == uninvited && ++this.lost > 6 && best > 8.0 * 8.0) {
                // a doll is slow, and a dream has gaps a doll cannot cross: but it is sewn to its dream, and is where it is needed
                java.util.List<BlockPos> way = uninvited.path();
                int at = Math.max(0, Math.min(way.size() - 1, uninvited.stepIndex() + (uninvited.getState() == UninvitedEntity.COMING ? -2 : 2)));
                if (!way.isEmpty()) {
                    BlockPos p = way.get(at);
                    world.spawnParticles(com.windykindy49.dreamrift.registry.ModParticles.DREAM_DUST, this.getX(), this.getY() + 0.4, this.getZ(), 8, 0.2, 0.3, 0.2, 0.01);
                    this.refreshPositionAndAngles(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, this.getYaw(), 0.0F);
                    this.getNavigation().stop();
                }
                this.lost = 0;
            }
        } else {
            this.lost = 0;
            this.getNavigation().stop();
            this.getLookControl().lookAt(quarry);
            if (quarry == uninvited) {
                uninvited.rung(10);
            }
        }
        // the bell: it rings as long as there is someone to ring at
        if (this.age % 20 == 0) {
            this.playSound(ModSounds.RAG_JINGLE, 2.0F, 0.9F + this.random.nextFloat() * 0.2F);
        }
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        return (source.isOf(net.minecraft.entity.damage.DamageTypes.OUT_OF_WORLD) || source.isOf(net.minecraft.entity.damage.DamageTypes.GENERIC_KILL)) && super.damage(source, amount);
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected boolean shouldDropLoot() {
        return false;
    }

    @Override
    public boolean handleFallDamage(float fallDistance, float damageMultiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(ModSounds.RAG_STEP, 0.15F, 0.95F + this.random.nextFloat() * 0.1F);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        if (this.owner != null) {
            nbt.putUuid("Owner", this.owner);
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.owner = nbt.containsUuid("Owner") ? nbt.getUuid("Owner") : null;
    }

    @Override
    public int getMinAmbientSoundDelay() {
        return 360;
    }
}
