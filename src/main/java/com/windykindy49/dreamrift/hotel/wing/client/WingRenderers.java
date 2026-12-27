package com.windykindy49.dreamrift.hotel.wing.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.hotel.client.HotelRenderers;
import com.windykindy49.dreamrift.hotel.own.client.Beyond;
import com.windykindy49.dreamrift.hotel.wing.ChainEntity;
import com.windykindy49.dreamrift.hotel.wing.RevolvingDoor;
import com.windykindy49.dreamrift.hotel.wing.ViewEntity;
import com.windykindy49.dreamrift.hotel.wing.WingThings;

/** The window that shows another place, the chain on a door, and the door that turns in a river. */
final class WingRenderers {
    private static final float P = 1.0F / 16.0F;
    /** Windows that are before the eyes in this picture. So many of them show what they show; the rest have a haze on their panes. */
    private static final List<ViewEntity> BEFORE = new ArrayList<>();
    private static final int MOST = 2;

    private WingRenderers() {
    }

    static void register() {
        EntityModelLayerRegistry.registerModelLayer(WingModels.Turning.LAYER, WingModels.Turning::shape);
        EntityModelLayerRegistry.registerModelLayer(WingModels.Links.LAYER, WingModels.Links::shape);
        EntityRendererRegistry.register(WingThings.VIEW_ENTITY, View::new);
        EntityRendererRegistry.register(WingThings.CHAIN_ENTITY, Chain::new);
        EntityRendererRegistry.register(WingThings.CAT, HotelRenderers.Cat::new);
        EntityRendererRegistry.register(WingThings.DOOR, Door::new);
        WorldRenderEvents.START.register(ctx -> BEFORE.clear());
        WorldRenderEvents.AFTER_ENTITIES.register(WingRenderers::windows);
        ClientTickEvents.END_WORLD_TICK.register(world -> {
            for (net.minecraft.entity.Entity e : world.getEntities()) {
                if (e instanceof ViewEntity v) {
                    v.lightBefore = v.light;
                    if (v.shows() != v.shown && Beyond.has(v.shows())) {
                        v.shown = v.shows();
                    }
                    v.light = v.shown != 0 && v.shows() != 0 && Beyond.has(v.shown) ? Math.min(1.0F, v.light + 0.06F) : Math.max(0.0F, v.light - 0.1F);
                }
            }
        });
    }

    private static void windows(WorldRenderContext ctx) {
        if (BEFORE.isEmpty()) {
            return;
        }
        Vec3d eye = ctx.camera().getPos();
        List<ViewEntity> now = new ArrayList<>(BEFORE);
        BEFORE.clear();
        now.sort(Comparator.comparingDouble(v -> v.squaredDistanceTo(eye)));
        int n = 0;
        for (ViewEntity v : now) {
            Direction f = v.getHorizontalFacing();
            Vec3d m = ViewEntity.middle(v.getDecorationBlockPos(), f);
            if (n < MOST && v.light > 0.02F && (eye.x - m.x) * f.getOffsetX() + (eye.z - m.z) * f.getOffsetZ() > 0.03) {
                Beyond.window(ctx, v.shown, m, f, 14.0 * P, MathHelper.lerp(ctx.tickDelta(), v.lightBefore, v.light));
                n++;
            }
        }
    }

    private static void corner(VertexConsumer buf, MatrixStack.Entry m, float x, float y, float z, float u, float v, int light, float nx, float ny, float nz, float l, float a) {
        buf.vertex(m.getPositionMatrix(), x, y, z).color(l, l, l, a).texture(u, v).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(m.getNormalMatrix(), nx, ny, nz).next();
    }

    // ------------------------------------------------------------------------------------------------ a window with a view

    static final class View extends EntityRenderer<ViewEntity> {
        private static final Identifier FRAME = Dreamrift.id("textures/entity/wing_view.png");

        View(EntityRendererFactory.Context context) {
            super(context);
        }

        @Override
        public Identifier getTexture(ViewEntity e) {
            return FRAME;
        }

        @Override
        public Vec3d getPositionOffset(ViewEntity e, float delta) {
            return Vec3d.ZERO;
        }

        @Override
        protected int getBlockLight(ViewEntity e, BlockPos pos) {
            // (what one sees in it throws a little light on its own frame)
            return Math.max(super.getBlockLight(e, pos), Math.round(e.light * 5.0F));
        }

        /** The frame is two pixels wide and one deep, as those of the paintings are, and the panes lie behind its face. */
        @Override
        public void render(ViewEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider consumers, int light) {
            Direction f = e.getHorizontalFacing();
            World world = e.getWorld();
            if (world.getEntityById(e.getId()) == e) {
                // (a window that is only seen in the picture of another place shows none itself)
                BEFORE.add(e);
            }
            m.push();
            m.translate(-f.getOffsetX() * 0.03125F, 0.0F, -f.getOffsetZ() * 0.03125F);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - yaw));
            // (now the wall is before one, x to the right of whoever looks, and z runs out of the wall towards them)
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
            MatrixStack.Entry p = m.peek();
            VertexConsumer buf = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(FRAME));
            BlockPos at = e.getDecorationBlockPos();
            light = Math.max(light & 0xFFFF, WorldRenderer.getLightmapCoordinates(world, at) & 0xFFFF) | Math.max(light & 0xFFFF0000, WorldRenderer.getLightmapCoordinates(world, at.up()) & 0xFFFF0000);
            float z0 = 0.0F, z1 = P, k = 1.0F / 64.0F;
            // the panes with a haze on them, for as long as there is nothing to be seen
            quad(buf, p, -14, -14, 14, 14, 0.028F, 34 * k, 2 * k, 62 * k, 30 * k, light, 1.0F);
            // the frame: its four sides, each with its face, its outer edge and its inner one
            quad(buf, p, -16, 14, 16, 16, z1, 0, 0, 32 * k, 2 * k, light, 1.0F);
            quad(buf, p, -16, -16, 16, -14, z1, 0, 30 * k, 32 * k, 32 * k, light, 1.0F);
            quad(buf, p, -16, -14, -14, 14, z1, 0, 2 * k, 2 * k, 30 * k, light, 1.0F);
            quad(buf, p, 14, -14, 16, 14, z1, 30 * k, 2 * k, 32 * k, 30 * k, light, 1.0F);
            for (int s = -1; s <= 1; s += 2) {
                float o = s * 16 * P, i = s * 14 * P;
                side(buf, p, o, -16 * P, o, 16 * P, z0, z1, s, 0, k, light, s < 0 ? 0.72F : 0.6F);
                side(buf, p, i, -14 * P, i, 14 * P, z0, z1, -s, 0, k, light, s < 0 ? 0.6F : 0.72F);
                side(buf, p, -16 * P, o, 16 * P, o, z0, z1, 0, s, k, light, s < 0 ? 0.5F : 0.95F);
                side(buf, p, -14 * P, i, 14 * P, i, z0, z1, 0, -s, k, light, s < 0 ? 0.95F : 0.5F);
            }
            m.pop();
            super.render(e, yaw, delta, m, consumers, light);
        }

        private static void quad(VertexConsumer buf, MatrixStack.Entry p, float x0, float y0, float x1, float y1, float z, float u0, float v0, float u1, float v1, int light, float l) {
            corner(buf, p, x0 * P, y0 * P, z, u0, v1, light, 0.0F, 0.0F, 1.0F, l, 1.0F);
            corner(buf, p, x1 * P, y0 * P, z, u1, v1, light, 0.0F, 0.0F, 1.0F, l, 1.0F);
            corner(buf, p, x1 * P, y1 * P, z, u1, v0, light, 0.0F, 0.0F, 1.0F, l, 1.0F);
            corner(buf, p, x0 * P, y1 * P, z, u0, v0, light, 0.0F, 0.0F, 1.0F, l, 1.0F);
        }

        private static void side(VertexConsumer buf, MatrixStack.Entry p, float x0, float y0, float x1, float y1, float z0, float z1, int nx, int ny, float k, int light, float l) {
            corner(buf, p, x0, y0, z0, 0.0F, 34 * k, light, nx, ny, 0.0F, l, 1.0F);
            corner(buf, p, x1, y1, z0, 32 * k, 34 * k, light, nx, ny, 0.0F, l, 1.0F);
            corner(buf, p, x1, y1, z1, 32 * k, 32 * k, light, nx, ny, 0.0F, l, 1.0F);
            corner(buf, p, x0, y0, z1, 0.0F, 32 * k, light, nx, ny, 0.0F, l, 1.0F);
        }
    }

    // ------------------------------------------------------------------------------------------------ a chain

    static final class Chain extends EntityRenderer<ChainEntity> {
        private static final Identifier SKIN = Dreamrift.id("textures/entity/wing_chain.png");
        private final WingModels.Links links;

        Chain(EntityRendererFactory.Context context) {
            super(context);
            this.links = new WingModels.Links(context.getPart(WingModels.Links.LAYER));
        }

        @Override
        public Identifier getTexture(ChainEntity e) {
            return SKIN;
        }

        @Override
        public void render(ChainEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider consumers, int light) {
            BlockPos door = e.door();
            BlockState st = e.getWorld().getBlockState(door);
            if (!(st.getBlock() instanceof DoorBlock)) {
                return;
            }
            Direction front = st.get(DoorBlock.FACING);
            boolean left = st.get(DoorBlock.HINGE) == DoorHinge.LEFT, inner = e.side() == front, open = st.get(DoorBlock.OPEN);
            m.push();
            m.translate(door.getX() - MathHelper.lerp(delta, e.lastRenderX, e.getX()), door.getY() - MathHelper.lerp(delta, e.lastRenderY, e.getY()), door.getZ() - MathHelper.lerp(delta, e.lastRenderZ, e.getZ()));
            m.translate(0.5F, 0.0F, 0.5F);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(270.0F - front.asRotation()));
            m.translate(-0.5F, 0.0F, -0.5F);
            // on the leaf near its free edge, at the height of the eyes; the other end is let into the post, so it does not swing along
            float t = e.taut - 1 + delta, pull = open ? 0.0F : Math.max(0.0F, 1.0F - t / 9.0F), shake = pull * MathHelper.sin(t * 2.4F);
            m.translate(inner ? 3.0F * P : 0.0F, 1.52F, left ? 0.90F : 0.10F);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(inner ? 90.0F : -90.0F));
            boolean turned = inner == left;
            m.scale(turned ? -1.0F : 1.0F, -1.0F, -1.0F);
            this.links.hang(open, pull, shake);
            this.links.render(m, consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(SKIN)), light, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
            m.pop();
        }
    }

    // ------------------------------------------------------------------------------------------------ a door that turns

    static final class Door extends EntityRenderer<RevolvingDoor> {
        private static final Identifier SKIN = Dreamrift.id("textures/entity/wing_door.png");
        private static final RenderLayer LIT = RenderLayer.getEyes(Dreamrift.id("textures/entity/wing_door_light.png"));
        private final WingModels.Turning model;

        Door(EntityRendererFactory.Context context) {
            super(context);
            this.model = new WingModels.Turning(context.getPart(WingModels.Turning.LAYER));
            this.shadowRadius = 0.0F;
        }

        @Override
        public Identifier getTexture(RevolvingDoor e) {
            return SKIN;
        }

        @Override
        public boolean shouldRender(RevolvingDoor e, Frustum frustum, double x, double y, double z) {
            return frustum.isVisible(e.getBoundingBox().expand(1.0));
        }

        @Override
        public void render(RevolvingDoor e, float yaw, float delta, MatrixStack m, VertexConsumerProvider consumers, int light) {
            float up = MathHelper.lerp(delta, e.upBefore, e.up), k = 1.0F - (1.0F - up) * (1.0F - up);
            if (up <= 0.0F) {
                return;
            }
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - e.getYaw()));
            m.translate(0.0F, (k - 1.0F) * 3.5F + MathHelper.sin((e.age + delta) * 0.05F) * 0.02F, 0.0F);
            m.scale(-1.0F, -1.0F, 1.0F);
            m.translate(0.0F, -1.501F, 0.0F);
            this.model.turn(MathHelper.lerp(delta, e.turnBefore, e.turn));
            int lit = Math.max(light & 0xFFFF, 10 << 4) | light & 0xFFFF0000;
            this.model.render(m, consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(SKIN)), lit, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
            float glow = up * (0.92F + 0.08F * MathHelper.sin((e.age + delta) * 0.11F));
            this.model.render(m, consumers.getBuffer(LIT), 15728880, OverlayTexture.DEFAULT_UV, glow, glow, glow, 1.0F);
            m.pop();
            super.render(e, yaw, delta, m, consumers, light);
        }
    }

}
