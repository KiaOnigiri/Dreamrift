package com.windykindy49.dreamrift.deep;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.deep.entity.BellEntity;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.screen.ArrayPropertyDelegate;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

/** What opens in the bell with the key of the pockets: the shelf of photographs of whoever opens it, the depth, and the buoys one may begin from. */
public class BellPanel extends ScreenHandler {
    public static final ScreenHandlerType<BellPanel> TYPE = Registry.register(Registries.SCREEN_HANDLER, Dreamrift.id("deep_bell"), new ExtendedScreenHandlerType<>(BellPanel::new));
    public static final int SHELF_X = 34, SHELF_Y = 28, STEP = 22;
    public final int bell, open;
    /** How high each buoy hangs, 0 for none. */
    public final int[] buoys;
    private final Inventory shelf;
    private final PropertyDelegate faded;

    static void init() {
    }

    public BellPanel(int sync, PlayerInventory pockets, PacketByteBuf buf) {
        this(sync, pockets, new SimpleInventory(Diver.SLOTS), new ArrayPropertyDelegate(Diver.SLOTS), buf.readVarInt(), buf.readVarInt(), buf.readIntArray());
    }

    private BellPanel(int sync, PlayerInventory pockets, Inventory shelf, PropertyDelegate faded, int bell, int open, int[] buoys) {
        super(TYPE, sync);
        this.shelf = shelf;
        this.faded = faded;
        this.bell = bell;
        this.open = open;
        this.buoys = buoys;
        for (int i = 0; i < Diver.SLOTS; i++) {
            int n = i;
            this.addSlot(new Slot(shelf, i, SHELF_X + i * STEP, SHELF_Y) {
                @Override
                public boolean canInsert(ItemStack stack) {
                    return n < BellPanel.this.open && stack.isOf(DeepThings.PHOTO);
                }

                @Override
                public boolean isEnabled() {
                    return n < BellPanel.this.open;
                }

                @Override
                public int getMaxItemCount() {
                    return 1;
                }
            });
        }
        for (int row = 0; row < 3; row++) {
            for (int c = 0; c < 9; c++) {
                this.addSlot(new Slot(pockets, c + row * 9 + 9, 8 + c * 18, 108 + row * 18));
            }
        }
        for (int c = 0; c < 9; c++) {
            this.addSlot(new Slot(pockets, c, 8 + c * 18, 166));
        }
        this.addProperties(faded);
    }

    public static void open(ServerPlayerEntity player, BellEntity bell) {
        Diver diver = Diver.of(player);
        player.openHandledScreen(new ExtendedScreenHandlerFactory() {
            @Override
            public void writeScreenOpeningData(ServerPlayerEntity to, PacketByteBuf buf) {
                buf.writeVarInt(bell.getId());
                buf.writeVarInt(diver.slots());
                buf.writeIntArray(diver.buoys.clone());
            }

            @Override
            public Text getDisplayName() {
                return Text.translatable("screen.dreamrift.deep_bell");
            }

            @Override
            public ScreenHandler createMenu(int sync, PlayerInventory pockets, PlayerEntity who) {
                return new BellPanel(sync, pockets, new Shelf(player, diver), new PropertyDelegate() {
                    @Override
                    public int get(int i) {
                        return diver.faded[i] * 100 / Math.max(1, Diver.PHOTO_HOLDS);
                    }

                    @Override
                    public void set(int i, int value) {
                    }

                    @Override
                    public int size() {
                        return Diver.SLOTS;
                    }
                }, bell.getId(), diver.slots(), diver.buoys.clone());
            }
        });
    }

    /** How much of a photograph on the shelf has gone, in hundredths. */
    public int faded(int slot) {
        return this.faded.get(slot);
    }

    public ItemStack photo(int slot) {
        return this.shelf.getStack(slot);
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasStack()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getStack(), was = stack.copy();
        if (index < Diver.SLOTS ? !this.insertItem(stack, Diver.SLOTS, this.slots.size(), true) : !stack.isOf(DeepThings.PHOTO) || !this.insertItem(stack, 0, this.open, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setStack(ItemStack.EMPTY);
        } else {
            slot.markDirty();
        }
        slot.onTakeItem(player, stack);
        return was;
    }

    @Override
    public boolean canUse(PlayerEntity player) {
        return player.getWorld().isClient() || player.getVehicle() instanceof BellEntity;
    }

    /** The shelf in the bell is each one's own: these are the diver's photographs, and how faded each is goes with it. */
    private record Shelf(ServerPlayerEntity player, Diver diver) implements Inventory {
        @Override
        public int size() {
            return Diver.SLOTS;
        }

        @Override
        public boolean isEmpty() {
            for (ItemStack s : this.diver.shelf) {
                if (!s.isEmpty()) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public ItemStack getStack(int i) {
            return this.diver.shelf[i];
        }

        private ItemStack off(int i) {
            ItemStack photo = this.diver.shelf[i];
            if (!photo.isEmpty() && this.diver.faded[i] > 0) {
                photo.getOrCreateNbt().putInt("Faded", this.diver.faded[i]);
            } else if (photo.hasNbt()) {
                photo.getNbt().remove("Faded");
            }
            this.diver.shelf[i] = ItemStack.EMPTY;
            this.diver.faded[i] = 0;
            this.changed();
            return photo;
        }

        @Override
        public ItemStack removeStack(int i, int amount) {
            return this.off(i);
        }

        @Override
        public ItemStack removeStack(int i) {
            return this.off(i);
        }

        @Override
        public void setStack(int i, ItemStack stack) {
            if (stack == this.diver.shelf[i]) {
                return;
            }
            this.diver.shelf[i] = stack;
            this.diver.faded[i] = stack.hasNbt() ? stack.getNbt().getInt("Faded") : 0;
            if (!stack.isEmpty()) {
                Photos.keep(this.player.getServer(), stack);
                Diver.log(this.player, "deep_photos");
            }
            this.changed();
        }

        private void changed() {
            this.diver.save();
            Memory.sync(this.player);
        }

        @Override
        public void markDirty() {
        }

        @Override
        public boolean canPlayerUse(PlayerEntity who) {
            return true;
        }

        @Override
        public void clear() {
        }
    }
}
