package com.windykindy49.dreamrift;

import com.windykindy49.dreamrift.block.DreamerHeadboardBlock;
import com.windykindy49.dreamrift.block.SleepHourglassBlock;
import com.windykindy49.dreamrift.core.DayDiary;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Visits;
import com.windykindy49.dreamrift.entity.DrowserEntity;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.enums.BedPart;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.Item;
import com.windykindy49.dreamrift.core.Dreamer;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;
import net.minecraft.world.Heightmap;

/** A walk through the mod for the camera: a real client joins, and the server leads it from scene to scene while it takes pictures. Never shipped. */
public final class DevGallery {
    private static ServerPlayerEntity viewer;
    private static int t = -1;
    private static int Y;

    private DevGallery() {
    }

    public static void init() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (viewer == null && !handler.player.getGameProfile().getName().equals("Sleeper")) {
                viewer = handler.player;
                t = 0;
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(DevGallery::tick);
    }

    private static MobEntity still(ServerWorld w, MobEntity e, double x, double y, double z, float yaw) {
        e.refreshPositionAndAngles(x, y, z, yaw, 0.0F);
        e.setAiDisabled(true);
        e.setPersistent();
        e.bodyYaw = yaw;
        e.headYaw = yaw;
        w.spawnEntity(e);
        return e;
    }

    /** How far the walk has come. */
    static int now() {
        return t;
    }

    private static void tick(MinecraftServer server) {
        if (viewer == null || t < 0) {
            return;
        }
        t++;
        // (on a slow machine the ground of a new place comes late, and one falls: that must not end the walk)
        viewer.getAbilities().invulnerable = true;
        ServerWorld w = server.getOverworld();
        if (t == 20) {
            w.getGameRules().get(GameRules.DO_MOB_SPAWNING).set(false, server);
            w.getGameRules().get(GameRules.DO_DAYLIGHT_CYCLE).set(false, server);
            w.setTimeOfDay(15000L);
            Y = w.getTopY(Heightmap.Type.WORLD_SURFACE, 0, 0);
            viewer.changeGameMode(GameMode.SURVIVAL);
            viewer.getInventory().clear();
            Item[] bar = {ModItems.DREAM, ModItems.DREAM_POLLEN, ModItems.SLEEP_CORE, ModItems.TANGLED_THREAD, ModItems.SLEEPY_SAND, ModItems.DREAM_VIAL, ModItems.SONNIK, ModItems.MOTH_NET, ModItems.HAND_BELL};
            for (int i = 0; i < bar.length; i++) {
                viewer.getInventory().setStack(i, new ItemStack(bar[i]));
            }
            Item[] more = {ModItems.TRAVEL_PILLOW, ModItems.SONNIK_PAGE, ModItems.CAUGHT_MOTH, ModItems.INVIGORATING_BREW, ModItems.DREAMER_HEADBOARD, ModItems.MOTH_LANTERN, ModItems.SLEEP_HOURGLASS,
                ModItems.ALARM_CLOCK, ModItems.STONE_BED};
            for (int i = 0; i < more.length; i++) {
                viewer.getInventory().setStack(9 + i, new ItemStack(more[i]));
            }
            // a row of the blocks, two blocks up on a wall of quartz so they can be seen
            for (int x = -5; x <= 5; x++) {
                w.setBlockState(new BlockPos(x, Y, 4), Blocks.SMOOTH_QUARTZ.getDefaultState());
            }
            w.setBlockState(new BlockPos(-5, Y + 1, 4), ModBlocks.DREAMER_HEADBOARD.getDefaultState().with(DreamerHeadboardBlock.FACING, Direction.NORTH).with(DreamerHeadboardBlock.LIT, true));
            w.setBlockState(new BlockPos(-4, Y + 1, 4), ModBlocks.MOTH_LANTERN.getDefaultState());
            w.setBlockState(new BlockPos(-3, Y + 1, 4), ModBlocks.SLEEP_HOURGLASS.getDefaultState().with(SleepHourglassBlock.SETTING, 2));
            w.setBlockState(new BlockPos(-2, Y + 1, 4), ModBlocks.ALARM_CLOCK.getDefaultState());
            w.setBlockState(new BlockPos(-1, Y + 1, 4), ModBlocks.STONE_BED.getDefaultState());
            w.setBlockState(new BlockPos(0, Y + 1, 4), ModBlocks.DREAMSTONE.getDefaultState());
            w.setBlockState(new BlockPos(1, Y + 1, 4), ModBlocks.CLOUD_WOOL.getDefaultState());
            w.setBlockState(new BlockPos(2, Y + 1, 4), ModBlocks.DREAM_GLAZE.getDefaultState());
            w.setBlockState(new BlockPos(3, Y + 1, 4), ModBlocks.DREAM_LODE.getDefaultState());
            w.setBlockState(new BlockPos(4, Y + 1, 4), ModBlocks.SLEEP_HOURGLASS.getDefaultState().with(SleepHourglassBlock.SETTING, 0));
            for (int x = -6; x <= 6; x++) {
                for (int y = 0; y < 4; y++) {
                    w.setBlockState(new BlockPos(x, Y + y, 6), Blocks.DEEPSLATE_TILES.getDefaultState());
                }
            }
            viewer.teleport(w, 0.5, Y, -0.5, 0.0F, 8.0F);
        }
        if (t == 200) {
            // the creatures, close
            still(w, ModEntities.DREAM_MOTH.create(w), 18.5, Y + 1.4, 3.5, 180.0F);
            DrowserEntity d = ModEntities.DROWSER.create(w);
            still(w, d, 20.5, Y + 1.2, 3.5, 180.0F);
            still(w, ModEntities.SLEEPLESS.create(w), 22.5, Y, 3.5, 180.0F);
            for (int x = 16; x <= 25; x++) {
                for (int y = 0; y < 5; y++) {
                    w.setBlockState(new BlockPos(x, Y + y, 6), Blocks.SMOOTH_QUARTZ.getDefaultState());
                }
            }
            w.setBlockState(new BlockPos(17, Y, 3), Blocks.POPPY.getDefaultState());
            w.setBlockState(new BlockPos(24, Y, 3), ModBlocks.MOTH_LANTERN.getDefaultState());
            viewer.teleport(w, 20.5, Y, -0.5, 0.0F, 0.0F);
        }
        if (t == 330) {
            viewer.teleport(w, 22.5, Y, 1.0, 0.0F, -18.0F);
        }
        if (t == 420) {
            // a bedroom, and someone asleep in it
            BlockPos foot = new BlockPos(40, Y, 2);
            w.setBlockState(foot, Blocks.PURPLE_BED.getDefaultState().with(BedBlock.FACING, Direction.SOUTH).with(BedBlock.PART, BedPart.FOOT));
            w.setBlockState(foot.south(), Blocks.PURPLE_BED.getDefaultState().with(BedBlock.FACING, Direction.SOUTH).with(BedBlock.PART, BedPart.HEAD));
            w.setBlockState(foot.south(2), ModBlocks.DREAMER_HEADBOARD.getDefaultState().with(DreamerHeadboardBlock.FACING, Direction.NORTH).with(DreamerHeadboardBlock.LIT, true));
            w.setBlockState(foot.south().east(), ModBlocks.SLEEP_HOURGLASS.getDefaultState());
            w.setBlockState(foot.south().west(), ModBlocks.MOTH_LANTERN.getDefaultState());
            for (int x = 36; x <= 44; x++) {
                for (int z = -3; z <= 5; z++) {
                    w.setBlockState(new BlockPos(x, Y - 1, z), Blocks.SPRUCE_PLANKS.getDefaultState());
                    if (x == 36 || x == 44 || z == 5) {
                        w.setBlockState(new BlockPos(x, Y, z), Blocks.BOOKSHELF.getDefaultState());
                        w.setBlockState(new BlockPos(x, Y + 1, z), Blocks.STRIPPED_SPRUCE_LOG.getDefaultState());
                    }
                }
            }
            ServerPlayerEntity sleeper = DevSelfTest.fakePlayer(server, "Sleeper");
            sleeper.teleport(w, 42.5, Y, 1.5, 0.0F, 0.0F);
            DreamerState.of(sleeper).awakened = true;
            SleepManager.fallAsleep(sleeper, false);
            viewer.teleport(w, 40.5, Y, -2.5, 0.0F, 22.0F);
        }
        if (t == 560) {
            // the viewer's own dream: a lived-in place, a fall, a death, a storm
            DreamerState.of(viewer).awakened = true;
            viewer.teleport(w, 60.5, Y, 60.5, 0.0F, 0.0F);
            for (BlockPos q : BlockPos.iterate(56, Y - 1, 56, 64, Y - 1, 64)) {
                w.setBlockState(q, (q.getX() + q.getZ()) % 2 == 0 ? Blocks.MOSS_BLOCK.getDefaultState() : Blocks.GRASS_BLOCK.getDefaultState());
            }
            w.setBlockState(new BlockPos(58, Y, 58), Blocks.OAK_LOG.getDefaultState());
            w.setBlockState(new BlockPos(58, Y + 1, 58), Blocks.OAK_LOG.getDefaultState());
            w.setBlockState(new BlockPos(58, Y + 2, 58), Blocks.OAK_LEAVES.getDefaultState());
            w.setBlockState(new BlockPos(62, Y, 62), Blocks.CRAFTING_TABLE.getDefaultState());
            w.setBlockState(new BlockPos(62, Y, 58), Blocks.LANTERN.getDefaultState());
        }
        if (t == 570) {
            viewer.setOnGround(true);
            for (int i = 0; i < 30; i++) {
                Visits.mark(viewer, DreamerState.of(viewer), 0L);
            }
            DayDiary.note(viewer, DayDiary.KILLED_BY, "minecraft:spider", 100);
            DayDiary.note(viewer, DayDiary.FALL, "", 60);
            DayDiary.note(viewer, DayDiary.ORE, "minecraft:diamond_ore", 50);
            viewer.teleport(w, 40.5, Y, 1.0, 0.0F, 0.0F);
            w.setTimeOfDay(15000L);
        }
        if (t == 580) {
            viewer.trySleep(new BlockPos(40, Y, 3));
        }
        if (t == 700 && SleepManager.isDreaming(viewer)) {
            BlockPos o = DreamWorld.origin(DreamerState.of(viewer).plot);
            viewer.teleport(DreamWorld.world(server), o.getX() + 3.5, o.getY() + 5.0, o.getZ() - 6.5, 10.0F, 18.0F);
            viewer.getAbilities().allowFlying = true;
            viewer.getAbilities().flying = true;
            viewer.sendAbilitiesUpdate();
        }
        if (t == 820 && SleepManager.isDreaming(viewer)) {
            BlockPos o = DreamWorld.origin(DreamerState.of(viewer).plot);
            viewer.teleport(DreamWorld.world(server), o.getX() + 0.5, o.getY() + 14.0, o.getZ() - 22.5, 0.0F, 24.0F);
        }
        if (t == 940 && SleepManager.isDreaming(viewer)) {
            BlockPos o = DreamWorld.origin(DreamerState.of(viewer).plot);
            viewer.teleport(DreamWorld.world(server), o.getX() + 0.5, o.getY() + 6.0, o.getZ() + 0.5, 90.0F, -62.0F);
        }
        if (t == 1060 && SleepManager.isDreaming(viewer)) {
            java.util.List<com.windykindy49.dreamrift.entity.ShadeEntity> shades = DreamWorld.world(server).getEntitiesByClass(com.windykindy49.dreamrift.entity.ShadeEntity.class,
                viewer.getBoundingBox().expand(90.0), e -> true);
            if (!shades.isEmpty()) {
                com.windykindy49.dreamrift.entity.ShadeEntity s = shades.get(0);
                s.setAiDisabled(true);
                viewer.teleport(DreamWorld.world(server), s.getX(), s.getY() + 0.3, s.getZ() - 4.0, 0.0F, 0.0F);
            }
        }
        if (t == 1180) {
            if (SleepManager.isDreaming(viewer)) {
                SleepManager.wake(viewer, SleepManager.Wake.SELF, 0.0F, null);
            }
            land();
        }
        if (t == 1190) {
            // the things of the third stage in a row, and the hanging ones under a beam
            w.setTimeOfDay(15000L);
            viewer.getInventory().clear();
            Item[] bar = {ModItems.DREAM_THREAD, ModItems.MOON_WATER, ModItems.NIGHTMARE_SCRAP, ModItems.NIGHTMARE_SEED, ModItems.POTION_PAGE, ModItems.LULLABY_FLUTE, ModItems.SLEEPY_TEA, ModItems.SLEEPY_DART};
            for (int i = 0; i < bar.length; i++) {
                viewer.getInventory().setStack(i, new ItemStack(bar[i]));
            }
            viewer.getInventory().setStack(8, com.windykindy49.dreamrift.item.DreamEssenceItem.of(EntityType.COW));
            int x0 = 120;
            for (int x = x0 - 7; x <= x0 + 7; x++) {
                w.setBlockState(new BlockPos(x, Y, 4), Blocks.SMOOTH_QUARTZ.getDefaultState());
                w.setBlockState(new BlockPos(x, Y + 4, 4), Blocks.SPRUCE_PLANKS.getDefaultState());
                for (int y = 0; y < 5; y++) {
                    w.setBlockState(new BlockPos(x, Y + y, 6), Blocks.DEEPSLATE_TILES.getDefaultState());
                }
            }
            net.minecraft.block.BlockState[] row = {ModBlocks.SPINNING_WHEEL.getDefaultState(), ModBlocks.DREAM_STILL.getDefaultState(),
                ModBlocks.MOON_BASIN.getDefaultState().with(com.windykindy49.dreamrift.block.MoonBasinBlock.WATER, 3),
                ModBlocks.INTERPRETER_TABLE.getDefaultState().with(com.windykindy49.dreamrift.block.InterpreterTableBlock.BOOK, true),
                ModBlocks.MUSIC_BOX.getDefaultState().with(com.windykindy49.dreamrift.block.SleepBlocks.MusicBox.PLAYING, true), ModBlocks.MUSIC_BOX.getDefaultState(),
                ModBlocks.NIGHT_LIGHT.getDefaultState(), ModBlocks.SLEEP_INCENSE.getDefaultState().with(com.windykindy49.dreamrift.block.SleepBlocks.Incense.LIT, true),
                ModBlocks.SLEEP_TRAP.getDefaultState(), ModBlocks.BED_LEASH.getDefaultState(), ModBlocks.DREAM_FLAME.getDefaultState(),
                ModBlocks.NIGHTMARE_TRACE.getDefaultState(), ModBlocks.NIGHTMARE_TRACE.getDefaultState().with(com.windykindy49.dreamrift.block.NightmareBlocks.Trace.KIND, 1)};
            for (int i = 0; i < row.length; i++) {
                w.setBlockState(new BlockPos(x0 - 6 + i, Y + 1, 4), row[i], 2);
            }
            w.setBlockState(new BlockPos(x0 - 2, Y + 3, 4), ModBlocks.WIND_CHIMES.getDefaultState(), 2);
            w.setBlockState(new BlockPos(x0 + 2, Y + 3, 4), ModBlocks.DREAM_MOBILE.getDefaultState().with(com.windykindy49.dreamrift.block.DreamMobileBlock.FILLED, true), 2);
            w.setBlockState(new BlockPos(x0 - 8, Y, 3), Blocks.GRASS_BLOCK.getDefaultState());
            w.setBlockState(new BlockPos(x0 - 8, Y + 1, 3), ModBlocks.SLEEP_GRASS.getDefaultState(), 2);
            viewer.teleport(w, x0 + 0.5, Y, -1.5, 0.0F, 2.0F);
        }
        if (t == 1320) {
            viewer.teleport(w, 120 - 3.5, Y + 0.5, 1.2, 0.0F, 10.0F);
        }
        if (t == 1400) {
            viewer.teleport(w, 120 + 3.5, Y + 0.5, 1.2, 0.0F, 10.0F);
        }
        if (t == 1480) {
            nightmare(w, com.windykindy49.dreamrift.core.Fear.CHASE);
        }
        if (t == 1490) {
            com.windykindy49.dreamrift.core.Nightmares.Session s = com.windykindy49.dreamrift.core.Nightmares.of(viewer.getUuid());
            if (s != null) {
                BlockPos o = s.origin;
                double ux = s.stage.getX() - o.getX(), uz = s.stage.getZ() - o.getZ();
                double len = Math.sqrt(ux * ux + uz * uz);
                viewer.teleport(DreamWorld.world(server), o.getX() + 0.5 + ux / len * 12.0, o.getY(), o.getZ() + 0.5 + uz / len * 12.0, (float)(Math.atan2(uz, ux) * 180.0 / Math.PI) - 90.0F, -6.0F);
            }
        }
        if (t == 1620) {
            nightmare(w, com.windykindy49.dreamrift.core.Fear.DOORS);
        }
        if (t == 1750) {
            nightmare(w, com.windykindy49.dreamrift.core.Fear.FAMILIAR);
        }
        if (t == 1760) {
            com.windykindy49.dreamrift.core.Nightmares.Session s = com.windykindy49.dreamrift.core.Nightmares.of(viewer.getUuid());
            if (s != null) {
                viewer.teleport(DreamWorld.world(server), s.stage.getX() + 0.5, s.stage.getY(), s.stage.getZ() + 0.5, 20.0F, 4.0F);
            }
        }
        if (t == 1880) {
            nightmare(w, com.windykindy49.dreamrift.core.Fear.DOUBLE);
        }
        if (t == 1890) {
            com.windykindy49.dreamrift.core.Nightmares.Session s = com.windykindy49.dreamrift.core.Nightmares.of(viewer.getUuid());
            if (s != null) {
                viewer.teleport(DreamWorld.world(server), s.stage.getX() + 4.5, s.stage.getY(), s.stage.getZ() + 0.5, 90.0F, 0.0F);
            }
        }
        if (t == 2010) {
            nightmare(w, com.windykindy49.dreamrift.core.Fear.DARKNESS);
        }
        if (t == 2020) {
            fly();
            BlockPos o = DreamWorld.origin(DreamerState.of(viewer).plot);
            viewer.teleport(DreamWorld.world(server), o.getX() + 0.5, o.getY() + 10.0, o.getZ() - 18.5, 0.0F, 28.0F);
        }
        if (t == 21 && Integer.getInteger("dreamrift.gallery.from", 0) > 0) {
            DreamerState.of(viewer).awakened = true;
            t = Integer.getInteger("dreamrift.gallery.from");
        }
        third(server, w);
        sky(server, w);
        fourth(server, w);
        fifth(server, w);
        fifthB(server, w);
        fifthC(server, w);
        fifthD(server, w);
        fifthE(server, w);
        fifthF(server, w);
        fifthG(server, w);
        fifthH(server, w);
        fifthI(server, w);
        fifthJ(server, w);
        fifthK(server, w);
        book(server, w);
        sixteen(server, w);
        seventeen(server, w);
        sixth(server, w);
        seventh(server, w);
        loom(server, w);
        creatures(server, w);
        sights(server, w);
        waking(server, w);
        lively(server, w);
        trials(server, w);
        upper(server, w);
        if (t == Integer.getInteger("dreamrift.gallery.to", 40640) || t == 18700 && Integer.getInteger("dreamrift.gallery.from", 0) == 17790) {
            Dreamrift.LOG.info("GALLERY DONE");
            over = true;
            server.stop(false);
        }
    }

    /** The walk is over: the client that showed it may go. */
    static volatile boolean over;

    /** The rest of the third stage: the places of the waking world, the abode, the things, one's own dream with its window and omen, dreams of places and of the great. */
    private static void third(MinecraftServer server, ServerWorld w) {
        if (t == 2140) {
            if (SleepManager.isAsleep(viewer)) {
                SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            land();
            viewer.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            viewer.setHealth(viewer.getMaxHealth());
            com.windykindy49.dreamrift.core.Nightmares.allowStrong = true;
            DreamerState.of(viewer).badDream = false;
            DreamerState.of(viewer).badRule = "";
            w.setTimeOfDay(18000L);
            DevSelfTest3b.plant(server, w, "dreamrift:moon_glade", 600, 0);
            DevSelfTest3b.plant(server, w, "dreamrift:sleepy_well", 660, 0);
            DevSelfTest3b.plant(server, w, "dreamrift:dreamers_circle", 720, 0);
            DevSelfTest3b.plant(server, w, "dreamrift:thin_place", 780, 0);
            DevSelfTest3b.plant(server, w, "dreamrift:abode", 860, 0);
            DevSelfTest3b.plant(server, w, "minecraft:desert_pyramid", 960, 0);
            look(w, "dreamrift:moon_glade", 600, 0, 11.0, 5.0);
        }
        if (t == 2260) {
            look(w, "dreamrift:sleepy_well", 660, 0, 7.0, 3.0);
        }
        if (t == 2380) {
            look(w, "dreamrift:dreamers_circle", 720, 0, 13.0, 6.0);
        }
        if (t == 2500) {
            look(w, "dreamrift:thin_place", 780, 0, 9.0, 4.0);
        }
        if (t == 2620) {
            w.setTimeOfDay(13000L);
            look(w, "dreamrift:abode", 860, 0, 26.0, 13.0);
        }
        if (t == 2740) {
            // inside the abode, among the keepers
            net.minecraft.util.math.BlockBox box = boxOf(w, "dreamrift:abode", 860, 0);
            if (box != null) {
                java.util.List<com.windykindy49.dreamrift.entity.SleepwalkerEntity> keepers = w.getEntitiesByClass(com.windykindy49.dreamrift.entity.SleepwalkerEntity.class,
                    net.minecraft.util.math.Box.from(box).expand(4.0), e -> true);
                Dreamrift.LOG.info("GALLERY abode " + box + " keepers " + keepers.size());
                if (!keepers.isEmpty()) {
                    com.windykindy49.dreamrift.entity.SleepwalkerEntity k = keepers.get(0);
                    k.setAiDisabled(true);
                    viewer.teleport(w, k.getX() + 2.5, k.getY() + 0.2, k.getZ() + 0.5, 90.0F, 4.0F);
                } else {
                    viewer.teleport(w, box.getCenter().getX() + 0.5, box.getMinY() + 2.0, box.getCenter().getZ() + 0.5, 0.0F, 10.0F);
                }
            }
        }
        if (t == 2860) {
            // the things: candles, a keeper close by, and what the hand holds
            int x0 = 1040;
            for (int x = x0 - 4; x <= x0 + 4; x++) {
                w.setBlockState(new BlockPos(x, Y, 4), Blocks.SMOOTH_QUARTZ.getDefaultState());
                for (int y = 0; y < 5; y++) {
                    w.setBlockState(new BlockPos(x, Y + y, 6), Blocks.DEEPSLATE_TILES.getDefaultState());
                }
            }
            w.setBlockState(new BlockPos(x0 - 3, Y + 1, 4), ModBlocks.NIGHT_CANDLE.getDefaultState(), 2);
            w.setBlockState(new BlockPos(x0 - 2, Y + 1, 4), ModBlocks.NIGHT_CANDLE.getDefaultState().with(com.windykindy49.dreamrift.block.NightCandleBlock.LIT, true), 2);
            w.setBlockState(new BlockPos(x0 - 1, Y + 1, 4), ModBlocks.DREAM_GAP.getDefaultState(), 2);
            w.setBlockState(new BlockPos(x0, Y + 1, 4), ModBlocks.STONE_BED.getDefaultState(), 2);
            still(w, ModEntities.SLEEPWALKER.create(w), x0 + 2.5, Y + 1, 4.5, 180.0F);
            viewer.getInventory().clear();
            Item[] bar = {ModItems.NIGHT_CANDLE, ModItems.VILLAGER_KEEPSAKE, ModItems.STORY_PAGE, ModItems.VILLAGER_TOKEN, ModItems.TRAVEL_PILLOW, ModItems.DREAM_SPINDLE};
            for (int i = 0; i < bar.length; i++) {
                viewer.getInventory().setStack(i, new ItemStack(bar[i]));
            }
            viewer.getInventory().setStack(6, com.windykindy49.dreamrift.item.DreamEssenceItem.of("minecraft:ender_dragon"));
            viewer.getInventory().setStack(7, com.windykindy49.dreamrift.item.DreamEssenceItem.of("minecraft:warden"));
            viewer.getInventory().setStack(8, com.windykindy49.dreamrift.item.DreamEssenceItem.of("minecraft:elder_guardian"));
            w.setTimeOfDay(15000L);
            viewer.teleport(w, x0 + 0.5, Y + 0.5, 0.5, 0.0F, 6.0F);
        }
        if (t == 2980) {
            // one's own dream after a full day: something built, a victory, a trade; fallen asleep on the glade, so an omen hangs in it
            net.minecraft.util.math.BlockBox glade = boxOf(w, "dreamrift:moon_glade", 600, 0);
            BlockPos c = glade == null ? new BlockPos(606, Y, 6) : new BlockPos(glade.getCenter().getX(), Y, glade.getCenter().getZ());
            viewer.teleport(w, c.getX() + 2.5, Y, c.getZ() + 0.5, 0.0F, 0.0F);
            com.windykindy49.dreamrift.core.Dreamer d = DreamerState.of(viewer);
            d.diary.clear();
            for (int i = 0; i < com.windykindy49.dreamrift.core.DreamLife.BUILDER; i++) {
                com.windykindy49.dreamrift.core.DreamLife.onPlaced(viewer, new BlockPos(62, Y, 62));
            }
            DayDiary.note(viewer, DayDiary.VICTORY, "minecraft:wither", 90);
        }
        if (t == 2985) {
            Dreamrift.LOG.info("GALLERY own dream with a window: " + SleepManager.fallAsleep(viewer, false));
        }
        if (t == 3040 || t == 3130) {
            int kind = t == 3040 ? com.windykindy49.dreamrift.entity.NightmarePropEntity.WINDOW : com.windykindy49.dreamrift.entity.NightmarePropEntity.OMEN;
            for (com.windykindy49.dreamrift.entity.NightmarePropEntity prop : DreamWorld.world(server).getEntitiesByClass(com.windykindy49.dreamrift.entity.NightmarePropEntity.class,
                viewer.getBoundingBox().expand(60.0), e -> e.getKind() == kind)) {
                BlockPos from = DreamWorld.standNear(DreamWorld.world(server), BlockPos.ofFloored(prop.getX(), prop.getY() - 0.9, prop.getZ() - 2.0));
                double dx = prop.getX() - (from.getX() + 0.5), dz = prop.getZ() - (from.getZ() + 0.5);
                viewer.teleport(DreamWorld.world(server), from.getX() + 0.5, from.getY(), from.getZ() + 0.5, (float)(Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F, 6.0F);
                Dreamrift.LOG.info("GALLERY prop " + kind + " at " + prop.getPos() + " seen from " + from);
                break;
            }
        }
        if (t == 3220) {
            fly();
            BlockPos o = DreamWorld.origin(DreamerState.of(viewer).plot);
            viewer.teleport(DreamWorld.world(server), o.getX() + 0.5, o.getY() + 12.0, o.getZ() - 20.5, 0.0F, 26.0F);
        }
        if (t == 3340) {
            // the dream of a place: a temple in the sands
            SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            land();
            viewer.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            net.minecraft.util.math.BlockBox box = boxOf(w, "minecraft:desert_pyramid", 960, 0);
            if (box != null) {
                // not over the well in the middle of its floor
                BlockPos hall = new BlockPos(box.getCenter().getX() + 4, Y, box.getCenter().getZ() + 4);
                w.setBlockState(hall, Blocks.SANDSTONE.getDefaultState());
                viewer.teleport(w, hall.getX() + 0.5, Y + 1, hall.getZ() + 0.5, 0.0F, 0.0F);
            }
            com.windykindy49.dreamrift.core.PlaceDreams.scene = 30;
        }
        if (t == 3345) {
            Dreamrift.LOG.info("GALLERY dream of a place: " + SleepManager.fallAsleepWithPillow(viewer) + " " + DreamerState.of(viewer).place);
        }
        if (t == 3360) {
            fly();
            BlockPos o = DreamWorld.origin(DreamerState.of(viewer).plot);
            viewer.teleport(DreamWorld.world(server), o.getX() + 0.5, o.getY() + 9.0, o.getZ() - 16.5, 0.0F, 26.0F);
        }
        if (t == 3520) {
            // the dream of the dragon's egg
            SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            land();
            viewer.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            com.windykindy49.dreamrift.core.PlaceDreams.scene = 2000;
            BlockPos egg = new BlockPos(1040, Y + 1, 12);
            w.setBlockState(egg.down(), Blocks.OBSIDIAN.getDefaultState());
            w.setBlockState(egg, Blocks.DRAGON_EGG.getDefaultState());
            viewer.teleport(w, egg.getX() + 1.5, Y + 1, egg.getZ() + 0.5, 0.0F, 0.0F);
            w.setBlockState(egg.east().down(), Blocks.OBSIDIAN.getDefaultState());
        }
        if (t == 3525) {
            Dreamrift.LOG.info("GALLERY dream of the egg: " + SleepManager.fallAsleepByEgg(viewer));
        }
        if (t == 3540) {
            fly();
            BlockPos o = DreamWorld.origin(DreamerState.of(viewer).plot);
            viewer.teleport(DreamWorld.world(server), o.getX() + 0.5, o.getY() + 10.0, o.getZ() - 18.5, 0.0F, 26.0F);
        }
    }

    /** The fifth stage, first part: the common plane: one's own rift, a stream from above, islands of each kind. */
    private static void fifth(MinecraftServer server, ServerWorld w) {
        ServerWorld plane = com.windykindy49.dreamrift.plane.Plane.world(server);
        if (t == 6900) {
            if (SleepManager.isAsleep(viewer)) {
                SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            land();
            viewer.changeGameMode(GameMode.SURVIVAL);
            viewer.setExperienceLevel(0);
            viewer.setInvulnerable(false);
            viewer.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            DreamerState.of(viewer).awakened = true;
            DreamerState.of(viewer).badDream = false;
            DreamerState.of(viewer).diary.clear();
            w.setTimeOfDay(15000L);
            viewer.teleport(w, 30.5, Y, 40.5, 0.0F, 0.0F);
        }
        if (t == 6905) {
            Dreamrift.LOG.info("GALLERY plane: asleep " + SleepManager.fallAsleep(viewer, false));
        }
        if (t == 6925) {
            Dreamrift.LOG.info("GALLERY plane: entered " + com.windykindy49.dreamrift.plane.Plane.enter(viewer, DreamerState.of(viewer)) + " at " + viewer.getBlockPos());
        }
        if (t == 6945) {
            // one's own rift, from a few steps away
            viewer.changeGameMode(GameMode.CREATIVE);
            fly();
            viewer.teleport(plane, 30.5 + 4.0, com.windykindy49.dreamrift.plane.PlaneField.LEVEL + 2.0, 40.5 + 4.0, 135.0F, 4.0F);
        }
        if (t == 7060) {
            viewer.teleport(plane, 0.5, com.windykindy49.dreamrift.plane.PlaneField.LEVEL + 26.0, -30.5, 0.0F, 40.0F);
        }
        if (t == 7180 || t == 7300 || t == 7420 || t == 7540) {
            int want = t == 7180 ? com.windykindy49.dreamrift.plane.PlaneField.GROVE : t == 7300 ? com.windykindy49.dreamrift.plane.PlaneField.RUIN : t == 7420 ? com.windykindy49.dreamrift.plane.PlaneField.ODDITY
                : com.windykindy49.dreamrift.plane.PlaneField.BARE;
            for (com.windykindy49.dreamrift.plane.PlaneField.Island i : com.windykindy49.dreamrift.plane.PlaneField.islands(-600, -600, 600, 600)) {
                if (i.kind() == want) {
                    Dreamrift.LOG.info("GALLERY island kind " + want + " at " + i.x() + "," + i.z() + " r " + i.radius());
                    double back = i.radius() + 9.0;
                    viewer.teleport(plane, i.x() + 0.5, com.windykindy49.dreamrift.plane.PlaneField.LEVEL + 7.0, i.z() + 0.5 - back, 0.0F, 24.0F);
                    break;
                }
            }
        }
        if (t == 7650) {
            sleepers(w);
            viewer.teleport(plane, 31.5, com.windykindy49.dreamrift.plane.PlaneField.LEVEL + 12.0, 64.5, 180.0F, 30.0F);
        }
        if (t == 7780) {
            // a ragged rift from near: behind it is a nightmare
            viewer.teleport(plane, 40.5, com.windykindy49.dreamrift.plane.PlaneField.LEVEL + 2.4, 35.0, 139.0F, 2.0F);
        }
        if (t == 7900) {
            SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            viewer.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            w.setTimeOfDay(6000L);
            BlockPos head = new BlockPos(33, Y, 44);
            w.setBlockState(head.south(), ModBlocks.SLEEP_BED.getDefaultState().with(net.minecraft.block.BedBlock.FACING, net.minecraft.util.math.Direction.NORTH)
                .with(net.minecraft.block.BedBlock.PART, net.minecraft.block.enums.BedPart.FOOT), 18);
            w.setBlockState(head, ModBlocks.SLEEP_BED.getDefaultState().with(net.minecraft.block.BedBlock.FACING, net.minecraft.util.math.Direction.NORTH)
                .with(net.minecraft.block.BedBlock.PART, net.minecraft.block.enums.BedPart.HEAD), 18);
            w.setBlockState(head.north(), ModBlocks.DREAMER_HEADBOARD.getDefaultState());
            w.setBlockState(head.east(2), ModBlocks.SLEEP_PLANKS.getDefaultState());
            w.setBlockState(head.east(2).up(), ModBlocks.MOTH_LANTERN.getDefaultState());
            viewer.changeGameMode(GameMode.CREATIVE);
            fly();
            viewer.teleport(w, 36.2, Y + 1.6, 47.8, 138.0F, 24.0F);
            viewer.getInventory().selectedSlot = 0;
            viewer.getInventory().setStack(0, new ItemStack(ModItems.SLEEP_BED));
        }
    }

    private static com.windykindy49.dreamrift.entity.SkyWhaleEntity gWhale;
    private static ServerPlayerEntity gStranger;

    private static com.windykindy49.dreamrift.entity.MemoryShardEntity gShard(MinecraftServer server, String kind) {
        ServerWorld dreams = DreamWorld.world(server);
        BlockPos o = DreamWorld.origin(DreamerState.of(viewer).plot);
        return dreams.getEntitiesByClass(com.windykindy49.dreamrift.entity.MemoryShardEntity.class, new net.minecraft.util.math.Box(o).expand(70.0, 60.0, 70.0), e -> e.getKind().equals(kind)).stream()
            .findFirst().orElse(null);
    }

    private static void lookAt(ServerWorld world, net.minecraft.util.math.Vec3d from, net.minecraft.util.math.Vec3d to) {
        double dx = to.x - from.x, dy = to.y - (from.y + 1.62), dz = to.z - from.z;
        float yaw = (float)(Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
        float pitch = (float)(-Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * 180.0 / Math.PI);
        viewer.teleport(world, from.x, from.y, from.z, yaw, pitch);
    }

    /** The dreams of players: the things by the bed, the shards of memory, a stranger in the dream, being watched, echoes, a sealed rift, a look into the waking world. */
    private static void fifthC(MinecraftServer server, ServerWorld w) {
        ServerWorld plane = com.windykindy49.dreamrift.plane.Plane.world(server);
        ServerWorld dreams = DreamWorld.world(server);
        double level = com.windykindy49.dreamrift.plane.PlaneField.LEVEL;
        if (t == 9200) {
            if (SleepManager.isAsleep(viewer)) {
                SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            viewer.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            DreamerState.of(viewer).awakened = true;
            DreamerState.of(viewer).badDream = false;
            DreamerState.of(viewer).diary.clear();
            w.setTimeOfDay(12600L);
            // a bedroom wall with what is hung and put by a bed
            for (int x = 59; x <= 67; x++) {
                for (int y = 0; y < 4; y++) {
                    w.setBlockState(new BlockPos(x, Y + y, 60), (y == 3 ? Blocks.SPRUCE_PLANKS : Blocks.STRIPPED_OAK_WOOD).getDefaultState());
                }
                for (int z = 61; z <= 65; z++) {
                    w.setBlockState(new BlockPos(x, Y - 1, z), Blocks.SPRUCE_PLANKS.getDefaultState());
                }
            }
            net.minecraft.util.math.Direction south = net.minecraft.util.math.Direction.SOUTH;
            w.setBlockState(new BlockPos(61, Y, 62), Blocks.PURPLE_BED.getDefaultState().with(net.minecraft.block.BedBlock.FACING, net.minecraft.util.math.Direction.NORTH)
                .with(net.minecraft.block.BedBlock.PART, net.minecraft.block.enums.BedPart.FOOT), 18);
            w.setBlockState(new BlockPos(61, Y, 61), Blocks.PURPLE_BED.getDefaultState().with(net.minecraft.block.BedBlock.FACING, net.minecraft.util.math.Direction.NORTH)
                .with(net.minecraft.block.BedBlock.PART, net.minecraft.block.enums.BedPart.HEAD), 18);
            w.setBlockState(new BlockPos(61, Y + 2, 61), ModBlocks.DREAM_CATCHER.getDefaultState().with(net.minecraft.block.HorizontalFacingBlock.FACING, south));
            w.setBlockState(new BlockPos(63, Y + 1, 61), ModBlocks.WATCH_MIRROR.getDefaultState().with(net.minecraft.block.HorizontalFacingBlock.FACING, south));
            w.setBlockState(new BlockPos(62, Y, 61), ModBlocks.RAG_GUARDIAN.getDefaultState().with(net.minecraft.block.HorizontalFacingBlock.FACING, south));
            w.setBlockState(new BlockPos(65, Y, 62), ModBlocks.DREAM_MAIL.getDefaultState().with(net.minecraft.block.HorizontalFacingBlock.FACING, south));
            w.setBlockState(new BlockPos(64, Y, 61), ModBlocks.NIGHT_LIGHT.getDefaultState());
            viewer.changeGameMode(GameMode.CREATIVE);
            fly();
            w.setBlockState(new BlockPos(66, Y + 2, 61), Blocks.LANTERN.getDefaultState().with(net.minecraft.block.LanternBlock.HANGING, true));
            w.setBlockState(new BlockPos(59, Y, 62), Blocks.LANTERN.getDefaultState());
            viewer.teleport(w, 63.0, Y + 0.5, 66.2, 180.0F, 0.0F);
            viewer.getInventory().clear();
            net.minecraft.item.Item[] show = {ModItems.DREAM_CATCHER, ModItems.DREAM_KEY, ModItems.DREAMER_AMULET, ModItems.SLEEP_THREAD, ModItems.VIEWING_MIRROR, ModItems.MOON_COMPASS, ModItems.MEMORY_SHARD,
                ModItems.WATCH_MIRROR, ModItems.RAG_GUARDIAN};
            for (int i = 0; i < show.length; i++) {
                viewer.getInventory().setStack(i, new ItemStack(show[i]));
            }
            viewer.getInventory().selectedSlot = 5;
        }
        if (t >= 9380 && t < 9440 && t % 10 == 0) {
            // a stranger is in the sleeper's dream: the catcher darkens (held so for the picture; left to itself it would find no stranger and clear)
            BlockPos c = new BlockPos(61, Y + 2, 61);
            w.setBlockState(c, w.getBlockState(c).with(com.windykindy49.dreamrift.block.BedsideBlocks.DreamCatcher.DISTURBED, true));
            if (t == 9380) {
                viewer.teleport(w, 62.3, Y + 0.7, 64.2, 180.0F, -6.0F);
            }
        }
        if (t == 9440) {
            // what the dreamer is remembered by, and then their own dream with the shards of it
            land();
            viewer.changeGameMode(GameMode.SURVIVAL);
            viewer.getInventory().clear();
            viewer.teleport(w, 30.5, Y, 40.5, 0.0F, 0.0F);
            Dreamer d = DreamerState.of(viewer);
            d.memory = new net.minecraft.nbt.NbtCompound();
            BlockPos chest = new BlockPos(26, Y, 44);
            w.setBlockState(chest, Blocks.CHEST.getDefaultState());
            ((net.minecraft.block.entity.ChestBlockEntity)w.getBlockEntity(chest)).setStack(0, new ItemStack(net.minecraft.item.Items.DIAMOND, 12));
            net.fabricmc.fabric.api.event.player.UseBlockCallback.EVENT.invoker().interact(viewer, w, net.minecraft.util.Hand.MAIN_HAND,
                new net.minecraft.util.hit.BlockHitResult(net.minecraft.util.math.Vec3d.ofCenter(chest), net.minecraft.util.math.Direction.UP, chest, false));
            net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.invoker().afterKilledOtherEntity(w, viewer, EntityType.ZOMBIE.create(w));
            viewer.setLastDeathPos(java.util.Optional.of(net.minecraft.util.math.GlobalPos.create(w.getRegistryKey(), new BlockPos(80, Y, -20))));
            viewer.setSpawnPoint(w.getRegistryKey(), new BlockPos(30, Y, 40), 0.0F, true, false);
            w.setBlockState(new BlockPos(32, Y, 42), ModBlocks.RAG_GUARDIAN.getDefaultState());
        }
        if (t == 9445) {
            Dreamrift.LOG.info("GALLERY dreams of players: asleep " + SleepManager.fallAsleep(viewer, false));
        }
        if (t == 9460) {
            viewer.changeGameMode(GameMode.CREATIVE);
            fly();
            com.windykindy49.dreamrift.entity.MemoryShardEntity bed = gShard(server, com.windykindy49.dreamrift.core.PlayerDreams.BED), other = gShard(server, com.windykindy49.dreamrift.core.PlayerDreams.KILLS);
            Dreamrift.LOG.info("GALLERY dreams of players: shards " + bed + " " + other);
            if (bed != null && other != null) {
                // the two are brought side by side for the picture, with the other two
                com.windykindy49.dreamrift.entity.MemoryShardEntity c = gShard(server, com.windykindy49.dreamrift.core.PlayerDreams.CHEST), dth = gShard(server, com.windykindy49.dreamrift.core.PlayerDreams.DEATH);
                net.minecraft.util.math.Vec3d at = bed.getPos();
                other.setPosition(at.x + 1.6, at.y, at.z);
                if (c != null) {
                    c.setPosition(at.x + 3.2, at.y, at.z);
                }
                if (dth != null) {
                    dth.setPosition(at.x - 1.6, at.y, at.z);
                }
                lookAt(dreams, at.add(0.8, -0.6, 5.0), at.add(0.8, 0.4, 0.0));
            }
        }
        if (t == 9580) {
            // a stranger comes in by the body
            gStranger = DevSelfTest.fakePlayer(server, "Stranger");
            DreamerState.of(gStranger).awakened = true;
            DreamerState.of(gStranger).rank = Dreamer.RANK_LUCID;
            gStranger.teleport(w, 31.5, Y, 41.5, 0.0F, 0.0F);
            SleepManager.fallAsleepBeside(gStranger, viewer);
        }
        if (t == 9590 && gStranger != null) {
            BlockPos o = DreamWorld.origin(DreamerState.of(viewer).plot);
            BlockPos stand = DreamWorld.standNear(dreams, o.add(3, 0, 3));
            gStranger.teleport(dreams, stand.getX() + 0.5, stand.getY(), stand.getZ() + 0.5, 200.0F, 0.0F);
            gStranger.setHeadYaw(200.0F);
            for (com.windykindy49.dreamrift.entity.RagGuardianEntity doll : dreams.getEntitiesByClass(com.windykindy49.dreamrift.entity.RagGuardianEntity.class, new net.minecraft.util.math.Box(o).expand(60.0), e -> true)) {
                doll.refreshPositionAndAngles(stand.getX() + 1.8, stand.getY(), stand.getZ() + 1.2, 120.0F, 0.0F);
            }
            lookAt(dreams, new net.minecraft.util.math.Vec3d(stand.getX() - 2.5, stand.getY() + 0.2, stand.getZ() + 5.5), new net.minecraft.util.math.Vec3d(stand.getX() + 1.0, stand.getY() + 1.0, stand.getZ() + 0.8));
        }
        if (t >= 9700 && t < 9810 && t % 30 == 0) {
            // someone looks out of one's eyes, and the amulet names them
            com.windykindy49.dreamrift.net.Net.watched(viewer, true, "Stranger");
        }
        if (t == 9820) {
            com.windykindy49.dreamrift.net.Net.watched(viewer, false, "");
            SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            viewer.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
        }
        if (t == 9945 && gStranger != null) {
            // echoes: the stranger, awake now, and a few creatures stand in the waking world; the walker sees their shapes on the plane
            gStranger.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            gStranger.teleport(w, 33.5, Y, 46.5, 0.0F, 0.0F);
            for (net.minecraft.entity.LivingEntity e : w.getEntitiesByClass(net.minecraft.entity.LivingEntity.class, new net.minecraft.util.math.Box(new BlockPos(30, Y, 40)).expand(40.0), e -> e instanceof MobEntity)) {
                e.discard();
            }
            double[][] at = {{28.5, 47.5}, {36.5, 48.5}, {31.5, 50.5}};
            for (int i = 0; i < at.length; i++) {
                MobEntity mob = (i == 0 ? EntityType.COW : i == 1 ? EntityType.PIG : EntityType.CHICKEN).create(w);
                still(w, mob, at[i][0], Y, at[i][1], 0.0F);
            }
            viewer.changeGameMode(GameMode.SURVIVAL);
            viewer.teleport(w, 30.5, Y, 40.5, 0.0F, 0.0F);
            w.setBlockState(new BlockPos(32, Y, 42), Blocks.AIR.getDefaultState());
        }
        if (t == 9950) {
            Dreamrift.LOG.info("GALLERY dreams of players: asleep again " + SleepManager.fallAsleep(viewer, false));
        }
        if (t == 9965) {
            com.windykindy49.dreamrift.plane.Plane.enter(viewer, DreamerState.of(viewer));
            viewer.changeGameMode(GameMode.CREATIVE);
            fly();
            lookAt(plane, new net.minecraft.util.math.Vec3d(32.5, level + 1.5, 55.5), new net.minecraft.util.math.Vec3d(32.5, level + 1.8, 47.0));
        }
        if (t == 10080 && gStranger != null) {
            // the stranger sleeps with a dream catcher by them: their rift is sealed
            w.setBlockState(new BlockPos(34, Y + 1, 47), ModBlocks.DREAM_CATCHER.getDefaultState());
            SleepManager.fallAsleep(gStranger, false);
        }
        if (t == 10090 && gStranger != null) {
            lookAt(plane, new net.minecraft.util.math.Vec3d(33.5 + 2.2, level + 0.9, 46.5 + 3.6), new net.minecraft.util.math.Vec3d(33.5, level + 2.3, 46.5));
        }
        if (t == 10202 && !SleepManager.isAsleep(viewer)) {
            // when only this scene is staged: the one who looks has to be asleep and on the plane first
            viewer.changeGameMode(GameMode.SURVIVAL);
            viewer.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            DreamerState.of(viewer).awakened = true;
            viewer.teleport(w, 30.5, Y, 40.5, 0.0F, 0.0F);
            SleepManager.fallAsleep(viewer, false);
        }
        if (t == 10208 && !com.windykindy49.dreamrift.plane.Plane.is(viewer.getWorld())) {
            com.windykindy49.dreamrift.plane.Plane.enter(viewer, DreamerState.of(viewer));
        }
        if (t == 10210) {
            // a look into the waking world from the plane
            w.setTimeOfDay(6000L);
            viewer.changeGameMode(GameMode.SURVIVAL);
            viewer.teleport(plane, 63.5, level + 1.0, 70.5, 180.0F, 0.0F);
        }
        if (t == 10215) {
            viewer.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, new ItemStack(ModItems.VIEWING_MIRROR));
            ModItems.VIEWING_MIRROR.use(plane, viewer, net.minecraft.util.Hand.MAIN_HAND);
            Dreamrift.LOG.info("GALLERY dreams of players: gazing " + com.windykindy49.dreamrift.core.Gaze.looking(viewer) + " at " + viewer.getPos());
        }
        if (t == 10340) {
            com.windykindy49.dreamrift.core.Gaze.end(viewer);
        }
    }

    /** The oniric forge: the block with work laid on it, its screen, and a long page of the book. */
    private static com.windykindy49.dreamrift.plane.PlaneField.Island gPlace(int kind, int reach) {
        com.windykindy49.dreamrift.plane.PlaneField.Island best = null;
        double least = Double.MAX_VALUE;
        for (com.windykindy49.dreamrift.plane.PlaneField.Island i : com.windykindy49.dreamrift.plane.PlaneField.islands(-reach, -reach, reach, reach)) {
            double far = (double)i.x() * i.x() + (double)i.z() * i.z();
            if (i.kind() == kind && com.windykindy49.dreamrift.plane.PlanePlaces.stands(i) && far < least) {
                least = far;
                best = i;
            }
        }
        return best;
    }

    private static java.util.List<com.windykindy49.dreamrift.plane.PlaneField.Island> gRuins = new java.util.ArrayList<>();


    private static void gHouseBuild(ServerWorld w, BlockPos at) {
        for (BlockPos pos : BlockPos.iterate(at.add(-3, 0, -3), at.add(3, 4, 3))) {
            int dx = Math.abs(pos.getX() - at.getX()), dz = Math.abs(pos.getZ() - at.getZ()), dy = pos.getY() - at.getY();
            boolean wall = dx == 3 || dz == 3;
            w.setBlockState(pos, dy == 4 ? (dx <= 2 && dz <= 2 ? Blocks.SPRUCE_PLANKS : Blocks.STONE_BRICKS).getDefaultState()
                : wall ? (dy == 1 && (dx == 0 || dz == 0) ? Blocks.GLASS : dx == 3 && dz == 3 ? Blocks.SPRUCE_LOG : Blocks.STONE_BRICKS).getDefaultState() : Blocks.AIR.getDefaultState());
        }
        w.setBlockState(at.add(2, 0, 2), Blocks.CHEST.getDefaultState());
        w.setBlockState(at.add(-2, 0, 2), Blocks.CRAFTING_TABLE.getDefaultState());
        w.setBlockState(at.add(-2, 0, -2), Blocks.BOOKSHELF.getDefaultState());
        w.setBlockState(at.add(2, 0, -2), Blocks.FURNACE.getDefaultState());
    }

    /** The fifth stage, fifth part, second half: ruins of forgotten dreams, riddles of the oddities, the garden. */
    private static final java.util.List<com.windykindy49.dreamrift.entity.CompanionEntity> gWild = new java.util.ArrayList<>();

    /** The fifth stage, fifth part, fifth piece: companions out of dreams. */
    private static void fifthJ(MinecraftServer server, ServerWorld w) {
        ServerWorld plane = com.windykindy49.dreamrift.plane.Plane.world(server);
        int level = com.windykindy49.dreamrift.plane.PlaneField.LEVEL;
        Dreamer d = DreamerState.of(viewer);
        if (t == 17910) {
            if (SleepManager.isAsleep(viewer)) {
                SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            viewer.clearStatusEffects();
            com.windykindy49.dreamrift.plane.Nights.forced = 0;
            com.windykindy49.dreamrift.core.Companions.reset(server);
            d.memory.remove("companion");
            viewer.changeGameMode(GameMode.SURVIVAL);
            w.setTimeOfDay(13000L);
            viewer.teleport(w, 30.5, Y, 40.5, 0.0F, 0.0F);
        }
        if (t == 17920) {
            viewer.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            SleepManager.fallAsleep(viewer, false);
        }
        if (t == 17930 && !com.windykindy49.dreamrift.plane.Plane.is(viewer.getWorld())) {
            com.windykindy49.dreamrift.plane.Plane.enter(viewer, d);
        }
        if (t == 17950) {
            // the four of them, wild, in a row on the stream; two wear a collar to show it
            viewer.changeGameMode(GameMode.CREATIVE);
            viewer.getInventory().clear();
            fly();
            BlockPos at = com.windykindy49.dreamrift.plane.PlaneField.nearestStream(viewer.getBlockX(), viewer.getBlockZ(), 80);
            if (at != null) {
                net.minecraft.util.math.Vec3d flow = com.windykindy49.dreamrift.plane.PlaneField.flow(at.getX() + 0.5, at.getZ() + 0.5);
                double fx = flow.lengthSquared() > 0.0 ? flow.normalize().x : 1.0, fz = flow.lengthSquared() > 0.0 ? flow.normalize().z : 0.0;
                gWild.clear();
                double[] across = {-0.95, -0.3, 0.3, 0.95};
                double[] up = {1.3, 1.6, 0.35, 0.3};
                int[] kinds = {com.windykindy49.dreamrift.entity.CompanionEntity.FIREFLY, com.windykindy49.dreamrift.entity.CompanionEntity.CALF,
                    com.windykindy49.dreamrift.entity.CompanionEntity.SHEEP, com.windykindy49.dreamrift.entity.CompanionEntity.NIGHTMARELING};
                for (int n = 0; n < 4; n++) {
                    // set along the stream, so that they stand on it however narrow it is
                    com.windykindy49.dreamrift.entity.CompanionEntity e = com.windykindy49.dreamrift.core.Companions.wildOne(plane, kinds[n],
                        v(at.getX() + 0.5 + fx * across[n] * 1.6, level + 1.0 + up[n], at.getZ() + 0.5 + fz * across[n] * 1.6), 0);
                    e.setCollared(n == 1 || n == 2);
                    gWild.add(e);
                }
                lookAt(plane, v(at.getX() + 0.5 - fz * 2.9, level + 0.7, at.getZ() + 0.5 + fx * 2.9), v(at.getX() + 0.5, level + 1.8, at.getZ() + 0.5));
            }
        }
        if (t == 18120) {
            // by day each of them is a spark
            for (com.windykindy49.dreamrift.entity.CompanionEntity e : gWild) {
                e.setSpark(true);
            }
        }
        if (t == 18240) {
            gWild.forEach(e -> e.discard());
            gWild.clear();
            // one's own: a firefly in a collar, leading to the nearest rift
            d.known.add("tamed.firefly");
            d.memory.putString("companion", "firefly");
            d.memory.putBoolean("companion_collared", true);
            d.memory.putBoolean("companion_away", false);
        }
        if (t == 18360) {
            // awake, by night: it gives light
            SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            viewer.clearStatusEffects();
            viewer.changeGameMode(GameMode.SURVIVAL);
            w.setTimeOfDay(18000L);
            viewer.teleport(w, 36.5, Y, 46.5, 20.0F, 12.0F);
        }
        if (t == 18480) {
            // and a cloud sheep, at its owner's side
            d.known.add("tamed.sheep");
            d.memory.putString("companion", "sheep");
            viewer.teleport(w, 36.5, Y, 46.5, 20.0F, 28.0F);
        }
        if (t == 18600) {
            d.known.removeIf(k -> k.startsWith("entry."));
            for (String entry : com.windykindy49.dreamrift.core.Sonnik.ENTRIES) {
                d.known.add("entry." + entry);
                if (entry.equals("companions")) {
                    break;
                }
            }
            viewer.setExperienceLevel(0);
            com.windykindy49.dreamrift.core.Sonnik.open(viewer);
        }
        if (t == 18680) {
            viewer.closeHandledScreen();
            viewer.changeGameMode(GameMode.CREATIVE);
            com.windykindy49.dreamrift.core.Companions.reset(server);
            d.memory.remove("companion");
            d.known.removeIf(k -> k.startsWith("tamed."));
            com.windykindy49.dreamrift.plane.Nights.forced = -1;
        }
    }

    /** The sections of the book, by the number that asks for a picture of each. */
    static final String[] SECTIONS = {"basics", "sleep", "tools", "others", "craft", "nightmares", "crypt", "plane", "folk", "spots", "nights", "onirite", "players", "nest", "weaver", "story", "stars"};

    private static com.windykindy49.dreamrift.entity.UninvitedEntity gGuest;

    /** The fifth stage, fifth part, sixth piece: the night guest, his camp and his dream; and the figures out of memory. */
    private static void fifthK(MinecraftServer server, ServerWorld w) {
        ServerWorld dreams = com.windykindy49.dreamrift.core.DreamWorld.world(server);
        Dreamer d = DreamerState.of(viewer);
        if (t == 18810) {
            if (SleepManager.isAsleep(viewer)) {
                SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            viewer.clearStatusEffects();
            viewer.closeHandledScreen();
            com.windykindy49.dreamrift.plane.Nights.forced = 0;
            com.windykindy49.dreamrift.core.Nightmares.quiet = true;
            com.windykindy49.dreamrift.core.Rules.set(com.windykindy49.dreamrift.core.Rules.Mode.WAR);
            com.windykindy49.dreamrift.core.Uninvited.reset();
            d.memory.remove("uninvited");
            d.memory.remove("met");
            d.badDream = false;
            d.fullSleeps = Math.max(d.fullSleeps, 6);
            net.minecraft.nbt.NbtList kills = new net.minecraft.nbt.NbtList();
            kills.add(net.minecraft.nbt.NbtString.of("minecraft:zombie"));
            kills.add(net.minecraft.nbt.NbtString.of("minecraft:skeleton"));
            d.memory.put("kills", kills);
            viewer.changeGameMode(GameMode.SURVIVAL);
            w.setTimeOfDay(15000L);
            viewer.teleport(w, 30.5, Y, 40.5, 0.0F, 0.0F);
            viewer.setSpawnPoint(w.getRegistryKey(), new BlockPos(30, Y, 40), 0.0F, true, false);
            com.windykindy49.dreamrift.core.Uninvited.forced = 50;
            com.windykindy49.dreamrift.core.Uninvited.forcedSeed = false;
        }
        if (t == 18820) {
            viewer.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            SleepManager.fallAsleep(viewer, false);
        }
        if (t == 18900) {
            // he is in the dream, stealing along bent low
            gGuest = com.windykindy49.dreamrift.core.Uninvited.walker(viewer.getUuid());
            Dreamrift.LOG.info("GALLERY the uninvited: " + gGuest + ", camp " + com.windykindy49.dreamrift.core.Uninvited.campOf(d));
            viewer.changeGameMode(GameMode.CREATIVE);
            fly();
            if (gGuest != null) {
                java.util.List<BlockPos> path = gGuest.path();
                int at = Math.min(path.size() - 1, Math.max(0, path.size() / 2));
                gGuest.pose(at, at + 1);
                gGuest.paused = true;
                BlockPos cam = path.get(Math.min(path.size() - 1, at + 3));
                lookAt(dreams, v(cam.getX() + 0.5, cam.getY() + 0.5, cam.getZ() + 0.5), gGuest.getPos().add(0.0, 1.0, 0.0));
            }
        }
        if (t == 19020 && gGuest != null) {
            // beside the shard his hand goes out
            gGuest.paused = false;
            gGuest.hurry();
        }
        if (t == 19030 && gGuest != null) {
            gGuest.paused = true;
            java.util.List<BlockPos> path = gGuest.path();
            BlockPos cam = path.get(Math.max(0, path.size() - 4)), goal = path.get(path.size() - 1);
            double sx = -(goal.getZ() - cam.getZ()), sz = goal.getX() - cam.getX(), sl = Math.max(1.0, Math.sqrt(sx * sx + sz * sz));
            lookAt(dreams, v(cam.getX() + 0.5 + sx / sl * 1.6, cam.getY() + 1.0, cam.getZ() + 0.5 + sz / sl * 1.6), gGuest.getPos().add(0.0, 1.1, 0.0));
        }
        if (t == 19140 && gGuest != null) {
            // and then it is in his hand, and he is on his way out
            gGuest.paused = false;
            gGuest.hurry();
        }
        if (t == 19150 && gGuest != null) {
            java.util.List<BlockPos> path = gGuest.path();
            int at = Math.max(0, path.size() - 3);
            gGuest.pose(at, at - 1);
            gGuest.paused = true;
            BlockPos cam = path.get(Math.max(0, at - 3));
            lookAt(dreams, v(cam.getX() + 0.5, cam.getY() + 0.6, cam.getZ() + 0.5), gGuest.getPos().add(0.0, 1.0, 0.0));
        }
        if (t == 19260) {
            // he gets away with it; and in the waking world, that same night, he lies asleep at his camp
            if (gGuest != null) {
                gGuest.paused = false;
                gGuest.hurry();
            }
        }
        if (t == 19320) {
            SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            viewer.clearStatusEffects();
            w.setTimeOfDay(18000L);
            BlockPos camp = com.windykindy49.dreamrift.core.Uninvited.campOf(d);
            Dreamrift.LOG.info("GALLERY robbed " + com.windykindy49.dreamrift.core.Uninvited.robbed(d) + ", camp " + camp);
            if (camp != null) {
                viewer.changeGameMode(GameMode.CREATIVE);
                fly();
                viewer.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.NIGHT_VISION, 2000, 0, false, false, false));
                lookAt(w, v(camp.getX() + 0.5 + 2.4, camp.getY() + 1.5, camp.getZ() + 0.5 + 2.0), v(camp.getX() + 0.5, camp.getY() + 0.3, camp.getZ() + 0.5));
            }
        }
        if (t == 19440) {
            // with a spindle, into his dream: he sits by his light over what he has carried off
            com.windykindy49.dreamrift.entity.UninvitedEntity body = com.windykindy49.dreamrift.core.Uninvited.body(viewer.getUuid());
            Dreamrift.LOG.info("GALLERY his body: " + body);
            viewer.removeStatusEffect(net.minecraft.entity.effect.StatusEffects.NIGHT_VISION);
            viewer.changeGameMode(GameMode.SURVIVAL);
            if (body != null) {
                viewer.teleport(w, body.getX() + 1.0, body.getY(), body.getZ(), 0.0F, 0.0F);
                SleepManager.fallAsleep(viewer, false, body);
            }
        }
        if (t == 19460 && SleepManager.isAsleep(viewer)) {
            viewer.changeGameMode(GameMode.CREATIVE);
            fly();
            BlockPos o = com.windykindy49.dreamrift.core.DreamWorld.origin(d.plot);
            lookAt(dreams, v(o.getX() + 0.5 - 2.6, o.getY() + 1.2, o.getZ() + 0.5 - 2.2), v(o.getX() + 0.5, o.getY() + 0.8, o.getZ() + 2.0));
        }
        if (t == 19560) {
            // a dream about you: in the dream of a villager one has traded with stand those it remembers
            if (SleepManager.isAsleep(viewer)) {
                SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            viewer.clearStatusEffects();
            viewer.changeGameMode(GameMode.SURVIVAL);
            com.windykindy49.dreamrift.core.Uninvited.reset();
            d.memory.remove("uninvited");
            viewer.teleport(w, 30.5, Y, 40.5, 0.0F, 0.0F);
            net.minecraft.entity.passive.VillagerEntity villager = net.minecraft.entity.EntityType.VILLAGER.create(w);
            villager.refreshPositionAndAngles(33.5, Y, 43.5, 0.0F, 0.0F);
            villager.setAiDisabled(true);
            w.spawnEntity(villager);
            gVillager = villager;
            viewer.getInventory().clear();
            viewer.equipStack(net.minecraft.entity.EquipmentSlot.HEAD, new ItemStack(net.minecraft.item.Items.IRON_HELMET));
            viewer.equipStack(net.minecraft.entity.EquipmentSlot.CHEST, new ItemStack(net.minecraft.item.Items.IRON_CHESTPLATE));
            viewer.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, new ItemStack(net.minecraft.item.Items.EMERALD));
            com.windykindy49.dreamrift.core.Figures.rememberMob(villager, viewer, com.windykindy49.dreamrift.core.Figures.TRADED);
            // and someone else it has had a blow from
            net.minecraft.nbt.NbtCompound m = DreamerState.of(server).meetings.getCompound(villager.getUuid().toString());
            net.minecraft.nbt.NbtList who = m.getList("who", net.minecraft.nbt.NbtElement.COMPOUND_TYPE);
            net.minecraft.nbt.NbtCompound other = who.getCompound(0).copy();
            other.putUuid("id", java.util.UUID.nameUUIDFromBytes("gallery-other".getBytes()));
            other.putString("name", "Nikita");
            other.putString("how", com.windykindy49.dreamrift.core.Figures.FOUGHT);
            net.minecraft.nbt.NbtList gear = new net.minecraft.nbt.NbtList();
            for (net.minecraft.item.Item item : new net.minecraft.item.Item[]{net.minecraft.item.Items.AIR, net.minecraft.item.Items.LEATHER_CHESTPLATE, net.minecraft.item.Items.CHAINMAIL_LEGGINGS,
                net.minecraft.item.Items.LEATHER_BOOTS, net.minecraft.item.Items.IRON_AXE}) {
                gear.add(new ItemStack(item).writeNbt(new net.minecraft.nbt.NbtCompound()));
            }
            other.put("gear", gear);
            who.add(other);
            m.put("who", who);
            com.windykindy49.dreamrift.core.Slumber.sleep(villager, 6000);
            viewer.equipStack(net.minecraft.entity.EquipmentSlot.HEAD, ItemStack.EMPTY);
            viewer.equipStack(net.minecraft.entity.EquipmentSlot.CHEST, ItemStack.EMPTY);
            viewer.getInventory().clear();
        }
        if (t == 19570 && gVillager != null) {
            viewer.teleport(w, gVillager.getX() + 1.0, Y, gVillager.getZ(), 0.0F, 0.0F);
            SleepManager.fallAsleep(viewer, false, gVillager);
        }
        if (t == 19590 && SleepManager.isAsleep(viewer)) {
            viewer.changeGameMode(GameMode.CREATIVE);
            fly();
            BlockPos o = com.windykindy49.dreamrift.core.DreamWorld.origin(d.plot);
            java.util.List<com.windykindy49.dreamrift.entity.FigureEntity> figures = dreams.getEntitiesByClass(com.windykindy49.dreamrift.entity.FigureEntity.class,
                new net.minecraft.util.math.Box(o).expand(40.0), f -> true);
            Dreamrift.LOG.info("GALLERY figures " + figures.size());
            if (figures.size() >= 2) {
                // side by side on free ground, turned to whoever looks: the second is stood next to the first, where there is room for both and for the one who looks
                com.windykindy49.dreamrift.entity.FigureEntity first = figures.get(0), second = figures.get(1);
                BlockPos at = first.getBlockPos();
                int[][] sides = {{2, 0, 0, -1}, {-2, 0, 0, 1}, {0, 2, 1, 0}, {0, -2, -1, 0}, {2, 0, 0, 1}, {-2, 0, 0, -1}, {0, 2, -1, 0}, {0, -2, 1, 0}};
                for (int[] side : sides) {
                    BlockPos next = at.add(side[0], 0, side[1]);
                    BlockPos mid = at.add(side[0] / 2, 0, side[1] / 2);
                    boolean free = true;
                    for (int k = 0; k <= 4 && free; k++) {
                        BlockPos view = mid.add(side[2] * k, 0, side[3] * k);
                        free = dreams.getBlockState(view).getCollisionShape(dreams, view).isEmpty() && dreams.getBlockState(view.up()).getCollisionShape(dreams, view.up()).isEmpty();
                    }
                    free &= dreams.getBlockState(next).getCollisionShape(dreams, next).isEmpty() && dreams.getBlockState(next.up()).getCollisionShape(dreams, next.up()).isEmpty()
                        && !dreams.getBlockState(next.down()).getCollisionShape(dreams, next.down()).isEmpty();
                    if (free) {
                        float yaw = (float)(Math.atan2(side[3], side[2]) * 180.0 / Math.PI) - 90.0F;
                        for (com.windykindy49.dreamrift.entity.FigureEntity f : new com.windykindy49.dreamrift.entity.FigureEntity[]{first, second}) {
                            BlockPos stand = f == first ? at : next;
                            f.refreshPositionAndAngles(stand.getX() + 0.5, stand.getY(), stand.getZ() + 0.5, yaw, 0.0F);
                            f.setBodyYaw(yaw);
                            f.setHeadYaw(yaw);
                        }
                        net.minecraft.util.math.Vec3d middle = v(at.getX() + 0.5 + side[0] / 2.0, at.getY(), at.getZ() + 0.5 + side[1] / 2.0);
                        lookAt(dreams, middle.add(side[2] * 3.6, 1.5, side[3] * 3.6), middle.add(0.0, 1.0, 0.0));
                        break;
                    }
                }
            } else if (!figures.isEmpty()) {
                com.windykindy49.dreamrift.entity.FigureEntity f = figures.get(0);
                lookAt(dreams, f.getPos().add(0.0, 1.5, -3.2), f.getPos().add(0.0, 1.0, 0.0));
            }
        }
        if (t == 19680) {
            SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            viewer.clearStatusEffects();
            viewer.changeGameMode(GameMode.SURVIVAL);
            viewer.teleport(w, 30.5, Y, 40.5, 0.0F, 0.0F);
            if (gVillager != null) {
                gVillager.discard();
            }
            d.known.removeIf(k -> k.startsWith("entry."));
            for (String entry : com.windykindy49.dreamrift.core.Sonnik.ENTRIES) {
                d.known.add("entry." + entry);
                if (entry.equals("uninvited")) {
                    break;
                }
            }
            d.counters.put("uninvited_visits", 3);
            d.counters.put("uninvited_caught", 2);
            viewer.setExperienceLevel(0);
            com.windykindy49.dreamrift.core.Sonnik.open(viewer);
        }
        if (t == 19780) {
            viewer.closeHandledScreen();
            viewer.changeGameMode(GameMode.CREATIVE);
            com.windykindy49.dreamrift.core.Nightmares.quiet = false;
            com.windykindy49.dreamrift.core.Uninvited.reset();
            DreamerState.of(server).meetings = new net.minecraft.nbt.NbtCompound();
            com.windykindy49.dreamrift.plane.Nights.forced = -1;
        }
    }

    private static net.minecraft.entity.passive.VillagerEntity gVillager;

    /** Opens the dream book for the viewer knowing every chapter up to and including this one (or, with a step, all but every so-manieth). */
    private static void bookAt(String upTo, int leaveOut, int level) {
        Dreamer d = DreamerState.of(viewer);
        viewer.closeHandledScreen();
        d.known.removeIf(k -> k.startsWith("entry.") || k.startsWith("read.") || k.startsWith("story."));
        int n = 0;
        for (String entry : com.windykindy49.dreamrift.core.Sonnik.ENTRIES) {
            if (leaveOut <= 0 || n++ % leaveOut != leaveOut - 1) {
                d.known.add(entry.startsWith("page_") ? "story." + entry.substring(5) : "entry." + entry);
                if (n % 4 != 0) {
                    d.known.add("read." + entry);
                }
            }
            if (entry.equals(upTo)) {
                break;
            }
        }
        viewer.setExperienceLevel(level);
        com.windykindy49.dreamrift.core.Sonnik.open(viewer);
    }

    /** The dream book as a guide: its first page, a section, chapters with words, recipes and creatures, the constellations. */
    private static void book(MinecraftServer server, ServerWorld w) {
        Dreamer d = DreamerState.of(viewer);
        if (t == 19910) {
            if (SleepManager.isAsleep(viewer)) {
                SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            viewer.clearStatusEffects();
            viewer.changeGameMode(GameMode.SURVIVAL);
            w.setTimeOfDay(6000L);
            viewer.teleport(w, 30.5, Y, 40.5, 0.0F, 0.0F);
            net.minecraft.nbt.NbtList marks = new net.minecraft.nbt.NbtList();
            for (String mark : new String[]{"workbench", "onirite", "fears"}) {
                marks.add(net.minecraft.nbt.NbtString.of(mark));
            }
            d.memory.put("bookmarks", marks);
            d.rank = Dreamer.RANK_WALKER;
            // the first page: some chapters open, some not
            bookAt(null, 3, 98);
        }
        if (t == 20030) {
            bookAt(null, 3, 107);
        }
        if (t == 20150) {
            bookAt(null, 3, 100);
        }
        if (t == 20270) {
            bookAt("workbench", 0, 0);
        }
        if (t == 20390) {
            viewer.setExperienceLevel(201);
        }
        if (t == 20510) {
            viewer.setExperienceLevel(202);
        }
        if (t == 20630) {
            bookAt("moth", 0, 0);
        }
        if (t == 20750) {
            bookAt("onirite", 0, 0);
        }
        if (t == 20870) {
            bookAt(null, 0, 81);
        }
        if (t == 20930) {
            bookAt(null, 0, 300);
        }
        if (t == 20980) {
            viewer.closeHandledScreen();
            viewer.setExperienceLevel(0);
            d.memory.remove("bookmarks");
        }
    }

    private static com.windykindy49.dreamrift.entity.WanderingNightmareEntity gGreat, gLesser;
    private static com.windykindy49.dreamrift.entity.BottleEntity gBottle;
    private static BlockPos gBank;

    /** The invasion of nightmares and the letters in bottles: the Great Nightmare on a stream with one of the common kind beside it, a bottle adrift, and the letter being written. */
    private static void sixteen(MinecraftServer server, ServerWorld w) {
        ServerWorld plane = com.windykindy49.dreamrift.plane.Plane.world(server);
        int level = com.windykindy49.dreamrift.plane.PlaneField.LEVEL;
        Dreamer d = DreamerState.of(viewer);
        if (t == 21010) {
            if (SleepManager.isAsleep(viewer)) {
                SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            viewer.clearStatusEffects();
            viewer.closeHandledScreen();
            viewer.setExperienceLevel(0);
            com.windykindy49.dreamrift.plane.Nights.forced = 0;
            com.windykindy49.dreamrift.core.Nightmares.quiet = true;
            com.windykindy49.dreamrift.core.Uninvited.forced = 0;
            com.windykindy49.dreamrift.plane.Bottles.quiet = true;
            DreamerState.of(server).invasion = new net.minecraft.nbt.NbtCompound();
            d.badDream = false;
            viewer.changeGameMode(GameMode.SURVIVAL);
            w.setTimeOfDay(15000L);
            viewer.teleport(w, 30.5, Y, 40.5, 0.0F, 0.0F);
        }
        if (t == 21020) {
            viewer.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            SleepManager.fallAsleep(viewer, false);
        }
        if (t == 21060) {
            com.windykindy49.dreamrift.plane.Plane.enter(viewer, d);
        }
        if (t == 21130) {
            viewer.changeGameMode(GameMode.CREATIVE);
            fly();
            gBank = com.windykindy49.dreamrift.plane.PlaneField.nearestStream(viewer.getBlockX(), viewer.getBlockZ(), 64);
            com.windykindy49.dreamrift.core.Invasion.paused = false;
            com.windykindy49.dreamrift.core.Invasion.force(server);
        }
        if (t == 21240) {
            gGreat = com.windykindy49.dreamrift.core.Invasion.great();
            Dreamrift.LOG.info("GALLERY the great nightmare: " + gGreat + ", bank " + gBank);
            if (gGreat != null) {
                gGreat.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.0);
                // it turns its head to whoever looks at it
                net.minecraft.util.math.Vec3d flow = com.windykindy49.dreamrift.plane.PlaneField.flow(gGreat.getX(), gGreat.getZ());
                net.minecraft.util.math.Vec3d along = flow.lengthSquared() < 1.0e-8 ? v(1.0, 0.0, 0.0) : flow.normalize();
                gLesser = com.windykindy49.dreamrift.plane.PlaneLife.wanderer(plane, BlockPos.ofFloored(gGreat.getX() + along.x * 3.2, level + 1, gGreat.getZ() + along.z * 3.2), false);
                gLesser.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.0);
                net.minecraft.util.math.Vec3d side = v(-along.z, 0.0, along.x);
                net.minecraft.util.math.Vec3d cam = gGreat.getPos().add(along.multiply(1.6)).add(side.multiply(9.0)).add(0.0, 0.6, 0.0);
                float yaw = (float)(Math.atan2(side.z, side.x) * 180.0 / Math.PI) - 90.0F;
                gGreat.refreshPositionAndAngles(gGreat.getX(), gGreat.getY(), gGreat.getZ(), yaw, 0.0F);
                gGreat.setHeadYaw(yaw);
                gGreat.setBodyYaw(yaw);
                gLesser.refreshPositionAndAngles(gLesser.getX(), gLesser.getY(), gLesser.getZ(), yaw, 0.0F);
                gLesser.setHeadYaw(yaw);
                gLesser.setBodyYaw(yaw);
                lookAt(plane, cam, gGreat.getPos().add(along.multiply(1.6)).add(0.0, 1.5, 0.0));
                fly();
            }
        }
        if ((t == 21300 || t == 21420) && gGreat != null) {
            Dreamrift.LOG.info("GALLERY at " + t + ": viewer " + viewer.getPos() + " yaw " + viewer.getYaw() + " pitch " + viewer.getPitch() + " flying " + viewer.getAbilities().flying + " in " + viewer.getWorld().getRegistryKey().getValue()
                + "; great " + gGreat.getPos() + " removed " + gGreat.isRemoved() + " on " + plane.getBlockState(gGreat.getBlockPos().down()) + "; now " + com.windykindy49.dreamrift.core.Invasion.great());
        }
        if (t == 21370 && gGreat != null) {
            // from further off and above: the size of it against the stream, and its life across the top of the screen
            gGreat.damage(plane.getDamageSources().playerAttack(viewer), 90.0F);
            net.minecraft.util.math.Vec3d flow = com.windykindy49.dreamrift.plane.PlaneField.flow(gGreat.getX(), gGreat.getZ());
            net.minecraft.util.math.Vec3d along = flow.lengthSquared() < 1.0e-8 ? v(1.0, 0.0, 0.0) : flow.normalize();
            lookAt(plane, gGreat.getPos().add(along.multiply(-15.0)).add(-along.z * 6.0, 6.0, along.x * 6.0), gGreat.getPos().add(0.0, 1.2, 0.0));
            fly();
        }
        if (t == 21490) {
            com.windykindy49.dreamrift.core.Invasion.call_off(server);
            com.windykindy49.dreamrift.core.Invasion.paused = true;
            if (gLesser != null) {
                gLesser.discard();
            }
            plane.getEntitiesByClass(com.windykindy49.dreamrift.entity.WanderingNightmareEntity.class, viewer.getBoundingBox().expand(96.0), n -> true).forEach(n -> n.discard());
            plane.getEntitiesByClass(com.windykindy49.dreamrift.entity.DreamFireflyEntity.class, viewer.getBoundingBox().expand(96.0), f -> f.isDark()).forEach(f -> f.discard());
            if (gBank != null) {
                net.minecraft.item.ItemStack letter = new net.minecraft.item.ItemStack(com.windykindy49.dreamrift.registry.ModItems.LETTER_BOTTLE);
                letter.getOrCreateNbt().putString(com.windykindy49.dreamrift.plane.Bottles.TEXT, "Whoever finds this: I was here, I was asleep, and it was beautiful.");
                gBottle = com.windykindy49.dreamrift.plane.Bottles.cast(viewer, letter, gBank);
            }
        }
        if (t >= 21490 && t < 21610 && t % 5 == 0 && gBottle != null && !gBottle.isRemoved()) {
            // the one who takes the picture goes down the stream beside it
            net.minecraft.util.math.Vec3d flow = com.windykindy49.dreamrift.plane.PlaneField.flow(gBottle.getX(), gBottle.getZ());
            net.minecraft.util.math.Vec3d along = flow.lengthSquared() < 1.0e-8 ? v(1.0, 0.0, 0.0) : flow.normalize();
            lookAt(plane, gBottle.getPos().add(along.multiply(1.2)).add(-along.z * 2.2, -0.75, along.x * 2.2), gBottle.getPos().add(0.0, 0.3, 0.0));
            fly();
        }
        if (t == 21610) {
            if (gBottle != null) {
                gBottle.discard();
            }
            DreamerState.of(server).bottles = new net.minecraft.nbt.NbtCompound();
            viewer.setExperienceLevel(310);
            com.windykindy49.dreamrift.net.Net.letter(viewer, net.minecraft.util.Hand.MAIN_HAND, "");
        }
        if (t == 21740) {
            viewer.closeHandledScreen();
            viewer.setExperienceLevel(0);
            land();
            viewer.changeGameMode(GameMode.SURVIVAL);
            SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
        }
        // and what the dream book says of both
        if (t == 21760) {
            w.setTimeOfDay(6000L);
            d.rank = Dreamer.RANK_WALKER;
            bookAt("invasion", 0, 0);
        }
        if (t == 21880) {
            viewer.setExperienceLevel(201);
        }
        if (t == 22000) {
            viewer.setExperienceLevel(202);
        }
        if (t == 22120) {
            bookAt("bottles", 0, 0);
        }
        if (t == 22240) {
            viewer.setExperienceLevel(201);
        }
        if (t == 22360) {
            viewer.closeHandledScreen();
            viewer.setExperienceLevel(0);
        }
    }

    private static com.windykindy49.dreamrift.entity.RiftEntity gDeeper;
    private static com.windykindy49.dreamrift.entity.DoubleEntity gDouble;
    private static net.minecraft.entity.passive.CowEntity gCow;

    /** A dream within a dream, and one's double: the second rift, the dream behind it from inside and from below, the double waiting and the double running. */
    private static void seventeen(MinecraftServer server, ServerWorld w) {
        ServerWorld plane = com.windykindy49.dreamrift.plane.Plane.world(server);
        ServerWorld dreams = com.windykindy49.dreamrift.core.DreamWorld.world(server);
        int level = com.windykindy49.dreamrift.plane.PlaneField.LEVEL;
        Dreamer d = DreamerState.of(viewer);
        if (t == 22410) {
            if (SleepManager.isAsleep(viewer)) {
                SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            viewer.clearStatusEffects();
            viewer.closeHandledScreen();
            viewer.setExperienceLevel(0);
            com.windykindy49.dreamrift.plane.Nights.forced = 0;
            com.windykindy49.dreamrift.core.Nightmares.quiet = true;
            com.windykindy49.dreamrift.core.Uninvited.forced = 0;
            com.windykindy49.dreamrift.core.Invasion.paused = true;
            com.windykindy49.dreamrift.core.Inner.forced = 1;
            d.badDream = false;
            d.nightmare = "";
            d.rank = Dreamer.RANK_WALKER;
            viewer.changeGameMode(GameMode.SURVIVAL);
            w.setTimeOfDay(15000L);
            gCow = net.minecraft.entity.EntityType.COW.create(w);
            gCow.refreshPositionAndAngles(34.5, Y, 40.5, 0.0F, 0.0F);
            gCow.setAiDisabled(true);
            w.spawnEntity(gCow);
            com.windykindy49.dreamrift.core.Slumber.sleep(gCow, 12000);
            viewer.teleport(w, 33.0, Y, 40.5, 0.0F, 0.0F);
        }
        if (t == 22420) {
            viewer.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            SleepManager.fallAsleep(viewer, false, gCow);
        }
        if (t == 22440) {
            gDeeper = dreams.getEntitiesByClass(com.windykindy49.dreamrift.entity.RiftEntity.class, viewer.getBoundingBox().expand(40.0),
                r -> r.getKind() == com.windykindy49.dreamrift.entity.RiftEntity.DEEPER).stream().findFirst().orElse(null);
            Dreamrift.LOG.info("GALLERY the second rift: " + gDeeper + ", inner " + d.inner);
            if (gDeeper != null) {
                viewer.changeGameMode(GameMode.CREATIVE);
                BlockPos o = com.windykindy49.dreamrift.core.DreamWorld.origin(d.plot);
                net.minecraft.util.math.Vec3d to = gDeeper.getPos().add(0.0, 1.3, 0.0);
                net.minecraft.util.math.Vec3d in = v(o.getX() + 0.5 - gDeeper.getX(), 0.0, o.getZ() + 0.5 - gDeeper.getZ()).normalize();
                lookAt(dreams, gDeeper.getPos().add(in.multiply(5.5)).add(-in.z * 1.5, 0.3, in.x * 1.5), to);
                fly();
            }
        }
        if (t == 22600 && gDeeper != null) {
            // through it, on one's own feet: weight turns over
            land();
            viewer.changeGameMode(GameMode.SURVIVAL);
            com.windykindy49.dreamrift.plane.Plane.step(viewer, gDeeper);
        }
        if ((t == 22660 || t == 22720) && d.inner != null) {
            Dreamrift.LOG.info("GALLERY in the inner dream at " + t + ": viewer " + viewer.getPos() + " on ground " + viewer.isOnGround() + ", ground overhead at " + d.inner.getY() + ", within " + d.within
                + ", turned over " + com.windykindy49.dreamrift.core.Inner.inverted(viewer));
        }
        if (t == 22730 && d.inner != null) {
            // from below and to one side: the whole of it, hanging
            viewer.changeGameMode(GameMode.CREATIVE);
            net.minecraft.util.math.Vec3d c = net.minecraft.util.math.Vec3d.ofCenter(d.inner);
            lookAt(dreams, c.add(13.0, -9.0, -13.0), c.add(0.0, -1.5, 0.0));
            fly();
        }
        if (t == 22850) {
            land();
            viewer.changeGameMode(GameMode.SURVIVAL);
            SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            com.windykindy49.dreamrift.core.Inner.forced = 0;
            if (gCow != null) {
                gCow.discard();
            }
            viewer.clearStatusEffects();
            viewer.teleport(w, 30.5, Y, 40.5, 0.0F, 0.0F);
        }
        // ---- the double
        if (t == 22860) {
            viewer.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            d.memory.remove("walk_before");
            SleepManager.fallAsleep(viewer, false);
        }
        if (t == 22900) {
            com.windykindy49.dreamrift.plane.Plane.enter(viewer, d);
        }
        if (t == 22970) {
            gBank = com.windykindy49.dreamrift.plane.PlaneField.nearestStream(viewer.getBlockX(), viewer.getBlockZ(), 64);
            if (gBank != null) {
                // the way of the night before: down the stream from here
                java.util.List<Long> way = new java.util.ArrayList<>();
                double x = gBank.getX() + 0.5, z = gBank.getZ() + 0.5;
                way.add(BlockPos.asLong(gBank.getX(), level + 1, gBank.getZ()));
                for (int n = 1; n < 40; n++) {
                    net.minecraft.util.math.Vec3d flow = com.windykindy49.dreamrift.plane.PlaneField.flow(x, z);
                    if (flow.lengthSquared() < 1.0e-8) {
                        break;
                    }
                    // up the stream: near the middle of the plane the streams go round it, and a way down them comes back on itself
                    flow = flow.normalize().multiply(-3.0);
                    BlockPos next = com.windykindy49.dreamrift.plane.PlaneField.nearestStream((int)Math.floor(x + flow.x), (int)Math.floor(z + flow.z), 4);
                    if (next == null) {
                        break;
                    }
                    x = next.getX() + 0.5;
                    z = next.getZ() + 0.5;
                    way.add(BlockPos.asLong(next.getX(), level + 1, next.getZ()));
                }
                net.minecraft.nbt.NbtCompound before = new net.minecraft.nbt.NbtCompound();
                before.putLongArray("way", way);
                before.putInt("dreams", 12);
                d.memory.put("walk_before", before);
                // it shows itself to one who is near where the way began
                viewer.teleport(plane, gBank.getX() + 2.5, level + 1.0, gBank.getZ() + 0.5, 0.0F, 0.0F);
            }
        }
        if (t == 23030) {
            gDouble = com.windykindy49.dreamrift.plane.Doubles.of(viewer.getUuid());
            Dreamrift.LOG.info("GALLERY the double: " + gDouble + "; asleep " + SleepManager.isAsleep(viewer) + " in " + viewer.getWorld().getRegistryKey().getValue() + " at " + viewer.getPos() + ", bank " + gBank
                + ", way " + d.memory.getCompound("walk_before").getLongArray("way").length + ", waiting " + com.windykindy49.dreamrift.plane.Doubles.waiting(d));
            if (gDouble != null) {
                viewer.changeGameMode(GameMode.CREATIVE);
                net.minecraft.util.math.Vec3d ahead = gDouble.end().subtract(gDouble.getPos()).multiply(1.0, 0.0, 1.0).normalize();
                lookAt(plane, gDouble.getPos().add(ahead.multiply(3.2)).add(-ahead.z * 1.6, 0.1, ahead.x * 1.6), gDouble.getPos().add(0.0, 1.0, 0.0));
                fly();
            }
        }
        if (t == 23150 && gDouble != null) {
            gDouble.interact(viewer, net.minecraft.util.Hand.MAIN_HAND);
        }
        if (t >= 23150 && t < 23280 && t % 4 == 0 && gDouble != null && !gDouble.isRemoved()) {
            // beside it as it runs
            net.minecraft.util.math.Vec3d ahead = gDouble.end().subtract(gDouble.getPos()).multiply(1.0, 0.0, 1.0);
            ahead = ahead.lengthSquared() < 1.0e-6 ? v(1.0, 0.0, 0.0) : ahead.normalize();
            lookAt(plane, gDouble.getPos().add(ahead.multiply(2.6)).add(-ahead.z * 3.0, 0.2, ahead.x * 3.0), gDouble.getPos().add(0.0, 1.0, 0.0));
            fly();
        }
        if (t == 23290) {
            land();
            viewer.changeGameMode(GameMode.SURVIVAL);
            SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            d.memory.remove("walk_before");
            com.windykindy49.dreamrift.plane.Doubles.reset();
        }
        // and what the dream book says of both
        if (t == 23300) {
            w.setTimeOfDay(6000L);
            bookAt("inner_dream", 0, 0);
        }
        if (t == 23390) {
            viewer.closeHandledScreen();
            viewer.setExperienceLevel(0);
        }
    }

    private static BlockPos gAnchor, gBelow, gInside;
    private static java.util.List<BlockPos> gRoom = new java.util.ArrayList<>();

    /** Free spots of the room with the bed, a little apart from one another. */
    private static java.util.List<BlockPos> roomSpots(ServerWorld dreams, BlockPos o) {
        java.util.List<BlockPos> out = new java.util.ArrayList<>();
        for (int r = 2; r <= com.windykindy49.dreamrift.core.Loom.HOME_R - 2; r++) {
            for (BlockPos c : BlockPos.iterate(o.add(-r, -1, -r), o.add(r, 1, r))) {
                if (Math.max(Math.abs(c.getX() - o.getX()), Math.abs(c.getZ() - o.getZ())) != r || !dreams.getBlockState(c).isAir() || !dreams.getBlockState(c.up()).isAir()
                    || !dreams.getBlockState(c.down()).isSolidBlock(dreams, c.down()) || dreams.getBlockState(c.down()).hasBlockEntity()) {
                    continue;
                }
                boolean apart = true;
                for (BlockPos had : out) {
                    apart &= had.getSquaredDistance(c) >= 5.0;
                }
                if (apart) {
                    out.add(c.toImmutable());
                }
            }
        }
        return out;
    }

    /** The seventh stage, second part: the loom by the bed with the traps and the guardians about it; a woven island with something built on it; a guardian close to; and the book. */
    private static void loom(MinecraftServer server, ServerWorld w) {
        ServerWorld dreams = DreamWorld.world(server);
        Dreamer d = DreamerState.of(viewer);
        if (t == 25810) {
            if (SleepManager.isAsleep(viewer)) {
                SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            viewer.clearStatusEffects();
            viewer.closeHandledScreen();
            viewer.setExperienceLevel(0);
            com.windykindy49.dreamrift.core.Nightmares.quiet = true;
            com.windykindy49.dreamrift.core.Uninvited.forced = 0;
            d.badDream = false;
            d.nightmare = "";
            d.rank = Dreamer.RANK_WEAVER;
            for (String key : new String[]{com.windykindy49.dreamrift.core.Loom.ISLES_KEY, com.windykindy49.dreamrift.core.Loom.HOME_KEY, com.windykindy49.dreamrift.core.Loom.LOOM_KEY,
                com.windykindy49.dreamrift.core.Loom.LOOM_ITEMS}) {
                d.memory.remove(key);
            }
            viewer.changeGameMode(GameMode.SURVIVAL);
            w.setTimeOfDay(15000L);
            viewer.teleport(w, 30.5, Y, 40.5, 0.0F, 0.0F);
        }
        if (t == 25820 || t == 26040) {
            viewer.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            SleepManager.fallAsleep(viewer, false);
        }
        if (t == 25850) {
            // the first night: the loom is set up, the room is fitted out, three islands are given to the dream
            BlockPos o = DreamWorld.origin(d.home());
            gRoom = roomSpots(dreams, o);
            Dreamrift.LOG.info("GALLERY the loom: " + gRoom.size() + " spots in the room");
            if (gRoom.size() >= 6) {
                BlockPos at = gRoom.get(0);
                dreams.setBlockState(at, ModBlocks.DREAM_LOOM.getDefaultState());
                com.windykindy49.dreamrift.core.Loom.loomPlaced(viewer, at, dreams.getBlockState(at));
                if (dreams.getBlockEntity(at) instanceof com.windykindy49.dreamrift.station.StationBlockEntity be) {
                    be.setStack(0, new ItemStack(ModItems.DREAMSTONE, 16));
                    be.setStack(1, new ItemStack(ModItems.CLOUD_WOOL, 8));
                    be.setStack(2, new ItemStack(ModItems.DREAM, 16));
                }
                dreams.setBlockState(gRoom.get(1), ModBlocks.DREAM_SNARE.getDefaultState());
                dreams.setBlockState(gRoom.get(2), ModBlocks.DREAM_LOOP.getDefaultState());
                dreams.setBlockState(gRoom.get(3).down(), ModBlocks.FALSE_FLOOR.getDefaultState());
                for (int k = 4; k <= 5; k++) {
                    dreams.setBlockState(gRoom.get(k), ModBlocks.GUARDIAN_POST.getDefaultState());
                    com.windykindy49.dreamrift.core.Loom.postPlaced(dreams, viewer, gRoom.get(k));
                }
                for (int n = 0; n < 3; n++) {
                    com.windykindy49.dreamrift.core.Loom.weave(viewer);
                }
                viewer.changeGameMode(GameMode.CREATIVE);
                // the loom close to, from its front, where the heart is
                net.minecraft.util.math.Vec3d loomAt = net.minecraft.util.math.Vec3d.ofBottomCenter(at);
                lookAt(dreams, loomAt.add(1.1, 1.25, -2.3), loomAt.add(0.0, 0.55, 0.0));
                fly();
            }
        }
        if (t == 25945 && gRoom.size() >= 6) {
            // and the room from above: the loom, the snare, the loop, the posts with their guardians
            net.minecraft.util.math.Vec3d mid = net.minecraft.util.math.Vec3d.ofBottomCenter(DreamWorld.origin(d.home()));
            lookAt(dreams, mid.add(-7.5, 7.5, -7.5), mid.add(0.0, 0.5, 0.0));
            fly();
        }
        if (t == 26030) {
            land();
            viewer.changeGameMode(GameMode.SURVIVAL);
            SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            viewer.clearStatusEffects();
            viewer.teleport(w, 30.5, Y, 40.5, 0.0F, 0.0F);
        }
        if (t == 26080 && !d.wovenAt.isEmpty()) {
            // the second night: the islands have risen; something is built on one
            BlockPos o = DreamWorld.origin(d.home()), at = d.wovenAt.get(0);
            for (int x = -2; x <= 2; x++) {
                for (int z = -2; z <= 2; z++) {
                    boolean wall = Math.abs(x) == 2 || Math.abs(z) == 2;
                    for (int y = 0; y <= 3; y++) {
                        boolean door = x == 0 && z == -2 && y <= 1, window = y == 1 && wall && !door && (x == 0 || z == 0);
                        if (y == 3 || (wall && !door)) {
                            dreams.setBlockState(at.add(x, y, z), (window ? ModBlocks.MOON_GLASS : y == 3 ? ModBlocks.SLEEP_PLANKS : (Math.abs(x) == 2 && Math.abs(z) == 2 ? ModBlocks.SLEEP_LOG : ModBlocks.SLEEP_PLANKS))
                                .getDefaultState());
                        }
                    }
                }
            }
            dreams.setBlockState(at.add(3, 0, -3), ModBlocks.GUARDIAN_POST.getDefaultState());
            viewer.changeGameMode(GameMode.CREATIVE);
            net.minecraft.util.math.Vec3d mid = net.minecraft.util.math.Vec3d.ofBottomCenter(at), in = net.minecraft.util.math.Vec3d.ofBottomCenter(o).subtract(mid).normalize();
            lookAt(dreams, mid.add(in.x * 11.0 - in.z * 7.0, 6.5, in.z * 11.0 + in.x * 7.0), mid.add(0.0, 1.0, 0.0));
            fly();
        }
        if (t == 26260 && gRoom.size() >= 6) {
            // a guardian close to, by its post, the snare and the loop on the floor beside it
            java.util.List<com.windykindy49.dreamrift.entity.WovenGuardianEntity> guards = dreams.getEntitiesByClass(com.windykindy49.dreamrift.entity.WovenGuardianEntity.class,
                new net.minecraft.util.math.Box(DreamWorld.origin(d.home())).expand(14.0), g -> true);
            Dreamrift.LOG.info("GALLERY guardians in the room: " + guards.size());
            if (!guards.isEmpty()) {
                com.windykindy49.dreamrift.entity.WovenGuardianEntity guard = guards.get(0);
                guard.setAiDisabled(true);
                net.minecraft.util.math.Vec3d at = guard.getPos(), o = net.minecraft.util.math.Vec3d.ofBottomCenter(DreamWorld.origin(d.home())), in = o.subtract(at).normalize();
                lookAt(dreams, at.add(in.x * 3.0 - in.z * 1.2, 1.3, in.z * 3.0 + in.x * 1.2), at.add(0.0, 1.1, 0.0));
                fly();
                float yaw = (float)(Math.atan2(in.z, in.x) * 180.0 / Math.PI) - 90.0F;
                guard.setYaw(yaw);
                guard.setBodyYaw(yaw);
                guard.setHeadYaw(yaw);
            }
        }
        if (t == 26440) {
            land();
            viewer.changeGameMode(GameMode.SURVIVAL);
            SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            viewer.clearStatusEffects();
            viewer.teleport(w, 30.5, Y, 40.5, 0.0F, 0.0F);
        }
        if (t == 26450) {
            w.setTimeOfDay(6000L);
            bookAt("loom", 0, 0);
        }
        if (t == 26570) {
            bookAt("traps", 0, 0);
        }
        if (t == 26690) {
            bookAt("guardians", 1, 201);
        }
        if (t == 26790) {
            viewer.closeHandledScreen();
            viewer.setExperienceLevel(0);
        }
    }

    /** A block of a stream near a spot, whose distance from the middle of the plane lies between two bounds. */
    private static BlockPos streamAt(ServerWorld plane, int x, int z, double nearest, double furthest) {
        for (int ring = 0; ring <= 14; ring++) {
            for (int k = 0; k < Math.max(1, ring * 6); k++) {
                double a = k * Math.PI * 2.0 / Math.max(1, ring * 6);
                BlockPos at = com.windykindy49.dreamrift.plane.PlaneField.nearestStream(x + (int)Math.round(Math.cos(a) * ring * 12), z + (int)Math.round(Math.sin(a) * ring * 12), 40);
                if (at == null) {
                    continue;
                }
                double far = Math.hypot(at.getX() + 0.5, at.getZ() + 0.5);
                if (far >= nearest && far <= furthest && plane.getBlockState(at).isOf(ModBlocks.DREAM_GLAZE) && plane.getBlockState(at.up()).isAir()) {
                    return at;
                }
            }
        }
        return null;
    }

    /** The seventh stage, first part: an anchor of a dream set down on a stream; the veil of the Source before one it does not let through; the Source and one of its beasts; and the book. */
    private static void seventh(MinecraftServer server, ServerWorld w) {
        ServerWorld plane = com.windykindy49.dreamrift.plane.Plane.world(server);
        int level = com.windykindy49.dreamrift.plane.PlaneField.LEVEL, upper = com.windykindy49.dreamrift.plane.PlaneField.UPPER;
        Dreamer d = DreamerState.of(viewer);
        if (t >= 24810 && t < 25600 && plane != null && viewer.getWorld() == plane && t % 5 == 0) {
            // the beasts of the upper reaches are kept out of the pictures, all but the one that is meant to be in them
            for (com.windykindy49.dreamrift.entity.WanderingNightmareEntity beast : plane.getEntitiesByClass(com.windykindy49.dreamrift.entity.WanderingNightmareEntity.class,
                viewer.getBoundingBox().expand(140.0), b -> !b.getCommandTags().contains("gallery"))) {
                beast.discard();
            }
        }
        if (t == 24810) {
            if (SleepManager.isAsleep(viewer)) {
                SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            viewer.clearStatusEffects();
            viewer.closeHandledScreen();
            viewer.setExperienceLevel(0);
            com.windykindy49.dreamrift.plane.Nights.forced = 0;
            com.windykindy49.dreamrift.core.Nightmares.quiet = true;
            d.badDream = false;
            d.nightmare = "";
            d.rank = Dreamer.RANK_WALKER;
            d.memory.remove(com.windykindy49.dreamrift.plane.Anchor.KEY);
            viewer.changeGameMode(GameMode.SURVIVAL);
            w.setTimeOfDay(15000L);
            viewer.teleport(w, 30.5, Y, 40.5, 0.0F, 0.0F);
        }
        if (t == 24820) {
            viewer.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            SleepManager.fallAsleep(viewer, false);
        }
        if (t == 24860) {
            com.windykindy49.dreamrift.plane.Plane.enter(viewer, d);
        }
        if (t == 24930) {
            // an anchor on a stream
            BlockPos own = com.windykindy49.dreamrift.plane.Plane.ownRift(viewer.getUuid());
            gAnchor = own == null ? null : streamAt(plane, own.getX() + 24, own.getZ() + 10, 0.0, 900.0);
            Dreamrift.LOG.info("GALLERY the anchor: " + gAnchor);
            if (gAnchor != null) {
                gAnchor = gAnchor.up();
                plane.setBlockState(gAnchor, ModBlocks.DREAM_ANCHOR.getDefaultState());
                com.windykindy49.dreamrift.plane.Anchor.set(viewer, gAnchor);
                viewer.changeGameMode(GameMode.CREATIVE);
                net.minecraft.util.math.Vec3d at = net.minecraft.util.math.Vec3d.ofBottomCenter(gAnchor);
                lookAt(plane, at.add(3.2, 0.3, 2.4), at.add(0.0, 0.9, 0.0));
                fly();
            }
        }
        if (t == 25110) {
            // the veil, before one it does not let through
            gBelow = streamAt(plane, upper - 26, 0, upper - 34.0, upper - 18.0);
            gInside = streamAt(plane, upper + 420, 0, upper + 330.0, upper + 700.0);
            Dreamrift.LOG.info("GALLERY the veil: below " + gBelow + ", inside " + gInside);
            if (gBelow != null) {
                land();
                viewer.changeGameMode(GameMode.SURVIVAL);
                double a = Math.atan2(gBelow.getZ() + 0.5, gBelow.getX() + 0.5);
                net.minecraft.util.math.Vec3d at = v(gBelow.getX() + 0.5, level + 1.0, gBelow.getZ() + 0.5);
                lookAt(plane, at, at.add(Math.cos(a) * 20.0 - Math.sin(a) * 9.0, 3.2, Math.sin(a) * 20.0 + Math.cos(a) * 9.0));
            }
        }
        if (t == 25290 && gInside != null) {
            // a Weaver in the Source: the sky there
            d.rank = Dreamer.RANK_WEAVER;
            viewer.changeGameMode(GameMode.CREATIVE);
            double a = Math.atan2(gInside.getZ() + 0.5, gInside.getX() + 0.5);
            net.minecraft.util.math.Vec3d at = v(gInside.getX() + 0.5, level + 4.0, gInside.getZ() + 0.5);
            lookAt(plane, at, at.add(Math.cos(a) * 30.0 - Math.sin(a) * 12.0, 3.0, Math.sin(a) * 30.0 + Math.cos(a) * 12.0));
            fly();
        }
        if (t == 25470 && gInside != null) {
            // one of its beasts
            com.windykindy49.dreamrift.entity.WanderingNightmareEntity beast = com.windykindy49.dreamrift.plane.PlaneLife.wanderer(plane, gInside.up(), false);
            beast.addCommandTag("gallery");
            beast.setAiDisabled(true);
            net.minecraft.util.math.Vec3d at = v(gInside.getX() + 0.5, level + 1.0, gInside.getZ() + 0.5);
            lookAt(plane, at.add(3.6, 0.4, 2.2), at.add(0.0, 1.0, 0.0));
            fly();
            beast.setYaw((float)(Math.atan2(2.2, 3.6) * 180.0 / Math.PI) - 90.0F);
            beast.setBodyYaw(beast.getYaw());
            beast.setHeadYaw(beast.getYaw());
        }
        if (t == 25590) {
            land();
            viewer.changeGameMode(GameMode.SURVIVAL);
            SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            if (gAnchor != null) {
                plane.setBlockState(gAnchor, net.minecraft.block.Blocks.AIR.getDefaultState());
            }
            d.memory.remove(com.windykindy49.dreamrift.plane.Anchor.KEY);
            viewer.clearStatusEffects();
            viewer.teleport(w, 30.5, Y, 40.5, 0.0F, 0.0F);
        }
        if (t == 25600) {
            w.setTimeOfDay(6000L);
            bookAt(null, 0, 98);
        }
        if (t == 25680) {
            bookAt("source", 0, 0);
        }
        if (t == 25790) {
            viewer.closeHandledScreen();
            viewer.setExperienceLevel(0);
        }
    }

    private static com.windykindy49.dreamrift.plane.Nest.Spot gNest;
    private static com.windykindy49.dreamrift.plane.NestRun gRun;
    private static BlockPos gBitten;

    /** The sixth stage: the threshold of a nest, a bitten rift, the way through the nest, the Eater asleep, awake, stunned over the floor it has bitten, the small dream inside it; and the book. */
    private static void sixth(MinecraftServer server, ServerWorld w) {
        ServerWorld plane = com.windykindy49.dreamrift.plane.Plane.world(server);
        int level = com.windykindy49.dreamrift.plane.PlaneField.LEVEL;
        Dreamer d = DreamerState.of(viewer);
        if (t == 23410) {
            if (SleepManager.isAsleep(viewer)) {
                SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            viewer.clearStatusEffects();
            viewer.closeHandledScreen();
            viewer.setExperienceLevel(0);
            com.windykindy49.dreamrift.plane.Nights.forced = 0;
            com.windykindy49.dreamrift.core.Nightmares.quiet = true;
            com.windykindy49.dreamrift.core.Uninvited.forced = 0;
            com.windykindy49.dreamrift.core.Invasion.paused = true;
            com.windykindy49.dreamrift.plane.NestRun.reset();
            com.windykindy49.dreamrift.plane.NestRun.still = true;
            d.badDream = false;
            d.nightmare = "";
            d.rank = Dreamer.RANK_WALKER;
            viewer.changeGameMode(GameMode.SURVIVAL);
            w.setTimeOfDay(15000L);
            viewer.teleport(w, 30.5, Y, 40.5, 0.0F, 0.0F);
        }
        if (t == 23420) {
            viewer.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            SleepManager.fallAsleep(viewer, false);
        }
        if (t == 23460) {
            com.windykindy49.dreamrift.plane.Plane.enter(viewer, d);
        }
        if (t == 23530) {
            gNest = com.windykindy49.dreamrift.plane.Nest.spot(0);
            Dreamrift.LOG.info("GALLERY the nest: " + gNest);
            if (gNest != null) {
                viewer.changeGameMode(GameMode.CREATIVE);
                net.minecraft.util.math.Vec3d m = net.minecraft.util.math.Vec3d.ofBottomCenter(gNest.middle().up());
                net.minecraft.util.math.Vec3d out = v(gNest.out().getOffsetX(), 0.0, gNest.out().getOffsetZ()), side = v(-out.z, 0.0, out.x);
                lookAt(plane, m.add(out.multiply(-15.0)).add(side.multiply(6.0)).add(0.0, 4.5, 0.0), m.add(out.multiply(2.0)).add(0.0, 1.5, 0.0));
                fly();
                int ccx = Math.floorDiv(gNest.middle().getX(), com.windykindy49.dreamrift.plane.Nest.TRAIL_CELL), ccz = Math.floorDiv(gNest.middle().getZ(), com.windykindy49.dreamrift.plane.Nest.TRAIL_CELL);
                gBitten = null;
                for (int dz = -2; dz <= 2; dz++) {
                    for (int dx = -2; dx <= 2; dx++) {
                        BlockPos at = com.windykindy49.dreamrift.plane.Nest.bitten(ccx + dx, ccz + dz);
                        if (at != null && gNest.far(at.getX(), at.getZ()) > 45.0 && (gBitten == null || gNest.far(at.getX(), at.getZ()) < gNest.far(gBitten.getX(), gBitten.getZ()))) {
                            gBitten = at;
                        }
                    }
                }
            }
        }
        if (t == 23710 && gBitten != null) {
            // what is left of a rift, and the dark running out of it towards the nest
            net.minecraft.util.math.Vec3d at = net.minecraft.util.math.Vec3d.ofBottomCenter(gBitten);
            float yaw = com.windykindy49.dreamrift.plane.Nest.bearing(at.x, at.z);
            net.minecraft.util.math.Vec3d way = v(-Math.sin(yaw * Math.PI / 180.0), 0.0, Math.cos(yaw * Math.PI / 180.0));
            lookAt(plane, at.add(-way.z * 6.0 - way.x * 1.5, 0.4, way.x * 6.0 - way.z * 1.5), at.add(way.multiply(1.5)).add(0.0, 1.3, 0.0));
            fly();
        }
        if (t == 23890 && gNest != null) {
            // through the maw
            net.minecraft.nbt.NbtCompound n = d.memory.getCompound(com.windykindy49.dreamrift.plane.Nest.KEY);
            n.putBoolean("open", true);
            d.memory.put(com.windykindy49.dreamrift.plane.Nest.KEY, n);
            net.minecraft.util.math.Vec3d back = gNest.back();
            viewer.teleport(plane, back.x, back.y, back.z, 0.0F, 0.0F);
        }
        if (t == 23940 && gNest != null) {
            com.windykindy49.dreamrift.entity.RiftEntity maw = plane.getEntitiesByClass(com.windykindy49.dreamrift.entity.RiftEntity.class, viewer.getBoundingBox().expand(30.0),
                r -> r.getKind() == com.windykindy49.dreamrift.entity.RiftEntity.MAW).stream().findFirst().orElse(null);
            if (maw != null) {
                com.windykindy49.dreamrift.plane.Nest.step(viewer, maw);
            }
            gRun = com.windykindy49.dreamrift.plane.NestRun.of(viewer.getUuid());
            Dreamrift.LOG.info("GALLERY in the nest: " + gRun + ", maw " + maw);
            if (gRun != null) {
                lookAt(plane, gRun.spotAt(-5, 5, 5), gRun.spotAt(30, 0, 0));
                fly();
            }
        }
        if (t == 24060 && gRun != null) {
            // the Eater asleep on its floor
            lookAt(plane, gRun.spotAt(com.windykindy49.dreamrift.plane.NestRun.FLOOR - 17, 7, 6), gRun.middle().add(0.0, 1.5, 0.0));
            fly();
        }
        if (t == 24180 && gRun != null) {
            // awake, and its mouth open
            gRun.wake(server);
            gRun.eater().jaw(1.0F);
            lookAt(plane, gRun.spotAt(com.windykindy49.dreamrift.plane.NestRun.FLOOR - 9, 4, 2), gRun.middle().add(0.0, 2.5, 0.0));
            fly();
        }
        if (t == 24300 && gRun != null) {
            // it has bitten the floor, and a seed has stunned it
            gRun.eater().jaw(0.0F);
            net.minecraft.util.math.Vec3d bite = gRun.spotAt(com.windykindy49.dreamrift.plane.NestRun.FLOOR - 6, -6, 1);
            gRun.bite(bite.x, bite.z);
        }
        if (t == 24350 && gRun != null) {
            gRun.eater().stun(400);
            lookAt(plane, gRun.spotAt(com.windykindy49.dreamrift.plane.NestRun.FLOOR - 14, -9, 7), gRun.middle().add(0.0, 1.5, 0.0));
            fly();
        }
        if (t == 24470 && gRun != null) {
            // inside it
            gRun.swallow(viewer);
            viewer.setYaw(35.0F);
        }
        if (t == 24590) {
            if (gRun != null) {
                gRun.burst(viewer);
            }
            land();
            viewer.changeGameMode(GameMode.SURVIVAL);
            SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            com.windykindy49.dreamrift.plane.NestRun.reset();
            com.windykindy49.dreamrift.plane.NestRun.still = false;
            d.memory.remove(com.windykindy49.dreamrift.plane.Nest.KEY);
            viewer.clearStatusEffects();
            viewer.teleport(w, 30.5, Y, 40.5, 0.0F, 0.0F);
        }
        if (t == 24600) {
            w.setTimeOfDay(6000L);
            bookAt(null, 0, 98);
        }
        if (t == 24680) {
            bookAt("eater", 0, 0);
        }
        if (t == 24790) {
            viewer.closeHandledScreen();
            viewer.setExperienceLevel(0);
        }
    }

    private static BlockPos gFerry;
    private static net.minecraft.util.math.Direction gFerryDir;

    /** The fifth stage, fifth part, fourth piece: the constellations. */
    private static void fifthI(MinecraftServer server, ServerWorld w) {
        ServerWorld plane = com.windykindy49.dreamrift.plane.Plane.world(server);
        int level = com.windykindy49.dreamrift.plane.PlaneField.LEVEL;
        Dreamer d = DreamerState.of(viewer);
        if (t == 16910) {
            if (SleepManager.isAsleep(viewer)) {
                SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            viewer.clearStatusEffects();
            com.windykindy49.dreamrift.plane.Nights.forced = 0;
            viewer.changeGameMode(GameMode.SURVIVAL);
            w.setTimeOfDay(13000L);
            viewer.teleport(w, 30.5, Y, 40.5, 0.0F, 0.0F);
            // the book, open at the constellations: some stars lit, some to spend
            d.known.removeIf(k -> k.startsWith("star."));
            for (String star : new String[]{"wanderer.1", "wanderer.2", "wanderer.3", "interpreter.1", "guardian.1", "guardian.2"}) {
                d.known.add("star." + star);
            }
            d.counters.put("stars", 4);
            d.counters.put("stars_earned", 14);
            d.known.add("entry.constellations");
        }
        if (t == 16930) {
            viewer.setExperienceLevel(80);
            com.windykindy49.dreamrift.core.Sonnik.open(viewer);
        }
        if (t == 17050) {
            // pointing at the next star of the Wanderer
            viewer.setExperienceLevel(81 + 3);
        }
        if (t == 17170) {
            viewer.setExperienceLevel(81 + 14);
        }
        if (t == 17290) {
            viewer.closeHandledScreen();
            viewer.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.CloseScreenS2CPacket(0));
            viewer.setExperienceLevel(0);
            viewer.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            SleepManager.fallAsleep(viewer, false);
        }
        if (t == 17300 && !com.windykindy49.dreamrift.plane.Plane.is(viewer.getWorld())) {
            com.windykindy49.dreamrift.plane.Plane.enter(viewer, d);
        }
        if (t == 17310) {
            // the call of the whale: a bank with another across the void from it
            viewer.changeGameMode(GameMode.CREATIVE);
            viewer.getInventory().clear();
            d.known.add("star.wanderer.4");
            d.known.add("star.wanderer.5");
            d.known.add("star.interpreter.5");
            gFerry = null;
            for (int r = 0; r <= 400 && gFerry == null; r += 7) {
                for (int a = 0; a < 48 && gFerry == null; a++) {
                    int x = (int)Math.round(Math.cos(a * Math.PI / 24.0) * r), z = (int)Math.round(Math.sin(a * Math.PI / 24.0) * r);
                    if (!com.windykindy49.dreamrift.plane.PlaneField.stream(x, z)) {
                        continue;
                    }
                    for (net.minecraft.util.math.Direction dir : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
                        BlockPos[] way = com.windykindy49.dreamrift.plane.PlaneLife.across(new BlockPos(x, level, z), dir, 20);
                        if (way != null && way[0].getSquaredDistance(way[1]) < 70.0 * 70.0) {
                            gFerry = new BlockPos(x, level, z);
                            gFerryDir = dir;
                            break;
                        }
                    }
                }
            }
            if (gFerry != null) {
                viewer.getAbilities().flying = false;
                viewer.sendAbilitiesUpdate();
                viewer.teleport(plane, gFerry.getX() + 0.5, level + 1.0, gFerry.getZ() + 0.5, gFerryDir.asRotation(), 0.0F);
            }
        }
        if (t == 17360 && gFerry != null) {
            com.windykindy49.dreamrift.plane.PlaneLife.call(viewer);
            fly();
            lookAt(plane, v(gFerry.getX() + 0.5 - gFerryDir.getOffsetX() * 10.0 + gFerryDir.getOffsetZ() * 9.0, level + 7.0, gFerry.getZ() + 0.5 - gFerryDir.getOffsetZ() * 10.0 - gFerryDir.getOffsetX() * 9.0),
                v(gFerry.getX() + 0.5 + gFerryDir.getOffsetX() * 12.0, level + 0.5, gFerry.getZ() + 0.5 + gFerryDir.getOffsetZ() * 12.0));
        }
        if (t == 17520 && gFerry != null) {
            // onirite seen through stone: three crystals under the bank, and the one who looks standing over them
            BlockPos at = gFerry;
            for (BlockPos ore : new BlockPos[]{at.add(1, -3, 0), at.add(-2, -4, 1), at.add(0, -5, -2)}) {
                for (BlockPos stone : BlockPos.iterate(ore.add(-1, -1, -1), ore.add(1, 1, 1))) {
                    if (plane.getBlockState(stone).isAir()) {
                        plane.setBlockState(stone, com.windykindy49.dreamrift.registry.ModBlocks.DREAMSTONE.getDefaultState());
                    }
                }
                plane.setBlockState(ore, com.windykindy49.dreamrift.registry.ModBlocks.ONIRITE_ORE.getDefaultState());
            }
            viewer.getAbilities().flying = false;
            viewer.sendAbilitiesUpdate();
            lookAt(plane, v(at.getX() + 0.5, level + 1.0, at.getZ() + 0.5), v(at.getX() + 0.5 + gFerryDir.getOffsetZ() * 0.6, level - 3.5, at.getZ() + 0.5 + gFerryDir.getOffsetX() * 0.6));
        }
        if (t == 17760) {
            viewer.changeGameMode(GameMode.CREATIVE);
            SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            d.known.removeIf(k -> k.startsWith("star."));
            d.counters.remove("stars");
            com.windykindy49.dreamrift.plane.Nights.forced = -1;
        }
    }

    private static com.windykindy49.dreamrift.plane.Maze.Layout gMaze;
    private static com.windykindy49.dreamrift.plane.Maze.Seam gSeam;
    private static int gSeamOpen, gSeamShut;
    private static net.minecraft.util.math.Vec3d gSeamFrom, gSeamTo;

    /** The fifth stage, fifth part, third piece: another's memory, the last pier, the island beyond the Source. */
    private static void fifthH(MinecraftServer server, ServerWorld w) {
        ServerWorld plane = com.windykindy49.dreamrift.plane.Plane.world(server);
        Dreamer d = DreamerState.of(viewer);
        com.windykindy49.dreamrift.plane.FirstDream.Spot spot = t >= 15005 && t <= 16800 ? com.windykindy49.dreamrift.plane.FirstDream.spot() : null;
        // (each of the three lies at a height of its own)
        int level = t < 15900 ? gMaze == null ? com.windykindy49.dreamrift.plane.PlaneField.LEVEL : com.windykindy49.dreamrift.plane.PlaneField.level(gMaze.island)
            : spot == null ? com.windykindy49.dreamrift.plane.PlaneField.LEVEL : t < 16300 ? spot.pier().getY() : spot.island().getY();
        if (t == 15005) {
            if (SleepManager.isAsleep(viewer)) {
                SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            com.windykindy49.dreamrift.plane.Nights.forced = 0;
            viewer.changeGameMode(GameMode.SURVIVAL);
            viewer.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            w.setTimeOfDay(13000L);
            viewer.teleport(w, 30.5, Y, 40.5, 0.0F, 0.0F);
        }
        if (t == 15010) {
            SleepManager.fallAsleep(viewer, false);
        }
        if (t == 15020 && !com.windykindy49.dreamrift.plane.Plane.is(viewer.getWorld())) {
            com.windykindy49.dreamrift.plane.Plane.enter(viewer, d);
        }
        if (t == 15030) {
            viewer.changeGameMode(GameMode.CREATIVE);
            fly();
            viewer.getInventory().clear();
            gMaze = null;
            double least = Double.MAX_VALUE;
            for (int[] at : new int[][]{{3900, 0}, {-3900, 0}, {0, 3900}, {0, -3900}}) {
                for (com.windykindy49.dreamrift.plane.PlaneField.Island i : com.windykindy49.dreamrift.plane.PlaneField.islands(at[0] - 800, at[1] - 800, at[0] + 800, at[1] + 800)) {
                    com.windykindy49.dreamrift.plane.Maze.Layout m = com.windykindy49.dreamrift.plane.Maze.of(i);
                    // the fullest of them shows best
                    if (m != null && -m.cells + Math.hypot(i.x(), i.z()) * 0.0001 < least) {
                        least = -m.cells + Math.hypot(i.x(), i.z()) * 0.0001;
                        gMaze = m;
                    }
                }
            }
            com.windykindy49.dreamrift.plane.Maze.forced = 0;
            if (gMaze != null) {
                // from above: the whole of it
                lookAt(plane, v(gMaze.island.x() + 14.5, level + 30.0, gMaze.island.z() + 22.5), v(gMaze.island.x() + 0.5, level + 1.0, gMaze.island.z() + 0.5));
            }
        }
        if (gMaze != null && t >= 15030 && t <= 15800) {
            com.windykindy49.dreamrift.plane.Maze.Layout m = gMaze;
            int ix = m.island.x(), iz = m.island.z();
            if (t == 15190) {
                lookAt(plane, v(ix - 20.5, level + 13.0, iz - 24.5), v(ix + 0.5, level + 2.0, iz + 0.5));
            }
            if (t == 15250) {
                // from above: the whole of it
                lookAt(plane, v(ix + 10.5, level + 30.0, iz + 16.5), v(ix + 0.5, level + 1.0, iz + 0.5));
            }
            if (t == 15310) {
                // at the way in, from outside
                int[] e = m.entrances.get(0);
                net.minecraft.util.math.Vec3d in = m.middle(e[0], e[1]);
                lookAt(plane, in.add(e[2] * 7.0, 0.2, e[3] * 7.0), in.add(0.0, 1.6, 0.0));
            }
            if (t == 15430) {
                // in a passage: a seam that is undone at one turn and drawn tight at another, seen from the cell beside it
                gSeam = null;
                for (int j = 0; j < com.windykindy49.dreamrift.plane.Maze.N && gSeam == null; j++) {
                    for (int i = 0; i < com.windykindy49.dreamrift.plane.Maze.N - 1 && gSeam == null; i++) {
                        if (!m.has(i, j) || !m.has(i + 1, j) || com.windykindy49.dreamrift.plane.Maze.Layout.heart(i, j)) {
                            continue;
                        }
                        int wallX = m.ox + (i + 1) * com.windykindy49.dreamrift.plane.Maze.PITCH, z = m.oz + j * com.windykindy49.dreamrift.plane.Maze.PITCH + 1;
                        for (com.windykindy49.dreamrift.plane.Maze.Seam s : m.seams) {
                            if (s.x0() == wallX && s.z0() == z && s.open(0) && !s.open(1) && i >= 1 && m.has(i - 1, j) && m.open(i, j, -1, 0, 0) && m.open(i, j, -1, 0, 1)) {
                                gSeam = s;
                                gSeamFrom = v(wallX - 5.2, level + 1.0, z + 1.0);
                                gSeamTo = v(wallX + 0.5, level + 2.5, z + 1.0);
                            }
                        }
                    }
                }
                if (gSeam == null && !m.seams.isEmpty()) {
                    gSeam = m.seams.get(0);
                    boolean alongZ = gSeam.x0() == gSeam.x1();
                    gSeamFrom = alongZ ? v(gSeam.x0() - 1.7, level + 1.0, gSeam.z0() + 1.0) : v(gSeam.x0() + 1.0, level + 1.0, gSeam.z0() - 1.7);
                    gSeamTo = alongZ ? v(gSeam.x0() + 0.5, level + 2.5, gSeam.z0() + 1.0) : v(gSeam.x0() + 1.0, level + 2.5, gSeam.z0() + 0.5);
                    gSeamOpen = gSeam.open(0) ? 0 : gSeam.open(1) ? 1 : gSeam.open(2) ? 2 : 3;
                    gSeamShut = !gSeam.open(0) ? 0 : !gSeam.open(1) ? 1 : !gSeam.open(2) ? 2 : 3;
                } else {
                    gSeamOpen = 0;
                    gSeamShut = 1;
                }
                com.windykindy49.dreamrift.plane.Maze.forced = gSeamOpen;
                com.windykindy49.dreamrift.plane.Maze.settle(plane, m, gSeamOpen);
                viewer.getAbilities().flying = false;
                viewer.sendAbilitiesUpdate();
                lookAt(plane, gSeamFrom, gSeamTo);
            }
            if (t == 15550 && gSeam != null) {
                com.windykindy49.dreamrift.plane.Maze.forced = gSeamShut;
                com.windykindy49.dreamrift.plane.Maze.settle(plane, m, gSeamShut);
                lookAt(plane, gSeamFrom, gSeamTo);
            }
            if (t == 15670) {
                // the room in the middle, and the knot
                com.windykindy49.dreamrift.plane.Maze.forced = 0;
                lookAt(plane, v(ix + 3.3, level + 1.0, iz + 3.3), v(ix, level + 1.9, iz));
            }
            if (t == 15790) {
                fly();
                lookAt(plane, v(ix + 3.0, level + 3.6, iz - 3.0), v(ix, level + 1.6, iz));
            }
        }
        if (spot != null && t >= 15900) {
            BlockPos pier = spot.pier(), isle = spot.island();
            net.minecraft.util.math.Direction out = spot.out(), side = out.rotateYClockwise();
            double ox = out.getOffsetX(), oz = out.getOffsetZ(), sx = side.getOffsetX(), sz = side.getOffsetZ();
            if (t == 15910) {
                // the last pier, and the island across the void from it
                com.windykindy49.dreamrift.plane.Maze.forced = -1;
                fly();
                d.known.removeIf(k -> k.startsWith("story"));
                lookAt(plane, v(pier.getX() + 0.5 - ox * 9.0 + sx * 7.0, level + 6.5, pier.getZ() + 0.5 - oz * 9.0 + sz * 7.0), v(isle.getX() + 0.5, level + 3.0, isle.getZ() + 0.5));
            }
            if (t == 16060) {
                // the stand, close
                BlockPos stand = spot.stand();
                lookAt(plane, v(stand.getX() + 0.5 - ox * 2.2 - sx * 1.2, level + 1.0, stand.getZ() + 0.5 - oz * 2.2 - sz * 1.2), v(stand.getX() + 0.5, level + 1.8, stand.getZ() + 0.5));
            }
            if (t == 16180) {
                // all twelve read: the bridge is woven
                for (int n = 1; n <= 12; n++) {
                    d.known.add("story." + n);
                }
                com.windykindy49.dreamrift.plane.FirstDream.read(viewer, spot.stand());
                lookAt(plane, v(pier.getX() + 0.5 - ox * 3.0 - sx * 0.5, level + 2.2, pier.getZ() + 0.5 - oz * 3.0 - sz * 0.5), v(isle.getX() + 0.5, level + 2.5, isle.getZ() + 0.5));
            }
            if (t == 16300) {
                // on the island: the room without walls, the bed, the tree, and he who waits
                lookAt(plane, v(isle.getX() + 0.5 - ox * 6.5 + sx * 3.5, level + 2.6, isle.getZ() + 0.5 - oz * 6.5 + sz * 3.5), v(isle.getX() + 0.5 + ox * 2.0, level + 2.2, isle.getZ() + 0.5 + oz * 2.0));
            }
            if (t == 16420) {
                net.minecraft.util.math.Vec3d seat = spot.seat();
                viewer.getAbilities().flying = false;
                viewer.sendAbilitiesUpdate();
                lookAt(plane, v(seat.x - ox * 2.6 + sx * 1.0, level + 1.0, seat.z - oz * 2.6 + sz * 1.0), v(seat.x, level + 1.75, seat.z));
            }
            if (t == 16540) {
                // the first dream, set down
                BlockPos at = isle.offset(out, -2).offset(side, -1).up();
                plane.setBlockState(at, com.windykindy49.dreamrift.registry.ModBlocks.FIRST_DREAM.getDefaultState());
                lookAt(plane, v(at.getX() + 0.5 - ox * 1.9 + sx * 0.6, level + 0.6, at.getZ() + 0.5 - oz * 1.9 + sz * 0.6), v(at.getX() + 0.5, level + 1.5, at.getZ() + 0.5));
            }
            if (t == 16660) {
                plane.setBlockState(isle.offset(out, -2).offset(side, -1).up(), Blocks.AIR.getDefaultState());
                d.known.removeIf(k -> k.startsWith("entry."));
                for (String entry : com.windykindy49.dreamrift.core.Sonnik.ENTRIES) {
                    d.known.add("entry." + entry);
                }
                d.known.remove("entry.last_pier");
                d.known.remove("entry.first_island");
                com.windykindy49.dreamrift.core.Sonnik.open(viewer);
            }
            if (t == 16780) {
                viewer.closeHandledScreen();
                SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
                com.windykindy49.dreamrift.plane.Nights.forced = -1;
            }
        }
    }

    private static void fifthG(MinecraftServer server, ServerWorld w) {
        ServerWorld plane = com.windykindy49.dreamrift.plane.Plane.world(server);
        ServerWorld dreams = DreamWorld.world(server);
        int level = com.windykindy49.dreamrift.plane.PlaneField.LEVEL;
        Dreamer d = DreamerState.of(viewer);
        if (t == 13625) {
            if (SleepManager.isAsleep(viewer)) {
                SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            com.windykindy49.dreamrift.plane.Nights.forced = 0;
            com.windykindy49.dreamrift.core.Rules.set(com.windykindy49.dreamrift.core.Rules.Mode.NEIGHBOURLY);
        }
        if (t == 13630) {
            // a house to remember, lived in by the viewer and by one who will have gone
            gHouse = new BlockPos(60, Y, 40);
            gHouseBuild(w, gHouse);
            viewer.changeGameMode(GameMode.SURVIVAL);
            viewer.teleport(w, gHouse.getX() + 0.5, Y, gHouse.getZ() + 0.5, 0.0F, 0.0F);
        }
        if (t == 13636) {
            viewer.setOnGround(true);
            d.places.clear();
            for (int i = 0; i < 40; i++) {
                com.windykindy49.dreamrift.core.Visits.mark(viewer, d, w.getTimeOfDay() / 24000L);
            }
            long key = com.windykindy49.dreamrift.core.Visits.cell(w.getRegistryKey().getValue().toString(), gHouse.getX() >> 4, gHouse.getZ() >> 4);
            com.windykindy49.dreamrift.core.Visits.Place place = d.places.get(key);
            DreamerState.of(server).ruins = new net.minecraft.nbt.NbtCompound();
            ServerPlayerEntity left = DevSelfTest.fakePlayer(server, "Morwen");
            Dreamer dl = DreamerState.of(left);
            dl.places.clear();
            dl.memory = new net.minecraft.nbt.NbtCompound();
            if (place != null && place.snapshot != null) {
                dl.places.put(key, com.windykindy49.dreamrift.core.Visits.Place.read(place.write()));
                d.places.clear();
                d.memory.remove("forgotten");
                com.windykindy49.dreamrift.plane.Ruins.forget(d, key, place.snapshot);
            }
            net.minecraft.nbt.NbtList kills = new net.minecraft.nbt.NbtList();
            kills.add(net.minecraft.nbt.NbtString.of("minecraft:zombie"));
            kills.add(net.minecraft.nbt.NbtString.of("minecraft:creeper"));
            kills.add(net.minecraft.nbt.NbtString.of("minecraft:enderman"));
            dl.memory.put("kills", kills);
            dl.memory.putString("name", "Morwen");
            left.networkHandler.onDisconnected(net.minecraft.text.Text.literal("gone"));
            dl.memory.putLong("last_seen", System.currentTimeMillis() - 40L * com.windykindy49.dreamrift.plane.Ruins.DAY_MS);
            com.windykindy49.dreamrift.plane.Ruins.lookAgain();
            viewer.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            w.setTimeOfDay(13000L);
            viewer.teleport(w, 30.5, Y, 40.5, 0.0F, 0.0F);
            SleepManager.fallAsleep(viewer, false);
        }
        if (t == 13646 && !com.windykindy49.dreamrift.plane.Plane.is(viewer.getWorld())) {
            com.windykindy49.dreamrift.plane.Plane.enter(viewer, d);
        }
        if (t == 13650) {
            viewer.changeGameMode(GameMode.CREATIVE);
            fly();
            viewer.getInventory().clear();
            gRuins.clear();
            for (com.windykindy49.dreamrift.plane.PlaneField.Island i : com.windykindy49.dreamrift.plane.PlaneField.islands(-1500, -1500, 1500, 1500)) {
                if (com.windykindy49.dreamrift.plane.Ruins.roomy(i)) {
                    gRuins.add(i);
                }
            }
            gRuins.sort(java.util.Comparator.comparingDouble(i -> (double)i.x() * i.x() + (double)i.z() * i.z()));
            if (!gRuins.isEmpty()) {
                // the dream of the one who has gone
                com.windykindy49.dreamrift.plane.PlaneField.Island i = gRuins.get(0);
                lookAt(plane, v(i.x() + 9.5, level + 9.0, i.z() + 13.5), v(i.x() + 0.5, level + 2.0, i.z() + 0.5));
            }
        }
        if (t == 13775 && !gRuins.isEmpty()) {
            // down in it: the sign at the way in, the frozen shadows
            com.windykindy49.dreamrift.plane.PlaneField.Island i = gRuins.get(0);
            BlockPos sign = null;
            for (BlockPos pos : BlockPos.iterate(i.x() - 7, level + 1, i.z() - 7, i.x() + 7, level + 1, i.z() + 7)) {
                if (plane.getBlockState(pos).isOf(Blocks.CHERRY_SIGN)) {
                    sign = pos.toImmutable();
                }
            }
            BlockPos bank = com.windykindy49.dreamrift.plane.PlaneField.nearestStream(i.x(), i.z(), 60);
            if (sign != null && bank != null) {
                double dx = bank.getX() - sign.getX(), dz = bank.getZ() - sign.getZ(), far = Math.max(1.0, Math.sqrt(dx * dx + dz * dz));
                lookAt(plane, v(sign.getX() + 0.5 + dx / far * 3.2, level + 1.0, sign.getZ() + 0.5 + dz / far * 3.2), v(sign.getX() + 0.5, level + 1.9, sign.getZ() + 0.5));
            } else {
                lookAt(plane, v(i.x() + 5.5, level + 4.0, i.z() + 7.5), v(i.x() + 0.5, level + 2.0, i.z() + 0.5));
            }
        }
        if (t == 13900 && gRuins.size() > 1) {
            // one's own forgotten place, on the next island, and a note in it
            com.windykindy49.dreamrift.plane.PlaneField.Island i = gRuins.get(1);
            lookAt(plane, v(i.x() - 9.5, level + 8.0, i.z() + 12.5), v(i.x() + 0.5, level + 2.0, i.z() + 0.5));
        }
        if (t == 14020 && gRuins.size() > 1) {
            com.windykindy49.dreamrift.plane.PlaneField.Island i = gRuins.get(1);
            BlockPos floor = new BlockPos(i.x(), level, i.z());
            plane.getEntitiesByClass(com.windykindy49.dreamrift.entity.WanderingNightmareEntity.class, new net.minecraft.util.math.Box(floor).expand(14.0), e -> true).forEach(e -> e.refreshPositionAndAngles(i.x() - 1.5, level + 1.0, i.z() - 1.5, 140.0F, 0.0F));
            plane.getEntitiesByClass(com.windykindy49.dreamrift.entity.WanderingNightmareEntity.class, new net.minecraft.util.math.Box(floor).expand(14.0), e -> true).forEach(e -> e.setAiDisabled(true));
            lookAt(plane, v(i.x() + 0.5, level + 1.0, i.z() + 2.3), v(i.x() + 0.5, level + 1.05, i.z() + 0.5));
            com.windykindy49.dreamrift.plane.Ruins.note(viewer, floor, "It was quiet here. I left you a lantern.");
        }
        if (t == 14140) {
            com.windykindy49.dreamrift.plane.PlaneField.Island riddle = null;
            for (com.windykindy49.dreamrift.plane.PlaneField.Island i : com.windykindy49.dreamrift.plane.PlaneField.islands(-2000, -2000, 2000, 2000)) {
                if (com.windykindy49.dreamrift.plane.Riddles.stands(i) && (riddle == null || (double)i.x() * i.x() + (double)i.z() * i.z() < (double)riddle.x() * riddle.x() + (double)riddle.z() * riddle.z())) {
                    riddle = i;
                }
            }
            if (riddle != null) {
                Dreamrift.LOG.info("GALLERY riddle " + riddle + " alone " + com.windykindy49.dreamrift.plane.PlaneField.alone(riddle, 1) + " near "
                    + com.windykindy49.dreamrift.plane.PlaneField.islands(riddle.x() - 24, riddle.z() - 24, riddle.x() + 24, riddle.z() + 24));
                lookAt(plane, v(riddle.x() + 5.5, level + 4.5, riddle.z() + 7.5), v(riddle.x() + 0.5, level + 1.6, riddle.z() + 0.5));
            }
        }
        if (t == 14260) {
            // the garden: back into one's own dream
            SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
        }
        if (t == 14270) {
            viewer.changeGameMode(GameMode.SURVIVAL);
            viewer.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            d.badDream = false;
            d.memory.remove("garden");
            w.setTimeOfDay(13000L);
            viewer.teleport(w, 30.5, Y, 40.5, 0.0F, 0.0F);
            SleepManager.fallAsleep(viewer, false);
        }
        if (t == 14285) {
            viewer.changeGameMode(GameMode.CREATIVE);
            fly();
            BlockPos o = DreamWorld.origin(d.plot);
            java.util.List<BlockPos> beds = new java.util.ArrayList<>();
            for (int r = 2; r <= 9 && beds.size() < 8; r++) {
                for (BlockPos pos : BlockPos.iterate(o.add(-r, -1, -r), o.add(r, 2, r))) {
                    boolean ring = Math.max(Math.abs(pos.getX() - o.getX()), Math.abs(pos.getZ() - o.getZ())) == r;
                    boolean free = ring && dreams.getBlockState(pos).isAir() && !dreams.getBlockState(pos.down()).getCollisionShape(dreams, pos.down()).isEmpty()
                        && !dreams.getBlockState(pos.down()).isOf(ModBlocks.GARDEN_BED);
                    for (int h = 1; h <= 8 && free; h++) {
                        free = dreams.getBlockState(pos.up(h)).isAir();
                    }
                    for (BlockPos other : beds) {
                        free &= other.getManhattanDistance(pos) >= 2;
                    }
                    if (free && beds.size() < 8) {
                        beds.add(pos.toImmutable());
                    }
                }
            }
            for (int n = 0; n < beds.size(); n++) {
                BlockPos bed = beds.get(n);
                dreams.setBlockState(bed, ModBlocks.GARDEN_BED.getDefaultState());
                ModBlocks.GARDEN_BED.onPlaced(dreams, bed, dreams.getBlockState(bed), viewer, new ItemStack(ModItems.GARDEN_BED));
                if (n % 3 == 0) {
                    dreams.setBlockState(bed.up(), ModBlocks.SLEEP_SAPLING.getDefaultState());
                } else if (n % 3 == 1) {
                    dreams.setBlockState(bed.up(), ModBlocks.SLEEP_GRASS.getDefaultState());
                }
            }
            if (beds.size() > 0) {
                com.windykindy49.dreamrift.core.Garden.grow(dreams, beds.get(0).up());
            }
            lookAt(dreams, v(o.getX() + 9.5, o.getY() + 6.0, o.getZ() + 10.5), v(o.getX() + 0.5, o.getY() + 1.5, o.getZ() + 0.5));
        }
        if (t == 14410) {
            // the next night: the garden stands again, grown
            SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
        }
        if (t == 14420) {
            viewer.changeGameMode(GameMode.SURVIVAL);
            viewer.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            d.badDream = false;
            viewer.teleport(w, 30.5, Y, 40.5, 0.0F, 0.0F);
            SleepManager.fallAsleep(viewer, false);
        }
        if (t == 14435) {
            viewer.changeGameMode(GameMode.CREATIVE);
            fly();
            BlockPos o = DreamWorld.origin(d.plot);
            for (int n = 0; n < 6; n++) {
                com.windykindy49.dreamrift.core.Garden.grow(viewer, d, viewer.getRandom(), 1, 1);
            }
            lookAt(dreams, v(o.getX() - 8.5, o.getY() + 7.0, o.getZ() + 11.5), v(o.getX() + 0.5, o.getY() + 2.0, o.getZ() + 0.5));
        }
        if (t == 14560) {
            d.known.removeIf(k -> k.startsWith("entry."));
            for (String entry : com.windykindy49.dreamrift.core.Sonnik.ENTRIES) {
                d.known.add("entry." + entry);
                if (entry.equals("forgotten_dreams")) {
                    break;
                }
            }
            d.counters.put("ruins_found", 2);
            com.windykindy49.dreamrift.core.Sonnik.open(viewer);
        }
        if (t == 14700) {
            viewer.closeHandledScreen();
            d.known.add("entry.riddles");
            com.windykindy49.dreamrift.core.Sonnik.open(viewer);
        }
        if (t == 14840) {
            viewer.closeHandledScreen();
            SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            for (BlockPos pos : BlockPos.iterate(gHouse.add(-3, 0, -3), gHouse.add(3, 4, 3))) {
                w.setBlockState(pos, Blocks.AIR.getDefaultState());
            }
            com.windykindy49.dreamrift.plane.Nights.forced = -1;
        }
    }

    private static com.windykindy49.dreamrift.plane.PlaneField.Island gLight;
    private static com.windykindy49.dreamrift.plane.PlaneField.Backwater gPool;
    private static BlockPos[] gWay;

    /** The fifth stage, fifth part, first half: the places of the plane and its nights. */
    private static void fifthF(MinecraftServer server, ServerWorld w) {
        ServerWorld plane = com.windykindy49.dreamrift.plane.Plane.world(server);
        int level = com.windykindy49.dreamrift.plane.PlaneField.LEVEL;
        Dreamer d = DreamerState.of(viewer);
        if (t == 12095) {
            if (SleepManager.isAsleep(viewer)) {
                SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            com.windykindy49.dreamrift.plane.Nights.forced = 0;
            com.windykindy49.dreamrift.plane.Fair.forced = 0;
        }
        if (t == 12100) {
            viewer.changeGameMode(GameMode.SURVIVAL);
            viewer.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            d.awakened = true;
            w.setTimeOfDay(13000L);
            viewer.teleport(w, 30.5, Y, 40.5, 0.0F, 0.0F);
            SleepManager.fallAsleep(viewer, false);
        }
        if (t == 12108 && !com.windykindy49.dreamrift.plane.Plane.is(viewer.getWorld())) {
            com.windykindy49.dreamrift.plane.Plane.enter(viewer, d);
        }
        if (t == 12112) {
            viewer.changeGameMode(GameMode.CREATIVE);
            fly();
            viewer.getInventory().clear();
            viewer.getInventory().selectedSlot = 8;
            viewer.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.UpdateSelectedSlotS2CPacket(8));
            gLight = gPlace(com.windykindy49.dreamrift.plane.PlaneField.LIGHTHOUSE, 2600);
            if (gLight != null) {
                lookAt(plane, v(gLight.x() + 9.5, level + 6.0, gLight.z() + 13.5), v(gLight.x() + 0.5, level + 5.5, gLight.z() + 0.5));
            }
        }
        if (t == 12235 && gLight != null) {
            com.windykindy49.dreamrift.plane.PlanePlaces.light(viewer, new BlockPos(gLight.x(), level + 1, gLight.z() + 1));
            lookAt(plane, v(gLight.x() + 16.5, level + 5.0, gLight.z() + 24.5), v(gLight.x() + 0.5, level + 12.0, gLight.z() + 0.5));
        }
        if (t == 12360) {
            com.windykindy49.dreamrift.plane.PlaneField.Island room = gPlace(com.windykindy49.dreamrift.plane.PlaneField.READING, 2600);
            if (room != null) {
                lookAt(plane, v(room.x() + 6.5, level + 5.5, room.z() + 10.5), v(room.x() + 0.5, level + 1.5, room.z() + 0.5));
            }
        }
        if (t == 12485) {
            com.windykindy49.dreamrift.plane.PlaneField.Island lake = gPlace(com.windykindy49.dreamrift.plane.PlaneField.LAKE, 1600);
            if (lake != null) {
                lookAt(plane, v(lake.x() + 5.5, level + 5.0, lake.z() + 9.5), v(lake.x() + 0.5, level + 0.5, lake.z() + 0.5));
            }
        }
        if (t == 12610) {
            com.windykindy49.dreamrift.plane.PlaneField.Island shoal = gPlace(com.windykindy49.dreamrift.plane.PlaneField.SHOAL, 1000);
            if (shoal != null) {
                DreamerState.of(server).lostDreams = 12;
                lookAt(plane, v(shoal.x() + 6.5, level + 5.0, shoal.z() + 10.5), v(shoal.x() + 0.5, level + 1.0, shoal.z() + 0.5));
            }
        }
        if (t == 12735) {
            gPool = null;
            double least = Double.MAX_VALUE;
            for (com.windykindy49.dreamrift.plane.PlaneField.Backwater b : com.windykindy49.dreamrift.plane.PlaneField.backwaters(-1500, -1500, 1500, 1500)) {
                double far = (double)b.x() * b.x() + (double)b.z() * b.z();
                if (far < least) {
                    least = far;
                    gPool = b;
                }
            }
            if (gPool != null) {
                lookAt(plane, v(gPool.x() + 9.5, level + 9.0, gPool.z() + 16.5), v(gPool.x() + 0.5, level + 1.0, gPool.z() + 0.5));
            }
        }
        if (t == 12745 && gPool != null) {
            // the Sandman is brought, whatever night it is
            BlockPos stall = new BlockPos(gPool.x() + 2, level + 1, gPool.z());
            if (plane.getEntitiesByClass(com.windykindy49.dreamrift.entity.SandmanEntity.class, new net.minecraft.util.math.Box(stall).expand(14.0), s -> true).isEmpty()) {
                com.windykindy49.dreamrift.entity.SandmanEntity sandman = ModEntities.SANDMAN.create(plane);
                sandman.refreshPositionAndAngles(stall.getX() + 0.5, stall.getY(), stall.getZ() + 0.5, 0.0F, 0.0F);
                sandman.keepStall(stall);
                plane.spawnEntity(sandman);
            }
        }
        if (t == 12860 && gPool != null) {
            com.windykindy49.dreamrift.plane.Nights.forced = com.windykindy49.dreamrift.plane.Nights.STARFALL;
            lookAt(plane, v(gPool.x() + 0.5, level + 1.0, gPool.z() + 0.5), v(gPool.x() - 20.5, level + 12.0, gPool.z() - 12.5));
        }
        if (t == 12985 && gPool != null) {
            com.windykindy49.dreamrift.plane.Nights.forced = com.windykindy49.dreamrift.plane.Nights.MIGRATION;
            BlockPos[] way = null;
            for (int r = 0; r <= 6 && way == null; r++) {
                for (int rx = -r; rx <= r && way == null; rx++) {
                    for (int rz = -r; rz <= r && way == null; rz++) {
                        long key = com.windykindy49.dreamrift.plane.PlaneLife.region(rx * 192 + 96, rz * 192 + 96);
                        way = com.windykindy49.dreamrift.plane.PlaneLife.route(key);
                        if (way == null) {
                            way = com.windykindy49.dreamrift.plane.PlaneLife.migrantRoute(key);
                        }
                    }
                }
            }
            if (way != null) {
                double dx = way[1].getX() - way[0].getX(), dz = way[1].getZ() - way[0].getZ(), far = Math.max(1.0, Math.sqrt(dx * dx + dz * dz));
                // from the bank, a little aside, looking along its way at the whale that lies at the bank
                gWay = way;
                lookAt(plane, v(way[0].getX() + 0.5 + dx / far * 4.0 - dz / far * 12.0, level + 9.0, way[0].getZ() + 0.5 + dz / far * 4.0 + dx / far * 12.0),
                    v(way[0].getX() + 0.5 + dx / far * 14.0, level + 3.0, way[0].getZ() + 0.5 + dz / far * 14.0));
            }
        }
        if (t == 13048 && gWay != null) {
            // the far whales of the migration: low in the sky, north of east
            double az = Math.toRadians(40.0 + (plane.getTime() + 40) * 0.012 + 39.0);
            lookAt(plane, v(gWay[0].getX() + 0.5, level + 3.0, gWay[0].getZ() + 0.5), v(gWay[0].getX() + 0.5 + 20.0 * Math.sin(az), level + 4.62 + 7.5, gWay[0].getZ() + 0.5 + 20.0 * Math.cos(az)));
        }
        if (t == 13110 && gPool != null) {
            com.windykindy49.dreamrift.plane.Nights.forced = com.windykindy49.dreamrift.plane.Nights.FULL_MOON;
            lookAt(plane, v(gPool.x() + 0.5, level + 1.0, gPool.z() + 0.5), v(gPool.x() + 20.5, level + 14.5, gPool.z() + 0.5));
        }
        if (t == 13235 && gPool != null) {
            com.windykindy49.dreamrift.plane.Nights.forced = com.windykindy49.dreamrift.plane.Nights.NEW_MOON;
            com.windykindy49.dreamrift.plane.Fair.forced = 7;
        }
        if (t == 13360) {
            com.windykindy49.dreamrift.plane.Nights.forced = 0;
            BlockPos fair = com.windykindy49.dreamrift.plane.Fair.centre();
            if (fair != null) {
                lookAt(plane, v(fair.getX() + 11.5, level + 10.0, fair.getZ() + 18.5), v(fair.getX() + 0.5, level + 1.0, fair.getZ() + 0.5));
            }
        }
        if (t == 13485) {
            d.known.removeIf(k -> k.startsWith("entry."));
            for (String entry : com.windykindy49.dreamrift.core.Sonnik.ENTRIES) {
                d.known.add("entry." + entry);
                if (entry.equals("lighthouse")) {
                    break;
                }
            }
            com.windykindy49.dreamrift.core.Sonnik.open(viewer);
        }
        if (t == 13610) {
            viewer.closeHandledScreen();
            com.windykindy49.dreamrift.plane.Fair.forced = -1;
            com.windykindy49.dreamrift.plane.Nights.forced = -1;
        }
    }

    private static void fifthE(MinecraftServer server, ServerWorld w) {
        BlockPos at = new BlockPos(34, Y, 36);
        if (t == 11705) {
            w.setTimeOfDay(13000L);
            viewer.changeGameMode(GameMode.CREATIVE);
            viewer.getInventory().clear();
            w.setBlockState(at, ModBlocks.ONIRIC_FORGE.getDefaultState().with(com.windykindy49.dreamrift.forge.ForgeBlock.FACING, Direction.SOUTH));
            w.setBlockState(at.east(2), ModBlocks.ONIRIC_FORGE.getDefaultState().with(com.windykindy49.dreamrift.forge.ForgeBlock.FACING, Direction.SOUTH));
            if (w.getBlockEntity(at) instanceof com.windykindy49.dreamrift.forge.ForgeBlock.Entity forge) {
                ModBlocks.ONIRIC_FORGE.onPlaced(w, at, w.getBlockState(at), viewer, new ItemStack(ModItems.ONIRIC_FORGE));
                ItemStack helmet = new ItemStack(net.minecraft.item.Items.IRON_HELMET);
                com.windykindy49.dreamrift.forge.Forge.open(helmet, 2);
                forge.setStack(com.windykindy49.dreamrift.forge.ForgeBlock.THING, helmet);
                forge.setStack(com.windykindy49.dreamrift.forge.ForgeBlock.CRYSTAL, new ItemStack(ModItems.MATURE_ONIRITE));
                forge.setStack(com.windykindy49.dreamrift.forge.ForgeBlock.FIRST, new ItemStack(ModItems.MOON_WATER));
            }
            Item[] bar = {ModItems.SMALL_NOTCH, ModItems.MOON_NOTCH, ModItems.WEAVER_NOTCH, ModItems.MATURE_ONIRITE, ModItems.REINFORCED_ONIRITE, ModItems.ONIRIC_FORGE};
            for (int i = 0; i < bar.length; i++) {
                viewer.getInventory().setStack(i, new ItemStack(bar[i]));
            }
            viewer.getInventory().selectedSlot = 8;
            viewer.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.UpdateSelectedSlotS2CPacket(8));
            fly();
            lookAt(w, v(at.getX() + 1.5, Y + 0.6, at.getZ() + 3.6), v(at.getX() + 1.5, Y + 0.6, at.getZ() + 0.5));
        }
        if (t == 11830 && w.getBlockEntity(at) instanceof com.windykindy49.dreamrift.forge.ForgeBlock.Entity forge) {
            viewer.openHandledScreen(forge);
        }
        if (t == 11955) {
            viewer.closeHandledScreen();
            // a long page of the book: read leaf by leaf
            Dreamer d = DreamerState.of(viewer);
            d.known.removeIf(k -> k.startsWith("entry."));
            for (String entry : com.windykindy49.dreamrift.core.Sonnik.ENTRIES) {
                d.known.add("entry." + entry);
                if (entry.equals("rapids")) {
                    break;
                }
            }
            d.counters.put("rapids_best", 583);
            d.counters.put("rapids_runs", 4);
            com.windykindy49.dreamrift.core.Sonnik.open(viewer);
        }
    }

    private static BlockPos gEdge, gTwin;
    private static com.windykindy49.dreamrift.plane.Hidden.Trail gTrail;
    private static com.windykindy49.dreamrift.plane.Rapids.Course gCourse;
    private static net.minecraft.nbt.NbtCompound gScene;

    private static net.minecraft.util.math.Vec3d v(double x, double y, double z) {
        return new net.minecraft.util.math.Vec3d(x, y, z);
    }

    /** The fifth stage, fourth part: the workbench and the things for the plane, a hidden way, the rapids, the twin chest, a fastened place, a globe. */
    private static void fifthD(MinecraftServer server, ServerWorld w) {
        ServerWorld plane = com.windykindy49.dreamrift.plane.Plane.world(server), dreams = DreamWorld.world(server);
        int level = com.windykindy49.dreamrift.plane.PlaneField.LEVEL;
        Dreamer d = DreamerState.of(viewer);
        if (t == 10400 && !SleepManager.isAsleep(viewer)) {
            // when only these scenes are staged: the one who looks has to be asleep and on the plane first
            viewer.changeGameMode(GameMode.SURVIVAL);
            viewer.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            d.awakened = true;
            viewer.teleport(w, 30.5, Y, 40.5, 0.0F, 0.0F);
            SleepManager.fallAsleep(viewer, false);
        }
        if (t == 10408 && !com.windykindy49.dreamrift.plane.Plane.is(viewer.getWorld())) {
            com.windykindy49.dreamrift.plane.Plane.enter(viewer, d);
        }
        if (t == 10412) {
            viewer.changeGameMode(GameMode.CREATIVE);
            fly();
            viewer.getInventory().clear();
            Item[] bar = {ModItems.DREAMSTONE_PICKAXE, ModItems.DREAMER_CHALK, ModItems.INTERPRETER_MONOCLE, ModItems.MOON_LANTERN, ModItems.MOON_SPOOL, ModItems.CLOUD_BOOTS, ModItems.RAFT, ModItems.DREAMER_ROD};
            for (int i = 0; i < bar.length; i++) {
                viewer.getInventory().setStack(i, new ItemStack(bar[i]));
            }
            viewer.getInventory().selectedSlot = 8;
            viewer.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.UpdateSelectedSlotS2CPacket(8));
            // an edge of a stream at the middle of the plane, with the void to the east of it
            gEdge = null;
            for (int x = 0; x < 60 && gEdge == null; x++) {
                for (int z = -20; z <= 20 && gEdge == null; z++) {
                    BlockPos c = new BlockPos(x, level, z);
                    boolean open = plane.getBlockState(c).isOf(ModBlocks.DREAM_GLAZE) && plane.getBlockState(c.west()).isOf(ModBlocks.DREAM_GLAZE) && plane.getBlockState(c.up()).isAir();
                    for (int k = 1; k <= 12 && open; k++) {
                        open = plane.getBlockState(c.east(k)).isAir() && plane.getBlockState(c.east(k).down()).isAir() && plane.getBlockState(c.east(k).up()).isAir();
                    }
                    if (open) {
                        gEdge = c;
                    }
                }
            }
            Dreamrift.LOG.info("GALLERY things for the plane: edge " + gEdge);
            if (gEdge != null) {
                // the stream cells near the edge, nearest first: the things are set out on them
                java.util.List<BlockPos> cells = new java.util.ArrayList<>();
                for (BlockPos c : BlockPos.iterate(gEdge.add(-6, 0, -5), gEdge.add(-1, 0, 5))) {
                    if (plane.getBlockState(c).isOf(ModBlocks.DREAM_GLAZE) && plane.getBlockState(c.up()).isAir()) {
                        cells.add(c.toImmutable());
                    }
                }
                cells.sort(java.util.Comparator.comparingDouble(c -> c.getSquaredDistance(gEdge.west(3))));
                Dreamrift.LOG.info("GALLERY things for the plane: cells " + cells.size());
                if (cells.size() >= 12) {
                    plane.setBlockState(cells.get(0).up(), ModBlocks.DREAMER_WORKBENCH.getDefaultState().with(com.windykindy49.dreamrift.station.StationBlock.FACING, Direction.EAST)
                        .with(com.windykindy49.dreamrift.station.StationBlock.WORKING, true));
                    plane.setBlockState(cells.get(5).up(), ModBlocks.WAYPOST.getDefaultState());
                    com.windykindy49.dreamrift.entity.ChalkMarkEntity mark = new com.windykindy49.dreamrift.entity.ChalkMarkEntity(ModEntities.CHALK_MARK, plane);
                    mark.setOwner(viewer.getUuid());
                    mark.refreshPositionAndAngles(gEdge.getX() + 0.5, level + 1.02, gEdge.getZ() + 0.5, -90.0F, 0.0F);
                    plane.spawnEntity(mark);
                    com.windykindy49.dreamrift.entity.RaftEntity raft = new com.windykindy49.dreamrift.entity.RaftEntity(ModEntities.RAFT, plane);
                    BlockPos on = cells.get(11);
                    raft.refreshPositionAndAngles(on.getX() + 0.5, level + 1.0, on.getZ() + 0.5, 40.0F, 0.0F);
                    plane.spawnEntity(raft);
                }
                for (int k = 1; k <= 12; k++) {
                    plane.setBlockState(gEdge.east(k), ModBlocks.MOON_BRIDGE.getDefaultState());
                }
                lookAt(plane, v(gEdge.getX() + 2.5, level + 2.4, gEdge.getZ() + 5.5), v(gEdge.getX() - 2.5, level + 1.0, gEdge.getZ() + 0.5));
            }
        }
        if (t == 10540 && gEdge != null) {
            // the bridge, from its far end
            lookAt(plane, v(gEdge.getX() + 14.5, level + 2.0, gEdge.getZ() + 1.8), v(gEdge.getX() - 1.5, level + 1.2, gEdge.getZ() + 0.5));
        }
        if (t == 10660) {
            // a hidden way: first as it is, then in the light of the lantern
            gTrail = null;
            double nearest = Double.MAX_VALUE;
            for (com.windykindy49.dreamrift.plane.PlaneField.Island island : com.windykindy49.dreamrift.plane.PlaneField.islands(-1200, -1200, 1200, 1200)) {
                com.windykindy49.dreamrift.plane.Hidden.Trail trail = com.windykindy49.dreamrift.plane.Hidden.trail(island);
                double far = (double)island.x() * island.x() + (double)island.z() * island.z();
                if (trail != null && far < nearest) {
                    nearest = far;
                    gTrail = trail;
                }
            }
            Dreamrift.LOG.info("GALLERY hidden way: " + (gTrail == null ? null : gTrail.foot() + " to " + gTrail.cache()));
            if (gTrail != null) {
                BlockPos a = gTrail.foot(), b = gTrail.cache();
                double mx = (a.getX() + b.getX()) * 0.5 + 0.5, mz = (a.getZ() + b.getZ()) * 0.5 + 0.5, dx = b.getX() - a.getX(), dz = b.getZ() - a.getZ(), len = Math.sqrt(dx * dx + dz * dz);
                lookAt(plane, v(mx - dz / len * 11.0, level + 6.0, mz + dx / len * 11.0), v(mx, level + 0.5, mz));
            }
        }
        if (t == 10790 && gTrail != null) {
            for (BlockPos p : gTrail.thread()) {
                plane.setBlockState(p, plane.getBlockState(p).with(com.windykindy49.dreamrift.block.PlaneThings.REVEALED, true), 3);
            }
            plane.setBlockState(gTrail.cache(), plane.getBlockState(gTrail.cache()).with(com.windykindy49.dreamrift.block.PlaneThings.REVEALED, true), 3);
        }
        if (t == 10920) {
            // the rapids: the head gate and the stones below it
            gCourse = null;
            double nearest = Double.MAX_VALUE;
            for (int rz = -6; rz <= 6; rz++) {
                for (int rx = -6; rx <= 6; rx++) {
                    com.windykindy49.dreamrift.plane.Rapids.Course c = com.windykindy49.dreamrift.plane.Rapids.course(rx, rz);
                    if (c != null && c.xs[0] * c.xs[0] + c.zs[0] * c.zs[0] < nearest) {
                        nearest = c.xs[0] * c.xs[0] + c.zs[0] * c.zs[0];
                        gCourse = c;
                    }
                }
            }
            Dreamrift.LOG.info("GALLERY rapids: " + (gCourse == null ? null : gCourse.length() + " blocks from " + gCourse.at(0)));
            if (gCourse != null) {
                net.minecraft.util.math.Vec3d a = gCourse.at(0), b = gCourse.at(40), back = a.subtract(b).normalize();
                lookAt(plane, a.add(back.multiply(7.0)).add(0.0, 7.0, 0.0), b);
            }
        }
        if (t == 11040 && gCourse != null) {
            // someone on a raft among the stones
            if (gStranger == null) {
                gStranger = DevSelfTest.fakePlayer(server, "Stranger");
                DreamerState.of(gStranger).awakened = true;
            }
            if (!SleepManager.isAsleep(gStranger)) {
                gStranger.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
                gStranger.teleport(w, 33.5, Y, 46.5, 0.0F, 0.0F);
                SleepManager.fallAsleep(gStranger, false);
            }
        }
        if (t == 11050 && gCourse != null && gStranger != null) {
            if (!com.windykindy49.dreamrift.plane.Plane.is(gStranger.getWorld())) {
                com.windykindy49.dreamrift.plane.Plane.enter(gStranger, DreamerState.of(gStranger));
            }
            int i = 26;
            net.minecraft.util.math.Vec3d at = gCourse.at(i), on = gCourse.at(i + 6), back = at.subtract(on).normalize();
            com.windykindy49.dreamrift.entity.RaftEntity raft = new com.windykindy49.dreamrift.entity.RaftEntity(ModEntities.RAFT, plane);
            float yaw = (float)(Math.atan2(on.z - at.z, on.x - at.x) * 180.0 / Math.PI) - 90.0F;
            raft.refreshPositionAndAngles(at.x, at.y, at.z, yaw, 0.0F);
            plane.spawnEntity(raft);
            gStranger.teleport(plane, at.x, at.y, at.z, yaw, 0.0F);
            gStranger.startRiding(raft, true);
            lookAt(plane, at.add(back.multiply(5.5)).add(-back.z * 2.5, 2.6, back.x * 2.5), on.add(0.0, 0.3, 0.0));
        }
        if (t == 11170 && gCourse != null) {
            // the foot gate and the chest
            int f = gCourse.finishIndex();
            net.minecraft.util.math.Vec3d a = gCourse.at(f), up = gCourse.at(f - 12), back = up.subtract(a).normalize();
            net.minecraft.util.math.Vec3d chest = net.minecraft.util.math.Vec3d.ofCenter(gCourse.chest);
            lookAt(plane, a.add(back.multiply(8.0)).add(0.0, 4.0, 0.0), a.add(chest).multiply(0.5));
            if (gStranger != null) {
                gStranger.stopRiding();
                SleepManager.wake(gStranger, SleepManager.Wake.SELF, 0.0F, null);
            }
        }
        if (t == 11285) {
            // back in the waking world: a twin chest is set down, and the place lived in is fastened
            SleepManager.wake(viewer, SleepManager.Wake.SELF, 0.0F, null);
            viewer.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
        }
        if (t == 11290) {
            viewer.changeGameMode(GameMode.SURVIVAL);
            viewer.teleport(w, 30.5, Y, 40.5, 0.0F, 0.0F);
            gTwin = new BlockPos(28, Y, 38);
            w.setBlockState(gTwin, ModBlocks.TWIN_CHEST.getDefaultState());
            if (w.getBlockEntity(gTwin) instanceof com.windykindy49.dreamrift.block.OniriteBlocks.TwinEntity be) {
                be.owner = viewer.getUuid();
                com.windykindy49.dreamrift.core.Onirite.twinPlaced(viewer, gTwin);
            }
            viewer.setOnGround(true);
            for (int i = 0; i < 30; i++) {
                com.windykindy49.dreamrift.core.Visits.mark(viewer, d, 0L);
            }
            d.places.values().forEach(place -> place.pinned = true);
        }
        if (t == 11295) {
            Dreamrift.LOG.info("GALLERY onirite: asleep " + SleepManager.fallAsleep(viewer, false) + ", twin in the dream " + d.memory.contains("twin_dream") + ", isles " + d.isles.size());
        }
        if (t == 11305) {
            viewer.changeGameMode(GameMode.CREATIVE);
            fly();
            BlockPos o = DreamWorld.origin(d.plot);
            gScene = com.windykindy49.dreamrift.core.Onirite.capture(dreams, o);
            if (d.memory.contains("twin_dream")) {
                BlockPos twin = BlockPos.fromLong(d.memory.getLong("twin_dream"));
                net.minecraft.util.math.Vec3d c = net.minecraft.util.math.Vec3d.ofCenter(twin), away = c.subtract(net.minecraft.util.math.Vec3d.ofCenter(o)).normalize();
                lookAt(dreams, c.add(away.x * 3.5 + away.z * 1.5, 1.2, away.z * 3.5 - away.x * 1.5), c);
            }
        }
        if (t == 11430) {
            // the head of the fastener on its island
            BlockPos pin = null;
            for (long[] isle : d.isles) {
                for (BlockPos p : BlockPos.iterate((int)isle[0] - 9, (int)isle[1] - 4, (int)isle[2] - 9, (int)isle[0] + 9, (int)isle[1] + 8, (int)isle[2] + 9)) {
                    if (pin == null && dreams.getBlockState(p).isOf(ModBlocks.MEMORY_PIN)) {
                        pin = p.toImmutable();
                    }
                }
            }
            Dreamrift.LOG.info("GALLERY onirite: pin " + pin);
            if (pin != null) {
                lookAt(dreams, v(pin.getX() + 2.5, pin.getY() + 0.2, pin.getZ() + 2.8), v(pin.getX() + 0.5, pin.getY() + 0.5, pin.getZ() + 0.5));
            }
        }
        if (t == 11555) {
            // morning: the globe with that dream in it, by the chest
            SleepManager.wake(viewer, SleepManager.Wake.SELF, 0.0F, null);
            viewer.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
        }
        if (t == 11560) {
            w.setTimeOfDay(13000L);
            viewer.getInventory().clear();
            BlockPos globe = new BlockPos(28, Y, 36);
            w.setBlockState(globe.down(), Blocks.SMOOTH_QUARTZ.getDefaultState());
            w.setBlockState(globe, ModBlocks.DREAM_GLOBE.getDefaultState());
            if (w.getBlockEntity(globe) instanceof com.windykindy49.dreamrift.block.OniriteBlocks.GlobeEntity be && gScene != null) {
                be.scene = gScene;
                be.markDirty();
                w.getChunkManager().markForUpdate(globe);
            }
            viewer.changeGameMode(GameMode.CREATIVE);
            fly();
            lookAt(w, v(30.6, Y - 0.6, 37.3), v(28.5, Y + 0.5, 36.8));
        }
    }

    /** Creatures asleep around where the body lies: over each a rift opens on the plane, and a thread is laid to it. */
    private static void sleepers(ServerWorld w) {
        if (!w.getEntitiesByClass(net.minecraft.entity.passive.CowEntity.class, new net.minecraft.util.math.Box(new BlockPos(30, Y, 40)).expand(40.0), e -> true).isEmpty()) {
            return;
        }
        double[][] at = {{38.5, 46.5}, {24.5, 50.5}, {36.5, 30.5}, {22.5, 32.5}, {44.5, 36.5}};
        for (int i = 0; i < at.length; i++) {
            MobEntity mob = (i == 0 ? EntityType.COW : i == 1 ? EntityType.SHEEP : i == 4 ? EntityType.FOX : EntityType.VILLAGER).create(w);
            still(w, mob, at[i][0], Y, at[i][1], 0.0F);
            com.windykindy49.dreamrift.core.Slumber.sleep(mob, 100000);
            if (i == 2) {
                com.windykindy49.dreamrift.core.Healing.trouble(mob, com.windykindy49.dreamrift.core.Fear.DOORS);
            }
        }
    }

    /** The life of the plane: fireflies at the rifts, passers-by, a wandering nightmare and its trail, a lost dream, the sky whale and its other face, the Sandman's stall. */
    private static void fifthB(MinecraftServer server, ServerWorld w) {
        ServerWorld plane = com.windykindy49.dreamrift.plane.Plane.world(server);
        double level = com.windykindy49.dreamrift.plane.PlaneField.LEVEL;
        if (t == 8040) {
            land();
            viewer.changeGameMode(GameMode.SURVIVAL);
            viewer.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            w.setTimeOfDay(15000L);
            viewer.teleport(w, 30.5, Y, 40.5, 0.0F, 0.0F);
            sleepers(w);
        }
        if (t == 8045) {
            Dreamrift.LOG.info("GALLERY life: asleep " + SleepManager.fallAsleep(viewer, false));
        }
        if (t == 8065) {
            Dreamrift.LOG.info("GALLERY life: entered " + com.windykindy49.dreamrift.plane.Plane.enter(viewer, DreamerState.of(viewer)));
        }
        if (t == 8085) {
            // fireflies gather where the rifts are
            viewer.changeGameMode(GameMode.CREATIVE);
            fly();
            viewer.teleport(plane, 31.5, level + 4.0, 52.5, 180.0F, 14.0F);
        }
        if (t == 8260) {
            // passers-by on the stream
            BlockPos on = com.windykindy49.dreamrift.plane.PlaneField.nearestStream(30, 40, 120);
            Dreamrift.LOG.info("GALLERY life: stream near the body at " + on);
            for (int i = 0; i < 3; i++) {
                BlockPos at = com.windykindy49.dreamrift.plane.PlaneLife.onStream(plane, on.getX(), on.getZ(), 2.0 + i * 2.0, 5.0 + i * 2.0, plane.random);
                if (at != null) {
                    com.windykindy49.dreamrift.entity.PasserbyEntity walker = com.windykindy49.dreamrift.registry.ModEntities.PASSERBY.create(plane);
                    walker.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, i * 120.0F, 0.0F);
                    walker.setAiDisabled(true);
                    plane.spawnEntity(walker);
                }
            }
            viewer.teleport(plane, on.getX() + 0.5, level + 2.2, on.getZ() + 8.5, 180.0F, 8.0F);
        }
        if (t == 8380) {
            // a wandering nightmare, and the dark fireflies it leaves
            BlockPos on = com.windykindy49.dreamrift.plane.PlaneField.nearestStream(30, 40, 120);
            for (com.windykindy49.dreamrift.entity.PasserbyEntity e : plane.getEntitiesByClass(com.windykindy49.dreamrift.entity.PasserbyEntity.class, new net.minecraft.util.math.Box(on).expand(40.0), e -> true)) {
                e.discard();
            }
            com.windykindy49.dreamrift.entity.WanderingNightmareEntity beast = com.windykindy49.dreamrift.plane.PlaneLife.wanderer(plane, on.up(), false);
            beast.setAiDisabled(true);
            beast.refreshPositionAndAngles(on.getX() + 0.5, on.getY() + 1.0, on.getZ() + 0.5, 35.0F, 0.0F);
            beast.setHeadYaw(35.0F);
            beast.setBodyYaw(35.0F);
            for (int i = 1; i <= 3; i++) {
                com.windykindy49.dreamrift.entity.DreamFireflyEntity dead = com.windykindy49.dreamrift.registry.ModEntities.DREAM_FIREFLY.create(plane);
                dead.refreshPositionAndAngles(on.getX() + 0.5 + i * 1.3, on.getY() + 1.05, on.getZ() + 1.5 + i * 0.9, 0.0F, 0.0F);
                dead.setDark(true);
                plane.spawnEntity(dead);
            }
            viewer.teleport(plane, on.getX() + 3.5, level + 2.0, on.getZ() + 5.5, 150.0F, 12.0F);
        }
        if (t == 8500) {
            // a lost dream: the shape of a cow, all of light
            BlockPos on = com.windykindy49.dreamrift.plane.PlaneField.nearestStream(30, 40, 120);
            for (com.windykindy49.dreamrift.entity.WanderingNightmareEntity e : plane.getEntitiesByClass(com.windykindy49.dreamrift.entity.WanderingNightmareEntity.class, new net.minecraft.util.math.Box(on).expand(40.0), e -> true)) {
                e.discard();
            }
            net.minecraft.entity.passive.CowEntity cow = w.getEntitiesByClass(net.minecraft.entity.passive.CowEntity.class, new net.minecraft.util.math.Box(new BlockPos(30, Y, 40)).expand(40.0), e -> true).stream().findFirst().orElse(null);
            net.minecraft.entity.passive.VillagerEntity man = w.getEntitiesByClass(net.minecraft.entity.passive.VillagerEntity.class, new net.minecraft.util.math.Box(new BlockPos(30, Y, 40)).expand(40.0), e -> true).stream().findFirst().orElse(null);
            if (cow != null) {
                com.windykindy49.dreamrift.entity.LostDreamEntity lost = com.windykindy49.dreamrift.plane.PlaneLife.stray(plane, on.up(), cow);
                lost.setAiDisabled(true);
                lost.refreshPositionAndAngles(on.getX() + 0.5, on.getY() + 1.0, on.getZ() + 0.5, 30.0F, 0.0F);
                lost.setBodyYaw(30.0F);
                lost.setHeadYaw(30.0F);
            }
            if (man != null) {
                com.windykindy49.dreamrift.entity.LostDreamEntity lost = com.windykindy49.dreamrift.plane.PlaneLife.stray(plane, on.up(), man);
                lost.setAiDisabled(true);
                lost.refreshPositionAndAngles(on.getX() + 2.5, on.getY() + 1.0, on.getZ() + 1.5, 10.0F, 0.0F);
                lost.setBodyYaw(10.0F);
                lost.setHeadYaw(10.0F);
            }
            viewer.teleport(plane, on.getX() + 2.5, level + 1.6, on.getZ() + 5.0, 160.0F, 8.0F);
        }
        if (t == 8620) {
            // the sky whale, half way across a gap
            for (com.windykindy49.dreamrift.entity.LostDreamEntity e : plane.getEntitiesByClass(com.windykindy49.dreamrift.entity.LostDreamEntity.class, new net.minecraft.util.math.Box(new BlockPos(30, 96, 40)).expand(120.0), e -> true)) {
                e.discard();
            }
            BlockPos from = new BlockPos(600, (int)level, 2000);
            gWhale = com.windykindy49.dreamrift.registry.ModEntities.SKY_WHALE.create(plane);
            // its way is long, so that it stays in the picture; it is a third of the way along it now
            int far = 240;
            long travel = (long)Math.ceil(far / com.windykindy49.dreamrift.entity.SkyWhaleEntity.SPEED);
            viewer.teleport(plane, 600.5 + far / 3.0 + 16.0, level + 6.0, 2000.5 + 17.0, 180.0F, 20.0F);
            gWhale.setRoute(from, from.east(far), plane.getTime() - com.windykindy49.dreamrift.entity.SkyWhaleEntity.DOCK - travel / 3 + 60);
        }
        if (t == 8640 && gWhale != null) {
            Dreamrift.LOG.info("GALLERY life: whale put " + plane.spawnEntity(gWhale) + " at " + gWhale.getPos());
        }
        if (t == 8760 && gWhale != null) {
            // its other face: a nightmare is near
            com.windykindy49.dreamrift.entity.WanderingNightmareEntity beast = com.windykindy49.dreamrift.registry.ModEntities.WANDERING_NIGHTMARE.create(plane);
            beast.setAiDisabled(true);
            beast.setNoGravity(true);
            beast.refreshPositionAndAngles(gWhale.getX(), gWhale.deck() + 0.05, gWhale.getZ() - 1.0, 0.0F, 0.0F);
            plane.spawnEntity(beast);
            viewer.teleport(plane, gWhale.getX() + 16.0, level + 6.0, gWhale.getZ() + 17.0, 180.0F, 20.0F);
        }
        if (t == 8880) {
            // the Sandman's stall
            if (gWhale != null) {
                gWhale.discard();
            }
            com.windykindy49.dreamrift.plane.PlaneField.Island shop = null;
            for (com.windykindy49.dreamrift.plane.PlaneField.Island i : com.windykindy49.dreamrift.plane.PlaneField.islands(-1600, -1600, 1600, 1600)) {
                if (i.kind() == com.windykindy49.dreamrift.plane.PlaneField.SHOP && (shop == null || Math.hypot(i.x(), i.z()) < Math.hypot(shop.x(), shop.z()))) {
                    shop = i;
                }
            }
            if (shop != null) {
                Dreamrift.LOG.info("GALLERY life: stall at " + shop.x() + "," + shop.z());
                gHouse = new BlockPos(shop.x(), (int)level + 1, shop.z());
                viewer.teleport(plane, shop.x() + 7.5, level + 6.0, shop.z() + 14.5, 155.0F, 18.0F);
            }
        }
        if (t == 9040 && gHouse != null) {
            viewer.teleport(plane, gHouse.getX() + 1.5, level + 1.25, gHouse.getZ() + 4.5, 172.0F, 4.0F);
        }
    }

    private static BlockPos gAltar, gPost, gHouse;
    private static final java.util.List<BlockPos> gFires = new java.util.ArrayList<>(), gSeals = new java.util.ArrayList<>();
    private static com.windykindy49.dreamrift.entity.NightTerrorEntity gBoss;

    private static void see() {
        viewer.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.NIGHT_VISION, 100000, 0, false, false, false));
    }

    /** The fourth stage: the Black Crypt from outside and inside, its guard, the hall, the Night Terror in the waking world and its shadow in the nightmare, the Sandman. */
    private static void fourth(MinecraftServer server, ServerWorld w) {
        if (t == 5500) {
            if (SleepManager.isAsleep(viewer)) {
                SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            viewer.setExperienceLevel(0);
            viewer.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            viewer.setInvulnerable(true);
            DreamerState.of(viewer).awakened = true;
            DreamerState.of(viewer).badDream = false;
            w.setTimeOfDay(6000L);
            for (BlockPos q : BlockPos.iterate(new BlockPos(1198, Y, 1198), new BlockPos(1272, Y + 29, 1272))) {
                w.setBlockState(q, (q.getY() == Y + 29 ? Blocks.GRASS_BLOCK : Blocks.STONE).getDefaultState(), 2);
            }
        }
        if (t == 5505) {
            DevSelfTest3b.plant(server, w, "dreamrift:black_crypt", 1200, 1200);
            net.minecraft.util.math.BlockBox box = boxOf(w, "dreamrift:black_crypt", 1200, 1200);
            for (BlockPos q : BlockPos.iterate(box.getMinX(), box.getMinY(), box.getMinZ(), box.getMaxX(), box.getMaxY(), box.getMaxZ())) {
                net.minecraft.block.BlockState st = w.getBlockState(q);
                if (st.isOf(ModBlocks.CRYPT_SEAL)) {
                    gSeals.add(q.toImmutable());
                } else if (st.isOf(ModBlocks.VIGIL_BRAZIER)) {
                    gFires.add(q.toImmutable());
                } else if (st.isOf(ModBlocks.BLACK_ALTAR)) {
                    gAltar = q.toImmutable();
                } else if (st.isOf(Blocks.DEEPSLATE_TILES) && q.getY() == box.getMinY() + 26 && w.getBlockState(q.up()).isAir() && gHouse == null) {
                    gHouse = q.up().toImmutable();
                }
            }
            fly();
            viewer.teleport(w, gHouse.getX() - 9.5, gHouse.getY() + 6.0, gHouse.getZ() - 9.5, -45.0F, 22.0F);
        }
        if (t == 5620) {
            viewer.teleport(w, gHouse.getX() + 10.5, gHouse.getY() + 4.0, gHouse.getZ() + 10.5, 135.0F, 16.0F);
        }
        if (t == 5740) {
            // down the stair, before the guard and the sealed door
            for (com.windykindy49.dreamrift.entity.CryptGuardEntity g : w.getEntitiesByClass(com.windykindy49.dreamrift.entity.CryptGuardEntity.class, new net.minecraft.util.math.Box(gAltar).expand(60.0), e -> true)) {
                gPost = g.getBlockPos();
                double a = (g.getYaw() + 90.0F) * Math.PI / 180.0;
                viewer.changeGameMode(GameMode.CREATIVE);
                see();
                viewer.teleport(w, g.getX() + Math.cos(a) * 4.5, g.getY() + 0.3, g.getZ() + Math.sin(a) * 4.5, g.getYaw() + 180.0F, 4.0F);
            }
        }
        if (t == 5860 && gPost != null) {
            // the door is opened; the hall, with its fires lit and the candles set
            com.windykindy49.dreamrift.block.CryptBlocks.Seal.open(w, gSeals.get(0));
            gFires.forEach(b -> com.windykindy49.dreamrift.block.CryptBlocks.Brazier.light(w, b, true));
            w.setBlockState(gAltar, w.getBlockState(gAltar).with(com.windykindy49.dreamrift.block.CryptBlocks.Altar.CANDLES, 3), 3);
            double dx = gPost.getX() - gAltar.getX(), dz = gPost.getZ() - gAltar.getZ(), len = Math.sqrt(dx * dx + dz * dz);
            viewer.teleport(w, gAltar.getX() + 0.5 + dx / len * 10.0, gAltar.getY() + 1.5, gAltar.getZ() + 0.5 + dz / len * 10.0, (float)(Math.atan2(-dz, -dx) * 180.0 / Math.PI) - 90.0F, 8.0F);
        }
        if (t == 5980 && gAltar != null) {
            // it is called; the one who called it stands by a fire
            viewer.changeGameMode(GameMode.SURVIVAL);
            land();
            BlockPos fire = gFires.get(0);
            double dx = gAltar.getX() - fire.getX(), dz = gAltar.getZ() - fire.getZ(), len = Math.sqrt(dx * dx + dz * dz);
            viewer.teleport(w, fire.getX() + 0.5 + dx / len * 2.0, gAltar.getY(), fire.getZ() + 0.5 + dz / len * 2.0, (float)(Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F, -8.0F);
            w.setTimeOfDay(18000L);
            Dreamrift.LOG.info("GALLERY summon " + com.windykindy49.dreamrift.core.TerrorFight.summon(w, gAltar, viewer));
            for (com.windykindy49.dreamrift.entity.NightTerrorEntity b : w.getEntitiesByClass(com.windykindy49.dreamrift.entity.NightTerrorEntity.class, new net.minecraft.util.math.Box(gAltar).expand(20.0), e -> true)) {
                gBoss = b;
            }
        }
        if (t == 6050 && gBoss != null) {
            gFires.forEach(b -> com.windykindy49.dreamrift.block.CryptBlocks.Brazier.light(w, b, true));
        }
        if (t == 6130 && gBoss != null) {
            // the fires are out: it is veiled, and whoever stands in the dark will sleep
            gFires.forEach(b -> com.windykindy49.dreamrift.block.CryptBlocks.Brazier.light(w, b, false));
        }
        if (t == 6560 && gBoss != null) {
            Dreamrift.LOG.info("GALLERY in the nightmare: " + SleepManager.isDreaming(viewer) + " state " + gBoss.getState());
            for (com.windykindy49.dreamrift.entity.TerrorShadowEntity sh : DreamWorld.world(server).getEntitiesByClass(com.windykindy49.dreamrift.entity.TerrorShadowEntity.class,
                viewer.getBoundingBox().expand(60.0), e -> true)) {
                sh.damage(w.getDamageSources().playerAttack(viewer), 100000.0F);
            }
        }
        if (t == 6680 && gBoss != null) {
            gBoss.damage(w.getDamageSources().playerAttack(viewer), 1000000.0F);
        }
        if (t == 6740) {
            // the Sandman, and the things of midnight in the hand
            viewer.setInvulnerable(false);
            viewer.removeStatusEffect(net.minecraft.entity.effect.StatusEffects.NIGHT_VISION);
            w.setTimeOfDay(13200L);
            viewer.getInventory().clear();
            Item[] bar = {ModItems.MIDNIGHT_CLOAK, ModItems.VIGIL_LANTERN, ModItems.NIGHTMARE_DAGGER, ModItems.NIGHTMARE_STING, ModItems.NIGHTMARE_TROPHY, ModItems.CRYPT_KEY, ModItems.TERROR_TROPHY,
                ModItems.NIGHT_CANDLE, ModItems.DREAM_POLLEN};
            for (int i = 0; i < bar.length; i++) {
                viewer.getInventory().setStack(i, new ItemStack(bar[i]));
            }
            viewer.equipStack(net.minecraft.entity.EquipmentSlot.CHEST, new ItemStack(ModItems.MIDNIGHT_CLOAK));
            int x0 = 1140;
            for (int x = x0 - 3; x <= x0 + 3; x++) {
                for (int y = 0; y < 4; y++) {
                    w.setBlockState(new BlockPos(x, Y + y, 6), Blocks.SMOOTH_QUARTZ.getDefaultState());
                }
            }
            w.setBlockState(new BlockPos(x0 - 2, Y, 4), ModBlocks.TERROR_TROPHY.getDefaultState());
            w.setBlockState(new BlockPos(x0 + 2, Y, 4), ModBlocks.VIGIL_BRAZIER.getDefaultState().with(com.windykindy49.dreamrift.block.CryptBlocks.Brazier.LIT, true));
            w.setBlockState(new BlockPos(x0 + 1, Y, 4), ModBlocks.BLACK_ALTAR.getDefaultState().with(com.windykindy49.dreamrift.block.CryptBlocks.Altar.CANDLES, 3));
            w.setBlockState(new BlockPos(x0 - 1, Y, 4), ModBlocks.CRYPT_SEAL.getDefaultState());
            still(w, ModEntities.SANDMAN.create(w), x0 + 0.5, Y, 3.5, 180.0F);
            viewer.teleport(w, x0 + 0.5, Y, 0.5, 0.0F, 4.0F);
        }
    }

    /** The sky of dreams in each of its faces: quiet, on the day of a storm, in a nightmare, and the one of the common plane. */
    private static void sky(MinecraftServer server, ServerWorld w) {
        if (t == 4000 || t == 4520 || t == 4760) {
            if (SleepManager.isAsleep(viewer)) {
                SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            land();
            viewer.setExperienceLevel(0);
            viewer.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            viewer.setHealth(viewer.getMaxHealth());
            com.windykindy49.dreamrift.core.Dreamer d = DreamerState.of(viewer);
            d.awakened = true;
            d.badDream = false;
            d.badRule = "";
            d.diary.clear();
            w.setTimeOfDay(15000L);
            for (BlockPos q : BlockPos.iterate(56, Y - 1, 56, 64, Y - 1, 64)) {
                w.setBlockState(q, (q.getX() + q.getZ()) % 2 == 0 ? Blocks.MOSS_BLOCK.getDefaultState() : Blocks.GRASS_BLOCK.getDefaultState());
            }
            w.setBlockState(new BlockPos(58, Y, 58), Blocks.OAK_LOG.getDefaultState());
            w.setBlockState(new BlockPos(58, Y + 1, 58), Blocks.OAK_LOG.getDefaultState());
            w.setBlockState(new BlockPos(58, Y + 2, 58), Blocks.OAK_LEAVES.getDefaultState());
            w.setBlockState(new BlockPos(62, Y, 62), Blocks.CRAFTING_TABLE.getDefaultState());
            w.setBlockState(new BlockPos(62, Y, 58), Blocks.LANTERN.getDefaultState());
            viewer.teleport(w, 60.5, Y, 60.5, 0.0F, 0.0F);
            viewer.setOnGround(true);
            for (int i = 0; i < 30; i++) {
                Visits.mark(viewer, d, 0L);
            }
            if (t == 4520) {
                DayDiary.note(viewer, DayDiary.STORM, "", 100);
            }
            if (t == 4760) {
                d.badDream = true;
                d.badRule = com.windykindy49.dreamrift.core.Fear.CHASE.id;
                com.windykindy49.dreamrift.core.Nightmares.allowStrong = false;
            }
        }
        if (t == 4005 || t == 4525 || t == 4765) {
            boolean ok = SleepManager.fallAsleep(viewer, false);
            Dreamrift.LOG.info("GALLERY sky: asleep " + ok + " nightmare '" + DreamerState.of(viewer).nightmare + "' stormy " + DreamerState.of(viewer).stormy);
        }
        // along the horizon, up, from above, and down over the edge
        if (t == 4040 || t == 4560 || t == 4960 || t == 5140) {
            BlockPos o = DreamWorld.origin(DreamerState.of(viewer).plot);
            fly();
            viewer.teleport(DreamWorld.world(server), o.getX() + 0.5, o.getY() + 5.0, o.getZ() - 9.5, t == 5140 ? 200.0F : 60.0F, 4.0F);
        }
        if (t == 4160) {
            BlockPos o = DreamWorld.origin(DreamerState.of(viewer).plot);
            viewer.teleport(DreamWorld.world(server), o.getX() + 0.5, o.getY() + 5.0, o.getZ() - 9.5, -90.0F, -48.0F);
        }
        if (t == 4280 || t == 4640 || t == 5020 || t == 5260) {
            BlockPos o = DreamWorld.origin(DreamerState.of(viewer).plot);
            viewer.teleport(DreamWorld.world(server), o.getX() + 0.5, o.getY() + 15.0, o.getZ() - 24.5, 0.0F, 22.0F);
        }
        if (t == 4400) {
            BlockPos o = DreamWorld.origin(DreamerState.of(viewer).plot);
            viewer.teleport(DreamWorld.world(server), o.getX() + 0.5, o.getY() + 9.0, o.getZ() - 20.5, 150.0F, 46.0F);
        }
        if (t == 5380) {
            BlockPos o = DreamWorld.origin(DreamerState.of(viewer).plot);
            viewer.teleport(DreamWorld.world(server), o.getX() + 0.5, o.getY() + 9.0, o.getZ() - 20.5, -90.0F, -22.0F);
        }
        if (t == 5100) {
            // the sky of the common plane, hung over a quiet dream to be looked at
            if (SleepManager.isAsleep(viewer)) {
                SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            land();
            viewer.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            viewer.setHealth(viewer.getMaxHealth());
            DreamerState.of(viewer).badDream = false;
            DreamerState.of(viewer).badRule = "";
            DreamerState.of(viewer).diary.clear();
            com.windykindy49.dreamrift.core.Nightmares.allowStrong = true;
            viewer.teleport(w, 60.5, Y, 60.5, 0.0F, 0.0F);
        }
        if (t == 5105) {
            Dreamrift.LOG.info("GALLERY sky of the plane: asleep " + SleepManager.fallAsleep(viewer, false) + " nightmare '" + DreamerState.of(viewer).nightmare + "'");
            viewer.setExperienceLevel(77);
        }
    }

    private static net.minecraft.util.math.BlockBox boxOf(ServerWorld w, String id, int x, int z) {
        net.minecraft.world.gen.structure.Structure st = w.getRegistryManager().get(net.minecraft.registry.RegistryKeys.STRUCTURE).get(new net.minecraft.util.Identifier(id));
        net.minecraft.structure.StructureStart start = w.getChunk(x >> 4, z >> 4).getStructureStart(st);
        return start == null || !start.hasChildren() ? null : com.windykindy49.dreamrift.core.Places.boxOf(start);
    }

    /** Stands the viewer south of a planted structure, looking at it from a little above. */
    private static void look(ServerWorld w, String id, int x, int z, double back, double up) {
        net.minecraft.util.math.BlockBox box = boxOf(w, id, x, z);
        Dreamrift.LOG.info("GALLERY " + id + " at " + box);
        if (box == null) {
            return;
        }
        fly();
        double cx = box.getCenter().getX() + 0.5, cz = box.getCenter().getZ() + 0.5;
        viewer.teleport(w, cx, Y + up, cz - back, 0.0F, (float)(Math.atan2(up + 0.5, back) * 180.0 / Math.PI));
    }

    private static void nightmare(ServerWorld w, com.windykindy49.dreamrift.core.Fear fear) {
        if (SleepManager.isAsleep(viewer)) {
            SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
        }
        land();
        viewer.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
        viewer.setHealth(viewer.getMaxHealth());
        viewer.teleport(w, 40.5, Y, 1.0, 0.0F, 0.0F);
        DreamerState.of(viewer).badDream = true;
        DreamerState.of(viewer).badRule = fear.id;
        com.windykindy49.dreamrift.core.Nightmares.allowStrong = false;
        Dreamrift.LOG.info("GALLERY nightmare " + fear.id + ": " + SleepManager.fallAsleep(viewer, false));
    }

    private static final java.util.List<net.minecraft.entity.Entity> gShow = new java.util.ArrayList<>();

    /** A showroom high in the air: a floor and a wall of the blocks of the mod, and every creature of it standing in a row to be looked at. */
    private static void creatures(MinecraftServer server, ServerWorld w) {
        final int X = 300, H = 200, Z = 300, T0 = 26810;
        if (t < T0) {
            return;
        }
        if (t == T0) {
            if (SleepManager.isAsleep(viewer)) {
                SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            viewer.clearStatusEffects();
            viewer.closeHandledScreen();
            viewer.setExperienceLevel(0);
            viewer.changeGameMode(GameMode.CREATIVE);
            com.windykindy49.dreamrift.core.Nightmares.quiet = true;
            com.windykindy49.dreamrift.core.Uninvited.forced = 0;
            w.setTimeOfDay(6000L);
            w.setWeather(100000, 0, false, false);
            net.minecraft.block.Block[] wall = {ModBlocks.DREAMSTONE, ModBlocks.CLOUD_WOOL, ModBlocks.SLEEP_PLANKS, ModBlocks.SLEEP_LOG, ModBlocks.SLEEP_LEAVES, ModBlocks.MOON_GLASS, ModBlocks.DREAM_LODE,
                ModBlocks.ONIRITE_ORE, ModBlocks.GNAWED_DREAMSTONE, ModBlocks.SHIFTING_BRICK, ModBlocks.STONE_BED, ModBlocks.DREAM_GLAZE};
            for (int x = -4; x <= 100; x++) {
                for (int z = -3; z <= 8; z++) {
                    net.minecraft.block.Block floor = z == 8 ? null : (x / 6) % 3 == 1 ? ModBlocks.CLOUD_WOOL : (x / 6) % 3 == 2 ? ModBlocks.SLEEP_PLANKS : ModBlocks.DREAMSTONE;
                    if (floor != null) {
                        w.setBlockState(new BlockPos(X + x, H - 1, Z + z), floor.getDefaultState());
                    }
                    if (z == 8) {
                        for (int y = -1; y <= 5; y++) {
                            w.setBlockState(new BlockPos(X + x, H + y, Z + z), wall[Math.floorMod(x / 3, wall.length)].getDefaultState());
                        }
                    }
                }
            }
            for (int x = 0; x < 6; x++) {
                w.setBlockState(new BlockPos(X + x * 2, H, Z + 6), ModBlocks.SLEEP_GRASS.getDefaultState());
                w.setBlockState(new BlockPos(X + 20 + x, H - 1, Z + 1), ModBlocks.MOON_BRIDGE.getDefaultState());
                w.setBlockState(new BlockPos(X + 30 + x, H - 1, Z + 1), ModBlocks.MIRROR_WATER.getDefaultState());
            }
            viewer.teleport(w, X + 2.5, H, Z - 1.5, 0.0F, 0.0F);
            fly();
        }
        if (t == T0 + 30) {
            gShow.clear();
            net.minecraft.entity.EntityType<?>[] kinds = {com.windykindy49.dreamrift.registry.ModEntities.SANDMAN, com.windykindy49.dreamrift.registry.ModEntities.SLEEPLESS,
                com.windykindy49.dreamrift.registry.ModEntities.DROWSER, com.windykindy49.dreamrift.registry.ModEntities.DREAM_MOTH, com.windykindy49.dreamrift.registry.ModEntities.SLEEPWALKER,
                com.windykindy49.dreamrift.registry.ModEntities.CRYPT_GUARD, com.windykindy49.dreamrift.registry.ModEntities.UNINVITED, com.windykindy49.dreamrift.registry.ModEntities.FIRST_DREAMER,
                com.windykindy49.dreamrift.registry.ModEntities.PASSERBY, com.windykindy49.dreamrift.registry.ModEntities.WOVEN_GUARDIAN, com.windykindy49.dreamrift.registry.ModEntities.RAG_GUARDIAN,
                com.windykindy49.dreamrift.registry.ModEntities.NIGHTMARE, com.windykindy49.dreamrift.registry.ModEntities.NIGHT_TERROR, com.windykindy49.dreamrift.registry.ModEntities.WANDERING_NIGHTMARE,
                com.windykindy49.dreamrift.registry.ModEntities.DREAM_EATER};
            for (int n = 0; n < kinds.length; n++) {
                net.minecraft.entity.Entity e = kinds[n].create(w);
                if (e == null) {
                    continue;
                }
                double x = X + 2.5 + n * 5.0 + (n >= 14 ? 3.0 : 0.0);
                e.refreshPositionAndAngles(x, H + (kinds[n] == com.windykindy49.dreamrift.registry.ModEntities.DREAM_MOTH || kinds[n] == com.windykindy49.dreamrift.registry.ModEntities.DROWSER ? 1.0 : 0.0), Z + 3.5, 180.0F, 0.0F);
                if (e instanceof net.minecraft.entity.mob.MobEntity mob) {
                    mob.setAiDisabled(true);
                    mob.setPersistent();
                    mob.setHeadYaw(180.0F);
                    mob.setBodyYaw(180.0F);
                }
                e.setInvulnerable(true);
                w.spawnEntity(e);
                gShow.add(e);
            }
            int[] comp = {com.windykindy49.dreamrift.entity.CompanionEntity.FIREFLY, com.windykindy49.dreamrift.entity.CompanionEntity.CALF, com.windykindy49.dreamrift.entity.CompanionEntity.SHEEP,
                com.windykindy49.dreamrift.entity.CompanionEntity.NIGHTMARELING};
            for (int n = 0; n < comp.length; n++) {
                com.windykindy49.dreamrift.entity.CompanionEntity e = com.windykindy49.dreamrift.registry.ModEntities.COMPANION.create(w);
                e.setKind(comp[n]);
                e.refreshPositionAndAngles(X + 82.5 + n * 4.0, H + 0.5, Z + 3.5, 180.0F, 0.0F);
                e.setInvulnerable(true);
                w.spawnEntity(e);
                gShow.add(e);
            }
        }
        if (t == T0 + 70) {
            StringBuilder alive = new StringBuilder();
            for (net.minecraft.entity.Entity e : gShow) {
                alive.append(net.minecraft.registry.Registries.ENTITY_TYPE.getId(e.getType()).getPath()).append(e.isAlive() ? "+ " : "- ");
            }
            Dreamrift.LOG.info("GALLERY showroom: " + alive);
        }
        // the camera goes down the row, two at a time, from in front and then from behind; then the small ones; then the wall
        int step = (t - (T0 + 60)) / 80;
        if (t >= T0 + 60 && (t - (T0 + 60)) % 80 == 0) {
            viewer.getInventory().clear();
            if (step < 7) {
                double cx = X + 5.0 + step * 10.0;
                lookAt(w, v(cx, H + 0.2, Z - 0.6), v(cx, H + 1.1, Z + 3.5));
            } else if (step == 7) {
                lookAt(w, v(X + 71.0, H + 0.6, Z - 1.5), v(X + 75.5, H + 1.2, Z + 3.5));
            } else if (step < 10) {
                double cx = X + 84.5 + (step - 8) * 8.0;
                lookAt(w, v(cx, H + 0.0, Z + 0.6), v(cx, H + 0.9, Z + 3.5));
            } else if (step < 17) {
                double cx = X + 5.0 + (step - 10) * 10.0;
                lookAt(w, v(cx, H + 0.4, Z + 7.4), v(cx, H + 1.1, Z + 3.5));
            } else if (step == 17) {
                lookAt(w, v(X + 80.0, H + 0.8, Z + 7.4), v(X + 75.5, H + 1.2, Z + 3.5));
            } else if (step == 18) {
                lookAt(w, v(X + 16.0, H + 1.2, Z + 2.5), v(X + 16.0, H + 1.6, Z + 8.0));
            } else if (step == 19) {
                lookAt(w, v(X + 22.0, H + 1.5, Z - 1.0), v(X + 27.0, H - 0.5, Z + 3.0));
            }
            fly();
        }
    }

    /** The places of the waking world as the game draws them: each is planted on open ground and looked at from two sides. */
    private static void waking(MinecraftServer server, ServerWorld w) {
        final int T0 = 31600, EACH = 200;
        final String[] ids = {"sleep_shrine", "moon_glade", "sleepy_well", "dreamers_circle", "thin_place", "abode", "black_crypt"};
        if (t < T0) {
            return;
        }
        if (t == T0) {
            if (SleepManager.isAsleep(viewer)) {
                SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            viewer.changeGameMode(GameMode.CREATIVE);
            w.setTimeOfDay(6000L);
            w.setWeather(100000, 0, false, false);
            fly();
            viewer.teleport(w, 3000.5, Y + 20.0, 0.5, 0.0F, 30.0F);
        }
        if (t == T0 + 5) {
            // a flat world has no depth for a crypt: a hill is raised for it to go down into
            BlockPos.Mutable m = new BlockPos.Mutable();
            for (int x = 3564; x <= 3640; x++) {
                for (int z = -4; z <= 72; z++) {
                    for (int y = Y; y <= Y + 30; y++) {
                        w.setBlockState(m.set(x, y, z), (y == Y + 30 ? Blocks.GRASS_BLOCK : Blocks.STONE).getDefaultState(), 2 | 16);
                    }
                }
            }
            for (int i = 0; i < ids.length; i++) {
                DevSelfTest3b.plant(server, w, "dreamrift:" + ids[i], 3000 + i * 96, 0);
            }
        }
        // after the places, a nightmare: its stage from above and from below, and the dreamer's own island from below
        if (t == T0 + 1440) {
            viewer.changeGameMode(GameMode.SURVIVAL);
            nightmare(w, com.windykindy49.dreamrift.core.Fear.CHASE);
        }
        if (t == T0 + 1460 || t == T0 + 1560 || t == T0 + 1660) {
            com.windykindy49.dreamrift.core.Nightmares.Session s = com.windykindy49.dreamrift.core.Nightmares.of(viewer.getUuid());
            Dreamrift.LOG.info("GALLERY nightmare stage " + (s == null ? null : s.stage));
            if (s != null) {
                viewer.changeGameMode(GameMode.CREATIVE);
                com.windykindy49.dreamrift.core.Nightmares.quiet = true;
                BlockPos o = s.origin;
                double ux = s.stage.getX() - o.getX(), uz = s.stage.getZ() - o.getZ(), len = Math.sqrt(ux * ux + uz * uz);
                ux /= len;
                uz /= len;
                net.minecraft.util.math.Vec3d stage = net.minecraft.util.math.Vec3d.ofCenter(s.stage), home = net.minecraft.util.math.Vec3d.ofCenter(o);
                fly();
                if (t == T0 + 1460) {
                    lookAt(DreamWorld.world(server), stage.add(-ux * 19.0 - uz * 8.0, 11.0, -uz * 19.0 + ux * 8.0), stage.add(0.0, 1.0, 0.0));
                } else if (t == T0 + 1560) {
                    lookAt(DreamWorld.world(server), stage.add(uz * 22.0, -9.0, -ux * 22.0), stage.add(0.0, -3.0, 0.0));
                } else {
                    lookAt(DreamWorld.world(server), home.add(uz * 24.0 - ux * 6.0, -10.0, -ux * 24.0 - uz * 6.0), home.add(0.0, -3.0, 0.0));
                }
                fly();
            }
        }
        int n = (t - T0 - 20) / EACH, phase = (t - T0 - 20) % EACH;
        if (t < T0 + 20 || n >= ids.length || phase != 0 && phase != EACH / 2) {
            return;
        }
        net.minecraft.util.math.BlockBox box = boxOf(w, "dreamrift:" + ids[n], 3000 + n * 96, 0);
        Dreamrift.LOG.info("GALLERY waking " + ids[n] + " at " + box);
        if (box == null) {
            return;
        }
        boolean crypt = ids[n].equals("black_crypt");
        double back = crypt ? 14.0 : Math.max(box.getBlockCountX(), box.getBlockCountZ()) * 0.75 + 5.0, a = (phase == 0 ? 0.7 : 3.6) + n * 0.5;
        net.minecraft.util.math.Vec3d to = new net.minecraft.util.math.Vec3d(box.getCenter().getX() + 0.5, box.getMinY() + 3.0, box.getCenter().getZ() + 0.5);
        if (crypt) {
            // the house is the one part of the crypt above the ground: its spire is the highest thing over the whole of it
            int best = Integer.MIN_VALUE;
            for (int x = box.getMinX(); x <= box.getMaxX(); x++) {
                for (int z = box.getMinZ(); z <= box.getMaxZ(); z++) {
                    int top = w.getChunk(x >> 4, z >> 4).sampleHeightmap(Heightmap.Type.MOTION_BLOCKING, x & 15, z & 15) + 1;
                    if (top > best) {
                        best = top;
                        to = new net.minecraft.util.math.Vec3d(x + 0.5, top - 7.0, z + 0.5);
                    }
                }
            }
        }
        fly();
        lookAt(w, new net.minecraft.util.math.Vec3d(to.x + Math.cos(a) * back, to.y + back * 0.5, to.z + Math.sin(a) * back), to);
        fly();
    }

    private static final java.util.List<int[]> gSights = new java.util.ArrayList<>();

    /** The places of the plane as the game draws them: one island of each kind, the first dream and its pier, a nest, a backwater. Each is looked at twice, from two sides. */
    private static void sights(MinecraftServer server, ServerWorld w) {
        final int T0 = 28510, EACH = 200;
        if (t < T0) {
            return;
        }
        ServerWorld plane = com.windykindy49.dreamrift.plane.Plane.world(server);
        int level = com.windykindy49.dreamrift.plane.PlaneField.LEVEL;
        if (t == T0) {
            if (SleepManager.isAsleep(viewer)) {
                SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            for (net.minecraft.entity.Entity e : gShow) {
                e.discard();
            }
            viewer.clearStatusEffects();
            viewer.changeGameMode(GameMode.CREATIVE);
            viewer.getInventory().clear();
            com.windykindy49.dreamrift.core.Nightmares.quiet = true;
            gSights.clear();
            // the nearest island of each kind to the middle of the plane, with how far back to stand from it
            for (int kind = 0; kind <= 10; kind++) {
                com.windykindy49.dreamrift.plane.PlaneField.Island best = null;
                for (com.windykindy49.dreamrift.plane.PlaneField.Island i : com.windykindy49.dreamrift.plane.PlaneField.islands(-3400, -3400, 3400, 3400)) {
                    if (i.kind() == kind && com.windykindy49.dreamrift.plane.PlanePlaces.stands(i) && (best == null || Math.hypot(i.x(), i.z()) < Math.hypot(best.x(), best.z()))) {
                        best = i;
                    }
                }
                if (best != null) {
                    gSights.add(new int[]{best.x(), best.z(), best.radius() + 9, kind});
                }
            }
            com.windykindy49.dreamrift.plane.FirstDream.Spot first = com.windykindy49.dreamrift.plane.FirstDream.spot();
            if (first != null) {
                gSights.add(new int[]{first.island().getX(), first.island().getZ(), 17, 20});
                gSights.add(new int[]{first.pier().getX(), first.pier().getZ(), 9, 21});
            }
            com.windykindy49.dreamrift.plane.Nest.Spot nest = com.windykindy49.dreamrift.plane.Nest.nearest(0.0, 3500.0);
            if (nest != null) {
                gSights.add(new int[]{nest.middle().getX(), nest.middle().getZ(), 18, 22});
            }
            java.util.List<com.windykindy49.dreamrift.plane.PlaneField.Backwater> pools = com.windykindy49.dreamrift.plane.PlaneField.backwaters(-1500, -1500, 1500, 1500);
            if (!pools.isEmpty()) {
                gSights.add(new int[]{pools.get(0).x(), pools.get(0).z(), 20, 23});
            }
            Dreamrift.LOG.info("GALLERY sights " + gSights.size());
        }
        int n = (t - T0 - 10) / EACH, phase = (t - T0 - 10) % EACH;
        if (t < T0 + 10 || n >= gSights.size()) {
            return;
        }
        int[] g = gSights.get(n);
        if (phase == 0 || phase == EACH / 2) {
            fly();
            double a = (phase == 0 ? 0.6 : 3.9) + n * 0.37, back = g[2] + (phase == 0 ? 0 : 22), up = back * (phase == 0 ? 0.55 : 0.4);
            int here = com.windykindy49.dreamrift.plane.PlaneField.level(g[0], g[1]);
            net.minecraft.util.math.Vec3d to = new net.minecraft.util.math.Vec3d(g[0] + 0.5, here + 3.0, g[1] + 0.5);
            lookAt(plane, new net.minecraft.util.math.Vec3d(to.x + Math.cos(a) * back, here + 1.0 + up, to.z + Math.sin(a) * back), to);
            fly();
            Dreamrift.LOG.info("GALLERY sight kind " + g[3] + " at " + g[0] + ", " + g[1] + (phase == 0 ? " a" : " b"));
        }
    }

    private static final java.util.List<com.windykindy49.dreamrift.plane.Waysides.Wayside> gWays = new java.util.ArrayList<>();

    /** What lies about: the waysides of the streams, one of each kind as a walker sees it and from over the stream; then the drift of a dream, from the bed and from near. */
    private static void lively(MinecraftServer server, ServerWorld w) {
        final int T0 = 33400, EACH = 160;
        if (t < T0) {
            return;
        }
        ServerWorld plane = com.windykindy49.dreamrift.plane.Plane.world(server);
        if (t == T0) {
            if (SleepManager.isAsleep(viewer)) {
                SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            viewer.clearStatusEffects();
            viewer.changeGameMode(GameMode.CREATIVE);
            viewer.getInventory().clear();
            com.windykindy49.dreamrift.core.Nightmares.quiet = true;
            gWays.clear();
            int[] order = {com.windykindy49.dreamrift.plane.Waysides.GATE, com.windykindy49.dreamrift.plane.Waysides.TREE, com.windykindy49.dreamrift.plane.Waysides.PIER, com.windykindy49.dreamrift.plane.Waysides.MOORING,
                com.windykindy49.dreamrift.plane.Waysides.BENCH, com.windykindy49.dreamrift.plane.Waysides.LAMP, com.windykindy49.dreamrift.plane.Waysides.THING, com.windykindy49.dreamrift.plane.Waysides.CLOUD,
                com.windykindy49.dreamrift.plane.Waysides.TUFT, com.windykindy49.dreamrift.plane.Waysides.STONE};
            java.util.List<com.windykindy49.dreamrift.plane.Waysides.Wayside> all = com.windykindy49.dreamrift.plane.Waysides.waysides(-1200, -1200, 1200, 1200);
            for (int kind : order) {
                com.windykindy49.dreamrift.plane.Waysides.Wayside best = null;
                for (com.windykindy49.dreamrift.plane.Waysides.Wayside way : all) {
                    if (way.kind() == kind && (best == null || Math.hypot(way.x(), way.z()) < Math.hypot(best.x(), best.z()))) {
                        best = way;
                    }
                }
                if (best != null) {
                    gWays.add(best);
                }
            }
            Dreamrift.LOG.info("GALLERY waysides " + gWays.size() + " of " + all.size());
        }
        int n = (t - T0 - 10) / EACH, phase = (t - T0 - 10) % EACH;
        if (t >= T0 + 10 && n < gWays.size() && (phase == 0 || phase == EACH / 2)) {
            com.windykindy49.dreamrift.plane.Waysides.Wayside way = gWays.get(n);
            net.minecraft.util.math.Direction out = way.out(), along = out.rotateYClockwise();
            net.minecraft.util.math.Vec3d to = new net.minecraft.util.math.Vec3d(way.x() + 0.5 - out.getOffsetX() * (way.span() + 1) * 0.5, way.y() + 2.5, way.z() + 0.5 - out.getOffsetZ() * (way.span() + 1) * 0.5);
            fly();
            if (phase == 0) {
                // as one who walks the stream comes up to it
                lookAt(plane, new net.minecraft.util.math.Vec3d(way.x() + 0.5 - out.getOffsetX() * 2.5 + along.getOffsetX() * 7.0, way.y() + 1.2, way.z() + 0.5 - out.getOffsetZ() * 2.5 + along.getOffsetZ() * 7.0), to);
            } else {
                // and from over the stream, a little way off
                lookAt(plane, new net.minecraft.util.math.Vec3d(way.x() + 0.5 - out.getOffsetX() * 10.0 - along.getOffsetX() * 6.0, way.y() + 7.0, way.z() + 0.5 - out.getOffsetZ() * 10.0 - along.getOffsetZ() * 6.0), to);
            }
            fly();
            Dreamrift.LOG.info("GALLERY wayside kind " + way.kind() + " at " + way.x() + ", " + way.z() + (phase == 0 ? " a" : " b"));
        }
        // the drift of a dream
        final int T1 = T0 + 10 + 10 * EACH + 20;
        if (t == T1) {
            viewer.changeGameMode(GameMode.SURVIVAL);
            viewer.teleport(w, 40.5, Y, 40.5, 0.0F, 0.0F);
            viewer.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            w.setTimeOfDay(18000L);
        }
        if (t == T1 + 20) {
            Dreamrift.LOG.info("GALLERY drift: asleep " + SleepManager.fallAsleep(viewer, false) + ", hung " + com.windykindy49.dreamrift.core.Drifts.lastHung);
        }
        if (t >= T1 + 120 && t <= T1 + 120 + 6 * EACH && (t - T1 - 120) % EACH == 0 && SleepManager.isDreaming(viewer)) {
            int shot = (t - T1 - 120) / EACH;
            ServerWorld dreams = DreamWorld.world(server);
            BlockPos o = DreamWorld.origin(DreamerState.of(viewer).plot);
            // the things of the drift, by where they hang: one block of each
            java.util.List<BlockPos> things = new java.util.ArrayList<>();
            for (BlockPos q : com.windykindy49.dreamrift.core.Drifts.LAST) {
                if (things.stream().noneMatch(k -> k.getSquaredDistance(q) < 49.0)) {
                    things.add(q);
                }
            }
            viewer.changeGameMode(GameMode.CREATIVE);
            fly();
            if (shot == 0 || things.isEmpty()) {
                // from over the bed, looking up and out at what hangs over the dream
                lookAt(dreams, new net.minecraft.util.math.Vec3d(o.getX() + 0.5, o.getY() + 4.0, o.getZ() + 0.5),
                    things.isEmpty() ? new net.minecraft.util.math.Vec3d(o.getX() + 10.0, o.getY() + 12.0, o.getZ()) : net.minecraft.util.math.Vec3d.ofCenter(things.get(0)));
            } else if (shot == 6) {
                // the whole of it, from far out and high
                lookAt(dreams, new net.minecraft.util.math.Vec3d(o.getX() + 46.0, o.getY() + 26.0, o.getZ() + 46.0), new net.minecraft.util.math.Vec3d(o.getX() + 0.5, o.getY() + 2.0, o.getZ() + 0.5));
            } else {
                BlockPos thing = things.get((shot - 1) % things.size());
                lookAt(dreams, new net.minecraft.util.math.Vec3d(thing.getX() + 5.5, thing.getY() + 1.0, thing.getZ() + 4.5), net.minecraft.util.math.Vec3d.ofCenter(thing));
            }
            fly();
            Dreamrift.LOG.info("GALLERY drift shot " + shot + " of " + things.size() + " things");
        }
    }

    /** A dream out of the Sandman's sack, run: where one comes to, the arc of islands, what stands on them, the chest, the stage of the nightmare; and the board of a quiet backwater. */
    private static void trials(MinecraftServer server, ServerWorld w) {
        final int T0 = 36700, EACH = 160;
        if (t < T0) {
            return;
        }
        if (t == T0) {
            if (SleepManager.isAsleep(viewer)) {
                SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            viewer.clearStatusEffects();
            viewer.changeGameMode(GameMode.SURVIVAL);
            viewer.getInventory().clear();
            viewer.teleport(w, 40.5, Y, 40.5, 0.0F, 0.0F);
            w.setTimeOfDay(18000L);
            com.windykindy49.dreamrift.core.Nightmares.quiet = true;
            // (the eleventh of his dreams: three islands and two rules)
            com.windykindy49.dreamrift.core.Trials.Trial trial = com.windykindy49.dreamrift.core.Trials.sandman(server, 11);
            DreamerState.of(viewer).memory.putString(com.windykindy49.dreamrift.core.Trials.PENDING, trial.id.toString());
            Dreamrift.LOG.info("GALLERY trial: islands " + trial.isles.size() + ", rules " + trial.rules);
        }
        if (t == T0 + 20) {
            Dreamrift.LOG.info("GALLERY trial: asleep " + SleepManager.fallAsleep(viewer, false) + ", in a trial " + com.windykindy49.dreamrift.core.Trials.running(DreamerState.of(viewer)));
        }
        if (t >= T0 + 120 && t <= T0 + 120 + 5 * EACH && (t - T0 - 120) % EACH == 0 && SleepManager.isDreaming(viewer)) {
            int shot = (t - T0 - 120) / EACH;
            ServerWorld dreams = DreamWorld.world(server);
            BlockPos o = DreamWorld.origin(DreamerState.of(viewer).plot);
            net.minecraft.util.math.Vec3d[] isle = new net.minecraft.util.math.Vec3d[3];
            for (int k = 0; k < 3; k++) {
                isle[k] = net.minecraft.util.math.Vec3d.ofBottomCenter(com.windykindy49.dreamrift.core.Trials.isleAt(o, k));
            }
            net.minecraft.util.math.Vec3d pad = net.minecraft.util.math.Vec3d.ofBottomCenter(o);
            viewer.changeGameMode(GameMode.CREATIVE);
            fly();
            switch (shot) {
                // as one comes to oneself: the path leading off to the first island
                case 0 -> lookAt(dreams, pad.add(-2.0, 1.0, -1.0), isle[0].add(0.0, 1.0, 0.0));
                // the whole arc from high up and outside it
                case 1 -> lookAt(dreams, pad.add(34.0, 30.0, -22.0), pad.add(16.0, 0.0, 14.0));
                // the first island, from the path
                case 2 -> lookAt(dreams, isle[0].add(-9.0, 4.0, -3.0), isle[0].add(0.0, 1.0, 0.0));
                // the second
                case 3 -> lookAt(dreams, isle[1].add(4.0, 5.0, -9.0), isle[1].add(0.0, 1.0, 0.0));
                // the last, with its chest
                case 4 -> lookAt(dreams, isle[2].add(9.0, 4.0, -4.0), isle[2].add(0.0, 1.0, 0.0));
                // and the stage of the nightmare, west of where one comes to
                default -> lookAt(dreams, pad.add(-8.0, 5.0, 6.0), pad.add(-31.0, 1.0, 0.0));
            }
            fly();
            Dreamrift.LOG.info("GALLERY trial shot " + shot);
        }
        // the board of a quiet backwater
        final int T1 = T0 + 120 + 6 * EACH;
        if (t == T1) {
            if (SleepManager.isAsleep(viewer)) {
                SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            viewer.clearStatusEffects();
            viewer.changeGameMode(GameMode.CREATIVE);
        }
        if (t == T1 + 20 || t == T1 + 20 + EACH || t == T1 + 20 + 2 * EACH) {
            ServerWorld plane = com.windykindy49.dreamrift.plane.Plane.world(server);
            com.windykindy49.dreamrift.plane.PlaneField.Backwater best = null;
            for (com.windykindy49.dreamrift.plane.PlaneField.Backwater pool : com.windykindy49.dreamrift.plane.PlaneField.backwaters(-900, -900, 900, 900)) {
                if (best == null || Math.hypot(pool.x(), pool.z()) < Math.hypot(best.x(), best.z())) {
                    best = pool;
                }
            }
            if (best != null) {
                net.minecraft.util.math.Vec3d board = net.minecraft.util.math.Vec3d.ofBottomCenter(com.windykindy49.dreamrift.core.Trials.boardOf(best));
                fly();
                if (t == T1 + 20) {
                    lookAt(plane, board.add(0.5, 0.2, -3.5), board.add(0.0, 0.7, 0.0));
                } else if (t == T1 + 20 + EACH) {
                    lookAt(plane, board.add(-6.0, 2.5, -9.0), board.add(0.0, 0.5, 0.0));
                } else {
                    lookAt(plane, board.add(14.0, 12.0, 16.0), board);
                }
                fly();
                Dreamrift.LOG.info("GALLERY board of the backwater at " + best.x() + ", " + best.z() + ": " + plane.getBlockState(com.windykindy49.dreamrift.core.Trials.boardOf(best)));
            }
        }
    }

    private static com.windykindy49.dreamrift.plane.PlaneField.Tear wideTear, narrowTear;

    private static net.minecraft.util.math.Vec3d over(com.windykindy49.dreamrift.plane.PlaneField.Tear t, double along, double across, double up) {
        double[] s = t.spot(along, across);
        return new net.minecraft.util.math.Vec3d(s[0], com.windykindy49.dreamrift.plane.PlaneField.level((int)Math.floor(t.x()), (int)Math.floor(t.z())) + 1.0 + up, s[1]);
    }

    /** The middle of the islet of an event of the day in the viewer's dream, found by what its floor is made of. */
    private static net.minecraft.util.math.Vec3d isletOf(MinecraftServer server, net.minecraft.block.Block floor) {
        ServerWorld dreams = DreamWorld.world(server);
        BlockPos o = DreamWorld.origin(DreamerState.of(viewer).plot);
        double x = 0.0, z = 0.0;
        int n = 0;
        for (BlockPos q : BlockPos.iterate(o.add(-34, -1, -34), o.add(34, -1, 34))) {
            if (dreams.getBlockState(q).isOf(floor)) {
                x += q.getX() + 0.5;
                z += q.getZ() + 0.5;
                n++;
            }
        }
        return n < 20 ? null : new net.minecraft.util.math.Vec3d(x / n, o.getY(), z / n);
    }

    private static void nightOf(MinecraftServer server, ServerWorld w, String... events) {
        if (SleepManager.isAsleep(viewer)) {
            SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
        }
        viewer.clearStatusEffects();
        viewer.changeGameMode(GameMode.SURVIVAL);
        viewer.teleport(w, 40.5, Y, 40.5, 0.0F, 0.0F);
        w.setTimeOfDay(18000L);
        com.windykindy49.dreamrift.core.Nightmares.quiet = true;
        DreamerState.of(viewer).diary.clear();
        for (String id : events) {
            com.windykindy49.dreamrift.core.DayDiary.note(viewer, com.windykindy49.dreamrift.core.DiaryEvents.TYPE, id, 50);
        }
    }

    /** The upper reaches as a new world has them: a wide tear and a narrow one, who crosses them how; and the islets of the events of the day that are described by data (0.28). */
    private static void upper(MinecraftServer server, ServerWorld w) {
        final int T0 = 38300, EACH = 160;
        if (t < T0) {
            return;
        }
        ServerWorld plane = com.windykindy49.dreamrift.plane.Plane.world(server);
        if (t == T0) {
            if (SleepManager.isAsleep(viewer)) {
                SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            viewer.clearStatusEffects();
            viewer.changeGameMode(GameMode.CREATIVE);
            for (com.windykindy49.dreamrift.plane.PlaneField.Tear tear : com.windykindy49.dreamrift.plane.PlaneField.tears(3300, -1200, 5400, 1200)) {
                // (one where the stream is broad, that the thinning shows)
                double broad = com.windykindy49.dreamrift.plane.PlaneField.width(tear.x() + tear.ax() * 16.0, tear.z() + tear.az() * 16.0);
                if (tear.wide() && (wideTear == null || broad > com.windykindy49.dreamrift.plane.PlaneField.width(wideTear.x() + wideTear.ax() * 16.0, wideTear.z() + wideTear.az() * 16.0))) {
                    wideTear = tear;
                }
                if (!tear.wide() && (narrowTear == null || broad > com.windykindy49.dreamrift.plane.PlaneField.width(narrowTear.x() + narrowTear.ax() * 16.0, narrowTear.z() + narrowTear.az() * 16.0))) {
                    narrowTear = tear;
                }
            }
            Dreamrift.LOG.info("GALLERY upper reaches: torn " + com.windykindy49.dreamrift.plane.PlaneField.torn + ", the wide tear " + wideTear + ", the narrow one " + narrowTear);
            if (wideTear != null) {
                fly();
                lookAt(plane, over(wideTear, 0.0, 16.0, 14.0), over(wideTear, 0.0, 0.0, 0.0));
                fly();
            }
        }
        if (wideTear != null && narrowTear != null && t >= T0 + 140 && t < T0 + 140 + 6 * EACH && (t - T0 - 140) % EACH == 0) {
            int shot = (t - T0 - 140) / EACH;
            fly();
            switch (shot) {
                // the wide tear from the side and above: the stream thins to a tongue on either hand
                case 0 -> lookAt(plane, over(wideTear, 0.0, 15.0, 13.0), over(wideTear, 0.0, 0.0, 0.0));
                // and from over the stream, looking along it across the gap
                case 1 -> lookAt(plane, over(wideTear, -(wideTear.half() + 12.0), 0.0, 6.0), over(wideTear, wideTear.half() + 3.0, 0.0, 0.0));
                // a passer-by walks on over it
                case 2 -> {
                    double[] from = wideTear.spot(-(wideTear.half() + 2.0), 0.0);
                    BlockPos on = com.windykindy49.dreamrift.plane.PlaneField.nearestStream((int)Math.floor(from[0]), (int)Math.floor(from[1]), 6);
                    if (on != null) {
                        com.windykindy49.dreamrift.entity.PasserbyEntity walker = ModEntities.PASSERBY.create(plane);
                        walker.refreshPositionAndAngles(on.getX() + 0.5, on.getY() + 1.0, on.getZ() + 0.5, 0.0F, 0.0F);
                        plane.spawnEntity(walker);
                    }
                    lookAt(plane, over(wideTear, -1.0, 9.0, 3.0), over(wideTear, -1.0, 0.0, 0.5));
                }
                // the narrow tear from the side
                case 3 -> lookAt(plane, over(narrowTear, 0.0, 9.0, 7.0), over(narrowTear, 0.0, 0.0, 0.0));
                // and standing on the stream before it
                case 4 -> lookAt(plane, over(narrowTear, -(narrowTear.half() + 7.0), 0.0, 1.2), over(narrowTear, narrowTear.half() + 4.0, 0.0, 0.0));
                // the threads of light that hang from the edges, from below the wide one
                default -> lookAt(plane, over(wideTear, -(wideTear.half() + 3.0), 8.0, -5.0), over(wideTear, -(wideTear.half() + 3.0), 0.0, 0.0));
            }
            fly();
            Dreamrift.LOG.info("GALLERY upper reaches shot " + shot);
        }
        // the islets of the events of the day that are described by data: three in one night, two in the next
        final int T1 = T0 + 140 + 6 * EACH;
        if (t == T1) {
            nightOf(server, w, "dreamrift:spawner", "dreamrift:shrieker", "dreamrift:bastion");
        }
        if (t == T1 + 20) {
            viewer.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            Dreamrift.LOG.info("GALLERY diary data: asleep " + SleepManager.fallAsleep(viewer, false));
        }
        if (t >= T1 + 120 && t < T1 + 120 + 4 * EACH && (t - T1 - 120) % EACH == 0 && SleepManager.isDreaming(viewer)) {
            int shot = (t - T1 - 120) / EACH;
            ServerWorld dreams = DreamWorld.world(server);
            net.minecraft.util.math.Vec3d pad = net.minecraft.util.math.Vec3d.ofBottomCenter(DreamWorld.origin(DreamerState.of(viewer).plot));
            net.minecraft.util.math.Vec3d isle = isletOf(server, shot == 1 ? Blocks.MOSSY_COBBLESTONE : shot == 2 ? Blocks.SCULK : Blocks.POLISHED_BLACKSTONE_BRICKS);
            viewer.changeGameMode(GameMode.CREATIVE);
            fly();
            if (shot == 0 || isle == null) {
                lookAt(dreams, pad.add(0.0, 34.0, -30.0), pad.add(0.0, 0.0, 4.0));
            } else {
                net.minecraft.util.math.Vec3d out = isle.subtract(pad).normalize();
                lookAt(dreams, isle.subtract(out.multiply(10.0)).add(-out.z * 3.0, 4.5, out.x * 3.0), isle.add(0.0, 1.0, 0.0));
            }
            fly();
            Dreamrift.LOG.info("GALLERY diary data shot " + shot + " islet " + isle);
        }
        final int T2 = T1 + 120 + 4 * EACH;
        if (t == T2) {
            nightOf(server, w, "dreamrift:stronghold", "dreamrift:witch");
        }
        if (t == T2 + 40) {
            viewer.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            Dreamrift.LOG.info("GALLERY diary data: asleep again " + SleepManager.fallAsleep(viewer, false));
        }
        if (t >= T2 + 140 && t < T2 + 140 + 2 * EACH && (t - T2 - 140) % EACH == 0 && SleepManager.isDreaming(viewer)) {
            int shot = (t - T2 - 140) / EACH;
            ServerWorld dreams = DreamWorld.world(server);
            net.minecraft.util.math.Vec3d pad = net.minecraft.util.math.Vec3d.ofBottomCenter(DreamWorld.origin(DreamerState.of(viewer).plot));
            net.minecraft.util.math.Vec3d isle = isletOf(server, shot == 0 ? Blocks.STONE_BRICKS : Blocks.MUD);
            viewer.changeGameMode(GameMode.CREATIVE);
            fly();
            if (isle != null) {
                net.minecraft.util.math.Vec3d out = isle.subtract(pad).normalize();
                lookAt(dreams, isle.subtract(out.multiply(shot == 0 ? 10.0 : 7.5)).add(-out.z * 3.0, 4.0, out.x * 3.0), isle.add(0.0, 1.0, 0.0));
            }
            fly();
            Dreamrift.LOG.info("GALLERY diary data second night shot " + shot + " islet " + isle);
        }
    }

    private static void fly() {
        if (SleepManager.isDreaming(viewer)) {
            // the one who takes the pictures is not bound by how long a dreamer can fly
            DreamerState.of(viewer).freeFlight = true;
        }
        viewer.getAbilities().allowFlying = true;
        viewer.getAbilities().flying = true;
        viewer.sendAbilitiesUpdate();
    }

    private static void land() {
        viewer.getAbilities().flying = false;
        viewer.sendAbilitiesUpdate();
    }

    private static void dreamOf(ServerWorld w, EntityType<? extends MobEntity> type, double x) {
        MobEntity host = type.create(w);
        still(w, host, x, Y, 0.5, 0.0F);
        com.windykindy49.dreamrift.core.Slumber.sleep(host, 6000);
        viewer.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
        viewer.teleport(w, x + 1.5, Y, 0.5, 0.0F, 0.0F);
        boolean ok = SleepManager.fallAsleep(viewer, false, host);
        Dreamrift.LOG.info("GALLERY dream of " + type + ": " + ok);
    }
}
