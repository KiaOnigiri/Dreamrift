package com.windykindy49.dreamrift.plane;

import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * How the creatures of the plane that keep to its streams deal with a stream that is torn. A walker cannot path over nothing, so
 * one that comes to the brink of a tear with its way lying beyond is carried over: a passer-by walks on as if the stream were
 * still there, a wandering nightmare leaps. A wide tear stops a nightmare; that is worth knowing.
 */
public final class Tears {
    private Tears() {
    }

    /** A creature on its way over a tear: from where it left the brink to where it comes down. */
    public static final class Crossing {
        private final Vec3d from, to;
        private final double arc;
        private final int ticks;
        private int tick;

        private Crossing(Vec3d from, Vec3d to, double pace, double arc) {
            this.from = from;
            this.to = to;
            this.arc = arc;
            this.ticks = Math.max(4, (int)Math.ceil(Math.sqrt(to.squaredDistanceTo(from)) / pace));
        }

        public Vec3d to() {
            return this.to;
        }
    }

    /** The tear a creature stands at the brink of with (tx, tz) lying on beyond that brink, or null: it is on a stream, within a step of where the stream ends, and where it means to go lies out over the tear or past it. */
    public static PlaneField.Tear before(MobEntity mob, double tx, double tz) {
        if (!PlaneField.torn || !Plane.is(mob.getWorld())) {
            return null;
        }
        PlaneField.Tear t = PlaneField.tearNear(mob.getX(), mob.getZ(), 3.5);
        if (t == null) {
            return null;
        }
        double[] here = t.place(mob.getX(), mob.getZ()), there = t.place(tx, tz);
        if (Math.abs(here[1]) > 4.0 || Math.abs(here[0]) < t.half() - 1.0 || Math.abs(here[0]) > t.half() + 1.8) {
            return null;
        }
        return (there[0] - here[0]) * Math.signum(here[0]) < -1.5 ? t : null;
    }

    /**
     * Sets a creature that stands at the brink of a tear, with (tx, tz) beyond it, on its way over: null if it is not at one, or
     * the tear is wide and it does not cross those, or there is nothing to come down on.
     */
    public static Crossing begin(MobEntity mob, double tx, double tz, boolean wideToo, double pace, double arc) {
        if (!mob.isOnGround()) {
            return null;
        }
        PlaneField.Tear t = before(mob, tx, tz);
        if (t == null || t.wide() && !wideToo) {
            return null;
        }
        double[] here = t.place(mob.getX(), mob.getZ());
        double side = -Math.signum(here[0]);
        // straight over, keeping its place across the stream; if the stream is not there on the far side, by its middle
        for (double across : new double[]{here[1], here[1] * 0.5, 0.0}) {
            for (double out = 1.6; out <= 3.2; out += 0.8) {
                double[] land = t.spot(side * (t.half() + out), across);
                int lx = MathHelper.floor(land[0]), lz = MathHelper.floor(land[1]);
                if (PlaneField.stream(lx, lz)) {
                    mob.getNavigation().stop();
                    return new Crossing(mob.getPos(), new Vec3d(lx + 0.5, PlaneField.level(lx, lz) + 1.0, lz + 0.5), pace, arc);
                }
            }
        }
        return null;
    }

    /** Carries it a tick further. False when it has come down on the far side: it walks again. */
    public static boolean carry(MobEntity mob, Crossing c) {
        c.tick++;
        double k = Math.min(1.0, c.tick / (double)c.ticks);
        double x = MathHelper.lerp(k, c.from.x, c.to.x), z = MathHelper.lerp(k, c.from.z, c.to.z);
        double y = MathHelper.lerp(k, c.from.y, c.to.y) + c.arc * Math.sin(Math.PI * k);
        float yaw = (float)(MathHelper.atan2(c.to.z - c.from.z, c.to.x - c.from.x) * 180.0 / Math.PI) - 90.0F;
        mob.getNavigation().stop();
        mob.setNoGravity(true);
        mob.setVelocity(Vec3d.ZERO);
        mob.setPosition(x, y, z);
        mob.setYaw(yaw);
        mob.setBodyYaw(yaw);
        mob.setHeadYaw(yaw);
        mob.fallDistance = 0.0F;
        if (c.tick >= c.ticks) {
            mob.setNoGravity(false);
            return false;
        }
        return true;
    }
}
