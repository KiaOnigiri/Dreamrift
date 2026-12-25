package com.windykindy49.dreamrift.deep;

import static com.windykindy49.dreamrift.DevDeepDoor.after;
import static com.windykindy49.dreamrift.DevDeepDoor.check;
import static com.windykindy49.dreamrift.DevDeepDoor.note;

import com.windykindy49.dreamrift.DevDeepDoor;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.deep.block.AnchorBlocks.Anchor;
import com.windykindy49.dreamrift.deep.block.AnchorBlocks.Dream;
import com.windykindy49.dreamrift.deep.block.AnchorBlocks.Phone;
import com.windykindy49.dreamrift.deep.block.AnchorBlocks.Tether;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** The sixth sitting: the fourth and the fifth layer as they are laid: chains and what hangs on them, the ship, the dreamer's own dream, the office; the level floor of the Silence and what stands on it. */
public final class DevDeep6 {
    static ServerPlayerEntity p;
    static ServerWorld deep;
    static Ocean ocean;
    private static float before;
    private static BlockPos spot;

    private DevDeep6() {
    }

    static void sleep(ServerPlayerEntity who) {
        if (!SleepManager.isAsleep(who)) {
            who.clearStatusEffects();
            SleepManager.fallAsleep(who, false);
        }
    }

    static void put(ServerPlayerEntity who, double dx, double y, double dz) {
        deep.getChunk(BlockPos.ofFloored(ocean.x() + dx, y, ocean.z() + dz));
        who.stopRiding();
        who.teleport(deep, ocean.x() + dx, y, ocean.z() + dz, 0.0F, 0.0F);
        who.setVelocity(Vec3d.ZERO);
        who.fallDistance = 0.0F;
        deep.getChunkManager().updatePosition(who);
    }

    static BlockPos at(int dx, int y, int dz) {
        return new BlockPos(ocean.x() + dx, y, ocean.z() + dz);
    }

    static BlockState look(int dx, int y, int dz) {
        BlockPos p = at(dx, y, dz);
        deep.getChunk(p);
        return deep.getBlockState(p);
    }

    static void use(BlockPos on) {
        deep.getBlockState(on).onUse(deep, p, Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(on), Direction.UP, on, false));
    }

    /** All that is not water and can be reached from here without going through anything solid; null if it is more than so much. */
    static Set<BlockPos> room(BlockPos from, int most) {
        Set<BlockPos> all = new HashSet<>();
        ArrayDeque<BlockPos> next = new ArrayDeque<>(List.of(from));
        while (!next.isEmpty()) {
            BlockPos b = next.poll();
            if (!all.add(b)) {
                continue;
            }
            if (all.size() > most) {
                return null;
            }
            for (Direction d : Direction.values()) {
                BlockPos n = b.offset(d);
                BlockState s = deep.getBlockState(n);
                if (!s.isOf(DeepThings.FILM) && !s.isFullCube(deep, n) && !s.isOf(DeepThings.WINDOW) && !s.isOf(DeepThings.GLASS)) {
                    next.add(n);
                }
            }
        }
        return all;
    }

    /** Where the water stands that one comes to first from here, and what stands beside it: told from a spot. */
    private static String leak(BlockPos from, int dx, int y, int dz) {
        Set<BlockPos> all = new HashSet<>();
        ArrayDeque<BlockPos[]> next = new ArrayDeque<>();
        next.add(new BlockPos[]{from, from});
        while (!next.isEmpty() && all.size() < 4000) {
            BlockPos[] b = next.poll();
            if (!all.add(b[0])) {
                continue;
            }
            BlockState is = deep.getBlockState(b[0]);
            if (is.isOf(Blocks.AIR)) {
                BlockPos was = b[1].subtract(at(dx, y, dz));
                return ": the sea comes in from " + b[0].subtract(at(dx, y, dz)).toShortString() + " to " + was.toShortString() + " " + deep.getBlockState(b[1]).getBlock();
            }
            for (Direction d : Direction.values()) {
                BlockPos n = b[0].offset(d);
                BlockState s = deep.getBlockState(n);
                if (!s.isOf(DeepThings.FILM) && !s.isFullCube(deep, n) && !s.isOf(DeepThings.WINDOW) && !s.isOf(DeepThings.GLASS)) {
                    next.add(new BlockPos[]{n, b[0]});
                }
            }
        }
        return ": no sea found";
    }

    private static boolean dry(Set<BlockPos> room) {
        return room != null && room.stream().noneMatch(b -> deep.getBlockState(b).isOf(Blocks.AIR));
    }

    public static void script(MinecraftServer server) {
        after(5, () -> {
            p = DevDeepDoor.player();
            deep = Deep.world(server);
            if (SleepManager.isAsleep(p)) {
                SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            com.windykindy49.dreamrift.core.DreamerState.of(p).bump(com.windykindy49.dreamrift.plane.Nest.WINS, 1);
            DevDeepDoor.night();
            p.getInventory().clear();
            sleep(p);
            ocean = Ocean.of(p);
            Diver.of(p).newNight(p);
            put(p, 24.5, Anchorage.Y + 40, 0.5);
        });
        forest(server);
        silence(server);
    }

    private static void forest(MinecraftServer server) {
        after(20, () -> {
            long seed = ocean.seed;
            List<Anchorage.Chain> chains = new ArrayList<>();
            int[] kinds = new int[Dream.KINDS + 1];
            int bare = 0, close = 0;
            for (int cx = -24; cx <= 24; cx++) {
                for (int cz = -24; cz <= 24; cz++) {
                    Anchorage.Chain c = Anchorage.chain(seed, cx, cz);
                    if (c == null || DeepField.ground(seed, Anchorage.LAYER, c.dx(), c.dz()) == null) {
                        continue;
                    }
                    chains.add(c);
                    if (c.kind() < 0) {
                        bare++;
                    } else {
                        kinds[c.kind()]++;
                    }
                    int g = DeepField.ground(seed, Anchorage.LAYER, c.dx(), c.dz())[0], roof = roof(seed, c.dx(), c.dz());
                    close += g + 2 + c.tall() + 3 > roof ? 1 : 0;
                }
            }
            int few = bare;
            note("chains in the Forest: " + chains.size() + ", of them bare " + bare + ", kinds " + java.util.Arrays.toString(kinds));
            check("there are more than a thousand chains, and one in twenty or so holds nothing any more", () -> chains.size() > 1000 && few > chains.size() / 50 && few < chains.size() / 10);
            check("every kind of dream is on many of them, and the ferrywoman's on none", () -> java.util.stream.IntStream.range(0, Dream.KINDS).allMatch(k -> kinds[k] > 60) && kinds[Dream.HERS] == 0);
            int low = close;
            check("none of them reaches into the ground of the Graveyard over it", () -> low == 0);
            // one that stands near, from its anchor to its dream
            Anchorage.Chain near = chains.stream().filter(c -> c.kind() >= 0 && c.tall() > 60).min(java.util.Comparator.comparingDouble(c -> c.dx() * c.dx() + c.dz() * c.dz())).orElseThrow();
            int g = DeepField.ground(seed, Anchorage.LAYER, near.dx(), near.dz())[0];
            check("a chain is whole from its anchor up to its dream", () -> {
                boolean whole = look(near.dx(), g + 1, near.dz()).isOf(DeepThings.ANCHOR) && look(near.dx(), g + 2 + near.tall(), near.dz()).equals(DeepThings.DREAM.getDefaultState().with(Dream.KIND, near.kind()));
                for (int i = 0; i < near.tall(); i++) {
                    BlockState s = look(near.dx(), g + 2 + i, near.dz());
                    whole &= s.isOf(DeepThings.TETHER) && s.get(Tether.LINK) == (i < near.tall() / 3 * 3 ? i % 3 : Tether.ALONE);
                }
                return whole;
            });
            check("a link taken out of three, the two others are drawn by themselves, and the rest of the chain is as it was", () -> {
                BlockPos mid = at(near.dx(), g + 2 + 4, near.dz());
                BlockState was = deep.getBlockState(mid);
                deep.setBlockState(mid, Blocks.AIR.getDefaultState());
                boolean right = deep.getBlockState(mid.up()).get(Tether.LINK) == Tether.ALONE && deep.getBlockState(mid.down()).get(Tether.LINK) == Tether.ALONE && deep.getBlockState(mid.up(2)).get(Tether.LINK) == 0
                    && deep.getBlockState(mid.down(2)).get(Tether.LINK) == 2;
                deep.setBlockState(mid, was);
                deep.setBlockState(mid.up(), DeepThings.TETHER.getDefaultState().with(Tether.LINK, 2), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                deep.setBlockState(mid.down(), DeepThings.TETHER.getDefaultState().with(Tether.LINK, 0), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                return right;
            });
            spot = at(near.dx(), g + 2 + near.tall(), near.dz());
            put(p, near.dx() + 2.5, g + 2 + near.tall(), near.dz() + 0.5);
            Diver.of(p).memory = 50.0F;
        });
        after(3, () -> {
            float had = Diver.of(p).memory;
            use(spot);
            float now = Diver.of(p).memory;
            use(spot);
            check("a dream listened to gives back a little of one's own, once for its kind in a sleep", () -> Math.abs(now - had - Diver.of(p).most() * Anchorage.DREAM_GIVES / 100.0F) < 0.6F && Diver.of(p).memory == now && Integer.bitCount(Diver.of(p).heard) == 1);
            for (int k = 0; k < Dream.KINDS; k++) {
                Anchorage.heard(p, k);
            }
            check("whoever has listened to all the kinds has a deed for it", () -> done(server, "deep/dreams"));
            note("said meanwhile: " + DevDeepDoor.told(p));
            // ---- the water of the Forest
            put(p, 24.5, Anchorage.Y + 40, 0.5);
            Diver.of(p).memory = 90.0F;
            before = 90.0F;
        });
        after(240, () -> {
            float lost = before - Diver.of(p).memory;
            note("in 240 ticks in the Forest one forgets " + lost);
            check("the water of the Forest takes a quarter of one's memory in a minute", () -> Math.abs(lost - Memory.ANCHORS_TAKE * 0.2F) < 0.9F);
            check("one has been there: the log and the deed say so", () -> com.windykindy49.dreamrift.core.Sonnik.knows(com.windykindy49.dreamrift.core.DreamerState.of(p), "deep_anchors") && done(server, "deep/layer_3"));
            // ---- what is built there
            check("the ship hangs in three chains, each whole from the ring of a great anchor to her keel", () -> {
                boolean all = true;
                for (int i = -1; i <= 1; i++) {
                    int x = Anchorage.SHIP_X + i * 12, top = Anchorage.keel(i * 12), y = top - 1, links = 0;
                    while (look(x, y, Anchorage.SHIP_Z).isOf(DeepThings.CHAIN)) {
                        y--;
                        links++;
                    }
                    // (the last of them hangs in the ring, which is open in the middle)
                    for (int open = 0; open < 3 && look(x, y, Anchorage.SHIP_Z).isAir(); open++) {
                        y--;
                    }
                    note("chain " + i + " of the ship has " + links + " links, under it " + look(x, y, Anchorage.SHIP_Z).getBlock());
                    all &= links > 25 && look(x, y, Anchorage.SHIP_Z).isOf(DeepThings.ANCHOR_IRON) && look(x, top, Anchorage.SHIP_Z).isOf(DeepThings.ANCHOR_IRON);
                }
                return all;
            });
            Set<BlockPos> hold = room(at(Anchorage.SHIP_X - 3, Anchorage.keel(-3) + 3, Anchorage.SHIP_Z), 2000);
            note("the hold of the ship is " + (hold == null ? "open to the sea" + leak(at(Anchorage.SHIP_X - 3, Anchorage.keel(-3) + 3, Anchorage.SHIP_Z), Anchorage.SHIP_X, Anchorage.keel(0), Anchorage.SHIP_Z) : hold.size() + " blocks"));
            check("her hold is shut and has air in it, and the hatch is a skin of water", () -> dry(hold) && hold.size() > 120 && look(Anchorage.SHIP_X + 3, Anchorage.keel(3) + 5, Anchorage.SHIP_Z).isOf(DeepThings.FILM));
            check("there is a chest in it that nobody has opened", () -> hold != null && hold.stream().anyMatch(b -> deep.getBlockEntity(b) instanceof LootableContainerBlockEntity));
            int[] l = Anchorage.ledger(ocean.seed);
            Set<BlockPos> office = room(at(l[0], l[1], l[2] - 1), 2500);
            note("the office is " + (office == null ? "open to the sea" : office.size() + " blocks"));
            check("the office is dry, and its book lies on the counter", () -> dry(office) && office.size() > 150 && look(l[0], l[1], l[2]).isOf(DeepThings.LEDGER));
            check("in the book stands the name of whose ocean it is, and that one dream is gone", () -> {
                Anchorage.Kept kept = Anchorage.kept(p, at(l[0], l[1], l[2]));
                return kept.owner().equals(ocean.name) && !kept.moored();
            });
            int home = Anchorage.top(ocean.seed, Anchorage.HOME_X, Anchorage.HOME_Z) + Anchorage.HOME_UP;
            Set<BlockPos> ball = room(at(Anchorage.HOME_X, home + 3, Anchorage.HOME_Z), 6000);
            note("one's own dream is " + (ball == null ? "open" : ball.size() + " blocks") + ", places " + ocean.places.size());
            check("one's own dream is a ball of air with something of one's own in it", () -> dry(ball) && ball.size() > 1200 && ball.size() < 5000);
            check("the chain under it is whole", () -> {
                int y = home - Anchorage.HOME_R - 2, links = 0;
                while (look(Anchorage.HOME_X, y, Anchorage.HOME_Z).isOf(DeepThings.CHAIN)) {
                    y--;
                    links++;
                }
                for (int open = 0; open < 3 && look(Anchorage.HOME_X, y, Anchorage.HOME_Z).isAir(); open++) {
                    y--;
                }
                return links > 40 && look(Anchorage.HOME_X, y, Anchorage.HOME_Z).isOf(DeepThings.ANCHOR_IRON);
            });
            for (int i = 0; i < DeepBuild.FINDS; i++) {
                int[] f = DeepBuild.find(ocean.seed, Anchorage.LAYER, i);
                check("a thing too big for hands lies in the Forest (" + i + ")", () -> look(f[0], f[2] + 1, f[1]).getBlock() instanceof com.windykindy49.dreamrift.deep.block.DeepBlocks.Find);
            }
            // ---- a buoy, a dome
            BlockPos b = at(1, Anchorage.Y + 20, 0);
            DeepThings.BUOY.onPlaced(deep, b, DeepThings.BUOY.getDefaultState(), p, net.minecraft.item.ItemStack.EMPTY);
            check("a buoy in the Forest is remembered as the fourth", () -> Diver.of(p).buoys[3] == b.getY());
            check("a dome stands on the ground of the Forest, and folded leaves silver silt", () -> dome(3));
        });
    }

    /** The underside of the ground of the Graveyard over a column of the Forest, or very high where there is none. */
    private static int roof(long seed, int dx, int dz) {
        int least = Integer.MAX_VALUE;
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                int[] g = DeepField.ground(seed, 2, dx + x, dz + z);
                least = g == null ? least : Math.min(least, g[1]);
            }
        }
        return least;
    }

    static boolean done(MinecraftServer server, String deed) {
        var a = server.getAdvancementLoader().get(com.windykindy49.dreamrift.Dreamrift.id(deed));
        return a != null && p.getAdvancementTracker().getProgress(a).isDone();
    }

    /** Unfolds a dome on the ground of a layer and folds it again. */
    private static boolean dome(int layer) {
        BlockPos on = null;
        for (int i = 0; i < 400 && on == null; i++) {
            int[] g = DeepField.nearGround(ocean.seed, layer, 30 + i % 20 * 5, -40 + i / 20 * 5);
            boolean level = true;
            for (int x = -Domes.R; x <= Domes.R && level; x++) {
                for (int z = -Domes.R; z <= Domes.R && level; z++) {
                    int[] q = DeepField.ground(ocean.seed, layer, g[0] + x, g[1] + z);
                    level = q != null && q[0] == g[2];
                    for (int y = 1; y <= Domes.R + 1 && level; y++) {
                        level = look(g[0] + x, g[2] + y, g[1] + z).isAir();
                    }
                }
            }
            on = level ? at(g[0], g[2] + 1, g[1]) : null;
        }
        if (on == null) {
            note("no level ground for a dome in layer " + layer);
            return false;
        }
        put(p, on.getX() - ocean.x() + Domes.R + 2.5, on.getY(), on.getZ() - ocean.z() + 0.5);
        String no = Domes.raise(p, on);
        if (no != null) {
            note("a dome in layer " + layer + ": " + no);
            return false;
        }
        Domes.Dome d = Domes.at(deep, on);
        boolean stands = d != null;
        d(on);
        return stands && Domes.at(deep, on) == null && deep.getBlockState(on.down()).isOf(DeepBuild.soil(layer));
    }

    /** Folds it, though it is only just going up. */
    private static void d(BlockPos on) {
        Domes.finish();
        p.setSneaking(true);
        for (BlockPos b : BlockPos.iterate(on.add(-Domes.R, 0, -Domes.R), on.add(Domes.R, Domes.R + 1, Domes.R))) {
            if (deep.getBlockState(b).isOf(DeepThings.DOME_HEART)) {
                Domes.touch(p, b.toImmutable());
                break;
            }
        }
        p.setSneaking(false);
        Domes.finish();
    }

    private static void silence(MinecraftServer server) {
        after(5, () -> {
            put(p, 24.5, Stillness.FLOOR + 6, 0.5);
            check("the floor of the Silence is level, all of it, and black", () -> {
                for (int dx = -170; dx <= 170; dx += 3) {
                    for (int dz = -170; dz <= 170; dz += 3) {
                        int[] g = DeepField.ground(ocean.seed, Stillness.LAYER, dx, dz);
                        if (g != null && g[0] != Stillness.FLOOR - 1) {
                            return false;
                        }
                    }
                }
                return look(40, Stillness.FLOOR - 1, 3).isOf(DeepThings.BLACK_SILT);
            });
            check("there is nothing on it but what stands there by itself", () -> {
                int found = 0;
                for (int dx = -60; dx <= 60; dx++) {
                    for (int dz = -60; dz <= 60; dz++) {
                        int x = dx, z = dz;
                        if (Math.abs(dx) < 2 && Math.abs(dz) < 2 || look(dx, Stillness.FLOOR, dz).isAir() || ocean.pieces().stream().anyMatch(q -> q.layer() == Stillness.LAYER && x >= q.x0() && x <= q.x1() && z >= q.z0() && z <= q.z1())) {
                            continue;
                        }
                        found++;
                    }
                }
                return found == 0;
            });
            check("a door without a wall, a bed, a lamp, seven chairs, a platform with rails", () -> look(Stillness.DOOR_X, Stillness.FLOOR, Stillness.DOOR_Z).isOf(Blocks.DARK_OAK_DOOR) && look(Stillness.DOOR_X + 1, Stillness.FLOOR, Stillness.DOOR_Z).isAir()
                && look(Stillness.BED_X, Stillness.FLOOR, Stillness.BED_Z).isOf(Blocks.WHITE_BED) && look(Stillness.LAMP_X, Stillness.FLOOR + 5, Stillness.LAMP_Z).isOf(DeepThings.LAMP)
                && java.util.stream.IntStream.rangeClosed(-3, 3).allMatch(i -> look(Stillness.CHAIRS_X + i * 2, Stillness.FLOOR, Stillness.CHAIRS_Z).isOf(Blocks.DARK_OAK_STAIRS)) && look(Stillness.TRACK_X, Stillness.FLOOR, Stillness.TRACK_Z - 3).isOf(Blocks.RAIL));
            Diver.of(p).memory = 90.0F;
            before = 90.0F;
        });
        after(240, () -> {
            float lost = before - Diver.of(p).memory;
            note("in 240 ticks in the Silence one forgets " + lost);
            check("the water of the Silence takes a third of one's memory in a minute", () -> Math.abs(lost - Memory.SILENCE_TAKES * 0.2F) < 1.1F);
            check("a dome stands on the floor of the Silence, and folded leaves it black", () -> dome(4));
            // ---- the telephone
            spot = at(Stillness.PHONE_X, Stillness.FLOOR, Stillness.PHONE_Z);
            put(p, Stillness.PHONE_X + 0.5, Stillness.FLOOR, Stillness.PHONE_Z - 1.5);
            Diver.of(p).deeds &= ~16;
            Diver.of(p).memory = 60.0F;
            use(spot);
            before = Diver.of(p).memory;
            check("the telephone is lifted", () -> deep.getBlockState(spot).get(Phone.POSE) == Phone.LIFTED && Stillness.listens(p));
        });
        after(60, () -> {
            check("while one listens nothing is forgotten", () -> Diver.of(p).memory >= before - 0.01F);
            put(p, Stillness.PHONE_X + 14.5, Stillness.FLOOR, Stillness.PHONE_Z - 1.5);
        });
        after(Phone.LISTENS, () -> {
            check("whoever goes away before the end has heard nothing, and the receiver is down again", () -> !Diver.of(p).gift(4) && !Stillness.listens(p) && deep.getBlockState(spot).get(Phone.POSE) == 0);
            put(p, Stillness.PHONE_X + 0.5, Stillness.FLOOR, Stillness.PHONE_Z - 1.5);
            Diver.of(p).memory = 100.0F;
            use(spot);
        });
        after(Phone.LISTENS + 5, () -> {
            check("whoever listens to the end has gone through the Silence: the gift, and a tenth more of memory", () -> Diver.of(p).gift(4) && done(server, "deep/gift_4"));
            check("the receiver is down again", () -> deep.getBlockState(spot).get(Phone.POSE) == 0);
            check("the log tells of the Silence", () -> com.windykindy49.dreamrift.core.Sonnik.knows(com.windykindy49.dreamrift.core.DreamerState.of(p), "deep_silence"));
            note("said meanwhile: " + DevDeepDoor.told(p));
            Diver.of(p).deeds = 0;
            Diver.of(p).buoys[3] = 0;
            Diver.of(p).save();
            for (Entity e : deep.getOtherEntities(null, new net.minecraft.util.math.Box(ocean.x() - 260, Deep.LOW, ocean.z() - 260, ocean.x() + 260, 30, ocean.z() + 260), e -> !(e instanceof net.minecraft.entity.player.PlayerEntity))) {
                e.discard();
            }
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
        });
    }
}
