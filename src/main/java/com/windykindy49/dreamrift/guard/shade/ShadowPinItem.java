package com.windykindy49.dreamrift.guard.shade;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.guard.Muster;
import com.windykindy49.dreamrift.guard.night.Grounds;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.stat.Stats;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.function.BooleanBiFunction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.World;

/** A long pin with a black head. Put through one's own shadow, into the floor, it keeps it there; but only that of one who has made peace with themselves. */
final class ShadowPinItem extends Item {
    ShadowPinItem(Settings settings) {
        super(settings);
    }

    /**
     * Where the pin goes in: whatever has a whole flat top will do for a floor, boards and a trodden path, a carpet, a slab, snow; and beside a wall it is put in as near to it as there is room for a shadow. Null where there is no
     * floor, or a guard lies on it.
     */
    private static Vec3d spot(ItemUsageContext ctx) {
        World world = ctx.getWorld();
        BlockPos on = ctx.getBlockPos();
        VoxelShape floor = world.getBlockState(on).getOutlineShape(world, on);
        if (ctx.getSide() != Direction.UP || floor.isEmpty() || world.getBlockState(on).isIn(Muster.GUARDS)) {
            return null;
        }
        double top = floor.getMax(Direction.Axis.Y), half = ShadeGuards.PINNED_SHADOW.getWidth() * 0.5;
        if (VoxelShapes.matchesAnywhere(floor, VoxelShapes.cuboid(0.0, top - 0.02, 0.0, 1.0, top, 1.0), BooleanBiFunction.ONLY_SECOND)) {
            return null;
        }
        Vec3d hit = ctx.getHitPos();
        return new Vec3d(on.getX() + MathHelper.clamp(hit.x - on.getX(), half, 1.0 - half), on.getY() + top, on.getZ() + MathHelper.clamp(hit.z - on.getZ(), half, 1.0 - half));
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext ctx) {
        Vec3d spot = ctx.getPlayer() == null ? null : spot(ctx);
        if (spot == null) {
            return ActionResult.PASS;
        }
        if (!(ctx.getPlayer() instanceof ServerPlayerEntity p) || !(ctx.getWorld() instanceof ServerWorld world)) {
            return ActionResult.SUCCESS;
        }
        BlockPos at = BlockPos.ofFloored(spot);
        Dreamer d = DreamerState.of(p);
        boolean all = p.getAbilities().creativeMode;
        String no = !all && !Muster.Won.DOUBLE.by(d) ? "not_yet" : Shadows.without(d) ? "without" : PinnedShadowEntity.bright(world, at) ? "bright" : null;
        if (no != null) {
            p.sendMessage(Text.translatable("message.dreamrift.shadow_pin." + no), true);
            return ActionResult.FAIL;
        }
        // (a shadow is no building: it can be pinned beside a star that is hot yet, or round a nail)
        if (Grounds.refused(world, at, p) || Grounds.full(p, at, false) || !world.isSpaceEmpty(null, ShadeGuards.PINNED_SHADOW.getDimensions().getBoxAt(spot).stretch(0.0, 1.4, 0.0).contract(0.05))) {
            return ActionResult.FAIL;
        }
        long day = Grounds.day(world);
        PinnedShadowEntity shadow = new PinnedShadowEntity(world, spot, p, day);
        Shadows.pinned(p, shadow, day);
        world.spawnEntity(shadow);
        shadow.enters(world);
        world.playSound(null, spot.x, spot.y, spot.z, ShadeGuards.SHADOW_PINNED, SoundCategory.PLAYERS, 1.0F, 0.96F + world.random.nextFloat() * 0.08F);
        p.incrementStat(Stats.USED.getOrCreateStat(this));
        Shadows.learn(p);
        if (!all) {
            ctx.getStack().decrement(1);
        }
        return ActionResult.CONSUME;
    }
}
