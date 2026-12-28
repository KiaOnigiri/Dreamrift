package com.windykindy49.dreamrift.hotel.own;

import static com.windykindy49.dreamrift.DevSelfTest.Y;
import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.ow;
import static com.windykindy49.dreamrift.DevSelfTest.until;

import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.hotel.HotelBlocks;
import com.windykindy49.dreamrift.hotel.HotelBot;
import com.windykindy49.dreamrift.hotel.HotelItems;
import com.windykindy49.dreamrift.hotel.HotelOpen;
import com.windykindy49.dreamrift.hotel.Master;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** The key without a number: how one comes by it, a door that is made one's own, over its threshold and back, and all the ways in which one is put out again. */
public final class OwnTest1 {
    static HotelBot olga, frida;
    static Suite suite;
    static final BlockPos DOOR = new BlockPos(-72, Y, 96), OTHER = new BlockPos(-72, Y, 110);
    private static int told, dropped;
    private static double[] dear = new double[3];

    private OwnTest1() {
    }

    static MinecraftServer server() {
        return HotelOpen.server();
    }

    static ServerWorld room() {
        return Own.world(server());
    }

    static void send(HotelBot b, Identifier id, Consumer<PacketByteBuf> what) {
        PacketByteBuf buf = PacketByteBufs.create();
        what.accept(buf);
        b.p.networkHandler.onCustomPayload(new CustomPayloadC2SPacket(id, buf));
    }

    /** What the Porter has said to a number: how, and whether it was taken with it. */
    static int says(HotelBot b, int number, boolean take) {
        send(b, OwnDesk.NUMBER, buf -> {
            buf.writeVarInt(number);
            buf.writeBoolean(take);
        });
        PacketByteBuf r = b.word("own_answer");
        return r == null || r.readVarInt() != number ? -1 : r.readByte();
    }

    static void order(HotelBot b, int what, int which) {
        send(b, OwnDesk.ORDER, buf -> {
            buf.writeByte(what);
            buf.writeVarInt(which);
        });
    }

    /** A wall with a door in it that looks to the north, on a floor of its own. */
    static void house(BlockPos door) {
        for (BlockPos p : BlockPos.iterate(door.add(-5, -1, -5), door.add(5, 5, 5))) {
            ow.setBlockState(p, p.getY() == Y - 1 ? Blocks.STONE.getDefaultState() : p.getZ() == door.getZ() && Math.abs(p.getX() - door.getX()) < 4 && p.getY() < Y + 4 ? Blocks.OAK_PLANKS.getDefaultState() : Blocks.AIR.getDefaultState());
        }
        hang(door);
    }

    static void hang(BlockPos door) {
        BlockState st = Blocks.SPRUCE_DOOR.getDefaultState().with(DoorBlock.FACING, Direction.NORTH);
        ow.setBlockState(door, st.with(DoorBlock.HALF, DoubleBlockHalf.LOWER), 2);
        ow.setBlockState(door.up(), st.with(DoorBlock.HALF, DoubleBlockHalf.UPPER), 2);
    }

    /** Whether Olga's game knows all of what she has brought through the door. */
    private static boolean brought() {
        return olga.level == 9 && olga.p.experienceLevel == 9 && olga.under.contains(net.minecraft.entity.effect.StatusEffects.LUCK);
    }

    static ItemStack in(HotelBot b, Item item) {
        for (int i = 0; i < b.p.getInventory().size(); i++) {
            if (b.p.getInventory().getStack(i).isOf(item)) {
                return b.p.getInventory().getStack(i);
            }
        }
        return ItemStack.EMPTY;
    }

    static int all(HotelBot b) {
        int n = 0;
        for (int i = 0; i < b.p.getInventory().size(); i++) {
            n += b.p.getInventory().getStack(i).getCount();
        }
        return n;
    }

    /** The key of the message over the hotbar said last, without what all of them have in common. */
    static String refused(HotelBot b) {
        return b.told.isEmpty() ? "" : HotelOpen.key(b.told.get(b.told.size() - 1)).replace("message.dreamrift.own.", "");
    }

    /** Stands to the south of a door, looks at it and turns what is in the hand in it. */
    static void turn(HotelBot b, BlockPos door) {
        b.stand(Vec3d.ofBottomCenter(door.south(2)), 180.0F);
        b.use(door);
    }

    static void key(HotelBot b, Item item) {
        if (!b.p.getMainHandStack().isOf(item)) {
            HotelOpen.take(b, item);
        }
    }

    /** Waits for the door to stand open and walks through it. */
    static void through(Supplier<HotelBot> who, Supplier<Boolean> inwards, String what) {
        until(what + ": the door gives", 260, () -> Gate.of(suite) != null && Gate.of(suite).open);
        after(1, () -> {
            HotelBot b = who.get();
            b.stop();
            boolean in = inwards.get();
            ServerWorld from = b.p.getServerWorld();
            BlockPos d = in ? DOOR : suite.door();
            b.stand(Vec3d.ofBottomCenter(in ? d.south() : d.south()), 180.0F);
            b.then("walks through", 60, () -> {
                if (b.p.getWorld() != from) {
                    return true;
                }
                b.stride(b.p.getPos().add(0.0, 0.0, -0.21));
                return false;
            });
        });
        until(what + ": and is on the other side", 80, () -> who.get().idle() && (inwards.get() ? Own.is(who.get().p.getWorld()) : !Own.is(who.get().p.getWorld())));
        // (whoever stops on the threshold holds the door)
        after(1, () -> {
            if (!inwards.get()) {
                who.get().stand(who.get().p.getPos().add(0.0, 0.0, 2.0), 0.0F);
            }
        });
    }

    /** What the numbers cost, tick by tick: while a door stands open, while somebody is inside, and else. */
    private static final double[][] COST = new double[3][3];
    private static boolean measures;

    static void measure() {
        if (measures) {
            return;
        }
        measures = true;
        // (by what the processor has done for it, and not by the clock on the wall: others work on this machine too)
        java.lang.management.ThreadMXBean own = java.lang.management.ManagementFactory.getThreadMXBean();
        Own.clock = own::getCurrentThreadCpuTime;
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(s -> {
            if (suite == null) {
                return;
            }
            double c = Own.cost(s);
            double[] of = COST[Gate.all().isEmpty() ? suite.visits().isEmpty() ? 2 : 1 : 0];
            of[0] += c;
            of[1]++;
            of[2] = Math.max(of[2], c);
        });
    }

    static double cost(String when) {
        String[] what = {"with a door open", "with somebody inside", "with nobody inside"};
        for (int i = 0; i < 3; i++) {
            Dreamrift.LOG.info(String.format(java.util.Locale.ROOT, "SELFTEST note: %s, %s: %.3f ms a tick, %.2f in the dearest of %d", when, what[i], COST[i][0] / Math.max(1.0, COST[i][1]), COST[i][2], (int)COST[i][1]));
        }
        double idle = (COST[1][0] + COST[2][0]) / Math.max(1.0, COST[1][1] + COST[2][1]);
        for (double[] c : COST) {
            java.util.Arrays.fill(c, 0.0);
        }
        return idle;
    }

    static void night(long at) {
        long day = ow.getTimeOfDay() - Math.floorMod(ow.getTimeOfDay(), 24000L);
        ow.setTimeOfDay(day + (Math.floorMod(ow.getTimeOfDay(), 24000L) >= at ? 24000L : 0L) + at);
    }

    static int lying(ServerWorld w, BlockPos at, Item item) {
        return w.getEntitiesByClass(ItemEntity.class, new Box(at).expand(6.0), e -> e.getStack().isOf(item)).stream().mapToInt(e -> e.getStack().getCount()).sum();
    }

    public static void script() {
        after(2, () -> {
            olga = HotelOpen.guest("Olga", true);
            frida = HotelOpen.guest("Frida", true);
            HotelOpen.record(olga).setKnown();
            HotelOpen.record(frida).setKnown();
            // (what her game has to be told of again in every world she comes to)
            olga.p.setExperienceLevel(9);
            house(DOOR);
            house(OTHER);
            measure();
            check("there is a world for the numbers of one's own, and it is always night there", room() != null && !room().getDimension().hasSkyLight() && room().getDimension().natural() && room().getDimension().bedWorks());
        });

        // ------------------------------------------------------------------------------------------------ at the desk
        HotelOpen.checkIn(() -> olga, "Olga");
        after(2, () -> {
            check("asleep, she has her level, and her game knows of it (" + olga.level + ")", olga.level == 9 && olga.p.experienceLevel == 9);
            // (whoever goes to bed in a sitting has nothing in their blood any more: here it is put there for the way back)
            olga.p.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.LUCK, 100000, 0, true, false, true));
            check("whoever has not stopped the master of the house is not offered a number", !OwnDesk.waits(olga.p));
            BlockPos bell = HotelOpen.find(olga.room(), HotelBlocks.BELL);
            olga.moveTo(HotelBot.beside(HotelOpen.hotel(), olga.p.getPos(), bell), 0.0F, 0.0F);
            Master.beat(olga.p);
            check("whoever has is", OwnDesk.waits(olga.p) && Master.times(HotelOpen.dreamer(olga)) == 1);
            olga.use(bell);
            check("the Porter speaks of it himself", olga.porterSaid("own.offer") && olga.word("own_ask") != null);
            check("he has no number 0, no 10000th, and neither a 13th nor a 113th", says(olga, 0, true) == OwnDesk.NONE && says(olga, 10000, true) == OwnDesk.NONE && says(olga, 13, true) == OwnDesk.NONE && says(olga, 1113, true) == OwnDesk.NONE);
            check("the 417th is free as long as nobody has it", says(olga, 417, false) == OwnDesk.FREE && OwnState.of(server()).of(olga.p.getUuid()) == null);
            check("and hers as soon as she takes it", says(olga, 417, true) == OwnDesk.YOURS);
            suite = OwnState.of(server()).of(olga.p.getUuid());
            check("she has the key and a plate for a door", suite != null && suite.number == 417 && in(olga, OwnThings.KEY).getCount() == 1 && in(olga, OwnThings.PLATE).getCount() == 1);
            check("there is one key without a number for each", !OwnDesk.waits(olga.p));
        });
        after(2, () -> {
            olga.p.getInventory().insertStack(new ItemStack(HotelItems.TIP, 64));
            send(olga, OwnDesk.LOOK, b -> { });
            PacketByteBuf s = olga.word("own_sheet");
            check("a sheet about it lies on the desk", s != null && s.readVarInt() == 417 && s.readByte() == 0);
            order(olga, OwnDesk.SECOND, 0);
            check("a second key is cut there for tips", suite.seconds.size() == 1 && in(olga, OwnThings.SECOND_KEY).getCount() == 1 && olga.p.getInventory().count(HotelItems.TIP) == 64 - OwnDesk.SECOND_PRICE);
            order(olga, OwnDesk.LARGER, 1);
            check("without dreams in a vial nothing is made larger", suite.size == 0 && olga.p.getInventory().count(HotelItems.TIP) == 64 - OwnDesk.SECOND_PRICE);
        });
        HotelOpen.checkOut(() -> olga);
        until("the first room is put up behind the scenes", 400, () -> Own.fitted(suite));
        after(2, () -> {
            check("and so it does when she has woken, and of what she is under (" + olga.level + ", " + olga.under.size() + ")", brought());
            check("key, second key and plate have come home with her", in(olga, OwnThings.KEY).getCount() == 1 && in(olga, OwnThings.SECOND_KEY).getCount() == 1 && in(olga, OwnThings.PLATE).getCount() == 1);
            List<String> bad = whole();
            check("the room stands as it is drawn" + (bad.isEmpty() ? "" : ", but: " + bad.subList(0, Math.min(4, bad.size()))), bad.isEmpty());
        });

        // ------------------------------------------------------------------------------------------------ a door of one's own
        after(2, () -> {
            night(13500L);
            olga.p.clearStatusEffects();
            key(olga, OwnThings.KEY);
            turn(olga, DOOR);
            check("a door without a plate is a door", Gate.all().isEmpty() && ow.getBlockState(DOOR).get(DoorBlock.OPEN));
            ow.setBlockState(DOOR, ow.getBlockState(DOOR).with(DoorBlock.OPEN, false), 2);
            ow.setBlockState(DOOR.up(), ow.getBlockState(DOOR.up()).with(DoorBlock.OPEN, false), 2);
            key(olga, OwnThings.PLATE);
            turn(olga, DOOR);
            check("a plate can be hung on it", suite.doors.size() == 1 && in(olga, OwnThings.PLATE).isEmpty() && OwnPlateEntity.on(ow, DOOR) != null);
            key(olga, OwnThings.KEY);
            turn(olga, DOOR);
            check("and has to hang through a night first (" + refused(olga) + ")", refused(olga).equals("fresh") && !suite.doors.get(0).settled);
            told = olga.told.size();
            HotelOpen.hold(frida, OwnThings.made(OwnThings.PLATE, suite, 0));
            turn(frida, OTHER);
            check("somebody else's plate is not to be hung", refused(frida).equals("not_yours") && suite.doors.size() == 1);
            night(23200L);
        });
        until("by morning it has settled", 60, () -> suite.doors.get(0).settled);
        after(2, () -> {
            turn(olga, DOOR);
            check("by day the key does not turn (" + refused(olga) + ")", refused(olga).equals("day"));
            night(13500L);
        });
        after(3, () -> {
            HotelOpen.hold(frida, new ItemStack(OwnThings.KEY));
            turn(frida, DOOR);
            check("another key does not fit", refused(frida).equals("wrong_key") && Gate.all().isEmpty());
            frida.p.damage(ow.getDamageSources().playerAttack(olga.p), 1.0F);
            key(olga, OwnThings.KEY);
            turn(olga, DOOR);
            check("nor does the right one turn right after a blow", refused(olga).equals("blow") && Gate.all().isEmpty());
            olga.p.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.LUCK, 100000, 0, true, false, true));
        });
        after(Own.STILL + 5, () -> {
            // (whoever runs the server has drawn an edge round the waking world: her number lies beyond it, and yet it is none of hers)
            ow.getWorldBorder().setSize(900.0);
            turn(olga, DOOR);
        });
        through(() -> olga, () -> true, "Olga goes in");
        after(2, () -> {
            check("the edge of the waking world is no edge of sleep, and her game knows it (" + olga.edge + ")", !ow.getWorldBorder().contains(suite.door()) && room().getWorldBorder().contains(suite.door()) && olga.edge > 1.0E7);
            ow.getWorldBorder().setSize(800.0);
            check("not even when it is drawn closer (" + olga.edge + ")", olga.edge > 1.0E7 && java.util.stream.StreamSupport.stream(server().getWorlds().spliterator(), false)
                .allMatch(w -> w.getWorldBorder().contains(new BlockPos(9000, 20, 9000)) == w.getRegistryKey().getValue().getNamespace().equals("dreamrift") && (w.getWorldBorder().getSize() == 800.0) != w.getWorldBorder().contains(new BlockPos(9000, 20, 9000))));
            check("she stands just behind the door of her number", suite.contains(olga.p.getPos()) && olga.p.getPos().distanceTo(suite.entry(olga.p.getWorld())) < 2.0 && Own.inside(olga.p) == suite);
            check("nobody else hears of it in words", olga.told.size() - told < 6);
            check("her game still knows what she knows and what she is under (" + olga.level + ", " + olga.under.size() + ")", brought());
            olga.stand(Vec3d.ofBottomCenter(suite.door().south(4)), 0.0F);
        });
        until("the door falls shut behind her", 80, () -> Gate.all().isEmpty() && !ow.getBlockState(DOOR).get(DoorBlock.OPEN));
        after(2, () -> {
            check("and the number on it burns as long as she is in", OwnPlateEntity.on(ow, DOOR).lit());
            frida.stand(Vec3d.ofBottomCenter(DOOR.south(2)), 180.0F);
            HotelOpen.hold(frida, ItemStack.EMPTY);
            frida.use(DOOR);
            check("one knocks at such a door, it does not open to a hand", !ow.getBlockState(DOOR).get(DoorBlock.OPEN));
        });

        // ------------------------------------------------------------------------------------------------ what one can do there
        after(2, () -> {
            BlockPos d = suite.door();
            BlockPos chest = d.add(-1, 0, 3);
            clear(chest);
            room().setBlockState(chest, Blocks.CHEST.getDefaultState());
            ((ChestBlockEntity)room().getBlockEntity(chest)).setStack(0, new ItemStack(Items.DIAMOND, 7));
            check("its walls can be taken down as far as the plaster, and that not at all", olga.p.interactionManager.tryBreakBlock(d.add(-5, 1, 4)) && !olga.p.interactionManager.tryBreakBlock(d.add(-6, 1, 4)) && room().getBlockState(d.add(-6, 1, 4)).isOf(OwnThings.SHELL)
                && !olga.p.interactionManager.tryBreakBlock(d));
            room().setBlockState(d.add(-5, 1, 4), Blocks.GLASS.getDefaultState(), 3);
            check("glass put into the wall is a window", room().getBlockState(d.add(-6, 1, 4)).get(Shell.CLEAR));
            check("no body is hurt there by another player", !olga.p.damage(ow.getDamageSources().playerAttack(frida.p), 3.0F));
            olga.stand(Vec3d.ofBottomCenter(d.south(2)), 180.0F);
            olga.use(d);
        });
        through(() -> olga, () -> false, "Olga goes out");
        after(2, () -> {
            check("out here it is where it was (" + olga.edge + ")", olga.edge == 800.0);
            ow.getWorldBorder().setSize(5.9999968E7);
            check("she is before the same door, where she went in", olga.p.getWorld() == ow && olga.p.getPos().distanceTo(Vec3d.ofBottomCenter(DOOR)) < 4.0 && olga.p.getZ() > DOOR.getZ());
            check("and is written down as inside no longer", suite.visits().isEmpty());
            check("nor has her game forgotten any of it out here (" + olga.level + ", " + olga.under.size() + ")", brought());
        });
        until("the door shuts again", 80, () -> Gate.all().isEmpty());
        after(2, () -> check("and its number is dark", !OwnPlateEntity.on(ow, DOOR).lit()));

        // ------------------------------------------------------------------------------------------------ dawn
        after(2, () -> turn(olga, DOOR));
        through(() -> olga, () -> true, "Olga goes in again");
        after(2, () -> {
            BlockPos chest = suite.door().add(-1, 0, 3);
            check("what lies in a chest there lies there still", room().getBlockEntity(chest) instanceof ChestBlockEntity c && c.getStack(0).getCount() == 7);
            night(22990L);
        });
        until("at dawn she is put out before her door", 60, () -> olga.p.getWorld() == ow);
        after(2, () -> {
            check("the door has fallen shut with that", Gate.all().isEmpty() && !ow.getBlockState(DOOR).get(DoorBlock.OPEN));
            check("politely, and where she came in", olga.p.getPos().distanceTo(Vec3d.ofBottomCenter(DOOR)) < 2.5 && olga.p.getHealth() == olga.p.getMaxHealth() && suite.visits().isEmpty());
            night(13500L);
        });

        // ------------------------------------------------------------------------------------------------ the door is broken
        after(3, () -> turn(olga, DOOR));
        through(() -> olga, () -> true, "Olga goes in a third time");
        after(2, () -> {
            dropped = all(olga);
            frida.stand(Vec3d.ofBottomCenter(DOOR.south(3)), 180.0F);
            frida.p.interactionManager.tryBreakBlock(DOOR);
        });
        until("whoever breaks the door throws out who is behind it", 20, () -> olga.p.getWorld() == ow);
        after(3, () -> {
            check("she is before the place where it was", olga.p.getPos().distanceTo(Vec3d.ofBottomCenter(DOOR)) < 3.0);
            check("the plate lies there, once, and the door is hers no longer", lying(ow, DOOR, OwnThings.PLATE) + in(frida, OwnThings.PLATE).getCount() - 1 + in(olga, OwnThings.PLATE).getCount() == 1 && suite.doors.isEmpty() && OwnPlateEntity.on(ow, DOOR) == null);
            check("she has all that she had", all(olga) - in(olga, OwnThings.PLATE).getCount() == dropped);
            check("and the chest behind it is as full as it was", room().getChunk(suite.door()) != null && room().getBlockEntity(suite.door().add(-1, 0, 3)) instanceof ChestBlockEntity c && c.getStack(0).getCount() == 7);
        });

        // ------------------------------------------------------------------------------------------------ kept with the world
        after(2, () -> {
            net.minecraft.nbt.NbtCompound a = OwnState.of(server()).writeNbt(new net.minecraft.nbt.NbtCompound());
            net.minecraft.nbt.NbtCompound b = OwnState.read(a.copy()).writeNbt(new net.minecraft.nbt.NbtCompound());
            check("all of it is written down with the world and read again as it was", a.equals(b));
            check("and costs next to nothing", cost("the first sitting") < 0.5);
            olga.leaveGame();
            frida.leaveGame();
        });
    }

    private static void clear(BlockPos p) {
        room().setBlockState(p, Blocks.AIR.getDefaultState(), 2);
        room().setBlockState(p.up(), Blocks.AIR.getDefaultState(), 2);
    }

    /** What of the room is not as its plan has it. */
    static List<String> whole() {
        List<String> bad = new ArrayList<>();
        int[] b = suite.shell(suite.laid), w = suite.walls(suite.laid);
        com.windykindy49.dreamrift.hotel.RoomPlan plan = Fitters.plan(suite.laid);
        com.windykindy49.dreamrift.hotel.Decor decor = Fitters.decor(suite);
        for (BlockPos p : BlockPos.iterate(b[0], b[1], b[2], b[3], b[4], b[5])) {
            boolean in = p.getX() >= w[0] && p.getX() <= w[3] && p.getY() >= w[1] && p.getY() <= w[4] && p.getZ() >= w[2] && p.getZ() <= w[5];
            BlockState st = room().getBlockState(p);
            if (!in && !st.isOf(OwnThings.SHELL)) {
                bad.add("no plaster at " + p.subtract(suite.door()).toShortString());
            } else if (in && !st.isOf(OwnThings.DOOR)) {
                BlockState want = com.windykindy49.dreamrift.hotel.Plans.at(plan, decor, p.getX() - w[0], p.getY() - w[1], p.getZ() - w[2]);
                if (want == null ? !st.isAir() : !want.isOf(st.getBlock())) {
                    bad.add((want == null ? "nothing" : want.getBlock().getTranslationKey()) + " should be at " + p.subtract(suite.door()).toShortString() + ", there is " + st.getBlock().getTranslationKey());
                } else if (com.windykindy49.dreamrift.hotel.Plans.joins(st) && com.windykindy49.dreamrift.hotel.Plans.joined(room(), p.toImmutable()) != st) {
                    bad.add(st.getBlock().getTranslationKey() + " does not join at " + p.subtract(suite.door()).toShortString());
                }
            }
        }
        return bad;
    }

    static void note(String s) {
        DevSelfTest.after(0, () -> Dreamrift.LOG.info("SELFTEST note: " + s));
    }

    static boolean asleep(HotelBot b) {
        return SleepManager.isAsleep(b.p);
    }
}
