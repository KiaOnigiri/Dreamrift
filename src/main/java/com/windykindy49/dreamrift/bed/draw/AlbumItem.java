package com.windykindy49.dreamrift.bed.draw;

import com.windykindy49.dreamrift.bed.BedSounds;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtByteArray;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/** The album: eight leaves to draw on. A leaf can be torn out, and then it is a thing of its own; there is always another under it. */
public final class AlbumItem extends Item {
    public static final int LEAVES = 8;

    public AlbumItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (user instanceof ServerPlayerEntity player) {
            DrawNet.open(player, hand);
            world.playSound(null, player.getBlockPos(), BedSounds.PAPER, SoundCategory.PLAYERS, 0.7F, 1.0F);
        }
        return TypedActionResult.success(stack, world.isClient());
    }

    public static byte[] leaf(ItemStack album, int n) {
        NbtList l = album.hasNbt() ? album.getNbt().getList("leaves", NbtElement.BYTE_ARRAY_TYPE) : new NbtList();
        return n < l.size() && l.get(n) instanceof NbtByteArray b && b.getByteArray().length == Leaf.DOTS ? b.getByteArray() : Leaf.blank();
    }

    public static void leaf(ItemStack album, int n, byte[] leaf) {
        NbtList l = album.getOrCreateNbt().getList("leaves", NbtElement.BYTE_ARRAY_TYPE);
        while (l.size() <= n) {
            l.add(new NbtByteArray(Leaf.blank()));
        }
        l.set(n, new NbtByteArray(Leaf.clean(leaf)));
        album.getNbt().put("leaves", l);
    }

    @Override
    public boolean allowNbtUpdateAnimation(PlayerEntity player, Hand hand, ItemStack old, ItemStack now) {
        return false;
    }
}
