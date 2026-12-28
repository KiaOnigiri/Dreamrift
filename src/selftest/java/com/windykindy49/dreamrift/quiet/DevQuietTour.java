package com.windykindy49.dreamrift.quiet;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.quiet.block.ChairBlock;
import com.windykindy49.dreamrift.quiet.entity.SeatEntity;
import com.windykindy49.dreamrift.quiet.entity.WatchmanEntity;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CropBlock;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.village.VillagerProfession;

/** Nights of the quiet hour for the tours: somebody or something that is watched over, two chairs, and one or two real games. Never shipped. */
public final class DevQuietTour {
    public static final int CHILD = 0, SMITH = 1, COCK = 2, EGG = 3, GARDEN = 4;
    /** Nobody wakes of anything while there is still something to be seen. */
    public static boolean steady;
    private static boolean beaten;
    private static BlockPos b = BlockPos.ORIGIN;
    private static final BlockPos[] CHAIRS = new BlockPos[2];

    private DevQuietTour() {
    }

    private static void say(ServerPlayerEntity p, String what) {
        Dreamrift.LOG.info("AFAR TOUR quiet, " + p.getEntityName() + ": " + what);
    }

    private static int who(ServerPlayerEntity p) {
        return p.getEntityName().equals("One") ? 0 : 1;
    }

    /** A place by itself in the air, with whoever is to be watched over, and night. */
    public static void lays(ServerPlayerEntity one, int kind, BlockPos at) {
        ServerWorld w = one.getServer().getOverworld();
        b = at;
        steady = true;
        w.setTimeOfDay(w.getTimeOfDay() / 24000L * 24000L + (kind == GARDEN ? 24000L : 0L) + 15200L);
        DevHouses.land(w, b, 24);
        BlockState chair = QuietThings.CHAIR.getDefaultState();
        if (kind == GARDEN) {
            for (int x = -3; x <= 3; x++) {
                for (int z = -2; z <= 2; z++) {
                    w.setBlockState(b.add(x, -1, z), z == 0 ? Blocks.WATER.getDefaultState() : Blocks.FARMLAND.getDefaultState().with(FarmlandBlock.MOISTURE, 7), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                    if (z != 0) {
                        BlockState s = (z == -2 ? Blocks.WHEAT : z == -1 ? Blocks.CARROTS : z == 1 ? Blocks.POTATOES : Blocks.BEETROOTS).getDefaultState();
                        w.setBlockState(b.add(x, 0, z), s.getBlock() instanceof CropBlock c ? c.withAge(c.getMaxAge() / 2) : s, Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                    }
                }
            }
            CHAIRS[0] = b.add(-1, 0, -4);
            CHAIRS[1] = b.add(1, 0, -4);
            w.setBlockState(CHAIRS[0], chair.with(ChairBlock.FACING, Direction.SOUTH));
            w.setBlockState(CHAIRS[1], chair.with(ChairBlock.FACING, Direction.SOUTH));
        } else {
            DevHouses.room(w, b, true);
            w.setBlockState(b.add(3, 1, 3), Blocks.WALL_TORCH.getDefaultState().with(net.minecraft.block.WallTorchBlock.FACING, Direction.WEST));
            BlockPos head = b.add(0, 0, -2);
            CHAIRS[0] = head.east(2);
            CHAIRS[1] = head.west(2);
            if (kind == EGG) {
                w.setBlockState(head, QuietThings.EGG.getDefaultState());
                w.setBlockState(CHAIRS[0], chair.with(ChairBlock.FACING, Direction.WEST));
            } else {
                DevHouses.bed(w, head);
                DevHouses.sleeper(w, head, kind == CHILD, kind == CHILD ? VillagerProfession.NONE : VillagerProfession.TOOLSMITH);
            }
            w.setBlockState(CHAIRS[1], chair.with(ChairBlock.FACING, Direction.EAST));
        }
        for (BlockPos c : CHAIRS) {
            if (w.getBlockEntity(c) instanceof ChairBlock.Kept k) {
                k.owner = one.getUuid();
            }
        }
    }

    /** Somebody who has done what opens this chapter, before their chair. */
    public static void goes(ServerPlayerEntity p) {
        Dreamer d = DreamerState.of(p);
        d.awakened = true;
        d.rank = Math.max(d.rank, Dreamer.RANK_SLEEPER);
        Quiet.data(d).putInt(Quiet.CRADLES, 3);
        p.setInvulnerable(true);
        p.stopRiding();
        Vec3d at = Vec3d.ofBottomCenter(b).add(who(p) == 0 ? 0.8 : -0.8, 0.0, b.getZ() > 0 && CHAIRS[0].getZ() == b.getZ() - 4 ? -6.0 : 1.5);
        p.teleport(p.getServer().getOverworld(), at.x, at.y, at.z, 180.0F, 10.0F);
    }

    public static void sits(ServerPlayerEntity p) {
        BlockPos c = CHAIRS[who(p)];
        ServerWorld w = p.getServer().getOverworld();
        // (the game on the other side clicks about, and may have sat down by itself, or be crouching)
        say(p, "before the chair: rides " + p.getVehicle() + ", crouches " + p.isSneaking() + ", free " + SeatEntity.free(w, c));
        p.stopRiding();
        p.setSneaking(false);
        say(p, "sits down: " + (w.getBlockState(c).contains(ChairBlock.FACING) && SeatEntity.sit(p, c, w.getBlockState(c).get(ChairBlock.FACING).asRotation())));
    }

    public static boolean there(ServerPlayerEntity p) {
        return QuietWorld.is(p.getWorld());
    }

    /** What one has with one is set down as a player does it, before the clock strikes ten. */
    public static void guards(ServerPlayerEntity p) {
        Duty duty = Duty.of(p.getUuid());
        if (duty == null) {
            say(p, "is at no watch");
            return;
        }
        int n = 0;
        for (Item what : new Item[]{QuietThings.THROWER_ITEM, QuietThings.SINGER_ITEM, net.minecraft.item.Items.RED_CARPET, net.minecraft.item.Items.LANTERN}) {
            BlockPos at = null;
            for (int x = -6; x <= 6 && at == null; x += 2) {
                BlockPos q = duty.island.here.add(x, 0, 9 + n);
                for (int y = 4; y > -5 && at == null; y--) {
                    if (duty.world.getBlockState(q.up(y)).isAir() && duty.world.getBlockState(q.up(y - 1)).isOpaqueFullCube(duty.world, q.up(y - 1))) {
                        at = q.up(y);
                    }
                }
            }
            if (at == null) {
                continue;
            }
            p.networkHandler.requestTeleport(at.getX() + 0.5, at.getY(), at.getZ() + 2.5, 180.0F, 40.0F);
            ItemStack had = p.getMainHandStack().copy();
            p.setStackInHand(Hand.MAIN_HAND, new ItemStack(what));
            p.interactionManager.interactBlock(p, duty.world, p.getMainHandStack(), Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofBottomCenter(at), Direction.UP, at.down(), false));
            say(p, what + " stands: " + !duty.world.getBlockState(at).isAir());
            p.setStackInHand(Hand.MAIN_HAND, had);
            n++;
        }
    }

    /** The clock is put forward, to so many minutes after ten. */
    public static void late(ServerPlayerEntity p, int minutes) {
        Duty duty = Duty.of(p.getUuid());
        if (duty == null) {
            say(p, "is at no watch");
            return;
        }
        duty.ticks = Math.max(duty.ticks, duty.ten + Math.round(minutes / 60.0F * (Duty.HOUR + Duty.LULL)));
        QuietNet.clock(p, duty);
        say(p, "it is " + minutes + " after ten, " + duty.foes.size() + " have come");
    }

    public static void tick(ServerPlayerEntity one) {
        Duty duty = steady && there(one) ? Duty.of(one.getUuid()) : null;
        if (duty != null && duty.ward instanceof Sleeper s) {
            s.depth = Math.max(45.0F, s.depth);
        }
        // (he can be hurt only while he is down, or lies)
        if (beaten && duty != null && duty.cock != null && duty.cock.damage(one.getDamageSources().playerAttack(one), 2000.0F)) {
            beaten = false;
            say(one, "he lies: " + !duty.cock.isAlive());
        }
    }

    public static void cock(ServerPlayerEntity one) {
        Duty duty = Duty.of(one.getUuid());
        if (duty != null && duty.cock == null) {
            Daybreak.comes(duty);
        }
    }

    public static void beats(ServerPlayerEntity one) {
        beaten = true;
    }

    /** Whoever sleeps opens their eyes. */
    public static void wakes(ServerPlayerEntity one) {
        Duty duty = Duty.of(one.getUuid());
        steady = false;
        if (duty != null && duty.ward instanceof Sleeper s) {
            s.depth = 0.0F;
        }
    }

    /** It is six, and nobody has come for it. */
    public static void ends(ServerPlayerEntity one) {
        Duty duty = Duty.of(one.getUuid());
        if (duty != null) {
            duty.end(true);
        }
    }

    public static void comes(ServerPlayerEntity one, boolean garden) {
        Duty duty = Duty.of(one.getUuid());
        if (duty == null) {
            say(one, "is at no watch");
            return;
        }
        Vec3d o = Vec3d.ofBottomCenter(duty.island.here);
        for (Hours.Who w : garden ? new Hours.Who[]{Hours.Who.MOTH, Hours.Who.MOTH, Hours.Who.SNAIL} : new Hours.Who[]{Hours.Who.CHILL, Hours.Who.SHADOW}) {
            duty.send(w, new Duty.Gate(0, o.add(one.getRandom().nextInt(7) - 3, 0.0, 10.0)), 0);
        }
    }

    /** What is told of the morning after, and the man with the cart, if he has come. */
    public static void morning(ServerPlayerEntity one) {
        ServerWorld w = one.getServer().getOverworld();
        // (the hours of this night have been put forward, so that nobody has stood it: he is sent for)
        Payday.comes(w, CHAIRS[0]);
        WatchmanEntity man = w.getEntitiesByClass(WatchmanEntity.class, new net.minecraft.util.math.Box(b).expand(40.0), e -> true).stream().findFirst().orElse(null);
        say(one, "the man with the cart: " + (man == null ? "nowhere" : man.getBlockPos().toShortString()) + ", sits " + one.hasVehicle());
        if (man != null) {
            one.stopRiding();
            one.networkHandler.requestTeleport(man.getX(), man.getY(), man.getZ() + 1.8, 180.0F, 0.0F);
            say(one, "he sells: " + man.interact(one, Hand.MAIN_HAND));
        }
    }
}
