package com.windykindy49.dreamrift.guard;

import com.windykindy49.dreamrift.quiet.Hearing;
import com.windykindy49.dreamrift.quiet.QuietWorld;
import com.windykindy49.dreamrift.quiet.Ripple;
import java.util.function.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

/**
 * What a wall is to whoever stands guard. Awake it is a wall. On the island of a watch it is nothing to those who come, and so it is nothing to those who keep them off, neither to their eyes nor to what they throw: that goes in on the
 * one side and comes out on the other, and a ring runs over the wall where it does. Every guard asks here, and none has eyes of its own.
 */
public final class Through {
    private Through() {
    }

    /** Whether walls are nothing in this world. */
    public static boolean walls(World world) {
        return QuietWorld.is(world);
    }

    /** Whether something can be thrown from here to there: nothing solid is between, or it is of no account. */
    public static boolean clear(ServerWorld world, Vec3d from, Vec3d to, Entity e) {
        return walls(world) || world.raycast(new RaycastContext(from, to, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, e)).getType() == HitResult.Type.MISS;
    }

    /** Whether somebody can be seen from here, whole or in part, by one that sees whatever there is. */
    public static boolean makesOut(ServerWorld world, Vec3d eyes, LivingEntity e) {
        for (double h : new double[]{e.getStandingEyeHeight(), e.getHeight() * 0.4}) {
            if (walls(world) || world.raycast(new RaycastContext(eyes, e.getPos().add(0.0, h, 0.0), RaycastContext.ShapeType.VISUAL, RaycastContext.FluidHandling.NONE, e)).getType() == HitResult.Type.MISS) {
                return true;
            }
        }
        return false;
    }

    /** The same by any other eyes: whoever cannot be seen they do not see either, unless one that can has pointed them out. */
    public static boolean sees(ServerWorld world, Vec3d eyes, LivingEntity e) {
        return shown(e) && makesOut(world, eyes, e);
    }

    /** Whether there is anything of this one to be seen. */
    public static boolean shown(LivingEntity e) {
        return !e.isInvisible() || Foes.marked(e);
    }

    /** Something goes this way, all at once or a little of it: where walls are nothing there is a ring where it goes into one, and where it comes out. */
    public static void goes(ServerWorld world, Entity what, Vec3d from, Vec3d to) {
        if (walls(world)) {
            Ripple.along(world, what, from, to);
        }
    }

    /** A blow that is hardly heard: of light, of a shadow, of wool. Whoever sleeps near by is not disturbed by it; what is of iron is struck without this. Whether it has gone home. */
    public static boolean softly(LivingEntity e, DamageSource by, float much) {
        return Hearing.softly(() -> e.damage(by, much));
    }

    /** The same of whatever only presses: whoever would do nothing but go to pieces by that, or ring, is held and not hurt. */
    public static boolean presses(LivingEntity e, DamageSource by, float much) {
        return (!(e instanceof Comer c) || c.feels(Comer.Blow.IRON)) && softly(e, by, much);
    }

    /** What a shot runs into on its next step: whoever is in its way, or a wall, where walls are anything. Null, or a miss, if there is nothing. */
    public static HitResult strikes(ProjectileEntity shot, Predicate<Entity> whom) {
        if (!(shot.getWorld() instanceof ServerWorld world) || !walls(world)) {
            return ProjectileUtil.getCollision(shot, whom);
        }
        Vec3d from = shot.getPos(), to = from.add(shot.getVelocity());
        goes(world, shot, from, to);
        return ProjectileUtil.getEntityCollision(world, shot, from, to, shot.getBoundingBox().stretch(shot.getVelocity()).expand(1.0), whom);
    }
}
