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
import net.minecraft.registry.tag.ItemTags;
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

    /**
     * Whether a thing does there what it does: whatever comes along, what one is given there, and what can be taken up there and set down again. Anything else one may find in a bag or a chest there is only a picture of
     * itself: what it would do would be done for good, or to what is kept elsewhere.
     */
    static boolean works(ItemStack s) {
        return comes(s) || s.isOf(QuietThings.PILLOW) || s.isOf(QuietThings.MOONLIGHT) || loot(s) || s.getItem() instanceof BlockItem b && b.getBlock().getDefaultState().isIn(Firm.SETS);
    }

    /** What a thief has let fall there, and one carries back. */
    private static boolean loot(ItemStack s) {
        return s.isOf(QuietMore.EMBER) || s.isOf(QuietMore.SPOONFUL);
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
        // (what was in that hand goes into any other pocket)
        if (!held.isEmpty()) {
            gives(p, held);
        }
        gives(p, new ItemStack(QuietThings.MOONLIGHT, Math.max(1, Math.min(64, Duty.LIGHT))));
        p.playerScreenHandler.syncState();
    }

    /** Of what use something is there: 0 is what cannot even be set down, 1 whatever else one has about one, 2 what one can do with, and 3 what one goes there for. */
    private static int worth(ItemStack s) {
        if (s.isIn(QuietThings.GUARDS) || s.isIn(QuietThings.BRINGS) || s.isOf(QuietThings.PILLOW) || s.isOf(QuietThings.MOONLIGHT) || loot(s)) {
            return 3;
        }
        if (s.getItem() instanceof BlockItem b) {
            return b.getBlock().getDefaultState().isIn(Firm.SETS) || s.isOf(Items.ARMOR_STAND) ? 2 : 0;
        }
        return s.getItem() instanceof ToolItem || s.getItem() instanceof ArmorItem || s.getItem() instanceof RangedWeaponItem || s.getItem() instanceof ShieldItem || s.isFood()
            || s.isIn(Quiet.NOOSES) || s.isIn(ItemTags.ARROWS) || s.isOf(Items.BONE_MEAL) || s.isOf(Items.ARMOR_STAND) ? 2 : 1;
    }

    /** Something goes into their pockets there. If they are full, what is of the least use goes for it: it is only a picture that is lost. */
    static void gives(ServerPlayerEntity p, ItemStack what) {
        PlayerInventory inv = p.getInventory();
        inv.insertStack(what);
        if (what.isEmpty()) {
            return;
        }
        int at = -1, least = worth(what);
        for (int i = 0; i < inv.main.size(); i++) {
            int n = i == inv.selectedSlot ? 3 : worth(inv.main.get(i));
            if (n < least || n == least && at >= 0) {
                least = n;
                at = i;
            }
        }
        if (at >= 0) {
            inv.main.set(at, what.copy());
            what.setCount(0);
        }
    }

    /** Somebody has come again: with what they had when they were torn out of it, or got up, and nothing of it twice. */
    static void back(ServerPlayerEntity p, net.minecraft.nbt.NbtList had) {
        PlayerInventory inv = p.getInventory();
        inv.clear();
        inv.readNbt(had.copy());
        if (inv.count(QuietThings.PILLOW) == 0) {
            // (it has flown out of their hands, and nobody has caught it)
            gives(p, new ItemStack(QuietThings.PILLOW));
        }
        p.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.UpdateSelectedSlotS2CPacket(inv.selectedSlot));
        p.playerScreenHandler.syncState();
    }
}
