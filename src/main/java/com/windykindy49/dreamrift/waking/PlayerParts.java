package com.windykindy49.dreamrift.waking;

import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.player.PlayerEntity;

/** The way to what a player has chosen to show of the second layer of their skin: it is in every player's own record, but only their class may name it. */
abstract class PlayerParts extends PlayerEntity {
    private PlayerParts() {
        super(null, null, 0.0F, null);
    }

    static TrackedData<Byte> key() {
        return PLAYER_MODEL_PARTS;
    }
}
