package com.windykindy49.dreamrift.guard.kept;

import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.entity.DreamMothEntity;
import com.windykindy49.dreamrift.entity.SleeplessEntity;
import com.windykindy49.dreamrift.guard.Mind;
import com.windykindy49.dreamrift.guard.shade.Tales;
import com.windykindy49.dreamrift.registry.ModParticles;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;

/**
 * Those who come for something that is kept for one night: how they get to it, how much of it each of them carries off, and what becomes of that. Whoever has got hold of a piece makes off with it; and whoever is
 * stopped on the way has it no longer: it goes back where it belongs, by itself.
 */
final class Comers {
    /** What they come for. */
    interface Prize {
        /** Where it is, for whoever puts out a hand for it. */
        Vec3d at();

        int left();

        /** Takes so much of it away, or as much as there is; says how much that was. */
        int takes(int n);

        /** So much of it has come back. */
        void back(int n);

        /** What is seen of a piece that is on its way. */
        ParticleEffect spark();

        /** What is heard while somebody is at it, when they have got something, and when that has come back. */
        default SoundEvent heardPicking() {
            return KeptThings.PICKS;
        }

        default SoundEvent heardTaken() {
            return KeptThings.TAKEN;
        }

        default SoundEvent heardBack() {
            return KeptThings.BACK;
        }
    }

    /** How far they carry it before they are gone, in blocks, and how long they have for that, in ticks. */
    private static final double OFF = 34.0;
    private static final int GIVES_UP = 700;

    private static final class One {
        private final MobEntity e;
        /** What it has come for, as it sees that. */
        private final Prize p;
        /** How much of it is a handful, and for how long it takes hold of that, in ticks. */
        private final int much, takes;
        private int hands, load, goes;
        private BlockPos off;
        private Vec3d last;

        private One(MobEntity e, Prize p, int much, int takes) {
            this.e = e;
            this.p = p;
            this.much = much;
            this.takes = takes;
            this.last = e.getPos();
        }
    }

    private final List<One> all = new ArrayList<>();
    /** All who lead somebody to something, wherever that is: two flowers may be open in one night, and a star may lie beside them. */
    private static final Set<Comers> LEAD = Collections.newSetFromMap(new WeakHashMap<>());
    /** For so many ticks they are still led of whom nobody has asked meanwhile. */
    private static final int ASKED = 400;
    private long asked;

    /** Whether somebody still knows what this one has come for. When the world was shut in the middle of it, nobody does any more. */
    static boolean led(MobEntity e) {
        long now = e.getWorld().getTime();
        return LEAD.stream().anyMatch(c -> Math.abs(now - c.asked) <= ASKED && c.all.stream().anyMatch(o -> o.e == e));
    }

    /** One of them that nobody leads any more, for the world was shut while it was on its way, has nothing to look for here. Asked by itself, for as long as it is about. */
    static void forgets(MobEntity e) {
        if (e.age > ASKED && e.age % 40 == 0 && !e.isRemoved() && e.getWorld() instanceof ServerWorld w && !led(e)) {
            gone(w, e);
        }
    }

    int here() {
        return this.all.size();
    }

    /** How much of it they have about them just now. */
    int carried() {
        return this.all.stream().mapToInt(o -> o.load).sum();
    }

    int loaded() {
        return (int)this.all.stream().filter(o -> o.load > 0).count();
    }

    List<MobEntity> mobs() {
        return this.all.stream().map(o -> o.e).toList();
    }

    // ------------------------------------------------------------------------------------------------ they come

    /** So much higher or lower than what it comes for one comes out of the dark, if there is ground there; and so much, if there is none and it goes up through the air as others go through a meadow. */
    private static final double LEVEL = 14.0, CLIMBS = 80.0;

    /** Somebody of this kind comes out of the dark, so far from here; null if there is no ground there to come over. {@code climbs}: a tower is nothing to it. */
    static <T extends MobEntity> T out(ServerWorld w, EntityType<T> type, Vec3d to, double near, double far, boolean climbs) {
        for (int tries = 0; tries < 30; tries++) {
            double a = w.random.nextDouble() * Math.PI * 2.0, r = near + w.random.nextDouble() * (far - near);
            BlockPos column = BlockPos.ofFloored(to.x + Math.cos(a) * r, to.y, to.z + Math.sin(a) * r);
            if (!Ground.lies(w, column)) {
                continue;
            }
            BlockPos at = w.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, column);
            if (Math.abs(at.getY() - to.y) > (climbs && tries >= 15 ? CLIMBS : LEVEL) || !w.getFluidState(at).isEmpty() || !w.getFluidState(at.down()).isEmpty() || w.isPlayerInRange(at.getX(), at.getY(), at.getZ(), 7.0)) {
                continue;
            }
            T e = type.create(w);
            if (e == null) {
                return null;
            }
            e.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, w.random.nextFloat() * 360.0F, 0.0F);
            e.initialize(w, w.getLocalDifficulty(at), SpawnReason.EVENT, null, null);
            if (!(e instanceof DreamMothEntity)) {
                e.setPersistent();
            }
            w.spawnEntity(e);
            w.spawnParticles(ModParticles.NIGHT_DUST, e.getX(), e.getBodyY(0.5), e.getZ(), 12, 0.3, 0.5, 0.3, 0.02);
            return e;
        }
        return null;
    }

    /** One who goes straight to it on foot, through whatever there is. */
    boolean walks(ServerWorld w, EntityType<? extends SleeplessEntity> type, Prize p, int much, int takes) {
        SleeplessEntity s = out(w, type, p.at(), 20.0, 27.0, true);
        if (s == null) {
            return false;
        }
        s.pullAt(BlockPos.ofFloored(p.at()));
        this.all.add(new One(s, p, much, takes));
        return true;
    }

    /** One who flutters about it, and sips. */
    boolean flies(ServerWorld w, EntityType<? extends DreamMothEntity> type, Prize p, int takes) {
        DreamMothEntity m = out(w, type, p.at(), 14.0, 20.0, false);
        if (m == null) {
            return false;
        }
        m.lured(BlockPos.ofFloored(p.at()));
        this.all.add(new One(m, p, 1, takes));
        return true;
    }

    /** One who comes through the air, circles over it so long, and swoops down on it. */
    boolean swoops(ServerWorld w, EntityType<? extends HungryPhantomEntity> type, Prize p, int much, int circles) {
        double a = w.random.nextDouble() * Math.PI * 2.0;
        BlockPos from = BlockPos.ofFloored(p.at().add(Math.cos(a) * 26.0, 17.0 + w.random.nextInt(5), Math.sin(a) * 26.0));
        HungryPhantomEntity f = Ground.lies(w, from) && !w.isOutOfHeightLimit(from) ? type.create(w) : null;
        if (f == null) {
            return false;
        }
        f.refreshPositionAndAngles(from.getX() + 0.5, from.getY(), from.getZ() + 0.5, (float)Math.toDegrees(a) + 90.0F, 0.0F);
        f.initialize(w, w.getLocalDifficulty(from), SpawnReason.EVENT, null, null);
        f.setPersistent();
        f.flies(p.at().add(0.0, 10.0, 0.0), 0.4);
        w.spawnEntity(f);
        this.all.add(new One(f, p, much, circles));
        return true;
    }

    // ------------------------------------------------------------------------------------------------ five ticks

    void tick(ServerWorld w, Prize at) {
        this.asked = w.getTime();
        LEAD.add(this);
        if (w.getTime() % 100L < 5L) {
            this.strays(w, at);
        }
        for (One o : List.copyOf(this.all)) {
            Prize p = o.p;
            if (o.e.isRemoved() || !o.e.isAlive()) {
                this.all.remove(o);
                if (o.load > 0 && !o.e.isAlive()) {
                    this.returns(w, p, o.last, o.load);
                }
                continue;
            }
            o.last = o.e.getPos().add(0.0, o.e.getHeight() * 0.5, 0.0);
            if (Tales.listens(o.e) || Mind.busy(o.e)) {
                // (somebody tells it a story, or has hold of it, or has called it away: it has something else in its head than what it came for)
                o.hands = 0;
                continue;
            }
            if (o.e instanceof SleeplessEntity s) {
                this.walker(w, p, o, s);
            } else if (o.e instanceof DreamMothEntity m) {
                this.moth(w, p, o, m);
            } else if (o.e instanceof HungryPhantomEntity f) {
                this.phantom(w, p, o, f);
            }
        }
    }

    /** Whoever has come for it while somebody else led the game is sent away: what they are after nobody knows any more. (Whoever has come for the next flower is none of its business.) */
    private void strays(ServerWorld w, Prize p) {
        BlockPos at = BlockPos.ofFloored(p.at());
        for (MobEntity e : w.getEntitiesByClass(MobEntity.class, Box.of(p.at(), 100.0, 60.0, 100.0), e -> e instanceof HungryPhantomEntity || e instanceof SleeplessEntity s && s.pulls() && (s.pullsAt(at) || s instanceof SackThiefEntity || s instanceof DuskHareEntity))) {
            if (!led(e)) {
                gone(w, e);
            }
        }
    }

    private void phantom(ServerWorld w, Prize p, One o, HungryPhantomEntity f) {
        Vec3d at = p.at();
        o.goes += 5;
        if (o.off == null && (o.load > 0 || p.left() <= 0)) {
            double a = w.random.nextDouble() * Math.PI * 2.0;
            o.off = BlockPos.ofFloored(at.x + Math.cos(a) * OFF, at.y + 22.0, at.z + Math.sin(a) * OFF);
            o.goes = 0;
        }
        if (o.off != null) {
            f.flies(o.off.toCenterPos(), 0.36);
            if (o.load > 0) {
                w.spawnParticles(p.spark(), o.last.x, o.last.y, o.last.z, 2, 0.3, 0.1, 0.3, 0.01);
            }
            if (f.squaredDistanceTo(at) > (OFF - 5.0) * (OFF - 5.0) || o.goes > GIVES_UP) {
                gone(w, f);
                this.all.remove(o);
            }
            return;
        }
        if (o.hands < o.takes) {
            double a = o.goes * 0.045 + f.getId();
            f.flies(at.add(Math.cos(a) * 9.0, 9.0 + Math.sin(a * 0.7) * 1.5, Math.sin(a) * 9.0), 0.40);
            o.hands += 5;
            if (o.hands >= o.takes) {
                o.goes = 0;
                w.playSound(null, f.getX(), f.getY(), f.getZ(), SoundEvents.ENTITY_PHANTOM_SWOOP, SoundCategory.HOSTILE, 8.0F, 0.95F + w.random.nextFloat() * 0.1F);
            }
            return;
        }
        f.flies(at, 0.62);
        if (f.squaredDistanceTo(at) < 3.4) {
            o.load = p.takes(o.much);
            w.playSound(null, at.x, at.y, at.z, SoundEvents.ENTITY_PHANTOM_BITE, SoundCategory.HOSTILE, 0.8F, 1.0F);
            w.playSound(null, at.x, at.y, at.z, p.heardTaken(), SoundCategory.HOSTILE, 1.0F, 0.95F + w.random.nextFloat() * 0.1F);
        } else if (o.goes > 200) {
            // (it has been thrown off its course: once more round)
            o.hands = 0;
        }
    }

    private void walker(ServerWorld w, Prize p, One o, SleeplessEntity s) {
        // (somebody else may have called it aside meanwhile)
        BlockPos bound = o.off != null ? o.off : BlockPos.ofFloored(p.at());
        if (!s.pullsAt(bound)) {
            s.pullAt(bound);
        }
        if (o.off != null) {
            o.goes += 5;
            s.pulling(o.off.toCenterPos());
            if (o.load > 0) {
                w.spawnParticles(p.spark(), o.last.x, o.last.y + 0.2, o.last.z, 2, 0.2, 0.25, 0.2, 0.01);
            }
            if (s.squaredDistanceTo(p.at()) > (OFF - 4.0) * (OFF - 4.0) || o.goes > GIVES_UP) {
                gone(w, s);
                this.all.remove(o);
            }
            return;
        }
        if (p.left() <= 0) {
            this.sends(w, p, o, s);
            return;
        }
        int how = s.pulling(p.at());
        if (how != 2) {
            o.hands = 0;
            return;
        }
        o.hands += 5;
        if (o.hands % 20 == 5) {
            w.playSound(null, o.last.x, o.last.y, o.last.z, p.heardPicking(), SoundCategory.HOSTILE, 0.7F, 0.9F + w.random.nextFloat() * 0.2F);
        }
        if (o.hands >= o.takes) {
            o.load = p.takes(o.much);
            if (s instanceof SackThiefEntity t) {
                t.loads(o.load > 0);
            }
            w.playSound(null, o.last.x, o.last.y, o.last.z, p.heardTaken(), SoundCategory.HOSTILE, 1.0F, 0.95F + w.random.nextFloat() * 0.1F);
            this.sends(w, p, o, s);
        }
    }

    /** It makes off, away from where it was, with what it has got. */
    private void sends(ServerWorld w, Prize p, One o, SleeplessEntity s) {
        double a = w.random.nextDouble() * Math.PI * 2.0;
        BlockPos column = BlockPos.ofFloored(p.at().x + Math.cos(a) * OFF, p.at().y, p.at().z + Math.sin(a) * OFF);
        BlockPos to = Ground.lies(w, column) ? w.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, column) : column;
        o.off = Math.abs(to.getY() - p.at().y) > 16.0 ? column : to;
        s.pullAt(o.off);
    }

    private void moth(ServerWorld w, Prize p, One o, DreamMothEntity m) {
        if (p.left() <= 0) {
            this.all.remove(o);
            m.lured(null);
            return;
        }
        m.lured(BlockPos.ofFloored(p.at()));
        if (m.squaredDistanceTo(p.at()) < 9.0) {
            o.hands += 5;
            if (o.hands >= o.takes) {
                o.hands = 0;
                p.takes(1);
                w.spawnParticles(p.spark(), o.last.x, o.last.y, o.last.z, 6, 0.1, 0.1, 0.1, 0.02);
                w.playSound(null, o.last.x, o.last.y, o.last.z, KeptThings.SIPS, SoundCategory.NEUTRAL, 0.6F, 1.0F + w.random.nextFloat() * 0.2F);
            }
        }
    }

    /** What somebody had flies back to where it was. */
    private void returns(ServerWorld w, Prize p, Vec3d from, int load) {
        p.back(load);
        Vec3d to = p.at();
        int n = (int)Math.min(40.0, 6.0 + to.distanceTo(from) * 1.5);
        for (int i = 0; i <= n; i++) {
            double k = i / (double)n;
            Vec3d at = from.lerp(to, k).add(0.0, Math.sin(k * Math.PI) * 1.4, 0.0);
            w.spawnParticles(p.spark(), at.x, at.y, at.z, 1, 0.03, 0.03, 0.03, 0.0);
        }
        w.playSound(null, to.x, to.y, to.z, p.heardBack(), SoundCategory.BLOCKS, 1.0F, 0.95F + w.random.nextFloat() * 0.1F);
    }

    static void gone(ServerWorld w, MobEntity e) {
        w.spawnParticles(ModParticles.NIGHT_DUST, e.getX(), e.getBodyY(0.5), e.getZ(), 12, 0.3, 0.5, 0.3, 0.02);
        e.discard();
    }

    /** It is morning, or there is nothing left to come for: they are gone, and what they had about them is where it was. */
    void off(ServerWorld w) {
        for (One o : List.copyOf(this.all)) {
            if (o.load > 0) {
                this.returns(w, o.p, o.last, o.load);
            }
            if (o.e instanceof DreamMothEntity m) {
                m.lured(null);
            } else if (!o.e.isRemoved()) {
                gone(w, o.e);
            }
        }
        this.all.clear();
    }
}
