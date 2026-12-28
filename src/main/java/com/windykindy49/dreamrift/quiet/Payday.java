package com.windykindy49.dreamrift.quiet;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.guard.Fitted;
import com.windykindy49.dreamrift.quiet.entity.WatchmanEntity;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.SlabBlock;
import net.minecraft.entity.SpawnReason;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOfferList;
import net.minecraft.world.RaycastContext;

/** Nobody keeps a watch for nothing. For every hour one has watched through one is paid a silver one, and twice as much for a night in which they never once opened an eye; and in the morning there is somebody to spend them with. */
public final class Payday {
    /** What part of an hour one has to have been there for it to be paid. */
    public static double PAID = 0.6;
    /** Down to how light a sleep it is still a quiet night, of 1. */
    public static double CALM = 0.30;

    private static final Item[] CARPETS = {Items.WHITE_CARPET, Items.LIGHT_GRAY_CARPET, Items.BLUE_CARPET, Items.PURPLE_CARPET, Items.RED_CARPET, Items.GREEN_CARPET, Items.BROWN_CARPET, Items.YELLOW_CARPET};

    private Payday() {
    }

    /** One thing on his cart: how many hours he wants for it, how often he has it, and from how many watches on he shows it to one. Of the carpets he has one colour at a time. */
    public record Good(int hours, List<ItemStack> what, int times, int watches) {
    }

    /** All he ever has on his cart. */
    public static List<Good> goods() {
        List<Good> all = new ArrayList<>();
        List<ItemStack> carpets = new ArrayList<>();
        for (Item c : CARPETS) {
            carpets.add(new ItemStack(c, 12));
        }
        all.add(new Good(1, carpets, 6, 0));
        all.add(good(1, new ItemStack(ModItems.DREAM_THREAD, 2), 6, 0));
        all.add(good(3, new ItemStack(QuietThings.NIGHT_LIGHT), 4, 0));
        all.add(good(4, new ItemStack(ModItems.NIGHT_VIAL), 3, 0));
        all.add(good(5, new ItemStack(QuietGear.FELT), 3, 0));
        if (Fitted.known(QuietGear.LENS)) {
            all.add(good(8, new ItemStack(QuietGear.LENS), 2, 0));
        }
        all.add(good(3, new ItemStack(QuietGear.FEED, 4), 4, 0));
        all.add(good(9, new ItemStack(QuietGear.PLAN_THROWER), 1, 0));
        all.add(good(13, new ItemStack(QuietGear.PLAN_BOX), 1, 2));
        all.add(good(10, new ItemStack(QuietGear.CAP), 1, 3));
        all.add(good(12, new ItemStack(QuietGear.PLUGS), 1, 5));
        all.add(good(18, new ItemStack(QuietGear.MASK), 1, 7));
        return all;
    }

    private static Good good(int hours, ItemStack what, int times, int watches) {
        return new Good(hours, List.of(what), times, watches);
    }

    /** What five minutes more are worth, for the so-many-eth time: an hour more of silver every time, and something besides now and then. */
    static List<ItemStack> more(int time, Ward ward) {
        List<ItemStack> all = new ArrayList<>();
        all.add(new ItemStack(QuietGear.HOUR, Math.min(12, time + 1)));
        switch (time) {
            case 2 -> all.add(new ItemStack(ModItems.DREAM_THREAD, 3));
            case 3 -> all.add(new ItemStack(ModItems.NIGHT_VIAL));
            case 4 -> all.add(new ItemStack(QuietGear.FEED, 4));
            case 5 -> all.add(new ItemStack(QuietThings.UNFADING_ITEM));
            case 6 -> all.add(new ItemStack(QuietThings.EGG_ITEM));
            default -> {
                if (time > 6) {
                    all.add(new ItemStack(time % 2 == 0 ? ModItems.NIGHT_VIAL : ModItems.DREAM_THREAD, time % 2 == 0 ? 2 : 6));
                }
            }
        }
        return all;
    }

    /** What he has on his cart for this one: more of it, the longer one has been at it. */
    public static TradeOfferList offers(Dreamer d, Random random) {
        TradeOfferList all = new TradeOfferList();
        int watches = d.count(Quiet.WATCHES);
        for (Good g : goods()) {
            if (watches >= g.watches()) {
                all.add(new TradeOffer(new ItemStack(QuietGear.HOUR, g.hours()), g.what().get(random.nextInt(g.what().size())).copy(), g.times(), 0, 0.0F));
            }
        }
        return all;
    }

    /** The first time ever he says what he is, and what it is one has in one's pocket. */
    public static void greets(ServerPlayerEntity p, WatchmanEntity man) {
        Dreamer d = DreamerState.of(p);
        man.playSound(QuietThings.MAN_SAYS, 1.0F, 1.0F);
        if (!Quiet.data(d).getBoolean("met")) {
            Quiet.data(d).putBoolean("met", true);
            QuietLearn.learn(p, "watchman");
            DreamerState.of(p.getServer()).markDirty();
            p.sendMessage(Text.translatable("chat.type.text", man.getDisplayName(), Text.translatable("quiet.dreamrift.watchman.first")), false);
            // (and he has a book for them, to write it down in)
            p.getInventory().offerOrDrop(new ItemStack(QuietGear.LOGBOOK));
        }
    }

    /** It is morning, and somebody has stood a watch: he comes along with his cart. */
    static void comes(ServerWorld world, BlockPos chair) {
        if (!world.getEntitiesByClass(WatchmanEntity.class, new net.minecraft.util.math.Box(chair).expand(40.0), e -> e.isAlive()).isEmpty()) {
            return;
        }
        WatchmanEntity man = QuietThings.WATCHMAN.create(world);
        if (man == null) {
            return;
        }
        Vec3d at = where(world, chair, man);
        man.refreshPositionAndAngles(at.x, at.y, at.z, (float)(MathHelper.atan2(chair.getZ() + 0.5 - at.z, chair.getX() + 0.5 - at.x) * 57.2957795) - 90.0F, 0.0F);
        man.bodyYaw = man.headYaw = man.getYaw();
        man.initialize(world, world.getLocalDifficulty(chair), SpawnReason.EVENT, null, null);
        man.comes(chair);
        world.spawnEntity(man);
    }

    /** Some way off, where nobody looks just now, and from where he can walk here; if there is no such place, in the same room. */
    private static Vec3d where(ServerWorld world, BlockPos chair, WatchmanEntity man) {
        // (it is dear to look for a way, and where every door is shut there is none, however often one looks)
        for (int n = 0, ways = 0; n < 24 && ways < 3; n++) {
            Vec3d at = stands(world, chair, man, 9.0 + world.random.nextDouble() * 7.0, 4);
            if (at != null) {
                ways++;
                man.refreshPositionAndAngles(at.x, at.y, at.z, 0.0F, 0.0F);
                // (one that hangs in the air finds none at all)
                man.setOnGround(true);
                net.minecraft.entity.ai.pathing.Path way = man.getNavigation().findPathTo(chair, 2);
                if (way != null && way.reachesTarget()) {
                    return at;
                }
            }
        }
        Vec3d over = Vec3d.ofBottomCenter(chair).add(0.0, 1.5, 0.0);
        for (int n = 0; n < 40; n++) {
            Vec3d at = stands(world, chair, man, 1.7 + world.random.nextDouble() * 2.8, 1);
            if (at != null && world.raycast(new RaycastContext(at.add(0.0, 1.5, 0.0), over, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, man)).getType() == HitResult.Type.MISS) {
                return at;
            }
        }
        return Vec3d.ofBottomCenter(chair).add(0.0, 0.6, 0.0);
    }

    /** Somewhere so far from the chair where he can stand, from so many blocks over it downwards: on whatever the floor there is, and on what lies on it; null if there is no room for him. */
    private static Vec3d stands(ServerWorld world, BlockPos chair, WatchmanEntity man, double far, int up) {
        double a = world.random.nextDouble() * Math.PI * 2.0;
        int x = MathHelper.floor(chair.getX() + 0.5 + Math.cos(a) * far), z = MathHelper.floor(chair.getZ() + 0.5 + Math.sin(a) * far);
        for (int y = chair.getY() + up; y > chair.getY() - 6; y--) {
            BlockPos p = new BlockPos(x, y, z);
            if (!Ground.lies(world, p)) {
                return null;
            }
            BlockPos under = p.down();
            BlockState on = world.getBlockState(under);
            VoxelShape lies = world.getBlockState(p).getCollisionShape(world, p);
            // (half a block and a path are a floor as well, and so is a carpet)
            if (!on.isSideSolidFullSquare(world, under, Direction.UP) && !(on.getBlock() instanceof SlabBlock) && !on.isOf(Blocks.DIRT_PATH) || on.isOf(Blocks.MAGMA_BLOCK)
                || !lies.isEmpty() && lies.getMax(Direction.Axis.Y) > 0.13 || !world.getFluidState(p).isEmpty()) {
                continue;
            }
            double high = lies.isEmpty() ? on.getCollisionShape(world, under).getMax(Direction.Axis.Y) - 1.0 : lies.getMax(Direction.Axis.Y);
            Vec3d at = Vec3d.ofBottomCenter(p).add(0.0, high, 0.0);
            if (world.isSpaceEmpty(man, man.getType().createSimpleBoundingBox(at.x, at.y, at.z))) {
                return at;
            }
        }
        return null;
    }
}
