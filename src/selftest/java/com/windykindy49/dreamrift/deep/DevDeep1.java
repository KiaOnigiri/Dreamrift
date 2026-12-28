package com.windykindy49.dreamrift.deep;

import static com.windykindy49.dreamrift.DevDeepDoor.after;
import static com.windykindy49.dreamrift.DevDeepDoor.check;
import static com.windykindy49.dreamrift.DevDeepDoor.note;
import static com.windykindy49.dreamrift.DevDeepDoor.until;

import com.windykindy49.dreamrift.DevDeepDoor;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.deep.entity.BellEntity;
import com.windykindy49.dreamrift.deep.entity.BundleEntity;
import com.windykindy49.dreamrift.deep.entity.FerrywomanEntity;
import com.windykindy49.dreamrift.plane.Nest;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.registry.ModBlocks;
import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

/** The first sitting: the way in and that nobody is led onto it, the pier, the ferrywoman, the bell, the memory, buoys, what is left on the bottom, and waking. */
public final class DevDeep1 {
    static ServerPlayerEntity p;
    static ServerWorld deep;
    static Ocean ocean;
    static BellEntity bell;
    private static float before;

    private DevDeep1() {
    }

    static Dreamer d() {
        return DreamerState.of(p);
    }

    static boolean knows(String chapter) {
        return com.windykindy49.dreamrift.core.Sonnik.knows(d(), chapter);
    }

    static <T extends Entity> List<T> all(Class<T> kind, double r) {
        return deep.getEntitiesByClass(kind, p.getBoundingBox().expand(r), e -> !e.isRemoved());
    }

    /** Puts a player asleep if they are not. */
    private static ServerPlayerEntity stray;

    /** Somebody else, asleep, with diamonds beside the bed and emeralds in the dream. */
    private static ServerPlayerEntity sleeper(MinecraftServer server, String name) {
        ServerPlayerEntity q = DevDeepDoor.fake(server, name);
        q.getInventory().setStack(0, new ItemStack(Items.DIAMOND, 5));
        sleep(q);
        q.getInventory().setStack(1, new ItemStack(Items.EMERALD, 7));
        return q;
    }

    /** Whether the game has written them down in the world their body lay in, with the things that lay beside it. */
    private static boolean writtenAwake(ServerPlayerEntity q) {
        try {
            net.minecraft.nbt.NbtCompound n = net.minecraft.nbt.NbtIo.readCompressed(q.getServer().getSavePath(net.minecraft.util.WorldSavePath.PLAYERDATA).resolve(q.getUuidAsString() + ".dat").toFile());
            String things = n.getList("Inventory", net.minecraft.nbt.NbtElement.COMPOUND_TYPE).toString();
            note(q.getEntityName() + " is written down in " + n.getString("Dimension") + " with " + things);
            return n.getString("Dimension").equals(DreamerState.of(q).bodyWorld) && things.contains("minecraft:diamond") && !things.contains("minecraft:emerald");
        } catch (java.io.IOException e) {
            note("nothing is written down of " + q.getEntityName() + ": " + e);
            return false;
        }
    }

    static void sleep(ServerPlayerEntity player) {
        if (!SleepManager.isAsleep(player)) {
            player.clearStatusEffects();
            SleepManager.fallAsleep(player, false);
        }
    }

    static void put(ServerPlayerEntity player, double dx, double y, double dz, float yaw) {
        deep.getChunk(BlockPos.ofFloored(ocean.x() + dx, y, ocean.z() + dz));
        player.stopRiding();
        player.teleport(deep, ocean.x() + dx, y, ocean.z() + dz, yaw, 0.0F);
    }

    /** The game takes each line of a language for a pattern: a bare percent sign in it, or a place for a thing nobody gives, spoils the whole of it on the screen. */
    /** Whether every block of a stream between here and there has its own piece of the picture, and runs westwards or falls. */
    private static boolean flows(ServerWorld world, BlockPos from, BlockPos to) {
        int runs = 0, falls = 0;
        for (BlockPos b : BlockPos.iterate(from, to)) {
            net.minecraft.block.BlockState s = world.getBlockState(b);
            if (s.isOf(ModBlocks.DREAM_GLAZE)) {
                int way = s.get(com.windykindy49.dreamrift.block.PlaneBlocks.Glaze.RUNS);
                runs += way == 5 ? 1 : 0;
                falls += way == com.windykindy49.dreamrift.block.PlaneBlocks.Glaze.FALLS ? 1 : 0;
                if (way != 5 && way != com.windykindy49.dreamrift.block.PlaneBlocks.Glaze.FALLS || s != com.windykindy49.dreamrift.block.PlaneBlocks.Glaze.aligned(s, b.getX(), b.getZ())) {
                    note("the light stands at " + b.toShortString() + ": " + s);
                    return false;
                }
            }
        }
        note("light that runs: " + runs + ", that falls: " + falls);
        return runs > 30 && falls > 20;
    }

    private static boolean voiced() {
        boolean all = true;
        for (net.minecraft.util.Identifier id : net.minecraft.registry.Registries.BLOCK.getIds()) {
            if (id.getNamespace().equals("dreamrift") && id.getPath().startsWith("deep_")) {
                net.minecraft.sound.BlockSoundGroup g = net.minecraft.registry.Registries.BLOCK.get(id).getDefaultState().getSoundGroup();
                for (net.minecraft.sound.SoundEvent e : new net.minecraft.sound.SoundEvent[] {g.getBreakSound(), g.getStepSound(), g.getPlaceSound(), g.getHitSound(), g.getFallSound()}) {
                    if (!e.getId().getNamespace().equals("dreamrift")) {
                        note(id + " sounds of " + e.getId());
                        all = false;
                    }
                }
            }
        }
        return all;
    }

    private static boolean words() {
        Object[] given = new Object[16];
        java.util.Arrays.fill(given, 1);
        boolean fine = true;
        java.util.List<java.util.Set<String>> keys = new java.util.ArrayList<>();
        for (String language : List.of("en_us", "ru_ru")) {
            com.google.gson.JsonObject lines = com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(DevDeep1.class.getResourceAsStream("/assets/dreamrift/lang/" + language + ".json"), java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
            keys.add(lines.keySet());
            for (String key : lines.keySet()) {
                try {
                    String.format(java.util.Locale.ROOT, lines.get(key).getAsString(), given);
                } catch (java.util.IllegalFormatException e) {
                    note(language + ": " + key + " cannot be read: " + e.getMessage());
                    fine = false;
                }
            }
        }
        java.util.Set<String> one = new java.util.TreeSet<>(keys.get(0)), other = new java.util.TreeSet<>(keys.get(1));
        one.removeAll(keys.get(1));
        other.removeAll(keys.get(0));
        if (!one.isEmpty() || !other.isEmpty()) {
            note("only in one language: " + one + " " + other);
            fine = false;
        }
        return fine;
    }

    /** Lays out many oceans on paper: the umbrella under a wreck, or a clock in the ribs of a whale, would be found by nobody. Roads run up to doors, and houses stand shoulder to shoulder. */
    private static final java.util.Set<String> HANGS = java.util.Set.of("great_anchor", "ship", "home");

    private static boolean apart() {
        java.util.List<net.minecraft.nbt.NbtCompound> places = new java.util.ArrayList<>();
        for (int i = 0; i < 4; i++) {
            places.add(new net.minecraft.nbt.NbtCompound());
        }
        java.util.Random random = new java.util.Random(20241224L);
        java.util.Map<String, Integer> met = new java.util.TreeMap<>();
        for (int k = 0; k < 200; k++) {
            java.util.List<DeepBuild.Piece> all = Ocean.bare(700, random.nextLong(), places).pieces().stream().filter(q -> q.layer() >= 0 && !q.name().equals("road")).toList();
            for (int i = 0; i < all.size(); i++) {
                for (int j = i + 1; j < all.size(); j++) {
                    DeepBuild.Piece a = all.get(i), b = all.get(j);
                    int over = Math.min(Math.min(a.x1(), b.x1()) - Math.max(a.x0(), b.x0()), Math.min(a.z1(), b.z1()) - Math.max(a.z0(), b.z0())) + 1;
                    if (a.name().equals("bones") || b.name().equals("bones")) {
                        // a skeleton lies across the box it is given: what counts is how far from its middle, and half its length
                        DeepBuild.Piece bones = a.name().equals("bones") ? a : b, other = bones == a ? b : a;
                        double far = Math.hypot((a.x0() + a.x1() - b.x0() - b.x1()) / 2.0, (a.z0() + a.z1() - b.z0() - b.z1()) / 2.0);
                        over = other.name().equals("bones") ? 0 : (int)((bones.x1() - bones.x0()) / 2.0 - DeepBuild.BONES_OVER + (other.x1() - other.x0()) / 2.0 - far);
                    }
                    // (what hangs on a great anchor hangs over it, and the ship has three of them in a row)
                    if (HANGS.contains(a.name()) && HANGS.contains(b.name())) {
                        continue;
                    }
                    // (a letter lies under the tree and on the sled, and the seven bells hang on his lashes)
                    if (a.name().equals("letter") || b.name().equals("letter") || a.name().equals("lullaby") || b.name().equals("lullaby")) {
                        continue;
                    }
                    if (a.layer() == b.layer() && over > (a.layer() == 1 ? 2 : 0)) {
                        met.merge(a.layer() + " " + a.name() + " and " + b.name(), 1, Integer::sum);
                    }
                }
            }
        }
        if (!met.isEmpty()) {
            note("one on another: " + met);
        }
        return met.isEmpty();
    }

    /** A piece is only asked for in the chunks its box touches: whatever it lays beyond the box is missing in the world, or there on one night and not on another. */
    private static boolean within() {
        java.util.List<net.minecraft.nbt.NbtCompound> places = new java.util.ArrayList<>();
        for (int i = 0; i < 4; i++) {
            places.add(new net.minecraft.nbt.NbtCompound());
        }
        java.util.Random random = new java.util.Random(20241225L);
        java.util.Map<String, Integer> out = new java.util.TreeMap<>();
        for (int k = 0; k < 12; k++) {
            Ocean o = Ocean.bare(700, random.nextLong(), places);
            for (DeepBuild.Piece q : o.pieces()) {
                q.how().lay(new DeepBuild.Pen(new DeepBuild.Canvas() {
                    @Override
                    public void lay(int wx, int y, int wz, net.minecraft.block.BlockState state) {
                        int x = wx - o.x(), z = wz - o.z(), over = Math.max(Math.max(q.x0() - x, x - q.x1()), Math.max(q.z0() - z, z - q.z1()));
                        if (over > 0) {
                            out.merge(q.layer() + " " + q.name(), over, Math::max);
                        }
                    }

                    @Override
                    public net.minecraft.block.entity.BlockEntity entity(int x, int y, int z) {
                        return null;
                    }

                    @Override
                    public net.minecraft.block.BlockState look(int x, int y, int z) {
                        return net.minecraft.block.Blocks.AIR.getDefaultState();
                    }
                }, o.x(), o.z()));
            }
        }
        if (!out.isEmpty()) {
            note("beyond their boxes, by so many blocks: " + out);
        }
        return out.isEmpty();
    }

    private static int jellies;

    /** Nothing that lives is about the sleeper any more. */
    private static void alone(ServerWorld deep) {
        for (net.minecraft.entity.Entity e : deep.getOtherEntities(p, new net.minecraft.util.math.Box(p.getPos(), p.getPos()).expand(140.0), e -> e instanceof net.minecraft.entity.mob.MobEntity && !(e instanceof com.windykindy49.dreamrift.deep.entity.FerrywomanEntity))) {
            e.discard();
        }
    }

    /** Open water nearest to this place, a cube of three blocks: in the oceans of some worlds an island hangs just there. Null if there is none about, which would be wrong too. */
    private static BlockPos open(BlockPos at) {
        for (int far = 0; far <= 32; far += 8) {
            for (int[] way : new int[][]{{1, 0}, {0, 1}, {-1, 0}, {0, -1}}) {
                BlockPos w = at.add(way[0] * far, 0, way[1] * far);
                deep.getChunk(w);
                boolean clear = true;
                for (BlockPos b : BlockPos.iterate(w.add(-1, -1, -1), w.add(1, 1, 1))) {
                    clear &= deep.getBlockState(b).isAir();
                }
                if (clear) {
                    return w;
                }
            }
        }
        return null;
    }

    public static void script(MinecraftServer server) {
        after(5, () -> {
            p = DevDeepDoor.player();
            deep = Deep.world(server);
            check("the deep is there", () -> deep != null && deep.getHeight() == Deep.HEIGHT && deep.getBottomY() == Deep.LOW);
            check("every line of both languages is one the game can read, and both have the same lines", DevDeep1::words);
            check("no block of the deep sounds of the game's own", DevDeep1::voiced);
            check("in two hundred oceans nothing that is built stands on anything else that is", DevDeep1::apart);
            check("nothing is built beyond the box of its piece", DevDeep1::within);
            DevWindows.onPaper();
            sleep(p);
            check("one is asleep", () -> SleepManager.isAsleep(p));
            check("the way down is shut to one who has not beaten the Eater", () -> !Deep.open(p));
        });
        BlockPos[] arm = new BlockPos[1];
        after(5, () -> {
            arm[0] = Downflow.common();
            note("the arm that runs down leaves its stream at " + arm[0]);
            check("there is a place in the lower reaches for the arm", () -> arm[0] != null);
            ServerWorld plane = Plane.world(server);
            for (int cx = arm[0].getX() - 48 >> 4; cx <= arm[0].getX() + 4 >> 4; cx++) {
                for (int cz = arm[0].getZ() - 4 >> 4; cz <= arm[0].getZ() + 4 >> 4; cz++) {
                    plane.setChunkForced(cx, cz, true);
                    plane.getChunk(cx, cz);
                }
            }
            SleepManager.move(p, plane, arm[0].getX() + 0.5, arm[0].getY() + 1, arm[0].getZ() + 0.5, 90.0F, 0.0F);
            d().onPlane = true;
            p.setNoGravity(true);
        });
        after(60, () -> {
            ServerWorld plane = Plane.world(server);
            check("no arm is laid for one to whom it is shut", () -> !plane.getBlockState(arm[0].add(-7, 0, 0)).isOf(ModBlocks.DREAM_GLAZE) && !knows("deep_stream"));
            p.teleport(plane, arm[0].getX() - 43.5, arm[0].getY() - 32.0, arm[0].getZ() + 0.5, 90.0F, 0.0F);
        });
        after(20, () -> {
            check("and where it would end nothing happens to them", () -> Plane.is(p.getWorld()));
            p.teleport(Plane.world(server), arm[0].getX() + 0.5, arm[0].getY() + 1, arm[0].getZ() + 0.5, 90.0F, 0.0F);
            d().bump(Nest.WINS, 1);
            check("after the victory it is open", () -> Deep.open(p));
        });
        after(60, () -> {
            ServerWorld plane = Plane.world(server);
            check("an arm of the stream turns off and runs down by steps", () -> {
                for (int i = 1; i <= 44; i++) {
                    int y = arm[0].getY() - (i <= 7 ? 0 : Math.min(34, i - 7));
                    if (!plane.getBlockState(new BlockPos(arm[0].getX() - i, y, arm[0].getZ())).isOf(ModBlocks.DREAM_GLAZE) || !plane.getBlockState(new BlockPos(arm[0].getX() - i, y + 1, arm[0].getZ())).isAir()) {
                        note("missing at " + i);
                        return false;
                    }
                }
                return true;
            });
            check("the light in it runs down with it", () -> {
                // (its first steps lie on the stream it leaves, whose light runs its own way)
                for (int i = 10; i <= 40; i++) {
                    for (int z = -1; z <= 1; z++) {
                        BlockPos b = new BlockPos(arm[0].getX() - i, arm[0].getY() - Math.min(34, i - 7), arm[0].getZ() + z);
                        net.minecraft.block.BlockState top = plane.getBlockState(b), under = plane.getBlockState(b.down());
                        if (top != com.windykindy49.dreamrift.block.PlaneBlocks.Glaze.towards(b.getX(), b.getZ(), -1.0, 0.0) || under != com.windykindy49.dreamrift.block.PlaneBlocks.Glaze.falling(b.getX(), b.getZ())) {
                            note("at step " + i + ": " + top + " over " + under);
                            return false;
                        }
                    }
                }
                return true;
            });
            check("the book has a page about it, and nothing has begun", () -> knows("deep_stream") && !knows("deep_ferry") && Diver.peek(p) == null);
            before = p.getHealth();
            p.teleport(plane, arm[0].getX() - 43.5, arm[0].getY() - 32.5, arm[0].getZ() + 0.5, 90.0F, 0.0F);
        });
        after(12, () -> check("a haze closes first, and nobody falls meanwhile", () -> Plane.is(p.getWorld()) && Deep.waits(p)));
        // (the haze stays closed till the place behind it lies ready: how long that takes is the machine's affair)
        until("the haze opens again on the other side", 400, () -> Deep.is(p.getWorld()) && !Deep.waits(p));
        after(12, () -> {
            check("at its end one comes out on one's own stair, still asleep", () -> Deep.is(p.getWorld()) && SleepManager.isDreaming(p) && Ocean.at(p.getX()) != null && Ocean.at(p.getX()).owner.equals(p.getUuid()));
            check("and there too the light runs down, to the boards", () -> flows((ServerWorld)p.getWorld(), new BlockPos(Ocean.at(p.getX()).x() + 38, Deep.SURFACE, Ocean.at(p.getX()).z() - 1), new BlockPos(Ocean.at(p.getX()).x() + DeepField.STAIR_FAR + 8, DeepField.STAIR_TOP, Ocean.at(p.getX()).z() + 1)));
            ocean = Ocean.at(p.getX());
            note("ocean " + ocean.index + " seed " + ocean.seed + " stands at " + p.getPos());
            for (int cx = -5; cx <= 5; cx++) {
                for (int cz = -4; cz <= 4; cz++) {
                    deep.setChunkForced((ocean.x() >> 4) + cx, (ocean.z() >> 4) + cz, true);
                }
            }
            put(p, 30.5, Deep.SURFACE + 2, 0.5, 90.0F);
        });
        after(60, () -> {
            check("the pier: boards, the crane, the hut, and water under them", () -> deep.getBlockState(new BlockPos(ocean.x() + 20, Deep.SURFACE + 1, ocean.z())).isSolid() && deep.getBlockState(new BlockPos(ocean.x(), Deep.SURFACE + 5, ocean.z())).isOf(DeepThings.CHAIN)
                && deep.getBlockState(new BlockPos(ocean.x() + 6, Deep.SURFACE + 5, ocean.z() + 2)).isOf(DeepThings.PIPE) && deep.getBlockState(new BlockPos(ocean.x() + 24, Deep.SURFACE + 2, ocean.z() - 4)).isOf(Blocks.SPRUCE_DOOR)
                && deep.getBlockState(new BlockPos(ocean.x() + 60, Deep.SURFACE, ocean.z() + 30)).isOf(DeepThings.SURFACE) && Deep.wet(deep, new BlockPos(ocean.x() + 60, Deep.SURFACE - 1, ocean.z() + 30)));
            check("the ferrywoman sits on her bench, and one bell hangs on the chain", () -> all(FerrywomanEntity.class, 40).size() == 1 && all(BellEntity.class, 60).size() == 1);
            bell = all(BellEntity.class, 60).get(0);
            check("one is not in it: nobody is taken down who has not sat down in it", () -> !p.hasVehicle() && bell.docked());
        });
        after(200, () -> {
            check("however long one stands there, it stays where it hangs and nothing begins", () -> bell.docked() && !p.hasVehicle() && !knows("deep_ferry") && !Diver.of(p).met);
            FerrywomanEntity her = all(FerrywomanEntity.class, 40).get(0);
            put(p, 32.5, Deep.SURFACE + 2, 0.5, 180.0F);
            DevDeepDoor.told(p);
            Ferry.speak(p, her);
            check("spoken to, she begins to tell", () -> her.speaking() && her.topic().equals("meet") && her.line() == 0);
            List<String> told = DevDeepDoor.told(p);
            note("in the chat: " + told);
            check("what she tells is over her head, and nothing of it stands in the chat", () -> told.isEmpty());
        });
        after(195, () -> {
            FerrywomanEntity her = all(FerrywomanEntity.class, 40).get(0);
            check("she goes on, a line at a time", () -> her.topic().equals("meet") && her.line() >= 1);
            Ferry.speak(p, her);
            check("interrupted, she loses the thread", () -> her.topic().equals("cross"));
            DevDeepDoor.told(p);
            Ferry.speak(p, her);
            Ferry.speak(p, her);
            check("and says so once, however often one goes on", () -> her.topic().equals("cross") && DevDeepDoor.heard(p).stream().noneMatch(h -> h.contains("ferrywoman.cross")));
        });
        after(70, () -> {
            FerrywomanEntity her = all(FerrywomanEntity.class, 40).get(0);
            check("and begins from the beginning", () -> her.topic().equals("meet") && her.line() == 0);
        });
        after(1150, () -> {
            check("heard to the end she gives a camera and an album, and the log has three pages more", () -> Diver.of(p).met && p.getInventory().count(DeepThings.CAMERA) == 1 && p.getInventory().count(DeepThings.ALBUM) == 1
                && knows("deep_ferry") && knows("deep_photos") && knows("deep_bell"));
            check("what she wants is told in its turn", () -> "ask".equals(Ferry.topic(p, Diver.of(p))));
            // ---- the bell
            check("one sits down in the bell", () -> bell.interact(p, net.minecraft.util.Hand.MAIN_HAND).isAccepted() && p.getVehicle() == bell);
            p.setPitch(60.0F);
            p.forwardSpeed = 1.0F;
        });
        after(200, () -> {
            check("looking down and going forward, one goes down the chain, not fast", () -> !bell.docked() && bell.getY() < BellEntity.DOCK - 20 && bell.getY() > BellEntity.DOCK - 40 && Math.abs(bell.getX() - ocean.x() - 0.5) < 0.01);
            check("in it memory is whole and one is out of the water", () -> Memory.sheltered(p) && Memory.restores(p) && Diver.of(p).percent() == 100);
            check("a second one sits down by the first", () -> {
                ServerPlayerEntity q = DevDeepDoor.fake(server, "Friend");
                sleep(q);
                SleepManager.move(q, deep, bell.getX() + 3, bell.getY(), bell.getZ(), 0.0F, 0.0F);
                boolean in = q.startRiding(bell);
                Entity first = bell.at(0), second = bell.at(1);
                SleepManager.wake(q, SleepManager.Wake.WOKEN, 0.0F, null);
                server.getPlayerManager().remove(q);
                return in && first == p && second == q;
            });
            // (the event that tells of a lost connection comes on the thread of the connection: there nothing may be done to the world)
            check("whoever quits asleep is woken by the server, and not by the thread of their connection", () -> {
                ServerPlayerEntity q = sleeper(server, "Quitter");
                Thread wire = new Thread(() -> net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.DISCONNECT.invoker().onPlayDisconnect(q.networkHandler, server));
                wire.setDaemon(true);
                wire.start();
                try {
                    wire.join(4000L);
                } catch (InterruptedException e) {
                    return false;
                }
                boolean asleep = !wire.isAlive() && SleepManager.isAsleep(q);
                q.networkHandler.onDisconnected(net.minecraft.text.Text.literal("gone"));
                return asleep && !SleepManager.isAsleep(q) && server.getPlayerManager().getPlayer(q.getUuid()) == null && writtenAwake(q);
            });
            // (when the host of a game that was opened to the network goes, its guests are only taken off the list)
            check("and so is whoever is taken off the list of players without a word to their connection, before they are written down", () -> {
                ServerPlayerEntity q = sleeper(server, "Guest");
                boolean asleep = SleepManager.isAsleep(q);
                server.getPlayerManager().remove(q);
                boolean awake = !SleepManager.isAsleep(q) && writtenAwake(q);
                // (and what comes after that finds nothing left to do)
                q.getInventory().setStack(3, new ItemStack(Items.NETHER_STAR));
                com.windykindy49.dreamrift.core.Leaving.left(q.networkHandler);
                return asleep && awake && q.getInventory().getStack(3).isOf(Items.NETHER_STAR);
            });
            // (and so an older version could leave a game behind: its player in the dream, with their sleep at an end and nothing beside the bed)
            ServerPlayerEntity q = sleeper(server, "Stray");
            Dreamer of = DreamerState.of(q);
            of.dreamInventory = q.getInventory().writeNbt(new net.minecraft.nbt.NbtList());
            of.realInventory = new net.minecraft.nbt.NbtList();
            of.asleep = false;
            of.whole = false;
            server.getPlayerManager().remove(q);
        });
        after(5, () -> stray = DevDeepDoor.fake(server, "Stray"));
        after(5, () -> {
            check("whom an older version has left awake in a dream, that one wakes when they come in again, beside their bed and with nothing twice", () -> {
                Dreamer of = DreamerState.of(stray);
                String all = of.write().toString();
                note("the stray one is in " + stray.getWorld().getRegistryKey().getValue() + " at " + stray.getPos() + ", their body lay at " + of.bodyX + " " + of.bodyY + " " + of.bodyZ + "; the dreamer has " + of.dreamInventory);
                return of.whole && !SleepManager.isAsleep(stray) && stray.getWorld() == server.getOverworld() && stray.squaredDistanceTo(of.bodyX, of.bodyY, of.bodyZ) < 9.0 && stray.getInventory().isEmpty()
                    && all.indexOf("minecraft:emerald") >= 0 && all.indexOf("minecraft:emerald") == all.lastIndexOf("minecraft:emerald");
            });
            stray.networkHandler.onDisconnected(net.minecraft.text.Text.literal("gone"));
        });
        after(900, () -> {
            check("as it was made it goes no deeper than a hundred and fifty", () -> Deep.depth(bell.getY()) == 150 && bell.limit() == 150);
            Diver.of(p).parts |= Diver.HULL;
        });
        after(1100, () -> {
            note("the bell with one hull is at " + bell.getY());
            check("with a second hull it goes to three hundred, past the hole in the meadows", () -> Deep.depth(bell.getY()) == 300);
            Diver.of(p).parts |= Diver.HULL_2;
        });
        // (what the bell is made of it is told a little later; and most of the way is left out)
        until("the bell has its third hull", 60, () -> bell.limit() == 600);
        after(1, () -> bell.setPosition(bell.getX(), Deep.SURFACE - 575, bell.getZ()));
        after(260, () -> {
            note("the bell with two hulls is at " + bell.getY());
            check("with a third to six hundred, among the anchors", () -> Deep.depth(bell.getY()) == 600 && bell.limit() == 600);
            Diver.of(p).parts |= Diver.HULL_3;
        });
        until("the bell has the last of its hulls", 60, () -> bell.limit() == 900);
        after(1, () -> bell.setPosition(bell.getX(), Deep.SURFACE - 875, bell.getZ()));
        after(260, () -> {
            check("with the last of them it goes to the end of the chain", () -> Deep.depth(bell.getY()) == Deep.END && bell.limit() == 900);
            check("and there a hand holds it", () -> {
                int skin = 0;
                for (BlockPos b : BlockPos.iterate(new BlockPos(ocean.x() - 9, Deep.SURFACE - Deep.END - 34, ocean.z() - 9), new BlockPos(ocean.x() + 9, Deep.SURFACE - Deep.END - 2, ocean.z() + 9))) {
                    skin += deep.getBlockState(b).isOf(DeepThings.SKIN) ? 1 : 0;
                }
                note("of the hand there are " + skin + " blocks under the bell");
                return skin > 300;
            });
        });
        after(100, () -> {
            check("what the end of the chain is said to be is said, and the ferrywoman has a word about it", () -> (Diver.of(p).talk & 64) != 0);
            before = (float)bell.getY();
            p.forwardSpeed = 0.0F;
            p.updateInput(0.0F, 0.0F, true, false);
        });
        after(1250, () -> {
            check("holding the jump it is up from the very bottom within a minute", () -> bell.docked());
            p.updateInput(0.0F, 0.0F, false, false);
            p.stopRiding();
        });
        after(20, () -> {
            check("getting out at the pier one stands on its boards", () -> p.getY() > Deep.SURFACE && p.getX() - ocean.x() > 3.0);
            // ---- the water
            BlockPos w = open(new BlockPos(ocean.x() + 40, 440, ocean.z() + 60));
            check("under the surface it is water to whoever is in it, with no block of water there", () -> w != null && deep.getBlockState(w).isOf(Blocks.AIR) && deep.getFluidState(w).isOf(Fluids.WATER) && deep.getFluidState(w).isStill());
            check("over it there is none", () -> deep.getFluidState(w.withY(490)).isEmpty());
            deep.setBlockState(w, Blocks.STONE.getDefaultState());
            deep.breakBlock(w, false);
            check("where a block is taken away water closes over the place, and no block of water is left", () -> deep.getBlockState(w).isOf(Blocks.AIR) && Deep.wet(deep, w));
            put(p, 40.5, 400, 60.5, 0.0F);
            Diver.of(p).memory = 100.0F;
            p.tick();
            // whoever hangs quite still there for a minute is drifted against by a lamp jelly sooner or later, and it stings: this minute there are none
            jellies = DeepLife.JELLIES;
            DeepLife.JELLIES = 0;
            alone(deep);
        });
        after(1, () -> {
            p.baseTick();
            check("one swims in it", () -> p.isTouchingWater() && p.isSubmergedIn(FluidTags.WATER) && p.canBreatheInWater() && !Memory.sheltered(p));
        });
        after(1200, () -> {
            float left = Diver.of(p).memory;
            note("a minute in the Twilight leaves " + left);
            check("a minute in the water of the Twilight takes eight hundredths", () -> Math.abs(left - 92.0F) < 0.6F);
            check("and no breath, no health", () -> p.getHealth() == p.getMaxHealth() && p.getAir() == p.getMaxAir());
            DeepLife.JELLIES = jellies;
            Diver.of(p).memory = 61.0F;
        });
        after(20, () -> {
            check("below eight tenths names go, and only names", () -> Diver.of(p).bits == Memory.NAMES);
            check("one does not wake out in the water by one's own will", () -> {
                SleepManager.tryWake(p);
                return SleepManager.isAsleep(p);
            });
            Diver.of(p).memory = 59.0F;
        });
        after(20, () -> {
            check("below six tenths numbers", () -> Diver.of(p).bits == (Memory.NAMES | Memory.NUMBERS));
            Diver.of(p).memory = 40.0F;
        });
        after(20, () -> {
            check("then colours", () -> Diver.of(p).bits == (Memory.NAMES | Memory.NUMBERS | Memory.COLOURS));
            Diver.of(p).memory = 29.0F;
        });
        after(20, () -> {
            check("then faces", () -> Diver.of(p).bits == 15);
            Diver.of(p).memory = 14.0F;
        });
        after(20, () -> {
            check("then oneself", () -> Diver.of(p).bits == 31);
            ItemStack photo = new ItemStack(DeepThings.PHOTO);
            photo.getOrCreateNbt().putInt("Photo", 999);
            photo.getNbt().putInt("Holds", Memory.NAMES | Memory.COLOURS);
            Diver.of(p).shelf[0] = photo;
        });
        after(20, () -> {
            check("what a photograph on the shelf has on it does not go", () -> Diver.of(p).bits == (31 & ~(Memory.NAMES | Memory.COLOURS)));
            Diver.of(p).faded[0] = Diver.PHOTO_HOLDS;
        });
        after(20, () -> {
            check("until it has faded", () -> Diver.of(p).bits == 31);
            Diver.of(p).shelf[0] = ItemStack.EMPTY;
            Diver.of(p).faded[0] = 0;
            p.getInventory().setStack(20, new ItemStack(DeepThings.PEARL, 3));
            p.getInventory().setStack(21, new ItemStack(DeepThings.BRASS, 5));
            Memory.give(p, Memory.PEARL_GIVES);
            check("a pearl gives a quarter back", () -> Diver.of(p).memory > 36.0F && Diver.of(p).memory < 40.0F);
            Diver.of(p).memory = 0.05F;
        });
        after(20, () -> check("with the last of it one begins to turn over", () -> Diver.of(p).losing > 0 && SleepManager.isAsleep(p)));
        after(80, () -> {
            check("and wakes", () -> !SleepManager.isAsleep(p) && p.getWorld() == DevDeepDoor.overworld());
            check("what was gathered is not in the pockets of the dream any more, the camera is there with one", () -> p.getInventory().count(DeepThings.CAMERA) == 1 && p.getInventory().count(DeepThings.PEARL) == 0);
            deep.getChunk(new BlockPos(ocean.x() + 40, 350, ocean.z() + 60));
        });
        after(20, () -> {
            List<BundleEntity> lie = deep.getEntitiesByClass(BundleEntity.class, new Box(ocean.x() - 200, 0, ocean.z() - 200, ocean.x() + 200, 480, ocean.z() + 200), e -> true);
            check("it lies on the bottom of that layer, tied up", () -> lie.size() == 1 && lie.get(0).count() == 2 && lie.get(0).getY() > 330 && lie.get(0).getY() < 372 && !lie.get(0).isRemoved());
            sleep(p);
            check("asleep again the pockets are without it", () -> p.getInventory().count(DeepThings.PEARL) == 0 && p.getInventory().count(DeepThings.BRASS) == 0 && p.getInventory().count(DeepThings.CAMERA) == 1);
            DeepCommands.set(p, 0);
            Diver.of(p).newNight(p);
            p.teleport(deep, lie.get(0).getX(), lie.get(0).getY() + 1, lie.get(0).getZ(), 0.0F, 0.0F);
            lie.get(0).interact(p, net.minecraft.util.Hand.MAIN_HAND);
            check("the next night it can be picked up again", () -> p.getInventory().count(DeepThings.PEARL) == 3 && p.getInventory().count(DeepThings.BRASS) == 5 && lie.get(0).isRemoved());
            // ---- a buoy
            Diver.of(p).parts = Diver.HULL;
            BlockPos at = p.getBlockPos().withY(385);
            deep.setBlockState(at, DeepThings.BUOY.getDefaultState());
            DeepThings.BUOY.onPlaced(deep, at, deep.getBlockState(at), p, new ItemStack(DeepThings.BUOY_ITEM));
            check("a buoy marks its layer", () -> Diver.of(p).buoys[0] == 385 && Diver.of(p).buoys[1] == 0);
            put(p, 30.5, Deep.SURFACE + 2, 0.5, 90.0F);
        });
        after(60, () -> {
            bell = all(BellEntity.class, 60).get(0);
            p.startRiding(bell);
            check("not from where there is none", () -> !bell.from(p, 1));
            check("the descent may begin from it, behind the haze", () -> bell.from(p, 0) && bell.docked());
        });
        after(20, () -> {
            check("and there the bell hangs", () -> Math.abs(bell.getY() - 386) < 0.1 && p.getVehicle() == bell);
            p.updateInput(0.0F, 0.0F, true, false);
        });
        after(320, () -> {
            check("up again", () -> bell.docked());
            p.updateInput(0.0F, 0.0F, false, false);
            p.stopRiding();
            p.getInventory().setStack(20, new ItemStack(DeepThings.PEARL, 3));
            check("from the pier one wakes when one likes, with all one has gathered in the pockets of the dream", () -> {
                d().sleepStart -= 200;
                SleepManager.tryWake(p);
                return !SleepManager.isAsleep(p);
            });
            sleep(p);
            check("there it is", () -> p.getInventory().count(DeepThings.PEARL) >= 3);
            // ---- up the stair, back onto the plane
            DeepCommands.set(p, -1);
        });
        after(70, () -> put(p, DeepField.STAIR_FAR + 2.5, DeepField.STAIR_TOP, 0.5, 90.0F));
        after(30, () -> {
            check("up the stair one is on the plane again, by the arm", () -> Plane.is(p.getWorld()) && SleepManager.isDreaming(p));
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            p.setNoGravity(false);
            p.getInventory().clear();
            p.getInventory().setStack(0, new ItemStack(Items.DIAMOND, 0));
        });
    }
}
