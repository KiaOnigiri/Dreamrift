package com.windykindy49.dreamrift.entity;

import com.windykindy49.dreamrift.plane.Doubles;
import com.windykindy49.dreamrift.registry.ModParticles;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * One's double: a shadow in one's own shape that stands on the plane where one set out the night before, and, once touched, runs the
 * way one went then. It is not held up by anything and not stopped by anything: it is only the memory of a way.
 */
public class DoubleEntity extends FigureEntity {
    public static final String HOW = "double";
    private final List<Vec3d> way = new ArrayList<>();
    private int next;
    private boolean running, arrived;
    private int stood;

    public DoubleEntity(EntityType<? extends DoubleEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
        this.noClip = true;
    }

    /** The way it will run: from where it stands to the last of these. */
    public void way(List<Vec3d> way) {
        this.way.clear();
        this.way.addAll(way);
        this.next = Math.min(1, way.size() - 1);
        this.face(this.next);
    }

    private void face(int to) {
        if (to >= 0 && to < this.way.size()) {
            Vec3d at = this.way.get(to);
            double dx = at.x - this.getX(), dz = at.z - this.getZ();
            if (dx * dx + dz * dz > 1.0e-4) {
                float yaw = (float)(MathHelper.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
                this.setYaw(yaw);
                this.setBodyYaw(yaw);
                this.setHeadYaw(yaw);
            }
        }
    }

    public void run() {
        this.running = true;
    }

    public boolean isRunning() {
        return this.running;
    }

    /** Whether it has come to the end of the way. */
    public boolean arrived() {
        return this.arrived;
    }

    /** How long it has stood at the end. */
    public int stood() {
        return this.stood;
    }

    public Vec3d end() {
        return this.way.isEmpty() ? this.getPos() : this.way.get(this.way.size() - 1);
    }

    /** It is at the end at once: the tests do not wait for it to run. */
    public void hurry() {
        if (!this.way.isEmpty()) {
            Vec3d end = this.end();
            this.setPosition(end.x, end.y, end.z);
            this.next = this.way.size();
            this.arrived = true;
        }
    }

    @Override
    public void tick() {
        super.tick();
        World world = this.getWorld();
        if (world.isClient()) {
            if (this.age % 3 == 0) {
                world.addParticle(ModParticles.NIGHTMARE_DUST, this.getParticleX(0.4), this.getY() + this.random.nextDouble() * 1.8, this.getParticleZ(0.4), 0.0, 0.01, 0.0);
            }
            return;
        }
        if (this.arrived) {
            this.stood++;
            return;
        }
        if (!this.running) {
            return;
        }
        double left = Doubles.PACE;
        Vec3d at = this.getPos();
        while (left > 0.0 && this.next < this.way.size()) {
            Vec3d to = this.way.get(this.next);
            double far = at.distanceTo(to);
            if (far <= left) {
                at = to;
                left -= far;
                this.next++;
            } else {
                at = at.add(to.subtract(at).multiply(left / far));
                left = 0.0;
            }
        }
        double dx = at.x - this.getX(), dz = at.z - this.getZ();
        if (dx * dx + dz * dz > 1.0e-6) {
            float yaw = (float)(MathHelper.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
            this.setYaw(yaw);
            this.setBodyYaw(yaw);
            this.setHeadYaw(yaw);
        }
        this.setPosition(at.x, at.y, at.z);
        if (this.next >= this.way.size()) {
            this.arrived = true;
        }
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand == Hand.MAIN_HAND && player instanceof ServerPlayerEntity sp) {
            Doubles.touch(sp, this);
            return ActionResult.SUCCESS;
        }
        return ActionResult.success(this.getWorld().isClient());
    }
}
