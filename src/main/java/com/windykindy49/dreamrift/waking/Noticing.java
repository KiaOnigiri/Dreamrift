package com.windykindy49.dreamrift.waking;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

/**
 * How a dreamer lets a dream know that they have seen what is wrong with it. There is no word for it and no button: one stops and looks. Whoever
 * stands still and keeps their eyes on the wrong thing for a second and a half has seen it. To walk past it is not to see it.
 */
final class Noticing {
    /** For how long one must look, in ticks. */
    static final int LOOK = 30;
    /** And how long before that one must have stopped. */
    static final int STILL = 6;
    /** How near the eyes must be to a place in the sky: the cosine of the angle. */
    private static final double NEAR = Math.cos(Math.toRadians(9.0));

    private Noticing() {
    }

    static void tick(Morning m, ServerPlayerEntity p) {
        if (m.odd.isEmpty() || p.isSpectator()) {
            return;
        }
        boolean stands = m.still >= STILL;
        Vec3d eye = p.getEyePos(), way = p.getRotationVec(1.0F);
        double seen = -1.0;
        for (Odd o : m.odd) {
            if (o.seen || o.what.how == Oddity.How.OWN) {
                continue;
            }
            boolean looks = false;
            if (stands) {
                if (o.what.how == Oddity.How.SKY) {
                    Vec3d to = sky(m, o);
                    looks = to != null && way.dotProduct(to) >= NEAR && open(p, eye, way);
                } else {
                    if (seen < 0.0) {
                        // how far the look goes before something stops it
                        HitResult hit = p.getWorld().raycast(new RaycastContext(eye, eye.add(way.multiply(160.0)), RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, p));
                        seen = hit.getType() == HitResult.Type.MISS ? 160.0 : hit.getPos().distanceTo(eye);
                    }
                    looks = looks(m, o, p, eye, way, seen);
                }
            }
            o.gaze = looks ? o.gaze + 1.0F : Math.max(0.0F, o.gaze - 0.5F);
            if (o.gaze >= LOOK) {
                m.notice(o, p);
            }
        }
    }

    private static boolean looks(Morning m, Odd o, ServerPlayerEntity p, Vec3d eye, Vec3d way, double seen) {
        double reach = Math.min(o.what.reach, seen + 0.4);
        Vec3d end = eye.add(way.multiply(reach));
        for (Box b : o.where) {
            Box here = b.offset(m.shot.shift, 0.0, 0.0).expand(o.airy ? 0.0 : 0.05);
            if (here.contains(eye)) {
                if (o.airy) {
                    return true;
                }
                if (o.told.getBoolean("exact") && seen <= o.what.reach && m.shot.altered(m.shot.home(BlockPos.ofFloored(eye.add(way.multiply(seen - 0.02)))))) {
                    return true;
                }
                continue;
            }
            Optional<Vec3d> hit = here.raycast(eye, end);
            if (hit.isPresent() && (!o.told.getBoolean("exact") || m.shot.altered(m.shot.home(BlockPos.ofFloored(eye.add(way.multiply(seen - 0.02))))))) {
                return true;
            }
        }
        for (UUID id : o.whom) {
            Entity e = p.getServerWorld().getEntity(id);
            if (e != null && e.getBoundingBox().expand(0.25).raycast(eye, end).isPresent()) {
                return true;
            }
        }
        return false;
    }

    /** Which way in the sky the wrong thing is; null while it is under the horizon. */
    static Vec3d sky(Morning m, Odd o) {
        if (o.what.id.equals("sun_west")) {
            double a = angle(m.timeNow()) * Math.PI * 2.0;
            Vec3d sun = new Vec3d(Math.sin(a), Math.cos(a), 0.0);
            return sun.y > 0.05 ? sun : null;
        }
        return Vec3d.fromPolar(-o.told.getFloat("pitch"), o.told.getFloat("yaw"));
    }

    /** Where the sun stands at this time of day, as the game reckons it: 0 at noon. */
    static float angle(long time) {
        double d = MathHelper.fractionalPart(time / 24000.0 - 0.25);
        double e = 0.5 - Math.cos(d * Math.PI) / 2.0;
        return (float)(d * 2.0 + e) / 3.0F;
    }

    private static boolean open(ServerPlayerEntity p, Vec3d eye, Vec3d way) {
        return p.getWorld().raycast(new RaycastContext(eye, eye.add(way.multiply(140.0)), RaycastContext.ShapeType.VISUAL, RaycastContext.FluidHandling.NONE, p)).getType() == HitResult.Type.MISS;
    }

    /** Whether this lies before the eyes of the player and nothing stands between: for what moves only when nobody looks. */
    static boolean inSight(ServerPlayerEntity p, Box what) {
        Vec3d eye = p.getEyePos(), to = what.getCenter().subtract(eye);
        double far = to.length();
        if (far < 0.5) {
            return true;
        }
        if (far > 96.0 || p.getRotationVec(1.0F).dotProduct(to.multiply(1.0 / far)) < 0.35) {
            return false;
        }
        for (double up : new double[]{0.15, 0.5, 0.9}) {
            Vec3d at = new Vec3d(what.getCenter().x, what.minY + (what.maxY - what.minY) * up, what.getCenter().z);
            HitResult hit = p.getWorld().raycast(new RaycastContext(eye, at, RaycastContext.ShapeType.VISUAL, RaycastContext.FluidHandling.NONE, p));
            if (hit.getType() == HitResult.Type.MISS || what.expand(0.3).contains(hit.getPos())) {
                return true;
            }
        }
        return false;
    }
}
