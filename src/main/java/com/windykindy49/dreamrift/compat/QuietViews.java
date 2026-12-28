package com.windykindy49.dreamrift.compat;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.quiet.Payday;
import com.windykindy49.dreamrift.quiet.QuietGear;
import com.windykindy49.dreamrift.quiet.QuietThings;
import com.windykindy49.dreamrift.quiet.block.UnfadingCandleBlock;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;

/** What the quiet hour gives, for the mods that show recipes: what the Night Watchman has on his cart, what a thing has become that somebody has sat by till morning, and what they leave who have slept. */
final class QuietViews {
    private QuietViews() {
    }

    static void add(List<Views.View> out) {
        for (Payday.Good g : Payday.goods()) {
            List<Text> notes = new ArrayList<>();
            notes.add(Text.translatable("viewer.dreamrift.quiet_watchman"));
            if (g.watches() > 0) {
                notes.add(Text.translatable("viewer.dreamrift.quiet_watchman.after", g.watches()));
            }
            out.add(new Views.View(Dreamrift.id("viewer/watchman_" + Registries.ITEM.getId(g.what().get(0).getItem()).getPath()), Views.Kind.QUIET_WATCHMAN, List.of(List.of(new ItemStack(QuietGear.HOUR, g.hours()))), g.what(), notes));
        }
        List<ItemStack> chair = List.of(new ItemStack(QuietThings.CHAIR_ITEM)), candles = new ArrayList<>(List.of(new ItemStack(Blocks.CANDLE))), unfading = new ArrayList<>(List.of(UnfadingCandleBlock.stack(0, 1)));
        for (DyeColor c : DyeColor.values()) {
            candles.add(new ItemStack(Registries.BLOCK.get(new Identifier(c.getName() + "_candle"))));
            unfading.add(UnfadingCandleBlock.stack(c.getId() + 1, 1));
        }
        out.add(new Views.View(Dreamrift.id("viewer/watched_candle"), Views.Kind.QUIET_WATCH, List.of(chair, candles), unfading, List.of(Text.translatable("viewer.dreamrift.quiet_watch.candle"))));
        gift(out, "child", QuietGear.RATTLE);
        gift(out, "smith", QuietGear.FELT);
        gift(out, "cat", QuietThings.CAT_POST_ITEM);
        gift(out, "golem", QuietThings.PLUSH_ITEM);
        gift(out, "warden", com.windykindy49.dreamrift.quiet.QuietMore.HEART_ITEM);
        gift(out, "sack", com.windykindy49.dreamrift.registry.ModItems.DREAM);
        gift(out, "cockerel", QuietThings.EGG_ITEM);
    }

    private static void gift(List<Views.View> out, String of, Item what) {
        out.add(new Views.View(Dreamrift.id("viewer/watched_" + of), Views.Kind.QUIET_WATCH, List.of(List.of(new ItemStack(QuietThings.CHAIR_ITEM))), List.of(new ItemStack(what)), List.of(Text.translatable("viewer.dreamrift.quiet_watch." + of))));
    }
}
