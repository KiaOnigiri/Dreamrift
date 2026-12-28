package com.windykindy49.dreamrift.guard.shade;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.entity.Entity;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** How far the book in the chair is open at this moment, how far its page has been turned, how the chair rocks, and which letters are in the air. Reckoned by whoever looks at it. */
public final class StorytellerMotion {
    /** A letter that has come off the page: it rises, and then it flies to somebody who listens, or on up. */
    public static final class Letter {
        public final String what;
        public final float turns;
        public double x, y, z, wasX, wasY, wasZ;
        public int age;
        private final double drift;
        private final int to;

        private Letter(String what, double x, double y, double z, double drift, float turns, int to) {
            this.what = what;
            this.x = this.wasX = x;
            this.y = this.wasY = y;
            this.z = this.wasZ = z;
            this.drift = drift;
            this.turns = turns;
            this.to = to;
        }

        /** How much of it there is to be seen. */
        public float shown(float delta) {
            return MathHelper.clamp(Math.min((this.age + delta) / 6.0F, (LIVES - this.age - delta) / 10.0F), 0.0F, 1.0F);
        }
    }

    /** Who sits about any of them, by their number, and when that was seen last: for whoever draws them. */
    public static final Map<Integer, Long> SIT = new HashMap<>();
    static final int LIVES = 46;
    /** How far it is open, from 0 to 1; how far the page has gone over, from 0 to 1. */
    public float open, wasOpen, flip = 1.0F, wasFlip = 1.0F;
    /** By how many degrees the chair leans back just now, or forward; it is set going by the story, and comes to rest after it. */
    public float rocks, wasRocks;
    private static final float FAR = 6.5F, SWING = 0.125F;
    private float going, swing;
    public final List<Letter> letters = new ArrayList<>();
    private int page = -1, next, ticks;

    StorytellerMotion(boolean open) {
        this.open = this.wasOpen = open ? 1.0F : 0.0F;
    }

    void tick(World world, StorytellerEntity e) {
        this.ticks++;
        for (int id : e.listeners()) {
            SIT.put(id, world.getTime());
        }
        this.wasOpen = this.open;
        this.wasFlip = this.flip;
        this.open = MathHelper.clamp(this.open + (e.telling() ? 0.09F : -0.12F), 0.0F, 1.0F);
        this.flip = Math.min(1.0F, this.flip + 0.08F);
        this.wasRocks = this.rocks;
        this.going = MathHelper.clamp(this.going + (e.telling() ? 0.02F : -0.012F), 0.0F, 1.0F);
        this.swing = this.going <= 0.0F ? 0.0F : this.swing + SWING;
        this.rocks = FAR * this.going * this.going * (3.0F - 2.0F * this.going) * MathHelper.sin(this.swing);
        if (e.telling() && e.page() != this.page) {
            if (this.page >= 0) {
                this.flip = this.wasFlip = 0.0F;
            }
            this.page = e.page();
            this.next = 0;
        } else if (!e.telling()) {
            this.page = -1;
        }
        if (e.telling() && this.open >= 1.0F && this.ticks % 3 == 0) {
            this.letter(world, e);
        }
        for (Iterator<Letter> i = this.letters.iterator(); i.hasNext();) {
            Letter l = i.next();
            l.wasX = l.x;
            l.wasY = l.y;
            l.wasZ = l.z;
            Entity to = l.to < 0 ? null : world.getEntityById(l.to);
            if (++l.age >= LIVES || to != null && l.age > 14 && to.getEyePos().squaredDistanceTo(l.x, l.y, l.z) < 0.16) {
                i.remove();
                continue;
            }
            if (to != null && l.age > 14) {
                Vec3d way = to.getEyePos().subtract(l.x, l.y, l.z).multiply(1.0 / Math.max(4.0, LIVES - 6 - l.age));
                l.x += way.x;
                l.y += way.y + 0.012;
                l.z += way.z;
            } else {
                l.x += MathHelper.sin(l.age * 0.22F + (float)l.drift * 9.0F) * 0.006;
                l.y += 0.030;
                l.z += MathHelper.cos(l.age * 0.19F + (float)l.drift * 7.0F) * 0.006;
            }
        }
    }

    /** The next letter of the page. */
    private void letter(World world, StorytellerEntity e) {
        String text = e.text() != null ? e.text() : Text.translatable("sonnik.dreamrift.page_" + (e.page() + 1) + ".text").getString();
        int[] points = text.codePoints().filter(Character::isLetterOrDigit).toArray();
        if (points.length == 0) {
            return;
        }
        String what = new String(Character.toChars(points[this.next++ % points.length]));
        int[] all = e.listeners();
        Vec3d at = e.leans();
        double dx = (world.random.nextDouble() - 0.5) * 0.4, dz = (world.random.nextDouble() - 0.5) * 0.4;
        this.letters.add(new Letter(what, at.x + dx, at.y + 0.06, at.z + dz, world.random.nextDouble(), (world.random.nextFloat() - 0.5F) * 40.0F, all.length == 0 ? -1 : all[world.random.nextInt(all.length)]));
    }
}
