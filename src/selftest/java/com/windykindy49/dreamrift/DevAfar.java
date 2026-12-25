package com.windykindy49.dreamrift;

import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.entity.SleepingBodyEntity;
import java.util.List;
import java.util.function.BiConsumer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

/**
 * The same passages on a server of its own, with real games joined to it over a real wire: One sleeps, wakes, falls and is struck, and Two stands by the bed and looks on
 * (-Ddreamrift.selftest=afar on the server and on both). What the server does is here; the games take their pictures in {@link DevAfarClient}. Never shipped.
 */
public final class DevAfar {
    public static final Identifier SCENE = new Identifier("dreamrift_test", "afar");

    /** What is done, and how many ticks it is looked at. */
    private record Scene(String name, int lasts, BiConsumer<ServerPlayerEntity, ServerPlayerEntity> act) {
    }

    private static final List<Scene> SCENES = List.of(
        new Scene("0_home", 500, (one, two) -> {
            DevHome.home(one);
            watch(two);
        }),
        new Scene("1_sleep", 260, (one, two) -> DevHome.sleep(one)),
        new Scene("2_wake", 170, (one, two) -> SleepManager.tryWake(one)),
        new Scene("3_sleep", 240, (one, two) -> DevHome.sleep(one)),
        new Scene("4_fall", 150, (one, two) -> {
            BlockPos o = DreamWorld.origin(DreamerState.of(one).plot);
            one.teleport(one.getServerWorld(), o.getX() + 13.5, 76.0, o.getZ() + 11.5, -35.0F, 24.0F);
        }),
        new Scene("5_sleep", 240, (one, two) -> DevHome.sleep(one)),
        // (who tears at the edge does so for half a minute, and meanwhile the ground is laid)
        new Scene("5_tears", 180, (one, two) -> com.windykindy49.dreamrift.plane.Plane.ahead(one, DreamerState.of(one), false)),
        new Scene("6_rift", 170, (one, two) -> com.windykindy49.dreamrift.plane.Plane.enter(one, DreamerState.of(one))),
        // Two strikes the body that lies in the bed, as any onlooker might
        new Scene("7_struck", 120, (one, two) -> {
            SleepingBodyEntity body = SleepManager.body(one.getUuid());
            Dreamrift.LOG.info("AFAR the body of One: " + body + (body == null ? "" : " at " + body.getPos()));
            if (body != null) {
                two.attack(body);
            }
        }),
        // and then they sleep side by side
        new Scene("8_both", 300, (one, two) -> {
            two.changeGameMode(GameMode.SURVIVAL);
            DevHome.sleep(one);
            SleepManager.fallAsleep(two, false);
        }),
        new Scene("9_wake", 170, (one, two) -> {
            SleepManager.tryWake(one);
            SleepManager.tryWake(two);
        }));

    private static int at = -1, ticks, waited;

    private DevAfar() {
    }

    private static void watch(ServerPlayerEntity two) {
        two.changeGameMode(GameMode.CREATIVE);
        two.teleport(two.getServer().getOverworld(), DevHome.HOME.getX() + 1.9, DevHome.HOME.getY() + 0.1, DevHome.HOME.getZ() + 1.9, 135.0F, 38.0F);
    }

    private static ServerPlayerEntity named(MinecraftServer server, String name) {
        return server.getPlayerManager().getPlayer(name);
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (!server.isDedicated()) {
                return;
            }
            ServerPlayerEntity one = named(server, "One"), two = named(server, "Two");
            if (at < 0 && (one == null || two == null || ++waited < 60)) {
                return;
            }
            if (at >= SCENES.size()) {
                return;
            }
            if (one == null || two == null) {
                Dreamrift.LOG.info("AFAR somebody has left");
                server.stop(false);
                return;
            }
            if (at < 0 || ticks >= SCENES.get(at).lasts) {
                at++;
                ticks = 0;
                boolean end = at >= SCENES.size();
                Dreamrift.LOG.info("AFAR " + (end ? "DONE" : "view " + SCENES.get(at).name));
                for (ServerPlayerEntity p : List.of(one, two)) {
                    PacketByteBuf buf = PacketByteBufs.create();
                    buf.writeString(end ? "" : SCENES.get(at).name);
                    ServerPlayNetworking.send(p, SCENE, buf);
                }
                if (end) {
                    at = Integer.MAX_VALUE - 1;
                    return;
                }
                try {
                    SCENES.get(at).act.accept(one, two);
                } catch (RuntimeException e) {
                    Dreamrift.LOG.error("AFAR " + SCENES.get(at).name + " threw", e);
                }
                return;
            }
            if (ticks++ % 20 == 0 && at < SCENES.size()) {
                Dreamrift.LOG.info(String.format(java.util.Locale.ROOT, "AFAR %s %d: One asleep %s dreaming %s in %s at %.1f %.1f %.1f ; Two asleep %s in %s", SCENES.get(at).name, ticks, SleepManager.isAsleep(one), SleepManager.isDreaming(one),
                    one.getWorld().getRegistryKey().getValue().getPath(), one.getX(), one.getY(), one.getZ(), SleepManager.isAsleep(two), two.getWorld().getRegistryKey().getValue().getPath()));
            }
        });
    }
}
