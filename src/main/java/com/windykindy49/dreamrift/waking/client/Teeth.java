package com.windykindy49.dreamrift.waking.client;

import com.windykindy49.dreamrift.mixin.deep.client.HeadsInvoker;
import com.windykindy49.dreamrift.waking.Beast;
import com.windykindy49.dreamrift.waking.WakingThings;
import java.util.Iterator;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.AnimalModel;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.ParrotEntityModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** The key between the teeth of whoever is a beast, as others see it, and as one sees it oneself who looks at oneself from without: held by the middle, across the mouth. */
final class Teeth<T extends LivingEntity, M extends EntityModel<T>> extends FeatureRenderer<T, M> {
    private Teeth(FeatureRendererContext<T, M> of) {
        super(of);
    }

    static void init() {
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, features, context) -> {
            if (type == EntityType.CAT || type == EntityType.WOLF || type == EntityType.PARROT || type == WakingThings.MOUSE) {
                features.register(new Teeth<>(renderer));
            }
        });
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider consumers, int light, T e, float limbAngle, float limbDistance, float delta, float age, float headYaw, float headPitch) {
        Beast.Shape shape = BeastView.shape(e);
        if (shape == null || !shape.key()) {
            return;
        }
        matrices.push();
        float size = this.mouth(matrices, shape.kind());
        if (size > 0.0F) {
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(45.0F + MathHelper.sin(limbAngle * 0.6662F) * 9.0F * limbDistance + MathHelper.sin(age * 0.09F) * 1.5F));
            matrices.scale(size, -size, -size);
            // (it is drawn from corner to corner, and is held not by the middle of the picture but by that of its shaft)
            matrices.translate(0.11F, 0.11F, 0.0F);
            MinecraftClient.getInstance().getItemRenderer().renderItem(new ItemStack(WakingThings.KEY), ModelTransformationMode.FIXED, light, OverlayTexture.DEFAULT_UV, matrices, consumers, e.getWorld(), 0);
        }
        matrices.pop();
    }

    /** Goes to where the mouth is, as the head is held just now; says how large the key is there, or nothing if there is no head. */
    private float mouth(MatrixStack matrices, Beast.Kind kind) {
        M model = this.getContextModel();
        if (model instanceof MouseModel mouse) {
            mouse.mouth(matrices);
            return 0.62F;
        }
        ModelPart head = null;
        if (model instanceof AnimalModel<?> a) {
            Iterator<ModelPart> heads = ((HeadsInvoker)a).dreamrift$heads().iterator();
            head = heads.hasNext() ? heads.next() : null;
        } else if (model instanceof ParrotEntityModel b && b.getPart().hasChild("head")) {
            head = b.getPart().getChild("head");
        }
        if (head == null) {
            return 0.0F;
        }
        head.rotate(matrices);
        switch (kind) {
            case DOG -> matrices.translate(1.0F / 16.0F, 2.1F / 16.0F, -4.6F / 16.0F);
            case PARROT -> matrices.translate(0.0F, 0.1F / 16.0F, -2.7F / 16.0F);
            default -> matrices.translate(0.0F, 1.5F / 16.0F, -3.7F / 16.0F);
        }
        return kind == Beast.Kind.PARROT ? 0.32F : 0.42F;
    }
}
