package com.windykindy49.dreamrift.hotel.room;

import com.windykindy49.dreamrift.hotel.Found;
import com.windykindy49.dreamrift.hotel.HotelEntities;
import com.windykindy49.dreamrift.hotel.HotelNet;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.RoomKind;
import com.windykindy49.dreamrift.hotel.Things;
import com.windykindy49.dreamrift.hotel.Tremble;
import com.windykindy49.dreamrift.hotel.entity.SleeperEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.Vec3d;

/**
 * You are asleep in the bed, and you hold the key. It has to be taken without waking you: on tiptoe, or in slippers. Every step that can be heard is
 * heard; at first the breathing stops for a moment, and that is the time to stand still.
 */
public class AsleepRoom extends RoomKind {
    /** What is made by a step at a walk, at a run, and by a leap, close by the bed; how fast it is forgotten; when one stirs, and when one wakes. */
    public static float WALK = 1.5F, RUN = 4.0F, LEAP = 14.0F, QUIETS = 0.45F;
    public static final float STIRS = 45.0F, WAKES = 100.0F;
    private SleeperEntity sleeper;
    private float noise;
    private int awake = -1;
    private int woken;

    @Override
    protected void built() {
        Room.Place b = this.room.spot("sleeper");
        this.sleeper = HotelEntities.SLEEPER.create(this.room.world());
        this.sleeper.refreshPositionAndAngles(b.pos().getX() + 0.5, b.pos().getY() + 0.5625, b.pos().getZ() + 0.5, b.facing().asRotation(), 0.0F);
        this.room.world().spawnEntity(this.sleeper);
        this.room.exit.locked = true;
    }

    @Override
    protected void entered(Lodger l, boolean first) {
        Quiet.sky(this.room, l);
        if (first || this.sleeper.owner() == null) {
            this.sleeper.setOwner(l.id, l.player().getGameProfile().getName());
        }
    }

    @Override
    protected void left(Lodger l) {
        if (l.player() != null && l.room != null && l.room.order > this.room.order) {
            Untrue.solved(l, "asleep");
        }
    }

    @Override
    protected void tick() {
        if (this.awake >= 0) {
            this.wakes();
            return;
        }
        float by = -QUIETS;
        for (Lodger l : this.room.here()) {
            ServerPlayerEntity p = l.player();
            double d = Math.sqrt(p.squaredDistanceTo(this.sleeper));
            if (d > 11.0 || p.isSpectator() || p.isCreative()) {
                continue;
            }
            float near = d < 4.5 ? 1.0F : d < 8.0 ? 0.55F : 0.25F;
            double h = l.step.horizontalLength();
            boolean soft = p.isSneaking() || Things.Worn.quiet(p);
            if (h > 0.02 && p.isOnGround() && !soft) {
                by += (p.isSprinting() ? RUN : WALK) * near;
            }
            if (l.step.y > 0.3 && !Things.Worn.quiet(p)) {
                by += LEAP * near;
            }
        }
        this.noise = Math.max(0.0F, this.noise + by);
        int stirs = this.noise >= STIRS ? 1 : 0;
        if (stirs != this.sleeper.stirs()) {
            this.sleeper.setStirs(stirs);
            if (stirs == 1) {
                this.sleeper.playSound(HotelSounds.SLEEPER_STIRS, 1.0F, 1.0F);
            }
        }
        if (this.noise >= WAKES) {
            this.awake = 0;
            this.woken++;
            this.sleeper.setStirs(2);
            this.sleeper.playSound(HotelSounds.WRONG, 1.2F, 0.7F);
            this.room.light(false);
        }
    }

    /** You open your eyes, and see yourself. */
    private void wakes() {
        this.awake++;
        if (this.awake == 26) {
            Vec3d back = Vec3d.ofBottomCenter(this.room.entrance());
            for (Lodger l : this.room.here()) {
                if (l.crossing()) {
                    continue;
                }
                ServerPlayerEntity p = l.player();
                Tremble.fright(l, 28.0F);
                l.stay.carry(l, this.room, back, 0.0F, HotelNet.DARK, () -> {
                    // the first time it costs the fright; after that one is hurt by it as by a bad waking
                    if (this.woken > 1 && p.getHealth() > 5.0F) {
                        p.damage(p.getDamageSources().magic(), 4.0F);
                    }
                });
            }
        }
        if (this.awake > 50) {
            this.awake = -1;
            this.noise = 0.0F;
            this.sleeper.setStirs(0);
            this.room.light(true);
            // the key is back in the hand, if it was taken and not used
            if (this.room.exit.locked) {
                this.sleeper.setKey(true);
                for (Lodger l : this.room.here()) {
                    for (int i = 0; i < l.player().getInventory().size(); i++) {
                        ItemStack s = l.player().getInventory().getStack(i);
                        if (s.isOf(com.windykindy49.dreamrift.hotel.HotelItems.KEY) && s.hasNbt() && s.getNbt().getString("Number").equals(this.room.exit.number)) {
                            l.player().getInventory().setStack(i, ItemStack.EMPTY);
                        }
                    }
                }
            }
        }
    }

    /** A hand is put out for the key. */
    public void reach(Lodger l, SleeperEntity s) {
        ServerPlayerEntity p = l.player();
        if (s != this.sleeper || this.awake >= 0 || !s.hasKey() || p.squaredDistanceTo(s) > 9.0) {
            return;
        }
        if (!p.isSneaking() && !Things.Worn.quiet(p)) {
            // snatched at, it jingles
            this.noise += 30.0F;
            this.room.sound(s.getPos(), HotelSounds.KEYS, SoundCategory.PLAYERS, 0.9F, 1.0F);
        }
        s.setKey(false);
        this.room.sound(s.getPos(), HotelSounds.KEYS, SoundCategory.PLAYERS, 0.35F, 1.2F);
        this.room.give(p, Found.mark(Things.Key.of(this.room.exit.number), this.room.stay));
    }

    /** How much has been heard so far. */
    public float noise() {
        return this.noise;
    }

    public SleeperEntity sleeper() {
        return this.sleeper;
    }
}
