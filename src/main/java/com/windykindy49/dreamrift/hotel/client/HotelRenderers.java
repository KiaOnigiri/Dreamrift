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
        EntityModelLayerRegistry.registerModelLayer(HotelModels.Paperer.LAYER, HotelModels.Paperer::texturedModelData);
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
        private static final RenderLayer EYES = RenderLayer.getEyes(skin("hotel_porter_eyes"));

        public Porter(EntityRendererFactory.Context context) {
            super(context, new HotelModels.Porter(context.getPart(HotelModels.Porter.LAYER)), 0.36F);
            this.addFeature(new EyesFeatureRenderer<>(this) {
                @Override
                public RenderLayer getEyesTexture() {
                    return EYES;
                }
            });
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
        public void render(PorterEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider consumers, int light) {
            this.shadowRadius = e.bare() ? 0.0F : 0.36F;
            super.render(e, yaw, delta, m, consumers, light);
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

                @Override
                public void render(MatrixStack m, VertexConsumerProvider consumers, int light, BellhopEntity e, float limbAngle, float limbDistance, float tickDelta, float age, float headYaw, float headPitch) {
                    // (as long as he passes for luggage there is nothing under the lid)
                    if (e.state() != BellhopEntity.LURKS || e.stood > 0.5F) {
                        super.render(m, consumers, light, e, limbAngle, limbDistance, tickDelta, age, headYaw, headPitch);
                    }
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
        private static final Identifier SKIN = skin("hotel_cat"), ASLEEP = skin("hotel_cat_asleep"), TAGGED = skin("wing_cat"), TAGGED_ASLEEP = skin("wing_cat_asleep");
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
            boolean shut = e.state() == HotelCatEntity.SLEEPS || shut(e);
            // (one of them has a number on its tag)
            return e instanceof com.windykindy49.dreamrift.hotel.wing.ThirteenCat ? shut ? TAGGED_ASLEEP : TAGGED : shut ? ASLEEP : SKIN;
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
     * The Paperer. As long as he is in the wall the paper of it swells over his back and his bent legs, and only his face and his hands are out of it; when he reaches for somebody he comes out to
     * the waist, papered like the wall, and the paper about him hangs in tongues.
     */
    public static final class Paperer extends EntityRenderer<PapererEntity> {
        private static final RenderLayer EYES = RenderLayer.getEyes(skin("hotel_paperer_eyes"));
        private final Papers papers = new Papers(24, 34);
        private final HotelModels.Paperer body;

        public Paperer(EntityRendererFactory.Context context) {
            super(context);
            this.shadowRadius = 0.0F;
            this.body = new HotelModels.Paperer(context.getPart(HotelModels.Paperer.LAYER));
        }

        @Override
        public Identifier getTexture(PapererEntity e) {
            return SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE;
        }

        /** How far a point of the wall is from what crouches behind it; less than nothing inside of it. go: how he leans into his way. */
        private float figure(float x, float y, float t, float go) {
            float sway = MathHelper.sin(t * 0.06F) * 0.03F, step = MathHelper.sin(t * 0.24F) * Math.abs(go);
            // a bent back, the head on a long neck before it
            float d = Papers.limb(x, y, sway, 0.62F, sway * 1.2F + go * 0.03F, 0.86F, 0.21F);
            d = Papers.join(d, Papers.limb(x, y, sway * 0.6F, 0.36F, sway, 0.60F, 0.13F), 0.06F);
            d = Papers.join(d, Papers.limb(x, y, sway, 0.95F, this.body.headAt().x, this.body.headAt().y, 0.13F), 0.06F);
            // the knees to either side, as a spider has them
            for (int s = -1; s <= 1; s += 2) {
                float kx = s * (0.36F + s * step * 0.07F), ky = 0.52F + s * step * 0.08F, fx = s * 0.27F + step * 0.10F, fy = 0.05F;
                d = Papers.join(d, Papers.join(Papers.limb(x, y, s * 0.07F, 0.38F, kx, ky, 0.070F), Papers.limb(x, y, kx, ky, fx, fy, 0.055F), 0.03F), 0.04F);
                org.joml.Vector3f a = this.body.joint(s > 0 ? 0 : 1, 0), b = this.body.joint(s > 0 ? 0 : 1, 1), c = this.body.joint(s > 0 ? 0 : 1, 2);
                d = Papers.join(d, Papers.join(Papers.limb(x, y, a.x * 0.7F, a.y, b.x, b.y, 0.066F), Papers.limb(x, y, b.x, b.y, c.x, c.y, 0.056F), 0.03F), 0.04F);
            }
            return d;
        }

        private static float out(float d, float t, float stir, float in) {
            // inside he presses the paper out, softly at the edge; round him it runs in rings
            float body = d < 0.0F ? 0.085F * in * (1.0F - (float)Math.exp(d * 20.0F)) : 0.0F;
            float ring = MathHelper.sin(Math.max(0.0F, d) * 46.0F - t * 0.42F) * (float)Math.exp(-Math.max(0.0F, d) * 7.5F) * 0.020F * stir;
            return body + (d > 0.0F ? ring : ring * 0.4F * in);
        }

        @Override
        public void render(PapererEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider consumers, int light) {
            World world = e.getWorld();
            Direction face = e.face(), right = face.rotateYCounterclockwise();
            float t = e.age + delta, held = e.stateAge + delta;
            double px = MathHelper.lerp(delta, e.lastRenderX, e.getX()), py = MathHelper.lerp(delta, e.lastRenderY, e.getY()), pz = MathHelper.lerp(delta, e.lastRenderZ, e.getZ());
            double moved = (e.getX() - e.prevX) * right.getOffsetX() + (e.getZ() - e.prevZ) * right.getOffsetZ();
            e.leans += (MathHelper.clamp((float)moved * 9.0F, -1.0F, 1.0F) - e.leans) * 0.08F;
            boolean holds = e.state() == PapererEntity.HOLDS;
            float reach = switch (e.state()) {
                case PapererEntity.REACHES -> MathHelper.clamp(held / PapererEntity.WARNS, 0.0F, 1.0F);
                case PapererEntity.HOLDS -> 1.0F;
                case PapererEntity.SULKS -> 1.0F - MathHelper.clamp(held / 9.0F, 0.0F, 1.0F);
                default -> 0.0F;
            };
            // the one he is after: how far below his feet they stand
            net.minecraft.entity.player.PlayerEntity who = world.getClosestPlayer(e.getX(), e.getY(), e.getZ(), 3.0, p -> !p.isSpectator());
            float low = who == null ? 0.0F : MathHelper.clamp((float)(who.getY() - e.getY()), -1.6F, 0.1F), grip = holds ? MathHelper.clamp(held / 5.0F, 0.0F, 1.0F) : 0.0F;
            this.body.pose(t, held, reach, grip * grip * (3.0F - 2.0F * grip), low, e.leans, holds, e.state() == PapererEntity.SULKS);
            this.papers.light(world, face, px, py, pz);
            float stir = e.state() == PapererEntity.SLIDES ? 1.0F : 1.7F, in = 1.0F - reach;
            this.papers.draw(world, face, px, py, pz, (x, y) -> out(this.figure(x, y, t, e.leans), t, stir, in), m, consumers);
            // he himself: what of him is behind the plane of the wall is not seen, for the wall is before it
            Sprite paper = Papers.paper(world, BlockPos.ofFloored(px - face.getOffsetX() * 0.5, py + 1.2, pz - face.getOffsetZ() * 0.5));
            int near = this.papers.lit(right.getOffsetX() * px + right.getOffsetZ() * pz, py + 1.0);
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - face.asRotation()));
            m.scale(-1.0F, -1.0F, 1.0F);
            m.translate(0.0F, -1.5F, 0.0F);
            this.body.render(m, consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(Papers.suit(paper))), near, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
            this.body.render(m, consumers.getBuffer(EYES), 0xF00000, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
            m.pop();
            super.render(e, yaw, delta, m, consumers, light);
        }
    }
}
