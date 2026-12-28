package com.windykindy49.dreamrift.guard;

import com.mojang.authlib.GameProfile;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.core.PlayerDreams;
import com.windykindy49.dreamrift.core.Slumber;
import com.windykindy49.dreamrift.entity.SleeplessEntity;
import com.windykindy49.dreamrift.entity.UninvitedEntity;
import com.windykindy49.dreamrift.entity.WanderingNightmareEntity;
import com.windykindy49.dreamrift.guard.shade.Tales;
import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.quiet.QuietWorld;
import com.windykindy49.dreamrift.waking.WakingWorld;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Tameable;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.scoreboard.AbstractTeam;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Whom the things that stand guard take for an enemy, and which of them they see to first. One of them that has noticed somebody tells the others by marking them. */
public final class Foes {
    /** Who has been pointed out, and till what time of the world they are. */
    private static final Map<Entity, Long> MARKED = Collections.synchronizedMap(new WeakHashMap<>());
    /** The bosses of this mod, and whoever else a pack counts among them. */
    public static final TagKey<EntityType<?>> BOSSES = TagKey.of(RegistryKeys.ENTITY_TYPE, Dreamrift.id("bosses"));
    /** As near as this to one of them no guard stirs. */
    public static final double HUSH = 64.0;
    private static final Set<Entity> LOOMING = Collections.newSetFromMap(new WeakHashMap<>());

    private Foes() {
    }

    public static void init() {
        ServerEntityEvents.ENTITY_LOAD.register((e, world) -> {
            if (e.getType().isIn(BOSSES) || e instanceof WanderingNightmareEntity) {
                LOOMING.add(e);
            }
        });
        ServerEntityEvents.ENTITY_UNLOAD.register((e, world) -> LOOMING.remove(e));
    }

    /** One of the great ones: those a dreamer has to stand up to in person. A nightmare that wanders is one of them once it has grown great. */
    public static boolean boss(Entity e) {
        return e.getType().isIn(BOSSES) || e instanceof WanderingNightmareEntity w && w.isGreat();
    }

    /**
     * Whether every guard here stands as if it were not there: it strikes nobody, binds nobody, lights nobody up. Each of them asks this before it does anything at all. So it is while a
     * boss is about, for neither he nor those he has brought along are any of its business; and in the places where one is to manage by oneself: the hotel, the plane, the room under the
     * bed, and a morning that is not one.
     */
    public static boolean hushed(World world, Vec3d at) {
        if (WakingWorld.is(world) || Hotel.is(world) || Plane.is(world) || Rooms.is(world) || down(world, BlockPos.ofFloored(at)) || down(world, BlockPos.ofFloored(at).down())) {
            return true;
        }
        double far = world.getRegistryKey() == World.OVERWORLD ? HUSH : HUSH * 2.5;
        for (Entity e : LOOMING) {
            if (e.getWorld() == world && !e.isRemoved() && (!(e instanceof LivingEntity l) || l.isAlive()) && boss(e) && e.getPos().isInRange(at, far)) {
                return true;
            }
        }
        return false;
    }

    /** What has been knocked over: where it stands, and till what time of its world it lies there. */
    private static final Map<World, Map<BlockPos, Long>> DOWN = Collections.synchronizedMap(new WeakHashMap<>());

    /** Whatever stands guard here has been knocked over, and does nothing for so many ticks: to itself it is as if it were hushed. */
    public static void knock(World world, BlockPos at, int ticks) {
        DOWN.computeIfAbsent(world, w -> new HashMap<>()).put(at.toImmutable(), world.getTime() + ticks);
    }

    public static boolean down(World world, BlockPos at) {
        Map<BlockPos, Long> there = DOWN.isEmpty() ? null : DOWN.get(world);
        Long till = there == null ? null : there.get(at);
        if (till != null && till < world.getTime()) {
            there.remove(at);
            return false;
        }
        return till != null;
    }

    /** A watch is over, and nothing lies about on its island any more. */
    static void over(int place) {
        DOWN.forEach((world, there) -> {
            if (QuietWorld.is(world)) {
                there.keySet().removeIf(at -> QuietWorld.placeAt(at.getX()) == place);
            }
        });
    }

    /** Points somebody out to every guard about, for so many ticks. */
    public static void mark(LivingEntity e, int ticks) {
        MARKED.merge(e, e.getWorld().getTime() + ticks, Math::max);
    }

    public static boolean marked(Entity e) {
        Long till = MARKED.get(e);
        return till != null && till >= e.getWorld().getTime();
    }

    /** A monster that is up and about: not one that is asleep or listens to a story, nor one that has been tamed, or been given a name; and never a boss of this mod. */
    public static boolean monster(LivingEntity e) {
        return e instanceof Monster && !boss(e) && e.isAlive() && !e.isSpectator() && !e.hasCustomName() && !Slumber.sleeps(e) && !Tales.listens(e) && !(e instanceof Tameable t && t.getOwnerUuid() != null)
            // (he whom one has woken on an island is no business of theirs: they stand as still as everybody else there)
            && !(e instanceof net.minecraft.entity.mob.WardenEntity && com.windykindy49.dreamrift.quiet.QuietWorld.is(e.getWorld()));
    }

    /** The same, for one who strikes with this: a monster that feels it. */
    public static boolean monster(LivingEntity e, Comer.Blow with) {
        return monster(e) && (!(e instanceof Comer c) || c.feels(with));
    }

    /** Whoever has walked into a dream unasked. He harms nobody with his hands; it is what he takes away. */
    public static boolean uninvited(LivingEntity e) {
        return e instanceof UninvitedEntity u && u.isAlive() && u.getMode() == UninvitedEntity.WALKER;
    }

    /** A player who is neither the one who has set the guard nor a friend of theirs. On the island of a watch there are none: whoever is there watches along. */
    public static boolean stranger(LivingEntity e, UUID owner) {
        if (!(e instanceof ServerPlayerEntity p) || !p.isAlive() || p.isSpectator() || p.getAbilities().creativeMode || p.getUuid().equals(owner) || QuietWorld.is(p.getWorld())) {
            return false;
        }
        return owner == null || !near(p, owner);
    }

    /** Whether this player is the one who has set the guard, or a friend of theirs: what the guard has noticed is shown to them. So is everybody who watches along on an island, whoever has set it and if nobody has. */
    public static boolean friend(ServerPlayerEntity p, UUID owner) {
        return QuietWorld.is(p.getWorld()) || owner != null && (owner(p, owner) || near(p, owner));
    }

    /** Of one team with them, asleep in one dream by agreement, or with their key in the pocket; while they are not in the game themselves, by the team and the key alone. */
    private static boolean near(ServerPlayerEntity p, UUID owner) {
        ServerPlayerEntity host = p.getServer().getPlayerManager().getPlayer(owner);
        if (host != null) {
            return p.isTeammate(host) || PlayerDreams.friend(p, host);
        }
        AbstractTeam team = p.getScoreboardTeam();
        return PlayerDreams.hasKey(p, owner) || team != null && p.getServer().getUserCache() != null
            && p.getServer().getUserCache().getByUuid(owner).map(g -> p.getServer().getScoreboard().getPlayerTeam(g.getName()) == team).orElse(false);
    }

    /** What the one who has set a guard is called, for whoever lays a hand on what is not theirs. */
    public static String name(MinecraftServer server, UUID owner) {
        ServerPlayerEntity host = owner == null ? null : server.getPlayerManager().getPlayer(owner);
        return host != null ? host.getGameProfile().getName() : owner == null || server.getUserCache() == null ? "?" : server.getUserCache().getByUuid(owner).map(GameProfile::getName).orElse("?");
    }

    /** Whether this player is the one to say what a guard does: whoever has set it; and on an island everybody who watches, for there they have all things in common. */
    public static boolean owner(PlayerEntity p, UUID owner) {
        return QuietWorld.is(p.getWorld()) || owner != null && owner.equals(p.getUuid());
    }

    /** How pressing somebody is: whoever has a hand on the nail that holds the moon goes before whoever has been pointed out, and those before the rest. */
    public static int pressing(LivingEntity e) {
        return e instanceof SleeplessEntity s && s.pulls() ? 2 : marked(e) ? 1 : 0;
    }

    /** The one to see to: the most pressing of them, and of those the nearest. */
    public static LivingEntity first(ServerWorld world, Vec3d from, double reach, Predicate<LivingEntity> who) {
        LivingEntity best = null;
        double least = Double.MAX_VALUE;
        for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, Box.of(from, reach * 2.0, reach * 2.0, reach * 2.0), LivingEntity::isAlive)) {
            double d = e.getPos().add(0.0, e.getHeight() * 0.5, 0.0).squaredDistanceTo(from);
            if (d > reach * reach) {
                continue;
            }
            d -= pressing(e) * 4.0 * reach * reach;
            // (whether they can be seen is what costs most, and most of those who ask want to know that: it is asked only of whoever would be the first)
            if (d < least && who.test(e)) {
                least = d;
                best = e;
            }
        }
        return best;
    }
}
