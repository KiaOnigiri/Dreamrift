package com.windykindy49.dreamrift.bed.client;

import com.windykindy49.dreamrift.bed.block.BedBlocks;
import com.windykindy49.dreamrift.bed.block.Mats;
import com.windykindy49.dreamrift.bed.entity.ChildEntity;
import com.windykindy49.dreamrift.bed.entity.FigureEntity;
import com.windykindy49.dreamrift.bed.entity.UnderlightEntity;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Room;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** The one who sleeps in the great bed, and what else in the room and before it is a likeness or a light. */
final class Sleeper {
    private Sleeper() {
    }

    /**
     * The child. It has the face of the one whose room it is, sixteen times as large, with its eyes shut; and where the quilt lies over its
     * breast the patches rise and fall, each by itself, as if the hill one stands on were breathing. It is.
     */
    static final class Child extends EntityRenderer<ChildEntity> {
        /** The part of the quilt that moves, in the measure of the room. */
        private static final int X0 = 11, X1 = 38, Z0 = 168, Z1 = 218;
        private static final Map<String, Sprite> PATCHES = new HashMap<>();
        private static float[] tops, swell;
        private float turn, turnWas;
        private int turned;

        Child(EntityRendererFactory.Context ctx) {
            super(ctx);
            this.shadowRadius = 0.0F;
        }

        @Override
        public boolean shouldRender(ChildEntity e, Frustum frustum, double x, double y, double z) {
            return true;
        }

        private static Identifier skin(ChildEntity e) {
            UUID who = e.who();
            MinecraftClient client = MinecraftClient.getInstance();
            PlayerListEntry entry = who == null || client.getNetworkHandler() == null ? null : client.getNetworkHandler().getPlayerListEntry(who);
            return entry != null ? entry.getSkinTexture() : who == null ? DefaultSkinHelper.getTexture() : DefaultSkinHelper.getTexture(who);
        }

        private static Sprite patch(String color) {
            return PATCHES.computeIfAbsent(color, c -> MinecraftClient.getInstance().getBlockRenderManager().getModels().getModelParticleSprite(BedBlocks.CLOTH.getDefaultState().with(Mats.COLOR, c)));
        }

        static void forget() {
            PATCHES.clear();
        }

        private static void measure() {
            int w = X1 - X0, l = Z1 - Z0;
            tops = new float[w * l];
            swell = new float[w * l];
            for (int z = 0; z < l; z++) {
                for (int x = 0; x < w; x++) {
                    double wx = X0 + x + 0.5, wz = Z0 + z + 0.5;
                    double high = Room.quilt(wx, wz) + (Z0 + z > 214 ? 1.0 : 0.0);
                    tops[z * w + x] = Room.BED_TOP + (float)Math.floor(high);
                    // most of it over the breast, less toward the knees, none at the rim of what moves
                    double a = (wx - 24.0) / 8.6, b = (wz - 205.0) / (wz < 205.0 ? 17.0 : 9.0);
                    double s = Math.exp(-a * a - b * b);
                    double rim = Math.min(1.0, Math.min(Math.min(x, w - 1 - x) / 3.0, z / 5.0));
                    swell[z * w + x] = (float)(s * rim);
                }
            }
        }

        @Override
        public void render(ChildEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider to, int light) {
            float breath = Night.breath(delta), fear = Night.fear(delta), age = e.age + delta;
            boolean cries = Night.phase() == NightRun.Phase.CRY;
            this.quilt(m, to, light, breath * (0.62F + 0.25F * fear));
            // the head: on its back, turned a little to the room; the more afraid, the more it turns from side to side
            if (this.turned != e.age) {
                this.turned = e.age;
                this.turnWas = this.turn;
                float want = fear > 0.35F ? MathHelper.sin(age * 0.045F * (0.6F + fear)) * 42.0F * fear + 14.0F : 26.0F;
                if (!Night.own()) {
                    // (whose room it is one is not told: they lie with their face to the wall, and only their hair is to be seen)
                    want = -118.0F + (fear > 0.35F ? MathHelper.sin(age * 0.05F) * 14.0F * fear : 0.0F);
                }
                this.turn += (want - this.turn) * 0.06F;
            }
            Identifier skin = skin(e);
            m.push();
            m.translate(0.0F, breath * 0.10F + (cries ? 1.2F : 0.0F), 0.0F);
            // lying: what was up looks to the headboard, what was before looks to the ceiling
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(cries ? 62.0F : 90.0F));
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
            this.trunk(m, to, skin, light);
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(9.0F));
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-MathHelper.lerp(delta, this.turnWas, this.turn)));
            VertexConsumer c = to.getBuffer(RenderLayer.getEntityCutoutNoCull(skin));
            cube(c, m.peek(), 0, 0, 8, 8, 8, -4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, light);
            this.lids(c, m.peek(), light, cries, fear, age);
            m.scale(1.12F, 1.12F, 1.12F);
            cube(to.getBuffer(RenderLayer.getEntityTranslucent(skin)), m.peek(), 32, 0, 8, 8, 8, -4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, light);
            m.pop();
            super.render(e, yaw, delta, m, to, light);
        }

        /** Shoulders and breast, which the quilt hides but for a hand's breadth. */
        private void trunk(MatrixStack m, VertexConsumerProvider to, Identifier skin, int light) {
            VertexConsumer c = to.getBuffer(RenderLayer.getEntityCutoutNoCull(skin));
            cube(c, m.peek(), 16, 16, 8, 12, 4, -4.0F, -15.6F, -2.6F, 8.0F, 12.0F, 4.0F, light);
            cube(c, m.peek(), 40, 16, 4, 12, 4, -8.0F, -16.0F, -2.8F, 4.0F, 12.0F, 4.0F, light);
            cube(c, m.peek(), 32, 48, 4, 12, 4, 4.0F, -16.0F, -2.8F, 4.0F, 12.0F, 4.0F, light);
        }

        /** Lids over its eyes: skin from the cheek, laid where the eyes are, with a dark line of lashes. When it cries they are up. */
        private void lids(VertexConsumer c, MatrixStack.Entry p, int light, boolean open, float fear, float age) {
            if (open) {
                return;
            }
            // (under them the eyes go to and fro when it dreams badly)
            float quiver = fear > 0.4F ? MathHelper.sin(age * 0.8F) * 0.06F : 0.0F;
            for (int side = 0; side < 2; side++) {
                float x0 = side == 0 ? -3.0F : 1.0F, u = (side == 0 ? 9.0F : 13.0F) / 64.0F, z = 4.035F;
                float[][] k = {{x0, -0.02F, u, 13.02F / 64.0F}, {x0 + 2.0F, -0.02F, u + 2.0F / 64.0F, 13.02F / 64.0F}, {x0 + 2.0F, -1.02F, u + 2.0F / 64.0F, 13.98F / 64.0F}, {x0, -1.02F, u, 13.98F / 64.0F}};
                for (float[] v : k) {
                    Look.corner(c, p.getPositionMatrix(), p.getNormalMatrix(), v[0], v[1], z, v[2], v[3], 0xFFFFFFFF, light, OverlayTexture.DEFAULT_UV, 0, 0, 1);
                }
                float y = -0.90F + quiver;
                float[][] lash = {{x0, y}, {x0 + 2.0F, y}, {x0 + 2.0F, y - 0.17F}, {x0, y - 0.17F}};
                for (float[] v : lash) {
                    Look.corner(c, p.getPositionMatrix(), p.getNormalMatrix(), v[0], v[1], z + 0.012F, u, 13.5F / 64.0F, 0xFF4A3830, light, OverlayTexture.DEFAULT_UV, 0, 0, 1);
                }
            }
        }

        /** A box of a skin, as the game lays skins out: {@code u, v} its corner on the picture, {@code w, h, d} its size there. The face looks to south. */
        private static void cube(VertexConsumer c, MatrixStack.Entry e, int u, int v, int w, int h, int d, float x, float y, float z, float sx, float sy, float sz, int light) {
            float x1 = x + sx, y1 = y + sy, z1 = z + sz;
            side(c, e, x, y1, z1, x1, y1, z1, x1, y, z1, x, y, z1, u + d, v + d, w, h, 0, 0, 1, light);
            side(c, e, x1, y1, z, x, y1, z, x, y, z, x1, y, z, u + d + w + d, v + d, w, h, 0, 0, -1, light);
            side(c, e, x, y1, z, x, y1, z1, x, y, z1, x, y, z, u, v + d, d, h, -1, 0, 0, light);
            side(c, e, x1, y1, z1, x1, y1, z, x1, y, z, x1, y, z1, u + d + w, v + d, d, h, 1, 0, 0, light);
            side(c, e, x, y1, z, x1, y1, z, x1, y1, z1, x, y1, z1, u + d, v, w, d, 0, 1, 0, light);
            side(c, e, x, y, z1, x1, y, z1, x1, y, z, x, y, z, u + d + w, v, w, d, 0, -1, 0, light);
        }

        private static void side(VertexConsumer c, MatrixStack.Entry e, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz, int u, int v, int w, int h,
            float nx, float ny, float nz, int light) {
            float u0 = u / 64.0F, u1 = (u + w) / 64.0F, v0 = v / 64.0F, v1 = (v + h) / 64.0F;
            Look.corner(c, e.getPositionMatrix(), e.getNormalMatrix(), ax, ay, az, u0, v0, 0xFFFFFFFF, light, OverlayTexture.DEFAULT_UV, nx, ny, nz);
            Look.corner(c, e.getPositionMatrix(), e.getNormalMatrix(), bx, by, bz, u1, v0, 0xFFFFFFFF, light, OverlayTexture.DEFAULT_UV, nx, ny, nz);
            Look.corner(c, e.getPositionMatrix(), e.getNormalMatrix(), cx, cy, cz, u1, v1, 0xFFFFFFFF, light, OverlayTexture.DEFAULT_UV, nx, ny, nz);
            Look.corner(c, e.getPositionMatrix(), e.getNormalMatrix(), dx, dy, dz, u0, v1, 0xFFFFFFFF, light, OverlayTexture.DEFAULT_UV, nx, ny, nz);
        }

        /** By how much what moves is larger on every side than the quilt of blocks under it, so that the two do not show through each other. */
        private static final float OVER = 0.012F;

        /** The quilt over the breast: every column of it stands as much higher as there is breath under it. */
        private void quilt(MatrixStack m, VertexConsumerProvider to, int light, float up) {
            if (tops == null) {
                measure();
            }
            int w = X1 - X0, l = Z1 - Z0;
            VertexConsumer c = to.getBuffer(RenderLayer.getEntitySolid(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE));
            MatrixStack.Entry e = m.peek();
            float ox = X0 - (float)Room.HEAD[0], oy = -(float)Room.HEAD[1], oz = Z0 - (float)Room.HEAD[2];
            for (int z = 0; z < l; z++) {
                for (int x = 0; x < w; x++) {
                    int i = z * w + x;
                    if (swell[i] < 0.02F) {
                        continue;
                    }
                    float y = tops[i] + swell[i] * up + OVER;
                    Sprite s = patch(Z0 + z > 214 ? "white" : Night.patch(X0 + x, Z0 + z));
                    float x0 = ox + x - OVER, z0 = oz + z - OVER, x1 = ox + x + 1.0F + OVER, z1 = oz + z + 1.0F + OVER, ty = oy + y;
                    float u0 = s.getMinU(), u1 = s.getMaxU(), v0 = s.getMinV(), v1 = s.getMaxV();
                    face(c, e, x0, ty, z0, x0, ty, z1, x1, ty, z1, x1, ty, z0, u0, v0, u0, v1, u1, v1, u1, v0, 0xFFFFFFFF, light);
                    // the sides that stand out over those beside it
                    for (int k = 0; k < 4; k++) {
                        int nx = x + (k == 0 ? -1 : k == 1 ? 1 : 0), nz = z + (k == 2 ? -1 : k == 3 ? 1 : 0);
                        float beside = nx < 0 || nz < 0 || nx >= w || nz >= l ? tops[i] : tops[nz * w + nx] + swell[nz * w + nx] * up;
                        float drop = Math.min(1.6F, y - beside);
                        if (drop <= 0.01F) {
                            continue;
                        }
                        float by = ty - drop, vb = v0 + (v1 - v0) * Math.min(1.0F, drop);
                        int shade = k < 2 ? 0xFFC7C7C7 : 0xFFE0E0E0;
                        if (k == 0) {
                            face(c, e, x0, ty, z0, x0, by, z0, x0, by, z1, x0, ty, z1, u0, v0, u0, vb, u1, vb, u1, v0, shade, light);
                        } else if (k == 1) {
                            face(c, e, x1, ty, z1, x1, by, z1, x1, by, z0, x1, ty, z0, u0, v0, u0, vb, u1, vb, u1, v0, shade, light);
                        } else if (k == 2) {
                            face(c, e, x1, ty, z0, x1, by, z0, x0, by, z0, x0, ty, z0, u0, v0, u0, vb, u1, vb, u1, v0, shade, light);
                        } else {
                            face(c, e, x0, ty, z1, x0, by, z1, x1, by, z1, x1, ty, z1, u0, v0, u0, vb, u1, vb, u1, v0, shade, light);
                        }
                    }
                }
            }
        }

        private static void face(VertexConsumer c, MatrixStack.Entry e, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz, float au, float av, float bu, float bv,
            float cu, float cv, float du, float dv, int argb, int light) {
            Look.corner(c, e.getPositionMatrix(), e.getNormalMatrix(), ax, ay, az, au, av, argb, light, OverlayTexture.DEFAULT_UV, 0, 1, 0);
            Look.corner(c, e.getPositionMatrix(), e.getNormalMatrix(), bx, by, bz, bu, bv, argb, light, OverlayTexture.DEFAULT_UV, 0, 1, 0);
            Look.corner(c, e.getPositionMatrix(), e.getNormalMatrix(), cx, cy, cz, cu, cv, argb, light, OverlayTexture.DEFAULT_UV, 0, 1, 0);
            Look.corner(c, e.getPositionMatrix(), e.getNormalMatrix(), dx, dy, dz, du, dv, argb, light, OverlayTexture.DEFAULT_UV, 0, 1, 0);
        }

        @Override
        public Identifier getTexture(ChildEntity e) {
            return skin(e);
        }
    }

    /** A figurine: the likeness of a pet, stock still, on a round foot of brass. */
    static final class Figure extends EntityRenderer<FigureEntity> {
        /** A toy is as large as a child's hand wants it: more than twice what the pet itself is to one as small as this. */
        private static final float LARGE = 2.3F;
        private final Map<FigureEntity, Entity> made = new WeakHashMap<>();

        Figure(EntityRendererFactory.Context ctx) {
            super(ctx);
            this.shadowRadius = 1.0F;
        }

        @Override
        public void render(FigureEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider to, int light) {
            if (e.of().isEmpty()) {
                return;
            }
            Entity pet = this.made.computeIfAbsent(e, k -> EntityType.getEntityFromNbt(k.of(), k.getWorld()).orElse(null));
            // (it is glazed, and catches what light there is in the depth of the shelf)
            light = net.minecraft.client.render.LightmapTextureManager.pack(net.minecraft.client.render.LightmapTextureManager.getBlockLightCoordinates(light),
                Math.max(11, net.minecraft.client.render.LightmapTextureManager.getSkyLightCoordinates(light)));
            m.push();
            m.scale(LARGE, LARGE, LARGE);
            VertexConsumer c = to.getBuffer(RenderLayer.getEntitySolid(new Identifier("dreamrift", "textures/block/bed_metal_brass.png")));
            for (float[] b : new float[][]{{0.62F, 0.44F}, {0.44F, 0.62F}, {0.56F, 0.56F}}) {
                Look.box(c, m.peek(), -b[0], 0.0F, -b[1], b[0], 0.16F, b[1], 0.5F, 0xFFFFFFFF, light);
            }
            if (pet != null) {
                pet.setPosition(e.getPos());
                pet.prevX = pet.lastRenderX = e.getX();
                pet.prevY = pet.lastRenderY = e.getY();
                pet.prevZ = pet.lastRenderZ = e.getZ();
                pet.age = 0;
                pet.setYaw(e.getYaw());
                pet.setHeadYaw(e.getYaw());
                pet.setBodyYaw(e.getYaw());
                pet.prevYaw = e.getYaw();
                if (pet instanceof net.minecraft.entity.LivingEntity l) {
                    l.prevBodyYaw = l.prevHeadYaw = e.getYaw();
                }
                if (pet instanceof net.minecraft.entity.passive.TameableEntity t) {
                    t.setInSittingPose(true);
                }
                m.push();
                m.translate(0.0F, 0.16F, 0.0F);
                this.dispatcher.setRenderShadows(false);
                this.dispatcher.render(pet, 0.0, 0.0, 0.0, e.getYaw(), 1.0F, m, to, light);
                this.dispatcher.setRenderShadows(MinecraftClient.getInstance().options.getEntityShadows().getValue());
                m.pop();
            }
            m.pop();
            super.render(e, yaw, delta, m, to, light);
        }

        @Override
        public Identifier getTexture(FigureEntity e) {
            return Look.skin("dust");
        }
    }

    /** Light under a bed: it lies on the floor round it like a rug, and in the gap itself it is too bright to see into. */
    static final class Underlight extends EntityRenderer<UnderlightEntity> {
        private static final Identifier RUG = new Identifier("dreamrift", "textures/misc/bed_underlight.png");

        Underlight(EntityRendererFactory.Context ctx) {
            super(ctx);
            this.shadowRadius = 0.0F;
        }

        @Override
        public void render(UnderlightEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider to, int light) {
            float age = e.age + delta;
            float in = Math.min(1.0F, age / 40.0F), glow = in * (0.82F + 0.10F * MathHelper.sin(age * 0.06F) + 0.05F * MathHelper.sin(age * 0.23F + 1.0F));
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-e.getYaw()));
            MatrixStack.Entry p = m.peek();
            VertexConsumer c = to.getBuffer(RenderLayer.getEyes(RUG));
            int a = (int)(255.0F * glow), rgb = 0xFF000000 | a << 16 | a * 205 / 255 << 8 | a * 128 / 255;
            // the bed is one wide and two long, its middle here; the rug of light goes two blocks out from it on every side, a texel to a pixel of the world
            float[][] rug = {{-2.5F, -3.0F, 0, 0}, {-2.5F, 3.0F, 0, 0.75F}, {2.5F, 3.0F, 0.625F, 0.75F}, {2.5F, -3.0F, 0.625F, 0}};
            for (float[] v : rug) {
                Look.corner(c, p.getPositionMatrix(), p.getNormalMatrix(), v[0], 0.012F, v[1], v[2], v[3], rgb, Look.BRIGHT, OverlayTexture.DEFAULT_UV, 0, 1, 0);
            }
            // rays that lean out of the gap, one leaf on each side
            int b = (int)(150.0F * glow), ray = 0xFF000000 | b << 16 | b * 200 / 255 << 8 | b * 120 / 255;
            float[][][] sides = {{{-0.5F, -1.0F}, {-0.5F, 1.0F}, {-0.55F, 0.0F}}, {{0.5F, 1.0F}, {0.5F, -1.0F}, {0.55F, 0.0F}}, {{-0.5F, 1.0F}, {0.5F, 1.0F}, {0.0F, 0.55F}}, {{0.5F, -1.0F}, {-0.5F, -1.0F}, {0.0F, -0.55F}}};
            for (float[][] s : sides) {
                float x0 = s[0][0], z0 = s[0][1], x1 = s[1][0], z1 = s[1][1], ox = s[2][0], oz = s[2][1];
                // (along the bed it is thirty-two pixels wide, across it sixteen; either is fourteen high)
                float u0 = 80.0F / 128.0F, u1 = (ox != 0.0F ? 112.0F : 96.0F) / 128.0F, v0 = ox != 0.0F ? 0.0F : 16.0F / 128.0F, v1 = v0 + 14.0F / 128.0F;
                float[][] k = {{x0, 0.01F, z0, u0, v1}, {x1, 0.01F, z1, u1, v1}, {x1 + ox * 1.16F, 0.61F, z1 + oz * 1.16F, u1, v0}, {x0 + ox * 1.16F, 0.61F, z0 + oz * 1.16F, u0, v0}};
                for (float[] v : k) {
                    Look.corner(c, p.getPositionMatrix(), p.getNormalMatrix(), v[0], v[1], v[2], v[3], v[4], ray, Look.BRIGHT, OverlayTexture.DEFAULT_UV, 0, 1, 0);
                }
            }
            m.pop();
            super.render(e, yaw, delta, m, to, light);
        }

        @Override
        public Identifier getTexture(UnderlightEntity e) {
            return RUG;
        }
    }
}
