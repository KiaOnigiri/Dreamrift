package com.windykindy49.dreamrift.bed.entity;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.night.BedLearn;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * A tin soldier whose spring has slipped. He marches because he cannot stop, by jerks, his bayonet before him; from in front he is not to
 * be come near. But he turns as a clock hand turns, and from behind one can reach the spring in his back and pull it out.
 */
public class BrokenEntity extends Foe {
    /** Marches so long, then stands so long: that is how his works go. */
    private static final int GOES = 9, HALTS = 6;
    /** How far he turns in a tick when he is after somebody, in degrees. */
    public static float TURNS = 5.5F;
    private int works, stab;
    /** For the client: the thrust of the bayonet. */
    public float thrust, thrustWas;

    public BrokenEntity(EntityType<? extends BrokenEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 46.0).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.25).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 6.0).add(EntityAttributes.GENERIC_ARMOR, 10.0)
            .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.8).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 20.0);
    }

    @Override
    public float dread() {
        return 0.8F;
    }

    @Override
    public void tick() {
        super.tick();
        this.thrustWas = this.thrust;
        if (this.stab > 0) {
            this.stab--;
        }
        this.thrust += ((this.stab > 6 ? 1.0F : 0.0F) - this.thrust) * 0.55F;
    }

    @Override
    public void handleStatus(byte status) {
        if (status == Signs.STAB) {
            this.stab = 12;
        } else {
            super.handleStatus(status);
        }
    }

    @Override
    protected void go(Vec3d to, boolean hunts) {
        this.works = (this.works + 1) % (GOES + HALTS);
        this.face(to, hunts ? TURNS : 7.0F);
        if (this.works >= GOES) {
            this.setVelocity(this.getVelocity().multiply(0.3, 1.0, 0.3));
            return;
        }
        if (this.works == 0) {
            this.playSound(BedSounds.BROKEN_STEP, 0.5F, 0.9F + this.random.nextFloat() * 0.15F);
        }
        double pace = hunts ? 0.30 : 0.27;
        Vec3d ahead = Vec3d.fromPolar(0.0F, this.getYaw()).multiply(pace);
        this.setVelocity(ahead.x, this.horizontalCollision && this.isOnGround() ? 0.42 : this.getVelocity().y, ahead.z);
    }

    /** Whether a point lies before him, so that the bayonet is between. */
    private boolean before(Vec3d p, double wide) {
        float yaw = (float)(MathHelper.atan2(p.z - this.getZ(), p.x - this.getX()) * 57.2957763671875) - 90.0F;
        return Math.abs(MathHelper.wrapDegrees(yaw - this.getYaw())) < wide;
    }

    @Override
    protected double reach() {
        return 1.7;
    }

    @Override
    protected int pause() {
        return 28;
    }

    /** He goes on turning to whoever is by him, as slowly as he always turns. */
    @Override
    protected void beside(LivingEntity target) {
        this.face(target.getPos(), TURNS);
    }

    @Override
    protected boolean ready(LivingEntity target) {
        return this.before(target.getPos(), 32.0);
    }

    @Override
    protected void bite(LivingEntity target) {
        this.stab = 12;
        this.getWorld().sendEntityStatus(this, Signs.STAB);
        this.playSound(BedSounds.BROKEN_STAB, 0.8F, 1.0F);
        if (target.damage(this.getDamageSources().mobAttack(this), this.blow())) {
            Vec3d push = Vec3d.fromPolar(0.0F, this.getYaw());
            target.addVelocity(push.x * 0.6, 0.18, push.z * 0.6);
        }
    }

    /** From behind: the spring in his back. */
    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand == Hand.OFF_HAND || !this.isAlive()) {
            return ActionResult.PASS;
        }
        // (a thing does not turn round; one that is up must be come at from behind)
        if (!this.thing() && this.before(player.getPos(), 110.0)) {
            return ActionResult.PASS;
        }
        if (!this.getWorld().isClient()) {
            this.fallApart();
            if (player instanceof ServerPlayerEntity sp) {
                BedLearn.unsprung(sp, this);
            }
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    private void fallApart() {
        this.playSound(BedSounds.BROKEN_FALLS, 1.0F, 1.0F);
        this.dropStack(new ItemStack(BedItems.SPRING));
        this.dropStack(new ItemStack(BedItems.BROKEN_SOLDIER));
        ((net.minecraft.server.world.ServerWorld)this.getWorld()).spawnParticles(net.minecraft.particle.ParticleTypes.CRIT, this.getX(), this.getBodyY(0.6), this.getZ(), 14, 0.3, 0.5, 0.3, 0.2);
        this.discard();
    }

    @Override
    protected void dropLoot(DamageSource source, boolean causedByPlayer) {
        // beaten down he is past mending, but for his works
        this.dropStack(new ItemStack(BedItems.COG, 1 + this.random.nextInt(2)));
        if (this.random.nextInt(3) == 0) {
            this.dropStack(new ItemStack(BedItems.SPRING));
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.thing() || this.done() ? null : BedSounds.BROKEN_IDLE;
    }

    @Override
    public int getMinAmbientSoundDelay() {
        return 130;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return BedSounds.BROKEN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return BedSounds.BROKEN_FALLS;
    }
}
