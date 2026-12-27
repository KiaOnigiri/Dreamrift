package com.windykindy49.dreamrift.quiet.entity;

import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.guard.Mind;
import com.windykindy49.dreamrift.quiet.Duty;
import com.windykindy49.dreamrift.quiet.QuietThings;
import com.windykindy49.dreamrift.quiet.Stride;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;

/**
 * Somebody walks about the house. There is nobody to be seen: only a board gives, and the next one, and every board has a voice of its own. On anything soft it cannot set a foot. A blow shows it for
 * a moment, and so does whoever points it out to the others.
 */
public class CreakEntity extends NightEntity {
    /** How loud each of its steps is, beside one of a man in boots. */
    public static double TREADS = 3.2;
    private static final TrackedData<Integer> STEPS = DataTracker.registerData(CreakEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Boolean> SEEN = DataTracker.registerData(CreakEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private Vec3d last = Vec3d.ZERO, to;
    private int since, seen, shifts;

    /** A board that has given under it. */
    public static final class Board {
        public final BlockPos at;
        public final float yaw;
        public int age;

        Board(BlockPos at, float yaw) {
            this.at = at;
            this.yaw = yaw;
        }
    }

    /** On the side of whoever looks: the boards that are coming back to rest, and how far it is to be seen. */
    public final List<Board> boards = new ArrayList<>();
    public float shown, shownBefore;
    private int trod;

    public CreakEntity(EntityType<? extends CreakEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return made(12.0, 0.15);
    }

    @Override
    protected Stride goes() {
        return Stride.onBoards(this);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(STEPS, 0);
        this.dataTracker.startTracking(SEEN, false);
    }

    public boolean seen() {
        return this.dataTracker.get(SEEN) || this.isGlowing();
    }

    private static boolean soft(BlockState s) {
        return s.isIn(BlockTags.DAMPENS_VIBRATIONS);
    }

    /** What it stands on, and whether that gives. */
    private BlockPos under() {
        BlockPos in = BlockPos.ofFloored(this.getX(), this.getY() + 0.05, this.getZ());
        return this.getWorld().getBlockState(in).isAir() ? in.down() : in;
    }

    @Override
    protected void comes(Duty duty) {
        if (this.seen > 0 && --this.seen == 0) {
            this.dataTracker.set(SEEN, false);
        }
        if (Foes.marked(this)) {
            this.shows(20);
        }
        boolean there;
        if (this.stride.arrived(duty)) {
            there = true;
            this.walksAbout(duty);
        } else {
            there = false;
            this.stride.tick(duty, 1.0);
        }
        this.there(there);
        this.since++;
        Vec3d at = this.getPos();
        double far = Math.hypot(at.x - this.last.x, at.z - this.last.z);
        if (this.isOnGround() && far > 0.82) {
            this.last = at;
            this.treads(duty, 1.0F);
        } else if (this.since > 44 && this.isOnGround()) {
            // where it can get no farther it shifts from one foot to the other
            this.treads(duty, 0.45F);
        }
    }

    /** By the bed: from the head to the foot of it, and back again, the whole night. */
    private void walksAbout(Duty duty) {
        if (this.to == null || this.squaredDistanceTo(this.to.x, this.getY(), this.to.z) < 0.35 || --this.shifts < 0) {
            this.to = duty.besideBed(this, s -> !soft(s));
            this.shifts = 70;
        }
        if (this.to != null) {
            this.getMoveControl().moveTo(this.to.x, this.to.y, this.to.z, 0.9);
        }
    }

    private void treads(Duty duty, float loud) {
        this.since = 0;
        BlockPos on = this.under();
        BlockState state = this.getWorld().getBlockState(on);
        if (soft(state) || state.isAir()) {
            return;
        }
        ServerWorld world = (ServerWorld)this.getWorld();
        this.dataTracker.set(STEPS, this.dataTracker.get(STEPS) + 1);
        // every board has its own voice, and keeps it
        long own = MathHelper.hashCode(on);
        float pitch = 0.78F + (own & 15L) / 15.0F * 0.5F;
        if (state.isIn(BlockTags.AXE_MINEABLE)) {
            world.playSound(null, this.getX(), this.getY(), this.getZ(), QuietThings.CREAKS, SoundCategory.HOSTILE, 0.55F + 0.4F * loud, pitch);
        } else {
            // (out of doors, or on stone, there is only a step, as of somebody heavy)
            world.playSound(null, this.getX(), this.getY(), this.getZ(), state.getSoundGroup().getStepSound(), SoundCategory.HOSTILE, 0.3F + 0.4F * loud, pitch * 0.72F);
        }
        world.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, state), this.getX(), this.getY() + 0.05, this.getZ(), 4, 0.2, 0.02, 0.2, 0.02);
        world.spawnParticles(ParticleTypes.ASH, this.getX(), this.getY() + 0.12, this.getZ(), 5, 0.3, 0.05, 0.3, 0.0);
        world.emitGameEvent(GameEvent.STEP, this.getPos(), GameEvent.Emitter.of(this, state));
    }

    /** It can be seen for so long. */
    public void shows(int ticks) {
        this.seen = Math.max(this.seen, ticks);
        this.dataTracker.set(SEEN, true);
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        boolean hurt = super.damage(source, amount);
        if (hurt && !this.getWorld().isClient()) {
            this.shows(36);
        }
        return hurt;
    }

    @Override
    public boolean isInvisible() {
        return !this.seen() && this.deathTime == 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            this.shownBefore = this.shown;
            this.shown += ((this.seen() || this.deathTime > 0 ? 1.0F : 0.0F) - this.shown) * 0.25F;
            this.boards.removeIf(b -> ++b.age > 15);
            int now = this.dataTracker.get(STEPS);
            if (now != this.trod) {
                this.trod = now;
                if (this.age > 3) {
                    this.boards.add(new Board(this.under(), this.getYaw()));
                }
            }
        }
    }

    /** Whoever has never slept in this house, and will not now. It is of the house: nothing leads it out. */
    @Override
    public float yields(Mind.Way way) {
        return way == Mind.Way.ASLEEP ? 0.4F : 1.0F;
    }

    @Override
    protected MoveEffect getMoveEffect() {
        return MoveEffect.NONE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return QuietThings.CRACKS;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return QuietThings.CRACKS;
    }
}
