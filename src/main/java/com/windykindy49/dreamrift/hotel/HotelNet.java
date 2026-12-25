package com.windykindy49.dreamrift.hotel;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.hotel.block.Fittings;
import com.windykindy49.dreamrift.hotel.block.HotelDoorBlock;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

/** What the hotel and the eyes of its guests tell one another. */
public final class HotelNet {
    /** To the guest: a cloth closes over the eyes, or opens; how the hands shake; a number is asked for; the rules met; the guest book; what the room sounds of. */
    public static final Identifier WIPE = Dreamrift.id("hotel_wipe"), TREMBLE = Dreamrift.id("hotel_tremble"), NUMBER = Dreamrift.id("hotel_number"),
        RULES = Dreamrift.id("hotel_rules"), BOOK = Dreamrift.id("hotel_book"), SKY = Dreamrift.id("hotel_sky"), STRUGGLE = Dreamrift.id("hotel_struggle"), BUTTONS = Dreamrift.id("hotel_buttons"),
        PLACE = Dreamrift.id("hotel_place"), FLIP = Dreamrift.id("hotel_flip"), TIME = Dreamrift.id("hotel_time"),
        FLOORS = Dreamrift.id("hotel_floors"), WHOM = Dreamrift.id("hotel_whom"), NOTE = Dreamrift.id("hotel_note");
    /** From the guest: how wide they look; the number they made up; what they wrote in the book; the button they press; the floor and the telephone they want; that they throw themselves about in somebody's arms. */
    public static final Identifier VIEW = Dreamrift.id("hotel_view"), NUMBER_SET = Dreamrift.id("hotel_number_set"), WORDS = Dreamrift.id("hotel_words"), PRESS = Dreamrift.id("hotel_press"),
        RIDE = Dreamrift.id("hotel_ride"), DIAL = Dreamrift.id("hotel_dial"), JERK = Dreamrift.id("hotel_jerk");
    /** What closes over the eyes: the velvet of a curtain, a lamp that goes out, the dust sheet of the cart, the lining of a suitcase. */
    public static final int CURTAIN = 0, DARK = 1, SHEET = 2, LINING = 3;
    /** What hangs outside of the windows and beyond the walls of a room: nothing, rain, stars, rain that falls upwards, the great moon. */
    public static final int NOTHING = 0, RAIN = 1, STARS = 2, RISING = 3, MOON = 4;

    private HotelNet() {
    }

    static void initServer() {
        ServerPlayNetworking.registerGlobalReceiver(VIEW, (server, player, handler, buf, sender) -> {
            float fov = buf.readFloat(), aspect = buf.readFloat();
            int from = buf.readByte();
            server.execute(() -> Unseen.view(player.getUuid(), fov, aspect, from));
        });
        ServerPlayNetworking.registerGlobalReceiver(NUMBER_SET, (server, player, handler, buf, sender) -> {
            BlockPos pos = buf.readBlockPos();
            String number = buf.readString(8);
            server.execute(() -> number(player, pos, HotelDoorBlock.clean(number)));
        });
        ServerPlayNetworking.registerGlobalReceiver(PRESS, (server, player, handler, buf, sender) -> {
            int button = buf.readByte();
            server.execute(() -> {
                Lodger l = Stay.lodger(player);
                if (l != null && l.room != null && l.room.kind instanceof com.windykindy49.dreamrift.hotel.room.Untrue.WrongLift lift) {
                    lift.press(l, button);
                }
            });
        });
        ServerPlayNetworking.registerGlobalReceiver(JERK, (server, player, handler, buf, sender) -> server.execute(() -> {
            Lodger l = Stay.lodger(player);
            if (l != null && l.heldBy instanceof com.windykindy49.dreamrift.hotel.entity.PapererEntity e) {
                e.pull(player);
            }
        }));
        ServerPlayNetworking.registerGlobalReceiver(RIDE, (server, player, handler, buf, sender) -> {
            BlockPos panel = buf.readBlockPos();
            int floor = buf.readVarInt();
            server.execute(() -> com.windykindy49.dreamrift.hotel.waking.Lifts.press(player, panel, floor));
        });
        ServerPlayNetworking.registerGlobalReceiver(DIAL, (server, player, handler, buf, sender) -> {
            BlockPos set = buf.readBlockPos();
            String number = buf.readString(8);
            server.execute(() -> com.windykindy49.dreamrift.hotel.waking.Phones.dial(player, set, HotelDoorBlock.clean(number)));
        });
        ServerPlayNetworking.registerGlobalReceiver(WORDS, (server, player, handler, buf, sender) -> {
            String words = buf.readString(256);
            server.execute(() -> {
                HotelState state = HotelState.of(server);
                HotelState.Line line = state.line(player.getUuid());
                line.name = player.getGameProfile().getName();
                String clean = net.minecraft.SharedConstants.stripInvalidChars(words).strip();
                line.words = clean.length() > 40 ? clean.substring(0, 40) : clean;
                state.markDirty();
            });
        });
    }

    private static void send(ServerPlayerEntity player, Identifier id, PacketByteBuf buf) {
        if (ServerPlayNetworking.canSend(player, id)) {
            ServerPlayNetworking.send(player, id, buf);
        }
    }

    public static void wipe(ServerPlayerEntity player, int how, boolean close) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeByte(how);
        buf.writeBoolean(close);
        send(player, WIPE, buf);
    }

    public static void tremble(ServerPlayerEntity player, int how) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeByte(how);
        send(player, TREMBLE, buf);
    }

    public static void sky(ServerPlayerEntity player, int what) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeByte(what);
        send(player, SKY, buf);
    }

    /** What the room one has come into sounds of: see HotelPlaces. */
    public static void place(ServerPlayerEntity player, String name) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeString(name);
        send(player, PLACE, buf);
    }

    /**
     * The guest has gone over from the floor to the ceiling. Their eyes set out where they were, head down, and come after them.
     *
     * @param east which wall they went up: the one to the east, or the one to the west
     * @param rise how much higher their eyes were than they are now
     */
    public static void flip(ServerPlayerEntity player, boolean east, float rise) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBoolean(east);
        buf.writeFloat(rise);
        send(player, FLIP, buf);
    }

    /** A card with a few words on it is held up. */
    public static void note(ServerPlayerEntity player, int words) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeByte(words);
        send(player, NOTE, buf);
    }

    /** The hands of a clock have been put back, or on, and the guest with them: a dial goes by before their eyes. */
    public static void time(ServerPlayerEntity player, boolean back) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBoolean(back);
        send(player, TIME, buf);
    }

    /** Somebody holds the guest: how much of the way to freedom is done, 0 to 100; -1 when they are free. */
    public static void struggle(ServerPlayerEntity player, int done) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeByte(done);
        send(player, STRUGGLE, buf);
    }

    /** The panel of the lift that does not go where one has to: the number one needs is told along, for it is not on any button. */
    public static void buttons(ServerPlayerEntity player, String wanted) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeString(wanted);
        send(player, BUTTONS, buf);
    }

    /** The floors of a lift somebody has built, by name, from the lowest up; and which of them this is. */
    public static void floors(ServerPlayerEntity player, BlockPos panel, List<String> names, int here) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBlockPos(panel);
        buf.writeCollection(names, PacketByteBuf::writeString);
        buf.writeVarInt(here);
        send(player, FLOORS, buf);
    }

    /** The handset is off its hook: what number is it to be? */
    public static void askWhom(ServerPlayerEntity player, BlockPos set) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBlockPos(set);
        send(player, WHOM, buf);
    }

    // ------------------------------------------------------------------------------------------------ numbers out of brass

    /** Whoever holds digits to a door or a plate is asked what number it is to be. */
    public static void askNumber(ServerPlayerEntity player, BlockPos pos, String now) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBlockPos(pos);
        buf.writeString(now);
        send(player, NUMBER, buf);
    }

    private static void number(ServerPlayerEntity player, BlockPos pos, String number) {
        if (player.squaredDistanceTo(pos.toCenterPos()) > 64.0 || !player.getAbilities().allowModifyWorld || Hotel.is(player.getWorld()) && !player.isCreative()) {
            return;
        }
        Hand hand = player.getMainHandStack().isOf(HotelItems.DIGIT) ? Hand.MAIN_HAND : Hand.OFF_HAND;
        ItemStack held = player.getStackInHand(hand);
        net.minecraft.block.entity.BlockEntity be = player.getWorld().getBlockEntity(pos);
        String before = be instanceof HotelDoorBlock.Entity e ? e.number : be instanceof Fittings.Numbered n ? n.number : null;
        if (before == null || before.equals(number) || !held.isOf(HotelItems.DIGIT)) {
            return;
        }
        // the digits that were there come off and can be used again
        int cost = number.length() - before.length();
        if (!player.isCreative() && cost > held.getCount()) {
            player.sendMessage(net.minecraft.text.Text.translatable("message.dreamrift.hotel.few_digits"), true);
            return;
        }
        if (player.getWorld().getBlockState(pos).isOf(HotelBlocks.PHONE) && !com.windykindy49.dreamrift.hotel.waking.Phones.of(player.getServer()).assign(player.getServerWorld(), pos, number)) {
            player.sendMessage(net.minecraft.text.Text.translatable("message.dreamrift.hotel.phone_taken"), true);
            return;
        }
        if (!player.isCreative()) {
            if (cost > 0) {
                held.decrement(cost);
            } else if (cost < 0) {
                player.getInventory().offerOrDrop(new ItemStack(HotelItems.DIGIT, -cost));
            }
        }
        if (be instanceof HotelDoorBlock.Entity e) {
            e.set(number, e.kind, false, false);
        } else if (be instanceof Fittings.Numbered n) {
            n.set(number);
        }
        player.getWorld().playSound(null, pos, HotelSounds.KEYS, SoundCategory.BLOCKS, 0.6F, 1.3F);
    }

    // ------------------------------------------------------------------------------------------------ the booklet and the guest book

    /** The booklet lies open: the rules this guest has met. */
    public static void openRules(ServerPlayerEntity player) {
        HotelGuest g = HotelGuest.of(player);
        PacketByteBuf buf = PacketByteBufs.create();
        List<String> met = Rulebook.lines(g);
        buf.writeVarInt(met.size());
        met.forEach(buf::writeString);
        send(player, RULES, buf);
    }

    /** The guest book lies open: the farthest first. */
    public static void openBook(ServerPlayerEntity player) {
        HotelState state = HotelState.of(player.getServer());
        List<Map.Entry<UUID, HotelState.Line>> all = new ArrayList<>(state.book.entrySet());
        all.removeIf(e -> e.getValue().best <= 0 && e.getValue().words.isEmpty());
        all.sort(Comparator.comparingInt((Map.Entry<UUID, HotelState.Line> e) -> -e.getValue().best).thenComparing(e -> e.getValue().name));
        PacketByteBuf buf = PacketByteBufs.create();
        HotelState.Line own = state.book.get(player.getUuid());
        buf.writeString(own == null ? "" : own.words);
        int n = Math.min(40, all.size());
        buf.writeVarInt(n);
        for (int i = 0; i < n; i++) {
            HotelState.Line l = all.get(i).getValue();
            buf.writeString(l.name);
            buf.writeVarInt(l.best);
            buf.writeVarInt(Math.max(0, l.night));
            buf.writeVarInt(l.nights);
            buf.writeString(l.words);
        }
        send(player, BOOK, buf);
        Hotel.learn(player, "hotel_lobby");
    }
}
