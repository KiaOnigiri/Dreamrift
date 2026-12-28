package com.windykindy49.dreamrift.guard.kept;

import com.windykindy49.dreamrift.registry.ModParticles;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** The star as it is seen: a streak while it comes down, then a lump with six arms that lies in its crater and grows less. What becomes of it is settled in {@link FallenStar}; this one is never kept by the world, but set there anew. */
public final class FallenStarEntity extends Entity {
    public static final byte FALLING = 0, HOT = 1, COLD = 2;
    private static final TrackedData<Byte> STATE = DataTracker.registerData(FallenStarEntity.class, TrackedDataHandlerRegistry.BYTE);
    /** How many of its twelve parts are left to be seen. */
    private static final TrackedData<Byte> PARTS = DataTracker.registerData(FallenStarEntity.class, TrackedDataHandlerRegistry.BYTE);
    /** For the eyes: how long ago something was last broken off it, and how long it has been lying there. */
    public int struck = 100, lies;
    private int parts = 12;

    public FallenStarEntity(EntityType<? extends FallenStarEntity> type, World world) {
        super(type, world);
        this.ignoreCameraFrustum = true;
    }

    FallenStarEntity(ServerWorld world, Vec3d at) {
        this(KeptThings.FALLEN_STAR, world);
        this.refreshPositionAndAngles(at.x, at.y, at.z, world.random.nextFloat() * 360.0F, 0.0F);
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(STATE, FALLING);
        this.dataTracker.startTracking(PARTS, (byte)12);
    }

    void shows(int left, byte state) {
        this.dataTracker.set(STATE, state);
        this.dataTracker.set(PARTS, (byte)Math.min(12, (int)Math.ceil(left * 12.0 / Math.max(1, FallenStar.PIECES))));
    }

    public int parts() {
        return this.dataTracker.get(PARTS);
    }

    public byte state() {
        return this.dataTracker.get(STATE);
    }

    @Override
    public void tick() {
        super.tick();
        World w = this.getWorld();
        if (!w.isClient()) {
            return;
        }
        this.struck++;
        if (this.parts() < this.parts) {
            this.struck = 0;
        }
        this.parts = this.parts();
        if (this.state() == FALLING) {
            return;
        }
        this.lies++;
        double x = this.getX(), y = this.getY() + 0.7, z = this.getZ();
        if (this.state() == HOT) {
            if (this.random.nextInt(3) == 0) {
                w.addParticle(KeptThings.SPARK, x + (this.random.nextDouble() - 0.5) * 1.3, y + (this.random.nextDouble() - 0.3) * 0.9, z + (this.random.nextDouble() - 0.5) * 1.3, 0.0, 0.03 + this.random.nextDouble() * 0.03, 0.0);
            }
            if (this.random.nextInt(9) == 0) {
                // one sees from a long way off where it has come down
                w.addImportantParticle(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, true, x + (this.random.nextDouble() - 0.5) * 0.8, y + 0.4, z + (this.random.nextDouble() - 0.5) * 0.8, 0.0, 0.07, 0.0);
            }
            if (this.lies % 58 == 1) {
                w.playSound(x, y, z, KeptThings.HUMS, SoundCategory.BLOCKS, 1.0F, 0.97F + this.random.nextFloat() * 0.06F, false);
            }
        } else if (this.random.nextInt(9) == 0) {
            w.addParticle(ModParticles.DREAM_DUST, x + (this.random.nextDouble() - 0.5) * 1.2, y + (this.random.nextDouble() - 0.5) * 0.8, z + (this.random.nextDouble() - 0.5) * 1.2, 0.0, 0.01, 0.0);
        }
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (this.state() == FALLING || player.isSpectator()) {
            return ActionResult.PASS;
        }
        if (this.getWorld() instanceof ServerWorld w && player instanceof ServerPlayerEntity p) {
            FallenStar star = FallenStar.of(w.getServer());
            if (this.state() == HOT) {
                w.playSound(null, this.getX(), this.getY() + 0.6, this.getZ(), KeptThings.HOT, SoundCategory.BLOCKS, 0.8F, 1.0F);
                w.spawnParticles(ParticleTypes.SMOKE, p.getX() * 0.35 + this.getX() * 0.65, this.getY() + 0.9, p.getZ() * 0.35 + this.getZ() * 0.65, 5, 0.1, 0.1, 0.1, 0.01);
                p.sendMessage(Text.translatable("message.dreamrift.fallen_star.hot"), true);
            } else if (star.picked(p)) {
                w.playSound(null, this.getX(), this.getY() + 0.6, this.getZ(), KeptThings.PICKED_UP, SoundCategory.PLAYERS, 1.0F, 1.0F);
                w.spawnParticles(KeptThings.SPARK, this.getX(), this.getY() + 0.6, this.getZ(), 24, 0.5, 0.4, 0.5, 0.05);
                this.discard();
            }
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    /** Nobody can do anything to it but those who come for it. */
    @Override
    public boolean damage(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean canHit() {
        return this.state() != FALLING && !this.isRemoved();
    }

    @Override
    public boolean isPushedByFluids() {
        return false;
    }

    @Override
    public ItemStack getPickBlockStack() {
        return new ItemStack(KeptThings.STAR);
    }

    @Override
    public boolean shouldRender(double distance) {
        return distance < 256.0 * 256.0;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
    }
}
