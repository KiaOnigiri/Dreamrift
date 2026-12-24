package com.windykindy49.dreamrift.bed.entity;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.draw.Scribbles;
import com.windykindy49.dreamrift.bed.item.Toys;
import com.windykindy49.dreamrift.bed.night.BedLearn;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Room;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LightType;
import net.minecraft.world.World;

/**
 * The shadow of the tree before the window. By day it is a pattern on the wall over the bed. In the dark it has fingers, and goes along the
 * walls; it cannot leave them, and cannot touch anybody. But it can touch a shadow: whoever stands so that a light throws theirs upon a
 * wall is taken hold of by it, and held till the light is put out. No blow hurts it. Light does: a torch turned on it, a sun drawn beside it.
 */
public class BranchEntity extends Foe {
    private static final TrackedData<Byte> WALL = DataTracker.registerData(BranchEntity.class, TrackedDataHandlerRegistry.BYTE);
    private static final TrackedData<Integer> HELD = DataTracker.registerData(BranchEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> BURNT = DataTracker.registerData(BranchEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final double ROUND = 2.0 * (Room.W + Room.L);
    /** How near a wall one has to stand to throw a shadow on it that can be taken hold of, in blocks. */
    public static double THROWS = 9.0;
    /** How long, in ticks, it has to be shone on before it is gone for the night. */
    public static int BURNS = 110;
    /** How hard its grip hurts, in half hearts, once a second. */
    public static float GRIP = 2.0F;
    private double along = 900.0 - 200.0, high = 60.0;
    private int burnt;

    public BranchEntity(EntityType<? extends BranchEntity> type, World world) {
        super(type, world);
        this.noClip = true;
        this.setNoGravity(true);
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 40.0).add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(WALL, (byte)Direction.EAST.getHorizontal());
        this.dataTracker.startTracking(HELD, 0);
        this.dataTracker.startTracking(BURNT, 0);
    }

    /** The side it looks to: into the room. */
    public Direction wall() {
        return Direction.fromHorizontal(this.dataTracker.get(WALL));
    }

    /** Whom it holds, by the number of the entity; 0 for nobody. */
    public int held() {
        return this.dataTracker.get(HELD);
    }

    /** How far it is burnt away, 0 to 1. */
    public float burnt() {
        return this.dataTracker.get(BURNT) / (float)BURNS;
    }

    // the walls are one line round the room: the north wall from the west, the east wall, the south wall, the west wall
    private static double[] on(double u) {
        double s = (u % ROUND + ROUND) % ROUND;
        if (s < Room.W) {
            return new double[]{s, 0.06, Direction.SOUTH.getHorizontal()};
        }
        s -= Room.W;
        if (s < Room.L) {
            return new double[]{Room.W - 0.06, s, Direction.WEST.getHorizontal()};
        }
        s -= Room.L;
        if (s < Room.W) {
            return new double[]{Room.W - s, Room.L - 0.06, Direction.NORTH.getHorizontal()};
        }
        s -= Room.W;
        return new double[]{0.06, Room.L - s, Direction.EAST.getHorizontal()};
    }

    /** The place on that line of a point of a wall. {@code looks}: the side the wall looks to. */
    private static double line(Direction looks, double x, double z) {
        return switch (looks) {
            case SOUTH -> x;
            case WEST -> Room.W + z;
            case NORTH -> Room.W + Room.L + (Room.W - x);
            default -> 2.0 * Room.W + Room.L + (Room.L - z);
        };
    }

    public void hang(Direction looks, double x, double y, double z) {
        this.along = line(looks, x, z);
        this.high = y;
        this.settle();
    }

    private void settle() {
        double[] p = on(this.along);
        this.setPosition(Rooms.at(Rooms.plotAt(this.getX()), p[0], this.high, p[1]));
        this.dataTracker.set(WALL, (byte)(int)p[2]);
        this.setYaw(Direction.fromHorizontal((int)p[2]).asRotation());
    }

    /** Where this one's shadow falls on a wall near by, and on which: x, y, z and the side the wall looks to; or null. */
    private double[] shadow(PlayerEntity who) {
        Vec3d p = Rooms.local(who.getEyePos());
        double[] far = {p.z, Room.W - p.x, Room.L - p.z, p.x};
        Direction[] looks = {Direction.SOUTH, Direction.WEST, Direction.NORTH, Direction.EAST};
        World world = this.getWorld();
        for (int i = 0; i < 4; i++) {
            if (far[i] > THROWS) {
                continue;
            }
            Direction in = looks[i];
            BlockPos at = BlockPos.ofFloored(who.getEyePos());
            int behind = 0, before = 0;
            for (int k = 1; k <= 3; k++) {
                behind = Math.max(behind, world.getLightLevel(LightType.BLOCK, at.offset(in, k)));
                before = Math.max(before, world.getLightLevel(LightType.BLOCK, at.offset(in.getOpposite(), k)));
            }
            boolean thrown = behind >= 6 && behind > before + 1;
            if (!thrown) {
                // or the torch of a friend who lights one from the back
                for (PlayerEntity other : world.getPlayers()) {
                    if (other != who && Toys.Torch.shines(other) && Toys.Torch.falls(other, who.getEyePos()) && (who.getX() - other.getX()) * -in.getOffsetX() + (who.getZ() - other.getZ()) * -in.getOffsetZ() > 1.0) {
                        thrown = true;
                    }
                }
            }
            if (thrown) {
                return new double[]{in.getAxis() == Direction.Axis.X ? 0.0 : p.x, MathHelper.clamp(p.y + far[i] * 0.12, 1.5, 90.0), in.getAxis() == Direction.Axis.Z ? 0.0 : p.z, i};
            }
        }
        return null;
    }

    @Override
    protected void mobTick() {
        NightRun run = this.run();
        if (run == null) {
            this.discard();
            return;
        }
        this.setVelocity(Vec3d.ZERO);
        if (this.shone() || this.age % 4 == 0 && Scribbles.sunNear(this.getWorld(), this.getPos(), 4.5)) {
            this.burn(this.shone() ? 1 : 4);
            if (this.isRemoved()) {
                return;
            }
        }
        if (this.thing()) {
            this.dataTracker.set(HELD, 0);
            return;
        }
        PlayerEntity best = null;
        double[] where = null;
        double near = Double.MAX_VALUE;
        for (PlayerEntity p : this.getWorld().getPlayers()) {
            if (!p.isAlive() || p.isCreative() || p.isSpectator() || Rooms.plotAt(p.getX()) != run.plot || this.hidden(p)) {
                continue;
            }
            double[] s = this.shadow(p);
            if (s != null) {
                Direction looks = new Direction[]{Direction.SOUTH, Direction.WEST, Direction.NORTH, Direction.EAST}[(int)s[3]];
                double u = line(looks, s[0], s[2]), q = Math.abs(Math.IEEEremainder(u - this.along, ROUND)) + Math.abs(s[1] - this.high) + (p.getId() == this.held() ? -20.0 : 0.0);
                if (q < near) {
                    near = q;
                    best = p;
                    where = new double[]{u, s[1]};
                }
            }
        }
        if (best != null && near < 90.0) {
            double off = Math.IEEEremainder(where[0] - this.along, ROUND), up = where[1] - this.high;
            this.move(off, up, 0.42);
            if (Math.abs(off) < 2.2 && Math.abs(up) < 2.2) {
                this.grip(best);
            } else {
                this.dataTracker.set(HELD, 0);
            }
            return;
        }
        this.dataTracker.set(HELD, 0);
        // nobody throws a shadow: it goes to the wall over the pillow, and bends down
        double off = Math.IEEEremainder(line(Direction.EAST, 0.0, Room.HEAD[2]) - this.along, ROUND), up = Room.HEAD[1] + 14.0 - this.high;
        this.move(off, up, 0.13);
        if (this.age % 70 == 0) {
            this.playSound(BedSounds.BRANCH_SCRATCH, 1.6F, 0.8F + this.random.nextFloat() * 0.3F);
        }
    }

    private void move(double off, double up, double pace) {
        double far = Math.hypot(off, up);
        if (far > 0.05) {
            double k = Math.min(1.0, pace / far);
            this.along += off * k;
            this.high += up * k;
            this.settle();
        }
    }

    private void grip(PlayerEntity who) {
        if (this.held() != who.getId()) {
            this.dataTracker.set(HELD, who.getId());
            this.playSound(BedSounds.BRANCH_GRAB, 1.2F, 1.0F);
            if (who instanceof ServerPlayerEntity sp) {
                BedLearn.met(sp, this);
            }
        }
        who.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 6, 5, false, false, true));
        who.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 6, 250, false, false, false));
        if (this.age % 20 == 0) {
            who.damage(this.getDamageSources().mobAttack(this), GRIP);
        }
    }

    private void burn(int by) {
        this.burnt += by;
        if (this.burnt % 3 == 0 || by > 1) {
            this.dataTracker.set(BURNT, Math.min(BURNS, this.burnt));
        }
        if (this.age % 14 == 0) {
            this.playSound(BedSounds.BRANCH_BURNS, 0.7F, 1.0F);
        }
        if (this.burnt >= BURNS) {
            for (PlayerEntity p : this.getWorld().getPlayers()) {
                if (p instanceof ServerPlayerEntity sp && p.squaredDistanceTo(this) < 900.0) {
                    BedLearn.beaten(sp, this);
                }
            }
            this.playSound(BedSounds.BRANCH_BURNS, 1.4F, 0.6F);
            if (run() != null) {
                run().foes.down(this);
            }
            this.discard();
        }
    }

    /** It hangs on its wall and has no side to turn. */
    @Override
    protected void turnsUnseen(NightRun run) {
    }

    /** It shrinks from light but does not become a thing: there is no thing for it to become. */
    @Override
    public void tick() {
        super.tick();
        this.noClip = true;
    }

    @Override
    protected void go(Vec3d to, boolean hunts) {
    }

    @Override
    protected void bite(LivingEntity target) {
    }

    @Override
    public float dread() {
        return 1.2F;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        // (what was put there by hand may be taken away by hand)
        return source.isSourceCreativePlayer() && super.damage(source, amount) || source.isOf(net.minecraft.entity.damage.DamageTypes.GENERIC_KILL) && super.damage(source, amount);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canHit() {
        return false;
    }

    @Override
    public boolean isCollidable() {
        return false;
    }

    @Override
    public SoundCategory getSoundCategory() {
        return SoundCategory.HOSTILE;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    public net.minecraft.util.math.Box getVisibilityBoundingBox() {
        return this.getBoundingBox().expand(8.0);
    }
}
