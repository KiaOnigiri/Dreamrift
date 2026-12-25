package com.windykindy49.dreamrift.client.wonder;

import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.client.DreamSky;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Wonders;
import com.windykindy49.dreamrift.core.Wonders.Active;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** The wonders of the dream one is in, as this side of the game has them: it is told which there are, draws them, lets them be heard, and says when one has been noticed. */
public final class WonderClient {
    /** What stands far off is drawn as if the game could see so far; if it cannot, all of it is brought nearer and made as much smaller. */
    private static final float FARTHEST = 430.0F;

    private static final class Shown {
        final View view;
        int gazed;
        boolean told;

        Shown(View view) {
            this.view = view;
        }
    }

    private static final List<Shown> SHOWN = new ArrayList<>();
    private static float squeeze = 1.0F;
    private static float[] haze = {0.6F, 0.45F, 0.6F};

    private WonderClient() {
    }

    public static void init() {
        ClientPlayNetworking.registerGlobalReceiver(Wonders.LIST, (client, handler, buf, sender) -> {
            List<Active> list = new ArrayList<>();
            for (int n = buf.readVarInt(); n > 0; n--) {
                NbtCompound nbt = buf.readNbt();
                Active a = nbt == null ? null : Active.read(nbt);
                if (a != null) {
                    list.add(a);
                }
            }
            client.execute(() -> set(list));
        });
        ClientTickEvents.END_CLIENT_TICK.register(WonderClient::tick);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(() -> set(List.of())));
        // the water of a hanging ball is drawn as the one drop it is; to those who draw fluids themselves and do not ask (Sodium), it has a picture with nothing on it
        net.minecraft.util.Identifier nothing = com.windykindy49.dreamrift.Dreamrift.id("block/wonder_clear");
        net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap.INSTANCE.putFluid(com.windykindy49.dreamrift.block.WonderFluid.WATER, net.minecraft.client.render.RenderLayer.getCutout());
        net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry.INSTANCE.register(com.windykindy49.dreamrift.block.WonderFluid.WATER, new net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler(nothing, nothing, 0x5A86F0) {
            @Override
            public void renderFluid(net.minecraft.util.math.BlockPos pos, net.minecraft.world.BlockRenderView world, net.minecraft.client.render.VertexConsumer to, net.minecraft.block.BlockState block, net.minecraft.fluid.FluidState fluid) {
            }
        });
        WorldRenderEvents.AFTER_ENTITIES.register(context -> draw(context, View::world));
        WorldRenderEvents.AFTER_TRANSLUCENT.register(context -> draw(context, View::light));
    }

    private static View make(Active a) {
        return switch (a.wonder) {
            case WHALE -> new Giants.Whale(a);
            case MOON -> new Giants.Moon(a);
            case SLEEPER -> new Giants.Sleeper(a);
            case HAND -> new Giants.Hand(a);
            case DOOR -> new Giants.Door(a);
            case WALK -> new Giants.Walk(a);
            case SHIP -> new Giants.Ship(a);
            case TREE -> new Giants.Tree(a);
            case OVER -> new Giants.Over(a);
            case TIDE -> new Giants.Tide(a);
            default -> Small.make(a);
        };
    }

    private static void set(List<Active> now) {
        List<Shown> next = new ArrayList<>();
        for (Active a : now) {
            Shown same = null;
            for (Shown s : SHOWN) {
                if (s.view.a.wonder == a.wonder && s.view.a.seed == a.seed) {
                    same = s;
                }
            }
            if (same != null) {
                SHOWN.remove(same);
                same.view.told(a);
                next.add(same);
            } else {
                View view = make(a);
                if (view != null) {
                    next.add(new Shown(view));
                }
            }
        }
        for (Shown s : SHOWN) {
            s.view.close();
        }
        SHOWN.clear();
        SHOWN.addAll(next);
    }

    private static void tick(MinecraftClient client) {
        if (SHOWN.isEmpty()) {
            return;
        }
        if (client.world == null || client.player == null || !DreamWorld.isDreamWorld(client.world)) {
            set(List.of());
            return;
        }
        if (client.isPaused()) {
            return;
        }
        for (Shown s : new ArrayList<>(SHOWN)) {
            s.view.age++;
            s.view.tick(client.world, client.player);
            if (!s.told) {
                notice(s, client.player);
            }
        }
    }

    /** Whoever looks at one of them for a little while has noticed it. */
    private static void notice(Shown s, ClientPlayerEntity player) {
        Vec3d at = s.view.where(1.0F);
        if (at == null) {
            s.gazed = Math.max(0, s.gazed - 1);
            return;
        }
        Vec3d to = at.subtract(player.getEyePos());
        double far = to.length();
        double angle = far < 0.01 ? 0.0 : Math.toDegrees(Math.acos(MathHelper.clamp(player.getRotationVec(1.0F).dotProduct(to) / far, -1.0, 1.0)));
        s.gazed = far <= s.view.reach() && angle <= s.view.width() ? s.gazed + 1 : Math.max(0, s.gazed - 2);
        if (s.gazed >= s.view.gaze()) {
            met(s);
        }
    }

    private static void met(Shown s) {
        if (s.told) {
            return;
        }
        s.told = true;
        s.view.met();
        if (ClientPlayNetworking.canSend(Wonders.SEEN)) {
            PacketByteBuf buf = PacketByteBufs.create();
            buf.writeString(s.view.a.wonder.id, 32);
            ClientPlayNetworking.send(Wonders.SEEN, buf);
        }
    }

    /** Something has been done with it that shows it has been understood. */
    static void did(View view) {
        for (Shown s : SHOWN) {
            if (s.view == view) {
                met(s);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ drawing

    /** How much smaller all that is far off is drawn just now; what the mist of the sky is drawn with as well, so that the two pass through one another where they should. */
    public static float squeeze() {
        MinecraftClient client = MinecraftClient.getInstance();
        return Math.min(1.0F, client.options.getClampedViewDistance() * 16.0F * 4.0F * 0.94F / FARTHEST);
    }

    /** Whether there is anything great to be seen; it is drawn into the sky, with a depth of its own that is wiped away after. */
    public static boolean sky(MatrixStack matrices, Matrix4f projection, Vec3d eye, float delta) {
        boolean any = false;
        for (Shown s : SHOWN) {
            any |= s.view.a.wonder.giant && s.view.a.wonder != Wonders.Wonder.TIDE && s.view.a.wonder != Wonders.Wonder.MOON || s.view.far();
        }
        if (!any) {
            return false;
        }
        squeeze = squeeze();
        haze = DreamSky.haze();
        float[] colour = RenderSystem.getShaderFogColor().clone();
        float start = RenderSystem.getShaderFogStart(), end = RenderSystem.getShaderFogEnd();
        VertexConsumerProvider.Immediate buffers = MinecraftClient.getInstance().getBufferBuilders().getEntityVertexConsumers();
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(515);
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        matrices.push();
        matrices.scale(squeeze, squeeze, squeeze);
        DiffuseLighting.enableForLevel(matrices.peek().getPositionMatrix());
        View.Pen pen = new View.Pen(matrices, projection, buffers, eye, delta);
        for (Shown s : SHOWN) {
            s.view.sky(pen);
            buffers.draw();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
        matrices.pop();
        RenderSystem.setShaderFogStart(start);
        RenderSystem.setShaderFogEnd(end);
        RenderSystem.setShaderFogColor(colour[0], colour[1], colour[2], colour[3]);
        return true;
    }

    /** From this far to this far, things of the sky sink into its colour. */
    static void haze(float from, float to) {
        RenderSystem.setShaderFogStart(from * squeeze);
        RenderSystem.setShaderFogEnd(to * squeeze);
        RenderSystem.setShaderFogColor(haze[0], haze[1], haze[2], 1.0F);
    }

    private static void draw(WorldRenderContext context, BiConsumer<View, View.Pen> what) {
        if (SHOWN.isEmpty() || !DreamWorld.isDreamWorld(context.world())) {
            return;
        }
        VertexConsumerProvider.Immediate buffers = MinecraftClient.getInstance().getBufferBuilders().getEntityVertexConsumers();
        View.Pen pen = new View.Pen(context.matrixStack(), context.projectionMatrix(), buffers, context.camera().getPos(), context.tickDelta());
        for (Shown s : new ArrayList<>(SHOWN)) {
            what.accept(s.view, pen);
            buffers.draw();
        }
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
    }

    /** Draws someone where the matrices stand, moved by so much, without the shadow and the name. */
    static void show(LivingEntity who, double x, double y, double z, View.Pen pen, float light) {
        EntityRenderDispatcher all = MinecraftClient.getInstance().getEntityRenderDispatcher();
        all.setRenderShadows(false);
        try {
            all.render(who, x, y, z, MathHelper.lerp(pen.delta(), who.prevYaw, who.getYaw()), pen.delta(), pen.matrices(), pen.buffers(), Giants.FULL);
            pen.buffers().draw();
        } finally {
            all.setRenderShadows(true);
        }
    }

    /** For whoever stages pictures of them. */
    public static int count() {
        return SHOWN.size();
    }

    /** For whoever stages pictures: so many ticks go by for them at once. */
    public static void skip(int ticks) {
        for (Shown s : SHOWN) {
            s.view.a.data.putLong("t0", s.view.a.data.getLong("t0") - ticks);
            s.view.hurry(ticks);
        }
    }

    /** For whoever stages pictures: where the one of this name is to be looked for, or null. */
    public static Vec3d find(String id) {
        for (Shown s : SHOWN) {
            if (s.view.a.wonder.id.equals(id)) {
                return s.view.where(1.0F);
            }
        }
        return null;
    }
}
