package com.windykindy49.dreamrift.bed;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.entity.CompanionEntity;
import com.windykindy49.dreamrift.plane.Nights;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.ai.NoPenaltyTargeting;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.WardenEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

/**
 * The Bogey, when he goes with somebody: he is no higher than a cat then, and is afraid of the dark. But once a night, when more is after his dreamer than they can well do
 * with, he is as large again as he was, and whatever sees that runs.
 */
public final class Bogle {
    /** From how far he frightens them, in blocks; for how long, in ticks; how many must be after his dreamer, or how little life they must have left with one after them. */
    public static double FEAR = 24.0;
    public static int RUNS = 200, STANDS = 70, MANY = 2;
    public static float HURT = 0.5F;
    /** Those who go nowhere for anybody: whatever has more life than this. */
    public static float BOLD = 150.0F;
    /** How large he gets at the most, in blocks, and what he needs over him at the least. */
    public static float TALL = 9.0F, LOW = 2.4F;
    /** For whom he is large just now: till when (by the time of the server), how large, and where he stands. */
    private static final Map<UUID, Large> LARGE = new HashMap<>();

    private record Large(int since, float size, Vec3d at) {
    }

    private Bogle() {
    }

    /** He goes with this one: whoever was their companion till then goes its way, and is still known to them; its collar comes back. He needs none: he is under every bed anyway. */
    public static void joins(ServerPlayerEntity player, Dreamer d) {
        int was = com.windykindy49.dreamrift.core.Companions.kind(d);
        if (was >= 0 && was != CompanionEntity.BOGEY && com.windykindy49.dreamrift.core.Companions.collared(d) && player != null) {
            player.getInventory().offerOrDrop(new ItemStack(ModItems.COMPANION_COLLAR));
        }
        String name = com.windykindy49.dreamrift.core.Companions.KINDS[CompanionEntity.BOGEY];
        d.known.add("tamed." + name);
        d.memory.putString("companion", name);
        d.memory.putBoolean("companion_collared", true);
        d.memory.putBoolean("companion_away", false);
    }

    /** He is not with them any more: he is under the bed. */
    public static void leaves(Dreamer d) {
        if (com.windykindy49.dreamrift.core.Companions.kind(d) == CompanionEntity.BOGEY) {
            d.memory.remove("companion");
            d.memory.putBoolean("companion_collared", false);
            d.memory.putBoolean("companion_away", false);
        }
    }

    /** Another goes with them now: he is back under the bed, and watches there. */
    public static void returns(Dreamer d) {
        d.memory.putString("bogey", "guards");
    }

    /** Whether he is just now being as large as he was, in this one's own room, because they have asked him to: then he is not at their side as well. */
    public static boolean busy(ServerPlayerEntity player) {
        com.windykindy49.dreamrift.bed.night.NightRun run = Rooms.is(player.getWorld()) ? Rooms.run(player) : null;
        return run != null && run.bogeyman.playsWith(player);
    }

    /** How large he is just now for this one, in blocks; 0 while he is as he is. */
    public static float size(ServerPlayerEntity player) {
        Large l = LARGE.get(player.getUuid());
        return l == null || player.getServer().getTicks() - l.since > STANDS ? 0.0F : l.size;
    }

    /** Where he stands while he is large, or null. */
    public static Vec3d stands(ServerPlayerEntity player) {
        return size(player) > 0.0F ? LARGE.get(player.getUuid()).at : null;
    }

    /** Whether he still can tonight. */
    public static boolean can(ServerPlayerEntity player, Dreamer d) {
        return d.memory.getLong("bogey_grew") != Nights.night(player.getServer()) + 1;
    }

    private static List<HostileEntity> about(ServerPlayerEntity player, double far) {
        return player.getServerWorld().getEntitiesByClass(HostileEntity.class, player.getBoundingBox().expand(far, far * 0.6, far), m -> m.isAlive() && m.getMaxHealth() <= BOLD && !(m instanceof WardenEntity) && !(m instanceof WitherEntity));
    }

    /** What he does for his dreamer, asleep or awake: called each tick while he is by them. */
    public static void tends(ServerPlayerEntity player, Dreamer d, CompanionEntity with, int ticks) {
        Large l = LARGE.get(player.getUuid());
        if (l != null) {
            int since = ticks - l.since;
            if (since < 0 || since > RUNS) {
                LARGE.remove(player.getUuid());
            } else if (since >= 8) {
                // (each tick, or one of them would remember between two of these words whom it was after)
                for (HostileEntity m : about(player, FEAR)) {
                    if (m.getTarget() != null) {
                        m.setTarget(null);
                    }
                    m.setAttacker(null);
                    if (since % 20 == 0 || m.getNavigation().isIdle() && (since + m.getId()) % 5 == 0) {
                        runs(m, player);
                    }
                }
            }
            return;
        }
        if (ticks % 10 != 0 || player.isCreative() || player.isSpectator() || !can(player, d)) {
            return;
        }
        List<HostileEntity> after = about(player, 14.0);
        after.removeIf(m -> m.getTarget() != player);
        if (after.isEmpty() || after.size() <= MANY && player.getHealth() > player.getMaxHealth() * HURT) {
            return;
        }
        grows(player, d, with, ticks, after);
    }

    /** Off with it: straight away from him; and where walls are in the way of that, by any way that leads farther. */
    private static void runs(HostileEntity m, ServerPlayerEntity player) {
        com.windykindy49.dreamrift.core.Companions.shy(m, player);
        if (m.getNavigation().isIdle()) {
            Vec3d to = NoPenaltyTargeting.findFrom(m, 14, 7, player.getPos());
            if (to != null && to.squaredDistanceTo(player.getPos()) > m.squaredDistanceTo(player)) {
                m.getNavigation().startMovingTo(to.x, to.y, to.z, 1.25);
            }
        }
    }

    /** He gets between them and his dreamer, and grows. */
    public static void grows(ServerPlayerEntity player, Dreamer d, CompanionEntity with, int ticks, List<HostileEntity> from) {
        ServerWorld world = player.getServerWorld();
        Vec3d way = Vec3d.ZERO;
        for (HostileEntity m : from) {
            way = way.add(m.getPos().subtract(player.getPos()).multiply(1.0, 0.0, 1.0).normalize());
        }
        way = way.horizontalLengthSquared() < 0.05 ? Vec3d.fromPolar(0.0F, player.getYaw()) : way.normalize();
        // as far from them as there is room, and as high
        Vec3d eye = player.getPos().add(0.0, 1.0, 0.0), at = player.getPos();
        BlockHitResult wall = world.raycast(new RaycastContext(eye, eye.add(way.multiply(4.0)), RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, player));
        double far = wall.getType() == HitResult.Type.MISS ? 3.6 : Math.max(0.6, wall.getPos().distanceTo(eye) - 0.6);
        at = at.add(way.multiply(far));
        BlockHitResult roof = world.raycast(new RaycastContext(at.add(0.0, 1.0, 0.0), at.add(0.0, TALL + 1.0, 0.0), RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, player));
        float size = roof.getType() == HitResult.Type.MISS ? TALL : MathHelper.clamp((float)(roof.getPos().y - at.y) - 0.1F, LOW, TALL);
        LARGE.put(player.getUuid(), new Large(ticks, size, at));
        d.memory.putLong("bogey_grew", Nights.night(player.getServer()) + 1);
        d.bump("bogey_grew", 1);
        with.setPosition(at.x, at.y, at.z);
        with.setYaw((float)(MathHelper.atan2(way.z, way.x) * 57.2957763671875) - 90.0F);
        world.spawnParticles(ParticleTypes.SQUID_INK, at.x, at.y + 1.0, at.z, 40, 0.8, 0.8, 0.8, 0.06);
        world.playSound(null, at.x, at.y + 2.0, at.z, BedSounds.BOGEY_GROWS, SoundCategory.NEUTRAL, 2.5F, 1.1F);
        world.playSound(null, at.x, at.y + 2.0, at.z, BedSounds.BOGEY_GROWLS, SoundCategory.NEUTRAL, 2.5F, 0.9F);
        BedNet.shakes(player, 0.6F, at);
    }

    public static void forget(UUID who) {
        LARGE.remove(who);
    }
}
