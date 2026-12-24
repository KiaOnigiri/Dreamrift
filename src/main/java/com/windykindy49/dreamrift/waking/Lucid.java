package com.windykindy49.dreamrift.waking;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Fear;
import com.windykindy49.dreamrift.core.Nightmares;
import com.windykindy49.dreamrift.core.SleepManager;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * The lucid moment. Whoever has learnt to find out that they are asleep can, so many times a night as they have learnt ways of it, stand still in the
 * middle of a dream and know it for one: for five seconds nothing in it moves but the dreamers. An enemy stands where it stood, an arrow hangs in the
 * air. In a nightmare the thing that settles it is marked. Other chapters of the mod ask {@link #active} and {@link #frozen}, and listen to
 * {@link LucidCallback}.
 */
public final class Lucid {
    /** How long it lasts, in ticks. */
    public static int LASTS = 100;
    /** How far about the dreamer everything stands still, in blocks. */
    public static double REACH = 48.0;
    /** Those too big to be held by one mind. */
    public static final TagKey<EntityType<?>> NOT_HELD = TagKey.of(RegistryKeys.ENTITY_TYPE, Dreamrift.id("waking_not_held"));

    private record Still(UUID who, RegistryKey<World> world, Vec3d middle, double reach, int until) {
    }

    private static final List<Still> STILL = new ArrayList<>();
    private static MinecraftServer running;

    /** What is marked for the eyes of the dreamer while the moment lasts: a sign, and where it hangs or over whom. */
    public static final class Signs {
        private final List<Object[]> all = new ArrayList<>();

        public void at(String sign, Vec3d where) {
            this.all.add(new Object[]{sign, where});
        }

        public void over(String sign, Entity whom) {
            this.all.add(new Object[]{sign, whom});
        }

        public int size() {
            return this.all.size();
        }

        public List<String> names() {
            return this.all.stream().map(o -> (String)o[0]).toList();
        }
    }

    private Lucid() {
    }

    static void init() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> running = server);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            STILL.clear();
            running = null;
        });
        LucidCallback.EVENT.register(Lucid::nightmare);
    }

    /** How many moments this dreamer has yet in the sleep they are in. */
    public static int left(Dreamer d) {
        if (!Waking.open(d) || !d.asleep) {
            return 0;
        }
        NbtCompound n = WakingData.peek(d);
        int used = n.getLong("lucidNight") == d.sleepStart ? n.getInt("lucidUsed") : 0;
        return Math.max(0, Math.min(Checks.FIVE.size(), Checks.learnt(d)) - used);
    }

    /** Whether this dreamer's moment lasts now. */
    public static boolean active(ServerPlayerEntity player) {
        for (Still s : STILL) {
            if (s.who.equals(player.getUuid()) && s.world == player.getWorld().getRegistryKey()) {
                return true;
            }
        }
        return false;
    }

    /** Whether everything stands still at this place of this world. */
    public static boolean frozen(World world, Vec3d at) {
        for (Still s : STILL) {
            if (s.world == world.getRegistryKey() && s.middle.squaredDistanceTo(at) <= s.reach * s.reach) {
                return true;
            }
        }
        return false;
    }

    /** Whether this creature or thing stands still now. Asked before every step of everything there is, so it is quick to say no. */
    public static boolean holds(Entity e) {
        return !STILL.isEmpty() && !(e instanceof PlayerEntity) && !e.getType().isIn(NOT_HELD) && frozen(e.getWorld(), e.getPos()) && !(e.getControllingPassenger() instanceof PlayerEntity);
    }

    static void ask(ServerPlayerEntity player) {
        Dreamer d = DreamerState.of(player);
        if (!SleepManager.isAsleep(player) || player.isSpectator() || active(player) || left(d) <= 0) {
            return;
        }
        NbtCompound n = WakingData.of(d);
        int used = n.getLong("lucidNight") == d.sleepStart ? n.getInt("lucidUsed") : 0;
        n.putLong("lucidNight", d.sleepStart);
        n.putInt("lucidUsed", used + 1);
        WakingBook.mark(d, "lucid");
        begin(player);
    }

    /** The dream of this player stands still from now on. */
    static void begin(ServerPlayerEntity player) {
        STILL.add(new Still(player.getUuid(), player.getWorld().getRegistryKey(), player.getPos(), REACH, player.getServer().getTicks() + LASTS));
        Signs signs = new Signs();
        LucidCallback.EVENT.invoker().begins(player, LASTS, signs);
        for (ServerPlayerEntity other : player.getServerWorld().getPlayers()) {
            if (other.squaredDistanceTo(player) > (REACH + 64.0) * (REACH + 64.0)) {
                continue;
            }
            PacketByteBuf buf = PacketByteBufs.create();
            buf.writeBoolean(other == player);
            buf.writeDouble(player.getX());
            buf.writeDouble(player.getY());
            buf.writeDouble(player.getZ());
            buf.writeDouble(REACH);
            buf.writeVarInt(LASTS);
            buf.writeVarInt(other == player ? left(DreamerState.of(player)) : 0);
            List<Object[]> shown = other == player ? signs.all : List.of();
            buf.writeVarInt(shown.size());
            for (Object[] s : shown) {
                buf.writeString((String)s[0]);
                buf.writeVarInt(s[1] instanceof Entity e ? e.getId() : -1);
                Vec3d at = s[1] instanceof Vec3d v ? v : ((Entity)s[1]).getPos().add(0.0, ((Entity)s[1]).getHeight() + 0.7, 0.0);
                buf.writeDouble(at.x);
                buf.writeDouble(at.y);
                buf.writeDouble(at.z);
            }
            WakingNet.send(other, WakingNet.LUCID, buf);
        }
        player.getServerWorld().playSound(null, player.getBlockPos(), WakingThings.LUCID, SoundCategory.PLAYERS, 0.9F, 1.0F);
    }

    /** One wakes: a moment of a dream does not outlast it. */
    static void over(ServerPlayerEntity player) {
        STILL.removeIf(s -> s.who.equals(player.getUuid()));
    }

    static void tick(MinecraftServer server) {
        if (!STILL.isEmpty()) {
            STILL.removeIf(s -> {
                ServerPlayerEntity who = server.getPlayerManager().getPlayer(s.who);
                boolean over = server.getTicks() >= s.until || who == null || who.getWorld().getRegistryKey() != s.world || !SleepManager.isAsleep(who);
                if (over && who != null && who.getWorld().getRegistryKey() == s.world) {
                    who.getServerWorld().playSound(null, who.getBlockPos(), WakingThings.LUCID_END, SoundCategory.PLAYERS, 0.8F, 1.0F);
                }
                return over;
            });
        }
    }

    /** In a nightmare the moment shows by which rule it lives: the thing that settles it bears a sign. */
    private static void nightmare(ServerPlayerEntity player, int ticks, Signs signs) {
        Nightmares.Session s = Nightmares.of(player.getUuid());
        if (s == null || s.solved || s.driven) {
            return;
        }
        for (Fear f : s.rules) {
            if (s.done.contains(f)) {
                continue;
            }
            boolean there = s.nightmare != null && s.nightmare.isAlive();
            Vec3d heart = s.stage == null ? player.getEyePos() : Vec3d.ofCenter(s.stage).add(0.0, 2.0, 0.0);
            switch (f) {
                case CHASE -> mark(signs, "eye", there ? s.nightmare : null, heart);
                case DARKNESS -> {
                    BlockPos last = s.flames.isEmpty() ? null : s.flames.get(s.flames.size() - 1);
                    mark(signs, "flame", s.wisp, last == null ? heart : Vec3d.ofCenter(last).add(0.0, 0.9, 0.0));
                    signs.at("heart", heart);
                }
                case DOORS -> signs.at("back", s.entry == null ? heart : Vec3d.ofCenter(s.entry).add(0.0, 1.9, 0.0));
                case FALLING -> signs.at("fall", player.getPos().add(player.getRotationVec(1.0F).multiply(1.0, 0.0, 1.0).normalize().multiply(1.6)).add(0.0, 0.3, 0.0));
                case SILENCE -> signs.at("bell", s.bell == null ? heart : Vec3d.ofCenter(s.bell).add(0.0, 1.0, 0.0));
                case LATENESS -> mark(signs, "stand", s.goal, heart);
                case DOUBLE -> mark(signs, "sheathe", there ? s.nightmare : null, heart);
                case MIRE -> signs.at("still", player.getPos().add(player.getRotationVec(1.0F).multiply(1.0, 0.0, 1.0).normalize().multiply(1.6)).add(0.0, 0.8, 0.0));
                case FAMILIAR -> mark(signs, "shadow", s.trueFace, heart);
            }
        }
    }

    private static void mark(Signs signs, String sign, Entity whom, Vec3d otherwise) {
        if (whom != null && !whom.isRemoved()) {
            signs.over(sign, whom);
        } else {
            signs.at(sign, otherwise);
        }
    }
}
