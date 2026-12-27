package com.windykindy49.dreamrift.quiet.guards;

import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.quiet.QuietThings;
import com.windykindy49.dreamrift.quiet.Stripes;
import com.windykindy49.dreamrift.quiet.entity.MosquitoEntity;
import com.windykindy49.dreamrift.quiet.entity.PillowShotEntity;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.World;

/**
 * The pillow thrower: two bedposts, a pair of braces, and a spoon between them. It lays a pillow in by itself, takes aim, and lets go; where the pillow comes down it bursts, and whoever flies is brought down by
 * the feathers. It makes no more noise than a pillow does. And somebody who climbs on to it is thrown on to the roof, if that is what they want.
 */
public class ThrowerBlock extends GuardBlock {
    /** How near and how far it throws, and how long it takes to lay in the next, in ticks. */
    public static double NEAR = 3.0, FAR = 18.0;
    public static int LOADS = 58;
    private static final VoxelShape SHAPE = VoxelShapes.union(createCuboidShape(2.0, 0.0, 2.0, 14.0, 7.0, 14.0), createCuboidShape(2.0, 7.0, 5.0, 14.0, 16.0, 11.0));

    public ThrowerBlock(Settings settings) {
        super(settings, SHAPE);
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new Thrower(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return checkType(type, QuietThings.THROWER_IS, Thrower::tick);
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (hand != Hand.MAIN_HAND || !player.getMainHandStack().isEmpty() || player.isSneaking() || !(world.getBlockEntity(pos) instanceof Thrower t)) {
            return ActionResult.PASS;
        }
        if (player instanceof ServerPlayerEntity p) {
            return t.flings((ServerWorld)world, p) ? ActionResult.SUCCESS : ActionResult.CONSUME;
        }
        return ActionResult.SUCCESS;
    }

    public static class Thrower extends Post {
        /** Whether the second of two is on its way. */
        private boolean again;
        private int load = LOADS;
        private int aims;
        /** Whom it aims at, by the number they have in this world; and on the side of whoever looks, how it is turned and tilted, and how long ago it has let go. */
        private int whom = -1;
        public float yaw, yawBefore, tilt, tiltBefore;
        public int since = 100;
        private boolean set;

        public Thrower(BlockPos pos, BlockState state) {
            super(QuietThings.THROWER_IS, pos, state);
        }

        private Vec3d muzzle() {
            return Vec3d.ofBottomCenter(this.pos).add(0.0, 1.35, 0.0);
        }

        static void tick(World world, BlockPos pos, BlockState state, Thrower t) {
            if (world instanceof ServerWorld w) {
                t.works(w);
            } else {
                t.shows(world, state);
            }
        }

        private void works(ServerWorld world) {
            if (this.load > 0) {
                this.load--;
            }
            if ((world.getTime() + this.pos.asLong()) % 6L == 0L) {
                LivingEntity best = this.minds(world) ? this.finds(world) : null;
                int now = best == null ? -1 : best.getId();
                if (now != this.whom) {
                    this.whom = now;
                    this.aims = 0;
                    this.tells();
                }
            }
            if (this.whom < 0 || this.load > 0) {
                return;
            }
            // it takes a moment to turn round
            if (++this.aims < 12 || !(world.getEntityById(this.whom) instanceof LivingEntity e) || !e.isAlive()) {
                return;
            }
            Vec3d from = this.muzzle(), at = e.getPos().add(0.0, e.getHeight() * 0.4, 0.0);
            double t = MathHelper.clamp(at.distanceTo(from) / 0.95, 7.0, 26.0);
            // to where they will be by then
            Vec3d way = new Vec3d(e.getX() - e.lastRenderX, e.getY() - e.lastRenderY, e.getZ() - e.lastRenderZ);
            // (one that has learnt it has a second one ready when the first is hardly out of the spoon)
            this.again = !this.again && Stripes.knows(world, this.pos);
            PillowShotEntity.shot(world, from, at.add(MathHelper.clamp(way.x * t, -4.0, 4.0), MathHelper.clamp(way.y * t * 0.5, -2.0, 2.0), MathHelper.clamp(way.z * t, -4.0, 4.0))).harder(Stripes.grim(world, this.pos));
            this.fires(world);
            if (this.again) {
                this.load = 9;
            }
        }

        private void fires(ServerWorld world) {
            this.load = LOADS;
            this.aims = 0;
            world.addSyncedBlockEvent(this.pos, this.getCachedState().getBlock(), 1, 0);
            world.playSound(null, this.pos, QuietThings.TWANGS, SoundCategory.BLOCKS, 0.7F, 0.95F + world.random.nextFloat() * 0.1F);
        }

        /** The nearest of them; but whoever flies comes first, for nobody else gets at those. */
        private LivingEntity finds(ServerWorld world) {
            Vec3d from = this.muzzle();
            LivingEntity best = null;
            double least = Double.MAX_VALUE, most = FAR * Stripes.better(world, this.pos);
            List<LivingEntity> all = world.getEntitiesByClass(LivingEntity.class, new Box(this.pos).expand(most), e -> e.isAlive() && Foes.monster(e));
            for (LivingEntity e : all) {
                double far = Math.sqrt(e.squaredDistanceTo(from));
                if (far < NEAR || far > most || !this.sees(world, from, e)) {
                    continue;
                }
                double score = far - (e instanceof MosquitoEntity || !e.isOnGround() ? 9.0 : 0.0) - (Foes.marked(e) ? 4.0 : 0.0);
                if (score < least) {
                    least = score;
                    best = e;
                }
            }
            return best;
        }

        private boolean sees(ServerWorld world, Vec3d from, LivingEntity e) {
            // (on an island walls are nothing to it, as they are nothing to them)
            return !e.isInvisible() && (com.windykindy49.dreamrift.quiet.QuietWorld.is(world) || world.raycast(new net.minecraft.world.RaycastContext(from, e.getEyePos(), net.minecraft.world.RaycastContext.ShapeType.COLLIDER, net.minecraft.world.RaycastContext.FluidHandling.NONE, e))
                .getType() == net.minecraft.util.hit.HitResult.Type.MISS);
        }

        /** Somebody has sat down in the spoon: up they go, the way they look, and come down as softly as down does. */
        private boolean flings(ServerWorld world, ServerPlayerEntity p) {
            if (this.load > LOADS - 14 || p.squaredDistanceTo(Vec3d.ofCenter(this.pos)) > 16.0) {
                return false;
            }
            float yaw = p.getYaw() * 0.017453292F;
            p.stopRiding();
            Vec3d at = this.muzzle();
            p.teleport(at.x, at.y - 0.2, at.z);
            p.setVelocity(-MathHelper.sin(yaw) * 0.62, 1.18, MathHelper.cos(yaw) * 0.62);
            com.windykindy49.dreamrift.quiet.QuietLearn.by(p, "roof");
            p.velocityModified = true;
            p.fallDistance = 0.0F;
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 90, 0, false, false, false));
            this.fires(world);
            world.spawnParticles(QuietThings.FEATHER, at.x, at.y, at.z, 14, 0.3, 0.2, 0.3, 0.08);
            return true;
        }

        @Override
        public boolean onSyncedBlockEvent(int type, int data) {
            if (type == 1) {
                this.since = 0;
                return true;
            }
            return super.onSyncedBlockEvent(type, data);
        }

        private void shows(World world, BlockState state) {
            this.since++;
            this.yawBefore = this.yaw;
            this.tiltBefore = this.tilt;
            float rest = state.get(FACING).asRotation();
            if (!this.set) {
                this.set = true;
                this.yaw = this.yawBefore = rest;
            }
            Entity e = this.whom < 0 ? null : world.getEntityById(this.whom);
            float to = rest, up = 0.0F;
            if (e != null) {
                Vec3d off = e.getPos().subtract(this.muzzle());
                to = (float)(MathHelper.atan2(off.z, off.x) * 57.2957795) - 90.0F;
                up = MathHelper.clamp((float)off.horizontalLength() * 1.6F, 0.0F, 26.0F);
            }
            this.yaw += MathHelper.clamp(MathHelper.wrapDegrees(to - this.yaw), -9.0F, 9.0F);
            this.tilt += (up - this.tilt) * 0.2F;
        }

        @Override
        public void readNbt(NbtCompound nbt) {
            super.readNbt(nbt);
            this.whom = nbt.contains("Whom") ? nbt.getInt("Whom") : -1;
        }

        @Override
        public NbtCompound toInitialChunkDataNbt() {
            NbtCompound n = super.toInitialChunkDataNbt();
            n.putInt("Whom", this.whom);
            return n;
        }
    }
}
