package com.windykindy49.dreamrift.quiet;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.until;
import static com.windykindy49.dreamrift.quiet.DevQuiet.in;
import static com.windykindy49.dreamrift.quiet.DevQuiet.note;
import static com.windykindy49.dreamrift.quiet.DevQuiet.ow;
import static com.windykindy49.dreamrift.quiet.DevQuiet.sit;

import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.quiet.block.ChairBlock;
import com.windykindy49.dreamrift.quiet.entity.AlarmEntity;
import com.windykindy49.dreamrift.quiet.entity.CreakEntity;
import com.windykindy49.dreamrift.quiet.entity.DraughtEntity;
import com.windykindy49.dreamrift.quiet.entity.MothEntity;
import com.windykindy49.dreamrift.quiet.entity.RushCatEntity;
import com.windykindy49.dreamrift.quiet.entity.ShadowEntity;
import com.windykindy49.dreamrift.quiet.entity.SnailEntity;
import com.windykindy49.dreamrift.quiet.entity.ThoughtEntity;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.block.Blocks;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.village.VillagerProfession;

/**
 * No check, but a look at how hard it is (qb, and only when asked for by -Ddreamrift.quiet.bot=...): somebody of middling skill keeps a whole night. They go for whoever is nearest to the bed, need a moment to notice
 * them, miss one blow in four, and rock the bed when there is nothing else to do. They have no guards. Told is how deep the sleep was at the end of every hour.
 * child, man, candle, egg, garden, and of the second part golem, warden, forge, sack, cocoon; five and self go on after six for as long as it holds.
 */
final class DevQuietBot {
    private static final Map<UUID, Integer> NOTICED = new HashMap<>();
    private static BlockPos b, chair;
    private static ServerPlayerEntity p;
    private static Duty duty;
    private static int blow, hour, falls;
    private static boolean there;
    private static float least;
    private static StringBuilder told;

    private DevQuietBot() {
    }

    static void script(MinecraftServer server, String how) {
        int n = 0;
        for (String one : how.split("\\+")) {
            boolean child = one.startsWith("child");
            float skill = one.endsWith("low") ? 0.5F : one.endsWith("high") ? 0.95F : 0.75F;
            night(server, one, child, skill, new BlockPos(4300, 150, 600 + 160 * n++));
        }
    }

    private static void night(MinecraftServer server, String name, boolean child, float skill, BlockPos at) {
        after(2, () -> {
            DevSelfTest.night();
            Duty.EVENING = Duty.EVENING_CRADLE = 80;
            b = at;
            DevHouses.hold(ow, b, true);
            DevHouses.land(ow, b, 33);
            boolean candle = name.startsWith("candle"), egg = name.startsWith("egg"), garden = name.startsWith("garden"), more = name.matches("(golem|warden|forge|sack|cocoon).*"), self = name.startsWith("self");
            if (!garden) {
                DevHouses.room(ow, b, true);
            }
            if (more) {
                chair = b.add(1, 0, -2);
            } else if (candle || egg) {
                // (what one watches stands where the bed would stand)
                ow.setBlockState(b.add(-1, 0, -2), candle ? Blocks.CANDLE.getDefaultState().with(Properties.LIT, true) : QuietThings.EGG.getDefaultState());
                chair = b.add(1, 0, -2);
                if (egg) {
                    ow.setBlockState(b.add(-2, 0, -2), Blocks.LANTERN.getDefaultState());
                }
            } else if (garden) {
                for (int x = -2; x <= 2; x++) {
                    for (int z = -1; z <= 2; z++) {
                        BlockPos q = b.add(x, 0, z);
                        ow.setBlockState(q.down(), z == 1 ? Blocks.WATER.getDefaultState() : Blocks.FARMLAND.getDefaultState().with(net.minecraft.block.FarmlandBlock.MOISTURE, 7));
                        if (z != 1) {
                            ow.setBlockState(q, Blocks.WHEAT.getDefaultState().with(net.minecraft.block.CropBlock.AGE, 4), 2);
                        }
                    }
                }
                chair = b.add(0, 0, -3);
            } else {
                chair = DevHouses.bed(ow, b.add(-1, 0, -2));
            }
            p = DevQuiet.guest(server, "Bot" + b.getZ(), b);
            ow.setBlockState(chair, QuietThings.CHAIR.getDefaultState().with(ChairBlock.FACING, Direction.WEST));
            ((ChairBlock.Kept)ow.getBlockEntity(chair)).owner = p.getUuid();
            Quiet.data(DreamerState.of(p)).putInt(Quiet.CRADLES, 1);
            DreamerState.of(p).bump(com.windykindy49.dreamrift.item.MidnightItems.WINS, 1);
            DreamerState.of(p).bump(com.windykindy49.dreamrift.plane.Nest.WINS, 1);
            DreamerState.of(p).bump(Quiet.WATCHES, Quiet.OLD_HAND);
            if (more) {
                second(name, b.add(-1, 0, -2));
            } else if (self) {
                p.setSpawnPoint(ow.getRegistryKey(), b.add(-1, 0, -2), 0.0F, true, false);
            } else if (!candle && !egg && !garden) {
                DevHouses.sleeper(ow, b.add(-1, 0, -2), child, VillagerProfession.FARMER);
            }
            NOTICED.clear();
            told = new StringBuilder();
        });
        after(3, () -> sit(p, chair));
        until(name + ": nods off", 3000, () -> in(p));
        after(3, () -> {
            duty = Duty.of(p.getUuid());
            p.stopRiding();
            hour = -1;
            falls = 0;
            there = true;
            least = 1.0F;
        });
        boolean on = name.startsWith("self") || name.startsWith("five");
        until(name + ": till the morning", on ? 120000 : 24000, () -> {
            if (on && duty.phase == Duty.RUNS && !duty.won && duty.ticks >= duty.start(duty.hours) - 2) {
                duty.dawns();
            }
            if (duty.cock != null) {
                // (he is another matter)
                duty.cock.discard();
            }
            if (duty.phase == Duty.RUNS && duty.asksNow() && in(p)) {
                // (yes, and yes, and yes)
                com.windykindy49.dreamrift.quiet.entity.SeatEntity seat = com.windykindy49.dreamrift.quiet.entity.SeatEntity.at(duty.world, duty.island.dreamt(chair), 0.0F);
                seat.spent = true;
                p.startRiding(seat, true);
                return false;
            }
            if (duty.phase == Duty.RUNS && p.hasVehicle() && in(p)) {
                p.stopRiding();
            }
            if (duty.phase == Duty.RUNS) {
                // (struck down they are on their chair for ten seconds, and nod off again)
                if (in(p)) {
                    if (!there) {
                        p.stopRiding();
                    }
                    plays(skill, child);
                } else if (there) {
                    falls++;
                }
                there = in(p);
                least = Math.min(least, duty.ward.left());
                if (duty.hour() != hour) {
                    hour = duty.hour();
                    told.append(' ').append(hour).append('=').append(Math.round(duty.ward.left() * 100.0F));
                }
            }
            return duty.phase != Duty.RUNS || !on && duty.ticks >= duty.start(duty.hours) - 2;
        });
        after(1, () -> {
            note("BOT " + name + ": " + (on ? "till " + duty.lasted() + " hours, " + duty.more + " more" : duty.phase == Duty.RUNS || duty.well ? "kept" : "LOST at " + hour) + ", least " + Math.round(least * 100.0F) + ", struck down " + falls + ", by the hour" + told);
            if (duty.phase != Duty.OVER) {
                duty.over();
            }
        });
        after(20, () -> { });
    }

    /** What is watched over in the second part. */
    private static void second(String name, BlockPos at) {
        if (name.startsWith("golem")) {
            net.minecraft.entity.passive.IronGolemEntity g = net.minecraft.entity.EntityType.IRON_GOLEM.create(ow);
            g.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0.0F, 0.0F);
            ow.spawnEntity(g);
            g.setOnGround(true);
        } else if (name.startsWith("sack")) {
            com.windykindy49.dreamrift.entity.SandmanEntity m = com.windykindy49.dreamrift.registry.ModEntities.SANDMAN.create(ow);
            m.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0.0F, 0.0F);
            ow.spawnEntity(m);
            m.setOnGround(true);
        } else if (name.startsWith("warden")) {
            ow.setBlockState(at, Blocks.SCULK_SHRIEKER.getDefaultState().with(net.minecraft.block.SculkShriekerBlock.CAN_SUMMON, true));
        } else if (name.startsWith("cocoon")) {
            ow.setBlockState(at, QuietMore.COCOON.getDefaultState());
        } else {
            ow.setBlockState(at, com.windykindy49.dreamrift.registry.ModBlocks.ONIRIC_FORGE.getDefaultState());
            com.windykindy49.dreamrift.forge.ForgeBlock.Entity f = (com.windykindy49.dreamrift.forge.ForgeBlock.Entity)ow.getBlockEntity(at);
            f.owner = p.getUuid();
            ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
            com.windykindy49.dreamrift.forge.Forge.open(sword, 1);
            com.windykindy49.dreamrift.forge.Forge.Combo easy = com.windykindy49.dreamrift.forge.Forge.combos().stream().filter(c -> !c.big() && c.essence().isEmpty() && c.vial() == 0 && c.catalysts().size() == 1
                && com.windykindy49.dreamrift.forge.Forge.fits(c.target(), sword)).findFirst().orElseThrow();
            f.setStack(com.windykindy49.dreamrift.forge.ForgeBlock.THING, sword);
            f.setStack(com.windykindy49.dreamrift.forge.ForgeBlock.CRYSTAL, new ItemStack(com.windykindy49.dreamrift.registry.ModItems.MATURE_ONIRITE));
            f.setStack(com.windykindy49.dreamrift.forge.ForgeBlock.FIRST, easy.catalysts().get(0).getMatchingStacks()[0].copyWithCount(1));
        }
    }

    /** Whether something lies about that has been carried off: then they are on their way to it, or with it on their way back. */
    private static boolean fetches(Vec3d head) {
        for (net.minecraft.entity.ItemEntity e : duty.world.getEntitiesByClass(net.minecraft.entity.ItemEntity.class, new net.minecraft.util.math.Box(duty.island.here).expand(16.0), e -> e.getStack().isOf(QuietMore.EMBER) || e.getStack().isOf(QuietMore.SPOONFUL))) {
            Vec3d here = p.getPos(), off = new Vec3d(e.getX() - here.x, 0.0, e.getZ() - here.z);
            if (off.length() < 1.2) {
                p.getInventory().insertStack(e.getStack().copy());
                e.discard();
            } else {
                Vec3d on = here.add(off.normalize().multiply(0.22));
                p.refreshPositionAndAngles(on.x, duty.island.here.getY(), on.z, p.getYaw(), 10.0F);
            }
            return true;
        }
        return false;
    }

    private static void plays(float skill, boolean child) {
        if (duty.ward.up()) {
            // (where they are, and not a step)
            return;
        }
        Vec3d head = duty.head();
        MobEntity who = null;
        double least = 1.0E9;
        for (MobEntity e : duty.foes.values()) {
            double far = e.getPos().distanceTo(head);
            if (!e.isAlive() || far > 11.0) {
                continue;
            }
            int seen = NOTICED.merge(e.getUuid(), 1, Integer::sum);
            // (what cannot be seen takes longer to find)
            if (seen < (e instanceof CreakEntity c && !c.seen() ? 90 : 14)) {
                continue;
            }
            double score = far + 0.4 * e.getPos().distanceTo(p.getPos()) - (e instanceof NightComer && e instanceof com.windykindy49.dreamrift.guard.Comer c && c.there() ? 7.0 : 0.0) + (e instanceof RushCatEntity ? 20.0 : 0.0)
                - (e instanceof com.windykindy49.dreamrift.quiet.entity.ThiefEntity t && t.laden() ? 6.0 : 0.0);
            if (score < least) {
                least = score;
                who = e;
            }
        }
        if (who == null && fetches(head)) {
            return;
        }
        Vec3d to = who != null ? who.getPos() : head.add(1.3, 0.0, 0.6), here = p.getPos(), off = new Vec3d(to.x - here.x, 0.0, to.z - here.z);
        double far = off.length(), near = who == null ? 0.2 : 1.8;
        Vec3d on = far > near ? here.add(off.multiply(Math.min(0.22, far - near) / far)) : here;
        float yaw = (float)(MathHelper.atan2(to.z - on.z, to.x - on.x) * 57.2957795) - 90.0F;
        p.refreshPositionAndAngles(on.x, duty.island.here.getY(), on.z, yaw, 10.0F);
        p.setVelocity(Vec3d.ZERO);
        blow--;
        if (who == null) {
            p.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            if (far <= 0.4 && duty.ticks % 5 == 0) {
                duty.tends(p);
            }
            return;
        }
        if (who.getPos().distanceTo(on) > 3.2 || blow > 0) {
            if (who instanceof ShadowEntity) {
                p.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.TORCH));
            }
            return;
        }
        boolean hits = p.getRandom().nextFloat() < skill;
        if (who instanceof ShadowEntity) {
            p.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.TORCH));
        } else if (who instanceof ThoughtEntity t) {
            p.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            t.interactMob(p, Hand.MAIN_HAND);
            blow = 4;
        } else if (who instanceof RushCatEntity cat) {
            cat.interactMob(p, Hand.MAIN_HAND);
            blow = 16;
        } else if (child || who instanceof DraughtEntity || who instanceof AlarmEntity || who instanceof MothEntity m && m.state() != MothEntity.LIES || who instanceof SnailEntity n && n.state() != SnailEntity.LIES || who instanceof com.windykindy49.dreamrift.quiet.entity.MagpieEntity) {
            p.setStackInHand(Hand.MAIN_HAND, new ItemStack(QuietThings.PILLOW));
            if (who instanceof AlarmEntity a && a.state() == AlarmEntity.OVER) {
                a.interactMob(p, Hand.MAIN_HAND);
            } else if (hits) {
                PillowItem.lands(p.getServerWorld(), p, p, who, who.getPos().subtract(on).multiply(1.0, 0.0, 1.0).normalize(), 1.0F);
            }
            blow = 13;
        } else {
            p.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
            if (hits) {
                who.damage(p.getDamageSources().playerAttack(p), 6.0F);
            }
            blow = 13;
        }
    }
}
