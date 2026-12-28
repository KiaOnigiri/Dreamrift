package com.windykindy49.dreamrift.quiet;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.until;
import static com.windykindy49.dreamrift.quiet.DevQuiet.in;
import static com.windykindy49.dreamrift.quiet.DevQuiet.note;

import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Slumber;
import com.windykindy49.dreamrift.guard.Comer;
import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.guard.Mind;
import com.windykindy49.dreamrift.guard.Muster;
import com.windykindy49.dreamrift.guard.Through;
import com.windykindy49.dreamrift.guard.night.NightGuards;
import com.windykindy49.dreamrift.guard.shade.PinnedShadowEntity;
import com.windykindy49.dreamrift.guard.shade.ShadeGuards;
import com.windykindy49.dreamrift.guard.shade.Shadows;
import com.windykindy49.dreamrift.guard.shade.StorytellerEntity;
import com.windykindy49.dreamrift.guard.shade.Tales;
import com.windykindy49.dreamrift.guard.strange.HungryRugEntity;
import com.windykindy49.dreamrift.guard.strange.NowhereDoorEntity;
import com.windykindy49.dreamrift.guard.strange.ScarecrowEntity;
import com.windykindy49.dreamrift.guard.strange.Strange;
import com.windykindy49.dreamrift.guard.watch.HollowGuardEntity;
import com.windykindy49.dreamrift.guard.watch.Watch;
import com.windykindy49.dreamrift.quiet.entity.LightEntity;
import com.windykindy49.dreamrift.quiet.entity.SeatEntity;
import com.windykindy49.dreamrift.quiet.guards.PlushEntity;
import com.windykindy49.dreamrift.quiet.guards.WatchCatEntity;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.CatEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.village.VillagerProfession;
import net.minecraft.world.GameMode;

/**
 * g10: all twelve who stand guard, and the island of a watch. Those that stand by the house awake are there, each in its place and with all it has, and nobody pays for them. Each of the twelve is set down there by hand for eight drops, is on a roll that
 * is not the one at home, sees to a guest who is behind a wall three thick, and is taken up again with its light. Nobody strikes where no blow of the kind does anything, and light and wool are not heard as iron is. And when the dream is over there is
 * nothing left of any of it, and at home all is as it was.
 */
public final class DevQuietGuards {
    private static ServerWorld ow;
    private static BlockPos b, chair;
    private static ServerPlayerEntity p, host;
    private static Duty duty;
    private static MobEntity foe;
    private static ArmorStandEntity stand;
    private static int light, awake, first, locked, full, every, page, thread, place;
    private static float was, iron;
    private static String had;
    private static Vec3d from, last;

    private DevQuietGuards() {
    }

    public static void script(MinecraftServer server, Set<String> skip) {
        if (skip.contains("g10")) {
            return;
        }
        ow = DevQuiet.ow = server.getOverworld();
        after(1, () -> {
            first = Muster.AT_FIRST;
            locked = NowhereDoorEntity.LOCKED;
            full = HungryRugEntity.FULL;
            every = ScarecrowEntity.EVERY;
            page = StorytellerEntity.PAGE;
            Muster.AT_FIRST = 24;
        });
        home(server);
        there(server);
        for (Kind k : kinds()) {
            one(server, k);
        }
        blows();
        room(server);
        ends(server);
        after(1, () -> {
            Muster.AT_FIRST = first;
            Firm.open = Duty.probes = false;
            for (ServerPlayerEntity q : new ServerPlayerEntity[]{p, host}) {
                if (server.getPlayerManager().getPlayerList().contains(q)) {
                    server.getPlayerManager().remove(q);
                }
            }
        });
    }

    // ------------------------------------------------------------------------------------------------ hands

    private static BlockPos isl(int x, int y, int z) {
        return duty.island.dreamt(b.add(x, y, z));
    }

    private static BlockState at(BlockPos q) {
        return duty.world.getBlockState(q);
    }

    private static NbtCompound keeps(ServerWorld w, BlockPos q) {
        BlockEntity e = w.getBlockEntity(q);
        return e == null ? new NbtCompound() : e.createNbt();
    }

    private static int have(Item i) {
        return p.getInventory().count(i);
    }

    /** So many drops of light, in a pocket they do not have their hand in. */
    private static void purse(int drops) {
        p.getInventory().setStack(20, new ItemStack(QuietThings.MOONLIGHT, drops));
    }

    /** They stand beside this, and click on the upper side of it with that in their hand. */
    static boolean clicks(ServerPlayerEntity who, ServerWorld w, ItemStack what, BlockPos on, boolean sneaks) {
        who.teleport(w, on.getX() + 0.5, on.getY() + 1.0, on.getZ() - 1.5, 0.0F, 30.0F);
        who.setSneaking(sneaks);
        who.setStackInHand(Hand.MAIN_HAND, what);
        boolean done = who.interactionManager.interactBlock(who, w, who.getMainHandStack(), Hand.MAIN_HAND, new BlockHitResult(new Vec3d(on.getX() + 0.5, on.getY() + 1.0, on.getZ() + 0.5), Direction.UP, on, false)).isAccepted();
        who.setSneaking(false);
        return done;
    }

    static boolean sets(ServerPlayerEntity who, ServerWorld w, Item what, BlockPos where) {
        return clicks(who, w, new ItemStack(what), where.down(), true);
    }

    /** A candle is held to the helmet of a stand, as the game has it when somebody who plays does it. */
    static boolean lights(ServerPlayerEntity who, ServerWorld w, ArmorStandEntity stand) {
        who.teleport(w, stand.getX(), stand.getY(), stand.getZ() - 1.5, 0.0F, 0.0F);
        who.setStackInHand(Hand.MAIN_HAND, new ItemStack(Watch.WATCH_CANDLE));
        return UseEntityCallback.EVENT.invoker().interact(who, w, Hand.MAIN_HAND, stand, null).isAccepted();
    }

    static ArmorStandEntity stand(ServerWorld w, BlockPos where) {
        ArmorStandEntity s = EntityType.ARMOR_STAND.create(w);
        s.refreshPositionAndAngles(where.getX() + 0.5, where.getY(), where.getZ() + 0.5, 0.0F, 0.0F);
        s.equipStack(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
        s.equipStack(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
        s.equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
        w.spawnEntity(s);
        return s;
    }

    static ItemStack book() {
        ItemStack s = new ItemStack(Items.WRITTEN_BOOK);
        NbtList pages = new NbtList();
        for (String one : new String[]{"There was once a house at the edge of the wood in which nobody could sleep a wink", "And whoever came to it by night sat down by the fire and forgot what they had come for"}) {
            pages.add(NbtString.of(net.minecraft.text.Text.Serializer.toJson(net.minecraft.text.Text.literal(one))));
        }
        s.getOrCreateNbt().put("pages", pages);
        s.getNbt().putString("title", "A house");
        s.getNbt().putString("author", "Nobody");
        return s;
    }

    /** Has them and their double agree. */
    static void peace(ServerPlayerEntity who) {
        Dreamer d = DreamerState.of(who);
        NbtCompound n = d.memory.getCompound("waking");
        n.putBoolean("passed", true);
        d.memory.put("waking", n);
    }

    /** Lays a book on it as one who has read the old story to its end. */
    private static boolean lays(ServerWorld w, BlockPos on) {
        p.interactionManager.changeGameMode(GameMode.CREATIVE);
        boolean done = clicks(p, w, book(), on, false);
        p.interactionManager.changeGameMode(GameMode.SURVIVAL);
        p.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
        return done;
    }

    /** Whoever sleeps there sleeps on, and it is evening. */
    private static boolean calm(boolean what) {
        duty.ward.beset(-1000.0F);
        duty.ticks = Math.min(duty.ticks, 40);
        return what;
    }

    private static <T extends Entity> T near(ServerWorld w, Class<T> of, BlockPos where, double reach) {
        List<T> all = w.getEntitiesByClass(of, new Box(where).expand(reach), e -> e.isAlive());
        return all.isEmpty() ? null : all.get(0);
    }

    private static void clear() {
        for (MobEntity e : List.copyOf(duty.foes.values())) {
            e.discard();
        }
        duty.foes.clear();
        foe = null;
    }

    private static MobEntity comes(Hours.Who who, BlockPos where, boolean thinks) {
        MobEntity e = duty.send(who, new Duty.Gate(0, Vec3d.ofBottomCenter(where)), 0);
        // (nobody is carried off a little to one side, and into nothing)
        e.refreshPositionAndAngles(where.getX() + 0.5, where.getY(), where.getZ() + 0.5, 0.0F, 0.0F);
        if (!thinks) {
            e.setAiDisabled(true);
            e.noClip = true;
            e.setNoGravity(true);
        }
        return e;
    }

    // ------------------------------------------------------------------------------------------------ a house with all of them about it

    private static final int[][] ABOUT = {{8, 0}, {10, 3}, {8, 6}, {6, 9}, {3, 9}, {-3, 9}, {-6, 9}, {-8, 6}, {-9, 3}, {-9, 0}};

    private static BlockPos about(int n) {
        return b.add(ABOUT[n][0], 0, ABOUT[n][1]);
    }

    private static Block[] stands() {
        return new Block[]{Watch.STONE_OWL, NightGuards.MOONFLOWER, NightGuards.SPINDLE, Strange.NOWHERE_DOOR, Strange.HUNGRY_RUG, Strange.SCARECROW, ShadeGuards.STORYTELLER, QuietThings.THROWER, QuietThings.SINGER, QuietThings.CAT_POST};
    }

    private static Item[] things() {
        return new Item[]{Watch.STONE_OWL_ITEM, NightGuards.MOONFLOWER_ITEM, NightGuards.SPINDLE_ITEM, Strange.NOWHERE_DOOR_ITEM, Strange.HUNGRY_RUG_ITEM, Strange.SCARECROW_ITEM, ShadeGuards.STORYTELLER_ITEM, QuietThings.THROWER_ITEM,
            QuietThings.SINGER_ITEM, QuietThings.CAT_POST_ITEM};
    }

    private static void home(MinecraftServer server) {
        after(2, () -> {
            DevSelfTest.night();
            b = new BlockPos(2500, 150, 3000);
            DevHouses.hold(ow, b, true);
            DevHouses.land(ow, b, 33);
            DevHouses.room(ow, b, true);
            chair = DevHouses.bed(ow, b.add(-1, 0, -2));
            DevHouses.sleeper(ow, b.add(-1, 0, -2), false, VillagerProfession.FARMER);
            p = DevQuiet.guest(server, "Warder", b);
            host = DevQuiet.guest(server, "Landlord", b.add(1, 0, 1));
            Quiet.data(DreamerState.of(p)).putInt(Quiet.CRADLES, 1);
            peace(p);
            peace(host);
        });
        after(3, () -> {
            Item[] what = things();
            Block[] is = stands();
            for (int n = 0; n < what.length; n++) {
                sets(p, ow, what[n], about(n));
                check("by the house stands " + net.minecraft.registry.Registries.ITEM.getId(what[n]).getPath(), ow.getBlockState(about(n)).isOf(is[n]));
            }
            clicks(p, ow, new ItemStack(ModItems.DREAM_THREAD, 2), about(2), false);
            clicks(p, ow, p.getMainHandStack(), about(2), false);
            check("there is thread on the spindle", keeps(ow, about(2)).getIntArray("Thread").length == 2);
            thread = keeps(ow, about(2)).getIntArray("Thread")[1];
            check("a book on the stand", lays(ow, about(6)) && keeps(ow, about(6)).contains("Book"));
            clicks(p, ow, ItemStack.EMPTY, about(8), false);
            check("the box has been wound", keeps(ow, about(8)).getInt("Left") > 0);
            CatEntity cat = EntityType.CAT.create(ow);
            cat.refreshPositionAndAngles(about(9).getX() + 1.5, about(9).getY(), about(9).getZ() + 0.5, 0.0F, 0.0F);
            cat.setOwner(p);
            ow.spawnEntity(cat);
            stand = stand(ow, b.add(-9, 0, -4));
            check("a candle is lit in a helmet", lights(p, ow, stand));
            check("and somebody's shadow is pinned to the ground", sets(host, ow, ShadeGuards.SHADOW_PIN, b.add(-6, 0, -8)) && Shadows.without(DreamerState.of(host)));
        });
        after(3, () -> {
            clicks(p, ow, ItemStack.EMPTY, about(9), false);
            check("a cat is on duty", keeps(ow, about(9)).contains("Cat"));
            awake = Muster.of(server, p.getUuid());
            note("awake " + awake + " of theirs are on the roll");
            check("eleven of theirs are on the roll", awake == 11);
            for (int n = 0; n < Stripes.FIRST; n++) {
                Stripes.served(ow, b, Set.of(p.getUuid(), host.getUuid()));
            }
            p.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            p.getInventory().clear();
            host.teleport(ow, b.getX() + 0.5, b.getY(), b.getZ() + 2.5, 0.0F, 0.0F);
        });
        // (whoever has just got up from a stand takes a moment for it)
        after(60, () -> {
            had = DevQuiet.pockets(p);
            DevQuiet.sit(p, chair);
        });
        until("one nods off by a house with twelve guards about it", 3000, () -> in(p));
    }

    // ------------------------------------------------------------------------------------------------ and on the island all of them stand as they do at home

    private static void there(MinecraftServer server) {
        after(3, () -> {
            duty = Duty.of(p.getUuid());
            place = duty.island.place;
            p.stopRiding();
            Duty.probes = true;
            Block[] is = stands();
            StringBuilder lacks = new StringBuilder();
            for (int n = 0; n < is.length; n++) {
                if (!at(isl(ABOUT[n][0], 0, ABOUT[n][1])).isOf(is[n])) {
                    lacks.append(' ').append(is[n].getTranslationKey());
                }
            }
            check("whoever stands by the house stands there too, in their places" + lacks, lacks.isEmpty());
            check("the spindle with its thread", keeps(duty.world, isl(8, 0, 6)).getIntArray("Thread").length == 2 && keeps(duty.world, isl(8, 0, 6)).getIntArray("Thread")[1] == thread);
            check("the storyteller with its book", keeps(duty.world, isl(-6, 0, 9)).contains("Book"));
            check("the box as far as it is wound", keeps(duty.world, isl(-9, 0, 3)).getInt("Left") > 0);
            HollowGuardEntity g = near(duty.world, HollowGuardEntity.class, isl(-9, 0, -4), 3.0);
            check("the armour that has got up from its stand, and it has its post there", g != null && g.home().squaredDistanceTo(Vec3d.ofBottomCenter(isl(-9, 0, -4))) < 0.01 && g.has(EquipmentSlot.MAINHAND).isOf(Items.IRON_SWORD));
            PinnedShadowEntity s = near(duty.world, PinnedShadowEntity.class, isl(-6, 0, -8), 2.0);
            check("and the shadow of somebody who is not there themselves", s != null && host.getUuid().equals(s.owner()));
            check("each has the stripe there that it has at home", Stripes.count(duty.world, isl(8, 0, 0)) == 1 && Stripes.count(duty.world, isl(-9, 0, -4)) == 1 && Stripes.count(duty.world, isl(-6, 0, -8)) == 1);
            check("nobody has a place the fewer for any of them", Muster.here(duty.world, isl(0, 30, 0)) == 0 && Muster.of(server, p.getUuid()) == awake);
            calm(true);
            foe = comes(Hours.Who.CREAK, isl(12, 0, 6), false);
            // (there are others about who would make short work of it; but whoever has more life in them than this is too great to be held)
            foe.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(140.0);
            foe.setHealth(140.0F);
        });
        until("the owl of the house points out one whom nobody sees", 60, () -> calm(Foes.marked(foe)));
        until("the spindle of the house holds them", 200, () -> {
            foe.setHealth(foe.getMaxHealth());
            return calm(((Comer)foe).mind().way() == Mind.Way.HELD);
        });
        until("and a cat like the one at home sits on its cushion", 100, () -> calm(near(duty.world, WatchCatEntity.class, isl(-9, 0, 0), 3.0) != null));
        after(1, () -> {
            clear();
            // ---- from here on each of them by itself
            Firm.open = true;
            Block[] is = stands();
            for (int n = 0; n < is.length; n++) {
                BlockPos q = isl(ABOUT[n][0], 0, ABOUT[n][1]);
                duty.world.setBlockState(q.up(), Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
                duty.world.setBlockState(q, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
            }
            for (Entity e : duty.world.getOtherEntities(p, new Box(duty.island.here).expand(40.0), e -> e instanceof HollowGuardEntity || e instanceof PinnedShadowEntity || e instanceof WatchCatEntity || e instanceof ArmorStandEntity || e instanceof LightEntity
                || e instanceof net.minecraft.entity.ItemEntity)) {
                e.discard();
            }
            duty.world.setBlockState(isl(8, 0, 0), QuietThings.SINGER.getDefaultState());
            check("whatever is set down in the place of one of them has not learnt what that one has", Stripes.count(duty.world, isl(8, 0, 0)) == 0);
            duty.world.setBlockState(isl(8, 0, 0), Blocks.AIR.getDefaultState());
            // a wall three thick between whoever stands guard and whoever comes
            for (BlockPos q : BlockPos.iterate(isl(8, 0, 4), isl(16, 5, 6))) {
                duty.world.setBlockState(q, Blocks.STONE.getDefaultState());
            }
            NowhereDoorEntity.LOCKED = HungryRugEntity.FULL = ScarecrowEntity.EVERY = StorytellerEntity.PAGE = 20;
        });
        after(3, () -> check("whoever's shadow that was has theirs at home yet", Shadows.without(DreamerState.of(host)) && near(ow, PinnedShadowEntity.class, b.add(-6, 0, -8), 2.0) != null));
    }

    // ------------------------------------------------------------------------------------------------ one after the other

    /**
     * One of the twelve: what one sets it down with, who comes, where they are (beyond the wall, or in it), whether they go about, what has to be done to it first, and how one sees that it has done what it is there for.
     */
    private record Kind(String name, Supplier<Item> what, Hours.Who who, BlockPos comes, boolean thinks, Runnable wants, int most, BooleanSupplier did) {
    }

    private static final BlockPos HERE = new BlockPos(12, 0, 0);

    private static BlockPos here() {
        return isl(HERE.getX(), HERE.getY(), HERE.getZ());
    }

    private static boolean hurt() {
        return foe.getHealth() < was || !foe.isAlive();
    }

    /** Whether they are all at once somewhere else. */
    private static boolean jumps() {
        boolean far = last != null && foe.getPos().distanceTo(last) > 4.0;
        last = foe.getPos();
        return far;
    }

    /** A wall one thick right before whoever stands there. */
    private static void wall(BlockState of) {
        for (int y = 0; y < 3; y++) {
            for (int x = -1; x <= 1; x++) {
                duty.world.setBlockState(isl(HERE.getX() + x, y, 2), of);
            }
        }
    }

    private static List<Kind> kinds() {
        BlockPos behind = new BlockPos(12, 0, 8), inside = new BlockPos(12, 0, 5);
        Runnable nothing = () -> { };
        List<Kind> all = new ArrayList<>();
        all.add(new Kind("the stone owl", () -> Watch.STONE_OWL_ITEM, Hours.Who.CREAK, behind, false, nothing, 60, () -> Foes.marked(foe)));
        all.add(new Kind("the hollow guard", () -> Watch.WATCH_CANDLE, Hours.Who.SLEEPLESS, inside, false, nothing, 400, DevQuietGuards::hurt));
        all.add(new Kind("the moonflower", () -> NightGuards.MOONFLOWER_ITEM, Hours.Who.SLEEPLESS, behind, false, nothing, 500, DevQuietGuards::hurt));
        all.add(new Kind("the spindle", () -> NightGuards.SPINDLE_ITEM, Hours.Who.SLEEPLESS, behind, false, () -> clicks(p, duty.world, new ItemStack(ModItems.DREAM_THREAD), here(), false), 200, () -> ((Comer)foe).mind().way() == Mind.Way.HELD));
        all.add(new Kind("the door to nowhere", () -> Strange.NOWHERE_DOOR_ITEM, Hours.Who.SLEEPLESS, new BlockPos(8, 0, 8), true, nothing, 900, DevQuietGuards::jumps));
        all.add(new Kind("the hungry rug", () -> Strange.HUNGRY_RUG_ITEM, Hours.Who.SLEEPLESS, HERE, true, nothing, 100, () -> ((Comer)foe).mind().way() == Mind.Way.HELD && hurt()));
        // (whoever has no will of their own it takes for a figure somebody has set up)
        all.add(new Kind("the scarecrow", () -> Strange.SCARECROW_ITEM, Hours.Who.SLEEPLESS, behind, true, nothing, 200, () -> foe.isRemoved()));
        all.add(new Kind("the pinned shadow", () -> ShadeGuards.SHADOW_PIN, Hours.Who.SLEEPLESS, new BlockPos(12, 0, 3), false, () -> wall(Blocks.STONE.getDefaultState()), 200, () -> {
            // (nobody plays them, and so nobody lets their arm sink again)
            if (duty.world.getTime() % 40L == 20L) {
                p.handSwinging = false;
            } else if (duty.world.getTime() % 40L == 0L) {
                p.swingHand(Hand.MAIN_HAND);
            }
            return hurt();
        }));
        all.add(new Kind("the storyteller", () -> ShadeGuards.STORYTELLER_ITEM, Hours.Who.SLEEPLESS, behind, true, () -> lays(duty.world, here()), 500, () -> Tales.listens(foe)));
        all.add(new Kind("the pillow thrower", () -> QuietThings.THROWER_ITEM, Hours.Who.DRAUGHT, behind, false, nothing, 300, DevQuietGuards::hurt));
        all.add(new Kind("the lullaby box", () -> QuietThings.SINGER_ITEM, Hours.Who.SLEEPLESS, new BlockPos(12, 0, 7), false, () -> clicks(p, duty.world, ItemStack.EMPTY, here(), false), 300, () -> Slumber.sleeps(foe)));
        all.add(new Kind("the cat on duty", () -> QuietThings.CAT_POST_ITEM, Hours.Who.MOSQUITO, new BlockPos(12, 1, 7), false, nothing, 400, () -> !foe.isAlive()));
        all.add(new Kind("the plush giant", () -> QuietThings.PLUSH_ITEM, Hours.Who.SLEEPLESS, inside, false, nothing, 300, () -> ((Comer)foe).mind().way() == Mind.Way.HELD && hurt()));
        return all;
    }

    private static int roll() {
        return Muster.here(duty.world, isl(0, 30, 0));
    }

    private static void one(MinecraftServer server, Kind k) {
        boolean armour = k.name.equals("the hollow guard"), shadow = k.name.equals("the pinned shadow"), rug = k.name.equals("the hungry rug"), tale = k.name.equals("the storyteller"), crow = k.name.equals("the scarecrow"),
            door = k.name.equals("the door to nowhere"), plush = k.name.equals("the plush giant");
        after(2, () -> {
            clear();
            calm(true);
            // (whatever they had in their hand they have in their pockets no more)
            p.getInventory().clear();
            purse(20);
            light = have(QuietThings.MOONLIGHT);
            check("nobody is on the roll of the island", roll() == 0);
            if (armour) {
                stand = stand(duty.world, here());
                check("a candle is lit there", lights(p, duty.world, stand));
            } else {
                sets(p, duty.world, k.what.get(), here());
            }
        });
        after(2, () -> {
            boolean stands = armour ? near(duty.world, HollowGuardEntity.class, here(), 2.0) != null : shadow ? near(duty.world, PinnedShadowEntity.class, here(), 2.0) != null
                : plush ? near(duty.world, PlushEntity.class, here(), 2.0) != null : at(here()).isIn(Muster.GUARDS);
            check(k.name + " is set down on the island", stands);
            check("for " + Guards.PRICE + " drops of light", have(QuietThings.MOONLIGHT) == light - Guards.PRICE && have(k.what.get()) == 0);
            check("it is on the roll there, and on none at home", roll() == 1 && Muster.of(server, p.getUuid()) == awake);
            k.wants.run();
            p.setStackInHand(Hand.MAIN_HAND, shadow ? new ItemStack(Items.IRON_SWORD) : ItemStack.EMPTY);
            // (they are in the house, and have their eyes on nobody)
            p.teleport(duty.world, isl(0, 0, 0).getX() + 0.5, isl(0, 0, 0).getY(), isl(0, 0, 0).getZ() + 0.5, 90.0F, 0.0F);
        });
        // (one that has got up from a stand takes a moment for it; and a rug has to be hungry again)
        after(armour ? 50 : rug ? 45 : 5, () -> {
            foe = comes(k.who, isl(k.comes.getX(), k.comes.getY(), k.comes.getZ()), k.thinks);
            was = foe.getHealth();
            from = foe.getPos();
            last = null;
        });
        until(k.name + " sees to one behind a wall", k.most, () -> calm(k.did.getAsBoolean()));
        after(1, () -> {
            if (door) {
                note("they are " + (int)Math.sqrt(foe.squaredDistanceTo(Vec3d.ofBottomCenter(here()))) + " blocks from the door now, and " + (int)Math.sqrt(foe.squaredDistanceTo(Vec3d.ofBottomCenter(duty.island.here))) + " from the bed");
                check("they have all the way before them again", foe.squaredDistanceTo(Vec3d.ofBottomCenter(duty.island.here)) > 16.0 * 16.0);
            }
            if (crow) {
                check("and leaves a little light", near(duty.world, LightEntity.class, BlockPos.ofFloored(from), 6.0) != null);
            }
        });
        if (tale) {
            until("whoever has heard it to the end goes home", 400, () -> calm(foe.isRemoved()));
        }
        after(1, () -> {
            clear();
            calm(true);
            for (LightEntity e : duty.world.getEntitiesByClass(LightEntity.class, new Box(here()).expand(20.0), e -> true)) {
                e.discard();
            }
            wall(Blocks.AIR.getDefaultState());
            p.getInventory().clear();
            p.teleport(duty.world, here().getX() + 0.5, here().getY(), here().getZ() - 1.5, 0.0F, 0.0F);
            if (armour) {
                HollowGuardEntity g = near(duty.world, HollowGuardEntity.class, here(), 14.0);
                p.setSneaking(true);
                p.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.STICK));
                g.interact(p, Hand.MAIN_HAND);
                p.setSneaking(false);
            } else if (shadow) {
                near(duty.world, PinnedShadowEntity.class, here(), 2.0).interact(p, Hand.MAIN_HAND);
            } else if (plush) {
                p.setSneaking(true);
                near(duty.world, PlushEntity.class, here(), 8.0).interact(p, Hand.MAIN_HAND);
                p.setSneaking(false);
            } else {
                // (one may take hold of it wherever one likes)
                p.interactionManager.tryBreakBlock(at(here().up()).isOf(at(here()).getBlock()) ? here().up() : here());
            }
        });
        after(armour ? 40 : 25, () -> {
            check(k.name + " is taken up with the light that was in it", have(QuietThings.MOONLIGHT) == Guards.PRICE && (armour || have(k.what.get()) == 1) && at(here()).isAir() && at(here().up()).isAir());
            check("and is on the roll no more", roll() == 0 && Muster.of(server, p.getUuid()) == awake);
            check("nothing of it lies about", duty.world.getEntitiesByClass(net.minecraft.entity.ItemEntity.class, new Box(here()).expand(8.0), e -> true).isEmpty());
            for (Entity e : duty.world.getOtherEntities(p, new Box(here()).expand(16.0), e -> e instanceof ArmorStandEntity || e instanceof WatchCatEntity || e instanceof LightEntity)) {
                e.discard();
            }
            if (shadow) {
                check("whoever pulls their shadow out has it again, and no pin is owed to them", !Shadows.without(DreamerState.of(p)) && have(ShadeGuards.SHADOW_PIN) == 1);
            }
        });
    }

    // ------------------------------------------------------------------------------------------------ what a blow does to whom, and how loud it is

    private static float heard(Runnable blow) {
        duty.ward.beset(-1000.0F);
        float before = duty.ward.left();
        foe.timeUntilRegen = 0;
        blow.run();
        return before - duty.ward.left();
    }

    private static void blows() {
        after(2, () -> {
            clear();
            foe = comes(Hours.Who.DRAUGHT, isl(3, 0, 1), false);
            check("no blade is lifted against a draught, and no seed; but down is", !Foes.monster(foe, Comer.Blow.IRON) && !Foes.monster(foe, Comer.Blow.LIGHT) && Foes.monster(foe, Comer.Blow.DOWN));
            clear();
            foe = comes(Hours.Who.SHADOW, isl(3, 0, 1), false);
            was = foe.getHealth();
            check("against a shadow there is only light", !Foes.monster(foe, Comer.Blow.IRON) && Foes.monster(foe, Comer.Blow.LIGHT));
            foe.damage(p.getDamageSources().playerAttack(p), 4.0F);
            check("a blade goes through it", foe.getHealth() == was);
            foe.timeUntilRegen = 0;
            foe.damage(duty.world.getDamageSources().create(net.minecraft.registry.RegistryKey.of(net.minecraft.registry.RegistryKeys.DAMAGE_TYPE, com.windykindy49.dreamrift.Dreamrift.id("moon_seed"))), 4.0F);
            check("a seed of light does not", foe.getHealth() < was);
            clear();
            foe = comes(Hours.Who.ALARM, isl(3, 0, 1), false);
            check("whatever has been wound up has no ears for a story", !Mind.lets(foe, Mind.Way.LOST) && Mind.lets(foe, Mind.Way.HELD));
            clear();
            foe = comes(Hours.Who.SLEEPLESS, isl(3, 0, 1), false);
            iron = heard(() -> foe.damage(p.getDamageSources().playerAttack(p), 1.0F));
            float soft = heard(() -> Through.softly(foe, p.getDamageSources().playerAttack(p), 1.0F));
            note(String.format(java.util.Locale.ROOT, "a blow of iron by the bed costs %.4f of a sleep, a soft one %.4f", iron, soft));
            check("a blow by the bed is heard, and one that is of light or of wool hardly", iron > 0.01F && soft < iron * 0.3F);
            clear();
        });
    }

    // ------------------------------------------------------------------------------------------------ how many there is room for

    private static void room(MinecraftServer server) {
        after(2, () -> {
            calm(true);
            p.getInventory().clear();
            purse(60);
            // (one, and as many more as they have for whomever they have got the better of)
            Muster.AT_FIRST = 1;
            note("they have room for " + Muster.places(DreamerState.of(p)));
            for (int n = 0; n < Muster.places(DreamerState.of(p)); n++) {
                sets(p, duty.world, QuietThings.SINGER_ITEM, isl(12, 0, -4 - 2 * n));
            }
        });
        after(2, () -> {
            int most = Muster.places(DreamerState.of(p));
            check("there is as much room for guards on the island as they have at home, though all their places at home are taken", roll() == most && most < awake);
            light = have(QuietThings.MOONLIGHT);
            check("each has been paid for", light == 60 - Guards.PRICE * most);
            sets(p, duty.world, QuietThings.SINGER_ITEM, here());
        });
        after(2, () -> {
            check("and not for one more: it stays in their hand, and so does the light", at(here()).isAir() && have(QuietThings.SINGER_ITEM) == 1 && have(QuietThings.MOONLIGHT) == light);
            Muster.AT_FIRST = 24;
        });
    }

    // ------------------------------------------------------------------------------------------------ and nothing is left of it

    private static void ends(MinecraftServer server) {
        after(2, () -> {
            // once more each of a sort that keeps something anywhere: a shadow, a candle, a door, a story
            calm(true);
            p.getInventory().clear();
            purse(60);
            sets(p, duty.world, ShadeGuards.SHADOW_PIN, here());
            lights(p, duty.world, stand(duty.world, isl(9, 0, -8)));
            sets(p, duty.world, Strange.NOWHERE_DOOR_ITEM, isl(15, 0, -4));
            sets(p, duty.world, ShadeGuards.STORYTELLER_ITEM, isl(15, 0, -8));
            Foes.knock(duty.world, isl(15, 0, -8), 200);
        });
        after(3, () -> {
            check("a shadow is lent, and a guard is up", Shadows.without(DreamerState.of(p)) && near(duty.world, HollowGuardEntity.class, isl(9, 0, -8), 3.0) != null);
            duty.over();
        });
        until("they wake", 200, () -> !in(p));
        after(25, () -> {
            ServerWorld quiet = QuietWorld.world(server);
            check("they have what they had, and not a pin more", DevQuiet.pockets(p).equals(had));
            check("their shadow is with them again", !Shadows.without(DreamerState.of(p)));
            check("and that of somebody else where they left it", Shadows.without(DreamerState.of(host)) && near(ow, PinnedShadowEntity.class, b.add(-6, 0, -8), 2.0) != null);
            check("nobody is on the roll of an island that is no more", Muster.here(quiet, duty.island.dreamt(b)) == 0);
            check("nothing lies about there", !Foes.down(quiet, isl(15, 0, -8)));
            check("the roll at home is as it was", Muster.of(server, p.getUuid()) == awake);
            Block[] is = stands();
            boolean all = true;
            for (int n = 0; n < is.length; n++) {
                all &= ow.getBlockState(about(n)).isOf(is[n]);
            }
            check("by the house all of them stand in their places", all && near(ow, HollowGuardEntity.class, b.add(-9, 0, -4), 14.0) != null);
            check("no thread has been used up, and no page read", keeps(ow, about(2)).getIntArray("Thread")[1] == thread && keeps(ow, about(6)).contains("Book") && !keeps(ow, about(6)).contains("Spent"));
        });
        until("and nobody is left on the spot where the island was", 1200, () -> {
            ServerWorld quiet = QuietWorld.world(server);
            for (Entity e : quiet.iterateEntities()) {
                if (QuietWorld.placeAt(e.getX()) == place) {
                    return false;
                }
            }
            return true;
        });
        // ---- and awake: what is taken up, and what becomes of them all when something goes off beside them, whatever they have in them
        after(1, () -> {
            clicks(p, ow, ItemStack.EMPTY, about(8), false);
            Dreamer d = DreamerState.of(p);
            boolean had = d.memory.contains("bogey");
            String bogey = d.memory.getString("bogey");
            d.memory.putString("bogey", "");
            check("a box is taken up as if it were new", ItemStack.canCombine(taken(about(8)), new ItemStack(QuietThings.SINGER_ITEM)));
            d.memory.putString("bogey", "beaten");
            int left = keeps(ow, about(8)).getInt("Left");
            ItemStack wound = taken(about(8));
            ow.breakBlock(about(8), false);
            clicks(p, ow, wound, about(8).down(), true);
            check("but with the Bogey beaten it is wound as far as it was, and sings on", left > 0 && ow.getBlockState(about(8)).isOf(QuietThings.SINGER) && keeps(ow, about(8)).getInt("Left") == left
                && p.getUuid().equals(keeps(ow, about(8)).getUuid("Owner")));
            if (had) {
                d.memory.putString("bogey", bogey);
            } else {
                d.memory.remove("bogey");
            }
            ow.getEntitiesByClass(net.minecraft.entity.ItemEntity.class, new Box(b).expand(30.0), e -> true).forEach(Entity::discard);
            p.teleport(ow, b.getX() + 0.5, b.getY() + 40.0, b.getZ() + 0.5, 0.0F, 0.0F);
            p.setNoGravity(true);
        });
        after(3, () -> {
            java.util.Map<Item, Integer> all = new java.util.HashMap<>();
            CatEntity own = null;
            boolean well = false;
            for (int n = 0; n < ABOUT.length; n++) {
                Vec3d at = Vec3d.ofCenter(about(n));
                ow.createExplosion(null, at.x, at.y, at.z, 2.5F, net.minecraft.world.World.ExplosionSourceType.TNT);
                for (net.minecraft.entity.ItemEntity e : ow.getEntitiesByClass(net.minecraft.entity.ItemEntity.class, new Box(b).expand(30.0), e -> e.isAlive())) {
                    all.merge(e.getStack().getItem(), e.getStack().getCount(), Integer::sum);
                    e.discard();
                }
                if (own == null) {
                    // (it is out as soon as its cushion is gone; what goes off after that beside it is its own business)
                    own = ow.getEntitiesByClass(CatEntity.class, new Box(about(9)).expand(8.0), e -> e.isAlive() && !(e instanceof WatchCatEntity)).stream().findFirst().orElse(null);
                    well = own != null && own.getHealth() == own.getMaxHealth();
                }
            }
            note("blown up they leave " + all);
            StringBuilder wrong = new StringBuilder();
            for (Item i : things()) {
                int n = all.getOrDefault(i, 0) + (i == NightGuards.MOONFLOWER_ITEM ? all.getOrDefault(NightGuards.BULB, 0) : 0);
                if (n != 1) {
                    wrong.append(' ').append(n).append(' ').append(i);
                }
            }
            check("blown up each of them is there once" + wrong, wrong.isEmpty());
            check("and the book with them", all.getOrDefault(Items.WRITTEN_BOOK, 0) == 1);
            boolean none = true;
            for (int n = 0; n < ABOUT.length; n++) {
                none &= !ow.getBlockState(about(n)).isIn(Muster.GUARDS) && !ow.getBlockState(about(n).up()).isIn(Muster.GUARDS);
            }
            check("no half of any is left", none);
            check("and one's own cat sits where its cushion was, and nothing has happened to it", own != null && own.isOwner(p) && well);
        });
        after(1, () -> {
            p.setNoGravity(false);
            NowhereDoorEntity.LOCKED = locked;
            HungryRugEntity.FULL = full;
            ScarecrowEntity.EVERY = every;
            StorytellerEntity.PAGE = page;
            for (Entity e : ow.getOtherEntities(null, new Box(b).expand(40.0), e -> !(e instanceof ServerPlayerEntity))) {
                e.discard();
            }
            Block[] is = stands();
            for (int n = 0; n < is.length; n++) {
                ow.setBlockState(about(n).up(), Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
                ow.setBlockState(about(n), Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
            }
            DevHouses.hold(ow, b, false);
            DevSelfTest.day();
        });
    }

    /** What whoever breaks this has of it. */
    private static ItemStack taken(BlockPos q) {
        List<ItemStack> all = Block.getDroppedStacks(ow.getBlockState(q), ow, q, ow.getBlockEntity(q), p, ItemStack.EMPTY);
        return all.size() == 1 ? all.get(0) : ItemStack.EMPTY;
    }
}
