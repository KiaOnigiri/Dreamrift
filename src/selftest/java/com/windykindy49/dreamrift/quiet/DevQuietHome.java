package com.windykindy49.dreamrift.quiet;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.until;
import static com.windykindy49.dreamrift.quiet.DevQuiet.note;
import static com.windykindy49.dreamrift.quiet.DevQuiet.ow;

import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Slumber;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.guard.Fitted;
import com.windykindy49.dreamrift.quiet.block.NightLightBlock;
import com.windykindy49.dreamrift.quiet.block.VaneBlock;
import com.windykindy49.dreamrift.quiet.entity.CockerelEntity;
import com.windykindy49.dreamrift.quiet.entity.WatchmanEntity;
import com.windykindy49.dreamrift.quiet.guards.WatchCatEntity;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.CatEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.VillagerProfession;

/** q8: what of the quiet hour there is in the waking world. Who sleeps badly and who is rested, the two guards made after plans and the cat on duty, the man with the cart, the things of whoever watches, the weathervane, and what opens the book. */
final class DevQuietHome {
    static BlockPos b;
    static ServerPlayerEntity p;
    static VillagerEntity v;
    static MobEntity foe, other, second;
    static CatEntity cat;
    static WatchmanEntity man;
    static CockerelEntity cock;
    static int price, count;
    static float was;
    static String entry;

    private DevQuietHome() {
    }

    private static net.minecraft.util.ActionResult use(BlockPos at, ItemStack with) {
        p.setStackInHand(Hand.MAIN_HAND, with);
        BlockState s = ow.getBlockState(at);
        return s.onUse(ow, p, Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(at), Direction.UP, at, false));
    }

    private static <T extends MobEntity> T put(EntityType<T> type, double x, double z) {
        T e = type.create(ow);
        e.refreshPositionAndAngles(b.getX() + 0.5 + x, b.getY(), b.getZ() + 0.5 + z, 0.0F, 0.0F);
        e.setPersistent();
        ow.spawnEntity(e);
        return e;
    }

    private static int asks() {
        // (what the first thing on their list costs just now, for whoever opens it)
        TradeOffer o = v.getOffers().get(0);
        o.clearSpecialPrice();
        Restless.prices(v);
        return o.getAdjustedFirstBuyItem().getCount();
    }

    static void script(MinecraftServer server) {
        after(1, () -> {
            DevSelfTest.night();
            b = new BlockPos(5100, 150, 1500);
            DevHouses.hold(ow, b, true);
            DevHouses.land(ow, b, 33);
            p = DevQuiet.guest(server, "Neighbour", b);
            // (those who come here for the sake of the guards are not to have the better of them)
            p.getAbilities().invulnerable = true;
        });
        restless();
        guards();
        cart();
        gear(server);
        vane();
        after(1, () -> note("the waking world has been seen to"));
    }

    // ------------------------------------------------------------------------------------------------ who sleeps badly, and who is rested

    private static void restless() {
        after(2, () -> {
            v = put(EntityType.VILLAGER, 2.0, 0.0);
            v.setVillagerData(v.getVillagerData().withProfession(VillagerProfession.FARMER));
            v.setExperience(1);
            v.setAiDisabled(true);
            check("a farmer has something to sell", !v.getOffers().isEmpty());
            v.getOffers().clear();
            v.getOffers().add(new TradeOffer(new ItemStack(Items.EMERALD, 10), new ItemStack(Items.BREAD, 6), 16, 1, 0.05F));
            price = asks();
            v.addCommandTag(Restless.BADLY);
            check("one who has slept badly wants more for it: " + price + " " + asks(), price == 10 && asks() == 14);
            Restless.rests(v);
            check("one who is rested wants less: " + asks(), asks() == 7 && Restless.well(v) && !Restless.badly(v));
            check("and has something to sell that they never sold before: " + v.getOffers().size(), v.getOffers().size() == 2 && Rested.rare(v.getOffers().get(1)));
            Restless.rests(v);
            check("only one, however often one sits by them", v.getOffers().size() == 2);
            // a week later
            v.getCommandTags().removeIf(s -> s.startsWith(Restless.WELL + "."));
            v.addCommandTag(Restless.WELL + "." + (ow.getTime() - 1L));
        });
        until("after a week it is as it was", 120, () -> v.getOffers().size() == 1 && !Restless.well(v));
        after(1, () -> {
            check("and so is the price", asks() == 10);
            // out of so many of them some sleep badly, and always the same ones on the same night
            int badly = 0, children = 0, many = 400;
            try {
                java.lang.reflect.Method falls = Restless.class.getDeclaredMethod("falls", VillagerEntity.class, long.class);
                falls.setAccessible(true);
                VillagerEntity some = EntityType.VILLAGER.create(ow), child = EntityType.VILLAGER.create(ow);
                child.setBaby(true);
                boolean same = true;
                for (long day = 0; day < many; day++) {
                    boolean is = (boolean)falls.invoke(null, some, day);
                    same &= is == (boolean)falls.invoke(null, some, day);
                    badly += is ? 1 : 0;
                    children += (boolean)falls.invoke(null, child, day) ? 1 : 0;
                }
                check("one night in five is a bad one, and for children two: " + badly + " " + children + " of " + many, same && badly > 50 && badly < 115 && children > 115 && children < 210);
            } catch (ReflectiveOperationException e) {
                check("one can ask who sleeps badly: " + e, false);
            }
            ow.setBlockState(b.add(5, 0, 0), QuietThings.NIGHT_LIGHT.getDefaultState());
            check("nobody has a bad night by a night light", NightLightBlock.near(ow, b.add(2, 0, 0)) && !NightLightBlock.near(ow, b.add(2, 0, 14)));
            v.discard();
        });
        // ---- somebody looks in on them by night
        after(2, () -> {
            entry = "quiet_restless";
            check("the book says nothing of it yet", !Sonnik.knows(DreamerState.of(p), entry));
            BlockPos bed = b.add(-6, 0, 0);
            DevHouses.bed(ow, bed);
            v = DevHouses.sleeper(ow, bed, false, VillagerProfession.FARMER);
            v.addCommandTag(Restless.BADLY);
            v.addCommandTag("dreamrift.night." + (ow.getTimeOfDay() + 12000L) / 24000L);
            p.teleport(ow, b.getX() - 1.5, b.getY(), b.getZ() + 0.5, 90.0F, 10.0F);
        });
        until("whoever sees one of them finds a page about it, and one about the chair", 120, () -> Sonnik.knows(DreamerState.of(p), entry) && Sonnik.knows(DreamerState.of(p), "quiet_chair"));
        after(1, () -> v.discard());
    }

    // ------------------------------------------------------------------------------------------------ those who stand guard

    private static void guards() {
        after(1, () -> {
            ow.setBlockState(b, QuietThings.THROWER.getDefaultState());
            QuietThings.THROWER.onPlaced(ow, b, ow.getBlockState(b), p, new ItemStack(QuietThings.THROWER_ITEM));
            p.teleport(ow, b.getX() + 0.5, b.getY(), b.getZ() - 3.5, 0.0F, 0.0F);
            foe = put(EntityType.HUSK, 0.0, 11.0);
            was = foe.getHealth();
        });
        until("the thrower throws at whoever comes", 260, () -> foe.getHealth() < was || !foe.isAlive());
        after(1, () -> {
            foe.discard();
            // with a boss about it stands idle
            cock = QuietThings.COCKEREL.create(ow);
            cock.refreshPositionAndAngles(b.getX() + 0.5, b.getY() + 30.0, b.getZ() + 0.5, 0.0F, 0.0F);
            cock.setAiDisabled(true);
            cock.setNoGravity(true);
            ow.spawnEntity(cock);
            foe = put(EntityType.HUSK, 0.0, 9.0);
            foe.setAiDisabled(true);
        });
        after(20, () -> was = foe.getHealth());
        after(200, () -> {
            check("while a boss is about it does nothing", foe.getHealth() == was && foe.isAlive());
            cock.discard();
        });
        until("and after that it goes on", 260, () -> foe.getHealth() < was || !foe.isAlive());
        after(1, () -> foe.discard());
        after(70, () -> {
            p.teleport(ow, b.getX() + 0.5, b.getY() + 1.0, b.getZ() + 0.5, 0.0F, 0.0F);
            was = (float)p.getY();
            check("somebody who climbs on to it is thrown up", use(b, ItemStack.EMPTY).isAccepted() && p.getVelocity().y > 1.0);
            p.setVelocity(Vec3d.ZERO);
            p.teleport(ow, b.getX() + 0.5, b.getY(), b.getZ() - 5.5, 0.0F, 0.0F);
            ow.removeBlock(b, false);
            // ---- the box
            ow.setBlockState(b, QuietThings.SINGER.getDefaultState());
            QuietThings.SINGER.onPlaced(ow, b, ow.getBlockState(b), p, new ItemStack(QuietThings.SINGER_ITEM));
            foe = put(EntityType.HUSK, 2.0, 2.0);
            check("a box that is not wound is silent", ow.getBlockState(b).getComparatorOutput(ow, b) == 0);
            check("one winds it", use(b, ItemStack.EMPTY).isAccepted() && ow.getBlockState(b).getComparatorOutput(ow, b) > 0);
        });
        until("whoever listens to it falls asleep", 260, () -> {
            foe.setTarget(null);
            if (foe.squaredDistanceTo(Vec3d.ofCenter(b)) > 36.0) {
                foe.refreshPositionAfterTeleport(b.getX() + 2.5, b.getY(), b.getZ() + 2.5);
            }
            return Slumber.sleeps(foe) || foe.isAiDisabled() || com.windykindy49.dreamrift.guard.Mind.of(foe).way() == com.windykindy49.dreamrift.guard.Mind.Way.ASLEEP;
        });
        until("and when the spring has run down it is silent again", 900, () -> ow.getBlockState(b).getComparatorOutput(ow, b) == 0);
        // ---- the cat
        after(1, () -> {
            foe.discard();
            ow.removeBlock(b, false);
            ow.setBlockState(b, QuietThings.CAT_POST.getDefaultState());
            check("without a cat of one's own the cushion stays empty", use(b, ItemStack.EMPTY) == net.minecraft.util.ActionResult.CONSUME);
            cat = put(EntityType.CAT, 3.0, 0.0);
            cat.setOwner(p);
            cat.setCollarColor(DyeColor.LIME);
            cat.setCustomName(net.minecraft.text.Text.literal("Murr"));
            check("a cat that is shown it goes on duty", use(b, ItemStack.EMPTY).isAccepted() && cat.isRemoved());
        });
        until("it sits there, and is the same cat", 200, () -> {
            List<WatchCatEntity> all = ow.getEntitiesByClass(WatchCatEntity.class, new Box(b).expand(8.0), e -> e.isAlive());
            other = all.isEmpty() ? null : all.get(0);
            return other instanceof WatchCatEntity w && w.getCollarColor() == DyeColor.LIME && w.hasCustomName() && w.squaredDistanceTo(Vec3d.ofCenter(b)) < 1.5;
        });
        // (one that has been away while another came in its place)
        after(1, () -> {
            net.minecraft.nbt.NbtCompound n = new net.minecraft.nbt.NbtCompound();
            ((WatchCatEntity)other).writeCustomDataToNbt(n);
            WatchCatEntity c = QuietThings.WATCH_CAT.create(ow);
            c.readCustomDataFromNbt(n);
            c.refreshPositionAndAngles(b.getX() + 3.5, b.getY(), b.getZ() + 0.5, 0.0F, 0.0F);
            ow.spawnEntity(c);
            second = c;
        });
        until("there is one cat to a cushion", 40, () -> second.isRemoved() && other.isAlive());
        after(1, () -> foe = put(EntityType.SILVERFISH, 4.0, 2.0));
        until("it sees to whatever is small and creeps", 400, () -> !foe.isAlive());
        after(1, () -> ow.breakBlock(b, true, p));
        until("take the cushion away, and one has one's own cat again", 60, () -> {
            List<CatEntity> all = ow.getEntitiesByClass(CatEntity.class, new Box(b).expand(10.0), e -> e.isAlive() && !(e instanceof WatchCatEntity));
            return !all.isEmpty() && all.get(0).isOwner(p) && all.get(0).getCollarColor() == DyeColor.LIME && !other.isAlive();
        });
        after(1, () -> ow.getEntitiesByClass(Entity.class, new Box(b).expand(12.0), e -> e instanceof CatEntity || e instanceof net.minecraft.entity.ItemEntity).forEach(Entity::discard));
    }

    // ------------------------------------------------------------------------------------------------ the man with the cart

    private static void cart() {
        after(1, () -> {
            Dreamer d = DreamerState.of(p);
            check("at first he has eight things on his cart, without a lens that nobody could use nine", Payday.offers(d, ow.random).size() == (Fitted.known(QuietGear.LENS) ? 8 : 7));
            d.bump(Quiet.WATCHES, 7);
            check("and more of them the longer one has been at it", Payday.offers(d, ow.random).size() == (Fitted.known(QuietGear.LENS) ? 12 : 11));
            for (Payday.Good g : Payday.goods()) {
                check("he sells what there is: " + g.what().get(0), !g.what().isEmpty() && g.what().stream().noneMatch(ItemStack::isEmpty) && g.hours() > 0 && g.hours() <= 64);
            }
            d.bump(Quiet.WATCHES, -7);
            BlockPos chair = b.add(4, 0, 4);
            ow.setBlockState(chair, QuietThings.CHAIR.getDefaultState());
            Payday.comes(ow, chair);
            List<WatchmanEntity> all = ow.getEntitiesByClass(WatchmanEntity.class, new Box(b).expand(40.0), e -> true);
            man = all.isEmpty() ? null : all.get(0);
            check("in the morning he comes along with his cart", man != null);
            check("from some way off: " + Math.sqrt(man.squaredDistanceTo(Vec3d.ofCenter(chair))), man.squaredDistanceTo(Vec3d.ofCenter(chair)) > 64.0);
            Payday.comes(ow, chair);
            check("and only one of him", ow.getEntitiesByClass(WatchmanEntity.class, new Box(b).expand(40.0), e -> true).size() == 1);
        });
        until("as far as the chair", 700, () -> man.squaredDistanceTo(Vec3d.ofCenter(b.add(4, 0, 4))) < 16.0);
        after(2, () -> {
            p.teleport(ow, man.getX() + 1.5, man.getY(), man.getZ(), 0.0F, 0.0F);
            p.setStackInHand(Hand.MAIN_HAND, new ItemStack(QuietGear.HOUR, 20));
            check("one can trade with him", man.interact(p, Hand.MAIN_HAND).isAccepted() && man.getCustomer() == p && !man.getOffers().isEmpty());
            TradeOffer o = man.getOffers().get(1);
            check("he takes silver hours", o.getOriginalFirstBuyItem().isOf(QuietGear.HOUR) && o.getSellItem().isOf(ModItems.DREAM_THREAD));
            man.trade(o);
            p.closeHandledScreen();
            check("nobody harms him", !man.damage(ow.getDamageSources().playerAttack(p), 4.0F) || man.getHealth() > 0.0F);
        });
        after(2, () -> {
            man.discard();
            // a low room with carpets from wall to wall, and nowhere a door that is open
            BlockPos low = b.add(-14, 0, -14);
            for (BlockPos q : BlockPos.iterate(low.add(-4, -1, -4), low.add(4, 3, 4))) {
                int y = q.getY() - low.getY();
                boolean wall = Math.abs(q.getX() - low.getX()) == 4 || Math.abs(q.getZ() - low.getZ()) == 4;
                ow.setBlockState(q, (y == -1 || y == 3 || wall ? Blocks.OAK_PLANKS : y == 0 ? Blocks.BLUE_CARPET : Blocks.AIR).getDefaultState());
            }
            ow.setBlockState(low, QuietThings.CHAIR.getDefaultState());
            Payday.comes(ow, low);
            List<WatchmanEntity> all = ow.getEntitiesByClass(WatchmanEntity.class, new Box(low).expand(40.0), e -> true);
            check("where every door is shut there is one of him all the same", all.size() == 1);
            Vec3d off = all.get(0).getPos().subtract(Vec3d.ofBottomCenter(low));
            check("in the room, on its carpet, and neither on the roof nor on the chair: " + off, Math.abs(off.y) < 0.2 && off.horizontalLength() > 0.9 && Math.abs(off.x) < 4.0 && Math.abs(off.z) < 4.0);
            all.forEach(Entity::discard);
        });
    }

    // ------------------------------------------------------------------------------------------------ what one wears

    private static void gear(MinecraftServer server) {
        after(1, () -> {
            ItemStack boots = new ItemStack(Items.IRON_BOOTS);
            p.equipStack(EquipmentSlot.FEET, boots);
            p.setStackInHand(Hand.MAIN_HAND, new ItemStack(QuietGear.FELT, 2));
            check("in boots one is heard", !QuietGear.felted(p));
            check("felt goes under them", QuietGear.FELT.use(ow, p, Hand.MAIN_HAND).getResult().isAccepted() && QuietGear.felted(p) && p.getMainHandStack().getCount() == 1 && QuietGear.felted(p.getEquippedStack(EquipmentSlot.FEET)));
            check("and not a second time", !QuietGear.FELT.use(ow, p, Hand.MAIN_HAND).getResult().isAccepted() && p.getMainHandStack().getCount() == 1);
            count = 0;
            p.setStackInHand(Hand.MAIN_HAND, new ItemStack(QuietGear.PLUGS));
            check("plugs do nothing in one's hand", !QuietGear.plugged(p));
            QuietGear.PLUGS.use(ow, p, Hand.MAIN_HAND);
            check("but in one's ears", QuietGear.plugged(p));
            QuietGear.PLUGS.use(ow, p, Hand.MAIN_HAND);
            check("and out again", !QuietGear.plugged(p));
            p.equipStack(EquipmentSlot.HEAD, new ItemStack(QuietGear.MASK));
            check("in a mask one may sleep by day", QuietGear.masked(p) && net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents.ALLOW_SLEEP_TIME.invoker().allowSleepTime(p, b, false).isAccepted());
            p.equipStack(EquipmentSlot.HEAD, ItemStack.EMPTY);
            check("without one, not", !net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents.ALLOW_SLEEP_TIME.invoker().allowSleepTime(p, b, false).isAccepted());
            // the feed makes anything grow
            ow.setBlockState(b.down(), Blocks.FARMLAND.getDefaultState());
            ow.setBlockState(b, Blocks.WHEAT.getDefaultState());
            p.setStackInHand(Hand.MAIN_HAND, new ItemStack(QuietGear.FEED, 2));
            QuietGear.FEED.useOnBlock(new net.minecraft.item.ItemUsageContext(p, Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(b), Direction.UP, b, false)));
            check("dust off the moon makes wheat ripe at once: " + ow.getBlockState(b), ow.getBlockState(b).isOf(Blocks.WHEAT) && ow.getBlockState(b).get(net.minecraft.block.CropBlock.AGE) == 7 && p.getMainHandStack().getCount() == 1);
            ow.removeBlock(b, false);
            // a rattle: everybody goes to see what that is
            foe = put(EntityType.HUSK, 8.0, 0.0);
            foe.setTarget(null);
            p.teleport(ow, b.getX() + 0.5, b.getY(), b.getZ() + 0.5, 0.0F, 0.0F);
            p.setStackInHand(Hand.MAIN_HAND, new ItemStack(QuietGear.RATTLE));
            check("a rattle is heard", QuietGear.RATTLE.use(ow, p, Hand.MAIN_HAND).getResult().isAccepted() && com.windykindy49.dreamrift.guard.Mind.of(foe).way() == com.windykindy49.dreamrift.guard.Mind.Way.CALLED);
            foe.discard();
            // and a cap
            other = ModEntities.SLEEPLESS.create(ow);
            p.equipStack(EquipmentSlot.HEAD, new ItemStack(QuietGear.CAP));
            other.refreshPositionAndAngles(b.getX() + 0.5, b.getY(), b.getZ() + 5.5, 180.0F, 0.0F);
            ow.spawnEntity(other);
            other.setPersistent();
        });
        after(100, () -> {
            check("in a cap the Sleepless take one for one of their own", ((HostileEntity)other).getTarget() == null);
            p.equipStack(EquipmentSlot.HEAD, ItemStack.EMPTY);
        });
        after(1, () -> other.discard());
        // ---- the book, and the deeds
        after(1, () -> {
            p.getInventory().clear();
            p.getInventory().setStack(3, new ItemStack(QuietGear.RATTLE));
            p.getInventory().setStack(4, new ItemStack(QuietThings.THROWER_ITEM));
            // (as if they had sat by the egg of a friend before they had one of their own)
            QuietLearn.learn(p, "egg");
            p.getInventory().setStack(5, new ItemStack(QuietThings.EGG_ITEM));
            check("nothing is said of what one has never had", !Sonnik.knows(DreamerState.of(p), "quiet_box"));
        });
        after(1, () -> note("they are " + (p.isAlive() ? "alive" : "dead") + ", there " + server.getPlayerManager().getPlayerList().contains(p) + ", asleep " + com.windykindy49.dreamrift.core.SleepManager.isAsleep(p)));
        until("what one has in one's pocket opens its page", 80, () -> Sonnik.knows(DreamerState.of(p), "quiet_gear") && Sonnik.knows(DreamerState.of(p), "quiet_thrower"));
        after(1, () -> {
            net.minecraft.advancement.Advancement a = server.getAdvancementLoader().get(com.windykindy49.dreamrift.Dreamrift.id("quiet/thrower")), root = server.getAdvancementLoader().get(com.windykindy49.dreamrift.Dreamrift.id("quiet/root"));
            check("and does its deed", a != null && root != null && p.getAdvancementTracker().getProgress(a).isDone() && p.getAdvancementTracker().getProgress(root).isDone());
            check("though its page has been open for long", p.getAdvancementTracker().getProgress(server.getAdvancementLoader().get(com.windykindy49.dreamrift.Dreamrift.id("quiet/egg"))).isDone());
            check("a deed is done once", !QuietLearn.grant(p, "thrower") && !QuietLearn.grant(p, "nothing_of_the_kind"));
            p.getInventory().clear();
        });
    }

    // ------------------------------------------------------------------------------------------------ the weathervane

    private static void vane() {
        after(1, () -> {
            ow.setBlockState(b, QuietThings.VANE.getDefaultState());
            check("by day and by night it is silent", !ow.getBlockState(b).get(VaneBlock.CROWS));
            ow.setTimeOfDay(ow.getTimeOfDay() / 24000L * 24000L + 23990L);
        });
        until("at six it crows, and a comparator hears it", 60, () -> ow.getBlockState(b).get(VaneBlock.CROWS) && ow.getBlockState(b).getComparatorOutput(ow, b) > 0);
        until("once", 80, () -> !ow.getBlockState(b).get(VaneBlock.CROWS));
        after(1, DevSelfTest::night);
        // (as it is when everybody has slept)
        after(5, () -> ow.setTimeOfDay((ow.getTimeOfDay() / 24000L + 1L) * 24000L));
        until("and so it does on a morning somebody has slept into", 20, () -> ow.getBlockState(b).get(VaneBlock.CROWS));
        after(1, () -> {
            ow.removeBlock(b, false);
            DevSelfTest.night();
        });
    }
}
