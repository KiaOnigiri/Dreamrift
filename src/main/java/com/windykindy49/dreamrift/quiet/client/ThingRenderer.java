package com.windykindy49.dreamrift.quiet.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.quiet.QuietThings;
import com.windykindy49.dreamrift.quiet.block.GiantCropBlock;
import com.windykindy49.dreamrift.quiet.entity.WardEntity;
import net.minecraft.block.BlockState;
import net.minecraft.block.CandleBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;

/** The things somebody sits by, as they stand on the island: a candle by how it burns, an egg by how it shines and how much frost there is on it. */
final class ThingRenderer {
    /** What lies over the egg: three stages of frost, and the light that comes through its shell. */
    static final Identifier[] FROST = {Dreamrift.id("block/quiet_egg_frost_1"), Dreamrift.id("block/quiet_egg_frost_2"), Dreamrift.id("block/quiet_egg_frost_3")};
    static final Identifier SHINE = Dreamrift.id("block/quiet_egg_shine");
    private static final Identifier FLAME = QuietRenderers.skin("flame");
    /** Where the wicks of one, two, three and four candles are, as the game sets them: in dots. */
    private static final float[][][] WICKS = {{{8, 6.6F, 8}}, {{6, 5.6F, 8}, {10, 6.6F, 7}}, {{8, 3.6F, 10}, {6, 5.6F, 8}, {9, 6.6F, 7}}, {{7, 3.6F, 9}, {10, 5.6F, 9}, {6, 5.6F, 6}, {9, 6.6F, 6}}};
    private static float beat, beatBefore;
    private static int smoke;

    private ThingRenderer() {
    }

    static BlockState state(WardEntity w) {
        return NbtHelper.toBlockState(Registries.BLOCK.getReadOnlyWrapper(), w.looks().getCompound("state"));
    }

    static void render(WardEntity w, float delta, MatrixStack matrices, VertexConsumerProvider consumers, int light) {
        BlockRenderManager blocks = MinecraftClient.getInstance().getBlockRenderManager();
        if (w.kind() == WardEntity.CANDLE) {
            candle(w, delta, blocks, matrices, consumers, light);
        } else if (w.kind() == WardEntity.EGG) {
            egg(w, delta, blocks, matrices, consumers, light);
        }
    }

    // ------------------------------------------------------------------------------------------------ a candle

    private static void candle(WardEntity w, float delta, BlockRenderManager blocks, MatrixStack matrices, VertexConsumerProvider consumers, int light) {
        BlockState s = state(w);
        if (!(s.getBlock() instanceof CandleBlock)) {
            return;
        }
        float t = w.age + delta, has = MathHelper.lerp(delta, w.sleepBefore, w.sleep), out = MathHelper.lerp(delta, w.upBefore, w.up), lean = MathHelper.lerp(delta, w.turnBefore, w.turn);
        matrices.push();
        matrices.translate(-0.5F, 0.0F, -0.5F);
        blocks.renderBlockAsEntity(s.with(CandleBlock.LIT, out < 0.5F && has > 0.02F), matrices, consumers, light, OverlayTexture.DEFAULT_UV);
        matrices.pop();
        if (out > 0.6F || has <= 0.0F) {
            return;
        }
        boolean cupped = w.tend() == 2, long_ = w.cover() >= 2;
        // small and blue when it is nearly out, tall and still when nothing troubles it
        float size = MathHelper.lerp(MathHelper.clamp(has * 1.15F, 0.0F, 1.0F), 0.32F, 1.12F) * (1.0F - out), restless = cupped ? 0.15F : MathHelper.lerp(has, 1.0F, 0.35F);
        float quiver = (MathHelper.sin(t * 0.53F) * 0.5F + MathHelper.sin(t * 1.27F + 1.0F) * 0.3F + MathHelper.sin(t * 2.9F) * 0.2F) * restless;
        int frame = MathHelper.floor(t * 0.35F) % 4;
        VertexConsumer v = consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(FLAME));
        MinecraftClient client = MinecraftClient.getInstance();
        float yaw = client.gameRenderer.getCamera().getYaw();
        for (float[] at : WICKS[s.get(CandleBlock.CANDLES) - 1]) {
            matrices.push();
            matrices.translate(at[0] / 16.0F - 0.5F, at[1] / 16.0F, at[2] / 16.0F - 0.5F);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw + 180.0F));
            // (a gust lays it over to one side)
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(lean * 52.0F * (cupped ? 0.35F : 1.0F) + quiver * 9.0F));
            float high = 0.44F * size * (1.0F + quiver * 0.10F + (long_ ? 0.35F : 0.0F)), wide = 0.22F * size * (1.0F - quiver * 0.05F);
            MatrixStack.Entry m = matrices.peek();
            float u0 = frame * 0.25F, u1 = u0 + 0.25F, row = has < 0.22F ? 0.5F : 0.0F;
            QuietRenderers.corner(v, m, -wide * 0.5, high, 0.0, u0, row, 1.0F, 0.95F, 15728880);
            QuietRenderers.corner(v, m, -wide * 0.5, 0.0, 0.0, u0, row + 0.5F, 1.0F, 0.95F, 15728880);
            QuietRenderers.corner(v, m, wide * 0.5, 0.0, 0.0, u1, row + 0.5F, 1.0F, 0.95F, 15728880);
            QuietRenderers.corner(v, m, wide * 0.5, high, 0.0, u1, row, 1.0F, 0.95F, 15728880);
            matrices.pop();
        }
    }

    // ------------------------------------------------------------------------------------------------ an egg

    private static void egg(WardEntity w, float delta, BlockRenderManager blocks, MatrixStack matrices, VertexConsumerProvider consumers, int light) {
        float t = w.age + delta, has = MathHelper.lerp(delta, w.sleepBefore, w.sleep), rocks = MathHelper.lerp(delta, w.turnBefore, w.turn), up = MathHelper.lerp(delta, w.upBefore, w.up);
        BlockState s = QuietThings.EGG.getDefaultState();
        matrices.push();
        // whoever is in there turns over, and the egg with them
        float wobble = rocks * MathHelper.sin(t * 0.9F) * 11.0F * (1.0F - up);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(wobble));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(wobble * 0.5F));
        matrices.translate(-0.5F, 0.0F, -0.5F);
        blocks.renderBlockAsEntity(s, matrices, consumers, light, OverlayTexture.DEFAULT_UV);
        // a heart beats in it: slowly when it is warm, and hardly at all when it is not
        float b = MathHelper.lerp(delta, beatBefore, beat), pulse = (float)Math.pow(Math.max(0.0, Math.sin(b)), 3.0);
        float shine = MathHelper.clamp(has * 1.1F - 0.08F, 0.0F, 1.0F) * (0.34F + 0.50F * pulse);
        piece(blocks, SHINE, RenderLayer.getEyes(PlayerScreenHandler.BLOCK_ATLAS_TEXTURE), s, matrices, consumers, shine, 15728880);
        int frost = has > 0.56F ? 0 : has > 0.40F ? 1 : has > 0.22F ? 2 : 3;
        if (frost > 0) {
            matrices.translate(0.5F, 0.0F, 0.5F);
            matrices.scale(1.012F, 1.006F, 1.012F);
            matrices.translate(-0.5F, 0.0F, -0.5F);
            piece(blocks, FROST[frost - 1], RenderLayer.getEntityCutoutNoCull(PlayerScreenHandler.BLOCK_ATLAS_TEXTURE), s, matrices, consumers, 1.0F, light);
        }
        matrices.pop();
    }

    private static void piece(BlockRenderManager blocks, Identifier which, RenderLayer layer, BlockState s, MatrixStack matrices, VertexConsumerProvider consumers, float c, int light) {
        BakedModel model = MinecraftClient.getInstance().getBakedModelManager().getModel(which);
        if (model != null) {
            blocks.getModelRenderer().render(matrices.peek(), consumers.getBuffer(layer), s, model, c, c, c, light, OverlayTexture.DEFAULT_UV);
        }
    }

    // ------------------------------------------------------------------------------------------------ what is heard and seen of them

    static void tick(ClientWorld world, WardEntity w, int ended) {
        Random r = world.random;
        Vec3d at = w.getPos();
        beatBefore = beat;
        if (w.kind() == WardEntity.EGG) {
            float was = beat;
            beat += MathHelper.lerp(w.sleep, 0.07F, 0.17F);
            if (MathHelper.floor(was / MathHelper.TAU) != MathHelper.floor(beat / MathHelper.TAU) && ended == 0) {
                QuietClient.sound(world, at.add(0.0, 0.4, 0.0), QuietThings.EGG_BEATS, SoundCategory.BLOCKS, MathHelper.lerp(w.sleep, 0.35F, 0.6F), MathHelper.lerp(w.sleep, 0.85F, 1.0F));
            }
            if (w.sleep < 0.4F && r.nextInt(9) == 0) {
                world.addParticle(ParticleTypes.SNOWFLAKE, at.x + (r.nextDouble() - 0.5) * 0.7, at.y + 0.2 + r.nextDouble() * 0.7, at.z + (r.nextDouble() - 0.5) * 0.7, 0.0, -0.01, 0.0);
            } else if (w.sleep > 0.75F && r.nextInt(22) == 0) {
                world.addParticle(QuietThings.MOON, at.x + (r.nextDouble() - 0.5) * 0.6, at.y + 0.5 + r.nextDouble() * 0.4, at.z + (r.nextDouble() - 0.5) * 0.6, 0.0, 0.012, 0.0);
            }
        } else if (w.kind() == WardEntity.CANDLE) {
            // a wick that is too long smokes, and so does a flame that is nearly out
            boolean smokes = w.cover() >= 2 || w.sleep < 0.25F;
            if (++smoke % (smokes ? 5 : 40) == 0 && ended != 2) {
                world.addParticle(smokes ? ParticleTypes.SMOKE : QuietThings.MOON, at.x + (r.nextDouble() - 0.5) * 0.06, at.y + 0.75, at.z + (r.nextDouble() - 0.5) * 0.06, 0.0, 0.02, 0.0);
            }
            if (r.nextInt(w.cover() >= 2 ? 60 : 200) == 0 && ended == 0) {
                QuietClient.sound(world, at.add(0.0, 0.5, 0.0), QuietThings.SPUTTERS, SoundCategory.BLOCKS, 0.35F, 0.95F + r.nextFloat() * 0.1F);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ a plant of twice its size

    static final class Giant implements BlockEntityRenderer<GiantCropBlock.Was> {
        /** How many times as large. */
        private static final float SIZE = 1.85F;
        private final BlockRenderManager blocks;

        Giant(BlockEntityRendererFactory.Context context) {
            this.blocks = context.getRenderManager();
        }

        @Override
        public void render(GiantCropBlock.Was w, float delta, MatrixStack matrices, VertexConsumerProvider consumers, int light, int overlay) {
            if (w.was().isAir()) {
                return;
            }
            // it shoots up when one sees it first, and overshoots a little
            w.grown = Math.min(1.0F, w.grown + 0.02F);
            float g = w.grown, k = 1.0F + (SIZE - 1.0F) * (1.0F - (1.0F - g) * (1.0F - g) * MathHelper.cos(g * 9.0F));
            float t = w.getWorld() == null ? 0.0F : (w.getWorld().getTime() + (w.getPos().asLong() & 63L)) % 24000L + delta;
            matrices.push();
            matrices.translate(0.5F, 0.0F, 0.5F);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(MathHelper.sin(t * 0.05F) * 1.2F));
            matrices.scale(k, k, k);
            matrices.translate(-0.5F, 0.0F, -0.5F);
            this.blocks.renderBlockAsEntity(w.was(), matrices, consumers, light, OverlayTexture.DEFAULT_UV);
            matrices.pop();
        }
    }
}
