package com.windykindy49.dreamrift.forge;

import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.registry.ModBlockEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.UUID;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.screen.ArrayPropertyDelegate;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

/**
 * The oniric forge. A thing is laid on it with a crystal of onirite and a catalyst or two; when its owner has slept a full sleep
 * within eight blocks of it, the property is in the thing. A notch is cut at once, with no sleep; so is a property taken out again.
 */
public class ForgeBlock extends BlockWithEntity {
    public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;
    /** Everything is laid and it waits only for its owner's sleep. */
    public static final BooleanProperty PRIMED = BooleanProperty.of("primed");
    public static final int THING = 0, CRYSTAL = 1, FIRST = 2, SECOND = 3, SIZE = 4;
    public static final int EMPTY = 0, UNFIT = 1, NOTCH = 2, NOTCH_ORDER = 3, READY = 4, NO_SOCKET = 5, NO_PAIR = 6, HAS = 7, REMOVE = 8, READY_OTHERS = 9;

    public ForgeBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH).with(PRIMED, false));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, PRIMED);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return this.getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
    }

    @Override
    public BlockState rotate(BlockState state, BlockRotation rotation) {
        return state.with(FACING, rotation.rotate(state.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, BlockMirror mirror) {
        return state.rotate(mirror.getRotation(state.get(FACING)));
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new Entity(pos, state);
    }

    @Override
    public void onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (!world.isClient() && placer instanceof ServerPlayerEntity player && world.getBlockEntity(pos) instanceof Entity forge) {
            forge.claim(player);
        }
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (!world.isClient() && player instanceof ServerPlayerEntity sp && world.getBlockEntity(pos) instanceof Entity forge) {
            if (forge.owner == null) {
                forge.claim(sp);
            }
            sp.openHandledScreen(forge);
            Sonnik.learn(sp, "forge");
        }
        return ActionResult.success(world.isClient());
    }

    @Override
    public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.isOf(newState.getBlock())) {
            if (world.getBlockEntity(pos) instanceof Entity forge) {
                ItemScatterer.spawn(world, pos, forge);
            }
            super.onStateReplaced(state, world, pos, newState, moved);
        }
    }

    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        if (state.get(PRIMED) && random.nextInt(4) == 0) {
            world.playSound(pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, ModSounds.FORGE_WORK, SoundCategory.BLOCKS, 0.6F, 0.95F + random.nextFloat() * 0.1F, false);
        }
        if (state.get(PRIMED) && random.nextInt(3) == 0) {
            world.addParticle(ModParticles.DREAM_DUST, pos.getX() + 0.25 + random.nextDouble() * 0.5, pos.getY() + 1.05, pos.getZ() + 0.25 + random.nextDouble() * 0.5, 0.0, 0.02, 0.0);
        }
    }

    public static class Entity extends BlockEntity implements Inventory, ExtendedScreenHandlerFactory {
        private final DefaultedList<ItemStack> items = DefaultedList.ofSize(SIZE, ItemStack.EMPTY);
        public UUID owner;
        public String ownerName = "";

        public Entity(BlockPos pos, BlockState state) {
            super(ModBlockEntities.ONIRIC_FORGE, pos, state);
        }

        void claim(ServerPlayerEntity player) {
            this.owner = player.getUuid();
            this.ownerName = player.getGameProfile().getName();
            this.markDirty();
        }

        /** How things stand on the forge, as one of the numbers above; {@code viewer} is whoever is asking, or null. */
        public int status(PlayerEntity viewer) {
            ItemStack thing = this.items.get(THING), crystal = this.items.get(CRYSTAL), a = this.items.get(FIRST), b = this.items.get(SECOND);
            if (thing.isEmpty()) {
                return EMPTY;
            }
            if (!Forge.forgeable(thing)) {
                return UNFIT;
            }
            if (Forge.notch(crystal) > 0) {
                return a.isEmpty() && b.isEmpty() && Forge.canNotch(thing, crystal) ? NOTCH : NOTCH_ORDER;
            }
            if (crystal.isEmpty() && a.isEmpty() && b.isEmpty()) {
                return Forge.removable(thing) ? REMOVE : EMPTY;
            }
            Forge.Combo combo = Forge.match(thing, crystal, a, b);
            if (combo == null) {
                return NO_PAIR;
            }
            String no = Forge.cannotSet(thing, combo);
            if (no != null) {
                return no.equals("has") ? HAS : NO_SOCKET;
            }
            return viewer == null || this.owner == null || this.owner.equals(viewer.getUuid()) ? READY : READY_OTHERS;
        }

        /** The thing as it will be when the work is done, to be looked at; empty if nothing is under way. */
        public ItemStack preview() {
            int status = this.status(null);
            ItemStack thing = this.items.get(THING).copy();
            if (status == READY) {
                Forge.Combo combo = Forge.match(thing, this.items.get(CRYSTAL), this.items.get(FIRST), this.items.get(SECOND));
                Forge.set(thing, combo, this.items.get(CRYSTAL).copy(), this.items.get(FIRST).copy(), this.items.get(SECOND).copy());
                return thing;
            }
            if (status == NOTCH) {
                Forge.open(thing, Forge.notch(this.items.get(CRYSTAL)));
                return thing;
            }
            if (status == REMOVE) {
                Forge.removeLast(thing);
                return thing;
            }
            return ItemStack.EMPTY;
        }

        /** The hammer falls: a notch is cut, or the last property is taken out. Both are done at once. Returns whether anything was done. */
        public boolean strike(ServerPlayerEntity player) {
            int status = this.status(player);
            ItemStack thing = this.items.get(THING);
            if (status == NOTCH) {
                Forge.open(thing, Forge.notch(this.items.get(CRYSTAL)));
                this.items.get(CRYSTAL).decrement(1);
                this.rang(ModSounds.FORGE_NOTCH);
                Sonnik.learn(player, "sockets");
            } else if (status == REMOVE) {
                // the crystal comes back raw; the catalyst is burnt
                Forge.removeLast(thing);
                this.items.set(CRYSTAL, new ItemStack(ModItems.RAW_ONIRITE));
                this.rang(ModSounds.FORGE_REMOVE);
            } else {
                return false;
            }
            this.markDirty();
            return true;
        }

        private void rang(net.minecraft.sound.SoundEvent sound) {
            if (this.world instanceof ServerWorld sw) {
                sw.playSound(null, this.pos, sound, SoundCategory.BLOCKS, 1.0F, 1.0F);
                sw.spawnParticles(ModParticles.DREAM_DUST, this.pos.getX() + 0.5, this.pos.getY() + 1.1, this.pos.getZ() + 0.5, 16, 0.3, 0.15, 0.3, 0.03);
            }
        }

        /** The owner has slept a full sleep close by: if everything was laid, the property is in the thing now. Returns whether it is. */
        public boolean complete(ServerPlayerEntity sleeper) {
            if (this.owner == null || !this.owner.equals(sleeper.getUuid()) || this.status(sleeper) != READY) {
                return false;
            }
            this.done(sleeper.getServerWorld());
            return true;
        }

        /** What was laid is in the thing, whether its owner is here to see it or not. */
        private void done(ServerWorld world) {
            ItemStack thing = this.items.get(THING);
            Forge.Combo combo = Forge.match(thing, this.items.get(CRYSTAL), this.items.get(FIRST), this.items.get(SECOND));
            Forge.set(thing, combo, this.items.get(CRYSTAL), this.items.get(FIRST), this.items.get(SECOND));
            this.markDirty();
            this.rang(ModSounds.FORGE_DONE);
            com.windykindy49.dreamrift.core.Dreamer d = DreamerState.peek(world.getServer(), this.owner);
            if (d != null) {
                d.bump("properties_forged", 1);
                DreamerState.of(world.getServer()).markDirty();
            }
            ServerPlayerEntity here = world.getServer().getPlayerManager().getPlayer(this.owner);
            if (here != null) {
                Sonnik.learn(here, combo.big() ? "big_properties" : combo.essence().isEmpty() ? "small_properties" : "essence_properties");
            }
        }

        /** Somebody has kept its fire up through a whole night: what was laid is in the thing, and a small property besides that nobody has laid there, once in every thing. Returns whether it is. */
        public boolean watched(ServerWorld world) {
            if (this.owner == null || this.status(null) != READY) {
                return false;
            }
            this.done(world);
            Forge.gift(this.items.get(THING), world.getRandom());
            this.markDirty();
            return true;
        }

        @Override
        public void markDirty() {
            super.markDirty();
            if (this.world != null && !this.world.isClient()) {
                boolean primed = this.status(null) == READY;
                BlockState state = this.getCachedState();
                if (state.getBlock() instanceof ForgeBlock && state.get(PRIMED) != primed) {
                    this.world.setBlockState(this.pos, state.with(PRIMED, primed), 3);
                }
            }
        }

        @Override
        public void readNbt(NbtCompound nbt) {
            super.readNbt(nbt);
            this.items.clear();
            Inventories.readNbt(nbt, this.items);
            this.owner = nbt.containsUuid("Owner") ? nbt.getUuid("Owner") : null;
            this.ownerName = nbt.getString("OwnerName");
        }

        @Override
        protected void writeNbt(NbtCompound nbt) {
            super.writeNbt(nbt);
            Inventories.writeNbt(nbt, this.items);
            if (this.owner != null) {
                nbt.putUuid("Owner", this.owner);
            }
            nbt.putString("OwnerName", this.ownerName);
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
            ItemStack out = Inventories.removeStack(this.items, slot);
            this.markDirty();
            return out;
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
            this.markDirty();
        }

        @Override
        public Text getDisplayName() {
            return this.getCachedState().getBlock().getName();
        }

        @Override
        public ScreenHandler createMenu(int syncId, PlayerInventory inventory, PlayerEntity player) {
            return new Handler(syncId, inventory, this, this);
        }

        @Override
        public void writeScreenOpeningData(ServerPlayerEntity player, PacketByteBuf buf) {
            buf.writeString(this.ownerName);
        }
    }

    public static class Handler extends ScreenHandler {
        private final Inventory forge;
        private final Entity entity;
        private final SimpleInventory shown = new SimpleInventory(1);
        private final PropertyDelegate state;
        private final PlayerEntity player;
        public final String ownerName;

        /** On the client. */
        public Handler(int syncId, PlayerInventory inventory, PacketByteBuf buf) {
            this(syncId, inventory, new SimpleInventory(SIZE), null, buf.readString());
        }

        public Handler(int syncId, PlayerInventory inventory, Inventory forge, Entity entity) {
            this(syncId, inventory, forge, entity, entity.ownerName);
        }

        private Handler(int syncId, PlayerInventory inventory, Inventory forge, Entity entity, String ownerName) {
            super(ModBlockEntities.FORGE_SCREEN, syncId);
            this.forge = forge;
            this.entity = entity;
            this.player = inventory.player;
            this.ownerName = ownerName;
            this.state = new ArrayPropertyDelegate(1);
            this.addSlot(new Slot(forge, THING, 26, 26) {
                @Override
                public boolean canInsert(ItemStack stack) {
                    return Forge.forgeable(stack);
                }
            });
            this.addSlot(new Slot(forge, CRYSTAL, 62, 16) {
                @Override
                public boolean canInsert(ItemStack stack) {
                    return stack.isOf(ModItems.MATURE_ONIRITE) || stack.isOf(ModItems.REINFORCED_ONIRITE) || Forge.notch(stack) > 0;
                }
            });
            this.addSlot(new Slot(forge, FIRST, 53, 38));
            this.addSlot(new Slot(forge, SECOND, 71, 38));
            this.addSlot(new Slot(this.shown, 0, 134, 26) {
                @Override
                public boolean canInsert(ItemStack stack) {
                    return false;
                }

                @Override
                public boolean canTakeItems(PlayerEntity taker) {
                    return false;
                }
            });
            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 9; col++) {
                    this.addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
                }
            }
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(inventory, col, 8 + col * 18, 142));
            }
            this.addProperties(this.state);
        }

        public int status() {
            return this.state.get(0);
        }

        @Override
        public void sendContentUpdates() {
            if (this.entity != null) {
                this.state.set(0, this.entity.status(this.player));
                ItemStack preview = this.entity.preview();
                if (!ItemStack.areEqual(preview, this.shown.getStack(0))) {
                    this.shown.setStack(0, preview);
                }
            }
            super.sendContentUpdates();
        }

        @Override
        public boolean onButtonClick(PlayerEntity clicker, int id) {
            return id == 0 && this.entity != null && clicker instanceof ServerPlayerEntity sp && this.entity.strike(sp);
        }

        @Override
        public boolean canUse(PlayerEntity user) {
            return this.forge.canPlayerUse(user);
        }

        @Override
        public ItemStack quickMove(PlayerEntity mover, int index) {
            Slot slot = this.slots.get(index);
            if (!slot.hasStack() || index == SIZE) {
                return ItemStack.EMPTY;
            }
            ItemStack stack = slot.getStack(), was = stack.copy();
            if (index < SIZE) {
                if (!this.insertItem(stack, SIZE + 1, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.insertItem(stack, 0, SIZE, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) {
                slot.setStack(ItemStack.EMPTY);
            } else {
                slot.markDirty();
            }
            return was;
        }
    }
}
