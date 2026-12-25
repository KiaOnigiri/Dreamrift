package com.windykindy49.dreamrift.mixin.bed;

import com.windykindy49.dreamrift.bed.Lost;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A thing that lies in the world knows whose it was, so that they can find it again under a bed once it is gone. */
@Mixin(ItemEntity.class)
public abstract class LostMixin extends Entity implements Lost.Whose {
    @Unique
    private UUID dreamrift$whose;

    private LostMixin(EntityType<?> type, World world) {
        super(type, world);
    }

    @Override
    public UUID dreamrift$whose() {
        return this.dreamrift$whose;
    }

    @Override
    public void dreamrift$whose(UUID who) {
        this.dreamrift$whose = who;
    }

    @Inject(method = "damage", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/ItemEntity;discard()V"))
    private void dreamrift$burnt(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        Lost.burnt((ItemEntity)(Object)this);
    }

    @Override
    protected void tickInVoid() {
        Lost.gone((ItemEntity)(Object)this);
        super.tickInVoid();
    }

    @Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
    private void dreamrift$writes(NbtCompound nbt, CallbackInfo ci) {
        if (this.dreamrift$whose != null) {
            nbt.putUuid("dreamrift_whose", this.dreamrift$whose);
        }
    }

    @Inject(method = "readCustomDataFromNbt", at = @At("TAIL"))
    private void dreamrift$reads(NbtCompound nbt, CallbackInfo ci) {
        this.dreamrift$whose = nbt.containsUuid("dreamrift_whose") ? nbt.getUuid("dreamrift_whose") : null;
    }
}
