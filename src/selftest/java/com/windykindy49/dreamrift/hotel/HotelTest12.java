package com.windykindy49.dreamrift.hotel;

import static com.windykindy49.dreamrift.DevSelfTest.Y;
import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.ow;
import static com.windykindy49.dreamrift.DevSelfTest.until;
import static com.windykindy49.dreamrift.hotel.HotelTests.checkIn;
import static com.windykindy49.dreamrift.hotel.HotelTests.d;
import static com.windykindy49.dreamrift.hotel.HotelTests.foot;
import static com.windykindy49.dreamrift.hotel.HotelTests.guest;
import static com.windykindy49.dreamrift.hotel.HotelTests.hold;
import static com.windykindy49.dreamrift.hotel.HotelTests.record;
import static com.windykindy49.dreamrift.hotel.HotelTests.server;

import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.hotel.block.Fittings;
import com.windykindy49.dreamrift.hotel.block.Furniture;
import com.windykindy49.dreamrift.hotel.block.ThroughDoor;
import com.windykindy49.dreamrift.hotel.block.Upper;
import com.windykindy49.dreamrift.hotel.waking.Lifts;
import com.windykindy49.dreamrift.hotel.waking.Pairs;
import com.windykindy49.dreamrift.hotel.waking.Phones;
import io.netty.buffer.Unpooled;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CropBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.loot.LootTable;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** What comes home from floors 21 to 60, in the waking world: doors that lead to each other, lifts and telephones, the can and the livery; and what the better cards are good for. */
final class HotelTest12 {
    private static final BlockPos O = new BlockPos(60, Y, -40);
    private static HotelBot tilda, urs;
    private static BlockPos one, two;
    private static SheepEntity sheep;
    private static int at;
    private static boolean own;

    private HotelTest12() {
    }

    private static void set(BlockPos p, BlockState s) {
        ow.setBlockState(p, s, Block.NOTIFY_ALL);
    }

    /** A clean stone floor with nothing on it. */
    private static void clean(int up) {
        for (int cx = O.getX() - 24 >> 4; cx <= O.getX() + 24 >> 4; cx++) {
            for (int cz = O.getZ() - 12 >> 4; cz <= O.getZ() + 12 >> 4; cz++) {
                ow.getChunk(cx, cz);
            }
        }
        for (BlockPos p : BlockPos.iterate(O.add(-20, -1, -8), O.add(20, up, 8))) {
            ow.setBlockState(p, p.getY() < O.getY() ? Blocks.STONE.getDefaultState() : Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
        }
        for (Entity e : ow.getEntitiesByClass(Entity.class, new Box(O).expand(24.0, 40.0, 14.0), e -> !(e instanceof net.minecraft.entity.player.PlayerEntity))) {
            e.discard();
        }
        for (HotelBot b : new HotelBot[]{tilda, urs}) {
            b.p.stopRiding();
            b.p.setSneaking(false);
            b.p.getInventory().clear();
            b.p.clearStatusEffects();
            b.p.setHealth(20.0F);
        }
        tilda.moveTo(Vec3d.ofBottomCenter(O), 0.0F, 0.0F);
        urs.moveTo(Vec3d.ofBottomCenter(O.add(0, 0, 4)), 0.0F, 0.0F);
    }

    /** Sets a door down as a hand does, on the floor before one, seen from the south. */
    private static void hang(BlockPos p) {
        tilda.moveTo(Vec3d.ofBottomCenter(p.add(0, 0, 2)), 180.0F, 30.0F);
        tilda.p.interactionManager.interactBlock(tilda.p, ow, tilda.p.getMainHandStack(), Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofBottomCenter(p), Direction.UP, p.down(), false));
    }

    private static ThroughDoor.Leaf leaf(BlockPos p) {
        return ow.getBlockEntity(p) instanceof ThroughDoor.Leaf l ? l : null;
    }

    private static void say(HotelBot b, Identifier what, java.util.function.Consumer<PacketByteBuf> words) {
        PacketByteBuf all = new PacketByteBuf(Unpooled.buffer());
        words.accept(all);
        b.p.networkHandler.onCustomPayload(new CustomPayloadC2SPacket(what, all));
    }

    private static void number(BlockPos p, String n) {
        hold(tilda, new ItemStack(HotelItems.DIGIT, 8));
        tilda.moveTo(Vec3d.ofBottomCenter(p.south(2)), 180.0F, 0.0F);
        say(tilda, HotelNet.NUMBER_SET, b -> {
            b.writeBlockPos(p);
            b.writeString(n);
        });
    }

    private static boolean rings(BlockPos p) {
        return ow.getBlockState(p).isOf(HotelBlocks.PHONE) && ow.getBlockState(p).get(Fittings.Phone.RINGS);
    }

    /** Three by three, walls, a panel to the west, doors to the south. */
    private static BlockPos cabin(BlockPos floor) {
        for (BlockPos p : BlockPos.iterate(floor.add(-2, -1, -2), floor.add(2, 3, 2))) {
            boolean wall = Math.abs(p.getX() - floor.getX()) == 2 || Math.abs(p.getZ() - floor.getZ()) == 2 || p.getY() < floor.getY() || p.getY() == floor.getY() + 3;
            set(p.toImmutable(), wall ? Blocks.STONE_BRICKS.getDefaultState() : Blocks.AIR.getDefaultState());
        }
        BlockState d = HotelBlocks.LIFT_DOOR.getDefaultState().with(Furniture.FACING, Direction.SOUTH);
        ow.setBlockState(floor.add(0, 0, 2), d, Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
        ow.setBlockState(floor.add(0, 1, 2), d.with(Furniture.HALF, net.minecraft.block.enums.DoubleBlockHalf.UPPER), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
        BlockPos panel = floor.add(-1, 1, 0);
        set(panel, HotelBlocks.LIFT_PANEL.getDefaultState().with(Furniture.FACING, Direction.EAST));
        set(floor.add(0, 2, 3), HotelBlocks.LIFT_DIAL.getDefaultState().with(Furniture.FACING, Direction.SOUTH));
        return panel;
    }

    private static boolean open(BlockPos floor) {
        return ow.getBlockState(floor.add(0, 0, 2)).get(Furniture.OPEN) && ow.getBlockState(floor.add(0, 1, 2)).get(Furniture.OPEN);
    }

    private static int now() {
        return server.getTicks();
    }

    private static boolean visitor() {
        ItemStack s = HotelTest1.find(tilda, HotelItems.GUEST_CARD);
        return s.hasNbt() && s.getNbt().contains("Visitor");
    }

    static void script() {
        after(2, () -> {
            tilda = guest("Tilda", true);
            urs = guest("Urs", true);
            DevSelfTest.day();
            clean(20);
        });

        // ------------------------------------------------------------------------------------------------ a thing in the pocket and the book
        after(2, () -> {
            check("nobody has told Tilda of a sign for a door", !Sonnik.knows(d(tilda), "hotel_sign") && !Sonnik.knows(d(tilda), "hotel_through_door"));
            tilda.p.getInventory().insertStack(new ItemStack(HotelItems.SIGN));
            tilda.p.getInventory().insertStack(Things.PairedDoor.both());
            tilda.p.getInventory().insertStack(new ItemStack(HotelItems.PLAN_LIFT));
            tilda.p.getInventory().insertStack(new ItemStack(HotelItems.LIVERY_CAP));
        });
        after(60, () -> check("whoever has one in the pocket has the chapter about it", Set.of("hotel_sign", "hotel_through_door", "hotel_plan_lift", "hotel_livery").stream().allMatch(e -> Sonnik.knows(d(tilda), e))));

        // ------------------------------------------------------------------------------------------------ two doors with one room behind them
        after(2, () -> {
            clean(6);
            one = O.add(-14, 0, 0);
            two = O.add(14, 0, 2);
            ItemStack both = Things.PairedDoor.both();
            check("they come in twos", both.getCount() == 2);
            hold(tilda, both);
            hang(one);
            check("one hangs, and leads nowhere", leaf(one) != null && !leaf(one).linked && tilda.p.getMainHandStack().getCount() == 1);
            hang(two);
            check("both hang, and have found each other", leaf(two) != null && leaf(two).linked && leaf(one).linked && leaf(one).pair.equals(leaf(two).pair) && tilda.p.getMainHandStack().isEmpty());
            tilda.moveTo(Vec3d.ofBottomCenter(one.south(2)), 180.0F, 0.0F);
            tilda.use(one);
        });
        after(3, () -> {
            check("one is opened, and the other opens", ow.getBlockState(one).get(DoorBlock.OPEN) && ow.getBlockState(two).get(DoorBlock.OPEN) && ow.getBlockState(two.up()).get(DoorBlock.OPEN));
            tilda.then("through the door", 60, () -> {
                if (tilda.p.squaredDistanceTo(Vec3d.ofBottomCenter(two)) < 25.0) {
                    return true;
                }
                tilda.stride(tilda.p.getPos().add(0.0, 0.0, -0.15));
                return false;
            });
        });
        HotelTests.done(() -> tilda, "in by the one", 80);
        after(1, () -> {
            check("out by the other, a step beyond its threshold (" + tilda.p.getPos().subtract(Vec3d.ofBottomCenter(two)) + ")", tilda.p.getPos().distanceTo(Vec3d.ofBottomCenter(two)) < 1.0 && Math.abs(tilda.p.getY() - Y) < 0.1);
            // an animal and a thing that is thrown
            sheep = EntityType.SHEEP.create(ow);
            sheep.setAiDisabled(true);
            sheep.refreshPositionAndAngles(one.getX() + 0.5, Y, one.getZ() + 1.5, 180.0F, 0.0F);
            ow.spawnEntity(sheep);
            ItemEntity e = new ItemEntity(ow, one.getX() + 0.5, Y + 0.6, one.getZ() + 1.4, new ItemStack(Items.APPLE), 0.0, 0.05, -0.30);
            ow.spawnEntity(e);
        });
        after(3, () -> sheep.setPosition(one.getX() + 0.5, Y, one.getZ() + 0.6));
        after(1, () -> sheep.setPosition(one.getX() + 0.5, Y, one.getZ() + 0.2));
        after(20, () -> {
            check("so does a sheep", sheep.squaredDistanceTo(Vec3d.ofBottomCenter(two)) < 9.0);
            check("and an apple that is thrown", ow.getEntitiesByClass(ItemEntity.class, new Box(two).expand(6.0), e -> e.getStack().isOf(Items.APPLE)).size() == 1);
            ow.breakBlock(two, true);
        });
        after(2, () -> {
            List<ItemEntity> l = ow.getEntitiesByClass(ItemEntity.class, new Box(two).expand(6.0), e -> e.getStack().isOf(HotelBlocks.THROUGH_DOOR.asItem()));
            check("taken down, it still knows its other half, which leads nowhere now", l.size() == 1 && l.get(0).getStack().hasNbt() && l.get(0).getStack().getNbt().containsUuid("Pair") && !leaf(one).linked);
            hold(tilda, l.get(0).getStack().copy());
            l.get(0).discard();
            hang(O.add(6, 0, -4));
            check("hung elsewhere, they find each other again", leaf(O.add(6, 0, -4)) != null && leaf(O.add(6, 0, -4)).linked && leaf(one).linked);
            int far = Pairs.FAR;
            Pairs.FAR = 10;
            check("but not too far apart", Pairs.of(ow).other(leaf(one).pair, one) == null);
            Pairs.FAR = far;
        });

        // ------------------------------------------------------------------------------------------------ a lift
        after(2, () -> {
            clean(20);
            one = O;
            two = O.up(8);
            BlockPos a = cabin(one);
            check("one cabin is no lift", Lifts.cabin(ow, a) != null && Lifts.cabin(ow, a).cells().size() == 9 && Lifts.shaft(ow, a).size() == 1);
            tilda.heard.remove("hotel_floors");
            tilda.moveTo(Vec3d.ofBottomCenter(one), 90.0F, 0.0F);
            Lifts.ask(tilda.p, a);
            check("and does not go", tilda.word("hotel_floors") == null && tilda.told("lift_still") != null);
            BlockPos b = cabin(two);
            set(two.add(1, 1, 0), HotelBlocks.PLATE.getDefaultState().with(Fittings.Plate.FACING, Direction.WEST));
            ((Fittings.Numbered)ow.getBlockEntity(two.add(1, 1, 0))).set("77");
            check("two are", Lifts.shaft(ow, a).size() == 2 && Lifts.shaft(ow, b).size() == 2);
            Lifts.ask(tilda.p, a);
            PacketByteBuf w = tilda.word("hotel_floors");
            check("it asks which floor, by the numbers on their plates", w != null && w.readBlockPos().equals(a) && w.readList(PacketByteBuf::readString).equals(List.of("1", "77")) && w.readVarInt() == 0);
            sheep = EntityType.SHEEP.create(ow);
            sheep.setAiDisabled(true);
            sheep.refreshPositionAndAngles(one.getX() + 1.3, one.getY(), one.getZ() + 1.0, 0.0F, 0.0F);
            ow.spawnEntity(sheep);
            say(tilda, HotelNet.RIDE, x -> {
                x.writeBlockPos(a);
                x.writeVarInt(1);
            });
            at = now();
        });
        until("it goes up", 200, () -> Math.abs(tilda.p.getY() - two.getY()) < 0.1);
        after(2, () -> {
            check("in a second or three, and opens there", now() - at > 30 && now() - at < 120 && open(two) && !open(one));
            check("whoever was in it is in it still, at the same spot of its floor", Math.abs(tilda.p.getX() - one.getX() - 0.5) < 0.1 && Math.abs(tilda.p.getZ() - one.getZ() - 0.5) < 0.1 && Math.abs(sheep.getY() - two.getY()) < 0.2);
            check("the hand over the doors has gone round", ow.getBlockEntity(one.add(0, 2, 3)) instanceof Fittings.Face f && f.data.length == 1 && f.data[0] == 1000);
            // from without, below
            urs.moveTo(Vec3d.ofBottomCenter(one.add(0, 0, 4)), 180.0F, 0.0F);
            hold(urs, ItemStack.EMPTY);
            urs.use(one.add(0, 1, 2));
        });
        until("somebody lays a hand on the shut doors below, and it comes", 200, () -> open(one));
        after(1, () -> check("with whoever is in it", Math.abs(tilda.p.getY() - one.getY()) < 0.1 && !open(two)));

        // ------------------------------------------------------------------------------------------------ telephones
        after(2, () -> {
            clean(20);
            one = O.add(-8, 0, 0);
            two = O.add(8, 0, 0);
            for (BlockPos p : new BlockPos[]{one, two, O}) {
                set(p, HotelBlocks.PHONE.getDefaultState().with(Furniture.FACING, Direction.SOUTH));
            }
            hold(tilda, ItemStack.EMPTY);
            tilda.moveTo(Vec3d.ofBottomCenter(one.south()), 180.0F, 0.0F);
            tilda.use(one);
            check("a set without a number is good for nothing", tilda.told("phone_no_number") != null && tilda.word("hotel_whom") == null);
            number(one, "12");
            check("eight digits, two of them on the set", tilda.count(HotelItems.DIGIT) == 6);
            number(two, "12");
            check("no two sets have the same number", tilda.told("phone_taken") != null && ow.getBlockEntity(two) instanceof Fittings.Numbered n && n.number.isEmpty());
            number(two, "34");
            number(O, "5");
            hold(tilda, ItemStack.EMPTY);
            tilda.moveTo(Vec3d.ofBottomCenter(one.south()), 180.0F, 0.0F);
            tilda.use(one);
            check("the handset is off its hook: whom does one want?", tilda.word("hotel_whom") != null && tilda.word("hotel_whom").readBlockPos().equals(one));
            say(tilda, HotelNet.DIAL, b -> {
                b.writeBlockPos(one);
                b.writeString("99");
            });
            check("a number nobody has rings nowhere", !Phones.busy(ow, one));
            say(tilda, HotelNet.DIAL, b -> {
                b.writeBlockPos(one);
                b.writeString("34");
            });
        });
        until("the other set rings", 40, () -> rings(two));
        after(1, () -> {
            check("and gives a signal while it does", ow.isReceivingRedstonePower(two.down()) || ow.getEmittedRedstonePower(two, Direction.UP) > 0);
            urs.moveTo(Vec3d.ofBottomCenter(O.south()), 180.0F, 0.0F);
            urs.p.getInventory().clear();
            say(urs, HotelNet.DIAL, b -> {
                b.writeBlockPos(O);
                b.writeString("12");
            });
            check("a third who rings either of them finds it engaged", !Phones.busy(ow, O));
            hold(urs, ItemStack.EMPTY);
            urs.moveTo(Vec3d.ofBottomCenter(two.south()), 180.0F, 0.0F);
            urs.use(two);
            check("picked up, it is still", !rings(two) && Phones.busy(ow, one) && Phones.busy(ow, two));
            tilda.told.clear();
            urs.told.clear();
            check("what is said goes down the line", Phones.said(tilda.p, "is anybody there?"));
        });
        after(1, () -> {
            check("to the two of them", tilda.told("phone_line") != null && urs.told("phone_line") != null && urs.told("phone_line").equals(List.of("12", "Tilda", "is anybody there?")));
            urs.moveTo(Vec3d.ofBottomCenter(two.south(7)), 180.0F, 0.0F);
        });
        after(3, () -> {
            check("farther than the cord reaches the call is over", !Phones.busy(ow, one) && !Phones.busy(ow, two) && !Phones.said(tilda.p, "hello?"));
            tilda.moveTo(Vec3d.ofBottomCenter(one.south()), 180.0F, 0.0F);
            say(tilda, HotelNet.DIAL, b -> {
                b.writeBlockPos(one);
                b.writeString("34");
            });
            at = now();
        });
        until("nobody answers", Phones.RINGS + 40, () -> !Phones.busy(ow, one));
        after(1, () -> {
            check("after twenty seconds it gives up", Math.abs(now() - at - Phones.RINGS) < 10 && !rings(two));
            ow.breakBlock(two, false);
            say(tilda, HotelNet.DIAL, b -> {
                b.writeBlockPos(one);
                b.writeString("34");
            });
            check("a set that is gone has no number any more", !Phones.busy(ow, one));
        });

        // ------------------------------------------------------------------------------------------------ a sheet, a can, ivy
        after(2, () -> {
            clean(6);
            for (int y = 0; y < 3; y++) {
                set(O.add(3, y, 0), HotelBlocks.SHEET.getDefaultState().with(Furniture.FACING, Direction.EAST));
            }
            set(O.add(3, 0, 0), ((Upper.Sheet)HotelBlocks.SHEET).connected(ow.getBlockState(O.add(3, 0, 0)), ow, O.add(3, 0, 0)));
            tilda.moveTo(Vec3d.ofBottomCenter(O.add(3, 0, 0)), -90.0F, 0.0F);
            check("a sheet gives way at home too, all of it", BlockPos.stream(O.add(3, 0, 0), O.add(3, 2, 0)).allMatch(p -> ow.getBlockState(p).get(Upper.Sheet.PARTED)));
            tilda.moveTo(Vec3d.ofBottomCenter(O), 0.0F, 0.0F);
            for (BlockPos p : BlockPos.iterate(O.add(-1, -1, 2), O.add(1, -1, 4))) {
                ow.setBlockState(p, Blocks.FARMLAND.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                ow.setBlockState(p.up(), Blocks.WHEAT.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            }
            ow.setBlockState(O.add(-3, -1, 0), Blocks.WATER.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            hold(tilda, new ItemStack(HotelItems.CAN));
            tilda.moveTo(Vec3d.ofBottomCenter(O.add(-2, 0, 0)), 90.0F, 60.0F);
            tilda.look(Vec3d.ofCenter(O.add(-3, -1, 0)).add(0.0, 0.3, 0.0));
            tilda.p.interactionManager.interactItem(tilda.p, ow, tilda.p.getMainHandStack(), Hand.MAIN_HAND);
            check("the can takes water for three", Things.Can.water(tilda.p.getMainHandStack()) == Things.Can.HOLDS);
            tilda.moveTo(Vec3d.ofBottomCenter(O.add(0, 0, 1)), 0.0F, 45.0F);
            tilda.p.interactionManager.interactBlock(tilda.p, ow, tilda.p.getMainHandStack(), Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofBottomCenter(O.add(0, 0, 3)), Direction.UP, O.add(0, -1, 3), false));
            check("poured out over a bed, it wets nine blocks of it", BlockPos.stream(O.add(-1, -1, 2), O.add(1, -1, 4)).allMatch(p -> ow.getBlockState(p).get(FarmlandBlock.MOISTURE) == 7) && Things.Can.water(tilda.p.getMainHandStack()) == 2);
            tilda.p.getMainHandStack().getOrCreateNbt().putInt("Water", 200);
        });
        until("and what stands there gets on", 1200, () -> {
            tilda.p.getItemCooldownManager().remove(HotelItems.CAN);
            tilda.p.interactionManager.interactBlock(tilda.p, ow, tilda.p.getMainHandStack(), Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofBottomCenter(O.add(0, 0, 3)), Direction.UP, O.add(0, -1, 3), false));
            return BlockPos.stream(O.add(-1, 0, 2), O.add(1, 0, 4)).anyMatch(p -> ow.getBlockState(p).isOf(Blocks.WHEAT) && ow.getBlockState(p).get(CropBlock.AGE) > 1);
        });
        after(1, () -> {
            set(O.add(0, 1, -3), Blocks.STONE.getDefaultState());
            set(O.add(0, 1, -2), HotelBlocks.IVY.getDefaultState().with(Furniture.FACING, Direction.SOUTH));
            hold(tilda, new ItemStack(Items.BONE_MEAL, 2));
            tilda.moveTo(Vec3d.ofBottomCenter(O), 180.0F, 0.0F);
            tilda.use(O.add(0, 1, -2));
            check("bone meal brings out the flowers of ivy", ow.getBlockState(O.add(0, 1, -2)).get(Upper.Ivy.BLOOM));
            hold(tilda, new ItemStack(Items.SHEARS));
            tilda.use(O.add(0, 1, -2));
            check("and shears take them off", !ow.getBlockState(O.add(0, 1, -2)).get(Upper.Ivy.BLOOM));
        });

        // ------------------------------------------------------------------------------------------------ what is found up there
        after(1, () -> {
            for (String t : List.of("suitcase_11", "wardrobe_21", "drawer_31", "wardrobe_41", "suitcase_51", "oversleeper", "neighbour")) {
                check("there is a table for what lies in " + t, server.getLootManager().getLootTable(Dreamrift.id("hotel/" + t)) != LootTable.EMPTY);
            }
        });

        // ------------------------------------------------------------------------------------------------ the cap of the Liftman's own, the drawing at the desk, the better cards
        after(1, () -> {
            clean(6);
            record(tilda).reach(30);
            record(tilda).setCard(GuestCards.GOLD);
            record(tilda).meet("liftman");
            HotelTests.home(urs);
        });
        checkIn(() -> tilda, "Tilda");
        after(2, () -> {
            HotelScreens.openDesk(tilda.p, 20);
            check("at the twentieth the Porter has no drawing of a lift", tilda.p.currentScreenHandler instanceof HotelScreens.Desk k && k.offers.stream().noneMatch(o -> o.stack().isOf(HotelItems.PLAN_LIFT)));
            HotelScreens.openDesk(tilda.p, 30);
            check("at the thirtieth he has", tilda.p.currentScreenHandler instanceof HotelScreens.Desk k && k.offers.stream().anyMatch(o -> o.stack().isOf(HotelItems.PLAN_LIFT)));
            tilda.p.closeHandledScreen();
            own = true;
            tilda.p.equipStack(EquipmentSlot.HEAD, new ItemStack(HotelItems.LIVERY_CAP));
            check("without a tip in the pocket", HotelScreens.purse(tilda.p) == 0);
        });
        for (int i = 0; i < 4; i++) {
            final int to = i % 2 == 0 ? 3 : 0;
            after(2, () -> {
                HotelScreens.openLift(tilda.p, tilda.room().number);
                tilda.p.currentScreenHandler.onButtonClick(tilda.p, to);
            });
            until("the lift goes", 400, () -> tilda.lodger().crossing == null && tilda.room() != null && tilda.room().lane == null);
            after(40, () -> own &= tilda.lodger().crossing == null && tilda.room().number == to * 10);
        }
        after(1, () -> check("in the cap one rides where one likes, four times running", own));

        // ---- the Porter keeps an eye on the bed of a golden guest
        after(2, () -> {
            tilda.p.getInventory().insertStack(Things.GuestCard.of(GuestCards.GOLD));
            tilda.told.clear();
            urs.p.teleport(ow, foot(tilda).getX() + 40.5, Y, foot(tilda).getZ() + 0.5, 0.0F, 0.0F);
        });
        after(40, () -> {
            check("nobody is near the bed, and there is nothing on the card", !visitor());
            urs.p.teleport(ow, foot(tilda).getX() + 6.5, Y, foot(tilda).getZ() + 0.5, 0.0F, 0.0F);
        });
        until("somebody comes near it, and the name is on the card", 60, HotelTest12::visitor);
        after(1, () -> {
            check("whose it is", HotelTest1.find(tilda, HotelItems.GUEST_CARD).getNbt().getString("Visitor").contains("Urs"));
            check("and not a word of it is said", tilda.told.isEmpty());
            urs.p.teleport(ow, foot(tilda).getX() + 40.5, Y, foot(tilda).getZ() + 0.5, 0.0F, 0.0F);
        });
        until("gone again, and so is the name", 60, () -> !visitor());

        // ---- and lets a silver guest and better stay a minute longer
        after(2, () -> {
            record(urs).setCard(0);
            HotelTests.home(urs);
        });
        after(1, () -> tilda.lodger().stay.lose((int)tilda.lodger().stay.left() + 4));
        after(40, () -> check("it is dawn, and she is still there", SleepManager.isAsleep(tilda.p) && tilda.lodger() != null && tilda.lodger().stay.left() <= 0));
        after(1, () -> tilda.lodger().stay.lose(Hotel.LATE_CHECKOUT));
        until("but not for ever", 60, () -> !SleepManager.isAsleep(tilda.p));
        after(2, () -> {
            tilda.p.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            DevSelfTest.night();
        });
        checkIn(() -> urs, "Urs");
        after(1, () -> urs.lodger().stay.lose((int)urs.lodger().stay.left() + 4));
        until("a guest without a card is woken at once", 40, () -> !SleepManager.isAsleep(urs.p));
        after(2, () -> {
            tilda.leaveGame();
            urs.leaveGame();
        });
    }
}
