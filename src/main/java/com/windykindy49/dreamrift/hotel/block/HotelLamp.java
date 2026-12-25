package com.windykindy49.dreamrift.hotel.block;

import net.minecraft.block.BlockState;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.Properties;

/** Something that gives light in the hotel and can be put out. The cart, the wind and the staff all speak through the lamps. */
public interface HotelLamp {
    BooleanProperty LIT = Properties.LIT;

    static BlockState lit(BlockState state, boolean on) {
        return state.contains(LIT) && state.get(LIT) != on ? state.with(LIT, on) : state;
    }
}
