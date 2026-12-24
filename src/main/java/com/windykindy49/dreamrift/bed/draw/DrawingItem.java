package com.windykindy49.dreamrift.bed.draw;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.entity.BedEntities;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.night.BedLearn;
import com.windykindy49.dreamrift.bed.night.NightRun;
import java.util.List;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** A leaf torn out of the album. Held to a wall it hangs there; set on the floor, it is folded along the outline, and whoever is drawn on it stands up. */
public final class DrawingItem extends Item {
    public DrawingItem(Settings settings) {
        super(settings);
    }

    public static ItemStack of(byte[] leaf, String by) {
        ItemStack s = new ItemStack(BedItems.DRAWING);
        s.getOrCreateNbt().putByteArray("leaf", Leaf.clean(leaf));
        s.getNbt().putString("by", by);
        return s;
    }

    /** By what a friend who has been washed off his paper knows when he may stand up again: the nights of the room, and elsewhere the days of the world. */
    static long hour(World world, NightRun run) {
        return run != null ? run.count() : -1L - world.getTimeOfDay() / 24000L;
    }

    static boolean tired(ItemStack stack, World world, NightRun run) {
        if (!stack.hasNbt() || !stack.getNbt().contains("washed")) {
            return false;
        }
        return stack.getNbt().getLong("washed") == hour(world, run);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext ctx) {
        PlayerEntity player = ctx.getPlayer();
        ItemStack stack = ctx.getStack();
        byte[] leaf = Leaf.of(stack);
        if (player == null || Leaf.empty(leaf)) {
            return ActionResult.PASS;
        }
        if (!(ctx.getWorld() instanceof ServerWorld world)) {
            return ActionResult.SUCCESS;
        }
        Direction side = ctx.getSide();
        if (side.getAxis().isHorizontal()) {
            PictureEntity p = PictureEntity.hang(world, ctx.getBlockPos().offset(side), side, stack);
            if (p == null) {
                return ActionResult.FAIL;
            }
            world.playSound(null, ctx.getBlockPos(), BedSounds.PAPER, SoundCategory.PLAYERS, 0.8F, 0.9F);
            if (player instanceof ServerPlayerEntity sp) {
                BedLearn.learn(sp, "bed_album");
            }
        } else if (side == Direction.UP) {
            NightRun run = Rooms.run(player);
            if (tired(stack, world, run)) {
                player.sendMessage(Text.translatable(run != null ? "message.dreamrift.bed.friend_wet" : "message.dreamrift.bed.friend_wet_awake"), true);
                return ActionResult.FAIL;
            }
            if (FriendEntity.of(player) != null) {
                player.sendMessage(Text.translatable("message.dreamrift.bed.one_friend"), true);
                return ActionResult.FAIL;
            }
            FriendEntity f = new FriendEntity(BedEntities.FRIEND, world);
            f.rise(player, stack);
            Vec3d at = ctx.getHitPos();
            f.refreshPositionAndAngles(at.x, at.y, at.z, ctx.getPlayerYaw() + 180.0F, 0.0F);
            f.bodyYaw = f.headYaw = f.getYaw();
            world.spawnEntity(f);
            world.playSound(null, BlockPos.ofFloored(at), BedSounds.FRIEND_RISES, SoundCategory.PLAYERS, 1.0F, 1.0F);
            if (player instanceof ServerPlayerEntity sp) {
                BedLearn.learn(sp, "bed_friend");
                BedLearn.grant(sp, "bed_friend");
            }
        } else {
            return ActionResult.PASS;
        }
        if (!player.getAbilities().creativeMode) {
            stack.decrement(1);
        }
        return ActionResult.CONSUME;
    }

    @Override
    public void appendTooltip(ItemStack stack, World world, List<Text> lines, TooltipContext context) {
        if (stack.hasNbt() && !stack.getNbt().getString("by").isEmpty()) {
            lines.add(Text.translatable("item.dreamrift.bed_drawing.by", stack.getNbt().getString("by")).formatted(Formatting.GRAY));
        }
    }
}
