package com.windykindy49.dreamrift.entity;

import com.windykindy49.dreamrift.core.SleepManager;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;

/**
 * A mark drawn with the dreamer's chalk on a stream or an island: an arrow of light lying on the ground. It is seen by the one who drew
 * it and by those who share dreams with them, and by no one else: the world simply does not tell others it is there.
 */
public class ChalkMarkEntity extends Entity {
    private static final TrackedData<Optional<UUID>> OWNER = DataTracker.registerData(ChalkMarkEntity.class, TrackedDataHandlerRegistry.OPTIONAL_UUID);
    /** A mark may be a note: words written in a ruin of a forgotten dream, with the name of who wrote them. A note is for all to read and does not fade. */
    private static final TrackedData<String> NOTE = DataTracker.registerData(ChalkMarkEntity.class, TrackedDataHandlerRegistry.STRING);
    private static final TrackedData<String> AUTHOR = DataTracker.registerData(ChalkMarkEntity.class, TrackedDataHandlerRegistry.STRING);
    /** A mark lasts a day and a night of the waking world. */
    public static final int LASTS = 24000;

    public ChalkMarkEntity(EntityType<? extends ChalkMarkEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
        this.noClip = true;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(OWNER, Optional.empty());
        this.dataTracker.startTracking(NOTE, "");
        this.dataTracker.startTracking(AUTHOR, "");
    }

    public void setOwner(UUID owner) {
        this.dataTracker.set(OWNER, Optional.ofNullable(owner));
    }

    public void setNote(String author, String text) {
        this.dataTracker.set(AUTHOR, author);
        this.dataTracker.set(NOTE, text);
    }

    public boolean isNote() {
        return !this.dataTracker.get(NOTE).isEmpty();
    }

    public String getNote() {
        return this.dataTracker.get(NOTE);
    }

    public String getAuthor() {
        return this.dataTracker.get(AUTHOR);
    }

    public UUID getOwner() {
        return this.dataTracker.get(OWNER).orElse(null);
    }

    /** Only its maker and the maker's companions are told of it at all. */
    @Override
    public boolean canBeSpectated(ServerPlayerEntity spectator) {
        UUID owner = this.getOwner();
        if (owner == null || owner.equals(spectator.getUuid()) || this.isNote()) {
            return true;
        }
        ServerPlayerEntity maker = spectator.getServer().getPlayerManager().getPlayer(owner);
        return maker != null && (SleepManager.agreed(maker, spectator) || SleepManager.agreed(spectator, maker) || SleepManager.allies(maker, spectator)
            || com.windykindy49.dreamrift.core.PlayerDreams.hasKey(spectator, owner));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient() && this.age > LASTS && !this.isNote()) {
            this.discard();
        }
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        return false;
    }

    /** A note can be looked at, to be read. */
    @Override
    public boolean canHit() {
        return this.isNote();
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        this.setOwner(nbt.containsUuid("Owner") ? nbt.getUuid("Owner") : null);
        this.age = nbt.getInt("Age");
        this.setNote(nbt.getString("Author"), nbt.getString("Note"));
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        if (this.getOwner() != null) {
            nbt.putUuid("Owner", this.getOwner());
        }
        nbt.putInt("Age", this.age);
        if (this.isNote()) {
            nbt.putString("Author", this.getAuthor());
            nbt.putString("Note", this.getNote());
        }
    }

    @Override
    public Packet<ClientPlayPacketListener> createSpawnPacket() {
        return new EntitySpawnS2CPacket(this);
    }
}
