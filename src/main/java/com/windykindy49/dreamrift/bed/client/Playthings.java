package com.windykindy49.dreamrift.bed.client;

import com.windykindy49.dreamrift.bed.block.BedBlocks;
import com.windykindy49.dreamrift.bed.entity.BundleEntity;
import com.windykindy49.dreamrift.bed.entity.CarEntity;
import com.windykindy49.dreamrift.bed.entity.FoundEntity;
import com.windykindy49.dreamrift.bed.entity.PlaneEntity;
import com.windykindy49.dreamrift.bed.entity.ShotEntity;
import com.windykindy49.dreamrift.bed.entity.TopEntity;
import com.windykindy49.dreamrift.bed.entity.TrainEntity;
import com.windykindy49.dreamrift.bed.entity.YoyoEntity;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.room.Track;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

/** How toys are drawn, and what lies about in the room: as large as such things are to one the size of a thumb. */
final class Playthings {
    private Playthings() {
    }

    // ------------------------------------------------------------------ what lies about
    static final class Found extends EntityRenderer<FoundEntity> {
        private final ItemRenderer items;
        private final Map<Item, Look.Form> whole = new HashMap<>();

        Found(EntityRendererFactory.Context ctx) {
            super(ctx);
            this.items = ctx.getItemRenderer();
            this.shadowRadius = 0.3F;
            this.whole.put(BedItems.BROKEN_CAR, new Look.Form(ctx.getPart(Look.layer("car"))));
            this.whole.put(BedItems.BROKEN_BEAR, new Look.Form(ctx.getPart(Look.layer("bear"))));
            this.whole.put(BedItems.BROKEN_SOLDIER, new Look.Form(ctx.getPart(Look.layer("tin"))));
            this.whole.put(BedItems.SOLDIER, this.whole.get(BedItems.BROKEN_SOLDIER));
        }

        /** How large a thing is that has only a flat picture: so many blocks across. */
        private static float large(Item i) {
            return i == BedItems.BEAD ? 0.55F : i == BedItems.BUTTON || i == BedItems.COG || i == BedItems.MARBLE ? 0.85F : i == BedItems.KEY || i == BedItems.SPOOL || i == BedItems.MATCHBOX ? 1.5F
                : i == BedItems.SOCK || i == BedItems.BLANKET || i == BedItems.ALBUM || i == BedItems.PAPER || i == BedItems.DRAWING ? 1.7F : i == BedItems.BROKEN_SLINGSHOT || i == BedItems.BROKEN_PISTOL
                || i == BedItems.TORCH ? 1.9F : i == BedItems.BROKEN_YOYO || i == BedItems.BROKEN_TOP || i == BedItems.COTTON ? 1.25F : 1.05F;
        }

        @Override
        public void render(FoundEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider to, int light) {
            ItemStack stack = e.stack();
            if (stack.isEmpty()) {
                return;
            }
            float age = e.age + delta;
            // what nobody has found yet catches the light now and then
            float wink = e.lost() ? Math.max(0.0F, MathHelper.sin(age * 0.075F + e.getId() * 1.7F) - 0.72F) / 0.28F : 0.0F;
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-e.getYaw()));
            Look.Form form = this.whole.get(stack.getItem());
            if (form != null) {
                this.lies(form, stack.getItem(), m, to, light);
            } else if (stack.getItem() instanceof BlockItem b && b.getBlock() != net.minecraft.block.Blocks.AIR && MinecraftClient.getInstance().getItemRenderer().getModel(stack, e.getWorld(), null, 0).hasDepth()) {
                m.translate(0.0F, 0.5F, 0.0F);
                this.items.renderItem(stack, ModelTransformationMode.NONE, light, OverlayTexture.DEFAULT_UV, m, to, e.getWorld(), e.getId());
            } else {
                float s = large(stack.getItem());
                int n = Math.min(3, 1 + stack.getCount() / 4);
                for (int i = 0; i < n; i++) {
                    m.push();
                    m.translate((i * 0.37F % 0.5F) * (i == 0 ? 0 : 1), 0.035F + i * 0.065F, (i * 0.61F % 0.4F) * (i == 0 ? 0 : -1));
                    m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-90.0F + i * 5.0F));
                    m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(i * 70.0F));
                    m.scale(s, s, 1.35F);
                    this.items.renderItem(stack, ModelTransformationMode.NONE, light, OverlayTexture.DEFAULT_UV, m, to, e.getWorld(), e.getId());
                    m.pop();
                }
            }
            m.pop();
            if (wink > 0.0F) {
                Glints.star(m, to, this.dispatcher.getRotation(), 0.0F, 0.32F + large(stack.getItem()) * 0.12F, 0.0F, 0.42F * wink, 0xFFFFF2C8, age * 2.0F);
            }
            super.render(e, yaw, delta, m, to, light);
        }

        /** A toy that has its own form lies as it fell, with what it has lost gone from it. */
        private void lies(Look.Form f, Item what, MatrixStack m, VertexConsumerProvider to, int light) {
            f.rest();
            if (what == BedItems.BROKEN_CAR) {
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(7.0F));
                Look.stand(m);
                f.part("key").visible = false;
                f.part("body/pane").visible = false;
                ModelPart wheel = f.part("wheel");
                wheel.visible = false;
                f.draw(m, to, Look.skin("car"), light, OverlayTexture.DEFAULT_UV);
                wheels(f, m, to, Look.skin("car"), light, new float[][]{{12.5F, 19.0F, -16.0F}, {-12.5F, 19.0F, -16.0F}, {12.5F, 19.0F, 15.0F}}, "wheel", 0.0F, 0.0F);
            } else if (what == BedItems.BROKEN_BEAR) {
                // on its back, over a little on the side where it has no arm any more, with its feet in the air
                m.scale(1.32F, 1.32F, 1.32F);
                m.translate(0.0F, 0.53F, 0.9F);
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
                m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(12.0F));
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(14.0F));
                Look.stand(m);
                f.part("body/arm_l").visible = false;
                f.draw(m, to, Look.skin("bear"), light, OverlayTexture.DEFAULT_UV);
            } else {
                boolean whole = what == BedItems.SOLDIER;
                m.translate(0.0F, 0.3F, 0.9F);
                m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-86.0F));
                Look.stand(m);
                f.part("body/spring").visible = !whole;
                f.part("body/key").visible = whole;
                f.part("body/arm_r").visible = whole;
                f.part("body/arm_l").pitch = -0.5F;
                // (at his shoulder, or its barrel would stand in the floor)
                f.part("body/arm_r/rifle").pitch = -1.5F;
                f.draw(m, to, Look.skin(whole ? "tin_0" : "tin_1"), light, OverlayTexture.DEFAULT_UV);
            }
        }

        @Override
        public Identifier getTexture(FoundEntity e) {
            return Look.skin("dust");
        }
    }

    /** Wheels are one part of a form, set where they belong as many times as there are. */
    static void wheels(Look.Form f, MatrixStack m, VertexConsumerProvider to, Identifier skin, int light, float[][] at, String part, float turned, float steer) {
        VertexConsumer v = to.getBuffer(RenderLayer.getEntityCutoutNoCull(skin));
        ModelPart w = f.part(part);
        for (int i = 0; i < at.length; i++) {
            w.resetTransform();
            w.visible = true;
            w.setPivot(at[i][0], at[i][1], at[i][2]);
            w.pitch = turned * 0.017453292F;
            w.yaw = i < 2 ? steer * 0.017453292F : 0.0F;
            w.render(m, v, light, OverlayTexture.DEFAULT_UV);
        }
        w.visible = false;
    }

    static final class Bundle extends EntityRenderer<BundleEntity> {
        private final Look.Form bundle, parcel;

        Bundle(EntityRendererFactory.Context ctx) {
            super(ctx);
            this.bundle = new Look.Form(ctx.getPart(Look.layer("bundle")));
            this.parcel = new Look.Form(ctx.getPart(Look.layer("parcel")));
            this.shadowRadius = 0.4F;
        }

        @Override
        public void render(BundleEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider to, int light) {
            float age = e.age + delta;
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - e.getYaw()));
            float s = e.parcel() ? 0.85F : 1.15F;
            m.scale(s, s, s);
            Look.stand(m);
            Look.Form f = e.parcel() ? this.parcel : this.bundle;
            f.rest().draw(m, to, Look.skin(e.parcel() ? "parcel" : "bundle"), light, OverlayTexture.DEFAULT_UV);
            m.pop();
            float wink = Math.max(0.0F, MathHelper.sin(age * 0.09F) - 0.6F) / 0.4F;
            if (wink > 0.0F) {
                Glints.star(m, to, this.dispatcher.getRotation(), 0.12F, 0.75F * s, 0.0F, 0.34F * wink, 0xFFFFE9A8, age * 2.0F);
            }
            super.render(e, yaw, delta, m, to, light);
        }

        @Override
        public Identifier getTexture(BundleEntity e) {
            return Look.skin("bundle");
        }
    }

    // ------------------------------------------------------------------ what flies
    static final class Yoyo extends EntityRenderer<YoyoEntity> {
        private final Look.Form form;

        Yoyo(EntityRendererFactory.Context ctx) {
            super(ctx);
            this.form = new Look.Form(ctx.getPart(Look.layer("yoyo")));
        }

        @Override
        public void render(YoyoEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider to, int light) {
            LivingEntity owner = e.owner();
            Vec3d at = e.getLerpedPos(delta);
            float age = e.age + delta;
            m.push();
            Vec3d v = e.getVelocity();
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)(MathHelper.atan2(v.x, v.z) * 57.2957763671875) + 90.0F));
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(age * 46.0F));
            m.scale(0.95F, 0.95F, 0.95F);
            this.form.rest().draw(m, to, Look.skin("yoyo"), light, OverlayTexture.DEFAULT_UV);
            m.pop();
            if (owner != null) {
                Vec3d hand = hand(owner, delta, this.dispatcher).subtract(at);
                VertexConsumer line = to.getBuffer(RenderLayer.getLineStrip());
                MatrixStack.Entry p = m.peek();
                for (int i = 0; i <= 12; i++) {
                    float t = i / 12.0F, sag = -0.22F * 4.0F * t * (1.0F - t);
                    line.vertex(p.getPositionMatrix(), (float)hand.x * t, (float)hand.y * t + sag, (float)hand.z * t).color(240, 232, 214, 255).normal(p.getNormalMatrix(), (float)hand.x, (float)hand.y, (float)hand.z).next();
                }
            }
            super.render(e, yaw, delta, m, to, light);
        }

        /** Where the hand of this one is: before one's own eyes, or at the side of another. */
        static Vec3d hand(LivingEntity who, float delta, net.minecraft.client.render.entity.EntityRenderDispatcher seen) {
            MinecraftClient client = MinecraftClient.getInstance();
            int side = who.getMainArm() == Arm.RIGHT ? 1 : -1;
            if (who == client.player && client.options.getPerspective().isFirstPerson()) {
                Vec3d v = seen.camera.getProjection().getPosition(side * 0.55F, -0.62F).multiply(0.9);
                return new Vec3d(MathHelper.lerp(delta, who.prevX, who.getX()) + v.x, MathHelper.lerp(delta, who.prevY, who.getY()) + v.y + who.getStandingEyeHeight(), MathHelper.lerp(delta, who.prevZ, who.getZ()) + v.z);
            }
            float body = MathHelper.lerp(delta, who.prevBodyYaw, who.bodyYaw) * 0.017453292F;
            double s = MathHelper.sin(body), c = MathHelper.cos(body);
            Vec3d at = who.getLerpedPos(delta);
            return new Vec3d(at.x - c * side * 0.35 - s * 0.6, at.y + who.getStandingEyeHeight() - 0.65, at.z - s * side * 0.35 + c * 0.6);
        }

        @Override
        public Identifier getTexture(YoyoEntity e) {
            return Look.skin("yoyo");
        }
    }

    static final class Shot extends EntityRenderer<ShotEntity> {
        private final ItemRenderer items;
        private final ItemStack bead = new ItemStack(BedItems.BEAD), marble = new ItemStack(BedItems.MARBLE);

        Shot(EntityRendererFactory.Context ctx) {
            super(ctx);
            this.items = ctx.getItemRenderer();
        }

        @Override
        public void render(ShotEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider to, int light) {
            if (e.age < 2 && this.dispatcher.camera.getFocusedEntity().squaredDistanceTo(e) < 6.0) {
                return;
            }
            m.push();
            if (e.kind() == ShotEntity.BEAD || e.kind() == ShotEntity.MARBLE) {
                m.multiply(this.dispatcher.getRotation());
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
                float s = e.kind() == ShotEntity.BEAD ? 0.42F : 0.52F;
                m.scale(s, s, s);
                this.items.renderItem(e.kind() == ShotEntity.BEAD ? this.bead : this.marble, ModelTransformationMode.NONE, light, OverlayTexture.DEFAULT_UV, m, to, e.getWorld(), e.getId());
            } else if (e.kind() == ShotEntity.WATER) {
                Vec3d v = e.getVelocity().normalize();
                VertexConsumer c = to.getBuffer(RenderLayer.getEntityTranslucent(new Identifier("textures/block/water_still.png")));
                for (int i = 0; i < 4; i++) {
                    float r = 0.10F - i * 0.018F;
                    m.push();
                    m.translate(-v.x * i * 0.22, -v.y * i * 0.22, -v.z * i * 0.22);
                    Look.box(c, m.peek(), -r, -r, -r, r, r, r, 0.5F, 0xD85A9CF0, light);
                    m.pop();
                }
            } else {
                VertexConsumer c = to.getBuffer(RenderLayer.getEntitySolid(new Identifier("dreamrift", "textures/block/bed_dark.png")));
                Look.box(c, m.peek(), -0.07F, -0.07F, -0.07F, 0.07F, 0.07F, 0.07F, 0.5F, 0xFFFFFFFF, light);
            }
            m.pop();
            super.render(e, yaw, delta, m, to, light);
        }

        @Override
        public Identifier getTexture(ShotEntity e) {
            return Look.skin("yoyo");
        }
    }

    static final class Spinner extends EntityRenderer<TopEntity> {
        private final Look.Form form;

        Spinner(EntityRendererFactory.Context ctx) {
            super(ctx);
            this.form = new Look.Form(ctx.getPart(Look.layer("top")));
            this.shadowRadius = 0.35F;
        }

        @Override
        public void render(TopEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider to, int light) {
            float turn = MathHelper.lerp(delta, e.turnWas, e.turn), age = e.age + delta, left = e.left() / (float)Math.max(1, TopEntity.SPINS);
            m.push();
            // upright while it is quick; then it staggers in wider and wider rounds, and lies down
            float lean = e.left() <= 0 ? 74.0F : 4.0F + 26.0F * (float)Math.pow(1.0F - left, 3.0);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(e.left() <= 0 ? e.getId() * 37.0F : age * (6.0F + 10.0F * (1.0F - left))));
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(lean));
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(turn));
            Look.stand(m);
            this.form.rest().draw(m, to, Look.skin("top"), light, OverlayTexture.DEFAULT_UV);
            m.pop();
            super.render(e, yaw, delta, m, to, light);
        }

        @Override
        public Identifier getTexture(TopEntity e) {
            return Look.skin("top");
        }
    }

    // ------------------------------------------------------------------ what one rides
    static final class Car extends EntityRenderer<CarEntity> {
        private static final float[][] WHEELS = {{12.5F, 19.0F, -16.0F}, {-12.5F, 19.0F, -16.0F}, {12.5F, 19.0F, 15.0F}, {-12.5F, 19.0F, 15.0F}};
        private final Look.Form form;

        Car(EntityRendererFactory.Context ctx) {
            super(ctx);
            this.form = new Look.Form(ctx.getPart(Look.layer("car")));
            this.shadowRadius = 1.1F;
        }

        @Override
        public void render(CarEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider to, int light) {
            float age = e.age + delta, turned = MathHelper.lerp(delta, e.wheelsWas, e.wheels), key = MathHelper.lerp(delta, e.keyWas, e.key);
            float steer = MathHelper.clamp(-e.lean * 3.0F, -26.0F, 26.0F);
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - yaw));
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(e.lean * 0.5F));
            boolean goes = Math.abs(e.wheels - e.wheelsWas) > 2.0F;
            if (goes) {
                m.translate(0.0F, 0.012F * MathHelper.sin(age * 2.3F), 0.0F);
            }
            Look.stand(m);
            Look.Form f = this.form.rest();
            f.part("wheel").visible = false;
            f.part("body/steer").roll = steer * 0.05F;
            // the key behind goes round as the spring gives out
            f.part("key").roll = key * 0.017453292F;
            f.draw(m, to, Look.skin("car"), light, OverlayTexture.DEFAULT_UV);
            wheels(f, m, to, Look.skin("car"), light, WHEELS, "wheel", -turned, -steer);
            m.pop();
            super.render(e, yaw, delta, m, to, light);
        }

        @Override
        public Identifier getTexture(CarEntity e) {
            return Look.skin("car");
        }
    }

    /** A dart of paper, folded: its own form, since no box is as thin as that. */
    static final class Plane extends EntityRenderer<PlaneEntity> {
        private static final Identifier PAPER = new Identifier("dreamrift", "textures/entity/bed/plane.png");

        Plane(EntityRendererFactory.Context ctx) {
            super(ctx);
            this.shadowRadius = 0.8F;
        }

        @Override
        public void render(PlaneEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider to, int light) {
            m.push();
            m.translate(0.0F, 0.28F, 0.0F);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw));
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(MathHelper.lerp(delta, e.prevPitch, e.getPitch())));
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(MathHelper.lerp(delta, e.rollWas, e.roll)));
            dart(m, to, light, 1.0F, MathHelper.sin((e.age + delta) * 0.6F) * 0.02F);
            m.pop();
            super.render(e, yaw, delta, m, to, light);
        }

        static void dart(MatrixStack m, VertexConsumerProvider to, int light, float s, float flap) {
            VertexConsumer c = to.getBuffer(RenderLayer.getEntityCutoutNoCull(PAPER));
            MatrixStack.Entry p = m.peek();
            float nose = 1.55F * s, tail = -1.35F * s, wide = 1.15F * s, keel = -0.42F * s, up = 0.10F * s + flap;
            for (int side = -1; side <= 1; side += 2) {
                // a wing: from the nose along the fold to the tail, out to the tip
                tri(c, p, new float[]{0.05F * side * s, 0, nose, 0.05F * side * s, 0, tail, wide * side, up, tail}, new float[]{0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F}, light, 0, 1, 0);
                // the keel below, two leaves of paper a hair apart
                tri(c, p, new float[]{0.05F * side * s, 0, nose, 0.05F * side * s, 0, tail, 0.01F * side * s, keel, tail}, new float[]{0.5F, 0.0F, 0.5F, 1.0F, 0.75F, 1.0F}, light, side, 0, 0);
            }
        }

        private static void tri(VertexConsumer c, MatrixStack.Entry p, float[] v, float[] uv, int light, float nx, float ny, float nz) {
            for (int i = 0; i < 4; i++) {
                int k = Math.min(i, 2);
                Look.corner(c, p.getPositionMatrix(), p.getNormalMatrix(), v[k * 3], v[k * 3 + 1], v[k * 3 + 2], uv[k * 2], uv[k * 2 + 1], 0xFFFFFFFF, light, OverlayTexture.DEFAULT_UV, nx, ny, nz);
            }
        }

        @Override
        public Identifier getTexture(PlaneEntity e) {
            return PAPER;
        }
    }

    static final class Train extends EntityRenderer<TrainEntity> {
        private static final float[][] BIG = {{13.0F, 16.0F, 18.0F}, {-13.0F, 16.0F, 18.0F}, {13.0F, 16.0F, -1.0F}, {-13.0F, 16.0F, -1.0F}}, SMALL = {{13.0F, 19.0F, -24.0F}, {-13.0F, 19.0F, -24.0F}},
            CARRIED = {{13.0F, 18.0F, -20.0F}, {-13.0F, 18.0F, -20.0F}, {13.0F, 18.0F, 20.0F}, {-13.0F, 18.0F, 20.0F}};
        private final Look.Form engine, wagon;

        Train(EntityRendererFactory.Context ctx) {
            super(ctx);
            this.engine = new Look.Form(ctx.getPart(Look.layer("engine")));
            this.wagon = new Look.Form(ctx.getPart(Look.layer("wagon")));
            this.shadowRadius = 1.3F;
        }

        @Override
        public void render(TrainEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider to, int light) {
            float turned = MathHelper.lerp(delta, e.wheelsWas, e.wheels), age = e.age + delta;
            boolean first = e.car() == 0;
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - MathHelper.lerpAngleDegrees(delta, e.prevYaw, e.getYaw())));
            double pace = Math.abs(e.pace());
            if (pace > 0.02) {
                m.translate(0.0F, 0.01F * MathHelper.sin(age * 1.9F + e.car()), 0.0F);
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(0.5F * MathHelper.sin(age * 0.8F + e.car() * 2.0F)));
            }
            m.translate(0.0F, (float)Track.HIGH + 0.02F, 0.0F);
            m.translate(0.0F, 0.0F, 0.0F);
            Look.stand(m);
            Look.Form f = (first ? this.engine : this.wagon).rest();
            Identifier skin = first ? Look.skin("engine") : Look.skin("wagon_" + (e.car() - 1) % 3);
            f.part("wheel").visible = false;
            if (first) {
                f.part("small").visible = false;
                ModelPart rod = f.part("rod");
                rod.visible = false;
                f.part("key").pitch = -turned * 0.004F;
                if (pace > 0.02) {
                    f.part("body/chimney").yScale = 1.0F + 0.05F * MathHelper.sin(age * 1.9F);
                }
                f.draw(m, to, skin, light, OverlayTexture.DEFAULT_UV);
                wheels(f, m, to, skin, light, BIG, "wheel", -turned, 0.0F);
                wheels(f, m, to, skin, light, SMALL, "small", -turned * 1.6F, 0.0F);
                VertexConsumer v = to.getBuffer(RenderLayer.getEntityCutoutNoCull(skin));
                float a = -turned * 0.017453292F;
                for (int side = -1; side <= 1; side += 2) {
                    // the rod that joins the great wheels goes round with them
                    rod.resetTransform();
                    rod.visible = true;
                    rod.setPivot(15.2F * side, 16.0F + MathHelper.sin(a) * 4.5F, 8.5F + MathHelper.cos(a) * 4.5F);
                    rod.render(m, v, light, OverlayTexture.DEFAULT_UV);
                }
            } else {
                f.draw(m, to, skin, light, OverlayTexture.DEFAULT_UV);
                wheels(f, m, to, skin, light, CARRIED, "wheel", -turned, 0.0F);
            }
            m.pop();
            super.render(e, yaw, delta, m, to, light);
        }

        @Override
        public Identifier getTexture(TrainEntity e) {
            return Look.skin("engine");
        }
    }

    /** For what has to know which hand of a player a thing is in. */
    static ItemStack held(PlayerEntity p, Item what) {
        for (Hand h : Hand.values()) {
            if (p.getStackInHand(h).isOf(what)) {
                return p.getStackInHand(h);
            }
        }
        return ItemStack.EMPTY;
    }

    static boolean ofRoom(Block b) {
        return BedBlocks.CUTOUT.contains(b);
    }
}
