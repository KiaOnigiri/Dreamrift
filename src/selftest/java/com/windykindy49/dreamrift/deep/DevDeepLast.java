package com.windykindy49.dreamrift.deep;

import com.windykindy49.dreamrift.deep.entity.InsomniaEntity;
import com.windykindy49.dreamrift.deep.entity.StatueEntity;
import com.windykindy49.dreamrift.deep.entity.TrainEntity;
import com.windykindy49.dreamrift.deep.net.DeepNet;
import com.windykindy49.dreamrift.deep.vigil.Dawns;
import com.windykindy49.dreamrift.deep.vigil.Frame;
import com.windykindy49.dreamrift.deep.vigil.Lullaby;
import com.windykindy49.dreamrift.deep.vigil.Names;
import com.windykindy49.dreamrift.deep.vigil.Vigil;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** What the picture script can do in the last two layers: the plain, the statues and their train, the face, the sleepless one in any of her states, his hand, the tin. */
final class DevDeepLast {
    private DevDeepLast() {
    }

    /** Held so from tick to tick, or -1: her state, how far the lid is up, and since when. */
    private static int holds = -1;
    private static float open = -1.0F;

    static void tick(net.minecraft.server.MinecraftServer server) {
        if (holds < 0 && open < 0.0F) {
            return;
        }
        ServerWorld deep = Deep.world(server);
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            Vigil v = p.getWorld() == deep ? Vigil.of(Ocean.of(p)) : null;
            if (v != null && open >= 0.0F) {
                v.open(open);
            }
            if (v != null && holds >= 0 && v.state() != holds) {
                v.does(holds);
            }
        }
    }

    /** One stands there and looks at that. */
    private static void stands(ServerPlayerEntity p, Vec3d at, Vec3d to) {
        Vec3d d = to.subtract(at);
        float yaw = (float)(MathHelper.atan2(d.z, d.x) * 180.0 / Math.PI) - 90.0F, pitch = (float)-(MathHelper.atan2(d.y, d.horizontalLength()) * 180.0 / Math.PI);
        p.stopRiding();
        p.teleport(Deep.world(p.getServer()), at.x, at.y - 1.62, at.z, yaw, pitch);
        p.getAbilities().flying = p.getAbilities().allowFlying;
        p.sendAbilitiesUpdate();
        Memory.sync(p);
    }

    private static double d(String s) {
        return Double.parseDouble(s);
    }

    /** Whoever it is, from so far, from this side (0 before their face, 90 to their left), from so much higher. */
    private static void before(ServerPlayerEntity p, Entity e, Vec3d middle, String far, String side, String up) {
        double a = Math.toRadians(e.getYaw() + d(side)), f = d(far);
        stands(p, middle.add(-Math.sin(a) * f, d(up), Math.cos(a) * f), middle);
    }

    private static <T extends Entity> List<T> all(ServerPlayerEntity p, Class<T> kind) {
        return p.getServerWorld().getEntitiesByClass(kind, new Box(p.getPos(), p.getPos()).expand(220.0), e -> !e.isRemoved());
    }

    /** The houses of the Street, out of the boxes they stand in: {where the left corner is, how wide, where the front is, which side of the road, how deep}. */
    static List<int[]> houses(Ocean o) {
        List<int[]> all = new java.util.ArrayList<>();
        for (DeepBuild.Piece b : o.pieces()) {
            if (b.name().equals("house")) {
                int x0 = b.x0() + 1, w = b.x1() - x0, mid = DeepField.street(x0 + w / 2), side = b.z0() + 3 - mid == 7 ? 1 : -1;
                all.add(new int[]{x0, w, mid + side * 7, side, b.z1() - b.z0() - 4});
            }
        }
        return all;
    }

    private static int state(String name) {
        return List.of("sits", "holds", "rises", "flies", "gust", "dust", "gaze", "thinks", "lands", "dreams", "startled", "last", "folds", "comes").indexOf(name);
    }

    /** False if there is no such word. */
    static boolean act(MinecraftClient client, String[] a, String whole) {
        switch (a[0]) {
            // at x y z  x y z : the eyes there, looking at that; told from the chain
            case "at" -> DevDeepShots.server(client, (s, p) -> {
                double x = Ocean.of(p).x(), z = Ocean.of(p).z();
                stands(p, new Vec3d(x + d(a[1]), d(a[2]), z + d(a[3])), new Vec3d(x + d(a[4]), d(a[5]), z + d(a[6])));
            });
            // houses : all of the Street, by number; house <number> <far> <aside> <up> <u> <y> : before its front, so far out in the road and so far aside of its middle, looking at that part of the front
            case "houses" -> DevDeepShots.server(client, (s, p) -> {
                List<int[]> all = houses(Ocean.of(p));
                for (int i = 0; i < all.size(); i++) {
                    int[] h = all.get(i);
                    DevDeepShots.say("house " + i + ": x " + h[0] + ", wide " + h[1] + ", front " + h[2] + ", side " + h[3] + ", deep " + h[4]);
                }
            });
            case "house" -> DevDeepShots.server(client, (s, p) -> {
                Ocean o = Ocean.of(p);
                int[] h = houses(o).get(Integer.parseInt(a[1]));
                double mid = h[0] + h[1] / 2.0, g = DeepField.GROUND[1] + 1.0;
                stands(p, new Vec3d(o.x() + mid + d(a[3]), g + d(a[4]), o.z() + h[2] + 0.5 - h[3] * d(a[2])), new Vec3d(o.x() + mid + d(a[5]), g + d(a[6]), o.z() + h[2] + 0.5));
            });
            // within <number> <u> <v> <y> <u> <v> <y> : inside of a house, the eyes there, looking there; told from its front and its left corner
            case "within" -> DevDeepShots.server(client, (s, p) -> {
                Ocean o = Ocean.of(p);
                int[] h = houses(o).get(Integer.parseInt(a[1]));
                double g = DeepField.GROUND[1] + 1.0;
                stands(p, new Vec3d(o.x() + h[0] + d(a[2]), g + d(a[4]), o.z() + h[2] + 0.5 + h[3] * d(a[3])), new Vec3d(o.x() + h[0] + d(a[5]), g + d(a[7]), o.z() + h[2] + 0.5 + h[3] * d(a[6])));
            });
            // face <frame> u v h  u v h : the same on the face of the one who sleeps
            case "onface" -> DevDeepShots.server(client, (s, p) -> {
                int f = Integer.parseInt(a[1]);
                stands(p, Frame.spot(Ocean.of(p), f, d(a[2]), d(a[3]), d(a[4])), Frame.spot(Ocean.of(p), f, d(a[5]), d(a[6]), d(a[7])));
            });
            // statue <who> <far> <side> <up>
            case "statue" -> DevDeepShots.server(client, (s, p) -> all(p, StatueEntity.class).stream().filter(e -> e.who() == Integer.parseInt(a[1])).findFirst().ifPresentOrElse(e -> before(p, e, e.getPos().add(0.0, 1.1, 0.0), a[2], a[3], a[4]), () -> DevDeepShots.say("not there")));
            case "train" -> DevDeepShots.server(client, (s, p) -> {
                if (a[1].equals("go")) {
                    all(p, TrainEntity.class).forEach(t -> t.leaves(Integer.parseInt(a[2])));
                } else {
                    all(p, TrainEntity.class).stream().findFirst().ifPresent(e -> before(p, e, e.getPos().add(0.0, 1.8, 0.0), a[1], a[2], a[3]));
                }
            });
            // post <bits> : who has their letter already
            case "post" -> DevDeepShots.server(client, (s, p) -> {
                Ocean.of(p).post = Integer.parseInt(a[1]);
                Ocean.of(p).gone = false;
                all(p, StatueEntity.class).forEach(Entity::discard);
                all(p, TrainEntity.class).forEach(Entity::discard);
            });
            case "letters" -> DevDeepShots.server(client, (s, p) -> {
                for (int i = 0; i < 5; i++) {
                    p.getInventory().insertStack(Post.letter(i));
                }
                p.getInventory().insertStack(Post.own(p));
            });
            case "handover" -> DevDeepShots.server(client, (s, p) -> all(p, StatueEntity.class).stream().filter(e -> e.who() == Integer.parseInt(a[1])).findFirst().ifPresent(e -> Post.give(p, e, Post.letter(Integer.parseInt(a[1])))));
            // moth <far> <side> <up> : told from which way she looks
            case "moth" -> DevDeepShots.server(client, (s, p) -> all(p, InsomniaEntity.class).stream().findFirst().ifPresentOrElse(e -> {
                org.joml.Vector3f front = e.turned().transform(new org.joml.Vector3f(0.0F, 0.0F, -1.0F)), up = e.turned().transform(new org.joml.Vector3f(0.0F, 1.0F, 0.0F));
                org.joml.Vector3f way = new org.joml.Quaternionf().rotateAxis((float)Math.toRadians(d(a[2])), up).transform(new org.joml.Vector3f(front));
                Vec3d m = e.middle();
                stands(p, m.add(way.x * d(a[1]) + up.x * d(a[3]), way.y * d(a[1]) + up.y * d(a[3]), way.z * d(a[1]) + up.z * d(a[3])), m);
            }, () -> DevDeepShots.say("she is not there")));
            // vigil begin | state <name> | hold <name> | attack <name> | lid <0..100> | keep <0..100> | eyes <so many open> | free | end
            case "vigil" -> DevDeepShots.server(client, (s, p) -> {
                ServerWorld deep = Deep.world(s);
                Ocean o = Ocean.of(p);
                Vigil v = Vigil.of(o);
                switch (a[1]) {
                    case "begin" -> all(p, InsomniaEntity.class).stream().findFirst().ifPresent(e -> Vigil.struck(deep, e, p, 1.0F));
                    case "state" -> v.does(state(a[2]));
                    case "hold" -> holds = state(a[2]);
                    case "attack" -> {
                        holds = -1;
                        v.attack(deep, p, state(a[2]));
                    }
                    case "lid" -> v.open(Float.parseFloat(a[2]));
                    case "keep" -> open = Float.parseFloat(a[2]);
                    case "eyes" -> v.shuts(deep, v.awake() - Integer.parseInt(a[2]));
                    case "free" -> {
                        holds = -1;
                        open = -1.0F;
                    }
                    case "calm" -> o.calm = a[2].equals("on");
                    case "say" -> DevDeepShots.say("vigil: " + (v == null ? "none" : "state " + v.state() + " frame " + v.frame() + " open " + v.open() + " awake " + v.awake() + " at " + v.she().middle().subtract(o.x(), 0.0, o.z())));
                    default -> DevDeepShots.say("no such thing: " + whole);
                }
            });
            // bell <frame> <which of the seven> <far> : before one of the bells of the lullaby
            case "lullaby" -> DevDeepShots.server(client, (s, p) -> {
                int f = Integer.parseInt(a[1]);
                Vec3d b = Vec3d.ofCenter(Lullaby.at(Ocean.of(p), f, Integer.parseInt(a[2])));
                Vec3d out = Frame.way(f, 0.35, 0.8, 0.55).multiply(d(a[3]));
                stands(p, b.add(out), b);
            });
            case "kept" -> DevDeepShots.server(client, (s, p) -> {
                List<ItemStack> among = new java.util.ArrayList<>(List.of(new ItemStack(DeepThings.PEARL, 3), new ItemStack(DeepThings.SCRAP, 14), new ItemStack(DeepThings.BRASS, 6), new ItemStack(DeepThings.LETTER), new ItemStack(DeepThings.DRIFT_ITEM, 9)));
                while (among.size() > Integer.parseInt(a[1])) {
                    among.remove(among.size() - 1);
                }
                DeepNet.kept(p, among);
            });
            case "tin" -> DevDeepShots.server(client, (s, p) -> DeepNet.tin(p));
            case "warm" -> DevDeepShots.server(client, (s, p) -> Dawns.blows(s));
            case "falter" -> DevDeepShots.server(client, (s, p) -> Dawns.falter(s));
            case "truename" -> DevDeepShots.server(client, (s, p) -> com.windykindy49.dreamrift.deep.wakeful.DevDeep8.names(p));
            // palm : what is in one's hand is laid into his; hand <far> <up> : before it
            case "palm" -> DevDeepShots.server(client, (s, p) -> DevDeepShots.say("laid: " + Names.lays(p, Hand.MAIN_HAND, Ocean.of(p), Vec3d.ofBottomCenter(Names.hollow(Ocean.of(p))))));
            case "hollow" -> DevDeepShots.server(client, (s, p) -> {
                BlockPos h = Names.hollow(Ocean.of(p));
                stands(p, Vec3d.ofCenter(h).add(d(a[1]), d(a[2]), d(a[3])), Vec3d.ofCenter(h));
            });
            default -> {
                return false;
            }
        }
        return true;
    }
}
