package com.windykindy49.dreamrift.hotel.room;

import com.windykindy49.dreamrift.hotel.HotelEntities;
import com.windykindy49.dreamrift.hotel.HotelNet;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.RoomKind;
import com.windykindy49.dreamrift.hotel.Tremble;
import com.windykindy49.dreamrift.hotel.entity.DancerEntity;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.Vec3d;

/**
 * Shadows waltz to a musical box. While it plays one is one more couple on the floor. When it stops everybody stands, and whoever takes a step is the only
 * one who does. It never stops without running down first.
 */
public class PartyRoom extends RoomKind {
    /** The three turns the box plays: how long each lasts, in ticks, the running down at its end included. */
    private static final int[] LONG = {150, 104, 72};
    /** How long the silence lasts at least and at most, and how long after the last note one may still put the foot down. */
    public static int SILENCE = 46, SILENCE_MORE = 34, GRACE = 9;
    private final List<DancerEntity> couples = new ArrayList<>();
    private final Map<UUID, DancerEntity> after = new HashMap<>();
    private boolean plays;
    private int left = 30;
    private int silent;

    @Override
    protected boolean visited() {
        return false;
    }

    @Override
    protected void built() {
        int i = 0;
        for (Room.Place c : this.room.spots("dance")) {
            String[] a = c.arg().split(",");
            double wide = Double.parseDouble(a[0]), deep = Double.parseDouble(a[1]);
            int n = Integer.parseInt(a[2]);
            for (int k = 0; k < n; k++) {
                DancerEntity d = this.room.spawn(HotelEntities.DANCER, c.floor(), 0.0F);
                d.dance(c.floor(), wide, deep, k * Math.PI * 2.0 / n, (i % 2 == 0 ? 1 : -1) * 0.03, i * 5 + k);
                d.music(false);
                this.couples.add(d);
            }
            i++;
        }
    }

    @Override
    protected void entered(Lodger l, boolean first) {
        HotelNet.sky(l.player(), HotelNet.MOON);
    }

    @Override
    protected void left(Lodger l) {
        this.after.remove(l.id);
        if (l.player() != null && l.room != null && l.room.order > this.room.order) {
            Untrue.solved(l, "party");
        }
    }

    public boolean plays() {
        return this.plays;
    }

    private void music(boolean on) {
        this.plays = on;
        for (DancerEntity d : this.couples) {
            d.music(on);
        }
        Room.Place box = this.room.spot("music");
        Vec3d at = box == null ? this.room.space().getCenter() : box.pos().toCenterPos();
        if (on) {
            int k = this.room.random.nextInt(3);
            SoundEvent s = k == 0 ? HotelSounds.WALTZ_LONG : k == 1 ? HotelSounds.WALTZ_SHORT : HotelSounds.WALTZ_FALSE;
            this.left = LONG[k];
            this.room.sound(at, s, SoundCategory.RECORDS, 1.8F, 1.0F);
        } else {
            this.left = SILENCE + this.room.random.nextInt(SILENCE_MORE);
            this.silent = 0;
            this.room.sound(at, HotelSounds.DANCERS_TURN, SoundCategory.HOSTILE, 0.8F, 1.0F);
        }
    }

    @Override
    protected void tick() {
        if (--this.left <= 0) {
            this.music(!this.plays);
            if (this.plays) {
                this.after.clear();
            }
        }
        if (this.plays) {
            return;
        }
        this.silent++;
        for (Lodger l : this.room.here()) {
            ServerPlayerEntity p = l.player();
            if (l.crossing() || p.isCreative() || p.isSpectator()) {
                continue;
            }
            DancerEntity by = this.after.get(l.id);
            if (by == null) {
                // only the floor of the ballroom is theirs: at the walls by the doors one may do as one likes
                boolean moved = l.step.horizontalLength() > 0.05 || l.step.y > 0.15;
                if (this.silent > GRACE && moved && this.floor(p)) {
                    DancerEntity near = null;
                    for (DancerEntity d : this.couples) {
                        if (!this.after.containsValue(d) && (near == null || d.squaredDistanceTo(p) < near.squaredDistanceTo(p))) {
                            near = d;
                        }
                    }
                    if (near != null) {
                        this.after.put(l.id, near);
                        near.looksAt(p);
                        near.playSound(HotelSounds.DANCERS_TURN, 1.2F, 0.8F);
                        Tremble.fright(l, 14.0F);
                        this.left = Math.max(this.left, 60);
                    }
                }
            } else {
                by.glide(p.getPos(), 0.31);
                if (by.squaredDistanceTo(p) < 1.3) {
                    this.after.remove(l.id);
                    by.music(false);
                    if (p.getHealth() > 4.0F) {
                        p.damage(p.getDamageSources().magic(), 3.0F);
                    }
                    Tremble.fright(l, 16.0F);
                    p.playSound(HotelSounds.WRONG, SoundCategory.HOSTILE, 0.9F, 1.0F);
                    // led off the floor by the elbow
                    l.stay.carry(l, this.room, Vec3d.ofBottomCenter(this.room.entrance()), 0.0F, HotelNet.DARK, null);
                }
            }
        }
    }

    private boolean floor(ServerPlayerEntity p) {
        Room.Place a = this.room.spot("floor_from"), b = this.room.spot("floor_to");
        return a == null || b == null || p.getZ() > Math.min(a.pos().getZ(), b.pos().getZ()) && p.getZ() < Math.max(a.pos().getZ(), b.pos().getZ()) + 1.0;
    }

    /** For checks: the box stops now, or begins. */
    public void force(boolean play) {
        if (this.plays != play) {
            this.left = 1;
        }
    }
}
