package com.windykindy49.dreamrift.waking;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.block.BlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootTables;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.WorldChunk;

/** The rod: he stands at the nearest water that is wide enough and casts, half as often as one would oneself. What bites is what bites there; treasure is not among it. */
public final class ErrandRod extends Errand.Work {
    /** How long he waits for a bite, in ticks: at least, and by how much longer at most. */
    static int WAIT = 300, LONGER = 600;
    private static final int COLUMNS = 80;
    private final Set<BlockPos> water = new HashSet<>();
    private List<BlockPos> wide;
    private final Map<Item, Integer> caught = Errand.counts();
    private int column, tried;
    /** Where he stands, and where the float lies. */
    private Vec3d stand;
    private BlockPos into;

    ErrandRod(Errand e) {
        super(e);
    }

    @Override
    boolean look(ServerWorld world) {
        int side = 2 * Errand.REACH + 1;
        BlockPos.Mutable q = new BlockPos.Mutable();
        for (int n = 0; n < COLUMNS && this.column < side * side; n++, this.column++) {
            int x = this.e.bed.getX() - Errand.REACH + this.column % side, z = this.e.bed.getZ() - Errand.REACH + this.column / side;
            WorldChunk chunk = world.getChunkManager().getWorldChunk(x >> 4, z >> 4);
            for (int y = this.e.bed.getY() + 3; chunk != null && y >= this.e.bed.getY() - 10; y--) {
                FluidState f = chunk.getFluidState(q.set(x, y, z));
                if (f.isOf(Fluids.WATER) && chunk.getBlockState(q.set(x, y + 1, z)).isAir()) {
                    this.water.add(new BlockPos(x, y, z));
                    break;
                }
            }
        }
        if (this.column < side * side) {
            return false;
        }
        if (this.wide == null) {
            this.wide = new ArrayList<>();
            for (BlockPos p : this.water) {
                int about = 0;
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        about += this.water.contains(p.add(dx, 0, dz)) ? 1 : 0;
                    }
                }
                if (about >= 7) {
                    this.wide.add(p);
                }
            }
            this.wide.sort(Comparator.comparingDouble(p -> p.getSquaredDistance(this.e.bed)));
        }
        for (int n = 0; n < 6 && this.tried < this.wide.size() && this.tried < 240; n++, this.tried++) {
            BlockPos p = this.wide.get(this.tried);
            Vec3d at = this.shore(world, p);
            if (at != null) {
                this.stand = at;
                this.into = p;
                return true;
            }
        }
        return this.tried >= this.wide.size() || this.tried >= 240;
    }

    /** Dry ground two to six blocks from there with nothing in between. */
    private Vec3d shore(ServerWorld world, BlockPos water) {
        Vec3d best = null, over = Vec3d.ofCenter(water).add(0.0, 0.6, 0.0);
        double least = 1.0E9;
        for (BlockPos q : BlockPos.iterate(water.add(-5, 0, -5), water.add(5, 3, 5))) {
            Vec3d there = Vec3d.ofBottomCenter(q);
            double far = there.subtract(over).multiply(1.0, 0.0, 1.0).length(), home = Math.sqrt(q.getSquaredDistance(this.e.bed));
            if (far >= 2.4 && far <= 6.0 && home + Math.abs(far - 4.0) * 0.5 < least && Guard.stands(world, q.toImmutable()) && Guard.clear(world, there.add(0.0, 1.5, 0.0), over, this.e.player())) {
                least = home + Math.abs(far - 4.0) * 0.5;
                best = there;
            }
        }
        return best;
    }

    @Override
    boolean waits() {
        return this.stand != null;
    }

    @Override
    Errand.Step next(WakingDoubleEntity self, ServerWorld world) {
        if (this.stand == null) {
            return null;
        }
        if (self.squaredDistanceTo(this.stand) > 1.0) {
            self.casts(null);
            return new Errand.Step(0.7, 12) {
                @Override
                Vec3d at() {
                    return ErrandRod.this.stand;
                }

                @Override
                void act(WakingDoubleEntity self, ServerWorld world) {
                }

                @Override
                void missed() {
                    ErrandRod.this.stand = null;
                }
            };
        }
        ItemStack rod = this.e.thing();
        boolean out = self.casting() != null;
        int wait = out ? 24 : Math.max(100, WAIT + world.random.nextInt(LONGER) - 100 * EnchantmentHelper.getLure(rod));
        return new Errand.Step(9.0, wait) {
            @Override
            Vec3d at() {
                return Vec3d.ofCenter(ErrandRod.this.into).add(0.0, 0.5, 0.0);
            }

            @Override
            void act(WakingDoubleEntity self, ServerWorld world) {
                self.swing();
                if (!out) {
                    self.casts(ErrandRod.this.into);
                    world.playSound(null, self.getX(), self.getY(), self.getZ(), SoundEvents.ENTITY_FISHING_BOBBER_THROW, SoundCategory.NEUTRAL, 0.5F, 0.4F / (world.random.nextFloat() * 0.4F + 0.8F));
                } else {
                    self.casts(null);
                    world.playSound(null, self.getX(), self.getY(), self.getZ(), SoundEvents.ENTITY_FISHING_BOBBER_RETRIEVE, SoundCategory.NEUTRAL, 1.0F, 0.4F / (world.random.nextFloat() * 0.4F + 0.8F));
                    ErrandRod.this.bites(self, world);
                }
            }
        };
    }

    private void bites(WakingDoubleEntity self, ServerWorld world) {
        BlockState st = world.getBlockState(this.into);
        if (!st.getFluidState().isOf(Fluids.WATER)) {
            this.stand = null;
            return;
        }
        ItemStack rod = this.e.thing();
        Vec3d at = Vec3d.ofCenter(this.into);
        Doings.sound(world, this.into, SoundEvents.ENTITY_FISHING_BOBBER_SPLASH, SoundCategory.NEUTRAL, 0.25F, 1.0F);
        world.spawnParticles(net.minecraft.particle.ParticleTypes.FISHING, at.x, at.y + 0.5, at.z, 6, 0.15, 0.0, 0.15, 0.1);
        LootContextParameterSet set = new LootContextParameterSet.Builder(world).add(LootContextParameters.ORIGIN, at).add(LootContextParameters.TOOL, rod).add(LootContextParameters.THIS_ENTITY, self)
            .luck(EnchantmentHelper.getLuckOfTheSea(rod)).build(LootContextTypes.FISHING);
        for (ItemStack stack : world.getServer().getLootManager().getLootTable(LootTables.FISHING_GAMEPLAY).generateLoot(set)) {
            if (!stack.isEmpty()) {
                this.caught.merge(stack.getItem(), stack.getCount(), Integer::sum);
                this.e.pocket(self, world, stack);
            }
        }
        this.e.wear(1);
    }

    @Override
    boolean did() {
        return !this.caught.isEmpty();
    }

    @Override
    void tell(List<Text> lines) {
        if (this.into == null) {
            lines.add(Text.translatable("note.dreamrift.rod.none"));
        } else if (this.caught.isEmpty()) {
            lines.add(Text.translatable("note.dreamrift.rod.nothing"));
        } else {
            lines.add(Text.translatable("note.dreamrift.rod.caught", Errand.list(this.caught)));
        }
    }

    int caught() {
        return this.caught.values().stream().mapToInt(n -> n).sum();
    }

    Vec3d stands() {
        return this.stand;
    }
}
