package com.windykindy49.dreamrift.deep.net;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.Diver;
import com.windykindy49.dreamrift.deep.Ferry;
import com.windykindy49.dreamrift.deep.Gifts;
import com.windykindy49.dreamrift.deep.Ocean;
import com.windykindy49.dreamrift.deep.Photos;
import com.windykindy49.dreamrift.deep.entity.BellEntity;
import com.windykindy49.dreamrift.deep.entity.FerrywomanEntity;
import com.windykindy49.dreamrift.deep.item.DeepItems;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

/** What the server tells the game of a diver, and what that asks of the server. */
public final class DeepNet {
    // to the diver
    public static final Identifier VEIL = Dreamrift.id("deep_veil"), STATE = Dreamrift.id("deep_state"), TURN = Dreamrift.id("deep_turn"), FERRY = Dreamrift.id("deep_ferry"), EXPOSE = Dreamrift.id("deep_expose"),
        PICTURE = Dreamrift.id("deep_picture"), OPEN = Dreamrift.id("deep_open"), LEDGER = Dreamrift.id("deep_ledger"), HUSH = Dreamrift.id("deep_hush"), GOLDFISH = Dreamrift.id("deep_goldfish"), THINGS = Dreamrift.id("deep_things"), STIR = Dreamrift.id("deep_stir"),
        SLEEPERS = Dreamrift.id("deep_sleepers"), WARM = Dreamrift.id("deep_warm"), MOON = Dreamrift.id("deep_moon"), TIN = Dreamrift.id("deep_tin"), KEPT = Dreamrift.id("deep_kept");
    // from the diver
    public static final Identifier TAKEN = Dreamrift.id("deep_taken"), ASK = Dreamrift.id("deep_ask"), DEAL = Dreamrift.id("deep_deal"), BELL = Dreamrift.id("deep_bell"), WAY = Dreamrift.id("deep_way"), NAME = Dreamrift.id("deep_name"), ASK_FISH = Dreamrift.id("deep_ask_fish"), PAGE = Dreamrift.id("deep_page"), WINGS = Dreamrift.id("deep_wings"),
        SAY = Dreamrift.id("deep_say"), KEEP = Dreamrift.id("deep_keep"), LEAP = Dreamrift.id("deep_leap");
    /** What is done in the bell: the thing at one's hand is used; the descent is begun from a buoy (its layer added). */
    public static final int USE = 0, FROM = 1, FIRE = 100, LISTEN = 101;
    /** No more pictures than this are sent to one player in a second. */
    private static final int PICTURES = 12;
    private static final Map<UUID, int[]> SENT = new HashMap<>();

    private DeepNet() {
    }

    public static void initServer() {
        ServerPlayNetworking.registerGlobalReceiver(TAKEN, (server, player, handler, buf, sender) -> {
            int number = buf.readVarInt();
            byte[] picture = buf.readByteArray(Photos.BYTES);
            server.execute(() -> Photos.receive(player, number, picture));
        });
        ServerPlayNetworking.registerGlobalReceiver(ASK, (server, player, handler, buf, sender) -> {
            int id = buf.readVarInt();
            server.execute(() -> picture(player, id));
        });
        ServerPlayNetworking.registerGlobalReceiver(DEAL, (server, player, handler, buf, sender) -> {
            boolean part = buf.readBoolean();
            int index = buf.readVarInt();
            server.execute(() -> {
                if (Deep.is(player.getWorld()) && player.isAlive()) {
                    if (part) {
                        Ferry.part(player, index);
                    } else {
                        Ferry.trade(player, index);
                    }
                }
            });
        });
        ServerPlayNetworking.registerGlobalReceiver(WINGS, (server, player, handler, buf, sender) -> server.execute(() -> com.windykindy49.dreamrift.deep.wakeful.Ways.beats(player)));
        ServerPlayNetworking.registerGlobalReceiver(LEAP, (server, player, handler, buf, sender) -> server.execute(() -> com.windykindy49.dreamrift.deep.wakeful.Named.leaps(player)));
        ServerPlayNetworking.registerGlobalReceiver(SAY, (server, player, handler, buf, sender) -> {
            int what = buf.readVarInt();
            server.execute(() -> {
                if (player.isAlive() && (player.getMainHandStack().isOf(com.windykindy49.dreamrift.deep.DeepThings.TIN) || player.getOffHandStack().isOf(com.windykindy49.dreamrift.deep.DeepThings.TIN))) {
                    com.windykindy49.dreamrift.deep.vigil.Murmur.says(player, what);
                }
            });
        });
        ServerPlayNetworking.registerGlobalReceiver(KEEP, (server, player, handler, buf, sender) -> {
            int which = buf.readVarInt();
            server.execute(() -> com.windykindy49.dreamrift.deep.Kept.choose(player, which));
        });
        ServerPlayNetworking.registerGlobalReceiver(ASK_FISH, (server, player, handler, buf, sender) -> {
            int id = buf.readVarInt(), index = buf.readVarInt();
            server.execute(() -> {
                if (player.isAlive()) {
                    com.windykindy49.dreamrift.deep.entity.GoldfishEntity.deal(player, id, index);
                }
            });
        });
        ServerPlayNetworking.registerGlobalReceiver(BELL, (server, player, handler, buf, sender) -> {
            int what = buf.readVarInt();
            server.execute(() -> {
                if (player.getVehicle() instanceof BellEntity bell) {
                    if (what == USE) {
                        bell.use(player);
                    } else if (what == FIRE) {
                        bell.fire(player);
                    } else if (what == LISTEN) {
                        if (bell.has(com.windykindy49.dreamrift.deep.Diver.SONAR)) {
                            bell.listen(!bell.listens());
                        }
                    } else {
                        bell.from(player, what - FROM);
                    }
                }
            });
        });
        ServerPlayNetworking.registerGlobalReceiver(WAY, (server, player, handler, buf, sender) -> server.execute(() -> Gifts.way(player)));
        ServerPlayNetworking.registerGlobalReceiver(NAME, (server, player, handler, buf, sender) -> {
            boolean main = buf.readBoolean();
            String name = buf.readString(DeepItems.Tag.LONG);
            server.execute(() -> DeepItems.Tag.write(player, main ? net.minecraft.util.Hand.MAIN_HAND : net.minecraft.util.Hand.OFF_HAND, name));
        });
        ServerPlayNetworking.registerGlobalReceiver(PAGE, (server, player, handler, buf, sender) -> {
            boolean main = buf.readBoolean();
            int index = buf.readVarInt();
            server.execute(() -> DeepItems.Album.takeOut(player, main ? net.minecraft.util.Hand.MAIN_HAND : net.minecraft.util.Hand.OFF_HAND, index));
        });
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            Diver diver = Diver.peek(handler.player);
            if (diver != null) {
                state(handler.player, diver);
                com.windykindy49.dreamrift.deep.wakeful.Things all = com.windykindy49.dreamrift.deep.wakeful.Things.of(handler.player);
                things(handler.player, all, null, java.util.List.of(), false);
            }
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> SENT.remove(handler.player.getUuid()));
    }

    private static void send(ServerPlayerEntity player, Identifier what, PacketByteBuf buf) {
        // the checks have players with nobody behind them
        if (player.networkHandler != null && ServerPlayNetworking.canSend(player, what)) {
            ServerPlayNetworking.send(player, what, buf);
        }
    }

    /** The picture goes over into a haze and comes out of it elsewhere: there is no loading to be seen in a dream. */
    public static void veil(ServerPlayerEntity player, boolean water) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBoolean(water);
        send(player, VEIL, buf);
    }

    /** All that a diver's own game shows by: how much they remember, what they have forgotten, what they have been given, and the holes in their log. */
    public static void state(ServerPlayerEntity player, Diver diver) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBoolean(Deep.is(player.getWorld()));
        buf.writeVarInt(Math.round(diver.memory));
        buf.writeVarInt(Math.round(diver.most()));
        buf.writeVarInt(diver.bits);
        buf.writeVarInt(diver.deeds);
        buf.writeVarInt(diver.parts);
        buf.writeVarInt(diver.stolenSlot + 1);
        buf.writeBoolean(diver.wayUsed);
        for (int b : diver.buoys) {
            buf.writeVarInt(b);
        }
        buf.writeVarInt(diver.holes.size());
        diver.holes.forEach((chapter, holes) -> {
            buf.writeString(chapter);
            buf.writeVarInt(holes);
        });
        Ocean ocean = Deep.is(player.getWorld()) ? Ocean.at(player.getX()) : null;
        buf.writeVarInt(ocean == null ? 0 : ocean.x());
        buf.writeLong(ocean == null ? 0L : ocean.seed);
        send(player, STATE, buf);
    }

    /** What is in this hand is opened on the screen: a photograph, an album, a letter, a tag to be written. */
    public static void open(ServerPlayerEntity player, int what, net.minecraft.util.Hand hand) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(what);
        buf.writeBoolean(hand == net.minecraft.util.Hand.MAIN_HAND);
        send(player, OPEN, buf);
    }

    /** The book of the office lies open. */
    public static void ledger(ServerPlayerEntity player, com.windykindy49.dreamrift.deep.Anchorage.Kept kept) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeString(kept.owner());
        buf.writeBoolean(kept.moored());
        send(player, LEDGER, buf);
    }

    /**
     * What a dreamer's own game knows of their woken things: what lies on their table; of that, how much it has lived through, how much the next memory asks for and which there are to choose among, each
     * with how much there is of what it comes of; and in short of all those that are awake.
     */
    public static void things(ServerPlayerEntity player, com.windykindy49.dreamrift.deep.wakeful.Things all, com.windykindy49.dreamrift.deep.wakeful.Things.Thing t, java.util.List<com.windykindy49.dreamrift.deep.wakeful.Memories> offers,
        boolean works) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeItemStack(all.lies);
        buf.writeBoolean(works);
        buf.writeBoolean(t != null);
        if (t != null) {
            buf.writeVarInt(t.deeds());
            buf.writeVarInt(t.next());
            buf.writeVarInt(offers.size());
            for (com.windykindy49.dreamrift.deep.wakeful.Memories m : offers) {
                buf.writeVarInt(m.ordinal());
                buf.writeVarInt(t.count(m.counts));
            }
        }
        buf.writeVarInt(all.all.size());
        for (com.windykindy49.dreamrift.deep.wakeful.Things.Thing one : all.all) {
            buf.writeString(one.what);
            buf.writeVarInt(one.deeds());
            buf.writeVarInt(one.memories.size());
        }
        send(player, THINGS, buf);
    }

    /** What they hold in this hand gives a start. */
    public static void stir(ServerPlayerEntity player, Hand hand) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBoolean(hand == Hand.MAIN_HAND);
        send(player, STIR, buf);
    }

    /** A bottle of silence has been broken there. */
    public static void hush(net.minecraft.server.world.ServerWorld world, Vec3d at, int reach, int ticks) {
        for (ServerPlayerEntity player : world.getPlayers(p -> p.squaredDistanceTo(at) < 96.0 * 96.0)) {
            PacketByteBuf buf = PacketByteBufs.create();
            buf.writeDouble(at.x);
            buf.writeDouble(at.y);
            buf.writeDouble(at.z);
            buf.writeVarInt(reach);
            buf.writeVarInt(ticks);
            send(player, HUSH, buf);
        }
    }

    /** The goldfish shows what it has, for as long as it knows whom it shows it to. */
    public static void goldfish(ServerPlayerEntity player, com.windykindy49.dreamrift.deep.entity.GoldfishEntity fish) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(fish.getId());
        buf.writeVarInt(fish.left(player));
        send(player, GOLDFISH, buf);
    }

    /** Who sleeps on the server just now: what they are called, and which skin is theirs, told by their number. For the eye that sees them all. */
    public static void sleepers(ServerPlayerEntity player) {
        java.util.List<ServerPlayerEntity> all = new java.util.ArrayList<>();
        for (ServerPlayerEntity p : player.getServer().getPlayerManager().getPlayerList()) {
            if (com.windykindy49.dreamrift.core.SleepManager.isAsleep(p) || p.isSleeping()) {
                all.add(p);
            }
        }
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(Math.min(24, all.size()));
        for (int i = 0; i < Math.min(24, all.size()); i++) {
            buf.writeUuid(all.get(i).getUuid());
            buf.writeString(all.get(i).getGameProfile().getName());
        }
        send(player, SLEEPERS, buf);
    }

    /** A warm wind goes by, for so many ticks. */
    public static void warm(ServerPlayerEntity player, int ticks) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(ticks);
        send(player, WARM, buf);
    }

    /** Which moon stands tonight by the grace of the one who sleeps, and till when. */
    public static void moon(ServerPlayerEntity player, int phase, long until) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(phase);
        buf.writeVarLong(until);
        send(player, MOON, buf);
    }

    /** He listens: one may say something into the tin. */
    public static void tin(ServerPlayerEntity player) {
        send(player, TIN, PacketByteBufs.create());
    }

    /** One of these things one may keep: which? */
    public static void kept(ServerPlayerEntity player, java.util.List<net.minecraft.item.ItemStack> among) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(among.size());
        among.forEach(buf::writeItemStack);
        send(player, KEPT, buf);
    }

    /** The last of it is gone. */
    public static void turn(ServerPlayerEntity player) {
        send(player, TURN, PacketByteBufs.create());
    }

    /** The ferrywoman's things are shown. */
    public static void ferry(ServerPlayerEntity player, FerrywomanEntity her, Diver diver) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(her.getId());
        buf.writeVarInt(diver.parts);
        buf.writeVarInt(diver.deeds);
        send(player, FERRY, buf);
    }

    /** The picture may be taken now; and who stands in it that was not there. */
    public static void expose(ServerPlayerEntity player, int number, Vec3d stranger) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(number);
        buf.writeBoolean(stranger != null);
        if (stranger != null) {
            buf.writeDouble(stranger.x);
            buf.writeDouble(stranger.y);
            buf.writeDouble(stranger.z);
        }
        send(player, EXPOSE, buf);
    }

    private static void picture(ServerPlayerEntity player, int id) {
        int now = player.getServer().getTicks() / 20;
        int[] sent = SENT.computeIfAbsent(player.getUuid(), k -> new int[2]);
        if (sent[0] != now) {
            sent[0] = now;
            sent[1] = 0;
        }
        if (sent[1]++ >= PICTURES) {
            return;                                                          // it is asked for again by and by
        }
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(id);
        buf.writeByteArray(Photos.picture(player.getServer(), id));
        send(player, PICTURE, buf);
    }
}
