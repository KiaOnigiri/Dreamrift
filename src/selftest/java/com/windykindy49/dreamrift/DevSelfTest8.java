package com.windykindy49.dreamrift;

import static com.windykindy49.dreamrift.DevSelfTest.Y;
import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.d;
import static com.windykindy49.dreamrift.DevSelfTest.inPlot;
import static com.windykindy49.dreamrift.DevSelfTest.ow;

import com.windykindy49.dreamrift.core.DreamLife;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.PlayerDreams;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.core.Wonders;
import com.windykindy49.dreamrift.core.Wonders.Active;
import com.windykindy49.dreamrift.core.Wonders.Wonder;
import com.windykindy49.dreamrift.entity.DreamMoteEntity;
import com.windykindy49.dreamrift.entity.SwingEntity;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.CatEntity;
import net.minecraft.entity.passive.TropicalFishEntity;
import net.minecraft.item.Item;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** The wonders of a dream: which a dream has, that every one of them can be built and is taken away again, and what comes of each of those that something comes of. */
public final class DevSelfTest8 {
    private static ServerPlayerEntity p;
    private static ServerWorld dw;
    private static Active a;
    private static Vec3d was;
    private static int n;
    private static float wide;

    private DevSelfTest8() {
    }

    private static final BlockState BED = Blocks.PURPLE_BED.getDefaultState().with(BedBlock.FACING, Direction.NORTH);

    /** The dream is laid out anew with these wonders in it, and the dreamer stands in it. */
    private static List<Active> dream(long seed, List<Wonder> with) {
        Wonders.forced = with;
        DreamWorld.Built built = DreamWorld.build(p.getServer(), d(), seed, BED, p);
        p.teleport(dw, built.spawn().x, built.spawn().y, built.spawn().z, 0.0F, 0.0F);
        p.setVelocity(Vec3d.ZERO);
        p.fallDistance = 0.0F;
        p.clearStatusEffects();
        return Wonders.of(p.getUuid());
    }

    private static Active one(long seed, Wonder w) {
        for (long s = seed; s < seed + 12; s++) {
            List<Active> all = dream(s, List.of(w));
            if (!all.isEmpty()) {
                return all.get(0);
            }
        }
        return null;
    }

    private static int blocks() {
        BlockPos o = DreamWorld.origin(d().plot);
        int k = 0;
        for (BlockPos q : BlockPos.iterate(o.add(-60, -45, -60), o.add(60, 40, 60))) {
            k += dw.getBlockState(q).isAir() ? 0 : 1;
        }
        return k;
    }

    private static void stand(double x, double y, double z, float yaw, float pitch) {
        p.teleport(dw, x, y, z, yaw, pitch);
        p.setVelocity(Vec3d.ZERO);
    }

    private static void stand(BlockPos at) {
        stand(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0.0F, 0.0F);
    }

    private static int lying(Item item) {
        int k = 0;
        for (ItemEntity e : inPlot(ItemEntity.class)) {
            k += e.getStack().isOf(item) ? e.getStack().getCount() : 0;
        }
        return k;
    }

    private static int have(Item item) {
        return p.getInventory().count(item) + lying(item);
    }

    static void script(MinecraftServer server) {
        after(5, () -> {
            p = DevSelfTest.p;
            dw = DreamWorld.world(server);
            if (SleepManager.isAsleep(p)) {
                SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            p.clearStatusEffects();
            p.setHealth(20.0F);
            p.teleport(ow, 6.5, Y, 6.5, 0.0F, 0.0F);
            DevSelfTest.night();
            d().memory.remove("wonders");
            d().nightmare = "";
        });
        after(5, () -> {
            check("wonders: falls asleep for them", SleepManager.fallAsleep(p, false));
            check("wonders: a dream without a nightmare has some", d().nightmare.isEmpty() == !Wonders.of(p.getUuid()).isEmpty());
        });
        after(3, () -> {
            // which a dream has, over sixty dreams of one who has seen none
            d().nightmare = "";
            d().memory.remove("wonders");
            Dreamer dreamer = d();
            Set<Wonder> seen = new HashSet<>();
            boolean first = true, few = true, one = true, fresh = true;
            int great = 0;
            for (int k = 0; k < 60; k++) {
                List<Active> all = dream(9000L + k, null);
                int giants = 0, small = 0;
                for (Active x : all) {
                    giants += x.wonder.giant ? 1 : 0;
                    small += x.wonder.giant ? 0 : 1;
                    // one that has been met already does not come while there are others of its kind that have not
                    if (k > 0 && x.wonder.giant && seen.contains(x.wonder)) {
                        int met = 0, of = 0;
                        for (Wonder w : Wonder.values()) {
                            of += w.giant ? 1 : 0;
                            met += w.giant && seen.contains(w) ? 1 : 0;
                        }
                        fresh &= met == of;
                    }
                }
                for (Active x : new ArrayList<>(all)) {
                    seen.add(x.wonder);
                    Wonders.met(p, x);
                }
                first &= k > 0 || all.stream().anyMatch(x -> x.wonder == Wonder.WHALE);
                one &= giants <= 1;
                few &= small >= 1 && small <= Wonders.SMALL_MOST;
                great += giants;
            }
            Dreamrift.LOG.info("SELFTEST note: wonders of sixty dreams: " + seen.size() + " kinds, " + great + " great ones");
            check("wonders: the first dream has the whale", first);
            check("wonders: never two great ones, and one to three small ones", one && few);
            check("wonders: about two dreams of three have a great one", great > 25 && great < 55);
            check("wonders: those not met yet come first", fresh && seen.size() >= Wonder.values().length - 1);
            check("wonders: how many kinds one has met is counted", Wonders.count(dreamer) == seen.size());
            check("wonders: their chapter opens in the book", Sonnik.knows(dreamer, "wonders"));
            DevSelfTest.clear(ModItems.DREAM);
        });
        after(3, () -> {
            // every one of them can be built, stands within the dream, and nothing of it is left when the next dream is laid
            StringBuilder not = new StringBuilder(), far = new StringBuilder();
            for (Wonder w : Wonder.values()) {
                Active x = w == Wonder.PET_SPEAKS ? null : one(100L, w);
                if (x == null) {
                    if (w != Wonder.PET_SPEAKS) {
                        not.append(' ').append(w.id);
                    }
                    continue;
                }
                BlockPos o = DreamWorld.origin(d().plot);
                if (Math.hypot(x.at.getX() - o.getX(), x.at.getZ() - o.getZ()) > DreamWorld.EDGE - 1) {
                    far.append(' ').append(w.id);
                }
            }
            check("wonders: every one can be built" + not, not.length() == 0);
            check("wonders: every one stands within the edge" + far, far.length() == 0);
            Wonders.on = false;
            dream(4L, null);
            int plain = blocks();
            check("wonders: switched off, a dream has none", Wonders.of(p.getUuid()).isEmpty());
            Wonders.on = true;
            List<Wonder> built = List.of(Wonder.DOOR_PAIR, Wonder.STAIR_HOME, Wonder.SMALL_HOUSE, Wonder.GREAT_TABLE, Wonder.WATER_BALL, Wonder.LIGHT_COLUMN, Wonder.BED_FIELD, Wonder.PARLOUR);
            int full = 0;
            for (Wonder w : built) {
                dream(4L, List.of(w));
                full = Math.max(full, blocks());
            }
            Wonders.on = false;
            dream(4L, null);
            int after = blocks();
            Wonders.on = true;
            Dreamrift.LOG.info("SELFTEST note: blocks of a dream without wonders " + plain + ", at most " + full + ", without again " + after);
            check("wonders: nothing of them is left behind", full > plain + 200 && after == plain);
            // and everything that has been built so can be walked to
            StringBuilder cut = new StringBuilder();
            for (Wonder w : List.of(Wonder.STAIR_HOME, Wonder.SMALL_HOUSE, Wonder.GREAT_TABLE, Wonder.BED_FIELD, Wonder.PARLOUR, Wonder.SWING, Wonder.MUSIC_FAR, Wonder.SNOW_TREE, Wonder.DOOR_PAIR, Wonder.CROWD, Wonder.BACK_TURNED)) {
                for (long s = 20L; s < 24L; s++) {
                    List<Active> all = dream(s, List.of(w));
                    if (all.isEmpty()) {
                        continue;
                    }
                    Set<BlockPos> walk = PlayerDreams.reach(dw, List.of(p.getBlockPos()), DreamWorld.origin(d().plot));
                    BlockPos at = all.get(0).at;
                    boolean near = false;
                    for (BlockPos q : walk) {
                        near |= q.getSquaredDistance(at.getX(), q.getY(), at.getZ()) < 30.0;
                    }
                    if (!near) {
                        cut.append(' ').append(w.id).append('@').append(s);
                    }
                }
            }
            check("wonders: each can be walked to" + cut, cut.length() == 0);
        });
        // ---- the first meeting gives three dreams, the second none
        after(3, () -> {
            d().memory.remove("wonders");
            DevSelfTest.clear(ModItems.DREAM);
            a = one(5L, Wonder.SNOW_TREE);
            n = Wonders.count(d());
            Wonders.met(p, a);
            int one = DevSelfTest.countItem(ModItems.DREAM);
            Wonders.met(p, a);
            int again = DevSelfTest.countItem(ModItems.DREAM);
            a = one(6L, Wonder.SNOW_TREE);
            Wonders.met(p, a);
            check("wonders: the first meeting gives three dreams, and only the first", n == 0 && one == Wonders.FIRST_GIFT && again == one && DevSelfTest.countItem(ModItems.DREAM) == one && Wonders.count(d()) == 1);
        });
        // ---- two doors
        after(3, () -> {
            a = one(7L, Wonder.DOOR_PAIR);
            Direction f = Direction.fromHorizontal(a.data.getInt("fa"));
            BlockState s = dw.getBlockState(a.at);
            check("wonders: a door stands without a wall", s.getBlock() instanceof DoorBlock && dw.getBlockState(a.at.up()).getBlock() instanceof DoorBlock);
            stand(a.at);
            p.setYaw(f.asRotation());
            was = p.getPos();
        });
        after(3, () -> {
            check("wonders: shut, it leads nowhere", p.getPos().distanceTo(was) < 0.6);
            for (BlockPos q : new BlockPos[]{a.at, a.at.up()}) {
                dw.setBlockState(q, dw.getBlockState(q).with(DoorBlock.OPEN, true));
            }
        });
        after(3, () -> {
            BlockPos b = BlockPos.fromLong(a.data.getLong("b"));
            Direction g = Direction.fromHorizontal(a.data.getInt("fb"));
            Vec3d out = p.getPos().subtract(Vec3d.ofBottomCenter(b));
            check("wonders: open, it leads out of the other", out.length() < 1.6 && b.getSquaredDistance(a.at) > 60.0);
            check("wonders: one goes on the way one went", out.x * g.getOffsetX() + out.z * g.getOffsetZ() > 0.3 && Math.abs(net.minecraft.util.math.MathHelper.wrapDegrees(p.getYaw() - g.asRotation())) < 1.0F);
            check("wonders: the one gone through falls shut behind one", !dw.getBlockState(a.at).get(DoorBlock.OPEN) && dw.getBlockState(b).get(DoorBlock.OPEN));
        });
        // ---- the stair with the hole
        after(3, () -> {
            a = one(8L, Wonder.STAIR_HOME);
            check("wonders: there is a hole in the cloud", dw.getBlockState(a.at).isAir() && dw.getBlockState(a.at.north()).isOf(ModBlocks.CLOUD_WOOL) && dw.getBlockState(a.at.east()).isOf(ModBlocks.CLOUD_WOOL));
            stand(a.at.getX() + 0.5, a.at.getY() - 1.0, a.at.getZ() + 0.5, 0.0F, 0.0F);
        });
        after(4, () -> {
            BlockPos o = DreamWorld.origin(d().plot);
            check("wonders: through it one falls upon one's own bed", p.squaredDistanceTo(Vec3d.ofBottomCenter(o)) < 60.0 && p.hasStatusEffect(StatusEffects.SLOW_FALLING));
        });
        // ---- the air carries whoever does not look down
        after(30, () -> {
            a = one(9L, Wonder.AIR_WALK);
            if (a != null) {
                Vec3d from = Vec3d.ofBottomCenter(a.at), to = Vec3d.ofBottomCenter(BlockPos.fromLong(a.data.getLong("b"))), at = from.lerp(to, 0.4);
                float yaw = (float)Math.toDegrees(Math.atan2(-(to.x - from.x), to.z - from.z));
                stand(at.x, at.y, at.z, yaw, 0.0F);
                was = at;
            }
        });
        after(3, () -> check("wonders: the air is solid under one who looks ahead", a != null && dw.getBlockState(BlockPos.ofFloored(p.getX(), a.at.getY() - 0.5, p.getZ())).isOf(Blocks.BARRIER)));
        after(2, () -> {
            stand(was.x, was.y, was.z, p.getYaw(), 70.0F);
            n = 0;
        });
        after(3, () -> {
            check("wonders: and is air under one who looks down", dw.getBlockState(BlockPos.ofFloored(was.x, a.at.getY() - 0.5, was.z)).isAir());
            stand(was.x, was.y - 7.0, was.z, p.getYaw(), 70.0F);
        });
        after(3, () -> check("wonders: who fell stands at the edge again", p.squaredDistanceTo(Vec3d.ofBottomCenter(a.at)) < 9.0));
        // ---- the ball of water
        after(3, () -> {
            a = one(10L, Wonder.WATER_BALL);
            n = DevSelfTest.blocksInPlot(ModBlocks.WONDER_WATER);
            check("wonders: a ball of water hangs in the air with fish in it", n > 100 && dw.getFluidState(a.at).isIn(net.minecraft.registry.tag.FluidTags.WATER) && inPlot(TropicalFishEntity.class).size() >= 5);
            stand(a.at);
        });
        after(40, () -> {
            check("wonders: one swims in it", p.isTouchingWater() || dw.getFluidState(p.getBlockPos()).isIn(net.minecraft.registry.tag.FluidTags.WATER));
            int water = 0;
            for (BlockPos q : BlockPos.iterate(a.at.add(-9, -14, -9), a.at.add(9, 9, 9))) {
                water += dw.getFluidState(q).isEmpty() ? 0 : 1;
            }
            check("wonders: it does not run", DevSelfTest.blocksInPlot(ModBlocks.WONDER_WATER) == n && water == n);
        });
        // ---- the column of light
        after(3, () -> {
            a = one(11L, Wonder.LIGHT_COLUMN);
            stand(a.at);
        });
        after(3, () -> check("wonders: the light lifts one", p.hasStatusEffect(StatusEffects.LEVITATION)));
        after(2, () -> p.setSneaking(true));
        after(3, () -> {
            check("wonders: crouching, one sinks", !p.hasStatusEffect(StatusEffects.LEVITATION) && p.hasStatusEffect(StatusEffects.SLOW_FALLING));
            p.setSneaking(false);
            BlockPos top = a.at.up(a.data.getInt("up"));
            check("wonders: at its top there is ground", dw.getBlockState(top.add(2, 0, 0)).isOf(ModBlocks.CLOUD_WOOL) && dw.getBlockState(top).isAir());
        });
        // ---- the tide
        after(3, () -> {
            a = one(12L, Wonder.TIDE);
            check("wonders: the tide comes up to the islands and goes again", Wonders.tide(0L) < DreamWorld.FALL_BELOW + 7 && Wonders.tide(2200L) > DreamWorld.BASE_Y - 4 && Wonders.tide(3599L) < DreamWorld.FALL_BELOW + 8);
            a.data.putLong("t0", dw.getTime() - 2100L);
            BlockPos o = DreamWorld.origin(d().plot);
            stand(o.getX() + 40.5, DreamWorld.BASE_Y - 14, o.getZ() + 40.5, 0.0F, 0.0F);
        });
        after(4, () -> check("wonders: while it is high it lifts one out of the deep", p.hasStatusEffect(StatusEffects.LEVITATION) && SleepManager.isAsleep(p)));
        // ---- the red thread
        after(3, () -> {
            a = one(13L, Wonder.RED_THREAD);
            long[] way = a == null ? new long[0] : a.data.getLongArray("way");
            boolean whole = way.length > 11;
            for (int i = 1; i < way.length; i++) {
                whole &= BlockPos.fromLong(way[i]).getManhattanDistance(BlockPos.fromLong(way[i - 1])) <= 4;
            }
            check("wonders: a thread runs from the bed without a break", whole && BlockPos.fromLong(way[0]).getSquaredDistance(DreamWorld.origin(d().plot)) < 30.0);
            DevSelfTest.clear(ModItems.DREAM);
            DevSelfTest.clear(ModItems.DREAM_THREAD);
            d().memory.getCompound("wonders").putInt("red_thread", 1);
            stand(a.at);
        });
        after(4, () -> check("wonders: at its end lie two threads and six dreams", a.data.getBoolean("gone") && have(ModItems.DREAM_THREAD) == 2 && have(ModItems.DREAM) >= 6));
        // ---- the one who sits at the edge
        after(3, () -> {
            a = one(14L, Wonder.BACK_TURNED);
            DevSelfTest.clear(ModItems.DREAM);
            d().memory.getCompound("wonders").putInt("back_turned", 1);
            stand(a.at.getX() + 3.0, a.at.getY(), a.at.getZ() + 0.5, 90.0F, 0.0F);
            p.setSprinting(true);
        });
        after(8, () -> {
            check("wonders: from one who runs up they are gone, and leave nothing", a.data.getBoolean("gone") && lying(ModItems.DREAM) == 0);
            p.setSprinting(false);
            a = one(15L, Wonder.BACK_TURNED);
            DevSelfTest.clear(ModItems.DREAM);
            BlockPos o = DreamWorld.origin(d().plot);
            Vec3d in = Vec3d.of(o.subtract(a.at)).multiply(1.0, 0.0, 1.0).normalize();
            stand(a.at.getX() + 0.5 + in.x * 2.0, a.at.getY() + 0.2, a.at.getZ() + 0.5 + in.z * 2.0, 0.0F, 0.0F);
        });
        for (int k = 0; k < 14; k++) {
            // (whatever the ground there is like, the visitor is held where they stand)
            after(10, () -> {
                if (!a.data.getBoolean("gone")) {
                    BlockPos o = DreamWorld.origin(d().plot);
                    Vec3d in = Vec3d.of(o.subtract(a.at)).multiply(1.0, 0.0, 1.0).normalize();
                    stand(a.at.getX() + 0.5 + in.x * 2.0, a.at.getY() + 0.2, a.at.getZ() + 0.5 + in.z * 2.0, 0.0F, 0.0F);
                }
            });
        }
        after(5, () -> check("wonders: to one who stands by them quietly they leave five dreams", a.data.getBoolean("gone") && have(ModItems.DREAM) >= 5));
        // ---- the crowd, and the star
        after(3, () -> {
            a = one(16L, Wonder.CROWD);
            boolean stands = a != null;
            for (long w : a == null ? new long[0] : a.data.getLongArray("who")) {
                BlockPos q = BlockPos.fromLong(w);
                stands &= dw.getBlockState(q).getCollisionShape(dw, q).isEmpty() && dw.getBlockState(q.down()).isSolidBlock(dw, q.down());
            }
            check("wonders: a crowd stands about a lode", stands && a.data.getLongArray("who").length >= 5 && dw.getBlockState(a.at.down()).isOf(ModBlocks.DREAM_LODE));
            a = one(17L, Wonder.STAR_FELL);
            n = inPlot(DreamMoteEntity.class).size();
            a.data.putInt("falls", 62);
        });
        after(20, () -> check("wonders: a star falls", a.data.getBoolean("now") && !dw.getBlockState(a.at.down()).isOf(ModBlocks.DREAM_LODE)));
        after(50, () -> check("wonders: where it lands there is a lode, and four dreams over it", dw.getBlockState(a.at.down()).isOf(ModBlocks.DREAM_LODE) && inPlot(DreamMoteEntity.class).size() >= n + 3));
        // ---- the swing
        after(3, () -> {
            a = one(18L, Wonder.SWING);
            List<SwingEntity> swings = inPlot(SwingEntity.class);
            check("wonders: a swing hangs over its islet", swings.size() == 1 && swings.get(0).rest().distanceTo(Vec3d.ofBottomCenter(a.at)) < 1.0);
            stand(a.at);
            wide = 0.0F;
            check("wonders: one can sit on it", !swings.isEmpty() && p.startRiding(swings.get(0), true));
        });
        for (int k = 0; k < 24; k++) {
            after(9, () -> {
                if (p.getVehicle() instanceof SwingEntity s) {
                    wide = Math.max(wide, (float)s.getPos().subtract(s.rest()).horizontalLength());
                }
            });
        }
        after(2, () -> {
            check("wonders: it carries one out and back, higher and higher (" + wide + ")", wide > 3.5F && p.hasVehicle());
            p.stopRiding();
        });
        after(3, () -> check("wonders: one gets off on the ground it hangs over", p.squaredDistanceTo(Vec3d.ofBottomCenter(a.at)) < 9.0));
        // ---- the pet that speaks
        after(3, () -> {
            dream(19L, List.of(Wonder.SNOW_TREE));
            CatEntity cat = EntityType.CAT.create(ow);
            cat.refreshPositionAndAngles(d().bodyX + 1.0, d().bodyY, d().bodyZ, 0.0F, 0.0F);
            cat.setOwner(p);
            cat.setSitting(true);
            cat.setInSittingPose(true);
            cat.setPersistent();
            ow.spawnEntity(cat);
            List<Active> all = dream(19L, List.of(Wonder.PET_SPEAKS));
            check("wonders: a pet that came along may speak", all.size() == 1);
            a = all.isEmpty() ? null : all.get(0);
            cat.discard();
        });
        after(4, () -> {
            CatEntity twin = null;
            for (CatEntity c : inPlot(CatEntity.class)) {
                twin = c.getCommandTags().contains(DreamLife.PET) ? c : twin;
            }
            boolean first = twin != null && net.fabricmc.fabric.api.event.player.UseEntityCallback.EVENT.invoker().interact(p, dw, Hand.MAIN_HAND, twin, null).isAccepted();
            boolean second = twin != null && net.fabricmc.fabric.api.event.player.UseEntityCallback.EVENT.invoker().interact(p, dw, Hand.MAIN_HAND, twin, null).isAccepted();
            check("wonders: it says one thing, once", first && !second && a != null && a.data.getBoolean("said"));
        });
        // ---- a server started anew in the middle of a sleep
        after(3, () -> {
            a = one(21L, Wonder.WHALE);
            NbtCompound written = d().write();
            Dreamer back = Dreamer.read(written);
            check("wonders: they outlast a restart of the server", back.memory.getList("wonders_now", net.minecraft.nbt.NbtElement.COMPOUND_TYPE).size() == 1
                && Active.read(back.memory.getList("wonders_now", net.minecraft.nbt.NbtElement.COMPOUND_TYPE).getCompound(0)).seed == a.seed);
            // and a nightmare has none
            d().nightmare = "chase";
            List<Active> none = dream(22L, null);
            check("wonders: a nightmare has none", none.isEmpty());
            d().nightmare = "";
        });
        after(5, () -> {
            com.windykindy49.dreamrift.core.Nightmares.end(p, d());
            dream(23L, List.of(Wonder.SNOW_TREE));
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
            Box all = new Box(DreamWorld.origin(d().plot)).expand(100.0);
            Dreamrift.LOG.info("SELFTEST note: wonders done, " + dw.getEntitiesByClass(net.minecraft.entity.Entity.class, all, e -> true).size() + " things still in the plot");
            p.clearStatusEffects();
            DevSelfTest.clear(ModItems.DREAM);
            DevSelfTest.clear(ModItems.DREAM_THREAD);
        });
        after(20, () -> check("wonders: awake again", !SleepManager.isAsleep(p)));
    }
}
