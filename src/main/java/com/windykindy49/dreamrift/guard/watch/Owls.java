package com.windykindy49.dreamrift.guard.watch;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.mixin.guard.OwlPhantomAccessor;
import com.windykindy49.dreamrift.quiet.QuietWorld;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.PhantomEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** All the stone owls that sit in worlds now, and what they do together: who sees what they have seen, and whom no phantom comes near. */
public final class Owls {
    /** The outline round whoever an owl has its eye on: moonlight. */
    public static final int NOTICED = 0xCFC4FF;
    private static final Map<World, Set<StoneOwlBlockEntity>> ALL = new WeakHashMap<>();

    private Owls() {
    }

    static synchronized void add(StoneOwlBlockEntity owl) {
        if (owl.getWorld() instanceof ServerWorld world) {
            ALL.computeIfAbsent(world, w -> new LinkedHashSet<>()).add(owl);
        }
    }

    static synchronized void remove(StoneOwlBlockEntity owl) {
        Set<StoneOwlBlockEntity> all = owl.getWorld() == null ? null : ALL.get(owl.getWorld());
        if (all != null) {
            all.remove(owl);
        }
    }

    private static Set<StoneOwlBlockEntity> in(World world) {
        return ALL.getOrDefault(world, Collections.emptySet());
    }

    /** Whether another owl of the same master, so near that both are heard, has called for this one already. */
    static boolean told(StoneOwlBlockEntity owl, LivingEntity of) {
        for (StoneOwlBlockEntity other : in(owl.getWorld())) {
            if (other != owl && !other.sleeps() && Objects.equals(other.owner(), owl.owner()) && other.getPos().isWithinDistance(owl.getPos(), 48.0) && other.knows(of)) {
                return true;
            }
        }
        return false;
    }

    /** Whether this is a world of the mod's own, one that is only dreamt. (The island of a watch is not reckoned among them: what stands guard there has been brought along by those who are awake in it, or stands there as it does at home.) */
    public static boolean dreamt(World world) {
        return world.getRegistryKey().getValue().getNamespace().equals(Dreamrift.ID) && !QuietWorld.is(world);
    }

    /** Whose own dream this spot lies in, if it is being dreamt now; null anywhere else. */
    public static ServerPlayerEntity dreamer(ServerWorld world, BlockPos pos) {
        if (!DreamWorld.isDreamWorld(world)) {
            return null;
        }
        int plot = Math.round((pos.getX() - DreamWorld.origin(0).getX()) / (float)DreamWorld.PLOT);
        for (ServerPlayerEntity p : world.getServer().getPlayerManager().getPlayerList()) {
            if (SleepManager.isAsleep(p)) {
                Dreamer d = DreamerState.of(p);
                if (d.home() == plot && d.hostType.isEmpty() && d.place.isEmpty() && (d.away || d.guestOf == null && d.terror == null)) {
                    return p;
                }
            }
        }
        return null;
    }

    /** Whether this player may set an owl down here, or any other guard: anywhere awake, on an island they watch on, and asleep in a dream of their own. Not where a boss is about. */
    public static boolean allowed(ServerPlayerEntity p, ServerWorld world, BlockPos pos) {
        return !Foes.hushed(world, Vec3d.ofCenter(pos)) && (!dreamt(world) || dreamer(world, pos) == p && DreamerState.of(p).nightmare.isEmpty());
    }

    /** Whether an owl of theirs or of a friend has its eye on somebody, for this player to see through walls. */
    public static boolean sees(ServerPlayerEntity p) {
        for (StoneOwlBlockEntity owl : in(p.getWorld())) {
            if (!owl.seen().isEmpty() && (owl.shows() || Foes.friend(p, owl.owner()))) {
                return true;
            }
        }
        return false;
    }

    /** Adds to what this player sees outlined whoever the owls of their side have noticed. */
    public static void outlines(ServerPlayerEntity p, List<Integer> ids, List<Integer> colors) {
        for (StoneOwlBlockEntity owl : in(p.getWorld())) {
            if (owl.seen().isEmpty() || !owl.shows() && !Foes.friend(p, owl.owner())) {
                continue;
            }
            for (LivingEntity e : owl.seen()) {
                if (e.isAlive() && !e.isRemoved() && e != p && !ids.contains(e.getId())) {
                    ids.add(e.getId());
                    colors.add(NOTICED);
                }
            }
        }
    }

    /** Whether an owl sits so near this one that no phantom may look for them. */
    public static boolean shields(LivingEntity by, LivingEntity who) {
        if (!(by instanceof PhantomEntity) || !(who.getWorld() instanceof ServerWorld)) {
            return false;
        }
        for (StoneOwlBlockEntity owl : in(who.getWorld())) {
            if (!owl.sleeps() && who.squaredDistanceTo(owl.eyes()) < StoneOwlBlockEntity.PHANTOMS * StoneOwlBlockEntity.PHANTOMS) {
                return true;
            }
        }
        return false;
    }

    /** Phantoms are as much afraid of an owl as small birds are: they turn away before they are near it. */
    static void phantoms(ServerWorld world, StoneOwlBlockEntity owl) {
        Vec3d at = owl.eyes();
        double keep = StoneOwlBlockEntity.PHANTOMS;
        for (PhantomEntity p : world.getEntitiesByClass(PhantomEntity.class, new Box(owl.getPos()).expand(keep + 10.0), PhantomEntity::isAlive)) {
            if (p.getTarget() != null && shields(p, p.getTarget())) {
                p.setTarget(null);
            }
            Vec3d away = p.getPos().subtract(at);
            double d = away.length();
            if (d > keep + 6.0) {
                continue;
            }
            Vec3d out = d < 0.1 ? new Vec3d(1.0, 0.4, 0.0) : new Vec3d(away.x, Math.max(away.y, d * 0.35), away.z).normalize();
            Vec3d to = at.add(out.multiply(keep + 22.0));
            OwlPhantomAccessor wings = (OwlPhantomAccessor)p;
            wings.dreamrift$circle(BlockPos.ofFloored(to));
            wings.dreamrift$heads(to);
            if (d < keep) {
                p.setVelocity(p.getVelocity().multiply(0.6).add(out.multiply(0.55)));
                p.velocityModified = true;
            }
        }
    }
}
