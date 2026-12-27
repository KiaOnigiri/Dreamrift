package com.windykindy49.dreamrift.deep.wakeful;

import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.wakeful.Wake.Kind;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.Vec3d;

/** What flies remembers what it was shot from, and from where. */
public final class Shots {
    private record Shot(ItemStack from, Vec3d at) {
    }

    private record Back(PersistentProjectileEntity arrow, UUID to, int when) {
    }

    private static final Map<Entity, Shot> FLIES = new WeakHashMap<>();
    private static final Map<UUID, Integer> LAST = new HashMap<>();
    private static final List<Back> COMES = new ArrayList<>();

    private Shots() {
    }

    static void init() {
        ServerEntityEvents.ENTITY_LOAD.register((e, world) -> {
            if (e.age == 0 && e instanceof PersistentProjectileEntity shot && shot.getOwner() instanceof ServerPlayerEntity by) {
                ItemStack from = held(by, shot instanceof TridentEntity);
                if (!from.isEmpty()) {
                    FLIES.put(shot, new Shot(from, by.getPos()));
                    Named.loosed(shot, from, by);
                    if (!(shot instanceof TridentEntity)) {
                        int now = by.getServer().getTicks();
                        Integer last = LAST.put(by.getUuid(), now);
                        Things.lived(by, from, "haste", last != null && now - last <= 32 ? 1 : 0, 10);
                    }
                }
            }
        });
    }

    static void leave() {
        FLIES.clear();
        LAST.clear();
        COMES.clear();
    }

    private static ItemStack held(ServerPlayerEntity by, boolean trident) {
        for (ItemStack s : new ItemStack[]{by.getActiveItem(), by.getMainHandStack(), by.getOffHandStack()}) {
            Kind kind = Wake.awake(s) ? Kind.of(s) : null;
            if (kind != null && (trident ? kind == Kind.TRIDENT : kind.shoots())) {
                return s;
            }
        }
        return ItemStack.EMPTY;
    }

    static ItemStack weapon(PersistentProjectileEntity shot) {
        Shot s = FLIES.get(shot);
        return s == null ? ItemStack.EMPTY : s.from;
    }

    /** How far off whoever is hit stands from where it was shot. */
    static double far(PersistentProjectileEntity shot, Entity target) {
        Shot s = FLIES.get(shot);
        return s == null ? 0.0 : s.at.distanceTo(target.getPos());
    }

    /** It has hit nobody. A bow that has often missed has its arrows back. */
    public static void missed(PersistentProjectileEntity shot) {
        Shot s = FLIES.get(shot);
        if (s == null || shot instanceof TridentEntity || !(shot.getOwner() instanceof ServerPlayerEntity by)) {
            return;
        }
        Things.lived(by, s.from, "misses", 1, 0);
        if (Wake.has(by, s.from, "misses") && shot.pickupType == PersistentProjectileEntity.PickupPermission.ALLOWED) {
            COMES.add(new Back(shot, by.getUuid(), by.getServer().getTicks() + 14));
        }
        FLIES.remove(shot);
    }

    static void tick(MinecraftServer server) {
        COMES.removeIf(b -> {
            if (server.getTicks() < b.when) {
                return false;
            }
            ServerPlayerEntity to = server.getPlayerManager().getPlayer(b.to);
            if (to != null && !b.arrow.isRemoved() && to.getWorld() == b.arrow.getWorld()) {
                ((net.minecraft.server.world.ServerWorld)to.getWorld()).spawnParticles(com.windykindy49.dreamrift.deep.DeepThings.MOTE, b.arrow.getX(), b.arrow.getY(), b.arrow.getZ(), 6, 0.1, 0.1, 0.1, 0.02);
                b.arrow.onPlayerCollision(to);
                if (b.arrow.isRemoved()) {
                    to.getWorld().playSound(null, to.getBlockPos(), DeepSounds.ARROW_BACK, SoundCategory.PLAYERS, 0.4F, 1.0F);
                }
            }
            return true;
        });
    }
}
