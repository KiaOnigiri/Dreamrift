package com.windykindy49.dreamrift.core;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.windykindy49.dreamrift.registry.ModEffects;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/**
 * The morning after a dream. What was done in the dream earns gifts for the waking world; one of the earned is taken, and it lasts till noon.
 * Only a full sleep one woke from by oneself brings a gift.
 */
public final class Gifts {
    public static final String RESTED = "rested", FEARLESS = "fearless", INSPIRATION = "inspiration", GRATITUDE = "gratitude", CALM = "calm";
    public static final List<String> ALL = List.of(RESTED, FEARLESS, INSPIRATION, GRATITUDE, CALM);
    /** Dreams to gather in one sleep to wake rested. */
    public static final int RESTED_DREAMS = 30;

    private Gifts() {
    }

    public static void init() {
        CommandRegistrationCallback.EVENT.register((dispatcher, access, env) -> dispatcher.register(CommandManager.literal("dreamgift")
            .then(CommandManager.argument("gift", StringArgumentType.word()).executes(ctx -> {
                ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                return claim(player, StringArgumentType.getString(ctx, "gift")) ? 1 : 0;
            }))));
    }

    /** Ticks from now till noon; a gift taken after noon still lasts a little while. */
    public static int tillNoon(ServerPlayerEntity player) {
        long tod = player.getServer().getOverworld().getTimeOfDay() % 24000L;
        return tod < 6000L ? (int)(6000L - tod) : tod >= 22000L ? (int)(30000L - tod) : 2400;
    }

    /** Called when a dreamer wakes. Sorts out what the sleep has earned and hands it over, or asks which to take. */
    public static void onWake(ServerPlayerEntity player, Dreamer d, boolean own, boolean full, boolean ownDream, boolean wasNightmare) {
        d.gifts.clear();
        if (!own || !full) {
            d.earned.clear();
            return;
        }
        if (d.dreamsThisSleep >= RESTED_DREAMS) {
            d.earned.add(RESTED);
        }
        // there is no calm for one a part of whose memory is in another's hands
        if (ownDream && !wasNightmare && d.earned.isEmpty() && !Uninvited.robbed(d)) {
            d.earned.add(CALM);
        }
        List<String> earned = new ArrayList<>();
        for (String g : ALL) {
            if (d.earned.contains(g)) {
                earned.add(g);
            }
        }
        d.earned.clear();
        if (earned.isEmpty()) {
            return;
        }
        Sonnik.learn(player, "gifts");
        if (earned.size() == 1) {
            give(player, d, earned.get(0));
            return;
        }
        d.gifts.addAll(earned);
        MutableText line = Text.translatable("message.dreamrift.gift.choose").formatted(Formatting.GOLD);
        for (String g : earned) {
            line.append(Text.literal(" "));
            line.append(Text.literal("[").append(Text.translatable("gift.dreamrift." + g)).append("]").styled(st -> st.withColor(Formatting.YELLOW)
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/dreamgift " + g))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Text.translatable("gift.dreamrift." + g + ".hint")))));
        }
        player.sendMessage(line, false);
    }

    public static boolean claim(ServerPlayerEntity player, String gift) {
        Dreamer d = DreamerState.of(player);
        if (!d.gifts.contains(gift)) {
            player.sendMessage(Text.translatable("message.dreamrift.gift.none").formatted(Formatting.GRAY), true);
            return false;
        }
        d.gifts.clear();
        give(player, d, gift);
        return true;
    }

    private static void give(ServerPlayerEntity player, Dreamer d, String gift) {
        int ticks = tillNoon(player);
        StatusEffect effect = switch (gift) {
            case RESTED -> ModEffects.RESTED;
            case FEARLESS -> ModEffects.FEARLESS;
            case INSPIRATION -> ModEffects.INSPIRATION;
            default -> null;
        };
        if (effect != null) {
            player.addStatusEffect(new StatusEffectInstance(effect, ticks, 0, true, false, true));
        } else if (gift.equals(CALM)) {
            player.getHungerManager().setFoodLevel(20);
            player.getHungerManager().setSaturationLevel(Math.max(player.getHungerManager().getSaturationLevel(), 12.0F));
        } else if (gift.equals(GRATITUDE)) {
            Healing.thank(player, d);
        }
        d.bump("gifts", 1);
        player.sendMessage(Text.translatable("message.dreamrift.gift.taken", Text.translatable("gift.dreamrift." + gift), Text.translatable("gift.dreamrift." + gift + ".hint")).formatted(Formatting.GOLD), false);
        player.getWorld().playSound(null, player.getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 1.0F, 1.0F);
    }
}
