package com.windykindy49.dreamrift.entity;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.world.World;

/** A dream to gather: a mote of warm light that hangs in the air of a dream and goes to whoever walks into it. */
public class DreamMoteEntity extends Entity {
    public DreamMoteEntity(EntityType<?> type, World world) {
        super(type, world);
        this.setNoGravity(true);
        this.noClip = true;
    }

    @Override
    protected void initDataTracker() {
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            if (this.random.nextInt(5) == 0) {
                this.getWorld().addParticle(ModParticles.DREAM_DUST, this.getX() + (this.random.nextDouble() - 0.5) * 0.5, this.getY() + 0.2 + this.random.nextDouble() * 0.4,
                    this.getZ() + (this.random.nextDouble() - 0.5) * 0.5, 0.0, 0.01, 0.0);
            }
        }
    }

    @Override
    public void onPlayerCollision(PlayerEntity player) {
        if (this.isRemoved() || !(player instanceof ServerPlayerEntity sp)) {
            return;
        }
        ItemStack dream = new ItemStack(ModItems.DREAM);
        if (sp.getInventory().insertStack(dream)) {
            Dreamer d = DreamerState.of(sp);
            d.dreamsThisSleep++;
            d.bump("dreams_gathered", 1);
            com.windykindy49.dreamrift.waking.Hindrance.gathered(sp, d);
            this.getWorld().playSound(null, this.getBlockPos(), ModSounds.DREAM_COLLECT, SoundCategory.PLAYERS, 0.7F, 0.9F + this.random.nextFloat() * 0.3F);
            this.discard();
        }
    }

    @Override
    public boolean shouldSave() {
        return false;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
    }
}
