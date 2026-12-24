package com.windykindy49.dreamrift.waking;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/** The coin that stands on its edge. Tossed awake it falls on one side or the other; tossed in a dream it lands on its edge and stays so. */
public class WakingCoinItem extends Item {
    /** How long one waits before tossing it again, in ticks. */
    static final int REST = 30;

    public WakingCoinItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack coin = user.getStackInHand(hand);
        if (user instanceof ServerPlayerEntity player) {
            Coin.toss(player, coin);
            user.getItemCooldownManager().set(this, REST);
        }
        return TypedActionResult.success(coin, world.isClient());
    }
}
