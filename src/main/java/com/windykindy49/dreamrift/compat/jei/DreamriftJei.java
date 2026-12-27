package com.windykindy49.dreamrift.compat.jei;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.compat.ViewDraw;
import com.windykindy49.dreamrift.compat.Views;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** For JEI: what the stations of the mod make, the pairings of the forge and the recipes the game cannot show of itself, each kind a category. */
@JeiPlugin
public class DreamriftJei implements IModPlugin {
    private static final Map<Views.Kind, RecipeType<Views.View>> TYPES = new EnumMap<>(Views.Kind.class);

    static {
        for (Views.Kind kind : Views.Kind.values()) {
            TYPES.put(kind, RecipeType.create(Dreamrift.ID, "viewer_" + kind.key(), Views.View.class));
        }
    }

    /** JEI as it runs, once it does: what was given to it can be asked back from here. */
    public static mezz.jei.api.runtime.IJeiRuntime runtime;

    public static RecipeType<Views.View> type(Views.Kind kind) {
        return TYPES.get(kind);
    }

    @Override
    public void onRuntimeAvailable(mezz.jei.api.runtime.IJeiRuntime jei) {
        runtime = jei;
    }

    @Override
    public void onRuntimeUnavailable() {
        runtime = null;
    }

    @Override
    public Identifier getPluginUid() {
        return Dreamrift.id("jei");
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        // an essence of a cow's dream is not an essence of a spider's
        registration.useNbtForSubtypes(ModItems.DREAM_ESSENCE, ModItems.DREAM_FRAGMENT, com.windykindy49.dreamrift.bed.item.BedItems.SOCK, com.windykindy49.dreamrift.bed.item.BedItems.STICKER, com.windykindy49.dreamrift.quiet.QuietThings.UNFADING_ITEM);
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper gui = registration.getJeiHelpers().getGuiHelper();
        for (Views.Kind kind : Views.Kind.values()) {
            registration.addRecipeCategories(new Category(kind, gui));
        }
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        for (Views.Kind kind : Views.Kind.values()) {
            if (!kind.station().isEmpty()) {
                registration.addRecipeCatalyst(kind.station(), TYPES.get(kind));
            }
        }
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) {
            return;
        }
        Map<Views.Kind, List<Views.View>> byKind = new EnumMap<>(Views.Kind.class);
        for (Views.View view : Views.all(client.world.getRecipeManager())) {
            byKind.computeIfAbsent(view.kind(), k -> new ArrayList<>()).add(view);
        }
        byKind.forEach((kind, views) -> registration.addRecipes(TYPES.get(kind), views));
    }

    /** Over the slot of what is made: the picture of a part of the diving bell, for which there is no thing to lie there. */
    private record PartPicture(Views.View view) implements IDrawable {
        @Override
        public int getWidth() {
            return 16;
        }

        @Override
        public int getHeight() {
            return 16;
        }

        @Override
        public void draw(DrawContext context, int x, int y) {
            ViewDraw.part(context, this.view, x, y);
        }
    }

    @SuppressWarnings("removal")
    private static final class Category implements IRecipeCategory<Views.View> {
        private final Views.Kind kind;
        private final IDrawable background, icon, slot, arrow;

        private Category(Views.Kind kind, IGuiHelper gui) {
            this.kind = kind;
            this.background = gui.createBlankDrawable(Views.WIDTH, Views.HEIGHT);
            this.icon = gui.createDrawableItemStack(kind.icon());
            this.slot = gui.getSlotDrawable();
            // the empty arrow of the furnace's own screen
            this.arrow = gui.createDrawable(new Identifier("textures/gui/container/furnace.png"), 79, 34, 24, 17);
        }

        @Override
        public RecipeType<Views.View> getRecipeType() {
            return TYPES.get(this.kind);
        }

        @Override
        public Text getTitle() {
            return this.kind.title();
        }

        @Override
        public IDrawable getBackground() {
            return this.background;
        }

        @Override
        public int getWidth() {
            return Views.WIDTH;
        }

        @Override
        public int getHeight() {
            return Views.HEIGHT;
        }

        @Override
        public IDrawable getIcon() {
            return this.icon;
        }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, Views.View view, IFocusGroup focuses) {
            for (int i = 0; i < Views.COLUMNS * 2; i++) {
                var in = builder.addSlot(RecipeIngredientRole.INPUT, Views.inX(i) + 1, Views.inY(i) + 1).setBackground(this.slot, -1, -1);
                if (i < view.in().size()) {
                    in.addItemStacks(view.in().get(i));
                }
            }
            builder.addSlot(RecipeIngredientRole.OUTPUT, Views.OUT_X + 1, Views.OUT_Y + 1).setBackground(this.slot, -1, -1).addItemStacks(view.out()).setOverlay(new PartPicture(view), 0, 0);
        }

        @Override
        public void draw(Views.View view, IRecipeSlotsView slots, DrawContext context, double mouseX, double mouseY) {
            this.arrow.draw(context, Views.ARROW_X, Views.ARROW_Y);
            ViewDraw.notes(context, view, 0, 0, 0xFF404040);
        }

        @Override
        public void getTooltip(mezz.jei.api.gui.builder.ITooltipBuilder tooltip, Views.View view, IRecipeSlotsView slots, double mouseX, double mouseY) {
            if (ViewDraw.cut(view) && mouseY >= Views.NOTES_Y && mouseY < Views.HEIGHT && mouseX >= 0 && mouseX < Views.WIDTH) {
                tooltip.addAll(view.notes());
            }
        }
    }
}
