package com.windykindy49.dreamrift;

import com.windykindy49.dreamrift.client.ClientDream;
import com.windykindy49.dreamrift.client.DreamSky;
import com.windykindy49.dreamrift.client.GlowParticle;
import com.windykindy49.dreamrift.client.Hud;
import com.windykindy49.dreamrift.client.model.DreamMothModel;
import com.windykindy49.dreamrift.client.model.DrowserModel;
import com.windykindy49.dreamrift.client.model.SleeplessModel;
import com.windykindy49.dreamrift.client.render.DreamMoteRenderer;
import com.windykindy49.dreamrift.client.render.MobRenderers;
import com.windykindy49.dreamrift.client.render.ShadeRenderer;
import com.windykindy49.dreamrift.client.render.SleepingBodyRenderer;
import com.windykindy49.dreamrift.item.DreamVialItem;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.item.ModelPredicateProviderRegistry;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.FlyingItemEntityRenderer;

public final class DreamriftClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getTranslucent(), ModBlocks.DREAM_GLAZE, ModBlocks.DREAM_STILL, ModBlocks.NIGHTMARE_TRACE);
        com.windykindy49.dreamrift.client.render.StationRenderers.register();
        com.windykindy49.dreamrift.client.model.Worn.register();
        net.minecraft.client.render.block.entity.BlockEntityRendererFactories.register(com.windykindy49.dreamrift.registry.ModBlockEntities.STATION, com.windykindy49.dreamrift.client.render.StationRenderers.Moving::new);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), ModBlocks.DREAMER_HEADBOARD, ModBlocks.MOTH_LANTERN, ModBlocks.SLEEP_HOURGLASS,
            ModBlocks.ALARM_CLOCK, ModBlocks.CLOUD_WOOL, ModBlocks.SPINNING_WHEEL, ModBlocks.MOON_BASIN, ModBlocks.INTERPRETER_TABLE, ModBlocks.DREAM_MOBILE,
            ModBlocks.SLEEP_INCENSE, ModBlocks.SLEEP_TRAP, ModBlocks.MUSIC_BOX, ModBlocks.NIGHT_LIGHT, ModBlocks.WIND_CHIMES, ModBlocks.BED_LEASH, ModBlocks.SLEEP_GRASS,
            ModBlocks.DREAM_FLAME);
        net.minecraft.client.gui.screen.ingame.HandledScreens.register(com.windykindy49.dreamrift.registry.ModBlockEntities.STATION_SCREEN, com.windykindy49.dreamrift.client.StationScreen::new);
        EntityModelLayerRegistry.registerModelLayer(com.windykindy49.dreamrift.client.model.NightmareModel.LAYER, com.windykindy49.dreamrift.client.model.NightmareModel::texturedModelData);
        EntityRendererRegistry.register(ModEntities.NIGHTMARE, com.windykindy49.dreamrift.client.render.NightmareRenderers.Nightmare::new);
        EntityRendererRegistry.register(ModEntities.NIGHTMARE_PROP, com.windykindy49.dreamrift.client.render.NightmareRenderers.Prop::new);
        EntityRendererRegistry.register(ModEntities.SLEEPWALKER, MobRenderers.Sleepwalker::new);
        EntityRendererRegistry.register(ModEntities.RIFT, com.windykindy49.dreamrift.client.render.RiftRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(com.windykindy49.dreamrift.client.model.WandererModel.LAYER, com.windykindy49.dreamrift.client.model.WandererModel::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(com.windykindy49.dreamrift.client.model.GreatNightmareModel.LAYER, com.windykindy49.dreamrift.client.model.GreatNightmareModel::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(com.windykindy49.dreamrift.client.model.EaterModel.LAYER, com.windykindy49.dreamrift.client.model.EaterModel::texturedModelData);
        EntityRendererRegistry.register(ModEntities.DREAM_EATER, com.windykindy49.dreamrift.client.render.PlaneRenderers.Eater::new);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), ModBlocks.OFFERING_BOWL, ModBlocks.EATER_TROPHY);
        EntityModelLayerRegistry.registerModelLayer(com.windykindy49.dreamrift.client.model.SkyWhaleModel.LAYER, com.windykindy49.dreamrift.client.model.SkyWhaleModel::texturedModelData);
        EntityRendererRegistry.register(ModEntities.DREAM_FIREFLY, com.windykindy49.dreamrift.client.render.PlaneRenderers.Firefly::new);
        EntityRendererRegistry.register(ModEntities.PASSERBY, com.windykindy49.dreamrift.client.render.PlaneRenderers.Passerby::new);
        EntityRendererRegistry.register(ModEntities.WANDERING_NIGHTMARE, com.windykindy49.dreamrift.client.render.PlaneRenderers.Wanderer::new);
        EntityRendererRegistry.register(ModEntities.SKY_WHALE, com.windykindy49.dreamrift.client.render.PlaneRenderers.Whale::new);
        EntityRendererRegistry.register(ModEntities.LOST_DREAM, com.windykindy49.dreamrift.client.render.PlaneRenderers.LostDream::new);
        EntityModelLayerRegistry.registerModelLayer(com.windykindy49.dreamrift.client.render.DreamersRenderers.Doll.LAYER, com.windykindy49.dreamrift.client.render.DreamersRenderers.Doll::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(com.windykindy49.dreamrift.client.model.Figures.Woven.LAYER, com.windykindy49.dreamrift.client.model.Figures.Woven::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(com.windykindy49.dreamrift.client.model.Figures.Sleepwalker.LAYER, com.windykindy49.dreamrift.client.model.Figures.Sleepwalker::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(com.windykindy49.dreamrift.client.model.Figures.Guard.LAYER, com.windykindy49.dreamrift.client.model.Figures.Guard::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(com.windykindy49.dreamrift.client.model.Figures.Intruder.LAYER, com.windykindy49.dreamrift.client.model.Figures.Intruder::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(com.windykindy49.dreamrift.client.model.Figures.Elder.LAYER, com.windykindy49.dreamrift.client.model.Figures.Elder::texturedModelData);
        EntityRendererRegistry.register(ModEntities.WOVEN_GUARDIAN, com.windykindy49.dreamrift.client.render.DreamersRenderers.Woven::new);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), ModBlocks.DREAM_SNARE, ModBlocks.DREAM_LOOP, ModBlocks.GUARDIAN_POST, ModBlocks.DREAM_LOOM, ModBlocks.FALSE_FLOOR);
        EntityRendererRegistry.register(ModEntities.MEMORY_SHARD, com.windykindy49.dreamrift.client.render.DreamersRenderers.Shard::new);
        EntityRendererRegistry.register(ModEntities.ECHO, com.windykindy49.dreamrift.client.render.DreamersRenderers.Echo::new);
        EntityRendererRegistry.register(ModEntities.RAG_GUARDIAN, com.windykindy49.dreamrift.client.render.DreamersRenderers.Guardian::new);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), ModBlocks.DREAM_CATCHER, ModBlocks.WATCH_MIRROR, ModBlocks.RAG_GUARDIAN);
        // the needle of the moon compass turns like any compass needle, to where the item has been told to point
        ModelPredicateProviderRegistry.register(ModItems.MOON_COMPASS, new net.minecraft.util.Identifier("angle"), new net.minecraft.client.item.CompassAnglePredicateProvider((world, stack, entity) -> {
            net.minecraft.util.math.BlockPos to = com.windykindy49.dreamrift.item.DreamItems.MoonCompass.target(stack);
            return to == null ? null : net.minecraft.util.math.GlobalPos.create(world.getRegistryKey(), to);
        }));
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getTranslucent(), ModBlocks.MOON_GLASS, ModBlocks.SHIFTING_BRICK);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getTranslucent(), ModBlocks.BAD_NAIL, ModBlocks.MIDNIGHT_NAIL, ModBlocks.EATER_NAIL, ModBlocks.SLEEPLESS_NAIL, ModBlocks.PIN_NAIL, ModBlocks.DOUBLE_NAIL, ModBlocks.THIRTEENTH_NAIL, ModBlocks.COCKEREL_NAIL);
        com.windykindy49.dreamrift.client.render.PendulumRenderer.register();
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), ModBlocks.MANAGER_TROPHY, ModBlocks.BOGEY_TROPHY, ModBlocks.DOUBLE_TROPHY);
        com.windykindy49.dreamrift.client.MoonThread.init();
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.SLEEP_LEAVES, RenderLayer.getCutoutMipped());
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), ModBlocks.SLEEP_SAPLING, ModBlocks.RAIN_WELL);
        EntityModelLayerRegistry.registerModelLayer(com.windykindy49.dreamrift.client.model.TerrorModel.LAYER, com.windykindy49.dreamrift.client.model.TerrorModel::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(com.windykindy49.dreamrift.client.model.SandmanModel.LAYER, com.windykindy49.dreamrift.client.model.SandmanModel::texturedModelData);
        EntityRendererRegistry.register(ModEntities.NIGHT_TERROR, com.windykindy49.dreamrift.client.render.CryptRenderers.Terror::new);
        EntityRendererRegistry.register(ModEntities.TERROR_SHADOW, com.windykindy49.dreamrift.client.render.CryptRenderers.Shadow::new);
        EntityRendererRegistry.register(ModEntities.SANDMAN, com.windykindy49.dreamrift.client.render.CryptRenderers.Sandman::new);
        EntityRendererRegistry.register(ModEntities.CRYPT_GUARD, com.windykindy49.dreamrift.client.render.CryptRenderers.Guard::new);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), ModBlocks.VIGIL_BRAZIER, ModBlocks.BLACK_ALTAR, ModBlocks.TERROR_TROPHY);
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.DREAM_GAP, RenderLayer.getTranslucent());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.NIGHT_CANDLE, RenderLayer.getCutout());
        EntityRendererRegistry.register(ModEntities.SLEEPY_DART, com.windykindy49.dreamrift.client.render.NightmareRenderers.Dart::new);

        // the things made for the plane and of onirite
        EntityModelLayerRegistry.registerModelLayer(com.windykindy49.dreamrift.client.render.ToolRenderers.Raft.MODEL, com.windykindy49.dreamrift.client.render.ToolRenderers.Raft::texturedModelData);
        EntityRendererRegistry.register(ModEntities.CHALK_MARK, com.windykindy49.dreamrift.client.render.ToolRenderers.Chalk::new);
        EntityRendererRegistry.register(ModEntities.BOTTLE, com.windykindy49.dreamrift.client.render.ToolRenderers.Bottle::new);
        ModelPredicateProviderRegistry.register(ModItems.SONNIK, Dreamrift.id("ribbon"), (stack, world, entity, seed) -> stack.hasNbt() && stack.getNbt().getBoolean(com.windykindy49.dreamrift.core.Sonnik.RIBBON) ? 1.0F : 0.0F);
        com.windykindy49.dreamrift.client.Sheet.init();
        ModelPredicateProviderRegistry.register(ModItems.DREAM_FLASK, Dreamrift.id("full"),
            (stack, world, entity, seed) -> com.windykindy49.dreamrift.item.DreamFlaskItem.trial(stack) != null ? 1.0F : 0.0F);
        ModelPredicateProviderRegistry.register(ModItems.VIGIL_LANTERN, Dreamrift.id("lit"),
            (stack, world, entity, seed) -> com.windykindy49.dreamrift.item.MidnightItems.lit(stack) ? 1.0F : 0.0F);
        ModelPredicateProviderRegistry.register(ModItems.LETTER_BOTTLE, Dreamrift.id("written"),
            (stack, world, entity, seed) -> com.windykindy49.dreamrift.item.LetterBottleItem.written(stack) ? 1.0F : 0.0F);
        EntityRendererRegistry.register(ModEntities.WONDER_SWING, com.windykindy49.dreamrift.client.render.SwingRenderer::new);
        EntityRendererRegistry.register(ModEntities.DREAM_BOBBER, com.windykindy49.dreamrift.client.render.ToolRenderers.Bobber::new);
        EntityRendererRegistry.register(ModEntities.RAFT, com.windykindy49.dreamrift.client.render.ToolRenderers.Raft::new);
        net.minecraft.client.render.block.entity.BlockEntityRendererFactories.register(com.windykindy49.dreamrift.registry.ModBlockEntities.DREAM_GLOBE, com.windykindy49.dreamrift.client.render.ToolRenderers.Globe::new);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getTranslucent(), ModBlocks.HIDDEN_GLAZE, ModBlocks.MOON_BRIDGE, ModBlocks.DREAM_GLOBE);
        net.minecraft.client.render.block.entity.BlockEntityRendererFactories.register(com.windykindy49.dreamrift.registry.ModBlockEntities.LIGHTHOUSE_LAMP, com.windykindy49.dreamrift.client.render.ToolRenderers.Lamp::new);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getTranslucent(), ModBlocks.MIRROR_WATER, ModBlocks.LIGHTHOUSE_LAMP);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), ModBlocks.LOST_HEAP, ModBlocks.LIGHTHOUSE_HEARTH);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), ModBlocks.RIDDLE_DOOR);
        com.windykindy49.dreamrift.client.OreGlint.init();
        com.windykindy49.dreamrift.client.SourceVeil.init();
        EntityModelLayerRegistry.registerModelLayer(com.windykindy49.dreamrift.client.model.CloudSheepModel.LAYER, com.windykindy49.dreamrift.client.model.CloudSheepModel::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(com.windykindy49.dreamrift.client.model.CollarModel.LAYER, com.windykindy49.dreamrift.client.model.CollarModel::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(com.windykindy49.dreamrift.client.model.NightmarelingModel.LAYER, com.windykindy49.dreamrift.client.model.NightmarelingModel::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(com.windykindy49.dreamrift.client.model.WhaleCalfModel.LAYER, com.windykindy49.dreamrift.client.model.WhaleCalfModel::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(com.windykindy49.dreamrift.client.model.FireflyModel.LAYER, com.windykindy49.dreamrift.client.model.FireflyModel::texturedModelData);
        EntityRendererRegistry.register(ModEntities.COMPANION, com.windykindy49.dreamrift.client.render.CompanionRenderer::new);
        EntityRendererRegistry.register(ModEntities.UNINVITED, com.windykindy49.dreamrift.client.render.GuestRenderers.Uninvited::new);
        EntityRendererRegistry.register(ModEntities.FIGURE, com.windykindy49.dreamrift.client.render.GuestRenderers.Figure::new);
        EntityRendererRegistry.register(ModEntities.DOUBLE, com.windykindy49.dreamrift.client.render.GuestRenderers.Figure::new);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), ModBlocks.MEMORY_SEAM, ModBlocks.MEMORY_HEART, ModBlocks.FIRST_LECTERN);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getTranslucent(), ModBlocks.FIRST_DREAM);
        EntityRendererRegistry.register(ModEntities.FIRST_DREAMER, com.windykindy49.dreamrift.client.render.FirstDreamerRenderer::new);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), ModBlocks.DREAMER_WORKBENCH, ModBlocks.WAYPOST, ModBlocks.RAPIDS_GATE, ModBlocks.RAPIDS_CHEST, ModBlocks.MEMORY_PIN, ModBlocks.TWIN_CHEST);
        net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback.EVENT.register((stack, context, lines) -> {
            if (com.windykindy49.dreamrift.core.Onirite.isSet(stack)) {
                net.minecraft.nbt.NbtCompound tag = stack.getNbt().getCompound(com.windykindy49.dreamrift.core.Onirite.SETTING);
                lines.add(1, tag.contains("Name") ? net.minecraft.text.Text.translatable("item.dreamrift.setting.of", tag.getString("Name")).formatted(net.minecraft.util.Formatting.AQUA)
                    : net.minecraft.text.Text.translatable("item.dreamrift.setting").formatted(net.minecraft.util.Formatting.AQUA));
            }
        });

        // the oniric forge: its screen, what a forged thing says of itself, and the second jump asked for from the air
        net.minecraft.client.gui.screen.ingame.HandledScreens.register(com.windykindy49.dreamrift.registry.ModBlockEntities.FORGE_SCREEN, com.windykindy49.dreamrift.client.ForgeScreen::new);
        net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback.EVENT.register((stack, context, lines) -> com.windykindy49.dreamrift.client.ForgeScreen.tooltip(stack, lines));
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(com.windykindy49.dreamrift.client.ForgeScreen::airStep);

        EntityModelLayerRegistry.registerModelLayer(DreamMothModel.LAYER, DreamMothModel::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(DrowserModel.LAYER, DrowserModel::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(SleeplessModel.LAYER, SleeplessModel::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(SleeplessModel.TOY, SleeplessModel::toyModelData);
        EntityRendererRegistry.register(ModEntities.DREAM_MOTH, MobRenderers.Moth::new);
        EntityRendererRegistry.register(ModEntities.DROWSER, MobRenderers.Drowser::new);
        EntityRendererRegistry.register(ModEntities.SLEEPLESS, MobRenderers.Sleepless::new);
        EntityRendererRegistry.register(ModEntities.SHADE, ShadeRenderer::new);
        EntityRendererRegistry.register(ModEntities.SLEEPING_BODY, SleepingBodyRenderer::new);
        EntityRendererRegistry.register(ModEntities.DREAM_MOTE, DreamMoteRenderer::new);
        EntityRendererRegistry.register(ModEntities.SLEEPY_SAND, FlyingItemEntityRenderer::new);

        ParticleFactoryRegistry.getInstance().register(ModParticles.DREAM_DUST, sprites -> new GlowParticle.Factory(sprites, GlowParticle.Kind.DREAM));
        ParticleFactoryRegistry.getInstance().register(ModParticles.NIGHTMARE_DUST, sprites -> new GlowParticle.Factory(sprites, GlowParticle.Kind.NIGHTMARE));
        ParticleFactoryRegistry.getInstance().register(ModParticles.NIGHT_DUST, sprites -> new GlowParticle.Factory(sprites, GlowParticle.Kind.NIGHT));
        ParticleFactoryRegistry.getInstance().register(ModParticles.SAND_CLOUD, sprites -> new GlowParticle.Factory(sprites, GlowParticle.Kind.SAND));
        ParticleFactoryRegistry.getInstance().register(ModParticles.ZZZ, sprites -> new GlowParticle.Factory(sprites, GlowParticle.Kind.ZZZ));
        ParticleFactoryRegistry.getInstance().register(ModParticles.RISING_RAIN, sprites -> new GlowParticle.Factory(sprites, GlowParticle.Kind.RAIN));
        ParticleFactoryRegistry.getInstance().register(ModParticles.EDGE_SHARD, sprites -> new GlowParticle.Factory(sprites, GlowParticle.Kind.EDGE));

        ModelPredicateProviderRegistry.register(ModItems.DREAM_VIAL, Dreamrift.id("fill"),
            (stack, world, entity, seed) -> (float)DreamVialItem.dreams(stack) / DreamVialItem.CAPACITY);

        com.windykindy49.dreamrift.bed.client.BedClient.init();
        com.windykindy49.dreamrift.guard.watch.client.WatchClient.init();
        com.windykindy49.dreamrift.guard.strange.client.StrangeClient.init();
        com.windykindy49.dreamrift.client.sound.SoundSettings.read();
        ClientDream.init();
        DreamSky.init();
        Hud.init();
        com.windykindy49.dreamrift.client.wonder.WonderClient.init();
        com.windykindy49.dreamrift.hotel.client.HotelClient.init();
        com.windykindy49.dreamrift.waking.client.WakingClient.init();
        com.windykindy49.dreamrift.quiet.client.QuietClient.init();
        com.windykindy49.dreamrift.deep.client.DeepClient.init();
        com.windykindy49.dreamrift.guard.night.client.NightGuardsClient.init();
        com.windykindy49.dreamrift.guard.shade.client.ShadeGuardsClient.init();
        com.windykindy49.dreamrift.guard.kept.client.KeptThingsClient.init();
        com.windykindy49.dreamrift.client.seam.Seam.init();
        if (System.getProperty("dreamrift.gallery") != null) {
            try {
                Class.forName("com.windykindy49.dreamrift.DevClientShots").getMethod("init").invoke(null);
            } catch (ReflectiveOperationException e) {
                Dreamrift.LOG.warn("gallery asked for but not in this build");
            }
        }
    }
}
