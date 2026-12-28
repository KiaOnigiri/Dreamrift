package com.windykindy49.dreamrift.quiet.guards;

import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.guard.Mind;
import com.windykindy49.dreamrift.guard.night.Grounds;
import com.windykindy49.dreamrift.quiet.Duty;
import com.windykindy49.dreamrift.quiet.QuietThings;
import com.windykindy49.dreamrift.quiet.QuietWorld;
import com.windykindy49.dreamrift.quiet.Stripes;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.nbt.NbtCompound;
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
import net.minecraft.world.World;

/**
 * The box that sings one to sleep. It stands on the feet of a bird, keeps time with them, and has to be wound: as long as it runs, whoever comes near it nods off where they are, and whoever sleeps near it sleeps
 * the deeper. Towards the end of the spring it goes slower and slower. What it sings is no noise.
 */
public class SingerBlock extends GuardBlock {
    /** How far it is heard, and for how long one turn of the key lasts; how many turns there are in it. In blocks, and in ticks. */
    public static double HEARD = 8.0;
    public static int TURN = 700, MOST = 2800;
    /** For how long one has to listen, how long one sleeps then, and for how long after that one has had enough of it, in ticks. */
    public static int NODS = 80, SLEEPS = 90, ENOUGH = 200;
    /** How much of the depth of a sleep it gives in a second. */
    public static double GIVES = 0.4;
    private static final VoxelShape SHAPE = createCuboidShape(1.5, 0.0, 2.5, 14.5, 14.0, 13.5);

    public SingerBlock(Settings settings) {
        super(settings, SHAPE);
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new Singer(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return checkType(type, QuietThings.SINGER_IS, Singer::tick);
    }

    /** Taken up by one whose guards lose nothing it is wound as far as it was. */
    @Override
    public List<ItemStack> getDroppedStacks(BlockState state, LootContextParameterSet.Builder builder) {
        List<ItemStack> all = super.getDroppedStacks(state, builder);
        if (builder.getOptional(LootContextParameters.BLOCK_ENTITY) instanceof Singer box && box.left > 0 && Grounds.keeps(builder.getWorld(), box.owner)) {
            for (ItemStack s : all) {
                if (s.isOf(QuietThings.SINGER_ITEM)) {
                    NbtCompound n = new NbtCompound();
                    n.putInt("Left", box.left);
                    BlockItem.setBlockEntityNbt(s, QuietThings.SINGER_IS, n);
                }
            }
        }
        return all;
    }

    @Override
    public boolean hasComparatorOutput(BlockState state) {
        return true;
    }

    @Override
    public int getComparatorOutput(BlockState state, World world, BlockPos pos) {
        return world.getBlockEntity(pos) instanceof Singer s && s.left > 0 ? Math.min(15, 1 + (int)(14.0F * s.left / MOST)) : 0;
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (hand != Hand.MAIN_HAND || !(world.getBlockEntity(pos) instanceof Singer s)) {
            return ActionResult.PASS;
        }
        if (world instanceof ServerWorld w) {
            s.winds(w);
        }
        return ActionResult.success(world.isClient());
    }

    public static class Singer extends Post {
        private int left, wound;
        private final Map<Integer, Integer> hear = new HashMap<>();
        /** On the side of whoever looks: how far its drum has turned, how open its lid is, and how its key goes. */
        public float drum, drumBefore, open, openBefore, key, keyBefore;
        private boolean hushed;

        public Singer(BlockPos pos, BlockState state) {
            super(QuietThings.SINGER_IS, pos, state);
        }

        public boolean runs() {
            return this.left > 0 && !this.hushed;
        }

        /** How fast it still goes, of 1. */
        public float pace() {
            return MathHelper.clamp(0.45F + 0.55F * this.left / 420.0F, 0.45F, 1.0F);
        }

        private void winds(ServerWorld world) {
            // (one that has learnt it makes twice as much of every turn of its key)
            int more = Stripes.knows(world, this.pos) ? 2 : 1;
            if (this.left > MOST * more - 40) {
                world.playSound(null, this.pos, QuietThings.SINGER_FULL, SoundCategory.BLOCKS, 0.6F, 1.0F);
                return;
            }
            this.left = Math.min(MOST * more, this.left + TURN * more);
            this.wound = 12;
            world.playSound(null, this.pos, QuietThings.SINGER_WINDS, SoundCategory.BLOCKS, 0.7F, 0.85F + 0.3F * Math.min(1.0F, this.left / (float)MOST));
            world.addSyncedBlockEvent(this.pos, this.getCachedState().getBlock(), 1, 0);
            this.tells();
        }

        static void tick(World world, BlockPos pos, BlockState state, Singer s) {
            if (world instanceof ServerWorld w) {
                s.sings(w, state);
            } else {
                s.shows(world);
            }
        }

        private void sings(ServerWorld world, BlockState state) {
            if (this.left <= 0) {
                return;
            }
            if (world.getTime() % 10L == 0L) {
                boolean still = !this.minds(world);
                if (still != this.hushed) {
                    this.hushed = still;
                    this.tells();
                }
            }
            if (this.hushed) {
                return;
            }
            int was = this.left--;
            if (this.wound > 0) {
                this.wound--;
            }
            if (was / 187 != this.left / 187 || this.left == 0) {
                world.updateComparators(this.pos, state.getBlock());
                this.markDirty();
            }
            if (this.left == 0) {
                this.hear.clear();
                world.playSound(null, this.pos, QuietThings.SINGER_ENDS, SoundCategory.BLOCKS, 0.6F, 1.0F);
                this.tells();
                return;
            }
            // the tune is one long breath of so many bars, and is begun anew when it is out
            int bars = Math.max(1, Math.round(240.0F / this.pace()));
            if (this.at-- <= 0) {
                this.at = bars;
                world.playSound(null, this.pos, QuietThings.SINGER_SINGS, SoundCategory.RECORDS, 0.75F, this.pace());
            }
            if (this.left % 20 != 0) {
                return;
            }
            Vec3d mid = Vec3d.ofCenter(this.pos);
            if (this.left % 40 == 0) {
                world.spawnParticles(net.minecraft.particle.ParticleTypes.NOTE, mid.x + (world.random.nextDouble() - 0.5) * 0.6, mid.y + 0.7, mid.z, 0, world.random.nextDouble(), 0.0, 0.0, 1.0);
            }
            this.hear.replaceAll((id, t) -> t < 0 ? Math.min(0, t + 20) : Math.max(0, t - 6));
            this.hear.values().removeIf(t -> t == 0);
            double far = HEARD * Stripes.better(world, this.pos);
            int sleeps = (int)(SLEEPS * Stripes.grim(world, this.pos));
            for (MobEntity m : world.getEntitiesByClass(MobEntity.class, new Box(this.pos).expand(far), m -> m.isAlive() && m.squaredDistanceTo(mid) < far * far)) {
                if (Foes.monster(m)) {
                    int t = this.hear.getOrDefault(m.getId(), 0);
                    if (t < 0) {
                        continue;
                    }
                    t += 26;
                    if (t >= NODS && Mind.of(m).lull(sleeps)) {
                        t = -(sleeps + ENOUGH);
                        PlayerEntity by = world.getClosestPlayer(mid.x, mid.y, mid.z, 16.0, false);
                        com.windykindy49.dreamrift.quiet.QuietLearn.by(by, "box");
                    }
                    this.hear.put(m.getId(), t);
                } else if (m instanceof AnimalEntity a && !QuietWorld.is(world)) {
                    // beasts are calm by it: they leave off what they were at, and get well
                    a.setTarget(null);
                    a.setAttacker(null);
                    if (this.left % 100 == 0) {
                        a.heal(1.0F);
                    }
                }
            }
            Duty duty = QuietWorld.is(world) ? Duty.at(world, mid.x) : null;
            if (duty != null && duty.head().squaredDistanceTo(mid) < 14.0 * 14.0) {
                duty.soothes("box", 20, (float)GIVES);
            }
        }

        private int at;

        @Override
        public boolean onSyncedBlockEvent(int type, int data) {
            if (type == 1) {
                this.wound = 12;
                return true;
            }
            return super.onSyncedBlockEvent(type, data);
        }

        private void shows(World world) {
            this.drumBefore = this.drum;
            this.openBefore = this.open;
            this.keyBefore = this.key;
            if (this.runs()) {
                this.left--;
                this.drum += 0.11F * this.pace();
                this.key -= 0.05F * this.pace();
            }
            if (this.wound > 0) {
                this.wound--;
                this.key += 0.55F;
            }
            this.open += ((this.left > 0 ? 1.0F : 0.0F) - this.open) * 0.12F;
        }

        @Override
        public void readNbt(NbtCompound nbt) {
            super.readNbt(nbt);
            this.left = nbt.getInt("Left");
            this.hushed = nbt.getBoolean("Hushed");
        }

        @Override
        protected void writeNbt(NbtCompound nbt) {
            super.writeNbt(nbt);
            nbt.putInt("Left", this.left);
            nbt.putBoolean("Hushed", this.hushed);
        }
    }
}
