package com.windykindy49.dreamrift;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.countItem;
import static com.windykindy49.dreamrift.DevSelfTest.d;
import static com.windykindy49.dreamrift.DevSelfTest.hold;
import static com.windykindy49.dreamrift.DevSelfTest.until;

import com.windykindy49.dreamrift.block.PlaneBlocks;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.entity.RiftEntity;
import com.windykindy49.dreamrift.item.DreamFragmentItem;
import com.windykindy49.dreamrift.item.NeedleItems;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.plane.PlaneField;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeType;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** The checks of the first part of the fifth stage: the lie of the plane and that it can be walked, the needle, the breach, rifts and threads, falling, onirite, the blocks of the plane. */
final class DevSelfTest5 {
    private static ServerPlayerEntity p;
    /** How long it took to reckon where one would come out, how many ticks later the ground was there (-1: not yet), and how many have gone by. */
    private static long aheadMs;
    private static int aheadIn = -1, aheadTicks;
    private static double bodyX, bodyZ;
    private static ServerWorld ow, plane;
    private static int Y;
    private static RiftEntity rift;
    private static BlockPos glass, firstThread;
    private static int dreamsAwake;

    private DevSelfTest5() {
    }

    private static ItemStack craft(MinecraftServer server, ItemStack... stacks) {
        CraftingInventory grid = new CraftingInventory(new ScreenHandler(null, -1) {
            @Override
            public ItemStack quickMove(PlayerEntity player, int slot) {
                return ItemStack.EMPTY;
            }

            @Override
            public boolean canUse(PlayerEntity player) {
                return true;
            }
        }, 3, 3);
        for (int i = 0; i < stacks.length; i++) {
            grid.setStack(i, stacks[i]);
        }
        return server.getRecipeManager().getFirstMatch(RecipeType.CRAFTING, grid, ow).map(r -> r.craft(grid, server.getRegistryManager())).orElse(ItemStack.EMPTY);
    }

    private static BlockPos standOn(BlockPos top) {
        return top.up();
    }

    static void script(MinecraftServer server) {
        after(5, () -> {
            p = DevSelfTest.p;
            ow = DevSelfTest.ow;
            Y = DevSelfTest.Y;
            plane = Plane.world(server);
            check("the common plane is a world of its own", plane != null && PlaneField.salt == server.getSaveProperties().getGeneratorOptions().getSeed());
            if (plane == null) {
                return;
            }
            // the lie of the plane: a stream near the middle, laid as it is worked out, and running the way it should
            BlockPos a = PlaneField.nearestStream(0, 0, 400);
            check("a stream runs near the middle of the plane", a != null);
            if (a == null) {
                return;
            }
            check("where the plan says stream, the world has dense light at the level of the streams", plane.getBlockState(a).isOf(ModBlocks.DREAM_GLAZE) && plane.getBlockState(a.up()).isAir()
                && plane.getBlockState(a.down()).isAir());
            // away from the middle, where the streams cross
            BlockPos reach = null;
            for (int[] c : new int[][]{{300, 200}, {-300, 200}, {300, -200}, {-300, -200}, {500, 0}}) {
                // not where a stream stands wide in a backwater
                BlockPos on = PlaneField.nearestStream(c[0], c[1], 400);
                if (reach == null && on != null && PlaneField.backwaterNear(on.getX(), on.getZ(), 20.0) == null) {
                    reach = on;
                }
            }
            int width = 0;
            for (int dx = -12; dx <= 12 && reach != null; dx++) {
                for (int dz = -12; dz <= 12; dz++) {
                    width += PlaneField.stream(reach.getX() + dx, reach.getZ() + dz) ? 1 : 0;
                }
            }
            Dreamrift.LOG.info("SELFTEST note: stream cells about " + a + ": " + width);
            check("a stream is a band, not a blot", width >= 30 && width <= 25 * 14);
            BlockPos far = null;
            for (int[] c : new int[][]{{900, -700}, {-900, 700}, {900, 700}, {-900, -700}, {1200, 0}}) {
                // where the stream runs, not where it stands in a backwater
                BlockPos on = PlaneField.nearestStream(c[0], c[1], 400);
                if (far == null && on != null && PlaneField.backwaterNear(on.getX(), on.getZ(), 6.0) == null) {
                    far = on;
                }
            }
            Vec3d flow = far == null ? Vec3d.ZERO : PlaneField.flow(far.getX() + 0.5, far.getZ() + 0.5);
            check("a stream carries towards the middle of the plane", far != null && flow.lengthSquared() > 1.0e-5 && flow.x * -far.getX() + flow.z * -far.getZ() >= 0.0);
            // every island of a stretch of the plane can be walked to from the stream it lies against
            List<PlaneField.Island> islands = PlaneField.islands(-420, -420, 420, 420);
            int reached = 0, groves = 0;
            for (PlaneField.Island i : islands) {
                BlockPos bank = DevSelfTest.bankOf(i);
                // (a stone of rapids may stand on that very cell of the stream: then one sets out from the free cell of the stream nearest to it)
                if (bank != null && !plane.getBlockState(standOn(bank)).getCollisionShape(plane, standOn(bank)).isEmpty()) {
                    BlockPos free = null;
                    for (BlockPos c : BlockPos.iterate(bank.add(-3, 0, -3), bank.add(3, 0, 3))) {
                        BlockPos on = new BlockPos(c.getX(), com.windykindy49.dreamrift.plane.PlaneField.level(c.getX(), c.getZ()), c.getZ());
                        if (PlaneField.stream(c.getX(), c.getZ()) && plane.getBlockState(standOn(on)).getCollisionShape(plane, standOn(on)).isEmpty()
                            && plane.getBlockState(standOn(on).up()).getCollisionShape(plane, standOn(on).up()).isEmpty() && (free == null || on.getSquaredDistance(bank) < free.getSquaredDistance(bank))) {
                            free = on;
                        }
                    }
                    if (free != null) {
                        Dreamrift.LOG.info("SELFTEST note: island at " + i.x() + "," + i.z() + ": something stands on the stream at " + bank + " (" + plane.getBlockState(standOn(bank)).getBlock() + "); setting out from " + free);
                        bank = free;
                    }
                }
                BlockPos top = null;
                for (int r = 0; r <= i.radius() && top == null; r++) {
                    for (int dx = -r; dx <= r && top == null; dx++) {
                        for (int dz = -r; dz <= r && top == null; dz++) {
                            BlockPos q = new BlockPos(i.x() + dx, com.windykindy49.dreamrift.plane.PlaneField.level(i.x() + dx, i.z() + dz), i.z() + dz);
                            if (i.covers(q.getX(), q.getZ()) && !PlaneField.stream(q.getX(), q.getZ()) && plane.getBlockState(q.up()).getCollisionShape(plane, q.up()).isEmpty()
                                && plane.getBlockState(q.up(2)).getCollisionShape(plane, q.up(2)).isEmpty() && !plane.getBlockState(q).getCollisionShape(plane, q).isEmpty()) {
                                top = q;
                            }
                        }
                    }
                }
                boolean ok = bank != null && top != null && DevSelfTest3b.walkable(plane, standOn(bank), standOn(top));
                if (!ok) {
                    Dreamrift.LOG.error("SELFTEST note: island at " + i.x() + "," + i.z() + " kind " + i.kind() + " r " + i.radius() + " bank " + bank + " top " + top + " cannot be walked to");
                }
                reached += ok ? 1 : 0;
                groves += i.kind() == PlaneField.GROVE ? 1 : 0;
            }
            Dreamrift.LOG.info("SELFTEST note: islands " + islands.size() + " reached " + reached + " groves " + groves);
            check("every island lies against a stream and can be walked to: none is cut off, none has a wall across the way", islands.size() >= 4 && reached == islands.size());
            // the needle
            ItemStack blank = craft(server, new ItemStack(net.minecraft.item.Items.GOLD_INGOT), new ItemStack(ModItems.TANGLED_THREAD), new ItemStack(ModItems.NIGHTMARE_STING));
            check("gold, tangled thread and the sting make an unfinished needle", blank.isOf(ModItems.UNFINISHED_NEEDLE));
            ItemStack four = craft(server, new ItemStack(ModItems.UNFINISHED_NEEDLE), DreamFragmentItem.of(EntityType.COW), DreamFragmentItem.of(EntityType.PIG), DreamFragmentItem.of(EntityType.SHEEP),
                DreamFragmentItem.of(EntityType.CHICKEN));
            check("scraps of dreams are threaded into it, each kind once", four.isOf(ModItems.UNFINISHED_NEEDLE) && NeedleItems.kinds(four).size() == 4
                && craft(server, four.copy(), DreamFragmentItem.of(EntityType.COW)).isEmpty()
                && craft(server, new ItemStack(ModItems.UNFINISHED_NEEDLE), DreamFragmentItem.of(EntityType.COW), DreamFragmentItem.of(EntityType.COW)).isEmpty());
            ItemStack done = craft(server, four.copy(), DreamFragmentItem.of(EntityType.ZOMBIE), DreamFragmentItem.of(EntityType.SKELETON), DreamFragmentItem.of(EntityType.SPIDER),
                DreamFragmentItem.of(EntityType.CREEPER), DreamFragmentItem.of(EntityType.VILLAGER), DreamFragmentItem.of(EntityType.ENDERMAN));
            check("with the tenth kind it is the dreamer's needle", done.isOf(ModItems.DREAMER_NEEDLE));
            // into one's own dream, with raw onirite in the pocket
            if (SleepManager.isAsleep(p)) {
                SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            p.removeStatusEffect(ModEffects.WEARINESS);
            DevSelfTest.day();
            d().badDream = false;
            d().diary.clear();
            p.teleport(ow, DevSelfTest.home.getX() + 0.5, Y, DevSelfTest.home.getZ() + 0.5, 0.0F, 0.0F);
            p.getInventory().insertStack(new ItemStack(ModItems.RAW_ONIRITE, 2));
            dreamsAwake = countItem(ModItems.DREAM);
            SleepManager.fallAsleep(p, false);
        });
        after(10, () -> {
            if (plane == null) {
                return;
            }
            check("raw onirite goes into the dream with the sleeper", SleepManager.isDreaming(p) && countItem(ModItems.RAW_ONIRITE) == 2 && d().rawOnirite == 2);
            BlockPos o = DreamWorld.origin(d().plot);
            check("the needle works only at the edge of the dream", "not_edge".equals(Plane.cannotBreach(p)));
            p.teleport(DreamWorld.world(server), o.getX() + 0.5 + DreamWorld.EDGE - 3.0, o.getY() + 2.0, o.getZ() + 0.5, 0.0F, 0.0F);
            com.windykindy49.dreamrift.DevSelfTest.hold(ItemStack.EMPTY);
            int had = DevSelfTest.clear(ModItems.DREAM);
            check("and the breach has its price", "no_dreams".equals(Plane.cannotBreach(p)) && !Plane.breach(p));
            p.getInventory().insertStack(new ItemStack(ModItems.DREAM, Plane.BREACH_DREAMS + 3));
            d().rank = Math.min(d().rank, Dreamer.RANK_LUCID);
            // (one whose body lies far off, where nobody has been: about home the ground is kept awake for the checks)
            bodyX = d().bodyX;
            bodyZ = d().bodyZ;
            d().bodyX = 4100.5;
            d().bodyZ = -3300.5;
            Plane.thought(4100, -3301);
            // whoever has an anchor over there is asked about once, as they lie down: the ground about it is asked for then and there
            if (plane != null) {
                d().memory.putLong(com.windykindy49.dreamrift.plane.Anchor.KEY, new BlockPos(-6200, 64, 5100).asLong());
                Plane.ahead(p, d(), true);
                check("the ground about an anchor is asked for as soon as one lies down to come out by it", Plane.awaits(p));
                d().memory.remove(com.windykindy49.dreamrift.plane.Anchor.KEY);
            }
        });
        // (what stands about that spot is thought out beside the game, from when one lies down there; here nobody has lain down there)
        until("what stands about the spot is thought out", 4000, () -> plane == null || Plane.thought(4100, -3301));
        after(1, () -> {
            if (plane == null) {
                return;
            }
            long t0 = System.nanoTime();
            Plane.ahead(p, d(), false);
            aheadMs = (System.nanoTime() - t0) / 1000000L;
        });
        for (int i = 0; i < 400; i++) {
            after(1, () -> {
                if (plane != null && aheadIn < 0 && Plane.awaited(p)) {
                    aheadIn = aheadTicks;
                }
                aheadTicks++;
                if (plane != null && aheadIn < 0 && aheadTicks % 40 == 0) {
                    Plane.ahead(p, d(), false);
                }
            });
        }
        after(1, () -> {
            if (plane == null) {
                return;
            }
            check("the plane is laid while the edge is being torn", aheadIn >= 0);
            long t1 = System.nanoTime();
            plane.getChunk(-4100 >> 4, 3300 >> 4);
            Dreamrift.LOG.info("SELFTEST note: a piece of the plane where nobody has been, asked for at once, takes " + (System.nanoTime() - t1) / 1000000L + " ms");
            d().bodyX = bodyX;
            d().bodyZ = bodyZ;
            long t0 = System.nanoTime();
            check("the edge gives way: eight dreams, and one stands on the common plane", Plane.cannotBreach(p) == null && Plane.breach(p) && Plane.is(p.getWorld()) && d().onPlane
                && countItem(ModItems.DREAM) == 3 && SleepManager.isDreaming(p));
            Dreamrift.LOG.info("SELFTEST note: reckoned the way out in " + aheadMs + " ms, the ground was there after " + aheadIn + " ticks, stepped out in " + (System.nanoTime() - t0) / 1000000L + " ms");
            check("whoever has broken out of their dream is a Walker", d().rank == Dreamer.RANK_WALKER);
        });
        after(20, () -> {
            if (plane == null || !Plane.is(p.getWorld())) {
                return;
            }
            rift = Plane.riftOf(plane, p.getUuid(), RiftEntity.TO_DREAM);
            int bx = (int)Math.floor(d().bodyX), bz = (int)Math.floor(d().bodyZ);
            check("one's own rift hangs over where the body lies", rift != null && Math.abs(rift.getX() - (bx + 0.5)) < 0.01 && Math.abs(rift.getZ() - (bz + 0.5)) < 0.01);
            if (rift == null) {
                return;
            }
            BlockPos bank = PlaneField.nearestStream(bx, bz, 400);
            firstThread = rift.getThread().length == 0 ? null : BlockPos.fromLong(rift.getThread()[0]);
            Dreamrift.LOG.info("SELFTEST note: rift at " + rift.getBlockPos() + " thread " + rift.getThread().length + " bank " + bank + " player " + p.getBlockPos());
            check("a thread of light runs from the rift to the nearest stream, and can be walked: it is one block wide and enters no wall", bank != null
                && DevSelfTest3b.walkable(plane, p.getBlockPos(), bank.up()) && (rift.getThread().length > 0 || PlaneField.stream(bx, bz)));
            check("one stands beside the rift, on something", !plane.getBlockState(p.getBlockPos().down()).isAir() && p.squaredDistanceTo(rift) < 12.0);
        });
        after(60, () -> {
            if (rift == null) {
                return;
            }
            Plane.step(p, rift);
            check("stepping into one's own rift is stepping back into one's own dream", DreamWorld.isDreamWorld(p.getWorld()) && d().viaPlane && !d().onPlane && SleepManager.isDreaming(p));
        });
        after(65, () -> {
            if (rift == null) {
                return;
            }
            RiftEntity back = Plane.riftOf(DreamWorld.world(server), p.getUuid(), RiftEntity.RETURN);
            check("the rift one came in by stands in the dream", back != null);
            int dreams = countItem(ModItems.DREAM);
            if (back != null) {
                Plane.step(p, back);
            }
            check("and leads back to the plane, asking nothing", Plane.is(p.getWorld()) && d().onPlane && countItem(ModItems.DREAM) == dreams);
            p.teleport(plane, p.getX(), 30.0, p.getZ(), 0.0F, 0.0F);
        });
        after(5, () -> {
            if (rift == null) {
                return;
            }
            Dreamrift.LOG.info("SELFTEST note: fell asleep=" + SleepManager.isAsleep(p) + " dreams=" + countItem(ModItems.DREAM) + " weary=" + p.hasStatusEffect(ModEffects.WEARINESS) + " world="
                + p.getWorld().getRegistryKey().getValue() + " y=" + p.getY());
            check("whoever falls off the plane wakes, and the dreams of that sleep are lost", !SleepManager.isAsleep(p) && countItem(ModItems.DREAM) == dreamsAwake && p.hasStatusEffect(ModEffects.WEARINESS)
                && p.getWorld() == ow);
            check("onirite comes out of the dream by itself", countItem(ModItems.RAW_ONIRITE) == 2);
            p.removeStatusEffect(ModEffects.WEARINESS);
            // the blocks of the plane in the waking world, by day
            DevSelfTest.day();
            glass = DevSelfTest.home.add(-6, 0, -6);
            ow.setBlockState(glass, ModBlocks.MOON_GLASS.getDefaultState());
            ow.setBlockState(glass.east(), ModBlocks.SHIFTING_BRICK.getDefaultState());
            ow.setBlockState(glass.west().down(), ModBlocks.DREAMSTONE.getDefaultState());
            ow.setBlockState(glass.west(), ModBlocks.SLEEP_SAPLING.getDefaultState());
        });
        after(125, () -> {
            if (rift == null) {
                return;
            }
            check("the rift of one who has woken flickers and closes, and its thread dries up", rift.isRemoved() && (firstThread == null || plane.getBlockState(firstThread).isAir()));
            check("by day moon glass is dark and shifting brick can be walked through", !ow.getBlockState(glass).get(PlaneBlocks.MoonGlass.LIT) && !ow.getBlockState(glass.east()).get(PlaneBlocks.ShiftingBrick.SOLID)
                && ow.getBlockState(glass.east()).getCollisionShape(ow, glass.east()).isEmpty());
            DevSelfTest.night();
            for (int i = 0; i < 60 && ow.getBlockState(glass.west()).isOf(ModBlocks.SLEEP_SAPLING); i++) {
                ((PlaneBlocks.Sapling)ModBlocks.SLEEP_SAPLING).grow(ow, ow.random, glass.west(), ow.getBlockState(glass.west()));
            }
            check("a sapling of sleep wood grows into a tree, on dreamstone too", ow.getBlockState(glass.west()).isOf(ModBlocks.SLEEP_LOG) && ow.getBlockState(glass.west().up(5)).isOf(ModBlocks.SLEEP_LEAVES)
                || ow.getBlockState(glass.west().up(4)).isOf(ModBlocks.SLEEP_LEAVES) || ow.getBlockState(glass.west().up(6)).isOf(ModBlocks.SLEEP_LEAVES));
        });
        after(150, () -> {
            if (rift == null) {
                return;
            }
            check("by night moon glass glows and shifting brick is solid", ow.getBlockState(glass).get(PlaneBlocks.MoonGlass.LIT) && ow.getBlockState(glass.east()).get(PlaneBlocks.ShiftingBrick.SOLID)
                && !ow.getBlockState(glass.east()).getCollisionShape(ow, glass.east()).isEmpty());
            // a whole sleep with raw onirite in the pocket; the pockets have filled up over all these checks, and what ripens needs room
            for (net.minecraft.item.Item junk : new net.minecraft.item.Item[]{ModItems.DREAM_SPINDLE, ModItems.NIGHTMARE_STING, ModItems.MIDNIGHT_CLOAK, ModItems.NIGHT_CANDLE, ModItems.VILLAGER_TOKEN,
                ModItems.DREAM_FRAGMENT, ModItems.NIGHTMARE_SCRAP}) {
                DevSelfTest.clear(junk);
            }
            DevSelfTest.day();
            p.teleport(ow, DevSelfTest.home.getX() + 0.5, Y, DevSelfTest.home.getZ() + 0.5, 0.0F, 0.0F);
            SleepManager.fallAsleep(p, false);
        });
        after(10, () -> {
            if (rift == null) {
                return;
            }
            Dreamrift.LOG.info("SELFTEST note: before ripening asleep=" + SleepManager.isAsleep(p) + " carried raw=" + d().rawOnirite + " in dream raw=" + countItem(ModItems.RAW_ONIRITE) + " fullSleeps="
                + d().fullSleeps + " start=" + d().sleepStart + " now=" + ow.getTime());
            d().sleepStart -= 30000L;
            d().lastFullSleepDay = -5L;
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
            Dreamrift.LOG.info("SELFTEST note: after ripening raw=" + countItem(ModItems.RAW_ONIRITE) + " ripe=" + countItem(ModItems.MATURE_ONIRITE) + " fullSleeps=" + d().fullSleeps);
            check("a whole sleep ripens one crystal of onirite, and only one", countItem(ModItems.MATURE_ONIRITE) == 1 && countItem(ModItems.RAW_ONIRITE) == 1);
            check("ripe onirite hardens into reinforced", SleepManager.swap(p, ModItems.MATURE_ONIRITE, ModItems.REINFORCED_ONIRITE) && countItem(ModItems.REINFORCED_ONIRITE) == 1
                && !SleepManager.swap(p, ModItems.MATURE_ONIRITE, ModItems.REINFORCED_ONIRITE));
            p.removeStatusEffect(ModEffects.WEARINESS);
            DevSelfTest.clear(ModItems.RAW_ONIRITE);
            DevSelfTest.clear(ModItems.REINFORCED_ONIRITE);
            DevSelfTest.day();
        });
        others(server);
    }

    private static net.minecraft.entity.passive.CowEntity cow;
    private static net.minecraft.entity.passive.VillagerEntity sick;
    private static RiftEntity cowRift, sickRift;
    private static int homePlot, spindleWear, ownThings;

    private static int ownThings(MinecraftServer server) {
        return DreamWorld.world(server).getEntitiesByClass(net.minecraft.entity.Entity.class, new net.minecraft.util.math.Box(DreamWorld.origin(homePlot)).expand(70.0, 60.0, 70.0),
            e -> !(e instanceof PlayerEntity)).size();
    }
    private static BlockPos stepped, bedHead;

    /** The second part: rifts over other sleepers, their dreams entered from the plane and left again, and the bed of sleep wood. */
    private static void others(MinecraftServer server) {
        after(5, () -> {
            if (plane == null) {
                return;
            }
            ItemStack bed = craft(server, new ItemStack(ModItems.CLOUD_WOOL), new ItemStack(ModItems.CLOUD_WOOL), new ItemStack(ModItems.CLOUD_WOOL),
                new ItemStack(ModItems.SLEEP_PLANKS), new ItemStack(ModItems.SLEEP_PLANKS), new ItemStack(ModItems.SLEEP_PLANKS));
            check("cloud wool on planks of sleep wood makes a bed", bed.isOf(ModItems.SLEEP_BED));
            // a cow asleep where the plane has nothing under it, so that a thread must be laid; and a villager with a bad dream
            BlockPos spot = null;
            for (int r = 8; r < 40 && spot == null; r += 2) {
                for (int a = 0; a < 16 && spot == null; a++) {
                    int x = (int)Math.round(Math.cos(a * Math.PI / 8.0) * r), z = (int)Math.round(Math.sin(a * Math.PI / 8.0) * r);
                    List<BlockPos> thread = Plane.thread(x, z);
                    if (thread != null && thread.size() >= 3) {
                        spot = new BlockPos(x, Y, z);
                    }
                }
            }
            check("there is empty air on the plane near the middle of it", spot != null);
            if (spot == null) {
                return;
            }
            DevSelfTest.day();
            cow = EntityType.COW.create(ow);
            cow.refreshPositionAndAngles(spot.getX() + 0.5, Y, spot.getZ() + 0.5, 0.0F, 0.0F);
            cow.setPersistent();
            ow.spawnEntity(cow);
            com.windykindy49.dreamrift.core.Slumber.sleep(cow, 100000);
            sick = EntityType.VILLAGER.create(ow);
            sick.refreshPositionAndAngles(DevSelfTest.home.getX() - 6.5, Y, DevSelfTest.home.getZ() + 5.5, 0.0F, 0.0F);
            sick.setPersistent();
            ow.spawnEntity(sick);
            com.windykindy49.dreamrift.core.Slumber.sleep(sick, 100000);
            com.windykindy49.dreamrift.core.Healing.trouble(sick, com.windykindy49.dreamrift.core.Fear.DOORS);
            p.teleport(ow, DevSelfTest.home.getX() + 0.5, Y, DevSelfTest.home.getZ() + 0.5, 0.0F, 0.0F);
            DevSelfTest.clear(ModItems.DREAM_SPINDLE);
            p.getInventory().insertStack(new ItemStack(ModItems.DREAM_SPINDLE));
            SleepManager.fallAsleep(p, false);
        });
        after(10, () -> {
            if (cow == null) {
                return;
            }
            BlockPos o = DreamWorld.origin(d().plot);
            homePlot = d().plot;
            p.teleport(DreamWorld.world(server), o.getX() + 0.5 + DreamWorld.EDGE - 3.0, o.getY() + 2.0, o.getZ() + 0.5, 0.0F, 0.0F);
            hold(ItemStack.EMPTY);
            DevSelfTest.clear(ModItems.DREAM);
            p.getInventory().insertStack(new ItemStack(ModItems.DREAM, Plane.BREACH_DREAMS));
            check("the spindle goes into the dream with the sleeper, and the way to the plane is open again", countItem(ModItems.DREAM_SPINDLE) == 1 && Plane.breach(p) && Plane.is(p.getWorld()));
        });
        after(90, () -> {
            if (cow == null || !Plane.is(p.getWorld())) {
                return;
            }
            cowRift = Plane.riftOf(plane, cow.getUuid(), RiftEntity.TO_DREAM);
            sickRift = Plane.riftOf(plane, sick.getUuid(), RiftEntity.TO_DREAM);
            check("over a creature asleep in the waking world a rift opens on the plane, at the same place", cowRift != null && Math.abs(cowRift.getX() - cow.getX()) < 1.0
                && Math.abs(cowRift.getZ() - cow.getZ()) < 1.0);
            Dreamrift.LOG.info("SELFTEST note: cow at " + cow.getPos() + (cowRift == null ? "" : " its rift at " + cowRift.getPos()));
            check("a quiet sleep shows as a quiet rift, a bad dream as a ragged one", cowRift != null && sickRift != null && cowRift.getLook() == RiftEntity.QUIET && sickRift.getLook() == RiftEntity.RAGGED);
            if (cowRift == null || sickRift == null) {
                return;
            }
            Dreamrift.LOG.info("SELFTEST note: cow rift at " + cowRift.getBlockPos() + " thread " + cowRift.getThread().length + ", villager rift at " + sickRift.getBlockPos() + " thread "
                + sickRift.getThread().length + ", player " + p.getBlockPos());
            check("a thread of light is laid to the rift of another sleeper too, and can be walked from one's own rift to theirs", cowRift.getThread().length >= 3
                && DevSelfTest3b.walkable(plane, p.getBlockPos(), cowRift.getBlockPos()) && DevSelfTest3b.walkable(plane, p.getBlockPos(), sickRift.getBlockPos()));
            check("a thread never runs through an island", java.util.Arrays.stream(cowRift.getThread()).mapToObj(BlockPos::fromLong).noneMatch(b ->
                PlaneField.islands(b.getX() - 1, b.getZ() - 1, b.getX() + 1, b.getZ() + 1).stream().anyMatch(i -> i.covers(b.getX(), b.getZ()))));
            check("looking into a rift tells who is inside: nobody yet", Plane.inside(server, cow.getUuid()).isEmpty());
            Plane.peek(p, cowRift);
            hold(ItemStack.EMPTY);
            Plane.step(p, cowRift);
            check("without the spindle in hand a rift of another does not let one in", Plane.is(p.getWorld()) && d().onPlane && !d().away);
        });
        after(70, () -> {
            if (cowRift == null) {
                return;
            }
            ItemStack spindle = ItemStack.EMPTY;
            for (int i = 0; i < p.getInventory().size(); i++) {
                if (p.getInventory().getStack(i).isOf(ModItems.DREAM_SPINDLE)) {
                    spindle = p.getInventory().removeStack(i);
                    break;
                }
            }
            spindleWear = spindle.getDamage();
            p.setStackInHand(net.minecraft.util.Hand.OFF_HAND, spindle);
            stepped = p.getBlockPos();
            ownThings = ownThings(server);
            Plane.step(p, cowRift);
            check("with the spindle one steps into the dream of the sleeper: a dream of its own, and one's own dream stays where it was", DreamWorld.isDreamWorld(p.getWorld()) && d().away
                && d().plot == homePlot + Plane.AWAY && d().home() == homePlot && "minecraft:cow".equals(d().hostType) && d().viaPlane && !d().onPlane && SleepManager.isDreaming(p));
            check("the passage wears the spindle", p.getOffHandStack().getDamage() == spindleWear + 1);
        });
        after(10, () -> {
            if (cowRift == null || !d().away) {
                return;
            }
            BlockPos o = DreamWorld.origin(d().plot);
            check("the dream of the cow is there, and one stands in it", p.squaredDistanceTo(o.getX(), p.getY(), o.getZ()) < DreamWorld.EDGE * DreamWorld.EDGE
                && !p.getWorld().getBlockState(p.getBlockPos().down()).isAir());
            check("looking into the rift now shows the visitor", Plane.inside(server, cow.getUuid()).contains(p.getGameProfile().getName()));
            check("the rift one came in by stands in that dream", Plane.riftOf(DreamWorld.world(server), p.getUuid(), RiftEntity.RETURN) != null);
        });
        after(90, () -> {
            if (cowRift == null || !d().away) {
                return;
            }
            BlockPos away = DreamWorld.origin(d().plot);
            RiftEntity back = Plane.riftOf(DreamWorld.world(server), p.getUuid(), RiftEntity.RETURN);
            if (back != null) {
                Plane.step(p, back);
            }
            check("and leads back to the plane, to where one stepped off it", Plane.is(p.getWorld()) && d().onPlane && !d().away && d().plot == homePlot && d().hostType.isEmpty()
                && stepped != null && p.getBlockPos().getSquaredDistance(stepped) < 36.0 && SleepManager.isDreaming(p));
            Dreamrift.LOG.info("SELFTEST note: things in one's own dream before " + ownThings + ", after " + ownThings(server));
            check("one's own dream has stood all the while, with everything in it", ownThings > 0 && ownThings(server) == ownThings);
            check("the dream left behind comes apart", DreamWorld.world(server).getBlockState(away.down()).isAir() && Plane.inside(server, cow.getUuid()).isEmpty());
        });
        after(100, () -> {
            Dreamrift.LOG.info("SELFTEST note: before the ragged rift: the dreamer at " + p.getPos() + " in " + p.getWorld().getRegistryKey().getValue() + ", asleep " + SleepManager.isAsleep(p)
                + ", the rift " + (sickRift == null ? null : sickRift.getPos() + " removed " + sickRift.isRemoved()));
            if (sickRift == null || !Plane.is(p.getWorld())) {
                return;
            }
            Plane.step(p, sickRift);
            check("behind a ragged rift is a nightmare, with its rule", DreamWorld.isDreamWorld(p.getWorld()) && d().away && !d().nightmare.isEmpty()
                && com.windykindy49.dreamrift.core.Nightmares.of(p.getUuid()) != null);
        });
        after(20, () -> {
            if (sickRift == null || !d().away) {
                return;
            }
            com.windykindy49.dreamrift.core.Slumber.rouse(sick);
            check("the sleeper is woken", !com.windykindy49.dreamrift.core.Slumber.sleeps(sick));
        });
        after(60, () -> {
            if (sickRift == null) {
                return;
            }
            check("the dream does not go at once: for five seconds the rift flickers", d().away && DreamWorld.isDreamWorld(p.getWorld()) && (sickRift.isFading() || sickRift.isRemoved()));
        });
        after(100, () -> {
            if (sickRift == null) {
                return;
            }
            check("then whoever came from the plane is put back on the plane, still asleep", Plane.is(p.getWorld()) && d().onPlane && !d().away && d().plot == homePlot && SleepManager.isDreaming(p)
                && d().nightmare.isEmpty() && com.windykindy49.dreamrift.core.Nightmares.of(p.getUuid()) == null);
            check("and the rift of the one who woke is gone", sickRift.isRemoved());
            check("its thread dried up without cutting the thread of a neighbour", !cowRift.isRemoved() && DevSelfTest3b.walkable(plane, p.getBlockPos(), cowRift.getBlockPos()));
        });
        after(100, () -> {
            if (cowRift == null || !Plane.is(p.getWorld())) {
                return;
            }
            Plane.step(p, cowRift);
            check("the way into the other dream is open as before", d().away && DreamWorld.isDreamWorld(p.getWorld()));
        });
        after(10, () -> {
            if (cowRift == null) {
                return;
            }
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
            check("waking in a dream reached from the plane is waking in one's own body, and one's own dream is one's own again", !SleepManager.isAsleep(p) && p.getWorld() == ow && !d().away
                && d().plot == homePlot && p.squaredDistanceTo(DevSelfTest.home.getX() + 0.5, Y, DevSelfTest.home.getZ() + 0.5) < 9.0);
            check("the spindle comes back out of the dream", countItem(ModItems.DREAM_SPINDLE) == 1);
            check("the rift of the cow is still there: it still sleeps", !cowRift.isRemoved() && !cowRift.isFading());
            firstThread = cowRift.getThread().length == 0 ? null : BlockPos.fromLong(cowRift.getThread()[0]);
            cow.discard();
            sick.discard();
            // the bed of sleep wood
            bedHead = DevSelfTest.home.add(4, 0, -6);
            ow.setBlockState(bedHead.down(), Blocks.STONE.getDefaultState());
            ow.setBlockState(bedHead.south().down(), Blocks.STONE.getDefaultState());
            ow.setBlockState(bedHead.south(), ModBlocks.SLEEP_BED.getDefaultState().with(net.minecraft.block.BedBlock.FACING, net.minecraft.util.math.Direction.NORTH)
                .with(net.minecraft.block.BedBlock.PART, net.minecraft.block.enums.BedPart.FOOT), 18);
            ow.setBlockState(bedHead, ModBlocks.SLEEP_BED.getDefaultState().with(net.minecraft.block.BedBlock.FACING, net.minecraft.util.math.Direction.NORTH)
                .with(net.minecraft.block.BedBlock.PART, net.minecraft.block.enums.BedPart.HEAD), 18);
            p.sleep(bedHead);
            SleepManager.fallAsleep(p, true);
        });
        after(10, () -> {
            if (bedHead == null) {
                return;
            }
            com.windykindy49.dreamrift.entity.SleepingBodyEntity body = SleepManager.body(p.getUuid());
            check("the bed of sleep wood is a bed, and stands as it was put", ow.getBlockState(bedHead).isOf(ModBlocks.SLEEP_BED) && ow.getBlockState(bedHead.south()).isOf(ModBlocks.SLEEP_BED)
                && ow.getBlockEntity(bedHead) == null && ow.getBlockState(bedHead).isIn(net.minecraft.registry.tag.BlockTags.BEDS));
            check("sleep in it is deep: a bell does not break it", SleepManager.isDreaming(p) && d().deep && d().viaBed && body != null && !com.windykindy49.dreamrift.core.Slumber.rouse(body)
                && SleepManager.isDreaming(p));
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
            ow.setBlockState(bedHead, Blocks.AIR.getDefaultState(), 18);
            ow.setBlockState(bedHead.south(), Blocks.AIR.getDefaultState(), 18);
            DevSelfTest.day();
        });
        after(150, () -> {
            if (cowRift == null) {
                return;
            }
            check("a sleeper that is gone leaves no rift and no thread", cowRift.isRemoved() && (firstThread == null || plane.getBlockState(firstThread).isAir()));
        });
    }
}
