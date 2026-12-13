package com.windykindy49.dreamrift.core;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** The walk of a sleeper: no thought in it, only a heading that changes now and then. It opens wooden doors, turns from walls and from drops it would not survive. */
public final class SleepWalk {
    /** Heading in degrees and ticks until the next change of mind, per walker. */
    private static final Map<Entity, float[]> STATE = new WeakHashMap<>();
    public static final double BODY_SPEED = 0.055, MOB_SPEED = 0.04;

    private SleepWalk() {
    }

    private static float[] state(Entity e) {
        return STATE.computeIfAbsent(e, k -> new float[]{e.getYaw(), 0.0F, 0.0F});
    }

    /** The heading for this tick: towards {@code goal} if there is one, else wherever the sleeper happens to be going. */
    private static float heading(Entity e, Vec3d goal) {
        float[] st = state(e);
        if (goal != null) {
            double dx = goal.x - e.getX(), dz = goal.z - e.getZ();
            if (dx * dx + dz * dz > 0.5 && st[2] <= 0.0F) {
                st[0] = (float)(MathHelper.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
            }
        } else if (--st[1] <= 0.0F) {
            st[0] += (e.getWorld().random.nextFloat() - 0.5F) * 140.0F;
            st[1] = 60 + e.getWorld().random.nextInt(100);
        }
        if (st[2] > 0.0F) {
            st[2]--;
        }
        return st[0];
    }

    /** What stands in the way: opens a wooden door, or turns the walker aside. Returns true when the walker should hop. */
    private static boolean blocked(Entity e, float yaw) {
        World world = e.getWorld();
        float[] st = state(e);
        Vec3d dir = new Vec3d(-MathHelper.sin(yaw * 0.017453292F), 0.0, MathHelper.cos(yaw * 0.017453292F));
        BlockPos ahead = BlockPos.ofFloored(e.getX() + dir.x * 0.8, e.getY() + 0.2, e.getZ() + dir.z * 0.8);
        for (BlockPos p : new BlockPos[]{ahead, ahead.up(), e.getBlockPos(), e.getBlockPos().up()}) {
            BlockState s = world.getBlockState(p);
            if (s.getBlock() instanceof DoorBlock && s.isIn(BlockTags.WOODEN_DOORS)) {
                if (!s.get(DoorBlock.OPEN)) {
                    ((DoorBlock)s.getBlock()).setOpen(e, world, s, p, true);
                }
                return false;
            }
        }
        boolean low = !world.getBlockState(ahead).getCollisionShape(world, ahead).isEmpty();
        boolean high = !world.getBlockState(ahead.up()).getCollisionShape(world, ahead.up()).isEmpty()
            || !world.getBlockState(ahead.up(2)).getCollisionShape(world, ahead.up(2)).isEmpty();
        if (low && !high) {
            return true;
        }
        st[0] += 70.0F + world.random.nextFloat() * 80.0F;
        st[2] = 30.0F;
        return false;
    }

    /** Whether the ground ahead falls away further than a sleeper should step. */
    private static boolean drop(Entity e, float yaw) {
        World world = e.getWorld();
        BlockPos ahead = BlockPos.ofFloored(e.getX() - MathHelper.sin(yaw * 0.017453292F) * 1.1, e.getY() - 0.1, e.getZ() + MathHelper.cos(yaw * 0.017453292F) * 1.1);
        for (int i = 0; i <= 3; i++) {
            if (!world.getBlockState(ahead.down(i)).getCollisionShape(world, ahead.down(i)).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    /** One tick of walking for a body that is not a living thing: it carries its own weight here. */
    public static void stepBody(Entity e, Vec3d goal) {
        float yaw = heading(e, goal);
        float[] st = state(e);
        double vy = e.getVelocity().y - 0.08;
        if (e.isOnGround()) {
            vy = -0.08;
            if (drop(e, yaw)) {
                st[0] += 90.0F + e.getWorld().random.nextFloat() * 90.0F;
                st[2] = 30.0F;
                yaw = st[0];
            }
            if (e.horizontalCollision && blocked(e, yaw)) {
                vy = 0.42;
            }
        }
        boolean arrived = goal != null && goal.squaredDistanceTo(e.getX(), goal.y, e.getZ()) < 0.6;
        double sp = arrived ? 0.0 : BODY_SPEED;
        e.setYaw(yaw);
        e.move(MovementType.SELF, new Vec3d(-MathHelper.sin(yaw * 0.017453292F) * sp, vy, MathHelper.cos(yaw * 0.017453292F) * sp));
        e.setVelocity(0.0, vy * 0.98, 0.0);
        if (e.age % 14 == 0 && e.isOnGround() && !arrived) {
            e.getWorld().playSound(null, e.getBlockPos(), SoundEvents.BLOCK_WOOL_STEP, SoundCategory.PLAYERS, 0.25F, 0.8F);
        }
    }

    /** One tick of walking for a sleeping creature: its own body does the falling and the hopping. */
    public static void stepMob(MobEntity mob) {
        float yaw = heading(mob, null);
        float[] st = state(mob);
        if (mob.isOnGround()) {
            if (drop(mob, yaw)) {
                st[0] += 90.0F + mob.getRandom().nextFloat() * 90.0F;
                st[2] = 30.0F;
                yaw = st[0];
            }
            if (mob.horizontalCollision) {
                mob.setJumping(blocked(mob, yaw));
            } else {
                mob.setJumping(false);
            }
        }
        mob.setYaw(yaw);
        mob.bodyYaw = yaw;
        mob.headYaw = yaw;
        mob.move(MovementType.SELF, new Vec3d(-MathHelper.sin(yaw * 0.017453292F) * MOB_SPEED, 0.0, MathHelper.cos(yaw * 0.017453292F) * MOB_SPEED));
    }
}
