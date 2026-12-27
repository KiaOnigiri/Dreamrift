package com.windykindy49.dreamrift.mixin.night;

import com.windykindy49.dreamrift.guard.night.Grounds;
import java.util.List;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Some of the guards of the night stand it when something goes off beside them. */
@Mixin(Explosion.class)
public abstract class StandsBlastMixin {
    @Shadow
    @Final
    private World world;

    @Shadow
    @Final
    private double x;

    @Shadow
    @Final
    private double y;

    @Shadow
    @Final
    private double z;

    @Shadow
    public abstract List<BlockPos> getAffectedBlocks();

    @Shadow
    public abstract boolean shouldDestroy();

    @Inject(method = "collectBlocksAndDamageEntities", at = @At("TAIL"))
    private void dreamrift$standIt(CallbackInfo ci) {
        if (this.world instanceof ServerWorld w && this.shouldDestroy() && !this.getAffectedBlocks().isEmpty()) {
            Grounds.blast(w, this.getAffectedBlocks());
        }
        // (and it is bright: no shadow that is pinned near it is left)
        if (this.world instanceof ServerWorld w) {
            com.windykindy49.dreamrift.guard.strange.Shadows.flash(w, new net.minecraft.util.math.Vec3d(this.x, this.y, this.z), 6.0);
        }
    }
}
