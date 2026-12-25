package com.windykindy49.dreamrift.deep.wakeful;

import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.wakeful.Wake.Kind;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Vec3d;

/** With a third memory a thing speaks: seldom, in a whisper, and only of three things: that somebody is behind one, that it will not hold out much longer, and that it has been here before. */
public final class Whispers {
    /** How long it says nothing after each of the three, in ticks. */
    public static int BEHIND_RESTS = 1200, WORN_RESTS = 6000, PLACE_RESTS = 12000;
    /** From how near it notices whoever is behind one, in blocks. */
    public static int NOTICES = 8;
    private static final int WAYS = 3;
    private static final Map<UUID, int[]> SPOKE = new HashMap<>();

    private Whispers() {
    }

    static void leave() {
        SPOKE.clear();
    }

    private static boolean speaks(ServerPlayerEntity p, ItemStack s) {
        return Wake.awake(s) && Wake.owns(p, s) && Wake.memories(s).size() >= 3;
    }

    static void tick(MinecraftServer server) {
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            if ((server.getTicks() + p.getId()) % 20 != 0 || !p.isAlive() || p.isSpectator()) {
                continue;
            }
            for (ItemStack s : List.of(p.getMainHandStack(), p.getOffHandStack(), p.getEquippedStack(EquipmentSlot.HEAD), p.getEquippedStack(EquipmentSlot.CHEST), p.getEquippedStack(EquipmentSlot.LEGS), p.getEquippedStack(EquipmentSlot.FEET))) {
                if (speaks(p, s) && whisper(p, s, server.getTicks())) {
                    break;                                                   // one at a time
                }
            }
        }
    }

    /** Whether somebody means one ill, from behind, near by, unseen. */
    static LivingEntity behind(ServerPlayerEntity p) {
        Vec3d look = p.getRotationVec(1.0F).multiply(1.0, 0.0, 1.0).normalize();
        LivingEntity near = null;
        for (LivingEntity e : p.getWorld().getEntitiesByClass(LivingEntity.class, p.getBoundingBox().expand(NOTICES), e -> e instanceof Monster && e.isAlive() && e != p)) {
            Vec3d way = e.getPos().subtract(p.getPos()).multiply(1.0, 0.0, 1.0);
            if (way.lengthSquared() > 1.0 && look.dotProduct(way.normalize()) < -0.35 && p.canSee(e) && (near == null || e.squaredDistanceTo(p) < near.squaredDistanceTo(p))) {
                near = e;
            }
        }
        return near;
    }

    static boolean whisper(ServerPlayerEntity p, ItemStack s, int now) {
        int[] till = SPOKE.computeIfAbsent(Wake.id(s), k -> new int[]{0, 0, now + 200, 0});
        if (now < till[3]) {
            return false;
        }
        if (now >= till[0] && behind(p) != null) {
            till[0] = now + BEHIND_RESTS;
            say(p, s, "behind", till, now);
            return true;
        }
        if (now >= till[1] && s.isDamageable() && s.getMaxDamage() - s.getDamage() <= Math.max(3, s.getMaxDamage() / 12)) {
            till[1] = now + WORN_RESTS;
            say(p, s, "worn", till, now);
            return true;
        }
        Things.Thing t = now >= till[2] ? Things.of(p).get(s) : null;
        if (t != null) {
            for (Things.Place place : t.places) {
                if (place.world().equals(Things.world(p)) && place.at().isWithinDistance(p.getPos(), 7.0)) {
                    till[2] = now + PLACE_RESTS;
                    say(p, s, place.what(), till, now);
                    return true;
                }
            }
        }
        return false;
    }

    /** In the way the game itself tells of a whisper. */
    private static void say(ServerPlayerEntity p, ItemStack s, String what, int[] till, int now) {
        till[3] = now + 300;
        Text line = Text.translatable("whisper.dreamrift.deep." + what + "." + p.getRandom().nextInt(WAYS));
        p.sendMessage(Text.translatable("commands.message.display.incoming", s.getName(), line).formatted(Formatting.GRAY, Formatting.ITALIC), false);
        p.playSound(DeepSounds.WHISPER, SoundCategory.PLAYERS, 0.5F, Kind.of(s) == Kind.SHIELD ? 0.85F : 1.0F);
    }

    static void forget(ItemStack s) {
        SPOKE.remove(Wake.id(s));
    }
}
