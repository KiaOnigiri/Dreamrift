package com.windykindy49.dreamrift.entity;

import com.windykindy49.dreamrift.plane.Rapids;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModItems;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.item.Item;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * A raft of sleep wood. It is a boat for the streams of the plane: on dense light it glides as a boat does on water, and the stream
 * carries it besides. On anything else it drags like a boat on dry land. It takes one.
 */
public class RaftEntity extends BoatEntity {
    /** How much of a stream's push a raft takes: it hardly drags, so a little goes a long way. */
    public static double CARRIED = 0.3;

    public RaftEntity(EntityType<? extends RaftEntity> type, World world) {
        super(type, world);
    }

    private boolean onStream() {
        BlockPos under = BlockPos.ofFloored(this.getX(), this.getY() - 0.2, this.getZ());
        return this.getWorld().getBlockState(under).isOf(ModBlocks.DREAM_GLAZE) || this.getWorld().getBlockState(under).isOf(ModBlocks.MOON_BRIDGE);
    }

    @Override
    public float getNearbySlipperiness() {
        return this.onStream() ? 0.9F : Math.min(super.getNearbySlipperiness(), 0.6F);
    }

    @Override
    public void tick() {
        // where the plane rises and falls a stream has steps a block high in it: a raft rides up one as it rides over a ripple
        if (com.windykindy49.dreamrift.plane.PlaneField.relief && this.getStepHeight() < 1.0F) {
            this.setStepHeight(1.0F);
        }
        super.tick();
        if (!this.getWorld().isClient() && this.getFirstPassenger() instanceof ServerPlayerEntity rider) {
            Rapids.riding(rider, this);
        }
        if (!this.getWorld().isClient() && this.age % 20 == 0 && this.random.nextInt(this.hasPassengers() ? 5 : 14) == 0) {
            this.playSound(com.windykindy49.dreamrift.registry.ModSounds.RAFT_CREAK, 0.5F, 0.9F + this.random.nextFloat() * 0.2F);
        }
    }

    /** One sits on it, not in it. */
    @Override
    public double getMountedHeightOffset() {
        return 0.25;
    }

    @Override
    protected int getMaxPassengers() {
        return 1;
    }

    @Override
    public Item asItem() {
        return ModItems.RAFT;
    }

    /** It does not break up on landing: there is nowhere on the plane to fall from but into the void. */
    @Override
    protected void fall(double heightDifference, boolean onGround, BlockState state, BlockPos landedPosition) {
        this.fallDistance = 0.0F;
    }

    @Override
    protected net.minecraft.sound.SoundEvent getPaddleSoundEvent() {
        return com.windykindy49.dreamrift.registry.ModSounds.RAFT_DIP;
    }
}
