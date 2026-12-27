package com.windykindy49.dreamrift.hotel.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.hotel.HotelItems;
import net.fabricmc.fabric.api.client.model.loading.v1.FabricBakedModelManager;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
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
            return HotelForms.robe();
        }
    }

    /** The slippers: a sole, a cap over the toes, the heel bare. */
    public static final class Slippers extends BipedEntityModel<LivingEntity> {
        public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("hotel_slippers"), "main");

        public Slippers(ModelPart root) {
            super(root);
        }

        public static TexturedModelData texturedModelData() {
            return HotelForms.slippers();
        }
    }

    /** The cap of the staff: a stiff band, a flat crown, a peak and a badge. */
    public static final class Cap extends BipedEntityModel<LivingEntity> {
        public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("hotel_livery_cap"), "main");

        public Cap(ModelPart root) {
            super(root);
        }

        public static TexturedModelData texturedModelData() {
            return HotelForms.livery_cap();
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
            return HotelForms.livery_coat();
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
            return HotelForms.livery_trousers();
        }
    }

    /** The shoes of the staff: black, so clean that a lamp is to be seen in each, under white spats with three buttons. */
    public static final class Shoes extends BipedEntityModel<LivingEntity> {
        public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("hotel_livery_shoes"), "main");

        public Shoes(ModelPart root) {
            super(root);
        }

        public static TexturedModelData texturedModelData() {
            return HotelForms.livery_shoes();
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
