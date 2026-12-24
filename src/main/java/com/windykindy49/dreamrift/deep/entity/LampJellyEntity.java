package com.windykindy49.dreamrift.deep.entity;

import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepDeeds;
import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.Diver;
import com.windykindy49.dreamrift.deep.Memory;
import com.windykindy49.dreamrift.deep.block.DeepBlocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * A lamp jelly: a jellyfish like a lampshade with a warm light in it. It swims after whoever is quiet and lights their way; whoever thrashes about it lets be
 * for a while. Its tentacles are not to be touched: where they touch, a little of what one remembers is gone.
 */
public class LampJellyEntity extends Drifter {
    /** How much memory its tentacles take, in hundredths. */
    public static int STINGS = 5;
    /** The colour of its shade. */
    private static final TrackedData<Integer> SHADE = DataTracker.registerData(LampJellyEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private Vec3d to;
    private int shy, stung, follows;
    private double lastX, lastY, lastZ;

    public LampJellyEntity(EntityType<? extends LampJellyEntity> type, World world) {
        super(type, world);
        this.glides = 0.93;
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 8.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(SHADE, this.random.nextInt(3));
    }

    public int shade() {
        return this.dataTracker.get(SHADE);
    }

    public void setShade(int shade) {
        this.dataTracker.set(SHADE, shade);
    }

    /** One it would go after: near, in the water, and not making a stir. */
    public boolean quiet(PlayerEntity player) {
        double dx = player.getX() - player.prevX, dy = player.getY() - player.prevY, dz = player.getZ() - player.prevZ;
        double moved = Math.max(Math.sqrt(dx * dx + dy * dy + dz * dz), player.squaredDistanceTo(this.lastX, this.lastY, this.lastZ) < 400.0 && this.age % 10 == 0 ? Math.sqrt(player.squaredDistanceTo(this.lastX, this.lastY, this.lastZ)) / 10.0 : 0.0);
        return !player.isSprinting() && !player.handSwinging && moved < 0.13;
    }

    @Override
    protected void mobTick() {
        ServerWorld world = (ServerWorld)this.getWorld();
        if (this.shy > 0) {
            this.shy--;
        }
        if (this.stung > 0) {
            this.stung--;
        }
        if (this.age % 10 == 0) {
            if (Deep.is(world)) {
                DeepBlocks.Glow.light(world, BlockPos.ofFloored(this.getX(), this.getY() + 0.6, this.getZ()), 12, 14);
            }
            PlayerEntity near = world.getClosestPlayer(this.getX(), this.getY(), this.getZ(), 18.0, p -> !p.isSpectator() && !(p.getVehicle() instanceof BellEntity));
            if (near != null && !this.quiet(near)) {
                this.follows = 0;
                if (this.squaredDistanceTo(near) < 64.0) {
                    this.shy = 160;
                    this.to = this.getPos().add(this.getPos().subtract(near.getPos()).normalize().multiply(8.0)).add(0.0, 2.0, 0.0);
                }
            } else if (near != null && this.shy == 0) {
                // over one's shoulder and a little ahead, where a lamp would be held
                double yaw = Math.toRadians(near.getYaw() + 38.0F * (this.getId() % 2 == 0 ? 1 : -1));
                this.to = near.getEyePos().add(-Math.sin(yaw) * 2.6, 0.6 + (this.getId() % 3) * 0.5, Math.cos(yaw) * 2.6);
                if (++this.follows == 60 && near instanceof ServerPlayerEntity player) {
                    DeepDeeds.give(player, "quiet");
                }
            } else if (this.to == null || this.squaredDistanceTo(this.to) < 2.0 || this.random.nextInt(30) == 0) {
                this.to = this.wander(9.0, 4.0);
            }
            if (near != null) {
                this.lastX = near.getX();
                this.lastY = near.getY();
                this.lastZ = near.getZ();
            }
        }
        // it goes by strokes: a push as the shade closes, and a long glide
        if (this.to != null && this.age % 24 == this.getId() % 24) {
            double far = Math.sqrt(this.squaredDistanceTo(this.to));
            if (far > 0.8) {
                boolean open = this.water(this.getPos().add(this.to.subtract(this.getPos()).normalize().multiply(Math.min(1.6, far))));
                this.push(open ? this.to : this.past(this.to), Math.min(0.17, 0.05 + far * 0.02));
            }
        }
        if (this.stung == 0) {
            for (ServerPlayerEntity p : world.getEntitiesByClass(ServerPlayerEntity.class, this.getBoundingBox().contract(0.12, 0.0, 0.12).withMaxY(this.getY() + 0.75), p -> !p.isCreative() && !p.isSpectator() && !p.hasVehicle())) {
                this.sting(p);
            }
        }
    }

    private void sting(ServerPlayerEntity p) {
        this.stung = 40;
        this.shy = 100;
        Memory.take(p, STINGS);
        p.damage(this.getDamageSources().mobAttack(this), 1.0F);
        this.playSound(DeepSounds.JELLY_STING, 0.9F, 1.0F);
        this.push(p.getPos(), -0.2);
        Diver.log(p, "deep_twilight");
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        // struck by hand, it stings the hand
        if (!this.getWorld().isClient() && source.getSource() instanceof ServerPlayerEntity p && source.getSource() == source.getAttacker() && this.stung == 0 && !p.isCreative()) {
            this.sting(p);
        }
        return super.damage(source, amount);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return DeepSounds.JELLY_AMBIENT;
    }

    @Override
    public int getMinAmbientSoundDelay() {
        return 320;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return DeepSounds.JELLY_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return DeepSounds.JELLY_DEATH;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("Shade", this.shade());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.setShade(nbt.getInt("Shade"));
    }
}
