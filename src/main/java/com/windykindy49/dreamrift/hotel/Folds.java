package com.windykindy49.dreamrift.hotel;

import java.util.EnumSet;
import java.util.Set;
import net.minecraft.network.packet.s2c.play.PositionFlag;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;

/**
 * Folds in space. The game can be told to add something to where a player is, instead of where to put them: their speed, their look and the
 * smoothness of the picture are kept, so between two places that look alike such a step cannot be seen. A corridor that has no end, a stair that
 * comes back to itself, a passage behind a curtain are all made of this.
 */
public final class Folds {
    private static final Set<PositionFlag> ALL = EnumSet.allOf(PositionFlag.class);

    private Folds() {
    }

    /** Moves the player by so much, unnoticed. */
    public static void by(ServerPlayerEntity player, double dx, double dy, double dz) {
        float fallen = player.fallDistance;
        player.networkHandler.requestTeleport(player.getX() + dx, player.getY() + dy, player.getZ() + dz, player.getYaw(), player.getPitch(), ALL);
        player.networkHandler.syncWithPlayerPosition();
        player.fallDistance = dy > 0.0 ? 0.0F : fallen;
        player.getServerWorld().getChunkManager().updatePosition(player);
    }

    /** Puts the player somewhere else, facing where they are told to. For when the eyes are covered. */
    public static void to(ServerPlayerEntity player, Vec3d at, float yaw) {
        player.stopRiding();
        player.networkHandler.requestTeleport(at.x, at.y, at.z, yaw, player.getPitch());
        player.networkHandler.syncWithPlayerPosition();
        player.fallDistance = 0.0F;
        player.getServerWorld().getChunkManager().updatePosition(player);
    }
}
