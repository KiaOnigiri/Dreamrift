package com.windykindy49.dreamrift.quiet.entity;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.guard.Mind;
import com.windykindy49.dreamrift.quiet.Duty;
import com.windykindy49.dreamrift.quiet.QuietLearn;
import com.windykindy49.dreamrift.quiet.QuietMore;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * A magpie out of somebody else's dream. It has seen that something hangs there and wants to know what is in it: it sits down on it and pecks. Struck, it is off with a great to-do, and is back when it has got over that; but
 * whatever glitters is dearer to it than anything that could be in there, and with that it flies off for good.
 */
public class MagpieEntity extends NightEntity {
    /** What each peck of its beak costs; how long it is from one to the next, in ticks; how far off it sees what glitters, in blocks; and for how long it circles when it has been struck, in ticks. */
    public static double PECKS = 1.6, SEES = 14.0;
    public static int EVERY = 15, SCARED = 90;
    /** What glitters. */
    public static final TagKey<Item> SHINES = TagKey.of(RegistryKeys.ITEM, Dreamrift.id("quiet_shiny"));
    public static final byte FLIES = 0, SITS = 1;
    private static final TrackedData<Byte> STATE = DataTracker.registerData(MagpieEntity.class, TrackedDataHandlerRegistry.BYTE);
    private static final TrackedData<Integer> PECKED = DataTracker.registerData(MagpieEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private final float way;
    private int at, scared, off;
    /** On the side of whoever looks: how far its wings are folded; how far into a peck it is; where its wings are in their beat; and how it leans in a turn. */
    public float folds, foldsBefore, pecks, pecksBefore, beat, beatBefore, roll, rollBefore;
    private int pecked;

    public MagpieEntity(EntityType<? extends MagpieEntity> type, World world) {
        super(type, world);
        this.way = this.random.nextFloat() * 6.28F;
        this.setNoGravity(true);
        this.noClip = true;
        this.setEquipmentDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return made(8.0, 0.2).add(EntityAttributes.GENERIC_FLYING_SPEED, 0.2);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(STATE, FLIES);
        this.dataTracker.startTracking(PECKED, 0);
    }

    public byte state() {
        return this.dataTracker.get(STATE);
    }

    private void state(byte now) {
        if (this.state() != now) {
            this.dataTracker.set(STATE, now);
        }
    }

    private double pace() {
        return this.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED) / 0.2;
    }

    @Override
    protected void comes(Duty duty) {
        if (this.off > 0) {
            // away with it, up and out, and nobody sees it again
            this.state(FLIES);
            this.there(false);
            Vec3d out = this.getPos().subtract(duty.head());
            this.flies(new Vec3d(out.x, 9.0 + Math.abs(out.y), out.z), 20.0, 1.5);
            if (++this.off > 90) {
                duty.gone(this);
                this.discard();
            }
            return;
        }
        if (this.scared > 0) {
            this.scared--;
            this.state(FLIES);
            this.there(false);
            this.circles(duty.head(), 5.5, 4.0, 1.4);
            return;
        }
        Vec3d shines = this.age % 5 == 0 || this.prize != null ? this.glitters() : null;
        if (shines != null) {
            this.state(FLIES);
            this.there(false);
            this.flies(shines.add(0.0, 0.2, 0.0).subtract(this.getPos()), shines.distanceTo(this.getPos()), 1.2);
            return;
        }
        Vec3d top = duty.head(), to = top.subtract(this.getPos());
        double far = to.length();
        if (far > 0.5) {
            this.state(FLIES);
            this.there(false);
            this.at = 0;
            this.flies(to, far, 1.0);
            return;
        }
        this.state(SITS);
        this.there(true);
        this.setVelocity(to.multiply(0.4));
        if (++this.at >= EVERY) {
            // three times, and then it cocks its head and listens
            this.at = this.dataTracker.get(PECKED) % 3 == 2 ? -14 : 0;
            this.dataTracker.set(PECKED, this.dataTracker.get(PECKED) + 1);
            this.playSound(QuietMore.MAGPIE_PECKS, 0.8F, 0.95F + this.random.nextFloat() * 0.1F);
            duty.beset((float)PECKS);
            duty.stirs();
        }
    }

    private Entity prize;

    /** Something glitters there: where it is. If it has got to it, it has it. */
    private Vec3d glitters() {
        if (this.prize == null || this.prize.isRemoved()) {
            double least = SEES * SEES;
            this.prize = null;
            for (Entity e : this.getWorld().getOtherEntities(this, this.getBoundingBox().expand(SEES), e -> e instanceof LightEntity || e instanceof ItemEntity i && i.getStack().isIn(SHINES))) {
                double far = e.squaredDistanceTo(this);
                if (far < least) {
                    least = far;
                    this.prize = e;
                }
            }
        }
        if (this.prize == null) {
            return null;
        }
        if (this.prize.squaredDistanceTo(this) < 0.8) {
            ItemStack has = this.prize instanceof ItemEntity i ? i.getStack().copyWithCount(1) : new ItemStack(com.windykindy49.dreamrift.quiet.QuietThings.MOONLIGHT);
            if (this.prize instanceof ItemEntity i) {
                if (i.getOwner() != null) {
                    QuietLearn.by(i.getOwner(), "magpie");
                }
                i.getStack().decrement(1);
                if (i.getStack().isEmpty()) {
                    i.discard();
                }
            } else {
                this.prize.discard();
            }
            this.equipStack(EquipmentSlot.MAINHAND, has);
            this.playSound(QuietMore.MAGPIE_CHATTERS, 1.0F, 1.1F);
            this.prize = null;
            this.off = 1;
        }
        return this.prize == null ? null : this.prize.getPos();
    }

    @Override
    protected void kept(Duty duty) {
        this.state(FLIES);
    }

    /** A few strokes of its wings, and on without any; from afar high, and down onto it at the end. */
    private void flies(Vec3d to, double far, double quick) {
        float t = this.age * 0.19F + this.way;
        double loose = MathHelper.clamp((far - 1.0) / 6.0, 0.0, 1.0), high = MathHelper.clamp((far - 2.5) / 8.0, 0.0, 1.0) * 2.4;
        Vec3d flat = new Vec3d(-to.z, 0.0, to.x);
        flat = flat.lengthSquared() < 1.0E-4 ? Vec3d.ZERO : flat.normalize();
        Vec3d aim = to.add(0.0, high, 0.0).normalize().multiply(0.21 * this.pace() * quick * MathHelper.clamp(0.35 + far * 0.4, 0.35, 1.0)).add(flat.multiply(MathHelper.sin(t * 0.5F) * 0.05 * loose)).add(0.0, MathHelper.sin(t) * 0.035 * loose, 0.0);
        this.setVelocity(this.getVelocity().lerp(aim, 0.24));
        this.faces(this.getPos().add(this.getVelocity()), 18.0F);
    }

    private void circles(Vec3d about, double wide, double high, double quick) {
        float t = this.age * 0.07F + this.way;
        Vec3d to = about.add(MathHelper.cos(t) * wide, high + MathHelper.sin(t * 1.7F) * 0.6, MathHelper.sin(t) * wide).subtract(this.getPos());
        this.setVelocity(this.getVelocity().lerp(to.normalize().multiply(0.24 * this.pace() * quick), 0.2));
        this.faces(this.getPos().add(this.getVelocity()), 18.0F);
    }

    @Override
    public void heads(Vec3d to, double pace) {
        this.circles(to, 1.2, 1.3, 0.8);
    }

    @Override
    public void stays() {
        this.setVelocity(this.getVelocity().multiply(0.6));
    }

    @Override
    public float yields(Mind.Way way) {
        return way == Mind.Way.CALLED ? 1.4F : way == Mind.Way.HELD ? 0.8F : 1.0F;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        boolean hurt = super.damage(source, amount);
        if (hurt && this.isAlive()) {
            this.scared = SCARED;
            this.at = 0;
            this.playSound(QuietMore.MAGPIE_CHATTERS, 1.0F, 0.95F + this.random.nextFloat() * 0.1F);
            if (this.getWorld() instanceof net.minecraft.server.world.ServerWorld w) {
                w.spawnParticles(com.windykindy49.dreamrift.quiet.QuietThings.FEATHER, this.getX(), this.getBodyY(0.5), this.getZ(), 5, 0.2, 0.2, 0.2, 0.03);
            }
        }
        return hurt;
    }

    private boolean inside() {
        BlockPos at = BlockPos.ofFloored(this.getX(), this.getBodyY(0.5), this.getZ());
        return this.getWorld().getBlockState(at).isOpaqueFullCube(this.getWorld(), at);
    }

    @Override
    public boolean isGlowing() {
        return super.isGlowing() || this.getWorld().isClient() && this.inside();
    }

    @Override
    public int getTeamColorValue() {
        return this.inside() ? com.windykindy49.dreamrift.quiet.NightComer.SHADE : super.getTeamColorValue();
    }

    @Override
    public void travel(Vec3d movementInput) {
        if (this.isLogicalSideForUpdatingMovement()) {
            this.move(net.minecraft.entity.MovementType.SELF, this.getVelocity());
        }
        this.updateLimbs(false);
    }

    @Override
    public void tick() {
        // (asleep it lies where it has come down)
        boolean sleeps = com.windykindy49.dreamrift.core.Slumber.sleeps(this);
        this.noClip = !sleeps && this.isAlive();
        this.setNoGravity(!sleeps && this.isAlive());
        if (sleeps && !this.getWorld().isClient()) {
            this.state(SITS);
            this.setVelocity(this.getVelocity().multiply(0.6, 0.9, 0.6).add(0.0, -0.03, 0.0));
        }
        super.tick();
        if (this.getWorld().isClient()) {
            this.foldsBefore = this.folds;
            this.pecksBefore = this.pecks;
            this.beatBefore = this.beat;
            this.rollBefore = this.roll;
            this.folds += ((this.state() == SITS ? 1.0F : 0.0F) - this.folds) * 0.25F;
            this.pecks = Math.max(0.0F, this.pecks - 0.2F);
            int now = this.dataTracker.get(PECKED);
            if (now != this.pecked) {
                this.pecked = now;
                this.pecks = 1.0F;
            }
            // (a burst of beats, and a stretch without)
            this.beat += MathHelper.sin(this.age * 0.16F + this.way) > -0.25F ? 1.05F : 0.12F;
            this.roll += (MathHelper.clamp(MathHelper.wrapDegrees(this.getYaw() - this.prevYaw) * 2.6F, -34.0F, 34.0F) - this.roll) * 0.2F;
        }
    }

    @Override
    protected void fall(double heightDifference, boolean onGround, BlockState state, BlockPos landedPosition) {
    }

    @Override
    protected MoveEffect getMoveEffect() {
        return MoveEffect.NONE;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.state() == FLIES ? QuietMore.MAGPIE_CHATTERS : null;
    }

    @Override
    public int getMinAmbientSoundDelay() {
        return 110;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return QuietMore.MAGPIE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return QuietMore.MAGPIE_HURT;
    }

    @Override
    public int light() {
        return 2;
    }
}
