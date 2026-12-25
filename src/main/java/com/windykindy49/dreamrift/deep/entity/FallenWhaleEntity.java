package com.windykindy49.dreamrift.deep.entity;

import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.Diver;
import com.windykindy49.dreamrift.deep.Ocean;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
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
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * The fallen whale: the bones of a sky whale that came down from the plane, with a garden on them, and still not quite gone. With grass of the deep planted on
 * five of its ribs it sings, and whoever hears it remembers.
 */
public class FallenWhaleEntity extends Entity {
    public static final int RIBS = 5;
    /** Which ribs have a tuft on them, bit by bit; and whether it sings just now. */
    private static final TrackedData<Integer> TUFTS = DataTracker.registerData(FallenWhaleEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Boolean> SINGS = DataTracker.registerData(FallenWhaleEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private int next = 60, felt;
    /** On the game of whoever looks: how far it has come into its song. */
    public float song, prevSong;

    public FallenWhaleEntity(EntityType<? extends FallenWhaleEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
        this.noClip = true;
        this.ignoreCameraFrustum = true;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(TUFTS, 0);
        this.dataTracker.startTracking(SINGS, false);
    }

    public int tufts() {
        return this.dataTracker.get(TUFTS);
    }

    public boolean sings() {
        return this.dataTracker.get(SINGS);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            this.prevSong = this.song;
            this.song = MathHelper.clamp(this.song + (this.sings() ? 0.012F : -0.02F), 0.0F, 1.0F);
            if (this.sings() && this.random.nextInt(3) == 0) {
                double a = this.random.nextDouble() * Math.PI * 2.0, r = 4.0 + this.random.nextDouble() * 6.0;
                this.getWorld().addParticle(DeepThings.SONG, this.getX() + Math.cos(a) * r, this.getY() + 3.0 + this.random.nextDouble() * 5.0, this.getZ() + Math.sin(a) * r, Math.cos(a) * 0.05, 0.05, Math.sin(a) * 0.05);
            }
            return;
        }
        if (this.age % 10 != 0) {
            return;
        }
        Ocean ocean = Deep.is(this.getWorld()) ? Ocean.at(this.getX()) : null;
        if (ocean != null && (ocean.tufts != this.tufts() || ocean.sings() != this.sings())) {
            this.dataTracker.set(TUFTS, ocean.tufts);
            this.dataTracker.set(SINGS, ocean.sings());
            this.next = Math.min(this.next, 20);
        }
        this.next -= 10;
        if (this.next <= 0) {
            boolean sings = this.sings();
            this.getWorld().playSound(null, this.getX(), this.getY() + 4.0, this.getZ(), sings ? DeepSounds.WHALE_SONG : DeepSounds.WHALE_SIGH, SoundCategory.NEUTRAL, sings ? 4.0F : 2.5F, 0.96F + this.random.nextFloat() * 0.08F);
            this.next = sings ? 460 + this.random.nextInt(200) : 700 + this.random.nextInt(500);
        }
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        if (!stack.isOf(DeepThings.GRASS_ITEM)) {
            if (player instanceof ServerPlayerEntity sp && hand == Hand.MAIN_HAND) {
                Diver.log(sp, "deep_whales");
                this.feels();
            }
            return ActionResult.success(this.getWorld().isClient());
        }
        if (player instanceof ServerPlayerEntity sp) {
            if (this.plant(sp) && !player.isCreative()) {
                stack.decrement(1);
            }
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    /** Touched, it breathes out, and from every rib nothing grows on yet something rises. */
    private void feels() {
        if (!(this.getWorld() instanceof ServerWorld world) || this.age < this.felt) {
            return;
        }
        this.felt = this.age + 50;
        world.playSound(null, this.getX(), this.getY() + 4.0, this.getZ(), DeepSounds.WHALE_SIGH, SoundCategory.NEUTRAL, 1.8F, this.sings() ? 1.12F : 1.0F);
        for (int i = 0; i < RIBS; i++) {
            if ((this.tufts() >> i & 1) == 0) {
                Vec3d at = this.rib(i);
                world.spawnParticles(DeepThings.MOTE, at.x, at.y + 0.3, at.z, 16, 0.6, 0.3, 0.6, 0.012);
            }
        }
    }

    /** A tuft on the next bare rib. With the last of them it sings. */
    public boolean plant(ServerPlayerEntity player) {
        Ocean ocean = Ocean.at(this.getX());
        if (ocean == null || ocean.sings()) {
            return false;
        }
        for (int i = 0; i < RIBS; i++) {
            if ((ocean.tufts >> i & 1) == 0) {
                ocean.tufts |= 1 << i;
                break;
            }
        }
        this.dataTracker.set(TUFTS, ocean.tufts);
        this.getWorld().playSound(null, player.getBlockPos(), DeepSounds.WHALE_PLANT, SoundCategory.NEUTRAL, 1.0F, 0.9F + Integer.bitCount(ocean.tufts) * 0.06F);
        if (ocean.sings()) {
            boolean first = !ocean.sang;
            ocean.sang = true;
            this.dataTracker.set(SINGS, true);
            this.next = 0;
            for (ServerPlayerEntity p : ((ServerWorld)this.getWorld()).getPlayers(p -> p.squaredDistanceTo(this) < 48 * 48)) {
                Diver diver = Diver.of(p);
                boolean new_ = diver.done(p, 2);
                if (new_ || first && p == player) {
                    p.getInventory().offerOrDrop(new ItemStack(DeepThings.SHELL));
                }
                Diver.log(p, "deep_whales");
            }
        }
        Ocean.dirty();
        return true;
    }

    @Override
    public boolean canHit() {
        return true;
    }

    @Override
    public boolean isPushedByFluids() {
        return false;
    }

    @Override
    public boolean shouldRender(double distance) {
        return distance < 200.0 * 200.0;
    }

    /** Where the ribs with a garden are: told from the middle, ahead being towards the head. */
    public Vec3d rib(int i) {
        double a = Math.toRadians(this.getYaw()), along = 4.5 - i * 2.1;
        return new Vec3d(this.getX() - Math.sin(a) * along, this.getY() + 5.4, this.getZ() + Math.cos(a) * along);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
    }

    @Override
    public Packet<ClientPlayPacketListener> createSpawnPacket() {
        return new EntitySpawnS2CPacket(this);
    }

    /** For the pictures. */
    public void show(int tufts, boolean sings) {
        this.dataTracker.set(TUFTS, tufts);
        this.dataTracker.set(SINGS, sings);
    }
}
