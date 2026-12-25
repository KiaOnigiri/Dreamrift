package com.windykindy49.dreamrift.hotel;

import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

import com.windykindy49.dreamrift.item.DreamVialItem;

/** What of the hotel's builders those need who lay rooms by the same plans, but not in the hotel's own corridors. */
public final class Plans {
    /** How a block is laid so that nothing beside it hears of it and nothing falls out. */
    public static final int QUIETLY = Works.FLAGS;

    private Plans() {
    }

    public static Decor decor(String id) {
        return RoomPlans.decor(id);
    }

    /** What the plan has at this cell, dressed; null for nothing. */
    public static BlockState at(RoomPlan plan, Decor decor, int x, int y, int z) {
        if (x < 0 || y < 0 || z < 0 || x >= plan.sx || y >= plan.sy || z >= plan.sz) {
            return null;
        }
        short c = plan.cells[x + plan.sx * (z + plan.sz * y)];
        BlockState st = c == 0 ? null : decor.state(plan.palette[c]);
        return st == null || st.isAir() ? null : st;
    }

    /** How many dreams somebody has with them in their vials. */
    public static int dreams(PlayerInventory inv) {
        return Hotel.inVials(inv);
    }

    /** Pays with so many of them; false if there are not enough. */
    public static boolean payDreams(PlayerInventory inv, int dreams) {
        if (dreams(inv) < dreams) {
            return false;
        }
        int left = dreams;
        for (int i = 0; i < inv.size() && left > 0; i++) {
            ItemStack s = inv.getStack(i);
            if (s.getItem() instanceof DreamVialItem) {
                int take = Math.min(left, DreamVialItem.dreams(s));
                DreamVialItem.setDreams(s, DreamVialItem.dreams(s) - take);
                left -= take;
            }
        }
        return true;
    }

    /** Whether how it looks hangs on what stands beside it. */
    public static boolean joins(BlockState st) {
        return Room.joins(st);
    }

    public static BlockState joined(ServerWorld world, BlockPos pos) {
        return Room.joined(world, pos);
    }
}
