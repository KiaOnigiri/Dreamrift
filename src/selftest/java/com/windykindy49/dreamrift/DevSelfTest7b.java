package com.windykindy49.dreamrift;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.countItem;
import static com.windykindy49.dreamrift.DevSelfTest.d;

import com.windykindy49.dreamrift.block.LoomBlocks;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Loom;
import com.windykindy49.dreamrift.core.Nightmares;
import com.windykindy49.dreamrift.core.PlayerDreams;
import com.windykindy49.dreamrift.core.Rules;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Snapshot;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.entity.SleepingBodyEntity;
import com.windykindy49.dreamrift.entity.UninvitedEntity;
import com.windykindy49.dreamrift.entity.WovenGuardianEntity;
import com.windykindy49.dreamrift.plane.Nights;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.station.StationBlockEntity;
import com.windykindy49.dreamrift.station.StationRecipe;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/**
 * The checks of the seventh stage, second part: the loom of dreams, that it is kept by the dream with what is left on it and weaves what
 * it should; woven islands, that they rise the next night, can be walked to, keep what is built on them and nothing that holds things,
 * do not grow, and come undone when nothing is left; the snare, the loop and the false floor, whom they take and whom they let be, and
 * that they are there again the next night; the woven guardians, how many wake, whom they strike and whom they lay hold of.
 */
final class DevSelfTest7b {
    private static ServerPlayerEntity p, q;
    private static ServerWorld ow, dreams;
    private static int Y;
    private static BlockPos home, o, loomAt, snareAt, loopAt, floorAt, post1, post2, post3, isle0;
    private static Vec3d before;
    private static boolean ownerStays, looped;
    private static List<BlockPos> spots = new ArrayList<>();
    private static boolean ok;
    private static NbtCompound memoryBefore;
    private static int rankBefore;

    private DevSelfTest7b() {
    }

    private static Dreamer dq() {
        return DreamerState.of(q);
    }

    private static boolean open(BlockPos pos) {
        return dreams.getBlockState(pos).getCollisionShape(dreams, pos).isEmpty();
    }

    private static boolean stand(BlockPos pos) {
        return open(pos) && open(pos.up()) && !open(pos.down());
    }

    /** How deep an island is in its middle: roots of stone hang under some of its columns by chance, so the shallowest of the nine is asked. */
    private static int deep(BlockPos top) {
        int least = 99;
        for (int k = 0; k < 9; k++) {
            int n = 0;
            while (n < 20 && !dreams.getBlockState(top.add(k % 3 - 1, -n - 1, k / 3 - 1)).isAir()) {
                n++;
            }
            least = Math.min(least, n);
        }
        return least;
    }

    private static void sleep() {
        p.teleport(ow, home.getX() + 0.5, Y, home.getZ() + 0.5, 0.0F, 0.0F);
        p.removeStatusEffect(ModEffects.WEARINESS);
        SleepManager.fallAsleep(p, false);
    }

    private static void wake(ServerPlayerEntity who) {
        if (SleepManager.isAsleep(who)) {
            SleepManager.wake(who, SleepManager.Wake.WOKEN, 0.0F, null);
        }
        who.removeStatusEffect(ModEffects.WEARINESS);
    }

    /** Free spots of the room with the bed to stand a thing on: on solid ground, with air over them, a little way from the bed and from one another. */
    private static List<BlockPos> roomSpots() {
        List<BlockPos> out = new ArrayList<>();
        for (int r = 2; r <= Loom.HOME_R - 2; r++) {
            for (BlockPos c : BlockPos.iterate(o.add(-r, -1, -r), o.add(r, 1, r))) {
                if (Math.max(Math.abs(c.getX() - o.getX()), Math.abs(c.getZ() - o.getZ())) != r || !dreams.getBlockState(c).isAir() || !dreams.getBlockState(c.up()).isAir()
                    || !dreams.getBlockState(c.down()).isSolidBlock(dreams, c.down()) || dreams.getBlockState(c.down()).hasBlockEntity()) {
                    continue;
                }
                boolean apart = true;
                for (BlockPos had : out) {
                    apart &= had.getSquaredDistance(c) >= 4.0;
                }
                if (apart) {
                    out.add(c.toImmutable());
                }
            }
        }
        return out;
    }

    private static boolean place(Item item, BlockPos at) {
        p.setStackInHand(Hand.MAIN_HAND, new ItemStack(item));
        p.interactionManager.interactBlock(p, dreams, p.getMainHandStack(), Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(at.down()).add(0.0, 0.5, 0.0), Direction.UP, at.down(), false));
        return !dreams.getBlockState(at).isAir();
    }

    private static ItemStack weaveAt(StationBlockEntity be, int ticks, ItemStack... in) {
        for (int i = 0; i < StationBlockEntity.INPUTS; i++) {
            be.setStack(i, i < in.length ? in[i] : ItemStack.EMPTY);
        }
        be.setStack(StationBlockEntity.OUTPUT, ItemStack.EMPTY);
        for (int n = 0; n < ticks + 5; n++) {
            StationBlockEntity.tick(dreams, be.getPos(), dreams.getBlockState(be.getPos()), be);
        }
        ItemStack out = be.getStack(StationBlockEntity.OUTPUT).copy();
        be.setStack(StationBlockEntity.OUTPUT, ItemStack.EMPTY);
        return out;
    }

    private static UninvitedEntity walker(BlockPos from, BlockPos to) {
        UninvitedEntity u = ModEntities.UNINVITED.create(dreams);
        u.setMode(UninvitedEntity.WALKER);
        u.setHost(p.getUuid());
        u.refreshPositionAndAngles(to.getX() + 0.5, to.getY(), to.getZ() + 0.5, 0.0F, 0.0F);
        u.walk(List.of(from, to), null);
        u.paused = true;
        dreams.spawnEntity(u);
        return u;
    }

    static void script(MinecraftServer server) {
        final NbtList[] put = new NbtList[1];
        after(5, () -> {
            p = DevSelfTest.p;
            ow = DevSelfTest.ow;
            Y = DevSelfTest.Y;
            home = DevSelfTest.home;
            dreams = DreamWorld.world(server);
            wake(p);
            p.clearStatusEffects();
            DevSelfTest.day();
            Rules.set(Rules.Mode.WAR);
            Nights.forced = 0;
            Nightmares.quiet = true;
            com.windykindy49.dreamrift.core.Uninvited.forced = 0;
            Dreamer d = d();
            rankBefore = d.rank;
            memoryBefore = d.memory.copy();
            d.rank = Dreamer.RANK_WEAVER;
            d.badDream = false;
            d.nightmare = "";
            d.memory = new NbtCompound();
            for (String c : new String[]{"isles_woven", "snares_sprung", "loops_turned", "floors_given", "uninvited_seized", "uninvited_trapped", "guardian_blows"}) {
                d.counters.remove(c);
            }
            d.known.removeIf(k -> k.equals("entry.loom") || k.equals("entry.woven_island") || k.equals("entry.traps") || k.equals("entry.guardians"));
            put[0] = p.getInventory().writeNbt(new NbtList());
            p.getInventory().clear();
            ok = true;

            // ---- what is written down, and what is made
            int looms = 0;
            for (StationRecipe r : server.getRecipeManager().listAllOfType(StationRecipe.TYPE)) {
                looms += r.station.equals("loom") ? 1 : 0;
            }
            int[] ground = new int[1];
            Snapshot.each(Loom.fresh(), (dx, dy, dz, state) -> ground[0] += dy == -1 && (state.isOf(ModBlocks.DREAMSTONE) || state.isOf(ModBlocks.CLOUD_WOOL)) ? 1 : 1000);
            check("the book has pages for the loom, the woven islands, the traps and the guardians; the loom has its recipe and weaves six things; a new island is a round of ground and nothing else",
                Sonnik.ENTRIES.containsAll(List.of("loom", "woven_island", "traps", "guardians")) && server.getRecipeManager().get(Dreamrift.id("dream_loom")).isPresent() && looms == 6
                    && ground[0] > 70 && ground[0] < 110);
            p.setStackInHand(Hand.MAIN_HAND, new ItemStack(ModItems.WOVEN_ISLAND));
            boolean awake = !Loom.weave(p) && "own_dream".equals(Loom.cannotSet(p, home.up(), true)) && Loom.isles(d).isEmpty();
            check("nothing of the loom is set down or given awake", awake);
            p.getInventory().clear();
            sleep();
        });
        after(30, () -> {
            Dreamer d = d();
            ok = Loom.inOwnDream(p);
            check("the dreamer is in a dream of their own", ok);
            if (!ok) {
                return;
            }
            o = DreamWorld.origin(d.home());
            spots = roomSpots();
            ok = spots.size() >= 8;
            if (!ok) {
                Dreamrift.LOG.info("SELFTEST note: only " + spots.size() + " free spots in the room with the bed");
                check("the room with the bed has room for the things of the loom", false);
                return;
            }
            // ---- the loom
            loomAt = spots.get(0);
            boolean far = "loom_far".equals(Loom.cannotSet(p, o.add(Loom.HOME_R + 3, 0, 0), true)) && Loom.cannotSet(p, loomAt, true) == null && Loom.cannotSet(p, o.add(20, 0, 0), false) == null;
            boolean set = place(ModItems.DREAM_LOOM, loomAt) && dreams.getBlockState(loomAt).isOf(ModBlocks.DREAM_LOOM);
            check("the loom is set up by the bed and no further; the dream keeps where it stands, and the book knows it", far && set && d.memory.contains(Loom.LOOM_KEY) && loomAt.equals(d.loomAt)
                && Sonnik.knows(d, "loom") && "loom_one".equals(Loom.cannotSet(p, spots.get(1), true)));
            ok = set && dreams.getBlockEntity(loomAt) instanceof StationBlockEntity;
            if (!ok) {
                return;
            }
            StationBlockEntity be = (StationBlockEntity)dreams.getBlockEntity(loomAt);
            ItemStack island = weaveAt(be, 200, new ItemStack(ModItems.DREAMSTONE, 16), new ItemStack(ModItems.CLOUD_WOOL, 8), new ItemStack(ModItems.DREAM, 16));
            ItemStack snares = weaveAt(be, 80, new ItemStack(ModItems.DREAM, 6), new ItemStack(ModItems.CLOUD_WOOL, 2));
            ItemStack floors = weaveAt(be, 80, new ItemStack(ModItems.DREAMSTONE, 4), new ItemStack(ModItems.DREAM, 6));
            ItemStack loop = weaveAt(be, 120, new ItemStack(ModItems.MOON_GLASS), new ItemStack(ModItems.RAW_ONIRITE), new ItemStack(ModItems.DREAM, 8));
            ItemStack post = weaveAt(be, 200, new ItemStack(ModItems.SLEEP_LOG, 2), new ItemStack(ModItems.NIGHTMARE_TROPHY), new ItemStack(ModItems.DREAM, 16));
            ItemStack nothing = weaveAt(be, 200, new ItemStack(ModItems.DREAMSTONE, 15), new ItemStack(ModItems.CLOUD_WOOL, 8), new ItemStack(ModItems.DREAM, 16));
            check("in a dream the loom weaves: an island of sixteen dream stone, eight cloud wool and sixteen dreams; two snares; four false floors; a loop; a post; and of too little, nothing",
                island.isOf(ModItems.WOVEN_ISLAND) && island.getCount() == 1 && snares.isOf(ModItems.DREAM_SNARE) && snares.getCount() == 2 && floors.isOf(ModItems.FALSE_FLOOR) && floors.getCount() == 4
                    && loop.isOf(ModItems.DREAM_LOOP) && loop.getCount() == 1 && post.isOf(ModItems.GUARDIAN_POST) && post.getCount() == 1 && nothing.isEmpty());
            // what is left on it when the dreamer wakes
            for (int i = 0; i < StationBlockEntity.INPUTS; i++) {
                be.setStack(i, ItemStack.EMPTY);
            }
            be.setStack(0, new ItemStack(ModItems.DREAM, 3));

            // ---- islands are given to the dream
            int given = 0;
            for (int n = 0; n < 4; n++) {
                ItemStack roll = new ItemStack(ModItems.WOVEN_ISLAND);
                p.setStackInHand(Hand.MAIN_HAND, roll);
                roll.use(dreams, p, Hand.MAIN_HAND);
                given += p.getMainHandStack().isEmpty() ? 1 : 0;
            }
            check("a woven island used in one's own dream is given to it; the dream holds three and takes no fourth", given == Loom.ISLES && Loom.isles(d).size() == Loom.ISLES && d.count("isles_woven") == 3
                && Sonnik.knows(d, "woven_island") && d.wovenAt.isEmpty());
            p.getInventory().clear();

            // ---- the traps and the posts, about the bed
            snareAt = spots.get(1);
            loopAt = spots.get(2);
            floorAt = spots.get(3).down();
            post1 = spots.get(4);
            post2 = spots.get(5);
            post3 = spots.get(6);
            boolean laid = place(ModItems.DREAM_SNARE, snareAt) && place(ModItems.DREAM_LOOP, loopAt);
            dreams.setBlockState(floorAt, ModBlocks.FALSE_FLOOR.getDefaultState());
            boolean guarded = place(ModItems.GUARDIAN_POST, post1);
            int one = dreams.getEntitiesByClass(WovenGuardianEntity.class, new Box(o).expand(40.0), g -> true).size();
            guarded &= place(ModItems.GUARDIAN_POST, post2) && place(ModItems.GUARDIAN_POST, post3);
            List<WovenGuardianEntity> guards = dreams.getEntitiesByClass(WovenGuardianEntity.class, new Box(o).expand(40.0), g -> true);
            check("a snare and a loop are set down on the ground of one's own dream; a post has its guardian by it at once, and no more than two wake in one dream", laid && guarded && one == 1
                && guards.size() == Loom.GUARDIANS && guards.stream().allMatch(g -> p.getUuid().equals(g.getOwner())) && Sonnik.knows(d, "guardians"));
            wake(p);
        });
        after(10, () -> {
            if (!ok) {
                return;
            }
            Dreamer d = d();
            NbtList homeThings = d.memory.getList(Loom.HOME_KEY, NbtElement.COMPOUND_TYPE);
            NbtCompound left = d.memory.getCompound(Loom.LOOM_ITEMS);
            check("on waking the dream keeps what stood about the bed (six things), what lay on the loom, and three islands", homeThings.size() == 6 && left.getList("Items", NbtElement.COMPOUND_TYPE).size() == 1
                && Loom.isles(d).size() == 3 && dreams.getBlockState(loomAt).isAir());
            sleep();
        });
        after(30, () -> {
            if (!ok) {
                return;
            }
            Dreamer d = d();
            o = DreamWorld.origin(d.home());
            // ---- the second night: everything is there again
            boolean loom = dreams.getBlockState(loomAt).isOf(ModBlocks.DREAM_LOOM) && loomAt.equals(d.loomAt) && dreams.getBlockEntity(loomAt) instanceof StationBlockEntity be
                && be.getStack(0).isOf(ModItems.DREAM) && be.getStack(0).getCount() == 3;
            check("the next night the loom stands where it stood, with what was left on it", loom);
            boolean traps = dreams.getBlockState(snareAt).isOf(ModBlocks.DREAM_SNARE) && !dreams.getBlockState(snareAt).get(LoomBlocks.Snare.SPRUNG) && dreams.getBlockState(loopAt).isOf(ModBlocks.DREAM_LOOP)
                && dreams.getBlockState(floorAt).isOf(ModBlocks.FALSE_FLOOR) && dreams.getBlockState(post1).isOf(ModBlocks.GUARDIAN_POST) && dreams.getBlockState(post3).isOf(ModBlocks.GUARDIAN_POST);
            List<WovenGuardianEntity> guards = dreams.getEntitiesByClass(WovenGuardianEntity.class, new Box(o).expand(60.0), g -> true);
            check("so do the snare, the loop, the false floor and the posts; and two guardians stand by two of the three posts", traps && guards.size() == Loom.GUARDIANS);
            // the islands
            ok = d.wovenAt.size() == 3;
            BlockPos start = null;
            for (BlockPos c : BlockPos.iterate(o.add(-3, -1, -3), o.add(3, 1, 3))) {
                if (start == null && stand(c) && c.getSquaredDistance(o) >= 2.0) {
                    start = c.toImmutable();
                }
            }
            Set<BlockPos> walked = start == null ? Set.of() : PlayerDreams.reach(dreams, List.of(start), o);
            int reached = 0, rightFar = 0, grounded = 0, shallow = 0;
            for (BlockPos at : d.wovenAt) {
                rightFar += Math.abs(Math.sqrt(at.getSquaredDistance(o)) - Loom.FAR) < 1.5 ? 1 : 0;
                grounded += dreams.getBlockState(at.down()).isOf(ModBlocks.DREAMSTONE) && dreams.getBlockState(at).isAir() ? 1 : 0;
                shallow += deep(at) >= 3 && deep(at) <= 8 ? 1 : 0;
                boolean on = false;
                for (BlockPos c : BlockPos.iterate(at.add(-3, 0, -3), at.add(3, 0, 3))) {
                    on |= walked.contains(c);
                }
                reached += on ? 1 : 0;
            }
            Dreamrift.LOG.info("SELFTEST note: woven islands at " + d.wovenAt + ", walked " + walked.size() + " spots from " + start + ", reached " + reached);
            check("the three woven islands have risen in the ring of the dream, each a round of dream stone with its underside; each can be walked to from the bed", ok && rightFar == 3 && grounded == 3
                && shallow == 3 && reached == 3);
            if (!ok) {
                return;
            }
            // ---- building on one, and emptying another
            isle0 = d.wovenAt.get(0);
            dreams.setBlockState(isle0.add(1, 0, 0), ModBlocks.SLEEP_PLANKS.getDefaultState());
            dreams.setBlockState(isle0.add(1, 1, 0), ModBlocks.MOON_GLASS.getDefaultState());
            dreams.setBlockState(isle0.add(0, 0, 2), Blocks.CHEST.getDefaultState());
            dreams.setBlockState(isle0.add(-1, 0, 0), ModBlocks.DREAM_SNARE.getDefaultState().with(LoomBlocks.Snare.SPRUNG, true));
            dreams.setBlockState(isle0.add(3, -1, 0), Blocks.AIR.getDefaultState());
            BlockPos gone = d.wovenAt.get(2);
            for (BlockPos c : BlockPos.iterate(gone.add(-Loom.R, -Loom.DOWN, -Loom.R), gone.add(Loom.R, Loom.UP, Loom.R))) {
                if (!dreams.getBlockState(c).isAir()) {
                    dreams.setBlockState(c, Blocks.AIR.getDefaultState());
                }
            }

            // ---- a stranger comes in
            q = DevSelfTest.fake(server, "Stranger7");
            dq().awakened = true;
            dq().rank = Dreamer.RANK_LUCID;
            q.teleport(ow, home.getX() + 2.5, Y, home.getZ() + 0.5, 0.0F, 0.0F);
            q.setStackInHand(Hand.MAIN_HAND, new ItemStack(ModItems.DREAM_SPINDLE));
            SleepingBodyEntity body = SleepManager.body(p.getUuid());
            ActionResult in = body == null ? ActionResult.FAIL : UseEntityCallback.EVENT.invoker().interact(q, ow, Hand.MAIN_HAND, body, null);
            ok = in == ActionResult.SUCCESS && SleepManager.isDreaming(q) && dq().intruder;
            check("a stranger lies down by the body and is in the dream, unasked", ok && p.getUuid().equals(Loom.unasked(q)) && Loom.unasked(p) == null && dq().cameIn != null);
            // the guardians are held still while the traps are tried, or they would have the stranger out of the dream before the traps had their turn
            for (WovenGuardianEntity g : dreams.getEntitiesByClass(WovenGuardianEntity.class, new Box(o).expand(60.0), g -> true)) {
                g.setAiDisabled(true);
            }
        });
        after(10, () -> {
            if (!ok) {
                return;
            }
            Dreamer d = d();
            // ---- the snare
            BlockState snare = dreams.getBlockState(snareAt);
            Loom.snare(dreams, snareAt, snare, p);
            boolean ownerFree = !dreams.getBlockState(snareAt).get(LoomBlocks.Snare.SPRUNG) && !p.hasStatusEffect(StatusEffects.SLOWNESS);
            q.teleport(dreams, snareAt.getX() + 0.5, snareAt.getY(), snareAt.getZ() + 0.5, 0.0F, 0.0F);
            Loom.snare(dreams, snareAt, snare, q);
            check("a snare lets its owner be; a stranger it holds fast and shows, and tells the owner; then it is spent", ownerFree && dreams.getBlockState(snareAt).get(LoomBlocks.Snare.SPRUNG)
                && q.hasStatusEffect(StatusEffects.SLOWNESS) && q.getStatusEffect(StatusEffects.SLOWNESS).getDuration() == Loom.SNARE_HOLDS && q.hasStatusEffect(StatusEffects.GLOWING)
                && d.count("snares_sprung") == 1 && Sonnik.knows(d, "traps"));
            // ---- the loop
            before = p.getPos();
            Loom.loop(dreams, loopAt, p);
            // (the stranger steps onto it as one who plays does: whoever is carried off in the middle of a step is put back by the server to where the step began)
            check("there is a side to come to the loop from", DevSelfTest.stepOnto(q, dreams, loopAt));
        });
        after(2, () -> {
            if (!ok) {
                return;
            }
            ownerStays = p.getPos().distanceTo(before) < 0.6;
            looped = q.getPos().distanceTo(dq().cameIn) < 0.6;
            DevSelfTest.stepOnto(q, dreams, loopAt);
        });
        after(2, () -> {
            if (!ok) {
                return;
            }
            Dreamer d = d();
            boolean rest = q.getPos().distanceTo(dq().cameIn) > 1.0;
            check("a loop lets its owner be; a stranger it sets back where they came in, and leaves them be for a few breaths after", ownerStays && looped && rest && d.count("loops_turned") == 1);
            // ---- the false floor
            BlockState floor = dreams.getBlockState(floorAt);
            Loom.falseFloor(dreams, floorAt, floor, p);
            boolean ownerBorne = !dreams.getBlockTickScheduler().isQueued(floorAt, ModBlocks.FALSE_FLOOR);
            q.teleport(dreams, floorAt.getX() + 0.5, floorAt.getY() + 1.0, floorAt.getZ() + 0.5, 0.0F, 0.0F);
            Loom.falseFloor(dreams, floorAt, floor, q);
            check("a false floor bears its owner; under a stranger it is about to give", ownerBorne && dreams.getBlockTickScheduler().isQueued(floorAt, ModBlocks.FALSE_FLOOR) && !open(floorAt)
                && d.count("floors_given") == 1);
        });
        after(LoomBlocks.FalseFloor.GIVES_AFTER + 4, () -> {
            if (!ok) {
                return;
            }
            check("a moment later it is not there", dreams.getBlockState(floorAt).isOf(ModBlocks.FALSE_FLOOR) && dreams.getBlockState(floorAt).get(LoomBlocks.FalseFloor.OPEN) && open(floorAt));
        });
        after(LoomBlocks.FalseFloor.SHUTS_AFTER + 4, () -> {
            if (!ok) {
                return;
            }
            check("and five seconds after that it is whole again", dreams.getBlockState(floorAt).isOf(ModBlocks.FALSE_FLOOR) && !dreams.getBlockState(floorAt).get(LoomBlocks.FalseFloor.OPEN) && !open(floorAt)
                && !dreams.getBlockTickScheduler().isQueued(floorAt, ModBlocks.FALSE_FLOOR));
            // ---- a guardian and the stranger (who has been in the world long enough by now to be struck at all)
            WovenGuardianEntity guard = dreams.getEntitiesByClass(WovenGuardianEntity.class, new Box(o).expand(60.0), g -> true).get(0);
            q.clearStatusEffects();
            q.setHealth(20.0F);
            q.teleport(dreams, guard.getX() + 1.2, guard.getY(), guard.getZ(), 0.0F, 0.0F);
            Vec3d stood = p.getPos();
            guard.strike(dreams, q);
            Dreamrift.LOG.info("SELFTEST note: after a guardian's blow the stranger has " + q.getHealth() + " of life, blows " + d().count("guardian_blows") + ", difficulty " + dreams.getDifficulty());
            check("a woven guardian strikes a stranger: five points before armour, on any difficulty", Math.abs(q.getHealth() - (20.0F - WovenGuardianEntity.BLOW)) < 0.01F && d().count("guardian_blows") == 1
                && !guard.damage(dreams.getDamageSources().playerAttack(p), 100.0F) && guard.isAlive());
            boolean cut = guard.damage(dreams.getDamageSources().playerAttack(q), 1000.0F);
            check("its owner cannot cut it down; a stranger can", cut && !guard.isAlive());
            // the other one is let go, with the stranger a few steps from its post
            WovenGuardianEntity other = dreams.getEntitiesByClass(WovenGuardianEntity.class, new Box(o).expand(60.0), g -> g.isAlive()).get(0);
            other.setAiDisabled(false);
            q.setHealth(20.0F);
            BlockPos by = DreamWorld.standNear(dreams, other.getBlockPos().add(2, 0, 1));
            q.teleport(dreams, by.getX() + 0.5, by.getY(), by.getZ() + 0.5, 0.0F, 0.0F);
        });
        after(70, () -> {
            if (!ok) {
                return;
            }
            WovenGuardianEntity other = dreams.getEntitiesByClass(WovenGuardianEntity.class, new Box(o).expand(60.0), g -> g.isAlive()).get(0);
            Dreamrift.LOG.info("SELFTEST note: left to itself for seventy ticks a guardian struck " + (d().count("guardian_blows") - 1) + " times; the stranger has " + q.getHealth() + " of life, dreaming "
                + SleepManager.isDreaming(q));
            check("left to itself, a guardian goes for a stranger within reach of its post and strikes them", d().count("guardian_blows") >= 3);
            other.setAiDisabled(true);
        });
        after(4, () -> {
            if (!ok) {
                return;
            }
            Dreamer d = d();
            // ---- the night guest and the things of the loom
            BlockPos a = spots.get(7), b = loopAt;
            UninvitedEntity held = walker(a, snareAt);
            dreams.setBlockState(snareAt, ModBlocks.DREAM_SNARE.getDefaultState());
            Loom.snare(dreams, snareAt, dreams.getBlockState(snareAt), held);
            boolean snared = held.heldFor() == Loom.SNARE_HOLDS && dreams.getBlockState(snareAt).get(LoomBlocks.Snare.SPRUNG) && p.getUuid().equals(Loom.unasked(held));
            UninvitedEntity turned = walker(a, b);
            Loom.loop(dreams, loopAt, turned);
            boolean looped = turned.stepIndex() == 0 && turned.getBlockPos().equals(a);
            UninvitedEntity fell = walker(a, floorAt.up());
            dreams.setBlockState(floorAt, ModBlocks.FALSE_FLOOR.getDefaultState());
            Loom.falseFloor(dreams, floorAt, dreams.getBlockState(floorAt), fell);
            boolean fled = fell.getState() == UninvitedEntity.FLEEING && d.count("uninvited_trapped") == 1 && Loom.unasked(fell) == null;
            check("the night guest is a stranger like any other: a snare holds him, a loop sets him back at the start of his way, a false floor sends him running", snared && looped && fled);
            WovenGuardianEntity guard = dreams.getEntitiesByClass(WovenGuardianEntity.class, new Box(o).expand(60.0), g -> g.isAlive()).get(0);
            UninvitedEntity seized = walker(a, post2.north());
            guard.strike(dreams, seized);
            int dropped = 0;
            for (ItemEntity e : dreams.getEntitiesByClass(ItemEntity.class, new Box(post2).expand(5.0), e -> e.getStack().isOf(ModItems.DREAM))) {
                dropped += e.getStack().getCount();
            }
            check("a guardian lays hold of him: he drops dreams and makes off, and it is counted", seized.getState() == UninvitedEntity.FLEEING && dropped >= 4 && d.count("uninvited_seized") == 1);
            for (UninvitedEntity u : new UninvitedEntity[]{held, turned, fell, seized}) {
                u.discard();
            }
            wake(q);
            wake(p);
        });
        after(10, () -> {
            if (!ok) {
                return;
            }
            check("an island with nothing left on it has come undone: the dream has two now", Loom.isles(d()).size() == 2);
            sleep();
        });
        after(30, () -> {
            if (!ok) {
                return;
            }
            Dreamer d = d();
            // ---- the third night: what was built stands, what holds things does not, a sprung snare is set again, nothing has grown
            ok = d.wovenAt.size() == 2;
            if (!ok) {
                check("two woven islands rise on the third night", false);
                return;
            }
            BlockPos at = d.wovenAt.get(0);
            boolean built = dreams.getBlockState(at.add(1, 0, 0)).isOf(ModBlocks.SLEEP_PLANKS) && dreams.getBlockState(at.add(1, 1, 0)).isOf(ModBlocks.MOON_GLASS);
            boolean chest = dreams.getBlockState(at.add(0, 0, 2)).isAir();
            boolean snare = dreams.getBlockState(at.add(-1, 0, 0)).isOf(ModBlocks.DREAM_SNARE) && !dreams.getBlockState(at.add(-1, 0, 0)).get(LoomBlocks.Snare.SPRUNG);
            boolean hole = dreams.getBlockState(at.add(3, -1, 0)).isAir() && dreams.getBlockState(at.add(3, -2, 0)).isAir();
            int deep = deep(at);
            boolean same = deep >= 3 && deep <= 8 && dreams.getBlockState(at.down()).isOf(ModBlocks.DREAMSTONE);
            Dreamrift.LOG.info("SELFTEST note: the island on the third night: built " + built + ", chest gone " + chest + ", snare set " + snare + ", hole " + hole + ", no deeper " + same + " (" + deep + ")");
            check("what was built on a woven island stands there the next night, block for block; a chest does not; a sprung snare is set again; a hole stays a hole; the island has not grown",
                built && chest && snare && hole && same);
            boolean guards = dreams.getEntitiesByClass(WovenGuardianEntity.class, new Box(o).expand(60.0), g -> true).size() == Loom.GUARDIANS;
            boolean spring = dreams.getBlockState(snareAt).isOf(ModBlocks.DREAM_SNARE) && !dreams.getBlockState(snareAt).get(LoomBlocks.Snare.SPRUNG)
                && dreams.getBlockState(floorAt).isOf(ModBlocks.FALSE_FLOOR) && !dreams.getBlockState(floorAt).get(LoomBlocks.FalseFloor.OPEN);
            check("a guardian that was cut down is by its post again, and the traps about the bed are set again", guards && spring);
            // ---- the loom is taken up
            boolean raised = p.interactionManager.tryBreakBlock(loomAt);
            check("its Weaver takes the loom up: the dream keeps it no more", raised && !d.memory.contains(Loom.LOOM_KEY) && d.loomAt == null);
            wake(p);
        });
        after(10, () -> {
            // tidying up
            wake(p);
            if (q != null) {
                wake(q);
                q.networkHandler.onDisconnected(Text.literal("done"));
                q = null;
            }
            Dreamer d = d();
            d.rank = rankBefore;
            if (memoryBefore != null) {
                d.memory = memoryBefore;
            }
            for (String c : new String[]{"isles_woven", "snares_sprung", "loops_turned", "floors_given", "uninvited_seized", "uninvited_trapped", "guardian_blows"}) {
                d.counters.remove(c);
            }
            Loom.reset();
            p.getInventory().clear();
            p.getInventory().readNbt(put[0]);
            p.clearStatusEffects();
            p.setHealth(20.0F);
            p.teleport(ow, home.getX() + 0.5, Y, home.getZ() + 0.5, 0.0F, 0.0F);
            DevSelfTest.day();
        });
    }
}
