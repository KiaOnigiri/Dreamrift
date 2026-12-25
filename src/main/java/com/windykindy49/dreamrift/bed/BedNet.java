package com.windykindy49.dreamrift.bed;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.bed.night.NightRun;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

/** The packets of the chapter. */
public final class BedNet {
    /** How the night stands: sent to all who are in the room, twice a second. */
    public static final Identifier NIGHT = Dreamrift.id("bed_night");
    /** How one goes under the bed: the edge of the blanket comes down over one's sight, one is on the other side, or one is on the way back. */
    public static final Identifier CRAWL = Dreamrift.id("bed_crawl");
    /** One is on the way out of the room, however it is: no edge of a blanket is to be left over one's eyes. (The light of the room is kept till one is in another world, or the last picture of it would be a false one.) */
    public static final Identifier OUT = Dreamrift.id("bed_out");
    /** Client to server: how far into the bed the wish to creep under it has got does not travel; that one is creeping does. */
    public static final Identifier CREEP = Dreamrift.id("bed_creep");

    private BedNet() {
    }

    static void initServer() {
        ServerPlayNetworking.registerGlobalReceiver(CREEP, (server, player, handler, buf, sender) -> {
            int id = buf.readVarInt();
            server.execute(() -> {
                if (player.getWorld().getEntityById(id) instanceof com.windykindy49.dreamrift.bed.entity.UnderlightEntity light && player.isSneaking() && light.squaredDistanceTo(player) < 9.0) {
                    Rooms.crawl(player, light.plot);
                }
            });
        });
        com.windykindy49.dreamrift.bed.draw.DrawNet.initServer();
    }

    public static void send(ServerPlayerEntity player, Identifier id, PacketByteBuf buf) {
        if (ServerPlayNetworking.canSend(player, id)) {
            ServerPlayNetworking.send(player, id, buf);
        }
    }

    public static void near(Entity who, Identifier id, Consumer<PacketByteBuf> write) {
        for (ServerPlayerEntity p : PlayerLookup.tracking(who)) {
            PacketByteBuf buf = PacketByteBufs.create();
            write.accept(buf);
            send(p, id, buf);
        }
    }

    public static final int THERE = 0, IN = 1, BACK = 2;

    public static void crawl(ServerPlayerEntity player, int how) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeByte(how);
        send(player, CRAWL, buf);
    }

    /** A car goes by outside. */
    public static final Identifier CAR = Dreamrift.id("bed_car");

    public static void car(ServerPlayerEntity player) {
        send(player, CAR, PacketByteBufs.create());
    }

    static void out(ServerPlayerEntity player) {
        send(player, OUT, PacketByteBufs.create());
    }

    public static void night(ServerPlayerEntity player, NightRun run) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(run.plot);
        buf.writeByte(run.phase().ordinal());
        buf.writeVarInt(run.ticks());
        buf.writeVarInt(NightRun.EVENING);
        buf.writeVarInt(NightRun.DARKNESS);
        buf.writeVarInt(NightRun.DAWN);
        buf.writeByte(run.night());
        buf.writeFloat(run.fear());
        buf.writeVarInt(run.child.lullaby());
        buf.writeByte(net.minecraft.util.math.MathHelper.clamp((int)(player.getServer().getOverworld().getLunarTime() / 24000L % 8L), 0, 7));
        buf.writeFloat(run.child.breathing());
        send(player, NIGHT, buf);
    }
}
