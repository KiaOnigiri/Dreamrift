package com.windykindy49.dreamrift.hotel.entity;

import com.windykindy49.dreamrift.hotel.HotelBlocks;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.Tremble;
import com.windykindy49.dreamrift.hotel.block.Upper;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Somebody who walks behind the sheets. One sees the shadow on the linen, and a pair of shoes under the hem; whoever looks behind the sheet finds nobody. It is drawn on the cloth itself, on the
 * side of the one who looks (client: UpperRenderers).
 */
public class ShadeEntity extends Entity {
    /** Whose shadow it is: a guest in a hat, a lady, somebody with a very long back. */
    private static final TrackedData<Integer> WHO = DataTracker.registerData(ShadeEntity.class, TrackedDataHandlerRegistry.INTEGER);
    /** Whether it has stopped, and turned its head. */
    private static final TrackedData<Boolean> STANDS = DataTracker.registerData(ShadeEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private Room room;
    private Vec3d from = Vec3d.ZERO, to = Vec3d.ZERO;
    private int waits;
    private double gone;
    /** For the eyes: how it comes and goes, and how far its legs are. */
    public float shown, shownBefore, stride, strideBefore;

    public ShadeEntity(EntityType<? extends ShadeEntity> type, World world) {
        super(type, world);
        this.noClip = true;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(WHO, 0);
        this.dataTracker.startTracking(STANDS, false);
    }

    public int who() {
        return this.dataTracker.get(WHO);
    }

    public boolean stands() {
        return this.dataTracker.get(STANDS);
    }

    public ShadeEntity walk(Room room, Vec3d from, Vec3d to, int who) {
        this.room = room;
        this.from = from;
        this.to = to;
        this.dataTracker.set(WHO, who);
        Vec3d d = to.subtract(from);
        this.refreshPositionAndAngles(from.x, from.y, from.z, (float)(MathHelper.atan2(d.z, d.x) * 180.0 / Math.PI) - 90.0F, 0.0F);
        return this;
    }

    /** Whether nothing but air is between somebody's eyes and it. */
    private boolean bare(ServerPlayerEntity p) {
        Vec3d a = p.getEyePos(), b = this.getPos().add(0.0, 1.3, 0.0);
        double l = a.distanceTo(b);
        if (l > 24.0) {
            return false;
        }
        for (double t = 0.0; t < l; t += 0.2) {
            BlockState st = this.getWorld().getBlockState(BlockPos.ofFloored(a.lerp(b, t / l)));
            if (st.isOf(HotelBlocks.SHEET) && !st.get(Upper.Sheet.PARTED) || st.isOpaque() && st.isOpaqueFullCube(this.getWorld(), BlockPos.ORIGIN)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            this.shownBefore = this.shown;
            this.shown = Math.min(1.0F, this.shown + 0.06F);
            this.strideBefore = this.stride;
            this.stride += (float)Math.sqrt(this.squaredDistanceTo(this.prevX, this.prevY, this.prevZ)) * 2.6F;
            return;
        }
        if (this.room == null || this.room.closed()) {
            this.discard();
            return;
        }
        for (Lodger l : this.room.here()) {
            ServerPlayerEntity p = l.player();
            if (!p.isSpectator() && (p.squaredDistanceTo(this) < 1.7 || this.bare(p))) {
                // nobody is there, and has not been
                this.room.sound(this.getPos().add(0.0, 1.0, 0.0), HotelSounds.SHEET, SoundCategory.AMBIENT, 0.5F, 0.8F);
                Tremble.fright(l, 6.0F);
                this.discard();
                return;
            }
        }
        if (this.waits > 0) {
            if (--this.waits == 0) {
                this.dataTracker.set(STANDS, false);
            }
            return;
        }
        double length = Math.max(0.1, this.from.distanceTo(this.to));
        this.gone += 0.062;
        if (this.gone >= length) {
            this.discard();
            return;
        }
        Vec3d at = this.from.lerp(this.to, this.gone / length);
        this.setPosition(at.x, at.y, at.z);
        if (this.age % 10 == 0) {
            this.room.sound(at, HotelSounds.MATRON_STEPS, SoundCategory.AMBIENT, 0.22F, 1.3F);
        }
        // halfway it stops, as if it had heard somebody
        if (Math.abs(this.gone - length * 0.55) < 0.032 && this.random.nextInt(3) != 0) {
            this.waits = 30 + this.random.nextInt(30);
            this.dataTracker.set(STANDS, true);
        }
    }

    @Override
    public Box getVisibilityBoundingBox() {
        return super.getVisibilityBoundingBox().expand(3.0, 2.5, 3.0);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound n) {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound n) {
    }
}
