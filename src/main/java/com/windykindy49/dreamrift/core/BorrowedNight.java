package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.block.MoonNailBlock;
import com.windykindy49.dreamrift.entity.SleeplessEntity;
import com.windykindy49.dreamrift.net.Net;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameRules;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;

/**
 * Night that is taken from one place and put in another. A glass bottle held up to the sky takes a minute off the night all the world has. A nail driven
 * into the ground under the moon holds the moon by a thread, and the night stands for everybody: the Sleepless come to pull the nail out, somebody has to
 * be awake by it, and what has been held is owed: the nights that follow run twice as fast till it is paid back.
 */
public final class BorrowedNight extends PersistentState {
    /** What a bottle of night holds, in ticks, and how many can be filled from one night. */
    public static int SCOOP = 1200;
    public static int SCOOPS_A_NIGHT = 3;
    /** The longest a nail holds the moon, in ticks; 0 and it never does. */
    public static int HOLDS = 12000;
    /** The first of the Sleepless come so many ticks after the third blow, and more of them every so many ticks: two of them, then one more each time, and never more at once than this. */
    public static int FIRST_COME = 300;
    public static int COME_EVERY = 1200;
    public static int COME_MOST = 8;
    /** One of the Sleepless who has a hand on the nail draws it out by a notch in so many ticks; one who pulls at the thread from afar, or nobody watching, in so many. */
    public static int NOTCH_BY_HAND = 100;
    public static int NOTCH_FROM_AFAR = 400;
    /** Somebody who is awake has to be this near, in blocks. */
    public static double WATCH = 48.0;
    /** How much of what has been held is owed: 1 for all of it. */
    public static double OWED = 1.0;

    public static final int NOTCHES = 3;
    /** From when to when the moon stands high enough to be nailed, or scooped from. */
    private static final long FROM = 13000L, TILL = 22300L;

    private BlockPos nail;
    private long stopped;
    private int held, notches, waves, debt, slide, scooped;
    private float grip;
    private int alone;
    private long scoopedOn = -1L, blow;
    private UUID driver;
    /** For checks: the Sleepless come at once. */
    public static boolean hurry;

    private BorrowedNight() {
    }

    public static BorrowedNight of(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(BorrowedNight::read, BorrowedNight::new, "dreamrift_night");
    }

    private static BorrowedNight read(NbtCompound n) {
        BorrowedNight b = new BorrowedNight();
        b.nail = n.contains("nail") ? BlockPos.fromLong(n.getLong("nail")) : null;
        b.stopped = n.getLong("stopped");
        b.held = n.getInt("held");
        b.notches = n.getInt("notches");
        b.waves = n.getInt("waves");
        b.debt = n.getInt("debt");
        b.slide = n.getInt("slide");
        b.grip = n.getFloat("grip");
        b.scooped = n.getInt("scooped");
        b.scoopedOn = n.contains("scoopedOn") ? n.getLong("scoopedOn") : -1L;
        b.driver = n.containsUuid("driver") ? n.getUuid("driver") : null;
        return b;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound n) {
        if (this.nail != null) {
            n.putLong("nail", this.nail.asLong());
        }
        n.putLong("stopped", this.stopped);
        n.putInt("held", this.held);
        n.putInt("notches", this.notches);
        n.putInt("waves", this.waves);
        n.putInt("debt", this.debt);
        n.putInt("slide", this.slide);
        n.putFloat("grip", this.grip);
        n.putInt("scooped", this.scooped);
        n.putLong("scoopedOn", this.scoopedOn);
        if (this.driver != null) {
            n.putUuid("driver", this.driver);
        }
        return n;
    }

    public static void init() {
        UseItemCallback.EVENT.register(BorrowedNight::bottle);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> Net.nail(handler.player, of(server).nail));
    }

    // ------------------------------------------------------------------------------------------------ asked by others

    /** Whether the moon hangs on a thread now. */
    public static boolean nailed(MinecraftServer server) {
        return of(server).nail != null;
    }

    public static BlockPos where(MinecraftServer server) {
        return of(server).nail;
    }

    /** How much night is still owed, in ticks. */
    public static int owed(MinecraftServer server) {
        return of(server).debt;
    }

    public int notches() {
        return this.notches;
    }

    public int held() {
        return this.held;
    }

    public int waves() {
        return this.waves;
    }

    /** How long it really takes from one hour of the night to another, now that the night may be running: in ticks. */
    public static long lasts(MinecraftServer server, long from, long till) {
        long span = Math.max(0L, till - from), owed = owed(server);
        return owed * 2L >= span ? (span + 1L) / 2L : span - owed;
    }

    // ------------------------------------------------------------------------------------------------ a bottle of night

    /** The hour of the waking world, if it is one at which the moon stands high; else -1. */
    private static long hour(ServerWorld world) {
        long tod = world.getTimeOfDay() % 24000L;
        return world.getRegistryKey() == World.OVERWORLD && tod >= FROM && tod <= TILL && world.getGameRules().getBoolean(GameRules.DO_DAYLIGHT_CYCLE) ? tod : -1L;
    }

    private static boolean open(ServerWorld world, BlockPos at) {
        return world.isSkyVisible(at) && !world.isRaining();
    }

    private static TypedActionResult<ItemStack> bottle(PlayerEntity player, World world, net.minecraft.util.Hand hand) {
        ItemStack held = player.getStackInHand(hand);
        if (!held.isOf(Items.GLASS_BOTTLE) || !(player instanceof ServerPlayerEntity p) || player.getPitch() > -35.0F || player.raycast(6.0, 1.0F, true).getType() != HitResult.Type.MISS) {
            return TypedActionResult.pass(held);
        }
        ServerWorld w = p.getServerWorld();
        if (hour(w) < 0L || !open(w, BlockPos.ofFloored(p.getEyePos()))) {
            return TypedActionResult.pass(held);
        }
        if (!of(w.getServer()).scoop(w)) {
            p.sendMessage(Text.translatable("message.dreamrift.night_vial.enough"), true);
            return TypedActionResult.fail(held);
        }
        if (!p.getAbilities().creativeMode) {
            held.decrement(1);
        }
        ItemStack full = new ItemStack(ModItems.NIGHT_VIAL);
        if (!p.getInventory().insertStack(full)) {
            p.dropItem(full, false);
        }
        Vec3d eye = p.getEyePos(), look = p.getRotationVec(1.0F);
        for (int i = 0; i < 26; i++) {
            Vec3d at = eye.add(look.multiply(0.7 + i * 0.16)).add((w.random.nextDouble() - 0.5) * i * 0.05, (w.random.nextDouble() - 0.5) * i * 0.05, (w.random.nextDouble() - 0.5) * i * 0.05);
            w.spawnParticles(ModParticles.NIGHT_DUST, at.x, at.y, at.z, 0, -look.x, -look.y, -look.z, 0.10 + 0.004 * i);
        }
        w.playSound(null, p.getBlockPos(), ModSounds.NIGHT_SCOOP, SoundCategory.PLAYERS, 1.0F, 0.96F + w.random.nextFloat() * 0.08F);
        Sonnik.learn(p, "night_vial");
        return TypedActionResult.success(held);
    }

    /** Takes a bottle's worth off this night, if it has any left to give. The moon goes on by as much, and one can see it go. */
    public boolean scoop(ServerWorld world) {
        long night = (world.getTimeOfDay() + 6000L) / 24000L;
        if (night != this.scoopedOn) {
            this.scoopedOn = night;
            this.scooped = 0;
        }
        if (this.nail != null || this.scooped >= SCOOPS_A_NIGHT) {
            return false;
        }
        this.scooped++;
        this.slide += SCOOP;
        this.markDirty();
        return true;
    }

    // ------------------------------------------------------------------------------------------------ the nail

    /** Somebody strikes the nail that stands here. */
    public static void strike(ServerWorld world, BlockPos pos, BlockState state, ServerPlayerEntity player) {
        BorrowedNight b = of(world.getServer());
        long now = world.getTime();
        if (now - b.blow >= 0L && now - b.blow < 8L) {
            return;
        }
        b.blow = now;
        int in = state.get(MoonNailBlock.DRIVEN);
        if (pos.equals(b.nail)) {
            if (in < NOTCHES) {
                b.notches = in + 1;
                b.markDirty();
                ring(world, pos, state.with(MoonNailBlock.DRIVEN, in + 1), in + 1);
            }
            b.grip = 0.0F;
            return;
        }
        String no = HOLDS <= 0 || hour(world) < 0L || !open(world, pos.up()) ? "no_moon" : b.nail != null ? "nailed" : b.debt > 0 ? "owed" : null;
        if (no != null) {
            world.playSound(null, pos, ModSounds.NAIL_DULL, SoundCategory.BLOCKS, 0.8F, 0.95F + world.random.nextFloat() * 0.1F);
            player.sendMessage(Text.translatable("message.dreamrift.moon_nail." + no), true);
            return;
        }
        ring(world, pos, state.with(MoonNailBlock.DRIVEN, in + 1), in + 1);
        if (in + 1 >= NOTCHES) {
            b.begin(world, pos, player);
        }
    }

    /** A blow that has gone home: it rings, and the ringing takes longer than it should. */
    private static void ring(ServerWorld world, BlockPos pos, BlockState now, int in) {
        world.setBlockState(pos, now, 3);
        world.playSound(null, pos, ModSounds.NAIL_BLOW, SoundCategory.BLOCKS, 1.6F, 0.84F + 0.12F * in);
        world.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, world.getBlockState(pos.down())), pos.getX() + 0.5, pos.getY() + 0.1, pos.getZ() + 0.5, 14, 0.2, 0.05, 0.2, 0.08);
        world.spawnParticles(ModParticles.EDGE_SHARD, pos.getX() + 0.5, pos.getY() + 1.05 - in * 0.25, pos.getZ() + 0.5, 8, 0.1, 0.05, 0.1, 0.06);
    }

    private void begin(ServerWorld world, BlockPos pos, ServerPlayerEntity player) {
        this.nail = pos.toImmutable();
        this.stopped = world.getTimeOfDay();
        this.held = 0;
        this.waves = 0;
        this.grip = 0.0F;
        this.alone = 0;
        this.notches = NOTCHES;
        this.slide = 0;
        this.driver = player.getUuid();
        this.markDirty();
        world.setBlockState(pos, world.getBlockState(pos).with(MoonNailBlock.HOLDS, true), 3);
        world.playSound(null, pos, ModSounds.NAIL_HOLDS, SoundCategory.BLOCKS, 3.0F, 1.0F);
        this.tell(world);
        Sonnik.learn(player, "moon_nail");
    }

    private void tell(ServerWorld world) {
        for (ServerPlayerEntity p : world.getServer().getPlayerManager().getPlayerList()) {
            Net.nail(p, this.nail);
        }
    }

    /** The nail is out of the ground, however that has come about. What it has held is owed from now on. */
    private void out(ServerWorld world, boolean torn) {
        BlockPos pos = this.nail;
        if (pos == null) {
            return;
        }
        this.nail = null;
        this.debt = (int)Math.round(this.held * OWED);
        long tod = this.stopped % 24000L;
        if (torn) {
            // the moon has been held back, and makes up for it at once
            this.slide = (int)Math.max(0L, TimeRules.DAYBREAK - tod);
        }
        this.markDirty();
        if (world.isChunkLoaded(pos) && world.getBlockState(pos).isOf(ModBlocks.MOON_NAIL)) {
            world.setBlockState(pos, Blocks.AIR.getDefaultState(), 3);
        }
        world.spawnParticles(ModParticles.EDGE_SHARD, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 40, 0.15, 0.4, 0.15, 0.12);
        world.playSound(null, pos, torn ? ModSounds.NAIL_TORN : ModSounds.NAIL_WORN, SoundCategory.BLOCKS, 3.0F, 1.0F);
        for (SleeplessEntity s : world.getEntitiesByClass(SleeplessEntity.class, new Box(pos).expand(64.0), e -> true)) {
            s.pullAt(null);
        }
        if (!torn && this.driver != null && world.getServer().getPlayerManager().getPlayer(this.driver) instanceof ServerPlayerEntity p) {
            Deeds.grant(p, "moon_nail");
        }
        this.driver = null;
        this.tell(world);
    }

    /** The nail has been broken, or what it stood in has been taken away. */
    public static void broken(ServerWorld world, BlockPos pos) {
        BorrowedNight b = of(world.getServer());
        if (pos.equals(b.nail)) {
            b.out(world, true);
        }
    }

    // ------------------------------------------------------------------------------------------------ the tick

    /** Sees to the hours of the waking world, once a tick and before anything else that does. Says whether the moon is nailed. */
    static boolean tick(MinecraftServer server) {
        return of(server).goOn(server, server.getOverworld());
    }

    private boolean goOn(MinecraftServer server, ServerWorld world) {
        if (this.nail == null) {
            if (this.slide > 0) {
                int by = Math.min(this.slide, Math.max(40, this.slide / 30));
                this.slide -= by;
                this.markDirty();
                world.setTimeOfDay(world.getTimeOfDay() + by);
                sync(world, true);
            } else if (this.debt > 0 && !TimeRules.holding() && world.getGameRules().getBoolean(GameRules.DO_DAYLIGHT_CYCLE)) {
                long tod = world.getTimeOfDay() % 24000L;
                if (tod >= TimeRules.NIGHTFALL && tod < TimeRules.PREDAWN) {
                    this.debt--;
                    this.markDirty();
                    world.setTimeOfDay(world.getTimeOfDay() + 1L);
                    if (server.getTicks() % 4 == 0) {
                        sync(world, true);
                    }
                }
            }
            return false;
        }
        long now = world.getTimeOfDay();
        if (Math.abs(now - this.stopped) > 100L && now % 24000L != 0L) {
            // somebody who has the right to has set the clock: their word goes before the nail
            this.stopped = now;
            this.out(world, false);
            return false;
        }
        // (and a bed that would bring the morning does not)
        world.setTimeOfDay(this.stopped);
        if (server.getTicks() % 20 == 0) {
            sync(world, false);
        }
        this.held++;
        this.markDirty();
        if (this.held >= HOLDS) {
            this.out(world, false);
            return false;
        }
        if (this.held % 5 == 0) {
            this.guard(world);
        }
        return this.nail != null;
    }

    /** Tells everybody under this sky where the moon stands; and, while it stands still, that it does, or it would creep on between two tellings. */
    static void sync(ServerWorld world, boolean goes) {
        WorldTimeUpdateS2CPacket packet = new WorldTimeUpdateS2CPacket(world.getTime(), world.getTimeOfDay(), goes);
        for (ServerPlayerEntity p : world.getPlayers()) {
            p.networkHandler.sendPacket(packet);
        }
    }

    /** Five ticks of who comes, who pulls, and who is there to see it. */
    private void guard(ServerWorld world) {
        Vec3d at = this.nail.toCenterPos();
        boolean here = world.isChunkLoaded(this.nail);
        if (here && !world.getBlockState(this.nail).isOf(ModBlocks.MOON_NAIL)) {
            this.out(world, true);
            return;
        }
        boolean watched = false;
        for (ServerPlayerEntity p : world.getPlayers()) {
            watched |= p.isAlive() && !p.isSpectator() && !SleepManager.isAsleep(p) && p.squaredDistanceTo(at) < WATCH * WATCH;
        }
        this.alone = watched ? 0 : this.alone + 5;
        int due = this.held - FIRST_COME;
        if (here && world.getDifficulty() != Difficulty.PEACEFUL && (hurry || due >= 0 && due % COME_EVERY < 5)) {
            hurry = false;
            this.come(world, at);
        }
        float pull = this.alone > 200 ? 5.0F / NOTCH_FROM_AFAR : 0.0F;
        if (here) {
            for (SleeplessEntity s : world.getEntitiesByClass(SleeplessEntity.class, new Box(this.nail).expand(32.0), e -> e.isAlive() && e.pulls())) {
                int how = s.pulling(at);
                pull += how == 2 ? 5.0F / NOTCH_BY_HAND : how == 1 ? 5.0F / NOTCH_FROM_AFAR : 0.0F;
            }
            if (this.held % 90 == 0) {
                world.playSound(null, this.nail, ModSounds.NAIL_HUM, SoundCategory.BLOCKS, 0.7F, 1.0F);
            }
        }
        if (pull <= 0.0F) {
            return;
        }
        float before = this.grip;
        this.grip += pull;
        if ((int)(before * 4.0F) != (int)(this.grip * 4.0F)) {
            world.playSound(null, this.nail, ModSounds.NAIL_CREAK, SoundCategory.BLOCKS, 1.2F, 0.9F + 0.08F * (NOTCHES - this.notches) + world.random.nextFloat() * 0.08F);
        }
        if (this.grip < 1.0F) {
            return;
        }
        this.grip = 0.0F;
        this.notches--;
        if (this.notches <= 0) {
            this.out(world, true);
        } else if (here) {
            BlockState s = world.getBlockState(this.nail);
            world.setBlockState(this.nail, s.with(MoonNailBlock.DRIVEN, this.notches), 3);
            world.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, world.getBlockState(this.nail.down())), at.x, this.nail.getY() + 0.1, at.z, 12, 0.2, 0.05, 0.2, 0.06);
        }
    }

    /** They come out of the dark, two of them and then one more every time. */
    private void come(ServerWorld world, Vec3d at) {
        int n = Math.min(COME_MOST, 2 + this.waves);
        this.waves++;
        List<SleeplessEntity> come = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            SleeplessEntity s = TimeRules.summon(world, at);
            if (s != null) {
                s.pullAt(this.nail);
                come.add(s);
            }
        }
        if (!come.isEmpty()) {
            come.get(0).playSound(ModSounds.SLEEPLESS_WAKE, 1.6F, 0.8F);
        }
    }
}
