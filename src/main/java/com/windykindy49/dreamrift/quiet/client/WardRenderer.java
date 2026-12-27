package com.windykindy49.dreamrift.quiet.client;

import com.windykindy49.dreamrift.quiet.entity.WardEntity;
import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.TexturedRenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.CatEntityRenderer;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.feature.VillagerClothingFeatureRenderer;
import net.minecraft.client.render.entity.model.CatEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.model.VillagerResemblingModel;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.CatEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtOps;
import net.minecraft.registry.Registries;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.village.VillagerData;
import net.minecraft.world.World;

/**
 * Whoever sleeps on the island, in the bed they sleep in at home, under a quilt of its colour. How deep they sleep is seen by how they breathe; what they need, by where the quilt lies. The bed
 * is drawn with them, since it can be rocked.
 */
final class WardRenderer extends EntityRenderer<WardEntity> {
    private static final Identifier SKIN = new Identifier("textures/entity/villager/villager.png"), LIDS = QuietRenderers.skin("lids_villager"), CAT_LIDS = QuietRenderers.skin("lids_cat");
    private static final Identifier IRON = new Identifier("textures/entity/iron_golem/iron_golem.png"), IRON_LIDS = QuietRenderers.skin("lids_golem");
    private static final Identifier[] RUST = {QuietRenderers.skin("rust_1"), QuietRenderers.skin("rust_2"), QuietRenderers.skin("rust_3")};
    private static final Identifier DEEP = new Identifier("textures/entity/warden/warden.png"), DEEP_LIGHTS = new Identifier("textures/entity/warden/warden_bioluminescent_layer.png"), DEEP_SPOTS = new Identifier("textures/entity/warden/warden_pulsating_spots_1.png"),
        DEEP_HEART = new Identifier("textures/entity/warden/warden_heart.png");
    private static final Identifier[] QUILTS = new Identifier[16];
    private static final float DOT = 1.0F / 16.0F;

    /**
     * Where the five lengths of the quilt lie, from the chin to the feet, for each of the four ways it can be: drawn up, slid to the waist, down to the knees and over the edge, on the floor. For each: how far to the
     * side, how high over whoever lies under it (of the last: over the mattress), how far along from where it begins, how it leans along, and how across; all in dots and degrees.
     */
    private static final float[][][] LIES = {
        {{0.0F, 0.0F, 0.0F, -4.0F, 0.0F}, {0.0F, 0.1F, 5.0F, 2.0F, 0.0F}, {0.0F, 0.0F, 10.0F, 4.0F, 0.0F}, {0.0F, 0.1F, 15.0F, 1.0F, 0.0F}, {0.0F, 0.0F, 20.0F, 5.0F, 0.0F}},
        {{0.4F, 1.1F, 8.0F, 24.0F, 2.0F}, {0.8F, 1.6F, 11.0F, -20.0F, -2.0F}, {0.5F, 1.0F, 14.4F, 17.0F, 2.0F}, {0.3F, 0.5F, 18.0F, -9.0F, 0.0F}, {0.0F, 0.2F, 21.6F, 8.0F, 0.0F}},
        {{4.6F, 0.6F, 15.0F, 26.0F, 16.0F}, {4.0F, 1.6F, 17.0F, -24.0F, 12.0F}, {3.0F, 1.9F, 19.2F, 20.0F, 9.0F}, {2.0F, 0.9F, 21.2F, -14.0F, 7.0F}, {1.4F, 0.2F, 23.4F, 10.0F, 5.0F}},
        {{17.6F, -7.6F, 10.0F, 7.0F, 3.0F}, {16.6F, -6.0F, 12.6F, -10.0F, -5.0F}, {17.8F, -5.0F, 14.6F, 12.0F, 6.0F}, {16.4F, -4.4F, 17.4F, -8.0F, -4.0F}, {17.4F, -6.6F, 20.6F, 9.0F, 3.0F}}};
    /** How high whoever lies there is, so far from the middle of the bed towards its foot (the quilt being two dots thick, its middle is one above them): a grown one, and a child. */
    private static final float[][] GROWN = {{-8.0F, 8.7F}, {-1.0F, 8.5F}, {4.0F, 7.6F}, {14.0F, 7.3F}, {17.0F, 6.6F}}, CHILD = {{-10.0F, 6.2F}, {-4.0F, 6.0F}, {4.6F, 5.3F}, {8.4F, 1.5F}, {17.0F, 1.2F}},
        PLAYER = {{-8.0F, 5.3F}, {-1.0F, 5.1F}, {4.0F, 4.7F}, {14.0F, 4.7F}, {17.0F, 4.2F}};
    /** How the hems hang on each: down the sides of the bed, half lifted, or flat on the floor. */
    private static final float[] HANGS = {82.0F, 58.0F, 40.0F, 9.0F};

    static {
        for (int i = 0; i < 16; i++) {
            QUILTS[i] = QuietRenderers.skin("quilt_" + i);
        }
    }

    private final ModelPart bedHead, bedFoot, quilt, folkRoot, head, body, arms, rightLeg, leftLeg;
    private final ModelPart[] seg = new ModelPart[5], hemL = new ModelPart[5], hemR = new ModelPart[5];
    private final VillagerResemblingModel<VillagerEntity> folk;
    private final PlayerEntityModel<AbstractClientPlayerEntity> wide, slim;
    private final ModelPart iron, deep;
    /** How far he has drawn himself up, before he turns over. */
    private float heaves;
    /** How far his feelers are up, who hears everything. */
    private float pricks;
    private final VillagerClothingFeatureRenderer<VillagerEntity, VillagerResemblingModel<VillagerEntity>> clothes;
    private final Map<WardEntity, LivingEntity> likes = new WeakHashMap<>();

    WardRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.bedHead = context.getPart(EntityModelLayers.BED_HEAD);
        this.bedFoot = context.getPart(EntityModelLayers.BED_FOOT);
        this.quilt = context.getPart(QuietRenderers.QUILT).getChild("all");
        for (int i = 0; i < 5; i++) {
            this.seg[i] = this.quilt.getChild("seg" + i);
            this.hemL[i] = this.seg[i].getChild("hem" + i + "_l");
            this.hemR[i] = this.seg[i].getChild("hem" + i + "_r");
        }
        this.folkRoot = context.getPart(EntityModelLayers.VILLAGER);
        this.folk = new VillagerResemblingModel<>(this.folkRoot);
        this.wide = new PlayerEntityModel<>(context.getPart(EntityModelLayers.PLAYER), false);
        this.slim = new PlayerEntityModel<>(context.getPart(EntityModelLayers.PLAYER_SLIM), true);
        this.iron = context.getPart(EntityModelLayers.IRON_GOLEM);
        ThingRenderer.sack(context.getPart(QuietRenderers.SACK));
        this.deep = context.getPart(EntityModelLayers.WARDEN);
        // (as far as there is anything of him to be seen)
        this.deep.getChild("bone").getChild("right_leg").visible = this.deep.getChild("bone").getChild("left_leg").visible = false;
        this.head = this.folkRoot.getChild("head");
        this.body = this.folkRoot.getChild("body");
        this.arms = this.folkRoot.getChild("arms");
        this.rightLeg = this.folkRoot.getChild("right_leg");
        this.leftLeg = this.folkRoot.getChild("left_leg");
        this.clothes = new VillagerClothingFeatureRenderer<>(new FeatureRendererContext<>() {
            @Override
            public VillagerResemblingModel<VillagerEntity> getModel() {
                return WardRenderer.this.folk;
            }

            @Override
            public Identifier getTexture(VillagerEntity entity) {
                return SKIN;
            }
        }, context.getResourceManager(), "villager");
        this.shadowRadius = 0.0F;
    }

    /** The lids of a cat that sleeps here. (No other cat has any.) */
    static void lids() {
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof CatEntityRenderer cat) {
                helper.register(new FeatureRenderer<CatEntity, CatEntityModel<CatEntity>>(cat) {
                    @Override
                    public void render(MatrixStack matrices, VertexConsumerProvider consumers, int light, CatEntity e, float limbAngle, float limbDistance, float tickDelta, float t, float headYaw, float headPitch) {
                        if (e instanceof Cat c && c.shut) {
                            this.getContextModel().render(matrices, consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(CAT_LIDS)), light, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
                        }
                    }
                });
            }
        });
    }

    @Override
    public Identifier getTexture(WardEntity w) {
        return SKIN;
    }

    // ------------------------------------------------------------------------------------------------ who it is

    /** A cat whose sleep is led from here: it lifts its head as far as it is told. */
    private static final class Cat extends CatEntity {
        private float down = 1.0F;
        private boolean shut = true;

        Cat(World world) {
            super(EntityType.CAT, world);
        }

        @Override
        public float getSleepAnimation(float tickDelta) {
            return this.down;
        }

        @Override
        public float getTailCurlAnimation(float tickDelta) {
            return this.down * (0.55F + 0.45F * MathHelper.sin(this.age * 0.04F));
        }

        @Override
        public float getHeadDownAnimation(float tickDelta) {
            return 0.0F;
        }
    }

    /** The one of the waking world, as it is looked: only to take clothes, coat and age from. It is nowhere, and does nothing. */
    private LivingEntity like(WardEntity w) {
        LivingEntity e = this.likes.get(w);
        NbtCompound looks = w.looks();
        if (e != null || looks.isEmpty()) {
            return e;
        }
        if (w.kind() == WardEntity.CAT) {
            Cat cat = new Cat(w.getWorld());
            Identifier variant = Identifier.tryParse(looks.getString("variant"));
            if (variant != null && Registries.CAT_VARIANT.containsId(variant)) {
                cat.setVariant(Registries.CAT_VARIANT.get(variant));
            }
            cat.setCollarColor(DyeColor.byId(looks.getInt("CollarColor")));
            cat.setTamed(looks.getBoolean("tame"));
            cat.setBreedingAge(looks.getInt("Age"));
            e = cat;
        } else {
            VillagerEntity v = new VillagerEntity(EntityType.VILLAGER, w.getWorld());
            VillagerData.CODEC.parse(NbtOps.INSTANCE, looks.get("VillagerData")).result().ifPresent(v::setVillagerData);
            v.setBreedingAge(looks.getInt("Age"));
            e = v;
        }
        this.likes.put(w, e);
        return e;
    }

    // ------------------------------------------------------------------------------------------------ how they are drawn

    @Override
    public void render(WardEntity w, float yaw, float delta, MatrixStack matrices, VertexConsumerProvider consumers, int light) {
        if (w.thing()) {
            ThingRenderer.render(w, delta, matrices, consumers, light);
            return;
        }
        LivingEntity like = plays(w) || w.kind() == WardEntity.GOLEM || w.kind() == WardEntity.WARDEN ? null : this.like(w);
        float t = w.age + delta, rocks = MathHelper.lerp(delta, w.rocksBefore, w.rocks), bare = MathHelper.lerp(delta, w.bareBefore, w.bare);
        matrices.push();
        // from here on +z is where the head is
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-w.facing().asRotation()));
        boolean bed = w.colour() >= 0;
        if (bed) {
            matrices.translate(0.0F, -0.5625F, 0.0F);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(MathHelper.sin(t * 0.185F) * rocks * 5.2F));
            this.bed(matrices, consumers, w.colour(), light);
            matrices.translate(0.0F, 0.5625F, 0.0F);
        }
        if (plays(w)) {
            this.player(w, delta, matrices, consumers, light);
        } else if (w.kind() == WardEntity.GOLEM) {
            this.golem(w, delta, matrices, consumers, light);
        } else if (w.kind() == WardEntity.WARDEN) {
            this.warden(w, delta, matrices, consumers, light);
        } else if (like instanceof Cat cat) {
            this.cat(w, cat, delta, matrices, consumers, light);
        } else if (like instanceof VillagerEntity v) {
            this.folk(w, v, delta, bare, matrices, consumers, light);
        }
        if (bed) {
            this.quilt(w, bare, delta, matrices, consumers, light);
        }
        matrices.pop();
        super.render(w, yaw, delta, matrices, consumers, light);
    }

    private void bed(MatrixStack matrices, VertexConsumerProvider consumers, int colour, int light) {
        VertexConsumer v = TexturedRenderLayers.BED_TEXTURES[colour].getVertexConsumer(consumers, RenderLayer::getEntitySolid);
        for (int part = 0; part < 2; part++) {
            matrices.push();
            matrices.translate(-0.5F, 0.5625F, part == 0 ? 0.0F : -1.0F);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
            matrices.translate(0.5F, 0.5F, 0.5F);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F));
            matrices.translate(-0.5F, -0.5F, -0.5F);
            (part == 0 ? this.bedHead : this.bedFoot).render(matrices, v, light, OverlayTexture.DEFAULT_UV);
            matrices.pop();
        }
    }

    private void folk(WardEntity w, VillagerEntity like, float delta, float bare, MatrixStack matrices, VertexConsumerProvider consumers, int light) {
        boolean baby = w.kind() == WardEntity.BABY;
        float t = w.age + delta, k = baby ? 0.5625F : 0.9375F, breath = w.breath(delta), turn = MathHelper.lerp(delta, w.turnBefore, w.turn), up = MathHelper.lerp(delta, w.upBefore, w.up);
        up = up * up * (3.0F - 2.0F * up);
        boolean snores = w.mood() == WardEntity.SNORES, cries = w.mood() == WardEntity.WHIMPERS;
        matrices.push();
        // the feet towards the foot of the bed, the head on the pillow
        matrices.translate(0.0F, (baby ? 0.155F : 0.245F) + breath * 0.004F, baby ? 0.90F - 34.0F * DOT * k : 0.965F - 34.0F * DOT * k);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(turn * 58.0F * (1.0F - up)));
        // one sits up from the hips
        float hip = 12.0F * DOT * k;
        matrices.translate(0.0F, hip, 0.0F);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-up * 80.0F));
        matrices.translate(0.0F, -hip, 0.0F);
        matrices.scale(-k, -k, k);
        matrices.translate(0.0F, -1.501F, 0.0F);
        this.head.setAngles(-0.06F + (snores ? -0.16F - Math.max(0.0F, breath) * 0.06F : 0.0F) + up * 0.05F, turn * 0.35F + up * MathHelper.sin(t * 0.18F) * 0.5F, (cries ? MathHelper.sin(t * 0.55F) * 0.22F : MathHelper.sin(t * 0.021F) * 0.05F) * (1.0F - up));
        // (a child has a large head for its body)
        float round = baby ? 1.16F : 1.0F;
        this.head.xScale = this.head.yScale = this.head.zScale = round;
        this.body.setAngles(0.0F, 0.0F, 0.0F);
        this.body.zScale = 1.0F + breath * (snores ? 0.075F : 0.045F);
        this.body.xScale = 1.0F + breath * 0.012F;
        this.arms.setAngles(-0.75F + breath * 0.03F, 0.0F, 0.0F);
        // (under the quilt one does not see them)
        this.arms.visible = up > 0.3F || bare > 0.75F;
        this.rightLeg.setAngles(-up * 1.396F + (cries ? MathHelper.sin(t * 0.5F) * 0.12F : 0.0F), up * 0.12F, 0.03F);
        this.leftLeg.setAngles(-up * 1.396F - (cries ? MathHelper.sin(t * 0.5F) * 0.12F : 0.0F), -up * 0.12F, -0.03F);
        this.folk.setHatVisible(true);
        this.folkRoot.render(matrices, consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(SKIN)), light, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
        this.clothes.render(matrices, consumers, light, like, 0.0F, 0.0F, delta, t, 0.0F, 0.0F);
        // eyes shut; whoever wakes has them wide open
        if (up < 0.12F && w.mood() != WardEntity.WAKES) {
            this.folkRoot.render(matrices, consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(LIDS)), light, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
        }
        matrices.pop();
    }

    /** Whether it is somebody who plays here themselves. */
    private static boolean plays(WardEntity w) {
        return w.kind() == WardEntity.SELF || w.kind() == WardEntity.FRIEND;
    }

    /** One's own figure in one's own skin, or that of a friend, with its eyes shut. */
    private void player(WardEntity w, float delta, MatrixStack matrices, VertexConsumerProvider consumers, int light) {
        NbtCompound looks = w.looks();
        MinecraftClient client = MinecraftClient.getInstance();
        if (!looks.containsUuid("player") || client.getNetworkHandler() == null) {
            return;
        }
        java.util.UUID id = looks.getUuid("player");
        PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(id);
        Identifier skin = entry != null ? entry.getSkinTexture() : DefaultSkinHelper.getTexture(id);
        PlayerEntityModel<AbstractClientPlayerEntity> m = "slim".equals(entry != null ? entry.getModel() : DefaultSkinHelper.getModel(id)) ? this.slim : this.wide;
        float t = w.age + delta, k = 0.9375F, breath = w.breath(delta), turn = MathHelper.lerp(delta, w.turnBefore, w.turn), up = MathHelper.lerp(delta, w.upBefore, w.up);
        up = up * up * (3.0F - 2.0F * up);
        matrices.push();
        matrices.translate(0.0F, 0.14F + breath * 0.004F, 0.965F - 32.0F * DOT * k);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(turn * 58.0F * (1.0F - up)));
        float hip = 12.0F * DOT * k;
        matrices.translate(0.0F, hip, 0.0F);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-up * 80.0F));
        matrices.translate(0.0F, -hip, 0.0F);
        matrices.scale(-k, -k, k);
        matrices.translate(0.0F, -1.501F, 0.0F);
        m.setVisible(true);
        m.child = m.sneaking = m.riding = false;
        m.head.setAngles(-0.10F + up * 0.05F, turn * 0.35F + up * MathHelper.sin(t * 0.18F) * 0.5F, MathHelper.sin(t * 0.021F) * 0.05F * (1.0F - up));
        m.body.setAngles(0.0F, 0.0F, 0.0F);
        m.body.zScale = 1.0F + breath * 0.05F;
        m.rightArm.setAngles(-up * 0.55F, 0.0F, 0.12F + breath * 0.015F);
        m.leftArm.setAngles(-up * 0.55F, 0.0F, -0.12F - breath * 0.015F);
        m.rightLeg.setAngles(-up * 1.396F, up * 0.12F, 0.03F);
        m.leftLeg.setAngles(-up * 1.396F, -up * 0.12F, -0.03F);
        m.hat.copyTransform(m.head);
        m.jacket.copyTransform(m.body);
        m.rightSleeve.copyTransform(m.rightArm);
        m.leftSleeve.copyTransform(m.leftArm);
        m.rightPants.copyTransform(m.rightLeg);
        m.leftPants.copyTransform(m.leftLeg);
        // (their eyes are shut; whoever wakes has them open)
        boolean shut = up < 0.12F && w.mood() != WardEntity.WAKES;
        m.render(matrices, consumers.getBuffer(RenderLayer.getEntityTranslucent(shut ? com.windykindy49.dreamrift.client.wonder.Skins.asleep(skin) : skin)), light, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
        m.body.zScale = 1.0F;
        matrices.pop();
    }

    /** Somebody of iron: he has sat down where he stood, his hands on the ground beside his knees and his chin on his chest. What water has done to him one sees on him. */
    private void golem(WardEntity w, float delta, MatrixStack matrices, VertexConsumerProvider consumers, int light) {
        float t = w.age + delta, breath = w.breath(delta), turn = MathHelper.lerp(delta, w.turnBefore, w.turn), up = MathHelper.lerp(delta, w.upBefore, w.up), lifts = w.mood() == WardEntity.HALF ? 1.0F : 0.0F;
        up = up * up * (3.0F - 2.0F * up);
        float sits = 1.0F - up;
        this.heaves += (lifts - this.heaves) * 0.06F;
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F + turn * 12.0F * sits));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(turn * 7.0F * sits + this.heaves * MathHelper.sin(t * 0.9F) * 1.2F));
        matrices.scale(-1.0F, -1.0F, 1.0F);
        matrices.translate(0.0F, -1.501F + sits * 0.625F - this.heaves * 0.10F, 0.0F);
        ModelPart head = this.iron.getChild("head"), body = this.iron.getChild("body"), right = this.iron.getChild("right_arm"), left = this.iron.getChild("left_arm"), rl = this.iron.getChild("right_leg"), ll = this.iron.getChild("left_leg");
        this.iron.traverse().forEach(ModelPart::resetTransform);
        head.setAngles(sits * (0.42F + breath * 0.035F - this.heaves * 0.3F), turn * 0.3F * sits + up * MathHelper.sin(t * 0.12F) * 0.4F, sits * MathHelper.sin(t * 0.017F) * 0.05F);
        head.pivotY += breath * 0.25F;
        right.setAngles(sits * (-0.80F + breath * 0.012F), 0.0F, sits * 0.06F);
        left.setAngles(sits * (-0.76F + breath * 0.012F), 0.0F, sits * -0.06F);
        right.pivotY += breath * 0.22F;
        left.pivotY += breath * 0.22F;
        rl.setAngles(sits * -1.45F, sits * 0.10F, 0.0F);
        ll.setAngles(sits * -1.45F, sits * -0.10F, 0.0F);
        this.iron.render(matrices, consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(IRON)), light, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
        if (w.cover() > 0) {
            this.iron.render(matrices, consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(RUST[Math.min(2, w.cover() - 1)])), light, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
        }
        if (up < 0.12F && w.mood() != WardEntity.WAKES) {
            this.iron.render(matrices, consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(IRON_LIDS)), light, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
        }
        matrices.pop();
        if (sits > 0.6F) {
            // and in his lap lies the poppy he has not found anybody for today
            matrices.push();
            matrices.translate(-0.10F, 0.34F, 0.42F);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(35.0F));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(68.0F));
            matrices.scale(0.6F, 0.6F, 0.6F);
            matrices.translate(-0.5F, 0.0F, -0.5F);
            MinecraftClient.getInstance().getBlockRenderManager().renderBlockAsEntity(net.minecraft.block.Blocks.POPPY.getDefaultState(), matrices, consumers, light, OverlayTexture.DEFAULT_UV);
            matrices.pop();
        }
    }

    /** He under the sculk, up to his chest in it: he has laid his head down on his arms, and whatever glows on him does so with his heart. His feelers never sleep altogether. */
    private void warden(WardEntity w, float delta, MatrixStack matrices, VertexConsumerProvider consumers, int light) {
        float sunk = MathHelper.lerp(delta, w.sunkBefore, w.sunk);
        if (sunk > 0.99F) {
            return;
        }
        sunk = sunk * sunk * (3.0F - 2.0F * sunk);
        float t = w.age + delta, breath = w.breath(delta), turn = MathHelper.lerp(delta, w.turnBefore, w.turn), beat = MathHelper.lerp(delta, w.beatBefore, w.beat);
        boolean listens = w.mood() == WardEntity.HALF;
        this.pricks += ((listens ? 1.0F : 0.0F) - this.pricks) * 0.12F;
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F + turn * 9.0F));
        matrices.scale(-1.0F, -1.0F, 1.0F);
        matrices.translate(0.0F, -1.501F + sunk * 1.45F, 0.0F);
        ModelPart bone = this.deep.getChild("bone"), body = bone.getChild("body"), head = body.getChild("head"), right = body.getChild("right_arm"), left = body.getChild("left_arm");
        this.deep.traverse().forEach(ModelPart::resetTransform);
        bone.pivotY += 21.5F - breath * 0.55F;
        body.setAngles(0.35F + breath * 0.018F, 0.0F, turn * 0.05F);
        // (whoever is scratched there leans into the hand)
        float likes = MathHelper.lerp(delta, w.rocksBefore, w.rocks);
        head.setAngles(0.98F - breath * 0.03F - this.pricks * 0.12F, turn * 0.22F, turn * 0.14F + likes * (0.16F + 0.05F * MathHelper.sin(t * 0.5F)));
        right.setAngles(-1.22F - breath * 0.015F, -0.70F, 0.0F);
        left.setAngles(-1.22F - breath * 0.015F, 0.70F, 0.0F);
        float feels = MathHelper.sin(t * 0.045F) * 0.05F + this.pricks * MathHelper.cos(t * 2.25F) * 0.30F;
        head.getChild("right_tendril").pitch = -feels;
        head.getChild("left_tendril").pitch = feels;
        body.getChild("right_ribcage").yaw = -0.10F - breath * 0.07F;
        body.getChild("left_ribcage").yaw = 0.10F + breath * 0.07F;
        this.deep.render(matrices, consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(DEEP)), light, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
        this.deep.render(matrices, consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(DEEP_LIGHTS)), light, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 0.40F + 0.45F * beat + 0.15F * this.pricks);
        this.deep.render(matrices, consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(DEEP_SPOTS)), light, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, beat * 0.8F);
        this.deep.render(matrices, consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(DEEP_HEART)), light, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, beat);
        matrices.pop();
    }

    private void cat(WardEntity w, Cat cat, float delta, MatrixStack matrices, VertexConsumerProvider consumers, int light) {
        float breath = w.breath(delta), up = MathHelper.lerp(delta, w.upBefore, w.up);
        boolean half = w.mood() == WardEntity.HALF;
        cat.age = w.age;
        cat.down += (1.0F - up - (half ? 0.22F : 0.0F) - cat.down) * 0.08F;
        cat.shut = !half && up < 0.2F;
        cat.setPosition(w.getX(), w.getY(), w.getZ());
        cat.prevYaw = cat.bodyYaw = cat.prevBodyYaw = cat.headYaw = cat.prevHeadYaw = 0.0F;
        cat.setYaw(0.0F);
        matrices.push();
        matrices.scale(1.0F + breath * 0.012F, 1.0F + breath * 0.035F, 1.0F);
        this.dispatcher.getRenderer(cat).render(cat, 0.0F, delta, matrices, consumers, light);
        matrices.pop();
    }

    // ------------------------------------------------------------------------------------------------ the quilt

    private static float between(float bare, int seg, int what) {
        int a = MathHelper.clamp((int)bare, 0, 2);
        float f = MathHelper.clamp(bare - a, 0.0F, 1.0F);
        f = f * f * (3.0F - 2.0F * f);
        return MathHelper.lerp(f, LIES[a][seg][what], LIES[a + 1][seg][what]);
    }

    private static float over(float[][] whom, float along) {
        int k = 0;
        while (k < whom.length - 2 && along > whom[k + 1][0]) {
            k++;
        }
        return MathHelper.lerp(MathHelper.clamp((along - whom[k][0]) / (whom[k + 1][0] - whom[k][0]), 0.0F, 1.0F), whom[k][1], whom[k + 1][1]);
    }

    private void quilt(WardEntity w, float bare, float delta, MatrixStack matrices, VertexConsumerProvider consumers, int light) {
        boolean baby = w.kind() == WardEntity.BABY;
        float breath = w.breath(delta), turn = MathHelper.lerp(delta, w.turnBefore, w.turn), up = MathHelper.lerp(delta, w.upBefore, w.up);
        // whoever sits up throws it off themselves
        bare = Math.max(bare, up * 1.6F);
        // it slides to the side where there is room for it
        Direction side = w.facing().rotateYCounterclockwise();
        float s = this.room(w, side) ? 1.0F : this.room(w, side.getOpposite()) ? -1.0F : 1.0F;
        // from the chin on; over a child it is lower, and beyond its feet it lies flat
        float begins = baby ? -8.6F : -4.6F;
        int a = MathHelper.clamp((int)bare, 0, 2);
        float hang = MathHelper.lerp(MathHelper.clamp(bare - a, 0.0F, 1.0F), HANGS[a], HANGS[a + 1]);
        for (int i = 0; i < 5; i++) {
            ModelPart p = this.seg[i];
            float along = begins + between(bare, i, 2), on = MathHelper.clamp(3.0F - bare, 0.0F, 1.0F), high = between(bare, i, 1) + on * over(baby ? CHILD : plays(w) ? PLAYER : GROWN, along);
            if (i < 2) {
                high += breath * 0.34F * on * (baby ? 0.7F : 1.0F);
            }
            p.setPivot((between(bare, i, 0) + 0.0F) * s + turn * 0.9F * on, -high, along);
            p.setAngles(-between(bare, i, 3) * 0.017453292F, 0.0F, -between(bare, i, 4) * 0.017453292F * s - turn * 0.10F * on);
            float sway = MathHelper.sin((w.age + delta) * 0.07F + i * 1.1F) * 1.6F;
            this.hemL[i].roll = (hang + sway) * 0.017453292F;
            this.hemR[i].roll = -(hang - sway) * 0.017453292F;
        }
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180.0F));
        this.quilt.render(matrices, consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(QUILTS[MathHelper.clamp(w.colour(), 0, 15)])), light, OverlayTexture.DEFAULT_UV);
        matrices.pop();
    }

    private boolean room(WardEntity w, Direction side) {
        BlockPos p = BlockPos.ofFloored(w.getX() + side.getOffsetX() * 1.1, w.getY() - 0.3, w.getZ() + side.getOffsetZ() * 1.1);
        return w.getWorld().getBlockState(p).getCollisionShape(w.getWorld(), p).isEmpty();
    }
}
