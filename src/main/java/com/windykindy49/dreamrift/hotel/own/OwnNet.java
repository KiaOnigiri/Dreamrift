package com.windykindy49.dreamrift.hotel.own;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import com.windykindy49.dreamrift.Dreamrift;

/** What is said between the server and those who stand before a door of somebody's own, or before the desk about one. */
public final class OwnNet {
    /** To the player: what there is to be seen behind a door; that it stands open; that it has fallen shut; that they go through it now; what hangs outside of the windows. */
    public static final Identifier SIGHT = Dreamrift.id("own_sight"), OPEN = Dreamrift.id("own_open"), SHUT = Dreamrift.id("own_shut"), CROSS = Dreamrift.id("own_cross"), SKY = Dreamrift.id("own_sky"), DOORS = Dreamrift.id("own_doors");
    /** From the guest: this of their doors it is to be. */
    public static final Identifier LEAVE = Dreamrift.id("own_leave");

    private OwnNet() {
    }

    static void init() {
        OwnDesk.init();
        ServerPlayNetworking.registerGlobalReceiver(LEAVE, (server, player, handler, buf, sender) -> {
            int which = buf.readVarInt();
            server.execute(() -> Own.leaveBy(player, which));
        });
    }

    /** By which of their doors do they want to go? {@code here} is the one they have come by. */
    static void doors(ServerPlayerEntity p, Suite s, Suite.Hung here) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(s.doors.size());
        for (Suite.Hung h : s.doors) {
            buf.writeString(h.world);
            buf.writeBlockPos(h.pos);
            buf.writeBoolean(h.settled);
            buf.writeBoolean(h == here);
        }
        send(p, DOORS, buf);
    }

    static void send(ServerPlayerEntity p, Identifier id, PacketByteBuf buf) {
        if (ServerPlayNetworking.canSend(p, id)) {
            ServerPlayNetworking.send(p, id, buf);
        }
    }

    static void sight(ServerPlayerEntity p, Sight s) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(s.id);
        buf.writeByteArray(s.told);
        send(p, SIGHT, buf);
    }

    /** {@code room} and {@code yard} are the sights of the two ends; 0 for whoever is only to see that there is light. */
    static void open(ServerPlayerEntity p, int gate, RegistryKey<World> outer, BlockPos door, Direction in, BlockPos inner, int room, int yard) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(gate);
        buf.writeRegistryKey(outer);
        buf.writeBlockPos(door);
        buf.writeByte(in.getHorizontal());
        buf.writeBlockPos(inner);
        buf.writeVarInt(room);
        buf.writeVarInt(yard);
        send(p, OPEN, buf);
    }

    static void shut(ServerPlayerEntity p, int gate) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(gate);
        send(p, SHUT, buf);
    }

    /** They go through it in this very tick: no picture is to be held, and no screen to come between. */
    static void cross(ServerPlayerEntity p, int gate, boolean inwards) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(gate);
        buf.writeBoolean(inwards);
        send(p, CROSS, buf);
    }

    /** What hangs outside of the windows, and how large the number is; -1 when they are not in one any more. */
    static void sky(ServerPlayerEntity p, int what, int size) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeByte(what);
        buf.writeByte(size);
        send(p, SKY, buf);
    }
}
