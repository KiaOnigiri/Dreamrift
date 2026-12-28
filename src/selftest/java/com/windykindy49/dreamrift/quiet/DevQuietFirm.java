package com.windykindy49.dreamrift.quiet;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.until;
import static com.windykindy49.dreamrift.quiet.DevQuiet.in;
import static com.windykindy49.dreamrift.quiet.DevQuiet.note;
import static com.windykindy49.dreamrift.quiet.DevQuiet.ow;

import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.quiet.entity.SeatEntity;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CandleBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.LanternBlock;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.village.VillagerProfession;
import net.minecraft.world.World;
import net.minecraft.world.GameMode;

/**
 * q9: nobody is the better for having built. How long they take to a bed on a meadow, and to one in a box of obsidian, at the bottom of a lake, on a pillar, in a tunnel, in a wood. What can be set on the island, when, and by whom, and that nothing
 * else gives way there, whatever is tried. What does those who come any harm, and what does not. And that nobody has two nights in one, and nothing twice.
 */
final class DevQuietFirm {
    private static final String MEADOW = "a bed on a meadow";
    static BlockPos b, chair;
    static ServerPlayerEntity p;
    static VillagerEntity man;
    static Duty duty;
    static MobEntity foe;
    static float was;
    static int count, tick;
    static String had;

    private DevQuietFirm() {
    }

    static void script(MinecraftServer server) {
        ways();
        lock(server);
        harm();
        walls();
        twice();
        after(1, () -> note("the island is as firm as it was"));
    }

    // ------------------------------------------------------------------------------------------------ how long they take

    private static void fill(BlockPos a, BlockPos z, BlockState s) {
        for (BlockPos q : BlockPos.iterate(a, z)) {
            DevHouses.set(ow, q, s);
        }
    }

    private static void ways() {
        after(1, () -> {
            Duty.waits = Duty.probes = true;
            DevSelfTest.night();
            DevQuietWays.TOOK.clear();
        });
        DevQuietWays.house(MEADOW, new BlockPos(900, 150, 2600), false, at -> DevHouses.land(ow, at, 33), 0);
        DevQuietWays.house("a bed in a box of obsidian three thick", new BlockPos(1100, 150, 2600), false, at -> {
            DevHouses.land(ow, at, 33);
            fill(at.add(-7, -3, -7), at.add(7, 7, 7), Blocks.OBSIDIAN.getDefaultState());
            fill(at.add(-4, 0, -4), at.add(4, 4, 4), Blocks.AIR.getDefaultState());
        }, 0);
        DevQuietWays.house("a bed at the bottom of a lake", new BlockPos(1300, 150, 2600), false, at -> {
            DevHouses.land(ow, at, 34);
            for (BlockPos q : BlockPos.iterate(at.add(-34, 0, -34), at.add(34, 13, 34))) {
                int x = q.getX() - at.getX(), z = q.getZ() - at.getZ(), r = x * x + z * z;
                if (r <= 34 * 34) {
                    DevHouses.set(ow, q, (r > 32 * 32 ? Blocks.STONE : Blocks.WATER).getDefaultState());
                }
            }
        }, 0);
        DevQuietWays.house("a bed on a pillar forty high", new BlockPos(1500, 150, 2600), false, at -> {
            DevHouses.land(ow, at.down(40), 33);
            fill(at.add(-1, -40, -2), at.add(-1, -2, -2), Blocks.COBBLESTONE.getDefaultState());
            fill(at.add(-2, -1, -3), at.add(1, -1, -1), Blocks.COBBLESTONE.getDefaultState());
        }, 0);
        DevQuietWays.house("a bed in a tunnel", new BlockPos(1700, 60, 2600), false, at -> {
            fill(at.add(-32, -8, -32), at.add(32, 40, 32), Blocks.STONE.getDefaultState());
            fill(at.add(-32, 0, -3), at.add(32, 2, -1), Blocks.AIR.getDefaultState());
        }, 0);
        DevQuietWays.house("a bed in a wood", new BlockPos(1900, 150, 2600), false, at -> {
            DevHouses.land(ow, at, 33);
            for (int x = -30; x <= 30; x += 4) {
                for (int z = -30; z <= 30; z += 4) {
                    if (x * x + z * z < 30 * 30 && Math.abs(x) + Math.abs(z) > 5) {
                        fill(at.add(x - 2, 3, z - 2), at.add(x + 2, 5, z + 2), Blocks.OAK_LEAVES.getDefaultState());
                        fill(at.add(x, 0, z), at.add(x, 5, z), Blocks.OAK_LOG.getDefaultState());
                    }
                }
            }
        }, 0);
        after(1, () -> {
            Duty.waits = Duty.probes = false;
            double[] open = DevQuietWays.TOOK.get(MEADOW);
            DevQuietWays.TOOK.forEach((where, t) -> check(String.format(java.util.Locale.ROOT, "%s is no better off than one on a meadow: %.1f ticks a block, there %.1f", where, t[1], open[1]), t[1] <= open[1] * 1.5));
        });
    }

    // ------------------------------------------------------------------------------------------------ what gives way, and what does not

    private static BlockPos isl(int x, int y, int z) {
        return duty.island.dreamt(b.add(x, y, z));
    }

    private static BlockState at(BlockPos q) {
        return duty.world.getBlockState(q);
    }

    /** They go there, take that in their hand, and click on the upper side of this. */
    private static boolean sets(ItemStack what, BlockPos on, Direction side) {
        p.teleport(duty.world, on.getX() + 0.5 + (side.getAxis().isVertical() ? 2.0 : side.getOffsetX() * 2.0), on.getY() + 1.0, on.getZ() + 0.5 + side.getOffsetZ() * 2.0, 0.0F, 0.0F);
        p.setSneaking(true);
        p.setStackInHand(Hand.MAIN_HAND, what);
        boolean done = p.interactionManager.interactBlock(p, duty.world, p.getMainHandStack(), Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(on).add(Vec3d.of(side.getVector()).multiply(0.5)), side, on, false)).isAccepted();
        p.setSneaking(false);
        return done;
    }

    private static boolean takes(BlockPos q) {
        p.teleport(duty.world, q.getX() + 1.5, q.getY(), q.getZ() + 0.5, 0.0F, 0.0F);
        BlockState s = at(q);
        // (as fast as it gives way to their hand, and no sooner)
        if (s.calcBlockBreakingDelta(p, duty.world, q) >= 1.0F) {
            p.interactionManager.tryBreakBlock(q);
        }
        return at(q) != s;
    }

    private static int have(Item i) {
        return p.getInventory().count(i);
    }

    private static void lock(MinecraftServer server) {
        after(1, () -> {
            net.minecraft.world.GameRules.BooleanRule goes = ow.getGameRules().get(net.minecraft.world.GameRules.DO_DAYLIGHT_CYCLE);
            boolean went = goes.get();
            goes.set(false, server);
            check("where the sun stands still there is another night by and by", Tonight.night(ow) == Math.floorDiv(ow.getTime() - 6000L, 24000L));
            goes.set(went, server);
            Firm.open = false;
            DevSelfTest.night();
            b = new BlockPos(2100, 150, 2600);
            DevHouses.hold(ow, b, true);
            DevHouses.land(ow, b, 33);
            DevHouses.room(ow, b, true);
            chair = DevHouses.bed(ow, b.add(-1, 0, -2));
            ow.setBlockState(b.add(3, 0, 3), Blocks.TORCH.getDefaultState());
            ow.setBlockState(b.add(2, 0, 3), Blocks.WHITE_CARPET.getDefaultState());
            ow.setBlockState(b.add(3, 0, 0), Blocks.CANDLE.getDefaultState().with(CandleBlock.LIT, true));
            ow.setBlockState(b.add(0, 3, 0), Blocks.LANTERN.getDefaultState().with(LanternBlock.HANGING, true));
            ow.setBlockState(b.add(8, 0, 8), Blocks.FERN.getDefaultState());
            ow.setBlockState(b.add(9, 0, 8), Blocks.SAND.getDefaultState());
            ow.setBlockState(b.add(10, 0, 8), Blocks.TNT.getDefaultState());
            // (water behind glass)
            for (Direction d : Direction.Type.HORIZONTAL) {
                ow.setBlockState(b.add(-8, 0, -8).offset(d), Blocks.GLASS.getDefaultState());
            }
            ow.setBlockState(b.add(-8, 0, -8), Blocks.WATER.getDefaultState());
            ow.setBlockState(b.add(-10, 0, 8), Blocks.RESPAWN_ANCHOR.getDefaultState().with(net.minecraft.block.RespawnAnchorBlock.CHARGES, 2));
            ow.setBlockState(b.add(-8, 0, 8), Blocks.PISTON.getDefaultState().with(net.minecraft.block.PistonBlock.FACING, Direction.UP));
            man = DevHouses.sleeper(ow, b.add(-1, 0, -2), false, VillagerProfession.FARMER);
            p = DevQuiet.guest(server, "Mason", b);
            Quiet.data(DreamerState.of(p)).putInt(Quiet.CRADLES, 1);
            p.getInventory().setStack(9, new ItemStack(Items.OAK_PLANKS, 64));
            p.getInventory().setStack(10, new ItemStack(Items.RED_CARPET, 16));
            p.getInventory().setStack(11, new ItemStack(QuietThings.THROWER_ITEM));
            p.getInventory().setStack(12, new ItemStack(QuietThings.SINGER_ITEM));
            p.getInventory().setStack(13, new ItemStack(Items.TORCH, 16));
            had = DevQuiet.pockets(p);
        });
        after(4, () -> {
            Tonight.forgets(ow);
            SeatEntity.sit(p, chair, 90.0F);
        });
        until("one nods off", 3000, () -> in(p));
        after(3, () -> {
            duty = Duty.of(p.getUuid());
            p.stopRiding();
            check("before the clock strikes there is time: " + (duty.bell() - duty.ticks) + " ticks", duty.time() == Firm.ALL && duty.bell() - duty.ticks > Duty.EVENING - 60 && duty.hour() == -1);
            // ---- the place stays as it is
            check("a wall does not give way to a hand", !takes(isl(4, 1, 1)) && !takes(isl(6, -1, 6)) && !takes(isl(9, 0, 8)));
            p.interactionManager.changeGameMode(GameMode.CREATIVE);
            p.interactionManager.tryBreakBlock(isl(4, 1, 1));
            check("nor to whoever can do everything elsewhere", at(isl(4, 1, 1)).isOf(Blocks.OAK_PLANKS));
            sets(new ItemStack(Items.OAK_PLANKS, 5), isl(6, -1, 6), Direction.UP);
            check("neither do they build there", at(isl(6, 0, 6)).isAir());
            p.interactionManager.changeGameMode(GameMode.SURVIVAL);
            ItemStack planks = new ItemStack(Items.OAK_PLANKS, 5);
            sets(planks, isl(6, -1, 6), Direction.UP);
            check("nothing is built, and nothing is used up", at(isl(6, 0, 6)).isAir() && p.getMainHandStack().getCount() == 5);
            p.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.WATER_BUCKET));
            p.teleport(duty.world, isl(6, 0, 6).getX() + 0.5, isl(6, 0, 6).getY(), isl(6, 0, 6).getZ() + 0.5, 0.0F, 90.0F);
            p.interactionManager.interactItem(p, duty.world, p.getMainHandStack(), Hand.MAIN_HAND);
            check("no water is poured out", at(isl(6, 0, 6)).isAir());
            sets(new ItemStack(Items.FLINT_AND_STEEL), isl(6, -1, 6), Direction.UP);
            sets(new ItemStack(Items.FLINT_AND_STEEL), isl(10, 0, 8), Direction.UP);
            p.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            p.teleport(duty.world, isl(-12, 0, 8).getX() + 0.5, isl(-10, 0, 8).getY(), isl(-10, 0, 8).getZ() + 0.5, -90.0F, 30.0F);
            float whole = p.getHealth();
            p.interactionManager.interactBlock(p, duty.world, ItemStack.EMPTY, Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(isl(-10, 0, 8)), Direction.WEST, isl(-10, 0, 8), false));
            check("nor does an anchor", at(isl(-10, 0, 8)).isOf(Blocks.RESPAWN_ANCHOR) && p.getHealth() == whole && in(p));
            // (what does something for good, or leads elsewhere, may still lie in a chest there, or in a bag one has with one)
            p.setStackInHand(Hand.MAIN_HAND, new ItemStack(QuietThings.TROPHY));
            p.interactionManager.interactItem(p, duty.world, p.getMainHandStack(), Hand.MAIN_HAND);
            check("what would be done for good is not done there", p.getMainHandStack().getCount() == 1 && !DreamerState.of(p).known.contains("trophy.dreamrift:first_cockerel"));
            check("what one can set down there does what it does, and so does whatever one has come with", Pockets.works(new ItemStack(QuietThings.UNFADING_ITEM)) && Pockets.works(new ItemStack(QuietThings.PILLOW))
                && Pockets.works(new ItemStack(Items.BOW)) && Pockets.works(ItemStack.EMPTY) && !Pockets.works(new ItemStack(Items.ENDER_CHEST)));
            check("no fire is laid, and nothing goes off", at(isl(6, 0, 6)).isAir() && at(isl(10, 0, 8)).isOf(Blocks.TNT) && duty.world.getEntitiesByClass(TntEntity.class, new Box(isl(0, 0, 0)).expand(30.0), e -> true).isEmpty());
        });
        // ---- what one has brought along
        after(1, () -> {
            p.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            int light = have(QuietThings.MOONLIGHT);
            check("a carpet is laid", sets(new ItemStack(Items.RED_CARPET, 3), isl(6, -1, 6), Direction.UP) && at(isl(6, 0, 6)).isOf(Blocks.RED_CARPET) && p.getMainHandStack().getCount() == 2);
            int had = have(Items.RED_CARPET);
            check("and taken up again, into one's pocket", takes(isl(6, 0, 6)) && have(Items.RED_CARPET) == had + 1 && duty.world.getEntitiesByClass(net.minecraft.entity.ItemEntity.class, new Box(isl(6, 0, 6)).expand(4.0), e -> true).isEmpty());
            int torches = have(Items.TORCH);
            check("the lamps of the house too can be taken elsewhere", takes(isl(3, 0, 3)) && have(Items.TORCH) == torches + 1 && takes(isl(2, 0, 3)));
            check("in the grass", sets(new ItemStack(Items.TORCH, 2), isl(8, -1, 8), Direction.UP) && at(isl(8, 0, 8)).isOf(Blocks.TORCH));
            check("one takes it up", takes(isl(8, 0, 8)));
            check("the price of a guard is known", light == have(QuietThings.MOONLIGHT) && light >= Guards.PRICE);
            sets(new ItemStack(QuietThings.THROWER_ITEM), isl(6, -1, 0), Direction.UP);
            check("a guard is set", at(isl(6, 0, 0)).isOf(QuietThings.THROWER));
            count = light;
        });
        after(2, () -> {
            check("and where the torch was there is grass again", at(isl(8, 0, 8)) == ow.getBlockState(b.add(8, 0, 8)) && !at(isl(8, 0, 8)).isAir());
            check("the guard has been paid for", have(QuietThings.MOONLIGHT) == count - Guards.PRICE);
            check("it is taken up with the light that was in it", takes(isl(6, 0, 0)) && have(QuietThings.MOONLIGHT) == count && have(QuietThings.THROWER_ITEM) == 2);
            sets(new ItemStack(QuietThings.THROWER_ITEM), isl(6, -1, 0), Direction.UP);
        });
        // ---- everybody on their chairs, and it is ten
        after(3, () -> {
            tick = duty.ticks;
            check("one is on one's feet, and it is not ten yet", duty.ticks < duty.bell() - 30 && duty.phase == Duty.RUNS);
            p.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            p.teleport(duty.world, Vec3d.ofCenter(duty.island.dreamt(chair)).x, duty.island.dreamt(chair).getY() + 0.6, Vec3d.ofCenter(duty.island.dreamt(chair)).z, 90.0F, 0.0F);
            SeatEntity.sit(p, duty.island.dreamt(chair), 90.0F);
        });
        until("everybody sits, and the clock strikes", 60, () -> duty.ticks >= duty.bell());
        after(1, () -> {
            // (whoever sleeps there sleeps on, whatever is tried)
            Duty.probes = true;
            p.stopRiding();
            check("from now on nothing can be set, and nothing taken up", duty.time() == Firm.NOTHING);
            sets(new ItemStack(Items.RED_CARPET, 3), isl(6, -1, 6), Direction.UP);
            check("no carpet", at(isl(6, 0, 6)).isAir() && !takes(isl(3, 0, 0)));
            sets(new ItemStack(QuietThings.SINGER_ITEM), isl(6, -1, 2), Direction.UP);
            check("no guard", at(isl(6, 0, 2)).isAir() && !takes(isl(6, 0, 0)) && at(isl(6, 0, 0)).isOf(QuietThings.THROWER));
            // ---- but what is only turned turns
            p.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            BlockPos door = isl(0, 0, 4);
            boolean open = at(door).get(DoorBlock.OPEN);
            p.teleport(duty.world, door.getX() + 0.5, door.getY(), door.getZ() + 1.5, 180.0F, 0.0F);
            p.interactionManager.interactBlock(p, duty.world, ItemStack.EMPTY, Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(door), Direction.SOUTH, door, false));
            check("a door opens and shuts", at(door).isOf(Blocks.OAK_DOOR) && at(door).get(DoorBlock.OPEN) != open);
            check("a candle is blown out", com.windykindy49.dreamrift.quiet.block.SpentLightBlock.out(duty.world, isl(3, 0, 0)) && !at(isl(3, 0, 0)).get(CandleBlock.LIT));
            check("and a lantern", com.windykindy49.dreamrift.quiet.block.SpentLightBlock.out(duty.world, isl(0, 3, 0)) && at(isl(0, 3, 0)).isOf(QuietThings.SPENT));
            for (BlockPos lamp : new BlockPos[]{isl(3, 0, 0), isl(0, 3, 0)}) {
                p.interactionManager.interactBlock(p, duty.world, ItemStack.EMPTY, Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(lamp), Direction.UP, lamp, false));
            }
            check("one lights them again by hand", at(isl(3, 0, 0)).get(CandleBlock.LIT) && at(isl(0, 3, 0)).isOf(Blocks.LANTERN));
        });
        // ---- and nothing else that anybody could think of
        after(1, () -> {
            int[] before = shape();
            duty.world.createExplosion(p, isl(5, 0, 1).getX(), isl(5, 0, 1).getY() + 0.5, isl(5, 0, 1).getZ(), 5.0F, true, World.ExplosionSourceType.TNT);
            check("nothing is blown up", java.util.Arrays.equals(before, shape()));
            check("nothing falls, and nothing is primed", !duty.world.spawnEntity(new TntEntity(duty.world, isl(6, 1, 6).getX(), isl(6, 1, 6).getY(), isl(6, 1, 6).getZ(), p)));
            check("nobody brings a boat", !duty.world.spawnEntity(new BoatEntity(duty.world, isl(6, 1, 6).getX(), isl(6, 1, 6).getY(), isl(6, 1, 6).getZ())));
            check("nor beasts of their own", !duty.world.spawnEntity(EntityType.IRON_GOLEM.create(duty.world)) && !duty.world.spawnEntity(net.minecraft.entity.EntityType.WOLF.create(duty.world)));
            check("whatever sets a block there does not", !duty.world.setBlockState(isl(6, 0, 6), Blocks.STONE.getDefaultState()) && !duty.world.breakBlock(isl(4, 1, 1), true) && !duty.world.removeBlock(isl(4, 1, 1), false));
            // a piston is told to push, water to run
            duty.world.setBlockState(isl(-8, 1, 8), Blocks.REDSTONE_BLOCK.getDefaultState());
            duty.world.updateNeighbor(isl(-8, 0, 8), Blocks.REDSTONE_BLOCK, isl(-8, 1, 8));
            at(isl(-8, 0, 8)).onSyncedBlockEvent(duty.world, isl(-8, 0, 8), 0, Direction.UP.getId());
            Firm.own(() -> duty.world.setBlockState(isl(-7, 0, -8), Blocks.AIR.getDefaultState()));
            duty.world.scheduleFluidTick(isl(-8, 0, -8), net.minecraft.fluid.Fluids.WATER, 1);
            count = java.util.Arrays.hashCode(shape());
            // (that was loud; whoever sleeps there sleeps on)
            duty.ward.beset(-1000.0F);
        });
        until("a while", 45, () -> kept(++tick % 40 == 0));
        after(1, () -> check("no piston moves, no water runs, no sand comes down", java.util.Arrays.hashCode(shape()) == count && at(isl(-7, 0, -8)).isAir()));
        // ---- the quiet between two hours
        after(1, () -> {
            duty.ticks = duty.start(0) + Duty.HOUR + 20;
            duty.ward.beset(-1000.0F);
        });
        after(2, () -> {
            clear();
            check("in the quiet between two hours one has a hand free for the guards", duty.time() == Firm.GUARDS);
            check("one is taken up", takes(isl(6, 0, 0)));
            sets(new ItemStack(QuietThings.THROWER_ITEM), isl(6, -1, 0), Direction.UP);
            check("and set down", at(isl(6, 0, 0)).isOf(QuietThings.THROWER));
            sets(new ItemStack(Items.RED_CARPET, 3), isl(6, -1, 6), Direction.UP);
            check("but nothing else", at(isl(6, 0, 6)).isAir() && !takes(isl(3, 0, 0)));
        });
    }

    /** Of all that stands about the bed what it is made of. */
    private static int[] shape() {
        int[] all = new int[31 * 31 * 12];
        int n = 0;
        for (BlockPos q : BlockPos.iterate(isl(-15, -3, -15), isl(15, 8, 15))) {
            all[n++] = Block.getRawIdFromState(at(q));
        }
        return all;
    }

    private static void clear() {
        for (MobEntity e : List.copyOf(duty.foes.values())) {
            e.discard();
        }
        duty.foes.clear();
    }

    // ------------------------------------------------------------------------------------------------ what harms one of them, and what holds it

    private static void harm() {
        after(2, () -> {
            // (the night stands still meanwhile)
            Duty.probes = true;
            Firm.open = true;
            duty.ticks = duty.start(1) + 60;
            clear();
            // (nobody else is to have a hand in it)
            duty.world.setBlockState(isl(6, 0, 0), Blocks.AIR.getDefaultState());
            foe = duty.send(Hours.Who.SLEEPLESS, new Duty.Gate(0, Vec3d.ofBottomCenter(isl(10, 0, -6))), 0);
            foe.setAiDisabled(true);
        });
        after(3, () -> {
            var by = duty.world.getDamageSources();
            float was = foe.getHealth();
            boolean any = false;
            for (var s : new net.minecraft.entity.damage.DamageSource[]{by.lava(), by.inFire(), by.onFire(), by.hotFloor(), by.cactus(), by.sweetBerryBush(), by.drown(), by.inWall(), by.fall(), by.freeze(), by.lightningBolt(), by.cramming(),
                by.explosion(null, null), by.explosion(p, p), by.generic(), by.magic(), by.thorns(p), by.fallingBlock(new TntEntity(duty.world, foe.getX(), foe.getY(), foe.getZ(), p))}) {
                foe.timeUntilRegen = 0;
                boolean felt = foe.damage(s, 5.0F);
                if (felt && !s.isIn(DamageTypeTags.AVOIDS_GUARDIAN_THORNS) || felt && s.getAttacker() == null) {
                    note("it feels " + s.getName());
                    any = true;
                }
            }
            check("nothing burns it, stings it, drowns it or blows it up", !any);
            foe.setHealth(was);
            foe.timeUntilRegen = 0;
            check("a snowball does not make it look up", !foe.damage(by.thrown(p, p), 0.0F));
            check("no potion works on it", !foe.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 200, 3), p) && !foe.hasStatusEffect(StatusEffects.SLOWNESS));
            check("nobody takes it for a ride, nor on a lead", !foe.startRiding(new BoatEntity(duty.world, foe.getX(), foe.getY(), foe.getZ()), true) && !foe.canBeLeashedBy(p));
            check("nobody stands in its way", !foe.isPushable() && !foe.isPushedByFluids() && !foe.collidesWith(p));
            foe.timeUntilRegen = 0;
            check("a blow does", foe.damage(p.getDamageSources().playerAttack(p), 4.0F) && foe.getHealth() < was);
            clear();
            // ---- on its way: cobwebs, honey, soul sand, snow one sinks in, and a trench full of lava
            for (int x = 6; x <= 14; x++) {
                for (int z = -8; z <= -4; z++) {
                    duty.world.setBlockState(isl(x, -1, z), (x % 4 == 0 ? Blocks.SOUL_SAND : x % 4 == 1 ? Blocks.HONEY_BLOCK : x % 4 == 2 ? Blocks.BLUE_ICE : Blocks.LAVA).getDefaultState());
                    duty.world.setBlockState(isl(x, 0, z), (x % 3 == 0 ? Blocks.COBWEB : x % 3 == 1 ? Blocks.POWDER_SNOW : Blocks.SWEET_BERRY_BUSH).getDefaultState());
                }
            }
        });
        after(3, () -> {
            foe = duty.send(Hours.Who.SLEEPLESS, new Duty.Gate(0, Vec3d.ofBottomCenter(isl(15, 0, -6))), 0);
            tick = duty.ticks;
            was = foe.getHealth();
        });
        until("nor does whatever lies in its way hold it", 420, () -> kept(((NightComer)foe).there()));
        after(1, () -> {
            note("through all that it took " + (duty.ticks - tick) + " ticks, and has " + foe.getHealth() + " of " + was);
            check("and it is as whole as it was", foe.getHealth() == was);
            clear();
            // ---- no place by the bed is free
            BlockPos bed = duty.island.here;
            for (BlockPos q : BlockPos.iterate(bed.add(-1, 0, -1), bed.add(1, 1, 2))) {
                if (at(q).isAir()) {
                    duty.world.setBlockState(q, Blocks.IRON_BLOCK.getDefaultState());
                }
            }
        });
        after(4, () -> foe = duty.send(Hours.Who.SLEEPLESS, new Duty.Gate(0, Vec3d.ofBottomCenter(isl(2, 0, 3))), 0));
        until("where every place by the bed is taken it whispers from where there is one", 400, () -> kept(((NightComer)foe).there()));
        after(1, () -> {
            double far = Math.sqrt(foe.squaredDistanceTo(Vec3d.ofBottomCenter(duty.island.here)));
            check("no farther off than two blocks or so: " + far, far < 4.3 && !duty.world.getBlockState(foe.getBlockPos()).isOf(Blocks.IRON_BLOCK));
            clear();
            for (BlockPos q : BlockPos.iterate(duty.island.here.add(-1, 0, -1), duty.island.here.add(1, 1, 2))) {
                if (at(q).isOf(Blocks.IRON_BLOCK)) {
                    duty.world.setBlockState(q, Blocks.AIR.getDefaultState());
                }
            }
        });
    }

    private static boolean kept(boolean what) {
        duty.ward.beset(-5.0F);
        return what;
    }

    // ------------------------------------------------------------------------------------------------ and the guards see through walls as well

    private static void walls() {
        after(2, () -> {
            // a wall three thick, and one of them in the middle of it; on the other side a thrower, a box and a cat
            for (BlockPos q : BlockPos.iterate(isl(9, 0, -12), isl(15, 4, -10))) {
                duty.world.setBlockState(q, Blocks.STONE.getDefaultState());
            }
            duty.world.setBlockState(isl(6, 0, 0), Blocks.AIR.getDefaultState());
            duty.world.setBlockState(isl(12, 0, -5), QuietThings.THROWER.getDefaultState());
            foe = duty.send(Hours.Who.SLEEPLESS, new Duty.Gate(0, Vec3d.ofBottomCenter(isl(12, 0, -11))), 0);
            foe.setAiDisabled(true);
            foe.noClip = true;
            foe.setNoGravity(true);
            was = foe.getHealth();
        });
        until("a pillow finds whoever is in the middle of a wall", 300, () -> kept(foe.getHealth() < was || !foe.isAlive()));
        after(2, () -> {
            clear();
            duty.world.setBlockState(isl(12, 0, -5), Blocks.AIR.getDefaultState());
            duty.world.setBlockState(isl(12, 0, -8), QuietThings.CAT_POST.getDefaultState());
        });
        until("a cat is dreamt of", 200, () -> kept(!duty.world.getEntitiesByClass(com.windykindy49.dreamrift.quiet.guards.WatchCatEntity.class, new Box(isl(12, 0, -8)).expand(3.0), e -> true).isEmpty()));
        after(30, () -> {
            foe = duty.send(Hours.Who.MOSQUITO, new Duty.Gate(0, Vec3d.ofBottomCenter(isl(12, 1, -12))), 0);
            foe.setAiDisabled(true);
        });
        until("it goes for a mosquito behind a wall", 300, () -> kept(!foe.isAlive()));
        after(60, () -> {
            var cats = duty.world.getEntitiesByClass(com.windykindy49.dreamrift.quiet.guards.WatchCatEntity.class, new Box(isl(12, 0, -8)).expand(9.0), e -> true);
            check("and is back on its cushion", cats.size() == 1 && cats.get(0).squaredDistanceTo(Vec3d.ofBottomCenter(isl(12, 0, -8))) < 1.0);
            duty.world.setBlockState(isl(12, 0, -8), Blocks.AIR.getDefaultState());
            clear();
            Firm.open = false;
        });
    }

    // ------------------------------------------------------------------------------------------------ nobody has anything twice

    /** How many hours they have not been given yet; and how many lie about by the chair, which are taken away with this. */
    private static int owed() {
        int n = 0;
        for (net.minecraft.nbt.NbtElement e : Quiet.data(DreamerState.of(p)).getList("owed", net.minecraft.nbt.NbtElement.COMPOUND_TYPE)) {
            n += ItemStack.fromNbt((net.minecraft.nbt.NbtCompound)e).getCount();
        }
        return n;
    }

    private static int lies() {
        int n = 0;
        for (net.minecraft.entity.ItemEntity e : ow.getEntitiesByClass(net.minecraft.entity.ItemEntity.class, new Box(b).expand(9.0), e -> e.getStack().isOf(QuietGear.HOUR))) {
            n += e.getStack().getCount();
            e.discard();
        }
        return n;
    }

    private static void twice() {
        after(2, () -> {
            duty.ticks = duty.start(1) + Duty.HOUR + 20;
            clear();
            // (what of the guards they have on them goes; one stands on the island)
            p.getInventory().remove(s -> s.isOf(QuietThings.THROWER_ITEM) || s.isOf(QuietThings.SINGER_ITEM), 99, p.playerScreenHandler.getCraftingInput());
            p.getInventory().insertStack(new ItemStack(QuietThings.MOONLIGHT, 16));
            sets(new ItemStack(QuietThings.SINGER_ITEM), isl(6, -1, 2), Direction.UP);
        });
        after(3, () -> {
            check("a guard stands there", at(isl(6, 0, 2)).isOf(QuietThings.SINGER) && have(QuietThings.SINGER_ITEM) == 0);
            count = have(QuietThings.MOONLIGHT);
            p.addExperience(500);
            p.damage(p.getDamageSources().magic(), 1000.0F);
        });
        after(4, () -> {
            check("awake one has what one had, and nothing of the island", !in(p) && DevQuiet.pockets(p).equals(had) && p.experienceLevel == 0 && p.totalExperience == 0);
            check("struck down on one's feet one keeps the watch still", duty.keepers().contains(p));
        });
        until("one nods off again", 500, () -> in(p));
        after(2, () -> {
            check("it is the same night", Duty.of(p.getUuid()) == duty);
            check("and one has in one's pockets what one had there: no guard a second time, and no more light", have(QuietThings.THROWER_ITEM) == 0 && have(QuietThings.SINGER_ITEM) == 0 && have(QuietThings.MOONLIGHT) == count && have(QuietThings.PILLOW) == 1);
            Duty.probes = false;
            duty.watcher(p.getUuid()).stood += 700;
            tick = duty.watcher(p.getUuid()).stood;
            duty.rises(p);
            duty.rises(p);
        });
        after(4, () -> {
            check("one has got up", !in(p) && DevQuiet.pockets(p).equals(had) && duty.watcher(p.getUuid()) == null);
            p.stopRiding();
        });
        after(2, () -> SeatEntity.sit(p, chair, 90.0F));
        until("whoever comes back finds the same night going on", 400, () -> in(p));
        after(2, () -> {
            check("with nothing more than before", Duty.of(p.getUuid()) == duty && have(QuietThings.SINGER_ITEM) == 0 && have(QuietThings.MOONLIGHT) == count);
            check("and nothing less: what they had stood of it they have stood", duty.watcher(p.getUuid()).stood >= tick);
            duty.ward.beset(1000.0F);
        });
        until("it is lost", 200, () -> !in(p) && Duty.all().isEmpty());
        after(3, () -> {
            p.stopRiding();
            man.sleep(b.add(-1, 0, -2));
        });
        after(3, () -> SeatEntity.sit(p, chair, 90.0F));
        after(Duty.NODS + 120, () -> {
            check("whoever has been watched over tonight has no second night tonight", !in(p) && Duty.all().isEmpty() && p.getVehicle() instanceof SeatEntity s && s.spent);
            p.stopRiding();
            // (and their pockets are as full as they can be)
            for (int i = 0; i < 36; i++) {
                if (p.getInventory().getStack(i).isEmpty()) {
                    p.getInventory().setStack(i, new ItemStack(Items.COBBLESTONE, 64));
                }
            }
            had = DevQuiet.pockets(p);
            ow.setTimeOfDay(ow.getTimeOfDay() + 24000L);
            man.sleep(b.add(-1, 0, -2));
        });
        after(3, () -> SeatEntity.sit(p, chair, 90.0F));
        until("but the next evening they have", 700, () -> in(p));
        after(3, () -> {
            duty = Duty.of(p.getUuid());
            check("with full pockets, too, one has the pillow in one's hands, and a little light, and both guards", p.getMainHandStack().isOf(QuietThings.PILLOW) && have(QuietThings.MOONLIGHT) == Duty.LIGHT
                && have(QuietThings.THROWER_ITEM) == 1 && have(QuietThings.SINGER_ITEM) == 1);
            // ---- the night is as good as over, and they are struck down
            duty.ticks = duty.start(3) + 5;
            duty.watcher(p.getUuid()).stood = duty.ticks;
            Quiet.owes(p, new ItemStack(QuietGear.HOUR, 2));
            p.damage(p.getDamageSources().magic(), 1000.0F);
        });
        // (they sit on the chair over there as yet: that they are torn off it is no getting up)
        until("they are on their chair", 5, () -> !in(p));
        after(1, () -> {
            check("and of those who keep this watch still", duty.phase == Duty.RUNS && duty.inside().isEmpty() && duty.keepers().contains(p) && duty.stood(p));
            duty.dawns();
        });
        until("morning comes without them", 200, () -> Duty.all().isEmpty());
        after(2, () -> {
            check("but they have stood it", DreamerState.of(p).count(Quiet.WATCHES) == 1 && Restless.well(man));
            var came = ow.getEntitiesByClass(com.windykindy49.dreamrift.quiet.entity.WatchmanEntity.class, new Box(b).expand(40.0), e -> true);
            check("and the Night Watchman comes to them", came.size() == 1);
            came.forEach(net.minecraft.entity.Entity::discard);
        });
        after(3, () -> {
            check("what is due to one whose pockets are full lies at their feet", lies() == 2 && owed() == 0);
            check("nothing is left of any of it", Duty.all().isEmpty() && DevQuiet.pockets(p).equals(had));
            p.stopRiding();
            man.discard();
            DevHouses.hold(ow, b, false);
            Firm.open = true;
        });
    }
}
