package com.windykindy49.dreamrift.mixin.client.seam;

import com.windykindy49.dreamrift.client.seam.Seam;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Whoever has just come to still has their head on the pillow, though the game has set them on their feet beside the bed. */
@Mixin(Camera.class)
public abstract class LyingEyeMixin {
    @Shadow
    public abstract Vec3d getPos();

    @Shadow
    protected abstract void setPos(double x, double y, double z);

    @Inject(method = "update", at = @At("TAIL"))
    private void dreamrift$lies(BlockView area, Entity focused, boolean third, boolean inverse, float delta, CallbackInfo ci) {
        if (!third && focused == MinecraftClient.getInstance().player) {
            Vec3d at = Seam.eye(this.getPos(), delta);
            if (at != null) {
                this.setPos(at.x, at.y, at.z);
            }
        }
    }
}
