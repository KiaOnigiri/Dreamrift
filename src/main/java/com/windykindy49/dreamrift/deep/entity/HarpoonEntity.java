package com.windykindy49.dreamrift.deep.entity;

import com.windykindy49.dreamrift.deep.DeepDeeds;
import com.windykindy49.dreamrift.deep.DeepSounds;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * A harpoon on its line. Thrown by hand it draws what is light to whoever threw it, and whoever threw it to what is heavy, or to a wall. Shot from the bell it holds what is large where it is, brings
 * what is small, and tows a dream for as long as one likes.
 */
public class HarpoonEntity extends Thrown {
    /** How far it goes by hand and from the bell, in blocks; how long the bell holds what is large, in ticks. */
    public static int BY_HAND = 24, FROM_BELL = 32, HOLDS_LARGE = 200;
    /** What it does to whoever it goes into. */
    public static float HURTS = 4.0F;
    /** Those a bell has fast just now, and till when: they do nothing of their own. */
    private static final Map<Entity, Long> FAST = new WeakHashMap<>();
    private UUID shooter;
    private Vec3d wall;

    public HarpoonEntity(EntityType<? extends HarpoonEntity> type, World world) {
        super(type, world);
    }

    public void by(PlayerEntity player) {
        this.shooter = player.getUuid();
    }

    private ServerPlayerEntity shooter() {
        return this.shooter == null || this.getServer() == null ? null : this.getServer().getPlayerManager().getPlayer(this.shooter);
    }

    /** Whether a bell has hold of this one: it cannot move, nor do anything else. */
    public static boolean holds(Entity who, World world) {
        Long till = FAST.get(who);
        return till != null && till > world.getTime();
    }

    @Override
    public Vec3d root(Entity owner, float delta) {
        if (owner instanceof BellEntity bell) {
            return bell.gun(this.getLerpedPos(delta), delta);
        }
        float yaw = MathHelper.lerp(delta, owner.prevYaw, owner.getYaw()) * 0.017453292F;
        return owner.getLerpedPos(delta).add(-MathHelper.cos(yaw) * 0.36 - MathHelper.sin(yaw) * 0.3, owner.getHeight() * 0.62, -MathHelper.sin(yaw) * 0.36 + MathHelper.cos(yaw) * 0.3);
    }

    @Override
    protected double reach() {
        return this.owner() instanceof BellEntity ? FROM_BELL : BY_HAND;
    }

    @Override
    protected double speed() {
        return 1.7;
    }

    @Override
    protected boolean takes(Entity who) {
        Entity owner = this.owner();
        if (who.getUuid().equals(this.shooter) || owner != null && who.getVehicle() == owner || who instanceof BellEntity || who instanceof FerrywomanEntity || who instanceof FallenWhaleEntity || who instanceof DiverEntity d && d.named()) {
            return false;
        }
        if (who instanceof LooseDreamEntity dream) {
            return !dream.mooring();
        }
        return who instanceof ItemEntity || who instanceof BundleEntity || who instanceof LivingEntity;
    }

    /** What one can draw to oneself on a line, and what draws oneself. */
    public static boolean light(Entity who) {
        if (who instanceof LivingEntity e) {
            var stands = e.getAttributeInstance(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE);
            return e.getWidth() * e.getWidth() * e.getHeight() < 1.7F && (stands == null || stands.getValue() < 0.7);
        }
        return true;
    }

    @Override
    protected void holds(Entity who) {
        this.getWorld().playSound(null, this.getBlockPos(), DeepSounds.HARPOON_HIT, SoundCategory.PLAYERS, 1.1F, 0.95F + this.random.nextFloat() * 0.1F);
        ServerPlayerEntity by = this.shooter();
        if (who instanceof LooseDreamEntity dream) {
            if (by != null) {
                dream.towedBy(by);
            }
            return;
        }
        boolean friend = who instanceof PlayerEntity || who instanceof TameableEntity pet && pet.isTamed();
        if (who instanceof LivingEntity && !friend) {
            who.damage(by == null ? this.getDamageSources().thrown(this, null) : this.getDamageSources().thrown(this, by), HURTS);
        }
        if (this.owner() instanceof BellEntity && !light(who) && by != null) {
            DeepDeeds.give(by, "harpoon");
        }
    }

    @Override
    protected void wall(BlockHitResult at) {
        this.wall = at.getPos();
        this.getWorld().playSound(null, this.getBlockPos(), DeepSounds.HARPOON_WALL, SoundCategory.PLAYERS, 1.0F, 0.95F + this.random.nextFloat() * 0.1F);
    }

    /** A hand has let go of the line, or pressed again. */
    public void letGo() {
        if (this.state() != BACK) {
            FAST.remove(this.caught());
            this.getWorld().playSound(null, this.getBlockPos(), DeepSounds.HARPOON_BACK, SoundCategory.PLAYERS, 0.8F, 1.0F);
            this.comeBack();
        }
    }

    /** Whoever threw it is drawn along the line. */
    private void draw(Entity who, Vec3d to, double near) {
        Vec3d way = to.subtract(who.getPos().add(0.0, who.getHeight() * 0.5, 0.0));
        double far = way.length();
        if (far < near || this.since > 70 || who.isSneaking() || this.since > 8 && who.getVelocity().lengthSquared() < 0.003 && who.horizontalCollision) {
            // over the edge of what one has been drawn up to
            who.addVelocity(0.0, 0.24, 0.0);
            who.velocityModified = true;
            this.letGo();
            return;
        }
        Vec3d v = way.multiply(1.0 / far).multiply(Math.min(1.15, 0.35 + far * 0.07));
        who.setVelocity(who.getVelocity().multiply(0.35).add(v.multiply(0.65)));
        who.velocityModified = true;
        who.fallDistance = 0.0F;
    }

    @Override
    protected void pullWall(Entity owner) {
        if (owner instanceof BellEntity || this.wall == null) {
            if (this.since > 12) {
                this.letGo();
            }
            return;
        }
        this.draw(owner, this.wall, 1.7);
    }

    @Override
    protected void pull(Entity owner, Entity who) {
        Vec3d middle = who.getPos().add(0.0, who instanceof LooseDreamEntity ? 0.3 : who.getHeight() * 0.55, 0.0);
        this.middle(middle);
        Vec3d root = this.root(owner, 1.0F), way = root.subtract(middle);
        this.face(way.negate());
        double far = way.length();
        boolean bell = owner instanceof BellEntity;
        if (who.getWorld() != owner.getWorld() || far > this.reach() + 14.0) {
            this.letGo();
            return;
        }
        if (who instanceof LooseDreamEntity) {
            // it is towed, and keeps a little way off
            double pull = Math.max(0.0, far - (bell ? 3.0 : 1.4));
            who.setVelocity(way.multiply(1.0 / Math.max(0.1, far)).multiply(Math.min(0.5, pull * 0.12)));
            return;
        }
        if (bell && !light(who)) {
            if (this.since > HOLDS_LARGE) {
                this.letGo();
                return;
            }
            FAST.put(who, this.getWorld().getTime() + 3L);
            who.setVelocity(0.0, 0.0, 0.0);
            who.velocityModified = true;
            if (this.since % 24 == 0) {
                this.getWorld().playSound(null, this.getBlockPos(), DeepSounds.HOOK_WIND, SoundCategory.PLAYERS, 0.9F, 0.8F + this.random.nextFloat() * 0.1F);
            }
            return;
        }
        if (!light(who)) {
            this.draw(owner, middle, who.getWidth() * 0.5 + 1.9);
            return;
        }
        if (far < (bell ? 1.6 : 1.8) || this.since > 80) {
            this.brought(owner, who);
            return;
        }
        who.setVelocity(way.multiply(1.0 / far).multiply(Math.min(1.0, 0.30 + far * 0.06)).add(0.0, who.isOnGround() ? 0.12 : 0.03, 0.0));
        who.velocityModified = true;
        who.fallDistance = 0.0F;
    }

    /** What was light is here: a thing goes into one's pockets, a creature is let go of. */
    private void brought(Entity owner, Entity who) {
        ServerPlayerEntity by = owner instanceof ServerPlayerEntity p ? p : this.shooter();
        if (by != null && who instanceof ItemEntity item && !item.cannotPickup()) {
            item.onPlayerCollision(by);                                      // as if one had walked up to it: with full pockets it stays lying here
            this.getWorld().playSound(null, this.getBlockPos(), DeepSounds.PICK, SoundCategory.PLAYERS, 0.8F, 1.0F);
        } else if (by != null && who instanceof BundleEntity bundle) {
            bundle.empty().forEach(by.getInventory()::offerOrDrop);
        } else {
            who.setVelocity(who.getVelocity().multiply(0.2));
            who.velocityModified = true;
        }
        this.letGo();
    }

    /** The one this player has out by hand just now, or null. */
    public static HarpoonEntity of(PlayerEntity player) {
        for (HarpoonEntity h : player.getWorld().getEntitiesByClass(HarpoonEntity.class, player.getBoundingBox().expand(BY_HAND + 16.0), h -> h.owner() == player && !h.isRemoved())) {
            return h;
        }
        return null;
    }
}
