package com.windykindy49.dreamrift.hotel.waking;

import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelBlocks;
import com.windykindy49.dreamrift.hotel.HotelNet;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.block.Fittings;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.GlobalPos;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;

/** The house telephone. Every set has a number of its own; whoever dials it has that set ring, wherever it stands. With a handset off its hook one is heard by the other end and by nobody else. */
public final class Phones extends PersistentState {
    /** For how long a set rings, how often, and how far one can go with the handset. */
    public static int RINGS = 400, EVERY = 60;
    public static double CORD = 5.0;
    private final Map<String, GlobalPos> numbers = new HashMap<>();
    private static final List<Call> CALLS = new ArrayList<>();

    /** Two sets and those who hold them. */
    private static final class Call {
        final String from, to;
        final GlobalPos a, b;
        UUID first, second;
        int t;

        Call(String from, String to, GlobalPos a, GlobalPos b, UUID first) {
            this.from = from;
            this.to = to;
            this.a = a;
            this.b = b;
            this.first = first;
        }

        boolean at(GlobalPos p) {
            return this.a.equals(p) || this.b.equals(p);
        }
    }

    public static Phones of(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(Phones::read, Phones::new, "dreamrift_hotel_phones");
    }

    private static GlobalPos at(World w, BlockPos p) {
        return GlobalPos.create(w.getRegistryKey(), p.toImmutable());
    }

    // ------------------------------------------------------------------------------------------------ numbers

    /** Gives a set its number; "" takes it away. Returns false if another set has it already. */
    public boolean assign(ServerWorld w, BlockPos pos, String number) {
        GlobalPos p = at(w, pos);
        GlobalPos has = number.isEmpty() ? null : this.numbers.get(number);
        if (has != null && !has.equals(p)) {
            ServerWorld o = w.getServer().getWorld(has.getDimension());
            // (a set that is no more does not keep its number)
            if (o != null && (!o.isChunkLoaded(has.getPos()) || o.getBlockState(has.getPos()).isOf(HotelBlocks.PHONE))) {
                return false;
            }
        }
        this.numbers.values().removeIf(p::equals);
        if (!number.isEmpty()) {
            this.numbers.put(number, p);
        }
        this.markDirty();
        return true;
    }

    /** A set has been taken away. */
    public static void gone(ServerWorld w, BlockPos pos) {
        Phones all = of(w.getServer());
        GlobalPos p = at(w, pos);
        if (all.numbers.values().removeIf(p::equals)) {
            all.markDirty();
        }
        for (Call c : new ArrayList<>(CALLS)) {
            if (c.at(p)) {
                end(w.getServer(), c, "phone_cut");
            }
        }
    }

    private static String number(ServerWorld w, BlockPos pos) {
        return w.getBlockEntity(pos) instanceof Fittings.Numbered n ? n.number : "";
    }

    // ------------------------------------------------------------------------------------------------ hands

    /** A hand on a set: it is answered if it rings, put down if one is speaking, and otherwise one is asked whom to call. */
    public static void touch(ServerPlayerEntity p, BlockPos pos) {
        ServerWorld w = p.getServerWorld();
        GlobalPos here = at(w, pos);
        for (Call c : new ArrayList<>(CALLS)) {
            if (!c.at(here)) {
                continue;
            }
            if (c.b.equals(here) && c.second == null) {
                c.second = p.getUuid();
                c.t = 0;
                ring(w, pos, false);
                w.playSound(null, pos, HotelSounds.PHONE_PICKED, SoundCategory.BLOCKS, 0.8F, 1.0F);
                tell(p.getServer(), c.first, "phone_answered", c.to);
                tell(p.getServer(), c.second, "phone_answered", c.from);
                Hotel.grant(p, "phone");
            } else if (p.getUuid().equals(c.first) || p.getUuid().equals(c.second)) {
                end(p.getServer(), c, "phone_down");
            } else {
                p.sendMessage(Text.translatable("message.dreamrift.hotel.phone_busy"), true);
            }
            return;
        }
        if (number(w, pos).isEmpty()) {
            p.sendMessage(Text.translatable("message.dreamrift.hotel.phone_no_number"), true);
            return;
        }
        w.playSound(null, pos, HotelSounds.PHONE_PICKED, SoundCategory.BLOCKS, 0.6F, 1.1F);
        HotelNet.askWhom(p, pos);
    }

    /** A number has been dialled. */
    public static void dial(ServerPlayerEntity p, BlockPos pos, String number) {
        ServerWorld w = p.getServerWorld();
        if (number.isEmpty() || p.squaredDistanceTo(pos.toCenterPos()) > CORD * CORD * 2.0 || !w.getBlockState(pos).isOf(HotelBlocks.PHONE)) {
            return;
        }
        GlobalPos here = at(w, pos), there = of(p.getServer()).numbers.get(number);
        if (CALLS.stream().anyMatch(c -> c.at(here))) {
            return;
        }
        w.playSound(null, pos, HotelSounds.PHONE_DIALS, SoundCategory.BLOCKS, 0.7F, 1.0F);
        ServerWorld o = there == null ? null : p.getServer().getWorld(there.getDimension());
        if (there == null || there.equals(here) || o == null) {
            p.sendMessage(Text.translatable("message.dreamrift.hotel.phone_nobody", number), true);
            return;
        }
        if (CALLS.stream().anyMatch(c -> c.at(there))) {
            p.sendMessage(Text.translatable("message.dreamrift.hotel.phone_engaged", number), true);
            return;
        }
        if (!o.isChunkLoaded(there.getPos())) {
            p.sendMessage(Text.translatable("message.dreamrift.hotel.phone_silent", number), true);
            return;
        }
        CALLS.add(new Call(number(w, pos), number, here, there, p.getUuid()));
        p.sendMessage(Text.translatable("message.dreamrift.hotel.phone_rings", number), true);
    }

    /** Something has been said to all. If the one who says it has a handset at their ear, it goes down the line and nowhere else. Returns whether it did. */
    public static boolean said(ServerPlayerEntity p, String words) {
        for (Call c : CALLS) {
            if (c.second == null || !p.getUuid().equals(c.first) && !p.getUuid().equals(c.second)) {
                continue;
            }
            Text line = Text.translatable("message.dreamrift.hotel.phone_line", p.getUuid().equals(c.first) ? c.from : c.to, p.getDisplayName(), words);
            for (UUID id : new UUID[]{c.first, c.second}) {
                ServerPlayerEntity to = p.getServer().getPlayerManager().getPlayer(id);
                if (to != null) {
                    to.sendMessage(line, false);
                }
            }
            return true;
        }
        return false;
    }

    // ------------------------------------------------------------------------------------------------ the exchange

    static void tick(MinecraftServer server) {
        for (Call c : new ArrayList<>(CALLS)) {
            ServerWorld a = server.getWorld(c.a.getDimension()), b = server.getWorld(c.b.getDimension());
            if (a == null || b == null || !holds(server, c.first, c.a) || c.second != null && !holds(server, c.second, c.b)) {
                end(server, c, "phone_down");
                continue;
            }
            if (c.second != null) {
                continue;
            }
            if (c.t % EVERY == 0) {
                if (!b.isChunkLoaded(c.b.getPos()) || !b.getBlockState(c.b.getPos()).isOf(HotelBlocks.PHONE)) {
                    end(server, c, "phone_cut");
                    continue;
                }
                ring(b, c.b.getPos(), true);
                b.playSound(null, c.b.getPos(), HotelSounds.PHONE_RINGS, SoundCategory.BLOCKS, 1.4F, 1.0F);
            } else if (c.t % EVERY == 34) {
                ring(b, c.b.getPos(), false);
            }
            if (++c.t > RINGS) {
                end(server, c, "phone_unanswered");
            }
        }
    }

    static void clear() {
        CALLS.clear();
    }

    /** Whether this one is still where the cord reaches. */
    private static boolean holds(MinecraftServer server, UUID who, GlobalPos set) {
        ServerPlayerEntity p = server.getPlayerManager().getPlayer(who);
        return p != null && p.isAlive() && p.getWorld().getRegistryKey() == set.getDimension() && p.squaredDistanceTo(set.getPos().toCenterPos()) < CORD * CORD;
    }

    private static void end(MinecraftServer server, Call c, String why) {
        CALLS.remove(c);
        for (GlobalPos g : new GlobalPos[]{c.a, c.b}) {
            ServerWorld w = server.getWorld(g.getDimension());
            if (w != null && w.isChunkLoaded(g.getPos()) && w.getBlockState(g.getPos()).isOf(HotelBlocks.PHONE)) {
                ring(w, g.getPos(), false);
                w.playSound(null, g.getPos(), HotelSounds.PHONE_PICKED, SoundCategory.BLOCKS, 0.7F, 0.85F);
            }
        }
        tell(server, c.first, why, c.to);
        if (c.second != null) {
            tell(server, c.second, why, c.from);
        }
    }

    private static void tell(MinecraftServer server, UUID who, String what, String number) {
        ServerPlayerEntity p = server.getPlayerManager().getPlayer(who);
        if (p != null) {
            p.sendMessage(Text.translatable("message.dreamrift.hotel." + what, number), true);
        }
    }

    /** While a set rings it gives a signal, as a lever would. */
    private static void ring(ServerWorld w, BlockPos pos, boolean on) {
        BlockState st = w.getBlockState(pos);
        if (st.isOf(HotelBlocks.PHONE) && st.get(Fittings.Phone.RINGS) != on) {
            w.setBlockState(pos, st.with(Fittings.Phone.RINGS, on), Block.NOTIFY_ALL);
            w.updateNeighborsAlways(pos.down(), st.getBlock());
        }
    }

    /** Whether somebody speaks into this set or it rings. For checks. */
    public static boolean busy(ServerWorld w, BlockPos pos) {
        GlobalPos p = at(w, pos);
        return CALLS.stream().anyMatch(c -> c.at(p));
    }

    // ------------------------------------------------------------------------------------------------ kept with the world

    @Override
    public NbtCompound writeNbt(NbtCompound n) {
        NbtList all = new NbtList();
        this.numbers.forEach((k, g) -> {
            NbtCompound c = new NbtCompound();
            c.putString("Number", k);
            c.putString("World", g.getDimension().getValue().toString());
            c.putLong("At", g.getPos().asLong());
            all.add(c);
        });
        n.put("Phones", all);
        return n;
    }

    private static Phones read(NbtCompound n) {
        Phones s = new Phones();
        for (NbtElement e : n.getList("Phones", NbtElement.COMPOUND_TYPE)) {
            NbtCompound c = (NbtCompound)e;
            Identifier id = Identifier.tryParse(c.getString("World"));
            if (id != null) {
                s.numbers.put(c.getString("Number"), GlobalPos.create(RegistryKey.of(RegistryKeys.WORLD, id), BlockPos.fromLong(c.getLong("At"))));
            }
        }
        return s;
    }
}
