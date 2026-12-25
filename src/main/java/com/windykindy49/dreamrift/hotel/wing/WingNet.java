package com.windykindy49.dreamrift.hotel.wing;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

import com.windykindy49.dreamrift.Dreamrift;

/** What is said between the wing and the game of a player. */
public final class WingNet {
    /** To the guest: this postcard is held up to be read. */
    public static final Identifier CARD = Dreamrift.id("wing_card");
    /** From the guest: to this landing the lift is to go, beyond what fits on one row of buttons. */
    public static final Identifier LIFT = Dreamrift.id("wing_lift");

    private WingNet() {
    }

    static void init() {
        ServerPlayNetworking.registerGlobalReceiver(LIFT, (server, player, handler, buf, sender) -> {
            int landing = buf.readVarInt();
            server.execute(() -> com.windykindy49.dreamrift.hotel.HotelScreens.rideTo(player, landing));
        });
    }

    static void send(ServerPlayerEntity p, Identifier id, PacketByteBuf buf) {
        if (ServerPlayNetworking.canSend(p, id)) {
            ServerPlayNetworking.send(p, id, buf);
        }
    }

    static void card(ServerPlayerEntity p, int n) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeByte(n);
        send(p, CARD, buf);
    }
}
