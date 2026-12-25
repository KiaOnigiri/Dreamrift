package com.windykindy49.dreamrift.waking.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.waking.WakingMouseEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

final class MouseRenderer extends MobEntityRenderer<WakingMouseEntity, MouseModel> {
    static final Identifier FUR = Dreamrift.id("textures/entity/waking_mouse.png");

    MouseRenderer(EntityRendererFactory.Context context) {
        super(context, new MouseModel(context.getPart(MouseModel.LAYER)), 0.16F);
    }

    @Override
    public Identifier getTexture(WakingMouseEntity entity) {
        return FUR;
    }
}
