package com.windykindy49.dreamrift.guard;

import com.windykindy49.dreamrift.core.PlayerDreams;
import com.windykindy49.dreamrift.core.Slumber;
import com.windykindy49.dreamrift.entity.SleeplessEntity;
import java.util.Collections;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Tameable;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** Whom the things that stand guard take for an enemy, and which of them they see to first. One of them that has noticed somebody tells the others by marking them. */
public final class Foes {
    /** Who has been pointed out, and till what time of the world they are. */
    private static final Map<Entity, Long> MARKED = Collections.synchronizedMap(new WeakHashMap<>());

    private Foes() {
    }

    /** Points somebody out to every guard about, for so many ticks. */
    public static void mark(LivingEntity e, int ticks) {
        MARKED.merge(e, e.getWorld().getTime() + ticks, Math::max);
    }

    public static boolean marked(Entity e) {
        Long till = MARKED.get(e);
        return till != null && till >= e.getWorld().getTime();
    }

    /** A monster that is up and about: not one that is asleep, nor one that has been tamed. */
    public static boolean monster(LivingEntity e) {
        return e instanceof Monster && e.isAlive() && !e.isSpectator() && !Slumber.sleeps(e) && !(e instanceof Tameable t && t.getOwnerUuid() != null);
    }

    /** A player who is neither the one who has set the guard nor a friend of theirs. */
    public static boolean stranger(LivingEntity e, UUID owner) {
        if (!(e instanceof ServerPlayerEntity p) || !p.isAlive() || p.isSpectator() || p.getAbilities().creativeMode || p.getUuid().equals(owner)) {
            return false;
        }
        ServerPlayerEntity host = owner == null ? null : p.getServer().getPlayerManager().getPlayer(owner);
        return host == null || !p.isTeammate(host) && !PlayerDreams.friend(p, host);
    }

    /** Whether this player is the one who has set the guard, or a friend of theirs: what the guard has noticed is shown to them. */
    public static boolean friend(ServerPlayerEntity p, UUID owner) {
        if (owner == null || owner(p, owner)) {
            return owner != null;
        }
        ServerPlayerEntity host = p.getServer().getPlayerManager().getPlayer(owner);
        return host != null && (p.isTeammate(host) || PlayerDreams.friend(p, host));
    }

    public static boolean owner(PlayerEntity p, UUID owner) {
        return owner != null && owner.equals(p.getUuid());
    }

    /** How pressing somebody is: whoever has a hand on the nail that holds the moon goes before whoever has been pointed out, and those before the rest. */
    public static int pressing(LivingEntity e) {
        return e instanceof SleeplessEntity s && s.pulls() ? 2 : marked(e) ? 1 : 0;
    }

    /** The one to see to: the most pressing of them, and of those the nearest. */
    public static LivingEntity first(ServerWorld world, Vec3d from, double reach, Predicate<LivingEntity> who) {
        LivingEntity best = null;
        double least = Double.MAX_VALUE;
        for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, Box.of(from, reach * 2.0, reach * 2.0, reach * 2.0), who)) {
            double d = e.getPos().add(0.0, e.getHeight() * 0.5, 0.0).squaredDistanceTo(from);
            if (d > reach * reach) {
                continue;
            }
            d -= pressing(e) * 4.0 * reach * reach;
            if (d < least) {
                least = d;
                best = e;
            }
        }
        return best;
    }
}
