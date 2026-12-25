package com.windykindy49.dreamrift.bed.other;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.entity.PaperEntity;
import com.windykindy49.dreamrift.bed.room.Story;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;

/**
 * The house with flaps. Five are hiding in it, and each is behind one of them. Whoever stands before a flap hears whether somebody is there: one of those knocks, and somebody else scratches. Behind
 * a flap where it scratches is a paw; it throws one off the walk, and one of those that had been found goes and hides again.
 */
public final class Flaps extends Tale {
    static final int FRIENDS = 5, STRANGERS = 8;
    /** How near one has to stand to hear them. */
    static final double HEARD = 8.5;
    private final List<PaperEntity> flaps = new ArrayList<>(), found = new ArrayList<>();
    /** Behind each flap: 1..5 one of the five, 9 a paw, 0 nobody (then there is something else to look at). */
    private final int[] behind = new int[Story.FLOORS.length * Story.FLAPS.length];
    private final int[] shuts = new int[this.behind.length];
    private PaperEntity door;
    private Random dice;

    Flaps(MinecraftServer server, int plot, long sleep) {
        super(server, plot, sleep, 2);
    }

    @Override
    protected void set() {
        this.dice = new Random(this.sleep * 7919L + this.plot);
        this.flaps.clear();
        this.found.clear();
        List<Integer> all = new ArrayList<>();
        for (int i = 0; i < this.behind.length; i++) {
            this.behind[i] = 0;
            if (i != 2) {
                all.add(i);
            }
        }
        // the first of the five is on the ground floor, and a paw as well, so that one learns there how it goes
        Collections.shuffle(all, this.dice);
        all.sort(java.util.Comparator.comparingInt(i -> i < 5 ? 0 : 1));
        this.behind[all.get(0)] = 1;
        this.behind[all.get(1)] = 9;
        List<Integer> rest = new ArrayList<>(all.subList(2, all.size()));
        Collections.shuffle(rest, this.dice);
        for (int k = 0; k < FRIENDS - 1; k++) {
            this.behind[rest.get(k)] = k + 2;
        }
        for (int k = 0; k < STRANGERS - 1; k++) {
            this.behind[rest.get(FRIENDS - 1 + k)] = 9;
        }
        for (int i = 0; i < this.behind.length; i++) {
            int f = i / 5, z = Story.FLAPS[i % 5];
            if (i == 2) {
                this.flaps.add(null);
                continue;
            }
            PaperEntity p = this.paper(PaperEntity.Kind.FLAP, this.shows(i), Story.FRONT - 0.02, Story.FLOORS[f] + 1.0, z + 0.5, 90.0F);
            p.number = i;
            this.flaps.add(p);
        }
        this.door = this.paper(PaperEntity.Kind.DOOR, 0, Story.FRONT - 0.02, 0.0, Story.MID + 0.5, 90.0F);
    }

    /** What the flap is painted like (in its low part), and who is seen behind it when it is open. */
    private int shows(int i) {
        return this.behind[i] * 8 + Math.floorMod(i * 5 + 3, 8);
    }

    @Override
    protected void reads(List<ServerPlayerEntity> in) {
        for (int i = 0; i < this.behind.length; i++) {
            PaperEntity f = this.flaps.get(i);
            if (f == null) {
                continue;
            }
            if (this.shuts[i] > 0 && --this.shuts[i] == 0) {
                f.state(0);
            }
            if (this.behind[i] == 0 || f.state() != 0 || (this.ticks + i * 13) % 52 != 0) {
                continue;
            }
            for (ServerPlayerEntity p : in) {
                if (p.getPos().distanceTo(f.getPos().add(0.0, 1.0, 0.0)) < HEARD) {
                    this.sound(this.behind[i] == 9 ? BedSounds.FLAP_SCRATCHES : BedSounds.KNOCK, f.getPos().add(0.0, 4.0, 0.0), 0.8F, 0.92F + i % 4 * 0.06F);
                    break;
                }
            }
        }
        for (ServerPlayerEntity p : in) {
            Vec3d l = Rooms.local(p.getPos());
            this.reaches(p, 22.5, 0.0, 186.5);
            // whoever goes in by the open door has read it to the end
            if (this.door.state() == 1 && l.x > Story.FRONT + 0.6 && l.y < 6.0 && Math.abs(l.z - Story.MID) < 7.0) {
                this.end();
            }
        }
        // those that have been found wait by the way, and hop
        for (int k = 0; k < this.found.size(); k++) {
            PaperEntity f = this.found.get(k);
            double side = k % 2 == 0 ? -1 : 1, x = 52.0 - k / 2 * 7.0, z = Story.MID + 0.5 + side * 8.0;
            Vec3d to = this.at(x, Math.abs(Math.sin(this.ticks * 0.14 + k)) * 0.8, z), at = f.getPos();
            Vec3d by = to.subtract(at);
            f.setPosition(by.length() > 0.6 ? at.add(by.normalize().multiply(0.6)) : to);
        }
    }

    @Override
    public void touched(PaperEntity what, ServerPlayerEntity by) {
        if (what.kind() == PaperEntity.Kind.DOOR) {
            if (this.found.size() >= FRIENDS) {
                what.state(1);
                this.sound(BedSounds.LITTLE_DOOR, what.getPos(), 2.0F, 0.8F);
            } else {
                // (it is shut, and one hears how many are not there yet)
                this.sound(BedSounds.KNOCK, what.getPos().add(0.0, 4.0, 0.0), 1.2F, 0.7F);
            }
            return;
        }
        int i = what.number;
        if (what.kind() != PaperEntity.Kind.FLAP || what.state() != 0) {
            return;
        }
        what.state(1);
        this.sound(BedSounds.FLAP, what.getPos(), 1.2F, 0.9F + i % 5 * 0.05F);
        int who = this.behind[i];
        if (who >= 1 && who <= FRIENDS) {
            this.behind[i] = 0;
            PaperEntity f = this.paper(PaperEntity.Kind.FOUND, who - 1, Story.FRONT - 2.0, Story.FLOORS[i / 5] + 1.0, Story.FLAPS[i % 5] + 0.5, 90.0F);
            this.found.add(f);
            this.sound(BedSounds.FOUND_ONE, f.getPos(), 2.0F, 0.9F + who * 0.06F);
            if (this.found.size() >= FRIENDS) {
                this.door.state(1);
                this.sound(BedSounds.LITTLE_DOOR, this.door.getPos(), 5.0F, 0.8F);
            }
            // (the hollow stays open, and empty)
            what.look(what.look() % 8 + 7 * 8);
        } else if (who == 9) {
            this.shuts[i] = 50;
            Vec3d v = new Vec3d(-1.15, 0.62, (by.getRandom().nextDouble() - 0.5) * 0.4);
            by.setVelocity(v);
            by.velocityModified = true;
            this.sound(BedSounds.PAW, what.getPos().add(0.0, 4.0, 0.0), 2.4F, 1.0F);
            if (!this.found.isEmpty()) {
                PaperEntity f = this.found.remove(this.found.size() - 1);
                this.hides(f.look() + 1);
                f.discard();
            }
        } else {
            this.shuts[i] = 160;
        }
    }

    /** One of the five goes and hides again, somewhere behind a flap that is shut and has nobody. */
    private void hides(int who) {
        List<Integer> free = new ArrayList<>();
        for (int i = 0; i < this.behind.length; i++) {
            if (this.flaps.get(i) != null && this.behind[i] == 0) {
                free.add(i);
            }
        }
        if (free.isEmpty()) {
            return;
        }
        int i = free.get(this.dice.nextInt(free.size()));
        this.behind[i] = who;
        this.shuts[i] = 0;
        this.flaps.get(i).state(0);
        this.flaps.get(i).look(this.shows(i));
    }

    @Override
    protected void write(PacketByteBuf buf) {
        super.write(buf);
        buf.writeByte(this.found.size());
    }

    int[] behind() {
        return this.behind;
    }

    PaperEntity flap(int i) {
        return this.flaps.get(i);
    }

    int found() {
        return this.found.size();
    }

    PaperEntity door() {
        return this.door;
    }
}
