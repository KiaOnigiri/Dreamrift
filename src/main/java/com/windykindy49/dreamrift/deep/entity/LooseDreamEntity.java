package com.windykindy49.dreamrift.deep.entity;

import com.windykindy49.dreamrift.deep.Anchorage;
import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.Ocean;
import com.windykindy49.dreamrift.deep.block.AnchorBlocks.Dream;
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
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * The ferrywoman's dream, broken loose: a boat with two in it under one umbrella. It goes round over the Forest with a piece of its chain hanging from it, and rises as far as there is to rise. Whoever
 * takes hold of the end leads it like a balloon, and is lifted a little by it; so does a harpoon. Near an anchor that holds nothing it ties itself up. (It stands where the end of its chain is, and is
 * as tall as the chain and the dream together.)
 */
public class LooseDreamEntity extends Entity {
    /** How many links hang from it; how high the end of them floats over the ground of the Forest when nobody has hold of it. */
    public static final int LINKS = 8, FLOATS = 104;
    /** How near the end of the chain must come to the anchor, and how many links it is tied up with. */
    public static int TIES = 4, TALL = 26;
    private static final TrackedData<Integer> HOLDER = DataTracker.registerData(LooseDreamEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private int mooring;
    private BlockPos at;
    private java.util.UUID by;
    // on the game of whoever looks
    private int steps;
    private double toX, toY, toZ;
    public float swayX, swayZ, prevSwayX, prevSwayZ;

    public LooseDreamEntity(EntityType<? extends LooseDreamEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
        this.noClip = true;
        this.ignoreCameraFrustum = true;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(HOLDER, -1);
    }

    /** Who has hold of the end, or null. */
    public PlayerEntity holder() {
        return this.dataTracker.get(HOLDER) < 0 ? null : this.getWorld().getEntityById(this.dataTracker.get(HOLDER)) instanceof PlayerEntity p ? p : null;
    }

    public boolean mooring() {
        return this.mooring > 0;
    }

    /** Taken hold of with a hand, and let go of again. */
    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) {
            return ActionResult.PASS;
        }
        if (!this.getWorld().isClient() && !this.mooring()) {
            if (this.holder() == player) {
                this.drop();
            } else if (this.holder() == null) {
                this.dataTracker.set(HOLDER, player.getId());
                this.by = player.getUuid();
                this.getWorld().playSound(null, this.getBlockPos(), DeepSounds.TETHER_TAKE, SoundCategory.PLAYERS, 0.9F, 1.0F);
            }
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    public void drop() {
        this.dataTracker.set(HOLDER, -1);
        this.getWorld().playSound(null, this.getBlockPos(), DeepSounds.TETHER_TAKE, SoundCategory.PLAYERS, 0.7F, 1.15F);
    }

    /** Whoever tows it with a harpoon has done as much as one who leads it by the hand. */
    public void towedBy(PlayerEntity player) {
        this.by = player.getUuid();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            Vec3d was = this.getPos();
            if (this.steps > 0) {
                this.setPosition(this.getX() + (this.toX - this.getX()) / this.steps, this.getY() + (this.toY - this.getY()) / this.steps, this.getZ() + (this.toZ - this.getZ()) / this.steps);
                this.steps--;
            }
            // what floats on a string lags behind the hand that leads it
            this.prevSwayX = this.swayX;
            this.prevSwayZ = this.swayZ;
            this.swayX += MathHelper.clamp((float)(was.x - this.getX()) * 3.4F - this.swayX, -0.12F, 0.12F) * 0.5F;
            this.swayZ += MathHelper.clamp((float)(was.z - this.getZ()) * 3.4F - this.swayZ, -0.12F, 0.12F) * 0.5F;
            return;
        }
        ServerWorld world = (ServerWorld)this.getWorld();
        Ocean ocean = Ocean.at(this.getX());
        if (this.mooring > 0) {
            this.moor(world, ocean);
            return;
        }
        if (ocean == null || !Deep.is(world) || ocean.moored != null) {
            this.discard();
            return;
        }
        PlayerEntity holder = this.holder();
        if (holder != null && (!holder.isAlive() || holder.isSpectator() || holder.hasVehicle() || holder.squaredDistanceTo(this.getX(), this.getY(), this.getZ()) > 64.0 || holder.isSneaking() && !holder.isOnGround())) {
            this.drop();
            holder = null;
        }
        if (holder != null) {
            Vec3d hand = holder.getPos().add(0.0, holder.getHeight() * 0.72, 0.0).add(Vec3d.fromPolar(0.0F, holder.getYaw() + 34.0F).multiply(0.55)), way = hand.subtract(this.getPos());
            this.setVelocity(way.multiply(0.55));
            // it wants up, and takes whoever holds it along, if they let it
            if (!holder.isOnGround()) {
                holder.addVelocity(0.0, 0.016, 0.0);
                holder.velocityModified = true;
                holder.fallDistance = 0.0F;
            }
        } else if (!this.towed()) {
            // round over the tops of the chains, slowly, always the same way
            double a = Math.atan2(this.getZ() - ocean.z(), this.getX() - ocean.x()) + 0.12, r = 58.0 + 14.0 * Math.sin(this.age * 0.0021 + this.getId());
            Vec3d to = new Vec3d(ocean.x() + Math.cos(a) * r, Anchorage.Y + FLOATS + Math.sin(this.age * 0.013) * 2.0, ocean.z() + Math.sin(a) * r), way = to.subtract(this.getPos());
            this.setVelocity(this.getVelocity().multiply(0.94).add(way.normalize().multiply(0.0065)));
        }
        Vec3d v = this.getVelocity();
        this.setPosition(this.getPos().add(v));
        if (ocean.anchor != null && this.age % 5 == 0 && ocean.anchor.isWithinDistance(this.getPos(), TIES + 0.5)) {
            this.at = ocean.anchor;
            this.mooring = 1;
            this.dataTracker.set(HOLDER, -1);
            world.playSound(null, ocean.anchor, DeepSounds.TETHER_TIE, SoundCategory.BLOCKS, 1.6F, 1.0F);
        }
    }

    /** Whether a harpoon has it just now: then that moves it. */
    private boolean towed() {
        return !this.getWorld().getEntitiesByClass(HarpoonEntity.class, this.getBoundingBox().expand(3.0), h -> h.caught() == this).isEmpty();
    }

    /** It has found an anchor that is free: the end makes itself fast, and the dream goes up on it, link after link. */
    private void moor(ServerWorld world, Ocean ocean) {
        this.mooring++;
        double x = this.at.getX() + 0.5, z = this.at.getZ() + 0.5;
        int up = this.mooring / 3;
        this.setPosition(this.getX() + (x - this.getX()) * 0.2, this.getY() + (this.at.getY() + 1.0 + up - this.getY()) * 0.2, this.getZ() + (z - this.getZ()) * 0.2);
        if (this.mooring % 3 != 0) {
            return;
        }
        if (up <= TALL - LINKS) {
            BlockPos link = this.at.up(up);
            if (world.getBlockState(link).isAir()) {
                world.setBlockState(link, DeepThings.TETHER.getDefaultState());
            }
            if (up % 3 == 1) {
                world.playSound(null, this.at, DeepSounds.TETHER_TAKE, SoundCategory.BLOCKS, 1.0F, 0.8F + up * 0.02F);
            }
            return;
        }
        for (int i = TALL - LINKS + 1; i <= TALL; i++) {
            BlockPos link = this.at.up(i);
            if (world.getBlockState(link).isAir()) {
                world.setBlockState(link, DeepThings.TETHER.getDefaultState());
            }
        }
        world.setBlockState(this.at.up(TALL + 1), DeepThings.DREAM.getDefaultState().with(Dream.KIND, Dream.HERS));
        this.discard();
        if (ocean != null) {
            ServerPlayerEntity player = this.by == null ? null : world.getServer().getPlayerManager().getPlayer(this.by);
            Anchorage.moored(world, ocean, this.at, player);
        }
    }

    // ---- what a thing is that is no creature
    @Override
    public boolean canHit() {
        return !this.isRemoved();
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        return false;
    }

    @Override
    public void updateTrackedPositionAndAngles(double x, double y, double z, float yaw, float pitch, int steps, boolean interpolate) {
        this.toX = x;
        this.toY = y;
        this.toZ = z;
        this.steps = 4;
    }

    @Override
    public boolean shouldRender(double distance) {
        return distance < 160.0 * 160.0;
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

    /** Whether this is one that only holds something: no blow lands on it. */
    @Override
    public boolean isAttackable() {
        return false;
    }

    public boolean held(Entity who) {
        return this.holder() == who;
    }
}
