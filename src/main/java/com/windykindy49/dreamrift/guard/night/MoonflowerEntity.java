package com.windykindy49.dreamrift.guard.night;

import com.windykindy49.dreamrift.core.Deeds;
import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.guard.Comer;
import com.windykindy49.dreamrift.guard.Dreamt;
import com.windykindy49.dreamrift.guard.Fitted;
import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.guard.Muster;
import com.windykindy49.dreamrift.guard.Through;
import com.windykindy49.dreamrift.quiet.QuietGear;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Function;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** What a moonflower knows and does: when to open and to shut, whom to shoot at, whether it has been watered, and how many of its petals are cut. It sits in the lower half. */
public class MoonflowerEntity extends BlockEntity implements Dreamt, Fitted {
    /** How far it sees an enemy, in blocks; and one that has been pointed out to it by another guard. */
    public static double REACH = 14.0, MARKED = 22.0;
    /** How hard a seed hits: 2 is a heart. */
    public static float HURTS = 4.0F;
    /** Ticks between two seeds; one that has been watered takes half as long. */
    public static int EVERY = 30;
    /** For how long whoever has been hit is seen through walls, in ticks. */
    public static int GLOWS = 20;
    /** How many times in one night petals can be cut from it. */
    public static int CUTS = 1;
    /** So many that stand open within so many blocks of each other have light enough for all; where there are more, each waits the longer between two seeds. */
    public static int SHARE = 6;
    public static double SHARE_NEAR = 10.0;

    private static final int AIMS = 12, STEP = OPENS() / Moonflower.WIDE;
    private static final int AIM = 1, SHOT = 2;
    /** Where one stands open just now, for those who look for flowers. */
    private static final Map<World, Set<BlockPos>> WIDE = Collections.synchronizedMap(new WeakHashMap<>());

    private UUID owner;
    private boolean watered;
    private int cuts, bare;
    /** The day on which something went off beside it: till the next one it stays shut. Or -1. */
    private long hurt = -1L;
    // ---- of this moment, not kept
    private LivingEntity target;
    private int next = AIMS + 8, moves, about = 1;
    private boolean asleep, stood, alone;
    private double farther = 1.0;
    /** Whom whoever looks at it sees it aim at. */
    private int seenTarget = -1;
    public FlowerMotion motion;
    /** Which way the moon is, for whoever looks at it: a dream has a moon of its own. */
    public static Function<World, Vec3d> moon = NightSky::moon;

    public MoonflowerEntity(BlockPos pos, BlockState state) {
        super(NightGuards.MOONFLOWER_ENTITY, pos, state);
    }

    private static int OPENS() {
        return FlowerMotion.OPENS;
    }

    // ---- what is kept
    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.owner = nbt.containsUuid("Owner") ? nbt.getUuid("Owner") : null;
        this.watered = nbt.getBoolean("Watered");
        this.cuts = nbt.getInt("Cuts");
        this.bare = nbt.getInt("Bare");
        this.hurt = nbt.contains("Hurt") ? nbt.getLong("Hurt") : -1L;
        this.seenTarget = nbt.contains("Target") ? nbt.getInt("Target") : -1;
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        if (this.owner != null) {
            nbt.putUuid("Owner", this.owner);
        }
        if (this.cuts > 0) {
            nbt.putInt("Cuts", this.cuts);
        }
        this.writeWhatStays(nbt);
    }

    /** What goes with it when it is dug up, if anything does. */
    private NbtCompound writeWhatStays(NbtCompound nbt) {
        if (this.watered) {
            nbt.putBoolean("Watered", true);
        }
        if (this.bare > 0) {
            nbt.putInt("Bare", this.bare);
        }
        if (this.hurt >= 0L) {
            nbt.putLong("Hurt", this.hurt);
        }
        return nbt;
    }

    /** What has been dug up has its water with it, if it is the flower of one whose guards keep what they have. Else it is like any other. */
    List<ItemStack> dug(List<ItemStack> all) {
        if (Grounds.keeps(this.world, this.owner)) {
            for (ItemStack s : all) {
                if (s.isOf(NightGuards.MOONFLOWER_ITEM)) {
                    BlockItem.setBlockEntityNbt(s, NightGuards.MOONFLOWER_ENTITY, this.writeWhatStays(new NbtCompound()));
                }
            }
        }
        return all;
    }

    /** It has been set here by hand. One that was grown already has to take root first: this night it has no petals to spare. */
    void rooted(PlayerEntity p) {
        if (this.getCachedState().get(Moonflower.AGE) == Moonflower.GROWN) {
            this.cuts = Math.max(this.cuts, CUTS);
        }
        this.belongs(p);
    }

    @Override
    public NbtCompound toInitialChunkDataNbt() {
        NbtCompound n = new NbtCompound();
        n.putBoolean("Watered", this.watered);
        n.putInt("Bare", this.bare);
        if (this.target != null) {
            n.putInt("Target", this.target.getId());
        }
        return n;
    }

    @Override
    public Packet<ClientPlayPacketListener> toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }

    private void tell() {
        if (this.world instanceof ServerWorld w) {
            w.getChunkManager().markForUpdate(this.pos);
        }
    }

    /** Whether it is only dreamt of. */
    boolean dreamt() {
        return this.world != null && Grounds.dreamt(this.world, this.owner);
    }

    void belongs(PlayerEntity p) {
        this.owner = p.getUuid();
        this.markDirty();
        this.stands();
    }

    private void stands() {
        Grounds.stands(this.world, this.pos, this.owner, NightGuards.MOONFLOWER);
    }

    public boolean watered() {
        return this.watered;
    }

    /** How many of its petals are gone till the next night. */
    public int bare() {
        return this.bare;
    }

    LivingEntity target() {
        return this.target;
    }

    @Override
    public void markRemoved() {
        super.markRemoved();
        if (this.world != null) {
            Set<BlockPos> all = WIDE.get(this.world);
            if (all != null) {
                all.remove(this.pos);
            }
        }
    }

    // ---- others who ask after it
    /** The flowers that stand open within so many blocks of here. */
    public static List<BlockPos> openNear(World world, BlockPos at, double reach) {
        Set<BlockPos> all = WIDE.get(world);
        List<BlockPos> near = new ArrayList<>();
        if (all != null) {
            for (BlockPos p : all.toArray(new BlockPos[0])) {
                if (p.isWithinDistance(at, reach) && Ground.lies(world, p) && Moonflower.blooms(world.getBlockState(p.up()))) {
                    near.add(p);
                }
            }
        }
        return near;
    }

    // ---- what one does with it
    /** Moon water on its roots: until it shuts it gathers light twice as fast. */
    boolean water() {
        if (this.watered) {
            return false;
        }
        this.watered = true;
        this.markDirty();
        this.tell();
        return true;
    }

    /**
     * Somebody gives it what it lives on. One that is young is grown up by it at once, as far as there is room over it; one that flowers has all its petals again, is whole, whatever has been done to it, and gathers light as if it had
     * been watered.
     */
    @Override
    public boolean fits(ItemStack what, ServerPlayerEntity by) {
        if (!what.isOf(QuietGear.FEED) || !(this.world instanceof ServerWorld w) || this.dreamt()) {
            return false;
        }
        boolean young = this.getCachedState().get(Moonflower.AGE) < Moonflower.GROWN, takes = false;
        if (young) {
            for (int n = 0; n < Moonflower.GROWN && NightGuards.MOONFLOWER.grow(w, this.pos, w.getBlockState(this.pos)); n++) {
                takes = true;
            }
        } else if (!this.watered || this.bare > 0 || this.cuts > 0 || this.hurt >= 0L) {
            this.watered = takes = true;
            this.bare = this.cuts = 0;
            this.hurt = -1L;
            this.markDirty();
            this.tell();
        }
        if (takes) {
            w.playSound(null, this.pos, NightGuards.FLOWER_DRINKS, SoundCategory.BLOCKS, 0.9F, 1.1F + w.random.nextFloat() * 0.1F);
            w.spawnParticles(NightGuards.MOTE, this.pos.getX() + 0.5, this.pos.getY() + (young ? 0.6 : 1.5), this.pos.getZ() + 0.5, 18, 0.35, 0.35, 0.35, 0.02);
        }
        return takes;
    }

    /** Something has gone off beside it. It stands that, if it is the flower of one whose guards mend by themselves: its petals are gone, and it is shut till the morning. */
    boolean harmed() {
        if (!(this.world instanceof ServerWorld w) || !Muster.won(w.getServer(), this.owner, Muster.Won.EATER)) {
            return false;
        }
        BlockState up = w.getBlockState(this.pos.up());
        if (this.getCachedState().get(Moonflower.AGE) == Moonflower.GROWN && up.getBlock() instanceof Moonflower) {
            this.hurt = Grounds.morning(w);
            this.bare = 6;
            this.target = null;
            w.setBlockState(this.pos.up(), up.with(Moonflower.OPEN, 0), Block.NOTIFY_ALL);
            w.spawnParticles(NightGuards.PETAL_FALLS, this.pos.getX() + 0.5, this.pos.getY() + 1.6, this.pos.getZ() + 0.5, 9, 0.35, 0.2, 0.35, 0.03);
            this.markDirty();
            this.tell();
        }
        return true;
    }

    /** Takes a petal or two off one that is open. They grow again by the next night. */
    boolean cut(ServerWorld world) {
        BlockState up = world.getBlockState(this.pos.up());
        if (!Moonflower.blooms(up) || this.cuts >= CUTS || this.dreamt()) {
            return false;
        }
        int n = 1 + world.random.nextInt(2);
        this.cuts++;
        this.bare = Math.min(6, this.bare + n);
        this.markDirty();
        this.tell();
        Block.dropStack(world, this.pos.up(), new ItemStack(NightGuards.PETAL, n));
        world.playSound(null, this.pos.up(), NightGuards.FLOWER_CUT, SoundCategory.BLOCKS, 0.9F, 0.95F + world.random.nextFloat() * 0.1F);
        world.spawnParticles(NightGuards.PETAL_FALLS, this.pos.getX() + 0.5, this.pos.getY() + 1.6, this.pos.getZ() + 0.5, 2, 0.25, 0.05, 0.25, 0.01);
        return true;
    }

    // ---- the keeper's side
    static void tick(World world, BlockPos pos, BlockState state, MoonflowerEntity e) {
        if (world instanceof ServerWorld w) {
            e.tick(w, pos);
        }
    }

    private void tick(ServerWorld world, BlockPos pos) {
        // while something great is about it is a lamp, and no more than that
        boolean hushed = Foes.hushed(world, Vec3d.ofCenter(pos));
        long now = world.getTime() + Grounds.turn(pos);
        if (now % 10L == 0L) {
            this.alone = Grounds.alone(world, pos, this.owner);
            this.seeToSky(world, pos);
        }
        if (now % 20L == 0L) {
            this.farther = Grounds.sight(world, pos, this.owner);
        }
        if (now % 200L == 0L) {
            this.stands();
        }
        BlockState up = world.getBlockState(pos.up());
        if (hushed || this.alone || !Moonflower.blooms(up)) {
            if (this.target != null) {
                this.target = null;
                this.tell();
            }
            this.next = AIMS + 8;
            return;
        }
        this.shootOn(world, pos, now);
    }

    /** Opens it step by step after dusk, and shuts it before dawn; under a roof it stays shut. None does it at quite the same moment as another. */
    private void seeToSky(ServerWorld world, BlockPos pos) {
        BlockPos high = pos.up();
        BlockState up = world.getBlockState(high);
        if (!(up.getBlock() instanceof Moonflower)) {
            return;
        }
        float late = (pos.asLong() * 0x9E3779B9L >>> 40 & 255L) / 255.0F * 0.010F;
        this.asleep = Grounds.nightmare(world, pos);
        if (this.hurt >= 0L && Grounds.morning(world) != this.hurt) {
            this.hurt = -1L;
            this.cuts = this.bare = 0;
            this.markDirty();
            this.tell();
        }
        boolean wants = NightSky.night(world, late) && world.isSkyVisible(high) && !this.asleep && this.hurt < 0L;
        int is = up.get(Moonflower.OPEN), to = !wants ? 0 : this.watered ? Moonflower.WIDE + 1 : Moonflower.WIDE;
        if (!this.stood && is != to && this.dreamt()) {
            // in a dream it is night from the first, and it has been open all along
            world.setBlockState(high, up.with(Moonflower.OPEN, to), Block.NOTIFY_ALL);
            is = to;
        }
        this.stood = true;
        this.about = to == 0 ? 1 : Math.max(1, openNear(world, pos, SHARE_NEAR).size());
        if (is != to && ++this.moves * 10 >= STEP) {
            this.moves = 0;
            if (is == 0 || is == Moonflower.WIDE && to == 0) {
                world.playSound(null, high, is == 0 ? NightGuards.FLOWER_OPENS : NightGuards.FLOWER_SHUTS, SoundCategory.BLOCKS, 0.8F, 0.94F + world.random.nextFloat() * 0.12F);
            }
            int step = is < to ? is + 1 : is - 1;
            world.setBlockState(high, up.with(Moonflower.OPEN, step), Block.NOTIFY_ALL);
            if (step == 0) {
                // the night is over for it: the water is drunk up, and by the next one its petals are whole
                this.watered = false;
                this.cuts = this.bare = 0;
                this.markDirty();
                this.tell();
            }
        }
        Set<BlockPos> all = WIDE.computeIfAbsent(world, k -> Collections.synchronizedSet(new java.util.HashSet<>()));
        if (is >= Moonflower.WIDE) {
            all.add(pos.toImmutable());
        } else {
            all.remove(pos);
        }
    }

    /** Where its heart is when it looks at this spot, and whence its seeds fly. */
    public static Vec3d heart(BlockPos pos, Vec3d at) {
        Vec3d top = new Vec3d(pos.getX() + 0.5, pos.getY() + FlowerMotion.STALK / 16.0, pos.getZ() + 0.5), look = at.subtract(top);
        look = look.lengthSquared() < 1.0E-4 ? new Vec3d(0.0, 1.0, 0.0) : look.normalize();
        return top.add(look.multiply((FlowerMotion.BEFORE + 1.0) / 16.0));
    }

    static Vec3d middle(Entity e) {
        return e.getPos().add(0.0, e.getHeight() * 0.55, 0.0);
    }

    /** An enemy near enough, or one that has been pointed out; and a stranger only when they have, where players may fight. */
    private boolean foe(LivingEntity e, Vec3d from) {
        boolean marked = Foes.marked(e);
        double reach = (marked ? Math.max(MARKED, REACH) : REACH) * this.farther;
        return middle(e).squaredDistanceTo(from) <= reach * reach && (Foes.monster(e, Comer.Blow.LIGHT) || marked && Foes.stranger(e, this.owner) && Grounds.war((ServerWorld)this.world));
    }

    private static boolean sees(ServerWorld world, Vec3d from, LivingEntity e) {
        return Through.shown(e) && (Through.clear(world, from, middle(e), e) || Through.clear(world, from, e.getEyePos(), e));
    }

    private void shootOn(ServerWorld world, BlockPos pos, long now) {
        Vec3d mid = new Vec3d(pos.getX() + 0.5, pos.getY() + 1.6, pos.getZ() + 0.5);
        if (this.target != null && (!this.target.isAlive() || this.target.getWorld() != world || !this.foe(this.target, mid))) {
            this.target = null;
        }
        if (now % 10L == 0L || this.target == null && now % 5L == 0L) {
            LivingEntity was = this.target, best = Foes.first(world, mid, Math.max(MARKED, REACH) * this.farther, e -> this.foe(e, mid) && sees(world, heart(pos, middle(e)), e));
            // whom it has begun with it goes on with, unless somebody more pressing has come: two who jostle each other would have it turn from the one to the other for ever
            if (was == null || best == null || Foes.pressing(best) > Foes.pressing(was) || !sees(world, heart(pos, middle(was)), was)) {
                this.target = best;
            }
            if (was != this.target) {
                // one that has just been noticed has to be turned to first
                this.next = Math.max(this.next, this.target == null ? 0 : AIMS + 4);
                this.tell();
            }
        }
        if (this.target == null) {
            if (this.next > AIMS + 4) {
                this.next--;
            }
            return;
        }
        int aims = this.watered ? AIMS * 2 / 3 : AIMS;
        if (--this.next == aims) {
            world.addSyncedBlockEvent(pos, this.getCachedState().getBlock(), AIM, aims);
            world.playSound(null, pos.up(), NightGuards.FLOWER_AIMS, SoundCategory.BLOCKS, 0.7F, (this.watered ? 1.25F : 1.0F) * (0.97F + world.random.nextFloat() * 0.06F));
        }
        if (this.next > 0) {
            return;
        }
        this.next = this.every();
        Vec3d at = middle(this.target), from = heart(pos, at);
        MoonSeedEntity seed = new MoonSeedEntity(world, from, at.subtract(from), this.target, this.pos, this.owner);
        world.spawnEntity(seed);
        world.addSyncedBlockEvent(pos, this.getCachedState().getBlock(), SHOT, 0);
        world.playSound(null, from.x, from.y, from.z, NightGuards.FLOWER_SHOOTS, SoundCategory.BLOCKS, 1.0F, 0.94F + world.random.nextFloat() * 0.12F);
    }

    /** Ticks between two of its seeds just now: half as many when it has been watered, and the more the more of them there are to share the light of one moon. */
    int every() {
        double share = Math.max(1.0, this.about / (double)Math.max(1, SHARE));
        return Math.max(2, (int)Math.round((this.watered ? EVERY / 2.0 : EVERY) * share));
    }

    /** A seed of its own has struck a monster: that is worth writing down. */
    static void struck(ServerWorld world, UUID owner) {
        ServerPlayerEntity p = owner == null ? null : world.getServer().getPlayerManager().getPlayer(owner);
        if (p != null) {
            Sonnik.learn(p, "guard_moonflower");
            Deeds.grant(p, "moonflower_shot");
        }
    }

    // ---- the side of whoever looks at it
    @Override
    public boolean onSyncedBlockEvent(int type, int data) {
        if (this.world != null && this.world.isClient() && this.motion != null) {
            if (type == AIM) {
                this.motion.aim(data);
            } else if (type == SHOT) {
                this.motion.shot();
            }
        }
        return type == AIM || type == SHOT;
    }

    static void seen(World world, BlockPos pos, BlockState state, MoonflowerEntity e) {
        Vec3d moon = MoonflowerEntity.moon.apply(world);
        if (e.motion == null) {
            e.motion = new FlowerMotion();
            e.motion.stand(moon);
        }
        Entity at = e.seenTarget < 0 ? null : world.getEntityById(e.seenTarget);
        e.motion.tick(moon, at == null || !at.isAlive() ? null : middle(at).subtract(pos.getX() + 0.5, pos.getY() + FlowerMotion.STALK / 16.0, pos.getZ() + 0.5).normalize());
    }
}
