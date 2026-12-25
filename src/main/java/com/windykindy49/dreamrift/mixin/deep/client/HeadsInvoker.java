package com.windykindy49.dreamrift.mixin.deep.client;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.AnimalModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** What of an animal is its head: that is where its face is. */
@Mixin(AnimalModel.class)
public interface HeadsInvoker {
    @Invoker("getHeadParts")
    Iterable<ModelPart> dreamrift$heads();
}
