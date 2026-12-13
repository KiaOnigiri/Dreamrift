package com.windykindy49.dreamrift.item;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.List;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/** A page of the story of the First Dreamer. There are twelve, and together they tell where the Eater of dreams came from. */
public class StoryPageItem extends Item {
    public static final int PAGES = 12;

    public StoryPageItem(Settings settings) {
        super(settings);
    }

    public static ItemStack of(int page) {
        ItemStack stack = new ItemStack(ModItems.STORY_PAGE);
        stack.getOrCreateNbt().putInt("Page", page);
        return stack;
    }

    /** The first page this dreamer has neither read nor been handed yet. */
    public static ItemStack next(Dreamer d) {
        for (int i = 1; i <= PAGES; i++) {
            if (!d.known.contains("story." + i) && d.known.add("story_given." + i)) {
                return of(i);
            }
        }
        return of(1 + (int)(Math.random() * PAGES));
    }

    public static int page(ItemStack stack) {
        return stack.hasNbt() ? stack.getNbt().getInt("Page") : 0;
    }

    public static int read(Dreamer d) {
        int n = 0;
        for (int i = 1; i <= PAGES; i++) {
            if (d.known.contains("story." + i)) {
                n++;
            }
        }
        return n;
    }

    @Override
    public Text getName(ItemStack stack) {
        int page = page(stack);
        return page > 0 ? Text.translatable("item.dreamrift.story_page.of", page) : super.getName(stack);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        int page = page(stack);
        if (user instanceof ServerPlayerEntity player && page >= 1 && page <= PAGES) {
            Dreamer d = DreamerState.of(player);
            boolean fresh = d.known.add("story." + page);
            player.sendMessage(Text.translatable("story.dreamrift.title", page).formatted(Formatting.GOLD), false);
            player.sendMessage(Text.translatable("story.dreamrift." + page).formatted(Formatting.ITALIC), false);
            world.playSound(null, user.getX(), user.getY(), user.getZ(), ModSounds.PAGE_TURN, SoundCategory.PLAYERS, 0.8F, 0.9F);
            if (fresh) {
                Sonnik.learn(player, "story");
                if (read(d) == PAGES) {
                    player.sendMessage(Text.translatable("message.dreamrift.story.whole").formatted(Formatting.LIGHT_PURPLE), false);
                    com.windykindy49.dreamrift.core.FirstDreamer.whole(player);
                }
            }
        }
        return TypedActionResult.success(stack, world.isClient());
    }

    @Override
    public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.translatable("item.dreamrift.story_page.hint").formatted(Formatting.GRAY));
    }
}
