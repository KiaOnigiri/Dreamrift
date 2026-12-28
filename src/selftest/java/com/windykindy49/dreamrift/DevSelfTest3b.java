package com.windykindy49.dreamrift;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.blocksInPlot;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.countItem;
import static com.windykindy49.dreamrift.DevSelfTest.d;
import static com.windykindy49.dreamrift.DevSelfTest.hold;
import static com.windykindy49.dreamrift.DevSelfTest.inPlot;

import com.windykindy49.dreamrift.core.DayDiary;
import com.windykindy49.dreamrift.core.DreamLife;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Fear;
import com.windykindy49.dreamrift.core.Gifts;
import com.windykindy49.dreamrift.core.GreatDreams;
import com.windykindy49.dreamrift.core.Highlights;
import com.windykindy49.dreamrift.core.Nightmares;
import com.windykindy49.dreamrift.core.PlaceDreams;
import com.windykindy49.dreamrift.core.Places;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Slumber;
import com.windykindy49.dreamrift.core.VillageStory;
import com.windykindy49.dreamrift.core.Visits;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.entity.NightmarePropEntity;
import com.windykindy49.dreamrift.entity.SleepwalkerEntity;
import com.windykindy49.dreamrift.item.DreamEssenceItem;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.ElderGuardianEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** The checks of the rest of the third stage: paths, places, the abode, more of the day, shared dreams, stories, dreams of places and of the great. */
final class DevSelfTest3b {
    private static ServerPlayerEntity p, q;
    private static ServerWorld ow;
    private static BlockPos home;
    private static int Y;
    private static VillagerEntity trader, teller;
    private static CowEntity cow;
    private static WolfEntity wolf;
    private static ElderGuardianEntity elder;

    private DevSelfTest3b() {
    }

    private static boolean open(ServerWorld w, BlockPos pos) {
        return w.getBlockState(pos).getCollisionShape(w, pos).isEmpty();
    }

    private static boolean stand(ServerWorld w, BlockPos pos) {
        return open(w, pos) && open(w, pos.up()) && !open(w, pos.down());
    }

    /** Whether one can walk from {@code from} to {@code to}: steps of one block up, drops of up to three, never through anything. */
    static boolean walkable(ServerWorld w, BlockPos from, BlockPos to) {
        BlockPos start = null;
        for (int dy = 1; dy >= -3 && start == null; dy--) {
            if (stand(w, from.up(dy))) {
                start = from.up(dy);
            }
        }
        if (start == null) {
            return false;
        }
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> seen = new HashSet<>();
        queue.add(start);
        seen.add(start);
        while (!queue.isEmpty() && seen.size() < 40000) {
            BlockPos at = queue.poll();
            if (at.getSquaredDistance(to) <= 2.5) {
                return true;
            }
            for (Direction dir : Direction.Type.HORIZONTAL) {
                BlockPos side = at.offset(dir);
                for (int dy = 1; dy >= -3; dy--) {
                    BlockPos next = side.up(dy);
                    if (!stand(w, next)) {
                        continue;
                    }
                    if (dy == 1 && !open(w, at.up(2))) {
                        continue;
                    }
                    if (dy < 0 && !(open(w, side) && open(w, side.up()))) {
                        continue;
                    }
                    if (seen.add(next)) {
                        queue.add(next);
                    }
                    break;
                }
            }
        }
        return false;
    }

    /** What of a place can be stood on and what is reached from a spot, for the log: for each column the height one stands at (0 = {@code low}, then 1..9, a..z), in capitals or with a bar if it is reached. */
    static void map(ServerWorld w, BlockPos from, int low, int r) {
        Set<BlockPos> got = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        for (int dy = 1; dy >= -3; dy--) {
            if (stand(w, from.up(dy))) {
                queue.add(from.up(dy));
                got.add(from.up(dy));
                break;
            }
        }
        while (!queue.isEmpty() && got.size() < 40000) {
            BlockPos at = queue.poll();
            for (Direction dir : Direction.Type.HORIZONTAL) {
                for (int dy = 1; dy >= -3; dy--) {
                    BlockPos next = at.offset(dir).up(dy);
                    if (stand(w, next) && (dy != 1 || open(w, at.up(2))) && (dy >= 0 || open(w, at.offset(dir)) && open(w, at.offset(dir).up()))) {
                        if (got.add(next)) {
                            queue.add(next);
                        }
                        break;
                    }
                }
            }
        }
        for (int z = from.getZ() - r; z <= from.getZ() + r; z++) {
            StringBuilder line = new StringBuilder();
            for (int x = from.getX() - r; x <= from.getX() + r; x++) {
                char c = ' ';
                boolean mine = false;
                for (int y = low; y < low + 30; y++) {
                    BlockPos p = new BlockPos(x, y, z);
                    if (stand(w, p) && (c == ' ' || !mine && got.contains(p))) {
                        c = Character.forDigit(Math.min(y - low, 35), 36);
                        mine = got.contains(p);
                    }
                }
                line.append(c == ' ' && !w.getBlockState(new BlockPos(x, from.getY(), z)).isAir() ? '#' : c).append(mine ? '\'' : ' ');
            }
            com.windykindy49.dreamrift.Dreamrift.LOG.info("SELFTEST map z " + String.format("%4d", z) + " |" + line);
        }
    }

    private static void aim(Vec3d target) {
        Vec3d e = p.getEyePos();
        double dx = target.x - e.x, dy = target.y - e.y, dz = target.z - e.z;
        p.setYaw((float)(Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F);
        p.setPitch((float)(-Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * 180.0 / Math.PI));
        p.setHeadYaw(p.getYaw());
    }

    private static void awake() {
        if (SleepManager.isAsleep(p)) {
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
        }
        p.removeStatusEffect(ModEffects.WEARINESS);
        p.setHealth(p.getMaxHealth());
    }

    private static void run(MinecraftServer server, String command) {
        server.getCommandManager().executeWithPrefix(server.getCommandSource().withSilent(), command);
    }

    /** Puts a structure down the way the world would, start and references and all, so that the place knows itself afterwards. */
    static void plant(MinecraftServer server, ServerWorld ow, String id, int x, int z) {
        net.minecraft.world.gen.structure.Structure st = server.getRegistryManager().get(RegistryKeys.STRUCTURE).get(new net.minecraft.util.Identifier(id));
        net.minecraft.world.gen.chunk.ChunkGenerator gen = ow.getChunkManager().getChunkGenerator();
        net.minecraft.util.math.ChunkPos at = new net.minecraft.util.math.ChunkPos(new BlockPos(x, 0, z));
        net.minecraft.structure.StructureStart made = st.createStructureStart(server.getRegistryManager(), gen, gen.getBiomeSource(), ow.getChunkManager().getNoiseConfig(),
            ow.getStructureTemplateManager(), ow.getSeed(), at, 0, ow, biome -> true);
        if (!made.hasChildren() && st instanceof com.windykindy49.dreamrift.world.BuiltStructure) {
            // the land the generator would make here does not suit it (a flat world has no depth for a crypt); the script has made its own land, so the piece is laid by hand
            net.minecraft.structure.StructurePiecesCollector pieces = new net.minecraft.structure.StructurePiecesCollector();
            pieces.addPiece(new com.windykindy49.dreamrift.world.BuiltStructure.Piece(new net.minecraft.util.Identifier(id).getPath(), ow.getRandom(), at.getStartX(), at.getStartZ()));
            made = new net.minecraft.structure.StructureStart(st, at, 0, pieces.toList());
        }
        final net.minecraft.structure.StructureStart start = made;
        if (!start.hasChildren()) {
            Dreamrift.LOG.error("SELFTEST note: " + id + " would not start at " + at);
            return;
        }
        net.minecraft.util.math.BlockBox box = start.getBoundingBox();
        // the ground has to be there before something is stood on it: a world asks no height of a chunk that is not loaded
        net.minecraft.util.math.ChunkPos.stream(new net.minecraft.util.math.ChunkPos((box.getMinX() >> 4) - 1, (box.getMinZ() >> 4) - 1), new net.minecraft.util.math.ChunkPos((box.getMaxX() >> 4) + 1, (box.getMaxZ() >> 4) + 1))
            .forEach(cp -> ow.getChunk(cp.x, cp.z));
        net.minecraft.util.math.ChunkPos.stream(new net.minecraft.util.math.ChunkPos(box.getMinX() >> 4, box.getMinZ() >> 4), new net.minecraft.util.math.ChunkPos(box.getMaxX() >> 4, box.getMaxZ() >> 4)).forEach(cp -> {
            start.place(ow, ow.getStructureAccessor(), gen, ow.getRandom(), new net.minecraft.util.math.BlockBox(cp.getStartX(), ow.getBottomY(), cp.getStartZ(), cp.getEndX(), ow.getTopY(), cp.getEndZ()), cp);
            ow.getChunk(cp.x, cp.z).addStructureReference(st, at.toLong());
        });
        ow.getChunk(at.x, at.z).setStructureStart(st, start);
    }

    private static int chestsBefore;

    /** What lies about a place that was planted at a spot: {things meant, things found lying, things among which one would already be at the place}; null if the place has no band about it. */
    private static int[] about(MinecraftServer server, String id, int x, int z) {
        net.minecraft.world.gen.structure.Structure st = server.getRegistryManager().get(RegistryKeys.STRUCTURE).get(new net.minecraft.util.Identifier(id));
        net.minecraft.structure.StructureStart start = ow.getChunk(x >> 4, z >> 4).getStructureStart(st);
        if (start == null) {
            return null;
        }
        for (net.minecraft.structure.StructurePiece piece : start.getChildren()) {
            if (piece instanceof com.windykindy49.dreamrift.world.BuiltStructure.Around band) {
                int[] n = new int[4];
                for (com.windykindy49.dreamrift.world.Waking.Lies thing : band.things()) {
                    int wx = band.getBoundingBox().getMinX() + thing.x(), wz = band.getBoundingBox().getMinZ() + thing.z();
                    n[0]++;
                    // the ground is not at one height everywhere: a thing lies on top of its own column
                    int top = ow.getChunk(wx >> 4, wz >> 4).sampleHeightmap(net.minecraft.world.Heightmap.Type.WORLD_SURFACE, wx & 15, wz & 15) + 1;
                    boolean lies = false;
                    for (int y = top - 8; y <= top && !lies; y++) {
                        lies = ow.getBlockState(new BlockPos(wx, y, wz)).isOf(thing.column()[0].getBlock());
                    }
                    n[1] += lies ? 1 : 0;
                    if (!lies) {
                        // one that does not lie has a reason in its ground: water, leaves, a tree, nothing whole to stand on, or no earth for what grows
                        BlockPos at = new BlockPos(wx, top, wz);
                        while (at.getY() > ow.getBottomY() + 1 && (ow.getBlockState(at.down()).isAir() || !ow.getBlockState(at.down()).getFluidState().isEmpty() || ow.getBlockState(at.down()).isReplaceable())) {
                            at = at.down();
                        }
                        net.minecraft.block.BlockState ground = ow.getBlockState(at.down());
                        boolean wet = !ow.getBlockState(at).getFluidState().isEmpty();
                        boolean reason = wet || !ground.isOpaqueFullCube(ow, at.down()) || ground.isIn(net.minecraft.registry.tag.BlockTags.LEAVES) || ground.isIn(net.minecraft.registry.tag.BlockTags.LOGS)
                            || thing.rooted() && !ground.isIn(net.minecraft.registry.tag.BlockTags.DIRT);
                        n[3] += reason ? 1 : 0;
                        Dreamrift.LOG.info("SELFTEST note: about " + id + ", " + thing.column()[0].getBlock() + " does not lie at " + at + " on " + ground.getBlock() + (wet ? " under water" : "") + (reason ? "" : ": for no reason"));
                    }
                    n[2] += com.windykindy49.dreamrift.core.Places.startAt(ow, new BlockPos(wx, Y, wz), st) != null ? 1 : 0;
                }
                return n;
            }
        }
        return null;
    }

    private static int count(BlockPos a, BlockPos b, net.minecraft.block.Block block) {
        int n = 0;
        for (BlockPos q : BlockPos.iterate(a, b)) {
            if (ow.getBlockState(q).isOf(block)) {
                n++;
            }
        }
        return n;
    }

    static void script(MinecraftServer server) {
        after(5, () -> {
            p = DevSelfTest.p;
            ow = DevSelfTest.ow;
            home = DevSelfTest.home;
            Y = DevSelfTest.Y;
            awake();
            DevSelfTest.day();
            Nightmares.allowStrong = false;
            d().badDream = false;
            d().diary.clear();
            for (int cx = 11; cx <= 26; cx++) {
                for (int cz = 11; cz <= 22; cz++) {
                    ow.setChunkForced(cx, cz, true);
                }
            }
            for (String s : new String[]{"moon_glade", "sleepy_well", "dreamers_circle", "thin_place", "abode"}) {
                check("structure " + s, server.getRegistryManager().get(RegistryKeys.STRUCTURE).get(Dreamrift.id(s)) != null);
            }
            check("dreams of places are described", PlaceDreams.count() == 8);
            // a hut one lives in, walled all round but for one doorway: the path of the dream must find the way in
            for (int x = 60; x <= 66; x++) {
                for (int z = 60; z <= 66; z++) {
                    ow.setBlockState(new BlockPos(x, Y - 1, z), Blocks.OAK_PLANKS.getDefaultState());
                    boolean wall = x == 60 || x == 66 || z == 60 || z == 66;
                    for (int y = 0; y <= 2; y++) {
                        ow.setBlockState(new BlockPos(x, Y + y, z), wall && !(x == 66 && z == 63 && y < 2) ? Blocks.COBBLESTONE.getDefaultState() : Blocks.AIR.getDefaultState());
                    }
                }
            }
            p.teleport(ow, 63.5, Y, 63.5, 0.0F, 0.0F);
        });
        after(3, () -> {
            p.setOnGround(true);
            for (int i = 0; i < 40; i++) {
                Visits.mark(p, d(), 0L);
            }
            for (int i = 0; i < DreamLife.BUILDER; i++) {
                DreamLife.onPlaced(p, new BlockPos(63, Y, 63));
            }
            DayDiary.note(p, DayDiary.VICTORY, "minecraft:wither", 90);
            trader = EntityType.VILLAGER.create(ow);
            trader.refreshPositionAndAngles(home.getX() + 6.5, Y, home.getZ() - 6.5, 0.0F, 0.0F);
            trader.setAiDisabled(true);
            trader.setPersistent();
            ow.spawnEntity(trader);
            DreamLife.onTraded(p, trader);
            check("the day is written down: a victory, a trade, a building", d().diary.size() == 3 && d().diary.stream().anyMatch(e -> e.contains("snap")));
            wolf = EntityType.WOLF.create(ow);
            wolf.refreshPositionAndAngles(DevSelfTest.bedFoot.getX() + 1.5, Y, DevSelfTest.bedFoot.getZ() + 1.5, 0.0F, 0.0F);
            wolf.setPersistent();
            ow.spawnEntity(wolf);
            wolf.setOwner(p);
            wolf.setSitting(true);
            wolf.setInSittingPose(true);
            d().diary.removeIf(e -> e.getString("type").equals(DayDiary.TAMED));
            p.teleport(ow, DevSelfTest.bedFoot.getX() + 0.5, Y, DevSelfTest.bedFoot.getZ() + 0.5, 0.0F, 0.0F);
            SleepManager.fallAsleep(p, false);
        });
        after(5, () -> {
            ServerWorld dw = DreamWorld.world(server);
            check("the dream has its paths", SleepManager.isDreaming(p) && DreamWorld.LANDINGS.size() >= 3);
            boolean all = true;
            for (BlockPos landing : DreamWorld.LANDINGS) {
                boolean ok = walkable(dw, p.getBlockPos(), landing);
                if (!ok) {
                    Dreamrift.LOG.error("SELFTEST note: no way on foot from " + p.getBlockPos() + " to " + landing);
                }
                all &= ok;
            }
            check("every path can be walked from the bed to where it comes ashore: none ends in a wall", all);
            check("a victory: lights about the bed, and the trophy is remembered", blocksInPlot(Blocks.LANTERN) >= 4 && d().known.contains("trophy.minecraft:wither"));
            List<VillagerEntity> keepers = inPlot(VillagerEntity.class);
            check("the one traded with stands in the dream behind a stall", keepers.size() == 1 && keepers.get(0).getCommandTags().contains(DreamWorld.DREAM_KEEPER) && blocksInPlot(Blocks.RED_WOOL) >= 3);
            int gaps = blocksInPlot(ModBlocks.DREAM_GAP);
            check("what one built stands there unfinished", gaps >= 3);
            BlockPos o = DreamWorld.origin(d().plot);
            for (BlockPos g : BlockPos.iterate(o.add(-45, -20, -45), o.add(45, 16, 45))) {
                if (dw.getBlockState(g).isOf(ModBlocks.DREAM_GAP)) {
                    UseBlockCallback.EVENT.invoker().interact(p, dw, Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(g), Direction.UP, g.toImmutable(), false));
                }
            }
            check("finished in the dream, it earns inspiration", blocksInPlot(ModBlocks.DREAM_GAP) == 0 && d().earned.contains(Gifts.INSPIRATION));
            check("the window to the body is there", inPlot(NightmarePropEntity.class).stream().anyMatch(e -> e.getKind() == NightmarePropEntity.WINDOW));
            check("a pet that sat by the bed came along", inPlot(WolfEntity.class).stream().anyMatch(w -> w.getCommandTags().contains(DreamLife.PET) && p.getUuid().equals(w.getOwnerUuid())));
            NightmarePropEntity omen = new NightmarePropEntity(ModEntities.NIGHTMARE_PROP, dw);
            omen.setKind(NightmarePropEntity.OMEN);
            omen.setPosition(p.getX() + 1.0, p.getY() + 1.0, p.getZ());
            dw.spawnEntity(omen);
            UseEntityCallback.EVENT.invoker().interact(p, dw, Hand.MAIN_HAND, omen, null);
            check("an omen is read by touching it", omen.isRemoved() && d().count("omens") == 1);
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            trader.discard();
            // the next day: an animal tamed
            p.removeStatusEffect(ModEffects.WEARINESS);
            cow = EntityType.COW.create(ow);
            DreamLife.onTamed(p, cow);
            SleepManager.fallAsleep(p, false);
        });
        after(5, () -> {
            check("the trophy stays in the dream for good", blocksInPlot(Blocks.WITHER_SKELETON_SKULL) == 1);
            check("the animal of the day walks in the dream", inPlot(CowEntity.class).stream().anyMatch(c -> c.getCommandTags().contains(DreamLife.FOLLOWER)));
            // a dream for two
            q = DevSelfTest.fake(server, "Guest");
            DreamerState.of(q).awakened = true;
            q.teleport(ow, p.getX(), Y, p.getZ(), 0.0F, 0.0F);
        });
        // the folded Insomnia is given to a dream as any trophy is; only she does not stand there, she hangs
        after(2, () -> {
            awake();
            d().known.remove("trophy.minecraft:wither");
            d().known.add("trophy.dreamrift:deep_insomnia");
            p.teleport(ow, DevSelfTest.bedFoot.getX() + 0.5, Y, DevSelfTest.bedFoot.getZ() + 0.5, 0.0F, 0.0F);
            // (and with a parrot on the shoulder, which has no business there)
            net.minecraft.entity.passive.ParrotEntity bird = net.minecraft.entity.EntityType.PARROT.create(ow);
            bird.refreshPositionAndAngles(p.getX(), p.getY(), p.getZ(), 0.0F, 0.0F);
            bird.setOwner(p);
            ow.spawnEntity(bird);
            p.setOnGround(true);
            check("a parrot gets up on one's shoulder", bird.mountOnto(p) && !p.getShoulderEntityLeft().isEmpty());
            SleepManager.fallAsleep(p, false);
        });
        after(5, () -> {
            List<net.minecraft.entity.passive.ParrotEntity> birds = ow.getEntitiesByClass(net.minecraft.entity.passive.ParrotEntity.class, new Box(DevSelfTest.bedFoot).expand(12.0), e -> p.getUuid().equals(e.getOwnerUuid()));
            check("and stays where one lies when one falls asleep", birds.size() == 1 && p.getShoulderEntityLeft().isEmpty() && p.getShoulderEntityRight().isEmpty());
            birds.forEach(Entity::discard);
            ServerWorld dw = DreamWorld.world(server);
            BlockPos o = DreamWorld.origin(d().plot), hers = null;
            for (BlockPos g : BlockPos.iterate(o.add(-6, -3, -6), o.add(6, 6, 6))) {
                hers = dw.getBlockState(g).isOf(DeepThings.FOLDED) ? g.toImmutable() : hers;
            }
            BlockState she = hers == null ? null : dw.getBlockState(hers);
            check("the folded Insomnia hangs on a pillar of the dream she was given to", hers != null && dw.getBlockState(hers.offset(she.get(HorizontalFacingBlock.FACING).getOpposite())).isOf(Blocks.QUARTZ_PILLAR));
            check("nobody carries her out of it, and one that was hung up by hand is taken down again", hers != null && Block.getDroppedStacks(she, dw, hers, null).isEmpty()
                && Block.getDroppedStacks(DeepThings.FOLDED.getDefaultState(), dw, hers, null).size() == 1);
            d().known.remove("trophy.dreamrift:deep_insomnia");
            d().known.add("trophy.minecraft:wither");
        });
        after(2, () -> {
            awake();
            p.teleport(ow, DevSelfTest.bedFoot.getX() + 0.5, Y, DevSelfTest.bedFoot.getZ() + 0.5, 0.0F, 0.0F);
            q.teleport(ow, DevSelfTest.bedFoot.getX() + 2.5, Y, DevSelfTest.bedFoot.getZ() + 0.5, 0.0F, 0.0F);
            q.getInventory().insertStack(new ItemStack(Items.EMERALD, 5));
            SleepManager.offer(p, q);
            SleepManager.offer(q, p);
            SleepManager.fallAsleep(p, false);
        });
        after(3, () -> SleepManager.fallAsleep(q, false));
        after(3, () -> {
            Dreamer dq = DreamerState.of(q);
            BlockPos o = DreamWorld.origin(d().plot);
            check("two who agreed share the dream of the one who slept first", SleepManager.isDreaming(q) && p.getUuid().equals(dq.guestOf) && q.getBlockPos().getSquaredDistance(o) < 60.0 * 60.0
                && SleepManager.allies(p, q));
            check("the guest's things stay on the guest's body", q.getInventory().count(Items.EMERALD) == 0);
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
        });
        after(com.windykindy49.dreamrift.core.PlayerDreams.LINGER + 12, () -> {
            check("the dream goes out with its dreamer: the guest is back in their body", !SleepManager.isAsleep(q) && q.getWorld() == ow && q.getInventory().count(Items.EMERALD) == 5);
            q.networkHandler.onDisconnected(net.minecraft.text.Text.literal("done"));
            wolf.discard();
            // places, by the way the world itself would put them
            plant(server, ow, "dreamrift:moon_glade", 200, 200);
            plant(server, ow, "dreamrift:sleepy_well", 260, 200);
            plant(server, ow, "dreamrift:dreamers_circle", 320, 200);
            plant(server, ow, "dreamrift:thin_place", 380, 200);
            // the world is a different one every run, and may have a chest of its own lying where the abode is put
            chestsBefore = count(new BlockPos(180, Y - 2, 280), new BlockPos(250, Y + 12, 345), Blocks.CHEST);
            plant(server, ow, "dreamrift:abode", 200, 300);
            plant(server, ow, "minecraft:desert_pyramid", 330, 320);
        });
        after(30, () -> {
            BlockPos a = new BlockPos(180, Y - 6, 180), b = new BlockPos(420, Y + 12, 240);
            check("a moon glade: a ring of white flowers", count(a, b, Blocks.LILY_OF_THE_VALLEY) + count(a, b, Blocks.OXEYE_DAISY) + count(a, b, Blocks.WHITE_TULIP) + count(a, b, Blocks.AZURE_BLUET) >= 20);
            check("a sleepy well: water under a chain", count(a, b, Blocks.CHAIN) == 1 && count(a, b, Blocks.WATER) >= 3);
            check("a circle of dreamers: stones and a couch", count(a, b, ModBlocks.STONE_BED) == 2 && count(a, b, Blocks.ANDESITE) >= 8);
            check("a thin place: crystals in a ring, and more of them over its middle", count(a, b, Blocks.AMETHYST_CLUSTER) >= 5 && count(a, b, Blocks.CALCITE) >= 8);
            // what lies about each place, on the ground round it
            boolean lying = true;
            int meantAbout = 0, lyingAbout = 0;
            StringBuilder told = new StringBuilder();
            for (Object[] place : new Object[][]{{"dreamrift:moon_glade", 200, 200}, {"dreamrift:sleepy_well", 260, 200}, {"dreamrift:dreamers_circle", 320, 200}, {"dreamrift:thin_place", 380, 200}, {"dreamrift:abode", 200, 300}}) {
                int[] n = about(server, (String)place[0], (Integer)place[1], (Integer)place[2]);
                told.append(' ').append(place[0]).append('=').append(n == null ? "none" : n[0] + "/" + n[1] + "/" + n[2] + "/" + n[3]);
                lying &= n != null && n[0] >= 4 && n[1] + n[3] == n[0] && n[2] == 0;
                meantAbout += n == null ? 0 : n[0];
                lyingAbout += n == null ? 0 : n[1];
            }
            lying &= lyingAbout * 2 >= meantAbout;
            Dreamrift.LOG.info("SELFTEST note: about the places (meant/lying/at the place/left out for their ground):" + told);
            check("small things lie about each of the five places, on the ground round it; and to stand among them is not yet to be at the place", lying);
            BlockPos c = new BlockPos(180, Y - 2, 280), e = new BlockPos(250, Y + 12, 345);
            List<SleepwalkerEntity> keepers = ow.getEntitiesByClass(SleepwalkerEntity.class, new Box(c, e), k -> true);
            Dreamrift.LOG.info("SELFTEST note: abode stone beds " + count(c, e, ModBlocks.STONE_BED) + " chests " + count(c, e, Blocks.CHEST) + " keepers " + keepers.size());
            check("the abode: cells, a chest, and keepers who walk asleep", count(c, e, ModBlocks.STONE_BED) == 16 && count(c, e, Blocks.CHEST) - chestsBefore == 1 && keepers.size() >= 5
                && keepers.stream().allMatch(k -> k.isSleepwalking() && Slumber.sleeps(k)));
            check("loot of the abode", server.getLootManager().getLootTable(Dreamrift.id("chests/abode")) != net.minecraft.loot.LootTable.EMPTY
                && server.getLootManager().getLootTable(Dreamrift.id("entities/sleepwalker")) != net.minecraft.loot.LootTable.EMPTY);
            if (!keepers.isEmpty()) {
                SleepwalkerEntity k = keepers.get(0);
                k.wake(null);
                check("a keeper can be woken", k.isAwake() && !Slumber.sleeps(k));
                Slumber.sleep(k, 100);
            }
            keepers.forEach(Entity::discard);
            // the well at night
            DevSelfTest.night();
            BlockPos water = null;
            for (BlockPos w : BlockPos.iterate(new BlockPos(236, Y - 2, 176), new BlockPos(294, Y + 2, 229))) {
                // (a village may have grown up by the well, and has water of its own)
                if (ow.getBlockState(w).isOf(Blocks.WATER) && Places.inside(ow, w, Places.SLEEPY_WELL)) {
                    water = w.toImmutable();
                }
            }
            if (water != null) {
                // from the rim, past the chain that hangs over the middle
                p.teleport(ow, water.getX() + 1.5, water.getY() + 2.0, water.getZ() + 0.5, 0.0F, 90.0F);
                aim(Vec3d.ofCenter(water).add(0.0, 0.4, 0.0));
            }
            Dreamrift.LOG.info("SELFTEST note: water=" + water + " starts=" + ow.getStructureAccessor().getStructureStarts(new net.minecraft.util.math.ChunkPos(new BlockPos(260, Y, 200)), st -> true).size());
            check("the place knows itself", water != null && Places.inside(ow, water, Places.SLEEPY_WELL) && !Places.inGlade(ow, water));
        });
        after(2, () -> {
            int before = countItem(ModItems.MOON_WATER);
            hold(new ItemStack(Items.GLASS_BOTTLE));
            UseItemCallback.EVENT.invoker().interact(p, ow, Hand.MAIN_HAND);
            check("at night the water of the well is moon water", countItem(ModItems.MOON_WATER) == before + 1);
            DevSelfTest.day();
            // the dream of a place: a temple, with the pillow
            PlaceDreams.scene = 10;
            awake();
            BlockPos inPyramid = new BlockPos(340, Y + 1, 330);
            net.minecraft.world.gen.structure.Structure pyramid = server.getRegistryManager().get(RegistryKeys.STRUCTURE).get(new net.minecraft.util.Identifier("desert_pyramid"));
            net.minecraft.structure.StructureStart start = null;
            for (BlockPos s : BlockPos.iterate(new BlockPos(320, Y, 310), new BlockPos(360, Y, 350))) {
                start = Places.startAt(ow, s, pyramid);
                if (start != null) {
                    inPyramid = new BlockPos(Places.boxOf(start).getCenter().getX(), Y + 1, Places.boxOf(start).getCenter().getZ());
                    break;
                }
            }
            Dreamrift.LOG.info("SELFTEST note: pyramid " + (start == null ? "not found" : Places.boxOf(start).toString()) + " sleeping at " + inPyramid);
            p.teleport(ow, inPyramid.getX() + 0.5, inPyramid.getY(), inPyramid.getZ() + 0.5, 0.0F, 0.0F);
            SleepManager.fallAsleepWithPillow(p);
        });
        after(70, () -> {
            check("with a pillow inside a building one sees the dream of the place", SleepManager.isDreaming(p) && d().place.equals("dreamrift:temple") && blocksInPlot(Blocks.SANDSTONE) > 100);
            check("its history is played out", !inPlot(VillagerEntity.class).isEmpty() || !inPlot(com.windykindy49.dreamrift.entity.ShadeEntity.class).isEmpty());
            List<NightmarePropEntity> memory = inPlot(NightmarePropEntity.class).stream().filter(e -> e.getKind() == NightmarePropEntity.MEMORY).toList();
            check("and then its memory gathers", memory.size() == 1 && d().placeReady);
            if (!memory.isEmpty()) {
                UseEntityCallback.EVENT.invoker().interact(p, p.getWorld(), Hand.MAIN_HAND, memory.get(0), null);
            }
            check("taken, it marks the place as gone through", d().placeDone && d().known.contains("atlas.dreamrift:temple"));
            // the cellar of the pyramid did not fit into the flat world: its traps are laid by hand
            BlockPos hall = BlockPos.ofFloored(d().bodyX, d().bodyY, d().bodyZ);
            ow.setBlockState(hall.add(3, 0, 0), Blocks.TNT.getDefaultState());
            ow.setBlockState(hall.add(3, 1, 0), Blocks.STONE_PRESSURE_PLATE.getDefaultState());
            ow.setBlockState(hall.add(-3, 0, 0), Blocks.CHEST.getDefaultState());
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
        });
        after(3, () -> {
            check("in the morning the traps and the hiding place glimmer", Highlights.count(p) >= 3);
            p.removeStatusEffect(ModEffects.WEARINESS);
            check("the second time the building has no dream of its own", PlaceDreams.find(p, d(), ow, p.getBlockPos()) == null);
            PlaceDreams.scene = 2000;
            // the story of a villager, three dreams long
            teller = EntityType.VILLAGER.create(ow);
            teller.refreshPositionAndAngles(home.getX() + 4.5, Y, home.getZ() + 4.5, 0.0F, 0.0F);
            teller.setPersistent();
            teller.setAiDisabled(true);
            ow.spawnEntity(teller);
            Slumber.sleep(teller, 100000);
            p.teleport(ow, home.getX() + 3.5, Y, home.getZ() + 3.5, 0.0F, 0.0F);
        });
        after(3, () -> {
            hold(new ItemStack(ModItems.DREAM_SPINDLE));
            ModItems.DREAM_SPINDLE.useOnEntity(p.getMainHandStack(), p, teller, Hand.MAIN_HAND);
        });
        after(12, () -> {
            List<ItemEntity> lost = inPlot(ItemEntity.class).stream().filter(e -> e.getStack().isOf(ModItems.VILLAGER_KEEPSAKE)).toList();
            check("the first dream of the story: something is lost in it", SleepManager.isDreaming(p) && d().story == 1 && lost.size() == 1);
            lost.forEach(Entity::discard);
            hold(new ItemStack(ModItems.VILLAGER_KEEPSAKE));
            List<VillagerEntity> keepers = inPlot(VillagerEntity.class);
            if (!keepers.isEmpty()) {
                UseEntityCallback.EVENT.invoker().interact(p, p.getWorld(), Hand.MAIN_HAND, keepers.get(0), null);
            }
            check("brought back, it moves the story on", VillageStory.stage(teller) == 1 && countItem(ModItems.VILLAGER_KEEPSAKE) == 0);
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            p.removeStatusEffect(ModEffects.WEARINESS);
            check("one dream of the story a night", VillageStory.enter(p, d(), teller) == 0);
            ow.setTimeOfDay(ow.getTimeOfDay() + 24000L);
        });
        after(3, () -> {
            hold(new ItemStack(ModItems.DREAM_SPINDLE));
            ModItems.DREAM_SPINDLE.useOnEntity(p.getMainHandStack(), p, teller, Hand.MAIN_HAND);
        });
        after(12, () -> {
            Nightmares.Session s = Nightmares.of(p.getUuid());
            check("the second dream: it is afraid, and the dream is a nightmare", d().story == 2 && s != null && s.rules.equals(List.of(Fear.SILENCE)) && s.bell != null);
            if (s != null && s.bell != null) {
                UseBlockCallback.EVENT.invoker().interact(p, p.getWorld(), Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(s.bell), Direction.UP, s.bell, false));
            }
        });
        after(3, () -> {
            check("beaten, it moves the story on", VillageStory.stage(teller) == 2);
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            p.removeStatusEffect(ModEffects.WEARINESS);
            ow.setTimeOfDay(ow.getTimeOfDay() + 24000L);
        });
        after(3, () -> {
            hold(new ItemStack(ModItems.DREAM_SPINDLE));
            ModItems.DREAM_SPINDLE.useOnEntity(p.getMainHandStack(), p, teller, Hand.MAIN_HAND);
        });
        after(12, () -> {
            int offers = teller.getOffers().size();
            List<VillagerEntity> keepers = inPlot(VillagerEntity.class);
            hold(ItemStack.EMPTY);
            if (!keepers.isEmpty()) {
                UseEntityCallback.EVENT.invoker().interact(p, p.getWorld(), Hand.MAIN_HAND, keepers.get(0), null);
            }
            Dreamrift.LOG.info("SELFTEST note: story=" + d().story + " keepers=" + keepers.size() + " stage=" + VillageStory.stage(teller) + " offers=" + teller.getOffers().size() + "/" + offers
                + " stories=" + d().count("stories") + " dreaming=" + SleepManager.isDreaming(p) + " tags=" + teller.getCommandTags());
            check("the third dream: the story is told, and a trade opens that no one else has", d().count("stories") == 1 && VillageStory.stage(teller) == 3 && teller.getOffers().size() == offers + 1);
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
        });
        after(3, () -> {
            check("its first gift comes out of the dream", countItem(ModItems.DREAM_POLLEN) >= 4);
            teller.discard();
            p.removeStatusEffect(ModEffects.WEARINESS);
            // the dream of the dragon's egg
            BlockPos egg = home.add(5, 0, -3);
            ow.setBlockState(egg, Blocks.DRAGON_EGG.getDefaultState());
            p.teleport(ow, egg.getX() + 1.5, Y, egg.getZ() + 0.5, 0.0F, 0.0F);
            hold(new ItemStack(ModItems.DREAM_SPINDLE));
            ModItems.DREAM_SPINDLE.useOnBlock(new ItemUsageContext(p, Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(egg), Direction.UP, egg, false)));
        });
        after(4, () -> {
            List<ItemEntity> essence = inPlot(ItemEntity.class).stream().filter(e -> e.getStack().isOf(ModItems.DREAM_ESSENCE)).toList();
            check("the dragon's egg dreams of the End, and one flies in it", SleepManager.isDreaming(p) && d().great.equals(GreatDreams.EGG) && blocksInPlot(Blocks.END_STONE) > 100 && p.getAbilities().allowFlying);
            check("its essence lies there", essence.size() == 1 && "minecraft:ender_dragon".equals(DreamEssenceItem.mob(essence.get(0).getStack())));
            if (!essence.isEmpty()) {
                p.getInventory().insertStack(essence.get(0).getStack().copy());
                essence.get(0).discard();
            }
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
        });
        after(3, () -> {
            check("the essence of a great dream comes out, once", countItem(ModItems.DREAM_ESSENCE) == 1 && d().known.contains("great.egg") && !p.getAbilities().allowFlying);
            ow.setBlockState(home.add(5, 0, -3), Blocks.AIR.getDefaultState());
            p.removeStatusEffect(ModEffects.WEARINESS);
            elder = EntityType.ELDER_GUARDIAN.create(ow);
            elder.refreshPositionAndAngles(home.getX() + 5.5, Y, home.getZ() + 5.5, 0.0F, 0.0F);
            elder.setAiDisabled(true);
            ow.spawnEntity(elder);
            Slumber.sand(elder);
            p.teleport(ow, home.getX() + 3.5, Y, home.getZ() + 5.5, 0.0F, 0.0F);
        });
        after(3, () -> {
            hold(new ItemStack(ModItems.DREAM_SPINDLE));
            ModItems.DREAM_SPINDLE.useOnEntity(p.getMainHandStack(), p, elder, Hand.MAIN_HAND);
        });
        after(3, () -> {
            check("the Elder Guardian dreams of a drowned temple", SleepManager.isDreaming(p) && d().great.equals(GreatDreams.GUARDIAN) && blocksInPlot(Blocks.PRISMARINE_BRICKS) > 100);
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            elder.discard();
            p.removeStatusEffect(ModEffects.WEARINESS);
            p.setHealth(p.getMaxHealth());
            p.teleport(ow, home.getX() + 0.5, Y, home.getZ() + 0.5, 0.0F, 0.0F);
            for (int cx = 11; cx <= 26; cx++) {
                for (int cz = 11; cz <= 22; cz++) {
                    ow.setChunkForced(cx, cz, false);
                }
            }
        });
    }
}
