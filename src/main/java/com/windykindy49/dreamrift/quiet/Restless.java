package com.windykindy49.dreamrift.quiet;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Slumber;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.CatEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypeFilter;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.village.TradeOffer;

/**
 * Who sleeps badly, and who has slept well. One villager in five or so has bad nights: they toss about in bed and mumble, they have rings under their eyes, and in the morning whatever they sell is
 * dearer, for they are cross. One by whose bed somebody has sat a whole night through is rested for a week: cheaper, and with something to sell that they never sold before.
 */
public final class Restless {
    /** One in how many of them sleeps badly tonight: of grown people, and of children. */
    public static double GROWN = 0.20, CHILDREN = 0.40;
    /** How much dearer somebody is who has slept badly, and how much cheaper one who is rested, as a part of the price. */
    public static double DEARER = 0.35, CHEAPER = 0.30;
    /** For how long one is rested, in ticks: a week. */
    public static int WEEK = 7 * 24000;
    public static final Identifier TELLS = Dreamrift.id("quiet_restless");
    /** What of it is written on them. (It is only a tag: whoever makes a map may tag somebody themselves.) */
    public static final String BADLY = "dreamrift.restless", WELL = "dreamrift.rested";

    private Restless() {
    }

    public static boolean badly(Entity e) {
        return e.getCommandTags().contains(BADLY);
    }

    /** Till what time of the world they are rested; 0 if they are not. */
    private static long till(Entity e) {
        for (String s : e.getCommandTags()) {
            if (s.startsWith(WELL + ".")) {
                try {
                    return Long.parseLong(s.substring(WELL.length() + 1));
                } catch (NumberFormatException x) {
                    return 0L;
                }
            }
        }
        return 0L;
    }

    public static boolean well(Entity e) {
        return till(e) > e.getWorld().getTime();
    }

    static void init() {
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_WORLD_TICK.register(Restless::tick);
        EntityTrackingEvents.START_TRACKING.register((e, player) -> {
            if (e instanceof VillagerEntity && (badly(e) || well(e))) {
                tells(player, e);
            }
        });
    }

    private static void tells(ServerPlayerEntity player, Entity e) {
        if (ServerPlayNetworking.canSend(player, TELLS)) {
            PacketByteBuf buf = PacketByteBufs.create();
            buf.writeVarInt(e.getId());
            buf.writeByte(well(e) ? 2 : badly(e) ? 1 : 0);
            ServerPlayNetworking.send(player, TELLS, buf);
        }
    }

    private static void changed(Entity e) {
        PlayerLookup.tracking(e).forEach(p -> tells(p, e));
    }

    private static final List<VillagerEntity> SOME = new ArrayList<>();

    private static void tick(ServerWorld world) {
        if (Quiet.ON == 0 || world.getTime() % 40L != 17L || QuietWorld.is(world) || !world.getDimension().bedWorks()) {
            return;
        }
        grateful(world);
        SOME.clear();
        world.collectEntitiesByType(TypeFilter.instanceOf(VillagerEntity.class), v -> v.isAlive(), SOME);
        long tod = world.getTimeOfDay(), day = (tod + 12000L) / 24000L;
        int n = 0;
        for (VillagerEntity v : SOME) {
            if (well(v)) {
                continue;
            }
            if (till(v) != 0L) {
                tires(v);
            }
            String asked = "dreamrift.night." + day;
            if (v.isSleeping() && !v.getCommandTags().contains(asked)) {
                // every evening it is settled anew, and for everybody by themselves
                v.getCommandTags().removeIf(s -> s.startsWith("dreamrift.night."));
                v.addCommandTag(asked);
                boolean was = badly(v), is = falls(v, day) && !com.windykindy49.dreamrift.quiet.block.NightLightBlock.near(world, v.getBlockPos());
                if (was != is) {
                    if (is) {
                        v.addCommandTag(BADLY);
                    } else {
                        v.removeScoreboardTag(BADLY);
                    }
                    changed(v);
                }
            }
            if (v.isSleeping() && badly(v) && n < 12 && !v.hasStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.DEEP_SLEEP) && world.random.nextInt(4) == 0) {
                n++;
                tosses(world, v);
            }
        }
        SOME.clear();
    }

    // ------------------------------------------------------------------------------------------------ somebody of iron, who has slept for the first time in his life

    private static final String GOES = "dreamrift.goes_with.";

    /** Till the evening he goes along with whoever has sat by him, and first of all he has a poppy for them. */
    static void goesWith(net.minecraft.entity.passive.IronGolemEntity g, java.util.UUID whom) {
        long tod = g.getWorld().getTimeOfDay() % 24000L;
        g.getCommandTags().removeIf(s -> s.startsWith(GOES));
        g.addCommandTag(GOES + whom + "/" + (g.getWorld().getTime() + (tod < 12500L ? 12500L - tod : 36500L - tod)));
        g.setLookingAtVillager(true);
    }

    private static final List<net.minecraft.entity.passive.IronGolemEntity> IRON = new ArrayList<>();

    private static void grateful(ServerWorld world) {
        IRON.clear();
        world.collectEntitiesByType(TypeFilter.instanceOf(net.minecraft.entity.passive.IronGolemEntity.class), g -> g.isAlive() && g.getCommandTags().stream().anyMatch(s -> s.startsWith(GOES)), IRON);
        for (net.minecraft.entity.passive.IronGolemEntity g : IRON) {
            String tag = g.getCommandTags().stream().filter(s -> s.startsWith(GOES)).findFirst().orElse("");
            int cut = tag.lastIndexOf('/');
            java.util.UUID whom = null;
            long till = 0L;
            try {
                whom = java.util.UUID.fromString(tag.substring(GOES.length(), cut));
                till = Long.parseLong(tag.substring(cut + 1));
            } catch (IllegalArgumentException | StringIndexOutOfBoundsException e) {
                // (somebody has written something else there)
            }
            if (whom == null || till < world.getTime()) {
                g.removeScoreboardTag(tag);
                continue;
            }
            ServerPlayerEntity p = world.getServer().getPlayerManager().getPlayer(whom);
            if (p == null || p.getWorld() != world || !p.isAlive() || p.isSpectator() || g.squaredDistanceTo(p) > 56.0 * 56.0 || Slumber.sleeps(g)) {
                continue;
            }
            if (g.getTarget() == null && p.getAttacker() != null && p.getAttacker().isAlive() && p.getAttacker() != g && !(p.getAttacker() instanceof ServerPlayerEntity) && p.age - p.getLastAttackedTime() < 200) {
                g.setTarget(p.getAttacker());
            } else if (g.getTarget() == null && g.squaredDistanceTo(p) > 30.0) {
                g.getNavigation().startMovingTo(p, 1.05);
            }
        }
        IRON.clear();
    }

    private static boolean falls(VillagerEntity v, long day) {
        long h = v.getUuid().getLeastSignificantBits() * 31L + v.getUuid().getMostSignificantBits() + day * 0x9E3779B97F4A7C15L;
        h = (h ^ h >>> 31) * 0xBF58476D1CE4E5B9L;
        return ((h ^ h >>> 29) & 0xFFFFL) / 65536.0 < (v.isBaby() ? CHILDREN : GROWN);
    }

    /** They turn over: the head goes from side to side, and now and then there is a word. */
    private static void tosses(ServerWorld world, VillagerEntity v) {
        v.setHeadRollingTimeLeft(26);
        v.setHeadYaw(v.getHeadYaw() + (world.random.nextBoolean() ? 40.0F : -40.0F));
        float pitch = (v.isBaby() ? 1.4F : 1.0F) * (0.94F + world.random.nextFloat() * 0.12F);
        world.playSound(null, v.getBlockPos(), world.random.nextInt(3) > 0 ? QuietThings.STIRS : v.isBaby() ? QuietThings.WHIMPER : QuietThings.MUMBLES, SoundCategory.NEUTRAL, 0.5F, v.isBaby() ? 0.96F + world.random.nextFloat() * 0.08F : pitch);
        world.spawnParticles(QuietThings.LETTER, v.getX(), v.getY() + 0.55, v.getZ(), 0, 0.08, 1.0, 0.0, 1.0);
    }

    /** The nearest who sleeps badly just now; null if nobody does. */
    public static Vec3d nearest(ServerWorld world, Vec3d at, double far) {
        VillagerEntity best = null;
        double least = far * far;
        for (VillagerEntity v : world.getEntitiesByClass(VillagerEntity.class, new net.minecraft.util.math.Box(at, at).expand(far, 24.0, far), v -> v.isSleeping() && badly(v))) {
            double d = v.squaredDistanceTo(at);
            if (d < least) {
                least = d;
                best = v;
            }
        }
        return best == null ? null : best.getPos();
    }

    // ------------------------------------------------------------------------------------------------ rested

    /** Somebody has slept through a whole night by which others have sat. */
    static void rests(MobEntity e) {
        ServerWorld world = (ServerWorld)e.getWorld();
        e.removeScoreboardTag(BADLY);
        boolean anew = !well(e);
        e.getCommandTags().removeIf(s -> s.startsWith(WELL + "."));
        e.addCommandTag(WELL + "." + (world.getTime() + WEEK));
        e.heal(e.getMaxHealth());
        if (e instanceof VillagerEntity v) {
            if (anew && !v.isBaby()) {
                TradeOffer rare = Rested.offer(v, world.random);
                if (rare != null) {
                    v.getOffers().add(rare);
                    // (which of all it is, one has to know again in a week)
                    v.addCommandTag("dreamrift.rare." + Rested.name(rare));
                }
            }
            changed(v);
        } else {
            // a beast is stronger for it
            e.addStatusEffect(new StatusEffectInstance(StatusEffects.HEALTH_BOOST, WEEK, e instanceof CatEntity ? 2 : 4, false, false, false));
            e.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, WEEK, 0, false, false, false));
            e.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, WEEK, 0, false, false, false));
            e.heal(e.getMaxHealth());
        }
    }

    /** The week is over: what they had to sell besides is sold, or they have thought better of it. */
    private static void tires(VillagerEntity v) {
        v.getCommandTags().removeIf(s -> s.startsWith(WELL + "."));
        for (String s : List.copyOf(v.getCommandTags())) {
            if (s.startsWith("dreamrift.rare.")) {
                String name = s.substring("dreamrift.rare.".length());
                v.getOffers().removeIf(o -> Rested.name(o).equals(name) && Rested.rare(o));
                v.removeScoreboardTag(s);
            }
        }
        changed(v);
    }

    /** Somebody comes to trade: by how somebody has slept the price goes. */
    public static void prices(VillagerEntity v) {
        boolean badly = Quiet.ON != 0 && badly(v), well = Quiet.ON != 0 && well(v);
        if (!badly && !well) {
            return;
        }
        for (TradeOffer o : v.getOffers()) {
            int first = o.getOriginalFirstBuyItem().getCount();
            o.increaseSpecialPrice(well ? -Math.max(1, MathHelper.floor(first * CHEAPER)) : Math.max(1, MathHelper.ceil(first * DEARER)));
        }
    }
}
