package com.windykindy49.dreamrift.compat;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.Diver;
import com.windykindy49.dreamrift.deep.Ferry;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

/** What there is to see of deep sleep in the mods that show recipes: what the ferrywoman trades, what she rivets to the bell and for what, and what the photographer's table does. */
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
    }

    private static List<List<ItemStack>> each(ItemStack[] things) {
        List<List<ItemStack>> in = new ArrayList<>();
        for (ItemStack s : things) {
            in.add(List.of(s.copy()));
        }
        return in;
    }
}
