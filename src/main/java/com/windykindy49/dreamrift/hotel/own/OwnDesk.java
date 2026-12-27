package com.windykindy49.dreamrift.hotel.own;

import java.util.ArrayList;
import java.util.List;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Rules;
import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelGuest;
import com.windykindy49.dreamrift.hotel.HotelScreens;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Master;
import com.windykindy49.dreamrift.hotel.Plans;
import com.windykindy49.dreamrift.hotel.Stay;
import com.windykindy49.dreamrift.hotel.entity.PorterEntity;
import com.windykindy49.dreamrift.hotel.room.Anchors;

/**
 * What the Porter does about a number of somebody's own: he takes the key without a number off the board for whoever has stopped the Manager, writes down which number it
 * is to be, has the walls moved out, cuts keys and has plates made.
 */
public final class OwnDesk {
    /** What it costs to have the room made larger, by the size it is to be: in tips, and in dreams out of the vial. */
    public static int SUITE_TIPS = 40, SUITE_DREAMS = 64, PENTHOUSE_TIPS = 100, PENTHOUSE_DREAMS = 192;
    /** What he takes for a plate, for a key cut for somebody else, for a new key in place of a lost one, and for writing down another number; in tips. */
    public static int PLATE_PRICE = 4, SECOND_PRICE = 6, KEY_PRICE = 10, NUMBER_PRICE = 13;

    /** To the guest: a number is asked for; what he says to the one they have named; the sheet about their own number lies on the desk. */
    public static final Identifier ASK = Dreamrift.id("own_ask"), ANSWER = Dreamrift.id("own_answer"), SHEET = Dreamrift.id("own_sheet"), KNOWN = Dreamrift.id("own_known");
    /** From the guest: this number is thought of, or taken; the sheet is asked for; this is ordered. */
    public static final Identifier NUMBER = Dreamrift.id("own_number"), LOOK = Dreamrift.id("own_look"), ORDER = Dreamrift.id("own_order");
    /** What he can say to a number: it is free; it is somebody's; there is no such number in this house; it is theirs now. */
    public static final int FREE = 0, TAKEN = 1, NONE = 2, YOURS = 3;
    /** What can be ordered. */
    public static final int LARGER = 0, PLATE = 1, KEY = 2, SECOND = 3, REVOKE = 4, UNHANG = 5, RENUMBER = 6;
    public static final int MOST = 9999;

    private OwnDesk() {
    }

    static void init() {
        ServerPlayNetworking.registerGlobalReceiver(NUMBER, (server, player, handler, buf, sender) -> {
            int number = buf.readVarInt();
            boolean take = buf.readBoolean();
            server.execute(() -> number(player, number, take));
        });
        ServerPlayNetworking.registerGlobalReceiver(LOOK, (server, player, handler, buf, sender) -> server.execute(() -> look(player)));
        ServerPlayNetworking.registerGlobalReceiver(ORDER, (server, player, handler, buf, sender) -> {
            int what = buf.readByte(), which = buf.readVarInt();
            server.execute(() -> order(player, what, which));
        });
        CommandRegistrationCallback.EVENT.register((dispatcher, access, env) -> {
            var own = CommandManager.literal("ownrooms").executes(c -> {
                List<Suite> all = OwnState.of(c.getSource().getServer()).all();
                c.getSource().sendFeedback(() -> Text.translatable(Rules.ownRooms ? "command.dreamrift.ownrooms.on" : "command.dreamrift.ownrooms.off", all.size()), false);
                for (Suite s : all) {
                    BlockPos d = s.door();
                    c.getSource().sendFeedback(() -> Text.translatable("command.dreamrift.ownrooms.line", s.number, s.ownerName, Text.translatable("screen.dreamrift.own.size." + Suite.SIZE[s.size]), d.getX(), d.getY(), d.getZ() + 1), false);
                }
                return all.size();
            });
            for (String how : new String[]{"on", "off"}) {
                own.then(CommandManager.literal(how).executes(c -> {
                    Rules.ownRooms = how.equals("on");
                    Rules.save();
                    c.getSource().sendFeedback(() -> Text.translatable("command.dreamrift.ownrooms." + how, OwnState.of(c.getSource().getServer()).all().size()), true);
                    return 1;
                }));
            }
            dispatcher.register(CommandManager.literal("dreamrift").requires(s -> s.hasPermissionLevel(2)).then(own));
        });
    }

    /** Where this guest is just now has a desk with the Porter behind it. */
    private static Anchors.Desk desk(ServerPlayerEntity p) {
        Lodger l = Stay.lodger(p);
        return l != null && l.room != null && l.room.kind instanceof Anchors.Desk d ? d : null;
    }

    /** Whether the key without a number waits for this guest. */
    public static boolean waits(ServerPlayerEntity p) {
        Dreamer d = DreamerState.peek(p.getServer(), p.getUuid());
        return d != null && Own.enabled(p.getServer()) && Master.beaten(d) && OwnState.of(p.getServer()).of(p.getUuid()) == null;
    }

    /** Somebody comes to the desk. Returns whether he has something to say that goes before the book of the house. */
    public static boolean spoken(ServerPlayerEntity p, PorterEntity porter) {
        Suite s = OwnState.of(p.getServer()).of(p.getUuid());
        PacketByteBuf buf = PacketByteBufs.create();
        // (1 for the key without a number, which lies there still)
        buf.writeVarInt(!Own.enabled(p.getServer()) ? 0 : s != null ? s.number : waits(p) ? 1 : 0);
        OwnNet.send(p, KNOWN, buf);
        if (s != null && com.windykindy49.dreamrift.guard.strange.DoorDesk.spoken(p, porter)) {
            return true;
        }
        if (!waits(p) || HotelGuest.of(p).raw().getInt("ownAsked") == Stay.of(p.getUuid()).id) {
            return false;
        }
        // once a night of himself; after that the key lies in the book
        HotelGuest.of(p).raw().putInt("ownAsked", Stay.of(p.getUuid()).id);
        porter.mood(PorterEntity.HANDS, 100);
        p.playSound(HotelSounds.KEYS, SoundCategory.BLOCKS, 0.8F, 0.9F);
        Anchors.Desk.say(p, "own.offer");
        ask(p, "", 0);
        Hotel.learn(p, "own_key");
        return true;
    }

    private static void ask(ServerPlayerEntity p, String now, int price) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeString(now);
        buf.writeVarInt(price);
        OwnNet.send(p, ASK, buf);
    }

    /** What he says to a number. The house has no thirteenth, nor a hundred and thirteenth. */
    static int says(ServerPlayerEntity p, int number) {
        if (number < 1 || number > MOST || number % 100 == 13 && !(number == 13 && com.windykindy49.dreamrift.hotel.wing.Wing.livesInThirteen(p))) {
            return NONE;
        }
        Suite s = OwnState.of(p.getServer()).numbered(number);
        return s == null ? FREE : s.owner.equals(p.getUuid()) ? YOURS : TAKEN;
    }

    private static void number(ServerPlayerEntity p, int number, boolean take) {
        Anchors.Desk desk = desk(p);
        OwnState state = OwnState.of(p.getServer());
        Suite s = state.of(p.getUuid());
        if (desk == null || !Own.enabled(p.getServer()) || s == null && !waits(p)) {
            return;
        }
        int how = says(p, number);
        if (take && how == FREE) {
            if (s == null) {
                give(p, number);
            } else if (HotelScreens.pay(p, NUMBER_PRICE)) {
                s.number = number;
                refresh(p, s);
                state.markDirty();
                Own.lodged(s);
                Anchors.Desk.say(p, "own.renumbered", Integer.toString(number));
            } else {
                poor(p);
                return;
            }
            how = YOURS;
        }
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(number);
        buf.writeByte(how);
        buf.writeBoolean(take);
        OwnNet.send(p, ANSWER, buf);
    }

    /** The number is written down, and the key and the first plate are put on the desk. */
    static Suite give(ServerPlayerEntity p, int number) {
        OwnState state = OwnState.of(p.getServer());
        Suite s = state.add(p.getUuid(), p.getGameProfile().getName());
        s.number = number;
        s.key = state.cut();
        s.decor = DECORS[Math.floorMod(number * 31 + 7, DECORS.length)];
        Own.fit(s);
        com.windykindy49.dreamrift.guard.strange.DoorDesk.numbered(p);
        hand(p, OwnThings.made(OwnThings.KEY, s, s.key));
        hand(p, OwnThings.made(OwnThings.PLATE, s, 0));
        p.playSound(HotelSounds.KEYS, SoundCategory.BLOCKS, 1.0F, 1.0F);
        Anchors.Desk.say(p, "own.given", Integer.toString(number));
        Hotel.learn(p, "own_door");
        Hotel.grant(p, "own_key");
        return s;
    }

    /** The papers and woods a number can be dressed in: which it is goes by the number. */
    static final String[] DECORS = {"own_navy", "own_garnet", "own_moss", "own_cream"};

    /** It is theirs, and goes home with them however the night ends. */
    private static void hand(ServerPlayerEntity p, ItemStack stack) {
        if (!p.getInventory().insertStack(stack) && !stack.isEmpty()) {
            net.minecraft.entity.ItemEntity drop = p.dropItem(stack, false);
            if (drop != null) {
                drop.resetPickupDelay();
                drop.setOwner(p.getUuid());
            }
        }
    }

    private static void poor(ServerPlayerEntity p) {
        p.sendMessage(Text.translatable("message.dreamrift.hotel.poor"), true);
    }

    /** What stands on the keys and plates somebody has on them follows the book. */
    private static void refresh(PlayerEntity p, Suite s) {
        for (int i = 0; i < p.getInventory().size(); i++) {
            ItemStack stack = p.getInventory().getStack(i);
            if (OwnThings.slot(stack) == s.slot && (stack.getItem() instanceof OwnThings.Key || stack.isOf(OwnThings.PLATE))) {
                stack.getNbt().putInt("Number", s.number);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ the sheet about one's own number

    static int tips(int size) {
        return size == 1 ? SUITE_TIPS : PENTHOUSE_TIPS;
    }

    static int dreams(int size) {
        return size == 1 ? SUITE_DREAMS : PENTHOUSE_DREAMS;
    }

    static void look(ServerPlayerEntity p) {
        Suite s = OwnState.of(p.getServer()).of(p.getUuid());
        if (desk(p) == null || !Own.enabled(p.getServer())) {
            return;
        }
        if (s == null) {
            if (waits(p)) {
                ask(p, "", 0);
            }
            return;
        }
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(s.number);
        buf.writeByte(s.size);
        buf.writeVarInt(s.size < 2 ? tips(s.size + 1) : 0);
        buf.writeVarInt(s.size < 2 ? dreams(s.size + 1) : 0);
        buf.writeVarInt(HotelScreens.purse(p));
        buf.writeVarInt(p.isCreative() ? 9999 : Plans.dreams(p.getInventory()));
        for (int n : new int[]{PLATE_PRICE, SECOND_PRICE, KEY_PRICE, NUMBER_PRICE, Own.DOORS, Own.SECOND_KEYS}) {
            buf.writeVarInt(n);
        }
        buf.writeVarInt(s.doors.size());
        for (Suite.Hung h : s.doors) {
            buf.writeString(h.world);
            buf.writeBlockPos(h.pos);
            buf.writeBoolean(h.settled);
        }
        buf.writeVarInt(s.seconds.size());
        for (Suite.Second k : s.seconds) {
            buf.writeString(k.who);
        }
        OwnNet.send(p, SHEET, buf);
    }

    private static void order(ServerPlayerEntity p, int what, int which) {
        OwnState state = OwnState.of(p.getServer());
        Suite s = state.of(p.getUuid());
        if (s == null || desk(p) == null || !Own.enabled(p.getServer())) {
            return;
        }
        switch (what) {
            case LARGER -> {
                if (s.size >= 2 || which != s.size + 1) {
                    return;
                }
                if (HotelScreens.purse(p) < tips(which) || !p.isCreative() && Plans.dreams(p.getInventory()) < dreams(which)) {
                    poor(p);
                    return;
                }
                HotelScreens.pay(p, tips(which));
                if (!p.isCreative()) {
                    Plans.payDreams(p.getInventory(), dreams(which));
                }
                s.size = which;
                state.markDirty();
                Own.fit(s);
                p.playSound(OwnThings.MOVED, SoundCategory.BLOCKS, 0.8F, 1.0F);
                Anchors.Desk.say(p, "own.larger");
            }
            case PLATE -> {
                if (isPoor(p, PLATE_PRICE)) {
                    return;
                }
                hand(p, OwnThings.made(OwnThings.PLATE, s, 0));
            }
            case KEY -> {
                if (isPoor(p, KEY_PRICE)) {
                    return;
                }
                // the lock is changed with it: whoever has found the old one has found a piece of brass
                s.key = state.cut();
                for (int i = 0; i < p.getInventory().size(); i++) {
                    ItemStack old = p.getInventory().getStack(i);
                    if (old.isOf(OwnThings.KEY) && OwnThings.slot(old) == s.slot) {
                        p.getInventory().setStack(i, ItemStack.EMPTY);
                    }
                }
                hand(p, OwnThings.made(OwnThings.KEY, s, s.key));
            }
            case SECOND -> {
                if (s.seconds.size() >= Own.SECOND_KEYS || isPoor(p, SECOND_PRICE)) {
                    return;
                }
                Suite.Second k = new Suite.Second(state.cut());
                s.seconds.add(k);
                ItemStack key = OwnThings.made(OwnThings.SECOND_KEY, s, k.serial);
                key.getNbt().putString("Owner", s.ownerName);
                hand(p, key);
                Hotel.learn(p, "own_second");
            }
            case REVOKE -> {
                if (which < 0 || which >= s.seconds.size()) {
                    return;
                }
                revoke(p, s, s.seconds.remove(which));
            }
            case UNHANG -> {
                if (which < 0 || which >= s.doors.size()) {
                    return;
                }
                Own.unhang(p.getServer(), s, s.doors.get(which), p);
            }
            case RENUMBER -> {
                ask(p, Integer.toString(s.number), NUMBER_PRICE);
                return;
            }
            default -> {
                return;
            }
        }
        state.markDirty();
        look(p);
    }

    private static boolean isPoor(ServerPlayerEntity p, int price) {
        if (HotelScreens.pay(p, price)) {
            return false;
        }
        poor(p);
        return true;
    }

    /** A key turns no longer. What its owner has left at the threshold waits for them at the lost and found, for they do not come by there any more. */
    static void revoke(ServerPlayerEntity p, Suite s, Suite.Second k) {
        NbtList left = k.whose == null || s.seconds.stream().anyMatch(o -> k.whose.equals(o.whose)) ? null : s.left.remove(k.whose);
        if (left != null) {
            Dreamer d = DreamerState.peek(p.getServer(), k.whose);
            HotelGuest g = d == null ? null : HotelGuest.of(d);
            List<ItemStack> lost = g == null ? List.of() : new ArrayList<>(g.lost());
            NbtList rest = new NbtList();
            for (net.minecraft.nbt.NbtElement e : left) {
                int free = lost.isEmpty() ? -1 : firstFree(lost);
                if (free < 0) {
                    rest.add(e);
                } else {
                    lost.set(free, ItemStack.fromNbt((net.minecraft.nbt.NbtCompound)e));
                }
            }
            if (g != null) {
                g.setLost(lost);
            }
            if (!rest.isEmpty()) {
                s.left.put(k.whose, rest);
            }
            DreamerState.of(p.getServer()).markDirty();
        }
        p.playSound(HotelSounds.KEYS, SoundCategory.BLOCKS, 0.8F, 0.8F);
    }

    private static int firstFree(List<ItemStack> all) {
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).isEmpty()) {
                return i;
            }
        }
        return -1;
    }
}
