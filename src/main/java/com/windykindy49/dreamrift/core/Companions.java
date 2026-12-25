package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.entity.CompanionEntity;
import com.windykindy49.dreamrift.entity.RiftEntity;
import com.windykindy49.dreamrift.entity.SkyWhaleEntity;
import com.windykindy49.dreamrift.entity.SleepingBodyEntity;
import com.windykindy49.dreamrift.plane.Nights;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.plane.PlaneField;
import com.windykindy49.dreamrift.plane.PlaneLife;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.Blocks;
import net.minecraft.block.LightBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Companions out of dreams. A creature of the plane fed a dream in three sleeps running binds itself to the one who fed it and keeps
 * by them in dreams. A collar of ripe onirite and dream thread lets it follow into the waking world, where it is seen and of use by
 * night and is a spark at the shoulder by day. A dreamer has one companion: a collar put on a second creature frees the first.
 */
public final class Companions {
    public static final String[] KINDS = {"firefly", "calf", "sheep", "nightmareling", "bogey"};
    /** How many sleeps running a creature is fed before it binds itself; how long a calf rests after carrying its owner over; how near weak foes are kept off. */
    public static int FEEDS = 3, FERRY_REST = 2400;
    public static double MOB_FEAR = 6.0;
    /** The companion that is with each dreamer now. */
    private static final Map<UUID, CompanionEntity> WITH = new HashMap<>();
    /** The wild ones that have been put where they live, by the place. */
    private static final Map<Long, CompanionEntity> WILD = new HashMap<>();
    /** What each companion is leading its owner to. */
    private static final Map<UUID, Vec3d> LEAD = new HashMap<>();

    private record Lit(RegistryKey<World> world, BlockPos pos) {
    }

    /** Where the firefly of each dreamer is giving light. */
    private static final Map<UUID, Lit> LIGHTS = new HashMap<>();

    private Companions() {
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(Companions::tick);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            if (server.getPlayerManager() == null) {
                return;                                                      // it did not come up at all
            }
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                dim(player);
            }
            WITH.clear();
            WILD.clear();
            LEAD.clear();
            LIGHTS.clear();
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> dismiss(handler.player));
    }

    // ------------------------------------------------------------------------------------------------ what is remembered

    /** Which creature is this dreamer's companion; -1 for none. */
    public static int kind(Dreamer d) {
        String name = d.memory.getString("companion");
        for (int k = 0; k < KINDS.length; k++) {
            if (KINDS[k].equals(name)) {
                return k;
            }
        }
        return -1;
    }

    public static boolean collared(Dreamer d) {
        return d.memory.getBoolean("companion_collared");
    }

    /** Scattered by a blow: it is back after the next full sleep. */
    public static boolean away(Dreamer d) {
        return d.memory.getBoolean("companion_away");
    }

    public static boolean tamed(Dreamer d, int kind) {
        return d.known.contains("tamed." + KINDS[kind]);
    }

    /** How many sleeps running this dreamer has fed a creature of this kind, as of this sleep. */
    public static int fed(Dreamer d, int kind) {
        NbtCompound t = d.memory.getCompound("tame." + KINDS[kind]);
        return t.getLong("sleep") >= sleepNo(d) - 1 ? t.getInt("n") : 0;
    }

    /** The number of the sleep the dreamer is in, or of their last one. */
    public static long sleepNo(Dreamer d) {
        return d.count("sleeps_begun");
    }

    public static Text name(int kind) {
        return Text.translatable("companion.dreamrift." + KINDS[kind]);
    }

    public static boolean night(MinecraftServer server) {
        long time = server.getOverworld().getTimeOfDay() % 24000L;
        return time >= 13000L && time < 23000L;
    }

    /** The companion that is with a player now, if one is. */
    public static CompanionEntity with(ServerPlayerEntity player) {
        CompanionEntity e = WITH.get(player.getUuid());
        return e == null || e.isRemoved() ? null : e;
    }

    // ------------------------------------------------------------------------------------------------ taming

    /**
     * A dream is held out to a wild creature. Once a sleep it takes one; taken in three sleeps running, it binds itself. Returns how
     * many sleeps running it has now been fed, or 0 if it took nothing.
     */
    public static int feed(ServerPlayerEntity player, int kind, Entity fed) {
        Dreamer d = DreamerState.of(player);
        if (!SleepManager.isDreaming(player)) {
            return 0;
        }
        Sonnik.learn(player, "companions");
        if (tamed(d, kind)) {
            player.sendMessage(Text.translatable("message.dreamrift.companion.knows", name(kind)), true);
            return 0;
        }
        NbtCompound t = d.memory.getCompound("tame." + KINDS[kind]);
        long now = sleepNo(d);
        if (t.getInt("n") > 0 && t.getLong("sleep") == now) {
            player.sendMessage(Text.translatable("message.dreamrift.companion.fed_tonight", name(kind)), true);
            return 0;
        }
        ItemStack held = player.getMainHandStack();
        if (!held.isOf(ModItems.DREAM)) {
            return 0;
        }
        if (!player.isCreative()) {
            held.decrement(1);
        }
        int n = t.getInt("n") > 0 && t.getLong("sleep") == now - 1 ? t.getInt("n") + 1 : 1;
        t.putInt("n", n);
        t.putLong("sleep", now);
        d.memory.put("tame." + KINDS[kind], t);
        ServerWorld world = player.getServerWorld();
        world.spawnParticles(ParticleTypes.HEART, fed.getX(), fed.getY() + fed.getHeight() + 0.2, fed.getZ(), 3, 0.2, 0.15, 0.2, 0.0);
        world.playSound(null, fed.getBlockPos(), ModSounds.COMPANION_FED, SoundCategory.NEUTRAL, 0.9F, 0.9F + 0.1F * n);
        if (n < FEEDS) {
            player.sendMessage(Text.translatable("message.dreamrift.companion.fed", name(kind), n, FEEDS), true);
            return n;
        }
        // it is bound
        d.known.add("tamed." + KINDS[kind]);
        d.memory.remove("tame." + KINDS[kind]);
        d.bump("companions_tamed", 1);
        world.playSound(null, fed.getBlockPos(), ModSounds.COMPANION_BOUND, SoundCategory.NEUTRAL, 1.0F, 1.0F);
        world.spawnParticles(ModParticles.DREAM_DUST, fed.getX(), fed.getY() + 0.4, fed.getZ(), 30, 0.4, 0.4, 0.4, 0.04);
        if (kind(d) < 0) {
            d.memory.putString("companion", KINDS[kind]);
            d.memory.putBoolean("companion_collared", false);
            d.memory.putBoolean("companion_away", false);
            fed.discard();
            player.sendMessage(Text.translatable("message.dreamrift.companion.bound", name(kind)), false);
        } else {
            player.sendMessage(Text.translatable("message.dreamrift.companion.bound_second", name(kind), name(kind(d))), false);
        }
        return n;
    }

    /** A collar is put on a creature one has bound: it is the companion from now on, in the waking world too. A collar on a second frees the first. */
    public static boolean collar(ServerPlayerEntity player, CompanionEntity on) {
        Dreamer d = DreamerState.of(player);
        int kind = on.getKind();
        ItemStack collar = player.getMainHandStack();
        if (!collar.isOf(ModItems.COMPANION_COLLAR) || !on.isWild() && !player.getUuid().equals(on.getOwner())) {
            return false;
        }
        Sonnik.learn(player, "companions");
        if (!tamed(d, kind)) {
            player.sendMessage(Text.translatable("message.dreamrift.collar.wild", name(kind)), true);
            return false;
        }
        if (kind(d) == kind && collared(d)) {
            player.sendMessage(Text.translatable("message.dreamrift.collar.already", name(kind)), true);
            return false;
        }
        int old = kind(d);
        if (old == CompanionEntity.BOGEY) {
            com.windykindy49.dreamrift.bed.Bogle.returns(d);
        }
        d.memory.putString("companion", KINDS[kind]);
        d.memory.putBoolean("companion_collared", true);
        d.memory.putBoolean("companion_away", false);
        d.bump("collars_put", 1);
        if (!player.isCreative()) {
            collar.decrement(1);
        }
        ServerWorld world = player.getServerWorld();
        world.playSound(null, on.getBlockPos(), ModSounds.COLLAR_ON, SoundCategory.NEUTRAL, 1.0F, 1.0F);
        world.spawnParticles(ModParticles.DREAM_DUST, on.getX(), on.getY() + 0.4, on.getZ(), 24, 0.3, 0.3, 0.3, 0.03);
        player.sendMessage((old >= 0 && old != kind ? Text.translatable("message.dreamrift.collar.replaced", name(kind), name(old)) : Text.translatable("message.dreamrift.collar.on", name(kind))), false);
        if (on.isWild() || old != kind) {
            // the one that wore no collar goes its way; the one that wears it now is put by its owner's side
            on.discard();
            dismiss(player);
        } else {
            on.setCollared(true);
        }
        return true;
    }

    /** Somebody who is not tamed with dreams goes with this dreamer of their own will, and is their companion from now on. */
    public static void joins(ServerPlayerEntity player, Dreamer d, String which) {
        if (which.equals(KINDS[CompanionEntity.BOGEY])) {
            com.windykindy49.dreamrift.bed.Bogle.joins(player, d);
        }
        if (player != null) {
            dismiss(player);
        }
    }

    /** A companion is touched. Returns whether anything came of it. */
    public static boolean interact(ServerPlayerEntity player, CompanionEntity e, Hand hand) {
        if (hand != Hand.MAIN_HAND) {
            return false;
        }
        ItemStack held = player.getMainHandStack();
        Dreamer d = DreamerState.of(player);
        int kind = e.getKind();
        if (held.isOf(ModItems.COMPANION_COLLAR)) {
            return collar(player, e);
        }
        if (e.isWild()) {
            if (held.isOf(ModItems.DREAM)) {
                return feed(player, kind, e) > 0;
            }
            Sonnik.learn(player, "companions");
            player.sendMessage(Text.translatable(tamed(d, kind) ? "message.dreamrift.companion.knows" : "message.dreamrift.companion.wild", name(kind)), true);
            return true;
        }
        if (!player.getUuid().equals(e.getOwner())) {
            return false;
        }
        if (kind == CompanionEntity.BOGEY && com.windykindy49.dreamrift.bed.night.Bogeyman.asked(player)) {
            return true;
        }
        if (kind == CompanionEntity.SHEEP && held.isOf(Items.SHEARS)) {
            return shear(player, e, held);
        }
        if (kind == CompanionEntity.CALF && Plane.is(player.getWorld())) {
            return carry(player, d);
        }
        player.getServerWorld().spawnParticles(ParticleTypes.HEART, e.getX(), e.getY() + e.getHeight() + 0.2, e.getZ(), 1, 0.1, 0.1, 0.1, 0.0);
        return true;
    }

    /** The sheep is shorn: cloud wool, once between two full sleeps. */
    public static boolean shear(ServerPlayerEntity player, CompanionEntity sheep, ItemStack shears) {
        Dreamer d = DreamerState.of(player);
        if (d.memory.getBoolean("sheep_shorn")) {
            player.sendMessage(Text.translatable("message.dreamrift.companion.shorn"), true);
            return false;
        }
        d.memory.putBoolean("sheep_shorn", true);
        sheep.setShorn(true);
        ServerWorld world = player.getServerWorld();
        ItemEntity wool = new ItemEntity(world, sheep.getX(), sheep.getY() + 0.4, sheep.getZ(), new ItemStack(ModItems.CLOUD_WOOL, 1 + world.random.nextInt(2)));
        wool.setPickupDelay(10);
        world.spawnEntity(wool);
        world.playSound(null, sheep.getBlockPos(), ModSounds.SHEEP_SHEAR, SoundCategory.NEUTRAL, 1.0F, 1.0F);
        shears.damage(1, player, p -> p.sendToolBreakStatus(Hand.MAIN_HAND));
        d.bump("sheep_shorn", 1);
        return true;
    }

    /** On the plane the calf grows for a little while and carries its owner over the void the way they face. */
    public static boolean carry(ServerPlayerEntity player, Dreamer d) {
        ServerWorld plane = player.getServerWorld();
        if (d.memory.contains("calf_ferry") && plane.getTime() - d.memory.getLong("calf_ferry") < FERRY_REST && plane.getTime() >= d.memory.getLong("calf_ferry")) {
            player.sendMessage(Text.translatable("message.dreamrift.companion.calf_tired"), true);
            return false;
        }
        SkyWhaleEntity whale = PlaneLife.ferry(plane, player, player.getHorizontalFacing());
        if (whale == null) {
            player.sendMessage(Text.translatable("message.dreamrift.whale.nowhere"), true);
            return false;
        }
        d.memory.putLong("calf_ferry", plane.getTime());
        d.bump("calf_ferries", 1);
        player.sendMessage(Text.translatable("message.dreamrift.companion.calf_grows"), true);
        return true;
    }

    /** A companion is struck: it scatters, and is back after its owner's next full sleep. */
    public static void scatter(CompanionEntity e) {
        if (!(e.getWorld() instanceof ServerWorld world) || e.getOwner() == null) {
            return;
        }
        ServerPlayerEntity owner = world.getServer().getPlayerManager().getPlayer(e.getOwner());
        Dreamer d = DreamerState.peek(world.getServer(), e.getOwner());
        if (d != null) {
            d.memory.putBoolean("companion_away", true);
        }
        world.spawnParticles(ModParticles.DREAM_DUST, e.getX(), e.getY() + 0.3, e.getZ(), 40, 0.4, 0.4, 0.4, 0.08);
        world.playSound(null, e.getBlockPos(), ModSounds.COMPANION_SCATTER, SoundCategory.NEUTRAL, 1.0F, 1.0F);
        if (owner != null) {
            owner.sendMessage(Text.translatable("message.dreamrift.companion.scattered", name(e.getKind())), true);
            dismiss(owner);
        } else {
            e.discard();
        }
    }

    /** A full sleep is slept: a scattered companion is back, a shorn sheep has its wool again. */
    public static void onFullSleep(ServerPlayerEntity player, Dreamer d) {
        if (away(d) && kind(d) >= 0) {
            player.sendMessage(Text.translatable("message.dreamrift.companion.back", name(kind(d))), false);
        }
        d.memory.putBoolean("companion_away", false);
        d.memory.remove("sheep_shorn");
    }

    /** Whether noise is less likely to wake this sleeper: a cloud sheep in a collar lies by them, and it is night. */
    public static boolean muffles(MinecraftServer server, UUID sleeper) {
        Dreamer d = DreamerState.peek(server, sleeper);
        return d != null && kind(d) == CompanionEntity.SHEEP && collared(d) && !away(d) && night(server);
    }

    // ------------------------------------------------------------------------------------------------ keeping them where they belong

    private static void dismiss(ServerPlayerEntity player) {
        dim(player);
        CompanionEntity with = WITH.remove(player.getUuid());
        if (with != null) {
            with.discard();
        }
        LEAD.remove(player.getUuid());
    }

    private static void tick(MinecraftServer server) {
        int ticks = server.getTicks();
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            Dreamer d = DreamerState.peek(server, player.getUuid());
            if (d == null || !d.awakened) {
                continue;
            }
            int kind = kind(d);
            boolean dreaming = SleepManager.isDreaming(player);
            boolean here = kind >= 0 && !away(d) && !player.isSpectator() && player.isAlive() && (dreaming || collared(d) && !d.asleep);
            CompanionEntity with = WITH.get(player.getUuid());
            if (!here) {
                if (with != null || LIGHTS.containsKey(player.getUuid())) {
                    dismiss(player);
                }
                // a light left burning when the world was last shut is put out
                if (ticks % 200 == 0 && d.memory.contains("companion_light")) {
                    stale(server, d);
                }
                continue;
            }
            boolean spark = !dreaming && !night(server);
            if (with == null || with.isRemoved() || with.getWorld() != player.getWorld() || with.getKind() != kind) {
                dismiss(player);
                with = ModEntities.COMPANION.create(player.getWorld());
                with.setKind(kind);
                with.setOwner(player.getUuid());
                Vec3d at = place(player, with, dreaming, spark);
                with.refreshPositionAndAngles(at.x, at.y, at.z, player.getYaw(), 0.0F);
                player.getWorld().spawnEntity(with);
                WITH.put(player.getUuid(), with);
            }
            with.setSpark(spark);
            with.setCollared(collared(d));
            with.setShorn(kind != CompanionEntity.BOGEY && d.memory.getBoolean("sheep_shorn"));
            with.setGoal(place(player, with, dreaming, spark));
            if (kind == CompanionEntity.BOGEY) {
                with.setLarge(spark ? 0.0F : com.windykindy49.dreamrift.bed.Bogle.size(player));
                if (!spark) {
                    com.windykindy49.dreamrift.bed.Bogle.tends(player, d, with, ticks);
                }
            }
            if (spark) {
                dim(player);
                LEAD.remove(player.getUuid());
            } else if (dreaming) {
                dim(player);
                inDream(player, d, with, ticks);
            } else {
                awake(player, d, with, ticks);
            }
        }
        if (ticks % 100 == 0) {
            WITH.entrySet().removeIf(e -> {
                if (server.getPlayerManager().getPlayer(e.getKey()) == null) {
                    e.getValue().discard();
                    return true;
                }
                return false;
            });
            WILD.values().removeIf(Entity::isRemoved);
            wild(server);
        }
    }

    /** Where a companion is to be: by its owner's shoulder, over their head, at their heel; or out ahead, when it is leading them somewhere. */
    private static Vec3d place(ServerPlayerEntity player, CompanionEntity with, boolean dreaming, boolean spark) {
        double yaw = player.getYaw() * Math.PI / 180.0;
        // the way the owner faces, and their right hand
        double fx = -Math.sin(yaw), fz = Math.cos(yaw), rx = -fz, rz = fx;
        double bob = Math.sin((player.age + with.getId() * 7) * 0.09) * 0.08;
        if (spark) {
            return new Vec3d(player.getX() + rx * 0.42 - fx * 0.1, player.getY() + 1.5 + bob * 0.5, player.getZ() + rz * 0.42 - fz * 0.1);
        }
        Vec3d lead = LEAD.get(player.getUuid());
        if (lead != null) {
            Vec3d to = lead.subtract(player.getPos());
            double far = Math.sqrt(to.x * to.x + to.z * to.z);
            if (far > 5.0) {
                double ahead = Math.min(4.0, far - 1.0);
                return new Vec3d(player.getX() + to.x / far * ahead, player.getY() + (with.getKind() == CompanionEntity.SHEEP ? 0.35 : 1.5) + bob, player.getZ() + to.z / far * ahead);
            }
        }
        return switch (with.getKind()) {
            // each keeps where its owner can see it without its being in the way: a little ahead, and off to one side or overhead
            case CompanionEntity.CALF -> new Vec3d(player.getX() + fx * 2.2 + rx * 0.9, player.getY() + 2.7 + bob * 2.0, player.getZ() + fz * 2.2 + rz * 0.9);
            case CompanionEntity.SHEEP -> new Vec3d(player.getX() + rx * 1.7 + fx * 2.2, player.getY() + 0.35 + bob, player.getZ() + rz * 1.7 + fz * 2.2);
            // (he goes on the floor, and where he stands while he is large he stands)
            case CompanionEntity.BOGEY -> com.windykindy49.dreamrift.bed.Bogle.stands(player) != null ? com.windykindy49.dreamrift.bed.Bogle.stands(player)
                : new Vec3d(player.getX() - rx * 1.5 + fx * 1.8, player.getY() + Math.abs(Math.sin((player.age + with.getId() * 7) * 0.13)) * 0.06, player.getZ() - rz * 1.5 + fz * 1.8);
            case CompanionEntity.NIGHTMARELING -> new Vec3d(player.getX() - rx * 1.6 + fx * 2.1, player.getY() + 0.25 + bob, player.getZ() - rz * 1.6 + fz * 2.1);
            default -> new Vec3d(player.getX() + rx * 1.2 + fx * 1.9, player.getY() + 1.35 + bob, player.getZ() + rz * 1.2 + fz * 1.9);
        };
    }

    /** What a companion does in a dream: the firefly leads to the nearest rift, the sheep finds lodes of dreams, the nightmareling smells out the rule of a nightmare. */
    private static void inDream(ServerPlayerEntity player, Dreamer d, CompanionEntity with, int ticks) {
        ServerWorld world = player.getServerWorld();
        if (ticks % 40 != 0) {
            return;
        }
        switch (with.getKind()) {
            case CompanionEntity.FIREFLY -> {
                RiftEntity nearest = null;
                for (RiftEntity rift : world.getEntitiesByClass(RiftEntity.class, player.getBoundingBox().expand(128.0, 24.0, 128.0), r -> r.isAlive() && r.getKind() <= RiftEntity.RETURN)) {
                    if (nearest == null || rift.squaredDistanceTo(player) < nearest.squaredDistanceTo(player)) {
                        nearest = rift;
                    }
                }
                lead(player, nearest == null ? null : nearest.getPos());
            }
            case CompanionEntity.SHEEP -> {
                BlockPos at = player.getBlockPos(), best = null;
                for (BlockPos pos : BlockPos.iterate(at.add(-20, -6, -20), at.add(20, 6, 20))) {
                    if (world.getBlockState(pos).isOf(ModBlocks.DREAM_LODE) && (best == null || pos.getSquaredDistance(at) < best.getSquaredDistance(at))) {
                        best = pos.toImmutable();
                    }
                }
                lead(player, best == null ? null : Vec3d.ofCenter(best));
                if (best != null) {
                    world.spawnParticles(player, ModParticles.DREAM_DUST, true, best.getX() + 0.5, best.getY() + 1.4, best.getZ() + 0.5, 4, 0.15, 0.4, 0.15, 0.0);
                }
            }
            case CompanionEntity.NIGHTMARELING -> {
                LEAD.remove(player.getUuid());
                Nightmares.Session s = Nightmares.of(player.getUuid());
                if (s != null && !s.solved && !s.driven && d.memory.getLong("nightmareling_hint") != d.sleepStart + 1) {
                    for (Fear f : s.rules) {
                        if (!s.done.contains(f)) {
                            d.memory.putLong("nightmareling_hint", d.sleepStart + 1);
                            player.sendMessage(Text.translatable("message.dreamrift.companion.hint", Text.translatable("fear.dreamrift." + f.id + ".hint")), false);
                            world.playSound(null, with.getBlockPos(), ModSounds.NIGHTMARELING_CHITTER, SoundCategory.NEUTRAL, 1.0F, 1.0F);
                            break;
                        }
                    }
                }
            }
            default -> LEAD.remove(player.getUuid());
        }
    }

    private static void lead(ServerPlayerEntity player, Vec3d to) {
        if (to == null) {
            LEAD.remove(player.getUuid());
        } else {
            LEAD.put(player.getUuid(), to);
        }
    }

    /** What a companion does in the waking world by night. */
    private static void awake(ServerPlayerEntity player, Dreamer d, CompanionEntity with, int ticks) {
        ServerWorld world = player.getServerWorld();
        switch (with.getKind()) {
            case CompanionEntity.FIREFLY -> {
                if (ticks % 4 == 0) {
                    light(player, d, with);
                }
                if (ticks % 60 == 0) {
                    // it shows the nearest sleeper: it leans that way, and a thread of sparks runs from it
                    Entity nearest = null;
                    for (Entity e : world.getOtherEntities(player, player.getBoundingBox().expand(48.0, 16.0, 48.0), e -> e.isAlive() && asleep(e, player))) {
                        if (nearest == null || e.squaredDistanceTo(player) < nearest.squaredDistanceTo(player)) {
                            nearest = e;
                        }
                    }
                    lead(player, nearest == null ? null : nearest.getPos());
                    if (nearest != null) {
                        Vec3d from = with.getPos(), way = nearest.getPos().add(0.0, 0.5, 0.0).subtract(from);
                        double far = way.length();
                        for (int n = 1; n <= 8 && far > 1.0; n++) {
                            Vec3d at = from.add(way.multiply(Math.min(1.0, n * 0.6 / far)));
                            world.spawnParticles(player, ModParticles.DREAM_DUST, true, at.x, at.y + 0.2, at.z, 1, 0.02, 0.02, 0.02, 0.0);
                        }
                    }
                }
            }
            case CompanionEntity.CALF -> {
                LEAD.remove(player.getUuid());
                long tonight = Nights.night(world.getServer()) + 1;
                if (player.fallDistance > 4.5F && !player.isOnGround() && !player.isFallFlying() && !player.getAbilities().flying && !player.isTouchingWater()
                    && d.memory.getLong("calf_caught") != tonight) {
                    // once a night it gets under its owner as they fall
                    d.memory.putLong("calf_caught", tonight);
                    d.bump("calf_catches", 1);
                    player.fallDistance = 0.0F;
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 100, 0, true, false, true));
                    with.setPosition(player.getX(), player.getY() - 0.8, player.getZ());
                    world.playSound(null, player.getBlockPos(), ModSounds.CALF_CATCH, SoundCategory.NEUTRAL, 1.0F, 1.0F);
                    world.spawnParticles(ModParticles.DREAM_DUST, player.getX(), player.getY() - 0.3, player.getZ(), 24, 0.6, 0.2, 0.6, 0.03);
                    player.sendMessage(Text.translatable("message.dreamrift.companion.calf_caught"), true);
                }
            }
            case CompanionEntity.NIGHTMARELING -> {
                LEAD.remove(player.getUuid());
                if (ticks % 10 == 0) {
                    for (HostileEntity mob : world.getEntitiesByClass(HostileEntity.class, player.getBoundingBox().expand(MOB_FEAR), m -> m.isAlive() && m.getMaxHealth() <= 20.0F)) {
                        if (mob.getTarget() == player) {
                            mob.setTarget(null);
                        }
                        shy(mob, player);
                    }
                }
            }
            default -> LEAD.remove(player.getUuid());
        }
        if (with.getKind() != CompanionEntity.FIREFLY) {
            dim(player);
        }
    }

    /** A foe goes off from this player: straight away, and where a wall or a drop is in the way, slantwise. */
    public static void shy(HostileEntity mob, ServerPlayerEntity player) {
        double x = mob.getX() - player.getX(), z = mob.getZ() - player.getZ(), far = Math.max(0.1, Math.sqrt(x * x + z * z));
        for (float turn : new float[]{0.0F, 0.8F, -0.8F, 1.5F, -1.5F}) {
            double c = Math.cos(turn), s = Math.sin(turn);
            net.minecraft.entity.ai.pathing.Path way = mob.getNavigation().findPathTo(mob.getX() + (x * c - z * s) / far * 8.0, mob.getY(), mob.getZ() + (x * s + z * c) / far * 8.0, 1);
            if (way != null && way.getEnd() != null && Math.sqrt(player.squaredDistanceTo(way.getEnd().getPos())) > far + 1.5 && mob.getNavigation().startMovingAlong(way, 1.25)) {
                return;
            }
        }
    }

    /** Whether a creature is asleep in the waking world: a body of a dreamer other than the one asking, a villager in bed, anything that slumbers. */
    private static boolean asleep(Entity e, ServerPlayerEntity asking) {
        if (e instanceof SleepingBodyEntity body) {
            return !asking.getUuid().equals(body.getOwner());
        }
        return e instanceof VillagerEntity v && v.isSleeping() || e instanceof LivingEntity && Slumber.sleeps(e);
    }

    // ------------------------------------------------------------------------------------------------ the light of the firefly

    private static void light(ServerPlayerEntity owner, Dreamer d, CompanionEntity firefly) {
        ServerWorld world = owner.getServerWorld();
        BlockPos pos = firefly.getBlockPos();
        Lit was = LIGHTS.get(owner.getUuid());
        if (was != null && was.world() == world.getRegistryKey() && was.pos().equals(pos)) {
            return;
        }
        dim(owner);
        if (world.getBlockState(pos).isAir()) {
            world.setBlockState(pos, Blocks.LIGHT.getDefaultState().with(LightBlock.LEVEL_15, 12), 3);
            LIGHTS.put(owner.getUuid(), new Lit(world.getRegistryKey(), pos.toImmutable()));
            d.memory.putLong("companion_light", pos.asLong());
            d.memory.putString("companion_light_world", world.getRegistryKey().getValue().toString());
        }
    }

    /** Puts out the light the firefly of this player gave where it last was. */
    private static void dim(ServerPlayerEntity owner) {
        Lit was = LIGHTS.remove(owner.getUuid());
        if (was == null) {
            return;
        }
        ServerWorld world = owner.getServer().getWorld(was.world());
        if (world != null && world.getBlockState(was.pos()).isOf(Blocks.LIGHT)) {
            world.setBlockState(was.pos(), Blocks.AIR.getDefaultState(), 3);
        }
        Dreamer d = DreamerState.peek(owner.getServer(), owner.getUuid());
        if (d != null) {
            d.memory.remove("companion_light");
            d.memory.remove("companion_light_world");
        }
    }

    private static void stale(MinecraftServer server, Dreamer d) {
        ServerWorld world = server.getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(d.memory.getString("companion_light_world"))));
        BlockPos pos = BlockPos.fromLong(d.memory.getLong("companion_light"));
        if (world != null && world.getBlockState(pos).isOf(Blocks.LIGHT)) {
            world.setBlockState(pos, Blocks.AIR.getDefaultState(), 3);
        }
        d.memory.remove("companion_light");
        d.memory.remove("companion_light_world");
    }

    // ------------------------------------------------------------------------------------------------ the wild ones

    /** Puts the wild ones where they live, near whoever is there to meet them. */
    private static void wild(MinecraftServer server) {
        ServerWorld plane = Plane.world(server), dreams = DreamWorld.world(server);
        long night = Nights.night(server);
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            if (!SleepManager.isDreaming(player)) {
                continue;
            }
            Dreamer d = DreamerState.of(player);
            if (player.getWorld() == plane) {
                // a cloud sheep in every other grove
                int x = player.getBlockX(), z = player.getBlockZ();
                for (PlaneField.Island island : PlaneField.islands(x - 56, z - 56, x + 56, z + 56)) {
                    long key = BlockPos.asLong(island.x(), 1, island.z());
                    if (island.kind() != PlaneField.GROVE || (PlaneField.hash(island.seed() + 83, (int)night, 5) & 1L) != 0L || WILD.containsKey(key)
                        || !plane.isChunkLoaded(island.x() >> 4, island.z() >> 4)) {
                        continue;
                    }
                    BlockPos spot = grazing(plane, island);
                    if (spot != null) {
                        WILD.put(key, wildOne(plane, CompanionEntity.SHEEP, new Vec3d(spot.getX() + 0.5, spot.getY() + 0.3, spot.getZ() + 0.5), 0));
                    }
                }
                // a calf by every whale of the migration
                for (SkyWhaleEntity whale : plane.getEntitiesByClass(SkyWhaleEntity.class, player.getBoundingBox().expand(140.0, 40.0, 140.0), w -> w.migrant && w.isAlive())) {
                    long key = BlockPos.asLong(whale.getId(), 2, 0);
                    if (!WILD.containsKey(key)) {
                        WILD.put(key, wildOne(plane, CompanionEntity.CALF, whale.getPos().add(0.0, 4.5, 0.0), whale.getId()));
                    }
                }
            } else if (player.getWorld() == dreams && Garden.inOwn(player, d) && nightmarelingDue(d)) {
                long key = BlockPos.asLong(d.plot, 3, 0);
                if (!WILD.containsKey(key)) {
                    BlockPos o = DreamWorld.origin(d.plot);
                    BlockPos spot = null;
                    for (BlockPos p : BlockPos.iterate(o.add(-4, -1, -4), o.add(4, 2, 4))) {
                        if (p.getSquaredDistance(o) >= 5.0 && dreams.getBlockState(p).isAir() && dreams.getBlockState(p.up()).isAir() && !dreams.getBlockState(p.down()).getCollisionShape(dreams, p.down()).isEmpty()
                            && (spot == null || p.getSquaredDistance(o) < spot.getSquaredDistance(o))) {
                            spot = p.toImmutable();
                        }
                    }
                    if (spot != null) {
                        WILD.put(key, wildOne(dreams, CompanionEntity.NIGHTMARELING, new Vec3d(spot.getX() + 0.5, spot.getY() + 0.25, spot.getZ() + 0.5), 0));
                    }
                }
            }
        }
    }

    /** Whether a nightmareling waits in this dreamer's own dream: a nightmare of theirs was untied in this sleep or the last, or they fed one in the last. */
    public static boolean nightmarelingDue(Dreamer d) {
        if (tamed(d, CompanionEntity.NIGHTMARELING)) {
            return false;
        }
        long now = sleepNo(d);
        NbtCompound t = d.memory.getCompound("tame." + KINDS[CompanionEntity.NIGHTMARELING]);
        return d.memory.contains("nightmareling_due") && now - d.memory.getLong("nightmareling_due") <= 1L || t.getInt("n") > 0 && now - t.getLong("sleep") <= 1L;
    }

    /** A nightmare of this dreamer's is untied: a nightmareling will wait in their own dream. */
    public static void onNightmareSolved(Dreamer d) {
        d.memory.putLong("nightmareling_due", sleepNo(d));
    }

    /** A spot of open ground on a grove for a sheep to keep to: near the middle, not under a tree. */
    private static BlockPos grazing(ServerWorld plane, PlaneField.Island island) {
        int top = PlaneField.level(island) + 1;
        BlockPos best = null;
        for (BlockPos p : BlockPos.iterate(island.x() - 4, top, island.z() - 4, island.x() + 4, top, island.z() + 4)) {
            if (!island.covers(p.getX(), p.getZ()) || PlaneField.stream(p.getX(), p.getZ()) || plane.getBlockState(p.down()).getCollisionShape(plane, p.down()).isEmpty()
                || !plane.getBlockState(p).getCollisionShape(plane, p).isEmpty() || !plane.getBlockState(p.up()).isAir() || !plane.getBlockState(p.up(2)).isAir()) {
                continue;
            }
            if (best == null || p.getSquaredDistance(island.x(), top, island.z()) < best.getSquaredDistance(island.x(), top, island.z())) {
                best = p.toImmutable();
            }
        }
        return best;
    }

    /** Puts a wild creature at a spot. */
    public static CompanionEntity wildOne(ServerWorld world, int kind, Vec3d at, int beside) {
        CompanionEntity e = ModEntities.COMPANION.create(world);
        e.setKind(kind);
        e.setAnchor(at);
        e.beside = beside;
        e.refreshPositionAndAngles(at.x, at.y, at.z, world.random.nextFloat() * 360.0F, 0.0F);
        world.spawnEntity(e);
        return e;
    }

    /** For checks: forgets who is with whom, and takes every companion and wild one away. */
    public static void reset(MinecraftServer server) {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            dismiss(player);
        }
        WILD.values().forEach(Entity::discard);
        WILD.clear();
    }
}
