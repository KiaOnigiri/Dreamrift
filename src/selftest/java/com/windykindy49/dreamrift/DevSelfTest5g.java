package com.windykindy49.dreamrift;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.countItem;
import static com.windykindy49.dreamrift.DevSelfTest.d;

import com.windykindy49.dreamrift.block.PlaceBlocks;
import com.windykindy49.dreamrift.block.RiddleBlocks;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Garden;
import com.windykindy49.dreamrift.core.PlayerDreams;
import com.windykindy49.dreamrift.core.Rules;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.core.Visits;
import com.windykindy49.dreamrift.entity.ChalkMarkEntity;
import com.windykindy49.dreamrift.entity.MemoryShardEntity;
import com.windykindy49.dreamrift.entity.ShadeEntity;
import com.windykindy49.dreamrift.entity.WanderingNightmareEntity;
import com.windykindy49.dreamrift.plane.Nights;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.plane.PlaneField;
import com.windykindy49.dreamrift.plane.PlanePlaces;
import com.windykindy49.dreamrift.plane.Riddles;
import com.windykindy49.dreamrift.plane.Ruins;
import com.windykindy49.dreamrift.plane.SandmanShop;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.Items;
import net.minecraft.loot.LootTable;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.registry.Registries;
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
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * The checks of the ruins of forgotten dreams (out of one's own forgotten places and out of the dream of one who has gone, and its
 * going back to them), of the riddles of the oddities, of the garden of one's own dream, and of the order for two.
 */
final class DevSelfTest5g {
    private static ServerPlayerEntity p, q, gone;
    private static ServerWorld ow, plane, dreams;
    private static int Y, level;
    private static boolean onPlane;
    private static BlockPos house;
    private static PlaneField.Island first, second, riddle, lightA, lightB;
    private static long placeKey;
    private static List<BlockPos> beds = new ArrayList<>();
    private static BlockPos treeBed, grassBed, bareBed;

    private DevSelfTest5g() {
    }

    private static void force(ServerWorld world, double x, double z, int r) {
        int cx = MathHelper.floor(x) >> 4, cz = MathHelper.floor(z) >> 4;
        for (int dz = -r; dz <= r; dz++) {
            for (int dx = -r; dx <= r; dx++) {
                world.setChunkForced(cx + dx, cz + dz, true);
                world.getChunk(cx + dx, cz + dz);
            }
        }
    }

    private static void unforce(ServerWorld world, double x, double z, int r) {
        int cx = MathHelper.floor(x) >> 4, cz = MathHelper.floor(z) >> 4;
        for (int dz = -r; dz <= r; dz++) {
            for (int dx = -r; dx <= r; dx++) {
                world.setChunkForced(cx + dx, cz + dz, false);
            }
        }
    }

    private static void stand(ServerPlayerEntity who, double x, double z) {
        who.teleport(plane, x, com.windykindy49.dreamrift.plane.PlaneField.level(net.minecraft.util.math.MathHelper.floor(x), net.minecraft.util.math.MathHelper.floor(z)) + 1.0, z, 0.0F, 0.0F);
        who.setOnGround(true);
    }

    /** The islands of a kind that pass a test, nearest the middle of the plane first. */
    private static List<PlaneField.Island> nearest(int kind, int reach, java.util.function.Predicate<PlaneField.Island> fit) {
        List<PlaneField.Island> all = new ArrayList<>();
        for (PlaneField.Island i : PlaneField.islands(-reach, -reach, reach, reach)) {
            if (i.kind() == kind && fit.test(i)) {
                all.add(i);
            }
        }
        all.sort(java.util.Comparator.comparingDouble(i -> (double)i.x() * i.x() + (double)i.z() * i.z()));
        return all;
    }

    private static int count(PlaneField.Island i, java.util.function.Predicate<BlockState> what) {
        int n = 0;
        for (BlockPos pos : BlockPos.iterate(i.x() - Ruins.HALF - 1, com.windykindy49.dreamrift.plane.PlaneField.level(i) + 1, i.z() - Ruins.HALF - 1, i.x() + Ruins.HALF + 1, com.windykindy49.dreamrift.plane.PlaneField.level(i) + 1 + Ruins.UP, i.z() + Ruins.HALF + 1)) {
            n += what.test(plane.getBlockState(pos)) ? 1 : 0;
        }
        return n;
    }

    private static Box boxOf(PlaneField.Island i) {
        return new Box(new BlockPos(i.x(), com.windykindy49.dreamrift.plane.PlaneField.level(i.x(), i.z()) + 1, i.z())).expand(Ruins.HALF + 2.0, Ruins.UP + 2.0, Ruins.HALF + 2.0);
    }

    /** A small house of cobblestone with no door, a chest with something in it, a window of glass: a place to be remembered. */
    private static void build(BlockPos at) {
        for (BlockPos pos : BlockPos.iterate(at.add(-3, 0, -3), at.add(3, 4, 3))) {
            int dx = Math.abs(pos.getX() - at.getX()), dz = Math.abs(pos.getZ() - at.getZ()), dy = pos.getY() - at.getY();
            boolean wall = dx == 3 || dz == 3;
            ow.setBlockState(pos, dy == 4 ? Blocks.STONE_BRICKS.getDefaultState() : wall ? (dy == 1 && dx == 0 ? Blocks.GLASS.getDefaultState() : Blocks.COBBLESTONE.getDefaultState())
                : Blocks.AIR.getDefaultState());
        }
        ow.setBlockState(at.add(2, 0, 2), Blocks.CHEST.getDefaultState());
        if (ow.getBlockEntity(at.add(2, 0, 2)) instanceof ChestBlockEntity chest) {
            chest.setStack(0, new ItemStack(Items.DIAMOND, 7));
        }
    }

    private static void clearHouse(BlockPos at) {
        if (ow.getBlockEntity(at.add(2, 0, 2)) instanceof ChestBlockEntity chest) {
            chest.clear();
        }
        for (BlockPos pos : BlockPos.iterate(at.add(-3, 0, -3), at.add(3, 4, 3))) {
            ow.setBlockState(pos, Blocks.AIR.getDefaultState());
        }
    }

    /** Makes the place where the player stands one of theirs, as lived in as it takes to be remembered whole. */
    private static long remember(ServerPlayerEntity who, BlockPos at) {
        who.teleport(ow, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0.0F, 0.0F);
        who.setOnGround(true);
        Dreamer dw = DreamerState.of(who);
        for (int i = 0; i < 40; i++) {
            Visits.mark(who, dw, ow.getTimeOfDay() / 24000L);
        }
        return Visits.cell(ow.getRegistryKey().getValue().toString(), at.getX() >> 4, at.getZ() >> 4);
    }

    private static List<BlockPos> spots(BlockPos o, int need, int clear) {
        List<BlockPos> out = new ArrayList<>();
        for (int r = 1; r <= Garden.NEAR - 1 && out.size() < need; r++) {
            for (BlockPos pos : BlockPos.iterate(o.add(-r, -2, -r), o.add(r, 3, r))) {
                if (out.size() >= need || Math.max(Math.abs(pos.getX() - o.getX()), Math.abs(pos.getZ() - o.getZ())) != r) {
                    continue;
                }
                boolean free = dreams.getBlockState(pos).isAir() && !dreams.getBlockState(pos.down()).getCollisionShape(dreams, pos.down()).isEmpty()
                    && !dreams.getBlockState(pos.down()).isOf(ModBlocks.GARDEN_BED);
                for (int h = 1; h <= clear && free; h++) {
                    free = dreams.getBlockState(pos.up(h)).isAir();
                }
                boolean apart = true;
                for (BlockPos other : out) {
                    apart &= other.getManhattanDistance(pos) >= 2 || other.getY() != pos.getY();
                }
                if (free && apart) {
                    out.add(pos.toImmutable());
                }
            }
        }
        return out;
    }

    private static boolean setBed(BlockPos pos) {
        dreams.setBlockState(pos, ModBlocks.GARDEN_BED.getDefaultState());
        ModBlocks.GARDEN_BED.onPlaced(dreams, pos, dreams.getBlockState(pos), p, new ItemStack(ModItems.GARDEN_BED));
        return dreams.getBlockState(pos).isOf(ModBlocks.GARDEN_BED);
    }

    static void script(MinecraftServer server) {
        final NbtList[] put = new NbtList[1];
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
            p.clearStatusEffects();
            DevSelfTest.day();
            Rules.set(Rules.Mode.WAR);
            Nights.forced = 0;
            SandmanShop.fixed = null;
            Ruins.afterMs = 30L * Ruins.DAY_MS;
            Ruins.paused = false;
            d().badDream = false;
            d().nightmare = "";
            d().memory = new NbtCompound();
            d().places.clear();
            d().diary.clear();
            d().earned.clear();
            d().counters.keySet().removeIf(k -> k.startsWith("sandman") || List.of("ruins_found", "riddles_solved", "ruin_nightmares", "notes_left", "garden_trees", "garden_grass", "fires_carried",
                "lighthouses_kept", "pair_orders", "lighthouses_lit", "shards_taken").contains(k));
            d().known.removeIf(k -> k.startsWith("ruin.") || k.startsWith("riddle.") || k.startsWith("lit."));
            for (String e : List.of("forgotten_dreams", "riddles", "garden", "pair_orders")) {
                d().known.remove("entry." + e);
            }
            DreamerState.of(server).ruins = new NbtCompound();
            Ruins.lookAgain();
            put[0] = p.getInventory().writeNbt(new NbtList());
            p.getInventory().clear();
            q = DevSelfTest.fake(server, "Keeper");
            DreamerState.of(q).awakened = true;
            DreamerState.of(q).memory = new NbtCompound();
            q.teleport(ow, DevSelfTest.home.getX() + 2.5, Y, DevSelfTest.home.getZ() + 0.5, 0.0F, 0.0F);
            Ruins.seen(p);

            // ---- what is written down
            check("the book has pages for the ruins, the riddles, the garden and the order for two", Sonnik.ENTRIES.containsAll(List.of("forgotten_dreams", "riddles", "garden", "pair_orders")));
            check("the doors and the dial of a riddle cannot be dug out; a garden bed can be taken up", ModBlocks.RIDDLE_DOOR.getHardness() < 0.0F && ModBlocks.MOON_DIAL.getHardness() < 0.0F
                && ModBlocks.GARDEN_BED.getHardness() > 0.0F);
            int rare = 0;
            for (var e : Registries.ENTITY_TYPE.iterateEntries(Riddles.RARE)) {
                rare++;
            }
            check("what a riddle hides, what a weak nightmare leaves and which dreams are rare are written down", server.getLootManager().getLootTable(Riddles.LOOT) != LootTable.EMPTY
                && server.getLootManager().getLootTable(WanderingNightmareEntity.LOOT_WEAK) != LootTable.EMPTY && rare >= 10);
            check("a garden bed is made on the dreamer's workbench", server.getRecipeManager().get(Dreamrift.id("garden_bed")).isPresent());

            // ---- the riddles: how they lie
            int riddles = 0, standing = 0;
            boolean shuffled = false, whole = true;
            int[] firstOrder = null;
            for (PlaneField.Island i : PlaneField.islands(-3200, -3200, 3200, 3200)) {
                if (i.kind() != PlaneField.RIDDLE) {
                    continue;
                }
                riddles++;
                standing += Riddles.stands(i) ? 1 : 0;
                int[] order = new int[Riddles.DOORS];
                int seen = 0;
                for (int place = 0; place < Riddles.DOORS; place++) {
                    order[place] = Riddles.phaseAt(i, place);
                    seen |= 1 << order[place];
                }
                whole &= seen == 15;
                shuffled |= firstOrder != null && !java.util.Arrays.equals(firstOrder, order);
                firstOrder = firstOrder == null ? order : firstOrder;
            }
            Dreamrift.LOG.info("SELFTEST note: riddle islands " + riddles + ", of them with room for the riddle " + standing);
            check("some oddities are riddles: four doors, each moon over one of them, and not the same way round on every island", riddles > 5 && standing > riddles / 2 && whole && shuffled);

            // ---- forgetting: a place that the dream showed and shows no more is kept as forgotten, unless a fastener holds it
            house = DevSelfTest.home.add(40, 0, 40);
            build(house);
            placeKey = remember(p, house);
            Visits.Place place = d().places.get(placeKey);
            check("a place lived in is remembered as it stands", place != null && place.snapshot != null);
            if (place == null || place.snapshot == null) {
                return;
            }
            d().memory.putLongArray("shown_places", new long[]{placeKey});
            place.pinned = true;
            Ruins.faded(d(), Set.of());
            boolean held = d().memory.getList("forgotten", NbtElement.COMPOUND_TYPE).isEmpty();
            place.pinned = false;
            d().memory.putLongArray("shown_places", new long[]{placeKey});
            Ruins.faded(d(), Set.of());
            boolean kept = d().memory.getList("forgotten", NbtElement.COMPOUND_TYPE).size() == 1;
            Ruins.faded(d(), Set.of(placeKey));
            boolean back = d().memory.getList("forgotten", NbtElement.COMPOUND_TYPE).isEmpty();
            check("a place that fades out of the dream is kept as forgotten; one held by a fastener does not fade; one lived in again is forgotten no longer", held && kept && back);
            d().memory.putLongArray("shown_places", new long[]{placeKey});
            Ruins.faded(d(), Set.of());
            NbtList kills = new NbtList();
            kills.add(NbtString.of("minecraft:zombie"));
            kills.add(NbtString.of("minecraft:spider"));
            d().memory.put("kills", kills);

            // ---- the one who will be gone: a place of their own, a last day, and thirty-one days of absence
            gone = DevSelfTest.fake(server, "Gone");
            Dreamer dg = DreamerState.of(gone);
            dg.awakened = true;
            dg.memory = new NbtCompound();
            dg.places.clear();
            dg.diary.clear();
            remember(gone, house);
            NbtCompound day = new NbtCompound();
            day.putString("type", "killed_by");
            day.putString("data", "minecraft:skeleton");
            dg.diary.add(day);
            dg.memory.put("kills", kills.copy());
            Ruins.seen(gone);
            gone.networkHandler.onDisconnected(Text.literal("gone"));
            check("one who was here a moment ago has not gone", !Ruins.departed(server, gone.getUuid(), dg));
            dg.memory.putLong("last_seen", System.currentTimeMillis() - 31L * Ruins.DAY_MS);
            boolean left = Ruins.departed(server, gone.getUuid(), dg);
            dg.memory.putBoolean("ruins_off", true);
            boolean forbidden = !Ruins.departed(server, gone.getUuid(), dg);
            dg.memory.remove("ruins_off");
            dg.memory.putLong("last_seen", System.currentTimeMillis() - 29L * Ruins.DAY_MS);
            boolean notYet = !Ruins.departed(server, gone.getUuid(), dg);
            check("one not seen for thirty days has gone, unless they have forbidden their dream to lie in ruin", left && forbidden && notYet);
            p.teleport(ow, DevSelfTest.home.getX() + 0.5, Y, DevSelfTest.home.getZ() + 0.5, 0.0F, 0.0F);
            SleepManager.fallAsleep(p, false);
        });
        after(10, () -> {
            BlockPos o = DreamWorld.origin(d().plot);
            p.teleport(dreams, o.getX() + 0.5 + DreamWorld.EDGE - 3.0, o.getY() + 2.0, o.getZ() + 0.5, 0.0F, 0.0F);
            p.getInventory().insertStack(new ItemStack(ModItems.DREAM, Plane.BREACH_DREAMS));
            Plane.breach(p);
        });
        after(130, () -> {
            onPlane = Plane.is(p.getWorld());
            check("the dreamer is out on the plane", onPlane);
            List<PlaneField.Island> ruins = nearest(PlaneField.RUIN, 1200, Ruins::roomy);
            if (!onPlane || ruins.size() < 2) {
                onPlane = false;
                return;
            }
            DevSelfTest.clear(ModItems.DREAM);
            first = ruins.get(0);
            second = ruins.get(1);
            // the forgotten place is put back: building the dream showed the place again and took it off the list
            Visits.Place place = d().places.get(placeKey);
            Ruins.forget(d(), placeKey, place.snapshot);
            force(plane, first.x(), first.z(), 2);
            stand(p, first.x() + 0.5, first.z() + 30.5);
        });
        after(60, () -> {
            if (!onPlane) {
                return;
            }
            if (Ruins.record(server, first) == null) {
                // two islands of ruins may lie within sight of the walker; the forgotten place goes to whichever is come upon first, and that one is the one looked at from here on
                for (PlaneField.Island near : PlaneField.islands(p.getBlockX() - 64, p.getBlockZ() - 64, p.getBlockX() + 64, p.getBlockZ() + 64)) {
                    if (near.kind() == PlaneField.RUIN && Ruins.record(server, near) != null && !near.equals(first)) {
                        Dreamrift.LOG.info("SELFTEST note: the forgotten place went to the ruin island at " + near.x() + "," + near.z() + ", not to the one at " + first.x() + "," + first.z());
                        if (near.equals(second)) {
                            second = first;
                        }
                        first = near;
                        force(plane, first.x(), first.z(), 2);
                        break;
                    }
                }
            }
            NbtCompound record = Ruins.record(server, first);
            Dreamrift.LOG.info("SELFTEST note: ruin island " + first.x() + "," + first.z() + " r " + first.radius() + " record " + (record == null ? null : record.getString("Kind") + " of " + record.getString("Name")));
            check("with no one gone, an island of ruins takes one of the walker's own forgotten places", record != null && record.getString("Kind").equals(Ruins.FORGOTTEN)
                && record.getUuid("Owner").equals(p.getUuid()) && record.getBoolean("Built") && d().memory.getList("forgotten", NbtElement.COMPOUND_TYPE).isEmpty());
            if (record == null) {
                onPlane = false;
                return;
            }
            int walls = 0, roof = count(first, s -> s.isOf(Blocks.STONE_BRICKS) || s.isOf(Blocks.CRACKED_STONE_BRICKS) || s.isOf(Blocks.MOSSY_STONE_BRICKS));
            int whole = 0;
            for (BlockPos pos : BlockPos.iterate(-3, 0, -3, 3, 3, 3)) {
                // (the walls where they stood, and no other cobblestone: a well or a shrine of the waking world may have been near enough to be remembered with the house)
                if ((Math.abs(pos.getX()) == 3 || Math.abs(pos.getZ()) == 3) && first.covers(first.x() + pos.getX(), first.z() + pos.getZ())) {
                    BlockState wall = plane.getBlockState(new BlockPos(first.x() + pos.getX(), com.windykindy49.dreamrift.plane.PlaneField.level(first) + 1 + pos.getY(), first.z() + pos.getZ()));
                    whole++;
                    walls += wall.isOf(Blocks.COBBLESTONE) || wall.isOf(Blocks.MOSSY_COBBLESTONE) ? 1 : 0;
                }
            }
            Dreamrift.LOG.info("SELFTEST note: of the house on the ruin: wall " + walls + " of " + whole + ", roof " + roof);
            check("the place stands there as the dream had it, gone to ruin: most of it, but not all", walls >= whole / 3 && walls < whole && count(first, s -> s.isOf(ModBlocks.SHIFTING_BRICK)) == 0);
            BlockPos chest = null;
            for (BlockPos pos : BlockPos.iterate(first.x() - 4, com.windykindy49.dreamrift.plane.PlaneField.level(first) + 1, first.z() - 4, first.x() + 4, com.windykindy49.dreamrift.plane.PlaneField.level(first) + 3, first.z() + 4)) {
                if (plane.getBlockState(pos).isOf(Blocks.CHEST)) {
                    chest = pos.toImmutable();
                }
            }
            check("its chests are empty shapes: nothing that lay in them is there", chest == null || plane.getBlockEntity(chest) instanceof ChestBlockEntity c && c.isEmpty());
            BlockPos bank = PlaneField.nearestStream(first.x(), first.z(), 60), middle = new BlockPos(first.x(), com.windykindy49.dreamrift.plane.PlaneField.level(first.x(), first.z()) + 1, first.z());
            Set<BlockPos> walked = bank == null ? Set.of() : Ruins.walk(plane, first, bank.up());
            check("though the house had no door, a way has been opened to the middle of it from the stream", walked.contains(middle));
            int lodes = 0;
            for (BlockPos pos : BlockPos.iterate(first.x() - Ruins.HALF, com.windykindy49.dreamrift.plane.PlaneField.level(first), first.z() - Ruins.HALF, first.x() + Ruins.HALF, com.windykindy49.dreamrift.plane.PlaneField.level(first), first.z() + Ruins.HALF)) {
                lodes += plane.getBlockState(pos).isOf(ModBlocks.DREAM_LODE) ? 1 : 0;
            }
            List<MemoryShardEntity> shards = plane.getEntitiesByClass(MemoryShardEntity.class, boxOf(first), s -> s.getData().getBoolean("Ruin"));
            check("there are dreams to dig in its floor, and one harmless shard: what its owner has killed, and no place", lodes >= 1 && shards.size() == 1
                && shards.get(0).getKind().equals(PlayerDreams.KILLS) && !shards.get(0).getData().contains("Pos"));
            BlockPos sign = null;
            for (BlockPos pos : BlockPos.iterate(first.x() - Ruins.HALF, com.windykindy49.dreamrift.plane.PlaneField.level(first) + 1, first.z() - Ruins.HALF, first.x() + Ruins.HALF, com.windykindy49.dreamrift.plane.PlaneField.level(first) + 1, first.z() + Ruins.HALF)) {
                if (plane.getBlockState(pos).isOf(Blocks.CHERRY_SIGN)) {
                    sign = pos.toImmutable();
                }
            }
            boolean named = sign != null && plane.getBlockEntity(sign) instanceof SignBlockEntity board && board.getFrontText().getMessage(2, false).getString().equals(p.getGameProfile().getName())
                && board.isWaxed();
            Rules.set(Rules.Mode.PEACEFUL);
            boolean nameless = Ruins.nameOn(record).isEmpty();
            Rules.set(Rules.Mode.WAR);
            Dreamrift.LOG.info("SELFTEST note: sign at " + sign);
            check("whose it was stands written at the way in, and cannot be written over; where the server is peaceful ruins bear no name", (named || sign == null && walked.size() < 12)
                && nameless && Ruins.nameOn(record).equals(p.getGameProfile().getName()));
            // into it
            stand(p, first.x() + 0.5, first.z() + 0.5);
        });
        after(50, () -> {
            if (!onPlane) {
                return;
            }
            check("whoever walks into a ruin is told what it is, and it is written into their book", Sonnik.knows(d(), "forgotten_dreams") && d().count("ruins_found") == 1
                && d().known.contains("ruin." + Ruins.key(first)));
            List<WanderingNightmareEntity> weak = plane.getEntitiesByClass(WanderingNightmareEntity.class, boxOf(first).expand(6.0), WanderingNightmareEntity::isWeak);
            Dreamrift.LOG.info("SELFTEST note: weak nightmares in the ruin " + weak.size());
            if (!weak.isEmpty()) {
                Dreamrift.LOG.info("SELFTEST note: a weak nightmare: health " + weak.get(0).getMaxHealth() + " width " + weak.get(0).getWidth() + " of " + ModEntitiesWidth() + " loot " + weak.get(0).getLootTableId());
            }
            check("weak nightmares nest in it: one to three, smaller than those of the streams and sooner killed", weak.size() >= 1 && weak.size() <= 3 && weak.get(0).getMaxHealth() == 12.0F
                && weak.get(0).getWidth() < 0.8F * ModEntitiesWidth() && weak.get(0).getLootTableId().equals(WanderingNightmareEntity.LOOT_WEAK));
            if (!weak.isEmpty()) {
                plane.getEntitiesByClass(ItemEntity.class, boxOf(first).expand(8.0), e -> true).forEach(e -> e.discard());
                WanderingNightmareEntity beast = weak.get(0);
                BlockPos fell = beast.getBlockPos();
                int slain = d().count("wanderers_slain");
                beast.damage(plane.getDamageSources().playerAttack(p), 100.0F);
                int dropped = 0;
                for (ItemEntity e : plane.getEntitiesByClass(ItemEntity.class, new Box(fell).expand(3.0), e -> e.getStack().isOf(ModItems.DREAM))) {
                    dropped += e.getStack().getCount();
                }
                check("killed, one leaves two to four dreams, and is not counted among the nightmares of the streams", !beast.isAlive() && dropped >= 2 && dropped <= 4
                    && d().count("ruin_nightmares") == 1 && d().count("wanderers_slain") == slain);
                weak.forEach(e -> e.discard());
            }
            // the shard: its owner only reads it; another may carry it off, whatever the rules of the server say of shards
            List<MemoryShardEntity> shards = plane.getEntitiesByClass(MemoryShardEntity.class, boxOf(first), s -> s.getData().getBoolean("Ruin"));
            if (!shards.isEmpty()) {
                PlayerDreams.touch(p, shards.get(0));
                boolean stays = shards.get(0).isAlive() && countItem(ModItems.MEMORY_SHARD) == 0;
                stand(q, first.x() + 1.5, first.z() + 0.5);
                Rules.set(Rules.Mode.PEACEFUL);
                PlayerDreams.touch(q, shards.get(0));
                Rules.set(Rules.Mode.WAR);
                check("its owner only looks at the shard; a guest carries it off", stays && !shards.get(0).isAlive() && q.getInventory().count(ModItems.MEMORY_SHARD) == 1);
                q.getInventory().clear();
            }
            // notes in chalk
            BlockPos floor = new BlockPos(first.x(), com.windykindy49.dreamrift.plane.PlaneField.level(first.x(), first.z()), first.z());
            ItemStack chalk = new ItemStack(ModItems.DREAMER_CHALK);
            DevSelfTest.hold(chalk);
            p.setSneaking(true);
            ActionResult written = chalk.useOnBlock(new ItemUsageContext(p, Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(floor).add(0.0, 0.5, 0.0), Direction.UP, floor, false)));
            p.setSneaking(false);
            int plain = plane.getEntitiesByClass(ChalkMarkEntity.class, boxOf(first), m -> !m.isNote()).size();
            check("chalk put to the floor of a ruin with care asks what to write, and draws no mark of its own", written.isAccepted() && plain == 0 && Ruins.at(plane, floor) == first);
            boolean wrote = Ruins.note(p, floor, "  I was here\u0007, and it was §cquiet. This is longer than a note may be, by far  ");
            List<ChalkMarkEntity> notes = plane.getEntitiesByClass(ChalkMarkEntity.class, boxOf(first), ChalkMarkEntity::isNote);
            check("a note is written: with its writer's name, no longer than a note may be, and with nothing in it but words", wrote && notes.size() == 1
                && notes.get(0).getAuthor().equals(p.getGameProfile().getName()) && notes.get(0).getNote().length() == Ruins.NOTE_LENGTH && notes.get(0).getNote().startsWith("I was here, and it was cquiet")
                && notes.get(0).canHit() && notes.get(0).canBeSpectated(q) && d().count("notes_left") == 1);
            notes.get(0).age = ChalkMarkEntity.LASTS + 100;
            for (int n = 0; n < Ruins.NOTES_MOST + 2; n++) {
                Ruins.note(p, floor.add(n % 3 - 1, 0, n / 3 - 2), "note " + n);
            }
            check("a ruin holds a dozen notes and no more; far from a ruin chalk writes none", plane.getEntitiesByClass(ChalkMarkEntity.class, boxOf(first), ChalkMarkEntity::isNote).size() == Ruins.NOTES_MOST
                && !Ruins.note(p, floor.add(40, 0, 0), "nowhere") && !Ruins.note(p, floor, "   "));
            DevSelfTest.hold(ItemStack.EMPTY);
            // on to the second island: now there is someone who has gone
            Dreamer dg = DreamerState.peek(server, gone.getUuid());
            dg.memory.putLong("last_seen", System.currentTimeMillis() - 31L * Ruins.DAY_MS);
            Ruins.lookAgain();
            force(plane, second.x(), second.z(), 2);
            stand(p, second.x() + 0.5, second.z() + 30.5);
            stand(q, second.x() + 2.5, second.z() + 32.5);
        });
        after(60, () -> {
            if (!onPlane) {
                return;
            }
            check("a note does not fade as a mark does", plane.getEntitiesByClass(ChalkMarkEntity.class, boxOf(first), ChalkMarkEntity::isNote).size() == Ruins.NOTES_MOST);
            if (Ruins.record(server, second) == null) {
                // (here too another island of ruins may lie within sight of the walker and be come upon first: then the dream has come to rest on that one)
                for (PlaneField.Island near : PlaneField.islands(p.getBlockX() - 64, p.getBlockZ() - 64, p.getBlockX() + 64, p.getBlockZ() + 64)) {
                    if (near.kind() == PlaneField.RUIN && !near.equals(first) && Ruins.record(server, near) != null) {
                        Dreamrift.LOG.info("SELFTEST note: the dream of the one who has gone came to rest on the ruin island at " + near.x() + "," + near.z() + ", not on the one at " + second.x() + "," + second.z());
                        second = near;
                        force(plane, second.x(), second.z(), 2);
                        break;
                    }
                }
            }
            NbtCompound record = Ruins.record(server, second);
            Dreamrift.LOG.info("SELFTEST note: second ruin island " + second.x() + "," + second.z() + " record " + (record == null ? null : record.getString("Kind") + " of " + record.getString("Name")));
            check("the dream of one who has gone comes to rest on an island of ruins, before any forgotten place of one's own", record != null && record.getString("Kind").equals(Ruins.DEPARTED)
                && record.getString("Name").equals("Gone") && record.getUuid("Owner").equals(gone.getUuid()));
            if (record == null) {
                onPlane = false;
                return;
            }
            List<ShadeEntity> frozen = plane.getEntitiesByClass(ShadeEntity.class, boxOf(second), s -> s.getCommandTags().contains(Ruins.FROZEN));
            Dreamrift.LOG.info("SELFTEST note: frozen shadows " + frozen.size());
            check("the shadows of their last day stand frozen in it, and harm no one", frozen.size() >= 1 && frozen.stream().allMatch(s -> s.isAiDisabled() && s.isInvulnerable()));
            check("until someone walks in, it has had no guests", record.getList("Guests", NbtElement.STRING_TYPE).isEmpty());
            stand(p, second.x() + 0.5, second.z() + 0.5);
        });
        after(50, () -> {
            if (!onPlane) {
                return;
            }
            NbtCompound record = Ruins.record(server, second);
            NbtList guests = record.getList("Guests", NbtElement.STRING_TYPE);
            check("who has walked in it is kept for its owner", guests.size() == 1 && guests.getString(0).equals(p.getGameProfile().getName()));
            check("no other island takes the same place of the same dream", Ruins.choose(server, p, first) == null);
            BlockPos floor = new BlockPos(second.x(), com.windykindy49.dreamrift.plane.PlaneField.level(second.x(), second.z()), second.z());
            Ruins.note(p, floor, "Come back");
            // the owner comes back
            gone = DevSelfTest.fake(server, "Gone");
        });
        after(10, () -> {
            if (!onPlane) {
                return;
            }
            boolean joined = Ruins.record(server, second) == null;
            if (!joined) {
                Dreamrift.LOG.info("SELFTEST note: the ruin was called back by hand");
                Ruins.recall(server, gone.getUuid());
            }
            Dreamer dg = DreamerState.of(gone);
            int left = 0;
            for (BlockPos pos : BlockPos.iterate(second.x() - Ruins.HALF - 1, com.windykindy49.dreamrift.plane.PlaneField.level(second) + 1, second.z() - Ruins.HALF - 1, second.x() + Ruins.HALF + 1, com.windykindy49.dreamrift.plane.PlaneField.level(second) + 1 + Ruins.UP, second.z() + Ruins.HALF + 1)) {
                // (what stands off the island is not the ruin's: the leaves of a tree by the wayside may hang into the air beside it)
                left += plane.getBlockState(pos).isAir() || !second.covers(pos.getX(), pos.getZ()) ? 0 : 1;
            }
            NbtCompound back = dg.memory.getCompound("ruin_back");
            NbtCompound notes = dg.memory.getCompound("ruin_notes");
            int kept = 0;
            for (String k : notes.getKeys()) {
                kept += notes.getList(k, NbtElement.COMPOUND_TYPE).size();
            }
            StringBuilder stands = new StringBuilder();
            for (BlockPos pos : BlockPos.iterate(second.x() - Ruins.HALF - 1, com.windykindy49.dreamrift.plane.PlaneField.level(second) + 1, second.z() - Ruins.HALF - 1, second.x() + Ruins.HALF + 1,
                com.windykindy49.dreamrift.plane.PlaneField.level(second) + 1 + Ruins.UP, second.z() + Ruins.HALF + 1)) {
                if (!plane.getBlockState(pos).isAir() && stands.length() < 400) {
                    stands.append(' ').append(pos.getX() - second.x()).append(',').append(pos.getY() - com.windykindy49.dreamrift.plane.PlaneField.level(second)).append(',').append(pos.getZ() - second.z()).append('=')
                        .append(net.minecraft.registry.Registries.BLOCK.getId(plane.getBlockState(pos).getBlock()).getPath()).append(second.covers(pos.getX(), pos.getZ()) ? "" : "(off the island)");
                }
            }
            Dreamrift.LOG.info("SELFTEST note: the ruin called back: joined " + joined + ", record " + Ruins.record(server, second) + ", left standing " + left + stands + "; shades "
                + plane.getEntitiesByClass(ShadeEntity.class, boxOf(second), s -> true).size() + ", notes " + plane.getEntitiesByClass(ChalkMarkEntity.class, boxOf(second), ChalkMarkEntity::isNote).size()
                + ", shards " + plane.getEntitiesByClass(MemoryShardEntity.class, boxOf(second), s -> true).size());
            check("when the owner comes back the ruin is gone from the plane: nothing of it stands, no shadow, no shard, no note", joined && Ruins.record(server, second) == null && left == 0
                && plane.getEntitiesByClass(ShadeEntity.class, boxOf(second), s -> true).isEmpty() && plane.getEntitiesByClass(ChalkMarkEntity.class, boxOf(second), ChalkMarkEntity::isNote).isEmpty()
                && plane.getEntitiesByClass(MemoryShardEntity.class, boxOf(second), s -> true).isEmpty());
            check("and what its guests left goes back with it: their names, and their notes", back.getBoolean("fresh") && back.getList("guests", NbtElement.STRING_TYPE).size() == 1 && kept == 1);
            check("the ruin of one's own forgotten place is not called back by this", Ruins.record(server, first) != null);
            unforce(plane, second.x(), second.z(), 2);
            unforce(plane, first.x(), first.z(), 2);
            dg.awakened = true;
            gone.teleport(ow, DevSelfTest.home.getX() + 6.5, Y, DevSelfTest.home.getZ() + 6.5, 0.0F, 0.0F);
            gone.removeStatusEffect(ModEffects.WEARINESS);
            SleepManager.fallAsleep(gone, false);
        });
        after(10, () -> {
            if (!onPlane) {
                return;
            }
            Dreamer dg = DreamerState.of(gone);
            BlockPos o = DreamWorld.origin(dg.plot);
            List<ChalkMarkEntity> notes = dreams.getEntitiesByClass(ChalkMarkEntity.class, new Box(o).expand(DreamWorld.EDGE, 40.0, DreamWorld.EDGE), ChalkMarkEntity::isNote);
            Dreamrift.LOG.info("SELFTEST note: the one who came back sleeps " + SleepManager.isAsleep(gone) + ", islands of places " + dg.isles.size() + ", notes in the dream " + notes.size());
            check("in their next dream the place stands again, and the note a guest wrote lies in it", SleepManager.isAsleep(gone) && dg.isles.size() == 1 && notes.size() == 1
                && notes.get(0).getNote().equals("Come back") && notes.get(0).getAuthor().equals(p.getGameProfile().getName()) && !dg.memory.getCompound("ruin_back").getBoolean("fresh"));
            SleepManager.wake(gone, SleepManager.Wake.WOKEN, 0.0F, null);
            gone.networkHandler.onDisconnected(Text.literal("done"));

            // ---- a riddle of the oddities
            List<PlaneField.Island> all = nearest(PlaneField.RIDDLE, 2000, Riddles::stands);
            riddle = all.isEmpty() ? null : all.get(0);
            check("there is a riddle not far off", riddle != null);
            if (riddle == null) {
                return;
            }
            force(plane, riddle.x(), riddle.z(), 2);
            stand(p, riddle.x() + 1.5, riddle.z() + 1.5);
        });
        after(5, () -> {
            if (!onPlane || riddle == null) {
                return;
            }
            BlockPos dial = new BlockPos(riddle.x(), com.windykindy49.dreamrift.plane.PlaneField.level(riddle.x(), riddle.z()) + 1, riddle.z());
            boolean doors = plane.getBlockState(dial).isOf(ModBlocks.MOON_DIAL);
            BlockPos bank = PlaneField.nearestStream(riddle.x(), riddle.z(), 60);
            Set<BlockPos> walked = bank == null ? Set.of() : Ruins.walk(plane, riddle, bank.up());
            BlockPos[] door = new BlockPos[Riddles.DOORS];
            for (int place = 0; place < Riddles.DOORS; place++) {
                BlockPos at = dial.add(Riddles.AT[place][0], 0, Riddles.AT[place][1]);
                BlockState low = plane.getBlockState(at), high = plane.getBlockState(at.up());
                doors &= low.isOf(ModBlocks.RIDDLE_DOOR) && high.isOf(ModBlocks.RIDDLE_DOOR) && low.get(RiddleBlocks.HALF) == DoubleBlockHalf.LOWER && high.get(RiddleBlocks.HALF) == DoubleBlockHalf.UPPER
                    && low.get(RiddleBlocks.PHASE) == Riddles.phaseAt(riddle, place) && high.get(RiddleBlocks.PHASE) == Riddles.phaseAt(riddle, place)
                    && low.getCollisionShape(plane, at).isEmpty() && walked.contains(at);
                door[Riddles.phaseAt(riddle, place)] = at;
            }
            Dreamrift.LOG.info("SELFTEST note: riddle at " + riddle.x() + "," + riddle.z() + " r " + riddle.radius());
            check("a riddle is a moon dial and four doors without walls about it, each under its moon; every door can be walked to and through", doors && walked.contains(dial.south())
                && walked.contains(dial.north()));
            // no hidden way clears a door of a riddle away, on any island of riddles within three thousand blocks; and a riddle that has lost a door mends it
            int riddles = 0, inLine = 0, cleared = 0;
            for (PlaneField.Island i : PlaneField.islands(-3000, -3000, 3000, 3000)) {
                if (!Riddles.stands(i)) {
                    continue;
                }
                riddles++;
                com.windykindy49.dreamrift.plane.Hidden.Trail way = com.windykindy49.dreamrift.plane.Hidden.trail(i);
                inLine += way != null ? 1 : 0;
                int top = com.windykindy49.dreamrift.plane.PlaneField.level(i) + 1;
                for (int[] at : Riddles.AT) {
                    int x = i.x() + at[0], z = i.z() + at[1];
                    for (com.windykindy49.dreamrift.plane.Hidden.Put laid : com.windykindy49.dreamrift.plane.Hidden.blocks(x >> 4, z >> 4)) {
                        cleared += laid.x() == x && laid.z() == z && (laid.y() == top || laid.y() == top + 1) ? 1 : 0;
                    }
                }
            }
            boolean mends = false;
            if (doors) {
                plane.setBlockState(door[1], Blocks.AIR.getDefaultState(), 3);
                plane.setBlockState(door[1].up(), Blocks.AIR.getDefaultState(), 3);
                int mended = Riddles.mend(plane, riddle);
                mends = mended == 1 && plane.getBlockState(door[1]).isOf(ModBlocks.RIDDLE_DOOR) && plane.getBlockState(door[1].up()).isOf(ModBlocks.RIDDLE_DOOR)
                    && plane.getBlockState(door[1]).get(RiddleBlocks.PHASE) == 1 && plane.getBlockState(door[1].up()).get(RiddleBlocks.HALF) == DoubleBlockHalf.UPPER && Riddles.mend(plane, riddle) == 0;
            }
            Dreamrift.LOG.info("SELFTEST note: islands of riddles " + riddles + ", with a hidden way leading off " + inLine + ", doors a hidden way would clear " + cleared);
            check("no hidden way clears a door of a riddle away; and a riddle that has lost a door sets it up again", riddles > 0 && cleared == 0 && mends);
            if (!doors) {
                return;
            }
            plane.getEntitiesByClass(ItemEntity.class, new Box(dial).expand(6.0), e -> true).forEach(e -> e.discard());
            Riddles.forget(p.getUuid());
            int wrongFirst = Riddles.pass(p, door[2], 2);
            int one = Riddles.pass(p, door[0], 0), two = Riddles.pass(p, door[1], 1), wrong = Riddles.pass(p, door[3], 3);
            int again = Riddles.pass(p, door[0], 0), second = Riddles.pass(p, door[1], 1), restart = Riddles.pass(p, door[0], 0);
            check("the doors are passed as the moon grows; a wrong one, and it is new again; the new moon always begins it", wrongFirst == 0 && one == 1 && two == 2 && wrong == 0 && again == 1
                && second == 2 && restart == 1 && d().count("riddles_solved") == 0);
            // standing in a door is not passing it twice
            Riddles.forget(p.getUuid());
            plane.getBlockState(door[0]).onEntityCollision(plane, door[0], p);
            plane.getBlockState(door[0]).onEntityCollision(plane, door[0], p);
            plane.getBlockState(door[0].up()).onEntityCollision(plane, door[0].up(), p);
            boolean once = Riddles.progress(p) == 1;
            plane.getBlockState(door[1]).onEntityCollision(plane, door[1], p);
            plane.getBlockState(door[2]).onEntityCollision(plane, door[2], p);
            boolean three = Riddles.progress(p) == 3;
            plane.getBlockState(door[3]).onEntityCollision(plane, door[3], p);
            int dreamsOut = 0;
            for (ItemEntity e : plane.getEntitiesByClass(ItemEntity.class, new Box(dial).expand(3.0), e -> e.getStack().isOf(ModItems.DREAM))) {
                dreamsOut += e.getStack().getCount();
            }
            check("walking through all four as the moon grows, the island gives up what it hid", once && three && Riddles.progress(p) == 0 && dreamsOut >= 6 && dreamsOut <= 10
                && d().count("riddles_solved") == 1 && d().known.contains("riddle." + riddle.x() + "_" + riddle.z()) && Sonnik.knows(d(), "riddles"));
            plane.getEntitiesByClass(ItemEntity.class, new Box(dial).expand(6.0), e -> true).forEach(e -> e.discard());
            for (int phase = 0; phase < Riddles.DOORS; phase++) {
                Riddles.pass(p, door[phase], phase);
            }
            check("each island pays each dreamer once", d().count("riddles_solved") == 1 && plane.getEntitiesByClass(ItemEntity.class, new Box(dial).expand(3.0), e -> true).isEmpty());
            unforce(plane, riddle.x(), riddle.z(), 2);

            // ---- the order for two
            List<PlaneField.Island> lights = nearest(PlaneField.LIGHTHOUSE, 2800, PlanePlaces::stands);
            if (lights.size() < 2) {
                check("there are two lighthouses", false);
                return;
            }
            lightA = lights.get(0);
            lightB = lights.get(1);
            force(plane, lightA.x(), lightA.z(), 2);
            force(plane, lightB.x(), lightB.z(), 2);
            stand(p, lightA.x() + 0.5, lightA.z() + 3.5);
            q.teleport(ow, DevSelfTest.home.getX() + 12.5, Y, DevSelfTest.home.getZ() + 0.5, 0.0F, 0.0F);
            q.removeStatusEffect(ModEffects.WEARINESS);
            SleepManager.fallAsleep(q, false);
        });
        after(10, () -> {
            if (!onPlane || lightA == null) {
                return;
            }
            Plane.enter(q, DreamerState.of(q));
        });
        after(10, () -> {
            if (!onPlane || lightA == null) {
                return;
            }
            BlockPos hearthA = new BlockPos(lightA.x(), com.windykindy49.dreamrift.plane.PlaneField.level(lightA.x(), lightA.z() + 1) + 1, lightA.z() + 1), hearthB = new BlockPos(lightB.x(), com.windykindy49.dreamrift.plane.PlaneField.level(lightB.x(), lightB.z() + 1) + 1, lightB.z() + 1);
            PlanePlaces.goOut(plane, hearthA);
            PlanePlaces.goOut(plane, hearthB);
            p.getInventory().clear();
            p.getInventory().insertStack(new ItemStack(ModItems.DREAM, PlanePlaces.LIGHT_COST));
            d().counters.keySet().removeIf(k -> k.startsWith("sandman"));
            boolean lit = PlanePlaces.light(p, hearthA);
            // alone, the fire cannot be taken
            stand(q, lightA.x() + 40.5, lightA.z() + 0.5);
            PlanePlaces.light(p, hearthA);
            boolean alone = countItem(ModItems.LIGHTHOUSE_FIRE) == 0;
            stand(q, lightA.x() + 2.5, lightA.z() + 3.5);
            PlanePlaces.light(p, hearthA);
            ItemStack fire = ItemStack.EMPTY;
            for (int i = 0; i < p.getInventory().size(); i++) {
                fire = p.getInventory().getStack(i).isOf(ModItems.LIGHTHOUSE_FIRE) ? p.getInventory().getStack(i) : fire;
            }
            check("the fire of a lit lighthouse can be taken only while another walker stays by to keep it", lit && SleepManager.isDreaming(q) && Plane.is(q.getWorld()) && alone && !fire.isEmpty()
                && fire.getNbt().getUuid("Keeper").equals(q.getUuid()) && PlanePlaces.fireFails(p, fire) == null && Sonnik.knows(d(), "pair_orders"));
            if (fire.isEmpty()) {
                return;
            }
            // the keeper walks off: the fire goes out
            stand(q, lightA.x() + 30.5, lightA.z() + 0.5);
            boolean fails = "keeper".equals(PlanePlaces.fireFails(p, fire));
            int slot = p.getInventory().getSlotWithStack(fire);
            fire.inventoryTick(plane, p, (20 - (p.age + slot) % 20 + slot) % 20 == slot ? slot : slot, false);
            for (int s = 0; s < 20 && countItem(ModItems.LIGHTHOUSE_FIRE) > 0; s++) {
                fire.inventoryTick(plane, p, s, false);
            }
            check("if the keeper leaves the lighthouse, the carried fire goes out", fails && countItem(ModItems.LIGHTHOUSE_FIRE) == 0);
            // again, and this time it is carried through
            stand(q, lightA.x() + 2.5, lightA.z() + 3.5);
            PlanePlaces.light(p, hearthA);
            stand(p, lightB.x() + 0.5, lightB.z() + 3.5);
            int dreamsBefore = countItem(ModItems.DREAM);
            boolean second = PlanePlaces.light(p, hearthB);
            Dreamer dq = DreamerState.of(q);
            check("brought to a dark lighthouse, the fire lights it for nothing, and both the carrier and the keeper have done the order for two", second && dreamsBefore == 0
                && plane.getBlockState(hearthB).get(PlaceBlocks.LIT) && countItem(ModItems.LIGHTHOUSE_FIRE) == 0 && d().count("fires_carried") == 1 && dq.count("lighthouses_kept") == 1
                && d().count("sandman.tonight.paired") == 1 && dq.count("sandman.tonight.paired") == 1);
            SandmanShop.fixed = new int[]{SandmanShop.GUIDE, SandmanShop.HUNT, SandmanShop.FISH};
            d().counters.keySet().removeIf(k -> k.startsWith("sandman.tonight.done") || k.equals("sandman.tonight.lit"));
            p.getInventory().clear();
            q.getInventory().clear();
            int handedP = SandmanShop.board(p), handedQ = SandmanShop.board(q), again = SandmanShop.board(p);
            check("the Sandman pays both for it, once", handedP == 1 && handedQ == 1 && again == 0 && countItem(ModItems.DREAM) == 16 && countItem(ModItems.MOON_GLASS) == 2
                && q.getInventory().count(ModItems.DREAM) == 16 && d().count("pair_orders") == 1);
            SandmanShop.fixed = null;
            PlanePlaces.goOut(plane, hearthA);
            PlanePlaces.goOut(plane, hearthB);
            unforce(plane, lightA.x(), lightA.z(), 2);
            unforce(plane, lightB.x(), lightB.z(), 2);
            SleepManager.wake(q, SleepManager.Wake.WOKEN, 0.0F, null);
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
        });
        // ---- the garden of one's own dream
        after(10, () -> {
            p.teleport(ow, DevSelfTest.home.getX() + 0.5, Y, DevSelfTest.home.getZ() + 0.5, 0.0F, 0.0F);
            p.removeStatusEffect(ModEffects.WEARINESS);
            p.clearStatusEffects();
            p.getInventory().clear();
            d().memory.remove("garden");
            SleepManager.fallAsleep(p, false);
        });
        after(10, () -> {
            BlockPos o = DreamWorld.origin(d().plot);
            beds = spots(o, Garden.MOST + 1, 8);
            Dreamrift.LOG.info("SELFTEST note: places for beds by the bed of the dream " + beds.size() + ": " + beds);
            check("the dreamer is in their own dream, with room about the bed", Garden.inOwn(p, d()) && beds.size() == Garden.MOST + 1);
            if (beds.size() < Garden.MOST + 1) {
                beds = new ArrayList<>();
                return;
            }
            // one too far first
            BlockPos far = o.add(Garden.NEAR + 6, 0, 0);
            dreams.setBlockState(far.down(), ModBlocks.DREAMSTONE.getDefaultState());
            boolean refused = !setBed(far) && countItem(ModItems.GARDEN_BED) == 1 && Garden.beds(d()).isEmpty();
            dreams.setBlockState(far.down(), Blocks.AIR.getDefaultState());
            p.getInventory().clear();
            check("a bed set down far from the bed of the dream does not hold, and comes back to hand", refused);
            boolean all = true;
            for (int n = 0; n < Garden.MOST; n++) {
                all &= setBed(beds.get(n));
            }
            boolean ninth = !setBed(beds.get(Garden.MOST));
            check("by the bed of one's own dream a garden bed holds; a dream keeps eight", all && ninth && Garden.beds(d()).size() == Garden.MOST && countItem(ModItems.GARDEN_BED) == 1
                && Sonnik.knows(d(), "garden"));
            p.getInventory().clear();
            // a sapling on one, grass on another, and a bare bed beside the grass
            treeBed = beds.get(0);
            grassBed = beds.get(1);
            bareBed = null;
            for (int n = 2; n < Garden.MOST; n++) {
                if (bareBed == null && beds.get(n).getManhattanDistance(grassBed) <= 2) {
                    bareBed = beds.get(n);
                }
            }
            boolean plants = ModBlocks.SLEEP_SAPLING.getDefaultState().canPlaceAt(dreams, treeBed.up()) && ModBlocks.SLEEP_GRASS.getDefaultState().canPlaceAt(dreams, grassBed.up());
            dreams.setBlockState(treeBed.up(), ModBlocks.SLEEP_SAPLING.getDefaultState());
            dreams.setBlockState(grassBed.up(), ModBlocks.SLEEP_GRASS.getDefaultState());
            check("sleep grass and saplings can be planted on a bed", plants && dreams.getBlockState(treeBed.up()).isOf(ModBlocks.SLEEP_SAPLING));
            dreams.getEntitiesByClass(ItemEntity.class, new Box(o).expand(16.0), e -> true).forEach(e -> e.discard());
            int grew = Garden.grow(p, d(), p.getRandom(), 1, 1);
            boolean tree = dreams.getBlockState(treeBed.up()).isOf(ModBlocks.SLEEP_LOG), seeded = bareBed == null || dreams.getBlockState(bareBed.up()).isOf(ModBlocks.SLEEP_GRASS);
            Dreamrift.LOG.info("SELFTEST note: garden grew " + grew + ", tree " + tree + ", bare bed " + bareBed + " seeded " + seeded);
            check("while the dreamer sleeps the sapling comes up into a tree, and the grass seeds itself onto the bare bed beside it", grew >= 2 && tree && seeded && d().count("garden_trees") == 1);
            for (int n = 0; n < 8; n++) {
                Garden.grow(p, d(), p.getRandom(), 1, 1);
            }
            int tufts = 0;
            for (ItemEntity e : dreams.getEntitiesByClass(ItemEntity.class, new Box(grassBed).expand(Garden.NEAR + 2.0), e -> e.getStack().isOf(ModItems.SLEEP_GRASS))) {
                tufts += e.getStack().getCount();
            }
            Dreamrift.LOG.info("SELFTEST note: tufts shed " + tufts);
            int grassy = 0;
            for (int n = 0; n < Garden.MOST; n++) {
                grassy += dreams.getBlockState(beds.get(n).up()).isOf(ModBlocks.SLEEP_GRASS) ? 1 : 0;
            }
            check("a bed of grass sheds a tuft now and then, a few in a sleep and no more", tufts >= 1 && tufts <= Garden.TUFTS * grassy);
            // one bed is taken up by hand
            BlockPos lifted = beds.get(Garden.MOST - 1);
            ModBlocks.GARDEN_BED.onBreak(dreams, lifted, dreams.getBlockState(lifted), p);
            dreams.setBlockState(lifted, Blocks.AIR.getDefaultState());
            check("a bed taken up is remembered no longer", Garden.beds(d()).size() == Garden.MOST - 1);
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
        });
        after(10, () -> {
            if (beds.isEmpty()) {
                return;
            }
            BlockPos o = DreamWorld.origin(d().plot);
            int trees = 0, grass = 0;
            for (NbtElement e : Garden.beds(d())) {
                String plant = ((NbtCompound)e).getString("plant");
                trees += plant.equals(Garden.TREE) ? 1 : 0;
                grass += plant.equals(Garden.GRASS) ? 1 : 0;
            }
            Dreamrift.LOG.info("SELFTEST note: remembered on waking: beds " + Garden.beds(d()).size() + ", trees " + trees + ", grass " + grass);
            check("on waking, what stands on each bed is remembered", !SleepManager.isAsleep(p) && Garden.beds(d()).size() == Garden.MOST - 1 && trees == 1 && grass >= 1);
            p.removeStatusEffect(ModEffects.WEARINESS);
            p.clearStatusEffects();
            p.teleport(ow, DevSelfTest.home.getX() + 0.5, Y, DevSelfTest.home.getZ() + 0.5, 0.0F, 0.0F);
            SleepManager.fallAsleep(p, false);
        });
        after(10, () -> {
            if (beds.isEmpty()) {
                return;
            }
            int stand = 0;
            for (int n = 0; n < Garden.MOST - 1; n++) {
                stand += dreams.getBlockState(beds.get(n)).isOf(ModBlocks.GARDEN_BED) ? 1 : 0;
            }
            int back = 0;
            for (ItemEntity e : dreams.getEntitiesByClass(ItemEntity.class, new Box(DreamWorld.origin(d().plot)).expand(4.0), e -> e.getStack().isOf(ModItems.GARDEN_BED))) {
                back += e.getStack().getCount();
            }
            Dreamrift.LOG.info("SELFTEST note: in the next dream beds standing " + stand + ", given back " + back + ", over the tree bed " + dreams.getBlockState(treeBed.up()));
            check("in the next dream the garden stands where it stood: the beds, the tree grown, the grass", SleepManager.isAsleep(p) && stand + back == Garden.MOST - 1 && stand >= Garden.MOST - 2
                && dreams.getBlockState(treeBed.up()).isOf(ModBlocks.SLEEP_LOG) && dreams.getBlockState(grassBed.up()).isOf(ModBlocks.SLEEP_GRASS)
                && !dreams.getBlockState(beds.get(Garden.MOST - 1)).isOf(ModBlocks.GARDEN_BED));
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
        });
        after(10, () -> {
            // tidying up
            clearHouse(house);
            DreamerState.of(server).ruins = new NbtCompound();
            Ruins.lookAgain();
            Ruins.paused = true;
            Nights.forced = 0;
            SandmanShop.fixed = null;
            q.networkHandler.onDisconnected(Text.literal("done"));
            p.getInventory().clear();
            p.getInventory().readNbt(put[0]);
            p.clearStatusEffects();
            p.setHealth(20.0F);
            d().memory = new NbtCompound();
            d().places.clear();
            d().badDream = false;
            d().earned.clear();
            p.teleport(ow, DevSelfTest.home.getX() + 0.5, Y, DevSelfTest.home.getZ() + 0.5, 0.0F, 0.0F);
            DevSelfTest.day();
        });
    }

    private static float ModEntitiesWidth() {
        return com.windykindy49.dreamrift.registry.ModEntities.WANDERING_NIGHTMARE.getWidth();
    }
}
