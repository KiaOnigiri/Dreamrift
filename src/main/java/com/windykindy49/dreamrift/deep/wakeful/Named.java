package com.windykindy49.dreamrift.deep.wakeful;

import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.wakeful.Wake.Kind;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.CropBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.NetherWartBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Tameable;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.MerchantEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

/**
 * What a thing does that has its true name. He who lies at the bottom of the deep says it in his sleep when a thing with three memories is laid in his open hand. From then on it does, for its owner alone, one
 * thing more, that no other thing does: which, goes by what sort of thing it is. Whoever does not want it just now holds the key for sneaking.
 */
public final class Named {
    /** A blow of such a sword is felt by its kin: how much of it, in hundredths, and how far off, in blocks. */
    public static int KIN = 25, KIN_REACH = 6;
    /** How many logs an axe fells after the first, how much ore a pickaxe takes out after the first, and how deep a shovel goes at once. */
    public static int TREE = 160, VEIN = 24, DEEP = 3;
    /** How long a hoe rests that has made what stands about ripen, in seconds. */
    public static int RIPENS = 20;
    /** By how many degrees a tick an arrow bends to a foe; for how long a bolt holds one, in ticks, and how long that one is let alone then. */
    public static int BENDS = 4, HOLDS = 40, HOLDS_RESTS = 160;
    /** How much of what it has caught a shield gives back at the most. */
    public static int SHOVES = 20;
    /** How far a helmet sees the living behind walls, in blocks. */
    public static int SEES = 16;
    /** How long wings rest that have lifted one from the ground, in seconds; which catch of a rod is a treasure. */
    public static int SOARS = 30, SEVENTH = 7;

    private record Fells(UUID who, ServerWorld world, ItemStack with, Block what, ArrayDeque<BlockPos> next, int atOnce) {
    }

    private record Drags(LivingEntity what, UUID to, int[] left) {
    }

    /** What a named thing does of itself does not begin all over again. */
    private static boolean busy;
    private static final List<Fells> FELLS = new ArrayList<>();
    private static final Map<UUID, Integer> RIPENED = new HashMap<>(), SOARED = new HashMap<>(), LEAPT = new HashMap<>();
    private static final List<PersistentProjectileEntity> BENDING = new ArrayList<>();
    private static final Map<LivingEntity, Integer> HELD = new HashMap<>();
    private static final List<Drags> DRAGGED = new ArrayList<>();
    private static final Map<UUID, Float> STORED = new HashMap<>();
    private static final Set<UUID> SNEAKS = new HashSet<>();
    private static final Map<UUID, Long> DAYS = new HashMap<>();
    private static final Map<UUID, Integer> RISES = new HashMap<>();

    private Named() {
    }

    static void init() {
        ServerLivingEntityEvents.ALLOW_DEATH.register((who, source, amount) -> !(who instanceof ServerPlayerEntity p) || !holds(p, source));
    }

    static void leave() {
        FELLS.clear();
        RIPENED.clear();
        SOARED.clear();
        LEAPT.clear();
        BENDING.clear();
        HELD.clear();
        DRAGGED.clear();
        STORED.clear();
        SNEAKS.clear();
        DAYS.clear();
        RISES.clear();
        busy = false;
    }

    // ---- the name
    /** By what it has lived through most: one name for each of the things that can be remembered. */
    public static Memories name(ItemStack stack, Things.Thing t) {
        Kind kind = Kind.of(stack);
        Memories best = null;
        double most = 0.0;
        for (Memories m : Memories.values()) {
            double much = m.suits(kind) ? t.count(m.counts) / (double)Math.max(1, m.least) : 0.0;
            if (much > most) {
                most = much;
                best = m;
            }
        }
        return best != null ? best : t.memories.isEmpty() ? Memories.HOME : Memories.of(t.memories.get(0));
    }

    /** Whether it has a name, is of that sort, and this is the one it knows. Asked on both sides. */
    public static boolean is(Entity who, ItemStack stack, Kind kind) {
        return !stack.isEmpty() && Wake.name(stack) != null && Wake.owns(who, stack) && Kind.of(stack) == kind;
    }

    /** What a thing of this sort does that has its name, with the numbers that are in it. */
    public static net.minecraft.text.Text tells(Kind kind) {
        String key = "named.dreamrift.deep." + kind.name().toLowerCase(java.util.Locale.ROOT);
        return switch (kind) {
            case SWORD -> net.minecraft.text.Text.translatable(key, KIN, KIN_REACH);
            case PICKAXE -> net.minecraft.text.Text.translatable(key, VEIN);
            case SHOVEL -> net.minecraft.text.Text.translatable(key, DEEP);
            case HOE -> net.minecraft.text.Text.translatable(key, RIPENS);
            case CROSSBOW -> net.minecraft.text.Text.translatable(key, HOLDS / 20);
            case SHIELD -> net.minecraft.text.Text.translatable(key, SHOVES);
            case HELMET -> net.minecraft.text.Text.translatable(key, SEES);
            case ELYTRA -> net.minecraft.text.Text.translatable(key, SOARS);
            case ROD -> net.minecraft.text.Text.translatable(key, SEVENTH);
            default -> net.minecraft.text.Text.translatable(key);
        };
    }

    static boolean busy() {
        return busy;
    }

    // ---- a sword: whoever is of the same kind feels it too
    static void struck(ServerPlayerEntity by, LivingEntity target, DamageSource source, float amount) {
        if (busy || source.getSource() != by || target.hurtTime > 0 || amount <= 0.0F || !is(by, by.getMainHandStack(), Kind.SWORD)) {
            return;
        }
        busy = true;
        try {
            for (LivingEntity e : by.getWorld().getEntitiesByClass(LivingEntity.class, target.getBoundingBox().expand(KIN_REACH), e -> e != target && e.isAlive() && e.getType() == target.getType() && !spared(e)
                && e.squaredDistanceTo(target) <= KIN_REACH * KIN_REACH)) {
                if (e.damage(by.getDamageSources().playerAttack(by), amount * KIN / 100.0F)) {
                    by.getServerWorld().spawnParticles(DeepThings.MOTE, e.getX(), e.getBodyY(0.6), e.getZ(), 5, 0.25, 0.3, 0.25, 0.01);
                }
            }
        } finally {
            busy = false;
        }
    }

    private static boolean spared(LivingEntity e) {
        return e instanceof PlayerEntity || e instanceof MerchantEntity || e.hasCustomName() || e instanceof Tameable t && t.getOwnerUuid() != null;
    }

    // ---- an axe, a pickaxe, a shovel: all of it at once
    /** One block has been taken out with it. */
    static void broke(ServerPlayerEntity p, ServerWorld world, BlockPos pos, BlockState state, ItemStack tool, Kind kind) {
        if (busy || p.isSneaking() || Wake.name(tool) == null || !Wake.owns(p, tool)) {
            return;
        }
        ArrayDeque<BlockPos> next = null;
        int once = 1;
        if (kind == Kind.AXE && state.isIn(BlockTags.LOGS)) {
            next = tree(world, pos, state);
            once = 3;
        } else if (kind == Kind.PICKAXE && Works.ore(state)) {
            next = vein(world, pos, state);
            once = 2;
        } else if (kind == Kind.SHOVEL && state.isIn(BlockTags.SHOVEL_MINEABLE)) {
            Vec3d look = p.getRotationVec(1.0F);
            Direction way = Direction.getFacing(look.x, look.y, look.z);
            next = new ArrayDeque<>();
            for (int i = 1; i < DEEP; i++) {
                if (!world.getBlockState(pos.offset(way, i)).isIn(BlockTags.SHOVEL_MINEABLE)) {
                    break;
                }
                next.add(pos.offset(way, i));
            }
        }
        if (next != null && !next.isEmpty()) {
            FELLS.add(new Fells(p.getUuid(), world, tool, state.getBlock(), next, once));
        }
    }

    /** The logs that hold together over the cut, from below upwards; none if no leaves have grown on them, for then somebody has built that. */
    private static ArrayDeque<BlockPos> tree(ServerWorld world, BlockPos from, BlockState state) {
        List<BlockPos> logs = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>(Set.of(from));
        ArrayDeque<BlockPos> ask = new ArrayDeque<>(List.of(from));
        boolean grown = false;
        while (!ask.isEmpty() && logs.size() < TREE) {
            BlockPos at = ask.poll();
            for (BlockPos q : BlockPos.iterate(at.add(-1, 0, -1), at.add(1, 1, 1))) {
                if (q.getY() < from.getY() || seen.size() > 4000 || !seen.add(q.toImmutable())) {
                    continue;
                }
                BlockState s = world.getBlockState(q);
                if (s.isOf(state.getBlock())) {
                    logs.add(q.toImmutable());
                    ask.add(q.toImmutable());
                } else {
                    grown |= s.isIn(BlockTags.LEAVES) && !(s.contains(LeavesBlock.PERSISTENT) && s.get(LeavesBlock.PERSISTENT)) || s.isIn(BlockTags.WART_BLOCKS);
                }
            }
        }
        logs.sort(java.util.Comparator.comparingInt(BlockPos::getY));
        return grown ? new ArrayDeque<>(logs) : null;
    }

    private static String ore(BlockState s) {
        return Registries.BLOCK.getId(s.getBlock()).toString().replace("deepslate_", "");
    }

    private static ArrayDeque<BlockPos> vein(ServerWorld world, BlockPos from, BlockState state) {
        String what = ore(state);
        ArrayDeque<BlockPos> out = new ArrayDeque<>(), ask = new ArrayDeque<>(List.of(from));
        Set<BlockPos> seen = new HashSet<>(Set.of(from));
        while (!ask.isEmpty() && out.size() < VEIN) {
            BlockPos at = ask.poll();
            for (BlockPos q : BlockPos.iterate(at.add(-1, -1, -1), at.add(1, 1, 1))) {
                if (out.size() >= VEIN || !seen.add(q.toImmutable())) {
                    continue;
                }
                BlockState s = world.getBlockState(q);
                if (!s.isAir() && ore(s).equals(what)) {
                    out.add(q.toImmutable());
                    ask.add(q.toImmutable());
                }
            }
        }
        return out;
    }

    /** A few of them a tick, each as if one had taken it out oneself. */
    private static void fells(MinecraftServer server) {
        for (Iterator<Fells> it = FELLS.iterator(); it.hasNext();) {
            Fells f = it.next();
            ServerPlayerEntity p = server.getPlayerManager().getPlayer(f.who);
            if (p == null || p.getWorld() != f.world || p.getMainHandStack() != f.with || f.next.isEmpty()) {
                it.remove();
                continue;
            }
            busy = true;
            try {
                for (int i = 0; i < f.atOnce && !f.next.isEmpty(); i++) {
                    BlockPos at = f.next.poll();
                    BlockState s = f.world.getBlockState(at);
                    boolean same = s.isOf(f.what) || ore(s).equals(ore(f.what.getDefaultState())) || s.isIn(BlockTags.SHOVEL_MINEABLE) && Kind.of(f.with) == Kind.SHOVEL;
                    // (it is not worn out to nothing by what one has not struck oneself)
                    if (f.with.isDamageable() && f.with.getMaxDamage() - f.with.getDamage() <= 2) {
                        f.next.clear();
                    } else if (same && at.isWithinDistance(p.getPos(), 48.0) && f.world.canPlayerModifyAt(p, at)) {
                        // (the game asks whether one may dig there only of what one strikes oneself: about the spawn of a server, say, one may not)
                        p.interactionManager.tryBreakBlock(at);
                        f.world.syncWorldEvent(net.minecraft.world.WorldEvents.BLOCK_BROKEN, at, Block.getRawIdFromState(s));
                    }
                }
            } finally {
                busy = false;
            }
        }
    }

    // ---- a hoe: what stands about ripens
    static void reaped(ServerPlayerEntity p, ServerWorld world, BlockPos pos, ItemStack tool) {
        int now = p.getServer().getTicks();
        if (p.isSneaking() || !is(p, tool, Kind.HOE) || now < RIPENED.getOrDefault(p.getUuid(), 0)) {
            return;
        }
        boolean any = false;
        for (BlockPos q : BlockPos.iterate(pos.add(-2, 0, -2), pos.add(2, 0, 2))) {
            BlockState s = world.getBlockState(q), then = s.getBlock() instanceof CropBlock crop && !crop.isMature(s) ? crop.withAge(crop.getAge(s) + 1) : s.getBlock() instanceof NetherWartBlock && s.get(NetherWartBlock.AGE) < 3 ? s.with(NetherWartBlock.AGE, s.get(NetherWartBlock.AGE) + 1) : null;
            if (then != null && !q.equals(pos)) {
                world.setBlockState(q, then, Block.NOTIFY_LISTENERS);
                world.syncWorldEvent(net.minecraft.world.WorldEvents.BONE_MEAL_USED, q, 0);
                any = true;
            }
        }
        if (any) {
            RIPENED.put(p.getUuid(), now + RIPENS * 20);
        }
    }

    // ---- what is shot and thrown
    static void loosed(PersistentProjectileEntity shot, ItemStack from, ServerPlayerEntity by) {
        if (shot instanceof TridentEntity) {
            if (is(by, from, Kind.TRIDENT)) {
                byte back = shot.getDataTracker().get(com.windykindy49.dreamrift.mixin.deep.LoyaltyAccessor.dreamrift$loyalty());
                shot.getDataTracker().set(com.windykindy49.dreamrift.mixin.deep.LoyaltyAccessor.dreamrift$loyalty(), (byte)Math.max(3, back));
            }
        } else if (is(by, from, Kind.BOW)) {
            BENDING.add(shot);
        }
    }

    /** An arrow of such a bow bends in its flight to the foe it comes nearest to. */
    private static void bends(PersistentProjectileEntity a) {
        Vec3d v = a.getVelocity();
        double fast = v.length();
        if (a.age < 2 || !(a.getWorld() instanceof ServerWorld world)) {
            return;
        }
        Vec3d way = v.multiply(1.0 / fast);
        LivingEntity best = null;
        double near = Math.cos(Math.toRadians(17.0));
        for (Entity e : world.getOtherEntities(a.getOwner(), a.getBoundingBox().expand(15.0), e -> e instanceof Monster && e instanceof LivingEntity l && l.isAlive())) {
            Vec3d to = e.getBoundingBox().getCenter().subtract(a.getPos());
            double far = to.length(), c = far < 0.1 ? 0.0 : to.dotProduct(way) / far;
            if (far < 15.0 && c > near && world.raycast(new RaycastContext(a.getPos(), e.getBoundingBox().getCenter(), RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, a)).getType() == HitResult.Type.MISS) {
                near = c;
                best = (LivingEntity)e;
            }
        }
        if (best == null || near > 0.99999) {
            return;
        }
        Vec3d to = best.getBoundingBox().getCenter().subtract(a.getPos()).normalize();
        double angle = Math.acos(MathHelper.clamp(near, -1.0, 1.0)), k = Math.min(1.0, Math.toRadians(BENDS) / Math.max(1.0E-4, angle));
        Vec3d now = way.multiply(Math.sin((1.0 - k) * angle)).add(to.multiply(Math.sin(k * angle))).normalize().multiply(fast);
        a.setVelocity(now);
        a.velocityModified = true;
        if (a.age % 2 == 0) {
            world.spawnParticles(DeepThings.MOTE, a.getX(), a.getY(), a.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
        }
    }

    /** Something shot or thrown has hit somebody. */
    static void hit(ServerPlayerEntity by, LivingEntity target, PersistentProjectileEntity shot, ItemStack from) {
        boolean great = !target.canUsePortals() || target.getMaxHealth() >= 200.0F;
        int now = by.getServer().getTicks();
        if (great || target instanceof PlayerEntity && target.isInvulnerable()) {
            return;
        }
        if (shot instanceof TridentEntity) {
            if (is(by, from, Kind.TRIDENT) && DRAGGED.stream().noneMatch(d -> d.what == target)) {
                DRAGGED.add(new Drags(target, by.getUuid(), new int[]{34}));
            }
        } else if (is(by, from, Kind.CROSSBOW) && HELD.getOrDefault(target, -HOLDS_RESTS) + HOLDS_RESTS <= now) {
            HELD.put(target, now + HOLDS);
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, HOLDS, 6, true, false, true), by);
            target.getWorld().playSound(null, target.getBlockPos(), DeepSounds.NAMED_HOLDS, SoundCategory.PLAYERS, 0.8F, 1.0F);
        }
    }

    // ---- a shield: what it has caught it gives back
    static void caught(ServerPlayerEntity p, ItemStack shield, float amount) {
        if (!is(p, shield, Kind.SHIELD)) {
            return;
        }
        float was = STORED.getOrDefault(p.getUuid(), 0.0F), now = Math.min(SHOVES, was + amount);
        STORED.put(p.getUuid(), now);
        if (now >= SHOVES && was < SHOVES) {
            p.getWorld().playSound(null, p.getBlockPos(), DeepSounds.THING_READY, SoundCategory.PLAYERS, 0.8F, 0.7F);
        }
    }

    /** One crouches behind it: out it goes, before one. */
    private static void shoves(ServerPlayerEntity p, ItemStack shield) {
        float much = STORED.getOrDefault(p.getUuid(), 0.0F);
        if (much < 2.0F) {
            return;
        }
        STORED.remove(p.getUuid());
        ServerWorld world = p.getServerWorld();
        Vec3d look = p.getRotationVec(1.0F).multiply(1.0, 0.0, 1.0).normalize();
        world.playSound(null, p.getBlockPos(), DeepSounds.NAMED_SHOVES, SoundCategory.PLAYERS, 0.6F + 0.03F * much, 1.1F - 0.015F * much);
        for (int i = 0; i < 14; i++) {
            double a = (i - 6.5) * 0.13;
            Vec3d way = look.rotateY((float)a);
            world.spawnParticles(ParticleTypes.CLOUD, p.getX() + way.x * 0.8, p.getY() + 0.8, p.getZ() + way.z * 0.8, 0, way.x, 0.05, way.z, 0.5);
        }
        busy = true;
        try {
            for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, p.getBoundingBox().expand(4.5), e -> e != p && e.isAlive() && !spared(e))) {
                Vec3d to = e.getPos().subtract(p.getPos()).multiply(1.0, 0.0, 1.0);
                if (to.length() < 4.5 && (to.length() < 0.6 || to.normalize().dotProduct(look) > 0.25)) {
                    e.damage(p.getDamageSources().playerAttack(p), much);
                    e.takeKnockback(0.5 + much * 0.06, -to.x, -to.z);
                }
            }
        } finally {
            busy = false;
        }
    }

    // ---- what one wears
    /** One would be dead. A breastplate that has a name does not have it, once a day. */
    private static boolean holds(ServerPlayerEntity p, DamageSource source) {
        ItemStack chest = p.getEquippedStack(EquipmentSlot.CHEST);
        if (!is(p, chest, Kind.CHEST) || source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY) || source.isOf(DamageTypes.OUT_OF_WORLD)) {
            return false;
        }
        long day = p.getServer().getOverworld().getTimeOfDay() / 24000L;
        if (Wake.saved(chest) == day) {
            return false;
        }
        Wake.saved(chest, day);
        p.setHealth(2.0F);
        p.timeUntilRegen = 40;
        p.setFireTicks(0);
        p.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 40, 3, true, false, true));
        p.getWorld().playSound(null, p.getBlockPos(), DeepSounds.NAMED_SAVES, SoundCategory.PLAYERS, 1.0F, 1.0F);
        p.getServerWorld().spawnParticles(DeepThings.WARM, p.getX(), p.getBodyY(0.6), p.getZ(), 24, 0.35, 0.5, 0.35, 0.05);
        return true;
    }

    /** One has jumped once more in the air: told by the game of the one who did. */
    public static void leaps(ServerPlayerEntity p) {
        int now = p.getServer().getTicks();
        if (p.isOnGround() || p.hasVehicle() || p.isSpectator() || !is(p, p.getEquippedStack(EquipmentSlot.LEGS), Kind.LEGS) || LEAPT.containsKey(p.getUuid())) {
            return;
        }
        LEAPT.put(p.getUuid(), now);
        p.fallDistance = 0.0F;
        p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(), DeepSounds.NAMED_LEAPS, SoundCategory.PLAYERS, 0.7F, 0.95F + p.getRandom().nextFloat() * 0.1F);
        p.getServerWorld().spawnParticles(ParticleTypes.CLOUD, p.getX(), p.getY(), p.getZ(), 6, 0.25, 0.02, 0.25, 0.02);
    }

    /** Whether these boots run over water: only while one runs. Asked on both sides, and often. */
    public static boolean strides(PlayerEntity p) {
        return p.isSprinting() && !p.isSneaking() && !p.isSubmergedInWater() && is(p, p.getEquippedStack(EquipmentSlot.FEET), Kind.BOOTS);
    }

    /** From the ground into the air, without a rocket: once in a while. */
    public static boolean soars(ServerPlayerEntity p) {
        int now = p.getServer().getTicks();
        if (!p.isOnGround() || !is(p, p.getEquippedStack(EquipmentSlot.CHEST), Kind.ELYTRA) || now < SOARED.getOrDefault(p.getUuid(), 0)) {
            return false;
        }
        SOARED.put(p.getUuid(), now + SOARS * 20);
        RISES.put(p.getUuid(), now + 9);
        Vec3d look = p.getRotationVec(1.0F);
        p.setVelocity(look.x * 0.45, 1.55, look.z * 0.45);
        p.velocityModified = true;
        p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(), DeepSounds.WINGBEAT, SoundCategory.PLAYERS, 1.2F, 0.75F);
        p.getServerWorld().spawnParticles(ParticleTypes.CLOUD, p.getX(), p.getY() + 0.1, p.getZ(), 18, 0.6, 0.05, 0.6, 0.08);
        return true;
    }

    /** How long those wings rest yet, in ticks: for the checks. */
    public static int rests(ServerPlayerEntity p) {
        return Math.max(0, SOARED.getOrDefault(p.getUuid(), 0) - p.getServer().getTicks());
    }

    // ---- an instrument
    /** It does not break; and by the next morning it is as good as new. */
    static boolean lasts(ServerPlayerEntity p, ItemStack stack, int amount) {
        return is(p, stack, Kind.DEVICE) && stack.getMaxDamage() - stack.getDamage() <= amount;
    }

    // ---- as time goes
    static void tick(MinecraftServer server) {
        int now = server.getTicks();
        if (!FELLS.isEmpty()) {
            fells(server);
        }
        BENDING.removeIf(a -> {
            if (a.isRemoved() || a.age > 120 || a.isOnGround() || a.getVelocity().lengthSquared() < 0.04) {
                return true;
            }
            bends(a);
            return false;
        });
        HELD.entrySet().removeIf(e -> {
            LivingEntity one = e.getKey();
            if (one.isRemoved() || !one.isAlive() || now > e.getValue() + HOLDS_RESTS) {
                return true;
            }
            if (now <= e.getValue()) {
                one.setVelocity(0.0, Math.min(0.0, one.getVelocity().y), 0.0);
                if (one instanceof MobEntity mob) {
                    mob.getNavigation().stop();
                }
            }
            return false;
        });
        DRAGGED.removeIf(d -> {
            ServerPlayerEntity to = server.getPlayerManager().getPlayer(d.to);
            if (to == null || d.left[0]-- <= 0 || !d.what.isAlive() || to.getWorld() != d.what.getWorld()) {
                return true;
            }
            Vec3d way = to.getPos().add(0.0, 0.3, 0.0).subtract(d.what.getPos());
            double far = way.length();
            if (far < 2.4) {
                return true;
            }
            Vec3d v = way.multiply(Math.min(0.85, 0.18 + far * 0.06) / far);
            d.what.setVelocity(v.x, v.y + (d.what.isOnGround() ? 0.16 : 0.03), v.z);
            d.what.velocityModified = true;
            return false;
        });
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            if (!RISES.isEmpty() && RISES.getOrDefault(p.getUuid(), Integer.MAX_VALUE) <= now) {
                RISES.remove(p.getUuid());
                if (!p.isOnGround() && !p.hasVehicle()) {
                    p.startFallFlying();
                }
            }
            if (!LEAPT.isEmpty() && now - LEAPT.getOrDefault(p.getUuid(), now) > 4 && (p.isOnGround() || p.isTouchingWater() || p.isClimbing())) {
                LEAPT.remove(p.getUuid());                                   // (once in the air, till one has stood on something)
            }
            boolean sneaks = p.isSneaking();
            if (sneaks && !SNEAKS.contains(p.getUuid()) && p.isBlocking() && is(p, p.getActiveItem(), Kind.SHIELD)) {
                shoves(p, p.getActiveItem());
            }
            if (sneaks) {
                SNEAKS.add(p.getUuid());
            } else {
                SNEAKS.remove(p.getUuid());
            }
            if (p.isSprinting() && (now + p.getId()) % 3 == 0 && p.isOnGround() && strides(p) && p.getWorld().getFluidState(BlockPos.ofFloored(p.getX(), p.getY() - 0.2, p.getZ())).isIn(net.minecraft.registry.tag.FluidTags.WATER)) {
                p.getServerWorld().spawnParticles(ParticleTypes.SPLASH, p.getX(), p.getY() + 0.05, p.getZ(), 6, 0.2, 0.0, 0.2, 0.1);
                if ((now + p.getId()) % 6 == 0) {
                    p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENTITY_PLAYER_SWIM, SoundCategory.PLAYERS, 0.12F, 1.6F + p.getRandom().nextFloat() * 0.3F);
                }
            }
            if ((now + p.getId()) % 40 == 0) {
                long day = server.getOverworld().getTimeOfDay() / 24000L;
                Long was = DAYS.put(p.getUuid(), day);
                if (was != null && day > was) {
                    for (int i = 0; i < p.getInventory().size(); i++) {
                        ItemStack s = p.getInventory().getStack(i);
                        if (s.isDamaged() && is(p, s, Kind.DEVICE)) {
                            s.setDamage(0);
                        }
                    }
                }
            }
        }
    }
}
