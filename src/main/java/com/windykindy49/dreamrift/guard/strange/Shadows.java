package com.windykindy49.dreamrift.guard.strange;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Deeds;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.guard.night.Grounds;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

/**
 * Who has no shadow just now, and where it is. It is written down with whoever it belongs to: "Id" is the shadow that is out, "Day" the day on which that was, "Dreamt" whether it was left in a dream, "Out" whether
 * a light has wiped it out. Whoever's shadow has come back to them has the pin again as soon as they can take it.
 */
public final class Shadows {
    public static final Identifier WITHOUT = Dreamrift.id("shadowless");
    private static final String KEY = "shadow", PINS = "shadowPins";
    /** Those that are out and about in the world at this moment, by whose they are. */
    private static final Map<UUID, PinnedShadowEntity> OUT = new HashMap<>();

    private Shadows() {
    }

    // ---- who has one
    public static boolean without(Dreamer d) {
        return d != null && d.memory.contains(KEY);
    }

    /** Whether this shadow still belongs to them: they may have had it back while nobody was here. */
    static boolean mine(MinecraftServer server, UUID owner, UUID shadow) {
        Dreamer d = owner == null ? null : DreamerState.peek(server, owner);
        return without(d) && d.memory.getCompound(KEY).containsUuid("Id") && d.memory.getCompound(KEY).getUuid("Id").equals(shadow) && !d.memory.getCompound(KEY).getBoolean("Out");
    }

    static void pinned(ServerPlayerEntity p, PinnedShadowEntity shadow, long day) {
        NbtCompound n = new NbtCompound();
        n.putUuid("Id", shadow.getUuid());
        n.putLong("Day", day);
        n.putBoolean("Dreamt", DreamWorld.isDreamWorld(shadow.getWorld()));
        DreamerState.of(p).memory.put(KEY, n);
        tell(p.getServer(), null);
    }

    /** It has come back, and the pin is owed to them. */
    static void back(MinecraftServer server, UUID owner) {
        Dreamer d = owner == null ? null : DreamerState.peek(server, owner);
        if (without(d)) {
            if (!d.memory.getCompound(KEY).getBoolean("Out")) {
                d.memory.putInt(PINS, d.memory.getInt(PINS) + 1);
            }
            d.memory.remove(KEY);
            tell(server, null);
        }
    }

    /** There is none till the morning, and the pin lies where it was. */
    static void wiped(MinecraftServer server, UUID owner) {
        Dreamer d = owner == null ? null : DreamerState.peek(server, owner);
        if (without(d)) {
            d.memory.getCompound(KEY).putBoolean("Out", true);
        }
    }

    /** It has struck somebody, and that is worth writing down. */
    static void struck(ServerPlayerEntity p, LivingEntity e) {
        if (p != null && e instanceof Monster) {
            Deeds.grant(p, "shadow_struck");
        }
    }

    /** Something bright has gone off here: a blast, a stroke of lightning. No shadow near it is left. */
    public static void flash(ServerWorld world, Vec3d at, double far) {
        for (PinnedShadowEntity s : List.copyOf(OUT.values())) {
            if (s.getWorld() == world && !s.isRemoved() && s.getPos().isInRange(at, far)) {
                s.wiped(world);
            }
        }
    }

    /** Tells one, or everybody, who has no shadow. */
    private static void tell(MinecraftServer server, ServerPlayerEntity whom) {
        List<UUID> all = new ArrayList<>();
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            if (without(DreamerState.peek(server, p.getUuid()))) {
                all.add(p.getUuid());
            }
        }
        for (ServerPlayerEntity p : whom != null ? List.of(whom) : server.getPlayerManager().getPlayerList()) {
            if (ServerPlayNetworking.canSend(p, WITHOUT)) {
                PacketByteBuf buf = PacketByteBufs.create();
                buf.writeCollection(all, PacketByteBuf::writeUuid);
                ServerPlayNetworking.send(p, WITHOUT, buf);
            }
        }
    }

    private static void tick(MinecraftServer server) {
        if (server.getTicks() % 20 != 7) {
            return;
        }
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            Dreamer d = DreamerState.peek(server, p.getUuid());
            NbtCompound n = without(d) ? d.memory.getCompound(KEY) : null;
            if (n != null && (Grounds.day(server.getOverworld()) > n.getLong("Day") || n.getBoolean("Dreamt") && !n.getBoolean("Out") && !SleepManager.isAsleep(p))) {
                // it is morning, or the dream is over in which it was left; if the shadow stands where nobody is, it finds that out by itself when somebody comes
                PinnedShadowEntity s = OUT.get(p.getUuid());
                if (s != null && !s.isRemoved() && s.getWorld() instanceof ServerWorld w) {
                    s.home(w);
                } else {
                    back(server, p.getUuid());
                }
            }
            if (d != null && d.memory.getInt(PINS) > 0 && p.isAlive() && !p.isSpectator() && !SleepManager.isAsleep(p)) {
                ItemStack pins = new ItemStack(StrangeGuards.SHADOW_PIN, d.memory.getInt(PINS));
                d.memory.remove(PINS);
                p.getInventory().offerOrDrop(pins);
            }
        }
    }

    static void init() {
        ServerTickEvents.END_SERVER_TICK.register(Shadows::tick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> OUT.clear());
        ServerEntityEvents.ENTITY_LOAD.register((e, world) -> {
            if (e instanceof PinnedShadowEntity s && s.owner() != null) {
                OUT.put(s.owner(), s);
            } else if (e instanceof LightningEntity) {
                flash(world, e.getPos(), 12.0);
            } else if (e instanceof PersistentProjectileEntity a && !OUT.isEmpty() && a.getOwner() instanceof ServerPlayerEntity p && OUT.containsKey(p.getUuid())
                && a.getVelocity().lengthSquared() > 0.04 && a.getPos().isInRange(p.getEyePos(), 3.0)) {
                // (what comes out of a piece of the world that has been read again is nowhere near whoever shot it, or lies still)
                OUT.get(p.getUuid()).shot((float)Math.ceil(a.getVelocity().length() * a.getDamage()));
            }
        });
        ServerEntityEvents.ENTITY_UNLOAD.register((e, world) -> {
            if (e instanceof PinnedShadowEntity s && s.owner() != null) {
                OUT.remove(s.owner(), s);
            }
        });
        // whoever leaves takes their shadow along; and whoever comes in without one, though no light has wiped it out, has been cut off: it is with them again
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> leaves(server, handler.player));
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            Dreamer d = DreamerState.peek(server, handler.player.getUuid());
            if (without(d) && !d.memory.getCompound(KEY).getBoolean("Out")) {
                back(server, handler.player.getUuid());
            }
            tell(server, handler.player);
        });
    }

    static void leaves(MinecraftServer server, ServerPlayerEntity p) {
        PinnedShadowEntity s = OUT.get(p.getUuid());
        if (s != null && !s.isRemoved() && s.getWorld() instanceof ServerWorld w) {
            s.home(w);
        } else if (without(DreamerState.peek(server, p.getUuid())) && !DreamerState.peek(server, p.getUuid()).memory.getCompound(KEY).getBoolean("Out")) {
            back(server, p.getUuid());
        }
    }

    /** The one of theirs that is out, for checks. */
    static PinnedShadowEntity of(UUID owner) {
        return OUT.get(owner);
    }

    static void learn(ServerPlayerEntity p) {
        Sonnik.learn(p, "guard_shadow");
    }
}
