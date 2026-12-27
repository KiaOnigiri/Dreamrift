package com.windykindy49.dreamrift.hotel.entity;

import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.Stay;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.ai.pathing.PathNodeType;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** One who works in the hotel. They are not there to be fought: in the hotel nothing harms them, and each has a rule instead. */
public abstract class HotelStaff extends PathAwareEntity {
    protected HotelStaff(EntityType<? extends HotelStaff> type, World world) {
        super(type, world);
        this.setPersistent();
        this.experiencePoints = 0;
        // (water over the floor of a hall is nothing to them: they go about their work in it)
        this.setPathfindingPenalty(PathNodeType.WATER, 0.0F);
        this.setPathfindingPenalty(PathNodeType.WATER_BORDER, 0.0F);
    }

    @Override
    protected boolean shouldSwimInFluids() {
        return false;
    }

    @Override
    public boolean isPushedByFluids() {
        return false;
    }

    public static DefaultAttributeContainer.Builder attributes(double health, double speed) {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, health).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, speed)
            .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32.0).add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.6);
    }

    public boolean onDuty() {
        return Hotel.is(this.getWorld());
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return this.onDuty() && !source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY) || super.isInvulnerableTo(source);
    }

    @Override
    public boolean canImmediatelyDespawn(double distance) {
        return false;
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }

    @Override
    protected boolean shouldDropLoot() {
        return false;
    }

    @Override
    public boolean canBeLeashedBy(PlayerEntity player) {
        return false;
    }

    /** The company whose rooms these are; null out of the hotel. */
    protected Stay stay() {
        if (!this.onDuty() || this.getWorld().isClient()) {
            return null;
        }
        for (Stay s : Stay.all()) {
            if (s.roomAt(this.getPos()) != null) {
                return s;
            }
        }
        return null;
    }

    protected Room room() {
        Stay s = this.stay();
        return s == null ? null : s.roomAt(this.getPos());
    }

    protected Lodger guest(double within) {
        Stay s = this.stay();
        return s == null ? null : s.nearest(this.getPos(), within);
    }

    /** Nothing about the staff moves while somebody of the company is lucid. */
    protected boolean frozen() {
        Stay s = this.stay();
        return s != null && s.lucid();
    }

    /** Turns body and head towards a point, by at most so many degrees a tick. */
    protected void face(Vec3d at, float most) {
        double dx = at.x - this.getX(), dz = at.z - this.getZ();
        if (dx * dx + dz * dz < 1.0E-4) {
            return;
        }
        float to = (float)(MathHelper.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
        float yaw = this.getYaw() + MathHelper.clamp(MathHelper.wrapDegrees(to - this.getYaw()), -most, most);
        this.setYaw(yaw);
        this.setBodyYaw(yaw);
        this.setHeadYaw(yaw);
    }

    @Override
    public boolean isPushable() {
        return !this.onDuty();
    }
}
