package com.windykindy49.dreamrift.compat.rei;

import com.windykindy49.dreamrift.compat.ViewDraw;
import com.windykindy49.dreamrift.compat.Views;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import me.shedaniel.math.Point;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.REIRuntime;
import me.shedaniel.rei.api.client.gui.Renderer;
import me.shedaniel.rei.api.client.gui.widgets.Widget;
import me.shedaniel.rei.api.client.gui.widgets.Widgets;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.display.DisplayCategory;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.basic.BasicDisplay;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.entry.comparison.ItemComparatorRegistry;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import me.shedaniel.rei.api.common.util.EntryStacks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** For REI: what the stations of the mod make, the pairings of the forge and the recipes the game cannot show of itself, each kind a category. */
public class DreamriftRei implements REIClientPlugin {
    private static CategoryIdentifier<Shown> id(Views.Kind kind) {
        return CategoryIdentifier.of(kind.id());
    }

    @Override
    public void registerItemComparators(ItemComparatorRegistry registry) {
        // an essence of a cow's dream is not an essence of a spider's
        registry.registerNbt(ModItems.DREAM_ESSENCE, ModItems.DREAM_FRAGMENT, com.windykindy49.dreamrift.bed.item.BedItems.SOCK, com.windykindy49.dreamrift.bed.item.BedItems.STICKER, com.windykindy49.dreamrift.quiet.QuietThings.UNFADING_ITEM);
    }

    @Override
    public void registerCategories(CategoryRegistry registry) {
        for (Views.Kind kind : Views.Kind.values()) {
            registry.add(new Category(kind));
            if (!kind.station().isEmpty()) {
                registry.addWorkstations(id(kind), EntryStacks.of(kind.station()));
            }
        }
    }

    @Override
    public void registerDisplays(DisplayRegistry registry) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) {
            return;
        }
        for (Views.View view : Views.all(client.world.getRecipeManager())) {
            registry.add(new Shown(view));
        }
    }

    private static List<EntryIngredient> in(Views.View view) {
        List<EntryIngredient> out = new ArrayList<>();
        for (List<ItemStack> one : view.in()) {
            out.add(EntryIngredients.ofItemStacks(one));
        }
        return out;
    }

    private static final class Shown extends BasicDisplay {
        private final Views.View view;

        private Shown(Views.View view) {
            super(in(view), List.of(EntryIngredients.ofItemStacks(view.out())));
            this.view = view;
        }

        @Override
        public CategoryIdentifier<?> getCategoryIdentifier() {
            return id(this.view.kind());
        }

        @Override
        public Optional<Identifier> getDisplayLocation() {
            return Optional.of(this.view.id());
        }
    }

    private static final class Category implements DisplayCategory<Shown> {
        private final Views.Kind kind;

        private Category(Views.Kind kind) {
            this.kind = kind;
        }

        @Override
        public CategoryIdentifier<? extends Shown> getCategoryIdentifier() {
            return id(this.kind);
        }

        @Override
        public Text getTitle() {
            return this.kind.title();
        }

        @Override
        public Renderer getIcon() {
            return EntryStacks.of(this.kind.icon());
        }

        @Override
        public int getDisplayWidth(Shown display) {
            return Views.WIDTH + 10;
        }

        @Override
        public int getDisplayHeight() {
            return Views.HEIGHT + 10;
        }

        @Override
        public List<Widget> setupDisplay(Shown display, Rectangle bounds) {
            int x = bounds.x + 5, y = bounds.y + 5;
            List<Widget> widgets = new ArrayList<>();
            widgets.add(Widgets.createRecipeBase(bounds));
            List<EntryIngredient> in = display.getInputEntries();
            for (int i = 0; i < Views.COLUMNS * 2; i++) {
                widgets.add(Widgets.createSlot(new Point(x + Views.inX(i) + 1, y + Views.inY(i) + 1)).entries(i < in.size() ? in.get(i) : EntryIngredient.empty()).markInput());
            }
            widgets.add(Widgets.createArrow(new Point(x + Views.ARROW_X, y + Views.ARROW_Y)));
            widgets.add(Widgets.createResultSlotBackground(new Point(x + Views.OUT_X + 1, y + Views.OUT_Y + 1)));
            widgets.add(Widgets.createSlot(new Point(x + Views.OUT_X + 1, y + Views.OUT_Y + 1)).entries(display.getOutputEntries().get(0)).disableBackground().markOutput());
            widgets.add(Widgets.createDrawableWidget((context, mouseX, mouseY, delta) -> {
                ViewDraw.part(context, display.view, x + Views.OUT_X + 1, y + Views.OUT_Y + 1);
                ViewDraw.notes(context, display.view, x, y, REIRuntime.getInstance().isDarkThemeEnabled() ? 0xFFBBBBBB : 0xFF404040);
            }));
            if (ViewDraw.cut(display.view)) {
                widgets.add(Widgets.createTooltip(new Rectangle(x, y + Views.NOTES_Y, Views.WIDTH, Views.HEIGHT - Views.NOTES_Y), display.view.notes()));
            }
            return widgets;
        }
    }
}
