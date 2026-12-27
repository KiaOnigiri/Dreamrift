package com.windykindy49.dreamrift.hotel.wing.client;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

import com.windykindy49.dreamrift.Dreamrift;

/** The shapes of what is not made of blocks in the wing. */
public final class WingModels {
    private static final float EIGHTH = (float)Math.PI / 4.0F;

    private WingModels() {
    }

    private static EntityModelLayer layer(String name) {
        return new EntityModelLayer(Dreamrift.id(name), "main");
    }

    /**
     * A revolving door: a drum of eight sides, two of them open, a floor of brass and a roof of dark wood with a lamp on it; and in the drum four wings of glass about a pole. Each round thing
     * is four boxes laid across one another.
     */
    public static final class Turning extends Model {
        public static final EntityModelLayer LAYER = layer("wing_door");
        private final ModelPart root, rotor;

        public Turning(ModelPart root) {
            super(RenderLayer::getEntityCutoutNoCull);
            this.root = root;
            this.rotor = root.getChild("rotor");
        }

        /** A slab of eight sides, so many pixels from edge to edge, its top at this height. */
        private static void slab(ModelPartData root, String name, int u, int v, int wide, int side, int high, float top) {
            for (int i = 0; i < 4; i++) {
                // (each a hair lower than the one before, or their faces would quarrel about which of them is seen)
                root.addChild(name + i, ModelPartBuilder.create().uv(u, v).cuboid(-wide / 2.0F, 0.0F, -side / 2.0F, wide, high, side), ModelTransform.of(0.0F, top + i * 0.04F, 0.0F, 0.0F, EIGHTH * i, 0.0F));
            }
        }

        public static TexturedModelData shape() {
            ModelData data = new ModelData();
            ModelPartData root = data.getRoot();
            slab(root, "floor", 0, 0, 42, 17, 2, 22.0F);
            slab(root, "roof", 0, 19, 44, 18, 5, -27.0F);
            slab(root, "dome", 0, 42, 28, 12, 3, -30.0F);
            root.addChild("knob", ModelPartBuilder.create().uv(80, 42).cuboid(-2.5F, -35.0F, -2.5F, 5.0F, 5.0F, 5.0F), ModelTransform.NONE);
            for (int i = 0; i < 8; i++) {
                if (i % 4 == 0) {
                    // the two sides that are open have a sign over them, and a post on either hand
                    root.addChild("sign" + i, ModelPartBuilder.create().uv(80, 52).cuboid(-6.0F, -22.0F, -21.0F, 12.0F, 5.0F, 1.0F), ModelTransform.rotation(0.0F, EIGHTH * i, 0.0F));
                } else {
                    root.addChild("wall" + i, ModelPartBuilder.create().uv(0, 58).cuboid(-8.5F, -22.0F, -20.5F, 17.0F, 44.0F, 1.0F), ModelTransform.rotation(0.0F, EIGHTH * i, 0.0F));
                }
                root.addChild("post" + i, ModelPartBuilder.create().uv(84, 58).cuboid(-1.0F, -22.0F, -1.0F, 2.0F, 44.0F, 2.0F), ModelTransform.of(MathHelper.sin(EIGHTH * (i + 0.5F)) * 21.8F, 0.0F, MathHelper.cos(EIGHTH * (i + 0.5F)) * 21.8F, 0.0F, EIGHTH * (i + 0.5F), 0.0F));
            }
            ModelPartData rotor = root.addChild("rotor", ModelPartBuilder.create().uv(76, 58).cuboid(-1.0F, -22.0F, -1.0F, 2.0F, 44.0F, 2.0F), ModelTransform.NONE);
            for (int i = 0; i < 4; i++) {
                rotor.addChild("wing" + i, ModelPartBuilder.create().uv(36, 58).cuboid(1.0F, -21.5F, -0.5F, 18.0F, 43.0F, 1.0F), ModelTransform.rotation(0.0F, EIGHTH * 2 * i, 0.0F));
            }
            return TexturedModelData.of(data, 128, 128);
        }

        void turn(float degrees) {
            this.rotor.yaw = degrees * ((float)Math.PI / 180.0F);
        }

        @Override
        public void render(MatrixStack m, VertexConsumer buf, int light, int overlay, float r, float g, float b, float a) {
            this.root.render(m, buf, light, overlay, r, g, b, a);
        }
    }

    /** A chain between the leaf of a door and its post: x runs towards the post, and out of the door is away from z. */
    public static final class Links extends Model {
        public static final EntityModelLayer LAYER = layer("wing_chain");
        private static final int N = 5;
        private final ModelPart root;
        private final ModelPart[] links = new ModelPart[N];

        public Links(ModelPart root) {
            super(RenderLayer::getEntityCutoutNoCull);
            this.root = root;
            for (int i = 0; i < N; i++) {
                this.links[i] = root.getChild("link" + i);
            }
        }

        public static TexturedModelData shape() {
            ModelData data = new ModelData();
            ModelPartData root = data.getRoot();
            root.addChild("rail", ModelPartBuilder.create().uv(0, 0).cuboid(-6.0F, -1.0F, -1.0F, 6.0F, 2.0F, 1.0F), ModelTransform.NONE);
            root.addChild("hold", ModelPartBuilder.create().uv(0, 3).cuboid(2.0F, -1.0F, -1.0F, 2.0F, 2.0F, 1.0F), ModelTransform.NONE);
            for (int i = 0; i < N; i++) {
                // (each a texel of the game, one light and one dark)
                root.addChild("link" + i, ModelPartBuilder.create().uv(i % 2 == 0 ? 0 : 8, 8).cuboid(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.NONE);
            }
            return TexturedModelData.of(data, 16, 16);
        }

        /** How it hangs: in a bow while the door is shut, taut when it is pulled at, and straight down from its rail while the door stands open. */
        void hang(boolean open, float pull, float shake) {
            this.root.getChild("hold").visible = !open;
            for (int i = 0; i < N; i++) {
                float t = (i + 0.5F) / N, x, y, turn;
                if (open) {
                    x = -1.5F;
                    y = 1.5F + i;
                    turn = 1.5708F;
                } else {
                    float deep = 3.2F * (1.0F - pull);
                    x = -2.5F + 5.0F * t;
                    y = 4.0F * deep * t * (1.0F - t) + shake * 0.35F * MathHelper.sin(t * 9.0F);
                    turn = (float)Math.atan2(4.0 * deep * (1.0 - 2.0 * t), 5.0);
                }
                this.links[i].setPivot(x, y, -0.5F);
                this.links[i].roll = turn;
            }
        }

        @Override
        public void render(MatrixStack m, VertexConsumer buf, int light, int overlay, float r, float g, float b, float a) {
            this.root.render(m, buf, light, overlay, r, g, b, a);
        }
    }
}
