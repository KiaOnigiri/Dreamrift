package com.windykindy49.dreamrift.guard.night;

import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * How the flower of a moonflower stands at this moment: whither it looks, and how far it is drawn back before a shot. It is reckoned by whoever looks at it; the one who keeps the world knows only whether it is open
 * and at whom it aims. Angles are in degrees and as the game has them for whoever turns their head: to the south is 0, to the west 90, and up is less than 0.
 */
public final class FlowerMotion {
    /** How high the stalk ends, on which the flower sits, and how far before that end the middle of the flower is, in sixteenths of a block. */
    public static final double STALK = 24.0, BEFORE = 1.5;
    /** How long it takes to open, in ticks. */
    public static final int OPENS = 160;
    /** No lower than this it looks at the moon, and no higher: lying on its back it would show nobody its face. */
    private static final float LOW = 14.0F, HIGH = 40.0F;

    public float yaw, wasYaw, pitch, wasPitch, drawn, wasDrawn;
    /** Whether it gathers light just now. */
    public boolean gathers;
    private int aiming;

    /** The way one looks who has turned their head so. */
    public static Vec3d look(float yaw, float pitch) {
        return Vec3d.fromPolar(pitch, yaw);
    }

    private static float yawTo(Vec3d way) {
        return (float)Math.toDegrees(MathHelper.atan2(-way.x, way.z));
    }

    /** It turns after the moon from the east round by the south to the west, and lifts its head to it a little. */
    private static float yawToMoon(Vec3d moon) {
        return yawTo(moon.add(0.0, 0.0, 0.55 * Math.max(0.0, moon.y)));
    }

    private static float pitchToMoon(Vec3d moon) {
        return -MathHelper.clamp((float)Math.toDegrees(Math.asin(MathHelper.clamp(moon.y, -1.0, 1.0))), LOW, HIGH);
    }

    /** It stands from the first as it ought to: nobody has seen it before. */
    void stand(Vec3d moon) {
        this.yaw = this.wasYaw = yawToMoon(moon);
        this.pitch = this.wasPitch = pitchToMoon(moon);
    }

    /** It begins to gather light for a shot, so many ticks before it. */
    void aim(int ticks) {
        this.aiming = ticks;
    }

    void shot() {
        this.aiming = 0;
        this.drawn = -1.6F;
    }

    /** One tick. {@code at} is whither it aims, or null. */
    void tick(Vec3d moon, Vec3d at) {
        this.wasYaw = this.yaw;
        this.wasPitch = this.pitch;
        this.wasDrawn = this.drawn;
        float toYaw = at != null ? yawTo(at) : yawToMoon(moon), toPitch = at != null ? (float)-Math.toDegrees(Math.asin(MathHelper.clamp(at.y, -1.0, 1.0))) : pitchToMoon(moon);
        float off = MathHelper.wrapDegrees(toYaw - this.yaw), most = at != null ? MathHelper.clamp(Math.abs(off) * 0.34F, 0.6F, 20.0F) : 3.0F;
        this.yaw += MathHelper.clamp(off, -most, most);
        off = toPitch - this.pitch;
        most = at != null ? MathHelper.clamp(Math.abs(off) * 0.34F, 0.6F, 20.0F) : 3.0F;
        this.pitch += MathHelper.clamp(off, -most, most);
        if (this.aiming > 0) {
            this.aiming--;
        }
        this.gathers = this.aiming > 0;
        // it draws back while it gathers light, and throws itself forward as it lets go
        this.drawn += ((this.gathers ? 1.4F : 0.0F) - this.drawn) * (this.gathers ? 0.25F : 0.35F);
    }
}
