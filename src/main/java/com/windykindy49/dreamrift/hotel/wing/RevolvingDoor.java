package com.windykindy49.dreamrift.hotel.wing;

import com.windykindy49.dreamrift.core.Ground;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelGuest;
import com.windykindy49.dreamrift.hotel.Stay;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.plane.PlaneField;
import com.windykindy49.dreamrift.registry.ModParticles;

/**
 * Now and then a revolving door comes up out of a river of dreams, turns for a while and goes down again. Behind it is the hall of the hotel, and nobody asks for a card there.
 * It takes nobody in who does not lay a hand on it; one can always walk by.
 */
public class RevolvingDoor extends Entity {
    /** Of a hundred nights a guest of the hotel spends on the plane, on how many it comes up; and how long it stays, in ticks. */
    public static int NIGHTS = 35, STANDS = 1500;
    public static final int RISES = 0, TURNS = 1, SINKS = 2;
    /** How long it takes to come up, to go down, and to carry somebody in. */
    public static final int UP = 50, DOWN = 40, ROUND = 14;
    private static final TrackedData<Integer> STATE = DataTracker.registerData(RevolvingDoor.class, TrackedDataHandlerRegistry.INTEGER);
    private static final Map<UUID, Integer> COMES = new HashMap<>();
    private final Map<UUID, Integer> inside = new HashMap<>();
    private int since, stood;
    /** For the eyes: how it is turned, how fast it turns, and how far it has come up. */
    public float turn, turnBefore, pace = 1.4F, up, upBefore;

    public RevolvingDoor(EntityType<? extends RevolvingDoor> type, World world) {
        super(type, world);
        this.noClip = true;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(STATE, RISES);
    }

    public int state() {
        return this.dataTracker.get(STATE);
    }

    private void state(int s) {
        this.dataTracker.set(STATE, s);
        this.since = 0;
    }

    // ------------------------------------------------------------------------------------------------ when it comes

    /** Which night of the plane this is for somebody: it is thought over once a night whether the door comes up. */
    static void watch(MinecraftServer server) {
        ServerWorld plane = Plane.world(server);
        if (plane == null || plane.getPlayers().isEmpty() || !Hotel.enabled(server)) {
            COMES.clear();
            return;
        }
        long night = (server.getOverworld().getTimeOfDay() + 6000L) / 24000L;
        for (ServerPlayerEntity p : plane.getPlayers()) {
            Dreamer d = DreamerState.of(p);
            if (!SleepManager.isDreaming(p) || !HotelGuest.written(d) || !HotelGuest.of(d).known()) {
                continue;
            }
            NbtCompound raw = HotelGuest.of(d).raw();
            if (!raw.contains("wingDoor") || raw.getLong("wingDoor") != night) {
                raw.putLong("wingDoor", night);
                DreamerState.of(server).markDirty();
                if (p.getRandom().nextInt(100) < NIGHTS) {
                    COMES.put(p.getUuid(), server.getTicks() + 400 + p.getRandom().nextInt(2400));
                }
            }
            Integer at = COMES.get(p.getUuid());
            if (at != null && server.getTicks() >= at && rise(p) != null) {
                COMES.remove(p.getUuid());
            }
        }
    }

    /** Whether the stream is wide enough here for the door to stand in it and somebody to go by. */
    private static BlockPos ground(ServerWorld w, int x, int z) {
        if (!PlaneField.stream(x, z) || !Ground.lies(w, x >> 4, z >> 4)) {
            return null;
        }
        BlockPos top = w.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z));
        if (top.getY() <= w.getBottomY() + 1) {
            return null;
        }
        int past = 0;
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                BlockPos q = top.add(dx, 0, dz);
                boolean floor = !w.getBlockState(q.down()).getCollisionShape(w, q.down()).isEmpty(), free = true;
                for (int y = 0; y < 4; y++) {
                    BlockState st = w.getBlockState(q.up(y));
                    free &= st.getCollisionShape(w, q.up(y)).isEmpty();
                }
                if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) {
                    if (!floor || !free) {
                        return null;
                    }
                } else if (floor && free) {
                    past++;
                }
            }
        }
        // (at least one side of it is open from end to end)
        return past >= 7 ? top : null;
    }

    /** Has it come up out of the stream near this player, before their eyes if it can be; null if there is no place for it. */
    public static RevolvingDoor rise(ServerPlayerEntity p) {
        ServerWorld w = p.getServerWorld();
        List<BlockPos> can = new ArrayList<>();
        Vec3d look = Vec3d.fromPolar(0.0F, p.getYaw());
        for (int r = 7; r <= 18; r++) {
            for (int i = 0; i < 16; i++) {
                double a = Math.PI * 2.0 * i / 16.0;
                BlockPos g = ground(w, (int)Math.floor(p.getX() + Math.cos(a) * r), (int)Math.floor(p.getZ() + Math.sin(a) * r));
                if (g != null && Math.abs(g.getY() - p.getY()) < 8.0) {
                    can.add(g);
                }
            }
        }
        if (can.isEmpty() || !w.getEntitiesByClass(RevolvingDoor.class, p.getBoundingBox().expand(80.0), e -> true).isEmpty()) {
            return null;
        }
        can.sort(java.util.Comparator.comparingDouble(g -> -(g.toCenterPos().subtract(p.getPos()).normalize().dotProduct(look)) + p.getRandom().nextDouble() * 0.4));
        BlockPos at = can.get(0);
        RevolvingDoor e = WingThings.DOOR.create(w);
        if (e == null) {
            return null;
        }
        e.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, p.getYaw() + 180.0F, 0.0F);
        w.spawnEntity(e);
        w.playSound(null, at, WingThings.DOOR_RISES, SoundCategory.AMBIENT, 1.4F, 1.0F);
        return e;
    }

    // ------------------------------------------------------------------------------------------------ what it does

    @Override
    public void tick() {
        super.tick();
        this.since++;
        if (this.getWorld().isClient()) {
            this.turnBefore = this.turn;
            this.upBefore = this.up;
            this.up = Math.max(0.0F, Math.min(1.0F, this.up + (this.state() == SINKS ? -1.0F / DOWN : 1.0F / UP)));
            this.pace += (1.4F - this.pace) * 0.04F;
            this.turn += this.pace;
            if (this.up < 1.0F && this.random.nextInt(2) == 0) {
                double a = this.random.nextDouble() * Math.PI * 2.0;
                this.getWorld().addParticle(ModParticles.DREAM_DUST, this.getX() + Math.cos(a) * 1.5, this.getY() + 0.1, this.getZ() + Math.sin(a) * 1.5, Math.cos(a) * 0.05, 0.05, Math.sin(a) * 0.05);
            }
            return;
        }
        ServerWorld w = (ServerWorld)this.getWorld();
        for (UUID id : new ArrayList<>(this.inside.keySet())) {
            if (this.inside.merge(id, 1, Integer::sum) >= ROUND) {
                this.inside.remove(id);
                ServerPlayerEntity p = w.getServer().getPlayerManager().getPlayer(id);
                if (p != null && p.getWorld() == w && p.squaredDistanceTo(this) < 25.0 && Hotel.throughPlane(p)) {
                    Hotel.grant(p, "wing_door");
                }
            }
        }
        switch (this.state()) {
            case RISES -> {
                if (this.since >= UP) {
                    this.state(TURNS);
                }
            }
            case TURNS -> {
                if (this.since % 34 == 0) {
                    w.playSound(null, this.getX(), this.getY() + 1.5, this.getZ(), WingThings.DOOR_TURNS, SoundCategory.AMBIENT, 0.7F, 1.0F);
                }
                for (ServerPlayerEntity p : w.getPlayers(q -> q.squaredDistanceTo(this) < 400.0)) {
                    if (HotelGuest.written(DreamerState.of(p))) {
                        Hotel.learn(p, "wing_door");
                    }
                }
                if (++this.stood >= STANDS && this.inside.isEmpty()) {
                    this.state(SINKS);
                    w.playSound(null, this.getBlockPos(), WingThings.DOOR_SINKS, SoundCategory.AMBIENT, 1.2F, 1.0F);
                }
            }
            default -> {
                if (this.since >= DOWN) {
                    this.discard();
                }
            }
        }
    }

    /** A hand is laid on one of its wings: it goes round faster, and takes along whoever pushes. */
    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (this.state() != TURNS || hand != Hand.MAIN_HAND) {
            return ActionResult.PASS;
        }
        if (this.getWorld().isClient()) {
            this.pace = 26.0F;
            return ActionResult.SUCCESS;
        }
        if (player instanceof ServerPlayerEntity p && Hotel.enabled(p.getServer()) && SleepManager.isDreaming(p) && Plane.is(p.getWorld()) && HotelGuest.written(DreamerState.of(p)) && Stay.of(p.getUuid()) == null) {
            this.inside.putIfAbsent(p.getUuid(), 0);
            this.getWorld().playSound(null, this.getX(), this.getY() + 1.5, this.getZ(), WingThings.DOOR_TURNS, SoundCategory.AMBIENT, 1.2F, 1.25F);
            this.getWorld().sendEntityStatus(this, (byte)13);
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public void handleStatus(byte status) {
        if (status == 13) {
            this.pace = 26.0F;
        } else {
            super.handleStatus(status);
        }
    }


    @Override
    public boolean canHit() {
        return this.state() == TURNS;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean shouldRender(double distance) {
        return distance < 96.0 * 96.0;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
    }
}
