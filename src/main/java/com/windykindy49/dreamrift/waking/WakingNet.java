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
    /** Who is not in their own skin, and in whose. */
    public static final Identifier BEAST = Dreamrift.id("waking_beast");
    /** He says something, and so and so can be answered; or he says no more. A word of his in passing. And, from the player, which answer it was. */
    public static final Identifier TALK = Dreamrift.id("waking_talk"), HUSH = Dreamrift.id("waking_hush"), SAYS = Dreamrift.id("waking_says"), ANSWER = Dreamrift.id("waking_answer");
    /** From whoever is a beast: they have called, or struck out with a paw. */
    public static final Identifier BEAST_DOES = Dreamrift.id("waking_beast_does");
    /** From the player: they have noticed something their own game showed them; they have made a check; they want their moment. */
    public static final Identifier SAW = Dreamrift.id("waking_saw"), CHECK = Dreamrift.id("waking_check"), ASK_LUCID = Dreamrift.id("waking_ask_lucid");

    /** From the player: the world they were on their way to, whichever it is, has come before their eyes, and they are opening. */
    public static final Identifier OPENS = Dreamrift.id("waking_opens");
    /** What is written on the sheet one has picked up. */
    public static final Identifier NOTE = Dreamrift.id("waking_note");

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
        ServerPlayNetworking.registerGlobalReceiver(BEAST_DOES, (server, player, handler, buf, sender) -> {
            boolean paw = buf.readBoolean();
            server.execute(() -> {
                Morning m = Morning.in(player);
                if (m != null && m.scene instanceof OtherEyes scene && Beast.of(player) != null) {
                    if (paw) {
                        player.swingHand(net.minecraft.util.Hand.MAIN_HAND);
                        scene.paws(m, player);
                    } else {
                        scene.says(m, player);
                    }
                }
            });
        });
        ServerPlayNetworking.registerGlobalReceiver(ANSWER, (server, player, handler, buf, sender) -> {
            int which = buf.readVarInt();
            server.execute(() -> {
                Morning m = Morning.in(player);
                if (m != null && m.scene instanceof Table table) {
                    table.answered(m, player, which);
                }
            });
        });
        ServerPlayNetworking.registerGlobalReceiver(OPENS, (server, player, handler, buf, sender) -> server.execute(() -> Morning.opens(player)));
        ServerPlayNetworking.registerGlobalReceiver(ASK_LUCID, (server, player, handler, buf, sender) -> server.execute(() -> Lucid.ask(player)));
    }

    /** Whether the game of this one knows of the chapter, and will say when a morning has come before their eyes. */
    static boolean tells(ServerPlayerEntity player) {
        return ServerPlayNetworking.canSend(player, MORNING);
    }

    static void send(ServerPlayerEntity player, Identifier id, PacketByteBuf buf) {
        if (ServerPlayNetworking.canSend(player, id)) {
            ServerPlayNetworking.send(player, id, buf);
        }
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

    /** What he says, what can be said to it, how the questions before it went, how many there are, and whether he still has a voice to say it with. */
    static void talk(ServerPlayerEntity player, net.minecraft.text.Text says, java.util.List<net.minecraft.text.Text> replies, java.util.List<Boolean> marks, int of, boolean voice) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeText(says);
        buf.writeCollection(replies, PacketByteBuf::writeText);
        buf.writeCollection(marks, PacketByteBuf::writeBoolean);
        buf.writeVarInt(of);
        buf.writeBoolean(voice);
        send(player, TALK, buf);
    }

    static void hush(ServerPlayerEntity player) {
        send(player, HUSH, PacketByteBufs.empty());
    }

    static void says(ServerPlayerEntity player, net.minecraft.text.Text what) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeText(what);
        send(player, SAYS, buf);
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
        // where the stitch is to show: of many places the nearest few
        java.util.List<Box> near = new java.util.ArrayList<>();
        for (Box b : o.where) {
            near.add(b.offset(m.shot.shift, 0.0, 0.0));
        }
        Vec3d eye = player.getEyePos();
        near.sort(java.util.Comparator.comparingDouble(b -> b.getCenter().squaredDistanceTo(eye)));
        int[] ids = o.whom.stream().map(id -> player.getServerWorld().getEntity(id)).filter(e -> e != null).mapToInt(Entity::getId).toArray();
        stitch(player, n, near.subList(0, Math.min(near.size(), 6)), ids, o.what.how == Oddity.How.SKY ? Noticing.sky(m, o) : null);
    }

    /** From here on the notes are counted that go up in eight steps, and not in three. */
    public static final int OF_EIGHT = 10;

    /** A stitch of light shows on these things, on those who are meant, or in the sky; and the thread sounds, the n-th note of it. */
    static void stitch(ServerPlayerEntity player, int n, java.util.List<Box> on, int[] whom, Vec3d sky) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(n);
        buf.writeVarInt(on.size());
        for (Box b : on) {
            box(buf, b);
        }
        buf.writeIntArray(whom);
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
