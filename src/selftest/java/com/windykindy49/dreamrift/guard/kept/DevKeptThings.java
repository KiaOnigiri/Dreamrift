package com.windykindy49.dreamrift.guard.kept;

import static com.windykindy49.dreamrift.DevDeepDoor.after;
import static com.windykindy49.dreamrift.DevDeepDoor.note;
import static com.windykindy49.dreamrift.DevDeepDoor.until;

import com.windykindy49.dreamrift.DevDeepDoor;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Nightmares;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.core.Stars;
import com.windykindy49.dreamrift.entity.DreamMothEntity;
import com.windykindy49.dreamrift.entity.SleeplessEntity;
import com.windykindy49.dreamrift.guard.Muster;
import com.windykindy49.dreamrift.guard.Still;
import com.windykindy49.dreamrift.registry.ModEntities;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** The two things that have to be kept for one night: k1, the star that has fallen; k2, the flower that opens once. */
public final class DevKeptThings {
    private static MinecraftServer server;
    private static ServerWorld ow;
    private static ServerPlayerEntity p;
    /** The middle of a round field with nothing on it, a good way from everything the other sittings have built. */
    private static BlockPos at;
    private static final List<ItemStack> pockets = new ArrayList<>();
    private static final Map<BlockPos, BlockState> was = new HashMap<>();
    private static double near, far;
    private static int first, then, dwindles, count, tufts;
    private static boolean quiet;
    private static FallenStar star;
    private static CowEntity cow;
    private static MobEntity one;

    private DevKeptThings() {
    }

    private static void check(String name, boolean ok) {
        DevDeepDoor.check(name, () -> ok);
    }

    private static void check(String name, java.util.function.BooleanSupplier ok) {
        DevDeepDoor.check(name, ok);
    }

    private static void clear(int r) {
        for (Entity e : ow.getOtherEntities(null, new Box(at).expand(r + 30.0, 60.0, r + 30.0), e -> !(e instanceof ServerPlayerEntity))) {
            e.discard();
        }
        for (BlockPos q : BlockPos.iterate(at.add(-r, 0, -r), at.add(r, 34, r))) {
            if (!ow.getBlockState(q).isAir()) {
                ow.setBlockState(q, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
            }
        }
        for (BlockPos q : BlockPos.iterate(at.add(-r, -5, -r), at.add(r, -1, r))) {
            ow.setBlockState(q, (q.getY() == at.getY() - 1 ? Blocks.GRASS_BLOCK : Blocks.DIRT).getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
        }
    }

    /** The night so many nights after a full moon, at this hour. */
    private static void night(long nights, long hour) {
        long month = ow.getTimeOfDay() / 192000L;
        ow.setTimeOfDay((month + 1L) * 192000L + nights * 24000L + hour);
        ow.calculateAmbientDarkness();
    }

    private static void hour(long hour) {
        ow.setTimeOfDay(ow.getTimeOfDay() - ow.getTimeOfDay() % 24000L + hour);
        ow.calculateAmbientDarkness();
    }

    private static int dropped(Item what) {
        return ow.getEntitiesByClass(ItemEntity.class, new Box(at).expand(30.0), e -> e.getStack().isOf(what)).stream().mapToInt(e -> e.getStack().getCount()).sum();
    }

    private static ActionResult use(ItemStack what, BlockPos on) {
        p.getInventory().setStack(p.getInventory().selectedSlot, what);
        BlockHitResult hit = new BlockHitResult(new Vec3d(on.getX() + 0.5, on.getY() + 1.0, on.getZ() + 0.5), Direction.UP, on, false);
        ActionResult r = ow.getBlockState(on).onUse(ow, p, Hand.MAIN_HAND, hit);
        return r.isAccepted() || what.isEmpty() ? r : what.useOnBlock(new ItemUsageContext(p, Hand.MAIN_HAND, hit));
    }

    private static boolean said(String what) {
        List<String> said = DevDeepDoor.told(p);
        boolean is = said.size() == 1 && said.get(0).startsWith("over the hotbar: ") && said.get(0).contains(what);
        if (!is) {
            note("said, where " + what + " was looked for: " + said);
        }
        return is;
    }

    private static boolean deed(String name) {
        return p.getAdvancementTracker().getProgress(server.getAdvancementLoader().get(Dreamrift.id("deeds/" + name))).isDone();
    }

    private static void stands(double dx, double dz) {
        p.teleport(ow, at.getX() + 0.5 + dx, at.getY(), at.getZ() + 0.5 + dz, 0.0F, 0.0F);
    }

    public static void script(MinecraftServer s, Set<String> skip) {
        boolean k1 = !skip.contains("k1"), k2 = !skip.contains("k2");
        if (!k1 && !k2) {
            return;
        }
        server = s;
        after(2, () -> {
            p = DevDeepDoor.player();
            ow = DevDeepDoor.overworld();
            at = new BlockPos(72, DevDeepDoor.ground(), 72);
            if (SleepManager.isAsleep(p)) {
                SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            p.clearStatusEffects();
            p.setHealth(20.0F);
            pockets.clear();
            for (int i = 0; i < p.getInventory().size(); i++) {
                pockets.add(p.getInventory().getStack(i).copy());
            }
            p.getInventory().clear();
            p.getInventory().selectedSlot = 0;
            ow.setWeather(1000000, 0, false, false);
            for (int cx = 1; cx <= 7; cx++) {
                for (int cz = 1; cz <= 7; cz++) {
                    ow.setChunkForced(cx, cz, true);
                }
            }
            stands(0.0, 14.0);
        });
        until("the field of what is kept is there", 1200, () -> {
            for (int cx = 1; cx <= 7; cx++) {
                for (int cz = 1; cz <= 7; cz++) {
                    if (!ow.shouldTickEntity(new BlockPos(cx * 16 + 8, at.getY(), cz * 16 + 8))) {
                        return false;
                    }
                }
            }
            return true;
        });
        if (k1) {
            star();
        }
        if (k2) {
            flower();
        }
        after(5, () -> {
            clear(28);
            for (int i = 0; i < pockets.size(); i++) {
                p.getInventory().setStack(i, pockets.get(i));
            }
            p.clearStatusEffects();
            p.teleport(ow, 0.5, DevDeepDoor.ground(), 0.5, 0.0F, 0.0F);
            for (int cx = 1; cx <= 7; cx++) {
                for (int cz = 1; cz <= 7; cz++) {
                    ow.setChunkForced(cx, cz, false);
                }
            }
            hour(1000L);
        });
    }

    // ------------------------------------------------------------------------------------------------ the star

    private static void star() {
        after(2, () -> {
            clear(28);
            star = FallenStar.of(server);
            near = FallenStar.NEAR;
            far = FallenStar.FAR;
            first = FallenStar.FIRST;
            then = FallenStar.THEN;
            dwindles = FallenStar.DWINDLES;
            FallenStar.NEAR = 10.0;
            FallenStar.FAR = 13.0;
            FallenStar.FIRST = 100000;
            night(2, 14000L);
            stands(0.0, 0.0);
        });
        after(3, () -> {
            check("a field with nothing on it will do for a star", Crater.may(ow, at.down(), p));
            ow.setBlockState(at.add(15, 0, 3), Blocks.TORCH.getDefaultState());
            ow.setBlockState(at.add(14, 0, 3), Blocks.TORCH.getDefaultState());
            check("near anything somebody has set there it will not", !Crater.may(ow, at.down(), p));
            ow.setBlockState(at.add(15, 0, 3), Blocks.AIR.getDefaultState());
            check("nor if that is one torch, wherever it stands", !Crater.may(ow, at.down(), p));
            ow.setBlockState(at.add(14, 0, 3), Blocks.AIR.getDefaultState());
            ow.setBlockState(at.add(-13, 4, -7), Blocks.OAK_LEAVES.getDefaultState().with(net.minecraft.block.LeavesBlock.PERSISTENT, true));
            check("but near a tree", Crater.may(ow, at.down(), p));
            ow.setBlockState(at.add(-13, 0, -7), Blocks.TORCH.getDefaultState());
            check("and not if a torch stands under it", !Crater.may(ow, at.down(), p));
            ow.setBlockState(at.add(-13, 0, -7), Blocks.AIR.getDefaultState());
            ow.setBlockState(at.add(-13, 4, -7), Blocks.AIR.getDefaultState());
            check("with all of it gone it will do again", Crater.may(ow, at.down(), p));
            ow.setBlockState(at.add(2, -1, 2), Blocks.WATER.getDefaultState());
            check("nor in water", !Crater.may(ow, at.down(), p));
            ow.setBlockState(at.add(2, -1, 2), Blocks.GRASS_BLOCK.getDefaultState());
            DreamerState.of(p).awakened = false;
            FallenStar.hurry = true;
        });
        after(4, () -> {
            check("to somebody who has nothing to do with dreams none comes down", star.phase() == FallenStar.NONE);
            DreamerState.of(p).awakened = true;
            ow.setWeather(0, 100000, true, false);
            ow.setRainGradient(1.0F);
            FallenStar.hurry = true;
        });
        after(4, () -> {
            check("nor out of a sky with rain in it", star.phase() == FallenStar.NONE);
            ow.setWeather(1000000, 0, false, false);
            ow.setRainGradient(0.0F);
            was.clear();
            for (BlockPos q : BlockPos.iterate(at.add(-27, -5, -27), at.add(27, 3, 27))) {
                was.put(q.toImmutable(), ow.getBlockState(q));
            }
            cow = EntityType.COW.create(ow);
            FallenStar.hurry = true;
        });
        until("a star comes down", 60, () -> {
            FallenStar.hurry = star.phase() == FallenStar.NONE;
            return star.phase() == FallenStar.FALLS;
        });
        after(2, () -> {
            double d = Math.sqrt(p.squaredDistanceTo(Vec3d.ofBottomCenter(star.ground())));
            note("the star: it comes down " + d + " blocks away");
            check("as far from them as it is to be", d > 9.0 && d < 14.5);
            check("one sees it come", star.seen() != null && star.seen().state() == FallenStarEntity.FALLING);
            check("where it will be nothing has been done yet", ow.getBlockState(star.ground()).isOf(Blocks.GRASS_BLOCK));
            cow.refreshPositionAndAngles(star.ground().getX() + 3.5, at.getY(), star.ground().getZ() + 0.5, 0.0F, 0.0F);
            cow.setAiDisabled(true);
            ow.spawnEntity(cow);
        });
        after(FallenStar.FALLS_FOR + 2, () -> {
            Crater c = star.crater();
            check("it lies in a hole it has made", star.phase() == FallenStar.LIES && c != null && ow.getBlockState(star.ground()).isAir() && ow.getBlockState(c.floor).isOf(Blocks.LIGHT) && ow.getBlockState(c.floor.down()).isOf(Blocks.BLACKSTONE));
            check("and is hot", star.seen() != null && star.seen().state() == FallenStarEntity.HOT && star.seen().parts() == 12);
            check("nobody has been harmed by it", p.getHealth() == p.getMaxHealth() && cow.getHealth() == cow.getMaxHealth());
            cow.discard();
            BlockPos beside = star.ground().add(9, 0, 0), off = star.ground().add(FallenStar.STILL + 2, 0, 0);
            check("beside it nothing can be broken or set", Still.why(ow, beside, ow.getBlockState(beside), false) != null && Still.why(ow, beside.up(), ow.getBlockState(beside.up()), true) != null && Still.is(ow, beside));
            check("farther off everything can", Still.why(ow, off, ow.getBlockState(off), false) == null);
            check("no guard is set up there, but a shadow is no building", !Muster.room(p, beside.up()) && Muster.room(p, beside.up(), false));
            p.getInventory().clear();
            DevDeepDoor.told(p);
            star.seen().interact(p, Hand.MAIN_HAND);
            check("it cannot be picked up, and one is told so", said("hot") && p.getInventory().isEmpty() && star.left() == FallenStar.PIECES);
            NbtCompound n = star.writeNbt(new NbtCompound());
            FallenStar again = FallenStar.read(ow, n);
            check("the world remembers it", again.phase() == FallenStar.LIES && again.left() == star.left() && again.crater().left() == c.left() && again.crater().floor.equals(c.floor));
            // walls all round it, and they are nothing to those who come
            for (BlockPos q : BlockPos.iterate(star.ground().add(-8, 1, -8), star.ground().add(8, 4, 8))) {
                if (Math.max(Math.abs(q.getX() - star.ground().getX()), Math.abs(q.getZ() - star.ground().getZ())) == 8) {
                    ow.setBlockState(q, Blocks.OBSIDIAN.getDefaultState());
                }
            }
            star.comes(ow, 0);
            check("two come with sacks, and two moths", star.comers().mobs().stream().filter(e -> e instanceof SackThiefEntity).count() == 2 && star.comers().mobs().stream().filter(e -> e instanceof DreamMothEntity).count() == 2);
            star.comers().mobs().stream().filter(e -> e instanceof DreamMothEntity).forEach(Entity::discard);
        });
        // (the book looks about every two seconds)
        until("that they may be told apart in the book", 45, () -> Sonnik.knows(DreamerState.of(p), "guard_star"));
        until("a thief has got through the walls and broken something off", 500, () -> {
            one = star.comers().mobs().stream().filter(e -> e instanceof SackThiefEntity t && t.loaded()).findFirst().orElse(null);
            if (one != null) {
                star.comers().mobs().stream().filter(e -> e != one).forEach(Entity::discard);
            }
            return one != null;
        });
        after(6, () -> {
            check("it has it in its sack, and is slower for that", one != null && one.getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MOVEMENT_SPEED) < 0.26);
            check("one sees that a piece is gone", star.seen().parts() == star.left());
            check("if the world were shut now the piece would be back", FallenStar.read(ow, star.writeNbt(new NbtCompound())).left() == star.left() + 1);
            check("lava does it nothing", one != null && !one.damage(ow.getDamageSources().lava(), 40.0F));
            count = star.left();
            if (one != null) {
                one.damage(ow.getDamageSources().playerAttack(p), 40.0F);
            }
        });
        after(8, () -> {
            check("struck down on the way it has it no longer: the piece is back", count == FallenStar.PIECES - 1 && star.left() == FallenStar.PIECES);
            star.comes(ow, 0);
            one = star.comers().mobs().stream().filter(e -> e instanceof SackThiefEntity).findFirst().orElse(null);
            star.comers().mobs().stream().filter(e -> e != one).forEach(Entity::discard);
        });
        until("whoever is not stopped is off with it", 900, () -> star.comers().here() == 0);
        after(2, () -> {
            check("and then it is gone for good", star.left() == FallenStar.PIECES - 1);
            star.comes(ow, 6);
            check("late in the night the Sleepless come as well", star.comers().mobs().stream().anyMatch(e -> e instanceof SleeplessEntity && !(e instanceof SackThiefEntity)));
            star.comers().mobs().stream().filter(e -> !(e instanceof DreamMothEntity)).forEach(Entity::discard);
        });
        until("moths lick at it", 1500, () -> star.left() < FallenStar.PIECES - 1);
        after(2, () -> {
            count = star.left();
            for (BlockPos q : BlockPos.iterate(star.ground().add(-8, 1, -8), star.ground().add(8, 4, 8))) {
                if (ow.getBlockState(q).isOf(Blocks.OBSIDIAN)) {
                    ow.setBlockState(q, Blocks.AIR.getDefaultState());
                    // (no grass lives long under a wall)
                    if (was.containsKey(q.down()) && ow.getBlockState(q.down()).isOf(Blocks.DIRT)) {
                        ow.setBlockState(q.down().toImmutable(), was.get(q.down()));
                    }
                }
            }
            // (nor under what the star has thrown up: a night is long enough for all of it)
            int heaps = 0;
            for (BlockPos q : BlockPos.iterate(star.ground().add(-8, 0, -8), star.ground().add(8, 2, 8))) {
                if (ow.getBlockState(q.up()).isOf(Blocks.COARSE_DIRT) && ow.getBlockState(q).isOf(Blocks.GRASS_BLOCK)) {
                    ow.setBlockState(q.toImmutable(), Blocks.DIRT.getDefaultState());
                    // (and it has snowed)
                    ow.setBlockState(q.up(2), Blocks.SNOW.getDefaultState());
                    heaps++;
                }
            }
            for (BlockPos q : BlockPos.iterate(star.ground().add(-3, -3, -3), star.ground().add(3, 0, 3))) {
                if (ow.getBlockState(q).isAir() && Blocks.SNOW.getDefaultState().canPlaceAt(ow, q)) {
                    ow.setBlockState(q.toImmutable(), Blocks.SNOW.getDefaultState());
                }
            }
            note("the star: the grass has died under " + heaps + " heaps");
            hour(23005L);
        });
        after(8, () -> check("with the first light it is cold, and whoever has come for it is gone", star.phase() == FallenStar.COLD && star.seen().state() == FallenStarEntity.COLD
            && ow.getEntitiesByClass(SleeplessEntity.class, new Box(at).expand(40.0), e -> e.pulls()).isEmpty()));
        until("the ground closes", 400, () -> {
            // (grass is quick: whatever earth lies open meanwhile is green at once)
            for (BlockPos q : BlockPos.iterate(star.ground().add(-5, -4, -5), star.ground().add(5, 0, 5))) {
                if (star.crater() != null && ow.getBlockState(q).isOf(Blocks.DIRT) && ow.getBlockState(q.up()).isAir() && was.get(q).isOf(Blocks.DIRT)) {
                    ow.setBlockState(q.toImmutable(), Blocks.GRASS_BLOCK.getDefaultState());
                }
            }
            return star.crater() == null;
        });
        after(3, () -> {
            List<BlockPos> unlike = was.entrySet().stream().filter(e -> !ow.getBlockState(e.getKey()).equals(e.getValue())).map(Map.Entry::getKey).toList();
            if (!unlike.isEmpty()) {
                note("the star: not as it was: " + unlike.size() + ", the first " + unlike.get(0).toShortString() + " " + ow.getBlockState(unlike.get(0)));
            }
            check("and is as it was, block for block", unlike.isEmpty());
            check("what is left of the star lies on it", star.seen() != null && Math.abs(star.seen().getY() - at.getY()) < 0.1);
            check("everything can be built there again", Still.why(ow, star.ground(), ow.getBlockState(star.ground()), false) == null);
            p.getInventory().clear();
            star.seen().interact(p, Hand.MAIN_HAND);
            check("now it is picked up: a star, and splinters of what else there was", p.getInventory().count(KeptThings.STAR) == 1 && p.getInventory().count(KeptThings.SPLINTER_ITEM) == (count + 1) / 2);
            check("that is a deed", deed("star_kept"));
            Dreamer d = DreamerState.of(p);
            int had = Stars.stars(d);
            p.getInventory().selectedSlot = p.getInventory().getSlotWithStack(new ItemStack(KeptThings.STAR));
            p.getMainHandStack().use(ow, p, Hand.MAIN_HAND);
            check("let go it is one star more for the constellations", Stars.stars(d) == had + 1 && p.getInventory().count(KeptThings.STAR) == 0);
            p.getInventory().selectedSlot = 0;
            BlockPos wet = at.add(5, 0, 5);
            ow.setBlockState(wet, Blocks.WATER.getDefaultState());
            check("a splinter shines, in water as well", use(new ItemStack(KeptThings.SPLINTER_ITEM), wet.down()).isAccepted() && ow.getBlockState(wet).isOf(KeptThings.SPLINTER) && ow.getBlockState(wet).getLuminance() == 14 && !ow.getFluidState(wet).isEmpty());
            ow.setBlockState(wet, Blocks.AIR.getDefaultState());
        });
        until("and with that it is over", 60, () -> star.phase() == FallenStar.NONE);
        // ---- one that nobody cares for
        after(3, () -> {
            night(3, 14000L);
            stands(0.0, 0.0);
            FallenStar.DWINDLES = 10;
            star.falls(ow, at.add(0, -1, 0));
            p.teleport(ow, at.getX() + 0.5, at.getY(), at.getZ() + 80.5, 0.0F, 0.0F);
        });
        until("where nobody is it is carried off all the same", 1200, () -> star.phase() == FallenStar.COLD || star.phase() == FallenStar.NONE);
        until("and the ground closes there too", 600, () -> star.phase() == FallenStar.NONE);
        after(3, () -> {
            check("nothing is left behind", ow.getBlockState(at.down()).isOf(Blocks.GRASS_BLOCK) && ow.getEntitiesByClass(FallenStarEntity.class, new Box(at).expand(40.0), e -> true).isEmpty());
            // one that was left open for days, since nobody has come by, does not keep others from falling
            NbtCompound n = star.writeNbt(new NbtCompound());
            net.minecraft.nbt.NbtList old = new net.minecraft.nbt.NbtList();
            old.add(Crater.dig(ow, at.down()).write());
            n.put("old", old);
            check("a hole of a night long past is remembered", FallenStar.read(ow, n).writeNbt(new NbtCompound()).getList("old", 10).size() == 1);
            star.remembers(Crater.read(ow, old.getCompound(0)));
            // (somebody has made use of it meanwhile)
            ow.setBlockState(at.add(1, -1, 0), Blocks.CHEST.getDefaultState());
        });
        until("and closes as soon as somebody is there", 200, () -> ow.getBlockState(at.down()).isOf(Blocks.GRASS_BLOCK) && ow.getBlockState(at.add(0, -4, 0)).isOf(Blocks.DIRT));
        after(3, () -> {
            check("what somebody has set down in it stays where it is", ow.getBlockState(at.add(1, -1, 0)).isOf(Blocks.CHEST));
            FallenStar.NEAR = near;
            FallenStar.FAR = far;
            FallenStar.FIRST = first;
            FallenStar.THEN = then;
            FallenStar.DWINDLES = dwindles;
            stands(0.0, 14.0);
        });
    }

    // ------------------------------------------------------------------------------------------------ the flower

    private static Comers next;
    private static final List<MobEntity> lost = new ArrayList<>();
    private static long asked;

    /** What grows in the next garden, for those who come for it: there is always some of it left. */
    private static Comers.Prize beyond() {
        return new Comers.Prize() {
            @Override
            public Vec3d at() {
                return Vec3d.ofBottomCenter(DevKeptThings.at.add(0, 0, 40));
            }

            @Override
            public int left() {
                return 9;
            }

            @Override
            public int takes(int n) {
                return 0;
            }

            @Override
            public void back(int n) {
            }

            @Override
            public net.minecraft.particle.ParticleEffect spark() {
                return KeptThings.POLLEN;
            }
        };
    }

    private static OneNightFlowerEntity it() {
        return ow.getBlockEntity(at) instanceof OneNightFlowerEntity e ? e : null;
    }

    private static int stage() {
        BlockState s = ow.getBlockState(at);
        return s.getBlock() instanceof OneNightFlower ? s.get(OneNightFlower.STAGE) : -1;
    }

    private static BlockPos tuft(boolean with) {
        for (BlockPos q : BlockPos.iterate(at.add(-20, 0, -20), at.add(20, 0, 20))) {
            if (ow.getBlockState(q).isOf(Blocks.GRASS) && FlowerItems.hides(ow, q, ow.getBlockState(q)) == with) {
                return q.toImmutable();
            }
        }
        return null;
    }

    private static void flower() {
        after(2, () -> {
            clear(28);
            first = OneNightFlowerEntity.FIRST;
            dwindles = OneNightFlowerEntity.DWINDLES;
            OneNightFlowerEntity.FIRST = 100000;
            tufts = FlowerItems.SEED_ONE_IN;
            FlowerItems.SEED_ONE_IN = 60;
            for (BlockPos q : BlockPos.iterate(at.add(-20, 0, -20), at.add(20, 0, 20))) {
                ow.setBlockState(q, Blocks.GRASS.getDefaultState(), Block.NOTIFY_LISTENERS);
            }
            night(3, 14000L);
        });
        after(3, () -> {
            check("on any night but one there is nothing in the grass", !FlowerItems.moonlit(ow));
            night(0, 14000L);
            int n = 0;
            for (BlockPos q : BlockPos.iterate(at.add(-20, 0, -20), at.add(20, 0, 20))) {
                n += FlowerItems.hides(ow, q, ow.getBlockState(q)) ? 1 : 0;
            }
            note("the flower: under a full moon there are seeds in " + n + " tufts of 1681, one in 60 were looked for");
            check("under a full moon there is a seed in one tuft of so many", FlowerItems.moonlit(ow) && n > 10 && n < 55);
            BlockPos with = tuft(true), without = tuft(false);
            stands(0.0, 0.0);
            p.interactionManager.tryBreakBlock(without);
            check("in the others there is nothing", dropped(KeptThings.SEED) == 0);
            DreamerState.of(p).awakened = false;
            p.interactionManager.tryBreakBlock(with);
            check("nor does anybody find it who has nothing to do with dreams", dropped(KeptThings.SEED) == 0);
            DreamerState.of(p).awakened = true;
            with = tuft(true);
            p.interactionManager.tryBreakBlock(with);
            check("whoever looks into the right one has a seed", dropped(KeptThings.SEED) == 1);
            ow.setBlockState(with, Blocks.GRASS.getDefaultState());
            p.interactionManager.tryBreakBlock(with);
            check("and no second one, though grass is set there again", dropped(KeptThings.SEED) == 1);
            // one tuft is left with a seed in it, and a moth a few steps off
            with = tuft(true);
            for (BlockPos q : BlockPos.iterate(at.add(-20, 0, -20), at.add(20, 0, 20))) {
                if (!q.equals(with)) {
                    ow.setBlockState(q, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
                }
            }
            one = ModEntities.DREAM_MOTH.create(ow);
            one.refreshPositionAndAngles(with.getX() + 5.5, with.getY() + 2.0, with.getZ() + 0.5, 0.0F, 0.0F);
            ow.spawnEntity(one);
            was.clear();
            was.put(with, ow.getBlockState(with));
        });
        until("a moth finds it", 400, () -> one.squaredDistanceTo(Vec3d.ofCenter(was.keySet().iterator().next())) < 2.6);
        after(2, () -> {
            FlowerItems.SEED_ONE_IN = tufts;
            clear(28);
            night(0, 1000L);
            stands(0.0, 6.0);
            check("it is planted in the ground", use(new ItemStack(KeptThings.SEED), at.down()).isAccepted() && stage() == 0);
            DevDeepDoor.told(p);
            boolean two = use(new ItemStack(KeptThings.SEED), at.add(6, -1, 0)).isAccepted();
            check("a second one beside it is not", !two && said("near") && ow.getBlockState(at.add(6, 0, 0)).isAir());
            p.getInventory().setStack(20, new ItemStack(KeptThings.SEED));
            MobEntity foot = Comers.out(ow, KeptThings.DUSK_HARE, Vec3d.ofBottomCenter(at.up(30)), 20.0, 27.0, true);
            check("for one on a tower somebody comes from the foot of it", foot != null && foot.getY() < at.getY() + 3);
            if (foot != null) {
                foot.discard();
            }
        });
        until("whoever has a seed of it about them has a chapter about it", 45, () -> Sonnik.knows(DreamerState.of(p), "guard_flower"));
        after(60, () -> {
            p.getInventory().setStack(20, ItemStack.EMPTY);
            check("on the day it is planted it does not grow", stage() == 0);
            ow.setTimeOfDay(ow.getTimeOfDay() + 24000L * 3);
        });
        after(90, () -> {
            check("in three nights it has grown", stage() == 1);
            ow.setTimeOfDay(ow.getTimeOfDay() - 24000L * 8);
        });
        after(10, () -> ow.setTimeOfDay(ow.getTimeOfDay() + 24000L * 3));
        after(60, () -> {
            check("a clock that is set back does not hold it up", stage() == 2);
            ow.setTimeOfDay(ow.getTimeOfDay() + 24000L * 9);
        });
        after(150, () -> {
            check("in a week it has a bud", stage() == OneNightFlower.BUD);
            hour(14000L);
            // two that were on their way when the world was shut
            DuskHareEntity hare = KeptThings.DUSK_HARE.create(ow);
            hare.refreshPositionAndAngles(at.getX() + 9.5, at.getY(), at.getZ() + 0.5, 0.0F, 0.0F);
            hare.pullAt(at.add(12, 0, 0));
            HungryPhantomEntity wings = KeptThings.HUNGRY_PHANTOM.create(ow);
            wings.refreshPositionAndAngles(at.getX() + 9.5, at.getY() + 8.0, at.getZ() + 0.5, 0.0F, 0.0F);
            lost.clear();
            for (MobEntity e : List.of(hare, wings)) {
                e.setPersistent();
                e.age = 1021;
                lost.add(e);
                ow.spawnEntity(e);
            }
        });
        after(20, () -> {
            check("under any other moon it stays shut", stage() == OneNightFlower.BUD && ow.getMoonPhase() != 0);
            p.teleport(ow, at.getX() + 0.5, at.getY(), at.getZ() + 80.5, 0.0F, 0.0F);
            ow.setTimeOfDay(ow.getTimeOfDay() + 24000L);
        });
        after(20, () -> {
            check("it stays shut under a full one while nobody is there to see it", ow.getMoonPhase() == 0 && stage() == OneNightFlower.BUD);
            check("whoever has come for something and is led by nobody any more is gone", lost.size() == 2 && lost.stream().allMatch(Entity::isRemoved));
            stands(0.0, 10.0);
        });
        until("somebody is there, and it opens", 40, () -> it() != null && it().blooms());
        after(60, () -> {
            check("wide", stage() == OneNightFlower.WHOLE && ow.getBlockState(at).getLuminance() == 14 && it().left() == OneNightFlowerEntity.DROPS);
            BlockPos beside = at.add(8, -1, 0);
            check("beside it nothing can be broken or set", Still.is(ow, beside) && Still.is(ow, at) && Still.why(ow, beside.up(), ow.getBlockState(beside.up()), true) != null);
            for (BlockPos q : BlockPos.iterate(at.add(-5, 0, -5), at.add(5, 5, 5))) {
                if (Math.max(Math.abs(q.getX() - at.getX()), Math.abs(q.getZ() - at.getZ())) == 5 || q.getY() == at.getY() + 5) {
                    ow.setBlockState(q, Blocks.GLASS.getDefaultState());
                }
            }
            it().comes(ow, 1);
            List<MobEntity> all = it().comers().mobs();
            check("hares come, and a phantom", all.stream().filter(e -> e instanceof DuskHareEntity).count() == 2 && all.stream().filter(e -> e instanceof HungryPhantomEntity).count() == 1);
            all.stream().filter(e -> e instanceof HungryPhantomEntity).forEach(Entity::discard);
            asked = ow.getTime();
        });
        after(1, () -> {
            next = new Comers();
            check("somebody comes for the next flower too, forty blocks off", next.walks(ow, KeptThings.DUSK_HARE, beyond(), 1, 100000));
            // (a flower that is open has long been leading somebody when the first of them comes)
            next.tick(ow, beyond());
        });
        until("a hare has got in through the glass and had its bite", 500, () -> {
            if (ow.getTime() % 5L == 0L) {
                next.tick(ow, beyond());
            }
            return it().left() < OneNightFlowerEntity.DROPS && ow.getTime() - asked > 105L;
        });
        after(1, () -> {
            check("two that are open in one night do not send each other's guests away", next.here() == 1 && next.mobs().get(0).isAlive());
            next.off(ow);
        });
        after(5, () -> {
            it().comers().mobs().forEach(e -> e.damage(ow.getDamageSources().playerAttack(p), 1000.0F));
        });
        after(8, () -> {
            check("struck, it is dust, and the drop is back", it().left() == OneNightFlowerEntity.DROPS && it().comers().here() == 0);
            it().comes(ow, 1);
            it().comers().mobs().stream().filter(e -> !(e instanceof HungryPhantomEntity)).forEach(Entity::discard);
            check("a phantom circles over it", it().comers().mobs().stream().filter(e -> !e.isRemoved()).count() == 1);
        });
        until("and swoops down on it through the roof", 700, () -> it().left() == OneNightFlowerEntity.DROPS - 2);
        until("and is off", 700, () -> it().comers().here() == 0);
        after(2, () -> {
            it().comes(ow, 2);
            it().comers().mobs().stream().filter(e -> !(e instanceof DreamMothEntity)).forEach(Entity::discard);
            check("moths have a nose as well", it().comers().mobs().stream().filter(e -> !e.isRemoved()).count() == 2);
            count = it().left();
        });
        until("and glass is nothing to them either", 1200, () -> it().left() < count);
        after(2, () -> {
            check("once in there they fly as they always do", it().comers().mobs().stream().filter(e -> e.squaredDistanceTo(it().at()) < 9.0).noneMatch(e -> e.noClip));
            it().comers().mobs().forEach(Entity::discard);
            it().comes(ow, 4);
            check("late in the night the Sleepless come", it().comers().mobs().stream().anyMatch(e -> e instanceof SleeplessEntity && !(e instanceof DuskHareEntity)));
            it().comers().mobs().forEach(Entity::discard);
            it().takes(it().left() - 3);
        });
        after(6, () -> {
            check("with little left in it it has few petals", stage() == OneNightFlower.POOR);
            it().back(OneNightFlowerEntity.DROPS);
            check("and with everything it has them all", stage() == OneNightFlower.WHOLE);
            it().takes(2);
            hour(23005L);
        });
        after(10, () -> {
            check("in the morning it is withered", stage() == OneNightFlower.SPENT && !it().blooms() && !Still.is(ow, at));
            p.getInventory().clear();
            ow.getBlockState(at).onUse(ow, p, Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(at), Direction.UP, at, false));
        });
        after(3, () -> {
            check("it is picked, and that is the end of it", stage() == -1);
            check("there are two bottles in ten drops, and for one well kept two seeds", dropped(KeptThings.NECTAR) + p.getInventory().count(KeptThings.NECTAR) == 2 && dropped(KeptThings.SEED) + p.getInventory().count(KeptThings.SEED) == 2);
            check("that is a deed", deed("nectar_kept"));
            Dreamer d = DreamerState.of(p);
            quiet = Nightmares.quiet;
            Nightmares.quiet = false;
            d.badDream = true;
            d.fullSleeps = Math.max(d.fullSleeps, 3);
            ItemStack bottle = new ItemStack(KeptThings.NECTAR).finishUsing(ow, p);
            check("whoever drinks of it has an empty bottle", bottle.isOf(Items.GLASS_BOTTLE));
            check("and the nightmare that was sent to them is gone", !d.badDream && FlowerItems.left(d) == FlowerItems.QUIET);
            boolean calm = true;
            for (int i = 0; i < FlowerItems.QUIET; i++) {
                d.badDream = true;
                calm &= Nightmares.decide(p, d, ow, at).isEmpty() && FlowerItems.calm(d);
            }
            check("five sleeps are quiet, whatever is sent", calm && FlowerItems.left(d) == 0);
            d.badDream = true;
            check("and the sixth is like any other", !Nightmares.decide(p, d, ow, at).isEmpty() && !FlowerItems.calm(d));
            d.badDream = false;
            Nightmares.quiet = quiet;
            OneNightFlowerEntity.FIRST = first;
            OneNightFlowerEntity.DWINDLES = dwindles;
        });
    }
}
