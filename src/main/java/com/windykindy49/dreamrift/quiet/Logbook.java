package com.windykindy49.dreamrift.quiet;

import com.windykindy49.dreamrift.quiet.entity.WardEntity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.world.PersistentState;

/**
 * The book of watches. Whoever has sat by somebody is in it, with whose sleep it was, how many hours of it there were, and how often the sleeper had one eye open already. Everybody on a server writes into one and the
 * same, and whoever has a copy reads all of it.
 */
public final class Logbook extends PersistentState {
    public static final Identifier READ = com.windykindy49.dreamrift.Dreamrift.id("quiet_logbook");
    /** How many nights it remembers; of how many it tells at once; and how many stand among the longest. */
    private static final int MOST = 400, TOLD = 96, LONGEST = 10;

    /** One watch: the day, whose sleep or what thing it was, who sat there, how many hours went by, how often it all but broke off, whether it was stood to its end, and how often five minutes more. */
    public record Night(long day, byte kind, Text whose, List<String> who, int hours, int eyes, boolean won, int more) {
        private NbtCompound write() {
            NbtCompound n = new NbtCompound();
            n.putLong("day", this.day);
            n.putByte("kind", this.kind);
            n.putString("whose", Text.Serializer.toJson(this.whose));
            NbtList l = new NbtList();
            this.who.forEach(s -> l.add(NbtString.of(s)));
            n.put("who", l);
            n.putInt("hours", this.hours);
            n.putInt("eyes", this.eyes);
            n.putBoolean("won", this.won);
            n.putInt("more", this.more);
            return n;
        }

        private static Night read(NbtCompound n) {
            Text whose = Text.Serializer.fromJson(n.getString("whose"));
            List<String> who = new ArrayList<>();
            n.getList("who", NbtElement.STRING_TYPE).forEach(e -> who.add(e.asString()));
            return new Night(n.getLong("day"), n.getByte("kind"), whose == null ? Text.empty() : whose, who, n.getInt("hours"), n.getInt("eyes"), n.getBoolean("won"), n.getInt("more"));
        }

        private void write(PacketByteBuf b) {
            b.writeVarLong(this.day);
            b.writeByte(this.kind);
            b.writeText(this.whose);
            b.writeCollection(this.who, PacketByteBuf::writeString);
            b.writeVarInt(this.hours);
            b.writeVarInt(this.eyes);
            b.writeBoolean(this.won);
            b.writeVarInt(this.more);
        }

        public static Night read(PacketByteBuf b) {
            return new Night(b.readVarLong(), b.readByte(), b.readText(), b.readCollection(ArrayList::new, PacketByteBuf::readString), b.readVarInt(), b.readVarInt(), b.readBoolean(), b.readVarInt());
        }
    }

    /** All of them, the newest last; and those who have watched over their own sleep the longest, each once, the longest first. */
    private final List<Night> nights = new ArrayList<>(), longest = new ArrayList<>();

    private Logbook() {
    }

    static Logbook of(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(Logbook::read, Logbook::new, "dreamrift_quiet_logbook");
    }

    private static Logbook read(NbtCompound n) {
        Logbook b = new Logbook();
        n.getList("nights", NbtElement.COMPOUND_TYPE).forEach(e -> b.nights.add(Night.read((NbtCompound)e)));
        n.getList("longest", NbtElement.COMPOUND_TYPE).forEach(e -> b.longest.add(Night.read((NbtCompound)e)));
        return b;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound n) {
        NbtList all = new NbtList(), best = new NbtList();
        this.nights.forEach(e -> all.add(e.write()));
        this.longest.forEach(e -> best.add(e.write()));
        n.put("nights", all);
        n.put("longest", best);
        return n;
    }

    List<Night> nights() {
        return Collections.unmodifiableList(this.nights);
    }

    List<Night> longest() {
        return Collections.unmodifiableList(this.longest);
    }

    /** A watch is over, for better or worse, and is written down. */
    static void writes(MinecraftServer server, int kind, Text whose, Set<String> who, int hours, int eyes, boolean won, int more) {
        Logbook b = of(server);
        Night n = new Night(server.getOverworld().getTimeOfDay() / 24000L, (byte)kind, whose, List.copyOf(who), hours, eyes, won, more);
        b.nights.add(n);
        while (b.nights.size() > MOST) {
            b.nights.remove(0);
        }
        if (kind == WardEntity.SELF && hours > 0) {
            String name = whose.getString();
            Night had = b.longest.stream().filter(o -> o.whose.getString().equals(name)).findFirst().orElse(null);
            if (had == null || had.hours < hours) {
                b.longest.remove(had);
                b.longest.add(n);
                b.longest.sort((p, q) -> q.hours - p.hours);
                while (b.longest.size() > LONGEST) {
                    b.longest.remove(b.longest.size() - 1);
                }
            }
        }
        b.markDirty();
    }

    /** Somebody opens it. */
    static void shows(ServerPlayerEntity to) {
        if (!ServerPlayNetworking.canSend(to, READ)) {
            return;
        }
        Logbook b = of(to.getServer());
        PacketByteBuf buf = PacketByteBufs.create();
        int from = Math.max(0, b.nights.size() - TOLD);
        buf.writeVarInt(b.nights.size() - from);
        for (int i = b.nights.size() - 1; i >= from; i--) {
            b.nights.get(i).write(buf);
        }
        buf.writeVarInt(b.longest.size());
        b.longest.forEach(n -> n.write(buf));
        ServerPlayNetworking.send(to, READ, buf);
    }
}
