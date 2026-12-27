package com.windykindy49.dreamrift.bed.draw;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.bed.BedNet;
import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.block.BedThings;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.night.BedLearn;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;

/** What the album says to the server and hears from it. */
public final class DrawNet {
    /** The album lies open (server to client): the hand it is in, and which waxes one has. */
    public static final Identifier OPEN = Dreamrift.id("bed_album_open");
    /** A leaf as it was left (client to server); and, when it is to be torn out, that too. */
    public static final Identifier LEAF = Dreamrift.id("bed_album_leaf");

    private DrawNet() {
    }

    public static void initServer() {
        ServerPlayNetworking.registerGlobalReceiver(LEAF, (server, player, handler, buf, sender) -> {
            Hand hand = buf.readBoolean() ? Hand.MAIN_HAND : Hand.OFF_HAND;
            int n = buf.readVarInt();
            boolean tear = buf.readBoolean();
            byte[] leaf = buf.readByteArray(Leaf.DOTS);
            server.execute(() -> left(player, hand, n, tear, leaf));
        });
    }

    public static void left(ServerPlayerEntity player, Hand hand, int n, boolean tear, byte[] leaf) {
        ItemStack album = player.getStackInHand(hand);
        if (!album.isOf(BedItems.ALBUM) || n < 0 || n >= AlbumItem.LEAVES || leaf.length != Leaf.DOTS) {
            return;
        }
        // a colour one has no wax of cannot have been drawn with: what of it is new on the leaf is left out
        byte[] was = AlbumItem.leaf(album, n), now = Leaf.clean(leaf);
        int has = waxes(player);
        for (int i = 0; i < now.length; i++) {
            if (now[i] != was[i] && now[i] > 0 && (has >> now[i] & 1) == 0) {
                now[i] = was[i];
            }
        }
        if (tear && !Leaf.empty(now)) {
            AlbumItem.leaf(album, n, Leaf.blank());
            BedThings.give(player, DrawingItem.of(now, player.getGameProfile().getName()));
            player.getWorld().playSound(null, player.getBlockPos(), BedSounds.PAPER, SoundCategory.PLAYERS, 0.9F, 1.3F);
            BedLearn.learn(player, "bed_album");
        } else {
            AlbumItem.leaf(album, n, now);
        }
    }

    /** Which waxes this one has: bit n for the wax that is n on a leaf. All of them in creative play. */
    public static int waxes(ServerPlayerEntity player) {
        int has = 0;
        for (CrayonItem.Wax w : CrayonItem.Wax.values()) {
            if (player.isCreative() || player.getInventory().containsAny(s -> s.isOf(BedItems.CRAYONS[w.ordinal()]))) {
                has |= 1 << w.ordinal() + 1;
            }
        }
        return has;
    }

    static void open(ServerPlayerEntity player, Hand hand) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBoolean(hand == Hand.MAIN_HAND);
        buf.writeVarInt(waxes(player));
        buf.writeVarInt(com.windykindy49.dreamrift.bed.other.Stickers.all(com.windykindy49.dreamrift.core.DreamerState.of(player)));
        BedNet.send(player, OPEN, buf);
    }
}
