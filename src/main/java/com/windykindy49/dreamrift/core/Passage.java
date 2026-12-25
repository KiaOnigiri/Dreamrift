package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.Dreamrift;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** How one goes from waking into sleep and out of it, as the one who goes is to see it. The word of it comes just before the going. */
public enum Passage {
    /** Lies in bed, and the lids grow heavy: so many ticks yet. With none, sleep has not come after all; with less than none it has, and the dream is being laid out. */
    DROWSY,
    /** Has fallen asleep. */
    ASLEEP,
    /** Has slept enough, or chose to wake. */
    AWAKE,
    /** Is torn out of sleep. */
    START,
    /** Has fallen out of the dream, into their own bed. */
    FALL;

    public static final Identifier PACKET = Dreamrift.id("passage");
    /** How high over a bed the eye of whoever lies in it is, as the game has it. */
    private static final double EYE = 1.1875;
    /** And how high over the ground, where there is none. */
    public static final double LOW = 0.35;

    /** {@code pillow} is where the eye is when one comes to: on the pillow of the bed in that world, or by the ground; null if one comes to on one's feet. */
    public void send(ServerPlayerEntity player, Vec3d pillow, int ticks) {
        if (!ServerPlayNetworking.canSend(player, PACKET)) {
            return;
        }
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeByte(this.ordinal());
        buf.writeVarInt(ticks);
        buf.writeBoolean(pillow != null);
        if (pillow != null) {
            buf.writeDouble(pillow.x);
            buf.writeDouble(pillow.y);
            buf.writeDouble(pillow.z);
        }
        ServerPlayNetworking.send(player, PACKET, buf);
    }

    /** Where the eye of whoever lies in this bed is; {@code head} is the head of the bed. */
    public static Vec3d pillow(BlockPos head) {
        return new Vec3d(head.getX() + 0.5, head.getY() + EYE, head.getZ() + 0.5);
    }

    /** Where the eye of whoever lies on the ground is; {@code feet} is where they would stand. */
    public static Vec3d ground(Vec3d feet) {
        return feet.add(0.0, LOW, 0.0);
    }

    /** Which way whoever lies in this bed looks: to its foot. */
    public static float look(BlockState bed) {
        return MathHelper.wrapDegrees(bed.get(BedBlock.FACING).asRotation() + 180.0F);
    }
}
