package com.windykindy49.dreamrift.hotel.entity;

import com.windykindy49.dreamrift.hotel.HotelItems;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** What one sees of oneself in the mirror, and what it does when one does not look: it goes about its own business. It is led by the room (Linen.Mirror); here it only walks, and holds a key. */
public class ReflectionEntity extends Entity {
    private static final TrackedData<Optional<UUID>> OWNER = DataTracker.registerData(ReflectionEntity.class, TrackedDataHandlerRegistry.OPTIONAL_UUID);
    private static final TrackedData<Boolean> KEY = DataTracker.registerData(ReflectionEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    /** Whether it does as it is done before it, or as it likes. */
    private static final TrackedData<Boolean> FOLLOWS = DataTracker.registerData(ReflectionEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    /** For the eyes: how its legs go. */
    public float stride, strideBefore, pace, paceBefore;

    public ReflectionEntity(EntityType<? extends ReflectionEntity> type, World world) {
        super(type, world);
        this.setStepHeight(0.6F);
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(OWNER, Optional.empty());
        this.dataTracker.startTracking(KEY, false);
        this.dataTracker.startTracking(FOLLOWS, false);
    }

    public UUID owner() {
        return this.dataTracker.get(OWNER).orElse(null);
    }

    public void setOwner(UUID id) {
        this.dataTracker.set(OWNER, Optional.ofNullable(id));
    }

    public ItemStack held() {
        return this.dataTracker.get(KEY) ? new ItemStack(HotelItems.KEY) : ItemStack.EMPTY;
    }

    public void setKey(boolean has) {
        this.dataTracker.set(KEY, has);
    }

    public boolean follows() {
        return this.dataTracker.get(FOLLOWS);
    }

    public void setFollows(boolean on) {
        this.dataTracker.set(FOLLOWS, on);
    }

    /** One step, as far as the furniture lets it. Returns how far it came. */
    public double step(Vec3d by, float yaw) {
        Vec3d before = this.getPos();
        this.move(MovementType.SELF, new Vec3d(by.x, -0.08, by.z));
        this.setYaw(yaw);
        double d = this.getPos().subtract(before).horizontalLength();
        if (d > 0.03 && this.age % 7 == 0) {
            this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(), HotelSounds.STEPS_ABOVE, SoundCategory.AMBIENT, 0.25F, 1.5F);
        }
        return d;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            double d = Math.sqrt(MathHelper.square(this.getX() - this.prevX) + MathHelper.square(this.getZ() - this.prevZ));
            this.paceBefore = this.pace;
            this.pace += ((float)Math.min(1.0, d * 4.0) - this.pace) * 0.4F;
            this.strideBefore = this.stride;
            this.stride += this.pace;
        }
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return true;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound n) {
        this.setOwner(n.containsUuid("Owner") ? n.getUuid("Owner") : null);
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound n) {
        if (this.owner() != null) {
            n.putUuid("Owner", this.owner());
        }
    }
}
