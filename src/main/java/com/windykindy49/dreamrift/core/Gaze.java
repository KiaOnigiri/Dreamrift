package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.net.Net;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;

/**
 * Looking into the waking world out of a dream. The dreamer does not go there: for a few seconds their sight does, as a thing no one
 * can see or touch, fixed to one spot or riding behind the eyes of someone a thread of sleep is tied to. What is seen is blurred and
 * pale, and sounds come as from under water. The one looked through feels it: the edge of their sight flickers and they hear a
 * whisper, and with the dreamer's amulet they know the name of whoever looks.
 */
public final class Gaze {
    /** How long one look lasts, and how long the eyes must rest after looking through another's. */
    public static int LOOK = 400, REST = 1200, REST_MIRROR = 200;

    private static final class Look {
        RegistryKey<World> fromWorld;
        Vec3d from;
        float yaw, pitch;
        GameMode mode;
        int until;
        UUID through;
        /** Whether the eyes are a creature's, not a player's. */
        boolean creature;
        Vec3d pin;
    }

    private static final Map<UUID, Look> LOOKS = new HashMap<>();
    private static final Map<UUID, Integer> RESTING = new HashMap<>();

    private Gaze() {
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(Gaze::tick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            LOOKS.clear();
            RESTING.clear();
        });
    }

    public static boolean looking(ServerPlayerEntity player) {
        return LOOKS.containsKey(player.getUuid());
    }

    /** Ticks until this dreamer can look again; 0 if now. */
    public static int resting(ServerPlayerEntity player) {
        return Math.max(0, RESTING.getOrDefault(player.getUuid(), 0) - player.getServer().getTicks());
    }

    private static Look begin(ServerPlayerEntity watcher) {
        Look look = new Look();
        look.fromWorld = watcher.getWorld().getRegistryKey();
        look.from = watcher.getPos();
        look.yaw = watcher.getYaw();
        look.pitch = watcher.getPitch();
        look.mode = watcher.interactionManager.getGameMode();
        look.until = watcher.getServer().getTicks() + LOOK;
        watcher.stopRiding();
        LOOKS.put(watcher.getUuid(), look);
        return look;
    }

    /** Through the eyes of the one a thread is tied to. They have to be awake: a sleeper sees nothing of the waking world. */
    public static boolean through(ServerPlayerEntity watcher, ServerPlayerEntity target) {
        if (looking(watcher) || !SleepManager.isDreaming(watcher) || target == watcher || !target.isAlive() || SleepManager.isAsleep(target) || target.isSpectator()) {
            return false;
        }
        if (Rules.claimsStopGaze && Compat.guarded(target.getServerWorld(), target.getBlockPos(), watcher)) {
            watcher.sendMessage(net.minecraft.text.Text.translatable("message.dreamrift.gaze.guarded").formatted(net.minecraft.util.Formatting.GRAY), true);
            return false;
        }
        Look look = begin(watcher);
        look.through = target.getUuid();
        SleepManager.move(watcher, target.getServerWorld(), target.getX(), target.getY(), target.getZ(), target.getYaw(), target.getPitch());
        watcher.changeGameMode(GameMode.SPECTATOR);
        watcher.setCameraEntity(target);
        Net.gaze(watcher, true);
        feel(watcher, target, true);
        target.playSound(ModSounds.WATCHED, SoundCategory.PLAYERS, 0.6F, 1.0F);
        Sonnik.learn(watcher, "gaze");
        Sonnik.learn(target, "watched");
        return true;
    }

    /**
     * Through the eyes of a villager or a pet a thread is tied to. It has to be awake. It feels nothing of it and no one is told:
     * that is what a look through a creature is for.
     */
    public static boolean throughCreature(ServerPlayerEntity watcher, net.minecraft.entity.LivingEntity target) {
        if (looking(watcher) || !SleepManager.isDreaming(watcher) || !target.isAlive() || Slumber.sleeps(target) || !(target.getWorld() instanceof ServerWorld where)) {
            return false;
        }
        if (Rules.claimsStopGaze && Compat.guarded(where, target.getBlockPos(), watcher)) {
            watcher.sendMessage(net.minecraft.text.Text.translatable("message.dreamrift.gaze.guarded").formatted(net.minecraft.util.Formatting.GRAY), true);
            return false;
        }
        Look look = begin(watcher);
        look.through = target.getUuid();
        look.creature = true;
        SleepManager.move(watcher, where, target.getX(), target.getY(), target.getZ(), target.getYaw(), target.getPitch());
        watcher.changeGameMode(GameMode.SPECTATOR);
        watcher.setCameraEntity(target);
        Net.gaze(watcher, true);
        Sonnik.learn(watcher, "gaze");
        return true;
    }

    /** At one spot of the waking world, from where one cannot move. */
    public static boolean at(ServerPlayerEntity watcher, ServerWorld world, Vec3d spot, float yaw, float pitch) {
        if (looking(watcher) || !SleepManager.isDreaming(watcher)) {
            return false;
        }
        if (Rules.claimsStopGaze && Compat.guarded(world, net.minecraft.util.math.BlockPos.ofFloored(spot), watcher)) {
            watcher.sendMessage(net.minecraft.text.Text.translatable("message.dreamrift.gaze.guarded").formatted(net.minecraft.util.Formatting.GRAY), true);
            return false;
        }
        Look look = begin(watcher);
        look.pin = spot;
        SleepManager.move(watcher, world, spot.x, spot.y, spot.z, yaw, pitch);
        watcher.changeGameMode(GameMode.SPECTATOR);
        Net.gaze(watcher, true);
        Sonnik.learn(watcher, "gaze");
        return true;
    }

    private static void feel(ServerPlayerEntity watcher, ServerPlayerEntity target, boolean on) {
        boolean named = on && (target.getInventory().containsAny(s -> s.isOf(ModItems.DREAMER_AMULET)) || Compat.wears(target, ModItems.DREAMER_AMULET));
        Net.watched(target, on, named ? watcher.getGameProfile().getName() : "");
        if (named) {
            target.sendMessage(Text.translatable("message.dreamrift.watched.by", watcher.getGameProfile().getName()).formatted(Formatting.RED), true);
        }
    }

    /** The look is over: the dreamer is back where they stood, and their eyes must rest. */
    public static void end(ServerPlayerEntity watcher) {
        Look look = LOOKS.remove(watcher.getUuid());
        if (look == null) {
            return;
        }
        MinecraftServer server = watcher.getServer();
        restore(watcher, look);
        ServerWorld back = server.getWorld(look.fromWorld);
        if (back != null && SleepManager.isAsleep(watcher)) {
            SleepManager.move(watcher, back, look.from.x, look.from.y, look.from.z, look.yaw, look.pitch);
        }
        RESTING.put(watcher.getUuid(), server.getTicks() + (look.through != null ? REST : REST_MIRROR));
    }

    /** The dreamer is waking, or gone: the look is dropped where it is, without the journey back. */
    public static void abort(ServerPlayerEntity watcher) {
        Look look = LOOKS.remove(watcher.getUuid());
        if (look != null) {
            restore(watcher, look);
        }
    }

    private static void restore(ServerPlayerEntity watcher, Look look) {
        MinecraftServer server = watcher.getServer();
        if (look.through != null && !look.creature) {
            ServerPlayerEntity target = server.getPlayerManager().getPlayer(look.through);
            if (target != null) {
                feel(watcher, target, false);
            }
        }
        watcher.setCameraEntity(watcher);
        watcher.changeGameMode(look.mode);
        Net.gaze(watcher, false);
    }

    private static void tick(MinecraftServer server) {
        if (LOOKS.isEmpty()) {
            return;
        }
        for (Map.Entry<UUID, Look> e : new ArrayList<>(LOOKS.entrySet())) {
            ServerPlayerEntity watcher = server.getPlayerManager().getPlayer(e.getKey());
            Look look = e.getValue();
            if (watcher == null) {
                LOOKS.remove(e.getKey());
                continue;
            }
            boolean over = server.getTicks() >= look.until || !SleepManager.isAsleep(watcher);
            if (look.through != null && look.creature) {
                // the eyes of a creature: for as long as it is there and awake, and the game has not put the sight back
                net.minecraft.entity.Entity target = watcher.getCameraEntity();
                over |= target == watcher || !target.getUuid().equals(look.through) || !target.isAlive() || Slumber.sleeps(target);
            } else if (look.through != null) {
                ServerPlayerEntity target = server.getPlayerManager().getPlayer(look.through);
                // sneaking lets go of the eyes one is behind: the game itself puts the sight back, and that ends the look
                over |= target == null || !target.isAlive() || SleepManager.isAsleep(target) || target.isSpectator() || watcher.getCameraEntity() != target;
                if (!over && server.getTicks() % 40 == 0) {
                    feel(watcher, target, true);
                    target.playSound(ModSounds.WATCHED, SoundCategory.PLAYERS, 0.5F, 0.9F + target.getRandom().nextFloat() * 0.2F);
                }
            } else {
                over |= watcher.isSneaking();
                if (!over && watcher.getPos().squaredDistanceTo(look.pin) > 0.04) {
                    watcher.networkHandler.requestTeleport(look.pin.x, look.pin.y, look.pin.z, watcher.getYaw(), watcher.getPitch());
                }
            }
            if (over) {
                end(watcher);
            }
        }
    }
}
