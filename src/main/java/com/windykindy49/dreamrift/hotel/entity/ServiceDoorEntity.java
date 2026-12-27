package com.windykindy49.dreamrift.hotel.entity;

import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.waking.ServiceDoor;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/**
 * A door of the house that stands somewhere else for a moment: the staff's own, that a black card calls into any dream; or the one that shuts behind somebody who has been given another's number, and
 * opens again to let them out. It is no block and stands in nobody's way.
 */
public class ServiceDoorEntity extends Entity {
    private static final TrackedData<Boolean> OPEN = DataTracker.registerData(ServiceDoorEntity.class, TrackedDataHandlerRegistry.BOOLEAN), GOING = DataTracker.registerData(ServiceDoorEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<String> NUMBER = DataTracker.registerData(ServiceDoorEntity.class, TrackedDataHandlerRegistry.STRING);
    private UUID owner;
    private int asked = -1, lasts = 400, going;
    /** For the eyes: how far it has swung, and how much of it is there. */
    public float swung, swungBefore, there, thereBefore;

    public ServiceDoorEntity(EntityType<? extends ServiceDoorEntity> type, World world) {
        super(type, world);
        this.noClip = true;
        this.setNoGravity(true);
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(OPEN, false);
        this.dataTracker.startTracking(GOING, false);
        this.dataTracker.startTracking(NUMBER, "");
    }

    /** The door of the staff, for one dreamer. */
    public ServiceDoorEntity called(UUID owner) {
        this.owner = owner;
        return this;
    }

    /** A door that only shows that somebody has gone in, or comes out: it stands open, or shuts, and is gone. */
    public ServiceDoorEntity shown(String number, boolean open, int ticks) {
        this.dataTracker.set(NUMBER, number);
        this.dataTracker.set(OPEN, open);
        this.lasts = ticks;
        return this;
    }

    public String number() {
        return this.dataTracker.get(NUMBER);
    }

    public void swing(boolean open) {
        if (this.dataTracker.get(OPEN) != open) {
            this.dataTracker.set(OPEN, open);
            this.getWorld().playSound(null, this.getX(), this.getY() + 1.0, this.getZ(), open ? HotelSounds.DOOR_OPENS : HotelSounds.DOOR_CLOSES, SoundCategory.BLOCKS, 0.9F, 1.0F);
        }
    }

    public boolean isOpen() {
        return this.dataTracker.get(OPEN);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            this.swungBefore = this.swung;
            this.thereBefore = this.there;
            this.swung += ((this.isOpen() ? 1.0F : 0.0F) - this.swung) * 0.3F;
            this.there = Math.max(0.0F, Math.min(1.0F, this.there + (this.dataTracker.get(GOING) ? -0.12F : 0.12F)));
            return;
        }
        if (this.dataTracker.get(GOING)) {
            if (++this.going > 10) {
                this.discard();
            }
            return;
        }
        if (this.owner == null) {
            // one that is only shown shuts in the middle of its time
            if (this.age == this.lasts / 2) {
                this.swing(false);
            }
        } else {
            ServerPlayerEntity p = this.getServer().getPlayerManager().getPlayer(this.owner);
            if (p == null || p.getWorld() != this.getWorld() || p.squaredDistanceTo(this) > 400.0) {
                this.lasts = Math.min(this.lasts, this.age);
            } else if (this.asked >= 0) {
                this.asked++;
                if (!this.isOpen() && ServiceDoor.ready(p)) {
                    this.swing(true);
                } else if (this.isOpen() && p.squaredDistanceTo(this.getX(), p.getY(), this.getZ()) < 1.1) {
                    this.lasts = this.age;
                    ServiceDoor.through(p);
                }
            }
        }
        if (this.age >= this.lasts) {
            this.dataTracker.set(GOING, true);
        }
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND || this.owner == null) {
            return ActionResult.PASS;
        }
        if (!this.getWorld().isClient() && player.getUuid().equals(this.owner) && this.asked < 0) {
            this.asked = 0;
            this.lasts = this.age + 400;
            this.getWorld().playSound(null, this.getX(), this.getY() + 1.0, this.getZ(), HotelSounds.KEY_TURNS, SoundCategory.BLOCKS, 0.9F, 1.0F);
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    @Override
    public boolean canHit() {
        return this.age > 6 && !this.dataTracker.get(GOING);
    }

    @Override
    public boolean shouldSave() {
        return false;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound n) {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound n) {
    }
}
