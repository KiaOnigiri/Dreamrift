package com.windykindy49.dreamrift.quiet;

import com.windykindy49.dreamrift.Dreamrift;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.RangedWeaponItem;
import net.minecraft.item.ShieldItem;
import net.minecraft.item.ToolItem;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

/**
 * What one has on one on the island: a picture of all that is in one's real pockets, as far as it is only what it is. A thing that leads somewhere else (to a store kept with the world, to
 * another sleep) stays on the chair with the body. Of the picture nothing is left in the morning, and of the things themselves nothing is gone.
 */
final class Pockets {
    private Pockets() {
    }

    /** Whether a thing comes along. */
    static boolean comes(ItemStack s) {
        if (s.isEmpty() || s.isIn(QuietThings.GUARDS) || s.isIn(QuietThings.BRINGS)) {
            return true;
        }
        Identifier id = Registries.ITEM.getId(s.getItem());
        if (id.getNamespace().equals(Dreamrift.ID)) {
            return s.getItem() instanceof ToolItem || s.getItem() instanceof ArmorItem;
        }
        if (s.getItem() instanceof FilledMapItem || s.isOf(Items.ENDER_CHEST)) {
            return false;
        }
        if (id.getNamespace().equals("minecraft")) {
            return true;
        }
        if (s.getItem() instanceof BlockItem b) {
            return !(b.getBlock() instanceof BlockEntityProvider) || b.getBlock() instanceof ShulkerBoxBlock;
        }
        return s.getItem() instanceof ToolItem || s.getItem() instanceof ArmorItem || s.getItem() instanceof RangedWeaponItem || s.getItem() instanceof ShieldItem || s.isFood();
    }

    /** Somebody has come: with all that comes along, with the pillow off their chair in their hands, and a little moonlight. */
    static void fill(ServerPlayerEntity p) {
        PlayerInventory inv = p.getInventory();
        for (int i = 0; i < inv.size(); i++) {
            ItemStack was = inv.getStack(i);
            inv.setStack(i, comes(was) ? was.copy() : ItemStack.EMPTY);
        }
        int hand = inv.selectedSlot;
        for (int i = 0; i < 9 && !inv.getStack(hand).isEmpty(); i++) {
            hand = i;
        }
        ItemStack held = inv.getStack(hand).isEmpty() ? ItemStack.EMPTY : inv.getStack(hand = inv.selectedSlot);
        inv.setStack(hand, new ItemStack(QuietThings.PILLOW));
        inv.selectedSlot = hand;
        p.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.UpdateSelectedSlotS2CPacket(hand));
        // (what was in that hand goes into any other pocket; if there is none, it is only a picture that is lost)
        if (!held.isEmpty()) {
            inv.insertStack(held);
        }
        inv.insertStack(new ItemStack(QuietThings.MOONLIGHT, Math.max(1, Math.min(64, Duty.LIGHT))));
        p.playerScreenHandler.syncState();
    }

    /** Somebody has come again: with what they had when they were torn out of it, or got up, and nothing of it twice. */
    static void back(ServerPlayerEntity p, net.minecraft.nbt.NbtList had) {
        PlayerInventory inv = p.getInventory();
        inv.clear();
        inv.readNbt(had.copy());
        if (inv.count(QuietThings.PILLOW) == 0) {
            // (it has flown out of their hands, and nobody has caught it)
            inv.insertStack(new ItemStack(QuietThings.PILLOW));
        }
        p.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.UpdateSelectedSlotS2CPacket(inv.selectedSlot));
        p.playerScreenHandler.syncState();
    }
}
