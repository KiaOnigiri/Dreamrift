package com.windykindy49.dreamrift.quiet.client;

import com.windykindy49.dreamrift.quiet.QuietGear;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/** What is worn on the head by whoever keeps a watch: the nightcap, whose tip nods as one walks, and the mask of silk. In a pocket and in the hand they are pictures, as all things are. */
final class QuietWorn implements ArmorRenderer {
    private final EntityModelLayer layer;
    private final Identifier skin;
    private ModelPart form;

    private QuietWorn(EntityModelLayer layer, String skin) {
        this.layer = layer;
        this.skin = QuietRenderers.skin(skin);
    }

    static void register() {
        EntityModelLayerRegistry.registerModelLayer(QuietRenderers.NIGHTCAP, QuietForms::nightcap);
        EntityModelLayerRegistry.registerModelLayer(QuietRenderers.SLEEP_MASK, QuietForms::sleep_mask);
        ArmorRenderer.register(new QuietWorn(QuietRenderers.NIGHTCAP, "nightcap"), QuietGear.CAP);
        ArmorRenderer.register(new QuietWorn(QuietRenderers.SLEEP_MASK, "sleep_mask"), QuietGear.MASK);
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider consumers, ItemStack stack, LivingEntity entity, EquipmentSlot slot, int light, BipedEntityModel<LivingEntity> like) {
        if (slot != EquipmentSlot.HEAD) {
            return;
        }
        if (this.form == null) {
            this.form = MinecraftClient.getInstance().getEntityModelLoader().getModelPart(this.layer);
        }
        this.form.traverse().forEach(ModelPart::resetTransform);
        if (this.form.hasChild("cap")) {
            float delta = MinecraftClient.getInstance().getTickDelta(), walks = Math.min(1.0F, entity.limbAnimator.getSpeed(delta)), step = entity.limbAnimator.getPos(delta) * 0.6662F;
            ModelPart tip = this.form.getChild("cap").getChild("cap_b");
            tip.roll += MathHelper.sin(step) * 0.10F * walks;
            tip.getChild("cap_c").pitch += MathHelper.sin(step * 2.0F + 0.8F) * 0.16F * walks + MathHelper.sin((entity.age + delta) * 0.07F) * 0.03F;
        }
        matrices.push();
        if (like.child) {
            // (as every head is on small shoulders)
            matrices.scale(0.75F, 0.75F, 0.75F);
            matrices.translate(0.0F, 1.0F, 0.0F);
        }
        like.head.rotate(matrices);
        this.form.render(matrices, ItemRenderer.getArmorGlintConsumer(consumers, RenderLayer.getArmorCutoutNoCull(this.skin), false, stack.hasGlint()), light, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
        matrices.pop();
    }
}
