package com.windykindy49.dreamrift.hotel;

import static com.windykindy49.dreamrift.DevSelfTest.Y;
import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.ow;
import static com.windykindy49.dreamrift.DevSelfTest.until;
import static com.windykindy49.dreamrift.hotel.HotelTests.bed;
import static com.windykindy49.dreamrift.hotel.HotelTests.checkIn;
import static com.windykindy49.dreamrift.hotel.HotelTests.d;
import static com.windykindy49.dreamrift.hotel.HotelTests.guest;
import static com.windykindy49.dreamrift.hotel.HotelTests.head;
import static com.windykindy49.dreamrift.hotel.HotelTests.hold;
import static com.windykindy49.dreamrift.hotel.HotelTests.home;
import static com.windykindy49.dreamrift.hotel.HotelTests.put;
import static com.windykindy49.dreamrift.hotel.HotelTests.record;
import static com.windykindy49.dreamrift.hotel.HotelTests.server;
import static com.windykindy49.dreamrift.hotel.HotelTests.vial;

import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.Rules;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.hotel.block.HotelDoorBlock;
import com.windykindy49.dreamrift.hotel.entity.BellhopEntity;
import com.windykindy49.dreamrift.hotel.entity.CartEntity;
import com.windykindy49.dreamrift.hotel.room.Anchors;
import com.windykindy49.dreamrift.hotel.room.Scares;
import com.windykindy49.dreamrift.hotel.room.Staff;
import com.windykindy49.dreamrift.registry.ModEffects;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.DoorBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** How one comes to the hotel by one's own will and in no other way; every end a night can have; a company; what the hotel still does in other dreams. */
final class HotelTest5 {
    /** Whether the dream book has the bill of a guest's last night, as something new to read. */
    private static boolean billed(HotelBot b, String how, int kept, int lost) {
        net.minecraft.nbt.NbtCompound bill = record(b).raw().getCompound("bill");
        java.util.Map<String, net.minecraft.text.Text> notes = new java.util.HashMap<>();
        Hotel.notes(HotelTests.d(b), notes);
        return bill.getString("how").equals(how) && bill.getInt("kept") == kept && bill.getInt("lost") == lost && notes.containsKey("hotel_out") && !HotelTests.d(b).known.contains("read.hotel_out");
    }

    private static HotelBot ida, karl, olga;
    private static BlockPos door;
    private static int chance, was, seen;
    private static float before;
    private static Stay stay;
    private static int late;
    private static Vec3d there;

    private HotelTest5() {
    }

    private static int dreams(HotelBot b) {
        return Hotel.inVials(b.p.getInventory());
    }

    private static void sleep(HotelBot b) {
        DevSelfTest.night();
        // (the world knows only with its next tick that it is dark)
        ow.calculateAmbientDarkness();
        home(b);
        b.p.removeStatusEffect(ModEffects.WEARINESS);
        b.p.trySleep(head(b));
    }

    static void script() {
        // ------------------------------------------------------------------------------------------------ the lone door
        after(2, () -> {
            chance = Scares.CHANCE;
            Scares.CHANCE = 0;
            ida = guest("Ida", true);
            check("one who has never been out on the plane has no door in the dream", !Hotel.doorStands(server, d(ida)));
            d(ida).rank = Dreamer.RANK_WALKER;
            check("one who has, has it", Hotel.doorStands(server, d(ida)));
            sleep(ida);
        });
        until("Ida dreams, and it is her own dream", 900, () -> SleepManager.isDreaming(ida.p) && DreamWorld.isDreamWorld(ida.p.getWorld()));
        after(5, () -> {
            door = Hotel.entry(ida.p.getUuid());
            check("a door stands in it", door != null && ida.p.getWorld().getBlockState(door).getBlock() instanceof HotelDoorBlock);
            check("with the number 1 on it and light under it", ida.p.getWorld().getBlockEntity(door) instanceof HotelDoorBlock.Entity e && e.number.equals("1") && e.glow);
            check("it is shut, and near", !ida.p.getWorld().getBlockState(door).get(DoorBlock.OPEN) && door.isWithinDistance(ida.p.getPos(), 40.0));
        });
        after(240, () -> check("nothing comes of it by itself", DreamWorld.isDreamWorld(ida.p.getWorld()) && Stay.lodger(ida.p) == null && !ida.p.getWorld().getBlockState(door).get(DoorBlock.OPEN)));
        after(1, () -> SleepManager.wake(ida.p, SleepManager.Wake.SELF, 0.0F, null));
        after(3, () -> {
            check("and one wakes as from any dream", !SleepManager.isAsleep(ida.p) && !d(ida).hostType.equals(Hotel.HOST));
            sleep(ida);
        });
        until("the next night", 300, () -> SleepManager.isDreaming(ida.p) && DreamWorld.isDreamWorld(ida.p.getWorld()));
        after(5, () -> {
            door = Hotel.entry(ida.p.getUuid());
            check("it stands there again", door != null);
            Direction f = ida.p.getWorld().getBlockState(door).get(DoorBlock.FACING);
            there = Vec3d.ofBottomCenter(door.offset(f));
            ida.stand(Vec3d.ofBottomCenter(door.offset(f.getOpposite())), f.asRotation());
        });
        after(25, () -> {
            check("near it, the book has a chapter about it", Sonnik.knows(d(ida), "hotel_door"));
            check("nothing is behind it before a hand is laid on it", Stay.all().isEmpty());
            late = server.getTicks();
            ida.use(door);
        });
        until("it gives way to a hand", 160, () -> ida.p.getWorld().getBlockState(door).get(DoorBlock.OPEN));
        after(1, () -> {
            // (after seven seconds it gives way whatever has come of the lobby; and at this pace those are over before a machine with much else to do has built it)
            boolean waited = server.getTicks() - late > Stay.WAITS;
            check("the lobby stands behind it by then, and there is one for one hand", Stay.all().size() == 1 && (waited || Stay.all().iterator().next().anchor(0).ready()));
        });
        // (step by step, as a game tells the server of them: the door takes one away in the middle of such a step)
        after(1, () -> late = 0);
        until("whoever goes through it is in the lobby", 60, () -> {
            if (DreamWorld.isDreamWorld(ida.p.getWorld())) {
                Vec3d a = ida.p.getPos(), v = there.subtract(a).multiply(1.0, 0.0, 1.0);
                if (v.length() > 0.05) {
                    ida.stride(a.add(v.normalize().multiply(0.1)));
                }
                return false;
            }
            late++;
            return Hotel.is(ida.p.getWorld()) && ida.room() != null;
        });
        after(3, () -> {
            check("and is there at once, before its door, and frightened by nothing (" + late + ", " + ida.p.getBlockPos().toShortString() + ")", late <= 3 && ida.lodger().tremble < 1.0F
                && ida.p.getPos().distanceTo(ida.room().spot("arrive").floor()) < 1.0);
            check("nothing has been taken for it", record(ida).deposit() == 0 && !record(ida).known());
            ((Anchors.Desk)ida.room().kind).rung(ida.lodger());
            check("the Porter hands over the card and the rules", ida.count(HotelItems.CARD) == 1 && ida.count(HotelItems.BOOKLET) == 1 && record(ida).known() && Sonnik.knows(d(ida), "hotel_card"));
            check("and says so, in the chat and under his own name", ida.porterSaid("welcome"));
        });
        // ---- somebody whose bed stands beside hers goes through a door of their own
        after(1, () -> {
            olga = guest("Olga", true);
            HotelTests.bed(olga, true, HotelTests.foot(ida).east(5));
            d(olga).rank = Dreamer.RANK_WALKER;
            sleep(olga);
        });
        until("Olga, whose bed stands beside Ida's, dreams too, and has a door of her own", 900, () -> SleepManager.isDreaming(olga.p) && Hotel.entry(olga.p.getUuid()) != null);
        after(3, () -> Hotel.throughEntry(olga.p, Hotel.entry(olga.p.getUuid())));
        after(3, () -> check("behind it is the lobby Ida is in already", olga.room() != null && olga.room() == ida.room() && Stay.all().size() == 1));
        HotelTests.checkOut(() -> olga);
        after(1, () -> olga.leaveGame());
        HotelTests.checkOut(() -> ida);
        after(2, () -> {
            check("both lie in the pocket in the morning", ida.count(HotelItems.CARD) == 1 && ida.count(HotelItems.BOOKLET) == 1);
            check("no door stands in the dream of a guest", !Hotel.doorStands(server, d(ida)));
            sleep(ida);
        });
        until("without the card under the pillow", 300, () -> SleepManager.isDreaming(ida.p));
        after(3, () -> check("one sleeps as one always did", DreamWorld.isDreamWorld(ida.p.getWorld()) && Hotel.entry(ida.p.getUuid()) == null));
        after(1, () -> SleepManager.wake(ida.p, SleepManager.Wake.SELF, 0.0F, null));

        // ------------------------------------------------------------------------------------------------ put out
        after(3, () -> {
            ida.p.getInventory().clear();
            ida.p.getInventory().insertStack(vial(20));
        });
        checkIn(() -> ida, "Ida");
        after(2, () -> {
            check("the deposit is taken", record(ida).deposit() == 8);
            List<ItemStack> store = new ArrayList<>(record(ida).store());
            store.set(3, Found.keep(new ItemStack(Items.GOLDEN_CARROT, 12)));
            record(ida).setStore(store);
            record(ida).setForBed(List.of(Found.keep(new ItemStack(Items.BREAD, 3))));
            put(ida, "bedroom_small");
        });
        until("in a room", 60, () -> ida.room() != null && ida.room().lane != null && ida.room().number == 2);
        after(2, () -> {
            ida.p.getInventory().insertStack(Found.mark(new ItemStack(Items.DIAMOND, 4), ida.lodger().stay));
            ida.p.damage(ida.p.getDamageSources().magic(), 500.0F);
        });
        until("to die there is to wake", 60, () -> !SleepManager.isAsleep(ida.p));
        after(3, () -> {
            check("alive", ida.p.isAlive() && ida.p.getHealth() > 0.0F);
            check("without the finds of the night and without the deposit", ida.count(Items.DIAMOND) == 0 && dreams(ida) == 12);
            check("the bill of the night is in the dream book, with how many things are lost, and nothing is said of it", billed(ida, "evicted_deposit", 0, 4));
            check("but the parcel lies by the bed, and what is in the cloakroom is there", ida.count(Items.BREAD) == 3 && record(ida).store().get(3).isOf(Items.GOLDEN_CARROT));
            check("the card comes back all the same", ida.count(HotelItems.CARD) == 1);
        });

        // ---- struck awake
        checkIn(() -> ida, "Ida, once more,");
        after(2, () -> put(ida, "bedroom_small"));
        until("in a room again", 60, () -> ida.room() != null && ida.room().lane != null && ida.room().number == 2);
        after(2, () -> {
            ida.p.getInventory().insertStack(Found.mark(new ItemStack(Items.DIAMOND, 4), ida.lodger().stay));
            Hotel.tryWake(ida.p);
            check("to wake in a room one is asked first whether one means it", SleepManager.isAsleep(ida.p));
        });
        after(100, () -> {
            Hotel.tryWake(ida.p);
            check("and asked again if one has thought about it too long", SleepManager.isAsleep(ida.p));
            Hotel.tryWake(ida.p);
        });
        after(3, () -> check("twice in a row is meant: one is awake, and without the finds", !SleepManager.isAsleep(ida.p) && ida.count(Items.DIAMOND) == 0 && dreams(ida) == 4));

        // ---- out of the game
        after(1, () -> ida.p.getInventory().insertStack(vial(20)));
        checkIn(() -> ida, "Ida, a third time,");
        after(2, () -> {
            put(ida, "bedroom_small");
        });
        until("and in a room", 60, () -> ida.room() != null && ida.room().lane != null && ida.room().number == 2);
        after(2, () -> {
            was = dreams(ida);
            stay = ida.lodger().stay;
            ItemStack safe = Found.mark(new ItemStack(Items.DIAMOND, 4), stay);
            ida.p.getInventory().insertStack(safe);
            Found.landed(ida.p.getInventory());
            ida.p.getInventory().insertStack(Found.mark(new ItemStack(Items.LAPIS_LAZULI, 9), stay));
            ida.leaveGame();
        });
        after(3, () -> {
            check("a stay nobody is in is over", Stay.byId(stay.id) == null);
            ida = HotelBot.join(server, "Ida");
            bed(ida, true, new BlockPos(-30, Y, 44));
        });
        after(20, () -> {
            check("who leaves the game wakes as by dawn: with what was past a landing, and not with the rest", !SleepManager.isAsleep(ida.p) && ida.count(Items.DIAMOND) == 4 && ida.count(Items.LAPIS_LAZULI) == 0);
            check("the deposit is back and the card too", ida.count(HotelItems.CARD) == 1 && dreams(ida) > was);
            check("and the hotel knows its guest", record(ida).known());
        });
        after(1, () -> check("back in the game, one finds in the dream book how the night ended, how many things were kept and how many lost", billed(ida, "dawn", 4, 9)));

        // ------------------------------------------------------------------------------------------------ two of them
        after(2, () -> {
            karl = guest("Karl", true);
            bed(karl, true, new BlockPos(-25, Y, 44));
            karl.p.getInventory().insertStack(vial(20));
            karl.p.getInventory().insertStack(new ItemStack(HotelItems.CARD));
            Hotel.COMPANY = 2;
        });
        checkIn(() -> ida, "Ida, with company,");
        checkIn(() -> karl, "Karl");
        after(3, () -> {
            stay = ida.lodger().stay;
            check("whose beds stand near one another stay together", karl.lodger() != null && karl.lodger().stay == stay && stay.lodgers.size() == 2 && karl.room() == ida.room());
            Folds.to(karl.p, Vec3d.ofBottomCenter(put(ida, "bedroom_small").entrance()), 0.0F);
            karl.lodger().room = null;
            karl.lodger().number = 1;
        });
        until("both are in one room", 80, () -> ida.room() != null && ida.room() == karl.room() && ida.room().lane != null);
        after(2, () -> ida.onUntil("Ida goes on", 1500, () -> ida.room() != null && ida.lodger().number == 3));
        HotelTests.done(() -> ida, "one goes on ahead", 1600);
        after(2, () -> {
            check("the door stands open for the other", karl.room().exit.open && karl.lodger().number == 2);
            check("and the room behind her is not taken away while he is in it", !karl.room().closed());
            karl.onUntil("Karl goes after her", 1500, () -> karl.lodger().number == 3);
        });
        HotelTests.done(() -> karl, "he comes after", 1600);
        after(2, () -> {
            check("and they are together again", karl.room() == ida.room());
            karl.p.damage(karl.p.getDamageSources().magic(), 500.0F);
        });
        until("one of them is put out", 60, () -> !SleepManager.isAsleep(karl.p));
        after(2, () -> {
            check("the other sleeps on", SleepManager.isDreaming(ida.p) && ida.lodger() != null && stay.lodgers.size() == 1 && stay.evicted.contains(karl.p.getUuid()));
            ida.p.getInventory().insertStack(Found.mark(new ItemStack(HotelItems.TIP, 7), stay));
            HotelScreens.openDesk(ida.p, 0);
            HotelScreens.Desk desk = (HotelScreens.Desk)ida.p.currentScreenHandler;
            check("at the desk one is asked whether to call him back", desk.away.size() == 1 && desk.away.get(0).equals("Karl"));
            desk.onButtonClick(ida.p, HotelScreens.CALL_BACK);
            check("for five tips", Found.tips(ida.p.getInventory()) + record(ida).tips() == 2 && record(karl).recalled() == stay.id);
            karl.p.removeStatusEffect(ModEffects.WEARINESS);
            bed(karl, true, new BlockPos(60, Y, 60));
            sleep(karl);
        });
        until("any bed by a headboard leads back, without card or deposit", 300, () -> karl.lodger() != null && karl.lodger().stay == stay);
        after(2, () -> {
            check("to the others", stay.lodgers.size() == 2 && record(karl).deposit() == 0);
            karl.p.closeHandledScreen();
            HotelBot third = guest("Lena", true);
            bed(third, true, new BlockPos(-25, Y, 50));
            third.p.getInventory().insertStack(vial(20));
            hold(third, new ItemStack(HotelItems.CARD));
            third.use(head(third));
            sleep(third);
            lena = third;
        });
        until("one too many for this company", 300, () -> lena.lodger() != null);
        after(2, () -> check("has a hotel to herself", lena.lodger().stay != stay && Stay.all().size() >= 2));
        HotelTests.checkOut(() -> lena);
        HotelTests.checkOut(() -> karl);

        // ------------------------------------------------------------------------------------------------ a lucid moment, a gentler house, a closed one
        after(2, () -> {
            Hotel.COMPANY = 4;
            lena.leaveGame();
            put(ida, "corridor");
        });
        until("a corridor to stop the cart in", 60, () -> ida.room() != null && ida.room().lane != null && ida.room().number == 2);
        after(2, () -> {
            Vec3d m = Vec3d.ofBottomCenter(ida.room().entrance().add(0, 0, ida.room().plan.sz / 2));
            ida.moveTo(m, 0.0F, 0.0F);
            Staff.send(ida.room(), "cart", false);
        });
        until("the cart comes", 300, () -> cart() != null);
        after(1, () -> {
            // (as the chapter of false awakenings tells everybody of it)
            com.windykindy49.dreamrift.waking.LucidCallback.EVENT.invoker().begins(ida.p, 100, new com.windykindy49.dreamrift.waking.Lucid.Signs());
            there = cart().getPos();
        });
        after(60, () -> check("in a lucid moment it stands where it is", cart() != null && cart().getPos().squaredDistanceTo(there) < 0.01 && ida.lodger().heldBy == null));
        until("and after it rolls on", 120, () -> cart() == null || cart().getPos().squaredDistanceTo(there) > 1.0);
        after(120, () -> {
            put(ida, "two_doors");
        });
        until("two doors with one number", 60, () -> ida.room() != null && ida.room().plan.kind.equals("two_doors"));
        after(3, () -> {
            RoomDoor liar = ida.room().doors.stream().filter(x -> x.role == RoomDoor.Role.LIAR).findFirst().orElse(null);
            check("one of them lies", liar != null && liar.number.equals(ida.room().exit.number));
            Hotel.onLucidMoment(ida.p, 100);
            check("in a lucid moment it has no number to lie with", liar != null && liar.number.isEmpty() && !ida.room().exit.number.isEmpty());
            ida.lodger().tremble = 0.0F;
            Tremble.fright(ida.lodger(), 20.0F);
            before = ida.lodger().tremble;
            Rules.hotelGentle = true;
            ida.lodger().tremble = 0.0F;
            Tremble.fright(ida.lodger(), 20.0F);
            check("a gentle house frightens half as much", Math.abs(before - 20.0F) < 0.01F && Math.abs(ida.lodger().tremble - 10.0F) < 0.01F);
            Rules.hotelGentle = false;
            ida.p.equipStack(net.minecraft.entity.EquipmentSlot.CHEST, new ItemStack(HotelItems.ROBE));
            ida.lodger().tremble = 0.0F;
            Tremble.fright(ida.lodger(), 20.0F);
            check("and in the robe one is a quarter braver", Math.abs(ida.lodger().tremble - 15.0F) < 0.01F);
            ida.lodger().tremble = 60.0F;
        });
        after(15, () -> check("much of it is felt", ida.p.hasStatusEffect(HotelEffects.TREMBLE) && ida.p.getStatusEffect(HotelEffects.TREMBLE).getAmplifier() == 1));
        after(1, () -> {
            Tremble.soothe(ida.p, Tremble.TEA);
            check("a cup of tea takes off thirty of a hundred", ida.lodger().tremble < 31.0F);
        });
        HotelTests.checkOut(() -> ida);
        after(2, () -> {
            check("the tremble stays in the hotel", !ida.p.hasStatusEffect(HotelEffects.TREMBLE));
            Rules.hotel = false;
            ida.p.getInventory().insertStack(vial(20));
            home(ida);
            hold(ida, new ItemStack(HotelItems.CARD));
            was = dreams(ida);
            ida.use(head(ida));
            check("in a world without the hotel the card is a piece of paper", !record(ida).pillowed() && dreams(ida) == was);
            check("and no door stands in anybody's dream", !Hotel.doorStands(server, d(karl)));
            Rules.hotel = true;
        });

        // ------------------------------------------------------------------------------------------------ the bronze card in another dream
        after(2, () -> {
            ida.p.getInventory().clear();
            record(ida).setCard(GuestCards.BRONZE);
            record(ida).setServed(-1L);
            hold(ida, Things.GuestCard.of(1));
            check("awake the guest card does nothing", !GuestCards.show(ida.p));
            sleep(ida);
        });
        until("in a dream of her own", 300, () -> SleepManager.isDreaming(ida.p) && DreamWorld.isDreamWorld(ida.p.getWorld()));
        after(3, () -> {
            check("the guest card has come along", ida.count(HotelItems.GUEST_CARD) == 1);
            ItemStack card = new ItemStack(HotelItems.CARD);
            check("a visiting card goes under no pillow in a dream", !Hotel.underPillow(ida.p, ida.p.getBlockPos(), card) && !card.isEmpty() && !record(ida).pillowed() && ida.told("pillow_asleep") != null);
            check("shown there, it opens the cloakroom", GuestCards.show(ida.p) && ida.p.currentScreenHandler instanceof HotelScreens.Call);
            seen = -1;
            for (int i = 0; i < record(ida).store().size(); i++) {
                if (record(ida).store().get(i).isOf(Items.GOLDEN_CARROT)) {
                    seen = i;
                }
            }
            check("what was left there is there", seen >= 0);
            ida.p.closeHandledScreen();
            GuestCards.bring(ida.p, seen);
            check("and is on its way", record(ida).store().get(seen).isEmpty() && !ida.p.getServerWorld().getEntitiesByType(HotelEntities.BELLHOP, e -> e.state() == BellhopEntity.SERVES).isEmpty());
        });
        until("the bellhop lays it at her feet", 400, () -> {
            ida.gather();
            return ida.count(Items.GOLDEN_CARROT) == 12;
        });
        until("bows and is gone", 100, () -> ida.p.getServerWorld().getEntitiesByType(HotelEntities.BELLHOP, e -> true).isEmpty());
        after(1, () -> check("once a night", !GuestCards.show(ida.p)));
        after(1, () -> SleepManager.wake(ida.p, SleepManager.Wake.SELF, 0.0F, null));
        after(3, () -> check("what was brought comes home", ida.count(Items.GOLDEN_CARROT) == 12));

        // ------------------------------------------------------------------------------------------------ out of the hotel into a morning that is none
        after(2, () -> {
            ida.p.getInventory().clear();
            ida.p.getInventory().insertStack(vial(20));
            hold(ida, new ItemStack(HotelItems.CARD));
            coin(ida, "UNDER");
        });
        checkIn(() -> ida, "Ida, with a coin beside the card,");
        until("another house is made ready for her", 2400, () -> ready(ida));
        after(1, () -> {
            stay = ida.lodger().stay;
            ida.p.getInventory().insertStack(Found.mark(new ItemStack(Items.DIAMOND, 4), stay));
            Found.landed(ida.p.getInventory());
            Hotel.checkOut(ida.p);
            check("she comes to in a morning that is none", SleepManager.isAsleep(ida.p) && ida.p.getWorld().getRegistryKey().getValue().getPath().equals("waking"));
            check("and has left the hotel: the bill is made out", billed(ida, "checked_out", 4, 0) && record(ida).deposit() == 0 && Stay.lodger(ida.p) == null);
        });
        after(20, () -> {
            check("the hotel has nothing more to do with her", Stay.byId(stay.id) == null && !ida.p.hasStatusEffect(HotelEffects.TREMBLE));
            BlockPos bed = BlockPos.streamOutwards(ida.p.getBlockPos(), 6, 3, 6).filter(b -> ida.p.getWorld().getBlockState(b).getBlock() instanceof net.minecraft.block.BedBlock).map(BlockPos::toImmutable).findFirst().orElse(null);
            ItemStack card = new ItemStack(HotelItems.CARD);
            ida.p.getInventory().insertStack(vial(20));
            check("a card laid under a pillow there is gone from the hand as ever, and the hotel knows nothing of it", bed != null && Hotel.underPillow(ida.p, bed, card) && card.isEmpty() && !record(ida).pillowed() && record(ida).deposit() == 0);
            SleepManager.wake(ida.p, SleepManager.Wake.SELF, 0.0F, null);
        });
        after(3, () -> {
            check("awake in earnest she has what she carried out of it, the deposit and the card", !SleepManager.isAsleep(ida.p) && ida.count(Items.DIAMOND) == 4 && ida.count(HotelItems.CARD) == 1 && dreams(ida) == 20);
            check("and is not sent away once more", billed(ida, "checked_out", 4, 0));
            coin(ida, "NONE");
        });

        // ------------------------------------------------------------------------------------------------ a lost card
        after(1, () -> {
            ida.p.getInventory().clear();
            record(ida).setCardSeen(ow.getTime() - Hotel.NEW_CARD - 5);
        });
        after(220, () -> {
            check("a guest without a card finds a new one after a day", ida.count(HotelItems.CARD) == 1);
            Scares.CHANCE = chance;
            Dreamrift.LOG.info("SELFTEST note: ends of nights: done");
        });
        after(1, () -> {
            ida.leaveGame();
            karl.leaveGame();
        });
        until("all houses are taken down", 2400, () -> HotelState.of(server).dirty.isEmpty());
        HotelTest1.gone("and nothing is left of any", 0, 1);
    }

    /** Puts the coin of the chapter of false awakenings somewhere: under the pillow, or nowhere. */
    private static void coin(HotelBot b, String where) {
        try {
            Class<?> data = Class.forName("com.windykindy49.dreamrift.waking.WakingData");
            java.lang.reflect.Method lay = data.getDeclaredMethod("coin", Dreamer.class, int.class, BlockPos.class, String.class);
            java.lang.reflect.Field place = data.getDeclaredField(where);
            lay.setAccessible(true);
            place.setAccessible(true);
            if (d(b).count(com.windykindy49.dreamrift.item.MidnightItems.WINS) < 1) {
                d(b).bump(com.windykindy49.dreamrift.item.MidnightItems.WINS, 1);
            }
            boolean under = where.equals("UNDER");
            lay.invoke(null, d(b), place.getInt(null), under ? head(b) : null, under ? "minecraft:overworld" : null);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    /** Whether a false morning only waits for somebody to wake. */
    private static boolean ready(HotelBot b) {
        try {
            com.windykindy49.dreamrift.waking.Morning m = com.windykindy49.dreamrift.waking.Morning.of(b.p.getUuid());
            java.lang.reflect.Field state = com.windykindy49.dreamrift.waking.Morning.class.getDeclaredField("state");
            state.setAccessible(true);
            return m != null && state.getInt(m) == 1;
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    private static HotelBot lena;

    private static CartEntity cart() {
        return ida.room() == null ? null : HotelTests.hotel().getEntitiesByType(HotelEntities.CART, e -> e.isAlive()).stream().findFirst().orElse(null);
    }
}
