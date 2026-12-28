package com.windykindy49.dreamrift.quiet;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.until;
import static com.windykindy49.dreamrift.quiet.DevQuiet.in;
import static com.windykindy49.dreamrift.quiet.DevQuiet.note;
import static com.windykindy49.dreamrift.quiet.DevQuiet.ow;
import static com.windykindy49.dreamrift.quiet.DevQuiet.sit;

import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.guard.Mind;
import com.windykindy49.dreamrift.quiet.block.ChairBlock;
import com.windykindy49.dreamrift.quiet.block.GiantCropBlock;
import com.windykindy49.dreamrift.quiet.block.UnfadingCandleBlock;
import com.windykindy49.dreamrift.quiet.block.VigilBlock;
import com.windykindy49.dreamrift.quiet.entity.ChillEntity;
import com.windykindy49.dreamrift.quiet.entity.DawnChickEntity;
import com.windykindy49.dreamrift.quiet.entity.DraughtEntity;
import com.windykindy49.dreamrift.quiet.entity.DropEntity;
import com.windykindy49.dreamrift.quiet.entity.MothEntity;
import com.windykindy49.dreamrift.quiet.entity.SnailEntity;
import com.windykindy49.dreamrift.quiet.entity.WardEntity;
import com.windykindy49.dreamrift.registry.ModEntities;
import java.util.List;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CandleBlock;
import net.minecraft.block.CropBlock;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.village.VillagerProfession;

/** q7: things that need a quiet night. A candle, an egg and a bed of plants: how each can be lost and what is to be done about it, who comes for it, what it has become in the morning, and what that is good for. And the chair of an old hand. */
final class DevQuietThings {
    static BlockPos b;
    static ServerPlayerEntity p;
    static Duty duty;
    static MobEntity foe;
    static float was;
    static int count, best;
    static Vec3d at, from;
    static DawnChickEntity chick;
    static ZombieEntity zombie;

    private DevQuietThings() {
    }

    private static Thing thing() {
        return (Thing)duty.ward;
    }

    private static BlockPos isl(int x, int y, int z) {
        return duty.island.dreamt(b.add(x, y, z));
    }

    @SuppressWarnings("unchecked")
    private static <T extends MobEntity> T come(Hours.Who who, int x, int z) {
        for (MobEntity e : List.copyOf(duty.foes.values())) {
            e.discard();
        }
        duty.foes.clear();
        thing().has = 90.0F;
        foe = duty.send(who, new Duty.Gate(0, Vec3d.ofBottomCenter(isl(x, 0, z))), 0);
        return (T)foe;
    }

    private static boolean kept(boolean what) {
        thing().has = Math.max(60.0F, thing().has);
        return what;
    }

    private static boolean strikes(MobEntity e, ItemStack with, float much) {
        p.setStackInHand(Hand.MAIN_HAND, with);
        e.timeUntilRegen = 0;
        return e.damage(p.getDamageSources().playerAttack(p), much);
    }

    private static int light() {
        return duty.world.getEntitiesByClass(com.windykindy49.dreamrift.quiet.entity.LightEntity.class, new Box(isl(0, 0, 0)).expand(30.0), e -> true).size();
    }

    private static void probe(String what, java.util.function.Supplier<Ward> ward) {
        after(6, () -> {
            Duty.waits = Duty.probes = true;
            duty = Duty.probe(ow, ward.get());
        });
        until(what + ": the island is laid", 600, () -> duty.phase == Duty.READY);
        after(1, () -> {
            duty.phase = Duty.RUNS;
            duty.ticks = duty.ten + 10;
        });
    }

    private static void close() {
        after(2, () -> {
            duty.well = duty.won = true;
            thing().by = p.getUuid();
            duty.over();
            Duty.waits = Duty.probes = false;
            StringBuilder there = new StringBuilder();
            for (net.minecraft.entity.Entity e : ow.iterateEntities()) {
                if (e.squaredDistanceTo(Vec3d.ofCenter(b)) < 24.0 * 24.0) {
                    there.append(' ').append(EntityType.getId(e.getType()).getPath()).append(e.getPos().subtract(Vec3d.ofCenter(b)));
                }
            }
            note("who is about out there:" + there);
        });
    }

    private static void ground(int far) {
        b = new BlockPos(far, 150, 1500);
        DevHouses.hold(ow, b, true);
        DevHouses.land(ow, b, 33);
    }

    static void script(MinecraftServer server) {
        // ---- which of all it is that one sits by
        after(1, () -> {
            DevSelfTest.night();
            ground(4500);
            DevHouses.room(ow, b, true);
            p = DevQuiet.guest(server, "Keeper", b);
            ow.setBlockState(b.add(0, 0, -2), Blocks.LIGHT_BLUE_CANDLE.getDefaultState().with(CandleBlock.CANDLES, 2).with(CandleBlock.LIT, true));
            ow.setBlockState(b.add(2, 0, -2), QuietThings.CHAIR.getDefaultState().with(ChairBlock.FACING, Direction.WEST));
        });
        after(2, () -> {
            check("by a candle that burns one watches over the candle", Ward.by(ow, b.add(2, 0, -2), p) instanceof Flame);
            ow.setBlockState(b.add(0, 0, -2), ow.getBlockState(b.add(0, 0, -2)).with(CandleBlock.LIT, false));
            check("by one that does not there is nothing to watch over", Ward.by(ow, b.add(2, 0, -2), p) == null);
            ow.setBlockState(b.add(0, 0, -2), ow.getBlockState(b.add(0, 0, -2)).with(CandleBlock.LIT, true));
            ow.setBlockState(b.add(2, 0, 0), QuietThings.EGG.getDefaultState());
            check("an egg goes before a candle", Ward.by(ow, b.add(2, 0, -2), p) instanceof Egg);
            ow.removeBlock(b.add(2, 0, 0), false);
            sit(p, b.add(2, 0, -2));
        });
        after(100, () -> {
            check("whoever has never sat by a cradle does not nod off by a candle", !in(p) && Duty.of(p.getUuid()) == null && p.hasVehicle());
            p.stopRiding();
            Quiet.data(DreamerState.of(p)).putInt(Quiet.CRADLES, 1);
        });
        after(4, () -> sit(p, b.add(2, 0, -2)));
        until("and whoever has, does", 600, () -> in(p));
        after(5, () -> {
            duty = Duty.of(p.getUuid());
            check("there a night has eight hours", duty.hours == 8 && duty.ward instanceof Flame && duty.ward.shown.kind() == WardEntity.CANDLE);
            check("and the candle is only its light: " + duty.world.getBlockState(isl(0, 0, -2)), duty.world.getBlockState(isl(0, 0, -2)).isOf(QuietThings.VIGIL) && duty.world.getBlockState(isl(0, 0, -2)).get(VigilBlock.BRIGHT) == 3);
            was = thing().has;
            duty.heard(3.0F, duty.head(), p);
            check("it does not mind a noise", thing().has == was);
            duty.end(false);
        });
        until("blown out there, one is back", 300, () -> !in(p));
        after(6, () -> {
            check("and it is out here as well", ow.getBlockState(b.add(0, 0, -2)).isOf(Blocks.LIGHT_BLUE_CANDLE) && !ow.getBlockState(b.add(0, 0, -2)).get(CandleBlock.LIT));
            p.stopRiding();
            ow.setBlockState(b.add(0, 0, -2), ow.getBlockState(b.add(0, 0, -2)).with(CandleBlock.LIT, true));
        });
        // ---- the candle
        probe("the candle", () -> new Flame(ow, b.add(0, 0, -2)));
        after(2, () -> {
            thing().has = 80.0F;
            duty.bares();
            check("a gust bends it down: " + thing().has, Math.abs(thing().has - (80.0F - Flame.GUST)) < 0.5F);
            duty.ward.tended(p, 1);
            was = thing().has;
            duty.bares();
            check("behind two hands it hardly feels one", was - thing().has < 2.0F);
            thing().has = 20.0F;
        });
        after(12, () -> check("burning low it gives less light", duty.world.getBlockState(isl(0, 0, -2)).get(VigilBlock.BRIGHT) == 1));
        after(1, () -> come(Hours.Who.DROP, 0, 1));
        until("a drop that falls into it goes up in steam", 600, () -> kept(!duty.foes.containsValue(foe) && foe.isRemoved()));
        after(2, () -> {
            check("and that is felt", thing().has < 89.0F);
            come(Hours.Who.SHADOW, 0, 1);
        });
        until("a shadow sits down on it", 600, () -> kept(duty.pressed()));
        after(2, () -> foe.kill());
        close();
        after(4, () -> {
            BlockState s = ow.getBlockState(b.add(0, 0, -2));
            check("in the morning it goes out no more: " + s, s.isOf(QuietThings.UNFADING) && s.get(UnfadingCandleBlock.CANDLES) == 2 && s.get(UnfadingCandleBlock.WAX) == net.minecraft.util.DyeColor.LIGHT_BLUE.getId() + 1);
            check("not even in water", s.with(UnfadingCandleBlock.WATERLOGGED, true).getLuminance() == s.getLuminance() && s.getLuminance() > 10);
            List<ItemStack> all = Block.getDroppedStacks(s, ow, b.add(0, 0, -2), null);
            check("one can take up as many as stand there, each of its colour", all.size() == 1 && all.get(0).getCount() == 2 && UnfadingCandleBlock.wax(all.get(0)) == net.minecraft.util.DyeColor.LIGHT_BLUE.getId() + 1);
            // somebody comes, by night
            DevSelfTest.night();
            p.teleport(ow, b.getX() + 0.5, b.getY(), b.getZ() + 20.5, 0.0F, 0.0F);
            foe = ModEntities.SLEEPLESS.create(ow);
            foe.refreshPositionAndAngles(b.getX() + 0.5, b.getY(), b.getZ() + 2.5, 0.0F, 0.0F);
            ow.spawnEntity(foe);
            door(true);
        });
        for (int k = 0; k < 6; k++) {
            after(40, () -> note("the nightmare is at " + (foe.isRemoved() ? "nowhere: " + foe.getRemovalReason() : foe.getPos().subtract(Vec3d.ofBottomCenter(b)) + ", it goes " + foe.getVelocity() + ", its mind is on " + com.windykindy49.dreamrift.guard.Mind.of(foe).way())));
        }
        until("a nightmare does not stay in its light", 500, () -> foe.isRemoved() || foe.squaredDistanceTo(Vec3d.ofCenter(b.add(0, 0, -2))) > 8.0 * 8.0);
        after(2, () -> {
            foe.discard();
            ow.removeBlock(b.add(0, 0, -2), false);
            ow.setBlockState(b.add(0, 0, -2), QuietThings.EGG.getDefaultState());
        });
        egg();
        garden(server);
        chair();
    }

    private static void door(boolean open) {
        ((net.minecraft.block.DoorBlock)Blocks.OAK_DOOR).setOpen(null, ow, ow.getBlockState(b.add(0, 0, 4)), b.add(0, 0, 4), open);
    }

    private static void egg() {
        probe("the egg", () -> new Egg(ow, b.add(0, 0, -2)));
        after(1, () -> {
            check("it is an egg", duty.ward.shown.kind() == WardEntity.EGG);
            thing().has = 80.0F;
        });
        after(100, () -> {
            check("where nothing warms it, it grows cold: " + thing().has, thing().has < 79.0F && thing().has > 74.0F);
            duty.world.setBlockState(isl(1, 0, -3), Blocks.CAMPFIRE.getDefaultState());
            was = thing().has;
        });
        after(130, () -> {
            check("by a fire it does not: " + was + " " + thing().has, thing().has > was);
            duty.world.setBlockState(isl(1, 0, -3), Blocks.AIR.getDefaultState());
            was = thing().has;
            for (int n = 0; n < 40; n++) {
                duty.ward.tended(p, n);
            }
            check("nor under two hands", thing().has > was + 2.0F);
        });
        // ---- the Chill
        after(2, () -> come(Hours.Who.CHILL, 0, 2));
        until("the Chill goes down on his knees by it", 900, () -> kept(((ChillEntity)foe).state() == ChillEntity.HOLDS));
        after(2, () -> was = thing().has);
        after(20, () -> {
            check("and it grows cold in his arms: " + (was - thing().has), was - thing().has > 1.8F);
            float h = foe.getHealth();
            p.setFrozenTicks(0);
            check("whoever strikes him feels it in their fingers", strikes(foe, new ItemStack(Items.IRON_SWORD), 2.0F) && p.getFrozenTicks() > 40);
            p.setFrozenTicks(0);
            check("not so with a torch: " + (h - foe.getHealth()), strikes(foe, new ItemStack(Items.TORCH), 1.0F) && p.getFrozenTicks() == 0 && h - foe.getHealth() > 7.0F);
            p.setFrozenTicks(0);
        });
        after(1, () -> {
            duty.world.setBlockState(isl(0, 0, 3), Blocks.CAMPFIRE.getDefaultState());
            come(Hours.Who.CHILL, 0, 8);
        });
        until("a fire on his way is as good to him", 900, () -> kept(((ChillEntity)foe).state() == ChillEntity.BASKS));
        after(2, () -> {
            count = light();
            p.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.RED_CARPET, 3));
            check("somebody puts a rug about his shoulders", foe.interact(p, Hand.MAIN_HAND).isAccepted() && ((ChillEntity)foe).rug() == 14 && p.getMainHandStack().getCount() == 2);
            check("one does not strike him after that", !strikes(foe, new ItemStack(Items.IRON_SWORD), 5.0F));
        });
        until("and he goes, and leaves more light than another", ChillEntity.CONTENT + 60, () -> kept(!duty.foes.containsValue(foe) && light() >= count + 5));
        close();
        until("in the morning somebody comes out of it", 40, () -> {
            // (it goes to whoever has sat by it, wherever they are)
            List<DawnChickEntity> all = ow.getEntitiesByClass(DawnChickEntity.class, new Box(b).expand(30.0), e -> true);
            chick = all.isEmpty() ? null : all.get(0);
            return chick != null;
        });
        after(1, () -> {
            check("and knows who has sat by it", ow.getBlockState(b.add(0, 0, -2)).isAir() && chick.isTamed() && p.getUuid().equals(chick.getOwnerUuid()) && chick.cannotDespawn());
            p.teleport(ow, b.getX() + 0.5, b.getY(), b.getZ() + 0.5, 0.0F, 0.0F);
            p.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            p.setSneaking(true);
            check("it gets up on one's head", chick.interactMob(p, Hand.MAIN_HAND).isAccepted() && chick.perch() == p);
            p.setSneaking(false);
        });
        after(3, () -> {
            check("and stays there: " + chick.getPos().subtract(p.getPos()), chick.getY() > p.getY() + 1.3 && chick.getPos().subtract(p.getPos()).horizontalLength() < 0.1);
            chick.interactMob(p, Hand.MAIN_HAND);
            check("and down again", chick.perch() == null);
            zombie = EntityType.ZOMBIE.create(ow);
            zombie.refreshPositionAndAngles(b.getX() + 0.5, b.getY(), b.getZ() + 9.5, 0.0F, 0.0F);
            zombie.setPersistent();
            ow.spawnEntity(zombie);
            zombie.setAiDisabled(false);
            ow.getServer().getCommandManager().executeWithPrefix(ow.getServer().getCommandSource(), "time set 22990");
        });
        until("at sunrise it crows, and what cannot bear the sun catches fire", 400, () -> zombie.isOnFire() || zombie.isDead());
        after(2, () -> {
            zombie.discard();
            DevSelfTest.night();
            // (one whom the sun does nothing: it is the crow that burns it)
            zombie = EntityType.HUSK.create(ow);
            zombie.refreshPositionAndAngles(b.getX() + 0.5, b.getY(), b.getZ() + 6.5, 0.0F, 0.0F);
            zombie.setPersistent();
            zombie.setAiDisabled(true);
            ow.spawnEntity(zombie);
        });
        after(20, () -> {
            check("it does not crow by night", !zombie.isOnFire());
            ow.setTimeOfDay((ow.getTimeOfDay() / 24000L + 1L) * 24000L);
        });
        until("and so it does on a morning somebody has slept into", 40, () -> zombie.isOnFire());
        after(2, () -> {
            zombie.discard();
            DevSelfTest.night();
            count = ow.getEntitiesByClass(ItemEntity.class, new Box(b).expand(10.0), e -> e.getStack().isOf(QuietThings.EGG_ITEM)).size();
            chick.damage(ow.getDamageSources().magic(), 100.0F);
        });
        until("if the worst comes to the worst it is an egg again", 60, () -> ow.getEntitiesByClass(ItemEntity.class, new Box(b).expand(10.0), e -> e.getStack().isOf(QuietThings.EGG_ITEM)).size() == count + 1);
    }

    private static void garden(MinecraftServer server) {
        after(1, () -> {
            ground(4700);
            // two rows of wheat and one of carrots, half grown, and a ditch between
            for (int x = -2; x <= 2; x++) {
                for (int z = -1; z <= 2; z++) {
                    BlockPos q = b.add(x, 0, z);
                    ow.setBlockState(q.down(), z == 1 ? Blocks.WATER.getDefaultState() : Blocks.FARMLAND.getDefaultState().with(FarmlandBlock.MOISTURE, 7));
                    if (z != 1) {
                        ow.setBlockState(q, z == 2 ? Blocks.CARROTS.getDefaultState().with(CropBlock.AGE, 3) : Blocks.WHEAT.getDefaultState().with(CropBlock.AGE, 4 + (x + 2) % 3), 2);
                    }
                }
            }
            p.teleport(ow, b.getX() + 0.5, b.getY(), b.getZ() + 5.5, 0.0F, 0.0F);
        });
        after(4, () -> {
            Ward w = Ward.by(ow, b.add(0, 0, -3), p);
            check("by a bed of plants one watches over all of them", w instanceof Patch t && t.plants() == 15);
        });
        probe("the plants", () -> Ward.by(ow, b.add(0, 0, -3), p));
        after(1, () -> {
            check("there they are ripe already", duty.world.getBlockState(isl(0, 0, 0)).get(CropBlock.AGE) == 7 && duty.world.getBlockState(isl(1, 0, 2)).get(CropBlock.AGE) == 7 && duty.ward.left() == 1.0F);
            check("and here they are not", ow.getBlockState(b.add(0, 0, 2)).get(CropBlock.AGE) == 3);
            come(Hours.Who.MOTH, 0, 12);
        });
        until("a moth comes, sits down on one of them and eats", 700, () -> ((MothEntity)foe).state() == MothEntity.EATS && duty.ward.left() < 1.0F);
        after(1, () -> {
            was = duty.ward.left();
            Vec3d eats = foe.getPos();
            count = 0;
            strikes(foe, new ItemStack(QuietThings.PILLOW), 1.0F);
            at = eats;
        });
        after(3, () -> check("a pillow lays it on its back", ((MothEntity)foe).state() == MothEntity.LIES));
        after(1, () -> {
            BlockState less = null;
            for (int x = -2; x <= 2; x++) {
                for (int z = -1; z <= 2; z++) {
                    BlockState s = duty.world.getBlockState(isl(x, 0, z));
                    if (s.getBlock() instanceof CropBlock && s.get(CropBlock.AGE) < 7) {
                        less = s;
                        from = Vec3d.ofBottomCenter(isl(x, 0, z));
                    }
                }
            }
            check("one sees that somebody has been at it: " + less, less != null);
            check("a drop that falls there waters it", duty.splashed(from) && duty.ward.left() == 1.0F);
            check("and one that falls elsewhere does not", !duty.splashed(Vec3d.ofBottomCenter(isl(9, 0, 9))));
            duty.bites(from);
            check("bone meal helps as well", ((Patch)duty.ward).feeds(BlockPos.ofFloored(from.add(0.0, 0.3, 0.0))) && duty.ward.left() == 1.0F);
            come(Hours.Who.SNAIL, 0, 6);
        });
        until("a snail comes, and is at table", 2400, () -> ((SnailEntity)foe).state() == SnailEntity.EATS);
        until("and eats", 120, () -> duty.ward.left() < 1.0F);
        after(1, () -> {
            float h = foe.getHealth();
            check("struck it goes in", strikes(foe, new ItemStack(Items.IRON_SWORD), 4.0F) && foe.getHealth() < h);
            best = Math.round(foe.getHealth() * 10.0F);
        });
        after(3, () -> {
            check("and one may knock as one likes", ((SnailEntity)foe).state() == SnailEntity.HIDES && !strikes(foe, new ItemStack(Items.IRON_SWORD), 6.0F) && Math.round(foe.getHealth() * 10.0F) == best);
            strikes(foe, new ItemStack(QuietThings.PILLOW), 1.0F);
        });
        after(2, () -> {
            check("a pillow turns it over", ((SnailEntity)foe).state() == SnailEntity.LIES);
            float h = foe.getHealth();
            strikes(foe, new ItemStack(Items.IRON_SWORD), 3.0F);
            check("and then it feels it: " + (h - foe.getHealth()), h - foe.getHealth() > 4.5F);
        });
        after(4, () -> {
            p.teleport(duty.world, foe.getX() + 1.0, foe.getY(), foe.getZ(), 0.0F, 0.0F);
            p.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            check("one can take it up, house and all", foe.interact(p, Hand.MAIN_HAND).isAccepted() && SnailEntity.in(p) == foe);
        });
        after(3, () -> {
            check("and carry it about", foe.squaredDistanceTo(p) < 5.0 && !foe.damage(p.getDamageSources().playerAttack(p), 3.0F));
            count = light();
            Vec3d rim = Vec3d.ofBottomCenter(isl(27, 0, 0));
            p.teleport(duty.world, rim.x, rim.y, rim.z, -90.0F, 0.0F);
        });
        after(4, () -> ((SnailEntity)foe).thrown(p));
        until("and throw it over the rim", 300, () -> !duty.foes.containsValue(foe) && foe.isRemoved());
        after(2, () -> {
            check("and that is that", light() > count - 1);
            p.teleport(ow, b.getX() + 0.5, b.getY(), b.getZ() + 5.5, 0.0F, 0.0F);
            // one of them is eaten altogether
            for (int n = 0; n < Patch.MOUTHFULS; n++) {
                duty.bites(Vec3d.ofBottomCenter(isl(0, 0, 0)));
            }
            check("what has been eaten altogether is gone", duty.world.getBlockState(isl(0, 0, 0)).isAir() && ((Patch)duty.ward).plants() <= 14);
            count = ((Patch)duty.ward).plants();
        });
        close();
        after(4, () -> {
            int giants = 0;
            for (int x = -2; x <= 2; x++) {
                for (int z = -1; z <= 2; z++) {
                    giants += ow.getBlockState(b.add(x, 0, z)).isOf(QuietThings.GIANT) ? 1 : 0;
                }
            }
            check("what is left has grown to twice its size: " + giants + " of " + count, giants == count && giants > 8);
            check("and what was eaten there is here as it was", ow.getBlockState(b.add(0, 0, 0)).isOf(Blocks.WHEAT));
            BlockPos q = b.add(1, 0, 2);
            check("it is known what it was", ow.getBlockEntity(q) instanceof GiantCropBlock.Was g && g.was().isOf(Blocks.CARROTS) && g.was().get(CropBlock.AGE) == 7);
            int many = 0, one = 0;
            for (int n = 0; n < 40; n++) {
                many += Block.getDroppedStacks(ow.getBlockState(q), ow, q, ow.getBlockEntity(q)).stream().filter(s -> s.isOf(Items.CARROT)).mapToInt(ItemStack::getCount).sum();
                one += Block.getDroppedStacks(Blocks.CARROTS.getDefaultState().with(CropBlock.AGE, 7), ow, q, null).stream().filter(s -> s.isOf(Items.CARROT)).mapToInt(ItemStack::getCount).sum();
            }
            check("and bears twice as much: " + many + " to " + one, many > one * 1.7 && many < one * 2.3);
        });
    }

    private static void chair() {
        after(1, () -> {
            BlockPos q = b.add(6, 0, 0);
            ow.setBlockState(q, QuietThings.CHAIR.getDefaultState());
            ((ChairBlock.Kept)ow.getBlockEntity(q)).owner = p.getUuid();
            p.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            p.setSneaking(true);
            net.minecraft.util.hit.BlockHitResult hit = new net.minecraft.util.hit.BlockHitResult(Vec3d.ofCenter(q), Direction.UP, q, false);
            check("a chair is a chair", !ow.getBlockState(q).onUse(ow, p, Hand.MAIN_HAND, hit).isAccepted() && ow.getBlockState(q).isOf(QuietThings.CHAIR));
            DreamerState.of(p).bump(Quiet.WATCHES, Quiet.VETERAN);
            check("till one has stood a hundred watches", ow.getBlockState(q).onUse(ow, p, Hand.MAIN_HAND, hit).isAccepted() && ow.getBlockState(q).isAir() && p.getInventory().count(QuietThings.FOLDING) == 1);
            p.setSneaking(false);
            p.teleport(ow, b.getX() + 8.5, b.getY(), b.getZ() + 0.5, 0.0F, 0.0F);
        });
        after(10, () -> {
            p.setOnGround(true);
            int slot = p.getInventory().getSlotWithStack(new ItemStack(QuietThings.FOLDING));
            p.getInventory().selectedSlot = Math.max(0, Math.min(8, slot));
            check("then one can sit down wherever one is", QuietThings.FOLDING.use(ow, p, Hand.MAIN_HAND).getResult().isAccepted() && p.hasVehicle() && ow.getBlockState(b.add(8, 0, 0)).isOf(QuietThings.CHAIR) && p.getInventory().count(QuietThings.FOLDING) == 0);
            check("and the Sleepless give the bed of such a one a wide berth", Quiet.shunned(ow.getServer(), p.getUuid()) && !Quiet.shunned(ow.getServer(), UUID.randomUUID()));
        });
        after(30, () -> {
            check("it stands there as long as one sits", ow.getBlockState(b.add(8, 0, 0)).isOf(QuietThings.CHAIR));
            p.stopRiding();
        });
        until("and is in one's pocket when one gets up", 80, () -> ow.getBlockState(b.add(8, 0, 0)).isAir() && p.getInventory().count(QuietThings.FOLDING) == 1);
        after(1, () -> note("the things have been seen to"));
    }
}
