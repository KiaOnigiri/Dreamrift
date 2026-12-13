package com.windykindy49.dreamrift;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.countItem;
import static com.windykindy49.dreamrift.DevSelfTest.d;

import com.windykindy49.dreamrift.core.Companions;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.Rules;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.entity.CompanionEntity;
import com.windykindy49.dreamrift.entity.DreamFireflyEntity;
import com.windykindy49.dreamrift.plane.Nights;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModTags;
import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/**
 * The checks of the companions: feeding a wild creature in three sleeps running, what breaks the count, the one companion and the
 * collar that makes a second one take its place, scattering and coming back, and what each of the four does in a dream and awake.
 */
final class DevSelfTest5j {
    private static ServerPlayerEntity p;
    private static ServerWorld ow, dreams;
    private static int Y;
    private static BlockPos lode;
    private static ZombieEntity zombie;
    private static boolean ok, caughtOnce;

    private DevSelfTest5j() {
    }

    private static void hold(ItemStack stack) {
        p.setStackInHand(Hand.MAIN_HAND, stack);
    }

    private static void nextSleep(int by) {
        d().bump("sleeps_begun", by);
    }

    private static CompanionEntity wild(ServerWorld world, int kind) {
        return Companions.wildOne(world, kind, p.getPos().add(1.5, 0.4, 0.5), 0);
    }

    private static void become(int kind, boolean collared) {
        d().memory.putString("companion", Companions.KINDS[kind]);
        d().memory.putBoolean("companion_collared", collared);
        d().memory.putBoolean("companion_away", false);
    }

    static void script(MinecraftServer server) {
        final NbtList[] put = new NbtList[1];
        after(5, () -> {
            p = DevSelfTest.p;
            ow = DevSelfTest.ow;
            Y = DevSelfTest.Y;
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
            d.known.removeIf(k -> k.startsWith("tamed.") || k.startsWith("star."));
            d.known.remove("entry.companions");
            d.counters.keySet().removeIf(k -> List.of("companions_tamed", "collars_put", "sheep_shorn", "calf_catches", "calf_ferries").contains(k));
            Companions.reset(server);
            put[0] = p.getInventory().writeNbt(new NbtList());
            p.getInventory().clear();
            ok = true;

            check("the book has a page for companions, the collar is made of ripe onirite and dream thread, and it goes with its owner between waking and dreams",
                Sonnik.ENTRIES.contains("companions") && server.getRecipeManager().get(Dreamrift.id("companion_collar")).isPresent() && new ItemStack(ModItems.COMPANION_COLLAR).isIn(ModTags.CROSSES_LAYERS));
            check("one who has tamed nothing has no companion", Companions.kind(d) < 0 && !Companions.collared(d) && Companions.with(p) == null);
            // awake, a wild one takes nothing
            CompanionEntity early = wild(ow, CompanionEntity.SHEEP);
            hold(new ItemStack(ModItems.DREAM, 4));
            check("a creature of the plane is fed in a dream, not awake", Companions.feed(p, CompanionEntity.SHEEP, early) == 0 && p.getMainHandStack().getCount() == 4);
            early.discard();
            p.getInventory().clear();
            p.teleport(ow, DevSelfTest.home.getX() + 0.5, Y, DevSelfTest.home.getZ() + 0.5, 0.0F, 0.0F);
            SleepManager.fallAsleep(p, false);
        });
        after(10, () -> {
            // ---- feeding: once a sleep, three sleeps running
            Dreamer d = d();
            p.getInventory().clear();
            CompanionEntity sheep = wild(dreams, CompanionEntity.SHEEP);
            hold(new ItemStack(ModItems.DREAM, 8));
            boolean wildOne = sheep.isWild() && sheep.getKind() == CompanionEntity.SHEEP && !sheep.isSpark();
            int first = Companions.feed(p, CompanionEntity.SHEEP, sheep), again = Companions.feed(p, CompanionEntity.SHEEP, sheep);
            boolean onceASleep = first == 1 && again == 0 && p.getMainHandStack().getCount() == 7 && Companions.fed(d, CompanionEntity.SHEEP) == 1;
            nextSleep(1);
            int second = Companions.feed(p, CompanionEntity.SHEEP, sheep);
            nextSleep(2);
            boolean cold = Companions.fed(d, CompanionEntity.SHEEP) == 0;
            int broken = Companions.feed(p, CompanionEntity.SHEEP, sheep);
            check("a wild creature takes one dream a sleep; a sleep missed, and the count begins again", wildOne && onceASleep && second == 2 && cold && broken == 1 && !Companions.tamed(d, CompanionEntity.SHEEP));
            nextSleep(1);
            int two = Companions.feed(p, CompanionEntity.SHEEP, sheep);
            nextSleep(1);
            int three = sheep.interact(p, Hand.MAIN_HAND).isAccepted() ? Companions.FEEDS : 0;
            check("fed in three sleeps running it binds itself: it is the companion, without a collar yet, and the wild one is gone", two == 2 && three == 3 && Companions.tamed(d, CompanionEntity.SHEEP)
                && Companions.kind(d) == CompanionEntity.SHEEP && !Companions.collared(d) && sheep.isRemoved() && d.count("companions_tamed") == 1 && p.getMainHandStack().getCount() == 3
                && Sonnik.knows(d, "companions"));
            // a lode for the sheep to find
            lode = p.getBlockPos().add(9, 0, 0);
            dreams.setBlockState(lode.down(), Blocks.STONE.getDefaultState());
            dreams.setBlockState(lode, ModBlocks.DREAM_LODE.getDefaultState());
        });
        after(60, () -> {
            CompanionEntity with = Companions.with(p);
            check("in a dream the companion keeps by its owner", with != null && with.getKind() == CompanionEntity.SHEEP && p.getUuid().equals(with.getOwner()) && !with.isSpark()
                && !with.isCollared() && with.getWorld() == p.getWorld());
            if (with == null) {
                ok = false;
                return;
            }
            Vec3d off = with.getPos().subtract(p.getPos());
            Dreamrift.LOG.info("SELFTEST note: the sheep is " + off + " from its owner, the lode at " + lode.subtract(p.getBlockPos()));
            check("the cloud sheep goes out ahead towards a lode of dreams", off.x > 2.0 && Math.abs(off.z) < 2.5);
            dreams.setBlockState(lode, Blocks.AIR.getDefaultState());
            dreams.setBlockState(lode.down(), Blocks.AIR.getDefaultState());
            // ---- shearing
            hold(new ItemStack(Items.SHEARS));
            boolean shorn = with.interact(p, Hand.MAIN_HAND).isAccepted() && with.isShorn();
            int wool = 0;
            for (ItemEntity e : dreams.getEntitiesByClass(ItemEntity.class, new Box(with.getBlockPos()).expand(3.0), e -> e.getStack().isOf(ModItems.CLOUD_WOOL))) {
                wool += e.getStack().getCount();
                e.discard();
            }
            boolean twice = with.interact(p, Hand.MAIN_HAND).isAccepted();
            Companions.onFullSleep(p, d());
            check("the cloud sheep is shorn for cloud wool once between two full sleeps", shorn && wool >= 1 && wool <= 2 && !twice && !d().memory.getBoolean("sheep_shorn") && p.getMainHandStack().getDamage() == 1);
            // ---- struck, it scatters
            boolean spared = !with.damage(dreams.getDamageSources().playerAttack(p), 1.0F) && with.isAlive();
            boolean hit = with.damage(dreams.getDamageSources().magic(), 1.0F);
            check("its owner's hand does it no harm; struck by anything else, the companion scatters: it is gone and its owner is without it", spared && hit && with.isRemoved()
                && Companions.away(d()) && Companions.with(p) == null);
        });
        after(20, () -> {
            if (!ok) {
                return;
            }
            boolean gone = Companions.with(p) == null;
            Companions.onFullSleep(p, d());
            check("it stays away until a full sleep has been slept", gone && !Companions.away(d()));
            // ---- a second creature binds itself: the first is still the companion
            p.getInventory().clear();
            DreamFireflyEntity firefly = ModEntities.DREAM_FIREFLY.create(dreams);
            firefly.refreshPositionAndAngles(p.getX() + 1.0, p.getY() + 1.0, p.getZ(), 0.0F, 0.0F);
            dreams.spawnEntity(firefly);
            hold(new ItemStack(ModItems.DREAM, 3));
            nextSleep(1);
            boolean took = firefly.interact(p, Hand.MAIN_HAND).isAccepted() && Companions.fed(d(), CompanionEntity.FIREFLY) == 1;
            nextSleep(1);
            Companions.feed(p, CompanionEntity.FIREFLY, firefly);
            nextSleep(1);
            int bound = Companions.feed(p, CompanionEntity.FIREFLY, firefly);
            check("a firefly of dreams takes a dream too; bound when there is a companion already, it does not take that one's place", took && bound == 3
                && Companions.tamed(d(), CompanionEntity.FIREFLY) && Companions.kind(d()) == CompanionEntity.SHEEP && firefly.isAlive());
            firefly.discard();
        });
        after(20, () -> {
            if (!ok) {
                return;
            }
            // ---- the collar
            CompanionEntity with = Companions.with(p);
            check("after a full sleep the companion is back", with != null && with.getKind() == CompanionEntity.SHEEP);
            if (with == null) {
                ok = false;
                return;
            }
            p.getInventory().clear();
            CompanionEntity calf = wild(dreams, CompanionEntity.CALF);
            hold(new ItemStack(ModItems.COMPANION_COLLAR));
            boolean refused = !calf.interact(p, Hand.MAIN_HAND).isAccepted() && p.getMainHandStack().getCount() == 1;
            calf.discard();
            boolean put1 = with.interact(p, Hand.MAIN_HAND).isAccepted();
            boolean on = put1 && Companions.collared(d()) && with.isCollared() && p.getMainHandStack().isEmpty() && with.isAlive();
            hold(new ItemStack(ModItems.COMPANION_COLLAR));
            boolean already = !with.interact(p, Hand.MAIN_HAND).isAccepted() && p.getMainHandStack().getCount() == 1;
            check("a collar does not go on a creature that has not bound itself; on the companion it goes once", refused && on && already);
            CompanionEntity other = wild(dreams, CompanionEntity.FIREFLY);
            boolean second = other.interact(p, Hand.MAIN_HAND).isAccepted();
            check("a collar on a second bound creature makes it the companion and lets the first go", second && Companions.kind(d()) == CompanionEntity.FIREFLY && Companions.collared(d())
                && other.isRemoved() && with.isRemoved() && d().count("collars_put") == 2 && Companions.tamed(d(), CompanionEntity.SHEEP));
            // ---- a nightmareling waits after a nightmare is untied
            boolean notYet = !Companions.nightmarelingDue(d());
            Companions.onNightmareSolved(d());
            check("after a nightmare is untied a nightmareling is due in one's own dream", notYet && Companions.nightmarelingDue(d()));
        });
        after(115, () -> {
            if (!ok) {
                return;
            }
            CompanionEntity with = Companions.with(p);
            check("the new companion is by its owner, wearing its collar", with != null && with.getKind() == CompanionEntity.FIREFLY && with.isCollared());
            BlockPos o = DreamWorld.origin(d().plot);
            List<CompanionEntity> waiting = dreams.getEntitiesByClass(CompanionEntity.class, new Box(o).expand(10.0), e -> e.isWild() && e.getKind() == CompanionEntity.NIGHTMARELING);
            check("the nightmareling waits by the bed of the dream, one of it", waiting.size() == 1);
            waiting.forEach(e -> e.discard());
            nextSleep(3);
            check("left unfed for two sleeps, it waits no longer", !Companions.nightmarelingDue(d()));
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
        });
        after(10, () -> {
            if (!ok) {
                return;
            }
            // ---- awake, by night: the firefly gives light
            p.clearStatusEffects();
            p.teleport(ow, DevSelfTest.home.getX() + 6.5, Y, DevSelfTest.home.getZ() + 6.5, 0.0F, 0.0F);
            DevSelfTest.night();
        });
        after(30, () -> {
            if (!ok) {
                return;
            }
            CompanionEntity with = Companions.with(p);
            boolean there = with != null && with.getWorld() == ow && !with.isSpark() && with.getKind() == CompanionEntity.FIREFLY;
            boolean lit = there && ow.getBlockState(with.getBlockPos()).isOf(Blocks.LIGHT);
            check("with a collar the companion follows into the waking world by night, and the firefly gives light where it hangs", there && lit && Companions.night(server));
            DevSelfTest.day();
        });
        after(30, () -> {
            if (!ok) {
                return;
            }
            CompanionEntity with = Companions.with(p);
            int lights = 0;
            for (BlockPos pos : BlockPos.iterate(p.getBlockPos().add(-6, -3, -6), p.getBlockPos().add(6, 5, 6))) {
                lights += ow.getBlockState(pos).isOf(Blocks.LIGHT) ? 1 : 0;
            }
            check("by day it is a spark at the shoulder and gives no light", with != null && with.isSpark() && lights == 0 && with.squaredDistanceTo(p) < 9.0);
            // ---- the calf catches its owner, once a night
            become(CompanionEntity.CALF, true);
            DevSelfTest.night();
        });
        after(20, () -> {
            if (!ok) {
                return;
            }
            CompanionEntity with = Companions.with(p);
            check("the calf hangs over its owner's head", with != null && with.getKind() == CompanionEntity.CALF && with.getY() > p.getY() + 2.0);
            p.fallDistance = 7.0F;
            p.setOnGround(false);
        });
        after(5, () -> {
            if (!ok) {
                return;
            }
            caughtOnce = p.fallDistance == 0.0F && p.hasStatusEffect(StatusEffects.SLOW_FALLING) && d().count("calf_catches") == 1;
            p.removeStatusEffect(StatusEffects.SLOW_FALLING);
            p.fallDistance = 7.0F;
        });
        after(5, () -> {
            if (!ok) {
                return;
            }
            boolean once = p.fallDistance == 7.0F && !p.hasStatusEffect(StatusEffects.SLOW_FALLING) && d().count("calf_catches") == 1;
            check("the calf gets under its falling owner once a night, and not a second time", caughtOnce && once);
            p.fallDistance = 0.0F;
            p.setOnGround(true);
            // ---- the sheep and noise
            become(CompanionEntity.SHEEP, true);
            boolean muffled = Companions.muffles(server, p.getUuid());
            d().memory.putBoolean("companion_away", true);
            boolean notAway = !Companions.muffles(server, p.getUuid());
            become(CompanionEntity.SHEEP, false);
            boolean notBare = !Companions.muffles(server, p.getUuid());
            check("a cloud sheep in a collar takes the noise off its sleeping owner by night; not when it is scattered, not without a collar", muffled && notAway && notBare);
            // ---- weak foes keep off from the nightmareling
            become(CompanionEntity.NIGHTMARELING, true);
            zombie = EntityType.ZOMBIE.create(ow);
            zombie.refreshPositionAndAngles(p.getX() + 3.0, p.getY(), p.getZ(), 0.0F, 0.0F);
            zombie.setPersistent();
            ow.spawnEntity(zombie);
            zombie.setTarget(p);
        });
        after(60, () -> {
            if (!ok || zombie == null) {
                return;
            }
            double far = Math.sqrt(zombie.squaredDistanceTo(p));
            Dreamrift.LOG.info("SELFTEST note: the zombie is " + far + " from the one with the nightmareling, target " + zombie.getTarget());
            check("a weak foe keeps off from one who has a nightmareling by them", zombie.isAlive() && far > 4.5);
            zombie.discard();
            become(CompanionEntity.NIGHTMARELING, false);
        });
        after(15, () -> {
            check("without its collar a companion does not come into the waking world", Companions.with(p) == null);
            // tidying up
            Companions.reset(server);
            d().memory = new NbtCompound();
            d().known.removeIf(k -> k.startsWith("tamed."));
            p.getInventory().clear();
            p.getInventory().readNbt(put[0]);
            p.clearStatusEffects();
            p.setHealth(20.0F);
            d().badDream = false;
            d().earned.clear();
            p.teleport(ow, DevSelfTest.home.getX() + 0.5, Y, DevSelfTest.home.getZ() + 0.5, 0.0F, 0.0F);
            DevSelfTest.day();
        });
    }
}
