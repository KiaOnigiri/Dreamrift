package com.windykindy49.dreamrift.guard.kept;

import com.windykindy49.dreamrift.core.Deeds;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.guard.Still;
import com.windykindy49.dreamrift.guard.night.Grounds;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModParticles;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;

/**
 * What becomes of a flower that opens once. Night after night it grows a little; when it has a bud it waits for a full moon, and for somebody to be about. Then it is open till the morning, and whatever has a nose
 * comes for what is in it. In the morning it is withered, and holds what is left.
 */
public final class OneNightFlowerEntity extends BlockEntity implements Comers.Prize {
    /** How many nights it takes to have a bud, and how many drops of nectar there are in it when it opens. */
    public static int GROWS = 7, DROPS = 12;
    /** The first come for it so many ticks after it has opened, and more of them every so many ticks, but never more at once than this. */
    public static int FIRST = 300, THEN = 900, MOST = 9;
    /** While somebody is as near as this, in blocks, those who come do so in person; else what is in it is gone by itself, a drop in so many ticks. */
    public static double WATCH = 48.0;
    public static int DWINDLES = 700;
    /** As far as this round it nothing can be broken or set by anybody while it is open, in blocks; 0 and everything can. */
    public static int STILL = 16;
    /** How far from another one it has to be planted, in blocks. */
    public static int APART = 32;
    /** So many drops fill a bottle; for so many sleeps whoever drinks that has quiet dreams. */
    public static int BOTTLE = 4;
    /** Three sips of a moth are a drop. */
    private static final int SIPS = 3;
    private static final String NO = "message.dreamrift.one_night_flower.still";
    /** Every one that is about, on either side. */
    private static final Set<OneNightFlowerEntity> ALL = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

    private UUID owner;
    private long planted = -1L, night = -1L;
    private int left, sips, since, next, alone;
    private boolean blooms;
    private Comers comers;
    /** For checks: it opens whatever the moon is like. */
    static boolean hurry;

    public OneNightFlowerEntity(BlockPos pos, BlockState state) {
        super(KeptThings.FLOWER_ENTITY, pos, state);
    }

    static void init() {
        Still.by((world, pos, what, set) -> {
            if (STILL <= 0 || ALL.isEmpty()) {
                return null;
            }
            synchronized (ALL) {
                for (OneNightFlowerEntity e : ALL) {
                    if (e.getWorld() == world && !e.isRemoved() && OneNightFlower.open(e.getCachedState())) {
                        int dx = pos.getX() - e.pos.getX(), dz = pos.getZ() - e.pos.getZ();
                        if (dx * dx + dz * dz <= STILL * STILL && Math.abs(pos.getY() - e.pos.getY()) <= STILL * 2) {
                            return NO;
                        }
                    }
                }
            }
            return null;
        });
    }

    /** Whether another one grows so near to here that neither would let the other open. */
    static boolean crowded(World world, BlockPos pos) {
        synchronized (ALL) {
            return ALL.stream().anyMatch(e -> e.getWorld() == world && !e.isRemoved() && !e.pos.equals(pos) && e.pos.isWithinDistance(pos, APART));
        }
    }

    void planted(PlayerEntity by) {
        this.owner = by.getUuid();
        if (this.world instanceof ServerWorld w) {
            this.planted = Grounds.day(w);
            // (it counts at once: two that are set down in one tick would else not know of each other)
            lives(w, this);
        }
        this.markDirty();
    }

    // ---- as those who come see it
    @Override
    public Vec3d at() {
        return Vec3d.ofBottomCenter(this.pos).add(0.0, 0.5, 0.0);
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

    @Override
    public void back(int n) {
        this.left = Math.min(DROPS, this.left + n);
        this.shows();
    }

    @Override
    public ParticleEffect spark() {
        return KeptThings.POLLEN;
    }

    @Override
    public SoundEvent heardPicking() {
        return KeptThings.FLOWER_NIBBLED;
    }

    @Override
    public SoundEvent heardTaken() {
        return KeptThings.FLOWER_TAKEN;
    }

    @Override
    public SoundEvent heardBack() {
        return KeptThings.FLOWER_BACK;
    }

    Comers comers() {
        return this.comers;
    }

    boolean blooms() {
        return this.blooms;
    }

    /** As many petals as there is something left for. */
    private void shows() {
        this.markDirty();
        if (this.blooms && this.since > 45 && this.world != null) {
            this.set(this.left * 3 > DROPS * 2 ? OneNightFlower.WHOLE : this.left * 3 > DROPS ? OneNightFlower.WHOLE - 1 : OneNightFlower.POOR);
        }
    }

    private void set(int stage) {
        BlockState s = this.getCachedState();
        if (s.get(OneNightFlower.STAGE) != stage) {
            this.world.setBlockState(this.pos, s.with(OneNightFlower.STAGE, stage), Block.NOTIFY_ALL);
        }
    }

    // ------------------------------------------------------------------------------------------------ the tick

    /** It is there to be reckoned with. (One that is only dreamt of, in a dream or on an island, is a picture of a flower: nobody comes for it, and nothing about it is kept as it is.) */
    private static void lives(World world, OneNightFlowerEntity e) {
        if (world.getRegistryKey() == World.OVERWORLD) {
            ALL.add(e);
        }
    }

    static void seen(World world, BlockPos pos, BlockState state, OneNightFlowerEntity e) {
        lives(world, e);
        if (OneNightFlower.open(state) && (world.getTime() + pos.hashCode()) % 96L == 0L) {
            world.playSound(pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5, KeptThings.FLOWER_HUMS, SoundCategory.BLOCKS, 0.8F, 0.97F + world.random.nextFloat() * 0.06F, false);
        }
    }

    static void tick(World world, BlockPos pos, BlockState state, OneNightFlowerEntity e) {
        lives(world, e);
        if (world instanceof ServerWorld w && (w.getTime() + (pos.hashCode() & 15)) % 5L == 0L && w.getRegistryKey() == World.OVERWORLD) {
            e.fifth(w, state.get(OneNightFlower.STAGE));
        }
    }

    private void fifth(ServerWorld w, int stage) {
        if (this.blooms) {
            this.night(w);
            return;
        }
        if (stage == OneNightFlower.SPENT) {
            return;
        }
        if (stage >= OneNightFlower.POOR) {
            // (somebody has set it there as it is)
            this.opens(w);
            return;
        }
        long today = Grounds.day(w), tod = w.getTimeOfDay() % 24000L;
        if (this.planted < 0L || this.planted > today) {
            // (nobody knows when that was, or the clock has been set back since: as far as it has grown it has)
            this.planted = today - (long)Math.ceil(GROWS * stage / 3.0);
            this.markDirty();
        }
        if (stage < OneNightFlower.BUD) {
            // every so many nights a stage: one that nobody has seen for a while makes up for it
            if (today - this.planted >= Math.ceil(GROWS * (stage + 1) / 3.0) && w.getTime() % 40L < 5L && w.isSkyVisible(this.pos)) {
                this.set(stage + 1);
                w.playSound(null, this.pos, KeptThings.FLOWER_GROWS, SoundCategory.BLOCKS, 0.7F, 0.95F + w.random.nextFloat() * 0.1F);
                w.spawnParticles(ModParticles.DREAM_DUST, this.pos.getX() + 0.5, this.pos.getY() + 0.4, this.pos.getZ() + 0.5, 10, 0.25, 0.25, 0.25, 0.01);
            }
            return;
        }
        if ((hurry || w.getMoonPhase() == 0 && tod >= 13000L && tod < 19000L) && w.isSkyVisible(this.pos) && this.somebody(w) && !this.another(w)) {
            this.opens(w);
        }
    }

    /** Whether somebody who has to do with dreams is about, and awake. */
    private boolean somebody(ServerWorld w) {
        Vec3d at = this.at();
        for (ServerPlayerEntity p : w.getPlayers()) {
            Dreamer d = DreamerState.peek(w.getServer(), p.getUuid());
            if (d != null && d.awakened && p.isAlive() && !p.isSpectator() && !SleepManager.isAsleep(p) && !p.isSleeping() && p.squaredDistanceTo(at) < WATCH * WATCH) {
                return true;
            }
        }
        return false;
    }

    private boolean another(ServerWorld w) {
        synchronized (ALL) {
            return ALL.stream().anyMatch(e -> e != this && e.getWorld() == w && !e.isRemoved() && e.blooms && e.pos.isWithinDistance(this.pos, APART));
        }
    }

    void opens(ServerWorld w) {
        this.blooms = true;
        this.since = this.alone = this.sips = 0;
        this.next = FIRST;
        this.left = Math.max(1, DROPS);
        this.night = Grounds.day(w);
        this.comers = new Comers();
        this.markDirty();
        w.playSound(null, this.pos, KeptThings.FLOWER_OPENS, SoundCategory.BLOCKS, 3.0F, 1.0F);
    }

    private void night(ServerWorld w) {
        this.since += 5;
        Vec3d at = this.at();
        if (this.since <= 45) {
            // it takes two seconds to open: first a few petals, then more of them
            this.set(this.since < 20 ? OneNightFlower.POOR : this.since < 45 ? OneNightFlower.WHOLE - 1 : OneNightFlower.WHOLE);
            w.spawnParticles(KeptThings.POLLEN, at.x, at.y + 0.4, at.z, 6, 0.4, 0.2, 0.4, 0.04);
            return;
        }
        long tod = w.getTimeOfDay() % 24000L;
        if (Grounds.day(w) != this.night || (tod >= 23000L || tod < 12500L) && !hurry || this.left <= 0 && (this.comers == null || this.comers.loaded() == 0)) {
            this.shuts(w);
            return;
        }
        if (this.comers == null) {
            this.comers = new Comers();
        }
        boolean up = false;
        for (ServerPlayerEntity p : w.getPlayers()) {
            up |= p.isAlive() && !p.isSpectator() && !SleepManager.isAsleep(p) && p.squaredDistanceTo(at) < WATCH * WATCH;
        }
        if (!up) {
            // (whoever comes back later has a moment to look about)
            this.next = Math.max(this.next, this.since + 100);
            if ((this.alone += 5) >= DWINDLES) {
                this.alone = 0;
                this.takes(1);
            }
            return;
        }
        this.alone = 0;
        if (w.getDifficulty() != Difficulty.PEACEFUL && this.left > 0 && this.since >= this.next) {
            this.next = this.since + THEN;
            this.comes(w, Math.max(0, this.since - FIRST) / THEN);
        }
        this.comers.tick(w, this);
    }

    /** Hares with every lot, moths with every other, soon phantoms, and later in the night those who would give anything for a quiet sleep. {@code n}: how late it is. */
    void comes(ServerWorld w, int n) {
        this.markDirty();
        int hares = Math.min(5, 2 + n / 2), phantoms = n < 1 ? 0 : Math.min(3, 1 + n / 4), sleepless = n < 3 ? 0 : 1 + (n - 3) / 3, moths = n % 2 == 0 ? 2 : 0;
        for (int i = 0; i < phantoms && this.comers.here() < MOST; i++) {
            this.comers.swoops(w, KeptThings.HUNGRY_PHANTOM, this, 2, 120 + w.random.nextInt(80));
        }
        for (int i = 0; i < sleepless && this.comers.here() < MOST; i++) {
            this.comers.walks(w, ModEntities.SLEEPLESS, this, 2, 100);
        }
        for (int i = 0; i < hares && this.comers.here() < MOST; i++) {
            this.comers.walks(w, KeptThings.DUSK_HARE, this, 1, 30);
        }
        for (int i = 0; i < moths && this.comers.here() < MOST; i++) {
            this.comers.flies(w, ModEntities.DREAM_MOTH, new Sips(this), 120);
        }
        w.playSound(null, this.pos, KeptThings.FLOWER_SCENT, SoundCategory.BLOCKS, 1.4F, 0.95F + w.random.nextFloat() * 0.1F);
    }

    /** What it is to a moth. */
    private record Sips(OneNightFlowerEntity flower) implements Comers.Prize {
        @Override
        public Vec3d at() {
            return this.flower.at();
        }

        @Override
        public int left() {
            return this.flower.left;
        }

        @Override
        public int takes(int n) {
            if (++this.flower.sips >= SIPS) {
                this.flower.sips = 0;
                return this.flower.takes(1);
            }
            return 0;
        }

        @Override
        public void back(int n) {
        }

        @Override
        public ParticleEffect spark() {
            return this.flower.spark();
        }
    }

    private void shuts(ServerWorld w) {
        if (this.comers != null) {
            this.comers.off(w);
        }
        this.comers = null;
        this.blooms = false;
        this.set(OneNightFlower.SPENT);
        this.markDirty();
        w.playSound(null, this.pos, KeptThings.FLOWER_SHUTS, SoundCategory.BLOCKS, 1.4F, 1.0F);
        w.spawnParticles(KeptThings.POLLEN, this.pos.getX() + 0.5, this.pos.getY() + 0.7, this.pos.getZ() + 0.5, 24, 0.5, 0.2, 0.5, 0.02);
        for (ServerPlayerEntity p : w.getPlayers()) {
            if (p.squaredDistanceTo(this.at()) < WATCH * WATCH) {
                Sonnik.learn(p, "guard_flower");
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ what is had of it

    /** What it leaves behind: its seed, one more if it has been kept well, and what is left in it. */
    List<ItemStack> leaves() {
        List<ItemStack> all = new ArrayList<>();
        if (this.owner == null) {
            return all;
        }
        boolean spent = this.getCachedState().get(OneNightFlower.STAGE) == OneNightFlower.SPENT;
        all.add(new ItemStack(KeptThings.SEED, spent && this.left * 3 > DROPS * 2 ? 2 : 1));
        if (spent && this.left / BOTTLE > 0) {
            all.add(new ItemStack(KeptThings.NECTAR, this.left / BOTTLE));
        }
        return all;
    }

    /** Whoever takes it down withered, with something left in it, has kept it. */
    void had(ServerPlayerEntity p) {
        if (this.left / BOTTLE > 0 && this.owner != null && this.getCachedState().get(OneNightFlower.STAGE) == OneNightFlower.SPENT) {
            Deeds.grant(p, "nectar_kept");
        }
    }

    void picked(ServerPlayerEntity p) {
        ServerWorld w = p.getServerWorld();
        List<ItemStack> all = this.leaves();
        this.had(p);
        w.removeBlock(this.pos, false);
        w.playSound(null, this.pos, KeptThings.FLOWER_PICKED, SoundCategory.BLOCKS, 1.0F, 1.0F);
        w.spawnParticles(ModParticles.DREAM_DUST, this.pos.getX() + 0.5, this.pos.getY() + 0.4, this.pos.getZ() + 0.5, 14, 0.3, 0.2, 0.3, 0.02);
        all.forEach(s -> Block.dropStack(w, this.pos, s));
    }

    @Override
    protected void writeNbt(NbtCompound n) {
        super.writeNbt(n);
        if (this.owner != null) {
            n.putUuid("owner", this.owner);
        }
        n.putLong("planted", this.planted);
        n.putLong("night", this.night);
        // (what somebody is off with while the world is shut is back when it opens again: they are not)
        n.putInt("left", this.comers == null ? this.left : Math.max(this.left, Math.min(DROPS, this.left + this.comers.carried())));
        n.putInt("since", this.since);
        n.putInt("next", this.next);
        n.putBoolean("blooms", this.blooms);
    }

    @Override
    public void readNbt(NbtCompound n) {
        super.readNbt(n);
        this.owner = n.containsUuid("owner") ? n.getUuid("owner") : null;
        this.planted = n.contains("planted") ? n.getLong("planted") : -1L;
        this.night = n.getLong("night");
        this.left = n.getInt("left");
        this.since = n.getInt("since");
        this.next = n.getInt("next");
        this.blooms = n.getBoolean("blooms");
    }
}
