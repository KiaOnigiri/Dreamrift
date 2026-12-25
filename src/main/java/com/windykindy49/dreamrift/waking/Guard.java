package com.windykindy49.dreamrift.waking;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Slumber;
import com.windykindy49.dreamrift.entity.ShadeEntity;
import com.windykindy49.dreamrift.entity.SleepingBodyEntity;
import com.windykindy49.dreamrift.entity.SleeplessEntity;
import com.windykindy49.dreamrift.entity.SleepwalkerEntity;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.pathing.LandPathNodeMaker;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.ai.pathing.PathNodeType;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.AbstractPiglinEntity;
import net.minecraft.entity.mob.Angerable;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.FlyingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ShieldItem;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * Whoever has come to terms with their double is not alone while they sleep: he stands by the body. What comes for it has to come past him. He fights with copies of what one has on
 * one there, and half as hard as one would oneself; struck down he comes apart, and is back after a day. Between whiles he does what one has asked of him ({@link Errand}). When one
 * wakes he is there yet for as long as it takes to turn one's head.
 */
public final class Guard implements WakingDoubleEntity.Mind {
    /** How hard he strikes, of what one strikes oneself; how long he is gone once he has been struck down, in ticks; how far from the body he goes to meet what comes. */
    public static float SHARE = 0.5F;
    public static int BACK = 24000, REACH = 10;
    /** How long after one has fallen asleep he is there; and how long he is to be seen when one has woken. */
    static final int COMES = 50, STAYS = 112, NODS = 66;
    private static final double NEAR = 2.7;

    /** Who stands by whom. */
    private static final Map<UUID, WakingDoubleEntity> BY = new HashMap<>();

    private final UUID owner;
    /** What he does for one tonight, or null. */
    Errand errand;
    private final ItemStack weapon;
    private final double strength;
    private final int every;
    private final boolean shields;
    /** Whom he has sent away, for the morning: how many of each kind. */
    final Map<EntityType<?>, Integer> beaten = new LinkedHashMap<>();
    private final Map<Integer, Integer> beyond = new HashMap<>();
    private Vec3d post;
    /** Where the body lay when he chose his place. */
    private Vec3d lay;
    private float gaze;
    private LivingEntity foe;
    private int age, rest, lost, path, shield, broken, lookFor, away, parting = -1, unseen;
    /** Whether whoever has woken sees him by now. */
    private boolean seen;

    private Guard(ServerPlayerEntity p, PlayerInventory real) {
        this.owner = p.getUuid();
        this.weapon = weapon(real);
        double hit = 1.0, speed = 4.0;
        for (EntityAttributeModifier m : this.weapon.getAttributeModifiers(EquipmentSlot.MAINHAND).get(EntityAttributes.GENERIC_ATTACK_DAMAGE)) {
            hit += m.getValue();
        }
        for (EntityAttributeModifier m : this.weapon.getAttributeModifiers(EquipmentSlot.MAINHAND).get(EntityAttributes.GENERIC_ATTACK_SPEED)) {
            speed += m.getValue();
        }
        this.strength = hit;
        this.every = MathHelper.clamp((int)Math.ceil(20.0 / Math.max(0.5, speed) * 1.2), 12, 40);
        this.shields = real.offHand.get(0).getItem() instanceof ShieldItem && p.getStatHandler().getStat(Stats.USED.getOrCreateStat(real.offHand.get(0).getItem())) > 0;
    }

    // ------------------------------------------------------------------------------------------------ whether he is there

    /** Of everything one has on one there, what one would fight with. */
    private static ItemStack weapon(PlayerInventory real) {
        ItemStack best = ItemStack.EMPTY;
        double most = 1.5;
        for (ItemStack stack : real.main) {
            double s = Duel.strength(stack);
            if (s > most) {
                most = s;
                best = stack;
            }
        }
        return best;
    }

    static void tick(MinecraftServer server) {
        BY.values().removeIf(Entity::isRemoved);
        if (server.getTicks() % 10 != 3) {
            return;
        }
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            if (BY.containsKey(p.getUuid()) || !SleepManager.isAsleep(p)) {
                continue;
            }
            Dreamer d = Waking.dreamer(p);
            long now = server.getOverworld().getTime();
            SleepingBodyEntity body = SleepManager.body(p.getUuid());
            if (body == null || !Waking.passed(d) || now - d.sleepStart < COMES || now < WakingData.peek(d).getLong("guardBack") || body.isWalking() || !(body.getWorld() instanceof ServerWorld world)
                || !world.shouldTickEntity(body.getBlockPos())) {
                continue;
            }
            comes(p, d, world, body);
        }
    }

    /** He is there: beside the bed, where one sees him from the pillow. */
    static WakingDoubleEntity comes(ServerPlayerEntity p, Dreamer d, ServerWorld world, SleepingBodyEntity body) {
        Vec3d at = post(world, d, body);
        if (at == null) {
            return null;
        }
        PlayerInventory real = new PlayerInventory(p);
        real.readNbt(d.realInventory.copy());
        Guard mind = new Guard(p, real);
        WakingDoubleEntity he = WakingDoubleEntity.of(p, world, mind);
        he.wear(real);
        he.equipStack(EquipmentSlot.MAINHAND, WakingDoubleEntity.copy(mind.weapon));
        he.alive();
        he.goesIndoors();
        he.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(p.getAttributeBaseValue(EntityAttributes.GENERIC_MAX_HEALTH));
        he.setHealth(he.getMaxHealth());
        mind.post = at;
        mind.lay = body.getPos();
        mind.gaze = view(world, at, body);
        he.at(at, mind.gaze, 0.0F);
        mind.errand = Errand.of(p, d, world);
        if (!world.spawnEntity(he)) {
            return null;
        }
        world.spawnParticles(WakingThings.STITCH_PARTICLE, at.x, at.y + 1.0, at.z, 14, 0.25, 0.6, 0.25, 0.0);
        BY.put(p.getUuid(), he);
        WakingBook.mark(d, "guarded");
        return he;
    }

    /** Whoever stands by this dreamer, or null. */
    static WakingDoubleEntity by(UUID owner) {
        WakingDoubleEntity he = BY.get(owner);
        return he == null || he.isRemoved() ? null : he;
    }

    static void forget() {
        BY.clear();
    }

    /** One is waking: what he has in his hands is put where it belongs before one is there to see it. */
    static void ends(ServerPlayerEntity p, Dreamer d) {
        WakingDoubleEntity he = by(p.getUuid());
        if (he != null && he.mind instanceof Guard g && he.getWorld() instanceof ServerWorld world) {
            g.over(he, world, p, d);
        }
    }

    /** The morning has come before the eyes of this one: if he stands there still, he is seen from now on. */
    static void opens(ServerPlayerEntity p) {
        WakingDoubleEntity he = by(p.getUuid());
        if (he != null && he.mind instanceof Guard g) {
            g.seen = true;
        }
    }

    private void over(WakingDoubleEntity self, ServerWorld world, ServerPlayerEntity p, Dreamer d) {
        if (this.parting >= 0) {
            return;
        }
        this.parting = 0;
        if (this.errand != null) {
            this.errand.over(self, world);
        }
        Note.write(p, d, world, this);
    }

    // ------------------------------------------------------------------------------------------------ where he stands

    /** Whether one can stand there: ground under the feet, room for the head, nothing that burns or wets. */
    static boolean stands(ServerWorld world, BlockPos at) {
        return LandPathNodeMaker.getLandNodeType(world, at.mutableCopy()) == PathNodeType.WALKABLE && world.getFluidState(at).isEmpty()
            && world.isSpaceEmpty(new Box(at.getX() + 0.2, at.getY() + 0.13, at.getZ() + 0.2, at.getX() + 0.8, at.getY() + 1.9, at.getZ() + 0.8));
    }

    /** A step or two from the body, before the eyes of whoever lies there and not where they will stand when they get up. */
    private static Vec3d post(ServerWorld world, Dreamer d, SleepingBodyEntity body) {
        BlockPos at = body.getBlockPos();
        BlockState bed = world.getBlockState(at);
        Vec3d looks = Vec3d.fromPolar(0.0F, body.getYaw()), wakes = null;
        if (d.viaBed && bed.getBlock() instanceof BedBlock) {
            Direction foot = bed.get(BedBlock.FACING).getOpposite();
            looks = Vec3d.of(foot.getVector());
            wakes = BedBlock.findWakeUpPosition(EntityType.PLAYER, world, at, bed.get(BedBlock.FACING), d.bodyYaw).orElse(null);
        }
        Vec3d eye = Vec3d.ofBottomCenter(at).add(0.0, 0.9, 0.0), best = null;
        double least = 1.0E9;
        for (BlockPos q : BlockPos.iterate(at.add(-4, -1, -4), at.add(4, 1, 4))) {
            Vec3d there = Vec3d.ofBottomCenter(q), to = there.subtract(eye).multiply(1.0, 0.0, 1.0);
            double far = to.length();
            if (far < 1.3 || far > 4.6 || wakes != null && wakes.squaredDistanceTo(there) < 1.1 || !stands(world, q)) {
                continue;
            }
            double before = to.dotProduct(looks) / far;
            double score = Math.abs(far - 2.6) + (1.0 - before) * 2.2 + Math.abs(q.getY() - at.getY()) * 0.8;
            // (straight at the foot of the bed he would stand over one)
            score += before > 0.97 ? 0.5 : 0.0;
            if (score < least && clear(world, eye, there.add(0.0, 1.5, 0.0), body)) {
                least = score;
                best = there;
            }
        }
        return best;
    }

    static boolean clear(ServerWorld world, Vec3d from, Vec3d to, Entity who) {
        return world.raycast(new net.minecraft.world.RaycastContext(from, to, net.minecraft.world.RaycastContext.ShapeType.COLLIDER, net.minecraft.world.RaycastContext.FluidHandling.NONE, who)).getType()
            == net.minecraft.util.hit.HitResult.Type.MISS;
    }

    /** Which way he looks out: where there is the farthest to see, a little at random. */
    private static float view(ServerWorld world, Vec3d at, Entity who) {
        Vec3d eye = at.add(0.0, 1.6, 0.0);
        float best = 0.0F;
        double most = -1.0;
        for (int k = 0; k < 16; k++) {
            float yaw = k * 22.5F - 180.0F;
            net.minecraft.util.hit.HitResult hit = world.raycast(new net.minecraft.world.RaycastContext(eye, eye.add(Vec3d.fromPolar(0.0F, yaw).multiply(14.0)), net.minecraft.world.RaycastContext.ShapeType.VISUAL,
                net.minecraft.world.RaycastContext.FluidHandling.NONE, who));
            double free = hit.getPos().distanceTo(eye) * (0.6 + world.random.nextDouble() * 0.7);
            if (free > most) {
                most = free;
                best = yaw;
            }
        }
        return best;
    }

    // ------------------------------------------------------------------------------------------------ the night

    @Override
    public void tick(WakingDoubleEntity self, ServerWorld world) {
        this.age++;
        ServerPlayerEntity p = world.getServer().getPlayerManager().getPlayer(this.owner);
        if (p == null) {
            if (this.errand != null) {
                this.errand.over(self, world);
            }
            self.apart();
            return;
        }
        SleepingBodyEntity body = SleepManager.body(this.owner);
        if (this.parting >= 0 || !SleepManager.isAsleep(p) || body == null || body.getWorld() != world) {
            this.part(self, world, p);
            return;
        }
        if (!Waking.passed(Waking.dreamer(p))) {
            this.over(self, world, p, Waking.dreamer(p));
            self.apart();
            return;
        }
        if (this.age % 20 == 1) {
            ChunkPos chunk = self.getChunkPos();
            world.getChunkManager().addTicket(SleepingBodyEntity.TICKET, chunk, this.errand == null ? 3 : 4, chunk);
        }
        if (this.age % 40 == 7 && !body.getPos().isInRange(this.lay, 1.5)) {
            // it has got up and walked in its sleep: he goes with it
            Vec3d by = post(world, Waking.dreamer(p), body);
            if (by != null) {
                this.post = by;
                this.lay = body.getPos();
            }
        }
        // (he comes down as lightly as one does who knows what is sown there: from no higher is a field trodden down)
        self.fallDistance = Math.min(self.fallDistance, 0.5F);
        if (this.foe == null && this.age % 60 == 0 && self.getHealth() < self.getMaxHealth()) {
            self.heal(1.0F);
        }
        this.rest = Math.max(0, this.rest - 1);
        this.broken = Math.max(0, this.broken - 1);
        if (this.shield > 0 && --this.shield == 0) {
            self.clearActiveItem();
        }
        if (this.age % 6 == 0 || this.foe != null && !this.foe.isAlive()) {
            this.look(self, world, body, p);
        }
        if (this.foe != null) {
            this.fight(self, world, body);
            return;
        }
        if (this.errand != null && this.errand.tick(self, world, p, this)) {
            return;
        }
        this.stand(self, world, body, p);
    }

    /** Looks about for whoever comes. */
    private void look(WakingDoubleEntity self, ServerWorld world, SleepingBodyEntity body, ServerPlayerEntity p) {
        LivingEntity was = this.foe, found = null;
        if (was != null && !was.isAlive()) {
            this.beaten.merge(was.getType(), 1, Integer::sum);
            WakingData.of(p).putInt("beaten", WakingData.of(p).getInt("beaten") + 1);
            was = null;
        }
        if (was != null && !was.isRemoved() && was.getWorld() == world && was.squaredDistanceTo(body) < (REACH + 5) * (REACH + 5) && !this.beyond.containsKey(was.getId())) {
            found = was;
        }
        LivingEntity by = self.getAttacker();
        if (by != null && by != was && by.isAlive() && self.age - self.getLastAttackedTime() < 100 && by.getWorld() == world && by.squaredDistanceTo(body) < (REACH + 5) * (REACH + 5)
            && (!(by instanceof ServerPlayerEntity other) || other.isPartOfGame() && world.getServer().isPvpEnabled())) {
            // whoever strikes him has to do with him
            found = by;
        }
        if (found == null) {
            double least = 1.0E9;
            for (MobEntity m : world.getEntitiesByClass(MobEntity.class, body.getBoundingBox().expand(REACH, 4.0, REACH), m -> this.comes(self, body, m))) {
                double far = m.squaredDistanceTo(body);
                if (far < least) {
                    least = far;
                    found = m;
                }
            }
        }
        this.beyond.values().removeIf(until -> until < this.age);
        if (found != this.foe) {
            this.foe = found;
            this.lost = 0;
            this.path = 0;
            if (found != null) {
                if (this.errand != null) {
                    this.errand.pause(self, world);
                }
                self.equipStack(EquipmentSlot.MAINHAND, WakingDoubleEntity.copy(this.weapon));
            } else {
                self.getNavigation().stop();
                self.clearActiveItem();
            }
        }
    }

    /** Whether this one is to be met: a monster that is about the body and can be seen; not one that minds its own business, nor one that only bursts when it is touched. */
    private boolean comes(WakingDoubleEntity self, SleepingBodyEntity body, MobEntity m) {
        if (!m.isAlive() || m.isAiDisabled() || m.hasCustomName() || m.hasVehicle() || m.isLeashed() || Slumber.sleeps(m) || this.beyond.containsKey(m.getId())) {
            return false;
        }
        if (m.getTarget() == self) {
            return true;
        }
        if (!(m instanceof Monster) || m instanceof CreeperEntity || m instanceof FlyingEntity || m instanceof Angerable || m instanceof AbstractPiglinEntity || m.getMaxHealth() > 60.0F
            || m instanceof SleepwalkerEntity walks && !walks.isAwake()) {
            return false;
        }
        // (he may be out in the field: what could see whoever sleeps there he knows of, wherever he is)
        boolean forIt = m instanceof SleeplessEntity || m instanceof ShadeEntity;
        return self.getVisibilityCache().canSee(m) || forIt && m.squaredDistanceTo(body) < 49.0 || clear((ServerWorld)m.getWorld(), m.getEyePos(), body.getPos().add(0.0, 0.7, 0.0), m);
    }

    private void fight(WakingDoubleEntity self, ServerWorld world, SleepingBodyEntity body) {
        LivingEntity at = this.foe;
        Vec3d to = at.getPos().subtract(self.getPos());
        double far = to.multiply(1.0, 0.0, 1.0).length(), reach = NEAR + at.getWidth() * 0.5 - 0.3;
        self.face(at.getEyePos(), 18.0F);
        self.setBodyYaw(self.getYaw());
        if (far > reach * 0.8 || Math.abs(to.y) > 1.8) {
            if (--this.path <= 0) {
                this.path = 7;
                Path way = self.getNavigation().findPathTo(at, 0);
                self.getNavigation().startMovingAlong(way, this.shield > 0 ? 0.6 : 1.0);
                // somebody there is no coming at is let be for a while, and the body is stood by
                this.lost = way == null || !way.reachesTarget() ? this.lost + 7 : Math.max(0, this.lost - 7);
                if (this.lost > 70) {
                    this.beyond.put(at.getId(), this.age + 160);
                    this.foe = null;
                    self.getNavigation().stop();
                    return;
                }
            }
        } else {
            self.getNavigation().stop();
        }
        if (far <= reach && Math.abs(to.y) < 2.4 && this.rest == 0 && this.shield == 0 && self.canSee(at)) {
            this.rest = this.every;
            self.swing();
            float hit = MathHelper.clamp((float)(this.strength + EnchantmentHelper.getAttackDamage(this.weapon, at.getGroup())) * SHARE, 1.0F, 14.0F);
            if (at.damage(world.getDamageSources().mobAttack(self), hit)) {
                Vec3d push = to.multiply(1.0, 0.0, 1.0).normalize();
                at.takeKnockback(0.35 + 0.2 * EnchantmentHelper.getLevel(Enchantments.KNOCKBACK, this.weapon), -push.x, -push.z);
                int fire = EnchantmentHelper.getLevel(Enchantments.FIRE_ASPECT, this.weapon);
                if (fire > 0) {
                    at.setOnFireFor(fire * 2);
                }
            }
            world.playSound(null, self.getX(), self.getY(), self.getZ(), SoundEvents.ENTITY_PLAYER_ATTACK_STRONG, SoundCategory.PLAYERS, 0.8F, Morning.LOWER);
            this.below(world, WakingThings.FAR_FIGHT, 0.7F, 0.92F + world.random.nextFloat() * 0.16F);
        }
    }

    /** Nobody comes: he stands where he stands and looks out, now one way and now another, and now and then at whoever sleeps there. */
    void stand(WakingDoubleEntity self, ServerWorld world, SleepingBodyEntity body, ServerPlayerEntity p) {
        if (self.squaredDistanceTo(this.post) > 0.6) {
            this.away++;
            if (this.away % 20 == 1) {
                self.getNavigation().startMovingTo(this.post.x, this.post.y, this.post.z, 0.8);
            }
            if (this.away > 160 && !watched(world, self, p)) {
                self.getNavigation().stop();
                self.refreshPositionAndAngles(this.post.x, this.post.y, this.post.z, this.gaze, 0.0F);
            }
            return;
        }
        this.away = 0;
        self.getNavigation().stop();
        if (--this.lookFor <= 0) {
            this.lookFor = 90 + world.random.nextInt(160);
            boolean him = world.random.nextInt(4) == 0;
            this.gaze = him ? Way.yaw(this.post, body.getPos()) : view(world, this.post, self);
        }
        float turn = MathHelper.wrapDegrees(this.gaze - self.getYaw());
        self.look(self.getYaw() + MathHelper.clamp(turn, -5.0F, 5.0F), 0.0F);
        self.setBodyYaw(self.getYaw());
    }

    /** Whether anybody awake is near enough to see him do what nobody does. */
    static boolean watched(ServerWorld world, WakingDoubleEntity self, ServerPlayerEntity owner) {
        for (ServerPlayerEntity other : world.getPlayers()) {
            if (other != owner && !other.isSpectator() && other.squaredDistanceTo(self) < 40.0 * 40.0) {
                return true;
            }
        }
        return false;
    }

    /** One has woken. He looks one in the face, nods, and is not there. */
    private void part(WakingDoubleEntity self, ServerWorld world, ServerPlayerEntity p) {
        if (this.parting < 0) {
            this.over(self, world, p, Waking.dreamer(p));
        }
        if (this.parting++ == 0) {
            self.getNavigation().stop();
            self.clearActiveItem();
            self.setTarget(null);
            this.seen = !WakingNet.tells(p);
        }
        boolean here = p.getWorld() == world && p.squaredDistanceTo(self) < 400.0;
        if (here && !this.seen && this.unseen++ < Morning.UNSAID) {
            // he takes his leave of one who sees him: till the morning is before one's eyes he stands there
            this.parting = 1;
        }
        self.setVelocity(self.getVelocity().multiply(0.4, 1.0, 0.4));
        // half a second late, as he always was
        if (this.parting > 10 && here) {
            self.face(p.getEyePos(), 7.0F);
            self.setBodyYaw(self.getYaw());
        }
        if (this.parting >= NODS && this.parting < NODS + 7) {
            self.look(self.getYaw(), 26.0F);
        }
        if (!here && this.parting > 10 || this.parting > STAYS || SleepManager.isAsleep(p) && this.parting > 20) {
            self.apart();
        }
    }

    // ------------------------------------------------------------------------------------------------ struck

    @Override
    public boolean strikes(WakingDoubleEntity self, DamageSource source, float amount) {
        if (this.parting >= 0) {
            return false;
        }
        Entity by = source.getAttacker();
        if (this.shield > 0 && by != null && by.getPos().subtract(self.getPos()).normalize().dotProduct(Vec3d.fromPolar(0.0F, self.getYaw())) > 0.0) {
            self.getWorld().playSound(null, self.getX(), self.getY(), self.getZ(), SoundEvents.ITEM_SHIELD_BLOCK, SoundCategory.PLAYERS, 1.0F, 0.9F);
            if (by instanceof LivingEntity l && l.getMainHandStack().getItem() instanceof AxeItem) {
                this.shield = 0;
                this.broken = 100;
                self.clearActiveItem();
                self.getWorld().playSound(null, self.getX(), self.getY(), self.getZ(), SoundEvents.ITEM_SHIELD_BREAK, SoundCategory.PLAYERS, 0.9F, 0.9F);
            }
            return false;
        }
        if (this.shields && this.broken == 0 && this.shield == 0 && by != null && self.getRandom().nextInt(3) == 0) {
            this.shield = 24;
            self.setCurrentHand(Hand.OFF_HAND);
        }
        return true;
    }

    /** He has been struck down: what he had in his hands is put by, and for a day nobody stands there. */
    @Override
    public void fell(WakingDoubleEntity self) {
        ServerWorld world = (ServerWorld)self.getWorld();
        if (this.errand != null) {
            this.errand.over(self, world);
        }
        BY.remove(this.owner, self);
        ServerPlayerEntity p = world.getServer().getPlayerManager().getPlayer(this.owner);
        if (p != null) {
            Dreamer d = Waking.dreamer(p);
            WakingData.of(d).putLong("guardBack", world.getServer().getOverworld().getTime() + BACK);
            this.below(world, WakingThings.APART, 1.0F, 0.72F);
        }
    }

    /** What goes on about the body is not told to whoever sleeps: it is heard, and by nobody else in the dream, dully and from below, as through a floor. */
    private void below(ServerWorld world, net.minecraft.sound.SoundEvent what, float volume, float pitch) {
        ServerPlayerEntity p = world.getServer().getPlayerManager().getPlayer(this.owner);
        if (p != null) {
            below(p, what, volume, pitch);
        }
    }

    static void below(ServerPlayerEntity p, net.minecraft.sound.SoundEvent what, float volume, float pitch) {
        p.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket(net.minecraft.registry.entry.RegistryEntry.of(what), SoundCategory.PLAYERS, p.getX(), p.getY() - 3.0, p.getZ(), volume, pitch,
            p.getRandom().nextLong()));
    }

    /** For checks. */
    String state() {
        return "age " + this.age + " foe " + (this.foe == null ? null : this.foe.getName().getString()) + " post " + this.post + " parting " + this.parting + " beaten " + this.beaten + " errand " + (this.errand == null ? null : this.errand.state());
    }

    LivingEntity foe() {
        return this.foe;
    }

    double strength() {
        return this.strength;
    }
}
