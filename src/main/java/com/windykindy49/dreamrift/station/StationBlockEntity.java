package com.windykindy49.dreamrift.station;

import com.windykindy49.dreamrift.core.Slumber;
import com.windykindy49.dreamrift.item.DreamFragmentItem;
import com.windykindy49.dreamrift.item.DreamVialItem;
import com.windykindy49.dreamrift.registry.ModBlockEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModSounds;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

/** What stands behind every station: three places for things, one for the result, and the work that goes on while the station's condition holds. */
public class StationBlockEntity extends BlockEntity implements Inventory, ExtendedScreenHandlerFactory {
    public static final int INPUTS = 3, OUTPUT = 3, SIZE = 4;
    public static final int IDLE = 0, WORKING = 1, BLOCKED = 2, FULL = 3, SPENT = 4;
    /** Dreams one essence takes out of the vial. */
    public static final int ESSENCE_DREAMS = 8;

    private final DefaultedList<ItemStack> items = DefaultedList.ofSize(SIZE, ItemStack.EMPTY);
    private int progress, total = 100, status;
    private long lastDay = -1L;
    public final PropertyDelegate properties = new PropertyDelegate() {
        @Override
        public int get(int index) {
            return index == 0 ? StationBlockEntity.this.progress : index == 1 ? StationBlockEntity.this.total : StationBlockEntity.this.status;
        }

        @Override
        public void set(int index, int value) {
            if (index == 0) {
                StationBlockEntity.this.progress = value;
            } else if (index == 1) {
                StationBlockEntity.this.total = value;
            } else {
                StationBlockEntity.this.status = value;
            }
        }

        @Override
        public int size() {
            return 3;
        }
    };

    public StationBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STATION, pos, state);
    }

    public StationKind kind() {
        return this.getCachedState().getBlock() instanceof StationBlock b ? b.kind : StationKind.SPINNING_WHEEL;
    }

    /** The essence the still makes around this thing: of the creature whose dream a scrap is of, or, of a sleep fish, of a fish's dream. Null for anything else. */
    public static ItemStack essenceFrom(ItemStack scrap) {
        if (scrap.isOf(ModItems.SLEEP_FISH)) {
            return com.windykindy49.dreamrift.item.DreamEssenceItem.of("minecraft:cod");
        }
        return scrap.isOf(ModItems.DREAM_FRAGMENT) && DreamFragmentItem.mob(scrap) != null ? com.windykindy49.dreamrift.item.DreamEssenceItem.of(DreamFragmentItem.mob(scrap)) : null;
    }

    /** One piece of work the station can do with what lies on it. */
    private interface Work {
        ItemStack result();

        int time();

        void consume();
    }

    private Work find(World world) {
        StationKind kind = this.kind();
        if (kind == StationKind.DREAM_STILL) {
            int vial = -1, scrap = -1, n = 0;
            for (int s = 0; s < INPUTS; s++) {
                ItemStack stack = this.items.get(s);
                if (stack.isEmpty()) {
                    continue;
                }
                n++;
                if (stack.getItem() instanceof DreamVialItem && DreamVialItem.dreams(stack) >= ESSENCE_DREAMS) {
                    vial = s;
                } else if (essenceFrom(stack) != null) {
                    scrap = s;
                }
            }
            if (n == 2 && vial >= 0 && scrap >= 0) {
                final int v = vial, f = scrap;
                final ItemStack out = essenceFrom(this.items.get(f));
                return new Work() {
                    @Override
                    public ItemStack result() {
                        return out;
                    }

                    @Override
                    public int time() {
                        return 400;
                    }

                    @Override
                    public void consume() {
                        ItemStack vialStack = StationBlockEntity.this.items.get(v);
                        DreamVialItem.setDreams(vialStack, DreamVialItem.dreams(vialStack) - ESSENCE_DREAMS);
                        StationBlockEntity.this.items.get(f).decrement(1);
                    }
                };
            }
        }
        for (StationRecipe recipe : world.getRecipeManager().listAllOfType(StationRecipe.TYPE)) {
            if (!recipe.station.equals(kind.id)) {
                continue;
            }
            int[] slots = recipe.assign(this);
            if (slots != null) {
                return new Work() {
                    @Override
                    public ItemStack result() {
                        return recipe.result.copy();
                    }

                    @Override
                    public int time() {
                        return recipe.time;
                    }

                    @Override
                    public void consume() {
                        for (int i = 0; i < slots.length; i++) {
                            StationBlockEntity.this.items.get(slots[i]).decrement(recipe.parts.get(i).count());
                        }
                    }
                };
            }
        }
        return null;
    }

    /** The condition without which the station stands dead. */
    private int condition(ServerWorld world) {
        switch (this.kind()) {
            case SPINNING_WHEEL:
                return world.getOtherEntities(null, new Box(this.pos).expand(8.0), Slumber::sleeps).isEmpty() ? BLOCKED : WORKING;
            case DREAM_STILL:
                if (world.isDay()) {
                    return BLOCKED;
                }
                return this.lastDay == world.getTimeOfDay() / 24000L ? SPENT : WORKING;
            case WORKBENCH:
                return com.windykindy49.dreamrift.core.DreamWorld.isDreamWorld(world) || com.windykindy49.dreamrift.plane.Plane.is(world) ? WORKING : BLOCKED;
            case LOOM:
                return com.windykindy49.dreamrift.core.DreamWorld.isDreamWorld(world) ? WORKING : BLOCKED;
            default:
                return WORKING;
        }
    }

    public static void tick(World world, BlockPos pos, BlockState state, StationBlockEntity be) {
        if (!(world instanceof ServerWorld sw)) {
            return;
        }
        Work work = be.find(world);
        int status = IDLE;
        if (work != null) {
            ItemStack out = be.items.get(OUTPUT), res = work.result();
            boolean fits = out.isEmpty() || ItemStack.canCombine(out, res) && out.getCount() + res.getCount() <= out.getMaxCount();
            status = be.condition(sw);
            if (status == WORKING && !fits) {
                status = FULL;
            }
            if (status == WORKING) {
                be.total = work.time();
                be.progress++;
                if (be.progress % 20 == 1) {
                    world.playSound(null, pos, be.kind() == StationKind.SPINNING_WHEEL ? ModSounds.WHEEL_SPIN : be.kind() == StationKind.WORKBENCH ? ModSounds.WORKBENCH_TAP : be.kind() == StationKind.LOOM ? ModSounds.LOOM_WORK : ModSounds.STILL_BUBBLE, SoundCategory.BLOCKS, 0.6F, 0.9F + world.random.nextFloat() * 0.2F);
                }
                if (be.progress >= be.total) {
                    work.consume();
                    if (out.isEmpty()) {
                        be.items.set(OUTPUT, res);
                    } else {
                        out.increment(res.getCount());
                    }
                    be.progress = 0;
                    if (be.kind() == StationKind.DREAM_STILL) {
                        be.lastDay = world.getTimeOfDay() / 24000L;
                    }
                    world.playSound(null, pos, ModSounds.STATION_DONE, SoundCategory.BLOCKS, 0.8F, 1.0F);
                }
                be.markDirty();
            }
        }
        if (status != WORKING && be.progress > 0) {
            be.progress = work == null ? 0 : Math.max(0, be.progress - 1);
        }
        be.status = status;
        boolean working = status == WORKING;
        if (state.get(StationBlock.WORKING) != working) {
            world.setBlockState(pos, state.with(StationBlock.WORKING, working), 3);
        }
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.items.clear();
        Inventories.readNbt(nbt, this.items);
        this.progress = nbt.getInt("Progress");
        this.lastDay = nbt.contains("LastDay") ? nbt.getLong("LastDay") : -1L;
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        Inventories.writeNbt(nbt, this.items);
        nbt.putInt("Progress", this.progress);
        nbt.putLong("LastDay", this.lastDay);
    }

    @Override
    public int size() {
        return SIZE;
    }

    @Override
    public boolean isEmpty() {
        return this.items.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getStack(int slot) {
        return this.items.get(slot);
    }

    @Override
    public ItemStack removeStack(int slot, int amount) {
        ItemStack out = Inventories.splitStack(this.items, slot, amount);
        this.markDirty();
        return out;
    }

    @Override
    public ItemStack removeStack(int slot) {
        return Inventories.removeStack(this.items, slot);
    }

    @Override
    public void setStack(int slot, ItemStack stack) {
        this.items.set(slot, stack);
        this.markDirty();
    }

    @Override
    public boolean canPlayerUse(PlayerEntity player) {
        return Inventory.canPlayerUse(this, player);
    }

    @Override
    public void clear() {
        this.items.clear();
    }

    @Override
    public Text getDisplayName() {
        return this.getCachedState().getBlock().getName();
    }

    @Override
    public ScreenHandler createMenu(int syncId, PlayerInventory inventory, PlayerEntity player) {
        return new StationScreenHandler(syncId, inventory, this, this.properties, this.kind());
    }

    @Override
    public void writeScreenOpeningData(ServerPlayerEntity player, PacketByteBuf buf) {
        buf.writeString(this.kind().id);
    }
}
