package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModSounds;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;

/**
 * The last step of a dreamer: the Weaver. It opens to one who has beaten the Eater of Dreams. A Weaver goes into the Source, where no one
 * else is let, and chooses the rule a seed of nightmare carries instead of leaving it to the seed.
 */
public final class Weaver {
    private Weaver() {
    }

    public static boolean is(Dreamer d) {
        return d != null && d.rank >= Dreamer.RANK_WEAVER;
    }

    public static boolean is(ServerPlayerEntity player) {
        return is(DreamerState.of(player));
    }

    /** The Eater is beaten: whoever had a hand in it is a Weaver from now on. */
    public static void become(ServerPlayerEntity player) {
        Dreamer d = DreamerState.of(player);
        if (d.rank >= Dreamer.RANK_WEAVER) {
            return;
        }
        d.rank = Dreamer.RANK_WEAVER;
        player.sendMessage(Text.translatable("message.dreamrift.rank.weaver").formatted(Formatting.GOLD), false);
        player.playSound(ModSounds.WEAVER, SoundCategory.PLAYERS, 1.0F, 1.0F);
        Sonnik.learn(player, "weaver");
        Sonnik.learn(player, "source");
    }

    // ------------------------------------------------------------------------------------------------ the seed and its rule

    /** The rule a seed has been told to carry; null if it was left to choose for itself. */
    public static Fear ruleOf(ItemStack seed) {
        return seed.hasNbt() && seed.getNbt().contains("Rule") ? Fear.byId(seed.getNbt().getString("Rule")) : null;
    }

    /** The rules this dreamer may give a seed: those of their own Book of fears, in the order the book has them. */
    public static List<Fear> rules(Dreamer d) {
        List<Fear> out = new ArrayList<>();
        for (Fear f : Fear.values()) {
            if (Fear.solved(d, f)) {
                out.add(f);
            }
        }
        return out;
    }

    /**
     * A Weaver turns the seed over in the hand: it takes the next rule of their Book of fears, and after the last one none again.
     * Returns false if this player cannot choose (no Weaver, or no rule solved yet).
     */
    public static boolean turn(ServerPlayerEntity player, ItemStack seed) {
        Dreamer d = DreamerState.of(player);
        if (!is(d)) {
            return false;
        }
        List<Fear> rules = rules(d);
        if (rules.isEmpty()) {
            player.sendMessage(Text.translatable("message.dreamrift.seed.no_rules").formatted(Formatting.GRAY), true);
            return true;
        }
        Fear now = ruleOf(seed);
        int at = now == null ? -1 : rules.indexOf(now);
        ItemStack one = seed;
        if (seed.getCount() > 1) {
            // a rule is given to one seed, not to the handful
            one = seed.split(1);
        }
        if (at + 1 >= rules.size()) {
            if (one.hasNbt()) {
                one.getNbt().remove("Rule");
                if (one.getNbt().isEmpty()) {
                    one.setNbt(null);
                }
            }
            player.sendMessage(Text.translatable("message.dreamrift.seed.rule_none").formatted(Formatting.GRAY), true);
        } else {
            Fear next = rules.get(at + 1);
            one.getOrCreateNbt().putString("Rule", next.id);
            player.sendMessage(Text.translatable("message.dreamrift.seed.rule", Text.translatable("fear.dreamrift." + next.id)).formatted(Formatting.DARK_RED), true);
        }
        if (one != seed && !player.getInventory().insertStack(one)) {
            player.dropItem(one, false);
        }
        player.playSound(ModSounds.SEED_RULE, SoundCategory.PLAYERS, 0.8F, 1.0F);
        Sonnik.learn(player, "weaver");
        return true;
    }

    /**
     * The rule a seed sows when this player plants it: the one it carries, if the planter is a Weaver who has solved that rule themselves;
     * otherwise one of the seed's own choosing.
     */
    public static String sown(ServerPlayerEntity planter, ItemStack seed) {
        Fear chosen = ruleOf(seed);
        Dreamer d = DreamerState.of(planter);
        if (chosen != null && is(d) && Fear.solved(d, chosen)) {
            return chosen.id;
        }
        return Fear.values()[planter.getRandom().nextInt(Fear.values().length)].id;
    }

    /** Whether the thing is a seed of nightmare. */
    public static boolean seed(ItemStack stack) {
        return stack.isOf(ModItems.NIGHTMARE_SEED);
    }
}
