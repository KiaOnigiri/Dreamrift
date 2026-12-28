package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.block.MoonNailBlock;
import com.windykindy49.dreamrift.entity.SleepingBodyEntity;
import com.windykindy49.dreamrift.entity.SleeplessEntity;
import com.windykindy49.dreamrift.guard.Still;
import com.windykindy49.dreamrift.net.Net;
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
    /** The longest each of the four nails holds the moon, in ticks; 0 and it never does. */
    public static int BAD_HOLDS = 3600;
    public static int MIDNIGHT_HOLDS = 7200;
    public static int EATER_HOLDS = 12000;
    public static int SLEEPLESS_HOLDS = 18000;
    /** And the three that are made after the last ones of the chapters beside the way. */
    public static int PIN_HOLDS = 8400;
    public static int DOUBLE_HOLDS = 12000;
    public static int THIRTEENTH_HOLDS = 15600;
    /** And the one that is made after the weathervane of the First Cockerel. */
    public static int COCKEREL_HOLDS = 14400;
    /** One of the Sleepless who has a hand on it draws each of them out by a notch, of three, in so many ticks. */
    public static int BAD_NOTCH = 60;
    public static int MIDNIGHT_NOTCH = 100;
    public static int EATER_NOTCH = 160;
    public static int SLEEPLESS_NOTCH = 200;
    public static int PIN_NOTCH = 140;
    public static int DOUBLE_NOTCH = 160;
    public static int THIRTEENTH_NOTCH = 180;
    public static int COCKEREL_NOTCH = 150;
    /** How often that one crows in a night: nearly drawn, it does, and whoever has come for it is gone. With the last of them it is morning. */
    public static int CROWS = 3;
    /** As near as this to a drawing pin whoever has come for it is no larger than a toy, and pulls so many times as long. */
    public static double PIN_REACH = 10.0;
    public static int PIN_WEAK = 2;
    /** So long, in ticks, till there is a false one again in another place, once the one there was has come out. */
    public static int DECOY_AGAIN = 200;
    /** The first of the Sleepless come so many ticks after the third blow, and more of them every so many ticks: two of them, then one more each time, and never more at once than this. */
    public static int FIRST_COME = 300;
    public static int COME_EVERY = 1200;
    public static int COME_MOST = 12;
    /** One who pulls at the thread from afar takes so many times as long, and so does the nail to work itself loose when nobody watches by it. */
    public static int FROM_AFAR = 4;
    /** And one who has found nowhere to stand down here, and pulls at the other end of the thread, so many times as long. */
    public static int FROM_THE_MOON = 2;
    /** Somebody who is awake has to be this near, in blocks. */
    public static double WATCH = 48.0;
    /** Or somebody asleep as near as this. */
    public static double WRIST = 6.0;
    /** As far as this round a nail that holds the moon nothing can be broken or set by anybody, in blocks; 0 and everything can. */
    public static int STILL = 16;
    /** How much of what has been held is owed: 1 for all of it. */
    public static double OWED = 1.0;

    public static final int NOTCHES = 3;
    /** From when to when the moon stands high enough to be nailed, or scooped from. */
    private static final long FROM = 13000L, TILL = 22300L;

    private BlockPos nail;
    private long stopped;
    private int held, notches, waves, debt, slide, scooped;
    /** How many of them sit on the moon and pull from there. Nobody drives those off. */
    private int beyond;
    private float grip;
    private int alone;
    private long scoopedOn = -1L, blow;
    private UUID driver;
    private MoonNailBlock.Grade grade = MoonNailBlock.Grade.MIDNIGHT;
    /** The other one of a nail with two heads: where it stands, how far it is in and has been drawn, and how long till there is one again. */
    private BlockPos decoy;
    private int decoyIn, decoyDue;
    private float decoyGrip;
    /** Whether the nail out of the hotel has gone back into the ground already; and where everybody has been in the last five seconds. */
    private boolean rewound;
    /** How often the nail of the third cocks has crowed tonight. */
    private int crowed;
    private final java.util.Map<SleeplessEntity, java.util.ArrayDeque<Vec3d>> trail = new java.util.WeakHashMap<>();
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
        b.beyond = n.getInt("beyond");
        b.debt = n.getInt("debt");
        b.slide = n.getInt("slide");
        b.grip = n.getFloat("grip");
        b.scooped = n.getInt("scooped");
        b.scoopedOn = n.contains("scoopedOn") ? n.getLong("scoopedOn") : -1L;
        b.driver = n.containsUuid("driver") ? n.getUuid("driver") : null;
        b.grade = MoonNailBlock.Grade.values()[Math.max(0, Math.min(MoonNailBlock.Grade.values().length - 1, n.getInt("grade")))];
        b.decoy = n.contains("decoy") ? BlockPos.fromLong(n.getLong("decoy")) : null;
        b.decoyIn = n.getInt("decoyIn");
        b.decoyDue = n.getInt("decoyDue");
        b.rewound = n.getBoolean("rewound");
        b.crowed = n.getInt("crowed");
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
        n.putInt("beyond", this.beyond);
        n.putInt("debt", this.debt);
        n.putInt("slide", this.slide);
        n.putFloat("grip", this.grip);
        n.putInt("scooped", this.scooped);
        n.putLong("scoopedOn", this.scoopedOn);
        if (this.driver != null) {
            n.putUuid("driver", this.driver);
        }
        n.putInt("grade", this.grade.ordinal());
        if (this.decoy != null) {
            n.putLong("decoy", this.decoy.asLong());
        }
        n.putInt("decoyIn", this.decoyIn);
        n.putInt("decoyDue", this.decoyDue);
        n.putBoolean("rewound", this.rewound);
        n.putInt("crowed", this.crowed);
        return n;
    }

    public static void init() {
        UseItemCallback.EVENT.register(BorrowedNight::bottle);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> of(server).tell(handler.player));
        Still.by((world, pos, what, set) -> world instanceof ServerWorld w && w.getRegistryKey() == World.OVERWORLD ? stands(of(w.getServer()).nail, pos, what) : null);
    }

    // ------------------------------------------------------------------------------------------------ asked by others

    /** Whether the moon hangs on a thread now. */
    public static boolean nailed(MinecraftServer server) {
        return of(server).nail != null;
    }

    public static BlockPos where(MinecraftServer server) {
        return of(server).nail;
    }

    /** Whether this is the nail the moon hangs by, or the one that only looks like it. */
    public static boolean holds(ServerWorld world, BlockPos pos) {
        BorrowedNight b = of(world.getServer());
        return pos.equals(b.nail) || b.nail != null && pos.equals(b.decoy);
    }

    /** What is said to somebody who would build or dig this near the nail while the moon hangs by it; null if they may. The nail itself anybody can break. */
    public static String stands(BlockPos nail, BlockPos pos, BlockState what) {
        if (nail == null || STILL <= 0 || what.getBlock() instanceof MoonNailBlock) {
            return null;
        }
        int dx = pos.getX() - nail.getX(), dz = pos.getZ() - nail.getZ();
        return dx * dx + dz * dz <= STILL * STILL && Math.abs(pos.getY() - nail.getY()) <= STILL * 2 ? "message.dreamrift.moon_nail.still" : null;
    }

    /** Where the false one of a nail with two heads stands, or null. */
    public static BlockPos falseOne(MinecraftServer server) {
        return of(server).decoy;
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

    public int beyond() {
        return this.beyond;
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
        if (b.nail != null && pos.equals(b.decoy)) {
            // whoever strikes the false one finds out
            b.shatter(world);
            return;
        }
        int in = state.get(MoonNailBlock.DRIVEN);
        if (pos.equals(b.nail)) {
            if (in < NOTCHES) {
                b.notches = in + 1;
                b.markDirty();
                ring(world, pos, state.with(MoonNailBlock.DRIVEN, in + 1), in + 1);
                b.tell(world);
            }
            b.grip = 0.0F;
            return;
        }
        if (state.get(MoonNailBlock.HOLDS)) {
            // it came out while the world was not awake here, and only has the look of holding the moon yet
            world.setBlockState(pos, Blocks.AIR.getDefaultState(), 3);
            return;
        }
        MoonNailBlock.Grade grade = ((MoonNailBlock)state.getBlock()).grade;
        String no = grade.holds() <= 0 || hour(world) < 0L || !open(world, pos.up()) ? "no_moon" : b.nail != null ? "nailed" : b.debt > 0 ? "owed" : null;
        if (no != null) {
            world.playSound(null, pos, ModSounds.NAIL_DULL, SoundCategory.BLOCKS, 0.8F, 0.95F + world.random.nextFloat() * 0.1F);
            player.sendMessage(Text.translatable("message.dreamrift.moon_nail." + no), true);
            return;
        }
        ring(world, pos, state.with(MoonNailBlock.DRIVEN, in + 1), in + 1);
        if (in + 1 >= NOTCHES) {
            b.begin(world, pos, player, grade);
        }
    }

    /** A blow that has gone home: it rings, and the ringing takes longer than it should. */
    private static void ring(ServerWorld world, BlockPos pos, BlockState now, int in) {
        world.setBlockState(pos, now, 3);
        world.playSound(null, pos, ModSounds.NAIL_BLOW, SoundCategory.BLOCKS, 1.6F, 0.84F + 0.12F * in);
        world.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, world.getBlockState(pos.down())), pos.getX() + 0.5, pos.getY() + 0.1, pos.getZ() + 0.5, 14, 0.2, 0.05, 0.2, 0.08);
        world.spawnParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.05 - in * 0.25, pos.getZ() + 0.5, 8, 0.1, 0.05, 0.1, 0.06);
    }

    private void begin(ServerWorld world, BlockPos pos, ServerPlayerEntity player, MoonNailBlock.Grade grade) {
        this.nail = pos.toImmutable();
        this.grade = grade;
        this.stopped = world.getTimeOfDay();
        this.held = 0;
        this.waves = 0;
        this.beyond = 0;
        this.rewound = false;
        this.crowed = 0;
        this.trail.clear();
        this.decoy = null;
        this.decoyDue = grade == MoonNailBlock.Grade.DOUBLE ? 5 : 0;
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

    private void tell(ServerPlayerEntity p) {
        Net.nail(p, this.nail, this.notches, this.beyond, this.nail == null ? null : this.decoy);
    }

    private void tell(ServerWorld world) {
        for (ServerPlayerEntity p : world.getServer().getPlayerManager().getPlayerList()) {
            this.tell(p);
        }
    }

    /** The nail is out of the ground, however that has come about. What it has held is owed from now on. */
    private void out(ServerWorld world, boolean torn) {
        BlockPos pos = this.nail;
        if (pos == null) {
            return;
        }
        BlockPos other = this.decoy;
        this.nail = null;
        this.decoy = null;
        this.trail.clear();
        if (other != null && Ground.lies(world, other) && world.getBlockState(other).getBlock() instanceof MoonNailBlock) {
            world.setBlockState(other, Blocks.AIR.getDefaultState(), 3);
            glass(world, other);
        }
        this.debt = (int)Math.round(this.held * OWED);
        long tod = this.stopped % 24000L;
        if (torn) {
            // the moon has been held back, and makes up for it at once
            this.slide = (int)Math.max(0L, TimeRules.DAYBREAK - tod);
        }
        this.markDirty();
        if (Ground.lies(world, pos) && world.getBlockState(pos).getBlock() instanceof MoonNailBlock) {
            world.setBlockState(pos, Blocks.AIR.getDefaultState(), 3);
        }
        world.spawnParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 40, 0.15, 0.4, 0.15, 0.12);
        world.playSound(null, pos, torn ? ModSounds.NAIL_TORN : ModSounds.NAIL_WORN, SoundCategory.BLOCKS, 3.0F, 1.0F);
        for (SleeplessEntity s : world.getEntitiesByClass(SleeplessEntity.class, new Box(pos).expand(64.0), e -> true)) {
            // (some have come for something else that is kept tonight, and go on at that)
            if (s.pullsAt(pos) || s.pullsAt(other)) {
                s.pullAt(null);
            }
            s.shrink(false);
        }
        ServerPlayerEntity who = torn || this.driver == null ? null : world.getServer().getPlayerManager().getPlayer(this.driver);
        if (who != null) {
            Deeds.grant(who, "moon_held");
        }
        this.driver = null;
        this.tell(world);
    }

    /** The nail has been broken, or what it stood in has been taken away. */
    public static void broken(ServerWorld world, BlockPos pos) {
        BorrowedNight b = of(world.getServer());
        if (pos.equals(b.nail)) {
            b.out(world, true);
        } else if (b.nail != null && pos.equals(b.decoy)) {
            b.shatter(world);
        }
    }

    // ------------------------------------------------------------------------------------------------ what the three from the chapters can do

    /** The false one stands up somewhere about, ten to sixteen blocks away, wherever there is ground under the same sky. On a tower there is no such place, and no false one. */
    private void another(ServerWorld world, Vec3d at) {
        for (int tries = 0; tries < 40; tries++) {
            double a = world.random.nextDouble() * Math.PI * 2.0, far = 10.0 + world.random.nextDouble() * 6.0;
            BlockPos on = world.getTopPosition(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, BlockPos.ofFloored(at.x + Math.cos(a) * far, at.y, at.z + Math.sin(a) * far));
            BlockState as = world.getBlockState(this.nail);
            if (Math.abs(on.getY() - at.y) > 6.0 || !world.getBlockState(on).isAir() || !(as.getBlock() instanceof MoonNailBlock) || !as.canPlaceAt(world, on)
                || !world.getOtherEntities(null, new Box(on)).isEmpty() || !this.may(world, on)) {
                continue;
            }
            this.decoy = on.toImmutable();
            this.decoyIn = NOTCHES;
            this.decoyGrip = 0.0F;
            world.setBlockState(on, as.with(MoonNailBlock.DRIVEN, NOTCHES).with(MoonNailBlock.HOLDS, true), 3);
            glass(world, on);
            this.markDirty();
            this.tell(world);
            // every other one of those who are here already takes it for the right one
            boolean goes = false;
            for (SleeplessEntity s : this.about(world)) {
                goes = !goes;
                if (goes) {
                    s.pullAt(this.decoy);
                }
            }
            return;
        }
        this.decoyDue = DECOY_AGAIN;
    }

    /** Whether whoever has driven the nail in might have set one down there: no false one stands up on land somebody guards. */
    private boolean may(ServerWorld world, BlockPos on) {
        ServerPlayerEntity p = this.driver == null ? null : world.getServer().getPlayerManager().getPlayer(this.driver);
        return p == null || world.canPlayerModifyAt(p, on) && !Compat.guarded(world, on, p);
    }

    /** The false one is in pieces, and there is nothing in them; soon there is another. Whoever pulled at it looks about, and sees the right one. */
    private void shatter(ServerWorld world) {
        // (asked before it is forgotten which was the false one)
        List<SleeplessEntity> about = this.about(world);
        BlockPos pos = this.decoy;
        this.decoy = null;
        this.decoyDue = DECOY_AGAIN;
        this.markDirty();
        if (world.getBlockState(pos).getBlock() instanceof MoonNailBlock) {
            world.setBlockState(pos, Blocks.AIR.getDefaultState(), 3);
        }
        glass(world, pos);
        for (SleeplessEntity s : about) {
            s.pullAt(this.nail);
        }
        this.tell(world);
    }

    private static void glass(ServerWorld world, BlockPos pos) {
        world.playSound(null, pos, ModSounds.NAIL_FALSE, SoundCategory.BLOCKS, 1.4F, 0.95F + world.random.nextFloat() * 0.1F);
        world.spawnParticles(ModParticles.EDGE_SHARD, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 24, 0.15, 0.3, 0.15, 0.08);
    }

    /** All of them that have come for the nail, or for the one that looks like it. */
    private List<SleeplessEntity> about(ServerWorld world) {
        return world.getEntitiesByClass(SleeplessEntity.class, new Box(this.nail).expand(40.0), e -> e.isAlive() && (e.pullsAt(this.nail) || e.pullsAt(this.decoy)));
    }

    /** Nearly drawn, it crows. At the first cock and at the second whoever has come is gone, and it stays in the ground by its last notch; at the third it is morning. */
    private void crow(ServerWorld world, Vec3d at) {
        this.crowed++;
        float pitch = 0.92F + 0.08F * this.crowed;
        world.playSound(null, this.nail, ModSounds.NAIL_CROW, SoundCategory.BLOCKS, 4.0F, pitch);
        // whoever sleeps with the thread about their wrist hears it in the dream
        for (SleepingBodyEntity body : world.getEntitiesByClass(SleepingBodyEntity.class, new Box(this.nail).expand(WRIST), e -> !e.isRemoved())) {
            ServerPlayerEntity p = body.getOwner() == null ? null : world.getServer().getPlayerManager().getPlayer(body.getOwner());
            if (p != null && p.getWorld() != world) {
                p.playSound(ModSounds.NAIL_CROW, SoundCategory.AMBIENT, 1.0F, pitch * 0.9F);
            }
        }
        // the cock has crowed, and there is no place for them any more: on the ground or up there on the moon
        for (SleeplessEntity s : world.getEntitiesByClass(SleeplessEntity.class, new Box(this.nail).expand(64.0), e -> e.isAlive() && e.pulls())) {
            world.spawnParticles(ParticleTypes.LARGE_SMOKE, s.getX(), s.getBodyY(0.5), s.getZ(), 20, 0.3, 0.6, 0.3, 0.01);
            s.discard();
        }
        this.beyond = 0;
        if (this.crowed >= CROWS) {
            this.out(world, true);
            return;
        }
        // it sits in the ground by its last notch
        this.notches = 1;
        this.grip = 0.0F;
        world.setBlockState(this.nail, world.getBlockState(this.nail).with(MoonNailBlock.DRIVEN, 1), 3);
        world.spawnParticles(ParticleTypes.END_ROD, at.x, this.nail.getY() + 1.0, at.z, 24, 0.2, 0.3, 0.2, 0.08);
        this.markDirty();
        this.tell(world);
    }

    /** It has been torn out; and a moment later it has not: the last five seconds have not been yet. Everybody stands where they stood then. */
    private void again(ServerWorld world, Vec3d at) {
        this.rewound = true;
        this.notches = NOTCHES;
        this.grip = 0.0F;
        this.held = Math.max(0, this.held - 100);
        world.setBlockState(this.nail, world.getBlockState(this.nail).with(MoonNailBlock.DRIVEN, NOTCHES), 3);
        for (SleeplessEntity s : this.about(world)) {
            java.util.ArrayDeque<Vec3d> way = this.trail.get(s);
            Vec3d was = way == null || way.isEmpty() ? s.getPos() : way.peekFirst();
            Vec3d off = was.subtract(at).multiply(1.0, 0.0, 1.0);
            // (one that has stood by it all that time is set back a little farther than it was)
            if (off.length() < 6.0) {
                BlockPos to = world.getTopPosition(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, BlockPos.ofFloored(at.add((off.length() < 0.1 ? new Vec3d(1.0, 0.0, 0.0) : off.normalize()).multiply(9.0))));
                was = Math.abs(to.getY() - at.y) < 8.0 ? Vec3d.ofBottomCenter(to) : was;
            }
            world.spawnParticles(ParticleTypes.END_ROD, s.getX(), s.getBodyY(0.5), s.getZ(), 8, 0.2, 0.5, 0.2, 0.02);
            s.getNavigation().stop();
            s.requestTeleport(was.x, was.y, was.z);
            s.pullAt(this.decoy != null && s.pullsAt(this.decoy) ? this.decoy : this.nail);
        }
        this.trail.clear();
        world.playSound(null, this.nail, ModSounds.NAIL_AGAIN, SoundCategory.BLOCKS, 3.0F, 1.0F);
        this.markDirty();
        this.tell(world);
    }

    // ------------------------------------------------------------------------------------------------ the tick

    /** Sees to the hours of the waking world, once a tick and before anything else that does. Says whether the moon is nailed. */
    static boolean tick(MinecraftServer server) {
        return of(server).goOn(server, server.getOverworld());
    }

    private boolean goOn(MinecraftServer server, ServerWorld world) {
        if (this.nail == null) {
            if (this.slide > 0 && (world.getTimeOfDay() % 24000L < 12000L || world.getTimeOfDay() % 24000L >= TimeRules.DAYBREAK)) {
                // (day has come meanwhile: whatever was still to go by has gone by with the night)
                this.slide = 0;
                this.markDirty();
            }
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
        if (Math.abs(now - this.stopped) > 100L && (now % 24000L > 2L || now < this.stopped)) {
            // somebody who has the right to has set the clock: their word goes before the nail
            this.stopped = now;
            this.out(world, false);
            return false;
        }
        // (and a bed that would bring the morning, which is always the one to come, does not)
        world.setTimeOfDay(this.stopped);
        if (server.getTicks() % 20 == 0) {
            sync(world, false);
        }
        this.held++;
        this.markDirty();
        if (this.held >= this.grade.holds()) {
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
        boolean here = Ground.lies(world, this.nail);
        if (here && !(world.getBlockState(this.nail).getBlock() instanceof MoonNailBlock)) {
            this.out(world, true);
            return;
        }
        // somebody who is up and about not far off; or somebody asleep right by it, with the thread wound about their wrist; and one of the four needs nobody
        boolean up = false;
        for (ServerPlayerEntity p : world.getPlayers()) {
            up |= p.isAlive() && !p.isSpectator() && !SleepManager.isAsleep(p) && p.squaredDistanceTo(at) < WATCH * WATCH;
        }
        List<SleepingBodyEntity> bodies = here ? world.getEntitiesByClass(SleepingBodyEntity.class, new Box(this.nail).expand(WRIST), e -> !e.isRemoved()) : List.of();
        this.alone = up || !bodies.isEmpty() || this.grade == MoonNailBlock.Grade.SLEEPLESS ? 0 : this.alone + 5;
        int due = this.held - FIRST_COME;
        if (here && world.getDifficulty() != Difficulty.PEACEFUL && (hurry || due >= 0 && due % COME_EVERY < 5)) {
            hurry = false;
            this.come(world, at, up);
        }
        float one = 5.0F / Math.max(5, this.grade.notch()), pull = (this.alone > 200 ? one / FROM_AFAR : 0.0F) + this.beyond * one / FROM_THE_MOON;
        if (here) {
            float away = 0.0F;
            for (SleeplessEntity s : this.about(world)) {
                if (this.decoy != null && s.pullsAt(this.decoy)) {
                    int how = s.pulling(this.decoy.toCenterPos());
                    away += how == 2 ? one : how == 1 ? one / FROM_AFAR : 0.0F;
                    continue;
                }
                int how = s.pulling(at);
                if (this.grade == MoonNailBlock.Grade.PIN) {
                    s.shrink(s.getPos().isInRange(at, PIN_REACH + (s.small() ? 2.0 : 0.0)));
                } else if (this.grade == MoonNailBlock.Grade.THIRTEENTH && !this.rewound) {
                    java.util.ArrayDeque<Vec3d> way = this.trail.computeIfAbsent(s, k -> new java.util.ArrayDeque<>());
                    way.addLast(s.getPos());
                    if (way.size() > 20) {
                        way.removeFirst();
                    }
                }
                pull += (how == 2 ? one : how == 1 ? one / FROM_AFAR : 0.0F) / (s.small() ? Math.max(1, PIN_WEAK) : 1);
            }
            if (this.grade == MoonNailBlock.Grade.DOUBLE) {
                this.mislead(world, at, away);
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
            float pitch = 0.9F + 0.08F * (NOTCHES - this.notches) + world.random.nextFloat() * 0.08F;
            world.playSound(null, this.nail, ModSounds.NAIL_CREAK, SoundCategory.BLOCKS, 1.2F, pitch);
            // whoever sleeps with the thread about their wrist feels it in the dream
            for (SleepingBodyEntity body : bodies) {
                ServerPlayerEntity p = body.getOwner() == null ? null : world.getServer().getPlayerManager().getPlayer(body.getOwner());
                if (p != null && p.getWorld() != world) {
                    p.playSound(ModSounds.NAIL_CREAK, SoundCategory.AMBIENT, 0.8F, pitch * 0.8F);
                }
            }
        }
        if (this.grip < 1.0F) {
            return;
        }
        this.grip = 0.0F;
        this.notches--;
        if (this.notches <= 0 && here && this.grade == MoonNailBlock.Grade.THIRTEENTH && !this.rewound) {
            this.again(world, at);
        } else if (this.notches <= 0 && here && this.grade == MoonNailBlock.Grade.COCKEREL && this.crowed < CROWS) {
            this.crow(world, at);
        } else if (this.notches <= 0) {
            this.out(world, true);
        } else if (here) {
            BlockState s = world.getBlockState(this.nail);
            world.setBlockState(this.nail, s.with(MoonNailBlock.DRIVEN, this.notches), 3);
            this.tell(world);
            world.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, world.getBlockState(this.nail.down())), at.x, this.nail.getY() + 0.1, at.z, 12, 0.2, 0.05, 0.2, 0.06);
        }
    }

    /** The false one is drawn as the right one is, and nothing comes of it. */
    private void mislead(ServerWorld world, Vec3d at, float pull) {
        if (this.decoy == null) {
            this.decoyDue -= 5;
            if (this.decoyDue <= 0) {
                this.another(world, at);
            }
            return;
        }
        this.decoyGrip += pull;
        if (this.decoyGrip >= 1.0F) {
            this.decoyGrip = 0.0F;
            this.decoyIn--;
            this.markDirty();
            BlockState s = world.getBlockState(this.decoy);
            if (this.decoyIn <= 0 || !(s.getBlock() instanceof MoonNailBlock)) {
                this.shatter(world);
            } else {
                world.setBlockState(this.decoy, s.with(MoonNailBlock.DRIVEN, this.decoyIn), 3);
                world.playSound(null, this.decoy, ModSounds.NAIL_CREAK, SoundCategory.BLOCKS, 1.2F, 1.0F);
            }
        }
    }

    /**
     * They come out of the dark, two of them and then one more every time, and from the sixth time on two more; one less while nobody is up to hold them off, for they are in no hurry then.
     * Where there is no ground for them to stand on, on a tower or an islet, they take the thread by its other end.
     */
    private void come(ServerWorld world, Vec3d at, boolean up) {
        int n = Math.min(COME_MOST, (up ? 2 : 1) + this.waves + Math.max(0, this.waves - 4));
        this.waves++;
        List<SleeplessEntity> come = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            SleeplessEntity s = TimeRules.summon(world, at, 40);
            if (s != null) {
                s.pullAt(this.decoy != null && i % 2 == 0 ? this.decoy : this.nail);
                come.add(s);
            }
        }
        if (!come.isEmpty()) {
            come.get(0).playSound(ModSounds.SLEEPLESS_WAKE, 1.6F, 0.8F);
        }
        if (come.size() < n) {
            this.beyond += n - come.size();
            this.tell(world);
            world.playSound(null, this.nail, ModSounds.NAIL_TUG, SoundCategory.BLOCKS, 2.0F, 1.0F);
        }
    }
}
