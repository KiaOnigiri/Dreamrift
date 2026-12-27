package com.windykindy49.dreamrift.bed.entity;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.other.Elsewhere;
import com.windykindy49.dreamrift.bed.room.Dread;
import com.windykindy49.dreamrift.bed.room.Theme;
import java.util.Optional;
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
 * A door in the back of the wardrobe, where the wood of coats ends. One leads to another child, and a drawing out of its room is pinned to it. The others are drawn on the boards with chalk, each with a
 * face: behind them somebody one knows is asleep just now. They open when one knocks.
 */
public class WayEntity extends Entity {
    /** Where it leads: to another child, to a friend, home. */
    public static final int CHILD = 0, FRIEND = 1, HOME = 2;
    private static final TrackedData<Byte> KIND = DataTracker.registerData(WayEntity.class, TrackedDataHandlerRegistry.BYTE), PICTURE = DataTracker.registerData(WayEntity.class, TrackedDataHandlerRegistry.BYTE);
    private static final TrackedData<Boolean> WAITS = DataTracker.registerData(WayEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Boolean> OPEN = DataTracker.registerData(WayEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Optional<UUID>> WHO = DataTracker.registerData(WayEntity.class, TrackedDataHandlerRegistry.OPTIONAL_UUID);
    private static final TrackedData<String> NAME = DataTracker.registerData(WayEntity.class, TrackedDataHandlerRegistry.STRING);
    /** To whose room, by its plot. */
    public int plot;
    private int shuts;
    public float turn, turnWas;

    public WayEntity(EntityType<? extends WayEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
    }

    public void child(int plot, Theme theme, Dread dread) {
        this.plot = plot;
        this.dataTracker.set(KIND, (byte)CHILD);
        this.dataTracker.set(PICTURE, (byte)theme.ordinal());
    }

    public void friend(int plot, UUID who, String name, boolean home) {
        this.plot = plot;
        this.dataTracker.set(KIND, (byte)(home ? HOME : FRIEND));
        this.dataTracker.set(WHO, Optional.of(who));
        this.dataTracker.set(NAME, name);
    }

    public int kind() {
        return this.dataTracker.get(KIND);
    }

    public Theme theme() {
        return Theme.of(this.dataTracker.get(PICTURE));
    }

    /** Whether somebody is behind it tonight: when it has been seen to, the drawing is gone from it. */
    public boolean waits() {
        return this.dataTracker.get(WAITS);
    }

    public void waits(boolean on) {
        if (this.waits() != on) {
            this.dataTracker.set(WAITS, on);
        }
    }

    public UUID who() {
        return this.dataTracker.get(WHO).orElse(null);
    }

    public String name() {
        return this.dataTracker.get(NAME);
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(KIND, (byte)0);
        this.dataTracker.startTracking(PICTURE, (byte)0);
        this.dataTracker.startTracking(OPEN, false);
        this.dataTracker.startTracking(WAITS, true);
        this.dataTracker.startTracking(WHO, Optional.empty());
        this.dataTracker.startTracking(NAME, "");
    }

    @Override
    public boolean canHit() {
        return !this.isRemoved();
    }

    /** It is flat: as wide as a door, and no thicker. */
    @Override
    protected net.minecraft.util.math.Box calculateBoundingBox() {
        double half = this.dataTracker != null && this.kind() == CHILD ? 6.0 : 4.0, high = half > 5.0 ? 16.0 : 13.0;
        return new net.minecraft.util.math.Box(this.getX() - 0.5, this.getY(), this.getZ() - half, this.getX() + 0.05, this.getY() + high, this.getZ() + half);
    }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (KIND.equals(data)) {
            this.setBoundingBox(this.calculateBoundingBox());
        }
    }

    @Override
    public net.minecraft.util.math.Box getVisibilityBoundingBox() {
        return this.getBoundingBox().expand(8.0);
    }

    @Override
    public void tick() {
        super.tick();
        this.turnWas = this.turn;
        this.turn += ((this.dataTracker.get(OPEN) ? 1.0F : 0.0F) - this.turn) * 0.22F;
        if (!this.getWorld().isClient()) {
            if (this.shuts > 0 && --this.shuts == 0) {
                this.dataTracker.set(OPEN, false);
            }
            if (this.kind() == CHILD && this.age % 10 == 0 && this.getWorld().getClosestPlayer(this, 40.0) != null) {
                // (somebody is on the way here: it is got ready behind)
                Elsewhere.nears(this.getWorld().getServer(), this.plot);
            }
        }
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (hand == Hand.OFF_HAND) {
            return ActionResult.PASS;
        }
        if (player instanceof ServerPlayerEntity sp && this.shuts == 0) {
            if (this.kind() == CHILD ? Elsewhere.goes(sp, this.plot) : Elsewhere.goesTo(sp, this.plot)) {
                this.dataTracker.set(OPEN, true);
                this.shuts = 40;
                this.getWorld().playSound(null, this.getX(), this.getY() + 2.0, this.getZ(), BedSounds.LITTLE_DOOR, SoundCategory.BLOCKS, 1.0F, 1.0F);
            } else {
                this.shuts = 12;
                this.getWorld().playSound(null, this.getX(), this.getY() + 2.0, this.getZ(), BedSounds.KNOCK, SoundCategory.BLOCKS, 1.0F, 1.0F);
            }
        }
        return ActionResult.success(this.getWorld().isClient());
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
}
