package com.windykindy49.dreamrift.hotel;

import com.windykindy49.dreamrift.Dreamrift;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtElement;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.screen.Property;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** The desk, the machine, the lift and the call for a bellhop, on the server's side of the screen. */
public final class HotelScreens {
    /** What the Porter sells, and what the machine on a landing does, in tips. */
    public static int BELL_PRICE = 8, PLAN_PRICE = 10, SIGN_PRICE = 3, TEA_PRICE = 1, COCOA_PRICE = 2, SUPPER_PRICE = 3;
    /** What the lost and found asks for a thing, what the lift costs, and what it costs to have a companion called back. */
    public static int LOST_PRICE = 2, LIFT_PRICE = 1, RECALL_PRICE = 5;
    /** What a later morning costs the first time; the second time twice as much, and so on. */
    public static int LATER_PRICE = 5;
    /** From which landing on the drawing of a lift is among the goods. */
    public static int LIFT_PLAN = 30;

    public static final ScreenHandlerType<Desk> DESK = Registry.register(Registries.SCREEN_HANDLER, Dreamrift.id("hotel_desk"), new ExtendedScreenHandlerType<>(Desk::new));
    public static final ScreenHandlerType<Machine> MACHINE = Registry.register(Registries.SCREEN_HANDLER, Dreamrift.id("hotel_machine"), new ExtendedScreenHandlerType<>(Machine::new));
    public static final ScreenHandlerType<Lift> LIFT = Registry.register(Registries.SCREEN_HANDLER, Dreamrift.id("hotel_lift"), new ExtendedScreenHandlerType<>(Lift::new));
    public static final ScreenHandlerType<Call> CALL = Registry.register(Registries.SCREEN_HANDLER, Dreamrift.id("hotel_call"), new ExtendedScreenHandlerType<>(Call::new));

    private HotelScreens() {
    }

    static void init() {
    }

    /** Something with a price in tips. */
    public record Offer(ItemStack stack, int price) {
        static void write(PacketByteBuf buf, List<Offer> all) {
            buf.writeVarInt(all.size());
            for (Offer o : all) {
                buf.writeItemStack(o.stack);
                buf.writeVarInt(o.price);
            }
        }

        static List<Offer> read(PacketByteBuf buf) {
            List<Offer> out = new ArrayList<>();
            for (int n = buf.readVarInt(); n > 0; n--) {
                out.add(new Offer(buf.readItemStack(), buf.readVarInt()));
            }
            return out;
        }
    }

    /** Tips in the hand and tips on the account are the same tips. */
    public static int purse(PlayerEntity p) {
        return Found.tips(p.getInventory()) + HotelGuest.of(p).tips();
    }

    /** Pays from the hand first, then from the account. */
    public static boolean pay(PlayerEntity p, int price) {
        if (purse(p) < price) {
            return false;
        }
        int hand = Math.min(price, Found.tips(p.getInventory()));
        Found.pay(p.getInventory(), hand);
        HotelGuest.of(p).addTips(hand - price);
        p.getWorld().playSound(null, p.getBlockPos(), HotelSounds.TIPS, SoundCategory.PLAYERS, 0.8F, 1.0F);
        return true;
    }

    static void hand(PlayerEntity p, ItemStack stack) {
        ItemStack s = Found.keep(stack.copy());
        if (!p.getInventory().insertStack(s)) {
            p.dropItem(s, false);
        }
    }

    // ------------------------------------------------------------------------------------------------ the reception desk

    /** What stands on the button for a later morning. */
    public static final net.minecraft.item.Item LATER_SIGN = net.minecraft.item.Items.CLOCK;

    /** Buttons of the desk: the bill, the lost and found, then what is sold, then who can be called back. */
    public static final int CHECK_OUT = 0, LOST = 1, SOLD = 10, CALL_BACK = 40;

    public static final class Desk extends ScreenHandler {
        public final int rows, parcels, landing;
        public final List<Offer> offers;
        public final List<String> away;
        public final List<ItemStack> lost;
        private final List<UUID> awayIds = new ArrayList<>();
        private final SimpleInventory store = new SimpleInventory(Cloakroom.MOST), bed = new SimpleInventory(3);
        private final Property tips = Property.create(), left = Property.create(), supper = Property.create();
        private final PlayerEntity player;
        /** What is written down of the cloakroom and of what is to be at the bed, as it was last seen from here. (Whoever writes it anew puts another list there.) */
        private NbtElement hung, sent;

        Desk(int syncId, PlayerInventory inv, PacketByteBuf buf) {
            this(syncId, inv, buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), Offer.read(buf), buf.readList(PacketByteBuf::readString), buf.readList(PacketByteBuf::readItemStack));
        }

        Desk(int syncId, PlayerInventory inv, int rows, int parcels, int landing, List<Offer> offers, List<String> away, List<ItemStack> lost) {
            super(DESK, syncId);
            this.rows = rows;
            this.parcels = parcels;
            this.landing = landing;
            this.offers = offers;
            this.away = away;
            this.lost = lost;
            this.player = inv.player;
            for (int i = 0; i < rows * 9; i++) {
                this.addSlot(new Slot(this.store, i, LEFT + 8 + i % 9 * 18, 18 + i / 9 * 18) {
                    @Override
                    public boolean canInsert(ItemStack stack) {
                        return !stack.isIn(Found.STAYS);
                    }
                });
            }
            for (int i = 0; i < 3; i++) {
                final boolean there = i < parcels;
                this.addSlot(new Slot(this.bed, i, LEFT + 176 + 20, 30 + i * 22) {
                    // only what was found in the hotel can be sent into the waking world, as at any check-out
                    @Override
                    public boolean canInsert(ItemStack stack) {
                        return there && Found.is(stack) && !stack.isIn(Found.STAYS);
                    }

                    @Override
                    public boolean isEnabled() {
                        return there;
                    }
                });
            }
            int y = 18 + rows * 18 + 13;
            for (int i = 0; i < 27; i++) {
                this.addSlot(new Slot(inv, 9 + i, LEFT + 8 + i % 9 * 18, y + i / 9 * 18));
            }
            for (int i = 0; i < 9; i++) {
                this.addSlot(new Slot(inv, i, LEFT + 8 + i * 18, y + 58));
            }
            this.addProperty(this.tips);
            this.addProperty(this.left);
            this.addProperty(this.supper);
            if (this.player instanceof ServerPlayerEntity p) {
                this.look(p);
                this.count(p);
            }
        }

        /**
         * The book shows what is written down, also when somebody else has written it while it lay open: a bellhop sets a bag down behind the desk, or the guest has woken and been given what was to be
         * at the bed. What stood here before would else be put back over it, and the bag would be gone and the parcels there twice.
         */
        private void look(ServerPlayerEntity p) {
            HotelGuest g = HotelGuest.of(p);
            if (g.raw().get("store") != this.hung) {
                this.hung = g.raw().get("store");
                show(this.store, g.store());
            }
            if (g.raw().get("bed") != this.sent) {
                this.sent = g.raw().get("bed");
                show(this.bed, g.forBed());
            }
        }

        private static void show(SimpleInventory in, List<ItemStack> all) {
            for (int i = 0; i < in.size(); i++) {
                in.setStack(i, i < all.size() ? all.get(i) : ItemStack.EMPTY);
            }
        }

        /** How wide the board to the left of the main one is. */
        public static final int LEFT = 82, RIGHT = 58;

        private void count(ServerPlayerEntity p) {
            this.tips.set(purse(p));
            Lodger l = Stay.lodger(p);
            this.left.set(l == null ? 0 : (int)Math.max(0L, l.stay.left() / 20L));
            this.supper.set(l != null && l.supper > 0 ? 1 : 0);
        }

        /** Whether a supper has been ordered and has not come yet. */
        public boolean supperComes() {
            return this.supper.get() != 0;
        }

        public int tips() {
            return this.tips.get();
        }

        /** Seconds till dawn. */
        public int secondsLeft() {
            return this.left.get();
        }

        @Override
        public void sendContentUpdates() {
            if (this.player instanceof ServerPlayerEntity p) {
                this.look(p);
                this.count(p);
            }
            super.sendContentUpdates();
        }

        /** Writes down what lies there now: after every click, and at no other time. */
        private void keep() {
            if (this.player instanceof ServerPlayerEntity p) {
                HotelGuest g = HotelGuest.of(p);
                List<ItemStack> s = new ArrayList<>(), b = new ArrayList<>();
                for (int i = 0; i < this.store.size(); i++) {
                    s.add(Found.own(this.store.getStack(i)).copy());
                }
                for (int i = 0; i < 3; i++) {
                    b.add(this.bed.getStack(i).copy());
                }
                g.setStore(s);
                g.setForBed(b);
                this.hung = g.raw().get("store");
                this.sent = g.raw().get("bed");
            }
        }

        @Override
        public void onSlotClick(int slot, int button, SlotActionType type, PlayerEntity player) {
            if (this.player instanceof ServerPlayerEntity p) {
                this.look(p);
            }
            super.onSlotClick(slot, button, type, player);
            this.keep();
        }

        @Override
        public ItemStack quickMove(PlayerEntity player, int index) {
            Slot slot = this.slots.get(index);
            if (!slot.hasStack()) {
                return ItemStack.EMPTY;
            }
            ItemStack stack = slot.getStack(), was = stack.copy();
            int kept = this.rows * 9 + 3;
            if (index < kept ? !this.insertItem(stack, kept, this.slots.size(), true) : !this.insertItem(stack, 0, this.rows * 9, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) {
                slot.setStack(ItemStack.EMPTY);
            } else {
                slot.markDirty();
            }
            return was;
        }

        @Override
        public boolean onButtonClick(PlayerEntity player, int id) {
            if (!(player instanceof ServerPlayerEntity p)) {
                return true;
            }
            HotelGuest g = HotelGuest.of(p);
            Lodger l = Stay.lodger(p);
            if (id == CHECK_OUT) {
                p.closeHandledScreen();
                Hotel.checkOut(p);
                return true;
            }
            if (id == LOST) {
                List<ItemStack> lost = new ArrayList<>(g.lost());
                for (int i = 0; i < lost.size(); i++) {
                    if (!lost.get(i).isEmpty()) {
                        if (pay(p, LOST_PRICE)) {
                            ItemStack back = lost.get(i);
                            lost.set(i, ItemStack.EMPTY);
                            g.setLost(lost);
                            if (!p.getInventory().insertStack(back)) {
                                p.dropItem(back, false);
                            }
                            openDesk(p, this.landing);
                        } else {
                            poor(p, LOST_PRICE);
                        }
                        return true;
                    }
                }
                return true;
            }
            if (id >= SOLD && id < SOLD + this.offers.size()) {
                Offer o = this.offers.get(id - SOLD);
                if (o.stack.isOf(LATER_SIGN)) {
                    int price = l == null ? 0 : l.stay.laterPrice();
                    if (l != null && price != o.price) {
                        // (one of the company has paid for one since the book was opened: nobody pays another price than the one on the button)
                        openDesk(p, this.landing);
                        return true;
                    }
                    if (price <= 0) {
                        return true;
                    }
                    if (pay(p, price)) {
                        l.stay.later();
                        p.playSound(HotelSounds.CLOCK_STRIKES, SoundCategory.AMBIENT, 0.4F, 1.35F);
                        openDesk(p, this.landing);
                    } else {
                        poor(p, price);
                    }
                    return true;
                }
                if (o.stack.isOf(HotelItems.SUPPER)) {
                    // not over the desk: it is brought
                    RoomService.order(p, this.landing);
                } else if (pay(p, o.price)) {
                    hand(p, o.stack);
                } else {
                    poor(p, o.price);
                }
                return true;
            }
            if (id >= CALL_BACK && id < CALL_BACK + this.awayIds.size() && l != null) {
                UUID who = this.awayIds.get(id - CALL_BACK);
                ServerPlayerEntity other = p.getServer().getPlayerManager().getPlayer(who);
                if (other == null || !l.stay.evicted.contains(who)) {
                    return true;
                }
                if (pay(p, RECALL_PRICE)) {
                    l.stay.evicted.remove(who);
                    Hotel.callBack(other, l.stay);
                    openDesk(p, this.landing);
                } else {
                    poor(p, RECALL_PRICE);
                }
                return true;
            }
            return false;
        }

        private static void poor(ServerPlayerEntity p, int price) {
            p.sendMessage(Text.translatable("message.dreamrift.hotel.poor"), true);
        }

        @Override
        public void onClosed(PlayerEntity player) {
            super.onClosed(player);
            if (this.player instanceof ServerPlayerEntity p) {
                HotelGuest.of(p).meet("landing");
            }
        }

        @Override
        public boolean canUse(PlayerEntity player) {
            return !(player instanceof ServerPlayerEntity p) || Hotel.is(p.getWorld()) && Stay.lodger(p) != null && Stay.lodger(p).room != null && Stay.lodger(p).room.lane == null;
        }
    }

    /** The desk of the lobby or of a landing: the Porter turns the book round. */
    public static void openDesk(ServerPlayerEntity p, int landing) {
        HotelGuest g = HotelGuest.of(p);
        int rows = Cloakroom.places(g) / 9, parcels = Cloakroom.parcels(g);
        List<Offer> offers = new ArrayList<>(List.of(new Offer(new ItemStack(HotelBlocks.BELL), BELL_PRICE)));
        for (net.minecraft.item.Item plan : List.of(HotelItems.PLAN_DOORS, HotelItems.PLAN_WALLS, HotelItems.PLAN_LIGHTS, HotelItems.PLAN_FURNITURE, HotelItems.PLAN_SERVICE)) {
            offers.add(new Offer(new ItemStack(plan), PLAN_PRICE));
        }
        if (landing >= LIFT_PLAN) {
            offers.add(new Offer(new ItemStack(HotelItems.PLAN_LIFT), PLAN_PRICE));
        }
        if (com.windykindy49.dreamrift.guard.strange.DoorDesk.given(p)) {
            offers.add(new Offer(new ItemStack(com.windykindy49.dreamrift.guard.strange.Strange.NOWHERE_DOOR_ITEM, 2), com.windykindy49.dreamrift.guard.strange.DoorDesk.PRICE));
        }
        if (Stay.lodger(p) != null && RoomService.serves(Stay.lodger(p).stay, landing)) {
            offers.add(new Offer(new ItemStack(HotelItems.SUPPER), SUPPER_PRICE));
        }
        List<String> away = new ArrayList<>();
        List<UUID> ids = new ArrayList<>();
        Stay s = Stay.of(p.getUuid());
        if (s != null && Hotel.LATER_MOST > 0) {
            offers.add(new Offer(new ItemStack(LATER_SIGN), s.laterPrice()));
        }
        if (s != null) {
            for (UUID id : s.evicted) {
                ServerPlayerEntity o = p.getServer().getPlayerManager().getPlayer(id);
                if (o != null) {
                    away.add(o.getGameProfile().getName());
                    ids.add(id);
                }
            }
        }
        List<ItemStack> lost = new ArrayList<>(g.lost());
        lost.removeIf(ItemStack::isEmpty);
        p.openHandledScreen(new ExtendedScreenHandlerFactory() {
            @Override
            public void writeScreenOpeningData(ServerPlayerEntity player, PacketByteBuf buf) {
                buf.writeVarInt(rows);
                buf.writeVarInt(parcels);
                buf.writeVarInt(landing);
                Offer.write(buf, offers);
                buf.writeCollection(away, PacketByteBuf::writeString);
                buf.writeCollection(lost, PacketByteBuf::writeItemStack);
            }

            @Override
            public Text getDisplayName() {
                return Text.translatable("screen.dreamrift.hotel_desk");
            }

            @Override
            public ScreenHandler createMenu(int syncId, PlayerInventory inv, PlayerEntity player) {
                Desk d = new Desk(syncId, inv, rows, parcels, landing, offers, away, lost);
                d.awayIds.addAll(ids);
                return d;
            }
        });
        Hotel.learn(p, "hotel_cloakroom");
    }

    // ------------------------------------------------------------------------------------------------ the machine on a landing

    public static final class Machine extends ScreenHandler {
        public final List<Offer> offers;
        public final BlockPos at;
        private final Property tips = Property.create();
        private final PlayerEntity player;

        Machine(int syncId, PlayerInventory inv, PacketByteBuf buf) {
            this(syncId, inv, Offer.read(buf), buf.readBlockPos());
        }

        Machine(int syncId, PlayerInventory inv, List<Offer> offers, BlockPos at) {
            super(MACHINE, syncId);
            this.offers = offers;
            this.at = at;
            this.player = inv.player;
            this.addProperty(this.tips);
        }

        public int tips() {
            return this.tips.get();
        }

        @Override
        public void sendContentUpdates() {
            if (this.player instanceof ServerPlayerEntity p) {
                this.tips.set(purse(p));
            }
            super.sendContentUpdates();
        }

        @Override
        public boolean onButtonClick(PlayerEntity player, int id) {
            if (player instanceof ServerPlayerEntity p && id >= 0 && id < this.offers.size()) {
                Offer o = this.offers.get(id);
                if (pay(p, o.price)) {
                    com.windykindy49.dreamrift.hotel.block.Fittings.Vending.dispense(p.getWorld().getBlockState(this.at), p.getWorld(), this.at, Found.keep(o.stack.copy()));
                } else {
                    p.sendMessage(Text.translatable("message.dreamrift.hotel.poor"), true);
                }
            }
            return true;
        }

        @Override
        public ItemStack quickMove(PlayerEntity player, int slot) {
            return ItemStack.EMPTY;
        }

        @Override
        public boolean canUse(PlayerEntity player) {
            return player.squaredDistanceTo(this.at.toCenterPos()) < 64.0 && player.getWorld().getBlockState(this.at).isOf(HotelBlocks.VENDING);
        }
    }

    public static void openMachine(ServerPlayerEntity p, BlockPos at) {
        List<Offer> offers = List.of(new Offer(new ItemStack(HotelItems.TEA), TEA_PRICE), new Offer(new ItemStack(HotelItems.COCOA), COCOA_PRICE), new Offer(new ItemStack(HotelItems.SIGN), SIGN_PRICE));
        p.openHandledScreen(new ExtendedScreenHandlerFactory() {
            @Override
            public void writeScreenOpeningData(ServerPlayerEntity player, PacketByteBuf buf) {
                Offer.write(buf, offers);
                buf.writeBlockPos(at);
            }

            @Override
            public Text getDisplayName() {
                return Text.translatable("block.dreamrift.hotel_vending");
            }

            @Override
            public ScreenHandler createMenu(int syncId, PlayerInventory inv, PlayerEntity player) {
                return new Machine(syncId, inv, offers, at);
            }
        });
    }

    // ------------------------------------------------------------------------------------------------ the lift

    public static final class Lift extends ScreenHandler {
        /** The landing it stands at, and the highest the guest has reached. */
        public final int here, highest;
        private final Property tips = Property.create();
        private final PlayerEntity player;

        Lift(int syncId, PlayerInventory inv, PacketByteBuf buf) {
            this(syncId, inv, buf.readVarInt(), buf.readVarInt());
        }

        Lift(int syncId, PlayerInventory inv, int here, int highest) {
            super(LIFT, syncId);
            this.here = here;
            this.highest = highest;
            this.player = inv.player;
            this.addProperty(this.tips);
        }

        public int tips() {
            return this.tips.get();
        }

        @Override
        public void sendContentUpdates() {
            if (this.player instanceof ServerPlayerEntity p) {
                this.tips.set(purse(p));
            }
            super.sendContentUpdates();
        }

        @Override
        public boolean onButtonClick(PlayerEntity player, int id) {
            int to = id * 10;
            if (player instanceof ServerPlayerEntity p && to >= 0 && to <= this.highest && to != this.here) {
                p.closeHandledScreen();
                // (nobody takes a tip from one of the staff)
                com.windykindy49.dreamrift.hotel.room.Anchors.ride(p, to, com.windykindy49.dreamrift.hotel.waking.Livery.capped(p) || pay(p, LIFT_PRICE));
            }
            return true;
        }

        @Override
        public ItemStack quickMove(PlayerEntity player, int slot) {
            return ItemStack.EMPTY;
        }

        @Override
        public boolean canUse(PlayerEntity player) {
            return !(player instanceof ServerPlayerEntity p) || Hotel.is(p.getWorld()) && Stay.lodger(p) != null;
        }
    }

    /** The same, for landings a button of the game has no number for (wing/WingNet). */
    public static void rideTo(ServerPlayerEntity p, int landing) {
        if (p.currentScreenHandler instanceof Lift lift && landing % 10 == 0) {
            lift.onButtonClick(p, landing / 10);
        }
    }

    public static void openLift(ServerPlayerEntity p, int here) {
        int highest = HotelGuest.of(p).landing();
        p.openHandledScreen(new ExtendedScreenHandlerFactory() {
            @Override
            public void writeScreenOpeningData(ServerPlayerEntity player, PacketByteBuf buf) {
                buf.writeVarInt(here);
                buf.writeVarInt(highest);
            }

            @Override
            public Text getDisplayName() {
                return Text.translatable("screen.dreamrift.hotel_lift");
            }

            @Override
            public ScreenHandler createMenu(int syncId, PlayerInventory inv, PlayerEntity player) {
                return new Lift(syncId, inv, here, highest);
            }
        });
    }

    // ------------------------------------------------------------------------------------------------ a bellhop is sent for

    /** The cloakroom, seen from another dream: one thing in it can be pointed at. */
    public static final class Call extends ScreenHandler {
        public final int rows;
        private final SimpleInventory store = new SimpleInventory(Cloakroom.MOST);

        Call(int syncId, PlayerInventory inv, PacketByteBuf buf) {
            this(syncId, inv, buf.readVarInt());
        }

        Call(int syncId, PlayerInventory inv, int rows) {
            super(CALL, syncId);
            this.rows = rows;
            for (int i = 0; i < rows * 9; i++) {
                this.addSlot(new Slot(this.store, i, 8 + i % 9 * 18, 18 + i / 9 * 18) {
                    @Override
                    public boolean canInsert(ItemStack stack) {
                        return false;
                    }

                    @Override
                    public boolean canTakeItems(PlayerEntity player) {
                        return false;
                    }
                });
            }
            if (inv.player instanceof ServerPlayerEntity p) {
                List<ItemStack> s = HotelGuest.of(p).store();
                for (int i = 0; i < s.size(); i++) {
                    this.store.setStack(i, s.get(i));
                }
            }
        }

        @Override
        public void onSlotClick(int slot, int button, SlotActionType type, PlayerEntity player) {
            if (player instanceof ServerPlayerEntity p && slot >= 0 && slot < this.rows * 9 && this.slots.get(slot).hasStack()) {
                p.closeHandledScreen();
                GuestCards.bring(p, slot);
            }
        }

        @Override
        public ItemStack quickMove(PlayerEntity player, int slot) {
            return ItemStack.EMPTY;
        }

        @Override
        public boolean canUse(PlayerEntity player) {
            return true;
        }
    }

    static void openCall(ServerPlayerEntity p) {
        int rows = Cloakroom.places(HotelGuest.of(p)) / 9;
        p.openHandledScreen(new ExtendedScreenHandlerFactory() {
            @Override
            public void writeScreenOpeningData(ServerPlayerEntity player, PacketByteBuf buf) {
                buf.writeVarInt(rows);
            }

            @Override
            public Text getDisplayName() {
                return Text.translatable("screen.dreamrift.hotel_call");
            }

            @Override
            public ScreenHandler createMenu(int syncId, PlayerInventory inv, PlayerEntity player) {
                return new Call(syncId, inv, rows);
            }
        });
    }

    /** Where in a room somebody stands who has just stepped out of the lift. */
    static Vec3d out(Room.Place lift) {
        return lift.floor();
    }
}
