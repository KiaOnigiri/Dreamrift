package com.windykindy49.dreamrift.hotel.own;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.hotel.HotelBot;
import com.windykindy49.dreamrift.hotel.HotelOpen;
import com.windykindy49.dreamrift.hotel.wing.WingOpen;
import com.windykindy49.dreamrift.hotel.wing.WingThings;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** One's own number in the tour for real games on a server of its own (see DevAfarTour): the key is turned there by the game, and the threshold stepped over by the game. Never shipped. */
public final class OwnTour {
    /** A door of the waking world: where it is as seen from the bed, what of, which way it was set, which way one walks who goes in, and on which side its hinge is. */
    private record Way(int x, int z, Block of, Direction set, Direction in, DoorHinge hinge) {
        BlockPos at(BlockPos home) {
            return home.add(this.x, 0, this.z);
        }
    }

    /** One of the house, which is there already; an iron one, which no hand opens; one that is gone through from its other side; and the one of somebody else. */
    private static final List<Way> WAYS = List.of(
        new Way(-4, 2, Blocks.SPRUCE_DOOR, Direction.EAST, Direction.EAST, DoorHinge.LEFT),
        new Way(10, -8, Blocks.IRON_DOOR, Direction.NORTH, Direction.NORTH, DoorHinge.RIGHT),
        new Way(-12, -8, Blocks.CRIMSON_DOOR, Direction.NORTH, Direction.SOUTH, DoorHinge.LEFT),
        new Way(14, 6, Blocks.DARK_OAK_DOOR, Direction.WEST, Direction.WEST, DoorHinge.LEFT));
    /** How many of them are one's own. */
    public static final int DOORS = 3;

    private static BlockPos home;
    private static Suite mine, other;
    private static HotelBot host;

    private OwnTour() {
    }

    /** The doors are set into walls of their own, and the plates have been on them for a night. */
    public static void doors(ServerPlayerEntity p, BlockPos bed) {
        HotelOpen.serve(p.getServer());
        home = bed;
        ServerWorld w = p.getServer().getOverworld();
        for (Way way : WAYS.subList(1, WAYS.size())) {
            BlockPos d = way.at(home);
            Direction right = way.in.rotateYClockwise();
            for (int a = -2; a <= 2; a++) {
                for (int y = 0; y < 4; y++) {
                    w.setBlockState(d.offset(right, a).up(y), Blocks.STONE_BRICKS.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                }
            }
            BlockState door = way.of.getDefaultState().with(DoorBlock.FACING, way.set).with(DoorBlock.HINGE, way.hinge);
            w.setBlockState(d, door, Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            w.setBlockState(d.up(), door.with(DoorBlock.HALF, DoubleBlockHalf.UPPER), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
        }
        mine = OwnOpen.give(p, 417);
        for (int k = 0; k < DOORS; k++) {
            OwnOpen.hang(p, mine, WAYS.get(k).at(home), WAYS.get(k).in.getOpposite(), true);
        }
        Dreamrift.LOG.info("AFAR TOUR No. " + mine.number + " has " + mine.doors.size() + " doors");
    }

    /** The key in their hand, one before the door, two steps from it. */
    public static void before(ServerPlayerEntity p, int door) {
        Way way = WAYS.get(door);
        Suite s = suite(door);
        p.stopRiding();
        p.getInventory().clear();
        ServerWorld w = p.getServer().getOverworld();
        w.setTimeOfDay(w.getTimeOfDay() / 24000L * 24000L + 14500L);
        p.setStackInHand(Hand.MAIN_HAND, s.owner.equals(p.getUuid()) ? OwnThings.made(OwnThings.KEY, s, s.key) : second(p, s));
        Vec3d at = Vec3d.ofBottomCenter(way.at(home)).add(way.in.getOffsetX() * -2.2, 0.0, way.in.getOffsetZ() * -2.2);
        p.teleport(w, at.x, at.y, at.z, way.in.asRotation(), 12.0F);
        p.networkHandler.syncWithPlayerPosition();
    }

    private static Suite suite(int door) {
        return door < DOORS ? mine : other;
    }

    /** A second key to it, cut a moment ago if there is none. */
    private static ItemStack second(ServerPlayerEntity p, Suite s) {
        if (s.seconds.isEmpty()) {
            s.seconds.add(new Suite.Second(OwnState.of(p.getServer()).cut()));
        }
        return OwnThings.made(OwnThings.SECOND_KEY, s, s.seconds.get(0).serial);
    }

    public static boolean open(int door) {
        return OwnOpen.open(suite(door));
    }

    public static boolean in(ServerPlayerEntity p) {
        return Own.inside(p) != null;
    }

    /** Before the same door from within, two steps from it; whoever has strolled out meanwhile is let in again. */
    public static void face(ServerPlayerEntity p, int door) {
        Suite s = suite(door);
        if (!in(p)) {
            Dreamrift.LOG.info("AFAR TOUR " + p.getEntityName() + " has strolled out of No. " + s.number);
            Way way = WAYS.get(door);
            Suite.Hung h = s.doors.stream().filter(x -> x.pos.equals(way.at(home))).findFirst().orElseThrow();
            ServerWorld w = p.getServer().getOverworld();
            Own.in(p, new Own.Place(s, h, w, h.pos, Own.Kind.TRUE), way.in, s.entry(Own.world(p.getServer())), 0.0F);
            Gate.wear(Own.world(p.getServer()), s.door(), w.getBlockState(h.pos), way.in, s, false);
        }
        OwnOpen.shut(s);
        Vec3d at = Vec3d.ofBottomCenter(s.door()).add(0.0, 0.0, 2.2);
        p.networkHandler.requestTeleport(at.x, at.y, at.z, 180.0F, 12.0F);
        p.networkHandler.syncWithPlayerPosition();
    }

    /** Somebody else is at home in theirs. There is nobody but One: then it is one who is not a game. */
    public static void host(ServerPlayerEntity one, ServerPlayerEntity two) {
        if (two != null) {
            face(one, 0);
            return;
        }
        host = OwnOpen.guest("Host");
        other = OwnOpen.give(host.p, 312);
        OwnOpen.size(other, 0, "own_garnet");
        Way way = WAYS.get(DOORS);
        OwnOpen.hang(host.p, other, way.at(home), way.in.getOpposite(), true);
        OwnOpen.enter(host.p, other);
        // (not in the way of whoever comes to see them)
        host.stand(Vec3d.ofBottomCenter(other.door().add(3, 0, 7)), 180.0F);
    }

    public static boolean fitted(boolean solo) {
        return OwnOpen.fitted(solo ? other : mine);
    }

    /** It is morning. */
    public static void dawn(ServerPlayerEntity p) {
        ServerWorld w = p.getServer().getOverworld();
        w.setTimeOfDay(w.getTimeOfDay() / 24000L * 24000L + 24000L + 1000L);
    }

    /** Whoever is not a game leaves; and it is night again. */
    public static void over(ServerPlayerEntity p) {
        if (host != null) {
            host.leaveGame();
            p.getServer().getPlayerManager().remove(host.p);
            host = null;
        }
        ServerWorld w = p.getServer().getOverworld();
        w.setTimeOfDay(w.getTimeOfDay() / 24000L * 24000L + 14500L);
    }

    // ------------------------------------------------------------------------------------------------ what has come home from the wing

    /** In the yard behind the house: two windows with a view, a chain on a door, the sign over the way out, the cat, and a suitcase in the hand. */
    public static void things(ServerPlayerEntity p, BlockPos bed) {
        HotelOpen.serve(p.getServer());
        ServerWorld w = p.getServer().getOverworld();
        BlockPos o = bed.add(20, 0, 0);
        for (int a = -4; a <= 4; a++) {
            for (int y = 0; y < 4; y++) {
                w.setBlockState(o.add(a, y, 0), a == 0 && y < 2 ? Blocks.AIR.getDefaultState() : Blocks.SPRUCE_PLANKS.getDefaultState());
            }
        }
        BlockState door = Blocks.OAK_DOOR.getDefaultState().with(DoorBlock.FACING, Direction.NORTH);
        w.setBlockState(o, door, Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
        w.setBlockState(o.up(), door.with(DoorBlock.HALF, DoubleBlockHalf.UPPER), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
        List<ItemStack> two = WingOpen.windows();
        use(p, two.get(0), o.add(-3, 1, 0), Direction.SOUTH);
        use(p, two.get(1), o.add(3, 1, 0), Direction.SOUTH);
        use(p, new ItemStack(WingThings.CHAIN), o.up(), Direction.SOUTH);
        w.setBlockState(o.add(0, 2, 1), WingThings.EXIT.getDefaultState().with(net.minecraft.state.property.Properties.HORIZONTAL_FACING, Direction.SOUTH));
        WingOpen.cat(p, Vec3d.ofBottomCenter(o.add(2, 0, 3)));
        p.getInventory().clear();
        p.setStackInHand(Hand.MAIN_HAND, new ItemStack(WingThings.CASE));
        p.teleport(w, o.getX() + 0.5, o.getY(), o.getZ() + 4.5, 180.0F, 0.0F);
        Dreamrift.LOG.info("AFAR TOUR on the wall hang " + w.getEntitiesByClass(net.minecraft.entity.decoration.AbstractDecorationEntity.class, new net.minecraft.util.math.Box(o).expand(8.0), e -> true).size() + " windows, "
            + w.getEntitiesByClass(net.minecraft.entity.Entity.class, new net.minecraft.util.math.Box(o).expand(8.0), e -> e != p).size() + " things in all");
    }

    private static void use(ServerPlayerEntity p, ItemStack s, BlockPos on, Direction side) {
        p.setStackInHand(Hand.MAIN_HAND, s);
        ServerWorld w = p.getServer().getOverworld();
        p.teleport(w, on.getX() + 0.5 + side.getOffsetX() * 1.5, on.getY() - 1.0, on.getZ() + 0.5 + side.getOffsetZ() * 1.5, side.getOpposite().asRotation(), 0.0F);
        p.interactionManager.interactBlock(p, w, s, Hand.MAIN_HAND, new BlockHitResult(on.toCenterPos().add(side.getOffsetX() * 0.5, 0.0, side.getOffsetZ() * 0.5), side, on, false));
        p.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
    }

    public static void cleared() {
        WingOpen.gone();
    }

    // ------------------------------------------------------------------------------------------------ at the desk, and by the ways of the staff

    /** The Porter's sheet about it, and enough in the pockets for all that can be ordered there. */
    /** Whether the Porter has written down a number for this one. */
    public static boolean named(ServerPlayerEntity p) {
        return OwnState.of(p.getServer()).of(p.getUuid()) != null;
    }

    public static void sheet(ServerPlayerEntity p) {
        Suite s = OwnState.of(p.getServer()).of(p.getUuid());
        Dreamrift.LOG.info("AFAR TOUR the number asked for is " + (s == null ? "none" : s.number) + ", keys " + p.getInventory().count(OwnThings.KEY) + ", plates " + p.getInventory().count(OwnThings.PLATE));
        if (s == null) {
            OwnOpen.give(p, 417);
        }
        p.getInventory().insertStack(new ItemStack(com.windykindy49.dreamrift.hotel.HotelItems.TIP, 64));
        p.getInventory().insertStack(HotelOpen.vial(100));
        OwnDesk.look(p);
    }

    public static void ordered(ServerPlayerEntity p) {
        Suite s = OwnState.of(p.getServer()).of(p.getUuid());
        Dreamrift.LOG.info("AFAR TOUR ordered: size " + s.size + ", second keys " + s.seconds.size() + ", plates " + p.getInventory().count(OwnThings.PLATE) + ", tips left " + p.getInventory().count(com.windykindy49.dreamrift.hotel.HotelItems.TIP));
    }

    public static void staff(ServerPlayerEntity p) {
        com.windykindy49.dreamrift.hotel.HotelGuest.of(p).raw().putBoolean("wingStaff", true);
        mine.served = -1L;
    }

    /** By which of the doors one has come out. */
    public static void told(ServerPlayerEntity p, int door) {
        Dreamrift.LOG.info("AFAR TOUR " + p.getEntityName() + " has come out " + String.format(java.util.Locale.ROOT, "%.1f", Math.sqrt(p.squaredDistanceTo(Vec3d.ofBottomCenter(WAYS.get(door).at(home))))) + " blocks from door " + (door + 1));
    }
}
