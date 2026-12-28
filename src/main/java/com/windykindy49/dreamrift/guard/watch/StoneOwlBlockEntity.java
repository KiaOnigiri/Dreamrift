package com.windykindy49.dreamrift.guard.watch;

import com.windykindy49.dreamrift.core.Deeds;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.guard.Dreamt;
import com.windykindy49.dreamrift.guard.Fitted;
import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.guard.Muster;
import com.windykindy49.dreamrift.guard.Through;
import com.windykindy49.dreamrift.quiet.QuietGear;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationPropertyHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** What the stone owl knows and does: whom it has noticed, how often it has to hoot for them, and how it holds its head. */
public class StoneOwlBlockEntity extends BlockEntity implements Dreamt, Fitted {
    /** How far the owl notices an enemy, in blocks: by night, and by day, when it is half asleep. */
    public static double SEES = 24.0, SEES_BY_DAY = 12.0;
    /** How much farther one sees that has a lens before its eye. By day it sees with it as well as by night. */
    public static double LENS = 1.5;
    /** How near an enemy has to be to be noticed through a wall, in blocks. */
    public static double HEARS = 7.0;
    /** For how long whoever it has noticed stays pointed out to the other guards, in ticks. */
    public static int MARKS = 100;
    /** How many times it hoots at the most, however many have come. */
    public static int HOOTS = 5;
    /** Ticks after which it hoots again for somebody it had lost sight of. */
    public static int FORGETS = 600;
    /** How near phantoms come to it, in blocks. */
    public static double PHANTOMS = 24.0;

    static final int TOUCHED = 1, HOOTED = 2;
    /** So long it waits whether more of them come, and so long it is from one hoot to the next. */
    private static final int GATHERS = 14, APART = 17;

    private UUID owner;
    // ---- what the server knows
    private final Map<UUID, Long> known = new HashMap<>();
    private final List<LivingEntity> seen = new ArrayList<>();
    private int fresh, hoots, nextHoot, noticed;
    private long hootAt;
    /** The one it keeps an eye on, for whoever looks at it; 0 for nobody. */
    private int foe;
    /** It is no more than the stone it is made of: so it is while a boss is about, while there is nobody near for it to guard, in a nightmare, and wherever it has only been dreamt along with something else. */
    private boolean sleeps, dozes, rolled;
    /** The one of its master's that never dozes: day and night are the same to it. */
    private boolean wakeful;
    /** How much farther than others it sees and hears: its master has got the better of the Night Terror. */
    private double keen = 1.0;
    /** What it has learnt by standing guard in the quiet hour: whom it has noticed everybody sees, and for longer; and whoever it notices stands rooted to the spot for a moment. */
    private boolean shows, nails;
    /** It comes out of a pocket where it has kept in mind that it minded strangers. */
    private boolean minded;
    /** It has a lens before one eye. */
    private boolean lens;
    // ---- how it is seen: the head turned about, bent and tilted; the lids; the ears, the wings, the light in its eyes
    private float yaw, wasYaw, pitch, wasPitch, roll, wasRoll, ears, wasEars, wings, wasWings, glow, wasGlow;
    private float fromYaw, fromPitch, fromRoll, toYaw, toPitch, toRoll;
    private int jerk, jerks, holds, lid, blinks, blinkIn = 60, tiltIn = 80, glanceIn = 40, heldFor, touched, hooting;
    private Entity watched;

    public StoneOwlBlockEntity(BlockPos pos, BlockState state) {
        super(Watch.STONE_OWL_ENTITY, pos, state);
    }

    public UUID owner() {
        return this.owner;
    }

    public boolean sleeps() {
        return this.sleeps;
    }

    public void setOwner(UUID owner) {
        this.owner = owner;
        this.rolled = false;
        this.markDirty();
    }

    boolean shows() {
        return this.shows;
    }

    public boolean lens() {
        return this.lens;
    }

    /** Somebody puts a lens before its eye. */
    @Override
    public boolean fits(ItemStack what, ServerPlayerEntity by) {
        if (this.lens || !what.isOf(QuietGear.LENS) || !(this.world instanceof ServerWorld w) || Owls.dreamt(w)) {
            return false;
        }
        this.lens = true;
        this.markDirty();
        w.updateListeners(this.pos, this.getCachedState(), this.getCachedState(), Block.NOTIFY_LISTENERS);
        w.addSyncedBlockEvent(this.pos, this.getCachedState().getBlock(), TOUCHED, 0);
        w.playSound(null, this.pos, SoundEvents.ITEM_SPYGLASS_USE, SoundCategory.BLOCKS, 1.0F, 1.0F);
        return true;
    }

    /** How many of them it has an eye on now. */
    public int noticed() {
        return this.noticed;
    }

    boolean knows(LivingEntity e) {
        return this.known.containsKey(e.getUuid());
    }

    List<LivingEntity> seen() {
        return this.seen;
    }

    /** Its eyes. */
    Vec3d eyes() {
        return new Vec3d(this.pos.getX() + 0.5, this.pos.getY() + 0.72, this.pos.getZ() + 0.5);
    }

    @Override
    public void setWorld(World world) {
        super.setWorld(world);
        Owls.add(this);
    }

    @Override
    public void markRemoved() {
        super.markRemoved();
        Owls.remove(this);
    }

    @Override
    public void cancelRemoval() {
        super.cancelRemoval();
        Owls.add(this);
    }

    // ------------------------------------------------------------------------------------------------ on watch

    static void watches(World w, BlockPos pos, BlockState state, StoneOwlBlockEntity owl) {
        ServerWorld world = (ServerWorld)w;
        long now = world.getTime() + (pos.asLong() * 31L & 63L);
        boolean dream = Owls.dreamt(world);
        if (!owl.stirs(world, state, dream, now % 10 == 0)) {
            return;
        }
        boolean day = !dream && !owl.wakeful && !owl.lens && world.isDay();
        if (now % (day ? 40 : 10) == 0) {
            owl.look(world, state, day);
        }
        if (now % 10 == 5) {
            Owls.phantoms(world, owl);
        }
        owl.hoot(world);
    }

    /**
     * Whether it does anything at all now. Near a boss it does not, nor where there is nobody for it to guard. In the dream of whoever has one at home there is one too, and it serves whoever dreams it; but
     * it has no eyes for a nightmare, nor does it wake in a dream that is not one's own.
     */
    private boolean stirs(ServerWorld world, BlockState state, boolean dream, boolean asks) {
        boolean hushed = Foes.hushed(world, this.eyes());
        if (!hushed && asks) {
            if (dream) {
                ServerPlayerEntity host = Owls.dreamer(world, this.pos);
                this.owner = host == null ? null : host.getUuid();
                this.dozes = host == null || !DreamerState.of(host).nightmare.isEmpty();
            } else {
                if (!this.rolled) {
                    this.rolled = true;
                    Muster.enter(world, this.pos, this.owner, "block.dreamrift.stone_owl");
                }
                this.dozes = !Muster.attended(world, this.eyes(), this.owner);
                if (this.wakeful != Muster.sleepless(world, this.pos)) {
                    this.wakeful = !this.wakeful;
                    world.updateListeners(this.pos, state, state, Block.NOTIFY_LISTENERS);
                }
            }
            this.keen = Muster.sight(world, this.pos, this.owner);
            this.shows = com.windykindy49.dreamrift.quiet.Stripes.knows(world, this.pos);
            this.nails = com.windykindy49.dreamrift.quiet.Stripes.grimly(world, this.pos);
        }
        boolean sleeps = hushed || this.dozes;
        if (sleeps != this.sleeps) {
            this.sleeps = sleeps;
            this.seen.clear();
            this.fresh = this.hoots = this.foe = 0;
            this.known.clear();
            if (this.noticed != 0) {
                this.noticed = 0;
                world.updateComparators(this.pos, state.getBlock());
            }
            world.updateListeners(this.pos, state, state, Block.NOTIFY_LISTENERS);
        }
        return !sleeps;
    }

    /** Whom it minds. Whoever comes into a dream without being asked is minded in any case. */
    private boolean minds(LivingEntity e, boolean dream, boolean strangers) {
        return Foes.monster(e) || strangers && Foes.stranger(e, this.owner) || dream && Foes.uninvited(e);
    }

    private void look(ServerWorld world, BlockState state, boolean day) {
        double r = (day ? SEES_BY_DAY : SEES) * this.keen * (this.lens ? LENS : 1.0), ear = HEARS * this.keen;
        boolean dream = Owls.dreamt(world), strangers = this.owner != null && (dream || state.get(StoneOwlBlock.STRANGERS));
        Vec3d eyes = this.eyes();
        long now = world.getTime();
        this.seen.clear();
        for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, new Box(this.pos).expand(r), e -> this.minds(e, dream, strangers))) {
            double d = e.getPos().add(0.0, e.getHeight() * 0.5, 0.0).squaredDistanceTo(eyes);
            // (it hears through a wall whoever is on its own floor; what goes on in the caves below is none of its business)
            boolean near = d < ear * ear && Math.abs(e.getY() - this.pos.getY()) < 4.0;
            if (d <= r * r && (near || Through.makesOut(world, eyes, e))) {
                this.seen.add(e);
            }
        }
        this.seen.sort(Comparator.comparingInt((LivingEntity e) -> -Foes.pressing(e)).thenComparingDouble(e -> e.squaredDistanceTo(eyes)));
        this.known.values().removeIf(t -> now - t > FORGETS);
        for (LivingEntity e : this.seen) {
            Foes.mark(e, this.shows ? MARKS * 2 : MARKS);
            if (this.nails && !this.known.containsKey(e.getUuid()) && e instanceof net.minecraft.entity.mob.MobEntity m) {
                com.windykindy49.dreamrift.guard.Mind.of(m).hold(26);
            }
            // (one of them calls for each that has come, however many owls sit about)
            if (this.known.put(e.getUuid(), now) == null && !Owls.told(this, e)) {
                if (this.fresh++ == 0) {
                    this.hootAt = now + GATHERS;
                }
            }
        }
        int first = this.seen.isEmpty() ? 0 : this.seen.get(0).getId();
        if (first != this.foe) {
            this.foe = first;
            world.updateListeners(this.pos, state, state, Block.NOTIFY_LISTENERS);
        }
        if (this.noticed != this.seen.size()) {
            this.noticed = this.seen.size();
            world.updateComparators(this.pos, state.getBlock());
        }
    }

    /** As many have come at once, so many times it hoots; and whoever has set it here hears it in their sleep. */
    private void hoot(ServerWorld world) {
        if (this.fresh > 0 && this.hoots == 0 && world.getTime() >= this.hootAt) {
            this.hoots = Math.min(HOOTS, this.fresh);
            this.fresh = 0;
            this.nextHoot = 0;
        }
        if (this.hoots == 0 || this.nextHoot-- > 0) {
            return;
        }
        this.hoots--;
        this.nextHoot = this.hoots == 0 ? 50 : APART;
        float pitch = 0.97F + world.random.nextFloat() * 0.06F;
        world.playSound(null, this.pos, Watch.OWL_HOOTS, SoundCategory.BLOCKS, 2.0F, pitch);
        world.addSyncedBlockEvent(this.pos, this.getCachedState().getBlock(), HOOTED, 0);
        ServerPlayerEntity host = this.owner == null ? null : world.getServer().getPlayerManager().getPlayer(this.owner);
        if (host != null && (SleepManager.isAsleep(host) || host.getWorld() == world && host.squaredDistanceTo(this.eyes()) < 48.0 * 48.0)) {
            Deeds.grant(host, "stone_owl");
        }
        if (host != null && host.getWorld() != world && SleepManager.isAsleep(host)) {
            host.playSound(Watch.OWL_HOOTS_IN_DREAM, SoundCategory.BLOCKS, 1.0F, pitch);
        }
    }

    // ------------------------------------------------------------------------------------------------ what is kept and told

    /** One that is taken up by whoever has got the better of the Bogey keeps in mind whom it minded, and has its lens on; there is nothing to be seen on it if it minded only monsters, and with its own eyes. */
    static void keep(ItemStack stack, boolean strangers, boolean lens) {
        if (strangers) {
            stack.getOrCreateSubNbt(BlockItem.BLOCK_ENTITY_TAG_KEY).putBoolean("Strangers", true);
        }
        if (lens) {
            stack.getOrCreateSubNbt(BlockItem.BLOCK_ENTITY_TAG_KEY).putBoolean("Lens", true);
        }
    }

    /** Whether one in a pocket has that in mind: its ears stand up. */
    public static boolean kept(ItemStack stack) {
        NbtCompound n = BlockItem.getBlockEntityNbt(stack);
        return n != null && n.getBoolean("Strangers");
    }

    /** And whether it has a lens on. */
    public static boolean lens(ItemStack stack) {
        NbtCompound n = BlockItem.getBlockEntityNbt(stack);
        return n != null && n.getBoolean("Lens");
    }

    /** Whether it has come out of a pocket with that in mind. It is asked once. */
    boolean minded() {
        boolean was = this.minded;
        this.minded = false;
        return was;
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        if (this.owner != null) {
            nbt.putUuid("Owner", this.owner);
        }
        if (this.lens) {
            nbt.putBoolean("Lens", true);
        }
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.containsUuid("Owner")) {
            this.owner = nbt.getUuid("Owner");
        }
        this.minded = nbt.getBoolean("Strangers");
        this.lens = nbt.getBoolean("Lens");
        if (nbt.contains("Foe")) {
            this.foe = nbt.getInt("Foe");
            this.sleeps = nbt.getBoolean("Sleeps");
            this.wakeful = nbt.getBoolean("Wakeful");
        }
    }

    @Override
    public NbtCompound toInitialChunkDataNbt() {
        NbtCompound n = new NbtCompound();
        n.putInt("Foe", this.foe);
        n.putBoolean("Sleeps", this.sleeps);
        n.putBoolean("Wakeful", this.wakeful);
        n.putBoolean("Lens", this.lens);
        return n;
    }

    @Override
    public Packet<ClientPlayPacketListener> toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }

    @Override
    public boolean onSyncedBlockEvent(int type, int data) {
        if (type == TOUCHED) {
            this.touched = 40;
            return true;
        }
        if (type == HOOTED) {
            this.hooting = 12;
            return true;
        }
        return super.onSyncedBlockEvent(type, data);
    }

    // ------------------------------------------------------------------------------------------------ how it moves

    static void shown(World world, BlockPos pos, BlockState state, StoneOwlBlockEntity owl) {
        owl.move(world, state);
    }

    /** Whether the sun is up, as this side of the game has to reckon it. */
    private static boolean sunny(World world) {
        return !world.getDimension().hasFixedTime() && MathHelper.cos(world.getSkyAngle(1.0F) * (float)Math.PI * 2.0F) > 0.07F;
    }

    private void move(World world, BlockState state) {
        this.wasYaw = this.yaw;
        this.wasPitch = this.pitch;
        this.wasRoll = this.roll;
        this.wasEars = this.ears;
        this.wasWings = this.wings;
        this.wasGlow = this.glow;
        if (this.sleeps) {
            this.slumber();
            return;
        }
        boolean day = !this.wakeful && !this.lens && sunny(world);
        Entity enemy = this.foe == 0 ? null : world.getEntityById(this.foe);
        if (enemy != null && (!enemy.isAlive() || enemy.squaredDistanceTo(this.eyes()) > 64.0 * 64.0)) {
            enemy = null;
        }
        boolean awake = !day || enemy != null || this.touched > 0;
        this.attend(world, state, awake, enemy);
        this.turn(world, awake);
        this.blink(world, awake, enemy != null);
        this.ears += ((state.get(StoneOwlBlock.STRANGERS) || enemy != null ? 1.0F : 0.0F) - this.ears) * 0.25F;
        this.glow += ((enemy != null ? 1.0F : awake ? 0.5F : 0.12F) - this.glow) * 0.18F;
        this.wings += ((this.hooting > 4 ? 1.0F : 0.0F) - this.wings) * 0.45F;
        this.touched = Math.max(0, this.touched - 1);
        this.hooting = Math.max(0, this.hooting - 1);
    }

    /** Its head has sunk on its breast. Nothing wakes it. */
    private void slumber() {
        this.watched = null;
        this.jerks = 0;
        this.yaw *= 0.86F;
        this.pitch += (24.0F - this.pitch) * 0.12F;
        this.roll += (5.0F - this.roll) * 0.12F;
        this.ears += (0.0F - this.ears) * 0.12F;
        this.glow += (0.0F - this.glow) * 0.12F;
        this.wings += (0.0F - this.wings) * 0.3F;
        this.lid = Math.min(3, this.lid + 1);
    }

    /** What it looks at: an enemy first of all, then whoever has touched it, then whatever lives nearest; and if there is nobody, into the night. */
    private void attend(World world, BlockState state, boolean awake, Entity enemy) {
        if (enemy != null) {
            this.watched = enemy;
            this.heldFor = 0;
        } else if (this.touched == 39) {
            this.watched = world.getClosestPlayer(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5, 8.0, false);
            this.heldFor = 0;
        } else if (++this.heldFor % 10 == 0) {
            double reach = awake ? 16.0 : 6.0, least = reach * reach;
            Vec3d eyes = this.eyes();
            Entity best = null;
            double held = this.watched != null && this.watched.isAlive() && !this.watched.isRemoved() ? this.watched.squaredDistanceTo(eyes) : Double.MAX_VALUE;
            for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, new Box(this.pos).expand(reach), e -> e.isAlive() && !e.isSpectator() && !e.isInvisible() && !(e instanceof ArmorStandEntity))) {
                double d = e.squaredDistanceTo(eyes);
                if (d < least) {
                    least = d;
                    best = e;
                }
            }
            // (it does not let go of one for another at once)
            if (held > reach * reach || this.heldFor > 40 && Math.sqrt(least) + 1.5 < Math.sqrt(held)) {
                this.watched = best;
                this.heldFor = 0;
            }
        }
        if (this.watched != null) {
            if (this.watched.isRemoved() || !this.watched.isAlive()) {
                this.watched = null;
                return;
            }
            Vec3d to = this.watched.getPos().add(0.0, this.watched.getStandingEyeHeight() * 0.9, 0.0).subtract(this.eyes());
            float want = (float)(MathHelper.atan2(to.z, to.x) * 180.0 / Math.PI) - 90.0F - RotationPropertyHelper.toDegrees(state.get(StoneOwlBlock.ROTATION));
            // on round by the way it has been turning, as far as an owl can; and when it can no more, all the way back
            float next = this.yaw + MathHelper.wrapDegrees(want - this.yaw);
            this.toYaw(next > 270.0F ? next - 360.0F : next < -270.0F ? next + 360.0F : next);
            this.wantPitch = MathHelper.clamp((float)(-MathHelper.atan2(to.y, to.horizontalLength()) * 180.0 / Math.PI), -50.0F, 45.0F);
        } else if (--this.glanceIn <= 0) {
            this.glanceIn = (awake ? 30 : 160) + world.random.nextInt(awake ? 90 : 300);
            this.toYaw(world.random.nextInt(4) == 0 ? 0.0F : (world.random.nextFloat() - 0.5F) * (awake ? 260.0F : 90.0F));
            this.wantPitch = (awake ? 0.0F : 10.0F) + world.random.nextFloat() * 8.0F;
        }
    }

    private float wantYaw, wantPitch, wantRoll;

    private void toYaw(float yaw) {
        this.wantYaw = yaw;
    }

    /** It never turns its head slowly. It holds still, and then looks somewhere else at once; now and then it has to lay its head on one side to understand. */
    private void turn(World world, boolean awake) {
        if (--this.tiltIn <= 0) {
            boolean straight = this.wantRoll == 0.0F && this.watched != null && world.random.nextInt(3) > 0;
            this.wantRoll = straight ? (world.random.nextBoolean() ? 1.0F : -1.0F) * (16.0F + world.random.nextFloat() * 22.0F) : 0.0F;
            this.tiltIn = straight ? 24 + world.random.nextInt(50) : (awake ? 60 : 200) + world.random.nextInt(140);
        }
        float bend = this.wantPitch + (this.hooting > 0 ? 14.0F : 0.0F);
        if (this.jerks == 0) {
            float off = Math.max(Math.abs(this.wantYaw - this.yaw), Math.max(Math.abs(bend - this.pitch), Math.abs(this.wantRoll - this.roll)));
            if (off > (this.holds > 0 ? 13.0F : awake ? 3.0F : 9.0F)) {
                this.fromYaw = this.yaw;
                this.fromPitch = this.pitch;
                this.fromRoll = this.roll;
                this.toYaw = this.wantYaw;
                this.toPitch = bend;
                this.toRoll = this.wantRoll;
                float far = Math.abs(this.toYaw - this.fromYaw);
                this.jerks = MathHelper.clamp(3 + (int)(far / 26.0F), 3, 15);
                this.jerk = 0;
                this.holds = this.jerks + 5 + world.random.nextInt(12);
                if (far > 9.0F) {
                    world.playSoundAtBlockCenter(this.pos, Watch.OWL_TURNS, SoundCategory.BLOCKS, far > 90.0F ? 0.5F : 0.16F + far * 0.002F, 0.94F + world.random.nextFloat() * 0.12F, false);
                }
            }
        }
        this.holds = Math.max(0, this.holds - 1);
        if (this.jerks > 0) {
            // quick, and a hair too far, and back
            float t = ++this.jerk / (float)this.jerks, s = 1.4F, k = 1.0F + (s + 1.0F) * (t - 1.0F) * (t - 1.0F) * (t - 1.0F) + s * (t - 1.0F) * (t - 1.0F);
            this.yaw = this.fromYaw + (this.toYaw - this.fromYaw) * k;
            this.pitch = this.fromPitch + (this.toPitch - this.fromPitch) * k;
            this.roll = this.fromRoll + (this.toRoll - this.fromRoll) * k;
            if (this.jerk >= this.jerks) {
                this.jerks = 0;
            }
        }
    }

    /** The lids: 0 wide open, 3 shut. */
    private void blink(World world, boolean awake, boolean alarmed) {
        int rests = awake ? 0 : 2;
        if (this.blinks > 0) {
            this.blinks--;
        } else if (--this.blinkIn <= 0) {
            this.blinks = awake ? 3 : 20 + world.random.nextInt(120);
            this.blinkIn = (alarmed ? 140 : 50) + world.random.nextInt(130);
        }
        if (this.touched == 26) {
            this.blinks = 7;
        }
        int want = this.blinks > 0 ? 3 : rests;
        this.lid += Integer.signum(want - this.lid);
    }

    public float yaw(float delta) {
        return MathHelper.lerp(delta, this.wasYaw, this.yaw);
    }

    public float pitch(float delta) {
        return MathHelper.lerp(delta, this.wasPitch, this.pitch);
    }

    public float roll(float delta) {
        return MathHelper.lerp(delta, this.wasRoll, this.roll);
    }

    public float ears(float delta) {
        return MathHelper.lerp(delta, this.wasEars, this.ears);
    }

    public float wings(float delta) {
        return MathHelper.lerp(delta, this.wasWings, this.wings);
    }

    public float glow(float delta) {
        return MathHelper.lerp(delta, this.wasGlow, this.glow);
    }

    public int lid() {
        return this.lid;
    }
}
