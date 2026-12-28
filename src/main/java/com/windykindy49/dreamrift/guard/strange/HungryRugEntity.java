package com.windykindy49.dreamrift.guard.strange;

import com.windykindy49.dreamrift.core.Deeds;
import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.guard.Mind;
import com.windykindy49.dreamrift.guard.Muster;
import com.windykindy49.dreamrift.guard.Through;
import com.windykindy49.dreamrift.guard.strange.HungryRugBlock.Mood;
import com.windykindy49.dreamrift.guard.watch.HollowGuardEntity;
import com.windykindy49.dreamrift.guard.watch.Owls;
import com.windykindy49.dreamrift.quiet.Stripes;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * What a hungry rug does. Whoever treads on it, friend or foe, finds it rolled up about them to the shoulders. A monster is held for longer than the rest, and squeezed now and then, though never to death: it is
 * not that kind of hunger. Then it lets go of them, lies down, sighs, and has had enough for a quarter of a minute.
 */
public class HungryRugEntity extends StrangeBlockEntity {
    /** How long a monster is held, and anybody else; and for how long it is full after that and takes nobody; in ticks. */
    public static int HOLDS = 160, LETS = 60, FULL = 300;
    /** How much each squeeze hurts a monster; there is one a second. */
    public static double SQUEEZE = 1.0;
    /** Whoever is wider or taller than this is too much for it. */
    static final double WIDEST = 1.5, HIGHEST = 3.0;
    static final int SQUEEZES = 1, SIGHS = 2;

    // ---- what the server knows
    /** Till when it holds somebody, or is full, by the time of the world. */
    private long until;
    private LivingEntity in;
    private boolean foe;
    private int since;
    /** What it has brought out of a pocket: for how long it was to stay full yet; -1 for nothing. */
    private int kept = -1;
    /** One that is nobody's yet, and lies where it always has. */
    private boolean wild;
    // ---- how it is seen: how wide and how high it is rolled, in texels, and since when; how it twitches
    private int wide = 20, high = 20, rolled, twitch, breath;

    public HungryRugEntity(BlockPos pos, BlockState state) {
        super(Strange.HUNGRY_RUG_ENTITY, pos, state);
    }

    @Override
    Vec3d eyes() {
        return new Vec3d(this.pos.getX() + 0.5, this.pos.getY() + 0.3, this.pos.getZ() + 0.5);
    }

    private Vec3d middle() {
        return new Vec3d(this.pos.getX() + 0.5, this.pos.getY() + 0.0625, this.pos.getZ() + 0.5);
    }

    @Override
    void enroll(ServerWorld world) {
        if (this.owner() != null) {
            Muster.enter(world, this.pos, this.owner(), "block.dreamrift.hungry_rug");
        }
    }

    @Override
    boolean wild() {
        return this.wild;
    }

    void setWild() {
        this.wild = true;
        this.tell();
    }

    /** Whether it can be taken up: whoever wants one that is nobody's has to let it have its fill first. */
    boolean tame() {
        return !this.wild || this.getCachedState().get(HungryRugBlock.MOOD) == Mood.FULL;
    }

    /** It has just been laid, and has to get used to the place first: it has no appetite for as long as after a meal. */
    void laid(ServerWorld world, UUID by) {
        this.setOwner(by);
        int left = this.kept >= 0 && Muster.won(world.getServer(), by, Muster.Won.BOGEY) ? this.kept : FULL;
        this.kept = -1;
        if (!Owls.dreamt(world)) {
            this.enroll(world);
        }
        if (left > 0) {
            this.until = world.getTime() + left;
            this.turn(world, Mood.FULL);
        }
    }

    /** For how many ticks yet it is full. */
    int left() {
        return this.world == null || this.getCachedState().get(HungryRugBlock.MOOD) != Mood.FULL ? 0 : (int)MathHelper.clamp(this.until - this.world.getTime(), 0L, FULL);
    }

    /** How full it is, from 14 down to 1. */
    int fills() {
        return FULL <= 0 ? 0 : MathHelper.clamp(MathHelper.ceil(14.0F * this.left() / FULL), 1, 14);
    }

    private void turn(ServerWorld world, Mood to) {
        BlockState s = world.getBlockState(this.pos);
        if (s.getBlock() instanceof HungryRugBlock && s.get(HungryRugBlock.MOOD) != to) {
            world.setBlockState(this.pos, s.with(HungryRugBlock.MOOD, to), Block.NOTIFY_ALL);
            world.updateComparators(this.pos, s.getBlock());
        }
        this.tell();
    }

    // ------------------------------------------------------------------------------------------------ lying there

    static void watches(World w, BlockPos pos, BlockState state, HungryRugEntity rug) {
        ServerWorld world = (ServerWorld)w;
        long now = world.getTime() + (pos.asLong() * 31L & 63L);
        boolean awake = rug.stirs(world, now);
        switch (state.get(HungryRugBlock.MOOD)) {
            case HOLDS -> rug.holds(world);
            case FULL -> {
                if (++rug.since == 16) {
                    world.addSyncedBlockEvent(pos, state.getBlock(), SIGHS, 0);
                    rug.say(world, Strange.RUG_SIGHS, 0.9F, 0.95F + world.random.nextFloat() * 0.1F);
                }
                if (world.getTime() >= rug.until) {
                    rug.turn(world, Mood.HUNGRY);
                    rug.say(world, Strange.RUG_SMACKS, 0.7F, 0.95F + world.random.nextFloat() * 0.1F);
                } else if (now % 20 == 0) {
                    world.updateComparators(pos, state.getBlock());
                }
            }
            case HUNGRY -> {
                if (awake) {
                    rug.waits(world);
                }
            }
        }
    }

    @Override
    void lies(ServerWorld world) {
        if (this.in != null) {
            this.lets(world, false);
        }
    }

    /** Whether it would have this one at all. Whoever goes on tiptoe is not noticed, guards leave each other alone, and other people are none of its business unless it has been told. */
    private boolean likes(LivingEntity e) {
        return e.isAlive() && !e.isRemoved() && !e.isSpectator() && (e instanceof MobEntity || e instanceof PlayerEntity p && !p.getAbilities().creativeMode) && !(e instanceof HollowGuardEntity)
            && !Foes.boss(e) && e.getWidth() <= WIDEST && e.getHeight() <= HIGHEST && !e.hasVehicle() && !e.isSneaking() && !(e instanceof MobEntity m && (m.isAiDisabled() || !Mind.lets(m, Mind.Way.HELD))) && !Sway.has(e)
            && (this.wild || !Foes.stranger(e, this.owner()) || this.minds(e));
    }

    /** A stranger, and it has been told to mind them. */
    private boolean minds(LivingEntity e) {
        return this.getCachedState().get(HungryRugBlock.STRANGERS) && Foes.stranger(e, this.owner()) && this.world instanceof ServerWorld w && fair(w.getServer());
    }

    private void waits(ServerWorld world) {
        Vec3d c = this.middle();
        // (one that has learnt it reaches for enemies who only go by as well)
        double half = 0.44 + (this.keen() - 1.0) * 1.2, far = Stripes.knows(world, this.pos) ? half + 0.5 : half;
        LivingEntity best = null;
        for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, new Box(this.pos).expand(Math.max(0.5, far), 0.2, Math.max(0.5, far)), this::likes)) {
            double reach = Foes.monster(e) ? far : half;
            if (Math.abs(e.getX() - c.x) < reach && Math.abs(e.getZ() - c.z) < reach && e.getY() > c.y - 0.2 && e.getY() < c.y + 0.35 && (best == null || Foes.monster(e) && !Foes.monster(best))) {
                best = e;
            }
        }
        if (best != null) {
            this.takes(world, best);
        }
    }

    private void takes(ServerWorld world, LivingEntity e) {
        this.in = e;
        this.since = 0;
        this.foe = !this.wild && (Foes.monster(e) || Owls.dreamt(world) && Foes.uninvited(e) || this.minds(e));
        this.until = world.getTime() + (this.foe ? (int)(HOLDS * Stripes.better(world, this.pos)) : LETS);
        // (a texel or two of room about them, and up to the shoulders; whoever walks upright has arms, and those are not counted in how wide they are)
        this.wide = Math.max(8, MathHelper.ceil((e.getWidth() * 16.0F + (e.getHeight() > e.getWidth() * 1.8F ? 9.0F : 3.0F)) / 2.0F) * 2);
        this.high = MathHelper.clamp(Math.round(e.getHeight() * 16.0F * 0.7F), 6, 30);
        e.stopRiding();
        e.fallDistance = 0.0F;
        Vec3d c = this.middle();
        if (e instanceof ServerPlayerEntity p) {
            p.setVelocity(Vec3d.ZERO);
            p.requestTeleport(c.x, c.y, c.z);
        }
        this.turn(world, Mood.HOLDS);
        this.say(world, Strange.RUG_ROLLS, 1.0F, 0.95F + world.random.nextFloat() * 0.1F);
        ServerPlayerEntity host = this.owner() == null ? null : world.getServer().getPlayerManager().getPlayer(this.owner());
        if (host != null && this.foe) {
            Deeds.grant(host, "rug_rolls");
        }
    }

    private void holds(ServerWorld world) {
        LivingEntity e = this.in;
        Vec3d c = this.middle();
        if (e == null || !e.isAlive() || e.isRemoved() || e.getWorld() != world || Math.abs(e.getX() - c.x) > 1.2 || Math.abs(e.getZ() - c.z) > 1.2 || Math.abs(e.getY() - c.y) > 1.6) {
            this.lets(world, false);
            return;
        }
        this.since++;
        if (e instanceof MobEntity m) {
            Vec3d at = m.getPos().lerp(c, 0.45);
            m.setPosition(at.x, c.y, at.z);
            m.setVelocity(Vec3d.ZERO);
            Sway.hold(m, 3);
        }
        if (this.since == 10) {
            this.say(world, Strange.RUG_SMACKS, 0.9F, 0.95F + world.random.nextFloat() * 0.1F);
        }
        if (this.since % 20 == 0) {
            world.addSyncedBlockEvent(this.pos, this.getCachedState().getBlock(), SQUEEZES, 0);
            this.say(world, Strange.RUG_SQUEEZES, 0.7F, 0.9F + world.random.nextFloat() * 0.2F);
            double hard = SQUEEZE * Stripes.grim(world, this.pos);
            if (this.foe && hard > 0.0 && e.getHealth() > hard + 0.5) {
                Through.presses(e, world.getDamageSources().create(Strange.SQUEEZED), (float)hard);
            }
        }
        if (world.getTime() >= this.until) {
            this.lets(world, true);
        }
    }

    /** Whoever was in it is out again, and stands beside it if it has let them go of its own accord. */
    private void lets(ServerWorld world, boolean out) {
        LivingEntity e = this.in;
        this.in = null;
        this.since = 0;
        this.until = world.getTime() + FULL;
        this.turn(world, FULL > 0 ? Mood.FULL : Mood.HUNGRY);
        if (e instanceof MobEntity m) {
            Sway.release(m);
        }
        if (out && e != null && e.isAlive() && e.getWorld() == world) {
            // over its fringe, to the side on which there is room
            Direction f = this.getCachedState().get(HungryRugBlock.FACING);
            for (Direction d : new Direction[]{f, f.getOpposite(), f.rotateYClockwise(), f.rotateYCounterclockwise()}) {
                if (world.isSpaceEmpty(e, e.getBoundingBox().offset(d.getOffsetX() * 0.9, 0.1, d.getOffsetZ() * 0.9))) {
                    e.setVelocity(d.getOffsetX() * 0.30, 0.26, d.getOffsetZ() * 0.30);
                    e.velocityModified = true;
                    break;
                }
            }
        }
        this.say(world, Strange.RUG_LETS, 0.9F, 0.95F + world.random.nextFloat() * 0.1F);
    }

    /** Somebody pulls at its fringe: whoever is in it is let go. They themselves have no hand free for that. */
    void pulled(ServerPlayerEntity by) {
        if (by != this.in) {
            this.lets(by.getServerWorld(), true);
        }
    }

    private void say(ServerWorld world, SoundEvent what, float loud, float pitch) {
        world.playSound(null, this.pos.getX() + 0.5, this.pos.getY() + 0.3, this.pos.getZ() + 0.5, what, SoundCategory.BLOCKS, loud, pitch);
    }

    // ------------------------------------------------------------------------------------------------ what is kept

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putLong("Until", this.until);
        if (this.wild) {
            nbt.putBoolean("Wild", true);
        }
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Until")) {
            this.until = nbt.getLong("Until");
        }
        this.wild = nbt.getBoolean("Wild");
        this.kept = nbt.contains("Left") ? nbt.getInt("Left") : -1;
        if (nbt.contains("Wide")) {
            this.wide = nbt.getInt("Wide");
            this.high = nbt.getInt("High");
        }
    }

    @Override
    public NbtCompound toInitialChunkDataNbt() {
        NbtCompound n = super.toInitialChunkDataNbt();
        n.putLong("Until", this.until);
        n.putInt("Wide", this.wide);
        n.putInt("High", this.high);
        n.putBoolean("Wild", this.wild);
        return n;
    }

    // ------------------------------------------------------------------------------------------------ how it is seen

    @Override
    public boolean onSyncedBlockEvent(int type, int data) {
        switch (type) {
            case SQUEEZES -> this.twitch = 9;
            case SIGHS -> this.breath = 24;
            default -> {
                return super.onSyncedBlockEvent(type, data);
            }
        }
        return true;
    }

    static void shown(World world, BlockPos pos, BlockState state, HungryRugEntity rug) {
        rug.rolled = MathHelper.clamp(rug.rolled + (state.get(HungryRugBlock.MOOD) == Mood.HOLDS ? 1 : -1), 0, 6);
        rug.twitch = Math.max(0, rug.twitch - 1);
        rug.breath = Math.max(0, rug.breath - 1);
    }

    /** How wide it is rolled up, in texels. */
    public int wide() {
        return this.wide;
    }

    /** How high it stands just now, in texels: it rolls itself up in a few ticks. */
    public int high() {
        return this.rolled >= 6 ? this.high : this.high * this.rolled / 6;
    }

    /** By how many texels it is drawn in, or pushed out, just now. */
    public int twitches() {
        return this.twitch > 6 ? -1 : this.twitch > 3 ? 1 : 0;
    }

    /** How high the lump in its middle is, in texels: 0 to 4. */
    public int lump() {
        int left = this.left();
        if (left <= 0) {
            return 0;
        }
        int h = 1 + left * 3 / (FULL + 1);
        long t = this.world.getTime() + (this.pos.asLong() * 31L & 63L);
        return h + (this.breath > 8 || t % 50 < 14 ? 1 : 0);
    }

    /** How far the lump has crept from the middle, in texels. */
    public int creeps() {
        long t = this.world.getTime() + (this.pos.asLong() * 17L & 255L);
        return Math.round(2.0F * MathHelper.sin(t * 0.016F));
    }
}
