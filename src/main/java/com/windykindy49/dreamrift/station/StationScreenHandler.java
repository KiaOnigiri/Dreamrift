package com.windykindy49.dreamrift.station;

import com.windykindy49.dreamrift.registry.ModBlockEntities;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.screen.ArrayPropertyDelegate;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;

public class StationScreenHandler extends ScreenHandler {
    private final Inventory inventory;
    private final PropertyDelegate properties;
    public final StationKind kind;

    public StationScreenHandler(int syncId, PlayerInventory playerInventory, PacketByteBuf buf) {
        this(syncId, playerInventory, new SimpleInventory(StationBlockEntity.SIZE), new ArrayPropertyDelegate(3), StationKind.byId(buf.readString()));
    }

    public StationScreenHandler(int syncId, PlayerInventory playerInventory, Inventory inventory, PropertyDelegate properties, StationKind kind) {
        super(ModBlockEntities.STATION_SCREEN, syncId);
        checkSize(inventory, StationBlockEntity.SIZE);
        this.inventory = inventory;
        this.properties = properties;
        this.kind = kind;
        inventory.onOpen(playerInventory.player);
        for (int i = 0; i < StationBlockEntity.INPUTS; i++) {
            this.addSlot(new Slot(inventory, i, 26 + i * 18, 35));
        }
        this.addSlot(new Slot(inventory, StationBlockEntity.OUTPUT, 126, 35) {
            @Override
            public boolean canInsert(ItemStack stack) {
                return false;
            }
        });
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }
        this.addProperties(properties);
    }

    public int progress() {
        return this.properties.get(0);
    }

    public int total() {
        return Math.max(1, this.properties.get(1));
    }

    public int status() {
        return this.properties.get(2);
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int index) {
        ItemStack moved = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot.hasStack()) {
            ItemStack stack = slot.getStack();
            moved = stack.copy();
            if (index < StationBlockEntity.SIZE) {
                if (!this.insertItem(stack, StationBlockEntity.SIZE, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.insertItem(stack, 0, StationBlockEntity.INPUTS, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) {
                slot.setStack(ItemStack.EMPTY);
            } else {
                slot.markDirty();
            }
            if (stack.getCount() == moved.getCount()) {
                return ItemStack.EMPTY;
            }
            slot.onTakeItem(player, stack);
        }
        return moved;
    }

    @Override
    public boolean canUse(PlayerEntity player) {
        return this.inventory.canPlayerUse(player);
    }

    @Override
    public void onClosed(PlayerEntity player) {
        super.onClosed(player);
        this.inventory.onClose(player);
    }
}
