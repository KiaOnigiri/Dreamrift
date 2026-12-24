package com.windykindy49.dreamrift.hotel;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * Whether anybody is looking. In the hotel things change only where no one has them before their eyes; so for a box in the world it is worked out,
 * from where each guest stands, how they look and how wide their sight is, whether any of it could be on their screen. When in doubt, it is seen.
 */
public final class Unseen {
    /** How a guest's game is set to look: the height of the view in degrees, its width to its height, and from where (0 own eyes, 1 from behind, 2 from the front). */
    record View(float fov, float aspect, int from) {
    }

    private static final Map<UUID, View> VIEWS = new HashMap<>();
    private static final View USUAL = new View(70.0F, 16.0F / 9.0F, 0);
    /** So much more than the set angle is taken for seen: sprinting widens the view, and word of a turn of the head takes a moment to come. */
    static float MARGIN = 11.0F;
    /** Farther than this nothing is made out. */
    static double FAR = 72.0;

    private Unseen() {
    }

    static void view(UUID who, float fov, float aspect, int from) {
        VIEWS.put(who, new View(MathHelper.clamp(fov, 10.0F, 170.0F), MathHelper.clamp(aspect, 0.3F, 6.0F), MathHelper.clamp(from, 0, 2)));
    }

    static void forget(UUID who) {
        VIEWS.remove(who);
    }

    /** Whether any part of the box could be on this guest's screen. Walls in between are not reckoned with. */
    public static boolean sees(ServerPlayerEntity p, Box box) {
        View v = VIEWS.getOrDefault(p.getUuid(), USUAL);
        Vec3d look = Vec3d.fromPolar(p.getPitch(), p.getYaw());
        Vec3d eye = p.getEyePos();
        if (box.contains(eye)) {
            return true;
        }
        float yaw = p.getYaw(), pitch = p.getPitch();
        if (v.from == 1) {
            eye = eye.subtract(look.multiply(4.0));
        } else if (v.from == 2) {
            eye = eye.add(look.multiply(4.0));
            look = look.negate();
            yaw += 180.0F;
            pitch = -pitch;
        }
        if (box.squaredMagnitude(eye) > FAR * FAR) {
            return false;
        }
        double halfUp = Math.toRadians(Math.min(85.0F, v.fov / 2.0F + MARGIN));
        double halfAcross = Math.min(Math.toRadians(87.0), Math.atan(Math.tan(Math.toRadians(v.fov / 2.0F)) * v.aspect) + Math.toRadians(MARGIN));
        double sy = Math.sin(Math.toRadians(yaw)), cy = Math.cos(Math.toRadians(yaw));
        Vec3d right = new Vec3d(-cy, 0.0, -sy);
        Vec3d up = right.crossProduct(look);
        double tx = Math.tan(halfAcross), ty = Math.tan(halfUp);
        // outside, if all eight corners are on the far side of one of the five planes of the view
        boolean behind = true, left = true, rightOf = true, above = true, below = true;
        for (int i = 0; i < 8; i++) {
            Vec3d c = new Vec3d((i & 1) == 0 ? box.minX : box.maxX, (i & 2) == 0 ? box.minY : box.maxY, (i & 4) == 0 ? box.minZ : box.maxZ).subtract(eye);
            double d = c.dotProduct(look), x = c.dotProduct(right), y = c.dotProduct(up);
            behind &= d < 0.0;
            left &= x < -d * tx;
            rightOf &= x > d * tx;
            above &= y > d * ty;
            below &= y < -d * ty;
        }
        return !(behind || left || rightOf || above || below);
    }

    /** A box in a room that somebody wants to change while no one looks. */
    public static final class Watch {
        private final Room room;
        public final Box box;
        /** Ticks since anybody could have seen it, and ticks it has been in sight without a break. */
        public int unseen, seen;

        Watch(Room room, Box box) {
            this.room = room;
            this.box = box;
        }

        void tick() {
            boolean any = false;
            for (Lodger l : this.room.stay.lodgers.values()) {
                ServerPlayerEntity p = l.player();
                if (p != null && l.room != null && l.room.lane == this.room.lane && !p.isSpectator() && sees(p, this.box)) {
                    any = true;
                    break;
                }
            }
            this.unseen = any ? 0 : this.unseen + 1;
            this.seen = any ? this.seen + 1 : 0;
        }

        /** Out of everybody's sight, and for long enough that a turn of the head could not still be on its way. */
        public boolean free() {
            return this.unseen >= 6;
        }
    }
}
