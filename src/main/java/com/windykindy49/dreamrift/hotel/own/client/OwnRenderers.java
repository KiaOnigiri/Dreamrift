package com.windykindy49.dreamrift.hotel.own.client;

import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.world.World;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.hotel.block.HotelDoorBlock;
import com.windykindy49.dreamrift.hotel.own.InnerDoor;
import com.windykindy49.dreamrift.hotel.own.OwnPlateEntity;
import com.windykindy49.dreamrift.hotel.own.OwnThings;

/** The plate on a door of somebody's own, whose number burns while somebody is behind it, and the door on the inside, which is made of whatever the one outside is made of. */
final class OwnRenderers {
    private static final Identifier PLATE = Dreamrift.id("textures/entity/own_plate.png"), DIGITS = Dreamrift.id("textures/entity/own_digits.png"), UNDER = Dreamrift.id("textures/entity/hotel_door_light.png");
    private static final float P = 1.0F / 16.0F;

    private OwnRenderers() {
    }

    static void register() {
        EntityRendererRegistry.register(OwnThings.PLATE_ENTITY, Plate::new);
        BlockEntityRendererFactories.register(OwnThings.INNER_DOOR, Inner::new);
    }

    private static void corner(VertexConsumer buf, MatrixStack.Entry m, float x, float y, float z, float u, float v, int light, float nz, float l) {
        buf.vertex(m.getPositionMatrix(), x, y, z).color(l, l, l, 1.0F).texture(u, v).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(m.getNormalMatrix(), 0.0F, 0.0F, nz).next();
    }

    /** An upright picture that looks towards greater z, x to the right of whoever looks at it. */
    private static void picture(VertexConsumer buf, MatrixStack.Entry m, float x0, float y0, float x1, float y1, float z, float u0, float v0, float u1, float v1, int light, float l) {
        corner(buf, m, x0, y0, z, u0, v1, light, 1.0F, l);
        corner(buf, m, x1, y0, z, u1, v1, light, 1.0F, l);
        corner(buf, m, x1, y1, z, u1, v0, light, 1.0F, l);
        corner(buf, m, x0, y1, z, u0, v0, light, 1.0F, l);
    }

    /** How far the leaf of a door has swung: those of the hotel swing, those of the game are open or shut. */
    private static float swung(World world, BlockPos door, BlockState st, float delta) {
        return world.getBlockEntity(door) instanceof HotelDoorBlock.Entity d ? MathHelper.lerp(delta, d.swungBefore, d.swung) : st.get(DoorBlock.OPEN) ? 1.0F : 0.0F;
    }

    /** From the corner of a door's lower block into its leaf, as that of a shut door set down looking east; the leaf is as far open as it is. */
    private static void leaf(MatrixStack m, BlockState st, float swung, float shake) {
        boolean left = st.get(DoorBlock.HINGE) == DoorHinge.LEFT;
        m.translate(0.5F, 0.0F, 0.5F);
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(270.0F - st.get(DoorBlock.FACING).asRotation()));
        m.translate(-0.5F, 0.0F, -0.5F);
        float hx = 1.5F * P, hz = left ? 1.5F * P : 14.5F * P;
        m.translate(hx, 0.0F, hz);
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((left ? 90.0F : -90.0F) * swung + (left ? 1.0F : -1.0F) * shake));
        m.translate(-hx, 0.0F, -hz);
    }

    static final class Plate extends EntityRenderer<OwnPlateEntity> {
        Plate(EntityRendererFactory.Context context) {
            super(context);
        }

        @Override
        public Identifier getTexture(OwnPlateEntity e) {
            return PLATE;
        }

        @Override
        public boolean shouldRender(OwnPlateEntity e, Frustum frustum, double x, double y, double z) {
            return e.squaredDistanceTo(x, y, z) < 96.0 * 96.0 && frustum.isVisible(new net.minecraft.util.math.Box(e.door()).stretch(0.0, 1.0, 0.0).expand(1.5));
        }

        @Override
        public void render(OwnPlateEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider consumers, int light) {
            World world = e.getWorld();
            BlockPos door = e.door();
            BlockState st = world.getBlockState(door);
            if (!(st.getBlock() instanceof DoorBlock)) {
                return;
            }
            Direction front = st.get(DoorBlock.FACING);
            float swung = swung(world, door, st, delta), glow = MathHelper.lerp(delta, e.glowBefore, e.glow), t = e.age + delta;
            glow *= 0.93F + 0.05F * MathHelper.sin(t * 0.09F) + 0.02F * MathHelper.sin(t * 0.37F);
            m.push();
            m.translate(door.getX() - MathHelper.lerp(delta, e.lastRenderX, e.getX()), door.getY() - MathHelper.lerp(delta, e.lastRenderY, e.getY()), door.getZ() - MathHelper.lerp(delta, e.lastRenderZ, e.getZ()));
            if (glow > 0.02F && swung < 0.5F) {
                for (Direction side : new Direction[]{front, front.getOpposite()}) {
                    under(world, door, side, side == front ? 13.0F * P : 0.0F, glow * (1.0F - swung * 2.0F), m, consumers);
                }
            }
            leaf(m, st, swung, 0.0F);
            boolean inner = e.side() == front;
            m.translate(inner ? 3.0F * P : 0.0F, 1.53F, 0.5F);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(inner ? 90.0F : -90.0F));
            if (!e.settled()) {
                // it hangs by one screw yet, and has not made up its mind which way is down
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(5.0F + 2.2F * MathHelper.sin(t * 0.07F)));
            }
            float v = e.settled() ? 0.0F : 0.25F;
            // (polished brass is never quite dark; and it hangs in the light of the room when the door is open)
            int lit = Math.max(light & 0xFFFF, (swung > 0.5F && Beyond.open(world, door) ? 13 : 9) << 4) | light & 0xFFFF0000;
            VertexConsumer buf = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(PLATE));
            // the plate stands off the wood by its own thickness: a dark rim, and the face before it
            picture(buf, m.peek(), -5.0F * P, -3.0F * P, 5.0F * P, 3.0F * P, 0.006F, 0.0F, v, 10.0F / 32.0F, v + 6.0F / 32.0F, lit, 0.42F);
            picture(buf, m.peek(), -5.0F * P, -3.0F * P, 5.0F * P, 3.0F * P, 0.022F, 0.0F, v, 10.0F / 32.0F, v + 6.0F / 32.0F, lit, 1.0F);
            digits(e.number(), m, consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(DIGITS)), 0.025F, 0, lit, 1.0F);
            if (glow > 0.02F) {
                digits(e.number(), m, consumers.getBuffer(RenderLayer.getEyes(DIGITS)), 0.029F, 1, 15728880, Math.min(1.0F, glow));
            }
            m.pop();
        }

        /** The number, engraved or burning: each digit five by nine of half the size of a block's own pixels, or less if there are many. */
        private static void digits(String number, MatrixStack m, VertexConsumer buf, float z, int row, int light, float l) {
            int n = number.length();
            if (n == 0) {
                return;
            }
            float px = Math.min(P / 2.0F, 8.2F * P / (n * 6 - 1)), x = -(n * 6 - 1) * px / 2.0F;
            for (int i = 0; i < n; i++) {
                int d = number.charAt(i) - '0';
                if (d >= 0 && d <= 9) {
                    float x0 = x + i * 6 * px;
                    // (what burns has a little light round it: its picture is a pixel wider on every side)
                    float a = row == 1 ? px : 0.0F;
                    picture(buf, m.peek(), x0 - a, -4.5F * px - a, x0 + 5 * px + a, 4.5F * px + a, z, (d * 8 + 1 - (row == 1 ? 1 : 0)) / 128.0F, (row * 12 + 1 - (row == 1 ? 1 : 0)) / 32.0F, (d * 8 + 6 + (row == 1 ? 1 : 0)) / 128.0F,
                        (row * 12 + 10 + (row == 1 ? 1 : 0)) / 32.0F, light, l);
                }
            }
        }

        /** Light from under the shut door: the bright line itself, and what it throws on the floor. {@code in} is how far behind the edge of the block the leaf stands on this side. */
        private static void under(World world, BlockPos door, Direction out, float in, float l, MatrixStack m, VertexConsumerProvider consumers) {
            BlockPos before = door.offset(out);
            double floor = world.getBlockState(before).getCollisionShape(world, before).getMax(Direction.Axis.Y);
            float y = floor > 0.0 && floor < 0.2 ? (float)floor + 0.012F : 0.012F;
            // (what it throws on the ground is drawn with the ground itself, see Spill; a shader pack draws all of that its own way, and has a picture of it instead)
            boolean falls = OwnClient.foreign() && (floor > 0.0 && floor < 0.2 || world.getBlockState(before.down()).isSideSolidFullSquare(world, before.down(), Direction.UP));
            m.push();
            m.translate(0.5F, 0.0F, 0.5F);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-out.asRotation()));
            m.translate(-0.5F, 0.0F, 0.5F - in);
            // (now z runs away from the door, and x from left to right for whoever looks at it)
            VertexConsumer buf = consumers.getBuffer(RenderLayer.getEyes(UNDER));
            MatrixStack.Entry p = m.peek();
            int full = 15728880;
            if (falls) {
                float far = 1.25F + in;
                floor(buf, p, 0.0F, y, 0.0F, 0.0F, 1.0F / 16.0F, full, l);
                floor(buf, p, -0.35F, y, far, 0.0F, 0.5F, full, l);
                floor(buf, p, 1.35F, y, far, 1.0F, 0.5F, full, l);
                floor(buf, p, 1.0F, y, 0.0F, 1.0F, 1.0F / 16.0F, full, l);
            }
            picture(buf, p, 0.0F, 0.0F, 1.0F, 1.1F * P, 0.006F, 0.0F, 0.0F, 1.0F, 1.0F / 16.0F, full, l);
            m.pop();
        }

        private static void floor(VertexConsumer buf, MatrixStack.Entry p, float x, float y, float z, float u, float v, int light, float l) {
            buf.vertex(p.getPositionMatrix(), x, y, z).color(l, l, l, 1.0F).texture(u, v).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(p.getNormalMatrix(), 0.0F, 1.0F, 0.0F).next();
        }
    }

    static final class Inner implements BlockEntityRenderer<InnerDoor.Leaf> {
        Inner(BlockEntityRendererFactory.Context context) {
        }

        @Override
        public int getRenderDistance() {
            return 96;
        }

        @Override
        public void render(InnerDoor.Leaf e, float delta, MatrixStack m, VertexConsumerProvider consumers, int light, int overlay) {
            BlockState st = e.getCachedState();
            if (!(st.getBlock() instanceof InnerDoor)) {
                return;
            }
            float shake = e.shaking > 0 ? MathHelper.sin((e.shaking - delta) * 2.6F) * (e.shaking - delta) / 12.0F * 0.9F : 0.0F;
            m.push();
            leaf(m, st, MathHelper.lerp(delta, e.swungBefore, e.swung), Math.max(shake, -0.3F));
            MinecraftClient client = MinecraftClient.getInstance();
            BlockState shut = e.look().with(DoorBlock.FACING, Direction.EAST).with(DoorBlock.HINGE, st.get(DoorBlock.HINGE)).with(DoorBlock.OPEN, false).with(DoorBlock.POWERED, false);
            VertexConsumer buf = consumers.getBuffer(RenderLayer.getEntityCutout(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE));
            for (DoubleBlockHalf half : DoubleBlockHalf.values()) {
                BlockState s = shut.with(DoorBlock.HALF, half);
                m.push();
                m.translate(0.0F, half == DoubleBlockHalf.UPPER ? 1.0F : 0.0F, 0.0F);
                client.getBlockRenderManager().getModelRenderer().render(m.peek(), buf, s, client.getBlockRenderManager().getModel(s), 1.0F, 1.0F, 1.0F, light, overlay);
                m.pop();
            }
            m.pop();
        }
    }
}
