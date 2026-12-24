package com.windykindy49.dreamrift.client.render;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.block.OniriteBlocks;
import com.windykindy49.dreamrift.entity.ChalkMarkEntity;
import com.windykindy49.dreamrift.entity.DreamBobberEntity;
import com.windykindy49.dreamrift.entity.RaftEntity;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** How the things made for the plane are drawn: the chalk mark, the float of the rod, the raft, and the dream under the glass of a globe. */
public final class ToolRenderers {
    private ToolRenderers() {
    }

    private static void corner(VertexConsumer buf, Matrix4f pos, Matrix3f normal, float x, float y, float z, float u, float v, float r, float g, float b, float a) {
        buf.vertex(pos, x, y, z).color(r, g, b, a).texture(u, v).overlay(OverlayTexture.DEFAULT_UV).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(normal, 0.0F, 1.0F, 0.0F).next();
    }

    /** A chalk mark: an arrow of light lying on the ground, pointing the way its maker faced. */
    public static class Chalk extends EntityRenderer<ChalkMarkEntity> {
        private static final Identifier TEXTURE = Dreamrift.id("textures/entity/chalk_mark.png"), NOTE = Dreamrift.id("textures/entity/chalk_note.png");
        private static final RenderLayer LAYER = RenderLayer.getEntityTranslucentEmissive(TEXTURE), NOTE_LAYER = RenderLayer.getEntityTranslucentEmissive(NOTE);

        public Chalk(EntityRendererFactory.Context context) {
            super(context);
        }

        @Override
        public Identifier getTexture(ChalkMarkEntity entity) {
            return entity.isNote() ? NOTE : TEXTURE;
        }

        @Override
        public void render(ChalkMarkEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
            float glow = 0.8F + 0.2F * MathHelper.sin((entity.age + tickDelta) * 0.08F + entity.getId());
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - entity.getYaw()));
            Matrix4f pos = matrices.peek().getPositionMatrix();
            Matrix3f normal = matrices.peek().getNormalMatrix();
            VertexConsumer buf = vertexConsumers.getBuffer(entity.isNote() ? NOTE_LAYER : LAYER);
            float h = 0.45F;
            corner(buf, pos, normal, -h, 0.0F, -h, 0.0F, 0.0F, 1.0F, 0.96F, 0.8F, glow);
            corner(buf, pos, normal, -h, 0.0F, h, 0.0F, 1.0F, 1.0F, 0.96F, 0.8F, glow);
            corner(buf, pos, normal, h, 0.0F, h, 1.0F, 1.0F, 1.0F, 0.96F, 0.8F, glow);
            corner(buf, pos, normal, h, 0.0F, -h, 1.0F, 0.0F, 1.0F, 0.96F, 0.8F, glow);
            matrices.pop();
            // a note is read by looking at it: the words stand over it, and under them who wrote them
            if (entity.isNote() && net.minecraft.client.MinecraftClient.getInstance().crosshairTarget instanceof net.minecraft.util.hit.EntityHitResult hit && hit.getEntity() == entity) {
                // small, and low over the floor: it is read from close by
                matrices.push();
                matrices.translate(0.0F, 0.42F, 0.0F);
                matrices.scale(0.4F, 0.4F, 0.4F);
                this.renderLabelIfPresent(entity, net.minecraft.text.Text.literal(entity.getNote()), matrices, vertexConsumers, light);
                matrices.translate(0.0F, -0.28F, 0.0F);
                this.renderLabelIfPresent(entity, net.minecraft.text.Text.literal("— " + entity.getAuthor()).formatted(net.minecraft.util.Formatting.GRAY), matrices, vertexConsumers, light);
                matrices.pop();
            }
        }

        @Override
        protected boolean hasLabel(ChalkMarkEntity entity) {
            return false;
        }
    }

    /** A bottle with a letter, lying on a stream: on its side, rocking, turning slowly as it is carried. */
    public static class Bottle extends EntityRenderer<com.windykindy49.dreamrift.entity.BottleEntity> {
        private final net.minecraft.client.render.item.ItemRenderer items;
        private final net.minecraft.item.ItemStack stack = new net.minecraft.item.ItemStack(com.windykindy49.dreamrift.registry.ModItems.LETTER_BOTTLE);

        public Bottle(EntityRendererFactory.Context context) {
            super(context);
            this.items = context.getItemRenderer();
            this.stack.getOrCreateNbt().putString(com.windykindy49.dreamrift.plane.Bottles.TEXT, "-");
        }

        @Override
        public Identifier getTexture(com.windykindy49.dreamrift.entity.BottleEntity entity) {
            return net.minecraft.screen.PlayerScreenHandler.BLOCK_ATLAS_TEXTURE;
        }

        @Override
        public void render(com.windykindy49.dreamrift.entity.BottleEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
            float age = entity.age + tickDelta + entity.getId() * 7;
            matrices.push();
            matrices.translate(0.0F, 0.2F + 0.04F * MathHelper.sin(age * 0.11F), 0.0F);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(age * 1.3F));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(62.0F + 9.0F * MathHelper.sin(age * 0.07F)));
            matrices.scale(1.5F, 1.5F, 1.5F);
            // it is seen in the dusk of the plane as a lit thing is: by its own glass
            int lit = Math.max(light & 0xFFFF, 0xC0) | light & 0xFFFF0000;
            this.items.renderItem(this.stack, net.minecraft.client.render.model.json.ModelTransformationMode.GROUND, lit, net.minecraft.client.render.OverlayTexture.DEFAULT_UV, matrices, vertexConsumers,
                entity.getWorld(), entity.getId());
            matrices.pop();
            super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
        }
    }

    /** The float of the dreamer's rod, and the line from it to the hand that holds the rod. It dips when something takes it. */
    public static class Bobber extends EntityRenderer<DreamBobberEntity> {
        private static final Identifier TEXTURE = Dreamrift.id("textures/entity/dream_bobber.png");
        private static final RenderLayer LAYER = RenderLayer.getEntityTranslucentEmissive(TEXTURE);

        public Bobber(EntityRendererFactory.Context context) {
            super(context);
        }

        @Override
        public Identifier getTexture(DreamBobberEntity entity) {
            return TEXTURE;
        }

        @Override
        public boolean shouldRender(DreamBobberEntity entity, net.minecraft.client.render.Frustum frustum, double x, double y, double z) {
            return true;
        }

        @Override
        public void render(DreamBobberEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
            float age = entity.age + tickDelta;
            float dip = entity.isBiting() ? -0.1F + 0.07F * MathHelper.sin(age * 1.6F) : 0.03F * MathHelper.sin(age * 0.12F);
            matrices.push();
            matrices.translate(0.0F, 0.12F + dip, 0.0F);
            matrices.push();
            matrices.multiply(this.dispatcher.getRotation());
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
            Matrix4f pos = matrices.peek().getPositionMatrix();
            Matrix3f normal = matrices.peek().getNormalMatrix();
            VertexConsumer buf = vertexConsumers.getBuffer(LAYER);
            float h = 0.16F;
            corner(buf, pos, normal, -h, -h, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F);
            corner(buf, pos, normal, h, -h, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F);
            corner(buf, pos, normal, h, h, 0.0F, 1.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F);
            corner(buf, pos, normal, -h, h, 0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F);
            matrices.pop();
            // the line, from the float up to the hand of whoever holds the rod
            PlayerEntity owner = entity.getOwner() == null ? null : entity.getWorld().getPlayerByUuid(entity.getOwner());
            if (owner != null) {
                float body = MathHelper.lerp(tickDelta, owner.prevBodyYaw, owner.bodyYaw) * 0.017453292F;
                Vec3d hand = owner.getLerpedPos(tickDelta).add(-MathHelper.cos(body) * 0.4 - MathHelper.sin(body) * 0.6, owner.getStandingEyeHeight() - 0.25, -MathHelper.sin(body) * 0.4 + MathHelper.cos(body) * 0.6);
                Vec3d from = entity.getLerpedPos(tickDelta).add(0.0, 0.12 + dip, 0.0);
                float x = (float)(hand.x - from.x), y = (float)(hand.y - from.y), z = (float)(hand.z - from.z);
                VertexConsumer line = vertexConsumers.getBuffer(RenderLayer.getLineStrip());
                MatrixStack.Entry entry = matrices.peek();
                for (int i = 0; i <= 16; i++) {
                    float a = i / 16.0F, b = (i + 1) / 16.0F;
                    float fx = x * a, fy = y * (a * a + a) * 0.5F, fz = z * a;
                    float nx = x * b - fx, ny = y * (b * b + b) * 0.5F - fy, nz = z * b - fz;
                    float len = MathHelper.sqrt(nx * nx + ny * ny + nz * nz);
                    if (len < 1.0e-5F) {
                        len = 1.0F;
                    }
                    line.vertex(entry.getPositionMatrix(), fx, fy, fz).color(255, 236, 190, 255).normal(entry.getNormalMatrix(), nx / len, ny / len, nz / len).next();
                }
            }
            matrices.pop();
            super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
        }
    }

    /** A raft of sleep wood: five logs lashed side by side with two cross-pieces over them. */
    public static class Raft extends EntityRenderer<RaftEntity> {
        public static final EntityModelLayer MODEL = new EntityModelLayer(Dreamrift.id("raft"), "main");
        private static final Identifier TEXTURE = Dreamrift.id("textures/entity/raft.png");
        private final ModelPart root;

        public Raft(EntityRendererFactory.Context context) {
            super(context);
            this.shadowRadius = 0.7F;
            this.root = context.getPart(MODEL);
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData root = data.getRoot();
            // logs lie along z, no two neighbours alike; the model is drawn turned over, so y grows downwards and the ground is at 24
            root.addChild("log_right", ModelPartBuilder.create().uv(64, 0).cuboid(-11.0F, 20.0F, -13.0F, 4.0F, 4.0F, 25.0F), ModelTransform.NONE);
            root.addChild("inner_right", ModelPartBuilder.create().uv(64, 29).cuboid(-6.6F, 19.6F, -11.5F, 4.0F, 4.0F, 24.0F), ModelTransform.NONE);
            root.addChild("keel", ModelPartBuilder.create().uv(0, 0).cuboid(-2.0F, 20.1F, -14.5F, 4.0F, 4.0F, 28.0F), ModelTransform.NONE);
            root.addChild("inner_left", ModelPartBuilder.create().uv(64, 29).mirrored().cuboid(2.6F, 19.6F, -12.2F, 4.0F, 4.0F, 24.0F), ModelTransform.NONE);
            root.addChild("log_left", ModelPartBuilder.create().uv(64, 0).mirrored().cuboid(7.0F, 20.0F, -12.4F, 4.0F, 4.0F, 25.0F), ModelTransform.NONE);
            // two poles across them, lashed to each log, and a pillow of cloud wool to sit on
            root.addChild("tie_front", ModelPartBuilder.create().uv(0, 52).cuboid(-12.0F, 18.4F, -9.0F, 24.0F, 2.0F, 2.0F), ModelTransform.NONE);
            root.addChild("tie_back", ModelPartBuilder.create().uv(0, 56).cuboid(-12.0F, 18.4F, 7.6F, 24.0F, 2.0F, 2.0F), ModelTransform.NONE);
            root.addChild("pillow", ModelPartBuilder.create().uv(0, 32).cuboid(-5.0F, 17.0F, -4.0F, 10.0F, 3.0F, 9.0F).uv(0, 44).cuboid(-4.0F, 16.4F, -3.0F, 8.0F, 1.0F, 7.0F), ModelTransform.NONE);
            return TexturedModelData.of(data, 128, 64);
        }

        @Override
        public Identifier getTexture(RaftEntity entity) {
            return TEXTURE;
        }

        @Override
        public void render(RaftEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
            float age = entity.age + tickDelta;
            matrices.push();
            matrices.translate(0.0F, 0.02F * MathHelper.sin(age * 0.09F), 0.0F);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - yaw));
            float wobble = entity.getDamageWobbleTicks() - tickDelta, strength = Math.max(0.0F, entity.getDamageWobbleStrength() - tickDelta);
            if (wobble > 0.0F) {
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(MathHelper.sin(wobble) * wobble * strength / 10.0F * entity.getDamageWobbleSide()));
            }
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(1.2F * MathHelper.sin(age * 0.07F)));
            matrices.scale(-1.0F, -1.0F, 1.0F);
            matrices.translate(0.0F, -1.501F, 0.0F);
            this.root.render(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(TEXTURE)), light, OverlayTexture.DEFAULT_UV);
            matrices.pop();
            super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
        }
    }

    /** The piece of a dream kept in a globe: drawn small under the glass, turning slowly. */
    public static class Globe implements BlockEntityRenderer<OniriteBlocks.GlobeEntity> {
        public Globe(BlockEntityRendererFactory.Context context) {
        }

        private static BlockState[] unpack(NbtCompound scene) {
            NbtList palette = scene.getList("Palette", 10);
            int[] cells = scene.getIntArray("Cells");
            BlockState[] states = new BlockState[palette.size()];
            for (int i = 0; i < states.length; i++) {
                states[i] = NbtHelper.toBlockState(Registries.BLOCK.getReadOnlyWrapper(), palette.getCompound(i));
            }
            BlockState[] out = new BlockState[125];
            for (int i = 0; i < 125; i++) {
                out[i] = i < cells.length && cells[i] >= 0 && cells[i] < states.length ? states[cells[i]] : Blocks.AIR.getDefaultState();
            }
            return out;
        }

        @Override
        public void render(OniriteBlocks.GlobeEntity globe, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, int overlay) {
            if (globe.scene == null) {
                return;
            }
            if (globe.shown == null) {
                globe.shown = unpack(globe.scene);
            }
            MinecraftClient client = MinecraftClient.getInstance();
            float age = (globe.getWorld() == null ? 0L : globe.getWorld().getTime() % 24000L) + tickDelta;
            float cell = 0.5F / 5.0F;
            matrices.push();
            matrices.translate(0.5F, 0.19F + 0.012F * MathHelper.sin(age * 0.05F), 0.5F);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(age * 0.6F));
            matrices.scale(cell, cell, cell);
            matrices.translate(-2.5F, 0.0F, -2.5F);
            int n = 0;
            for (int y = 0; y < 5; y++) {
                for (int z = 0; z < 5; z++) {
                    for (int x = 0; x < 5; x++) {
                        BlockState state = globe.shown[n++];
                        if (state.isAir() || state.getRenderType() != BlockRenderType.MODEL) {
                            continue;
                        }
                        matrices.push();
                        matrices.translate(x, y, z);
                        client.getBlockRenderManager().renderBlockAsEntity(state, matrices, vertexConsumers, LightmapTextureManager.MAX_LIGHT_COORDINATE, OverlayTexture.DEFAULT_UV);
                        matrices.pop();
                    }
                }
            }
            matrices.pop();
        }
    }

    /** The lamp of a lighthouse of the plane. Lit, it throws a shaft of pale light straight up, to be seen from as far as the plane is drawn. */
    public static class Lamp implements net.minecraft.client.render.block.entity.BlockEntityRenderer<com.windykindy49.dreamrift.block.PlaceBlocks.LampEntity> {
        private static final float[] LIGHT = {0.78F, 0.86F, 1.0F};

        public Lamp(net.minecraft.client.render.block.entity.BlockEntityRendererFactory.Context context) {
        }

        @Override
        public void render(com.windykindy49.dreamrift.block.PlaceBlocks.LampEntity lamp, float tickDelta, net.minecraft.client.util.math.MatrixStack matrices,
                net.minecraft.client.render.VertexConsumerProvider vertexConsumers, int light, int overlay) {
            if (lamp.getWorld() == null || !lamp.getCachedState().get(com.windykindy49.dreamrift.block.PlaceBlocks.LIT)) {
                return;
            }
            net.minecraft.client.render.block.entity.BeaconBlockEntityRenderer.renderBeam(matrices, vertexConsumers, net.minecraft.client.render.block.entity.BeaconBlockEntityRenderer.BEAM_TEXTURE,
                tickDelta, 1.0F, lamp.getWorld().getTime(), 1, 160, LIGHT, 0.22F, 0.34F);
        }

        @Override
        public boolean rendersOutsideBoundingBox(com.windykindy49.dreamrift.block.PlaceBlocks.LampEntity lamp) {
            return true;
        }

        @Override
        public int getRenderDistance() {
            return 256;
        }
    }
}
