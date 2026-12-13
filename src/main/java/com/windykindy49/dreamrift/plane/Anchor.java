package com.windykindy49.dreamrift.plane;

import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Nightmares;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;

import java.util.Map;
import java.util.UUID;

/**
 * The anchor of a dream: a thing of onirite and lodestone that a dreamer sets down on the plane. Whoever has one standing falls asleep
 * straight onto the plane beside it: their own dream is there as on any night, but they are not put into it, and the edge is not torn.
 * Used, the anchor lets its owner down into their own dream, and the way back out of that dream leads to the anchor again. One dreamer
 * has one anchor: a second one set down lets the first one go.
 */
public final class Anchor {
    public static final String KEY = "anchor";

    private Anchor() {
    }

    public static void init() {
        // an anchor is taken up by the one who set it down, and by no one else
        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, be) -> {
            if (!state.isOf(ModBlocks.DREAM_ANCHOR) || player.isCreative() || !(player instanceof ServerPlayerEntity sp)) {
                return true;
            }
            UUID owner = ownerOf(sp.getServer(), pos);
            if (owner == null || owner.equals(sp.getUuid())) {
                return true;
            }
            sp.sendMessage(Text.translatable("message.dreamrift.anchor.not_yours", name(sp.getServer(), owner)).formatted(Formatting.GRAY), true);
            return false;
        });
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, be) -> {
            if (state.isOf(ModBlocks.DREAM_ANCHOR) && player instanceof ServerPlayerEntity sp) {
                UUID owner = ownerOf(sp.getServer(), pos);
                if (owner != null) {
                    Dreamer d = DreamerState.peek(sp.getServer(), owner);
                    d.memory.remove(KEY);
                    if (owner.equals(sp.getUuid())) {
                        sp.sendMessage(Text.translatable("message.dreamrift.anchor.raised").formatted(Formatting.GRAY), true);
                    }
                }
            }
        });
    }

    /** Where this dreamer's anchor was set down; null if they have none. */
    public static BlockPos at(Dreamer d) {
        return d.memory.contains(KEY) ? BlockPos.fromLong(d.memory.getLong(KEY)) : null;
    }

    /** Where this dreamer's anchor stands now; null if they have none, or it is no longer there (and then it is forgotten). */
    public static BlockPos standing(MinecraftServer server, Dreamer d) {
        BlockPos at = at(d);
        ServerWorld plane = Plane.world(server);
        if (at == null || plane == null) {
            return null;
        }
        if (!plane.getBlockState(at).isOf(ModBlocks.DREAM_ANCHOR)) {
            d.memory.remove(KEY);
            return null;
        }
        return at;
    }

    /** Whose anchor stands at this spot; null if no one's. */
    public static UUID ownerOf(MinecraftServer server, BlockPos pos) {
        for (Map.Entry<UUID, Dreamer> e : DreamerState.of(server).all().entrySet()) {
            if (e.getValue().memory.contains(KEY) && e.getValue().memory.getLong(KEY) == pos.asLong()) {
                return e.getKey();
            }
        }
        return null;
    }

    static String name(MinecraftServer server, UUID who) {
        ServerPlayerEntity online = server.getPlayerManager().getPlayer(who);
        if (online != null) {
            return online.getGameProfile().getName();
        }
        return server.getUserCache() == null ? "?" : server.getUserCache().getByUuid(who).map(com.mojang.authlib.GameProfile::getName).orElse("?");
    }

    /** Why an anchor cannot be set down here by this player, as the end of a message key; null if it can. */
    public static String cannotSet(ServerPlayerEntity player, BlockPos pos) {
        if (!Plane.is(player.getWorld()) || !SleepManager.isDreaming(player)) {
            return "not_plane";
        }
        if (Nest.kept(pos)) {
            return "nest";
        }
        return null;
    }

    /** The anchor has been set down: the one this dreamer had before lets go. */
    public static void set(ServerPlayerEntity player, BlockPos pos) {
        MinecraftServer server = player.getServer();
        ServerWorld plane = Plane.world(server);
        Dreamer d = DreamerState.of(player);
        BlockPos was = at(d);
        if (was != null && !was.equals(pos) && plane.getBlockState(was).isOf(ModBlocks.DREAM_ANCHOR)) {
            plane.breakBlock(was, false);
        }
        d.memory.putLong(KEY, pos.asLong());
        plane.playSound(null, pos, ModSounds.ANCHOR_SET, SoundCategory.BLOCKS, 1.0F, 1.0F);
        plane.spawnParticles(ModParticles.DREAM_DUST, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, 24, 0.3, 0.5, 0.3, 0.02);
        player.sendMessage(Text.translatable(was != null ? "message.dreamrift.anchor.moved" : "message.dreamrift.anchor.set").formatted(Formatting.LIGHT_PURPLE), false);
        Sonnik.learn(player, "anchor");
    }

    /** Someone uses an anchor. Its owner is let down into their own dream; anyone else is told whose it is. */
    public static void use(ServerPlayerEntity player, BlockPos pos) {
        MinecraftServer server = player.getServer();
        UUID owner = ownerOf(server, pos);
        if (owner == null) {
            player.sendMessage(Text.translatable("message.dreamrift.anchor.adrift").formatted(Formatting.GRAY), true);
            return;
        }
        if (!owner.equals(player.getUuid())) {
            player.sendMessage(Text.translatable("message.dreamrift.anchor.whose", name(server, owner)).formatted(Formatting.GRAY), true);
            return;
        }
        Dreamer d = DreamerState.of(player);
        if (!SleepManager.isDreaming(player) || !d.onPlane || NestRun.inside(player)) {
            return;
        }
        d.viaAnchor = true;
        Plane.home(player, d);
        player.sendMessage(Text.translatable("message.dreamrift.anchor.home").formatted(Formatting.LIGHT_PURPLE), true);
    }

    /**
     * The dreamer has just fallen asleep into their own quiet dream. If their anchor stands, they are drawn out of the dream at once and
     * set down beside it. A nightmare is not skipped that way: it has to be dreamt.
     */
    public static boolean pull(ServerPlayerEntity player, Dreamer d) {
        MinecraftServer server = player.getServer();
        if (!DreamWorld.isDreamWorld(player.getWorld()) || !d.hostType.isEmpty() || d.guestOf != null || d.terror != null || Nightmares.of(player.getUuid()) != null) {
            return false;
        }
        BlockPos at = standing(server, d);
        if (at == null) {
            return false;
        }
        d.viaAnchor = true;
        d.dreamAt = player.getPos();
        if (!Plane.enter(player, d)) {
            d.viaAnchor = false;
            return false;
        }
        ServerWorld plane = Plane.world(server);
        plane.playSound(null, at, ModSounds.ANCHOR_PULL, SoundCategory.PLAYERS, 1.0F, 1.0F);
        plane.spawnParticles(ModParticles.DREAM_DUST, at.getX() + 0.5, at.getY() + 1.2, at.getZ() + 0.5, 30, 0.4, 0.8, 0.4, 0.03);
        player.sendMessage(Text.translatable("message.dreamrift.anchor.pulled").formatted(Formatting.LIGHT_PURPLE), true);
        d.bump("anchor_sleeps", 1);
        return true;
    }
}
