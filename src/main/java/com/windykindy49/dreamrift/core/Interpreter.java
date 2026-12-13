package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.map.MapIcon;
import net.minecraft.item.map.MapState;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.structure.Structure;

/** What the interpreter's table makes of the scraps laid on it. */
public final class Interpreter {
    public static final TagKey<Structure> ON_DREAM_MAPS = TagKey.of(RegistryKeys.STRUCTURE, Dreamrift.id("on_dream_maps"));
    public static final String[] POTIONS = {"sleep", "deep_sleep", "sleepwalking", "lucidity", "dream_sight", "quiet_step"};

    private Interpreter() {
    }

    /** How many scraps of one kind a folding takes: three, or two for one who has lit the star of the Interpreter. */
    public static int need(Dreamer d) {
        return d.known.contains("star.interpreter.3") ? 2 : 3;
    }

    public static List<String> unknownPotions(Dreamer d) {
        List<String> out = new ArrayList<>();
        for (String p : POTIONS) {
            if (!d.known.contains("potion." + p)) {
                out.add(p);
            }
        }
        return out;
    }

    /**
     * Folds scraps of one kind into something to read: a page with the recipe of a potion not yet known, a map to the nearest
     * place of dreams not yet mapped, or a loose page of the Sonnik.
     */
    public static ItemStack fold(ServerWorld world, BlockPos pos, ServerPlayerEntity player, Dreamer d, ItemStack scraps) {
        d.bump("folded", 1);
        Sonnik.learn(player, "interpreter");
        boolean potion = !unknownPotions(d).isEmpty();
        if (potion && (d.count("folded") % 2 == 1)) {
            return new ItemStack(ModItems.POTION_PAGE);
        }
        BlockPos place = world.locateStructure(ON_DREAM_MAPS, pos, 100, false);
        if (place != null && d.known.add("mapped." + place.getX() / 64 + "." + place.getZ() / 64)) {
            ItemStack map = FilledMapItem.createMap(world, place.getX(), place.getZ(), (byte)2, true, true);
            FilledMapItem.fillExplorationMap(world, map);
            MapState.addDecorationsNbt(map, place, "+", MapIcon.Type.RED_X);
            map.setCustomName(Text.translatable("item.dreamrift.dream_map").formatted(Formatting.LIGHT_PURPLE));
            return map;
        }
        return new ItemStack(potion ? ModItems.POTION_PAGE : ModItems.SONNIK_PAGE);
    }

    /** What a scrap of a nightmare says on the table: the rule of the nightmare that waits for the dreamer, or of one not yet beaten. */
    public static Text hint(ServerPlayerEntity player, Dreamer d) {
        Fear fear = d.badDream ? Fear.byId(d.badRule) : null;
        if (fear == null) {
            List<Fear> open = new ArrayList<>();
            for (Fear f : Fear.values()) {
                if (!Fear.solved(d, f) && !d.known.contains("hint." + f.id)) {
                    open.add(f);
                }
            }
            if (open.isEmpty()) {
                for (Fear f : Fear.values()) {
                    if (!Fear.solved(d, f)) {
                        open.add(f);
                    }
                }
            }
            if (open.isEmpty()) {
                return Text.translatable("message.dreamrift.hint.none").formatted(Formatting.GRAY);
            }
            fear = open.get(player.getRandom().nextInt(open.size()));
        }
        d.known.add("hint." + fear.id);
        Sonnik.learn(player, "fears");
        return Text.translatable("message.dreamrift.hint", Text.translatable("fear.dreamrift." + fear.id), Text.translatable("fear.dreamrift." + fear.id + ".hint")).formatted(Formatting.LIGHT_PURPLE);
    }
}
