package com.windykindy49.dreamrift.hotel.client;

import com.mojang.authlib.GameProfile;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.hotel.HotelBlocks;
import com.windykindy49.dreamrift.hotel.HotelEntities;
import com.windykindy49.dreamrift.hotel.block.Furniture;
import com.windykindy49.dreamrift.hotel.block.Upper;
import com.windykindy49.dreamrift.hotel.entity.BreathEntity;
import com.windykindy49.dreamrift.hotel.entity.GiantEntity;
import com.windykindy49.dreamrift.hotel.entity.MatronEntity;
import com.windykindy49.dreamrift.hotel.entity.NeighbourEntity;
import com.windykindy49.dreamrift.hotel.entity.OversleeperEntity;
import com.windykindy49.dreamrift.hotel.entity.ReflectionEntity;
import com.windykindy49.dreamrift.hotel.entity.ShadeEntity;
import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.scoreboard.AbstractTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.Team;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** How those above the twentieth number are drawn: the Matron, those who have overslept, the Neighbour's arm, shadows on sheets, one's own reflection, the one in the great bed, and walls that breathe. */
public final class UpperRenderers {
    private UpperRenderers() {
    }

    private static Identifier skin(String name) {
        return Dreamrift.id("textures/entity/" + name + ".png");
    }

    static void register() {
        EntityModelLayerRegistry.registerModelLayer(UpperModels.Matron.LAYER, UpperModels.Matron::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(UpperModels.Oversleeper.LAYER, UpperModels.Oversleeper::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(UpperModels.Arm.LAYER, UpperModels.Arm::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(UpperModels.GiantHead.LAYER, UpperModels.GiantHead::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(UpperModels.GiantArm.LAYER, UpperModels.GiantArm::texturedModelData);
        EntityRendererRegistry.register(HotelEntities.MATRON, Matron::new);
        EntityRendererRegistry.register(HotelEntities.OVERSLEEPER, Oversleeper::new);
        EntityRendererRegistry.register(HotelEntities.NEIGHBOUR, Neighbour::new);
        EntityRendererRegistry.register(HotelEntities.SHADE, Shade::new);
        EntityRendererRegistry.register(HotelEntities.REFLECTION, Reflection::new);
        EntityRendererRegistry.register(HotelEntities.GIANT, Giant::new);
        EntityRendererRegistry.register(HotelEntities.BREATH, Breath::new);
    }

    private static float soft(float f) {
        f = MathHelper.clamp(f, 0.0F, 1.0F);
        return f * f * (3.0F - 2.0F * f);
    }

    // ------------------------------------------------------------------------------------------------ the Matron

    public static final class Matron extends MobEntityRenderer<MatronEntity, UpperModels.Matron> {
        private static final Identifier SKIN = skin("hotel_matron");

        public Matron(EntityRendererFactory.Context context) {
            super(context, new UpperModels.Matron(context.getPart(UpperModels.Matron.LAYER)), 0.55F);
        }

        @Override
        public Identifier getTexture(MatronEntity e) {
            return SKIN;
        }
    }

    // ------------------------------------------------------------------------------------------------ one who has overslept

    public static final class Oversleeper extends MobEntityRenderer<OversleeperEntity, UpperModels.Oversleeper> {
        private static final Identifier[] SKINS = {skin("hotel_oversleeper_0"), skin("hotel_oversleeper_1"), skin("hotel_oversleeper_2"), skin("hotel_oversleeper_3")};

        public Oversleeper(EntityRendererFactory.Context context) {
            super(context, new UpperModels.Oversleeper(context.getPart(UpperModels.Oversleeper.LAYER)), 0.45F);
        }

        @Override
        public Identifier getTexture(OversleeperEntity e) {
            return SKINS[MathHelper.clamp(e.look(), 0, 3)];
        }

        @Override
        public void render(OversleeperEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider consumers, int light) {
            // (he throws no shadow on the ceiling he sleeps under)
            this.shadowRadius = e.isAsleep() && e.place() != OversleeperEntity.GROUND ? 0.0F : 0.45F;
            super.render(e, yaw, delta, m, consumers, light);
        }

        /** Who sleeps in a bed lies along it, his head on the pillow: on his back, or, if the bed hangs in the water over him, with his back to it and his face to the floor. */
        @Override
        protected void setupTransforms(OversleeperEntity e, MatrixStack m, float age, float bodyYaw, float delta) {
            super.setupTransforms(e, m, age, bodyYaw, delta);
            boolean over = e.place() == OversleeperEntity.AFLOAT;
            if (!over && e.place() != OversleeperEntity.BED) {
                return;
            }
            if (!over) {
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
            }
            m.translate(0.0F, over ? -0.04F : 0.10F, 0.0F);
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(over ? -90.0F : 90.0F));
            // (he is a little longer than his bed)
            m.scale(0.86F, 0.86F, 0.86F);
            m.translate(0.0F, -1.16F, 0.0F);
        }
    }

    // ------------------------------------------------------------------------------------------------ the Neighbour

    /** He himself is never seen: the paper swells under his fist, and when he means well, or does not, there is an arm. */
    public static final class Neighbour extends EntityRenderer<NeighbourEntity> {
        private static final Identifier SKIN = skin("hotel_neighbour");
        private static final int WIDE = 26, HIGH = 32;
        private final Papers papers = new Papers(WIDE, HIGH);
        private final UpperModels.Arm arm;
        private final ItemRenderer items;

        public Neighbour(EntityRendererFactory.Context context) {
            super(context);
            this.shadowRadius = 0.0F;
            this.arm = new UpperModels.Arm(context.getPart(UpperModels.Arm.LAYER));
            this.items = context.getItemRenderer();
        }

        @Override
        public Identifier getTexture(NeighbourEntity e) {
            return SKIN;
        }

        /** What a blow does to paper: out at once, back slowly, and a ring that runs away from it. */
        private static float blow(float d, float age) {
            float k = age < 1.5F ? age / 1.5F : (float)Math.exp(-(age - 1.5F) / 4.5F), front = d - age * 0.085F;
            return 0.21F * k * (float)Math.exp(-d * d / 0.055F) + 0.05F * MathHelper.sin(front * 30.0F) * (float)Math.exp(-front * front / 0.018F - age / 9.0F);
        }

        /** A hand pressed against the paper from behind: a palm and five fingers, spread. */
        private static float palm(float x, float y, float cx, float cy, float turn, float size) {
            float c = MathHelper.cos(turn), s = MathHelper.sin(turn), u = ((x - cx) * c + (y - cy) * s) / size, v = (-(x - cx) * s + (y - cy) * c) / size;
            float d = Papers.limb(u, v, 0.0F, -0.02F, 0.0F, 0.05F, 0.095F);
            for (int f = 0; f < 4; f++) {
                float a = (f - 1.5F) * 0.24F;
                d = Papers.join(d, Papers.limb(u, v, (f - 1.5F) * 0.055F, 0.12F, (f - 1.5F) * 0.055F + MathHelper.sin(a) * 0.20F, 0.12F + MathHelper.cos(a) * (f == 0 || f == 3 ? 0.15F : 0.20F), 0.024F), 0.02F);
            }
            d = Papers.join(d, Papers.limb(u, v, -0.08F, 0.0F, -0.21F, 0.09F, 0.028F), 0.03F);
            return d * size;
        }

        private static float pressed(float d) {
            return d < 0.0F ? 0.13F * (1.0F - (float)Math.exp(d * 22.0F)) : 0.0F;
        }

        @Override
        public void render(NeighbourEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider consumers, int light) {
            World world = e.getWorld();
            Direction face = e.face();
            float t = e.age + delta, held = e.stateAge + delta, blown = e.blowAge + delta;
            int state = e.state();
            double px = e.getX(), py = Math.floor(e.getY()), pz = e.getZ();
            float up = (float)(e.getY() - py) + 0.32F;
            Papers.Height how;
            if (state == NeighbourEntity.HANDS) {
                float fade = soft(held / 8.0F) * (1.0F - soft((held - 66.0F) / 16.0F));
                how = (x, y) -> {
                    float h = 0.0F;
                    for (int i = 0; i < 6; i++) {
                        float a = i * 2.399F + e.getId(), cx = (i - 2.5F) * 0.46F + 0.10F * MathHelper.sin(a * 3.1F), cy = 0.78F + 0.52F * MathHelper.sin(a * 1.7F);
                        float in = soft((held - i * 5.0F) / 9.0F);
                        // they slide down the paper, and feel about
                        cx += MathHelper.sin(t * 0.13F + a) * 0.07F;
                        cy -= held * 0.0026F * (1.0F + i % 3) - MathHelper.sin(t * 0.09F + a * 2.0F) * 0.04F;
                        if (Math.abs(x - cx) < 0.36F && Math.abs(y - cy) < 0.40F) {
                            h = Math.max(h, pressed(palm(x, y, cx, cy, MathHelper.sin(a) * 0.6F + MathHelper.sin(t * 0.11F + a) * 0.15F, 1.0F)) * in);
                        }
                    }
                    return h * fade;
                };
            } else {
                // between the blows somebody leans on the wall and listens
                float leans = switch (state) {
                    case NeighbourEntity.COMES -> 0.06F * soft(held / 18.0F);
                    case NeighbourEntity.KNOCKS, NeighbourEntity.LISTENS -> 0.055F + 0.012F * MathHelper.sin(t * 0.10F);
                    case NeighbourEntity.FROWNS -> 0.10F + 0.018F * MathHelper.sin(t * 1.7F);
                    case NeighbourEntity.BREAKS -> held < 10.0F ? 0.10F + 0.030F * held : 0.0F;
                    default -> 0.06F * (1.0F - soft(held / 10.0F));
                };
                how = (x, y) -> {
                    float d = MathHelper.sqrt(x * x + (y - up) * (y - up));
                    // a shoulder and the side of a head
                    float body = Papers.join(Papers.limb(x, y, 0.20F, up + 0.34F, 0.24F, up + 0.44F, 0.10F), Papers.limb(x, y, 0.40F, up - 0.10F, 0.42F, up - 0.52F, 0.17F), 0.08F);
                    return blow(d, blown) + (body < 0.0F ? leans * (1.0F - (float)Math.exp(body * 13.0F)) : 0.0F);
                };
            }
            this.papers.light(world, face, px, py, pz);
            m.push();
            m.translate(0.0, py - e.getY(), 0.0);
            this.papers.draw(world, face, px, py, pz, how, m, consumers);
            m.pop();
            float out = state == NeighbourEntity.GIVES ? soft((held - 10.0F) / 16.0F) : state == NeighbourEntity.BREAKS ? soft((held - 9.0F) / 4.0F) * (1.0F - soft((held - 34.0F) / 12.0F))
                : state == NeighbourEntity.GOES && !e.gift().isEmpty() ? 0.0F : state == NeighbourEntity.GOES ? 1.0F - soft(held / 12.0F) : 0.0F;
            if (out > 0.01F) {
                this.arm(e, face, state == NeighbourEntity.BREAKS, out, held, t, m, consumers, WorldRenderer.getLightmapCoordinates(world, BlockPos.ofFloored(px + face.getOffsetX() * 0.5, e.getY() + 0.3, pz + face.getOffsetZ() * 0.5)));
            }
            super.render(e, yaw, delta, m, consumers, light);
        }

        private void arm(NeighbourEntity e, Direction face, boolean angry, float out, float held, float t, MatrixStack m, VertexConsumerProvider consumers, int light) {
            float big = angry ? 1.62F : 1.0F;
            m.push();
            m.translate(0.0F, 0.30F, 0.0F);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - face.asRotation()));
            m.scale(-big, -big, big);
            ItemStack gift = e.gift();
            if (angry) {
                // it feels about with everything it has
                m.multiply(RotationAxis.POSITIVE_Y.rotation(MathHelper.sin((held - 10.0F) * 0.30F) * 0.42F * out));
                m.multiply(RotationAxis.POSITIVE_X.rotation(0.20F + MathHelper.sin((held - 10.0F) * 0.47F) * 0.16F));
                this.arm.pose(0.62F + 0.38F * MathHelper.sin(held * 0.7F), 1.0F, t);
            } else {
                // the palm up, and on it what he gives; when it has been taken the fingers shut
                m.multiply(RotationAxis.POSITIVE_Z.rotation(3.1415927F + MathHelper.sin(t * 0.07F) * 0.05F));
                this.arm.pose(gift.isEmpty() ? 1.0F - soft(held / 8.0F) * 0.8F : 0.86F, 0.18F, t);
            }
            m.translate(0.0F, 0.0F, (angry ? MathHelper.lerp(out, 2.3F, 0.0F) : MathHelper.lerp(out, 2.2F, 0.80F)));
            // (what is inside the wall need not come out of the other side of it)
            this.arm.upper.hidden = !angry;
            this.arm.upper.render(m, consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(SKIN)), light, OverlayTexture.DEFAULT_UV);
            if (!angry && !gift.isEmpty() && out > 0.1F) {
                this.arm.upper.rotate(m);
                this.arm.fore.rotate(m);
                this.arm.hand.rotate(m);
                m.translate(0.0F, 2.6F / 16.0F, -4.0F / 16.0F);
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(t * 1.2F % 360.0F));
                m.scale(0.8F, 0.8F, 0.8F);
                this.items.renderItem(gift, ModelTransformationMode.GROUND, light, OverlayTexture.DEFAULT_UV, m, consumers, e.getWorld(), e.getId());
            }
            m.pop();
        }
    }

    // ------------------------------------------------------------------------------------------------ a shadow on a sheet

    /** It is on every sheet that hangs between it and the one who looks, cut off where the cloth ends; below the hem there are two shoes. */
    public static final class Shade extends EntityRenderer<ShadeEntity> {
        private static final Identifier SKIN = skin("hotel_shades");
        private static final Identifier SHOES = skin("hotel_liftman");
        /** How large a figure is, in blocks; in the picture each is 24 texels by 40, so many apart. Which step comes after which. */
        private static final float WIDE = 1.5F, HIGH = 2.5F, HEM = 0.19F;
        private static final int[] STEPS = {0, 1, 0, 2};
        private final ModelPart[] shoes;

        public Shade(EntityRendererFactory.Context context) {
            super(context);
            this.shadowRadius = 0.0F;
            ModelPart part = context.getPart(HotelModels.Liftman.LAYER);
            this.shoes = new ModelPart[]{part.getChild("left_shoe"), part.getChild("right_shoe")};
        }

        @Override
        public Identifier getTexture(ShadeEntity e) {
            return SKIN;
        }

        @Override
        public void render(ShadeEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider consumers, int light) {
            Vec3d eye = this.dispatcher.camera.getPos(), at = new Vec3d(MathHelper.lerp(delta, e.lastRenderX, e.getX()), MathHelper.lerp(delta, e.lastRenderY, e.getY()), MathHelper.lerp(delta, e.lastRenderZ, e.getZ()));
            float shown = MathHelper.lerp(delta, e.shownBefore, e.shown), stride = MathHelper.lerp(delta, e.strideBefore, e.stride);
            int frame = e.stands() ? 3 : STEPS[MathHelper.floor(stride) % 4];
            Vec3d way = Vec3d.fromPolar(0.0F, e.getYaw());
            VertexConsumer buf = null;
            BlockPos here = BlockPos.ofFloored(at);
            BlockPos.Mutable p = new BlockPos.Mutable();
            for (int i = 0; i < 2; i++) {
                // sheets that hang across the one direction, and across the other
                boolean x = i == 0;
                double from = x ? at.x : at.z, to = x ? eye.x : eye.z, u0 = x ? at.z : at.x;
                int sign = to > from ? 1 : -1;
                for (int step = 0; step <= 3; step++) {
                    int plane = (x ? here.getX() : here.getZ()) + sign * step;
                    double line = plane + 0.5, off = Math.abs(line - from);
                    if (sign * (line - from) <= 0.05 || sign * (to - line) <= 0.05 || off > 2.8) {
                        continue;
                    }
                    // whoever stands nearer to the cloth throws the darker shadow, and the smaller one
                    float dark = shown * 0.74F * (1.0F - (float)off / 3.4F), large = 1.0F + (float)off * 0.10F, w = WIDE * large, h = HIGH * large;
                    double seen = line + sign * 0.075;
                    boolean flip = (x ? way.z : way.x) < 0.0;
                    for (int a = MathHelper.floor(u0 - w / 2.0F); a <= MathHelper.floor(u0 + w / 2.0F); a++) {
                        for (int y = here.getY(); y <= here.getY() + 3; y++) {
                            p.set(x ? plane : a, y, x ? a : plane);
                            BlockState st = e.getWorld().getBlockState(p);
                            if (!st.isOf(HotelBlocks.SHEET) || st.get(Upper.Sheet.PARTED) || (st.get(Furniture.FACING).getAxis() == Direction.Axis.X) != x) {
                                continue;
                            }
                            double a0 = Math.max(a, u0 - w / 2.0F), a1 = Math.min(a + 1.0, u0 + w / 2.0F), y0 = Math.max(y + (st.get(Upper.Sheet.HEIGHT) == Furniture.Curtain.Height.BOTTOM || st.get(Upper.Sheet.HEIGHT) == Furniture.Curtain.Height.SINGLE ? HEM : 0.0F), at.y), y1 = Math.min(y + 1.0, at.y + h);
                            if (a1 <= a0 || y1 <= y0) {
                                continue;
                            }
                            if (buf == null) {
                                buf = consumers.getBuffer(RenderLayer.getEntityTranslucent(SKIN));
                            }
                            float s0 = (float)((a0 - u0) / w + 0.5), s1 = (float)((a1 - u0) / w + 0.5), t0 = 1.0F - (float)((y0 - at.y) / h), t1 = 1.0F - (float)((y1 - at.y) / h);
                            if (flip) {
                                s0 = 1.0F - s0;
                                s1 = 1.0F - s1;
                            }
                            int near = WorldRenderer.getLightmapCoordinates(e.getWorld(), p);
                            float[][] c = {{(float)a0, (float)y0, s0, t0}, {(float)a1, (float)y0, s1, t0}, {(float)a1, (float)y1, s1, t1}, {(float)a0, (float)y1, s0, t1}};
                            double ax = a0 - at.x, bx = a1 - at.x, az = a0 - at.z, bz = a1 - at.z, o = seen - from;
                            double[][] q = x ? new double[][]{{o, y0 - at.y, a0 - at.z}, {o, y0 - at.y, a1 - at.z}, {o, y1 - at.y, a1 - at.z}, {o, y1 - at.y, a0 - at.z}} : new double[][]{{ax, y0 - at.y, o}, {bx, y0 - at.y, o}, {bx, y1 - at.y, o}, {ax, y1 - at.y, o}};
                            for (int k = 0; k < 4; k++) {
                                buf.vertex(m.peek().getPositionMatrix(), (float)q[k][0], (float)q[k][1], (float)q[k][2]).color(1.0F, 1.0F, 1.0F, dark).texture((frame * 32 + 4 + c[k][2] * 24.0F) / 128.0F, (e.who() % 3 * 42 + 1 + c[k][3] * 40.0F) / 128.0F)
                                    .overlay(OverlayTexture.DEFAULT_UV).light(near).normal(0.0F, 1.0F, 0.0F).next();
                            }
                        }
                    }
                }
            }
            // under the hem one sees what they stand in
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - e.getYaw()));
            m.scale(-1.0F, -1.0F, 1.0F);
            m.translate(0.0F, -1.5F, 0.0F);
            for (int s = 0; s < 2; s++) {
                this.shoes[s].resetTransform();
                float a = MathHelper.sin(stride * 1.5707964F + s * 3.1415927F);
                this.shoes[s].pivotZ = e.stands() ? 0.0F : a * 4.2F;
                this.shoes[s].pivotY -= e.stands() ? 0.0F : Math.max(0.0F, MathHelper.cos(stride * 1.5707964F + s * 3.1415927F)) * 1.6F;
                this.shoes[s].render(m, consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(SHOES)), light, OverlayTexture.DEFAULT_UV);
            }
            m.pop();
            super.render(e, yaw, delta, m, consumers, light);
        }
    }

    // ------------------------------------------------------------------------------------------------ one's own reflection

    /** Whoever it belongs to, with everything they wear, the wrong way round. When it goes about its own business it still looks like them. */
    public static final class Reflection extends EntityRenderer<ReflectionEntity> {
        private final Map<ReflectionEntity, Likeness> all = new WeakHashMap<>();

        public Reflection(EntityRendererFactory.Context context) {
            super(context);
            this.shadowRadius = 0.0F;
        }

        @Override
        public Identifier getTexture(ReflectionEntity e) {
            return SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE;
        }

        /** A likeness of a player that is in no world, and over whose head no name is written. */
        private static final class Likeness extends OtherClientPlayerEntity {
            private static final Team NAMELESS = new Team(new Scoreboard(), "dreamrift_reflection");

            static {
                NAMELESS.setNameTagVisibilityRule(AbstractTeam.VisibilityRule.NEVER);
            }

            Likeness(ClientWorld world, GameProfile profile) {
                super(world, profile);
            }

            @Override
            public AbstractTeam getScoreboardTeam() {
                return NAMELESS;
            }

            void parts(PlayerEntity of) {
                this.dataTracker.set(PLAYER_MODEL_PARTS, of.getDataTracker().get(PLAYER_MODEL_PARTS));
            }
        }

        @Override
        public void render(ReflectionEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider consumers, int light) {
            if (e.owner() == null || !(e.getWorld() instanceof ClientWorld world) || !(world.getPlayerByUuid(e.owner()) instanceof AbstractClientPlayerEntity o)) {
                return;
            }
            Likeness l = this.all.get(e);
            if (l == null || !l.getUuid().equals(o.getUuid()) || l.getWorld() != world) {
                l = new Likeness(world, o.getGameProfile());
                this.all.put(e, l);
            }
            if (l.age != e.age) {
                l.age = e.age;
                for (EquipmentSlot s : EquipmentSlot.values()) {
                    l.equipStack(s, o.getEquippedStack(s));
                }
                l.setMainArm(o.getMainArm().getOpposite());
                l.parts(o);
                if (!e.held().isEmpty()) {
                    l.equipStack(EquipmentSlot.MAINHAND, e.held());
                }
                l.limbAnimator.updateLimbs(Math.min(1.0F, (float)Math.sqrt(MathHelper.square(e.getX() - e.prevX) + MathHelper.square(e.getZ() - e.prevZ)) * 4.0F), 0.4F);
                l.prevBodyYaw = l.bodyYaw;
                l.prevHeadYaw = l.headYaw;
                l.prevPitch = l.getPitch();
                if (e.follows()) {
                    // (it stands the other way round: what looks to the right looks to the left there)
                    l.bodyYaw = l.prevBodyYaw + MathHelper.wrapDegrees(-o.bodyYaw - l.prevBodyYaw);
                    l.headYaw = l.prevHeadYaw + MathHelper.wrapDegrees(-o.headYaw - l.prevHeadYaw);
                    l.setPitch(o.getPitch());
                    l.setPose(o.getPose());
                } else {
                    l.bodyYaw += MathHelper.clamp(MathHelper.wrapDegrees(e.getYaw() - l.bodyYaw), -18.0F, 18.0F);
                    l.headYaw = l.prevHeadYaw + MathHelper.clamp(MathHelper.wrapDegrees(e.getYaw() - l.prevHeadYaw), -26.0F, 26.0F);
                    l.setPitch(l.getPitch() * 0.8F);
                    l.setPose(net.minecraft.entity.EntityPose.STANDING);
                }
                l.setYaw(l.headYaw);
                l.prevYaw = l.prevHeadYaw;
            }
            l.setPos(e.getX(), e.getY(), e.getZ());
            boolean follows = e.follows();
            l.handSwinging = follows && o.handSwinging;
            l.handSwingProgress = follows ? o.handSwingProgress : 0.0F;
            l.lastHandSwingProgress = follows ? o.lastHandSwingProgress : 0.0F;
            l.preferredHand = o.preferredHand;
            m.push();
            if (l.isInSneakingPose()) {
                m.translate(0.0, -0.125, 0.0);
            }
            this.dispatcher.getRenderer((AbstractClientPlayerEntity)l).render(l, l.headYaw, delta, m, consumers, light);
            m.pop();
        }
    }

    // ------------------------------------------------------------------------------------------------ in the great bed

    /** The head of one who has overslept, eight times as large, on its pillow; and an arm that hangs over the edge and goes down to the floor when it feels for something. */
    public static final class Giant extends EntityRenderer<GiantEntity> {
        private static final Identifier SKIN = skin("hotel_giant"), ARM = skin("hotel_giant_arm");
        private final UpperModels.GiantHead face;
        private final UpperModels.GiantArm arm;

        public Giant(EntityRendererFactory.Context context) {
            super(context);
            this.shadowRadius = 0.0F;
            this.face = new UpperModels.GiantHead(context.getPart(UpperModels.GiantHead.LAYER));
            this.arm = new UpperModels.GiantArm(context.getPart(UpperModels.GiantArm.LAYER));
        }

        @Override
        public Identifier getTexture(GiantEntity e) {
            return SKIN;
        }

        /** The lamp beside the bed shines on him through its shade; what the blocks of the shade let by would leave him in the dark. */
        private static int lamplight(net.minecraft.world.BlockRenderView world, BlockPos at) {
            int light = WorldRenderer.getLightmapCoordinates(world, at);
            return net.minecraft.client.render.LightmapTextureManager.pack(Math.min(15, net.minecraft.client.render.LightmapTextureManager.getBlockLightCoordinates(light) + 4),
                net.minecraft.client.render.LightmapTextureManager.getSkyLightCoordinates(light));
        }

        @Override
        public boolean shouldRender(GiantEntity e, net.minecraft.client.render.Frustum frustum, double x, double y, double z) {
            return true;
        }

        @Override
        public void render(GiantEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider consumers, int light) {
            float t = e.age + delta, held = e.stateAge + delta;
            int state = e.state();
            Direction to = Direction.fromRotation(e.getYaw());
            float awake = state == GiantEntity.REACHES ? soft(held / 14.0F) * (1.0F - soft((held - 62.0F) / 14.0F)) : 0.0F, stirs = state == GiantEntity.STIRS ? soft(held / 10.0F) : 0.0F;
            this.face.pose(t, stirs, awake);
            ModelPart head = this.face.head;
            head.pitch = 0.10F + 0.03F * MathHelper.sin(t * 0.033F) - awake * 0.22F;
            head.yaw = awake * 0.45F + stirs * 0.10F * MathHelper.sin(held * 0.12F);
            // on its back: the crown to the head of the bed, the face to the ceiling
            m.push();
            m.translate(-to.getOffsetX() * 2.3, 1.25 + 0.10 * MathHelper.sin(t * 0.033F) + awake * 0.3, -to.getOffsetZ() * 2.3);
            Matrix4f on = new Matrix4f().setColumn(0, new org.joml.Vector4f(-to.getOffsetZ(), 0.0F, to.getOffsetX(), 0.0F)).setColumn(1, new org.joml.Vector4f(-to.getOffsetX(), 0.0F, -to.getOffsetZ(), 0.0F)).setColumn(2, new org.joml.Vector4f(0.0F, -1.0F, 0.0F, 0.0F));
            m.multiplyPositionMatrix(on);
            m.peek().getNormalMatrix().mul(new Matrix3f(on));
            m.scale(UpperModels.GIANT, UpperModels.GIANT, UpperModels.GIANT);
            // (he himself stands in the middle of his pillow, where it is dark: the light on his face is that over it)
            head.render(m, consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(SKIN)), lamplight(e.getWorld(), BlockPos.ofFloored(e.getX() + to.getOffsetX() * 2.0, e.getY() + 5.5, e.getZ() + to.getOffsetZ() * 2.0)), OverlayTexture.DEFAULT_UV);
            m.pop();
            // the arm: out from under the blanket to the side, and down
            Direction side = to.rotateYClockwise();
            Vec3d elbow = new Vec3d(side.getOffsetX() * 10.4 - to.getOffsetX() * 3.0, -1.6 - awake * 2.1, side.getOffsetZ() * 10.4 - to.getOffsetZ() * 3.0);
            m.push();
            m.translate(elbow.x, elbow.y, elbow.z);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - side.asRotation()));
            m.scale(-UpperModels.GIANT, -UpperModels.GIANT, UpperModels.GIANT);
            this.arm.pose(0.55F + awake * 0.35F + stirs * 0.2F * MathHelper.sin(t * 0.5F), 0.12F + awake * 0.9F + stirs * 0.4F, t * (0.35F + awake * 0.8F));
            // (its elbow is where the matrix stands)
            this.arm.upper.pivotZ += 16.0F;
            this.arm.upper.yaw = awake * 0.10F * MathHelper.sin(t * 0.21F);
            this.arm.fore.pitch += 1.45F - awake * 0.20F + MathHelper.sin(t * 0.033F) * 0.02F + awake * 0.16F * MathHelper.sin(t * 0.17F);
            this.arm.fore.roll += awake * 0.22F * MathHelper.sin(t * 0.23F);
            this.arm.hand.pitch += -0.25F - awake * 0.55F;
            BlockPos by = BlockPos.ofFloored(e.getX() + elbow.x + side.getOffsetX(), e.getY() + elbow.y - 4.0, e.getZ() + elbow.z);
            this.arm.upper.render(m, consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(ARM)), lamplight(e.getWorld(), by), OverlayTexture.DEFAULT_UV);
            m.pop();
        }
    }

    // ------------------------------------------------------------------------------------------------ walls that breathe

    /** Both long walls of the room, drawn once more before themselves and as far into the room as they have come. Whatever hangs on them goes in under the paper. */
    public static final class Breath extends EntityRenderer<BreathEntity> {
        private static final int CUT = 4, ROWS = 7;

        public Breath(EntityRendererFactory.Context context) {
            super(context);
            this.shadowRadius = 0.0F;
        }

        @Override
        public Identifier getTexture(BreathEntity e) {
            return SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE;
        }

        @Override
        public boolean shouldRender(BreathEntity e, net.minecraft.client.render.Frustum frustum, double x, double y, double z) {
            return true;
        }

        @Override
        public void render(BreathEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider consumers, int light) {
            World world = e.getWorld();
            BlockPos corner = e.corner();
            double in = BreathEntity.in(e.phase(world.getTime() + (double)delta)) * BreathEntity.FAR;
            if (in < 0.004) {
                return;
            }
            VertexConsumer buf = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE));
            MatrixStack.Entry p = m.peek();
            int length = e.length();
            for (int side = 0; side < 2; side++) {
                boolean east = side == 1;
                int wall = east ? corner.getX() + e.wide() - 1 : corner.getX();
                double plane = east ? wall : wall + 1.0;
                int sign = east ? -1 : 1;
                float[][] far = new float[length * CUT + 1][ROWS * CUT + 1];
                float[][] lamps = new float[length + 2][ROWS + 2], sky = new float[length + 2][ROWS + 2];
                for (int i = 0; i <= length * CUT; i++) {
                    for (int j = 0; j <= ROWS * CUT; j++) {
                        far[i][j] = (float)(in * Math.max(0.0, e.swell(east, i / (double)CUT, j / (double)CUT)));
                    }
                }
                for (int i = 0; i < length + 2; i++) {
                    for (int j = 0; j < ROWS + 2; j++) {
                        float h = far[MathHelper.clamp((i * CUT) - CUT / 2, 0, length * CUT)][MathHelper.clamp((j * CUT) - CUT / 2, 0, ROWS * CUT)];
                        int l = WorldRenderer.getLightmapCoordinates(world, BlockPos.ofFloored(plane + sign * (h + 0.3), corner.getY() + 1 + MathHelper.clamp(j - 1, 0, 3), corner.getZ() + MathHelper.clamp(i - 1, 1, length - 2)));
                        lamps[i][j] = l & 0xFFFF;
                        sky[i][j] = l >> 16 & 0xFFFF;
                    }
                }
                BlockPos.Mutable at = new BlockPos.Mutable();
                for (int z = 1; z < length - 1; z++) {
                    for (int y = 0; y < ROWS; y++) {
                        at.set(wall, corner.getY() + 1 + y, corner.getZ() + z);
                        BlockState st = world.getBlockState(at);
                        if (!st.isOpaqueFullCube(world, at) || y > 1 && world.getBlockState(at.add(sign, 0, 0)).isOpaqueFullCube(world, at)) {
                            continue;
                        }
                        Sprite s = MinecraftClient.getInstance().getBlockRenderManager().getModels().getModelParticleSprite(st);
                        for (int a = 0; a < CUT; a++) {
                            for (int b = 0; b < CUT; b++) {
                                int i = z * CUT + a, j = y * CUT + b;
                                float h00 = far[i][j], h10 = far[i + 1][j], h01 = far[i][j + 1], h11 = far[i + 1][j + 1];
                                if (h00 + h10 + h01 + h11 < 0.004F) {
                                    continue;
                                }
                                float gz = (h10 + h11 - h00 - h01) * CUT * 0.5F, gy = (h01 + h11 - h00 - h10) * CUT * 0.5F;
                                float shade = Math.round(MathHelper.clamp(0.62F * (1.0F + gz * 0.20F * sign - gy * 0.35F) + 0.05F * (h00 / (float)BreathEntity.FAR), 0.30F, 1.0F) * 24.0F) / 24.0F;
                                // (which way along the wall the pattern runs: as it does on the block itself)
                                float u0 = s.getFrameU(east ? a * 16.0 / CUT : 16.0 - a * 16.0 / CUT), u1 = s.getFrameU(east ? (a + 1) * 16.0 / CUT : 16.0 - (a + 1) * 16.0 / CUT);
                                float v0 = s.getFrameV(16.0 - b * 16.0 / CUT), v1 = s.getFrameV(16.0 - (b + 1) * 16.0 / CUT);
                                this.put(e, buf, p, plane, sign, i, j, h00, u0, v0, shade, lamps, sky);
                                this.put(e, buf, p, plane, sign, i + 1, j, h10, u1, v0, shade, lamps, sky);
                                this.put(e, buf, p, plane, sign, i + 1, j + 1, h11, u1, v1, shade, lamps, sky);
                                this.put(e, buf, p, plane, sign, i, j + 1, h01, u0, v1, shade, lamps, sky);
                            }
                        }
                    }
                }
            }
        }

        private void put(BreathEntity e, VertexConsumer buf, MatrixStack.Entry p, double plane, int sign, int i, int j, float h, float u, float v, float s, float[][] lamps, float[][] sky) {
            float a = i / (float)CUT + 0.5F, b = j / (float)CUT + 0.5F;
            int k = Math.min(lamps.length - 2, (int)a), n = Math.min(lamps[0].length - 2, (int)b);
            float fa = a - k, fb = b - n;
            int l = (int)MathHelper.lerp(fb, MathHelper.lerp(fa, lamps[k][n], lamps[k + 1][n]), MathHelper.lerp(fa, lamps[k][n + 1], lamps[k + 1][n + 1]))
                | (int)MathHelper.lerp(fb, MathHelper.lerp(fa, sky[k][n], sky[k + 1][n]), MathHelper.lerp(fa, sky[k][n + 1], sky[k + 1][n + 1])) << 16;
            BlockPos c = e.corner();
            buf.vertex(p.getPositionMatrix(), (float)(plane + sign * (h + 0.004) - e.getX()), (float)(c.getY() + 1 + j / (double)CUT - e.getY()), (float)(c.getZ() + i / (double)CUT - e.getZ())).color(s, s, s, 1.0F)
                .texture(u, v).overlay(OverlayTexture.DEFAULT_UV).light(l).normal(0.0F, 1.0F, 0.0F).next();
        }
    }
}
