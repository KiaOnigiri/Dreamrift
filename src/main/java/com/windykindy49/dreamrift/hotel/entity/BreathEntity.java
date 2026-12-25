package com.windykindy49.dreamrift.hotel.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/**
 * The walls of a room that breathes. Nothing of the room moves: what one sees swell is drawn before the wallpaper (client: Papers), after the same reckoning by which the house pushes whoever stands
 * in its way (Linen.Breathing). Both are here.
 */
public class BreathEntity extends Entity {
    /** One breath, in ticks: the walls stand back; they come; they meet; they go. */
    public static int REST = 52, IN = 26, HELD = 14, OUT = 30;
    /** How far each wall comes, in blocks, and by how much it still leaves the middle free when it has come. */
    public static final double FAR = 3.35;
    private static final TrackedData<BlockPos> CORNER = DataTracker.registerData(BreathEntity.class, TrackedDataHandlerRegistry.BLOCK_POS);
    private static final TrackedData<Integer> WIDE = DataTracker.registerData(BreathEntity.class, TrackedDataHandlerRegistry.INTEGER), LONG = DataTracker.registerData(BreathEntity.class, TrackedDataHandlerRegistry.INTEGER);
    /** Where the niches are: for each cell of the length one digit, 0 for none, 1 for the wall to the west, 2 for the one to the east. */
    private static final TrackedData<String> NICHES = DataTracker.registerData(BreathEntity.class, TrackedDataHandlerRegistry.STRING);
    /** At which time of the world its first breath began. */
    private static final TrackedData<Long> SINCE = DataTracker.registerData(BreathEntity.class, TrackedDataHandlerRegistry.LONG);

    public BreathEntity(EntityType<? extends BreathEntity> type, World world) {
        super(type, world);
        this.noClip = true;
        this.setNoGravity(true);
        this.ignoreCameraFrustum = true;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(CORNER, BlockPos.ORIGIN);
        this.dataTracker.startTracking(WIDE, 9);
        this.dataTracker.startTracking(LONG, 30);
        this.dataTracker.startTracking(NICHES, "");
        this.dataTracker.startTracking(SINCE, 0L);
    }

    public BreathEntity of(BlockPos corner, int wide, int length, String niches) {
        this.dataTracker.set(CORNER, corner.toImmutable());
        this.dataTracker.set(WIDE, wide);
        this.dataTracker.set(LONG, length);
        this.dataTracker.set(NICHES, niches);
        this.dataTracker.set(SINCE, this.getWorld().getTime());
        this.refreshPositionAndAngles(corner.getX() + wide / 2.0, corner.getY() + 1.0, corner.getZ() + length / 2.0, 0.0F, 0.0F);
        return this;
    }

    public BlockPos corner() {
        return this.dataTracker.get(CORNER);
    }

    public int wide() {
        return this.dataTracker.get(WIDE);
    }

    public int length() {
        return this.dataTracker.get(LONG);
    }

    /** Where in its breath it is, in ticks. */
    public double phase(double time) {
        double all = REST + IN + HELD + OUT;
        return ((time - this.dataTracker.get(SINCE)) % all + all) % all;
    }

    private static double soft(double t) {
        t = MathHelper.clamp(t, 0.0, 1.0);
        return t * t * (3.0 - 2.0 * t);
    }

    /** How far in the walls are, from 0 to 1. */
    public static double in(double phase) {
        // (while they stand back they are not quite still)
        double rest = 0.018 * (1.0 + Math.sin(phase * 0.25));
        if (phase < REST) {
            return rest;
        }
        if (phase < REST + IN) {
            return Math.max(rest, soft((phase - REST) / IN));
        }
        if (phase < REST + IN + HELD) {
            return 1.0;
        }
        return Math.max(rest, 1.0 - soft((phase - REST - IN - HELD) / OUT));
    }

    /** How far this wall comes at a place along the room and at a height, of its whole way: niches and doors it leaves alone. */
    public double swell(boolean east, double z, double y) {
        String n = this.dataTracker.get(NICHES);
        double free = Math.min(z - 1.2, this.length() - 1.2 - z) / 2.2;
        for (int i = 0; i < n.length(); i++) {
            if (n.charAt(i) == (east ? '2' : '1')) {
                free = Math.min(free, (Math.abs(z - i - 0.5) - 0.62) / 1.5);
            }
        }
        double along = soft(free);
        return along * (0.90 + 0.10 * Math.sin(Math.PI * MathHelper.clamp(y / 4.0, 0.0, 1.0)) + 0.03 * Math.sin(z * 1.7 + (east ? 1.0 : 0.0)));
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return true;
    }

    @Override
    public Box getVisibilityBoundingBox() {
        return this.getBoundingBox().expand(20.0);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound n) {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound n) {
    }
}
