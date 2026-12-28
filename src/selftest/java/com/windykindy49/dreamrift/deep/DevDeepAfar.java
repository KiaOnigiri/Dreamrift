package com.windykindy49.dreamrift.deep;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.deep.entity.InsomniaEntity;
import com.windykindy49.dreamrift.deep.entity.StatueEntity;
import com.windykindy49.dreamrift.deep.net.DeepNet;
import com.windykindy49.dreamrift.deep.vigil.Dawns;
import com.windykindy49.dreamrift.deep.vigil.Frame;
import com.windykindy49.dreamrift.deep.vigil.Vigil;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** What the tour with two real games does in the last two layers: the letters and the train, the sleepless one in all her places, and every word of the server's that only a client reads. Never shipped. */
public final class DevDeepAfar {
    private DevDeepAfar() {
    }

    private static <T extends Entity> List<T> all(ServerPlayerEntity p, Class<T> kind) {
        return p.getServerWorld().getEntitiesByClass(kind, new Box(p.getPos(), p.getPos()).expand(150.0), e -> !e.isRemoved());
    }

    /** The ground there is asked for, and not waited for with the whole game standing still: true when it lies there. */
    private static boolean lies(ServerPlayerEntity p, Vec3d to) {
        ServerWorld deep = Deep.world(p.getServer());
        net.minecraft.util.math.BlockPos at = net.minecraft.util.math.BlockPos.ofFloored(to);
        net.minecraft.util.math.ChunkPos c = new net.minecraft.util.math.ChunkPos(at);
        deep.getChunkManager().addTicket(net.minecraft.server.world.ChunkTicketType.PORTAL, c, 4, at);
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                if (deep.getChunkManager().getWorldChunk(c.x + x, c.z + z) == null) {
                    return false;
                }
            }
        }
        return true;
    }

    private static Vec3d halt(Ocean o) {
        return new Vec3d(o.x() + 2.5, White.TOP + 3, o.z() + 24.5);
    }

    private static Vec3d face(Ocean o) {
        return Frame.spot(o, Frame.FACE, Frame.U + 2.0, Frame.V + 8.0, Frame.TOP + 9.0);
    }

    public static boolean haltLies(ServerPlayerEntity p) {
        return lies(p, halt(Ocean.of(p)));
    }

    public static boolean faceLies(ServerPlayerEntity p) {
        return lies(p, face(Ocean.of(p)));
    }

    private static void go(ServerPlayerEntity p, Vec3d to) {
        ServerWorld deep = Deep.world(p.getServer());
        p.stopRiding();
        p.teleport(deep, to.x, to.y, to.z, p.getYaw(), 20.0F);
        Diver.of(p).memory = Diver.of(p).most();
        p.setHealth(p.getMaxHealth());
    }

    /** On the plain, by the halt: those who wait stand about. */
    public static void halt(ServerPlayerEntity p) {
        Ocean o = Ocean.of(p);
        o.post = 0;
        o.gone = false;
        go(p, halt(o));
    }

    public static boolean wait(ServerPlayerEntity p) {
        return all(p, StatueEntity.class).size() >= 5;
    }

    /** Everybody has what was written to them, and one reads what one has written to oneself. */
    public static void letters(ServerPlayerEntity p) {
        for (StatueEntity s : all(p, StatueEntity.class)) {
            if (s.who() < Post.SELF) {
                Post.give(p, s, Post.letter(s.who()));
            }
        }
        ItemStack own = Post.own(p);
        p.setStackInHand(Hand.MAIN_HAND, own);
        own.use(p.getWorld(), p, Hand.MAIN_HAND);
    }

    public static boolean gone(ServerPlayerEntity p) {
        return Ocean.of(p).gone;
    }

    /** By the lid of the one who sleeps, with a light in one's hand. */
    public static void face(ServerPlayerEntity p) {
        Ocean.of(p).calm = false;
        go(p, face(Ocean.of(p)));
        p.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.LANTERN));
    }

    public static boolean there(ServerPlayerEntity p) {
        return !all(p, InsomniaEntity.class).isEmpty();
    }

    public static void begins(ServerPlayerEntity p) {
        all(p, InsomniaEntity.class).stream().findFirst().ifPresent(e -> Vigil.struck(p.getServerWorld(), e, p, 1.0F));
        say(p);
    }

    public static void attack(ServerPlayerEntity p, int state) {
        Vigil v = Vigil.of(Ocean.of(p));
        if (v != null) {
            v.attack(p.getServerWorld(), p, state);
        }
        say(p);
    }

    /** As soon as she is there, so many of the hundred are open yet; true when it goes on in that place. */
    public static boolean goes(ServerPlayerEntity p, int open, int frame) {
        Vigil v = Vigil.of(Ocean.of(p));
        if (v != null && v.she() != null && v.frame() < frame && v.awake() > open) {
            v.shuts(p.getServerWorld(), v.awake() - open);
            say(p);
        }
        return frame(p, frame);
    }

    /** She does what she would only do if one had come so far. */
    public static void does(ServerPlayerEntity p, int state) {
        Vigil v = Vigil.of(Ocean.of(p));
        if (v != null) {
            v.does(state);
        }
        say(p);
    }

    public static boolean frame(ServerPlayerEntity p, int frame) {
        Vigil v = Vigil.of(Ocean.of(p));
        return v != null && v.frame() == frame && v.she() != null && Frame.at(Ocean.of(p), p.getX()) == frame;
    }

    public static boolean calm(ServerPlayerEntity p) {
        return Ocean.of(p).calm;
    }

    /** What the server tells a client in these layers and nobody but a client reads, all of it once: whoever wrote it one way and reads it another is put out for it. */
    public static void words(ServerPlayerEntity p) {
        DeepNet.kept(p, List.of(new ItemStack(DeepThings.PEARL, 3), new ItemStack(DeepThings.SCRAP, 5)));
        DeepNet.tin(p);
        DeepNet.moon(p, 4, p.getWorld().getTime() + 2400L);
        Dawns.blows(p.getServer());
        ItemStack letter = Post.own(p);
        p.setStackInHand(Hand.MAIN_HAND, letter);
        DeepNet.open(p, com.windykindy49.dreamrift.deep.item.DeepItems.OPEN_ADDRESSED, Hand.MAIN_HAND);
    }

    private static void say(ServerPlayerEntity p) {
        Vigil v = Vigil.of(Ocean.of(p));
        Dreamrift.LOG.info("AFAR TOUR " + p.getEntityName() + ": " + (v == null ? "she sits, or is not there" : "state " + v.state() + ", frame " + v.frame() + ", awake " + v.awake() + ", lid " + v.open()));
    }
}
