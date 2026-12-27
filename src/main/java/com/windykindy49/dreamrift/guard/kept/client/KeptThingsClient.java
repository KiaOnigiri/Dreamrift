package com.windykindy49.dreamrift.guard.kept.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.guard.kept.DuskHareEntity;
import com.windykindy49.dreamrift.guard.kept.KeptThings;
import com.windykindy49.dreamrift.guard.kept.SackThiefEntity;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.PhantomEntityRenderer;
import net.minecraft.client.render.entity.feature.EyesFeatureRenderer;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.Identifier;

/** How the two things that have to be kept for a night are seen, and those who come for them. */
public final class KeptThingsClient {
    private KeptThingsClient() {
    }

    public static void init() {
        EntityModelLayerRegistry.registerModelLayer(SackThiefModel.LAYER, SackThiefModel::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(FallenStarModel.LAYER, FallenStarModel::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(FallenStarModel.TRAIL, FallenStarModel::trail);
        EntityModelLayerRegistry.registerModelLayer(DuskHareModel.LAYER, DuskHareModel::texturedModelData);
        EntityRendererRegistry.register(KeptThings.SACK_THIEF, Thief::new);
        EntityRendererRegistry.register(KeptThings.DUSK_HARE, Hare::new);
        // (it looks like any other phantom: it only behaves better)
        EntityRendererRegistry.register(KeptThings.HUNGRY_PHANTOM, PhantomEntityRenderer::new);
        EntityRendererRegistry.register(KeptThings.FALLEN_STAR, FallenStarRenderer::new);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), KeptThings.SPLINTER, KeptThings.FLOWER);
        ParticleFactoryRegistry.getInstance().register(KeptThings.SPARK, s -> (type, world, x, y, z, vx, vy, vz) -> new Spark(world, x, y, z, vx, vy, vz, s, false));
        ParticleFactoryRegistry.getInstance().register(KeptThings.POLLEN, s -> (type, world, x, y, z, vx, vy, vz) -> new Spark(world, x, y, z, vx, vy, vz, s, true));
    }

    private static final class Thief extends MobEntityRenderer<SackThiefEntity, SackThiefModel> {
        private static final Identifier SKIN = Dreamrift.id("textures/entity/guard/sack_thief.png");
        private static final RenderLayer SHINES = RenderLayer.getEyes(Dreamrift.id("textures/entity/guard/sack_thief_glow.png"));

        Thief(EntityRendererFactory.Context context) {
            super(context, new SackThiefModel(context.getPart(SackThiefModel.LAYER)), 0.35F);
            // its eyes, and what one sees of its booty
            this.addFeature(new EyesFeatureRenderer<>(this) {
                @Override
                public RenderLayer getEyesTexture() {
                    return SHINES;
                }
            });
        }

        @Override
        public Identifier getTexture(SackThiefEntity e) {
            return SKIN;
        }
    }

    private static final class Hare extends MobEntityRenderer<DuskHareEntity, DuskHareModel> {
        private static final Identifier SKIN = Dreamrift.id("textures/entity/guard/dusk_hare.png");
        private static final RenderLayer EYES = RenderLayer.getEyes(Dreamrift.id("textures/entity/guard/dusk_hare_glow.png"));

        Hare(EntityRendererFactory.Context context) {
            super(context, new DuskHareModel(context.getPart(DuskHareModel.LAYER)), 0.25F);
            this.addFeature(new EyesFeatureRenderer<>(this) {
                @Override
                public RenderLayer getEyesTexture() {
                    return EYES;
                }
            });
        }

        @Override
        public Identifier getTexture(DuskHareEntity e) {
            return SKIN;
        }
    }

    /** A grain of a star: it flies off, sinks, and goes out in three steps. And a grain of pollen: it rises, and drifts. */
    private static final class Spark extends SpriteBillboardParticle {
        private final SpriteProvider sprites;

        Spark(ClientWorld world, double x, double y, double z, double vx, double vy, double vz, SpriteProvider sprites, boolean pollen) {
            super(world, x, y, z);
            this.sprites = sprites;
            this.velocityX = vx;
            this.velocityY = vy;
            this.velocityZ = vz;
            this.gravityStrength = pollen ? -0.012F : 0.06F;
            this.velocityMultiplier = pollen ? 0.96F : 0.92F;
            this.collidesWithWorld = false;
            this.maxAge = (pollen ? 40 : 16) + this.random.nextInt(pollen ? 30 : 16);
            this.scale = 0.07F + this.random.nextFloat() * 0.07F;
            this.setSpriteForAge(sprites);
        }

        @Override
        public void tick() {
            super.tick();
            this.setSpriteForAge(this.sprites);
        }

        @Override
        protected int getBrightness(float tint) {
            return 0xF000F0;
        }

        @Override
        public ParticleTextureSheet getType() {
            return ParticleTextureSheet.PARTICLE_SHEET_OPAQUE;
        }
    }
}
