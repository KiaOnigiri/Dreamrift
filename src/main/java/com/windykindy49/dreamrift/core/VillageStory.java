package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import net.minecraft.block.Blocks;
import net.minecraft.block.LanternBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.village.TradeOffer;

/**
 * The dreamers of a village. Every villager has a story three dreams long: in the first it is looking for something, in the second it is afraid,
 * in the third it finds what it sought. One dream of the story a night. A story gone through opens one trade with that villager that no one else has.
 */
public final class VillageStory {
    private static final String STAGE = "dreamrift.story.", DAY = "dreamrift.story_day.";

    private VillageStory() {
    }

    public static int stage(VillagerEntity v) {
        for (String t : v.getCommandTags()) {
            if (t.startsWith(STAGE)) {
                return Integer.parseInt(t.substring(STAGE.length()));
            }
        }
        return 0;
    }

    private static void setStage(VillagerEntity v, int stage, long day) {
        v.getCommandTags().removeIf(t -> t.startsWith(STAGE) || t.startsWith(DAY));
        v.addCommandTag(STAGE + stage);
        v.addCommandTag(DAY + day);
    }

    private static boolean dreamtToday(VillagerEntity v, long day) {
        return v.getCommandTags().contains(DAY + day);
    }

    /**
     * Someone is stepping into this villager's dream. Returns which dream of its story this one is (1, 2 or 3), or 0 when the story is told
     * or has had its dream for today. The second dream is a nightmare, by the rule that fits the villager's trade.
     */
    public static int enter(ServerPlayerEntity player, Dreamer d, VillagerEntity v) {
        long day = player.getServer().getOverworld().getTimeOfDay() / 24000L;
        int stage = stage(v);
        if (stage >= 3 || dreamtToday(v, day) || v.isBaby()) {
            return 0;
        }
        if (stage == 1 && d.nightmare.isEmpty()) {
            d.nightmare = Healing.fitting(v).id;
        }
        Sonnik.learn(player, "villagers");
        return stage + 1;
    }

    /** What the story puts into the villager's dream. */
    static void furnish(DreamWorld.Plan plan, ServerPlayerEntity player, Dreamer d, BlockPos o, BlockPos far) {
        if (d.story == 1) {
            // what it is looking for lies at the far end of its dream
            ItemEntity lost = new ItemEntity(plan.world, far.getX() + 0.5, far.getY() + 0.4, far.getZ() + 0.5, new ItemStack(ModItems.VILLAGER_KEEPSAKE), 0.0, 0.0, 0.0);
            lost.setNeverDespawn();
            lost.setPickupDelay(10);
            plan.world.spawnEntity(lost);
            player.sendMessage(Text.translatable("message.dreamrift.story.seeks").formatted(Formatting.LIGHT_PURPLE), false);
        } else if (d.story == 3) {
            for (int[] c : new int[][]{{-3, 1}, {3, 1}, {-3, 5}, {3, 5}}) {
                BlockPos at = o.add(c[0], 0, c[1]);
                if (plan.world.getBlockState(at).isAir()) {
                    plan.set(at, Blocks.SPRUCE_FENCE.getDefaultState());
                    plan.set(at.up(), Blocks.LANTERN.getDefaultState().with(LanternBlock.HANGING, false));
                }
            }
            player.sendMessage(Text.translatable("message.dreamrift.story.finds").formatted(Formatting.LIGHT_PURPLE), false);
        } else if (d.story == 2) {
            player.sendMessage(Text.translatable("message.dreamrift.story.fears").formatted(Formatting.DARK_RED), false);
        }
    }

    private static VillagerEntity real(ServerPlayerEntity player, Dreamer d) {
        ServerWorld where = player.getServer().getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(d.bodyWorld)));
        Entity e = where == null || d.hostUuid == null ? null : where.getEntity(d.hostUuid);
        return e instanceof VillagerEntity v ? v : null;
    }

    /** The dreamer of the dream is spoken to. Returns true when the story took the word (and no token is given this time). */
    public static boolean speak(ServerPlayerEntity player, Dreamer d, Entity keeper) {
        VillagerEntity v = real(player, d);
        if (v == null || d.story == 0) {
            return false;
        }
        long day = player.getServer().getOverworld().getTimeOfDay() / 24000L;
        ServerWorld world = player.getServerWorld();
        if (d.story == 1) {
            ItemStack held = player.getMainHandStack();
            if (!held.isOf(ModItems.VILLAGER_KEEPSAKE)) {
                return false;
            }
            held.decrement(1);
            setStage(v, 1, day);
            d.story = 0;
            player.sendMessage(Text.translatable("message.dreamrift.story.found").formatted(Formatting.GOLD), false);
        } else if (d.story == 3) {
            setStage(v, 3, day);
            d.story = 0;
            TradeOffer offer = special(v);
            v.getOffers().add(offer);
            // the first of what it will sell from now on is a gift, handed over on waking
            ItemStack gift = offer.getSellItem().copy();
            d.pending.add(gift.writeNbt(new net.minecraft.nbt.NbtCompound()));
            player.sendMessage(Text.translatable("message.dreamrift.story.told", gift.getName()).formatted(Formatting.GOLD), false);
            d.bump("stories", 1);
        } else {
            return false;
        }
        world.spawnParticles(ModParticles.DREAM_DUST, keeper.getX(), keeper.getBodyY(0.9), keeper.getZ(), 20, 0.3, 0.4, 0.3, 0.02);
        world.playSound(null, keeper.getBlockPos(), SoundEvents.ENTITY_VILLAGER_CELEBRATE, SoundCategory.NEUTRAL, 1.0F, 1.0F);
        return true;
    }

    /** Its nightmare was beaten in its dream: the second dream of the story is behind it. */
    public static void onHealed(ServerPlayerEntity player, Dreamer d, VillagerEntity v) {
        if (d.story == 2) {
            setStage(v, 2, player.getServer().getOverworld().getTimeOfDay() / 24000L);
            d.story = 0;
            player.sendMessage(Text.translatable("message.dreamrift.story.calmed").formatted(Formatting.GOLD), false);
        }
    }

    /** The one trade a told story opens: something of dreams, by the villager's trade. */
    /** The bench a villager of this profession works at, as a block to stand in its dream; null for one that has no trade. */
    public static net.minecraft.block.BlockState bench(String profession) {
        net.minecraft.util.Identifier id = net.minecraft.util.Identifier.tryParse(profession);
        if (id == null || !Registries.VILLAGER_PROFESSION.containsId(id)) {
            return null;
        }
        net.minecraft.village.VillagerProfession trade = Registries.VILLAGER_PROFESSION.get(id);
        if (trade == net.minecraft.village.VillagerProfession.NONE || trade == net.minecraft.village.VillagerProfession.NITWIT) {
            return null;
        }
        for (net.minecraft.registry.entry.RegistryEntry<net.minecraft.world.poi.PointOfInterestType> poi : Registries.POINT_OF_INTEREST_TYPE.getIndexedEntries()) {
            if (trade.acquirableWorkstation().test(poi)) {
                for (net.minecraft.block.BlockState state : poi.value().blockStates()) {
                    return state.getBlock().getDefaultState();
                }
            }
        }
        return null;
    }

    public static TradeOffer special(VillagerEntity v) {
        String trade = Registries.VILLAGER_PROFESSION.getId(v.getVillagerData().getProfession()).getPath();
        ItemStack sell;
        int price;
        switch (trade) {
            case "farmer" -> {
                sell = new ItemStack(ModItems.SLEEP_GRASS, 4);
                price = 2;
            }
            case "librarian" -> {
                sell = new ItemStack(ModItems.POTION_PAGE);
                price = 8;
            }
            case "cleric" -> {
                sell = new ItemStack(ModItems.MOON_WATER);
                price = 3;
            }
            case "cartographer" -> {
                sell = new ItemStack(ModItems.SONNIK_PAGE);
                price = 6;
            }
            case "shepherd" -> {
                sell = new ItemStack(ModItems.DREAM_THREAD, 2);
                price = 3;
            }
            case "fletcher" -> {
                sell = new ItemStack(ModItems.SLEEPY_DART, 4);
                price = 2;
            }
            case "armorer", "weaponsmith", "toolsmith" -> {
                sell = new ItemStack(ModItems.NIGHT_LIGHT);
                price = 6;
            }
            case "fisherman" -> {
                sell = new ItemStack(ModItems.DREAM_POLLEN, 6);
                price = 4;
            }
            default -> {
                sell = new ItemStack(ModItems.DREAM_POLLEN, 4);
                price = 4;
            }
        }
        return new TradeOffer(new ItemStack(Items.EMERALD, price), sell, 8, 5, 0.05F);
    }
}
