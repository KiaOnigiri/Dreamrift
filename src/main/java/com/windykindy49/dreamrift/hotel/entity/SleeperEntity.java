package com.windykindy49.dreamrift.hotel.entity;

import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.Stay;
import com.windykindy49.dreamrift.hotel.room.AsleepRoom;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/** You, asleep in a bed of the hotel, with a key in your hand. */
public class SleeperEntity extends Entity {
    private static final TrackedData<Optional<UUID>> OWNER = DataTracker.registerData(SleeperEntity.class, TrackedDataHandlerRegistry.OPTIONAL_UUID);
    private static final TrackedData<String> NAME = DataTracker.registerData(SleeperEntity.class, TrackedDataHandlerRegistry.STRING);
    private static final TrackedData<Boolean> KEY = DataTracker.registerData(SleeperEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Integer> STIRS = DataTracker.registerData(SleeperEntity.class, TrackedDataHandlerRegistry.INTEGER);

    /** For the eyes: when it last breathed out a Z. */
    public int lastZ;

    public SleeperEntity(EntityType<? extends SleeperEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(OWNER, Optional.empty());
        this.dataTracker.startTracking(NAME, "");
        this.dataTracker.startTracking(KEY, true);
        this.dataTracker.startTracking(STIRS, 0);
    }

    public void setOwner(UUID id, String name) {
        this.dataTracker.set(OWNER, Optional.of(id));
        this.dataTracker.set(NAME, name);
    }

    public UUID owner() {
        return this.dataTracker.get(OWNER).orElse(null);
    }

    public String ownerName() {
        return this.dataTracker.get(NAME);
    }

    public boolean hasKey() {
        return this.dataTracker.get(KEY);
    }

    public void setKey(boolean has) {
        this.dataTracker.set(KEY, has);
    }

    /** How near to waking: 0 sound asleep, 1 stirring, 2 awake, with open eyes. */
    public int stirs() {
        return this.dataTracker.get(STIRS);
    }

    public void setStirs(int how) {
        this.dataTracker.set(STIRS, how);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient() && this.stirs() == 0 && this.age % 70 == 0) {
            this.playSound(HotelSounds.SLEEPER_SNORES, 0.6F, 1.0F);
        }
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (player instanceof ServerPlayerEntity p && hand == Hand.MAIN_HAND) {
            Lodger l = Stay.lodger(p);
            Room r = l == null ? null : l.room;
            if (r != null && r.kind instanceof AsleepRoom room) {
                room.reach(l, this);
            }
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    @Override
    public boolean canHit() {
        return true;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return true;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound n) {
        if (n.containsUuid("Owner")) {
            this.setOwner(n.getUuid("Owner"), n.getString("OwnerName"));
        }
        this.setKey(n.getBoolean("Key"));
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound n) {
        if (this.owner() != null) {
            n.putUuid("Owner", this.owner());
        }
        n.putString("OwnerName", this.ownerName());
        n.putBoolean("Key", this.hasKey());
    }
}
