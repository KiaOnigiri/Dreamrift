package com.windykindy49.dreamrift.quiet.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.client.model.SleeplessModel;
import com.windykindy49.dreamrift.entity.SleeplessEntity;
import com.windykindy49.dreamrift.quiet.QuietThings;
import com.windykindy49.dreamrift.quiet.entity.AlarmEntity;
import com.windykindy49.dreamrift.quiet.entity.CreakEntity;
import com.windykindy49.dreamrift.quiet.entity.DraughtEntity;
import com.windykindy49.dreamrift.quiet.entity.DropEntity;
import com.windykindy49.dreamrift.quiet.entity.LightEntity;
import com.windykindy49.dreamrift.quiet.entity.MosquitoEntity;
import com.windykindy49.dreamrift.quiet.entity.ShadowEntity;
import com.windykindy49.dreamrift.quiet.entity.WatcherEntity;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.minecraft.client.render.entity.CatEntityRenderer;
import net.minecraft.client.render.entity.EmptyEntityRenderer;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.feature.EyesFeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** How those are drawn who come by night, and what is left of them. */
final class QuietRenderers {
    static final EntityModelLayer MOSQUITO = layer("quiet_mosquito"), DROP = layer("quiet_drop"), QUILT = layer("quiet_quilt"), CREAK = layer("quiet_creak"), SHADOW = layer("quiet_shadow"),
        DRAUGHT = layer("quiet_draught"), THOUGHT = layer("quiet_thought"), ALARM = layer("quiet_alarm"), COCKEREL = layer("quiet_cockerel"), WATCHMAN = layer("quiet_watchman"), THROWER = layer("quiet_thrower"), SINGER = layer("quiet_lullabox"),
        CHILL = layer("quiet_chill"), MOTH = layer("quiet_moth"), SNAIL = layer("quiet_snail"), CHICK = layer("quiet_chick"),
        NIGHTCAP = layer("quiet_nightcap"), SLEEP_MASK = layer("quiet_sleep_mask"), PLUSH = layer("quiet_plush_giant"), HEART = layer("quiet_sleeping_heart"), THIEF = layer("quiet_thief"), MAGPIE = layer("quiet_magpie"), MOON_MOTH = layer("quiet_moon_moth"), SACK = layer("quiet_sack"), FLAG = layer("quiet_flag");

    /** The pillow as it is where nobody holds it: that this is the one makes it so (see {@link QuietClient}). */
    static final net.minecraft.item.ItemStack SOFT = new net.minecraft.item.ItemStack(QuietThings.PILLOW);

    private QuietRenderers() {
    }

    private static EntityModelLayer layer(String name) {
        return new EntityModelLayer(Dreamrift.id(name), "main");
    }

    static Identifier skin(String name) {
        return Dreamrift.id("textures/entity/quiet/" + name + ".png");
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    static void init() {
        EntityModelLayerRegistry.registerModelLayer(MOSQUITO, QuietForms::mosquito);
        EntityModelLayerRegistry.registerModelLayer(DROP, QuietForms::drop);
        EntityModelLayerRegistry.registerModelLayer(PLUSH, QuietForms::plush);
        EntityModelLayerRegistry.registerModelLayer(HEART, QuietForms::heart);
        EntityModelLayerRegistry.registerModelLayer(THIEF, QuietForms::thief);
        EntityModelLayerRegistry.registerModelLayer(MAGPIE, QuietForms::magpie);
        EntityModelLayerRegistry.registerModelLayer(MOON_MOTH, QuietForms::moon_moth);
        EntityModelLayerRegistry.registerModelLayer(SACK, QuietForms::sack);
        EntityModelLayerRegistry.registerModelLayer(FLAG, QuietForms::flag);
        Flags.init();
        EntityModelLayerRegistry.registerModelLayer(QUILT, QuietForms::quilt);
        EntityModelLayerRegistry.registerModelLayer(CREAK, QuietForms::creak);
        EntityModelLayerRegistry.registerModelLayer(SHADOW, QuietForms::shadow);
        EntityModelLayerRegistry.registerModelLayer(DRAUGHT, QuietForms::draught);
        EntityModelLayerRegistry.registerModelLayer(THOUGHT, QuietForms::thought);
        EntityModelLayerRegistry.registerModelLayer(ALARM, QuietForms::alarm);
        EntityModelLayerRegistry.registerModelLayer(COCKEREL, QuietForms::cockerel);
        EntityModelLayerRegistry.registerModelLayer(WATCHMAN, QuietForms::watchman);
        EntityModelLayerRegistry.registerModelLayer(THROWER, QuietForms::thrower);
        EntityModelLayerRegistry.registerModelLayer(SINGER, QuietForms::lullabox);
        EntityModelLayerRegistry.registerModelLayer(CHILL, QuietForms::chill);
        EntityModelLayerRegistry.registerModelLayer(MOTH, QuietForms::moth);
        EntityModelLayerRegistry.registerModelLayer(SNAIL, QuietForms::snail);
        EntityModelLayerRegistry.registerModelLayer(CHICK, QuietForms::chick);
        EntityRendererRegistry.register(QuietThings.SEAT, EmptyEntityRenderer::new);
        EntityRendererRegistry.register(QuietThings.WARD, WardRenderer::new);
        EntityRendererRegistry.register(QuietThings.LIGHT, Light::new);
        EntityRendererRegistry.register(QuietThings.MOSQUITO, Mosquito::new);
        EntityRendererRegistry.register(QuietThings.DROP, Drop::new);
        EntityRendererRegistry.register(QuietThings.PLUSH, PlushRenderer::new);
        EntityRendererRegistry.register(QuietThings.SLEEPLESS, context -> (EntityRenderer)new Watcher(context));
        EntityRendererRegistry.register(QuietThings.CREAK, Creak::new);
        EntityRendererRegistry.register(QuietThings.SHADOW, Shadow::new);
        EntityRendererRegistry.register(QuietThings.DRAUGHT, Draught::new);
        EntityRendererRegistry.register(QuietThings.THOUGHT, ThoughtRenderer::new);
        EntityRendererRegistry.register(QuietThings.ALARM, Alarm::new);
        EntityRendererRegistry.register(QuietThings.CAT, CatEntityRenderer::new);
        EntityRendererRegistry.register(QuietThings.COCKEREL, CockerelRenderer::new);
        EntityRendererRegistry.register(QuietThings.SHOT, Shot::new);
        EntityRendererRegistry.register(QuietThings.WATCHMAN, WatchmanRenderer::new);
        EntityRendererRegistry.register(QuietThings.WATCH_CAT, CatEntityRenderer::new);
        EntityRendererRegistry.register(QuietThings.CHILL, ThingFolk.ChillRenderer::new);
        EntityRendererRegistry.register(QuietThings.MOTH, ThingFolk.MothRenderer::new);
        EntityRendererRegistry.register(QuietThings.SNAIL, ThingFolk.SnailRenderer::new);
        EntityRendererRegistry.register(QuietThings.CHICK, ThingFolk.ChickRenderer::new);
        EntityRendererRegistry.register(com.windykindy49.dreamrift.quiet.QuietMore.THIEF, MoreFolk.ThiefRenderer::new);
        EntityRendererRegistry.register(com.windykindy49.dreamrift.quiet.QuietMore.MAGPIE, MoreFolk.MagpieRenderer::new);
        EntityRendererRegistry.register(com.windykindy49.dreamrift.quiet.QuietMore.MOON_MOTH, MoreFolk.MoonMothRenderer::new);
        BlockEntityRendererFactories.register(QuietThings.GIANT_WAS, ThingRenderer.Giant::new);
        // (wax is of the colour of the candle it was; the brush is dipped in the same pots as the game's own)
        net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry.BLOCK.register((state, view, pos, index) -> index == 0 ? wax(state.get(com.windykindy49.dreamrift.quiet.block.UnfadingCandleBlock.WAX)) : -1, QuietThings.UNFADING);
        net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry.ITEM.register((stack, index) -> index == 0 ? wax(com.windykindy49.dreamrift.quiet.block.UnfadingCandleBlock.wax(stack)) : -1, QuietThings.UNFADING_ITEM);
        BlockEntityRendererFactories.register(QuietThings.THROWER_IS, GuardRenderers.Thrower::new);
        BlockEntityRendererFactories.register(QuietThings.SINGER_IS, GuardRenderers.Singer::new);
        GuardRenderers.items();
        QuietWorn.register();
        BlockEntityRendererFactories.register(QuietThings.SPENT_WAS, SpentLightRenderer::new);
        BlockEntityRendererFactories.register(QuietThings.VANE_TURNS, VaneRenderer::new);
        BlockEntityRendererFactories.register(com.windykindy49.dreamrift.quiet.QuietMore.HEART_IS, HeartRenderer::new);
        ModelLoadingPlugin.register(context -> {
            context.addModels(VaneRenderer.TURNS, ThingRenderer.SHINE);
            context.addModels(ThingRenderer.FROST);
            context.addModels(ThingRenderer.COCOONS);
        });
        WardRenderer.lids();
    }

    /** Of what colour wax is: as it comes from the hive (0), or dyed. */
    private static int wax(int of) {
        if (of <= 0) {
            return 0xF3E3BE;
        }
        float[] c = net.minecraft.util.DyeColor.byId(of - 1).getColorComponents();
        return (int)(c[0] * 255.0F) << 16 | (int)(c[1] * 255.0F) << 8 | (int)(c[2] * 255.0F);
    }

    private static final class Mosquito extends MobEntityRenderer<MosquitoEntity, QuietModels.Mosquito> {
        private static final Identifier SKIN = skin("mosquito");
        private static final RenderLayer GLOW = RenderLayer.getEyes(skin("mosquito_glow"));

        Mosquito(EntityRendererFactory.Context context) {
            super(context, new QuietModels.Mosquito(context.getPart(MOSQUITO)), 0.22F);
            // what it has drunk shines through its belly: nothing at first, and in the end like a lamp
            this.addFeature(new FeatureRenderer<>(this) {
                @Override
                public void render(MatrixStack matrices, VertexConsumerProvider consumers, int light, MosquitoEntity e, float limbAngle, float limbDistance, float tickDelta, float t, float headYaw, float headPitch) {
                    float full = this.getContextModel().full;
                    if (full > 0.02F && e.deathTime <= 0) {
                        this.getContextModel().belly(matrices, consumers.getBuffer(GLOW), 15728640, OverlayTexture.DEFAULT_UV, Math.min(1.0F, full * 1.2F) * (0.86F + 0.14F * MathHelper.sin(t * 0.3F)));
                    }
                }
            });
        }

        @Override
        public Identifier getTexture(MosquitoEntity e) {
            return SKIN;
        }

        @Override
        protected void scale(MosquitoEntity e, MatrixStack matrices, float delta) {
            float k = 1.0F - MathHelper.clamp(e.deathTime / 20.0F, 0.0F, 1.0F) * 0.35F;
            matrices.scale(k, k, k);
        }

        @Override
        protected int getBlockLight(MosquitoEntity e, BlockPos pos) {
            return Math.max(5, super.getBlockLight(e, pos));
        }
    }

    private static final class Drop extends MobEntityRenderer<DropEntity, QuietModels.Drop> {
        private static final Identifier SKIN = skin("drop");

        Drop(EntityRendererFactory.Context context) {
            super(context, new QuietModels.Drop(context.getPart(DROP)), 0.36F);
        }

        @Override
        public Identifier getTexture(DropEntity e) {
            return SKIN;
        }

        @Override
        protected float getLyingAngle(DropEntity e) {
            return 0.0F;
        }

        @Override
        protected int getBlockLight(DropEntity e, BlockPos pos) {
            return Math.max(9, super.getBlockLight(e, pos));
        }
    }

    private static final class Watcher extends MobEntityRenderer<SleeplessEntity, SleeplessModel> {
        private static final Identifier SKIN = Dreamrift.id("textures/entity/sleepless.png"), STAIN = skin("stain");
        private static final RenderLayer EYES = RenderLayer.getEyes(Dreamrift.id("textures/entity/sleepless_eyes.png"));

        Watcher(EntityRendererFactory.Context context) {
            super(context, new QuietModels.Watcher(context.getPart(SleeplessModel.LAYER)), 0.4F);
            this.addFeature(new EyesFeatureRenderer<>(this) {
                @Override
                public RenderLayer getEyesTexture() {
                    return EYES;
                }
            });
        }

        @Override
        public Identifier getTexture(SleeplessEntity e) {
            return SKIN;
        }

        @Override
        public void render(SleeplessEntity entity, float yaw, float delta, MatrixStack matrices, VertexConsumerProvider consumers, int light) {
            super.render(entity, yaw, delta, matrices, consumers, light);
            if (entity instanceof WatcherEntity e) {
                float sunk = MathHelper.lerp(delta, e.sunkBefore, e.sunk);
                if (sunk > 0.02F) {
                    stain(e, sunk, delta, matrices, consumers);
                }
            }
        }

        /** Where one of them is in a wall, the wall goes dark on both sides, in its shape. */
        private static void stain(WatcherEntity e, float sunk, float delta, MatrixStack matrices, VertexConsumerProvider consumers) {
            double x = MathHelper.lerp(delta, e.lastRenderX, e.getX()), y = MathHelper.lerp(delta, e.lastRenderY, e.getY()), z = MathHelper.lerp(delta, e.lastRenderZ, e.getZ());
            BlockPos in = BlockPos.ofFloored(x, y + 0.6, z);
            Direction way = Direction.fromRotation(e.getYaw());
            for (Direction d : new Direction[]{way, way.getOpposite()}) {
                BlockPos wall = in;
                for (int k = 0; k < 2 && !full(e, wall); k++) {
                    wall = wall.offset(d.getOpposite());
                }
                for (int k = 0; k < 2 && full(e, wall.offset(d)); k++) {
                    wall = wall.offset(d);
                }
                BlockPos out = wall.offset(d);
                if (!full(e, wall) || full(e, out)) {
                    continue;
                }
                double fx = wall.getX() + 0.5 + d.getOffsetX() * 0.508, fz = wall.getZ() + 0.5 + d.getOffsetZ() * 0.508;
                // (the nearer it is to this side, the darker)
                double off = Math.abs((d.getAxis() == Direction.Axis.X ? x - fx : z - fz));
                float a = sunk * (float)MathHelper.clamp(1.25 - off * 0.7, 0.25, 1.0) * 0.94F;
                double along = d.getAxis() == Direction.Axis.X ? z : x;
                matrices.push();
                matrices.translate(d.getAxis() == Direction.Axis.X ? fx - x : along - x, 0.0, d.getAxis() == Direction.Axis.X ? along - z : fz - z);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-d.asRotation()));
                float t = e.age + delta, w = 0.62F + MathHelper.sin(t * 0.19F) * 0.02F, h = 2.04F + MathHelper.sin(t * 0.13F) * 0.03F;
                Matrix4f m = matrices.peek().getPositionMatrix();
                Matrix3f n = matrices.peek().getNormalMatrix();
                VertexConsumer v = consumers.getBuffer(RenderLayer.getEntityTranslucent(STAIN));
                int light = WorldRenderer.getLightmapCoordinates(e.getWorld(), out);
                corner(v, m, n, -w, h, 0.0F, 1.0F, 0.0F, a, light);
                corner(v, m, n, -w, 0.0F, 0.0F, 1.0F, 1.0F, a, light);
                corner(v, m, n, w, 0.0F, 0.0F, 0.0F, 1.0F, a, light);
                corner(v, m, n, w, h, 0.0F, 0.0F, 0.0F, a, light);
                matrices.pop();
            }
        }

        private static boolean full(WatcherEntity e, BlockPos at) {
            BlockState s = e.getWorld().getBlockState(at);
            return !s.isAir() && !s.getCollisionShape(e.getWorld(), at).isEmpty();
        }

        private static void corner(VertexConsumer v, Matrix4f m, Matrix3f n, float x, float y, float z, float u, float w, float a, int light) {
            v.vertex(m, x, y, z).color(1.0F, 1.0F, 1.0F, a).texture(u, w).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(n, 0.0F, 0.0F, 1.0F).next();
        }
    }

    /** One corner of a sheet that is seen from both sides. */
    static void corner(VertexConsumer v, MatrixStack.Entry m, double x, double y, double z, float u, float w, float c, float a, int light) {
        v.vertex(m.getPositionMatrix(), (float)x, (float)y, (float)z).color(c, c, c, a).texture(u, w).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(m.getNormalMatrix(), 0.0F, 1.0F, 0.0F).next();
    }

    /** A thread through these points, turned to whoever looks. */
    static void thread(VertexConsumer v, MatrixStack.Entry m, Vec3d eye, Vec3d[] at, float wide, float narrow, float c, float a, int light) {
        Vec3d side = Vec3d.ZERO;
        Vec3d[] off = new Vec3d[at.length];
        for (int k = 0; k < at.length; k++) {
            Vec3d way = at[Math.min(at.length - 1, k + 1)].subtract(at[Math.max(0, k - 1)]), s = way.crossProduct(eye.subtract(at[k]));
            side = s.lengthSquared() < 1.0E-8 ? side : s.normalize();
            off[k] = side.multiply(MathHelper.lerp((float)k / (at.length - 1), wide, narrow));
        }
        for (int k = 0; k + 1 < at.length; k++) {
            float u = (float)k / (at.length - 1), w = (float)(k + 1) / (at.length - 1);
            corner(v, m, at[k].x - off[k].x, at[k].y - off[k].y, at[k].z - off[k].z, u, 0.0F, c, a, light);
            corner(v, m, at[k].x + off[k].x, at[k].y + off[k].y, at[k].z + off[k].z, u, 1.0F, c, a, light);
            corner(v, m, at[k + 1].x + off[k + 1].x, at[k + 1].y + off[k + 1].y, at[k + 1].z + off[k + 1].z, w, 1.0F, c, a, light);
            corner(v, m, at[k + 1].x - off[k + 1].x, at[k + 1].y - off[k + 1].y, at[k + 1].z - off[k + 1].z, w, 0.0F, c, a, light);
        }
    }

    /** Where somebody's right hand is, more or less: of whoever looks out of their own eyes, down at the side of the picture. */
    static Vec3d hand(net.minecraft.client.render.entity.EntityRenderDispatcher dispatcher, Entity by, float delta) {
        if (by == dispatcher.camera.getFocusedEntity() && !dispatcher.camera.isThirdPerson()) {
            Vec3d look = by.getRotationVec(delta), right = look.crossProduct(new Vec3d(0.0, 1.0, 0.0)).normalize();
            return by.getCameraPosVec(delta).add(look.multiply(0.55)).add(right.multiply(0.30)).add(0.0, -0.30, 0.0);
        }
        float yaw = (by instanceof LivingEntity l ? MathHelper.lerpAngleDegrees(delta, l.prevBodyYaw, l.bodyYaw) : by.getYaw(delta)) * 0.017453292F;
        return by.getLerpedPos(delta).add(-MathHelper.sin(yaw) * 0.5 - MathHelper.cos(yaw) * 0.32, by.getHeight() * 0.62, MathHelper.cos(yaw) * 0.5 - MathHelper.sin(yaw) * 0.32);
    }

    /** Where the floor is under a spot, or a little over it: a step up counts, and a hole that is not too deep; else as far down as one looks. */
    static double floor(World w, double x, double from, double z) {
        BlockPos.Mutable p = new BlockPos.Mutable();
        for (int k = 1; k >= -2; k--) {
            p.set(MathHelper.floor(x), MathHelper.floor(from + 0.01) + k, MathHelper.floor(z));
            double lx = x - p.getX(), lz = z - p.getZ();
            double[] top = {-1.0};
            w.getBlockState(p).getCollisionShape(w, p).forEachBox((x0, y0, z0, x1, y1, z1) -> {
                if (lx >= x0 && lx <= x1 && lz >= z0 && lz <= z1) {
                    top[0] = Math.max(top[0], y1);
                }
            });
            if (top[0] > 0.0) {
                return p.getY() + top[0];
            }
        }
        return from - 2.0;
    }

    /** Nobody is to be seen; only a board gives, and comes back. And if somebody shows it: a man made of them. */
    private static final class Creak extends MobEntityRenderer<CreakEntity, QuietModels.Creak> {
        private static final Identifier SKIN = skin("creak");
        /** From when on its boards are near enough to one another to be somebody. */
        private static final float LOOSE = 0.22F;
        private final net.minecraft.client.render.block.BlockRenderManager blocks;

        Creak(EntityRendererFactory.Context context) {
            super(context, new QuietModels.Creak(context.getPart(CREAK)), 0.0F);
            this.blocks = context.getBlockRenderManager();
        }

        @Override
        public Identifier getTexture(CreakEntity e) {
            return SKIN;
        }

        @Override
        protected RenderLayer getRenderLayer(CreakEntity e, boolean showBody, boolean translucent, boolean outline) {
            return e.shown > LOOSE ? RenderLayer.getEntityCutoutNoCull(SKIN) : null;
        }

        @Override
        protected float getLyingAngle(CreakEntity e) {
            return 0.0F;
        }

        @Override
        public boolean shouldRender(CreakEntity e, net.minecraft.client.render.Frustum frustum, double x, double y, double z) {
            return super.shouldRender(e, frustum, x, y, z) || !e.boards.isEmpty();
        }

        @Override
        public void render(CreakEntity e, float yaw, float delta, MatrixStack matrices, VertexConsumerProvider consumers, int light) {
            double x = MathHelper.lerp(delta, e.lastRenderX, e.getX()), y = MathHelper.lerp(delta, e.lastRenderY, e.getY()), z = MathHelper.lerp(delta, e.lastRenderZ, e.getZ());
            for (CreakEntity.Board b : e.boards) {
                this.board(e, b, delta, x, y, z, matrices, consumers);
            }
            if (e.shown > LOOSE) {
                super.render(e, yaw, delta, matrices, consumers, light);
            }
        }

        /** The near end goes down under the foot, and so the far one comes up: once, and once more a little. */
        private void board(CreakEntity e, CreakEntity.Board b, float delta, double x, double y, double z, MatrixStack matrices, VertexConsumerProvider consumers) {
            BlockState s = e.getWorld().getBlockState(b.at);
            if (!s.isIn(net.minecraft.registry.tag.BlockTags.AXE_MINEABLE) || s.getRenderType() != net.minecraft.block.BlockRenderType.MODEL || !e.getWorld().getBlockState(b.at.up()).getCollisionShape(e.getWorld(), b.at.up()).isEmpty()) {
                return;
            }
            float t = (b.age + delta) / 15.0F, up = Math.max(0.0F, (float)(Math.exp(-t * 3.2) * Math.abs(Math.sin(t * 9.0)))) * 0.155F;
            if (up < 0.004F) {
                return;
            }
            Direction way = Direction.fromRotation(b.yaw);
            matrices.push();
            matrices.translate(b.at.getX() - x, b.at.getY() - y, b.at.getZ() - z);
            // round its near edge, at the top
            double ex = way.getOffsetX() == 0 ? 0.5 : way.getOffsetX() > 0 ? 0.0 : 1.0, ez = way.getOffsetZ() == 0 ? 0.5 : way.getOffsetZ() > 0 ? 0.0 : 1.0;
            matrices.translate(ex, 1.0, ez);
            matrices.multiply(way.getAxis() == Direction.Axis.X ? RotationAxis.POSITIVE_Z.rotation(up * way.getOffsetX()) : RotationAxis.NEGATIVE_X.rotation(up * way.getOffsetZ()));
            matrices.translate(-ex, -1.0 + 0.003, -ez);
            this.blocks.renderBlockAsEntity(s, matrices, consumers, WorldRenderer.getLightmapCoordinates(e.getWorld(), b.at.up()), OverlayTexture.DEFAULT_UV);
            matrices.pop();
        }
    }

    /** A shadow, and nobody who casts it. It lies on whatever is under it, and goes up over whatever is in front of it, as shadows do; but where it sits down on somebody it has a weight. */
    private static final class Shadow extends MobEntityRenderer<ShadowEntity, QuietModels.Shadow> {
        private static final Identifier SKIN = skin("shadow"), FLAT = skin("shadow_flat");
        private static final double LONG = 2.75, WIDE = 0.6875;
        private static final int CUT = 22;

        Shadow(EntityRendererFactory.Context context) {
            super(context, new QuietModels.Shadow(context.getPart(SHADOW)), 0.0F);
        }

        @Override
        public Identifier getTexture(ShadowEntity e) {
            return SKIN;
        }

        @Override
        protected float getLyingAngle(ShadowEntity e) {
            return 0.0F;
        }

        @Override
        public void render(ShadowEntity e, float yaw, float delta, MatrixStack matrices, VertexConsumerProvider consumers, int light) {
            float sits = MathHelper.lerp(delta, e.sitsBefore, e.sits), lit = MathHelper.lerp(delta, e.litBefore, e.lit), left = 1.0F - MathHelper.clamp((e.deathTime + delta) / 16.0F, 0.0F, 1.0F) * (e.deathTime > 0 ? 1.0F : 0.0F);
            if (sits < 0.97F) {
                flat(e, delta, lit, (1.0F - sits) * left, matrices, consumers);
            }
            if (sits > 0.03F) {
                super.render(e, yaw, delta, matrices, consumers, light);
            }
        }

        private static void flat(ShadowEntity e, float delta, float lit, float there, MatrixStack matrices, VertexConsumerProvider consumers) {
            World w = e.getWorld();
            double x = MathHelper.lerp(delta, e.lastRenderX, e.getX()), y = MathHelper.lerp(delta, e.lastRenderY, e.getY()), z = MathHelper.lerp(delta, e.lastRenderZ, e.getZ());
            float t = e.age + delta, yaw = MathHelper.lerpAngleDegrees(delta, e.prevBodyYaw, e.bodyYaw) * 0.017453292F;
            double dx = -MathHelper.sin(yaw), dz = MathHelper.cos(yaw), k = (1.0 - lit * 0.42) * (0.45 + 0.55 * there), wide = WIDE * k * (1.0 + MathHelper.sin(t * 0.21F) * 0.03), step = LONG * k / CUT;
            // it creeps: four pictures of it, one after another, as far as it has come
            int frame = Math.floorMod((int)(e.limbAnimator.getPos(delta) * 0.85F), 4);
            float u0 = frame / 4.0F, u1 = u0 + 0.25F, a = there * (0.93F - lit * 0.25F * (0.5F + 0.5F * MathHelper.sin(t * 1.7F)));
            VertexConsumer v = consumers.getBuffer(RenderLayer.getEntityTranslucent(FLAT));
            MatrixStack.Entry m = matrices.peek();
            int light = 15728880;
            boolean climbs = e.climbs();
            double px = x - dx * LONG * k * 0.5, pz = z - dz * LONG * k * 0.5, py = floor(w, px, y, pz);
            if (py < y - 1.2) {
                py = y;
            }
            double used = 0.0;
            for (int n = 0; n < CUT && used < CUT - 0.001; n++) {
                double nx = px + dx * step, nz = pz + dz * step, ny = floor(w, nx, py, nz);
                if (climbs && ny > py + 0.05 || ny > py + 0.05) {
                    // up it, and what is left of the length is left for the top
                    double up = Math.min(ny - py, (CUT - used) * step);
                    float v0 = (float)(1.0 - used / CUT), v1 = (float)(1.0 - (used + up / step) / CUT);
                    double fx = px - x - dx * 0.012, fz = pz - z - dz * 0.012;
                    strip(v, m, fx, py - y, fz, fx, py + up - y, fz, dx, dz, wide, u0, u1, v0, v1, a, light);
                    used += up / step;
                    py += up;
                    if (used >= CUT - 0.001) {
                        break;
                    }
                } else if (ny < py - 0.05 && ny > py - 1.6) {
                    double down = Math.min(py - ny, (CUT - used) * step);
                    float v0 = (float)(1.0 - used / CUT), v1 = (float)(1.0 - (used + down / step) / CUT);
                    double fx = px - x + dx * 0.012, fz = pz - z + dz * 0.012;
                    strip(v, m, fx, py - y + 0.012, fz, fx, py - down - y + 0.012, fz, dx, dz, wide, u0, u1, v0, v1, a, light);
                    used += down / step;
                    py -= down;
                    if (used >= CUT - 0.001) {
                        break;
                    }
                } else if (ny >= py - 0.05) {
                    py = ny;
                }
                double part = Math.min(1.0, CUT - used);
                float v0 = (float)(1.0 - used / CUT), v1 = (float)(1.0 - (used + part) / CUT);
                strip(v, m, px - x, py - y + 0.014, pz - z, px + dx * step * part - x, py - y + 0.014, pz + dz * step * part - z, dx, dz, wide, u0, u1, v0, v1, a, light);
                used += part;
                px = nx;
                pz = nz;
            }
        }

        private static void strip(VertexConsumer v, MatrixStack.Entry m, double x0, double y0, double z0, double x1, double y1, double z1, double dx, double dz, double wide, float u0, float u1, float v0, float v1, float a, int light) {
            double sx = dz * wide, sz = -dx * wide;
            corner(v, m, x0 - sx, y0, z0 - sz, u0, v0, 1.0F, a, light);
            corner(v, m, x0 + sx, y0, z0 + sz, u1, v0, 1.0F, a, light);
            corner(v, m, x1 + sx, y1, z1 + sz, u1, v1, 1.0F, a, light);
            corner(v, m, x1 - sx, y1, z1 - sz, u0, v1, 1.0F, a, light);
        }
    }

    /** Wind with a face, and round it what it carries along. */
    private static final class Draught extends MobEntityRenderer<DraughtEntity, QuietModels.Draught> {
        private static final Identifier SKIN = skin("draught"), BREEZE = skin("breeze");

        Draught(EntityRendererFactory.Context context) {
            super(context, new QuietModels.Draught(context.getPart(DRAUGHT)), 0.0F);
        }

        @Override
        public Identifier getTexture(DraughtEntity e) {
            return SKIN;
        }

        @Override
        protected float getLyingAngle(DraughtEntity e) {
            return 0.0F;
        }

        @Override
        protected int getBlockLight(DraughtEntity e, BlockPos pos) {
            return Math.max(8, super.getBlockLight(e, pos));
        }

        @Override
        public void render(DraughtEntity e, float yaw, float delta, MatrixStack matrices, VertexConsumerProvider consumers, int light) {
            super.render(e, yaw, delta, matrices, consumers, light);
            // three long streaks that go round it and never come to an end
            float turns = MathHelper.lerp(delta, e.turnsBefore, e.turns), gone = e.deathTime > 0 ? 1.0F - MathHelper.clamp((e.deathTime + delta) / 6.0F, 0.0F, 1.0F) : 1.0F;
            Vec3d eye = this.dispatcher.camera.getPos().subtract(MathHelper.lerp(delta, e.lastRenderX, e.getX()), MathHelper.lerp(delta, e.lastRenderY, e.getY()), MathHelper.lerp(delta, e.lastRenderZ, e.getZ()));
            VertexConsumer v = consumers.getBuffer(RenderLayer.getEntityTranslucent(BREEZE));
            for (int k = 0; k < 3; k++) {
                Vec3d[] at = new Vec3d[15];
                float from = -turns * (0.95F + 0.13F * k) + k * 2.09F;
                for (int n = 0; n < at.length; n++) {
                    float f = n / (float)(at.length - 1), q = from + f * (2.5F + 0.4F * k), r = (0.46F + 0.13F * k) * (1.0F + (1.0F - gone) * 1.4F) + MathHelper.sin(turns * 0.7F + k + f * 3.0F) * 0.05F;
                    at[n] = new Vec3d(MathHelper.cos(q) * r, 0.12 + 0.30 * k + MathHelper.sin(q * 1.3F + turns * 0.3F) * 0.09, MathHelper.sin(q) * r);
                }
                thread(v, matrices.peek(), eye, at, 0.0625F, 0.0625F, 1.0F, 0.52F * gone, light);
            }
        }
    }

    /** A pillow in the air: it goes end over end. */
    private static final class Shot extends EntityRenderer<com.windykindy49.dreamrift.quiet.entity.PillowShotEntity> {
        private final net.minecraft.client.render.item.ItemRenderer items;

        Shot(EntityRendererFactory.Context context) {
            super(context);
            this.items = context.getItemRenderer();
            this.shadowRadius = 0.25F;
        }

        @Override
        public Identifier getTexture(com.windykindy49.dreamrift.quiet.entity.PillowShotEntity e) {
            return net.minecraft.screen.PlayerScreenHandler.BLOCK_ATLAS_TEXTURE;
        }

        @Override
        public void render(com.windykindy49.dreamrift.quiet.entity.PillowShotEntity e, float yaw, float delta, MatrixStack matrices, VertexConsumerProvider consumers, int light) {
            if (e.held() || e.age < 1) {
                return;
            }
            float t = e.age + delta;
            matrices.push();
            matrices.translate(0.0F, 0.2F, 0.0F);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-e.getYaw()));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(t * (e.home() ? -34.0F : 27.0F)));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(MathHelper.sin(t * 0.5F) * 14.0F));
            this.items.renderItem(SOFT, net.minecraft.client.render.model.json.ModelTransformationMode.NONE, light, OverlayTexture.DEFAULT_UV, matrices, consumers, e.getWorld(), e.getId());
            matrices.pop();
            super.render(e, yaw, delta, matrices, consumers, light);
        }
    }

    /** It runs. */
    private static final class Alarm extends MobEntityRenderer<AlarmEntity, QuietModels.Alarm> {
        private static final Identifier SKIN = skin("alarm");

        Alarm(EntityRendererFactory.Context context) {
            super(context, new QuietModels.Alarm(context.getPart(ALARM)), 0.30F);
        }

        @Override
        public Identifier getTexture(AlarmEntity e) {
            return SKIN;
        }

        @Override
        protected float getLyingAngle(AlarmEntity e) {
            return 0.0F;
        }

        @Override
        protected int getBlockLight(AlarmEntity e, BlockPos pos) {
            return Math.max(6, super.getBlockLight(e, pos));
        }
    }

    /** A drop of moonlight: it hangs a little over the ground, and shines: about it the air is of one tone, and has its shape. */
    private static final class Light extends EntityRenderer<LightEntity> {
        private static final Identifier SKIN = skin("light");
        private static final RenderLayer DROP = RenderLayer.getEntityCutoutNoCull(SKIN), AIR = RenderLayer.getEntityTranslucentEmissive(SKIN);

        Light(EntityRendererFactory.Context context) {
            super(context);
            this.shadowRadius = 0.0F;
        }

        @Override
        public Identifier getTexture(LightEntity e) {
            return SKIN;
        }

        @Override
        protected int getBlockLight(LightEntity e, BlockPos pos) {
            return 15;
        }

        @Override
        public void render(LightEntity e, float yaw, float delta, MatrixStack matrices, VertexConsumerProvider consumers, int light) {
            float t = e.age + delta + e.getId() * 7;
            matrices.push();
            matrices.translate(0.0F, 0.32F + MathHelper.sin(t * 0.09F) * 0.04F, 0.0F);
            matrices.multiply(this.dispatcher.getRotation());
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
            sheet(matrices, consumers.getBuffer(DROP), 0.0F, 1.0F);
            sheet(matrices, consumers.getBuffer(AIR), 0.5F, MathHelper.sin(t * 0.13F) > 0.0F ? 0.34F : 0.24F);
            matrices.pop();
            super.render(e, yaw, delta, matrices, consumers, light);
        }

        /** Half the picture, a sixteenth of a block to the texel. */
        private static void sheet(MatrixStack matrices, VertexConsumer v, float u, float a) {
            MatrixStack.Entry m = matrices.peek();
            corner(v, m, -0.5, -0.5, 0.0, u, 1.0F, 1.0F, a, 15728880);
            corner(v, m, 0.5, -0.5, 0.0, u + 0.5F, 1.0F, 1.0F, a, 15728880);
            corner(v, m, 0.5, 0.5, 0.0, u + 0.5F, 0.0F, 1.0F, a, 15728880);
            corner(v, m, -0.5, 0.5, 0.0, u, 0.0F, 1.0F, a, 15728880);
        }
    }
}
