package com.windykindy49.dreamrift.hotel;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.util.math.BlockPos;

/** What the hotel remembers of one guest between nights. It lies in the dreamer's own memory, so it lives as long as the dreamer's record does. */
public final class HotelGuest {
    private final NbtCompound n;

    private HotelGuest(NbtCompound n) {
        this.n = n;
    }

    public static HotelGuest of(Dreamer d) {
        if (!d.memory.contains("hotel", NbtElement.COMPOUND_TYPE)) {
            d.memory.put("hotel", new NbtCompound());
        }
        return new HotelGuest(d.memory.getCompound("hotel"));
    }

    /** Whether there is a record of this dreamer at all. To ask for the record itself begins one, and nobody is to have one who has never heard of the hotel. */
    public static boolean written(Dreamer d) {
        return d.memory.contains("hotel", NbtElement.COMPOUND_TYPE);
    }

    public static HotelGuest of(PlayerEntity player) {
        return of(DreamerState.of(player));
    }

    // ------------------------------------------------------------------------------------------------ how one stands with the hotel

    /** Whether the hotel exists for this dreamer at all: the door with the number 1 has stood in their dream. */
    public boolean open() {
        return this.n.getBoolean("open");
    }

    public void setOpen() {
        this.n.putBoolean("open", true);
    }

    /** Whether they have been inside, and have been given the card. */
    public boolean known() {
        return this.n.getBoolean("known");
    }

    public void setKnown() {
        this.n.putBoolean("known", true);
    }

    /** The guest card: 0 for none, 1 bronze, 2 silver, 3 gold, 4 black, 5 for a permanent guest. */
    public int card() {
        return this.n.getInt("card");
    }

    public void setCard(int step) {
        this.n.putInt("card", Math.max(this.card(), step));
    }

    /** The highest landing reached, 0 for the lobby. */
    public int landing() {
        return this.n.getInt("landing");
    }

    public void reach(int landing) {
        this.n.putInt("landing", Math.max(this.landing(), landing));
    }

    /** What has been met, by name: a kind of room, one of the staff, a rule. The booklet and the book are filled by it. */
    public boolean met(String what) {
        for (NbtElement e : this.n.getList("met", NbtElement.STRING_TYPE)) {
            if (e.asString().equals(what)) {
                return true;
            }
        }
        return false;
    }

    /** Returns true the first time. */
    public boolean meet(String what) {
        if (this.met(what)) {
            return false;
        }
        NbtList list = this.n.getList("met", NbtElement.STRING_TYPE);
        list.add(NbtString.of(what));
        this.n.put("met", list);
        return true;
    }

    public List<String> allMet() {
        List<String> out = new ArrayList<>();
        for (NbtElement e : this.n.getList("met", NbtElement.STRING_TYPE)) {
            out.add(e.asString());
        }
        return out;
    }

    // ------------------------------------------------------------------------------------------------ money

    /** Tips on the account at the desk. */
    public int tips() {
        return this.n.getInt("tips");
    }

    public void addTips(int by) {
        this.n.putInt("tips", Math.max(0, this.tips() + by));
    }

    /** Dreams held as a deposit for the stay that goes on, or for the card that lies under a pillow. */
    public int deposit() {
        return this.n.getInt("deposit");
    }

    public void setDeposit(int dreams) {
        this.n.putInt("deposit", dreams);
    }

    /** Dreams that could not be given back for want of a vial: they count towards the next deposit. */
    public int credit() {
        return this.n.getInt("credit");
    }

    public void setCredit(int dreams) {
        this.n.putInt("credit", dreams);
    }

    // ------------------------------------------------------------------------------------------------ the card under the pillow

    /** Under which bed the card lies, or null. */
    public BlockPos pillow(String world) {
        return this.n.contains("pillow") && this.n.getString("pillowWorld").equals(world) ? BlockPos.fromLong(this.n.getLong("pillow")) : null;
    }

    /** Where the card lies, in whatever world that is; only while it lies somewhere. */
    public BlockPos pillow() {
        return BlockPos.fromLong(this.n.getLong("pillow"));
    }

    public boolean pillowed() {
        return this.n.contains("pillow");
    }

    public void setPillow(String world, BlockPos bed) {
        this.n.putString("pillowWorld", world);
        this.n.putLong("pillow", bed.asLong());
    }

    public void clearPillow() {
        this.n.remove("pillow");
        this.n.remove("pillowWorld");
    }

    /** When the card was last seen on its owner, by the time of the waking world. */
    public long cardSeen() {
        return this.n.getLong("cardSeen");
    }

    public void setCardSeen(long time) {
        this.n.putLong("cardSeen", time);
    }

    /** The stay the guest is in, or was in when the world went down; 0 for none. */
    public int stay() {
        return this.n.getInt("stay");
    }

    public void setStay(int id) {
        this.n.putInt("stay", id);
    }

    /** Companions have paid for this one to come back tonight: the stay they are called to, 0 for none. */
    public int recalled() {
        return this.n.getInt("recalled");
    }

    public void setRecalled(int stay) {
        this.n.putInt("recalled", stay);
    }

    // ------------------------------------------------------------------------------------------------ what is kept for the guest

    /** The cloakroom: what lies there lies there till it is taken, however the nights end. */
    public List<ItemStack> store() {
        return this.read("store", Cloakroom.MOST);
    }

    public void setStore(List<ItemStack> stacks) {
        this.write("store", stacks);
    }

    /** What is to be at the bed on waking, whatever happens. */
    public List<ItemStack> forBed() {
        return this.read("bed", 3);
    }

    public void setForBed(List<ItemStack> stacks) {
        this.write("bed", stacks);
    }

    /** What a bellhop ran away with: it waits in the lost and found. */
    public List<ItemStack> lost() {
        return this.read("lost", 9);
    }

    public void setLost(List<ItemStack> stacks) {
        this.write("lost", stacks);
    }

    /** The night, by its number, the bellhop last brought something out of the cloakroom. */
    public long served() {
        return this.n.contains("served") ? this.n.getLong("served") : -1L;
    }

    public void setServed(long night) {
        this.n.putLong("served", night);
    }

    private List<ItemStack> read(String key, int size) {
        List<ItemStack> out = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            out.add(ItemStack.EMPTY);
        }
        for (NbtElement e : this.n.getList(key, NbtElement.COMPOUND_TYPE)) {
            NbtCompound c = (NbtCompound)e;
            int slot = c.getByte("Slot") & 255;
            if (slot < size) {
                out.set(slot, ItemStack.fromNbt(c));
            }
        }
        return out;
    }

    private void write(String key, List<ItemStack> stacks) {
        NbtList list = new NbtList();
        for (int i = 0; i < stacks.size(); i++) {
            if (!stacks.get(i).isEmpty()) {
                NbtCompound c = new NbtCompound();
                c.putByte("Slot", (byte)i);
                stacks.get(i).writeNbt(c);
                list.add(c);
            }
        }
        this.n.put(key, list);
    }

    public NbtCompound raw() {
        return this.n;
    }
}
