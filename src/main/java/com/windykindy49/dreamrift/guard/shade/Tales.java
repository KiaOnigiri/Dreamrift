package com.windykindy49.dreamrift.guard.shade;

import com.windykindy49.dreamrift.guard.night.Grounds;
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
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.FuzzyTargeting;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.PersistentState;

/** Which stories have been told tonight, who sits and listens to one just now, and who is on the way home from one. Whoever listens does not think: their feet and their eyes are led from here. */
public final class Tales extends PersistentState {
    /** A page with fewer letters on it than this holds nobody. */
    public static int LETTERS = 40;
    /** Whoever has been let go is not called again for so many ticks, and whoever goes home is gone after so many. */
    private static final int LETS_BE = 200, GOES = 110;

    private static final Map<LivingEntity, StorytellerEntity> LISTEN = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<LivingEntity, Long> LET_BE = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<LivingEntity, Home> HOME = Collections.synchronizedMap(new WeakHashMap<>());

    /** By what a story is known again, and by how many it has been heard on which day. */
    private final Map<Long, Told> told = new HashMap<>();

    private record Told(long day, int by) {
    }

    private static final class Home {
        private final Vec3d from;
        private int walks;

        private Home(Vec3d from) {
            this.from = from;
        }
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
    static int room(ServerWorld world, Story story) {
        Told t = of(world.getServer()).told.get(story.sign());
        int gone = t == null || t.day() != Grounds.day(world) ? 0 : t.by();
        if (!LISTEN.isEmpty()) {
            synchronized (LISTEN) {
                for (StorytellerEntity by : LISTEN.values()) {
                    gone += by.story().sign() == story.sign() ? 1 : 0;
                }
            }
        }
        return Math.max(0, story.pages().size() - gone);
    }

    /** So many more have heard it tonight. */
    static void heard(ServerWorld world, Story story, int more) {
        Tales t = of(world.getServer());
        long day = Grounds.day(world);
        t.told.values().removeIf(d -> d.day() != day);
        t.told.merge(story.sign(), new Told(day, more), (a, b) -> new Told(day, a.by() + b.by()));
        t.markDirty();
    }

    /** As if nobody had heard anything yet, for checks. */
    static void forget(ServerWorld world) {
        of(world.getServer()).told.clear();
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
        e.getNavigation().stop();
    }

    /** They get up, and are as they were. */
    static void rises(MobEntity e, StorytellerEntity by) {
        if (LISTEN.remove(e, by)) {
            LET_BE.put(e, e.getWorld().getTime() + LETS_BE);
        }
    }

    /** They have heard it to the end, and have nothing more to look for here tonight. */
    static void home(MobEntity e, StorytellerEntity by, Vec3d from) {
        rises(e, by);
        HOME.put(e, new Home(from));
    }

    /** One tick of somebody who does not think for themselves just now. Says whether they are one. */
    public static boolean leads(MobEntity e) {
        if (LISTEN.isEmpty() && HOME.isEmpty() || !(e.getWorld() instanceof ServerWorld w)) {
            return false;
        }
        StorytellerEntity by = LISTEN.get(e);
        if (by != null) {
            if (by.isRemoved() || by.getWorld() != w) {
                rises(e, by);
                return false;
            }
            quiet(e);
            by.leads(e);
            return true;
        }
        Home h = HOME.get(e);
        if (h == null) {
            return false;
        }
        quiet(e);
        if (h.walks++ % 30 == 0) {
            Vec3d to = e instanceof PathAwareEntity p ? FuzzyTargeting.findFrom(p, 16, 5, h.from) : null;
            if (to != null) {
                e.getNavigation().startMovingTo(to.x, to.y, to.z, 0.9);
            }
        }
        walks(e);
        if (h.walks > GOES) {
            HOME.remove(e);
            LET_BE.put(e, w.getTime() + LETS_BE * 3L);
            if (e.hasCustomName() || e.isPersistent() || e.cannotDespawn()) {
                return true;                                                     // (whoever belongs to somebody, or has something of somebody's, only stops where they are)
            }
            w.spawnParticles(ModParticles.DREAM_DUST, e.getX(), e.getBodyY(0.5), e.getZ(), 14, e.getWidth() * 0.4, e.getHeight() * 0.3, e.getWidth() * 0.4, 0.01);
            w.playSound(null, e.getX(), e.getY(), e.getZ(), ShadeGuards.STORY_GONE, SoundCategory.NEUTRAL, 0.5F, 0.9F + w.random.nextFloat() * 0.2F);
            e.discard();
        }
        return true;
    }

    private static void quiet(MobEntity e) {
        if (e.getTarget() != null) {
            e.setTarget(null);
        }
        if (e instanceof CreeperEntity c) {
            c.setFuseSpeed(-1);
        }
        if (e instanceof com.windykindy49.dreamrift.entity.SleeplessEntity s) {
            s.onFoot();
        }
    }

    /** The feet go on by themselves. */
    static void walks(MobEntity e) {
        e.getNavigation().tick();
        e.getMoveControl().tick();
        e.getLookControl().tick();
        e.getJumpControl().tick();
    }

    /** And stand still, or lie before them; the eyes are where the story is. */
    static void stays(MobEntity e, Vec3d eyes) {
        e.getNavigation().stop();
        e.forwardSpeed = 0.0F;
        e.sidewaysSpeed = 0.0F;
        e.upwardSpeed = 0.0F;
        e.setJumping(false);
        e.getLookControl().lookAt(eyes.x, eyes.y, eyes.z, 30.0F, 30.0F);
        e.getLookControl().tick();
        float yaw = (float)Math.toDegrees(MathHelper.atan2(eyes.z - e.getZ(), eyes.x - e.getX())) - 90.0F;
        e.setYaw(MathHelper.stepUnwrappedAngleTowards(e.getYaw(), yaw, 12.0F));
        e.bodyYaw = e.getYaw();
    }

    static void init() {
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
