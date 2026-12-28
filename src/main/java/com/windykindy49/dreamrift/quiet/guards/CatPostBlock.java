package com.windykindy49.dreamrift.quiet.guards;

import com.windykindy49.dreamrift.quiet.QuietThings;
import java.util.UUID;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.CatEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.World;

/**
 * The cushion of whoever is on duty. A cat of one's own that is shown it goes on duty there: it sits up straight by night with its tail about its paws, and sees to whatever flies and creeps. Take the cushion away
 * and it is the cat it was. On an island, where no cat has come along, one is dreamt that looks like the last one had.
 */
public class CatPostBlock extends GuardBlock {
    private static final VoxelShape SHAPE = createCuboidShape(2.0, 0.0, 2.0, 14.0, 4.0, 14.0);

    public CatPostBlock(Settings settings) {
        super(settings, SHAPE);
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new Cushion(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return world.isClient() ? null : checkType(type, QuietThings.CAT_POST_IS, Cushion::tick);
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (hand != Hand.MAIN_HAND || !(world.getBlockEntity(pos) instanceof Cushion c) || c.taken()) {
            return ActionResult.PASS;
        }
        if (world instanceof ServerWorld w) {
            CatEntity best = null;
            for (CatEntity cat : w.getEntitiesByClass(CatEntity.class, new net.minecraft.util.math.Box(pos).expand(12.0), e -> e.isAlive() && !(e instanceof WatchCatEntity) && e.isOwner(player) && !e.isBaby())) {
                if (best == null || cat.squaredDistanceTo(Vec3d.ofCenter(pos)) < best.squaredDistanceTo(Vec3d.ofCenter(pos))) {
                    best = cat;
                }
            }
            if (best == null) {
                world.playSound(null, pos, QuietThings.TUCK, SoundCategory.BLOCKS, 0.5F, 1.4F);
                return ActionResult.CONSUME;
            }
            c.takes(w, best, player);
        }
        return ActionResult.success(world.isClient());
    }

    public static class Cushion extends Post {
        /** The cat itself, as it was when it went on duty; and the one that does the work. */
        private NbtCompound cat;
        private UUID works;
        private int away;

        public Cushion(BlockPos pos, BlockState state) {
            super(QuietThings.CAT_POST_IS, pos, state);
        }

        boolean taken() {
            return this.cat != null;
        }

        /** What of it one sees. */
        private static NbtCompound looks(NbtCompound all) {
            NbtCompound n = new NbtCompound();
            for (String key : new String[]{"variant", "CollarColor", "CustomName", "Owner"}) {
                if (all.contains(key)) {
                    n.put(key, all.get(key));
                }
            }
            return n;
        }

        private void takes(ServerWorld world, CatEntity who, PlayerEntity by) {
            com.windykindy49.dreamrift.quiet.QuietLearn.by(by, "watch_cat");
            NbtCompound n = new NbtCompound();
            who.detachLeash(true, true);
            who.stopRiding();
            if (!who.saveSelfNbt(n)) {
                return;
            }
            Vec3d at = who.getPos();
            float yaw = who.getYaw();
            this.cat = n;
            this.owner = GuardBlock.dreamt(world) ? null : by.getUuid();
            if (by instanceof net.minecraft.server.network.ServerPlayerEntity p) {
                com.windykindy49.dreamrift.quiet.Quiet.cat(p, looks(n));
            }
            who.discard();
            this.comes(world, at, yaw);
            this.enters(world);
            world.playSound(null, this.pos, SoundEvents.ENTITY_CAT_PURREOW, SoundCategory.NEUTRAL, 0.8F, 1.0F);
            this.markDirty();
        }

        private void comes(ServerWorld world, Vec3d at, float yaw) {
            WatchCatEntity w = QuietThings.WATCH_CAT.create(world);
            if (w == null) {
                return;
            }
            w.readCustomDataFromNbt(looks(this.cat));
            if (this.cat.contains("CustomName", NbtElement.STRING_TYPE)) {
                w.setCustomName(net.minecraft.text.Text.Serializer.fromJson(this.cat.getString("CustomName")));
            }
            w.refreshPositionAndAngles(at.x, at.y, at.z, yaw, 0.0F);
            w.post(this.pos);
            if (world.spawnEntity(w)) {
                this.works = w.getUuid();
                this.markDirty();
            }
        }

        static void tick(World world, BlockPos pos, BlockState state, Cushion c) {
            if (!(world instanceof ServerWorld w) || (w.getTime() + pos.asLong()) % 20L != 0L) {
                return;
            }
            if (c.cat == null && GuardBlock.dreamt(w)) {
                // here one is dreamt of
                PlayerEntity by = w.getClosestPlayer(pos.getX(), pos.getY(), pos.getZ(), 32.0, false);
                if (by instanceof net.minecraft.server.network.ServerPlayerEntity p) {
                    c.cat = com.windykindy49.dreamrift.quiet.Quiet.cat(p);
                    c.away = 0;
                }
            }
            if (c.cat == null) {
                return;
            }
            Entity e = c.works == null ? null : w.getEntity(c.works);
            if (e != null && e.isAlive()) {
                c.away = 0;
                return;
            }
            // (somebody has frightened it, or it is with a piece of the world that was put away: in a while it is back)
            if (c.away-- <= 0) {
                c.away = 10;
                c.comes(w, Vec3d.ofBottomCenter(pos).add(0.0, 0.25, 0.0), state.get(FACING).asRotation());
            }
        }

        /** Whether this is the one that does the work here. */
        boolean knows(Entity who) {
            return who.getUuid().equals(this.works);
        }

        boolean onDuty(ServerWorld world) {
            return this.minds(world);
        }

        @Override
        protected void leaves(ServerWorld world) {
            Entity e = this.works == null ? null : world.getEntity(this.works);
            Vec3d at = e == null ? Vec3d.ofBottomCenter(this.pos) : e.getPos();
            if (e != null) {
                e.discard();
            }
            if (this.cat != null && !GuardBlock.dreamt(world) && !this.cat.getString("id").isEmpty()) {
                Entity own = EntityType.loadEntityWithPassengers(this.cat.copy(), world, x -> {
                    x.refreshPositionAndAngles(at.x, at.y, at.z, x.getYaw(), x.getPitch());
                    return x;
                });
                if (own != null) {
                    world.spawnEntity(own);
                }
            }
            this.cat = null;
        }

        @Override
        public void readNbt(NbtCompound nbt) {
            super.readNbt(nbt);
            this.cat = nbt.contains("Cat", NbtElement.COMPOUND_TYPE) ? nbt.getCompound("Cat") : null;
            this.works = nbt.containsUuid("Works") ? nbt.getUuid("Works") : null;
        }

        @Override
        protected void writeNbt(NbtCompound nbt) {
            super.writeNbt(nbt);
            if (this.cat != null) {
                nbt.put("Cat", this.cat);
            }
            if (this.works != null) {
                nbt.putUuid("Works", this.works);
            }
        }

        /** (the one that does the work here does not do it there) */
        @Override
        public void dreamt(NbtCompound kept) {
            kept.remove("Works");
        }

        @Override
        public NbtCompound toInitialChunkDataNbt() {
            // (whose it is and what it was is nobody's business but the server's)
            return new NbtCompound();
        }
    }
}
