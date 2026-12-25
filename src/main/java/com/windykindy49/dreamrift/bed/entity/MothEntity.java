package com.windykindy49.dreamrift.bed.entity;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.block.Candle;
import com.windykindy49.dreamrift.bed.block.Fort;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.night.BedLearn;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Room;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * A moth. By light it sits on a coat with its wings laid together, and is as small as moths are to a child. In the dark it is as large as a wolf, and hungry:
 * for the blanket of the one who sleeps, for that of a fort, for what somebody has on. It shuns lavender. And if a flame burns anywhere near, it forgets
 * what it was about.
 */
public class MothEntity extends Foe {
    /** From how far it sees a flame, and a blanket on its pegs, in blocks. */
    public static double FLAME = 18.0, CLOTH = 16.0;
    /** How near it comes to a sachet of lavender that somebody has on them, and to one that lies somewhere, in blocks. */
    public static double SCENT = 5.0, SCENT_LAID = 8.0;
    /** How much of what one wears it eats at a bite, in uses of it; and how fast it eats a blanket: so much of its hold each second. */
    public static int EATS = 12;
    public static float GNAWS = 3.0F;
    private BlockPos flame;
    private Fort.FortEntity cloth;
    private Vec3d scent;
    private int climbs, mills;
    private boolean burnt;
    /** For the client: how far its wings are laid together over its back. */
    public float folds = 1.0F, foldsWas = 1.0F;

    public MothEntity(EntityType<? extends MothEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 18.0).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.3).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 3.0).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 24.0);
    }

    @Override
    protected float own() {
        return this.thing() ? 0.28F : 1.0F;
    }

    @Override
    protected float grows() {
        return 0.4F;
    }

    @Override
    public float dread() {
        return 0.6F * this.size();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            this.foldsWas = this.folds;
            boolean sits = this.thing() && (this.isOnGround() || this.getVelocity().lengthSquared() < 4.0E-4);
            this.folds = MathHelper.clamp(this.folds + (sits ? 0.14F : -0.2F), 0.0F, 1.0F);
            return;
        }
        if (this.thing()) {
            // caught by the light in the air it comes down as a leaf does
            if (!this.isOnGround() && this.climbs != -1) {
                this.setVelocity(MathHelper.sin(this.age * 0.35F) * 0.05, -0.07, MathHelper.cos(this.age * 0.29F) * 0.05);
            }
        } else {
            this.climbs = Math.max(0, this.climbs);
            if (this.age % 14 == 0) {
                this.playSound(BedSounds.MOTH_FLIES, 0.55F, 0.92F + this.random.nextFloat() * 0.16F);
            }
        }
    }

    /** It sits here as long as nothing startles it, on whatever is beside or below it. */
    public void perch() {
        this.climbs = -1;
    }

    // ------------------------------------------------------------------ what it knows of
    private void looks() {
        this.flame = Candle.near(this.getWorld(), this.getPos(), FLAME);
        this.cloth = null;
        if (this.flame == null) {
            double near = CLOTH * CLOTH;
            for (Fort.FortEntity f : Fort.standing(this.getWorld())) {
                double q = f.getPos().getSquaredDistance(this.getPos());
                if (q < near && !f.travels()) {
                    near = q;
                    this.cloth = f;
                }
            }
        }
        this.scent = null;
        double best = Double.MAX_VALUE;
        for (PlayerEntity p : this.getWorld().getPlayers()) {
            double q = p.squaredDistanceTo(this);
            if (q < 64.0 && !p.isSpectator()) {
                ItemStack sachet = sachet(p);
                if (sachet != null) {
                    if (this.age % 20 == 0 && !p.isCreative()) {
                        wears(p, sachet);
                    }
                    if (q < SCENT * SCENT && q < best) {
                        best = q;
                        this.scent = p.getPos();
                    }
                }
            }
        }
        for (FoundEntity f : this.getWorld().getEntitiesByClass(FoundEntity.class, this.getBoundingBox().expand(SCENT_LAID), f -> !f.lost() && f.stack().isOf(BedItems.LAVENDER))) {
            double q = f.squaredDistanceTo(this);
            if (q < SCENT_LAID * SCENT_LAID && q < best) {
                best = q;
                this.scent = f.getPos();
            }
        }
    }

    /** The sachet of lavender this one has on them, or null. */
    public static ItemStack sachet(PlayerEntity p) {
        for (int i = 0; i < p.getInventory().size(); i++) {
            if (p.getInventory().getStack(i).isOf(BedItems.LAVENDER)) {
                return p.getInventory().getStack(i);
            }
        }
        return null;
    }

    /** The scent goes out of it by and by, for as long as it keeps something off. */
    private static void wears(PlayerEntity p, ItemStack sachet) {
        if (sachet.damage(1, p.getRandom(), p instanceof ServerPlayerEntity sp ? sp : null)) {
            sachet.decrement(1);
            p.getWorld().playSound(null, p.getBlockPos(), BedSounds.CLOTH, SoundCategory.PLAYERS, 0.5F, 1.4F);
        }
    }

    /** The light of what it flies into does not make a small thing of it. */
    @Override
    protected boolean careless() {
        return this.flame != null;
    }

    /** With a flame before its eyes it sees nobody; and whoever smells of lavender is not to be eaten. */
    @Override
    protected boolean hidden(LivingEntity who) {
        return super.hidden(who) || this.flame != null || who instanceof PlayerEntity p && sachet(p) != null;
    }

    @Override
    protected void mobTick() {
        if (!this.thing() && this.age % 10 == 0) {
            this.looks();
        }
        if (!this.thing() && this.flame != null) {
            // nothing else counts now
            this.setTarget(null);
            Vec3d at = Candle.flame(this.flame);
            if (!this.getWorld().getBlockState(this.flame).isOf(Candle.CANDLE)) {
                this.flame = null;
            } else if (at.squaredDistanceTo(this.getBoundingBox().getCenter()) < 0.9) {
                this.burns();
            } else {
                this.flies(at, 0.34, true);
            }
            return;
        }
        if (!this.thing() && this.scent != null) {
            Vec3d away = this.getPos().subtract(this.scent).multiply(1.0, 0.0, 1.0);
            away = away.lengthSquared() < 0.01 ? Vec3d.fromPolar(0.0F, this.getYaw()) : away.normalize();
            this.flies(this.getPos().add(away.multiply(6.0)).add(0.0, 1.5, 0.0), 0.3, false);
            return;
        }
        super.mobTick();
    }

    /** It has got what it wanted. */
    private void burns() {
        ServerWorld world = (ServerWorld)this.getWorld();
        Candle.melts(world, this.flame);
        this.burnt = true;
        this.setOnFireFor(4);
        world.playSound(null, this.getX(), this.getY(), this.getZ(), BedSounds.MOTH_BURNS, SoundCategory.HOSTILE, 1.0F, 1.0F);
        NightRun run = this.run();
        if (run != null) {
            run.foes.down(this);
            CaptainEntity.did(run, CaptainEntity.Order.MOTHS);
        }
        for (ServerPlayerEntity p : world.getPlayers(p -> p.squaredDistanceTo(this) < 32.0 * 32.0)) {
            BedLearn.met(p, this);
            BedLearn.grant(p, "moth_flame");
        }
        this.damage(this.getDamageSources().onFire(), 1000.0F);
    }

    // ------------------------------------------------------------------ how it gets about
    /** Where it was a while ago, and for how long yet it goes some other way, because it has not got on. */
    private Vec3d been = Vec3d.ZERO, other = Vec3d.ZERO;
    private int astray;

    /** As moths fly: never by the straight way, and up when something is before it. */
    private void flies(Vec3d to, double pace, boolean close) {
        if (this.age % 40 == 0) {
            // (under a roof, or in a corner, it would go on for ever against the same wall)
            boolean stuck = this.been.squaredDistanceTo(this.getPos()) < 1.0 && to.squaredDistanceTo(this.getPos()) > 9.0;
            this.been = this.getPos();
            if (stuck) {
                double a = this.random.nextDouble() * Math.PI * 2.0;
                Vec3d off = this.getPos().subtract(to).multiply(1.0, 0.0, 1.0).normalize();
                this.other = off.multiply(0.8).add(Math.cos(a), this.random.nextDouble() - 0.7, Math.sin(a)).multiply(8.0);
                this.astray = 26;
            }
        }
        if (this.astray > 0) {
            this.astray--;
            to = this.getPos().add(this.other);
            close = false;
        }
        Vec3d here = this.getBoundingBox().getCenter(), way = to.subtract(here);
        double far = way.length();
        if (far < 0.05) {
            return;
        }
        way = way.multiply(1.0 / far);
        if (this.horizontalCollision) {
            this.climbs = 14;
        } else if (this.climbs > 0) {
            this.climbs--;
        }
        double t = this.age + this.getId() * 37 % 200, slack = close ? Math.min(1.0, far / 5.0) : 1.0;
        Vec3d side = new Vec3d(-way.z, 0.0, way.x).multiply(Math.sin(t * 0.21) * 0.55 * slack);
        Vec3d v = way.add(side).add(0.0, Math.sin(t * 0.33) * 0.35 * slack + (this.climbs > 0 ? 1.1 : 0.0), 0.0).multiply(pace * Math.min(1.0, 0.35 + far / 4.0));
        this.setVelocity(this.getVelocity().multiply(0.78).add(v.multiply(0.22)));
        this.velocityDirty = true;
        this.face(to, 14.0F);
    }

    @Override
    protected void go(Vec3d to, boolean hunts) {
        this.flies(to.add(0.0, hunts ? 0.9 : 1.6, 0.0), hunts ? 0.42 : 0.30, hunts);
    }

    @Override
    protected void march() {
        NightRun run = this.run();
        if (run == null) {
            this.flies(this.getPos().add(Vec3d.fromPolar(0.0F, this.age * 1.5F).multiply(4.0)), 0.18, false);
            return;
        }
        if (this.cloth != null && !this.cloth.isRemoved()) {
            Vec3d top = Vec3d.ofCenter(this.cloth.getPos()).add(0.0, 0.8, 0.0);
            if (top.squaredDistanceTo(this.getPos()) < 5.0) {
                if (this.age % 20 == 0) {
                    this.cloth.gnaw(GNAWS);
                    this.crumbs(top);
                }
                this.flies(top, 0.12, true);
            } else {
                this.flies(top, 0.30, true);
            }
            return;
        }
        // the largest blanket there is. It goes about over it, and eats
        Vec3d here = Rooms.local(this.getPos());
        this.mills++;
        double a = this.mills * 0.012 + this.getId();
        Vec3d bed = new Vec3d((Room.BED_X0 + Room.BED_X1) * 0.55 + Math.cos(a) * 12.0, Room.BED_TOP + 5.0 + Math.sin(a * 2.3) * 2.0, Room.BED_Z0 + 24.0 + Math.sin(a) * 14.0);
        if (here.x > Room.W - 4) {
            // out of the wardrobe first, by its doors
            bed = new Vec3d(Room.W - 12, 16.0, 87.0);
        }
        this.flies(run.at(bed.x, bed.y, bed.z), 0.32, true);
        if (this.age % 50 == 0 && here.squaredDistanceTo(bed) < 400.0) {
            this.crumbs(this.getPos());
        }
    }

    private void crumbs(Vec3d at) {
        this.playSound(BedSounds.MOTH_EATS, 0.8F, 0.95F + this.random.nextFloat() * 0.1F);
        ((ServerWorld)this.getWorld()).spawnParticles(new net.minecraft.particle.ItemStackParticleEffect(net.minecraft.particle.ParticleTypes.ITEM, new ItemStack(BedItems.SCRAP)), at.x, at.y, at.z, 6, 0.4, 0.2, 0.4, 0.04);
    }

    @Override
    protected double reach() {
        return 0.8;
    }

    @Override
    protected int pause() {
        return 26;
    }

    @Override
    protected void bite(LivingEntity target) {
        if (!target.damage(this.getDamageSources().mobAttack(this), this.blow())) {
            return;
        }
        List<EquipmentSlot> worn = new ArrayList<>();
        for (EquipmentSlot s : new EquipmentSlot[]{EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD}) {
            if (target.getEquippedStack(s).isDamageable()) {
                worn.add(s);
            }
        }
        if (!worn.isEmpty()) {
            EquipmentSlot s = worn.get(this.random.nextInt(worn.size()));
            target.getEquippedStack(s).damage(EATS, target, e -> e.sendEquipmentBreakStatus(s));
        }
        this.crumbs(target.getPos().add(0.0, 1.0, 0.0));
        // and off again, a little way
        Vec3d away = this.getPos().subtract(target.getPos()).multiply(1.0, 0.0, 1.0).normalize();
        this.setVelocity(away.x * 0.35, 0.3, away.z * 0.35);
    }

    @Override
    protected void turnsUnseen(NightRun run) {
        // (it sits as it sat down)
    }

    @Override
    protected void fall(double heightDifference, boolean onGround, net.minecraft.block.BlockState state, BlockPos landedPosition) {
        this.fallDistance = 0.0F;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.burnt ? null : BedSounds.MOTH_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return this.burnt ? null : BedSounds.MOTH_FALLS;
    }

    @Override
    protected void dropLoot(DamageSource source, boolean causedByPlayer) {
        if (!this.burnt) {
            this.dropStack(new ItemStack(BedItems.SILK, 1 + this.random.nextInt(2)));
        }
    }
}
