package com.windykindy49.dreamrift.waking;

import static com.windykindy49.dreamrift.DevWakingDoor.after;
import static com.windykindy49.dreamrift.DevWakingDoor.note;
import static com.windykindy49.dreamrift.waking.DevScenes.m;
import static com.windykindy49.dreamrift.waking.DevScenes.ready;
import static com.windykindy49.dreamrift.waking.DevScenes.ww;
import static com.windykindy49.dreamrift.waking.DevWaking.d;
import static com.windykindy49.dreamrift.waking.DevWaking.p;
import static com.windykindy49.dreamrift.waking.DevWaking.sleep;

import com.windykindy49.dreamrift.core.SleepManager;
import java.util.List;
import java.util.Random;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;

/** How hard the duel at the end of the seventh morning is: fought over and over by somebody who plays as most people do. Asked for with -Ddreamrift.waking.balance=true. */
final class DevBalance {
    private static final double SPARE = 200.0;
    private static final Item[][] GEAR = {{Items.STONE_SWORD}, {Items.IRON_SWORD, Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS, Items.SHIELD},
        {Items.DIAMOND_SWORD, Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS, Items.SHIELD},
        {Items.NETHERITE_SWORD, Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS, Items.SHIELD}};
    private static final String[] NAMES = {"stone, no armour", "iron", "diamond", "netherite, enchanted"};

    private DevBalance() {
    }

    private static ItemStack made(Item item, int gear) {
        ItemStack s = new ItemStack(item);
        if (gear == 3) {
            if (item == Items.NETHERITE_SWORD) {
                s.addEnchantment(Enchantments.SHARPNESS, 5);
            } else if (item != Items.SHIELD) {
                s.addEnchantment(Enchantments.PROTECTION, 4);
            }
        }
        return s;
    }

    private static void wear(int gear) {
        p.getInventory().clear();
        p.getInventory().selectedSlot = 0;
        EquipmentSlot[] slots = {EquipmentSlot.MAINHAND, EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.OFFHAND};
        for (int i = 0; i < GEAR[gear].length; i++) {
            p.equipStack(slots[i], made(GEAR[gear][i], gear));
        }
        // he wears what one has at home: that is the same
        d().realInventory = p.getInventory().writeNbt(new net.minecraft.nbt.NbtList());
    }

    /** One fight; gives how much life one has left (below nought: one has lost), and how long it took. */
    private static double[] fight(int gear, int right, Random r) {
        Table t = (Table)m().scene;
        p.clearStatusEffects();
        Table.back(p);
        p.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(20.0 + SPARE);
        wear(gear);
        t.staged(m(), p, right);
        Vec3d mid = Vec3d.ofBottomCenter(m().shot.dreamt(t.arena()));
        p.setPosition(mid.x - 4.5, mid.y, mid.z);
        p.setHealth(p.getMaxHealth());
        p.timeUntilRegen = 0;
        p.getHungerManager().setFoodLevel(20);
        p.getHungerManager().setSaturationLevel(5.0F);
        p.setVelocity(Vec3d.ZERO);
        p.velocityModified = false;
        Vec3d kick = Vec3d.ZERO;
        int side = 1, sideFor = 0;
        boolean stands = false;
        for (int tick = 0; tick < 3000; tick++) {
            for (WakingDoubleEntity one : List.copyOf(ww().getEntitiesByType(WakingThings.DOUBLE, e -> !e.isRemoved()))) {
                one.age++;
                one.tick();
            }
            p.age++;
            // (what guards one for a moment after every blow runs out in the tick of the world, not in one's own)
            p.timeUntilRegen = Math.max(0, p.timeUntilRegen - 1);
            p.playerTick();
            if (p.velocityModified) {
                kick = p.getVelocity().multiply(1.0, 0.0, 1.0);
                p.velocityModified = false;
                p.setVelocity(Vec3d.ZERO);
            }
            double left = p.getHealth() - SPARE;
            if (left <= 0.0) {
                return new double[]{-1.0, tick};
            }
            WakingDoubleEntity he = t.he();
            if (t.phase() != Table.Phase.FIGHTS) {
                return new double[]{left, tick, t.duel().blows(), t.duel().cries()};
            }
            Vec3d to = he.getPos().subtract(p.getPos()).multiply(1.0, 0.0, 1.0), way = to.normalize(), across = new Vec3d(-way.z, 0.0, way.x);
            double far = to.length(), pace = p.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED) * 2.16;
            Vec3d go = Vec3d.ZERO;
            if (far > 2.8) {
                go = way.multiply(pace * (far > 4.5 ? 1.3 : 1.0));
            } else {
                if (--sideFor <= 0) {
                    sideFor = 10 + r.nextInt(16);
                    side = r.nextBoolean() ? 1 : -1;
                    stands = r.nextFloat() < 0.4F;
                }
                go = stands ? Vec3d.ZERO : across.multiply(side * pace * 0.9).add(way.multiply(far < 1.8 ? -pace * 0.5 : 0.0));
            }
            Vec3d next = p.getPos().add(go).add(kick), off = next.subtract(mid).multiply(1.0, 0.0, 1.0);
            next = off.length() > 23.0 ? mid.add(off.multiply(23.0 / off.length())) : next;
            kick = kick.multiply(0.6);
            p.setPosition(next.x, mid.y, next.z);
            p.setOnGround(true);
            p.setYaw((float)(MathHelper.atan2(way.z, way.x) * 180.0 / Math.PI) - 90.0F);
            if (far < 3.0 && p.getAttackCooldownProgress(0.5F) >= 0.95F && r.nextFloat() < 0.35F) {
                p.attack(he);
            }
        }
        return new double[]{-2.0, 3000};
    }

    static void run(MinecraftServer server) {
        after(5, () -> {
            DevWaking.begin();
            ready(6);
        });
        sleep();
        DevWaking.laidOut(170, () -> SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null));
        after(20, () -> note("balance: in the morning " + m().kind));
        for (Difficulty hard : new Difficulty[]{Difficulty.NORMAL, Difficulty.HARD}) {
            for (int gear = 0; gear < GEAR.length; gear++) {
                for (int right : new int[]{0, 2, 4, 5, 6, 7, 8}) {
                    int g = gear;
                    after(2, () -> {
                        server.setDifficulty(hard, true);
                        Random r = new Random(77L * right + g);
                        int won = 0, n = 12;
                        double left = 0.0, took = 0.0, blows = 0.0;
                        for (int i = 0; i < n; i++) {
                            double[] f = fight(g, right, r);
                            took += f[1];
                            if (f[0] > 0.0) {
                                won++;
                                left += f[0];
                                blows += f[2];
                            }
                        }
                        note(String.format(java.util.Locale.ROOT, "balance: %-6s %-20s right %d: won %2d of %d, life left %4.1f, seconds %4.1f, his blows %4.1f", hard.getName(), NAMES[g], right, won, n, won == 0 ? 0.0 : left / won,
                            took / n / 20.0, won == 0 ? 0.0 : blows / won));
                    });
                }
            }
        }
        after(2, () -> {
            server.setDifficulty(Difficulty.EASY, true);
            p.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(20.0);
            Table.back(p);
            p.setHealth(20.0F);
            m().leave(p);
        });
        after(5, DevWaking::end);
    }
}
