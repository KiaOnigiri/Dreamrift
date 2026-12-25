package com.windykindy49.dreamrift.entity;

import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.plane.Bottles;
import com.windykindy49.dreamrift.plane.PlaneField;
import com.windykindy49.dreamrift.registry.ModParticles;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * A bottle with a letter in it, drifting down a stream of the plane. It goes where the stream goes, a little faster than a walker is
 * carried, and stands where the stream stands. Whoever reaches it takes it off the water and reads it. It is not kept by the ground it
 * drifts over: the letter is kept by the streams themselves, and a bottle no one is near is simply gone on.
 */
public class BottleEntity extends Entity {
    /** How many times the pace of the stream it goes at, and how long it drifts at the most. */
    public static double PACE = 2.5;
    public static int LIVES = 6000;
    private long letter = -1L;
    private int old = -1;
    private String text = "", name = "";
    private UUID author;
    private int lonely;

    public BottleEntity(EntityType<? extends BottleEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
        this.noClip = true;
    }

    @Override
    protected void initDataTracker() {
    }

    /** What it carries: a letter of the streams by its number, or one of the notes of the dreamers before. */
    public void carry(long letter, int old, String text, String name, UUID author) {
        this.letter = letter;
        this.old = old;
        this.text = text;
        this.name = name;
        this.author = author;
    }

    public long letter() {
        return this.letter;
    }

    public int old() {
        return this.old;
    }

    public String text() {
        return this.text;
    }

    public String name() {
        return this.name;
    }

    public UUID author() {
        return this.author;
    }

    @Override
    public void tick() {
        super.tick();
        // the stream is the same on both sides, so both sides carry it alike and it does not jerk between the server's word of where it is
        Vec3d flow = PlaneField.flow(this.getX(), this.getZ());
        if (flow.lengthSquared() > 0.0) {
            double x = this.getX() + flow.x * PACE, z = this.getZ() + flow.z * PACE;
            // (over a tear it drifts on, and over what the stream has lost of its breadth before one: it is torn there, but what it carried it carries still)
            if (!PlaneField.stream(MathHelper.floor(x), MathHelper.floor(z)) && !PlaneField.tornAway(MathHelper.floor(x), MathHelper.floor(z))) {
                // a bank has steps in it, and the bottle slides off a corner of one towards the middle of the stream: it is not drawn back to where it came from, and held there
                double[] mid = PlaneField.centre(x, z);
                double far = mid == null ? 0.0 : Math.hypot(mid[0] - x, mid[1] - z);
                if (far > 1.0E-3) {
                    double by = Math.min(0.16, far) / far;
                    x += (mid[0] - x) * by;
                    z += (mid[1] - z) * by;
                }
            }
            // where the plane rises and falls the stream has steps in it: the bottle rides up and down them with the stream (over a tear it keeps the height it had)
            double y = this.getY();
            if (PlaneField.relief && PlaneField.stream(MathHelper.floor(x), MathHelper.floor(z))) {
                y += MathHelper.clamp(PlaneField.level(MathHelper.floor(x), MathHelper.floor(z)) + 1.0 - y, -0.25, 0.25);
            }
            this.setPosition(x, y, z);
        }
        World world = this.getWorld();
        if (world.isClient()) {
            if ((this.age + this.getId()) % 9 == 0) {
                world.addParticle(ModParticles.DREAM_DUST, this.getX() + (this.random.nextDouble() - 0.5) * 0.3, this.getY() + 0.25, this.getZ() + (this.random.nextDouble() - 0.5) * 0.3,
                    -flow.x, 0.005, -flow.z);
            }
            return;
        }
        if (this.age % 20 == 0 && world instanceof ServerWorld server) {
            boolean near = false;
            for (ServerPlayerEntity p : server.getPlayers()) {
                double far = p.squaredDistanceTo(this);
                if (far < 72.0 * 72.0) {
                    near = true;
                }
                if (far < 8.0 * 8.0) {
                    Sonnik.learn(p, "bottles");
                }
            }
            this.lonely = near ? 0 : this.lonely + 20;
            if (this.lonely > 400 || this.age > LIVES) {
                this.discard();
            }
        }
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (!this.getWorld().isClient() && hand == Hand.MAIN_HAND) {
            Bottles.open((ServerPlayerEntity)player, this);
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    @Override
    public boolean canHit() {
        return !this.isRemoved();
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean isAttackable() {
        return false;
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

    @Override
    public Packet<ClientPlayPacketListener> createSpawnPacket() {
        return new EntitySpawnS2CPacket(this);
    }
}
