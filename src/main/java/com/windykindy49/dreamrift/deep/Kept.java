package com.windykindy49.dreamrift.deep;

import com.windykindy49.dreamrift.deep.net.DeepNet;
import com.windykindy49.dreamrift.item.DreamVialItem;
import com.windykindy49.dreamrift.registry.ModTags;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;

/**
 * The gift of the sea under the sea: of what one would have lost with one's life in a dream one thing stays in one's hand, and one says which. What one found in the deep is asked about, and what the vials took in
 * during that sleep. As long as it has not been said, all of it is held here.
 */
public final class Kept {
    private Kept() {
    }

    static void init() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            Diver diver = Diver.peek(handler.player);
            if (diver != null) {
                diver.asked = false;
            }
        });
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(Kept::tick);
    }

    /** Asked is whoever is awake again and has something to say yet: once, a moment after they have come to. */
    private static void tick(net.minecraft.server.MinecraftServer server) {
        if (server.getTicks() % 20 != 7) {
            return;
        }
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            Diver diver = Diver.peek(player);
            if (diver != null && diver.kept != null && !diver.asked && player.isAlive() && !com.windykindy49.dreamrift.core.SleepManager.isAsleep(player)) {
                diver.asked = true;
                ask(player, diver);
            }
        }
    }

    private static boolean has(ServerPlayerEntity player) {
        Diver diver = Diver.peek(player);
        return diver != null && diver.gift(White.LAYER);
    }

    /** Vials of this one that have taken something in during this sleep. */
    private static List<ItemStack> vials(PlayerInventory inv) {
        List<ItemStack> all = new ArrayList<>();
        for (int i = 0; i < inv.size(); i++) {
            if (inv.getStack(i).getItem() instanceof DreamVialItem && DreamVialItem.fresh(inv.getStack(i)) > 0) {
                all.add(inv.getStack(i));
            }
        }
        return all;
    }

    /**
     * Before anything is taken from somebody who has died in a dream, or forgotten the way. found: what they found in the deep and have on them, already out of their pockets; spot: where that would lie. Gives
     * what is to be left there now: everything but the one thing they keep, or nothing yet, if they have to say first which that is.
     */
    static List<ItemStack> sinks(ServerPlayerEntity player, List<ItemStack> found, Ocean ocean, BlockPos spot, boolean dies) {
        if (!has(player)) {
            return found;
        }
        List<ItemStack> vials = dies ? vials(player.getInventory()) : List.of();
        if (found.size() + vials.size() == 0) {
            return found;
        }
        if (found.size() + vials.size() == 1) {
            if (vials.isEmpty()) {
                // it is in their hand yet: it goes with them as if they had come up (it may have been in the other hand, and no room for it anywhere else)
                PlayerInventory inv = player.getInventory();
                if (!inv.insertStack(found.get(0)) && inv.getStack(PlayerInventory.OFF_HAND_SLOT).isEmpty()) {
                    inv.setStack(PlayerInventory.OFF_HAND_SLOT, found.get(0));
                }
            } else {
                DreamVialItem.startSleep(vials.get(0));
            }
            return List.of();
        }
        Diver diver = Diver.of(player);
        NbtCompound n = new NbtCompound();
        NbtList f = new NbtList(), v = new NbtList();
        found.forEach(s -> f.add(s.writeNbt(new NbtCompound())));
        for (ItemStack s : vials) {
            NbtCompound one = s.writeNbt(new NbtCompound());
            one.putInt("Took", DreamVialItem.fresh(s));
            v.add(one);
        }
        n.put("Found", f);
        n.put("Vials", v);
        n.putInt("Ocean", ocean == null ? -1 : ocean.index);
        n.putLong("Spot", spot == null ? 0L : spot.asLong());
        n.putInt("Until", diver.nights + Lost.WAITS);
        if (diver.kept != null) {
            choose(player, 0);
        }
        diver.kept = n;
        diver.asked = false;
        diver.save();
        return List.of();
    }

    /** One dies in a dream that is not the deep: there it is only about the vials. */
    static void dies(ServerPlayerEntity player) {
        sinks(player, List.of(), null, null, true);
    }

    /** What there is to choose among. */
    public static List<ItemStack> among(Diver diver) {
        List<ItemStack> all = new ArrayList<>();
        if (diver.kept != null) {
            for (String key : new String[]{"Found", "Vials"}) {
                for (NbtElement e : diver.kept.getList(key, NbtElement.COMPOUND_TYPE)) {
                    all.add(ItemStack.fromNbt((NbtCompound)e));
                }
            }
        }
        return all;
    }

    /** The one thing goes where it would be if one had not died: what passes into waking is in one's hand, what does not is in the pockets of the dream. */
    private static void give(ServerPlayerEntity player, ItemStack stack) {
        com.windykindy49.dreamrift.core.Dreamer d = com.windykindy49.dreamrift.core.DreamerState.of(player);
        if (!d.asleep && !stack.isIn(ModTags.CROSSES_LAYERS) && !stack.isIn(ModTags.PASSES_TO_WAKING)) {
            PlayerInventory dream = new PlayerInventory(player);
            dream.readNbt(d.dreamInventory);
            dream.insertStack(stack);
            d.dreamInventory = dream.writeNbt(new NbtList());
        }
        if (!stack.isEmpty()) {
            player.getInventory().offerOrDrop(stack);
        }
    }

    /** They are awake: they are asked. */
    static void ask(ServerPlayerEntity player, Diver diver) {
        DeepNet.kept(player, among(diver));
    }

    /** It is said. The one thing is theirs; what else was found lies at the bottom, and what the other vials took in is gone. */
    public static void choose(ServerPlayerEntity player, int which) {
        Diver diver = Diver.of(player);
        NbtCompound n = diver.kept;
        if (n == null) {
            return;
        }
        diver.kept = null;
        NbtList f = n.getList("Found", NbtElement.COMPOUND_TYPE), v = n.getList("Vials", NbtElement.COMPOUND_TYPE);
        int one = which < 0 || which >= f.size() + v.size() ? 0 : which;
        List<ItemStack> rest = new ArrayList<>();
        for (int i = 0; i < f.size(); i++) {
            ItemStack s = ItemStack.fromNbt(f.getCompound(i));
            if (i == one) {
                give(player, s);
            } else {
                rest.add(s);
            }
        }
        if (one >= f.size() && one - f.size() < v.size()) {
            NbtCompound vial = v.getCompound(one - f.size());
            int took = vial.getInt("Took");
            for (int i = 0; i < player.getInventory().size() && took > 0; i++) {
                ItemStack s = player.getInventory().getStack(i);
                if (s.getItem() instanceof DreamVialItem) {
                    took -= DreamVialItem.fill(s, took);
                }
            }
        }
        Ocean ocean = Ocean.byIndex(n.getInt("Ocean"));
        if (!rest.isEmpty() && ocean != null && Deep.world(player.getServer()) != null) {
            Lost.tell(player, Lost.lay(player, Deep.world(player.getServer()), BlockPos.fromLong(n.getLong("Spot")), n.getInt("Until"), rest));
        }
        diver.save();
        player.getWorld().playSound(null, player.getBlockPos(), DeepSounds.PICK, SoundCategory.PLAYERS, 0.8F, 0.9F);
    }
}
