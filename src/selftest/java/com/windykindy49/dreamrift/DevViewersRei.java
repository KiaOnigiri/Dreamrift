package com.windykindy49.dreamrift;

import com.windykindy49.dreamrift.compat.Views;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.client.view.ViewSearchBuilder;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;

/** The part of {@link DevViewers} that speaks to REI. Never shipped. */
final class DevViewersRei {
    private DevViewersRei() {
    }

    static int count(Views.Kind kind) {
        return DisplayRegistry.getInstance().get(CategoryIdentifier.of(kind.id())).size();
    }

    static void open(Views.Kind kind) {
        ViewSearchBuilder.builder().addCategory(CategoryIdentifier.of(kind.id())).open();
    }
}
