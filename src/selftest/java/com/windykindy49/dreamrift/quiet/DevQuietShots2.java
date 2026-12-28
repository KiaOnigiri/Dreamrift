package com.windykindy49.dreamrift.quiet;

import static com.windykindy49.dreamrift.quiet.DevQuietShots.chair;
import static com.windykindy49.dreamrift.quiet.DevQuietShots.duty;
import static com.windykindy49.dreamrift.quiet.DevQuietShots.lawn;
import static com.windykindy49.dreamrift.quiet.DevQuietShots.late;
import static com.windykindy49.dreamrift.quiet.DevQuietShots.look;
import static com.windykindy49.dreamrift.quiet.DevQuietShots.out;
import static com.windykindy49.dreamrift.quiet.DevQuietShots.see;
import static com.windykindy49.dreamrift.waking.DevWakingShots.home;
import static com.windykindy49.dreamrift.waking.DevWakingShots.place;
import static com.windykindy49.dreamrift.waking.DevWakingShots.player;
import static com.windykindy49.dreamrift.waking.DevWakingShots.server;
import static com.windykindy49.dreamrift.waking.DevWakingShots.settled;
import static com.windykindy49.dreamrift.waking.DevWakingShots.shot;
import static com.windykindy49.dreamrift.waking.DevWakingShots.step;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.guard.Mind;
import com.windykindy49.dreamrift.quiet.block.ChairBlock;
import com.windykindy49.dreamrift.quiet.block.GiantCropBlock;
import com.windykindy49.dreamrift.quiet.block.NightLightBlock;
import com.windykindy49.dreamrift.quiet.block.UnfadingCandleBlock;
import com.windykindy49.dreamrift.quiet.entity.ChillEntity;
import com.windykindy49.dreamrift.quiet.entity.CockerelEntity;
import com.windykindy49.dreamrift.quiet.entity.DawnChickEntity;
import com.windykindy49.dreamrift.quiet.entity.WatchmanEntity;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CandleBlock;
import net.minecraft.block.CropBlock;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.client.option.Perspective;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.village.VillagerProfession;

/** More of the quiet hour as the game draws it: quiet:cock+man+guards+gear by the sleeper, quiet:rings awake; and by themselves quiet:candle, quiet:egg, quiet:garden with those who come for them. */
final class DevQuietShots2 {
    private static BlockPos b;
    private static final MobEntity[] who = new MobEntity[4];

    private DevQuietShots2() {
    }

    private static BlockPos lawn(int x, int y, int z) {
        return duty.island.here.add((int)lawn.x + x, (int)lawn.y + y, (int)lawn.z + z);
    }

    private static Vec3d on(double x, double y, double z) {
        return Vec3d.ofBottomCenter(duty.island.here).add(lawn).add(x, y, z);
    }

    /** Puts whoever looks on with their feet there. */
    private static void stands(ServerPlayerEntity p, Vec3d feet, Vec3d at) {
        place(p, feet.add(0.0, 1.62, 0.0), at);
    }

    private static void faces(Entity e, float yaw) {
        e.setYaw(yaw);
        if (e instanceof net.minecraft.entity.LivingEntity l) {
            l.bodyYaw = l.headYaw = yaw;
        }
    }

    /** An even floor on the lawn. */
    private static void floor() {
        server("an even floor", 5, p -> {
            for (Entity e : duty.foes.values()) {
                e.discard();
            }
            for (int x = -5; x <= 5; x++) {
                for (int z = -5; z <= 5; z++) {
                    duty.world.setBlockState(lawn(x, -1, z), Blocks.GRASS_BLOCK.getDefaultState());
                    for (int y = 0; y < 4; y++) {
                        duty.world.setBlockState(lawn(x, y, z), Blocks.AIR.getDefaultState());
                    }
                }
            }
        });
    }

    // ------------------------------------------------------------------------------------------------ in the waking world

    static void awake(List<String> what) {
        if (!what.contains("rings")) {
            return;
        }
        // one who sleeps badly, one who is rested, and one like any other; the vane, the trophies of a watch, and the man with the cart
        BlockPos[] at = new BlockPos[1];
        server("three neighbours", 30, p -> {
            ServerWorld w = p.getServerWorld();
            at[0] = new BlockPos(home.head.getX() + 60, 180, home.head.getZ());
            b = at[0];
            DevHouses.land(w, b, 12);
            for (int i = 0; i < 3; i++) {
                VillagerEntity v = net.minecraft.entity.EntityType.VILLAGER.create(w);
                v.refreshPositionAndAngles(b.getX() - 1.0 + i * 1.5, b.getY(), b.getZ() + 0.5, 180.0F, 0.0F);
                v.setVillagerData(v.getVillagerData().withProfession(new VillagerProfession[]{VillagerProfession.FARMER, VillagerProfession.LIBRARIAN, VillagerProfession.BUTCHER}[i]));
                v.setAiDisabled(true);
                if (i == 0) {
                    v.addCommandTag(Restless.BADLY);
                }
                w.spawnEntity(v);
                faces(v, 180.0F);
                if (i == 2) {
                    Restless.rests(v);
                }
            }
            w.setBlockState(b.add(3, 0, 2), QuietThings.VANE.getDefaultState());
            w.setBlockState(b.add(-3, 0, 1), QuietThings.UNFADING.getDefaultState().with(UnfadingCandleBlock.CANDLES, 3).with(UnfadingCandleBlock.WAX, 12));
            w.setBlockState(b.add(-2, 0, 2), QuietThings.UNFADING.getDefaultState());
            w.setBlockState(b.add(-4, 0, 2), QuietThings.EGG.getDefaultState());
            w.setTimeOfDay(w.getTimeOfDay() / 24000L * 24000L + 1200L);
            stands(p, Vec3d.ofBottomCenter(b).add(0.4, 0.0, -2.8), Vec3d.ofBottomCenter(b).add(0.4, 1.3, 0.0));
        });
        settled(30);
        shot("q2_rings", 6);
        server("closer", 6, p -> stands(p, Vec3d.ofBottomCenter(b).add(-0.8, 0.0, -1.0), Vec3d.ofBottomCenter(b).add(-1.5, 1.5, 0.0)));
        shot("q2_ring_near", 4);
        server("the vane", 8, p -> stands(p, Vec3d.ofBottomCenter(b).add(1.6, 0.0, 0.2), Vec3d.ofBottomCenter(b).add(3.0, 0.8, 2.0)));
        shot("q2_vane", 6);
        server("the candles", 8, p -> {
            p.getServerWorld().setTimeOfDay(p.getServerWorld().getTimeOfDay() / 24000L * 24000L + 15000L);
            stands(p, Vec3d.ofBottomCenter(b).add(-2.6, 0.0, -0.4), Vec3d.ofBottomCenter(b).add(-3.0, 0.3, 2.0));
        });
        shot("q2_unfading", 30);
        server("the man with the cart", 40, p -> {
            WatchmanEntity m = QuietThings.WATCHMAN.create(p.getServerWorld());
            m.refreshPositionAndAngles(b.getX() + 0.5, b.getY(), b.getZ() - 5.5, 180.0F, 0.0F);
            faces(m, 180.0F);
            p.getServerWorld().spawnEntity(m);
            m.setAiDisabled(true);
            who[0] = m;
            p.getServerWorld().setTimeOfDay(p.getServerWorld().getTimeOfDay() / 24000L * 24000L + 23600L);
            stands(p, Vec3d.ofBottomCenter(b).add(-1.6, 0.0, -9.2), Vec3d.ofBottomCenter(b).add(0.4, 1.0, -5.0));
        });
        shot("q2_man", 8);
        server("the man from the side", 10, p -> stands(p, Vec3d.ofBottomCenter(b).add(4.4, 0.0, -5.0), Vec3d.ofBottomCenter(b).add(0.2, 0.9, -5.2)));
        shot("q2_man_side", 6);
        server("his face", 10, p -> stands(p, Vec3d.ofBottomCenter(b).add(0.4, 0.0, -7.6), Vec3d.ofBottomCenter(b).add(0.0, 1.7, -5.5)));
        shot("q2_man_face", 6);
        server("he trades", 12, p -> {
            stands(p, Vec3d.ofBottomCenter(b).add(0.4, 0.0, -7.8), Vec3d.ofBottomCenter(b).add(0.0, 1.5, -5.5));
            p.getInventory().setStack(0, new ItemStack(QuietGear.HOUR, 24));
            who[0].interact(p, Hand.MAIN_HAND);
        });
        shot("q2_trades", 14);
        step("closes", c -> {
            if (c.player != null) {
                c.player.closeHandledScreen();
            }
        }, null, 0, 6, null);
        // what is worn
        server("a cap", 10, p -> {
            p.equipStack(EquipmentSlot.HEAD, new ItemStack(QuietGear.CAP));
            stands(p, Vec3d.ofBottomCenter(b).add(0.0, 0.0, 4.0), Vec3d.ofBottomCenter(b).add(0.0, 1.6, 9.0));
        });
        step("from without", c -> c.options.setPerspective(Perspective.THIRD_PERSON_FRONT), null, 0, 10, "q2_cap");
        server("a mask", 8, p -> p.equipStack(EquipmentSlot.HEAD, new ItemStack(QuietGear.MASK)));
        shot("q2_mask", 6);
        server("a chick on one's head", 14, p -> {
            p.equipStack(EquipmentSlot.HEAD, ItemStack.EMPTY);
            DawnChickEntity c = QuietThings.CHICK.create(p.getServerWorld());
            c.refreshPositionAndAngles(p.getX() + 1.0, p.getY(), p.getZ() + 0.6, 0.0F, 0.0F);
            c.hatches(p.getUuid());
            p.getServerWorld().spawnEntity(c);
            who[1] = c;
        });
        shot("q2_chick_beside", 10);
        server("up", 14, p -> {
            p.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            p.setSneaking(true);
            who[1].interact(p, Hand.MAIN_HAND);
            p.setSneaking(false);
        });
        shot("q2_chick_perch", 10);
        step("from within", c -> c.options.setPerspective(Perspective.FIRST_PERSON), null, 0, 4, null);
        server("the chick by itself", 30, p -> {
            who[1].interact(p, Hand.MAIN_HAND);
            who[1].refreshPositionAndAngles(b.getX() + 0.5, b.getY(), b.getZ() + 6.5, 180.0F, 0.0F);
            who[1].setAiDisabled(true);
            faces(who[1], 200.0F);
            stands(p, Vec3d.ofBottomCenter(b).add(-0.4, -0.9, 4.6), Vec3d.ofBottomCenter(b).add(0.0, 0.3, 6.0));
        });
        shot("q2_chick", 6);
        server("things in hand", 6, p -> {
            net.minecraft.item.Item[] all = {QuietGear.HOUR, QuietGear.FELT, QuietGear.LENS, QuietGear.FEED, QuietGear.RATTLE, QuietThings.UNFADING_ITEM, QuietThings.EGG_ITEM, QuietThings.FOLDING, QuietThings.TROPHY};
            for (int i = 0; i < all.length; i++) {
                p.getInventory().setStack(i, new ItemStack(all[i]));
            }
        });
        shot("q2_hotbar", 8);
        server("back to the bed", 30, p -> {
            for (Entity e : p.getServerWorld().getEntitiesByClass(MobEntity.class, new net.minecraft.util.math.Box(b).expand(30.0), e -> true)) {
                e.discard();
            }
            p.getInventory().clear();
            p.getServerWorld().setTimeOfDay(p.getServerWorld().getTimeOfDay() / 24000L * 24000L + 15200L);
            place(p, Vec3d.ofBottomCenter(chair).add(0.0, 1.0, 0.0), Vec3d.ofCenter(home.head));
        });
        settled(30);
    }

    // ------------------------------------------------------------------------------------------------ on the island

    private static void when(String what, java.util.function.BooleanSupplier is, int most) {
        step(what, c -> { }, is, most, 0, null);
    }

    static void there(List<String> what) {
        if (what.contains("guards")) {
            late(70.0F);
            floor();
            server("guards", 30, p -> {
                duty.world.setBlockState(lawn(-2, 0, 0), QuietThings.THROWER.getDefaultState());
                duty.world.setBlockState(lawn(0, 0, 0), QuietThings.SINGER.getDefaultState());
                duty.world.setBlockState(lawn(2, 0, 0), QuietThings.CAT_POST.getDefaultState());
                duty.world.setBlockState(lawn(4, 0, 1), QuietThings.NIGHT_LIGHT.getDefaultState());
                duty.world.setBlockState(lawn(0, 0, 0), duty.world.getBlockState(lawn(0, 0, 0)));
                net.minecraft.util.hit.BlockHitResult hit = new net.minecraft.util.hit.BlockHitResult(Vec3d.ofCenter(lawn(0, 0, 0)), Direction.UP, lawn(0, 0, 0), false);
                p.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
                for (int n = 0; n < 4; n++) {
                    duty.world.getBlockState(lawn(0, 0, 0)).onUse(duty.world, p, Hand.MAIN_HAND, hit);
                }
                hit = new net.minecraft.util.hit.BlockHitResult(Vec3d.ofCenter(lawn(2, 0, 0)), Direction.UP, lawn(2, 0, 0), false);
                duty.world.getBlockState(lawn(2, 0, 0)).onUse(duty.world, p, Hand.MAIN_HAND, hit);
            });
            look(0.3, 1.6, -3.6, 0.2, 0.4, 0.0, 30, "q2_guards");
            look(-2.6, 1.2, -1.9, -2.0, 0.6, 0.0, 6, "q2_thrower");
            look(0.6, 1.1, -1.6, 0.0, 0.4, 0.0, 6, "q2_singer");
            look(2.5, 1.0, -1.7, 2.0, 0.4, 0.0, 6, "q2_post");
            look(3.0, 1.1, -0.6, 4.0, 0.3, 1.0, 6, "q2_night_light");
            server("somebody comes", 1, p -> {
                for (int i = 0; i < 3; i++) {
                    out(Hours.Who.SLEEPLESS, -4.0 + i * 1.4, 9.0);
                }
            });
            for (int i = 0; i < 6; i++) {
                look(-3.4, 2.6, -4.6, -2.0, 1.0, 4.0, 14, "q2_shoots_" + i);
            }
            floor();
        }
        if (what.contains("cock")) {
            late(352.0F);
            // (nobody stops him here: he may crow as often as he likes, and it is not the end of the night)
            server("he comes", 1, p -> {
                CockerelEntity.THIRD = 99;
                Daybreak.comes(duty);
            });
            see(13.0, 7.0, 15.0, 0.0, 6.0, 0.0, 48, "q2_cock_comes");
            when("he draws breath", () -> duty.cock.state() == CockerelEntity.BREATHES && duty.cock.since > 40, 400);
            cock(7.5, 1.0, 7.5, 2.8, 2, "q2_cock_breath");
            cock(3.2, 2.2, 4.0, 3.4, 14, "q2_cock_near");
            when("he is full of it", () -> duty.cock.state() == CockerelEntity.BREATHES && duty.cock.since > 92, 200);
            cock(6.0, 2.0, 7.0, 3.0, 1, "q2_cock_full");
            when("he crows", () -> duty.cock.state() == CockerelEntity.CROWS && duty.cock.since > 16, 200);
            cock(8.0, 0.0, 9.0, 3.0, 1, "q2_cock_crows");
            cock(-4.6, 2.6, 5.0, 3.6, 8, "q2_cock_crows_near");
            when("he is down", () -> duty.cock.state() == CockerelEntity.STANDS, 400);
            cock(5.5, 1.0, 5.5, 2.2, 6, "q2_cock_down");
            for (int i = 0; i < 6; i++) {
                cock(4.4, 1.0, 5.0, 2.2, 26, "q2_cock_fights_" + i);
            }
            when("and up again", () -> duty.cock.state() == CockerelEntity.BREATHES && duty.cock.since > 20, 6000);
            server("a thread", 6, p -> duty.cock.noose(p));
            cock(9.0, -3.0, 9.0, 3.0, 4, "q2_cock_noose");
            server("pulls", 3, p -> duty.cock.pulls(p));
            server("pulls", 3, p -> duty.cock.pulls(p));
            server("pulls", 3, p -> duty.cock.pulls(p));
            when("he lies", () -> duty.cock.state() == CockerelEntity.LIES || duty.cock.state() == CockerelEntity.BREATHES && duty.cock.since > 90, 1200);
            cock(4.0, 1.6, 4.4, 0.8, 8, "q2_cock_lies");
            when("once more", () -> duty.cock.state() == CockerelEntity.BREATHES && duty.cock.since > 16, 6000);
            server("a cloth", 7, p -> {
                stands(p, duty.cock.getPos().add(1.8, 0.0, 1.8), duty.cock.getPos().add(0.0, 3.6, 0.0));
                duty.cock.covers(p, 14);
            });
            cock(4.6, 1.6, 4.8, 3.0, 2, "q2_cock_cloth");
            when("he lies there and sleeps", () -> duty.cock.state() == CockerelEntity.LIES, 1200);
            cock(4.0, 1.8, 4.4, 1.0, 10, "q2_cock_cloth_lies");
            server("enough", 1, p -> duty.cock.damage(p.getDamageSources().playerAttack(p), 2000.0F));
            cock(6.0, 1.6, 6.5, 2.2, 30, "q2_cock_beaten");
            cock(7.0, 2.0, 8.0, 3.0, 34, "q2_cock_sun");
            cock(9.0, 3.0, 11.0, 4.0, 40, "q2_cock_after");
            shot("q2_cock_dawn", 40);
            server("as ever", 1, p -> CockerelEntity.THIRD = 3);
        }
    }

    /** Whether there is nothing between an eye there and that, and room for a head. */
    static boolean clear(Vec3d eye, Vec3d at) {
        return duty.world.isSpaceEmpty(new net.minecraft.util.math.Box(eye, eye).expand(0.35)) && duty.world.raycast(new net.minecraft.world.RaycastContext(eye, at, net.minecraft.world.RaycastContext.ShapeType.COLLIDER,
            net.minecraft.world.RaycastContext.FluidHandling.NONE, duty.inside().get(0))).getType() == net.minecraft.util.hit.HitResult.Type.MISS;
    }

    /** The camera, so far from him to the side, up and before him. */
    private static void cock(double side, double up, double before, double at, int wait, String name) {
        boolean[] done = new boolean[1];
        step("see " + name, c -> c.getServer().execute(() -> {
            CockerelEntity k = duty.cock;
            if (k != null) {
                Vec3d o = k.getPos(), best = null;
                for (int n = 0; n < 12 && best == null; n++) {
                    // (first as it was meant, then from farther and farther round: he may have a hill or a tree at his side)
                    double a = Math.toRadians(k.bodyYaw + (n % 2 == 0 ? n : -n - 1) * 15.0), fx = -Math.sin(a), fz = Math.cos(a);
                    Vec3d eye = o.add(fx * before - fz * side, up, fz * before + fx * side);
                    if (clear(eye, o.add(0.0, at, 0.0))) {
                        best = eye;
                    }
                }
                double a = Math.toRadians(k.bodyYaw), fx = -Math.sin(a), fz = Math.cos(a);
                place(player(c), best != null ? best : o.add(fx * before - fz * side, up + 5.0, fz * before + fx * side), o.add(0.0, at, 0.0));
            }
            done[0] = true;
        }), () -> done[0], 200, wait, name);
    }

    // ------------------------------------------------------------------------------------------------ by things

    static boolean things(List<String> what) {
        boolean candle = what.contains("candle"), egg = what.contains("egg"), garden = what.contains("garden");
        if (!candle && !egg && !garden) {
            return false;
        }
        if (candle) {
            one(0);
        }
        if (egg) {
            one(1);
        }
        if (garden) {
            one(2);
        }
        return true;
    }

    private static void one(int kind) {
        server("a place by itself", 30, p -> {
            ServerWorld w = p.getServer().getOverworld();
            w.setTimeOfDay(w.getTimeOfDay() / 24000L * 24000L + 15200L);
            Dreamer d = DreamerState.of(p);
            d.awakened = true;
            d.rank = Math.max(d.rank, Dreamer.RANK_SLEEPER);
            Quiet.data(d).putInt(Quiet.CRADLES, 1);
            b = new BlockPos(home.head.getX() + 120 + kind * 90, 180, home.head.getZ());
            DevHouses.land(w, b, 30);
            if (kind < 2) {
                DevHouses.room(w, b, true);
                w.setBlockState(b.add(0, 0, -1), Blocks.BARREL.getDefaultState());
                w.setBlockState(kind == 0 ? b.add(0, 1, -1) : b.add(0, 0, -1), kind == 0 ? Blocks.LIGHT_BLUE_CANDLE.getDefaultState().with(CandleBlock.CANDLES, 3).with(CandleBlock.LIT, true) : QuietThings.EGG.getDefaultState());
                w.setBlockState(b.add(1, 0, -2), Blocks.BLUE_CARPET.getDefaultState());
                w.setBlockState(b.add(-2, 0, -2), Blocks.BOOKSHELF.getDefaultState());
                w.setBlockState(b.add(0, 2, 4), Blocks.GLASS_PANE.getDefaultState());
                chair = b.add(2, 0, -1);
                w.setBlockState(chair, QuietThings.CHAIR.getDefaultState().with(ChairBlock.FACING, Direction.WEST));
            } else {
                for (int x = -3; x <= 3; x++) {
                    for (int z = -2; z <= 2; z++) {
                        w.setBlockState(b.add(x, -1, z), z == 0 ? Blocks.WATER.getDefaultState() : Blocks.FARMLAND.getDefaultState().with(FarmlandBlock.MOISTURE, 7));
                        if (z != 0) {
                            BlockState s = (z == -2 ? Blocks.WHEAT : z == -1 ? Blocks.CARROTS : z == 1 ? Blocks.POTATOES : Blocks.BEETROOTS).getDefaultState();
                            w.setBlockState(b.add(x, 0, z), s.getBlock() instanceof CropBlock c ? c.withAge(c.getMaxAge() / 2) : s, 2);
                        }
                    }
                }
                w.setBlockState(b.add(-5, 0, 0), Blocks.OAK_FENCE.getDefaultState());
                w.setBlockState(b.add(-5, 1, 0), Blocks.LANTERN.getDefaultState());
                chair = b.add(0, 0, -4);
                w.setBlockState(chair, QuietThings.CHAIR.getDefaultState().with(ChairBlock.FACING, Direction.SOUTH));
            }
            ((ChairBlock.Kept)w.getBlockEntity(chair)).owner = p.getUuid();
            p.getInventory().clear();
            stands(p, Vec3d.ofBottomCenter(chair).add(0.0, 0.0, kind == 2 ? -1.2 : 1.4), Vec3d.ofBottomCenter(b));
        });
        settled(30);
        String n = kind == 0 ? "candle" : kind == 1 ? "egg" : "garden";
        shot("q3_" + n + "_awake", 8);
        DevQuietShots.sit();
        DevQuietShots.there();
        late(95.0F);
        if (kind == 0) {
            candle();
        } else if (kind == 1) {
            egg();
        } else {
            garden();
        }
        server("morning", 1, p -> {
            duty.foes.values().forEach(Entity::discard);
            duty.end(true);
        });
        step("back on the chair", c -> { }, () -> !DevQuietShots.in(DevQuietShots.me()), 400, 40, "q3_" + n + "_back");
        server("what has become of it", 40, p -> {
            p.stopRiding();
            place(p, Vec3d.ofBottomCenter(b).add(kind == 2 ? 4.6 : 1.4, kind == 2 ? 2.0 : 0.6, kind == 2 ? -4.6 : 0.8), Vec3d.ofBottomCenter(b).add(0.0, 0.5, kind == 2 ? 0.0 : -1.0));
        });
        shot("q3_" + n + "_after", 30);
        server("done", 10, p -> Duty.stop());
    }

    private static Thing thing() {
        return (Thing)duty.ward;
    }

    private static MobEntity by(Hours.Who w, double x, double z) {
        return duty.send(w, new Duty.Gate(0, Vec3d.ofBottomCenter(duty.island.here).add(x, 0.0, z)), 0);
    }

    private static void candle() {
        // (it stands on a barrel: the floor is one lower)
        see(1.7, 0.7, 1.5, 0.0, 0.4, 0.0, 30, "q3_candle");
        server("a gust", 5, p -> duty.bares());
        shot("q3_candle_gust", 2);
        server("behind two hands", 3, p -> duty.tends(p));
        for (int k = 0; k < 10; k++) {
            server("holds", 2, p -> duty.tends(p));
        }
        step("both hands", c -> com.windykindy49.dreamrift.quiet.client.BothHands.staged = 3, null, 0, 14, "q3_candle_hands");
        step("both hands", c -> com.windykindy49.dreamrift.quiet.client.BothHands.staged = 4, null, 0, 16, "q3_candle_trims");
        step("both hands", c -> com.windykindy49.dreamrift.quiet.client.BothHands.staged = 0, null, 0, 6, null);
        server("low", 40, p -> thing().has = 14.0F);
        see(1.5, 0.6, 1.3, 0.0, 0.4, 0.0, 10, "q3_candle_low");
        server("a shadow on it", 60, p -> {
            thing().has = 80.0F;
            who[0] = by(Hours.Who.SHADOW, 1.0, 1.0);
            who[0].setPosition(Vec3d.ofBottomCenter(duty.island.here).add(1.0, -1.0, 1.0));
        });
        see(1.9, 0.9, 1.7, 0.0, 0.2, 0.0, 30, "q3_candle_shadow");
    }

    private static void egg() {
        server("warm", 30, p -> thing().has = 96.0F);
        see(1.4, 0.9, 1.5, 0.0, 0.35, 0.0, 30, "q3_egg_warm");
        shot("q3_egg_beat", 9);
        step("both hands", c -> com.windykindy49.dreamrift.quiet.client.BothHands.staged = 3, null, 0, 14, "q3_egg_hands");
        step("both hands", c -> com.windykindy49.dreamrift.quiet.client.BothHands.staged = 0, null, 0, 6, null);
        for (int k = 0; k < 3; k++) {
            float has = new float[]{50.0F, 34.0F, 14.0F}[k];
            server("cold", 40, p -> thing().has = has);
            see(1.4, 0.9, 1.5, 0.0, 0.35, 0.0, 4, "q3_egg_cold_" + k);
        }
        server("the Chill", 1, p -> {
            thing().has = 85.0F;
            who[0] = by(Hours.Who.CHILL, 0.0, 2.0);
        });
        see(2.4, 1.6, 2.6, 0.0, 0.9, 0.6, 12, "q3_chill_comes");
        when("he is on his knees", () -> ((ChillEntity)who[0]).state() == ChillEntity.HOLDS, 300);
        see(2.0, 1.4, 1.6, 0.0, 0.6, 0.3, 24, "q3_chill_holds");
        see(-2.2, 1.0, 0.4, 0.0, 0.7, 0.4, 6, "q3_chill_side");
        server("out of doors", 20, p -> {
            who[0].discard();
            thing().has = 85.0F;
            who[0] = by(Hours.Who.CHILL, 0.0, 9.0);
            Mind.of(who[0]).hold(900);
        });
        server("he looks this way", 6, p -> faces(who[0], 0.0F));
        see(0.6, 1.62, 11.6, 0.0, 1.1, 9.0, 6, "q3_chill_face");
        see(2.6, 1.62, 9.4, 0.0, 1.0, 9.0, 6, "q3_chill_profile");
        server("a fire", 1, p -> {
            Mind.of(who[0]).release();
            duty.world.setBlockState(duty.island.here.add(0, 0, 7), Blocks.CAMPFIRE.getDefaultState());
        });
        when("he sits by it", () -> ((ChillEntity)who[0]).state() == ChillEntity.BASKS, 300);
        see(2.6, 1.6, 9.8, 0.0, 0.7, 7.6, 26, "q3_chill_basks");
        server("a rug", 26, p -> {
            p.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.RED_CARPET));
            who[0].interact(p, Hand.MAIN_HAND);
        });
        see(1.8, 1.62, 10.6, 0.0, 1.0, 8.0, 14, "q3_chill_warm");
        shot("q3_chill_goes", 22);
    }

    private static void garden() {
        see(5.0, 3.4, -5.6, 0.0, 0.2, 0.0, 20, "q3_garden");
        server("moths", 1, p -> {
            who[0] = by(Hours.Who.MOTH, 3.0, 6.0);
            who[1] = by(Hours.Who.MOTH, -3.0, 6.0);
        });
        see(2.6, 2.4, 6.4, 0.0, 1.4, 2.0, 22, "q3_moth_flies_a");
        shot("q3_moth_flies_b", 5);
        when("one is at table", () -> ((com.windykindy49.dreamrift.quiet.entity.MothEntity)who[0]).state() == 1, 400);
        moth("q3_moth_eats");
        moth("q3_moth_eats_b");
        server("a pillow", 8, p -> {
            p.setStackInHand(Hand.MAIN_HAND, new ItemStack(QuietThings.PILLOW));
            who[0].damage(p.getDamageSources().playerAttack(p), 1.0F);
        });
        moth("q3_moth_lies");
        server("a snail", 24, p -> {
            who[0].discard();
            who[1].discard();
            who[0] = by(Hours.Who.SNAIL, -0.6, 5.4);
        });
        see(2.0, 1.4, 7.2, -0.4, 0.5, 5.0, 10, "q3_snail");
        see(-3.0, 1.3, 5.2, -0.6, 0.5, 5.0, 10, "q3_snail_side");
        see(-0.6, 0.9, 2.6, -0.6, 0.5, 5.0, 10, "q3_snail_face");
        server("struck", 8, p -> {
            p.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
            who[0].damage(p.getDamageSources().playerAttack(p), 1.0F);
        });
        see(2.0, 1.3, 6.8, -0.5, 0.4, 5.0, 6, "q3_snail_in");
        server("turned over", 14, p -> {
            p.setStackInHand(Hand.MAIN_HAND, new ItemStack(QuietThings.PILLOW));
            who[0].timeUntilRegen = 0;
            who[0].damage(p.getDamageSources().playerAttack(p), 1.0F);
        });
        see(2.0, 1.3, 6.8, -0.5, 0.4, 5.0, 6, "q3_snail_over");
        server("in one's arms", 10, p -> {
            p.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            who[0].interact(p, Hand.MAIN_HAND);
            stands(p, Vec3d.ofBottomCenter(duty.island.here).add(4.0, 0.0, -6.0), Vec3d.ofBottomCenter(duty.island.here).add(0.0, 1.0, 0.0));
        });
        shot("q3_snail_borne", 6);
        step("from without", c -> c.options.setPerspective(Perspective.THIRD_PERSON_FRONT), null, 0, 8, "q3_snail_borne_without");
        step("from within", c -> c.options.setPerspective(Perspective.FIRST_PERSON), null, 0, 2, null);
        server("thrown", 6, p -> ((com.windykindy49.dreamrift.quiet.entity.SnailEntity)who[0]).thrown(p));
        shot("q3_snail_flies", 2);
        server("some are eaten", 20, p -> {
            who[0].discard();
            for (int x = -3; x < 2; x++) {
                for (int n = 0; n < 1 + (x + 3) % 3; n++) {
                    duty.bites(Vec3d.ofBottomCenter(duty.island.here.add(x, 0, -1)));
                }
            }
        });
        see(3.4, 2.6, -4.6, 0.0, 0.2, 0.0, 10, "q3_garden_eaten");
        step("both hands", c -> com.windykindy49.dreamrift.quiet.client.BothHands.staged = 5, null, 0, 14, "q3_garden_hands");
        step("both hands", c -> com.windykindy49.dreamrift.quiet.client.BothHands.staged = 0, null, 0, 6, null);
    }

    private static void moth(String name) {
        boolean[] done = new boolean[1];
        step("see " + name, c -> c.getServer().execute(() -> {
            Vec3d o = who[0].getPos();
            place(player(c), o.add(1.5, 0.2, 1.7), o.add(0.0, 0.3, 0.0));
            done[0] = true;
        }), () -> done[0], 200, 6, name);
    }
}
