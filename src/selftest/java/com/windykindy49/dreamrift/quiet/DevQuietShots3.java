package com.windykindy49.dreamrift.quiet;

import static com.windykindy49.dreamrift.quiet.DevQuietShots.chair;
import static com.windykindy49.dreamrift.quiet.DevQuietShots.duty;
import static com.windykindy49.dreamrift.quiet.DevQuietShots.late;
import static com.windykindy49.dreamrift.quiet.DevQuietShots.see;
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
import com.windykindy49.dreamrift.entity.SandmanEntity;
import com.windykindy49.dreamrift.forge.Forge;
import com.windykindy49.dreamrift.forge.ForgeBlock;
import com.windykindy49.dreamrift.guard.Mind;
import com.windykindy49.dreamrift.item.MidnightItems;
import com.windykindy49.dreamrift.plane.Nest;
import com.windykindy49.dreamrift.quiet.block.ChairBlock;
import com.windykindy49.dreamrift.quiet.block.CocoonBlock;
import com.windykindy49.dreamrift.quiet.block.SleepingHeartBlock;
import com.windykindy49.dreamrift.quiet.client.BothHands;
import com.windykindy49.dreamrift.quiet.entity.MagpieEntity;
import com.windykindy49.dreamrift.quiet.entity.MoonMothEntity;
import com.windykindy49.dreamrift.quiet.entity.ThiefEntity;
import com.windykindy49.dreamrift.quiet.entity.WardEntity;
import com.windykindy49.dreamrift.quiet.guards.PlushEntity;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.SculkShriekerBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.WardenEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** The second part of the quiet hour as the game draws it, each by itself: quiet:golem, plush, warden, heart, forge, sack, cocoon, moonmoth, self, flags, logbook. */
final class DevQuietShots3 {
    /** The middle of the floor of the house, each on a piece of land of its own. */
    private static BlockPos b;
    private static final Entity[] who = new Entity[4];
    private static int seeks, places;

    private DevQuietShots3() {
    }

    static boolean things(List<String> what) {
        boolean any = false;
        for (String one : what) {
            Runnable r = switch (one) {
                case "golem" -> DevQuietShots3::golem;
                case "plush" -> DevQuietShots3::plush;
                case "warden" -> DevQuietShots3::warden;
                case "heart" -> DevQuietShots3::heart;
                case "forge" -> DevQuietShots3::forge;
                case "sack" -> DevQuietShots3::sack;
                case "cocoon" -> DevQuietShots3::cocoon;
                case "moonmoth" -> DevQuietShots3::moonMoth;
                case "self" -> DevQuietShots3::self;
                case "flags" -> DevQuietShots3::flags;
                case "logbook" -> DevQuietShots3::logbook;
                default -> null;
            };
            if (r != null) {
                any = true;
                r.run();
            }
        }
        return any;
    }

    // ------------------------------------------------------------------------------------------------ a house for each

    /** A piece of land high up with a house on it, and a chair in the house; whoever takes the pictures has done all there is to do. */
    private static void house(String what, int hour, java.util.function.BiConsumer<ServerWorld, ServerPlayerEntity> sets) {
        int n = places++;
        server("a place for " + what, 30, p -> {
            ServerWorld w = p.getServer().getOverworld();
            w.setTimeOfDay(w.getTimeOfDay() / 24000L * 24000L + hour);
            Dreamer d = DreamerState.of(p);
            d.awakened = true;
            d.rank = Math.max(d.rank, Dreamer.RANK_SLEEPER);
            Quiet.data(d).putInt(Quiet.CRADLES, 1);
            d.bump(MidnightItems.WINS, 1);
            d.bump(Nest.WINS, 1);
            d.bump(Quiet.WATCHES, Quiet.OLD_HAND);
            b = new BlockPos(home.head.getX() + 420 + n * 110, 180, home.head.getZ());
            DevHouses.land(w, b, 30);
            DevHouses.room(w, b, true);
            w.setBlockState(b.add(-2, 0, -3), Blocks.BOOKSHELF.getDefaultState());
            w.setBlockState(b.add(-3, 0, -3), Blocks.BOOKSHELF.getDefaultState());
            w.setBlockState(b.add(-3, 0, 2), Blocks.LANTERN.getDefaultState());
            w.setBlockState(b.add(0, 2, 4), Blocks.GLASS_PANE.getDefaultState());
            chair = b.add(2, 0, -2);
            w.setBlockState(chair, QuietThings.CHAIR.getDefaultState().with(ChairBlock.FACING, Direction.WEST));
            ((ChairBlock.Kept)w.getBlockEntity(chair)).owner = p.getUuid();
            p.getInventory().clear();
            sets.accept(w, p);
            place(p, Vec3d.ofBottomCenter(b).add(2.6, 1.7, 2.7), Vec3d.ofBottomCenter(b).add(0.0, 0.9, -2.0));
        });
        settled(40);
    }

    /** One sits down, nods off, and is there; the clock goes on from {@code minutes} after ten. */
    private static void watch(float minutes) {
        DevQuietShots.sit();
        DevQuietShots.there();
        late(minutes);
    }

    private static void back(String name) {
        server("morning", 1, p -> {
            duty.foes.values().forEach(Entity::discard);
            duty.end(true);
        });
        step("back on the chair", c -> { }, () -> !DevQuietShots.in(DevQuietShots.me()), 400, 40, null);
        look(1.9, 1.75, 1.6, 0.0, 0.8, -2.0, 20, name);
        server("done", 10, p -> Duty.stop());
    }

    /** The camera in the waking world, as seen from the middle of the floor. */
    private static void look(double x, double y, double z, double tx, double ty, double tz, int wait, String name) {
        boolean[] done = new boolean[1];
        step("look " + name, c -> c.getServer().execute(() -> {
            ServerPlayerEntity p = player(c);
            p.stopRiding();
            place(p, Vec3d.ofBottomCenter(b).add(x, y, z), Vec3d.ofBottomCenter(b).add(tx, ty, tz));
            done[0] = true;
        }), () -> done[0], 200, wait, name);
    }

    private static void hands(int which, int wait, String name) {
        step("both hands", c -> BothHands.staged = which, null, 0, wait, name);
        step("both hands", c -> BothHands.staged = 0, null, 0, 6, null);
    }

    private static void when(String what, java.util.function.BooleanSupplier is, int most) {
        step(what, c -> { }, is, most, 0, null);
    }

    private static void faces(Entity e, float yaw) {
        e.setYaw(yaw);
        if (e instanceof LivingEntity l) {
            l.bodyYaw = l.headYaw = yaw;
        }
    }

    private static MobEntity by(Hours.Who w, double x, double z) {
        return duty.send(w, new Duty.Gate(0, Vec3d.ofBottomCenter(duty.island.here).add(x, 0.0, z)), 0);
    }

    // ------------------------------------------------------------------------------------------------ somebody of iron

    private static void golem() {
        house("a golem", 15200, (w, p) -> {
            IronGolemEntity g = EntityType.IRON_GOLEM.create(w);
            g.refreshPositionAndAngles(b.getX() + 0.5, b.getY(), b.getZ() - 1.5, 0.0F, 0.0F);
            w.spawnEntity(g);
            faces(g, 0.0F);
            g.setAiDisabled(true);
            g.setOnGround(true);
            who[0] = g;
        });
        shot("q4_golem_awake", 8);
        server("he stands on the floor", 2, p -> who[0].setOnGround(true));
        DevQuietShots.sit();
        shot("q4_golem_nods", 30);
        DevQuietShots.there();
        late(95.0F);
        server("sound asleep", 60, p -> ((Sleeper)duty.ward).depth = 90.0F);
        see(1.9, 1.8, 3.1, 0.0, 0.9, 0.2, 10, "q4_golem_sleeps");
        see(0.0, 1.7, 3.2, 0.0, 0.9, 0.2, 6, "q4_golem_front");
        for (int k = 1; k <= 3; k++) {
            server("a drop", 6, p -> duty.splashed(duty.ward.shown.getPos().add(0.8, 0.0, 0.0)));
            if (k != 2) {
                see(1.9, 1.8, 3.1, 0.0, 0.9, 0.2, 6, "q4_golem_rust_" + k);
            }
        }
        hands(8, 16, "q4_golem_polish");
        server("two who stand guard, and one on wool", 8, p -> {
            Block owl = Registries.BLOCK.get(Dreamrift.id("stone_owl"));
            duty.world.setBlockState(duty.island.here.add(2, 0, 3), owl.getDefaultState());
            duty.world.setBlockState(duty.island.here.add(-2, 0, 3), Blocks.WHITE_WOOL.getDefaultState());
            duty.world.setBlockState(duty.island.here.add(-2, 1, 3), owl.getDefaultState());
            ((Sleeper)duty.ward).turns = 35;
        });
        see(0.4, 2.3, 5.2, 0.0, 0.7, 0.6, 18, "q4_golem_draws_up");
        when("he turns over", () -> ((Sleeper)duty.ward).turns > 60, 200);
        shot("q4_golem_turned_a", 5);
        shot("q4_golem_turned_b", 10);
        back("q4_golem_after");
        server("away", 2, p -> who[0].discard());
    }

    // ------------------------------------------------------------------------------------------------ somebody of plush

    private static void plush() {
        house("somebody of plush", 15200, (w, p) -> {
            w.setBlockState(chair, Blocks.AIR.getDefaultState());
            w.setBlockState(b.add(0, 0, 4), Blocks.AIR.getDefaultState());
            w.setBlockState(b.add(0, 1, 4), Blocks.AIR.getDefaultState());
            w.setBlockState(b.add(1, 0, 6), Blocks.LANTERN.getDefaultState());
            PlushEntity e = QuietThings.PLUSH.create(w);
            e.sets(p, Vec3d.ofBottomCenter(b.add(0, 0, 5)), 0.0F);
            w.spawnEntity(e);
            who[0] = e;
        });
        look(1.7, 1.7, 8.2, 0.0, 0.9, 4.0, 30, "q4_plush_sits");
        look(0.0, 1.5, 7.4, 0.0, 1.0, 4.0, 6, "q4_plush_front");
        server("somebody comes", 1, p -> {
            ZombieEntity z = EntityType.ZOMBIE.create(p.getServerWorld());
            z.refreshPositionAndAngles(b.getX() + 0.5, b.getY(), b.getZ() + 9.5, 180.0F, 0.0F);
            z.setPersistent();
            p.getServerWorld().spawnEntity(z);
            who[1] = z;
        });
        when("he has it", () -> ((PlushEntity)who[0]).holds() > 0, 400);
        look(2.6, 1.8, 7.6, 0.0, 1.0, 4.4, 12, "q4_plush_hugs");
        look(0.0, 1.7, 8.2, 0.0, 1.0, 4.4, 6, "q4_plush_hugs_front");
        server("by day", 30, p -> {
            who[1].discard();
            p.getServerWorld().setTimeOfDay(p.getServerWorld().getTimeOfDay() / 24000L * 24000L + 30000L);
            place(p, Vec3d.ofBottomCenter(b).add(0.0, 1.6, 7.4), Vec3d.ofBottomCenter(b).add(0.0, 1.0, 4.0));
        });
        shot("q4_plush_day", 10);
        server("up on his shoulders", 10, p -> {
            p.getAbilities().flying = false;
            p.sendAbilitiesUpdate();
            who[0].interact(p, Hand.MAIN_HAND);
        });
        step("from without", c -> c.options.setPerspective(Perspective.THIRD_PERSON_FRONT), null, 0, 10, "q4_plush_carries");
        step("he walks", c -> c.options.forwardKey.setPressed(true), null, 0, 16, "q4_plush_walks");
        step("he stands", c -> {
            c.options.forwardKey.setPressed(false);
            c.options.setPerspective(Perspective.FIRST_PERSON);
        }, null, 0, 6, "q4_plush_from_above");
        server("away", 4, p -> {
            p.stopRiding();
            who[0].discard();
        });
    }

    // ------------------------------------------------------------------------------------------------ he who sleeps below

    private static void warden() {
        house("him below", 15200, (w, p) -> {
            for (BlockPos q : BlockPos.iterate(b.add(-4, -1, -4), b.add(4, 4, 4))) {
                if (!w.getBlockState(q).isAir() && !q.equals(chair)) {
                    w.setBlockState(q, Blocks.DEEPSLATE_BRICKS.getDefaultState());
                }
            }
            for (BlockPos q : BlockPos.iterate(b.add(-3, -1, -3), b.add(3, -1, 2))) {
                w.setBlockState(q, (q.getX() + q.getZ()) % 5 == 0 ? Blocks.DEEPSLATE.getDefaultState() : Blocks.SCULK.getDefaultState());
            }
            w.setBlockState(b.add(0, 0, -2), Blocks.SCULK_SHRIEKER.getDefaultState().with(SculkShriekerBlock.CAN_SUMMON, true));
            w.setBlockState(b.add(-2, 0, 1), Blocks.SCULK_SENSOR.getDefaultState());
            w.setBlockState(b.add(3, 0, -3), Blocks.SOUL_LANTERN.getDefaultState());
            w.setBlockState(b.add(-3, 0, 3), Blocks.SOUL_LANTERN.getDefaultState());
        });
        shot("q4_warden_shrieker", 8);
        watch(95.0F);
        server("sound asleep", 60, p -> duty.ward.soothed(100.0F));
        see(1.9, 1.9, 2.9, 0.0, 0.5, 0.3, 10, "q4_warden_sleeps");
        see(0.0, 1.6, 3.0, 0.0, 0.5, 0.4, 14, "q4_warden_front");
        see(-2.6, 1.4, 1.2, 0.0, 0.5, 0.3, 9, "q4_warden_side");
        server("something is heard", 5, p -> duty.heard(1.2F, duty.head().add(3.0, 0.0, 1.0), null));
        see(1.9, 1.9, 2.9, 0.0, 0.5, 0.3, 4, "q4_warden_listens");
        hands(8, 14, "q4_warden_scratched");
        server("he wakes", 1, p -> {
            seeks = Below.SEEKS;
            Below.SEEKS = 160;
            duty.ward.beset(1000.0F);
        });
        see(2.6, 2.2, 3.6, 0.0, 0.7, 0.3, 12, "q4_warden_sinks");
        when("the ground opens", () -> !duty.world.getEntitiesByClass(WardenEntity.class, new Box(duty.island.here).expand(30.0), e -> true).isEmpty(), 200);
        shot("q4_warden_climbs_a", 40);
        shot("q4_warden_climbs_b", 46);
        shot("q4_warden_is_up", 70);
        when("he digs himself in", () -> duty.world.getEntitiesByClass(WardenEntity.class, new Box(duty.island.here).expand(30.0), e -> true).stream().anyMatch(e -> e.getPose() == net.minecraft.entity.EntityPose.DIGGING), 600);
        shot("q4_warden_digs", 30);
        when("and lies there again", () -> !duty.ward.up(), 300);
        see(1.9, 1.9, 2.9, 0.0, 0.5, 0.3, 44, "q4_warden_again");
        server("as ever", 1, p -> Below.SEEKS = seeks);
        back("q4_warden_after");
    }

    /** A heart like his: asleep, awake, and beside what the game has of the kind. */
    private static void heart() {
        house("a heart", 15200, (w, p) -> {
            w.setBlockState(chair, Blocks.AIR.getDefaultState());
            w.setBlockState(b.add(-1, 0, -2), QuietMore.HEART.getDefaultState());
            w.setBlockState(b.add(1, 0, -2), QuietMore.HEART.getDefaultState().with(SleepingHeartBlock.AWAKE, true));
            w.setBlockState(b.add(3, 0, -2), Blocks.SCULK_SHRIEKER.getDefaultState());
            w.setBlockState(b.add(-3, 0, -2), Blocks.SCULK_CATALYST.getDefaultState());
            p.getInventory().setStack(0, new ItemStack(QuietMore.HEART_ITEM));
            p.getInventory().setStack(1, new ItemStack(QuietMore.COCOON_ITEM));
            p.getInventory().setStack(2, new ItemStack(QuietThings.PLUSH_ITEM));
            p.getInventory().setStack(3, new ItemStack(QuietGear.LOGBOOK));
        });
        look(0.0, 1.8, 1.0, 0.0, 0.3, -2.0, 20, "q4_hearts");
        look(-1.0, 1.2, 0.0, -1.0, 0.4, -2.0, 14, "q4_heart_asleep");
        look(1.0, 1.2, 0.0, 1.0, 0.4, -2.0, 6, "q4_heart_awake_a");
        shot("q4_heart_awake_b", 5);
    }

    // ------------------------------------------------------------------------------------------------ the forge

    private static void forge() {
        house("a forge", 15200, (w, p) -> {
            w.setBlockState(b.add(0, 0, -2), ModBlocks.ONIRIC_FORGE.getDefaultState());
            ForgeBlock.Entity f = (ForgeBlock.Entity)w.getBlockEntity(b.add(0, 0, -2));
            f.owner = p.getUuid();
            ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
            Forge.open(sword, 1);
            Forge.Combo easy = Forge.combos().stream().filter(c -> !c.big() && c.essence().isEmpty() && c.vial() == 0 && c.catalysts().size() == 1 && Forge.fits(c.target(), sword)).findFirst().orElseThrow();
            f.setStack(ForgeBlock.THING, sword);
            f.setStack(ForgeBlock.CRYSTAL, new ItemStack(ModItems.MATURE_ONIRITE));
            f.setStack(ForgeBlock.FIRST, easy.catalysts().get(0).getMatchingStacks()[0].copyWithCount(1));
            f.markDirty();
        });
        shot("q4_forge_awake", 8);
        watch(95.0F);
        see(1.9, 1.9, 2.6, 0.0, 0.8, 0.0, 20, "q4_forge");
        hands(6, 13, "q4_forge_bellows");
        server("cold", 40, p -> ((Thing)duty.ward).has = 9.0F);
        see(1.9, 1.9, 2.6, 0.0, 0.8, 0.0, 6, "q4_forge_cold");
        server("hot again, and a thief", 30, p -> {
            ((Thing)duty.ward).has = 90.0F;
            who[0] = by(Hours.Who.THIEF, 0.0, 8.0);
            Mind.of((MobEntity)who[0]).hold(300);
        });
        server("he looks this way", 6, p -> faces(who[0], 0.0F));
        see(0.7, 1.4, 10.0, 0.0, 0.7, 8.0, 6, "q4_thief_face");
        see(2.2, 1.4, 8.4, 0.0, 0.7, 8.0, 6, "q4_thief_side");
        server("let go", 20, p -> Mind.of((MobEntity)who[0]).release());
        thief(1.6, 1.4, 1.9, "q4_thief_sneaks_a", 7);
        thief(1.6, 1.4, 1.9, "q4_thief_sneaks_b", 5);
        when("he is at it", () -> ((ThiefEntity)who[0]).state() == ThiefEntity.AT_IT, 600);
        thief(1.5, 1.3, 1.3, "q4_thief_at_it", 14);
        when("he has something", () -> ((ThiefEntity)who[0]).laden(), 200);
        thief(-1.6, 1.4, -1.6, "q4_thief_runs", 9);
        server("struck", 8, p -> {
            p.setStackInHand(Hand.MAIN_HAND, new ItemStack(QuietThings.PILLOW));
            who[0].damage(p.getDamageSources().playerAttack(p), 1.0F);
        });
        thief(1.2, 1.3, 1.6, "q4_thief_struck", 4);
        server("another way out", 2, p -> who[0].discard());
        back("q4_forge_after");
    }

    /** The camera beside him, so far to his side, up and before him. */
    private static void thief(double x, double y, double z, String name, int wait) {
        boolean[] done = new boolean[1];
        step("see " + name, c -> c.getServer().execute(() -> {
            Vec3d o = who[0].getPos();
            double a = Math.toRadians(who[0].getYaw()), fx = -Math.sin(a), fz = Math.cos(a);
            place(player(c), o.add(fx * z - fz * x, y, fz * z + fx * x), o.add(0.0, 0.6, 0.0));
            done[0] = true;
        }), () -> done[0], 200, wait, name);
    }

    // ------------------------------------------------------------------------------------------------ the sack

    private static void sack() {
        house("the Sandman", 15200, (w, p) -> {
            SandmanEntity s = ModEntities.SANDMAN.create(w);
            s.refreshPositionAndAngles(b.getX() + 0.5, b.getY(), b.getZ() - 1.5, 0.0F, 0.0F);
            faces(s, 0.0F);
            w.spawnEntity(s);
            who[1] = s;
        });
        shot("q4_sandman_awake", 6);
        DevQuietShots.sit();
        shot("q4_sandman_naps", 34);
        DevQuietShots.there();
        late(95.0F);
        server("full", 40, p -> ((Thing)duty.ward).has = 100.0F);
        see(1.9, 1.9, 3.0, 0.0, 0.7, -0.2, 10, "q4_sack_full");
        see(0.0, 1.9, 2.4, 0.0, 0.5, 0.0, 6, "q4_sack_front");
        hands(5, 13, "q4_sack_heaps");
        server("half", 40, p -> ((Thing)duty.ward).has = 40.0F);
        see(1.4, 2.2, 1.8, 0.0, 0.5, 0.0, 6, "q4_sack_half");
        server("a thief with a spoon", 30, p -> {
            who[0] = by(Hours.Who.THIEF, 0.0, 8.0);
            Mind.of((MobEntity)who[0]).hold(120);
        });
        server("he looks this way", 6, p -> faces(who[0], 0.0F));
        see(0.9, 1.4, 9.9, 0.0, 0.7, 8.0, 6, "q4_spoon_face");
        when("he has something", () -> ((ThiefEntity)who[0]).laden(), 900);
        thief(1.4, 1.3, 1.6, "q4_spoon_full", 5);
        server("struck", 10, p -> who[0].damage(p.getDamageSources().playerAttack(p), 1.0F));
        thief(1.4, 1.3, 1.6, "q4_spoon_spilt", 4);
        back("q4_sandman_after");
        server("away", 2, p -> who[1].discard());
    }

    // ------------------------------------------------------------------------------------------------ the cocoon, and who comes out of it

    private static void cocoon() {
        house("a cocoon", 15200, (w, p) -> {
            w.setBlockState(b.add(0, 0, -2), QuietMore.COCOON.getDefaultState());
            w.setBlockState(b.add(-2, 3, -1), QuietMore.COCOON.getDefaultState().with(CocoonBlock.HANGING, true));
        });
        shot("q4_cocoons", 8);
        watch(95.0F);
        see(1.4, 1.2, 1.8, 0.0, 0.4, 0.0, 14, "q4_cocoon");
        for (int k = 0; k < 3; k++) {
            float has = new float[]{50.0F, 30.0F, 12.0F}[k];
            int n = k;
            server("torn", 40, p -> ((Thing)duty.ward).has = has);
            see(1.2, 1.0, 1.4, 0.0, 0.4, 0.0, 6, "q4_cocoon_torn_" + n);
        }
        hands(7, 12, "q4_cocoon_wound");
        server("a magpie", 1, p -> {
            ((Thing)duty.ward).has = 90.0F;
            who[0] = by(Hours.Who.MAGPIE, 0.0, 9.0);
        });
        for (int k = 0; k < 3; k++) {
            thief(1.5, 0.7, 1.4, "q4_magpie_flies_" + k, 6);
        }
        when("it sits down", () -> ((MagpieEntity)who[0]).state() == MagpieEntity.SITS, 600);
        for (int k = 0; k < 4; k++) {
            see(1.0, 1.1, 1.3, 0.0, 0.7, 0.0, 5, "q4_magpie_pecks_" + k);
        }
        server("a nugget", 1, p -> {
            BlockPos o = duty.island.here.add(1, 0, 3);
            ItemEntity e = new ItemEntity(duty.world, o.getX() + 0.5, o.getY() + 0.2, o.getZ() + 0.5, new ItemStack(Items.GOLD_NUGGET), 0.0, 0.0, 0.0);
            e.setPickupDelayInfinite();
            duty.world.spawnEntity(e);
        });
        when("it has it", () -> !((MagpieEntity)who[0]).getMainHandStack().isEmpty(), 400);
        thief(1.2, 0.6, 1.3, "q4_magpie_nugget", 4);
        server("morning", 1, p -> {
            duty.foes.values().forEach(Entity::discard);
            ((Thing)duty.ward).by = p.getUuid();
            duty.end(true);
        });
        step("back on the chair", c -> { }, () -> !DevQuietShots.in(DevQuietShots.me()), 400, 20, null);
        look(1.6, 1.4, 0.6, 0.0, 0.5, -2.0, 4, "q4_hatches_a");
        shot("q4_hatches_b", 24);
        shot("q4_hatches_c", 40);
        server("done", 40, p -> Duty.stop());
        ride();
    }

    /** By itself: by day, by night, and with somebody on it. */
    private static void moonMoth() {
        house("a moth", 6000, (w, p) -> {
            MoonMothEntity m = QuietMore.MOON_MOTH.create(w);
            m.refreshPositionAndAngles(b.getX() + 0.5, b.getY(), b.getZ() + 9.5, 180.0F, 0.0F);
            m.hatches(p.getUuid());
            w.spawnEntity(m);
        });
        look(2.6, 1.7, 12.6, 0.0, 0.4, 9.5, 130, "q4_moth_by_day");
        server("night", 60, p -> p.getServerWorld().setTimeOfDay(p.getServerWorld().getTimeOfDay() / 24000L * 24000L + 15200L));
        ride();
    }

    private static void ride() {
        server("whose it is", 1, p -> {
            List<MoonMothEntity> all = p.getServerWorld().getEntitiesByClass(MoonMothEntity.class, new Box(b).expand(40.0), e -> true);
            who[0] = all.isEmpty() ? null : all.get(0);
            if (who[0] != null) {
                who[0].refreshPositionAndAngles(b.getX() + 0.5, b.getY() + 6.0, b.getZ() + 12.5, 0.0F, 0.0F);
            }
        });
        for (int k = 0; k < 3; k++) {
            thief(2.4, 1.0, 2.2, "q4_moth_flies_" + k, 9);
        }
        server("up on it", 6, p -> {
            p.getAbilities().flying = false;
            p.getAbilities().allowFlying = false;
            p.sendAbilitiesUpdate();
            p.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            p.teleport(p.getServerWorld(), who[0].getX(), who[0].getY(), who[0].getZ() + 0.6, 0.0F, -22.0F);
            who[0].interact(p, Hand.MAIN_HAND);
        });
        step("from without", c -> {
            c.options.setPerspective(Perspective.THIRD_PERSON_BACK);
            c.options.forwardKey.setPressed(true);
        }, null, 0, 14, "q4_moth_ridden_a");
        shot("q4_moth_ridden_b", 7);
        step("from before", c -> c.options.setPerspective(Perspective.THIRD_PERSON_FRONT), null, 0, 7, "q4_moth_ridden_front");
        step("out of one's own eyes", c -> c.options.setPerspective(Perspective.FIRST_PERSON), null, 0, 10, "q4_moth_ridden_eyes");
        // (longer than the game lets anybody hang in the air: whoever is still there then has not been sent away)
        step("on and on", c -> { }, null, 0, 110, null);
        server("is one still there", 1, p -> Dreamrift.LOG.info("WAKINGSHOT " + (p.getVehicle() == who[0] ? "still on it" : "NOT on it any more") + ", at " + p.getPos()));
        step("enough", c -> c.options.forwardKey.setPressed(false), null, 0, 4, null);
        server("away", 4, p -> {
            p.stopRiding();
            who[0].discard();
        });
    }

    // ------------------------------------------------------------------------------------------------ oneself

    private static void self() {
        house("oneself", 15200, (w, p) -> {
            w.setBlockState(chair, Blocks.AIR.getDefaultState());
            BlockPos head = b.add(0, 0, -3);
            chair = DevHouses.bed(w, head);
            ((ChairBlock.Kept)w.getBlockEntity(chair)).owner = p.getUuid();
            p.setSpawnPoint(w.getRegistryKey(), head, 0.0F, true, false);
        });
        watch(95.0F);
        see(1.8, 2.0, 2.6, 0.0, 0.6, 0.6, 14, "q4_self");
        see(0.0, 2.3, 1.1, 0.0, 0.6, 0.2, 6, "q4_self_above");
        server("a thought of one's own", 30, p -> {
            com.windykindy49.dreamrift.quiet.entity.ThoughtEntity t = (com.windykindy49.dreamrift.quiet.entity.ThoughtEntity)by(Hours.Who.THOUGHT, 2.0, 2.0);
            t.size(1.2);
            Mind.of(t).hold(600);
            who[0] = t;
            p.addExperienceLevels(17);
        });
        for (int k = 0; k < 4; k++) {
            see(2.4, 1.6, 4.6, 2.0, 0.7, 2.0, 24, "q4_self_thinks_" + k);
        }
        server("it strikes six, and there is no morning", 4, p -> {
            who[0].discard();
            duty.ticks = duty.start(duty.hours) + 2;
            duty.dawns();
        });
        see(0.0, 14.0, -6.0, 0.0, 19.0, 4.0, 40, "q4_self_at_six");
        see(-14.0, 11.0, 0.0, 6.0, 9.0, 0.0, 90, "q4_self_later");
        server("awake", 1, p -> duty.end(false));
        step("back on the chair", c -> { }, () -> !DevQuietShots.in(DevQuietShots.me()), 400, 30, null);
        server("done", 10, p -> {
            Duty.stop();
            p.setSpawnPoint(net.minecraft.world.World.OVERWORLD, null, 0.0F, false, false);
        });
    }

    // ------------------------------------------------------------------------------------------------ the flags, and the book

    private static void sets(ServerPlayerEntity p, Block what, BlockPos at) {
        p.setStackInHand(Hand.MAIN_HAND, new ItemStack(what));
        ((BlockItem)what.asItem()).place(new ItemPlacementContext(p, Hand.MAIN_HAND, p.getMainHandStack(), new BlockHitResult(Vec3d.ofBottomCenter(at), Direction.UP, at.down(), false)));
    }

    private static void flags() {
        house("those who have stood guard", 13400, (w, p) -> {
            w.setBlockState(b.add(5, 0, 8), Blocks.LANTERN.getDefaultState());
            w.setBlockState(b.add(-5, 0, 8), Blocks.LANTERN.getDefaultState());
            place(p, Vec3d.ofBottomCenter(b).add(0.0, 1.7, 12.0), Vec3d.ofBottomCenter(b).add(0.0, 0.5, 8.0));
            Block owl = Registries.BLOCK.get(Dreamrift.id("stone_owl"));
            sets(p, owl, b.add(-4, 0, 8));
        });
        server("three nights", 6, p -> {
            Set<java.util.UUID> me = Set.of(p.getUuid());
            ServerWorld w = p.getServerWorld();
            for (int n = 0; n < Stripes.THIRD - Stripes.SECOND; n++) {
                Stripes.served(w, b.add(0, 0, 8), me);
            }
            sets(p, QuietThings.THROWER, b.add(-1, 0, 8));
            for (int n = 0; n < Stripes.SECOND - Stripes.FIRST; n++) {
                Stripes.served(w, b.add(0, 0, 8), me);
            }
            sets(p, QuietThings.SINGER, b.add(2, 0, 8));
            for (int n = 0; n < Stripes.FIRST; n++) {
                Stripes.served(w, b.add(0, 0, 8), me);
            }
            p.getInventory().clear();
        });
        look(0.0, 1.6, 12.4, -0.6, 0.4, 8.0, 50, "q4_flags");
        look(-3.4, 1.0, 10.0, -4.0, 0.3, 8.0, 10, "q4_flag_three");
        server("with blue", 30, p -> {
            p.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.BLUE_DYE));
            net.fabricmc.fabric.api.event.player.UseBlockCallback.EVENT.invoker().interact(p, p.getServerWorld(), Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(b.add(-4, 0, 8)), Direction.UP, b.add(-4, 0, 8), false));
        });
        shot("q4_flag_blue", 6);
        server("with red", 30, p -> {
            p.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.RED_DYE));
            net.fabricmc.fabric.api.event.player.UseBlockCallback.EVENT.invoker().interact(p, p.getServerWorld(), Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(b.add(-4, 0, 8)), Direction.UP, b.add(-4, 0, 8), false));
        });
        shot("q4_flag_red", 6);
    }

    private static void logbook() {
        server("nights to tell of", 4, p -> {
            String[] names = {"Dreamer", "Anna", "Old Tom", "Kit"};
            for (int n = 0; n < 23; n++) {
                Set<String> there = new LinkedHashSet<>(List.of(names[n % 4], names[(n * 3 + 1) % 4]));
                int kind = n % 14;
                Text whose = kind == WardEntity.SELF ? Text.literal(names[n % 4]) : kind == WardEntity.GOLEM ? EntityType.IRON_GOLEM.getName() : kind == WardEntity.WARDEN ? EntityType.WARDEN.getName() : EntityType.VILLAGER.getName();
                Logbook.writes(p.getServer(), kind, whose, there, kind == WardEntity.BABY ? 5 : kind == WardEntity.SELF ? 8 + n : n % 5 == 3 ? 4 : 8, n % 4, n % 5 != 3, kind == WardEntity.SELF ? 0 : n % 3);
            }
            for (int n = 0; n < 4; n++) {
                Logbook.writes(p.getServer(), WardEntity.SELF, Text.literal(names[n]), Set.of(names[n]), 11 + n * 5, 2, true, 0);
            }
            p.getInventory().setStack(p.getInventory().selectedSlot, new ItemStack(QuietGear.LOGBOOK));
        });
        shot("q4_logbook_in_hand", 14);
        server("it is opened", 12, Logbook::shows);
        shot("q4_logbook", 6);
        step("the leaf is turned", c -> press(c, org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT), null, 0, 6, "q4_logbook_next");
        step("the other ribbon", c -> {
            if (c.currentScreen != null) {
                int w = c.currentScreen.width, h = c.currentScreen.height;
                c.currentScreen.mouseClicked((w - 292) / 2.0 + 292 - 58 + 20 + 6, (h - 184) / 2.0 + 184 + 8, 0);
            }
        }, null, 0, 6, "q4_logbook_longest");
        step("shut", c -> c.setScreen(null), null, 0, 6, null);
    }

    private static void press(MinecraftClient c, int key) {
        if (c.currentScreen != null) {
            c.currentScreen.keyPressed(key, 0, 0);
        }
    }
}
