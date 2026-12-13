package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.Dreamrift;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * What the mod does when certain other mods are there. None of them is needed, and none is built against: an origin is read out of
 * what Origins writes of a player, and what is worn in a slot of Trinkets is asked by name. Where the other mod is absent nothing
 * here costs anything.
 *
 * <p>Origins and Windy Origins: one whose origin is the Dreamwalker is a Walker from the start. A Sanguine, who cannot sleep at night
 * like others and rests by day, falls asleep into a dream by day in a bed that has a headboard.
 *
 * <p>Trinkets: the dreamer's amulet worn about the neck and the sleepwalker's mask worn on the face count as carried and as worn.
 *
 * <p>Mods that guard land, asked through the common protection API: a memory of a chest and a look into the waking world stop at
 * land the one who asks may not touch, unless the server's settings say otherwise.
 */
public final class Compat {
    public static final String DREAMWALKER = "windyorigins:dreamwalker", SANGUINE = "windyorigins:sanguine";
    private static final boolean ORIGINS = FabricLoader.getInstance().isModLoaded("origins"), TRINKETS = FabricLoader.getInstance().isModLoaded("trinkets");
    private static final Map<UUID, Set<String>> KNOWN = new ConcurrentHashMap<>();
    private static Method component, equipped;
    private static boolean trinketsBroken;

    private Compat() {
    }

    public static void init() {
        // those in beds do not sleep the night away from under a dreamer, where the server is set so
        net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents.ALLOW_RESETTING_TIME.register(player -> {
            if (Rules.nightSkipWhileDreaming || player.getServer() == null) {
                return true;
            }
            for (ServerPlayerEntity other : player.getServer().getPlayerManager().getPlayerList()) {
                if (SleepManager.isDreaming(other)) {
                    return false;
                }
            }
            return true;
        });
        if (!ORIGINS) {
            return;
        }
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> server.execute(() -> read(handler.player)));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> KNOWN.remove(handler.player.getUuid()));
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 200 == 91) {
                for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                    read(player);
                }
            }
        });
    }

    /** The origins written in what is saved of a player: Origins keeps them as a list of layers, each with the origin chosen in it. */
    public static Set<String> originsIn(NbtCompound saved) {
        Set<String> found = new HashSet<>();
        NbtList layers = saved.getCompound("cardinal_components").getCompound("origins:origin").getList("OriginLayers", NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < layers.size(); i++) {
            String origin = layers.getCompound(i).getString("Origin");
            if (!origin.isEmpty()) {
                found.add(origin);
            }
        }
        return found;
    }

    private static void read(ServerPlayerEntity player) {
        try {
            Set<String> origins = originsIn(player.writeNbt(new NbtCompound()));
            KNOWN.put(player.getUuid(), origins);
            if (origins.contains(DREAMWALKER)) {
                Dreamer d = DreamerState.of(player);
                if (d.rank < Dreamer.RANK_WALKER) {
                    // the Dreamwalker has walked the plane all their life
                    d.rank = Dreamer.RANK_WALKER;
                    Sonnik.learn(player, "walker");
                }
            }
        } catch (RuntimeException e) {
            Dreamrift.LOG.warn("the origin of " + player.getGameProfile().getName() + " could not be read", e);
        }
    }

    /** Whether this player's origin, as last read, is the one named. */
    public static boolean origin(PlayerEntity player, String id) {
        return ORIGINS && KNOWN.getOrDefault(player.getUuid(), Set.of()).contains(id);
    }

    private static final boolean PROTECTION = FabricLoader.getInstance().isModLoaded("common-protection-api");
    private static Method mayInteract;
    private static boolean protectionBroken;

    /** Whether a mod that guards land says this player may not open things at this spot. False where no such mod is there. */
    public static boolean guarded(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, ServerPlayerEntity who) {
        if (!PROTECTION || protectionBroken) {
            return false;
        }
        try {
            if (mayInteract == null) {
                mayInteract = Class.forName("eu.pb4.common.protection.api.CommonProtection").getMethod("canInteractBlock", net.minecraft.world.World.class, net.minecraft.util.math.BlockPos.class,
                    com.mojang.authlib.GameProfile.class, PlayerEntity.class);
            }
            return !Boolean.TRUE.equals(mayInteract.invoke(null, world, pos, who.getGameProfile(), who));
        } catch (ReflectiveOperationException | RuntimeException e) {
            protectionBroken = true;
            Dreamrift.LOG.warn("a mod that guards land is there but could not be asked; nothing is held back on its account", e);
            return false;
        }
    }

    /** Whether the thing is worn in a slot of Trinkets. Always false where Trinkets is not there. */
    public static boolean wears(LivingEntity who, Item item) {
        if (!TRINKETS || trinketsBroken) {
            return false;
        }
        try {
            if (component == null) {
                Class<?> api = Class.forName("dev.emi.trinkets.api.TrinketsApi");
                component = api.getMethod("getTrinketComponent", LivingEntity.class);
                equipped = Class.forName("dev.emi.trinkets.api.TrinketComponent").getMethod("isEquipped", Item.class);
            }
            Object found = component.invoke(null, who);
            return found instanceof Optional<?> o && o.isPresent() && Boolean.TRUE.equals(equipped.invoke(o.get(), item));
        } catch (ReflectiveOperationException | RuntimeException e) {
            trinketsBroken = true;
            Dreamrift.LOG.warn("Trinkets is there but could not be asked what is worn; things are looked for in the pack and on the head only", e);
            return false;
        }
    }
}
