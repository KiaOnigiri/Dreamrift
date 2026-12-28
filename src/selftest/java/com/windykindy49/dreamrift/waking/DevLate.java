package com.windykindy49.dreamrift.waking;

import static com.windykindy49.dreamrift.DevWakingDoor.after;
import static com.windykindy49.dreamrift.DevWakingDoor.check;
import static com.windykindy49.dreamrift.DevWakingDoor.note;
import static com.windykindy49.dreamrift.waking.DevScenes.m;
import static com.windykindy49.dreamrift.waking.DevScenes.ready;
import static com.windykindy49.dreamrift.waking.DevScenes.to;
import static com.windykindy49.dreamrift.waking.DevScenes.ww;
import static com.windykindy49.dreamrift.waking.DevWaking.d;
import static com.windykindy49.dreamrift.waking.DevWaking.home;
import static com.windykindy49.dreamrift.waking.DevWaking.ow;
import static com.windykindy49.dreamrift.waking.DevWaking.p;
import static com.windykindy49.dreamrift.waking.DevWaking.sleep;

import com.windykindy49.dreamrift.core.SleepManager;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** The checks of the last three mornings: nobody (w13), through other eyes (w14), the kitchen table (w15). */
final class DevLate {
    private DevLate() {
    }

    // ------------------------------------------------------------------------------------------------ nobody

    private static Nobody nobody() {
        return m() == null || !(m().scene instanceof Nobody n) ? null : n;
    }

    /** How many of the blocks of the house in this box are bare canvas now, and how many there are. */
    private static int[] bare(int x0, int y0, int z0, int x1, int y1, int z1) {
        int bare = 0, all = 0;
        for (BlockPos q : BlockPos.iterate(home.o.add(x0, y0, z0), home.o.add(x1, y1, z1))) {
            if (!ow.getBlockState(q).isAir()) {
                all++;
                bare += nobody().bare(m(), ww(), q) ? 1 : 0;
            }
        }
        return new int[]{bare, all};
    }

    private static void look(float yaw, float pitch) {
        p.setYaw(yaw);
        p.setHeadYaw(yaw);
        p.setPitch(pitch);
    }

    static void nobody(MinecraftServer server) {
        int[] was = new int[4];
        after(5, () -> {
            DevWaking.begin();
            ready(4);
            DevWaking.print = home.print();
        });
        sleep();
        DevWaking.laidOut(170, () -> {
            check("the fifth morning is made ready: nobody", () -> m() != null && m().state == Morning.READY && m().kind == 5 && nobody() != null && m().shot.ground != null);
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
        });
        after(3, () -> {
            Vec3d from = p.getPos().subtract(Vec3d.ofBottomCenter(m().shot.dreamt(home.head)));
            check("one comes to oneself on the floor by the bed, and not on the headboard", () -> Math.abs(from.y) < 0.2 && from.horizontalLength() < 2.3);
            nobody().hush(100000);
            was[1] = Nobody.KEEP;
            Nobody.KEEP = 14;
            to(Vec3d.ofBottomCenter(m().shot.dreamt(home.o.add(3, 0, 5))));
            look(180.0F, 5.0F);
        });
        after(30, () -> {
            // (what is by the bed one has just got up from is there without being looked at, and goes when it goes)
            Vec3d woke = nobody().wakes(m()).add(0.0, 0.9, 0.0);
            int bare = 0, all = 0;
            for (BlockPos q : BlockPos.iterate(home.o.add(1, 0, 0), home.o.add(5, 2, 0))) {
                if (!ow.getBlockState(q).isAir() && Vec3d.ofCenter(q).distanceTo(woke) > 2.6) {
                    all++;
                    bare += nobody().bare(m(), ww(), q) ? 1 : 0;
                }
            }
            int b = bare, a = all;
            note("before one's eyes are open " + b + " of " + a + " are bare, looked at " + nobody().got() + ", at " + m().ticks + " ticks");
            check("one's eyes open upon nothing at all", () -> b == a && a >= 5 && nobody().got() == 0);
            was[3] = Nobody.OPENS;
            Nobody.OPENS = 0;
        });
        after(40, () -> {
            Nobody n = nobody();
            int[] north = bare(1, 0, 0, 5, 2, 0), south = bare(1, 0, 9, 5, 2, 9), yard = bare(-3, -1, 12, 12, -1, 14);
            note("nobody: " + n.all() + " to be looked at, " + n.got() + " looked at; bare of the wall before one's eyes " + north[0] + " of " + north[1] + ", of the one behind " + south[0] + " of " + south[1] + ", of the yard " + yard[0] + " of " + yard[1]);
            check("what one looks at is there", () -> north[0] <= 2 && north[1] >= 14);
            check("behind one's back there is nothing but canvas", () -> south[0] >= south[1] - 3 && yard[0] == yard[1]);
            check("and one can stand on it", () -> ww().getBlockState(m().shot.dreamt(home.outside.down())).isOf(WakingThings.BLANK));
            check("the chest before one's eyes has in it what it has at home", () -> ww().getBlockEntity(m().shot.dreamt(home.chest)) instanceof ChestBlockEntity c && c.count(Items.EMERALD) == 5);
            check("the bed stands there, and is not to be made out", () -> ww().getBlockState(m().shot.dreamt(home.head)).isOf(WakingThings.BLANK_BED) && ww().getBlockState(m().shot.dreamt(home.foot)).isOf(WakingThings.BLANK_BED));
            int living = 0;
            for (Entity e : ww().iterateEntities()) {
                living += e instanceof LivingEntity && e != p && !(e instanceof net.minecraft.entity.decoration.ArmorStandEntity) ? 1 : 0;
            }
            int l = living;
            check("nobody lives here", () -> l == 0);
            // round, before any of it has been looked at long enough
            look(0.0F, 5.0F);
        });
        after(4, () -> look(0.0F, 5.0F));
        after(90, () -> {
            Nobody n = nobody();
            int[] south = bare(1, 0, 9, 5, 2, 9);
            was[0] = n.got();
            note("round: " + n.got() + " looked at, bare of the other wall " + south[0] + " of " + south[1]);
            check("round, and there is the other wall", () -> south[0] <= 3);
            check("what was looked at long enough has stayed", () -> n.got() > 10);
        });
        after(1, () -> look(90.0F, 85.0F));
        after(70, () -> {
            Nobody n = nobody();
            int[] far = bare(7, -1, 1, 11, 3, 8);
            check("the other room, which nobody has looked into, is not there", () -> far[0] == far[1]);
            // somebody is behind one
            was[0] = n.got();
            look(180.0F, 5.0F);
            n.hush(1);
        });
        after(20, () -> check("somebody is heard behind one's back", () -> nobody().noise() == Nobody.Noise.STEPS));
        after(Nobody.LONG, () -> {
            check("whoever does not look round keeps all that is before their eyes", () -> nobody().noise() == null && nobody().held() == 1 && nobody().blinks() == 0 && nobody().got() > was[0]);
            was[0] = nobody().got();
            nobody().hush(1);
        });
        after(24, () -> look(30.0F, 0.0F));
        after(3, () -> {
            WakingDoubleEntity he = nobody().he();
            check("whoever looks round finds oneself there", () -> he != null && he.isAlive() && he.squaredDistanceTo(p) < 9.0 && p.getUuid().equals(he.who()));
        });
        after(22, () -> {
            note("blinked: of " + was[0] + " there is left " + nobody().got());
            check("and when one's eyes have opened again he is gone, and a third of the house with him", () -> nobody().he() == null && nobody().blinks() == 1 && nobody().got() < was[0] * 0.72 && nobody().got() > was[0] * 0.5);
            nobody().hush(100000);
            Nobody.KEEP = 6;
        });
        // the whole house, from both rooms
        for (int[] spot : new int[][]{{4, 6}, {3, 4}, {8, 3}, {10, 7}}) {
            after(1, () -> to(Vec3d.ofBottomCenter(m().shot.dreamt(home.o.add(spot[0], 0, spot[1])))));
            for (int i = 0; i < 24; i++) {
                int k = i;
                after(9, () -> {
                    if (!nobody().ready()) {
                        look(k % 8 * 45.0F, new float[]{10.0F, 58.0F, -48.0F}[k / 8]);
                    }
                });
            }
        }
        after(5, () -> {
            note("the house looked through: " + nobody().got() + " of " + nobody().all());
            check("the house can be looked through", () -> nobody().ready());
            check("and one is still there: the bed has not been looked at", () -> m().state == Morning.RISEN && ww().getBlockState(m().shot.dreamt(home.head)).isOf(WakingThings.BLANK_BED));
            to(Vec3d.ofBottomCenter(m().shot.dreamt(home.o.add(4, 0, 4))));
        });
        after(1, () -> DevScenes.look(Vec3d.ofCenter(m().shot.dreamt(home.head)).add(0.0, -0.1, 0.5)));
        after(30, () -> {
            check("looked at, it begins to be a bed; and now somebody is very near", () -> nobody().noise() == Nobody.Noise.LAST && ww().getBlockState(m().shot.dreamt(home.foot)).isOf(net.minecraft.block.Blocks.RED_BED)
                && ww().getBlockState(m().shot.dreamt(home.head)).isOf(WakingThings.BLANK_BED));
        });
        after(60, () -> {
            check("whoever looks at it to the end is awake", () -> !SleepManager.isAsleep(p) && p.getWorld() == ow && WakingData.stage(d()) == 5);
            check("and the house at home is as it was", DevWaking::untouched);
            Nobody.KEEP = was[1];
            Nobody.OPENS = was[3];
        });
        after(5, DevWaking::end);
    }

    // ------------------------------------------------------------------------------------------------ through other eyes

    private static OtherEyes eyes() {
        return m() == null || !(m().scene instanceof OtherEyes o) ? null : o;
    }

    /** One's own cat by the house, as after a year of living there; or nobody's. */
    static void owned(boolean own) {
        for (Entity e : home.folk) {
            if (e instanceof net.minecraft.entity.passive.CatEntity cat) {
                cat.setTamed(own);
                cat.setOwnerUuid(own ? p.getUuid() : null);
            }
        }
    }

    /** To his back, within reach of the key. */
    private static void behind() {
        WakingDoubleEntity he = eyes().he();
        Vec3d back = Vec3d.fromPolar(0.0F, he.bodyYaw + 150.0F).multiply(0.95);
        to(he.getPos().add(back.x, 0.0, back.z));
        DevScenes.look(eyes().keyAt());
    }

    /** The same wherever there is room for one behind him and nothing between one and the key; false if there is not. */
    private static boolean room() {
        WakingDoubleEntity he = eyes().he();
        for (float turn : new float[]{150.0F, 180.0F, 120.0F, -150.0F}) {
            Vec3d back = Vec3d.fromPolar(0.0F, he.bodyYaw + turn).multiply(0.95), at = he.getPos().add(back.x, 0.0, back.z);
            if (ww().isSpaceEmpty(p, p.getBoundingBox().offset(at.subtract(p.getPos()))) && Yesterday.clear(ww(), at.add(0.0, p.getStandingEyeHeight(), 0.0), eyes().keyAt(), p)) {
                to(at);
                DevScenes.look(eyes().keyAt());
                return true;
            }
        }
        return false;
    }

    static void eyes(MinecraftServer server) {
        int[] was = new int[3];
        after(5, () -> {
            DevWaking.begin();
            ready(5);
            owned(true);
            p.getInventory().clear();
            p.getInventory().insertStack(new net.minecraft.item.ItemStack(Items.DIAMOND, 7));
            DevWaking.print = home.print();
        });
        sleep();
        DevWaking.laidOut(170, () -> {
            check("the sixth morning is made ready: through other eyes", () -> m() != null && m().state == Morning.READY && m().kind == 6 && eyes() != null);
            note("what he has to do: " + eyes().stops() + " stops; one is a " + eyes().kind() + ", the way out " + eyes().door());
            check("one is one's own cat, and he has something to do about the house", () -> eyes().kind() == Beast.Kind.CAT && eyes().stops() >= 3 && eyes().door() != null);
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
        });
        after(20, () -> {
            Beast.Shape shape = Beast.of(p);
            note("as a cat: " + p.getWidth() + " by " + p.getHeight() + ", eyes at " + p.getStandingEyeHeight() + ", speed " + p.getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MOVEMENT_SPEED));
            check("so large one is, and from so low one sees", () -> shape != null && shape.kind() == Beast.Kind.CAT && p.getHeight() < 0.7F && p.getStandingEyeHeight() < 0.5F && !shape.key());
            check("with nothing in one's pockets", () -> p.getInventory().isEmpty());
            int cats = 0;
            for (Entity e : ww().iterateEntities()) {
                cats += e instanceof net.minecraft.entity.passive.CatEntity ? 1 : 0;
            }
            int n = cats;
            check("there is no second cat", () -> n == 0);
            check("a man goes about there with one's own face, one's own name, and a key", () -> eyes().he() != null && eyes().he().hasKey() && p.getUuid().equals(eyes().he().who())
                && eyes().he().getCustomName().getString().equals(p.getGameProfile().getName()));
            check("the door is locked", () -> eyes().holds(m(), home.door) && !Doings.isOpen(ww(), m().shot.dreamt(home.door)));
            // three steps before him, in plain sight
            Vec3d ahead = Vec3d.fromPolar(0.0F, eyes().he().bodyYaw);
            BlockPos by = Way.near(m().home, eyes().he().getPos().add(-m().shot.shift, 0.0, 0.0).add(ahead.multiply(-2.0)), 2);
            to(Way.stand(m().home, by).add(m().shot.shift, 0.0, 0.0));
            eyes().says(m(), p);
            check("he hears one call", () -> eyes().does() == OtherEyes.Does.HEARS);
        });
        boolean[] came = new boolean[2];
        for (int i = 0; i < 12; i++) {
            after(10, () -> {
                came[0] |= eyes().does() == OtherEyes.Does.STROKES;
                if (eyes().does() == OtherEyes.Does.STROKES && !came[1]) {
                    came[1] = true;
                    // before his eyes nobody takes anything from him
                    DevScenes.look(eyes().keyAt());
                    was[0] = eyes().key() ? 1 : 0;
                }
            });
        }
        after(5, () -> check("and comes, and bends down to whoever has called", () -> came[0]));
        for (int i = 0; i < 9; i++) {
            after(20, () -> {
                if (was[1] == 0 && (eyes().does() == OtherEyes.Does.GOES || eyes().does() == OtherEyes.Does.WORKS)) {
                    Vec3d ahead = Vec3d.fromPolar(0.0F, eyes().he().getHeadYaw()).multiply(1.0);
                    if (eyes().does() == OtherEyes.Does.GOES) {
                        was[1] = 1;
                        to(eyes().he().getPos().add(ahead.x, 0.0, ahead.z));
                        DevScenes.look(eyes().keyAt());
                        eyes().paws(m(), p);
                    }
                }
            });
        }
        after(1, () -> {
            check("before his eyes it cannot be taken", () -> was[1] == 1 && eyes().key() && eyes().he().hasKey());
        });
        after(60, () -> {
            behind();
            eyes().paws(m(), p);
            check("from behind it can", () -> !eyes().key() && !eyes().he().hasKey() && Beast.of(p).key());
            check("and the door is still locked", () -> eyes().holds(m(), home.door) && !eyes().out());
        });
        after(OtherEyes.FEELS + 20, () -> check("a moment later he feels for it", () -> eyes().does() == OtherEyes.Does.FEELS));
        after(45, () -> check("and comes for it", () -> eyes().does() == OtherEyes.Does.HUNTS || eyes().does() == OtherEyes.Does.TAKES || eyes().taken() == 1));
        for (int i = 0; i < 10; i++) {
            after(12, () -> {
            });
        }
        after(1, () -> {
            note("caught " + eyes().taken() + " times, he does " + eyes().does() + ", one is at " + p.getPos() + ", the bed at " + m().shot.dreamt(home.head));
            check("whoever does not run is picked up and set down on the bed, and he has the key again", () -> eyes().taken() == 1 && eyes().key() && Beast.of(p) != null && !Beast.of(p).key()
                && p.getPos().squaredDistanceTo(Vec3d.ofCenter(m().shot.dreamt(home.head))) < 2.5);
        });
        // wherever in the house one sits with it, he comes, and has it
        List<BlockPos> spots = new ArrayList<>();
        List<String> safe = new ArrayList<>();
        for (int i = 0; i < 14; i++) {
            int k = i;
            after(20, () -> {
                if (spots.isEmpty()) {
                    List<BlockPos> all = new ArrayList<>(Way.reach(m().home, eyes().here(), q -> m().home.room(q) || Way.leaf(m().home.at(q)), true, 40).keySet());
                    all.removeIf(q -> !Way.floor(m().home, q));
                    note("spots of the floor in the house: " + all.size());
                    for (int n = 0; n < 14; n++) {
                        spots.add(all.get((all.size() - 1) * n / 13));
                    }
                }
                was[2] = eyes().taken();
                to(Way.stand(m().home, spots.get(k)).add(m().shot.shift, 0.0, 0.0));
                eyes().hunted(m(), p);
            });
            after(100, () -> {
                if (eyes().taken() != was[2] + 1) {
                    safe.add(spots.get(k).subtract(home.o).toShortString() + ": he is by " + eyes().here().subtract(home.o).toShortString() + " and " + eyes().hunt() + ", one is at " + p.getPos());
                }
            });
        }
        after(1, () -> {
            note("where he never got one: " + safe);
            check("wherever in the house one sits down with it, he comes and has it", () -> safe.isEmpty());
        });
        after(20, () -> {
            was[2] = eyes().taken();
            to(Vec3d.ofBottomCenter(m().shot.dreamt(home.o.add(8, 5, 4))));
            eyes().hunted(m(), p);
        });
        after(70, () -> check("under the roof he does not come, and stands and waits with his hand held out", () -> eyes().does() == OtherEyes.Does.HUNTS && eyes().he().holdsOut() && eyes().taken() == was[2]));
        after(1, () -> to(Way.stand(m().home, spots.get(0)).add(m().shot.shift, 0.0, 0.0)));
        after(100, () -> check("and has it when one comes down", () -> eyes().taken() == was[2] + 1 && !eyes().he().holdsOut()));
        // he goes about his business, and now he has a wall at his back and now he has not: one waits for that
        after(34, () -> was[1] = 0);
        for (int i = 0; i < 12; i++) {
            after(6, () -> {
                if (was[1] == 0 && eyes().key() && room()) {
                    eyes().paws(m(), p);
                    if (!eyes().key()) {
                        was[1] = 1;
                        to(Vec3d.ofBottomCenter(m().shot.dreamt(home.door.north())));
                    }
                }
            });
        }
        after(1, () -> check("it can be taken again", () -> was[1] == 1));
        after(OtherEyes.LOCK + 4, () -> {
            check("the door opens to whoever has the key", () -> eyes().out() && Doings.isOpen(ww(), m().shot.dreamt(home.door)));
            List<net.minecraft.entity.ai.pathing.MobNavigation> go = m().folk.values().stream().map(ww()::getEntity).filter(e -> e instanceof net.minecraft.entity.mob.MobEntity mob && mob.getNavigation() instanceof net.minecraft.entity.ai.pathing.MobNavigation)
                .map(e -> (net.minecraft.entity.ai.pathing.MobNavigation)((net.minecraft.entity.mob.MobEntity)e).getNavigation()).toList();
            check("and nobody who lives there goes by it, to shut it after them: " + go.size(), () -> !go.isEmpty() && go.stream().noneMatch(net.minecraft.entity.ai.pathing.MobNavigation::canEnterOpenDoors));
            // shut again, and he out of the way
            eyes().he().discard();
            Doings.leaf(ww(), m().shot.dreamt(home.door), false);
            to(Vec3d.ofBottomCenter(m().shot.dreamt(home.door.north())));
        });
        after(OtherEyes.LOCK + 4, () -> check("and if it has been shut it opens again", () -> eyes().out() && Doings.isOpen(ww(), m().shot.dreamt(home.door))));
        after(1, () -> to(Vec3d.ofBottomCenter(m().shot.dreamt(home.door.south()))));
        after(30, () -> {
            check("and outside one is awake, and oneself", () -> !SleepManager.isAsleep(p) && p.getWorld() == ow && WakingData.stage(d()) == 6 && Beast.of(p) == null && p.getHeight() > 1.7F);
            check("with what one has in one's pockets", () -> p.getInventory().count(Items.DIAMOND) == 7);
            check("and the house at home is as it was", DevWaking::untouched);
        });
        // whoever has no beast at home is the mouse; and one's own dog will do as well
        after(5, () -> {
            owned(false);
            HomeShot shot = new HomeShot(p.getUuid(), ow, WakingWorld.world(server), home.head, 4, 0, q -> true);
            while (!shot.look(ow, 100, 0L)) {
                note("looks again");
            }
            Morning probe = Morning.probe(p, shot, 5L);
            OtherEyes o = new OtherEyes();
            o.bake(probe);
            check("where there is no beast of one's own one is the mouse", () -> o.kind() == Beast.Kind.MOUSE && o.stops() >= 3);
        });
        after(5, DevWaking::end);
    }

    // ------------------------------------------------------------------------------------------------ the kitchen table

    private static Table table() {
        return m() == null || !(m().scene instanceof Table t) ? null : t;
    }

    private static void armed() {
        p.getInventory().clear();
        p.getInventory().setStack(0, new net.minecraft.item.ItemStack(Items.IRON_SWORD));
        p.getInventory().setStack(1, new net.minecraft.item.ItemStack(Items.DIAMOND, 7));
        p.equipStack(net.minecraft.entity.EquipmentSlot.HEAD, new net.minecraft.item.ItemStack(Items.IRON_HELMET));
        p.equipStack(net.minecraft.entity.EquipmentSlot.CHEST, new net.minecraft.item.ItemStack(Items.IRON_CHESTPLATE));
        p.equipStack(net.minecraft.entity.EquipmentSlot.LEGS, new net.minecraft.item.ItemStack(Items.IRON_LEGGINGS));
        p.equipStack(net.minecraft.entity.EquipmentSlot.FEET, new net.minecraft.item.ItemStack(Items.IRON_BOOTS));
        p.equipStack(net.minecraft.entity.EquipmentSlot.OFFHAND, new net.minecraft.item.ItemStack(Items.SHIELD));
    }

    /** To the table, and through what he says before he asks. */
    private static void seated(int[] was) {
        after(5, () -> {
            DevWaking.begin();
            ready(6);
            WakingData.of(d()).remove("passed");
            owned(true);
            armed();
            DevWaking.print = home.print();
        });
        sleep();
        DevWaking.laidOut(170, () -> SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null));
        after(20, () -> {
            Table t = table();
            check("the seventh morning: a table, two chairs, and nothing wrong in the house", () -> t != null && m().state == Morning.RISEN && m().kind == 7 && m().odd.isEmpty()
                && ww().getBlockState(m().shot.dreamt(t.table())).isOf(WakingThings.TABLE) && ww().getBlockState(m().shot.dreamt(t.own())).isOf(WakingThings.CHAIR) && ww().getBlockState(m().shot.dreamt(t.his())).isOf(WakingThings.CHAIR));
            note("the table at " + t.table() + " of " + ww().getBlockState(m().shot.dreamt(t.table())) + ", he sits at " + t.his() + ", there are " + t.asked() + " questions");
            check("he sits there, in what one wears, and has nine things to ask", () -> t.he().hasVehicle() && t.he().getEquippedStack(net.minecraft.entity.EquipmentSlot.CHEST).isOf(Items.IRON_CHESTPLATE) && t.asked() == Table.NINE);
            check("one has one's own things on one", () -> p.getInventory().count(Items.DIAMOND) == 7 && p.getMainHandStack() != null && p.getEquippedStack(net.minecraft.entity.EquipmentSlot.HEAD).isOf(Items.IRON_HELMET));
            was[0] = Math.round(p.getMaxHealth());
            DevWaking.use(ww(), m().shot.dreamt(t.own()));
        });
        after(3, () -> check("one sits down, and he speaks", () -> p.hasVehicle() && table().phase() == Table.Phase.SPEAKS));
        for (int i = 0; i < 3; i++) {
            after(5, () -> table().answered(m(), p, 0));
        }
        after(2, () -> check("three times, and then he asks", () -> table().phase() == Table.Phase.ASKS && table().at() == 0 && table().truth() >= 0));
    }

    static void table(MinecraftServer server) {
        int[] was = new int[4];
        after(5, () -> {
            DevWaking.begin();
            HomeShot shot = new HomeShot(p.getUuid(), ow, WakingWorld.world(server), home.head, 4, 0, q -> true);
            while (!shot.look(ow, 100, 0L)) {
                note("looks again");
            }
            Morning probe = Morning.probe(p, shot, 5L);
            java.util.List<Questions.Question> all = Questions.every(p, probe.home, new java.util.Random(4L));
            all.forEach(q -> note("asked: " + q.id() + (q.dull() ? " (dull): " : ": ") + q.asks().getString() + " " + q.answers().stream().map(net.minecraft.text.Text::getString).toList()));
            check("there is enough to be asked about even the shortest life", () -> all.size() >= Table.NINE && all.stream().allMatch(q -> q.answers().size() == Questions.ANSWERS && q.answers().stream().map(net.minecraft.text.Text::getString).distinct().count() == 4));
            check("the bed is asked about, and it is red", () -> all.stream().anyMatch(q -> q.id().equals("bed") && q.answers().get(0).getString().equals("Red")));
            check("two figures of a number are kept", () -> Questions.round(1234) == 1200 && Questions.round(57) == 57 && Questions.round(986) == 990);
        });
        // six of the nine as they are, and three as they are not
        seated(was);
        for (int i = 0; i < Table.NINE; i++) {
            int k = i;
            after(2, () -> {
                Table t = table();
                was[1] = t.truth();
                t.answered(m(), p, k % 3 == 2 ? (t.truth() + 1) % 4 : t.truth());
            });
            after(62, () -> {
            });
        }
        after(2, () -> {
            Table t = table();
            note("six of nine: he has lost helmet " + t.he().lost(0) + " chest " + t.he().lost(1) + " legs " + t.he().lost(2) + " boots " + t.he().lost(3) + " weapon " + t.he().lost(4) + " shield " + t.he().lost(5) + " voice " + t.he().lost(6)
                + "; he took " + java.util.Arrays.toString(t.taken) + ", one's life " + p.getMaxHealth() + ", pace " + p.getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MOVEMENT_SPEED));
            check("for each that is so he has given something back", () -> t.right() == 6 && t.he().lost(0) && t.he().lost(5) && !t.he().lost(6) && t.he().getEquippedStack(net.minecraft.entity.EquipmentSlot.CHEST).isEmpty() && t.duel().weapon().isEmpty() && t.duel().shield().isEmpty());
            check("for each that is not he has taken something", () -> t.taken[0] == 1 && t.taken[1] == 1 && t.taken[2] == 1 && p.getMaxHealth() == was[0] - 2.0F);
            check("and then it comes to blows", () -> t.phase() == Table.Phase.FIGHTS);
        });
        after(60, () -> {
            Table t = table();
            check("on bare canvas, with nothing about them", () -> !p.hasVehicle() && ww().getBlockState(BlockPos.ofFloored(p.getPos()).down()).isOf(WakingThings.BLANK) && t.told(m()).getBoolean("white") && t.he().distanceTo(p) < 14.0F);
            t.he().damage(p.getDamageSources().playerAttack(p), 6.0F);
            check("he waits till one has seen where one is", () -> t.he().getHealth() == t.he().getMaxHealth());
            note("he has " + t.he().getMaxHealth() + " of life, and one strikes for 6");
            check("he falls to ten blows of one's own sword, and to a little more for the heart he took", () -> Math.abs(t.he().getMaxHealth() - (Duel.HOLDS + Duel.HEART) * 6.0F) < 0.5F);
            // through whatever one wears, and however hard the world is set, a blow of his takes the same
            net.minecraft.entity.damage.DamageSource his = ww().getDamageSources().mobAttack(t.he());
            net.minecraft.item.ItemStack[] best = {new net.minecraft.item.ItemStack(Items.NETHERITE_BOOTS), new net.minecraft.item.ItemStack(Items.NETHERITE_LEGGINGS), new net.minecraft.item.ItemStack(Items.NETHERITE_CHESTPLATE), new net.minecraft.item.ItemStack(Items.NETHERITE_HELMET)};
            for (net.minecraft.item.ItemStack one : best) {
                one.addEnchantment(net.minecraft.enchantment.Enchantments.PROTECTION, 4);
            }
            check("a blow of his takes as much through the best armour there is as through none", () -> {
                boolean same = true;
                for (Iterable<net.minecraft.item.ItemStack> worn : java.util.List.<Iterable<net.minecraft.item.ItemStack>>of(java.util.List.of(), p.getArmorItems(), java.util.List.of(best))) {
                    for (net.minecraft.world.Difficulty hard : new net.minecraft.world.Difficulty[]{net.minecraft.world.Difficulty.EASY, net.minecraft.world.Difficulty.NORMAL, net.minecraft.world.Difficulty.HARD}) {
                        float blow = Duel.blow(b -> Duel.through(worn, his, b), Duel.TAKES, hard), comes = hard == net.minecraft.world.Difficulty.HARD ? blow * 1.5F : hard == net.minecraft.world.Difficulty.EASY ? Math.min(blow / 2.0F + 1.0F, blow) : blow;
                        float takes = Duel.through(worn, his, comes), want = Duel.TAKES * (hard == net.minecraft.world.Difficulty.HARD ? 1.25F : hard == net.minecraft.world.Difficulty.EASY ? 0.8F : 1.0F);
                        same &= Math.abs(takes - want) < 0.03F;
                    }
                }
                return same;
            });
            p.hurtTime = 0;
            p.timeUntilRegen = 0;
            float had = p.getHealth();
            Duel.hurts(p, his, Duel.TAKES);
            float took = had - p.getHealth();
            note("a blow of his takes " + took + " of one, in " + ww().getDifficulty());
            check("and the game reckons as he does", () -> Math.abs(took - Duel.TAKES * (ww().getDifficulty() == net.minecraft.world.Difficulty.HARD ? 1.25F : ww().getDifficulty() == net.minecraft.world.Difficulty.EASY ? 0.8F : 1.0F)) < 0.05F);
            p.setHealth(p.getMaxHealth());
        });
        after(60, () -> was[2] = table().duel().blows());
        for (int i = 0; i < 9; i++) {
            after(24, () -> {
                Table t = table();
                if (t.phase() == Table.Phase.FIGHTS) {
                    float before = p.getHealth();
                    p.hurtTime = 0;
                    p.timeUntilRegen = 0;
                    boolean struck = t.he().damage(p.getDamageSources().playerAttack(p), t.he().getMaxHealth() / 8.0F);
                    if (struck && p.getHealth() < before) {
                        was[3]++;
                    }
                    p.setHealth(p.getMaxHealth());
                }
            });
        }
        after(1, () -> {
            Table t = table();
            note("the duel: " + t.duel().blows() + " blows, " + t.duel().cries() + " cries, two of him " + t.duel().twice() + ", fell back " + was[3] + " times; he has " + t.he().getHealth() + " of " + t.he().getMaxHealth() + ", " + t.phase());
            check("he strikes, and cries out, and there have been two of him", () -> t.duel().blows() > 0 && t.duel().twice());
            check("while he has one's name a part of every blow falls on oneself", () -> was[3] > 0);
            check("struck down he does not die, but gives in", () -> t.phase() == Table.Phase.YIELDS || t.phase() == Table.Phase.HAND);
        });
        after(80, () -> {
            check("and holds out his hand", () -> table().phase() == Table.Phase.HAND && table().he().holdsOut());
            table().touched(m(), p, table().he());
            check("one takes it, and he asks one thing more", () -> table().phase() == Table.Phase.LAST);
            table().answered(m(), p, 0);
        });
        after(70, () -> {
            check("it is agreed, and one is awake", () -> !SleepManager.isAsleep(p) && p.getWorld() == ow && WakingData.stage(d()) == 7 && WakingData.passed(d()));
            check("with all of one's hearts and as quick as ever", () -> p.getMaxHealth() == was[0] && Math.abs(p.getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MOVEMENT_SPEED) - 0.1) < 0.001);
            check("and one's things are one's own", () -> p.getInventory().count(Items.DIAMOND) == 7 && p.getInventory().count(Items.IRON_SWORD) == 1);
            check("and the house at home is as it was", DevWaking::untouched);
        });
        // and all nine as they are: then there is nobody to fight. This time there is a rug in the house from wall to wall
        after(1, () -> rug(true));
        seated(was);
        after(2, () -> {
            Table t = table();
            int shown = ww().getEntitiesByType(net.minecraft.entity.EntityType.BLOCK_DISPLAY, new net.minecraft.util.math.Box(m().shot.dreamt(t.table())).expand(2.0), e -> true).size();
            check("in a house with a rug from wall to wall the table stands in the house, and the rug lies there under it", () -> m().home.room(t.table()) && t.table().getY() == home.head.getY() && t.rugs().size() == 3 && shown == 3);
            p.stopRiding();
        });
        after(2, () -> {
            Vec3d chair = Vec3d.ofBottomCenter(m().shot.dreamt(table().own())), to = p.getPos().subtract(chair);
            note("whoever gets up stands " + to + " from the chair");
            check("whoever gets up stands beside the chair, and not on it", () -> !p.hasVehicle() && to.horizontalLength() > 0.8 && to.horizontalLength() < 2.6 && Math.abs(to.y) < 0.2);
            DevWaking.use(ww(), m().shot.dreamt(table().own()));
        });
        after(3, () -> check("and sits down again", () -> p.hasVehicle() && table().phase() == Table.Phase.ASKS));
        for (int i = 0; i < Table.NINE; i++) {
            after(2, () -> table().answered(m(), p, table().truth()));
            after(62, () -> {
            });
        }
        after(2, () -> {
            Table t = table();
            check("whoever knows all of it has nobody to fight: he holds out his hand, and has no face", () -> t.right() == 9 && t.phase() == Table.Phase.HAND && t.he().lost(8) && !t.he().isCustomNameVisible() && t.he().holdsOut());
            t.touched(m(), p, t.he());
            t.answered(m(), p, 0);
        });
        after(70, () -> {
            check("and one is awake", () -> !SleepManager.isAsleep(p) && p.getWorld() == ow && WakingData.passed(d()));
            check("and the house with the rug is as it was", DevWaking::untouched);
        });
        after(5, () -> {
            rug(false);
            owned(false);
            DevWaking.end();
        });
    }

    private static final java.util.List<BlockPos> RUG = new java.util.ArrayList<>();

    /** A rug from wall to wall, wherever the floor of the house is bare; or none again. */
    private static void rug(boolean lies) {
        for (BlockPos q : BlockPos.iterate(home.o.add(1, 0, 1), home.o.add(11, 0, 8))) {
            if (lies && ow.getBlockState(q).isAir() && ow.getBlockState(q.down()).isOpaqueFullCube(ow, q.down())) {
                RUG.add(q.toImmutable());
            }
        }
        RUG.forEach(q -> ow.setBlockState(q, (lies ? net.minecraft.block.Blocks.WHITE_CARPET : net.minecraft.block.Blocks.AIR).getDefaultState(), net.minecraft.block.Block.NOTIFY_LISTENERS | net.minecraft.block.Block.FORCE_STATE));
        if (!lies) {
            RUG.clear();
        }
    }

    /** A fish that swims before a window, through every window there is: whether it is there, and if not, what became of it. Asked for with -Ddreamrift.waking.fish=true. */
    static void fish(MinecraftServer server) {
        net.minecraft.entity.Entity[] it = new net.minecraft.entity.Entity[1];
        after(5, () -> {
            DevWaking.begin();
            ready(0);
        });
        for (int k = 1; k <= 16; k++) {
            int n = k;
            after(5, () -> {
                Morning.forcedSeed = n;
                Morning.forcedOdd = java.util.List.of("fish_air", "steps_extra");
            });
            sleep();
            DevWaking.laidOut(125, () -> SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null));
            after(1, () -> {
                it[0] = null;
                for (Entity e : ww().iterateEntities()) {
                    it[0] = e instanceof net.minecraft.entity.passive.FishEntity ? e : it[0];
                }
                Odd odd = m().odd.get(0);
                note("fish " + n + ": the window by " + BlockPos.fromLong(odd.told.getLong("by")).subtract(home.o) + ", shift " + m().shot.shift + ", " + (it[0] == null ? "NOT AMONG THOSE WHO ARE THERE" : "is at " + it[0].getPos().subtract(Vec3d.of(home.o))));
            });
            for (int t = 0; t < 40; t++) {
                int at = t;
                after(1, () -> {
                    if (it[0] != null && it[0].isRemoved()) {
                        note("fish " + n + ": gone after " + at + ": " + it[0].getRemovalReason() + " at " + it[0].getPos().subtract(Vec3d.of(home.o)) + ", told " + m().told);
                        it[0] = null;
                    }
                });
            }
            after(1, () -> {
                Odd odd = m().odd.get(0);
                note("fish " + n + ": told " + m().told + ", found " + ww().getEntity(odd.whom.get(0)));
                m().leave(p);
            });
        }
        after(5, () -> {
            Morning.forcedSeed = 0L;
            Morning.forcedOdd = java.util.List.of();
        });
        after(5, DevWaking::end);
    }
}
