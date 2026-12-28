package com.windykindy49.dreamrift.hotel.wing;

import static com.windykindy49.dreamrift.DevSelfTest.Y;
import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.ow;
import static com.windykindy49.dreamrift.DevSelfTest.until;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.entity.SleepingBodyEntity;
import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelBot;
import com.windykindy49.dreamrift.hotel.HotelGuest;
import com.windykindy49.dreamrift.hotel.HotelItems;
import com.windykindy49.dreamrift.hotel.HotelNet;
import com.windykindy49.dreamrift.hotel.HotelOpen;
import com.windykindy49.dreamrift.hotel.HotelState;
import com.windykindy49.dreamrift.hotel.Master;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.RoomDoor;
import com.windykindy49.dreamrift.hotel.Stash;
import com.windykindy49.dreamrift.hotel.block.Fittings;
import com.windykindy49.dreamrift.hotel.entity.HotelCatEntity;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.plane.PlaneField;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.SpawnRestriction;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.WorldSavePath;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** What is brought home from beyond the hundredth number: the parcels, the postcards, what lies behind the last of the doors that are not there, the cat; the guest book, the door in the river, and rooms out of a data pack. */
public final class WingTest2 {
    private static final BlockPos DOOR = new BlockPos(-120, Y, 96), WALL = new BlockPos(-120, Y + 1, 120), FAR = new BlockPos(-170, Y + 1, 150);
    private static HotelBot jonas, lotte;
    private static Room room;
    private static ThirteenCat cat;
    private static int life;
    private static String looked = "";
    private static RevolvingDoor door;
    private static Path pack;
    private static CompletableFuture<Void> read;
    private static List<String> packs;

    private WingTest2() {
    }

    private static MinecraftServer server() {
        return HotelOpen.server();
    }

    private static boolean done(HotelBot b, String deed) {
        return b.p.getAdvancementTracker().getProgress(server().getAdvancementLoader().get(Dreamrift.id("deeds/hotel/" + deed))).isDone();
    }

    private static void parcel(int number, Item what, int many) {
        HotelOpen.ride(() -> jonas, number);
        after(4, () -> {
            room = jonas.room();
            Room.Place at = room.spot("gift");
            check("after number " + number + " there is a parcel on the landing", at != null && room.world().getBlockState(at.pos()).isOf(WingThings.GIFT) && !room.world().getBlockState(at.pos()).get(Gifts.Parcel.OPEN));
            jonas.moveTo(HotelBot.beside(room.world(), jonas.p.getPos(), at.pos()), 0.0F, 0.0F);
            if (number == 300) {
                // (somebody whose pockets are full to the last)
                List<ItemStack> main = jonas.p.getInventory().main;
                List<Integer> filled = new ArrayList<>();
                for (int i = 0; i < main.size(); i++) {
                    if (main.get(i).isEmpty()) {
                        main.set(i, new ItemStack(Items.COBBLESTONE, 64));
                        filled.add(i);
                    }
                }
                jonas.use(at.pos());
                check("with full pockets one is told so, and it stays shut and waits", jonas.count(what) == 0 && !room.world().getBlockState(at.pos()).get(Gifts.Parcel.OPEN) && Gifts.due(HotelOpen.record(jonas), number)
                    && room.world().getEntitiesByClass(ItemEntity.class, new Box(at.pos()).expand(6.0), e -> e.getStack().isOf(what)).isEmpty());
                filled.forEach(i -> main.set(i, ItemStack.EMPTY));
            }
            jonas.use(at.pos());
            check("with " + many + " of what is due", jonas.count(what) == many);
            jonas.use(at.pos());
            check("and nothing else, however often one looks", jonas.count(what) == many && room.world().getBlockState(at.pos()).get(Gifts.Parcel.OPEN));
        });
    }

    /** The first card in what is hidden in a room. */
    private static Stash card(Room r, int n) {
        return r.stashes.values().stream().filter(s -> s.items.stream().anyMatch(i -> i.isOf(WingThings.POSTCARD) && Postcards.number(i) == n)).findFirst().orElse(null);
    }

    private static boolean use(HotelBot b, BlockPos on, Direction side) {
        return b.p.interactionManager.interactBlock(b.p, b.p.getWorld(), b.p.getMainHandStack(), Hand.MAIN_HAND, new BlockHitResult(on.toCenterPos().add(side.getOffsetX() * 0.5, 0.0, side.getOffsetZ() * 0.5), side, on, false)).isAccepted();
    }

    private static boolean open(BlockPos d) {
        return ow.getBlockState(d).get(DoorBlock.OPEN);
    }

    private static void shut(BlockPos d) {
        for (BlockPos p : new BlockPos[]{d, d.up()}) {
            ow.setBlockState(p, ow.getBlockState(p).with(DoorBlock.OPEN, false).with(DoorBlock.POWERED, false), 2);
        }
    }

    public static void script() {
        after(2, () -> {
            jonas = HotelOpen.guest("Jonas", true);
            WingTest1.veteran(jonas, 1310);
        });
        HotelOpen.checkIn(() -> jonas, "Jonas");
        after(2, () -> {
            HotelOpen.longer(jonas);
            Master.beat(jonas.p);
        });

        // ------------------------------------------------------------------------------------------------ parcels
        parcel(200, WingThings.CASE, 1);
        parcel(300, WingThings.VIEW, 2);
        parcel(500, WingThings.CHAIN, 2);
        after(1, () -> check("the ways of the staff are shut yet", !Wing.staff(jonas.p) && !done(jonas, "wing_gifts")));
        parcel(1000, WingThings.EXIT_ITEM, 2);
        after(1, () -> check("and open now, and all four are a deed", Wing.staff(jonas.p) && done(jonas, "wing_gifts") && done(jonas, "wing_1000") && Sonnik.knows(HotelOpen.dreamer(jonas), "wing_staff")));

        // ------------------------------------------------------------------------------------------------ a postcard to every floor
        after(2, () -> {
            HotelOpen.longer(jonas);
            // (beside somebody asleep one would have to go on tiptoe)
            int tries = 0;
            do {
                room = HotelOpen.behind(jonas, 1, Postcards::place);
            } while (room != null && room.plan.kind.equals("asleep") && ++tries < 12);
            check("on the first floor there is a room with the postcard of that floor (" + room + ")", room != null && card(room, 1) != null && room.stashes.values().stream().flatMap(s -> s.items.stream()).filter(i -> i.isOf(WingThings.POSTCARD)).count() == 1);
        });
        until("Jonas is in it", 60, () -> jonas.room() == room);
        after(3, () -> {
            Stash s = card(room, 1);
            Vec3d by = HotelBot.beside(room.world(), jonas.p.getPos(), s.pos);
            jonas.moveTo(by == null ? Vec3d.ofBottomCenter(s.pos.up()) : by, 0.0F, 0.0F);
            jonas.use(s.pos);
            looked = room.world().getBlockState(s.pos) + " at " + s.pos.toShortString() + ", from " + by + (s.opened ? ", opened" : ", shut");
        });
        // (where the clock is made to run fast one is in the room before the ground of it is awake, and what falls there is not seen till then)
        until("what was in it lies before him", 400, () -> jonas.gather() > 0 || jonas.count(WingThings.POSTCARD) > 0);
        after(12, () -> {
            jonas.gather();
            check("who looks has it (" + looked + "; he is at " + jonas.p.getPos() + " in " + jonas.room() + ", and has " + jonas.count(WingThings.POSTCARD) + ")", jonas.count(WingThings.POSTCARD) == 1);
            Room again = HotelOpen.behind(jonas, 1, Postcards::place);
            check("while he has it on him there is no other", again != null && card(again, 1) == null);
            HotelOpen.take(jonas, WingThings.POSTCARD);
            jonas.p.interactionManager.interactItem(jonas.p, jonas.p.getWorld(), jonas.p.getMainHandStack(), Hand.MAIN_HAND);
            check("used, it is held up to be read, and remembered", jonas.word("wing_card") != null && Postcards.has(HotelOpen.record(jonas), 1) && done(jonas, "wing_postcard") && Sonnik.knows(HotelOpen.dreamer(jonas), "wing_postcards"));
            jonas.p.getMainHandStack().decrement(1);
            again = HotelOpen.behind(jonas, 1, Postcards::place);
            check("and what one has read is not hidden again", again != null && card(again, 1) == null);
            for (int from : new int[]{11, 21, 31, 41, 51}) {
                int n = Postcards.floor(from);
                Room r = HotelOpen.behind(jonas, from, Postcards::place);
                check("the postcard of floor " + n + " lies in " + r, r != null && card(r, n) != null);
            }
            Room beyond = HotelOpen.behind(jonas, 101, l -> 101);
            check("and beyond the hundredth number there are none", Postcards.floor(101) == 0 && beyond.stashes.values().stream().noneMatch(s -> s.items.stream().anyMatch(i -> i.isOf(WingThings.POSTCARD))));
        });

        // ------------------------------------------------------------------------------------------------ number 1313
        after(2, () -> {
            HotelOpen.longer(jonas);
            check("he may not call a number of his own 13", com.windykindy49.dreamrift.hotel.own.OwnOpen.says(jonas.p, 13) == 0);
            room = HotelOpen.put(jonas, "twelve_last", 1311);
        });
        until("the corridor behind number 1312", 60, () -> jonas.room() == room);
        after(200, () -> check("one has to stand still for a while", !((LastRoom)room.kind).open()));
        until("then there is a door", 120, () -> ((LastRoom)room.kind).open());
        after(12, () -> {
            RoomDoor d = room.doors.stream().filter(x -> x.role == RoomDoor.Role.SIDE).findFirst().orElseThrow();
            check("it says 1313 (" + d.number + ")", d.number.equals("1313"));
            jonas.then("goes in", 1, () -> true);
            jonas.go("to the door that is not there", 400, () -> Vec3d.ofBottomCenter(d.pos.offset(d.facing.getOpposite())));
            jonas.now("opens it", () -> jonas.use(d.pos.up()));
            jonas.rest(6);
            jonas.go("through it", 200, () -> Vec3d.ofBottomCenter(d.pos.offset(d.facing, 2)));
        });
        HotelOpen.done(() -> jonas, "into the room that is not there", 900);
        after(3, () -> {
            check("he has been in number 1313", Wing.livesInThirteen(jonas.p) && done(jonas, "wing_1313") && Sonnik.knows(HotelOpen.dreamer(jonas), "wing_thirteen"));
            check("and may have 13 for his own", com.windykindy49.dreamrift.hotel.own.OwnOpen.says(jonas.p, 13) == 1);
            BlockPos at = room.spot("curio").pos();
            Vec3d by = HotelBot.beside(room.world(), jonas.p.getPos(), at.down());
            jonas.moveTo(by == null ? jonas.p.getPos() : by, 0.0F, 0.0F);
            jonas.use(at.down());
            check("on the table lie the last postcard and a tag", jonas.count(WingThings.TAG) == 1 && jonas.count(WingThings.POSTCARD) == 1 && Postcards.number(HotelOpen.take(jonas, WingThings.POSTCARD)) == Postcards.LAST);
            jonas.use(at.down());
            check("each of them once", jonas.count(WingThings.TAG) == 1);
            HotelCatEntity sleeper = HotelCatEntity.in(room);
            check("a cat sleeps on the bed", sleeper != null && sleeper.state() == HotelCatEntity.SLEEPS);
            HotelOpen.take(jonas, WingThings.TAG);
            jonas.p.interact(sleeper, Hand.MAIN_HAND);
            check("he lets the tag be hung on his collar", jonas.count(WingThings.TAG) == 0 && HotelOpen.record(jonas).raw().getBoolean("wingCat") && done(jonas, "wing_cat"));
            for (int n = 2; n <= Postcards.ALL; n++) {
                Postcards.read(jonas.p, n);
            }
            check("whoever has read all eleven has read the whole of it", Postcards.read(HotelOpen.record(jonas)) == Postcards.ALL && done(jonas, "wing_postcards"));
            jonas.p.getInventory().insertStack(new ItemStack(HotelItems.TIP, 3));
        });

        // ------------------------------------------------------------------------------------------------ the guest book
        after(2, () -> {
            HotelState.Line line = HotelState.of(server()).line(jonas.p.getUuid());
            GuestBook.sign(jonas.p, "  The bed is good. The clock is not.  ");
            check("what a guest writes is kept as they have written it", line.words.equals("The bed is good. The clock is not.") && done(jonas, "wing_book"));
            GuestBook.sign(jonas.p, "x".repeat(300));
            check("as far as there is room for it", line.words.length() == GuestBook.LETTERS);
            HotelNet.openBook(jonas.p);
            PacketByteBuf b = jonas.word("hotel_book");
            String own = b.readString();
            int ever = b.readVarInt();
            boolean first = b.readVarInt() == 1 && !b.readString().isEmpty() && b.readVarInt() >= 1 && b.readByte() >= 0;
            check("the book lies open: his words, and " + ever + " of those who have been farthest", own.equals(line.words) && ever > 0 && ever <= GuestBook.LINES && first);
            check("a word of the server takes it out again", GuestBook.erase(server(), "jonas") == 1 && line.words.isEmpty() && GuestBook.erase(server(), "jonas") == 0);
        });
        HotelOpen.checkOut(() -> jonas);
        after(3, () -> {
            check("all that he was given has come home", jonas.count(WingThings.CASE) == 1 && jonas.count(WingThings.VIEW) == 2 && jonas.count(WingThings.CHAIN) == 2 && jonas.count(WingThings.EXIT_ITEM) == 2 && jonas.count(WingThings.POSTCARD) == 1);
        });

        // ------------------------------------------------------------------------------------------------ the cat
        after(2, () -> {
            com.windykindy49.dreamrift.DevSelfTest.day();
            jonas.p.clearStatusEffects();
        });
        until("in the morning the cat is there", 120, () -> ThirteenCat.loaded().stream().anyMatch(c -> jonas.p.getUuid().equals(c.owner()) && c.getWorld() == ow));
        after(3, () -> {
            cat = ThirteenCat.loaded().stream().filter(c -> jonas.p.getUuid().equals(c.owner())).findFirst().orElseThrow();
            check("beside whoever he belongs to", cat.distanceTo(jonas.p) < 5.0F && cat.follows(jonas.p));
            check("nothing hurts him", !cat.damage(ow.getDamageSources().playerAttack(jonas.p), 50.0F) && cat.isAlive());
            jonas.stand(jonas.p.getPos().add(0.0, 0.0, 26.0), 0.0F);
        });
        until("he comes along", 300, () -> cat.distanceTo(jonas.p) < 8.0F);
        after(2, () -> {
            HotelOpen.hold(jonas, ItemStack.EMPTY);
            jonas.p.interact(cat, Hand.MAIN_HAND);
            check("told to, he stays", !cat.follows(jonas.p));
        });
        until("and after a while he sleeps", 320, () -> cat.state() == HotelCatEntity.SLEEPS);
        after(2, () -> {
            HotelOpen.home(jonas);
            com.windykindy49.dreamrift.DevSelfTest.night();
            ow.setTimeOfDay(ow.getTimeOfDay() + 4000L);
        });
        // (how dark it is outside is reckoned once a tick, and at nightfall it is not dark enough yet)
        after(4, () -> {
            BlockPos near = cat.getBlockPos().add(9, 0, 3), there = cat.getBlockPos().add(60, 0, 3);
            // (not where the lamps of an earlier check still burn)
            for (int k = 0; k < 8 && ow.getLightLevel(net.minecraft.world.LightType.BLOCK, there) > 0; k++) {
                there = there.add(6, 0, 0);
            }
            BlockPos far = there;
            for (BlockPos p : new BlockPos[]{near, far}) {
                ow.setBlockState(p.down(), Blocks.STONE.getDefaultState());
                ow.setBlockState(p, Blocks.AIR.getDefaultState());
            }
            int a = 0, b = 0;
            for (int i = 0; i < 400; i++) {
                a += SpawnRestriction.canSpawn(EntityType.ZOMBIE, ow, SpawnReason.NATURAL, near, ow.random) ? 1 : 0;
                b += SpawnRestriction.canSpawn(EntityType.ZOMBIE, ow, SpawnReason.NATURAL, far, ow.random) ? 1 : 0;
            }
            Dreamrift.LOG.info("SELFTEST note: he sleeps at " + cat.getBlockPos().toShortString() + "; far from him at " + far.toShortString() + " it is " + ow.getDifficulty() + ", " + ow.getTimeOfDay() % 24000L + ", darker by " + ow.getAmbientDarkness() + ", sky "
                + ow.getLightLevel(net.minecraft.world.LightType.SKY, far) + ", lamps " + ow.getLightLevel(net.minecraft.world.LightType.BLOCK, far) + ", all " + ow.getLightLevel(far) + ", on " + ow.getBlockState(far.down()) + ", cats " + ThirteenCat.loaded().stream().map(c -> c.getBlockPos().toShortString() + "/" + c.state()).toList());
            check("where he sleeps nothing comes out of the dark (" + a + ")", a == 0 && ThirteenCat.guards(ow, near));
            check("and elsewhere it does (" + b + ")", b > 0 && !ThirteenCat.guards(ow, far));
            jonas.stand(cat.getPos().add(2.0, 0.0, 0.0), 90.0F);
            jonas.p.interact(cat, Hand.MAIN_HAND);
            check("touched again, he comes along", cat.follows(jonas.p) || cat.state() == HotelCatEntity.SLEEPS);
            HotelOpen.home(jonas);
            cat.refreshPositionAndAngles(jonas.p.getX() + 2.0, jonas.p.getY(), jonas.p.getZ(), 0.0F, 0.0F);
            jonas.p.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            jonas.p.trySleep(HotelOpen.head(jonas));
        });
        until("Jonas dreams", 300, () -> SleepManager.isDreaming(jonas.p) && jonas.p.getWorld() != ow);
        after(5, () -> {
            SleepingBodyEntity body = SleepManager.body(jonas.p.getUuid());
            check("the cat is asleep on his feet (" + (body == null ? "" : cat.getPos().subtract(body.getPos())) + ")", body != null && cat.state() == HotelCatEntity.SLEEPS && cat.squaredDistanceTo(body) < 3.0 && ThirteenCat.guards(ow, body.getBlockPos()));
            ZombieEntity z = EntityType.ZOMBIE.create(ow);
            z.refreshPositionAndAngles(body.getX() + 7.0, body.getY(), body.getZ() + 3.0, 0.0F, 0.0F);
            z.setAiDisabled(true);
            ow.spawnEntity(z);
            Dreamrift.LOG.info("SELFTEST note: a zombie stands seven blocks from the bed");
        });
        until("what comes near all the same he hisses at", 260, () -> cat.state() == HotelCatEntity.HISSES);
        after(40, () -> {
            check("and lies down again", cat.state() == HotelCatEntity.SLEEPS || cat.state() == HotelCatEntity.HISSES);
            ow.getEntitiesByClass(ZombieEntity.class, new Box(cat.getBlockPos()).expand(16.0), z -> true).forEach(net.minecraft.entity.Entity::discard);
        });

        // ------------------------------------------------------------------------------------------------ the door in the river
        after(2, () -> Plane.enter(jonas.p, HotelOpen.dreamer(jonas)));
        until("Jonas is on the plane", 300, () -> Plane.is(jonas.p.getWorld()));
        after(5, () -> {
            int[] at = WingOpen.stream(jonas.p.getBlockX(), jonas.p.getBlockZ());
            check("there is a wide river somewhere (" + (at == null ? "none" : at[0] + ", " + at[1]) + ")", at != null);
            jonas.p.networkHandler.requestTeleport(at[0] + 0.5, PlaneField.fallBelow(at[0], at[1]) + 90.0, at[1] + 0.5, 0.0F, 0.0F);
            jonas.p.changeGameMode(net.minecraft.world.GameMode.CREATIVE);
            jonas.p.getAbilities().flying = true;
        });
        until("the river is there under him", 400, () -> {
            BlockPos top = jonas.p.getWorld().getTopPosition(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, jonas.p.getBlockPos());
            if (top.getY() <= jonas.p.getWorld().getBottomY() + 1) {
                return false;
            }
            jonas.p.networkHandler.requestTeleport(jonas.p.getX(), top.getY() + 0.1, jonas.p.getZ(), 0.0F, 0.0F);
            // (it is by the packets of a game that the ground about a player follows them, and here is no game)
            jonas.p.getServerWorld().getChunkManager().updatePosition(jonas.p);
            return true;
        });
        until("a door comes up out of it", 200, () -> {
            door = door != null && !door.isRemoved() ? door : RevolvingDoor.rise(jonas.p);
            return door != null;
        });
        // (nothing moves on ground that has only just been laid before all that lies round it is laid too: where the clock is made to run fast that takes many ticks)
        until("it stands, and turns", 4000, () -> door.state() == RevolvingDoor.TURNS);
        after(2, () -> {
            jonas.p.changeGameMode(net.minecraft.world.GameMode.SURVIVAL);
            jonas.stand(door.getPos().add(0.0, 0.0, 2.2), 180.0F);
        });
        after(60, () -> {
            check("it takes nobody in who only stands by it", Plane.is(jonas.p.getWorld()) && SleepManager.isDreaming(jonas.p));
            check("whoever has seen it reads of it", Sonnik.knows(HotelOpen.dreamer(jonas), "wing_door"));
            jonas.p.interact(door, Hand.MAIN_HAND);
        });
        until("whoever pushes is in the lobby", 200, () -> Hotel.is(jonas.p.getWorld()) && jonas.room() != null && jonas.room().number == 0);
        after(3, () -> check("without a card and without a deposit", done(jonas, "wing_door") && HotelOpen.record(jonas).deposit() == 0 && jonas.lodger() != null));

        // ------------------------------------------------------------------------------------------------ a data pack
        after(2, () -> {
            pack = server().getSavePath(WorldSavePath.DATAPACKS).resolve("hotel_rooms");
            check("the example out of the README is put into the world", unpack());
            packs = new ArrayList<>(server().getDataPackManager().getEnabledNames());
            server().getDataPackManager().scanPacks();
            List<String> all = new ArrayList<>(packs);
            all.add("file/hotel_rooms");
            read = server().reloadResources(all);
        });
        until("the data packs are read anew", 4000, () -> read.isDone());
        after(3, () -> {
            check("two rooms more, and nobody has a word of complaint " + HotelOpen.troubles(), !read.isCompletedExceptionally() && HotelOpen.plans().stream().filter(p -> p.id.getNamespace().equals("mypack")).count() == 2 && HotelOpen.troubles().isEmpty());
            judged();
            HotelOpen.longer(jonas);
            check("the next door can be had to lead into one of them", HotelOpen.next(jonas, "mypack:cabin"));
            jonas.onUntil("behind the first door", 3000, () -> jonas.room() != null && jonas.room().number == 1);
        });
        HotelOpen.done(() -> jonas, "through the first door", 3000);
        after(12, () -> {
            room = jonas.room();
            ServerWorld w = room.world();
            check("there is the cabin", room.plan.name().equals("mypack:cabin"));
            int paper = 0, marks = 0, words = 0;
            BlockPos chest = null;
            for (BlockPos p : BlockPos.iterate(room.at, room.at.add(room.plan.sx - 1, room.plan.sy - 1, room.plan.sz - 1))) {
                BlockState st = w.getBlockState(p);
                paper += st.getBlock() instanceof Fittings.Wallpaper ? 1 : 0;
                marks += st.isOf(Blocks.STRUCTURE_BLOCK) || st.isOf(Blocks.WHITE_WOOL) ? 1 : 0;
                words += w.getBlockEntity(p) instanceof SignBlockEntity s && s.getFrontText().getMessage(1, false).getString().equals("Knock") ? 1 : 0;
                chest = st.isOf(Blocks.CHEST) ? p.toImmutable() : chest;
            }
            check("papered as the rest of the floor is (" + paper + "), without a mark of its maker (" + marks + ")", paper > 40 && marks == 0);
            check("the sign says what was written on it, and the clock hangs in its frame", words == 1 && w.getEntitiesByClass(ItemFrameEntity.class, room.space(), f -> f.getHeldItemStack().isOf(Items.CLOCK)).size() == 1);
            check("chest and barrel are looked through like any drawer", chest != null && room.stashes.containsKey(chest) && room.stashes.size() == 2 && room.stashes.values().stream().anyMatch(s -> s.items.stream().anyMatch(i -> i.isOf(Items.SWEET_BERRIES) && i.getCount() == 5)));
            List<ItemStack> in = new ArrayList<>(room.stashes.get(chest).items);
            jonas.moveTo(HotelBot.beside(w, jonas.p.getPos(), chest), 0.0F, 0.0F);
            jonas.use(chest);
            check("what was in it lies about (" + in.size() + ")", room.stashes.get(chest).opened && w.getEntitiesByClass(ItemEntity.class, room.space(), e -> true).size() >= Math.min(1, in.size()));
            jonas.onUntil("out of the cabin", 3000, () -> jonas.room() != null && jonas.room().number == 2);
        });
        HotelOpen.done(() -> jonas, "through the cabin by its other door", 3000);
        after(2, () -> check("then the closet", HotelOpen.next(jonas, "mypack:closet")));
        after(1, () -> jonas.onUntil("on", 6000, () -> jonas.room() != null && jonas.room().number == 3));
        HotelOpen.done(() -> jonas, "into the closet", 6000);
        after(1, () -> {
            check("it is the closet (" + jonas.room() + ")", jonas.room().plan.name().equals("mypack:closet"));
            jonas.onUntil("on", 6000, () -> jonas.room() != null && jonas.room().number == 4);
        });
        HotelOpen.done(() -> jonas, "and on through it", 6000);
        HotelOpen.checkOut(() -> jonas);
        until("the whole hotel is taken down", 4000, HotelOpen::clean);
        after(1, () -> {
            check("nothing of the cabin is left hanging in the air", HotelOpen.hotel().getEntitiesByClass(ItemFrameEntity.class, new Box(-30000, 0, -30000, 30000, 256, 30000), e -> true).isEmpty());
            // (somebody puts a lobby of their own in the place of the one there is, and it cannot be read; and another room, and it cannot stand)
            check("two crooked rooms come under the names of two of the house", crooked("lobby", "{\"kind\": \"lobby\", \"size\": \"large\"}") && crooked("service", "{\"kind\": \"plain\", \"args\": {\"staff\": \"bellhop\"}, \"size\": [1, 1, 1], \"palette\": {}, \"layers\": [[\" \"]]}"));
            List<String> all = new ArrayList<>(packs);
            all.add("file/" + pack.getFileName());
            read = server().reloadResources(all);
        });
        until("the data packs are read once more", 4000, () -> read.isDone());
        after(1, () -> {
            check("both are told of, and what they were to take the place of stands there still " + HotelOpen.troubles(), !read.isCompletedExceptionally() && HotelOpen.troubles().stream().anyMatch(t -> t.startsWith("dreamrift:lobby")) && HotelOpen.troubles().stream().anyMatch(t -> t.startsWith("dreamrift:service"))
                && HotelOpen.plans().stream().filter(p -> p.id.equals(Dreamrift.id("lobby")) && p.sx > 5 || p.id.equals(Dreamrift.id("service")) && p.sx > 1).count() == 2);
            read = server().reloadResources(packs);
        });
        until("the data packs are what they were", 4000, () -> read.isDone());
        after(1, () -> {
            unpacked();
            check("and the rooms with them", HotelOpen.plans().stream().noneMatch(p -> p.id.getNamespace().equals("mypack")) && HotelOpen.troubles().isEmpty());
        });

        // ------------------------------------------------------------------------------------------------ at home: the case
        after(2, () -> {
            com.windykindy49.dreamrift.DevSelfTest.day();
            HotelOpen.home(jonas);
            lotte = HotelOpen.guest("Lotte", false);
            HotelGuest g = HotelOpen.record(jonas);
            List<ItemStack> all = new ArrayList<>(g.store());
            all.set(0, new ItemStack(Items.DIAMOND, 5));
            g.setStore(all);
            HotelOpen.take(jonas, WingThings.CASE);
            jonas.p.interactionManager.interactItem(jonas.p, ow, jonas.p.getMainHandStack(), Hand.MAIN_HAND);
            check("in the case there is what lies in the cloakroom", jonas.p.currentScreenHandler.getSlot(0).getStack().isOf(Items.DIAMOND) && jonas.p.currentScreenHandler.getSlot(0).getStack().getCount() == 5 && done(jonas, "wing_case"));
            jonas.p.currentScreenHandler.onSlotClick(0, 0, SlotActionType.QUICK_MOVE, jonas.p);
            check("taken out here, it does not lie there any more", jonas.count(Items.DIAMOND) == 5 && HotelOpen.record(jonas).store().get(0).isEmpty());
            int rows = jonas.p.currentScreenHandler.slots.size() - 36;
            jonas.p.currentScreenHandler.onSlotClick(3, slot(jonas, Items.DIAMOND), SlotActionType.SWAP, jonas.p);
            for (int i = rows; i < rows + 36; i++) {
                if (jonas.p.currentScreenHandler.getSlot(i).getStack().isOf(Items.DIAMOND)) {
                    jonas.p.currentScreenHandler.onSlotClick(i, 0, SlotActionType.QUICK_MOVE, jonas.p);
                }
            }
            int there = HotelOpen.record(jonas).store().stream().filter(s -> s.isOf(Items.DIAMOND)).mapToInt(ItemStack::getCount).sum();
            check("and put in, it lies there and not here: " + jonas.count(Items.DIAMOND) + ", " + there, jonas.count(Items.DIAMOND) == 0 && there == 5);
            // (while the case stands open somebody of the house hangs something up)
            List<ItemStack> now = new ArrayList<>(HotelOpen.record(jonas).store());
            now.set(rows - 1, new ItemStack(Items.GOLD_INGOT, 2));
            HotelOpen.record(jonas).setStore(now);
            jonas.p.closeHandledScreen();
            check("and what has been hung there meanwhile is there when it is shut", HotelOpen.record(jonas).store().get(rows - 1).getCount() == 2 && HotelOpen.record(jonas).store().stream().filter(s -> s.isOf(Items.DIAMOND)).mapToInt(ItemStack::getCount).sum() == 5);
            HotelOpen.hold(lotte, new ItemStack(WingThings.CASE));
            lotte.p.interactionManager.interactItem(lotte.p, ow, lotte.p.getMainHandStack(), Hand.MAIN_HAND);
            boolean empty = true;
            for (int i = 0; i < lotte.p.currentScreenHandler.slots.size() - 36; i++) {
                empty &= lotte.p.currentScreenHandler.getSlot(i).getStack().isEmpty();
            }
            check("somebody else finds nothing of his in it", empty);
            lotte.p.closeHandledScreen();
        });

        // ------------------------------------------------------------------------------------------------ the chain
        after(2, () -> {
            for (BlockPos p : BlockPos.iterate(DOOR.add(-5, -1, -5), DOOR.add(5, 5, 5))) {
                ow.setBlockState(p, p.getY() == Y - 1 ? Blocks.STONE.getDefaultState() : p.getZ() == DOOR.getZ() && Math.abs(p.getX() - DOOR.getX()) < 4 && p.getY() < Y + 4 ? Blocks.OAK_PLANKS.getDefaultState() : Blocks.AIR.getDefaultState());
            }
            BlockState st = Blocks.SPRUCE_DOOR.getDefaultState().with(DoorBlock.FACING, Direction.NORTH);
            ow.setBlockState(DOOR, st.with(DoorBlock.HALF, DoubleBlockHalf.LOWER), 2);
            ow.setBlockState(DOOR.up(), st.with(DoorBlock.HALF, DoubleBlockHalf.UPPER), 2);
            jonas.stand(Vec3d.ofBottomCenter(DOOR.south(2)), 180.0F);
            lotte.stand(Vec3d.ofBottomCenter(DOOR.north(2)), 0.0F);
            HotelOpen.take(jonas, WingThings.CHAIN);
            use(jonas, DOOR.up(), Direction.SOUTH);
            check("a chain is hung on a door from within", ChainEntity.on(ow, DOOR) != null && jonas.count(WingThings.CHAIN) == 1 && ChainEntity.on(ow, DOOR).side() == Direction.SOUTH && done(jonas, "wing_chain"));
            HotelOpen.hold(lotte, ItemStack.EMPTY);
            use(lotte, DOOR, Direction.NORTH);
            check("from the other side it does not open", !open(DOOR));
            VillagerEntity v = EntityType.VILLAGER.create(ow);
            v.refreshPositionAndAngles(DOOR.getX() + 0.5, Y, DOOR.getZ() - 1.2, 0.0F, 0.0F);
            ((DoorBlock)Blocks.SPRUCE_DOOR).setOpen(v, ow, ow.getBlockState(DOOR), DOOR, true);
            check("nor to a villager", !open(DOOR));
            ow.setBlockState(DOOR.add(1, 0, 0), Blocks.REDSTONE_BLOCK.getDefaultState());
            check("nor to redstone", !open(DOOR) && !open(DOOR.up()));
            ow.setBlockState(DOOR.add(1, 0, 0), Blocks.OAK_PLANKS.getDefaultState());
            check("nor when that is gone again", !open(DOOR) && !ow.getBlockState(DOOR).get(DoorBlock.POWERED));
            HotelOpen.hold(jonas, ItemStack.EMPTY);
            use(jonas, DOOR, Direction.SOUTH);
            check("from within it opens as it always did", open(DOOR));
            shut(DOOR);
            v.refreshPositionAndAngles(DOOR.getX() + 0.5, Y, DOOR.getZ() + 1.8, 0.0F, 0.0F);
            ((DoorBlock)Blocks.SPRUCE_DOOR).setOpen(v, ow, ow.getBlockState(DOOR), DOOR, true);
            check("and to a villager within", open(DOOR));
            v.discard();
            shut(DOOR);
            lotte.p.interact(ChainEntity.on(ow, DOOR), Hand.MAIN_HAND);
            check("nobody takes it down from without", ChainEntity.on(ow, DOOR) != null);
            jonas.p.interact(ChainEntity.on(ow, DOOR), Hand.MAIN_HAND);
            check("from within one touch is enough", ChainEntity.on(ow, DOOR) == null && jonas.count(WingThings.CHAIN) == 2);
            HotelOpen.take(jonas, WingThings.CHAIN);
            use(jonas, DOOR.up(), Direction.SOUTH);
            lotte.p.interactionManager.tryBreakBlock(DOOR);
        });
        after(14, () -> {
            check("it does not keep anybody from breaking the door in; then it lies there", ChainEntity.on(ow, DOOR) == null && ow.getEntitiesByClass(ItemEntity.class, new Box(DOOR).expand(5.0), e -> e.getStack().isOf(WingThings.CHAIN)).stream().mapToInt(e -> e.getStack().getCount()).sum()
                + jonas.count(WingThings.CHAIN) - 1 + lotte.count(WingThings.CHAIN) == 1);

            // ---------------------------------------------------------------------------------------- two windows
            for (BlockPos w : new BlockPos[]{WALL, FAR}) {
                ow.getChunk(w);
                for (BlockPos p : BlockPos.iterate(w.add(-4, -2, 0), w.add(4, 5, 8))) {
                    ow.setBlockState(p, p.getZ() == w.getZ() ? Blocks.STONE_BRICKS.getDefaultState() : p.getY() == w.getY() - 2 ? Blocks.STONE.getDefaultState() : Blocks.AIR.getDefaultState());
                }
            }
            ow.setBlockState(FAR.add(1, 0, 6), Blocks.GOLD_BLOCK.getDefaultState());
            jonas.stand(Vec3d.ofBottomCenter(WALL.add(0, -1, 3)), 180.0F);
            HotelOpen.take(jonas, WingThings.VIEW);
            check("a window with a view is hung on a wall", use(jonas, WALL, Direction.SOUTH) && ow.getEntitiesByClass(ViewEntity.class, new Box(WALL).expand(2.0), e -> true).size() == 1 && !done(jonas, "wing_view"));
            jonas.stand(Vec3d.ofBottomCenter(FAR.add(0, -1, 3)), 180.0F);
            HotelOpen.take(jonas, WingThings.VIEW);
            check("and the other of the pair somewhere else", use(jonas, FAR, Direction.SOUTH) && done(jonas, "wing_view") && jonas.count(WingThings.VIEW) == 0);
            ViewEntity a = ow.getEntitiesByClass(ViewEntity.class, new Box(WALL).expand(2.0), e -> true).get(0), b = ow.getEntitiesByClass(ViewEntity.class, new Box(FAR).expand(2.0), e -> true).get(0);
            check("they know one another", a.pair() == b.pair() && a.side() != b.side());
            jonas.heard.remove("own_sight");
            jonas.stand(Vec3d.ofBottomCenter(WALL.add(0, -1, 3)), 180.0F);
        });
        until("whoever stands before the one is shown what is before the other", 200, () -> ow.getEntitiesByClass(ViewEntity.class, new Box(WALL).expand(2.0), e -> true).get(0).shows() != 0 && jonas.word("own_sight") != null);
        after(2, () -> {
            // (what has been seen last is good for as long as this takes)
            ViewEntity.FRESH = 100000;
            jonas.heard.remove("own_sight");
            jonas.stand(Vec3d.ofBottomCenter(WALL.add(110, -1, 3)), 180.0F);
        });
        after(10, () -> jonas.stand(Vec3d.ofBottomCenter(WALL.add(0, -1, 3)), 180.0F));
        until("whoever has been away and comes back sees in it what they saw, though nobody has looked anew", 80, () -> jonas.word("own_sight") != null);
        after(2, () -> {
            ViewEntity.FRESH = 200;
            Dreamrift.LOG.info("SELFTEST note: a look through a window with a view weighs " + jonas.heard.get("own_sight").stream().mapToInt(x -> x.length).sum() / 1024 + " KB");
            ViewEntity a = ow.getEntitiesByClass(ViewEntity.class, new Box(WALL).expand(2.0), e -> true).get(0);
            int pair = a.pair();
            a.damage(ow.getDamageSources().playerAttack(jonas.p), 1.0F);
            List<ItemEntity> lies = ow.getEntitiesByClass(ItemEntity.class, new Box(WALL).expand(4.0), e -> e.getStack().isOf(WingThings.VIEW));
            check("struck off the wall, it lies there and still belongs to the other", a.isRemoved() && lies.size() == 1 && lies.get(0).getStack().getNbt().getInt("Pair") == pair);
            lies.forEach(net.minecraft.entity.Entity::discard);
            ow.getEntitiesByClass(ViewEntity.class, new Box(FAR).expand(2.0), e -> true).forEach(net.minecraft.entity.Entity::discard);
        });

        // ------------------------------------------------------------------------------------------------ a cat that has been told to stay
        after(2, () -> {
            com.windykindy49.dreamrift.DevSelfTest.day();
            ThirteenCat.loaded().forEach(net.minecraft.entity.Entity::discard);
            HotelOpen.record(jonas).raw().putLong("wingCatDay", Math.floorDiv(ow.getTimeOfDay() + 1000L, 24000L));
            cat = ThirteenCat.come(jonas.p, HotelOpen.record(jonas).raw());
            cat.setCustomName(net.minecraft.text.Text.literal("Dreizehn"));
            HotelOpen.hold(jonas, ItemStack.EMPTY);
            jonas.p.interact(cat, Hand.MAIN_HAND);
        });
        after(25, () -> {
            net.minecraft.nbt.NbtCompound raw = HotelOpen.record(jonas).raw(), at = raw.getCompound("wingCatAt").copy();
            check("where he has been told to stay is written down (" + at + ")", BlockPos.fromLong(at.getLong("Pos")).isWithinDistance(cat.getPos(), 2.0) && ThirteenCat.waits(server(), raw, jonas.p.getUuid()));
            life = raw.getInt("wingCatLife");
            cat.discard();
            check("and struck out if he is not there any more", raw.getCompound("wingCatAt").isEmpty() && !ThirteenCat.waits(server(), raw, jonas.p.getUuid()));
            // (as if he lay asleep at the other end of the world, where nobody is)
            at.putLong("Pos", new BlockPos(90000, Y, 90000).asLong());
            raw.put("wingCatAt", at);
            raw.remove("wingCatDay");
        });
        after(45, () -> {
            net.minecraft.nbt.NbtCompound raw = HotelOpen.record(jonas).raw();
            check("told to stay, he stays, though his own wake far from him", raw.contains("wingCatDay") && raw.getInt("wingCatLife") == life);
            raw.getCompound("wingCatAt").putLong("Pos", jonas.p.getBlockPos().asLong());
            raw.remove("wingCatDay");
        });
        until("if he is not where he should be he has got lost, and is there in the morning", 60, () -> HotelOpen.record(jonas).raw().getInt("wingCatLife") == life + 1);
        after(2, () -> {
            check("and is called what he was called", ThirteenCat.loaded().stream().anyMatch(c -> jonas.p.getUuid().equals(c.owner()) && c.hasCustomName() && c.getCustomName().getString().equals("Dreizehn")));
            ThirteenCat.loaded().forEach(net.minecraft.entity.Entity::discard);
            jonas.leaveGame();
            lotte.leaveGame();
        });
    }

    private static int slot(HotelBot b, Item item) {
        for (int i = 0; i < 9; i++) {
            if (b.p.getInventory().getStack(i).isOf(item)) {
                return i;
            }
        }
        return 0;
    }

    // ------------------------------------------------------------------------------------------------ rooms out of a data pack

    private static final String[] FILES = {"pack.mcmeta", "data/mypack/dreamrift_hotel_rooms/cabin.json", "data/mypack/dreamrift_hotel_rooms/closet.json", "data/mypack/structures/cabin.nbt"};

    private static boolean unpack() {
        try {
            for (String f : FILES) {
                Path to = pack.resolve(f);
                Files.createDirectories(to.getParent());
                try (InputStream in = WingTest2.class.getResourceAsStream("/data/dreamrift_test/pack/" + f)) {
                    if (in == null) {
                        return false;
                    }
                    Files.write(to, in.readAllBytes());
                }
            }
            return true;
        } catch (IOException e) {
            Dreamrift.LOG.error("SELFTEST note: " + e);
            return false;
        }
    }

    /** Puts a room of our own making into the pack, under the name of one of the mod's. */
    private static boolean crooked(String name, String file) {
        try {
            Path to = pack.resolve("data/dreamrift/dreamrift_hotel_rooms/" + name + ".json");
            Files.createDirectories(to.getParent());
            Files.writeString(to, file);
            return true;
        } catch (IOException e) {
            Dreamrift.LOG.error("SELFTEST note: " + e);
            return false;
        }
    }

    private static void unpacked() {
        try (java.util.stream.Stream<Path> all = Files.walk(pack)) {
            for (Path p : all.sorted(java.util.Comparator.reverseOrder()).toList()) {
                Files.delete(p);
            }
        } catch (IOException e) {
            Dreamrift.LOG.error("SELFTEST note: " + e);
        }
    }

    private static void says(String what, String file, String expected) {
        List<String> said = HotelOpen.judged("mypack:trial", file);
        check(what + ": " + said, said.stream().anyMatch(s -> s.contains(expected)));
    }

    /** What whoever writes a room is told of their mistakes. */
    private static void judged() {
        String good = "{\"numbers\": [1, 20], \"size\": [3, 4, 3], \"palette\": {\"#\": \"minecraft:stone\"}, \"spots\": [[\"in\", 1, 1, 0], [\"out\", 1, 1, 2]], \"layers\": [[\"###\", \"###\", \"###\"], [\"# #\", \"# #\", \"# #\"], [\"# #\", \"# #\", \"# #\"], [\"###\", \"###\", \"###\"]]}";
        List<String> said = HotelOpen.judged("mypack:trial", good);
        check("of a room that is in order nothing is said " + said, said.isEmpty());
        says("a field nobody reads", good.replace("numbers", "nubmers"), "there is no field \"nubmers\"");
        says("a structure that is not there", "{\"structure\": \"mypack:nowhere\", \"numbers\": [1, 20]}", "there is no structure mypack:nowhere (data/mypack/structures/nowhere.nbt)");
        says("a row too short", good.replaceFirst("\"# #\"", "\"##\""), "row 0 of layer 1 is 2 long, not 3");
        says("a letter that means nothing", good.replaceFirst("\"# #\"", "\"#?#\""), "'?' in row 0 of layer 1 is not in the palette");
        says("a block there is none of", good.replace("minecraft:stone", "minecraft:stoan"), "there is no block \"minecraft:stoan\"");
        says("no way in", good.replace("\"in\"", "\"inn\""), "it has no spot \"in\"");
        says("a way on in the middle of the room", good.replace("[\"out\", 1, 1, 2]", "[\"out\", 1, 1, 1]"), "it has to be in the far wall, where z is 2");
        says("a door that is walled up", good.replace("\"# #\", \"# #\", \"# #\"], [\"###\"", "\"###\", \"# #\", \"# #\"], [\"###\""), "needs a gap one block wide and two high; there is minecraft:stone at 1 2 0");
        says("a wall across the room", good.replace("[[\"###\", \"###\", \"###\"], [\"# #\", \"# #\", \"# #\"]", "[[\"###\", \"###\", \"###\"], [\"# #\", \"###\", \"# #\"]").replace("\"# #\", \"# #\", \"# #\"], [\"###\"", "\"# #\", \"###\", \"# #\"], [\"###\""), "there is no way on foot from \"in\" to \"out\"");
        says("a hole in the wall", good.replace("[\"# #\", \"# #\", \"# #\"], [\"###\"", "[\"# #\", \"#  \", \"# #\"], [\"###\"").replace("[\"###\", \"###\", \"###\"], [\"# #\", \"# #\", \"# #\"]", "[\"###\", \"###\", \"###\"], [\"# #\", \"#  \", \"# #\"]"), "one can walk out of it through its wall at 2 1 1");
        says("a part nobody asks for", good.replace("\"size\"", "\"args\": {\"part\": \"attic\"}, \"size\""), "no floor asks for the part \"attic\"");
        says("one name where a list of them belongs", good.replace("\"size\"", "\"args\": {\"staff\": \"bellhop\"}, \"size\""), "Expected staff to be a JsonArray");
        says("a word where a number belongs", good.replace("\"size\"", "\"args\": {\"rise\": \"high\"}, \"size\""), "Expected rise to be a Int");
        says("a room of a kind that goes by spots it has not", good.replace("\"size\"", "\"kind\": \"long\", \"size\""), "a room of the kind \"long\" needs the spot \"gate\"");
        says("a cat that lies as high as a word", good.replace("[\"out\", 1, 1, 2]", "[\"out\", 1, 1, 2], [\"cat\", 1, 1, 1, \"south\", \"asleep\"]"), "a number, and not \"asleep\"");
        says("a sound there is none of", good.replace("\"size\"", "\"behind\": \"hotel.behind.nothing\", \"size\""), "there is no sound \"hotel.behind.nothing\"");
        says("a kind nobody runs", good.replace("\"size\"", "\"kind\": \"swimming\", \"size\""), "nobody runs a room of the kind \"swimming\"");
        says("a decor there is none of", good.replace("\"size\"", "\"decor\": \"attic\", \"size\""), "there is no decor \"attic\"");
        says("somebody who does not work here", good.replace("\"size\"", "\"args\": {\"staff\": [\"cook\"]}, \"size\""), "\"staff\" has \"cook\"");
        says("a locked room with nowhere to hide the key", good.replace("\"size\"", "\"args\": {\"part\": \"key\"}, \"size\""), "there is nothing in it that can be searched");
    }
}
