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
    private static final Identifier ROBE = Dreamrift.id("textures/entity/hotel_robe.png"), SLIPPERS = Dreamrift.id("textures/entity/hotel_slippers.png"), CAP = Dreamrift.id("textures/entity/hotel_livery_cap.png"),
        COAT = Dreamrift.id("textures/entity/hotel_livery_coat.png"), TROUSERS = Dreamrift.id("textures/entity/hotel_livery_trousers.png"), SHOES = Dreamrift.id("textures/entity/hotel_livery_shoes.png");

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

    /** The cap of the staff: a stiff band, a flat crown, a peak and a badge. */
    public static final class Cap extends BipedEntityModel<LivingEntity> {
        public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("hotel_livery_cap"), "main");

        public Cap(ModelPart root) {
            super(root);
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData head = data.getRoot().addChild("head", ModelPartBuilder.create().uv(0, 11).cuboid(-4.0F, -9.4F, -4.0F, 8.0F, 3.0F, 8.0F, new Dilation(0.62F)).uv(0, 0).cuboid(-5.0F, -11.4F, -4.6F, 10.0F, 2.0F, 9.0F, new Dilation(0.30F)), ModelTransform.NONE);
            head.addChild("peak", ModelPartBuilder.create().uv(32, 11).cuboid(-3.5F, 0.0F, -3.0F, 7.0F, 1.0F, 3.0F), ModelTransform.of(0.0F, -6.7F, -4.4F, 0.35F, 0.0F, 0.0F));
            head.addChild("badge", ModelPartBuilder.create().uv(32, 15).cuboid(-1.0F, -10.0F, -5.4F, 2.0F, 2.0F, 1.0F), ModelTransform.NONE);
            for (String name : new String[]{"hat", "body", "right_arm", "left_arm", "right_leg", "left_leg"}) {
                data.getRoot().addChild(name, ModelPartBuilder.create(), ModelTransform.NONE);
            }
            return TexturedModelData.of(data, 64, 32);
        }
    }

    /** The coat of the staff: two rows of buttons, epaulettes, cuffs with braid, and tails that go with the legs. */
    public static final class Coat extends BipedEntityModel<LivingEntity> {
        public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("hotel_livery_coat"), "main");
        private final ModelPart rightTail, leftTail;

        public Coat(ModelPart root) {
            super(root);
            this.rightTail = root.getChild("body").getChild("right_tail");
            this.leftTail = root.getChild("body").getChild("left_tail");
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            data.getRoot().addChild("head", ModelPartBuilder.create(), ModelTransform.NONE);
            data.getRoot().addChild("hat", ModelPartBuilder.create(), ModelTransform.NONE);
            ModelPartData body = data.getRoot().addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new Dilation(0.44F)), ModelTransform.NONE);
            body.addChild("collar", ModelPartBuilder.create().uv(24, 15).cuboid(-3.0F, -1.0F, -2.0F, 6.0F, 2.0F, 4.0F, new Dilation(0.60F)), ModelTransform.NONE);
            body.addChild("belt", ModelPartBuilder.create().uv(0, 16).cuboid(-4.0F, 9.6F, -2.0F, 8.0F, 2.0F, 4.0F, new Dilation(0.66F)).uv(44, 15).cuboid(-1.0F, 9.6F, -3.2F, 2.0F, 2.0F, 1.0F), ModelTransform.NONE);
            body.addChild("right_tail", ModelPartBuilder.create().uv(24, 21).cuboid(-2.2F, 0.0F, -0.5F, 4.0F, 9.0F, 1.0F, new Dilation(0.06F)), ModelTransform.pivot(-2.1F, 11.6F, 2.2F));
            body.addChild("left_tail", ModelPartBuilder.create().uv(24, 21).mirrored().cuboid(-1.8F, 0.0F, -0.5F, 4.0F, 9.0F, 1.0F, new Dilation(0.06F)), ModelTransform.pivot(2.1F, 11.6F, 2.2F));
            ModelPartData right = data.getRoot().addChild("right_arm", ModelPartBuilder.create().uv(24, 0).cuboid(-3.0F, -2.0F, -2.0F, 4.0F, 11.0F, 4.0F, new Dilation(0.48F)), ModelTransform.pivot(-5.0F, 2.0F, 0.0F));
            right.addChild("right_epaulette", ModelPartBuilder.create().uv(40, 0).cuboid(-4.4F, -2.9F, -2.5F, 5.0F, 1.0F, 5.0F).uv(40, 6).cuboid(-4.4F, -2.0F, -2.5F, 1.0F, 2.0F, 5.0F, new Dilation(-0.03F)), ModelTransform.NONE);
            right.addChild("right_cuff", ModelPartBuilder.create().uv(36, 22).cuboid(-3.0F, 6.4F, -2.0F, 4.0F, 2.0F, 4.0F, new Dilation(0.74F)), ModelTransform.NONE);
            ModelPartData left = data.getRoot().addChild("left_arm", ModelPartBuilder.create().uv(24, 0).mirrored().cuboid(-1.0F, -2.0F, -2.0F, 4.0F, 11.0F, 4.0F, new Dilation(0.48F)), ModelTransform.pivot(5.0F, 2.0F, 0.0F));
            left.addChild("left_epaulette", ModelPartBuilder.create().uv(40, 0).mirrored().cuboid(-0.6F, -2.9F, -2.5F, 5.0F, 1.0F, 5.0F).uv(40, 6).mirrored().cuboid(3.4F, -2.0F, -2.5F, 1.0F, 2.0F, 5.0F, new Dilation(-0.03F)), ModelTransform.NONE);
            left.addChild("left_cuff", ModelPartBuilder.create().uv(36, 22).mirrored().cuboid(-1.0F, 6.4F, -2.0F, 4.0F, 2.0F, 4.0F, new Dilation(0.74F)), ModelTransform.NONE);
            data.getRoot().addChild("right_leg", ModelPartBuilder.create(), ModelTransform.pivot(-1.9F, 12.0F, 0.0F));
            data.getRoot().addChild("left_leg", ModelPartBuilder.create(), ModelTransform.pivot(1.9F, 12.0F, 0.0F));
            return TexturedModelData.of(data, 64, 32);
        }

        /** The tails hang over the legs, and are pushed back by whichever goes back. */
        void swing() {
            float bent = this.body.pitch;
            this.rightTail.pitch = Math.max(0.0F, this.rightLeg.pitch) * 0.85F + 0.06F - bent;
            this.leftTail.pitch = Math.max(0.0F, this.leftLeg.pitch) * 0.85F + 0.06F - bent;
        }
    }

    /** The trousers of the staff: a stripe down the outside of each leg, and a crease in front. They lie closer than the coat, which falls over their waist. */
    public static final class Trousers extends BipedEntityModel<LivingEntity> {
        public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("hotel_livery_trousers"), "main");

        public Trousers(ModelPart root) {
            super(root);
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            for (String name : new String[]{"head", "hat", "right_arm", "left_arm"}) {
                data.getRoot().addChild(name, ModelPartBuilder.create(), ModelTransform.NONE);
            }
            data.getRoot().addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-4.0F, 8.0F, -2.0F, 8.0F, 4.0F, 4.0F, new Dilation(0.30F)), ModelTransform.NONE);
            data.getRoot().addChild("right_leg", ModelPartBuilder.create().uv(0, 8).cuboid(-2.0F, -0.2F, -2.0F, 4.0F, 11.0F, 4.0F, new Dilation(0.28F)).uv(16, 8).cuboid(-2.0F, 9.0F, -2.0F, 4.0F, 2.0F, 4.0F, new Dilation(0.42F)), ModelTransform.pivot(-1.9F, 12.0F, 0.0F));
            data.getRoot().addChild("left_leg", ModelPartBuilder.create().uv(0, 8).mirrored().cuboid(-2.0F, -0.2F, -2.0F, 4.0F, 11.0F, 4.0F, new Dilation(0.26F)).uv(16, 8).mirrored().cuboid(-2.0F, 9.0F, -2.0F, 4.0F, 2.0F, 4.0F, new Dilation(0.40F)), ModelTransform.pivot(1.9F, 12.0F, 0.0F));
            return TexturedModelData.of(data, 32, 32);
        }
    }

    /** The shoes of the staff: black, so clean that a lamp is to be seen in each, under white spats with three buttons. */
    public static final class Shoes extends BipedEntityModel<LivingEntity> {
        public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("hotel_livery_shoes"), "main");

        public Shoes(ModelPart root) {
            super(root);
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            for (String name : new String[]{"head", "hat", "body", "right_arm", "left_arm"}) {
                data.getRoot().addChild(name, ModelPartBuilder.create(), ModelTransform.NONE);
            }
            data.getRoot().addChild("right_leg", ModelPartBuilder.create().uv(0, 0).cuboid(-2.0F, 11.0F, -3.2F, 4.0F, 1.0F, 6.0F, new Dilation(0.34F)).uv(0, 7).cuboid(-2.0F, 9.7F, -3.0F, 4.0F, 1.0F, 3.0F, new Dilation(0.38F)).uv(0, 11).cuboid(-2.0F, 8.0F, -2.0F, 4.0F, 3.0F, 4.0F, new Dilation(0.52F)), ModelTransform.pivot(-1.9F, 12.0F, 0.0F));
            data.getRoot().addChild("left_leg", ModelPartBuilder.create().uv(0, 0).mirrored().cuboid(-2.0F, 11.0F, -3.2F, 4.0F, 1.0F, 6.0F, new Dilation(0.32F)).uv(0, 7).mirrored().cuboid(-2.0F, 9.7F, -3.0F, 4.0F, 1.0F, 3.0F, new Dilation(0.36F)).uv(0, 11).mirrored().cuboid(-2.0F, 8.0F, -2.0F, 4.0F, 3.0F, 4.0F, new Dilation(0.50F)), ModelTransform.pivot(1.9F, 12.0F, 0.0F));
            return TexturedModelData.of(data, 32, 32);
        }
    }

    /** Whatever is worn as it is drawn, with nothing of its own to move. */
    private static void worn(EntityModelLayer layer, java.util.function.Function<ModelPart, BipedEntityModel<LivingEntity>> of, Identifier skin, net.minecraft.item.Item item) {
        ArmorRenderer.register(new ArmorRenderer() {
            private BipedEntityModel<LivingEntity> model;

            @Override
            public void render(MatrixStack matrices, VertexConsumerProvider consumers, ItemStack stack, LivingEntity entity, EquipmentSlot slot, int light, BipedEntityModel<LivingEntity> like) {
                if (this.model == null) {
                    this.model = of.apply(MinecraftClient.getInstance().getEntityModelLoader().getModelPart(layer));
                }
                like.copyBipedStateTo(this.model);
                this.model.setVisible(true);
                ArmorRenderer.renderPart(matrices, consumers, light, stack, this.model, skin);
            }
        }, item);
    }

    static void register() {
        EntityModelLayerRegistry.registerModelLayer(Trousers.LAYER, Trousers::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(Shoes.LAYER, Shoes::texturedModelData);
        worn(Trousers.LAYER, Trousers::new, TROUSERS, HotelItems.LIVERY_TROUSERS);
        worn(Shoes.LAYER, Shoes::new, SHOES, HotelItems.LIVERY_SHOES);
        EntityModelLayerRegistry.registerModelLayer(Cap.LAYER, Cap::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(Coat.LAYER, Coat::texturedModelData);
        ArmorRenderer.register(new ArmorRenderer() {
            private Cap cap;

            @Override
            public void render(MatrixStack matrices, VertexConsumerProvider consumers, ItemStack stack, LivingEntity entity, EquipmentSlot slot, int light, BipedEntityModel<LivingEntity> like) {
                if (this.cap == null) {
                    this.cap = new Cap(MinecraftClient.getInstance().getEntityModelLoader().getModelPart(Cap.LAYER));
                }
                like.copyBipedStateTo(this.cap);
                this.cap.setVisible(true);
                ArmorRenderer.renderPart(matrices, consumers, light, stack, this.cap, CAP);
            }
        }, HotelItems.LIVERY_CAP);
        ArmorRenderer.register(new ArmorRenderer() {
            private Coat coat;

            @Override
            public void render(MatrixStack matrices, VertexConsumerProvider consumers, ItemStack stack, LivingEntity entity, EquipmentSlot slot, int light, BipedEntityModel<LivingEntity> like) {
                if (this.coat == null) {
                    this.coat = new Coat(MinecraftClient.getInstance().getEntityModelLoader().getModelPart(Coat.LAYER));
                }
                like.copyBipedStateTo(this.coat);
                this.coat.setVisible(true);
                this.coat.swing();
                ArmorRenderer.renderPart(matrices, consumers, light, stack, this.coat, COAT);
            }
        }, HotelItems.LIVERY_COAT);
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
