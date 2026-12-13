package com.windykindy49.dreamrift.entity;

import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.plane.PlaneField;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModParticles;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * A rift: a crack in the air through which the inside of a dream shows. On the common plane one hangs over every sleeper, where their
 * body lies in the waking world; stepping into it is stepping into their dream. Inside a dream, a rift marks where someone came in from
 * the plane, and leads back there.
 */
public class RiftEntity extends Entity {
    /** Over a sleeper on the plane, and the way back out of a dream. */
    public static final int TO_DREAM = 0, RETURN = 1;
    /** Inside the dream of a creature: the second rift, behind which lies a dream within the dream; and the way back out of that. */
    public static final int DEEPER = 2, SHALLOWER = 3;
    /** On the plane, the work of the Eater: what is left of a rift it bit through; the maw of its nest; and, inside the nest, the way back out. */
    public static final int REMAINS = 4, MAW = 5, WAY_OUT = 6;
    /** What a rift looks like tells what lies behind it. */
    public static final int QUIET = 0, RAGGED = 1, SEALED = 2, FADING = 3, BITTEN = 4;
    private static final TrackedData<Float> BEARING = DataTracker.registerData(RiftEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Optional<UUID>> OWNER = DataTracker.registerData(RiftEntity.class, TrackedDataHandlerRegistry.OPTIONAL_UUID);
    private static final TrackedData<Integer> KIND = DataTracker.registerData(RiftEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> LOOK = DataTracker.registerData(RiftEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<String> NAME = DataTracker.registerData(RiftEntity.class, TrackedDataHandlerRegistry.STRING);
    /** The thread of light that was laid from this rift to the nearest stream. It goes when the rift does. */
    private long[] thread = new long[0];
    /** Every block of the way from this rift to the stream, whoever laid it: where two threads run together, each needs the blocks of the other. */
    private long[] path = new long[0];
    private int fading;

    public RiftEntity(EntityType<? extends RiftEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
        this.noClip = true;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(OWNER, Optional.empty());
        this.dataTracker.startTracking(KIND, TO_DREAM);
        this.dataTracker.startTracking(LOOK, QUIET);
        this.dataTracker.startTracking(NAME, "");
        this.dataTracker.startTracking(BEARING, 0.0F);
    }

    public void setup(UUID owner, String name, int kind) {
        this.dataTracker.set(OWNER, Optional.ofNullable(owner));
        this.dataTracker.set(NAME, name == null ? "" : name);
        this.dataTracker.set(KIND, kind);
    }

    /** Which way what runs out of a bitten rift runs: towards the nest. */
    public float getBearing() {
        return this.dataTracker.get(BEARING);
    }

    public void setBearing(float yaw) {
        this.dataTracker.set(BEARING, yaw);
    }

    @Override
    public boolean shouldSave() {
        // the Eater's work is put on the plane as walkers come near it, and is not kept
        return this.getKind() < REMAINS && super.shouldSave();
    }

    public UUID getOwner() {
        return this.dataTracker.get(OWNER).orElse(null);
    }

    public String getOwnerName() {
        return this.dataTracker.get(NAME);
    }

    public int getKind() {
        return this.dataTracker.get(KIND);
    }

    public int getLook() {
        return this.dataTracker.get(LOOK);
    }

    public void setLook(int look) {
        if (this.getLook() != look) {
            this.dataTracker.set(LOOK, look);
        }
    }

    public void setThread(long[] thread) {
        this.thread = thread;
    }

    public void setPath(long[] path) {
        this.path = path;
    }

    public long[] getPath() {
        return this.path;
    }

    public long[] getThread() {
        return this.thread;
    }

    /** The owner is waking: the rift flickers for five seconds and is gone. */
    public void fade() {
        if (this.fading == 0) {
            this.fading = 100;
            this.setLook(FADING);
        }
    }

    public boolean isFading() {
        return this.fading > 0;
    }

    @Override
    public void tick() {
        super.tick();
        World world = this.getWorld();
        if (world.isClient()) {
            if (this.getLook() == BITTEN) {
                if (this.age % 2 == 0) {
                    // the dark still runs out of it, and it runs the way the Eater went home
                    float yaw = this.getKind() == REMAINS ? this.getBearing() : this.random.nextFloat() * 360.0F;
                    double vx = -Math.sin(yaw * Math.PI / 180.0), vz = Math.cos(yaw * Math.PI / 180.0);
                    world.addParticle(ModParticles.NIGHTMARE_DUST, this.getX() + (this.random.nextDouble() - 0.5) * 0.8, this.getY() + 0.4 + this.random.nextDouble() * 2.0,
                        this.getZ() + (this.random.nextDouble() - 0.5) * 0.8, vx * 0.09, 0.005, vz * 0.09);
                }
                return;
            }
            if (this.age % 3 == 0) {
                // what is near is drawn slowly in
                double a = this.random.nextDouble() * Math.PI * 2.0, r = 1.2 + this.random.nextDouble() * 1.6, h = this.random.nextDouble() * 2.4;
                world.addParticle(this.getLook() == RAGGED ? ModParticles.NIGHTMARE_DUST : ModParticles.DREAM_DUST, this.getX() + Math.cos(a) * r, this.getY() + h, this.getZ() + Math.sin(a) * r,
                    -Math.cos(a) * 0.04, (1.2 - h) * 0.02, -Math.sin(a) * 0.04);
            }
            if (this.getKind() == TO_DREAM && (this.age + this.getId() * 13) % (this.getLook() == RAGGED ? 60 : 80) == 0) {
                // by a rift one hears the sleeper: breathing, or a heart that runs from something
                world.playSound(this.getX(), this.getY() + 1.0, this.getZ(), this.getLook() == RAGGED ? com.windykindy49.dreamrift.registry.ModSounds.RIFT_RAGGED
                    : com.windykindy49.dreamrift.registry.ModSounds.RIFT_HUM, net.minecraft.sound.SoundCategory.AMBIENT, 0.9F, this.getLook() == FADING ? 0.8F : 1.0F, false);
            }
            return;
        }
        if (this.fading > 0 && --this.fading == 0) {
            Plane.closed((ServerWorld)world, this);
            this.discard();
            return;
        }
        if (this.age % 4 == 0) {
            for (PlayerEntity p : world.getEntitiesByClass(PlayerEntity.class, this.getBoundingBox().expand(-0.15, 0.0, -0.15), e -> e.isAlive() && !e.isSpectator())) {
                Plane.step((ServerPlayerEntity)p, this);
            }
        }
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (!this.getWorld().isClient() && hand == Hand.MAIN_HAND) {
            if (this.getKind() == REMAINS || this.getKind() == MAW) {
                com.windykindy49.dreamrift.plane.Nest.look((ServerPlayerEntity)player, this);
            } else if (this.getKind() == WAY_OUT) {
                player.sendMessage(net.minecraft.text.Text.translatable("message.dreamrift.nest.way_out").formatted(net.minecraft.util.Formatting.AQUA), true);
            } else {
                Plane.peek((ServerPlayerEntity)player, this);
            }
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    @Override
    public void remove(RemovalReason reason) {
        if (reason.shouldDestroy() && this.getWorld() instanceof ServerWorld world) {
            // the thread dries up; what is a stream stays a stream, and what the thread of another rift runs along passes to that rift
            java.util.Set<Long> mine = new java.util.HashSet<>();
            for (long l : this.thread) {
                mine.add(l);
            }
            if (!mine.isEmpty()) {
                for (Entity e : world.iterateEntities()) {
                    if (e instanceof RiftEntity other && other != this && !other.isRemoved() && other.path.length > 0) {
                        java.util.List<Long> taken = new java.util.ArrayList<>();
                        for (long l : other.path) {
                            if (mine.remove(l)) {
                                taken.add(l);
                            }
                        }
                        if (!taken.isEmpty()) {
                            long[] grown = java.util.Arrays.copyOf(other.thread, other.thread.length + taken.size());
                            for (int i = 0; i < taken.size(); i++) {
                                grown[other.thread.length + i] = taken.get(i);
                            }
                            other.thread = grown;
                        }
                    }
                }
            }
            for (long l : mine) {
                BlockPos p = BlockPos.fromLong(l);
                if (world.getBlockState(p).isOf(ModBlocks.DREAM_GLAZE) && !(Plane.is(world) && PlaneField.stream(p.getX(), p.getZ()))) {
                    world.setBlockState(p, Blocks.AIR.getDefaultState(), 3);
                }
            }
            this.thread = new long[0];
            this.path = new long[0];
        }
        super.remove(reason);
    }

    @Override
    public boolean canHit() {
        return !this.isRemoved();
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canUsePortals() {
        return false;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        this.dataTracker.set(OWNER, nbt.containsUuid("Owner") ? Optional.of(nbt.getUuid("Owner")) : Optional.empty());
        this.dataTracker.set(NAME, nbt.getString("OwnerName"));
        this.dataTracker.set(KIND, nbt.getInt("Kind"));
        this.dataTracker.set(LOOK, nbt.getInt("Look"));
        this.thread = nbt.getLongArray("Thread");
        this.path = nbt.getLongArray("Path");
        this.fading = nbt.getInt("Fading");
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        if (this.getOwner() != null) {
            nbt.putUuid("Owner", this.getOwner());
        }
        nbt.putString("OwnerName", this.getOwnerName());
        nbt.putInt("Kind", this.getKind());
        nbt.putInt("Look", this.getLook());
        nbt.putLongArray("Thread", this.thread);
        nbt.putLongArray("Path", this.path);
        nbt.putInt("Fading", this.fading);
    }

    @Override
    public Packet<ClientPlayPacketListener> createSpawnPacket() {
        return new EntitySpawnS2CPacket(this);
    }
}
