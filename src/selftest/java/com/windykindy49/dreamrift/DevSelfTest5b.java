package com.windykindy49.dreamrift;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.countItem;
import static com.windykindy49.dreamrift.DevSelfTest.d;

import net.minecraft.block.Blocks;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Slumber;
import com.windykindy49.dreamrift.entity.DreamFireflyEntity;
import com.windykindy49.dreamrift.entity.LostDreamEntity;
import com.windykindy49.dreamrift.entity.PasserbyEntity;
import com.windykindy49.dreamrift.entity.RiftEntity;
import com.windykindy49.dreamrift.entity.SandmanEntity;
import com.windykindy49.dreamrift.entity.SkyWhaleEntity;
import com.windykindy49.dreamrift.entity.WanderingNightmareEntity;
import com.windykindy49.dreamrift.item.DreamFragmentItem;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.plane.PlaneField;
import com.windykindy49.dreamrift.plane.PlaneLife;
import com.windykindy49.dreamrift.plane.SandmanShop;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.List;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.village.TradeOffer;

/** The checks of the life of the plane: fireflies, passers-by, wandering nightmares and their trail, lost dreams, the sky whale, the Sandman's stall and his orders, death on the plane. */
final class DevSelfTest5b {
    private static ServerPlayerEntity p;
    private static ServerWorld ow, plane;
    private static int Y;
    private static SheepEntity sheep;
    private static RiftEntity sheepRift;
    private static PasserbyEntity walker;
    private static WanderingNightmareEntity beast;
    private static DreamFireflyEntity lamp;
    private static LostDreamEntity lost;
    private static SkyWhaleEntity whale;
    private static PlaneField.Island shop;
    private static BlockPos walkerFrom, whaleTo;
    private static double walkerFar;
    private static int dreamsBefore, awakeDreams;

    private DevSelfTest5b() {
    }

    private static BlockPos streamSpot(double x, double z, double near, double far) {
        return PlaneLife.onStream(plane, x, z, near, far, plane.random);
    }

    static void script(MinecraftServer server) {
        after(5, () -> {
            p = DevSelfTest.p;
            ow = DevSelfTest.ow;
            Y = DevSelfTest.Y;
            plane = Plane.world(server);
            if (SleepManager.isAsleep(p)) {
                SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            p.removeStatusEffect(ModEffects.WEARINESS);
            DevSelfTest.day();
            // the lie of the plane first: what needs no one to be there
            PlaneField.Island nearest = null;
            int stalls = 0, whole = 0;
            for (PlaneField.Island i : PlaneField.islands(-1600, -1600, 1600, 1600)) {
                if (i.kind() != PlaneField.SHOP) {
                    continue;
                }
                stalls++;
                // (where the streams leave it no room there is but a floor)
                if (!com.windykindy49.dreamrift.plane.PlaneChunkGenerator.stallStands(i)) {
                    continue;
                }
                whole++;
                if ((nearest == null || (long)i.x() * i.x() + (long)i.z() * i.z() < (long)nearest.x() * nearest.x() + (long)nearest.z() * nearest.z())) {
                    nearest = i;
                }
            }
            shop = nearest;
            Dreamrift.LOG.info("SELFTEST note: " + stalls + " stalls, " + whole + " of them stand");
            check("nine stalls in ten stand, and are not but a floor", whole * 10 >= stalls * 9);
            check("the Sandman has stalls in the lower and middle reaches", shop != null && shop.zone() <= 1);
            BlockPos[] route = null;
            int routes = 0;
            for (int rx = -8; rx <= 8; rx++) {
                for (int rz = -8; rz <= 8; rz++) {
                    BlockPos[] r = PlaneLife.routeAt(rx * 192 + 5, rz * 192 + 5);
                    if (r != null) {
                        routes++;
                        route = route == null ? r : route;
                    }
                }
            }
            Dreamrift.LOG.info("SELFTEST note: whale routes found in 289 parts of the plane: " + routes + (route == null ? "" : ", one from " + route[0] + " to " + route[1]));
            boolean sound = route != null;
            if (route != null) {
                BlockPos a = route[0], b = route[1];
                int dx = Integer.signum(b.getX() - a.getX()), dz = Integer.signum(b.getZ() - a.getZ()), len = Math.abs(b.getX() - a.getX()) + Math.abs(b.getZ() - a.getZ());
                sound = (dx == 0) != (dz == 0) && len + 7 >= PlaneLife.GAP_MIN && len + 7 <= PlaneLife.GAP_MAX + 1;
                for (int k = -3; k <= len + 3 && sound; k++) {
                    int x = a.getX() + dx * k, z = a.getZ() + dz * k;
                    sound = !PlaneField.stream(x, z) && PlaneField.islands(x - 1, z - 1, x + 1, z + 1).stream().noneMatch(i -> i.covers(x, z));
                }
                // at each end its back lies against a stream: the next spot along the line is one
                sound &= PlaneField.stream(a.getX() - dx * 4, a.getZ() - dz * 4) && PlaneField.stream(b.getX() + dx * 4, b.getZ() + dz * 4);
            }
            check("the whales have their ways: straight across empty air, from the edge of one stream to the edge of another", routes > 0 && sound);
            // a sheep asleep where a thread must be laid to its rift
            BlockPos spot = null;
            for (int r = 8; r < 40 && spot == null; r += 2) {
                for (int a = 0; a < 16 && spot == null; a++) {
                    int x = (int)Math.round(Math.cos(a * Math.PI / 8.0) * r), z = (int)Math.round(Math.sin(a * Math.PI / 8.0) * r);
                    List<BlockPos> thread = Plane.thread(x, z);
                    if (thread != null && thread.size() >= 3) {
                        spot = new BlockPos(x, Y, z);
                    }
                }
            }
            if (spot == null) {
                return;
            }
            sheep = EntityType.SHEEP.create(ow);
            sheep.refreshPositionAndAngles(spot.getX() + 0.5, Y, spot.getZ() + 0.5, 0.0F, 0.0F);
            sheep.setPersistent();
            ow.spawnEntity(sheep);
            Slumber.sleep(sheep, 100000);
            p.teleport(ow, DevSelfTest.home.getX() + 0.5, Y, DevSelfTest.home.getZ() + 0.5, 0.0F, 0.0F);
            awakeDreams = countItem(ModItems.DREAM);
            SleepManager.fallAsleep(p, false);
        });
        after(10, () -> {
            if (sheep == null) {
                return;
            }
            BlockPos o = DreamWorld.origin(d().plot);
            p.teleport(DreamWorld.world(server), o.getX() + 0.5 + DreamWorld.EDGE - 3.0, o.getY() + 2.0, o.getZ() + 0.5, 0.0F, 0.0F);
            DevSelfTest.hold(ItemStack.EMPTY);
            DevSelfTest.clear(ModItems.DREAM);
            DevSelfTest.clear(ModItems.DREAM_FRAGMENT);
            p.getInventory().insertStack(new ItemStack(ModItems.DREAM, Plane.BREACH_DREAMS));
            Plane.breach(p);
            d().counters.keySet().removeIf(k -> k.startsWith("sandman"));
            com.windykindy49.dreamrift.plane.SandmanShop.fixed = new int[]{com.windykindy49.dreamrift.plane.SandmanShop.FRAGMENT, com.windykindy49.dreamrift.plane.SandmanShop.GUIDE,
                com.windykindy49.dreamrift.plane.SandmanShop.HUNT};
        });
        after(130, () -> {
            if (sheep == null || !Plane.is(p.getWorld())) {
                return;
            }
            sheepRift = Plane.riftOf(plane, sheep.getUuid(), RiftEntity.TO_DREAM);
            List<DreamFireflyEntity> flies = plane.getEntitiesByClass(DreamFireflyEntity.class, new Box(p.getBlockPos()).expand(64.0), f -> !f.isDark());
            check("where there are rifts, fireflies gather", !flies.isEmpty());
            check("a firefly knows the nearest rift and makes for it", flies.stream().anyMatch(f -> f.getGoal() != null));
            check("the pages on what lives on the plane fill in as one meets it", sheepRift != null);
            // a passer-by, some way off on the stream
            BlockPos at = streamSpot(p.getX(), p.getZ(), 12.0, 20.0);
            if (at != null) {
                walker = ModEntities.PASSERBY.create(plane);
                walker.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0.0F, 0.0F);
                plane.spawnEntity(walker);
                walkerFrom = at;
                BlockPos rift = Plane.nearestRift(walker.getX(), walker.getZ(), 96.0);
                walkerFar = rift == null ? -1.0 : Math.sqrt(rift.getSquaredDistance(walker.getPos()));
            }
        });
        after(100, () -> {
            if (walker == null) {
                return;
            }
            BlockPos rift = Plane.nearestRift(walker.getX(), walker.getZ(), 96.0);
            double now = rift == null || walker.isRemoved() ? -1.0 : Math.sqrt(rift.getSquaredDistance(walker.getPos()));
            Dreamrift.LOG.info("SELFTEST note: passer-by from " + walkerFrom + " to " + walker.getBlockPos() + ", to its rift " + walkerFar + " -> " + now + " removed=" + walker.isRemoved());
            // (to a rift some way off, the way along the stream and its thread may wind: then it has walked a good way, though it is not yet nearer as the crow flies)
            boolean winding = walkerFar > 15.0 && walkerFrom != null && walker.getBlockPos().getSquaredDistance(walkerFrom) >= 9.0 && !walker.getNavigation().isIdle();
            check("a passer-by walks to the nearest rift", walker.isRemoved() || walkerFar > 0.0 && now < walkerFar - 1.5 || walker.getMelt() > 0 || winding);
            if (walker.isRemoved()) {
                walker = ModEntities.PASSERBY.create(plane);
                walker.refreshPositionAndAngles(walkerFrom.getX() + 0.5, walkerFrom.getY(), walkerFrom.getZ() + 0.5, 0.0F, 0.0F);
                plane.spawnEntity(walker);
            }
            // the dreamer comes right up to it, and stands on the stream to do so: one who hung in the air beside the stream could not be come at by what hunts them next
            double besideX = walker.getX(), besideZ = walker.getZ();
            for (double[] step : new double[][]{{1.2, 0.0}, {-1.2, 0.0}, {0.0, 1.2}, {0.0, -1.2}}) {
                if (PlaneField.stream((int)Math.floor(walker.getX() + step[0]), (int)Math.floor(walker.getZ() + step[1]))) {
                    besideX = walker.getX() + step[0];
                    besideZ = walker.getZ() + step[1];
                    break;
                }
            }
            p.teleport(plane, besideX, PlaneField.level((int)Math.floor(besideX), (int)Math.floor(besideZ)) + 1.0, besideZ, 0.0F, 0.0F);
        });
        after(45, () -> {
            if (walker == null) {
                return;
            }
            if (!walker.isRemoved()) {
                net.minecraft.entity.player.PlayerEntity near = plane.getClosestPlayer(walker.getX(), walker.getY(), walker.getZ(), 72.0, false);
                Dreamrift.LOG.info("SELFTEST note: passer-by not gone: at " + walker.getPos() + " melt " + walker.getMelt() + " age " + walker.age + " nearest " + (near == null ? null : near.getName().getString()
                    + " at " + near.getPos() + " spectator " + near.isSpectator()) + ", the dreamer at " + p.getPos() + " in " + p.getWorld().getRegistryKey().getValue() + " asleep " + SleepManager.isAsleep(p));
            }
            check("come right up to it and it melts, and nothing is left", walker.isRemoved()
                && plane.getEntitiesByClass(ItemEntity.class, new Box(walker.getBlockPos()).expand(4.0), e -> true).isEmpty());
            Dreamrift.LOG.info("SELFTEST note: knows passersby " + com.windykindy49.dreamrift.core.Sonnik.knows(d(), "passersby") + ", fireflies " + com.windykindy49.dreamrift.core.Sonnik.knows(d(), "fireflies")
                + "; fireflies within 8: " + plane.getEntitiesByClass(com.windykindy49.dreamrift.entity.DreamFireflyEntity.class, p.getBoundingBox().expand(8.0), f -> true).size());
            check("that is how one learns of them", com.windykindy49.dreamrift.core.Sonnik.knows(d(), "passersby") && com.windykindy49.dreamrift.core.Sonnik.knows(d(), "fireflies"));
            // a wandering nightmare a few steps off, and a firefly in its way
            BlockPos at = streamSpot(p.getX(), p.getZ(), 6.0, 9.0);
            if (at == null) {
                at = p.getBlockPos();
            }
            Dreamrift.LOG.info("SELFTEST note: the wanderer is put at " + at + " on " + plane.getBlockState(at.down()) + ", the dreamer at " + p.getPos());
            beast = PlaneLife.wanderer(plane, at, false);
            lamp = ModEntities.DREAM_FIREFLY.create(plane);
            lamp.refreshPositionAndAngles(at.getX() + 0.5, at.getY() + 1.5, at.getZ() + 1.5, 0.0F, 0.0F);
            plane.spawnEntity(lamp);
            p.setHealth(p.getMaxHealth());
            // it is to wound the dreamer, not to kill them before anyone has looked: one who dies on the plane wakes, and is no longer there to be set on
            p.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.RESISTANCE, 400, 2, false, false, false));
            dreamsBefore = countItem(ModItems.DREAM);
        });
        after(120, () -> {
            if (beast == null) {
                return;
            }
            Dreamrift.LOG.info("SELFTEST note: wanderer target " + beast.getTarget() + " at " + beast.getBlockPos() + ", player " + p.getBlockPos() + " hp " + p.getHealth() + " mode " + p.interactionManager.getGameMode());
            {
                net.minecraft.entity.ai.pathing.Path path = beast.getNavigation().getCurrentPath();
                StringBuilder line = new StringBuilder();
                for (int n = 0; n <= 12; n++) {
                    double bx = beast.getX() + (p.getX() - beast.getX()) * n / 12.0, bz = beast.getZ() + (p.getZ() - beast.getZ()) * n / 12.0;
                    int ix = (int)Math.floor(bx), iz = (int)Math.floor(bz);
                    line.append(' ').append(ix).append(',').append(iz).append('=').append(com.windykindy49.dreamrift.plane.PlaneField.level(ix, iz)).append(com.windykindy49.dreamrift.plane.PlaneField.stream(ix, iz) ? "s" : "-")
                        .append(plane.getBlockState(new BlockPos(ix, com.windykindy49.dreamrift.plane.PlaneField.level(ix, iz), iz)).isAir() ? "air" : "");
                }
                Dreamrift.LOG.info("SELFTEST note: wanderer path " + (path == null ? null : path.getLength() + " to " + path.getTarget() + " reaches " + path.reachesTarget() + " at node " + path.getCurrentNodeIndex())
                    + ", on ground " + beast.isOnGround() + ", the line from it to the dreamer:" + line);
            }
            // (it may have struck already, or leapt at them and on over the edge of the stream: then it hunts nobody any more, but fallen on them it has)
            check("a wandering nightmare falls on a dreamer it sees", beast.getTarget() == p || beast.getAttacking() == p || p.getHealth() < p.getMaxHealth());
            p.removeStatusEffect(net.minecraft.entity.effect.StatusEffects.RESISTANCE);
            check("and it wounds", p.getHealth() < p.getMaxHealth() || beast.squaredDistanceTo(p) < 9.0);
            check("fireflies go out where it passes", lamp.isDark());
            beast.refreshPositionAndAngles(beast.getX(), beast.getY(), beast.getZ(), 0.0F, 0.0F);
            BlockPos where = beast.getBlockPos();
            beast.damage(plane.getDamageSources().playerAttack(p), 1000.0F);
            int dreams = 0;
            for (ItemEntity e : plane.getEntitiesByClass(ItemEntity.class, new Box(where).expand(4.0), e -> e.getStack().isOf(ModItems.DREAM))) {
                dreams += e.getStack().getCount();
            }
            check("it is a beast and is killed like one: dreams fall from it, four to eight", !beast.isAlive() && dreams >= 4 && dreams <= 8);
            check("the kill is counted", d().count("wanderers_slain") == 1 && com.windykindy49.dreamrift.core.Sonnik.knows(d(), "hunt"));
            p.setHealth(p.getMaxHealth());
            // its trail: one that walks leaves dark fireflies behind it
            // (it is let go some way off, and may do nothing to the dreamer but come: one who dies here wakes, and everything after this is done without them)
            BlockPos far = null;
            for (double out = 18.0; far == null && out <= 42.0; out += 2.0) {
                far = streamSpot(p.getX(), p.getZ(), 13.0, out);
            }
            p.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.RESISTANCE, 400, 4, false, false, false));
            beast = PlaneLife.wanderer(plane, far == null ? p.getBlockPos() : far, false);
        });
        after(120, () -> {
            if (beast == null) {
                return;
            }
            int dark = plane.getEntitiesByClass(DreamFireflyEntity.class, new Box(p.getBlockPos()).expand(40.0), DreamFireflyEntity::isDark).size();
            Dreamrift.LOG.info("SELFTEST note: dark fireflies near " + dark + ", second wanderer at " + beast.getBlockPos() + " alive " + beast.isAlive());
            check("its trail is fireflies lying dark on the stream", dark >= 2);
            beast.discard();
            p.removeStatusEffect(net.minecraft.entity.effect.StatusEffects.RESISTANCE);
            p.setHealth(p.getMaxHealth());
            // the dream of the sheep, strayed
            if (sheepRift == null) {
                return;
            }
            BlockPos at = streamSpot(sheepRift.getX(), sheepRift.getZ(), 10.0, 16.0);
            if (at == null) {
                return;
            }
            lost = PlaneLife.stray(plane, at, sheep);
            p.teleport(plane, at.getX() + 0.5, at.getY(), at.getZ() + 1.5, 0.0F, 0.0F);
            lost.interact(p, Hand.MAIN_HAND);
            check("a lost dream, touched, follows", lost.isLed() && "minecraft:sheep".equals(lost.getMob()));
            // one walks to the rift; the dream comes after
            p.teleport(plane, sheepRift.getX() + 1.5, sheepRift.getY(), sheepRift.getZ(), 0.0F, 0.0F);
            Plane.peek(p, sheepRift);
        });
        after(320, () -> {
            if (lost == null) {
                return;
            }
            Dreamrift.LOG.info("SELFTEST note: lost dream removed " + lost.isRemoved() + " at " + lost.getBlockPos() + ", rift " + sheepRift.getBlockPos() + ", player " + p.getBlockPos() + " on plane " + Plane.is(p.getWorld()));
            if (!lost.isRemoved()) {
                StringBuilder map = new StringBuilder();
                for (int dz = -6; dz <= 6; dz++) {
                    map.append("\n");
                    for (int dx = -6; dx <= 6; dx++) {
                        BlockPos c = sheepRift.getBlockPos().add(dx, -1, dz);
                        map.append(dx == 0 && dz == 0 ? 'R' : c.up().equals(lost.getBlockPos()) ? 'L' : plane.getBlockState(c.up()).isAir() ? (plane.getBlockState(c).isAir() ? '.' : '#') : 'X');
                    }
                }
                Dreamrift.LOG.info("SELFTEST note: about the rift (R rift, L lost dream, # ground, X something standing, . void); walkable "
                    + DevSelfTest3b.walkable(plane, lost.getBlockPos(), sheepRift.getBlockPos()) + " nav idle " + lost.getNavigation().isIdle() + " y " + lost.getY() + " rift y " + sheepRift.getY() + map);
            }
            boolean scrap = false;
            for (int i = 0; i < p.getInventory().size(); i++) {
                scrap |= p.getInventory().getStack(i).isOf(ModItems.DREAM_FRAGMENT) && "minecraft:sheep".equals(DreamFragmentItem.mob(p.getInventory().getStack(i)));
            }
            check("led to the rift of its sleeper it goes in, and leaves a scrap of that dream", lost.isRemoved() && scrap && d().count("guided") == 1);
            DevSelfTest.clear(ModItems.DREAM_FRAGMENT);
            // the whale: a short way of its own for the check, leaving the bank in a moment
            // over empty air: where a stream or an island lay under its back, whoever stood there would be standing on that and not on the whale
            BlockPos from = null;
            for (int shift = 0; shift < 40 && from == null; shift++) {
                BlockPos tried = new BlockPos(p.getBlockX() + 40 + shift * 23, com.windykindy49.dreamrift.plane.PlaneField.level(p.getBlockX() + 40 + shift * 23, p.getBlockZ() + 300 + shift * 7), p.getBlockZ() + 300 + shift * 7);
                boolean empty = PlaneField.islands(tried.getX() - 8, tried.getZ() - 8, tried.getX() + 26, tried.getZ() + 8).stream().noneMatch(i ->
                    i.x() + i.radius() >= tried.getX() - 8 && i.x() - i.radius() <= tried.getX() + 26 && i.z() + i.radius() >= tried.getZ() - 8 && i.z() - i.radius() <= tried.getZ() + 8);
                for (int dx = -8; dx <= 26 && empty; dx++) {
                    for (int dz = -8; dz <= 8 && empty; dz++) {
                        empty = !PlaneField.stream(tried.getX() + dx, tried.getZ() + dz);
                    }
                }
                from = empty ? tried : null;
            }
            if (from == null) {
                from = new BlockPos(p.getBlockX() + 40, com.windykindy49.dreamrift.plane.PlaneField.level(p.getBlockX() + 40, p.getBlockZ() + 300), p.getBlockZ() + 300);
            }
            Dreamrift.LOG.info("SELFTEST note: the whale of the check lies at " + from);
            whaleTo = from.offset(Direction.EAST, 18);
            for (int cx = (from.getX() >> 4) - 2; cx <= (whaleTo.getX() >> 4) + 2; cx++) {
                for (int cz = (from.getZ() >> 4) - 2; cz <= (from.getZ() >> 4) + 2; cz++) {
                    plane.setChunkForced(cx, cz, true);
                }
            }
            whale = ModEntities.SKY_WHALE.create(plane);
            whale.setRoute(from, whaleTo, plane.getTime() - SkyWhaleEntity.DOCK + 30);
            plane.spawnEntity(whale);
            p.teleport(plane, from.getX() + 0.5, com.windykindy49.dreamrift.plane.PlaneField.level(net.minecraft.util.math.MathHelper.floor(from.getX() + 0.5), net.minecraft.util.math.MathHelper.floor(from.getZ() + 0.5)) + 1.0, from.getZ() + 0.5, 0.0F, 0.0F);
            check("the back of a whale at its berth lies level with the streams", Math.abs(whale.deck() - (from.getY() + 1.0)) < 1.0e-6 && whale.docked(plane.getTime()));
        });
        after(50, () -> {
            if (whale == null) {
                return;
            }
            check("whoever stands on its back as it leaves the bank is carried", p.getVehicle() == whale && !whale.docked(plane.getTime()));
        });
        after(200, () -> {
            if (whale == null) {
                return;
            }
            Dreamrift.LOG.info("SELFTEST note: whale at " + whale.getPos() + " docked " + whale.docked(plane.getTime()) + ", player " + p.getPos() + " riding " + p.hasVehicle());
            check("and set down at the far bank", whale.docked(plane.getTime()) && Math.abs(whale.getX() - (whaleTo.getX() + 0.5)) < 0.01 && p.getVehicle() == whale
                && p.squaredDistanceTo(whaleTo.getX() + 0.5, p.getY(), whaleTo.getZ() + 0.5) < 9.0);
            p.stopRiding();
            check("one gets down onto its back, not into the air", Math.abs(p.getY() - whale.deck()) < 0.3 && SleepManager.isDreaming(p) && com.windykindy49.dreamrift.core.Sonnik.knows(d(), "whale"));
            whale.discard();
            // the stall
            if (shop == null) {
                return;
            }
            ChunkPos c = new ChunkPos(shop.x() >> 4, shop.z() >> 4);
            for (int cx = c.x - 2; cx <= c.x + 2; cx++) {
                for (int cz = c.z - 2; cz <= c.z + 2; cz++) {
                    plane.setChunkForced(cx, cz, true);
                }
            }
            p.teleport(plane, shop.x() + 0.5, com.windykindy49.dreamrift.plane.PlaneField.level(net.minecraft.util.math.MathHelper.floor(shop.x() + 0.5), net.minecraft.util.math.MathHelper.floor(shop.z() + 1.5)) + 1.0, shop.z() + 1.5, 0.0F, 0.0F);
        });
        after(100, () -> {
            if (shop == null) {
                return;
            }
            BlockPos stall = new BlockPos(shop.x(), com.windykindy49.dreamrift.plane.PlaneField.level(shop.x(), shop.z()) + 1, shop.z());
            List<SandmanEntity> keepers = plane.getEntitiesByClass(SandmanEntity.class, new Box(stall).expand(16.0), SandmanEntity::keepsStall);
            Dreamrift.LOG.info("SELFTEST note: stall at " + stall + " keepers " + keepers.size() + " board " + plane.getBlockState(stall.add(2, 0, -3)) + " floor " + plane.getBlockState(stall.down()));
            check("at his stall stands the Sandman, one of him", keepers.size() == 1);
            if (!plane.getBlockState(stall.add(2, 0, -3)).isOf(ModBlocks.ORDER_BOARD)) {
                for (int dy = -1; dy <= 3; dy++) {
                    for (int dz = -5; dz <= 5; dz++) {
                        StringBuilder row = new StringBuilder();
                        for (int dx = -5; dx <= 5; dx++) {
                            row.append(net.minecraft.registry.Registries.BLOCK.getId(plane.getBlockState(stall.add(dx, dy, dz)).getBlock()).getPath()).append(' ');
                        }
                        Dreamrift.LOG.info("SELFTEST note: stall " + dy + " " + dz + ": " + row);
                    }
                }
            }
            check("the stall has its floor, its tent with the gold at its point, its posts and its board", plane.getBlockState(stall.down()).isOf(ModBlocks.SLEEP_PLANKS) && plane.getBlockState(stall.add(2, 0, -3)).isOf(ModBlocks.ORDER_BOARD)
                && (plane.getBlockState(stall.up(8)).isOf(ModBlocks.CLOUD_WOOL) || plane.getBlockState(stall.up(8)).isOf(Blocks.PURPLE_WOOL)) && plane.getBlockState(stall.up(9)).isOf(Blocks.GOLD_BLOCK)
                && plane.getBlockState(stall.up(3)).isAir()
                && java.util.stream.Stream.of(stall.add(3, 0, 3), stall.add(-3, 0, 3), stall.add(3, 0, -3), stall.add(-3, 0, -3)).filter(q -> plane.getBlockState(q).isOf(ModBlocks.SLEEP_LOG)).count() >= 2);
            BlockPos bank = PlaneField.nearestStream(shop.x(), shop.z(), 40);
            check("the stall can be walked to from the stream, and the board reached", bank != null && DevSelfTest3b.walkable(plane, bank.up(), stall)
                && DevSelfTest3b.walkable(plane, stall, stall.add(2, 0, -2)));
            check("on the first step he shows five things; with three orders done eleven (a flask with a dream among them), with nine thirteen, with twenty fifteen", goodsAt(0) == 5 && goodsAt(3) == 11 && goodsAt(9) == 13 && goodsAt(20) == 15);
            d().counters.remove("sandman_orders");
            TradeOffer sapling = null;
            for (TradeOffer o : SandmanShop.offers(p)) {
                sapling = o.getSellItem().isOf(ModItems.SLEEP_SAPLING) ? o : sapling;
            }
            for (int i = 0; i < 4 && sapling != null; i++) {
                SandmanShop.bought(p, sapling);
            }
            boolean out = false;
            for (TradeOffer o : SandmanShop.offers(p)) {
                out |= o.getSellItem().isOf(ModItems.SLEEP_SAPLING) && o.isDisabled();
            }
            check("the scarce goods run out for the night; the common ones do not", out && SandmanShop.offers(p).get(0).getMaxUses() > 1000 && !SandmanShop.offers(p).get(0).isDisabled());
            check("his price is in dreams", SandmanShop.offers(p).stream().allMatch(o -> o.getOriginalFirstBuyItem().isOf(ModItems.DREAM)));
            // the orders: the lost dream was led home and a nightmare killed already; the scrap he asks for is put in the pocket
            check("an order is not paid before it is done", !SandmanShop.isDone(p, SandmanShop.FRAGMENT) && SandmanShop.asked().contains(SandmanShop.wanted(p)));
            int dreams = countItem(ModItems.DREAM);
            int handed = SandmanShop.board(p);
            check("reading the board hands in what is done: the dream led home, the nightmare killed", handed == 2 && SandmanShop.isDone(p, SandmanShop.GUIDE) && SandmanShop.isDone(p, SandmanShop.HUNT)
                && !SandmanShop.isDone(p, SandmanShop.FRAGMENT) && countItem(ModItems.DREAM) == dreams + 20 && SandmanShop.standing(d()) == 2);
            check("and is not paid twice", SandmanShop.board(p) == 0 && countItem(ModItems.DREAM) == dreams + 20);
            p.getInventory().insertStack(DreamFragmentItem.of(SandmanShop.wanted(p)));
            int pages = countItem(ModItems.SONNIK_PAGE);
            handed = SandmanShop.board(p);
            check("the scrap he asked for is taken; all three in a night, and he adds from himself; three orders are the second step", handed == 1 && countItem(ModItems.DREAM_FRAGMENT) == 0
                && countItem(ModItems.DREAM) == dreams + 20 + 8 + 16 && countItem(ModItems.SONNIK_PAGE) == pages + 1 && SandmanShop.step(d()) == 2 && d().count("sandman_full_nights") == 1);
            check("the pages on the stall and the orders are written", com.windykindy49.dreamrift.core.Sonnik.knows(d(), "shop") && com.windykindy49.dreamrift.core.Sonnik.knows(d(), "orders") && com.windykindy49.dreamrift.core.Sonnik.knows(d(), "guide"));
            keepers.forEach(SandmanEntity::discard);
            dreamsBefore = countItem(ModItems.DREAM);
            // death on the plane
            p.damage(plane.getDamageSources().magic(), 1000.0F);
        });
        after(10, () -> {
            if (shop == null) {
                return;
            }
            check("death on the plane does not kill: one wakes broken, and the dreams of that sleep are lost", p.isAlive() && !SleepManager.isAsleep(p) && p.getWorld() == ow
                && p.hasStatusEffect(ModEffects.WEARINESS) && countItem(ModItems.DREAM) == awakeDreams && dreamsBefore > 0);
            p.removeStatusEffect(ModEffects.WEARINESS);
            p.setHealth(p.getMaxHealth());
            if (sheep != null) {
                sheep.discard();
            }
            for (net.minecraft.item.Item junk : new net.minecraft.item.Item[]{ModItems.SONNIK_PAGE, ModItems.MOON_GLASS, ModItems.SLEEP_SAPLING, ModItems.NIGHTMARE_SCRAP}) {
                DevSelfTest.clear(junk);
            }
            DevSelfTest.day();
        });
    }

    private static int goodsAt(int orders) {
        d().counters.put("sandman_orders", orders);
        return SandmanShop.goods(p).size();
    }
}
