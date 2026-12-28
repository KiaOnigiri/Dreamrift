package com.windykindy49.dreamrift.bed.other;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.Gifts;
import com.windykindy49.dreamrift.bed.block.BedThings;
import com.windykindy49.dreamrift.bed.entity.BedEntities;
import com.windykindy49.dreamrift.bed.entity.StickerEntity;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.night.BedLearn;
import com.windykindy49.dreamrift.bed.room.Dread;
import com.windykindy49.dreamrift.bed.room.Theme;
import com.windykindy49.dreamrift.core.Dreamer;
import java.util.List;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.StackReference;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Equipment;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.ClickType;
import net.minecraft.util.math.Vec3d;

/** Twenty-four stickers: one for each thing another child may be about and be afraid of, one for each book, and one for a friend whose night one has watched through with them. */
public final class Stickers {
    public static final int MANY = 24, BOOK = 20, FRIEND = 23, A_PIECE = 3;
    private static final String KEY = "Sticker", ON = "BedStickers";

    private Stickers() {
    }

    public static int of(Theme t, Dread d) {
        return t.ordinal() * 4 + d.ordinal();
    }

    /** What it is called in the game's files. */
    public static String id(int n) {
        return n >= FRIEND ? "friend" : n >= BOOK ? "book" + (n - BOOK + 1) : Theme.of(n / 4).id + "_" + Dread.of(n % 4).id;
    }

    public static ItemStack stack(int n) {
        ItemStack s = new ItemStack(BedItems.STICKER);
        s.getOrCreateNbt().putInt(KEY, n);
        return s;
    }

    public static int which(ItemStack s) {
        return s.hasNbt() ? Math.max(0, Math.min(MANY - 1, s.getNbt().getInt(KEY))) : 0;
    }

    public static int all(Dreamer d) {
        return d.memory.getInt("bed_stickers");
    }

    public static boolean has(Dreamer d, int n) {
        return (all(d) & 1 << n) != 0;
    }

    /** One more, in the morning. */
    public static void give(ServerPlayerEntity player, Dreamer d, int n) {
        boolean first = !has(d, n);
        d.memory.putInt("bed_stickers", all(d) | 1 << n);
        if (first || n < BOOK) {
            Gifts.wait(d, stack(n));
        }
        BedLearn.learn(player, "bed_stickers");
        if (Integer.bitCount(all(d)) >= MANY) {
            BedLearn.grant(player, "bed_all_stickers");
        }
    }

    // ------------------------------------------------------------------ on what one wears
    public static int[] on(ItemStack armour) {
        NbtCompound n = armour.getNbt();
        return n == null ? new int[0] : n.getIntArray(ON);
    }

    /** Whether something is worn, and so can have stickers on it. */
    public static boolean takes(ItemStack s) {
        return s.getItem() instanceof ArmorItem || s.getItem() instanceof Equipment e && e.getSlotType().isArmorSlot();
    }

    /** (One thing at a time: on a pile of pumpkins one sticker would be on each of them.) */
    static boolean stick(ItemStack armour, int n) {
        int[] had = on(armour);
        if (!takes(armour) || armour.getCount() != 1 || had.length >= A_PIECE) {
            return false;
        }
        int[] now = java.util.Arrays.copyOf(had, had.length + 1);
        now[had.length] = n;
        armour.getOrCreateNbt().putIntArray(ON, now);
        return true;
    }

    /** The last one that was stuck on comes off again. */
    static ItemStack peel(ItemStack armour) {
        int[] had = on(armour);
        if (had.length == 0 || armour.getCount() != 1) {
            return ItemStack.EMPTY;
        }
        int n = had[had.length - 1];
        if (had.length == 1) {
            armour.removeSubNbt(ON);
        } else {
            armour.getOrCreateNbt().putIntArray(ON, java.util.Arrays.copyOf(had, had.length - 1));
        }
        return stack(n);
    }

    /** What is written under the name of a thing that has some on it. */
    public static void words(ItemStack s, List<Text> lines) {
        for (int n : on(s)) {
            lines.add(Math.min(1, lines.size()), Text.translatable("item.dreamrift.bed_sticker.on", Text.translatable("bed.sticker." + id(n))).formatted(net.minecraft.util.Formatting.GRAY));
        }
    }

    // ------------------------------------------------------------------ the thing itself
    /** A sticker. It is stuck on whatever one looks at; with the right button on something that is worn it goes on that, and on a sheet of its own kind that takes one off again. */
    public static final class StickerItem extends Item {
        public StickerItem(Settings settings) {
            super(settings);
        }

        @Override
        public Text getName(ItemStack stack) {
            return Text.translatable("item.dreamrift.bed_sticker.of", Text.translatable("bed.sticker." + id(which(stack))));
        }

        @Override
        public ActionResult useOnBlock(ItemUsageContext c) {
            if (c.getWorld().getBlockState(c.getBlockPos()).getOutlineShape(c.getWorld(), c.getBlockPos()).isEmpty()) {
                return ActionResult.PASS;
            }
            if (c.getWorld() instanceof ServerWorld world) {
                if (c.getPlayer() != null && !com.windykindy49.dreamrift.bed.Rooms.is(world) && (!world.canPlayerModifyAt(c.getPlayer(), c.getBlockPos()) || !c.getPlayer().canModifyBlocks())) {
                    return ActionResult.FAIL;
                }
                Vec3d at = c.getHitPos();
                StickerEntity s = new StickerEntity(BedEntities.STICKER, world);
                s.stick(which(c.getStack()), c.getBlockPos(), c.getSide(), at, (world.random.nextFloat() - 0.5F) * 26.0F, c.getPlayer() == null ? 0.0F : c.getPlayer().getYaw());
                world.spawnEntity(s);
                world.playSound(null, at.x, at.y, at.z, BedSounds.STICKER_ON, SoundCategory.PLAYERS, 0.8F, 0.95F + world.random.nextFloat() * 0.1F);
                c.getStack().decrement(1);
            }
            return ActionResult.success(c.getWorld().isClient());
        }

        /** The sticker is held by the cursor, and something worn lies under it. */
        @Override
        public boolean onStackClicked(ItemStack stack, Slot slot, ClickType click, PlayerEntity player) {
            if (click != ClickType.RIGHT || !slot.canTakePartial(player) || !stick(slot.getStack(), which(stack))) {
                return false;
            }
            slot.markDirty();
            stack.decrement(1);
            player.playSound(BedSounds.STICKER_ON, 0.7F, 1.1F);
            return true;
        }

        /** Something worn is held by the cursor, over a sticker that lies there: the last that is on it comes off, on to this one. */
        @Override
        public boolean onClicked(ItemStack stack, ItemStack other, Slot slot, ClickType click, PlayerEntity player, StackReference cursor) {
            ItemStack off = click == ClickType.RIGHT ? peel(other) : ItemStack.EMPTY;
            if (off.isEmpty()) {
                return false;
            }
            BedThings.give(player, off);
            player.playSound(BedSounds.STICKER_OFF, 0.7F, 1.0F);
            return true;
        }

        @Override
        public void appendTooltip(ItemStack stack, net.minecraft.world.World world, List<Text> lines, TooltipContext context) {
            lines.add(Text.translatable("item.dreamrift.bed_sticker.for." + (which(stack) >= FRIEND ? "friend" : which(stack) >= BOOK ? "book" : "room")).formatted(net.minecraft.util.Formatting.GRAY));
        }
    }
}
