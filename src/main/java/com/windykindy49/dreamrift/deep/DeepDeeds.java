package com.windykindy49.dreamrift.deep;

import com.windykindy49.dreamrift.Dreamrift;
import net.minecraft.advancement.Advancement;
import net.minecraft.server.network.ServerPlayerEntity;

/** The advancements of the chapter, a tab of their own: data/dreamrift/advancements/deep. */
public final class DeepDeeds {
    private DeepDeeds() {
    }

    public static void give(ServerPlayerEntity player, String name) {
        Advancement root = player.getServer().getAdvancementLoader().get(Dreamrift.id("deep/root"));
        if (root != null) {
            player.getAdvancementTracker().grantCriterion(root, "done");
        }
        Advancement deed = player.getServer().getAdvancementLoader().get(Dreamrift.id("deep/" + name));
        if (deed != null) {
            player.getAdvancementTracker().grantCriterion(deed, "done");
        }
    }
}
