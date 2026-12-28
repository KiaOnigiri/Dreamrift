package com.windykindy49.dreamrift.quiet.entity;

import com.windykindy49.dreamrift.quiet.Duty;
import com.windykindy49.dreamrift.quiet.Ward;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Whoever sleeps on the island, with the bed they sleep in: the same as in the waking world, down to the clothes. How deep they sleep is not written anywhere; it is seen by how they
 * breathe, by the letters that rise over them, and by how they lie.
 */
public class WardEntity extends Entity {
    /** What they are at: asleep; asleep with one eye open; whimpering; snoring; about to wake; rested; and not there at all just now. */
    public static final int SLEEPS = 0, HALF = 1, WHIMPERS = 2, SNORES = 3, WAKES = 4, RESTED = 5, GONE = 6;
    /** Which of them it is: see the kinds of those who sleep. */
    public static final int BABY = 0, VILLAGER = 1, SMITH = 2, CAT = 3, CANDLE = 4, EGG = 5, GARDEN = 6, GOLEM = 7, WARDEN = 8, SELF = 9, FRIEND = 10, FORGE = 11, SACK = 12, COCOON = 13;

    private static final TrackedData<Byte> KIND = DataTracker.registerData(WardEntity.class, TrackedDataHandlerRegistry.BYTE);
    private static final TrackedData<NbtCompound> LOOKS = DataTracker.registerData(WardEntity.class, TrackedDataHandlerRegistry.NBT_COMPOUND);
    private static final TrackedData<Byte> COLOUR = DataTracker.registerData(WardEntity.class, TrackedDataHandlerRegistry.BYTE);
    private static final TrackedData<Byte> FACING = DataTracker.registerData(WardEntity.class, TrackedDataHandlerRegistry.BYTE);
    private static final TrackedData<Byte> DEPTH = DataTracker.registerData(WardEntity.class, TrackedDataHandlerRegistry.BYTE);
    private static final TrackedData<Byte> COVER = DataTracker.registerData(WardEntity.class, TrackedDataHandlerRegistry.BYTE);
    private static final TrackedData<Byte> MOOD = DataTracker.registerData(WardEntity.class, TrackedDataHandlerRegistry.BYTE);
    private static final TrackedData<Byte> TEND = DataTracker.registerData(WardEntity.class, TrackedDataHandlerRegistry.BYTE);
    private static final TrackedData<Integer> STIRS = DataTracker.registerData(WardEntity.class, TrackedDataHandlerRegistry.INTEGER);

    /** On the side of the server: what is watched over. */
    public Ward ward;

    // ---- on the side of whoever looks: how far each of these has got
    public float sleep = 0.7F, sleepBefore = 0.7F, bare, bareBefore, rocks, rocksBefore, turn, turnBefore, up, upBefore, breath, breathBefore;
    /** How far the ground has closed over whoever is not there; and, of him whose heart is heard, how far it is into a beat, from 1 down to 0. */
    public float sunk, sunkBefore, beat, beatBefore;
    private int stirred, nextBeat = 30;
    private float turnTo;

    public WardEntity(EntityType<? extends WardEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
        this.noClip = true;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(KIND, (byte)0);
        this.dataTracker.startTracking(LOOKS, new NbtCompound());
        this.dataTracker.startTracking(COLOUR, (byte)-1);
        this.dataTracker.startTracking(FACING, (byte)2);
        this.dataTracker.startTracking(DEPTH, (byte)70);
        this.dataTracker.startTracking(COVER, (byte)0);
        this.dataTracker.startTracking(MOOD, (byte)0);
        this.dataTracker.startTracking(TEND, (byte)0);
        this.dataTracker.startTracking(STIRS, 0);
    }

    public void is(int kind, NbtCompound looks, int colour, Direction facing) {
        this.dataTracker.set(KIND, (byte)kind);
        this.dataTracker.set(LOOKS, looks);
        this.dataTracker.set(COLOUR, (byte)colour);
        this.dataTracker.set(FACING, (byte)facing.getId());
        this.calculateDimensions();
    }

    public int kind() {
        return this.dataTracker.get(KIND);
    }

    /** Whether it is a thing that is watched over, and nobody who breathes. */
    public boolean thing() {
        int k = this.kind();
        return k >= CANDLE && k <= GARDEN || k >= FORGE;
    }

    public NbtCompound looks() {
        return this.dataTracker.get(LOOKS);
    }

    /** Of what colour the bed is; -1 if there is none. */
    public int colour() {
        return this.dataTracker.get(COLOUR);
    }

    /** Where the head of the bed is. */
    public Direction facing() {
        return Direction.byId(this.dataTracker.get(FACING));
    }

    public void depth(float depth) {
        this.dataTracker.set(DEPTH, (byte)MathHelper.ceil(MathHelper.clamp(depth, 0.0F, 1.0F) * 100.0F));
    }

    /** How deep the sleep is, 0 to 1. */
    public float depth() {
        return this.dataTracker.get(DEPTH) / 100.0F;
    }

    public void cover(int down) {
        this.dataTracker.set(COVER, (byte)down);
    }

    /** How far the blanket has slid, 0 to 3. */
    public int cover() {
        return this.dataTracker.get(COVER);
    }

    public void mood(int mood) {
        this.dataTracker.set(MOOD, (byte)mood);
    }

    public int mood() {
        return this.dataTracker.get(MOOD);
    }

    /** What is being done for them: nothing, the blanket is drawn up, the bed is rocked. */
    public void tend(int how) {
        this.dataTracker.set(TEND, (byte)how);
    }

    public int tend() {
        return this.dataTracker.get(TEND);
    }

    /** They turn over. */
    public void stir() {
        this.dataTracker.set(STIRS, this.dataTracker.get(STIRS) + 1);
    }

    /** The clock strikes. */
    public void stroke() {
    }

    /** Where their head is. */
    public Vec3d head() {
        if (this.colour() < 0) {
            return this.getPos().add(0.0, switch (this.kind()) {
                case CANDLE -> 0.5;
                case EGG, GARDEN -> 0.4;
                case GOLEM -> 1.75;
                case WARDEN -> 1.15;
                case FORGE -> 1.05;
                case SACK -> 0.85;
                case COCOON -> 0.8;
                default -> 0.25;
            }, 0.0).add(Vec3d.of(this.facing().getVector()).multiply(this.kind() == WARDEN ? 0.75 : 0.0));
        }
        Direction d = this.facing();
        return this.getPos().add(d.getOffsetX() * 0.62, 0.32, d.getOffsetZ() * 0.62);
    }

    @Override
    public EntityDimensions getDimensions(EntityPose pose) {
        return switch (this.kind()) {
            case CAT -> EntityDimensions.changing(0.8F, 0.5F);
            case CANDLE -> EntityDimensions.changing(0.5F, 0.85F);
            case EGG -> EntityDimensions.changing(0.75F, 0.9F);
            case GARDEN -> EntityDimensions.changing(0.1F, 0.1F);
            case GOLEM -> EntityDimensions.changing(1.5F, 2.0F);
            case WARDEN -> EntityDimensions.changing(1.7F, 1.15F);
            case FORGE -> EntityDimensions.changing(1.05F, 1.2F);
            case SACK -> EntityDimensions.changing(1.0F, 1.1F);
            case COCOON -> EntityDimensions.changing(0.6F, 1.0F);
            default -> super.getDimensions(pose);
        };
    }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (KIND.equals(data)) {
            this.calculateDimensions();
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient()) {
            return;
        }
        this.sleepBefore = this.sleep;
        this.bareBefore = this.bare;
        this.rocksBefore = this.rocks;
        this.turnBefore = this.turn;
        this.upBefore = this.up;
        this.breathBefore = this.breath;
        this.sleep += (this.depth() - this.sleep) * 0.12F;
        this.bare += (this.cover() - this.bare) * (this.tend() == 1 ? 0.10F : 0.22F);
        this.rocks += ((this.tend() == 2 ? 1.0F : 0.0F) - this.rocks) * 0.08F;
        int stirs = this.dataTracker.get(STIRS);
        if (stirs != this.stirred) {
            // over onto the other side, and by and by onto the back again
            this.stirred = stirs;
            this.turnTo = (this.turnTo > 0.0F ? -1.0F : 1.0F) * (0.55F + this.random.nextFloat() * 0.45F);
        } else if (this.random.nextInt(260) == 0) {
            this.turnTo = this.random.nextInt(3) == 0 ? 0.0F : (this.random.nextFloat() - 0.5F) * 0.9F;
        }
        this.turn += (this.turnTo - this.turn) * 0.11F;
        this.up += ((this.mood() == WAKES ? 1.0F : 0.0F) - this.up) * 0.10F;
        this.sunkBefore = this.sunk;
        this.sunk = MathHelper.stepTowards(this.sunk, this.mood() == GONE ? 1.0F : 0.0F, 0.031F);
        if (this.kind() == WARDEN) {
            this.beats();
        }
        // deep: long and slow; hardly asleep: short and quick
        this.breath += MathHelper.lerp(this.sleep, 0.21F, 0.085F) * (this.mood() == WHIMPERS ? 1.7F : 1.0F);
    }

    /** The heart of him who hears everything: slow while he sleeps well, and the quicker the less he does. The ground he goes down into, and comes up from, is thrown up about him. */
    private void beats() {
        World world = this.getWorld();
        this.beatBefore = this.beat;
        this.beat = Math.max(0.0F, this.beat - 0.09F);
        if (--this.nextBeat <= 0 && this.mood() != GONE && this.sunk < 0.2F) {
            this.nextBeat = Math.round(MathHelper.lerp(MathHelper.clamp(this.sleep, 0.0F, 1.0F), 11.0F, 52.0F));
            this.beat = 1.0F;
            world.playSound(this.getX(), this.getY(), this.getZ(), net.minecraft.sound.SoundEvents.ENTITY_WARDEN_HEARTBEAT, net.minecraft.sound.SoundCategory.NEUTRAL, MathHelper.lerp(this.sleep, 2.4F, 0.9F), 0.95F + this.random.nextFloat() * 0.1F, false);
        }
        if (this.sunk != this.sunkBefore) {
            net.minecraft.block.BlockState on = world.getBlockState(this.getBlockPos().down());
            for (int n = 0; n < 7 && !on.isAir(); n++) {
                world.addParticle(new net.minecraft.particle.BlockStateParticleEffect(net.minecraft.particle.ParticleTypes.BLOCK, on), this.getX() + (this.random.nextDouble() - 0.5) * 2.0, this.getY() + 0.05, this.getZ() + (this.random.nextDouble() - 0.5) * 2.0, 0.0, 0.1, 0.0);
            }
        }
    }

    /** How far in the breath is, -1 to 1. */
    public float breath(float delta) {
        return MathHelper.sin(MathHelper.lerp(delta, this.breathBefore, this.breath));
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) {
            return ActionResult.PASS;
        }
        if (player instanceof ServerPlayerEntity p) {
            Duty d = Duty.of(this);
            if (d != null) {
                d.tends(p);
            }
        }
        return ActionResult.CONSUME;
    }

    /** Nobody strikes one who sleeps without waking them. */
    @Override
    public boolean damage(DamageSource source, float amount) {
        if (!this.getWorld().isClient() && this.ward != null && source.getAttacker() instanceof ServerPlayerEntity) {
            this.ward.struck();
        }
        return false;
    }

    /** (A bed of plants is not one thing that could be struck: one looks at each of them by itself.) */
    @Override
    public boolean canHit() {
        return !this.isRemoved() && this.kind() != GARDEN && this.mood() != GONE;
    }

    /** (Somebody of iron is in one's way, asleep or not.) */
    @Override
    public boolean isCollidable() {
        return this.kind() == GOLEM || this.kind() == WARDEN && this.mood() != GONE;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
    }
}
