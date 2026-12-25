package com.windykindy49.dreamrift.waking;

import static com.windykindy49.dreamrift.DevWakingDoor.after;
import static com.windykindy49.dreamrift.DevWakingDoor.check;
import static com.windykindy49.dreamrift.DevWakingDoor.note;
import static com.windykindy49.dreamrift.waking.DevWaking.d;
import static com.windykindy49.dreamrift.waking.DevWaking.home;
import static com.windykindy49.dreamrift.waking.DevWaking.ow;
import static com.windykindy49.dreamrift.waking.DevWaking.p;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.Nightmares;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.item.DreamVialItem;
import com.windykindy49.dreamrift.plane.Nest;
import com.windykindy49.dreamrift.plane.NestRun;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.plane.PlaneField;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtElement;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** The checks of what the double does about one, for ill and for good; of the mask; and of the switch that turns all of it off. */
final class DevHindrance {
    private static ServerWorld plane;
    private static boolean quiet;

    private DevHindrance() {
    }

    private static void onPlane() {
        Dreamer d = d();
        d.rank = Math.max(d.rank, Dreamer.RANK_WALKER);
        d.badDream = false;
        d.nightmare = "";
        Nightmares.quiet = true;
        p.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
        SleepManager.fallAsleep(p, false);
    }

    /** As if nothing of him had been met with yet. */
    private static void forget(String page) {
        d().known.remove("entry." + page);
        d().known.remove("read." + page);
        WakingData.of(d()).remove("marks");
    }

    private static int vial() {
        int n = 0;
        for (int i = 0; i < p.getInventory().size(); i++) {
            ItemStack s = p.getInventory().getStack(i);
            n += s.isOf(ModItems.DREAM_VIAL) ? DreamVialItem.dreams(s) : 0;
        }
        return n;
    }

    // ------------------------------------------------------------------------------------------------ the tenth, and the one behind

    static void tenth(MinecraftServer server) {
        after(5, () -> {
            DevWaking.begin();
            quiet = Nightmares.quiet;
            DevScenes.ready(0);
            WakingData.coin(d(), WakingData.TAKEN, null, null);
            WakingData.of(d()).remove("titheRest");
            plane = Plane.world(server);
            p.getInventory().clear();
            ItemStack vial = new ItemStack(ModItems.DREAM_VIAL);
            DreamVialItem.setDreams(vial, 10);
            p.getInventory().insertStack(vial);
            forget("waking_double");
            p.teleport(ow, home.outside.getX() + 0.5, home.outside.getY(), home.outside.getZ() + 0.5, 0.0F, 0.0F);
            onPlane();
        });
        after(30, () -> {
            Plane.enter(p, d());
            check("on the plane", () -> Plane.is(p.getWorld()));
        });
        after(20, () -> {
            // thirty-four dreams, picked up one by one, and put away; and one lets nothing else fall
            for (int i = 0; i < 34; i++) {
                com.windykindy49.dreamrift.entity.DreamMoteEntity mote = com.windykindy49.dreamrift.registry.ModEntities.DREAM_MOTE.create(plane);
                mote.setPosition(p.getPos());
                mote.onPlayerCollision(p);
            }
            for (int i = 0; i < p.getInventory().size(); i++) {
                if (p.getInventory().getStack(i).isOf(ModItems.DREAM_VIAL)) {
                    p.getInventory().selectedSlot = i;
                    p.getMainHandStack().use(plane, p, Hand.MAIN_HAND);
                }
            }
            check("what was gathered is in the vial", () -> vial() == 44);
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
            check("in the morning a tenth of what was gathered on the plane is not there, and what one had before is", () -> vial() == 41 && WakingData.peek(d()).getInt("tithe") == 3 && WakingData.peek(d()).getInt("titheRest") == 40);
            check("and the book has a page of who has them: it opens with the first that is missing, though no coin was ever laid", () -> Sonnik.knows(d(), "waking_double") && WakingData.stage(d()) == 0);
            WakingData.of(d()).putBoolean("passed", true);
            WakingData.of(d()).putInt("gathered", 30);
            for (int i = 0; i < p.getInventory().size(); i++) {
                if (p.getInventory().getStack(i).isOf(ModItems.DREAM_VIAL)) {
                    p.getInventory().getStack(i).getOrCreateNbt().putInt("Fresh", 30);
                }
            }
            Hindrance.tithe(p, d(), false);
            check("once it has been settled between them nothing is missing", () -> vial() == 41);
            WakingData.of(d()).remove("passed");
            p.getInventory().clear();
        });
        // ---- the upper reaches
        int[] was = {Hindrance.BEHIND, Hindrance.LOST};
        BlockPos from = new BlockPos(3500, PlaneField.LEVEL + 30, 400);
        after(5, () -> {
            Hindrance.BEHIND = 160;
            Hindrance.LOST = 40;
            forget("waking_double");
            onPlane();
        });
        after(30, () -> {
            Plane.enter(p, d());
            p.teleport(plane, from.getX() + 0.5, from.getY(), from.getZ() + 0.5, 0.0F, 0.0F);
            plane.getChunkManager().updatePosition(p);
            DevWaking.awake(plane, from.add(-8, 0, -8), from.add(8, 0, 96));
        });
        after(40, () -> {
            for (BlockPos q : BlockPos.iterate(from.add(-4, -1, -4), from.add(4, -1, 90))) {
                plane.setBlockState(q, ModBlocks.DREAMSTONE.getDefaultState(), Block.NOTIFY_LISTENERS);
            }
            check("these are the upper reaches", () -> PlaneField.zone(p.getX(), p.getZ()) == 2);
            p.setNoGravity(true);
        });
        WakingDoubleEntity[] seen = new WakingDoubleEntity[1];
        Vec3d[] at = new Vec3d[1];
        for (int i = 0; i < 330; i++) {
            int k = i;
            after(1, () -> {
                Vec3d to = Vec3d.ofBottomCenter(from).add(0.0, 0.0, Math.min(330, k) * 0.24);
                p.setPosition(to);
                p.setYaw(0.0F);
                p.setHeadYaw(0.0F);
                p.setOnGround(true);
                // (what a client's word of having moved would do: the world goes on where one is)
                plane.getChunkManager().updatePosition(p);
                if (k == 60) {
                    ItemStack stone = new ItemStack(ModBlocks.DREAMSTONE, 5);
                    ItemEntity e = p.dropItem(stone, false, true);
                    e.setPosition(to.add(0.6, 0.1, 0.0));
                    e.setVelocity(Vec3d.ZERO);
                    e.setPickupDelayInfinite();
                    ItemEntity other = p.dropItem(new ItemStack(ModItems.DREAM_FRAGMENT), false, true);
                    other.setPosition(to.add(-0.6, 0.1, 0.0));
                    other.setVelocity(Vec3d.ZERO);
                    other.setPickupDelayInfinite();
                }
                if (k % 110 == 0) {
                    note("trail at " + k + ": " + Hindrance.trail(p));
                }
                if (Hindrance.behind(p) != null && seen[0] == null) {
                    seen[0] = Hindrance.behind(p);
                    at[0] = seen[0].getPos();
                    note("behind one at " + k + ": " + at[0] + ", " + at[0].distanceTo(p.getPos()) + " blocks back");
                }
            });
        }
        after(1, () -> {
            if (seen[0] == null) {
                check("somebody goes the way one went", () -> false);
                return;
            }
            check("somebody goes the way one went, some way behind", () -> seen[0] != null && Math.abs(at[0].x - from.getX() - 0.5) < 0.1 && at[0].distanceTo(p.getPos()) > Hindrance.NEAR);
            check("with one's own face", () -> p.getUuid().equals(seen[0].who()));
            check("and picks up what one has let fall", () -> WakingData.peek(d()).getList("kept", NbtElement.COMPOUND_TYPE).size() == 2 && plane.getEntitiesByClass(ItemEntity.class, new Box(from).expand(60.0), e -> true).isEmpty());
            check("he is still there while one does not look", () -> Hindrance.behind(p) != null);
            Vec3d he = Hindrance.behind(p) == null ? Vec3d.ZERO : Hindrance.behind(p).getEyePos();
            DevScenes.look(he);
        });
        after(60, () -> check("whoever looks at him closely sees nobody", () -> Hindrance.behind(p) == null));
        after(5, () -> {
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
            check("whoever has lost something to him so finds the page too", () -> Sonnik.knows(d(), "waking_double"));
            check("he keeps it for as long as nothing is settled", () -> WakingData.peek(d()).getList("kept", NbtElement.COMPOUND_TYPE).size() == 2);
            WakingData.of(d()).putBoolean("passed", true);
            onPlane();
        });
        after(30, () -> {
            p.setNoGravity(false);
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
            check("when it is, what can lie by day lies there in the morning", () -> !WakingData.peek(d()).contains("kept") && (ow.getEntitiesByClass(ItemEntity.class, p.getBoundingBox().expand(6.0), e -> e.getStack().isOf(ModItems.DREAM_FRAGMENT)).size() == 1 || p.getInventory().count(ModItems.DREAM_FRAGMENT) == 1));
            ow.getEntitiesByClass(ItemEntity.class, p.getBoundingBox().expand(6.0), e -> true).forEach(net.minecraft.entity.Entity::discard);
            onPlane();
        });
        after(30, () -> {
            check("and what is of dreams is in one's hands in the next dream", () -> p.getInventory().count(ModBlocks.DREAMSTONE.asItem()) >= 5);
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
            WakingData.of(d()).remove("passed");
            Hindrance.BEHIND = was[0];
            Hindrance.LOST = was[1];
            Nightmares.quiet = quiet;
        });
        after(5, DevWaking::end);
    }

    // ------------------------------------------------------------------------------------------------ beside the Eater

    private static double rim;

    static void eater(MinecraftServer server) {
        NestRun[] run = new NestRun[1];
        float[] life = new float[2];
        WakingDoubleEntity[] he = new WakingDoubleEntity[1];
        after(5, () -> {
            DevWaking.begin();
            quiet = Nightmares.quiet;
            DevScenes.ready(0);
            WakingData.coin(d(), WakingData.TAKEN, null, null);
            plane = Plane.world(server);
            NestRun.reset();
            NestRun.still = true;
            p.teleport(ow, home.outside.getX() + 0.5, home.outside.getY(), home.outside.getZ() + 0.5, 0.0F, 0.0F);
            onPlane();
        });
        for (int round = 0; round < 2; round++) {
            boolean friend = round == 1;
            after(30, () -> {
                if (!Plane.is(p.getWorld())) {
                    Plane.enter(p, d());
                }
                if (friend) {
                    WakingData.of(d()).putBoolean("passed", true);
                } else {
                    WakingData.of(d()).remove("passed");
                }
                NestRun.enter(p, Nest.spot(0));
                run[0] = NestRun.of(p.getUuid());
                check((friend ? "friend: " : "foe: ") + "in the nest", () -> run[0] != null);
                BlockPos mid = BlockPos.ofFloored(run[0].middle());
                DevWaking.awake(plane, mid.add(-20, 0, -20), mid.add(20, 0, 20));
                p.getInventory().clear();
                p.getInventory().selectedSlot = 0;
                p.getInventory().setStack(0, new ItemStack(Items.IRON_SWORD));
                p.equipStack(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
                p.equipStack(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE));
                p.clearStatusEffects();
                p.setHealth(20.0F);
            });
            after(20, () -> {
                Vec3d mid = run[0].middle(), side = Vec3d.of(Nest.spot(0).out().rotateYClockwise().getVector());
                DevScenes.to(mid.add(side.multiply(7.0)));
            });
            after(12, () -> {
                run[0].wake(server);
                check((friend ? "friend: " : "foe: ") + "while the Eater is whole nobody steps out", () -> Hindrance.out(run[0]).isEmpty() && run[0].phase() == NestRun.FIGHT);
                run[0].eater().setHealth(run[0].eater().getMaxHealth() * 0.49F);
            });
            after(3, () -> {
                he[0] = Hindrance.out(run[0]).isEmpty() ? null : Hindrance.out(run[0]).get(0);
                check((friend ? "friend: " : "foe: ") + "at half its life he steps out, dressed and armed as one is", () -> he[0] != null && Hindrance.out(run[0]).size() == 1 && he[0].getMainHandStack().isOf(Items.IRON_SWORD) && he[0].getOffHandStack().isOf(Items.SHIELD)
                    && he[0].getEquippedStack(EquipmentSlot.CHEST).isOf(Items.DIAMOND_CHESTPLATE) && he[0].mind instanceof DoubleFighter f && f.friend() == friend);
                check((friend ? "friend: " : "foe: ") + "and has not learnt to raise a shield, for one has never raised one", () -> he[0].mind instanceof DoubleFighter f && !f.canShield() && Math.abs(f.blow() - 6.0F * DoubleFighter.SHARE) < 0.01F);
                life[0] = p.getHealth();
                life[1] = run[0].eater().getHealth();
                p.getInventory().clear();
            });
            // one stands still, and is struck: or stands by, and the Eater is
            for (int i = 0; i < 150; i++) {
                after(1, () -> {
                    p.setVelocity(Vec3d.ZERO);
                    run[0].eater().timeUntilRegen = 0;
                });
            }
            after(1, () -> {
                note((friend ? "friend: " : "foe: ") + "I had " + life[0] + " and have " + p.getHealth() + "; the Eater had " + life[1] + " and has " + run[0].eater().getHealth() + "; he is at " + (he[0] == null ? null : he[0].getPos().subtract(run[0].middle())) + ", alive " + (he[0] != null && !he[0].isRemoved())
                    + ", I am at " + p.getPos().subtract(run[0].middle()) + ", the Eater at " + run[0].eater().getPos().subtract(run[0].middle()) + ", prey " + run[0].prey().size() + ", difficulty " + plane.getDifficulty() + ", on ground " + (he[0] != null && he[0].isOnGround()) + ", " + (he[0] != null && he[0].mind instanceof DoubleFighter f ? f.state() : ""));
                if (friend) {
                    check("friend: he strikes the Eater and not one", () -> run[0].eater().getHealth() < life[1] && p.getHealth() >= life[0]);
                    check("friend: one cannot hurt him", () -> !he[0].damage(plane.getDamageSources().playerAttack(p), 5.0F) && he[0].getHealth() == he[0].getMaxHealth());
                } else {
                    check("foe: he strikes one who stands still, and not the Eater", () -> p.getHealth() < life[0] && run[0].eater().getHealth() == life[1]);
                }
                p.setHealth(20.0F);
                life[0] = p.getHealth();
            });
            if (!friend) {
                for (int i = 0; i < 140; i++) {
                    int k = i;
                    after(1, () -> {
                        // one goes to and fro past him, faster than half a second behind can follow
                        Vec3d mid = run[0].middle(), out = Vec3d.of(Nest.spot(0).out().getVector()), side = Vec3d.of(Nest.spot(0).out().rotateYClockwise().getVector());
                        double a = k * 0.045;
                        p.setPosition(mid.add(side.multiply(Math.cos(a) * 7.5)).add(out.multiply(Math.sin(a) * 7.5)));
                        p.setVelocity(Vec3d.ZERO);
                        if (k == 14) {
                            // (in the first half a second he still sees one where one stood, and may well be right)
                            p.setHealth(20.0F);
                            life[0] = p.getHealth();
                        }
                    });
                }
                after(1, () -> {
                    check("foe: he misses one who does not stay where one was", () -> p.getHealth() >= life[0] - 0.01F);
                    check("foe: he has not fallen through a hole of his own accord", () -> !he[0].isRemoved());
                });
                // one goes all the way round on the rim, between the teeth, and then hangs over the edge of it, out of his reach: he comes after one, but not over the edge
                for (int i = 0; i < 420; i++) {
                    int k = i;
                    after(1, () -> {
                        Vec3d mid = run[0].middle();
                        double a = Math.min(k, 320) * 0.021, r = k < 320 ? 13.0 : 16.5;
                        p.setPosition(mid.add(Math.cos(a) * r, k < 320 ? 0.0 : 1.5, Math.sin(a) * r));
                        p.setVelocity(Vec3d.ZERO);
                        p.setHealth(20.0F);
                        he[0].setHealth(he[0].getMaxHealth());
                        rim = Math.max(k == 0 ? 0.0 : rim, he[0].getPos().subtract(mid).horizontalLength());
                    });
                }
                after(1, () -> {
                    note("foe: along the rim he came as far out as " + rim + ", and is at " + he[0].getPos().subtract(run[0].middle()) + (he[0].isRemoved() ? ", gone" : ""));
                    check("foe: after one who keeps to the rim he comes to the rim, and does not go over it", () -> !he[0].isRemoved() && he[0].getY() > run[0].middle().y - 0.6 && rim > 11.0);
                    check("wherever one is he steps out where there is floor about him and nothing in his way", () -> {
                        int asked = 0, well = 0;
                        for (BlockPos b : run[0].floor()) {
                            for (boolean one : new boolean[]{false, true}) {
                                BlockPos at = Hindrance.where(run[0], b.up(), one);
                                boolean ok = run[0].floor().contains(at) && (one ? at.getSquaredDistance(b) < 16.0 : at.getSquaredDistance(b) > 36.0);
                                for (BlockPos q : BlockPos.iterate(at.add(-1, 0, -1), at.add(1, 0, 1))) {
                                    ok &= run[0].floor().contains(q) && plane.getBlockState(q.up()).isAir() && plane.getBlockState(q.up(2)).isAir();
                                }
                                asked++;
                                well += ok ? 1 : 0;
                                if (!ok && asked - well < 4) {
                                    note("asked from " + b.toShortString() + (one ? " for one" : " against one") + " he steps out at " + at.toShortString());
                                }
                            }
                        }
                        note("steps out well in " + well + " of " + asked);
                        return asked > 1000 && well >= asked * 0.97;
                    });
                    he[0].timeUntilRegen = 0;
                    he[0].damage(plane.getDamageSources().playerAttack(p), 1000.0F);
                });
                after(3, () -> check("foe: struck down he comes undone, and leaves nothing, and is not there again in this fight", () -> he[0].isRemoved() && plane.getEntitiesByClass(ItemEntity.class, new Box(BlockPos.ofFloored(run[0].middle())).expand(16.0), e -> true).isEmpty()
                    && Hindrance.out(run[0]).stream().allMatch(WakingDoubleEntity::isRemoved)));
            } else {
                after(1, () -> {
                    run[0].eater().damage(plane.getDamageSources().genericKill(), Float.MAX_VALUE);
                });
                after(70, () -> check("friend: when it is beaten he looks at one once more, and is gone", () -> he[0].isRemoved()));
            }
            after(5, () -> {
                NestRun.reset();
                p.clearStatusEffects();
                if (friend) {
                    SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
                }
            });
        }
        after(5, () -> {
            NestRun.still = false;
            NestRun.reset();
            WakingData.of(d()).remove("passed");
            Nightmares.quiet = quiet;
            d().pending = new net.minecraft.nbt.NbtList();
        });
        after(5, DevWaking::end);
    }

    // ------------------------------------------------------------------------------------------------ the mask

    static void mask(MinecraftServer server) {
        WakingDoubleEntity[] he = new WakingDoubleEntity[1];
        ZombieEntity[] foe = new ZombieEntity[1];
        after(5, () -> {
            DevWaking.begin();
            DevScenes.ready(1);
            WakingData.of(d()).remove("gifts");
            p.getInventory().clear();
            p.getEnderChestInventory().clear();
            SecondFace.won(d(), 1);
            check("a mask does not come of just any morning", () -> !WakingData.peek(d()).getBoolean("faceDue"));
            SecondFace.won(d(), 2);
            check("but of the day off", () -> WakingData.peek(d()).getBoolean("faceDue"));
            d().viaBed = false;
            d().bodyWorld = "minecraft:overworld";
            p.teleport(ow, home.outside.getX() + 0.5, home.outside.getY(), home.outside.getZ() + 6.5, 0.0F, 10.0F);
            SecondFace.onWake(p, d());
            // (there is a zombie in this, and it is night: whoever dies of it drops what is in their hands, and there is nothing left to look for in them)
            p.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.RESISTANCE, 100000, 4, false, false));
        });
        after(45, () -> {
            ow.getEntitiesByClass(ItemEntity.class, p.getBoundingBox().expand(6.0), e -> e.getStack().isOf(WakingThings.FACE)).forEach(e -> e.onPlayerCollision(p));
            check("in the morning it is there", () -> p.getInventory().count(WakingThings.FACE) == 1 && WakingData.has(d(), "gifts", "face"));
            DevWakingDoorNight.night();
            foe[0] = EntityType.ZOMBIE.create(ow);
            foe[0].refreshPositionAndAngles(p.getX() + 9.0, p.getY(), p.getZ(), 90.0F, 0.0F);
            foe[0].setPersistent();
            ow.spawnEntity(foe[0]);
            foe[0].setTarget(p);
            for (int i = 0; i < 9; i++) {
                if (p.getInventory().getStack(i).isOf(WakingThings.FACE)) {
                    p.getInventory().selectedSlot = i;
                }
            }
            p.setYaw(0.0F);
            p.getMainHandStack().setCustomName(net.minecraft.text.Text.literal("Nobody"));
            p.getMainHandStack().use(ow, p, Hand.MAIN_HAND);
            check("thrown, it is out of the hand, and the hand rests", () -> p.getInventory().count(WakingThings.FACE) == 0 && p.getItemCooldownManager().isCoolingDown(WakingThings.FACE));
        });
        after(50, () -> {
            he[0] = ow.getEntitiesByClass(WakingDoubleEntity.class, p.getBoundingBox().expand(40.0), e -> true).stream().findFirst().orElse(null);
            check("where it fell there stands one's likeness", () -> he[0] != null && p.getUuid().equals(he[0].who()) && he[0].distanceTo(p) > 4.0F);
            check("and whoever was out for one is out for it", () -> he[0] != null && foe[0].getTarget() == he[0]);
        });
        after(60, () -> {
            foe[0].timeUntilRegen = 0;
            check("it is struck and does not mind", () -> !he[0].damage(ow.getDamageSources().mobAttack(foe[0]), 6.0F) && !he[0].isRemoved() && he[0].isAlive());
        });
        after(SecondFace.LASTS, () -> {
            check("ten seconds, and it comes undone; the mask is in one's hand again", () -> he[0].isRemoved() && p.getInventory().count(WakingThings.FACE) == 1 && !WakingData.peek(d()).contains("faceOut"));
            check("and nobody hunts what is not there", () -> foe[0].getTarget() != he[0]);
            p.getItemCooldownManager().remove(WakingThings.FACE);
            p.getMainHandStack().use(ow, p, Hand.MAIN_HAND);
        });
        after(40, () -> {
            note("thrown again: out is " + SecondFace.out(p) + ", I am at " + p.getPos() + " with " + p.getInventory().count(WakingThings.FACE));
            ow.getEntitiesByClass(WakingDoubleEntity.class, p.getBoundingBox().expand(40.0), e -> true).forEach(net.minecraft.entity.Entity::discard);
        });
        after(45, () -> {
            note("and then: out is " + SecondFace.out(p) + ", I have " + p.getInventory().count(WakingThings.FACE));
            check("one that goes with a piece of the world is back in the hand", () -> p.getInventory().count(WakingThings.FACE) == 1);
            check("and neither it nor he is ever written down with that piece", () -> !WakingThings.DOUBLE.isSaveable() && !WakingThings.FACE_ENTITY.isSaveable());
            foe[0].discard();
            ow.getEntitiesByClass(net.minecraft.entity.mob.HostileEntity.class, p.getBoundingBox().expand(40.0), e -> true).forEach(net.minecraft.entity.Entity::discard);
            DevWakingDoorNight.night();
            p.getItemCooldownManager().remove(WakingThings.FACE);
            p.getMainHandStack().use(ow, p, Hand.MAIN_HAND);
            DevWaking.lieDown();
        });
        after(SecondFace.LASTS + 60, () -> {
            note("asleep with it out: " + SecondFace.out(p) + ", asleep " + SleepManager.isAsleep(p));
            check("whoever has gone to sleep meanwhile does not find it among what is dreamt", () -> SleepManager.isDreaming(p) && p.getInventory().count(WakingThings.FACE) == 0 && WakingData.peek(d()).contains("faceOut")
                && ow.getEntitiesByType(net.minecraft.util.TypeFilter.instanceOf(WakingDoubleEntity.class), e -> true).isEmpty());
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
        });
        after(25, () -> check("but in one's hand when one wakes, the very same with its own name", () -> !SleepManager.isAsleep(p) && p.getInventory().count(WakingThings.FACE) == 1 && !WakingData.peek(d()).contains("faceOut")
            && java.util.stream.IntStream.range(0, p.getInventory().size()).mapToObj(p.getInventory()::getStack).anyMatch(s -> s.isOf(WakingThings.FACE) && s.getName().getString().equals("Nobody"))));
        after(5, DevWaking::end);
    }

    // ------------------------------------------------------------------------------------------------ the switch

    static void switched(MinecraftServer server) {
        after(5, () -> {
            DevWaking.begin();
            DevScenes.ready(0);
        });
        DevWaking.sleep();
        DevWaking.laidOut(125, () -> {
            check("a false morning is made ready", () -> Morning.of(p.getUuid()) != null);
            server.getCommandManager().executeWithPrefix(server.getCommandSource(), "dreamrift waking off");
            check("switched off by the one who keeps the server: there is none any more", () -> Waking.ON == 0 && !Waking.open(d()) && Morning.of(p.getUuid()) == null);
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
            check("and one wakes for true", () -> !SleepManager.isAsleep(p) && p.getWorld() == ow);
        });
        after(25, () -> check("nor is there a coin by the bed", () -> ow.getEntitiesByType(WakingThings.COIN_ENTITY, e -> true).isEmpty()));
        after(1, () -> {
            boolean written = false;
            try {
                written = java.nio.file.Files.readString(net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("dreamrift.json")).contains("\"false_awakening\": false");
            } catch (java.io.IOException e) {
                note("the settings cannot be read: " + e);
            }
            boolean w = written;
            check("it is written in the settings", () -> w);
            server.getCommandManager().executeWithPrefix(server.getCommandSource(), "dreamrift waking on");
            check("switched on again it goes on where it was", () -> Waking.ON == 1 && Waking.open(d()) && WakingData.coin(d()) == WakingData.UNDER);
        });
        after(25, () -> check("and the coin is where it was", () -> !ow.getEntitiesByType(WakingThings.COIN_ENTITY, e -> true).isEmpty()));
        DevWaking.sleep();
        DevWaking.laidOut(125, () -> {
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
            check("in a false morning", () -> WakingWorld.is(p.getWorld()));
            Waking.turn(server, false);
            check("switched off while one is in one, one wakes from it", () -> !SleepManager.isAsleep(p) && p.getWorld() == ow && !WakingData.peek(d()).contains("stash"));
            Waking.turn(server, true);
        });
        after(5, DevWaking::end);
    }
}
