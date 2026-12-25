package com.windykindy49.dreamrift.waking;

import java.util.ArrayDeque;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.DamageUtil;
import net.minecraft.entity.EntityGroup;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ShieldItem;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;

/**
 * How he fights for the morning, with whatever of one he has been left. He is as strong as one is oneself, whatever one has on and in one's hand: he falls to so many blows of one's best
 * weapon, more of them for each piece of one's armour he still wears, and a blow of his takes so much of one through any armour; a better sword does not end it sooner. While he has one's
 * shield he hides behind it; while he has one's voice he cries out, and it throws one back; while he has one's name a part of every blow one gives him falls on oneself; and while he has
 * one's face there may of a sudden be two of him. What he has been told wrong makes him more: a heart, a quicker foot, a luckier hand.
 */
public final class Duel implements WakingDoubleEntity.Mind {
    /** To how many blows of one's best weapon he falls: with nothing on; for each piece of one's armour; for each heart of one's own. */
    static float HOLDS = 10.0F, PIECE = 1.0F, HEART = 0.7F;
    /** What a blow of his takes of one, through whatever one wears: with one's weapon (one as quick as a sword), and with his bare hand; and what falls back on whoever strikes their own name. */
    static float TAKES = 1.4F, BARE = 1.15F, BACK = 0.6F;
    /** How fast he goes, in blocks a tick; how near he has to be to strike; how late he sees where one is. */
    private static final double PACE = 0.215, REACH = 2.8;
    /** How often he cries out, how long before it one sees it coming, how far it carries. */
    static final int CRIES = 170, DRAWS_BREATH = 18;
    private static final double CARRIES = 7.0;

    private final Table table;
    private final Morning m;
    private final ArrayDeque<Vec3d> was = new ArrayDeque<>();
    private ItemStack weapon = ItemStack.EMPTY, shield = ItemStack.EMPTY;
    private float takes = BARE, own = 1.0F;
    private int every = 18, age = -1, rest = 24, guard, broken, side = 1, sideFor, cry = CRIES, breath, blows, cries, leaps;
    private boolean twice;
    /** The other of the two, while there are two: thread, and nothing in it. */
    private WakingDoubleEntity other;
    private int otherFor;

    Duel(Table table, Morning m) {
        this.table = table;
        this.m = m;
    }

    /** What he has to fight with: the best one has at one's belt, and one's shield. */
    void arms(ServerPlayerEntity p, PlayerInventory real) {
        double most = 1.5;
        for (int i = 0; i < 9; i++) {
            double s = strength(real.getStack(i));
            if (s > most) {
                most = s;
                this.weapon = WakingDoubleEntity.copy(real.getStack(i));
                this.own = (float)s;
            }
        }
        for (int i = -1; i < 9 && this.shield.isEmpty(); i++) {
            ItemStack s = i < 0 ? real.offHand.get(0) : real.getStack(i);
            if (s.getItem() instanceof ShieldItem) {
                this.shield = WakingDoubleEntity.copy(s);
            }
        }
    }

    /** What is left of a blow behind all this one has on, whatever it is that makes one as hard to hurt as that. */
    static float through(LivingEntity who, DamageSource source, float blow) {
        return DamageUtil.getInflictedDamage(DamageUtil.getDamageLeft(blow, who.getArmor(), (float)who.getAttributeValue(EntityAttributes.GENERIC_ARMOR_TOUGHNESS)),
            EnchantmentHelper.getProtectionAmount(who.getArmorItems(), source));
    }

    /** The same of armour that nobody has on yet. */
    static float through(Iterable<ItemStack> worn, DamageSource source, float blow) {
        double armour = 0.0, tough = 0.0;
        for (ItemStack stack : worn) {
            if (stack.getItem() instanceof ArmorItem a) {
                for (EntityAttributeModifier m : stack.getAttributeModifiers(a.getSlotType()).get(EntityAttributes.GENERIC_ARMOR)) {
                    armour += m.getValue();
                }
                for (EntityAttributeModifier m : stack.getAttributeModifiers(a.getSlotType()).get(EntityAttributes.GENERIC_ARMOR_TOUGHNESS)) {
                    tough += m.getValue();
                }
            }
        }
        return DamageUtil.getInflictedDamage(DamageUtil.getDamageLeft(blow, (float)armour, (float)tough), EnchantmentHelper.getProtectionAmount(worn, source));
    }

    /** How hard a blow has to be for just so much of it to come through. */
    static float blow(java.util.function.UnaryOperator<Float> through, float takes, Difficulty hard) {
        takes *= hard == Difficulty.HARD ? 1.25F : hard == Difficulty.EASY ? 0.8F : 1.0F;
        float lo = takes, hi = takes * 64.0F;
        for (int i = 0; i < 14; i++) {
            float mid = (lo + hi) * 0.5F;
            if (through.apply(mid) < takes) {
                lo = mid;
            } else {
                hi = mid;
            }
        }
        // what the game makes of it by itself, by how hard the world is set, is reckoned back
        return hard == Difficulty.HARD ? hi / 1.5F : hard == Difficulty.EASY && hi > 2.0F ? (hi - 1.0F) * 2.0F : hi;
    }

    static void hurts(ServerPlayerEntity p, DamageSource source, float takes) {
        p.damage(source, blow(blow -> through(p, source, blow), takes, p.getWorld().getDifficulty()));
    }

    static double strength(ItemStack stack) {
        double s = 1.0;
        for (EntityAttributeModifier a : stack.getAttributeModifiers(EquipmentSlot.MAINHAND).get(EntityAttributes.GENERIC_ATTACK_DAMAGE)) {
            s += a.getValue();
        }
        return s + EnchantmentHelper.getAttackDamage(stack, EntityGroup.DEFAULT);
    }

    /** He has had to give this back. */
    void lost(Table.Part part) {
        if (part == Table.Part.WEAPON) {
            this.weapon = ItemStack.EMPTY;
        } else if (part == Table.Part.SHIELD) {
            this.shield = ItemStack.EMPTY;
        }
    }

    void begins(WakingDoubleEntity he, Vec3d at) {
        he.at(at, 90.0F, 0.0F);
        he.setVelocity(Vec3d.ZERO);
        he.equipStack(EquipmentSlot.MAINHAND, this.weapon.copy());
        he.equipStack(EquipmentSlot.OFFHAND, this.shield.copy());
        he.alive();
        int pieces = 0;
        for (int i = 0; i < 4; i++) {
            // (whether one had anything on there or not: what he has not had to give back is his)
            pieces += he.lost(i) ? 0 : 1;
        }
        float life = (HOLDS + PIECE * pieces + HEART * this.table.taken[0]) * through(he.getArmorItems(), he.getDamageSources().generic(), this.own);
        he.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(life);
        he.setHealth(life);
        double speed = 4.0;
        for (EntityAttributeModifier a : this.weapon.getAttributeModifiers(EquipmentSlot.MAINHAND).get(EntityAttributes.GENERIC_ATTACK_SPEED)) {
            speed += a.getValue();
        }
        // what is slow is heavy
        this.every = this.weapon.isEmpty() ? 18 : MathHelper.clamp((int)Math.ceil(38.0 / Math.max(0.5, speed)), 18, 40);
        this.takes = this.weapon.isEmpty() ? BARE : TAKES * this.every / 24.0F;
        this.age = 0;
    }

    private boolean has(WakingDoubleEntity self, Table.Part part) {
        return !self.lost(part);
    }

    private double pace() {
        return PACE * (1.0 + 0.09 * this.table.taken[1]);
    }

    @Override
    public void tick(WakingDoubleEntity self, ServerWorld world) {
        if (this.age < 0 || this.table.phase() != Table.Phase.FIGHTS) {
            if (this.table.phase() == Table.Phase.YIELDS) {
                still(self);
            }
            return;
        }
        ServerPlayerEntity p = world.getServer().getPlayerManager().getPlayer(this.m.owner);
        if (p == null || p.getWorld() != world) {
            return;
        }
        this.age++;
        this.was.add(p.getPos());
        while (this.was.size() > WakingDoubleEntity.late(p) + 1) {
            this.was.poll();
        }
        Vec3d there = this.was.peek(), to = there.subtract(self.getPos()).multiply(1.0, 0.0, 1.0);
        double far = to.length();
        self.face(there.add(0.0, 1.5, 0.0), 16.0F);
        self.setBodyYaw(self.getYaw());
        this.rest = Math.max(0, this.rest - 1);
        this.broken = Math.max(0, this.broken - 1);
        if (this.otherFor > 0 && (--this.otherFor == 0 || this.other == null || this.other.isRemoved())) {
            this.ends();
        }
        if (this.age < 50) {
            // the canvas has to come to rest first, and one's eyes
            still(self);
            return;
        }
        if (this.guard > 0 && --this.guard == 0) {
            self.clearActiveItem();
        }
        if (this.breath > 0) {
            still(self);
            if (--this.breath == 0) {
                this.cries(self, world, p);
            }
            return;
        }
        if (this.has(self, Table.Part.VOICE) && --this.cry <= 0 && far < CARRIES - 1.0) {
            this.breath = DRAWS_BREATH;
            this.cry = CRIES + self.getRandom().nextInt(60);
            self.clearActiveItem();
            this.guard = 0;
            world.playSound(null, self.getX(), self.getEyeY(), self.getZ(), WakingThings.WARY, SoundCategory.PLAYERS, 1.2F, 0.8F);
            return;
        }
        Vec3d way = to.multiply(1.0 / Math.max(0.001, far));
        if (!self.isOnGround()) {
            return;
        }
        if (far > REACH * 0.86) {
            self.setVelocity(way.x * this.pace() * (this.guard > 0 ? 0.5 : 1.0), self.getVelocity().y, way.z * this.pace() * (this.guard > 0 ? 0.5 : 1.0));
        } else {
            if (--this.sideFor <= 0) {
                this.sideFor = 14 + self.getRandom().nextInt(22);
                this.side = self.getRandom().nextBoolean() ? 1 : -1;
            }
            // to and fro, and back a step while the arm rests
            Vec3d across = new Vec3d(-way.z, 0.0, way.x).multiply(this.side * this.pace() * 0.55).add(way.multiply(this.rest > 6 && far < 2.0 ? -this.pace() * 0.5 : 0.0));
            self.setVelocity(across.x, self.getVelocity().y, across.z);
        }
        if (far <= REACH && this.rest == 0 && this.guard == 0) {
            this.rest = this.every;
            this.blows++;
            self.swing();
            boolean lucky = self.getRandom().nextFloat() < 0.08F + 0.12F * this.table.taken[2];
            Vec3d real = p.getPos().subtract(self.getPos());
            if (real.multiply(1.0, 0.0, 1.0).length() <= REACH + 0.25 && Math.abs(real.y) < 2.2 && p.getPos().distanceTo(there) < 1.45) {
                hurts(p, world.getDamageSources().mobAttack(self), this.takes * (lucky ? 1.5F : 1.0F));
                world.playSound(null, self.getX(), self.getY(), self.getZ(), lucky ? SoundEvents.ENTITY_PLAYER_ATTACK_CRIT : SoundEvents.ENTITY_PLAYER_ATTACK_STRONG, SoundCategory.PLAYERS, 0.8F, Morning.LOWER);
                if (lucky) {
                    world.spawnParticles(net.minecraft.particle.ParticleTypes.CRIT, p.getX(), p.getBodyY(0.6), p.getZ(), 10, 0.3, 0.3, 0.3, 0.2);
                }
            } else {
                world.playSound(null, self.getX(), self.getY(), self.getZ(), SoundEvents.ENTITY_PLAYER_ATTACK_NODAMAGE, SoundCategory.PLAYERS, 0.8F, Morning.LOWER);
            }
        }
        if (this.other != null && !this.other.isRemoved()) {
            this.shadow(self, world, p);
        }
    }

    private static void still(WakingDoubleEntity self) {
        self.setVelocity(self.getVelocity().multiply(0.4, 1.0, 0.4));
    }

    /** One's own voice, against one. */
    private void cries(WakingDoubleEntity self, ServerWorld world, ServerPlayerEntity p) {
        this.cries++;
        world.playSound(null, self.getX(), self.getEyeY(), self.getZ(), WakingThings.CRY, SoundCategory.PLAYERS, 1.4F, 1.0F);
        world.spawnParticles(net.minecraft.particle.ParticleTypes.SONIC_BOOM, self.getX(), self.getEyeY() - 0.2, self.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
        Vec3d to = p.getPos().subtract(self.getPos()).multiply(1.0, 0.0, 1.0);
        if (to.length() < CARRIES && !(p.isBlocking() && p.getRotationVec(1.0F).dotProduct(to.normalize()) < 0.0)) {
            Vec3d away = to.normalize();
            p.takeKnockback(0.95, -away.x, -away.z);
            p.velocityModified = true;
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 40, 0, false, false));
        }
    }

    // ------------------------------------------------------------------------------------------------ two of him

    private void splits(WakingDoubleEntity self, ServerWorld world, ServerPlayerEntity p) {
        this.twice = true;
        Vec3d to = p.getPos().subtract(self.getPos()).multiply(1.0, 0.0, 1.0).normalize(), side = new Vec3d(-to.z, 0.0, to.x);
        this.other = WakingDoubleEntity.of(p, world, new WakingDoubleEntity.Mind() {
            @Override
            public void tick(WakingDoubleEntity one, ServerWorld w) {
            }

            @Override
            public boolean strikes(WakingDoubleEntity one, DamageSource source, float amount) {
                // there was only thread in it
                one.apart();
                return false;
            }
        });
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            this.other.equipStack(slot, self.getEquippedStack(slot).copy());
        }
        this.other.lostAs(self);
        this.other.setCustomName(self.getCustomName());
        this.other.setCustomNameVisible(self.isCustomNameVisible());
        this.other.alive();
        this.otherFor = 200;
        // which of them is which one does not see: they come out of one another to both sides
        boolean left = self.getRandom().nextBoolean();
        Vec3d mid = self.getPos();
        this.other.at(mid.add(side.multiply(left ? 1.6 : -1.6)), self.getYaw(), 0.0F);
        self.at(mid.add(side.multiply(left ? -1.6 : 1.6)), self.getYaw(), 0.0F);
        world.spawnEntity(this.other);
        world.spawnParticles(WakingThings.STITCH_PARTICLE, mid.x, mid.y + 1.0, mid.z, 34, 0.9, 0.6, 0.9, 0.0);
        world.playSound(null, mid.x, mid.y + 1.0, mid.z, WakingThings.FACE_STANDS, SoundCategory.PLAYERS, 1.2F, 0.9F);
    }

    /** The other does what he does, on the other side of one, and does no harm. */
    private void shadow(WakingDoubleEntity self, ServerWorld world, ServerPlayerEntity p) {
        Vec3d to = p.getPos().subtract(this.other.getPos()).multiply(1.0, 0.0, 1.0);
        double far = to.length();
        this.other.face(p.getEyePos(), 16.0F);
        this.other.setBodyYaw(this.other.getYaw());
        if (this.other.isOnGround() && far > 2.2) {
            Vec3d v = to.multiply(this.pace() * 0.95 / far);
            this.other.setVelocity(v.x, this.other.getVelocity().y, v.z);
        } else {
            still(this.other);
        }
        if (far < 2.8 && this.age % (this.every + 3) == 0) {
            this.other.swing();
            world.playSound(null, this.other.getX(), this.other.getY(), this.other.getZ(), SoundEvents.ENTITY_PLAYER_ATTACK_NODAMAGE, SoundCategory.PLAYERS, 0.8F, Morning.LOWER);
        }
    }

    void ends() {
        if (this.other != null && !this.other.isRemoved()) {
            this.other.apart();
        }
        this.other = null;
        this.otherFor = 0;
    }

    // ------------------------------------------------------------------------------------------------ struck

    @Override
    public boolean strikes(WakingDoubleEntity self, DamageSource source, float amount) {
        if (this.table.phase() != Table.Phase.FIGHTS || this.age < 50 || !(source.getAttacker() instanceof ServerPlayerEntity by)) {
            return false;
        }
        if (this.guard > 0 && by.getPos().subtract(self.getPos()).normalize().dotProduct(Vec3d.fromPolar(0.0F, self.getYaw())) > 0.0) {
            self.getWorld().playSound(null, self.getX(), self.getY(), self.getZ(), SoundEvents.ITEM_SHIELD_BLOCK, SoundCategory.PLAYERS, 1.0F, 0.9F);
            if (((LivingEntity)by).getMainHandStack().getItem() instanceof AxeItem) {
                this.guard = 0;
                this.broken = 100;
                self.clearActiveItem();
                self.getWorld().playSound(null, self.getX(), self.getY(), self.getZ(), SoundEvents.ITEM_SHIELD_BREAK, SoundCategory.PLAYERS, 0.9F, 0.9F);
            }
            return false;
        }
        if (this.has(self, Table.Part.NAME) && by.hurtTime == 0 && amount > 2.0F) {
            // whoever strikes one who is called as they are strikes themselves
            hurts(by, by.getDamageSources().thorns(self), BACK);
        }
        if (!this.shield.isEmpty() && this.broken == 0 && this.guard == 0 && this.breath == 0 && self.getRandom().nextInt(3) == 0) {
            this.guard = 28;
            self.setCurrentHand(Hand.OFF_HAND);
        }
        if (this.has(self, Table.Part.FACE) && !this.twice && self.getHealth() < self.getMaxHealth() * 0.55F) {
            this.splits(self, (ServerWorld)self.getWorld(), by);
        }
        return true;
    }

    @Override
    public boolean yields(WakingDoubleEntity self) {
        this.ends();
        self.clearActiveItem();
        this.table.yields((ServerWorld)self.getWorld());
        return true;
    }

    // ------------------------------------------------------------------------------------------------ for checks

    int blows() {
        return this.blows;
    }

    int cries() {
        return this.cries;
    }

    boolean twice() {
        return this.twice;
    }

    WakingDoubleEntity other() {
        return this.other;
    }

    ItemStack weapon() {
        return this.weapon;
    }

    ItemStack shield() {
        return this.shield;
    }
}
