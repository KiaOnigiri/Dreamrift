package com.windykindy49.dreamrift.bed.entity;

import com.windykindy49.dreamrift.bed.BedSounds;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

/** The yo-yo on its string: out along the way one looks, and back to the hand. */
public class YoyoEntity extends Entity {
    private static final TrackedData<Integer> OWNER = DataTracker.registerData(YoyoEntity.class, TrackedDataHandlerRegistry.INTEGER);
    /** How long it goes out for, in ticks; the way back takes as long. */
    public static final int OUT = 8;
    /** How far it goes, in blocks. */
    public static double REACH = 6.0;
    /** How hard it strikes, each time it passes, in half hearts. */
    public static float BLOW = 6.0F;
    private ItemStack stack = ItemStack.EMPTY;
    private final Set<Integer> struck = new HashSet<>();
    private Vec3d out = Vec3d.ZERO;
    private boolean back;

    public YoyoEntity(EntityType<? extends YoyoEntity> type, World world) {
        super(type, world);
        this.noClip = true;
        this.setNoGravity(true);
    }

    public YoyoEntity(ServerWorld world, PlayerEntity owner, ItemStack stack) {
        this(BedEntities.YOYO, world);
        this.dataTracker.set(OWNER, owner.getId());
        this.stack = stack;
        Vec3d hand = hand(owner);
        this.out = owner.getRotationVec(1.0F).multiply(REACH / OUT);
        this.setPosition(hand);
        this.setVelocity(this.out);
    }

    public static Vec3d hand(LivingEntity owner) {
        return owner.getEyePos().add(owner.getRotationVec(1.0F).multiply(0.4)).add(0.0, -0.35, 0.0);
    }

    public LivingEntity owner() {
        return this.getWorld().getEntityById(this.dataTracker.get(OWNER)) instanceof LivingEntity l ? l : null;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(OWNER, 0);
    }

    @Override
    public void tick() {
        super.tick();
        LivingEntity owner = this.owner();
        if (owner == null || !owner.isAlive() || this.age > OUT * 4) {
            if (!this.getWorld().isClient()) {
                this.discard();
            }
            return;
        }
        Vec3d from = this.getPos();
        if (!this.back && this.age >= OUT) {
            this.back = true;
            this.struck.clear();
        }
        if (this.back) {
            Vec3d home = hand(owner).subtract(from);
            double far = home.length(), pace = REACH / OUT * 1.15;
            if (far <= pace) {
                if (!this.getWorld().isClient()) {
                    this.discard();
                }
                return;
            }
            this.setVelocity(home.multiply(pace / far));
        }
        Vec3d to = from.add(this.getVelocity());
        if (!this.back) {
            HitResult wall = this.getWorld().raycast(new RaycastContext(from, to, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, this));
            if (wall.getType() != HitResult.Type.MISS) {
                to = wall.getPos().subtract(this.getVelocity().normalize().multiply(0.15));
                this.back = true;
                this.struck.clear();
                if (!this.getWorld().isClient()) {
                    this.getWorld().playSound(null, to.x, to.y, to.z, BedSounds.MARBLE, SoundCategory.PLAYERS, 0.4F, 0.8F);
                }
            }
        }
        this.setPosition(to);
        if (!this.getWorld().isClient()) {
            for (Entity e : this.getWorld().getOtherEntities(this, new Box(from, to).expand(0.45), e -> e instanceof LivingEntity && e != owner && e.isAlive() && !e.isTeammate(owner) && !(e instanceof Friendly f && f.friendOf(owner)))) {
                if (this.struck.add(e.getId())) {
                    e.timeUntilRegen = 0;
                    float more = net.minecraft.enchantment.EnchantmentHelper.getAttackDamage(this.stack, ((LivingEntity)e).getGroup());
                    if (e.damage(this.getDamageSources().mobProjectile(this, owner), BLOW + more)) {
                        Vec3d push = this.getVelocity().normalize().multiply(0.35);
                        e.addVelocity(push.x, 0.12, push.z);
                    }
                }
            }
        }
    }

    @Override
    public boolean shouldSave() {
        return false;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
    }
}
