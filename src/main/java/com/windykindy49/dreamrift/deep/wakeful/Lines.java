package com.windykindy49.dreamrift.deep.wakeful;

import com.windykindy49.dreamrift.deep.wakeful.Wake.Kind;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.LootTables;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.random.Random;

/** What is done with a woken rod, and with the instruments of the mod: what bites, what wears out, what has to rest. */
public final class Lines {
    /** What nobody has ever gone fishing for. */
    private static final List<Item> JUNK = List.of(Items.LILY_PAD, Items.BOWL, Items.LEATHER, Items.LEATHER_BOOTS, Items.ROTTEN_FLESH, Items.STICK, Items.STRING, Items.POTION, Items.BONE, Items.INK_SAC, Items.TRIPWIRE_HOOK);

    private Lines() {
    }

    private static ItemStack rod(ServerPlayerEntity p) {
        for (ItemStack s : new ItemStack[]{p.getMainHandStack(), p.getOffHandStack()}) {
            if (Wake.awake(s) && Kind.of(s) == Kind.ROD) {
                return s;
            }
        }
        return ItemStack.EMPTY;
    }

    static boolean full(ServerWorld world) {
        return world.getMoonPhase() == 0;
    }

    /** By how many ticks more than one the wait for a bite is shorter this tick. */
    public static int bites(FishingBobberEntity bobber) {
        return bobber.getPlayerOwner() instanceof ServerPlayerEntity p && p.getWorld().isNight() && full(p.getServerWorld()) && Wake.has(p, rod(p), "moon") ? 1 : 0;
    }

    /** By how much luckier one is. */
    public static float luck(FishingBobberEntity bobber) {
        return bobber.getPlayerOwner() instanceof ServerPlayerEntity p && p.getWorld().hasRain(bobber.getBlockPos().up()) && Wake.has(p, rod(p), "rain") ? Worth.RAIN : 0.0F;
    }

    /** What has been caught, before it is landed. */
    public static List<ItemStack> caught(FishingBobberEntity bobber, ItemStack rod, List<ItemStack> all) {
        if (!(bobber.getPlayerOwner() instanceof ServerPlayerEntity p) || !Wake.awake(rod)) {
            return all;
        }
        ServerWorld world = p.getServerWorld();
        List<ItemStack> out = new ArrayList<>();
        for (ItemStack s : all) {
            boolean junk = JUNK.contains(s.getItem());
            Things.lived(p, rod, "junk", junk ? 1 : 0, 0);
            if (junk && Wake.has(p, rod, "junk")) {
                LootTable fish = world.getServer().getLootManager().getLootTable(LootTables.FISHING_FISH_GAMEPLAY);
                out.addAll(fish.generateLoot(new LootContextParameterSet.Builder(world).add(LootContextParameters.ORIGIN, bobber.getPos()).add(LootContextParameters.TOOL, rod).add(LootContextParameters.THIS_ENTITY, bobber)
                    .build(LootContextTypes.FISHING)));
            } else {
                out.add(s);
            }
        }
        if (Named.is(p, rod, Kind.ROD)) {
            // every seventh catch of such a rod is none of what one has in mind when one goes fishing
            Things.lived(p, rod, "catches", 1, 0);
            Things.Thing t = Things.of(p).get(rod);
            if (t != null && t.count("catches") % Math.max(1, Named.SEVENTH) == 0) {
                out.clear();
                out.addAll(world.getServer().getLootManager().getLootTable(LootTables.FISHING_TREASURE_GAMEPLAY).generateLoot(new LootContextParameterSet.Builder(world).add(LootContextParameters.ORIGIN, bobber.getPos())
                    .add(LootContextParameters.TOOL, rod).add(LootContextParameters.THIS_ENTITY, bobber).build(LootContextTypes.FISHING)));
                world.playSound(null, p.getBlockPos(), com.windykindy49.dreamrift.deep.DeepSounds.PICK, net.minecraft.sound.SoundCategory.PLAYERS, 0.8F, 0.9F);
            }
        }
        Things.lived(p, rod, "moonlit", world.isNight() ? 1 : 0, 250);
        Things.lived(p, rod, "rained", world.hasRain(bobber.getBlockPos().up()) ? 1 : 0, 0);
        return out;
    }

    // ---- wear and rest
    /** Something is about to wear a little: whether it is spared that this time. */
    public static boolean spares(ItemStack stack, ServerPlayerEntity p, int amount, Random random) {
        if (p == null || amount <= 0 || !Wake.awake(stack)) {
            return false;
        }
        Kind kind = Kind.of(stack);
        if (kind == Kind.DEVICE) {
            Things.lived(p, stack, "used", 1, 250);
            return Named.lasts(p, stack, amount) || Wake.has(p, stack, "hand") && random.nextBoolean();
        }
        return kind == Kind.ELYTRA && Wake.has(p, stack, "wind") && random.nextBoolean();
    }

    /** How long a thing has to be let alone. */
    public static int rests(ServerPlayerEntity p, Item what, int ticks) {
        for (ItemStack s : new ItemStack[]{p.getMainHandStack(), p.getOffHandStack()}) {
            if (s.isOf(what) && Wake.has(p, s, "rest")) {
                return Math.max(1, ticks * (100 - Worth.REST) / 100);
            }
        }
        return ticks;
    }

    // ---- the anvil
    public static int asks(net.minecraft.entity.player.PlayerEntity p, ItemStack thing, int levels) {
        return levels > 1 && Wake.has(p, thing, "anvil") ? (levels + 1) / 2 : levels;
    }

    public static void mended(ServerPlayerEntity p, ItemStack thing) {
        Things.lived(p, thing, "anvil", 1, 300);
    }
}
