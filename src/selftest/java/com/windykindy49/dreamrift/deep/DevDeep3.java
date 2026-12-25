package com.windykindy49.dreamrift.deep;

import static com.windykindy49.dreamrift.DevDeepDoor.after;
import static com.windykindy49.dreamrift.DevDeepDoor.check;
import static com.windykindy49.dreamrift.DevDeepDoor.note;

import com.windykindy49.dreamrift.DevDeepDoor;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.core.Visits;
import com.windykindy49.dreamrift.deep.block.DeepBlocks;
import com.windykindy49.dreamrift.deep.entity.BellEntity;
import com.windykindy49.dreamrift.deep.entity.BundleEntity;
import com.windykindy49.dreamrift.deep.entity.DiverEntity;
import com.windykindy49.dreamrift.deep.entity.FallenWhaleEntity;
import com.windykindy49.dreamrift.deep.entity.FerrywomanEntity;
import com.windykindy49.dreamrift.deep.entity.LampJellyEntity;
import com.windykindy49.dreamrift.deep.entity.LettersEntity;
import com.windykindy49.dreamrift.deep.entity.TailorFishEntity;
import com.windykindy49.dreamrift.deep.item.DeepItems;
import com.windykindy49.dreamrift.plane.Nest;
import com.windykindy49.dreamrift.plane.Plane;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import net.minecraft.advancement.Advancement;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/**
 * The third sitting: that the chapter never begins of itself and that nothing outside it leans on it; the ferrywoman's trades and rivets and the deeds of the three
 * layers; what each layer takes; those who live down there; two in one ocean; being killed, being struck awake and leaving the game while under water. It leaves
 * the world as a diver would who shuts the game down in the middle of it all: the fourth sitting, run on the same world, looks what came of that.
 */
public final class DevDeep3 {
    static ServerPlayerEntity p, q;
    static ServerWorld ow, deep;
    static Ocean ocean;
    private static float before, other;
    private static int jellies, tailors, chance;
    private static Vec3d was;
    private static LivingEntity one;
    private static final java.util.List<net.minecraft.entity.Entity> shoal = new java.util.ArrayList<>();
    private static BlockPos spot;

    private DevDeep3() {
    }

    private static Diver d() {
        return Diver.of(p);
    }

    static int count(ServerPlayerEntity who, Item kind) {
        return who.getInventory().count(kind);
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
    }

    /** Pieces of the deep are kept awake about the chain, as they are about one who swims there. */
    static void awake(int r) {
        for (int cx = -r; cx <= r; cx++) {
            for (int cz = -r; cz <= r; cz++) {
                deep.setChunkForced((ocean.x() >> 4) + cx, (ocean.z() >> 4) + cz, true);
            }
        }
    }

    private static <T extends Entity> List<T> all(Class<T> kind, Entity about, double r) {
        return deep.getEntitiesByClass(kind, about.getBoundingBox().expand(r), e -> !e.isRemoved());
    }

    /** Nobody comes by of themselves while this is watched. */
    private static void alone(boolean yes) {
        if (yes) {
            jellies = DeepLife.JELLIES;
            tailors = DeepLife.TAILORS;
            DeepLife.JELLIES = 0;
            DeepLife.TAILORS = 0;
            for (Entity e : deep.getOtherEntities(null, new Box(ocean.x() - 300, 0, ocean.z() - 300, ocean.x() + 300, 480, ocean.z() + 300), e -> e instanceof LampJellyEntity || e instanceof LettersEntity || e instanceof TailorFishEntity)) {
                e.discard();
            }
        } else {
            DeepLife.JELLIES = jellies;
            DeepLife.TAILORS = tailors;
        }
    }

    private static <T extends LivingEntity> T place(net.minecraft.entity.EntityType<T> kind, double x, double y, double z) {
        T e = kind.create(deep);
        e.refreshPositionAndAngles(x, y, z, 0.0F, 0.0F);
        deep.spawnEntity(e);
        return e;
    }

    private static void still(ServerPlayerEntity who) {
        who.prevX = who.getX();
        who.prevY = who.getY();
        who.prevZ = who.getZ();
        who.setVelocity(Vec3d.ZERO);
    }

    /** All in the data of the mod, but for what is the chapter's own, that speaks of a thing of the chapter. */
    private static List<String> leans(MinecraftServer server) {
        List<String> found = new ArrayList<>();
        for (String folder : new String[]{"loot_tables", "recipes", "advancements", "structures", "worldgen", "dreamrift_dreams", "dreamrift_diary", "dreamrift_places", "dreamrift_memories", "dreamrift_pairings", "predicates", "item_modifiers"}) {
            server.getResourceManager().findResources(folder, id -> id.getPath().endsWith(".json")).forEach((id, resource) -> {
                if (id.getPath().matches(".*/deep(_[a-z0-9_]*)?(/.*|\\.json)")) {
                    return;
                }
                try (var in = resource.getInputStream()) {
                    if (new String(in.readAllBytes(), StandardCharsets.UTF_8).contains("dreamrift:deep_")) {
                        found.add(id.toString());
                    }
                } catch (java.io.IOException e) {
                    found.add(id + " could not be read");
                }
            });
        }
        return found;
    }

    private static TreeSet<String> pages(ServerPlayerEntity who) {
        TreeSet<String> all = new TreeSet<>();
        for (String e : Sonnik.ENTRIES) {
            if (Sonnik.APART.test(e) && Sonnik.knows(DreamerState.of(who), e)) {
                all.add(e);
            }
        }
        return all;
    }

    private static boolean deeds(MinecraftServer server, ServerPlayerEntity who) {
        for (Advancement a : server.getAdvancementLoader().getAdvancements()) {
            if (a.getId().getPath().startsWith("deep/") && who.getAdvancementTracker().getProgress(a).isAnyObtained()) {
                return true;
            }
        }
        return false;
    }

    private static boolean carries(ServerPlayerEntity who) {
        for (int i = 0; i < who.getInventory().size(); i++) {
            if (Registries.ITEM.getId(who.getInventory().getStack(i).getItem()).getPath().startsWith("deep_")) {
                return true;
            }
        }
        return false;
    }

    // ---- the sitting
    public static void script(MinecraftServer server) {
        apart(server);
        ferry(server);
        street(server);
        whales(server);
        creatures(server);
        company(server);
        ends(server);
        DevDeep4.leave(server);
    }

    /** That it is beside the way: nobody comes to it who does not go to it, and nothing on the way asks for it. */
    private static void apart(MinecraftServer server) {
        after(5, () -> {
            p = DevDeepDoor.player();
            ow = DevDeepDoor.overworld();
            deep = Deep.world(server);
            if (SleepManager.isAsleep(p)) {
                SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            p.getInventory().clear();
            q = DevDeepDoor.fake(server, "Passer");
            q.teleport(ow, 6.5, DevDeepDoor.ground(), 6.5, 0.0F, 0.0F);
            DreamerState.of(q).bump(Nest.WINS, 1);
            check("somebody else has beaten the Eater and may go down", () -> Deep.open(q) && Diver.peek(q) == null && Ocean.ofOwner(q.getUuid()) == null);
            List<String> leans = leans(server);
            note("outside the chapter its things are spoken of in " + leans);
            check("nothing outside the chapter gives its things, asks for them or is made of them", leans::isEmpty);
            check("nor does a loose page of the book tell of it", () -> {
                for (int i = 0; i < 400 && Sonnik.learnRandom(q) != null; i++) {
                }
                return pages(q).isEmpty();
            });
        });
        for (int n = 0; n < 12; n++) {
            int night = n;
            after(4, () -> sleep(q));
            after(12, () -> {
                if (night % 2 == 1) {
                    // every second night on the plane, up and down by the very arm that runs down
                    BlockPos arm = Downflow.common();
                    ServerWorld plane = Plane.world(server);
                    plane.getChunk(arm);
                    SleepManager.move(q, plane, arm.getX() + 3.5, arm.getY() + 1, arm.getZ() + 0.5, 90.0F, 0.0F);
                    DreamerState.of(q).onPlane = true;
                    q.setNoGravity(true);
                }
            });
            after(90, () -> {
                q.setNoGravity(false);
                SleepManager.wake(q, SleepManager.Wake.WOKEN, 0.0F, null);
            });
        }
        after(5, () -> {
            note("after twelve nights: pages " + pages(q) + ", players in the deep " + deep.getPlayers().size() + ", oceans of theirs " + Ocean.ofOwner(q.getUuid()));
            check("twelve nights, six of them beside the arm itself: they were never in the deep, no ocean was made for them, nothing is written of them", () -> SleepManager.isAwakened(q) && Diver.peek(q) == null && Ocean.ofOwner(q.getUuid()) == null && deep.getPlayers().isEmpty());
            check("the book has the page of the stream they saw, and not one more", () -> pages(q).equals(new TreeSet<>(List.of("deep_stream"))));
            check("no deed of the chapter is theirs and nothing of it in their pockets", () -> !deeds(server, q) && !carries(q));
            check("nobody of the chapter lives anywhere but in the deep", () -> {
                for (ServerWorld w : server.getWorlds()) {
                    for (Entity e : w.iterateEntities()) {
                        if (w != deep && Registries.ENTITY_TYPE.getId(e.getType()).getPath().startsWith("deep_")) {
                            note("a stray: " + e);
                            return false;
                        }
                    }
                }
                return true;
            });
            check("a server may have none of it", () -> {
                DeepConfig.chapter = false;
                boolean shut = !Deep.open(q);
                DeepConfig.chapter = true;
                return shut && Deep.open(q);
            });
            server.getPlayerManager().remove(q);
        });
    }

    /** Her trades, her rivets, and her umbrella. */
    private static void ferry(MinecraftServer server) {
        after(5, () -> {
            // a place of the dreamer's own, which will stand in the Street: three blocks of gold one on another
            Dreamer me = DreamerState.of(p);
            spot = new BlockPos(40, DevDeepDoor.ground() + 3, 40);
            ow.getChunk(spot);
            for (BlockPos b : BlockPos.iterate(spot.add(-7, -1, -7), spot.add(7, 7, 7))) {
                ow.setBlockState(b, b.getY() < spot.getY() ? Blocks.STONE.getDefaultState() : Blocks.AIR.getDefaultState());
            }
            for (int i = 0; i < 3; i++) {
                ow.setBlockState(spot.add(2, i, 2), Blocks.GOLD_BLOCK.getDefaultState());
            }
            p.teleport(ow, spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 0.0F, 0.0F);
            p.setOnGround(true);
            me.places.clear();
            for (int i = 0; i < 60; i++) {
                Visits.mark(p, me, 0L);
            }
            if (me.count(Nest.WINS) == 0) {
                me.bump(Nest.WINS, 1);
            }
            p.teleport(ow, 0.5, DevDeepDoor.ground(), 0.5, 0.0F, 0.0F);
            sleep(p);
            Ocean.forget(p.getUuid());
            Deep.arrive(p);
            ocean = Ocean.at(p.getX());
            awake(9);
            put(p, 32.5, Deep.SURFACE + 2, 0.5);
            d().met = true;
            d().talk = 1;
        });
        after(60, () -> {
            p.getInventory().clear();
            for (int i = 0; i < Ferry.TRADES.length; i++) {
                int k = i;
                Ferry.Trade t = Ferry.TRADES[i];
                check("a trade: " + t.out(), () -> {
                    p.getInventory().clear();
                    for (ItemStack c : t.in()) {
                        p.getInventory().insertStack(c.copy());
                    }
                    boolean done = Ferry.trade(p, k) && count(p, t.out().getItem()) == t.out().getCount();
                    for (ItemStack c : t.in()) {
                        done &= c.isOf(t.out().getItem()) || count(p, c.getItem()) == 0;
                    }
                    p.getInventory().clear();
                    ItemStack less = t.in()[0].copy();
                    less.decrement(1);
                    p.getInventory().insertStack(less);
                    return done && !Ferry.trade(p, k) && count(p, t.in()[0].getItem()) == t.in()[0].getCount() - 1;
                });
            }
            check("too far from her nothing is traded", () -> {
                p.getInventory().clear();
                p.getInventory().insertStack(new ItemStack(DeepThings.SCRAP, 4));
                p.setPosition(ocean.x() + 12.5, Deep.SURFACE + 2, ocean.z() + 0.5);
                boolean no = !Ferry.trade(p, 3) && count(p, DeepThings.SCRAP) == 4;
                p.setPosition(ocean.x() + 32.5, Deep.SURFACE + 2, ocean.z() + 0.5);
                return no;
            });
            d().parts = 0;
            for (Ferry.Part part : Ferry.PARTS) {
                check("she rivets on the " + part.id() + " only when its turn has come, and only for what it costs", () -> {
                    int index = List.of(Ferry.PARTS).indexOf(part);
                    d().parts = part.needs();
                    d().deeds = 0;
                    p.getInventory().clear();
                    for (ItemStack c : part.cost()) {
                        p.getInventory().insertStack(c.copy());
                    }
                    boolean early = Ferry.part(p, index);
                    boolean right = early == part.after() < 0;
                    if (!early) {
                        d().deeds = 1 << part.after();
                        right &= Ferry.part(p, index);
                    }
                    for (ItemStack c : part.cost()) {
                        right &= count(p, c.getItem()) == 0;
                    }
                    for (ItemStack c : part.cost()) {
                        p.getInventory().insertStack(c.copy());
                    }
                    return right && d().has(part.bit()) && !Ferry.part(p, index);
                });
            }
            check("the hulls go on one after another, none before the one that is under it", () -> {
                boolean right = true;
                for (int i = 0; i < Ferry.PARTS.length; i++) {
                    if (Ferry.PARTS[i].needs() == 0) {
                        continue;
                    }
                    d().parts = 0;
                    d().deeds = 31;
                    p.getInventory().clear();
                    for (ItemStack c : Ferry.PARTS[i].cost()) {
                        p.getInventory().insertStack(c.copy());
                    }
                    right &= !Ferry.part(p, i);
                }
                return right;
            });
            d().parts = 0;
            d().deeds = 0;
            d().talk = 0;
            d().memory = 100.0F;
            p.getInventory().clear();
            check("the first thing she asks about is her umbrella", () -> "ask".equals(Ferry.topic(p, d())));
            int[] u = DeepBuild.umbrella(ocean.seed);
            spot = new BlockPos(ocean.x() + u[0], u[2] + 1, ocean.z() + u[1]);
            put(p, u[0] + 1.5, u[2] + 1, u[1] + 0.5);
        });
        after(20, () -> {
            check("where it is said to be, the umbrella lies in the meadow", () -> deep.getBlockState(spot).isOf(DeepThings.LOST) && deep.getBlockState(spot).get(DeepBlocks.Lost.KIND) == DeepBlocks.Lost.HERS);
            deep.getBlockState(spot).onUse(deep, p, Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(spot), Direction.UP, spot, false));
            check("it is picked up with a hand, and water closes over the place", () -> count(p, DeepThings.HER_UMBRELLA) == 1 && deep.getBlockState(spot).isOf(Blocks.AIR));
            put(p, 32.5, Deep.SURFACE + 2, 0.5);
        });
        after(20, () -> {
            FerrywomanEntity her = all(FerrywomanEntity.class, p, 40).get(0);
            Ferry.speak(p, her);
            check("she sees it at once", () -> her.topic().equals("umbrella"));
        });
        after(780, () -> check("heard out, she takes it, and gives the gift of the Twilight and a tenth more memory", () -> count(p, DeepThings.HER_UMBRELLA) == 0 && d().gift(0) && d().most() == 110.0F));
    }

    /** Where the eyes of one are who stands before a piano; and where on the case the ray enters on its way to a key. */
    private static Vec3d eye(BlockPos piano, Direction front) {
        return Vec3d.ofBottomCenter(piano).add(front.getOffsetX() * 1.1, 1.62, front.getOffsetZ() * 1.1);
    }

    private static Vec3d key(BlockPos piano, Direction front, int key) {
        Direction bass = front.rotateYClockwise();
        double along = (19 - key - 0.5 - 8.0) / 16.0, near = (8.0 - 2.5) / 16.0;
        Vec3d at = Vec3d.ofBottomCenter(piano).add(bass.getOffsetX() * along + front.getOffsetX() * near, 11.0 / 16.0, bass.getOffsetZ() * along + front.getOffsetZ() * near), eye = eye(piano, front);
        return eye.add(at.subtract(eye).multiply(0.88));
    }

    private static void press(BlockPos piano, Direction front, int key) {
        deep.getBlockState(piano).onUse(deep, p, Hand.MAIN_HAND, new BlockHitResult(key(piano, front, key), front, piano, false));
    }

    /** What the Street takes, its houses with air, places of one's own in it. */
    private static void street(MinecraftServer server) {
        after(5, () -> {
            put(p, 24.5, DeepField.GROUND[1] + 6, 0.5);
            d().memory = 100.0F;
        });
        after(1200, () -> {
            float took = 100.0F - d().memory;
            note("a minute on the Street took " + took);
            check("a minute on the Street takes thirteen hundredths", () -> Math.abs(took - Memory.STREET_TAKES) < 0.4F);
            // a house: some way along it there is one on each side
            spot = null;
            int g = DeepField.GROUND[1];
            for (int x = 28; x < 60 && spot == null; x++) {
                for (int z = DeepField.street(x) + 9; z < DeepField.street(x) + 16; z++) {
                    BlockPos b = new BlockPos(ocean.x() + x, g + 2, ocean.z() + z);
                    if (deep.getBlockState(b).isOf(Blocks.CAVE_AIR) && deep.getBlockState(b.up()).isOf(Blocks.CAVE_AIR)) {
                        spot = b;
                    }
                }
            }
            check("there is air in a house of the Street", () -> spot != null);
            p.setPosition(spot.getX() + 0.5, spot.getY() - 0.4, spot.getZ() + 0.5);
            d().memory = 70.0F;
        });
        after(300, () -> {
            check("there the water takes nothing and gives nothing back", () -> Memory.sheltered(p) && !Memory.restores(p) && Math.abs(d().memory - 70.0F) < 0.01F);
            int tables = 0, chests = 0, beds = 0, filled = 0, gold = 0, film = 0, ribbons = 0;
            BlockPos gold0 = null;
            for (int x = -136; x <= 136; x++) {
                for (int z = -34; z <= 34; z++) {
                    for (int y = DeepField.GROUND[1]; y < DeepField.GROUND[1] + 18; y++) {
                        BlockPos b = new BlockPos(ocean.x() + x, y, ocean.z() + z);
                        if (!deep.isChunkLoaded(b.getX() >> 4, b.getZ() >> 4)) {
                            continue;
                        }
                        BlockState s = deep.getBlockState(b);
                        tables += s.isOf(DeepThings.SETTING) ? 1 : 0;
                        beds += s.getBlock() instanceof BedBlock ? 1 : 0;
                        film += s.isOf(DeepThings.FILM) ? 1 : 0;
                        ribbons += s.isOf(Blocks.BLACK_WOOL) ? 1 : 0;
                        if (s.isOf(Blocks.GOLD_BLOCK)) {
                            gold++;
                            gold0 = b;
                        }
                        if (s.isOf(Blocks.CHEST) && deep.getBlockEntity(b) instanceof ChestBlockEntity chest) {
                            chests++;
                            chest.checkLootInteraction(p);
                            filled += chest.isEmpty() ? 0 : 1;
                        }
                    }
                }
            }
            note("on the Street: laid tables " + tables + ", halves of beds " + beds + ", chests " + chests + " of them with something in " + filled + ", gold " + gold + ", film " + film + ", black wool " + ribbons);
            check("tables are laid in its houses, beds made, chests stand there with something in them", () -> count(DeepThings.SETTING) > 20 && count(Blocks.CHEST) > 6);
            check("a place of one's own stands between the houses as it was, dry, in a film, with black ribbons about it", () -> count(Blocks.GOLD_BLOCK) == 3 && count(Blocks.BLACK_WOOL) >= 8);
            BlockPos at = gold0;
            check("one breathes there and forgets nothing", () -> {
                p.setPosition(at.getX() + 1.5, at.getY() - 2, at.getZ() + 0.5);
                return Memory.sheltered(p);
            });
            // ---- the piano behind the houses
            int[] f = DeepBuild.find(ocean.seed, 1, 0);
            BlockPos piano = new BlockPos(ocean.x() + f[0], f[2] + 1, ocean.z() + f[1]);
            deep.getChunk(piano);
            BlockState black = deep.getBlockState(piano);
            check("behind the houses there is a piano, the candles by it alight", () -> black.isOf(DeepThings.PIANO) && black.get(DeepBlocks.Find.SUNK)
                && BlockPos.stream(piano.add(-3, 0, -3), piano.add(3, 2, 3)).anyMatch(b -> deep.getBlockState(b).isOf(Blocks.CANDLE) && deep.getBlockState(b).get(net.minecraft.state.property.Properties.LIT)));
            check("each key under one's eye is half a tone from the next, whichever way it stands", () -> {
                for (Direction front : Direction.Type.HORIZONTAL) {
                    BlockState turned = black.with(net.minecraft.state.property.Properties.HORIZONTAL_FACING, front);
                    for (int key = 3; key <= 18; key++) {
                        int heard = DeepBlocks.Piano.key(turned, piano, eye(piano, front), key(piano, front, key));
                        if (heard != key) {
                            note("facing " + front + " key " + key + " was taken for " + heard);
                            return false;
                        }
                    }
                    if (DeepBlocks.Piano.key(turned, piano, eye(piano, front), Vec3d.ofCenter(piano).add(front.getOffsetX() * -0.7, 0.42, front.getOffsetZ() * -0.7)) != -1) {
                        note("facing " + front + " its lid was taken for a key");
                        return false;
                    }
                }
                return Math.abs(DeepBlocks.Piano.pitch(DeepBlocks.Piano.MIDDLE) - 1.0F) < 1.0E-5F && Math.abs(DeepBlocks.Piano.pitch(DeepBlocks.Piano.MIDDLE + 7) - 1.498F) < 0.001F;
            });
            check("the tune can be played through, and wants its last note", () -> java.util.Arrays.stream(DeepBlocks.Piano.TUNE).allMatch(n -> n[0] >= 3 && n[0] <= 18 && n[1] > 0)
                && DeepBlocks.Piano.TUNE[DeepBlocks.Piano.TUNE.length - 1][0] % 12 != DeepBlocks.Piano.WANTING);
            Direction front = black.get(net.minecraft.state.property.Properties.HORIZONTAL_FACING);
            Vec3d stands = eye(piano, front);
            p.setPosition(stands.x, stands.y - p.getStandingEyeHeight(), stands.z);
            d().memory = 40.0F;
            press(piano, front, 5);
            check("any other note is only a note", () -> d().memory == 40.0F && !d().tuneEnded);
            press(piano, front, DeepBlocks.Piano.WANTING);
            float after = d().memory;
            press(piano, front, DeepBlocks.Piano.WANTING);
            check("whoever strikes the last note has a piece of memory back, once in a sleep", () -> Math.abs(after - 40.0F - d().most() * Memory.PEARL_GIVES / 100.0F) < 0.01F && d().memory == after && d().tuneEnded);
            List<ItemStack> lifted = BellEntity.lift(deep, piano, p);
            check("and the arm of the bell lifts it like the others", () -> lifted.stream().anyMatch(q -> q.isOf(DeepThings.PIANO_ITEM)) && lifted.size() > 1 && !deep.getBlockState(piano).isOf(DeepThings.PIANO));
            // ---- a bed in a strange house
            for (BlockPos b : BlockPos.iterate(ocean.x() + 26, DeepField.GROUND[1], ocean.z() - 30, ocean.x() + 80, DeepField.GROUND[1] + 12, ocean.z() + 30)) {
                if (deep.getBlockState(b).getBlock() instanceof BedBlock) {
                    spot = b.toImmutable();
                    break;
                }
            }
            p.setPosition(spot.getX() + 0.5, spot.getY() + 1, spot.getZ() + 1.5);
            p.getInventory().clear();
            p.getInventory().insertStack(new ItemStack(DeepThings.PEARL, 2));
            DreamerState.of(p).sleepStart -= 200;
            p.interactionManager.interactBlock(p, deep, ItemStack.EMPTY, Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(spot), Direction.UP, spot, false));
            check("lying down in somebody's bed there is waking", () -> !SleepManager.isAsleep(p));
            sleep(p);
            check("with what one had gathered", () -> count(p, DeepThings.PEARL) == 2);
            DeepCommands.set(p, 2);
        });
    }

    private static int count(net.minecraft.block.Block kind) {
        int n = 0;
        for (int x = -136; x <= 136; x++) {
            for (int z = -34; z <= 34; z++) {
                for (int y = DeepField.GROUND[1]; y < DeepField.GROUND[1] + 18; y++) {
                    BlockPos b = new BlockPos(ocean.x() + x, y, ocean.z() + z);
                    n += deep.isChunkLoaded(b.getX() >> 4, b.getZ() >> 4) && deep.getBlockState(b).isOf(kind) ? 1 : 0;
                }
            }
        }
        return n;
    }

    /** The third layer: what it takes, the whale, its garden, its song. */
    private static void whales(MinecraftServer server) {
        after(5, () -> {
            put(p, 26.5, DeepField.GROUND[2] + 40, 0.5);
            d().memory = 100.0F;
        });
        after(1200, () -> {
            float took = 100.0F - d().memory;
            note("a minute in the Graveyard took " + took);
            check("a minute in the Graveyard takes nineteen", () -> Math.abs(took - Memory.WHALES_TAKE) < 0.5F);
            alone(true);
            p.getInventory().clear();
            put(p, DeepBuild.WHALE_X + 9.5, DeepField.GROUND[2] + 14, DeepBuild.WHALE_Z + 0.5);
        });
        after(40, () -> {
            List<FallenWhaleEntity> lie = all(FallenWhaleEntity.class, p, 60);
            check("the fallen whale lies there, bare, and does not sing", () -> lie.size() == 1 && lie.get(0).tufts() == 0 && !lie.get(0).sings());
            FallenWhaleEntity whale = lie.get(0);
            p.getInventory().selectedSlot = 0;
            List<String> said = new ArrayList<>(), heard = new ArrayList<>();
            DevDeepDoor.told(p);
            whale.interact(p, Hand.MAIN_HAND);
            DevDeepDoor.sent(p, said, heard);
            check("touched, it sighs, and from each of its five bare ribs something rises; nobody says what it wants", () -> said.isEmpty() && heard.contains("dreamrift:entity.deep_whale.sigh") && heard.stream().filter(h -> h.startsWith("particles")).count() >= 5);
            p.setStackInHand(Hand.MAIN_HAND, new ItemStack(DeepThings.GRASS_ITEM, 7));
            for (int i = 0; i < 4; i++) {
                whale.interact(p, Hand.MAIN_HAND);
            }
            check("four tufts are not enough", () -> Integer.bitCount(ocean.tufts) == 4 && !whale.sings() && p.getMainHandStack().getCount() == 3 && !d().gift(2));
            d().memory = 40.0F;
            whale.interact(p, Hand.MAIN_HAND);
            check("with the fifth it sings: the gift of the Graveyard, and a shell with the song in it", () -> whale.sings() && ocean.sang && d().gift(2) && count(p, DeepThings.SHELL) == 1 && p.getMainHandStack().getCount() == 2);
            whale.interact(p, Hand.MAIN_HAND);
            check("no more is planted than there are ribs", () -> p.getMainHandStack().getCount() == 2);
            d().memory = 40.0F;
        });
        after(600, () -> {
            float now = d().memory;
            note("half a minute by the whale that sings: from 40 to " + now);
            check("near it memory comes back faster than the water takes it", () -> Math.abs(now - 40.0F - (Memory.SONG_GIVES - Memory.WHALES_TAKE) / 2.0F) < 0.6F);
            // ---- and the scissors
            FallenWhaleEntity whale = all(FallenWhaleEntity.class, p, 60).get(0);
            put(p, 20.5, DeepField.GROUND[2] + 60, -40.5);
            for (int i = 0; i < 3; i++) {
                place(DeepThings.TAILOR_FISH, whale.getX() + i, DeepField.GROUND[2] + 9.0, whale.getZ() + 1.0);
            }
        });
        for (int i = 0; i < 120; i++) {
            // they are about the whale all the while, as they would be with nobody there to drive them off
            after(40, () -> {
                d().memory = d().most();
                if (Integer.bitCount(ocean.tufts) == 5) {
                    for (TailorFishEntity fish : deep.getEntitiesByClass(TailorFishEntity.class, new Box(ocean.x() - 200, 0, ocean.z() - 200, ocean.x() + 200, 180, ocean.z() + 200), e -> true)) {
                        fish.setPosition(ocean.x() + DeepBuild.WHALE_X + 1.5, DeepField.GROUND[2] + 9.0, ocean.z() + DeepBuild.WHALE_Z + 1.5);
                    }
                }
            });
        }
        after(5, () -> {
            note("tufts left on the whale with scissorfish about it: " + Integer.bitCount(ocean.tufts));
            check("left to the scissorfish the garden is eaten bare again, and the song stops", () -> Integer.bitCount(ocean.tufts) < 5 && !ocean.sings());
            check("but what was given is not taken back", () -> d().gift(2));
            ocean.tufts = 31;
            alone(false);
            alone(true);
        });
    }

    /** Whether there is nothing but water for so far eastwards of here. */
    private static boolean open(double dx, int y, double dz, int far) {
        for (BlockPos b : BlockPos.iterate(BlockPos.ofFloored(ocean.x() + dx - 3, y - 5, ocean.z() + dz - 5), BlockPos.ofFloored(ocean.x() + dx + far, y + 8, ocean.z() + dz + 5))) {
            deep.getChunk(b);
            if (!deep.getBlockState(b).isOf(Blocks.AIR)) {
                return false;
            }
        }
        return true;
    }

    /** A wall six blocks before the diver, seven wide and seven high. */
    private static void wall(net.minecraft.block.BlockState of) {
        for (BlockPos b : BlockPos.iterate(p.getBlockPos().add(6, -3, -3), p.getBlockPos().add(6, 3, 3))) {
            deep.setBlockState(b.toImmutable(), of);
        }
    }

    /** Each by the rule it has. */
    private static void creatures(MinecraftServer server) {
        after(5, () -> {
            // where there is open water, and no islet between
            double z = 60.5;
            for (int i = 0; i < 40 && !open(40.5, 400, z, 15); i++) {
                z += 3.0;
            }
            put(p, 40.5, 400, z);
            p.getInventory().clear();
            d().memory = 100.0F;
            still(p);
            one = place(DeepThings.LAMP_JELLY, p.getX() + 11.0, p.getY() + 1.0, p.getZ());
            p.setNoGravity(true);
        });
        for (int i = 0; i < 40; i++) {
            after(8, () -> still(p));
        }
        after(1, () -> {
            double far = Math.sqrt(one.squaredDistanceTo(p));
            note("a lamplighter that was eleven blocks off is now at " + far);
            check("a lamplighter comes to one who is quiet", () -> far < 5.5);
            check("and lights the water about it", () -> {
                for (BlockPos b : BlockPos.iterate(one.getBlockPos().add(-2, -2, -2), one.getBlockPos().add(2, 3, 2))) {
                    if (deep.getBlockState(b).isOf(DeepThings.GLOW)) {
                        return true;
                    }
                }
                return false;
            });
            // ---- a wall between them
            wall(DeepThings.GLASS.getDefaultState());
            one.setPosition(p.getX() + 11.0, p.getY() + 1.0, p.getZ());
            one.setVelocity(Vec3d.ZERO);
        });
        for (int i = 0; i < 80; i++) {
            after(8, () -> still(p));
        }
        after(1, () -> {
            double far = Math.sqrt(one.squaredDistanceTo(p));
            note("with a wall between them it is now at " + far);
            check("what stands in its way it goes round", () -> far < 5.5);
            wall(Blocks.AIR.getDefaultState());
            one.setPosition(p.getX() + 3.0, p.getY() + 1.0, p.getZ());
            p.setSprinting(true);
        });
        after(110, () -> {
            double far = Math.sqrt(one.squaredDistanceTo(p));
            note("after a stir it is at " + far);
            check("from one who makes a stir it keeps away", () -> far > 5.5);
            p.setSprinting(false);
            before = d().memory;
            p.setHealth(20.0F);
            one.setPosition(p.getX(), p.getY() + 0.4, p.getZ());
        });
        after(3, () -> {
            check("its tentacles take memory and hurt a little", () -> Math.abs(before - d().memory - d().most() * LampJellyEntity.STINGS / 100.0F) < 0.6F && p.getHealth() < 20.0F && p.getHealth() >= 18.0F);
            one.discard();
            // ---- the letter fish
            chance = LettersEntity.NAME_GONE;
            LettersEntity.NAME_GONE = 200;
            d().deeds = 0;
            // (while a name is gone they threaten nobody: the first word is a hint)
            d().stolenSlot = 8;
            d().stolenUntil = p.getServer().getTicks() + 100000;
            LettersEntity school = place(DeepThings.LETTERS, p.getX() + 4.0, p.getY() + 1.0, p.getZ());
            one = school;
            was = null;
        });
        for (int i = 0; i < 80; i++) {
            after(5, () -> {
                if (one instanceof LettersEntity school && was == null && school.word() == 0) {
                    was = school.getPos();
                    before = (float)Math.hypot(was.x - ocean.x() - DeepBuild.umbrella(ocean.seed)[0], was.z - ocean.z() - DeepBuild.umbrella(ocean.seed)[1]);
                }
            });
        }
        after(1, () -> {
            float now = (float)Math.hypot(one.getX() - ocean.x() - DeepBuild.umbrella(ocean.seed)[0], one.getZ() - ocean.z() - DeepBuild.umbrella(ocean.seed)[1]);
            note("letter fish gave the word at " + was + ", " + before + " from the umbrella; now " + now);
            check("letter fish make the word of what is to be found in the layer", () -> was != null);
            check("and swim a way towards it", () -> now < before - 1.5F);
            p.getInventory().selectedSlot = 4;
            p.getInventory().setStack(4, new ItemStack(Items.GOLDEN_APPLE));
            d().stolenSlot = -1;
            one.setPosition(p.getX() + 5.0, p.getY() + 1.0, p.getZ());
            ((LettersEntity)one).form(100, 130);
        });
        for (int i = 0; i < 13; i++) {
            after(10, () -> still(p));
        }
        after(5, () -> {
            check("a word that threatens comes up to one's face, and the name of a thing is eaten", () -> d().stolenSlot == 4);
            LettersEntity school = (LettersEntity)one;
            check("no second one while the first is gone", () -> !school.bite(p));
        });
        after(230, () -> {
            check("in its time it comes back of itself", () -> d().stolenSlot == -1);
            LettersEntity.NAME_GONE = chance;
            one.discard();
            d().deeds = 1;
            // ---- the scissorfish
            put(p, 40.5, 120, 60.5);
            p.setNoGravity(true);
            p.setHealth(20.0F);
            d().memory = 110.0F;
            for (BlockPos b : BlockPos.iterate(p.getBlockPos().add(-24, -10, -24), p.getBlockPos().add(24, 10, 24))) {
                if (deep.getBlockState(b).isOf(DeepThings.GLOW)) {
                    deep.setBlockState(b, Blocks.AIR.getDefaultState());
                }
            }
            one = place(DeepThings.TAILOR_FISH, p.getX() + 9.0, p.getY(), p.getZ());
            for (int i = 0; i < 4; i++) {
                shoal.add(place(DeepThings.TAILOR_FISH, p.getX() - 6.0 + i, p.getY() + 1.0, p.getZ() + 6.0));
            }
        });
        for (int i = 0; i < 60; i++) {
            after(10, () -> {
                still(p);
                if (p.hasStatusEffect(StatusEffects.SLOWNESS)) {
                    was = Vec3d.ZERO;
                }
                before = i(p.getHealth());
            });
        }
        after(1, () -> {
            note("half a minute among five scissorfish leaves " + p.getHealth());
            check("in the dark a scissorfish cuts one's laces: a nick, and one is slow", () -> was == Vec3d.ZERO && p.getHealth() < 20.0F);
            check("however many there are, one is nicked no more often than one ties one's laces", () -> p.getHealth() >= 20.0F - 2.0F * (600 / TailorFishEntity.TIES + 1));
            shoal.forEach(Entity::discard);
            shoal.clear();
            p.setHealth(20.0F);
            p.clearStatusEffects();
            // light about one, as from a lantern
            for (BlockPos b : BlockPos.iterate(p.getBlockPos().add(-4, -2, -4), p.getBlockPos().add(4, 3, 4))) {
                if ((b.getX() + b.getY() + b.getZ()) % 3 == 0 && deep.getBlockState(b).isOf(Blocks.AIR)) {
                    deep.setBlockState(b, DeepThings.LAMP.getDefaultState());
                }
            }
            one.setPosition(p.getX() + 7.0, p.getY(), p.getZ());
        });
        after(400, () -> {
            note("in the light the scissorfish is at " + Math.sqrt(one.squaredDistanceTo(p)) + ", health " + p.getHealth());
            check("in the light it lets one be", () -> p.getHealth() == 20.0F && ((TailorFishEntity)one).light() < TailorFishEntity.FEARS + 3);
            for (BlockPos b : BlockPos.iterate(p.getBlockPos().add(-5, -3, -5), p.getBlockPos().add(5, 4, 5))) {
                if (deep.getBlockState(b).isOf(DeepThings.LAMP)) {
                    deep.setBlockState(b, Blocks.AIR.getDefaultState());
                }
            }
            one.discard();
            // ---- the diver who does as one does
            p.setNoGravity(false);
            put(p, 30.5, DeepField.GROUND[1] + 1, DeepField.street(34) + 0.5);
        });
        after(60, () -> {
            List<DiverEntity> near = all(DiverEntity.class, p, 24.0);
            check("on the Street a diver stands", () -> near.size() == 1 && !near.get(0).named());
            one = near.get(0);
            one.setPosition(p.getX() + 5.0, DeepField.GROUND[1] + 1, p.getZ());
            p.setSneaking(true);
        });
        after(20, () -> {
            check("one crouches and he crouches", () -> one.isSneaking() && one.getPose() == net.minecraft.entity.EntityPose.CROUCHING);
            p.setSneaking(false);
            was = one.getPos();
        });
        for (int i = 0; i < 16; i++) {
            after(1, () -> p.setPosition(p.getX(), p.getY(), p.getZ() + 0.12));
        }
        after(4, () -> {
            note("one went two blocks to the south, he went " + one.getPos().subtract(was));
            check("one steps to the side and he steps along, as in a mirror", () -> !one.isSneaking() && one.getZ() - was.z > 0.5 && Math.abs(one.getX() - was.x) < 1.0);
            ((DiverEntity)one).name(p, "Ivan");
            d().memory = 110.0F;
            // he is left behind, far off, where nobody is
            one.discard();
            put(p, 40.5, 400, 60.5);
        });
        after(90, () -> {
            List<DiverEntity> near = all(DiverEntity.class, p, 40.0);
            check("he who has a name is with one again, wherever he was left, and there is one of him", () -> near.size() == 1 && near.get(0).named() && near.get(0).getCustomName().getString().equals("Ivan"));
        });
        after(1, () -> {
            // what one has put down oneself, and a thing that is awake and waits for its owner
            p.getInventory().clear();
            net.minecraft.entity.ItemEntity mine = lies(new ItemStack(Items.FEATHER));
            mine.setThrower(p.getUuid());
            lies(com.windykindy49.dreamrift.deep.wakeful.Wake.shown(new ItemStack(Items.IRON_SWORD)));
        });
        after(50, () -> check("what one has put down oneself he lets lie, and a thing that is awake as well", () -> count(p, Items.FEATHER) == 0 && count(p, Items.IRON_SWORD) == 0 && all(net.minecraft.entity.ItemEntity.class, p, 8.0).size() == 2));
        after(1, () -> {
            all(net.minecraft.entity.ItemEntity.class, p, 16.0).forEach(Entity::discard);
            lies(new ItemStack(Items.BONE));
        });
        DevDeepDoor.until("what is lost and lies about he brings", 300, () -> count(p, Items.BONE) == 1);
        after(5, () -> alone(false));
    }

    /** This lies in the water two steps from one. */
    private static net.minecraft.entity.ItemEntity lies(ItemStack what) {
        net.minecraft.entity.ItemEntity e = new net.minecraft.entity.ItemEntity(deep, p.getX() + 2.0, p.getY() + 1.0, p.getZ(), what, 0.0, 0.0, 0.0);
        deep.spawnEntity(e);
        return e;
    }

    private static float i(float health) {
        return health;
    }

    /** A second one in the same water. */
    private static void company(MinecraftServer server) {
        after(5, () -> {
            q = DevDeepDoor.fake(server, "Friend");
            sleep(q);
            Dreamer me = DreamerState.of(q);
            if (me.count(Nest.WINS) == 0) {
                me.bump(Nest.WINS, 1);
            }
            // one goes down the stream, and the other a moment after
            Deep.crossed(p);
            DeepCommands.set(p, -1);
        });
        after(70, () -> {
            Deep.arrive(p);
            check("whoever steps off a moment after another is on the same pier", () -> Deep.arrive(q) && Ocean.at(q.getX()) == ocean && Deep.company(deep, ocean).size() == 2);
            check("an ocean of their own is not made for that", () -> Ocean.ofOwner(q.getUuid()) == null);
        });
        after(20, () -> {
            put(p, 40.5, 400, 60.5);
            put(q, 44.5, 400, 60.5);
            d().memory = d().most() * 0.4F;
            Diver.of(q).memory = Diver.of(q).most();
        });
        after(20, () -> {
            check("with a friend by who sees colours, one's own hold out", () -> (d().bits & Memory.COLOURS) == 0 && (d().bits & Memory.NUMBERS) != 0);
            Diver.of(q).memory = Diver.of(q).most() * 0.4F;
        });
        after(20, () -> {
            Diver.of(q).bits |= Memory.COLOURS;
        });
        after(11, () -> {
            check("not when the friend has forgotten them as well", () -> (d().bits & Memory.COLOURS) != 0 || (Diver.of(q).bits & Memory.COLOURS) == 0);
            d().memory = d().most();
            Diver.of(q).memory = Diver.of(q).most();
            p.setHealth(20.0F);
            check("dreamers do each other no harm there", () -> !p.damage(deep.getDamageSources().playerAttack(q), 6.0F) && p.getHealth() == 20.0F);
            // ---- a dome of one's friend
            spot = null;
            for (int r = 40; r < 100 && spot == null; r += 4) {
                for (int a = 0; a < 24 && spot == null; a++) {
                    int dx = (int)(Math.cos(a * Math.PI / 12.0) * r), dz = (int)(Math.sin(a * Math.PI / 12.0) * r);
                    int[] at = DeepField.ground(ocean.seed, 0, dx, dz);
                    if (at != null && deep.isChunkLoaded(ocean.x() + dx >> 4, ocean.z() + dz >> 4)) {
                        BlockPos b = new BlockPos(ocean.x() + dx, at[0] + 1, ocean.z() + dz);
                        p.setPosition(b.getX() + 7.5, b.getY(), b.getZ() + 0.5);
                        spot = Domes.raise(p, b) == null ? b : null;
                    }
                }
            }
            Domes.finish();
            check("one may go into the dome of another and remember there, but not build in it nor fold it up", () -> {
                q.setPosition(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5);
                boolean in = Memory.restores(q) && Memory.sheltered(q) && !Domes.mine(q, spot.east(2)) && Domes.mine(p, spot.east(2));
                q.setSneaking(true);
                Domes.touch(q, spot.up(3));
                q.setSneaking(false);
                return in && ocean.domes.size() == 1 && deep.getBlockState(spot.up(3)).isOf(DeepThings.DOME_HEART);
            });
            // ---- both in the bell: what either has had made is there for both
            BellEntity bell = DeepLife.bell(deep, ocean);
            Diver.of(p).parts = Diver.HULL;
            Diver.of(q).parts = Diver.LANTERN;
            put(p, 6.5, Deep.SURFACE + 2, 0.5);
            put(q, 6.5, Deep.SURFACE + 2, 1.5);
            p.startRiding(bell, true);
            q.startRiding(bell, true);
        });
        after(30, () -> {
            BellEntity bell = DeepLife.bell(deep, ocean);
            check("in one bell the parts of both are there", () -> bell.has(Diver.HULL) && bell.has(Diver.LANTERN) && bell.limit() == 300);
            q.stopRiding();
            SleepManager.wake(q, SleepManager.Wake.WOKEN, 0.0F, null);
        });
        after(30, () -> {
            BellEntity bell = DeepLife.bell(deep, ocean);
            check("when one of them has gone, theirs are gone with them", () -> bell.has(Diver.HULL) && !bell.has(Diver.LANTERN));
            p.stopRiding();
            server.getPlayerManager().remove(q);
        });
    }

    private static String settings() {
        try {
            return java.nio.file.Files.readString(net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("dreamrift.json"));
        } catch (java.io.IOException e) {
            return e.toString();
        }
    }

    /** Killed, struck awake, gone from the game: each in the middle of the water. */
    private static void ends(MinecraftServer server) {
        after(5, () -> {
            p.getInventory().clear();
            p.getInventory().insertStack(new ItemStack(DeepThings.PEARL, 5));
            p.getInventory().insertStack(new ItemStack(DeepThings.CAMERA));
            put(p, 50.5, 390, 40.5);
            check("struck on the body one wakes from any depth, and what was gathered is still in the pockets of the dream", () -> {
                SleepManager.wake(p, SleepManager.Wake.DAMAGE, 0.0F, null);
                return !SleepManager.isAsleep(p) && p.getWorld() == ow;
            });
        });
        after(45, () -> {
            sleep(p);
            check("there it is", () -> count(p, DeepThings.PEARL) == 5);
            DeepCommands.set(p, 0);
            put(p, 50.5, 390, 40.5);
            server.getCommandManager().executeWithPrefix(server.getCommandSource(), "dreamrift deep off");
            check("shut by the one who keeps the server while one is down there: one wakes, there is no way down for anybody, and it is written with the settings", () -> !SleepManager.isAsleep(p)
                && p.getWorld() == ow && !Deep.open(p) && settings().contains("\"deep_sleep\": false"));
            server.getCommandManager().executeWithPrefix(server.getCommandSource(), "dreamrift deep on");
            check("and may be opened again", () -> Deep.open(p) && settings().contains("\"deep_sleep\": true"));
        });
        after(45, () -> {
            sleep(p);
            check("nothing of what one had is lost by that", () -> count(p, DeepThings.PEARL) == 5);
            DeepCommands.set(p, 0);
            put(p, 50.5, 390, 40.5);
        });
        after(30, () -> {
            p.timeUntilRegen = 0;
            p.damage(deep.getDamageSources().generic(), 1000.0F);
            check("killed down there one wakes, worn out", () -> !SleepManager.isAsleep(p) && p.isAlive() && p.hasStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS));
        });
        after(20, () -> {
            List<BundleEntity> lie = deep.getEntitiesByClass(BundleEntity.class, new Box(ocean.x() - 200, 330, ocean.z() - 200, ocean.x() + 200, 480, ocean.z() + 200), e -> !e.isRemoved());
            check("what was gathered lies in a bundle on the bottom", () -> lie.size() == 1 && lie.get(0).count() == 1 && lie.get(0).whose().equals("Dreamer"));
            lie.forEach(Entity::discard);
            sleep(p);
            check("and not in the pockets", () -> count(p, DeepThings.PEARL) == 0 && count(p, DeepThings.CAMERA) == 1);
            // ---- a fourth night is one too many
            DeepCommands.set(p, 0);
            p.getInventory().insertStack(new ItemStack(DeepThings.BRASS, 3));
            put(p, 50.5, 390, 40.5);
            BundleEntity b = Lost.sink(p);
            Lost.tell(p, b);
            spot = b.getBlockPos();
            java.util.Map<String, net.minecraft.text.Text> notes = new java.util.HashMap<>();
            Lost.notes(DreamerState.of(p), notes);
            check("where it lies, and how long it will, is in the dream book", () -> notes.containsKey("deep_memory"));
            for (int i = 0; i < Lost.WAITS; i++) {
                d().newNight(p);
            }
        });
        after(230, () -> {
            check("through three more descents it lies there", () -> all(BundleEntity.class, p, 200.0).size() == 1);
            d().newNight(p);
            java.util.Map<String, net.minecraft.text.Text> notes = new java.util.HashMap<>();
            Lost.notes(DreamerState.of(p), notes);
            check("and after that the book says nothing of it", () -> notes.isEmpty());
        });
        after(230, () -> check("after the fourth it is gone", () -> all(BundleEntity.class, p, 200.0).isEmpty()));
        after(5, () -> {
            // ---- gone from the game while the haze closes
            p.getInventory().insertStack(new ItemStack(DeepThings.PEARL, 4));
            Deep.behindVeil(p, () -> check("nothing is done behind the haze for one who has left", () -> false));
            p.networkHandler.onDisconnected(net.minecraft.text.Text.literal("left"));
            check("whoever leaves the game in the middle of the water is awake and weighs what they weighed", () -> !DreamerState.peek(server, p.getUuid()).asleep && !p.hasNoGravity() && !Deep.waits(p));
        });
        after(40, () -> {
            p = DevDeepDoor.again(server);
            check("come back, one stands in the world, and the chapter knows them", () -> p.getWorld() == ow && !SleepManager.isAsleep(p) && Diver.peek(p) != null && Diver.of(p).met && Diver.of(p).gift(1));
            sleep(p);
            check("what was gathered before the wire broke is in the pockets of the dream", () -> count(p, DeepThings.PEARL) == 4);
        });
        after(5, () -> {
            // ---- a nightmare, and the water
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            DreamerState.of(p).badDream = true;
            DreamerState.of(p).badRule = "darkness";
        });
        after(45, () -> {
            sleep(p);
            check("one's own dream may be a nightmare", () -> com.windykindy49.dreamrift.core.Nightmares.of(p.getUuid()) != null);
            DeepCommands.set(p, 0);
            check("but none follows anybody under the water: it waits for another night", () -> com.windykindy49.dreamrift.core.Nightmares.of(p.getUuid()) == null && DreamerState.of(p).badDream && Deep.is(p.getWorld()));
            DreamerState.of(p).badDream = false;
            DreamerState.of(p).badRule = "";
        });
    }
}
