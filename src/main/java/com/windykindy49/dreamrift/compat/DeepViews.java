package com.windykindy49.dreamrift.compat;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.Diver;
import com.windykindy49.dreamrift.deep.Ferry;
import com.windykindy49.dreamrift.deep.entity.GoldfishEntity;
import com.windykindy49.dreamrift.deep.wakeful.Wake;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

/** What there is to see of deep sleep in the mods that show recipes: what the ferrywoman trades, what she rivets to the bell and for what, what the photographer's table does, what the goldfish has, and what the pearl table wakes. */
final class DeepViews {
    private DeepViews() {
    }

    static void add(List<Views.View> out) {
        for (int i = 0; i < Ferry.TRADES.length; i++) {
            Ferry.Trade trade = Ferry.TRADES[i];
            out.add(new Views.View(Dreamrift.id("viewer/deep_ferry_" + i), Views.Kind.DEEP_FERRY, each(trade.in()), List.of(trade.out().copy()), List.of(Text.translatable("viewer.dreamrift.deep_ferry.note"))));
        }
        for (Ferry.Part part : Ferry.PARTS) {
            List<Text> notes = new ArrayList<>();
            notes.add(Text.translatable("part.dreamrift.deep." + part.id()));
            if (!part.id().startsWith("hull")) {
                notes.add(Text.translatable("part.dreamrift.deep." + part.id() + ".tip"));   // (a hull says in its name how deep it goes)
            }
            if (part.after() >= 0) {
                notes.add(Text.translatable("screen.dreamrift.deep_ferry.after." + part.after()));
            }
            if (part.needs() != 0) {
                notes.add(Text.translatable("screen.dreamrift.deep_ferry.after_part", Text.translatable("part.dreamrift.deep." + Ferry.part(part.needs()).id())));
            }
            // it comes out as no thing one could hold, it is on the bell from then on: ViewDraw.part draws it
            out.add(new Views.View(Dreamrift.id("viewer/deep_bell_" + part.id()), Views.Kind.DEEP_BELL, each(part.cost()), List.of(), notes));
        }
        ItemStack faded = new ItemStack(DeepThings.PHOTO), fresh = new ItemStack(DeepThings.PHOTO);
        faded.getOrCreateNbt().putInt("Faded", Diver.PHOTO_HOLDS);
        out.add(new Views.View(Dreamrift.id("viewer/deep_photo_fresh"), Views.Kind.DEEP_PHOTO_TABLE, List.of(List.of(faded), List.of(new ItemStack(DeepThings.PEARL))), List.of(fresh),
            List.of(Text.translatable("viewer.dreamrift.deep_photo_table.fresh"))));
        out.add(new Views.View(Dreamrift.id("viewer/deep_photo_second"), Views.Kind.DEEP_PHOTO_TABLE, List.of(List.of(fresh.copy()), List.of(new ItemStack(Items.PAPER))), List.of(new ItemStack(DeepThings.PHOTO, 2)),
            List.of(Text.translatable("viewer.dreamrift.deep_photo_table.second"))));
        for (int i = 0; i < GoldfishEntity.SELLS.length; i++) {
            Ferry.Trade trade = GoldfishEntity.SELLS[i];
            out.add(new Views.View(Dreamrift.id("viewer/deep_goldfish_" + i), Views.Kind.DEEP_GOLDFISH, each(trade.in()), List.of(trade.out().copy()), List.of(Text.translatable("viewer.dreamrift.deep_goldfish.note", Deep.LAYER * (Deep.LAYERS - 1), Deep.END))));
        }
        // what can be woken: a thing of each sort stands for the rest
        List<ItemStack> asleep = new ArrayList<>(), awake = new ArrayList<>();
        for (Item one : new Item[]{Items.IRON_SWORD, Items.IRON_AXE, Items.IRON_PICKAXE, Items.IRON_SHOVEL, Items.IRON_HOE, Items.BOW, Items.CROSSBOW, Items.TRIDENT, Items.SHIELD, Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS,
            Items.IRON_BOOTS, Items.ELYTRA, Items.FISHING_ROD, ModItems.LULLABY_FLUTE}) {
            ItemStack stack = new ItemStack(one);
            if (Wake.can(stack)) {
                asleep.add(stack);
                awake.add(Wake.shown(stack));
            }
        }
        out.add(new Views.View(Dreamrift.id("viewer/deep_pearl_table"), Views.Kind.DEEP_PEARL_TABLE, List.of(asleep, List.of(new ItemStack(DeepThings.PEARL, Math.max(1, Wake.PEARLS)))), awake,
            List.of(Text.translatable("viewer.dreamrift.deep_pearl_table.note"))));
    }

    private static List<List<ItemStack>> each(ItemStack[] things) {
        List<List<ItemStack>> in = new ArrayList<>();
        for (ItemStack s : things) {
            in.add(List.of(s.copy()));
        }
        return in;
    }
}
