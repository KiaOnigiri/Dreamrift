package com.windykindy49.dreamrift.quiet.entity;

import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.quiet.Duty;
import com.windykindy49.dreamrift.quiet.QuietThings;
import com.windykindy49.dreamrift.quiet.Stride;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.passive.CatEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Four in the morning, and the cat remembers that it has to be on the other side of the house, and back. It is no foe of anybody's: it only gallops, over the bed as well, and whatever stands guard on its way
 * goes over. Whoever gets hold of it and strokes it has it lie down by the bed, and from then on it sees to whatever flies.
 */
public class RushCatEntity extends CatEntity {
    /** How often it has to be stroked till it comes to its senses; how much of the depth of a sleep its purring gives in a second; and for how long whatever it has knocked over lies there, in ticks. */
    public static int STROKES = 3, DOWN = 100;
    public static double PURRS = 1.1;
    private int strokes, stroked, runs, leaps = 120, paw;
    private boolean ours, back;
    /** By the bed it is whatever is shut: a cat gets in anywhere. */
    private final Stride stride = Stride.onFoot(this);

    public RushCatEntity(EntityType<? extends RushCatEntity> type, World world) {
        super(type, world);
        this.setStepHeight(1.0F);
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return CatEntity.createCatAttributes().add(EntityAttributes.GENERIC_FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(1, new SwimGoal(this));
    }

    /** Whether it has been won over. */
    public boolean ours() {
        return this.ours;
    }

    @Override
    public void mobTick() {
        super.mobTick();
        Duty duty = Duty.of(this);
        if (duty == null || !(this.getWorld() instanceof ServerWorld world)) {
            return;
        }
        this.stroked = Math.max(0, this.stroked - 1);
        if (this.ours) {
            this.keeps(duty, world);
            return;
        }
        if (this.stroked > 0 && this.stride.how() != Stride.SEEPS) {
            // (for a moment it lets itself be stroked)
            this.getNavigation().stop();
            return;
        }
        // to the other side of the house, and back: and the way back goes by the bed
        if (this.back) {
            if (this.stride.tick(duty, 1.9) || this.squaredDistanceTo(duty.head()) < 6.0 && this.stride.how() != Stride.SEEPS || --this.runs <= -400) {
                this.back = false;
                this.runs = 0;
                this.stride.leaves();
            }
        } else if (--this.runs <= 0 || this.getNavigation().isIdle()) {
            Vec3d to = duty.somewhere(13.0);
            this.back = to == null || this.random.nextInt(3) == 0;
            if (!this.back) {
                this.getNavigation().startMovingTo(to.x, to.y, to.z, 1.9);
            }
            this.runs = 26 + this.random.nextInt(40);
        }
        if (this.isOnGround() && this.getVelocity().horizontalLengthSquared() > 0.01) {
            if (this.age % 7 == 0) {
                world.playSound(null, this.getX(), this.getY(), this.getZ(), QuietThings.GALLOPS, SoundCategory.NEUTRAL, 0.8F, 0.9F + this.random.nextFloat() * 0.2F);
                duty.heard(this.squaredDistanceTo(duty.head()) < 81.0 ? 0.55F : 0.0F, this.getPos(), this);
            }
            if (this.random.nextInt(24) == 0) {
                this.jump();
            }
        }
        if (--this.leaps <= 0 && this.squaredDistanceTo(duty.head()) < 20.0) {
            // over the bed, and with all four feet
            Vec3d to = duty.chest().subtract(this.getPos());
            this.setVelocity(to.x * 0.16, 0.42, to.z * 0.16);
            this.leaps = 170 + this.random.nextInt(120);
            duty.heard(4.0F, duty.head(), this);
            duty.stirs();
            if (this.random.nextInt(2) == 0) {
                duty.bares();
            }
            this.playSound(SoundEvents.ENTITY_CAT_STRAY_AMBIENT, 0.8F, 1.3F);
        }
        this.knocks(world);
    }

    /** Whatever stands guard where it runs goes over, and lies there a while. */
    private void knocks(ServerWorld world) {
        if (this.getVelocity().horizontalLengthSquared() < 0.02) {
            return;
        }
        BlockPos at = this.getBlockPos();
        for (BlockPos p : BlockPos.iterate(at.add(-1, 0, -1), at.add(1, 1, 1))) {
            if (world.getBlockState(p).isIn(com.windykindy49.dreamrift.guard.Muster.GUARDS) && !Foes.down(world, p)) {
                Foes.knock(world, p, DOWN);
                world.playSound(null, p, QuietThings.CLATTER, SoundCategory.NEUTRAL, 0.8F, 0.8F);
                return;
            }
        }
    }

    /** Won over: it lies by the bed and purrs, and whatever flies there and rings has rung for the last time. */
    private void keeps(Duty duty, ServerWorld world) {
        Vec3d head = duty.head();
        if (this.squaredDistanceTo(head) > 5.0 || this.stride.how() == Stride.SEEPS) {
            // (by the feet is by the bed too)
            if (!this.stride.arrived(duty) && !this.stride.tick(duty, 1.1)) {
                this.setInSittingPose(false);
                return;
            }
        }
        this.stride.leaves();
        this.getNavigation().stop();
        this.setInSittingPose(true);
        duty.soothes((float)(PURRS / 20.0));
        if (this.age % 50 == 0) {
            this.playSound(SoundEvents.ENTITY_CAT_PURR, 0.7F, 1.0F);
        }
        if (--this.paw <= 0) {
            for (MosquitoEntity m : world.getEntitiesByClass(MosquitoEntity.class, this.getBoundingBox().expand(3.2, 2.6, 3.2), m -> m.isAlive())) {
                this.getLookControl().lookAt(m);
                this.setYaw((float)(net.minecraft.util.math.MathHelper.atan2(m.getZ() - this.getZ(), m.getX() - this.getX()) * 57.2957795) - 90.0F);
                this.setVelocity(m.getPos().subtract(this.getPos()).multiply(0.12).add(0.0, 0.24, 0.0));
                m.damage(world.getDamageSources().mobAttack(this), 6.0F);
                this.paw = 40;
                break;
            }
        }
    }

    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND || this.ours) {
            return ActionResult.PASS;
        }
        if (!this.getWorld().isClient() && this.stroked <= 0) {
            boolean fish = player.getStackInHand(hand).isIn(ItemTags.FISHES);
            if (fish && !player.getAbilities().creativeMode) {
                player.getStackInHand(hand).decrement(1);
            }
            this.strokes += fish ? STROKES : 1;
            this.stroked = 14;
            this.getWorld().sendEntityStatus(this, (byte)18);
            this.playSound(this.strokes >= STROKES ? SoundEvents.ENTITY_CAT_PURR : SoundEvents.ENTITY_CAT_PURREOW, 0.8F, 1.0F);
            if (this.strokes >= STROKES) {
                this.ours = true;
                com.windykindy49.dreamrift.quiet.QuietLearn.by(player, "cat");
                this.getWorld().sendEntityStatus(this, (byte)7);
            }
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        // (one does not strike the cat: it is only off all the faster)
        if (source.isOf(DamageTypes.GENERIC_KILL)) {
            return super.damage(source, amount);
        }
        if (!this.getWorld().isClient() && source.getAttacker() != null && !this.ours) {
            this.strokes = Math.max(0, this.strokes - 1);
            this.runs = 0;
            this.playSound(SoundEvents.ENTITY_CAT_HISS, 0.8F, 1.0F);
        }
        return false;
    }

    @Override
    public boolean shouldDropXp() {
        return false;
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }

    @Override
    public boolean canImmediatelyDespawn(double distanceSquared) {
        return false;
    }
}
