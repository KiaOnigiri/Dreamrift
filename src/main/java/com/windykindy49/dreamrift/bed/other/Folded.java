package com.windykindy49.dreamrift.bed.other;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.entity.PaperEntity;
import com.windykindy49.dreamrift.bed.room.Story;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * The folded book. What is on a page stands up as one comes to it. Everything in it is flat, and one is so oneself: seen from the edge there is nothing of anybody. A wolf rides up and down in the slots, and
 * he comes along the way one goes: from before he is no more than a line. He takes whoever stands with their face to him; whoever turns their side to him is not there, and sees him go by.
 */
public final class Folded extends Tale {
    /** How fast the wolf rides, how near he has to come, and how far one may be turned towards him and still be nobody. */
    static final double RIDES = 0.36, NEAR = 1.5, EDGE = 0.55;
    /** How often he may take somebody before the book falls shut. */
    public static int TAKES = 6;
    private final List<PaperEntity> riders = new ArrayList<>();
    private final Set<Story.Layer> up = new HashSet<>(), rising = new HashSet<>();
    private final Map<Story.Layer, Integer> high = new HashMap<>();
    private PaperEntity bridge, last;
    private int crossing = -1;
    private final Map<UUID, Integer> taken = new HashMap<>(), spared = new HashMap<>();
    private final int[] gaps = new int[Story.WAVES.length];

    Folded(MinecraftServer server, int plot, long sleep) {
        super(server, plot, sleep, 1);
    }

    @Override
    protected void set() {
        this.riders.clear();
        for (int i = 0; i < Story.SLOTS.length; i++) {
            int[] s = Story.SLOTS[i];
            PaperEntity r = this.paper(s[3] == 0 ? PaperEntity.Kind.HARE : PaperEntity.Kind.WOLF, 0, s[1] - 3 - i * 2 % 7, 0.0, s[2] + 0.5, 90.0F);
            r.number = i;
            this.riders.add(r);
        }
        this.bridge = this.paper(PaperEntity.Kind.TAB, 0, Story.TAB[0] + 0.5, 0.0, Story.TAB[1] + 0.5, 90.0F);
        this.bridge.number = 0;
        this.last = this.paper(PaperEntity.Kind.TAB, 1, Story.LAST[0] + 0.5, 1.0, Story.LAST[1] + 0.5, 90.0F);
        this.last.number = 1;
        for (int i = 0; i < this.gaps.length; i++) {
            this.gaps[i] = Integer.MIN_VALUE;
        }
        // (whoever comes back in the same sleep finds standing what stood)
        for (Story.Layer l : this.up) {
            this.high.put(l, 0);
            this.rising.add(l);
        }
        this.up.clear();
    }

    @Override
    protected void reads(List<ServerPlayerEntity> in) {
        for (ServerPlayerEntity p : in) {
            Vec3d l = Rooms.local(p.getPos());
            int leaf = MathHelper.clamp((int)(l.x / Story.LEAF), 0, 4);
            if (l.y > -1.0) {
                this.reaches(p, leaf * Story.LEAF + 1.5, 0.0, Story.MID + Math.sin((leaf * Story.LEAF + 1.5) * 0.11) * 4.0);
            }
            // the page one is on stands up, and the next one, as one comes to its end
            for (Story.Layer y : this.story.layers) {
                if (!this.up.contains(y) && (y.leaf == leaf || y.leaf == leaf + 1 && l.x > y.leaf * Story.LEAF - 7) && this.rising.add(y)) {
                    this.high.put(y, 0);
                    this.sound(BedSounds.POPS_UP, this.at(y.x, 4, Story.MID), 3.0F, 0.8F + y.x % 7 * 0.05F);
                }
            }
        }
        this.rises();
        this.crosses();
        this.waves(in);
        for (PaperEntity r : this.riders) {
            this.rides(r, in);
        }
    }

    private void rises() {
        for (java.util.Iterator<Story.Layer> it = this.rising.iterator(); it.hasNext();) {
            Story.Layer l = it.next();
            int y = this.high.get(l);
            for (int k = 0; k < 2 && y < l.high(); k++, y++) {
                for (int z = Story.Z0; z < Story.Z0 + l.wide(); z++) {
                    String ink = l.ink(z, y);
                    if (ink != null) {
                        this.print(l.x, y, z, ink);
                    }
                }
            }
            this.high.put(l, y);
            if (y >= l.high()) {
                it.remove();
                this.up.add(l);
            }
        }
    }

    /** Over the gap a bridge unfolds, once its tab has been pulled. */
    private void crosses() {
        if (this.crossing < 0) {
            return;
        }
        int x = Story.GAP0 + this.crossing / 2;
        if (this.crossing++ % 2 == 0 && x <= Story.GAP1) {
            for (int z = Story.BRIDGE0; z <= Story.BRIDGE1; z++) {
                boolean rim = z == Story.BRIDGE0 || z == Story.BRIDGE1;
                this.print(x, -1, z, z == 186 ? "night" : rim ? "red" : x % 4 == 0 ? "bark" : "gold");
                if (rim && x % 3 == 0) {
                    this.print(x, 0, z, "red");
                }
            }
        }
    }

    /** The waves go to and fro, and with them the ways through them. */
    private void waves(List<ServerPlayerEntity> in) {
        boolean near = false;
        for (ServerPlayerEntity p : in) {
            double x = Rooms.local(p.getPos()).x;
            near |= x > 84 && x < 134;
        }
        if (!near || this.ticks % 3 != 0) {
            return;
        }
        for (int i = 0; i < this.gaps.length; i++) {
            int gap = (int)Math.round(Story.MID + Math.sin(this.ticks * 0.017 + i * 1.7) * 15.0);
            if (gap == this.gaps[i]) {
                continue;
            }
            this.gaps[i] = gap;
            for (int z = Story.Z0 + 1; z < Story.Z1; z++) {
                boolean open = Math.abs(z - gap) <= 3;
                int crest = 3 + (int)Math.round(1.3 * Math.sin((z + this.gaps[i]) * 0.55 + i));
                for (int y = 0; y <= 5; y++) {
                    this.print(Story.WAVES[i], y, z, open || y > crest ? null : y == crest ? "white" : y == crest - 1 ? "sky" : "sea");
                }
            }
        }
    }

    private void rides(PaperEntity r, List<ServerPlayerEntity> in) {
        int[] s = Story.SLOTS[r.number];
        Vec3d at = Rooms.local(r.getPos());
        boolean wolf = s[3] == 1;
        if (r.number == 2 && this.crossing < 26) {
            // (he waits on the other side of the gap till there is a bridge)
            r.setPosition(this.at(92.0, 0.0, s[2] + 0.5));
            return;
        }
        boolean west = r.getYaw() > 0.0F;
        double pace = wolf ? RIDES * (r.number > 2 ? 1.12 : 1.0) : 0.22, x = at.x + (west ? -pace : pace), half = wolf ? 4.0 : 2.0;
        if (x < s[0] + half || x > s[1] - half + 1) {
            r.setYaw(west ? -90.0F : 90.0F);
            x = MathHelper.clamp(x, s[0] + half, s[1] - half + 1);
        }
        r.setPosition(this.at(x, 0.0, s[2] + 0.5));
        if (!wolf) {
            return;
        }
        if (this.ticks % 14 == 0) {
            this.sound(BedSounds.WOLF_RIDES, r.getPos(), 1.7F, 0.9F + r.number * 0.05F);
        }
        for (ServerPlayerEntity p : in) {
            Vec3d l = Rooms.local(p.getPos());
            int free = this.spared.getOrDefault(p.getUuid(), 0);
            if (free > 0) {
                this.spared.put(p.getUuid(), free - 1);
                continue;
            }
            if (p.isSpectator() || Math.abs(l.z - s[2] - 0.5) > NEAR || Math.abs(l.x - x) > 4.4 || l.y > 5.0) {
                continue;
            }
            // seen from the slot, one is as wide as one is turned towards it
            double seen = Math.abs(Math.sin(p.getYaw() * 0.017453292519943295));
            if (seen > EDGE) {
                this.takes(p);
            } else if (this.ticks % 6 == 0) {
                this.sound(BedSounds.PAPER, p.getPos(), 0.7F, 0.6F);
            }
        }
    }

    private void takes(ServerPlayerEntity p) {
        this.spared.put(p.getUuid(), 30);
        this.sound(BedSounds.WOLF_SNAPS, p.getPos(), 1.6F, 1.0F);
        if (this.taken.merge(p.getUuid(), 1, Integer::sum) >= TAKES) {
            // the book falls shut
            this.taken.remove(p.getUuid());
            Elsewhere.back(p);
            return;
        }
        this.sendBack(p);
    }

    @Override
    public void touched(PaperEntity what, ServerPlayerEntity by) {
        if (what.kind() != PaperEntity.Kind.TAB || what.state() > 0) {
            return;
        }
        what.state(1);
        this.sound(BedSounds.TAB_PULLED, what.getPos(), 1.6F, 1.0F);
        if (what == this.bridge) {
            this.crossing = 0;
            this.sound(BedSounds.POPS_UP, what.getPos(), 2.4F, 1.1F);
        } else {
            for (PaperEntity r : this.riders) {
                // they fold up where they are
                r.state(2);
            }
            this.end();
        }
    }

    int taken(ServerPlayerEntity p) {
        return this.taken.getOrDefault(p.getUuid(), 0);
    }

    List<PaperEntity> riders() {
        return this.riders;
    }

    PaperEntity tab(int i) {
        return i == 0 ? this.bridge : this.last;
    }
}
