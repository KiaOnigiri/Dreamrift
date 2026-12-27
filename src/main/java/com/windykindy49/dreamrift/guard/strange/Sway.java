package com.windykindy49.dreamrift.guard.strange;

import com.windykindy49.dreamrift.entity.SleeplessEntity;
import com.windykindy49.dreamrift.guard.Foes;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.dimension.v1.FabricDimensions;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.pathing.MobNavigation;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.TeleportTarget;

/**
 * What the strange ones do to whoever comes: to call them, to hold them, to have them forget what they came for, to set them down somewhere else. All of it is here and nowhere else in this package. While it is
 * being done to somebody they have no will of their own; and nobody meddles with a boss.
 */
final class Sway {
    private static final Goal.Control[] WILL = {Goal.Control.MOVE, Goal.Control.JUMP, Goal.Control.LOOK, Goal.Control.TARGET};
    private static final Map<MobEntity, Sway> ALL = new HashMap<>();

    private final MobEntity who;
    private int left;
    /** Where they are called to; null if they are only held. */
    private Vec3d to;

    private Sway(MobEntity who) {
        this.who = who;
    }

    static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (!ALL.isEmpty()) {
                for (Sway s : new ArrayList<>(ALL.values())) {
                    if (s.who.isRemoved() || !s.who.isAlive() || --s.left < 0) {
                        s.let();
                    } else {
                        s.tick();
                    }
                }
            }
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> ALL.clear());
    }

    private static Sway of(MobEntity who, int ticks) {
        Sway s = ALL.computeIfAbsent(who, Sway::new);
        s.left = ticks;
        return s;
    }

    /** Whether it would go anywhere on foot if it were called. */
    static boolean walks(MobEntity who) {
        return who.getNavigation() instanceof MobNavigation && !who.isAiDisabled();
    }

    /** It stays where it is, and lifts no hand. */
    static void hold(MobEntity who, int ticks) {
        if (!Foes.boss(who)) {
            of(who, ticks).to = null;
        }
    }

    /** It goes there instead of where it wanted to. */
    static void call(MobEntity who, Vec3d to, int ticks) {
        if (!Foes.boss(who)) {
            of(who, ticks).to = to;
        }
    }

    /** It is its own master again. */
    static void release(MobEntity who) {
        Sway s = ALL.get(who);
        if (s != null) {
            s.let();
        }
    }

    static boolean has(Entity who) {
        return who instanceof MobEntity && ALL.containsKey(who);
    }

    /** It does not know any more whom it was after, nor what it came for. */
    static void forget(MobEntity who) {
        if (who instanceof SleeplessEntity s) {
            s.pullAt(null);
        }
        who.setTarget(null);
        who.setAttacker(null);
        who.getNavigation().stop();
    }

    /** It finds itself there, on its feet and at rest. Whoever goes from one world into another is another one there; the one that has come out is returned, or null if nobody has. */
    static MobEntity move(MobEntity who, ServerWorld into, Vec3d to, float yaw) {
        if (Foes.boss(who) || !who.isAlive()) {
            return null;
        }
        release(who);
        who.stopRiding();
        who.removeAllPassengers();
        who.setVelocity(Vec3d.ZERO);
        who.fallDistance = 0.0F;
        MobEntity there = who;
        if (into != who.getWorld()) {
            there = (MobEntity)FabricDimensions.teleport(who, into, new TeleportTarget(to, Vec3d.ZERO, yaw, 0.0F));
        } else {
            who.refreshPositionAndAngles(to.x, to.y, to.z, yaw, 0.0F);
        }
        if (there != null) {
            there.setBodyYaw(yaw);
            there.setHeadYaw(yaw);
            forget(there);
        }
        return there;
    }

    private void tick() {
        this.will(false);
        this.who.setTarget(null);
        if (this.to == null || this.who.squaredDistanceTo(this.to) < 0.36) {
            this.who.getNavigation().stop();
            this.who.setVelocity(this.who.getVelocity().multiply(0.2, 1.0, 0.2));
        } else if (this.who.age % 8 == 0 || this.who.getNavigation().isIdle()) {
            // (to the very spot: left to itself it would think a block off near enough)
            this.who.getNavigation().startMovingAlong(this.who.getNavigation().findPathTo(BlockPos.ofFloored(this.to), 0), 1.0);
        }
    }

    private void will(boolean its) {
        for (Goal.Control c : WILL) {
            this.who.goalSelector.setControlEnabled(c, its);
            this.who.targetSelector.setControlEnabled(c, its);
        }
    }

    private void let() {
        ALL.remove(this.who);
        if (!this.who.isRemoved()) {
            this.will(true);
        }
    }
}
