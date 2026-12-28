package com.windykindy49.dreamrift;

import static com.windykindy49.dreamrift.DevSelfTest.Y;
import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.ow;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.windykindy49.dreamrift.core.Numbers;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.entity.ShadeEntity;
import com.windykindy49.dreamrift.forge.Forge;
import com.windykindy49.dreamrift.item.DreamVialItem;
import com.windykindy49.dreamrift.item.PlaneTools;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.world.Difficulty;

/**
 * The numbers a server may set: that they are named and bounded, that the file sets them and is written whole, that what is set is
 * what the game then does, that a creature has the life set for its kind and loses it again, and that an operator can read the file
 * anew. Then Peaceful: which creatures of the mod stay, which go, and what a blow does there. And the lines that say where a thing
 * comes from: that each is of a thing there is.
 */
public final class DevSelfTest5v {
    private static ServerPlayerEntity p;
    private static String fileBefore;
    private static final List<Entity> MADE = new ArrayList<>();
    private static Difficulty difficultyBefore;
    /** The constants of the mod itself that are numbers; and of every chapter beside the way, which are kept under its own name and counted by themselves. */
    private static final int OWN = 493;
    private static final Map<String, Integer> CHAPTERS = new TreeMap<>(Map.of("hotel", 136, "waking", 40, "deep", 165, "bed", 158));

    private DevSelfTest5v() {
    }

    /** The chapter whose constant this is: chapters live in packages of their own. Null for what is of the mod itself. */
    private static String chapterOf(Numbers.Entry e) throws ReflectiveOperationException {
        Field constant = Numbers.Entry.class.getDeclaredField("field");
        constant.setAccessible(true);
        Field f = (Field)constant.get(e);
        if (f == null) {
            // the life and the blow of a creature: creature.<name>.life, and the creatures of a chapter bear its name before their own
            return CHAPTERS.keySet().stream().filter(c -> e.key.startsWith("creature." + c + "_")).findFirst().orElse(null);
        }
        String in = f.getDeclaringClass().getPackageName().substring(Dreamrift.class.getPackageName().length()).replaceFirst("^\\.", "").split("\\.")[0];
        return CHAPTERS.containsKey(in) ? in : null;
    }

    private static Path file(String name) {
        return FabricLoader.getInstance().getConfigDir().resolve(name);
    }

    private static <T extends Entity> T put(T e, double x, double z) {
        e.refreshPositionAndAngles(x, Y, z, 0.0F, 0.0F);
        if (e instanceof MobEntity mob) {
            mob.setAiDisabled(true);
        }
        ow.spawnEntity(e);
        MADE.add(e);
        return e;
    }

    static void script(MinecraftServer server) {
        after(5, () -> {
            p = DevSelfTest.p;
            if (SleepManager.isAsleep(p)) {
                SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            p.clearStatusEffects();
            p.setHealth(20.0F);
            p.teleport(ow, 6.5, Y, 6.5, 0.0F, 0.0F);
            try {
                fileBefore = Files.exists(file("dreamrift-numbers.json")) ? Files.readString(file("dreamrift-numbers.json")) : null;
                // ---- named and bounded
                Numbers.Entry spool = Numbers.get("tools.spool_bridge_longest"), asleep = Numbers.get("sleep.falling_asleep"), shadeLife = Numbers.get("creature.shade.life");
                int own = 0, creatures = 0;
                Map<String, Integer> beside = new TreeMap<>();
                boolean named = true;
                for (Numbers.Entry e : Numbers.all()) {
                    String chapter = chapterOf(e), group = e.key.substring(0, e.key.indexOf('.'));
                    boolean creature = group.equals("creature");
                    // (what is a chapter's says so by its name, and nothing else does)
                    named &= creature || (chapter == null ? !CHAPTERS.containsKey(group) : chapter.equals(group));
                    if (chapter == null) {
                        own += creature ? 0 : 1;
                        creatures += creature ? 1 : 0;
                    } else if (!creature) {
                        beside.merge(chapter, 1, Integer::sum);
                    }
                }
                Dreamrift.LOG.info("SELFTEST note: numbers: " + Numbers.all().size() + " in all, of the mod itself " + own + ", of its creatures " + creatures + ", of chapters beside the way " + beside
                    + ", changed before the sitting " + Numbers.changed());
                check(OWN + " constants of the mod itself are numbers a server may set, and the life and the blow of its creatures beside them", own == OWN && creatures >= 20
                    && shadeLife != null && shadeLife.made == 24.0 && Numbers.get("creature.shade.blow") != null && Numbers.get("creature.dream_eater.life") == null
                    && Numbers.get("eater.life") != null && Numbers.get("invasion.health") != null);
                check("the numbers of a chapter beside the way are kept apart, under its own name: " + CHAPTERS, named && beside.equals(CHAPTERS));
                check("each has what the mod was made with and bounds of its own: the spool's bridge 16, from 2 to 64; a time a hundredth to a hundred times", spool != null && spool.made == 16.0
                    && spool.least == 2.0 && spool.most == 64.0 && spool.whole && asleep != null && asleep.made == 60.0 && asleep.least == 1.0 && asleep.most == 6000.0);
                boolean everyOneInBounds = true;
                for (Numbers.Entry e : Numbers.all()) {
                    everyOneInBounds &= e.least <= e.made && e.made <= e.most && !e.about.isEmpty();
                }
                check("every number is made within its own bounds and has words that say what it is", everyOneInBounds);
                String words = Files.readString(file("dreamrift-numbers.txt"));
                JsonObject written = JsonParser.parseString(Files.readString(file("dreamrift-numbers.json"))).getAsJsonObject();
                check("the file is written with every number in it, and the file of words beside it says of each what it is and what it may be",
                    written.entrySet().stream().filter(e -> !e.getKey().startsWith("_")).count() == Numbers.all().size() && words.contains("tools.spool_bridge_longest = 16 (2 .. 64): ")
                        && words.contains("creature.shade.life = 24 (1 .. 480): "));
                // ---- set, and held to the bounds
                boolean set = Numbers.set("tools.spool_bridge_longest", 24), is = PlaneTools.Spool.LONGEST == 24;
                boolean high = Numbers.set("tools.spool_bridge_longest", 1000) && PlaneTools.Spool.LONGEST == 64, low = Numbers.set("tools.spool_bridge_longest", -3) && PlaneTools.Spool.LONGEST == 2;
                check("a number set is what the code then has; one asked for beyond its bounds is held to them; a name that is no number is refused", set && is && high && low
                    && !Numbers.set("no.such_number", 5) && !Numbers.set("tools.spool_bridge_longest", Double.NaN));
                // ---- the file
                Files.writeString(file("dreamrift-numbers.json"), "{\"tools.spool_bridge_longest\": 24, \"sleep.falling_asleep\": 0, \"no.such_number\": 5, \"vial.capacity\": \"many\","
                    + " \"forge.socket_by_kills\": 4, \"vial.deep\": 128, \"creature.shade.life\": 48, \"creature.shade.blow\": 8}");
                Numbers.load();
                JsonObject again = JsonParser.parseString(Files.readString(file("dreamrift-numbers.json"))).getAsJsonObject();
                Dreamrift.LOG.info("SELFTEST note: numbers: after the file " + Numbers.changed());
                check("the file sets them: what it says within bounds stands, what is beyond them is held, what is no number or not a number is left out with a word in the log",
                    PlaneTools.Spool.LONGEST == 24 && SleepManager.FALLING_ASLEEP == 1 && DreamVialItem.CAPACITY == 64 && Numbers.changed().size() == 6 && Numbers.get("no.such_number") == null);
                check("and it is written anew, whole: every number in it, as it now stands, and nothing that is not one", !again.has("no.such_number") && again.get("tools.spool_bridge_longest").getAsInt() == 24
                    && again.get("sleep.falling_asleep").getAsInt() == 1 && again.get("vial.capacity").getAsInt() == 64
                    && again.entrySet().stream().filter(e -> !e.getKey().startsWith("_")).count() == Numbers.all().size());
                // ---- what is set is what the game does
                ItemStack deep = new ItemStack(ModItems.DREAM_VIAL);
                deep.getOrCreateNbt().putBoolean("Deep", true);
                check("what is set is what the game then does: a deep vial holds what was set, and a deed of the forge asks what was set", DreamVialItem.capacity(deep) == 128
                    && DreamVialItem.capacity(new ItemStack(ModItems.DREAM_VIAL)) == 64 && Forge.Deed.KILLS.need() == 4 && Forge.Deed.MINED.need() == 64 && Forge.Deed.LONG_NIGHT.need() == 1);
                // ---- a creature has the life set for its kind
                ShadeEntity shade = new ShadeEntity(ModEntities.SHADE, ow);
                shade.setSource(EntityType.ZOMBIE);
                put(shade, 12.5, 6.5);
                ShadeEntity weak = new ShadeEntity(ModEntities.SHADE, ow);
                weak.setSource(EntityType.ZOMBIE);
                weak.setBedside();
                DevSelfTest.night();
                put(weak, 12.5, 9.5);
                Dreamrift.LOG.info("SELFTEST note: numbers: a Shade's life " + shade.getMaxHealth() + "/" + shade.getHealth() + " blow " + shade.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE)
                    + "; the bedside one " + weak.getMaxHealth() + " blow " + weak.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE));
                check("a creature of the mod comes into the world with the life and the blow set for its kind, whole", shade.getMaxHealth() == 48.0F && shade.getHealth() == 48.0F
                    && shade.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE) == 8.0);
                check("one whose life its own doings give it is left as it is: the Shade by a bed has its eight", weak.getMaxHealth() == 8.0F && weak.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE) == 1.0);
                // ---- an operator reads the file anew
                shade.setHealth(30.0F);
                Files.writeString(file("dreamrift-numbers.json"), "{\"creature.shade.life\": 12, \"tools.spool_bridge_longest\": 20}");
                int said = server.getCommandManager().executeWithPrefix(server.getCommandSource(), "dreamrift numbers reload");
                check("/dreamrift numbers reload reads the file anew: what it no longer says is as the mod was made, and the creatures in the world are fitted at once, a hurt one not healed by it",
                    said == 1 && PlaneTools.Spool.LONGEST == 20 && SleepManager.FALLING_ASLEEP == 60 && Forge.Deed.KILLS.need() == 10 && shade.getMaxHealth() == 12.0F && shade.getHealth() == 12.0F
                        && shade.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE) == 4.0 && Numbers.changed().size() == 2
                        && server.getCommandManager().executeWithPrefix(server.getCommandSource(), "dreamrift numbers") == 1);
                // ---- a file that an older version of the mod wrote: there one of them was made as 12, and another as 90
                Files.writeString(file("dreamrift-numbers.txt"), Files.readString(file("dreamrift-numbers.txt")).replace("tools.spool_bridge_longest = 16 (", "tools.spool_bridge_longest = 12 (")
                    .replace("sleep.falling_asleep = 60 (", "sleep.falling_asleep = 90 ("));
                Files.writeString(file("dreamrift-numbers.json"), "{\"tools.spool_bridge_longest\": 12, \"sleep.falling_asleep\": 80, \"creature.shade.life\": 12}");
                Numbers.load();
                check("a number nobody has touched since an older version wrote it is what this version makes it, and one that somebody has set stays so", PlaneTools.Spool.LONGEST == 16 && SleepManager.FALLING_ASLEEP == 80
                    && Numbers.get("creature.shade.life").value() == 12.0 && Files.readString(file("dreamrift-numbers.txt")).contains("tools.spool_bridge_longest = 16 ("));
                // back to how the server had them
                if (fileBefore == null) {
                    Files.deleteIfExists(file("dreamrift-numbers.json"));
                } else {
                    Files.writeString(file("dreamrift-numbers.json"), fileBefore);
                }
                Numbers.load();
                Numbers.fitAll(server);
                check("with the file as it was, everything is as it was: the Shade has its own life again, and being whole is whole", PlaneTools.Spool.LONGEST == 16 && shade.getMaxHealth() == 24.0F
                    && shade.getHealth() == 24.0F);
                // ---- where a thing comes from is said in the book and not under its name: only what is a thing's own (whose it is, how many dreams are in it) stands there
                JsonObject lang = JsonParser.parseReader(new InputStreamReader(Dreamrift.class.getResourceAsStream("/assets/dreamrift/lang/en_us.json"), StandardCharsets.UTF_8)).getAsJsonObject();
                int lines = 0, hinted = 0;
                for (String key : lang.keySet()) {
                    if (key.startsWith("where.dreamrift.") || key.equals("tooltip.dreamrift.where")) {
                        lines++;
                    }
                }
                for (net.minecraft.item.Item item : Registries.ITEM) {
                    if (!Registries.ITEM.getId(item).getNamespace().equals("dreamrift")) {
                        continue;
                    }
                    java.util.List<net.minecraft.text.Text> under = new java.util.ArrayList<>();
                    item.appendTooltip(new ItemStack(item), server.getOverworld(), under, net.minecraft.client.item.TooltipContext.BASIC);
                    if (!under.isEmpty()) {
                        hinted++;
                        Dreamrift.LOG.info("SELFTEST note: under the name of " + Registries.ITEM.getId(item).getPath() + ": " + under.stream().map(net.minecraft.text.Text::getString).toList());
                    }
                }
                check("nothing says under its name where it comes from; of all the things of the mod only a few have a word of their own there", lines == 0 && hinted <= 24);
                // (the game packs whatever lies in a folder of this name into one picture with its own beds, chests and so on, and one that does not fit makes those coarser far off)
                java.util.List<String> packed = java.util.stream.Stream.of("bed", "chest", "banner", "shield", "shulker", "signs", "conduit", "decorated_pot", "bell")
                    .filter(n -> net.fabricmc.loader.api.FabricLoader.getInstance().getModContainer(Dreamrift.ID).orElseThrow().findPath("assets/dreamrift/textures/entity/" + n).isPresent()).toList();
                check("no skin of ours lies where the game would pack it in with its own", packed.isEmpty());
                // ---- what the mods that show recipes are given
                java.util.List<com.windykindy49.dreamrift.compat.Views.View> views = com.windykindy49.dreamrift.compat.Views.all(server.getRecipeManager());
                java.util.Map<com.windykindy49.dreamrift.compat.Views.Kind, Integer> byKind = new java.util.EnumMap<>(com.windykindy49.dreamrift.compat.Views.Kind.class);
                java.util.Set<Identifier> ids = new java.util.HashSet<>();
                boolean sound = true;
                for (com.windykindy49.dreamrift.compat.Views.View v : views) {
                    byKind.merge(v.kind(), 1, Integer::sum);
                    sound &= ids.add(v.id()) && !v.in().isEmpty() && v.in().size() <= 6 && v.out().isEmpty() == (v.kind() == com.windykindy49.dreamrift.compat.Views.Kind.DEEP_BELL) && !v.notes().isEmpty() && v.out().stream().noneMatch(ItemStack::isEmpty)
                        && v.in().stream().noneMatch(java.util.List::isEmpty);
                }
                Dreamrift.LOG.info("SELFTEST note: views for the mods that show recipes: " + views.size() + " " + byKind);
                check("a mod that shows recipes is given what the stations make, the essence of the still, every pairing of the forge, and the three recipes the game cannot show: each with"
                    + " what goes in, what comes out and words", sound && byKind.getOrDefault(com.windykindy49.dreamrift.compat.Views.Kind.SPINNING_WHEEL, 0) == 6
                    && byKind.getOrDefault(com.windykindy49.dreamrift.compat.Views.Kind.WORKBENCH, 0) == 11 && byKind.getOrDefault(com.windykindy49.dreamrift.compat.Views.Kind.LOOM, 0) == 6
                    && byKind.getOrDefault(com.windykindy49.dreamrift.compat.Views.Kind.DREAM_STILL, 0) == 1 && byKind.getOrDefault(com.windykindy49.dreamrift.compat.Views.Kind.CRAFTING, 0) == 2
                    && byKind.getOrDefault(com.windykindy49.dreamrift.compat.Views.Kind.SMITHING, 0) == 1
                    && byKind.getOrDefault(com.windykindy49.dreamrift.compat.Views.Kind.FORGE, 0) == com.windykindy49.dreamrift.forge.Forge.combos().size() && Forge.combos().size() == 28);
            } catch (Exception e) {
                Dreamrift.LOG.error("SELFTEST note: numbers", e);
                check("the numbers can be read and written", false);
            }
            // ---- Peaceful
            difficultyBefore = server.getSaveProperties().getDifficulty();
            server.setDifficulty(Difficulty.PEACEFUL, true);
            put(ModEntities.CRYPT_GUARD.create(ow), 15.5, 6.5);
            put(ModEntities.SLEEPWALKER.create(ow), 15.5, 9.5);
            put(ModEntities.NIGHTMARE.create(ow), 18.5, 6.5);
            put(ModEntities.NIGHT_TERROR.create(ow), 18.5, 9.5);
            put(ModEntities.TERROR_SHADOW.create(ow), 21.5, 6.5);
            put(ModEntities.WANDERING_NIGHTMARE.create(ow), 21.5, 9.5);
            put(ModEntities.DREAM_EATER.create(ow), 26.5, 8.5);
            put(ModEntities.SLEEPLESS.create(ow), 12.5, 12.5);
            put(EntityType.ZOMBIE.create(ow), 15.5, 12.5);
        });
        after(4, () -> {
            StringBuilder left = new StringBuilder();
            for (Entity e : MADE) {
                left.append(Registries.ENTITY_TYPE.getId(e.getType()).getPath()).append(e instanceof ShadeEntity s && s.isBedside() ? "(bedside)" : "").append(e.isAlive() ? "+ " : "- ");
            }
            Dreamrift.LOG.info("SELFTEST note: peaceful: " + left);
            boolean stay = true, go = true;
            for (Entity e : MADE) {
                boolean comesOfItself = e.getType() == ModEntities.SLEEPLESS || e.getType() == EntityType.ZOMBIE || e instanceof ShadeEntity s && s.isBedside();
                if (comesOfItself) {
                    go &= !e.isAlive();
                } else {
                    stay &= e.isAlive();
                }
            }
            check("on Peaceful the creatures the mod's places are built upon stay: the Shade of a dream, the guard of the crypt, the sleeping guard, the nightmare, the Night Terror and its shadow,"
                + " the wandering nightmare, the Dream Eater", stay && MADE.stream().filter(Entity::isAlive).count() == 8);
            check("and what comes of itself into the waking world goes as the game's monsters go: the Sleepless, the Shade by a bed", go);
            LivingEntity shade = (LivingEntity)MADE.get(0);
            p.setHealth(20.0F);
            p.timeUntilRegen = 0;
            boolean struck = p.damage(ow.getDamageSources().mobAttack(shade), 6.0F);
            float after = p.getHealth();
            p.timeUntilRegen = 0;
            boolean punished = p.damage(ow.getDamageSources().magic(), 2.0F);
            Dreamrift.LOG.info("SELFTEST note: peaceful: a blow lands " + struck + ", health " + after + "; a punishment lands " + punished + ", health " + p.getHealth());
            check("on Peaceful the blow of a creature does a player no harm, and what is not a creature's blow still hurts", !struck && after == 20.0F && punished && p.getHealth() < 20.0F);
            server.setDifficulty(difficultyBefore, true);
            for (Entity e : MADE) {
                e.discard();
            }
            MADE.clear();
            p.setHealth(20.0F);
            DevSelfTest.day();
        });
        after(3, () -> check("the difficulty is as it was", server.getSaveProperties().getDifficulty() == difficultyBefore));
    }
}
