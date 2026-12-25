package com.windykindy49.dreamrift.deep.entity;

import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.Diver;
import com.windykindy49.dreamrift.deep.Ocean;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * A spark in the dark of the Silence. From near by it is a thing that hangs in the water, and says what it is called to whoever looks at it. Either it is a real one, which somebody has lost there, and is
 * taken by going up to it; or it is what an Angler holds out before its mouth, and then there is a mistake in its name.
 */
public class SparkEntity extends Entity {
    private static final TrackedData<ItemStack> WHAT = DataTracker.registerData(SparkEntity.class, TrackedDataHandlerRegistry.ITEM_STACK);
    private static final TrackedData<Integer> BY = DataTracker.registerData(SparkEntity.class, TrackedDataHandlerRegistry.INTEGER);
    /** Which of the things of the ocean this is, or -1. */
    private int which = -1;
    private int steps;
    private double toX, toY, toZ;

    public SparkEntity(EntityType<? extends SparkEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
        this.noClip = true;
        this.ignoreCameraFrustum = true;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(WHAT, ItemStack.EMPTY);
        this.dataTracker.startTracking(BY, -1);
    }

    public ItemStack what() {
        return this.dataTracker.get(WHAT);
    }

    /** The Angler that holds it out, or null if it is a real thing. */
    public AnglerEntity angler() {
        return this.dataTracker.get(BY) < 0 ? null : this.getWorld().getEntityById(this.dataTracker.get(BY)) instanceof AnglerEntity a ? a : null;
    }

    public boolean bait() {
        return this.dataTracker.get(BY) >= 0;
    }

    /** Whom it waits for, if it is something of somebody's that was lost. */
    private java.util.UUID waitsFor;

    /** Whether it is somebody's own thing that waits: those can be seen from afar in any water. */
    public boolean waits() {
        return this.dataTracker.get(BY) == -2;
    }

    public void waits(ServerPlayerEntity whom, ItemStack what) {
        this.waitsFor = whom.getUuid();
        this.dataTracker.set(BY, -2);
        this.dataTracker.set(WHAT, what);
    }

    public void real(int which, ItemStack what) {
        this.which = which;
        this.dataTracker.set(WHAT, what);
    }

    public void held(AnglerEntity by, ItemStack what) {
        this.dataTracker.set(BY, by.getId());
        this.dataTracker.set(WHAT, what);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            if (this.steps > 0) {
                this.setPosition(this.getX() + (this.toX - this.getX()) / this.steps, this.getY() + (this.toY - this.getY()) / this.steps, this.getZ() + (this.toZ - this.getZ()) / this.steps);
                this.steps--;
            }
            return;
        }
        if (this.what().isEmpty()) {
            this.discard();
            return;
        }
        if (this.bait()) {
            AnglerEntity by = this.angler();
            if (by == null || by.isRemoved() || !by.isAlive()) {
                this.discard();
            }
            return;                                                          // it goes where the Angler holds it
        }
        for (PlayerEntity p : this.getWorld().getPlayers()) {
            if (p instanceof ServerPlayerEntity player && (this.waitsFor == null || this.waitsFor.equals(p.getUuid())) && !p.isSpectator() && !p.hasVehicle() && p.getBoundingBox().expand(0.5, 0.4, 0.5).intersects(this.getBoundingBox())) {
                this.taken(player);
                return;
            }
        }
    }

    private void taken(ServerPlayerEntity player) {
        if (this.waitsFor != null) {
            com.windykindy49.dreamrift.deep.wakeful.Waits.found(player, this.what().copy());
            this.discard();
            return;
        }
        Ocean ocean = Ocean.at(this.getX());
        if (ocean != null && this.which >= 0 && Deep.is(this.getWorld())) {
            ocean.things |= 1 << this.which;
            Ocean.dirty();
        }
        player.getInventory().offerOrDrop(this.what().copy());
        this.getWorld().playSound(null, this.getBlockPos(), DeepSounds.PICK, SoundCategory.PLAYERS, 0.8F, 1.0F);
        ((net.minecraft.server.world.ServerWorld)this.getWorld()).spawnParticles(DeepThings.MOTE, this.getX(), this.getY() + 0.3, this.getZ(), 14, 0.2, 0.2, 0.2, 0.01);
        Diver.log(player, "deep_silence");
        this.discard();
    }

    /** The light of an Angler can be struck off its rod. */
    @Override
    public boolean damage(DamageSource source, float amount) {
        if (this.getWorld().isClient() || !this.bait() || this.angler() == null || amount < 0.5F || source.getAttacker() == this.angler()) {
            return false;
        }
        AnglerEntity by = this.angler();
        this.getWorld().spawnEntity(new ItemEntity(this.getWorld(), this.getX(), this.getY() + 0.2, this.getZ(), new ItemStack(DeepThings.LURE)));
        by.robbed(source.getAttacker());
        this.discard();
        return true;
    }

    @Override
    public boolean canHit() {
        return this.bait();
    }

    @Override
    public void updateTrackedPositionAndAngles(double x, double y, double z, float yaw, float pitch, int steps, boolean interpolate) {
        this.toX = x;
        this.toY = y;
        this.toZ = z;
        this.steps = 3;
    }

    @Override
    public boolean shouldRender(double distance) {
        return distance < 128.0 * 128.0;
    }

    @Override
    public boolean shouldSave() {
        return false;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
    }

    @Override
    public boolean isPushedByFluids() {
        return false;
    }

    @Override
    public Packet<ClientPlayPacketListener> createSpawnPacket() {
        return new EntitySpawnS2CPacket(this);
    }

    /** Whether somebody's own light hangs before a wall: kept for the pictures. */
    public Vec3d middle() {
        return this.getPos().add(0.0, this.getHeight() / 2.0, 0.0);
    }

    /** For whoever only looks: the entity that holds it, whatever that is. */
    public Entity by() {
        return this.angler();
    }
}
