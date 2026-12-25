package com.windykindy49.dreamrift.bed.entity;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.draw.Scribbles;
import com.windykindy49.dreamrift.bed.item.BedItems;
import net.minecraft.block.AbstractFireBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CampfireBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.projectile.thrown.ThrownEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** What flies from a hand in the room: a bead, a marble that bounces, a drop out of the water pistol, the peppercorn a tin soldier shoots. */
public class ShotEntity extends ThrownEntity {
    public static final int BEAD = 0, MARBLE = 1, WATER = 2, PEPPER = 3;
    private static final TrackedData<Byte> KIND = DataTracker.registerData(ShotEntity.class, TrackedDataHandlerRegistry.BYTE);
    /** What each strikes for at full flight, in half hearts. */
    public static float BEAD_BLOW = 4.0F, MARBLE_BLOW = 7.0F, PEPPER_BLOW = 3.0F;
    /** How many times a marble bounces. */
    public static int BOUNCES = 3;
    private int bounced;

    public ShotEntity(EntityType<? extends ShotEntity> type, World world) {
        super(type, world);
    }

    public static ShotEntity of(ServerWorld world, LivingEntity by, int kind) {
        ShotEntity e = new ShotEntity(BedEntities.SHOT, world);
        e.setOwner(by);
        e.dataTracker.set(KIND, (byte)kind);
        Vec3d at = by.getEyePos().add(by.getRotationVec(1.0F).multiply(0.45));
        e.setPosition(at.x, at.y - 0.18, at.z);
        return e;
    }

    public int kind() {
        return this.dataTracker.get(KIND);
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(KIND, (byte)BEAD);
    }

    @Override
    protected float getGravity() {
        return switch (this.kind()) {
            case WATER -> 0.045F;
            case PEPPER -> 0.005F;
            default -> 0.03F;
        };
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient() && this.kind() == WATER) {
            this.getWorld().addParticle(ParticleTypes.SPLASH, this.getX(), this.getY(), this.getZ(), this.getVelocity().x * 0.3, 0.0, this.getVelocity().z * 0.3);
        }
        if (!this.getWorld().isClient() && this.age > 200) {
            this.discard();
        }
    }

    @Override
    protected boolean canHit(Entity entity) {
        return super.canHit(entity) && !(entity instanceof Friendly f && f.friendOf(this.getOwner())) && !(entity instanceof FoundEntity);
    }

    @Override
    protected void onEntityHit(EntityHitResult hit) {
        super.onEntityHit(hit);
        if (!(this.getWorld() instanceof ServerWorld world)) {
            return;
        }
        Entity e = hit.getEntity();
        double pace = this.getVelocity().length();
        if (this.kind() == WATER) {
            if (e instanceof Washed w) {
                w.wash(this.getOwner());
            }
            e.extinguish();
            if (e instanceof LivingEntity l && l.hurtByWater()) {
                l.damage(this.getDamageSources().mobProjectile(this, this.getOwner() instanceof LivingEntity o ? o : null), 1.0F);
            }
            world.spawnParticles(ParticleTypes.SPLASH, this.getX(), this.getY(), this.getZ(), 6, 0.2, 0.2, 0.2, 0.1);
            this.discard();
            return;
        }
        float blow = this.kind() == PEPPER ? PEPPER_BLOW : (float)((this.kind() == MARBLE ? MARBLE_BLOW : BEAD_BLOW) * Math.min(1.0, pace / 1.9));
        e.timeUntilRegen = Math.min(e.timeUntilRegen, 10);
        e.damage(this.getDamageSources().mobProjectile(this, this.getOwner() instanceof LivingEntity o ? o : null), Math.max(1.0F, blow));
        world.playSound(null, this.getX(), this.getY(), this.getZ(), BedSounds.MARBLE, SoundCategory.PLAYERS, 0.5F, 1.2F);
        if (this.kind() == MARBLE && this.bounced < BOUNCES) {
            this.bounced++;
            this.setVelocity(this.getVelocity().multiply(-0.45).add(0.0, 0.15, 0.0));
        } else {
            this.discard();
        }
    }

    @Override
    protected void onBlockHit(BlockHitResult hit) {
        BlockState state = this.getWorld().getBlockState(hit.getBlockPos());
        state.onProjectileHit(this.getWorld(), state, hit, this);
        if (!(this.getWorld() instanceof ServerWorld world)) {
            return;
        }
        if (this.kind() == WATER) {
            wet(world, hit.getBlockPos(), hit.getSide(), this.getOwner());
            world.spawnParticles(ParticleTypes.SPLASH, hit.getPos().x, hit.getPos().y + 0.05, hit.getPos().z, 5, 0.12, 0.02, 0.12, 0.05);
            if (this.random.nextInt(4) == 0) {
                world.playSound(null, hit.getBlockPos(), BedSounds.SPLASH, SoundCategory.PLAYERS, 0.35F, 1.0F);
            }
            this.discard();
            return;
        }
        if (this.kind() == MARBLE && this.bounced < BOUNCES && this.getVelocity().length() > 0.25) {
            this.bounced++;
            Direction.Axis axis = hit.getSide().getAxis();
            Vec3d v = this.getVelocity().multiply(0.72);
            this.setVelocity(axis == Direction.Axis.X ? -v.x : v.x, axis == Direction.Axis.Y ? -v.y : v.y, axis == Direction.Axis.Z ? -v.z : v.z);
            this.velocityModified = true;
            this.setPosition(hit.getPos().add(Vec3d.of(hit.getSide().getVector()).multiply(0.08)));
            world.playSound(null, hit.getBlockPos(), BedSounds.MARBLE, SoundCategory.PLAYERS, 0.5F, 0.9F + this.random.nextFloat() * 0.3F);
            return;
        }
        world.playSound(null, hit.getBlockPos(), BedSounds.MARBLE, SoundCategory.PLAYERS, 0.4F, 1.0F);
        if (this.kind() != PEPPER && this.random.nextInt(3) > 0) {
            // most of them can be found again
            FoundEntity left = new FoundEntity(BedEntities.FOUND, world);
            Vec3d at = hit.getPos().add(Vec3d.of(hit.getSide().getVector()).multiply(0.2));
            left.refreshPositionAndAngles(at.x, at.y, at.z, this.random.nextFloat() * 360.0F, 0.0F);
            left.lie(new ItemStack(this.kind() == MARBLE ? BedItems.MARBLE : BedItems.BEAD), true, 0);
            world.spawnEntity(left);
        }
        this.discard();
    }

    /** What a drop does to what it falls on: dust and drawings go, fire goes out, a cobweb comes down. */
    public static void wet(ServerWorld world, BlockPos hit, Direction side, Entity by) {
        for (BlockPos p : new BlockPos[]{hit, hit.offset(side)}) {
            BlockState s = world.getBlockState(p);
            if (Scribbles.washes(world, p, s)) {
                continue;
            }
            if (s.isOf(com.windykindy49.dreamrift.bed.block.BedBlocks.DUST) || s.getBlock() instanceof AbstractFireBlock || s.isOf(Blocks.COBWEB)) {
                world.setBlockState(p, Blocks.AIR.getDefaultState());
            } else if (CampfireBlock.isLitCampfire(s)) {
                CampfireBlock.extinguish(by, world, p, s);
                world.setBlockState(p, s.with(CampfireBlock.LIT, false));
            }
        }
    }

    @Override
    public boolean shouldSave() {
        return false;
    }

    /** Whoever water does something to. */
    public interface Washed {
        void wash(Entity by);
    }
}
