package com.windykindy49.dreamrift.hotel.wing;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.decoration.AbstractDecorationEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ChunkTicketType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameRules;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;

import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.own.Sight;

/**
 * A window with a view: a frame of two blocks by two, and always one of a pair. Through the one is seen what lies before the other, in whatever world and however far that
 * hangs, as it was a moment ago. Nothing goes through but the eyes.
 */
public class ViewEntity extends AbstractDecorationEntity {
    /** How long a look at the other place is good for while somebody is there anyway, and how long when the ground has to be fetched for it, in ticks; from how near it is taken for somebody. */
    public static int FRESH = 200, FAR = 2400;
    private static final double NEAR = 24.0;
    /** How far one sees out of it: ahead, to each side, down and up. */
    private static final int AHEAD = 30, ASIDE = 20, BELOW = 8, ABOVE = 14;
    private static final TrackedData<Integer> PAIR = DataTracker.registerData(ViewEntity.class, TrackedDataHandlerRegistry.INTEGER), SIDE = DataTracker.registerData(ViewEntity.class, TrackedDataHandlerRegistry.INTEGER),
        SHOWS = DataTracker.registerData(ViewEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final ChunkTicketType<ChunkPos> LOOKED_AT = ChunkTicketType.create("dreamrift_view", java.util.Comparator.comparingLong(ChunkPos::toLong), 60);
    /** For the eyes: the picture it shows, and how far it has come up. */
    public int shown;
    public float light, lightBefore;

    public ViewEntity(EntityType<? extends ViewEntity> type, World world) {
        super(type, world);
    }

    private ViewEntity(World world, BlockPos pos, Direction facing, int pair, int side) {
        super(WingThings.VIEW_ENTITY, world, pos);
        this.dataTracker.set(PAIR, pair);
        this.dataTracker.set(SIDE, side);
        this.setFacing(facing);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(PAIR, 0);
        this.dataTracker.startTracking(SIDE, 0);
        this.dataTracker.startTracking(SHOWS, 0);
    }

    public int pair() {
        return this.dataTracker.get(PAIR);
    }

    public int side() {
        return this.dataTracker.get(SIDE);
    }

    /** The picture (hotel/own/Sight) of what is before the other of the two; 0 for none yet. */
    public int shows() {
        return this.dataTracker.get(SHOWS);
    }

    @Override
    public int getWidthPixels() {
        return 32;
    }

    @Override
    public int getHeightPixels() {
        return 32;
    }

    @Override
    public void onPlace() {
        this.playSound(SoundEvents.BLOCK_GLASS_PLACE, 0.8F, 0.9F);
    }

    /** The end of the pair that it is. */
    private End end() {
        return new End(this.getWorld().getRegistryKey().getValue().toString(), this.getDecorationBlockPos(), this.facing);
    }

    @Override
    public void onBreak(Entity by) {
        if (this.getWorld() instanceof ServerWorld w) {
            Pairs.of(w.getServer()).take(this.pair(), this.side());
        }
        if (this.getWorld().getGameRules().getBoolean(GameRules.DO_ENTITY_DROPS)) {
            this.playSound(SoundEvents.BLOCK_GLASS_BREAK, 0.7F, 1.2F);
            if (!(by instanceof PlayerEntity p) || !p.isCreative()) {
                this.dropStack(of(this.pair(), this.side()));
            }
        }
    }

    @Override
    public ItemStack getPickBlockStack() {
        return of(this.pair(), this.side());
    }

    @Override
    public Packet<ClientPlayPacketListener> createSpawnPacket() {
        return new EntitySpawnS2CPacket(this, this.facing.getId(), this.getDecorationBlockPos());
    }

    @Override
    public void onSpawnPacket(EntitySpawnS2CPacket packet) {
        super.onSpawnPacket(packet);
        this.setFacing(Direction.byId(packet.getEntityData()));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld() instanceof ServerWorld w && !this.isRemoved() && (this.age + this.getId()) % 20 == 0) {
            if (this.age < 60) {
                Pairs.of(w.getServer()).put(this.pair(), this.side(), this.end());
            }
            this.look(w);
        }
    }

    /** Who has gone so far from it that they are not told of it any more, or has left the game, lets go of its picture as well: when they come back they have to be told anew. */
    @Override
    public void onStoppedTrackingBy(ServerPlayerEntity player) {
        super.onStoppedTrackingBy(player);
        Shot s = Shot.ALL.get(this.shot());
        if (s != null) {
            s.told.remove(player.getUuid());
        }
    }

    /** What is seen in it, among all that is seen in such windows. */
    private int shot() {
        return this.pair() * 2 + 1 - this.side();
    }

    /** Somebody stands before it: what there is to be seen is looked for and told. */
    private void look(ServerWorld w) {
        List<ServerPlayerEntity> near = w.getPlayers(p -> p.squaredDistanceTo(this) < NEAR * NEAR && (p.getX() - this.getX()) * this.facing.getOffsetX() + (p.getZ() - this.getZ()) * this.facing.getOffsetZ() > 0.0);
        End o = near.isEmpty() ? null : Pairs.of(w.getServer()).end(this.pair(), 1 - this.side());
        if (near.isEmpty()) {
            return;
        }
        if (o == null) {
            this.dataTracker.set(SHOWS, 0);
            return;
        }
        Shot s = Shot.of(w.getServer(), this.shot(), o);
        if (s == null) {
            return;
        }
        for (ServerPlayerEntity p : near) {
            if (s.told.add(p.getUuid())) {
                s.sight.tell(p);
            }
        }
        if (this.shows() != s.sight.id) {
            this.dataTracker.set(SHOWS, s.sight.id);
        }
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound n) {
        n.putInt("Pair", this.pair());
        n.putInt("Side", this.side());
        n.putInt("Facing", this.facing.getHorizontal());
        super.writeCustomDataToNbt(n);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound n) {
        this.dataTracker.set(PAIR, n.getInt("Pair"));
        this.dataTracker.set(SIDE, n.getInt("Side"));
        super.readCustomDataFromNbt(n);
        this.setFacing(Direction.fromHorizontal(n.getInt("Facing")));
    }

    // ------------------------------------------------------------------------------------------------ what was seen last

    /** Where the middle of such a window is that hangs before this cell, looking this way: on the wall, half a block up and to the left of the middle of the cell. */
    public static Vec3d middle(BlockPos cell, Direction facing) {
        Direction left = facing.rotateYCounterclockwise();
        return new Vec3d(cell.getX() + 0.5 - facing.getOffsetX() * 0.5 + left.getOffsetX() * 0.5, cell.getY() + 1.0, cell.getZ() + 0.5 - facing.getOffsetZ() * 0.5 + left.getOffsetZ() * 0.5);
    }

    /** Where one of the two hangs. */
    record End(String world, BlockPos pos, Direction facing) {
    }

    /** A look at what lies before one of the windows, and who has been told of it. */
    private static final class Shot {
        private static final Map<Integer, Shot> ALL = new HashMap<>();
        private static MinecraftServer whose;
        final Set<UUID> told = new HashSet<>();
        Sight sight;
        End end;
        long at, asked;

        static Shot of(MinecraftServer server, int key, End end) {
            if (whose != server) {
                whose = server;
                ALL.clear();
            }
            long now = server.getTicks();
            Shot s = ALL.get(key);
            if (s != null && s.sight != null && s.end.equals(end) && now - s.at < FRESH) {
                return s;
            }
            Identifier id = Identifier.tryParse(end.world);
            ServerWorld w = id == null ? null : server.getWorld(RegistryKey.of(RegistryKeys.WORLD, id));
            if (w == null) {
                return s != null && s.sight != null ? s : null;
            }
            int[] b = Sight.before(w, end.pos, end.facing, AHEAD, ASIDE, BELOW, ABOVE);
            boolean there = Sight.stands(w, b);
            if (!there) {
                if (s == null) {
                    ALL.put(key, s = new Shot());
                    s.end = end;
                }
                // nobody is there: the ground is fetched for a moment, though not every time anybody looks up
                if (s.sight == null || now - s.at > FAR) {
                    if (now - s.asked >= 40 || s.asked == 0L) {
                        s.asked = now;
                        for (int cx = b[0] >> 4; cx <= b[3] >> 4; cx++) {
                            for (int cz = b[2] >> 4; cz <= b[5] >> 4; cz++) {
                                w.getChunkManager().addTicket(LOOKED_AT, new ChunkPos(cx, cz), 1, new ChunkPos(cx, cz));
                            }
                        }
                    }
                }
                return s.sight == null || !s.end.equals(end) ? null : s;
            }
            Shot n = new Shot();
            n.end = end;
            n.at = now;
            n.sight = Sight.view(w, b, end.pos, end.facing);
            ALL.put(key, n);
            return n;
        }
    }

    /** Where the two of every pair hang, kept with the world. */
    public static final class Pairs extends PersistentState {
        private final Map<Integer, End[]> ends = new HashMap<>();
        private int next = 1;

        public static Pairs of(MinecraftServer server) {
            return server.getOverworld().getPersistentStateManager().getOrCreate(Pairs::read, Pairs::new, "dreamrift_views");
        }

        int fresh() {
            this.markDirty();
            return this.next++;
        }

        End end(int pair, int side) {
            End[] e = this.ends.get(pair);
            return e == null ? null : e[side & 1];
        }

        void put(int pair, int side, End end) {
            if (!end.equals(this.end(pair, side))) {
                this.ends.computeIfAbsent(pair, k -> new End[2])[side & 1] = end;
                this.next = Math.max(this.next, pair + 1);
                this.markDirty();
            }
        }

        void take(int pair, int side) {
            End[] e = this.ends.get(pair);
            if (e != null) {
                e[side & 1] = null;
                if (e[0] == null && e[1] == null) {
                    this.ends.remove(pair);
                }
                this.markDirty();
            }
        }

        private static Pairs read(NbtCompound n) {
            Pairs s = new Pairs();
            s.next = Math.max(1, n.getInt("next"));
            for (NbtElement e : n.getList("ends", NbtElement.COMPOUND_TYPE)) {
                NbtCompound c = (NbtCompound)e;
                s.ends.computeIfAbsent(c.getInt("pair"), k -> new End[2])[c.getInt("side") & 1] = new End(c.getString("world"), BlockPos.fromLong(c.getLong("pos")), Direction.fromHorizontal(c.getInt("facing")));
            }
            return s;
        }

        @Override
        public NbtCompound writeNbt(NbtCompound n) {
            n.putInt("next", this.next);
            NbtList l = new NbtList();
            this.ends.forEach((pair, two) -> {
                for (int i = 0; i < 2; i++) {
                    if (two[i] != null) {
                        NbtCompound c = new NbtCompound();
                        c.putInt("pair", pair);
                        c.putInt("side", i);
                        c.putString("world", two[i].world);
                        c.putLong("pos", two[i].pos.asLong());
                        c.putInt("facing", two[i].facing.getHorizontal());
                        l.add(c);
                    }
                }
            });
            n.put("ends", l);
            return n;
        }
    }

    // ------------------------------------------------------------------------------------------------ in the hand

    /** Both of a pair that is not numbered yet: it is given its number when the first of them is hung. */
    public static List<ItemStack> both() {
        long mark = java.util.concurrent.ThreadLocalRandom.current().nextLong();
        ItemStack a = new ItemStack(WingThings.VIEW), b = new ItemStack(WingThings.VIEW);
        for (ItemStack s : List.of(a, b)) {
            s.getOrCreateNbt().putLong("New", mark);
            s.getNbt().putInt("Side", s == a ? 0 : 1);
        }
        return List.of(a, b);
    }

    static ItemStack of(int pair, int side) {
        ItemStack s = new ItemStack(WingThings.VIEW);
        s.getOrCreateNbt().putInt("Pair", pair);
        s.getNbt().putInt("Side", side);
        return s;
    }

    /** The number of a pair by the mark both had when they were new: so either knows it, though the other be in a chest at the end of the world. */
    private static int numbered(long mark) {
        return 0x40000000 | (int)((mark ^ mark >>> 31) & 0x3FFFFFFFL);
    }

    /** The frame before it is hung. */
    public static class Frame extends Item {
        Frame(Settings settings) {
            super(settings);
        }

        /** The number of its pair: the same for both, whichever is hung first. */
        private static int pair(MinecraftServer server, ItemStack s) {
            NbtCompound n = s.getOrCreateNbt();
            if (n.contains("New")) {
                n.putInt("Pair", numbered(n.getLong("New")));
                n.remove("New");
            }
            if (!n.contains("Pair")) {
                n.putInt("Pair", Pairs.of(server).fresh());
            }
            return n.getInt("Pair");
        }

        @Override
        public ActionResult useOnBlock(ItemUsageContext c) {
            Direction d = c.getSide();
            BlockPos at = c.getBlockPos().offset(d);
            PlayerEntity p = c.getPlayer();
            ItemStack stack = c.getStack();
            World w = c.getWorld();
            if (d.getAxis().isVertical() || p != null && !p.canPlaceOn(at, d, stack) || Hotel.is(w)) {
                return ActionResult.FAIL;
            }
            if (new ItemPlacementContext(c).getBlockPos() == null) {
                return ActionResult.FAIL;
            }
            if (!(w instanceof ServerWorld sw)) {
                return ActionResult.SUCCESS;
            }
            ViewEntity e = new ViewEntity(w, at, d, pair(sw.getServer(), stack), stack.getNbt().getInt("Side") & 1);
            if (!e.canStayAttached()) {
                return ActionResult.CONSUME;
            }
            e.onPlace();
            w.spawnEntity(e);
            Pairs.of(sw.getServer()).put(e.pair(), e.side(), e.end());
            if (Pairs.of(sw.getServer()).end(e.pair(), 1 - e.side()) != null && p instanceof ServerPlayerEntity sp) {
                w.playSound(null, at, WingThings.VIEW_WAKES, SoundCategory.BLOCKS, 0.9F, 1.0F);
                Hotel.grant(sp, "wing_view");
            }
            stack.decrement(1);
            return ActionResult.CONSUME;
        }

        @Override
        public void appendTooltip(ItemStack stack, World world, List<Text> lines, TooltipContext context) {
            if (stack.hasNbt() && (stack.getNbt().contains("Pair") || stack.getNbt().contains("New"))) {
                // (which two belong together is all there is to know of them)
                int k = stack.getNbt().contains("New") ? numbered(stack.getNbt().getLong("New")) : stack.getNbt().getInt("Pair");
                lines.add(Text.translatable("tooltip.dreamrift.wing_view", Integer.toString(Math.floorMod(k * 31, 9000) + 1000)).formatted(Formatting.GRAY));
            }
        }
    }
}
