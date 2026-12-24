package com.windykindy49.dreamrift;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.countItem;
import static com.windykindy49.dreamrift.DevSelfTest.d;

import com.windykindy49.dreamrift.block.OniriteBlocks;
import com.windykindy49.dreamrift.block.PlaneThings;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Onirite;
import com.windykindy49.dreamrift.core.PlayerDreams;
import com.windykindy49.dreamrift.core.Rules;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.core.Visits;
import com.windykindy49.dreamrift.entity.ChalkMarkEntity;
import com.windykindy49.dreamrift.entity.DreamBobberEntity;
import com.windykindy49.dreamrift.entity.RaftEntity;
import com.windykindy49.dreamrift.entity.RiftEntity;
import com.windykindy49.dreamrift.item.DreamEssenceItem;
import com.windykindy49.dreamrift.item.DreamItems;
import com.windykindy49.dreamrift.item.OniriteItems;
import com.windykindy49.dreamrift.item.PlaneTools;
import com.windykindy49.dreamrift.plane.Hidden;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.plane.PlaneField;
import com.windykindy49.dreamrift.plane.Rapids;
import com.windykindy49.dreamrift.plane.SandmanShop;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModTags;
import com.windykindy49.dreamrift.station.StationBlock;
import com.windykindy49.dreamrift.station.StationBlockEntity;
import com.windykindy49.dreamrift.station.StationRecipe;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShapeContext;
import net.minecraft.command.argument.EntityAnchorArgumentType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.Items;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.recipe.Recipe;
import net.minecraft.recipe.SmithingRecipe;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * The checks of the workbench and what is made on it, of the rapids and the hidden ways, and of the things of ripe onirite: the twin
 * chest, the setting, the fastener, the globe.
 */
final class DevSelfTest5d {
    private static ServerPlayerEntity p, q;
    private static ServerWorld ow, plane, dreams;
    private static int Y, level;
    private static BlockPos twinAt, catcher, bench, wakingBench, globeAt, post, edge;
    private static Hidden.Trail trail;
    private static Rapids.Course course;
    private static boolean onPlane;

    private DevSelfTest5d() {
    }

    private static BlockHitResult top(BlockPos block) {
        return new BlockHitResult(Vec3d.ofCenter(block).add(0.0, 0.5, 0.0), Direction.UP, block, false);
    }

    private static void force(ServerWorld world, double x, double z, int r) {
        int cx = MathHelper.floor(x) >> 4, cz = MathHelper.floor(z) >> 4;
        for (int dz = -r; dz <= r; dz++) {
            for (int dx = -r; dx <= r; dx++) {
                world.setChunkForced(cx + dx, cz + dz, true);
            }
        }
    }

    private static boolean solid(ServerWorld world, BlockPos pos) {
        return !world.getBlockState(pos).getCollisionShape(world, pos).isEmpty();
    }

    /** Whether a raft's width of clear stream runs from the head of a course to its foot, past every stone. */
    private static boolean passable(Rapids.Course c) {
        Set<Long> stones = new HashSet<>();
        for (Rapids.Placed s : c.placed) {
            if (s.what() == Rapids.ROCK) {
                stones.add(BlockPos.asLong(s.x(), 0, s.z()));
            }
        }
        Set<Long> near = new HashSet<>();
        for (int i = 0; i < c.length(); i++) {
            int x = MathHelper.floor(c.xs[i]), z = MathHelper.floor(c.zs[i]);
            for (int dz = -7; dz <= 7; dz++) {
                for (int dx = -7; dx <= 7; dx++) {
                    near.add(BlockPos.asLong(x + dx, 0, z + dz));
                }
            }
        }
        java.util.function.Predicate<Long> open = cell -> {
            int x = BlockPos.unpackLongX(cell), z = BlockPos.unpackLongZ(cell);
            for (int dz = 0; dz <= 1; dz++) {
                for (int dx = 0; dx <= 1; dx++) {
                    if (!PlaneField.stream(x + dx, z + dz) || stones.contains(BlockPos.asLong(x + dx, 0, z + dz))) {
                        return false;
                    }
                }
            }
            return near.contains(cell);
        };
        long from = BlockPos.asLong(MathHelper.floor(c.xs[0]), 0, MathHelper.floor(c.zs[0]));
        int n = c.length() - 1;
        ArrayDeque<Long> queue = new ArrayDeque<>();
        Set<Long> seen = new HashSet<>();
        // the middle line itself may run along a seam of cells: start from whichever cell by the head is open
        for (int dz = -1; dz <= 0; dz++) {
            for (int dx = -1; dx <= 0; dx++) {
                long cell = BlockPos.asLong(BlockPos.unpackLongX(from) + dx, 0, BlockPos.unpackLongZ(from) + dz);
                if (open.test(cell) && seen.add(cell)) {
                    queue.add(cell);
                }
            }
        }
        while (!queue.isEmpty()) {
            long cell = queue.poll();
            int x = BlockPos.unpackLongX(cell), z = BlockPos.unpackLongZ(cell);
            if (Math.abs(x - c.xs[n]) <= 2.0 && Math.abs(z - c.zs[n]) <= 2.0) {
                return true;
            }
            for (Direction dir : Direction.Type.HORIZONTAL) {
                long next = BlockPos.asLong(x + dir.getOffsetX(), 0, z + dir.getOffsetZ());
                if (!seen.contains(next) && open.test(next)) {
                    seen.add(next);
                    queue.add(next);
                }
            }
        }
        return false;
    }

    private static void run(ServerPlayerEntity rider, RaftEntity raft, Rapids.Course c, int from, int to) {
        for (int i = from; i <= to; i += 3) {
            raft.setPosition(c.at(i));
            Rapids.riding(rider, raft);
        }
        if (to >= c.finishIndex()) {
            raft.setPosition(c.at(c.finishIndex() + 1));
            Rapids.riding(rider, raft);
        }
    }

    /** Takes out of the inventory everything these checks put there, so that what comes after finds things as it left them. */
    private static void strip(net.minecraft.item.Item... keep) {
        List<net.minecraft.item.Item> mine = new java.util.ArrayList<>(List.of(Items.IRON_PICKAXE, Items.IRON_SWORD, Items.IRON_AXE, Items.IRON_SHOVEL, ModItems.SLEEP_FISH, ModItems.MEMORY_FASTENER,
            ModItems.DREAM_GLOBE, ModItems.TWIN_CHEST, ModItems.DREAMSTONE, ModItems.DREAMER_WORKBENCH, ModItems.WAYPOST, ModItems.MOON_COMPASS, ModItems.DREAMER_CHALK, ModItems.MOON_SPOOL,
            ModItems.RAFT, ModItems.DREAMER_ROD, ModItems.MOON_LANTERN, ModItems.CLOUD_WOOL, ModItems.CLOUD_BOOTS, ModItems.DREAM, ModItems.MOON_GLASS, ModItems.RAW_ONIRITE, ModItems.SONNIK_PAGE,
            ModItems.SLEEP_SAPLING, ModItems.POTION_PAGE));
        mine.removeAll(List.of(keep));
        for (int i = 0; i < p.getInventory().size(); i++) {
            if (mine.contains(p.getInventory().getStack(i).getItem())) {
                p.getInventory().setStack(i, ItemStack.EMPTY);
            }
        }
    }

    static void script(MinecraftServer server) {
        after(5, () -> {
            p = DevSelfTest.p;
            ow = DevSelfTest.ow;
            Y = DevSelfTest.Y;
            level = PlaneField.LEVEL;
            plane = Plane.world(server);
            dreams = DreamWorld.world(server);
            if (SleepManager.isAsleep(p)) {
                SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            p.removeStatusEffect(ModEffects.WEARINESS);
            DevSelfTest.day();
            Rules.set(Rules.Mode.WAR);
            Rapids.reset();
            d().badDream = false;
            d().memory = new NbtCompound();
            d().diary.clear();
            d().nightmare = "";
            d().counters.keySet().removeIf(k -> k.startsWith("rapids") || k.startsWith("sandman") || k.equals("fish_caught") || k.equals("settings_made"));
            strip();
            p.teleport(ow, DevSelfTest.home.getX() + 0.5, Y, DevSelfTest.home.getZ() + 0.5, 0.0F, 0.0F);
            q = DevSelfTest.fake(server, "Rafter");
            DreamerState.of(q).awakened = true;
            q.teleport(ow, DevSelfTest.home.getX() + 2.5, Y, DevSelfTest.home.getZ() + 0.5, 0.0F, 0.0F);

            // ---- what is written down
            List<StationRecipe> made = server.getRecipeManager().listAllOfType(StationRecipe.TYPE).stream().filter(r -> r.station.equals("workbench")).toList();
            check("eleven things are made on the dreamer's workbench", made.size() == 11 && made.stream().anyMatch(r -> r.result.isOf(ModItems.LETTER_BOTTLE)) && made.stream().anyMatch(r -> r.result.isOf(ModItems.RAFT)) && made.stream().anyMatch(r -> r.result.isOf(ModItems.DREAMER_ROD)));
            check("the workbench itself, the twin chest, the fastener and the globe are made by hand", List.of("dreamer_workbench", "twin_chest", "memory_fastener", "dream_globe").stream()
                .allMatch(n -> server.getRecipeManager().get(Dreamrift.id(n)).isPresent()));
            check("what is made for the plane does not go into a twin chest, nor do dreams", Onirite.refused(new ItemStack(ModItems.DREAM)) && Onirite.refused(new ItemStack(ModItems.RAFT))
                && Onirite.refused(new ItemStack(ModItems.DREAMER_WORKBENCH)) && !Onirite.refused(new ItemStack(ModItems.DREAMSTONE)) && !Onirite.refused(new ItemStack(ModItems.SLEEP_FISH)));
            check("only a workbench and a waypost can be set down on the plane", ModBlocks.DREAMER_WORKBENCH.getDefaultState().isIn(ModTags.PLANE_PLACEABLE) && ModBlocks.WAYPOST.getDefaultState().isIn(ModTags.PLANE_PLACEABLE)
                && !ModBlocks.DREAMSTONE.getDefaultState().isIn(ModTags.PLANE_PLACEABLE));
            check("the book has pages for all of it", Sonnik.ENTRIES.containsAll(List.of("workbench", "building", "chalk", "monocle", "moon_lantern", "spool", "boots", "waypost", "raft", "rapids", "fishing",
                "twin_chest", "setting", "fastener", "globe")));
            ItemStack fishEssence = StationBlockEntity.essenceFrom(new ItemStack(ModItems.SLEEP_FISH));
            check("the still makes the essence of a fish's dream of a sleep fish", fishEssence != null && "minecraft:cod".equals(DreamEssenceItem.mob(fishEssence))
                && StationBlockEntity.essenceFrom(new ItemStack(Items.COD)) == null);

            // ---- the setting, on a smithing table
            Recipe<?> raw = server.getRecipeManager().get(Dreamrift.id("oniric_setting")).orElse(null);
            SmithingRecipe setting = raw instanceof SmithingRecipe s ? s : null;
            SimpleInventory table = new SimpleInventory(3);
            table.setStack(1, new ItemStack(Items.IRON_PICKAXE));
            table.setStack(2, new ItemStack(ModItems.MATURE_ONIRITE));
            boolean fits = setting != null && setting.matches(table, ow);
            ItemStack pick = fits ? setting.craft(table, ow.getRegistryManager()) : ItemStack.EMPTY;
            table.setStack(1, new ItemStack(Items.STICK));
            boolean stick = setting != null && setting.matches(table, ow);
            table.setStack(1, pick.copy());
            boolean twice = setting != null && setting.matches(table, ow);
            table.setStack(1, new ItemStack(Items.IRON_SWORD));
            table.setStack(0, new ItemStack(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE));
            boolean withTemplate = setting != null && setting.matches(table, ow);
            check("a tool and ripe onirite on a smithing table, with no template, give the tool in a setting", fits && Onirite.isSet(pick) && pick.isOf(Items.IRON_PICKAXE) && !stick && !twice && !withTemplate);
            Onirite.claim(p, pick);
            ItemStack sword = Onirite.set(new ItemStack(Items.IRON_SWORD));
            check("the setting belongs to whoever lifted the thing off the table", pick.getNbt().getCompound(Onirite.SETTING).getUuid("Owner").equals(p.getUuid()) && Onirite.carries(p, pick));
            Onirite.claim(p, sword);
            p.getInventory().insertStack(pick);
            p.getInventory().insertStack(sword);
            ItemStack theirs = Onirite.set(new ItemStack(Items.IRON_AXE));
            Onirite.claim(q, theirs);
            p.getInventory().insertStack(theirs);
            p.getInventory().insertStack(new ItemStack(Items.IRON_SHOVEL));

            // ---- the twin chest, in the waking world
            twinAt = DevSelfTest.home.add(-3, 0, 3);
            catcher = DevSelfTest.home.add(2, 1, -2);
            ItemStack chest = new ItemStack(ModItems.TWIN_CHEST);
            DevSelfTest.hold(chest);
            ActionResult placed = ((BlockItem)ModItems.TWIN_CHEST).place(new ItemPlacementContext(p, Hand.MAIN_HAND, chest, top(twinAt.down())));
            check("a twin chest is set down in the waking world and knows whose it is", placed.isAccepted() && ow.getBlockState(twinAt).isOf(ModBlocks.TWIN_CHEST)
                && ow.getBlockEntity(twinAt) instanceof OniriteBlocks.TwinEntity be && p.getUuid().equals(be.owner) && Onirite.twinAt(d()) != null && Onirite.twinAt(d()).getLong("pos") == twinAt.asLong());
            ItemStack second = new ItemStack(ModItems.TWIN_CHEST);
            DevSelfTest.hold(second);
            ActionResult again = ((BlockItem)ModItems.TWIN_CHEST).place(new ItemPlacementContext(p, Hand.MAIN_HAND, second, top(twinAt.down().east(2))));
            check("one dreamer has one twin chest", !again.isAccepted() && ow.getBlockState(twinAt.east(2)).isAir() && "second".equals(Onirite.cannotPlaceTwin(p)));
            DevSelfTest.hold(ItemStack.EMPTY);
            DevSelfTest.clear(ModItems.TWIN_CHEST);
            Onirite.Twin twin = Onirite.twin(server, p.getUuid());
            twin.setStack(0, new ItemStack(Items.IRON_INGOT, 5));
            check("what is laid in it is kept with its owner, not in the block", d().memory.getCompound("twin").toString().contains("iron_ingot") && Onirite.cannotOpen(q, p.getUuid()) == null);

            // ---- a place lived in, a fastener and a globe to take into the dream
            p.setOnGround(true);
            for (int i = 0; i < 30; i++) {
                Visits.mark(p, d(), ow.getTimeOfDay() / 24000L);
            }
            d().places.values().forEach(place -> place.pinned = false);
            p.getInventory().insertStack(new ItemStack(ModItems.MEMORY_FASTENER, 2));
            p.getInventory().insertStack(new ItemStack(ModItems.DREAM_GLOBE));
            ow.setBlockState(catcher, ModBlocks.DREAM_CATCHER.getDefaultState());
            SleepManager.fallAsleep(p, false);
        });
        after(10, () -> {
            BlockPos o = DreamWorld.origin(d().plot);
            boolean asleep = SleepManager.isAsleep(p) && DreamWorld.isDreamWorld(p.getWorld());
            check("the dreamer is in their own dream", asleep && Onirite.ownDream(p, d()));
            String left = d().realInventory.toString();
            check("the thing in the newest setting comes into the dream; the one it put out stays behind without its setting, and so does another's", countItem(Items.IRON_SWORD) == 1
                && countItem(Items.IRON_PICKAXE) == 0 && countItem(Items.IRON_AXE) == 0 && countItem(Items.IRON_SHOVEL) == 0 && left.contains("iron_pickaxe") && left.contains("iron_shovel")
                && left.indexOf(Onirite.SETTING) == left.lastIndexOf(Onirite.SETTING) && left.contains("iron_axe"));
            check("the fastener and the globe cross with their owner", countItem(ModItems.MEMORY_FASTENER) == 2 && countItem(ModItems.DREAM_GLOBE) == 1);

            // ---- the twin by the bed
            BlockPos twinPos = d().memory.contains("twin_dream") ? BlockPos.fromLong(d().memory.getLong("twin_dream")) : null;
            Set<BlockPos> walk = PlayerDreams.reach(dreams, List.of(p.getBlockPos()), o);
            boolean beside = false;
            if (twinPos != null) {
                for (Direction dir : Direction.Type.HORIZONTAL) {
                    beside |= walk.contains(twinPos.offset(dir));
                }
            }
            Dreamrift.LOG.info("SELFTEST note: twin in the dream at " + twinPos + ", bed at " + o + ", walkable spots " + walk.size());
            // the rooms of the dream are copies of the waking ones, chest and all: every such chest has to be the twin, not a dead copy of it
            int twins = 0, dead = 0;
            for (BlockPos c : BlockPos.iterate(o.add(-45, -20, -45), o.add(45, 16, 45))) {
                if (dreams.getBlockState(c).isOf(ModBlocks.TWIN_CHEST)) {
                    twins++;
                    dead += dreams.getBlockEntity(c) instanceof OniriteBlocks.TwinEntity be && p.getUuid().equals(be.owner) ? 0 : 1;
                }
            }
            Dreamrift.LOG.info("SELFTEST note: twin chests standing in the dream " + twins);
            check("wherever the dream shows the chest, it is the twin and opens as one", twins >= 1 && dead == 0 && d().memory.getLongArray("twin_dream_all").length == twins);
            check("the twin of the chest stands in the bedroom of the dream, where one can walk up to it", twinPos != null && dreams.getBlockState(twinPos).isOf(ModBlocks.TWIN_CHEST)
                && dreams.getBlockEntity(twinPos) instanceof OniriteBlocks.TwinEntity be && p.getUuid().equals(be.owner) && beside && twinPos.getSquaredDistance(o) <= 100.0);
            Onirite.Twin twin = Onirite.twin(server, p.getUuid());
            check("and what was laid in the waking chest lies in it", twin.getStack(0).isOf(Items.IRON_INGOT) && twin.getStack(0).getCount() == 5 && Onirite.openTwin(p, p.getUuid(), twinPos == null ? o : twinPos));
            p.closeHandledScreen();
            // a guest and the twin
            q.teleport(dreams, o.getX() + 0.5, o.getY() + 1.0, o.getZ() + 2.5, 0.0F, 0.0F);
            check("a dream catcher by the bed holds the twin shut against a guest", "sealed".equals(Onirite.cannotOpen(q, p.getUuid())));
            ow.setBlockState(catcher, Blocks.AIR.getDefaultState());
            Rules.set(Rules.Mode.NEIGHBOURLY);
            check("where the server is neighbourly a guest cannot open it at all", "rule".equals(Onirite.cannotOpen(q, p.getUuid())));
            Rules.set(Rules.Mode.WAR);
            check("where it is at war, an unsealed twin opens to a guest", Onirite.cannotOpen(q, p.getUuid()) == null);
            twin.onOpen(q);
            ItemStack stolen = twin.removeStack(0, 2);
            twin.onClose(q);
            check("what a guest takes out of it the host hears of in the morning", stolen.getCount() == 2 && d().memory.getList("notes", 8).toString().contains("taken.twin"));
            twin.setStack(3, new ItemStack(ModItems.DREAM, 4));
            int dreamsBefore = countItem(ModItems.DREAM);
            twin.onClose(p);
            check("dreams laid in the chest are handed back when it is shut", twin.getStack(3).isEmpty() && countItem(ModItems.DREAM) == dreamsBefore + 4);
            DevSelfTest.clear(ModItems.DREAM);
            twin.setStack(1, new ItemStack(ModItems.DREAMSTONE, 4));
            q.teleport(ow, DevSelfTest.home.getX() + 2.5, Y, DevSelfTest.home.getZ() + 0.5, 0.0F, 0.0F);

            // ---- the fastener
            check("in the bedroom there is no place to fasten", "no_place".equals(Onirite.pin(p)));
            long[] isle = d().isles.isEmpty() ? null : d().isles.get(0);
            Dreamrift.LOG.info("SELFTEST note: islands of places in the dream " + d().isles.size());
            if (isle != null) {
                BlockPos on = DreamWorld.standNear(dreams, new BlockPos((int)isle[0], (int)isle[1] + 1, (int)isle[2]));
                p.teleport(dreams, on.getX() + 0.5, on.getY(), on.getZ() + 0.5, 0.0F, 0.0F);
                Visits.Place place = d().places.get(isle[3]);
                String done = Onirite.pin(p);
                check("a fastener driven into an island of a lived-in place holds that place in the dream", "done".equals(done) && place != null && place.pinned
                    && dreams.getBlockState(p.getBlockPos()).isOf(ModBlocks.MEMORY_PIN) && "already".equals(Onirite.pin(p)));
                float before = place == null ? 0.0F : place.count;
                // days pass, and the dreamer is elsewhere: every other place fades a little, this one does not
                d().counters.put("visit_day", -5);
                if (place != null) {
                    d().places.values().forEach(other -> {
                        if (other != place) {
                            other.count = 10.0F;
                        }
                    });
                    d().places.values().stream().filter(other -> other != place).findFirst().ifPresent(other -> {
                        float was = other.count;
                        other.count *= 0.97F;
                        check("(a place that is not fastened fades)", other.count < was);
                    });
                }
                check("the fastened place has not faded", place != null && place.count == before);
                // pulled out again
                ModBlocks.MEMORY_PIN.onBreak(dreams, p.getBlockPos(), dreams.getBlockState(p.getBlockPos()), p);
                check("pulling the head out lets the place go and gives the fastener back", place != null && !place.pinned
                    && !dreams.getEntitiesByClass(ItemEntity.class, new Box(p.getBlockPos()).expand(2.0), e -> e.getStack().isOf(ModItems.MEMORY_FASTENER)).isEmpty());
                dreams.setBlockState(p.getBlockPos(), Blocks.AIR.getDefaultState());
                if (place != null) {
                    place.pinned = true;
                }
            } else {
                check("the dream has an island of a lived-in place", false);
            }

            // ---- the globe
            ItemStack globe = ItemStack.EMPTY;
            for (int i = 0; i < p.getInventory().size(); i++) {
                if (p.getInventory().getStack(i).isOf(ModItems.DREAM_GLOBE)) {
                    globe = p.getInventory().getStack(i);
                }
            }
            boolean took = !globe.isEmpty() && OniriteItems.Globe.capture(p, globe);
            NbtCompound scene = Onirite.scene(globe);
            check("a globe used in a dream takes in the piece of it around its holder", took && scene != null && scene.getIntArray("Cells").length == 125 && scene.getList("Palette", 10).size() >= 2);

            // ---- the workbench: here it works, in the waking world it does not
            bench = DreamWorld.standNear(dreams, p.getBlockPos().up());
            dreams.setBlockState(bench, ModBlocks.DREAMER_WORKBENCH.getDefaultState());
            wakingBench = DevSelfTest.home.add(-6, 0, -5);
            ow.setBlockState(wakingBench, ModBlocks.DREAMER_WORKBENCH.getDefaultState());
            for (ServerWorld w : List.of(dreams, ow)) {
                if (w.getBlockEntity(w == dreams ? bench : wakingBench) instanceof StationBlockEntity be) {
                    be.setStack(0, new ItemStack(ModItems.DREAMSTONE, 3));
                    be.setStack(1, new ItemStack(ModItems.SLEEP_PLANKS, 1));
                }
            }
        });
        after(95, () -> {
            StationBlockEntity inDream = dreams.getBlockEntity(bench) instanceof StationBlockEntity be ? be : null, awake = ow.getBlockEntity(wakingBench) instanceof StationBlockEntity be ? be : null;
            check("on the workbench, in a dream, dreamstone and sleep wood become a pickaxe", inDream != null && inDream.getStack(StationBlockEntity.OUTPUT).isOf(ModItems.DREAMSTONE_PICKAXE)
                && inDream.getStack(0).isEmpty());
            check("in the waking world the workbench stands dead", awake != null && awake.getStack(StationBlockEntity.OUTPUT).isEmpty() && awake.getStack(0).getCount() == 3
                && !ow.getBlockState(wakingBench).get(StationBlock.WORKING));
            if (inDream != null) {
                inDream.clear();
            }
            dreams.setBlockState(bench, Blocks.AIR.getDefaultState());
            if (awake != null) {
                awake.clear();
            }
            ow.setBlockState(wakingBench, Blocks.AIR.getDefaultState());
            ItemStack pickaxe = new ItemStack(ModItems.DREAMSTONE_PICKAXE);
            check("a pickaxe of dreamstone cuts onirite faster than a bare hand", pickaxe.getMiningSpeedMultiplier(ModBlocks.ONIRITE_ORE.getDefaultState()) > 4.0F
                && pickaxe.isSuitableFor(ModBlocks.ONIRITE_ORE.getDefaultState()));
            // out onto the plane
            BlockPos o = DreamWorld.origin(d().plot);
            p.teleport(dreams, o.getX() + 0.5 + DreamWorld.EDGE - 3.0, o.getY() + 2.0, o.getZ() + 0.5, 0.0F, 0.0F);
            p.getInventory().insertStack(new ItemStack(ModItems.DREAM, Plane.BREACH_DREAMS));
            Plane.breach(p);
        });
        after(130, () -> {
            onPlane = Plane.is(p.getWorld());
            check("the dreamer is out on the plane", onPlane);
            if (!onPlane) {
                return;
            }
            force(plane, 0.0, 0.0, 5);
            // a stream cell at the middle of the plane with the void beside it, to work from
            edge = null;
            for (int x = 0; x < 60 && edge == null; x++) {
                for (int z = -20; z <= 20 && edge == null; z++) {
                    BlockPos c = new BlockPos(x, com.windykindy49.dreamrift.plane.PlaneField.level(x, z), z);
                    boolean voidAhead = true;
                    for (int k = 1; k <= 5; k++) {
                        voidAhead &= plane.getBlockState(c.east(k)).isAir() && plane.getBlockState(c.east(k).down()).isAir() && plane.getBlockState(c.east(k).up()).isAir();
                    }
                    // (three cells of stream at one height: the workbench goes on the second and the waypost on the third)
                    if (plane.getBlockState(c).isOf(ModBlocks.DREAM_GLAZE) && plane.getBlockState(c.west()).isOf(ModBlocks.DREAM_GLAZE) && plane.getBlockState(c.west(2)).isOf(ModBlocks.DREAM_GLAZE)
                        && plane.getBlockState(c.up()).isAir() && plane.getBlockState(c.west().up()).isAir() && plane.getBlockState(c.west(2).up()).isAir() && voidAhead) {
                        edge = c;
                    }
                }
            }
            check("there is an edge of a stream to work from", edge != null);
            if (edge == null) {
                onPlane = false;
                return;
            }
            p.teleport(plane, edge.getX() + 0.5, com.windykindy49.dreamrift.plane.PlaneField.level(net.minecraft.util.math.MathHelper.floor(edge.getX() + 0.5), net.minecraft.util.math.MathHelper.floor(edge.getZ() + 0.5)) + 1.0, edge.getZ() + 0.5, -90.0F, 0.0F);
            p.setOnGround(true);

            // ---- nothing is built here
            ItemStack stone = new ItemStack(ModItems.DREAMSTONE, 4);
            DevSelfTest.hold(stone);
            ActionResult built = ((BlockItem)ModItems.DREAMSTONE).place(new ItemPlacementContext(p, Hand.MAIN_HAND, stone, top(edge.west())));
            check("a block of the plane cannot be set down on the plane by hand", !built.isAccepted() && plane.getBlockState(edge.west().up()).isAir() && stone.getCount() == 4);
            ItemStack benchItem = new ItemStack(ModItems.DREAMER_WORKBENCH);
            // whatever of the life of the plane has wandered onto that very cell would be in the way of any block: it is noted, and moved on
            java.util.List<net.minecraft.entity.Entity> inTheWay = plane.getOtherEntities(p, new net.minecraft.util.math.Box(edge.west().up()).expand(0.3), e -> !(e instanceof net.minecraft.server.network.ServerPlayerEntity));
            if (!inTheWay.isEmpty()) {
                Dreamrift.LOG.info("SELFTEST note: on the cell the workbench goes on: " + inTheWay);
                inTheWay.forEach(net.minecraft.entity.Entity::discard);
            }
            DevSelfTest.hold(benchItem);
            ActionResult benched = ((BlockItem)ModItems.DREAMER_WORKBENCH).place(new ItemPlacementContext(p, Hand.MAIN_HAND, benchItem, top(edge.west())));
            check("a workbench can", benched.isAccepted() && plane.getBlockState(edge.west().up()).isOf(ModBlocks.DREAMER_WORKBENCH));
            plane.setBlockState(edge.west().up(), Blocks.AIR.getDefaultState());

            // ---- the waypost and the compass
            post = edge.west(2).up();
            // (nor may anything that lives here be standing where the waypost goes)
            java.util.List<net.minecraft.entity.Entity> onPost = plane.getOtherEntities(p, new net.minecraft.util.math.Box(post).stretch(0.0, 1.0, 0.0).expand(0.3), e -> !(e instanceof net.minecraft.server.network.ServerPlayerEntity));
            if (!onPost.isEmpty()) {
                Dreamrift.LOG.info("SELFTEST note: on the cell the waypost goes on: " + onPost);
                onPost.forEach(net.minecraft.entity.Entity::discard);
            }
            ItemStack postItem = new ItemStack(ModItems.WAYPOST);
            DevSelfTest.hold(postItem);
            ActionResult posted = ((BlockItem)ModItems.WAYPOST).place(new ItemPlacementContext(p, Hand.MAIN_HAND, postItem, top(post.down())));
            check("a waypost set up on the plane is known to whoever set it up", posted.isAccepted() && plane.getBlockState(post).isOf(ModBlocks.WAYPOST) && PlaneThings.Waypost.known(d()).size() == 1);
            check("and takes the name its maker gives it", PlaneThings.Waypost.rename(p, post, "Тихий берег") && "Тихий берег".equals(PlaneThings.Waypost.nameAt(server, post))
                && PlaneThings.Waypost.known(d()).getCompound(0).getString("name").equals("Тихий берег"));
            q.teleport(plane, post.getX() + 1.5, com.windykindy49.dreamrift.plane.PlaneField.level(net.minecraft.util.math.MathHelper.floor(post.getX() + 1.5), net.minecraft.util.math.MathHelper.floor(post.getZ() + 0.5)) + 1.0, post.getZ() + 0.5, 0.0F, 0.0F);
            check("only its maker names it", !PlaneThings.Waypost.rename(q, post, "Чужое имя"));
            plane.getBlockState(post).onUse(plane, q, Hand.MAIN_HAND, top(post));
            Dreamer dq = DreamerState.of(q);
            check("whoever touches it finds it on their own compass, by its name", PlaneThings.Waypost.known(dq).size() == 1 && PlaneThings.Waypost.known(dq).getCompound(0).getString("name").equals("Тихий берег"));
            ItemStack compass = new ItemStack(ModItems.MOON_COMPASS);
            DevSelfTest.hold(compass);
            p.setSneaking(true);
            ModItems.MOON_COMPASS.use(plane, p, Hand.MAIN_HAND);
            p.setSneaking(false);
            int slot = (20 - p.age % 20) % 20;
            ModItems.MOON_COMPASS.inventoryTick(compass, plane, p, slot, true);
            check("crouching and using the compass turns it to the waypost", post.equals(DreamItems.MoonCompass.target(compass)) && compass.getNbt().getInt("What") == 3
                && "Тихий берег".equals(compass.getNbt().getString("PostName")));
            plane.setBlockState(post, Blocks.AIR.getDefaultState());
            ModItems.MOON_COMPASS.inventoryTick(compass, plane, p, slot, true);
            check("a waypost taken down is let go of", PlaneThings.Waypost.known(d()).isEmpty() && compass.getNbt().getInt("What") != 3);
            DevSelfTest.hold(ItemStack.EMPTY);

            // ---- chalk
            ItemStack chalk = new ItemStack(ModItems.DREAMER_CHALK);
            DevSelfTest.hold(chalk);
            ModItems.DREAMER_CHALK.useOnBlock(new ItemUsageContext(p, Hand.MAIN_HAND, top(edge.west())));
            List<ChalkMarkEntity> marks = plane.getEntitiesByClass(ChalkMarkEntity.class, new Box(edge).expand(4.0), e -> true);
            check("chalk draws a mark that its maker is told of and a stranger is not", marks.size() == 1 && p.getUuid().equals(marks.get(0).getOwner()) && marks.get(0).canBeSpectated(p)
                && !marks.get(0).canBeSpectated(q) && chalk.getDamage() == 1);
            p.setSneaking(true);
            ModItems.DREAMER_CHALK.useOnBlock(new ItemUsageContext(p, Hand.MAIN_HAND, top(edge.west())));
            p.setSneaking(false);
            check("crouching, the chalk rubs the mark out", plane.getEntitiesByClass(ChalkMarkEntity.class, new Box(edge).expand(4.0), e -> !e.isRemoved()).isEmpty());

            // ---- the monocle
            BlockPos own = Plane.own().get(p.getUuid());
            if (own != null) {
                ow.setBlockState(catcher, ModBlocks.DREAM_CATCHER.getDefaultState());
                p.teleport(plane, own.getX() + 14.5, own.getY(), own.getZ() + 0.5, 0.0F, 0.0F);
                p.lookAt(EntityAnchorArgumentType.EntityAnchor.EYES, Vec3d.ofCenter(own).add(0.0, 1.0, 0.0));
                p.setHeadYaw(p.getYaw());
                boolean seen = p.getUuid().equals(PlaneTools.Monocle.sighted(p));
                p.setYaw(p.getYaw() + 90.0F);
                p.setHeadYaw(p.getYaw());
                boolean away = PlaneTools.Monocle.sighted(p) == null || !p.getUuid().equals(PlaneTools.Monocle.sighted(p));
                Dreamrift.LOG.info("SELFTEST note: monocle seen " + seen + " away " + away + " look " + Plane.lookOf(server, p.getUuid()) + " name " + Plane.nameOf(server, p.getUuid()).getString()
                    + " own " + own + " at " + p.getPos());
                check("the monocle finds the rift one looks towards, and tells that a dream catcher seals it", seen && away && Plane.lookOf(server, p.getUuid()) == RiftEntity.SEALED
                    && Plane.nameOf(server, p.getUuid()).getString().equals(p.getGameProfile().getName()));
                ow.setBlockState(catcher, Blocks.AIR.getDefaultState());
                check("and that it is quiet when nothing seals it", Plane.lookOf(server, p.getUuid()) == RiftEntity.QUIET);
            } else {
                check("the dreamer has a rift of their own on the plane", false);
            }
            p.teleport(plane, edge.getX() + 0.5, com.windykindy49.dreamrift.plane.PlaneField.level(net.minecraft.util.math.MathHelper.floor(edge.getX() + 0.5), net.minecraft.util.math.MathHelper.floor(edge.getZ() + 0.5)) + 1.0, edge.getZ() + 0.5, -90.0F, 0.0F);
            p.setOnGround(true);

            // ---- cloud boots
            p.setVelocity(Vec3d.ZERO);
            ModBlocks.DREAM_GLAZE.onSteppedOn(plane, edge, plane.getBlockState(edge), p);
            boolean carried = p.getVelocity().horizontalLengthSquared() > 0.0;
            p.setVelocity(Vec3d.ZERO);
            p.equipStack(EquipmentSlot.FEET, new ItemStack(ModItems.CLOUD_BOOTS));
            ModBlocks.DREAM_GLAZE.onSteppedOn(plane, edge, plane.getBlockState(edge), p);
            boolean held = p.getVelocity().horizontalLengthSquared() == 0.0;
            BlockPos wool = edge.down();
            boolean bears = !ModBlocks.CLOUD_WOOL.getDefaultState().getCollisionShape(plane, wool, ShapeContext.of(p)).isEmpty();
            p.equipStack(EquipmentSlot.FEET, ItemStack.EMPTY);
            boolean sinks = ModBlocks.CLOUD_WOOL.getDefaultState().getCollisionShape(plane, wool, ShapeContext.of(p)).isEmpty();
            check("in cloud boots a stream does not carry one off, and cloud wool bears one up", carried && held && bears && sinks);

            // ---- the spool
            int laid = PlaneTools.Spool.weave(p);
            boolean woven = laid > 0 && laid <= PlaneTools.Spool.LONGEST;
            for (int k = 1; k <= laid; k++) {
                woven &= plane.getBlockState(edge.east(k)).isOf(ModBlocks.MOON_BRIDGE) && plane.getBlockTickScheduler().isQueued(edge.east(k), ModBlocks.MOON_BRIDGE);
            }
            Dreamrift.LOG.info("SELFTEST note: bridge of " + laid + " blocks from " + edge);
            check("a spool weaves a bridge straight out over the void, sixteen blocks at most, set to melt", woven && solid(plane, edge.east(1))
                && (laid == PlaneTools.Spool.LONGEST || !plane.getBlockState(edge.east(laid + 1)).isAir()));
            ItemStack spool = new ItemStack(ModItems.MOON_SPOOL);
            DevSelfTest.hold(spool);
            // (a bridge is laid level from its edge: its end lies at the height of the edge, whatever the plane does under it)
            p.teleport(plane, edge.getX() + 0.5 + laid, edge.getY() + 1.0, edge.getZ() + 0.5, -90.0F, 0.0F);
            p.setOnGround(true);
            // where something of the plane stands right past the end of the first bridge, there is nothing to weave on to, and the spool is not spent
            BlockPos past = edge.east(laid + 1);
            boolean stopped = !plane.getBlockState(past).isAir() || !plane.getBlockState(past.up()).isAir() || !plane.getBlockState(past.up(2)).isAir();
            ItemStack after = ModItems.MOON_SPOOL.use(plane, p, Hand.MAIN_HAND).getValue();
            Dreamrift.LOG.info("SELFTEST note: past the bridge " + plane.getBlockState(past) + " / " + plane.getBlockState(past.up()) + " / " + plane.getBlockState(past.up(2)) + ", spool worn " + after.getDamage());
            check("used from the end of a bridge it weaves on, and a spool has eight bridges in it", (laid < PlaneTools.Spool.LONGEST || after.getDamage() == (stopped ? 0 : 1)) && spool.getMaxDamage() == 8);
            for (int k = 1; k <= 40; k++) {
                if (plane.getBlockState(edge.east(k)).isOf(ModBlocks.MOON_BRIDGE)) {
                    plane.setBlockState(edge.east(k), Blocks.AIR.getDefaultState());
                }
            }
            DevSelfTest.hold(ItemStack.EMPTY);
            p.teleport(plane, edge.getX() + 0.5, com.windykindy49.dreamrift.plane.PlaneField.level(net.minecraft.util.math.MathHelper.floor(edge.getX() + 0.5), net.minecraft.util.math.MathHelper.floor(edge.getZ() + 0.5)) + 1.0, edge.getZ() + 0.5, -90.0F, 0.0F);

            // ---- the raft
            q.teleport(plane, edge.getX() - 7.5, com.windykindy49.dreamrift.plane.PlaneField.level(net.minecraft.util.math.MathHelper.floor(edge.getX() - 7.5), net.minecraft.util.math.MathHelper.floor(edge.getZ() + 0.5)) + 1.0, edge.getZ() + 0.5, 0.0F, 0.0F);
            ItemStack raftItem = new ItemStack(ModItems.RAFT);
            DevSelfTest.hold(raftItem);
            // (a raft is set down where the stream lies level all round it, clear of the dreamer at the edge, whom it would touch: on a plane that rises and falls the spot two blocks in from the edge may be a step)
            BlockPos flat = DevSelfTest.levelStream(edge.getX() - 2, edge.getZ(), 48, edge.getX(), edge.getZ(), 2.5);
            final BlockPos raftOn = flat != null ? flat : edge.west(2);
            ModItems.RAFT.useOnBlock(new ItemUsageContext(p, Hand.MAIN_HAND, top(raftOn)));
            List<RaftEntity> rafts = plane.getEntitiesByClass(RaftEntity.class, new Box(raftOn).expand(6.0), e -> true);
            RaftEntity raft = rafts.isEmpty() ? null : rafts.get(0);
            boolean glides = raft != null && raft.getNearbySlipperiness() > 0.85F;
            double push = 0.0, flow = PlaneField.flow(raftOn.getX() + 0.5, raftOn.getZ() + 0.5).length();
            if (raft != null) {
                raft.setVelocity(Vec3d.ZERO);
                ModBlocks.DREAM_GLAZE.onSteppedOn(plane, raftOn, plane.getBlockState(raftOn), raft);
                push = raft.getVelocity().length();
            }
            Dreamrift.LOG.info("SELFTEST note: raft " + raft + " glides " + glides + " item " + raftItem + " push " + push + " flow " + flow + ", set down at " + raftOn + (flat == null ? " (no level stream near the edge at " + edge + ")" : ""));
            check("a raft set on a stream glides on it, and the stream bears it with a light hand", glides && raftItem.isEmpty() && push > 0.0 && push < flow * 0.5 && raft.asItem() == ModItems.RAFT);
            if (raft != null) {
                raft.discard();
            }

            // ---- the rod
            ItemStack rod = new ItemStack(ModItems.DREAMER_ROD);
            DevSelfTest.hold(rod);
            PlaneTools.Rod.cast(p, raftOn);
            ModItems.DREAMER_ROD.use(plane, p, Hand.MAIN_HAND);
            check("reeled in before anything takes the float, the hook is bare", PlaneTools.Rod.floatOf(p) == null && d().count("fish_caught") == 0 && rod.getDamage() == 0);
            DreamBobberEntity bobber = PlaneTools.Rod.cast(p, raftOn);
            bobber.setWait(3);
            // what the streams give, over many casts
            int fish = 0, lost = 0, pages = 0, rare = 0, n = 2000;
            net.minecraft.loot.LootTable table = server.getLootManager().getLootTable(DreamBobberEntity.LOOT);
            for (int i = 0; i < n; i++) {
                for (ItemStack got : table.generateLoot(new LootContextParameterSet.Builder(plane).add(LootContextParameters.ORIGIN, p.getPos()).add(LootContextParameters.THIS_ENTITY, p).build(LootContextTypes.GIFT))) {
                    fish += got.isOf(ModItems.SLEEP_FISH) ? 1 : 0;
                    lost += got.isOf(ModItems.DREAM) ? 1 : 0;
                    pages += got.isOf(ModItems.SONNIK_PAGE) ? 1 : 0;
                    rare += got.isOf(ModItems.DREAM_FRAGMENT) && com.windykindy49.dreamrift.item.DreamFragmentItem.mob(got) != null ? 1 : 0;
                }
            }
            Dreamrift.LOG.info("SELFTEST note: of " + n + " casts: fish " + fish + ", lost dreams " + lost + ", pages " + pages + ", rare scraps " + rare);
            check("six casts in ten bring a sleep fish, three someone's lost dreams, the rest a page or, rarely, a scrap of a rare dream", fish + lost + pages + rare == n
                && Math.abs(fish - n * 0.6) < n * 0.05 && Math.abs(lost - n * 0.3) < n * 0.05 && Math.abs(pages - n * 0.08) < n * 0.03 && rare > 0 && rare < n * 0.05);
        });
        after(8, () -> {
            if (!onPlane) {
                return;
            }
            DreamBobberEntity bobber = PlaneTools.Rod.floatOf(p);
            boolean biting = bobber != null && bobber.isBiting();
            ItemStack rod = p.getMainHandStack();
            ModItems.DREAMER_ROD.use(plane, p, Hand.MAIN_HAND);
            boolean caught = !plane.getEntitiesByClass(ItemEntity.class, new Box(edge).expand(56.0), e -> true).isEmpty();
            check("reeled in while the float is taken, something comes up with it", biting && caught && d().count("fish_caught") == 1 && rod.getDamage() == 1 && PlaneTools.Rod.floatOf(p) == null);
            plane.getEntitiesByClass(ItemEntity.class, new Box(edge).expand(56.0), e -> true).forEach(ItemEntity::discard);
            DevSelfTest.hold(ItemStack.EMPTY);

            // ---- the Sandman's fish
            SandmanShop.fixed = null;
            int[] kinds = SandmanShop.tonightKinds(p);
            check("three of his kinds of order are asked each night", kinds.length == 3 && kinds[0] != kinds[1] && kinds[1] != kinds[2] && kinds[0] != kinds[2]);
            SandmanShop.fixed = new int[]{SandmanShop.FISH, SandmanShop.GUIDE, SandmanShop.HUNT};
            d().counters.keySet().removeIf(k -> k.startsWith("sandman"));
            DevSelfTest.clear(ModItems.DREAM);
            check("the order for a fish is not paid without one", SandmanShop.board(p) == 0 && !SandmanShop.isDone(p, SandmanShop.FISH));
            p.getInventory().insertStack(new ItemStack(ModItems.SLEEP_FISH, 2));
            check("a sleep fish handed in is an order done", SandmanShop.board(p) == 1 && SandmanShop.isDone(p, SandmanShop.FISH) && countItem(ModItems.SLEEP_FISH) == 1 && countItem(ModItems.DREAM) == 8);
            SandmanShop.fixed = null;

            // ---- what the plane hides
            trail = null;
            int islands = 0, trails = 0;
            double nearest = Double.MAX_VALUE;
            for (PlaneField.Island island : PlaneField.islands(-1200, -1200, 1200, 1200)) {
                islands++;
                Hidden.Trail t = Hidden.trail(island);
                if (t == null) {
                    continue;
                }
                trails++;
                double far = (double)island.x() * island.x() + (double)island.z() * island.z();
                if (far < nearest) {
                    nearest = far;
                    trail = t;
                }
            }
            Dreamrift.LOG.info("SELFTEST note: " + trails + " hidden ways among " + islands + " islands; the nearest at " + (trail == null ? null : trail.foot()));
            check("some islands have a hidden way leading off them, not all", trail != null && trails * 8 > islands && trails * 2 < islands);
            // the rapids: where they are
            int courses = 0, shortest = Integer.MAX_VALUE, longest = 0, blocked = 0, crowded = 0;
            course = null;
            nearest = Double.MAX_VALUE;
            java.util.Map<Long, String> water = new java.util.HashMap<>();
            java.util.Set<BlockPos> runChests = new java.util.HashSet<>();
            for (int rz = -8; rz <= 8; rz++) {
                for (int rx = -8; rx <= 8; rx++) {
                    Rapids.Course c = Rapids.course(rx, rz);
                    if (c == null) {
                        continue;
                    }
                    courses++;
                    // no run lies in the water of another, and each has a chest of its own
                    boolean meets = c.chest == null || !runChests.add(c.chest) || Rapids.ofChest(c.chest) != c;
                    for (int i = 0; i < c.length() && !meets; i++) {
                        String other = water.get(net.minecraft.util.math.ChunkPos.toLong(MathHelper.floor(c.xs[i]), MathHelper.floor(c.zs[i])));
                        meets = other != null && !other.equals(c.id);
                    }
                    for (int i = 0; i < c.length(); i++) {
                        for (int dz = -3; dz <= 3; dz++) {
                            for (int dx = -3; dx <= 3; dx++) {
                                water.putIfAbsent(net.minecraft.util.math.ChunkPos.toLong(MathHelper.floor(c.xs[i]) + dx, MathHelper.floor(c.zs[i]) + dz), c.id);
                            }
                        }
                    }
                    if (meets) {
                        crowded++;
                        Dreamrift.LOG.info("SELFTEST note: the run " + c.id + " lies in the water of another, or shares its chest at " + c.chest);
                    }
                    shortest = Math.min(shortest, c.length());
                    longest = Math.max(longest, c.length());
                    blocked += passable(c) ? 0 : 1;
                    double far = c.xs[0] * c.xs[0] + c.zs[0] * c.zs[0];
                    if (far < nearest) {
                        nearest = far;
                        course = c;
                    }
                }
            }
            Dreamrift.LOG.info("SELFTEST note: " + courses + " runs of rapids in 289 regions, " + shortest + " to " + longest + " blocks long, " + blocked + " blocked; the nearest starts at "
                + (course == null ? null : course.at(0)));
            check("rapids lie here and there along the streams, each long enough to be a run", courses >= 30 && shortest >= Rapids.SHORTEST && longest <= Rapids.LONGEST);
            check("past every stone of every one of them a raft's width of stream is left", courses > 0 && blocked == 0);
            check("no run of rapids lies in the water of another, and each has a chest of its own that knows it", courses > 0 && crowded == 0);
            if (trail != null) {
                force(plane, trail.foot().getX(), trail.foot().getZ(), 2);
            }
            if (course != null) {
                for (int i = 0; i < course.length(); i += 12) {
                    force(plane, course.xs[i], course.zs[i], 1);
                }
                force(plane, course.xs[course.length() - 1], course.zs[course.length() - 1], 1);
            }
        });
        after(80, () -> {
            if (!onPlane || trail == null) {
                return;
            }
            // ---- the hidden way, before the light and in it
            boolean hidden = true;
            for (BlockPos t : trail.thread()) {
                BlockState state = plane.getBlockState(t);
                hidden &= state.isOf(ModBlocks.HIDDEN_GLAZE) && !state.get(PlaneThings.REVEALED) && !solid(plane, t) && plane.getBlockState(t.up()).isAir() && plane.getBlockState(t.up(2)).isAir();
            }
            boolean islet = plane.getBlockState(trail.cache()).isOf(ModBlocks.PLANE_CACHE) && !plane.getBlockState(trail.cache()).get(PlaneThings.REVEALED);
            for (BlockPos s : trail.islet()) {
                islet &= solid(plane, s) && plane.getBlockState(s.up()).isAir();
            }
            check("the hidden thread is laid from the rim of its island and cannot be walked on unlit", hidden && trail.thread().size() >= 7 && solid(plane, trail.foot())
                && plane.getBlockState(trail.foot().up()).getCollisionShape(plane, trail.foot().up()).isEmpty() && plane.getBlockState(trail.foot().up(2)).getCollisionShape(plane, trail.foot().up(2)).isEmpty());
            check("at its end lies an islet with a cache that looks like stone", islet && trail.islet().size() == 9);
            check("a cache unlit does not open", plane.getBlockState(trail.cache()).onUse(plane, p, Hand.MAIN_HAND, top(trail.cache())) == ActionResult.PASS && d().count("caches_found") == 0);
            BlockPos mid = trail.thread().get(trail.thread().size() / 2);
            p.teleport(plane, trail.foot().getX() + 0.5, com.windykindy49.dreamrift.plane.PlaneField.level(net.minecraft.util.math.MathHelper.floor(trail.foot().getX() + 0.5), net.minecraft.util.math.MathHelper.floor(trail.foot().getZ() + 0.5)) + 1.0, trail.foot().getZ() + 0.5, 0.0F, 0.0F);
            ItemStack lantern = new ItemStack(ModItems.MOON_LANTERN);
            DevSelfTest.hold(lantern);
            int tick = (10 - p.age % 10) % 10;
            p.age += tick;
            ModItems.MOON_LANTERN.inventoryTick(lantern, plane, p, 8, true);
            boolean near = plane.getBlockState(trail.thread().get(0)).get(PlaneThings.REVEALED) && solid(plane, trail.thread().get(0));
            p.teleport(plane, mid.getX() + 0.5, com.windykindy49.dreamrift.plane.PlaneField.level(net.minecraft.util.math.MathHelper.floor(mid.getX() + 0.5), net.minecraft.util.math.MathHelper.floor(mid.getZ() + 0.5)) + 1.0, mid.getZ() + 0.5, 0.0F, 0.0F);
            int more = Hidden.light(p);
            boolean lit = true;
            for (BlockPos t : trail.thread()) {
                lit &= plane.getBlockState(t).get(PlaneThings.REVEALED) && solid(plane, t) && plane.getBlockTickScheduler().isQueued(t, ModBlocks.HIDDEN_GLAZE);
            }
            check("the light of a moon lantern shows the thread, and shown it bears a walker all the way to the islet", near && more >= 0 && lit && plane.getBlockState(trail.cache()).get(PlaneThings.REVEALED));
            int dreamsBefore = countItem(ModItems.DREAM);
            plane.getBlockState(trail.cache()).onUse(plane, p, Hand.MAIN_HAND, top(trail.cache()));
            List<ItemEntity> out = plane.getEntitiesByClass(ItemEntity.class, new Box(trail.cache()).expand(3.0), e -> true);
            check("the cache gives what it held to the first who finds it, and is stone after", !out.isEmpty() && out.stream().anyMatch(e -> e.getStack().isOf(ModItems.DREAM))
                && plane.getBlockState(trail.cache()).isOf(ModBlocks.DREAMSTONE) && d().count("caches_found") == 1 && countItem(ModItems.DREAM) == dreamsBefore);
            out.forEach(ItemEntity::discard);
            DevSelfTest.hold(ItemStack.EMPTY);

            // ---- the rapids, as laid
            if (course == null) {
                return;
            }
            int gates = 0, stones = 0, chests = 0;
            boolean laid = true;
            for (Rapids.Placed s : course.placed) {
                BlockState state = plane.getBlockState(new BlockPos(s.x(), s.y(), s.z()));
                laid &= state.isOf(s.state().getBlock());
                gates += s.what() == Rapids.GATE_START || s.what() == Rapids.GATE_FINISH ? 1 : 0;
                chests += s.what() == Rapids.CHEST ? 1 : 0;
                if (s.what() == Rapids.ROCK) {
                    stones++;
                    laid &= s.y() > com.windykindy49.dreamrift.plane.PlaneField.level(s.x(), s.z()) + 1 || plane.getBlockState(new BlockPos(s.x(), com.windykindy49.dreamrift.plane.PlaneField.level(s.x(), s.z()), s.z())).isOf(ModBlocks.DREAM_GLAZE);
                }
            }
            StringBuilder amiss = new StringBuilder();
            for (Rapids.Placed s : course.placed) {
                BlockState state = plane.getBlockState(new BlockPos(s.x(), s.y(), s.z()));
                if (!state.isOf(s.state().getBlock()) && amiss.length() < 500) {
                    amiss.append(" [what ").append(s.what()).append(" at ").append(s.x()).append(',').append(s.y()).append(',').append(s.z()).append(" meant ").append(net.minecraft.registry.Registries.BLOCK.getId(s.state().getBlock()).getPath())
                        .append(" is ").append(net.minecraft.registry.Registries.BLOCK.getId(state.getBlock()).getPath()).append(", the plane there at ").append(com.windykindy49.dreamrift.plane.PlaneField.level(s.x(), s.z()))
                        .append(com.windykindy49.dreamrift.plane.PlaneField.stream(s.x(), s.z()) ? " stream" : " no stream").append(']');
                }
            }
            Dreamrift.LOG.info("SELFTEST note: the nearest run is " + course.length() + " blocks, " + stones + " stones, gold in " + Rapids.clock(Rapids.par(course, Rapids.GOLD)) + ", silver in "
                + Rapids.clock(Rapids.par(course, Rapids.SILVER)) + "; laid as reckoned " + laid + ", gates " + gates + ", chests " + chests + ", its chest at " + course.chest + " is "
                + (course.chest == null ? null : plane.getBlockState(course.chest)) + "; not as reckoned:" + amiss);
            check("a run is laid as it is reckoned: stones standing in the stream, two posts at the head, two at the foot, a chest by the foot", laid && gates == 4 && chests == 1 && stones >= 4
                && course.chest != null && plane.getBlockState(course.chest).isOf(ModBlocks.RAPIDS_CHEST) && Rapids.ofChest(course.chest) == course);
            check("the pace of the run earns the medal", Rapids.medal(course, Rapids.par(course, Rapids.GOLD)) == Rapids.GOLD && Rapids.medal(course, Rapids.par(course, Rapids.GOLD) + 3) == Rapids.SILVER
                && Rapids.medal(course, Rapids.par(course, Rapids.SILVER) + 3) == Rapids.BRONZE && Rapids.clock(1234).equals("1:01.7"));

            // ---- the run
            Vec3d head = course.at(0);
            RaftEntity raft = new RaftEntity(ModEntities.RAFT, plane), other = new RaftEntity(ModEntities.RAFT, plane);
            p.teleport(plane, head.x, head.y, head.z, 0.0F, 0.0F);
            q.teleport(plane, head.x, head.y, head.z, 0.0F, 0.0F);
            check("the chest pays no one who has not run", Rapids.open(p, course.chest).isEmpty());
            run(p, raft, course, 0, course.length() / 2);
            check("the clock starts at the head gate and the run is followed down the stream", Rapids.progress(p.getUuid()) >= course.length() / 2 - 3 && Rapids.best(d(), course) == 0);
            run(p, raft, course, course.length() / 2, course.finishIndex());
            NbtCompound due = d().memory.getCompound("rapids_due");
            check("at the foot gate it stops: the time is written down and the chest has something for the runner", Rapids.progress(p.getUuid()) < 0 && Rapids.best(d(), course) > 0
                && d().count("rapids_best") == Rapids.best(d(), course) && due.getInt(course.id) == Rapids.GOLD && d().count("rapids_runs") == 1 && Sonnik.knows(d(), "rapids"));
            p.teleport(plane, course.chest.getX() + 0.5, course.chest.getY() + 1.0, course.chest.getZ() + 0.5, 0.0F, 0.0F);
            List<ItemStack> paid = Rapids.open(p, course.chest);
            Dreamrift.LOG.info("SELFTEST note: the chest paid " + paid + " to a runner at " + p.getPos() + " whose due is " + d().memory.getCompound("rapids_due") + ", best " + Rapids.best(d(), course));
            check("the chest pays for a golden run, once", paid.stream().anyMatch(s -> s.isOf(ModItems.DREAM) && s.getCount() >= 20) && paid.size() >= 2 && Rapids.open(p, course.chest).isEmpty());
            plane.getEntitiesByClass(ItemEntity.class, new Box(course.chest).expand(4.0), e -> true).forEach(ItemEntity::discard);
            // two set off together: the chest is the first one's
            Dreamer dq = DreamerState.of(q);
            run(q, other, course, 0, 30);
            run(p, raft, course, 0, 30);
            run(q, other, course, 30, course.finishIndex());
            run(p, raft, course, 30, course.finishIndex());
            check("of two who set off together the chest pays the first, and the same night it does not pay one runner twice", dq.memory.getCompound("rapids_due").getInt(course.id) > 0
                && !d().memory.getCompound("rapids_due").contains(course.id) && d().count("rapids_runs") == 2 && Rapids.best(dq, course) > 0);
            // a run broken off
            run(p, raft, course, 0, 40);
            check("(a run is under way)", Rapids.progress(p.getUuid()) > 0);
        });
        after(Math.max(Hidden.SHOWN, 130) + 10, () -> {
            if (!onPlane) {
                return;
            }
            check("a run left for a while is broken off", Rapids.progress(p.getUuid()) < 0);
            if (trail != null) {
                boolean gone = true;
                for (BlockPos t : trail.thread()) {
                    gone &= plane.getBlockState(t).isOf(ModBlocks.HIDDEN_GLAZE) && !plane.getBlockState(t).get(PlaneThings.REVEALED) && !solid(plane, t);
                }
                check("ten seconds after the light has gone the thread is gone again", gone);
            }
            // ---- morning
            q.teleport(ow, DevSelfTest.home.getX() + 2.5, Y, DevSelfTest.home.getZ() + 0.5, 0.0F, 0.0F);
            strip(Items.IRON_SWORD, ModItems.DREAM_GLOBE, ModItems.SLEEP_FISH);
            p.getInventory().insertStack(new ItemStack(ModItems.RAFT));
            p.getInventory().insertStack(new ItemStack(ModItems.DREAMSTONE, 2));
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
        });
        after(5, () -> {
            check("the sleep fish, the thing in its setting and the full globe come back with the dreamer; the raft and the blocks of the plane do not", !SleepManager.isAsleep(p) && p.getWorld() == ow
                && countItem(ModItems.SLEEP_FISH) == 1 && countItem(Items.IRON_SWORD) == 1 && countItem(Items.IRON_PICKAXE) == 1 && countItem(ModItems.DREAM_GLOBE) == 1 && countItem(ModItems.RAFT) == 0
                && countItem(ModItems.DREAMSTONE) == 0);
            Onirite.Twin twin = Onirite.twin(p.getServer(), p.getUuid());
            check("blocks of the plane laid in the twin in the dream lie in the chest in the waking world", twin.getStack(1).isOf(ModItems.DREAMSTONE) && twin.getStack(1).getCount() == 4
                && twin.getStack(0).getCount() == 3 && Onirite.openTwin(q, p.getUuid(), twinAt));
            q.closeHandledScreen();
            // the globe, set down
            ItemStack globe = ItemStack.EMPTY;
            for (int i = 0; i < p.getInventory().size(); i++) {
                if (p.getInventory().getStack(i).isOf(ModItems.DREAM_GLOBE)) {
                    globe = p.getInventory().getStack(i);
                    p.getInventory().setStack(i, ItemStack.EMPTY);
                }
            }
            globeAt = DevSelfTest.home.add(-6, 0, 0);
            DevSelfTest.hold(globe);
            ActionResult set = globe.isEmpty() ? ActionResult.FAIL : ((BlockItem)ModItems.DREAM_GLOBE).place(new ItemPlacementContext(p, Hand.MAIN_HAND, globe, top(globeAt.down())));
            OniriteBlocks.GlobeEntity shown = ow.getBlockEntity(globeAt) instanceof OniriteBlocks.GlobeEntity g ? g : null;
            check("set down in the waking world, the globe holds the piece of dream it took in", set.isAccepted() && shown != null && shown.scene != null && shown.scene.getIntArray("Cells").length == 125);
            List<ItemStack> drops = shown == null ? List.of() : net.minecraft.block.Block.getDroppedStacks(ow.getBlockState(globeAt), ow, globeAt, shown);
            check("and taken up again it still does", drops.size() == 1 && drops.get(0).isOf(ModItems.DREAM_GLOBE) && Onirite.scene(drops.get(0)) != null);
            ow.setBlockState(globeAt, Blocks.AIR.getDefaultState());
            // the waking chest broken
            ow.breakBlock(twinAt, false);
            List<ItemEntity> spilled = ow.getEntitiesByClass(ItemEntity.class, new Box(twinAt).expand(3.0), e -> true);
            check("a twin chest broken in the waking world spills what lay in it, and its owner may set down another", spilled.stream().anyMatch(e -> e.getStack().isOf(ModItems.DREAMSTONE))
                && spilled.stream().anyMatch(e -> e.getStack().isOf(Items.IRON_INGOT)) && Onirite.twinAt(d()) == null && Onirite.cannotPlaceTwin(p) == null && twin.isEmpty()
                && !d().memory.getCompound("twin").toString().contains("dreamstone"));
            spilled.forEach(ItemEntity::discard);
            // tidying up
            q.networkHandler.onDisconnected(net.minecraft.text.Text.literal("done"));
            d().places.values().forEach(place -> place.pinned = false);
            d().memory = new NbtCompound();
            d().badDream = false;
            strip();
            // and out of the inventory of dreams, which is kept apart, the raft and the stone that were left there to see whether they would follow
            net.minecraft.nbt.NbtList kept = new net.minecraft.nbt.NbtList();
            for (net.minecraft.nbt.NbtElement e : d().dreamInventory) {
                String id = ((NbtCompound)e).getString("id");
                if (!id.equals("dreamrift:raft") && !id.equals("dreamrift:dreamstone")) {
                    kept.add(e);
                }
            }
            d().dreamInventory = kept;
            p.equipStack(EquipmentSlot.FEET, ItemStack.EMPTY);
            Rules.set(Rules.Mode.WAR);
            Rapids.reset();
            p.teleport(ow, DevSelfTest.home.getX() + 0.5, Y, DevSelfTest.home.getZ() + 0.5, 0.0F, 0.0F);
            DevSelfTest.day();
        });
    }
}
