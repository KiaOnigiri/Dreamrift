package com.windykindy49.dreamrift.deep.client;

import com.windykindy49.dreamrift.deep.wakeful.Named;
import com.windykindy49.dreamrift.deep.wakeful.Wake;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;

/** A helmet that has its name: whoever crouches in it sees the living behind the walls. Not other players, and nobody who is not to be seen at all. */
public final class Sight {
    private static boolean on;

    private Sight() {
    }

    static void tick(MinecraftClient client) {
        on = client.player != null && client.player.isSneaking() && client.player.isAlive() && Named.is(client.player, client.player.getEquippedStack(EquipmentSlot.HEAD), Wake.Kind.HELMET);
    }

    public static boolean sees(Entity e) {
        if (!on || !(e instanceof LivingEntity) || e instanceof PlayerEntity || e instanceof ArmorStandEntity || e.isInvisible()) {
            return false;
        }
        PlayerEntity p = MinecraftClient.getInstance().player;
        return p != null && e.squaredDistanceTo(p) <= Named.SEES * Named.SEES;
    }

    /** Red whoever means one ill, pale whoever does not. */
    public static int colour(Entity e) {
        return e instanceof Monster ? 0xE0584A : 0xBFE6DA;
    }
}
