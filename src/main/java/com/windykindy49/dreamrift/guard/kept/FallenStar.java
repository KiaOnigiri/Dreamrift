package com.windykindy49.dreamrift.guard.kept;

import com.windykindy49.dreamrift.core.BorrowedNight;
import com.windykindy49.dreamrift.core.Deeds;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.guard.Still;
import com.windykindy49.dreamrift.guard.night.Grounds;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModParticles;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameRules;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;

/**
 * Now and then, on a clear night, a star comes down not far from somebody. It lies in its crater till the morning and cools, and as long as it is hot nobody can pick it up; but it can be broken up, and there are those
 * who come to do that. What is left of it when the sun rises belongs to whoever goes and gets it. The ground closes behind it, and whoever has not gone there has lost nothing.
 */
public final class FallenStar extends PersistentState implements Comers.Prize {
    /** On one clear night of so many one comes down, 0 never does; of how many pieces it is. */
    public static int EVERY = 8, PIECES = 12;
    /** How near to somebody it comes down, and how far from them at the most, in blocks. */
    public static double NEAR = 36.0, FAR = 62.0;
    /** The first come for it so many ticks after it has fallen, and more of them every so many ticks, but never more at once than this. */
    public static int FIRST = 260, THEN = 900, MOST = 9;
    /** While somebody is as near as this, in blocks, those who come do so in person; else it is gone by itself, a piece in so many ticks. */
    public static double WATCH = 48.0;
    public static int DWINDLES = 700;
    /** As far as this round it nothing can be broken or set by anybody while it is hot, in blocks; 0 and everything can. */
    public static int STILL = 16;
    /** For how long one sees it come down, in ticks. */
    public static final int FALLS_FOR = 64;
    /** Four sips of a moth are a piece. */
    private static final int SIPS = 4;

    static final int NONE = 0, FALLS = 1, LIES = 2, COLD = 3;

    private int phase, since, left, sips, next, alone;
    private long rolled = -1L, day = -1L, last = -100L;
    private int hour = -1;
    private Crater crater;
    /** Those of nights long past that nobody has been near since: each closes as soon as somebody is. */
    private final List<Crater> old = new ArrayList<>();
    private BlockPos ground;
    private Comers comers;
    private FallenStarEntity seen;
    private ServerWorld world;
    /** For checks: the next tick is the hour. */
    static boolean hurry;

    private FallenStar() {
    }

    public static FallenStar of(MinecraftServer server) {
        ServerWorld w = server.getOverworld();
        FallenStar s = w.getPersistentStateManager().getOrCreate(n -> read(w, n), FallenStar::new, "dreamrift_fallen_star");
        s.world = w;
        return s;
    }

    static FallenStar read(ServerWorld w, NbtCompound n) {
        FallenStar s = new FallenStar();
        s.phase = n.getInt("phase");
        s.since = n.getInt("since");
        s.left = n.getInt("left");
        s.next = n.getInt("next");
        s.rolled = n.getLong("rolled");
        s.day = n.getLong("day");
        s.last = n.contains("last") ? n.getLong("last") : -100L;
        s.hour = n.getInt("hour");
        s.crater = n.contains("crater") ? Crater.read(w, n.getCompound("crater")) : null;
        s.ground = n.contains("ground") ? BlockPos.fromLong(n.getLong("ground")) : null;
        for (NbtElement e : n.getList("old", NbtElement.COMPOUND_TYPE)) {
            s.old.add(Crater.read(w, (NbtCompound)e));
        }
        return s;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound n) {
        n.putInt("phase", this.phase);
        n.putInt("since", this.since);
        // (whoever has a piece of it in their sack while the world is shut is gone when it opens again, and the piece is where it was)
        n.putInt("left", this.comers == null ? this.left : Math.max(this.left, Math.min(PIECES, this.left + this.comers.carried())));
        n.putInt("next", this.next);
        n.putLong("rolled", this.rolled);
        n.putLong("day", this.day);
        n.putLong("last", this.last);
        n.putInt("hour", this.hour);
        if (this.crater != null) {
            n.put("crater", this.crater.write());
        }
        if (this.ground != null) {
            n.putLong("ground", this.ground.asLong());
        }
        NbtList list = new NbtList();
        this.old.forEach(c -> list.add(c.write()));
        n.put("old", list);
        return n;
    }

    static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> of(server).tick());
        Still.by((world, pos, what, set) -> {
            if (world.getRegistryKey() != World.OVERWORLD || STILL <= 0) {
                return null;
            }
            if (world instanceof ServerWorld w) {
                FallenStar s = of(w.getServer());
                return s.crater != null && near(s.crater.floor, pos) && s.crater.here(w) ? NO : null;
            }
            // (whoever plays sees it lie there: they need not ask)
            Box about = new Box(pos).expand(STILL + 1.0, STILL * 2.0 + 1.0, STILL + 1.0);
            return world.getEntitiesByClass(FallenStarEntity.class, about, e -> e.state() == FallenStarEntity.HOT && near(e.getBlockPos(), pos)).isEmpty() ? null : NO;
        });
    }

    private static final String NO = "message.dreamrift.fallen_star.still";

    /** Whether this is as near to it as that nothing can be built or dug here while it is hot, nor while the ground closes. */
    private static boolean near(BlockPos star, BlockPos pos) {
        int dx = pos.getX() - star.getX(), dz = pos.getZ() - star.getZ();
        return dx * dx + dz * dz <= STILL * STILL && Math.abs(pos.getY() - star.getY()) <= STILL * 2;
    }

    // ---- as those who come see it
    @Override
    public Vec3d at() {
        return this.crater == null ? Vec3d.ofCenter(this.ground) : Vec3d.ofBottomCenter(this.crater.floor).add(0.0, 0.4, 0.0);
    }

    @Override
    public int left() {
        return this.left;
    }

    @Override
    public int takes(int n) {
        int had = Math.min(n, this.left);
        this.left -= had;
        this.shows();
        return had;
    }

    /** A moth takes a grain at a time. */
    private int sip() {
        if (++this.sips >= SIPS) {
            this.sips = 0;
            return this.takes(1);
        }
        return 0;
    }

    @Override
    public void back(int n) {
        this.left = Math.min(PIECES, this.left + n);
        this.shows();
    }

    @Override
    public ParticleEffect spark() {
        return KeptThings.SPARK;
    }

    int phase() {
        return this.phase;
    }

    Comers comers() {
        return this.comers;
    }

    Crater crater() {
        return this.crater;
    }

    // ------------------------------------------------------------------------------------------------ the tick

    private void tick() {
        ServerWorld w = this.world;
        if (!this.old.isEmpty() && w.getTime() % 4L == 0L && this.old.stream().anyMatch(c -> c.here(w))) {
            this.old.removeIf(c -> c.here(w) && c.heals(w, 8));
            this.markDirty();
        }
        switch (this.phase) {
            case NONE -> {
                if (w.getTime() % 20L == 3L || hurry) {
                    this.waits(w);
                }
            }
            case FALLS -> {
                if (++this.since >= FALLS_FOR) {
                    this.lands(w);
                }
            }
            case LIES -> this.lies(w);
            default -> this.closes(w);
        }
    }

    private static boolean clear(ServerWorld w) {
        return !w.isRaining() && !BorrowedNight.nailed(w.getServer()) && w.getGameRules().getBoolean(GameRules.DO_DAYLIGHT_CYCLE);
    }

    /** Once an evening it is settled whether one comes down tonight, and when. */
    private void waits(ServerWorld w) {
        long today = Grounds.day(w), tod = w.getTimeOfDay() % 24000L;
        if (tod < 13400L || tod > 21500L) {
            return;
        }
        if (this.rolled != today) {
            this.rolled = today;
            this.hour = EVERY > 0 && (today < this.last || today - this.last > EVERY / 2) && w.random.nextInt(EVERY) == 0 ? 13600 + w.random.nextInt(4400) : -1;
            this.markDirty();
        }
        boolean now = hurry || this.hour >= 0 && tod >= this.hour && tod < this.hour + 2400;
        hurry = false;
        if (!now || !clear(w)) {
            return;
        }
        List<ServerPlayerEntity> under = new ArrayList<>();
        for (ServerPlayerEntity p : w.getPlayers()) {
            Dreamer d = DreamerState.peek(w.getServer(), p.getUuid());
            if (d != null && d.awakened && p.isAlive() && !p.isSpectator() && !SleepManager.isAsleep(p) && w.isSkyVisible(BlockPos.ofFloored(p.getEyePos()))) {
                under.add(p);
            }
        }
        if (under.isEmpty()) {
            return;
        }
        BlockPos spot = Crater.spot(w, under.get(w.random.nextInt(under.size())), NEAR, FAR, 6);
        if (spot != null) {
            this.falls(w, spot);
        }
    }

    /** One comes down here. */
    void falls(ServerWorld w, BlockPos spot) {
        this.phase = FALLS;
        this.since = 0;
        this.left = Math.max(1, PIECES);
        this.sips = this.alone = 0;
        this.next = FIRST;
        this.ground = spot.toImmutable();
        this.hour = -1;
        this.day = this.last = Grounds.day(w);
        this.crater = null;
        this.comers = null;
        this.markDirty();
        this.seen = null;
        this.it(w);
        Vec3d at = Vec3d.ofCenter(spot);
        for (ServerPlayerEntity p : w.getPlayers()) {
            if (p.squaredDistanceTo(at) < 160.0 * 160.0) {
                // (it is heard where one stands: the sky is everywhere)
                p.playSound(KeptThings.FALLS, SoundCategory.WEATHER, 1.0F, 1.0F);
            }
        }
    }

    private void lands(ServerWorld w) {
        if (!Ground.lies(w, this.ground)) {
            this.over();
            return;
        }
        this.phase = LIES;
        this.since = 0;
        this.crater = Crater.dig(w, this.ground);
        this.comers = new Comers();
        this.markDirty();
        Vec3d at = this.at();
        w.playSound(null, at.x, at.y, at.z, KeptThings.LANDS, SoundCategory.WEATHER, 6.0F, 1.0F);
        w.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, at.x, at.y + 1.0, at.z, 1, 0.0, 0.0, 0.0, 0.0);
        w.spawnParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y + 1.0, at.z, 60, 2.0, 0.8, 2.0, 0.06);
        w.spawnParticles(KeptThings.SPARK, at.x, at.y + 1.0, at.z, 80, 1.6, 1.0, 1.6, 0.25);
        for (net.minecraft.entity.LivingEntity e : w.getEntitiesByClass(net.minecraft.entity.LivingEntity.class, new Box(this.ground).expand(7.0), x -> x.isAlive())) {
            // nobody is the worse for it, only thrown back
            Vec3d off = e.getPos().subtract(at).multiply(1.0, 0.0, 1.0).normalize();
            e.addVelocity(off.x * 0.9, 0.45, off.z * 0.9);
            e.velocityModified = true;
        }
        this.shows();
    }

    /** The star as it is seen there: whoever comes back to the place finds it set down anew. Null while nobody is about, or nothing is left of it. */
    private FallenStarEntity it(ServerWorld w) {
        if (this.seen != null && !this.seen.isRemoved() && this.seen.getWorld() == w) {
            return this.seen;
        }
        this.seen = null;
        if (this.left > 0 && w.shouldTickEntity(this.ground)) {
            boolean lifted = this.crater == null && this.phase == COLD;
            this.seen = new FallenStarEntity(w, lifted ? Vec3d.ofBottomCenter(this.ground.up()) : Vec3d.ofBottomCenter(this.ground.down(2)));
            this.seen.shows(this.left, this.state());
            w.spawnEntity(this.seen);
        }
        return this.seen;
    }

    private byte state() {
        return this.phase == COLD ? FallenStarEntity.COLD : this.phase == LIES ? FallenStarEntity.HOT : FallenStarEntity.FALLING;
    }

    private void shows() {
        this.markDirty();
        FallenStarEntity e = this.it(this.world);
        if (e != null && this.left <= 0) {
            e.discard();
        } else if (e != null) {
            e.shows(this.left, this.state());
        }
    }

    private void lies(ServerWorld w) {
        this.since++;
        if (w.getTime() % 5L != 0L) {
            return;
        }
        long tod = w.getTimeOfDay() % 24000L;
        if (Grounds.day(w) != this.day || tod >= 23000L || tod < 12500L || this.left <= 0 && (this.comers == null || this.comers.loaded() == 0)) {
            this.cools(w);
            return;
        }
        if (this.crater == null || !this.crater.here(w)) {
            this.dwindles();
            return;
        }
        Vec3d at = this.at();
        if (this.comers == null) {
            this.comers = new Comers();
        }
        this.it(w);
        boolean up = false;
        for (ServerPlayerEntity p : w.getPlayers()) {
            if (p.isAlive() && !p.isSpectator() && !SleepManager.isAsleep(p)) {
                double far = p.squaredDistanceTo(at);
                up |= far < WATCH * WATCH;
                if (far < 24.0 * 24.0 && w.getTime() % 40L == 0L) {
                    Sonnik.learn(p, "guard_star");
                }
            }
        }
        if (!up) {
            // (whoever comes back later has a moment to look about)
            this.next = Math.max(this.next, this.since + 100);
            this.dwindles();
            return;
        }
        this.alone = 0;
        if (w.getDifficulty() != Difficulty.PEACEFUL && this.left > 0 && this.since >= this.next) {
            this.next = this.since + THEN;
            this.comes(w, Math.max(0, this.since - FIRST) / THEN);
        }
        this.comers.tick(w, this);
        if (w.random.nextInt(3) == 0) {
            w.spawnParticles(KeptThings.SPARK, at.x, at.y + 0.5, at.z, 1, 0.5, 0.3, 0.5, 0.02);
        }
    }

    /** Where nobody is, somebody comes all the same; only nobody sees them. */
    private void dwindles() {
        if ((this.alone += 5) >= DWINDLES) {
            this.alone = 0;
            this.takes(1);
        }
    }

    /** Thieves first, moths with every other lot, and later in the night the Sleepless as well. {@code n}: how late it is. */
    void comes(ServerWorld w, int n) {
        this.markDirty();
        int thieves = Math.min(5, 2 + n / 2), sleepless = n < 2 ? 0 : 1 + (n - 2) / 3, moths = n % 2 == 0 ? 2 : 0;
        for (int i = 0; i < thieves && this.comers.here() < MOST; i++) {
            this.comers.walks(w, KeptThings.SACK_THIEF, this, 1, 40);
        }
        for (int i = 0; i < sleepless && this.comers.here() < MOST; i++) {
            this.comers.walks(w, ModEntities.SLEEPLESS, this, 2, 100);
        }
        for (int i = 0; i < moths && this.comers.here() < MOST; i++) {
            this.comers.flies(w, ModEntities.DREAM_MOTH, new Sips(this), 120);
        }
        Vec3d at = this.at();
        w.playSound(null, at.x, at.y, at.z, KeptThings.THEY_COME, SoundCategory.HOSTILE, 1.6F, 0.95F + w.random.nextFloat() * 0.1F);
    }

    /** What it is to a moth. */
    private record Sips(FallenStar star) implements Comers.Prize {
        @Override
        public Vec3d at() {
            return this.star.at();
        }

        @Override
        public int left() {
            return this.star.left();
        }

        @Override
        public int takes(int n) {
            return this.star.sip();
        }

        @Override
        public void back(int n) {
        }

        @Override
        public ParticleEffect spark() {
            return this.star.spark();
        }
    }

    // ------------------------------------------------------------------------------------------------ the morning

    private void cools(ServerWorld w) {
        if (this.comers != null) {
            this.comers.off(w);
        }
        this.phase = COLD;
        this.since = 0;
        this.shows();
        if (this.crater != null && this.crater.here(w)) {
            Vec3d at = this.at();
            w.playSound(null, at.x, at.y, at.z, this.left > 0 ? KeptThings.COOLS : KeptThings.GONE, SoundCategory.BLOCKS, 2.0F, 1.0F);
            w.spawnParticles(ParticleTypes.CLOUD, at.x, at.y + 0.6, at.z, 24, 0.8, 0.3, 0.8, 0.02);
        }
    }

    /** The ground closes, and what is left lies on it. */
    private void closes(ServerWorld w) {
        if (this.crater != null) {
            if (!this.crater.here(w)) {
                if (this.evening(w)) {
                    this.remembers(this.crater);
                    this.over();
                }
                return;
            }
            this.it(w);
            if (++this.since > 30 && this.since % 2 == 0) {
                FallenStarEntity e = this.it(w);
                boolean whole = this.crater.heals(w, 4);
                this.markDirty();
                if (e != null) {
                    double top = this.ground.getY() + 1.0;
                    e.setPosition(e.getX(), Math.min(top, e.getY() + 0.12), e.getZ());
                }
                if (whole) {
                    this.crater = null;
                    if (e != null) {
                        e.setPosition(e.getX(), this.ground.getY() + 1.0, e.getZ());
                    }
                    w.spawnParticles(ModParticles.DREAM_DUST, this.ground.getX() + 0.5, this.ground.getY() + 1.2, this.ground.getZ() + 0.5, 24, 1.8, 0.2, 1.8, 0.01);
                }
            }
            return;
        }
        // it lies there till the evening
        if (this.left <= 0 || this.evening(w)) {
            this.over();
        } else if (w.getTime() % 20L == 0L) {
            this.it(w);
        }
    }

    /** Whether a whole day has gone by since. */
    private boolean evening(ServerWorld w) {
        long tod = w.getTimeOfDay() % 24000L;
        return Grounds.day(w) != this.day && tod > 12500L && tod < 22000L;
    }

    private void over() {
        if (this.seen != null) {
            this.seen.discard();
            this.seen = null;
        }
        this.phase = NONE;
        this.crater = null;
        this.comers = null;
        this.left = 0;
        this.markDirty();
    }

    /** Somebody picks it up. */
    boolean picked(ServerPlayerEntity p) {
        if (this.phase != COLD || this.left <= 0) {
            return false;
        }
        p.getInventory().offerOrDrop(new ItemStack(KeptThings.STAR));
        p.getInventory().offerOrDrop(new ItemStack(KeptThings.SPLINTER_ITEM, (this.left + 1) / 2));
        Deeds.grant(p, "star_kept");
        this.left = 0;
        this.markDirty();
        return true;
    }

    BlockPos ground() {
        return this.ground;
    }

    FallenStarEntity seen() {
        return this.seen;
    }

    /** A hole that has still to close. */
    void remembers(Crater c) {
        this.old.add(c);
        this.markDirty();
    }
}
