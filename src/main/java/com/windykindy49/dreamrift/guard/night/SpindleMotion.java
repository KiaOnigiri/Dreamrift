package com.windykindy49.dreamrift.guard.night;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** How the parts of a spindle stand at this moment: how it spins, whither its flyer points, where its needle is, how the thread trembles. Reckoned by whoever looks at it. All angles are in degrees. */
public final class SpindleMotion {
    /** How the whole of it is turned: north is 0, and on by the east. */
    public final float rest;
    public float whorl, wasWhorl, head, wasHead, needle = 90.0F, wasNeedle = 90.0F, tag, wasTag, quiver, wasQuiver, cop = -1.0F, wasCop;
    /** How far it leans, from 0 to 1: something has gone off beside it. */
    public float tilt = -1.0F, wasTilt;
    /** For how long the loop has been drawn tight, in ticks. */
    public float loop, wasLoop;
    private float spins, turns, swings, headTo;
    private int looksIn = 40;
    private boolean looks;
    /** Where the end of the thread was last, when it was not in the flyer. */
    public Vec3d end = Vec3d.ZERO, wasEnd = Vec3d.ZERO;

    SpindleMotion(float rest) {
        this.rest = this.head = this.wasHead = this.headTo = rest;
    }

    /** The turn that points this way. */
    static float turn(double dx, double dz) {
        return (float)Math.toDegrees(Math.atan2(dx, -dz));
    }

    void jerk(float by) {
        this.quiver = Math.min(1.2F, this.quiver + by);
        this.swings += by * 3.0F;
    }

    void turns(int was, int now) {
        if (now == SpindleEntity.HELD) {
            this.loop = this.wasLoop = 0.0F;
            this.jerk(1.0F);
        } else if (now == SpindleEntity.THROWS) {
            this.jerk(0.5F);
        }
    }

    void tick(World world, BlockPos pos, SpindleEntity e) {
        this.wasWhorl = this.whorl;
        this.wasHead = this.head;
        this.wasNeedle = this.needle;
        this.wasTag = this.tag;
        this.wasQuiver = this.quiver;
        this.wasLoop = this.loop;
        this.wasEnd = this.end;
        this.wasCop = this.cop;
        int state = e.state(), left = e.left();
        this.wasTilt = this.tilt < 0.0F ? e.hurt() ? 1.0F : 0.0F : this.tilt;
        this.tilt = this.wasTilt + ((e.hurt() ? 1.0F : 0.0F) - this.wasTilt) * 0.18F;
        this.cop = this.cop < 0.0F ? left : this.cop + (left - this.cop) * 0.12F;
        if (this.wasCop < 0.0F) {
            this.wasCop = this.cop;
        }
        boolean asleep = e.still() || left == 0 && state == SpindleEntity.RESTS;
        float t = e.since();
        // ---- the spindle itself
        float want = switch (state) {
            case SpindleEntity.WINDS -> 8.0F + 44.0F * MathHelper.clamp(t / SpindleEntity.WIND, 0.0F, 1.0F);
            case SpindleEntity.THROWS -> -58.0F;
            case SpindleEntity.HELD -> -16.0F * this.quiver;
            case SpindleEntity.REELING -> t < SpindleEntity.REELS - 8 ? 30.0F : 6.0F;
            default -> asleep ? 0.0F : 2.4F;
        };
        this.spins += (want - this.spins) * (state == SpindleEntity.THROWS ? 0.8F : 0.22F);
        this.whorl += this.spins;
        // ---- the flyer
        Entity at = e.at(world);
        Vec3d eye = SpindleEntity.eye(pos);
        boolean aims = at != null && (state == SpindleEntity.WINDS || state == SpindleEntity.THROWS || state == SpindleEntity.HELD);
        float lift = 90.0F;
        if (aims) {
            Vec3d to = MoonflowerEntity.middle(at).subtract(eye);
            this.headTo = turn(to.x, to.z);
            lift = (float)-Math.toDegrees(Math.atan2(to.y, Math.sqrt(to.x * to.x + to.z * to.z)));
        } else if (asleep || state == SpindleEntity.REELING && t < SpindleEntity.REELS - 4) {
            if (asleep) {
                this.headTo = this.rest;
            }
        } else if (--this.looksIn <= 0) {
            // it looks about: a while this way, a while that way
            this.looksIn = 45 + world.random.nextInt(60);
            this.looks = !this.looks;
            this.headTo = this.rest + (this.looks ? 1.0F : -1.0F) * (12.0F + world.random.nextFloat() * 70.0F);
        }
        float off = MathHelper.wrapDegrees(this.headTo - this.head), most = aims ? 26.0F : 2.6F;
        this.turns += (MathHelper.clamp(off * (aims ? 0.55F : 0.10F), -most, most) - this.turns) * (aims ? 0.8F : 0.25F);
        this.head += this.turns;
        // ---- the needle: it hangs, and is raised to be thrown
        this.needle += (lift - this.needle) * (aims ? 0.38F : 0.16F);
        if (state == SpindleEntity.RESTS && !aims) {
            this.needle += MathHelper.sin((world.getTime() + pos.getX() * 7 + pos.getZ() * 13) * 0.07F) * 0.35F - this.turns * 0.25F;
        }
        // ---- the tag on its string
        this.swings += -this.tag * 0.16F + (this.spins - this.wasSpins) * 0.05F;
        this.swings *= 0.90F;
        this.tag = MathHelper.clamp(this.tag + this.swings, -38.0F, 38.0F);
        this.wasSpins = this.spins;
        this.quiver *= 0.87F;
        // ---- where the end of the thread is
        if (state == SpindleEntity.HELD) {
            this.loop++;
            this.end = e.leash() && at != null ? MoonflowerEntity.middle(at) : e.stake();
        } else if (state == SpindleEntity.THROWS && at != null) {
            this.end = eye.lerp(MoonflowerEntity.middle(at), MathHelper.clamp(t / Math.max(1, e.flies()), 0.0F, 1.0F));
        }
        if (this.wasEnd == Vec3d.ZERO) {
            this.wasEnd = this.end;
        }
    }

    private float wasSpins;
}
