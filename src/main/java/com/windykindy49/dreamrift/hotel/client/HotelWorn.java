package com.windykindy49.dreamrift.hotel.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.hotel.HotelItems;
import net.fabricmc.fabric.api.client.model.loading.v1.FabricBakedModelManager;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

/** What is worn and carried out of the hotel: the robe with its shawl collar and its belt, the slippers, and the umbrella, which is rolled up in a pocket and open in the hand. */
public final class HotelWorn {
    static final Identifier OPEN = Dreamrift.id("item/hotel_umbrella_open"), ROLLED = Dreamrift.id("item/hotel_umbrella_rolled");
    private static final Identifier ROBE = Dreamrift.id("textures/entity/hotel_robe.png"), SLIPPERS = Dreamrift.id("textures/entity/hotel_slippers.png");

    private HotelWorn() {
    }

    /** The robe: it hangs to the knee, and its skirts go with the legs. */
    public static final class Robe extends BipedEntityModel<LivingEntity> {
        public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("hotel_robe"), "main");

        public Robe(ModelPart root) {
            super(root);
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            data.getRoot().addChild("head", ModelPartBuilder.create(), ModelTransform.NONE);
            data.getRoot().addChild("hat", ModelPartBuilder.create(), ModelTransform.NONE);
            ModelPartData body = data.getRoot().addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new Dilation(0.42F)), ModelTransform.NONE);
            body.addChild("collar", ModelPartBuilder.create().uv(40, 13).cuboid(-4.0F, -0.6F, -2.0F, 8.0F, 3.0F, 4.0F, new Dilation(0.72F)), ModelTransform.NONE);
            body.addChild("lapel", ModelPartBuilder.create().uv(24, 15).cuboid(-2.0F, 2.6F, -2.6F, 4.0F, 6.0F, 1.0F, new Dilation(0.05F)), ModelTransform.NONE);
            body.addChild("belt", ModelPartBuilder.create().uv(0, 16).cuboid(-4.0F, 8.6F, -2.0F, 8.0F, 2.0F, 4.0F, new Dilation(0.66F)), ModelTransform.NONE);
            body.addChild("tie", ModelPartBuilder.create().uv(56, 0).cuboid(0.5F, 9.4F, -3.1F, 1.0F, 6.0F, 1.0F).uv(56, 7).cuboid(-1.5F, 9.2F, -3.2F, 3.0F, 2.0F, 1.0F), ModelTransform.NONE);
            ModelPartData right = data.getRoot().addChild("right_arm", ModelPartBuilder.create().uv(24, 0).cuboid(-3.0F, -2.0F, -2.0F, 4.0F, 11.0F, 4.0F, new Dilation(0.46F)), ModelTransform.pivot(-5.0F, 2.0F, 0.0F));
            right.addChild("right_cuff", ModelPartBuilder.create().uv(34, 20).cuboid(-3.0F, 6.8F, -2.0F, 4.0F, 2.0F, 4.0F, new Dilation(0.72F)), ModelTransform.NONE);
            ModelPartData left = data.getRoot().addChild("left_arm", ModelPartBuilder.create().uv(24, 0).mirrored().cuboid(-1.0F, -2.0F, -2.0F, 4.0F, 11.0F, 4.0F, new Dilation(0.46F)), ModelTransform.pivot(5.0F, 2.0F, 0.0F));
            left.addChild("left_cuff", ModelPartBuilder.create().uv(34, 20).mirrored().cuboid(-1.0F, 6.8F, -2.0F, 4.0F, 2.0F, 4.0F, new Dilation(0.72F)), ModelTransform.NONE);
            data.getRoot().addChild("right_leg", ModelPartBuilder.create().uv(40, 0).cuboid(-2.0F, -0.8F, -2.0F, 4.0F, 9.0F, 4.0F, new Dilation(0.52F)), ModelTransform.pivot(-1.9F, 12.0F, 0.0F));
            data.getRoot().addChild("left_leg", ModelPartBuilder.create().uv(40, 0).mirrored().cuboid(-2.0F, -0.8F, -2.0F, 4.0F, 9.0F, 4.0F, new Dilation(0.50F)), ModelTransform.pivot(1.9F, 12.0F, 0.0F));
            return TexturedModelData.of(data, 64, 64);
        }
    }

    /** The slippers: a sole, a cap over the toes, the heel bare. */
    public static final class Slippers extends BipedEntityModel<LivingEntity> {
        public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("hotel_slippers"), "main");

        public Slippers(ModelPart root) {
            super(root);
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            for (String name : new String[]{"head", "hat", "body", "right_arm", "left_arm"}) {
                data.getRoot().addChild(name, ModelPartBuilder.create(), ModelTransform.NONE);
            }
            data.getRoot().addChild("right_leg", ModelPartBuilder.create().uv(0, 0).cuboid(-2.0F, 11.0F, -3.4F, 4.0F, 1.0F, 6.0F, new Dilation(0.22F)).uv(0, 7).cuboid(-2.0F, 8.9F, -3.4F, 4.0F, 2.0F, 4.0F, new Dilation(0.30F)), ModelTransform.pivot(-1.9F, 12.0F, 0.0F));
            data.getRoot().addChild("left_leg", ModelPartBuilder.create().uv(0, 0).mirrored().cuboid(-2.0F, 11.0F, -3.4F, 4.0F, 1.0F, 6.0F, new Dilation(0.20F)).uv(0, 7).mirrored().cuboid(-2.0F, 8.9F, -3.4F, 4.0F, 2.0F, 4.0F, new Dilation(0.28F)), ModelTransform.pivot(1.9F, 12.0F, 0.0F));
            return TexturedModelData.of(data, 32, 32);
        }
    }

    static void register() {
        EntityModelLayerRegistry.registerModelLayer(Robe.LAYER, Robe::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(Slippers.LAYER, Slippers::texturedModelData);
        ArmorRenderer.register(new ArmorRenderer() {
            private Robe robe;

            @Override
            public void render(MatrixStack matrices, VertexConsumerProvider consumers, ItemStack stack, LivingEntity entity, EquipmentSlot slot, int light, BipedEntityModel<LivingEntity> like) {
                if (this.robe == null) {
                    this.robe = new Robe(MinecraftClient.getInstance().getEntityModelLoader().getModelPart(Robe.LAYER));
                }
                like.copyBipedStateTo(this.robe);
                this.robe.setVisible(true);
                ArmorRenderer.renderPart(matrices, consumers, light, stack, this.robe, ROBE);
            }
        }, HotelItems.ROBE);
        ArmorRenderer.register(new ArmorRenderer() {
            private Slippers slippers;

            @Override
            public void render(MatrixStack matrices, VertexConsumerProvider consumers, ItemStack stack, LivingEntity entity, EquipmentSlot slot, int light, BipedEntityModel<LivingEntity> like) {
                if (this.slippers == null) {
                    this.slippers = new Slippers(MinecraftClient.getInstance().getEntityModelLoader().getModelPart(Slippers.LAYER));
                }
                like.copyBipedStateTo(this.slippers);
                this.slippers.setVisible(true);
                ArmorRenderer.renderPart(matrices, consumers, light, stack, this.slippers, SLIPPERS);
            }
        }, HotelItems.SLIPPERS);
        BuiltinItemRendererRegistry.INSTANCE.register(HotelItems.UMBRELLA, (stack, mode, matrices, consumers, light, overlay) -> {
            boolean hand = mode.isFirstPerson() || mode == ModelTransformationMode.THIRD_PERSON_LEFT_HAND || mode == ModelTransformationMode.THIRD_PERSON_RIGHT_HAND;
            boolean left = mode == ModelTransformationMode.THIRD_PERSON_LEFT_HAND || mode == ModelTransformationMode.FIRST_PERSON_LEFT_HAND;
            MinecraftClient client = MinecraftClient.getInstance();
            BakedModel model = ((FabricBakedModelManager)client.getBakedModelManager()).getModel(hand ? OPEN : ROLLED);
            if (model != null) {
                // (the game has already gone to the corner of the thing; we go back to its middle, and it does the same for the model)
                matrices.push();
                matrices.translate(0.5F, 0.5F, 0.5F);
                client.getItemRenderer().renderItem(stack, mode, left, matrices, consumers, light, overlay, model);
                matrices.pop();
            }
        });
    }
}
