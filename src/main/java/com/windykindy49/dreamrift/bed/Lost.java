package com.windykindy49.dreamrift.bed;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.bed.entity.BedEntities;
import com.windykindy49.dreamrift.bed.entity.FoundEntity;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Below;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import java.util.UUID;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

/** What has burnt, or fallen out of the world, while its owner was awake: all of it is under the bed. One thing a night, and in the morning it is theirs again. */
public final class Lost {
    /** How many of them are kept for one, the newest; and how much room one may take up in what is remembered of its owner, in bytes. */
    public static int KEEPS = 27, LARGE = 16384;
    private static final String KEY = "bed_lost";

    private Lost() {
    }

    /** Whose this was, for one that lies in the waking world. */
    public interface Whose {
        UUID dreamrift$whose();

        void dreamrift$whose(UUID who);
    }

    /** It has been destroyed where it lay. A box or a bundle spills what was in it as that happens: that lies about there, and it is only the empty box that is lost. */
    public static void burnt(ItemEntity e) {
        ItemStack stack = e.getStack().copy();
        NbtCompound n = stack.getNbt();
        if (n != null) {
            n.remove("Items");
            if (n.contains("BlockEntityTag", NbtElement.COMPOUND_TYPE)) {
                NbtCompound box = n.getCompound("BlockEntityTag");
                box.remove("Items");
                if (box.isEmpty() || box.getSize() == 1 && box.contains("id")) {
                    n.remove("BlockEntityTag");
                }
            }
            if (n.isEmpty()) {
                stack.setNbt(null);
            }
        }
        gone(e, stack);
    }

    /** It is no more: the void has it, with whatever was in it. */
    public static void gone(ItemEntity e) {
        gone(e, e.getStack());
    }

    private static void gone(ItemEntity e, ItemStack stack) {
        UUID whose = ((Whose)e).dreamrift$whose();
        if (Bed.OPEN <= 0 || whose == null || stack.isEmpty() || !(e.getWorld() instanceof ServerWorld world) || world.getRegistryKey().getValue().getNamespace().equals(Dreamrift.ID)) {
            return;
        }
        Dreamer d = DreamerState.peek(world.getServer(), whose);
        // (a thing woken in the deep waits there, and is not in two places)
        if (d != null && d.awakened && !com.windykindy49.dreamrift.deep.wakeful.Waits.keeps(world.getServer(), stack)) {
            keep(d, stack);
        }
    }

    public static void keep(Dreamer d, ItemStack stack) {
        NbtCompound n = stack.writeNbt(new NbtCompound());
        if (n.getSizeInBytes() > LARGE) {
            return;
        }
        NbtList all = d.memory.getList(KEY, NbtElement.COMPOUND_TYPE);
        all.add(n);
        while (all.size() > KEEPS) {
            // (what one would miss the least is forgotten first, and of such things the oldest)
            int least = 0;
            for (int i = 1; i < all.size(); i++) {
                if (worth(all.getCompound(i)) < worth(all.getCompound(least))) {
                    least = i;
                }
            }
            all.remove(least);
        }
        d.memory.put(KEY, all);
    }

    /** How much one would like to have it back: what has a name of its own or is enchanted, then what one wears and works with, then what is rare, then the rest. */
    private static int worth(NbtCompound n) {
        ItemStack s = ItemStack.fromNbt(n);
        return s.isEmpty() ? -1 : (s.hasEnchantments() || s.hasCustomName() ? 8 : 0) + (s.isStackable() ? 0 : 4) + s.getRarity().ordinal();
    }

    public static int count(Dreamer d) {
        return d.memory.getList(KEY, NbtElement.COMPOUND_TYPE).size();
    }

    /** The evening begins: one of those things lies somewhere under the bed. It is still counted among what is lost until it is picked up. */
    public static void lay(NightRun run, Dreamer d) {
        NbtList all = d.memory.getList(KEY, NbtElement.COMPOUND_TYPE);
        if (all.isEmpty()) {
            return;
        }
        all.removeIf(e -> ItemStack.fromNbt((NbtCompound)e).isEmpty());
        if (all.isEmpty()) {
            return;
        }
        int best = 0;
        for (int i = 1; i < all.size(); i++) {
            if (worth(all.getCompound(i)) >= worth(all.getCompound(best))) {
                best = i;
            }
        }
        ItemStack s = ItemStack.fromNbt(all.getCompound(best));
        int[] p = Below.LOST[Math.floorMod(run.count() * 5 + run.plot, Below.LOST.length)];
        FoundEntity e = new FoundEntity(BedEntities.FOUND, run.world());
        Vec3d at = run.at(p[0] + 0.5, 0.1, p[1] + 0.5);
        e.refreshPositionAndAngles(at.x, at.y, at.z, run.world().random.nextFloat() * 360.0F, 0.0F);
        e.lie(s, false, run.count());
        e.own(true);
        run.world().spawnEntity(e);
    }

    /** It has been found: it is not lost any more, and waits with the rest for the morning. */
    public static void found(Dreamer d, ItemStack stack) {
        NbtList all = d.memory.getList(KEY, NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < all.size(); i++) {
            if (ItemStack.areEqual(ItemStack.fromNbt(all.getCompound(i)), stack)) {
                all.remove(i);
                Gifts.wait(d, stack);
                return;
            }
        }
    }
}
