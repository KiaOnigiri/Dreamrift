package com.windykindy49.dreamrift.waking;

import com.windykindy49.dreamrift.Dreamrift;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** What passes between the server and the game of a dreamer in this chapter. None of it is ever put into words for the one who plays. */
public final class WakingNet {
    /** The picture on the screen is to stay as it is until the world that is coming has come. */
    public static final Identifier HOLD = Dreamrift.id("waking_hold");
    /** A false morning has begun, and this is wrong with it; or it is over. */
    public static final Identifier MORNING = Dreamrift.id("waking_morning"), OVER = Dreamrift.id("waking_over");
    /** It has been seen through: what is on the screen comes apart at the seams. */
    public static final Identifier SEAMS = Dreamrift.id("waking_seams");
    /** Something wrong has been noticed. */
    public static final Identifier STITCH = Dreamrift.id("waking_stitch");
    /** What this chapter knows of the player: which checks they have learnt, how many moments they have left tonight. */
    public static final Identifier STATE = Dreamrift.id("waking_state");
    /** What is known of the scene has changed. */
    public static final Identifier SCENE = Dreamrift.id("waking_scene");
    /** One's eyes close for a moment. */
    public static final Identifier BLINK = Dreamrift.id("waking_blink");
    /** The dream stands still. */
    public static final Identifier LUCID = Dreamrift.id("waking_lucid");
    /** From the player: they have noticed something their own game showed them; they have made a check; they want their moment. */
    public static final Identifier SAW = Dreamrift.id("waking_saw"), CHECK = Dreamrift.id("waking_check"), ASK_LUCID = Dreamrift.id("waking_ask_lucid");

    private WakingNet() {
    }

    static void initServer() {
        ServerPlayNetworking.registerGlobalReceiver(SAW, (server, player, handler, buf, sender) -> {
            String id = buf.readString(64);
            server.execute(() -> {
                Morning m = Morning.in(player);
                if (m == null) {
                    return;
                }
                for (Odd o : m.odd) {
                    if (o.what.id.equals(id) && o.what.how == Oddity.How.OWN) {
                        m.notice(o, player);
                    }
                }
            });
        });
        ServerPlayNetworking.registerGlobalReceiver(CHECK, (server, player, handler, buf, sender) -> {
            String id = buf.readString(32);
            server.execute(() -> Checks.made(player, id));
        });
        ServerPlayNetworking.registerGlobalReceiver(ASK_LUCID, (server, player, handler, buf, sender) -> server.execute(() -> Lucid.ask(player)));
    }

    static void send(ServerPlayerEntity player, Identifier id, PacketByteBuf buf) {
        if (ServerPlayNetworking.canSend(player, id)) {
            ServerPlayNetworking.send(player, id, buf);
        }
    }

    static void hold(ServerPlayerEntity player) {
        send(player, HOLD, PacketByteBufs.empty());
    }

    static void seams(ServerPlayerEntity player) {
        send(player, SEAMS, PacketByteBufs.empty());
    }

    static void scene(ServerPlayerEntity player, NbtCompound told) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeNbt(told);
        send(player, SCENE, buf);
    }

    /** One's eyes close, stay shut for so many ticks and open again; closing takes four. */
    static void blink(ServerPlayerEntity player, int shut) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(shut);
        send(player, BLINK, buf);
    }

    static void over(ServerPlayerEntity player) {
        send(player, OVER, PacketByteBufs.empty());
    }

    /** All that is wrong with the morning this player has come to, as far as their own game must know it to show it. */
    /** Tells the game of the dreamer what is wrong with this morning. False if somebody it is about is not to be found yet: then it has to be told again. */
    static boolean morning(ServerPlayerEntity player, Morning m) {
        boolean whole = true;
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(m.kind);
        buf.writeInt(m.shot.shift);
        buf.writeVarInt(m.odd.size());
        for (Odd o : m.odd) {
            buf.writeString(o.what.id);
            NbtCompound told = o.told.copy();
            told.remove("item");
            buf.writeNbt(told);
            int[] ids = o.whom.stream().map(id -> player.getServerWorld().getEntity(id)).filter(e -> e != null).mapToInt(Entity::getId).toArray();
            buf.writeIntArray(ids);
            whole &= ids.length == o.whom.size();
        }
        buf.writeNbt(m.scene.told(m));
        send(player, MORNING, buf);
        return whole;
    }

    static void stitch(ServerPlayerEntity player, Morning m, Odd o, int n) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(n);
        // where the stitch is to show: of many places the nearest few
        java.util.List<Box> near = new java.util.ArrayList<>();
        for (Box b : o.where) {
            near.add(b.offset(m.shot.shift, 0.0, 0.0));
        }
        Vec3d eye = player.getEyePos();
        near.sort(java.util.Comparator.comparingDouble(b -> b.getCenter().squaredDistanceTo(eye)));
        int most = Math.min(near.size(), 6);
        buf.writeVarInt(most);
        for (Box b : near.subList(0, most)) {
            box(buf, b);
        }
        int[] ids = o.whom.stream().map(id -> player.getServerWorld().getEntity(id)).filter(e -> e != null).mapToInt(Entity::getId).toArray();
        buf.writeIntArray(ids);
        Vec3d sky = o.what.how == Oddity.How.SKY ? Noticing.sky(m, o) : null;
        buf.writeBoolean(sky != null);
        if (sky != null) {
            buf.writeDouble(sky.x);
            buf.writeDouble(sky.y);
            buf.writeDouble(sky.z);
        }
        send(player, STITCH, buf);
    }

    static void box(PacketByteBuf buf, Box b) {
        buf.writeDouble(b.minX);
        buf.writeDouble(b.minY);
        buf.writeDouble(b.minZ);
        buf.writeDouble(b.maxX);
        buf.writeDouble(b.maxY);
        buf.writeDouble(b.maxZ);
    }
}
