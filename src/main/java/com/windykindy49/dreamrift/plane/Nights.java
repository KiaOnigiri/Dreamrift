package com.windykindy49.dreamrift.plane;

import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.net.Net;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.random.Random;

/**
 * What kind of night it is on the plane. Every night is one of a few kinds, or several at once, and each changes something: a
 * starfall, a full moon, a new moon, a migration of whales, a storm of dreams, a gathering.
 */
public final class Nights {
    public static final int STARFALL = 1, FULL_MOON = 2, NEW_MOON = 4, MIGRATION = 8, STORM = 16, GATHERING = 32;
    public static final String[] NAMES = {"starfall", "full_moon", "new_moon", "migration", "dream_storm", "gathering"};
    private static int flags = -1;
    /** For checks: the kind of night to have, whatever the sky says; -1 to leave it to the sky. */
    public static int forced = -1;
    /** What each walker has been told of the night already. */
    private static final Map<UUID, Integer> TOLD = new HashMap<>();

    private Nights() {
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(Nights::tick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            flags = -1;
            forced = -1;
            TOLD.clear();
            PlaneField.fast = false;
        });
        net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> Net.night(handler.player, flags(server)));
        // in a starfall the lodes of the plane give twice
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, be) -> {
            if (world instanceof ServerWorld sw && Plane.is(world) && state.isOf(ModBlocks.DREAM_LODE) && is(sw.getServer(), STARFALL) && !player.isCreative()) {
                Block.dropStack(sw, pos, new ItemStack(ModItems.DREAM, 2 + sw.random.nextInt(2)));
            }
        });
    }

    /** The count of nights: every night of the waking world has its number, and the plane's kind of night goes by it. */
    public static long night(MinecraftServer server) {
        return (server.getOverworld().getTimeOfDay() + 6000L) / 24000L;
    }

    private static int reckon(MinecraftServer server) {
        if (forced >= 0) {
            return forced | (Fair.up() ? GATHERING : 0);
        }
        ServerWorld ow = server.getOverworld();
        long night = night(server);
        int out = 0;
        // a starfall one night in five, a migration one night in seven: by the number of the night, so that everyone has the same
        if (Math.floorMod(PlaneField.hash(PlaneField.salt + 911, (int)night, 3), 5L) == 0L) {
            out |= STARFALL;
        }
        if (Math.floorMod(PlaneField.hash(PlaneField.salt + 919, (int)night, 7), 7L) == 0L) {
            out |= MIGRATION;
        }
        int phase = ow.getMoonPhase();
        out |= phase == 0 ? FULL_MOON : phase == 4 ? NEW_MOON : 0;
        if (ow.isThundering()) {
            out |= STORM;
        }
        if (Fair.up()) {
            out |= GATHERING;
        }
        // somebody may have asked the one who sleeps at the bottom of the deep for such a night
        out |= com.windykindy49.dreamrift.deep.vigil.Murmur.night(server);
        return out;
    }

    public static int flags(MinecraftServer server) {
        if (flags < 0) {
            flags = reckon(server);
            PlaneField.fast = (flags & FULL_MOON) != 0;
        }
        return flags;
    }

    public static boolean is(MinecraftServer server, int what) {
        return (flags(server) & what) != 0;
    }

    private static void tell(ServerPlayerEntity player, int now) {
        Integer told = TOLD.put(player.getUuid(), now);
        Net.night(player, now);
        int fresh = now & ~(told == null ? 0 : told);
        if (fresh != 0) {
            player.playSound(ModSounds.NIGHT_TURN, SoundCategory.AMBIENT, 0.8F, 1.0F);
        }
        for (int i = 0; i < NAMES.length; i++) {
            if ((fresh & 1 << i) != 0) {
                Sonnik.learn(player, NAMES[i]);
            }
        }
    }

    private static void tick(MinecraftServer server) {
        if (server.getTicks() % 40 != 11) {
            return;
        }
        int now = reckon(server);
        if (now != flags) {
            flags = now;
            PlaneField.fast = (now & FULL_MOON) != 0;
            // the current of the streams is reckoned on every dreamer's own side too: all of them are told, wherever they are
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                Net.night(player, now);
            }
        }
        ServerWorld plane = Plane.world(server);
        if (plane == null) {
            return;
        }
        TOLD.keySet().removeIf(u -> {
            ServerPlayerEntity p = server.getPlayerManager().getPlayer(u);
            return p == null || !Plane.is(p.getWorld());
        });
        for (ServerPlayerEntity player : plane.getPlayers()) {
            if (!SleepManager.isAsleep(player) || player.isSpectator()) {
                continue;
            }
            if (!Integer.valueOf(now).equals(TOLD.get(player.getUuid()))) {
                tell(player, now);
            }
            around(plane, player, now);
        }
    }

    /** A dream falls out of the sky onto a stream somewhere near a walker. Returns where it will come down, or null if there was no stream to fall on. */
    public static BlockPos star(ServerWorld plane, ServerPlayerEntity player) {
        Random random = player.getRandom();
        BlockPos on = PlaneLife.onStream(plane, player.getX(), player.getZ(), 5.0, 26.0, random);
        // not right before a tear, where the stream would let it fall again before anybody could get there
        for (int n = 0; n < 5 && on != null && !PlaneField.bears(on.getX() + 0.5, on.getZ() + 0.5, 20.0); n++) {
            BlockPos other = PlaneLife.onStream(plane, player.getX(), player.getZ(), 5.0, 26.0, random);
            on = other == null ? on : other;
        }
        if (on == null) {
            return null;
        }
        ItemEntity star = new ItemEntity(plane, on.getX() + 0.5, on.getY() + 18.0, on.getZ() + 0.5, new ItemStack(ModItems.DREAM), 0.0, -0.4, 0.0);
        star.setGlowing(true);
        star.setPickupDelay(20);
        plane.spawnEntity(star);
        plane.spawnParticles(ModParticles.DREAM_DUST, on.getX() + 0.5, on.getY() + 9.0, on.getZ() + 0.5, 30, 0.1, 5.0, 0.1, 0.0);
        plane.playSound(null, on, ModSounds.STAR_FALL, SoundCategory.AMBIENT, 1.2F, 0.9F + random.nextFloat() * 0.3F);
        DreamerState.of(player).bump("stars_seen", 1);
        return on;
    }

    /** What the night does about one walker. */
    private static void around(ServerWorld plane, ServerPlayerEntity player, int now) {
        Random random = player.getRandom();
        if ((now & STARFALL) != 0 && random.nextInt(8) == 0
            && plane.getEntitiesByClass(ItemEntity.class, new Box(player.getBlockPos()).expand(40.0, 30.0, 40.0), e -> e.getStack().isOf(ModItems.DREAM)).size() < 10) {
            star(plane, player);
        }
        if ((now & FULL_MOON) != 0) {
            // under a full moon the moon glass of the plane shines like a lantern: what is hidden near it shows
            for (BlockPos p : BlockPos.iterate(player.getBlockPos().add(-5, -2, -5), player.getBlockPos().add(5, 4, 5))) {
                if (plane.getBlockState(p).isOf(ModBlocks.MOON_GLASS)) {
                    Hidden.light(player);
                    break;
                }
            }
        }
        if ((now & NEW_MOON) != 0) {
            // under a new moon onirite shines through the stone it lies under
            for (BlockPos p : BlockPos.iterate(player.getBlockPos().add(-12, -14, -12), player.getBlockPos().add(12, 0, 12))) {
                BlockState state = plane.getBlockState(p);
                if (state.isOf(ModBlocks.ONIRITE_ORE)) {
                    plane.spawnParticles(player, ModParticles.EDGE_SHARD, true, p.getX() + 0.5, PlaneField.level(p.getX(), p.getZ()) + 1.15, p.getZ() + 0.5, 3, 0.2, 0.05, 0.2, 0.0);
                    plane.spawnParticles(player, ModParticles.EDGE_SHARD, true, p.getX() + 0.5, p.getY() - 0.3, p.getZ() + 0.5, 2, 0.2, 0.1, 0.2, 0.0);
                }
            }
        }
    }
}
