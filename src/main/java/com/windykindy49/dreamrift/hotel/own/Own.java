package com.windykindy49.dreamrift.hotel.own;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ChunkTicketType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Compat;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Passage;
import com.windykindy49.dreamrift.core.Rules;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.entity.SleepingBodyEntity;
import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelGuest;
import com.windykindy49.dreamrift.hotel.HotelNet;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.plane.Plane;

/**
 * A number of one's own: the room that is behind any door that has been made one's own. It lies in a world where it is always the thirteenth hour. A key is turned in a door
 * with one's plate on it, in the waking world, on the common plane or in a dream, and the door opens into the room; and whoever goes out by it is before that same door again.
 */
public final class Own {
    public static final RegistryKey<World> WORLD = RegistryKey.of(RegistryKeys.WORLD, Dreamrift.id("own_room"));
    /** How many doors one may have, how many keys may be cut for others, and for how long after a blow the key does not turn, in ticks. */
    public static int DOORS = 3, SECOND_KEYS = 3, STILL = 200;
    /** How long before dawn the clock strikes in the number. */
    public static int WARNS = 600;
    /** Between these hours of the waking world there is a thirteenth. */
    static final long DUSK = 12542L, DAWN = 23000L;

    /** What a door is: one a plate hangs on, its likeness on the plane, or its likeness in somebody's dream of their bedroom. */
    public enum Kind {
        TRUE, PLANE, DREAM
    }

    /** A door that leads to a number; {@code pos} is its lower half. */
    public record Place(Suite suite, Suite.Hung hung, ServerWorld world, BlockPos pos, Kind kind) {
    }

    /** Why somebody has to go. */
    enum Why {
        DAWN, BROKEN, CLOSED
    }

    /** What has been hung as a plate, by the door it hangs on. */
    private static final Map<String, OwnPlateEntity> PLATES = new HashMap<>();
    /** The doors of those who dream of a bedroom that has one, by dreamer. */
    private static final Map<UUID, List<Place>> DREAMT = new HashMap<>();
    static final Map<Integer, Fitters> FITTING = new HashMap<>();
    /** When somebody was last struck, or struck somebody, by the ticks of the server. */
    private static final Map<UUID, Integer> BLOWS = new HashMap<>();
    /** Who has knocked, and when. */
    private static final Map<UUID, Integer> KNOCKED = new HashMap<>();
    private static final Map<UUID, Integer> ASTRAY = new HashMap<>();
    private static final ChunkTicketType<ChunkPos> WORKS = ChunkTicketType.create("dreamrift_own_works", java.util.Comparator.comparingLong(ChunkPos::toLong), 100);
    /** One of ours goes from one world to the other: nobody else need see to it. */
    private static boolean moving;

    private Own() {
    }

    // ------------------------------------------------------------------------------------------------ whether, when, whose

    public static boolean is(World world) {
        return world != null && world.getRegistryKey() == WORLD;
    }

    public static ServerWorld world(MinecraftServer server) {
        return server.getWorld(WORLD);
    }

    /** Whether there are such numbers on this server at all. */
    public static boolean enabled(MinecraftServer server) {
        return Rules.ownRooms && Hotel.enabled(server) && world(server) != null;
    }

    /** Whether it is the hour: from dusk to dawn of the waking world. */
    public static boolean night(MinecraftServer server) {
        long tod = Math.floorMod(server.getOverworld().getTimeOfDay(), 24000L);
        return tod >= DUSK && tod < DAWN;
    }

    /** Which night of the world this is. */
    static long nightOf(MinecraftServer server) {
        return Math.floorDiv(server.getOverworld().getTimeOfDay() + 24000L - DAWN, 24000L);
    }

    static String id(World world) {
        return world.getRegistryKey().getValue().toString();
    }

    private static ServerWorld byId(MinecraftServer server, String id) {
        Identifier i = Identifier.tryParse(id);
        return i == null ? null : server.getWorld(RegistryKey.of(RegistryKeys.WORLD, i));
    }

    /** The key to this number somebody has on them, or null. */
    static ItemStack key(PlayerEntity p, Suite s) {
        for (int i = 0; i < p.getInventory().size(); i++) {
            ItemStack stack = p.getInventory().getStack(i);
            if (stack.getItem() instanceof OwnThings.Key && OwnThings.slot(stack) == s.slot && s.fits(OwnThings.Key.serial(stack))) {
                return stack;
            }
        }
        return null;
    }

    /** Whether this one may go in: it is their number, or they have a key to it. */
    static boolean may(ServerPlayerEntity p, Suite s) {
        return s.owner.equals(p.getUuid()) || key(p, s) != null;
    }

    /** Whether there has been a blow a moment ago. */
    static boolean struck(ServerPlayerEntity p) {
        Integer at = BLOWS.get(p.getUuid());
        return at != null && p.getServer().getTicks() - at < STILL;
    }

    /** The number this player is in now, awake or in their sleep; null for none. */
    public static Suite inside(ServerPlayerEntity p) {
        if (!is(p.getWorld())) {
            return null;
        }
        boolean asleep = SleepManager.isAsleep(p);
        for (Suite s : OwnState.of(p.getServer()).all()) {
            if ((asleep ? s.dreaming : s.awake).containsKey(p.getUuid())) {
                return s;
            }
        }
        return null;
    }

    static Suite.Visit visit(ServerPlayerEntity p, Suite s) {
        return s == null ? null : (SleepManager.isAsleep(p) ? s.dreaming : s.awake).get(p.getUuid());
    }

    /** Whether a body that lies here is out of everybody's reach: in a number whose owner is a permanent guest, for as long as its door holds. */
    public static boolean shields(SleepingBodyEntity body) {
        if (!is(body.getWorld()) || body.getServer() == null) {
            return false;
        }
        Suite s = OwnState.of(body.getServer()).slot(Suite.slotAt(body.getX(), body.getZ()));
        Dreamer d = s == null ? null : DreamerState.peek(body.getServer(), s.owner);
        return d != null && HotelGuest.written(d) && HotelGuest.of(d).card() >= com.windykindy49.dreamrift.hotel.GuestCards.PERMANENT;
    }

    // ------------------------------------------------------------------------------------------------ the doors

    /** The door that leads to somebody's number, if this is one. */
    static Place placeAt(ServerWorld world, BlockPos low) {
        if (DreamWorld.isDreamWorld(world)) {
            for (List<Place> all : DREAMT.values()) {
                for (Place p : all) {
                    if (p.pos.equals(low)) {
                        return p;
                    }
                }
            }
            return null;
        }
        String id = id(world);
        boolean plane = Plane.is(world);
        for (Suite s : OwnState.of(world.getServer()).all()) {
            for (Suite.Hung h : s.doors) {
                if (h.is(id, low)) {
                    return new Place(s, h, world, low.toImmutable(), Kind.TRUE);
                }
                if (plane && low.equals(h.plane)) {
                    return new Place(s, h, world, low.toImmutable(), Kind.PLANE);
                }
            }
        }
        return null;
    }

    /** All the doors that lead to this number just now, as far as their worlds are there. */
    static List<Place> places(MinecraftServer server, Suite s) {
        List<Place> out = new ArrayList<>();
        for (Suite.Hung h : s.doors) {
            ServerWorld w = byId(server, h.world);
            if (w != null) {
                out.add(new Place(s, h, w, h.pos, Kind.TRUE));
            }
            if (h.plane != null && Plane.world(server) != null) {
                out.add(new Place(s, h, Plane.world(server), h.plane, Kind.PLANE));
            }
        }
        for (List<Place> all : DREAMT.values()) {
            for (Place p : all) {
                if (p.suite == s) {
                    out.add(p);
                }
            }
        }
        return out;
    }

    static boolean loaded(ServerWorld world, BlockPos pos) {
        return world.getChunkManager().getWorldChunk(pos.getX() >> 4, pos.getZ() >> 4) != null;
    }

    private static String plateKey(Place p) {
        return id(p.world) + "|" + p.pos.asLong();
    }

    /** Whether somebody is inside who came by this door. */
    static boolean lit(Place p) {
        for (Suite.Visit v : p.suite.visits()) {
            if (v.door.equals(p.pos) && v.world.equals(id(p.world)) && here(p.world.getServer(), v)) {
                return true;
            }
        }
        return false;
    }

    /** Whether somebody who is written down as being inside is on the server at all. */
    private static boolean here(MinecraftServer server, Suite.Visit v) {
        return server.getPlayerManager().getPlayer(v.who) != null;
    }

    /** Hangs, moves, lights or takes away the plate on a door so that it is as it ought to be. False if there is no door any more. */
    private static boolean plate(Place p) {
        if (!loaded(p.world, p.pos)) {
            return true;
        }
        BlockState st = p.world.getBlockState(p.pos);
        if (!(st.getBlock() instanceof DoorBlock)) {
            return false;
        }
        String key = plateKey(p);
        OwnPlateEntity e = PLATES.get(key);
        if (e == null || e.isRemoved() || e.getWorld() != p.world) {
            e = OwnThings.PLATE_ENTITY.create(p.world);
            if (e == null) {
                return true;
            }
            e.show(p.pos, p.hung.side, Integer.toString(p.suite.number), p.hung.settled, lit(p));
            p.world.spawnEntity(e);
            PLATES.put(key, e);
        } else {
            e.show(p.pos, p.hung.side, Integer.toString(p.suite.number), p.hung.settled, lit(p));
        }
        if (p.kind == Kind.TRUE) {
            p.hung.look = st.with(DoorBlock.OPEN, false).with(DoorBlock.POWERED, false).with(DoorBlock.HALF, DoubleBlockHalf.LOWER);
        }
        return true;
    }

    private static void unplate(Place p) {
        OwnPlateEntity e = PLATES.remove(plateKey(p));
        if (e != null) {
            e.discard();
        }
    }

    /** Somebody has come in or gone out, or a door has been opened: the plates say so. */
    static void lodged(Suite s) {
        if (current != null) {
            places(current, s).forEach(Own::plate);
        }
    }

    private static MinecraftServer current;

    /** Hangs a plate on a door. Returns what to say when it cannot be hung, or null. */
    static String hang(ServerPlayerEntity p, ServerWorld world, BlockPos low, Direction side, ItemStack plate) {
        OwnState state = OwnState.of(p.getServer());
        Suite s = state.slot(OwnThings.slot(plate));
        if (s == null || !s.owner.equals(p.getUuid())) {
            return "not_yours";
        }
        if (DreamWorld.isDreamWorld(world) || Hotel.is(world) || is(world) || com.windykindy49.dreamrift.deep.Deep.is(world) || com.windykindy49.dreamrift.bed.Rooms.is(world) || com.windykindy49.dreamrift.waking.WakingWorld.is(world)
            || Plane.is(world)) {
            return "not_here";
        }
        if (placeAt(world, low) != null) {
            return "taken";
        }
        if (s.doors.size() >= DOORS) {
            return "enough";
        }
        BlockState st = world.getBlockState(low);
        Direction front = st.get(DoorBlock.FACING);
        // a door is touched on one of its two faces; touched on the edge, it is the face on the side of the one who touches
        Direction face = side.getAxis() == front.getAxis() ? side : (p.getX() - low.getX() - 0.5) * front.getOffsetX() + (p.getZ() - low.getZ() - 0.5) * front.getOffsetZ() > 0.0 ? front : front.getOpposite();
        ServerWorld over = p.getServer().getOverworld();
        long tod = Math.floorMod(over.getTimeOfDay(), 24000L), dawn = nightOf(p.getServer());
        // it takes a whole night: one hung when most of the night is over has to wait for the next
        Suite.Hung h = new Suite.Hung(id(world), low, face, dawn + (tod >= 18000L && tod < DAWN ? 2L : 1L), over.getTime() + 24000L);
        h.look = st;
        s.doors.add(h);
        state.markDirty();
        plate(new Place(s, h, world, low, Kind.TRUE));
        world.playSound(null, low, OwnThings.HANGS, SoundCategory.BLOCKS, 0.9F, 1.0F);
        Hotel.learn(p, "own_door");
        return null;
    }

    /** Takes a plate off its door, whoever has done it; {@code drop} where the door was, or null if it is given to somebody's hand. */
    static void unhang(MinecraftServer server, Suite s, Suite.Hung h, ServerPlayerEntity into) {
        if (!s.doors.contains(h)) {
            return;
        }
        List<Place> gone = places(server, s);
        gone.removeIf(p -> p.hung != h);
        // whoever has come in by it has to go out by it
        s.doors.remove(h);
        ServerWorld w = byId(server, h.world);
        for (Place p : gone) {
            Gate g = Gate.at(p.world, p.pos);
            if (g != null) {
                g.close(true);
            }
        }
        for (Suite.Visit v : s.visits()) {
            if (v.hung == h) {
                go(server, s, v, Why.BROKEN);
            }
        }
        for (Place p : gone) {
            unplate(p);
            if (p.kind == Kind.PLANE) {
                raze(p.world, p.pos);
            }
        }
        DREAMT.values().forEach(l -> l.removeIf(p -> p.hung == h));
        ItemStack plate = OwnThings.made(OwnThings.PLATE, s, 0);
        if (into != null) {
            into.getInventory().offerOrDrop(plate);
        } else if (w != null && loaded(w, h.pos)) {
            net.minecraft.util.ItemScatterer.spawn(w, h.pos.getX() + 0.5, h.pos.getY() + 0.5, h.pos.getZ() + 0.5, plate);
        }
        if (w != null) {
            w.playSound(null, h.pos, OwnThings.HANGS, SoundCategory.BLOCKS, 0.8F, 0.8F);
        }
        OwnState.of(server).markDirty();
    }

    /** The door on the plane is taken away again. */
    private static void raze(ServerWorld plane, BlockPos pos) {
        plane.getChunk(pos);
        for (BlockPos b : new BlockPos[]{pos.up(), pos}) {
            if (plane.getBlockState(b).getBlock() instanceof DoorBlock) {
                plane.setBlockState(b, net.minecraft.block.Blocks.AIR.getDefaultState(), com.windykindy49.dreamrift.hotel.Plans.QUIETLY);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ hands

    private static BlockPos lower(BlockState st, BlockPos pos) {
        return st.get(DoorBlock.HALF) == DoubleBlockHalf.LOWER ? pos : pos.down();
    }

    private static ActionResult use(PlayerEntity player, World world, Hand hand, BlockHitResult hit) {
        if (player.isSpectator()) {
            return ActionResult.PASS;
        }
        BlockPos pos = hit.getBlockPos();
        BlockState st = world.getBlockState(pos);
        if (!(st.getBlock() instanceof DoorBlock)) {
            return ActionResult.PASS;
        }
        BlockPos low = lower(st, pos);
        ItemStack held = player.getStackInHand(hand);
        if (st.isOf(OwnThings.DOOR)) {
            if (player instanceof ServerPlayerEntity p && hand == Hand.MAIN_HAND) {
                fromWithin(p, low);
            }
            return hand == Hand.MAIN_HAND ? ActionResult.SUCCESS : ActionResult.FAIL;
        }
        if (held.isOf(OwnThings.PLATE)) {
            if (player instanceof ServerPlayerEntity p) {
                if (Compat.guarded(world, low, p)) {
                    // (on land that is guarded whoever guards it has the word, though this has been heard first)
                    return ActionResult.PASS;
                }
                String no = hang(p, p.getServerWorld(), low, hit.getSide(), held);
                if (no != null) {
                    refuse(p, no, low);
                    return ActionResult.FAIL;
                }
                if (!p.isCreative()) {
                    held.decrement(1);
                }
            }
            return ActionResult.SUCCESS;
        }
        OwnPlateEntity plate = OwnPlateEntity.on(world, low);
        if (plate == null) {
            return ActionResult.PASS;
        }
        if (held.getItem() instanceof OwnThings.Key) {
            if (player instanceof ServerPlayerEntity p) {
                Place at = placeAt(p.getServerWorld(), low);
                if (at != null) {
                    turn(p, at, held);
                }
            }
            return ActionResult.SUCCESS;
        }
        if (hand == Hand.MAIN_HAND && player instanceof ServerPlayerEntity p) {
            Place at = placeAt(p.getServerWorld(), low);
            Gate g = at == null ? null : Gate.at(at.world, low);
            if (g != null) {
                // by hand it is only shut
                g.close(true);
                return ActionResult.SUCCESS;
            }
            if (at != null && lit(at)) {
                knock(p, at);
                return ActionResult.SUCCESS;
            }
        }
        // somebody is behind it: it does not open to a hand, it is knocked on
        return plate.lit() ? ActionResult.SUCCESS : ActionResult.PASS;
    }

    /** The plate itself is touched: by whose it is, stooping and with nothing in hand, it is taken down; else it is as if the door were touched. */
    static void plateTouched(ServerPlayerEntity p, OwnPlateEntity e) {
        Place at = placeAt(p.getServerWorld(), e.door());
        if (at == null) {
            return;
        }
        ItemStack held = p.getMainHandStack();
        if (p.isSneaking() && held.isEmpty()) {
            plateStruck(p, e);
            return;
        }
        BlockState st = p.getWorld().getBlockState(e.door());
        BlockHitResult hit = new BlockHitResult(e.getPos(), e.side(), e.door(), false);
        if (use(p, p.getWorld(), Hand.MAIN_HAND, hit) == ActionResult.PASS) {
            st.onUse(p.getWorld(), p, Hand.MAIN_HAND, hit);
        }
    }

    static void plateStruck(ServerPlayerEntity p, OwnPlateEntity e) {
        Place at = placeAt(p.getServerWorld(), e.door());
        if (at != null && at.kind == Kind.TRUE && (at.suite.owner.equals(p.getUuid()) || p.isCreative() && p.hasPermissionLevel(2))) {
            unhang(p.getServer(), at.suite, at.hung, p);
        }
    }

    private static void refuse(ServerPlayerEntity p, String why, BlockPos at) {
        p.sendMessage(Text.translatable("message.dreamrift.own." + why), true);
        if (at != null) {
            p.getWorld().playSound(null, at, OwnThings.STUCK, SoundCategory.BLOCKS, 0.8F, 1.0F);
        }
    }

    /** A key is put into a door with a plate on it. */
    private static void turn(ServerPlayerEntity p, Place at, ItemStack key) {
        MinecraftServer server = p.getServer();
        Suite s = at.suite;
        if (OwnThings.slot(key) != s.slot || !s.fits(OwnThings.Key.serial(key))) {
            refuse(p, "wrong_key", at.pos);
            return;
        }
        // (another number may have been written down at the desk since: what stands on the key follows, as it does on the plate)
        key.getNbt().putInt("Number", s.number);
        if (!enabled(server) || SleepManager.isAsleep(p) && !SleepManager.isDreaming(p)) {
            // (in a morning that is none everything is as it should be but this)
            refuse(p, "stuck", at.pos);
            return;
        }
        if (!at.hung.settled) {
            refuse(p, "fresh", at.pos);
            return;
        }
        if (!night(server)) {
            refuse(p, "day", at.pos);
            return;
        }
        if (struck(p)) {
            refuse(p, "blow", at.pos);
            return;
        }
        Gate g = Gate.at(at.world, at.pos);
        if (g != null && g.open) {
            g.close(true);
            return;
        }
        Direction f = at.world.getBlockState(at.pos).get(DoorBlock.FACING);
        Vec3d rel = p.getPos().subtract(Vec3d.ofBottomCenter(at.pos));
        Direction in = rel.x * f.getOffsetX() + rel.z * f.getOffsetZ() <= 0.0 ? f : f.getOpposite();
        at.world.playSound(null, at.pos, OwnThings.GIVES, SoundCategory.BLOCKS, 1.0F, 1.0F);
        Gate.ask(at, in, p, false, false);
        p.getItemCooldownManager().set(key.getItem(), 10);
    }

    /** A hand is laid on the door from within. */
    private static void fromWithin(ServerPlayerEntity p, BlockPos low) {
        Suite s = inside(p);
        if (s == null || !s.door().equals(low)) {
            return;
        }
        Gate g = Gate.of(s);
        if (g != null && g.open) {
            g.close(true);
            return;
        }
        Suite.Visit v = visit(p, s);
        Place at = byVisit(p.getServer(), s, v);
        if (at == null) {
            // the door it was is gone
            go(p.getServer(), s, v, Why.BROKEN);
            return;
        }
        p.getWorld().playSound(null, low, HotelSounds.KEY_TURNS, SoundCategory.BLOCKS, 0.7F, 1.1F);
        if (p.getMainHandStack().getItem() instanceof OwnThings.Key && serves(p, s, v)) {
            // (with the key in hand, and not by the handle: whoever may use the ways of the staff is asked where to)
            OwnNet.doors(p, s, v.hung);
            return;
        }
        Gate.ask(at, v.in, p, true, false);
    }

    /** Whether they may leave by another of their doors than the one they came by: awake, out of their own number, and when the thousandth lies behind them. */
    private static boolean serves(ServerPlayerEntity p, Suite s, Suite.Visit v) {
        return !v.dream && !SleepManager.isAsleep(p) && s.owner.equals(p.getUuid()) && s.doors.size() > 1 && com.windykindy49.dreamrift.hotel.wing.Wing.staff(p);
    }

    /** They have named the door it is to be. Once a night. */
    static void leaveBy(ServerPlayerEntity p, int which) {
        Suite s = inside(p);
        Suite.Visit v = visit(p, s);
        MinecraftServer server = p.getServer();
        if (v == null || which < 0 || which >= s.doors.size() || !night(server) || !serves(p, s, v) || p.squaredDistanceTo(s.door().toCenterPos()) > 64.0) {
            return;
        }
        Suite.Hung h = s.doors.get(which);
        if (h == v.hung) {
            Place at = byVisit(server, s, v);
            if (at != null) {
                Gate.ask(at, v.in, p, true, false);
            }
            return;
        }
        ServerWorld w = byId(server, h.world);
        if (s.served == nightOf(server) || !h.settled || w == null) {
            refuse(p, s.served == nightOf(server) ? "served" : "stuck", s.door());
            return;
        }
        Gate.ask(new Place(s, h, w, h.pos, Kind.TRUE), h.side.getOpposite(), p, true, true);
    }

    /** The door a visitor has come by, if it is still there as far as is known. */
    static Place byVisit(MinecraftServer server, Suite s, Suite.Visit v) {
        for (Place p : places(server, s)) {
            if (p.pos.equals(v.door) && id(p.world).equals(v.world)) {
                return p;
            }
        }
        return null;
    }

    private static void knock(ServerPlayerEntity p, Place at) {
        int now = p.getServer().getTicks();
        Integer last = KNOCKED.get(p.getUuid());
        if (last != null && now - last < 12 && now >= last) {
            return;
        }
        KNOCKED.put(p.getUuid(), now);
        at.world.playSound(null, at.pos.getX() + 0.5, at.pos.getY() + 1.2, at.pos.getZ() + 0.5, HotelSounds.KNOCKS, SoundCategory.BLOCKS, 0.9F, 1.0F);
        ServerWorld room = world(p.getServer());
        BlockPos d = at.suite.door();
        room.playSound(null, d.getX() + 0.5, d.getY() + 1.2, d.getZ() + 0.5, HotelSounds.KNOCKS, SoundCategory.BLOCKS, 1.4F, 1.0F);
        room.addSyncedBlockEvent(d, OwnThings.DOOR, InnerDoor.SHAKE, 1);
        Hotel.grant(p, "own_knock");
    }

    // ------------------------------------------------------------------------------------------------ in and out

    private static void move(ServerPlayerEntity p, ServerWorld to, Vec3d at, float yaw, float pitch) {
        moving = true;
        try {
            SleepManager.move(p, to, at.x, at.y, at.z, yaw, pitch);
        } finally {
            moving = false;
        }
        p.fallDistance = 0.0F;
    }

    /** Somebody has stepped over the threshold. */
    static void in(ServerPlayerEntity p, Place place, Direction in, Vec3d to, float yaw) {
        MinecraftServer server = p.getServer();
        Suite s = place.suite;
        boolean dream = SleepManager.isAsleep(p);
        (dream ? s.dreaming : s.awake).put(p.getUuid(), new Suite.Visit(p.getUuid(), id(place.world), place.pos, in, dream, place.hung));
        ItemStack key = key(p, s);
        Suite.Second second = key == null ? null : s.second(OwnThings.Key.serial(key));
        if (second != null) {
            second.who = p.getGameProfile().getName();
            second.whose = p.getUuid();
        }
        if (dream) {
            Threshold.in(p, DreamerState.of(p));
        }
        move(p, world(server), to, yaw, p.getPitch());
        if (!dream) {
            Threshold.hand(p, s);
        }
        welcome(p, s);
        OwnState.of(server).markDirty();
        lodged(s);
    }

    /** What there is outside of the windows, and what the room sounds of. */
    private static void welcome(ServerPlayerEntity p, Suite s) {
        OwnNet.sky(p, sky(p.getServer(), s), Math.max(0, s.laid));
        // (so that the rain is heard at the panes)
        HotelNet.sky(p, s.laid >= 2 ? HotelNet.STARS : sky(p.getServer(), s));
        HotelNet.place(p, "cosy");
        Hotel.learn(p, "own_room");
        Hotel.grant(p, s.owner.equals(p.getUuid()) ? "own_room" : "own_guest");
        if (s.owner.equals(p.getUuid()) && s.laid > 0) {
            Hotel.grant(p, "own_" + Suite.SIZE[s.laid]);
        }
    }

    /** What hangs outside of the windows tonight: rain while it rains out there, and on some nights besides; else stars. */
    static int sky(MinecraftServer server, Suite s) {
        long night = nightOf(server);
        if (s.skyNight != night) {
            s.skyNight = night;
            s.sky = server.getOverworld().isRaining() || new java.util.Random(night * 7919L + s.slot * 31L).nextInt(3) == 0 ? HotelNet.RAIN : HotelNet.STARS;
            OwnState.of(server).markDirty();
        }
        return s.sky;
    }

    /** Somebody has stepped over it the other way, to the door they came by. */
    static void out(ServerPlayerEntity p, Suite s, ServerWorld w, Vec3d to, float yaw, boolean service) {
        Suite.Visit v = visit(p, s);
        if (v == null) {
            return;
        }
        if (service) {
            s.served = nightOf(p.getServer());
            Hotel.grant(p, "own_service");
        }
        leave(p, s, v);
        move(p, w, to, yaw, p.getPitch());
        lodged(s);
    }

    private static void leave(ServerPlayerEntity p, Suite s, Suite.Visit v) {
        (v.dream ? s.dreaming : s.awake).remove(p.getUuid());
        if (v.dream) {
            Threshold.out(p, DreamerState.of(p), s);
        }
        OwnNet.sky(p, -1, 0);
        HotelNet.place(p, "");
        OwnState.of(p.getServer()).markDirty();
    }

    /** A visitor is put out before the door they came by. Whoever is not on the server is put out when they come back. */
    static void go(MinecraftServer server, Suite s, Suite.Visit v, Why why) {
        ServerPlayerEntity p = server.getPlayerManager().getPlayer(v.who);
        if (p == null || p.isDisconnected()) {
            return;
        }
        ServerWorld w = byId(server, v.world);
        if (w == null || v.dream && DreamWorld.isDreamWorld(w) && byVisit(server, s, v) == null) {
            if (v.dream) {
                // the dream it stood in is over
                SleepManager.wake(p, SleepManager.Wake.ENDED, 0.0F, null);
                return;
            }
            w = server.getOverworld();
        }
        boolean lost = !id(w).equals(v.world);
        Vec3d at = lost ? Vec3d.ofBottomCenter(w.getSpawnPos()) : before(w, v.door, v.in);
        float yaw = v.in.getOpposite().asRotation();
        SoundEvent heard = why == Why.DAWN ? OwnThings.SHUTS : OwnThings.THROWN;
        if (!v.dream && SleepManager.isAsleep(p)) {
            // they dream, and only their body lies here: it is carried out, and with that they wake
            s.awake.remove(p.getUuid());
            SleepManager.carry(p, w, at, yaw);
            SleepManager.wake(p, why == Why.DAWN ? SleepManager.Wake.HOURGLASS : SleepManager.Wake.WOKEN, 0.0F, null);
        } else {
            leave(p, s, v);
            if (why == Why.BROKEN) {
                Passage.START.send(p, null, 0);
            }
            p.stopRiding();
            if (p.isSleeping()) {
                p.wakeUp(true, true);
            }
            move(p, w, at, yaw, 0.0F);
        }
        w.playSound(null, BlockPos.ofFloored(at), heard, SoundCategory.PLAYERS, 0.9F, 1.0F);
        OwnState.of(server).markDirty();
        lodged(s);
    }

    /** A place to stand before a door, on the side they came from; if that is built up, on the other side of it, or as near as may be. */
    private static Vec3d before(ServerWorld w, BlockPos door, Direction in) {
        w.getChunk(door);
        List<BlockPos> tries = new ArrayList<>(List.of(door.offset(in.getOpposite()), door.offset(in.getOpposite(), 2), door.offset(in)));
        for (int r = 1; r <= 4; r++) {
            for (BlockPos p : BlockPos.iterateOutwards(door, r, 2, r)) {
                tries.add(p.toImmutable());
            }
        }
        for (BlockPos p : tries) {
            Vec3d at = net.minecraft.entity.Dismounting.findRespawnPos(net.minecraft.entity.EntityType.PLAYER, w, p, true);
            if (at != null) {
                return at;
            }
        }
        return Vec3d.ofBottomCenter(door);
    }

    /** Called before anyone wakes: whoever is in a number in their sleep has the pockets of their dream again; and the doors of the dream itself go out with it. */
    public static void beforeWake(ServerPlayerEntity p, Dreamer d) {
        MinecraftServer server = p.getServer();
        for (Suite s : OwnState.of(server).all()) {
            Suite.Visit v = s.dreaming.get(p.getUuid());
            if (v != null) {
                leave(p, s, v);
                lodged(s);
            }
        }
        Threshold.out(p, d, OwnState.of(server).of(p.getUuid()));
        List<Place> dreamt = DREAMT.remove(p.getUuid());
        if (dreamt != null) {
            for (Place at : dreamt) {
                Gate g = Gate.at(at.world, at.pos);
                if (g != null) {
                    g.close(false);
                }
                unplate(at);
                for (Suite.Visit v : at.suite.visits()) {
                    if (v.dream && !v.who.equals(p.getUuid()) && v.door.equals(at.pos) && v.world.equals(id(at.world))) {
                        go(server, at.suite, v, Why.BROKEN);
                    }
                }
            }
        }
    }

    /** A dream has been laid out of a bedroom: the doors in it that lead to somebody's number lead there in the dream as well. */
    public static void dreamt(ServerPlayerEntity p, Dreamer d, BlockPos origin) {
        MinecraftServer server = p.getServer();
        ServerWorld dreams = DreamWorld.world(server);
        if (d.bedroom == null || !enabled(server)) {
            return;
        }
        BlockPos bed = BlockPos.ofFloored(d.bodyX, d.bodyY, d.bodyZ);
        List<Place> found = new ArrayList<>();
        for (Suite s : OwnState.of(server).all()) {
            for (Suite.Hung h : s.doors) {
                BlockPos off = h.pos.subtract(bed);
                if (h.settled && h.world.equals(d.bodyWorld) && off.getX() * off.getX() + off.getZ() * off.getZ() <= 30 && off.getY() >= -1 && off.getY() <= 4) {
                    BlockPos at = origin.add(off);
                    // (a way out of the bedroom may have been broken just here: the door stands in it all the same)
                    if (dreams.getBlockState(at).getBlock() instanceof DoorBlock || h.look != null && hung(dreams, at, h.look)) {
                        found.add(new Place(s, h, dreams, at, Kind.DREAM));
                    }
                }
            }
            Suite.Visit v = d.bodyWorld.equals(WORLD.getValue().toString()) ? s.awake.get(p.getUuid()) : null;
            if (v != null && v.hung != null) {
                // one sleeps in the number itself: the door of the room one dreams of leads to the room one lies in
                BlockPos off = s.door().subtract(bed), at = origin.add(off);
                BlockState look = (v.hung.look != null ? v.hung.look : net.minecraft.block.Blocks.DARK_OAK_DOOR.getDefaultState()).with(DoorBlock.FACING, Direction.SOUTH);
                if (off.getX() * off.getX() + off.getZ() * off.getZ() <= 30 && hung(dreams, at, look)) {
                    found.add(new Place(s, new Suite.Hung(id(dreams), at, Direction.SOUTH, 0L, 0L).asSettled(look), dreams, at, Kind.DREAM));
                }
            }
        }
        if (!found.isEmpty()) {
            DREAMT.put(p.getUuid(), found);
            found.forEach(Own::plate);
        }
    }

    /** Hangs a door in a dream, if there is anything there it could stand on. */
    private static boolean hung(ServerWorld dreams, BlockPos at, BlockState look) {
        if (dreams.getBlockState(at.down()).getCollisionShape(dreams, at.down()).isEmpty()) {
            return false;
        }
        look = look.with(DoorBlock.OPEN, false).with(DoorBlock.POWERED, false);
        dreams.setBlockState(at, look.with(DoorBlock.HALF, DoubleBlockHalf.LOWER), com.windykindy49.dreamrift.hotel.Plans.QUIETLY);
        dreams.setBlockState(at.up(), look.with(DoorBlock.HALF, DoubleBlockHalf.UPPER), com.windykindy49.dreamrift.hotel.Plans.QUIETLY);
        return true;
    }

    // ------------------------------------------------------------------------------------------------ those who fit out the rooms

    /** Has the number put up, or made larger, if it is not yet what has been paid for. Nobody moves walls about somebody who is inside, or on the threshold; whoever has left the game there is in nobody's way. */
    static void fit(Suite s) {
        Gate g = Gate.of(s);
        if (s.laid != s.size && !lodges(s) && (g == null || !g.open) && !FITTING.containsKey(s.slot) && world(current) != null && Fitters.can(s)) {
            FITTING.put(s.slot, new Fitters(s, world(current)));
        }
    }

    /** Whether somebody is inside who is on the server: themselves, or their body while they dream. */
    static boolean lodges(Suite s) {
        for (Suite.Visit v : s.visits()) {
            if (here(current, v)) {
                return true;
            }
        }
        return false;
    }

    static boolean fitted(Suite s) {
        return s.laid >= 0 && !FITTING.containsKey(s.slot);
    }

    private static void fitting(MinecraftServer server) {
        ServerWorld w = world(server);
        for (Iterator<Fitters> it = FITTING.values().iterator(); it.hasNext();) {
            Fitters f = it.next();
            int[] b = f.suite.shell(f.suite.size);
            if (Sight.there(w, b)) {
                f.work();
            } else if (server.getTicks() % 10 == 0) {
                for (int cx = b[0] >> 4; cx <= b[3] >> 4; cx++) {
                    for (int cz = b[2] >> 4; cz <= b[5] >> 4; cz++) {
                        w.getChunkManager().addTicket(WORKS, new ChunkPos(cx, cz), 1, new ChunkPos(cx, cz));
                    }
                }
            }
            if (f.done) {
                it.remove();
            }
        }
    }

    /** The server stops, and they are in the midst of it: they see it through. Half a room would be taken for one that somebody has built, and stay half a room. */
    static void hurry(MinecraftServer server) {
        for (Iterator<Fitters> it = FITTING.values().iterator(); it.hasNext();) {
            Fitters f = it.next();
            if (f.begun() && Sight.there(world(server), f.suite.shell(f.suite.size))) {
                f.finish();
                it.remove();
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ the tick

    private static final long[] COST = new long[100];

    /** Milliseconds a tick, on the average of the last hundred. */
    public static double cost() {
        long all = 0L;
        for (long c : COST) {
            all += c;
        }
        return all / 1.0E6 / COST.length;
    }

    public static double cost(MinecraftServer server) {
        return COST[server.getTicks() % COST.length] / 1.0E6;
    }

    /** By what clock that is measured. */
    static java.util.function.LongSupplier clock = System::nanoTime;

    private static void tick(MinecraftServer server) {
        long from = clock.getAsLong();
        work(server);
        COST[server.getTicks() % COST.length] = clock.getAsLong() - from;
    }

    private static void work(MinecraftServer server) {
        ServerWorld room = world(server);
        if (room == null) {
            return;
        }
        fitting(server);
        Gate.tickAll();
        int t = server.getTicks();
        boolean night = night(server), open = enabled(server);
        OwnState state = OwnState.of(server);
        for (Suite s : new ArrayList<>(state.all())) {
            boolean busy = !s.awake.isEmpty() || !s.dreaming.isEmpty();
            if (busy) {
                visits(server, s, night, open);
            }
            // a door somebody has gone through is looked at every tick, the others now and then
            if (busy || (t + s.slot) % 10 == 0) {
                for (Place p : places(server, s)) {
                    if (!plate(p)) {
                        gone(server, p);
                    }
                }
            }
            if ((t + s.slot) % 20 == 0) {
                settle(server, s);
            }
        }
        for (ServerPlayerEntity p : new ArrayList<>(room.getPlayers())) {
            hold(server, p);
        }
        if (t % 40 == 3) {
            twins(server);
        }
        if (t % 5 == 0 && !room.getPlayers().isEmpty()) {
            slept(server, room);
        }
        if (t % 1200 == 0) {
            BLOWS.values().removeIf(at -> t - at > STILL || at > t);
        }
    }

    /** Dawn comes, or the doors are shut for good: everybody goes. Before that the clock strikes, and somebody knocks. */
    private static void visits(MinecraftServer server, Suite s, boolean night, boolean open) {
        if (!night || !open) {
            for (Suite.Visit v : s.visits()) {
                go(server, s, v, open ? Why.DAWN : Why.CLOSED);
            }
            return;
        }
        long left = DAWN - Math.floorMod(server.getOverworld().getTimeOfDay(), 24000L), now = nightOf(server);
        if (left <= WARNS && s.warned != now) {
            s.warned = now;
            world(server).playSound(null, s.door().south(3), HotelSounds.CLOCK_STRIKES, SoundCategory.BLOCKS, 1.2F, 1.0F);
        }
        if (left <= 100L && s.knocked != now) {
            s.knocked = now;
            BlockPos d = s.door();
            world(server).playSound(null, d.getX() + 0.5, d.getY() + 1.2, d.getZ() + 0.5, HotelSounds.KNOCKS, SoundCategory.BLOCKS, 1.3F, 1.05F);
        }
        for (Suite.Visit v : s.visits()) {
            ServerPlayerEntity p = server.getPlayerManager().getPlayer(v.who);
            if (p == null) {
                continue;
            }
            boolean asleep = SleepManager.isAsleep(p), there = is(p.getWorld());
            if (v.dream ? !asleep || !there : !asleep && !there && p.isAlive()) {
                // they are not here any more, however they have got away
                leave(p, s, v);
                lodged(s);
            }
        }
    }

    /** The door is not there any more. */
    private static void gone(MinecraftServer server, Place p) {
        switch (p.kind) {
            case TRUE -> unhang(server, p.suite, p.hung, null);
            case PLANE -> {
                p.hung.plane = null;
                unplate(p);
                raze(p.world, p.pos);
                thrown(server, p);
                OwnState.of(server).markDirty();
            }
            case DREAM -> {
                DREAMT.values().forEach(l -> l.remove(p));
                unplate(p);
                thrown(server, p);
            }
        }
    }

    private static void thrown(MinecraftServer server, Place p) {
        for (Suite.Visit v : p.suite.visits()) {
            if (v.door.equals(p.pos) && v.world.equals(id(p.world))) {
                go(server, p.suite, v, Why.BROKEN);
            }
        }
    }

    /** A plate that has hung through a night is part of its door from then on. */
    private static void settle(MinecraftServer server, Suite s) {
        for (Suite.Hung h : s.doors) {
            if (!h.settled && (nightOf(server) >= h.dawn || server.getOverworld().getTime() >= h.by)) {
                h.settled = true;
                OwnState.of(server).markDirty();
                ServerWorld w = byId(server, h.world);
                if (w != null && loaded(w, h.pos)) {
                    w.playSound(null, h.pos, OwnThings.SETTLES, SoundCategory.BLOCKS, 0.8F, 1.0F);
                }
            }
        }
    }

    /** Nobody gets lost behind the walls, and nobody is here who has not come by a door. */
    private static void hold(MinecraftServer server, ServerPlayerEntity p) {
        if (p.isSpectator() || !p.isAlive() || p.isDisconnected()) {
            return;
        }
        Suite s = inside(p);
        if (s != null) {
            ASTRAY.remove(p.getUuid());
            if (!s.contains(p.getPos()) && Gate.of(s) == null || p.getY() < Suite.FLOOR - 6) {
                Vec3d at = s.entry(p.getWorld());
                p.requestTeleport(at.x, at.y, at.z);
                p.setVelocity(Vec3d.ZERO);
                p.velocityModified = true;
                p.fallDistance = 0.0F;
            }
            return;
        }
        if (p.isCreative() && p.hasPermissionLevel(2) || ASTRAY.merge(p.getUuid(), 1, Integer::sum) < 20) {
            return;
        }
        ASTRAY.remove(p.getUuid());
        if (SleepManager.isAsleep(p)) {
            SleepManager.wake(p, SleepManager.Wake.ENDED, 0.0F, null);
            return;
        }
        // to the door of the number they are in, or to where they would wake
        Suite here = OwnState.of(server).slot(Suite.slotAt(p.getX(), p.getZ()));
        Suite.Hung h = here == null || here.doors.isEmpty() ? null : here.doors.get(0);
        ServerWorld w = h == null ? null : byId(server, h.world);
        if (w != null) {
            move(p, w, before(w, h.pos, h.side.getOpposite()), h.side.asRotation(), 0.0F);
        } else {
            ServerWorld to = server.getWorld(p.getSpawnPointDimension());
            BlockPos at = p.getSpawnPointPosition();
            if (to == null || at == null || is(to)) {
                to = server.getOverworld();
                at = to.getSpawnPos();
            }
            move(p, to, before(to, at, Direction.NORTH), 0.0F, 0.0F);
        }
    }

    /** Whether those who sleep are counted here just now, for the waking world, and not by the game for the world of the numbers alone. */
    private static boolean counting;

    /** Whoever lies in an ordinary bed in their number sleeps the night away as they would at home: the morning comes when all who are up in the world lie down too. */
    private static void slept(MinecraftServer server, ServerWorld room) {
        ServerWorld over = server.getOverworld();
        List<ServerPlayerEntity> all = new ArrayList<>(room.getPlayers());
        // (whoever has come here in a dream lies somewhere else)
        all.removeIf(SleepManager::isAsleep);
        if (all.stream().noneMatch(PlayerEntity::isSleeping) || !over.getGameRules().getBoolean(GameRules.DO_DAYLIGHT_CYCLE) || !night(server)) {
            return;
        }
        counting = true;
        boolean any = all.stream().anyMatch(PlayerEntity::canResetTimeBySleeping);
        all.addAll(over.getPlayers());
        all.removeIf(PlayerEntity::isSpectator);
        long asleep = all.stream().filter(PlayerEntity::canResetTimeBySleeping).count();
        counting = false;
        if (!any) {
            return;
        }
        int share = over.getGameRules().getInt(GameRules.PLAYERS_SLEEPING_PERCENTAGE);
        if (share > 100 || asleep * 100L < (long)share * all.size()) {
            return;
        }
        long tod = over.getTimeOfDay();
        over.setTimeOfDay(tod - Math.floorMod(tod, 24000L) + 24000L);
        if (over.getGameRules().getBoolean(GameRules.DO_WEATHER_CYCLE) && over.isRaining()) {
            over.setWeather(0, 0, false, false);
        }
        for (ServerPlayerEntity p : all) {
            if (p.isSleeping()) {
                p.wakeUp(false, true);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ on the plane

    /** How far from the place where a door stands in the waking world it may come to stand on the plane, and how often a place for it is looked for there, in ticks. */
    private static final int ASTRAY_BY = 36, SEEKS = 200;

    /**
     * Where somebody with a key walks on the common plane, their doors stand there too, each as near to the place where it stands in the waking world as there is ground: on a
     * stream or an island, never on a thread of light, which goes when the rift does.
     */
    private static void twins(MinecraftServer server) {
        ServerWorld plane = Plane.world(server);
        if (plane == null || !enabled(server)) {
            return;
        }
        int now = server.getTicks();
        for (ServerPlayerEntity p : plane.getPlayers()) {
            if (!SleepManager.isDreaming(p)) {
                continue;
            }
            for (Suite s : OwnState.of(server).all()) {
                if (s.doors.isEmpty() || !may(p, s)) {
                    continue;
                }
                for (Suite.Hung h : s.doors) {
                    if (h.plane == null && h.settled && Rules.mirrors(h.world) && Math.abs(h.pos.getX() - p.getX()) < 40.0 && Math.abs(h.pos.getZ() - p.getZ()) < 40.0 && Math.abs(now - h.sought) >= SEEKS) {
                        h.sought = now;
                        stand(plane, s, h);
                    }
                }
            }
        }
    }

    private static void stand(ServerWorld plane, Suite s, Suite.Hung h) {
        BlockState look = h.look != null ? h.look : net.minecraft.block.Blocks.DARK_OAK_DOOR.getDefaultState();
        Direction f = look.get(DoorBlock.FACING);
        BlockPos best = null;
        double least = Double.MAX_VALUE;
        for (int dx = -ASTRAY_BY; dx <= ASTRAY_BY; dx++) {
            for (int dz = -ASTRAY_BY; dz <= ASTRAY_BY; dz++) {
                int x = h.pos.getX() + dx, z = h.pos.getZ() + dz;
                double off = dx * dx + dz * dz;
                if (off >= least || !loaded(plane, new BlockPos(x, 0, z))) {
                    continue;
                }
                BlockPos at = plane.getTopPosition(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z));
                // (a stream carries off whoever stands before the door: an island is better, though it be farther)
                off += plane.getBlockState(at.down()).isOf(com.windykindy49.dreamrift.registry.ModBlocks.DREAM_GLAZE) ? 400.0 : 0.0;
                if (off < least && at.getY() > plane.getBottomY() + 1 && bears(plane, at) && bears(plane, at.offset(f)) && bears(plane, at.offset(f.getOpposite()))) {
                    best = at;
                    least = off;
                }
            }
        }
        if (best == null) {
            return;
        }
        BlockState st = look.with(DoorBlock.OPEN, false).with(DoorBlock.POWERED, false);
        plane.setBlockState(best, st.with(DoorBlock.HALF, DoubleBlockHalf.LOWER), com.windykindy49.dreamrift.hotel.Plans.QUIETLY);
        plane.setBlockState(best.up(), st.with(DoorBlock.HALF, DoubleBlockHalf.UPPER), com.windykindy49.dreamrift.hotel.Plans.QUIETLY);
        h.plane = best.toImmutable();
        OwnState.of(plane.getServer()).markDirty();
        plate(new Place(s, h, plane, h.plane, Kind.PLANE));
    }

    /** Whether one can stand here, on ground that stays. */
    private static boolean bears(ServerWorld w, BlockPos at) {
        BlockState under = w.getBlockState(at.down());
        return (!under.isOf(com.windykindy49.dreamrift.registry.ModBlocks.DREAM_GLAZE) || com.windykindy49.dreamrift.plane.PlaneField.stream(at.getX(), at.getZ())) && under.isSideSolidFullSquare(w, at.down(), Direction.UP) && under.getFluidState().isEmpty() && free(w, at) && w.getBlockState(at).getFluidState().isEmpty();
    }

    private static boolean free(ServerWorld w, BlockPos at) {
        return com.windykindy49.dreamrift.core.Ground.open(w, at) && com.windykindy49.dreamrift.core.Ground.open(w, at.up());
    }

    // ------------------------------------------------------------------------------------------------ all that is listened to

    public static void init() {
        OwnThings.init();
        OwnNet.init();
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            forget();
            current = server;
        });
        com.windykindy49.dreamrift.core.Leaving.stopping(server -> {
            Gate.closeAll();
            hurry(server);
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            forget();
            current = null;
        });
        ServerTickEvents.END_SERVER_TICK.register(Own::tick);
        UseBlockCallback.EVENT.register(Own::use);
        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, be) -> !is(world) || !state.isOf(OwnThings.SHELL) && !state.isOf(OwnThings.DOOR));
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, be) -> {
            if (state.getBlock() instanceof DoorBlock && world instanceof ServerWorld w) {
                // (it is found out anyway, a moment later: but the plate falls with the door)
                Place at = placeAt(w, lower(state, pos));
                if (at != null) {
                    gone(w.getServer(), at);
                }
            }
        });
        EntitySleepEvents.ALLOW_SETTING_SPAWN.register((player, pos) -> !is(player.getWorld()));
        // (the game would have everybody up as soon as all in this world sleep, though it cannot bring the morning from here: see slept)
        EntitySleepEvents.ALLOW_RESETTING_TIME.register(player -> counting || !is(player.getWorld()));
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (entity instanceof ServerPlayerEntity hurt && source.getAttacker() instanceof LivingEntity by && by != hurt) {
                if (is(hurt.getWorld()) && by instanceof PlayerEntity) {
                    // nobody lifts a hand against another in somebody's own room
                    return false;
                }
                BLOWS.put(hurt.getUuid(), hurt.getServer().getTicks());
            }
            if (source.getAttacker() instanceof ServerPlayerEntity by && by != entity && (entity instanceof PlayerEntity || entity instanceof Monster)) {
                BLOWS.put(by.getUuid(), by.getServer().getTicks());
            }
            return true;
        });
        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> {
            if (!(entity instanceof ServerPlayerEntity p) || !is(p.getWorld()) || SleepManager.isAsleep(p) || source.isOf(DamageTypes.GENERIC_KILL)) {
                return true;
            }
            // in the thirteenth hour nobody dies: at the last moment they are before the door again
            Suite s = inside(p);
            if (s == null) {
                return true;
            }
            p.setHealth(1.0F);
            p.extinguish();
            p.clearStatusEffects();
            Suite.Visit v = visit(p, s);
            com.windykindy49.dreamrift.core.Slumber.later(() -> {
                if (s.awake.get(p.getUuid()) == v) {
                    go(p.getServer(), s, v, Why.BROKEN);
                }
            });
            return false;
        });
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, from, to) -> {
            if (moving || !is(from) || SleepManager.isAsleep(player)) {
                return;
            }
            // taken away by a word of command, or by some other door than the one they came by
            for (Suite s : OwnState.of(player.getServer()).all()) {
                Suite.Visit v = s.awake.get(player.getUuid());
                if (v != null) {
                    leave(player, s, v);
                    lodged(s);
                }
            }
        });
        ServerPlayerEvents.AFTER_RESPAWN.register((old, player, alive) -> {
            for (Suite s : OwnState.of(player.getServer()).all()) {
                if (s.awake.remove(player.getUuid()) != null) {
                    OwnState.of(player.getServer()).markDirty();
                    lodged(s);
                }
            }
        });
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            // whoever left the game in their number is in it still, if it is night and the door has held; else they are before it when the tick is over
            com.windykindy49.dreamrift.core.Slumber.later(() -> {
                ServerPlayerEntity p = handler.player;
                Suite s = p.isDisconnected() ? null : inside(p);
                if (s != null) {
                    if (!night(server) || !enabled(server) || byVisit(server, s, visit(p, s)) == null || FITTING.containsKey(s.slot)) {
                        go(server, s, visit(p, s), !night(server) ? Why.DAWN : Why.BROKEN);
                    } else {
                        if (!p.hasVehicle() && !p.getWorld().isSpaceEmpty(p)) {
                            // (the walls have been moved out in the meantime, and something stands where they stood)
                            Vec3d at = s.entry(p.getWorld());
                            p.requestTeleport(at.x, at.y, at.z);
                        }
                        welcome(p, s);
                        lodged(s);
                    }
                }
            });
        });
        com.windykindy49.dreamrift.core.Leaving.tell((player, server) -> {
            if (is(player.getWorld())) {
                // (where somebody is, and what has been laid by for them, is written down in the same breath as what they have on them)
                server.getOverworld().getPersistentStateManager().save();
            }
            com.windykindy49.dreamrift.core.Slumber.later(() -> {
                for (Suite s : OwnState.of(server).all()) {
                    if (s.awake.containsKey(player.getUuid())) {
                        lodged(s);
                    }
                }
            });
        });
    }

    private static void forget() {
        PLATES.clear();
        DREAMT.clear();
        FITTING.clear();
        BLOWS.clear();
        KNOCKED.clear();
        ASTRAY.clear();
        Gate.closeAll();
    }
}
