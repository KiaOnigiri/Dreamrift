package com.windykindy49.dreamrift.mixin.dev;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.windykindy49.dreamrift.DevTrial;
import java.util.function.Consumer;
import net.minecraft.entity.Entity;
import net.minecraft.registry.Registries;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Only in the self-test: a creature that throws in its tick is put out and written down while everything is being tried; the server lives on. */
@Mixin(World.class)
public class TrialEntityMixin {
    @WrapOperation(method = "tickEntity", at = @At(value = "INVOKE", target = "Ljava/util/function/Consumer;accept(Ljava/lang/Object;)V"))
    private void dreamrift$trial(Consumer<Object> how, Object entity, Operation<Void> original) {
        try {
            original.call(how, entity);
        } catch (RuntimeException | Error e) {
            Entity it = (Entity)entity;
            if (!DevTrial.caught("tick of " + Registries.ENTITY_TYPE.getId(it.getType()) + " in " + it.getWorld().getRegistryKey().getValue(), e)) {
                throw e;
            }
            if (!it.isPlayer()) {
                it.discard();
            }
        }
    }
}
