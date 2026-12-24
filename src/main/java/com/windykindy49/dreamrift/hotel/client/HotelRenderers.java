package com.windykindy49.dreamrift.hotel.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.hotel.HotelEntities;
import com.windykindy49.dreamrift.hotel.HotelItems;
import com.windykindy49.dreamrift.hotel.block.Fittings;
import com.windykindy49.dreamrift.hotel.block.HotelDoorBlock;
import com.windykindy49.dreamrift.hotel.entity.BellhopEntity;
import com.windykindy49.dreamrift.hotel.entity.CartEntity;
import com.windykindy49.dreamrift.hotel.entity.DancerEntity;
import com.windykindy49.dreamrift.hotel.entity.HotelCatEntity;
import com.windykindy49.dreamrift.hotel.entity.HotelSignEntity;
import com.windykindy49.dreamrift.hotel.entity.LiftmanEntity;
import com.windykindy49.dreamrift.hotel.entity.PapererEntity;
import com.windykindy49.dreamrift.hotel.entity.PorterEntity;
import com.windykindy49.dreamrift.hotel.entity.SleeperEntity;
import java.util.UUID;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EmptyEntityRenderer;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.feature.EyesFeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.world.World;

/** How the staff of the hotel, and those who only look like guests, are drawn. */
public final class HotelRenderers {
    private HotelRenderers() {
    }

    private static Identifier skin(String name) {
        return Dreamrift.id("textures/entity/" + name + ".png");
    }

    static void register() {
        EntityModelLayerRegistry.registerModelLayer(HotelModels.Porter.LAYER, HotelModels.Porter::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(HotelModels.Bellhop.LAYER, HotelModels.Bellhop::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(HotelModels.Cart.LAYER, HotelModels.Cart::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(HotelModels.Liftman.LAYER, HotelModels.Liftman::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(HotelModels.Cat.LAYER, HotelModels.Cat::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(HotelModels.Dancers.LAYER, HotelModels.Dancers::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(HotelModels.Cover.LAYER, HotelModels.Cover::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(HotelModels.Sign.LAYER, HotelModels.Sign::texturedModelData);
        EntityRendererRegistry.register(HotelEntities.PORTER, Porter::new);
        EntityRendererRegistry.register(HotelEntities.BELLHOP, Bellhop::new);
        EntityRendererRegistry.register(HotelEntities.CART, Cart::new);
        EntityRendererRegistry.register(HotelEntities.PAPERER, Paperer::new);
        EntityRendererRegistry.register(HotelEntities.LIFTMAN, Liftman::new);
        EntityRendererRegistry.register(HotelEntities.CAT, Cat::new);
        EntityRendererRegistry.register(HotelEntities.DANCER, Dancers::new);
        EntityRendererRegistry.register(HotelEntities.SLEEPER, Sleeper::new);
        EntityRendererRegistry.register(HotelEntities.SEAT, EmptyEntityRenderer::new);
        EntityRendererRegistry.register(HotelEntities.SIGN, Sign::new);
    }

    // ------------------------------------------------------------------------------------------------ the Porter

    public static final class Porter extends MobEntityRenderer<PorterEntity, HotelModels.Porter> {
        private static final Identifier SKIN = skin("hotel_porter");

        public Porter(EntityRendererFactory.Context context) {
            super(context, new HotelModels.Porter(context.getPart(HotelModels.Porter.LAYER)), 0.36F);
            // what he hands over is seen in his hand
            this.addFeature(new FeatureRenderer<>(this) {
                @Override
                public void render(MatrixStack m, VertexConsumerProvider consumers, int light, PorterEntity e, float limbAngle, float limbDistance, float tickDelta, float age, float headYaw, float headPitch) {
                    if (e.mood() != PorterEntity.HANDS || e.moodAge < 4 || e.moodAge > 40) {
                        return;
                    }
                    m.push();
                    this.getContextModel().hand(m);
                    m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-90.0F));
                    m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F));
                    m.translate(0.0F, 0.12F, 0.03F);
                    m.scale(0.42F, 0.42F, 0.42F);
                    context.getItemRenderer().renderItem(new ItemStack(HotelItems.CARD), ModelTransformationMode.FIXED, light, OverlayTexture.DEFAULT_UV, m, consumers, e.getWorld(), 0);
                    m.pop();
                }
            });
        }

        @Override
        public Identifier getTexture(PorterEntity e) {
            return SKIN;
        }
    }

    // ------------------------------------------------------------------------------------------------ the bellhop

    public static final class Bellhop extends MobEntityRenderer<BellhopEntity, HotelModels.Bellhop> {
        private static final Identifier SKIN = skin("hotel_bellhop");
        private static final RenderLayer EYES = RenderLayer.getEyes(skin("hotel_bellhop_eyes"));

        public Bellhop(EntityRendererFactory.Context context) {
            super(context, new HotelModels.Bellhop(context.getPart(HotelModels.Bellhop.LAYER)), 0.42F);
            this.addFeature(new EyesFeatureRenderer<>(this) {
                @Override
                public RenderLayer getEyesTexture() {
                    return EYES;
                }
            });
            // what he has taken, or brings, is held up for all to see
            this.addFeature(new FeatureRenderer<>(this) {
                @Override
                public void render(MatrixStack m, VertexConsumerProvider consumers, int light, BellhopEntity e, float limbAngle, float limbDistance, float tickDelta, float age, float headYaw, float headPitch) {
                    ItemStack s = e.holds();
                    if (s.isEmpty()) {
                        return;
                    }
                    boolean tray = e.serving(), high = !tray && (e.state() == BellhopEntity.RUNS || e.state() == BellhopEntity.SERVES);
                    m.push();
                    this.getContextModel().load(m, high);
                    if (tray) {
                        m.translate(0.0F, -3.4F / 16.0F, -2.6F / 16.0F);
                    }
                    m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180.0F));
                    m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(tray ? 180.0F : MathHelper.sin(age * 0.2F) * 12.0F));
                    m.scale(tray ? 1.15F : 0.9F, tray ? 1.15F : 0.9F, tray ? 1.15F : 0.9F);
                    context.getItemRenderer().renderItem(s, ModelTransformationMode.GROUND, light, OverlayTexture.DEFAULT_UV, m, consumers, e.getWorld(), e.getId());
                    m.pop();
                }
            });
        }

        @Override
        public Identifier getTexture(BellhopEntity e) {
            return SKIN;
        }
    }

    // ------------------------------------------------------------------------------------------------ the cart

    public static final class Cart extends MobEntityRenderer<CartEntity, HotelModels.Cart> {
        private static final Identifier SKIN = skin("hotel_cart");
        private static final RenderLayer LIGHT = RenderLayer.getEyes(skin("hotel_cart_light"));

        public Cart(EntityRendererFactory.Context context) {
            super(context, new HotelModels.Cart(context.getPart(HotelModels.Cart.LAYER)), 0.75F);
            this.addFeature(new EyesFeatureRenderer<>(this) {
                @Override
                public RenderLayer getEyesTexture() {
                    return LIGHT;
                }
            });
        }

        @Override
        public Identifier getTexture(CartEntity e) {
            return SKIN;
        }

        /** It brings a lantern along: it is never quite dark about it, though the lamps have gone out. */
        @Override
        protected int getBlockLight(CartEntity e, BlockPos pos) {
            return Math.max(9, super.getBlockLight(e, pos));
        }

        @Override
        protected float getLyingAngle(CartEntity e) {
            return 0.0F;
        }
    }

    // ------------------------------------------------------------------------------------------------ the Liftman

    public static final class Liftman extends MobEntityRenderer<LiftmanEntity, HotelModels.Liftman> {
        private static final Identifier SKIN = skin("hotel_liftman");

        public Liftman(EntityRendererFactory.Context context) {
            super(context, new HotelModels.Liftman(context.getPart(HotelModels.Liftman.LAYER)), 0.0F);
        }

        @Override
        public Identifier getTexture(LiftmanEntity e) {
            return SKIN;
        }
    }

    // ------------------------------------------------------------------------------------------------ the cat

    public static final class Cat extends MobEntityRenderer<HotelCatEntity, HotelModels.Cat> {
        private static final Identifier SKIN = skin("hotel_cat"), ASLEEP = skin("hotel_cat_asleep");
        private static final RenderLayer EYES = RenderLayer.getEyes(skin("hotel_cat_eyes"));

        public Cat(EntityRendererFactory.Context context) {
            super(context, new HotelModels.Cat(context.getPart(HotelModels.Cat.LAYER)), 0.26F);
            this.addFeature(new FeatureRenderer<>(this) {
                @Override
                public void render(MatrixStack m, VertexConsumerProvider consumers, int light, HotelCatEntity e, float limbAngle, float limbDistance, float tickDelta, float age, float headYaw, float headPitch) {
                    if (e.state() != HotelCatEntity.SLEEPS && !shut(e)) {
                        this.getContextModel().render(m, consumers.getBuffer(EYES), 15728640, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
                    }
                }
            });
        }

        /** Now and then it shuts its eyes for a moment, slowly, as cats do to those they trust. */
        private static boolean shut(HotelCatEntity e) {
            return e.state() != HotelCatEntity.HISSES && (e.age + e.getId() * 13) % 130 < 9;
        }

        @Override
        public Identifier getTexture(HotelCatEntity e) {
            return e.state() == HotelCatEntity.SLEEPS || shut(e) ? ASLEEP : SKIN;
        }

        @Override
        protected void scale(HotelCatEntity e, MatrixStack m, float delta) {
            m.scale(0.86F, 0.86F, 0.86F);
        }
    }

    // ------------------------------------------------------------------------------------------------ the dancers

    public static final class Dancers extends MobEntityRenderer<DancerEntity, HotelModels.Dancers> {
        private static final Identifier[] SKINS = {skin("hotel_dancer_0"), skin("hotel_dancer_1"), skin("hotel_dancer_2"), skin("hotel_dancer_3")};
        private static final RenderLayer EYES = RenderLayer.getEyes(skin("hotel_dancer_eyes"));

        public Dancers(EntityRendererFactory.Context context) {
            super(context, new HotelModels.Dancers(context.getPart(HotelModels.Dancers.LAYER)), 0.0F);
            this.addFeature(new FeatureRenderer<>(this) {
                @Override
                public void render(MatrixStack m, VertexConsumerProvider consumers, int light, DancerEntity e, float limbAngle, float limbDistance, float tickDelta, float age, float headYaw, float headPitch) {
                    if (e.state() == DancerEntity.LOOKS) {
                        this.getContextModel().render(m, consumers.getBuffer(EYES), 15728640, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
                    }
                }
            });
        }

        @Override
        public Identifier getTexture(DancerEntity e) {
            return SKINS[Math.floorMod(e.look(), SKINS.length)];
        }

        @Override
        protected RenderLayer getRenderLayer(DancerEntity e, boolean showBody, boolean translucent, boolean showOutline) {
            return RenderLayer.getEntityTranslucent(this.getTexture(e));
        }

        @Override
        protected void scale(DancerEntity e, MatrixStack m, float delta) {
            // a finger's breadth over the floor
            m.translate(0.0F, -0.05F + MathHelper.sin((e.age + delta) * 0.05F + e.getId()) * 0.03F, 0.0F);
        }
    }

    // ------------------------------------------------------------------------------------------------ the sleeper

    /** Oneself, asleep: one's own figure in one's own skin with the lids down, a cover to the breast, a key in the hand that lies on it. */
    public static final class Sleeper extends EntityRenderer<SleeperEntity> {
        private static final Identifier COVER = skin("hotel_cover");
        private final PlayerEntityModel<AbstractClientPlayerEntity> wide, slim;
        private final ModelPart cover;
        private final EntityRendererFactory.Context context;

        public Sleeper(EntityRendererFactory.Context context) {
            super(context);
            this.context = context;
            this.wide = new PlayerEntityModel<>(context.getPart(EntityModelLayers.PLAYER), false);
            this.slim = new PlayerEntityModel<>(context.getPart(EntityModelLayers.PLAYER_SLIM), true);
            this.cover = context.getPart(HotelModels.Cover.LAYER);
        }

        private static PlayerListEntry entry(SleeperEntity e) {
            UUID owner = e.owner();
            MinecraftClient client = MinecraftClient.getInstance();
            return owner == null || client.getNetworkHandler() == null ? null : client.getNetworkHandler().getPlayerListEntry(owner);
        }

        @Override
        public Identifier getTexture(SleeperEntity e) {
            PlayerListEntry entry = entry(e);
            return entry != null ? entry.getSkinTexture() : e.owner() == null ? DefaultSkinHelper.getTexture() : DefaultSkinHelper.getTexture(e.owner());
        }

        @Override
        public void render(SleeperEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider consumers, int light) {
            PlayerListEntry entry = entry(e);
            String kind = entry != null ? entry.getModel() : e.owner() != null ? DefaultSkinHelper.getModel(e.owner()) : "default";
            PlayerEntityModel<AbstractClientPlayerEntity> model = "slim".equals(kind) ? this.slim : this.wide;
            float age = e.age + delta;
            int stirs = e.stirs();
            // sound asleep the breath is long; stirring it stops for a moment, and starts again
            float breath = stirs == 0 ? MathHelper.sin(age * 0.055F) : stirs == 1 ? MathHelper.sin(age * 0.055F) * 0.15F : 0.0F;
            model.setVisible(false);
            model.child = false;
            model.sneaking = false;
            model.head.visible = model.hat.visible = model.body.visible = model.jacket.visible = model.rightArm.visible = model.rightSleeve.visible = true;
            float toss = stirs == 1 ? MathHelper.sin(age * 0.11F) : 0.0F;
            if (stirs == 2) {
                // it has sat up from the neck, and looks at whoever is there
                net.minecraft.entity.player.PlayerEntity who = MinecraftClient.getInstance().player;
                float to = who == null ? 0.0F : MathHelper.wrapDegrees((float)(MathHelper.atan2(who.getZ() - e.getZ(), who.getX() - e.getX()) * 180.0 / Math.PI) - 90.0F - e.getYaw() - 180.0F);
                model.head.setAngles(0.62F, 0.0F, MathHelper.clamp(to, -70.0F, 70.0F) * 0.017453292F);
            } else {
                model.head.setAngles(0.10F + breath * 0.015F, 0.30F + toss * 0.45F, 0.04F);
            }
            model.hat.copyTransform(model.head);
            model.body.setAngles(0.0F, 0.0F, 0.0F);
            model.jacket.copyTransform(model.body);
            model.rightArm.setAngles(-0.46F - breath * 0.02F, 0.0F, -0.34F);
            model.rightSleeve.copyTransform(model.rightArm);
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - e.getYaw()));
            m.push();
            m.translate(0.0F, 0.16F + breath * 0.006F, 1.42F);
            // on the back, the face up
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
            m.scale(-0.9375F, -0.9375F, 0.9375F);
            m.translate(0.0F, -1.501F, 0.0F);
            Identifier skin = this.getTexture(e);
            VertexConsumer buf = consumers.getBuffer(RenderLayer.getEntityTranslucent(skin));
            model.render(m, buf, light, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
            if (stirs < 2) {
                m.push();
                model.head.rotate(m);
                lids(m, consumers.getBuffer(RenderLayer.getEntityTranslucent(skin)), light);
                m.pop();
            }
            if (e.hasKey()) {
                m.push();
                model.rightArm.rotate(m);
                m.translate(-0.05F, 0.64F, -0.13F);
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(200.0F));
                m.scale(0.45F, 0.45F, 0.45F);
                this.context.getItemRenderer().renderItem(new ItemStack(HotelItems.KEY), ModelTransformationMode.FIXED, light, OverlayTexture.DEFAULT_UV, m, consumers, e.getWorld(), 0);
                m.pop();
            }
            m.pop();
            // the cover, of the colour of the bed
            m.push();
            m.translate(0.0F, 0.02F, 0.16F);
            m.scale(1.0F, -1.0F, 1.0F);
            m.scale(1.0F, 1.0F + breath * 0.03F, 1.0F);
            float[] c = {0.70F, 0.18F, 0.20F};
            BlockState bed = e.getWorld().getBlockState(BlockPos.ofFloored(e.getX(), e.getY() - 0.3, e.getZ()));
            if (bed.getBlock() instanceof Fittings.HotelBed) {
                DyeColor d = bed.get(Fittings.HotelBed.COLOR);
                c = d.getColorComponents().clone();
            }
            VertexConsumer cloth = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(COVER));
            this.cover.getChild("cover").render(m, cloth, light, OverlayTexture.DEFAULT_UV, 0.25F + c[0] * 0.75F, 0.25F + c[1] * 0.75F, 0.25F + c[2] * 0.75F, 1.0F);
            this.cover.getChild("sheet").render(m, cloth, light, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
            m.pop();
            m.pop();
            if (stirs == 0 && e.age % 42 == 0 && !MinecraftClient.getInstance().isPaused() && delta < 0.6F && e.lastZ != e.age) {
                e.lastZ = e.age;
                Direction head = Direction.fromRotation(e.getYaw());
                e.getWorld().addParticle(com.windykindy49.dreamrift.registry.ModParticles.ZZZ, e.getX() + head.getOffsetX() * 0.2, e.getY() + 0.5, e.getZ() + head.getOffsetZ() * 0.2, 0.0, 0.03, 0.0);
            }
            super.render(e, yaw, delta, m, consumers, light);
        }

        /** Lids: the row of skin over the eyes drawn down over them, and a line of lashes. */
        private static void lids(MatrixStack m, VertexConsumer buf, int light) {
            MatrixStack.Entry p = m.peek();
            float z = -4.06F / 16.0F;
            for (int i = 0; i < 2; i++) {
                float x0 = (i == 0 ? -3.0F : 1.0F) / 16.0F, x1 = (i == 0 ? -1.0F : 3.0F) / 16.0F, u0 = (i == 0 ? 9.0F : 13.0F) / 64.0F, u1 = (i == 0 ? 11.0F : 15.0F) / 64.0F;
                for (int k = 0; k < 2; k++) {
                    float y0 = (-4.0F + (k == 0 ? 0.0F : 0.72F)) / 16.0F, y1 = (-4.0F + (k == 0 ? 0.72F : 1.0F)) / 16.0F, v0 = 11.02F / 64.0F, v1 = 11.98F / 64.0F, l = k == 0 ? 0.95F : 0.42F;
                    buf.vertex(p.getPositionMatrix(), x0, y1, z).color(l, l, l, 1.0F).texture(u0, v1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(p.getNormalMatrix(), 0.0F, 0.0F, -1.0F).next();
                    buf.vertex(p.getPositionMatrix(), x1, y1, z).color(l, l, l, 1.0F).texture(u1, v1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(p.getNormalMatrix(), 0.0F, 0.0F, -1.0F).next();
                    buf.vertex(p.getPositionMatrix(), x1, y0, z).color(l, l, l, 1.0F).texture(u1, v0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(p.getNormalMatrix(), 0.0F, 0.0F, -1.0F).next();
                    buf.vertex(p.getPositionMatrix(), x0, y0, z).color(l, l, l, 1.0F).texture(u0, v0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(p.getNormalMatrix(), 0.0F, 0.0F, -1.0F).next();
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ the sign

    public static final class Sign extends EntityRenderer<HotelSignEntity> {
        private static final Identifier QUIET = skin("hotel_sign"), TIDY = skin("hotel_sign_tidy");
        private final ModelPart card, cord;

        public Sign(EntityRendererFactory.Context context) {
            super(context);
            ModelPart root = context.getPart(HotelModels.Sign.LAYER);
            this.card = root.getChild("card");
            this.cord = root.getChild("cord");
        }

        @Override
        public Identifier getTexture(HotelSignEntity e) {
            return e.tidy() ? TIDY : QUIET;
        }

        @Override
        public void render(HotelSignEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider consumers, int light) {
            World world = e.getWorld();
            BlockPos door = e.door();
            BlockState st = world.getBlockState(door);
            if (!(st.getBlock() instanceof DoorBlock)) {
                return;
            }
            Direction front = st.get(DoorBlock.FACING);
            boolean left = st.get(DoorBlock.HINGE) == DoorHinge.LEFT;
            float swung = world.getBlockEntity(door) instanceof HotelDoorBlock.Entity d ? MathHelper.lerp(delta, d.swungBefore, d.swung) : st.get(DoorBlock.OPEN) ? 1.0F : 0.0F;
            m.push();
            m.translate(door.getX() - MathHelper.lerp(delta, e.lastRenderX, e.getX()), door.getY() - MathHelper.lerp(delta, e.lastRenderY, e.getY()), door.getZ() - MathHelper.lerp(delta, e.lastRenderZ, e.getZ()));
            // with the leaf of the door, about its hinge (see the drawing of doors)
            m.translate(0.5F, 0.0F, 0.5F);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(270.0F - front.asRotation()));
            m.translate(-0.5F, 0.0F, -0.5F);
            float hx = 0.09375F, hz = left ? 0.09375F : 0.90625F;
            m.translate(hx, 0.0F, hz);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((left ? 90.0F : -90.0F) * swung));
            m.translate(-hx, 0.0F, -hz);
            boolean inner = e.side() == front;
            m.translate(inner ? 0.2425F : -0.055F, 1.02F, left ? 0.80F : 0.20F);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(inner ? -90.0F : 90.0F));
            // it swings on its cord when it has just been hung, and when the door moves
            float t = e.age + delta, sway = MathHelper.sin(t * 0.45F) * 14.0F * Math.max(0.0F, 1.0F - t / 34.0F) + MathHelper.sin(t * 0.6F) * 9.0F * MathHelper.sin(swung * 3.1415927F);
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(sway));
            m.scale(-1.0F, -1.0F, 1.0F);
            VertexConsumer buf = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(this.getTexture(e)));
            this.cord.render(m, buf, light, OverlayTexture.DEFAULT_UV);
            this.card.render(m, buf, light, OverlayTexture.DEFAULT_UV);
            m.pop();
            super.render(e, yaw, delta, m, consumers, light);
        }
    }

    // ------------------------------------------------------------------------------------------------ the Paperer

    /**
     * The Paperer has no skin of his own: he is the wall. The paper is drawn again a hair before the wall, pushed out where he is under it, and its pattern runs in
     * ripples round him. When he reaches for somebody the arms come out of the wall, covered with the same paper.
     */
    public static final class Paperer extends EntityRenderer<PapererEntity> {
        /** The patch of wall that is drawn anew, in sixteenths: so many to either side, so many up. */
        private static final int WIDE = 21, HIGH = 34;
        private final float[][] height = new float[WIDE * 2 + 1][HIGH + 1];
        /** The light on the wall, in the middle of each of the blocks the patch lies on: of lamps, and of the sky. */
        private final float[][] lamps = new float[5][5], sky = new float[5][5];
        private int column, row;

        public Paperer(EntityRendererFactory.Context context) {
            super(context);
            this.shadowRadius = 0.0F;
        }

        @Override
        public Identifier getTexture(PapererEntity e) {
            return SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE;
        }

        private static float limb(float x, float y, float ax, float ay, float bx, float by, float r) {
            float dx = bx - ax, dy = by - ay, k = MathHelper.clamp(((x - ax) * dx + (y - ay) * dy) / Math.max(1.0E-5F, dx * dx + dy * dy), 0.0F, 1.0F);
            return MathHelper.sqrt(MathHelper.square(x - ax - dx * k) + MathHelper.square(y - ay - dy * k)) - r;
        }

        /** Runs two forms together as clay does. */
        private static float join(float a, float b, float k) {
            float h = MathHelper.clamp(0.5F + 0.5F * (b - a) / k, 0.0F, 1.0F);
            return MathHelper.lerp(h, b, a) - k * h * (1.0F - h);
        }

        /** How far a point of the wall is from the figure behind it; less than nothing inside of it. go: how he leans into his way, reach: how far the arms are out of the wall. */
        private static float figure(float x, float y, float t, float go, float reach) {
            float sway = MathHelper.sin(t * 0.06F) * 0.03F, step = MathHelper.sin(t * 0.24F) * Math.abs(go), hx = sway * 1.5F + go * 0.07F;
            float d = limb(x, y, sway, 1.08F, sway * 1.2F + go * 0.03F, 1.36F, 0.155F);
            d = join(d, limb(x, y, sway * 0.6F, 0.90F, sway, 1.10F, 0.125F), 0.05F);
            // legs
            d = join(d, join(limb(x, y, -0.07F, 0.90F, -0.12F - step * 0.12F, 0.48F, 0.066F), limb(x, y, -0.12F - step * 0.12F, 0.48F, -0.13F - step * 0.20F, 0.06F, 0.055F), 0.03F), 0.04F);
            d = join(d, join(limb(x, y, 0.07F, 0.90F, 0.12F + step * 0.12F, 0.48F, 0.066F), limb(x, y, 0.12F + step * 0.12F, 0.48F, 0.13F + step * 0.20F, 0.06F, 0.055F), 0.03F), 0.04F);
            // neck, a long head, and the hat paperers fold for themselves
            d = join(d, limb(x, y, hx * 0.8F, 1.42F, hx, 1.58F, 0.05F), 0.05F);
            d = join(d, limb(x, y, hx, 1.62F, hx, 1.72F, 0.115F), 0.03F);
            float hat = Math.max(Math.max(Math.abs(x - hx) - 0.155F + Math.max(0.0F, y - 1.80F) * 0.55F, 1.79F - y), y - 1.96F);
            d = join(d, hat, 0.012F);
            // arms, feeling along the paper, the hand on the side he goes to farther ahead
            float in = 1.0F - reach;
            if (in > 0.02F) {
                for (int s = -1; s <= 1; s += 2) {
                    float ahead = 0.62F + s * go * 0.16F, up = 1.38F + MathHelper.sin(t * 0.09F + s) * 0.12F + s * go * 0.05F;
                    float ex = sway + s * 0.38F, ey = 1.12F + (s * go > 0.0F ? 0.10F : 0.0F), wx = sway + s * ahead, wy = up;
                    float arm = join(limb(x, y, sway + s * 0.16F, 1.35F, ex, ey, 0.052F), limb(x, y, ex, ey, wx, wy, 0.042F), 0.03F);
                    arm = join(arm, limb(x, y, wx, wy, wx + s * 0.04F, wy + 0.05F, 0.055F), 0.02F);
                    for (int f = 0; f < 4; f++) {
                        float a = 1.15F - f * 0.42F;
                        arm = Math.min(arm, limb(x, y, wx + s * 0.05F, wy + 0.05F, wx + s * (0.05F + MathHelper.cos(a) * 0.19F), wy + 0.05F + MathHelper.sin(a) * 0.19F, 0.016F));
                    }
                    d = join(d, arm + reach * 0.12F, 0.03F);
                }
            }
            return d;
        }

        /** Takes down the light of the air before the wall, block by block; where there is no air it is that of the nearest there is. */
        private void light(World world, Direction face, Direction right, double px, double py, double pz) {
            double along = right.getOffsetX() * px + right.getOffsetZ() * pz;
            this.column = MathHelper.floor(along - WIDE / 16.0 - 0.5);
            this.row = MathHelper.floor(py - 0.5);
            BlockPos before = BlockPos.ofFloored(px + face.getOffsetX() * 0.5, py + 0.1, pz + face.getOffsetZ() * 0.5);
            boolean x = right.getAxis() == Direction.Axis.X;
            int sign = right.getDirection() == Direction.AxisDirection.POSITIVE ? 1 : -1;
            for (int i = 0; i < 5; i++) {
                int a = MathHelper.floor(sign * (this.column + i + 0.5));
                for (int j = 0; j < 5; j++) {
                    BlockPos b = new BlockPos(x ? a : before.getX(), this.row + j, x ? before.getZ() : a);
                    boolean shut = world.getBlockState(b).isOpaqueFullCube(world, b);
                    int l = shut ? 0 : net.minecraft.client.render.WorldRenderer.getLightmapCoordinates(world, b);
                    this.lamps[i][j] = shut ? -1.0F : l & 0xFFFF;
                    this.sky[i][j] = shut ? -1.0F : l >> 16 & 0xFFFF;
                }
            }
            for (int turn = 0; turn < 3; turn++) {
                for (int i = 0; i < 5; i++) {
                    for (int j = 0; j < 5; j++) {
                        for (int k = 0; k < 4 && this.lamps[i][j] < 0.0F; k++) {
                            int u = i + (k == 0 ? -1 : k == 1 ? 1 : 0), v = j + (k == 2 ? 1 : k == 3 ? -1 : 0);
                            if (u >= 0 && u < 5 && v >= 0 && v < 5 && this.lamps[u][v] >= 0.0F) {
                                this.lamps[i][j] = this.lamps[u][v];
                                this.sky[i][j] = this.sky[u][v];
                            }
                        }
                    }
                }
            }
        }

        /** The light at a point of the wall, run from the middle of one block to that of the next. */
        private int lit(double along, double y) {
            float a = MathHelper.clamp((float)(along - this.column - 0.5), 0.0F, 3.999F), b = MathHelper.clamp((float)(y - this.row - 0.5), 0.0F, 3.999F);
            int i = (int)a, j = (int)b;
            return (int)Math.max(0.0F, run(this.lamps, i, j, a - i, b - j)) | (int)Math.max(0.0F, run(this.sky, i, j, a - i, b - j)) << 16;
        }

        private static float run(float[][] l, int i, int j, float a, float b) {
            return MathHelper.lerp(b, MathHelper.lerp(a, l[i][j], l[i + 1][j]), MathHelper.lerp(a, l[i][j + 1], l[i + 1][j + 1]));
        }

        private static float out(float d, float x, float y, float t, float stir) {
            // inside he presses the paper out, softly at the edge; round him it runs in rings
            float body = d < 0.0F ? 0.105F * (1.0F - (float)Math.exp(d * 20.0F)) : 0.0F;
            float ring = MathHelper.sin(Math.max(0.0F, d) * 46.0F - t * 0.42F) * (float)Math.exp(-Math.max(0.0F, d) * 7.5F) * 0.020F * stir;
            return body + (d > 0.0F ? ring : ring * 0.4F);
        }

        @Override
        public void render(PapererEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider consumers, int light) {
            World world = e.getWorld();
            Direction face = e.face(), right = face.rotateYCounterclockwise();
            float t = e.age + delta, held = e.stateAge + delta;
            double px = MathHelper.lerp(delta, e.lastRenderX, e.getX()), py = MathHelper.lerp(delta, e.lastRenderY, e.getY()), pz = MathHelper.lerp(delta, e.lastRenderZ, e.getZ());
            double moved = (e.getX() - e.prevX) * right.getOffsetX() + (e.getZ() - e.prevZ) * right.getOffsetZ();
            e.leans += (MathHelper.clamp((float)moved * 9.0F, -1.0F, 1.0F) - e.leans) * 0.08F;
            float reach = switch (e.state()) {
                case PapererEntity.REACHES -> soft(held / PapererEntity.WARNS);
                case PapererEntity.HOLDS -> 1.0F;
                case PapererEntity.SULKS -> 1.0F - soft(held / 9.0F);
                default -> 0.0F;
            };
            float stir = e.state() == PapererEntity.SLIDES ? 1.0F : 1.7F, sink = e.state() == PapererEntity.SULKS ? 0.55F : 1.0F;
            for (int i = 0; i <= WIDE * 2; i++) {
                for (int j = 0; j <= HIGH; j++) {
                    float x = (i - WIDE) / 16.0F, y = j / 16.0F;
                    this.height[i][j] = out(figure(x, y, t, e.leans, reach), x, y, t, stir) * sink;
                }
            }
            // the blocks of wall behind the patch, and the paper on each
            this.light(world, face, right, px, py, pz);
            double along = right.getOffsetX() * px + right.getOffsetZ() * pz;
            float shade = face.getAxis() == Direction.Axis.Z ? 0.8F : 0.6F;
            VertexConsumer buf = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE));
            MatrixStack.Entry p = m.peek();
            Sprite here = null;
            long at = Long.MIN_VALUE;
            float eyes = e.state() == PapererEntity.SLIDES ? 0.35F + 0.35F * MathHelper.sin(t * 0.05F) : 1.0F;
            float head = MathHelper.sin(t * 0.06F) * 0.045F + e.leans * 0.07F;
            for (int i = 0; i < WIDE * 2; i++) {
                for (int j = 0; j < HIGH; j++) {
                    float h00 = this.height[i][j], h10 = this.height[i + 1][j], h01 = this.height[i][j + 1], h11 = this.height[i + 1][j + 1];
                    if (Math.abs(h00) + Math.abs(h10) + Math.abs(h01) + Math.abs(h11) < 0.006F) {
                        continue;
                    }
                    float x0 = (i - WIDE) / 16.0F, y0 = j / 16.0F, cx = x0 + 0.03125F, cy = y0 + 0.03125F;
                    double wx = px + right.getOffsetX() * cx - face.getOffsetX() * 0.5, wy = py + cy, wz = pz + right.getOffsetZ() * cx - face.getOffsetZ() * 0.5;
                    long b = BlockPos.asLong(MathHelper.floor(wx), MathHelper.floor(wy), MathHelper.floor(wz));
                    if (b != at) {
                        at = b;
                        BlockState st = world.getBlockState(BlockPos.fromLong(b));
                        here = st.getBlock() instanceof Fittings.Wallpaper && !st.get(Fittings.Wallpaper.TORN) ? MinecraftClient.getInstance().getBlockRenderManager().getModels().getModelParticleSprite(st) : null;
                    }
                    if (here == null) {
                        continue;
                    }
                    float gx = (h10 + h11 - h00 - h01) * 8.0F, gy = (h01 + h11 - h00 - h10) * 8.0F;
                    // the pattern is drawn along with the paper
                    int iu = Math.floorMod(MathHelper.floor((along + cx + gx * 0.045F) * 16.0), 16), iv = 15 - Math.floorMod(MathHelper.floor((py + cy + gy * 0.045F) * 16.0), 16);
                    float s = MathHelper.clamp(1.0F + gx * 0.42F - gy * 0.52F, 0.30F, 1.42F);
                    s = Math.round(s * 11.0F) / 11.0F * shade;
                    float r = s, g = s, bl = s;
                    // two holes to look through, and a mouth when he has somebody
                    float ex = Math.abs(cx - head) - 0.055F, ey = cy - 1.70F;
                    if (Math.abs(ex) < 0.034F && Math.abs(ey) < 0.012F + 0.05F * eyes) {
                        r = g = bl = 0.02F;
                    } else if (reach > 0.4F && Math.abs(cx - head) < 0.05F && cy > 1.545F && cy < 1.60F) {
                        r = g = bl = 0.02F;
                    }
                    // the more light he throws back than there is, the more it is his
                    float u0 = here.getFrameU(iu + 0.04), u1 = here.getFrameU(iu + 0.96), v0 = here.getFrameV(iv + 0.04), v1 = here.getFrameV(iv + 0.96);
                    float z = 0.004F;
                    int near = this.lit(along + cx, py + cy);
                    vertex(buf, p, face, right, x0, y0, h00 + z, u0, v1, r, g, bl, near);
                    vertex(buf, p, face, right, x0 + 0.0625F, y0, h10 + z, u1, v1, r, g, bl, near);
                    vertex(buf, p, face, right, x0 + 0.0625F, y0 + 0.0625F, h11 + z, u1, v0, r, g, bl, near);
                    vertex(buf, p, face, right, x0, y0 + 0.0625F, h01 + z, u0, v0, r, g, bl, near);
                }
            }
            if (reach > 0.02F) {
                BlockState st = world.getBlockState(BlockPos.ofFloored(px - face.getOffsetX() * 0.5, py + 1.2, pz - face.getOffsetZ() * 0.5));
                if (st.getBlock() instanceof Fittings.Wallpaper) {
                    arms(e, MinecraftClient.getInstance().getBlockRenderManager().getModels().getModelParticleSprite(st), reach, t, held, face, m, buf, this.lit(along, py + 1.0));
                }
            }
            super.render(e, yaw, delta, m, consumers, light);
        }

        private static float soft(float f) {
            f = MathHelper.clamp(f, 0.0F, 1.0F);
            return f * f * (3.0F - 2.0F * f);
        }

        private static void vertex(VertexConsumer buf, MatrixStack.Entry p, Direction face, Direction right, float x, float y, float out, float u, float v, float r, float g, float b, int light) {
            // (lit from above whichever way it looks: the light on the wall has been reckoned already)
            buf.vertex(p.getPositionMatrix(), right.getOffsetX() * x + face.getOffsetX() * out, y, right.getOffsetZ() * x + face.getOffsetZ() * out).color(Math.min(1.0F, r), Math.min(1.0F, g), Math.min(1.0F, b), 1.0F)
                .texture(u, v).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0.0F, 1.0F, 0.0F).next();
        }

        /**
         * Two long arms of paper out of the wall, each of an upper and a lower part and a hand with four fingers. They feel for whoever stands before him,
         * who is lower than he, and close round the chest of whoever is held.
         */
        private static void arms(PapererEntity e, Sprite paper, float reach, float t, float held, Direction face, MatrixStack m, VertexConsumer buf, int light) {
            // the one he is after: how far below his feet they stand
            net.minecraft.entity.player.PlayerEntity who = e.getWorld().getClosestPlayer(e.getX(), e.getY(), e.getZ(), 3.0, p -> !p.isSpectator());
            float low = who == null ? -1.0F : MathHelper.clamp((float)(who.getY() - e.getY()), -1.6F, 0.1F);
            boolean holds = e.state() == PapererEntity.HOLDS;
            float grip = holds ? soft(held / 5.0F) : 0.0F, pull = holds ? MathHelper.sin(t * 0.8F) * 0.02F : 0.0F;
            for (int s = -1; s <= 1; s += 2) {
                float sway = MathHelper.sin(t * 0.21F + s * 1.3F) * 0.05F;
                org.joml.Vector3f shoulder = new org.joml.Vector3f(s * 0.25F, 1.32F, 0.02F);
                org.joml.Vector3f wrist = new org.joml.Vector3f(s * MathHelper.lerp(grip, 0.44F, 0.17F), low + MathHelper.lerp(grip, 1.42F + sway, 1.16F + pull + s * 0.05F), MathHelper.lerp(grip, 0.72F + sway, 0.75F - pull));
                org.joml.Vector3f elbow = new org.joml.Vector3f(s * MathHelper.lerp(grip, 0.50F, 0.56F), low * 0.5F + 1.36F + sway * 0.5F, MathHelper.lerp(grip, 0.34F, 0.44F));
                wrist = shoulder.lerp(wrist, reach, new org.joml.Vector3f());
                elbow = shoulder.lerp(elbow, reach, new org.joml.Vector3f());
                bone(buf, m, paper, face, shoulder, elbow, 0.055F, 0.0F, 0.92F, light);
                bone(buf, m, paper, face, elbow, wrist, 0.046F, 0.02F, 1.0F, light);
                // the hand goes on the way of the arm, or lies across the chest
                org.joml.Vector3f way = wrist.sub(elbow, new org.joml.Vector3f());
                if (way.length() < 0.02F) {
                    continue;
                }
                way.normalize().lerp(new org.joml.Vector3f(-s * 0.96F, -0.10F, 0.24F), grip * 0.9F).normalize();
                org.joml.Vector3f palm = way.mul(0.12F * reach, new org.joml.Vector3f()).add(wrist);
                bone(buf, m, paper, face, wrist, palm, 0.040F, 0.034F, 1.05F, light);
                for (int f = 0; f < 4; f++) {
                    org.joml.Vector3f root = new org.joml.Vector3f(palm).add(0.0F, 0.054F - f * 0.036F, 0.0F);
                    float spread = (1.0F - grip) * (1.5F - f) * 0.16F + (1.0F - grip) * MathHelper.sin(t * 0.5F + f * 0.9F) * 0.10F;
                    org.joml.Vector3f tip = new org.joml.Vector3f(way).add(0.0F, spread, -grip * 0.55F).normalize().mul(0.18F * reach).add(root);
                    bone(buf, m, paper, face, root, tip, 0.015F, 0.0F, 1.1F, light);
                }
            }
        }

        /** A papered stick from one point before the wall to another: to the right of him, up, and out of the wall. {@code flat}: how much higher than wide it is. */
        private static void bone(VertexConsumer buf, MatrixStack m, Sprite paper, Direction face, org.joml.Vector3f from, org.joml.Vector3f to, float thick, float flat, float l, int light) {
            float dx = to.x - from.x, dy = to.y - from.y, dz = to.z - from.z, long_ = MathHelper.sqrt(dx * dx + dy * dy + dz * dz);
            if (long_ < 0.004F) {
                return;
            }
            m.push();
            // now the wall is behind and the way out of it is towards the negative depth, as for any creature
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - face.asRotation()));
            m.translate(from.x, from.y, -from.z);
            m.multiply(RotationAxis.POSITIVE_Y.rotation((float)MathHelper.atan2(-dx, dz)));
            m.multiply(RotationAxis.POSITIVE_X.rotation((float)MathHelper.atan2(dy, MathHelper.sqrt(dx * dx + dz * dz))));
            box(buf, m, paper, -thick, -thick - flat, -long_, thick, thick + flat, thick * 0.6F, l, light);
            m.pop();
        }

        /** A box papered on every side, the pattern in its right size. */
        private static void box(VertexConsumer buf, MatrixStack m, Sprite paper, float x0, float y0, float z0, float x1, float y1, float z1, float l, int light) {
            float w = x1 - x0, h = y1 - y0, d = z1 - z0;
            if (d <= 0.001F) {
                return;
            }
            quad(buf, m, paper, light, l * 0.80F, new float[]{x0, y0, z0, x1, y0, z0, x1, y1, z0, x0, y1, z0}, w, h);
            quad(buf, m, paper, light, l * 0.62F, new float[]{x0, y0, z1, x0, y0, z0, x0, y1, z0, x0, y1, z1}, d, h);
            quad(buf, m, paper, light, l * 0.66F, new float[]{x1, y0, z0, x1, y0, z1, x1, y1, z1, x1, y1, z0}, d, h);
            quad(buf, m, paper, light, l * 1.02F, new float[]{x0, y1, z1, x0, y1, z0, x1, y1, z0, x1, y1, z1}, d, w);
            quad(buf, m, paper, light, l * 0.42F, new float[]{x0, y0, z0, x0, y0, z1, x1, y0, z1, x1, y0, z0}, d, w);
        }

        private static void quad(VertexConsumer buf, MatrixStack m, Sprite s, int light, float l, float[] v, float wide, float high) {
            MatrixStack.Entry p = m.peek();
            float u1 = Math.min(15.9F, wide * 16.0F), v1 = Math.min(15.9F, high * 16.0F);
            float[][] uv = {{0.1F, v1}, {u1, v1}, {u1, 0.1F}, {0.1F, 0.1F}};
            l = Math.min(1.0F, l);
            for (int i = 0; i < 4; i++) {
                buf.vertex(p.getPositionMatrix(), v[i * 3], v[i * 3 + 1], v[i * 3 + 2]).color(l, l, l, 1.0F).texture(s.getFrameU(uv[i][0]), s.getFrameV(uv[i][1])).overlay(OverlayTexture.DEFAULT_UV).light(light)
                    .normal(0.0F, 1.0F, 0.0F).next();
            }
        }
    }
}
