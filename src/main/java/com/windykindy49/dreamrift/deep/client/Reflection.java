package com.windykindy49.dreamrift.deep.client;

import com.windykindy49.dreamrift.deep.client.model.SuitModel;
import com.windykindy49.dreamrift.deep.entity.BellEntity;
import com.windykindy49.dreamrift.deep.item.DeepItems;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderPhase;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

/**
 * One's own face in the pane one sits before: hardly there while the water is bright, clear over the dark. Once one has forgotten who one is, it is somebody
 * else who sits behind the glass; and wherever one turns one's head, that one goes on looking at one.
 */
final class Reflection {
    /** How far from the middle of the bell its panes stand, and which pane each seat looks to. */
    private static final double PANE = 25.5 / 16.0;
    private static final float[] SEATS = {0.0F, 90.0F, -90.0F, 180.0F};
    private static final Map<Identifier, RenderLayer> LAYERS = new HashMap<>();
    private static final EquipmentSlot[] WORN = {EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.CHEST, EquipmentSlot.HEAD};
    private static PlayerEntityModel<LivingEntity> wide, slim;
    private static SuitModel suit;

    private Reflection() {
    }

    /** Light that lies on glass: it hides nothing that is behind it. */
    private abstract static class Shine extends RenderLayer {
        private Shine() {
            super("deep_shine", VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL, VertexFormat.DrawMode.QUADS, 1536, false, true, () -> {
            }, () -> {
            });
        }

        static RenderLayer of(Identifier skin) {
            return RenderLayer.of("dreamrift_deep_shine", VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL, VertexFormat.DrawMode.QUADS, 1536, false, true, MultiPhaseParameters.builder().program(ENTITY_TRANSLUCENT_EMISSIVE_PROGRAM)
                .texture(new RenderPhase.Texture(skin, false, false)).transparency(TRANSLUCENT_TRANSPARENCY).cull(ENABLE_CULLING).writeMaskState(COLOR_MASK).overlay(ENABLE_OVERLAY_COLOR).build(false));
        }
    }

    /** Drawn from the feet of the bell, with the world's own north. */
    static void draw(BellEntity bell, float delta, MatrixStack matrices, VertexConsumerProvider to) {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        if (player == null || client.getCameraEntity() != player || !client.options.getPerspective().isFirstPerson() || player.getVehicle() != bell || player.isSpectator()) {
            return;
        }
        int seat = Math.min(3, bell.getPassengerList().indexOf(player));
        float pane = bell.getYaw() + SEATS[Math.max(0, seat)];
        double a = Math.toRadians(pane);
        Vec3d out = new Vec3d(-Math.sin(a), 0.0, Math.cos(a)), at = player.getLerpedPos(delta).subtract(bell.getLerpedPos(delta));
        double off = at.dotProduct(out);
        if (off > PANE - 0.2) {
            return;
        }
        float gone = Forgetting.self();
        boolean stranger = gone > 0.5F;
        float strong = 0.04F + 0.09F * MathHelper.clamp(DeepClient.depth / 240.0F, 0.0F, 1.0F);
        strong *= stranger ? 1.0F + 1.7F * (gone - 0.5F) * 2.0F : 1.0F;
        // what looks one way before a mirror looks the other way in it
        float body = 2.0F * pane + 180.0F - MathHelper.lerpAngleDegrees(delta, player.prevBodyYaw, player.bodyYaw), head = 2.0F * pane + 180.0F - MathHelper.lerpAngleDegrees(delta, player.prevHeadYaw, player.headYaw),
            pitch = MathHelper.lerp(delta, player.prevPitch, player.getPitch());
        if (stranger) {
            body = pane + 180.0F;
            head = pane + 180.0F;
            pitch = 0.0F;
        }
        PlayerEntityModel<LivingEntity> model = model(client, !stranger && player.getModel().equals("slim"));
        model.setVisible(true);
        model.child = false;
        model.riding = true;
        model.sneaking = false;
        model.handSwingProgress = 0.0F;
        model.setAngles(player, 0.0F, 0.0F, player.age + delta, MathHelper.clamp(MathHelper.wrapDegrees(head - body), -85.0F, 85.0F), pitch);
        if (stranger) {
            model.head.roll = 0.12F;
            model.hat.copyTransform(model.head);
        }
        Vec3d there = at.add(out.multiply(2.0 * (PANE - off)));
        matrices.push();
        matrices.translate(there.x, there.y, there.z);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - body));
        matrices.scale(-0.9375F, -0.9375F, 0.9375F);
        matrices.translate(0.0F, -1.501F, 0.0F);
        model.render(matrices, to.getBuffer(layer(stranger ? PhotoLab.STRANGER : player.getSkinTexture())), 0xF000F0, OverlayTexture.DEFAULT_UV, 0.82F, 0.93F, 1.0F, strong);
        if (!stranger) {
            for (EquipmentSlot slot : WORN) {
                if (player.getEquippedStack(slot).getItem() instanceof DeepItems.Suit) {
                    if (suit == null) {
                        suit = new SuitModel(client.getEntityModelLoader().getModelPart(SuitModel.LAYER));
                    }
                    model.copyBipedStateTo(suit);
                    suit.only(slot);
                    suit.render(matrices, to.getBuffer(layer(DeepClient.picture("models/armor/deep_suit"))), 0xF000F0, OverlayTexture.DEFAULT_UV, 0.82F, 0.93F, 1.0F, strong);
                }
            }
        }
        matrices.pop();
    }

    private static RenderLayer layer(Identifier skin) {
        return LAYERS.computeIfAbsent(skin, Shine::of);
    }

    private static PlayerEntityModel<LivingEntity> model(MinecraftClient client, boolean thin) {
        if (wide == null) {
            wide = new PlayerEntityModel<>(client.getEntityModelLoader().getModelPart(EntityModelLayers.PLAYER), false);
            slim = new PlayerEntityModel<>(client.getEntityModelLoader().getModelPart(EntityModelLayers.PLAYER_SLIM), true);
        }
        return thin ? slim : wide;
    }
}
