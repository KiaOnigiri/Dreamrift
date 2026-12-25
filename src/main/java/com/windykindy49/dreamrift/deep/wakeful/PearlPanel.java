package com.windykindy49.dreamrift.deep.wakeful;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.Memory;
import com.windykindy49.dreamrift.deep.net.DeepNet;
import java.util.List;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

/**
 * The pearl table. Each has but one place on all the tables there are: what one lays on the one at home lies on the one under the dome as well, and the other way about. That is how a sword comes down
 * into the deep. Things are woken, and choose what they will remember, only down there, in the dry.
 */
public class PearlPanel extends ScreenHandler {
    public static final ScreenHandlerType<PearlPanel> TYPE = Registry.register(Registries.SCREEN_HANDLER, Dreamrift.id("deep_pearl_table"), new ScreenHandlerType<>(PearlPanel::new, FeatureFlags.VANILLA_FEATURES));
    public static final int THING_X = 43, THING_Y = 32, PEARLS_X = 43, PEARLS_Y = 63, POCKETS_X = 62, POCKETS_Y = 136;
    /** What a button of the panel asks for: to wake it, to let it sleep again; from CHOOSE on, a memory by its number; from LET_GO on, that one of those that are awake sleep that does not lie here. (The number goes in a byte.) */
    public static final int WAKE = 0, SLEEP = 1, CHOOSE = 10, LET_GO = 100;
    private final Inventory table;
    private final ScreenHandlerContext at;
    private final PlayerEntity player;

    static void init() {
    }

    public PearlPanel(int sync, PlayerInventory pockets) {
        this(sync, pockets, new SimpleInventory(2), ScreenHandlerContext.EMPTY);
    }

    private PearlPanel(int sync, PlayerInventory pockets, Inventory table, ScreenHandlerContext at) {
        super(TYPE, sync);
        this.table = table;
        this.at = at;
        this.player = pockets.player;
        this.addSlot(new Slot(table, 0, THING_X, THING_Y) {
            @Override
            public boolean canInsert(ItemStack stack) {
                return Wake.can(stack);
            }

            @Override
            public int getMaxItemCount() {
                return 1;
            }
        });
        this.addSlot(new Slot(table, 1, PEARLS_X, PEARLS_Y) {
            @Override
            public boolean canInsert(ItemStack stack) {
                return stack.isOf(DeepThings.PEARL);
            }
        });
        for (int row = 0; row < 3; row++) {
            for (int c = 0; c < 9; c++) {
                this.addSlot(new Slot(pockets, c + row * 9 + 9, POCKETS_X + c * 18, POCKETS_Y + row * 18));
            }
        }
        for (int c = 0; c < 9; c++) {
            this.addSlot(new Slot(pockets, c, POCKETS_X + c * 18, POCKETS_Y + 58));
        }
    }

    public static void open(ServerPlayerEntity player, BlockPos pos) {
        player.openHandledScreen(new SimpleNamedScreenHandlerFactory((sync, pockets, who) -> new PearlPanel(sync, pockets, new Place(player), ScreenHandlerContext.create(player.getWorld(), pos)),
            Text.translatable("block.dreamrift.deep_pearl_table")));
        tell(player);
    }

    /** Whether things wake here: in the deep, where it is dry. */
    public static boolean works(PlayerEntity player) {
        return Deep.is(player.getWorld()) && player instanceof ServerPlayerEntity p && Memory.sheltered(p) && player.getY() < Deep.SURFACE;
    }

    public ItemStack thing() {
        return this.table.getStack(0);
    }

    public int pearls() {
        return this.table.getStack(1).getCount();
    }

    /** All that the panel shows besides what lies in it. */
    static void tell(ServerPlayerEntity player) {
        Things all = Things.of(player);
        Things.Thing t = all.get(all.lies);
        List<Memories> offers = t != null && t.ready() ? Things.offers(all.lies, t) : List.of();
        DeepNet.things(player, all, t, offers, works(player));
    }

    @Override
    public boolean onButtonClick(PlayerEntity who, int id) {
        if (!(who instanceof ServerPlayerEntity p)) {
            return false;
        }
        Things all = Things.of(p);
        boolean done;
        if (id == SLEEP) {
            done = all.sleep(p);
        } else if (id >= LET_GO) {
            done = all.letGo(p, id - LET_GO);
        } else if (!works(p)) {
            return false;
        } else {
            done = id == WAKE ? all.wake(p) : id >= CHOOSE && id - CHOOSE < Memories.values().length && all.choose(p, Memories.values()[id - CHOOSE].id());
        }
        if (done) {
            this.sendContentUpdates();
            tell(p);
        }
        return done;
    }

    @Override
    public ItemStack quickMove(PlayerEntity who, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasStack()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getStack(), was = stack.copy();
        if (index < 2 ? !this.insertItem(stack, 2, this.slots.size(), true) : !(stack.isOf(DeepThings.PEARL) ? this.insertItem(stack, 1, 2, false) : Wake.can(stack) && this.insertItem(stack, 0, 1, false))) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setStack(ItemStack.EMPTY);
        } else {
            slot.markDirty();
        }
        slot.onTakeItem(who, stack);
        return was;
    }

    @Override
    public boolean canUse(PlayerEntity who) {
        return canUse(this.at, who, DeepThings.PEARL_TABLE);
    }

    /** One's place on every table. */
    private record Place(ServerPlayerEntity player) implements Inventory {
        private Things all() {
            return Things.of(this.player);
        }

        @Override
        public int size() {
            return 2;
        }

        @Override
        public boolean isEmpty() {
            return this.all().lies.isEmpty() && this.all().pearls.isEmpty();
        }

        @Override
        public ItemStack getStack(int i) {
            return i == 0 ? this.all().lies : this.all().pearls;
        }

        @Override
        public ItemStack removeStack(int i, int amount) {
            ItemStack off = this.getStack(i).split(amount);
            this.setStack(i, this.getStack(i).isEmpty() ? ItemStack.EMPTY : this.getStack(i));
            return off;
        }

        @Override
        public ItemStack removeStack(int i) {
            ItemStack off = this.getStack(i);
            this.setStack(i, ItemStack.EMPTY);
            return off;
        }

        @Override
        public void setStack(int i, ItemStack stack) {
            if (i == 0) {
                this.all().lies = stack;
            } else {
                this.all().pearls = stack;
            }
            this.markDirty();
        }

        @Override
        public void markDirty() {
            this.all().save();
            tell(this.player);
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
