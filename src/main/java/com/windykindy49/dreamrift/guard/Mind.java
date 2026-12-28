package com.windykindy49.dreamrift.guard;

import com.windykindy49.dreamrift.core.Slumber;
import com.windykindy49.dreamrift.entity.SleeplessEntity;
import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.NoPenaltyTargeting;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * What goes on in the head of whoever comes for something, as far as others can meddle with it. Five things can be done to it, each for so many ticks, and it can be set down elsewhere. Of two
 * things done to it at once the stronger holds, and the stronger is the one named later in {@link Way}; the same done again only makes it last. A boss lets nobody meddle.
 *
 * <pre>
 *   Mind.of(mob).hold(40);                    a thread, an embrace, a look: it stays where it is
 *   Mind.of(mob).call(place, 100);            it goes there instead, and waits there
 *   Mind.of(mob).turn(place, 60);             it goes away from there
 *   Mind.of(mob).forget(200);                 it does not know any more what it came for, and strays about
 *   Mind.of(mob).lull(300);                   it falls asleep where it stands, and wakes of a blow
 *   Mind.of(mob).move(place);                 it finds itself there, and begins its way anew
 *   Mind.of(mob).leave();                     it goes for good, and leaves what it leaves
 * </pre>
 *
 * Each of them says whether it has worked. What it is after, {@link #wants}; what is being done to it, {@link #way}, and for how long yet, {@link #left}.
 */
public final class Mind {
    /** What can be done to it, from the weakest to the strongest. */
    public enum Way {
        /** It has forgotten what it came for. */
        LOST,
        /** It goes where something calls it. */
        CALLED,
        /** It goes away from something. */
        TURNED,
        /** It cannot get away from where it is. */
        HELD,
        /** It sleeps. */
        ASLEEP
    }

    /** The minds of those that have none to show: creatures of the game itself, and of others. */
    private static final Map<MobEntity, Mind> LENT = new WeakHashMap<>();

    private final MobEntity who;
    private final Comer how;
    private Way way;
    private int left, aimFor;
    private Supplier<Vec3d> about;
    private Vec3d aim, stood;
    /** How near it goes to where it is called to, in blocks; and what it looks at when it is there: null for the place itself. */
    private double near = NEAR;
    private Vec3d look;
    private static final double NEAR = 1.7;

    /** For one of those who come: made once, together with the creature. */
    public Mind(MobEntity who, Comer how) {
        this.who = who;
        this.how = how;
    }

    /** The mind of any creature: its own if it is a {@link Comer}, and otherwise one that is lent to it, through which the same can be done to it. */
    public static Mind of(MobEntity who) {
        return who instanceof Comer c ? c.mind() : LENT.computeIfAbsent(who, w -> new Mind(w, new Lent(w)));
    }

    /** Whether something is being done to this one just now. (Nobody is lent a mind only to be asked.) */
    public static boolean busy(Entity e) {
        if (!(e instanceof MobEntity m)) {
            return false;
        }
        Mind mind = m instanceof Comer c ? c.mind() : LENT.get(m);
        return mind != null && mind.way != null;
    }

    /** Whether this can be done to this one at all just now: nobody takes hold of a draught, nor of a drop while it is in the air. */
    public static boolean lets(LivingEntity e, Way way) {
        return e.isAlive() && !Foes.boss(e) && (!(e instanceof Comer c) || c.yields(way) > 0.0F);
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (!LENT.isEmpty()) {
                for (Mind m : new ArrayList<>(LENT.values())) {
                    if (m.who.isRemoved() || m.way() != Way.ASLEEP && !m.tick()) {
                        ((Lent)m.how).free();
                        LENT.remove(m.who);
                    }
                }
            }
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> LENT.clear());
    }

    // ------------------------------------------------------------------------------------------------ what one can ask

    /** What it has come for, or whom it is after: where that is; null if nothing. */
    public Vec3d wants() {
        return this.how.wants();
    }

    /** What is being done to it now, or null if it goes about its own business. */
    public Way way() {
        return Slumber.sleeps(this.who) ? Way.ASLEEP : this.way;
    }

    /** For how many ticks yet. */
    public int left() {
        return this.way == null ? 0 : this.left;
    }

    // ------------------------------------------------------------------------------------------------ what one can do

    /** It stays where it is. */
    public boolean hold(int ticks) {
        return this.sway(Way.HELD, ticks, null);
    }

    /** It goes there instead of where it wanted to, and stays there. */
    public boolean call(Vec3d to, int ticks) {
        return this.call(to, ticks, NEAR, null);
    }

    /** The same, and to the very spot, no farther from it than so; and when it is there it has its eyes on something else, if there is anything to look at. */
    public boolean call(Vec3d to, int ticks, double near, Vec3d at) {
        return this.sway(Way.CALLED, ticks, () -> to) && this.minds(near, at);
    }

    /** It goes after this, wherever that goes. */
    public boolean call(Entity after, int ticks) {
        return this.sway(Way.CALLED, ticks, () -> after.isRemoved() || after.getWorld() != this.who.getWorld() ? null : after.getPos()) && this.minds(NEAR, null);
    }

    private boolean minds(double near, Vec3d at) {
        this.near = near;
        this.look = at;
        return true;
    }

    /** It goes away from there. */
    public boolean turn(Vec3d from, int ticks) {
        return this.sway(Way.TURNED, ticks, () -> from);
    }

    /** It does not know any more what it came for. */
    public boolean forget(int ticks) {
        return this.sway(Way.LOST, ticks, null);
    }

    /** It falls asleep. A blow wakes it, as it wakes everybody. */
    public boolean lull(int ticks) {
        int n = Math.round(ticks * this.how.yields(Way.ASLEEP));
        if (n <= 0 || !this.who.isAlive() || Foes.boss(this.who) || Slumber.sleeps(this.who)) {
            return false;
        }
        Slumber.sleep(this.who, n);
        this.how.stays();
        return Slumber.sleeps(this.who);
    }

    /** It finds itself there. */
    public boolean move(Vec3d to) {
        if (!this.who.isAlive() || Foes.boss(this.who)) {
            return false;
        }
        this.who.stopRiding();
        this.who.setVelocity(Vec3d.ZERO);
        this.who.fallDistance = 0.0F;
        this.who.refreshPositionAfterTeleport(to.x, to.y, to.z);
        this.who.getNavigation().stop();
        this.aim = null;
        this.how.moved();
        return true;
    }

    /** Whether it is somebody's, or has something about it that is: then it does not simply vanish. Those who come for something are nobody's, and nor are the Sleepless, unless one has a name. */
    public boolean belongs() {
        return this.how instanceof Lent && (this.who.hasCustomName() || !(this.who instanceof SleeplessEntity) && (this.who.isPersistent() || this.who.cannotDespawn()));
    }

    /** It goes for good, without a blow. (Whether it {@link #belongs} to anybody is for whoever sends it away to ask.) */
    public boolean leave() {
        if (!this.who.isAlive() || Foes.boss(this.who)) {
            return false;
        }
        this.release();
        this.how.leaves();
        return true;
    }

    /** It comes to itself, whatever has been done to it. */
    public void release() {
        this.way = null;
        this.left = 0;
        this.about = null;
        this.aim = null;
    }

    private boolean sway(Way way, int ticks, Supplier<Vec3d> about) {
        int n = Math.round(ticks * this.how.yields(way));
        Way now = this.way();
        if (n <= 0 || !this.who.isAlive() || Foes.boss(this.who) || now != null && now.ordinal() > way.ordinal()) {
            return false;
        }
        if (now != way) {
            this.left = 0;
            this.aim = null;
            this.who.setTarget(null);
            this.who.getNavigation().stop();
        }
        this.way = way;
        this.about = about;
        this.left = Math.max(this.left, n);
        return true;
    }

    // ------------------------------------------------------------------------------------------------ for the creature itself

    /** Once a tick, and before anything it does of itself: true if it is kept from its own business. What it does instead is done here. (Asleep it is not asked at all.) */
    public boolean tick() {
        if (this.way == null) {
            return false;
        }
        Vec3d at = this.about == null ? null : this.about.get();
        if (--this.left < 0 || at == null && this.about != null) {
            this.release();
            return false;
        }
        this.who.setTarget(null);
        Vec3d here = this.who.getPos();
        switch (this.way) {
            case CALLED -> {
                double dx = here.x - at.x, dz = here.z - at.z;
                if (dx * dx + dz * dz < this.near * this.near && Math.abs(here.y - at.y) < NEAR) {
                    this.how.stays();
                    Vec3d eyes = this.look == null ? at.add(0.0, 0.5, 0.0) : this.look;
                    this.who.getLookControl().lookAt(eyes.x, eyes.y, eyes.z);
                } else {
                    this.how.heads(at, 1.0);
                }
            }
            case TURNED -> {
                Vec3d off = new Vec3d(here.x - at.x, 0.0, here.z - at.z);
                double far = off.length();
                if (this.aim == null || --this.aimFor <= 0) {
                    // (in a room the straight way off ends in a corner: whoever has got no farther looks for a way out)
                    Vec3d out = this.aim != null && this.stood != null && here.squaredDistanceTo(this.stood) < 1.0 ? this.out(at) : null;
                    double a = far < 0.01 ? this.who.getRandom().nextDouble() * 6.283 : MathHelper.atan2(off.z, off.x) + (this.who.getRandom().nextDouble() - 0.5) * 0.7;
                    this.aim = out != null ? out : here.add(Math.cos(a) * 7.0, 0.0, Math.sin(a) * 7.0);
                    this.aimFor = out != null ? 70 : 25;
                    this.stood = here;
                }
                this.how.heads(this.aim, 1.25);
            }
            case LOST -> {
                if (this.aim == null || --this.aimFor <= 0) {
                    double a = this.who.getRandom().nextDouble() * 6.283, r = 2.0 + this.who.getRandom().nextDouble() * 5.0;
                    this.aim = here.add(Math.cos(a) * r, 0.0, Math.sin(a) * r);
                    this.aimFor = 40 + this.who.getRandom().nextInt(50);
                }
                if (this.aimFor < 18 || here.squaredDistanceTo(this.aim) < 1.0) {
                    this.how.stays();
                } else {
                    this.how.heads(this.aim, 0.65);
                }
            }
            default -> this.how.stays();
        }
        return true;
    }

    /** Somewhere farther off from there that it can get to on its feet; null if it finds nothing of the kind. */
    private Vec3d out(Vec3d from) {
        if (!(this.who instanceof PathAwareEntity walker)) {
            return null;
        }
        for (int i = 0; i < 10; i++) {
            Vec3d to = NoPenaltyTargeting.findFrom(walker, 16, 6, from);
            if (to == null || to.squaredDistanceTo(from) < walker.squaredDistanceTo(from) + 9.0) {
                continue;
            }
            Path way = walker.getNavigation().findPathTo(to.x, to.y, to.z, 1);
            if (way != null && way.reachesTarget()) {
                return to;
            }
        }
        return null;
    }

    /** How the same is done to a creature that knows nothing of all this: it walks (or flies, or swims) as it can, and has no will of its own meanwhile. */
    private record Lent(MobEntity who) implements Comer {
        private static final Goal.Control[] WILL = {Goal.Control.MOVE, Goal.Control.JUMP, Goal.Control.LOOK, Goal.Control.TARGET};

        private void will(boolean its) {
            for (Goal.Control c : WILL) {
                this.who.goalSelector.setControlEnabled(c, its);
                this.who.targetSelector.setControlEnabled(c, its);
            }
        }

        void free() {
            if (!this.who.isRemoved()) {
                this.will(true);
            }
        }

        /** It does nothing of its own accord. One of the Sleepless that slides through walls to something is on its feet again; and whoever was about to go off thinks better of it. */
        private void still() {
            this.will(false);
            if (this.who instanceof SleeplessEntity s) {
                s.onFoot();
            } else if (this.who instanceof CreeperEntity c && !c.isIgnited()) {
                c.setFuseSpeed(-1);
            }
        }

        @Override
        public Vec3d wants() {
            return this.who.getTarget() == null ? null : this.who.getTarget().getPos();
        }

        @Override
        public boolean there() {
            return this.who.getTarget() != null && this.who.isInAttackRange(this.who.getTarget());
        }

        @Override
        public Mind mind() {
            return Mind.of(this.who);
        }

        @Override
        public float yields(Way way) {
            return way == Way.ASLEEP && Slumber.immune(this.who) ? 0.0F : 1.0F;
        }

        @Override
        public void heads(Vec3d to, double pace) {
            this.still();
            if (this.who.age % 8 == 0 || this.who.getNavigation().isIdle()) {
                // (to the very spot: left to itself it would think a block off near enough)
                this.who.getNavigation().startMovingAlong(this.who.getNavigation().findPathTo(BlockPos.ofFloored(to), 0), pace);
            }
        }

        @Override
        public void stays() {
            this.still();
            this.who.getNavigation().stop();
            this.who.setVelocity(this.who.getVelocity().multiply(0.2, 1.0, 0.2));
        }

        @Override
        public void leaves() {
            this.who.discard();
        }
    }
}
