package com.windykindy49.dreamrift.waking;

import static com.windykindy49.dreamrift.DevWakingDoor.after;
import static com.windykindy49.dreamrift.DevWakingDoor.check;
import static com.windykindy49.dreamrift.DevWakingDoor.note;
import static com.windykindy49.dreamrift.waking.DevWaking.d;
import static com.windykindy49.dreamrift.waking.DevWaking.hand;
import static com.windykindy49.dreamrift.waking.DevWaking.home;
import static com.windykindy49.dreamrift.waking.DevWaking.ow;
import static com.windykindy49.dreamrift.waking.DevWaking.p;
import static com.windykindy49.dreamrift.waking.DevWaking.sleep;
import static com.windykindy49.dreamrift.waking.DevWaking.use;

import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.entity.SleeplessEntity;
import com.windykindy49.dreamrift.item.MidnightItems;
import com.windykindy49.dreamrift.registry.ModEntities;
import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.block.CropBlock;
import net.minecraft.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** The checks of what one has of it afterwards: he stands by the body (w16), and does what is asked of him (w17). */
final class DevGuard {
    private DevGuard() {
    }

    private static WakingDoubleEntity he() {
        return Guard.by(p.getUuid());
    }

    private static Guard guard() {
        return he() == null ? null : (Guard)he().mind;
    }

    /** Whoever has been through all of it, with what one wears at home. */
    private static void begin() {
        DevWaking.begin();
        if (d().count(MidnightItems.WINS) < 1) {
            d().bump(MidnightItems.WINS, 1);
        }
        WakingData.of(d()).putBoolean("passed", true);
        WakingData.of(d()).remove("guardBack");
        WakingData.of(d()).remove("note");
        WakingData.of(d()).remove("errand");
        WakingData.stage(d(), Waking.MORNINGS);
        WakingData.coin(d(), WakingData.TAKEN, null, null);
        p.getInventory().clear();
        p.getInventory().setStack(3, new ItemStack(Items.IRON_SWORD));
        p.equipStack(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
        p.equipStack(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
        p.equipStack(EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS));
        p.equipStack(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));
    }

    private static <T extends MobEntity> T bring(EntityType<T> type, double x, double z) {
        T m = type.create(ow);
        m.refreshPositionAndAngles(home.o.getX() + x, home.o.getY(), home.o.getZ() + z, 0.0F, 0.0F);
        m.setPersistent();
        ow.spawnEntity(m);
        return m;
    }

    static void guard(MinecraftServer server) {
        MobEntity[] who = new MobEntity[3];
        int[] was = new int[4];
        after(5, () -> {
            begin();
            WakingData.of(d()).putBoolean("passed", false);
        });
        sleep();
        after(200, () -> {
            check("nobody stands by whoever has not come to terms with him", () -> SleepManager.isAsleep(p) && he() == null);
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
            WakingData.of(d()).putBoolean("passed", true);
        });
        sleep();
        after(200, () -> {
            WakingDoubleEntity he = he();
            note("the guard: " + (he == null ? null : he.getPos().subtract(Vec3d.of(home.o)) + " " + guard().state() + ", life " + he.getHealth() + " armour " + he.getArmor()));
            check("whoever has is not alone: he stands by the body, in the waking world", () -> he != null && he.getWorld() == ow && he.squaredDistanceTo(SleepManager.body(p.getUuid())) < 25.0 && he.isOnGround());
            check("in what one wears there, with what one would fight with", () -> he.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.IRON_CHESTPLATE) && he.getMainHandStack().isOf(Items.IRON_SWORD) && he.getArmor() == 15);
            check("and where one sees him from the pillow", () -> {
                Vec3d eye = Vec3d.ofBottomCenter(home.head).add(0.0, 0.9, 0.0), to = he.getEyePos().subtract(eye);
                return to.multiply(1.0, 0.0, 1.0).normalize().z > 0.3 && Guard.clear(ow, eye, he.getEyePos(), he);
            });
            check("with a name that is not quite one's own", () -> !he.getName().getString().equals(p.getGameProfile().getName()) && he.getName().getString().length() == p.getGameProfile().getName().length());
            // what means nobody harm is let be, and so is what bursts when it is touched
            who[0] = bring(EntityType.CREEPER, 4.5, 7.5);
            who[1] = bring(EntityType.ZOMBIE, 3.5, 7.5);
            who[1].setCustomName(net.minecraft.text.Text.literal("Bob"));
        });
        after(80, () -> {
            check("he does not touch what bursts, nor one who has a name", () -> guard().foe() == null && who[0].isAlive() && who[0].getHealth() == who[0].getMaxHealth() && who[1].getHealth() == who[1].getMaxHealth());
            who[0].discard();
            who[1].discard();
            who[2] = bring(EntityType.ZOMBIE, 4.5, 7.5);
        });
        after(14, () -> check("a zombie in the room is something else", () -> guard().foe() == who[2]));
        after(260, () -> {
            note("after the zombie: " + guard().state() + ", life " + he().getHealth());
            check("he has done with it, and one has slept on", () -> !who[2].isAlive() && guard().beaten.getOrDefault(EntityType.ZOMBIE, 0) == 1 && SleepManager.isAsleep(p));
            who[2] = bring(ModEntities.SLEEPLESS, 4.5, 7.5);
            ((SleeplessEntity)who[2]).setQuarry(home.head);
        });
        after(400, () -> {
            note("after the Sleepless: " + guard() + (guard() == null ? "" : guard().state() + ", life " + he().getHealth()) + ", its own " + who[2].getHealth());
            check("one of the Sleepless comes for the body and does not get to it", () -> SleepManager.isAsleep(p) && !who[2].isAlive() && he() != null);
        });
        after(100, () -> {
            check("and he stands where he stood", () -> he().squaredDistanceTo(SleepManager.body(p.getUuid())) < 25.0 && guard().foe() == null);
            was[0] = he().getId();
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
            check("one wakes, and he is there yet", () -> !SleepManager.isAsleep(p) && he() != null && he().getId() == was[0] && he().isAlive());
        });
        after(40, () -> check("he looks one in the face", () -> {
            Vec3d to = p.getEyePos().subtract(he().getEyePos()).normalize();
            return to.dotProduct(he().getRotationVec(1.0F)) > 0.96;
        }));
        after(Guard.STAYS - 30, () -> {
            check("and is not there any more", () -> he() == null && ow.getEntitiesByType(WakingThings.DOUBLE, e -> true).isEmpty());
            NbtList lines = WakingData.peek(d()).getCompound("note").getList("lines", NbtElement.STRING_TYPE);
            note("the note: " + lines);
            List<? extends WakingCoinEntity> sheets = ow.getEntitiesByType(WakingThings.COIN_ENTITY, e -> e.pose() == WakingCoinEntity.NOTE);
            check("who has come in the night is written down, and it lies by the bed", () -> lines.size() == 1 && lines.getString(0).contains("night.came") && sheets.size() == 1 && sheets.get(0).getPos().isInRange(Vec3d.ofCenter(home.head), 6.0));
            check("it can be read as often as one likes", () -> sheets.get(0).interact(p, Hand.MAIN_HAND).isAccepted() && !sheets.get(0).isRemoved());
            p.setSneaking(true);
            check("and crumpled up", () -> sheets.get(0).interact(p, Hand.MAIN_HAND).isAccepted() && sheets.get(0).isRemoved() && WakingData.peek(d()).getCompound("note").isEmpty());
            p.setSneaking(false);
        });
        sleep();
        after(200, () -> {
            check("he is there the next time as well", () -> he() != null);
            he().damage(ow.getDamageSources().mobAttack(bring(EntityType.ZOMBIE, 4.5, 7.5)), 500.0F);
            check("struck down he comes apart, and one sleeps on", () -> he() == null && SleepManager.isAsleep(p));
            check("and for a day nobody stands there", () -> WakingData.peek(d()).getLong("guardBack") > server.getOverworld().getTime() + 23000L);
            ow.getEntitiesByClass(net.minecraft.entity.mob.ZombieEntity.class, new Box(home.head).expand(20.0), e -> true).forEach(Entity::discard);
        });
        after(60, () -> {
            check("he does not come back tonight", () -> he() == null && SleepManager.isAsleep(p));
            WakingData.of(d()).putLong("guardBack", server.getOverworld().getTime() + 5L);
        });
        after(30, () -> {
            check("when the day has gone by he is back", () -> he() != null);
            Waking.turn(server, false);
        });
        after(20, () -> {
            check("where the chapter is switched off nobody stands there", () -> he() == null && SleepManager.isAsleep(p));
            Waking.turn(server, true);
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
        });
        after(5, DevWaking::end);
    }

    // ------------------------------------------------------------------------------------------------ errands

    private static final BlockPos LARGE = new BlockPos(11, 0, 3), BARREL = new BlockPos(1, 0, 1), FURNACE = new BlockPos(11, 0, 1);

    /** How many of these there are in all the chests, in his pockets, in the furnace, and lying about. */
    private static int count(Item of) {
        int n = 0;
        for (BlockPos at : new BlockPos[]{home.chest, home.o.add(LARGE), home.o.add(BARREL)}) {
            Inventory box = Errand.inside(ow, at);
            n += box == null ? 0 : box.count(of);
        }
        n += ow.getBlockEntity(home.o.add(FURNACE)) instanceof AbstractFurnaceBlockEntity f ? f.count(of) : 0;
        n += guard() == null || guard().errand == null ? 0 : guard().errand.holds(of);
        for (ItemEntity e : ow.getEntitiesByClass(ItemEntity.class, new Box(home.head).expand(30.0), e -> e.getStack().isOf(of))) {
            n += e.getStack().getCount();
        }
        return n;
    }

    private static int boxes(Item of) {
        int n = 0;
        for (BlockPos at : new BlockPos[]{home.chest, home.o.add(LARGE), home.o.add(BARREL)}) {
            n += Errand.inside(ow, at).count(of) > 0 ? 1 : 0;
        }
        return n;
    }

    private static void ask(ItemStack with) {
        hand(with);
        p.teleport(ow, home.foot.getX() + 1.5, home.foot.getY(), home.foot.getZ() + 0.5, 90.0F, 0.0F);
        p.setSneaking(true);
        String what = with.toString();
        check("one lays it under the pillow: " + what, () -> use(ow, home.head) == ActionResult.SUCCESS && !Errand.thing(d()).isEmpty());
        p.setSneaking(false);
    }

    private static List<String> said() {
        return WakingData.peek(d()).getCompound("note").getList("lines", NbtElement.STRING_TYPE).stream().map(e -> net.minecraft.text.Text.Serializer.fromJson(e.asString()).getString()).toList();
    }

    /** Whether he comes to one of these, sooner or later: whoever is before them is passed by, as if he could not be got at. */
    private static boolean turns(MobEntity[] to) {
        for (int i = 0; i < 60; i++) {
            Errand.Step step = guard().errand.work().next(he(), ow);
            if (step == null) {
                note("he turned to " + i + " others and to none of these: " + guard().errand.thing() + " at hand, " + java.util.Arrays.stream(to).map(m -> m.getPos() + (m.isAlive() ? "" : " gone")).toList());
                return false;
            }
            if (java.util.Arrays.stream(to).anyMatch(m -> m.getPos().add(0.0, m.getHeight() * 0.6, 0.0).squaredDistanceTo(step.at()) < 0.01)) {
                return true;
            }
            step.missed();
        }
        return false;
    }

    private static void wake(String which) {
        SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
        note("the note, " + which + ": " + said());
    }

    static void errands(MinecraftServer server) {
        int[] was = new int[6];
        MobEntity[] who = new MobEntity[6];
        after(5, () -> {
            begin();
            for (BlockPos at : new BlockPos[]{home.chest, home.o.add(LARGE), home.o.add(BARREL)}) {
                Errand.inside(ow, at).clear();
            }
            // two beds of the field lie bare
            ow.setBlockState(home.o.add(21, 0, 12), Blocks.AIR.getDefaultState());
            ow.setBlockState(home.o.add(21, 0, 13), Blocks.AIR.getDefaultState());
            Errand.inside(ow, home.chest).setStack(5, new ItemStack(Items.WHEAT, 3));
            p.setSneaking(false);
            hand(new ItemStack(Items.IRON_HOE));
            check("without crouching a hoe is a hoe", () -> use(ow, home.head) == ActionResult.PASS && Errand.thing(d()).isEmpty());
            ask(new ItemStack(Items.IRON_HOE));
            check("it can be seen there", () -> ow.getEntitiesByType(WakingThings.COIN_ENTITY, e -> e.pose() == WakingCoinEntity.THING && e.shows().isOf(Items.IRON_HOE)).size() == 1 && p.getMainHandStack().isEmpty());
            p.setSneaking(true);
            check("and taken out again", () -> use(ow, home.foot) == ActionResult.SUCCESS && p.getMainHandStack().isOf(Items.IRON_HOE) && Errand.thing(d()).isEmpty());
            hand(new ItemStack(Items.DIRT));
            check("dirt asks for nothing", () -> use(ow, home.head) == ActionResult.PASS);
            p.setSneaking(false);
            ask(new ItemStack(Items.IRON_HOE));
        });
        sleep();
        after(300, () -> {
            check("on a server he does not touch a field one has never worked in oneself", () -> guard().errand.done() && ErrandField.ripe(ow, home.o.add(15, 0, 10), ow.getBlockState(home.o.add(15, 0, 10))));
            wake("somebody else's field");
            check("and says so", () -> WakingData.peek(d()).getCompound("note").getList("lines", NbtElement.STRING_TYPE).getString(0).contains("field.others"));
            // one cuts one ear oneself: now it is one's own
            p.interactionManager.tryBreakBlock(home.o.add(15, 0, 10));
            ow.getEntitiesByClass(ItemEntity.class, new Box(home.head).expand(30.0), e -> true).forEach(Entity::discard);
        });
        after(130, () -> {
        });
        sleep();
        after(300, () -> {
            note("at the field: " + guard().state() + ", he is " + he().getPos().distanceTo(Vec3d.ofCenter(home.head)) + " from the bed");
            check("he has gone out to the field", () -> guard().errand != null && he().getPos().distanceTo(Vec3d.ofCenter(home.head)) > 6.0);
        });
        for (int i = 0; i < 6; i++) {
            after(200, () -> note("at the field: " + guard().state()));
        }
        after(1, () -> {
            int ripe = 0, young = 0, bare = 0;
            for (BlockPos q : BlockPos.iterate(home.o.add(15, 0, 10), home.o.add(21, 0, 13))) {
                var st = ow.getBlockState(q);
                if (st.getBlock() instanceof CropBlock crop) {
                    ripe += crop.isMature(st) ? 1 : 0;
                    young += crop.getAge(st) == 0 ? 1 : 0;
                } else if (st.isAir() && ow.getBlockState(q.down()).isOf(Blocks.FARMLAND)) {
                    bare++;
                }
            }
            int r = ripe, y = young, b = bare;
            note("the field: ripe " + r + ", sown " + y + ", bare " + b + ", wheat " + count(Items.WHEAT) + ", seeds " + count(Items.WHEAT_SEEDS) + "; " + guard().state());
            check("what was ripe is cut and sown again, and what was bare is sown", () -> r == 0 && y == 14 && b == 0);
            check("every ear of it is in a chest", () -> count(Items.WHEAT) == 14 && Errand.inside(ow, home.chest).count(Items.WHEAT) + Errand.inside(ow, home.o.add(LARGE)).count(Items.WHEAT) == 14);
            check("the earth has not been trodden down", () -> ow.getBlockState(home.o.add(15, -1, 10)).isOf(Blocks.FARMLAND) && ow.getBlockState(home.o.add(17, -1, 13)).isOf(Blocks.FARMLAND));
            check("and he is back at the bed", () -> he().getPos().distanceTo(Vec3d.ofCenter(home.head)) < 6.0 && guard().errand.done());
            wake("the field");
            check("in the morning it is written there", () -> said().stream().anyMatch(s -> s.contains("11")) && said().size() >= 3);
            check("the hoe lies there for the next night", () -> Errand.thing(d()).isOf(Items.IRON_HOE));
        });
        after(130, () -> {
            // the chests: the same things in all three of them
            Inventory a = Errand.inside(ow, home.chest), b = Errand.inside(ow, home.o.add(LARGE)), c = Errand.inside(ow, home.o.add(BARREL));
            a.clear();
            b.clear();
            c.clear();
            a.setStack(3, new ItemStack(Items.COBBLESTONE, 40));
            a.setStack(9, new ItemStack(Items.COBBLESTONE, 50));
            a.setStack(11, new ItemStack(Items.IRON_INGOT, 3));
            a.setStack(20, new ItemStack(Items.BREAD, 7));
            b.setStack(50, new ItemStack(Items.IRON_INGOT, 60));
            b.setStack(2, new ItemStack(Items.IRON_INGOT, 10));
            b.setStack(30, new ItemStack(Items.COBBLESTONE, 12));
            b.setStack(31, new ItemStack(Items.BREAD, 1));
            c.setStack(7, new ItemStack(Items.COBBLESTONE, 64));
            c.setStack(8, new ItemStack(Items.OAK_LOG, 9));
            c.setStack(9, new ItemStack(Items.IRON_INGOT, 1));
            ItemStack named = new ItemStack(Items.DIAMOND_PICKAXE);
            named.setCustomName(net.minecraft.text.Text.literal("Mine"));
            c.setStack(12, named);
            ask(new ItemStack(Items.CHEST, 3));
            check("of chests one is enough, and the hoe is given back", () -> Errand.thing(d()).getCount() == 1 && p.getInventory().count(Items.CHEST) == 2 && p.getInventory().count(Items.IRON_HOE) == 1);
        });
        sleep();
        for (int i = 0; i < 6; i++) {
            after(200, () -> note("at the chests: " + guard().state()));
        }
        after(1, () -> {
            note("the chests: cobblestone " + count(Items.COBBLESTONE) + " in " + boxes(Items.COBBLESTONE) + ", iron " + count(Items.IRON_INGOT) + " in " + boxes(Items.IRON_INGOT) + ", bread " + count(Items.BREAD) + " in " + boxes(Items.BREAD));
            check("each kind lies in one chest, and nothing is lost", () -> count(Items.COBBLESTONE) == 166 && boxes(Items.COBBLESTONE) == 1 && count(Items.IRON_INGOT) == 74 && boxes(Items.IRON_INGOT) == 1 && count(Items.BREAD) == 8
                && boxes(Items.BREAD) == 1 && count(Items.OAK_LOG) == 9 && count(Items.DIAMOND_PICKAXE) == 1);
            Inventory b = Errand.inside(ow, home.o.add(LARGE));
            check("and in order, from the first place on", () -> b.getStack(0).isOf(Items.IRON_INGOT) && b.getStack(0).getCount() == 64 && b.getStack(1).getCount() == 10 && b.getStack(2).isEmpty());
            check("lids are down", () -> !ow.getBlockState(home.o.add(BARREL)).get(net.minecraft.state.property.Properties.OPEN));
            wake("the chests");
        });
        after(130, () -> {
            for (BlockPos at : new BlockPos[]{home.chest, home.o.add(LARGE), home.o.add(BARREL)}) {
                Errand.inside(ow, at).clear();
            }
            Errand.inside(ow, home.chest).setStack(1, new ItemStack(Items.RAW_IRON, 6));
            Errand.inside(ow, home.chest).setStack(2, new ItemStack(Items.BEEF, 4));
            Errand.inside(ow, home.o.add(LARGE)).setStack(6, new ItemStack(Items.RAW_GOLD, 9));
            ask(new ItemStack(Items.COAL, 5));
        });
        sleep();
        after(400, () -> {
            note("at the furnace: " + guard().state());
            check("the furnace burns", () -> ow.getBlockState(home.o.add(FURNACE)).get(net.minecraft.block.FurnaceBlock.LIT));
        });
        // (fifteen pieces, two hundred ticks each)
        for (int i = 0; i < 10; i++) {
            after(380, () -> note("at the furnace: " + guard().state()));
        }
        after(1, () -> {
            note("the ore: iron " + count(Items.RAW_IRON) + " / " + count(Items.IRON_INGOT) + ", gold " + count(Items.RAW_GOLD) + " / " + count(Items.GOLD_INGOT) + ", beef " + count(Items.BEEF) + ", coal left " + Errand.thing(d()));
            check("the ore is smelted, the meat is not his business", () -> count(Items.IRON_INGOT) == 6 && count(Items.GOLD_INGOT) == 9 && count(Items.BEEF) == 4 && count(Items.RAW_IRON) + count(Items.RAW_GOLD) == 0);
            check("it lies in the chests", () -> Errand.inside(ow, home.chest).count(Items.IRON_INGOT) + Errand.inside(ow, home.o.add(LARGE)).count(Items.IRON_INGOT) + Errand.inside(ow, home.o.add(BARREL)).count(Items.IRON_INGOT) == 6);
            check("and what coal there was too much of is under the pillow still", () -> Errand.thing(d()).isOf(Items.COAL) && Errand.thing(d()).getCount() == 2);
            wake("the ore");
        });
        after(130, () -> {
            // broken off in the middle: what he has on him is not lost
            Errand.inside(ow, home.chest).setStack(4, new ItemStack(Items.RAW_COPPER, 30));
            was[0] = count(Items.RAW_COPPER) + count(Items.COPPER_INGOT);
        });
        sleep();
        after(700, () -> {
            note("broken off: " + guard().state());
            wake("broken off");
            check("whatever one wakes him from, nothing is lost and nothing doubled", () -> count(Items.RAW_COPPER) + count(Items.COPPER_INGOT) == was[0]);
        });
        // he is gone with his hands full, as when the land he stood on was let go of: whoever comes in his place has it
        after(130, () -> {
            for (BlockPos at : new BlockPos[]{home.chest, home.o.add(LARGE), home.o.add(BARREL)}) {
                Errand.inside(ow, at).clear();
            }
            Errand.inside(ow, home.chest).setStack(0, new ItemStack(Items.COBBLESTONE, 20));
            Errand.inside(ow, home.o.add(LARGE)).setStack(3, new ItemStack(Items.COBBLESTONE, 64));
            was[3] = 0;
            ask(new ItemStack(Items.CHEST));
        });
        sleep();
        for (int i = 0; i < 260; i++) {
            after(1, () -> {
                if (was[3] == 0 && he() != null && guard().errand != null && !guard().errand.bag.isEmpty()) {
                    was[3] = guard().errand.bag.count(Items.COBBLESTONE);
                    was[4] = he().getId();
                    he().discard();
                }
            });
        }
        after(30, () -> {
            note("gone with " + was[3] + " in his hands; in his place " + (he() == null ? null : guard().state()));
            check("gone with his hands full, he is followed by one who has it", () -> was[3] > 0 && he() != null && he().getId() != was[4] && count(Items.COBBLESTONE) == 84);
            wake("in his place");
            check("and nothing is lost of it", () -> count(Items.COBBLESTONE) == 84);
        });
        after(130, () -> {
            // two cows and two sheep in a pen, as they are kept; and two goats that do not leave their places, one at one end of the yard and one at the other
            for (BlockPos q : BlockPos.iterate(home.o.add(15, 0, -1), home.o.add(21, 1, 5))) {
                BlockPos in = q.subtract(home.o);
                boolean fence = in.getY() == 0 && (in.getX() == 15 || in.getX() == 21 || in.getZ() == -1 || in.getZ() == 5);
                ow.setBlockState(q, (fence ? Blocks.OAK_FENCE : Blocks.AIR).getDefaultState());
            }
            for (BlockPos q : BlockPos.iterate(home.o.add(15, 0, -1), home.o.add(21, 0, 5))) {
                ow.setBlockState(q, net.minecraft.block.Block.postProcessState(ow.getBlockState(q), ow, q));
            }
            for (int i = 0; i < 2; i++) {
                who[i] = bring(EntityType.COW, 19.5, 1.5 + i * 2);
                who[2 + i] = bring(EntityType.SHEEP, 16.5 + i * 2, 0.5);
                who[4 + i] = bring(EntityType.GOAT, i == 0 ? -6.5 : 12.5, i == 0 ? 12.5 : 15.5);
                who[4 + i].setAiDisabled(true);
            }
            was[1] = ow.getEntitiesByClass(CowEntity.class, new Box(home.head).expand(26.0), e -> e.isBaby()).size() + ow.getEntitiesByClass(SheepEntity.class, new Box(home.head).expand(26.0), e -> e.isBaby()).size();
            ask(new ItemStack(Items.WHEAT, 20));
        });
        sleep();
        for (int i = 0; i < 9; i++) {
            after(200, () -> note("with the animals: " + guard().state()));
        }
        after(1, () -> {
            int young = ow.getEntitiesByClass(CowEntity.class, new Box(home.head).expand(26.0), e -> e.isBaby()).size() + ow.getEntitiesByClass(SheepEntity.class, new Box(home.head).expand(26.0), e -> e.isBaby()).size();
            note("the animals: young ones " + was[1] + " then, " + young + " now; feed left " + Errand.thing(d()));
            check("they have been fed over the fence, and there are young ones", () -> Errand.thing(d()).getCount() <= 16 && Errand.thing(d()).getCount() >= 12 && young >= was[1] + 2);
            // two more come, and there is but one piece left
            ItemStack left = Errand.thing(d()).copy();
            MobEntity[] late = {bring(EntityType.COW, 17.5, 3.5), bring(EntityType.COW, 18.5, 3.5)};
            Errand.thing(d(), new ItemStack(Items.WHEAT));
            check("the last piece of feed is not wasted on one of two", () -> !turns(late));
            Errand.thing(d(), new ItemStack(Items.WHEAT, 2));
            check("but two pieces are for the two of them", () -> turns(late));
            for (MobEntity m : late) {
                m.discard();
            }
            Errand.thing(d(), left);
            guard().errand.work().next(he(), ow);
            wake("the animals");
            check("two that are far from each other are not fed for nothing, and he says so", () -> WakingData.peek(d()).getCompound("note").getList("lines", NbtElement.STRING_TYPE).stream()
                .anyMatch(e -> e.asString().contains("herd.apart") && e.asString().contains("entity.minecraft.goat")));
            for (BlockPos q : BlockPos.iterate(home.o.add(15, 0, -1), home.o.add(21, 0, 5))) {
                ow.setBlockState(q, Blocks.AIR.getDefaultState());
            }
            ow.getEntitiesByClass(net.minecraft.entity.passive.AnimalEntity.class, new Box(home.head).expand(26.0), e -> e.isBaby()).forEach(Entity::discard);
            for (MobEntity m : who) {
                m.discard();
            }
        });
        after(130, () -> {
            // a pond behind the house
            for (BlockPos q : BlockPos.iterate(home.o.add(1, -3, 17), home.o.add(6, -1, 22))) {
                ow.setBlockState(q, q.getY() == home.o.getY() - 3 ? Blocks.DIRT.getDefaultState() : Blocks.WATER.getDefaultState());
            }
            ErrandRod.WAIT = 100;
            ErrandRod.LONGER = 40;
            for (BlockPos at : new BlockPos[]{home.chest, home.o.add(LARGE), home.o.add(BARREL)}) {
                Errand.inside(ow, at).clear();
            }
            ask(new ItemStack(Items.FISHING_ROD));
        });
        sleep();
        after(600, () -> {
            note("at the water: " + guard().state() + " at " + he().getPos().subtract(Vec3d.of(home.o)) + ", float at " + he().casting());
            check("he sits by the water, and his float lies on it", () -> guard().errand.work() instanceof ErrandRod r && r.stands() != null && he().getPos().isInRange(r.stands(), 1.2));
        });
        after(900, () -> {
            ErrandRod r = (ErrandRod)guard().errand.work();
            was[2] = r.caught();
            note("caught " + was[2] + ", the rod has " + Errand.thing(d()).getDamage() + " of wear");
            check("something has bitten", () -> was[2] >= 4 && Errand.thing(d()).getDamage() > 0);
            who[0] = bring(EntityType.ZOMBIE, 4.5, 7.5);
        });
        after(500, () -> {
            note("somebody by the bed meanwhile: " + guard().state());
            wake("the rod");
            int inside = 0;
            for (BlockPos at : new BlockPos[]{home.chest, home.o.add(LARGE), home.o.add(BARREL)}) {
                Inventory box = Errand.inside(ow, at);
                for (int i = 0; i < box.size(); i++) {
                    inside += box.getStack(i).getCount();
                }
            }
            int in = inside;
            check("what he has caught is in a chest", () -> in >= was[2] && in > 0);
            ErrandRod.WAIT = 300;
            ErrandRod.LONGER = 600;
            for (BlockPos q : BlockPos.iterate(home.o.add(1, -3, 17), home.o.add(6, -1, 22))) {
                ow.setBlockState(q, q.getY() == home.o.getY() - 1 ? Blocks.GRASS_BLOCK.getDefaultState() : Blocks.DIRT.getDefaultState());
            }
            who[0].discard();
        });
        after(130, () -> {
            WakingData.of(d()).remove("errand");
            WakingData.of(d()).remove("note");
            WakingData.of(d()).putBoolean("passed", false);
        });
        after(30, DevWaking::end);
    }
}
