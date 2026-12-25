package com.windykindy49.dreamrift.deep.wakeful;

import com.windykindy49.dreamrift.deep.wakeful.Memories.Numbers;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ShieldItem;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

/** A shield, and what it has caught. */
public final class Guard {
    /** Who caught an explosion on a shield that knows them, and when. */
    private static final Map<UUID, Integer> STANDS = new HashMap<>();

    private Guard() {
    }

    static void leave() {
        STANDS.clear();
    }

    private static ItemStack shield(ServerPlayerEntity p) {
        ItemStack s = p.getActiveItem();
        return s.getItem() instanceof ShieldItem && Wake.awake(s) ? s : ItemStack.EMPTY;
    }

    /** The shield has caught it. */
    public static void caught(LivingEntity who, DamageSource source, float amount) {
        if (!(who instanceof ServerPlayerEntity p)) {
            return;
        }
        ItemStack s = shield(p);
        if (s.isEmpty()) {
            return;
        }
        if (source.isIn(DamageTypeTags.IS_EXPLOSION)) {
            Things.lived(p, s, "blasts", 1, 300);
            if (Wake.has(p, s, "blast")) {
                STANDS.put(p.getUuid(), p.getServer().getTicks());
            }
        } else if (source.getSource() instanceof PersistentProjectileEntity arrow) {
            Things.lived(p, s, "arrows", 1, 60);
            Things.Thing t = Things.of(p).get(s);
            if (Wake.has(p, s, "ricochet") && t != null && t.count("arrows") % Math.max(1, Numbers.RICOCHET) == 0) {
                back(p, arrow, source.getAttacker());
            }
        } else if (source.getSource() instanceof LivingEntity) {
            Things.lived(p, s, "blows", 1, 60);
            if (Wake.has(p, s, "answer")) {
                Blows.answers(p);
            }
        }
    }

    /** The arrow goes back the way it came. */
    private static void back(ServerPlayerEntity p, PersistentProjectileEntity arrow, Entity to) {
        ArrowEntity again = new ArrowEntity(p.getWorld(), p);
        Vec3d from = p.getEyePos().add(p.getRotationVec(1.0F).multiply(0.6)), way = to == null ? p.getRotationVec(1.0F) : to.getPos().add(0.0, to.getHeight() * 0.6, 0.0).subtract(from);
        again.setPosition(from);
        again.setDamage(arrow.getDamage());
        again.pickupType = PersistentProjectileEntity.PickupPermission.DISALLOWED;
        again.setVelocity(way.x, way.y + way.horizontalLength() * 0.10, way.z, 2.2F, 0.0F);
        p.getWorld().spawnEntity(again);
        arrow.discard();
        p.getWorld().playSound(null, p.getBlockPos(), SoundEvents.ITEM_SHIELD_BLOCK, SoundCategory.PLAYERS, 0.8F, 1.5F);
    }

    /** Whether one stands as if nothing had gone off. */
    public static boolean stands(LivingEntity who) {
        return who instanceof ServerPlayerEntity p && STANDS.getOrDefault(p.getUuid(), -1) == p.getServer().getTicks();
    }

    /** An axe has knocked it aside. */
    public static void knocked(ServerPlayerEntity p) {
        for (ItemStack s : new ItemStack[]{p.getActiveItem(), p.getOffHandStack(), p.getMainHandStack()}) {
            if (s.getItem() instanceof ShieldItem && Wake.awake(s)) {
                Things.lived(p, s, "knocked", 1, 100);
                if (Wake.has(p, s, "hold")) {
                    p.getItemCooldownManager().set(s.getItem(), Numbers.HOLD * 20);
                }
                return;
            }
        }
    }
}
