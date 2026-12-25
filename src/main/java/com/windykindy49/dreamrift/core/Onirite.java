package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.block.OniriteBlocks;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import com.windykindy49.dreamrift.registry.ModTags;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

/**
 * What ripe onirite is made into, and how those things carry between the layers: the twin chest, the oniric setting, the memory
 * fastener and the globe with a dream in it.
 */
public final class Onirite {
    public static final String SETTING = "DreamSetting";
    public static final int SLOTS = 9, GLOBE = 5;
    private static final Map<UUID, Twin> TWINS = new HashMap<>();

    private Onirite() {
    }

    public static void init() {
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> TWINS.clear());
    }

    // ------------------------------------------------------------------------------------------------ the twin chest

    /** The nine places of someone's twin chest: one inventory, whichever of the two chests it is reached through. */
    public static final class Twin extends SimpleInventory {
        private final MinecraftServer server;
        private final UUID owner;
        private boolean loading;
        /** Guests who have it open now, and how much lay in it when each opened it. */
        private final Map<UUID, Integer> guests = new HashMap<>();

        Twin(MinecraftServer server, UUID owner) {
            super(SLOTS);
            this.server = server;
            this.owner = owner;
            Dreamer d = DreamerState.peek(server, owner);
            if (d != null && d.memory.contains("twin")) {
                DefaultedList<ItemStack> items = DefaultedList.ofSize(SLOTS, ItemStack.EMPTY);
                Inventories.readNbt(d.memory.getCompound("twin"), items);
                this.loading = true;
                for (int i = 0; i < SLOTS; i++) {
                    this.setStack(i, items.get(i));
                }
                this.loading = false;
            }
        }

        private int amount() {
            int n = 0;
            for (int i = 0; i < SLOTS; i++) {
                n += this.getStack(i).getCount();
            }
            return n;
        }

        @Override
        public void markDirty() {
            super.markDirty();
            if (this.loading) {
                return;
            }
            Dreamer d = DreamerState.peek(this.server, this.owner);
            if (d != null) {
                DefaultedList<ItemStack> items = DefaultedList.ofSize(SLOTS, ItemStack.EMPTY);
                for (int i = 0; i < SLOTS; i++) {
                    items.set(i, this.getStack(i));
                }
                d.memory.put("twin", Inventories.writeNbt(new NbtCompound(), items));
                DreamerState.of(this.server).markDirty();
            }
        }

        @Override
        public void onOpen(PlayerEntity player) {
            if (!player.getUuid().equals(this.owner) && DreamWorld.isDreamWorld(player.getWorld())) {
                this.guests.put(player.getUuid(), this.amount());
            }
        }

        @Override
        public void onClose(PlayerEntity player) {
            // what does not leave dreams is handed back: the chest will not carry it
            for (int i = 0; i < SLOTS; i++) {
                ItemStack stack = this.getStack(i);
                if (refused(stack)) {
                    this.setStack(i, ItemStack.EMPTY);
                    if (!player.getInventory().insertStack(stack)) {
                        player.dropItem(stack, false);
                    }
                    player.sendMessage(Text.translatable("message.dreamrift.twin.refused"), true);
                }
            }
            Integer before = this.guests.remove(player.getUuid());
            if (before != null && this.amount() < before) {
                Dreamer host = DreamerState.peek(this.server, this.owner);
                if (host != null) {
                    PlayerDreams.note(host, "taken.twin");
                }
            }
        }
    }

    /** Whether the chest will not carry this: dreams themselves, and the things made in dreams for the plane. */
    public static boolean refused(ItemStack stack) {
        return !stack.isEmpty() && stack.isIn(ModTags.STAYS_IN_DREAMS);
    }

    public static Twin twin(MinecraftServer server, UUID owner) {
        return TWINS.computeIfAbsent(owner, u -> new Twin(server, owner));
    }

    /** Where this dreamer's waking chest stands, as {world, pos}; null if they have none. */
    public static NbtCompound twinAt(Dreamer d) {
        return d.memory.contains("twin_at") ? d.memory.getCompound("twin_at") : null;
    }

    /** Whether one more twin chest may be set down by this player here; a message key's end if not. */
    public static String cannotPlaceTwin(ServerPlayerEntity player) {
        if (DreamWorld.isDreamWorld(player.getWorld()) || Plane.is(player.getWorld())) {
            return "in_dream";
        }
        return twinAt(DreamerState.of(player)) != null ? "second" : null;
    }

    public static void twinPlaced(ServerPlayerEntity player, BlockPos pos) {
        Dreamer d = DreamerState.of(player);
        NbtCompound at = new NbtCompound();
        at.putString("world", player.getWorld().getRegistryKey().getValue().toString());
        at.putLong("pos", pos.asLong());
        d.memory.put("twin_at", at);
        player.getWorld().playSound(null, pos, ModSounds.TWIN_OPEN, SoundCategory.BLOCKS, 0.8F, 0.8F);
        Sonnik.learn(player, "twin_chest");
    }

    /** The waking chest is gone: what lay in the nine places falls out there, and the twin will not stand in the next dream. */
    public static void twinBroken(ServerWorld world, UUID owner, BlockPos pos) {
        Dreamer d = DreamerState.peek(world.getServer(), owner);
        if (d == null) {
            return;
        }
        NbtCompound at = twinAt(d);
        if (at == null || at.getLong("pos") != pos.asLong() || !at.getString("world").equals(world.getRegistryKey().getValue().toString())) {
            return;
        }
        Twin twin = twin(world.getServer(), owner);
        for (int i = 0; i < SLOTS; i++) {
            ItemStack stack = twin.removeStack(i);
            if (!stack.isEmpty()) {
                net.minecraft.block.Block.dropStack(world, pos, stack);
            }
        }
        twin.markDirty();
        d.memory.remove("twin_at");
        DreamerState.of(world.getServer()).markDirty();
        // the twin in the dream, if the owner is dreaming now, goes with it
        ServerWorld dreams = DreamWorld.world(world.getServer());
        if (dreams != null) {
            for (long packed : d.memory.getLongArray("twin_dream_all")) {
                BlockPos twinPos = BlockPos.fromLong(packed);
                if (dreams.getBlockState(twinPos).isOf(ModBlocks.TWIN_CHEST)) {
                    dreams.setBlockState(twinPos, Blocks.AIR.getDefaultState(), 3);
                    dreams.spawnParticles(ModParticles.DREAM_DUST, twinPos.getX() + 0.5, twinPos.getY() + 0.5, twinPos.getZ() + 0.5, 16, 0.3, 0.3, 0.3, 0.02);
                }
            }
        }
        d.memory.remove("twin_dream");
        d.memory.remove("twin_dream_all");
    }

    /** Why this player cannot open that owner's chest here, as the end of a message key; null if they can. */
    public static String cannotOpen(ServerPlayerEntity player, UUID owner) {
        if (player.getUuid().equals(owner) || !DreamWorld.isDreamWorld(player.getWorld())) {
            return null;
        }
        if (!Rules.yes(Rules.Row.CHEST)) {
            return "rule";
        }
        Dreamer host = DreamerState.peek(player.getServer(), owner);
        return host != null && PlayerDreams.sealed(player.getServer(), host) ? "sealed" : null;
    }

    public static boolean openTwin(ServerPlayerEntity player, UUID owner, BlockPos pos) {
        String no = cannotOpen(player, owner);
        if (no != null) {
            player.sendMessage(Text.translatable("message.dreamrift.twin." + no), true);
            return false;
        }
        Twin twin = twin(player.getServer(), owner);
        player.openHandledScreen(new SimpleNamedScreenHandlerFactory((syncId, inv, p) -> new GenericContainerScreenHandler(ScreenHandlerType.GENERIC_9X1, syncId, inv, twin, 1) {
            @Override
            public void onClosed(net.minecraft.entity.player.PlayerEntity by) {
                super.onClosed(by);
                by.getWorld().playSound(null, pos, ModSounds.TWIN_CLOSE, SoundCategory.BLOCKS, 0.7F, 1.0F);
            }
        }, Text.translatable("block.dreamrift.twin_chest")));
        player.getWorld().playSound(null, pos, ModSounds.TWIN_OPEN, SoundCategory.BLOCKS, 0.7F, 1.0F);
        Sonnik.learn(player, "twin_chest");
        return true;
    }

    // ------------------------------------------------------------------------------------------------ the setting

    /** Whether a thing can be put into a setting: a tool, a weapon or a piece of armour, not something that crosses anyway. */
    public static boolean settable(ItemStack stack) {
        return !stack.isEmpty() && stack.getMaxCount() == 1 && stack.isDamageable() && !stack.isIn(ModTags.CROSSES_LAYERS) && !isSet(stack);
    }

    public static boolean isSet(ItemStack stack) {
        return stack.hasNbt() && stack.getNbt().contains(SETTING);
    }

    /** The thing as it comes off the smithing table: in a setting that belongs to no one yet. */
    public static ItemStack set(ItemStack base) {
        ItemStack out = base.copy();
        out.getOrCreateNbt().put(SETTING, new NbtCompound());
        return out;
    }

    /** The setting takes its owner: whoever lifted the thing off the table. A setting made later puts the earlier one out. */
    public static void claim(PlayerEntity player, ItemStack stack) {
        if (!isSet(stack) || !(player instanceof ServerPlayerEntity sp) || stack.getNbt().getCompound(SETTING).containsUuid("Owner")) {
            return;
        }
        Dreamer d = DreamerState.of(sp);
        int serial = d.bump("settings_made", 1);
        NbtCompound tag = stack.getNbt().getCompound(SETTING);
        tag.putUuid("Owner", sp.getUuid());
        tag.putString("Name", sp.getGameProfile().getName());
        tag.putInt("Serial", serial);
        stack.getNbt().put(SETTING, tag);
        d.memory.putInt("setting", serial);
        Sonnik.learn(sp, "setting");
    }

    /**
     * Whether this thing goes with the player between the layers by its setting. A thing whose setting has been put out by a later
     * one loses it here, where it would have mattered.
     */
    public static boolean carries(PlayerEntity player, ItemStack stack) {
        // (a thing that has been woken in deep sleep goes with whoever woke it)
        if (com.windykindy49.dreamrift.deep.wakeful.Wake.goes(player, stack)) {
            return true;
        }
        if (!isSet(stack)) {
            return false;
        }
        claim(player, stack);
        NbtCompound tag = stack.getNbt().getCompound(SETTING);
        if (!tag.containsUuid("Owner") || !tag.getUuid("Owner").equals(player.getUuid())) {
            return false;
        }
        Dreamer d = DreamerState.of(player);
        if (tag.getInt("Serial") == d.memory.getInt("setting")) {
            return true;
        }
        stack.removeSubNbt(SETTING);
        return false;
    }

    // ------------------------------------------------------------------------------------------------ the fastener

    /** The island of the dreamer's own dream that stands about a spot: {x, y, z, key of its place}; null if none does. */
    private static long[] isleAt(Dreamer d, BlockPos pos) {
        long[] best = null;
        double bestD = (Visits.RADIUS + 4.0) * (Visits.RADIUS + 4.0);
        for (long[] isle : d.isles) {
            double dx = isle[0] - pos.getX(), dz = isle[2] - pos.getZ(), q = dx * dx + dz * dz;
            if (q < bestD && Math.abs(isle[1] - pos.getY()) <= 12) {
                bestD = q;
                best = isle;
            }
        }
        return best;
    }

    public static boolean ownDream(ServerPlayerEntity player, Dreamer d) {
        return DreamWorld.isDreamWorld(player.getWorld()) && SleepManager.isAsleep(player) && d.hostType.isEmpty() && d.guestOf == null && d.terror == null && !d.away;
    }

    /** A fastener is driven in where the player stands. Returns the end of a message key: "done", or why not. */
    public static String pin(ServerPlayerEntity player) {
        Dreamer d = DreamerState.of(player);
        if (!ownDream(player, d)) {
            return "not_own";
        }
        long[] isle = isleAt(d, player.getBlockPos());
        Visits.Place place = isle == null ? null : d.places.get(isle[3]);
        if (place == null) {
            return "no_place";
        }
        if (place.pinned) {
            return "already";
        }
        place.pinned = true;
        ServerWorld world = player.getServerWorld();
        BlockPos at = player.getBlockPos();
        if (world.getBlockState(at).isAir() && world.getBlockState(at.down()).isSideSolidFullSquare(world, at.down(), Direction.UP)) {
            world.setBlockState(at, ModBlocks.MEMORY_PIN.getDefaultState(), 3);
        }
        world.playSound(null, at, ModSounds.FASTENER_SET, SoundCategory.PLAYERS, 1.0F, 1.0F);
        world.spawnParticles(ModParticles.DREAM_DUST, at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, 20, 0.4, 0.4, 0.4, 0.03);
        d.bump("places_pinned", 1);
        Sonnik.learn(player, "fastener");
        return "done";
    }

    /** The head of a fastener is pulled out of an island: the place is let go, and the fastener comes back to the hand. */
    public static void unpin(ServerPlayerEntity player, BlockPos pos) {
        Dreamer d = DreamerState.of(player);
        if (!ownDream(player, d)) {
            return;
        }
        long[] isle = isleAt(d, pos);
        Visits.Place place = isle == null ? null : d.places.get(isle[3]);
        if (place != null && place.pinned) {
            place.pinned = false;
            ItemEntity item = new ItemEntity(player.getServerWorld(), pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5, new ItemStack(ModItems.MEMORY_FASTENER));
            item.setPickupDelay(0);
            player.getServerWorld().spawnEntity(item);
            player.sendMessage(Text.translatable("message.dreamrift.fastener.out"), true);
        }
    }

    // ------------------------------------------------------------------------------------------------ the globe

    /** Remembers the piece of the dream about a spot, five blocks each way: a palette of block states and the 125 places in it. */
    public static NbtCompound capture(ServerWorld world, BlockPos middle) {
        List<BlockState> palette = new ArrayList<>();
        int[] cells = new int[GLOBE * GLOBE * GLOBE];
        int half = GLOBE / 2, n = 0, solid = 0;
        for (int y = -1; y < GLOBE - 1; y++) {
            for (int z = -half; z <= half; z++) {
                for (int x = -half; x <= half; x++) {
                    BlockState state = world.getBlockState(middle.add(x, y, z));
                    // what is only there for the dreamer's sake does not go under glass
                    if (state.isOf(ModBlocks.TWIN_CHEST) || state.isOf(ModBlocks.DREAM_GAP) || state.getBlock() instanceof net.minecraft.block.BedBlock) {
                        state = Blocks.AIR.getDefaultState();
                    }
                    int at = palette.indexOf(state);
                    if (at < 0) {
                        at = palette.size();
                        palette.add(state);
                    }
                    cells[n++] = at;
                    solid += state.isAir() ? 0 : 1;
                }
            }
        }
        if (solid == 0) {
            return null;
        }
        NbtCompound scene = new NbtCompound();
        NbtList list = new NbtList();
        for (BlockState state : palette) {
            list.add(NbtHelper.fromBlockState(state));
        }
        scene.put("Palette", list);
        scene.putIntArray("Cells", cells);
        return scene;
    }

    /** The scene a globe item holds, or null. */
    public static NbtCompound scene(ItemStack stack) {
        NbtCompound be = stack.getSubNbt("BlockEntityTag");
        return be != null && be.contains("Scene") ? be.getCompound("Scene") : null;
    }

    // ------------------------------------------------------------------------------------------------ in the dream

    /** What of all this stands in the dreamer's own dream when it is built: the twin of the chest in the bedroom, the heads of the fasteners on their islands. */
    static void furnish(DreamWorld.Plan plan, ServerPlayerEntity player, Dreamer d, BlockPos o, List<BlockPos> centre) {
        d.memory.remove("twin_dream");
        d.memory.remove("twin_dream_all");
        // the dream is built as the dreamer's rooms look in the waking world, and a twin chest standing in one of them comes with it as a
        // plain copy. For a dreamer who has a twin chest every such copy is the twin; for one who has none it is not really there
        NbtCompound at = twinAt(d);
        List<BlockPos> copies = new ArrayList<>();
        for (int[] box : plan.boxes) {
            for (BlockPos c : BlockPos.iterate(box[0], box[1], box[2], box[3], box[4], box[5])) {
                if (plan.world.getBlockState(c).isOf(ModBlocks.TWIN_CHEST) && !copies.contains(c)) {
                    copies.add(c.toImmutable());
                }
            }
        }
        if (at == null) {
            for (BlockPos c : copies) {
                plan.set(c, Blocks.AIR.getDefaultState());
            }
            return;
        }
        if (!copies.isEmpty()) {
            copies.sort(java.util.Comparator.comparingDouble(c -> c.getSquaredDistance(o)));
            for (BlockPos c : copies) {
                if (plan.world.getBlockEntity(c) instanceof OniriteBlocks.TwinEntity be) {
                    be.owner = player.getUuid();
                    be.markDirty();
                }
            }
            d.memory.putLong("twin_dream", copies.get(0).asLong());
            d.memory.putLongArray("twin_dream_all", copies.stream().mapToLong(BlockPos::asLong).toArray());
            return;
        }
        if (centre.size() < 4) {
            return;
        }
        // the dreamer will stand on the spot of the room nearest the bed; the twin goes on another, and never where it would cut the room in two
        BlockPos stand = null;
        double best = Double.MAX_VALUE;
        for (BlockPos c : centre) {
            double q = c.getSquaredDistance(o);
            if (q >= 2.0 && q < best) {
                best = q;
                stand = c;
            }
        }
        if (stand == null) {
            return;
        }
        List<BlockPos> order = new ArrayList<>(centre);
        order.sort(java.util.Comparator.comparingDouble(c -> c.getSquaredDistance(o)));
        int tries = 0;
        for (BlockPos c : order) {
            if (c.equals(stand) || c.getSquaredDistance(o) < 4.0 || c.getSquaredDistance(stand) < 2.0 || !plan.world.getBlockState(c).isAir()
                || !plan.world.getOtherEntities(null, new net.minecraft.util.math.Box(c)).isEmpty()) {
                continue;
            }
            if (++tries > 10) {
                break;
            }
            BlockState was = plan.world.getBlockState(c);
            Direction facing = Direction.fromHorizontal(Math.floorMod(c.getX() * 7 + c.getZ() * 3, 4));
            for (Direction dir : Direction.Type.HORIZONTAL) {
                if (centre.contains(c.offset(dir))) {
                    facing = dir;
                    break;
                }
            }
            plan.set(c, ModBlocks.TWIN_CHEST.getDefaultState().with(OniriteBlocks.TwinChest.FACING, facing));
            Set<BlockPos> walk = PlayerDreams.reach(plan.world, List.of(stand), o);
            boolean whole = true;
            for (BlockPos other : centre) {
                whole &= other.equals(c) || walk.contains(other);
            }
            if (!whole) {
                plan.set(c, was);
                continue;
            }
            if (plan.world.getBlockEntity(c) instanceof OniriteBlocks.TwinEntity be) {
                be.owner = player.getUuid();
                be.markDirty();
            }
            plan.box(c, c);
            centre.remove(c);
            plan.spots.remove(c);
            d.memory.putLong("twin_dream", c.asLong());
            d.memory.putLongArray("twin_dream_all", new long[]{c.asLong()});
            return;
        }
    }

    /** For checks: the world a remembered position lies in. */
    public static ServerWorld worldOf(MinecraftServer server, NbtCompound at) {
        return server.getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(at.getString("world"))));
    }
}
