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
        ServerPlayNetworking.registerGlobalReceiver(CHOSEN, (server, player, handler, buf, sender) -> {
            boolean with = buf.readBoolean();
            server.execute(() -> {
                NightRun run = Rooms.run(player);
                if (run != null) {
                    run.bogeyman.chosen(player, with);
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

    /** Somebody very large has set down a foot: how hard, and where. */
    public static final Identifier SHAKES = Dreamrift.id("bed_shakes");
    /** What is to become of him who is afraid of the dark himself now: it is asked, and answered. */
    public static final Identifier CHOICE = Dreamrift.id("bed_choice"), CHOSEN = Dreamrift.id("bed_chosen");

    public static void shakes(ServerPlayerEntity player, float hard, net.minecraft.util.math.Vec3d where) {
        for (ServerPlayerEntity p : player.getServerWorld().getPlayers()) {
            float near = (float)Math.max(0.0, 1.0 - Math.sqrt(p.squaredDistanceTo(where)) / 24.0);
            if (near > 0.0F) {
                PacketByteBuf buf = PacketByteBufs.create();
                buf.writeFloat(hard * near);
                send(p, SHAKES, buf);
            }
        }
    }

    public static void shakes(NightRun run, float hard, net.minecraft.util.math.Vec3d where) {
        for (ServerPlayerEntity p : run.players()) {
            float near = (float)Math.max(0.0, 1.0 - Math.sqrt(p.squaredDistanceTo(where)) / (hard > 0.8F ? 190.0 : 60.0));
            if (near > 0.0F) {
                PacketByteBuf buf = PacketByteBufs.create();
                buf.writeFloat(hard * near);
                send(p, SHAKES, buf);
            }
        }
    }

    /** Asks what is to become of him. {@code known}: what became of him till now, see {@link com.windykindy49.dreamrift.bed.night.Bogeyman#known}. */
    public static void choice(ServerPlayerEntity player, int known) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeByte(known);
        // (who goes with them now, and would go no longer)
        buf.writeByte(com.windykindy49.dreamrift.core.Companions.kind(com.windykindy49.dreamrift.core.DreamerState.of(player)));
        send(player, CHOICE, buf);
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
        buf.writeVarInt(run.darkness());
        buf.writeVarInt(NightRun.DAWN);
        buf.writeByte(run.night());
        buf.writeFloat(run.fear());
        buf.writeVarInt(run.child.lullaby());
        buf.writeByte(net.minecraft.util.math.MathHelper.clamp((int)(player.getServer().getOverworld().getLunarTime() / 24000L % 8L), 0, 7));
        buf.writeFloat(run.child.breathing());
        send(player, NIGHT, buf);
    }
}
