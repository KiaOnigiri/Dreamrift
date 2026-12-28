package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.bed.block.BedThings;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.guard.night.NightGuards;
import com.windykindy49.dreamrift.hotel.HotelBlocks;
import com.windykindy49.dreamrift.quiet.QuietThings;
import com.windykindy49.dreamrift.registry.ModBlocks;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.fabricmc.fabric.api.registry.FuelRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.registry.Registries;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/**
 * What of the mod burns: what its like in the game does, and as fast. Wood one builds with, cloth, carpets, paper on the walls, leaves. Doors, beds and whatever keeps something in it do not, for in
 * the game they do not either. And in dreams, in the hotel and wherever else one is only a guest nothing of the mod catches fire: nobody burns down an island that is there for everybody.
 */
public final class Burning {
    private Burning() {
    }

    public static void init() {
        // (how easily it catches, and how fast it is gone: the game's own numbers for its logs, planks, bookshelves, wool, carpets, vines and grass)
        burn(5, 5, ModBlocks.SLEEP_LOG);
        burn(5, 20, ModBlocks.SLEEP_PLANKS, HotelBlocks.GILT, HotelBlocks.BOARDS, HotelBlocks.SHELF, HotelBlocks.TABLE, HotelBlocks.COAT_RACK, NightGuards.MOON_TUB);
        burn(60, 20, ModBlocks.NEST_WATTLE, ModBlocks.NEST_TWIGS, HotelBlocks.CURTAIN, HotelBlocks.PORTIERE, HotelBlocks.SHEET, HotelBlocks.COATS, DeepThings.DRIFT, DeepThings.DRIFT_LAYER);
        burn(30, 60, ModBlocks.SLEEP_LEAVES, ModBlocks.CLOUD_WOOL, ModBlocks.MATTED_DREAM, HotelBlocks.VELVET, HotelBlocks.LINEN, HotelBlocks.LINING, HotelBlocks.QUILTED, DeepThings.PAPER_LEAVES,
            DeepThings.LINEN, DeepThings.FLANNEL, DeepThings.HAIR, DeepThings.STITCH, DeepThings.PIPING);
        burn(30, 20, HotelBlocks.ARMCHAIR, HotelBlocks.BANQUETTE, BedThings.BOOK_PILE);
        burn(15, 100, HotelBlocks.IVY);
        burn(60, 100, ModBlocks.SLEEP_GRASS);
        // (and in a stove as well: wood as long as planks, cloth as long as wool)
        heats(300, HotelBlocks.GILT, HotelBlocks.BOARDS, HotelBlocks.SHELF, HotelBlocks.TABLE, HotelBlocks.COAT_RACK, HotelBlocks.ARMCHAIR, HotelBlocks.BANQUETTE, BedThings.BOOK_PILE, NightGuards.MOON_TUB, QuietThings.CHAIR);
        heats(100, ModBlocks.CLOUD_WOOL, HotelBlocks.VELVET, HotelBlocks.LINEN, HotelBlocks.LINING, HotelBlocks.QUILTED, DeepThings.LINEN, DeepThings.FLANNEL, DeepThings.HAIR, DeepThings.STITCH, DeepThings.PIPING);
        for (Block b : Registries.BLOCK) {
            String id = Registries.BLOCK.getId(b).getNamespace().equals(Dreamrift.ID) ? Registries.BLOCK.getId(b).getPath() : "";
            if (id.startsWith("hotel_panel_") || id.startsWith("hotel_parquet_") || id.startsWith("hotel_skirting_") || id.startsWith("hotel_cornice_") || id.startsWith("hotel_counter_") || id.startsWith("hotel_leather_")) {
                burn(5, 20, b);
                if (!id.startsWith("hotel_leather_")) {
                    heats(300, b);
                }
            } else if (id.startsWith("hotel_wallpaper_")) {
                burn(30, 20, b);
            } else if (id.startsWith("hotel_runner_")) {
                burn(60, 20, b);
                heats(67, b);
            }
        }
    }

    private static void heats(int ticks, Block... what) {
        for (Block b : what) {
            FuelRegistry.INSTANCE.add(b, ticks);
        }
    }

    private static void burn(int catches, int goes, Block... what) {
        for (Block b : what) {
            FlammableBlockRegistry.getDefaultInstance().add(b, catches, goes);
        }
    }

    /** Whether fire passes this by here. */
    public static boolean spared(BlockView where, BlockState state) {
        return where instanceof World w && w.getRegistryKey().getValue().getNamespace().equals(Dreamrift.ID)
            && Registries.BLOCK.getId(state.getBlock()).getNamespace().equals(Dreamrift.ID);
    }
}
