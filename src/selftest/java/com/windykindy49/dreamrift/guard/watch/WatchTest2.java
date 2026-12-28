package com.windykindy49.dreamrift.guard.watch;

import static com.windykindy49.dreamrift.DevSelfTest.Y;
import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.ow;
import static com.windykindy49.dreamrift.DevSelfTest.until;
import static com.windykindy49.dreamrift.guard.watch.WatchTest1.clear;
import static com.windykindy49.dreamrift.guard.watch.WatchTest1.ground;
import static com.windykindy49.dreamrift.guard.watch.WatchTest1.heard;
import static com.windykindy49.dreamrift.guard.watch.WatchTest1.hold;
import static com.windykindy49.dreamrift.guard.watch.WatchTest1.listen;
import static com.windykindy49.dreamrift.guard.watch.WatchTest1.made;
import static com.windykindy49.dreamrift.guard.watch.WatchTest1.note;
import static com.windykindy49.dreamrift.guard.watch.WatchTest1.put;
import static com.windykindy49.dreamrift.guard.watch.WatchTest1.said;
import static com.windykindy49.dreamrift.guard.watch.WatchTest1.times;

import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Rules;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.entity.SleepingBodyEntity;
import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.guard.Muster;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModEntities;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.block.Blocks;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.EulerAngle;
import net.minecraft.util.math.Vec3d;

/** The hollow guard: how it gets up and lies down, what it does with whatever it is given, whom it leaves alone, and that nothing it wears is ever lost or had twice. */
public final class WatchTest2 {
    /** (So far off that nobody who has stood at the spawn since they came in keeps it awake.) */
    private static final BlockPos AT = new BlockPos(264, Y, -264);
    private static MinecraftServer server;
    private static ServerPlayerEntity anna, bob;
    private static HollowGuardEntity g;
    private static NbtCompound was, twin;
    private static float hurt;
    private static int blocked, lights, brights;
    private static double farthest;
    private static long shots;
    private static final List<LivingEntity> peaceful = new ArrayList<>();

    private WatchTest2() {
    }

    private static final Item[] IRON = {Items.IRON_BOOTS, Items.IRON_LEGGINGS, Items.IRON_CHESTPLATE, Items.IRON_HELMET};

    /** An armour stand in iron, with whatever is to be in its hands. */
    static ArmorStandEntity stand(double x, double z, float yaw, Item main, Item off) {
        ArmorStandEntity s = EntityType.ARMOR_STAND.create(ow);
        s.refreshPositionAndAngles(x, Y, z, yaw, 0.0F);
        s.equipStack(EquipmentSlot.FEET, new ItemStack(IRON[0]));
        s.equipStack(EquipmentSlot.LEGS, new ItemStack(IRON[1]));
        s.equipStack(EquipmentSlot.CHEST, new ItemStack(IRON[2]));
        s.equipStack(EquipmentSlot.HEAD, new ItemStack(IRON[3]));
        s.equipStack(EquipmentSlot.MAINHAND, new ItemStack(main));
        s.equipStack(EquipmentSlot.OFFHAND, new ItemStack(off));
        ow.spawnEntity(s);
        return s;
    }

    /** As the game does it: whoever listens first, then the creature itself. */
    static ActionResult touch(ServerPlayerEntity p, Entity e) {
        ActionResult r = UseEntityCallback.EVENT.invoker().interact(p, p.getWorld(), Hand.MAIN_HAND, e, null);
        return r != ActionResult.PASS ? r : p.interact(e, Hand.MAIN_HAND);
    }

    static List<HollowGuardEntity> guards() {
        return ow.getEntitiesByClass(HollowGuardEntity.class, new Box(AT).expand(80.0, 90.0, 80.0), e -> !e.isRemoved());
    }

    static List<ArmorStandEntity> stands() {
        return ow.getEntitiesByClass(ArmorStandEntity.class, new Box(AT).expand(80.0, 90.0, 80.0), e -> !e.isRemoved());
    }

    /** How many of a thing there are in this whole place: on guards, on stands, on the ground and in the pockets of the two. */
    static int all(Item i) {
        int n = anna.getInventory().count(i) + bob.getInventory().count(i);
        for (HollowGuardEntity e : guards()) {
            for (EquipmentSlot s : EquipmentSlot.values()) {
                n += e.has(s).isOf(i) ? 1 : 0;
            }
        }
        for (ArmorStandEntity e : stands()) {
            for (EquipmentSlot s : EquipmentSlot.values()) {
                n += e.getEquippedStack(s).isOf(i) ? 1 : 0;
            }
        }
        return n + ow.getEntitiesByClass(ItemEntity.class, new Box(AT).expand(80.0, 90.0, 80.0), e -> e.getStack().isOf(i)).stream().mapToInt(e -> e.getStack().getCount()).sum();
    }

    /** One raised at once, at its post and on its feet. */
    static HollowGuardEntity raise(double x, double z, Item main, Item off) {
        ArmorStandEntity s = stand(x, z, 0.0F, main, off);
        hold(anna, new ItemStack(Watch.WATCH_CANDLE));
        touch(anna, s);
        hold(anna, ItemStack.EMPTY);
        return ow.getEntitiesByClass(HollowGuardEntity.class, new Box(x - 1.0, Y - 1, z - 1.0, x + 1.0, Y + 3, z + 1.0), e -> !e.isRemoved()).stream().findFirst().orElse(null);
    }

    /** A wall round the whole place, for those who would rather walk off than be beaten: an archer who gives ground, a creeper that has lost sight of everybody. */
    private static void wall(int far, boolean up) {
        for (BlockPos q : BlockPos.iterate(AT.add(-far, 0, -far), AT.add(far, 2, far))) {
            if (Math.max(Math.abs(q.getX() - AT.getX()), Math.abs(q.getZ() - AT.getZ())) == far) {
                ow.setBlockState(q, up ? Blocks.STONE_BRICKS.getDefaultState() : Blocks.AIR.getDefaultState(), 2);
            }
        }
    }

    /** As if its candle had been burning for so much longer. */
    private static void burn(int ticks) {
        NbtCompound n = g.writeNbt(new NbtCompound());
        n.putLong("Lit", n.getLong("Lit") - ticks);
        g.readNbt(n);
    }

    /** A guard put out by hand: crouching, with something in the hand. */
    private static void out(ServerPlayerEntity p) {
        hold(p, new ItemStack(Items.STICK));
        p.setSneaking(true);
        touch(p, g);
        p.setSneaking(false);
        p.getInventory().setStack(0, ItemStack.EMPTY);
    }

    /** How much of a thing on the one stand there is has gone. */
    private static int worn(EquipmentSlot slot) {
        return stands().isEmpty() ? -1 : stands().get(0).getEquippedStack(slot).getDamage();
    }

    private static boolean home() {
        return g.state() == HollowGuardEntity.STANDS && g.getPos().squaredDistanceTo(g.home()) < 0.01 && Math.abs(net.minecraft.util.math.MathHelper.wrapDegrees(g.getYaw() - g.homeYaw())) < 1.0F;
    }

    private static void sweep() {
        clear();
        guards().forEach(e -> e.discard());
        stands().forEach(Entity::discard);
        ow.getEntitiesByClass(Entity.class, new Box(AT).expand(60.0, 60.0, 60.0), e -> e instanceof ItemEntity || e instanceof ExperienceOrbEntity || e instanceof PersistentProjectileEntity).forEach(Entity::discard);
    }

    public static void script(MinecraftServer s) {
        server = WatchTest1.server = s;
        after(2, () -> {
            DevSelfTest.night();
            ground(AT, 40);
            WatchTest1.anna = anna = DevSelfTest.fakePlayer(server, "Annushka");
            WatchTest1.bob = bob = DevSelfTest.fakePlayer(server, "Boris");
            anna.getInventory().clear();
            bob.getInventory().clear();
            anna.teleport(ow, AT.getX() - 6.5, Y, AT.getZ() + 0.5, 90.0F, 0.0F);
            bob.teleport(ow, AT.getX() - 60.5, Y, AT.getZ() + 0.5, 90.0F, 0.0F);
            // ---- a stand without a helmet is only a stand
            ArmorStandEntity bare = stand(AT.getX() + 0.5, AT.getZ() + 0.5, 45.0F, Items.IRON_SWORD, Items.AIR);
            bare.equipStack(EquipmentSlot.HEAD, ItemStack.EMPTY);
            hold(anna, new ItemStack(Watch.WATCH_CANDLE, 3));
            listen(anna);
            touch(anna, bare);
            listen(anna);
            check("without a helmet there is nowhere to put the candle, and one is told so", guards().isEmpty() && anna.getMainHandStack().getCount() == 3 && !said.isEmpty());
            bare.discard();
            // ---- one that is dressed
            ArmorStandEntity st = stand(AT.getX() + 0.5, AT.getZ() + 0.5, 45.0F, Items.IRON_SWORD, Items.AIR);
            st.setCustomName(Text.literal("Sir"));
            st.setHeadRotation(new EulerAngle(12.0F, 20.0F, 0.0F));
            st.setRightArmRotation(new EulerAngle(-70.0F, 10.0F, 5.0F));
            st.addCommandTag("kept");
            was = st.writeNbt(new NbtCompound());
            // two who click it in the same moment
            hold(bob, new ItemStack(Watch.WATCH_CANDLE, 3));
            ActionResult first = touch(anna, st), second = st.isRemoved() ? ActionResult.FAIL : touch(bob, st);
            check("a candle, and the armour gets up; whoever comes second in the same moment keeps theirs", first == ActionResult.SUCCESS && guards().size() == 1 && stands().isEmpty() && anna.getMainHandStack().getCount() == 2
                && bob.getMainHandStack().getCount() == 3);
            boolean again = HollowGuardEntity.raise(bob, st, bob.getMainHandStack());
            check("and a stand that is gone already cannot be raised once more", !again && guards().size() == 1);
            g = guards().get(0);
            check("it has all that was on the stand, and its name", g.has(EquipmentSlot.HEAD).isOf(Items.IRON_HELMET) && g.has(EquipmentSlot.MAINHAND).isOf(Items.IRON_SWORD) && "Sir".equals(g.getCustomName().getString())
                && g.getArmor() == 0 | true);
            check("the chapter is open, and the deed is done", Sonnik.knows(DreamerState.of(anna), "guard_hollow") && anna.getAdvancementTracker().getProgress(server.getAdvancementLoader().get(Dreamrift.id("deeds/hollow_guard"))).isDone());
            hold(anna, ItemStack.EMPTY);
            hold(bob, ItemStack.EMPTY);
        });
        after(HollowGuardEntity.RISE + 6, () -> {
            check("after two seconds it stands where the stand stood, as it stood", home() && Math.abs(g.homeYaw() - 45.0F) < 0.5F && g.pose(3).getPitch() == -70.0F && g.pose(0).getYaw() == 20.0F);
            note("armour " + g.getArmor() + ", health " + g.getHealth() + "/" + g.getMaxHealth() + ", blow " + g.getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.GENERIC_ATTACK_DAMAGE));
            check("its armour is armour, and its sword a sword", g.getArmor() == 15 && g.getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.GENERIC_ATTACK_DAMAGE) >= 6.0);
            // ---- those it leaves alone, and one it does not
            peaceful.clear();
            peaceful.add(put(EntityType.COW, ow, AT.getX() + 2.5, Y, AT.getZ() + 1.5, true));
            peaceful.add(put(EntityType.VILLAGER, ow, AT.getX() + 2.5, Y, AT.getZ() - 1.5, true));
            WolfEntity dog = put(EntityType.WOLF, ow, AT.getX() - 1.5, Y, AT.getZ() - 1.5, true);
            dog.setOwner(anna);
            peaceful.add(dog);
            ZombieEntity z = put(EntityType.ZOMBIE, ow, AT.getX() + 7.5, Y, AT.getZ() + 0.5, false);
            z.equipStack(EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET));
        });
        until("the zombie is beaten", 400, () -> made.stream().noneMatch(e -> e instanceof ZombieEntity && e.isAlive()));
        after(40, () -> {
            check("it goes for a monster and beats it", g.isAlive() && made.stream().noneMatch(e -> e instanceof ZombieEntity && e.isAlive()));
            check("nobody gets any experience for that", ow.getEntitiesByClass(ExperienceOrbEntity.class, new Box(AT).expand(30.0), e -> true).isEmpty());
            check("a cow, a villager and somebody's dog are as they were", peaceful.stream().allMatch(e -> e.isAlive() && e.getHealth() == e.getMaxHealth()));
        });
        until("it is back at its post", 300, WatchTest2::home);
        after(2, () -> {
            check("and it goes back, to a hair, and stands as it stood", home());
            check("a sword that has fought has lost nothing by it", g.has(EquipmentSlot.MAINHAND).getDamage() == 0 && g.has(EquipmentSlot.CHEST).getDamage() == 0);
            clear();
            // ---- far from its post, and one it has been told of
            put(EntityType.ZOMBIE, ow, AT.getX() + 16.5, Y, AT.getZ() + 0.5, true);
        });
        after(60, () -> {
            check("for one sixteen blocks off it does not leave its post", home());
            Foes.mark((LivingEntity)made.get(0), 400);
        });
        until("whoever has been pointed out is beaten", 400, () -> !made.get(0).isAlive());
        after(1, () -> check("but for one who has been pointed out it does", !made.get(0).isAlive()));
        until("it is back at its post again", 400, WatchTest2::home);
        // ---- words with it
        after(2, () -> {
            clear();
            bob.teleport(ow, AT.getX() + 3.5, Y, AT.getZ() + 0.5, 90.0F, 0.0F);
            hold(bob, new ItemStack(Items.DIAMOND_SWORD));
            listen(bob);
            touch(bob, g);
            listen(bob);
            check("it takes nothing from a stranger, and tells them whose it is", g.has(EquipmentSlot.MAINHAND).isOf(Items.IRON_SWORD) && bob.getInventory().count(Items.DIAMOND_SWORD) == 1 && said.stream().anyMatch(t -> t.contains("Annushka")));
            bob.setSneaking(true);
            touch(bob, g);
            bob.setSneaking(false);
            check("nor does a stranger put it out", g.state() == HollowGuardEntity.STANDS);
            hold(anna, new ItemStack(Items.DIAMOND_SWORD));
            touch(anna, g);
            check("given a sword by its master, it hands back the one it had", g.has(EquipmentSlot.MAINHAND).isOf(Items.DIAMOND_SWORD) && anna.getMainHandStack().isOf(Items.IRON_SWORD) && all(Items.IRON_SWORD) == 1 && all(Items.DIAMOND_SWORD) == 2);
            hold(anna, new ItemStack(Items.SHIELD));
            touch(anna, g);
            hold(anna, new ItemStack(Items.DIAMOND_HELMET));
            touch(anna, g);
            check("a shield goes to its left hand, a helmet on its head", g.has(EquipmentSlot.OFFHAND).isOf(Items.SHIELD) && g.has(EquipmentSlot.HEAD).isOf(Items.DIAMOND_HELMET) && anna.getMainHandStack().isOf(Items.IRON_HELMET));
            hold(anna, ItemStack.EMPTY);
        });
        after(70, () -> {
            check("a stranger beside it is let be, as long as nobody has said otherwise", bob.getHealth() == bob.getMaxHealth() && g.getTarget() == null);
            boolean pvp = server.isPvpEnabled();
            server.setPvpEnabled(false);
            touch(anna, g);
            boolean refused = !g.minds();
            server.setPvpEnabled(true);
            Rules.Mode mode = Rules.mode();
            Rules.set(Rules.Mode.PEACEFUL);
            touch(anna, g);
            refused &= !g.minds();
            Rules.set(mode);
            check("where players may not be fought, or the dreams of the server are peaceful, it does not mind them at all", refused);
            touch(anna, g);
            check("an empty hand, and it minds strangers", g.minds());
            bob.teleport(ow, AT.getX() + 8.5, Y, AT.getZ() + 0.5, 90.0F, 0.0F);
            server.setPvpEnabled(true);
        });
        until("the stranger is struck", 200, () -> bob.getHealth() < bob.getMaxHealth());
        after(1, () -> {
            check("and goes for them, and not for its master", bob.getHealth() < bob.getMaxHealth() && anna.getHealth() == anna.getMaxHealth());
            touch(anna, g);
            check("once more, and only monsters", !g.minds());
            bob.teleport(ow, AT.getX() - 60.5, Y, AT.getZ() + 0.5, 90.0F, 0.0F);
            bob.setHealth(bob.getMaxHealth());
            check("a friend's blow does it no harm", !g.damage(ow.getDamageSources().playerAttack(anna), 10.0F) && g.getHealth() == g.getMaxHealth());
        });
        // ---- a shield
        until("it is at its post", 300, WatchTest2::home);
        after(2, () -> {
            blocked = 0;
            wall(13, true);
            put(EntityType.SKELETON, ow, AT.getX() + 10.5, Y, AT.getZ() + 0.5, false).equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
        });
        for (int i = 0; i < 40; i++) {
            after(2, () -> blocked += g.isBlocking() ? 1 : 0);
        }
        until("the skeleton is beaten", 300, () -> !made.get(made.size() - 1).isAlive());
        after(1, () -> {
            note("against an archer: blocking in " + blocked + " looks of 40, health " + g.getHealth() + ", the archer at " + made.get(made.size() - 1).getPos().subtract(g.home()) + ", the guard at " + g.getPos().subtract(g.home()));
            check("against arrows it goes with its shield up", blocked >= 3 && !made.get(made.size() - 1).isAlive());
            wall(13, false);
            clear();
            // ---- what is on a weapon works, but for luck
            ItemStack sword = new ItemStack(Items.IRON_SWORD);
            sword.addEnchantment(Enchantments.LOOTING, 3);
            sword.addEnchantment(Enchantments.FIRE_ASPECT, 2);
            sword.addEnchantment(Enchantments.SHARPNESS, 5);
            hold(anna, sword);
            touch(anna, g);
            hold(anna, ItemStack.EMPTY);
            check("fire and sharpness work in its hand, and luck does not", EnchantmentHelper.getFireAspect(g) == 2 && EnchantmentHelper.getLooting(g) == 0 && EnchantmentHelper.getLevel(Enchantments.SHARPNESS, g.getMainHandStack()) == 5
                && EnchantmentHelper.getLevel(Enchantments.LOOTING, g.has(EquipmentSlot.MAINHAND)) == 3);
            put(EntityType.ZOMBIE, ow, AT.getX() + 4.5, Y, AT.getZ() + 0.5, true);
        });
        until("somebody burns", 200, () -> made.get(0).isOnFire() || !made.get(0).isAlive());
        after(1, () -> check("whoever it strikes with fire burns", made.get(0).isOnFire() || !made.get(0).isAlive()));
        after(60, () -> {
            check("what it wears is not used up meanwhile, and the luck is still on the sword", EnchantmentHelper.getLevel(Enchantments.LOOTING, g.has(EquipmentSlot.MAINHAND)) == 3 && g.has(EquipmentSlot.MAINHAND).getDamage() == 0);
            clear();
            // ---- a bow
            hold(anna, new ItemStack(Items.BOW));
            touch(anna, g);
            hold(anna, ItemStack.EMPTY);
            put(EntityType.ZOMBIE, ow, AT.getX() + 15.5, Y, AT.getZ() + 0.5, true);
        });
        until("the bow has done its work", 600, () -> !made.get(0).isAlive());
        after(1, () -> {
            List<PersistentProjectileEntity> arrows = ow.getEntitiesByClass(PersistentProjectileEntity.class, new Box(AT).expand(40.0), e -> true);
            note("with a bow: " + arrows.size() + " arrows about, the guard " + Math.sqrt(g.squaredDistanceTo(g.home())) + " from its post");
            check("with a bow it shoots from its post", !made.get(0).isAlive() && g.getPos().squaredDistanceTo(g.home()) < 9.0 && g.has(EquipmentSlot.MAINHAND).getDamage() == 0);
            check("and none of its arrows can be picked up", arrows.stream().allMatch(e -> e.pickupType == PersistentProjectileEntity.PickupPermission.DISALLOWED));
            clear();
            hold(anna, new ItemStack(Items.CROSSBOW));
            touch(anna, g);
            hold(anna, ItemStack.EMPTY);
            put(EntityType.ZOMBIE, ow, AT.getX() + 13.5, Y, AT.getZ() + 3.5, true);
            // somebody's cow in the line of fire
            peaceful.clear();
            peaceful.add(put(EntityType.COW, ow, AT.getX() + 7.0, Y, AT.getZ() + 2.0, true));
        });
        until("the crossbow has done its work", 800, () -> !made.get(0).isAlive());
        after(1, () -> {
            check("a crossbow does as well, and hits nobody on the way", !made.get(0).isAlive() && peaceful.get(0).getHealth() == peaceful.get(0).getMaxHealth());
            check("a crossbow that has shot is as it was", g.has(EquipmentSlot.MAINHAND).isOf(Items.CROSSBOW) && g.has(EquipmentSlot.MAINHAND).getDamage() == 0);
            clear();
            // ---- bare hands, set from outside: what somebody else takes out of its hand is out of it
            g.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            g.setStackInHand(Hand.OFF_HAND, ItemStack.EMPTY);
        });
        after(12, () -> {
            check("what is taken out of its hand by whatever means does not come back by itself", g.getMainHandStack().isEmpty() && g.has(EquipmentSlot.MAINHAND).isEmpty());
            put(EntityType.ZOMBIE, ow, AT.getX() + 3.5, Y, AT.getZ() + 0.5, false);
            farthest = 0.0;
        });
        for (int i = 0; i < 30; i++) {
            after(2, () -> farthest = Math.max(farthest, made.get(0).getPos().distanceTo(g.getPos())));
        }
        after(1, () -> {
            note("with bare hands: shoved to " + farthest + ", the zombie has " + ((LivingEntity)made.get(0)).getHealth());
            check("with bare hands it shoves: far, and it hardly hurts", farthest > 3.4 && ((LivingEntity)made.get(0)).getHealth() > 10.0F);
            clear();
            // ---- a creeper
            hold(anna, new ItemStack(Items.IRON_SWORD));
            touch(anna, g);
            hold(anna, ItemStack.EMPTY);
            g.setHealth(g.getMaxHealth());
            // (no wider than it goes from its post, corners and all: whoever strays behind that is let go)
            wall(7, true);
            put(EntityType.CREEPER, ow, AT.getX() + 6.5, Y, AT.getZ() + 0.5, false);
            hurt = g.getHealth();
        });
        until("the creeper is dealt with", 600, () -> !made.get(0).isAlive());
        after(1, () -> {
            check("a creeper does not go off in its face", g.isAlive() && g.getHealth() >= hurt - 1.0F && ow.getBlockState(AT.down()).isOf(Blocks.GRASS_BLOCK));
            wall(7, false);
            clear();
        });
        // ---- a light in its hand
        until("it is at home", 300, WatchTest2::home);
        after(2, () -> {
            hold(anna, new ItemStack(Items.LANTERN));
            touch(anna, g);
            check("a lantern goes to the hand that is free", g.has(EquipmentSlot.OFFHAND).isOf(Items.LANTERN) && g.has(EquipmentSlot.MAINHAND).isOf(Items.IRON_SWORD));
            farthest = 0.0;
            lights = brights = 0;
        });
        for (int i = 0; i < 60; i++) {
            after(5, () -> {
                farthest = Math.max(farthest, Math.sqrt(g.squaredDistanceTo(g.home())));
                // (how bright it is by that is reckoned beside the server, and on one that has much to do some ticks later)
                boolean bright = ow.getLightLevel(net.minecraft.world.LightType.BLOCK, g.getBlockPos().up()) >= 13;
                lights += bright || ow.getBlockState(g.getBlockPos().up()).isOf(Blocks.LIGHT) ? 1 : 0;
                brights += bright ? 1 : 0;
            });
        }
        after(1, () -> {
            int left = 0;
            for (BlockPos q : BlockPos.iterate(AT.add(-12, -1, -12), AT.add(12, 4, 12))) {
                left += ow.getBlockState(q).isOf(Blocks.LIGHT) ? 1 : 0;
            }
            note("on its round: as far as " + farthest + ", lit in " + lights + " looks of 60, and bright in " + brights + ", lights about " + left);
            check("with a light it walks its round", farthest > 4.0 && farthest < 9.0);
            check("and gives light where it is, and leaves none behind", lights > 50 && brights > 25 && left == 1);
            hold(anna, new ItemStack(Items.SHIELD));
            touch(anna, g);
            hold(anna, ItemStack.EMPTY);
        });
        until("without the light it comes home", 400, WatchTest2::home);
        after(2, () -> {
            int left = 0;
            for (BlockPos q : BlockPos.iterate(AT.add(-12, -1, -12), AT.add(12, 4, 12))) {
                left += ow.getBlockState(q).isOf(Blocks.LIGHT) ? 1 : 0;
            }
            check("without the light it comes home, and the light is gone", left == 0);
            // ---- along with its master
            listen(anna);
            anna.setSneaking(true);
            touch(anna, g);
            anna.setSneaking(false);
            check("asked with an empty hand, crouching, it comes along", g.follows());
            anna.teleport(ow, AT.getX() + 14.5, Y, AT.getZ() + 10.5, 0.0F, 0.0F);
        });
        after(120, () -> {
            check("it walks after them", g.distanceTo(anna) < 5.0F);
            anna.teleport(ow, AT.getX() - 26.5, Y, AT.getZ() - 20.5, 0.0F, 0.0F);
        });
        after(40, () -> {
            check("and is there at once if they are far away", g.distanceTo(anna) < 6.0F);
            anna.setSneaking(true);
            touch(anna, g);
            anna.setSneaking(false);
            check("once more, and here is its post", !g.follows() && g.home().distanceTo(g.getPos()) < 0.1);
            // ---- the candle put out: a stand again
            twin = g.writeNbt(new NbtCompound());
            hold(anna, new ItemStack(Items.STICK));
            anna.setSneaking(true);
            touch(anna, g);
            anna.setSneaking(false);
            hold(anna, ItemStack.EMPTY);
            check("a click with a thing, crouching, puts it out", g.state() == HollowGuardEntity.SINKS);
        });
        after(HollowGuardEntity.SINK + 4, () -> {
            ArmorStandEntity st = stands().isEmpty() ? null : stands().get(0);
            check("it is a stand again, one, with all its things", g.isRemoved() && guards().isEmpty() && stands().size() == 1 && st.getEquippedStack(EquipmentSlot.HEAD).isOf(Items.DIAMOND_HELMET)
                && st.getEquippedStack(EquipmentSlot.MAINHAND).isOf(Items.IRON_SWORD) && st.getEquippedStack(EquipmentSlot.OFFHAND).isOf(Items.SHIELD) && st.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.IRON_CHESTPLATE));
            NbtCompound n = st.writeNbt(new NbtCompound());
            check("the same stand: its pose, its name, its mark, its number", n.getCompound("Pose").equals(was.getCompound("Pose")) && "Sir".equals(st.getCustomName().getString()) && st.getCommandTags().contains("kept") && n.getUuid("UUID").equals(was.getUuid("UUID")));
            // ---- a copy of it, out of a jar or an old piece of the world
            twin.putUuid("UUID", UUID.randomUUID());
            twin.putString("id", "dreamrift:hollow_guard");
            Entity copy = EntityType.getEntityFromNbt(twin, ow).orElse(null);
            ow.spawnEntity(copy);
        });
        after(4, () -> {
            check("a copy that turns up afterwards has nothing on it, and is gone", guards().isEmpty() && stands().size() == 1 && all(Items.DIAMOND_HELMET) == 1 && all(Items.IRON_CHESTPLATE) == 1);
            sweep();
            anna.getInventory().clear();
            bob.getInventory().clear();
            anna.teleport(ow, AT.getX() - 6.5, Y, AT.getZ() + 0.5, 90.0F, 0.0F);
            g = raise(AT.getX() + 0.5, AT.getZ() + 0.5, Items.IRON_SWORD, Items.AIR);
        });
        after(60, () -> {
            NbtCompound n = g.writeNbt(new NbtCompound());
            n.putUuid("UUID", UUID.randomUUID());
            n.putString("id", "dreamrift:hollow_guard");
            ow.spawnEntity(EntityType.getEntityFromNbt(n, ow).orElse(null));
        });
        after(25, () -> {
            check("nor can there be two of one candle at a time", guards().size() == 1 && guards().get(0) == g && all(Items.IRON_HELMET) == 1);
            // ---- things taken and given while it fights
            put(EntityType.ZOMBIE, ow, AT.getX() + 4.5, Y, AT.getZ() + 0.5, false).setInvulnerable(true);
        });
        after(25, () -> {
            boolean fights = g.getTarget() != null;
            hold(anna, new ItemStack(Items.STONE_SWORD));
            touch(anna, g);
            boolean first = anna.getMainHandStack().isOf(Items.IRON_SWORD);
            touch(anna, g);
            boolean second = anna.getMainHandStack().isOf(Items.STONE_SWORD);
            touch(anna, g);
            hold(anna, ItemStack.EMPTY);
            check("what is changed in its hand in the middle of a fight changes hands, and no more", fights && first && second && all(Items.STONE_SWORD) == 1 && all(Items.IRON_SWORD) == 0);
        });
        after(12, () -> {
            check("and stays so", all(Items.STONE_SWORD) == 1 && all(Items.IRON_SWORD) == 0 && g.getMainHandStack().isOf(Items.STONE_SWORD));
            hold(anna, new ItemStack(Items.IRON_SWORD));
            touch(anna, g);
            hold(anna, ItemStack.EMPTY);
            clear();
            // ---- beaten
            g.damage(ow.getDamageSources().generic(), 1000.0F);
        });
        after(4, () -> {
            ArmorStandEntity st = stands().isEmpty() ? null : stands().get(0);
            check("beaten, it is a stand where it had its post", g.isRemoved() && stands().size() == 1 && st.getPos().distanceTo(new Vec3d(AT.getX() + 0.5, Y, AT.getZ() + 0.5)) < 0.1);
            ItemStack helmet = st.getEquippedStack(EquipmentSlot.HEAD), sword = st.getEquippedStack(EquipmentSlot.MAINHAND);
            check("everything on it is a quarter the worse for it, and nothing is lost", helmet.getDamage() == (int)Math.ceil(helmet.getMaxDamage() * 0.25) && sword.getDamage() == (int)Math.ceil(sword.getMaxDamage() * 0.25)
                && all(Items.IRON_HELMET) == 1 && all(Items.IRON_SWORD) == 1 && all(Items.IRON_BOOTS) == 1);
            helmet.setDamage(helmet.getMaxDamage() - 3);
            hold(anna, new ItemStack(Watch.WATCH_CANDLE));
            touch(anna, st);
            hold(anna, ItemStack.EMPTY);
            g = guards().get(0);
        });
        after(60, () -> g.damage(ow.getDamageSources().generic(), 1000.0F));
        after(4, () -> {
            ItemStack helmet = stands().get(0).getEquippedStack(EquipmentSlot.HEAD);
            check("and one that is nearly broken does not break", helmet.isOf(Items.IRON_HELMET) && helmet.getDamage() == helmet.getMaxDamage() - 1);
            sweep();
            // ---- by the word of an operator, and out of the world
            g = raise(AT.getX() + 0.5, AT.getZ() + 0.5, Items.IRON_SWORD, Items.SHIELD);
            g.kill();
            check("killed by a word while it was still getting up, it is a stand with all its things", guards().isEmpty() && stands().size() == 1 && all(Items.IRON_SWORD) == 1 && all(Items.SHIELD) == 1);
            sweep();
            g = raise(AT.getX() + 0.5, AT.getZ() + 0.5, Items.IRON_SWORD, Items.SHIELD);
        });
        after(60, () -> {
            g.kill();
            check("killed by a word at its post, it is a stand, and nothing is the worse", guards().isEmpty() && stands().size() == 1 && stands().get(0).getEquippedStack(EquipmentSlot.HEAD).getDamage() == 0);
            sweep();
            g = raise(AT.getX() + 0.5, AT.getZ() + 0.5, Items.IRON_SWORD, Items.SHIELD);
        });
        after(60, () -> g.refreshPositionAndAngles(AT.getX() + 9.5, ow.getBottomY() - 70, AT.getZ() + 0.5, 0.0F, 0.0F));
        after(20, () -> {
            check("fallen out of the world, it stands at its post", guards().isEmpty() && stands().size() == 1 && Math.abs(stands().get(0).getY() - Y) < 0.1 && all(Items.IRON_HELMET) == 1);
            sweep();
            g = raise(AT.getX() + 0.5, AT.getZ() + 0.5, Items.IRON_SWORD, Items.SHIELD);
        });
        after(60, () -> {
            // whoever takes it away with a word that is not a blow: a sweep of a server, a trap of another mod
            g.discard();
            check("taken away by whatever means, it leaves the stand", guards().isEmpty() && stands().size() == 1 && all(Items.IRON_HELMET) == 1 && all(Items.IRON_SWORD) == 1);
            sweep();
            g = raise(AT.getX() + 0.5, AT.getZ() + 0.5, Items.IRON_SWORD, Items.SHIELD);
        });
        after(60, () -> {
            // ---- an explosion, a piston, a portal
            ow.createExplosion(null, AT.getX() + 3.5, Y + 0.5, AT.getZ() + 0.5, 4.0F, net.minecraft.world.World.ExplosionSourceType.NONE);
        });
        after(10, () -> {
            check("an explosion does not scatter it", all(Items.IRON_HELMET) == 1 && all(Items.IRON_SWORD) == 1 && all(Items.SHIELD) == 1 && guards().size() + stands().size() == 1);
            sweep();
            g = raise(AT.getX() + 0.5, AT.getZ() + 0.5, Items.IRON_SWORD, Items.SHIELD);
        });
        after(60, () -> {
            g.setInNetherPortal(AT);
            BlockPos q = AT.west();
            ow.setBlockState(q, Blocks.PISTON.getDefaultState().with(net.minecraft.state.property.Properties.FACING, net.minecraft.util.math.Direction.EAST));
            ow.setBlockState(q.west(), Blocks.REDSTONE_BLOCK.getDefaultState());
        });
        after(30, () -> {
            note("after a piston: " + g.getPos().subtract(g.home()));
            ow.setBlockState(AT.west(2), Blocks.AIR.getDefaultState());
            ow.setBlockState(AT.west(), Blocks.AIR.getDefaultState());
            ow.setBlockState(AT, Blocks.AIR.getDefaultState());
        });
        until("it is back after a piston", 300, WatchTest2::home);
        after(1, () -> {
            check("pushed aside it comes back; and no portal takes it", home() && g.getWorld() == ow && !g.canUsePortals());
            // ---- a piece of the world put away and taken out again
            anna.teleport(ow, 0.5, Y, 0.5, 0.0F, 0.0F);
            WatchTest1.unground(AT, 40);
        });
        until("the guard is put away with its piece of the world", 1200, () -> {
            // (a server that has no time left puts nothing away)
            ow.getChunkManager().tick(() -> true, false);
            return g.isRemoved();
        });
        after(20, () -> {
            note("put away: " + g.getRemovalReason());
            check("put away with its piece of the world, it does not leave a stand", g.getRemovalReason() != null && g.getRemovalReason().shouldSave());
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    ow.setChunkForced((AT.getX() >> 4) + x, (AT.getZ() >> 4) + z, true);
                }
            }
        });
        until("it is taken out again", 1200, () -> !guards().isEmpty());
        after(40, () -> {
            HollowGuardEntity back = guards().isEmpty() ? null : guards().get(0);
            check("taken out again, it is the one it was, with all its things", back != null && back != g && guards().size() == 1 && stands().isEmpty() && back.has(EquipmentSlot.HEAD).isOf(Items.IRON_HELMET)
                && back.getMainHandStack().isOf(Items.IRON_SWORD) && back.getOffHandStack().isOf(Items.SHIELD) && anna.getUuid().equals(back.owner()));
            g = back;
            ground(AT, 40);
            // (the ground is laid bare for that: so is whoever stood on it)
            sweep();
            anna.teleport(ow, AT.getX() - 6.5, Y, AT.getZ() + 0.5, 90.0F, 0.0F);
            g = raise(AT.getX() + 0.5, AT.getZ() + 0.5, Items.IRON_SWORD, Items.AIR);
        });
        // ---- how long a candle burns
        after(60, () -> {
            DevSelfTest.day();
            check("by day it burns on for ten minutes", !g.isRemoved() && g.state() == HollowGuardEntity.STANDS);
            check("it is on the roll", Muster.of(server, anna.getUuid()) == 1 && Muster.here(ow, AT.add(3, 0, 0)) == 1);
            // ---- where there is nobody to guard
            anna.teleport(ow, AT.getX() + 100.5, Y, AT.getZ() + 0.5, 90.0F, 0.0F);
        });
        after(20, () -> put(EntityType.HUSK, ow, AT.getX() + 3.0, Y, AT.getZ() + 0.5, true));
        after(80, () -> {
            check("where there is nobody to guard it stands", made.get(0).isAlive() && ((LivingEntity)made.get(0)).getHealth() == ((LivingEntity)made.get(0)).getMaxHealth() && g.getTarget() == null);
            anna.teleport(ow, AT.getX() - 6.5, Y, AT.getZ() + 0.5, 90.0F, 0.0F);
        });
        until("its master is back and it sees to the husk", 400, () -> !made.get(0).isAlive());
        after(1, () -> {
            check("its master is back, and it is awake", !made.get(0).isAlive());
            clear();
        });
        after(60, () -> {
            check("and the coming of day does not put it out before that", g.state() == HollowGuardEntity.STANDS && g.wax() > 0.9F);
            burn(HollowGuardEntity.BURNS - 500);
            HollowGuardEntity.BURNS = 200;
        });
        until("it goes out by itself", 400, () -> g.isRemoved());
        after(2, () -> {
            check("when its time is over by day, it is a stand", stands().size() == 1 && guards().isEmpty() && all(Items.IRON_HELMET) == 1);
            check("and off the roll", Muster.of(server, anna.getUuid()) == 0);
            sweep();
            DevSelfTest.night();
            g = raise(AT.getX() + 0.5, AT.getZ() + 0.5, Items.IRON_SWORD, Items.AIR);
        });
        after(280, () -> {
            check("by night it burns till the morning, however long that is", !g.isRemoved() && g.state() == HollowGuardEntity.STANDS);
            DevSelfTest.day();
        });
        until("the morning puts it out", 400, () -> g.isRemoved());
        after(2, () -> {
            check("and the morning puts it out", stands().size() == 1 && guards().isEmpty());
            HollowGuardEntity.BURNS = 12000;
            sweep();
            DevSelfTest.night();
            // ---- bosses, and one who sleeps
            g = raise(AT.getX() + 0.5, AT.getZ() + 0.5, Items.IRON_SWORD, Items.AIR);
        });
        after(50, () -> {
            put(ModEntities.NIGHT_TERROR, ow, AT.getX() + 20.5, Y, AT.getZ() + 0.5, true);
            for (int i = 0; i < 2; i++) {
                ZombieEntity z = put(EntityType.ZOMBIE, ow, AT.getX() + 3.0, Y, AT.getZ() + 2.5 - i * 4, true);
                Foes.mark(z, 2000);
            }
            ArmorStandEntity st = stand(AT.getX() - 3.5, AT.getZ() + 0.5, 0.0F, Items.IRON_SWORD, Items.AIR);
            hold(anna, new ItemStack(Watch.WATCH_CANDLE));
            touch(anna, st);
            check("no candle is lit where a boss is", !st.isRemoved() && anna.getMainHandStack().getCount() == 1);
            hold(anna, ItemStack.EMPTY);
            st.discard();
        });
        after(100, () -> {
            check("near a boss it lifts no hand, neither against him nor against those he has brought along", g.getTarget() == null && g.state() == HollowGuardEntity.STANDS
                && made.stream().skip(1).allMatch(e -> ((LivingEntity)e).getHealth() == ((LivingEntity)e).getMaxHealth()));
            g.damage(ow.getDamageSources().mobAttack((LivingEntity)made.get(0)), 2.0F);
            g.damage(ow.getDamageSources().mobAttack((LivingEntity)made.get(1)), 2.0F);
        });
        after(40, () -> {
            check("nor when it is struck", g.getTarget() == null && ((LivingEntity)made.get(1)).getHealth() == ((LivingEntity)made.get(1)).getMaxHealth() && ((LivingEntity)made.get(0)).getHealth() == ((LivingEntity)made.get(0)).getMaxHealth());
            check("a boss is no foe of its anywhere, and a zombie is", !g.wants((LivingEntity)made.get(0)) && g.wants((LivingEntity)made.get(1)));
            made.get(0).discard();
        });
        until("the two that are left are beaten", 400, () -> made.stream().skip(1).noneMatch(Entity::isAlive));
        after(1, () -> {
            check("he is gone, and it sees to the rest", made.stream().skip(1).noneMatch(Entity::isAlive));
            clear();
            anna.removeStatusEffect(ModEffects.WEARINESS);
        });
        after(50, () -> {
            anna.setSneaking(true);
            touch(anna, g);
            anna.setSneaking(false);
            anna.teleport(ow, AT.getX() - 9.5, Y, AT.getZ() - 6.5, 90.0F, 0.0F);
        });
        after(60, () -> {
            // ---- one has walked off, and another gets up in the very same place
            HollowGuardEntity first = g, second = raise(AT.getX() + 0.5, AT.getZ() + 0.5, Items.IRON_SWORD, Items.AIR);
            check("where one has walked off another may get up, and both are on the roll", second != null && second != first && Muster.of(server, anna.getUuid()) == 2);
            second.discard();
            stands().forEach(Entity::discard);
            check("and when the one is a stand again the other is on it still", Muster.of(server, anna.getUuid()) == 1);
            g = first;
            check("its master lies down, with the guard at their heels", g.follows() && SleepManager.fallAsleep(anna, false));
        });
        until("its master dreams", 600, () -> SleepManager.isDreaming(anna) && anna.getWorld() != ow);
        after(100, () -> {
            SleepingBodyEntity body = SleepManager.body(anna.getUuid());
            note("the guard is " + (body == null ? "?" : g.distanceTo(body)) + " from the sleeper");
            check("it stands by whoever of them lies asleep, and does not go into the dream", body != null && g.getWorld() == ow && g.distanceTo(body) < 5.0F);
            listen(anna);
            put(EntityType.ZOMBIE, ow, body.getX() + 6.0, Y, body.getZ(), false);
        });
        until("there has been a fight by the bed", 400, () -> !made.get(0).isAlive());
        after(5, () -> {
            listen(anna);
            note("heard in the dream: " + times("entity.hollow_guard.far") + " of the far, " + heard.stream().filter(h -> h.contains("hollow_guard")).count() + " in all");
            check("the sleeper hears the clang of it, muffled", times("entity.hollow_guard.far") >= 1 && times("entity.hollow_guard.hurt") == 0);
            clear();
            hold(anna, new ItemStack(Watch.WATCH_CANDLE));
            ArmorStandEntity st = EntityType.ARMOR_STAND.create(anna.getServerWorld());
            st.equipStack(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
            st.refreshPositionAndAngles(anna.getX(), anna.getY(), anna.getZ(), 0.0F, 0.0F);
            anna.getServerWorld().spawnEntity(st);
            check("no candle is lit in a dream", !HollowGuardEntity.raise(anna, st, anna.getMainHandStack()) && !st.isRemoved());
            st.discard();
            hold(anna, ItemStack.EMPTY);
            SleepManager.wake(anna, SleepManager.Wake.WOKEN, 0.0F, null);
        });
        after(20, () -> {
            check("nothing is left of it but itself", guards().size() == 1 && stands().isEmpty());
            sweep();
            clear();
            anna.getInventory().clear();
            DevSelfTest.night();
            anna.teleport(ow, AT.getX() - 6.5, Y, AT.getZ() + 0.5, 90.0F, 0.0F);
            g = raise(AT.getX() + 0.5, AT.getZ() + 0.5, Items.IRON_SWORD, Items.AIR);
        });
        // ---- what the victories of its master teach it. The Night Terror: it goes farther
        after(60, () -> put(EntityType.ZOMBIE, ow, AT.getX() + 13.5, Y, AT.getZ() + 0.5, true));
        after(60, () -> {
            check("for one thirteen blocks off it does not stir", home() && g.getTarget() == null);
            DreamerState.of(anna).bump("wins.night_terror", 1);
        });
        until("it goes for the one thirteen blocks off", 300, () -> !made.get(0).isAlive());
        after(1, () -> {
            check("but the guard of whoever has beaten the Night Terror goes for them", !made.get(0).isAlive());
            clear();
            DreamerState.of(anna).counters.remove("wins.night_terror");
            // ---- the candle, put out before its time
            hold(anna, new ItemStack(Watch.WATCH_CANDLE));
            touch(anna, g);
            check("as long as its candle is as good as new it takes no other", anna.getMainHandStack().getCount() == 1);
            hold(anna, ItemStack.EMPTY);
            touch(anna, g);
            check("it minds strangers", g.minds());
        });
        after(210, () -> out(anna));
        after(HollowGuardEntity.SINK + 4, () -> {
            check("put out when it has burnt a while, it is gone", stands().size() == 1 && anna.getInventory().count(Watch.WATCH_CANDLE) == 0);
            check("and the stand keeps nothing of what its guard had in mind", stands().get(0).getCommandTags().isEmpty());
            hold(anna, new ItemStack(Watch.WATCH_CANDLE));
            touch(anna, stands().get(0));
            g = guards().get(0);
            check("so that it begins from nothing", !g.minds() && anna.getMainHandStack().isEmpty());
            DreamerState.of(anna).memory.putString("bogey", "guards");
        });
        after(60, () -> touch(anna, g));
        after(5, () -> {
            burn(6000);
            DevSelfTest.day();
        });
        after(45, () -> {
            note("half a candle: " + g.wax());
            check("half of it is gone, and that is to be seen", g.wax() > 0.35F && g.wax() < 0.6F && g.minds());
            out(anna);
            ItemStack stub = anna.getInventory().getMainHandStack().isOf(Watch.WATCH_CANDLE) ? anna.getMainHandStack() : anna.getInventory().main.stream().filter(q -> q.isOf(Watch.WATCH_CANDLE)).findFirst().orElse(ItemStack.EMPTY);
            note("what came back: " + stub + " " + stub.getNbt() + ", wax " + WatchCandleItem.wax(stub));
            check("with the Bogey beaten, what is left of it comes back", !stub.isEmpty() && WatchCandleItem.wax(stub) > 5000 && WatchCandleItem.wax(stub) < 6000 && stub.isItemBarVisible() && stub.getItemBarStep() < 8
                && !ItemStack.canCombine(stub, new ItemStack(Watch.WATCH_CANDLE)) && !new ItemStack(Watch.WATCH_CANDLE).isItemBarVisible());
        });
        after(HollowGuardEntity.SINK + 4, () -> {
            check("the stand keeps in mind that its guard minded strangers", stands().size() == 1 && stands().get(0).getCommandTags().size() == 1);
            DevSelfTest.night();
            ItemStack stub = anna.getInventory().main.stream().filter(q -> q.isOf(Watch.WATCH_CANDLE)).findFirst().orElse(ItemStack.EMPTY).copy();
            anna.getInventory().clear();
            hold(anna, stub);
            touch(anna, stands().get(0));
            hold(anna, ItemStack.EMPTY);
            g = guards().get(0);
            check("lit again, it burns for as long as there is wax in it, and the guard minds whom it minded", g.minds() && g.wax() > 0.35F && g.wax() < 0.6F);
        });
        after(HollowGuardEntity.RISE + 10, () -> {
            out(anna);
            ItemStack stub = anna.getInventory().main.stream().filter(q -> q.isOf(Watch.WATCH_CANDLE)).findFirst().orElse(ItemStack.EMPTY);
            check("lit by mistake, the same stub comes back, and not a whole one", WatchCandleItem.wax(stub) > 5000 && WatchCandleItem.wax(stub) < 6000);
            anna.getInventory().clear();
        });
        after(HollowGuardEntity.SINK + 4, () -> {
            // (a stub that burns out in the middle of the night)
            ItemStack drop = new ItemStack(Watch.WATCH_CANDLE);
            drop.getOrCreateNbt().putInt("Wax", 120);
            hold(anna, drop);
            touch(anna, stands().get(0));
            hold(anna, ItemStack.EMPTY);
            g = guards().get(0);
        });
        until("a stub burns out by night", 400, () -> g.isRemoved());
        after(1, () -> {
            check("a stub does not last till the morning if there is not enough of it", g.isRemoved() && ow.isNight() && stands().size() == 1);
            DreamerState.of(anna).memory.remove("bogey");
            sweep();
            // ---- the Eater: what the night has knocked out of it is made good by the morning
            g = raise(AT.getX() + 0.5, AT.getZ() + 0.5, Items.IRON_SWORD, Items.AIR);
        });
        after(60, () -> g.damage(ow.getDamageSources().generic(), 1000.0F));
        after(4, () -> {
            check("beaten: a quarter is gone", worn(EquipmentSlot.CHEST) == 60 && worn(EquipmentSlot.MAINHAND) == 63);
            ow.setTimeOfDay(ow.getTimeOfDay() - ow.getTimeOfDay() % 24000L + 23970L);
        });
        after(80, () -> {
            check("the morning is there, and what is gone is gone", ow.getTimeOfDay() % 24000L < 1000L && worn(EquipmentSlot.CHEST) == 60 && worn(EquipmentSlot.MAINHAND) == 63);
            DevSelfTest.night();
            DreamerState.of(anna).bump("wins.dream_eater", 1);
            sweep();
            g = raise(AT.getX() + 0.5, AT.getZ() + 0.5, Items.IRON_SWORD, Items.AIR);
        });
        // (twice in one night, and once more got up at the end of it)
        after(60, () -> g.damage(ow.getDamageSources().generic(), 1000.0F));
        after(4, () -> {
            hold(anna, new ItemStack(Watch.WATCH_CANDLE));
            touch(anna, stands().get(0));
            g = guards().get(0);
        });
        after(60, () -> g.damage(ow.getDamageSources().generic(), 1000.0F));
        after(4, () -> {
            check("beaten twice: half is gone", worn(EquipmentSlot.CHEST) == 120 && worn(EquipmentSlot.MAINHAND) == 126);
            // (somebody takes the sword and hangs another one there)
            stands().get(0).equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.STONE_SWORD));
            stands().get(0).getEquippedStack(EquipmentSlot.MAINHAND).setDamage(20);
        });
        after(45, () -> {
            check("as long as it is dark, that is so", worn(EquipmentSlot.CHEST) == 120);
            ow.setTimeOfDay(ow.getTimeOfDay() - ow.getTimeOfDay() % 24000L + 23970L);
        });
        after(80, () -> {
            note("in the morning: chest " + worn(EquipmentSlot.CHEST) + ", head " + worn(EquipmentSlot.HEAD) + ", hand " + worn(EquipmentSlot.MAINHAND));
            check("whoever has beaten the Eater finds it whole in the morning", worn(EquipmentSlot.CHEST) == 0 && worn(EquipmentSlot.HEAD) == 0 && worn(EquipmentSlot.LEGS) == 0 && worn(EquipmentSlot.FEET) == 0);
            check("and only what has hung there all the time", worn(EquipmentSlot.MAINHAND) == 20);
            DevSelfTest.night();
            sweep();
            g = raise(AT.getX() + 0.5, AT.getZ() + 0.5, Items.IRON_SWORD, Items.AIR);
        });
        after(60, () -> {
            g.damage(ow.getDamageSources().generic(), 20.0F);
            hurt = g.getHealth();
            ow.setTimeOfDay(ow.getTimeOfDay() - ow.getTimeOfDay() % 24000L + 23970L);
        });
        after(80, () -> {
            note("in the night it had " + hurt + ", and in the morning it has " + g.getHealth());
            check("nor is one that is still about any the worse for the night", hurt < 20.0F && !g.isRemoved() && g.getHealth() == g.getMaxHealth());
            DreamerState.of(anna).counters.remove("wins.dream_eater");
            sweep();
            anna.getInventory().clear();
            server.getPlayerManager().remove(anna);
            server.getPlayerManager().remove(bob);
            WatchTest1.unground(AT, 40);
            DevSelfTest.day();
        });
        if (System.getProperty("dreamrift.nail.siege") != null) {
            WatchSiege.script(server);
        }
    }
}
