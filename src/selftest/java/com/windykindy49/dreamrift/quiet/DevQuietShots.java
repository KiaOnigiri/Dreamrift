package com.windykindy49.dreamrift.quiet;

import static com.windykindy49.dreamrift.waking.DevWakingShots.home;
import static com.windykindy49.dreamrift.waking.DevWakingShots.place;
import static com.windykindy49.dreamrift.waking.DevWakingShots.player;
import static com.windykindy49.dreamrift.waking.DevWakingShots.server;
import static com.windykindy49.dreamrift.waking.DevWakingShots.settled;
import static com.windykindy49.dreamrift.waking.DevWakingShots.shot;
import static com.windykindy49.dreamrift.waking.DevWakingShots.step;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.quiet.block.ChairBlock;
import com.windykindy49.dreamrift.quiet.entity.MosquitoEntity;
import com.windykindy49.dreamrift.quiet.entity.SeatEntity;
import com.windykindy49.dreamrift.quiet.entity.WardEntity;
import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.CatEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.village.VillagerProfession;

/** The quiet hour as the game draws it: quiet:way+sky+sleep+foes+late+gate+wall+light+end+woken, and grown, smith or cat for whoever sleeps; the things and the second part each by themselves, see the other two. */
public final class DevQuietShots {
    static BlockPos chair;
    static Duty duty;
    static Entity sleeper;

    private DevQuietShots() {
    }

    static boolean in(ServerPlayerEntity p) {
        return p != null && QuietWorld.is(p.getWorld());
    }

    static ServerPlayerEntity me() {
        return player(MinecraftClient.getInstance());
    }

    /** Whoever sleeps in the bed of the house, a chair beside it, and the night. */
    private static void room(List<String> what) {
        server("the sleeper and the chair", 20, p -> {
            ServerWorld w = p.getServer().getOverworld();
            w.setTimeOfDay(w.getTimeOfDay() / 24000L * 24000L + 15200L);
            for (Entity e : w.getEntitiesByClass(MobEntity.class, new Box(home.head).expand(60.0), e -> true)) {
                e.discard();
            }
            Dreamer d = DreamerState.of(p);
            d.awakened = true;
            d.rank = Math.max(d.rank, Dreamer.RANK_SLEEPER);
            Quiet.data(d).putInt(Quiet.CRADLES, 1);
            Direction to = Direction.fromVector(home.head.getX() - home.foot.getX(), 0, home.head.getZ() - home.foot.getZ());
            chair = null;
            for (BlockPos by : new BlockPos[]{home.head, home.foot}) {
                for (int far = 2; far >= 1 && chair == null; far--) {
                    for (Direction side : new Direction[]{to.rotateYClockwise(), to.rotateYCounterclockwise()}) {
                        BlockPos at = by.offset(side, far);
                        if (chair == null && w.getBlockState(at).isAir() && w.getBlockState(at.up()).isAir() && w.getBlockState(at.down()).isOpaque()) {
                            chair = at;
                            w.setBlockState(at, QuietThings.CHAIR.getDefaultState().with(ChairBlock.FACING, side.getOpposite()));
                            ((ChairBlock.Kept)w.getBlockEntity(at)).owner = p.getUuid();
                        }
                    }
                }
            }
            Dreamrift.LOG.info("WAKINGSHOT the bed is at " + home.head.toShortString() + ", the chair at " + chair);
            if (what.contains("cat")) {
                // (a cat sleeps on the foot of nobody's bed)
                CatEntity c = DevHouses.cat(w, home.foot);
                c.refreshPositionAndAngles(home.foot.getX() + 0.5, home.foot.getY() + 0.5625, home.foot.getZ() + 0.5, 180.0F, 0.0F);
                c.setTamed(true);
                sleeper = c;
            } else {
                boolean child = !what.contains("grown") && !what.contains("smith");
                VillagerEntity v = DevHouses.sleeper(w, home.head, child, what.contains("smith") ? VillagerProfession.TOOLSMITH : VillagerProfession.FARMER);
                sleeper = v;
            }
            p.getInventory().clear();
        });
    }

    static void tell(String when) {
        server("where they lie " + when, 1, p -> {
            if (sleeper instanceof net.minecraft.entity.LivingEntity e) {
                Dreamrift.LOG.info("WAKINGSHOT " + when + " the sleeper is at " + e.getPos() + ", asleep " + e.isSleeping() + " in " + e.getSleepingPosition().orElse(null) + ", " + e.getPose() + ", effects " + e.getActiveStatusEffects().keySet());
            }
        });
    }

    static void sit() {
        tell("before one sits down");
        server("sits down", 6, p -> {
            p.getAbilities().flying = false;
            p.getAbilities().allowFlying = false;
            p.sendAbilitiesUpdate();
            Duty.probes = true;
            SeatEntity.sit(p, chair, p.getServerWorld().getBlockState(chair).get(ChairBlock.FACING).asRotation());
        });
    }

    static void there() {
        step("on the island", c -> { }, () -> in(me()), 700, 0, null);
        settled(30);
        server("whose watch it is", 1, p -> {
            duty = Duty.of(p.getUuid());
            p.getAbilities().invulnerable = true;
            // (what is set up for a picture is set up whatever the hour is)
            Firm.open = true;
        });
        find();
    }

    /** The clock is put forward; {@code far} is minutes after ten. */
    static void late(float minutes) {
        server("it is " + minutes + " after ten", 12, p -> {
            duty.ticks = duty.ten + Math.round(minutes / 60.0F * (Duty.HOUR + Duty.LULL));
            QuietNet.clock(p, duty);
        });
    }

    /** (Nobody is to wake of it while others are being looked at; only where it is the sleep itself that is looked at it is left as it is.) */
    static boolean steady;

    private static void deep() {
        if (steady && duty.ward instanceof Sleeper s) {
            s.depth = Math.max(85.0F, s.depth);
        }
    }

    /** The lamps about the bed are out. */
    static void dark() {
        server("it is dark by the bed", 14, p -> {
            for (BlockPos q : BlockPos.iterate(duty.island.here.add(-9, -2, -9), duty.island.here.add(9, 6, 9))) {
                if (com.windykindy49.dreamrift.quiet.block.SpentLightBlock.burns(duty.world.getBlockState(q))) {
                    com.windykindy49.dreamrift.quiet.block.SpentLightBlock.out(duty.world, q.toImmutable());
                }
            }
        });
    }

    /** The camera, by the bed as it stands on the island. */
    static void see(double x, double y, double z, double tx, double ty, double tz, int wait, String name) {
        boolean[] done = new boolean[1];
        step("see " + name, c -> c.getServer().execute(() -> {
            ServerPlayerEntity p = player(c);
            deep();
            p.stopRiding();
            Vec3d o = Vec3d.ofBottomCenter(duty.island.here);
            place(p, o.add(x, y, z), o.add(tx, ty, tz));
            done[0] = true;
        }), () -> done[0], 200, wait, name);
    }

    static void ward(java.util.function.Consumer<Sleeper> act, int wait) {
        server("the sleeper", wait, p -> act.accept((Sleeper)duty.ward));
    }

    static MobEntity foe(Hours.Who who, double x, double y, double z) {
        Vec3d at = Vec3d.ofBottomCenter(duty.island.here).add(x, y, z);
        return duty.send(who, new Duty.Gate(0, at), 0);
    }

    /** A level piece of ground out of doors, as seen from the bed: there is room there for whatever is to be looked at. */
    static Vec3d lawn = Vec3d.ZERO;

    private static int top(int x, int z) {
        for (int y = 9; y > -9; y--) {
            BlockPos p = duty.island.here.add(x, y, z);
            if (!duty.world.getBlockState(p).isAir()) {
                return duty.world.getBlockState(p).isOf(Blocks.GRASS_BLOCK) ? y + 1 : 99;
            }
        }
        return 99;
    }

    private static void find() {
        server("a lawn", 1, p -> {
            double least = 1.0E9;
            for (int x = -22; x <= 22; x++) {
                for (int z = -22; z <= 22; z++) {
                    int y = top(x, z);
                    double score = x * x + z * z;
                    if (y == 99 || score > 22 * 22 || score < 81 || score >= least) {
                        continue;
                    }
                    int off = 0;
                    for (int i = -4; i <= 4; i++) {
                        for (int j = -4; j <= 4; j++) {
                            int k = top(x + i, z + j);
                            off += k == y ? 0 : Math.abs(k - y) <= 1 ? 1 : 9;
                        }
                    }
                    if (off < 7) {
                        least = score;
                        lawn = new Vec3d(x, y, z);
                    }
                }
            }
            Dreamrift.LOG.info("WAKINGSHOT the lawn is at " + lawn);
        });
    }

    static MobEntity out(Hours.Who who, double x, double z) {
        return foe(who, lawn.x + x, lawn.y, lawn.z + z);
    }

    static void look(double x, double y, double z, double tx, double ty, double tz, int wait, String name) {
        boolean[] done = new boolean[1];
        step("look " + name, c -> c.getServer().execute(() -> {
            ServerPlayerEntity p = player(c);
            deep();
            p.stopRiding();
            Vec3d o = Vec3d.ofBottomCenter(duty.island.here).add(lawn);
            place(p, o.add(x, y, z), o.add(tx, ty, tz));
            done[0] = true;
        }), () -> done[0], 200, wait, name);
    }

    public static void all(List<String> what) {
        if (DevQuietShots2.things(what) | DevQuietShots3.things(what)) {
            return;
        }
        room(what);
        DevQuietShots2.awake(what);
        boolean way = what.contains("way");
        if (way) {
            server("in the room", 1, p -> place(p, Vec3d.ofBottomCenter(chair).add(0.0, 2.1, 0.0).add(Vec3d.of(home.foot.subtract(home.head)).multiply(2.0)), Vec3d.ofCenter(home.head)));
            settled(30);
            shot("q_room", 4);
        }
        sit();
        if (way) {
            shot("q_seated", 4);
            shot("q_nods", 34);
        }
        there();
        tell("when one is there");
        if (way) {
            shot("q_there", 40);
        }
        see(24.0, 15.0, 30.0, 0.0, 0.0, 0.0, 40, "q_isle");
        see(-17.0, 9.0, 21.0, 0.0, 1.0, 0.0, 20, "q_isle_near");
        if (what.contains("sky")) {
            float[] at = {-8.0F, 90.0F, 241.0F, 389.0F, 468.0F};
            for (int i = 0; i < at.length; i++) {
                late(at[i]);
                see(0.0, 14.0, -6.0, 0.0, 19.0, 4.0, 14, "q_moon_" + (int)at[i]);
                see(-14.0, 11.0, 0.0, 6.0, 9.0, 0.0, 6, "q_east_" + (int)at[i]);
            }
            late(118.0F);
            see(0.0, 14.0, -6.0, 0.0, 19.0, 4.0, 14, null);
            server("a stroke", 4, p -> QuietNet.stroke(p, 1, 12));
            shot("q_stroke", 5);
            see(26.0, 9.0, 0.0, 40.0, 2.0, -12.0, 6, "q_far");
        }
        if (what.contains("sleep")) {
            late(70.0F);
            for (int cover = 0; cover < 4; cover++) {
                int down = cover;
                ward(s -> {
                    s.depth = 92.0F - down * 26.0F;
                    s.bare(-9);
                    s.bare(down);
                }, 60);
                see(1.9, 2.1, 2.6, 0.0, 0.5, 0.5, 6, "q_quilt_" + cover);
            }
            see(-0.1, 2.6, 0.2, 0.0, 0.6, 0.35, 6, "q_above");
            ward(s -> {
                s.depth = 96.0F;
                s.bare(-9);
            }, 90);
            see(1.6, 1.9, 1.7, 0.0, 0.8, 0.3, 40, "q_deep");
            for (int k = 0; k < 3; k++) {
                server("rocks", 5, p -> duty.tends(p));
            }
            for (int k = 0; k < 9; k++) {
                server("rocks", 2, p -> duty.tends(p));
            }
            step("both hands", c -> com.windykindy49.dreamrift.quiet.client.BothHands.staged = 2, null, 0, 24, "q_hands_rock");
            step("both hands", c -> com.windykindy49.dreamrift.quiet.client.BothHands.staged = 1, null, 0, 14, "q_hands_quilt");
            step("both hands", c -> com.windykindy49.dreamrift.quiet.client.BothHands.staged = 0, null, 0, 10, null);
            ward(s -> s.depth = 11.0F, 50);
            see(1.6, 1.9, 1.7, 0.0, 0.8, 0.3, 4, "q_light_sleep");
            see(0.0, 14.0, -6.0, 0.0, 17.0, 4.0, 6, "q_lids");
            ward(s -> s.depth = 80.0F, 30);
        }
        server("steady", 1, p -> steady = true);
        if (what.contains("foes")) {
            late(130.0F);
            server("they come", 1, p -> {
                duty.beat = duty.ticks + 30;
                out(Hours.Who.SLEEPLESS, 1.6, 0.0);
                out(Hours.Who.DROP, -0.4, 0.6);
                out(Hours.Who.MOSQUITO, -2.0, 0.0);
            });
            server("they are held", 20, p -> duty.foes.values().forEach(e -> com.windykindy49.dreamrift.guard.Mind.of(e).hold(e instanceof MosquitoEntity ? 3000 : 900)));
            server("they look this way", 1, p -> duty.foes.values().forEach(e -> {
                e.setYaw(180.0F);
                e.bodyYaw = e.headYaw = 180.0F;
            }));
            look(-0.2, 2.0, -4.6, -0.1, 1.1, 0.0, 10, "q_foes");
            look(-3.4, 1.4, -2.2, -2.0, 1.6, 0.0, 6, "q_mosquito");
            look(-2.0, 1.1, -1.2, -0.4, 0.5, 0.6, 6, "q_drop");
            look(3.2, 1.7, -1.9, 1.6, 1.3, 0.0, 6, "q_sleepless");
            server("let go", 1, p -> duty.foes.values().forEach(e -> com.windykindy49.dreamrift.guard.Mind.of(e).release()));
            for (int i = 0; i < 5; i++) {
                look(5.0, 3.0, -6.0, 0.0, 1.0, 0.0, 6, "q_on_" + i);
            }
            server("gone", 2, p -> duty.foes.values().forEach(Entity::discard));
            // by the bed
            server("by the bed", 1, p -> {
                foe(Hours.Who.SLEEPLESS, 1.0, 0.0, 0.0);
                MobEntity m = foe(Hours.Who.MOSQUITO, 0.0, 0.0, 0.0);
                m.setPosition(duty.head().add(0.0, 0.3, 0.0));
            });
            see(2.4, 2.3, 2.6, 0.3, 0.8, 0.0, 110, "q_whispers");
            server("one of them alone", 1, p -> duty.foes.values().stream().filter(e -> !(e instanceof MosquitoEntity)).forEach(Entity::discard));
            see(1.3, 1.5, 1.2, 0.0, 0.8, 0.0, 170, "q_drinks");
            server("gone", 2, p -> duty.foes.values().forEach(Entity::discard));
        }
        if (what.contains("late")) {
            late(190.0F);
            // ---- boards underfoot, and nobody on them
            server("boards", 5, p -> {
                BlockPos o = duty.island.here.add((int)lawn.x, (int)lawn.y, (int)lawn.z);
                for (int x = -4; x <= 4; x++) {
                    for (int z = -4; z <= 4; z++) {
                        duty.world.setBlockState(o.add(x, -1, z), Blocks.SPRUCE_PLANKS.getDefaultState());
                        for (int y = 0; y < 3; y++) {
                            duty.world.setBlockState(o.add(x, y, z), Blocks.AIR.getDefaultState());
                        }
                    }
                }
            });
            MobEntity[] who = new MobEntity[1];
            server("a creak", 14, p -> {
                who[0] = out(Hours.Who.CREAK, -3.0, 0.0);
                com.windykindy49.dreamrift.guard.Mind.of(who[0]).call(Vec3d.ofBottomCenter(duty.island.here).add(lawn).add(3.0, 0.0, 0.4), 400);
            });
            for (int i = 0; i < 4; i++) {
                look(0.4, 1.5, -3.0, 0.0, 0.1, 0.4, 5, "q_creak_step_" + i);
            }
            server("a creak is seen", 9, p -> ((com.windykindy49.dreamrift.quiet.entity.CreakEntity)who[0]).shows(300));
            look(1.4, 1.5, -2.6, 1.6, 1.0, 0.3, 5, "q_creak_seen");
            server("a creak stands", 10, p -> {
                com.windykindy49.dreamrift.guard.Mind.of(who[0]).release();
                com.windykindy49.dreamrift.guard.Mind.of(who[0]).hold(400);
                who[0].setPosition(Vec3d.ofBottomCenter(duty.island.here).add(lawn));
                who[0].setYaw(180.0F);
                who[0].bodyYaw = who[0].headYaw = 180.0F;
            });
            look(0.5, 1.5, -2.6, 0.0, 1.0, 0.0, 12, "q_creak_face");
            server("a creak falls apart", 1, p -> who[0].damage(p.getDamageSources().genericKill(), 100.0F));
            shot("q_creak_apart_a", 4);
            shot("q_creak_apart_b", 5);
            // ---- a shadow, over a step and up a wall
            server("a step and a wall", 4, p -> {
                duty.foes.values().forEach(Entity::discard);
                BlockPos o = duty.island.here.add((int)lawn.x, (int)lawn.y, (int)lawn.z);
                for (int x = -4; x <= 4; x++) {
                    duty.world.setBlockState(o.add(x, 0, 1), Blocks.SPRUCE_SLAB.getDefaultState());
                    duty.world.setBlockState(o.add(x, 0, 2), Blocks.SPRUCE_PLANKS.getDefaultState());
                }
            });
            server("a shadow", 16, p -> {
                who[0] = out(Hours.Who.SHADOW, 0.0, -3.0);
                com.windykindy49.dreamrift.guard.Mind.of(who[0]).call(Vec3d.ofBottomCenter(duty.island.here).add(lawn).add(0.0, 1.0, 3.6), 600);
            });
            for (int i = 0; i < 5; i++) {
                look(2.4, 2.6, -3.6, 0.0, 0.0, -0.4 + i * 0.4, 8, "q_shadow_" + i);
            }
            dark();
            server("a shadow on the chest", 80, p -> {
                duty.foes.values().forEach(Entity::discard);
                who[0] = foe(Hours.Who.SHADOW, 1.0, 0.0, 0.0);
            });
            see(1.9, 1.9, 2.2, 0.0, 0.7, 0.4, 24, "q_chest_a");
            see(1.1, 1.3, 1.9, 0.0, 0.8, 0.2, 8, "q_chest_b");
            server("a lamp", 24, p -> duty.world.setBlockState(duty.island.here.add(1, 0, 1), Blocks.TORCH.getDefaultState()));
            see(1.9, 1.9, 2.2, 0.0, 0.7, 0.4, 4, "q_chest_lit");
            // ---- a draught, and lamps
            server("lamps", 6, p -> {
                duty.foes.values().forEach(Entity::discard);
                duty.world.setBlockState(duty.island.here.add(1, 0, 1), Blocks.AIR.getDefaultState());
                BlockPos o = duty.island.here.add((int)lawn.x, (int)lawn.y, (int)lawn.z);
                duty.world.setBlockState(o.add(-2, 1, 2), Blocks.TORCH.getDefaultState());
                duty.world.setBlockState(o.add(-1, 1, 2), Blocks.LANTERN.getDefaultState());
                duty.world.setBlockState(o.add(0, 1, 2), Blocks.JACK_O_LANTERN.getDefaultState());
                duty.world.setBlockState(o.add(1, 1, 2), Blocks.CAMPFIRE.getDefaultState());
                duty.world.setBlockState(o.add(2, 1, 2), Blocks.CANDLE.getDefaultState().with(net.minecraft.block.CandleBlock.CANDLES, 3).with(net.minecraft.state.property.Properties.LIT, true));
                duty.world.setBlockState(o.add(0, 0, 1), Blocks.SPRUCE_PLANKS.getDefaultState());
                duty.world.setBlockState(o.add(0, 0, 0).down(), Blocks.SPRUCE_PLANKS.getDefaultState());
                duty.world.setBlockState(o.add(1, 1, 3), Blocks.STONE.getDefaultState());
                duty.world.setBlockState(o.add(1, 2, 2).north().up(9), Blocks.AIR.getDefaultState());
            });
            look(0.6, 2.2, -2.4, 0.0, 1.0, 2.0, 6, "q_lamps_lit");
            server("a draught", 18, p -> {
                who[0] = out(Hours.Who.DRAUGHT, 0.0, -0.6);
                who[0].setPosition(who[0].getPos().add(0.0, 0.8, 0.0));
                com.windykindy49.dreamrift.guard.Mind.of(who[0]).call(Vec3d.ofBottomCenter(duty.island.here).add(lawn).add(0.0, 1.0, 0.4), 60);
            });
            for (int i = 0; i < 6; i++) {
                look(1.6, 1.9, -2.2, 0.0, 1.0, 0.8, 14, "q_draught_" + i);
            }
            look(0.6, 2.2, -1.0, 0.0, 1.0, 2.0, 40, "q_lamps_out");
            // ---- thoughts: small, large, and one that is pulled out
            server("thoughts", 24, p -> {
                duty.foes.values().forEach(Entity::discard);
                for (int i = 0; i < 3; i++) {
                    com.windykindy49.dreamrift.quiet.entity.ThoughtEntity t = (com.windykindy49.dreamrift.quiet.entity.ThoughtEntity)out(Hours.Who.THOUGHT, -2.0 + i * 1.9, -1.4);
                    t.size(0.55 + i * 0.5);
                    com.windykindy49.dreamrift.guard.Mind.of(t).hold(900);
                    who[0] = t;
                }
            });
            for (int i = 0; i < 4; i++) {
                look(0.0, 1.7, -4.6, 0.0, 0.5, -1.4, 13, "q_thoughts_" + i);
            }
            look(1.2, 1.62, -3.4, 1.8, 0.6, -1.4, 4, null);
            for (int k = 0; k < 6; k++) {
                server("pulls", 5, p -> ((com.windykindy49.dreamrift.quiet.entity.ThoughtEntity)who[0]).interactMob(p, net.minecraft.util.Hand.MAIN_HAND));
                if (k % 2 == 1) {
                    shot("q_pulls_" + k / 2, 2);
                }
            }
            // ---- alarm clocks
            server("alarm clocks", 9, p -> {
                duty.foes.values().forEach(Entity::discard);
                who[0] = out(Hours.Who.ALARM, -3.0, -2.0);
                com.windykindy49.dreamrift.guard.Mind.of(who[0]).call(Vec3d.ofBottomCenter(duty.island.here).add(lawn).add(3.0, 0.0, -1.6), 400);
            });
            look(0.6, 1.3, -4.4, -0.6, 0.4, -1.8, 2, "q_alarm_run_a");
            shot("q_alarm_run_b", 4);
            server("face to face", 8, p -> {
                com.windykindy49.dreamrift.guard.Mind.of(who[0]).release();
                com.windykindy49.dreamrift.guard.Mind.of(who[0]).hold(400);
                who[0].setPosition(Vec3d.ofBottomCenter(duty.island.here).add(lawn).add(0.0, 0.0, -2.0));
                who[0].setYaw(180.0F);
                who[0].bodyYaw = who[0].headYaw = 180.0F;
            });
            look(0.5, 1.2, -3.9, 0.0, 0.5, -2.0, 6, "q_alarm_face");
            server("it is knocked over", 14, p -> ((com.windykindy49.dreamrift.quiet.entity.AlarmEntity)who[0]).topples());
            look(0.7, 1.4, -3.9, 0.0, 0.2, -2.0, 3, "q_alarm_over");
            server("it rings", 6, p -> {
                com.windykindy49.dreamrift.guard.Mind.of(who[0]).release();
                who[0].damage(p.getDamageSources().genericKill(), 100.0F);
            });
            shot("q_alarm_ring_a", 3);
            shot("q_alarm_ring_b", 4);
            // ---- and the cat
            server("a cat", 4, p -> {
                duty.foes.values().forEach(Entity::discard);
                who[0] = out(Hours.Who.CAT, 0.0, -2.0);
            });
            for (int i = 0; i < 3; i++) {
                // (it is off at once: one has to look after it)
                boolean[] seen = new boolean[1];
                step("after the cat", c -> c.getServer().execute(() -> {
                    Vec3d at = who[0].getPos();
                    for (int n = 0; n < 16 && !seen[0]; n++) {
                        double a = n * Math.PI / 8.0;
                        Vec3d eye = at.add(Math.cos(a) * 3.2, 1.7, Math.sin(a) * 3.2);
                        if (DevQuietShots2.clear(eye, at.add(0.0, 0.4, 0.0)) || n == 15) {
                            place(player(c), eye, at.add(0.0, 0.3, 0.0));
                            seen[0] = true;
                        }
                    }
                    seen[0] = true;
                }), () -> seen[0], 200, 2, "q_cat_" + i);
            }
            server("it is stroked", 90, p -> {
                Vec3d by = Vec3d.ofBottomCenter(duty.island.here);
                who[0].setPosition(by.add(1.0, 0.0, 0.0));
                for (int n = 0; n < 3; n++) {
                    ((com.windykindy49.dreamrift.quiet.entity.RushCatEntity)who[0]).interactMob(p, net.minecraft.util.Hand.MAIN_HAND);
                }
                p.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, new ItemStack(net.minecraft.item.Items.COD));
                ((com.windykindy49.dreamrift.quiet.entity.RushCatEntity)who[0]).interactMob(p, net.minecraft.util.Hand.MAIN_HAND);
                p.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, new ItemStack(QuietThings.PILLOW));
            });
            see(1.9, 1.9, 2.2, 0.0, 0.5, 0.4, 6, "q_cat_purrs");
            server("gone", 2, p -> duty.foes.values().forEach(Entity::discard));
        }
        DevQuietShots2.there(what);
        if (what.contains("gate")) {
            late(56.0F);
            server("a gate", 1, p -> {
                duty.gates = List.of(new Duty.Gate(0, Vec3d.ofBottomCenter(duty.island.here).add(lawn)), new Duty.Gate(0, Vec3d.ofBottomCenter(duty.island.here).add(lawn).add(3.0, 0.0, 3.0)));
                QuietNet.gates(p, duty);
            });
            look(-1.0, 1.9, -7.0, 0.5, 1.0, 0.0, 110, "q_gate");
        }
        if (what.contains("wall")) {
            // a wall across the way, and one of them in it
            server("a wall", 5, p -> {
                BlockPos o = duty.island.here.add((int)lawn.x, (int)lawn.y, (int)lawn.z);
                for (int x = -3; x <= 3; x++) {
                    for (int y = 0; y < 3; y++) {
                        duty.world.setBlockState(o.add(x, y, 0), Blocks.WHITE_TERRACOTTA.getDefaultState());
                    }
                }
                MobEntity m = out(Hours.Who.SLEEPLESS, 0.0, 0.0);
                m.setPosition(Vec3d.ofBottomCenter(o));
            });
            for (int i = 0; i < 6; i++) {
                look(2.4, 1.9, i < 3 ? -3.4 : 3.4, 0.0, 1.0, 0.0, 7, "q_wall_" + i);
            }
            server("gone", 2, p -> duty.foes.values().forEach(Entity::discard));
        }
        if (what.contains("light")) {
            server("moonlight", 40, p -> {
                Vec3d at = Vec3d.ofBottomCenter(duty.island.here).add(lawn).add(0.0, 0.4, 2.0);
                com.windykindy49.dreamrift.quiet.entity.LightEntity.scatter(duty.world, at, 5);
            });
            look(0.0, 1.8, -3.0, 0.0, 0.2, 2.0, 3, "q_moonlight");
            server("things in hand", 6, p -> {
                p.getInventory().setStack(p.getInventory().selectedSlot, new ItemStack(QuietThings.PILLOW));
                p.getInventory().setStack(p.getInventory().selectedSlot + 1, new ItemStack(QuietThings.MOONLIGHT, 12));
                p.getInventory().setStack(p.getInventory().selectedSlot + 2, new ItemStack(QuietThings.CHAIR_ITEM));
            });
            shot("q_pillow", 8);
        }
        if (what.contains("end")) {
            late(299.0F);
            see(-6.0, 6.0, -10.0, 6.0, 7.0, 4.0, 10, null);
            server("morning", 1, p -> duty.end(true));
            shot("q_morning_a", 40);
            shot("q_morning_b", 45);
            step("back on the chair", c -> { }, () -> !in(me()), 300, 30, "q_back");
        } else if (what.contains("woken")) {
            see(0.0, 12.0, -6.0, 0.0, 15.0, 4.0, 10, null);
            server("awake", 1, p -> duty.end(false));
            shot("q_woken_a", 7);
            shot("q_woken_b", 8);
            shot("q_woken_c", 14);
            step("back on the chair", c -> { }, () -> !in(me()), 300, 30, "q_back_woken");
        }
        server("done", 10, p -> {
            Duty.stop();
            Duty.probes = false;
            if (sleeper != null) {
                sleeper.discard();
            }
        });
    }
}
