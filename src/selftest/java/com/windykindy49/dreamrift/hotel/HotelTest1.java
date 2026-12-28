package com.windykindy49.dreamrift.hotel;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.until;
import static com.windykindy49.dreamrift.hotel.HotelTests.checkIn;
import static com.windykindy49.dreamrift.hotel.HotelTests.d;
import static com.windykindy49.dreamrift.hotel.HotelTests.guest;
import static com.windykindy49.dreamrift.hotel.HotelTests.head;
import static com.windykindy49.dreamrift.hotel.HotelTests.hold;
import static com.windykindy49.dreamrift.hotel.HotelTests.record;
import static com.windykindy49.dreamrift.hotel.HotelTests.server;
import static com.windykindy49.dreamrift.hotel.HotelTests.vial;

import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.hotel.entity.PorterEntity;
import com.windykindy49.dreamrift.hotel.room.Anchors;
import com.windykindy49.dreamrift.registry.ModEffects;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.BlockPos;

/** The house as the data has it; the card, the pillow and the deposit; the lobby, the desk and the bell; the bill. */
final class HotelTest1 {
    private static HotelBot anna;

    private HotelTest1() {
    }

    static void script() {
        after(2, () -> {
            RoomPlans.TROUBLES.forEach(t -> Dreamrift.LOG.error("SELFTEST note: trouble in the plans: " + t));
            check("the plans, the decors and the floors of the hotel are read without a word of complaint", RoomPlans.TROUBLES.isEmpty());
            long first = RoomPlans.all().stream().filter(p -> p.to > 0 && p.from <= 20).count();
            Dreamrift.LOG.info("SELFTEST note: " + first + " rooms for the first twenty numbers, " + RoomPlans.decors().size() + " decors");
            check("there are no fewer than twenty-four rooms for the first twenty numbers", first >= 24);
            check("each number up to the last landing has a floor to stand on", java.util.stream.IntStream.rangeClosed(1, 99).allMatch(FloorPlan::exists));
            check("there is no thirteenth number, and one counts past it both ways", FloorPlan.after(12) == 14 && FloorPlan.before(14) == 12 && FloorPlan.back(15, 5) == 11 && FloorPlan.back(17, 3) == 14);
            long blocks = Registries.BLOCK.getIds().stream().filter(i -> i.getNamespace().equals("dreamrift") && i.getPath().startsWith("hotel_")).count();
            long items = Registries.ITEM.getIds().stream().filter(i -> i.getNamespace().equals("dreamrift") && i.getPath().startsWith("hotel_")).count();
            long recipes = server.getRecipeManager().keys().filter(i -> i.getNamespace().equals("dreamrift") && i.getPath().startsWith("hotel_")).count();
            Dreamrift.LOG.info("SELFTEST note: the hotel has " + blocks + " blocks, " + items + " items, " + recipes + " recipes");
            List<String> bare = new ArrayList<>();
            for (var id : Registries.BLOCK.getIds()) {
                if (id.getNamespace().equals("dreamrift") && id.getPath().startsWith("hotel_") && !Registries.ITEM.containsId(id)) {
                    bare.add(id.getPath());
                }
            }
            Dreamrift.LOG.info("SELFTEST note: blocks without an item: " + bare);
            for (String table : new String[]{"drawer", "suitcase", "wardrobe", "tip"}) {
                check("there is something in the hotel's " + table, server.getLootManager().getLootTable(Dreamrift.id("hotel/" + table)) != net.minecraft.loot.LootTable.EMPTY);
            }
        });

        // ---- the card, the pillow, the deposit
        after(2, () -> {
            DevSelfTest.day();
            anna = guest("Anna", false);
            hold(anna, new ItemStack(HotelItems.CARD));
            boolean plain = anna.use(head(anna));
            check("under the pillow of a plain bed the card does nothing", !record(anna).pillowed() && anna.count(HotelItems.CARD) == 1);
            HotelTests.headboard(HotelTests.foot(anna));
            anna.use(head(anna));
            check("nor without a deposit", !record(anna).pillowed() && anna.count(HotelItems.CARD) == 1);
            check("and each time one is refused in a word", anna.told("no_headboard") != null && anna.told("no_deposit") != null);
            anna.p.getInventory().insertStack(vial(20));
            anna.use(HotelTests.foot(anna));
            check("with a deposit of eight dreams it lies under the pillow, whichever half of the bed one touched", record(anna).pillowed() && anna.count(HotelItems.CARD) == 0
                && Hotel.inVials(anna.p.getInventory()) == 20 - Hotel.DEPOSIT && record(anna).deposit() == Hotel.DEPOSIT);
            hold(anna, ItemStack.EMPTY);
            anna.p.setSneaking(true);
            anna.use(head(anna));
            anna.p.setSneaking(false);
            check("and can be taken back, and the deposit with it", !record(anna).pillowed() && anna.count(HotelItems.CARD) == 1 && Hotel.inVials(anna.p.getInventory()) == 20 && record(anna).deposit() == 0);
            anna.p.getInventory().clear();
            anna.p.getInventory().insertStack(vial(20));
            anna.p.getInventory().insertStack(new ItemStack(Items.DIAMOND, 3));
        });
        checkIn(() -> anna, "Anna");
        after(4, () -> {
            Room r = anna.room();
            check("one wakes in the lobby", r != null && r.plan.kind.equals("lobby") && r.ready());
            check("what one had on in the waking world has stayed there", anna.count(Items.DIAMOND) == 0);
            check("the lobby has its Porter, its cat and its bell", !here(PorterEntity.class).isEmpty() && !here(com.windykindy49.dreamrift.hotel.entity.HotelCatEntity.class).isEmpty() && find(r, HotelBlocks.BELL) != null);
            check("behind the desk hang the keys, on it lies the book, and a fire burns", find(r, HotelBlocks.KEY_RACK) != null && find(r, HotelBlocks.GUEST_BOOK) != null && find(r, HotelBlocks.HEARTH) != null && find(r, HotelBlocks.PIANO) != null);
            check("the way on bears the number 1", r.exit != null && r.exit.number.equals("1"));
            List<String> loose = HotelTests.apart(r);
            loose.forEach(t -> Dreamrift.LOG.error("SELFTEST note: " + t));
            check("the rails of its gallery run from post to post", loose.isEmpty());
            check("it rains behind the panes", word("hotel_sky") == HotelNet.RAIN);
            check("the book of dreams knows of the hotel now", Sonnik.knows(d(anna), "hotel_card") && Sonnik.knows(d(anna), "hotel_lobby"));
        });
        // ---- the walls
        after(2, () -> {
            Room r = anna.room();
            BlockPos w = null;
            for (BlockPos q : BlockPos.iterate(r.at, r.at.add(r.plan.sx - 1, 4, r.plan.sz - 1))) {
                if (hw().getBlockState(q).getBlock() instanceof com.windykindy49.dreamrift.hotel.block.Fittings.Wallpaper) {
                    w = q.toImmutable();
                    break;
                }
            }
            hold(anna, new ItemStack(Items.DIAMOND_PICKAXE));
            BlockState was = hw().getBlockState(w);
            anna.p.interactionManager.tryBreakBlock(w);
            check("the walls of the hotel do not break", hw().getBlockState(w) == was);
            hold(anna, new ItemStack(Items.STONE, 5));
            anna.use(r.entrance());
            check("and nothing can be put up in it", anna.count(Items.STONE) == 5);
            anna.p.getInventory().remove(s -> s.isOf(Items.STONE) || s.isOf(Items.DIAMOND_PICKAXE), -1, anna.p.playerScreenHandler.getCraftingInput());
        });
        // ---- the bell and the desk
        after(2, () -> {
            Room r = anna.room();
            anna.go("to the desk", 900, () -> HotelBot.beside(anna.p.getServerWorld(), anna.p.getPos(), find(r, HotelBlocks.BELL)));
            anna.now("rings", () -> anna.use(find(r, HotelBlocks.BELL)));
        });
        HotelTests.done(() -> anna, "from the bed one can walk up to the desk", 1000);
        after(1, () -> {
            check("one ring, and the Porter turns the book round", anna.p.currentScreenHandler instanceof HotelScreens.Desk);
            if (anna.p.currentScreenHandler instanceof HotelScreens.Desk desk) {
                check("nine places in the cloakroom, one parcel for the bed", desk.rows == 1 && desk.parcels == 1);
                HotelGuest g = record(anna);
                g.addTips(30);
                desk.onButtonClick(anna.p, HotelScreens.SOLD + 1);
                check("a drawing costs ten tips", anna.count(HotelItems.PLAN_DOORS) == 1 && g.tips() == 30 - HotelScreens.PLAN_PRICE);
                // into the cloakroom, and a parcel for the bed
                ItemStack found = Found.mark(new ItemStack(Items.AMETHYST_SHARD, 5), anna.lodger().stay);
                int free = -1;
                for (int i = 0; i < desk.slots.size(); i++) {
                    if (desk.getSlot(i).inventory == anna.p.getInventory() && desk.getSlot(i).getStack().isEmpty()) {
                        free = i;
                    }
                }
                desk.getSlot(free).setStack(found);
                desk.onSlotClick(free, 0, net.minecraft.screen.slot.SlotActionType.QUICK_MOVE, anna.p);
                check("what was found goes into the cloakroom and is one's own there", g.store().get(0).isOf(Items.AMETHYST_SHARD) && g.store().get(0).getCount() == 5 && Found.stay(g.store().get(0)) == -1);
                desk.getSlot(free).setStack(Found.mark(new ItemStack(Items.QUARTZ, 7), anna.lodger().stay));
                desk.onSlotClick(free, 0, net.minecraft.screen.slot.SlotActionType.PICKUP, anna.p);
                desk.onSlotClick(9, 0, net.minecraft.screen.slot.SlotActionType.PICKUP, anna.p);
                check("and a parcel can be sent to the bed", g.forBed().get(0).isOf(Items.QUARTZ) && g.forBed().get(0).getCount() == 7);
                ItemStack mine = new ItemStack(Items.STICK);
                check("but only of what was found here", !desk.getSlot(9).canInsert(mine) && desk.getSlot(9).canInsert(Found.keep(mine.copy())));
            }
        });
        // ---- three rings in a row
        after(120, () -> {
            anna.p.closeHandledScreen();
            BlockPos bell = find(anna.room(), HotelBlocks.BELL);
            anna.use(bell);
            anna.p.closeHandledScreen();
            anna.use(bell);
        });
        after(1, () -> {
            PorterEntity porter = here(PorterEntity.class).get(0);
            check("two rings, and he raises a finger", porter.mood() == PorterEntity.WARNS && !(anna.p.currentScreenHandler instanceof HotelScreens.Desk));
            anna.use(find(anna.room(), HotelBlocks.BELL));
            check("three, and he is affronted", porter.mood() == PorterEntity.AFFRONTED);
            anna.use(find(anna.room(), HotelBlocks.BELL));
            check("and will not speak to anybody for a minute", !(anna.p.currentScreenHandler instanceof HotelScreens.Desk));
            Anchors.Desk.AFFRONTED = 60;
        });
        // ---- the waking key: in the lobby that is a check-out
        after(4, () -> {
            anna.p.getInventory().insertStack(Found.mark(new ItemStack(Items.GOLD_INGOT, 4), anna.lodger().stay));
            // (with the book of the desk open before them, and something in hand)
            HotelScreens.openDesk(anna.p, 0);
            anna.p.currentScreenHandler.setCursorStack(Found.mark(new ItemStack(Items.EMERALD, 2), anna.lodger().stay));
            Hotel.tryWake(anna.p);
        });
        after(3, () -> {
            check("the bill is paid and one is awake", !SleepManager.isAsleep(anna.p) && Stay.of(anna.p.getUuid()) == null && Stay.all().isEmpty());
            check("one's own is there, the finds of the night too, the parcel lies by the bed", anna.count(Items.DIAMOND) == 3 && anna.count(Items.GOLD_INGOT) == 4 && anna.count(Items.QUARTZ) == 7);
            check("the mark is off them", !Found.is(find(anna, Items.GOLD_INGOT)) && !Found.is(find(anna, Items.QUARTZ)));
            check("and so is what they had in hand over the open book", anna.count(Items.EMERALD) == 2 && !Found.is(find(anna, Items.EMERALD)));
            check("the parcel is not written down once more as the book is shut", record(anna).forBed().stream().allMatch(ItemStack::isEmpty) && anna.p.currentScreenHandler == anna.p.playerScreenHandler);
            check("the deposit is back in the vial, the card in the pocket", Hotel.inVials(anna.p.getInventory()) == 20 && anna.count(HotelItems.CARD) == 1 && record(anna).deposit() == 0);
            check("the drawing went home as well", anna.count(HotelItems.PLAN_DOORS) == 1);
            check("what lies in the cloakroom lies there", record(anna).store().get(0).isOf(Items.AMETHYST_SHARD));
            anna.p.removeStatusEffect(ModEffects.WEARINESS);
        });
        until("the lobby is taken down again", 900, () -> HotelState.of(server).dirty.isEmpty());
        gone("of the lobby nothing is left", 0);
        after(1, () -> {
            anna.leaveGame();
            Anchors.Desk.AFFRONTED = 1200;
        });
    }

    static net.minecraft.server.world.ServerWorld hw() {
        return HotelTests.hotel();
    }

    private static int word(String channel) {
        net.minecraft.network.PacketByteBuf b = anna.word(channel);
        return b == null ? -1 : b.readByte();
    }

    static ItemStack find(HotelBot b, net.minecraft.item.Item item) {
        for (int i = 0; i < b.p.getInventory().size(); i++) {
            if (b.p.getInventory().getStack(i).isOf(item)) {
                return b.p.getInventory().getStack(i);
            }
        }
        return ItemStack.EMPTY;
    }

    /** The first block of a kind in a room. */
    static BlockPos find(Room r, net.minecraft.block.Block block) {
        for (BlockPos q : BlockPos.iterate(r.at, r.at.add(r.plan.sx - 1, r.plan.sy - 1, r.plan.sz - 1))) {
            if (r.world().getBlockState(q).isOf(block)) {
                return q.toImmutable();
            }
        }
        return null;
    }

    static <T extends net.minecraft.entity.Entity> List<T> here(Class<T> type) {
        return hw().getEntitiesByClass(type, anna.p.getBoundingBox().expand(60.0), e -> !e.isRemoved());
    }

    /** Waits till all of these strips are there, those who may have been left in them too, and looks whether they are empty. */
    static void gone(String what, int... slots) {
        until(what + ": all of the ground is there", 4000, () -> {
            boolean all = true;
            for (int slot : slots) {
                int x = slot * Stay.STRIP + Stay.LANE / 2;
                for (int cx = x - 24 >> 4; cx <= x + 24 >> 4; cx++) {
                    for (int cz = -260 >> 4; cz <= 300 >> 4; cz++) {
                        if (!hw().isChunkLoaded(net.minecraft.util.math.ChunkPos.toLong(cx, cz))) {
                            Works.hold(hw(), new int[]{cx << 4, 0, cz << 4, cx << 4, 0, cz << 4});
                            all = false;
                        }
                    }
                }
            }
            return all;
        });
        after(1, () -> {
            boolean none = true;
            for (int slot : slots) {
                none &= nothingAt(slot);
            }
            check(what, none);
        });
    }

    /** Whether the strip of this company is empty: no block and nobody. */
    private static boolean nothingAt(int slot) {
        int left = 0;
        String first = null;
        int x = slot * Stay.STRIP + Stay.LANE / 2;
        for (int cx = x - 24 >> 4; cx <= x + 24 >> 4; cx++) {
            for (int cz = -260 >> 4; cz <= 300 >> 4; cz++) {
                var chunk = hw().getChunk(cx, cz);
                for (var section : chunk.getSectionArray()) {
                    if (section != null && !section.isEmpty()) {
                        left++;
                    }
                }
                if (left > 0 && first == null) {
                    for (net.minecraft.util.math.BlockPos p : net.minecraft.util.math.BlockPos.iterate(cx << 4, 0, cz << 4, (cx << 4) + 15, 255, (cz << 4) + 15)) {
                        if (first == null && !hw().getBlockState(p).isAir()) {
                            first = hw().getBlockState(p) + " at " + p.toShortString();
                        }
                    }
                }
            }
        }
        var who = hw().getEntitiesByClass(net.minecraft.entity.Entity.class, new net.minecraft.util.math.Box(x - 100, 0, -300, x + 100, 255, 400), e -> !(e instanceof net.minecraft.entity.player.PlayerEntity));
        if (left > 0 || !who.isEmpty()) {
            Dreamrift.LOG.info("SELFTEST note: left standing: " + left + " sections, " + first + ", " + who);
        }
        return left == 0 && who.isEmpty();
    }
}
