package com.windykindy49.dreamrift.net;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.SleepManager;
import java.util.List;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

/** The packets of the mod. */
public final class Net {
    public static final Identifier DREAM_STATE = Dreamrift.id("dream_state");
    public static final Identifier MOON = Dreamrift.id("moon");
    public static final Identifier EDGE = Dreamrift.id("edge");
    public static final Identifier SONNIK = Dreamrift.id("sonnik");
    public static final Identifier WAKE = Dreamrift.id("wake");
    public static final Identifier NIGHTMARE = Dreamrift.id("nightmare");
    public static final Identifier OUTLINE = Dreamrift.id("outline");
    public static final Identifier WINDOW = Dreamrift.id("window");

    private Net() {
    }

    public static void initServer() {
        ServerPlayNetworking.registerGlobalReceiver(WAYPOST, (server, player, handler, buf, sender) -> {
            net.minecraft.util.math.BlockPos pos = buf.readBlockPos();
            String name = buf.readString(48);
            server.execute(() -> com.windykindy49.dreamrift.block.PlaneThings.Waypost.rename(player, pos, name));
        });
        ServerPlayNetworking.registerGlobalReceiver(LETTER_WRITE, (server, player, handler, buf, sender) -> {
            boolean main = buf.readBoolean();
            String text = buf.readString(com.windykindy49.dreamrift.plane.Bottles.LENGTH);
            server.execute(() -> com.windykindy49.dreamrift.plane.Bottles.write(player, main ? net.minecraft.util.Hand.MAIN_HAND : net.minecraft.util.Hand.OFF_HAND, text));
        });
        ServerPlayNetworking.registerGlobalReceiver(BOOK_READ, (server, player, handler, buf, sender) -> {
            String chapter = buf.readString(64);
            server.execute(() -> com.windykindy49.dreamrift.core.Sonnik.read(player, chapter));
        });
        ServerPlayNetworking.registerGlobalReceiver(BOOK_MARK, (server, player, handler, buf, sender) -> {
            String chapter = buf.readString(64);
            server.execute(() -> com.windykindy49.dreamrift.core.Sonnik.mark(player, chapter));
        });
        ServerPlayNetworking.registerGlobalReceiver(BOOK_ASK, (server, player, handler, buf, sender) -> {
            String what = buf.readString(160);
            server.execute(() -> com.windykindy49.dreamrift.core.Sonnik.ask(player, what));
        });
        ServerPlayNetworking.registerGlobalReceiver(STAR_LIGHT, (server, player, handler, buf, sender) -> {
            int constellation = buf.readVarInt();
            server.execute(() -> com.windykindy49.dreamrift.core.Stars.light(player, constellation));
        });
        ServerPlayNetworking.registerGlobalReceiver(NOTE, (server, player, handler, buf, sender) -> {
            net.minecraft.util.math.BlockPos pos = buf.readBlockPos();
            String text = buf.readString(96);
            server.execute(() -> {
                // the chalk is still in hand, and it wears as for any mark
                for (net.minecraft.util.Hand hand : net.minecraft.util.Hand.values()) {
                    net.minecraft.item.ItemStack chalk = player.getStackInHand(hand);
                    if (chalk.isOf(com.windykindy49.dreamrift.registry.ModItems.DREAMER_CHALK)) {
                        if (com.windykindy49.dreamrift.plane.Ruins.note(player, pos, text)) {
                            chalk.damage(1, player, p -> p.sendToolBreakStatus(hand));
                        }
                        return;
                    }
                }
            });
        });
        ServerPlayNetworking.registerGlobalReceiver(AIR_STEP, (server, player, handler, buf, sender) -> server.execute(() -> com.windykindy49.dreamrift.forge.ForgeEffects.airStep(player)));
        ServerPlayNetworking.registerGlobalReceiver(WAKE, (server, player, handler, buf, sender) -> server.execute(() -> {
            if (SleepManager.isDreaming(player)) {
                SleepManager.tryWake(player);
            } else {
                com.windykindy49.dreamrift.quiet.Quiet.rises(player);
            }
        }));
    }

    /** A dream begins or ends for a player; and whether they are to be told once more how one wakes. */
    public static void dreamState(ServerPlayerEntity player, boolean entered, boolean stormy, SleepManager.Wake reason, boolean told) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBoolean(entered);
        buf.writeBoolean(stormy);
        buf.writeByte(reason.ordinal());
        buf.writeBoolean(told);
        send(player, DREAM_STATE, buf);
    }

    public static void moon(ServerPlayerEntity player, int timeOfDay, boolean held, int sleepless, boolean stranger, int slept) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(timeOfDay);
        buf.writeBoolean(held);
        buf.writeVarInt(sleepless);
        buf.writeBoolean(stranger);
        buf.writeVarInt(slept);
        send(player, MOON, buf);
    }

    public static final Identifier NUMBERS = Dreamrift.id("numbers");
    public static final Identifier PAIRINGS = Dreamrift.id("pairings");

    /**
     * The pairings of the forge as this server's data has them. They are not recipes of the game and so are not sent with those;
     * this sends them just before, so that a mod that shows recipes on the game of one who joins has them when it gathers what to show.
     */
    public static void pairings(ServerPlayerEntity player) {
        PacketByteBuf buf = PacketByteBufs.create();
        java.util.List<com.windykindy49.dreamrift.forge.Forge.Combo> all = com.windykindy49.dreamrift.forge.Forge.combos();
        buf.writeVarInt(all.size());
        for (com.windykindy49.dreamrift.forge.Forge.Combo c : all) {
            buf.writeIdentifier(c.id());
            buf.writeString(c.property());
            buf.writeBoolean(c.big());
            buf.writeVarInt(c.target().ordinal());
            buf.writeVarInt(c.catalysts().size());
            for (net.minecraft.recipe.Ingredient catalyst : c.catalysts()) {
                catalyst.write(buf);
            }
            buf.writeVarInt(c.essence().size());
            for (String e : c.essence()) {
                buf.writeString(e);
            }
            buf.writeVarInt(c.vial());
        }
        send(player, PAIRINGS, buf);
    }

    /** The numbers this server has set otherwise than the mod was made with: the game of one who joins shows things by them. */
    public static void numbers(ServerPlayerEntity player) {
        PacketByteBuf buf = PacketByteBufs.create();
        java.util.Map<String, Double> changed = com.windykindy49.dreamrift.core.Numbers.changed();
        buf.writeVarInt(changed.size());
        changed.forEach((key, value) -> {
            buf.writeString(key);
            buf.writeDouble(value);
        });
        send(player, NUMBERS, buf);
    }

    public static final Identifier PLANE_SALT = Dreamrift.id("plane_salt");

    /** The number the lie of the common plane is worked out from: the client reads the current of a stream from it. */
    public static void planeSalt(ServerPlayerEntity player, long salt) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeLong(salt);
        buf.writeBoolean(com.windykindy49.dreamrift.plane.PlaneField.relief);
        buf.writeBoolean(com.windykindy49.dreamrift.plane.PlaneField.torn);
        send(player, PLANE_SALT, buf);
    }

    public static final Identifier GLOOM = Dreamrift.id("gloom");

    /** How deep in the Black Crypt the player is: 0 for not at all, 3 for behind its door. */
    public static void gloom(ServerPlayerEntity player, int level) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(level);
        send(player, GLOOM, buf);
    }

    public static final Identifier FORGED = Dreamrift.id("forged"), AIR_STEP = Dreamrift.id("air_step");

    /** What the armour on a sleeper's body can do: it goes on working in the dream, and the dreamer's own side has to know of it. */
    public static void forged(ServerPlayerEntity player, List<String> properties) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(properties.size());
        properties.forEach(buf::writeString);
        send(player, FORGED, buf);
    }

    public static final Identifier NIGHT = Dreamrift.id("night");

    /** What kind of night it is on the plane: the streams run by it, and the sky is drawn by it. */
    public static void night(ServerPlayerEntity player, int flags) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(flags);
        send(player, NIGHT, buf);
    }

    /** From the reader of the book: a chapter has been read; a chapter is to be marked, or to lose its mark; something the book tells of is to be done. */
    public static final Identifier BOOK_READ = Dreamrift.id("book_read"), BOOK_MARK = Dreamrift.id("book_mark"), BOOK_ASK = Dreamrift.id("book_ask");
    public static final Identifier BOOK_NOTE = Dreamrift.id("book_note");

    /** What stands under a chapter of the open book has changed while it was being read. */
    public static void note(ServerPlayerEntity player, String chapter, net.minecraft.text.Text text) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeString(chapter);
        buf.writeText(text);
        send(player, BOOK_NOTE, buf);
    }

    public static final Identifier STARS = Dreamrift.id("stars"), STAR_LIGHT = Dreamrift.id("star_light"), ORES = Dreamrift.id("ores");

    /** How many stars the player has to spend, and which they have lit. */
    public static void stars(ServerPlayerEntity player, int stars, int mask) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(stars);
        buf.writeVarInt(mask);
        send(player, STARS, buf);
    }

    /** Where onirite lies near one who sees it through stone. */
    public static void ores(ServerPlayerEntity player, List<net.minecraft.util.math.BlockPos> at) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(at.size());
        at.forEach(buf::writeBlockPos);
        send(player, ORES, buf);
    }

    public static final Identifier NOTE = Dreamrift.id("note");

    /** The one who put chalk to the floor of a ruin is asked what to write. */
    public static void note(ServerPlayerEntity player, net.minecraft.util.math.BlockPos pos) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBlockPos(pos);
        send(player, NOTE, buf);
    }

    public static final Identifier WAYPOST = Dreamrift.id("waypost");

    /** The one who set up a waypost is asked what to call it. */
    public static void waypost(ServerPlayerEntity player, net.minecraft.util.math.BlockPos pos, String name) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBlockPos(pos);
        buf.writeString(name);
        send(player, WAYPOST, buf);
    }

    public static final Identifier LETTER = Dreamrift.id("letter"), LETTER_WRITE = Dreamrift.id("letter_write");

    /** The one who holds a bottle for a letter is asked what to write in it. */
    public static void letter(ServerPlayerEntity player, net.minecraft.util.Hand hand, String text) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBoolean(hand == net.minecraft.util.Hand.MAIN_HAND);
        buf.writeString(text);
        send(player, LETTER, buf);
    }

    public static final Identifier SHEET = Dreamrift.id("sheet");

    /** What is written on something is read as it lies: a sheet of paper opens before the reader, with these lines on it. */
    public static void sheet(ServerPlayerEntity player, List<net.minecraft.text.Text> lines) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeCollection(lines, (b, line) -> b.writeText(ink(line)));
        send(player, SHEET, buf);
    }

    /** Colours chosen for the dark are not to be read on paper. */
    private static net.minecraft.text.Text ink(net.minecraft.text.Text line) {
        net.minecraft.text.MutableText out = line.copyContentOnly().setStyle(line.getStyle().withColor((net.minecraft.text.TextColor)null));
        line.getSiblings().forEach(s -> out.append(ink(s)));
        return out;
    }

    public static final Identifier GAZE = Dreamrift.id("gaze"), WATCHED = Dreamrift.id("watched");

    /** The dreamer's sight has gone into the waking world, or come back. */
    public static void gaze(ServerPlayerEntity player, boolean on) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBoolean(on);
        send(player, GAZE, buf);
    }

    /** Someone is looking out of this player's eyes, or has stopped. The name is given only to one who wears the amulet. */
    public static void watched(ServerPlayerEntity player, boolean on, String by) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBoolean(on);
        buf.writeString(by);
        send(player, WATCHED, buf);
    }

    public static final Identifier STORM = Dreamrift.id("storm");

    /** The dreamer has passed from one dream into another without waking: whether rain rises in this one. */
    public static void storm(ServerPlayerEntity player, boolean stormy) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBoolean(stormy);
        send(player, STORM, buf);
    }

    public static final Identifier FAIR = Dreamrift.id("fair");

    /** Where the fair of this night stands, or that there is none: it is heard from afar. */
    public static void fair(ServerPlayerEntity player, net.minecraft.util.math.BlockPos centre, int wide) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBoolean(centre != null);
        if (centre != null) {
            buf.writeBlockPos(centre);
        }
        buf.writeVarInt(wide);
        send(player, FAIR, buf);
    }

    public static final Identifier NAIL = Dreamrift.id("nail");

    /**
     * Where the nail stands that the moon hangs by, how far it is in, and how many pull at the thread from the moon; and where another one stands from which a thread goes up as well, if there is
     * one; or that the moon goes as it always has.
     */
    public static void nail(ServerPlayerEntity player, net.minecraft.util.math.BlockPos pos, int notches, int beyond, net.minecraft.util.math.BlockPos other) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBoolean(pos != null);
        if (pos != null) {
            buf.writeBlockPos(pos);
        }
        buf.writeVarInt(notches);
        buf.writeVarInt(beyond);
        buf.writeBoolean(other != null);
        if (other != null) {
            buf.writeBlockPos(other);
        }
        send(player, NAIL, buf);
    }

    public static final Identifier FOLD = Dreamrift.id("fold");

    /** The player has passed through a rift: the sight folds to a crack and opens again. */
    public static void fold(ServerPlayerEntity player) {
        send(player, FOLD, PacketByteBufs.create());
    }

    public static void edge(ServerPlayerEntity player) {
        send(player, EDGE, PacketByteBufs.create());
    }

    /** {@code notes} are lines of the dreamer's own that stand under an entry: a best time, a count. */
    public static void sonnik(ServerPlayerEntity player, int rank, int fullSleeps, int dreams, List<String> known, java.util.Map<String, net.minecraft.text.Text> notes,
                              List<String> read, List<String> marks, String at) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(rank);
        buf.writeVarInt(fullSleeps);
        buf.writeVarInt(dreams);
        buf.writeVarInt(known.size());
        known.forEach(buf::writeString);
        buf.writeVarInt(notes.size());
        notes.forEach((entry, text) -> {
            buf.writeString(entry);
            buf.writeText(text);
        });
        buf.writeVarInt(read.size());
        read.forEach(buf::writeString);
        buf.writeVarInt(marks.size());
        marks.forEach(buf::writeString);
        buf.writeString(at);
        send(player, SONNIK, buf);
    }

    public static void nightmare(ServerPlayerEntity player, boolean on) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBoolean(on);
        send(player, NIGHTMARE, buf);
    }

    /** Entities this player sees outlined through walls for the next two seconds, each in its colour. */
    public static void outline(ServerPlayerEntity player, List<Integer> ids, List<Integer> colors) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(ids.size());
        for (int i = 0; i < ids.size(); i++) {
            buf.writeVarInt(ids.get(i));
            buf.writeInt(colors.get(i));
        }
        send(player, OUTLINE, buf);
    }

    /** What the window of a dream shows: the room about the body from above (sent now and then, null between), and who stands in it. */
    public static void window(ServerPlayerEntity player, int[] grid, List<int[]> dots, boolean night) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBoolean(night);
        buf.writeBoolean(grid != null);
        if (grid != null) {
            for (int c : grid) {
                buf.writeMedium(c);
            }
        }
        buf.writeVarInt(dots.size());
        for (int[] dot : dots) {
            buf.writeByte(dot[0]);
            buf.writeByte(dot[1]);
            buf.writeByte(dot[2]);
        }
        send(player, WINDOW, buf);
    }

    private static void send(ServerPlayerEntity player, Identifier id, PacketByteBuf buf) {
        if (ServerPlayNetworking.canSend(player, id)) {
            ServerPlayNetworking.send(player, id, buf);
        }
    }
}
