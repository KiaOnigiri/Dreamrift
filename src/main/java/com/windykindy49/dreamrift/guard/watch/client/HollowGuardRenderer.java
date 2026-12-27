package com.windykindy49.dreamrift.guard.watch.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.guard.watch.HollowGuardEntity;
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
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import net.minecraft.client.render.entity.feature.ElytraFeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.feature.HeadFeatureRenderer;
import net.minecraft.client.render.entity.feature.HeldItemFeatureRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.EntityModelLoader;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.UseAction;
import net.minecraft.util.math.EulerAngle;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

/** Armour without anybody, a candle where the neck would be, and as it gets up and lies down again the wood it hung on. */
public class HollowGuardRenderer extends MobEntityRenderer<HollowGuardEntity, HollowGuardModel> {
    public static final EntityModelLayer CANDLE = new EntityModelLayer(Dreamrift.id("hollow_guard"), "candle"), SHELL = new EntityModelLayer(Dreamrift.id("hollow_guard"), "shell");
    private static final Identifier WOOD = new Identifier("textures/entity/armorstand/wood.png");
    private static final Identifier WAX = Dreamrift.id("textures/entity/hollow_candle.png"), FLAME = Dreamrift.id("textures/entity/hollow_flame.png");

    public HollowGuardRenderer(EntityRendererFactory.Context c) {
        super(c, new HollowGuardModel(c.getPart(EntityModelLayers.PLAYER_OUTER_ARMOR)), 0.4F);
        this.addFeature(new Wood(this, c.getPart(EntityModelLayers.ARMOR_STAND)));
        this.addFeature(new ArmorFeatureRenderer<>(this, new BipedEntityModel<>(c.getPart(EntityModelLayers.ARMOR_STAND_INNER_ARMOR)), new BipedEntityModel<>(c.getPart(EntityModelLayers.ARMOR_STAND_OUTER_ARMOR)), c.getModelManager()));
        this.addFeature(new HeldItemFeatureRenderer<>(this, c.getHeldItemRenderer()));
        this.addFeature(new ElytraFeatureRenderer<>(this, c.getModelLoader()));
        this.addFeature(new Head(this, c.getModelLoader(), c.getHeldItemRenderer()));
        this.addFeature(new Candle(this, c.getPart(CANDLE), c.getPart(SHELL)));
    }

    /** A stub of four heights, and the box of a head for the light that lies on the helmet: once a little within it, once a hair outside. */
    public static TexturedModelData candle() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        for (int i = 1; i <= 4; i++) {
            root.addChild("wax" + i, ModelPartBuilder.create().uv(0, 0).cuboid(-1.5F, 2.0F - i, -1.5F, 3.0F, i, 3.0F).uv(12, 0).cuboid(-0.5F, 1.0F - i, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.NONE);
        }
        return TexturedModelData.of(data, 16, 16);
    }

    public static TexturedModelData shell() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("within", ModelPartBuilder.create().uv(0, 0).cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new net.minecraft.client.model.Dilation(0.88F)), ModelTransform.NONE);
        root.addChild("edges", ModelPartBuilder.create().uv(0, 0).cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new net.minecraft.client.model.Dilation(1.04F)), ModelTransform.NONE);
        return TexturedModelData.of(data, 64, 32);
    }

    @Override
    public Identifier getTexture(HollowGuardEntity g) {
        return WOOD;
    }

    @Override
    protected RenderLayer getRenderLayer(HollowGuardEntity g, boolean body, boolean translucent, boolean outline) {
        return null;
    }

    @Override
    public void render(HollowGuardEntity g, float yaw, float delta, MatrixStack matrices, VertexConsumerProvider to, int light) {
        HollowGuardModel m = this.getModel();
        BipedEntityModel.ArmPose main = pose(g, Hand.MAIN_HAND), off = pose(g, Hand.OFF_HAND);
        if (main.isTwoHanded()) {
            off = g.getOffHandStack().isEmpty() ? BipedEntityModel.ArmPose.EMPTY : BipedEntityModel.ArmPose.ITEM;
        }
        boolean right = g.getMainArm() == Arm.RIGHT;
        m.rightArmPose = right ? main : off;
        m.leftArmPose = right ? off : main;
        float burns = burns(g, delta);
        this.shadowRadius = 0.4F * MathHelper.clamp(burns, 0.0F, 1.0F) * g.getScaleFactor();
        // by its own light it is seen in the dark, and no more than that
        int lit = LightmapTextureManager.pack(Math.max(LightmapTextureManager.getBlockLightCoordinates(light), Math.round(7.0F * Math.min(1.0F, burns))), LightmapTextureManager.getSkyLightCoordinates(light));
        super.render(g, yaw, delta, matrices, to, lit);
    }

    private static BipedEntityModel.ArmPose pose(HollowGuardEntity g, Hand hand) {
        ItemStack s = g.getStackInHand(hand);
        if (s.isEmpty()) {
            return BipedEntityModel.ArmPose.EMPTY;
        }
        if (g.isUsingItem() && g.getActiveHand() == hand) {
            UseAction a = s.getUseAction();
            if (a == UseAction.BLOCK) {
                return BipedEntityModel.ArmPose.BLOCK;
            } else if (a == UseAction.BOW) {
                return BipedEntityModel.ArmPose.BOW_AND_ARROW;
            } else if (a == UseAction.CROSSBOW) {
                return BipedEntityModel.ArmPose.CROSSBOW_CHARGE;
            } else if (a == UseAction.SPEAR) {
                return BipedEntityModel.ArmPose.THROW_SPEAR;
            }
        } else if (!g.handSwinging && s.isOf(Items.CROSSBOW) && CrossbowItem.isCharged(s)) {
            return BipedEntityModel.ArmPose.CROSSBOW_HOLD;
        }
        return BipedEntityModel.ArmPose.ITEM;
    }

    /** How high the flame stands: it catches with a leap, ducks under a blow, sinks with what the armour has taken, and is out when the stand is a stand again. */
    static float burns(HollowGuardEntity g, float delta) {
        float t = g.shown(delta), h = 1.0F;
        if (g.state() == HollowGuardEntity.RISES) {
            h = t < 3.0F ? 0.0F : HollowGuardModel.smooth((t - 3.0F) / 6.0F) + 0.45F * HollowGuardModel.hump(t, 5.0F, 15.0F);
        } else if (g.state() == HollowGuardEntity.SINKS) {
            h = 1.0F - HollowGuardModel.smooth((t - 13.0F) / 8.0F);
        }
        float hurt = MathHelper.clamp((g.hurtTime - delta) / 10.0F, 0.0F, 1.0F), changes = Math.abs(1.0F - 2.0F * g.cold(delta));
        return h * (1.0F - 0.66F * g.low(delta)) * (1.0F - 0.55F * hurt) * (0.25F + 0.75F * changes) * (0.62F + 0.38F * MathHelper.clamp(g.getHealth() / g.getMaxHealth(), 0.0F, 1.0F));
    }

    /** (A small stand has a head that is not as small as the rest of it.) */
    private static void toHead(HollowGuardModel model, MatrixStack matrices) {
        if (model.child) {
            matrices.scale(0.75F, 0.75F, 0.75F);
            matrices.translate(0.0F, 1.0F, 0.0F);
        }
        model.head.rotate(matrices);
    }

    // ------------------------------------------------------------------------------------------------ the wood

    /** The stand itself: it goes down into the floor as the armour gets off it, and comes up again to take it back. */
    private static final class Wood extends FeatureRenderer<HollowGuardEntity, HollowGuardModel> {
        private static final String[] PARTS = {"head", "body", "left_arm", "right_arm", "left_leg", "right_leg"};
        private final ModelPart root, head, plate;
        private final ModelPart[] posed = new ModelPart[PARTS.length], sticks;

        private Wood(FeatureRendererContext<HollowGuardEntity, HollowGuardModel> context, ModelPart root) {
            super(context);
            this.root = root;
            this.head = root.getChild("head");
            this.plate = root.getChild("base_plate");
            for (int i = 0; i < PARTS.length; i++) {
                this.posed[i] = root.getChild(PARTS[i]);
            }
            this.sticks = new ModelPart[]{root.getChild("right_body_stick"), root.getChild("left_body_stick"), root.getChild("shoulder_stick")};
            root.getChild("hat").visible = false;
        }

        @Override
        public void render(MatrixStack matrices, VertexConsumerProvider to, int light, HollowGuardEntity g, float limb, float far, float delta, float age, float yaw, float pitch) {
            float t = g.shown(delta), down;
            if (!g.wood()) {
                return;
            } else if (g.state() == HollowGuardEntity.RISES && t < 27.0F) {
                down = Math.max(0.0F, t - 11.0F) / 16.0F;
                down *= down;
            } else if (g.state() == HollowGuardEntity.SINKS) {
                down = 1.0F - MathHelper.clamp((t - 1.0F) / 14.0F, 0.0F, 1.0F);
                down *= down;
            } else {
                return;
            }
            for (int i = 0; i < PARTS.length; i++) {
                EulerAngle a = g.pose(i);
                turn(this.posed[i], a);
            }
            for (ModelPart s : this.sticks) {
                turn(s, g.pose(1));
            }
            this.posed[2].visible = this.posed[3].visible = g.woodenArms();
            this.plate.visible = g.woodenPlate();
            this.plate.yaw = -MathHelper.lerpAngleDegrees(delta, g.prevBodyYaw, g.bodyYaw) * MathHelper.RADIANS_PER_DEGREE;
            VertexConsumer v = to.getBuffer(RenderLayer.getEntityCutoutNoCull(WOOD));
            matrices.push();
            matrices.translate(0.0F, down * (g.isBaby() ? 1.1F : 2.15F), 0.0F);
            if (g.isBaby()) {
                matrices.push();
                matrices.scale(0.75F, 0.75F, 0.75F);
                matrices.translate(0.0F, 1.0F, 0.0F);
                this.head.render(matrices, v, light, OverlayTexture.DEFAULT_UV);
                matrices.pop();
                matrices.scale(0.5F, 0.5F, 0.5F);
                matrices.translate(0.0F, 1.5F, 0.0F);
                this.head.visible = false;
                this.root.render(matrices, v, light, OverlayTexture.DEFAULT_UV);
                this.head.visible = true;
            } else {
                this.root.render(matrices, v, light, OverlayTexture.DEFAULT_UV);
            }
            matrices.pop();
        }

        private static void turn(ModelPart p, EulerAngle a) {
            p.setAngles(a.getPitch() * MathHelper.RADIANS_PER_DEGREE, a.getYaw() * MathHelper.RADIANS_PER_DEGREE, a.getRoll() * MathHelper.RADIANS_PER_DEGREE);
        }
    }

    // ------------------------------------------------------------------------------------------------ what is on its head

    /** A carved pumpkin with a candle in it is lit. */
    private static final class Head extends HeadFeatureRenderer<HollowGuardEntity, HollowGuardModel> {
        private static final ItemStack LIT = new ItemStack(Items.JACK_O_LANTERN);
        private final HeldItemRenderer things;

        private Head(FeatureRendererContext<HollowGuardEntity, HollowGuardModel> context, EntityModelLoader forms, HeldItemRenderer things) {
            super(context, forms, things);
            this.things = things;
        }

        @Override
        public void render(MatrixStack matrices, VertexConsumerProvider to, int light, HollowGuardEntity g, float limb, float far, float delta, float age, float yaw, float pitch) {
            if (!g.getEquippedStack(EquipmentSlot.HEAD).isOf(Items.CARVED_PUMPKIN) || burns(g, delta) < 0.3F) {
                super.render(matrices, to, light, g, limb, far, delta, age, yaw, pitch);
                return;
            }
            matrices.push();
            if (g.isBaby()) {
                matrices.translate(0.0F, 0.03125F, 0.0F);
                matrices.scale(0.7F, 0.7F, 0.7F);
                matrices.translate(0.0F, 1.0F, 0.0F);
            }
            this.getContextModel().getHead().rotate(matrices);
            HeadFeatureRenderer.translate(matrices, false);
            this.things.renderItem(g, LIT, ModelTransformationMode.HEAD, false, matrices, to, LightmapTextureManager.pack(15, LightmapTextureManager.getSkyLightCoordinates(light)));
            matrices.pop();
        }
    }

    // ------------------------------------------------------------------------------------------------ the candle

    private static final class Candle extends FeatureRenderer<HollowGuardEntity, HollowGuardModel> {
        private final ModelPart[] wax = new ModelPart[4];
        private final ModelPart within, edges;

        private Candle(FeatureRendererContext<HollowGuardEntity, HollowGuardModel> context, ModelPart candle, ModelPart shell) {
            super(context);
            for (int i = 0; i < 4; i++) {
                this.wax[i] = candle.getChild("wax" + (i + 1));
            }
            this.within = shell.getChild("within");
            this.edges = shell.getChild("edges");
        }

        @Override
        public void render(MatrixStack matrices, VertexConsumerProvider to, int light, HollowGuardEntity g, float limb, float far, float delta, float age, float yaw, float pitch) {
            float burns = burns(g, delta), beats = 0.90F + 0.06F * MathHelper.sin(age * 0.37F + g.getId()) + 0.04F * MathHelper.sin(age * 1.13F);
            boolean cold = g.cold(delta) > 0.5F;
            // a flame stands upright however the helmet is held: which way that is on the screen is to be had from the guard itself
            Vector3f up = Alight.up(matrices);
            int left = MathHelper.clamp(MathHelper.ceil(g.wax() * 4.0F), 1, 4);
            matrices.push();
            toHead(this.getContextModel(), matrices);
            int shone = LightmapTextureManager.pack(Math.max(LightmapTextureManager.getBlockLightCoordinates(light), Math.round(14.0F * Math.min(1.0F, burns))), LightmapTextureManager.getSkyLightCoordinates(light));
            this.wax[left - 1].render(matrices, to.getBuffer(RenderLayer.getEntityCutoutNoCull(WAX)), shone, OverlayTexture.DEFAULT_UV);
            if (burns > 0.04F) {
                HelmetLight.Sheets s = g.getEquippedStack(EquipmentSlot.HEAD).getItem() instanceof ArmorItem a && a.getSlotType() == EquipmentSlot.HEAD ? HelmetLight.of(skin(a)) : null;
                float a = Math.min(1.0F, burns) * beats;
                if (s != null) {
                    this.within.render(matrices, new Alight(to.getBuffer(RenderLayer.getEntityTranslucentEmissive(cold ? s.coldWithin() : s.within())), up.x, up.y, up.z), LightmapTextureManager.MAX_LIGHT_COORDINATE, OverlayTexture.DEFAULT_UV,
                        0.84F, 0.84F, 0.84F, a);
                    // (in broad daylight nobody sees a candle on iron)
                    float day = g.getWorld() instanceof ClientWorld world ? LightmapTextureManager.getSkyLightCoordinates(light) / 15.0F * MathHelper.clamp((world.getSkyBrightness(delta) - 0.2F) / 0.8F, 0.0F, 1.0F) : 0.0F;
                    this.edges.render(matrices, new Alight(to.getBuffer(RenderLayer.getEntityTranslucentEmissive(cold ? s.coldEdges() : s.edges())), up.x, up.y, up.z), LightmapTextureManager.MAX_LIGHT_COORDINATE, OverlayTexture.DEFAULT_UV,
                        0.88F, 0.88F, 0.88F, a * (1.0F - 0.62F * day));
                }
                matrices.translate(0.0F, (1.6F - left) / 16.0F, 0.0F);
                flame(matrices, to.getBuffer(RenderLayer.getEntityTranslucentEmissive(FLAME)), burns * (0.94F + 0.06F * beats), Math.floorMod((int)(age * 0.31F) + g.getId(), 4), cold, up);
            }
            matrices.pop();
        }

        /** The skin of a helmet, by the rule of the game itself. */
        private static Identifier skin(ArmorItem a) {
            String name = "textures/models/armor/" + a.getMaterial().getName() + "_layer_1.png";
            Identifier id = Identifier.tryParse(name);
            return id == null ? new Identifier("missing") : id;
        }

        /** A flame that looks at whoever looks at it: a picture of eight by eight, with its foot on the wick. */
        private static void flame(MatrixStack matrices, VertexConsumer to, float high, int frame, boolean cold, Vector3f up) {
            VertexConsumer v = new Alight(to, up.x, up.y, up.z);
            float flat = (float)Math.sqrt(up.x * up.x + up.y * up.y), upX = flat < 0.2F ? 0.0F : up.x / flat, upY = flat < 0.2F ? 1.0F : up.y / flat;
            Matrix4f m = matrices.peek().getPositionMatrix();
            Vector4f at = m.transform(new Vector4f(0.0F, 0.0F, 0.0F, 1.0F));
            float px = new Vector3f(m.m00(), m.m01(), m.m02()).length() / 16.0F, w = 3.0F * px * (0.75F + 0.25F * high), h = 6.4F * px * high;
            float u = frame * 0.25F, t = cold ? 0.5F : 0.0F, ax = upY * w, ay = -upX * w, bx = upX * h, by = upY * h;
            corner(v, at.x - ax, at.y - ay, at.z, u, t + 0.5F);
            corner(v, at.x + ax, at.y + ay, at.z, u + 0.25F, t + 0.5F);
            corner(v, at.x + ax + bx, at.y + ay + by, at.z, u + 0.25F, t);
            corner(v, at.x - ax + bx, at.y - ay + by, at.z, u, t);
        }

        private static void corner(VertexConsumer v, float x, float y, float z, float u, float t) {
            v.vertex(x, y, z).color(255, 255, 255, 255).texture(u, t).overlay(OverlayTexture.DEFAULT_UV).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(0.0F, 1.0F, 0.0F).next();
        }
    }
}
