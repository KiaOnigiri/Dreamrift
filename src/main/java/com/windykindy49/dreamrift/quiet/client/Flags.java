package com.windykindy49.dreamrift.quiet.client;

import com.windykindy49.dreamrift.quiet.Stripes;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

/** The small flags at the feet of those who have stood guard for many a night: a stripe for the third, for the seventh and for the fifteenth, and blue or red for how they go about it since. */
final class Flags {
    private static final Identifier[] SKINS = new Identifier[5];
    private static final Map<BlockPos, Integer> ALL = new HashMap<>();
    private static ModelPart flag;

    static {
        for (int i = 0; i < 5; i++) {
            SKINS[i] = QuietRenderers.skin("flag_" + i);
        }
    }

    private Flags() {
    }

    static void init() {
        ClientPlayNetworking.registerGlobalReceiver(Stripes.FLAGS, (client, handler, buf, sender) -> {
            Map<BlockPos, Integer> all = new HashMap<>();
            for (int n = buf.readVarInt(); n > 0; n--) {
                all.put(BlockPos.fromLong(buf.readLong()), (int)buf.readUnsignedByte());
            }
            client.execute(() -> {
                ALL.clear();
                ALL.putAll(all);
            });
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(ALL::clear));
        WorldRenderEvents.AFTER_ENTITIES.register(Flags::draw);
    }

    private static void draw(WorldRenderContext context) {
        ClientWorld world = context.world();
        VertexConsumerProvider consumers = context.consumers();
        if (ALL.isEmpty() || world == null || consumers == null) {
            return;
        }
        if (flag == null) {
            flag = MinecraftClient.getInstance().getEntityModelLoader().getModelPart(QuietRenderers.FLAG);
        }
        Vec3d eye = context.camera().getPos();
        MatrixStack matrices = context.matrixStack();
        float t = world.getTime() % 24000L + context.tickDelta();
        ALL.forEach((pos, how) -> {
            int stripes = how & 3, road = how >> 2 & 3;
            Direction d = Direction.fromHorizontal(how >> 4 & 3);
            Vec3d at = Vec3d.ofBottomCenter(pos).subtract(eye);
            if (at.lengthSquared() > 1600.0 || stripes == 0) {
                return;
            }
            matrices.push();
            matrices.translate(at.x, at.y, at.z);
            // at the right hand of whoever stands there, and a little before them; it stirs, though there is no wind
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-d.asRotation()));
            matrices.translate(-0.40F, 0.0F, 0.42F);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F + MathHelper.sin(t * 0.05F + pos.asLong() % 7) * 6.0F));
            matrices.scale(-1.0F, -1.0F, 1.0F);
            matrices.translate(0.0F, -1.501F, 0.0F);
            flag.render(matrices, consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(SKINS[stripes < 3 || road == 0 ? stripes - 1 : 2 + road])), WorldRenderer.getLightmapCoordinates(world, pos), OverlayTexture.DEFAULT_UV);
            matrices.pop();
        });
    }
}
