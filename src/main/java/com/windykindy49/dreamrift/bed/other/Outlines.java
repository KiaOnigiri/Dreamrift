package com.windykindy49.dreamrift.bed.other;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.block.BedBlocks;
import com.windykindy49.dreamrift.bed.block.BedThings;
import com.windykindy49.dreamrift.bed.block.Mats;
import com.windykindy49.dreamrift.bed.entity.PaperEntity;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.room.Story;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * The book that somebody has yet to colour in. What is only drawn is not there: one walks through it, and falls through a bridge. What has been coloured is as real as anything, and that goes for the wolf
 * as well. A rubber comes after whoever colours, and rubs it out again, the first thing first.
 */
public final class Outlines extends Tale {
    /** How fast the rubber goes, how long it lies still at first, and how long it takes to rub out a thing. */
    static final double RUBS = 0.115;
    public static int WAITS = 500, TAKES = 70;
    /** What has been coloured, in the order in which it was; and how much of a thing is coloured, while the wax goes over it. */
    private final List<String> coloured = new ArrayList<>();
    private final Map<String, Integer> done = new HashMap<>();
    private PaperEntity rubber, wax, wolf;
    private int waits, rubs;

    Outlines(MinecraftServer server, int plot, long sleep) {
        super(server, plot, sleep, 3);
    }

    @Override
    protected void set() {
        this.wax = this.paper(PaperEntity.Kind.WAX, 0, 12.0, 1.0, 196.5, 90.0F);
        this.rubber = this.paper(PaperEntity.Kind.ERASER, 0, 4.0, 0.0, 178.0, -90.0F);
        this.waits = WAITS;
        this.coloured.clear();
        this.done.clear();
        this.wolf = null;
        for (Story.Thing t : this.story.things.values()) {
            this.outline(t);
        }
    }

    private void outline(Story.Thing t) {
        for (int i = 0; i < t.spots.size(); i++) {
            int[] s = t.spots.get(i);
            BlockPos p = this.pos(s[0], s[1], s[2]);
            this.world().setBlockState(p, Mats.state("dreamrift:" + t.line(i)), Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
        }
        this.done.remove(t.name);
        this.coloured.remove(t.name);
    }

    /** Which thing a spot belongs to, or null. */
    private Story.Thing at(BlockPos p) {
        Vec3d l = Rooms.local(Vec3d.ofCenter(p));
        int x = MathHelper.floor(l.x), y = MathHelper.floor(l.y), z = MathHelper.floor(l.z);
        for (Story.Thing t : this.story.things.values()) {
            for (int[] s : t.spots) {
                if (s[0] == x && s[1] == y && s[2] == z) {
                    return t;
                }
            }
        }
        return null;
    }

    /** The wax goes over what is only drawn there. True when there was anything to colour. */
    public boolean colours(BlockPos p, ServerPlayerEntity by) {
        if (!this.world().getBlockState(p).isOf(BedBlocks.OUTLINE)) {
            return false;
        }
        Story.Thing t = this.at(p);
        if (t == null || this.done.containsKey(t.name)) {
            return t != null;
        }
        this.done.put(t.name, 0);
        this.coloured.add(t.name);
        this.sound(BedSounds.CRAYON, by.getPos(), 1.2F, 1.0F);
        return true;
    }

    @Override
    protected void reads(List<ServerPlayerEntity> in) {
        for (Map.Entry<String, Integer> e : this.done.entrySet()) {
            Story.Thing t = this.story.things.get(e.getKey());
            int n = e.getValue(), many = Math.max(4, t.spots.size() / 26);
            if (n < t.spots.size()) {
                for (int k = 0; k < many && n < t.spots.size(); k++, n++) {
                    int[] s = t.spots.get(n);
                    this.print(s[0], s[1], s[2], t.inks.get(n));
                }
                e.setValue(n);
                if (n >= t.spots.size()) {
                    this.real(t);
                }
                if (this.ticks % 9 == 0) {
                    this.sound(BedSounds.CRAYON, this.at(t.x, t.y, t.z), 1.4F, 0.9F + this.world().random.nextFloat() * 0.2F);
                }
            } else if (this.ticks % 20 == 0) {
                // (what somebody stood in the way of)
                for (int i = 0; i < t.spots.size(); i++) {
                    int[] s = t.spots.get(i);
                    if (!t.name.equals("wolf") && this.world().getBlockState(this.pos(s[0], s[1], s[2])).isOf(BedBlocks.OUTLINE)) {
                        this.print(s[0], s[1], s[2], t.inks.get(i));
                    }
                }
            }
        }
        for (ServerPlayerEntity p : in) {
            Vec3d l = Rooms.local(p.getPos());
            if (l.x > Story.HOLE1 + 1 && l.y > -1.0) {
                this.reaches(p, Story.HOLE1 + 3.0, 0.0, 186.5);
            }
            if (l.x > Story.CLIFF + 1 && l.y > Story.UP - 1.0) {
                this.reaches(p, Story.CLIFF + 3.0, Story.UP, 186.5);
            }
            if (l.x > Story.INK1 + 2 && l.y > Story.UP - 1.0) {
                this.reaches(p, Story.INK1 + 4.0, Story.UP, 186.5);
            }
        }
        this.wolf(in);
        this.rubs(in);
    }

    /** It has been coloured, and is so. */
    private void real(Story.Thing t) {
        if (t.name.equals("wolf")) {
            // he steps off the page
            for (int[] s : t.spots) {
                this.print(s[0], s[1], s[2], null);
            }
            this.wolf = this.paper(PaperEntity.Kind.WOLF, 1, t.x, Story.UP, t.z, 90.0F);
            this.sound(BedSounds.WOLF_SNAPS, this.wolf.getPos(), 3.0F, 0.8F);
        } else if (t.name.equals("sun")) {
            this.end();
            this.rubber.state(2);
        } else {
            this.sound(BedSounds.POPS_UP, this.at(t.x, t.y, t.z), 1.6F, 1.3F);
        }
    }

    private void wolf(List<ServerPlayerEntity> in) {
        if (this.wolf == null) {
            return;
        }
        ServerPlayerEntity prey = null;
        for (ServerPlayerEntity p : in) {
            Vec3d l = Rooms.local(p.getPos());
            if (!p.isSpectator() && l.y > Story.UP - 2.0 && l.y < Story.UP + 3.0 && l.x > Story.INK1 && (prey == null || p.squaredDistanceTo(this.wolf) < prey.squaredDistanceTo(this.wolf))) {
                prey = p;
            }
        }
        if (prey == null) {
            return;
        }
        Vec3d by = prey.getPos().subtract(this.wolf.getPos()).multiply(1.0, 0.0, 1.0);
        if (by.length() < 2.2) {
            this.sound(BedSounds.WOLF_SNAPS, prey.getPos(), 1.8F, 1.0F);
            this.sendBack(prey);
            return;
        }
        this.wolf.setPosition(this.wolf.getPos().add(by.normalize().multiply(0.17)));
        this.wolf.setYaw(by.x < 0.0 ? 90.0F : -90.0F);
        if (this.ticks % 16 == 0) {
            this.sound(BedSounds.WOLF_RIDES, this.wolf.getPos(), 1.4F, 0.8F);
        }
    }

    /** The rubber goes to the first thing that has been coloured, and rubs it out; and whoever is in its way it pushes aside. */
    private void rubs(List<ServerPlayerEntity> in) {
        if (this.waits > 0) {
            // (it wakes with the first thing that is coloured)
            this.waits -= this.coloured.isEmpty() ? 0 : 1;
            return;
        }
        Story.Thing first = null;
        for (String n : this.coloured) {
            Story.Thing t = this.story.things.get(n);
            if (this.done.getOrDefault(n, 0) >= t.spots.size() && !n.equals("wolf")) {
                first = t;
                break;
            }
        }
        Vec3d at = Rooms.local(this.rubber.getPos());
        if (first == null) {
            this.rubber.state(0);
            return;
        }
        double floor = first.y;
        Vec3d to = new Vec3d(first.x, Math.max(0.0, floor - 1.0), first.z), by = to.subtract(at);
        if (by.length() > 3.0) {
            this.rubber.state(1);
            Vec3d go = at.add(by.normalize().multiply(RUBS));
            this.rubber.setPosition(this.at(go.x, go.y, go.z));
            this.rubber.setYaw((float)(MathHelper.atan2(by.z, by.x) * 57.29577951308232) - 90.0F);
            this.rubs = 0;
            if (this.ticks % 18 == 0) {
                this.sound(BedSounds.RUB, this.rubber.getPos(), 1.2F, 0.7F);
            }
        } else {
            this.rubber.state(3);
            if (this.ticks % 8 == 0) {
                this.sound(BedSounds.RUB, this.rubber.getPos(), 2.2F, 0.9F);
            }
            if (++this.rubs > TAKES) {
                this.rubs = 0;
                this.outline(first);
                this.sound(BedSounds.PAPER, this.at(first.x, first.y, first.z), 1.6F, 0.6F);
            }
        }
        for (ServerPlayerEntity p : in) {
            Vec3d off = p.getPos().subtract(this.rubber.getPos());
            if (!p.isSpectator() && Math.hypot(off.x, off.z) < 3.4 && Math.abs(off.y) < 4.0 && this.ticks % 10 == 0) {
                Vec3d push = off.multiply(1.0, 0.0, 1.0);
                push = push.lengthSquared() < 0.01 ? new Vec3d(1.0, 0.0, 0.0) : push.normalize();
                p.setVelocity(push.x * 0.8, 0.42, push.z * 0.8);
                p.velocityModified = true;
                this.sound(BedSounds.RUB, p.getPos(), 1.6F, 1.3F);
            }
        }
    }

    @Override
    public void touched(PaperEntity what, ServerPlayerEntity by) {
        if (what == this.wax) {
            if (!by.getInventory().containsAny(java.util.Set.of(BedItems.BOOK_WAX))) {
                BedThings.give(by, new ItemStack(BedItems.BOOK_WAX));
                this.sound(BedSounds.PICK, by.getPos(), 0.8F, 1.0F);
            }
        }
    }

    boolean real(String name) {
        Story.Thing t = this.story.things.get(name);
        return t != null && this.done.getOrDefault(name, 0) >= t.spots.size();
    }

    PaperEntity rubber() {
        return this.rubber;
    }

    PaperEntity wolf() {
        return this.wolf;
    }

    PaperEntity wax() {
        return this.wax;
    }
}
