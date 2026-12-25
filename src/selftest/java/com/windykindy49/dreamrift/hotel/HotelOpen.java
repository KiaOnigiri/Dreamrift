package com.windykindy49.dreamrift.hotel;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.hotel.entity.PorterEntity;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

/** What the sittings of the hotel have in common, for those of a number of one's own, which are of another package. */
public final class HotelOpen {
    /** What a game of a player listens to besides the hotel. */
    public static final List<Identifier> CHANNELS = java.util.stream.Stream.of("own_sight", "own_open", "own_shut", "own_cross", "own_sky", "own_doors", "own_ask", "own_answer", "own_sheet", "own_known", "wing_card", "wing_view").map(Dreamrift::id).toList();

    private HotelOpen() {
    }

    public static MinecraftServer server() {
        return HotelTests.server;
    }

    public static HotelBot guest(String name, boolean headboard) {
        return HotelTests.guest(name, headboard);
    }

    public static HotelBot of(net.minecraft.server.network.ServerPlayerEntity p) {
        return HotelBot.of(p);
    }

    public static void bed(HotelBot b, boolean headboard, BlockPos foot) {
        HotelTests.bed(b, headboard, foot);
    }

    public static BlockPos head(HotelBot b) {
        return HotelTests.head(b);
    }

    public static BlockPos foot(HotelBot b) {
        return HotelTests.foot(b);
    }

    public static void home(HotelBot b) {
        HotelTests.home(b);
    }

    public static ItemStack vial(int dreams) {
        return HotelTests.vial(dreams);
    }

    public static void hold(HotelBot b, ItemStack s) {
        HotelTests.hold(b, s);
    }

    public static ItemStack take(HotelBot b, Item item) {
        return HotelTests.take(b, item);
    }

    public static HotelGuest record(HotelBot b) {
        return HotelTests.record(b);
    }

    public static ServerWorld hotel() {
        return HotelTests.hotel();
    }

    public static void checkIn(Supplier<HotelBot> who, String name) {
        HotelTests.checkIn(who, name);
    }

    public static void checkOut(Supplier<HotelBot> who) {
        HotelTests.checkOut(who);
    }

    public static BlockPos find(Room r, net.minecraft.block.Block b) {
        return HotelTest1.find(r, b);
    }

    public static void wake(HotelBot b) {
        if (Stay.lodger(b.p) != null) {
            Hotel.checkOut(b.p);
        }
    }

    /** The key of a text, or the text itself. */
    public static String key(Object text) {
        return HotelBot.key(text);
    }

    public static com.windykindy49.dreamrift.core.Dreamer dreamer(HotelBot b) {
        return HotelTests.d(b);
    }

    public static PorterEntity porter(Room r) {
        return r.world().getEntitiesByClass(PorterEntity.class, r.space(), e -> true).stream().findFirst().orElse(null);
    }

    public static void rest(HotelBot b) {
        b.p.getServerWorld().getChunkManager().updatePosition(b.p);
    }
}
