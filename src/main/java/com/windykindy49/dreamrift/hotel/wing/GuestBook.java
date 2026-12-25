package com.windykindy49.dreamrift.hotel.wing;

import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.ToIntFunction;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.SharedConstants;
import net.minecraft.command.CommandSource;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelGuest;
import com.windykindy49.dreamrift.hotel.HotelState;
import com.windykindy49.dreamrift.hotel.Master;

/** The guest book on every desk of the hotel: who has been farthest, ever and in a single night, and what the guests have written into it. */
public final class GuestBook {
    /** As many of the farthest as a page has lines for; as many letters as a guest may write; as many of those who have written as there are leaves for. */
    public static final int LINES = 8, LETTERS = 72, WRITTEN = 48;
    /** What stands beside a name: the line of whoever is reading; somebody who has stopped the master of the house; somebody who has been in the number that is not there. */
    public static final int OWN = 1, STOPPED = 2, THIRTEEN = 4;

    private GuestBook() {
    }

    static void init() {
        CommandRegistrationCallback.EVENT.register((dispatcher, access, env) -> dispatcher.register(CommandManager.literal("dreamrift").requires(s -> s.hasPermissionLevel(2))
            .then(CommandManager.literal("guestbook").then(CommandManager.literal("erase").then(CommandManager.argument("guest", StringArgumentType.word())
                .suggests((c, b) -> CommandSource.suggestMatching(HotelState.of(c.getSource().getServer()).book.values().stream().filter(l -> !l.words.isEmpty()).map(l -> l.name), b))
                .executes(c -> {
                    String who = StringArgumentType.getString(c, "guest");
                    int n = erase(c.getSource().getServer(), who);
                    if (n == 0) {
                        c.getSource().sendError(Text.translatable("command.dreamrift.guestbook.nothing", who));
                    } else {
                        c.getSource().sendFeedback(() -> Text.translatable("command.dreamrift.guestbook.erased", who), true);
                    }
                    return n;
                }))))));
    }

    // ------------------------------------------------------------------------------------------------ what is counted

    /** A night begins: none of its numbers has been gone into. */
    public static void begins(HotelGuest g) {
        g.raw().remove("tonight");
    }

    /** A guest has gone into this number. Going back and coming here again is not going farther, and what a lift goes past is not gone through. */
    public static void walked(HotelGuest g, HotelState.Line line, int number) {
        int[] been = g.raw().getIntArray("tonight");
        for (int n : been) {
            if (n == number) {
                return;
            }
        }
        been = Arrays.copyOf(been, been.length + 1);
        been[been.length - 1] = number;
        g.raw().putIntArray("tonight", been);
        line.best = Math.max(line.best, number);
        line.night = Math.max(line.night, been.length);
    }

    /** A guest stands on this landing: it counts for whoever has come to it on foot. */
    public static void landed(ServerPlayerEntity p, HotelGuest g, int landing) {
        for (int n : g.raw().getIntArray("tonight")) {
            if (n == landing - 1) {
                HotelState state = HotelState.of(p.getServer());
                walked(g, state.line(p.getUuid()), landing);
                return;
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ what is written

    /** What this guest has to say of the house. Nothing, and their words are taken out of the book. */
    public static void sign(ServerPlayerEntity p, String words) {
        String clean = SharedConstants.stripInvalidChars(words).strip();
        HotelState state = HotelState.of(p.getServer());
        HotelState.Line line = state.line(p.getUuid());
        line.name = p.getGameProfile().getName();
        clean = clean.length() > LETTERS ? clean.substring(0, LETTERS) : clean;
        if (!clean.equals(line.words)) {
            line.words = clean;
            line.day = p.getServer().getOverworld().getTimeOfDay() / 24000L;
            if (!clean.isEmpty()) {
                Hotel.grant(p, "wing_book");
            }
        }
        state.markDirty();
    }

    /** Takes the words of a guest out of the book. Returns how many there were to take out. */
    static int erase(MinecraftServer server, String name) {
        HotelState state = HotelState.of(server);
        int n = 0;
        for (HotelState.Line l : state.book.values()) {
            if (l.name.equalsIgnoreCase(name) && !l.words.isEmpty()) {
                l.words = "";
                n++;
            }
        }
        state.markDirty();
        return n;
    }

    // ------------------------------------------------------------------------------------------------ what lies open

    /** The book as it lies open before this guest: the two lists, and then those who have written, the last of them first. */
    public static PacketByteBuf open(ServerPlayerEntity p) {
        MinecraftServer server = p.getServer();
        Map<UUID, HotelState.Line> book = HotelState.of(server).book;
        PacketByteBuf buf = PacketByteBufs.create();
        HotelState.Line own = book.get(p.getUuid());
        buf.writeString(own == null ? "" : own.words);
        farthest(buf, p, book, l -> l.best);
        farthest(buf, p, book, l -> l.night);
        List<Map.Entry<UUID, HotelState.Line>> said = new ArrayList<>(book.entrySet());
        said.removeIf(e -> e.getValue().words.isEmpty());
        said.sort(Comparator.comparingLong((Map.Entry<UUID, HotelState.Line> e) -> -e.getValue().day).thenComparing(e -> e.getValue().name));
        int n = Math.min(WRITTEN, said.size());
        buf.writeVarInt(n);
        for (int i = 0; i < n; i++) {
            HotelState.Line l = said.get(i).getValue();
            buf.writeString(l.name);
            buf.writeVarInt(l.best);
            buf.writeByte(marks(server, said.get(i).getKey(), p));
            buf.writeVarLong(l.day);
            buf.writeString(l.words);
        }
        return buf;
    }

    /** The first of them, and on the last line whoever is reading, wherever they stand. */
    private static void farthest(PacketByteBuf buf, ServerPlayerEntity p, Map<UUID, HotelState.Line> book, ToIntFunction<HotelState.Line> how) {
        List<Map.Entry<UUID, HotelState.Line>> all = new ArrayList<>(book.entrySet());
        all.removeIf(e -> how.applyAsInt(e.getValue()) <= 0);
        all.sort(Comparator.comparingInt((Map.Entry<UUID, HotelState.Line> e) -> -how.applyAsInt(e.getValue())).thenComparing(e -> e.getValue().name));
        int own = -1;
        for (int i = 0; i < all.size(); i++) {
            own = all.get(i).getKey().equals(p.getUuid()) ? i : own;
        }
        int n = Math.min(LINES, all.size());
        buf.writeVarInt(n);
        for (int i = 0; i < n; i++) {
            int k = i == LINES - 1 && own > i ? own : i;
            HotelState.Line l = all.get(k).getValue();
            // (whoever has been as far as another stands on the same place)
            int place = k;
            while (place > 0 && how.applyAsInt(all.get(place - 1).getValue()) == how.applyAsInt(l)) {
                place--;
            }
            buf.writeVarInt(place + 1);
            buf.writeString(l.name);
            buf.writeVarInt(how.applyAsInt(l));
            buf.writeByte(marks(p.getServer(), all.get(k).getKey(), p));
        }
    }

    private static int marks(MinecraftServer server, UUID who, ServerPlayerEntity reader) {
        Dreamer d = DreamerState.peek(server, who);
        boolean guest = d != null && HotelGuest.written(d);
        return (who.equals(reader.getUuid()) ? OWN : 0) | (guest && Master.beaten(d) ? STOPPED : 0) | (guest && HotelGuest.of(d).raw().getBoolean("wingThirteen") ? THIRTEEN : 0);
    }
}
