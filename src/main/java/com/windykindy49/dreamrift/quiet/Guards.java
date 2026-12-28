package com.windykindy49.dreamrift.quiet;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * The guards one has brought along. On the island they stand up by moonlight only: so many drops for each that is set down, and a drop or two to mend one that has been knocked about. What
 * a guard is and what it does is nobody's business here: whatever is among them by its tag may be set, and whoever comes for the sleeper is a monster like any other to it.
 */
public final class Guards {
    /** What it costs to set one down, in drops of moonlight; and how much of its strength one drop gives back to one that lives. */
    public static int PRICE = 8;
    public static double MENDS = 6.0;

    private Guards() {
    }

    static int light(PlayerInventory inv) {
        return inv.count(QuietThings.MOONLIGHT);
    }

    static void pay(PlayerInventory inv, int drops) {
        for (int i = 0; i < inv.size() && drops > 0; i++) {
            ItemStack s = inv.getStack(i);
            if (s.isOf(QuietThings.MOONLIGHT)) {
                int n = Math.min(drops, s.getCount());
                s.decrement(n);
                drops -= n;
            }
        }
    }

    /** Whoever takes one up again has the light back that was in it. (One that is a block goes into the pocket by way of {@link Firm}, and its light with it.) */
    public static void back(ServerPlayerEntity player) {
        if (QuietWorld.is(player.getWorld()) && !player.getAbilities().creativeMode) {
            Pockets.gives(player, new ItemStack(QuietThings.MOONLIGHT, Math.min(64, PRICE)));
        }
    }

    /** Whoever comes to where a drop of it lies has it. */
    public static void drop(ServerPlayerEntity player) {
        Pockets.gives(player, new ItemStack(QuietThings.MOONLIGHT));
    }

    /**
     * Somebody has a guard in their hand and sets it down on the island, on the ground or, if it is a candle, in the helmet of a stand: it is let through if there is light enough for it, and paid for when it stands, that is,
     * when it has gone out of their hand.
     */
    static ActionResult sets(PlayerEntity player, World world, Hand hand, Vec3d at) {
        ItemStack held = player.getStackInHand(hand);
        boolean stand = held.isOf(net.minecraft.item.Items.ARMOR_STAND);
        if ((held.isIn(QuietThings.GUARDS) || stand) && Firm.time(world, player.getX()) == Firm.NOTHING) {
            // (while they come nobody has a hand free for that)
            return ActionResult.FAIL;
        }
        if (!held.isIn(QuietThings.GUARDS) || player.getAbilities().creativeMode) {
            return ActionResult.PASS;
        }
        PlayerInventory inv = player.getInventory();
        if (light(inv) < PRICE) {
            if (world instanceof ServerWorld w) {
                w.playSound(null, at.x, at.y, at.z, QuietThings.DIM, SoundCategory.PLAYERS, 0.7F, 1.0F);
            }
            return ActionResult.FAIL;
        }
        if (world instanceof ServerWorld w && player instanceof ServerPlayerEntity) {
            net.minecraft.item.Item what = held.getItem();
            int many = inv.count(what);
            com.windykindy49.dreamrift.core.Slumber.later(() -> {
                if (inv.count(what) < many) {
                    pay(inv, PRICE);
                    w.playSound(null, at.x, at.y, at.z, QuietThings.LIT, SoundCategory.PLAYERS, 0.8F, 1.0F);
                    w.spawnParticles(QuietThings.MOON, at.x, at.y + 0.5, at.z, 18, 0.35, 0.5, 0.35, 0.02);
                }
            });
        }
        return ActionResult.PASS;
    }

    /** Whether one that lives is one of them: whatever has the name of a thing that is. */
    public static boolean is(Entity e) {
        return e instanceof LivingEntity && Registries.ITEM.getOrEmpty(Registries.ENTITY_TYPE.getId(e.getType())).map(i -> new ItemStack(i).isIn(QuietThings.GUARDS)).orElse(false) || e.getType().isIn(QuietThings.GUARD_FOLK);
    }

    /** Whoever is of this chapter and has something to do by night: they do not nod off as other beasts do. */
    public static boolean wakeful(Entity e) {
        return e instanceof com.windykindy49.dreamrift.quiet.guards.WatchCatEntity || e instanceof com.windykindy49.dreamrift.quiet.guards.PlushEntity || e instanceof com.windykindy49.dreamrift.quiet.entity.RushCatEntity || e instanceof com.windykindy49.dreamrift.quiet.entity.DawnChickEntity
            || e instanceof com.windykindy49.dreamrift.quiet.entity.WatchmanEntity;
    }

    /** A drop of moonlight is held out to one of them. */
    static boolean mends(ServerPlayerEntity by, LivingEntity guard, ItemStack light) {
        if (guard.getHealth() >= guard.getMaxHealth()) {
            return false;
        }
        guard.heal((float)MENDS);
        light.decrement(1);
        ServerWorld w = by.getServerWorld();
        w.playSound(null, guard.getBlockPos(), QuietThings.LIT, SoundCategory.PLAYERS, 0.5F, 1.3F);
        w.spawnParticles(QuietThings.MOON, guard.getX(), guard.getBodyY(0.6), guard.getZ(), 8, 0.3, 0.4, 0.3, 0.02);
        return true;
    }
}
