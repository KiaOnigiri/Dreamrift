package com.windykindy49.dreamrift.guard.shade;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.guard.Muster;
import com.windykindy49.dreamrift.guard.night.Grounds;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.stat.Stats;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.WorldView;

/** A long pin with a black head. Put through one's own shadow, into the floor, it keeps it there; but only that of one who has made peace with themselves. */
final class ShadowPinItem extends Item {
    ShadowPinItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext ctx) {
        BlockPos floor = ctx.getBlockPos(), at = floor.up();
        if (ctx.getSide() != Direction.UP || ctx.getPlayer() == null || !holds(ctx.getWorld(), floor)) {
            return ActionResult.PASS;
        }
        if (!(ctx.getPlayer() instanceof ServerPlayerEntity p) || !(ctx.getWorld() instanceof ServerWorld world)) {
            return ActionResult.SUCCESS;
        }
        Vec3d spot = new Vec3d(ctx.getHitPos().x, ctx.getHitPos().y, ctx.getHitPos().z);
        Dreamer d = DreamerState.of(p);
        boolean all = p.getAbilities().creativeMode;
        String no = !all && !Muster.Won.DOUBLE.by(d) ? "not_yet" : Shadows.without(d) ? "without" : PinnedShadowEntity.bright(world, at) ? "bright" : null;
        if (no != null) {
            p.sendMessage(Text.translatable("message.dreamrift.shadow_pin." + no), true);
            return ActionResult.FAIL;
        }
        if (Grounds.refused(world, at, p) || Grounds.full(p, at) || !world.isSpaceEmpty(null, ShadeGuards.PINNED_SHADOW.getDimensions().getBoxAt(spot).stretch(0.0, 1.4, 0.0).contract(0.05))) {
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

    /** Whether a pin holds in this, and a shadow has something to lie on: any floor there is, half a block and a path as well, and a carpet on one of them. */
    static boolean holds(WorldView world, BlockPos floor) {
        return Block.sideCoversSmallSquare(world, floor, Direction.UP) || Ground.firm(world, floor)
            || Ground.over(world, floor) > 0.0 && Ground.open(world, floor) && Ground.firm(world, floor.down());
    }
}
