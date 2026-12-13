package com.windykindy49.dreamrift.plane;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.core.Stars;
import com.windykindy49.dreamrift.core.Weaver;
import com.windykindy49.dreamrift.entity.WanderingNightmareEntity;
import com.windykindy49.dreamrift.item.DreamEssenceItem;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The Source: everything beyond the upper reaches of the plane, where the streams begin. It has no end. Only a Weaver is let into it:
 * anyone else is turned back at its veil, unless their own rift happens to hang there, and then they are let no further than a little
 * way about it. The deeper one goes the harder its beasts are and the more they leave; onirite lies under more of its islands. How deep
 * each dreamer has gone is kept, and every thousand blocks of new depth is a star.
 */
public final class Source {
    /** How long one reach of the Source is, in blocks; and past which reach its beasts grow no harder. */
    public static final int REACH = 1000, DEEPEST = 12;
    /** How far from their own rift one who is no Weaver may go in the Source. */
    public static final int SHORE = 96;
    /** For how many reaches a star is given. */
    public static final int STARS = 12;
    /** How far from the veil one it will not let through is told what it is. */
    public static final int VEIL_SEEN = 40;
    public static final String FAR = "source_far";
    /** Where below the Source each walker last stood on something. */
    private static final Map<UUID, Vec3d> BELOW = new HashMap<>();
    private static final Map<UUID, Integer> TOLD = new HashMap<>();

    private Source() {
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(Source::tick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            BELOW.clear();
            TOLD.clear();
        });
    }

    /** How deep in the Source a spot lies, in blocks; 0 below it. */
    public static int depth(double x, double z) {
        return (int)Math.max(0.0, Math.sqrt(x * x + z * z) - PlaneField.UPPER);
    }

    /** Which reach of the Source a spot lies in: 0 below the Source, 1 the first thousand blocks of it, and so on, no higher than the deepest that counts. */
    public static int level(double x, double z) {
        int depth = depth(x, z);
        return depth <= 0 ? 0 : Math.min(DEEPEST, 1 + depth / REACH);
    }

    private static void tick(MinecraftServer server) {
        if (server.getTicks() % 10 != 7) {
            return;
        }
        ServerWorld plane = Plane.world(server);
        if (plane == null) {
            return;
        }
        for (ServerPlayerEntity player : new ArrayList<>(plane.getPlayers())) {
            if (!SleepManager.isAsleep(player) || player.isSpectator()) {
                continue;
            }
            int depth = depth(player.getX(), player.getZ());
            Dreamer d = DreamerState.of(player);
            boolean weaver = Weaver.is(d) || player.isCreative();
            if (depth <= 0) {
                if (player.isOnGround()) {
                    BELOW.put(player.getUuid(), player.getPos());
                }
                if (!weaver && Math.sqrt(player.getX() * player.getX() + player.getZ() * player.getZ()) > PlaneField.UPPER - VEIL_SEEN) {
                    veil(plane, player);
                    Sonnik.learn(player, "source");
                }
                continue;
            }
            if (!weaver) {
                BlockPos own = Plane.ownRift(player.getUuid());
                boolean shore = own != null && Math.hypot(own.getX() + 0.5 - player.getX(), own.getZ() + 0.5 - player.getZ()) <= SHORE;
                if (!shore) {
                    turnBack(plane, player, own);
                } else if (Math.hypot(own.getX() + 0.5 - player.getX(), own.getZ() + 0.5 - player.getZ()) > SHORE - 16) {
                    tell(player, "message.dreamrift.source.shore");
                }
                Sonnik.learn(player, "source");
                continue;
            }
            Sonnik.learn(player, "source");
            if (!player.isOnGround() || NestRun.inside(player) || player.isCreative()) {
                continue;
            }
            if (depth > d.count(FAR)) {
                d.counters.put(FAR, depth);
            }
            int reaches = Math.min(STARS, depth / REACH);
            for (int k = 1; k <= reaches; k++) {
                if (d.known.add("starred.source." + k)) {
                    player.sendMessage(Text.translatable("message.dreamrift.source.deeper", k * REACH).formatted(Formatting.AQUA), false);
                    player.playSound(ModSounds.SOURCE_DEEPER, SoundCategory.PLAYERS, 1.0F, 1.0F);
                    Stars.earn(player, "source");
                }
            }
        }
    }

    private static void tell(ServerPlayerEntity player, String key) {
        int now = player.getServer().getTicks();
        Integer last = TOLD.get(player.getUuid());
        if (last == null || now - last > 100) {
            TOLD.put(player.getUuid(), now);
            player.sendMessage(Text.translatable(key).formatted(Formatting.AQUA), true);
        }
    }

    /** One whom the veil will not let through has come near it: they are told what it is. The curtain of light itself is drawn by the client, for everyone. */
    private static void veil(ServerWorld plane, ServerPlayerEntity player) {
        tell(player, "message.dreamrift.source.veil");
    }

    /** One who is no Weaver has gone into the Source: they are set back where they last stood below it, or by their own rift. */
    private static void turnBack(ServerWorld plane, ServerPlayerEntity player, BlockPos own) {
        Vec3d to = BELOW.get(player.getUuid());
        if (own != null && depth(own.getX(), own.getZ()) > 0) {
            // their rift hangs in the Source itself: that is as far back as there is for them
            to = Vec3d.ofBottomCenter(own).add(1.0, 0.0, 0.0);
            for (BlockPos p : BlockPos.iterate(own.add(-2, -1, -2), own.add(2, 1, 2))) {
                if (!plane.getBlockState(p.down()).getCollisionShape(plane, p.down()).isEmpty() && plane.getBlockState(p).getCollisionShape(plane, p).isEmpty()
                    && plane.getBlockState(p.up()).getCollisionShape(plane, p.up()).isEmpty() && !(p.getX() == own.getX() && p.getZ() == own.getZ())) {
                    to = Vec3d.ofBottomCenter(p);
                    break;
                }
            }
        }
        if (to == null) {
            // nowhere remembered: the nearest stream on the near side of the veil
            double angle = Math.atan2(player.getZ(), player.getX());
            for (int back = 12; back <= 300 && to == null; back += 24) {
                double r = PlaneField.UPPER - back;
                BlockPos stream = PlaneField.nearestWay(MathHelper.floor(Math.cos(angle) * r), MathHelper.floor(Math.sin(angle) * r), 96);
                if (stream != null && depth(stream.getX(), stream.getZ()) <= 0) {
                    to = Vec3d.ofBottomCenter(stream.up());
                }
            }
        }
        if (to == null) {
            return;
        }
        player.stopRiding();
        plane.spawnParticles(ModParticles.DREAM_DUST, player.getX(), player.getY() + 1.0, player.getZ(), 20, 0.3, 0.6, 0.3, 0.02);
        player.teleport(plane, to.x, to.y, to.z, player.getYaw(), player.getPitch());
        player.fallDistance = 0.0F;
        player.setVelocity(Vec3d.ZERO);
        player.velocityModified = true;
        plane.playSound(null, player.getBlockPos(), ModSounds.SOURCE_VEIL, SoundCategory.PLAYERS, 1.0F, 1.0F);
        player.sendMessage(Text.translatable("message.dreamrift.source.turned_back").formatted(Formatting.AQUA), false);
    }

    // ------------------------------------------------------------------------------------------------ its beasts

    /** A wandering nightmare that comes to be in the Source is as hard as the Source is deep there. */
    public static void harden(WanderingNightmareEntity beast) {
        int level = level(beast.getX(), beast.getZ());
        if (level <= 0 || beast.isWeak() || beast.isGreat()) {
            return;
        }
        EntityAttributeInstance health = beast.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH), attack = beast.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE);
        health.setBaseValue(health.getBaseValue() * life(level));
        attack.setBaseValue(attack.getBaseValue() + bite(level));
        beast.setHealth(beast.getMaxHealth());
        beast.sourceLevel = level;
    }

    /** By how much the life of a beast of the Source is multiplied in a reach. */
    public static double life(int level) {
        return 1.0 + 0.25 * level;
    }

    /** How much harder a beast of the Source bites in a reach. */
    public static double bite(int level) {
        return level;
    }

    /** How many more of them there may be about a walker in a reach, and whether a pack has one more in it. */
    public static int more(int level) {
        return Math.min(3, level / 2);
    }

    /** How many dreams a beast of the Source leaves over what any wandering nightmare leaves. */
    public static int dreams(int level) {
        return 1 + level / 2;
    }

    /** How likely a beast of the Source is to leave the essence of a rare dream. */
    public static double essence(int level) {
        return Math.min(0.30, 0.04 + 0.02 * level);
    }

    /** What a beast of the Source leaves to the one who killed it. */
    public static void spoils(ServerPlayerEntity player, WanderingNightmareEntity beast, int level) {
        beast.dropStack(new ItemStack(ModItems.DREAM, dreams(level)));
        if (player.getRandom().nextDouble() < essence(level)) {
            List<EntityType<?>> rare = new ArrayList<>();
            Registries.ENTITY_TYPE.getEntryList(TagKey.of(RegistryKeys.ENTITY_TYPE, Dreamrift.id("rare_dreams"))).ifPresent(list -> list.forEach(entry -> rare.add(entry.value())));
            beast.dropStack(DreamEssenceItem.of(rare.isEmpty() ? EntityType.ENDERMAN : rare.get(player.getRandom().nextInt(rare.size()))));
        }
        DreamerState.of(player).bump("source_beasts", 1);
    }

    // ------------------------------------------------------------------------------------------------ who has gone how deep

    public record Mark(String name, int depth) {
    }

    /** The dreamers of this server who have gone deepest into the Source, the deepest first. */
    public static List<Mark> board(MinecraftServer server, int most) {
        List<Mark> out = new ArrayList<>();
        for (Map.Entry<UUID, Dreamer> e : DreamerState.of(server).all().entrySet()) {
            int far = e.getValue().count(FAR);
            if (far > 0) {
                out.add(new Mark(Anchor.name(server, e.getKey()), far));
            }
        }
        out.sort((a, b) -> b.depth() - a.depth());
        return out.size() > most ? new ArrayList<>(out.subList(0, most)) : out;
    }

    /** The note of the book about the Source: one's own mark, and the marks of the server. */
    public static Text note(MinecraftServer server, Dreamer d) {
        StringBuilder all = new StringBuilder();
        for (Mark m : board(server, 5)) {
            if (all.length() > 0) {
                all.append(", ");
            }
            all.append(m.name()).append(' ').append(m.depth());
        }
        return all.length() == 0 ? Text.translatable("sonnik.dreamrift.source.note_none") : Text.translatable("sonnik.dreamrift.source.note", d.count(FAR), all.toString());
    }
}
