package com.windykindy49.dreamrift;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.entity.DreamEaterEntity;
import com.windykindy49.dreamrift.entity.RiftEntity;
import com.windykindy49.dreamrift.entity.WanderingNightmareEntity;
import com.windykindy49.dreamrift.plane.Nest;
import com.windykindy49.dreamrift.plane.NestRun;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.plane.PlaneField;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.DoubleFunction;
import java.util.function.IntConsumer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

/** The two great ones filmed where they live: scenes of {@link DevSeam} (-Ddreamrift.seam.greats=1), each with a way for the eye and with what is done in every tick of it. Never shipped. */
final class DevGreats {
    /** Where the eye is and what it looks at when so much of the scene has gone by, 0 to 1; and what happens at each tick, on the server. */
    private record Shot(DoubleFunction<Vec3d> eye, DoubleFunction<Vec3d> at, IntConsumer each) {
    }

    private static final Map<String, Shot> SHOTS = new HashMap<>();
    private static final Map<String, Integer> LONG = new HashMap<>();
    private static volatile Shot now;
    private static volatile int tick, seen;
    private static volatile NestRun run;
    private static volatile Vec3d middle = Vec3d.ZERO, out = new Vec3d(1.0, 0.0, 0.0), side = new Vec3d(0.0, 0.0, 1.0);
    private static volatile List<Vec3d> way = List.of();
    private static volatile WanderingNightmareEntity beast;
    private static volatile Vec3d shelf = Vec3d.ZERO;

    private DevGreats() {
    }

    /** A spot of the round floor: so far along from its middle (less is nearer to the hall), so far across, so high. */
    private static Vec3d spot(double along, double across, double up) {
        return middle.add(out.multiply(along)).add(side.multiply(across)).add(0.0, up, 0.0);
    }

    private static double ease(double u) {
        u = MathHelper.clamp(u, 0.0, 1.0);
        return u * u * (3.0 - 2.0 * u);
    }

    private static Vec3d mix(Vec3d a, Vec3d b, double u) {
        return a.lerp(b, u);
    }

    private static void shot(String name, int lasts, DoubleFunction<Vec3d> eye, DoubleFunction<Vec3d> at, IntConsumer each) {
        SHOTS.put(name, new Shot(eye, at, each));
        LONG.put(name, lasts);
        DevSeam.add(name, lasts, true, v -> {
            tick = 0;
            seen = 0;
            now = SHOTS.get(name);
        });
    }

    private static void put(Entity e, Vec3d at, float yaw) {
        e.setPosition(at);
        e.setYaw(yaw);
        e.setBodyYaw(yaw);
        e.setHeadYaw(yaw);
    }

    private static float yaw(Vec3d from, Vec3d to) {
        return (float)(MathHelper.atan2(to.z - from.z, to.x - from.x) * 180.0 / Math.PI) - 90.0F;
    }

    private static Vec3d on(double far) {
        List<Vec3d> w = way;
        double k = MathHelper.clamp(far, 0.0, w.size() - 1.001);
        return w.isEmpty() ? Vec3d.ZERO : w.get((int)k).lerp(w.get((int)k + 1), k - (int)k);
    }

    private static RiftEntity maw(ServerPlayerEntity v) {
        return v.getServerWorld().getEntitiesByClass(RiftEntity.class, v.getBoundingBox().expand(30.0), r -> r.getKind() == RiftEntity.MAW).stream().findFirst().orElse(null);
    }

    static void scenes() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            // (never ahead of the one who looks, however slowly the pictures are drawn)
            for (Shot s = now; s != null && tick <= seen; tick++) {
                s.each.accept(tick);
            }
        });
        DevSeam.add("0_rest", 60, false, v -> {
            NestRun.still = true;
            NestRun.WAKES_AT = 100000;
            Dreamer d = DreamerState.of(v);
            d.awakened = true;
            d.rank = Dreamer.RANK_WALKER;
            v.getServerWorld().setTimeOfDay(15000L);
            v.changeGameMode(GameMode.SURVIVAL);
            SleepManager.fallAsleep(v, false);
        });
        DevSeam.add("0_plane", 60, v -> Plane.enter(v, DreamerState.of(v)), v -> Plane.is(v.getWorld()));
        DevSeam.add("0_nest", 20, v -> {
            Nest.Spot nest = Nest.spot(0);
            v.changeGameMode(GameMode.CREATIVE);
            fly(v);
            Dreamer d = DreamerState.of(v);
            NbtCompound n = d.memory.getCompound(Nest.KEY);
            n.putBoolean("open", true);
            d.memory.put(Nest.KEY, n);
            Vec3d back = nest.back();
            v.teleport(Plane.world(v.getServer()), back.x, back.y, back.z, 0.0F, 0.0F);
        }, v -> maw(v) != null);
        DevSeam.add("0_maw", 160, v -> {
            ServerWorld plane = Plane.world(v.getServer());
            RiftEntity maw = maw(v);
            if (maw != null) {
                Nest.step(v, maw);
            }
            run = NestRun.of(v.getUuid());
            Dreamrift.LOG.info("GREATS in the nest: " + run + ", maw " + maw);
            middle = run.middle();
            out = run.spotAt(1, 0, 0).subtract(run.spotAt(0, 0, 0));
            side = run.spotAt(0, 1, 0).subtract(run.spotAt(0, 0, 0));
            fly(v);
            Vec3d at = spot(-17.0, 7.0, 6.0);
            v.teleport(plane, at.x, at.y, at.z, yaw(at, middle), 15.0F);
        }, v -> run != null && run.eater() != null);
        // it sleeps, and one comes nearer
        shot("1_asleep", 90, u -> mix(spot(-17.0, 8.5, 5.4), spot(-9.6, 5.6, 1.6), ease(u)), u -> mix(spot(-1.0, 0.0, 1.6), spot(-3.0, 0.4, 1.4), ease(u)), t -> { });
        // it wakes, and roars
        shot("2_wakes", 90, u -> mix(spot(-9.4, -4.6, 0.8), spot(-8.2, -3.2, 1.0), ease(u)).add(shake(u, 0.16, 0.62)), u -> mix(spot(-2.6, 0.0, 1.9), spot(-2.8, 0.0, 2.5), ease(u * 2.0)).add(shake(u + 5.0, 5.16, 5.62)), t -> {
            DreamEaterEntity e = run.eater();
            if (t == 0) {
                run.wake(e.getServer());
                put(e, middle, yaw(middle, spot(-8.0, -3.0, 0.0)));
            }
            if (t == 14) {
                e.jaw(1.0F);
            }
            if (t == 52) {
                e.jaw(0.0F);
            }
        });
        // it goes round its floor
        shot("3_walks", 130, u -> mix(spot(-10.5, 7.5, 2.4), spot(-11.0, -4.0, 3.2), ease(u)), u -> walk(u).add(0.0, 1.9, 0.0), t -> {
            double u = t / 130.0;
            DreamEaterEntity e = run.eater();
            put(e, walk(u), yaw(walk(u), walk(u + 0.04)));
            if (t % 14 == 0) {
                e.playSound(ModSounds.EATER_STEP, 1.2F, 1.0F);
            }
        });
        // it swallows whoever looks on
        shot("4_swallows", 64, u -> mix(spot(-9.5, 0.0, 1.5), spot(u < 0.45 ? -8.3 : -8.3 + 5.4 * ease((u - 0.45) / 0.42), 0.0, 1.6), Math.min(1.0, u * 2.2)), u -> spot(1.5, 0.0, 1.9 - 0.5 * ease((u - 0.4) / 0.4)), t -> {
            DreamEaterEntity e = run.eater();
            if (t == 0) {
                put(e, middle, yaw(middle, spot(-9.0, 0.0, 0.0)));
            }
            if (t == 5) {
                e.playSound(ModSounds.EATER_INHALES, 2.0F, 1.0F);
                e.jaw(1.0F);
            }
            if (t == 50) {
                e.jaw(0.0F);
                e.playSound(ModSounds.EATER_SWALLOWS, 2.0F, 1.0F);
            }
        });
        // a seed of nightmare has stunned it: the moon is out
        shot("5_stunned", 70, u -> mix(spot(-7.5, 5.8, 3.4), spot(-7.8, -1.0, 3.0), ease(u)), u -> spot(-2.6, 0.0, 1.9), t -> {
            DreamEaterEntity e = run.eater();
            if (t == 0) {
                put(e, middle, yaw(middle, spot(-9.0, 0.0, 0.0)));
                e.stun(100000);
            }
        });
        // ---- the Great Nightmare, on a stream
        DevSeam.add("6_stream", 200, false, v -> {
            now = null;
            ServerWorld plane = Plane.world(v.getServer());
            SleepManager.wake(v, SleepManager.Wake.WOKEN, 0.0F, null);
            NestRun.reset();
            v.changeGameMode(GameMode.CREATIVE);
            // where the stream runs straight for a while, and nothing stands on it
            for (int k = 0; k < 400 && way.isEmpty(); k++) {
                BlockPos from = PlaneField.nearestWay(420 + k * 37, -260 + k * 23, 200);
                List<Vec3d> w = from == null ? List.of() : along(from);
                if (w.size() > 44 && w.get(0).distanceTo(w.get(43)) > 40.0) {
                    way = w;
                }
            }
            Vec3d by = on(20.0).add(0.0, 3.0, 0.0);
            v.teleport(plane, by.x + 4.0, by.y, by.z, 0.0F, 20.0F);
            fly(v);
            Dreamrift.LOG.info("GREATS the stream: " + way.size() + " from " + on(0.0) + " to " + on(43.0));
        });
        DevSeam.add("6_beast", 60, false, v -> {
            ServerWorld plane = Plane.world(v.getServer());
            for (Entity e : plane.getEntitiesByClass(Entity.class, new net.minecraft.util.math.Box(BlockPos.ofFloored(on(20.0))).expand(60.0), e -> !(e instanceof ServerPlayerEntity))) {
                e.discard();
            }
            WanderingNightmareEntity b = ModEntities.WANDERING_NIGHTMARE.create(plane);
            put(b, on(4.0), yaw(on(4.0), on(6.0)));
            b.enlarge(300.0F);
            b.setAiDisabled(true);
            b.setPersistent();
            b.setInvulnerable(true);
            plane.spawnEntity(b);
            beast = b;
        });
        // it comes along the stream
        shot("6_comes", 120, u -> on(27.0).add(across(27.0).multiply(2.6)).add(0.0, 1.0 + 0.5 * u, 0.0), u -> mix(goes(u).add(0.0, 2.0, 0.0), goes(u + 0.12).add(0.0, 2.2, 0.0), 0.7), t -> {
            double u = Math.min(1.0, t / 120.0);
            put(beast, goes(u), yaw(goes(u), goes(u + 0.05)));
            if (t % 9 == 0) {
                beast.playSound(ModSounds.GREAT_STEP, 1.0F, 0.95F + 0.1F * (t % 3));
            }
            if (t == 20) {
                beast.playSound(ModSounds.GREAT_AMBIENT, 2.0F, 1.0F);
            }
        });
        // and strikes
        shot("7_strikes", 60, u -> on(27.6).add(across(27.0).multiply(1.5)).add(0.0, 1.7, 0.0), u -> goes(1.12).add(0.0, 2.1 + 0.5 * ease(u * 2.0), 0.0), t -> {
            if (t == 0) {
                put(beast, goes(1.0), yaw(goes(1.0), on(27.6)));
            }
            if (t == 10) {
                beast.playSound(ModSounds.GREAT_ROAR, 2.5F, 1.0F);
            }
            if (t == 14 || t == 34) {
                beast.swingHand(net.minecraft.util.Hand.MAIN_HAND, true);
            }
        });
        // ---- the two trophies side by side
        DevSeam.add("8_shelf", 40, false, v -> {
            now = null;
            ServerWorld plane = Plane.world(v.getServer());
            beast.discard();
            BlockPos at = BlockPos.ofFloored(on(30.0)).up();
            Direction face = Direction.getFacing(v.getX() - at.getX(), 0.0, v.getZ() - at.getZ());
            Direction right = face.rotateYClockwise();
            for (int k = 0; k < 2; k++) {
                BlockPos p = at.offset(right, k);
                plane.setBlockState(p, ModBlocks.SLEEP_PLANKS.getDefaultState());
                plane.setBlockState(p.up(), (k == 0 ? ModBlocks.TERROR_TROPHY : ModBlocks.EATER_TROPHY).getDefaultState().with(HorizontalFacingBlock.FACING, face));
            }
            shelf = Vec3d.ofCenter(at.up()).add(Vec3d.of(right.getVector()).multiply(0.5));
            side = Vec3d.of(right.getVector());
            out = Vec3d.of(face.getVector());
        });
        shot("8_trophies", 90, u -> shelf.add(out.multiply(2.3 * Math.cos((u - 0.5) * 1.5))).add(side.multiply(2.3 * Math.sin((u - 0.5) * 1.5))).add(0.0, 0.75, 0.0), u -> shelf.add(0.0, 0.05, 0.0), t -> { });
    }

    /** Its walk over the floor, in a bow about the middle. */
    private static Vec3d walk(double u) {
        double a = -0.95 + 1.9 * u;
        return spot(-1.0 + 5.4 * Math.cos(a * 1.25) - 3.6, 6.0 * Math.sin(a), 0.0);
    }

    private static Vec3d goes(double u) {
        return on(4.0 + 16.0 * u);
    }

    private static Vec3d across(double far) {
        Vec3d d = on(far + 1.0).subtract(on(far - 1.0)).multiply(1.0, 0.0, 1.0).normalize();
        return new Vec3d(-d.z, 0.0, d.x);
    }

    private static Vec3d shake(double u, double from, double to) {
        double k = u > from && u < to ? Math.sin((u - from) / (to - from) * Math.PI) * 0.045 : 0.0;
        return new Vec3d(Math.sin(u * 610.0) * k, Math.sin(u * 737.0 + 1.0) * k, Math.sin(u * 523.0 + 2.0) * k);
    }

    /** The middle line of a stream from here down it, a block at a time, on top of it. */
    private static List<Vec3d> along(BlockPos from) {
        List<Vec3d> w = new ArrayList<>();
        double[] c = PlaneField.centre(from.getX() + 0.5, from.getZ() + 0.5);
        for (int k = 0; k < 48 && c != null; k++) {
            int bx = MathHelper.floor(c[0]), bz = MathHelper.floor(c[1]);
            if (!PlaneField.stream(bx, bz) || PlaneField.width(c[0], c[1]) < 4.0 || !PlaneField.islands(bx - 9, bz - 9, bx + 9, bz + 9).isEmpty()) {
                return List.of();
            }
            w.add(new Vec3d(c[0], PlaneField.level(bx, bz) + 1.0, c[1]));
            Vec3d f = PlaneField.flow(c[0], c[1]);
            if (f.lengthSquared() < 1.0E-6) {
                return List.of();
            }
            f = f.normalize();
            c = PlaneField.centre(c[0] + f.x, c[1] + f.z);
        }
        return w;
    }

    private static void fly(ServerPlayerEntity v) {
        if (SleepManager.isDreaming(v)) {
            DreamerState.of(v).freeFlight = true;
        }
        v.getAbilities().allowFlying = true;
        v.getAbilities().flying = true;
        v.sendAbilitiesUpdate();
    }

    /** The eye is set where it is to be at the end of this tick: the game goes there evenly from where it was. */
    static void camera(String scene, int ticks) {
        Shot s = SHOTS.get(scene);
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity p = client.player;
        client.options.hudHidden = s != null;
        if (s == null || p == null) {
            return;
        }
        seen = ticks;
        double u = (double)ticks / LONG.get(scene);
        Vec3d eye = s.eye.apply(u), at = s.at.apply(u), d = at.subtract(eye);
        float yaw = yaw(eye, at), pitch = (float)(-MathHelper.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z)) * 180.0 / Math.PI);
        p.getAbilities().flying = true;
        p.setVelocity(Vec3d.ZERO);
        p.setPosition(eye.x, eye.y - p.getStandingEyeHeight(), eye.z);
        p.setYaw(p.getYaw() + MathHelper.wrapDegrees(yaw - p.getYaw()));
        p.setPitch(pitch);
        if (ticks <= 1) {
            p.resetPosition();
            p.prevYaw = p.getYaw();
            p.prevPitch = p.getPitch();
        }
    }
}
