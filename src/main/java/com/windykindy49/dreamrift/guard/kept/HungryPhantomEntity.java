package com.windykindy49.dreamrift.guard.kept;

import com.windykindy49.dreamrift.entity.SleeplessEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.control.MoveControl;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.PhantomEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** A phantom that has smelt something. It has no eyes for anybody: it circles over what it has come for, swoops down on it, through a roof if there is one, and is off with what it has got. Where it flies to, {@link Comers} says. */
public class HungryPhantomEntity extends PhantomEntity {
    private Vec3d bound;
    private double pace;

    public HungryPhantomEntity(EntityType<? extends HungryPhantomEntity> type, World world) {
        super(type, world);
        this.noClip = true;
        this.moveControl = new Flight();
    }

    @Override
    protected void initGoals() {
    }

    /** (Left to itself it would rise and rise.) */
    @Override
    protected void mobTick() {
        super.mobTick();
        Comers.forgets(this);
    }

    void flies(Vec3d to, double pace) {
        this.bound = to;
        this.pace = pace;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        return SleeplessEntity.byHand(source) && super.damage(source, amount);
    }

    private final class Flight extends MoveControl {
        Flight() {
            super(HungryPhantomEntity.this);
        }

        @Override
        public void tick() {
            HungryPhantomEntity f = HungryPhantomEntity.this;
            if (f.bound == null) {
                f.setVelocity(f.getVelocity().multiply(0.9).add(0.0, 0.02, 0.0));
                return;
            }
            Vec3d way = f.bound.subtract(f.getPos());
            Vec3d want = way.length() < 0.05 ? Vec3d.ZERO : way.normalize().multiply(Math.min(f.pace, way.length())), v = f.getVelocity().add(want.subtract(f.getVelocity()).multiply(0.14));
            f.setVelocity(v);
            double level = v.horizontalLength();
            if (level > 0.01) {
                f.setYaw(MathHelper.stepUnwrappedAngleTowards(f.getYaw(), (float)(MathHelper.atan2(v.z, v.x) * 180.0 / Math.PI) - 90.0F, 9.0F));
                f.bodyYaw = f.getYaw();
            }
            f.setPitch((float)-(MathHelper.atan2(-v.y, Math.max(0.05, level)) * 180.0 / Math.PI));
        }
    }
}
