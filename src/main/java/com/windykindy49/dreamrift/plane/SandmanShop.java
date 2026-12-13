package com.windykindy49.dreamrift.plane;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.item.DreamEssenceItem;
import com.windykindy49.dreamrift.item.DreamFragmentItem;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOfferList;

/**
 * The Sandman's stall on the common plane. He sells the things of the plane for dreams, and what he will sell depends on how he
 * stands with the buyer: four steps, each opening more of his sack. One rises with him by doing his orders. He has three a night for
 * every dreamer, pinned to the board by the stall.
 */
public final class SandmanShop {
    /** Orders done, in all, to stand at each step with him. */
    public static final int[] STEPS = {0, 3, 9, 20};
    public static final int FRAGMENT = 0, GUIDE = 1, HUNT = 2, FISH = 3, LIGHTHOUSE = 4;
    /** Every kind of order he has; three of them are asked of a dreamer each night. */
    public static final int KINDS = 5;
    /** For checks: the kinds asked tonight, whoever asks, instead of the night's own choice. */
    public static int[] fixed;
    /** Creatures a scrap of whose dream he may ask for: ones that are easily found asleep. */
    private static final List<EntityType<?>> ASKED = List.of(EntityType.COW, EntityType.SHEEP, EntityType.PIG, EntityType.CHICKEN, EntityType.VILLAGER, EntityType.FOX, EntityType.BAT,
        EntityType.WOLF, EntityType.CAT, EntityType.HORSE, EntityType.RABBIT, EntityType.ZOMBIE, EntityType.SKELETON, EntityType.SPIDER);

    private SandmanShop() {
    }

    /** How many orders this dreamer has done for him in all. */
    public static int standing(Dreamer d) {
        return d.count("sandman_orders");
    }

    /** The step this dreamer stands at with him, 1 to 4. */
    public static int step(Dreamer d) {
        int n = standing(d), step = 1;
        for (int i = 1; i < STEPS.length; i++) {
            if (n >= STEPS[i]) {
                step = i + 1;
            }
        }
        return step;
    }

    /** Which night it is: the count of the days of the waking world. Orders and the scarce goods change with it. */
    public static int night(MinecraftServer server) {
        return (int)(server.getOverworld().getTimeOfDay() / 24000L);
    }

    private static void tonight(MinecraftServer server, Dreamer d) {
        int night = night(server);
        if (d.count("sandman.night") != night || !d.counters.containsKey("sandman.night")) {
            d.counters.keySet().removeIf(k -> k.startsWith("sandman.tonight."));
            d.counters.put("sandman.night", night);
        }
    }

    // ------------------------------------------------------------------------------------------------ goods

    private static TradeOffer sell(Dreamer d, int price, ItemStack goods, int stock) {
        String key = "sandman.tonight.sold." + Registries.ITEM.getId(goods.getItem()).getPath();
        return new TradeOffer(new ItemStack(ModItems.DREAM, price), ItemStack.EMPTY, goods, stock < 0 ? 0 : Math.min(stock, d.count(key)), stock < 0 ? 9999 : stock, 0, 0.0F);
    }

    /** What he offers this dreamer tonight. The common goods are without end; the scarce ones are few a night. */
    public static TradeOfferList offers(ServerPlayerEntity player) {
        Dreamer d = DreamerState.of(player);
        tonight(player.getServer(), d);
        // at the fair his sack is opened a step further than he would open it at his stall, and he asks a quarter less
        boolean fair = Fair.at(player);
        int step = Math.min(STEPS.length, step(d) + (fair ? 1 : 0));
        TradeOfferList list = new TradeOfferList();
        list.add(sell(d, fair ? 3 : 4, new ItemStack(ModItems.CLOUD_WOOL, 4), -1));
        list.add(sell(d, fair ? 3 : 4, new ItemStack(ModItems.DREAMSTONE, 4), -1));
        list.add(sell(d, fair ? 3 : 5, new ItemStack(ModItems.SLEEP_GRASS, 4), -1));
        list.add(sell(d, fair ? 4 : 6, new ItemStack(ModItems.SLEEPY_SAND, 3), -1));
        list.add(sell(d, fair ? 7 : 10, new ItemStack(ModItems.SLEEP_SAPLING), 4));
        if (step >= 2) {
            list.add(sell(d, fair ? 6 : 8, new ItemStack(ModItems.MOON_GLASS, 2), -1));
            list.add(sell(d, fair ? 6 : 8, new ItemStack(ModItems.SHIFTING_BRICK, 4), -1));
            list.add(sell(d, fair ? 12 : 16, new ItemStack(ModItems.SONNIK_PAGE), 2));
            list.add(sell(d, fair ? 12 : 16, new ItemStack(ModItems.POTION_PAGE), 1));
            list.add(sell(d, fair ? 18 : 24, new ItemStack(ModItems.NIGHT_CANDLE), 1));
            // a flask with a dream in it: another Weaver's, or one out of his own sack; one a night
            list.add(sell(d, fair ? 12 : 16, com.windykindy49.dreamrift.core.Trials.forSale(player, night(player.getServer())), 1));
        }
        if (step >= 3) {
            list.add(sell(d, fair ? 24 : 32, new ItemStack(ModItems.RAW_ONIRITE), 2));
            // an essence of one of the great dreams, a different one each night
            String[] great = {"minecraft:elder_guardian", "minecraft:warden", "minecraft:ender_dragon"};
            list.add(sell(d, fair ? 36 : 48, DreamEssenceItem.of(great[Math.floorMod(night(player.getServer()), great.length)]), 1));
        }
        if (step >= 4) {
            list.add(sell(d, fair ? 30 : 40, new ItemStack(ModItems.NIGHTMARE_TROPHY), 2));
            list.add(sell(d, fair ? 48 : 64, new ItemStack(ModItems.MATURE_ONIRITE), 1));
        }
        return list;
    }

    /** Something has been bought of him: the scarce goods are counted, so that the same night gives no more of them. */
    public static void bought(ServerPlayerEntity player, TradeOffer offer) {
        Dreamer d = DreamerState.of(player);
        tonight(player.getServer(), d);
        if (offer.getMaxUses() < 9999) {
            d.bump("sandman.tonight.sold." + Registries.ITEM.getId(offer.getSellItem().getItem()).getPath(), 1);
        }
    }

    // ------------------------------------------------------------------------------------------------ orders

    /** The creature a scrap of whose dream he wants from this dreamer tonight. */
    public static EntityType<?> wanted(ServerPlayerEntity player) {
        long h = player.getUuid().getLeastSignificantBits() * 31L + night(player.getServer()) * 0x9E3779B97F4A7C15L + PlaneField.salt;
        h ^= h >>> 29;
        return ASKED.get((int)Math.floorMod(h, (long)ASKED.size()));
    }

    /** The three kinds of order he has for this dreamer tonight. */
    public static int[] tonightKinds(ServerPlayerEntity player) {
        if (fixed != null) {
            return fixed;
        }
        long h = player.getUuid().getMostSignificantBits() * 17L + night(player.getServer()) * 0xC2B2AE3D27D4EB4FL + PlaneField.salt;
        h ^= h >>> 31;
        // two of the kinds are left out tonight
        int first = (int)Math.floorMod(h, (long)KINDS), second = (int)Math.floorMod(h >>> 8, (long)(KINDS - 1));
        second = second >= first ? second + 1 : second;
        int[] out = new int[KINDS - 2];
        for (int kind = 0, i = 0; kind < KINDS; kind++) {
            if (kind != first && kind != second) {
                out[i++] = kind;
            }
        }
        return out;
    }

    private static boolean done(Dreamer d, int kind) {
        return d.count("sandman.tonight.done." + kind) > 0;
    }

    /** Whether the thing an order asks for has been done, so that it can be handed in. */
    private static boolean ready(ServerPlayerEntity player, Dreamer d, int kind) {
        if (kind == FRAGMENT) {
            return fragment(player, false);
        }
        if (kind == FISH) {
            return player.getInventory().count(ModItems.SLEEP_FISH) > 0;
        }
        return d.count("sandman.tonight." + (kind == GUIDE ? "guided" : kind == LIGHTHOUSE ? "lit" : "slain")) > 0;
    }

    private static boolean fragment(ServerPlayerEntity player, boolean take) {
        String want = Registries.ENTITY_TYPE.getId(wanted(player)).toString();
        for (int i = 0; i < player.getInventory().size(); i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (stack.isOf(ModItems.DREAM_FRAGMENT) && want.equals(DreamFragmentItem.mob(stack))) {
                if (take) {
                    stack.decrement(1);
                }
                return true;
            }
        }
        return false;
    }

    /** A lost dream has been led home by this dreamer. */
    public static void guided(ServerPlayerEntity player) {
        Dreamer d = DreamerState.of(player);
        tonight(player.getServer(), d);
        d.bump("sandman.tonight.guided", 1);
    }

    /** A lighthouse has been lit by this dreamer. */
    public static void lit(ServerPlayerEntity player) {
        Dreamer d = DreamerState.of(player);
        tonight(player.getServer(), d);
        d.bump("sandman.tonight.lit", 1);
    }

    /** The order for two has been done by this dreamer, as the one who carried the fire or the one who kept the lighthouse. */
    public static void paired(ServerPlayerEntity player) {
        Dreamer d = DreamerState.of(player);
        tonight(player.getServer(), d);
        d.bump("sandman.tonight.paired", 1);
    }

    /** The order that takes two: not one of the three of the night, but asked beside them whenever there is someone to do it with. */
    public static final int PAIR = 9;

    /** A wandering nightmare has been killed by this dreamer. */
    public static void slain(ServerPlayerEntity player) {
        Dreamer d = DreamerState.of(player);
        tonight(player.getServer(), d);
        d.bump("sandman.tonight.slain", 1);
        d.bump("wanderers_slain", 1);
        Sonnik.learn(player, "hunt");
    }

    private static void give(ServerPlayerEntity player, ItemStack stack) {
        if (!player.getInventory().insertStack(stack)) {
            ItemEntity drop = player.dropItem(stack, false);
            if (drop != null) {
                drop.setPickupDelay(0);
            }
        }
    }

    private static Text line(ServerPlayerEntity player, int kind) {
        return kind == FRAGMENT ? Text.translatable("message.dreamrift.order.fragment", wanted(player).getName())
            : Text.translatable("message.dreamrift.order." + (kind == GUIDE ? "guide" : kind == FISH ? "fish" : kind == LIGHTHOUSE ? "lighthouse" : "hunt"));
    }

    /**
     * The board by the stall is read: the three orders of tonight are told, and whatever has been done is handed in and paid for.
     * Returns how many orders were handed in by this reading.
     */
    public static int board(ServerPlayerEntity player) {
        Dreamer d = DreamerState.of(player);
        MinecraftServer server = player.getServer();
        tonight(server, d);
        int before = step(d), handed = 0;
        player.sendMessage(Text.translatable("message.dreamrift.order.title").formatted(Formatting.GOLD), false);
        int[] kinds = tonightKinds(player);
        for (int kind : kinds) {
            boolean was = done(d, kind);
            if (!was && ready(player, d, kind)) {
                if (kind == FRAGMENT) {
                    fragment(player, true);
                } else if (kind == FISH) {
                    player.getInventory().remove(s -> s.isOf(ModItems.SLEEP_FISH), 1, player.playerScreenHandler.getCraftingInput());
                }
                d.counters.put("sandman.tonight.done." + kind, 1);
                d.bump("sandman_orders", 1);
                starFor(player, d);
                handed++;
                give(player, new ItemStack(ModItems.DREAM, kind == HUNT || kind == LIGHTHOUSE ? 12 : 8));
                give(player, kind == FRAGMENT ? new ItemStack(ModItems.MOON_GLASS, 2) : kind == GUIDE ? new ItemStack(ModItems.SLEEP_SAPLING) : kind == FISH ? new ItemStack(ModItems.CLOUD_WOOL, 4)
                    : kind == LIGHTHOUSE ? new ItemStack(ModItems.WAYPOST) : new ItemStack(ModItems.NIGHTMARE_SCRAP));
            }
            boolean now = done(d, kind);
            MutableText text = Text.literal(now ? " ✔ " : " • ").append(line(player, kind));
            if (now && !was) {
                text.append(" ").append(Text.translatable("message.dreamrift.order.paid"));
            }
            player.sendMessage(text.formatted(now ? Formatting.GREEN : Formatting.YELLOW), false);
        }
        // the order for two is on the board when another walker is out on the plane to do it with, or when it has been done already
        boolean company = false;
        for (ServerPlayerEntity other : server.getPlayerManager().getPlayerList()) {
            company |= other != player && SleepManager.isDreaming(other) && Plane.is(other.getWorld());
        }
        boolean pairWas = done(d, PAIR), pairReady = d.count("sandman.tonight.paired") > 0;
        if (company || pairWas || pairReady) {
            if (!pairWas && pairReady) {
                d.counters.put("sandman.tonight.done." + PAIR, 1);
                d.bump("sandman_orders", 1);
                starFor(player, d);
                d.bump("pair_orders", 1);
                handed++;
                give(player, new ItemStack(ModItems.DREAM, 16));
                give(player, new ItemStack(ModItems.MOON_GLASS, 2));
            }
            boolean now = done(d, PAIR);
            MutableText text = Text.literal(now ? " ✔ " : " • ").append(Text.translatable("message.dreamrift.order.pair"));
            if (now && !pairWas) {
                text.append(" ").append(Text.translatable("message.dreamrift.order.paid"));
            }
            player.sendMessage(text.formatted(now ? Formatting.GREEN : Formatting.AQUA), false);
        }
        if (handed > 0) {
            player.getWorld().playSound(null, player.getBlockPos(), ModSounds.ORDER_DONE, SoundCategory.PLAYERS, 1.0F, 1.0F);
            Sonnik.learn(player, "orders");
            if (done(d, kinds[0]) && done(d, kinds[1]) && done(d, kinds[2]) && d.count("sandman.tonight.all") == 0) {
                // all three in one night: he is pleased
                d.counters.put("sandman.tonight.all", 1);
                d.bump("sandman_full_nights", 1);
                give(player, new ItemStack(ModItems.DREAM, 16));
                give(player, new ItemStack(ModItems.SONNIK_PAGE));
                player.sendMessage(Text.translatable("message.dreamrift.order.all").formatted(Formatting.GOLD), false);
            }
            int after = step(d);
            if (after > before) {
                player.sendMessage(Text.translatable("message.dreamrift.order.step", after).formatted(Formatting.LIGHT_PURPLE), false);
            }
        }
        int next = step(d) < STEPS.length ? STEPS[step(d)] - standing(d) : 0;
        player.sendMessage((next > 0 ? Text.translatable("message.dreamrift.order.standing", step(d), next) : Text.translatable("message.dreamrift.order.standing_top")).formatted(Formatting.GRAY), false);
        Sonnik.learn(player, "shop");
        return handed;
    }

    /** For checks: whether this order is done tonight. */
    public static boolean isDone(ServerPlayerEntity player, int kind) {
        Dreamer d = DreamerState.of(player);
        tonight(player.getServer(), d);
        return done(d, kind);
    }

    /** The ids of the goods on offer, for checks. */
    public static List<Identifier> goods(ServerPlayerEntity player) {
        List<Identifier> ids = new ArrayList<>();
        for (TradeOffer offer : offers(player)) {
            ids.add(Registries.ITEM.getId(offer.getSellItem().getItem()));
        }
        return ids;
    }

    /** The things on his list of creatures, for checks. */
    public static List<EntityType<?>> asked() {
        return ASKED;
    }

    static Item currency() {
        return ModItems.DREAM;
    }

    /** The third order done in one night earns a star. */
    private static void starFor(ServerPlayerEntity player, Dreamer d) {
        if (d.bump("sandman.tonight.orders", 1) == 3) {
            com.windykindy49.dreamrift.core.Stars.earn(player, "orders");
        }
    }
}
