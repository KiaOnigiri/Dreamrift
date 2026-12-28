package com.windykindy49.dreamrift.hotel.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.client.ClientDream;
import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelBlocks;
import com.windykindy49.dreamrift.hotel.block.Fittings;
import com.windykindy49.dreamrift.hotel.block.Furniture;
import com.windykindy49.dreamrift.hotel.block.HotelDoorBlock;
import com.windykindy49.dreamrift.hotel.room.DollhouseRoom;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.client.model.loading.v1.FabricBakedModelManager;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** What of the hotel's blocks moves or is made up as one goes: the leaves of doors and their numbers, the light under them, keys on their hooks, hands of clocks, the doll's house. */
public final class HotelBlockRenderers {
    private static final Identifier DIGITS = Dreamrift.id("textures/gui/hotel_digits.png"), PLATE = Dreamrift.id("textures/entity/hotel_door_plate.png"), UNDER = Dreamrift.id("textures/entity/hotel_door_light.png"), EYE = Dreamrift.id("textures/entity/hotel_door_eye.png"), BEYOND = Dreamrift.id("textures/entity/hotel_beyond.png");
    /** The hands of the clock on the wall, and shorter ones for the dial of the clock as tall as a man: of the hours, the minutes, the seconds. And the hand of the dial over the lift. */
    private static final Identifier[] HANDS = {Dreamrift.id("block/hotel_hand_hour"), Dreamrift.id("block/hotel_hand_minute"), Dreamrift.id("block/hotel_hand_second")},
        SMALL_HANDS = {Dreamrift.id("block/hotel_hand_hour_small"), Dreamrift.id("block/hotel_hand_minute_small"), Dreamrift.id("block/hotel_hand_second_small")};
    private static final Identifier LIFT = Dreamrift.id("block/hotel_hand_lift");
    private static final float P = 1.0F / 16.0F;

    private HotelBlockRenderers() {
    }

    static void register() {
        ModelLoadingPlugin.register(context -> {
            context.addModels(HANDS);
            context.addModels(SMALL_HANDS);
            context.addModels(LIFT, Late.PENDULUM, HotelWorn.OPEN, HotelWorn.ROLLED);
        });
        Assembled.register();
    }

    /** Turns what is drawn next, as a model that looks north is turned by its block state. */
    static void face(MatrixStack m, Direction to) {
        m.translate(0.5F, 0.0F, 0.5F);
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - to.asRotation()));
        m.translate(-0.5F, 0.0F, -0.5F);
    }

    static void part(BlockState state, Identifier id, MatrixStack matrices, VertexConsumerProvider consumers, int light, int overlay) {
        MinecraftClient client = MinecraftClient.getInstance();
        BakedModel model = ((FabricBakedModelManager)client.getBakedModelManager()).getModel(id);
        if (model != null) {
            client.getBlockRenderManager().getModelRenderer().render(matrices.peek(), consumers.getBuffer(RenderLayers.getEntityBlockLayer(state, false)), state, model, 1.0F, 1.0F, 1.0F, light, overlay);
        }
    }

    /** One corner of a flat picture. */
    static void corner(VertexConsumer buf, MatrixStack.Entry m, float x, float y, float z, float u, float v, int light, int overlay, float nx, float ny, float nz, float r, float g, float b, float a) {
        buf.vertex(m.getPositionMatrix(), x, y, z).color(r, g, b, a).texture(u, v).overlay(overlay).light(light).normal(m.getNormalMatrix(), nx, ny, nz).next();
    }

    /** An upright picture that looks north, from one corner to the other; seen from the north x runs to the left. */
    static void upright(VertexConsumer buf, MatrixStack.Entry m, float x0, float y0, float x1, float y1, float z, float u0, float v0, float u1, float v1, int light, int overlay) {
        corner(buf, m, x1, y0, z, u0, v1, light, overlay, 0.0F, 0.0F, -1.0F, 1.0F, 1.0F, 1.0F, 1.0F);
        corner(buf, m, x0, y0, z, u1, v1, light, overlay, 0.0F, 0.0F, -1.0F, 1.0F, 1.0F, 1.0F, 1.0F);
        corner(buf, m, x0, y1, z, u1, v0, light, overlay, 0.0F, 0.0F, -1.0F, 1.0F, 1.0F, 1.0F, 1.0F);
        corner(buf, m, x1, y1, z, u0, v0, light, overlay, 0.0F, 0.0F, -1.0F, 1.0F, 1.0F, 1.0F, 1.0F);
    }

    /** Polished brass is never quite dark: a number has to be read by the light there is. */
    static int polished(int light) {
        return Math.max(light & 0xFFFF, 11 << 4) | light & 0xFFFF0000;
    }

    /** A number cut into brass about a point of an upright face that looks north; each of its pixels is half of one of a block's, or less if there are many. */
    static void number(String number, float x, float y, float z, float most, MatrixStack m, VertexConsumerProvider consumers, int light, int overlay) {
        if (number.isEmpty()) {
            return;
        }
        VertexConsumer buf = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(DIGITS));
        int n = number.length();
        float px = Math.min(P / 2.0F, most / (n * 6 - 1)), wide = (n * 6 - 1) * px;
        for (int i = 0; i < n; i++) {
            int d = number.charAt(i) - '0';
            if (d < 0 || d > 9) {
                continue;
            }
            // the first digit is on the left of whoever looks, which is towards greater x
            float x1 = x + wide / 2.0F - i * 6 * px, x0 = x1 - 5 * px;
            upright(buf, m.peek(), x0, y - 4.5F * px, x1, y + 4.5F * px, z, (d * 8 + 1) / 128.0F, 10.0F / 32.0F, (d * 8 + 6) / 128.0F, 19.0F / 32.0F, light, overlay);
        }
    }

    /** The brass plate of a door and the number on it, on an upright face that looks north. */
    static void plate(String number, MatrixStack m, VertexConsumerProvider consumers, int light, int overlay) {
        VertexConsumer buf = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(PLATE));
        int lit = polished(light);
        upright(buf, m.peek(), 4.0F * P, 22.0F * P, 12.0F * P, 27.0F * P, -0.012F, 0.0F, 0.0F, 8.0F / 16.0F, 5.0F / 16.0F, lit, overlay);
        number(number, 0.5F, 24.4F * P, -0.022F, 6.6F * P, m, consumers, lit, overlay);
    }

    // ------------------------------------------------------------------------------------------------ doors

    public static final class Doors implements BlockEntityRenderer<HotelDoorBlock.Entity> {
        public Doors(BlockEntityRendererFactory.Context context) {
        }

        @Override
        public boolean rendersOutsideBoundingBox(HotelDoorBlock.Entity e) {
            return e.glow;
        }

        @Override
        public int getRenderDistance() {
            return 128;
        }

        @Override
        public void render(HotelDoorBlock.Entity e, float delta, MatrixStack m, VertexConsumerProvider consumers, int light, int overlay) {
            World world = e.getWorld();
            BlockState st = e.getCachedState();
            if (world == null || !(st.getBlock() instanceof HotelDoorBlock)) {
                return;
            }
            leaf(e, delta, m, consumers, light, overlay);
            float swung = MathHelper.lerp(delta, e.swungBefore, e.swung);
            if (e instanceof com.windykindy49.dreamrift.hotel.block.ThroughDoor.Leaf l && l.linked && swung > 0.01F) {
                beyond(e, st, m, consumers);
            }
            if (e.glow && swung < 0.98F) {
                under(e, st, 1.0F - swung, m, consumers);
            }
        }

        /** The leaf itself with all that is on it. */
        static void leaf(HotelDoorBlock.Entity e, float delta, MatrixStack m, VertexConsumerProvider consumers, int light, int overlay) {
            BlockState st = e.getCachedState();
            boolean left = st.get(DoorBlock.HINGE) == DoorHinge.LEFT;
            float swung = MathHelper.lerp(delta, e.swungBefore, e.swung);
            float shake = e.shaking > 0 ? MathHelper.sin((e.shaking - delta) * 2.6F) * (e.shaking - delta) / 12.0F * (0.6F + e.strength * 0.35F) : 0.0F;
            m.push();
            // as a closed door that is set down looking east
            m.translate(0.5F, 0.0F, 0.5F);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(270.0F - st.get(DoorBlock.FACING).asRotation()));
            m.translate(-0.5F, 0.0F, -0.5F);
            float hx = 1.5F * P, hz = left ? 1.5F * P : 14.5F * P;
            m.translate(hx, 0.0F, hz);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((left ? 90.0F : -90.0F) * swung + (left ? 1.0F : -1.0F) * Math.max(shake, -0.4F)));
            m.translate(-hx, 0.0F, -hz);
            MinecraftClient client = MinecraftClient.getInstance();
            BlockState closed = st.with(DoorBlock.FACING, Direction.EAST).with(DoorBlock.OPEN, false).with(DoorBlock.POWERED, false);
            for (DoubleBlockHalf half : DoubleBlockHalf.values()) {
                BlockState s = closed.with(DoorBlock.HALF, half);
                m.push();
                m.translate(0.0F, half == DoubleBlockHalf.UPPER ? 1.0F : 0.0F, 0.0F);
                client.getBlockRenderManager().getModelRenderer().render(m.peek(), consumers.getBuffer(RenderLayer.getEntityCutout(net.minecraft.client.texture.SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE)), s,
                    client.getBlockRenderManager().getModel(s), 1.0F, 1.0F, 1.0F, light, overlay);
                m.pop();
            }
            if (!e.number.isEmpty()) {
                // the plate is on the side one comes from
                m.push();
                face(m, Direction.WEST);
                plate(e.number, m, consumers, light, overlay);
                m.pop();
            }
            if (e.fear > 0) {
                m.push();
                face(m, Direction.WEST);
                Late.warning(e, delta, m, consumers, light, overlay);
                m.pop();
            }
            if (e.eye > 0L && e.getWorld() != null) {
                spy(e, delta, m, consumers, light, overlay);
            }
            m.pop();
        }

        /** Somebody looks out: a ring of brass that has never been there, and in it an eye. It shuts, it looks aside, it is wide open for a moment before it goes. */
        private static void spy(HotelDoorBlock.Entity e, float delta, MatrixStack m, VertexConsumerProvider consumers, int light, int overlay) {
            float left = e.eye - e.getWorld().getTime() - delta, t = 120.0F - left;
            if (left <= 0.0F) {
                return;
            }
            float blink = t % 37.0F;
            int row = t < 3.0F || left < 3.0F || blink < 2.0F ? 0 : t < 6.0F || left < 5.0F || blink < 4.0F ? 1 : left < 16.0F ? 3 : 2, look = row < 2 ? 0 : (int)(t / 23.0F) % 3;
            m.push();
            face(m, Direction.WEST);
            VertexConsumer buf = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(EYE));
            upright(buf, m.peek(), 5.5F * P, 27.6F * P, 10.5F * P, 31.6F * P, -0.014F, look * 10.0F / 32.0F, row * 8.0F / 32.0F, (look + 1) * 10.0F / 32.0F, (row + 1) * 8.0F / 32.0F, polished(light), overlay);
            m.pop();
        }

        /**
         * What one sees through a door that leads to its fellow: not what is behind it, but doors behind doors, each smaller and darker than the one before, and a light at the end. Each is a picture
         * on the threshold, as large and as far aside as it would be seen from where the eye is.
         */
        private static void beyond(HotelDoorBlock.Entity e, BlockState st, MatrixStack m, VertexConsumerProvider consumers) {
            Direction f = st.get(DoorBlock.FACING);
            net.minecraft.util.math.Vec3d eye = MinecraftClient.getInstance().gameRenderer.getCamera().getPos().subtract(e.getPos().getX() + 0.5, e.getPos().getY(), e.getPos().getZ() + 0.5);
            // in front of the threshold: how far, and how far to the right and up
            double away = -(eye.x * f.getOffsetX() + eye.z * f.getOffsetZ());
            Direction out = away >= 0.0 ? f.getOpposite() : f, right = out.rotateYCounterclockwise();
            float far = Math.max(0.05F, (float)Math.abs(away)), ex = (float)(eye.x * right.getOffsetX() + eye.z * right.getOffsetZ()), ey = (float)eye.y;
            VertexConsumer buf = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(BEYOND));
            float t = Math.floorMod(e.getWorld().getTime(), 72000L);
            for (int i = 9; i >= 0; i--) {
                // (the last of them is the dark at the end, with a light in it)
                float deep = 0.02F + i * 1.35F, k = far / (far + deep), cx = ex * (1.0F - k), cy = ey * (1.0F - k), dark = i == 9 ? 1.0F : (float)Math.pow(0.80, i);
                float sway = i == 0 ? 0.0F : MathHelper.sin(t * 0.03F + i * 0.7F) * 0.012F * i;
                float x0 = cx + sway - 0.5F * k, x1 = cx + sway + 0.5F * k, y0 = cy, y1 = cy + 2.0F * k, u0 = i == 9 ? 0.5F : 0.0F;
                // what of it is within the doorway
                float a0 = Math.max(x0, -0.5F), a1 = Math.min(x1, 0.5F), b0 = Math.max(y0, 0.0F), b1 = Math.min(y1, 2.0F), z = 0.030F - i * 0.003F;
                if (i == 9) {
                    // and round it nothing
                    quad(buf, m.peek(), right, out, -0.5F, 0.0F, 0.5F, 2.0F, z - 0.002F, 0.52F, 0.02F, 0.53F, 0.03F, 1.0F);
                }
                if (a1 <= a0 || b1 <= b0) {
                    continue;
                }
                quad(buf, m.peek(), right, out, a0, b0, a1, b1, z, u0 + (a0 - x0) / (x1 - x0) * 0.5F, 1.0F - (b0 - y0) / (y1 - y0), u0 + (a1 - x0) / (x1 - x0) * 0.5F, 1.0F - (b1 - y0) / (y1 - y0), dark);
            }
        }

        private static void quad(VertexConsumer buf, MatrixStack.Entry p, Direction right, Direction out, float x0, float y0, float x1, float y1, float z, float u0, float v0, float u1, float v1, float l) {
            float[][] c = {{x0, y0, u0, v0}, {x1, y0, u1, v0}, {x1, y1, u1, v1}, {x0, y1, u0, v1}};
            for (float[] q : c) {
                corner(buf, p, 0.5F + right.getOffsetX() * q[0] + out.getOffsetX() * z, q[1], 0.5F + right.getOffsetZ() * q[0] + out.getOffsetZ() * z, q[2], q[3], 15728880, OverlayTexture.DEFAULT_UV, 0.0F, 1.0F, 0.0F, l, l, l, 1.0F);
            }
        }

        /** Light from under a shut door: the bright line itself, and what it throws on the floor; where somebody stands behind it, two shadows. */
        private static void under(HotelDoorBlock.Entity e, BlockState st, float how, MatrixStack m, VertexConsumerProvider consumers) {
            Direction out = st.get(DoorBlock.FACING).getOpposite();
            BlockPos before = e.getPos().offset(out);
            double floor = e.getWorld().getBlockState(before).getCollisionShape(e.getWorld(), before).getMax(Direction.Axis.Y);
            float y = floor > 0.0 && floor < 0.2 ? (float)floor + 0.012F : 0.012F;
            // (a door may hang where there is no floor for the light to fall on)
            boolean falls = floor > 0.0 && floor < 0.2 || e.getWorld().getBlockState(before.down()).isSideSolidFullSquare(e.getWorld(), before.down(), Direction.UP);
            float t = Math.floorMod(e.getWorld().getTime(), 72000L), flick = 0.90F + 0.07F * MathHelper.sin(t * 0.13F + e.getPos().getX()) + 0.03F * MathHelper.sin(t * 0.7F);
            float l = how * flick;
            m.push();
            face(m, out);
            VertexConsumer buf = consumers.getBuffer(RenderLayer.getEyes(UNDER));
            MatrixStack.Entry p = m.peek();
            float v0 = e.feet ? 0.5F : 0.0F;
            int full = 15728880, none = OverlayTexture.DEFAULT_UV;
            // a shut door is flush with the wall on the side one comes from, and the light lies before it
            float near = 0.0F, far = -1.2F;
            if (falls) {
                corner(buf, p, 1.0F, y, near, 0.0F, v0 + 1.0F / 16.0F, full, none, 0.0F, 1.0F, 0.0F, l, l, l, 1.0F);
                corner(buf, p, 1.35F, y, far, 0.0F, v0 + 0.5F, full, none, 0.0F, 1.0F, 0.0F, l, l, l, 1.0F);
                corner(buf, p, -0.35F, y, far, 1.0F, v0 + 0.5F, full, none, 0.0F, 1.0F, 0.0F, l, l, l, 1.0F);
                corner(buf, p, 0.0F, y, near, 1.0F, v0 + 1.0F / 16.0F, full, none, 0.0F, 1.0F, 0.0F, l, l, l, 1.0F);
            }
            upright(buf, p, 0.0F, 0.0F, 1.0F, 1.1F * P, near - 0.006F, 0.0F, v0, 1.0F, v0 + 1.0F / 16.0F, full, none);
            m.pop();
        }
    }

    /** A plate on a wall. */
    public static final class Plates implements BlockEntityRenderer<Fittings.Numbered> {
        public Plates(BlockEntityRendererFactory.Context context) {
        }

        @Override
        public void render(Fittings.Numbered e, float delta, MatrixStack m, VertexConsumerProvider consumers, int light, int overlay) {
            if (e.number.isEmpty()) {
                return;
            }
            net.minecraft.block.BlockState st = e.getCachedState();
            if (st.getBlock() instanceof com.windykindy49.dreamrift.hotel.block.Upper.Bud) {
                // on a door that is still growing the number stands on both sides, and grows with it
                int size = st.get(com.windykindy49.dreamrift.hotel.block.Upper.Bud.SIZE);
                for (int i = 0; i < 2; i++) {
                    m.push();
                    face(m, i == 0 ? st.get(Furniture.FACING) : st.get(Furniture.FACING).getOpposite());
                    number(e.number, 0.5F, (new float[]{11.2F, 9.6F, 9.5F})[size] * P, (7.0F - size * 0.5F) * P - 0.012F, (new float[]{5.4F, 7.6F, 9.0F})[size] * P, m, consumers, polished(light), overlay);
                    m.pop();
                }
                return;
            }
            m.push();
            face(m, st.get(Furniture.FACING));
            if (st.isOf(HotelBlocks.SMALL_DOOR)) {
                boolean half = st.get(com.windykindy49.dreamrift.hotel.block.Late.SmallDoor.HALF_SIZE);
                number(e.number, 0.5F, (half ? 11.55F : 6.95F) * P, 15.05F * P - 0.006F, (half ? 3.4F : 2.0F) * P, m, consumers, polished(light), overlay);
            } else if (st.isOf(HotelBlocks.PHONE)) {
                // in the middle of the dial
                m.translate(0.5F, 3.2F * P, 4.0F * P);
                m.scale(0.36F, 0.36F, 0.36F);
                number(e.number, 0.0F, 0.0F, -0.03F, 9.0F * P, m, consumers, polished(light), overlay);
            } else {
                number(e.number, 0.5F, 0.5F, 15.2F * P - 0.01F, 7.4F * P, m, consumers, polished(light), overlay);
            }
            m.pop();
        }
    }

    /** What hangs on the nine hooks. */
    public static final class Hooks implements BlockEntityRenderer<Fittings.Hooks> {
        private final BlockEntityRendererFactory.Context context;

        public Hooks(BlockEntityRendererFactory.Context context) {
            this.context = context;
        }

        @Override
        public void render(Fittings.Hooks e, float delta, MatrixStack m, VertexConsumerProvider consumers, int light, int overlay) {
            m.push();
            face(m, e.getCachedState().get(Furniture.FACING));
            for (int i = 0; i < e.items.size(); i++) {
                ItemStack s = e.items.get(i);
                if (s.isEmpty()) {
                    continue;
                }
                m.push();
                m.translate(1.0F - (i % 3 + 0.5F) / 3.0F, 1.0F - (i / 3 + 0.62F) / 3.0F, 13.2F * P);
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((i * 5 % 3 - 1) * 4.0F));
                m.scale(0.27F, 0.27F, 0.27F);
                this.context.getItemRenderer().renderItem(s, ModelTransformationMode.GUI, light, overlay, m, consumers, e.getWorld(), i);
                m.pop();
            }
            m.pop();
        }
    }

    // ------------------------------------------------------------------------------------------------ faces

    /** The clock with thirteen hours, the dial over the lift, the doll's house. */
    public static final class Faces implements BlockEntityRenderer<Fittings.Face> {
        private final Map<BlockPos, House> houses = new LinkedHashMap<>();

        public Faces(BlockEntityRendererFactory.Context context) {
        }

        @Override
        public boolean rendersOutsideBoundingBox(Fittings.Face e) {
            return e.getCachedState().isOf(HotelBlocks.DOLLHOUSE) || e.getCachedState().isOf(HotelBlocks.GREAT_CLOCK);
        }

        @Override
        public int getRenderDistance() {
            return 96;
        }

        @Override
        public void render(Fittings.Face e, float delta, MatrixStack m, VertexConsumerProvider consumers, int light, int overlay) {
            BlockState st = e.getCachedState();
            World world = e.getWorld();
            if (world == null) {
                return;
            }
            if (st.isOf(HotelBlocks.DOLLHOUSE)) {
                if (e.data.length == 6) {
                    if (this.houses.size() > 8) {
                        this.houses.clear();
                    }
                    this.houses.computeIfAbsent(e.getPos().toImmutable(), k -> new House(e.data)).render(e, delta, m, consumers);
                }
                return;
            }
            if (st.isOf(HotelBlocks.GREAT_CLOCK)) {
                Late.great(e, st, delta, m, consumers);
                return;
            }
            m.push();
            face(m, st.get(Furniture.FACING));
            float t = Math.floorMod(world.getTime(), 72000L) + delta;
            if (st.isOf(HotelBlocks.GRAND_CLOCK)) {
                Late.grand(e, st, world, t, m, consumers, light, overlay);
            }
            if (st.isOf(HotelBlocks.CLOCK)) {
                clock(HANDS, st, world, t, m, consumers, light, overlay);
            } else if (st.isOf(HotelBlocks.LIFT_DIAL) && !Hotel.is(world)) {
                // over a lift that somebody has built it shows where the cabin is
                hand(st, LIFT, 4.0F, -80.0F + 160.0F * (e.data.length == 1 ? MathHelper.clamp(e.data[0] / 1000.0F, 0.0F, 1.0F) : 0.0F), m, consumers, light, overlay);
            } else if (st.isOf(HotelBlocks.LIFT_DIAL)) {
                // the lift is always on its way somewhere: it goes from floor to floor and stands a while on each
                float leg = t / 170.0F + (e.getPos().asLong() & 31L);
                int n = MathHelper.floor(leg);
                float k = MathHelper.clamp((leg - n) * 2.4F, 0.0F, 1.0F);
                float from = stop(n), to = stop(n + 1);
                hand(st, LIFT, 4.0F, -80.0F + 160.0F * MathHelper.lerp(k * k * (3.0F - 2.0F * k), from, to) + 0.6F * MathHelper.sin(t * 1.9F), m, consumers, light, overlay);
            }
            m.pop();
        }

        private static float stop(int n) {
            return Math.floorMod(n * 7 + n * n * 3, 9) / 8.0F;
        }

        static void clock(Identifier[] hands, BlockState st, World world, float t, MatrixStack m, VertexConsumerProvider consumers, int light, int overlay) {
            float hour, minute, second;
            if (Hotel.is(world)) {
                // it is always five to thirteen here, and the clock tries to get on and cannot
                float s = t / 20.0F % 6.0F;
                int step = MathHelper.floor(s);
                float into = MathHelper.clamp((s - step) * 7.0F, 0.0F, 1.0F);
                second = 330.0F + (step < 5 ? (step + into) * 6.0F : 30.0F * (1.0F - into));
                minute = 330.0F + (step == 5 ? -1.6F * MathHelper.sin(into * 3.1415927F) : 0.0F);
                hour = 360.0F * (12.0F + 55.0F / 60.0F) / 13.0F;
            } else {
                long tod = ClientDream.dreaming ? ClientDream.timeOfDay : world.getTimeOfDay();
                // a day has twice thirteen hours by it
                double h = Math.floorMod(tod + 6000L, 24000L) / 24000.0 * 26.0;
                hour = (float)(h % 13.0 / 13.0 * 360.0);
                minute = (float)((h - Math.floor(h)) * 360.0);
                float s = t / 20.0F % 60.0F;
                int step = MathHelper.floor(s);
                second = (step + MathHelper.clamp((s - step) * 7.0F, 0.0F, 1.0F)) * 6.0F;
            }
            hand(st, hands[0], 8.0F, hour, m, consumers, light, overlay);
            hand(st, hands[1], 8.0F, minute, m, consumers, light, overlay);
            hand(st, hands[2], 8.0F, second, m, consumers, light, overlay);
        }

        /** Turns a hand about a point of the face, clockwise for whoever looks at it. */
        private static void hand(BlockState st, Identifier id, float y, float degrees, MatrixStack m, VertexConsumerProvider consumers, int light, int overlay) {
            m.push();
            m.translate(0.5F, y * P, 0.0F);
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(degrees));
            m.translate(-0.5F, -y * P, 0.0F);
            part(st, id, m, consumers, light, overlay);
            m.pop();
        }
    }

    // ------------------------------------------------------------------------------------------------ of the floors above the sixtieth

    /** The black plate on a door behind which a rule out of the Book of fears holds; clocks as tall as a man; the great dial under the ceiling of the ballroom. */
    private static final class Late {
        static final Identifier PENDULUM = Dreamrift.id("block/hotel_pendulum");
        private static final Identifier SIGNS = Dreamrift.id("textures/entity/hotel_fear_plates.png"), DIAL = Dreamrift.id("textures/entity/hotel_great_dial.png"), HANDS = Dreamrift.id("textures/entity/hotel_great_hands.png");

        /** It hangs on the handle by a cord, with the sign of the fear on it, and swings when somebody comes near. */
        static void warning(HotelDoorBlock.Entity e, float delta, MatrixStack m, VertexConsumerProvider consumers, int light, int overlay) {
            int n = e.fear - 1;
            float t = e.getWorld() == null ? 0.0F : Math.floorMod(e.getWorld().getTime(), 72000L) + delta;
            m.translate(3.4F * P, 16.6F * P, -0.09F);
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(4.0F * MathHelper.sin(t * 0.11F) + 1.6F * MathHelper.sin(t * 0.47F)));
            VertexConsumer buf = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(SIGNS));
            float u = n % 5 * 16.0F / 80.0F, v = n / 5 * 24.0F / 48.0F;
            upright(buf, m.peek(), -4.0F * P, -11.0F * P, 4.0F * P, 1.0F * P, 0.0F, u, v, u + 16.0F / 80.0F, v + 24.0F / 48.0F, polished(light), overlay);
        }

        static void grand(Fittings.Face e, BlockState st, World world, float t, MatrixStack m, VertexConsumerProvider consumers, int light, int overlay) {
            if (st.get(Furniture.HALF) == DoubleBlockHalf.UPPER) {
                // the middle of its dial is a little lower than that of the clock on the wall, and nearer
                m.push();
                m.translate(0.0F, -0.2F * P, -10.36F * P);
                Faces.clock(SMALL_HANDS, st, world, Hotel.is(world) ? t + (e.getPos().asLong() * 31L & 1023L) : t, m, consumers, light, overlay);
                m.pop();
                return;
            }
            // (it goes once to and fro in two seconds, and no two of them together)
            m.push();
            m.translate(0.5F, 1.0F + P, P);
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(10.0F * MathHelper.sin(t * 0.157F + (e.getPos().asLong() & 7L))));
            m.translate(-0.5F, -0.5F, 0.0F);
            part(st, PENDULUM, m, consumers, light, overlay);
            m.pop();
        }

        /** A dial of twelve blocks across. While they fight under it its long hand goes round once from stroke to stroke, and stands still when time does; else it shows what every clock in the house shows. */
        static void great(Fittings.Face e, BlockState st, float delta, MatrixStack m, VertexConsumerProvider consumers) {
            World world = e.getWorld();
            boolean over = st.get(com.windykindy49.dreamrift.hotel.block.Late.GreatClock.OVER);
            float minute, hour;
            if (e.data.length == 4) {
                // (whether it goes; since when, or how far it had come; how long it goes round; which hour it is)
                float k = e.data[0] == 1 ? ((int)(world.getTime() & 0x3FFFFFFFL) - e.data[1] + delta) / e.data[2] : e.data[1] / (float)e.data[2];
                minute = 360.0F * MathHelper.clamp(k, 0.0F, 1.0F);
                hour = e.data[3] * 360.0F / 13.0F;
            } else {
                float t = Math.floorMod(world.getTime(), 72000L) + delta, s = t / 20.0F;
                minute = 330.0F - 1.6F * MathHelper.sin(MathHelper.clamp((s - MathHelper.floor(s)) * 7.0F, 0.0F, 1.0F) * 3.1415927F);
                hour = 360.0F * (12.0F + 55.0F / 60.0F) / 13.0F;
            }
            m.push();
            m.translate(0.5F, over ? 0.0F : 1.0F, 0.5F);
            // on the floor one reads it from above; for the ceiling the same picture is turned over, about the line from the way in to the way out. Its thirteen is towards the way in both times
            if (!over) {
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F));
            }
            lies(m, consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(DIAL)), 0.012F, 6.4F, 6.4F, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F);
            VertexConsumer buf = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(HANDS));
            lies(m, buf, 0.07F, 0.9F, 4.6F, 0.0F, 15.0F / 64.0F, 0.5F, 1.0F, hour);
            lies(m, buf, 0.13F, 0.9F, 6.0F, 0.5F, 3.0F / 64.0F, 1.0F, 1.0F, minute);
            m.pop();
        }

        /** A picture that lies flat about the middle, so far to every side, turned clockwise for whoever looks down on it. The hands stand with their foot at the lower edge of their picture. */
        private static void lies(MatrixStack m, VertexConsumer buf, float y, float w, float h, float u0, float v0, float u1, float v1, float degrees) {
            m.push();
            m.multiply(RotationAxis.NEGATIVE_Y.rotationDegrees(degrees));
            MatrixStack.Entry p = m.peek();
            float near = w == h ? h : 0.9F;
            corner(buf, p, -w, y, near, u0, v1, 15728880, OverlayTexture.DEFAULT_UV, 0.0F, 1.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F);
            corner(buf, p, w, y, near, u1, v1, 15728880, OverlayTexture.DEFAULT_UV, 0.0F, 1.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F);
            corner(buf, p, w, y, -h, u1, v0, 15728880, OverlayTexture.DEFAULT_UV, 0.0F, 1.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F);
            corner(buf, p, -w, y, -h, u0, v0, 15728880, OverlayTexture.DEFAULT_UV, 0.0F, 1.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F);
            m.pop();
        }
    }

    // ------------------------------------------------------------------------------------------------ the doll's house

    /** A room taken down as it stands, to be drawn again very small: what is in it, and its four walls apart, so that the two nearer to the eye can be left off. */
    private static final class House {
        private final int[] room;
        private final Map<RenderLayer, Tape>[] parts;
        private final List<HotelDoorBlock.Entity> doors = new ArrayList<>();
        private long looks = -1L, taken = -1000L;

        @SuppressWarnings("unchecked")
        House(int[] room) {
            this.room = room;
            this.parts = new Map[5];
            for (int i = 0; i < 5; i++) {
                this.parts[i] = new LinkedHashMap<>();
            }
        }

        private void take(World world, long now) {
            if (now - this.taken < 5L && now >= this.taken) {
                return;
            }
            // (only if something in the room is not as it was; the light in it is looked at anew now and then)
            long h = now / 40L;
            int x0 = this.room[0], y0 = this.room[1], z0 = this.room[2], sx = this.room[3], sy = this.room[4], sz = this.room[5];
            BlockPos.Mutable p = new BlockPos.Mutable();
            for (int y = 0; y < sy - 1; y++) {
                for (int z = 0; z < sz; z++) {
                    for (int x = 0; x < sx; x++) {
                        h = h * 31L + System.identityHashCode(world.getBlockState(p.set(x0 + x, y0 + y, z0 + z)));
                    }
                }
            }
            this.taken = now;
            if (h == this.looks) {
                return;
            }
            this.looks = h;
            for (Map<RenderLayer, Tape> part : this.parts) {
                part.clear();
            }
            this.doors.clear();
            MatrixStack m = new MatrixStack();
            Random random = Random.create();
            for (int y = 0; y < sy - 1; y++) {
                for (int z = 0; z < sz; z++) {
                    for (int x = 0; x < sx; x++) {
                        BlockState st = world.getBlockState(p.set(x0 + x, y0 + y, z0 + z));
                        if (st.isAir()) {
                            continue;
                        }
                        if (world.getBlockEntity(p) instanceof HotelDoorBlock.Entity d) {
                            this.doors.add(d);
                        }
                        if (st.getRenderType() != BlockRenderType.MODEL || st.getBlock() instanceof HotelDoorBlock) {
                            continue;
                        }
                        int part = y == 0 ? 0 : x == 0 ? 1 : x == sx - 1 ? 2 : z == 0 ? 3 : z == sz - 1 ? 4 : 0;
                        Tape tape = this.parts[part].computeIfAbsent(RenderLayers.getBlockLayer(st), k -> new Tape());
                        m.push();
                        m.translate(x, y, z);
                        MinecraftClient.getInstance().getBlockRenderManager().renderBlock(st, p, world, m, tape, true, random);
                        m.pop();
                    }
                }
            }
        }

        void render(Fittings.Face e, float delta, MatrixStack m, VertexConsumerProvider consumers) {
            World world = e.getWorld();
            this.take(world, world.getTime());
            int sx = this.room[3], sz = this.room[5];
            float k = DollhouseRoom.scale(sx, sz);
            Vec3d eye = MinecraftClient.getInstance().gameRenderer.getCamera().getPos().subtract(e.getPos().getX() + 0.5, 0.0, e.getPos().getZ() + 0.5);
            m.push();
            m.translate(0.5F, DollhouseRoom.BASE, 0.5F);
            m.scale(k, k, k);
            m.translate(-sx / 2.0F, 0.0F, -sz / 2.0F);
            boolean[] on = {true, eye.x > 0.0, eye.x <= 0.0, eye.z > 0.0, eye.z <= 0.0};
            for (int i = 0; i < 5; i++) {
                if (on[i]) {
                    this.parts[i].forEach((layer, tape) -> tape.play(m.peek(), consumers.getBuffer(layer)));
                }
            }
            for (HotelDoorBlock.Entity d : this.doors) {
                if (!d.isRemoved()) {
                    m.push();
                    m.translate(d.getPos().getX() - this.room[0], d.getPos().getY() - this.room[1], d.getPos().getZ() - this.room[2]);
                    Doors.leaf(d, delta, m, consumers, net.minecraft.client.render.WorldRenderer.getLightmapCoordinates(world, d.getPos()), OverlayTexture.DEFAULT_UV);
                    m.pop();
                }
            }
            // and whoever is in the room is in the model
            EntityRenderDispatcher all = MinecraftClient.getInstance().getEntityRenderDispatcher();
            Box box = new Box(this.room[0], this.room[1], this.room[2], this.room[0] + sx, this.room[1] + this.room[4], this.room[2] + sz);
            all.setRenderShadows(false);
            for (Entity o : world.getEntitiesByClass(LivingEntity.class, box, o -> !o.isSpectator() && !o.isInvisible())) {
                double x = MathHelper.lerp(delta, o.lastRenderX, o.getX()) - this.room[0], y = MathHelper.lerp(delta, o.lastRenderY, o.getY()) - this.room[1], z = MathHelper.lerp(delta, o.lastRenderZ, o.getZ()) - this.room[2];
                all.render(o, x, y, z, MathHelper.lerp(delta, o.prevYaw, o.getYaw()), delta, m, consumers, all.getLight(o, delta));
            }
            all.setRenderShadows(true);
            m.pop();
        }
    }

    /** Takes down what is drawn into it, and plays it again wherever it is asked to. */
    private static final class Tape implements VertexConsumer {
        private float[] at = new float[1024];
        private int[] is = new int[512];
        private int n;
        private float x, y, z, u, v, nx, ny, nz;
        private int color, light;

        @Override
        public void vertex(float x, float y, float z, float red, float green, float blue, float alpha, float u, float v, int overlay, int light, float normalX, float normalY, float normalZ) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.color = (int)(alpha * 255.0F) << 24 | (int)(red * 255.0F) << 16 | (int)(green * 255.0F) << 8 | (int)(blue * 255.0F);
            this.u = u;
            this.v = v;
            this.light = light;
            this.nx = normalX;
            this.ny = normalY;
            this.nz = normalZ;
            this.next();
        }

        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            this.x = (float)x;
            this.y = (float)y;
            this.z = (float)z;
            return this;
        }

        @Override
        public VertexConsumer color(int red, int green, int blue, int alpha) {
            this.color = alpha << 24 | red << 16 | green << 8 | blue;
            return this;
        }

        @Override
        public VertexConsumer texture(float u, float v) {
            this.u = u;
            this.v = v;
            return this;
        }

        @Override
        public VertexConsumer overlay(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer light(int u, int v) {
            this.light = u & 0xFFFF | v << 16;
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            this.nx = x;
            this.ny = y;
            this.nz = z;
            return this;
        }

        @Override
        public void next() {
            if ((this.n + 1) * 8 > this.at.length) {
                this.at = java.util.Arrays.copyOf(this.at, this.at.length * 2);
                this.is = java.util.Arrays.copyOf(this.is, this.is.length * 2);
            }
            int i = this.n * 8;
            this.at[i] = this.x;
            this.at[i + 1] = this.y;
            this.at[i + 2] = this.z;
            this.at[i + 3] = this.u;
            this.at[i + 4] = this.v;
            this.at[i + 5] = this.nx;
            this.at[i + 6] = this.ny;
            this.at[i + 7] = this.nz;
            this.is[this.n * 2] = this.color;
            this.is[this.n * 2 + 1] = this.light;
            this.n++;
        }

        @Override
        public void fixedColor(int red, int green, int blue, int alpha) {
        }

        @Override
        public void unfixColor() {
        }

        void play(MatrixStack.Entry m, VertexConsumer to) {
            Matrix4f p = m.getPositionMatrix();
            Matrix3f q = m.getNormalMatrix();
            for (int k = 0; k < this.n; k++) {
                int i = k * 8, c = this.is[k * 2];
                to.vertex(p, this.at[i], this.at[i + 1], this.at[i + 2]).color(c >> 16 & 255, c >> 8 & 255, c & 255, c >>> 24).texture(this.at[i + 3], this.at[i + 4]).light(this.is[k * 2 + 1])
                    .normal(q, this.at[i + 5], this.at[i + 6], this.at[i + 7]).next();
            }
        }
    }
}
