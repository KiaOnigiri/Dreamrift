package com.windykindy49.dreamrift.entity;

import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.item.DreamFragmentItem;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.plane.SandmanShop;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.UUID;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * A lost dream: the shining shape of a creature that sleeps somewhere near, strayed off the stream and unable to find its own rift.
 * Touched, it follows; led to the rift of its sleeper, it goes in, and leaves a scrap of that creature's dream to whoever led it,
 * without any fight.
 */
public class LostDreamEntity extends PathAwareEntity {
    private static final TrackedData<String> MOB = DataTracker.registerData(LostDreamEntity.class, TrackedDataHandlerRegistry.STRING);
    private static final TrackedData<Boolean> LED = DataTracker.registerData(LostDreamEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private UUID sleeper, leader;
    /** Where its rift is, once it has seen it and drifts over to it. */
    private net.minecraft.util.math.Vec3d home;
    /** Its leader waits at the rift and it comes no nearer: after so many ticks it takes the straight way. */
    private static final int HELD_UP = 80;
    private double nearest = Double.MAX_VALUE;
    private int lonely, held;

    public LostDreamEntity(EntityType<? extends LostDreamEntity> type, World world) {
        super(type, world);
        this.setStepHeight(1.0F);
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 10.0).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.3).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 64.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(MOB, "minecraft:pig");
        this.dataTracker.startTracking(LED, false);
    }

    public void setup(EntityType<?> type, UUID sleeper) {
        this.dataTracker.set(MOB, Registries.ENTITY_TYPE.getId(type).toString());
        this.sleeper = sleeper;
    }

    /** The kind of creature whose shape it has. */
    public String getMob() {
        return this.dataTracker.get(MOB);
    }

    public boolean isLed() {
        return this.dataTracker.get(LED);
    }

    public UUID getSleeper() {
        return this.sleeper;
    }

    @Override
    public Text getName() {
        EntityType<?> type = Registries.ENTITY_TYPE.get(new Identifier(this.getMob()));
        return Text.translatable("entity.dreamrift.lost_dream.of", type.getName());
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (!this.getWorld().isClient() && hand == Hand.MAIN_HAND) {
            this.leader = player.getUuid();
            this.dataTracker.set(LED, true);
            this.playSound(ModSounds.LOST_DREAM_FOLLOW, 0.8F, 1.0F);
            Sonnik.learn((ServerPlayerEntity)player, "guide");
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient() && (this.age + this.getId()) % 4 == 0) {
            // light comes off it and rises
            this.getWorld().addParticle(ModParticles.DREAM_DUST, this.getParticleX(0.7), this.getRandomBodyY(), this.getParticleZ(0.7), 0.0, 0.03, 0.0);
        }
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        if (!(this.getWorld() instanceof ServerWorld world)) {
            return;
        }
        // on its way to its rift it is held by nothing: where the stream rises or falls in steps between them, it passes through the step
        this.noClip = this.home != null;
        if (this.home != null) {
            net.minecraft.util.math.Vec3d to = this.home.subtract(this.getPos());
            double far = to.length();
            if (far > 0.3) {
                this.setVelocity(to.multiply(Math.min(0.16, far) / far));
                float yaw = (float)(Math.atan2(to.z, to.x) * 180.0 / Math.PI) - 90.0F;
                this.setYaw(yaw);
                this.bodyYaw = yaw;
                this.headYaw = yaw;
            } else {
                this.setVelocity(net.minecraft.util.math.Vec3d.ZERO);
            }
        }
        if (this.age % 10 != 0) {
            return;
        }
        RiftEntity rift = this.sleeper == null ? null : Plane.riftOf(world, this.sleeper, RiftEntity.TO_DREAM);
        ServerPlayerEntity by = this.leader == null ? null : world.getServer().getPlayerManager().getPlayer(this.leader);
        if (this.sleeper == null || Plane.is(world) && rift == null && !Plane.has(this.sleeper)) {
            // the one who was dreaming it has woken
            world.spawnParticles(ModParticles.DREAM_DUST, this.getX(), this.getBodyY(0.5), this.getZ(), 20, 0.3, 0.5, 0.3, 0.02);
            this.discard();
            return;
        }
        if (rift != null && this.squaredDistanceTo(rift) < 3.5 * 3.5 && by != null && by.squaredDistanceTo(this) < 24.0 * 24.0) {
            // home: it goes in, and what it leaves is a scrap of that dream
            ItemStack scrap = DreamFragmentItem.of(Registries.ENTITY_TYPE.get(new Identifier(this.getMob())));
            if (!by.getInventory().insertStack(scrap)) {
                ItemEntity drop = by.dropItem(scrap, false);
                if (drop != null) {
                    drop.setPickupDelay(0);
                }
            }
            DreamerState.of(by).bump("guided", 1);
            SandmanShop.guided(by);
            world.spawnParticles(ModParticles.DREAM_DUST, this.getX(), this.getBodyY(0.5), this.getZ(), 30, 0.3, 0.6, 0.3, 0.05);
            world.playSound(null, this.getBlockPos(), ModSounds.LOST_DREAM_HOME, SoundCategory.NEUTRAL, 1.0F, 1.0F);
            this.discard();
            return;
        }
        if (by == null || !by.isAlive() || by.getWorld() != world || by.squaredDistanceTo(this) > 40.0 * 40.0) {
            if (this.isLed()) {
                this.dataTracker.set(LED, false);
                this.leader = null;
            }
            this.getNavigation().stop();
            if (world.getClosestPlayer(this.getX(), this.getY(), this.getZ(), 96.0, false) == null && ++this.lonely > 120) {
                this.discard();
            }
            return;
        }
        this.lonely = 0;
        if (this.home != null) {
            // it has seen its rift and is on its way over
            this.home = rift == null ? null : rift.getPos();
            this.setNoGravity(this.home != null);
        } else if (rift != null && by.squaredDistanceTo(rift) < 6.0 * 6.0 && this.squaredDistanceTo(rift) < 14.0 * 14.0) {
            // its leader stands at the rift: the last steps it finds by itself. It is a dream and needs no ground for them: it drifts straight over
            this.home = rift.getPos();
            this.getNavigation().stop();
            this.setNoGravity(true);
        } else if (rift != null && by.squaredDistanceTo(rift) < 6.0 * 6.0) {
            this.getNavigation().startMovingTo(rift.getX(), rift.getY(), rift.getZ(), 1.0);
            // where a step of the stream or a gap in it holds it up, it does not stand there for ever: it sees its rift from there as well
            double far = this.distanceTo(rift);
            if (far < this.nearest - 0.5) {
                this.nearest = far;
                this.held = 0;
            } else if ((this.held += 10) >= HELD_UP) {
                this.home = rift.getPos();
                this.getNavigation().stop();
                this.setNoGravity(true);
            }
        } else {
            this.nearest = Double.MAX_VALUE;
            this.held = 0;
            if (this.squaredDistanceTo(by) > 3.0 * 3.0) {
                this.getNavigation().startMovingTo(by, 1.1);
            } else {
                this.getNavigation().stop();
            }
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
    protected void pushAway(net.minecraft.entity.Entity entity) {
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
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.LOST_DREAM_AMBIENT;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putString("Mob", this.getMob());
        if (this.sleeper != null) {
            nbt.putUuid("Sleeper", this.sleeper);
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("Mob")) {
            this.dataTracker.set(MOB, nbt.getString("Mob"));
        }
        this.sleeper = nbt.containsUuid("Sleeper") ? nbt.getUuid("Sleeper") : null;
    }
}
