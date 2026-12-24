package com.windykindy49.dreamrift.bed.entity;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.item.BedItems;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** The humming top. It wanders, leans to where there is something to knock over, and when it has run down it lies on its side and is picked up again. */
public class TopEntity extends Entity {
    private static final TrackedData<Integer> LEFT = DataTracker.registerData(TopEntity.class, TrackedDataHandlerRegistry.INTEGER);
    /** How long it spins, in ticks. */
    public static int SPINS = 160;
    /** How hard it strikes, in half hearts, up to twice a second. */
    public static float BLOW = 4.0F;
    private ItemStack stack = ItemStack.EMPTY;
    private UUID owner;
    private double way;
    public float turn, turnWas;

    public TopEntity(EntityType<? extends TopEntity> type, World world) {
        super(type, world);
        this.setStepHeight(1.0F);
    }

    public void spin(Entity owner, ItemStack stack) {
        this.owner = owner.getUuid();
        this.stack = stack;
        this.dataTracker.set(LEFT, SPINS);
        this.way = Math.toRadians(owner.getYaw());
    }

    public int left() {
        return this.dataTracker.get(LEFT);
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(LEFT, SPINS);
    }

    @Override
    public boolean canHit() {
        return this.left() <= 0;
    }

    @Override
    public void tick() {
        super.tick();
        int left = this.left();
        this.turnWas = this.turn;
        this.turn += Math.min(48.0F, left * 0.9F);
        if (this.getWorld().isClient()) {
            this.move(MovementType.SELF, this.getVelocity());
            return;
        }
        Vec3d v = this.getVelocity();
        if (left > 0) {
            this.dataTracker.set(LEFT, left - 1);
            if (left % 14 == 0) {
                com.windykindy49.dreamrift.bed.night.Child.loud(this, 0.15F);
                this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(), BedSounds.TOP_SPIN, SoundCategory.PLAYERS, 0.35F, 0.7F + left / (float)SPINS * 0.5F);
            }
            Entity by = this.owner == null ? null : ((net.minecraft.server.world.ServerWorld)this.getWorld()).getEntity(this.owner);
            LivingEntity goal = null;
            for (LivingEntity e : this.getWorld().getEntitiesByClass(LivingEntity.class, this.getBoundingBox().expand(7.0, 2.0, 7.0), e -> e != by && Friendly.foe(e) && this.canSee(e))) {
                if (goal == null || e.squaredDistanceTo(this) < goal.squaredDistanceTo(this)) {
                    goal = e;
                }
            }
            if (goal != null) {
                this.way = Math.atan2(goal.getZ() - this.getZ(), goal.getX() - this.getX());
            } else {
                this.way += (this.random.nextDouble() - 0.5) * 0.5;
            }
            double pace = goal != null ? 0.06 : 0.025;
            v = v.multiply(0.88, 1.0, 0.88).add(Math.cos(this.way) * pace, 0.0, Math.sin(this.way) * pace);
            for (LivingEntity e : this.getWorld().getEntitiesByClass(LivingEntity.class, this.getBoundingBox().expand(0.35), e -> e.isAlive() && e != by && !(e instanceof Friendly f && by != null && f.friendOf(by)))) {
                Vec3d push = e.getPos().subtract(this.getPos()).multiply(1.0, 0.0, 1.0);
                push = push.lengthSquared() < 1.0E-4 ? new Vec3d(1.0, 0.0, 0.0) : push.normalize();
                boolean foe = e instanceof Foe || Friendly.foe(e);
                // (whoever is nobody's foe is only pushed aside, and a dreamer not even that: they can step out of its way)
                if (foe ? e.damage(this.getDamageSources().mobProjectile(this, by instanceof LivingEntity l ? l : null), BLOW) : !(e instanceof net.minecraft.entity.player.PlayerEntity) && this.age % 10 == 0) {
                    e.addVelocity(push.x * (foe ? 0.7 : 0.35), foe ? 0.28 : 0.12, push.z * (foe ? 0.7 : 0.35));
                    this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(), BedSounds.MARBLE, SoundCategory.PLAYERS, 0.6F, 0.7F);
                    this.way += Math.PI * 0.8;
                    v = push.multiply(-0.3);
                }
            }
            if (this.horizontalCollision) {
                this.way += Math.PI * (0.5 + this.random.nextDouble());
            }
            if (left == 1) {
                this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(), BedSounds.TOP_FALL, SoundCategory.PLAYERS, 0.7F, 1.0F);
            }
        } else {
            v = v.multiply(0.6, 1.0, 0.6);
            if (this.age % 10 == 0 || this.age > 6000) {
                Entity by = this.owner == null ? null : ((net.minecraft.server.world.ServerWorld)this.getWorld()).getEntity(this.owner);
                if (this.stack.isEmpty() || this.stack.getDamage() >= this.stack.getMaxDamage()) {
                    this.discard();
                    return;
                }
                if (by instanceof net.minecraft.entity.player.PlayerEntity p && p.squaredDistanceTo(this) < 5.0 && this.age > 20 || this.age > 6000) {
                    this.dropStack(this.stack);
                    this.stack = ItemStack.EMPTY;
                    this.discard();
                    return;
                }
            }
        }
        this.setVelocity(v.x, v.y - 0.06, v.z);
        this.move(MovementType.SELF, this.getVelocity());
    }

    private boolean canSee(Entity e) {
        return this.getWorld().raycast(new net.minecraft.world.RaycastContext(this.getPos().add(0.0, 0.5, 0.0), e.getBoundingBox().getCenter(), net.minecraft.world.RaycastContext.ShapeType.COLLIDER,
            net.minecraft.world.RaycastContext.FluidHandling.NONE, this)).getType() == net.minecraft.util.hit.HitResult.Type.MISS;
    }

    @Override
    public net.minecraft.util.ActionResult interact(net.minecraft.entity.player.PlayerEntity player, net.minecraft.util.Hand hand) {
        if (!this.getWorld().isClient() && this.left() <= 0 && !this.stack.isEmpty()) {
            com.windykindy49.dreamrift.bed.block.BedThings.give(player, this.stack.copy());
            this.stack = ItemStack.EMPTY;
            this.discard();
        }
        return net.minecraft.util.ActionResult.success(this.getWorld().isClient());
    }

    @Override
    public ItemStack getPickBlockStack() {
        return new ItemStack(BedItems.TOP);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        this.stack = ItemStack.fromNbt(nbt.getCompound("item"));
        this.owner = nbt.containsUuid("owner") ? nbt.getUuid("owner") : null;
        this.dataTracker.set(LEFT, nbt.getInt("left"));
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.put("item", this.stack.writeNbt(new NbtCompound()));
        if (this.owner != null) {
            nbt.putUuid("owner", this.owner);
        }
        nbt.putInt("left", this.left());
    }
}
