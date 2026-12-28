package com.windykindy49.dreamrift.bed.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.bed.entity.PloughEntity;
import com.windykindy49.dreamrift.bed.entity.ShipEntity;
import com.windykindy49.dreamrift.bed.entity.StickerEntity;
import com.windykindy49.dreamrift.bed.entity.WayEntity;
import com.windykindy49.dreamrift.bed.other.Stickers;
import java.util.UUID;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** The doors in the back of the wardrobe, stickers on whatever they stick to, and two toys that one brings home. */
final class Things5 {
    private Things5() {
    }

    static Identifier sticker(int n) {
        return new Identifier("dreamrift", "textures/item/bed_sticker_" + Stickers.id(n) + ".png");
    }

    // ------------------------------------------------------------------ the doors
    static final class Way extends EntityRenderer<WayEntity> {
        private static final Identifier PICTURES = Look.skin("way_pictures"), CHALK = Look.skin("way_chalk");

        Way(EntityRendererFactory.Context ctx) {
            super(ctx);
        }

        @Override
        public void render(WayEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider to, int light) {
            float turn = MathHelper.lerp(delta, e.turnWas, e.turn);
            m.push();
            // it looks to the west; from now on its picture lies before us, from left (the north) to right
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-90.0F));
            if (e.kind() == WayEntity.CHILD) {
                m.translate(-6.0, 0.0, 0.0);
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-turn * 66.0F));
                Kit k = new Kit(m, light);
                // boards, two bars across them, a knob; and what hangs on it
                for (int i = 0; i < 4; i++) {
                    k.box("wood_cherry", 0.05 + i * 3.0, 0.05, -0.5, 2.92 + i * 3.0, 15.9, 0.0);
                }
                k.box("wood_walnut", 0.2, 2.2, -0.05, 11.8, 3.6, 0.22).box("wood_walnut", 0.2, 12.4, -0.05, 11.8, 13.8, 0.22).ball("metal_brass", 10.7, 7.4, 0.5, 0.62).box("metal_brass", 10.3, 6.4, 0.0, 11.1, 8.4, 0.1);
                k.draw(to);
                if (e.waits()) {
                    MatrixStack.Entry p = m.peek();
                    m.push();
                    m.translate(5.4, 7.9, 0.26);
                    m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-3.0F));
                    quad(to.getBuffer(RenderLayer.getEntityCutoutNoCull(PICTURES)), m.peek(), -3.6F, -2.6F, 7.2F, 5.4F, e.theme().ordinal() * 0.2F, 0.0F, 0.2F, 1.0F, light);
                    m.pop();
                }
            } else {
                // chalk on the boards: a door as a child draws one, and over it a face. It can be made out in the dark too: nobody has a lamp there
                light = LightmapTextureManager.pack(Math.max(LightmapTextureManager.getBlockLightCoordinates(light), 10), LightmapTextureManager.getSkyLightCoordinates(light));
                MatrixStack.Entry p = m.peek();
                m.push();
                m.translate(0.0, 0.0, 0.03 + turn * 0.02);
                quad(to.getBuffer(RenderLayer.getEntityCutoutNoCull(CHALK)), m.peek(), -4.0F, 0.0F, 8.0F, 13.0F, e.kind() == WayEntity.HOME ? 0.5F : 0.0F, 0.0F, 0.5F, 1.0F, light);
                m.translate(0.0, 0.0, 0.02);
                Identifier skin = skin(e.who());
                VertexConsumer c = to.getBuffer(RenderLayer.getEntityCutoutNoCull(skin));
                quad(c, m.peek(), -1.5F, 7.4F, 3.0F, 3.0F, 8.0F / 64.0F, 8.0F / 64.0F, 8.0F / 64.0F, 8.0F / 64.0F, light);
                m.translate(0.0, 0.0, 0.02);
                quad(to.getBuffer(RenderLayer.getEntityCutoutNoCull(skin)), m.peek(), -1.6F, 7.3F, 3.2F, 3.2F, 40.0F / 64.0F, 8.0F / 64.0F, 8.0F / 64.0F, 8.0F / 64.0F, light);
                m.pop();
            }
            m.pop();
            super.render(e, yaw, delta, m, to, light);
        }

        private static Identifier skin(UUID who) {
            MinecraftClient client = MinecraftClient.getInstance();
            PlayerListEntry entry = who == null || client.getNetworkHandler() == null ? null : client.getNetworkHandler().getPlayerListEntry(who);
            return entry != null ? entry.getSkinTexture() : who == null ? DefaultSkinHelper.getTexture() : DefaultSkinHelper.getTexture(who);
        }

        @Override
        public Identifier getTexture(WayEntity e) {
            return CHALK;
        }
    }

    static void quad(VertexConsumer c, MatrixStack.Entry p, float x, float y, float w, float h, float u, float v, float du, float dv, int light) {
        float[][] k = {{x, y + h, u, v}, {x, y, u, v + dv}, {x + w, y, u + du, v + dv}, {x + w, y + h, u + du, v}};
        for (float[] q : k) {
            Look.corner(c, p.getPositionMatrix(), p.getNormalMatrix(), q[0], q[1], 0.0F, q[2], q[3], 0xFFFFFFFF, light, OverlayTexture.DEFAULT_UV, 0, 0, 1);
        }
    }

    // ------------------------------------------------------------------ stickers
    static final class Stuck extends EntityRenderer<StickerEntity> {
        Stuck(EntityRendererFactory.Context ctx) {
            super(ctx);
        }

        @Override
        public void render(StickerEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider to, int light) {
            m.push();
            Direction s = e.side();
            if (s.getAxis().isVertical()) {
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - e.roll()));
                m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(s == Direction.UP ? -90.0F : 90.0F));
            } else {
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-s.asRotation()));
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(e.roll()));
            }
            float h = (float)StickerEntity.WIDE * 0.5F;
            quad(to.getBuffer(RenderLayer.getEntityCutoutNoCull(sticker(e.which()))), m.peek(), -h, -h, h * 2.0F, h * 2.0F, 0, 0, 1, 1, light);
            m.pop();
            super.render(e, yaw, delta, m, to, light);
        }

        /** The light of what is before it, not of what it sticks to. */
        @Override
        protected int getBlockLight(StickerEntity e, net.minecraft.util.math.BlockPos pos) {
            return super.getBlockLight(e, net.minecraft.util.math.BlockPos.ofFloored(e.getPos().add(net.minecraft.util.math.Vec3d.of(e.side().getVector()).multiply(0.3))));
        }

        @Override
        protected int getSkyLight(StickerEntity e, net.minecraft.util.math.BlockPos pos) {
            return super.getSkyLight(e, net.minecraft.util.math.BlockPos.ofFloored(e.getPos().add(net.minecraft.util.math.Vec3d.of(e.side().getVector()).multiply(0.3))));
        }

        @Override
        public Identifier getTexture(StickerEntity e) {
            return sticker(e.which());
        }
    }

    /** On whatever one wears: up to three to a piece, each in its place. */
    static final class Worn<T extends LivingEntity, M extends BipedEntityModel<T>> extends FeatureRenderer<T, M> {
        private static final Identifier SHEET = Look.skin("stickers");
        /** Where on each piece: which part, x, y, z, how it is turned (degrees), and how askew it is stuck; in the sixteenths of the model. Each is five of them across, as many as it has dots. */
        private static final float[][] HEAD = {{0, -1.9F, -6.2F, -5.12F, 0, -8}, {0, 5.12F, -5.4F, 0.4F, -90, 6}, {0, -5.12F, -5.6F, -0.6F, 90, -7}},
            CHEST = {{1, 1.5F, 3.2F, -3.12F, 0, 7}, {1, -1.5F, 8.6F, -3.12F, 0, -10}, {1, 0.0F, 4.6F, 3.12F, 180, 5}},
            LEGS = {{2, -0.2F, 3.0F, -2.62F, 0, -9}, {3, 0.3F, 4.5F, -2.62F, 0, 8}, {2, -2.62F, 4.4F, 0.0F, 90, 4}}, FEET = {{2, -0.3F, 9.2F, -3.12F, 0, 6}, {3, 0.3F, 9.0F, -3.12F, 0, -8}, {2, -3.12F, 9.0F, 0.0F, 90, 8}};

        Worn(FeatureRendererContext<T, M> context) {
            super(context);
        }

        @Override
        public void render(MatrixStack m, VertexConsumerProvider to, int light, T who, float limb, float amount, float delta, float age, float headYaw, float headPitch) {
            this.piece(m, to, light, who.getEquippedStack(EquipmentSlot.HEAD), HEAD);
            this.piece(m, to, light, who.getEquippedStack(EquipmentSlot.CHEST), CHEST);
            this.piece(m, to, light, who.getEquippedStack(EquipmentSlot.LEGS), LEGS);
            this.piece(m, to, light, who.getEquippedStack(EquipmentSlot.FEET), FEET);
        }

        private void piece(MatrixStack m, VertexConsumerProvider to, int light, ItemStack worn, float[][] places) {
            int[] on = worn.isEmpty() ? new int[0] : Stickers.on(worn);
            for (int i = 0; i < on.length && i < places.length; i++) {
                float[] at = places[i];
                BipedEntityModel<T> model = this.getContextModel();
                ModelPart part = at[0] == 0 ? model.head : at[0] == 1 ? model.body : at[0] == 2 ? model.rightLeg : model.leftLeg;
                m.push();
                part.rotate(m);
                m.translate(at[1] / 16.0F, at[2] / 16.0F, at[3] / 16.0F);
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(at[4]));
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F + at[5]));
                float h = 2.5F / 16.0F;
                int n = Math.floorMod(on[i], Stickers.MANY);
                // (the model stands on its head, and its front is towards the north)
                quad(to.getBuffer(RenderLayer.getEntityCutoutNoCull(SHEET)), m.peek(), -h, -h, h * 2.0F, h * 2.0F, (n % 8 * 8 + 5) / 64.0F, n / 8 * 8 / 32.0F, -5.0F / 64.0F, 5.0F / 32.0F, light);
                m.pop();
            }
        }
    }

    // ------------------------------------------------------------------ out of the bottle
    static final class Ship extends EntityRenderer<ShipEntity> {
        Ship(EntityRendererFactory.Context ctx) {
            super(ctx);
            this.shadowRadius = 0.8F;
        }

        @Override
        public void render(ShipEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider to, int light) {
            m.push();
            m.translate(0.0, 0.10, 0.0);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw));
            float hurt = e.getDamageWobbleTicks() - delta, much = Math.max(0.0F, e.getDamageWobbleStrength() - delta);
            if (hurt > 0.0F) {
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(MathHelper.sin(hurt) * hurt * much / 10.0F * e.getDamageWobbleSide()));
            }
            float bubble = e.interpolateBubbleWobble(delta);
            if (!MathHelper.approximatelyEquals(bubble, 0.0F)) {
                m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(bubble));
            }
            Kit k = new Kit(m, light);
            draw(k, e.age + delta, e.hasPassengers());
            k.draw(to);
            // (no water is to be seen in her)
            if (!e.isSubmergedInWater()) {
                VertexConsumer c = to.getBuffer(RenderLayer.getWaterMask());
                MatrixStack.Entry p = m.peek();
                for (float[] v : new float[][]{{-0.62F, -1.0F}, {-0.62F, 0.9F}, {0.62F, 0.9F}, {0.62F, -1.0F}}) {
                    c.vertex(p.getPositionMatrix(), v[0], 0.42F, v[1]).color(255, 255, 255, 255).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(p.getNormalMatrix(), 0, 1, 0).next();
                }
            }
            m.pop();
            super.render(e, yaw, delta, m, to, light);
        }

        static void draw(Kit k, float age, boolean sails) {
            String hull = "wood_cherry", dark = "wood_walnut";
            k.box(hull, -0.58, -0.10, -1.10, 0.58, 0.04, 1.0);
            for (int s = -1; s <= 1; s += 2) {
                k.box(hull, s * 0.66 - 0.07, 0.0, -1.16, s * 0.66 + 0.07, 0.48, 0.92).box(dark, s * 0.67 - 0.09, 0.46, -1.18, s * 0.67 + 0.09, 0.55, 0.94).box("paint_yellow", s * 0.735 - 0.01, 0.24, -1.16, s * 0.735 + 0.01, 0.30, 0.92);
                k.push().move(s * 0.62, 0.0, 0.88).turn('y', -s * 42.0F).box(hull, -0.07, 0.0, 0.0, 0.07, 0.52, 0.92).box(dark, -0.09, 0.50, -0.02, 0.09, 0.60, 0.94).pop();
            }
            k.box(hull, -0.66, 0.0, -1.28, 0.66, 0.94, -1.14).box(dark, -0.70, 0.92, -1.30, 0.70, 1.02, -1.10).box("metal_brass", -0.14, 0.58, -1.31, 0.14, 0.80, -1.27).box("metal_brass", -0.06, 0.34, 1.46, 0.06, 0.74, 1.62);
            k.push().move(0.0, 0.62, 1.44).turn('x', -26.0F).box(dark, -0.05, -0.05, 0.0, 0.05, 0.05, 0.8).pop();
            // the mast, and a sail that fills when somebody is on board
            float full = sails ? 0.16F + 0.03F * MathHelper.sin(age * 0.08F) : 0.04F;
            k.box("wood_honey", -0.06, 0.0, 0.34, 0.06, 2.9, 0.46).box("wood_honey", -0.80, 2.42, 0.36, 0.80, 2.50, 0.44).box("wood_honey", -0.74, 1.08, 0.36, 0.74, 1.15, 0.44);
            for (int i = 0; i < 5; i++) {
                // (each strip of it leans to where the next one begins)
                double y0 = 1.15 + i * 0.254, z0 = 0.45 + full * Math.sin(i / 5.0 * Math.PI) * 2.0, z1 = 0.45 + full * Math.sin((i + 1) / 5.0 * Math.PI) * 2.0;
                k.push().move(0.0, y0, z0).turn('x', (float)Math.toDegrees(Math.atan2(z1 - z0, 0.254))).box(i % 2 == 0 ? "cloth_white" : "cloth_red", -0.68, -0.004, 0.0, 0.68, Math.hypot(z1 - z0, 0.254) + 0.004, 0.04).pop();
            }
            k.push().move(0.0, 2.9, 0.40).turn('y', MathHelper.sin(age * 0.09F) * 12.0F).box("cloth_red", -0.02, -0.26, -0.44, 0.02, 0.0, 0.0).pop();
            // her hold: a hatch before the mast
            k.box(dark, -0.36, 0.04, -0.98, 0.36, 0.30, -0.40).box("metal_steel", -0.37, 0.12, -0.74, 0.37, 0.20, -0.64).box("metal_brass", -0.08, 0.22, -0.41, 0.08, 0.32, -0.36);
        }

        @Override
        public Identifier getTexture(ShipEntity e) {
            return new Identifier("dreamrift", "textures/block/bed_wood_cherry.png");
        }
    }

    // ------------------------------------------------------------------ the one that ploughs
    static final class Plough extends EntityRenderer<PloughEntity> {
        Plough(EntityRendererFactory.Context ctx) {
            super(ctx);
            this.shadowRadius = 0.5F;
        }

        @Override
        public void render(PloughEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider to, int light) {
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-MathHelper.lerpAngleDegrees(delta, e.prevYaw, e.getYaw())));
            Kit k = new Kit(m, light);
            draw(k, MathHelper.lerp(delta, e.legsWas, e.legs), MathHelper.lerp(delta, e.keyWas, e.key), e.wound() > 0);
            k.draw(to);
            m.pop();
            super.render(e, yaw, delta, m, to, light);
        }

        static void draw(Kit k, float legs, float key, boolean goes) {
            String tin = "tin_lime", dark = "tin_green", pale = "tin_white";
            for (int i = 0; i < 4; i++) {
                int s = i % 2 == 0 ? -1 : 1, q = i < 2 ? -1 : 1;
                float up = MathHelper.sin(legs + (i == 0 || i == 3 ? 0.0F : 3.14F));
                k.push().move(s * 0.24, 0.34, q * 0.24).turn('x', up * 24.0F).box(tin, -0.09, -0.34, -0.10, 0.09, 0.06, 0.10).box(pale, -0.10, -0.34, 0.04, 0.10, -0.28, 0.14).pop();
            }
            k.box(tin, -0.32, 0.26, -0.44, 0.32, 0.70, 0.28).box(tin, -0.24, 0.24, -0.38, 0.24, 0.76, 0.22).box(dark, -0.33, 0.50, -0.30, 0.33, 0.56, -0.24).box(dark, -0.33, 0.50, -0.12, 0.33, 0.56, -0.06).box(dark, -0.33, 0.50, 0.06, 0.33, 0.56, 0.12);
            // the seam of the tin, and the key in his side
            k.box("metal_steel", -0.01, 0.25, -0.45, 0.01, 0.77, 0.29);
            k.push().move(0.33, 0.48, -0.10).turn('x', key).box("metal_brass", 0.0, -0.03, -0.03, 0.12, 0.03, 0.03).box("metal_brass", 0.10, -0.12, -0.14, 0.14, 0.12, -0.03).box("metal_brass", 0.10, -0.12, 0.03, 0.14, 0.12, 0.14).pop();
            k.push().move(0.0, 0.50, -0.42).turn('x', 24.0F).box(tin, -0.12, -0.10, -0.34, 0.12, 0.10, 0.0).box(tin, -0.06, -0.05, -0.56, 0.06, 0.05, -0.3).pop();
            k.push().move(0.0, 0.58, 0.28).turn('x', goes ? 10.0F + MathHelper.sin(legs * 2.0F) * 3.0F : -4.0F);
            k.push().turn('x', -20.0F).box(dark, -0.42, -0.16, -0.03, 0.42, 0.40, 0.03).box(dark, -0.32, -0.16, -0.029, 0.32, 0.48, 0.029).box("tin_yellow", -0.32, 0.12, 0.03, -0.18, 0.26, 0.04).box("tin_yellow", 0.18, 0.12, 0.03, 0.32, 0.26, 0.04).pop();
            k.box(tin, -0.21, -0.18, 0.0, 0.21, 0.18, 0.34).box(tin, -0.15, -0.18, 0.32, 0.15, 0.08, 0.48).box("tin_yellow", -0.09, -0.16, 0.46, 0.09, 0.04, 0.54);
            for (int s = -1; s <= 1; s += 2) {
                k.box("paint_black", s < 0 ? -0.22 : 0.205, 0.02, 0.16, s < 0 ? -0.205 : 0.22, 0.12, 0.25);
                k.push().move(s * 0.13, 0.16, 0.14).turn('x', 40.0F).box(pale, -0.035, 0.0, -0.035, 0.035, 0.34, 0.035).pop();
            }
            k.push().move(0.0, 0.08, 0.42).turn('x', 26.0F).box(pale, -0.035, 0.0, -0.035, 0.035, 0.16, 0.035).pop();
            // the share under his chin
            k.push().move(0.0, -0.22, 0.30).turn('x', 34.0F).box("metal_steel", -0.40, -0.26, -0.02, 0.40, 0.04, 0.03).pop();
            k.pop();
        }

        @Override
        public Identifier getTexture(PloughEntity e) {
            return new Identifier("dreamrift", "textures/block/bed_tin_lime.png");
        }
    }
}
