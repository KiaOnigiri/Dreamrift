package com.windykindy49.dreamrift;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.countItem;
import static com.windykindy49.dreamrift.DevSelfTest.d;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Figures;
import com.windykindy49.dreamrift.core.Healing;
import com.windykindy49.dreamrift.core.Invasion;
import com.windykindy49.dreamrift.core.Nightmares;
import com.windykindy49.dreamrift.core.Rules;
import com.windykindy49.dreamrift.core.Seepage;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.core.Stars;
import com.windykindy49.dreamrift.entity.BottleEntity;
import com.windykindy49.dreamrift.entity.WanderingNightmareEntity;
import com.windykindy49.dreamrift.item.LetterBottleItem;
import com.windykindy49.dreamrift.plane.Bottles;
import com.windykindy49.dreamrift.plane.Nights;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.plane.PlaneField;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.List;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * The checks of the invasion of nightmares and of the letters in bottles: what is counted and for how much, when the Great Nightmare
 * is abroad and where it stands, what harms it, how it is left and found again, who has a share of it and when; and a letter written,
 * let go, carried by the stream, taken back, read by another, forgotten after the third, and the notes of the dreamers before.
 */
final class DevSelfTest5l {
    private static ServerPlayerEntity p, q, r;
    private static ServerWorld ow, plane;
    private static int Y, level;
    private static BlockPos home, bank;
    private static WanderingNightmareEntity beast;
    private static BottleEntity bottle;
    private static VillagerEntity villager;
    private static Vec3d was;
    private static boolean ok, stood;
    private static int starsBefore;
    private static float left;

    private DevSelfTest5l() {
    }

    private static void force(double x, double z, int rad, boolean on) {
        int cx = MathHelper.floor(x) >> 4, cz = MathHelper.floor(z) >> 4;
        for (int dz = -rad; dz <= rad; dz++) {
            for (int dx = -rad; dx <= rad; dx++) {
                plane.setChunkForced(cx + dx, cz + dz, on);
                if (on) {
                    plane.getChunk(cx + dx, cz + dz);
                }
            }
        }
    }

    private static NbtCompound state(MinecraftServer server) {
        return DreamerState.of(server).invasion;
    }

    private static boolean fighter(MinecraftServer server, ServerPlayerEntity who) {
        for (NbtElement e : state(server).getList("fighters", NbtElement.STRING_TYPE)) {
            if (e.asString().equals(who.getUuid().toString())) {
                return true;
            }
        }
        return false;
    }

    private static int count(ServerPlayerEntity who, net.minecraft.item.Item item) {
        int n = 0;
        for (int i = 0; i < who.getInventory().size(); i++) {
            ItemStack s = who.getInventory().getStack(i);
            n += s.isOf(item) ? s.getCount() : 0;
        }
        return n;
    }

    private static int written(ServerPlayerEntity who) {
        int n = 0;
        for (int i = 0; i < who.getInventory().size(); i++) {
            ItemStack s = who.getInventory().getStack(i);
            n += s.isOf(ModItems.LETTER_BOTTLE) && LetterBottleItem.written(s) ? s.getCount() : 0;
        }
        return n;
    }

    private static List<BottleEntity> bottles() {
        return plane.getEntitiesByClass(BottleEntity.class, new Box(bank).expand(120.0, 40.0, 120.0), b -> !b.isRemoved());
    }

    private static void stand(ServerPlayerEntity who, double x, double z) {
        who.teleport(plane, x, com.windykindy49.dreamrift.plane.PlaneField.level(net.minecraft.util.math.MathHelper.floor(x), net.minecraft.util.math.MathHelper.floor(z)) + 1.0, z, 0.0F, 0.0F);
        who.setOnGround(true);
    }

    /**
     * A spot of stream this far from a spot, to stand a dreamer on: one who hung in the air beside a stream could not be come at, and
     * would draw whatever hunts them off the edge. The spot due east at that distance if no stream lies at it anywhere round.
     */
    /** Where the hunt stands: the great one, how long it has hunted since it last called, and every lesser nightmare within a hundred blocks of it. */
    /** The most of its pack that were seen about the Great Nightmare at once. */
    private static int called;

    private static List<WanderingNightmareEntity> pack() {
        return plane.getEntitiesByClass(WanderingNightmareEntity.class, beast.getBoundingBox().expand(30.0), w -> !w.isGreat());
    }

    private static String hunt() {
        StringBuilder out = new StringBuilder();
        int call = -1;
        try {
            java.lang.reflect.Field f = WanderingNightmareEntity.class.getDeclaredField("call");
            f.setAccessible(true);
            call = f.getInt(beast);
        } catch (ReflectiveOperationException e) {
            // told as -1
        }
        out.append(String.format("great at (%.1f, %.1f, %.1f) removed %s target %s call %d, dreamer at (%.1f, %.1f, %.1f) hp %.1f;", beast.getX(), beast.getY(), beast.getZ(), beast.isRemoved(),
            beast.getTarget() == null ? null : beast.getTarget().getName().getString(), call, p.getX(), p.getY(), p.getZ(), p.getHealth()));
        net.minecraft.entity.ai.pathing.Path now = beast.getNavigation().getCurrentPath(), fresh = beast.isRemoved() ? null : beast.getNavigation().findPathTo(p, 0);
        out.append(String.format(" idle %s, path %s, a fresh path %s, speed %.3f, velocity %s, noAI %s, box %s, on ground %s, stream under it %s;", beast.getNavigation().isIdle(),
            now == null ? null : now.getLength() + " nodes at " + now.getCurrentNodeIndex() + " to " + now.getTarget() + " reaches " + now.reachesTarget(),
            fresh == null ? null : fresh.getLength() + " nodes to " + fresh.getTarget() + " reaches " + fresh.reachesTarget() + (fresh.getLength() > 0 ? " first " + fresh.getNode(0).getBlockPos().toShortString() + " last " + fresh.getEnd().getBlockPos().toShortString() : ""),
            beast.getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MOVEMENT_SPEED), beast.getVelocity(), beast.isAiDisabled(), beast.getBoundingBox(), beast.isOnGround(),
            PlaneField.stream(beast.getBlockX(), beast.getBlockZ())));
        StringBuilder ground = new StringBuilder();
        for (int dz = -3; dz <= 3; dz++) {
            for (int dx = -3; dx <= 3; dx++) {
                ground.append(PlaneField.stream(beast.getBlockX() + dx, beast.getBlockZ() + dz) ? '~' : PlaneField.firm(beast.getBlockX() + dx, beast.getBlockZ() + dz) ? '#' : '.');
            }
            ground.append('/');
        }
        out.append(" ground about it ").append(ground).append(';');
        for (WanderingNightmareEntity w : plane.getEntitiesByClass(WanderingNightmareEntity.class, beast.getBoundingBox().expand(100.0), w -> !w.isGreat())) {
            out.append(String.format(" lesser at (%.1f, %.1f, %.1f) alive %s hp %.1f;", w.getX(), w.getY(), w.getZ(), w.isAlive(), w.getHealth()));
        }
        return out.toString();
    }

    private static double[] streamAbout(double x, double z, double far) {
        for (int turn = 0; turn < 48; turn++) {
            double tx = x + Math.cos(turn * Math.PI / 24.0) * far, tz = z + Math.sin(turn * Math.PI / 24.0) * far;
            if (PlaneField.stream(net.minecraft.util.math.MathHelper.floor(tx), net.minecraft.util.math.MathHelper.floor(tz))) {
                return new double[]{tx, tz};
            }
        }
        return new double[]{x + far, z};
    }

    static void script(MinecraftServer server) {
        final NbtList[] put = new NbtList[1];
        after(5, () -> {
            p = DevSelfTest.p;
            ow = DevSelfTest.ow;
            Y = DevSelfTest.Y;
            home = DevSelfTest.home;
            level = PlaneField.LEVEL;
            plane = Plane.world(server);
            if (SleepManager.isAsleep(p)) {
                SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            p.clearStatusEffects();
            DevSelfTest.day();
            Rules.set(Rules.Mode.WAR);
            Nights.forced = 0;
            Nightmares.quiet = true;
            Dreamer d = d();
            d.badDream = false;
            d.nightmare = "";
            d.memory = new NbtCompound();
            d.counters.remove("great_nightmares");
            d.counters.remove("bottles_sent");
            d.counters.remove("bottles_read");
            d.counters.remove("letters_read");
            d.known.removeIf(k -> k.startsWith("starred.") || k.startsWith("letter.old.") || k.equals("entry.invasion") || k.equals("entry.bottles"));
            put[0] = p.getInventory().writeNbt(new NbtList());
            p.getInventory().clear();
            DreamerState.of(server).invasion = new NbtCompound();
            DreamerState.of(server).bottles = new NbtCompound();
            Invasion.paused = false;
            Invasion.enabled = true;

            // ---- what is written down
            check("the book has pages for the invasion and for the letters in bottles", Sonnik.ENTRIES.contains("invasion") && Sonnik.ENTRIES.contains("bottles"));
            check("a bottle for a letter is made on the workbench", server.getRecipeManager().get(Dreamrift.id("letter_bottle")).isPresent());

            // ---- the count
            villager = EntityType.VILLAGER.create(ow);
            villager.refreshPositionAndAngles(home.getX() + 4.5, Y, home.getZ() + 0.5, 0.0F, 0.0F);
            villager.setAiDisabled(true);
            ow.spawnEntity(villager);
            Healing.trouble(villager, Healing.fitting(villager));
            int one = Invasion.unsolved(server);
            Healing.trouble(villager, Healing.fitting(villager));
            int still = Invasion.unsolved(server);
            Seepage.onNightmare(p, d, false);
            int four = Invasion.unsolved(server);
            Seepage.onNightmare(p, d, true);
            int back = Invasion.unsolved(server);
            Invasion.shrink(server, 5);
            int none = Invasion.unsolved(server);
            check("a sleeper whose dream turns bad is counted once, for one; a nightmare of one's own left unsolved for three; solved, it takes three off; the count does not go below nothing",
                one == 1 && still == 1 && four == 4 && back == 1 && none == 0 && Invasion.AT == 12 && Invasion.OWN == 3);
            Healing.calm(villager);
            villager.discard();
            // a server that has turned invasions off counts nothing, and remembers that it has
            Invasion.enabled = false;
            Invasion.grow(server, 5);
            int off = Invasion.unsolved(server);
            Rules.save();
            Invasion.enabled = true;
            Rules.load();
            boolean kept = !Invasion.enabled;
            Invasion.enabled = true;
            Rules.save();
            Rules.load();
            check("with invasions turned off nothing is counted, and the choice is kept in the config of the server", off == 0 && kept && Invasion.enabled);
            // the dreams of a dream are whole while nothing is abroad
            int taken = 0;
            for (int i = 0; i < 10; i++) {
                taken += Invasion.takes(server, i) ? 1 : 0;
            }
            check("while no Great Nightmare is abroad no dream is missing from a dream", taken == 0 && !Invasion.abroad(server));

            // ---- out onto the plane
            p.teleport(ow, home.getX() + 0.5, Y, home.getZ() + 0.5, 0.0F, 0.0F);
            SleepManager.fallAsleep(p, false);
        });
        after(30, () -> Plane.enter(p, d()));
        after(70, () -> {
            ok = SleepManager.isDreaming(p) && Plane.is(p.getWorld());
            check("the dreamer is out on the plane", ok);
            if (!ok) {
                return;
            }
            bank = PlaneField.nearestStream(p.getBlockX(), p.getBlockZ(), 64);
            ok = bank != null;
            check("there is a stream by the dreamer's rift", ok);
            if (!ok) {
                return;
            }
            force(bank.getX(), bank.getZ(), 7, true);
            stand(p, bank.getX() + 0.5, bank.getZ() + 0.5);
            // ---- the count comes to twelve
            Invasion.grow(server, Invasion.AT - 1);
            starsBefore = Stars.stars(d());
        });
        after(50, () -> {
            if (!ok) {
                return;
            }
            boolean notYet = !Invasion.abroad(server) && Invasion.great() == null;
            Invasion.grow(server, 1);
            stood = notYet;
        });
        after(170, () -> {
            if (!ok) {
                return;
            }
            beast = Invasion.great();
            check("at eleven nothing happens; at twelve a Great Nightmare is abroad", stood && Invasion.abroad(server) && Invasion.health(server) == Invasion.HEALTH);
            ok = beast != null;
            check("it stands on the plane when a walker is near enough to see it", ok);
            if (!ok) {
                return;
            }
            double far = Math.sqrt(beast.squaredDistanceTo(p));
            BlockPos under = BlockPos.ofFloored(beast.getX(), level, beast.getZ());
            Dreamrift.LOG.info("SELFTEST note: the Great Nightmare stands " + far + " from the dreamer at " + beast.getBlockPos() + ", health " + beast.getHealth());
            check("it is the great one: more than twice the size, with 300 of life, and it came up on a stream some way off", beast.isGreat() && beast.getMaxHealth() == 300.0F && beast.getHealth() == 300.0F
                && beast.getHeight() > 2.8F && beast.getWidth() > 1.7F && far < 100.0 && PlaneField.nearestStream(under.getX(), under.getZ(), 3) != null && !beast.shouldSave());
            beast.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.0);
            int taken = 0;
            for (int i = 0; i < 10; i++) {
                taken += Invasion.takes(server, i) ? 1 : 0;
            }
            check("while it lives two dreams of every five are missing from every dream", taken == 4 && Invasion.takes(server, 1) && Invasion.takes(server, 3) && !Invasion.takes(server, 0));
            check("one who is on the plane when it begins learns of the invasion", Sonnik.knows(d(), "invasion"));
            // nothing counts while it is abroad
            int before = Invasion.unsolved(server);
            Invasion.grow(server, 3);
            Invasion.shrink(server, 3);
            check("while it is abroad the count stands still", Invasion.unsolved(server) == before);
            // ---- what harms it
            boolean fall = beast.damage(plane.getDamageSources().fall(), 50.0F);
            boolean fire = beast.damage(plane.getDamageSources().magic(), 50.0F);
            float whole = beast.getHealth();
            boolean struck = beast.damage(plane.getDamageSources().playerAttack(p), 40.0F);
            check("nothing harms it but a blow: a blow of a dreamer takes its life down, and that dreamer is counted among those who fought", !fall && !fire && whole == 300.0F && struck
                && beast.getHealth() == 260.0F && fighter(server, p));
            // ---- its pack: the dreamer stands twelve blocks from it, where it sees them
            was = beast.getPos();
            // (on a stream: one who hung in the air beside it would draw the pack off the edge, and it would be gone before it was counted)
            double[] by = streamAbout(beast.getX(), beast.getZ(), 12.0);
            stand(p, by[0], by[1]);
            // (and is not to be killed while the pack is counted: one who dies on the plane wakes, and what follows is not tried on the waking)
            p.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.RESISTANCE, Invasion.CALLS_EVERY + 400, 4, false, false, false));
        });
        after(100, () -> {
            if (!ok) {
                return;
            }
            // it has had time to notice; if it is slow to, it is told whom to hunt, for it is the pack that is being tried here and not its eyes
            Dreamrift.LOG.info("SELFTEST note: after a hundred ticks the Great Nightmare hunts " + beast.getTarget());
            if (beast.getTarget() == null) {
                beast.setTarget(p);
            }
        });
        for (int part = 0; part < 4; part++) {
            after(part == 0 ? Invasion.CALLS_EVERY - 80 : 30, () -> {
                if (ok) {
                    Dreamrift.LOG.info("SELFTEST note: the hunt: " + hunt());
                    // (one that came may be gone again when they are counted for good: over the edge after its prey, or put out by a light near by)
                    called = Math.max(called, pack().size());
                }
            });
        }
        after(30, () -> {
            if (!ok) {
                return;
            }
            List<WanderingNightmareEntity> pack = pack();
            called = Math.max(called, pack.size());
            Dreamrift.LOG.info("SELFTEST note: target " + beast.getTarget() + ", pack " + pack.size() + "; " + hunt());
            check("while it hunts, another nightmare comes out of its shadow, and no more than two are about it at once", beast.getTarget() == p && called > 0 && called <= Invasion.PACK);
            check("the one it called did not shove it off its stream: the great one stands on the plane still, and so does its pack", !beast.isRemoved() && beast.getY() >= PlaneField.level(beast.getBlockX(), beast.getBlockZ())
                && pack.stream().allMatch(w -> w.getY() >= PlaneField.level(w.getBlockX(), w.getBlockZ())));
            pack.forEach(w -> w.discard());
            p.removeStatusEffect(net.minecraft.entity.effect.StatusEffects.RESISTANCE);
            p.setHealth(p.getMaxHealth());
            // ---- left alone it is not there to be seen, but it is abroad still
            double[] off = streamAbout(was.x, was.z, 150.0);
            stand(p, off[0], off[1]);
        });
        after(Invasion.FADES_AFTER + 60, () -> {
            if (!ok) {
                return;
            }
            boolean gone = beast.isRemoved() && Invasion.great() == null && Invasion.abroad(server) && Invasion.health(server) == 260.0F;
            Dreamrift.LOG.info("SELFTEST note: left alone: removed " + beast.isRemoved() + ", abroad " + Invasion.abroad(server) + ", health " + Invasion.health(server));
            stood = gone;
            // (it is looked for where it went out of sight: it had a dreamer to hunt while its pack was counted, and may have come some way after them)
            was = beast.getPos();
            double[] back = streamAbout(was.x, was.z, 30.0);
            stand(p, back[0], back[1]);
            p.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.RESISTANCE, 200, 4, false, false, false));
        });
        after(90, () -> {
            if (!ok) {
                return;
            }
            beast = Invasion.great();
            // (within ninety ticks it may have set off after the one who came back: it is where it was, give or take the way it has come since)
            boolean again = beast != null && beast.getHealth() == 260.0F && beast.squaredDistanceTo(was) < 48.0 * 48.0;
            Dreamrift.LOG.info("SELFTEST note: come back to: " + beast + (beast == null ? "" : ", " + Math.sqrt(beast.squaredDistanceTo(was)) + " from where it went out of sight, health " + beast.getHealth()));
            p.removeStatusEffect(net.minecraft.entity.effect.StatusEffects.RESISTANCE);
            p.setHealth(p.getMaxHealth());
            check("when every walker is far from it, it is off the plane with the wounds it has; come back, and it stands where it was", stood && again);
            ok = beast != null;
            if (!ok) {
                return;
            }
            beast.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.0);
            // ---- under the plane it is not lost, and not dead
            // (thirty blocks under the plane as it lies where the beast stands: where the plane rises and falls that is not thirty under its mean height)
            beast.refreshPositionAndAngles(beast.getX(), PlaneField.level(beast.getBlockX(), beast.getBlockZ()) - 30.0, beast.getZ(), 0.0F, 0.0F);
        });
        after(130, () -> {
            if (!ok) {
                return;
            }
            WanderingNightmareEntity anew = Invasion.great();
            check("one that has gone under the plane is not killed by it: it sets out anew, as strong as it was", beast.isRemoved() && Invasion.abroad(server) && anew != null && anew != beast
                && anew.getHealth() == 260.0F && anew.getY() > PlaneField.level(anew.getBlockX(), anew.getBlockZ()) - 2.0);
            beast = anew;
            ok = beast != null;
            if (!ok) {
                return;
            }
            beast.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.0);
            // ---- a second fighter, who is awake when it falls
            q = DevSelfTest.fake(server, "Fighter");
            q.teleport(ow, home.getX() + 12.5, Y, home.getZ() + 0.5, 0.0F, 0.0F);
            DreamerState.of(q).awakened = true;
            q.getInventory().clear();
            beast.damage(plane.getDamageSources().playerAttack(q), 10.0F);
            p.getInventory().clear();
            beast.damage(plane.getDamageSources().playerAttack(p), 1000.0F);
        });
        after(30, () -> {
            if (!ok) {
                return;
            }
            Dreamer d = d();
            int essence = count(p, ModItems.DREAM_ESSENCE);
            List<ItemEntity> dropped = plane.getEntitiesByClass(ItemEntity.class, new Box(beast.getBlockPos()).expand(12.0), e -> true);
            check("when it falls it drops nothing; a fighter who is dreaming has 32 dreams and 2 trophies at once, and now and then an essence", !beast.isAlive() && dropped.isEmpty()
                && count(p, ModItems.DREAM) == Invasion.DREAMS && count(p, ModItems.NIGHTMARE_TROPHY) == Invasion.TROPHIES && essence <= 1 && d.count("great_nightmares") == 1);
            check("the first Great Nightmare beaten is a star for the constellations", Stars.stars(d) == starsBefore + 1 && d.known.contains("starred.boss.great"));
            check("with that the invasion is over: nothing is abroad, the count is nothing, and for three days nothing is counted", !Invasion.abroad(server) && Invasion.great() == null
                && Invasion.unsolved(server) == 0 && Invasion.resting(server) && !Invasion.takes(server, 1));
            Invasion.grow(server, 5);
            check("in the days of rest a bad dream is not counted", Invasion.unsolved(server) == 0);
            check("a fighter who was awake when it fell has nothing in the waking world", count(q, ModItems.DREAM) == 0 && count(q, ModItems.NIGHTMARE_TROPHY) == 0);
            q.removeStatusEffect(ModEffects.WEARINESS);
            SleepManager.fallAsleep(q, false);
        });
        after(30, () -> {
            if (!ok) {
                return;
            }
            check("and has the share on next falling asleep, once", count(q, ModItems.DREAM) == Invasion.DREAMS && count(q, ModItems.NIGHTMARE_TROPHY) == Invasion.TROPHIES
                && DreamerState.of(q).count("great_nightmares") == 1 && state(server).getList("owed", NbtElement.STRING_TYPE).isEmpty());
            q.getInventory().clear();
            // ---- a second one gives no second star; and a server that turns invasions off is rid of it at once
            state(server).putLong("rest", 0L);
            boolean forced = Invasion.force(server);
            boolean abroad = Invasion.abroad(server);
            Invasion.enabled = false;
            Invasion.call_off(server);
            Invasion.enabled = true;
            check("an invasion called off by the server is over without a fight", forced && abroad && !Invasion.abroad(server) && Invasion.great() == null);
            Invasion.paused = true;
            p.getInventory().clear();

            // ---- letters in bottles: written
            stand(p, bank.getX() + 0.5, bank.getZ() + 0.5);
            p.setStackInHand(Hand.MAIN_HAND, new ItemStack(ModItems.LETTER_BOTTLE, 3));
            boolean wrote = Bottles.write(p, Hand.MAIN_HAND, "  Whoever finds this:\nI was here §k" + "!".repeat(200));
            ItemStack one = ItemStack.EMPTY;
            for (int i = 0; i < p.getInventory().size(); i++) {
                if (LetterBottleItem.written(p.getInventory().getStack(i))) {
                    one = p.getInventory().getStack(i);
                }
            }
            String text = Bottles.textOf(one);
            check("of a stack of bottles one is written; the letter is one line of no more than 96, with nothing in it that cannot be shown", wrote && written(p) == 1
                && count(p, ModItems.LETTER_BOTTLE) == 3 && text.startsWith("Whoever finds this: I was here k!") && text.length() == Bottles.LENGTH && Sonnik.knows(d(), "bottles"));
            // written over with nothing, it is an empty bottle again
            p.getInventory().clear();
            p.setStackInHand(Hand.MAIN_HAND, one.copy());
            Bottles.write(p, Hand.MAIN_HAND, "   ");
            boolean wiped = written(p) == 0 && count(p, ModItems.LETTER_BOTTLE) == 1;
            Bottles.write(p, Hand.MAIN_HAND, "A letter from the script");
            check("a letter wiped clean leaves an empty bottle, which can be written again", wiped && written(p) == 1);
            // ---- let go: where the stream runs briskly, and goes on running so for a dozen blocks. (Where a stream comes nearest the middle of the plane and
            // turns, it slackens to a quarter and what it carries comes to rest: a bottle let go there would show nothing of how a stream carries)
            BlockPos brisk = null;
            for (int r = 0; r <= 60 && brisk == null; r += 2) {
                for (int n = 0; n < Math.max(1, r * 3) && brisk == null; n++) {
                    double a = n * Math.PI * 2.0 / Math.max(1, r * 3);
                    int x = bank.getX() + (int)Math.round(Math.cos(a) * r), z = bank.getZ() + (int)Math.round(Math.sin(a) * r);
                    Vec3d here = PlaneField.flow(x + 0.5, z + 0.5);
                    if (!PlaneField.stream(x, z) || here.length() < 0.03) {
                        continue;
                    }
                    boolean runs = true;
                    Vec3d at = new Vec3d(x + 0.5, 0.0, z + 0.5);
                    for (int step = 0; step < 14 && runs; step++) {
                        Vec3d f = PlaneField.flow(at.x, at.z);
                        runs = f.length() >= 0.03 && f.dotProduct(here) > 0.0 && PlaneField.level(MathHelper.floor(at.x), MathHelper.floor(at.z)) == PlaneField.level(x, z);
                        at = at.add(f.normalize());
                    }
                    if (runs) {
                        brisk = new BlockPos(x, 0, z);
                    }
                }
            }
            if (brisk != null) {
                stand(p, brisk.getX() + 0.5, brisk.getZ() + 0.5);
            }
            ModItems.LETTER_BOTTLE.use(plane, p, Hand.MAIN_HAND);
            List<BottleEntity> out = bottles();
            bottle = out.isEmpty() ? null : out.get(0);
            check("used by a stream of the plane, the written bottle goes onto it, and the streams keep the letter", out.size() == 1 && count(p, ModItems.LETTER_BOTTLE) == 0 && Bottles.held(server) == 1
                && d().count("bottles_sent") == 1 && bottle.text().equals("A letter from the script") && p.getUuid().equals(bottle.author()));
            was = bottle == null ? null : bottle.getPos();
        });
        after(60, () -> {
            if (!ok || bottle == null) {
                return;
            }
            Vec3d flow = PlaneField.flow(was.x, was.z);
            Vec3d moved = bottle.getPos().subtract(was);
            BlockPos under = BlockPos.ofFloored(bottle.getX(), level, bottle.getZ());
            Dreamrift.LOG.info("SELFTEST note: the bottle has gone " + moved.length() + " in sixty ticks; the stream runs " + flow.length() + " a tick there; it set out at " + was.y + " and lies at " + bottle.getY()
                + " over a stream at " + PlaneField.level(net.minecraft.util.math.MathHelper.floor(bottle.getX()), net.minecraft.util.math.MathHelper.floor(bottle.getZ())));
            check("the stream carries the bottle the way it runs, faster than it carries a walker, and the bottle keeps to the stream", (flow.lengthSquared() == 0.0 ? moved.length() < 0.01
                : moved.dotProduct(flow) > 0.0 && moved.length() > flow.length() * 60.0 * 1.5) && PlaneField.nearestStream(under.getX(), under.getZ(), 2) != null
                // (it lies on the stream where it now is: where the plane rises and falls it has ridden a step up or down with it)
                && Math.abs(bottle.getY() - (PlaneField.level(MathHelper.floor(bottle.getX()), MathHelper.floor(bottle.getZ())) + 1.0)) < (PlaneField.stream(MathHelper.floor(bottle.getX()), MathHelper.floor(bottle.getZ())) ? 0.13 : 1.01));
            // ---- taken back by the one who wrote it
            Bottles.open(p, bottle);
            check("one's own bottle taken off the water is one's own letter again, and the streams keep it no longer", bottle.isRemoved() && written(p) == 1 && Bottles.held(server) == 0
                && count(p, ModItems.DREAM) == 0);
            // ---- and let go again, for another to read
            ItemStack mine = ItemStack.EMPTY;
            for (int i = 0; i < p.getInventory().size(); i++) {
                if (LetterBottleItem.written(p.getInventory().getStack(i))) {
                    mine = p.getInventory().getStack(i);
                }
            }
            bottle = Bottles.cast(p, mine, bank);
            Plane.enter(q, DreamerState.of(q));
        });
        after(70, () -> {
            if (!ok || bottle == null) {
                return;
            }
            stand(q, bank.getX() + 2.5, bank.getZ() + 0.5);
            q.getInventory().clear();
            long id = bottle.letter();
            Bottles.open(q, bottle);
            Dreamer dq = DreamerState.of(q);
            int dreams = count(q, ModItems.DREAM);
            boolean remembered = false;
            for (NbtElement e : dq.memory.getList("met", NbtElement.COMPOUND_TYPE)) {
                NbtCompound m = (NbtCompound)e;
                remembered |= m.getUuid("id").equals(p.getUuid()) && m.getString("how").equals(Figures.WROTE);
            }
            check("another walker who takes the bottle reads the letter: two to four dreams, the empty bottle, and the writer remembered by the letter", bottle.isRemoved() && dreams >= 2 && dreams <= 4
                && count(q, ModItems.LETTER_BOTTLE) == 1 && written(q) == 0 && dq.count("bottles_read") == 1 && d().count("letters_read") == 1 && remembered && Bottles.held(server) == 1);
            // the same letter a second time gives nothing but the bottle
            BottleEntity twice = Bottles.cast(p, withText("x"), bank);
            twice.carry(id, -1, "A letter from the script", p.getGameProfile().getName(), p.getUuid());
            // (the bottle of the second letter carries the first: its own letter is dropped from the keeping here)
            NbtList letters = DreamerState.of(server).bottles.getList("letters", NbtElement.COMPOUND_TYPE);
            letters.removeIf(e -> ((NbtCompound)e).getString("text").equals("x"));
            DreamerState.of(server).bottles.put("letters", letters);
            Bottles.open(q, twice);
            check("a letter read before gives no dreams the second time", count(q, ModItems.DREAM) == dreams && dq.count("bottles_read") == 1 && count(q, ModItems.LETTER_BOTTLE) == 2);
            // ---- the third reader is the last
            NbtCompound letter = (NbtCompound)DreamerState.of(server).bottles.getList("letters", NbtElement.COMPOUND_TYPE).get(0);
            NbtList read = letter.getList("read", NbtElement.STRING_TYPE);
            read.add(NbtString.of(java.util.UUID.randomUUID().toString()));
            letter.put("read", read);
            r = DevSelfTest.fake(server, "Third");
            r.teleport(ow, home.getX() + 16.5, Y, home.getZ() + 0.5, 0.0F, 0.0F);
            DreamerState.of(r).awakened = true;
            SleepManager.fallAsleep(r, false);
            BottleEntity third = Bottles.cast(p, withText("y"), bank);
            third.carry(id, -1, "A letter from the script", p.getGameProfile().getName(), p.getUuid());
            letters = DreamerState.of(server).bottles.getList("letters", NbtElement.COMPOUND_TYPE);
            letters.removeIf(e -> ((NbtCompound)e).getString("text").equals("y"));
            DreamerState.of(server).bottles.put("letters", letters);
            r.getInventory().clear();
            Bottles.open(r, third);
            check("three may read a letter, and after the third the streams keep it no longer", count(r, ModItems.DREAM) >= 2 && Bottles.held(server) == 0);
            SleepManager.wake(r, SleepManager.Wake.WOKEN, 0.0F, null);

            // ---- the streams keep sixty-four
            for (int i = 0; i < Bottles.KEPT + 3; i++) {
                Bottles.cast(p, withText("letter " + i), bank).discard();
            }
            NbtList kept = DreamerState.of(server).bottles.getList("letters", NbtElement.COMPOUND_TYPE);
            check("the streams keep sixty-four letters, and forget the oldest for a new one", Bottles.held(server) == Bottles.KEPT && kept.getCompound(0).getString("text").equals("letter 3"));
            DreamerState.of(server).bottles.put("letters", new NbtList());

            // ---- a bottle that comes drifting: with no letter of another's to read, a note of the dreamers before
            q.getInventory().clear();
            dq.known.removeIf(k -> k.startsWith("letter.old."));
            Bottles.reset();
            bottle = Bottles.drift(plane, q, q.getRandom());
            ok = bottle != null;
            check("a bottle is set on the stream above a walker", ok);
        });
        after(40, () -> {
            if (!ok) {
                return;
            }
            Dreamer dq = DreamerState.of(q);
            BlockPos under = BlockPos.ofFloored(bottle.getX(), level, bottle.getZ());
            double far = Math.sqrt(bottle.squaredDistanceTo(q));
            Dreamrift.LOG.info("SELFTEST note: the drifting bottle is " + far + " from the walker, old note " + bottle.old());
            boolean note = bottle.old() >= 0 && bottle.old() < Bottles.OLD && bottle.author() == null && far < 60.0 && PlaneField.nearestStream(under.getX(), under.getZ(), 2) != null;
            int n = bottle.old();
            Bottles.open(q, bottle);
            int dreams = count(q, ModItems.DREAM);
            check("it carries one of the twelve notes of the dreamers before; read, the note gives dreams and the bottle, and does not come to that walker again", note && dreams >= 2 && dreams <= 4
                && count(q, ModItems.LETTER_BOTTLE) == 1 && dq.known.contains("letter.old." + n) && dq.count("bottles_read") == 2);
            BottleEntity second = Bottles.drift(plane, q, q.getRandom());
            boolean other = second != null && second.old() != n;
            BottleEntity crowd = Bottles.drift(plane, q, q.getRandom());
            if (second != null) {
                second.discard();
            }
            BottleEntity third = Bottles.drift(plane, q, q.getRandom());
            check("no bottle comes while another is drifting near, and no more than two come to a walker in one sleep", other && crowd == null && third == null);
            // a letter of another's comes before any note
            Bottles.reset();
            Bottles.cast(p, withText("For whoever is near"), bank).discard();
            BottleEntity letter = Bottles.drift(plane, q, q.getRandom());
            BottleEntity own = null;
            boolean theirs = letter != null && letter.old() < 0 && letter.text().equals("For whoever is near") && p.getUuid().equals(letter.author());
            if (letter != null) {
                letter.discard();
            }
            // and never one's own
            Bottles.reset();
            d().known.removeIf(k -> k.startsWith("letter.old."));
            own = Bottles.drift(plane, p, p.getRandom());
            check("a letter of another player comes before any note; one's own letter never comes back to one", theirs && own != null && own.old() >= 0);
            if (own != null) {
                own.discard();
            }
            // when all twelve have been read and no one has written, nothing comes
            Bottles.reset();
            DreamerState.of(server).bottles.put("letters", new NbtList());
            for (int i = 0; i < Bottles.OLD; i++) {
                dq.known.add("letter.old." + i);
            }
            check("when every note has been read and there is no letter, no bottle comes", Bottles.drift(plane, q, q.getRandom()) == null);
            dq.known.removeIf(k -> k.startsWith("letter.old."));
            // ---- not in the waking world
            bottles().forEach(b -> b.discard());
            SleepManager.wake(q, SleepManager.Wake.WOKEN, 0.0F, null);
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
        });
        after(20, () -> {
            p.getInventory().clear();
            p.setStackInHand(Hand.MAIN_HAND, withText("Not here"));
            ModItems.LETTER_BOTTLE.use(ow, p, Hand.MAIN_HAND);
            check("in the waking world a letter is not let go: the bottle stays in the hand", written(p) == 1 && Bottles.held(server) == 0);
            // tidying up
            if (bank != null) {
                force(bank.getX(), bank.getZ(), 7, false);
            }
            for (ServerPlayerEntity gone : new ServerPlayerEntity[]{q, r}) {
                if (gone != null) {
                    gone.networkHandler.onDisconnected(net.minecraft.text.Text.literal("done"));
                }
            }
            DreamerState.of(server).invasion = new NbtCompound();
            DreamerState.of(server).bottles = new NbtCompound();
            Invasion.paused = true;
            Bottles.reset();
            Dreamer d = d();
            d.known.removeIf(k -> k.startsWith("starred.") || k.startsWith("letter.old."));
            d.counters.remove("stars");
            d.counters.remove("stars_earned");
            Stars.sync(p);
            d.memory = new NbtCompound();
            p.getInventory().clear();
            p.getInventory().readNbt(put[0]);
            p.clearStatusEffects();
            p.setHealth(20.0F);
            p.teleport(ow, home.getX() + 0.5, Y, home.getZ() + 0.5, 0.0F, 0.0F);
            DevSelfTest.day();
        });
    }

    private static ItemStack withText(String text) {
        ItemStack stack = new ItemStack(ModItems.LETTER_BOTTLE);
        stack.getOrCreateNbt().putString(Bottles.TEXT, text);
        return stack;
    }
}
