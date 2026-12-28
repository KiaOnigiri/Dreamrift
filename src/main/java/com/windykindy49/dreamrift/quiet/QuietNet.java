package com.windykindy49.dreamrift.quiet;

import com.windykindy49.dreamrift.Dreamrift;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** What the game of one who watches is told: what the clock says and how fast it goes, each stroke of it, by which gates they come, and that it is over. */
public final class QuietNet {
    public static final Identifier CLOCK = Dreamrift.id("quiet_clock"), STROKE = Dreamrift.id("quiet_stroke"), GATES = Dreamrift.id("quiet_gates"), OVER = Dreamrift.id("quiet_over");
    /** Where the clock hangs in the sky: to the south, rather high. */
    public static final Vec3d SKY = new Vec3d(0.0, MathHelper.sin(0.62F), MathHelper.cos(0.62F));

    private QuietNet() {
    }

    private static void send(ServerPlayerEntity p, Identifier what, PacketByteBuf buf) {
        if (ServerPlayNetworking.canSend(p, what)) {
            ServerPlayNetworking.send(p, what, buf);
        }
    }

    /** What time it is there, how much later it gets in a tick, how many hours there are, and how it has ended if it has: 0 not yet, 1 well, 2 badly. */
    static void clock(ServerPlayerEntity p, Duty d) {
        PacketByteBuf buf = PacketByteBufs.create();
        float now = d.minutes();
        buf.writeFloat(now);
        buf.writeFloat(d.pace());
        // (as far as the hand may go by itself: where there is no end to the night, to the end of this hour)
        buf.writeVarInt(d.ward.endless() ? d.hours + d.more : d.hours);
        buf.writeByte(d.phase <= Duty.RUNS ? 0 : d.well ? 1 : 2);
        buf.writeVarInt(d.beat - d.ticks);
        buf.writeBlockPos(d.island.here);
        buf.writeByte(d.time());
        send(p, CLOCK, buf);
        // (the light of the world goes by the game's own time: till morning it is the light of a moon that stands high)
        p.networkHandler.sendPacket(new WorldTimeUpdateS2CPacket(p.getWorld().getTime(), QuietWorld.MIDNIGHT, false));
    }

    static void stroke(ServerPlayerEntity p, int stroke, int of) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(stroke);
        buf.writeVarInt(of);
        send(p, STROKE, buf);
    }

    static void gates(ServerPlayerEntity p, Duty d) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(d.gates.size());
        for (Duty.Gate g : d.gates) {
            buf.writeDouble(g.at().x);
            buf.writeDouble(g.at().y);
            buf.writeDouble(g.at().z);
        }
        send(p, GATES, buf);
    }

    static void over(ServerPlayerEntity p) {
        send(p, OVER, PacketByteBufs.empty());
    }
}
