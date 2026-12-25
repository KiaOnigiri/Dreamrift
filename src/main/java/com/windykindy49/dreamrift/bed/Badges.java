package com.windykindy49.dreamrift.bed;

import com.windykindy49.dreamrift.bed.entity.BedEntities;
import com.windykindy49.dreamrift.bed.entity.SoldierEntity;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Nightmares;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.registry.ModParticles;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * What the courage of the nights in the room is good for elsewhere. Whoever has watched one through is struck the more lightly by the
 * Shades of their own dream. Whoever has watched two through does not stand alone in a nightmare: a tin soldier is there, who shoots at
 * what he can and takes the first blow that would have been theirs. The third badge is a door (see {@link Doors}).
 */
public final class Badges {
    /** From how many nights watched through a soldier stands by one in a nightmare. */
    public static final int SOLDIER = 2;
    /** How much weaker the Shades of one's own dream strike whoever has the first badge, as a part of the blow. */
    public static float LIGHTER = 0.1F;
    private static final Map<UUID, SoldierEntity> BY = new HashMap<>();
    /** Whose soldier has fallen, and in which sleep: another does not come in the same one. */
    private static final Map<UUID, Long> FALLEN = new HashMap<>();

    private Badges() {
    }

    static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 10 != 3 || Bed.OPEN <= 0 && BY.isEmpty()) {
                return;
            }
            for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                Nightmares.Session s = Nightmares.of(p.getUuid());
                if (s != null && !s.solved && !s.driven && !BY.containsKey(p.getUuid())) {
                    comes(p);
                }
            }
            for (Iterator<Map.Entry<UUID, SoldierEntity>> it = BY.entrySet().iterator(); it.hasNext();) {
                Map.Entry<UUID, SoldierEntity> e = it.next();
                SoldierEntity soldier = e.getValue();
                ServerPlayerEntity p = server.getPlayerManager().getPlayer(e.getKey());
                Nightmares.Session s = Nightmares.of(e.getKey());
                if (soldier.isRemoved() || !soldier.isAlive()) {
                    it.remove();
                } else if (p == null || s == null || s.solved || s.driven || p.getWorld() != soldier.getWorld()) {
                    goes(soldier);
                    it.remove();
                } else if (soldier.getY() < p.getY() - 9.0 && p.isOnGround()) {
                    // where the floor crumbles he does not stay behind
                    soldier.refreshPositionAndAngles(p.getX(), p.getY(), p.getZ(), p.getYaw(), 0.0F);
                    soldier.setVelocity(Vec3d.ZERO);
                }
            }
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            BY.clear();
            FALLEN.clear();
        });
    }

    /** He who stands by this one in a nightmare, or null. */
    public static SoldierEntity by(ServerPlayerEntity player) {
        SoldierEntity s = BY.get(player.getUuid());
        return s != null && s.isAlive() && !s.isRemoved() ? s : null;
    }

    private static void comes(ServerPlayerEntity p) {
        Dreamer d = DreamerState.of(p);
        if (Bed.OPEN <= 0 || Bed.nights(d) < SOLDIER || !p.isOnGround() || !SleepManager.isDreaming(p) || FALLEN.getOrDefault(p.getUuid(), -1L) == d.sleepStart) {
            return;
        }
        ServerWorld world = p.getServerWorld();
        Vec3d at = p.getPos();
        for (int k = 0; k < 8; k++) {
            Vec3d side = p.getPos().add(Vec3d.fromPolar(0.0F, p.getYaw() + (k % 2 == 0 ? 1 : -1) * (70.0F + k / 2 * 35.0F)).multiply(1.3));
            BlockPos b = BlockPos.ofFloored(side);
            if (world.getBlockState(b).getCollisionShape(world, b).isEmpty() && !world.getBlockState(b.down()).getCollisionShape(world, b.down()).isEmpty()) {
                at = side;
                break;
            }
        }
        SoldierEntity s = new SoldierEntity(BedEntities.SOLDIER, world);
        s.of(p);
        s.lend();
        s.refreshPositionAndAngles(at.x, at.y, at.z, p.getYaw(), 0.0F);
        s.bodyYaw = s.headYaw = p.getYaw();
        world.spawnEntity(s);
        BY.put(p.getUuid(), s);
        world.playSound(null, s.getBlockPos(), BedSounds.CAPTAIN, SoundCategory.NEUTRAL, 0.5F, 1.35F);
        puff(s);
    }

    private static void goes(SoldierEntity s) {
        if (!s.isRemoved()) {
            s.getWorld().playSound(null, s.getBlockPos(), BedSounds.CAPTAIN, SoundCategory.NEUTRAL, 0.4F, 1.5F);
            puff(s);
            s.discard();
        }
    }

    private static void puff(SoldierEntity s) {
        ((ServerWorld)s.getWorld()).spawnParticles(ModParticles.DREAM_DUST, s.getX(), s.getY() + 0.3, s.getZ(), 14, 0.2, 0.25, 0.2, 0.02);
    }

    /** Whether the blow a nightmare is about to land falls on the soldier instead: he steps before it, once, and that is the end of him for this sleep. */
    public static boolean takes(LivingEntity victim) {
        if (!(victim instanceof ServerPlayerEntity p)) {
            return false;
        }
        SoldierEntity s = by(p);
        if (s == null || s.squaredDistanceTo(p) > 64.0) {
            return false;
        }
        BY.remove(p.getUuid());
        FALLEN.put(p.getUuid(), DreamerState.of(p).sleepStart);
        ServerWorld world = (ServerWorld)s.getWorld();
        world.playSound(null, p.getBlockPos(), BedSounds.SOLDIER_DOWN, SoundCategory.NEUTRAL, 0.9F, 1.2F);
        world.spawnParticles(net.minecraft.particle.ParticleTypes.CRIT, p.getX(), p.getBodyY(0.5), p.getZ(), 12, 0.3, 0.3, 0.3, 0.2);
        puff(s);
        s.discard();
        p.sendMessage(Text.translatable("message.dreamrift.bed.soldier_took_it"), true);
        return true;
    }

    /** He has fallen by himself: shot at too much, or thrown down. */
    public static void fell(SoldierEntity s) {
        UUID of = s.ownerId();
        if (of != null && BY.get(of) == s) {
            BY.remove(of);
            ServerPlayerEntity p = s.getServer() == null ? null : s.getServer().getPlayerManager().getPlayer(of);
            if (p != null) {
                FALLEN.put(of, DreamerState.of(p).sleepStart);
            }
        }
    }

    /** What part of a Shade's blow lands on this one. */
    public static float shade(Entity victim) {
        if (!(victim instanceof ServerPlayerEntity p) || Bed.OPEN <= 0 || !DreamWorld.isDreamWorld(p.getWorld())) {
            return 1.0F;
        }
        Dreamer d = DreamerState.of(p);
        return d.asleep && d.hostType.isEmpty() && d.guestOf == null && !d.away && Bed.nights(d) > 0 ? 1.0F - LIGHTER : 1.0F;
    }

    // ------------------------------------------------------------------ the later ones
    /** For how long a nightmare does not notice one yet, in ticks; from what part of the usual way a wandering one does. */
    public static int LATER = 200;
    public static float NEARER = 0.6F;

    /** Whether this one has watched so many nights through as they are told: from then on the badge of that night works. */
    public static boolean has(Entity who, int night) {
        return Bed.OPEN > 0 && who instanceof ServerPlayerEntity p && p.getServer() != null && Bed.story(DreamerState.of(p)) >= night;
    }

    /** The fourth: a nightmare that has just begun has not noticed one yet. */
    public static boolean unnoticed(Entity who) {
        if (!has(who, 4)) {
            return false;
        }
        Nightmares.Session s = Nightmares.of(who.getUuid());
        return s != null && s.ticks < LATER;
    }

    /** And one that walks about on the plane notices one from nearer by. As a part of how far it sees. */
    public static double noticed(Entity who) {
        return has(who, 4) ? NEARER : 1.0;
    }

    /** The fifth: the dark before one's eyes, in the crypt, near those who bring it, stays half as long. */
    public static net.minecraft.entity.effect.StatusEffectInstance dark(LivingEntity who, net.minecraft.entity.effect.StatusEffectInstance effect) {
        if (effect == null || effect.getEffectType() != net.minecraft.entity.effect.StatusEffects.DARKNESS || effect.isInfinite() || who.getWorld().isClient() || !has(who, 5)) {
            return effect;
        }
        return new net.minecraft.entity.effect.StatusEffectInstance(effect.getEffectType(), Math.max(1, effect.getDuration() / 2), effect.getAmplifier(), effect.isAmbient(), effect.shouldShowParticles(), effect.shouldShowIcon());
    }

    /** The sixth: in a dream fright does not make one's feet heavy, nor one's hands shake. */
    public static boolean bold(Entity who) {
        return has(who, 6);
    }
}
