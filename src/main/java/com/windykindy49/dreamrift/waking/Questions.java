package com.windykindy49.dreamrift.waking;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.item.MidnightItems;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.advancement.Advancement;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.stat.ServerStatHandler;
import net.minecraft.stat.Stat;
import net.minecraft.stat.StatType;
import net.minecraft.stat.Stats;
import net.minecraft.text.Text;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

/**
 * What one is asked at the kitchen table: one's own life. All of it is so: what the game counts of itself, what the mod remembers of one's dreams, what stands and lies by one's bed. A
 * question is asked only if there is one true answer to it that is plainly truer than the others; and nobody is asked for a number to the last digit.
 */
final class Questions {
    static final int ANSWERS = 4;

    /** One question. The first of the answers is the true one; they are laid out in another order when they are asked. A dull one is asked only where there is little else to be asked. */
    record Question(String id, Text asks, List<Text> answers, boolean dull) {
    }

    private final ServerPlayerEntity p;
    private final Dreamer d;
    private final Home home;
    private final Random r;
    private final ServerStatHandler stats;
    private final List<Question> all = new ArrayList<>();

    private Questions(ServerPlayerEntity p, Home home, Random r) {
        this.p = p;
        this.d = DreamerState.of(p);
        this.home = home;
        this.r = r;
        this.stats = p.getStatHandler();
    }

    /** So many questions about the life of this player, those first that tell most of it, and none twice while there are others. */
    static List<Question> about(ServerPlayerEntity p, Home home, Random r, int n) {
        Questions q = new Questions(p, home, r);
        q.life();
        q.days();
        q.house();
        q.dreams();
        List<String> had = WakingData.words(q.d, "asked");
        Collections.shuffle(q.all, r);
        // what one dies of, whom one has tamed, what one digs and how long one has not slept is asked first, if there is anything to be asked
        List<String> first = List.of("killed_last", "tamed", "mined", "sleepless");
        q.all.sort(Comparator.comparingInt((Question a) -> (a.dull ? 4 : 0) + (had.contains(a.id) ? 2 : 0) + (first.contains(a.id) ? 0 : 1)));
        List<Question> out = new ArrayList<>(q.all.subList(0, Math.min(n, q.all.size())));
        Collections.shuffle(out, r);
        return out;
    }

    /** How many there would be. */
    static List<Question> every(ServerPlayerEntity p, Home home, Random r) {
        return about(p, home, r, Integer.MAX_VALUE);
    }

    // ------------------------------------------------------------------------------------------------ what is written down for it by day

    /** What nobody else counts: whom one tamed first, what one died of last, how many nights one has gone without sleep at the most. */
    static void init() {
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (entity instanceof ServerPlayerEntity player && Waking.ON != 0 && !SleepManager.isAsleep(player)) {
                Dreamer d = DreamerState.peek(player.getServer(), player.getUuid());
                if (d != null && d.awakened) {
                    NbtCompound life = life(d);
                    life.putString("death", cause(source));
                    Entity by = source.getAttacker();
                    if (by instanceof PlayerEntity who && who != player) {
                        life.putString("deathBy", "@" + who.getGameProfile().getName());
                    } else if (by != null && by != player) {
                        life.putString("deathBy", Registries.ENTITY_TYPE.getId(by.getType()).toString());
                    } else {
                        life.remove("deathBy");
                    }
                }
            }
        });
    }

    private static NbtCompound life(Dreamer d) {
        NbtCompound n = WakingData.of(d);
        if (!n.contains("life", NbtElement.COMPOUND_TYPE)) {
            n.put("life", new NbtCompound());
        }
        return n.getCompound("life");
    }

    /** Looks now and then into what the game and the diary of the day say, and keeps what they do not. */
    static void tick(MinecraftServer server) {
        if (Waking.ON == 0 || server.getTicks() % 40 != 17) {
            return;
        }
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            Dreamer d = DreamerState.peek(server, p.getUuid());
            if (d == null || !d.awakened || d.asleep) {
                continue;
            }
            NbtCompound had = WakingData.peek(d).getCompound("life");
            int nights = p.getStatHandler().getStat(Stats.CUSTOM.getOrCreateStat(Stats.TIME_SINCE_REST)) / 24000;
            if (nights > had.getInt("sleepless")) {
                life(d).putInt("sleepless", nights);
            }
            if (!had.contains("tamed")) {
                for (NbtCompound e : d.diary) {
                    if (e.getString("type").equals(com.windykindy49.dreamrift.core.DayDiary.TAMED) && !e.getString("data").isEmpty()) {
                        life(d).putString("tamed", first(p) ? e.getString("data") : "");
                        break;
                    }
                }
            }
        }
    }

    /** Whether nobody was tamed before the one who has just been: the game itself writes down when that was done for the first time. Where there was somebody of whom nothing is known here, it is not asked. */
    private static boolean first(ServerPlayerEntity p) {
        Advancement a = p.getServer().getAdvancementLoader().get(new Identifier("husbandry/tame_an_animal"));
        Date when = a == null ? null : p.getAdvancementTracker().getProgress(a).getEarliestProgressObtainDate();
        return when == null || System.currentTimeMillis() - when.getTime() < 120000L;
    }

    /** What one died of, in one of a few plain words. */
    static String cause(DamageSource s) {
        String name = s.getName();
        return s.isIn(DamageTypeTags.IS_FALL) ? "fall" : name.equals("lava") ? "lava" : s.isIn(DamageTypeTags.IS_FIRE) ? "fire" : s.isIn(DamageTypeTags.IS_DROWNING) ? "water" : s.isIn(DamageTypeTags.IS_EXPLOSION) ? "blast"
            : name.equals("starve") ? "hunger" : name.equals("outOfWorld") ? "void" : name.equals("inWall") || name.equals("cramming") ? "wall" : s.isIn(DamageTypeTags.IS_FREEZING) ? "cold" : name.equals("cactus") || name.equals("sweetBerryBush") ? "thorns"
            : s.isIn(DamageTypeTags.IS_LIGHTNING) ? "lightning" : s.getAttacker() != null ? "blow" : "other";
    }

    // ------------------------------------------------------------------------------------------------ putting them together

    private static Text ask(String id, Object... with) {
        return Text.translatable("talk.dreamrift.q." + id, with);
    }

    private static Text word(String id, Object... with) {
        return Text.translatable("talk.dreamrift.a." + id, with);
    }

    /** Asks it, if there are enough answers to choose from: the true one, and others that are not true and not the same. */
    private void add(String id, Text asks, Text right, Collection<Text> wrong) {
        this.add(id, asks, right, wrong, false);
    }

    private void add(String id, Text asks, Text right, Collection<Text> wrong, boolean dull) {
        List<Text> answers = new ArrayList<>(List.of(right));
        Set<String> had = new LinkedHashSet<>(List.of(right.getString()));
        for (Text t : wrong) {
            if (answers.size() < ANSWERS && had.add(t.getString())) {
                answers.add(t);
            }
        }
        if (answers.size() == ANSWERS) {
            this.all.add(new Question(id, asks, answers, dull));
        }
    }

    private int custom(Identifier what) {
        return this.stats.getStat(Stats.CUSTOM.getOrCreateStat(what));
    }

    /** What stands highest of this kind in the counts of the game; the others are such as stand well below it, or have never been counted. */
    private <T> void most(String id, StatType<T> type, java.util.function.Predicate<T> of, Function<T, Text> name, int least, List<T> common) {
        List<T> counted = new ArrayList<>();
        Map<T, Integer> n = new LinkedHashMap<>();
        for (Stat<T> s : type) {
            int v = this.stats.getStat(s);
            if (v > 0 && of.test(s.getValue())) {
                n.put(s.getValue(), v);
                counted.add(s.getValue());
            }
        }
        if (counted.isEmpty()) {
            return;
        }
        counted.sort(Comparator.comparingInt((T t) -> n.get(t)).reversed());
        T top = counted.get(0);
        int most = n.get(top);
        if (most < least || counted.size() > 1 && n.get(counted.get(1)) > most * 0.8) {
            return;
        }
        List<T> others = new ArrayList<>(counted.subList(1, Math.min(counted.size(), 8)));
        others.removeIf(t -> n.get(t) > most * 0.6);
        Collections.shuffle(others, this.r);
        List<T> more = new ArrayList<>(common);
        Collections.shuffle(more, this.r);
        more.removeIf(t -> t == top || n.getOrDefault(t, 0) > most * 0.6);
        others.addAll(more);
        this.add(id, ask(id), name.apply(top), others.stream().filter(t -> t != top).map(name).toList());
    }

    /** A count: nobody has to know it to the last one, only how large it is. */
    private void count(String id, int v) {
        List<Text> wrong = new ArrayList<>();
        if (v <= 5) {
            List<Integer> near = new ArrayList<>();
            for (int k = 0; k <= Math.max(5, v + 3); k++) {
                if (k != v) {
                    near.add(k);
                }
            }
            Collections.shuffle(near, this.r);
            near.forEach(k -> wrong.add(number(k)));
        } else {
            List<Double> by = new ArrayList<>(List.of(0.12, 0.3, 2.6, 6.0));
            Collections.shuffle(by, this.r);
            by.forEach(k -> wrong.add(number(round((int)Math.round(v * k)))));
        }
        this.add(id, ask(id), number(v <= 5 ? v : round(v)), wrong, v == 0);
    }

    /** Two figures are kept, and the rest are noughts. */
    static int round(int v) {
        int by = 1;
        while (v / by >= 100) {
            by *= 10;
        }
        return Math.max(1, Math.round((float)v / by)) * by;
    }

    private static Text number(int v) {
        return v == 0 ? word("none") : v < 20 ? Text.literal(Integer.toString(v)) : word("about", v);
    }

    // ------------------------------------------------------------------------------------------------ what he asks

    private static Text of(EntityType<?> t) {
        return t.getName();
    }

    private static final List<EntityType<?>> FOES = List.of(EntityType.ZOMBIE, EntityType.SKELETON, EntityType.CREEPER, EntityType.SPIDER, EntityType.ENDERMAN, EntityType.WITCH, EntityType.DROWNED, EntityType.PIGLIN, EntityType.BLAZE, EntityType.SLIME);
    private static final List<EntityType<?>> TAME = List.of(EntityType.WOLF, EntityType.CAT, EntityType.PARROT, EntityType.HORSE, EntityType.DONKEY, EntityType.LLAMA, EntityType.FOX, EntityType.ALLAY);
    private static final String[] CAUSES = {"fall", "lava", "fire", "water", "blast", "hunger", "void", "wall", "cold", "thorns", "lightning"};

    /** What one lives with and dies of. */
    private void life() {
        NbtCompound life = WakingData.peek(this.d).getCompound("life");
        int deaths = this.custom(Stats.DEATHS);
        List<Text> causes = new ArrayList<>();
        for (String c : CAUSES) {
            if (!c.equals(life.getString("death"))) {
                causes.add(word("death." + c));
            }
        }
        List<EntityType<?>> foes = new ArrayList<>(FOES);
        Collections.shuffle(foes, this.r);
        foes.stream().filter(t -> !Registries.ENTITY_TYPE.getId(t).toString().equals(life.getString("deathBy"))).limit(3).forEach(t -> causes.add(of(t)));
        Collections.shuffle(causes, this.r);
        if (deaths == 0) {
            this.add("killed_last", ask("killed_last"), word("death.never"), causes);
        } else if (life.contains("death") && !life.getString("death").equals("other")) {
            String by = life.getString("deathBy");
            Text right = by.startsWith("@") ? Text.literal(by.substring(1)) : by.isEmpty() ? word("death." + life.getString("death")) : EntityType.get(by).map(Questions::of).orElse(null);
            if (right != null) {
                // (whoever was thrown down by somebody has died of the fall and of him: the one is not offered beside the other)
                String also = life.getString("death");
                causes.removeIf(t -> t.getString().equals(word("death." + also).getString()));
                this.add("killed_last", ask("killed_last"), right, causes);
            }
        }
        this.count("deaths", deaths);
        this.most("killed", Stats.KILLED, t -> t != EntityType.PLAYER, Questions::of, 8, FOES);
        this.most("killed_by", Stats.KILLED_BY, t -> t != EntityType.PLAYER, Questions::of, 1, FOES);
        NbtList kills = this.d.memory.getList("kills", NbtElement.STRING_TYPE);
        if (!kills.isEmpty() && !kills.getString(0).startsWith("@")) {
            String last = kills.getString(0);
            Set<String> late = new LinkedHashSet<>();
            kills.forEach(k -> late.add(k.asString()));
            EntityType.get(last).ifPresent(t -> this.add("killed_latest", ask("killed_latest"), of(t), foes.stream().filter(f -> !late.contains(Registries.ENTITY_TYPE.getId(f).toString())).map(Questions::of).toList()));
        }
        List<EntityType<?>> tame = new ArrayList<>(TAME);
        Collections.shuffle(tame, this.r);
        if (life.contains("tamed")) {
            EntityType.get(life.getString("tamed")).ifPresent(t -> this.add("tamed", ask("tamed"), of(t), tame.stream().filter(o -> o != t).map(Questions::of).toList()));
        }
        this.count("bred", this.custom(Stats.ANIMALS_BRED));
        this.count("fish", this.custom(Stats.FISH_CAUGHT));
    }

    /** What one does all day. */
    private void days() {
        this.most("mined", Stats.MINED, b -> b.asItem() != Items.AIR, Block::getName, 64, List.of(Blocks.STONE, Blocks.DIRT, Blocks.DEEPSLATE, Blocks.NETHERRACK, Blocks.SAND, Blocks.OAK_LOG, Blocks.GRAVEL, Blocks.TUFF, Blocks.END_STONE));
        this.most("crafted", Stats.CRAFTED, i -> !i.getDefaultStack().isIn(ItemTags.PLANKS), Item::getName, 8,
            List.of(Items.STICK, Items.TORCH, Items.BREAD, Items.CHEST, Items.LADDER, Items.PAPER, Items.GLASS_PANE, Items.IRON_INGOT, Items.ARROW));
        this.most("eaten", Stats.USED, Item::isFood, Item::getName, 6, List.of(Items.BREAD, Items.COOKED_BEEF, Items.COOKED_PORKCHOP, Items.BAKED_POTATO, Items.GOLDEN_CARROT, Items.APPLE, Items.COOKED_CHICKEN, Items.COOKED_COD, Items.COOKIE));
        this.most("broken", Stats.BROKEN, i -> true, Item::getName, 1,
            List.of(Items.WOODEN_PICKAXE, Items.STONE_PICKAXE, Items.IRON_PICKAXE, Items.STONE_AXE, Items.IRON_SHOVEL, Items.STONE_SWORD, Items.BOW, Items.FISHING_ROD, Items.SHEARS, Items.DIAMOND_PICKAXE));
        Map<String, Integer> rode = new LinkedHashMap<>();
        Identifier[] ways = {Stats.BOAT_ONE_CM, Stats.HORSE_ONE_CM, Stats.MINECART_ONE_CM, Stats.PIG_ONE_CM, Stats.STRIDER_ONE_CM, Stats.AVIATE_ONE_CM};
        String[] names = {"entity.minecraft.boat", "entity.minecraft.horse", "entity.minecraft.minecart", "entity.minecraft.pig", "entity.minecraft.strider", "item.minecraft.elytra"};
        for (int i = 0; i < ways.length; i++) {
            rode.put(names[i], this.custom(ways[i]));
        }
        List<String> far = new ArrayList<>(rode.keySet());
        far.sort(Comparator.comparingInt((String s) -> rode.get(s)).reversed());
        if (rode.get(far.get(0)) > 20000 && rode.get(far.get(1)) < rode.get(far.get(0)) * 0.7) {
            List<String> rest = new ArrayList<>(far.subList(1, far.size()));
            Collections.shuffle(rest, this.r);
            this.add("rode", ask("rode"), Text.translatable(far.get(0)), rest.stream().map(s -> (Text)Text.translatable(s)).toList());
        }
        int days = this.custom(Stats.PLAY_TIME) / 24000;
        if (days >= 3) {
            this.count("days", days);
        }
        this.count("beds", this.custom(Stats.SLEEP_IN_BED));
        int sleepless = WakingData.peek(this.d).getCompound("life").getInt("sleepless");
        if (sleepless > 0) {
            this.count("sleepless", sleepless);
        }
    }

    /** What is about one's bed. */
    private void house() {
        if (this.home == null) {
            return;
        }
        BlockState bed = this.home.shot.was(this.home.bed);
        if (bed.getBlock() instanceof BedBlock b) {
            List<DyeColor> colours = new ArrayList<>(List.of(DyeColor.values()));
            colours.remove(b.getColor());
            Collections.shuffle(colours, this.r);
            this.add("bed", ask("bed"), Text.translatable("color.minecraft." + b.getColor().getName()), colours.stream().map(c -> (Text)Text.translatable("color.minecraft." + c.getName())).toList());
        }
        // what lies in the chest nearest to the bed, if it is one's own to look into
        this.home.shot.things(8).entrySet().stream().filter(e -> !e.getValue().getList("Items", NbtElement.COMPOUND_TYPE).isEmpty() && this.home.at(e.getKey()).getBlock() instanceof net.minecraft.block.AbstractChestBlock)
            .min(Comparator.comparingDouble((Map.Entry<BlockPos, NbtCompound> e) -> e.getKey().getSquaredDistance(this.home.bed))).ifPresent(e -> {
                Map<Item, Integer> in = new LinkedHashMap<>();
                for (NbtElement i : e.getValue().getList("Items", NbtElement.COMPOUND_TYPE)) {
                    ItemStack stack = ItemStack.fromNbt((NbtCompound)i);
                    in.merge(stack.getItem(), stack.getCount(), Integer::sum);
                }
                in.remove(Items.AIR);
                in.entrySet().stream().max(Map.Entry.comparingByValue()).ifPresent(top -> {
                    List<Item> others = new ArrayList<>(List.of(Items.COAL, Items.IRON_INGOT, Items.WHEAT, Items.STRING, Items.BONE, Items.COBBLESTONE, Items.OAK_LOG, Items.LEATHER, Items.REDSTONE, Items.GUNPOWDER, Items.WHITE_WOOL, Items.SAND));
                    others.removeAll(in.keySet());
                    Collections.shuffle(others, this.r);
                    this.add("chest", ask("chest"), top.getKey().getName(), others.stream().map(Item::getName).toList());
                });
            });
        for (String kind : new String[]{"cat", "wolf", "parrot"}) {
            for (Home.Soul s : this.home.folk(kind)) {
                if (s.n().containsUuid("Owner") && s.n().getUuid("Owner").equals(this.p.getUuid()) && s.n().contains("CustomName", NbtElement.STRING_TYPE)) {
                    Text name = Text.Serializer.fromJson(s.n().getString("CustomName"));
                    if (name != null && !name.getString().isBlank()) {
                        List<Text> others = new ArrayList<>();
                        for (int k = 0; k < 6; k++) {
                            others.add(Text.literal(misheard(name.getString(), k)));
                        }
                        this.add("pet", Text.translatable("talk.dreamrift.q.pet." + kind), Text.literal(name.getString()), others);
                        return;
                    }
                }
            }
        }
    }

    /** A name, nearly right: two letters changed about, one doubled, one left out. */
    private String misheard(String name, int k) {
        if (name.length() < 3) {
            return name + "aoeiuy".charAt(k % 6);
        }
        int at = 1 + this.r.nextInt(name.length() - 2);
        return switch (k % 3) {
            case 0 -> Oddities.swapped(name, new Random(this.r.nextLong()));
            case 1 -> name.substring(0, at) + name.charAt(at) + name.substring(at);
            default -> name.substring(0, at) + name.substring(at + 1);
        };
    }

    /** And what one dreams. */
    private void dreams() {
        this.count("mornings", this.d.count("false_mornings"));
        this.count("terror", this.d.count(MidnightItems.WINS));
        if (this.d.count("sleeps_begun") > 5) {
            this.count("sleeps", this.d.count("sleeps_begun"));
        }
        List<String> found = WakingData.words(this.d, "oddities");
        if (!found.isEmpty()) {
            List<String> never = new ArrayList<>(Oddities.ALL.keySet());
            never.removeAll(found);
            Collections.shuffle(never, this.r);
            this.add("odd", ask("odd"), Text.translatable("oddity.dreamrift." + found.get(0)), never.stream().limit(6).map(o -> (Text)Text.translatable("oddity.dreamrift." + o)).toList());
        }
        String beast = WakingData.peek(this.d).getString("beast");
        if (!beast.isEmpty()) {
            List<Text> others = new ArrayList<>();
            for (Beast.Kind k : Beast.Kind.values()) {
                if (!k.name().equals(beast)) {
                    others.add(word("beast." + k.name().toLowerCase(java.util.Locale.ROOT)));
                }
            }
            Collections.shuffle(others, this.r);
            this.add("beast", ask("beast"), word("beast." + beast.toLowerCase(java.util.Locale.ROOT)), others);
        }
    }
}
