package com.windykindy49.dreamrift.quiet;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.until;
import static com.windykindy49.dreamrift.quiet.DevQuiet.in;
import static com.windykindy49.dreamrift.quiet.DevQuiet.note;
import static com.windykindy49.dreamrift.quiet.DevQuiet.ow;
import static com.windykindy49.dreamrift.quiet.DevQuiet.sit;

import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.guard.Muster;
import com.windykindy49.dreamrift.guard.night.NightGuards;
import com.windykindy49.dreamrift.guard.shade.ShadeGuards;
import com.windykindy49.dreamrift.guard.strange.Strange;
import com.windykindy49.dreamrift.guard.watch.Watch;
import com.windykindy49.dreamrift.quiet.block.ChairBlock;
import com.windykindy49.dreamrift.quiet.entity.AlarmEntity;
import com.windykindy49.dreamrift.quiet.entity.CockerelEntity;
import com.windykindy49.dreamrift.quiet.entity.CreakEntity;
import com.windykindy49.dreamrift.quiet.entity.DraughtEntity;
import com.windykindy49.dreamrift.quiet.entity.MothEntity;
import com.windykindy49.dreamrift.quiet.entity.RushCatEntity;
import com.windykindy49.dreamrift.quiet.entity.ShadowEntity;
import com.windykindy49.dreamrift.quiet.entity.SnailEntity;
import com.windykindy49.dreamrift.quiet.entity.ThoughtEntity;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.CatEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.village.VillagerProfession;

/**
 * No check, but a look at how hard it is, and only when asked for by -Ddreamrift.quiet.bot=<nights>: somebody keeps a whole night, with whatever stands about the house, and then has to do with the First Cockerel. They go
 * for whoever is nearest to the bed, need a moment to notice them, miss now and then, and rock the bed when there is nothing else to do. All the nights asked for are kept at the same time, each by somebody of their own.
 *
 * <pre>
 * a night is  who[.guards][.skill][.kit]     several of them with a + between them, and *3 after one for three of its kind
 *   who       child man smith cat candle egg garden, golem warden forge sack cocoon; five and self go on after six for as long as it holds, and have nothing to do with the Cockerel
 *   guards    a letter for each: m moonflower  s spindle  o owl  h helmet with a candle  t pillow thrower  b lullaby box  c cat on duty  w scarecrow  d door to nowhere  r rug  y storyteller;  - for none
 *   skill     low mid high
 *   two       a friend of the same skill sits on a second chair, and does what they can as well
 *   kit       has armour on, thread and carpets in their pockets; without it a sword and the pillow
 * </pre>
 */
final class DevQuietBot {
    private static final int[][] ABOUT = {{6, 6}, {-6, 6}, {6, -6}, {-6, -6}, {0, 8}, {8, 0}, {-8, 0}, {0, -8}, {9, 5}, {-9, 5}, {9, -5}, {-9, -5}};
    private static final String[] SKILLS = {"low", "mid", "high"};
    private static final float[] HITS = {0.5F, 0.75F, 0.95F};
    /** How near the bed they put the sword away and take the pillow, for that makes no noise: whoever knows nothing yet, never. */
    private static final double[] HUSHES = {0.0, 7.0, 12.0};
    private static final List<Night> NIGHTS = new ArrayList<>();
    private static int PLACES;

    private DevQuietBot() {
    }

    static void script(MinecraftServer server, String how) {
        for (String one : how.split("\\+")) {
            String[] times = one.split("\\*");
            for (int k = 0; k < (times.length > 1 ? Integer.parseInt(times[1]) : 1); k++) {
                Night n = new Night(times[0], new BlockPos(4300 + 200 * (PLACES / 6), 150, 600 + 160 * (PLACES % 6)), null);
                PLACES++;
                NIGHTS.add(n);
                if (n.two) {
                    NIGHTS.add(new Night(times[0], n.b, n));
                }
            }
        }
        after(2, () -> {
            DevSelfTest.night();
            DevHark.on = true;
            Duty.EVENING = Duty.EVENING_CRADLE = 80;
            Muster.AT_FIRST = 24;
        });
        for (Night n : NIGHTS) {
            after(1, () -> n.house(server));
            after(2, n::guards);
        }
        // (whoever gets up from a stand takes a moment for it)
        after(60, DevSelfTest::night);
        for (Night n : NIGHTS) {
            // (one after the other: an island is made beside the game, by the clock on the wall, and here the game is in a hurry)
            after(1, () -> sit(n.p, n.chair));
            until("one nods off: " + n.name, 6000, () -> {
                dark();
                NIGHTS.forEach(Night::tick);
                n.waited += in(n.p) ? 1000 : 1;
                return n.waited > 5000 || in(n.p) && n.waited > 3000;
            });
            after(1, n::begins);
        }
        until("till the last of them is over", 60000, () -> {
            dark();
            NIGHTS.forEach(Night::tick);
            return NIGHTS.stream().allMatch(n -> n.over);
        });
        after(1, () -> NIGHTS.stream().filter(n -> n.first == null).forEach(n -> note(n.tells())));
        after(20, () -> { });
    }

    /** It is night for as long as they need. */
    private static void dark() {
        if (ow.getTimeOfDay() % 24000L > 20000L) {
            DevSelfTest.night();
        }
    }

    private static final class Night {
        final String name, who, guards;
        final boolean child, kit, on, two;
        /** Whoever sat down there first; null if that is they. */
        final Night first;
        final int skill;
        final BlockPos b;
        final Map<UUID, Integer> noticed = new HashMap<>();
        final Map<UUID, MobEntity> about = new HashMap<>();
        final Map<String, Integer> came = new TreeMap<>();
        final Map<String, Integer> hurts = new TreeMap<>(), takes = new TreeMap<>();
        float health = 20.0F, depth = 100.0F, lowest = 100.0F;
        final StringBuilder told = new StringBuilder();
        BlockPos chair;
        ServerPlayerEntity p;
        Duty duty;
        int waited, blow, hour = -1, falls, byHand, byGuards, all, six = -1, crows, since, dodges;
        float least = 1.0F;
        boolean there = true, over, won, threw, thread;
        byte state = -1;

        Night(String name, BlockPos b, Night first) {
            this.name = name;
            this.first = first;
            this.b = b;
            String[] part = name.split("\\.");
            this.who = part[0];
            String g = "";
            int s = 1;
            boolean k = false, t = false;
            for (int n = 1; n < part.length; n++) {
                int is = List.of(SKILLS).indexOf(part[n]);
                if (is >= 0) {
                    s = is;
                } else if (part[n].equals("kit")) {
                    k = true;
                } else if (part[n].equals("two")) {
                    t = true;
                } else {
                    g = part[n].replace("-", "");
                }
            }
            this.guards = g;
            this.skill = s;
            this.kit = k;
            this.two = t;
            this.child = this.who.equals("child");
            this.on = this.who.equals("self") || this.who.equals("five");
        }

        // -------------------------------------------------------------------------------------------- the house

        void house(MinecraftServer server) {
            if (first != null) {
                chair = first.chair.south();
                p = DevQuiet.guest(server, "Bot" + NIGHTS.indexOf(this), b);
                DevQuietGuards.peace(p);
                ow.setBlockState(chair, ow.getBlockState(first.chair));
                ((ChairBlock.Kept)ow.getBlockEntity(chair)).owner = p.getUuid();
                Quiet.data(DreamerState.of(p)).putInt(Quiet.CRADLES, 1);
                return;
            }
            DevHouses.hold(ow, b, true);
            DevHouses.land(ow, b, 33);
            boolean candle = who.equals("candle"), egg = who.equals("egg"), garden = who.equals("garden"), more = who.matches("golem|warden|forge|sack|cocoon");
            if (!garden) {
                DevHouses.room(ow, b, true);
            }
            if (more) {
                chair = b.add(1, 0, -2);
            } else if (candle || egg) {
                // (what one watches stands where the bed would stand)
                ow.setBlockState(b.add(-1, 0, -2), candle ? Blocks.CANDLE.getDefaultState().with(Properties.LIT, true) : QuietThings.EGG.getDefaultState());
                chair = b.add(1, 0, -2);
                if (egg) {
                    ow.setBlockState(b.add(-2, 0, -2), Blocks.LANTERN.getDefaultState());
                }
            } else if (garden) {
                for (int x = -2; x <= 2; x++) {
                    for (int z = -1; z <= 2; z++) {
                        BlockPos q = b.add(x, 0, z);
                        ow.setBlockState(q.down(), z == 1 ? Blocks.WATER.getDefaultState() : Blocks.FARMLAND.getDefaultState().with(net.minecraft.block.FarmlandBlock.MOISTURE, 7));
                        if (z != 1) {
                            ow.setBlockState(q, Blocks.WHEAT.getDefaultState().with(net.minecraft.block.CropBlock.AGE, 4), 2);
                        }
                    }
                }
                chair = b.add(0, 0, -3);
            } else if (who.equals("cat")) {
                ow.setBlockState(b.add(-1, 0, -2), Blocks.RED_WOOL.getDefaultState());
                DevHouses.cat(ow, b.add(-1, 1, -2));
                chair = b.add(1, 0, -2);
            } else {
                chair = DevHouses.bed(ow, b.add(-1, 0, -2));
            }
            p = DevQuiet.guest(server, "Bot" + NIGHTS.indexOf(this), b);
            DevQuietGuards.peace(p);
            ow.setBlockState(chair, QuietThings.CHAIR.getDefaultState().with(ChairBlock.FACING, garden ? Direction.SOUTH : Direction.WEST));
            ((ChairBlock.Kept)ow.getBlockEntity(chair)).owner = p.getUuid();
            Quiet.data(DreamerState.of(p)).putInt(Quiet.CRADLES, 1);
            if (more || on) {
                DreamerState.of(p).bump(com.windykindy49.dreamrift.item.MidnightItems.WINS, 1);
                DreamerState.of(p).bump(com.windykindy49.dreamrift.plane.Nest.WINS, 1);
                DreamerState.of(p).bump(Quiet.WATCHES, Quiet.OLD_HAND);
            }
            if (more) {
                this.second(b.add(-1, 0, -2));
            } else if (who.equals("self")) {
                p.setSpawnPoint(ow.getRegistryKey(), b.add(-1, 0, -2), 0.0F, true, false);
            } else if (child || who.equals("man") || who.equals("smith") || who.equals("five")) {
                DevHouses.sleeper(ow, b.add(-1, 0, -2), child, who.equals("smith") ? VillagerProfession.TOOLSMITH : VillagerProfession.FARMER);
            }
        }

        /** What is watched over in the second part. */
        private void second(BlockPos at) {
            if (who.equals("golem")) {
                net.minecraft.entity.passive.IronGolemEntity g = net.minecraft.entity.EntityType.IRON_GOLEM.create(ow);
                g.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0.0F, 0.0F);
                ow.spawnEntity(g);
                g.setOnGround(true);
            } else if (who.equals("sack")) {
                com.windykindy49.dreamrift.entity.SandmanEntity m = com.windykindy49.dreamrift.registry.ModEntities.SANDMAN.create(ow);
                m.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0.0F, 0.0F);
                ow.spawnEntity(m);
                m.setOnGround(true);
            } else if (who.equals("warden")) {
                ow.setBlockState(at, Blocks.SCULK_SHRIEKER.getDefaultState().with(net.minecraft.block.SculkShriekerBlock.CAN_SUMMON, true));
            } else if (who.equals("cocoon")) {
                ow.setBlockState(at, QuietMore.COCOON.getDefaultState());
            } else {
                ow.setBlockState(at, com.windykindy49.dreamrift.registry.ModBlocks.ONIRIC_FORGE.getDefaultState());
                com.windykindy49.dreamrift.forge.ForgeBlock.Entity f = (com.windykindy49.dreamrift.forge.ForgeBlock.Entity)ow.getBlockEntity(at);
                f.owner = p.getUuid();
                ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
                com.windykindy49.dreamrift.forge.Forge.open(sword, 1);
                com.windykindy49.dreamrift.forge.Forge.Combo easy = com.windykindy49.dreamrift.forge.Forge.combos().stream().filter(c -> !c.big() && c.essence().isEmpty() && c.vial() == 0 && c.catalysts().size() == 1
                    && com.windykindy49.dreamrift.forge.Forge.fits(c.target(), sword)).findFirst().orElseThrow();
                f.setStack(com.windykindy49.dreamrift.forge.ForgeBlock.THING, sword);
                f.setStack(com.windykindy49.dreamrift.forge.ForgeBlock.CRYSTAL, new ItemStack(com.windykindy49.dreamrift.registry.ModItems.MATURE_ONIRITE));
                f.setStack(com.windykindy49.dreamrift.forge.ForgeBlock.FIRST, easy.catalysts().get(0).getMatchingStacks()[0].copyWithCount(1));
            }
        }

        /** Whoever stands about the house stands there on the island as well. */
        void guards() {
            for (int n = 0; first == null && n < guards.length(); n++) {
                BlockPos at = b.add(ABOUT[n % ABOUT.length][0], 0, ABOUT[n % ABOUT.length][1]);
                Item what = switch (guards.charAt(n)) {
                    case 'm' -> NightGuards.MOONFLOWER_ITEM;
                    case 's' -> NightGuards.SPINDLE_ITEM;
                    case 'o' -> Watch.STONE_OWL_ITEM;
                    case 't' -> QuietThings.THROWER_ITEM;
                    case 'b' -> QuietThings.SINGER_ITEM;
                    case 'c' -> QuietThings.CAT_POST_ITEM;
                    case 'w' -> Strange.SCARECROW_ITEM;
                    case 'd' -> Strange.NOWHERE_DOOR_ITEM;
                    case 'r' -> Strange.HUNGRY_RUG_ITEM;
                    case 'y' -> ShadeGuards.STORYTELLER_ITEM;
                    default -> null;
                };
                if (what == null) {
                    DevQuietGuards.lights(p, ow, DevQuietGuards.stand(ow, at));
                    continue;
                }
                if (!DevQuietGuards.sets(p, ow, what, at)) {
                    note("BOT " + name + ": " + what + " would not be set down at " + at.subtract(b));
                }
                switch (guards.charAt(n)) {
                    case 's' -> {
                        for (int k = 0; k < 4; k++) {
                            DevQuietGuards.clicks(p, ow, new ItemStack(ModItems.DREAM_THREAD, 4), at, false);
                        }
                    }
                    case 'b' -> DevQuietGuards.clicks(p, ow, ItemStack.EMPTY, at, false);
                    case 'c' -> {
                        CatEntity cat = EntityType.CAT.create(ow);
                        cat.refreshPositionAndAngles(at.getX() + 0.5, at.getY() + 0.3, at.getZ() - 0.8, 0.0F, 0.0F);
                        cat.setOwner(p);
                        ow.spawnEntity(cat);
                        DevQuietGuards.clicks(p, ow, ItemStack.EMPTY, at, false);
                    }
                    case 'y' -> {
                        p.interactionManager.changeGameMode(net.minecraft.world.GameMode.CREATIVE);
                        DevQuietGuards.clicks(p, ow, DevQuietGuards.book(), at, false);
                        p.interactionManager.changeGameMode(net.minecraft.world.GameMode.SURVIVAL);
                    }
                    default -> { }
                }
            }
            p.getInventory().clear();
            if (kit) {
                p.equipStack(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
                p.equipStack(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
                p.equipStack(EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS));
                p.equipStack(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));
            }
            note("BOT " + name + ": " + Muster.of(ow.getServer(), p.getUuid()) + " guards about the house");
            p.teleport(ow, b.getX() + 0.5, b.getY(), b.getZ() + 0.5, 0.0F, 0.0F);
        }

        void begins() {
            duty = Duty.of(p.getUuid());
            if (duty == null || !in(p)) {
                note("BOT " + name + ": nobody nods off there; " + (duty == null ? "no watch" : "phase " + duty.phase) + ", sits " + p.hasVehicle() + ", asleep there " + ow.getEntitiesByClass(net.minecraft.entity.passive.VillagerEntity.class, new net.minecraft.util.math.Box(b).expand(6.0), net.minecraft.entity.passive.VillagerEntity::isSleeping).size());
                over = true;
                return;
            }
            p.stopRiding();
        }

        // -------------------------------------------------------------------------------------------- the night

        void tick() {
            if (over || duty == null) {
                return;
            }
            if (duty.phase != Duty.RUNS) {
                over = true;
                won = duty.well;
                if (six < 0 && won) {
                    six = Math.round(duty.ward.left() * 100.0F);
                }
                return;
            }
            if (on) {
                if (!duty.won && duty.ticks >= duty.start(duty.hours) - 2) {
                    duty.dawns();
                }
                if (duty.cock != null) {
                    // (he is another matter)
                    duty.cock.discard();
                }
                if (duty.asksNow() && in(p)) {
                    // (yes, and yes, and yes)
                    com.windykindy49.dreamrift.quiet.entity.SeatEntity seat = com.windykindy49.dreamrift.quiet.entity.SeatEntity.at(duty.world, duty.island.dreamt(chair), 0.0F);
                    seat.spent = true;
                    p.startRiding(seat, true);
                    return;
                }
                if (p.hasVehicle() && in(p)) {
                    p.stopRiding();
                }
            }
            // (nobody else sees to it that their wounds close and that they feel what they have on)
            p.playerTick();
            // (struck down they are on their chair for ten seconds, and nod off again)
            boolean now = in(p);
            if (now) {
                if (!there) {
                    p.stopRiding();
                }
                if (duty.cock != null && !on) {
                    six();
                } else {
                    plays();
                }
            } else if (there) {
                falls++;
            }
            if (now) {
                net.minecraft.entity.damage.DamageSource by = p.getRecentDamageSource();
                if (p.getHealth() < health - 0.01F && by != null) {
                    hurts.merge(by.getAttacker() == null ? by.getName() : by.getAttacker().getClass().getSimpleName().replace("Entity", ""), Math.round((health - p.getHealth()) * 10.0F), Integer::sum);
                }
                health = p.getHealth();
            } else {
                health = 20.0F;
            }
            there = now;
            least = Math.min(least, duty.ward.left());
            float left = duty.ward.left() * 100.0F;
            if (left < depth - 0.001F) {
                // (whoever is by the bed is held to be the one; a loud noise is that of whoever rings)
                List<MobEntity> by = new ArrayList<>();
                for (MobEntity e : duty.foes.values()) {
                    if (e instanceof AlarmEntity a && a.state() == AlarmEntity.RINGING || e instanceof com.windykindy49.dreamrift.guard.Comer c && c.there()) {
                        by.add(e);
                    }
                }
                if (by.stream().anyMatch(e -> e instanceof AlarmEntity)) {
                    by.removeIf(e -> !(e instanceof AlarmEntity));
                }
                for (MobEntity e : by) {
                    takes.merge(e.getClass().getSimpleName().replace("Entity", ""), Math.round((depth - left) * 100.0F / by.size()), Integer::sum);
                }
                if (by.isEmpty()) {
                    takes.merge(duty.cock != null ? "Cockerel" : now ? "noise" : "nobody there", Math.round((depth - left) * 100.0F), Integer::sum);
                }
            }
            depth = left;
            lowest = Math.min(lowest, left);
            if (duty.hour() != hour) {
                hour = duty.hour();
                told.append(hour == 0 ? " " : " (" + Math.round(lowest) + ") ").append(hour).append('=').append(Math.round(duty.ward.left() * 100.0F));
                lowest = 100.0F;
            }
            if (duty.cock != null) {
                if (six < 0) {
                    six = Math.round(duty.ward.left() * 100.0F);
                }
                crows = duty.cock.crowed();
            }
            for (MobEntity e : duty.foes.values()) {
                if (about.put(e.getUuid(), e) == null) {
                    all++;
                    came.merge(e.getClass().getSimpleName().replace("Entity", ""), 1, Integer::sum);
                }
            }
            about.values().removeIf(e -> {
                if (e.isAlive() && !e.isRemoved()) {
                    return false;
                }
                net.minecraft.entity.damage.DamageSource by = e.getRecentDamageSource();
                if (by != null && by.getAttacker() == p || e.getLastAttacker() == p) {
                    byHand++;
                } else {
                    byGuards++;
                }
                return true;
            });
        }

        String tells() {
            return "BOT " + name + ": " + (on ? "till " + duty.lasted() + " hours, " + duty.more + " more" : won ? "KEPT" : six >= 0 ? "LOST to the cockerel" : "LOST at " + hour) + ", at six " + (six < 0 ? "-" : six) + ", least " + Math.round(least * 100.0F) + ", crows " + crows + ", struck down " + falls
                + ", came " + all + " (by hand " + byHand + ", otherwise " + byGuards + ") " + came + ", by the hour" + told + ", hurts (tenths) " + hurts + ", takes (hundredths) " + takes + ", heard " + DevHark.of(duty);
        }

        private void walks(Vec3d to, double near) {
            Vec3d here = p.getPos(), off = new Vec3d(to.x - here.x, 0.0, to.z - here.z);
            double far = off.length();
            Vec3d on = far > near ? here.add(off.multiply(Math.min(0.22, far - near) / far)) : here;
            // (they go in and out by the door, as people do: here they are through a wall in one step, and not in it)
            for (double more = 0.25; far > near && more < 2.6 && walled(on); more += 0.25) {
                on = here.add(off.multiply(more / far));
            }
            float yaw = (float)(MathHelper.atan2(to.z - on.z, to.x - on.x) * 57.2957795) - 90.0F;
            p.refreshPositionAndAngles(on.x, duty.island.here.getY(), on.z, yaw, 10.0F);
            p.setVelocity(Vec3d.ZERO);
        }

        private boolean walled(Vec3d at) {
            for (double x = -0.3; x <= 0.3; x += 0.6) {
                for (double z = -0.3; z <= 0.3; z += 0.6) {
                    for (int y = 0; y < 2; y++) {
                        BlockPos q = BlockPos.ofFloored(at.x + x, duty.island.here.getY() + y, at.z + z);
                        if (duty.world.getBlockState(q).shouldSuffocate(duty.world, q)) {
                            return true;
                        }
                    }
                }
            }
            return false;
        }

        /** Whether something lies about that has been carried off: then they are on their way to it, or with it on their way back. */
        private boolean fetches() {
            for (net.minecraft.entity.ItemEntity e : duty.world.getEntitiesByClass(net.minecraft.entity.ItemEntity.class, new net.minecraft.util.math.Box(duty.island.here).expand(16.0), e -> e.getStack().isOf(QuietMore.EMBER) || e.getStack().isOf(QuietMore.SPOONFUL))) {
                if (e.getPos().subtract(p.getPos()).horizontalLength() < 1.2) {
                    p.getInventory().insertStack(e.getStack().copy());
                    e.discard();
                } else {
                    walks(e.getPos(), 0.2);
                }
                return true;
            }
            return false;
        }

        private void plays() {
            if (duty.ward.up()) {
                // (where they are, and not a step)
                return;
            }
            Vec3d head = duty.head();
            MobEntity who = null;
            double least = 1.0E9;
            for (MobEntity e : duty.foes.values()) {
                double far = e.getPos().distanceTo(head);
                if (!e.isAlive() || far > 11.0) {
                    continue;
                }
                int seen = noticed.merge(e.getUuid(), 1, Integer::sum);
                // (what cannot be seen takes longer to find)
                if (seen < (e instanceof CreakEntity c && !c.seen() ? 90 : 14)) {
                    continue;
                }
                double score = far + 0.4 * e.getPos().distanceTo(p.getPos()) - (e instanceof NightComer && e instanceof com.windykindy49.dreamrift.guard.Comer c && c.there() ? 7.0 : 0.0) + (e instanceof RushCatEntity ? 20.0 : 0.0)
                    - (e instanceof com.windykindy49.dreamrift.quiet.entity.ThiefEntity t && t.laden() ? 6.0 : 0.0);
                if (score < least) {
                    least = score;
                    who = e;
                }
            }
            if (who == null && fetches()) {
                return;
            }
            walks(who != null ? who.getPos() : head.add(1.3, 0.0, 0.6), who == null ? 0.2 : 1.8);
            blow--;
            if (who == null) {
                p.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
                if (p.getPos().subtract(head.add(1.3, 0.0, 0.6)).horizontalLength() <= 0.4 && duty.ticks % 5 == 0) {
                    duty.tends(p);
                }
                return;
            }
            if (who.getPos().distanceTo(p.getPos()) > 3.2 || blow > 0) {
                if (who instanceof ShadowEntity) {
                    p.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.TORCH));
                }
                return;
            }
            boolean hits = p.getRandom().nextFloat() < HITS[skill];
            if (who instanceof ShadowEntity) {
                p.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.TORCH));
            } else if (who instanceof ThoughtEntity t) {
                p.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
                t.interactMob(p, Hand.MAIN_HAND);
                blow = 4;
            } else if (who instanceof RushCatEntity cat) {
                cat.interactMob(p, Hand.MAIN_HAND);
                blow = 16;
            } else if (child || who.getPos().distanceTo(head) < HUSHES[skill] || who instanceof DraughtEntity || who instanceof AlarmEntity || who instanceof MothEntity m && m.state() != MothEntity.LIES || who instanceof SnailEntity n && n.state() != SnailEntity.LIES || who instanceof com.windykindy49.dreamrift.quiet.entity.MagpieEntity) {
                p.setStackInHand(Hand.MAIN_HAND, new ItemStack(QuietThings.PILLOW));
                if (who instanceof AlarmEntity a && a.state() == AlarmEntity.OVER) {
                    a.interactMob(p, Hand.MAIN_HAND);
                } else if (hits) {
                    PillowItem.lands(p.getServerWorld(), p, p, who, who.getPos().subtract(p.getPos()).multiply(1.0, 0.0, 1.0).normalize(), 1.0F);
                }
                blow = 13;
            } else {
                p.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
                if (hits) {
                    who.damage(p.getDamageSources().playerAttack(p), 6.0F);
                }
                blow = 13;
            }
        }

        // -------------------------------------------------------------------------------------------- and the Cockerel

        private void six() {
            CockerelEntity c = duty.cock;
            blow--;
            since++;
            if (c.state() != state) {
                state = c.state();
                since = 0;
                if (state == CockerelEntity.BREATHES) {
                    threw = thread = false;
                }
                // (whoever knows him steps aside when his neck goes back, or his foot goes up)
                dodges = (state == CockerelEntity.PECKS || state == CockerelEntity.STOMPS) && p.getRandom().nextFloat() < HITS[skill] * 0.6F ? 1 : 0;
            }
            Vec3d off = p.getPos().subtract(c.getPos()).multiply(1.0, 0.0, 1.0);
            off = off.length() < 0.5 ? new Vec3d(1.0, 0.0, 0.0) : off.normalize();
            switch (state) {
                case CockerelEntity.COMES, CockerelEntity.PERCHES, CockerelEntity.FLIES -> walks(c.getPos().add(off.multiply(9.0)), 0.5);
                case CockerelEntity.BREATHES, CockerelEntity.CROWS -> {
                    walks(c.getPos().add(off.multiply(9.0)), 0.5);
                    if (!c.crowing()) {
                        return;
                    }
                    if (thread) {
                        c.pulls(p);
                    } else if (since > 24 && blow <= 0) {
                        // a pillow first; and if he has learnt about that, a thread, for whoever has one
                        if (kit && (threw || crows > 0 && p.getRandom().nextBoolean())) {
                            thread = p.getRandom().nextFloat() < HITS[skill] && c.noose(p);
                            blow = 20;
                        } else {
                            if (p.getRandom().nextFloat() < HITS[skill] * 0.8F) {
                                c.stuff(p, c.beak());
                            }
                            threw = true;
                            blow = 44;
                        }
                    }
                }
                case CockerelEntity.LIES, CockerelEntity.RISES, CockerelEntity.STANDS, CockerelEntity.PECKS, CockerelEntity.STOMPS, CockerelEntity.FLAPS -> {
                    if (dodges > 0 && since > 8) {
                        walks(c.getPos().add(off.multiply(8.0)), 0.5);
                        return;
                    }
                    walks(c.getPos(), 2.2);
                    if (blow <= 0 && p.getPos().subtract(c.getPos()).horizontalLength() < 3.6) {
                        p.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
                        if (p.getRandom().nextFloat() < HITS[skill]) {
                            c.timeUntilRegen = 0;
                            c.damage(p.getDamageSources().playerAttack(p), 6.0F);
                        }
                        blow = 13;
                    }
                }
                default -> { }
            }
        }
    }
}
