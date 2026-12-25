package com.windykindy49.dreamrift.waking.client;

import com.windykindy49.dreamrift.client.sound.Place;
import com.windykindy49.dreamrift.waking.WakingThings;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;

/**
 * What the places of this chapter sound of. A false morning at home is no place of its own: there it is as quiet as it is at home, the game plays its own music, and nothing gives it
 * away but what is wrong in it. Only where home is turned inside out one hears how large it has become.
 */
final class WakingPlaces {
    /** Under the ceiling of the halls that lie about the house to the horizon. */
    static final Place HALLS = new Place("waking_halls").air(WakingThings.HALL, 0.70F).far(WakingThings.HALL_FAR, 220, 640).farAway(11.0, 21.0, false)
        .echo(new Place.Echo(3.1F, 0.40F, 0.34F, 0.28F, 0.85F, 0.045F, 0.90F, 0.0F));
    /** In one's own rooms there, with the rain coming down into them: the halls are heard through the walls. */
    static final Place ROOMS = new Place("waking_rooms").air(WakingThings.HALL, 0.16F).echo(new Place.Echo(1.1F, 0.55F, 0.14F, 0.30F, 0.45F, 0.012F, 1.0F, 0.0F));

    /** On bare canvas nothing answers: there is no wall there and no air, only one's own ears. */
    static final Place WHITE = new Place("waking_white").air(WakingThings.WHITE, 0.55F);

    private WakingPlaces() {
    }

    static Place of(MinecraftClient client) {
        if (client.world == null || client.player == null) {
            return null;
        }
        if (WakingEffects.white()) {
            return WHITE;
        }
        if (WakingClient.kind != 4) {
            return null;
        }
        return client.world.isSkyVisible(BlockPos.ofFloored(client.player.getEyePos())) ? ROOMS : HALLS;
    }
}
