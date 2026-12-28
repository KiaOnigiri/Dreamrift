package com.windykindy49.dreamrift.deep.wakeful;

import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepDeeds;
import com.windykindy49.dreamrift.deep.DeepField;
import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.Diver;
import com.windykindy49.dreamrift.deep.Ocean;
import com.windykindy49.dreamrift.deep.entity.SparkEntity;
import java.util.List;
import java.util.UUID;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;

/**
 * A woken thing cannot be lost. Whatever becomes of it, fire, the void, or that it breaks, it lies on the ground of the Twilight near the chain and waits for whoever woke it. And if one leaves it in the
 * water of a deep layer over night, that washes out of it what it remembers.
 */
public final class Waits {
    /** From which layer down the water washes. */
    public static final int WASHES = 3;
    /** How much of its strength a thing that broke has when it is found again, in hundredths. */
    public static int WHOLE = 25;

    private Waits() {
    }

    /** Whether the deep sees to it that this is not lost: then nobody else has to. */
    public static boolean keeps(MinecraftServer server, ItemStack stack) {
        UUID owner = server == null || !Wake.awake(stack) ? null : Wake.owner(stack);
        Things all = owner == null ? null : Things.peek(server, owner);
        return all != null && all.get(stack) != null;
    }

    /** It is gone from where it was: it is somewhere else now. */
    public static void lost(MinecraftServer server, ItemStack stack) {
        UUID owner = Wake.owner(stack);
        Things all = owner == null || server == null ? null : Things.peek(server, owner);
        if (all == null || all.get(stack) == null || all.waits.stream().anyMatch(s -> Wake.id(stack).equals(Wake.id(s)))) {
            return;
        }
        ItemStack kept = stack.copyWithCount(1);
        Wake.dries(kept);
        all.waits.add(kept);
        all.save();
        ServerPlayerEntity player = server.getPlayerManager().getPlayer(owner);
        if (player != null) {
            player.playSound(DeepSounds.THING_LOST, SoundCategory.PLAYERS, 0.9F, 1.0F);
            com.windykindy49.dreamrift.core.Sonnik.call(player, "deep_things");
        }
    }

    /** It has broken in somebody's hand. */
    public static void broke(MinecraftServer server, ItemStack stack) {
        if (Wake.awake(stack)) {
            ItemStack kept = stack.copyWithCount(1);
            kept.setDamage(kept.getMaxDamage() * (100 - WHOLE) / 100);
            lost(server, kept);
        }
    }

    /** A thing lying about has gone from the world, and nobody has picked it up. */
    public static void vanished(ItemEntity item) {
        if (!item.getWorld().isClient() && !item.getStack().isEmpty() && Wake.awake(item.getStack())) {
            lost(item.getServer(), item.getStack());
            item.setStack(ItemStack.EMPTY);
        }
    }

    /** The same, where a box goes with all that is in it: fire throws out what a box held, the void and the years do not. (It is taken out of the box: whoever else keeps that keeps the rest.) */
    public static void swallowed(ItemEntity item) {
        if (!item.getWorld().isClient() && !Wake.awake(item.getStack())) {
            inside(item.getServer(), item.getStack(), 0);
        }
        vanished(item);
    }

    private static void inside(MinecraftServer server, ItemStack box, int deep) {
        NbtCompound n = box.getNbt();
        if (n == null || deep > 3) {
            return;
        }
        for (NbtList all : List.of(n.getCompound("BlockEntityTag").getList("Items", NbtElement.COMPOUND_TYPE), n.getList("Items", NbtElement.COMPOUND_TYPE))) {
            for (int i = all.size() - 1; i >= 0; i--) {
                ItemStack in = ItemStack.fromNbt(all.getCompound(i));
                if (Wake.awake(in)) {
                    UUID owner = Wake.owner(in);
                    Things whose = owner == null ? null : Things.peek(server, owner);
                    if (whose != null && whose.get(in) != null) {
                        lost(server, in);
                        all.remove(i);
                    }
                } else {
                    inside(server, in, deep + 1);
                }
            }
        }
    }

    /** What water bears up otherwise: a thing that has lived is too heavy for that. It goes down to the ground, and stays where it was left. */
    public static void sinks(ItemEntity item) {
        if (Deep.is(item.getWorld()) && item.isTouchingWater() && Wake.awake(item.getStack())) {
            item.setVelocity(item.getVelocity().x * 0.9, Math.max(-0.10, item.getVelocity().y - 0.006), item.getVelocity().z * 0.9);
        }
    }

    /** One that lies in the water of the deep: it does not go away, and it is written on it in which night it was left there. */
    public static void lies(ItemEntity item) {
        if (item.getWorld() instanceof ServerWorld world && Deep.is(world) && item.age % 20 == 0 && Wake.awake(item.getStack())) {
            item.setNeverDespawn();
            if (Deep.layer(item.getY()) >= WASHES && Deep.wet(world, item.getBlockPos()) && Wake.soaks(item.getStack()) < 0) {
                ServerPlayerEntity owner = world.getServer().getPlayerManager().getPlayer(Wake.owner(item.getStack()));
                if (owner != null) {
                    Wake.soaks(item.getStack(), Diver.of(owner).nights);
                }
            }
        }
    }

    /** Somebody is about to pick it up, or has it brought: if a night has gone over it in the water, it has forgotten. */
    public static void picked(ItemEntity item, ServerPlayerEntity by) {
        taken(item.getStack(), by);
    }

    /** It is in somebody's hands again, whichever way it came there. */
    static void taken(ItemStack stack, ServerPlayerEntity by) {
        int night = Wake.soaks(stack);
        if (night < 0) {
            return;
        }
        if (!Wake.owns(by, stack) || Diver.of(by).nights <= night) {
            Wake.dries(stack);
            return;
        }
        boolean had = !Wake.memories(stack).isEmpty();
        Things.of(by).washed(stack);
        if (had) {
            by.playSound(DeepSounds.THING_WASHED, SoundCategory.PLAYERS, 0.9F, 1.0F);
            DeepDeeds.give(by, "washed");
        }
    }

    // ---- on the ground of the Twilight
    /** Where the thing of this number waits. */
    static BlockPos spot(Ocean ocean, int i) {
        double a = 0.7 + i * 2.1;
        int[] g = DeepField.nearGround(ocean.seed, 0, (int)Math.round(Math.cos(a) * (DeepField.SHAFT[0] + 9.0)), (int)Math.round(Math.sin(a) * (DeepField.SHAFT[0] + 9.0)));
        return new BlockPos(ocean.x() + g[0], g[2] + 1, ocean.z() + g[1]);
    }

    /** Seconds in the deep: what waits is there for whoever it waits for, as a spark one can see from a long way off. */
    static void tick(ServerWorld deep) {
        for (ServerPlayerEntity player : deep.getPlayers()) {
            Things all = Things.of(player);
            Ocean ocean = all.waits.isEmpty() ? null : Ocean.at(player.getX());
            if (ocean == null) {
                continue;
            }
            for (int i = 0; i < all.waits.size(); i++) {
                BlockPos at = spot(ocean, i);
                ItemStack thing = all.waits.get(i);
                if (!at.isWithinDistance(player.getPos(), 110.0) || !Ground.lies(deep, at.getX() >> 4, at.getZ() >> 4)) {
                    continue;
                }
                UUID id = Wake.id(thing);
                if (deep.getEntitiesByClass(SparkEntity.class, new net.minecraft.util.math.Box(at).expand(12.0), s -> !s.isRemoved() && id != null && id.equals(Wake.id(s.what()))).isEmpty()) {
                    SparkEntity spark = DeepThings.SPARK.create(deep);
                    spark.waits(player, thing.copy());
                    spark.setPosition(at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5);
                    deep.spawnEntity(spark);
                }
            }
        }
    }

    /** Whoever it waited for has come for it. False if it was not waiting for them. */
    public static boolean found(ServerPlayerEntity player, ItemStack thing) {
        Things all = Things.of(player);
        UUID id = Wake.id(thing);
        if (id == null || !all.waits.removeIf(s -> id.equals(Wake.id(s)))) {
            return false;
        }
        all.save();
        player.getInventory().offerOrDrop(thing);
        player.getWorld().playSound(null, player.getBlockPos(), DeepSounds.THING_WAKES, SoundCategory.PLAYERS, 0.7F, 1.15F);
        DeepDeeds.give(player, "found_again");
        return true;
    }
}
