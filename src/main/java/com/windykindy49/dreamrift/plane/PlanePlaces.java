package com.windykindy49.dreamrift.plane;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.block.PlaceBlocks;
import com.windykindy49.dreamrift.block.PlaneThings;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Gaze;
import com.windykindy49.dreamrift.core.Gifts;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOfferList;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

/**
 * The places of the plane that do something of themselves: the lighthouse, the reading room, the mirror lake, the shoal of the lost
 * with its trader. None of them is a fight; each is used where it stands.
 */
public final class PlanePlaces {
    /** What a lighthouse takes to be lit, how long it burns, and how far around itself it charts. */
    public static int LIGHT_COST = 8, BURNS = 72000, CHARTS = 420;
    /** How many dreams can lie washed up, and how many things one dreamer can have with the trader of the lost. */
    public static int POOL_MOST = 256, LOST_MOST = 9;

    private PlanePlaces() {
    }

    // ------------------------------------------------------------------------------------------------ the lighthouse

    /** The lamp that stands over a hearth: straight up, within the height of a tower. */
    public static BlockPos lampOver(World world, BlockPos hearth) {
        for (int up = 1; up <= 16; up++) {
            for (BlockPos p : BlockPos.iterate(hearth.add(-1, up, -1), hearth.add(1, up, 1))) {
                if (world.getBlockState(p).isOf(ModBlocks.LIGHTHOUSE_LAMP)) {
                    return p.toImmutable();
                }
            }
        }
        return null;
    }

    public static boolean lit(World world, BlockPos hearth) {
        BlockState state = world.getBlockState(hearth);
        return state.isOf(ModBlocks.LIGHTHOUSE_HEARTH) && state.get(PlaceBlocks.LIT);
    }

    /** How near the keeper must stand to the lighthouse to take fire from it, and how near they must stay while it is carried. */
    public static double KEEP_NEAR = 8.0, KEEP_REACH = 12.0;

    /**
     * One reaches into the hearth of a lighthouse that burns. Its fire can be carried to another lighthouse, but only while someone
     * else stays by this one to keep it: that one is the keeper, and if they leave, the carried fire goes out.
     */
    public static boolean takeFire(ServerPlayerEntity player, BlockPos hearth) {
        ServerWorld world = player.getServerWorld();
        if (player.getInventory().count(ModItems.LIGHTHOUSE_FIRE) > 0) {
            player.sendMessage(Text.translatable("message.dreamrift.lighthouse.burning").formatted(Formatting.GRAY), true);
            return false;
        }
        ServerPlayerEntity keeper = null;
        for (ServerPlayerEntity other : world.getPlayers()) {
            if (other != player && SleepManager.isDreaming(other) && !other.isSpectator() && other.squaredDistanceTo(hearth.getX() + 0.5, hearth.getY(), hearth.getZ() + 0.5) <= KEEP_NEAR * KEEP_NEAR
                && (keeper == null || other.squaredDistanceTo(player) < keeper.squaredDistanceTo(player))) {
                keeper = other;
            }
        }
        if (keeper == null) {
            player.sendMessage(Text.translatable("message.dreamrift.fire.alone").formatted(Formatting.GRAY), true);
            return false;
        }
        ItemStack fire = new ItemStack(ModItems.LIGHTHOUSE_FIRE);
        fire.getOrCreateNbt().putLong("From", hearth.asLong());
        fire.getNbt().putUuid("Keeper", keeper.getUuid());
        fire.getNbt().putString("KeeperName", keeper.getGameProfile().getName());
        if (!player.getInventory().insertStack(fire)) {
            player.sendMessage(Text.translatable("message.dreamrift.fire.hands").formatted(Formatting.GRAY), true);
            return false;
        }
        world.playSound(null, hearth, ModSounds.LIGHTHOUSE_LIGHT, SoundCategory.BLOCKS, 0.8F, 1.5F);
        player.sendMessage(Text.translatable("message.dreamrift.fire.taken", keeper.getGameProfile().getName()).formatted(Formatting.GOLD), false);
        keeper.sendMessage(Text.translatable("message.dreamrift.fire.keep", player.getGameProfile().getName()).formatted(Formatting.GOLD), false);
        Sonnik.learn(player, "pair_orders");
        Sonnik.learn(keeper, "pair_orders");
        return true;
    }

    /** Whether carried fire still burns: its lighthouse is lit, and its keeper is by it. If not, why not. */
    public static String fireFails(ServerPlayerEntity holder, ItemStack fire) {
        if (!fire.hasNbt() || !Plane.is(holder.getWorld())) {
            return "left";
        }
        BlockPos from = BlockPos.fromLong(fire.getNbt().getLong("From"));
        ServerWorld world = holder.getServerWorld();
        if (world.isChunkLoaded(from.getX() >> 4, from.getZ() >> 4) && !lit(world, from)) {
            return "out";
        }
        ServerPlayerEntity keeper = holder.getServer().getPlayerManager().getPlayer(fire.getNbt().getUuid("Keeper"));
        if (keeper == null || !SleepManager.isDreaming(keeper) || keeper.getWorld() != world
            || keeper.squaredDistanceTo(from.getX() + 0.5, from.getY(), from.getZ() + 0.5) > KEEP_REACH * KEEP_REACH) {
            return "keeper";
        }
        return null;
    }

    /** Dreams are laid in the hearth of a lighthouse. Returns whether it is lit by this. */
    public static boolean light(ServerPlayerEntity player, BlockPos hearth) {
        ServerWorld world = player.getServerWorld();
        // (asked of a place where no hearth stands, it does nothing and takes nothing)
        if (!world.getBlockState(hearth).isOf(ModBlocks.LIGHTHOUSE_HEARTH)) {
            return false;
        }
        if (lit(world, hearth)) {
            takeFire(player, hearth);
            return false;
        }
        // fire carried here from another lighthouse lights this one for nothing: that is the order for two
        ItemStack fire = ItemStack.EMPTY;
        for (int i = 0; i < player.getInventory().size(); i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (stack.isOf(ModItems.LIGHTHOUSE_FIRE) && stack.hasNbt() && stack.getNbt().getLong("From") != hearth.asLong()) {
                fire = stack;
            }
        }
        if (fire.isEmpty() && player.getInventory().count(ModItems.DREAM) < LIGHT_COST && !player.isCreative()) {
            player.sendMessage(Text.translatable("message.dreamrift.lighthouse.cost", LIGHT_COST).formatted(Formatting.GRAY), true);
            return false;
        }
        java.util.UUID keeper = fire.isEmpty() ? null : fire.getNbt().getUuid("Keeper");
        if (!fire.isEmpty()) {
            fire.decrement(1);
        } else if (!player.isCreative()) {
            player.getInventory().remove(s -> s.isOf(ModItems.DREAM), LIGHT_COST, player.playerScreenHandler.getCraftingInput());
        }
        world.setBlockState(hearth, world.getBlockState(hearth).with(PlaceBlocks.LIT, true), 3);
        BlockPos lamp = lampOver(world, hearth);
        if (lamp != null) {
            world.setBlockState(lamp, world.getBlockState(lamp).with(PlaceBlocks.LIT, true), 3);
        }
        world.scheduleBlockTick(hearth, ModBlocks.LIGHTHOUSE_HEARTH, BURNS);
        world.playSound(null, hearth, ModSounds.LIGHTHOUSE_LIGHT, SoundCategory.BLOCKS, 2.0F, 1.0F);
        world.spawnParticles(ModParticles.DREAM_DUST, hearth.getX() + 0.5, hearth.getY() + 1.2, hearth.getZ() + 0.5, 40, 0.4, 1.5, 0.4, 0.05);
        if (keeper != null) {
            ServerPlayerEntity kept = player.getServer().getPlayerManager().getPlayer(keeper);
            SandmanShop.paired(player);
            DreamerState.of(player).bump("fires_carried", 1);
            player.sendMessage(Text.translatable("message.dreamrift.fire.brought").formatted(Formatting.GOLD), false);
            Sonnik.learn(player, "pair_orders");
            if (kept != null) {
                SandmanShop.paired(kept);
                DreamerState.of(kept).bump("lighthouses_kept", 1);
                kept.sendMessage(Text.translatable("message.dreamrift.fire.arrived", player.getGameProfile().getName()).formatted(Formatting.GOLD), false);
                Sonnik.learn(kept, "pair_orders");
            }
        }
        Dreamer d = DreamerState.of(player);
        d.bump("lighthouses_lit", 1);
        if (d.known.add("lit.zone" + PlaneField.zone(hearth.getX(), hearth.getZ()))) {
            com.windykindy49.dreamrift.core.Stars.earn(player, "lighthouse");
        }
        d.earned.add(Gifts.INSPIRATION);
        SandmanShop.lit(player);
        int charted = chart(player, hearth);
        player.sendMessage(Text.translatable("message.dreamrift.lighthouse.lit", charted).formatted(Formatting.GOLD), false);
        Sonnik.learn(player, "lighthouse");
        return true;
    }

    public static void goOut(ServerWorld world, BlockPos hearth) {
        if (!lit(world, hearth)) {
            return;
        }
        world.setBlockState(hearth, world.getBlockState(hearth).with(PlaceBlocks.LIT, false), 3);
        BlockPos lamp = lampOver(world, hearth);
        if (lamp != null) {
            world.setBlockState(lamp, world.getBlockState(lamp).with(PlaceBlocks.LIT, false), 3);
        }
    }

    /** What a place is called on a compass: a name its maker gave it, or, for a place of the plane, what it is. */
    public static Text nameOf(String name) {
        return name.startsWith("@") ? Text.translatable("place.dreamrift." + name.substring(1)) : Text.literal(name);
    }

    /** Writes a place onto a dreamer's compass that it never lets go of. */
    public static boolean pin(Dreamer d, BlockPos pos, String what) {
        return put(d, pos, what);
    }

    private static boolean put(Dreamer d, BlockPos pos, String what) {
        NbtList list = PlaneThings.Waypost.known(d);
        for (NbtElement e : list) {
            if (((NbtCompound)e).getLong("pos") == pos.asLong()) {
                return false;
            }
        }
        NbtCompound w = new NbtCompound();
        w.putLong("pos", pos.asLong());
        w.putString("name", "@" + what);
        list.add(w);
        PlaneThings.Waypost.trim(list);
        d.memory.put("wayposts", list);
        return true;
    }

    /** Whether what an island is meant to bear stands on it: where a stream cuts through its middle there was no room, and nothing was built. */
    public static boolean stands(PlaneField.Island island) {
        // nor where another island lies against this one: what stands on that one would stand in the way
        if (!PlaneField.alone(island, -2)) {
            return false;
        }
        for (int dz = -2; dz <= 2; dz++) {
            for (int dx = -2; dx <= 2; dx++) {
                if (!island.covers(island.x() + dx, island.z() + dz) || PlaneField.stream(island.x() + dx, island.z() + dz)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * How the shelves of a reading room stand on its island: for each of its three rows, how far the row runs to either side of its middle
     * (-1 for no row). The fullest way of standing them is taken that leaves every part of the island still to be walked to: no row may
     * cut the island in two or shut a corner of it off.
     */
    public static int[] shelfRows(PlaneField.Island island) {
        int[][] ways = {{2, 2, 2}, {2, 2, 1}, {1, 2, 2}, {1, 2, 1}, {1, 1, 1}, {-1, 2, -1}, {-1, 1, -1}, {-1, 0, -1}};
        int open = reached(island, new int[]{-1, -1, -1});
        for (int[] way : ways) {
            int shelves = 0;
            for (int row = -1; row <= 1; row++) {
                for (int dx = -way[row + 1]; dx <= way[row + 1]; dx++) {
                    shelves += shelfGround(island, dx, row) ? 1 : 0;
                }
            }
            if (reached(island, way) == open - shelves) {
                return way;
            }
        }
        return new int[]{-1, 0, -1};
    }

    private static boolean shelfGround(PlaneField.Island island, int dx, int row) {
        int x = island.x() + dx, z = island.z() + row * 3;
        return island.covers(x, z) && !PlaneField.stream(x, z);
    }

    /** How much of the island can be walked to from beside its middle, with the shelves standing this way. */
    private static int reached(PlaneField.Island island, int[] way) {
        int r = island.radius() + 2, side = r * 2 + 1;
        boolean[] seen = new boolean[side * side];
        java.util.ArrayDeque<int[]> queue = new java.util.ArrayDeque<>();
        // the square about the middle is whole ground; the cell beside the middle shelf is never a shelf
        queue.add(new int[]{0, 1});
        seen[(1 + r) * side + r] = true;
        int count = 0;
        while (!queue.isEmpty()) {
            int[] at = queue.poll();
            count++;
            for (int[] step : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                int dx = at[0] + step[0], dz = at[1] + step[1];
                if (Math.abs(dx) > r || Math.abs(dz) > r || seen[(dz + r) * side + dx + r] || !island.covers(island.x() + dx, island.z() + dz)) {
                    continue;
                }
                boolean shelf = dz % 3 == 0 && Math.abs(dz) <= 3 && Math.abs(dx) <= way[dz / 3 + 1] && shelfGround(island, dx, dz / 3);
                if (!shelf) {
                    seen[(dz + r) * side + dx + r] = true;
                    queue.add(new int[]{dx, dz});
                }
            }
        }
        return count;
    }

    /**
     * A lit lighthouse writes down what lies about it: the nearest of each kind of place within its reach goes onto the moon compass
     * of whoever lit it. Returns how many were new.
     */
    public static int chart(ServerPlayerEntity player, BlockPos around) {
        Dreamer d = DreamerState.of(player);
        int x = around.getX(), z = around.getZ(), level = PlaneField.level(x, z) + 1, found = 0;
        java.util.Map<String, BlockPos> nearest = new java.util.LinkedHashMap<>();
        java.util.function.BiConsumer<String, BlockPos> note = (what, pos) -> {
            BlockPos had = nearest.get(what);
            double far = pos.getSquaredDistance(x, pos.getY(), z);
            if (far <= (double)CHARTS * CHARTS && far > 20.0 * 20.0 && (had == null || far < had.getSquaredDistance(x, had.getY(), z))) {
                nearest.put(what, pos);
            }
        };
        for (PlaneField.Island island : PlaneField.islands(x - CHARTS, z - CHARTS, x + CHARTS, z + CHARTS)) {
            String what = switch (island.kind()) {
                case PlaneField.LIGHTHOUSE -> "lighthouse";
                case PlaneField.READING -> "reading";
                case PlaneField.LAKE -> "lake";
                case PlaneField.SHOAL -> "shoal";
                case PlaneField.SHOP -> "shop";
                case PlaneField.MAZE -> "maze";
                default -> null;
            };
            if (what != null && (island.kind() == PlaneField.MAZE ? Maze.of(island) != null : stands(island))) {
                note.accept(what, new BlockPos(island.x(), level, island.z()));
            }
        }
        for (PlaneField.Backwater pool : PlaneField.backwaters(x - CHARTS, z - CHARTS, x + CHARTS, z + CHARTS)) {
            note.accept("backwater", new BlockPos(pool.x(), level, pool.z()));
        }
        for (Rapids.Course course : Rapids.near(x, z)) {
            note.accept("rapids", BlockPos.ofFloored(course.at(course.startIndex())));
        }
        for (java.util.Map.Entry<String, BlockPos> e : nearest.entrySet()) {
            if (put(d, e.getValue(), e.getKey())) {
                found++;
            }
        }
        return found;
    }

    // ------------------------------------------------------------------------------------------------ the reading room

    /** The island a spot stands on, or null. */
    public static PlaneField.Island islandAt(BlockPos pos) {
        for (PlaneField.Island island : PlaneField.islands(pos.getX() - 2, pos.getZ() - 2, pos.getX() + 2, pos.getZ() + 2)) {
            if (island.covers(pos.getX(), pos.getZ())) {
                return island;
            }
        }
        return null;
    }

    /** The whispering shelf of a reading room is read. Each room teaches each dreamer once. Returns the entry learnt, or null. */
    public static String read(ServerPlayerEntity player, BlockPos shelf) {
        Dreamer d = DreamerState.of(player);
        PlaneField.Island island = islandAt(shelf);
        String key = "read." + (island == null ? shelf.getX() + "_" + shelf.getZ() : island.x() + "_" + island.z());
        if (d.known.contains(key)) {
            player.sendMessage(Text.translatable("message.dreamrift.reading.read").formatted(Formatting.GRAY), true);
            return null;
        }
        d.known.add(key);
        d.bump("rooms_read", 1);
        player.getWorld().playSound(null, shelf, ModSounds.SHELF_WHISPER, SoundCategory.BLOCKS, 1.0F, 1.0F);
        Sonnik.learn(player, "reading_room");
        // of the story of the First Dreamer, the next page of the four that lie in such rooms
        com.windykindy49.dreamrift.core.FirstDreamer.find(player, com.windykindy49.dreamrift.core.FirstDreamer.ROOMS);
        String entry = Sonnik.learnRandom(player);
        if (entry == null) {
            // the book is full: the shelf gives a loose page to carry to someone whose book is not
            if (!player.getInventory().insertStack(new ItemStack(ModItems.SONNIK_PAGE))) {
                player.dropItem(new ItemStack(ModItems.SONNIK_PAGE), false);
            }
            player.sendMessage(Text.translatable("message.dreamrift.reading.full").formatted(Formatting.GOLD), true);
            return "";
        }
        return entry;
    }

    // ------------------------------------------------------------------------------------------------ the mirror lake

    /** A dreamer looks into the water of a mirror lake: the waking world under the island, from a height. */
    public static boolean lookDown(ServerPlayerEntity player, BlockPos water) {
        Dreamer d = DreamerState.of(player);
        ServerWorld below = player.getServer().getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(d.bodyWorld)));
        if (below == null || Gaze.looking(player)) {
            return false;
        }
        int x = water.getX(), z = water.getZ();
        below.getChunk(x >> 4, z >> 4);
        int top = below.getTopY(Heightmap.Type.MOTION_BLOCKING, x, z);
        boolean looks = Gaze.at(player, below, new Vec3d(x + 0.5, Math.min(below.getTopY() - 2, top + 40.0), z + 0.5), player.getYaw(), 90.0F);
        if (looks) {
            player.getWorld().playSound(null, water, ModSounds.MIRROR_LOOK, SoundCategory.BLOCKS, 0.9F, 1.0F);
            DreamerState.of(player).bump("lakes_looked", 1);
            Sonnik.learn(player, "mirror_lake");
        }
        return looks;
    }

    // ------------------------------------------------------------------------------------------------ the shoal of the lost

    public static List<ItemStack> rummage(ServerPlayerEntity player, BlockPos pos, BlockState state) {
        ServerWorld world = player.getServerWorld();
        if (!state.get(PlaceBlocks.LostHeap.FULL)) {
            player.sendMessage(Text.translatable("message.dreamrift.shoal.empty").formatted(Formatting.GRAY), true);
            return List.of();
        }
        world.setBlockState(pos, state.with(PlaceBlocks.LostHeap.FULL, false), 3);
        LootTable table = world.getServer().getLootManager().getLootTable(Dreamrift.id("gameplay/lost_heap"));
        List<ItemStack> loot = table.generateLoot(new LootContextParameterSet.Builder(world).add(LootContextParameters.ORIGIN, Vec3d.ofCenter(pos)).add(LootContextParameters.THIS_ENTITY, player)
            .luck(player.getLuck()).build(LootContextTypes.GIFT));
        for (ItemStack stack : loot) {
            ItemEntity item = new ItemEntity(world, pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5, stack.copy());
            item.setPickupDelay(5);
            world.spawnEntity(item);
        }
        world.playSound(null, pos, ModSounds.HEAP_RUMMAGE, SoundCategory.BLOCKS, 0.8F, 0.9F + world.random.nextFloat() * 0.2F);
        Sonnik.learn(player, "shoal");
        return loot;
    }

    /** Dreams lost into the void: half of them will wash up on the shoals, for whoever comes first. */
    public static void washUp(MinecraftServer server, int dreams) {
        DreamerState state = DreamerState.of(server);
        state.lostDreams = Math.min(POOL_MOST, state.lostDreams + dreams / 2);
        state.markDirty();
    }

    /** Lays some of the washed-up dreams on a shoal a walker has come to. Returns how many were laid. */
    public static int strew(ServerWorld plane, PlaneField.Island shoal) {
        DreamerState state = DreamerState.of(plane.getServer());
        BlockPos middle = new BlockPos(shoal.x(), PlaneField.level(shoal) + 1, shoal.z());
        if (state.lostDreams <= 0 || !plane.isChunkLoaded(middle)
            || plane.getEntitiesByClass(ItemEntity.class, new net.minecraft.util.math.Box(middle).expand(shoal.radius() + 2.0, 4.0, shoal.radius() + 2.0), e -> e.getStack().isOf(ModItems.DREAM)).size() >= 6) {
            return 0;
        }
        int laid = Math.min(state.lostDreams, 2 + plane.random.nextInt(4));
        double a = plane.random.nextDouble() * Math.PI * 2.0, far = plane.random.nextDouble() * (shoal.radius() - 2.5);
        BlockPos at = BlockPos.ofFloored(shoal.x() + 0.5 + Math.cos(a) * far, PlaneField.level(shoal) + 1, shoal.z() + 0.5 + Math.sin(a) * far);
        // on the shoal's own ground, not on a stream that laps over it: the stream would carry them off again
        if (!plane.getBlockState(at).isAir() || plane.getBlockState(at.down()).isAir() || PlaneField.stream(at.getX(), at.getZ())) {
            return 0;
        }
        ItemEntity item = new ItemEntity(plane, at.getX() + 0.5, at.getY() + 0.2, at.getZ() + 0.5, new ItemStack(ModItems.DREAM, laid), 0.0, 0.0, 0.0);
        item.setNeverDespawn();
        plane.spawnEntity(item);
        state.lostDreams -= laid;
        state.markDirty();
        return laid;
    }

    private static NbtList lost(Dreamer d) {
        return d.memory.getList("void_lost", NbtElement.COMPOUND_TYPE);
    }

    /** What this dreamer has let fall into the void, as the trader of the lost holds it. */
    public static List<ItemStack> lostOf(Dreamer d) {
        List<ItemStack> out = new ArrayList<>();
        for (NbtElement e : lost(d)) {
            ItemStack stack = ItemStack.fromNbt((NbtCompound)e);
            if (!stack.isEmpty()) {
                out.add(stack);
            }
        }
        return out;
    }

    /** Whatever falls off the plane is not gone: dreams wash up on the shoals, and a thing goes to the trader of the lost, in the name of whoever let it fall. */
    public static void sweep(ServerWorld plane) {
        for (Entity e : plane.getEntitiesByType(EntityType.ITEM, i -> i.getY() < PlaneField.fallBelow(i.getBlockX(), i.getBlockZ()) - 6.0 && i.isAlive())) {
            ItemEntity item = (ItemEntity)e;
            ItemStack stack = item.getStack();
            if (stack.isOf(ModItems.DREAM)) {
                washUp(plane.getServer(), stack.getCount() * 2);
            } else {
                Entity by = item.getOwner();
                ServerPlayerEntity owner = by instanceof ServerPlayerEntity p ? p : (ServerPlayerEntity)plane.getClosestPlayer(item.getX(), PlaneField.level(item.getBlockX(), item.getBlockZ()), item.getZ(), 64.0, false);
                if (owner != null) {
                    Dreamer d = DreamerState.of(owner);
                    NbtList list = lost(d);
                    list.add(stack.writeNbt(new NbtCompound()));
                    while (list.size() > LOST_MOST) {
                        list.remove(0);
                    }
                    d.memory.put("void_lost", list);
                }
            }
            item.discard();
        }
    }

    /** What the trader of the lost asks for a thing: little for common things, more for what is rare or was worked on. */
    public static int price(ItemStack stack) {
        int price = switch (stack.getRarity()) {
            case COMMON -> 2;
            case UNCOMMON -> 5;
            case RARE -> 9;
            default -> 14;
        };
        boolean worked = stack.hasEnchantments() || stack.hasCustomName() || stack.getSubNbt(com.windykindy49.dreamrift.forge.Forge.TAG) != null
            || stack.getSubNbt(com.windykindy49.dreamrift.core.Onirite.SETTING) != null;
        return Math.min(64, price + (worked ? 2 : 0) + stack.getCount() / 16);
    }

    public static TradeOfferList lostOffers(ServerPlayerEntity player) {
        TradeOfferList list = new TradeOfferList();
        for (ItemStack stack : lostOf(DreamerState.of(player))) {
            list.add(new TradeOffer(new ItemStack(ModItems.DREAM, price(stack)), ItemStack.EMPTY, stack, 0, 1, 0, 0.0F));
        }
        Sonnik.learn(player, "lost_trader");
        return list;
    }

    /** A thing has been bought back: the trader holds it no longer. */
    public static void reclaimed(ServerPlayerEntity player, TradeOffer offer) {
        Dreamer d = DreamerState.of(player);
        NbtList list = lost(d);
        for (int i = 0; i < list.size(); i++) {
            if (ItemStack.areEqual(ItemStack.fromNbt(list.getCompound(i)), offer.getSellItem())) {
                list.remove(i);
                break;
            }
        }
        d.memory.put("void_lost", list);
        d.bump("lost_reclaimed", 1);
    }
}
