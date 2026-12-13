package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.entity.DreamMothEntity;
import com.windykindy49.dreamrift.entity.DrowserEntity;
import com.windykindy49.dreamrift.entity.SleepingBodyEntity;
import com.windykindy49.dreamrift.entity.SleeplessEntity;
import com.windykindy49.dreamrift.registry.ModEffects;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.WardenEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** Putting creatures and players to sleep from outside, and waking them. */
public final class Slumber {
    public static final int MOB_SLEEP = 400;
    public static final int DROWSY = 300;

    private Slumber() {
    }

    private static final java.util.Set<LivingEntity> ASLEEP = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

    public static void init() {
        // sleepers breathe out a little z now and then, for everyone to see
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 30 != 0 || ASLEEP.isEmpty()) {
                return;
            }
            ASLEEP.removeIf(e -> e.isRemoved() || !e.isAlive() || !e.hasStatusEffect(ModEffects.SLEEP));
            for (LivingEntity e : ASLEEP) {
                if (e.getWorld() instanceof net.minecraft.server.world.ServerWorld world) {
                    world.spawnParticles(com.windykindy49.dreamrift.registry.ModParticles.ZZZ, e.getX(), e.getY() + e.getHeight() + 0.2, e.getZ(), 1, 0.05, 0.0, 0.05, 0.0);
                }
            }
        });
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(Slumber::natural);
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(Slumber::runLater);
        // any hurt wakes
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (amount > 0.0F && entity.hasStatusEffect(ModEffects.SLEEP)) {
                entity.removeStatusEffect(ModEffects.SLEEP);
                entity.removeStatusEffect(StatusEffects.BLINDNESS);
            }
            return true;
        });
    }

    /** Creatures that nod off by themselves keep this mark, so that morning (or dusk) can wake them and nothing else is woken by it. */
    public static final String NATURAL = "dreamrift.natural_sleep";

    /**
     * Animals sleep at night; the undead sleep by day where it is dark. So there are sleepers about without anyone throwing sand.
     * A creature that is hunting, in love, ridden or on a lead stays awake; running close by wakes a sleeper.
     */
    private static void natural(net.minecraft.server.MinecraftServer server) {
        if (server.getTicks() % 10 == 0) {
            for (LivingEntity e : ASLEEP) {
                if (e instanceof MobEntity && e.isAlive() && e.getCommandTags().contains(NATURAL)) {
                    boolean day = e.getWorld().isDay();
                    boolean undead = e.isUndead();
                    net.minecraft.entity.player.PlayerEntity loud = e.getWorld().getClosestPlayer(e.getX(), e.getY(), e.getZ(), 3.5,
                        p -> p instanceof net.minecraft.entity.player.PlayerEntity pl && pl.isSprinting() && !pl.isSpectator() && !com.windykindy49.dreamrift.item.MidnightItems.quiet(pl));
                    if (undead != day || loud != null) {
                        e.removeStatusEffect(ModEffects.SLEEP);
                        e.removeScoreboardTag(NATURAL);
                    }
                }
            }
        }
        if (server.getTicks() % 200 != 0) {
            return;
        }
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            if (player.isSpectator() || DreamWorld.isDreamWorld(player.getWorld())) {
                continue;
            }
            boolean day = player.getWorld().isDay();
            for (LivingEntity e : ASLEEP) {
                if (e.getWorld() == player.getWorld() && e.squaredDistanceTo(player) < 196.0 && e.getCommandTags().contains(NATURAL)) {
                    Sonnik.learn(player, "creature_sleep");
                    break;
                }
            }
            for (MobEntity mob : player.getWorld().getEntitiesByClass(MobEntity.class, player.getBoundingBox().expand(32.0, 12.0, 32.0), m -> m.isAlive() && !m.hasStatusEffect(ModEffects.SLEEP))) {
                boolean animal = mob instanceof net.minecraft.entity.passive.AnimalEntity a && !a.isInLove();
                boolean undead = mob.isUndead() && mob.getWorld().getLightLevel(mob.getBlockPos()) <= 5 && !mob.getWorld().isSkyVisible(mob.getBlockPos());
                if (!(animal && !day || undead && day) || immune(mob) || mob.getTarget() != null || mob.isLeashed() || mob.hasPassengers() || mob.hasVehicle()
                    || mob.isAiDisabled() || mob.getAttacker() != null || mob.isTouchingWater() || mob.getRandom().nextInt(4) != 0 || mob.squaredDistanceTo(player) < 9.0) {
                    continue;
                }
                sleep(mob, 12000);
                mob.addCommandTag(NATURAL);
            }
        }
    }

    /** A noise at a spot: creatures that fell asleep of themselves within reach of it wake. */
    public static void noise(net.minecraft.server.world.ServerWorld world, net.minecraft.util.math.BlockPos pos, double reach) {
        for (LivingEntity e : new java.util.ArrayList<>(ASLEEP)) {
            if (e instanceof MobEntity && e.isAlive() && e.getWorld() == world && e.getCommandTags().contains(NATURAL) && e.squaredDistanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= reach * reach) {
                e.removeStatusEffect(ModEffects.SLEEP);
                e.removeScoreboardTag(NATURAL);
            }
        }
    }

    public static boolean immune(LivingEntity e) {
        return e.hasStatusEffect(ModEffects.VIGOR) || e instanceof EnderDragonEntity || e instanceof WitherEntity || e instanceof WardenEntity
            || e instanceof com.windykindy49.dreamrift.entity.UninvitedEntity || e instanceof SleeplessEntity || e instanceof DrowserEntity || e instanceof DreamMothEntity
            || e instanceof com.windykindy49.dreamrift.entity.ShadeEntity || e.getMaxHealth() > 150.0F || e instanceof com.windykindy49.dreamrift.entity.SandmanEntity
            || e instanceof com.windykindy49.dreamrift.entity.TerrorShadowEntity || com.windykindy49.dreamrift.item.MidnightItems.vigil(e)
            || com.windykindy49.dreamrift.forge.ForgeEffects.warded(e);
    }

    /** A dose of sleepy sand. */
    public static void sand(LivingEntity e) {
        if (immune(e)) {
            return;
        }
        if (e instanceof ServerPlayerEntity player) {
            if (player.isCreative() || player.isSpectator()) {
                return;
            }
            if (player.hasStatusEffect(ModEffects.DROWSINESS)) {
                putToSleep(player);
            } else {
                player.addStatusEffect(new StatusEffectInstance(ModEffects.DROWSINESS, DROWSY, 0));
            }
        } else if (e instanceof MobEntity mob) {
            sleep(mob, MOB_SLEEP);
        }
    }

    /**
     * Sand, a dart or a splash that one player has sent at another. Whether it works is for the server to say: on a peaceful one such
     * things put only creatures to sleep; on a neighbourly one they work, but for the first five seconds the sleeper cannot be hurt.
     */
    public static void sandBy(LivingEntity e, net.minecraft.entity.Entity by) {
        if (e instanceof ServerPlayerEntity target && by instanceof ServerPlayerEntity && by != target) {
            if (Rules.is(Rules.Row.SLEEP, "no")) {
                return;
            }
            boolean awake = !SleepManager.isAsleep(target);
            sand(e);
            if (awake && SleepManager.isAsleep(target) && Rules.is(Rules.Row.SLEEP, "shielded")) {
                DreamerState.of(target).shieldUntil = target.getServer().getOverworld().getTime() + 100L;
            }
            return;
        }
        sand(e);
    }

    private static final java.util.List<Runnable> LATER = new java.util.ArrayList<>();

    /** Does a thing at the end of this tick, when whatever is going on now has finished. */
    public static void later(Runnable run) {
        LATER.add(run);
    }

    private static void runLater(net.minecraft.server.MinecraftServer server) {
        if (!LATER.isEmpty()) {
            java.util.List<Runnable> now = new java.util.ArrayList<>(LATER);
            LATER.clear();
            now.forEach(Runnable::run);
        }
    }

    /** A dose from a potion: drunk, it lays one down outright; thrown, it is a handful of sand. A deep dose also makes the sleep one that noise cannot break. */
    public static void dose(LivingEntity e, boolean drunk, boolean deep) {
        if (immune(e)) {
            return;
        }
        if (deep) {
            e.addStatusEffect(new StatusEffectInstance(ModEffects.DEEP_SLEEP, 12000, 0, false, true, true));
        }
        if (drunk && e instanceof ServerPlayerEntity player) {
            // a potion is drunk in the middle of a tick: lie down once the cup is out of the hand
            later(() -> {
                if (player.isAlive() && !player.isDisconnected() && !SleepManager.isAsleep(player)) {
                    putToSleep(player);
                }
            });
        } else {
            sand(e);
        }
    }

    /** A soft push towards sleep, for music, smoke and tea: the first one makes drowsy, the next one lays down. */
    public static void drowse(LivingEntity e) {
        if (immune(e)) {
            return;
        }
        if (e instanceof ServerPlayerEntity) {
            sand(e);
        } else if (e instanceof MobEntity mob && !mob.hasStatusEffect(ModEffects.SLEEP)) {
            if (mob.hasStatusEffect(ModEffects.DROWSINESS)) {
                mob.removeStatusEffect(ModEffects.DROWSINESS);
                sleep(mob, MOB_SLEEP);
            } else {
                mob.addStatusEffect(new StatusEffectInstance(ModEffects.DROWSINESS, DROWSY, 0));
            }
        }
    }

    public static void sleep(MobEntity mob, int ticks) {
        mob.addStatusEffect(new StatusEffectInstance(ModEffects.SLEEP, ticks, 0, false, true, true));
        ASLEEP.add(mob);
        mob.setTarget(null);
        mob.getNavigation().stop();
    }

    /** A player made to sleep. One who has slept by a headboard goes into their dream and leaves the body where it stands; anyone else just lies senseless for a while. */
    public static void putToSleep(ServerPlayerEntity player) {
        player.removeStatusEffect(ModEffects.DROWSINESS);
        if (SleepManager.isAwakened(player) && SleepManager.fallAsleep(player, false)) {
            return;
        }
        player.addStatusEffect(new StatusEffectInstance(ModEffects.SLEEP, 160, 0, false, false, true));
        ASLEEP.add(player);
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 160, 0, false, false, false));
        player.sendMessage(Text.translatable("message.dreamrift.put_to_sleep").formatted(Formatting.GRAY), true);
    }

    /** Wakes one sleeper of any kind. Returns whether there was anyone to wake. */
    public static boolean rouse(net.minecraft.entity.Entity e) {
        if (e instanceof SleepingBodyEntity body) {
            return SleepManager.rouse(body);
        }
        if (e instanceof LivingEntity living) {
            if (living.hasStatusEffect(ModEffects.DEEP_SLEEP)) {
                return false;
            }
            if (living instanceof com.windykindy49.dreamrift.entity.SleepwalkerEntity walker && walker.isSleepwalking()) {
                walker.wake(null);
                return true;
            }
            if (living.hasStatusEffect(ModEffects.SLEEP)) {
                living.removeStatusEffect(ModEffects.SLEEP);
                living.removeStatusEffect(StatusEffects.BLINDNESS);
                return true;
            }
            if (living.isSleeping()) {
                if (living instanceof ServerPlayerEntity player) {
                    player.wakeUp(false, true);
                } else if (living instanceof VillagerEntity villager) {
                    villager.wakeUp();
                } else {
                    living.wakeUp();
                }
                return true;
            }
        }
        return false;
    }

    public static boolean sleeps(net.minecraft.entity.Entity e) {
        return e instanceof SleepingBodyEntity || e instanceof LivingEntity l && (l.isSleeping() || l.hasStatusEffect(ModEffects.SLEEP))
            || e instanceof com.windykindy49.dreamrift.entity.SleepwalkerEntity walker && walker.isSleepwalking();
    }
}
