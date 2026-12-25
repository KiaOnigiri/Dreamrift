package com.windykindy49.dreamrift.deep.wakeful;

import static com.windykindy49.dreamrift.DevDeepDoor.after;
import static com.windykindy49.dreamrift.DevDeepDoor.check;
import static com.windykindy49.dreamrift.DevDeepDoor.note;
import static com.windykindy49.dreamrift.DevDeepDoor.until;

import com.windykindy49.dreamrift.DevDeepDoor;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.Diver;
import com.windykindy49.dreamrift.deep.Ocean;
import com.windykindy49.dreamrift.deep.entity.SparkEntity;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CropBlock;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** The eighth sitting: what things remember. The table; what is counted, by the thing itself being done; which memories are offered; and every one of them at work, one after another. */
public final class DevDeep8 {
    private static ServerPlayerEntity p;
    private static ServerWorld ow;
    private static int y;
    private static Things mine;
    private static ItemStack thing;
    private static LivingEntity target;
    private static float was;
    private static int n;
    private static BlockPos spot;

    private DevDeep8() {
    }

    // ---- to hand
    /** A thing of this kind, awake, with these memories, where such a thing belongs. */
    private static ItemStack awake(Item what, String... memories) {
        mine.all.clear();
        ItemStack s = new ItemStack(what);
        Things.Thing t = new Things.Thing(java.util.UUID.randomUUID(), 0L);
        t.memories.addAll(List.of(memories));
        mine.all.add(t);
        Wake.write(s, t.id, p, t.memories);
        Wake.Kind kind = Wake.Kind.of(s);
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            p.equipStack(slot, ItemStack.EMPTY);
        }
        p.equipStack(kind == Wake.Kind.HELMET ? EquipmentSlot.HEAD : kind == Wake.Kind.CHEST || kind == Wake.Kind.ELYTRA ? EquipmentSlot.CHEST : kind == Wake.Kind.LEGS ? EquipmentSlot.LEGS : kind == Wake.Kind.BOOTS ? EquipmentSlot.FEET
            : EquipmentSlot.MAINHAND, s);
        thing = s;
        return s;
    }

    private static int count(String what) {
        Things.Thing t = mine.get(thing);
        return t == null ? -1 : t.count(what);
    }

    private static void well() {
        p.setHealth(p.getMaxHealth());
        p.timeUntilRegen = 0;
        p.hurtTime = 0;
        p.setFireTicks(0);
        p.clearStatusEffects();
        p.setVelocity(Vec3d.ZERO);
        p.fallDistance = 0.0F;
    }

    private static <T extends LivingEntity> T mob(EntityType<T> type, double x, double z) {
        T e = type.create(ow);
        e.refreshPositionAndAngles(x, y, z, 0.0F, 0.0F);
        if (e instanceof MobEntity m) {
            m.setAiDisabled(true);
            m.setPersistent();
        }
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            e.equipStack(slot, ItemStack.EMPTY);
        }
        e.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(400.0);
        if (e.getAttributeInstance(EntityAttributes.GENERIC_ARMOR) != null) {
            e.getAttributeInstance(EntityAttributes.GENERIC_ARMOR).setBaseValue(0.0);
        }
        e.setHealth(400.0F);
        ow.spawnEntity(e);
        return e;
    }

    private static void clean() {
        for (Entity e : ow.getOtherEntities(p, new Box(p.getPos(), p.getPos()).expand(70.0), e -> !(e instanceof net.minecraft.entity.player.PlayerEntity))) {
            e.discard();
        }
    }

    /** What a blow of ten by one's hand takes from it. */
    private static float blow(LivingEntity e, float health) {
        e.timeUntilRegen = 0;
        e.hurtTime = 0;
        e.setHealth(health);
        float h = e.getHealth();
        e.damage(p.getDamageSources().playerAttack(p), 10.0F);
        return h - e.getHealth();
    }

    private static boolean near(double a, double b) {
        return Math.abs(a - b) < 0.02 * Math.max(1.0, Math.abs(b));
    }

    private static float taken(net.minecraft.entity.damage.DamageSource source, float amount) {
        return Blows.passes(p, source, amount);
    }

    private static BlockPos lay(int x, int up, int z, BlockState s) {
        BlockPos at = new BlockPos(x, y + up, z);
        ow.setBlockState(at, s);
        return at;
    }

    private static int lying(Item what) {
        return ow.getEntitiesByClass(ItemEntity.class, new Box(p.getPos(), p.getPos()).expand(40.0), i -> i.getStack().isOf(what)).stream().mapToInt(i -> i.getStack().getCount()).sum();
    }

    /** Turns the ground there with what is in the hand. */
    private static void till(int x) {
        p.teleport(ow, x + 0.5, y, 4.5, 0.0F, 0.0F);
        lay(x, 0, 6, Blocks.AIR.getDefaultState());
        p.interactionManager.interactBlock(p, ow, thing, Hand.MAIN_HAND, new net.minecraft.util.hit.BlockHitResult(Vec3d.ofCenter(lay(x, -1, 6, Blocks.GRASS_BLOCK.getDefaultState())), net.minecraft.util.math.Direction.UP, new BlockPos(x, y - 1, 6), false));
    }

    /** So much of a bow is drawn in a tick. */
    private static float drawn() {
        p.setCurrentHand(Hand.MAIN_HAND);
        for (int i = 0; i < 60; i++) {
            DevDeepDoor.lives(p, false);
        }
        float used = p.getItemUseTime() / 60.0F;
        p.clearActiveItem();
        return used;
    }

    /** The shield is held up, and has been for long enough to hold. */
    private static void up() {
        p.setYaw(0.0F);
        p.setHeadYaw(0.0F);
        p.setCurrentHand(Hand.MAIN_HAND);
        for (int i = 0; i < 8; i++) {
            DevDeepDoor.lives(p, false);
        }
        p.setVelocity(Vec3d.ZERO);
    }

    private static int orbs() {
        // (orbs that lie together are one, which counts for several)
        return ow.getEntitiesByClass(ExperienceOrbEntity.class, new Box(p.getPos(), p.getPos()).expand(40.0), o -> true).stream().mapToInt(o -> {
            net.minecraft.nbt.NbtCompound n = o.writeNbt(new net.minecraft.nbt.NbtCompound());
            return n.getShort("Value") * Math.max(1, n.getInt("Count"));
        }).sum();
    }

    /** For the pictures: a woken thing with so much behind it ("undead=40,night=120", or "-") and with these memories. */
    public static ItemStack show(ServerPlayerEntity who, Item what, int weight, String lived, List<String> memories) {
        Things all = Things.of(who);
        Things.Thing t = new Things.Thing(java.util.UUID.randomUUID(), 0L);
        ItemStack s = new ItemStack(what);
        t.what = net.minecraft.registry.Registries.ITEM.getId(what).toString();
        t.weight = weight * 100;
        for (String one : lived.equals("-") ? new String[0] : lived.split(",")) {
            t.lived.put(one.substring(0, one.indexOf('=')), Integer.parseInt(one.substring(one.indexOf('=') + 1)));
        }
        t.memories.addAll(memories);
        if (all.all.size() >= Wake.MOST) {
            all.all.remove(0);
        }
        all.all.add(t);
        Wake.write(s, t.id, who, t.memories);
        all.save();
        return s;
    }

    /** For the pictures: this lies on the table of theirs, with so many pearls beside it. */
    public static void lay(ServerPlayerEntity who, ItemStack what, int pearls) {
        Things all = Things.of(who);
        all.lies = what;
        all.pearls = pearls == 0 ? ItemStack.EMPTY : new ItemStack(DeepThings.PEARL, pearls);
        all.save();
        PearlPanel.tell(who);
    }

    /** For the pictures: something happens to what is in their hand, and with that it has lived long enough to remember something. */
    public static void stir(ServerPlayerEntity who) {
        Things.lived(who, who.getMainHandStack(), "undead", 1, 100);
    }

    /** For the pictures: what they hold is called by its true name. */
    public static void names(ServerPlayerEntity who) {
        Things.of(who).named(who, who.getMainHandStack());
    }

    /** For the pictures: where the first of those that wait lies, told from the chain. */
    public static String first(Ocean ocean) {
        BlockPos b = Waits.spot(ocean, 0);
        return (b.getX() - ocean.x()) + " " + b.getY() + " " + (b.getZ() - ocean.z());
    }

    /** For the pictures: this has been lost, and waits. */
    public static int waits(ServerPlayerEntity who, ItemStack what) {
        Things all = Things.of(who);
        all.waits.add(what);
        all.save();
        return all.waits.size();
    }

    // ---- the sitting
    public static void script(MinecraftServer server) {
        after(5, () -> {
            p = DevDeepDoor.player();
            ow = DevDeepDoor.overworld();
            y = DevDeepDoor.ground();
            if (SleepManager.isAsleep(p)) {
                SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            com.windykindy49.dreamrift.core.DreamerState.of(p).bump(com.windykindy49.dreamrift.plane.Nest.WINS, 1);
            ow.setTimeOfDay(6000L);
            ow.setWeather(6000, 0, false, false);
            p.teleport(ow, 0.5, y, 0.5, 0.0F, 0.0F);
            p.getInventory().clear();
            mine = Things.of(p);
            mine.all.clear();
            mine.waits.clear();
            mine.lies = ItemStack.EMPTY;
            mine.pearls = ItemStack.EMPTY;
            clean();
        });
        table(server);
        lived(server);
        strikes(server);
        works(server);
        shots(server);
        shields(server);
        worn(server);
        rest(server);
        lost(server);
        after(5, () -> {
            clean();
            well();
            p.getInventory().clear();
            mine.all.clear();
            mine.waits.clear();
            mine.lies = ItemStack.EMPTY;
            mine.pearls = ItemStack.EMPTY;
            mine.save();
            ow.setWeather(6000, 0, false, false);
        });
    }

    // ---- the table
    private static void table(MinecraftServer server) {
        after(5, () -> {
            check("there are more than fifty memories, each with a name, what it does and what it comes of in both tongues", () -> {
                net.minecraft.util.Language words = net.minecraft.util.Language.getInstance();
                boolean all = Memories.values().length > 50;
                for (Memories m : Memories.values()) {
                    all &= words.hasTranslation("memory.dreamrift.deep." + m.id()) && words.hasTranslation("memory.dreamrift.deep." + m.id() + ".tip") && words.hasTranslation("memory.dreamrift.deep.count." + m.counts) && m.least > 0;
                }
                return all;
            });
            check("every sort of thing has at least five it can choose among", () -> {
                for (Wake.Kind k : Wake.Kind.values()) {
                    if (java.util.Arrays.stream(Memories.values()).filter(m -> m.suits(k)).count() < (k == Wake.Kind.DEVICE ? 4 : 5)) {
                        note("too few for " + k);
                        return false;
                    }
                }
                return true;
            });
            check("what can be woken is known by what it is", () -> Wake.Kind.of(new ItemStack(Items.IRON_SWORD)) == Wake.Kind.SWORD && Wake.Kind.of(new ItemStack(Items.ELYTRA)) == Wake.Kind.ELYTRA && Wake.Kind.of(new ItemStack(Items.SHEARS)) == null
                && Wake.Kind.of(new ItemStack(ModItems.MOTH_NET)) == Wake.Kind.DEVICE && Wake.Kind.of(new ItemStack(Items.FISHING_ROD)) == Wake.Kind.ROD && !Wake.can(new ItemStack(DeepThings.CAMERA)) && !Wake.can(new ItemStack(Items.DIRT)));
            check("what never leaves dreams is not: the table is the same one at home, and would carry it out", () -> Wake.Kind.of(new ItemStack(ModItems.DREAMSTONE_PICKAXE)) == Wake.Kind.PICKAXE && !Wake.can(new ItemStack(ModItems.DREAMSTONE_PICKAXE))
                && !Wake.can(new ItemStack(ModItems.CLOUD_BOOTS)) && !Wake.can(new ItemStack(ModItems.DREAMER_ROD)) && !Wake.can(new ItemStack(ModItems.MOON_SPOOL)));
            // at home: laid on the table, it lies on the one down there
            mine.lies = new ItemStack(Items.IRON_SWORD);
            mine.pearls = new ItemStack(DeepThings.PEARL, 4);
            mine.save();
            check("in the waking world nothing wakes on it", () -> !PearlPanel.works(p));
            DevDeepDoor.night();
            SleepManager.fallAsleep(p, false);
            Ocean ocean = Ocean.of(p);
            Diver.of(p).newNight(p);
            ServerWorld deep = Deep.world(server);
            BlockPos at = new BlockPos(ocean.x() + 6, 300, ocean.z() + 6);
            deep.getChunk(at);
            p.teleport(deep, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0.0F, 0.0F);
            check("nor out in the water", () -> !PearlPanel.works(p));
            deep.setBlockState(at.up(), Blocks.CAVE_AIR.getDefaultState());
            deep.setBlockState(at, Blocks.CAVE_AIR.getDefaultState());
            check("in the deep, where it is dry, it does", () -> PearlPanel.works(p));
            check("what was laid on it at home lies there", () -> Things.of(p) == mine && mine.lies.isOf(Items.IRON_SWORD) && mine.pearls.getCount() == 4);
            mine.pearls = new ItemStack(DeepThings.PEARL, 2);
            check("two pearls are not enough", () -> "pearls".equals(mine.cannot(mine.lies, 2)) && !mine.wake(p));
            mine.pearls = new ItemStack(DeepThings.PEARL, 4);
            check("three pearls wake it, and are gone", () -> mine.wake(p) && mine.pearls.getCount() == 1 && Wake.awake(mine.lies) && Wake.owns(p, mine.lies) && mine.get(mine.lies) != null);
            mine.pearls = new ItemStack(DeepThings.PEARL, 9);
            check("it does not wake a second time", () -> !mine.wake(p));
            ItemStack first = mine.lies;
            mine.lies = new ItemStack(Items.IRON_PICKAXE);
            mine.wake(p);
            mine.lies = new ItemStack(Items.BOW);
            mine.wake(p);
            mine.lies = new ItemStack(Items.SHIELD);
            check("three are awake, and no fourth", () -> mine.all.size() == 3 && "most".equals(mine.cannot(mine.lies, 9)) && !mine.wake(p));
            mine.lies = first;
            check("one put to sleep again is what it was, and there is room", () -> mine.sleep(p) && !Wake.awake(mine.lies) && ItemStack.areEqual(mine.lies, new ItemStack(Items.IRON_SWORD)) && mine.all.size() == 2);
            // ---- it goes with its owner
            mine.pearls = new ItemStack(DeepThings.PEARL, 9);
            mine.wake(p);
            ItemStack goes = mine.lies.copy();
            mine.lies = ItemStack.EMPTY;
            p.getInventory().clear();
            p.getInventory().insertStack(goes);
            p.getInventory().insertStack(new ItemStack(Items.IRON_AXE));
            deep.setBlockState(at, Blocks.AIR.getDefaultState());
            deep.setBlockState(at.up(), Blocks.AIR.getDefaultState());
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            check("a woken thing goes out into the day with its owner, and another stays in the dream", () -> has(Items.IRON_SWORD) && p.getInventory().count(Items.IRON_AXE) == 0);
            check("the panel shows it: the server tells what lies there and who is awake", () -> mine.all.size() == 3);
        });
        after(20, () -> {
            DevDeepDoor.night();
            SleepManager.fallAsleep(p, false);
            check("and back into sleep", () -> has(Items.IRON_SWORD));
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            ow.setTimeOfDay(6000L);
            // used up, thrown away, or only out of reach: it need not lie on the table for one to let go of it
            net.minecraft.screen.ScreenHandler panel = new PearlPanel(1, p.getInventory());
            int last = mine.all.size() - 1;
            check("one that does not lie there can be let go of from the list, and there is room", () -> panel.onButtonClick(p, PearlPanel.LET_GO + last) && mine.all.size() == 2 && !panel.onButtonClick(p, PearlPanel.LET_GO + 2) && has(Items.IRON_SWORD));
            Ways.follow(p);
        });
        after(25, () -> {
            check("wherever it is, it has fallen asleep", () -> p.getInventory().count(Items.IRON_SWORD) == 1 && !has(Items.IRON_SWORD));
            p.getInventory().clear();
        });
    }

    private static boolean has(Item what) {
        for (int i = 0; i < p.getInventory().size(); i++) {
            if (p.getInventory().getStack(i).isOf(what) && Wake.awake(p.getInventory().getStack(i))) {
                return true;
            }
        }
        return false;
    }

    // ---- what is counted, and what is offered
    private static void lived(MinecraftServer server) {
        after(20, () -> {
            p.teleport(ow, 0.5, y, 0.5, 0.0F, 0.0F);
            well();
            awake(Items.IRON_SWORD);
            LivingEntity z = mob(EntityType.ZOMBIE, 2.5, 0.5);
            z.setHealth(2.0F);
            z.damage(p.getDamageSources().playerAttack(p), 10.0F);
            check("a zombie struck down is counted, once among the dead and as a deed", () -> count("undead") == 1 && count("crawlers") == 0 && mine.get(thing).weight >= 100 && mine.get(thing).weight < 130);
            LivingEntity s = mob(EntityType.SPIDER, 2.5, 0.5);
            s.setHealth(1.0F);
            s.damage(p.getDamageSources().playerAttack(p), 10.0F);
            LivingEntity v = mob(EntityType.VINDICATOR, 2.5, 0.5);
            v.setHealth(1.0F);
            p.setHealth(4.0F);
            v.damage(p.getDamageSources().playerAttack(p), 10.0F);
            p.setHealth(p.getMaxHealth());
            check("a spider among the crawlers, a vindicator among the raiders, and both by their due", () -> count("crawlers") == 1 && count("raiders") == 1 && count("brink") == 1 && count("undead") == 1);
            check("nothing is offered to one that has lived through little", () -> Things.offers(thing, mine.get(thing)).isEmpty() && !mine.get(thing).ready());
            // now it has lived
            Things.Thing t = mine.get(thing);
            t.lived.clear();
            t.lived.put("undead", 90);
            t.lived.put("crawlers", 26);
            t.lived.put("creepers", 9);
            t.lived.put("night", 60);
            t.lived.put("herd", 200);
            t.weight = 9990;
            check("it is not yet time at ninety-nine", () -> !t.ready());
            DevDeepDoor.told(p);
            Things.lived(p, thing, "undead", 1, 10);
            List<String> said = new java.util.ArrayList<>(), heard = new java.util.ArrayList<>();
            DevDeepDoor.sent(p, said, heard);
            check("at a hundred there is something to choose: it stirs in the hand, and nobody says a word about it", () -> t.ready() && said.isEmpty() && heard.contains("dreamrift:deep.thing_ready"));
            Things.lived(p, thing, "undead", 1, 10);
            check("and it does so once", () -> !DevDeepDoor.heard(p).contains("dreamrift:deep.thing_ready"));
            List<Memories> offers = Things.offers(thing, t);
            note("offered: " + offers);
            check("three are offered, of what there is most of, and nothing it has not lived through", () -> offers.equals(List.of(Memories.HERD, Memories.UNDEAD, Memories.NIGHT)));
            mine.lies = thing;
            check("what is not offered cannot be chosen", () -> !mine.choose(p, "crawlers") && !mine.choose(p, "fuse"));
            check("what is offered can", () -> mine.choose(p, "undead") && Wake.memories(mine.lies).equals(List.of("undead")) && !t.ready());
            t.weight = 30000;
            check("the second at three hundred", () -> t.ready() && mine.choose(p, "herd") && Wake.memories(mine.lies).size() == 2);
            ServerPlayerEntity other = DevDeepDoor.fake(server, "Other");
            check("with the second it knows its owner: in another's hand it does nothing", () -> Wake.has(p, mine.lies, "undead") && !Wake.has(other, mine.lies, "undead") && !Wake.goes(other, mine.lies));
            other.networkHandler.onDisconnected(net.minecraft.text.Text.literal("done"));
            t.weight = 70000;
            check("the third at seven hundred, and no more after that", () -> mine.choose(p, "night") && Wake.memories(mine.lies).size() == 3 && t.next() == 0 && !t.ready());
            mine.save();
            Things again = mine;
            check("what it has lived through is written down with its owner", () -> {
                net.minecraft.nbt.NbtCompound kept = com.windykindy49.dreamrift.core.DreamerState.of(p).memory.getCompound("deep_things");
                return kept.getList("all", 10).size() == again.all.size() && kept.getList("all", 10).getCompound(0).getCompound("lived").getInt("herd") == 200;
            });
            mine.lies = ItemStack.EMPTY;
            clean();
        });
    }

    // ---- in one's hand, against somebody
    private static void against(String memory, EntityType<? extends LivingEntity> with, EntityType<? extends LivingEntity> without, int hundredths) {
        awake(Items.IRON_SWORD);
        LivingEntity a = mob(with, 3.5, 0.5), b = mob(without, 5.5, 0.5);
        float plain = blow(a, 200.0F), plainB = blow(b, 200.0F);
        awake(Items.IRON_SWORD, memory);
        float now = blow(a, 200.0F), nowB = blow(b, 200.0F);
        note(memory + ": " + plain + " and then " + now + "; on another " + plainB + " and " + nowB);
        check(memory + ": more by so much on whom it remembers, and not on others", () -> near(now / plain, 1.0 + hundredths / 100.0) && near(nowB, plainB));
        a.discard();
        b.discard();
    }

    private static void strikes(MinecraftServer server) {
        after(5, () -> {
            clean();
            well();
            against("undead", EntityType.HUSK, EntityType.COW, Worth.UNDEAD);
            against("crawlers", EntityType.SPIDER, EntityType.COW, Worth.CRAWLERS);
            against("raiders", EntityType.VINDICATOR, EntityType.COW, Worth.RAIDERS);
            // fuse
            awake(Items.IRON_SWORD, "fuse");
            CreeperEntity creeper = mob(EntityType.CREEPER, 3.5, 0.5);
            com.windykindy49.dreamrift.mixin.deep.FuseAccessor fuse = (com.windykindy49.dreamrift.mixin.deep.FuseAccessor)creeper;
            fuse.dreamrift$fuse(25);
            blow(creeper, 200.0F);
            check("fuse: a blow puts it out", () -> fuse.dreamrift$fuse() == 0 && creeper.getFuseSpeed() == -1);
            creeper.discard();
            // brink
            awake(Items.IRON_SWORD, "brink");
            LivingEntity cow = mob(EntityType.COW, 3.5, 0.5);
            float whole = blow(cow, 200.0F);
            p.setHealth(6.0F);
            float edge = blow(cow, 200.0F);
            p.setHealth(p.getMaxHealth());
            check("brink: more at three hearts", () -> near(edge / whole, 1.0 + Worth.BRINK / 100.0));
            // the first blow
            awake(Items.IRON_SWORD, "first");
            float fresh = blow(cow, 400.0F), hurt = blow(cow, 300.0F);
            check("first: more on whoever is whole yet", () -> near(fresh / hurt, 1.0 + Worth.FIRST / 100.0) && count("first") == 1);
            // the crowd
            awake(Items.IRON_SWORD, "crowd");
            float alone = blow(cow, 200.0F);
            List<LivingEntity> many = new ArrayList<>();
            for (int i = 0; i < 6; i++) {
                many.add(mob(EntityType.HUSK, -2.5 + i, 3.5));
            }
            float crowded = blow(cow, 200.0F);
            many.forEach(Entity::discard);
            check("crowd: more for each about one, up to four of them", () -> near(crowded / alone, 1.0 + 4 * Worth.CROWD / 100.0));
            // the night
            awake(Items.IRON_SWORD, "night");
            float day = blow(cow, 200.0F);
            DevDeepDoor.night();
            ow.calculateAmbientDarkness();
            float night = blow(cow, 200.0F);
            ow.setTimeOfDay(6000L);
            ow.calculateAmbientDarkness();
            check("night: more after dark", () -> near(night / day, 1.0 + Worth.NIGHT / 100.0));
            cow.discard();
            // the herd
            int[] left = new int[2];
            for (int k = 0; k < 2; k++) {
                if (k == 0) {
                    awake(Items.IRON_SWORD);
                } else {
                    awake(Items.IRON_SWORD, "herd");
                }
                clean();
                for (int i = 0; i < 60; i++) {
                    LivingEntity c = mob(EntityType.COW, 3.5, 0.5);
                    c.setHealth(1.0F);
                    c.damage(p.getDamageSources().playerAttack(p), 10.0F);
                }
                left[k] = lying(Items.BEEF) + lying(Items.LEATHER);
            }
            clean();
            note("herd: sixty cows leave " + left[0] + " things, and then " + left[1]);
            check("herd: one thing more from every one", () -> left[1] - left[0] > 30 && left[1] - left[0] < 95 && count("herd") == 60);
        });
        // in dreams
        after(5, () -> {
            DevDeepDoor.night();
            SleepManager.fallAsleep(p, false);
        });
        after(20, () -> {
            awake(Items.IRON_SWORD);
            ServerWorld w = p.getServerWorld();
            LivingEntity z = EntityType.HUSK.create(w);
            z.refreshPositionAndAngles(p.getX() + 2.0, p.getY(), p.getZ(), 0.0F, 0.0F);
            z.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(100.0);
            ((MobEntity)z).setAiDisabled(true);
            w.spawnEntity(z);
            float plain = blow(z, 100.0F);
            awake(Items.IRON_SWORD, "nightmares");
            float now = blow(z, 100.0F);
            check("nightmares: more on monsters in a dream", () -> near(now / plain, 1.0 + Worth.NIGHTMARES / 100.0));
            z.discard();
            p.getInventory().clear();
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            ow.setTimeOfDay(6000L);
        });
    }

    // ---- at work
    private static float speed(BlockState s) {
        return p.getBlockBreakingSpeed(s);
    }

    private static void faster(Item tool, String memory, BlockState on, BlockState not, int hundredths) {
        awake(tool);
        float a = speed(on), b = speed(not);
        awake(tool, memory);
        float a1 = speed(on), b1 = speed(not);
        check(memory + ": faster by so much, and at nothing else", () -> near(a1 / a, 1.0 + hundredths / 100.0) && near(b1, b));
    }

    private static void works(MinecraftServer server) {
        after(20, () -> {
            clean();
            well();
            p.teleport(ow, 0.5, y, 0.5, 0.0F, 0.0F);
            p.setOnGround(true);
            faster(Items.IRON_AXE, "grove", Blocks.OAK_LOG.getDefaultState(), Blocks.OAK_PLANKS.getDefaultState(), Worth.GROVE);
            faster(Items.DIAMOND_PICKAXE, "obsidian", Blocks.OBSIDIAN.getDefaultState(), Blocks.STONE.getDefaultState(), Worth.OBSIDIAN);
            faster(Items.IRON_SHOVEL, "shore", Blocks.SAND.getDefaultState(), Blocks.DIRT.getDefaultState(), Worth.SHORE);
            // how deep, how dark
            awake(Items.IRON_PICKAXE);
            float day = speed(Blocks.STONE.getDefaultState());
            awake(Items.IRON_PICKAXE, "depth");
            float up = speed(Blocks.STONE.getDefaultState());
            Vec3d here = p.getPos();
            p.setPosition(here.x, -20.0, here.z);
            float down = speed(Blocks.STONE.getDefaultState());
            p.setPosition(here);
            note("the ground of this world is at " + y);
            check("depth: faster below nothing, and not above", () -> near(down / day, 1.0 + Worth.DEPTH / 100.0) && (y < 0 || near(up, day)));
            awake(Items.IRON_PICKAXE, "dark");
            float light = speed(Blocks.STONE.getDefaultState());
            check("dark: not in the light", () -> near(light, day));
            check("lava: fire hurts less with it in the hand", () -> {
                awake(Items.IRON_PICKAXE, "lava");
                return near(taken(p.getDamageSources().inFire(), 10.0F), 10.0 - Worth.LAVA / 10.0) && near(taken(p.getDamageSources().generic(), 10.0F), 10.0);
            });
            // the stump
            awake(Items.IRON_AXE, "stump");
            lay(6, -1, 6, Blocks.DIRT.getDefaultState());
            BlockPos log = lay(6, 0, 6, Blocks.BIRCH_LOG.getDefaultState());
            lay(6, 1, 6, Blocks.BIRCH_LOG.getDefaultState());
            p.interactionManager.tryBreakBlock(log);
            check("stump: where a tree stood there is a sapling of it", () -> ow.getBlockState(log).isOf(Blocks.BIRCH_SAPLING) && count("logs") == 1 && count("stumps") == 1);
            p.interactionManager.tryBreakBlock(log.up());
            check("and only at its foot", () -> ow.getBlockState(log.up()).isAir() && count("logs") == 2 && count("stumps") == 1);
            lay(6, 0, 6, Blocks.AIR.getDefaultState());
            // the vein
            int[] xp = new int[2];
            for (int k = 0; k < 2; k++) {
                if (k == 0) {
                    awake(Items.DIAMOND_PICKAXE);
                } else {
                    awake(Items.DIAMOND_PICKAXE, "vein");
                }
                clean();
                for (int i = 0; i < 40; i++) {
                    p.interactionManager.tryBreakBlock(lay(6, 0, 6, Blocks.DIAMOND_ORE.getDefaultState()));
                }
                xp[k] = orbs();
            }
            clean();
            note("vein: forty ores gave " + xp[0] + " of experience, and then " + xp[1]);
            check("vein: half as much again", () -> xp[1] > xp[0] * 1.25 && xp[1] < xp[0] * 1.8 && count("ores") == 40);
            // the hoard
            awake(Items.IRON_SHOVEL, "hoard");
            int had = Worth.HOARD;
            Worth.HOARD = 1;
            for (int i = 0; i < 6; i++) {
                p.interactionManager.tryBreakBlock(lay(6, 0, 6, Blocks.DIRT.getDefaultState()));
            }
            Worth.HOARD = had;
            int things = ow.getEntitiesByClass(ItemEntity.class, new Box(p.getPos(), p.getPos()).expand(20.0), i -> !i.getStack().isOf(Items.DIRT)).size();
            check("hoard: something turns up out of the ground", () -> things >= 1 && count("dug") == 6);
            clean();
            // the harvest
            awake(Items.IRON_HOE, "harvest");
            lay(6, -1, 6, Blocks.FARMLAND.getDefaultState());
            BlockPos wheat = lay(6, 0, 6, ((CropBlock)Blocks.WHEAT).withAge(7));
            p.interactionManager.tryBreakBlock(wheat);
            check("harvest: a ripe crop is sown again", () -> ow.getBlockState(wheat).isOf(Blocks.WHEAT) && ow.getBlockState(wheat).get(CropBlock.AGE) == 0 && count("harvest") == 1);
            p.interactionManager.tryBreakBlock(wheat);
            check("and an unripe one is not", () -> ow.getBlockState(wheat).isAir());
            clean();
            // the field
            BlockPos soil = wheat.down();
            awake(Items.IRON_HOE, "field");
            FarmlandBlock.setToDirt(p, ow.getBlockState(soil), ow, soil);
            boolean kept = ow.getBlockState(soil).isOf(Blocks.FARMLAND);
            awake(Items.IRON_HOE);
            FarmlandBlock.setToDirt(p, ow.getBlockState(soil), ow, soil);
            check("field: it is not trampled under one who has it by them", () -> kept && !ow.getBlockState(soil).isOf(Blocks.FARMLAND));
            // tilling and paths
            lay(6, -1, 6, Blocks.GRASS_BLOCK.getDefaultState());
            thing.useOnBlock(new net.minecraft.item.ItemUsageContext(ow, p, Hand.MAIN_HAND, thing, new net.minecraft.util.hit.BlockHitResult(Vec3d.ofCenter(soil), net.minecraft.util.math.Direction.UP, soil, false)));
            p.interactionManager.interactBlock(p, ow, thing, Hand.MAIN_HAND, new net.minecraft.util.hit.BlockHitResult(Vec3d.ofCenter(lay(7, -1, 6, Blocks.GRASS_BLOCK.getDefaultState())), net.minecraft.util.math.Direction.UP, soil.east(), false));
        });
        after(2, () -> {
            check("ground that has been tilled is counted", () -> count("tilled") == 1);
            awake(Items.IRON_SHOVEL, "path");
            p.interactionManager.interactBlock(p, ow, thing, Hand.MAIN_HAND, new net.minecraft.util.hit.BlockHitResult(Vec3d.ofCenter(lay(8, -1, 6, Blocks.GRASS_BLOCK.getDefaultState())), net.minecraft.util.math.Direction.UP, new BlockPos(8, y - 1, 6), false));
            spot = lay(0, -1, 0, Blocks.DIRT_PATH.getDefaultState());
            Ways.follow(p);
            p.teleport(ow, 0.5, y - 0.0625, 0.5, 0.0F, 0.0F);
        });
        after(12, () -> {
            double fast = p.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED) / p.getAttributeBaseValue(EntityAttributes.GENERIC_MOVEMENT_SPEED);
            note("on a path one goes " + fast + " times as fast");
            check("path: one walks faster on it, with the shovel in one's hand; and a path made is counted", () -> near(fast, 1.0 + Worth.PATH / 100.0) && count("paths") == 1);
            // a room without any light
            for (int x = 10; x <= 14; x++) {
                for (int z = 10; z <= 14; z++) {
                    for (int up = -1; up <= 3; up++) {
                        lay(x, up, z, x == 10 || x == 14 || z == 10 || z == 14 || up == -1 || up == 3 ? Blocks.STONE.getDefaultState() : Blocks.AIR.getDefaultState());
                    }
                }
            }
            p.teleport(ow, 12.5, y, 12.5, 0.0F, 0.0F);
        });
        after(20, () -> {
            awake(Items.IRON_PICKAXE);
            float plain = speed(Blocks.STONE.getDefaultState());
            awake(Items.IRON_PICKAXE, "dark");
            float dark = speed(Blocks.STONE.getDefaultState());
            check("dark: faster where there is no light at all", () -> near(dark / plain, 1.0 + Worth.DARK / 100.0));
            p.interactionManager.tryBreakBlock(new BlockPos(12, y, 14));
            check("what is dug in the dark is counted", () -> count("dark") == 1);
            for (int x = 10; x <= 14; x++) {
                for (int z = 10; z <= 14; z++) {
                    for (int up = 0; up <= 3; up++) {
                        lay(x, up, z, Blocks.AIR.getDefaultState());
                    }
                }
            }
            lay(0, -1, 0, Blocks.GRASS_BLOCK.getDefaultState());
            p.teleport(ow, 0.5, y, 0.5, 0.0F, 0.0F);
        });
    }

    // ---- from afar
    private static ArrowEntity arrow(double x, double z) {
        ArrowEntity a = new ArrowEntity(ow, p);
        a.setPosition(x, y + 1.0, z);
        a.pickupType = PersistentProjectileEntity.PickupPermission.ALLOWED;
        return a;
    }

    private static float shot(LivingEntity e, ArrowEntity a) {
        e.timeUntilRegen = 0;
        e.hurtTime = 0;
        e.setHealth(200.0F);
        e.damage(p.getDamageSources().arrow(a, p), 10.0F);
        return 200.0F - e.getHealth();
    }

    private static void shots(MinecraftServer server) {
        after(10, () -> {
            clean();
            well();
            LivingEntity by = mob(EntityType.COW, 8.5, 0.5), off = mob(EntityType.COW, 28.5, 0.5);
            by.setOnGround(true);
            off.setOnGround(true);
            awake(Items.BOW, "far");
            ArrowEntity a = arrow(1.5, 0.5);
            ow.spawnEntity(a);
            check("an arrow remembers the bow it was shot from", () -> Shots.weapon(a) == thing);
            float close = shot(by, a), far = shot(off, a);
            check("far: more from twenty blocks on", () -> near(far / close, 1.0 + Worth.FAR / 100.0) && count("far") == 1);
            awake(Items.BOW, "wings");
            ArrowEntity b = arrow(1.5, 0.5);
            ow.spawnEntity(b);
            float stands = shot(by, b);
            by.setOnGround(false);
            float flies = shot(by, b);
            check("wings: more on whoever is in the air", () -> near(flies / stands, 1.0 + Worth.WINGS / 100.0) && count("wings") == 1);
            awake(Items.BOW, "undead");
            LivingEntity z = mob(EntityType.HUSK, 6.5, 0.5);
            z.setOnGround(true);
            by.setOnGround(true);
            ArrowEntity c = arrow(1.5, 0.5);
            ow.spawnEntity(c);
            float dead = shot(z, c), other = shot(by, c);
            check("a bow remembers the dead as a sword does", () -> near(dead / other, 1.0 + Worth.UNDEAD / 100.0));
            clean();
            // the misses
            awake(Items.BOW, "misses");
            p.getInventory().setStack(9, ItemStack.EMPTY);
            ArrowEntity miss = arrow(6.5, 0.5);
            miss.setVelocity(0.0, -1.5, 0.0);
            ow.spawnEntity(miss);
        });
        until("misses: an arrow that has hit nobody comes back", 80, () -> p.getInventory().count(Items.ARROW) == 1);
        after(1, () -> {
            check("and it is counted as a miss", () -> count("misses") == 1);
            p.getInventory().remove(s -> s.isOf(Items.ARROW), -1, p.playerScreenHandler.getCraftingInput());
            awake(Items.BOW);
            was = drawn();
            awake(Items.BOW, "haste");
            float now = drawn();
            note("haste: drawn " + was + " a tick, and then " + now);
            check("haste: it is drawn faster", () -> now / was > 1.0 + (Worth.HASTE - 4) / 100.0 && now / was < 1.0 + (Worth.HASTE + 6) / 100.0);
            // the trident
            awake(Items.TRIDENT, "storm");
            target = mob(EntityType.COW, 3.5, 0.5);
            was = blow(target, 200.0F);
            ow.setWeather(0, 6000, true, true);
        });
        after(130, () -> {
            float now = blow(target, 200.0F);
            note("storm: " + was + " and then " + now + ", rain " + ow.isRaining() + ", thunder " + ow.isThundering());
            check("storm: more in rain and thunder", () -> near(now / was, 1.0 + Worth.STORM / 100.0));
            awake(Items.IRON_HOE, "downpour");
            till(7);
        });
        after(2, () -> {
            BlockState soil = ow.getBlockState(new BlockPos(7, y - 1, 6));
            check("downpour: what it tills is wet at once, and in the rain that is counted", () -> soil.isOf(Blocks.FARMLAND) && soil.get(FarmlandBlock.MOISTURE) == 7 && count("soaked") == 1 && count("tilled") == 1);
            awake(Items.IRON_HOE);
            till(9);
        });
        after(2, () -> {
            BlockState soil = ow.getBlockState(new BlockPos(9, y - 1, 6));
            check("and by any other hoe it is dry", () -> soil.isOf(Blocks.FARMLAND) && soil.get(FarmlandBlock.MOISTURE) == 0);
            ow.setWeather(6000, 0, false, false);
            awake(Items.TRIDENT, "tide");
            check("tide: one swims faster with it", () -> near(Ways.swims(p, 0.02F), 0.02 * (1.0 + Worth.TIDE / 100.0)));
            clean();
        });
    }

    // ---- the shield
    private static void shields(MinecraftServer server) {
        after(130, () -> {
            clean();
            well();
            p.teleport(ow, 0.5, y, 0.5, 0.0F, 0.0F);
            awake(Items.SHIELD, "blast");
        });
        after(10, () -> {
            up();
            check("one stands behind one's shield", p::isBlocking);
            net.minecraft.entity.TntEntity tnt = new net.minecraft.entity.TntEntity(ow, 0.5, y + 0.5, 3.5, null);
            net.minecraft.world.explosion.Explosion bang = new net.minecraft.world.explosion.Explosion(ow, tnt, 0.5, y + 0.5, 3.5, 3.0F, false, net.minecraft.world.explosion.Explosion.DestructionType.KEEP);
            p.setVelocity(Vec3d.ZERO);
            bang.collectBlocksAndDamageEntities();
            note("blast: behind the shield one goes at " + p.getVelocity() + ", health " + p.getHealth());
            check("blast: an explosion it has caught does not move one", () -> p.getVelocity().length() < 0.02 && count("blasts") == 1 && p.getHealth() == p.getMaxHealth());
            // arrows
            awake(Items.SHIELD, "ricochet");
        });
        after(10, () -> {
            up();
            LivingEntity bowman = mob(EntityType.SKELETON, 0.5, 8.5);
            for (int i = 0; i < Worth.RICOCHET; i++) {
                ArrowEntity a = new ArrowEntity(ow, bowman);
                a.setPosition(0.5, y + 1.2, 3.5);
                p.timeUntilRegen = 0;
                p.damage(p.getDamageSources().arrow(a, bowman), 3.0F);
            }
            check("ricochet: of every so many arrows one goes back", () -> count("arrows") == Worth.RICOCHET && ow.getEntitiesByClass(ArrowEntity.class, new Box(p.getPos(), p.getPos()).expand(6.0), a -> a.getOwner() == p && a.getVelocity().z > 0.5).size() == 1);
            clean();
            awake(Items.SHIELD, "answer");
        });
        after(10, () -> {
            up();
            LivingEntity z = mob(EntityType.HUSK, 0.5, 2.5);
            LivingEntity cow = mob(EntityType.COW, 3.5, 0.5);
            float plain = blow(cow, 200.0F);
            p.timeUntilRegen = 0;
            p.damage(p.getDamageSources().mobAttack(z), 3.0F);
            float now = blow(cow, 200.0F);
            check("answer: a blow after one it has caught lands harder", () -> count("blows") == 1 && Blows.answering(p) && near(now / plain, 1.0 + Worth.ANSWER / 100.0));
            awake(Items.SHIELD, "hold");
            up();
            for (int i = 0; i < 40 && !p.getItemCooldownManager().isCoolingDown(Items.SHIELD); i++) {
                p.disableShield(true);
            }
        });
        after(1, () -> {
            check("hold: for a while it is out of one's hand all the same", () -> p.getItemCooldownManager().isCoolingDown(Items.SHIELD));
            for (int i = 0; i < Worth.HOLD * 20 + 1; i++) {
                DevDeepDoor.lives(p, false);
            }
            check("hold: knocked aside by an axe it is back sooner", () -> count("knocked") >= 1 && !p.getItemCooldownManager().isCoolingDown(Items.SHIELD));
            clean();
        });
    }

    // ---- on one
    private static void worn(MinecraftServer server) {
        after(5, () -> {
            well();
            awake(Items.IRON_CHESTPLATE, "grudge");
            Things.Thing t = mine.get(thing);
            t.lived.put("by.minecraft:husk", 30);
            t.lived.put("by.minecraft:cow", 3);
            LivingEntity husk = mob(EntityType.HUSK, 3.5, 0.5), cow = mob(EntityType.COW, 4.5, 0.5);
            check("grudge: less from whoever has struck it most", () -> near(taken(p.getDamageSources().mobAttack(husk), 10.0F), 10.0 - Worth.GRUDGE / 10.0) && near(taken(p.getDamageSources().mobAttack(cow), 10.0F), 10.0));
            check("wounds are counted by whom they are of", () -> t.count("hurt") == 2 && t.count("by.minecraft:husk") == 31);
            awake(Items.IRON_CHESTPLATE, "fear");
            float whole = taken(p.getDamageSources().generic(), 10.0F);
            p.setHealth(6.0F);
            float afraid = taken(p.getDamageSources().generic(), 10.0F);
            p.setHealth(p.getMaxHealth());
            check("fear: less at three hearts", () -> near(whole, 10.0) && near(afraid, 10.0 - Worth.FEAR / 10.0));
            // the helmet
            awake(Items.IRON_HELMET, "whistle");
            check("whistle: less from what flies", () -> near(taken(p.getDamageSources().arrow(arrow(3.5, 0.5), cow), 10.0F), 10.0 - Worth.WHISTLE / 10.0) && count("shot") == 1);
            net.minecraft.entity.mob.EndermanEntity ender = mob(EntityType.ENDERMAN, 6.5, 0.5);
            awake(Items.IRON_HELMET, "gaze");
            boolean past = Ways.stared(p, ender);
            awake(Items.IRON_HELMET);
            boolean caught = Ways.stared(p, ender);
            check("gaze: endermen do not feel looked at", () -> !past && caught);
            awake(Items.IRON_HELMET, "breath");
            int air = 0;
            int age = p.age;
            for (int i = 0; i < 150; i++) {
                p.age = age + i;
                air += Ways.breathes(p, 300, 299) == 299 ? 1 : 0;
            }
            p.age = age;
            int used = air;
            check("breath: in a hundred and fifty ticks a hundred of air are gone", () -> used == 100);
            // leggings
            awake(Items.IRON_LEGGINGS, "ladder");
            check("ladder: one climbs faster", () -> near(Ways.climbs(p, 0.2), 0.2 * (1.0 + Worth.LADDER / 100.0)));
            awake(Items.IRON_LEGGINGS, "current");
            check("current: one swims faster", () -> near(Ways.swims(p, 0.02F), 0.02 * (1.0 + Worth.CURRENT / 100.0)));
            awake(Items.IRON_LEGGINGS, "road");
            p.setSprinting(true);
            float tired = Ways.tires(p, 1.0F);
            p.setSprinting(false);
            check("road: running costs less", () -> near(tired, 1.0 - Worth.ROAD / 100.0) && near(Ways.tires(p, 1.0F), 1.0));
            awake(Items.IRON_LEGGINGS, "saddle");
            float onFoot = taken(p.getDamageSources().generic(), 10.0F);
            net.minecraft.entity.passive.PigEntity pig = mob(EntityType.PIG, 0.5, 0.5);
            p.startRiding(pig, true);
            float riding = taken(p.getDamageSources().generic(), 10.0F);
            p.stopRiding();
            check("saddle: less while one rides", () -> near(onFoot, 10.0) && near(riding, 10.0 - Worth.SADDLE / 10.0));
            clean();
            // boots
            well();
            p.teleport(ow, 0.5, y, 0.5, 0.0F, 0.0F);
            awake(Items.IRON_BOOTS, "falls");
            p.handleFallDamage(10.0F, 1.0F, p.getDamageSources().fall());
            float ten = p.getHealth();
            check("falls: ten blocks do no harm, and they are counted", () -> ten == p.getMaxHealth() && count("fallen") == 10);
            p.timeUntilRegen = 0;
            p.handleFallDamage(15.0F, 1.0F, p.getDamageSources().fall());
            check("and fifteen do as much as eight", () -> p.getHealth() < p.getMaxHealth() && p.getHealth() > p.getMaxHealth() - 6.0F);
            well();
            awake(Items.IRON_BOOTS, "ice");
            check("ice: it does not slip", () -> Ways.slips(p, 0.98F) == 0.6F && Ways.slips(p, 0.6F) == 0.6F);
            awake(Items.IRON_BOOTS, "embers");
            check("embers: hot stone does not burn", () -> !p.damage(p.getDamageSources().hotFloor(), 1.0F) && count("embers") == 1);
            awake(Items.IRON_BOOTS, "sands");
            check("sands: soul sand does not hold one", () -> Ways.treads(p));
            lay(0, -1, 0, Blocks.SAND.getDefaultState());
            Ways.follow(p);
        });
        after(12, () -> {
            double fast = p.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED) / p.getAttributeBaseValue(EntityAttributes.GENERIC_MOVEMENT_SPEED);
            check("sands: and one walks faster on it", () -> near(fast, 1.0 + Worth.SANDS / 100.0));
            lay(0, -1, 0, Blocks.GRASS_BLOCK.getDefaultState());
            // fire and poison
            awake(Items.IRON_CHESTPLATE);
            p.setFireTicks(200);
            was = p.getFireTicks();
            n = p.age;
        });
        after(40, () -> {
            float plain = (was - p.getFireTicks()) / (p.age - n);
            p.setFireTicks(200);
            well();
            awake(Items.IRON_CHESTPLATE, "fire");
            p.setFireTicks(200);
            was = plain;
            n = p.age;
        });
        after(40, () -> {
            float now = (200.0F - p.getFireTicks()) / (p.age - n);
            note("fire: it goes out by " + was + " a tick, and then by " + now);
            check("fire: it goes out sooner, and the seconds are counted", () -> now > was + 0.4F && count("burnt") >= 1);
            well();
            awake(Items.IRON_CHESTPLATE, "poison");
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 200, 0));
            int hurts = 0;
            for (int i = 0; i < 10; i++) {
                p.timeUntilRegen = 0;
                p.setHealth(p.getMaxHealth());
                hurts += p.damage(p.getDamageSources().magic(), 1.0F) ? 1 : 0;
            }
            int h = hurts;
            note("poison: of ten bites " + h + " hurt");
            check("poison: every second bite of it is spared", () -> h == 5);
            well();
            // almost dead
            awake(Items.IRON_CHESTPLATE);
            Ways.follow(p);
            p.setHealth(10.0F);
        });
        after(3, () -> p.setHealth(1.5F));
        after(3, () -> {
            check("whoever was all but dead in it, and lives: it has saved them, and remembers where", () -> count("saved") == 1 && mine.get(thing).places.stream().anyMatch(q -> q.what().equals("close")));
            well();
            // wings
            awake(Items.ELYTRA, "wind");
            int gone = 0;
            for (int i = 0; i < 300; i++) {
                gone += 1;
                thing.damage(1, p, q -> {
                });
                if (thing.getDamage() > 400) {
                    thing.setDamage(0);
                }
            }
            int worn = thing.getDamage(), all = gone;
            note("wind: of " + all + " wears " + worn + " told on it");
            check("wind: it wears half as fast", () -> worn > 105 && worn < 195);
            awake(Items.ELYTRA, "wall");
            check("wall: running into something in flight hurts half as much", () -> near(taken(p.getDamageSources().flyIntoWall(), 10.0F), 10.0 - Worth.WALL / 10.0) && count("crashes") == 1);
            awake(Items.ELYTRA, "wingbeat");
            p.teleport(ow, 0.5, y + 40.0, 0.5, 0.0F, 0.0F);
            p.startFallFlying();
            p.setVelocity(Vec3d.ZERO);
            check("wingbeat: once, and then the wings rest", () -> Ways.beats(p) && p.getVelocity().length() > 0.6 && !Ways.beats(p) && Ways.rests(p) > Worth.WINGBEAT * 20 - 5);
            p.stopFallFlying();
            p.teleport(ow, 0.5, y, 0.5, 0.0F, 0.0F);
            well();
        });
    }

    // ---- rods, instruments, and what is for any
    private static void rest(MinecraftServer server) {
        after(5, () -> {
            well();
            awake(Items.FISHING_ROD, "junk");
            FishingBobberEntity bobber = new FishingBobberEntity(p, ow, 0, 0);
            List<ItemStack> all = List.of(new ItemStack(Items.STICK), new ItemStack(Items.COD));
            List<ItemStack> now = Lines.caught(bobber, thing, all);
            note("junk: instead of a stick and a cod " + now);
            check("junk: a fish instead of it, and what else there is stays", () -> now.stream().noneMatch(s -> s.isOf(Items.STICK)) && now.size() >= 2 && now.stream().anyMatch(s -> s.isOf(Items.COD)) && count("junk") == 1);
            awake(Items.FISHING_ROD, "moon");
            int day = Lines.bites(bobber);
            ow.setTimeOfDay(18000L);
            ow.calculateAmbientDarkness();
            int full = Lines.bites(bobber);
            ow.setTimeOfDay(18000L + 24000L * 4);
            int dark = Lines.bites(bobber);
            check("moon: one waits half as long under a full moon, and under no other", () -> day == 0 && full == 1 && dark == 0);
            Lines.caught(bobber, thing, all);
            check("what is caught at night is counted", () -> count("moonlit") == 1);
            ow.setTimeOfDay(6000L);
            ow.calculateAmbientDarkness();
            awake(Items.FISHING_ROD, "rain");
            check("rain: no luck without it", () -> Lines.luck(bobber) == 0.0F);
            bobber.discard();
            // instruments
            awake(ModItems.MOTH_NET, "hand");
            int worn = 0;
            for (int i = 0; i < 300; i++) {
                thing.setDamage(0);
                thing.damage(1, p, q -> {
                });
                worn += thing.getDamage();
            }
            int w = worn;
            note("hand: of 300 wears " + w + " told on it");
            check("hand: it wears half as fast, and every use is counted", () -> w > 105 && w < 195 && count("used") == 300);
            awake(ModItems.MOTH_NET, "rest");
            p.getItemCooldownManager().set(ModItems.MOTH_NET, 40);
            for (int i = 0; i < 40 * (100 - Worth.REST) / 100 - 2; i++) {
                DevDeepDoor.lives(p, false);
            }
            boolean yet = p.getItemCooldownManager().isCoolingDown(ModItems.MOTH_NET);
            for (int i = 0; i < 4; i++) {
                DevDeepDoor.lives(p, false);
            }
            check("rest: it is ready again sooner, and not at once", () -> yet && !p.getItemCooldownManager().isCoolingDown(ModItems.MOTH_NET));
            // the anvil
            awake(Items.IRON_SWORD);
            thing.setDamage(100);
            int[] cost = new int[2];
            for (int k = 0; k < 2; k++) {
                if (k == 1) {
                    awake(Items.IRON_SWORD, "anvil");
                    thing.setDamage(100);
                }
                AnvilScreenHandler anvil = new AnvilScreenHandler(0, p.getInventory(), ScreenHandlerContext.create(ow, p.getBlockPos()));
                anvil.getSlot(0).setStack(thing.copy());
                anvil.getSlot(1).setStack(new ItemStack(Items.IRON_INGOT, 3));
                anvil.updateResult();
                cost[k] = anvil.getLevelCost();
            }
            note("anvil: " + cost[0] + " levels, and then " + cost[1]);
            check("anvil: it asks for half", () -> cost[0] > 1 && cost[1] == (cost[0] + 1) / 2);
            ItemStack plain = new ItemStack(thing.getItem()), dull = thing.copy();
            plain.setDamage(60);
            dull.setDamage(90);
            boolean[] mends = new boolean[4];
            for (int k = 0; k < 2; k++) {
                AnvilScreenHandler anvil = new AnvilScreenHandler(0, p.getInventory(), ScreenHandlerContext.create(ow, p.getBlockPos()));
                anvil.getSlot(0).setStack((k == 0 ? plain : dull).copy());
                anvil.getSlot(1).setStack((k == 0 ? dull : plain).copy());
                anvil.updateResult();
                mends[k] = anvil.getSlot(2).hasStack();
                net.minecraft.screen.GrindstoneScreenHandler stone = new net.minecraft.screen.GrindstoneScreenHandler(0, p.getInventory(), ScreenHandlerContext.create(ow, p.getBlockPos()));
                stone.getSlot(0).setStack((k == 0 ? plain : dull).copy());
                stone.getSlot(1).setStack((k == 0 ? dull : plain).copy());
                mends[2 + k] = stone.getSlot(2).hasStack();
            }
            check("neither anvil nor grindstone uses it up to mend another, and another mends it", () -> !mends[0] && mends[1] && !mends[2] && mends[3]);
            // home
            awake(Items.IRON_SWORD, "home");
            thing.setDamage(50);
            p.setSpawnPoint(ow.getRegistryKey(), new BlockPos(2, y, 2), 0.0F, true, false);
            Ways.follow(p);
            n = Worth.HOME;
            Worth.HOME = 2;
        });
        after(130, () -> {
            Worth.HOME = n;
            note("home: from 50 the wear is down to " + thing.getDamage());
            check("home: near one's own bed it mends by itself", () -> thing.getDamage() < 50 && thing.getDamage() >= 46);
        });
        // ---- whispers
        after(5, () -> {
            clean();
            well();
            awake(Items.IRON_SWORD, "undead", "night", "first");
            p.teleport(ow, 0.5, y, 0.5, 0.0F, 0.0F);
            LivingEntity z = mob(EntityType.HUSK, 0.5, -4.5);
            check("somebody stands behind one", () -> Whispers.behind(p) == z);
            p.setYaw(180.0F);
            p.setHeadYaw(180.0F);
            check("and nobody, once one has turned round", () -> Whispers.behind(p) == null);
            p.setYaw(0.0F);
            p.setHeadYaw(0.0F);
            DevDeepDoor.told(p);
            check("a thing with three memories whispers of it", () -> Whispers.whisper(p, thing, 100000) && DevDeepDoor.told(p).stream().anyMatch(s -> s.contains("whispers to you") || s.contains("шепчет вам")));
            check("and then says nothing for a while", () -> !Whispers.whisper(p, thing, 100010) && !Whispers.whisper(p, thing, 100000 + 400));
            clean();
            thing.setDamage(thing.getMaxDamage() - 5);
            check("it complains when it is worn out", () -> Whispers.whisper(p, thing, 200000));
            thing.setDamage(0);
            Things.place(p, thing, "great");
            check("and it knows a place again", () -> Whispers.whisper(p, thing, 300000) && !Whispers.whisper(p, thing, 300400));
        });
    }

    /** What the dream book has written under the chapter about things. */
    private static String written() {
        java.util.Map<String, net.minecraft.text.Text> notes = new java.util.HashMap<>();
        com.windykindy49.dreamrift.deep.Lost.notes(com.windykindy49.dreamrift.core.DreamerState.of(p), notes);
        return notes.containsKey("deep_things") ? notes.get("deep_things").getString() : "";
    }

    // ---- washed, and lost
    private static void lost(MinecraftServer server) {
        after(5, () -> {
            clean();
            p.getInventory().clear();
            awake(Items.IRON_SWORD, "undead");
            mine.get(thing).lived.put("undead", 77);
            ItemStack lies = thing.copy();
            p.getInventory().clear();
            mine.waits.clear();
            DevDeepDoor.told(p);
            ItemEntity e = new ItemEntity(ow, 6.5, y + 0.5, 6.5, lies);
            ow.spawnEntity(e);
            e.damage(p.getDamageSources().lava(), 100.0F);
            List<String> said = new java.util.ArrayList<>(), heard = new java.util.ArrayList<>();
            DevDeepDoor.sent(p, said, heard);
            check("burnt, it waits somewhere else: one hears it go down, and nobody says where", () -> e.isRemoved() && mine.waits.size() == 1 && Wake.id(mine.waits.get(0)).equals(Wake.id(lies)) && said.isEmpty() && heard.contains("dreamrift:deep.thing_lost"));
            check("but the dream book says which it is and where it waits", () -> written().contains(lies.getName().getString()));
            mine.waits.clear();
            ItemEntity v = new ItemEntity(ow, 6.5, ow.getBottomY() - 70.0, 6.5, lies.copy());
            v.tick();
            check("fallen out of the world as well", () -> mine.waits.size() == 1);
            mine.waits.clear();
            ItemStack box = new ItemStack(Items.SHULKER_BOX);
            NbtCompound slot = lies.writeNbt(new NbtCompound());
            slot.putByte("Slot", (byte)3);
            net.minecraft.nbt.NbtList held = new net.minecraft.nbt.NbtList();
            held.add(slot);
            box.getOrCreateSubNbt("BlockEntityTag").put("Items", held);
            ItemEntity b = new ItemEntity(ow, 6.5, ow.getBottomY() - 70.0, 6.5, box);
            b.tick();
            check("in a box that falls out of the world as well, and the box has it no more", () -> mine.waits.size() == 1 && mine.waits.get(0).isOf(Items.IRON_SWORD) && b.isRemoved() && held.isEmpty());
            mine.waits.clear();
            ItemEntity old = new ItemEntity(ow, 6.5, y + 0.5, 6.5, lies.copy());
            NbtCompound years = old.writeNbt(new NbtCompound());
            years.putShort("Age", (short)5999);
            old.readNbt(years);
            old.tick();
            check("lain about till the game puts it away as well", () -> old.isRemoved() && mine.waits.size() == 1);
            mine.waits.clear();
            // a hopper takes it out of the world in the very tick in which it falls in
            BlockPos hole = new BlockPos(6, y, 6);
            ow.setBlockState(hole, Blocks.HOPPER.getDefaultState());
            ItemEntity into = new ItemEntity(ow, 6.5, y + 1.2, 6.5, lies.copy(), 0.0, -0.9, 0.0);
            into.tick();
            net.minecraft.block.entity.HopperBlockEntity hopper = (net.minecraft.block.entity.HopperBlockEntity)ow.getBlockEntity(hole);
            check("fallen into a hopper it is in the hopper, and nowhere else", () -> into.isRemoved() && Wake.awake(hopper.getStack(0)) && mine.waits.isEmpty());
            hopper.clear();
            ow.setBlockState(hole, Blocks.AIR.getDefaultState());
            mine.waits.clear();
            ItemStack weak = awake(Items.IRON_SWORD, "undead");
            weak.setDamage(weak.getMaxDamage() - 1);
            weak.damage(5, p, q -> {
            });
            check("broken as well, and a quarter of its strength is left", () -> weak.isEmpty() && mine.waits.size() == 1 && mine.waits.get(0).getDamage() == mine.waits.get(0).getMaxDamage() * (100 - Waits.WHOLE) / 100);
            net.minecraft.inventory.CraftingInventory in = new net.minecraft.inventory.CraftingInventory(p.playerScreenHandler, 2, 2);
            in.setStack(0, mine.waits.get(0).copy());
            in.setStack(1, new ItemStack(Items.IRON_SWORD));
            check("it is not taken apart to mend another", () -> !new net.minecraft.recipe.RepairItemRecipe(new net.minecraft.util.Identifier("a"), net.minecraft.recipe.book.CraftingRecipeCategory.MISC).matches(in, ow));
            // down there
            p.getInventory().clear();
            DevDeepDoor.night();
            SleepManager.fallAsleep(p, false);
            Ocean ocean = Ocean.of(p);
            Diver.of(p).newNight(p);
            ServerWorld deep = Deep.world(server);
            spot = Waits.spot(ocean, 0);
            deep.getChunk(spot);
            p.teleport(deep, spot.getX() + 8.5, spot.getY() + 2, spot.getZ() + 0.5, 0.0F, 0.0F);
        });
        DevDeepDoor.there(2);
        until("on the ground of the Twilight it shines for its owner", 100, () -> !p.getWorld().getEntitiesByClass(SparkEntity.class, new Box(spot).expand(4.0), SparkEntity::waits).isEmpty());
        after(1, () -> p.teleport((ServerWorld)p.getWorld(), spot.getX() + 0.5, spot.getY() + 0.2, spot.getZ() + 0.5, 0.0F, 0.0F));
        until("and is taken up", 40, () -> has(Items.IRON_SWORD));
        after(1, () -> {
            check("it waits no longer, and the book says nothing of it", () -> mine.waits.isEmpty() && written().isEmpty());
            // left over night in the water of the fourth layer
            ItemStack s = ItemStack.EMPTY;
            for (int i = 0; i < p.getInventory().size(); i++) {
                s = Wake.awake(p.getInventory().getStack(i)) ? p.getInventory().getStack(i) : s;
            }
            thing = s.copy();
            p.getInventory().clear();
            Ocean ocean = Ocean.of(p);
            ServerWorld deep = (ServerWorld)p.getWorld();
            int[] g = com.windykindy49.dreamrift.deep.DeepField.GLADES[1];
            spot = new BlockPos(ocean.x() + g[0], com.windykindy49.dreamrift.deep.DeepField.GROUND[3] + 1, ocean.z() + g[1]);
            deep.getChunk(spot);
            p.teleport(deep, spot.getX() + 5.5, spot.getY(), spot.getZ() + 0.5, 0.0F, 0.0F);
            ItemEntity e = new ItemEntity(deep, spot.getX() + 0.5, spot.getY() + 0.2, spot.getZ() + 0.5, thing.copy());
            e.setVelocity(Vec3d.ZERO);
            deep.spawnEntity(e);
        });
        DevDeepDoor.there(2);
        after(45, () -> {
            ItemEntity e = p.getWorld().getEntitiesByClass(ItemEntity.class, new Box(spot).expand(4.0), i -> Wake.awake(i.getStack())).stream().findFirst().orElse(null);
            check("left in the water of the Forest it is written on it when", () -> e != null && Wake.soaks(e.getStack()) == Diver.of(p).nights);
            Waits.picked(e, p);
            check("taken up again the same night it remembers all it did", () -> Wake.soaks(e.getStack()) < 0 && Wake.memories(e.getStack()).size() == 1);
        });
        after(45, () -> {
            ItemEntity e = p.getWorld().getEntitiesByClass(ItemEntity.class, new Box(spot).expand(4.0), i -> Wake.awake(i.getStack())).stream().findFirst().orElse(null);
            check("the water does not bear it up: it lies where it was left", () -> e != null && e.isOnGround());
            int had = mine.get(e.getStack()).weight;
            Diver.of(p).newNight(p);
            DevDeepDoor.heard(p);
            Waits.picked(e, p);
            check("one hears the water run off it", () -> DevDeepDoor.heard(p).contains("dreamrift:deep.thing_washed"));
            check("after a night in it, what it remembered is washed out, and what it has lived through is not", () -> Wake.memories(e.getStack()).isEmpty() && mine.get(e.getStack()).memories.isEmpty() && mine.get(e.getStack()).weight == had && Wake.awake(e.getStack()));
            e.discard();
            p.getInventory().clear();
            // the arm of the bell, a friend, whatever else has brought it
            Wake.soaks(awake(Items.IRON_SWORD, "undead"), Diver.of(p).nights - 1);
            Ways.follow(p);
        });
        after(25, () -> {
            check("whoever has brought it, the night in the water counts", () -> Wake.awake(thing) && Wake.memories(p.getMainHandStack()).isEmpty() && Wake.soaks(p.getMainHandStack()) < 0);
            p.getInventory().clear();
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            note("said meanwhile: " + DevDeepDoor.told(p));
        });
    }
}
