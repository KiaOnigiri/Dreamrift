package com.windykindy49.dreamrift.entity;

import com.windykindy49.dreamrift.core.Figures;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * A dream about someone: the figure of a player as the dreamer of this dream remembers them, in what they wore and held when the two
 * last had to do with one another. It stands still, a little paler than the living, and turns its head after whoever walks by.
 */
public class FigureEntity extends PathAwareEntity {
    private static final TrackedData<Optional<UUID>> WHO = DataTracker.registerData(FigureEntity.class, TrackedDataHandlerRegistry.OPTIONAL_UUID);
    private static final TrackedData<String> NAME = DataTracker.registerData(FigureEntity.class, TrackedDataHandlerRegistry.STRING);
    private static final TrackedData<String> HOW = DataTracker.registerData(FigureEntity.class, TrackedDataHandlerRegistry.STRING);
    /** Who remembers: a player's name, or the key of the name of a kind of creature. */
    private String keeper = "", keeperKey = "";
    private boolean keeperIsPlayer;

    public FigureEntity(EntityType<? extends FigureEntity> type, World world) {
        super(type, world);
        this.setAiDisabled(true);
        this.setInvulnerable(true);
        this.setPersistent();
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(WHO, Optional.empty());
        this.dataTracker.startTracking(NAME, "");
        this.dataTracker.startTracking(HOW, Figures.TRADED);
    }

    public void setup(UUID who, String name, String how, String keeper, boolean keeperIsPlayer, String keeperKey) {
        this.dataTracker.set(WHO, Optional.ofNullable(who));
        this.dataTracker.set(NAME, name);
        this.dataTracker.set(HOW, how);
        this.keeper = keeper;
        this.keeperIsPlayer = keeperIsPlayer;
        this.keeperKey = keeperKey;
    }

    public UUID getWho() {
        return this.dataTracker.get(WHO).orElse(null);
    }

    public String getWhoName() {
        return this.dataTracker.get(NAME);
    }

    public String getHow() {
        return this.dataTracker.get(HOW);
    }

    public String keeper() {
        return this.keeper;
    }

    public boolean keeperIsPlayer() {
        return this.keeperIsPlayer;
    }

    /** What marks the one who remembers, so that a figure is paid for once for each of them. */
    public String keeperKey() {
        return this.keeperKey;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient() && this.age % 4 == 0) {
            // a memory looks at whoever passes: only the head moves
            PlayerEntity near = this.getWorld().getClosestPlayer(this, 8.0);
            if (near != null) {
                double dx = near.getX() - this.getX(), dz = near.getZ() - this.getZ();
                float want = (float)(Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
                float turn = net.minecraft.util.math.MathHelper.clamp(net.minecraft.util.math.MathHelper.wrapDegrees(want - this.bodyYaw), -60.0F, 60.0F);
                this.headYaw = this.bodyYaw + turn;
            } else {
                this.headYaw = this.bodyYaw;
            }
        }
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand == Hand.MAIN_HAND && player instanceof ServerPlayerEntity sp) {
            Figures.touch(sp, this);
            return ActionResult.SUCCESS;
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        return (source.isOf(DamageTypes.OUT_OF_WORLD) || source.isOf(DamageTypes.GENERIC_KILL)) && super.damage(source, amount);
    }

    @Override
    public boolean shouldSave() {
        return false;
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushAway(net.minecraft.entity.Entity entity) {
    }

    @Override
    protected boolean shouldDropLoot() {
        return false;
    }

    @Override
    protected void dropEquipment(DamageSource source, int lootingMultiplier, boolean allowDrops) {
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return null;
    }
}
