package com.windykindy49.dreamrift.quiet;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.until;
import static com.windykindy49.dreamrift.quiet.DevQuiet.note;
import static com.windykindy49.dreamrift.quiet.DevQuiet.ow;

import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.guard.Comer;
import com.windykindy49.dreamrift.guard.Mind;
import com.windykindy49.dreamrift.quiet.entity.DropEntity;
import com.windykindy49.dreamrift.registry.ModEntities;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.village.VillagerProfession;

/** q4: whatever stands guard can keep whoever comes from what they came for, and neither knows the other: held, called away, turned back, made to forget, put to sleep, set down elsewhere. */
final class DevQuietMinds {
    static Duty duty;
    static final List<MobEntity> CAME = new ArrayList<>();
    static final List<Vec3d> WERE = new ArrayList<>();
    static MobEntity zombie;
    static PigEntity pig;
    static Vec3d there;

    private DevQuietMinds() {
    }

    private static Vec3d at(double x, double y, double z) {
        return Vec3d.ofBottomCenter(duty.island.here).add(x, y, z);
    }

    private static void come(double x, double z) {
        CAME.forEach(net.minecraft.entity.Entity::discard);
        CAME.clear();
        WERE.clear();
        ((Sleeper)duty.ward).depth = 95.0F;
        for (Hours.Who who : Hours.Who.values()) {
            // (the cat comes for nobody)
            if (who != Hours.Who.CAT) {
                MobEntity e = duty.send(who, new Duty.Gate(0, at(x + (who.ordinal() - 3) * 1.4, 0.0, z)), 0);
                CAME.add(e);
            }
        }
        mark();
    }

    /** Whether it can be got hold of in that way at all, as it says itself. */
    private static boolean may(MobEntity e, Mind.Way way) {
        return ((Comer)e).yields(way) > 0.0F;
    }

    /** Whether it comes for one who sleeps; the moth and the snail come for a garden, and have no business by a bed (q7 sees to them). */
    private static boolean sleepers(MobEntity e) {
        return !(e instanceof com.windykindy49.dreamrift.quiet.entity.MothEntity) && !(e instanceof com.windykindy49.dreamrift.quiet.entity.SnailEntity);
    }

    private static boolean all() {
        // (every one of them is asked, every time: some are there for a moment only)
        return CAME.stream().filter(e -> sleepers(e) && !(Mind.of(e).way() == null & came(e))).count() == 0L;
    }

    /** (Nobody is to wake of it: this is only a check.) */
    private static boolean kept(boolean what) {
        ((Sleeper)duty.ward).depth = 95.0F;
        return what;
    }

    /** It has got there; and one that has rung there and is no more has been there too. */
    private static boolean came(MobEntity e) {
        // (once is enough: some of them are there and off again all the time)
        if (is(e)) {
            BEEN.add(e.getUuid());
        }
        return BEEN.contains(e.getUuid());
    }

    private static final java.util.Set<java.util.UUID> BEEN = new java.util.HashSet<>();

    private static boolean is(MobEntity e) {
        return ((NightComer)e).there() || e instanceof com.windykindy49.dreamrift.quiet.entity.AlarmEntity a && (a.isRemoved() || a.state() != com.windykindy49.dreamrift.quiet.entity.AlarmEntity.RUNS);
    }

    private static void mark() {
        BEEN.clear();
        WERE.clear();
        CAME.forEach(e -> WERE.add(e.getPos()));
    }

    private static double bed(MobEntity e) {
        return Math.sqrt(e.squaredDistanceTo(duty.head()));
    }

    private static String name(MobEntity e) {
        return net.minecraft.registry.Registries.ENTITY_TYPE.getId(e.getType()).getPath();
    }

    static void script(MinecraftServer server) {
        BlockPos b = new BlockPos(2700, 150, 600);
        after(1, () -> {
            Duty.waits = true;
            Duty.probes = true;
            DevSelfTest.night();
            DevHouses.hold(ow, b, true);
            DevHouses.land(ow, b, 33);
            DevHouses.bed(ow, b);
            duty = null;
            DevHouses.sleeper(ow, b, false, VillagerProfession.FARMER);
        });
        after(6, () -> duty = Duty.probe(ow, Ward.by(ow, b.east(2), DevQuietWays.DevSelfTestPlayer.any(server))));
        until("the island is laid", 600, () -> duty.phase == Duty.READY);
        after(1, () -> {
            duty.phase = Duty.RUNS;
            duty.ticks = duty.ten + 10;
            come(0.0, 17.0);
            for (MobEntity e : CAME) {
                check(name(e) + " has come for whoever sleeps", e instanceof Comer c && c.wants() != null && c.wants().equals(duty.head()) && Mind.of(e) == c.mind() && Mind.of(e).way() == null && !c.there());
                check(name(e) + (may(e, Mind.Way.HELD) ? " can be held" : " cannot be held"), Mind.of(e).hold(100) == may(e, Mind.Way.HELD) && (!may(e, Mind.Way.HELD) || Mind.of(e).way() == Mind.Way.HELD && Mind.of(e).left() > 0));
            }
        });
        // ---- held
        after(30, () -> {
            for (int i = 0; i < CAME.size(); i++) {
                if (!may(CAME.get(i), Mind.Way.HELD)) {
                    continue;
                }
                check(name(CAME.get(i)) + " stays where it is held", CAME.get(i).getPos().distanceTo(WERE.get(i)) < 1.6);
                if (Mind.of(CAME.get(i)).way() == Mind.Way.HELD) {
                    check(name(CAME.get(i)) + ": what is weaker does not get it away", !Mind.of(CAME.get(i)).call(at(8.0, 0.0, 8.0), 50) && Mind.of(CAME.get(i)).way() == Mind.Way.HELD);
                }
                Mind.of(CAME.get(i)).release();
                check(name(CAME.get(i)) + " is let go of", Mind.of(CAME.get(i)).way() == null);
            }
            mark();
        });
        after(70, () -> {
            for (int i = 0; i < CAME.size(); i++) {
                check(name(CAME.get(i)) + " goes on to the bed after that", !sleepers(CAME.get(i)) || CAME.get(i).isRemoved() || bed(CAME.get(i)) < Math.max(2.6, WERE.get(i).distanceTo(duty.head()) - 2.0));
            }
            // ---- called away, to the side
            there = at(14.0, 0.0, 8.0);
            come(-2.0, 13.0);
            for (MobEntity e : CAME) {
                check(name(e) + " can be called", Mind.of(e).call(there, 300));
            }
        });
        after(240, () -> {
            kept(true);
            for (MobEntity e : CAME) {
                double far = e.getPos().distanceTo(there);
                check(name(e) + " goes where it is called, and stays there: " + far, far < 6.5 && !((NightComer)e).there());
                Mind.of(e).release();
            }
            // ---- turned back
            come(0.0, 9.0);
            for (MobEntity e : CAME) {
                Mind.of(e).turn(duty.head(), 90);
            }
        });
        after(80, () -> {
            for (int i = 0; i < CAME.size(); i++) {
                double now = bed(CAME.get(i)), was = WERE.get(i).distanceTo(duty.head());
                check(name(CAME.get(i)) + " goes away from what frightens it: from " + was + " to " + now, now > was + 1.0);
                check(name(CAME.get(i)) + " has not run off the rim", CAME.get(i).getY() > duty.island.here.getY() - 3.0);
            }
            // ---- made to forget
            come(0.0, 9.0);
            for (MobEntity e : CAME) {
                check(name(e) + (may(e, Mind.Way.LOST) ? " can be made to forget" : " does not forget"), Mind.of(e).forget(140) == may(e, Mind.Way.LOST));
            }
        });
        after(60, () -> {
            kept(true);
            for (MobEntity e : CAME) {
                if (may(e, Mind.Way.LOST)) {
                    check(name(e) + " does not know what it came for", Mind.of(e).way() == Mind.Way.LOST && !((NightComer)e).there());
                }
            }
        });
        until("they remember after a while, and all of them get there", 700, () -> kept(all()));
        after(1, () -> {
            // ---- put to sleep, and struck
            come(0.0, 9.0);
            for (MobEntity e : CAME) {
                boolean may = may(e, Mind.Way.ASLEEP), ok = Mind.of(e).lull(120);
                check(name(e) + (may ? " can be put to sleep" : " does not sleep"), may ? (ok || e instanceof DropEntity d && d.airborne()) && (!ok || Mind.of(e).way() == Mind.Way.ASLEEP) : !ok);
            }
        });
        after(30, () -> {
            for (int i = 0; i < CAME.size(); i++) {
                MobEntity e = CAME.get(i);
                if (Mind.of(e).way() == Mind.Way.ASLEEP) {
                    Vec3d was = WERE.get(i);
                    check(name(e) + " sleeps where it is", Math.hypot(e.getX() - was.x, e.getZ() - was.z) < 1.6 && !((NightComer)e).there());
                    e.damage(duty.world.getDamageSources().genericKill(), 0.5F);
                    check(name(e) + " wakes of a blow", Mind.of(e).way() != Mind.Way.ASLEEP);
                }
            }
            // ---- set down elsewhere
            come(0.0, 9.0);
            there = at(-13.0, 0.0, -9.0);
            for (MobEntity e : CAME) {
                check(name(e) + " can be set down elsewhere", Mind.of(e).move(there) && e.getPos().distanceTo(there) < 0.1);
            }
        });
        until("and all of them find their way from there", 700, () -> kept(all()));
        after(1, () -> {
            CAME.stream().filter(e -> sleepers(e) && !came(e)).forEach(e -> note(name(e) + " has not: it is at " + e.getPos().subtract(Vec3d.ofBottomCenter(duty.island.here)) + ", " + bed(e) + " from the bed, how " + ((NightComer)e).stride().how() + ", on ground "
                + e.isOnGround() + ", removed " + e.isRemoved() + ", mind " + Mind.of(e).way() + ", field " + duty.field(Field.Gait.FOOT).far(((NightComer)e).stride().spot(duty.island))));
            CAME.forEach(net.minecraft.entity.Entity::discard);
            // ---- and the same with a creature that knows nothing of all this
            pig = EntityType.PIG.create(ow);
            pig.refreshPositionAndAngles(b.getX() + 8.5, b.getY(), b.getZ() + 8.5, 0.0F, 0.0F);
            pig.setAiDisabled(true);
            ow.spawnEntity(pig);
            zombie = EntityType.ZOMBIE.create(ow);
            zombie.refreshPositionAndAngles(b.getX() + 0.5, b.getY(), b.getZ() + 12.5, 0.0F, 0.0F);
            zombie.setPersistent();
            ow.spawnEntity(zombie);
            zombie.setTarget(pig);
            check("a zombie wants whom it is after", Mind.of(zombie).wants() != null && Mind.of(zombie).wants().distanceTo(pig.getPos()) < 0.1);
            check("it can be held like anybody", Mind.of(zombie).hold(60));
        });
        after(40, () -> {
            check("and stays there: " + zombie.getPos().subtract(Vec3d.ofBottomCenter(b)), zombie.getPos().distanceTo(Vec3d.ofBottomCenter(b.add(0, 0, 12))) < 0.6);
            there = Vec3d.ofBottomCenter(b.add(-8, 0, 10));
            Mind.of(zombie).release();
            check("it can be called", Mind.of(zombie).call(there, 160));
        });
        after(130, () -> check("and comes: " + zombie.getPos().distanceTo(there), zombie.getPos().distanceTo(there) < 2.4));
        after(60, () -> {
            check("after that it is its own again", Mind.of(zombie).way() == null && zombie.goalSelector != null);
            Mind.of(zombie).lull(100);
            check("it can be put to sleep", Mind.of(zombie).way() == Mind.Way.ASLEEP);
            zombie.discard();
            pig.discard();
            MobEntity great = ModEntities.NIGHT_TERROR.create(ow);
            check("a boss lets nobody meddle", great != null && !Mind.of(great).hold(50) && !Mind.of(great).call(there, 50) && !Mind.of(great).turn(there, 50) && !Mind.of(great).forget(50) && !Mind.of(great).lull(50) && !Mind.of(great).move(there));
            duty.over();
            Duty.waits = false;
            Duty.probes = false;
            note("the minds have been seen to");
        });
    }
}
