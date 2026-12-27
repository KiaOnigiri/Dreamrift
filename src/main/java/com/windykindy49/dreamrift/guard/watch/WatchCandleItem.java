package com.windykindy49.dreamrift.guard.watch;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.MathHelper;

/** A candle to keep watch by. Most are whole. One that has been put out before its time, and has come back to a pocket, is no longer than what is left of it. */
public class WatchCandleItem extends Item {
    private static final String WAX = "Wax";
    /** What is shorter than this, in ticks, is no candle any more but a drop of wax. */
    private static final int DROP = 400;

    public WatchCandleItem(Settings settings) {
        super(settings);
    }

    /** For how long there is wax in it, in ticks. */
    public static int wax(ItemStack stack) {
        NbtCompound n = stack.getNbt();
        return n != null && n.contains(WAX) ? MathHelper.clamp(n.getInt(WAX), 1, HollowGuardEntity.BURNS) : HollowGuardEntity.BURNS;
    }

    /** A candle with so much left in it: a whole one, a part of one, or none at all. */
    static ItemStack of(int wax) {
        if (wax < Math.min(DROP, HollowGuardEntity.BURNS)) {
            return ItemStack.EMPTY;
        }
        ItemStack s = new ItemStack(Watch.WATCH_CANDLE);
        if (wax < HollowGuardEntity.BURNS) {
            s.getOrCreateNbt().putInt(WAX, wax);
        }
        return s;
    }

    /** How much of it has burnt away, 0 to 1. */
    public static float burnt(ItemStack stack) {
        return 1.0F - wax(stack) / (float)HollowGuardEntity.BURNS;
    }

    @Override
    public boolean isItemBarVisible(ItemStack stack) {
        return burnt(stack) > 0.0F;
    }

    @Override
    public int getItemBarStep(ItemStack stack) {
        return MathHelper.clamp(Math.round(13.0F * (1.0F - burnt(stack))), 1, 13);
    }

    @Override
    public int getItemBarColor(ItemStack stack) {
        return 0xF0C878;
    }
}
