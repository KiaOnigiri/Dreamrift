package com.windykindy49.dreamrift.deep;

import static com.windykindy49.dreamrift.DevDeepDoor.after;
import static com.windykindy49.dreamrift.DevDeepDoor.check;
import static com.windykindy49.dreamrift.DevDeepDoor.note;
import static com.windykindy49.dreamrift.DevDeepDoor.until;
import static com.windykindy49.dreamrift.deep.DevDeep6.at;
import static com.windykindy49.dreamrift.deep.DevDeep6.done;
import static com.windykindy49.dreamrift.deep.DevDeep6.look;
import static com.windykindy49.dreamrift.deep.DevDeep6.put;
import static com.windykindy49.dreamrift.deep.DevDeep6.sleep;

import com.windykindy49.dreamrift.DevDeepDoor;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.deep.block.AnchorBlocks.Anchor;
import com.windykindy49.dreamrift.deep.entity.AnchormanEntity;
import com.windykindy49.dreamrift.deep.entity.AnglerEntity;
import com.windykindy49.dreamrift.deep.entity.BellEntity;
import com.windykindy49.dreamrift.deep.entity.FerrywomanEntity;
import com.windykindy49.dreamrift.deep.entity.GoldfishEntity;
import com.windykindy49.dreamrift.deep.entity.HarpoonEntity;
import com.windykindy49.dreamrift.deep.entity.HookEntity;
import com.windykindy49.dreamrift.deep.entity.LooseDreamEntity;
import com.windykindy49.dreamrift.deep.entity.PassingEntity;
import com.windykindy49.dreamrift.deep.entity.SilenceEntity;
import com.windykindy49.dreamrift.deep.entity.SparkEntity;
import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.block.SculkSensorBlock;
import net.minecraft.block.enums.SculkSensorPhase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.event.GameEvent;

/** The seventh sitting: who lives in the fourth and the fifth layer, and what one has against them: the anchorman and his weak link, the dream that came loose, harpoons, sounders, the anglers' spelling, the one who goes by, the goldfish, a bottle of silence. */
public final class DevDeep7 {
    private static ServerPlayerEntity p;
    private static ServerWorld deep;
    private static Ocean ocean;
    private static AnchormanEntity crab;
    private static HookEntity hook;
    private static LooseDreamEntity dream;
    private static HarpoonEntity harpoon;
    private static AnglerEntity angler;
    private static PassingEntity passing;
    private static GoldfishEntity fish;
    private static BellEntity bell;
    private static MobEntity mob;
    private static float before, was;
    private static double far;
    private static BlockPos spot;
    private static final int GX = DeepField.GLADES[0][0], GZ = DeepField.GLADES[0][1];

    private DevDeep7() {
    }

    private static <T extends Entity> List<T> all(Class<T> kind, double r) {
        return deep.getEntitiesByClass(kind, new Box(p.getPos(), p.getPos()).expand(r), e -> !e.isRemoved());
    }

    private static <T extends Entity> T spawn(net.minecraft.entity.EntityType<T> type, double dx, double y, double dz, float yaw) {
        T e = type.create(deep);
        e.refreshPositionAndAngles(ocean.x() + dx, y, ocean.z() + dz, yaw, 0.0F);
        deep.spawnEntity(e);
        return e;
    }

    private static void clean() {
        for (Entity e : deep.getOtherEntities(p, new Box(ocean.x() - 260, Deep.LOW, ocean.z() - 260, ocean.x() + 260, Deep.SURFACE - 8, ocean.z() + 260), e -> !(e instanceof net.minecraft.entity.player.PlayerEntity) && !(e instanceof BellEntity))) {
            e.discard();
        }
    }

    private static void well() {
        p.setHealth(p.getMaxHealth());
        p.timeUntilRegen = 0;
        p.hurtTime = 0;
        p.getHungerManager().setFoodLevel(20);
        Diver.of(p).memory = Diver.of(p).most();
    }

    /** So much of a blow of ten gets through to it. */
    private static float through(LivingEntity e) {
        e.timeUntilRegen = 0;
        e.hurtTime = 0;
        float h = e.getHealth();
        e.damage(p.getDamageSources().playerAttack(p), 10.0F);
        float lost = h - e.getHealth();
        e.setHealth(h);
        return lost;
    }

    public static void script(MinecraftServer server) {
        after(5, () -> {
            p = DevDeepDoor.player();
            DevDeep6.p = p;
            deep = Deep.world(server);
            DevDeep6.deep = deep;
            if (SleepManager.isAsleep(p)) {
                SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            com.windykindy49.dreamrift.core.DreamerState.of(p).bump(com.windykindy49.dreamrift.plane.Nest.WINS, 1);
            DevDeepDoor.night();
            p.getInventory().clear();
            sleep(p);
            ocean = Ocean.of(p);
            DevDeep6.ocean = ocean;
            Diver d = Diver.of(p);
            d.newNight(p);
            d.deeds &= ~(8 | 16);
            ocean.anchor = null;
            ocean.moored = null;
            ocean.things = 0;
            DeepLife.CRABS = 0;
            DeepLife.ANGLERS = 0;
            put(p, GX + 0.5, Anchorage.Y + 1, GZ + 0.5);
            clean();
        });
        crab(server);
        dream(server);
        harpoons(server);
        silence(server);
        things(server);
        after(5, () -> {
            DeepLife.CRABS = 2;
            DeepLife.ANGLERS = 2;
            clean();
            Diver.of(p).deeds = 0;
            Diver.of(p).parts = 0;
            Diver.of(p).save();
            p.getInventory().clear();
            p.stopRiding();
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
        });
    }

    // ---- the anchorman
    private static void crab(MinecraftServer server) {
        DevDeepDoor.there(2);
        after(10, () -> {
            well();
            put(p, GX + 0.5, Anchorage.Y + 2, GZ - 5.5);
            crab = spawn(DeepThings.ANCHORMAN, GX + 0.5, Anchorage.Y + 1, GZ + 5.5, 180.0F);
        });
        until("an anchorman throws his hook at whoever is near", 300, () -> crab.mode() == AnchormanEntity.THROWS || !all(HookEntity.class, 60.0).isEmpty());
        until("the hook catches them", 200, () -> {
            hook = all(HookEntity.class, 60.0).stream().findFirst().orElse(null);
            return hook != null && hook.caught() == p;
        });
        after(1, () -> {
            check("whoever is caught hangs on the hook, and he begins to haul", () -> hook.caught() == p && crab.mode() == AnchormanEntity.HAULS);
            far = p.distanceTo(crab);
            before = through(crab);
            note("a blow of ten takes " + before + " of his health while his shell is shut");
        });
        until("one is hauled in", 200, () -> {
            DevDeepDoor.lives(p, true);
            return p.distanceTo(crab) < far - 3.0;
        });
        after(1, () -> {
            check("and he has not let go meanwhile", () -> hook.caught() == p && hook.hits() == 0);
            hook.damage(p.getDamageSources().playerAttack(p), 4.0F);
            hook.damage(p.getDamageSources().playerAttack(p), 4.0F);
            check("two blows at once are one", () -> hook.hits() == 1);
        });
        until("three blows break the weak link", 40, () -> {
            hook.damage(p.getDamageSources().playerAttack(p), 4.0F);
            return hook.isRemoved();
        });
        until("and his own anchor comes down on him", 60, () -> crab.mode() == AnchormanEntity.LIES);
        after(1, () -> {
            float open = through(crab);
            note("while he lies under it a blow of ten takes " + open);
            check("under his anchor his shell stands open: a blow lands whole, and shut it lets a quarter through", () -> open > 6.0F && before < open * 0.4F);
            check("there is a deed for it", () -> done(server, "deep/own_anchor"));
        });
        until("after a while he gets up again", AnchormanEntity.LIES_FOR + 20, () -> crab.mode() != AnchormanEntity.LIES);
        after(1, () -> {
            well();
            crab.setHealth(1.0F);
            crab.timeUntilRegen = 0;
            spot = crab.getBlockPos();
            crab.damage(p.getDamageSources().playerAttack(p), 40.0F);
            check("he can be beaten", () -> crab.isDead());
        });
        until("his anchor stays lying in the Forest", 80, () -> ocean.anchor != null);
        after(5, () -> {
            check("it lies where he fell, and is free", () -> deep.getBlockState(ocean.anchor).isOf(DeepThings.ANCHOR) && deep.getBlockState(ocean.anchor).get(Anchor.FREE) && ocean.anchor.isWithinDistance(spot, 8.0));
            check("he leaves shackles and tethers", () -> all(ItemEntity.class, 40.0).stream().anyMatch(i -> i.getStack().isOf(DeepThings.SHACKLE)) && all(ItemEntity.class, 40.0).stream().anyMatch(i -> i.getStack().isOf(DeepThings.TETHER_ITEM)));
            check("the deed for him is given, and for a while no other comes", () -> done(server, "deep/anchorman") && ocean.crabsRest > deep.getTime());
        });
    }

    // ---- the dream that came loose
    private static void dream(MinecraftServer server) {
        after(5, () -> {
            clean();
            well();
            put(p, 34.5, Anchorage.Y + 60, 6.5);
        });
        until("her dream drifts over the chains", 200, () -> {
            dream = all(LooseDreamEntity.class, 240.0).stream().findFirst().orElse(null);
            return dream != null;
        });
        after(1, () -> {
            note("it floats at " + (dream.getY() - Anchorage.Y) + " over the ground");
            check("there is one of it, high over the tops of the chains", () -> all(LooseDreamEntity.class, 260.0).size() == 1 && dream.getY() > Anchorage.Y + 80);
            p.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            p.teleport(deep, dream.getX(), dream.getY(), dream.getZ(), 0.0F, 0.0F);
            dream.interact(p, Hand.MAIN_HAND);
            check("one takes hold of the end of its chain with an empty hand", () -> dream.holder() == p);
            // (most of the way is left out)
            dream.setPosition(ocean.anchor.getX() + 14.5, ocean.anchor.getY() + 16.0, ocean.anchor.getZ() + 6.5);
            p.teleport(deep, dream.getX(), dream.getY(), dream.getZ(), 0.0F, 0.0F);
            far = 0.0;
        });
        until("led by the hand it comes to a free anchor, and ties itself up", 600, () -> {
            if (dream.mooring()) {
                return true;
            }
            Vec3d way = new Vec3d(ocean.anchor.getX() + 0.5, ocean.anchor.getY() + 1.5, ocean.anchor.getZ() + 1.5).subtract(p.getPos());
            if (way.length() > 0.3) {
                p.setPosition(p.getPos().add(way.normalize().multiply(0.25)));
            }
            far = Math.max(far, dream.distanceTo(p));
            return false;
        });
        after(1, () -> {
            note("on the way it was never farther than " + far + " blocks from the hand");
            check("it comes along with whoever leads it", () -> far < 3.0);
        });
        until("link after link it goes up on its chain", 400, () -> ocean.moored != null);
        after(20, () -> {
            check("the dream hangs on its chain again, and that is the gift of the Forest", () -> Diver.of(p).gift(3) && done(server, "deep/gift_3") && all(LooseDreamEntity.class, 200.0).stream().allMatch(LooseDreamEntity::mooring));
            int links = 0;
            BlockPos b = ocean.moored.up();
            while (deep.getBlockState(b).isOf(DeepThings.TETHER)) {
                b = b.up();
                links++;
            }
            int n = links;
            BlockPos top = b;
            note("it hangs on " + n + " links");
            check("from the anchor up to the dream every link is there", () -> n >= 8 && deep.getBlockState(top).isOf(DeepThings.DREAM) || n > 0 && !all(LooseDreamEntity.class, 200.0).isEmpty());
            // ---- the gift: how far one is pushed
            p.setOnGround(true);
            p.setVelocity(Vec3d.ZERO);
            p.takeKnockback(1.0, 1.0, 0.0);
            double half = p.getVelocity().horizontalLength();
            Diver.of(p).deeds &= ~8;
            p.setVelocity(Vec3d.ZERO);
            p.takeKnockback(1.0, 1.0, 0.0);
            double whole = p.getVelocity().horizontalLength();
            Diver.of(p).deeds |= 8;
            p.setVelocity(Vec3d.ZERO);
            note("a push: " + whole + ", with the gift " + half);
            check("with the gift of the Forest one is pushed half as far", () -> Math.abs(half / whole - 0.5) < 0.02);
            check("and an explosion throws one half as far", () -> Math.abs(net.minecraft.enchantment.ProtectionEnchantment.transformExplosionKnockback(p, 1.0) - 0.5) < 0.01);
            // ---- she sleeps now and then
            FerrywomanEntity her = DeepThings.FERRYWOMAN.create(deep);
            her.refreshPositionAndAngles(p.getX(), p.getY(), p.getZ() + 2.0, 0.0F, 0.0F);
            deep.spawnEntity(her);
            her.doze(200);
            Diver.of(p).met = true;
            Ferry.speak(p, her);
            check("spoken to while she dozes, she wakes and says that she was not asleep", () -> !her.dozes() && her.topic().equals("doze"));
            her.discard();
        });
    }

    // ---- harpoons and sounders
    private static void harpoons(MinecraftServer server) {
        after(5, () -> {
            clean();
            well();
            put(p, GX + 0.5, Anchorage.Y + 1, GZ - 6.5);
            p.setYaw(0.0F);
            p.setPitch(0.0F);
            mob = spawn(EntityType.SILVERFISH, GX + 0.5, Anchorage.Y + 2.2, GZ + 4.5, 180.0F);
            mob.clearGoalsAndTasks();
            mob.setNoGravity(true);
            p.setStackInHand(Hand.MAIN_HAND, new ItemStack(DeepThings.HARPOON_ITEM));
            before = mob.distanceTo(p);
            p.interactionManager.interactItem(p, deep, p.getMainHandStack(), Hand.MAIN_HAND);
            harpoon = HarpoonEntity.of(p);
            check("a harpoon flies from the hand, and it wears a little", () -> harpoon != null && p.getMainHandStack().getDamage() == 1);
        });
        until("it goes into what stands in its way", 60, () -> harpoon.caught() == mob || harpoon.isRemoved());
        after(25, () -> {
            note("a silverfish was " + before + " blocks off, and is now " + mob.distanceTo(p));
            check("what is light is drawn to the hand", () -> mob.isRemoved() || mob.distanceTo(p) < before - 4.0F);
            clean();
            p.getItemCooldownManager().remove(DeepThings.HARPOON_ITEM);
            // a wall of anchor iron far in front
            for (int x = -1; x <= 1; x++) {
                for (int y = 0; y <= 3; y++) {
                    deep.setBlockState(at(GX + x, Anchorage.Y + 1 + y, GZ + 8), DeepThings.ANCHOR_IRON.getDefaultState());
                }
            }
            put(p, GX + 0.5, Anchorage.Y + 1, GZ - 6.5);
            p.setYaw(0.0F);
            p.setPitch(0.0F);
            before = (float)p.getZ();
            p.interactionManager.interactItem(p, deep, p.getMainHandStack(), Hand.MAIN_HAND);
            harpoon = HarpoonEntity.of(p);
        });
        until("it sticks in a wall", 60, () -> harpoon != null && harpoon.state() == com.windykindy49.dreamrift.deep.entity.Thrown.WALL || harpoon == null || harpoon.isRemoved());
        after(2, () -> {
            note("drawn to the wall one goes at " + p.getVelocity());
            check("a wall draws whoever threw it", () -> p.getVelocity().z > 0.1 || p.getZ() > before + 0.5);
            p.getItemCooldownManager().remove(DeepThings.HARPOON_ITEM);
            p.interactionManager.interactItem(p, deep, p.getMainHandStack(), Hand.MAIN_HAND);
            check("used again it lets go", () -> HarpoonEntity.of(p) == null || HarpoonEntity.of(p).state() == com.windykindy49.dreamrift.deep.entity.Thrown.BACK);
        });
        // ---- from the bell
        after(20, () -> {
            clean();
            for (int x = -1; x <= 1; x++) {
                for (int y = 0; y <= 3; y++) {
                    deep.setBlockState(at(GX + x, Anchorage.Y + 1 + y, GZ + 8), Blocks.AIR.getDefaultState());
                }
            }
            Diver.of(p).parts = Diver.EVERY;
            put(p, 0.5, Anchorage.Y + 40, 0.5);
            deep.getEntitiesByClass(BellEntity.class, new Box(p.getPos(), p.getPos()).expand(1200.0), b -> true).forEach(Entity::discard);
            bell = spawn(DeepThings.BELL, 0.5, Anchorage.Y + 40, 0.5, 0.0F);
            p.startRiding(bell, true);
        });
        after(20, () -> {
            check("a bell with every part bears nine hundred, and it goes as deep as the chain does by now", () -> Diver.of(p).limit() == 900 && bell.bottom() == Deep.END);
            crab = spawn(DeepThings.ANCHORMAN, 0.5, bell.getY() - 1.0, 14.5, 180.0F);
            crab.setNoGravity(true);
            Vec3d way = crab.getBoundingBox().getCenter().subtract(p.getEyePos());
            p.setYaw((float)Math.toDegrees(Math.atan2(-way.x, way.z)));
            p.setPitch((float)-Math.toDegrees(Math.asin(way.y / way.length())));
            check("the harpoon of the bell is fired by the one at the levers when nobody sits by it", () -> bell.fire(p) && bell.harpoon() != null);
        });
        until("it goes into the anchorman", 60, () -> HarpoonEntity.holds(crab, deep));
        after(5, () -> {
            double x = crab.getX(), z = crab.getZ();
            spot = crab.getBlockPos();
            far = x + z;
            List<Entity> hears = Sounding.answers(p, bell.getPos().add(0.0, 2.0, 0.0), BellEntity.HEARS, true);
            note("the sounder of the bell hears " + hears.size());
            check("the sounder of the bell draws him, and not the bell itself or whoever sits in it", () -> hears.contains(crab) && !hears.contains(p) && !hears.contains(bell));
            check("and him as a foe", () -> Sounding.colour(crab) == Sounding.FOE);
        });
        after(60, () -> {
            check("held fast he does nothing, and does not get away", () -> HarpoonEntity.holds(crab, deep) && Math.abs(crab.getX() + crab.getZ() - far) < 0.8 && crab.mode() == AnchormanEntity.WALKS);
            check("there is a deed for that", () -> done(server, "deep/harpoon"));
        });
        until("ten seconds and no longer", HarpoonEntity.HOLDS_LARGE, () -> !HarpoonEntity.holds(crab, deep));
        after(5, () -> {
            crab.discard();
            p.stopRiding();
            bell.discard();
            // ---- the sounder in the hand
            put(p, GX + 0.5, Anchorage.Y + 1, GZ + 0.5);
            mob = spawn(EntityType.COW, GX + 12.5, Anchorage.Y + 1, GZ + 0.5, 0.0F);
            MobEntity off = spawn(EntityType.COW, GX + 34.5, Anchorage.Y + 6, GZ + 0.5, 0.0F);
            ItemStack sounder = new ItemStack(DeepThings.SOUNDER);
            p.setStackInHand(Hand.MAIN_HAND, sounder);
            p.interactionManager.interactItem(p, deep, sounder, Hand.MAIN_HAND);
            List<Entity> hears = Sounding.answers(p, p.getEyePos(), Sounding.HAND, false);
            check("the hand sounder hears the living within twenty-four blocks and nobody farther off", () -> hears.contains(mob) && !hears.contains(off));
            check("a call wears it a little, and it rests after it", () -> sounder.getDamage() == 1 && p.getItemCooldownManager().isCoolingDown(DeepThings.SOUNDER));
            clean();
        });
    }

    // ---- the Silence
    private static ItemStack bait() {
        SparkEntity s = all(SparkEntity.class, 60.0).stream().filter(SparkEntity::bait).findFirst().orElse(null);
        return s == null ? ItemStack.EMPTY : s.what();
    }

    private static void silence(MinecraftServer server) {
        after(5, () -> {
            well();
            p.getInventory().clear();
            p.getInventory().insertStack(new ItemStack(Items.IRON_PICKAXE));
            put(p, -90.5, Stillness.FLOOR, 60.5);
        });
        DevDeepDoor.there(3);
        after(1, () -> {
            angler = spawn(DeepThings.ANGLER, -90.5, Stillness.FLOOR, 84.5, 180.0F);
        });
        until("before the mouth of an angler hangs a light", 40, () -> !bait().isEmpty());
        after(2, () -> {
            check("it looks like something out of one's own pockets", () -> bait().isOf(Items.IRON_PICKAXE));
            String name = bait().getName().getString();
            boolean wrong = true;
            for (int seed = 0; seed < 40; seed++) {
                String says = com.windykindy49.dreamrift.deep.client.Misspelling.of(name, seed);
                wrong &= !says.equals(name) && Math.abs(says.length() - name.length()) <= 1 && says.equals(com.windykindy49.dreamrift.deep.client.Misspelling.of(name, seed));
            }
            boolean all = wrong;
            note("it writes " + com.windykindy49.dreamrift.deep.client.Misspelling.of(name, 3) + ", " + com.windykindy49.dreamrift.deep.client.Misspelling.of("Железная кирка", 5) + ", " + com.windykindy49.dreamrift.deep.client.Misspelling.of("Алмаз", 1));
            check("it never spells a name right, and always makes the same mistake in the same light", () -> all);
            SparkEntity s = all(SparkEntity.class, 60.0).stream().filter(SparkEntity::bait).findFirst().orElseThrow();
            note("the light hangs " + s.distanceTo(angler) + " blocks before it");
            Vec3d way = p.getPos().subtract(s.getPos()).normalize();
            Vec3d there = s.getPos().add(way.multiply(5.0));
            p.teleport(deep, there.x, Stillness.FLOOR, there.z, 0.0F, 0.0F);
        });
        after(10, () -> {
            check("from five blocks one can read, and is not bitten", () -> angler.mode() == AnglerEntity.WAITS && p.getHealth() >= p.getMaxHealth() - 0.1F);
            put(p, -90.5, Stillness.FLOOR, 52.5);
        });
        until("whoever goes away again unbitten, for them it gives up", 40, () -> angler.mode() == AnglerEntity.GOES);
        after(1, () -> check("there is a deed for reading first", () -> done(server, "deep/read_first")));
        until("and it is gone", AnglerEntity.GOES_IN + 10, () -> angler.isRemoved());
        // whoever does not read
        after(5, () -> {
            clean();
            well();
            put(p, -90.5, Stillness.FLOOR, 66.5);
            angler = spawn(DeepThings.ANGLER, -90.5, Stillness.FLOOR, 84.5, 180.0F);
        });
        until("another one", 40, () -> !bait().isEmpty());
        after(1, () -> {
            SparkEntity s = all(SparkEntity.class, 60.0).stream().filter(SparkEntity::bait).findFirst().orElseThrow();
            Diver.of(p).memory = Diver.of(p).most();
            before = Diver.of(p).memory;
            p.teleport(deep, s.getX(), Stillness.FLOOR, s.getZ() - 1.5, 0.0F, 0.0F);
        });
        until("nearer than three blocks the mouth shuts", 20, () -> angler.mode() == AnglerEntity.SHUT);
        after(AnglerEntity.SHUTS + 2, () -> {
            float lost = (before - Diver.of(p).memory) * 100.0F / Diver.of(p).most();
            note("bitten one has " + p.getHealth() + " health left, and " + lost + " of a hundred of memory is gone");
            check("it bites, and more than a third of one's memory is gone with it", () -> p.getHealth() < p.getMaxHealth() - 1.0F && lost > AnglerEntity.TAKES - 1.0F && lost < AnglerEntity.TAKES + 3.0F);
        });
        // whoever strikes its light
        after(60, () -> {
            clean();
            well();
            put(p, -90.5, Stillness.FLOOR, 66.5);
            angler = spawn(DeepThings.ANGLER, -90.5, Stillness.FLOOR, 84.5, 180.0F);
        });
        until("a third one", 40, () -> !bait().isEmpty());
        after(1, () -> {
            SparkEntity s = all(SparkEntity.class, 60.0).stream().filter(SparkEntity::bait).findFirst().orElseThrow();
            s.damage(p.getDamageSources().playerAttack(p), 3.0F);
            check("a blow knocks the light off its rod, and it falls as a thing", () -> s.isRemoved() && all(ItemEntity.class, 60.0).stream().anyMatch(i -> i.getStack().isOf(DeepThings.LURE)) && done(server, "deep/lure"));
            check("without its light it goes", () -> angler.mode() == AnglerEntity.GOES);
        });
        // ---- the real things
        after(5, () -> {
            clean();
            well();
            java.util.Set<net.minecraft.item.Item> kinds = new java.util.HashSet<>();
            for (int i = 0; i < Stillness.THINGS; i++) {
                kinds.add(Stillness.loss(ocean.seed, i).getItem());
            }
            check("what somebody has lost there is six different things", () -> kinds.size() == Stillness.THINGS && kinds.stream().noneMatch(k -> k == Items.AIR));
            int[] t = Stillness.thing(ocean.seed, 2);
            spot = at(t[0], Stillness.FLOOR + 1, t[1]);
            p.getInventory().clear();
            put(p, t[0] + 12.5, Stillness.FLOOR, t[1] + 0.5);
        });
        DevDeepDoor.there(2);
        until("a real one shines there for whoever comes near", 60, () -> all(SparkEntity.class, 30.0).stream().anyMatch(s -> !s.bait() && s.getBlockPos().isWithinDistance(spot, 2.0)));
        after(1, () -> p.teleport(deep, spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 0.0F, 0.0F));
        until("one swims into it and has it", 40, () -> p.getInventory().count(Stillness.loss(ocean.seed, 2).getItem()) > 0);
        after(45, () -> check("and it does not come back", () -> (ocean.things & 4) != 0 && all(SparkEntity.class, 6.0).stream().noneMatch(s -> !s.bait())));
        // ---- the one who goes by
        after(5, () -> {
            clean();
            well();
            p.getInventory().clear();
            put(p, -90.5, Stillness.FLOOR + 6, 0.5);
        });
        DevDeepDoor.there(5);
        after(1, () -> {
            passing = PassingEntity.send(deep, p);
            before = Diver.of(p).memory;
            far = passing.distanceTo(p);
            was = 1000.0F;
        });
        until("somebody very large goes by", 900, () -> {
            if (passing.nose(p.getPos()) < 0.0 && passing.nose(p.getPos()) > -PassingEntity.LONG) {
                Vec3d off = p.getPos().subtract(passing.getPos());
                was = Math.min(was, (float)off.subtract(passing.ahead().multiply(off.dotProduct(passing.ahead()))).horizontalLength());
            }
            return passing.isRemoved() || passing.nose(p.getPos()) < -PassingEntity.LONG - 6.0;
        });
        after(2, () -> {
            note("it came from " + far + " blocks off and passed with its middle " + was + " from one; one has been seen for " + passing.shown(p) + " ticks");
            check("it passes at arm's length", () -> was > PassingEntity.HALF + 1.5 && was < PassingEntity.HALF + 7.0);
            check("whoever keeps still in the dark is not noticed, and finds a pearl", () -> passing.looks() < 0 && done(server, "deep/passed") && all(ItemEntity.class, 24.0).stream().anyMatch(i -> i.getStack().isOf(DeepThings.PEARL)));
            clean();
            well();
            p.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.TORCH));
            put(p, -90.5, Stillness.FLOOR + 6, 0.5);
            passing = PassingEntity.send(deep, p);
        });
        until("with a light in one's hand", 900, () -> passing.isRemoved() || passing.looks() == p.getId() || passing.nose(p.getPos()) < -PassingEntity.LONG);
        after(1, () -> {
            float left = Diver.of(p).memory;
            check("it notices whoever has a light, and a quarter of their memory is gone", () -> passing.looks() == p.getId() && left < Diver.of(p).most() * 0.76F);
            p.getInventory().clear();
            clean();
            well();
        });
        // ---- the goldfish
        after(2, () -> put(p, Stillness.BOWL_X + 12.5, Stillness.FLOOR, Stillness.BOWL_Z + 0.5));
        DevDeepDoor.there(2);
        until("in the middle of nothing stands a stool with a bowl on it", 80, () -> {
            fish = all(GoldfishEntity.class, 30.0).stream().findFirst().orElse(null);
            return fish != null;
        });
        after(1, () -> {
            DevDeepDoor.told(p);
            p.getInventory().clear();
            p.getInventory().insertStack(new ItemStack(DeepThings.PEARL, 2));
            p.teleport(deep, fish.getX() + 2.5, Stillness.FLOOR, fish.getZ(), 0.0F, 0.0F);
        });
        after(12, () -> {
            check("she greets whoever comes, as if for the first time; it stands over the bowl, and not in the chat", () -> fish.knows(p) && "hello".equals(fish.line()) && DevDeepDoor.told(p).isEmpty());
            GoldfishEntity.FORGIVES = 1000000;
            check("and sells to whom she knows", () -> GoldfishEntity.deal(p, fish.getId(), 1) && p.getInventory().count(Items.GLASS_BOTTLE) == 3 && p.getInventory().count(DeepThings.PEARL) == 1);
        });
        after(GoldfishEntity.REMEMBERS + 5, () -> {
            check("three seconds later she has never seen them", () -> !fish.knows(p) && !GoldfishEntity.deal(p, fish.getId(), 1));
            fish.interact(p, Hand.MAIN_HAND);
            GoldfishEntity.FORGIVES = 1;
            check("greeted again she is glad to meet them; and now and then she forgets the price", () -> fish.knows(p) && GoldfishEntity.deal(p, fish.getId(), 1) && p.getInventory().count(DeepThings.PEARL) == 1);
            GoldfishEntity.FORGIVES = 6;
            check("all of which stands over the bowl", () -> !fish.line().isEmpty() && DevDeepDoor.told(p).isEmpty());
        });
        // ---- by themselves
        after(5, () -> {
            clean();
            well();
            DeepLife.ANGLERS = 2;
            put(p, -90.5, Stillness.FLOOR, 90.5);
        });
        until("anglers come by themselves", 1200, () -> !all(AnglerEntity.class, 100.0).isEmpty());
        after(1, () -> {
            check("no more of them than there should be, and far enough off", () -> all(AnglerEntity.class, 100.0).size() <= DeepLife.ANGLERS && all(AnglerEntity.class, 100.0).stream().allMatch(a -> a.distanceTo(p) > 20.0F));
            DeepLife.ANGLERS = 0;
            clean();
        });
    }

    private static SculkSensorPhase phase(int x) {
        return DevDeepDoor.overworld().getBlockState(new BlockPos(x, DevDeepDoor.ground(), 6)).get(SculkSensorBlock.SCULK_SENSOR_PHASE);
    }

    // ---- what one takes from there
    private static void things(MinecraftServer server) {
        after(5, () -> {
            well();
            put(p, -90.5, Stillness.FLOOR + 3, 60.5);
            p.getInventory().clear();
            p.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.GLASS_BOTTLE, 2));
            p.interactionManager.interactItem(p, deep, p.getMainHandStack(), Hand.MAIN_HAND);
            check("an empty bottle fills with silence in the water of this layer", () -> p.getInventory().count(DeepThings.SILENCE_BOTTLE) == 1 && p.getInventory().count(Items.GLASS_BOTTLE) == 1 && done(server, "deep/silence_bottle"));
            put(p, GX + 0.5, Anchorage.Y + 3, GZ + 0.5);
            p.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.GLASS_BOTTLE));
            check("and not in the layer over it", () -> !Stillness.fills(p));
            p.getInventory().clear();
            // ---- the gift of the Silence
            Diver.of(p).deeds |= 16;
            p.setSneaking(true);
            double soft = p.getAttackDistanceScalingFactor(null);
            Diver.of(p).deeds &= ~16;
            double plain = p.getAttackDistanceScalingFactor(null);
            p.setSneaking(false);
            note("sneaking one is noticed from " + plain + ", with the gift from " + soft);
            check("with the gift of the Silence whoever sneaks is noticed from a fifth of the distance", () -> Math.abs(soft / plain - 0.2) < 0.01);
        });
        // ---- where a bottle has been broken nothing hears
        after(5, () -> {
            ServerWorld ow = DevDeepDoor.overworld();
            int y = DevDeepDoor.ground();
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            for (int x : new int[]{4, 24}) {
                ow.setBlockState(new BlockPos(x, y, 6), Blocks.SCULK_SENSOR.getDefaultState());
            }
            SilenceEntity bottle = new SilenceEntity(ow, p);
            bottle.setPosition(4.5, y + 1.5, 8.5);
            bottle.setVelocity(0.0, -0.4, 0.0);
            ow.spawnEntity(bottle);
        });
        after(15, () -> {
            ServerWorld ow = DevDeepDoor.overworld();
            int y = DevDeepDoor.ground();
            check("a bottle of silence breaks where it falls", () -> Quiet.at(ow, new Vec3d(4.5, y + 0.5, 6.5)) && !Quiet.at(ow, new Vec3d(24.5, y + 0.5, 6.5)));
        });
        // (what they have heard of the waking before that has died away first)
        until("the sculk has come to rest", 200, () -> phase(4) == SculkSensorPhase.INACTIVE && phase(24) == SculkSensorPhase.INACTIVE);
        after(1, () -> {
            ServerWorld ow = DevDeepDoor.overworld();
            int y = DevDeepDoor.ground();
            for (int x : new int[]{4, 24}) {
                ow.emitGameEvent(null, GameEvent.BLOCK_PLACE, new BlockPos(x, y, 9));
            }
        });
        after(8, () -> {
            ServerWorld ow = DevDeepDoor.overworld();
            int y = DevDeepDoor.ground();
            note("sculk where the bottle was broken: " + phase(4) + ", elsewhere: " + phase(24));
            check("sculk hears nothing there, and elsewhere it does", () -> phase(4) == SculkSensorPhase.INACTIVE && phase(24) != SculkSensorPhase.INACTIVE);
            for (int x : new int[]{4, 24}) {
                ow.setBlockState(new BlockPos(x, y, 6), Blocks.AIR.getDefaultState());
            }
            // ---- a bowl taken home
            ItemStack bowl = new ItemStack(DeepThings.BOWL);
            p.setStackInHand(Hand.MAIN_HAND, bowl);
            bowl.useOnBlock(new net.minecraft.item.ItemUsageContext(ow, p, Hand.MAIN_HAND, bowl, new net.minecraft.util.hit.BlockHitResult(new Vec3d(8.5, y, 8.5), net.minecraft.util.math.Direction.UP, new BlockPos(8, y - 1, 8), false)));
            fish = ow.getEntitiesByClass(GoldfishEntity.class, new Box(new BlockPos(8, y, 8)).expand(2.0), e -> true).stream().findFirst().orElse(null);
            check("a bowl can be put down at home, with the goldfish in it", () -> fish != null && fish.home() && p.getMainHandStack().isEmpty());
            p.teleport(ow, 8.5, y, 5.5, 0.0F, 0.0F);
        });
        after(12, () -> {
            check("she greets one there as well, and sells nothing", () -> fish.knows(p) && !GoldfishEntity.deal(p, fish.getId(), 0));
            fish.damage(p.getDamageSources().playerAttack(p), 1.0F);
            check("struck, the bowl comes along", () -> fish.isRemoved() && !DevDeepDoor.overworld().getEntitiesByClass(ItemEntity.class, new Box(p.getBlockPos()).expand(8.0), i -> i.getStack().isOf(DeepThings.BOWL)).isEmpty());
            sleep(p);
        });
        // ---- an ocean that was laid when there were three layers
        after(10, () -> {
            put(p, 40.5, Stillness.FLOOR + 8, 40.5);
            net.minecraft.world.chunk.WorldChunk chunk = deep.getChunk((ocean.x() + 40) >> 4, (ocean.z() + 40) >> 4);
            int x0 = chunk.getPos().getStartX(), z0 = chunk.getPos().getStartZ();
            BlockPos high = new BlockPos(x0 + 5, 200, z0 + 5);
            deep.setBlockState(high, Blocks.GOLD_BLOCK.getDefaultState());
            int had = 0;
            for (BlockPos b : BlockPos.iterate(x0, Deep.LOW, z0, x0 + 15, -1, z0 + 15)) {
                if (!chunk.getBlockState(b).isAir()) {
                    had++;
                    chunk.setBlockState(b.toImmutable(), Blocks.AIR.getDefaultState(), false);
                }
            }
            // (somebody has been down there before, and has left something of their own in the ground, and something in the open)
            BlockPos under = new BlockPos(x0 + 5, Stillness.FLOOR - 3, z0 + 5), open = new BlockPos(x0 + 6, Stillness.FLOOR + 30, z0 + 6);
            chunk.setBlockState(under, Blocks.GOLD_BLOCK.getDefaultState(), false);
            chunk.setBlockState(open, Blocks.GOLD_BLOCK.getDefaultState(), false);
            Deepening.now(deep, chunk);
            check("and what somebody had set down there before stays", () -> deep.getBlockState(under).isOf(Blocks.GOLD_BLOCK) && deep.getBlockState(open).isOf(Blocks.GOLD_BLOCK));
            chunk.setBlockState(open, Blocks.AIR.getDefaultState(), false);
            int has = 0;
            for (BlockPos b : BlockPos.iterate(x0, Deep.LOW, z0, x0 + 15, -1, z0 + 15)) {
                has += chunk.getBlockState(b).isAir() ? 0 : 1;
            }
            int a = had, b = has;
            note("under an old stretch of ocean there were " + a + " blocks, and laid again there are " + b);
            check("under a stretch of ocean from before, the new layers are laid, and what is over them stays", () -> a > 1000 && Math.abs(a - b) < 40 && deep.getBlockState(high).isOf(Blocks.GOLD_BLOCK));
            deep.setBlockState(high, Blocks.AIR.getDefaultState());
            note("said meanwhile: " + DevDeepDoor.told(p));
        });
        after(5, () -> DevWindows.afterwards(deep, ocean));
        // ---- the same as it goes in the world: reckoned out aside, and put there at the end of a tick
        after(5, () -> {
            net.minecraft.world.chunk.WorldChunk chunk = deep.getChunk((ocean.x() + 40) >> 4, (ocean.z() + 40) >> 4);
            int x0 = chunk.getPos().getStartX(), z0 = chunk.getPos().getStartZ();
            for (BlockPos b : BlockPos.iterate(x0, Deep.LOW, z0, x0 + 15, -1, z0 + 15)) {
                if (!chunk.getBlockState(b).isAir()) {
                    chunk.setBlockState(b.toImmutable(), Blocks.AIR.getDefaultState(), false);
                }
            }
            // whoever is on their way down there does not come to a place that is not there yet
            put(p, 40.5, 30.0, 40.5);
            Deepening.begin(deep, chunk.getPos(), ocean, 0);
            // and one far away that nobody has open: by the time it is ready it is gone again
            Deepening.begin(deep, new net.minecraft.util.math.ChunkPos((ocean.x() + 1100) >> 4, (ocean.z() + 1100) >> 4), ocean, 0);
        });
        after(1, () -> check("nobody sinks to a depth that is not laid yet: it is laid first", () -> !deep.getBlockState(new BlockPos(ocean.x() + 40, Stillness.FLOOR - 2, ocean.z() + 40)).isAir()));
        until("nothing is left to be laid", 200, () -> Deepening.left() == 0);
        after(1, () -> check("what went down again before it was ready is not fetched back for that", () -> deep.getChunkManager().getWorldChunk((ocean.x() + 1100) >> 4, (ocean.z() + 1100) >> 4) == null));
    }
}
