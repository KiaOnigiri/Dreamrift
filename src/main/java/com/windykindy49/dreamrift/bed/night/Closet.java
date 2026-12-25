package com.windykindy49.dreamrift.bed.night;

import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.entity.BedEntities;
import com.windykindy49.dreamrift.bed.entity.HamsterEntity;
import com.windykindy49.dreamrift.bed.room.Opened;
import com.windykindy49.dreamrift.bed.room.Room;
import com.windykindy49.dreamrift.bed.room.Wardrobe;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** The wardrobe, from the fifth night on: who scratches in it, and where they are once they have been won over. */
public final class Closet {
    private final NightRun run;
    private HamsterEntity hamster;

    Closet(NightRun run) {
        this.run = run;
    }

    public boolean open() {
        return (this.run.opened() & Opened.WARDROBE) != 0 && this.run.night() >= 5;
    }

    public HamsterEntity hamster() {
        return this.hamster;
    }

    void lay() {
        if (!this.open()) {
            return;
        }
        if (this.hamster != null) {
            this.hamster.discard();
        }
        NbtCompound told = this.run.record().getCompound("hamster");
        HamsterEntity h = new HamsterEntity(BedEntities.HAMSTER, this.run.world());
        h.from(told);
        Vec3d at;
        if (h.tame()) {
            // where it was left, if there is still room for it there; or else by the foot of the bed, where one comes in
            at = this.run.at(told.getDouble("x"), told.getDouble("y"), told.getDouble("z"));
            BlockPos p = BlockPos.ofFloored(at.x, at.y + 0.2, at.z);
            if (told.getDouble("x") < 1.0 || !this.run.world().getBlockState(p).getCollisionShape(this.run.world(), p).isEmpty() || !this.run.world().getBlockState(p.up()).getCollisionShape(this.run.world(), p.up()).isEmpty()) {
                at = this.run.at(Room.ENTRY[0] + 4.0, 0.0, Room.ENTRY[2] - 3.0);
            }
        } else {
            h.hides(this.run.count());
            int[] hole = Wardrobe.HIDES[Math.floorMod(this.run.count(), Wardrobe.HIDES.length)];
            at = this.run.at(hole[0] + 0.5, hole[1], hole[2] + 0.5);
        }
        float yaw = h.tame() ? told.getFloat("yaw") : 90.0F;
        h.refreshPositionAndAngles(at.x, at.y + 0.05, at.z, yaw, 0.0F);
        h.bodyYaw = h.headYaw = yaw;
        this.run.world().spawnEntity(h);
        this.run.keep(h);
        this.hamster = h;
    }

    /** It is one's own from now on: that is written down at once. */
    public void keeps(HamsterEntity h) {
        this.hamster = h;
        this.run.save();
    }

    void save(NbtCompound record) {
        if (this.hamster != null && !this.hamster.isRemoved() && this.hamster.isAlive()) {
            record.put("hamster", this.hamster.told());
        }
    }

    /** Whether a place, in the measure of the world, is in the wood behind the coats. */
    public static boolean wood(Vec3d where) {
        Vec3d p = Rooms.local(where);
        return p.x > Wardrobe.X0 - 1 && p.x < Wardrobe.X1 + 4 && p.z > Wardrobe.Z0 - 3 && p.z < Wardrobe.Z1 + 3 && p.y > 2.0 && p.y < Wardrobe.TOP + 3;
    }
}
