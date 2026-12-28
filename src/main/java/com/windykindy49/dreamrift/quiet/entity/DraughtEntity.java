package com.windykindy49.dreamrift.quiet.entity;

import com.windykindy49.dreamrift.guard.Mind;
import com.windykindy49.dreamrift.quiet.Duty;
import com.windykindy49.dreamrift.quiet.QuietThings;
import com.windykindy49.dreamrift.quiet.Stride;
import com.windykindy49.dreamrift.quiet.block.SpentLightBlock;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * A draught. It comes in where something is open, blows out every light on its way, pulls the blanket off the bed, and slams the door behind it. Where everything is shut it can only whistle at the chink, and in
 * the end goes elsewhere. A sword goes through it; but a pillow is made to stir the air.
 */
public class DraughtEntity extends NightEntity {
    /** How far off it blows out a light; how long it takes over a blanket, in ticks; how much of the depth of a sleep the cold of it takes in a second; and for how long it whistles before a door that is shut. */
    public static double BLOWS = 4.4, CHILLS = 0.6;
    public static int PULLS = 55, WHISTLES = 420;
    private static final TrackedData<Byte> PUFFS = DataTracker.registerData(DraughtEntity.class, TrackedDataHandlerRegistry.BYTE);
    private int puffed, waits, pulls;
    private BlockPos door;
    /** On the side of whoever looks: how round its cheeks are, and how it leans into its way. */
    public float cheeks, cheeksBefore, turns, turnsBefore;

    public DraughtEntity(EntityType<? extends DraughtEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return made(9.0, 0.2).add(EntityAttributes.GENERIC_FLYING_SPEED, 0.2);
    }

    @Override
    protected Stride goes() {
        return Stride.inAir(this);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(PUFFS, (byte)0);
    }

    /** Whether it blows at something just now. */
    public boolean blows() {
        return this.dataTracker.get(PUFFS) > 0;
    }

    @Override
    protected void comes(Duty duty) {
        if (this.puffed > 0 && --this.puffed == 0) {
            this.dataTracker.set(PUFFS, (byte)0);
        }
        Vec3d way = this.stride.drifts(duty);
        boolean there = way == null && this.stride.arrived(duty);
        this.there(there);
        double pace = this.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        if (there) {
            this.pulls(duty);
        } else if (way == null) {
            // everything is shut: it whistles at the chink
            this.setVelocity(this.getVelocity().multiply(0.7).add((this.random.nextDouble() - 0.5) * 0.03, MathHelper.sin(this.age * 0.2F) * 0.006, (this.random.nextDouble() - 0.5) * 0.03));
            if (this.waits++ % 46 == 0) {
                this.playSound(QuietThings.WHISTLES, 0.8F, 0.9F + this.random.nextFloat() * 0.25F);
                duty.heard(0.9F, this.getPos(), this);
                duty.rattles(this.getBlockPos());
            }
            if (this.waits > WHISTLES) {
                duty.gone(this);
                com.windykindy49.dreamrift.quiet.QuietLearn.all(duty, "shut");
                QuietThings.wisps((ServerWorld)this.getWorld(), this);
                this.discard();
                return;
            }
        } else {
            this.waits = Math.max(0, this.waits - 2);
            Vec3d to = way.subtract(this.getPos());
            this.setVelocity(this.getVelocity().multiply(0.82).add(to.normalize().multiply(pace * 0.19)).add(0.0, MathHelper.sin(this.age * 0.17F) * 0.004, 0.0));
            this.faces(way, 14.0F);
            this.slams((ServerWorld)this.getWorld(), duty);
        }
        if (this.age % 16 == this.getId() % 16) {
            this.puffs((ServerWorld)this.getWorld());
        }
        if (this.age % 58 == 11) {
            this.playSound(QuietThings.SOUGHS, 0.7F, 0.9F + this.random.nextFloat() * 0.2F);
        }
    }

    /** Whatever burns near it is blown out, one light after another. */
    private void puffs(ServerWorld world) {
        BlockPos at = this.getBlockPos(), best = null;
        double least = BLOWS * BLOWS;
        int r = MathHelper.ceil(BLOWS);
        for (BlockPos p : BlockPos.iterate(at.add(-r, -2, -r), at.add(r, 3, r))) {
            double d = p.getSquaredDistance(this.getX(), this.getY() + 0.5, this.getZ());
            if (d < least && SpentLightBlock.burns(world.getBlockState(p)) && this.gets(world, p)) {
                least = d;
                best = p.toImmutable();
            }
        }
        if (best != null && SpentLightBlock.out(world, best)) {
            this.dataTracker.set(PUFFS, (byte)1);
            this.puffed = 14;
            this.faces(Vec3d.ofCenter(best), 90.0F);
            this.playSound(QuietThings.BLOWS_OUT, 0.9F, 0.95F + this.random.nextFloat() * 0.1F);
            Vec3d to = Vec3d.ofCenter(best).subtract(this.getPos()).normalize();
            world.spawnParticles(QuietThings.STREAK, this.getX() + to.x * 0.4, this.getY() + 0.6, this.getZ() + to.z * 0.4, 0, to.x, to.y, to.z, 0.35);
        }
    }

    /** Whether there is nothing between it and that spot: it does not blow through a wall. */
    private boolean gets(ServerWorld world, BlockPos p) {
        net.minecraft.util.hit.BlockHitResult hit = world.raycast(new net.minecraft.world.RaycastContext(this.getPos().add(0.0, 0.5, 0.0), Vec3d.ofCenter(p), net.minecraft.world.RaycastContext.ShapeType.COLLIDER,
            net.minecraft.world.RaycastContext.FluidHandling.NONE, this));
        return hit.getType() == net.minecraft.util.hit.HitResult.Type.MISS || hit.getBlockPos().equals(p);
    }

    /** By the bed: it has hold of the blanket, and pulls. */
    private void pulls(Duty duty) {
        this.waits = 0;
        Vec3d head = duty.head();
        float t = this.age * 0.05F;
        Vec3d to = new Vec3d(head.x + MathHelper.cos(t) * 1.3, head.y + 0.7 + MathHelper.sin(t * 1.7F) * 0.2, head.z + MathHelper.sin(t) * 1.3).subtract(this.getPos());
        this.setVelocity(this.getVelocity().multiply(0.8).add(to.multiply(0.02)));
        this.faces(head, 20.0F);
        duty.beset((float)CHILLS / 20.0F);
        if (++this.pulls % PULLS == 0) {
            this.dataTracker.set(PUFFS, (byte)1);
            this.puffed = 14;
            duty.bares();
            this.playSound(QuietThings.SOUGHS, 1.0F, 1.15F);
        }
    }

    /** The door it has come in by falls shut behind it, and that is heard. */
    private void slams(ServerWorld world, Duty duty) {
        BlockPos at = this.getBlockPos();
        for (BlockPos p : new BlockPos[]{at, at.down()}) {
            BlockState s = world.getBlockState(p);
            if (s.getBlock() instanceof net.minecraft.block.DoorBlock && s.get(net.minecraft.block.DoorBlock.OPEN)) {
                this.door = p.toImmutable();
                return;
            }
        }
        if (this.door != null && this.squaredDistanceTo(Vec3d.ofCenter(this.door)) > 2.6) {
            BlockState s = world.getBlockState(this.door);
            if (s.getBlock() instanceof net.minecraft.block.DoorBlock d && s.get(net.minecraft.block.DoorBlock.OPEN)) {
                d.setOpen(this, world, s, this.door, false);
                world.playSound(null, this.door, QuietThings.SLAMS, SoundCategory.BLOCKS, 1.0F, 1.0F);
            }
            this.door = null;
        }
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (nothing(source, amount)) {
            return false;
        }
        boolean pillow = source.getAttacker() instanceof PlayerEntity p && source.getSource() == p && p.getMainHandStack().isOf(QuietThings.PILLOW) || source.getSource() != null && source.getSource().getType().isIn(QuietThings.STIRS_AIR);
        if (!pillow && !source.isOf(DamageTypes.GENERIC_KILL) && !source.isIn(net.minecraft.registry.tag.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            // (there is nothing there to be cut)
            if (!this.getWorld().isClient() && source.getAttacker() != null) {
                this.playSound(QuietThings.THROUGH, 0.5F, 1.2F);
            }
            return false;
        }
        return super.damage(source, amount);
    }

    /** (There is nothing there to be cut, and light goes through it as well.) */
    @Override
    public boolean feels(Blow with) {
        return with == Blow.DOWN;
    }

    /** One cannot take hold of a draught; but it goes wherever something draws it. */
    @Override
    public float yields(Mind.Way way) {
        return switch (way) {
            case HELD, ASLEEP -> 0.0F;
            case TURNED, CALLED -> 1.6F;
            default -> 1.0F;
        };
    }

    @Override
    public void heads(Vec3d to, double pace) {
        Vec3d off = to.add(0.0, 0.9, 0.0).subtract(this.getPos());
        this.setVelocity(this.getVelocity().multiply(0.84).add(off.normalize().multiply(0.034 * pace)));
        this.faces(to, 14.0F);
    }

    @Override
    public void stays() {
        this.setVelocity(this.getVelocity().multiply(0.8));
    }

    @Override
    public int light() {
        return 2;
    }

    @Override
    public void travel(Vec3d movementInput) {
        if (this.isLogicalSideForUpdatingMovement()) {
            this.move(net.minecraft.entity.MovementType.SELF, this.getVelocity());
        }
        this.updateLimbs(false);
    }

    @Override
    public void tick() {
        this.setNoGravity(true);
        super.tick();
        if (this.getWorld().isClient()) {
            this.cheeksBefore = this.cheeks;
            this.turnsBefore = this.turns;
            this.cheeks += ((this.blows() ? 1.0F : 0.0F) - this.cheeks) * (this.blows() ? 0.35F : 0.10F);
            this.turns += 0.10F + (float)Math.min(0.25, this.getVelocity().length());
            if (this.age % 3 == 0) {
                double a = this.random.nextDouble() * 6.283, r = 0.35 + this.random.nextDouble() * 0.45;
                this.getWorld().addParticle(this.random.nextInt(3) == 0 ? QuietThings.FLUFF : QuietThings.SCRAP, this.getX() + Math.cos(a) * r, this.getY() + this.random.nextDouble() * 1.1, this.getZ() + Math.sin(a) * r, -Math.sin(a) * 0.09, 0.02, Math.cos(a) * 0.09);
            }
        }
    }

    @Override
    protected void updatePostDeath() {
        if (++this.deathTime >= 6 && !this.getWorld().isClient()) {
            this.remove(RemovalReason.KILLED);
        }
    }

    @Override
    protected void fall(double heightDifference, boolean onGround, BlockState state, BlockPos landedPosition) {
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushAway(net.minecraft.entity.Entity entity) {
    }

    @Override
    protected MoveEffect getMoveEffect() {
        return MoveEffect.NONE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return QuietThings.SOUGHS;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return QuietThings.BLOWS_OUT;
    }
}
