package com.windykindy49.dreamrift.deep;

import com.windykindy49.dreamrift.deep.entity.BundleEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

/** What was gathered and not brought up: it lies in a bundle on the bottom of the layer one was carried off in, and waits three nights. */
public final class Lost {
    /** For so many nights of its owner's a bundle lies where it was left. */
    public static int WAITS = 3;

    private Lost() {
    }

    /** Says where what was gathered has been left, and for how long; nothing if nothing was. */
    public static void tell(ServerPlayerEntity player, BundleEntity left) {
        if (left != null) {
            player.sendMessage(net.minecraft.text.Text.translatable("message.dreamrift.deep.bundle", Deep.depth(left.getY()), WAITS).formatted(net.minecraft.util.Formatting.RED), false);
        }
    }

    public static BundleEntity sink(ServerPlayerEntity player) {
        Ocean ocean = Ocean.at(player.getX());
        if (!Deep.is(player.getWorld()) || ocean == null) {
            return null;
        }
        PlayerInventory inv = player.getInventory();
        List<ItemStack> found = new ArrayList<>();
        for (int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getStack(i);
            if (!stack.isEmpty() && stack.isIn(DeepThings.FOUND)) {
                found.add(stack.copy());
                inv.setStack(i, ItemStack.EMPTY);
            }
        }
        if (found.isEmpty()) {
            return null;
        }
        ServerWorld world = player.getServerWorld();
        int layer = Math.max(0, Math.min(Deep.LAYERS - 1, Deep.layer(player.getY()))), dx = player.getBlockX() - ocean.x(), dz = player.getBlockZ() - ocean.z();
        int[] at = DeepField.nearGround(ocean.seed, layer, dx, dz);
        BlockPos spot = new BlockPos(ocean.x() + at[0], at[2] + 1, ocean.z() + at[1]);
        world.getChunk(spot);
        while (!world.getBlockState(spot).getCollisionShape(world, spot).isEmpty() && spot.getY() < at[2] + 30) {
            spot = spot.up();
        }
        BundleEntity bundle = DeepThings.BUNDLE.create(world);
        bundle.fill(player, Diver.of(player).nights + WAITS, found);
        bundle.refreshPositionAndAngles(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, player.getYaw(), 0.0F);
        world.spawnEntity(bundle);
        return bundle;
    }
}
