package com.windykindy49.dreamrift.deep.entity;

import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepDeeds;
import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.Diver;
import com.windykindy49.dreamrift.deep.Memory;
import com.windykindy49.dreamrift.deep.Stillness;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * The Angler. It lies on the floor of the Silence with its lower jaw in the silt and its mouth open, and before the mouth, between the teeth, hangs its light. From afar that is a spark like any other; from
 * near by it is something out of one's own pockets. Whoever goes up to it is standing in the mouth by then. It lets go of nobody's memory it has once bitten off; but it does not follow, and it cannot
 * spell.
 */
public class AnglerEntity extends Drifter {
    /** So near to its light one must come for the mouth to shut, in blocks; how much of one's memory is gone then, in hundredths; and of one's health. */
    public static float NEAR = 3.0F, BITES = 7.0F;
    public static int TAKES = 35;
    /** How long the mouth takes to shut, and how long it is about in all once it has shut or been found out. */
    public static final int SHUTS = 5, GOES_IN = 46;
    public static final int WAITS = 0, SHUT = 1, GOES = 2;
    private static final TrackedData<Integer> MODE = DataTracker.registerData(AnglerEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private SparkEntity light;
    private int ticks;
    private final Set<UUID> been = new HashSet<>();
    /** For the picture: how long it has done what it does. */
    public int modeAge;

    public AnglerEntity(EntityType<? extends AnglerEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 15;
        this.glides = 0.6;
        this.ignoreCameraFrustum = true;
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 50.0).add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(MODE, WAITS);
    }

    public int mode() {
        return this.dataTracker.get(MODE);
    }

    private void mode(int mode) {
        this.dataTracker.set(MODE, mode);
        this.ticks = 0;
    }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (MODE.equals(data)) {
            this.modeAge = 0;
        }
    }

    /** Where it holds its light: before it, a little over the ground, between the teeth of its lower jaw. */
    public Vec3d bait() {
        float yaw = this.getYaw() * 0.017453292F;
        return this.getPos().add(-MathHelper.sin(yaw) * 3.1, 1.05 + 0.12 * MathHelper.sin(this.age * 0.05F), MathHelper.cos(yaw) * 3.1);
    }

    /** Out of whose pockets the thing is that it shows: the light takes on the look of what they have the least by heart. */
    private static ItemStack out(PlayerEntity p) {
        List<ItemStack> all = new ArrayList<>();
        for (int i = 0; i < p.getInventory().size(); i++) {
            ItemStack s = p.getInventory().getStack(i);
            if (!s.isEmpty()) {
                all.add(s);
            }
        }
        if (p instanceof ServerPlayerEntity sp && Diver.of(sp).stolenSlot >= 0 && !p.getInventory().getStack(Diver.of(sp).stolenSlot).isEmpty()) {
            return p.getInventory().getStack(Diver.of(sp).stolenSlot).copyWithCount(1);
        }
        return all.isEmpty() ? new ItemStack(DeepThings.PEARL) : all.get(p.getRandom().nextInt(all.size())).copyWithCount(1);
    }

    @Override
    public void tick() {
        super.tick();
        this.modeAge++;
    }

    @Override
    protected void mobTick() {
        ServerWorld world = (ServerWorld)this.getWorld();
        this.ticks++;
        this.setVelocity(Vec3d.ZERO);
        PlayerEntity p = this.nearest(world);
        if (this.mode() != WAITS) {
            if (this.mode() == SHUT && this.ticks == SHUTS) {
                this.bites(world);
            }
            if (this.ticks > GOES_IN) {
                this.discard();
            }
            return;
        }
        if (p == null) {
            if (this.ticks > 1200 || world.getClosestPlayer(this, 90.0) == null) {
                this.discard();
            }
            return;
        }
        if (this.light == null || this.light.isRemoved()) {
            this.light = DeepThings.SPARK.create(world);
            this.light.held(this, out(p));
            this.light.setPosition(this.bait());
            world.spawnEntity(this.light);
        }
        double d = p.squaredDistanceTo(this.light);
        boolean seen = p.getRotationVec(1.0F).dotProduct(this.getPos().subtract(p.getEyePos()).normalize()) > 0.35;
        if (!seen && d < 44.0 * 44.0 && d > 30.0) {
            // while one looks elsewhere it turns to one, and is a little nearer
            Vec3d way = p.getPos().subtract(this.getPos());
            this.heed(new Vec3d(way.x, 0.0, way.z), 1.4F);
            Vec3d on = this.getPos().add(way.multiply(1.0, 0.0, 1.0).normalize().multiply(0.035));
            if (Math.abs(on.x - this.getX()) < 1.0 && world.getBlockState(net.minecraft.util.math.BlockPos.ofFloored(on.x, this.getY() - 0.5, on.z)).isOf(DeepThings.BLACK_SILT)) {
                this.setPosition(on);
            }
        }
        this.setPitch(0.0F);
        this.light.setPosition(this.bait());
        if (d < 8.0 * 8.0) {
            this.been.add(p.getUuid());
        } else if (d > 18.0 * 18.0 && this.been.contains(p.getUuid())) {
            // they have read what it says there, and gone away again
            if (p instanceof ServerPlayerEntity sp) {
                Diver.log(sp, "deep_silence");
                DeepDeeds.give(sp, "read_first");
            }
            this.found();
            return;
        }
        if (this.age % 10 == 0 && this.been.isEmpty() && this.ticks % 700 == 0) {
            this.light.held(this, out(p));                                   // if they do not come for this, then perhaps for that
        }
        if (d < NEAR * NEAR && HookEntity.fair(p)) {
            this.mode(SHUT);
            this.playSound(DeepSounds.ANGLER_SNAP, 1.6F, 1.0F);
        }
    }

    private PlayerEntity nearest(ServerWorld world) {
        PlayerEntity best = null;
        double near = 70.0 * 70.0;
        for (PlayerEntity p : world.getPlayers()) {
            double d = p.squaredDistanceTo(this);
            if (d < near && !p.isSpectator() && !p.isCreative()) {
                near = d;
                best = p;
            }
        }
        return best;
    }

    private void bites(ServerWorld world) {
        Vec3d mid = this.bait();
        for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, new net.minecraft.util.math.Box(mid, mid).expand(2.4, 2.0, 2.4), e -> e != this && e.isAlive())) {
            e.damage(this.getDamageSources().mobAttack(this), BITES);
            Vec3d out = e.getPos().subtract(this.getPos()).multiply(1.0, 0.0, 1.0).normalize();
            e.setVelocity(out.x * 0.9, 0.35, out.z * 0.9);
            e.velocityModified = true;
            if (e instanceof ServerPlayerEntity p) {
                Memory.take(p, TAKES);
                Diver.log(p, "deep_silence");
            }
        }
        if (this.light != null) {
            this.light.discard();
        }
    }

    private void found() {
        this.mode(GOES);
        if (this.light != null) {
            this.light.discard();
        }
    }

    /** Its light has been struck off: it shuts its mouth on nothing, and is gone. */
    void robbed(Entity by) {
        this.playSound(DeepSounds.ANGLER_HURT, 1.4F, 1.0F);
        this.mode(GOES);
        if (by instanceof ServerPlayerEntity p) {
            Diver.log(p, "deep_silence");
            DeepDeeds.give(p, "lure");
        }
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        boolean hurt = super.damage(source, amount);
        if (hurt && !this.getWorld().isClient() && this.isAlive() && this.mode() == WAITS && this.getHealth() < this.getMaxHealth() * 0.4F) {
            this.found();
        }
        return hurt;
    }

    @Override
    public void remove(RemovalReason reason) {
        if (this.light != null && !this.getWorld().isClient()) {
            this.light.discard();
        }
        super.remove(reason);
    }

    @Override
    public boolean shouldRender(double distance) {
        return distance < 96.0 * 96.0;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isCollidable() {
        return false;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return DeepSounds.ANGLER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return DeepSounds.ANGLER_DEATH;
    }

    @Override
    public SoundCategory getSoundCategory() {
        return SoundCategory.HOSTILE;
    }

    /** The ground it lies on. */
    public static double floor() {
        return Stillness.FLOOR;
    }

    public static boolean at(World world) {
        return Deep.is(world);
    }
}
