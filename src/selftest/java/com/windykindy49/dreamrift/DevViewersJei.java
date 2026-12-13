package com.windykindy49.dreamrift;

import com.windykindy49.dreamrift.compat.Views;
import com.windykindy49.dreamrift.compat.jei.DreamriftJei;
import java.util.List;

/** The part of {@link DevViewers} that speaks to JEI. Never shipped. */
final class DevViewersJei {
    private DevViewersJei() {
    }

    static int count(Views.Kind kind) {
        return DreamriftJei.runtime == null ? -1 : (int)DreamriftJei.runtime.getRecipeManager().createRecipeLookup(DreamriftJei.type(kind)).get().count();
    }

    static void open(Views.Kind kind) {
        DreamriftJei.runtime.getRecipesGui().showTypes(List.of(DreamriftJei.type(kind)));
    }
}
