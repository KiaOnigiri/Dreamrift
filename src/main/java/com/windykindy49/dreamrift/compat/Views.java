package com.windykindy49.dreamrift.compat;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Onirite;
import com.windykindy49.dreamrift.forge.Forge;
import com.windykindy49.dreamrift.forge.MoonNotchRecipe;
import com.windykindy49.dreamrift.item.DreamEssenceItem;
import com.windykindy49.dreamrift.item.DreamFragmentItem;
import com.windykindy49.dreamrift.item.DreamVialItem;
import com.windykindy49.dreamrift.item.NeedleItems;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.station.StationBlockEntity;
import com.windykindy49.dreamrift.station.StationRecipe;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.RecipeManager;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/**
 * What the mod makes otherwise than on a crafting table by a plain recipe, laid out for the mods that show recipes (EMI, REI, JEI):
 * what the four stations make, the pairings of the oniric forge, and the three recipes the game cannot show of itself (threading the
 * needle, the moon notch, the oniric setting). One view is one thing made: up to six things that go in, each with what may stand in
 * its place, what comes out, and a few lines of words under it. Each of the three mods draws the same view in its own way.
 */
public final class Views {
    /** Where a thing is made. */
    public enum Kind {
        SPINNING_WHEEL, DREAM_STILL, WORKBENCH, LOOM, FORGE, CRAFTING, SMITHING, DEEP_FERRY, DEEP_BELL, DEEP_PHOTO_TABLE, DEEP_GOLDFISH, DEEP_PEARL_TABLE, BED_PINCUSHION, BED_SEAMSTRESS, QUIET_WATCHMAN, QUIET_WATCH;

        public String key() {
            return this.name().toLowerCase(Locale.ROOT);
        }

        public Identifier id() {
            return Dreamrift.id("viewer_" + this.key());
        }

        /** The block it is made at, as a thing; nothing where that block cannot be taken in the hand. */
        public ItemStack station() {
            return this == BED_PINCUSHION || this == BED_SEAMSTRESS || this == QUIET_WATCHMAN ? ItemStack.EMPTY : this.icon();
        }

        /** What stands for it: the block it is made at, or a thread for the pincushion, which stays where it is. */
        public ItemStack icon() {
            return new ItemStack(switch (this) {
                case SPINNING_WHEEL -> ModBlocks.SPINNING_WHEEL;
                case DREAM_STILL -> ModBlocks.DREAM_STILL;
                case WORKBENCH -> ModBlocks.DREAMER_WORKBENCH;
                case LOOM -> ModBlocks.DREAM_LOOM;
                case FORGE -> ModBlocks.ONIRIC_FORGE;
                case CRAFTING -> Blocks.CRAFTING_TABLE;
                case SMITHING -> Blocks.SMITHING_TABLE;
                case DEEP_FERRY -> com.windykindy49.dreamrift.deep.DeepThings.HER_UMBRELLA;
                case DEEP_BELL -> com.windykindy49.dreamrift.deep.DeepThings.BUOY;
                case DEEP_PHOTO_TABLE -> com.windykindy49.dreamrift.deep.DeepThings.PHOTO_TABLE;
                case DEEP_GOLDFISH -> com.windykindy49.dreamrift.deep.DeepThings.BOWL;
                case DEEP_PEARL_TABLE -> com.windykindy49.dreamrift.deep.DeepThings.PEARL_TABLE;
                case BED_PINCUSHION -> com.windykindy49.dreamrift.bed.item.BedItems.THREAD;
                case BED_SEAMSTRESS -> com.windykindy49.dreamrift.bed.item.BedItems.NEEDLE;
                case QUIET_WATCHMAN -> com.windykindy49.dreamrift.quiet.QuietGear.HOUR;
                case QUIET_WATCH -> com.windykindy49.dreamrift.quiet.QuietThings.CHAIR_ITEM;
            });
        }

        /** A station and the forge are called as their blocks are; the two tables of the game have a name that says whose recipes these are. */
        public Text title() {
            return this == CRAFTING || this == SMITHING || this == DEEP_FERRY || this == DEEP_BELL || this == DEEP_GOLDFISH || this == QUIET_WATCH ? Text.translatable("viewer.dreamrift." + this.key())
                : this == QUIET_WATCHMAN ? com.windykindy49.dreamrift.quiet.QuietThings.WATCHMAN.getName() : this == BED_SEAMSTRESS ? com.windykindy49.dreamrift.bed.entity.BedEntities.SEAMSTRESS.getName() : this == BED_PINCUSHION ? com.windykindy49.dreamrift.bed.block.BedThings.PINCUSHION.getName() : this.icon().getName();
        }
    }

    /** One thing made. {@code in}: for each thing that goes in, what may stand in its place. {@code out}: what comes out (several, if it follows what went in; none, if it is no thing one could hold). */
    public record View(Identifier id, Kind kind, List<List<ItemStack>> in, List<ItemStack> out, List<Text> notes) {
    }

    /** The drawing all three mods share: two rows of three things in, an arrow, the thing out, and the words under them. */
    public static final int WIDTH = 168, HEIGHT = 72, COLUMNS = 3, SLOT = 18, ARROW_X = 61, ARROW_Y = 10, OUT_X = 94, OUT_Y = 9, NOTES_Y = 40, NOTE_LINE = 10, NOTE_LINES = 3;
    /** How many kinds of creature are shown where any kind will do. */
    private static final int KINDS_SHOWN = 24;

    private Views() {
    }

    private static List<ItemStack> of(Ingredient ingredient, int count) {
        List<ItemStack> out = new ArrayList<>();
        for (ItemStack s : ingredient.getMatchingStacks()) {
            ItemStack c = s.copy();
            c.setCount(count);
            out.add(c);
        }
        return out;
    }

    private static ItemStack vial(int dreams) {
        ItemStack vial = new ItemStack(ModItems.DREAM_VIAL);
        DreamVialItem.setDreams(vial, dreams);
        return vial;
    }

    /** The kinds of creature shown where any will do, or any hostile one: those of the game itself first, by name. */
    private static List<EntityType<?>> creatures(boolean hostileOnly) {
        List<EntityType<?>> out = new ArrayList<>();
        for (EntityType<?> type : Registries.ENTITY_TYPE) {
            SpawnGroup group = type.getSpawnGroup();
            if (group == SpawnGroup.MONSTER || !hostileOnly && (group == SpawnGroup.CREATURE || group == SpawnGroup.WATER_CREATURE)) {
                out.add(type);
            }
        }
        out.sort(Comparator.comparing((EntityType<?> t) -> !Registries.ENTITY_TYPE.getId(t).getNamespace().equals("minecraft")).thenComparing(t -> Registries.ENTITY_TYPE.getId(t).toString()));
        return out.size() > KINDS_SHOWN ? new ArrayList<>(out.subList(0, KINDS_SHOWN)) : out;
    }

    /** The things of the game that a pairing of this kind can be set into. */
    private static List<ItemStack> things(Forge.Target target) {
        List<ItemStack> out = new ArrayList<>();
        for (Item item : Registries.ITEM) {
            ItemStack stack = new ItemStack(item);
            if (Forge.forgeable(stack) && Forge.fits(target, stack)) {
                out.add(stack);
            }
        }
        return out;
    }

    /** Everything there is to show, in an order that is the same every time. */
    public static List<View> all(RecipeManager recipes) {
        List<View> out = new ArrayList<>();
        // ---- what the stations make
        List<StationRecipe> made = new ArrayList<>(recipes.listAllOfType(StationRecipe.TYPE));
        made.sort(Comparator.comparing(r -> r.getId().toString()));
        for (StationRecipe r : made) {
            Kind kind = switch (r.station) {
                case "workbench" -> Kind.WORKBENCH;
                case "loom" -> Kind.LOOM;
                default -> Kind.SPINNING_WHEEL;
            };
            List<List<ItemStack>> in = new ArrayList<>();
            for (StationRecipe.Part part : r.parts) {
                in.add(of(part.ingredient(), part.count()));
            }
            out.add(new View(r.getId(), kind, in, List.of(r.result.copy()), List.of(Text.translatable("station.dreamrift." + r.station + ".blocked"), time(r.time))));
        }
        // ---- the still: the scrap of a dream and a vial give the essence of that dream
        List<ItemStack> scraps = new ArrayList<>(), essences = new ArrayList<>();
        scraps.add(new ItemStack(ModItems.SLEEP_FISH));
        essences.add(StationBlockEntity.essenceFrom(scraps.get(0)));
        for (EntityType<?> type : creatures(false)) {
            ItemStack scrap = DreamFragmentItem.of(type);
            scraps.add(scrap);
            essences.add(StationBlockEntity.essenceFrom(scrap));
        }
        out.add(new View(Dreamrift.id("viewer/essence"), Kind.DREAM_STILL, List.of(scraps, List.of(vial(StationBlockEntity.ESSENCE_DREAMS))), essences,
            List.of(Text.translatable("station.dreamrift.dream_still.blocked"), Text.translatable("station.dreamrift.dream_still.spent"),
                Text.translatable("viewer.dreamrift.still", StationBlockEntity.ESSENCE_DREAMS))));
        // ---- the pairings of the forge
        List<Forge.Combo> pairings = new ArrayList<>(Forge.combos());
        pairings.sort(Comparator.comparing((Forge.Combo c) -> c.big()).thenComparing(c -> c.property()).thenComparing(c -> c.id().toString()));
        for (Forge.Combo combo : pairings) {
            List<ItemStack> things = things(combo.target()), forged = new ArrayList<>();
            if (things.isEmpty()) {
                continue;
            }
            List<ItemStack> essences2 = new ArrayList<>();
            for (String mob : combo.essence()) {
                if (mob.equals("*") || mob.equals("#hostile")) {
                    for (EntityType<?> type : creatures(mob.equals("#hostile"))) {
                        essences2.add(DreamEssenceItem.of(type));
                    }
                } else {
                    essences2.add(DreamEssenceItem.of(mob));
                }
            }
            String named = combo.property().equals("hunter") && !essences2.isEmpty() ? DreamEssenceItem.mob(essences2.get(0)) : null;
            for (ItemStack thing : things) {
                ItemStack done = thing.copy();
                Forge.open(done, combo.big() ? 2 : 1);
                Forge.add(done, new Forge.Prop(combo.property(), combo.big(), named));
                forged.add(done);
            }
            List<List<ItemStack>> in = new ArrayList<>();
            in.add(things);
            in.add(List.of(new ItemStack(combo.big() ? ModItems.REINFORCED_ONIRITE : ModItems.MATURE_ONIRITE)));
            for (Ingredient catalyst : combo.catalysts()) {
                in.add(of(catalyst, 1));
            }
            if (!essences2.isEmpty()) {
                in.add(essences2);
            }
            if (combo.vial() > 0) {
                in.add(List.of(vial(combo.vial())));
            }
            List<Text> notes = new ArrayList<>();
            notes.add(Text.translatable("forge.dreamrift.property." + combo.property()));
            notes.add(Text.translatable(combo.big() ? "viewer.dreamrift.forge.big" : "viewer.dreamrift.forge.small"));
            if (combo.vial() > 0) {
                notes.add(Text.translatable("viewer.dreamrift.forge.vial", combo.vial()));
            }
            out.add(new View(new Identifier(combo.id().getNamespace(), "viewer/" + combo.id().getPath().replace(".json", "")), Kind.FORGE, in, forged, notes));
        }
        // ---- the three the game cannot show of itself
        List<ItemStack> anyScrap = new ArrayList<>(), anyEssence = new ArrayList<>();
        for (EntityType<?> type : creatures(false)) {
            anyScrap.add(DreamFragmentItem.of(type));
            anyEssence.add(DreamEssenceItem.of(type));
        }
        out.add(new View(Dreamrift.id("viewer/needle_threading"), Kind.CRAFTING, List.of(List.of(new ItemStack(ModItems.UNFINISHED_NEEDLE)), anyScrap), List.of(new ItemStack(ModItems.DREAMER_NEEDLE)),
            List.of(Text.translatable("viewer.dreamrift.needle", NeedleItems.KINDS))));
        out.add(new View(Dreamrift.id("viewer/moon_notch"), Kind.CRAFTING, List.of(List.of(new ItemStack(ModItems.MOON_GLASS)), anyEssence, List.of(vial(MoonNotchRecipe.DREAMS))),
            List.of(new ItemStack(ModItems.MOON_NOTCH)), List.of(Text.translatable("viewer.dreamrift.moon_notch", MoonNotchRecipe.DREAMS))));
        List<ItemStack> bare = new ArrayList<>(), set = new ArrayList<>();
        for (Item item : Registries.ITEM) {
            ItemStack stack = new ItemStack(item);
            if (Onirite.settable(stack)) {
                bare.add(stack);
                set.add(Onirite.set(stack));
            }
        }
        out.add(new View(Dreamrift.id("viewer/oniric_setting"), Kind.SMITHING, List.of(bare, List.of(new ItemStack(ModItems.MATURE_ONIRITE))), set, List.of(Text.translatable("viewer.dreamrift.setting"))));
        com.windykindy49.dreamrift.compat.DeepViews.add(out);
        QuietViews.add(out);
        // ---- a broken toy made whole on the pincushion, in the room under the bed
        for (com.windykindy49.dreamrift.bed.item.Mending mended : com.windykindy49.dreamrift.bed.item.Mending.ALL) {
            List<List<ItemStack>> in = new ArrayList<>();
            in.add(List.of(new ItemStack(mended.broken())));
            mended.parts().forEach(part -> in.add(List.of(part.copy())));
            out.add(new View(Dreamrift.id("viewer/" + Registries.ITEM.getId(mended.broken()).getPath()), Kind.BED_PINCUSHION, in, List.of(mended.result().copy()),
                List.of(Text.translatable("viewer.dreamrift.bed_pincushion"))));
        }
        // ---- and what the mistress of the doll's house sews there for buttons
        for (com.windykindy49.dreamrift.bed.entity.SeamstressEntity.Sewn sewn : com.windykindy49.dreamrift.bed.entity.SeamstressEntity.SEWS) {
            out.add(new View(Dreamrift.id("viewer/sewn_" + Registries.ITEM.getId(sewn.what()).getPath()), Kind.BED_SEAMSTRESS, List.of(List.of(new ItemStack(com.windykindy49.dreamrift.bed.item.BedItems.BUTTON, sewn.buttons())),
                List.of(new ItemStack(sewn.of(), sewn.many()))), List.of(new ItemStack(sewn.what())), List.of(Text.translatable("viewer.dreamrift.bed_seamstress"))));
        }
        return out;
    }

    private static Text time(int ticks) {
        return Text.translatable("viewer.dreamrift.time", ticks % 20 == 0 ? Integer.toString(ticks / 20) : String.format(Locale.ROOT, "%.1f", ticks / 20.0));
    }

    /** Where the thing number {@code i} that goes in is drawn, from the left top of the view. */
    public static int inX(int i) {
        return i % COLUMNS * SLOT;
    }

    public static int inY(int i) {
        return i / COLUMNS * SLOT;
    }
}
