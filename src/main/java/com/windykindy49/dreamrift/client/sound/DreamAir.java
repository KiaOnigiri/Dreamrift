package com.windykindy49.dreamrift.client.sound;

import com.windykindy49.dreamrift.client.ClientDream;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.entity.NightmareEntity;
import com.windykindy49.dreamrift.entity.TerrorShadowEntity;
import com.windykindy49.dreamrift.entity.WanderingNightmareEntity;
import com.windykindy49.dreamrift.plane.FirstDream;
import com.windykindy49.dreamrift.plane.Maze;
import com.windykindy49.dreamrift.plane.Nest;
import com.windykindy49.dreamrift.plane.NestRun;
import com.windykindy49.dreamrift.plane.Nights;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.plane.PlaneField;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModSounds;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;

/**
 * The air of the places of the mod. Every half a second it is asked where the listener is and what lies near, and the lines of those
 * places come up and go down slowly, one over another. Now and then something is heard that is not there. And where a nightmare is
 * near, the heart is heard, the faster the nearer.
 */
public final class DreamAir {
    /** Others who know of places: the first that answers is believed before anything written here. */
    public static final List<Function<MinecraftClient, Place>> GUESTS = new CopyOnWriteArrayList<>();
    /** Where the fair of this night stands, as the server tells, and how wide it is; null while there is none. */
    public static BlockPos fair;
    public static int fairWide;
    /** How far from the rim of an island its air reaches. */
    private static final double CARRIES = 14.0;

    private static final Map<Place, Line> LINES = new HashMap<>();
    private static Place ground;
    private static Place near;
    private static float closeness;
    private static float flow;
    private static float threat;
    private static int lookIn;
    private static int farIn = 400;
    private static int heartIn;
    private static CompletableFuture<FirstDream.Spot> first;
    private static long firstFor;

    private DreamAir() {
    }

    /** The place the listener is in, or null outside the places of the mod. */
    public static Place ground() {
        return ground;
    }

    /** What lies near and is heard over it, or null. */
    public static Place near() {
        return near;
    }

    public static float closeness() {
        return closeness;
    }

    /** The place whose walls answer now. */
    static Place answering() {
        return near != null && near.echo != null && closeness > 0.6F ? near : ground;
    }

    /** The world is left: everything falls silent at once, with the world. */
    public static void leave() {
        LINES.clear();
        ground = null;
        near = null;
        closeness = 0.0F;
        flow = 0.0F;
        threat = 0.0F;
        fair = null;
        first = null;
        farIn = 400;
        DreamScore.leave();
    }

    public static void tick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.world == null) {
            return;
        }
        if (--lookIn <= 0) {
            lookIn = 10;
            look(client, player);
        }
        float under = near == null ? 0.0F : closeness;
        keep(client, ground, ground == null ? 0.0F : ground.loud * (1.0F - 0.45F * under));
        if (near != null) {
            keep(client, near, near.loud * under);
        }
        if (flow > 0.02F) {
            keep(client, Places.STREAM, Places.STREAM.loud * flow);
        }
        for (Iterator<Map.Entry<Place, Line>> it = LINES.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<Place, Line> e = it.next();
            Line line = e.getValue();
            boolean wanted = e.getKey() == ground || e.getKey() == near || e.getKey() == Places.STREAM && flow > 0.02F;
            if (!wanted && !line.isLeaving()) {
                line.leave(0.010F);
            }
            // (a line that the game would not begin, or has dropped, is begun again when its turn comes)
            if (line.isDone() || line.age > 40 && !client.getSoundManager().isPlaying(line)) {
                it.remove();
            }
        }
        far(client, player);
        heart(client, player);
        DreamScore.tick(client);
        DreamEcho.want(answering());
    }

    private static void keep(MinecraftClient client, Place place, float loud) {
        if (place == null || place.air == null) {
            return;
        }
        Line line = LINES.get(place);
        if (line != null && line.isLeaving()) {
            if (line.getVolume() > 0.2F) {
                return;
            }
            line = null;
        }
        if (line == null) {
            line = new Line(place, place.air, SoundCategory.AMBIENT, true, 0.012F);
            LINES.put(place, line);
            client.getSoundManager().play(line);
        }
        line.want = Math.max(0.012F, loud);
    }

    // ------------------------------------------------------------------------------------------------ where one is

    private static void look(MinecraftClient client, ClientPlayerEntity player) {
        Place was = ground;
        Place now = null;
        near = null;
        closeness = 0.0F;
        flow = 0.0F;
        for (Function<MinecraftClient, Place> guest : GUESTS) {
            now = guest.apply(client);
            if (now != null) {
                break;
            }
        }
        if (now == null) {
            if (ClientDream.gazing) {
                now = Places.GAZE;
            } else if (Plane.is(client.world)) {
                now = plane(client, player);
            } else if (DreamWorld.isDreamWorld(client.world)) {
                now = ClientDream.nightmare ? Places.NIGHTMARE : player.hasStatusEffect(ModEffects.INVERSION) ? Places.INNER : ClientDream.stormy ? Places.DREAM_STORM : Places.DREAM;
            } else if (ClientDream.gloom > 0) {
                now = Places.CRYPT;
            }
        }
        ground = now;
        if (now != was) {
            farIn = 200 + player.getRandom().nextInt(400);
            if (now != null && was != null && now.air != null && now.air == was.air && LINES.containsKey(was) && !LINES.containsKey(now)) {
                LINES.put(now, LINES.remove(was));               // the same air in another place goes on as it went
            }
        }
        threat = 0.0F;
        if (now != null) {
            for (Entity e : client.world.getOtherEntities(player, player.getBoundingBox().expand(22.0),
                e -> e instanceof NightmareEntity n && n.getMode() != NightmareEntity.DOUBLE || e instanceof WanderingNightmareEntity w && !w.isWeak() || e instanceof TerrorShadowEntity)) {
                if (((LivingEntity)e).isAlive()) {
                    threat = Math.max(threat, 1.0F - e.distanceTo(player) / 22.0F);
                }
            }
        }
    }

    private static Place plane(MinecraftClient client, ClientPlayerEntity player) {
        double x = player.getX(), z = player.getZ();
        BlockPos at = player.getBlockPos();
        for (int k = 0; k <= 5; k++) {
            if (client.world.getBlockState(at.down(k)).isOf(ModBlocks.BELLY_WALL)) {
                return Places.BELLY;
            }
        }
        int zone = PlaneField.zone(x, z);
        Nest.Spot nest = zone >= 1 ? Nest.nearest(x, z) : null;
        if (nest != null) {
            if (NestRun.about(nest, x, player.getY(), z)) {
                return Places.DEEP;
            }
            offer(Places.NEST, nest.far(x, z) - Nest.RADIUS, 30.0);
        }
        Place air = zone >= 3 ? Places.SOURCE : zone == 2 ? Places.UPPER : (ClientDream.night & Nights.STORM) != 0 ? Places.PLANE_STORM : Places.PLANE;
        // the streams: loudest over one, and heard some way off
        double off = PlaneField.offCentre(x, z) - PlaneField.width(x, z) * 0.5;
        flow = (float)MathHelper.clamp(1.0 - off / 11.0, 0.0, 1.0) * height(player, PlaneField.level(MathHelper.floor(x), MathHelper.floor(z)));
        if (fair != null) {
            offer(Places.FAIR, Math.sqrt(player.squaredDistanceTo(fair.getX() + 0.5, fair.getY(), fair.getZ() + 0.5)) - fairWide, 34.0);
        }
        if (zone >= 2) {
            // (to find it takes long the first time: it is looked for aside)
            if (first == null || firstFor != PlaneField.salt) {
                firstFor = PlaneField.salt;
                first = CompletableFuture.supplyAsync(FirstDream::spot);
            }
            FirstDream.Spot spot = first.isDone() && !first.isCompletedExceptionally() ? first.join() : null;
            if (spot != null) {
                offer(Places.FIRST, Math.sqrt(spot.island().getSquaredDistance(x, spot.island().getY(), z)) - 14.0, 26.0);
            }
        }
        if (near == null) {
            int r = (int)CARRIES + 2, bx = MathHelper.floor(x), bz = MathHelper.floor(z);
            for (PlaneField.Island island : PlaneField.islands(bx - r, bz - r, bx + r, bz + r)) {
                Place of = switch (island.kind()) {
                    case PlaneField.GROVE -> Places.GROVE;
                    case PlaneField.RUIN, PlaneField.RIDDLE -> Places.RUIN;
                    case PlaneField.LAKE -> Places.LAKE;
                    case PlaneField.READING -> Places.READING;
                    case PlaneField.LIGHTHOUSE -> Places.LIGHTHOUSE;
                    case PlaneField.SHOP -> Places.SHOP;
                    case PlaneField.MAZE -> Places.MAZE;
                    default -> null;
                };
                if (of == null) {
                    continue;
                }
                double dx = x - island.x(), dz = z - island.z(), out = Math.sqrt(dx * dx + dz * dz) - island.reach(dx, dz);
                if (of == Places.MAZE) {
                    out = Maze.at(bx, bz) != null ? -1.0 : Math.max(out, 3.0);
                } else if (of != Places.GROVE && of != Places.LAKE) {
                    out += island.radius() * 0.5;      // a house is heard in the middle of its island, a wood all over it
                }
                offer(of, out, CARRIES);
            }
            if (near != null) {
                closeness *= height(player, PlaneField.level(MathHelper.floor(x), MathHelper.floor(z)));
            }
        }
        return air;
    }

    /** From high above and far below little is heard of what lies on the level of the plane. */
    private static float height(ClientPlayerEntity player, int level) {
        return (float)MathHelper.clamp(1.4 - Math.abs(player.getY() - level) / 24.0, 0.0, 1.0);
    }

    private static void offer(Place place, double out, double carries) {
        float close = (float)MathHelper.clamp(1.0 - out / carries, 0.0, 1.0);
        if (close > closeness && close > 0.03F) {
            near = place;
            closeness = close;
        }
    }

    // ------------------------------------------------------------------------------------------------ what is heard now and then

    private static void far(MinecraftClient client, ClientPlayerEntity player) {
        Place place = near != null && near.far != null && closeness > 0.5F ? near : ground;
        if (place == null || place.far == null || !SoundSettings.far || --farIn > 0) {
            return;
        }
        Random random = player.getRandom();
        farIn = place.farLeast + random.nextInt(Math.max(1, place.farMost - place.farLeast));
        double way = place.behind ? Math.toRadians(player.getYaw() + 180.0F + 90.0F + (random.nextFloat() - 0.5F) * 110.0F) : random.nextDouble() * Math.PI * 2.0;
        double d = place.farFrom + random.nextDouble() * (place.farTo - place.farFrom);
        client.world.playSound(player.getX() + Math.cos(way) * d, player.getEyeY() - 1.0 + random.nextDouble() * 4.0, player.getZ() + Math.sin(way) * d, place.far, SoundCategory.AMBIENT, 2.0F, 0.95F + random.nextFloat() * 0.1F, false);
    }

    private static void heart(MinecraftClient client, ClientPlayerEntity player) {
        if (threat <= 0.05F || !SoundSettings.heart || player.isSpectator()) {
            heartIn = 0;
        } else if (--heartIn <= 0) {
            heartIn = MathHelper.lerp(threat, 27, 11);
            player.playSound(ModSounds.HEART, SoundCategory.AMBIENT, 0.30F + 0.60F * threat, 0.95F + 0.15F * threat);
        }
    }
}
