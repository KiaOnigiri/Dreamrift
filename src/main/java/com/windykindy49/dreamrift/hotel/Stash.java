package com.windykindy49.dreamrift.hotel;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.hotel.block.Furniture;
import com.windykindy49.dreamrift.hotel.block.Upper;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.AbstractChestBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.ItemEntity;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** One drawer, suitcase or wardrobe in a room of the hotel, and what somebody left in it. It is looked through once; what was in it jumps out into the hands. */
public final class Stash {
    /** Of a hundred drawers, how many have anything in them; suitcases and wardrobes have something half as often again. */
    public static int FULL = 55;
    public final Room room;
    public final BlockPos pos;
    public final List<ItemStack> items = new ArrayList<>();
    public boolean opened;
    /** What the structure this room is says of it: a loot table, or things that lie in it; null for what the hotel fills itself. */
    private final NbtCompound kept;

    Stash(Room room, BlockPos pos, NbtCompound kept) {
        this.room = room;
        this.pos = pos;
        this.kept = kept != null && full(kept) ? kept : null;
    }

    /** Whether somebody has put something into this, or said what is to be put into it. */
    static boolean full(NbtCompound kept) {
        return kept.contains("LootTable") || kept.contains("Items") && !kept.getString("id").endsWith("campfire");
    }

    /** Whether a block of a structure is one that things were put into, and is looked through as the drawers of the hotel are. */
    static boolean kept(ServerWorld world, BlockPos pos, NbtCompound kept) {
        return world.getBlockEntity(pos) instanceof Inventory && full(kept);
    }

    static boolean holds(BlockState st) {
        Block b = thing(st);
        return b instanceof Furniture.Holder || b instanceof Furniture.Wardrobe && st.get(Furniture.HALF) == DoubleBlockHalf.LOWER;
    }

    /** What stands there, whichever way up. */
    public static Block thing(BlockState st) {
        return st.getBlock() instanceof Upper.Turned t ? t.of : st.getBlock();
    }

    /** Where the thing is looked into of which this is a piece: the lower half of what is two blocks high, and that one is above, if it stands on its head. */
    public static BlockPos base(BlockState st, BlockPos pos) {
        if (!(thing(st) instanceof Furniture.Tall)) {
            return pos;
        }
        return st.get(Furniture.HALF) == DoubleBlockHalf.LOWER ? pos : st.getBlock() instanceof Upper.Turned ? pos.up() : pos.down();
    }

    private String table() {
        Block b = thing(this.room.world().getBlockState(this.pos));
        return b instanceof Furniture.Wardrobe ? "wardrobe" : b == HotelBlocks.SUITCASE_SMALL || b == HotelBlocks.SUITCASE_MEDIUM || b == HotelBlocks.SUITCASE_LARGE || b == HotelBlocks.LUGGAGE ? "suitcase" : "drawer";
    }

    /** Puts something, or nothing, into everything in the room that can hold anything. */
    static void fill(Room room) {
        for (Stash s : room.stashes.values()) {
            if (s.kept != null) {
                s.own();
                continue;
            }
            String table = s.table();
            int full = table.equals("drawer") ? FULL : Math.min(100, FULL * 3 / 2);
            if (room.random.nextInt(100) < full) {
                s.items.addAll(roll(room, table));
            }
            // what is found on this floor and on no other has a table of its own
            if (room.number > 10) {
                s.items.addAll(roll(room, table + "_" + ((room.number - 1) / 10 * 10 + 1)));
            }
        }
    }

    /** What whoever has built the room has put here. */
    private void own() {
        Identifier table = Identifier.tryParse(this.kept.getString("LootTable"));
        if (table != null && !table.getPath().isEmpty()) {
            this.items.addAll(roll(this.room, table));
            return;
        }
        DefaultedList<ItemStack> lies = DefaultedList.ofSize(256, ItemStack.EMPTY);
        Inventories.readNbt(this.kept, lies);
        for (ItemStack s : lies) {
            if (!s.isEmpty()) {
                this.items.add(Found.mark(s, this.room.stay));
            }
        }
    }

    /** One draw from a loot table of the hotel, marked as found here. */
    public static List<ItemStack> roll(Room room, String table) {
        return roll(room, Dreamrift.id("hotel/" + table));
    }

    private static List<ItemStack> roll(Room room, Identifier table) {
        LootTable t = room.world().getServer().getLootManager().getLootTable(table);
        LootContextParameterSet ctx = new LootContextParameterSet.Builder(room.world()).add(LootContextParameters.ORIGIN, Vec3d.ofCenter(room.at)).build(LootContextTypes.CHEST);
        List<ItemStack> out = new ArrayList<>();
        for (ItemStack stack : t.generateLoot(ctx, room.random.nextLong())) {
            // (of the doors that lead to each other there are always two; and on the key to another's number there is a number)
            out.add(Found.mark(stack.isOf(HotelBlocks.THROUGH_DOOR.asItem()) ? Things.PairedDoor.both() : stack.isOf(HotelItems.STRANGE_KEY) ? com.windykindy49.dreamrift.hotel.waking.Lodging.key(room.random) : stack, room.stay));
        }
        return out;
    }

    /** Puts the key of the way on into one of the hiding places of the room; without any, the door is simply left unlocked. */
    static void hideKey(Room room) {
        List<Stash> all = new ArrayList<>(room.stashes.values());
        all.removeIf(s -> s.opened);
        if (all.isEmpty()) {
            return;
        }
        all.sort((a, b) -> a.pos.compareTo(b.pos));
        Stash s = all.get(room.random.nextInt(all.size()));
        s.items.add(0, Found.mark(Things.Key.of(room.exit.number), room.stay));
        room.exit.locked = true;
    }

    /** Whether the key of the room lies here. */
    public boolean hasKey() {
        return this.items.stream().anyMatch(i -> i.isOf(HotelItems.KEY));
    }

    /** Looks through it. Returns false if it has been looked through already. */
    public boolean open(ServerPlayerEntity player) {
        if (this.opened) {
            return false;
        }
        this.opened = true;
        Lodger by = Stay.lodger(player);
        if (by != null) {
            by.trace.opened(this.room, this.pos);
        }
        BlockState st = this.room.world().getBlockState(this.pos);
        if (st.getBlock() instanceof Furniture.Wardrobe) {
            Furniture.Wardrobe.open(this.room.world(), this.pos, true);
            this.room.sound(this.pos.toCenterPos(), HotelSounds.WARDROBE, SoundCategory.BLOCKS, 0.7F, 1.0F);
        } else if (thing(st) instanceof Furniture.Holder h) {
            this.room.world().setBlockState(this.pos, st.with(Furniture.OPEN, true), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            this.room.sound(this.pos.toCenterPos(), h.sound(true), SoundCategory.BLOCKS, 0.7F, 1.0F);
        } else if (thing(st) instanceof Furniture.Wardrobe) {
            this.swing(st, true);
            this.room.sound(this.pos.toCenterPos(), HotelSounds.WARDROBE, SoundCategory.BLOCKS, 0.7F, 1.0F);
        } else {
            this.lid(st, true);
        }
        Direction f = st.contains(Furniture.FACING) ? st.get(Furniture.FACING) : Direction.SOUTH;
        // (what is looked into on a ceiling is emptied over one's head)
        boolean over = st.getBlock() instanceof Upper.Turned;
        Vec3d at = this.pos.toCenterPos().add(f.getOffsetX() * 0.55, over ? -0.45 : 0.25, f.getOffsetZ() * 0.55);
        // (what falls from a ceiling is longer on its way: thrown as from a table it would land far behind whoever has opened the drawer)
        double falls = over ? (0.16 + Math.sqrt(0.0256 + 0.08 * Math.max(0.5, at.y - player.getY()))) / 0.04 : 0.0;
        Vec3d to = player.getPos().add(0.0, 0.8, 0.0).subtract(at).multiply(over ? 0.02 / (1.0 - Math.pow(0.98, falls)) : 0.12);
        for (ItemStack stack : this.items) {
            ItemEntity e = new ItemEntity(this.room.world(), at.x, at.y, at.z, stack, to.x, 0.16, to.z);
            e.setPickupDelay(7);
            this.room.world().spawnEntity(e);
        }
        if (!this.items.isEmpty()) {
            this.room.sound(at, HotelSounds.FOUND, SoundCategory.PLAYERS, 0.5F, 1.0F);
        }
        this.items.clear();
        return true;
    }

    /** Stands open, and has been looked through: somebody was here before. */
    public void emptied() {
        this.opened = true;
        this.items.clear();
        BlockState st = this.room.world().getBlockState(this.pos);
        if (st.getBlock() instanceof Furniture.Wardrobe) {
            Furniture.Wardrobe.open(this.room.world(), this.pos, true);
        } else if (thing(st) instanceof Furniture.Wardrobe) {
            this.swing(st, true);
        } else if (st.contains(Furniture.OPEN)) {
            this.room.world().setBlockState(this.pos, st.with(Furniture.OPEN, true), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
        }
    }

    /** Shuts it again, empty. */
    public void close() {
        BlockState st = this.room.world().getBlockState(this.pos);
        if (st.getBlock() instanceof Furniture.Wardrobe) {
            Furniture.Wardrobe.open(this.room.world(), this.pos, false);
        } else if (thing(st) instanceof Furniture.Wardrobe) {
            this.swing(st, false);
        } else if (st.contains(Furniture.OPEN)) {
            this.room.world().setBlockState(this.pos, st.with(Furniture.OPEN, false), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
        } else {
            this.lid(st, false);
        }
    }

    /** The lid of a chest, or of whatever else of the game's own somebody has put things into. */
    private void lid(BlockState st, boolean open) {
        if (st.getBlock() instanceof AbstractChestBlock<?>) {
            this.room.world().addSyncedBlockEvent(this.pos, st.getBlock(), 1, open ? 1 : 0);
        } else if (st.contains(Properties.OPEN)) {
            this.room.world().setBlockState(this.pos, st.with(Properties.OPEN, open), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
        }
        this.room.sound(this.pos.toCenterPos(), open ? SoundEvents.BLOCK_CHEST_OPEN : SoundEvents.BLOCK_CHEST_CLOSE, SoundCategory.BLOCKS, 0.5F, 1.0F);
    }

    /** The doors of a wardrobe that stands on its head. */
    private void swing(BlockState st, boolean open) {
        for (BlockPos p : new BlockPos[]{this.pos, this.pos.down()}) {
            BlockState one = this.room.world().getBlockState(p);
            if (one.isOf(st.getBlock())) {
                this.room.world().setBlockState(p, one.with(Furniture.OPEN, open), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            }
        }
    }
}
