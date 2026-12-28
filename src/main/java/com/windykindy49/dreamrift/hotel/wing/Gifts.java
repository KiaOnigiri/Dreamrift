package com.windykindy49.dreamrift.hotel.wing;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.hotel.Found;
import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelGuest;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.registry.ModParticles;

/** What the management gives to those who have come so far: a parcel on the landing after the two hundredth number, the three hundredth, the five hundredth and the thousandth. */
public final class Gifts {
    /** After which numbers there is one. */
    public static final int[] AT = {200, 300, 500, 1000};
    private static final String HAD = "wingGifts";

    private Gifts() {
    }

    /** A parcel with a ribbon round it; opened, there is only paper in it. */
    public static class Parcel extends Block {
        public static final BooleanProperty OPEN = BooleanProperty.of("open");
        private static final VoxelShape SHUT = Block.createCuboidShape(2.0, 0.0, 2.0, 14.0, 10.0, 14.0), EMPTY = Block.createCuboidShape(2.0, 0.0, 2.0, 14.0, 8.0, 14.0);

        Parcel(Settings settings) {
            super(settings);
            this.setDefaultState(this.getDefaultState().with(OPEN, false));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(OPEN);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return state.get(OPEN) ? EMPTY : SHUT;
        }
    }

    private static int bit(int number) {
        for (int i = 0; i < AT.length; i++) {
            if (AT[i] == number) {
                return 1 << i;
            }
        }
        return 0;
    }

    /** Whether something waits for this guest on the landing after this number. */
    static boolean due(HotelGuest g, int number) {
        return (bit(number) & ~g.raw().getInt(HAD)) != 0;
    }

    /** Whether this dreamer has opened the parcel a part of the chapter waits for: "wing_gift_300" is the one after the three hundredth number. */
    public static boolean opened(Dreamer d, String part) {
        return HotelGuest.written(d) && (bit(Integer.parseInt(part.substring(part.lastIndexOf('_') + 1))) & HotelGuest.of(d).raw().getInt(HAD)) != 0;
    }

    /** Somebody comes to a landing: if a parcel is due to them, it stands there. */
    static void landed(Lodger l, Room landing) {
        Room.Place at = landing.spot("gift");
        if (at != null && due(l.guest(), landing.number)) {
            landing.set(at.pos(), WingThings.GIFT.getDefaultState());
        }
    }

    /** What is in it. */
    static List<ItemStack> of(int number) {
        return switch (number) {
            case 200 -> List.of(new ItemStack(WingThings.CASE));
            case 300 -> ViewEntity.both();
            case 500 -> List.of(new ItemStack(WingThings.CHAIN, 2));
            case 1000 -> List.of(new ItemStack(WingThings.EXIT, 2));
            default -> List.of();
        };
    }

    /** Whether somebody has room for so many things. What is given only once is not laid on a floor that will be gone: they are told so, and it waits where it is. */
    static boolean room(ServerPlayerEntity p, int things) {
        if (p.isCreative() || p.getInventory().main.stream().filter(ItemStack::isEmpty).count() >= things) {
            return true;
        }
        p.sendMessage(Text.translatable("message.dreamrift.hotel.full"), true);
        return false;
    }

    /** The parcel is touched. Everybody of the company has one of their own in it. */
    static boolean used(Lodger l, Room r, BlockPos pos, BlockState st) {
        if (!st.isOf(WingThings.GIFT)) {
            return false;
        }
        HotelGuest g = l.guest();
        ServerPlayerEntity p = l.player();
        if (st.get(Parcel.OPEN) || !due(g, r.number)) {
            return true;
        }
        List<ItemStack> what = of(r.number);
        if (!room(p, what.size())) {
            return true;
        }
        g.raw().putInt(HAD, g.raw().getInt(HAD) | bit(r.number));
        for (ItemStack s : what) {
            r.give(p, Found.keep(s));
        }
        if (r.number == 1000) {
            // and from now on the ways of the staff are open to them, in the hotel and out of it
            g.raw().putBoolean("wingStaff", true);
            Hotel.learn(p, "wing_staff");
        }
        DreamerState.of(p.getServer()).markDirty();
        r.sound(pos.toCenterPos(), WingThings.GIFT_OPENS, SoundCategory.BLOCKS, 1.0F, 1.0F);
        r.world().spawnParticles(ModParticles.DREAM_DUST, pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5, 24, 0.25, 0.25, 0.25, 0.02);
        if (Sonnik.knows(DreamerState.of(p), "wing_gifts")) {
            // (the chapter is there: there is more in it now)
            Sonnik.call(p, "wing_gifts");
        } else {
            Hotel.learn(p, "wing_gifts");
        }
        if (g.raw().getInt(HAD) == (1 << AT.length) - 1) {
            Hotel.grant(p, "wing_gifts");
        }
        boolean more = false;
        for (Lodger o : r.stay.lodgers.values()) {
            more |= o.player() != null && due(o.guest(), r.number);
        }
        if (!more) {
            r.set(pos, st.with(Parcel.OPEN, true));
        }
        return true;
    }
}
