package com.windykindy49.dreamrift.hotel.waking;

import com.windykindy49.dreamrift.hotel.Folds;
import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelEntities;
import com.windykindy49.dreamrift.hotel.HotelItems;
import com.windykindy49.dreamrift.hotel.HotelNet;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Stay;
import com.windykindy49.dreamrift.hotel.Trace;
import com.windykindy49.dreamrift.hotel.entity.EchoEntity;
import com.windykindy49.dreamrift.hotel.room.Echoes;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** The watch of the master. Whoever carries it has their last five seconds kept; put back, it puts them back to where they were then, with the health they had. Where they stood an echo is left, and strikes when they struck. */
public final class PutBack {
    /** How far back, how long till it can be wound again, and how much of a blow is in the blow of an echo. */
    public static int BACK = 100, RESTS = 6000;
    public static float ECHOES = 0.75F;

    private static final class Kept {
        final Deque<Trace.Step> steps = new ArrayDeque<>();
        final Deque<Float> health = new ArrayDeque<>();
        /** Whom they struck, tick by tick; null for nobody. */
        final Deque<UUID> struck = new ArrayDeque<>();
        RegistryKey<World> world;
        UUID now;
    }

    private static final class Ghost {
        EchoEntity e;
        UUID owner;
        List<Trace.Step> steps;
        List<UUID> struck;
        int at;
    }

    private static final UUID NOBODY = new UUID(0L, 0L);
    private static final Map<UUID, Kept> KEPT = new HashMap<>();
    private static final List<Ghost> GHOSTS = new ArrayList<>();

    private PutBack() {
    }

    static void init() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            Kept k = world.isClient() || KEPT.isEmpty() ? null : KEPT.get(player.getUuid());
            if (k != null && entity instanceof LivingEntity) {
                k.now = entity.getUuid();
            }
            return ActionResult.PASS;
        });
        // (whoever comes back is not put back to where they were before they left)
        com.windykindy49.dreamrift.core.Leaving.tell((player, server) -> {
            KEPT.remove(player.getUuid());
            Watch.forget(player.getUuid());
        });
    }

    static void clear() {
        KEPT.clear();
        GHOSTS.clear();
    }

    private static boolean carries(PlayerEntity p) {
        for (int i = 0; i < p.getInventory().size(); i++) {
            if (p.getInventory().getStack(i).isOf(HotelItems.WATCH)) {
                return true;
            }
        }
        return false;
    }

    static void tick(MinecraftServer server) {
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            Kept k = KEPT.get(p.getUuid());
            // (whether the watch is in a pocket is looked at now and then, and what is kept of somebody without it is forgotten)
            if (server.getTicks() % 20 == Math.floorMod(p.getUuid().hashCode(), 20)) {
                if (!carries(p)) {
                    KEPT.remove(p.getUuid());
                    continue;
                }
                if (k == null) {
                    KEPT.put(p.getUuid(), k = new Kept());
                }
            }
            if (k == null) {
                continue;
            }
            if (k.world != p.getWorld().getRegistryKey() || !p.isAlive()) {
                k.world = p.getWorld().getRegistryKey();
                k.steps.clear();
                k.health.clear();
                k.struck.clear();
            }
            if (!p.isAlive()) {
                // (the place where they lie dead is not one to be put back to, once they are up again somewhere else)
                continue;
            }
            Trace.Step s = new Trace.Step();
            s.of(p, k.steps.peekLast());
            k.steps.addLast(s);
            k.health.addLast(p.getHealth());
            k.struck.addLast(k.now == null ? NOBODY : k.now);
            k.now = null;
            while (k.steps.size() > BACK) {
                k.steps.removeFirst();
                k.health.removeFirst();
                k.struck.removeFirst();
            }
        }
        for (Ghost g : new ArrayList<>(GHOSTS)) {
            ServerPlayerEntity p = server.getPlayerManager().getPlayer(g.owner);
            if (g.at >= g.steps.size() || g.e.isRemoved() || p == null) {
                g.e.fade();
                GHOSTS.remove(g);
                continue;
            }
            Trace.Step s = g.steps.get(g.at);
            UUID whom = g.struck.get(g.at);
            g.at++;
            g.e.go(s);
            if (!whom.equals(NOBODY)) {
                strikes(g, p, s, whom);
            }
        }
    }

    /** The echo strikes as its owner struck: the same one, if they are still there, or whoever stands there now. */
    private static void strikes(Ghost g, ServerPlayerEntity p, Trace.Step s, UUID whom) {
        g.e.strike();
        Vec3d look = Vec3d.fromPolar(0.0F, s.yaw);
        LivingEntity best = null;
        double near = 1.0E9;
        for (LivingEntity e : g.e.getWorld().getEntitiesByClass(LivingEntity.class, new Box(s.pos(), s.pos()).expand(4.2, 3.0, 4.2), e -> e != p && e.isAlive() && !e.isSpectator())) {
            Vec3d d = e.getPos().subtract(s.pos()).multiply(1.0, 0.0, 1.0);
            double r = e.squaredDistanceTo(s.pos()) - (e.getUuid().equals(whom) ? 1000.0 : 0.0);
            boolean may = e.getUuid().equals(whom) || !(e instanceof PlayerEntity) && !e.isTeammate(p) && !(e instanceof net.minecraft.entity.passive.TameableEntity t && t.isOwner(p));
            if (may && r < near && (d.lengthSquared() < 1.0 || d.normalize().dotProduct(look) > 0.3)) {
                near = r;
                best = e;
            }
        }
        if (best != null && !(best instanceof PlayerEntity o && !p.shouldDamagePlayer(o))) {
            best.damage(p.getDamageSources().playerAttack(p), Math.max(1.0F, Echoes.weight(s.hand)) * ECHOES);
        }
    }

    /** Puts somebody back. Returns whether anything came of it. */
    public static boolean use(ServerPlayerEntity p) {
        Kept k = KEPT.get(p.getUuid());
        if (k == null || k.steps.size() < 20 || k.world != p.getWorld().getRegistryKey()) {
            return false;
        }
        Trace.Step to = k.steps.peekFirst();
        Lodger l = Stay.lodger(p);
        if (Hotel.is(p.getWorld()) && (l == null || l.crossing() || l.heldBy != null || l.room == null || !l.room.contains(to.pos()))) {
            // through the doors of the house not even its own watch goes back
            return false;
        }
        if (!p.getWorld().isSpaceEmpty(p, p.getDimensions(net.minecraft.entity.EntityPose.SWIMMING).getBoxAt(to.pos()).contract(0.02))) {
            return false;
        }
        Ghost g = new Ghost();
        g.owner = p.getUuid();
        g.steps = new ArrayList<>(k.steps);
        g.struck = new ArrayList<>(k.struck);
        g.e = HotelEntities.ECHO.create(p.getWorld());
        if (g.e == null) {
            return false;
        }
        g.e.as(p.getUuid(), EchoEntity.ECHO);
        g.e.go(to);
        p.getWorld().spawnEntity(g.e);
        GHOSTS.add(g);
        float health = k.health.peekFirst();
        p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(), HotelSounds.MANAGER_TURNS_BACK, SoundCategory.PLAYERS, 0.8F, 1.2F);
        HotelNet.time(p, true);
        Folds.to(p, to.pos(), to.yaw);
        if (l != null) {
            l.was = p.getPos();
            l.moved();
        }
        p.setVelocity(Vec3d.ZERO);
        p.velocityModified = true;
        p.fallDistance = 0.0F;
        p.setHealth(Math.max(p.getHealth(), Math.min(health, p.getMaxHealth())));
        k.steps.clear();
        k.health.clear();
        k.struck.clear();
        Hotel.grant(p, "watch_used");
        return true;
    }

    /** For checks: how much is kept of somebody. */
    public static int kept(UUID who) {
        Kept k = KEPT.get(who);
        return k == null ? 0 : k.steps.size();
    }
}
