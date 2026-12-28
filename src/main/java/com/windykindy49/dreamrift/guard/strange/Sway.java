package com.windykindy49.dreamrift.guard.strange;

import com.windykindy49.dreamrift.entity.SleeplessEntity;
import com.windykindy49.dreamrift.guard.Comer;
import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.guard.Mind;
import net.fabricmc.fabric.api.dimension.v1.FabricDimensions;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.pathing.MobNavigation;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.TeleportTarget;

/**
 * What the strange ones do to whoever comes: to call them, to hold them, to have them forget what they came for, to set them down somewhere else. It is done by way of {@link Mind}, as with every guard;
 * said here is only how these four want it done.
 */
final class Sway {
    /** For how long whoever has come out at another door than they thought stands about and wonders, in ticks. */
    private static final int LOST = 100;

    private Sway() {
    }

    /** Whether it would go anywhere on foot if it were called. */
    static boolean walks(MobEntity who) {
        return who.getNavigation() instanceof MobNavigation && !who.isAiDisabled() && Mind.lets(who, Mind.Way.CALLED);
    }

    /** It stays where it is, and lifts no hand. */
    static void hold(MobEntity who, int ticks) {
        Mind.of(who).hold(ticks);
    }

    /** It goes there instead of where it wanted to, and to that very spot. */
    static void call(MobEntity who, Vec3d to, int ticks) {
        Mind.of(who).call(to, ticks, 0.6, null);
    }

    /** It is its own master again. */
    static void release(MobEntity who) {
        if (has(who)) {
            Mind.of(who).release();
        }
    }

    static boolean has(Entity who) {
        return Mind.busy(who);
    }

    /** It does not know any more whom it was after, nor what it came for. Whoever comes for something on an island remembers that after a while. */
    static void forget(MobEntity who) {
        if (who instanceof SleeplessEntity s) {
            s.pullAt(null);
        }
        who.setTarget(null);
        who.setAttacker(null);
        who.getNavigation().stop();
        if (who instanceof Comer) {
            Mind.of(who).forget(LOST);
        }
    }

    /** It finds itself there, on its feet and at rest. Whoever goes from one world into another is another one there; the one that has come out is returned, or null if nobody has. */
    static MobEntity move(MobEntity who, ServerWorld into, Vec3d to, float yaw) {
        if (Foes.boss(who) || !who.isAlive()) {
            return null;
        }
        release(who);
        who.removeAllPassengers();
        MobEntity there = who;
        if (into != who.getWorld()) {
            who.stopRiding();
            who.setVelocity(Vec3d.ZERO);
            who.fallDistance = 0.0F;
            there = (MobEntity)FabricDimensions.teleport(who, into, new TeleportTarget(to, Vec3d.ZERO, yaw, 0.0F));
        } else if (Mind.of(who).move(to)) {
            who.setYaw(yaw);
            who.setPitch(0.0F);
        }
        if (there != null) {
            there.setBodyYaw(yaw);
            there.setHeadYaw(yaw);
            forget(there);
        }
        return there;
    }
}
