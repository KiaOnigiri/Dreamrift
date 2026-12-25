package com.windykindy49.dreamrift.waking;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** The chests: what is of one kind and lies in several is brought together in the one that has most of it, and then each chest is set in order within. */
final class ErrandChests extends Errand.Work {
    /** Where each kind of thing belongs. */
    private final Map<Item, BlockPos> home = new HashMap<>();
    private final List<BlockPos> toGather = new ArrayList<>(), toOrder = new ArrayList<>();
    private int found, moved, ordered;

    ErrandChests(Errand e) {
        super(e);
    }

    @Override
    ItemStack holds() {
        return ItemStack.EMPTY;
    }

    @Override
    boolean look(ServerWorld world) {
        List<BlockPos> boxes = this.e.boxes(world);
        this.found = boxes.size();
        Map<Item, Integer> most = new HashMap<>();
        for (BlockPos at : boxes) {
            Inventory box = Errand.inside(world, at);
            Map<Item, Integer> here = new HashMap<>();
            for (int i = 0; i < box.size(); i++) {
                if (!box.getStack(i).isEmpty()) {
                    here.merge(box.getStack(i).getItem(), box.getStack(i).getCount(), Integer::sum);
                }
            }
            here.forEach((item, n) -> {
                if (n > most.getOrDefault(item, 0)) {
                    most.put(item, n);
                    this.home.put(item, at);
                }
            });
            this.toGather.add(at);
            this.toOrder.add(at);
        }
        return true;
    }

    /** Whether this lies apart from the rest of its kind, and there is room for it where that is. */
    private boolean stray(ServerWorld world, BlockPos at, ItemStack stack) {
        BlockPos home = stack.isEmpty() ? null : this.home.get(stack.getItem());
        Inventory there = home == null || home.equals(at) ? null : Errand.inside(world, home);
        return there != null && Errand.room(there, stack);
    }

    /** Somewhere for each thing in his hands, as long as there is room there. */
    private BlockPos goes(ServerWorld world) {
        for (int i = 0; i < this.e.bag.size(); i++) {
            ItemStack stack = this.e.bag.getStack(i);
            BlockPos at = stack.isEmpty() ? null : this.home.get(stack.getItem());
            Inventory box = at == null ? null : Errand.inside(world, at);
            if (box != null && Errand.room(box, stack)) {
                return at;
            }
        }
        return null;
    }

    @Override
    Errand.Step next(WakingDoubleEntity self, ServerWorld world) {
        BlockPos to = this.goes(world);
        if (to != null) {
            return this.lid(to, () -> {
                for (int i = 0; i < this.e.bag.size(); i++) {
                    ItemStack stack = this.e.bag.getStack(i);
                    if (!stack.isEmpty() && to.equals(this.home.get(stack.getItem()))) {
                        int before = stack.getCount();
                        ItemStack left = this.e.put(world, to, stack.copy());
                        this.moved += before - left.getCount();
                        this.e.bag.setStack(i, left);
                    }
                }
            }, () -> this.home.values().removeIf(to::equals));
        }
        while (!this.toGather.isEmpty()) {
            BlockPos at = this.toGather.get(0);
            Inventory box = Errand.inside(world, at);
            boolean any = false;
            for (int i = 0; box != null && i < box.size(); i++) {
                any |= this.stray(world, at, box.getStack(i));
            }
            if (!any) {
                this.toGather.remove(0);
                continue;
            }
            return this.lid(at, () -> this.gather(self, world, at), () -> this.toGather.remove(at));
        }
        while (!this.toOrder.isEmpty()) {
            BlockPos at = this.toOrder.get(0);
            Inventory box = Errand.inside(world, at);
            if (box == null || !order(box, true)) {
                this.toOrder.remove(0);
                continue;
            }
            return this.lid(at, () -> {
                order(Errand.inside(world, at), false);
                this.ordered++;
                this.toOrder.remove(at);
            }, () -> this.toOrder.remove(at));
        }
        return null;
    }

    private void gather(WakingDoubleEntity self, ServerWorld world, BlockPos at) {
        Inventory box = Errand.inside(world, at);
        int room = 0;
        for (int i = 0; i < this.e.bag.size(); i++) {
            room += this.e.bag.getStack(i).isEmpty() ? 1 : 0;
        }
        for (int i = 0; i < box.size() && room > 7; i++) {
            if (this.stray(world, at, box.getStack(i))) {
                this.e.pocket(self, world, box.removeStack(i));
                room--;
            }
        }
        box.markDirty();
    }

    private Errand.Step lid(BlockPos at, Runnable does, Runnable missed) {
        return new Errand.Step(2.4, 22) {
            @Override
            Vec3d at() {
                return Vec3d.ofCenter(at);
            }

            @Override
            void act(WakingDoubleEntity self, ServerWorld world) {
                self.swing();
                if (Errand.inside(world, at) != null) {
                    ErrandChests.this.e.open(world, at);
                    does.run();
                } else {
                    missed.run();
                }
            }

            @Override
            void missed() {
                missed.run();
            }
        };
    }

    /** One after another, each kind together, what is only half a stack filled up. True if anything was, or would be, otherwise than before. */
    static boolean order(Inventory box, boolean only) {
        List<ItemStack> all = new ArrayList<>();
        Set<Integer> barred = new HashSet<>();
        for (int i = 0; i < box.size(); i++) {
            ItemStack stack = box.getStack(i).copy();
            if (stack.isEmpty()) {
                continue;
            }
            for (ItemStack in : all) {
                if (ItemStack.canCombine(in, stack) && in.getCount() < in.getMaxCount()) {
                    int n = Math.min(stack.getCount(), in.getMaxCount() - in.getCount());
                    in.increment(n);
                    stack.decrement(n);
                }
            }
            if (!stack.isEmpty()) {
                all.add(stack);
            }
        }
        // (the game keeps its things in an order of its own, in which wood lies by wood and tools by tools)
        all.sort(Comparator.<ItemStack>comparingInt(s -> Item.getRawId(s.getItem())).thenComparing(s -> s.hasNbt() ? s.getNbt().toString() : "").thenComparing(Comparator.comparingInt(ItemStack::getCount).reversed()));
        boolean other = false;
        for (int i = 0; i < box.size(); i++) {
            ItemStack want = i < all.size() ? all.get(i) : ItemStack.EMPTY;
            other |= !ItemStack.areEqual(want, box.getStack(i));
            if (!want.isEmpty() && !box.isValid(i, want)) {
                barred.add(i);
            }
        }
        if (!other || !barred.isEmpty()) {
            return false;
        }
        if (!only) {
            for (int i = 0; i < box.size(); i++) {
                box.setStack(i, i < all.size() ? all.get(i) : ItemStack.EMPTY);
            }
            box.markDirty();
        }
        return true;
    }

    @Override
    boolean did() {
        return this.moved > 0 || this.ordered > 0;
    }

    @Override
    void tell(List<Text> lines) {
        if (this.found == 0) {
            lines.add(Text.translatable("note.dreamrift.chests.none"));
        } else {
            if (this.moved > 0 || this.ordered > 0) {
                lines.add(Text.translatable("note.dreamrift.chests.done", this.ordered, this.moved));
            } else if (this.toOrder.isEmpty()) {
                lines.add(Text.translatable("note.dreamrift.chests.as_it_was", this.found));
            }
            if (!this.toOrder.isEmpty()) {
                lines.add(Text.translatable("note.dreamrift.chests.left", this.toOrder.size()));
            }
        }
    }

    int moved() {
        return this.moved;
    }
}
