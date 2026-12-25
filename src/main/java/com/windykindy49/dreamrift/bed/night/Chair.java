package com.windykindy49.dreamrift.bed.night;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.entity.BedEntities;
import com.windykindy49.dreamrift.bed.entity.FoundEntity;
import com.windykindy49.dreamrift.bed.entity.SitterEntity;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.room.Opened;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

/** The chair, from the sixth night on: which of the things on it have been taken away, and where they are when the light goes out. */
public final class Chair {
    private final NightRun run;
    private SitterEntity sitter;

    Chair(NightRun run) {
        this.run = run;
    }

    public boolean open() {
        return (this.run.opened() & Opened.CHAIR) != 0 && this.run.night() >= 6;
    }

    public SitterEntity sitter() {
        return this.sitter;
    }

    /** What of a garment is known tonight, in bits: where it is not on him, whether it lies in a basket, whether its pockets have been turned out. */
    private int known(String what) {
        NbtCompound r = this.run.record();
        return r.getInt("wear_night") == this.run.count() ? r.getInt("wear_" + what) : 0;
    }

    private void know(String what, int bit) {
        NbtCompound r = this.run.record();
        if (r.getInt("wear_night") != this.run.count()) {
            r.putInt("wear_night", this.run.count());
            r.putInt("wear_off", 0);
            r.putInt("wear_put", 0);
            r.putInt("wear_turned", 0);
        }
        r.putInt("wear_" + what, r.getInt("wear_" + what) | bit);
    }

    void lay(boolean down) {
        if (!this.open() || down) {
            return;
        }
        SitterEntity s = new SitterEntity(BedEntities.SITTER, this.run.world());
        Vec3d at = this.run.at(SitterEntity.SEAT[0], SitterEntity.SEAT[1], SitterEntity.SEAT[2]);
        s.refreshPositionAndAngles(at.x, at.y, at.z, 180.0F, 0.0F);
        s.bodyYaw = s.headYaw = 180.0F;
        s.wakes = NightRun.DARKNESS / 6;
        s.wear(SitterEntity.ALL & ~this.known("off"));
        this.sitter = s;
    }

    /** Off him. {@code torn}: it does not go back. */
    public void took(SitterEntity.Wear what, boolean torn) {
        this.know("off", what.bit);
        if (torn) {
            this.know("put", what.bit);
        }
    }

    /** Whether there is still something in the pockets of this one. */
    public boolean pocket(SitterEntity.Wear what) {
        boolean full = (this.known("turned") & what.bit) == 0;
        this.know("turned", what.bit);
        return full;
    }

    /** It has been put into a basket, and stays there. */
    public boolean put(SitterEntity.Wear what) {
        if (!this.open() || (this.known("put") & what.bit) != 0) {
            return false;
        }
        this.know("off", what.bit);
        this.know("put", what.bit);
        com.windykindy49.dreamrift.bed.entity.CaptainEntity.did(this.run, com.windykindy49.dreamrift.bed.entity.CaptainEntity.Order.BASKET);
        return true;
    }

    public int put() {
        return this.known("put");
    }

    /** It has grown dark, and he gets up. Whatever of his has been taken off him and is not in a basket goes back to him, wherever it is. Gives what he has then. */
    public int back(SitterEntity s) {
        int back = this.known("off") & ~this.known("put");
        boolean any = false;
        for (SitterEntity.Wear w : SitterEntity.Wear.values()) {
            if ((back & w.bit) == 0) {
                continue;
            }
            any = true;
            for (ServerPlayerEntity p : this.run.players()) {
                if (drops(p.getInventory(), w)) {
                    this.run.world().playSound(null, p.getX(), p.getBodyY(0.5), p.getZ(), BedSounds.CLOTH, SoundCategory.HOSTILE, 1.0F, 0.7F);
                    // it is off, over the floor, to where it came from
                    Vec3d way = s.getPos().add(0.0, 1.0, 0.0).subtract(p.getPos()).normalize();
                    for (int k = 1; k < 14; k++) {
                        double y = k < 4 ? p.getBodyY(0.4) : p.getY() + 0.2;
                        this.run.world().spawnParticles(new net.minecraft.particle.ItemStackParticleEffect(net.minecraft.particle.ParticleTypes.ITEM, new ItemStack(BedItems.WEAR[w.ordinal()])), p.getX() + way.x * k * 0.7, y, p.getZ() + way.z * k * 0.7, 3, 0.15, 0.1, 0.15, 0.02);
                    }
                }
                p.currentScreenHandler.sendContentUpdates();
            }
            if (this.run.closet.hamster() != null) {
                drops(this.run.closet.hamster().cheeks(), w);
            }
            for (net.minecraft.entity.Entity e : this.run.world().iterateEntities()) {
                if (e instanceof FoundEntity f && f.stack().isOf(BedItems.WEAR[w.ordinal()]) || e instanceof net.minecraft.entity.ItemEntity i && i.getStack().isOf(BedItems.WEAR[w.ordinal()])) {
                    e.discard();
                }
            }
        }
        if (any) {
            this.run.record().putInt("wear_off", this.known("put"));
        }
        return SitterEntity.ALL & ~this.known("put");
    }

    private static boolean drops(Inventory in, SitterEntity.Wear w) {
        boolean had = false;
        for (int i = 0; i < in.size(); i++) {
            if (in.getStack(i).isOf(BedItems.WEAR[w.ordinal()])) {
                in.setStack(i, ItemStack.EMPTY);
                had = true;
            }
        }
        return had;
    }
}
