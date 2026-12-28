package com.windykindy49.dreamrift.guard.shade;

import com.windykindy49.dreamrift.guard.Mind;
import com.windykindy49.dreamrift.guard.night.Grounds;
import com.windykindy49.dreamrift.quiet.QuietWorld;
import com.windykindy49.dreamrift.registry.ModParticles;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;

/** Which stories have been told tonight, who sits and listens to one just now, and who is on the way home from one. Where their feet take them meanwhile is a matter of their {@link Mind}, as with every guard. */
public final class Tales extends PersistentState {
    /** A page with fewer letters on it than this holds nobody. */
    public static int LETTERS = 40;
    /** Whoever has been let go is not called again for so many ticks, and whoever goes home is gone after so many. */
    private static final int LETS_BE = 200, GOES = 110;

    private static final Map<LivingEntity, StorytellerEntity> LISTEN = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<LivingEntity, Long> LET_BE = Collections.synchronizedMap(new WeakHashMap<>());
    /** Who is on the way home, and till when. */
    private static final Map<MobEntity, Long> HOME = Collections.synchronizedMap(new WeakHashMap<>());

    /** By what a story is known again, and by how many it has been heard on which day. */
    private final Map<Long, Told> told = new HashMap<>();

    private record Told(long day, int by) {
    }

    /** What has been told on an island where somebody keeps a watch: by the island and by the story, by how many it has been heard there. Nobody at home has heard any of it, and it is gone with the night. */
    private static final Map<Here, Integer> NIGHT = new HashMap<>();

    private record Here(int place, long sign) {
    }

    /** On which island this is; -1 for anywhere else. */
    private static int place(World world, BlockPos at) {
        return QuietWorld.is(world) ? QuietWorld.placeAt(at.getX()) : -1;
    }

    /** A watch is over. */
    public static void over(int place) {
        NIGHT.keySet().removeIf(h -> h.place == place);
    }

    // ------------------------------------------------------------------------------------------------ what is in a book

    /** What a book has to tell: its pages, but for those with next to nothing on them and those that say what another has said; and by what one knows it again, whoever has copied it and under whatever name. */
    public record Story(long sign, List<String> pages) {
        public static final Story NONE = new Story(0L, List.of());

        static Story of(ItemStack book, int most) {
            if (!book.isOf(Items.WRITTEN_BOOK) || !book.hasNbt()) {
                return NONE;
            }
            List<String> pages = new ArrayList<>();
            Set<String> said = new HashSet<>();
            StringBuilder all = new StringBuilder();
            for (NbtElement e : book.getNbt().getList("pages", NbtElement.STRING_TYPE)) {
                String page = read(e.asString()), bare = bare(page);
                if (pages.size() < most && bare.length() >= LETTERS && said.add(bare)) {
                    pages.add(page);
                    all.append(bare).append('\n');
                }
            }
            long sign = 1125899906842597L;
            for (int i = 0; i < all.length(); i++) {
                sign = 31L * sign + all.charAt(i);
            }
            return pages.isEmpty() ? NONE : new Story(sign, List.copyOf(pages));
        }

        private static String read(String page) {
            try {
                Text text = Text.Serializer.fromLenientJson(page);
                return text == null ? "" : text.getString();
            } catch (RuntimeException e) {
                return page;
            }
        }

        private static String bare(String page) {
            StringBuilder s = new StringBuilder();
            page.toLowerCase(Locale.ROOT).codePoints().filter(Character::isLetterOrDigit).forEach(s::appendCodePoint);
            return s.toString();
        }
    }

    // ------------------------------------------------------------------------------------------------ what has been told

    private static Tales of(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(Tales::read, Tales::new, "dreamrift_tales");
    }

    private static Tales read(NbtCompound n) {
        Tales t = new Tales();
        for (NbtElement e : n.getList("told", NbtElement.COMPOUND_TYPE)) {
            t.told.put(((NbtCompound)e).getLong("sign"), new Told(((NbtCompound)e).getLong("day"), ((NbtCompound)e).getInt("by")));
        }
        return t;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound n) {
        NbtList list = new NbtList();
        this.told.forEach((sign, told) -> {
            NbtCompound c = new NbtCompound();
            c.putLong("sign", sign);
            c.putLong("day", told.day());
            c.putInt("by", told.by());
            list.add(c);
        });
        n.put("told", list);
        return n;
    }

    /** For how many there is still a place tonight in this story, wherever it is told: it has as many as it has pages, and whoever sits before one of its books just now has theirs. By the first light all are free again. */
    static int room(ServerWorld world, BlockPos at, Story story) {
        int place = place(world, at), gone;
        if (place >= 0) {
            gone = NIGHT.getOrDefault(new Here(place, story.sign()), 0);
        } else {
            Told t = of(world.getServer()).told.get(story.sign());
            gone = t == null || t.day() != Grounds.morning(world) ? 0 : t.by();
        }
        if (!LISTEN.isEmpty()) {
            synchronized (LISTEN) {
                for (StorytellerEntity by : LISTEN.values()) {
                    gone += by.story().sign() == story.sign() && place(by.getWorld(), by.getPos()) == place ? 1 : 0;
                }
            }
        }
        return Math.max(0, story.pages().size() - gone);
    }

    /** So many more have heard it tonight. */
    static void heard(ServerWorld world, BlockPos at, Story story, int more) {
        int place = place(world, at);
        if (place >= 0) {
            NIGHT.merge(new Here(place, story.sign()), more, Integer::sum);
            return;
        }
        Tales t = of(world.getServer());
        long day = Grounds.morning(world);
        t.told.values().removeIf(d -> d.day() != day);
        t.told.merge(story.sign(), new Told(day, more), (a, b) -> new Told(day, a.by() + b.by()));
        t.markDirty();
    }

    /** As if nobody had heard anything yet, for checks. */
    static void forget(ServerWorld world) {
        of(world.getServer()).told.clear();
        NIGHT.clear();
        LET_BE.clear();
    }

    // ------------------------------------------------------------------------------------------------ whoever listens

    /** Whether somebody sits and listens, or has heard a story to its end and goes home: they are nobody's enemy then, and no guard lays a hand on them. */
    public static boolean listens(Entity e) {
        return !LISTEN.isEmpty() && LISTEN.containsKey(e) || !HOME.isEmpty() && HOME.containsKey(e);
    }

    /** Whether somebody may be called: they are not called already, nor have they only just been let go. */
    static boolean free(LivingEntity e) {
        Long till = LET_BE.get(e);
        return !listens(e) && (till == null || till <= e.getWorld().getTime());
    }

    static void sits(MobEntity e, StorytellerEntity by) {
        LISTEN.put(e, by);
        e.setTarget(null);
        e.setAttacking(false);
        e.clearActiveItem();
    }

    /** They get up, and are as they were. */
    static void rises(MobEntity e, StorytellerEntity by) {
        if (LISTEN.remove(e, by)) {
            LET_BE.put(e, e.getWorld().getTime() + LETS_BE);
            if (Mind.busy(e)) {
                Mind.of(e).release();
            }
        }
    }

    /** They have heard it to the end, and have nothing more to look for here tonight. */
    static void home(MobEntity e, StorytellerEntity by, Vec3d from) {
        rises(e, by);
        HOME.put(e, e.getWorld().getTime() + GOES);
        Mind.of(e).turn(from, GOES + 10);
    }

    /** Whoever has gone far enough is gone. Whoever belongs to somebody, or has something of somebody's, only stops where they are. */
    private static void goes() {
        if (HOME.isEmpty()) {
            return;
        }
        for (Map.Entry<MobEntity, Long> h : List.copyOf(HOME.entrySet())) {
            MobEntity e = h.getKey();
            if (e.isRemoved() || !e.isAlive() || !(e.getWorld() instanceof ServerWorld w)) {
                HOME.remove(e);
            } else if (w.getTime() >= h.getValue()) {
                HOME.remove(e);
                LET_BE.put(e, w.getTime() + LETS_BE * 3L);
                Mind mind = Mind.of(e);
                if (mind.belongs()) {
                    mind.release();
                    continue;
                }
                w.spawnParticles(ModParticles.DREAM_DUST, e.getX(), e.getBodyY(0.5), e.getZ(), 14, e.getWidth() * 0.4, e.getHeight() * 0.3, e.getWidth() * 0.4, 0.01);
                w.playSound(null, e.getX(), e.getY(), e.getZ(), ShadeGuards.STORY_GONE, SoundCategory.NEUTRAL, 0.5F, 0.9F + w.random.nextFloat() * 0.2F);
                mind.leave();
            }
        }
    }

    static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> goes());
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> NIGHT.clear());
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((e, source, amount) -> {
            if (amount > 0.0F && e instanceof MobEntity m && !(LISTEN.isEmpty() && HOME.isEmpty())) {
                HOME.remove(e);
                StorytellerEntity by = LISTEN.get(e);
                if (by != null) {
                    by.disturbed(m, source.getAttacker() instanceof LivingEntity a ? a : null);
                }
            }
            return true;
        });
    }
}
