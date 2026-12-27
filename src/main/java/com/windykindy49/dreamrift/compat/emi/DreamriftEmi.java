package com.windykindy49.dreamrift.compat.emi;

import com.windykindy49.dreamrift.compat.ViewDraw;
import com.windykindy49.dreamrift.compat.Views;
import com.windykindy49.dreamrift.registry.ModItems;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.Comparison;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.SlotWidget;
import dev.emi.emi.api.widget.WidgetHolder;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** For EMI: what the stations of the mod make, the pairings of the forge and the recipes the game cannot show of itself, each kind a category. */
public class DreamriftEmi implements EmiPlugin {
    private static final Map<Views.Kind, EmiRecipeCategory> CATEGORIES = new EnumMap<>(Views.Kind.class);

    @Override
    public void register(EmiRegistry registry) {
        // an essence of a cow's dream is not an essence of a spider's
        registry.setDefaultComparison(ModItems.DREAM_ESSENCE, Comparison.compareNbt());
        registry.setDefaultComparison(ModItems.DREAM_FRAGMENT, Comparison.compareNbt());
        registry.setDefaultComparison(com.windykindy49.dreamrift.bed.item.BedItems.SOCK, Comparison.compareNbt());
        registry.setDefaultComparison(com.windykindy49.dreamrift.bed.item.BedItems.STICKER, Comparison.compareNbt());
        registry.setDefaultComparison(com.windykindy49.dreamrift.quiet.QuietThings.UNFADING_ITEM, Comparison.compareNbt());
        CATEGORIES.clear();
        for (Views.Kind kind : Views.Kind.values()) {
            EmiRecipeCategory category = new EmiRecipeCategory(kind.id(), EmiStack.of(kind.icon())) {
                @Override
                public Text getName() {
                    return kind.title();
                }
            };
            CATEGORIES.put(kind, category);
            registry.addCategory(category);
            if (!kind.station().isEmpty()) {
                registry.addWorkstation(category, EmiStack.of(kind.station()));
            }
        }
        for (Views.View view : Views.all(registry.getRecipeManager())) {
            registry.addRecipe(new Shown(view));
        }
    }

    private static EmiIngredient of(List<ItemStack> stacks) {
        List<EmiStack> all = new ArrayList<>();
        for (ItemStack stack : stacks) {
            all.add(EmiStack.of(stack));
        }
        return EmiIngredient.of(all);
    }

    private static final class Shown implements EmiRecipe {
        private final Views.View view;
        private final List<EmiIngredient> in = new ArrayList<>();
        private final List<EmiStack> out = new ArrayList<>();

        private Shown(Views.View view) {
            this.view = view;
            for (List<ItemStack> one : view.in()) {
                this.in.add(of(one));
            }
            for (ItemStack stack : view.out()) {
                this.out.add(EmiStack.of(stack));
            }
        }

        @Override
        public EmiRecipeCategory getCategory() {
            return CATEGORIES.get(this.view.kind());
        }

        @Override
        public Identifier getId() {
            return new Identifier(this.view.id().getNamespace(), "/" + this.view.id().getPath());
        }

        @Override
        public List<EmiIngredient> getInputs() {
            return this.in;
        }

        @Override
        public List<EmiStack> getOutputs() {
            return this.out;
        }

        @Override
        public int getDisplayWidth() {
            return Views.WIDTH;
        }

        @Override
        public int getDisplayHeight() {
            return Views.HEIGHT;
        }

        @Override
        public boolean supportsRecipeTree() {
            // what a station or the forge makes cannot be made by clicking it together
            return false;
        }

        @Override
        public void addWidgets(WidgetHolder widgets) {
            for (int i = 0; i < Views.COLUMNS * 2; i++) {
                widgets.addSlot(i < this.in.size() ? this.in.get(i) : EmiStack.EMPTY, Views.inX(i), Views.inY(i));
            }
            widgets.addTexture(EmiTexture.EMPTY_ARROW, Views.ARROW_X, Views.ARROW_Y);
            SlotWidget made = widgets.addSlot(EmiIngredient.of(this.out), Views.OUT_X - 4, Views.OUT_Y - 4).large(true).recipeContext(this);
            widgets.addDrawable(0, 0, Views.WIDTH, Views.HEIGHT, (context, mouseX, mouseY, delta) -> {
                ViewDraw.part(context, this.view, Views.OUT_X + 1, Views.OUT_Y + 1);
                ViewDraw.notes(context, this.view, 0, 0, 0xFF404040);
            });
            if (ViewDraw.cut(this.view)) {
                widgets.addTooltipText(this.view.notes(), 0, Views.NOTES_Y, Views.WIDTH, Views.HEIGHT - Views.NOTES_Y);
            }
        }
    }
}
