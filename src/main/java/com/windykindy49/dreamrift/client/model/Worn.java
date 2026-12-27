package com.windykindy49.dreamrift.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Compat;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.function.Function;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.EntityModelLoader;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/** What one wears of the mod, each thing in a form of its own over the body of its wearer: a cloak that hangs and flies, a mantle with threads, a mask that is only a face, boots of cloud. */
public final class Worn {
    private Worn() {
    }

    /** What all of them share: the seven parts of a body, which take their places from the body that wears them. */
    public abstract static class Piece extends BipedEntityModel<LivingEntity> {
        protected Piece(ModelPart root) {
            super(root);
            this.setVisible(false);
        }

        /** Called when the parts stand as the wearer does: what hangs is moved here. delta: how far the frame is into the tick. */
        protected void hang(LivingEntity entity, float delta) {
        }

        /** How far what hangs from the shoulders is blown back: by going, by falling, and a little by breath. */
        protected static float blown(LivingEntity entity, float delta) {
            float speed = MathHelper.clamp(entity.limbAnimator.getSpeed(delta), 0.0F, 1.0F);
            float step = MathHelper.sin(entity.limbAnimator.getPos(delta) * 0.6662F) * 0.07F * speed;
            float fall = entity.isOnGround() || entity.isTouchingWater() ? 0.0F : (float)MathHelper.clamp(-entity.getVelocity().y * 1.1, -0.06, 0.9);
            float breath = MathHelper.sin((entity.age + delta) * 0.067F) * 0.012F;
            return entity.isFallFlying() || entity.isInSwimmingPose() ? 0.10F + breath : 0.09F + speed * 0.62F + step + fall + breath;
        }
    }

    /** The cloak of midnight: a cape from the shoulders to the ankles, a hood thrown back, a clasp. */
    public static class Cloak extends Piece {
        public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("worn_cloak"), "main");
        private final ModelPart cape, hem;

        public Cloak(ModelPart root) {
            super(root);
            this.body.visible = this.rightArm.visible = this.leftArm.visible = true;
            this.cape = this.body.getChild("cape");
            this.hem = this.cape.getChild("hem");
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData top = data.getRoot();
            top.addChild("head", ModelPartBuilder.create(), ModelTransform.NONE);
            top.addChild("hat", ModelPartBuilder.create(), ModelTransform.NONE);
            top.addChild("right_leg", ModelPartBuilder.create(), ModelTransform.pivot(-1.9F, 12.0F, 0.0F));
            top.addChild("left_leg", ModelPartBuilder.create(), ModelTransform.pivot(1.9F, 12.0F, 0.0F));
            // the yoke over the shoulders, two lapels, the clasp between them
            ModelPartData body = top.addChild("body", ModelPartBuilder.create().uv(46, 0).cuboid(-5.0F, -0.8F, -3.0F, 10.0F, 5.0F, 6.0F)
                .uv(78, 0).cuboid(-5.0F, 4.2F, -3.0F, 3.0F, 8.0F, 1.0F).uv(86, 0).cuboid(2.0F, 4.2F, -3.0F, 3.0F, 8.0F, 1.0F)
                .uv(118, 0).cuboid(-1.5F, 0.4F, -3.8F, 3.0F, 2.0F, 1.0F), ModelTransform.NONE);
            body.addChild("hood", ModelPartBuilder.create().uv(94, 7).cuboid(-3.5F, 0.0F, 0.0F, 7.0F, 4.0F, 3.0F), ModelTransform.of(0.0F, -1.2F, 2.6F, -0.35F, 0.0F, 0.0F));
            ModelPartData cape = body.addChild("cape", ModelPartBuilder.create().uv(0, 0).cuboid(-5.5F, 0.0F, 0.0F, 11.0F, 15.0F, 1.0F), ModelTransform.of(0.0F, 0.2F, 2.4F, 0.1F, 0.0F, 0.0F));
            cape.addChild("hem", ModelPartBuilder.create().uv(94, 0).cuboid(-5.5F, 0.0F, -0.5F, 11.0F, 6.0F, 1.0F), ModelTransform.of(0.0F, 14.9F, 0.5F, 0.05F, 0.0F, 0.0F));
            top.addChild("right_arm", ModelPartBuilder.create().uv(24, 0).cuboid(-4.0F, -3.0F, -3.0F, 5.0F, 7.0F, 6.0F), ModelTransform.pivot(-5.0F, 2.0F, 0.0F));
            top.addChild("left_arm", ModelPartBuilder.create().uv(24, 0).mirrored().cuboid(-1.0F, -3.0F, -3.0F, 5.0F, 7.0F, 6.0F), ModelTransform.pivot(5.0F, 2.0F, 0.0F));
            return TexturedModelData.of(data, 128, 32);
        }

        @Override
        protected void hang(LivingEntity entity, float delta) {
            float back = blown(entity, delta);
            this.cape.pitch = back + (this.sneaking ? 0.12F : 0.0F);
            this.hem.pitch = back * 0.30F + MathHelper.sin((entity.age + delta) * 0.11F) * 0.035F;
            this.cape.roll = MathHelper.sin(entity.limbAnimator.getPos(delta) * 0.3331F) * 0.03F * Math.min(1.0F, entity.limbAnimator.getSpeed(delta));
        }
    }

    /** The mantle of the weaver: a short cape woven aslant, fringed, closed with a fang; loose threads hang from it, each with a needle at its end. */
    public static class Mantle extends Piece {
        public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("worn_mantle"), "main");
        private final ModelPart back;
        private final ModelPart[] threads = new ModelPart[3];

        public Mantle(ModelPart root) {
            super(root);
            this.body.visible = this.rightArm.visible = this.leftArm.visible = true;
            this.back = this.body.getChild("back");
            for (int i = 0; i < 3; i++) {
                this.threads[i] = this.back.getChild("thread" + i);
            }
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData top = data.getRoot();
            top.addChild("head", ModelPartBuilder.create(), ModelTransform.NONE);
            top.addChild("hat", ModelPartBuilder.create(), ModelTransform.NONE);
            top.addChild("right_leg", ModelPartBuilder.create(), ModelTransform.pivot(-1.9F, 12.0F, 0.0F));
            top.addChild("left_leg", ModelPartBuilder.create(), ModelTransform.pivot(1.9F, 12.0F, 0.0F));
            // a rolled collar, the yoke, the fang it is closed with and the button of gold that holds the fang
            ModelPartData body = top.addChild("body", ModelPartBuilder.create().uv(82, 0).cuboid(-4.5F, -1.4F, -3.5F, 9.0F, 2.0F, 7.0F).uv(46, 0).cuboid(-5.0F, 0.6F, -3.0F, 10.0F, 5.0F, 6.0F)
                .uv(122, 6).cuboid(-1.0F, 0.8F, -3.9F, 2.0F, 2.0F, 1.0F), ModelTransform.NONE);
            body.addChild("fang", ModelPartBuilder.create().uv(122, 0).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(0.0F, 2.2F, -3.5F, -0.06F, 0.0F, 0.0F));
            body.addChild("front", ModelPartBuilder.create().uv(82, 9).cuboid(-5.5F, 0.0F, -0.5F, 11.0F, 6.0F, 1.0F), ModelTransform.of(0.0F, 4.0F, -3.0F, -0.07F, 0.0F, 0.0F));
            ModelPartData back = body.addChild("back", ModelPartBuilder.create().uv(22, 0).cuboid(-5.5F, 0.0F, 0.0F, 11.0F, 11.0F, 1.0F), ModelTransform.of(0.0F, 0.6F, 2.5F, 0.09F, 0.0F, 0.0F));
            back.addChild("thread0", ModelPartBuilder.create().uv(114, 0).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 7.0F, 1.0F), ModelTransform.pivot(-3.6F, 10.4F, 0.5F));
            back.addChild("thread1", ModelPartBuilder.create().uv(78, 0).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 9.0F, 1.0F), ModelTransform.pivot(0.4F, 10.4F, 0.5F));
            back.addChild("thread2", ModelPartBuilder.create().uv(118, 0).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F), ModelTransform.pivot(3.8F, 10.4F, 0.5F));
            top.addChild("right_arm", ModelPartBuilder.create().uv(0, 0).cuboid(-4.0F, -3.0F, -3.0F, 5.0F, 8.0F, 6.0F), ModelTransform.pivot(-5.0F, 2.0F, 0.0F));
            top.addChild("left_arm", ModelPartBuilder.create().uv(0, 0).mirrored().cuboid(-1.0F, -3.0F, -3.0F, 5.0F, 8.0F, 6.0F), ModelTransform.pivot(5.0F, 2.0F, 0.0F));
            return TexturedModelData.of(data, 128, 32);
        }

        @Override
        protected void hang(LivingEntity entity, float delta) {
            float back = blown(entity, delta), t = entity.age + delta;
            this.back.pitch = 0.04F + back * 0.55F + (this.sneaking ? 0.08F : 0.0F);
            for (int i = 0; i < 3; i++) {
                this.threads[i].pitch = back * 0.35F + MathHelper.sin(t * (0.07F + i * 0.013F) + i * 2.1F) * 0.06F;
                this.threads[i].roll = MathHelper.sin(t * (0.05F + i * 0.011F) + i * 1.3F) * 0.07F;
            }
        }
    }

    /** The mask of the sleepwalker: a face with shut eyes before the face, and the cord it is tied with. */
    public static class Mask extends Piece {
        public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("worn_mask"), "main");

        public Mask(ModelPart root) {
            super(root);
            this.head.visible = true;
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData top = data.getRoot();
            // the face, the brow and the nose that stand out of it, what goes round to the temples, the cord and its knot
            top.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-4.5F, -8.6F, -5.4F, 9.0F, 9.0F, 1.0F).uv(30, 9).cuboid(-0.5F, -4.6F, -6.2F, 1.0F, 2.0F, 1.0F)
                .uv(52, 0).cuboid(-4.5F, -7.6F, -4.4F, 1.0F, 7.0F, 2.0F).uv(58, 0).mirrored().cuboid(3.5F, -7.6F, -4.4F, 1.0F, 7.0F, 2.0F)
                .uv(20, 0).cuboid(-4.0F, -5.0F, -4.0F, 8.0F, 1.0F, 8.0F, new Dilation(0.35F)).uv(24, 9).cuboid(-1.0F, -5.5F, 4.2F, 2.0F, 2.0F, 1.0F)
                .uv(20, 9).cuboid(-1.5F, -4.0F, 4.39F, 1.0F, 5.0F, 0.0F, Figures.FORE).cuboid(-1.5F, -4.0F, 4.41F, 1.0F, 5.0F, 0.0F, Figures.HIND).uv(22, 9).cuboid(0.5F, -4.0F, 4.39F, 1.0F, 4.0F, 0.0F, Figures.FORE).cuboid(0.5F, -4.0F, 4.41F, 1.0F, 4.0F, 0.0F, Figures.HIND), ModelTransform.NONE);
            top.addChild("hat", ModelPartBuilder.create(), ModelTransform.NONE);
            top.addChild("body", ModelPartBuilder.create(), ModelTransform.NONE);
            top.addChild("right_arm", ModelPartBuilder.create(), ModelTransform.pivot(-5.0F, 2.0F, 0.0F));
            top.addChild("left_arm", ModelPartBuilder.create(), ModelTransform.pivot(5.0F, 2.0F, 0.0F));
            top.addChild("right_leg", ModelPartBuilder.create(), ModelTransform.pivot(-1.9F, 12.0F, 0.0F));
            top.addChild("left_leg", ModelPartBuilder.create(), ModelTransform.pivot(1.9F, 12.0F, 0.0F));
            return TexturedModelData.of(data, 64, 32);
        }
    }

    /** Boots of cloud: soft, high in the ankle, with a tuft of cloud on the outer side of each and a sole that is wider than the foot. */
    public static class Boots extends Piece {
        public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("worn_boots"), "main");

        public Boots(ModelPart root) {
            super(root);
            this.rightLeg.visible = this.leftLeg.visible = true;
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData top = data.getRoot();
            top.addChild("head", ModelPartBuilder.create(), ModelTransform.NONE);
            top.addChild("hat", ModelPartBuilder.create(), ModelTransform.NONE);
            top.addChild("body", ModelPartBuilder.create(), ModelTransform.NONE);
            top.addChild("right_arm", ModelPartBuilder.create(), ModelTransform.pivot(-5.0F, 2.0F, 0.0F));
            top.addChild("left_arm", ModelPartBuilder.create(), ModelTransform.pivot(5.0F, 2.0F, 0.0F));
            // the shaft, its rolled edge, the foot, the sole, and two tufts at the ankle
            top.addChild("right_leg", ModelPartBuilder.create().uv(22, 0).cuboid(-2.7F, 5.6F, -2.5F, 5.0F, 4.0F, 5.0F).uv(42, 0).cuboid(-3.2F, 4.4F, -3.0F, 5.0F, 2.0F, 6.0F)
                .uv(0, 0).cuboid(-2.7F, 8.4F, -3.6F, 5.0F, 3.0F, 6.0F).uv(0, 9).cuboid(-3.2F, 11.2F, -4.0F, 5.0F, 1.0F, 7.0F)
                .uv(42, 8).cuboid(-3.7F, 6.8F, -0.6F, 1.0F, 2.0F, 3.0F).uv(50, 8).cuboid(-4.1F, 5.6F, 1.0F, 1.0F, 2.0F, 2.0F), ModelTransform.pivot(-1.9F, 12.0F, 0.0F));
            top.addChild("left_leg", ModelPartBuilder.create().uv(22, 0).mirrored().cuboid(-2.3F, 5.6F, -2.5F, 5.0F, 4.0F, 5.0F).uv(42, 0).cuboid(-1.8F, 4.4F, -3.0F, 5.0F, 2.0F, 6.0F)
                .uv(0, 0).cuboid(-2.3F, 8.4F, -3.6F, 5.0F, 3.0F, 6.0F).uv(0, 9).cuboid(-1.8F, 11.2F, -4.0F, 5.0F, 1.0F, 7.0F)
                .uv(42, 8).cuboid(2.7F, 6.8F, -0.6F, 1.0F, 2.0F, 3.0F).uv(50, 8).cuboid(3.1F, 5.6F, 1.0F, 1.0F, 2.0F, 2.0F), ModelTransform.pivot(1.9F, 12.0F, 0.0F));
            return TexturedModelData.of(data, 64, 32);
        }
    }

    /** The dreamer's amulet, where a mod gives a place for it about the neck: a cord that comes down to an eye in gold. */
    public static class Amulet extends Piece {
        public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("worn_amulet"), "main");
        private final ModelPart eye;

        public Amulet(ModelPart root) {
            super(root);
            this.body.visible = true;
            this.eye = this.body.getChild("eye");
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData top = data.getRoot();
            top.addChild("head", ModelPartBuilder.create(), ModelTransform.NONE);
            top.addChild("hat", ModelPartBuilder.create(), ModelTransform.NONE);
            ModelPartData body = top.addChild("body", ModelPartBuilder.create().uv(0, 5).cuboid(-3.5F, -0.1F, -2.31F, 7.0F, 4.0F, 0.0F, Figures.FORE).cuboid(-3.5F, -0.1F, -2.29F, 7.0F, 4.0F, 0.0F, Figures.HIND).uv(0, 0).cuboid(-3.5F, -0.11F, -2.3F, 7.0F, 0.0F, 5.0F, Figures.TOP).cuboid(-3.5F, -0.09F, -2.3F, 7.0F, 0.0F, 5.0F, Figures.UNDER), ModelTransform.NONE);
            body.addChild("eye", ModelPartBuilder.create().uv(24, 0).cuboid(-1.5F, 0.0F, -0.6F, 3.0F, 2.0F, 1.0F), ModelTransform.pivot(0.0F, 3.6F, -2.3F));
            top.addChild("right_arm", ModelPartBuilder.create(), ModelTransform.pivot(-5.0F, 2.0F, 0.0F));
            top.addChild("left_arm", ModelPartBuilder.create(), ModelTransform.pivot(5.0F, 2.0F, 0.0F));
            top.addChild("right_leg", ModelPartBuilder.create(), ModelTransform.pivot(-1.9F, 12.0F, 0.0F));
            top.addChild("left_leg", ModelPartBuilder.create(), ModelTransform.pivot(1.9F, 12.0F, 0.0F));
            return TexturedModelData.of(data, 32, 16);
        }

        @Override
        protected void hang(LivingEntity entity, float delta) {
            this.eye.roll = MathHelper.sin(entity.limbAnimator.getPos(delta) * 0.6662F) * 0.16F * Math.min(1.0F, entity.limbAnimator.getSpeed(delta));
            this.eye.pitch = this.sneaking ? -0.35F : -0.04F;
        }
    }

    /** What is worn in the slots of Trinkets, on players. */
    private static final class Slots extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {
        private static final Identifier MASK = Dreamrift.id("textures/entity/worn_mask.png"), AMULET = Dreamrift.id("textures/entity/worn_amulet.png");
        private final Piece mask, amulet;

        private Slots(FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> context, EntityModelLoader forms) {
            super(context);
            this.mask = new Mask(forms.getModelPart(Mask.LAYER));
            this.amulet = new Amulet(forms.getModelPart(Amulet.LAYER));
        }

        @Override
        public void render(MatrixStack matrices, VertexConsumerProvider consumers, int light, AbstractClientPlayerEntity player, float limbAngle, float limbDistance, float tickDelta, float age, float headYaw,
            float headPitch) {
            if (player.isInvisible()) {
                return;
            }
            if (Compat.wears(player, ModItems.SLEEPWALKER_MASK) && !player.getEquippedStack(EquipmentSlot.HEAD).isOf(ModItems.SLEEPWALKER_MASK)) {
                this.draw(this.mask, MASK, matrices, consumers, light, player, tickDelta);
            }
            // (under a cloak or a breastplate it is not to be seen)
            if (player.getEquippedStack(EquipmentSlot.CHEST).isEmpty() && Compat.wears(player, ModItems.DREAMER_AMULET)) {
                this.draw(this.amulet, AMULET, matrices, consumers, light, player, tickDelta);
            }
        }

        @SuppressWarnings({"unchecked", "rawtypes"})
        private void draw(Piece piece, Identifier skin, MatrixStack matrices, VertexConsumerProvider consumers, int light, AbstractClientPlayerEntity player, float delta) {
            ((BipedEntityModel)this.getContextModel()).copyBipedStateTo(piece);
            piece.hang(player, delta);
            piece.render(matrices, consumers.getBuffer(RenderLayer.getArmorCutoutNoCull(skin)), light, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    // ------------------------------------------------------------------------------------------------ putting them on

    private static void wear(EntityModelLayer layer, EntityModelLayerRegistry.TexturedModelDataProvider form, Function<ModelPart, Piece> made, EquipmentSlot at, Item item) {
        EntityModelLayerRegistry.registerModelLayer(layer, form);
        Identifier skin = Dreamrift.id("textures/entity/" + layer.getId().getPath() + ".png");
        Piece[] piece = new Piece[1];
        ArmorRenderer.register((matrices, consumers, stack, entity, slot, light, wearer) -> {
            if (slot != at) {
                return;
            }
            if (piece[0] == null) {
                piece[0] = made.apply(MinecraftClient.getInstance().getEntityModelLoader().getModelPart(layer));
            }
            wearer.copyBipedStateTo(piece[0]);
            piece[0].hang(entity, MinecraftClient.getInstance().getTickDelta());
            ArmorRenderer.renderPart(matrices, consumers, light, stack, piece[0], skin);
        }, item);
    }

    public static void register() {
        wear(Cloak.LAYER, Cloak::texturedModelData, Cloak::new, EquipmentSlot.CHEST, ModItems.MIDNIGHT_CLOAK);
        wear(Mantle.LAYER, Mantle::texturedModelData, Mantle::new, EquipmentSlot.CHEST, ModItems.WEAVER_MANTLE);
        wear(Mask.LAYER, Mask::texturedModelData, Mask::new, EquipmentSlot.HEAD, ModItems.SLEEPWALKER_MASK);
        wear(Boots.LAYER, Boots::texturedModelData, Boots::new, EquipmentSlot.FEET, ModItems.CLOUD_BOOTS);
        EntityModelLayerRegistry.registerModelLayer(Amulet.LAYER, Amulet::texturedModelData);
        if (FabricLoader.getInstance().isModLoaded("trinkets")) {
            LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, features, context) -> {
                if (renderer instanceof PlayerEntityRenderer players) {
                    features.register(new Slots(players, context.getModelLoader()));
                }
            });
        }
    }
}
