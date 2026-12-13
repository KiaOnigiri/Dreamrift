package com.windykindy49.dreamrift;

import com.windykindy49.dreamrift.compat.Views;
import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.recipe.EmiRecipeCategory;

/** The part of {@link DevViewers} that speaks to EMI. Never shipped. */
final class DevViewersEmi {
    private DevViewersEmi() {
    }

    private static EmiRecipeCategory category(Views.Kind kind) {
        for (EmiRecipeCategory c : EmiApi.getRecipeManager().getCategories()) {
            if (c.getId().equals(kind.id())) {
                return c;
            }
        }
        return null;
    }

    static int count(Views.Kind kind) {
        EmiRecipeCategory c = category(kind);
        return c == null ? -1 : EmiApi.getRecipeManager().getRecipes(c).size();
    }

    static void open(Views.Kind kind) {
        EmiApi.displayRecipeCategory(category(kind));
    }
}
