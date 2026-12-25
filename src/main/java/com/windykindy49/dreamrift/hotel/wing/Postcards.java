package com.windykindy49.dreamrift.hotel.wing;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.hotel.Found;
import com.windykindy49.dreamrift.hotel.Further;
import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelGuest;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.Stash;

/**
 * Eleven postcards that were never sent: one lies in some drawer on each floor of the house, and the last behind number 1313. Together they tell who has built the
 * hotel, and why there is no thirteenth number in it.
 */
public final class Postcards {
    public static final int ALL = 11, LAST = 11;
    private static final String READ = "cards";

    private Postcards() {
    }

    /** A postcard: which it is stands in it. */
    public static class Card extends Item {
        Card(Settings settings) {
            super(settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
            ItemStack stack = player.getStackInHand(hand);
            if (player instanceof ServerPlayerEntity p) {
                read(p, number(stack));
            }
            return TypedActionResult.success(stack, world.isClient());
        }

        @Override
        public void appendTooltip(ItemStack stack, World world, List<Text> lines, TooltipContext context) {
            lines.add(Text.translatable("postcard.dreamrift." + number(stack) + ".front").formatted(Formatting.GRAY));
        }
    }

    public static ItemStack of(int n) {
        ItemStack s = new ItemStack(WingThings.POSTCARD);
        s.getOrCreateNbt().putInt("Card", n);
        return s;
    }

    public static int number(ItemStack stack) {
        return Math.max(1, Math.min(ALL, stack.hasNbt() && stack.getNbt().contains("Card") ? stack.getNbt().getInt("Card") : 1));
    }

    /** Whether this guest has read this one, on whatever night. */
    public static boolean has(HotelGuest g, int n) {
        return (g.raw().getInt(READ) & 1 << n) != 0;
    }

    public static int read(HotelGuest g) {
        return Integer.bitCount(g.raw().getInt(READ));
    }

    /** It is held up and read. */
    static void read(ServerPlayerEntity p, int n) {
        WingNet.card(p, n);
        HotelGuest g = HotelGuest.of(p);
        if (has(g, n)) {
            return;
        }
        g.raw().putInt(READ, g.raw().getInt(READ) | 1 << n);
        DreamerState.of(p.getServer()).markDirty();
        Hotel.learn(p, "wing_postcards");
        Hotel.grant(p, "wing_postcard");
        if (read(g) >= ALL) {
            Hotel.grant(p, "wing_postcards");
        }
    }

    // ------------------------------------------------------------------------------------------------ where they lie

    /** The postcard of the floor a number is on, 0 for none. */
    public static int floor(int number) {
        return number < 1 || number > Further.HOUSE ? 0 : (number - 1) / 10 + 1;
    }

    /** Whether somebody of the company has not read it yet, and none of them has it on them. */
    private static boolean wanted(Room r, int n) {
        boolean any = false;
        for (Lodger l : r.stay.lodgers.values()) {
            if (l.player() == null) {
                continue;
            }
            any |= !has(l.guest(), n);
            PlayerInventory inv = l.player().getInventory();
            for (int i = 0; i < inv.size(); i++) {
                if (inv.getStack(i).isOf(WingThings.POSTCARD) && number(inv.getStack(i)) == n) {
                    return false;
                }
            }
        }
        return any;
    }

    /** Behind which number of this chain the postcard of the floor lies: one of those that have anything to look into. */
    public static int place(com.windykindy49.dreamrift.hotel.Lane lane) {
        List<Integer> can = Further.hiding(lane).numbers;
        return can.isEmpty() ? 0 : can.get((int)Math.floorMod(lane.stay.seed * 31L + lane.from * 17L, (long)can.size()));
    }

    /** A room has been laid: if it is the one, the postcard of its floor is put with whatever else is hidden in it. This holds for every floor of the house, whatever stands on it. */
    static void hide(Room r) {
        int n = r.lane == null ? 0 : floor(r.number);
        if (n == 0 || r.stashes.isEmpty() || place(r.lane) != r.number || !wanted(r, n)) {
            return;
        }
        List<Stash> all = new ArrayList<>(r.stashes.values());
        all.sort(Comparator.comparing(s -> s.pos));
        all.get(r.random.nextInt(all.size())).items.add(Found.mark(of(n), r.stay));
    }
}
