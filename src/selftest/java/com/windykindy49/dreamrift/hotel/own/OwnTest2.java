package com.windykindy49.dreamrift.hotel.own;

import static com.windykindy49.dreamrift.DevSelfTest.Y;
import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.ow;
import static com.windykindy49.dreamrift.DevSelfTest.until;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Rules;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.entity.SleepingBodyEntity;
import com.windykindy49.dreamrift.hotel.HotelBot;
import com.windykindy49.dreamrift.hotel.HotelOpen;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEffects;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.enums.BedPart;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

/**
 * More of one's own number: a friend with a key and without one, sleep in the room and who gets at the body, the same door in a dream and on the plane, leaving the game and coming
 * back, a larger room, the ways of the staff, a change of the way one plays, and the switch. And all the while everything is counted: nothing gets lost, and nothing is there twice.
 */
public final class OwnTest2 {
    private static final BlockPos DOOR = new BlockPos(-96, Y, 96), SECOND = new BlockPos(-96, Y, 120);
    private static HotelBot vera, gleb;
    private static Suite suite;
    private static Suite.Second cut;
    private static Map<String, Integer> had;
    private static BlockPos bed, dreamt, stood;
    private static net.minecraft.entity.passive.CatEntity cat;
    private static float health;

    private OwnTest2() {
    }

    private static ServerWorld room() {
        return OwnTest1.room();
    }

    /** What somebody has on them, by name. */
    private static Map<String, Integer> pockets(HotelBot b) {
        Map<String, Integer> all = new TreeMap<>();
        for (int i = 0; i < b.p.getInventory().size(); i++) {
            ItemStack s = b.p.getInventory().getStack(i);
            if (!s.isEmpty()) {
                all.merge(Registries.ITEM.getId(s.getItem()).getPath(), s.getCount(), Integer::sum);
            }
        }
        return all;
    }

    private static void give(HotelBot b, Item item, int n) {
        b.p.getInventory().insertStack(new ItemStack(item, n));
    }

    private static int laid(HotelBot b, Item item) {
        net.minecraft.nbt.NbtList l = suite.left.get(b.p.getUuid());
        int n = 0;
        for (int i = 0; l != null && i < l.size(); i++) {
            ItemStack s = ItemStack.fromNbt(l.getCompound(i));
            n += s.isOf(item) ? s.getCount() : 0;
        }
        return n;
    }

    /** Turns the key in a door from the south, waits till it stands open and walks through. */
    private static void in(Supplier<HotelBot> who, Supplier<BlockPos> door, Item key, String what) {
        after(2, () -> {
            HotelBot b = who.get();
            OwnTest1.key(b, key);
            OwnTest1.turn(b, door.get());
        });
        until(what + ": the door gives", 300, () -> Gate.of(suite) != null && Gate.of(suite).open);
        walk(who, door, true, what);
    }

    private static void out(Supplier<HotelBot> who, String what) {
        after(2, () -> {
            HotelBot b = who.get();
            HotelOpen.hold(b, ItemStack.EMPTY);
            b.stand(Vec3d.ofBottomCenter(suite.door().south(2)), 180.0F);
            b.use(suite.door());
        });
        until(what + ": the door gives", 300, () -> Gate.of(suite) != null && Gate.of(suite).open);
        walk(who, null, false, what);
    }

    private static void walk(Supplier<HotelBot> who, Supplier<BlockPos> door, boolean inwards, String what) {
        after(1, () -> {
            HotelBot b = who.get();
            b.stop();
            ServerWorld from = b.p.getServerWorld();
            b.stand(Vec3d.ofBottomCenter((inwards ? door.get() : suite.door()).south()), 180.0F);
            b.then("walks through", 60, () -> {
                if (b.p.getWorld() != from) {
                    return true;
                }
                b.stride(b.p.getPos().add(0.0, 0.0, -0.21));
                return false;
            });
        });
        until(what + ": and is on the other side", 80, () -> who.get().idle() && inwards == Own.is(who.get().p.getWorld()));
        after(1, () -> {
            HotelBot b = who.get();
            if (inwards) {
                b.stand(Vec3d.ofBottomCenter(suite.door().south(3)), 0.0F);
            } else {
                b.stand(b.p.getPos().add(0.0, 0.0, 2.0), 0.0F);
            }
        });
        until(what + ": and it is shut again", 120, () -> Gate.all().isEmpty());
    }

    private static void wait(String what, int most, BooleanSupplier so) {
        until(what, most, so);
    }

    private static void sleep(BlockPos head) {
        vera.p.removeStatusEffect(ModEffects.WEARINESS);
        vera.stand(Vec3d.ofBottomCenter(head.south(2)), 180.0F);
        vera.p.trySleep(head);
    }

    public static void script() {
        after(2, () -> {
            vera = HotelOpen.guest("Vera", true);
            gleb = HotelOpen.guest("Gleb", true);
            HotelOpen.record(vera).setKnown();
            HotelOpen.record(gleb).setKnown();
            OwnTest1.house(DOOR);
            OwnTest1.house(SECOND);
            suite = OwnDesk.give(vera.p, 902);
            OwnTest1.suite = suite;
            OwnTest1.measure();
            check("a number, a key and a plate", suite.number == 902 && OwnTest1.in(vera, OwnThings.KEY).getCount() == 1 && OwnTest1.in(vera, OwnThings.PLATE).getCount() == 1);
            vera.p.getInventory().insertStack(OwnThings.made(OwnThings.PLATE, suite, 0));
        });
        until("the room is put up", 400, () -> Own.fitted(suite));
        after(2, () -> {
            OwnTest1.night(13500L);
            for (BlockPos d : new BlockPos[]{DOOR, SECOND}) {
                OwnTest1.key(vera, OwnThings.PLATE);
                OwnTest1.turn(vera, d);
            }
            check("two doors have her number on them", suite.doors.size() == 2 && OwnTest1.in(vera, OwnThings.PLATE).isEmpty());
            OwnTest1.night(23200L);
        });
        until("they settle in one night", 60, () -> suite.doors.stream().allMatch(h -> h.settled));

        // ------------------------------------------------------------------------------------------------ a friend
        after(2, () -> {
            OwnTest1.night(13500L);
            cut = new Suite.Second(OwnState.of(OwnTest1.server()).cut());
            suite.seconds.add(cut);
            gleb.p.getInventory().insertStack(OwnThings.made(OwnThings.SECOND_KEY, suite, cut.serial));
        });
        in(() -> gleb, () -> DOOR, OwnThings.SECOND_KEY, "Gleb goes in with the second key while nobody is at home");
        after(2, () -> {
            check("his name stands beside the key on the sheet", cut.who.equals("Gleb") && Own.inside(gleb.p) == suite);
            BlockPos chest = suite.door().add(-1, 0, 3);
            room().setBlockState(chest, Blocks.CHEST.getDefaultState());
            ((ChestBlockEntity)room().getBlockEntity(chest)).setStack(0, new ItemStack(Items.DIAMOND, 7));
            check("he can take what stands there apart, and put things down", gleb.p.interactionManager.tryBreakBlock(suite.door().add(-5, 1, 4)));
        });
        in(() -> vera, () -> DOOR, OwnThings.KEY, "Vera comes after him");
        after(2, () -> {
            health = vera.p.getHealth();
            check("one does not strike one's host here", !vera.p.damage(room().getDamageSources().playerAttack(gleb.p), 4.0F) && vera.p.getHealth() == health);
            suite.seconds.remove(cut);
            OwnDesk.revoke(vera.p, suite, cut);
        });
        out(() -> gleb, "Gleb goes, though his key fits no more");
        after(2, () -> {
            OwnTest1.key(gleb, OwnThings.SECOND_KEY);
            OwnTest1.turn(gleb, DOOR);
            check("and does not come in again (" + OwnTest1.refused(gleb) + ")", OwnTest1.refused(gleb).equals("wrong_key"));
            HotelOpen.hold(gleb, ItemStack.EMPTY);
            gleb.use(DOOR);
            check("he can knock", !ow.getBlockState(DOOR).get(DoorBlock.OPEN) && gleb.p.getAdvancementTracker().getProgress(OwnTest1.server().getAdvancementLoader().get(Dreamrift.id("deeds/hotel/own_knock"))).isDone());
        });

        // ------------------------------------------------------------------------------------------------ asleep in one's own number
        after(2, () -> {
            bed = suite.door().add(-3, 0, 5);
            for (BlockPos q : BlockPos.iterate(bed.add(-1, 0, -3), bed.add(1, 2, 1))) {
                room().setBlockState(q, Blocks.AIR.getDefaultState(), 2);
            }
            room().setBlockState(bed, Blocks.RED_BED.getDefaultState().with(BedBlock.PART, BedPart.FOOT).with(BedBlock.FACING, Direction.NORTH), 2);
            room().setBlockState(bed.north(), Blocks.RED_BED.getDefaultState().with(BedBlock.PART, BedPart.HEAD).with(BedBlock.FACING, Direction.NORTH), 2);
            room().setBlockState(bed.north(2), ModBlocks.DREAMER_HEADBOARD.getDefaultState());
            // (with a carpet from wall to wall, as many a bedroom has)
            for (BlockPos q : BlockPos.iterate(bed.add(-5, 0, -7), bed.add(5, 0, 5))) {
                if (room().getBlockState(q).isAir() && room().getBlockState(q.down()).isSolidBlock(room(), q.down())) {
                    room().setBlockState(q, Blocks.WHITE_CARPET.getDefaultState(), 2);
                }
            }
            vera.p.clearStatusEffects();
            had = pockets(vera);
            sleep(bed.north());
        });
        wait("she falls asleep by a headboard in her own number", 300, () -> SleepManager.isDreaming(vera.p) && DreamWorld.isDreamWorld(vera.p.getWorld()));
        after(3, () -> {
            SleepingBodyEntity body = SleepManager.body(vera.p.getUuid());
            check("her body lies there", body != null && Own.is(body.getWorld()) && suite.contains(body.getPos()));
            check("she comes to herself under the ceiling of her dream, by the bed, and not on its roof (" + vera.p.getPos() + ")", vera.p.getY() < DreamWorld.BASE_Y + 1.6 && vera.p.getPos().squaredDistanceTo(Vec3d.ofBottomCenter(DreamWorld.origin(HotelOpen.dreamer(vera).plot))) < 12.0);
            check("and the door of the room is there, and leads to the room she lies in", Own.places(OwnTest1.server(), suite).stream().anyMatch(q -> q.kind() == Own.Kind.DREAM && q.world().getBlockState(q.pos()).getBlock() instanceof DoorBlock));
            check("and is as safe as in any other bed", body != null && !Own.shields(body));
            HotelOpen.record(vera).setCard(5);
            check("but for a permanent guest, behind her own door", Own.shields(body));
            body.damage(room().getDamageSources().playerAttack(gleb.p), 1.0F);
        });
        after(3, () -> {
            check("then nobody wakes her with a blow", SleepManager.isDreaming(vera.p));
            check("the number on the door burns while she sleeps", OwnPlateEntity.on(ow, DOOR).lit());
            gleb.stand(Vec3d.ofBottomCenter(DOOR.south(3)), 180.0F);
            gleb.p.interactionManager.tryBreakBlock(DOOR);
        });
        wait("but whoever breaks the door has her out, and awake", 60, () -> !SleepManager.isAsleep(vera.p) && vera.p.getWorld() == ow);
        after(3, () -> {
            check("before the place where it was (" + vera.p.getPos() + ")", vera.p.getPos().distanceTo(Vec3d.ofBottomCenter(DOOR)) < 3.0 && suite.visits().isEmpty());
            check("with all that she had: " + had + ", " + pockets(vera), pockets(vera).equals(had));
            int plates = OwnTest1.lying(ow, DOOR, OwnThings.PLATE) + OwnTest1.in(gleb, OwnThings.PLATE).getCount() + OwnTest1.in(vera, OwnThings.PLATE).getCount();
            check("one plate lies there", plates == 1 && suite.doors.size() == 1);
            OwnTest1.hang(DOOR);
            // (somebody hangs it up again, and by the hand of the clock a night goes by)
            for (net.minecraft.entity.ItemEntity e : ow.getEntitiesByClass(net.minecraft.entity.ItemEntity.class, new net.minecraft.util.math.Box(DOOR).expand(8.0), e -> e.getStack().isOf(OwnThings.PLATE))) {
                e.discard();
            }
            for (HotelBot b : List.of(vera, gleb)) {
                for (int i = 0; i < b.p.getInventory().size(); i++) {
                    if (b.p.getInventory().getStack(i).isOf(OwnThings.PLATE)) {
                        b.p.getInventory().setStack(i, ItemStack.EMPTY);
                    }
                }
            }
            HotelOpen.hold(vera, OwnThings.made(OwnThings.PLATE, suite, 0));
            OwnTest1.turn(vera, DOOR);
            suite.doors.forEach(h -> h.settled = true);
            check("it is her door again", suite.doors.size() == 2 && OwnPlateEntity.on(ow, DOOR) != null);
        });

        // ------------------------------------------------------------------------------------------------ the same door in a dream
        after(2, () -> {
            OwnTest1.night(13500L);
            HotelOpen.bed(vera, true, DOOR.add(2, 0, 4));
            give(vera, Items.COBBLESTONE, 9);
            had = pockets(vera);
            sleep(HotelOpen.head(vera));
        });
        wait("she dreams of a bedroom with her door in it", 300, () -> SleepManager.isDreaming(vera.p) && DreamWorld.isDreamWorld(vera.p.getWorld()));
        after(4, () -> {
            dreamt = Own.places(OwnTest1.server(), suite).stream().filter(p -> p.kind() == Own.Kind.DREAM).map(Own.Place::pos).findFirst().orElse(null);
            check("the door is there in the dream too, with its plate", dreamt != null && OwnPlateEntity.on(vera.p.getWorld(), dreamt) != null);
            check("and the key", OwnTest1.in(vera, OwnThings.KEY).getCount() == 1);
            give(vera, Items.DIRT, 5);
        });
        in(() -> vera, () -> dreamt, OwnThings.KEY, "she goes into her number in the dream");
        after(2, () -> {
            check("what belongs to the dream has stayed at the threshold", vera.count(Items.DIRT) == 0 && Threshold.aside(HotelOpen.dreamer(vera)) && SleepManager.isDreaming(vera.p) && suite.dreaming.size() == 1);
            ChestBlockEntity c = (ChestBlockEntity)room().getBlockEntity(suite.door().add(-1, 0, 3));
            check("the chest is as full as it was", c != null && c.getStack(0).getCount() == 7);
            vera.p.getInventory().insertStack(c.getStack(0).split(3));
            c.markDirty();
        });
        out(() -> vera, "and goes back into the dream");
        after(2, () -> {
            check("there she has what she had in the dream, and nothing of the room: " + pockets(vera), vera.count(Items.DIRT) == 5 && vera.count(Items.DIAMOND) == 0 && DreamWorld.isDreamWorld(vera.p.getWorld()) && !Threshold.aside(HotelOpen.dreamer(vera)));
            check("which waits for her at the threshold", laid(vera, Items.DIAMOND) == 3);
        });
        in(() -> vera, () -> dreamt, OwnThings.KEY, "she goes in once more");
        after(2, () -> {
            check("asleep she is not given it", vera.count(Items.DIAMOND) == 0 && laid(vera, Items.DIAMOND) == 3);
            SleepManager.wake(vera.p, SleepManager.Wake.SELF, 0.0F, null);
        });
        wait("woken in there, she is in her bed", 60, () -> !SleepManager.isAsleep(vera.p) && vera.p.getWorld() == ow);
        after(2, () -> {
            check("with what she had when she lay down: " + had + ", " + pockets(vera), pockets(vera).equals(had) && suite.visits().isEmpty() && OwnPlateEntity.on(ow, DOOR) != null);
            check("and the door of the dream is gone with it", Own.places(OwnTest1.server(), suite).stream().noneMatch(p -> p.kind() == Own.Kind.DREAM));
        });
        in(() -> vera, () -> DOOR, OwnThings.KEY, "she goes in awake");
        after(2, () -> {
            check("and is given what waited for her, once", vera.count(Items.DIAMOND) == 3 && laid(vera, Items.DIAMOND) == 0);
            had = pockets(vera);
        });

        // ------------------------------------------------------------------------------------------------ leaving the game
        after(2, () -> vera.leaveGame());
        after(5, () -> {
            check("nobody is behind the door as long as she is out of the game", !OwnPlateEntity.on(ow, DOOR).lit() && suite.awake.size() == 1);
            vera = HotelBot.join(OwnTest1.server(), "Vera");
        });
        after(5, () -> {
            check("she comes back into the room she left the game in: " + vera.p.getWorld().getRegistryKey().getValue(), Own.inside(vera.p) == suite && suite.contains(vera.p.getPos()));
            check("with all that she had: " + pockets(vera), pockets(vera).equals(had));
            vera.leaveGame();
        });
        after(3, () -> {
            OwnTest1.night(1000L);
            vera = HotelBot.join(OwnTest1.server(), "Vera");
        });
        wait("and by day before her door", 40, () -> vera.p.getWorld() == ow);
        after(2, () -> {
            check("the one she had come by (" + vera.p.getPos() + ")", vera.p.getPos().distanceTo(Vec3d.ofBottomCenter(DOOR)) < 3.0 && suite.visits().isEmpty() && pockets(vera).equals(had));

            // ---------------------------------------------------------------------------------------- a larger room
            BlockPos d = suite.door();
            room().getChunk(d);
            room().setBlockState(d.add(3, 0, 2), Blocks.GOLD_BLOCK.getDefaultState());
            room().setBlockState(d.add(3, 0, 1), Blocks.CHEST.getDefaultState());
            ((ChestBlockEntity)room().getBlockEntity(d.add(3, 0, 1))).setStack(4, new ItemStack(Items.EMERALD, 11));
            OwnTest1.night(13500L);
        });
        in(() -> vera, () -> DOOR, OwnThings.KEY, "Vera goes in before it is made larger");
        after(2, () -> {
            stood = soon(1, false);
            vera.stand(Vec3d.ofBottomCenter(stood), 0.0F);
            suite.size = 1;
            Own.fit(suite);
            check("nobody moves walls about somebody who is inside", Own.FITTING.isEmpty() && suite.laid == 0);
        });
        after(3, () -> {
            had = pockets(vera);
            vera.leaveGame();
        });
        after(3, () -> {
            Own.fit(suite);
            check("but whoever has left the game there is in nobody's way", Own.FITTING.containsKey(suite.slot) && suite.awake.size() == 1);
        });
        wait("the fitters make a suite of it", 900, () -> suite.laid == 1 && Own.fitted(suite));
        after(2, () -> {
            grown("in the suite");
            check("something stands now where she stood: " + room().getBlockState(stood), !room().getBlockState(stood).getCollisionShape(room(), stood).isEmpty());
            vera = HotelBot.join(OwnTest1.server(), "Vera");
        });
        after(5, () -> {
            check("and she comes back into the room, and not into that (" + vera.p.getPos() + ")", Own.inside(vera.p) == suite && suite.contains(vera.p.getPos()) && room().isSpaceEmpty(vera.p));
            check("with all that she had in her pockets then: " + pockets(vera), pockets(vera).equals(had));
            // a still larger one is paid for while she is at home, as by somebody who sleeps there and has gone to the desk
            suite.size = 2;
        });
        out(() -> vera, "with a larger one on order she goes out as ever");
        after(2, () -> {
            cat = net.minecraft.entity.EntityType.CAT.create(room());
            Vec3d at = Vec3d.ofBottomCenter(soon(2, true));
            cat.refreshPositionAndAngles(at.x, at.y, at.z, 0.0F, 0.0F);
            cat.setAiDisabled(true);
            cat.setPersistent();
            room().spawnEntity(cat);
            Own.fit(suite);
        });
        wait("the fitters are at it again", 300, () -> Own.FITTING.containsKey(suite.slot) && Own.FITTING.get(suite.slot).begun());
        after(1, () -> {
            Own.hurry(OwnTest1.server());
            check("when the server stops in the midst of it they see it through", suite.laid == 2 && Own.fitted(suite));
            grown("in the penthouse");
            check("a cat that was left where a wall is now sits by the door (" + cat.getPos() + ")", cat.isAlive() && !cat.isInsideWall() && cat.getPos().distanceTo(suite.entry(room())) < 1.0);
            cat.discard();
        });

        // ------------------------------------------------------------------------------------------------ the ways of the staff, and other ways of playing
        after(2, () -> {
            OwnTest1.night(13500L);
            // (another number has been written down for her at the desk, while her key lay at home)
            suite.number = 904;
            check("on her key stands the old number still", OwnTest1.in(vera, OwnThings.KEY).getNbt().getInt("Number") == 902);
        });
        in(() -> vera, () -> DOOR, OwnThings.KEY, "Vera looks at her penthouse");
        after(2, () -> {
            check("and the new one as soon as it is turned", OwnTest1.in(vera, OwnThings.KEY).getNbt().getInt("Number") == 904);
            check("she hears of a sky", vera.word("own_sky") != null);
            Own.leaveBy(vera.p, 1);
            check("nobody leaves by another door who has not been past the thousandth number", Gate.all().isEmpty());
            HotelOpen.record(vera).raw().putBoolean("wingStaff", true);
            OwnTest1.key(vera, OwnThings.KEY);
            vera.stand(Vec3d.ofBottomCenter(suite.door().south(2)), 180.0F);
            vera.use(suite.door());
            check("whoever has, and lays a hand on the door with the key in it, is asked which", vera.word("own_doors") != null && Gate.all().isEmpty());
            Own.leaveBy(vera.p, suite.doors.indexOf(suite.doors.stream().filter(h -> h.pos.equals(SECOND)).findFirst().orElseThrow()));
        });
        until("the door gives the other way", 300, () -> Gate.of(suite) != null && Gate.of(suite).open);
        walk(() -> vera, null, false, "Vera leaves by her other door");
        after(2, () -> check("and is before that one (" + vera.p.getPos() + ")", vera.p.getPos().distanceTo(Vec3d.ofBottomCenter(SECOND)) < 5.0 && suite.visits().isEmpty()));
        in(() -> vera, () -> SECOND, OwnThings.KEY, "Vera goes in by it");
        after(2, () -> {
            Own.leaveBy(vera.p, suite.doors.indexOf(suite.doors.stream().filter(h -> h.pos.equals(DOOR)).findFirst().orElseThrow()));
            check("once a night, and no more (" + OwnTest1.refused(vera) + ")", OwnTest1.refused(vera).equals("served") && Gate.all().isEmpty());
            had = pockets(vera);
            vera.p.changeGameMode(GameMode.SPECTATOR);
            vera.p.networkHandler.requestTeleport(suite.door().getX() + 60.0, suite.door().getY() + 3.0, suite.door().getZ(), 0.0F, 0.0F);
        });
        after(30, () -> {
            check("a spectator goes where they like", Own.is(vera.p.getWorld()) && !suite.contains(vera.p.getPos()));
            vera.p.changeGameMode(GameMode.SURVIVAL);
        });
        wait("and is in the room again as soon as they are none", 60, () -> suite.contains(vera.p.getPos()));
        after(2, () -> {
            vera.p.changeGameMode(GameMode.CREATIVE);
            int[] b = suite.shell(suite.laid);
            BlockPos s = new BlockPos(b[0], suite.door().getY(), suite.door().getZ() + 4);
            check("the plaster holds against whoever can do anything", room().getBlockState(s).isOf(OwnThings.SHELL) && !vera.p.interactionManager.tryBreakBlock(s) && room().getBlockState(s).isOf(OwnThings.SHELL) && !vera.p.interactionManager.tryBreakBlock(suite.door()));
            vera.p.changeGameMode(GameMode.SURVIVAL);
            check("and nothing of all this has touched her pockets", pockets(vera).equals(had) && Own.inside(vera.p) == suite);
            vera.p.damage(room().getDamageSources().starve(), 1000.0F);
        });
        wait("nobody dies there: at the last moment one is before one's door", 40, () -> vera.p.getWorld() == ow);
        after(2, () -> {
            check("alive, and with everything (" + vera.p.getHealth() + ")", vera.p.isAlive() && vera.p.getHealth() >= 1.0F && pockets(vera).equals(had) && suite.visits().isEmpty() && vera.p.getPos().distanceTo(Vec3d.ofBottomCenter(SECOND)) < 3.0);
            vera.p.setHealth(20.0F);
        });
        in(() -> vera, () -> DOOR, OwnThings.KEY, "Vera goes in to be called away");
        after(2, () -> vera.p.teleport(ow, 0.5, Y, 0.5, 0.0F, 0.0F));
        after(3, () -> check("whoever is taken away by a word of command is not inside any longer", suite.visits().isEmpty() && !OwnPlateEntity.on(ow, DOOR).lit()));

        // ------------------------------------------------------------------------------------------------ the switch
        in(() -> vera, () -> DOOR, OwnThings.KEY, "Vera goes in once more");
        after(2, () -> Rules.ownRooms = false);
        wait("when the server has no such numbers any more, everybody is put out", 40, () -> vera.p.getWorld() == ow);
        after(2, () -> {
            OwnTest1.key(vera, OwnThings.KEY);
            OwnTest1.turn(vera, DOOR);
            check("and no key turns (" + OwnTest1.refused(vera) + ")", OwnTest1.refused(vera).equals("stuck") && Gate.all().isEmpty());
            Rules.ownRooms = true;
            check("what stands there is kept", ((ChestBlockEntity)room().getBlockEntity(suite.door().add(3, 0, 1))).getStack(4).getCount() == 11);
        });

        // ------------------------------------------------------------------------------------------------ an ordinary bed
        after(2, () -> OwnTest1.night(13500L));
        in(() -> vera, () -> DOOR, OwnThings.KEY, "Vera goes in to sleep as one sleeps at home");
        after(2, () -> {
            BlockPos foot = suite.door().add(4, 0, 8);
            for (BlockPos q : BlockPos.iterate(foot.add(-3, 0, -4), foot.add(3, 2, 2))) {
                room().setBlockState(q, Blocks.AIR.getDefaultState(), 2);
            }
            room().setBlockState(foot, Blocks.RED_BED.getDefaultState().with(BedBlock.PART, BedPart.FOOT).with(BedBlock.FACING, Direction.NORTH), 2);
            room().setBlockState(foot.north(), Blocks.RED_BED.getDefaultState().with(BedBlock.PART, BedPart.HEAD).with(BedBlock.FACING, Direction.NORTH), 2);
            vera.p.clearStatusEffects();
            vera.stand(Vec3d.ofBottomCenter(foot.south()), 180.0F);
            vera.p.trySleep(foot.north());
            check("she lies in a bed without a headboard", vera.p.isSleeping() && !SleepManager.isAsleep(vera.p));
        });
        after(5, () -> {
            for (int i = 0; i < 110; i++) {
                vera.live();
            }
        });
        after(20, () -> {
            check("as long as the others are up she sleeps on, and it stays night (" + vera.p.getSleepTimer() + ")", vera.p.isSleeping() && vera.p.getSleepTimer() >= 100 && Own.night(OwnTest1.server()));
            // (now one is enough of all those who are up)
            ow.getGameRules().get(net.minecraft.world.GameRules.PLAYERS_SLEEPING_PERCENTAGE).set(1, OwnTest1.server());
        });
        wait("the night goes by as it does at home, and she is before her door", 60, () -> !Own.night(OwnTest1.server()) && vera.p.getWorld() == ow);
        after(2, () -> {
            ow.getGameRules().get(net.minecraft.world.GameRules.PLAYERS_SLEEPING_PERCENTAGE).set(100, OwnTest1.server());
            check("awake, and in the morning (" + ow.getTimeOfDay() % 24000L + ")", !vera.p.isSleeping() && ow.getTimeOfDay() % 24000L < 1000L && suite.visits().isEmpty());
        });

        // ------------------------------------------------------------------------------------------------ on the plane
        // (it is dark a tick after the clock says so, and nobody lies down before)
        after(2, () -> OwnTest1.night(13500L));
        after(3, () -> {
            vera.p.clearStatusEffects();
            HotelOpen.bed(vera, true, DOOR.add(2, 0, 4));
            sleep(HotelOpen.head(vera));
        });
        wait("she sleeps by her door", 300, () -> SleepManager.isDreaming(vera.p));
        after(3, () -> Plane.enter(vera.p, HotelOpen.dreamer(vera)));
        wait("and goes out onto the plane", 300, () -> Plane.is(vera.p.getWorld()));
        after(3, () -> Dreamrift.LOG.info("SELFTEST note: she is on the plane at " + vera.p.getPos() + ", her bed at " + HotelOpen.head(vera).toShortString()));
        wait("not far from the place where it stands there is her door", 1200, () -> suite.doors.stream().anyMatch(h -> h.pos.equals(DOOR) && h.plane != null));
        // (where the clock is made to run fast one is there before the ground is awake, and what hangs there is not seen till then)
        wait("and what hangs on it can be seen", 600, () -> suite.doors.stream().anyMatch(h -> h.pos.equals(DOOR) && h.plane != null && OwnPlateEntity.on(Plane.world(OwnTest1.server()), h.plane) != null));
        after(3, () -> {
            BlockPos at = suite.doors.stream().filter(h -> h.pos.equals(DOOR)).findFirst().orElseThrow().plane;
            ServerWorld plane = Plane.world(OwnTest1.server());
            check("it is a door, " + at.subtract(DOOR).toShortString() + " from there: " + plane.getBlockState(at), plane.getBlockState(at).getBlock() instanceof DoorBlock && Math.abs(at.getX() - DOOR.getX()) <= 36 && Math.abs(at.getZ() - DOOR.getZ()) <= 36);
            check("with her number on it " + plane.getEntitiesByType(OwnThings.PLATE_ENTITY, e -> true).stream().map(e -> e.door().toShortString() + (e.isRemoved() ? " gone" : "") + " " + e.getPos()).toList(), OwnPlateEntity.on(plane, at) != null);
            OwnTest1.key(vera, OwnThings.KEY);
            OwnTest1.turn(vera, at);
        });
        until("it gives there as well", 300, () -> Gate.of(suite) != null && Gate.of(suite).open);
        walk(() -> vera, () -> suite.doors.stream().filter(h -> h.pos.equals(DOOR)).findFirst().orElseThrow().plane, true, "from the plane into her number");
        after(2, () -> OwnTest1.night(22995L));
        wait("at dawn she is on the plane again, or awake", 100, () -> !Own.is(vera.p.getWorld()));
        after(3, () -> {
            if (SleepManager.isAsleep(vera.p)) {
                SleepManager.wake(vera.p, SleepManager.Wake.SELF, 0.0F, null);
            }
        });
        after(4, () -> {
            check("and in the morning everything is where it belongs", !SleepManager.isAsleep(vera.p) && suite.visits().isEmpty() && vera.p.getWorld() == ow && vera.count(OwnThings.KEY) == 1);
            // the plate is taken down: the door on the plane goes with it
            HotelOpen.hold(vera, ItemStack.EMPTY);
            vera.stand(Vec3d.ofBottomCenter(DOOR.south(2)), 180.0F);
            vera.p.setSneaking(true);
            BlockPos at = suite.doors.stream().filter(h -> h.pos.equals(DOOR)).findFirst().orElseThrow().plane;
            Own.plateTouched(vera.p, OwnPlateEntity.on(ow, DOOR));
            vera.p.setSneaking(false);
            check("taken down, the plate is in the hand, and the door on the plane is none any more", suite.doors.size() == 1 && vera.count(OwnThings.PLATE) == 1 && at != null && Plane.world(OwnTest1.server()).getBlockState(at).isAir());
            OwnTest1.cost("the second sitting");
            vera.leaveGame();
            gleb.leaveGame();
        });
    }

    /** A place where one can stand now, and where in a number of this size something will be that one cannot stand in, or that would even smother one. */
    private static BlockPos soon(int size, boolean smothers) {
        int[] now = suite.walls(suite.laid), then = suite.walls(size);
        int y = suite.door().getY();
        for (BlockPos p : BlockPos.iterate(now[0] + 1, y, now[2] + 1, now[3] - 1, y, now[5] - 1)) {
            BlockState st = com.windykindy49.dreamrift.hotel.Plans.at(Fitters.plan(size), Fitters.decor(suite), p.getX() - then[0], y - then[1], p.getZ() - then[2]);
            if (st != null && Fitters.pieces(st, p).isEmpty() && (smothers ? st.shouldSuffocate(room(), p) : st.getCollisionShape(room(), p).getMax(Direction.Axis.Y) > 0.3)
                && room().getBlockState(p).isAir() && room().getBlockState(p.up()).isAir() && room().getBlockState(p.down()).isSideSolidFullSquare(room(), p.down(), Direction.UP)) {
                return p.toImmutable();
            }
        }
        throw new IllegalStateException("there is no such place in " + Suite.SIZE[suite.laid]);
    }

    /** What has been put there by hand stands where it stood; and round it there is a room without a hole in it. */
    private static void grown(String where) {
        BlockPos d = suite.door();
        check("what was built there stands where it stood, " + where, room().getBlockState(d.add(3, 0, 2)).isOf(Blocks.GOLD_BLOCK) && room().getBlockEntity(d.add(3, 0, 1)) instanceof ChestBlockEntity c && c.getStack(4).getCount() == 11
            && room().getBlockEntity(d.add(-1, 0, 3)) instanceof ChestBlockEntity e && e.getStack(0).getCount() == 4);
        int[] b = suite.shell(suite.laid), w = suite.walls(suite.laid);
        int holes = 0, old = 0;
        for (BlockPos p : BlockPos.iterate(b[0], b[1], b[2], b[3], b[4], b[5])) {
            boolean edge = p.getX() == b[0] || p.getX() == b[3] || p.getY() == b[1] || p.getY() == b[4] || p.getZ() == b[2] || p.getZ() == b[5];
            BlockState st = room().getBlockState(p);
            holes += edge && !st.isOf(OwnThings.SHELL) ? 1 : 0;
            old += !edge && st.isOf(OwnThings.SHELL) ? 1 : 0;
        }
        check("its walls are whole, and nothing is left of the old ones, " + where + " (" + holes + ", " + old + ")", holes == 0 && old == 0);
        int lamps = 0;
        for (BlockPos p : BlockPos.iterate(w[0], w[1], w[2], w[3], w[4], w[5])) {
            lamps += room().getBlockState(p).getLuminance() > 9 ? 1 : 0;
        }
        check("and it is lit (" + lamps + ")", lamps > 3);
    }
}
