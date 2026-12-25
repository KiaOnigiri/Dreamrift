package com.windykindy49.dreamrift.waking;

import com.windykindy49.dreamrift.client.sound.DreamAir;
import java.util.List;
import net.minecraft.block.DoorBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/**
 * What can only be heard. The client writes its sound into a file meanwhile (see wears.sh), and here is written down when what was done: MARK (something begins or ends), FOOT (a foot
 * of the one who plays comes down), LEAF (a door has moved), HEARD (a sound that the game begins), AIR (what is about one). The same is done in an ordinary morning first, and then in
 * a false one that has this wrong and no other.
 */
final class DevWakingEars {
    private static boolean listening;
    private static double feet;
    private static String air = "";
    private static BlockPos leafAt;
    private static Boolean leafOpen;

    private DevWakingEars() {
    }

    private static void say(String what) {
        com.windykindy49.dreamrift.Dreamrift.LOG.info("EARS " + System.currentTimeMillis() + " " + what);
    }

    static void tick(MinecraftClient c) {
        if (!listening || c.player == null || c.world == null) {
            return;
        }
        ClientPlayerEntity p = c.player;
        if (Math.floor(p.distanceTraveled) != Math.floor(feet)) {
            say(String.format(java.util.Locale.ROOT, "FOOT %.2f", p.distanceTraveled));
        }
        feet = p.distanceTraveled;
        if (leafAt != null) {
            net.minecraft.block.BlockState st = c.world.getBlockState(leafAt);
            Boolean open = st.getBlock() instanceof DoorBlock ? st.get(DoorBlock.OPEN) : null;
            if (open != null && leafOpen != null && !open.equals(leafOpen)) {
                say("LEAF " + (open ? "open" : "shut"));
            }
            leafOpen = open;
        }
        String now = DreamAir.ground() + " " + DreamAir.near();
        if (!now.equals(air)) {
            air = now;
            say("AIR " + now);
        }
    }

    private static void mark(String what) {
        DevWakingShots.step("mark " + what, c -> say("MARK " + what), null, 0, 0, null);
    }

    private static void pause(int ticks) {
        DevWakingShots.step("quiet", c -> { }, null, 0, ticks, null);
    }

    static void all(List<String> ids) {
        DevWakingShots.step("listens", c -> {
            if (!listening) {
                listening = true;
                c.getSoundManager().registerListener((sound, set) -> say(String.format(java.util.Locale.ROOT, "HEARD %s at %.1f %.1f %.1f from one %.1f vol %.2f pitch %.2f", sound.getId(), sound.getX(), sound.getY(), sound.getZ(),
                    MinecraftClient.getInstance().player == null ? 0.0 : Math.sqrt(MinecraftClient.getInstance().player.squaredDistanceTo(sound.getX(), sound.getY(), sound.getZ())), sound.getVolume(), sound.getPitch())));
            }
        }, null, 0, 2, null);
        // an ordinary morning, to compare with
        if (ids.stream().anyMatch(id -> id.startsWith("steps_") || id.equals("door_late"))) {
            still();
            walk("awake planks", 4.5, 8.4, 4.5, 2.4, 26);
            walk("awake grass", -2.2, 11.5, 8.0, 11.5, 44);
            door("awake door");
        }
        for (String id : ids) {
            switch (id) {
                case "halls" -> halls();
                case "nobody" -> nobody();
                case "eyes" -> eyes();
                case "table" -> table();
                case "below" -> below();
                default -> {
                }
            }
            if (List.of("halls", "nobody", "eyes", "table", "below").contains(id)) {
                continue;
            }
            DevWakingShots.under(true);
            DevWakingShots.step("wrong: " + id, c -> Morning.forcedOdd = new java.util.ArrayList<>(List.of(id, "moon_day")), null, 0, 1, null);
            DevWakingShots.sleep();
            DevWakingShots.ready();
            DevWakingShots.wake();
            DevWakingShots.settled(30);
            still();
            if (id.startsWith("steps_")) {
                walk(id + " planks", 4.5, 8.4, 4.5, 2.4, 26);
                walk(id + " grass", -2.2, 11.5, 8.0, 11.5, 44);
            } else if (id.equals("door_late")) {
                door(id + " door");
            } else {
                beast(id);
            }
            up();
        }
        DevWakingShots.step("no more", c -> Morning.forcedOdd = List.of(), null, 0, 1, null);
    }

    private static void up() {
        DevWakingShots.server("wakes", 5, p -> {
            Morning m = Morning.in(p);
            if (m != null) {
                m.leave(p);
            }
        });
        DevWakingShots.settled(20);
    }

    /** Nobody but the one who plays makes a sound: they stand still, and those who would talk are silent, but for the one who is listened to. */
    private static void still() {
        DevWakingShots.server("still", 3, p -> p.getServerWorld().iterateEntities().forEach(e -> {
            if (e instanceof MobEntity mob) {
                mob.setAiDisabled(true);
                mob.setSilent(true);
                if (mob instanceof net.minecraft.entity.passive.VillagerEntity || mob instanceof net.minecraft.entity.passive.CatEntity || mob instanceof net.minecraft.entity.passive.ChickenEntity && mob.getZ() > DevWakingShots.home.o.getZ() + 10.0) {
                    // (out of the way of whoever walks there)
                    mob.refreshPositionAndAngles(mob.getX(), mob.getY(), DevWakingShots.home.o.getZ() + 13.7, 0.0F, 0.0F);
                }
            }
        }));
    }

    /** On one's own feet from there to there, and then one stands. */
    private static void walk(String what, double x, double z, double tx, double tz, int ticks) {
        DevWakingShots.server("stands " + what, 16, p -> {
            Vec3d from = new Vec3d(DevWakingShots.home.o.getX() + DevWakingShots.shift() + x, DevWakingShots.home.o.getY(), DevWakingShots.home.o.getZ() + z);
            p.getAbilities().flying = false;
            p.getAbilities().allowFlying = false;
            p.sendAbilitiesUpdate();
            p.teleport(p.getServerWorld(), from.x, from.y, from.z, (float)(Math.atan2(tz - z, tx - x) * 180.0 / Math.PI) - 90.0F, 4.0F);
        });
        pause(20);
        mark(what);
        DevWakingShots.step("walks " + what, c -> c.options.forwardKey.setPressed(true), null, 0, ticks, null);
        DevWakingShots.step("stops " + what, c -> {
            c.options.forwardKey.setPressed(false);
            say("STOP " + what);
        }, null, 0, 50, null);
        mark("end");
    }

    /** One goes up to the door, opens it with one's hand and shuts it. */
    private static void door(String what) {
        DevWakingShots.server("before the door", 20, p -> {
            BlockPos at = DevWakingShots.home.door.add(DevWakingShots.shift(), 0, 0);
            leafAt = at;
            leafOpen = null;
            Doings.leaf(p.getServerWorld(), at, false);
            p.getAbilities().flying = false;
            p.getAbilities().allowFlying = false;
            p.sendAbilitiesUpdate();
            p.teleport(p.getServerWorld(), at.getX() + 0.5, at.getY(), at.getZ() + 2.6, 180.0F, 12.0F);
        });
        pause(30);
        mark(what);
        for (int i = 0; i < 4; i++) {
            DevWakingShots.step("the hand on the door", c -> {
                BlockPos at = leafAt;
                c.interactionManager.interactBlock(c.player, Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(at), Direction.SOUTH, at, false));
                say("HAND");
            }, null, 0, 50, null);
        }
        mark("end");
        DevWakingShots.step("no door", c -> leafAt = null, null, 0, 1, null);
    }

    /** One stands before a beast till it has spoken, three times over. */
    private static void beast(String id) {
        DevWakingShots.server("up to " + id, 20, p -> {
            Morning m = Morning.in(p);
            Odd o = m == null ? null : m.odd.stream().filter(x -> x.what.id.equals(id)).findFirst().orElse(null);
            Entity e = o == null || o.whom.isEmpty() ? null : p.getServerWorld().getEntity(o.whom.get(0));
            if (e == null) {
                say("NOBODY " + id);
                return;
            }
            say("IT IS " + net.minecraft.registry.Registries.ENTITY_TYPE.getId(e.getType()) + " at " + e.getBlockPos().toShortString());
            // (to look at it is to notice it: one stands with one's side to it)
            Vec3d at = e.getPos().add(0.0, 0.0, 2.5);
            p.teleport(p.getServerWorld(), at.x, at.y, at.z, 90.0F, 0.0F);
        });
        mark(id);
        pause(id.equals("rooster_low") ? 520 : 500);
        mark("end");
    }

    /** The halls of the house turned inside out: what is in the air of them, a walk there, and the rooms in the rain. */
    private static void halls() {
        DevWakingShots.stage(3);
        still();
        at("halls first", p -> new Vec3d[]{new Vec3d(9.5, 0.0, 12.5), new Vec3d(9.5, 0.0, 26.0)});
        mark("halls first");
        pause(700);
        mark("end");
        walk("halls walk", 9.5, 12.5, 9.5, 26.0, 60);
        at("halls rooms", p -> new Vec3d[]{new Vec3d(4.5, 0.0, 7.5), new Vec3d(4.5, 0.0, 2.0)});
        mark("halls rooms");
        pause(400);
        mark("end");
        walk("rooms walk", 4.5, 8.4, 4.5, 2.4, 26);
        up();
    }

    private static void turns(float yaw, float pitch) {
        DevWakingShots.step("turns", c -> {
            c.player.setYaw(c.player.getYaw() + yaw);
            c.player.setPitch(pitch);
        }, null, 0, 1, null);
    }

    /** Bare canvas: what is in the air of it, the thread where one looks and where one no longer does, a step on it, and whoever comes up behind one's back. */
    private static void nobody() {
        DevWakingShots.stage(4);
        mark("white air");
        pause(260);
        mark("end");
        mark("looks about");
        for (int k = 0; k < 96; k++) {
            turns(3.75F, (float)Math.sin(k * 0.2) * 24.0F);
            pause(1);
        }
        mark("end");
        walk("on canvas", 4.5, 5.4, 4.5, 14.0, 44);
        for (Nobody.Noise what : new Nobody.Noise[]{Nobody.Noise.STEPS, Nobody.Noise.DOOR, Nobody.Noise.LID, Nobody.Noise.LAST}) {
            mark("behind " + what);
            DevWakingShots.server("somebody", 1, p -> ((Nobody)Morning.in(p).scene).begins(Morning.in(p), p, what));
            pause(92);
            mark("end");
            pause(24);
        }
        mark("turns round");
        DevWakingShots.server("somebody", 1, p -> ((Nobody)Morning.in(p).scene).begins(Morning.in(p), p, Nobody.Noise.STEPS));
        pause(34);
        turns(170.0F, 0.0F);
        pause(70);
        mark("end");
        up();
    }

    /** In a dream like any other: what is heard of a fight about one's own body, five blows of it, and that he who fought there has fallen. */
    private static void below() {
        DevWakingShots.under(false);
        DevWakingShots.sleep();
        DevWakingShots.step("asleep", c -> { }, () -> {
            net.minecraft.client.world.ClientWorld w = MinecraftClient.getInstance().world;
            return w != null && !w.getRegistryKey().equals(net.minecraft.world.World.OVERWORLD);
        }, 900, 30, null);
        DevWakingShots.settled(30);
        still();
        pause(60);
        mark("a dream");
        pause(60);
        mark("end");
        mark("the fight below");
        for (int k = 0; k < 5; k++) {
            DevWakingShots.server("strikes", 1, p -> Guard.below(p, WakingThings.FAR_FIGHT, 0.7F, 0.92F + p.getRandom().nextFloat() * 0.16F));
            pause(16);
        }
        pause(20);
        mark("end");
        mark("he has fallen");
        DevWakingShots.server("falls", 1, p -> Guard.below(p, WakingThings.APART, 1.0F, 0.72F));
        pause(50);
        mark("end");
        DevWakingShots.server("wakes", 5, p -> com.windykindy49.dreamrift.core.SleepManager.wake(p, com.windykindy49.dreamrift.core.SleepManager.Wake.SELF, 0.0F, null));
        DevWakingShots.settled(20);
    }

    /** He at his work, with the key at his belt; and what is heard when it is taken from him, when he finds it gone, when he has it back, and when it turns in the lock. */
    private static void eyes() {
        DevWakingShots.owned(true, net.minecraft.entity.EntityType.CAT);
        DevWakingShots.stage(5);
        mark("he works");
        for (int k = 0; k < 7; k++) {
            DevWakingShots.server("near him", 70, p -> {
                Vec3d h = DevWakingShots.eyes(p).he().getPos(), b = Vec3d.fromPolar(0.0F, DevWakingShots.eyes(p).he().bodyYaw + 180.0F).multiply(2.2);
                p.teleport(p.getServerWorld(), h.x + b.x, DevWakingShots.home.o.getY(), h.z + b.z, DevWakingShots.eyes(p).he().bodyYaw, -10.0F);
            });
        }
        mark("end");
        mark("calls him");
        DevWakingShots.server("calls", 110, p -> DevWakingShots.eyes(p).says(Morning.in(p), p));
        mark("end");
        snatch("the key");
        pause(330);
        mark("end");
        snatch("the lock");
        pause(6);
        DevWakingShots.server("to the door", 60, p -> {
            BlockPos at = DevWakingShots.home.door.add(DevWakingShots.shift(), 0, 0).north();
            p.teleport(p.getServerWorld(), at.getX() + 0.5, at.getY(), at.getZ() + 0.4, 0.0F, 0.0F);
        });
        mark("end");
        up();
        DevWakingShots.owned(false, null);
    }

    /** From behind, with a paw, as often as it takes till he does not see it. */
    private static void snatch(String what) {
        mark(what);
        for (int k = 0; k < 6; k++) {
            DevWakingShots.server("a paw", 12, p -> {
                OtherEyes e = DevWakingShots.eyes(p);
                if (!e.key()) {
                    return;
                }
                Vec3d h = e.he().getPos(), b = Vec3d.fromPolar(0.0F, e.he().bodyYaw + 170.0F).multiply(1.0);
                p.setPosition(h.x + b.x, DevWakingShots.home.o.getY(), h.z + b.z);
                Vec3d to = e.keyAt().subtract(p.getEyePos());
                p.setYaw((float)(Math.atan2(to.z, to.x) * 180.0 / Math.PI) - 90.0F);
                p.setPitch((float)(-Math.atan2(to.y, to.horizontalLength()) * 180.0 / Math.PI));
                e.paws(Morning.in(p), p);
            });
        }
    }

    /** The kitchen, and he behind his cup; what he says; what it sounds like to be given something back, and to have something taken; the duel, and how it ends. */
    private static void table() {
        DevWakingShots.server("what one has", 1, p -> {
            WakingData.of(p).remove("passed");
            p.getInventory().clear();
            p.getInventory().setStack(0, new net.minecraft.item.ItemStack(net.minecraft.item.Items.DIAMOND_SWORD));
            p.equipStack(net.minecraft.entity.EquipmentSlot.OFFHAND, new net.minecraft.item.ItemStack(net.minecraft.item.Items.SHIELD));
        });
        DevWakingShots.stage(6);
        DevWakingShots.server("sits down", 2, p -> DevWakingShots.table(p).sit(Morning.in(p), p));
        mark("he speaks");
        pause(70);
        for (int i = 0; i < 3; i++) {
            DevWakingShots.server("answers", 80, p -> DevWakingShots.table(p).answered(Morning.in(p), p, 0));
        }
        mark("end");
        for (int i = 0; i < Table.NINE; i++) {
            boolean is = i != 1 && i < 4;
            mark(is ? "right " + i : "wrong " + i);
            DevWakingShots.server("answers", 62, p -> DevWakingShots.table(p).answered(Morning.in(p), p, is ? DevWakingShots.table(p).truth() : (DevWakingShots.table(p).truth() + 1) % 4));
            mark("end");
            DevWakingShots.step("the next", c -> { }, () -> DevWakingShots.table(DevWakingShots.player(MinecraftClient.getInstance())).phase() != Table.Phase.HEARS, 200, 6, null);
        }
        mark("the room gives");
        pause(110);
        mark("end");
        mark("the duel");
        for (int k = 0; k < 11; k++) {
            DevWakingShots.server("a blow", 34, p -> {
                Table t = DevWakingShots.table(p);
                p.setHealth(p.getMaxHealth());
                if (t.phase() == Table.Phase.FIGHTS) {
                    p.swingHand(Hand.MAIN_HAND);
                    p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(), net.minecraft.sound.SoundEvents.ENTITY_PLAYER_ATTACK_STRONG, net.minecraft.sound.SoundCategory.PLAYERS, 1.0F, 1.0F);
                    t.he().damage(p.getDamageSources().playerAttack(p), t.he().getMaxHealth() / 9.0F);
                }
            });
        }
        DevWakingShots.server("struck down", 1, p -> {
            WakingDoubleEntity he = DevWakingShots.table(p).he();
            he.timeUntilRegen = 0;
            he.damage(p.getDamageSources().playerAttack(p), 900.0F);
        });
        mark("end");
        mark("his hand");
        DevWakingShots.step("his hand", c -> { }, () -> DevWakingShots.table(DevWakingShots.player(MinecraftClient.getInstance())).phase() == Table.Phase.HAND, 400, 30, null);
        DevWakingShots.server("takes it", 60, p -> DevWakingShots.table(p).touched(Morning.in(p), p, DevWakingShots.table(p).he()));
        DevWakingShots.server("answers", 90, p -> DevWakingShots.table(p).answered(Morning.in(p), p, 0));
        mark("end");
        DevWakingShots.settled(40);
    }

    private static void at(String what, java.util.function.Function<ServerPlayerEntity, Vec3d[]> where) {
        DevWakingShots.server("stands " + what, 40, p -> {
            Vec3d[] v = where.apply(p);
            Vec3d o = new Vec3d(DevWakingShots.home.o.getX() + DevWakingShots.shift(), DevWakingShots.home.o.getY(), DevWakingShots.home.o.getZ());
            p.getAbilities().flying = false;
            p.getAbilities().allowFlying = false;
            p.sendAbilitiesUpdate();
            Vec3d a = o.add(v[0]), b = o.add(v[1]);
            p.teleport(p.getServerWorld(), a.x, a.y, a.z, (float)(Math.atan2(b.z - a.z, b.x - a.x) * 180.0 / Math.PI) - 90.0F, 0.0F);
        });
    }
}
