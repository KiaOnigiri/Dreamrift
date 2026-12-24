package com.windykindy49.dreamrift.waking;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ButtonBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.LeverBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.MerchantEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * What a dreamer does about their own home by day: which way they go, how they stand, what they open and shut, what they build and break. The one with
 * their face does the same again. It is kept only while the coin lies under the pillow, only near that pillow, and only the last few minutes in which
 * something went on: whoever stands still for long is remembered as standing for a moment.
 */
final class DayLog {
    /** One picture in so many ticks; so many pictures are kept; so many of one who stands still. */
    static final int EVERY = 2, MOST = 3600, WAITS = 20, DROPS = 600, BYTES = 10;
    /** How far from the bed one is still at home. */
    static final int NEAR = 40, HIGH = 20;
    /** How many doings, and how many opened chests, are kept. */
    static final int DEEDS = 500, OPENED = 256;
    private static final int CUT = 128;
    private static final Map<UUID, DayLog> ALL = new HashMap<>();
    /** What was laid a hand on since the last tick, and how it was before. */
    private static final Map<UUID, List<Touched>> TOUCHED = new HashMap<>();

    private record Touched(BlockPos at, BlockState was, ItemStack with, boolean thing) {
    }

    /** One thing done, at this picture. */
    record Deed(int at, Track.Kind kind, BlockPos pos, BlockState before, BlockState after, ItemStack with) {
    }

    final BlockPos bed;
    final String world;
    byte[] frames = new byte[BYTES * 256];
    int n;
    final List<Deed> deeds = new ArrayList<>();
    private int waits;
    private boolean cut = true, changed, eating;
    private BlockPos opened;
    private String held = "", other = "";

    private DayLog(BlockPos bed, String world) {
        this.bed = bed;
        this.world = world;
    }

    // ------------------------------------------------------------------------------------------------ keeping it

    static void init() {
        ServerTickEvents.END_SERVER_TICK.register(DayLog::tick);
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            keep(handler.player);
            ALL.remove(handler.player.getUuid());
            TOUCHED.remove(handler.player.getUuid());
        });
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> server.getPlayerManager().getPlayerList().forEach(DayLog::keep));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            ALL.clear();
            TOUCHED.clear();
        });
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (player instanceof ServerPlayerEntity sp && !player.isSpectator() && watches(sp)) {
                BlockPos at = hit.getBlockPos();
                List<Touched> t = TOUCHED.computeIfAbsent(sp.getUuid(), k -> new ArrayList<>());
                ItemStack with = player.getStackInHand(hand).copy();
                t.add(new Touched(at.toImmutable(), world.getBlockState(at), with, true));
                // and where something held in the hand would come to stand
                BlockPos beside = world.getBlockState(at).isReplaceable() ? at : at.offset(hit.getSide());
                t.add(new Touched(beside.toImmutable(), world.getBlockState(beside), with, false));
                t.add(new Touched(beside.up().toImmutable(), world.getBlockState(beside.up()), with, false));
            }
            return ActionResult.PASS;
        });
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, be) -> {
            if (player instanceof ServerPlayerEntity sp && watches(sp)) {
                DayLog log = of(sp);
                if (log != null && be == null) {
                    log.deed(Track.Kind.BREAK, pos, state, Blocks.AIR.getDefaultState(), ItemStack.EMPTY);
                }
            }
        });
        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (hand == Hand.MAIN_HAND && player instanceof ServerPlayerEntity sp && !player.isSpectator() && watches(sp)) {
                ItemStack with = player.getStackInHand(hand);
                Track.Kind kind = entity instanceof AnimalEntity beast && beast.isBreedingItem(with) ? Track.Kind.FEED : entity instanceof TameableEntity ? Track.Kind.PET : entity instanceof MerchantEntity ? Track.Kind.TALK : null;
                if (kind != null) {
                    WakingData.add(DreamerState.of(sp), "deeds", kind.name().toLowerCase(java.util.Locale.ROOT));
                    beast(sp, kind, entity, with);
                }
            }
            return ActionResult.PASS;
        });
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (player instanceof ServerPlayerEntity sp && !player.isSpectator() && watches(sp)) {
                beast(sp, Track.Kind.HIT, entity, ItemStack.EMPTY);
            }
            return ActionResult.PASS;
        });
    }

    private static void beast(ServerPlayerEntity p, Track.Kind kind, Entity whom, ItemStack with) {
        DayLog log = of(p);
        if (log != null) {
            log.deed(kind, whom.getBlockPos(), Blocks.AIR.getDefaultState(), Blocks.AIR.getDefaultState(), with.copyWithCount(1));
        }
    }

    /** Whether this one is awake, with the coin under a pillow of this world, and so has somebody who watches what they do. */
    private static boolean watches(ServerPlayerEntity p) {
        Dreamer d = DreamerState.peek(p.getServer(), p.getUuid());
        if (d == null || d.asleep || Waking.ON == 0 || WakingData.coin(d) != WakingData.UNDER || !Waking.open(d)) {
            return false;
        }
        return p.getWorld().getRegistryKey().getValue().toString().equals(WakingData.coinWorld(d)) && home(p.getPos(), WakingData.coinBed(d));
    }

    private static boolean home(Vec3d at, BlockPos bed) {
        return bed != null && Math.abs(at.x - bed.getX()) <= NEAR && Math.abs(at.z - bed.getZ()) <= NEAR && Math.abs(at.y - bed.getY()) <= HIGH;
    }

    /** The log of this player for the bed the coin is in; one kept for another bed is let go. */
    static DayLog of(ServerPlayerEntity p) {
        Dreamer d = DreamerState.of(p);
        BlockPos bed = WakingData.coinBed(d);
        String world = WakingData.coinWorld(d);
        DayLog log = ALL.get(p.getUuid());
        if (log == null) {
            log = read(WakingData.peek(d).getCompound("day"));
        }
        if (log == null || bed != null && (!log.bed.equals(bed) || !log.world.equals(world))) {
            if (bed == null) {
                return null;
            }
            log = new DayLog(bed, world);
        }
        ALL.put(p.getUuid(), log);
        return log;
    }

    /** The log there is, to look into; null if there is none. */
    static DayLog peek(UUID who, Dreamer d) {
        DayLog log = ALL.get(who);
        return log != null ? log : read(WakingData.peek(d).getCompound("day"));
    }

    /** Writes it down with the rest of what the chapter remembers. */
    static void keep(ServerPlayerEntity p) {
        DayLog log = ALL.get(p.getUuid());
        if (log != null && log.changed) {
            log.changed = false;
            WakingData.of(p).put("day", log.write());
        }
    }

    static void forget(ServerPlayerEntity p) {
        ALL.remove(p.getUuid());
        WakingData.of(p).remove("day");
    }

    private NbtCompound write() {
        NbtCompound c = new NbtCompound();
        c.putLong("bed", this.bed.asLong());
        c.putString("world", this.world);
        c.putByteArray("frames", java.util.Arrays.copyOf(this.frames, this.n * BYTES));
        NbtList l = new NbtList();
        for (Deed e : this.deeds) {
            NbtCompound one = new NbtCompound();
            one.putInt("at", e.at);
            one.putString("kind", e.kind.name());
            one.putLong("pos", e.pos.asLong());
            if (e.kind == Track.Kind.BREAK || e.kind == Track.Kind.PLACE) {
                one.put("before", NbtHelper.fromBlockState(e.before));
                one.put("after", NbtHelper.fromBlockState(e.after));
            }
            if (!e.with.isEmpty()) {
                one.put("with", e.with.writeNbt(new NbtCompound()));
            }
            l.add(one);
        }
        c.put("deeds", l);
        return c;
    }

    private static DayLog read(NbtCompound c) {
        if (!c.contains("bed")) {
            return null;
        }
        DayLog log = new DayLog(BlockPos.fromLong(c.getLong("bed")), c.getString("world"));
        log.frames = c.getByteArray("frames").clone();
        log.n = log.frames.length / BYTES;
        if (log.frames.length < BYTES * 64) {
            log.frames = java.util.Arrays.copyOf(log.frames, BYTES * 256);
        }
        for (NbtElement e : c.getList("deeds", NbtElement.COMPOUND_TYPE)) {
            NbtCompound one = (NbtCompound)e;
            Track.Kind kind;
            try {
                kind = Track.Kind.valueOf(one.getString("kind"));
            } catch (IllegalArgumentException x) {
                continue;
            }
            log.deeds.add(new Deed(one.getInt("at"), kind, BlockPos.fromLong(one.getLong("pos")), NbtHelper.toBlockState(Registries.BLOCK.getReadOnlyWrapper(), one.getCompound("before")),
                NbtHelper.toBlockState(Registries.BLOCK.getReadOnlyWrapper(), one.getCompound("after")), ItemStack.fromNbt(one.getCompound("with"))));
        }
        return log;
    }

    // ------------------------------------------------------------------------------------------------ what is seen

    private static void tick(MinecraftServer server) {
        if (Waking.ON == 0) {
            TOUCHED.clear();
            return;
        }
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            List<Touched> touched = TOUCHED.remove(p.getUuid());
            if (p.isSpectator() || !watches(p)) {
                DayLog log = ALL.get(p.getUuid());
                if (log != null) {
                    log.cut = true;
                }
                continue;
            }
            DayLog log = of(p);
            if (log == null) {
                continue;
            }
            if (touched != null) {
                log.hands(p, touched);
            }
            if (log.opened != null && p.currentScreenHandler == p.playerScreenHandler) {
                log.deed(Track.Kind.SHUT, log.opened, Blocks.AIR.getDefaultState(), Blocks.AIR.getDefaultState(), ItemStack.EMPTY);
                log.opened = null;
            }
            if (server.getTicks() % EVERY == 0) {
                log.look(p);
            }
            if (server.getTicks() % 1200 == 600) {
                keep(p);
            }
        }
    }

    /** What has come of what was laid a hand on. */
    private void hands(ServerPlayerEntity p, List<Touched> touched) {
        World world = p.getWorld();
        boolean told = false;
        if (this.opened == null && p.currentScreenHandler != p.playerScreenHandler) {
            for (Touched t : touched) {
                if (t.thing && (world.getBlockEntity(t.at) instanceof Inventory || t.was.isOf(Blocks.ENDER_CHEST))) {
                    this.opened = t.at;
                    this.deed(Track.Kind.OPEN, t.at, t.was, t.was, ItemStack.EMPTY);
                    this.known(p, t.at);
                    told = true;
                    break;
                }
            }
        }
        for (Touched t : touched) {
            BlockState now = world.getBlockState(t.at);
            if (t.thing) {
                boolean leaf = now.getBlock() instanceof DoorBlock || now.getBlock() instanceof FenceGateBlock || now.getBlock() instanceof TrapdoorBlock;
                if (leaf && t.was.contains(Properties.OPEN) && now.get(Properties.OPEN) != t.was.get(Properties.OPEN)) {
                    BlockPos low = now.getBlock() instanceof DoorBlock && now.get(DoorBlock.HALF) == DoubleBlockHalf.UPPER ? t.at.down() : t.at;
                    this.deed(Track.Kind.LEAF, low, t.was, now, ItemStack.EMPTY);
                    told = true;
                } else if (!told && (p.currentScreenHandler != p.playerScreenHandler || now.getBlock() instanceof LeverBlock || now.getBlock() instanceof ButtonBlock) && t.with.isEmpty() | p.currentScreenHandler != p.playerScreenHandler) {
                    this.deed(Track.Kind.TOUCH, t.at, t.was, now, ItemStack.EMPTY);
                    told = true;
                }
            } else if (now != t.was && !t.with.isEmpty() && t.with.getItem() instanceof net.minecraft.item.BlockItem && !now.hasBlockEntity() && now.isOf(((net.minecraft.item.BlockItem)t.with.getItem()).getBlock())) {
                this.deed(Track.Kind.PLACE, t.at, t.was, now, ItemStack.EMPTY);
            }
        }
    }

    /** What this chest holds the dreamer has seen with their own eyes: a dream may show it. */
    private void known(ServerPlayerEntity p, BlockPos at) {
        NbtCompound data = WakingData.of(p);
        long[] had = data.getLongArray("opened");
        long key = at.asLong();
        for (long l : had) {
            if (l == key) {
                return;
            }
        }
        int from = Math.max(0, had.length + 1 - OPENED);
        long[] now = java.util.Arrays.copyOfRange(had, from, had.length + 1);
        now[now.length - 1] = key;
        data.putLongArray("opened", now);
    }

    private void deed(Track.Kind kind, BlockPos pos, BlockState before, BlockState after, ItemStack with) {
        this.waits = 0;
        this.changed = true;
        this.deeds.add(new Deed(Math.max(0, this.n - 1), kind, pos.toImmutable(), before, after, with.copy()));
        if (this.deeds.size() > DEEDS) {
            this.deeds.remove(0);
        }
    }

    private void look(ServerPlayerEntity p) {
        String main = what(p.getMainHandStack()), off = what(p.getOffHandStack());
        if (!main.equals(this.held)) {
            this.deed(Track.Kind.HOLD, p.getBlockPos(), Blocks.AIR.getDefaultState(), Blocks.AIR.getDefaultState(), WakingDoubleEntity.copy(p.getMainHandStack()));
        }
        if (!off.equals(this.other)) {
            this.deed(Track.Kind.HOLD_OTHER, p.getBlockPos(), Blocks.AIR.getDefaultState(), Blocks.AIR.getDefaultState(), WakingDoubleEntity.copy(p.getOffHandStack()));
        }
        this.held = main;
        this.other = off;
        boolean eats = p.isUsingItem() && p.getActiveItem().isFood();
        if (eats && !this.eating) {
            this.deed(Track.Kind.EAT, p.getBlockPos(), Blocks.AIR.getDefaultState(), Blocks.AIR.getDefaultState(), ItemStack.EMPTY);
        }
        this.eating = eats;
        int how = (p.isSneaking() ? Track.SNEAKS : 0) | (p.isSprinting() ? Track.RUNS : 0) | (p.handSwinging ? Track.SWINGS : 0) | (p.isUsingItem() ? Track.USES : 0) | (p.isOnGround() ? 0 : Track.AIR);
        short x = part(p.getX() - this.bed.getX()), y = part(p.getY() - this.bed.getY()), z = part(p.getZ() - this.bed.getZ());
        byte yaw = (byte)Math.round(p.getYaw() * 256.0F / 360.0F), pitch = (byte)Math.round(p.getPitch() * 1.4F);
        if (!this.cut && this.n > 0) {
            Vec3d last = this.at(this.n - 1);
            double far = last.squaredDistanceTo(p.getX(), p.getY(), p.getZ());
            if (far > 4.0) {
                // one does not go so far in so short a time: something carried one, and the way is broken off
                this.cut = true;
            } else if (far < 0.0009 && Math.abs((byte)(yaw - this.frames[(this.n - 1) * BYTES + 6])) <= 1 && Math.abs(pitch - this.frames[(this.n - 1) * BYTES + 7]) <= 2 && how == (this.frames[(this.n - 1) * BYTES + 8] & 127)) {
                if (++this.waits > WAITS) {
                    return;
                }
            } else {
                this.waits = 0;
            }
        }
        if (this.n >= MOST) {
            this.n -= DROPS;
            System.arraycopy(this.frames, DROPS * BYTES, this.frames, 0, this.n * BYTES);
            this.deeds.removeIf(e -> e.at < DROPS);
            this.deeds.replaceAll(e -> new Deed(e.at - DROPS, e.kind, e.pos, e.before, e.after, e.with));
        }
        int o = this.n * BYTES;
        if (o + BYTES > this.frames.length) {
            this.frames = java.util.Arrays.copyOf(this.frames, Math.min(MOST * BYTES, this.frames.length * 2));
        }
        this.frames[o] = (byte)(x >> 8);
        this.frames[o + 1] = (byte)x;
        this.frames[o + 2] = (byte)(y >> 8);
        this.frames[o + 3] = (byte)y;
        this.frames[o + 4] = (byte)(z >> 8);
        this.frames[o + 5] = (byte)z;
        this.frames[o + 6] = yaw;
        this.frames[o + 7] = pitch;
        this.frames[o + 8] = (byte)(how | (this.cut ? CUT : 0));
        this.n++;
        this.cut = false;
        this.changed = true;
    }

    private static String what(ItemStack stack) {
        return stack.isEmpty() ? "" : Registries.ITEM.getId(stack.getItem()).toString();
    }

    private static short part(double blocks) {
        return (short)MathHelper.clamp(Math.round(blocks * 64.0), -32000, 32000);
    }

    // ------------------------------------------------------------------------------------------------ and what is made of it

    /** Where one was at this picture, in the coordinates of the home. */
    Vec3d at(int i) {
        int o = i * BYTES;
        double x = (short)(this.frames[o] << 8 | this.frames[o + 1] & 255) / 64.0, y = (short)(this.frames[o + 2] << 8 | this.frames[o + 3] & 255) / 64.0, z = (short)(this.frames[o + 4] << 8 | this.frames[o + 5] & 255) / 64.0;
        return new Vec3d(this.bed.getX() + x, this.bed.getY() + y, this.bed.getZ() + z);
    }

    private float yaw(int i) {
        return this.frames[i * BYTES + 6] * 360.0F / 256.0F;
    }

    private float pitch(int i) {
        return this.frames[i * BYTES + 7] / 1.4F;
    }

    private int how(int i) {
        return this.frames[i * BYTES + 8] & 127;
    }

    private boolean cutAt(int i) {
        return (this.frames[i * BYTES + 8] & CUT) != 0;
    }

    /** How often one goes by leaps when one runs: 0 never, 1 always. */
    double leaps() {
        int runs = 0, up = 0;
        for (int i = 0; i < this.n; i++) {
            if ((this.how(i) & Track.RUNS) != 0) {
                runs++;
                up += (this.how(i) & Track.AIR) != 0 ? 1 : 0;
            }
        }
        return runs < 40 ? 0.0 : (double)up / runs;
    }

    /** The chests one has opened, those opened first first. */
    List<BlockPos> chests() {
        List<BlockPos> out = new ArrayList<>();
        for (Deed e : this.deeds) {
            if (e.kind == Track.Kind.OPEN && !out.contains(e.pos)) {
                out.add(e.pos);
            }
        }
        return out;
    }

    /** A piece of the day to be gone through again, by its first picture and the one after its last; null if there is no piece worth it. */
    int[] piece(Home h, int most, int least) {
        int[] best = null;
        double worth = 0.0;
        for (int from = 0; from < this.n;) {
            int to = from + 1;
            while (to < this.n && !this.cutAt(to)) {
                to++;
            }
            if (to - from >= least) {
                for (int a = from; a + least <= to; a += 15) {
                    int b = Math.min(to, a + most);
                    // it ends in the house, or it is no use
                    while (b - a >= least && h.housed() && !inside(h, this.at(b - 1))) {
                        b--;
                    }
                    if (b - a < least) {
                        continue;
                    }
                    double score = this.worth(h, a, b) + 2.0 * a / this.n;
                    if (best == null || score > worth) {
                        best = new int[]{a, b};
                        worth = score;
                    }
                    if (b == to && a > from) {
                        break;
                    }
                }
            }
            from = to;
        }
        return best;
    }

    private static boolean inside(Home h, Vec3d at) {
        BlockPos p = BlockPos.ofFloored(at.x, at.y + 0.3, at.z);
        return h.room(p) || h.room(p.up());
    }

    private double worth(Home h, int a, int b) {
        double score = 0.0;
        int in = 0, built = 0;
        java.util.Set<BlockPos> spots = new java.util.HashSet<>();
        for (int i = a; i < b; i += 5) {
            Vec3d at = this.at(i);
            in += inside(h, at) ? 1 : 0;
            spots.add(BlockPos.ofFloored(at));
        }
        for (Deed e : this.deeds) {
            if (e.at >= a && e.at < b) {
                switch (e.kind) {
                    case OPEN, PET, FEED -> score += 3.0;
                    case LEAF, EAT, TALK, TOUCH -> score += 2.0;
                    case BREAK, PLACE -> built++;
                    default -> score += 0.4;
                }
            }
        }
        return score + Math.min(6.0, built * 0.5) + 8.0 * in / Math.max(1.0, (b - a) / 5.0) + Math.min(10.0, spots.size() * 0.3);
    }

    /** That piece, tick by tick. */
    Track track(int[] piece) {
        Track t = new Track();
        for (int i = piece[0]; i < piece[1]; i++) {
            int next = Math.min(piece[1] - 1, i + 1);
            Vec3d a = this.at(i), b = this.at(next);
            float ya = this.yaw(i), pa = this.pitch(i), dy = MathHelper.wrapDegrees(this.yaw(next) - ya), dp = this.pitch(next) - pa;
            for (int k = 0; k < EVERY; k++) {
                float f = (float)k / EVERY;
                t.add(a.lerp(b, f), ya + dy * f, pa + dp * f, this.how(i));
            }
        }
        // with what one had in one's hands when it began
        Deed main = null, other = null;
        for (Deed e : this.deeds) {
            if (e.at < piece[0]) {
                main = e.kind == Track.Kind.HOLD ? e : main;
                other = e.kind == Track.Kind.HOLD_OTHER ? e : other;
            } else if (e.at < piece[1]) {
                t.act((e.at - piece[0]) * EVERY, new Track.Act(e.kind, e.pos, e.after, e.with));
            }
        }
        for (Deed e : new Deed[]{main, other}) {
            if (e != null) {
                t.act(0, new Track.Act(e.kind, e.pos, e.after, e.with));
            }
        }
        return t;
    }

    /** Makes the home what it was when this piece of the day began: what was built since is not there yet, what was broken stands. */
    int undo(HomeShot shot, int from) {
        int n = 0;
        for (int i = this.deeds.size() - 1; i >= 0; i--) {
            Deed e = this.deeds.get(i);
            if (e.at < from) {
                break;
            }
            if (e.kind == Track.Kind.PLACE && shot.getBlockState(e.pos) == e.after) {
                shot.put(e.pos, e.before);
                n++;
            } else if (e.kind == Track.Kind.BREAK && shot.getBlockState(e.pos).isReplaceable() && !e.before.hasBlockEntity()) {
                shot.put(e.pos, e.before);
                n++;
            }
        }
        return n;
    }
}
