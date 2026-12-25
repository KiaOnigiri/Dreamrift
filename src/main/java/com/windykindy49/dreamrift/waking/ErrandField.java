package com.windykindy49.dreamrift.waking;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.block.AttachedStemBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.CocoaBlock;
import net.minecraft.block.CropBlock;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.block.GourdBlock;
import net.minecraft.block.NetherWartBlock;
import net.minecraft.block.SweetBerryBushBlock;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.WorldEvents;
import net.minecraft.world.chunk.WorldChunk;

/** The field: he cuts what is ripe, puts back into the ground a seed of each, and sows what lies bare. */
final class ErrandField extends Errand.Work {
    private static final int COLUMNS = 60, UP = 5;
    private final Set<BlockPos> ripe = new LinkedHashSet<>();
    /** Where there is nothing in the ground, and what stood there, if that is known. */
    private final Map<BlockPos, Item> bare = new HashMap<>();
    private final Map<Item, Integer> cut = Errand.counts();
    private int column, sown, beds, others;
    /** Where he has looked for seed and found none. */
    private boolean noSeed;

    ErrandField(Errand e) {
        super(e);
    }

    @Override
    boolean look(ServerWorld world) {
        int wide = 2 * Errand.REACH + 1;
        BlockPos.Mutable q = new BlockPos.Mutable();
        for (int n = 0; n < COLUMNS && this.column < wide * wide; n++, this.column++) {
            int x = this.e.bed.getX() - Errand.REACH + this.column % wide, z = this.e.bed.getZ() - Errand.REACH + this.column / wide;
            WorldChunk chunk = world.getChunkManager().getWorldChunk(x >> 4, z >> 4);
            for (int y = this.e.bed.getY() - UP; chunk != null && y <= this.e.bed.getY() + UP; y++) {
                BlockState st = chunk.getBlockState(q.set(x, y, z));
                if (ripe(world, q, st)) {
                    if (this.e.tended(q)) {
                        this.ripe.add(q.toImmutable());
                    } else {
                        this.others++;
                    }
                } else if (st.getBlock() instanceof FarmlandBlock && chunk.getBlockState(q.set(x, y + 1, z)).isAir() && this.e.tended(q)) {
                    this.bare.put(q.toImmutable(), Items.AIR);
                }
            }
        }
        this.beds = this.ripe.size() + this.bare.size();
        return this.column >= wide * wide;
    }

    static boolean crop(BlockState st) {
        return st.getBlock() instanceof CropBlock || st.getBlock() instanceof NetherWartBlock || st.getBlock() instanceof CocoaBlock || st.getBlock() instanceof GourdBlock || st.getBlock() instanceof SweetBerryBushBlock;
    }

    static boolean ripe(ServerWorld world, BlockPos at, BlockState st) {
        Block b = st.getBlock();
        if (b instanceof GourdBlock gourd) {
            // only what has grown there, not what somebody has set down
            for (Direction to : Direction.Type.HORIZONTAL) {
                BlockState stem = world.getBlockState(at.offset(to));
                if (stem.isOf(gourd.getAttachedStem()) && stem.get(AttachedStemBlock.FACING) == to.getOpposite()) {
                    return true;
                }
            }
            return false;
        }
        return b instanceof CropBlock crop ? crop.isMature(st) : b instanceof NetherWartBlock ? st.get(NetherWartBlock.AGE) == 3 : b instanceof CocoaBlock ? st.get(CocoaBlock.AGE) == 2
            : b instanceof SweetBerryBushBlock && st.get(SweetBerryBushBlock.AGE) == 3;
    }

    private static BlockState young(BlockState st) {
        return st.getBlock() instanceof CropBlock crop ? crop.withAge(0) : st.getBlock() instanceof NetherWartBlock ? st.with(NetherWartBlock.AGE, 0) : st.with(CocoaBlock.AGE, 0);
    }

    /** What grows out of this when it is put into tilled earth; null if nothing does. */
    static CropBlock grows(Item seed) {
        return seed instanceof BlockItem b && b.getBlock() instanceof CropBlock crop ? crop : null;
    }

    private static BlockPos nearest(Iterable<BlockPos> of, Vec3d to) {
        BlockPos best = null;
        double least = 1.0E12;
        for (BlockPos p : of) {
            double far = p.getSquaredDistance(to);
            if (far < least) {
                least = far;
                best = p;
            }
        }
        return best;
    }

    @Override
    Errand.Step next(WakingDoubleEntity self, ServerWorld world) {
        this.ripe.removeIf(p -> !this.e.may(world, p));
        this.bare.keySet().removeIf(p -> !this.e.may(world, p) || !world.getBlockState(p).isAir());
        BlockPos crop = nearest(this.ripe, self.getPos());
        if (crop != null) {
            return new Errand.Step(2.6, 9) {
                @Override
                Vec3d at() {
                    return ripe(world, crop, world.getBlockState(crop)) ? Vec3d.ofCenter(crop) : gone();
                }

                private Vec3d gone() {
                    ErrandField.this.ripe.remove(crop);
                    return null;
                }

                @Override
                void act(WakingDoubleEntity self, ServerWorld world) {
                    ErrandField.this.ripe.remove(crop);
                    self.swing();
                    ErrandField.this.cut(self, world, crop);
                }

                @Override
                void missed() {
                    ErrandField.this.ripe.remove(crop);
                }
            };
        }
        BlockPos bed = null;
        double least = 1.0E12;
        for (Map.Entry<BlockPos, Item> b : this.bare.entrySet()) {
            double far = b.getKey().getSquaredDistance(self.getPos());
            if (far < least && this.seed(world, b.getKey(), b.getValue()) != null) {
                least = far;
                bed = b.getKey();
            }
        }
        if (bed != null) {
            return this.sow(bed);
        }
        return this.bare.isEmpty() || this.noSeed ? null : this.fetch(world);
    }

    private void cut(WakingDoubleEntity self, ServerWorld world, BlockPos at) {
        BlockState st = world.getBlockState(at);
        if (st.getBlock() instanceof SweetBerryBushBlock) {
            this.took(self, world, new ItemStack(Items.SWEET_BERRIES, 2 + world.random.nextInt(2)));
            world.setBlockState(at, st.with(SweetBerryBushBlock.AGE, 1), Block.NOTIFY_LISTENERS);
            Doings.sound(world, at, SoundEvents.BLOCK_SWEET_BERRY_BUSH_PICK_BERRIES, SoundCategory.BLOCKS, 1.0F, 0.8F + world.random.nextFloat() * 0.4F);
            return;
        }
        List<ItemStack> gave = new ArrayList<>(Block.getDroppedStacks(st, world, at, null, self, this.e.thing()));
        if (st.getBlock() instanceof GourdBlock) {
            world.breakBlock(at, false, self);
        } else {
            // of what it gave one goes back into the ground
            Item seed = st.getBlock().getPickStack(world, at, st).getItem();
            boolean sown = false;
            for (ItemStack stack : gave) {
                if (!sown && stack.isOf(seed) && !stack.isEmpty()) {
                    stack.decrement(1);
                    sown = true;
                }
            }
            sown |= this.e.one(seed);
            world.syncWorldEvent(null, WorldEvents.BLOCK_BROKEN, at, Block.getRawIdFromState(st));
            if (sown) {
                world.setBlockState(at, young(st), Block.NOTIFY_ALL);
                this.sown++;
            } else {
                world.removeBlock(at, false);
                if (st.getBlock() instanceof CropBlock) {
                    this.bare.put(at, seed);
                }
            }
        }
        gave.forEach(stack -> this.took(self, world, stack));
        this.e.wear(world.random.nextInt(4) == 0 ? 1 : 0);
    }

    private void took(WakingDoubleEntity self, ServerWorld world, ItemStack stack) {
        if (!stack.isEmpty()) {
            this.cut.merge(stack.getItem(), stack.getCount(), Integer::sum);
            this.e.pocket(self, world, stack);
        }
    }

    /** What he would put into the ground here, of what he has on him: what stood there, or what stands beside it, or whatever he has most of. */
    private Item seed(ServerWorld world, BlockPos at, Item was) {
        if (was != Items.AIR && this.e.holds(was) > 0) {
            return was;
        }
        for (Direction to : Direction.Type.HORIZONTAL) {
            BlockState by = world.getBlockState(at.offset(to));
            if (by.getBlock() instanceof CropBlock) {
                Item seed = by.getBlock().getPickStack(world, at.offset(to), by).getItem();
                if (grows(seed) != null && this.e.holds(seed) > 0) {
                    return seed;
                }
            }
        }
        Item best = null;
        for (int i = 0; i < this.e.bag.size(); i++) {
            Item item = this.e.bag.getStack(i).getItem();
            if (grows(item) != null && (best == null || this.e.holds(item) > this.e.holds(best))) {
                best = item;
            }
        }
        return best;
    }

    private Errand.Step sow(BlockPos bed) {
        return new Errand.Step(2.6, 8) {
            @Override
            Vec3d at() {
                return Vec3d.ofBottomCenter(bed);
            }

            @Override
            void act(WakingDoubleEntity self, ServerWorld world) {
                Item seed = ErrandField.this.seed(world, bed, ErrandField.this.bare.getOrDefault(bed, Items.AIR));
                ErrandField.this.bare.remove(bed);
                CropBlock crop = seed == null ? null : grows(seed);
                if (crop != null && world.getBlockState(bed).isAir() && crop.getDefaultState().canPlaceAt(world, bed) && ErrandField.this.e.one(seed)) {
                    self.swing();
                    world.setBlockState(bed, crop.getDefaultState(), Block.NOTIFY_ALL);
                    Doings.sound(world, bed, SoundEvents.ITEM_CROP_PLANT, SoundCategory.BLOCKS, 1.0F, 1.0F);
                    ErrandField.this.sown++;
                }
            }

            @Override
            void missed() {
                ErrandField.this.bare.remove(bed);
            }
        };
    }

    /** There are beds yet and nothing to sow: there may be seed in a chest. */
    private Errand.Step fetch(ServerWorld world) {
        for (BlockPos at : this.e.boxes(world)) {
            Inventory box = Errand.inside(world, at);
            for (int i = 0; i < box.size(); i++) {
                if (grows(box.getStack(i).getItem()) != null) {
                    return new Errand.Step(2.4, 14) {
                        @Override
                        Vec3d at() {
                            return Vec3d.ofCenter(at);
                        }

                        @Override
                        void act(WakingDoubleEntity self, ServerWorld world) {
                            self.swing();
                            ErrandField.this.e.open(world, at);
                            ErrandField.this.take(self, world, Errand.inside(world, at));
                        }

                        @Override
                        void missed() {
                            ErrandField.this.noSeed = true;
                        }
                    };
                }
            }
        }
        this.noSeed = true;
        return null;
    }

    /** Seed for as many beds as lie bare, of the kind there is most of. */
    private void take(WakingDoubleEntity self, ServerWorld world, Inventory box) {
        Item most = null;
        for (int i = 0; box != null && i < box.size(); i++) {
            Item item = box.getStack(i).getItem();
            // what one eats is not thrown into the ground where there is something else to throw
            if (grows(item) != null && (most == null || most.isFood() && !item.isFood() || most.isFood() == item.isFood() && box.count(item) > box.count(most))) {
                most = item;
            }
        }
        int want = Math.min(this.bare.size(), 128);
        for (int i = 0; most != null && i < box.size() && want > 0; i++) {
            if (box.getStack(i).isOf(most)) {
                ItemStack part = box.removeStack(i, want);
                want -= part.getCount();
                this.e.pocket(self, world, part);
            }
        }
        if (box != null) {
            box.markDirty();
        }
    }

    @Override
    boolean did() {
        return this.sown > 0 || !this.cut.isEmpty();
    }

    @Override
    void tell(List<Text> lines) {
        if (this.beds == 0) {
            lines.add(Text.translatable(this.others > 0 ? "note.dreamrift.field.others" : "note.dreamrift.field.none"));
            return;
        }
        if (!this.cut.isEmpty()) {
            lines.add(Text.translatable("note.dreamrift.field.cut", Errand.list(this.cut)));
        }
        if (this.sown > 0) {
            lines.add(Text.translatable("note.dreamrift.field.sown", this.sown));
        }
        if (!this.ripe.isEmpty()) {
            lines.add(Text.translatable("note.dreamrift.field.left", this.ripe.size()));
        }
        if (!this.bare.isEmpty()) {
            lines.add(Text.translatable("note.dreamrift.field.bare", this.bare.size()));
        }
    }

    int sown() {
        return this.sown;
    }
}
