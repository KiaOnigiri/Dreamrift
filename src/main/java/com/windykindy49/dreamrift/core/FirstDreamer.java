package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.item.StoryPageItem;
import com.windykindy49.dreamrift.plane.FirstDream;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.plane.PlaneField;
import com.windykindy49.dreamrift.plane.PlanePlaces;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/**
 * Where the pages of the story of the First Dreamer lie about the plane. There are twelve. Four are among the ruins, four in the
 * reading rooms, four in the knots of another's memory: each kind of place gives the next page of its four that this dreamer has
 * not read. The twelve together tell where the Eater of dreams came from, and write the way to the last pier onto the compass.
 */
public final class FirstDreamer {
    public static final int PAGES = StoryPageItem.PAGES;
    /** Where pages lie: each kind of place has four of them, in this order. */
    public static final int RUINS = 0, ROOMS = 1, MAZES = 2;
    /** Among the ruins a page lies in the first one walks into, and in every third after it. */
    public static int EVERY_RUIN = 3;

    private FirstDreamer() {
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            ServerWorld plane = Plane.world(server);
            if (plane == null || server.getTicks() % 20 != 0) {
                return;
            }
            for (ServerPlayerEntity player : plane.getPlayers()) {
                if (!SleepManager.isDreaming(player) || player.getY() < PlaneField.level(player.getBlockX(), player.getBlockZ())) {
                    continue;
                }
                PlaneField.Island island = PlanePlaces.islandAt(player.getBlockPos());
                if (island != null && island.kind() == PlaneField.RUIN && Math.abs(player.getBlockX() - island.x()) <= 3 && Math.abs(player.getBlockZ() - island.z()) <= 3) {
                    ruin(player, island);
                }
            }
        });
    }

    /** A dreamer stands in the middle of a ruin. The first time for this ruin it is counted, and now and then a page lies there. Returns the page found, or 0. */
    public static int ruin(ServerPlayerEntity player, PlaneField.Island island) {
        Dreamer d = DreamerState.of(player);
        if (!d.known.add("ruin_seen." + island.x() + "_" + island.z())) {
            return 0;
        }
        int n = d.bump("ruins_walked", 1);
        scrap(player, island);
        return n % EVERY_RUIN == 1 % EVERY_RUIN ? find(player, RUINS) : 0;
    }

    /** How often a ruin has a scrap of a dream lying in it for one who walks into it for the first time: so many times in ten. */
    public static int SCRAP_IN_TEN = 3;
    /** For the tests: whether the next ruin has a scrap in it, if not as chance has it. */
    public static Boolean scrapLies;
    /** The creatures whose dreams the ruins are littered with: the common ones, such as anyone has dreamt beside. */
    private static final java.util.List<net.minecraft.entity.EntityType<?>> SCRAPS = java.util.List.of(net.minecraft.entity.EntityType.COW, net.minecraft.entity.EntityType.SHEEP, net.minecraft.entity.EntityType.PIG,
        net.minecraft.entity.EntityType.CHICKEN, net.minecraft.entity.EntityType.HORSE, net.minecraft.entity.EntityType.WOLF, net.minecraft.entity.EntityType.CAT, net.minecraft.entity.EntityType.FOX,
        net.minecraft.entity.EntityType.RABBIT, net.minecraft.entity.EntityType.BAT, net.minecraft.entity.EntityType.ZOMBIE, net.minecraft.entity.EntityType.SKELETON,
        net.minecraft.entity.EntityType.SPIDER, net.minecraft.entity.EntityType.CREEPER);

    /** In three ruins of ten a scrap of somebody's dream lies in the middle, for whoever walks in for the first time: of a common creature, which one is chance. */
    private static void scrap(ServerPlayerEntity player, PlaneField.Island island) {
        if (scrapLies != null ? !scrapLies : player.getRandom().nextInt(10) >= SCRAP_IN_TEN) {
            return;
        }
        net.minecraft.item.ItemStack scrap = com.windykindy49.dreamrift.item.DreamFragmentItem.of(SCRAPS.get(player.getRandom().nextInt(SCRAPS.size())));
        if (!player.getInventory().insertStack(scrap)) {
            player.dropItem(scrap, false);
        }
        player.sendMessage(net.minecraft.text.Text.translatable("message.dreamrift.ruin.scrap").formatted(net.minecraft.util.Formatting.LIGHT_PURPLE), true);
        player.playSound(com.windykindy49.dreamrift.registry.ModSounds.PAGE_FOUND, net.minecraft.sound.SoundCategory.PLAYERS, 0.7F, 1.3F);
        DreamerState.of(player).bump("ruin_scraps", 1);
    }

    public static boolean has(Dreamer d, int page) {
        return d.known.contains("story." + page);
    }

    public static boolean whole(Dreamer d) {
        return StoryPageItem.read(d) == PAGES;
    }

    /**
     * The next page of a kind of place for a dreamer: the first of its four they have neither read nor been handed; if every one they
     * have not read was handed to them already, the first of those again, for a page may be lost. 0 when they have read all four.
     */
    public static int next(Dreamer d, int set) {
        int again = 0;
        for (int page = set * 4 + 1; page <= set * 4 + 4; page++) {
            if (has(d, page)) {
                continue;
            }
            if (!d.known.contains("story_given." + page)) {
                return page;
            }
            again = again == 0 ? page : again;
        }
        return again;
    }

    /** A dreamer has come upon a page in a place of this kind: it is put into their hands. Returns which page, or 0 if this kind of place has no more for them. */
    public static int find(ServerPlayerEntity player, int set) {
        Dreamer d = DreamerState.of(player);
        int page = next(d, set);
        if (page == 0) {
            return 0;
        }
        d.known.add("story_given." + page);
        ItemStack stack = StoryPageItem.of(page);
        Text name = stack.getName();
        if (!player.getInventory().insertStack(stack)) {
            player.dropItem(stack, false);
        }
        player.sendMessage(Text.translatable("message.dreamrift.page.found", name).formatted(Formatting.GOLD), false);
        player.playSound(ModSounds.PAGE_FOUND, SoundCategory.PLAYERS, 1.0F, 1.0F);
        if (player.getWorld() instanceof ServerWorld world) {
            world.spawnParticles(ModParticles.DREAM_DUST, player.getX(), player.getY() + 1.2, player.getZ(), 30, 0.5, 0.6, 0.5, 0.03);
        }
        Sonnik.learn(player, "story");
        return page;
    }

    /** The twelfth page is read: the story is whole, and the way to the last pier is on the compass. */
    public static void whole(ServerPlayerEntity player) {
        Dreamer d = DreamerState.of(player);
        d.known.add("entry.last_pier");
        FirstDream.Spot spot = FirstDream.spot();
        if (spot != null) {
            PlanePlaces.pin(d, spot.pier().up(), "last_pier");
        }
        player.playSound(ModSounds.STORY_WHOLE, SoundCategory.PLAYERS, 1.0F, 1.0F);
    }
}
