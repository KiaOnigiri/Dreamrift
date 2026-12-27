package com.windykindy49.dreamrift.quiet.client;

import com.windykindy49.dreamrift.quiet.Restless;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.VillagerEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.model.VillagerResemblingModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.util.Identifier;

/** Who has slept badly has rings under their eyes, and who has slept well has rosy cheeks: one sees it on them in the street. */
final class Rings {
    private static final Identifier BADLY = QuietRenderers.skin("rings_villager"), WELL = QuietRenderers.skin("rosy_villager");
    private static final Map<Integer, Integer> HOW = new HashMap<>();

    private Rings() {
    }

    static void init() {
        ClientPlayNetworking.registerGlobalReceiver(Restless.TELLS, (client, handler, buf, sender) -> {
            int id = buf.readVarInt(), how = buf.readByte();
            client.execute(() -> {
                if (how == 0) {
                    HOW.remove(id);
                } else {
                    HOW.put(id, how);
                }
            });
        });
        ClientEntityEvents.ENTITY_UNLOAD.register((e, world) -> HOW.remove(e.getId()));
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof VillagerEntityRenderer v) {
                helper.register(new Face(v));
            }
        });
    }

    private static final class Face extends FeatureRenderer<VillagerEntity, VillagerResemblingModel<VillagerEntity>> {
        Face(VillagerEntityRenderer context) {
            super(context);
        }

        @Override
        public void render(MatrixStack matrices, VertexConsumerProvider consumers, int light, VillagerEntity e, float limbAngle, float limbDistance, float delta, float t, float headYaw, float headPitch) {
            Integer how = HOW.get(e.getId());
            if (how == null || e.isInvisible()) {
                return;
            }
            VillagerResemblingModel<VillagerEntity> m = this.getContextModel();
            m.getPart().render(matrices, consumers.getBuffer(RenderLayer.getEntityTranslucent(how == 1 ? BADLY : WELL)), light, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
        }
    }
}
