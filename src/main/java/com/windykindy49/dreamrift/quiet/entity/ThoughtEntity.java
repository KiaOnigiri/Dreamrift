package com.windykindy49.dreamrift.quiet.entity;

import com.windykindy49.dreamrift.guard.Mind;
import com.windykindy49.dreamrift.quiet.Duty;
import com.windykindy49.dreamrift.quiet.QuietThings;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * A thought, at three in the morning: a tangle of scrawl that rolls along, and grows as it rolls. Struck, it goes to pieces, and every piece is a thought. But it has an end somewhere: whoever
 * takes hold of that and pulls has it undone, and nothing is left of it.
 */
public class ThoughtEntity extends NightEntity {
    /** How large one is when it sets out, how large it may grow, and by how much with every block it rolls; and at what size nothing is left to go to pieces. */
    public static double BEGINS = 0.55, MOST = 1.7, GROWS = 0.04, CRUMB = 0.62;
    /** How much of the depth of a sleep it takes in a second, for each block of its size; and how much of its size is pulled out of it in a second. */
    public static double TURNS_OVER = 1.5, UNRAVELS = 0.42;
    private static final TrackedData<Float> SIZE = DataTracker.registerData(ThoughtEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Integer> BY = DataTracker.registerData(ThoughtEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private int pulled;
    private float around;
    private boolean undone;
    private Vec3d was;
    /** On the side of whoever looks: how far it has rolled, and which way. */
    public float rolled, rolledBefore, way, big = 0.55F, bigBefore = 0.55F;

    public ThoughtEntity(EntityType<? extends ThoughtEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return made(6.0, 0.17);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(SIZE, (float)BEGINS);
        this.dataTracker.startTracking(BY, 0);
    }

    public float size() {
        return this.dataTracker.get(SIZE);
    }

    /** (It is given a size of its own when it sets out; here only so that one can look at a large one.) */
    public void size(double now) {
        this.dataTracker.set(SIZE, (float)MathHelper.clamp(now, 0.2, MOST));
    }

    /** Who has hold of its end; null if nobody has. */
    public net.minecraft.entity.Entity puller() {
        int id = this.dataTracker.get(BY);
        return id == 0 ? null : this.getWorld().getEntityById(id - 1);
    }

    @Override
    public EntityDimensions getDimensions(EntityPose pose) {
        float s = this.size() * 0.92F;
        return EntityDimensions.changing(s, s);
    }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (SIZE.equals(data)) {
            this.calculateDimensions();
        }
    }

    @Override
    protected void comes(Duty duty) {
        if (this.unravels(duty)) {
            return;
        }
        boolean there = this.stride.tick(duty, 0.85 + 0.3 * this.size());
        this.there(there);
        // (as long as it goes it grows, and where it goes round and round it grows still)
        this.size(this.size() + (there ? 0.0012 : this.was == null ? 0.0 : Math.min(0.5, this.getPos().distanceTo(this.was)) * GROWS));
        this.was = this.getPos();
        if (there) {
            // round and round the bed, for there is no sleeping through that
            this.around += 0.035F;
            Vec3d head = duty.head(), to = new Vec3d(head.x + MathHelper.cos(this.around) * 1.7, this.getY(), head.z + MathHelper.sin(this.around) * 1.7);
            this.faces(to, 20.0F);
            duty.beset((float)(TURNS_OVER * this.size()) / 20.0F);
        }
        int every = (int)MathHelper.lerp(MathHelper.clamp((this.size() - 0.5F) / 1.2F, 0.0F, 1.0F), 64.0F, 26.0F);
        if ((this.age + this.getId() * 11) % every == 0) {
            // the larger it is the louder it talks, and the faster
            this.playSound(QuietThings.THINKS, 0.35F + 0.5F * this.size(), 1.45F - 0.42F * this.size() + this.random.nextFloat() * 0.08F);
        }
    }

    @Override
    protected void kept(Duty duty) {
        this.unravels(duty);
    }

    private boolean unravels(Duty duty) {
        if (this.pulled <= 0) {
            this.dataTracker.set(BY, 0);
            return false;
        }
        this.pulled--;
        this.there(false);
        this.stride.stays();
        this.size(this.size() - UNRAVELS / 20.0);
        if (this.age % 7 == 0) {
            this.playSound(QuietThings.UNRAVELS, 0.6F, 0.85F + 0.5F * (1.7F - this.size()) + this.random.nextFloat() * 0.06F);
        }
        if (this.size() <= 0.3F) {
            this.undone = true;
            com.windykindy49.dreamrift.quiet.QuietLearn.by(this.getWorld().getEntityById(this.dataTracker.get(BY) - 1), "unravel");
            ServerWorld world = (ServerWorld)this.getWorld();
            world.playSound(null, this.getX(), this.getY(), this.getZ(), QuietThings.UNDONE, SoundCategory.HOSTILE, 0.8F, 1.0F);
            world.spawnParticles(QuietThings.MIST, this.getX(), this.getBodyY(0.5), this.getZ(), 6, 0.15, 0.15, 0.15, 0.01);
            duty.fell(this);
            this.discard();
        }
        return true;
    }

    /** Somebody has hold of its end. */
    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND || !this.isAlive()) {
            return ActionResult.PASS;
        }
        if (player instanceof ServerPlayerEntity p) {
            this.pulled = 7;
            this.dataTracker.set(BY, p.getId() + 1);
            Duty duty = Duty.of(this);
            if (duty != null) {
                duty.hands(p);
            }
        }
        return ActionResult.CONSUME;
    }

    /** What is pulled out whole leaves the more. */
    @Override
    public int light() {
        return this.undone ? 4 : 1;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (nothing(source, amount) || !this.isAlive()) {
            return false;
        }
        if (this.getWorld() instanceof ServerWorld world && this.size() > CRUMB && amount > 0.5F && this.timeUntilRegen <= 10) {
            // it goes to pieces, and every piece rolls on
            Duty duty = Duty.of(this);
            int many = this.size() > 1.15F ? 3 : 2;
            Vec3d from = source.getPosition() == null ? this.getPos().add(this.random.nextDouble() - 0.5, 0.0, this.random.nextDouble() - 0.5) : source.getPosition(), off = this.getPos().subtract(from).multiply(1.0, 0.0, 1.0).normalize();
            for (int n = 0; n < many; n++) {
                ThoughtEntity piece = QuietThings.THOUGHT.create(world);
                if (piece == null || duty != null && !duty.joins(piece)) {
                    continue;
                }
                double a = (n - (many - 1) / 2.0) * 0.9;
                Vec3d to = off.rotateY((float)a);
                piece.refreshPositionAndAngles(this.getX() + to.x * 0.3, this.getY() + 0.1, this.getZ() + to.z * 0.3, this.getYaw(), 0.0F);
                piece.size(Math.max(0.4, this.size() * (many == 3 ? 0.5 : 0.62)));
                piece.setVelocity(to.x * 0.42, 0.26, to.z * 0.42);
                piece.timeUntilRegen = 16;
                piece.setPersistent();
                world.spawnEntity(piece);
            }
            world.playSound(null, this.getX(), this.getY(), this.getZ(), QuietThings.BREAKS_UP, SoundCategory.HOSTILE, 0.9F, 0.95F + this.random.nextFloat() * 0.1F);
            world.spawnParticles(QuietThings.MIST, this.getX(), this.getBodyY(0.5), this.getZ(), 10, 0.25, 0.25, 0.25, 0.03);
            if (duty != null) {
                duty.gone(this);
            }
            this.discard();
            return true;
        }
        return super.damage(source, amount);
    }

    /** Whoever stands guard knows better than to strike one that would only go to pieces; what is no more than a crumb they see to. */
    @Override
    public boolean feels(Blow with) {
        return this.size() <= CRUMB;
    }

    /** A thought is easily led away, and forgets at once what it was about; but nothing puts it to sleep. */
    @Override
    public float yields(Mind.Way way) {
        return switch (way) {
            case ASLEEP -> 0.0F;
            case LOST -> 2.0F;
            default -> 1.0F;
        };
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            this.rolledBefore = this.rolled;
            this.bigBefore = this.big;
            this.big += (this.size() - this.big) * 0.25F;
            double x = this.getX() - this.prevX, z = this.getZ() - this.prevZ, far = Math.sqrt(x * x + z * z);
            if (far > 0.004) {
                float to = (float)MathHelper.atan2(z, x);
                this.way += MathHelper.clamp((float)MathHelper.wrapDegrees((to - this.way) * 57.2957795) * 0.0174533F, -0.3F, 0.3F);
            }
            this.rolled += (this.puller() != null ? -0.12F : (float)far / Math.max(0.2F, this.big * 0.5F) + (this.there() ? 0.16F : 0.01F));
        }
    }

    @Override
    protected void updatePostDeath() {
        if (++this.deathTime >= 2 && !this.getWorld().isClient()) {
            this.remove(RemovalReason.KILLED);
        }
    }

    @Override
    protected MoveEffect getMoveEffect() {
        return MoveEffect.NONE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return QuietThings.BREAKS_UP;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return QuietThings.BREAKS_UP;
    }

    @Override
    protected boolean canStartRiding(net.minecraft.entity.Entity entity) {
        return false;
    }

    static boolean threads(ItemStack stack) {
        return stack.isOf(net.minecraft.item.Items.STRING);
    }
}
