package com.windykindy49.dreamrift.quiet.guards;

import com.windykindy49.dreamrift.guard.Muster;
import com.windykindy49.dreamrift.quiet.QuietThings;
import com.windykindy49.dreamrift.quiet.QuietWorld;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** The plush giant, folded together under one's arm. Set down he sits there and sighs. */
public class PlushItem extends Item {
    public PlushItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        ItemPlacementContext c = new ItemPlacementContext(context);
        BlockPos at = c.getBlockPos();
        if (!c.canPlace()) {
            return ActionResult.FAIL;
        }
        EntityDimensions size = QuietThings.PLUSH.getDimensions();
        Vec3d to = Vec3d.ofBottomCenter(at);
        if (!context.getWorld().isSpaceEmpty(null, size.getBoxAt(to).contract(0.05))) {
            return ActionResult.FAIL;
        }
        if (context.getWorld() instanceof ServerWorld world && context.getPlayer() instanceof ServerPlayerEntity p) {
            if (!QuietWorld.is(world) && !Muster.room(p, at)) {
                return ActionResult.FAIL;
            }
            PlushEntity e = QuietThings.PLUSH.create(world);
            if (e == null) {
                return ActionResult.FAIL;
            }
            ItemStack held = context.getStack();
            if (held.hasCustomName()) {
                e.setCustomName(held.getName());
            }
            // (he looks at whoever has set him down)
            e.sets(p, to, p.getYaw() + 180.0F);
            if (!world.spawnEntity(e)) {
                return ActionResult.FAIL;
            }
            world.playSound(null, to.x, to.y, to.z, QuietThings.PLUSH_SIGHS, SoundCategory.NEUTRAL, 0.8F, 1.0F);
            held.decrement(1);
        }
        return ActionResult.success(context.getWorld().isClient());
    }
}
