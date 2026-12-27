package com.windykindy49.dreamrift.guard.night.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.client.DreamSky;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.guard.night.MoonflowerEntity;
import com.windykindy49.dreamrift.guard.night.NightGuards;
import java.util.function.Function;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** How the two guards of the night are seen. */
public final class NightGuardsClient {
    /** How far the eyes of whoever has drunk the tea have opened to the moon, from 0 to 1. */
    private static float sight, wasSight;

    private NightGuardsClient() {
    }

    static Identifier skin(String name) {
        return Dreamrift.id("textures/entity/guard/" + name + ".png");
    }

    public static void init() {
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), NightGuards.MOONFLOWER, NightGuards.MOON_TUB, NightGuards.SPINDLE);
        BlockEntityRendererFactories.register(NightGuards.MOONFLOWER_ENTITY, FlowerRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(SpindleModel.LAYER, SpindleModel::texturedModelData);
        BlockEntityRendererFactories.register(NightGuards.SPINDLE_ENTITY, SpindleRenderer::new);
        BuiltinItemRendererRegistry.INSTANCE.register(NightGuards.SPINDLE_ITEM, SpindleRenderer.inHand());
        EntityRendererRegistry.register(NightGuards.MOON_SEED, SeedRenderer::new);
        // the moon of one's own dream stands where that dream has it
        Function<World, Vec3d> waking = MoonflowerEntity.moon;
        MoonflowerEntity.moon = world -> world.getRegistryKey() == DreamWorld.DREAMS ? DreamSky.moonAt() : waking.apply(world);
        ParticleFactoryRegistry r = ParticleFactoryRegistry.getInstance();
        r.register(NightGuards.MOTE, s -> (type, world, x, y, z, vx, vy, vz) -> new Bit(world, x, y, z, vx, vy, vz, 0, s));
        r.register(NightGuards.DROP, s -> (type, world, x, y, z, vx, vy, vz) -> new Bit(world, x, y, z, vx, vy, vz, 1, s));
        r.register(NightGuards.PETAL_FALLS, s -> (type, world, x, y, z, vx, vy, vz) -> new Bit(world, x, y, z, vx, vy, vz, 2, s));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            wasSight = sight;
            boolean has = client.player != null && client.player.hasStatusEffect(NightGuards.MOONSIGHT);
            sight = client.player == null ? 0.0F : MathHelper.clamp(sight + (has ? 0.02F : -0.02F), 0.0F, 1.0F);
        });
        ResourceManagerHelper.get(ResourceType.CLIENT_RESOURCES).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            @Override
            public Identifier getFabricId() {
                return Dreamrift.id("sentinel_spindle");
            }

            @Override
            public void reload(ResourceManager manager) {
                SpindleRenderer.forget();
            }
        });
    }

    /** By how much the sky of the night is brighter to whoever has drunk the tea: from 0 to 1, coming and going slowly, as eyes get used to the dark. */
    public static float sight(float delta) {
        float s = MathHelper.lerp(delta, wasSight, sight);
        return s * s * (3.0F - 2.0F * s);
    }

    /** A grain of light, a drop, a petal. */
    private static final class Bit extends SpriteBillboardParticle {
        private final int kind;
        private final float phase, size;
        private boolean lies;

        Bit(ClientWorld world, double x, double y, double z, double vx, double vy, double vz, int kind, SpriteProvider sprites) {
            super(world, x, y, z);
            this.kind = kind;
            this.phase = this.random.nextFloat() * MathHelper.TAU;
            this.velocityX = vx;
            this.velocityY = vy;
            this.velocityZ = vz;
            this.gravityStrength = 0.0F;
            this.setSprite(sprites);
            switch (kind) {
                case 0 -> {
                    this.collidesWithWorld = false;
                    this.maxAge = 26 + this.random.nextInt(34);
                    this.size = 0.030F + this.random.nextFloat() * this.random.nextFloat() * 0.055F;
                    float warm = this.random.nextFloat();
                    this.setColor(0.78F + 0.22F * warm, 0.88F + 0.08F * warm, 1.0F - 0.18F * warm);
                }
                case 1 -> {
                    this.maxAge = 40;
                    this.size = 0.045F + this.random.nextFloat() * 0.025F;
                }
                default -> {
                    this.maxAge = 90 + this.random.nextInt(50);
                    this.size = 0.10F + this.random.nextFloat() * 0.03F;
                    this.angle = this.prevAngle = this.phase;
                }
            }
            this.scale = this.size;
            this.alpha = kind == 0 ? 0.0F : 1.0F;
        }

        @Override
        public void tick() {
            this.prevPosX = this.x;
            this.prevPosY = this.y;
            this.prevPosZ = this.z;
            this.prevAngle = this.angle;
            if (this.age++ >= this.maxAge) {
                this.markDead();
                return;
            }
            float t = this.age / (float)this.maxAge;
            switch (this.kind) {
                case 0 -> {
                    this.velocityX = this.velocityX * 0.93 + MathHelper.sin(this.age * 0.17F + this.phase) * 0.0006;
                    this.velocityY *= 0.95;
                    this.velocityZ = this.velocityZ * 0.93 + MathHelper.cos(this.age * 0.15F + this.phase) * 0.0006;
                    this.alpha = Math.min(1.0F, this.age / 4.0F) * (1.0F - t) * (0.75F + 0.25F * MathHelper.sin(this.age * 0.7F + this.phase));
                    this.move(this.velocityX, this.velocityY, this.velocityZ);
                }
                case 1 -> {
                    // it hangs for a moment, lets go, and is gone where it falls
                    if (this.age > 6) {
                        this.velocityY -= 0.022;
                    }
                    this.move(this.velocityX, this.velocityY, this.velocityZ);
                    if (this.onGround) {
                        this.markDead();
                        this.world.addParticle(net.minecraft.particle.ParticleTypes.SPLASH, this.x, this.y + 0.02, this.z, 0.0, 0.0, 0.0);
                    }
                }
                default -> {
                    if (!this.lies) {
                        this.velocityX = this.velocityX * 0.9 + MathHelper.sin(this.age * 0.12F + this.phase) * 0.0035;
                        this.velocityZ = this.velocityZ * 0.9 + MathHelper.cos(this.age * 0.10F + this.phase) * 0.0035;
                        this.velocityY = Math.max(-0.035, this.velocityY - 0.003);
                        this.angle += MathHelper.sin(this.age * 0.12F + this.phase) * 0.09F;
                        this.move(this.velocityX, this.velocityY, this.velocityZ);
                        this.lies = this.onGround;
                    }
                    this.alpha = MathHelper.clamp((1.0F - t) * 4.0F, 0.0F, 1.0F);
                }
            }
        }

        @Override
        protected int getBrightness(float tint) {
            return this.kind == 1 ? super.getBrightness(tint) | 0x80 : 0xF000F0;
        }

        @Override
        public ParticleTextureSheet getType() {
            return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
        }
    }
}
