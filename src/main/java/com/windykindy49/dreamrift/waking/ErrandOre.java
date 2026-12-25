package com.windykindy49.dreamrift.waking;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.tag.convention.v1.ConventionalItemTags;
import net.minecraft.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.block.entity.BlastFurnaceBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.AbstractCookingRecipe;
import net.minecraft.recipe.RecipeType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.WorldChunk;

/** The ore: he takes it out of the chests, puts it into the furnaces with the coal he was given, and takes out what has come of it. The furnaces burn no faster for him than for anybody. */
final class ErrandOre extends Errand.Work {
    private static final int INPUT = 0, FUEL = 1, OUTPUT = 2;

    /** A furnace he has seen to. */
    private static final class Fire {
        final BlockPos at;
        /** Whether what is in it he has put there. */
        boolean his;

        Fire(BlockPos at) {
            this.at = at;
        }
    }

    private final List<Fire> fires = new ArrayList<>();
    private final Map<Item, Integer> made = Errand.counts();
    private boolean ore, noOre;
    private int inside;

    ErrandOre(Errand e) {
        super(e);
    }

    @Override
    boolean look(ServerWorld world) {
        int far = Errand.CHESTS;
        for (int cx = this.e.bed.getX() - far >> 4; cx <= this.e.bed.getX() + far >> 4; cx++) {
            for (int cz = this.e.bed.getZ() - far >> 4; cz <= this.e.bed.getZ() + far >> 4; cz++) {
                WorldChunk chunk = world.getChunkManager().getWorldChunk(cx, cz);
                if (chunk == null) {
                    continue;
                }
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    BlockPos at = be.getPos();
                    if ((be instanceof FurnaceBlockEntity || be instanceof BlastFurnaceBlockEntity) && Math.abs(at.getX() - this.e.bed.getX()) <= far && Math.abs(at.getZ() - this.e.bed.getZ()) <= far
                        && Math.abs(at.getY() - this.e.bed.getY()) <= 6 && this.e.may(world, at) && this.e.own(at) && !be.createNbt().contains("Lock") && idle((AbstractFurnaceBlockEntity)be) && !hopper(world, at)) {
                        this.fires.add(new Fire(at.toImmutable()));
                    }
                }
            }
        }
        this.fires.sort(Comparator.comparingDouble((Fire f) -> f.at.getSquaredDistance(this.e.bed)));
        for (BlockPos at : this.e.boxes(world)) {
            this.ore |= this.ore(world, Errand.inside(world, at)) >= 0;
        }
        return true;
    }

    private static boolean hopper(ServerWorld world, BlockPos at) {
        for (net.minecraft.util.math.Direction side : net.minecraft.util.math.Direction.values()) {
            if (world.getBlockState(at.offset(side)).getBlock() instanceof net.minecraft.block.HopperBlock) {
                return true;
            }
        }
        return false;
    }

    /** Nobody else's work is in it. */
    private static boolean idle(AbstractFurnaceBlockEntity f) {
        return f.getStack(INPUT).isEmpty() && f.getStack(OUTPUT).isEmpty();
    }

    /** What comes of it, if it is something dug out of the ground; or null. */
    private static ItemStack smelted(ServerWorld world, ItemStack stack) {
        if (stack.isEmpty() || !(stack.isIn(ConventionalItemTags.RAW_ORES) || stack.isIn(ConventionalItemTags.ORES) || stack.isOf(Items.RAW_IRON) || stack.isOf(Items.RAW_GOLD) || stack.isOf(Items.RAW_COPPER)
            || stack.isOf(Items.ANCIENT_DEBRIS))) {
            return null;
        }
        AbstractCookingRecipe r = world.getRecipeManager().getFirstMatch(RecipeType.SMELTING, new SimpleInventory(stack.copyWithCount(1)), world).orElse(null);
        return r == null ? null : r.getOutput(world.getRegistryManager());
    }

    private static int ore(ServerWorld world, Inventory box) {
        for (int i = 0; box != null && i < box.size(); i++) {
            if (smelted(world, box.getStack(i)) != null) {
                return i;
            }
        }
        return -1;
    }

    /** How many one piece of what he was given sees through the fire. */
    private int by() {
        return Math.max(1, AbstractFurnaceBlockEntity.createFuelTimeMap().getOrDefault(this.e.thing().getItem(), 0) / AbstractFurnaceBlockEntity.DEFAULT_COOK_TIME);
    }

    private static AbstractFurnaceBlockEntity furnace(ServerWorld world, BlockPos at) {
        return world.getBlockEntity(at) instanceof AbstractFurnaceBlockEntity f && !(f instanceof net.minecraft.block.entity.SmokerBlockEntity) ? f : null;
    }

    /** Whether it has done what it had to do, or can do no more. */
    private static boolean burnt(ServerWorld world, AbstractFurnaceBlockEntity f) {
        boolean lit = world.getBlockState(f.getPos()).getOrEmpty(net.minecraft.block.AbstractFurnaceBlock.LIT).orElse(false);
        return f.getStack(INPUT).isEmpty() || !lit && !AbstractFurnaceBlockEntity.canUseAsFuel(f.getStack(FUEL));
    }

    @Override
    boolean waits() {
        return this.fires.stream().anyMatch(f -> f.his);
    }

    @Override
    Errand.Step next(WakingDoubleEntity self, ServerWorld world) {
        this.fires.removeIf(f -> furnace(world, f.at) == null);
        for (Fire f : this.fires) {
            if (f.his && burnt(world, furnace(world, f.at))) {
                return this.at(f, 12, () -> this.empty(self, world, f));
            }
        }
        Fire free = null;
        for (Fire f : this.fires) {
            free = free == null && !f.his && idle(furnace(world, f.at)) ? f : free;
        }
        if (free == null) {
            return null;
        }
        Fire into = free;
        for (int i = 0; i < this.e.bag.size(); i++) {
            if (smelted(world, this.e.bag.getStack(i)) != null && !this.e.thing().isEmpty()) {
                return this.at(into, 14, () -> this.load(world, into));
            }
        }
        if (this.e.thing().isEmpty() || this.noOre) {
            return null;
        }
        for (BlockPos at : this.e.boxes(world)) {
            if (ore(world, Errand.inside(world, at)) >= 0) {
                return new Errand.Step(2.4, 16) {
                    @Override
                    Vec3d at() {
                        return Vec3d.ofCenter(at);
                    }

                    @Override
                    void act(WakingDoubleEntity self, ServerWorld world) {
                        Inventory box = Errand.inside(world, at);
                        int i = ore(world, box);
                        self.swing();
                        ErrandOre.this.e.open(world, at);
                        if (i >= 0) {
                            // no more than there is coal for
                            int most = ErrandOre.this.e.thing().getCount() * ErrandOre.this.by();
                            ItemStack kind = box.getStack(i).copy();
                            int want = Math.min(kind.getMaxCount(), most);
                            for (int k = i; k < box.size() && want > 0; k++) {
                                if (ItemStack.canCombine(kind, box.getStack(k))) {
                                    ItemStack part = box.removeStack(k, want);
                                    want -= part.getCount();
                                    ErrandOre.this.e.pocket(self, world, part);
                                }
                            }
                            box.markDirty();
                        }
                    }

                    @Override
                    void missed() {
                        ErrandOre.this.noOre = true;
                    }
                };
            }
        }
        this.noOre = true;
        return null;
    }

    private Errand.Step at(Fire f, int takes, Runnable does) {
        return new Errand.Step(2.4, takes) {
            @Override
            Vec3d at() {
                return Vec3d.ofCenter(f.at);
            }

            @Override
            void act(WakingDoubleEntity self, ServerWorld world) {
                if (furnace(world, f.at) != null) {
                    self.swing();
                    does.run();
                }
            }

            @Override
            void missed() {
                ErrandOre.this.fires.remove(f);
            }
        };
    }

    private void load(ServerWorld world, Fire into) {
        AbstractFurnaceBlockEntity f = furnace(world, into.at);
        if (!idle(f)) {
            return;
        }
        for (int i = 0; i < this.e.bag.size(); i++) {
            ItemStack ore = this.e.bag.getStack(i);
            if (smelted(world, ore) == null) {
                continue;
            }
            ItemStack coal = this.e.thing(), in = f.getStack(FUEL);
            boolean own = in.isEmpty() || ItemStack.canCombine(in, coal);
            int have = in.isEmpty() ? 0 : in.getCount(), need = (ore.getCount() + this.by() - 1) / this.by(), more = own ? Math.min(coal.getCount(), Math.max(0, need - have)) : 0;
            if (more > 0) {
                f.setStack(FUEL, coal.copyWithCount(have + more));
                this.e.use(more);
            }
            if (f.getStack(FUEL).isEmpty()) {
                return;
            }
            f.setStack(INPUT, ore.copy());
            this.e.bag.setStack(i, ItemStack.EMPTY);
            f.markDirty();
            into.his = true;
            Doings.sound(world, into.at, SoundEvents.BLOCK_FURNACE_FIRE_CRACKLE, SoundCategory.BLOCKS, 0.6F, 1.0F);
            return;
        }
    }

    /** Out with what has come of it, and with what has not. */
    private void empty(WakingDoubleEntity self, ServerWorld world, Fire f) {
        AbstractFurnaceBlockEntity furnace = furnace(world, f.at);
        f.his = false;
        for (int slot : new int[]{OUTPUT, INPUT}) {
            ItemStack out = furnace.removeStack(slot);
            if (!out.isEmpty()) {
                if (slot == OUTPUT) {
                    this.made.merge(out.getItem(), out.getCount(), Integer::sum);
                }
                this.e.pocket(self, world, out);
            }
        }
        furnace.markDirty();
    }

    @Override
    void ends(WakingDoubleEntity self, ServerWorld world) {
        for (Fire f : this.fires) {
            AbstractFurnaceBlockEntity furnace = f.his ? furnace(world, f.at) : null;
            if (furnace != null) {
                // what is done goes into the chest; what is still in the fire stays there
                ItemStack out = furnace.removeStack(OUTPUT);
                if (!out.isEmpty()) {
                    this.made.merge(out.getItem(), out.getCount(), Integer::sum);
                    this.e.pocket(self, world, out);
                }
                this.inside += furnace.getStack(INPUT).getCount();
                furnace.markDirty();
            }
        }
    }

    @Override
    boolean did() {
        return !this.made.isEmpty();
    }

    @Override
    void tell(List<Text> lines) {
        if (!this.made.isEmpty()) {
            lines.add(Text.translatable("note.dreamrift.ore.done", Errand.list(this.made)));
        } else if (this.fires.isEmpty() && !this.waits()) {
            lines.add(Text.translatable("note.dreamrift.ore.no_fire"));
        } else if (!this.ore) {
            lines.add(Text.translatable("note.dreamrift.ore.none"));
        }
        if (this.inside > 0) {
            lines.add(Text.translatable("note.dreamrift.ore.left", this.inside));
        }
        ItemStack coal = this.e.thing();
        if (this.ore && coal.isEmpty()) {
            lines.add(Text.translatable("note.dreamrift.ore.no_coal"));
        } else if (!coal.isEmpty() && !this.made.isEmpty()) {
            lines.add(Text.translatable("note.dreamrift.left_over", coal.getName(), coal.getCount()));
        }
    }

    int made() {
        return this.made.values().stream().mapToInt(n -> n).sum();
    }
}
