package com.windykindy49.dreamrift.bed.entity;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.block.BedThings;
import com.windykindy49.dreamrift.bed.other.Stickers;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** A sticker on something: on whatever side of it, wherever on that side one put it, and never quite straight. It stays for as long as there is anything under it. */
public class StickerEntity extends Entity {
    private static final TrackedData<Byte> WHICH = DataTracker.registerData(StickerEntity.class, TrackedDataHandlerRegistry.BYTE), SIDE = DataTracker.registerData(StickerEntity.class, TrackedDataHandlerRegistry.BYTE);
    private static final TrackedData<Float> ROLL = DataTracker.registerData(StickerEntity.class, TrackedDataHandlerRegistry.FLOAT);
    public static final double WIDE = 0.5;
    private BlockPos on = BlockPos.ORIGIN;

    public StickerEntity(EntityType<? extends StickerEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
    }

    public void stick(int which, BlockPos on, Direction side, Vec3d at, float roll, float yaw) {
        this.on = on;
        this.dataTracker.set(WHICH, (byte)which);
        this.dataTracker.set(SIDE, (byte)side.getId());
        // on a floor or a ceiling it lies as the one who put it there stood
        this.dataTracker.set(ROLL, side.getAxis().isVertical() ? roll + yaw : roll);
        double off = 0.006 + (this.getId() & 7) * 0.0009;
        this.setPosition(at.x + side.getOffsetX() * off, at.y + side.getOffsetY() * off, at.z + side.getOffsetZ() * off);
        this.setBoundingBox(this.calculateBoundingBox());
    }

    public int which() {
        return this.dataTracker.get(WHICH);
    }

    public Direction side() {
        return Direction.byId(this.dataTracker.get(SIDE));
    }

    public float roll() {
        return this.dataTracker.get(ROLL);
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(WHICH, (byte)0);
        this.dataTracker.startTracking(SIDE, (byte)Direction.UP.getId());
        this.dataTracker.startTracking(ROLL, 0.0F);
    }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (SIDE.equals(data)) {
            this.setBoundingBox(this.calculateBoundingBox());
        }
    }

    @Override
    protected Box calculateBoundingBox() {
        Direction s = this.dataTracker == null ? Direction.UP : this.side();
        double h = WIDE * 0.5, x = s.getAxis() == Direction.Axis.X ? 0.03 : h, y = s.getAxis() == Direction.Axis.Y ? 0.03 : h, z = s.getAxis() == Direction.Axis.Z ? 0.03 : h;
        return new Box(this.getX() - x, this.getY() - y, this.getZ() - z, this.getX() + x, this.getY() + y, this.getZ() + z);
    }

    @Override
    public void tick() {
        if (!this.getWorld().isClient() && this.age % 40 == 13 && this.getWorld().getBlockState(this.on).getOutlineShape(this.getWorld(), this.on).isEmpty()) {
            this.dropStack(Stickers.stack(this.which()));
            this.discard();
        }
    }

    private boolean off(PlayerEntity by) {
        if (this.isRemoved()) {
            return false;
        }
        if (!com.windykindy49.dreamrift.bed.Rooms.is(this.getWorld()) && !this.getWorld().canPlayerModifyAt(by, this.on)) {
            return false;
        }
        this.discard();
        if (!by.getAbilities().creativeMode) {
            BedThings.give(by, Stickers.stack(this.which()));
        }
        this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(), BedSounds.STICKER_OFF, SoundCategory.PLAYERS, 0.8F, 1.0F);
        return true;
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        // (with a thing in hand one means what is under it)
        if (hand == Hand.OFF_HAND || !player.getStackInHand(hand).isEmpty() || !player.isSneaking()) {
            return ActionResult.PASS;
        }
        return this.getWorld().isClient() ? ActionResult.SUCCESS : this.off(player) ? ActionResult.CONSUME : ActionResult.PASS;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        return !this.getWorld().isClient() && source.getAttacker() instanceof PlayerEntity p && this.off(p);
    }

    @Override
    public boolean handleAttack(Entity attacker) {
        return attacker instanceof PlayerEntity p && this.damage(this.getDamageSources().playerAttack(p), 1.0F);
    }

    /** It is in nobody's way: a chest with one on it opens as it did, and what flies goes by. For whoever crouches it is there. */
    @Override
    public boolean canHit() {
        if (this.isRemoved() || !this.getWorld().isClient()) {
            return false;
        }
        for (PlayerEntity p : this.getWorld().getPlayers()) {
            if (p.isMainPlayer() && p.isSneaking()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean canAvoidTraps() {
        return true;
    }

    @Override
    public ItemStack getPickBlockStack() {
        return Stickers.stack(this.which());
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        this.on = BlockPos.fromLong(nbt.getLong("on"));
        this.dataTracker.set(WHICH, nbt.getByte("which"));
        this.dataTracker.set(SIDE, nbt.getByte("side"));
        this.dataTracker.set(ROLL, nbt.getFloat("roll"));
        this.setBoundingBox(this.calculateBoundingBox());
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.putLong("on", this.on.asLong());
        nbt.putByte("which", (byte)this.which());
        nbt.putByte("side", (byte)this.side().getId());
        nbt.putFloat("roll", this.roll());
    }
}
