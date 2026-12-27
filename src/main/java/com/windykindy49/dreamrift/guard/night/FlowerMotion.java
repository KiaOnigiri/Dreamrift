package com.windykindy49.dreamrift.guard.night;

import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * How the head of a moonflower stands at this moment: how far it is open, whither it looks, how far its petals are drawn back before a shot. It is reckoned by whoever looks at it; the one who keeps the
 * world knows only whether it is open and at whom it aims. All of it is told in units of a sixteenth of a block, from the foot of the stalk.
 */
public final class FlowerMotion {
    /** How high the standing part of the stalk ends. */
    public static final double STALK = 20.0;
    /** How long it takes to open, in ticks. */
    public static final int OPENS = 160;

    public float open, wasOpen, flare, wasFlare, charge, wasCharge, kick, wasKick;
    private float flares;
    private int aiming;
    public Vec3d look = new Vec3d(0.0, -0.5, 0.85), wasLook = this.look;

    /** Where the head sits on the bent end of the stalk when it looks this way: the bottom of its cup. */
    public static Vec3d seat(Vec3d look) {
        return new Vec3d(look.x * 3.4, STALK + 5.2 + 1.8 * look.y, look.z * 3.4);
    }

    /** Whither a shut one hangs: in the morning to the west, where the moon has gone down, and round by the south to the east, where it will come up. */
    public static Vec3d bowed(double day) {
        double a = Math.PI * (1.0 - MathHelper.clamp(day, 0.0, 1.0)), p = Math.toRadians(122.0);
        return new Vec3d(Math.cos(a) * Math.sin(p), Math.cos(p), Math.sin(a) * Math.sin(p));
    }

    /** One that is open looks at the moon, but not so low that it would lie on its side. */
    public static Vec3d up(Vec3d moon) {
        double y = Math.max(moon.y, 0.34), level = Math.sqrt(moon.x * moon.x + moon.z * moon.z);
        if (level < 1.0E-4) {
            return new Vec3d(0.0, 1.0, 0.0);
        }
        double k = Math.sqrt(Math.max(0.0, 1.0 - y * y)) / level;
        return moon.y >= y ? moon : new Vec3d(moon.x * k, y, moon.z * k);
    }

    /** From one way of looking to another, by no more than so much of a turn, in degrees. */
    static Vec3d turn(Vec3d from, Vec3d to, double most) {
        double c = MathHelper.clamp(from.dotProduct(to), -1.0, 1.0), a = Math.acos(c), by = Math.toRadians(most);
        if (a < 1.0E-3 || a <= by) {
            return to;
        }
        Vec3d side = to.subtract(from.multiply(c));
        if (side.lengthSquared() < 1.0E-8) {
            side = Math.abs(from.y) < 0.9 ? new Vec3d(0.0, 1.0, 0.0).subtract(from.multiply(from.y)) : new Vec3d(1.0, 0.0, 0.0).subtract(from.multiply(from.x));
        }
        return from.multiply(Math.cos(by)).add(side.normalize().multiply(Math.sin(by))).normalize();
    }

    /** It stands from the first as it ought to: nobody has seen it before. */
    void stand(boolean wide, Vec3d moon, double day) {
        this.open = this.wasOpen = wide ? 1.0F : 0.0F;
        this.look = this.wasLook = wide ? up(moon) : bowed(day);
    }

    /** It begins to gather light for a shot, so many ticks before it. */
    void aim(int ticks) {
        this.aiming = ticks;
    }

    void shot() {
        this.aiming = 0;
        this.kick = 1.0F;
        this.flares = -26.0F;
    }

    /** One tick. {@code at} is whither it aims, or null. */
    void tick(boolean wide, Vec3d moon, double day, Vec3d at) {
        this.wasOpen = this.open;
        this.wasFlare = this.flare;
        this.wasCharge = this.charge;
        this.wasKick = this.kick;
        this.wasLook = this.look;
        this.open = MathHelper.clamp(this.open + (wide ? 1.0F : -1.0F) / OPENS, 0.0F, 1.0F);
        if (at != null && this.open > 0.9F) {
            double off = Math.toDegrees(Math.acos(MathHelper.clamp(this.look.dotProduct(at), -1.0, 1.0)));
            this.look = turn(this.look, at, MathHelper.clamp(off * 0.34, 0.6, 16.0));
        } else {
            // it lifts its head as it opens, and lets it sink as it shuts
            float s = MathHelper.clamp(this.open * 1.25F, 0.0F, 1.0F);
            s = s * s * (3.0F - 2.0F * s);
            Vec3d low = bowed(day), high = up(moon), to = s <= 0.0F ? low : s >= 1.0F ? high : turn(low, high, s * Math.toDegrees(Math.acos(MathHelper.clamp(low.dotProduct(high), -1.0, 1.0))));
            this.look = turn(this.look, to, 3.0);
        }
        if (this.aiming > 0) {
            this.aiming--;
        }
        boolean gathers = this.aiming > 0;
        this.charge = gathers ? Math.min(1.0F, this.charge + 0.12F) : this.charge * 0.72F;
        this.flares = (this.flares + ((gathers ? 20.0F : 0.0F) - this.flare) * 0.30F) * 0.66F;
        this.flare += this.flares;
        this.kick *= 0.70F;
    }
}
