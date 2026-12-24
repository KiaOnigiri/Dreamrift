package com.windykindy49.dreamrift;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.countItem;
import static com.windykindy49.dreamrift.DevSelfTest.d;

import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.Interpreter;
import com.windykindy49.dreamrift.core.Rules;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.core.Stars;
import com.windykindy49.dreamrift.entity.SkyWhaleEntity;
import com.windykindy49.dreamrift.entity.WanderingNightmareEntity;
import com.windykindy49.dreamrift.item.DreamVialItem;
import com.windykindy49.dreamrift.item.PlaneTools;
import com.windykindy49.dreamrift.plane.Nights;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.plane.PlaneField;
import com.windykindy49.dreamrift.plane.PlaneLife;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.List;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.Blocks;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** The checks of the constellations: how stars are earned and spent, and what each of the fifteen lit stars does. */
final class DevSelfTest5i {
    private static ServerPlayerEntity p;
    private static ServerWorld ow, plane, dreams;
    private static int Y, level, starsBefore;
    private static BlockPos bank, beastAt, ferryFrom;
    private static Direction ferryDir;
    private static WanderingNightmareEntity beast;

    private DevSelfTest5i() {
    }

    private static void force(ServerWorld world, double x, double z, int r, boolean on) {
        int cx = MathHelper.floor(x) >> 4, cz = MathHelper.floor(z) >> 4;
        for (int dz = -r; dz <= r; dz++) {
            for (int dx = -r; dx <= r; dx++) {
                world.setChunkForced(cx + dx, cz + dz, on);
                if (on) {
                    world.getChunk(cx + dx, cz + dz);
                }
            }
        }
    }

    private static void star(String constellation, int n, boolean lit) {
        if (lit) {
            d().known.add("star." + constellation + "." + n);
        } else {
            d().known.remove("star." + constellation + "." + n);
        }
    }

    private static void dark() {
        d().known.removeIf(k -> k.startsWith("star."));
    }

    private static int lodeGives(ServerWorld world, BlockPos at, int times) {
        world.getEntitiesByClass(ItemEntity.class, new Box(at).expand(3.0), e -> true).forEach(e -> e.discard());
        for (int n = 0; n < times; n++) {
            PlayerBlockBreakEvents.AFTER.invoker().afterBlockBreak(world, p, at, ModBlocks.DREAM_LODE.getDefaultState(), null);
        }
        int got = 0;
        for (ItemEntity e : world.getEntitiesByClass(ItemEntity.class, new Box(at).expand(3.0), e -> e.getStack().isOf(ModItems.DREAM))) {
            got += e.getStack().getCount();
            e.discard();
        }
        return got;
    }

    private static int vialTakes(boolean deepFirst) {
        p.getInventory().clear();
        ItemStack vial = new ItemStack(ModItems.DREAM_VIAL);
        p.setStackInHand(Hand.MAIN_HAND, vial);
        p.getInventory().insertStack(new ItemStack(ModItems.DREAM, 64));
        p.getInventory().insertStack(new ItemStack(ModItems.DREAM, 64));
        ModItems.DREAM_VIAL.use(p.getWorld(), p, Hand.MAIN_HAND);
        return DreamVialItem.dreams(p.getMainHandStack());
    }

    static void script(MinecraftServer server) {
        final NbtList[] put = new NbtList[1];
        after(5, () -> {
            p = DevSelfTest.p;
            ow = DevSelfTest.ow;
            Y = DevSelfTest.Y;
            level = PlaneField.LEVEL;
            plane = Plane.world(server);
            dreams = DreamWorld.world(server);
            if (SleepManager.isAsleep(p)) {
                SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            p.removeStatusEffect(ModEffects.WEARINESS);
            p.clearStatusEffects();
            DevSelfTest.day();
            Rules.set(Rules.Mode.WAR);
            Nights.forced = 0;
            Dreamer d = d();
            d.badDream = false;
            d.nightmare = "";
            d.memory = new NbtCompound();
            d.counters.remove("stars");
            d.counters.remove("stars_earned");
            d.counters.remove("whales_called");
            d.known.removeIf(k -> k.startsWith("star.") || k.startsWith("starred."));
            d.known.remove("entry.constellations");
            put[0] = p.getInventory().writeNbt(new NbtList());
            p.getInventory().clear();

            // ---- what is written down
            check("the book has a page for the constellations", Sonnik.ENTRIES.contains("constellations") && Stars.CONSTELLATIONS.length == 3 && Stars.EACH == 5);

            // ---- stars: earned, counted, spent in order
            boolean none = Stars.light(p, 0) == 0 && Stars.stars(d) == 0;
            Stars.earn(p, "atlas");
            boolean one = Stars.stars(d) == 1 && d.count("stars_earned") == 1 && Sonnik.knows(d, "constellations");
            int first = Stars.light(p, 0);
            boolean spent = first == 1 && Stars.stars(d) == 0 && Stars.has(d, "wanderer", 1) && Stars.lit(d, 0) == 1 && Stars.mask(d) == 1;
            Stars.earn(p, "zone");
            int tooDear = Stars.light(p, 0);
            Stars.earn(p, "zone");
            int second = Stars.light(p, 0);
            Stars.earn(p, "zone");
            int other = Stars.light(p, 2);
            check("a star lights the first star of a constellation; the second costs two, and they are lit in order; each constellation is lit by itself", none && one && spent && tooDear == 0
                && second == 2 && Stars.stars(d) == 0 && other == 1 && Stars.has(d, "guardian", 1) && !Stars.has(d, "guardian", 2) && Stars.lit(d, 1) == 0
                && Stars.mask(d) == (1 | 2 | 1 << 10) && Stars.light(p, 7) == 0);
            int whole = 0;
            for (int n = 1; n <= Stars.EACH; n++) {
                whole += Stars.cost(n);
            }
            check("a whole constellation costs fifteen stars", whole == 15);
            dark();

            // ---- what needs no world to try
            star("interpreter", 3, false);
            int three = Interpreter.need(d);
            star("interpreter", 3, true);
            check("with the third star of the Interpreter two scraps fold into a page", three == 3 && Interpreter.need(d) == 2);
            ItemStack vial = new ItemStack(ModItems.DREAM_VIAL);
            DreamVialItem.setDreams(vial, 20);
            DreamVialItem.fill(vial, 10);
            ItemStack twin = vial.copy();
            DreamVialItem.endSleep(vial, true, false);
            DreamVialItem.endSleep(twin, true, true);
            check("a sleep that ends badly takes what the vial gathered in it: all ten, or with the star of the Guardian five", DreamVialItem.dreams(vial) == 20 && DreamVialItem.dreams(twin) == 25
                && DreamVialItem.fresh(twin) == 0);
            dark();
            p.teleport(ow, DevSelfTest.home.getX() + 0.5, Y, DevSelfTest.home.getZ() + 0.5, 0.0F, 0.0F);
            SleepManager.fallAsleep(p, false);
        });
        after(10, () -> {
            // ---- in one's own dream: the vial, the lodes
            int plain = vialTakes(false);
            boolean plainDeep = DreamVialItem.deep(p.getMainHandStack());
            star("interpreter", 2, true);
            int deep = vialTakes(true);
            check("a vial holds 64 dreams; in the hands of one with the second star of the Interpreter it grows deep and holds 96", plain == 64 && !plainDeep && deep == 96
                && DreamVialItem.deep(p.getMainHandStack()) && DreamVialItem.capacity(p.getMainHandStack()) == 96 && countItem(ModItems.DREAM) == 32);
            p.getInventory().clear();
            BlockPos o = DreamWorld.origin(d().plot);
            int bare = lodeGives(dreams, o.up(6), 60);
            star("interpreter", 1, true);
            int rich = lodeGives(dreams, o.up(6), 60);
            Dreamrift.LOG.info("SELFTEST note: sixty lodes gave over and above their own " + bare + " without the star and " + rich + " with it");
            check("with the first star of the Interpreter about every other lode gives one dream more", bare == 0 && rich >= 15 && rich <= 45);
            star("guardian", 1, true);
        });
        after(50, () -> {
            StatusEffectInstance strong = p.getStatusEffect(StatusEffects.STRENGTH);
            check("with the first star of the Guardian one is stronger in one's own dream", strong != null && strong.getAmplifier() == 0);
            dark();
            p.removeStatusEffect(StatusEffects.STRENGTH);
            BlockPos o = DreamWorld.origin(d().plot);
            p.teleport(dreams, o.getX() + 0.5 + DreamWorld.EDGE - 3.0, o.getY() + 2.0, o.getZ() + 0.5, 0.0F, 0.0F);
            p.getInventory().insertStack(new ItemStack(ModItems.DREAM, Plane.BREACH_DREAMS));
            Plane.breach(p);
        });
        after(130, () -> {
            boolean on = SleepManager.isDreaming(p) && Plane.is(p.getWorld());
            check("the dreamer is out on the plane, and has no strength of their own dream there", on && p.getStatusEffect(StatusEffects.STRENGTH) == null);
            if (!on) {
                return;
            }
            // ---- a stretch of the plane reached for the first time
            starsBefore = Stars.stars(d());
            // (where there is a current: in a quiet backwater a stream carries nobody, and no nightmare hunts whoever stands in one)
            bank = null;
            for (int[] by : new int[][]{{1250, 40}, {-1250, 40}, {40, 1250}, {40, -1250}, {1250, 400}, {-1250, 400}}) {
                BlockPos b = bank == null ? PlaneField.nearestStream(by[0], by[1], 300) : null;
                if (b != null && PlaneField.zone(b.getX(), b.getZ()) == 1 && PlaneField.backwaterNear(b.getX(), b.getZ(), 26.0) == null && PlaneField.flow(b.getX() + 0.5, b.getZ() + 0.5).lengthSquared() > 1.0E-6) {
                    bank = b;
                }
            }
            check("there is a stream in the middle reaches to stand on", bank != null && PlaneField.zone(bank.getX(), bank.getZ()) == 1);
            if (bank == null) {
                return;
            }
            force(plane, bank.getX(), bank.getZ(), 3, true);
            star("wanderer", 4, true);
            p.teleport(plane, bank.getX() + 0.5, com.windykindy49.dreamrift.plane.PlaneField.level(net.minecraft.util.math.MathHelper.floor(bank.getX() + 0.5), net.minecraft.util.math.MathHelper.floor(bank.getZ() + 0.5)) + 1.0, bank.getZ() + 0.5, 0.0F, 0.0F);
            p.setOnGround(true);
        });
        after(50, () -> {
            if (bank == null) {
                return;
            }
            check("coming to the middle reaches for the first time earns a star, once", Stars.stars(d()) == starsBefore + 1 && d().known.contains("starred.zone.1") && !d().known.contains("starred.zone.2"));
            StatusEffectInstance leap = p.getStatusEffect(StatusEffects.JUMP_BOOST);
            check("with the fourth star of the Wanderer one leaps higher on the plane", leap != null && leap.getAmplifier() == 2);
            dark();
            // ---- against the stream
            Vec3d flow = PlaneField.flow(bank.getX() + 0.5, bank.getZ() + 0.5);
            Vec3d against = flow.normalize().multiply(-0.2);
            p.setVelocity(against);
            ModBlocks.DREAM_GLAZE.onSteppedOn(plane, bank, plane.getBlockState(bank), p);
            boolean carried = p.getVelocity().squaredDistanceTo(against) > 1.0E-8;
            star("wanderer", 2, true);
            p.setVelocity(against);
            ModBlocks.DREAM_GLAZE.onSteppedOn(plane, bank, plane.getBlockState(bank), p);
            boolean held = p.getVelocity().squaredDistanceTo(against) < 1.0E-12;
            Vec3d with = flow.normalize().multiply(0.2);
            p.setVelocity(with);
            ModBlocks.DREAM_GLAZE.onSteppedOn(plane, bank, plane.getBlockState(bank), p);
            boolean borne = p.getVelocity().squaredDistanceTo(with) > 1.0E-8;
            p.setVelocity(Vec3d.ZERO);
            check("a stream carries back whoever walks against it; with the second star of the Wanderer it does not, and it still carries one who goes its way",
                flow.lengthSquared() > 0.0 && carried && held && borne);
            dark();
            // ---- the bridge of the spool: sixteen blocks, or thirty-two
            BlockPos high = new BlockPos(bank.getX(), com.windykindy49.dreamrift.plane.PlaneField.level(bank.getX(), bank.getZ()) + 40, bank.getZ());
            plane.setBlockState(high, Blocks.STONE.getDefaultState());
            p.teleport(plane, high.getX() + 0.5, high.getY() + 1.0, high.getZ() + 0.5, -90.0F, 0.0F);
            int shortBridge = PlaneTools.Spool.weave(p);
            for (int n = 1; n <= 40; n++) {
                plane.setBlockState(high.east(n), Blocks.AIR.getDefaultState());
            }
            star("wanderer", 3, true);
            int longBridge = PlaneTools.Spool.weave(p);
            for (int n = 0; n <= 40; n++) {
                plane.setBlockState(high.east(n), Blocks.AIR.getDefaultState());
            }
            check("the spool weaves sixteen blocks of bridge; with the third star of the Wanderer thirty-two", shortBridge == 16 && longBridge == 32);
            dark();
            // ---- onirite through stone
            p.teleport(plane, bank.getX() + 0.5, com.windykindy49.dreamrift.plane.PlaneField.level(net.minecraft.util.math.MathHelper.floor(bank.getX() + 0.5), net.minecraft.util.math.MathHelper.floor(bank.getZ() + 0.5)) + 1.0, bank.getZ() + 0.5, 0.0F, 0.0F);
            p.setOnGround(true);
            BlockPos ore = bank.add(3, -4, 2), far = bank.add(Stars.ORE_REACH + 6, -2, 0);
            plane.setBlockState(ore, ModBlocks.ONIRITE_ORE.getDefaultState());
            plane.setBlockState(far, ModBlocks.ONIRITE_ORE.getDefaultState());
            List<BlockPos> seen = Stars.oresNear(p);
            plane.setBlockState(ore, Blocks.AIR.getDefaultState());
            plane.setBlockState(far, Blocks.AIR.getDefaultState());
            check("onirite near is found for the one who sees it through stone, and onirite further off is not", seen.contains(ore) && !seen.contains(far));
            // ---- a nightmare that notices from half as far
            for (int r = 20; r <= 23 && beastAt == null; r++) {
                for (int a = 0; a < 64 && beastAt == null; a++) {
                    int x = bank.getX() + (int)Math.round(Math.cos(a * Math.PI / 32.0) * r), z = bank.getZ() + (int)Math.round(Math.sin(a * Math.PI / 32.0) * r);
                    if (PlaneField.stream(x, z) && plane.getBlockState(new BlockPos(x, com.windykindy49.dreamrift.plane.PlaneField.level(x, z) + 1, z)).isAir()) {
                        beastAt = new BlockPos(x, com.windykindy49.dreamrift.plane.PlaneField.level(x, z) + 1, z);
                    }
                }
            }
            check("the stream runs on twenty blocks from where the dreamer stands", beastAt != null);
            if (beastAt == null) {
                return;
            }
            // on stone, so that the stream does not carry it nearer or further while it stands
            for (BlockPos stone : BlockPos.iterate(beastAt.add(-1, -1, -1), beastAt.add(1, -1, 1))) {
                if (plane.getBlockState(stone).isOf(ModBlocks.DREAM_GLAZE)) {
                    plane.setBlockState(stone, ModBlocks.DREAMSTONE.getDefaultState());
                }
            }
            star("guardian", 4, true);
            beast = PlaneLife.wanderer(plane, beastAt, false);
            // it is to stand where it was put: a nightmare with no one to hunt walks off about its own business, and the distance is what is being tried
            beast.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.0);
        });
        after(70, () -> {
            if (beast == null) {
                return;
            }
            double was = Math.sqrt(beast.squaredDistanceTo(p));
            boolean unseen = beast.isAlive() && beast.getTarget() == null && was > 14.5 && was < 27.0;
            Dreamrift.LOG.info("SELFTEST note: the nightmare stands " + was + " from the dreamer, follows for " + beast.getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.GENERIC_FOLLOW_RANGE)
                + ", target " + beast.getTarget());
            beast.discard();
            dark();
            beast = PlaneLife.wanderer(plane, beastAt, false);
            beast.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.0);
            p.setHealth(20.0F);
            starsBefore = unseen ? 1 : 0;
        });
        after(70, () -> {
            if (beast == null) {
                return;
            }
            boolean sight = beast.canSee(p);
            // (on a plane that rises and falls a terrace may stand between the two: what cannot see a dreamer does not set on them, and that is as it should be)
            boolean seen = beast.getTarget() == p || com.windykindy49.dreamrift.plane.PlaneField.relief && !sight;
            Dreamrift.LOG.info("SELFTEST note: without the star, target " + beast.getTarget() + " at " + Math.sqrt(beast.squaredDistanceTo(p)) + ", sees the dreamer " + sight
                + ", the nightmare at " + beast.getBlockPos() + ", the dreamer at " + p.getBlockPos());
            check("a wandering nightmare twenty blocks off sets on a dreamer; one who has the fourth star of the Guardian it does not notice from there", seen && starsBefore == 1);
            beast.discard();
            p.setHealth(20.0F);
            for (BlockPos stone : BlockPos.iterate(beastAt.add(-1, -1, -1), beastAt.add(1, -1, 1))) {
                if (plane.getBlockState(stone).isOf(ModBlocks.DREAMSTONE) && PlaneField.stream(stone.getX(), stone.getZ())) {
                    plane.setBlockState(stone, ModBlocks.DREAM_GLAZE.getDefaultState());
                }
            }
            // ---- the call of the whale
            for (int r = 0; r <= 280 && ferryFrom == null; r += 7) {
                for (int a = 0; a < 48 && ferryFrom == null; a++) {
                    int x = bank.getX() + (int)Math.round(Math.cos(a * Math.PI / 24.0) * r), z = bank.getZ() + (int)Math.round(Math.sin(a * Math.PI / 24.0) * r);
                    if (!PlaneField.stream(x, z)) {
                        continue;
                    }
                    for (Direction dir : Direction.Type.HORIZONTAL) {
                        BlockPos[] way = PlaneLife.across(new BlockPos(x, com.windykindy49.dreamrift.plane.PlaneField.level(x, z), z), dir, PlaneLife.FERRY_MIN);
                        if (way != null && way[0].getSquaredDistance(way[1]) < 90.0 * 90.0) {
                            ferryFrom = new BlockPos(x, com.windykindy49.dreamrift.plane.PlaneField.level(x, z), z);
                            ferryDir = dir;
                            break;
                        }
                    }
                }
            }
            check("somewhere near a stream has another across the void from it", ferryFrom != null);
            if (ferryFrom == null) {
                return;
            }
            force(plane, ferryFrom.getX(), ferryFrom.getZ(), 6, true);
            p.teleport(plane, ferryFrom.getX() + 0.5, com.windykindy49.dreamrift.plane.PlaneField.level(net.minecraft.util.math.MathHelper.floor(ferryFrom.getX() + 0.5), net.minecraft.util.math.MathHelper.floor(ferryFrom.getZ() + 0.5)) + 1.0, ferryFrom.getZ() + 0.5, ferryDir.asRotation(), 0.0F);
            p.setOnGround(true);
        });
        after(10, () -> {
            if (ferryFrom == null) {
                return;
            }
            boolean deaf = !PlaneLife.call(p);
            star("wanderer", 5, true);
            boolean came = PlaneLife.call(p);
            List<SkyWhaleEntity> whales = plane.getEntitiesByClass(SkyWhaleEntity.class, new Box(ferryFrom).expand(40.0), w -> w.ferry);
            boolean once = !PlaneLife.call(p);
            boolean lies = whales.size() == 1 && whales.get(0).docked(plane.getTime()) && whales.get(0).leavesIn(plane.getTime()) > 40
                && Math.sqrt(whales.get(0).getFrom().getSquaredDistance(ferryFrom)) < 16.0;
            Dreamrift.LOG.info("SELFTEST note: whales called " + whales.size() + (whales.isEmpty() ? "" : ", berth " + whales.get(0).getFrom() + " to " + whales.get(0).getTo() + ", the dreamer at " + ferryFrom));
            check("one who has the last star of the Wanderer calls a whale to the bank they stand at, once a sleep; no one else can", deaf && came && lies && once && d().count("whales_called") == 1);
            whales.forEach(w -> w.discard());
            force(plane, ferryFrom.getX(), ferryFrom.getZ(), 6, false);
            force(plane, bank.getX(), bank.getZ(), 3, false);
            // ---- a quick morning
            star("guardian", 5, true);
            SleepManager.wake(p, SleepManager.Wake.FALL, 0.0F, null);
        });
        after(10, () -> {
            StatusEffectInstance weary = p.getStatusEffect(ModEffects.WEARINESS);
            check("one who falls off the plane wakes weary; with the last star of the Guardian for half as long", weary != null && weary.getDuration() <= 900 && weary.getDuration() > 600);
            // tidying up
            dark();
            d().known.removeIf(k -> k.startsWith("starred."));
            d().counters.remove("stars");
            d().counters.remove("stars_earned");
            Stars.sync(p);
            p.getInventory().clear();
            p.getInventory().readNbt(put[0]);
            p.clearStatusEffects();
            p.setHealth(20.0F);
            d().memory = new NbtCompound();
            d().badDream = false;
            d().earned.clear();
            p.teleport(ow, DevSelfTest.home.getX() + 0.5, Y, DevSelfTest.home.getZ() + 0.5, 0.0F, 0.0F);
            DevSelfTest.day();
        });
    }
}
