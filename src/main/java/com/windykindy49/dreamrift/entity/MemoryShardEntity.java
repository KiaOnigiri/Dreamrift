package com.windykindy49.dreamrift.entity;

import com.windykindy49.dreamrift.core.PlayerDreams;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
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
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/**
 * A shard of memory lying in a player's dream: where their bed is, where they died last, what lies in one of their chests, whom they
 * have killed. It shines and rings softly and can be seen from far. Its owner only looks at it; a guest may carry it off.
 */
public class MemoryShardEntity extends Entity {
    private static final TrackedData<String> KIND = DataTracker.registerData(MemoryShardEntity.class, TrackedDataHandlerRegistry.STRING);
    private NbtCompound data = new NbtCompound();

    public MemoryShardEntity(EntityType<? extends MemoryShardEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(KIND, PlayerDreams.BED);
    }

    public void setup(NbtCompound data) {
        this.data = data.copy();
        this.dataTracker.set(KIND, data.getString("Kind"));
    }

    public NbtCompound getData() {
        return this.data;
    }

    public String getKind() {
        return this.dataTracker.get(KIND);
    }

    @Override
    public void tick() {
        super.tick();
        World world = this.getWorld();
        if (world.isClient()) {
            if ((this.age + this.getId()) % 5 == 0) {
                world.addParticle(ModParticles.DREAM_DUST, this.getX() + (this.random.nextDouble() - 0.5) * 0.6, this.getY() + 0.2 + this.random.nextDouble() * 0.6,
                    this.getZ() + (this.random.nextDouble() - 0.5) * 0.6, 0.0, 0.01, 0.0);
            }
            if ((this.age + this.getId() * 17) % 70 == 0) {
                world.playSound(this.getX(), this.getY(), this.getZ(), ModSounds.SHARD_RING, SoundCategory.AMBIENT, 0.5F, 0.9F + this.random.nextFloat() * 0.3F, false);
            }
        }
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (!this.getWorld().isClient() && hand == Hand.MAIN_HAND) {
            PlayerDreams.touch((ServerPlayerEntity)player, this);
        }
        return ActionResult.success(this.getWorld().isClient());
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
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        this.setup(nbt.getCompound("Memory"));
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        // (a copy: what is written of a chunk is written by another thread, later)
        nbt.put("Memory", this.data.copy());
    }

    @Override
    public Packet<ClientPlayPacketListener> createSpawnPacket() {
        return new EntitySpawnS2CPacket(this);
    }
}
