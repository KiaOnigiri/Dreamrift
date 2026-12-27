package com.windykindy49.dreamrift.bed.entity;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.other.Elsewhere;
import com.windykindy49.dreamrift.bed.other.Visit;
import com.windykindy49.dreamrift.bed.room.Theme;
import java.util.Optional;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/** Whoever lives in the room of another child, and has stood by it for as long as there has been a bed in it: a parrot, a robot, a knight, a dinosaur with three horns, a cat. They have lost something, and they know what helps. */
public class HostEntity extends PathAwareEntity implements Speech.Speaks {
    private static final TrackedData<Byte> THEME = DataTracker.registerData(HostEntity.class, TrackedDataHandlerRegistry.BYTE), CHEERS = DataTracker.registerData(HostEntity.class, TrackedDataHandlerRegistry.BYTE);
    private static final TrackedData<Optional<Text>> SAYS = DataTracker.registerData(HostEntity.class, TrackedDataHandlerRegistry.OPTIONAL_TEXT_COMPONENT);
    private final Speech speech = new Speech(this, SAYS);
    public int cheeredAt = -1000;

    public HostEntity(EntityType<? extends HostEntity> type, World world) {
        super(type, world);
        this.setPersistent();
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 40.0).add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.0);
    }

    public void of(Theme theme) {
        this.dataTracker.set(THEME, (byte)theme.ordinal());
    }

    public Theme theme() {
        return Theme.of(this.dataTracker.get(THEME));
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(THEME, (byte)0);
        this.dataTracker.startTracking(CHEERS, (byte)0);
        this.dataTracker.startTracking(SAYS, Optional.empty());
    }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (this.speech != null) {
            this.speech.heard(data);
        }
        if (CHEERS.equals(data)) {
            this.cheeredAt = this.age;
        }
    }

    @Override
    public Speech speech() {
        return this.speech;
    }

    public void say(Text what) {
        this.speech.say(what);
        this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(), BedSounds.HOSTS[this.theme().ordinal()], SoundCategory.NEUTRAL, 1.0F, 0.95F + this.random.nextFloat() * 0.1F);
    }

    /** They are glad, or lend a hand. */
    public void cheers(boolean aloud) {
        this.dataTracker.set(CHEERS, (byte)(this.dataTracker.get(CHEERS) + 1));
        if (aloud) {
            this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(), BedSounds.HOSTS[this.theme().ordinal()], SoundCategory.NEUTRAL, 0.8F, 1.15F);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            return;
        }
        this.speech.tick();
        this.setVelocity(0.0, Math.min(0.0, this.getVelocity().y), 0.0);
        PlayerEntity p = this.getWorld().getClosestPlayer(this, 16.0);
        if (p != null) {
            float want = (float)(MathHelper.atan2(p.getZ() - this.getZ(), p.getX() - this.getX()) * 57.29577951308232) - 90.0F;
            this.setHeadYaw(this.getHeadYaw() + MathHelper.clamp(MathHelper.wrapDegrees(want - this.getHeadYaw()), -8.0F, 8.0F));
            float off = MathHelper.wrapDegrees(this.getHeadYaw() - this.bodyYaw);
            if (Math.abs(off) > 55.0F) {
                this.setYaw(this.getYaw() + Math.signum(off) * 3.0F);
                this.bodyYaw = this.getYaw();
            }
            this.setPitch((float)-(MathHelper.atan2(p.getEyeY() - this.getEyeY(), Math.max(1.0, this.distanceTo(p))) * 57.29577951308232) * 0.6F);
        }
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand == Hand.OFF_HAND) {
            return ActionResult.PASS;
        }
        if (player instanceof ServerPlayerEntity sp) {
            Visit v = Elsewhere.visit(this);
            if (v != null) {
                v.meets(sp, player.getStackInHand(hand));
            }
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (source.isOf(net.minecraft.entity.damage.DamageTypes.OUT_OF_WORLD) || source.isOf(net.minecraft.entity.damage.DamageTypes.GENERIC_KILL)) {
            return super.damage(source, amount);
        }
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushAway(Entity entity) {
    }

    @Override
    public boolean canBreatheInWater() {
        return true;
    }

    @Override
    public boolean isPushedByFluids() {
        return false;
    }

    @Override
    protected Text getDefaultName() {
        return Text.translatable("entity.dreamrift.bed_host." + this.theme().id);
    }

    @Override
    public boolean shouldSave() {
        return false;
    }

    @Override
    public boolean canImmediatelyDespawn(double distance) {
        return false;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putByte("theme", this.dataTracker.get(THEME));
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.dataTracker.set(THEME, nbt.getByte("theme"));
    }
}
