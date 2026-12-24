package com.windykindy49.dreamrift.item;

import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.List;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/**
 * A vial of dreams. Dreams melt on waking; the vial is the only thing that carries them out. In a dream, using it draws in the dreams
 * one holds. Awake, using it pours them out again as something that lasts.
 */
public class DreamVialItem extends Item {
    public static int CAPACITY = 64, DEEP = 96;

    public static boolean deep(ItemStack stack) {
        return stack.hasNbt() && stack.getNbt().getBoolean("Deep");
    }

    /** How many dreams this vial holds. */
    public static int capacity(ItemStack stack) {
        return deep(stack) ? DEEP : CAPACITY;
    }
    public static int POUR = 16;

    public DreamVialItem(Settings settings) {
        super(settings);
    }

    public static int dreams(ItemStack stack) {
        return stack.hasNbt() ? stack.getNbt().getInt("Dreams") : 0;
    }

    public static void setDreams(ItemStack stack, int dreams) {
        stack.getOrCreateNbt().putInt("Dreams", Math.max(0, Math.min(capacity(stack), dreams)));
    }

    public static int fresh(ItemStack stack) {
        return stack.hasNbt() ? stack.getNbt().getInt("Fresh") : 0;
    }

    /** Called when the vial goes into a dream with its owner. */
    public static void startSleep(ItemStack stack) {
        if (stack.getItem() instanceof DreamVialItem) {
            stack.getOrCreateNbt().putInt("Fresh", 0);
        }
    }

    /** Called on waking. Dying in a dream or falling out of it takes away what was gathered during that sleep, vial or no vial. */
    public static void endSleep(ItemStack stack, boolean lost) {
        endSleep(stack, lost, false);
    }

    /** The sleep is over. If it ended badly, what went into the vial during it is gone: all of it, or the smaller half. */
    public static void endSleep(ItemStack stack, boolean lost, boolean half) {
        if (lost) {
            setDreams(stack, dreams(stack) - fresh(stack) + (half ? fresh(stack) / 2 : 0));
        }
        if (stack.hasNbt()) {
            stack.getNbt().remove("Fresh");
        }
    }

    /** Puts up to {@code count} dreams in; returns how many went in. */
    public static int fill(ItemStack stack, int count) {
        int room = capacity(stack) - dreams(stack);
        int in = Math.min(room, count);
        if (in > 0) {
            setDreams(stack, dreams(stack) + in);
            stack.getNbt().putInt("Fresh", fresh(stack) + in);
        }
        return in;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack vial = user.getStackInHand(hand);
        if (world.isClient()) {
            return TypedActionResult.success(vial);
        }
        PlayerInventory inv = user.getInventory();
        if (DreamWorld.isDreamWorld(world) || com.windykindy49.dreamrift.plane.Plane.is(world)) {
            int taken = 0;
            // in the hands of one who has the second star of the Interpreter a vial grows deep, and stays so
            if (!deep(vial) && com.windykindy49.dreamrift.core.Stars.has(user, "interpreter", 2)) {
                vial.getOrCreateNbt().putBoolean("Deep", true);
            }
            for (int i = 0; i < inv.size() && dreams(vial) < capacity(vial); i++) {
                ItemStack stack = inv.getStack(i);
                if (stack.isOf(ModItems.DREAM)) {
                    int in = fill(vial, stack.getCount());
                    stack.decrement(in);
                    taken += in;
                }
            }
            if (taken > 0) {
                world.playSound(null, user.getBlockPos(), ModSounds.VIAL_FILL, SoundCategory.PLAYERS, 0.8F, 1.0F);
                user.sendMessage(Text.translatable("message.dreamrift.vial", dreams(vial), capacity(vial)), true);
                return TypedActionResult.success(vial);
            }
            return TypedActionResult.pass(vial);
        }
        int have = dreams(vial);
        if (have == 0) {
            return TypedActionResult.pass(vial);
        }
        int out = user.isSneaking() ? have : Math.min(have, POUR);
        setDreams(vial, have - out);
        ItemStack dreams = new ItemStack(ModItems.DREAM, out);
        if (!inv.insertStack(dreams)) {
            user.dropItem(dreams, false);
        }
        world.playSound(null, user.getBlockPos(), ModSounds.VIAL_POUR, SoundCategory.PLAYERS, 0.8F, 1.0F);
        return TypedActionResult.success(vial);
    }

    @Override
    public boolean isItemBarVisible(ItemStack stack) {
        return dreams(stack) > 0;
    }

    @Override
    public int getItemBarStep(ItemStack stack) {
        return Math.round(13.0F * dreams(stack) / capacity(stack));
    }

    @Override
    public int getItemBarColor(ItemStack stack) {
        return 0xF2C94C;
    }

    @Override
    public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.translatable("tooltip.dreamrift.vial", dreams(stack), capacity(stack)).formatted(Formatting.GOLD));
    }
}
