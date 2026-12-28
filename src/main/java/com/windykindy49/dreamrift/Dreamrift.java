package com.windykindy49.dreamrift;

import com.windykindy49.dreamrift.core.DayDiary;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.TimeRules;
import com.windykindy49.dreamrift.core.Visits;
import com.windykindy49.dreamrift.net.Net;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModSounds;
import com.windykindy49.dreamrift.world.ModWorldgen;
import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Dreamrift implements ModInitializer {
    public static final String ID = "dreamrift";
    public static final Logger LOG = LoggerFactory.getLogger("Dreamrift");

    public static Identifier id(String path) {
        return new Identifier(ID, path);
    }

    @Override
    public void onInitialize() {
        ModSounds.init();
        ModEffects.init();
        ModBlocks.init();
        ModItems.init();
        ModEntities.init();
        com.windykindy49.dreamrift.registry.ModBlockEntities.init();
        com.windykindy49.dreamrift.registry.ModPotions.init();
        ModWorldgen.init();
        com.windykindy49.dreamrift.core.Remembered.init();
        com.windykindy49.dreamrift.core.WeakRaid.init();
        com.windykindy49.dreamrift.core.Numbers.init();
        Net.initServer();
        com.windykindy49.dreamrift.core.MobDreams.init();
        SleepManager.init();
        com.windykindy49.dreamrift.core.Edge.init();
        com.windykindy49.dreamrift.core.Slumber.init();
        com.windykindy49.dreamrift.core.NightSpawns.init();
        TimeRules.init();
        com.windykindy49.dreamrift.core.BorrowedNight.init();
        com.windykindy49.dreamrift.guard.Still.init();
        com.windykindy49.dreamrift.guard.Foes.init();
        com.windykindy49.dreamrift.core.Fright.init();
        com.windykindy49.dreamrift.guard.Muster.init();
        com.windykindy49.dreamrift.guard.Mind.init();
        Visits.init();
        DayDiary.init();
        com.windykindy49.dreamrift.core.DiaryEvents.init();
        com.windykindy49.dreamrift.core.Sonnik.init();
        com.windykindy49.dreamrift.core.Deeds.init();
        com.windykindy49.dreamrift.core.Compat.init();
        com.windykindy49.dreamrift.core.Nightmares.init();
        com.windykindy49.dreamrift.core.Gifts.init();
        com.windykindy49.dreamrift.core.Outlines.init();
        com.windykindy49.dreamrift.core.Healing.init();
        com.windykindy49.dreamrift.core.Seepage.init();
        com.windykindy49.dreamrift.core.Places.init();
        com.windykindy49.dreamrift.core.DreamLife.init();
        com.windykindy49.dreamrift.core.Wonders.init();
        com.windykindy49.dreamrift.core.Highlights.init();
        com.windykindy49.dreamrift.core.PlaceDreams.init();
        com.windykindy49.dreamrift.core.GreatDreams.init();
        com.windykindy49.dreamrift.core.Crypt.init();
        net.minecraft.registry.Registry.register(net.minecraft.registry.Registries.CHUNK_GENERATOR, id("plane"), com.windykindy49.dreamrift.plane.PlaneChunkGenerator.CODEC);
        net.minecraft.registry.Registry.register(net.minecraft.registry.Registries.RECIPE_SERIALIZER, id("needle_threading"), com.windykindy49.dreamrift.item.NeedleItems.Threading.SERIALIZER);
        com.windykindy49.dreamrift.plane.Plane.init();
        com.windykindy49.dreamrift.plane.PlaneLife.init();
        com.windykindy49.dreamrift.core.Rules.init();
        com.windykindy49.dreamrift.core.PlayerDreams.init();
        com.windykindy49.dreamrift.core.Gaze.init();
        com.windykindy49.dreamrift.plane.Echoes.init();
        com.windykindy49.dreamrift.plane.Rapids.init();
        com.windykindy49.dreamrift.core.Onirite.init();
        com.windykindy49.dreamrift.forge.Forge.init();
        com.windykindy49.dreamrift.forge.ForgeEffects.init();
        com.windykindy49.dreamrift.plane.Nights.init();
        com.windykindy49.dreamrift.plane.Fair.init();
        com.windykindy49.dreamrift.plane.Ruins.init();
        com.windykindy49.dreamrift.core.Garden.init();
        com.windykindy49.dreamrift.core.Stars.init();
        com.windykindy49.dreamrift.core.Companions.init();
        com.windykindy49.dreamrift.core.Uninvited.init();
        com.windykindy49.dreamrift.core.Figures.init();
        com.windykindy49.dreamrift.core.Invasion.init();
        com.windykindy49.dreamrift.core.Inner.init();
        com.windykindy49.dreamrift.plane.Doubles.init();
        com.windykindy49.dreamrift.plane.Nest.init();
        com.windykindy49.dreamrift.plane.NestRun.init();
        com.windykindy49.dreamrift.item.EaterItems.init();
        com.windykindy49.dreamrift.plane.Anchor.init();
        com.windykindy49.dreamrift.core.Trials.init();
        com.windykindy49.dreamrift.plane.Source.init();
        com.windykindy49.dreamrift.plane.Maze.init();
        com.windykindy49.dreamrift.core.FirstDreamer.init();
        com.windykindy49.dreamrift.plane.FirstDream.init();
        com.windykindy49.dreamrift.hotel.Hotel.init();
        com.windykindy49.dreamrift.waking.Waking.init();
        com.windykindy49.dreamrift.quiet.Quiet.init();
        com.windykindy49.dreamrift.bed.Bed.init();
        com.windykindy49.dreamrift.guard.watch.Watch.init();
        com.windykindy49.dreamrift.guard.strange.Strange.init();
        net.minecraft.registry.Registry.register(net.minecraft.registry.Registries.RECIPE_SERIALIZER, id("moon_notch"), com.windykindy49.dreamrift.forge.MoonNotchRecipe.SERIALIZER);
        net.minecraft.registry.Registry.register(net.minecraft.registry.Registries.RECIPE_SERIALIZER, id("keeps_trophy"), com.windykindy49.dreamrift.item.KeepsTrophyRecipe.SERIALIZER);
        net.minecraft.registry.Registry.register(net.minecraft.registry.Registries.RECIPE_SERIALIZER, id("setting"), com.windykindy49.dreamrift.item.OniriteItems.Setting.SERIALIZER);
        com.windykindy49.dreamrift.deep.Deep.init();
        com.windykindy49.dreamrift.guard.night.NightGuards.init();
        com.windykindy49.dreamrift.guard.shade.ShadeGuards.init();
        com.windykindy49.dreamrift.guard.kept.KeptThings.init();
        com.windykindy49.dreamrift.core.Burning.init();
        if (System.getProperty("dreamrift.selftest") != null) {
            try {
                Class.forName("com.windykindy49.dreamrift.DevSelfTest").getMethod("init").invoke(null);
            } catch (ReflectiveOperationException e) {
                LOG.warn("self-test asked for but not in this build");
            }
        }
        LOG.info("Dreamrift loaded.");
    }
}
