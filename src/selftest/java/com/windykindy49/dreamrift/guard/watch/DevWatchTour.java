package com.windykindy49.dreamrift.guard.watch;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

/** The owl and the hollow guard, set out by a player who has a game of their own: for the tours. Never shipped. */
public final class DevWatchTour {
    private DevWatchTour() {
    }

    public static void owl(ServerPlayerEntity p, BlockPos at) {
        p.setStackInHand(Hand.MAIN_HAND, new ItemStack(Watch.STONE_OWL_ITEM));
        WatchTest1.click(p, at.down(), Direction.UP);
    }

    public static void hollow(ServerPlayerEntity p, double x, double y, double z, Item weapon) {
        ServerWorld w = p.getServerWorld();
        ArmorStandEntity s = EntityType.ARMOR_STAND.create(w);
        s.refreshPositionAndAngles(x, y, z, 0.0F, 0.0F);
        s.equipStack(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));
        s.equipStack(EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS));
        s.equipStack(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
        s.equipStack(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
        s.equipStack(EquipmentSlot.MAINHAND, new ItemStack(weapon));
        w.spawnEntity(s);
        p.setStackInHand(Hand.MAIN_HAND, new ItemStack(Watch.WATCH_CANDLE));
        WatchTest2.touch(p, s);
        p.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
    }
}
