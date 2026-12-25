package com.windykindy49.dreamrift.waking;

import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.plane.NestRun;
import java.util.ArrayDeque;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityGroup;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.BowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ShieldItem;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * How somebody with one's own face fights on the round floor of the Dream Eater. He strikes with a copy of one's own weapon, half as hard, and always at
 * where one was half a second ago: whoever does not stand still is missed. He keeps to the floor there is. What one has never done he cannot do: he
 * carries one's shield and raises it only if one has raised it oneself, and leaves a bow alone if one has never drawn it.
 */
public final class DoubleFighter implements WakingDoubleEntity.Mind {
    /** His life; how hard he strikes, of what one strikes oneself; how much longer he takes from one blow to the next. */
    public static float LIFE = 40.0F, SHARE = 0.5F;
    static final float SLOWER = 1.3F;
    /** How fast he goes, in blocks a tick, and how near he has to be to strike. */
    static final double PACE = 0.22, REACH = 2.7;
    /** How long he stands there before he does anything. */
    static final int BEGINS = 30;

    private final NestRun run;
    private final java.util.UUID owner;
    private final boolean friend, shields, shoots;
    private final ArrayDeque<Vec3d> was = new ArrayDeque<>();
    private LivingEntity foe;
    private int age, rest, blows, guard, broken, draws, side = 1, sideFor, bowRest = 40, farewell;
    private final float blow;
    private final int every;
    private final ItemStack bow;
    /** By how much he is late. */
    final int late;

    private DoubleFighter(NestRun run, ServerPlayerEntity p, boolean friend) {
        this.run = run;
        this.owner = p.getUuid();
        this.friend = friend;
        this.late = WakingDoubleEntity.late(p);
        ItemStack weapon = weapon(p);
        double hit = 1.0, speed = 4.0;
        for (EntityAttributeModifier m : weapon.getAttributeModifiers(EquipmentSlot.MAINHAND).get(EntityAttributes.GENERIC_ATTACK_DAMAGE)) {
            hit += m.getValue();
        }
        for (EntityAttributeModifier m : weapon.getAttributeModifiers(EquipmentSlot.MAINHAND).get(EntityAttributes.GENERIC_ATTACK_SPEED)) {
            speed += m.getValue();
        }
        this.blow = MathHelper.clamp((float)(hit + EnchantmentHelper.getAttackDamage(weapon, EntityGroup.DEFAULT)) * SHARE, 1.5F, 14.0F);
        this.every = MathHelper.clamp((int)Math.ceil(20.0 / Math.max(0.5, speed) * SLOWER), 14, 40);
        this.shields = p.getOffHandStack().getItem() instanceof ShieldItem && used(p, p.getOffHandStack());
        ItemStack own = ItemStack.EMPTY;
        for (int i = 0; i < 9; i++) {
            if (p.getInventory().getStack(i).getItem() instanceof BowItem) {
                own = p.getInventory().getStack(i);
            }
        }
        this.shoots = !own.isEmpty() && used(p, own);
        this.bow = WakingDoubleEntity.copy(own);
    }

    private static boolean used(ServerPlayerEntity p, ItemStack what) {
        return p.getStatHandler().getStat(Stats.USED.getOrCreateStat(what.getItem())) > 0;
    }

    /** What one fights with: what is in the hand, if it is something to fight with; or else the best there is at one's belt. */
    static ItemStack weapon(ServerPlayerEntity p) {
        ItemStack best = p.getMainHandStack();
        double most = strength(best);
        if (most <= 1.5) {
            for (int i = 0; i < 9; i++) {
                double s = strength(p.getInventory().getStack(i));
                if (s > most) {
                    most = s;
                    best = p.getInventory().getStack(i);
                }
            }
        }
        return best;
    }

    private static double strength(ItemStack stack) {
        double s = 1.0;
        for (EntityAttributeModifier m : stack.getAttributeModifiers(EquipmentSlot.MAINHAND).get(EntityAttributes.GENERIC_ATTACK_DAMAGE)) {
            s += m.getValue();
        }
        return s;
    }

    static WakingDoubleEntity stepOut(NestRun run, ServerPlayerEntity p, Vec3d at, boolean friend) {
        ServerWorld world = p.getServerWorld();
        DoubleFighter mind = new DoubleFighter(run, p, friend);
        WakingDoubleEntity he = WakingDoubleEntity.of(p, world, mind);
        he.equipStack(EquipmentSlot.MAINHAND, WakingDoubleEntity.copy(weapon(p)));
        he.alive();
        he.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(LIFE);
        he.setHealth(LIFE);
        he.at(at, Way.yaw(at, p.getPos()), 0.0F);
        world.spawnEntity(he);
        world.spawnParticles(WakingThings.STITCH_PARTICLE, at.x, at.y + 1.0, at.z, 20, 0.3, 0.6, 0.3, 0.0);
        world.playSound(null, at.x, at.y + 1.0, at.z, WakingThings.SEEN, SoundCategory.PLAYERS, 1.2F, friend ? 1.2F : 0.9F);
        return he;
    }

    boolean friend() {
        return this.friend;
    }

    float blow() {
        return this.blow;
    }

    boolean canShield() {
        return this.shields;
    }

    /** For checks. */
    String state() {
        return "age " + this.age + " foe " + (this.foe == null ? null : this.foe.getName().getString()) + " rest " + this.rest + " guard " + this.guard + " draws " + this.draws + " blows " + this.blows;
    }

    // ------------------------------------------------------------------------------------------------

    @Override
    public void tick(WakingDoubleEntity self, ServerWorld world) {
        this.age++;
        ServerPlayerEntity p = world.getServer().getPlayerManager().getPlayer(this.owner);
        if (p == null || p.getWorld() != world || !SleepManager.isAsleep(p) || self.getY() < this.run.middle().y - 7.0) {
            self.apart();
            return;
        }
        if (this.run.phase() != NestRun.FIGHT) {
            // it is beaten: a friend looks one in the face once more
            self.face(p.getEyePos(), 12.0F);
            if (!this.friend || ++this.farewell > 50) {
                self.apart();
            }
            return;
        }
        LivingEntity at = this.whom(self, p, world);
        if (at != this.foe) {
            this.foe = at;
            this.was.clear();
        }
        if (at == null) {
            self.face(p.getEyePos(), 8.0F);
            still(self);
            return;
        }
        this.was.add(at.getPos());
        while (this.was.size() > this.late + 1) {
            this.was.poll();
        }
        // he sees one where one was
        Vec3d there = this.was.peek(), to = there.subtract(self.getPos()).multiply(1.0, 0.0, 1.0);
        double far = to.length(), reach = REACH + at.getWidth() * 0.5 - 0.3;
        self.face(there.add(0.0, at.getHeight() * 0.8, 0.0), 14.0F);
        self.setBodyYaw(self.getYaw());
        this.rest = Math.max(0, this.rest - 1);
        this.broken = Math.max(0, this.broken - 1);
        this.bowRest = Math.max(0, this.bowRest - 1);
        if (this.age < BEGINS) {
            still(self);
            return;
        }
        if (this.guard > 0) {
            if (--this.guard == 0) {
                self.clearActiveItem();
            }
        }
        if (this.draws > 0) {
            still(self);
            if (--this.draws == 0) {
                this.shoot(self, world, there.add(0.0, at.getHeight() * 0.5, 0.0));
            }
            return;
        }
        if (this.shoots && far > 7.5 && this.bowRest == 0 && Yesterday.clear(world, self.getEyePos(), at.getEyePos(), p)) {
            self.equipStack(EquipmentSlot.MAINHAND, this.bow.copy());
            self.setCurrentHand(Hand.MAIN_HAND);
            this.draws = 24;
            this.bowRest = 110;
            return;
        }
        if (far > reach * 0.8) {
            this.step(self, world, this.round(self, at, to.multiply(1.0 / Math.max(0.001, far))), this.guard > 0 ? PACE * 0.5 : PACE);
        } else {
            // near enough: to and fro, as one does
            if (--this.sideFor <= 0) {
                this.sideFor = 16 + self.getRandom().nextInt(20);
                this.side = self.getRandom().nextBoolean() ? 1 : -1;
            }
            Vec3d across = new Vec3d(-to.z, 0.0, to.x).multiply(this.side / Math.max(0.001, far));
            this.step(self, world, across, PACE * 0.45);
        }
        if (far <= reach && this.rest == 0 && this.guard == 0) {
            this.rest = this.every;
            this.blows++;
            self.swing();
            Vec3d real = at.getPos().subtract(self.getPos());
            // he struck where one was; if one is still there one is struck
            if (real.multiply(1.0, 0.0, 1.0).length() <= reach + 0.25 && Math.abs(real.y) < 2.4 && at.getPos().distanceTo(there) < 1.15 + at.getWidth() * 0.5) {
                at.damage(world.getDamageSources().mobAttack(self), this.blow);
                world.playSound(null, self.getX(), self.getY(), self.getZ(), SoundEvents.ENTITY_PLAYER_ATTACK_STRONG, SoundCategory.PLAYERS, 0.8F, Morning.LOWER);
            } else {
                world.playSound(null, self.getX(), self.getY(), self.getZ(), SoundEvents.ENTITY_PLAYER_ATTACK_NODAMAGE, SoundCategory.PLAYERS, 0.8F, Morning.LOWER);
            }
        }
    }

    /** Against one it is oneself, or, while the Eater has swallowed one, whoever is nearest; for one it is another of his kind first, and then the Eater. */
    private LivingEntity whom(WakingDoubleEntity self, ServerPlayerEntity p, ServerWorld world) {
        if (this.friend) {
            for (WakingDoubleEntity other : Hindrance.out(this.run)) {
                if (other != self && !other.isRemoved() && other.isAlive() && other.mind instanceof DoubleFighter f && !f.friend && other.squaredDistanceTo(self) < 100.0) {
                    return other;
                }
            }
            return this.run.eater() != null && this.run.eater().isAlive() ? this.run.eater() : null;
        }
        java.util.List<ServerPlayerEntity> prey = this.run.prey();
        if (prey.contains(p) && p.isAlive()) {
            return p;
        }
        return prey.stream().min(java.util.Comparator.comparingDouble(o -> o.squaredDistanceTo(self))).orElse(null);
    }

    private static void still(WakingDoubleEntity self) {
        self.setVelocity(self.getVelocity().multiply(0.4, 1.0, 0.4));
    }

    /** The Eater stands on that floor as well, and nobody goes through it: whoever it is between goes round it, on the side he is on already. */
    private Vec3d round(WakingDoubleEntity self, LivingEntity to, Vec3d way) {
        LivingEntity eater = this.run.eater();
        if (eater == null || eater == to || !eater.isAlive()) {
            return way;
        }
        Vec3d off = self.getPos().subtract(eater.getPos()).multiply(1.0, 0.0, 1.0);
        double far = off.length(), room = eater.getWidth() * 0.5 + 1.0;
        if (far > room + 0.8 || far < 0.01 || way.dotProduct(off) >= 0.0) {
            return way;
        }
        Vec3d away = off.multiply(1.0 / far), along = new Vec3d(-away.z, 0.0, away.x);
        return along.multiply(along.dotProduct(way) < 0.0 ? -1.0 : 1.0).add(away.multiply(MathHelper.clamp(room - far, -0.3, 0.6))).normalize();
    }

    /** One step that way, or as near to it as there is floor. Over a hole of one block he leaps. */
    private void step(WakingDoubleEntity self, ServerWorld world, Vec3d way, double pace) {
        if (!self.isOnGround()) {
            return;
        }
        for (boolean wide : new boolean[]{true, false}) {
            // where the floor is as broad as he is; and if it is so nowhere, where there is floor under his middle
            for (double turn : new double[]{0.0, 0.5, -0.5, 1.05, -1.05, 1.7, -1.7}) {
                Vec3d d = way.rotateY((float)turn);
                if (floor(world, self.getPos().add(d.multiply(0.75))) && floor(world, self.getPos().add(d.multiply(1.25))) && (!wide || broad(self, world, d))) {
                    self.setVelocity(d.x * pace, self.getVelocity().y, d.z * pace);
                    return;
                }
            }
        }
        if (floor(world, self.getPos().add(way.multiply(2.6))) && floor(world, self.getPos().add(way.multiply(3.1)))) {
            self.setVelocity(way.x * 0.34, 0.42, way.z * 0.34);
            self.setOnGround(false);
            return;
        }
        still(self);
    }

    /** Whether there is floor on both sides of the next steps that way, and nothing in the way of them: whoever walks against a tooth at a slant slides along it, and off the rim. */
    private static boolean broad(WakingDoubleEntity self, ServerWorld world, Vec3d d) {
        Vec3d side = new Vec3d(-d.z, 0.0, d.x).multiply(0.36);
        for (double far : new double[]{0.4, 0.75, 1.25}) {
            Vec3d at = self.getPos().add(d.multiply(far));
            if (!floor(world, at.add(side)) || !floor(world, at.subtract(side))) {
                return false;
            }
        }
        return world.isSpaceEmpty(self, self.getBoundingBox().contract(0.02).offset(d.x * 0.6, 0.05, d.z * 0.6));
    }

    private static boolean floor(ServerWorld world, Vec3d at) {
        BlockPos p = BlockPos.ofFloored(at.x, at.y - 0.3, at.z);
        return !world.getBlockState(p).getCollisionShape(world, p).isEmpty() || !world.getBlockState(p.down()).getCollisionShape(world, p.down()).isEmpty();
    }

    private void shoot(WakingDoubleEntity self, ServerWorld world, Vec3d at) {
        self.clearActiveItem();
        ArrowEntity arrow = new ArrowEntity(world, self);
        arrow.pickupType = PersistentProjectileEntity.PickupPermission.DISALLOWED;
        double dx = at.x - self.getX(), dz = at.z - self.getZ(), far = Math.sqrt(dx * dx + dz * dz);
        arrow.setVelocity(dx, at.y - arrow.getY() + far * 0.08, dz, 2.4F, 2.0F);
        arrow.setDamage(arrow.getDamage() * SHARE + EnchantmentHelper.getLevel(net.minecraft.enchantment.Enchantments.POWER, this.bow) * 0.25);
        world.spawnEntity(arrow);
        world.playSound(null, self.getX(), self.getY(), self.getZ(), SoundEvents.ENTITY_ARROW_SHOOT, SoundCategory.PLAYERS, 0.9F, 0.95F);
        ServerPlayerEntity p = world.getServer().getPlayerManager().getPlayer(this.owner);
        if (p != null) {
            self.equipStack(EquipmentSlot.MAINHAND, WakingDoubleEntity.copy(weapon(p)));
        }
    }

    // ------------------------------------------------------------------------------------------------ struck

    @Override
    public boolean strikes(WakingDoubleEntity self, DamageSource source, float amount) {
        Entity by = source.getAttacker();
        if (this.friend && (by instanceof ServerPlayerEntity || by == null)) {
            return false;
        }
        if (this.guard > 0 && by != null && by.getPos().subtract(self.getPos()).normalize().dotProduct(Vec3d.fromPolar(0.0F, self.getYaw())) > 0.0) {
            // one's own shield, and one's own trick with it; and what one does to a shield is done to his
            self.getWorld().playSound(null, self.getX(), self.getY(), self.getZ(), SoundEvents.ITEM_SHIELD_BLOCK, SoundCategory.PLAYERS, 1.0F, 0.9F);
            if (by instanceof LivingEntity l && l.getMainHandStack().getItem() instanceof AxeItem) {
                this.guard = 0;
                this.broken = 100;
                self.clearActiveItem();
                self.getWorld().playSound(null, self.getX(), self.getY(), self.getZ(), SoundEvents.ITEM_SHIELD_BREAK, SoundCategory.PLAYERS, 0.9F, 0.9F);
            }
            return false;
        }
        if (this.shields && this.broken == 0 && this.guard == 0 && self.getRandom().nextInt(3) == 0) {
            this.guard = 26;
            this.draws = 0;
            self.setCurrentHand(Hand.OFF_HAND);
        }
        return true;
    }
}
