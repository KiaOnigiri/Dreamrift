package com.windykindy49.dreamrift.waking;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** A mask on its way through the air. */
public class WakingFaceEntity extends ThrownItemEntity {
    public WakingFaceEntity(EntityType<? extends WakingFaceEntity> type, World world) {
        super(type, world);
    }

    WakingFaceEntity(World world, LivingEntity by) {
        super(WakingThings.FACE_ENTITY, by, world);
    }

    @Override
    protected Item getDefaultItem() {
        return WakingThings.FACE;
    }

    @Override
    protected void onCollision(HitResult hit) {
        super.onCollision(hit);
        if (this.getWorld() instanceof ServerWorld world && !this.isRemoved()) {
            ItemStack mask = this.getStack().copy();
            Vec3d at = foot(world, hit.getPos().subtract(this.getVelocity().normalize().multiply(0.35)));
            if (this.getOwner() instanceof ServerPlayerEntity p && p.getWorld() == world) {
                SecondFace.stand(p, world, at, mask);
            } else {
                if (this.getOwner() instanceof ServerPlayerEntity p) {
                    WakingData.of(p).remove("faceOut");
                }
                this.dropStack(mask);
            }
            this.discard();
        }
    }

    /** Where his feet are to be: on the ground under the spot it struck, with room for all of him. */
    private static Vec3d foot(ServerWorld world, Vec3d at) {
        BlockPos p = BlockPos.ofFloored(at);
        for (int up = 0; up < 2 && !world.getBlockState(p).getCollisionShape(world, p).isEmpty(); up++) {
            p = p.up();
        }
        for (int down = 0; down < 12 && world.getBlockState(p.down()).getCollisionShape(world, p.down()).isEmpty(); down++) {
            p = p.down();
        }
        double top = world.getBlockState(p.down()).getCollisionShape(world, p.down()).isEmpty() ? 1.0 : world.getBlockState(p.down()).getCollisionShape(world, p.down()).getMax(net.minecraft.util.math.Direction.Axis.Y);
        return new Vec3d(p.getX() + 0.5, p.getY() - 1 + top, p.getZ() + 0.5);
    }

    /** It is not lost where nothing is under it. */
    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient() && !this.isRemoved() && (this.age > 200 || this.getY() < this.getWorld().getBottomY() - 20) && this.getOwner() instanceof ServerPlayerEntity p) {
            WakingData.of(p).remove("faceOut");
            p.getInventory().offerOrDrop(this.getStack().copy());
            this.discard();
        }
    }
}
