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

    private static final String LEFT = "deep_left";

    /** Where what was gathered has been left, and for how long, is written into the dream book; nothing if nothing was. */
    public static void tell(ServerPlayerEntity player, BundleEntity left) {
        if (left != null) {
            net.minecraft.nbt.NbtCompound n = new net.minecraft.nbt.NbtCompound();
            n.putInt("depth", Deep.depth(left.getY()));
            n.putInt("until", Diver.of(player).nights + WAITS);
            com.windykindy49.dreamrift.core.DreamerState.of(player).memory.put(LEFT, n);
            com.windykindy49.dreamrift.core.Sonnik.learn(player, "deep_memory");
            com.windykindy49.dreamrift.core.Sonnik.call(player, "deep_memory");
        }
    }

    /** Somebody has picked their bundle up. */
    public static void found(com.windykindy49.dreamrift.core.Dreamer d) {
        d.memory.remove(LEFT);
    }

    /** What still waits on the bottom, as the dream book words it. */
    public static void notes(com.windykindy49.dreamrift.core.Dreamer d, java.util.Map<String, net.minecraft.text.Text> notes) {
        if (d.memory.contains(LEFT)) {
            net.minecraft.nbt.NbtCompound n = d.memory.getCompound(LEFT);
            int more = n.getInt("until") - d.memory.getCompound("deep").getInt("nights");
            if (more > 0) {
                notes.put("deep_memory", net.minecraft.text.Text.translatable("sonnik.dreamrift.deep_memory.note", n.getInt("depth"), more));
            }
        }
        // and what had been woken and got lost: which it is, and where it waits
        net.minecraft.nbt.NbtList wait = d.memory.getCompound("deep_things").getList("waits", net.minecraft.nbt.NbtElement.COMPOUND_TYPE);
        if (!wait.isEmpty()) {
            List<net.minecraft.text.Text> names = new ArrayList<>();
            wait.forEach(e -> names.add(ItemStack.fromNbt((net.minecraft.nbt.NbtCompound)e).getName()));
            notes.put("deep_things", net.minecraft.text.Text.translatable("sonnik.dreamrift.deep_things.note", net.minecraft.text.Texts.join(names, net.minecraft.text.Text.literal(", "))));
        }
    }

    /** What was found stays where one was; and if one has died of it, that is told apart for the gift that leaves one a thing (Kept). */
    public static BundleEntity sink(ServerPlayerEntity player) {
        return sink(player, false);
    }

    static BundleEntity sink(ServerPlayerEntity player, boolean dies) {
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
        ServerWorld world = player.getServerWorld();
        int layer = Math.max(0, Math.min(Deep.LAYERS - 1, Deep.layer(player.getY()))), dx = player.getBlockX() - ocean.x(), dz = player.getBlockZ() - ocean.z();
        int[] at = DeepField.nearGround(ocean.seed, layer, dx, dz);
        BlockPos spot = new BlockPos(ocean.x() + at[0], at[2] + 1, ocean.z() + at[1]);
        world.getChunk(spot);
        while (!world.getBlockState(spot).getCollisionShape(world, spot).isEmpty() && spot.getY() < at[2] + 30) {
            spot = spot.up();
        }
        found = Kept.sinks(player, found, ocean, spot, dies);
        return found.isEmpty() ? null : lay(player, world, spot, Diver.of(player).nights + WAITS, found);
    }

    /** Lays a bundle down there. */
    static BundleEntity lay(ServerPlayerEntity player, ServerWorld world, BlockPos spot, int until, List<ItemStack> found) {
        world.getChunk(spot);
        BundleEntity bundle = DeepThings.BUNDLE.create(world);
        bundle.fill(player, until, found);
        bundle.refreshPositionAndAngles(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, player.getYaw(), 0.0F);
        world.spawnEntity(bundle);
        return bundle;
    }
}
