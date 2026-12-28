package com.windykindy49.dreamrift.entity;

import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Slumber;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.LookAtCustomerGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.StopFollowingCustomerGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.MerchantEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOfferList;
import net.minecraft.world.World;

/**
 * The Sandman. Now and then he comes into the waking world for a night with his sack, and trades the pollen of dreams for sleepy sand
 * and for pages; he has one night candle to sell. He does not fight: struck, he throws his sand and is gone. At dawn he is gone anyway.
 */
public class SandmanEntity extends MerchantEntity {
    /** On the common plane he keeps a stall, and stays by it: there he sells the things of the plane for dreams, to each dreamer by how he stands with them. */
    private net.minecraft.util.math.BlockPos stall;

    public void keepStall(net.minecraft.util.math.BlockPos stall) {
        this.stall = stall;
        this.setPositionTarget(stall, 3);
    }

    /** On a shoal of the lost stands one of his kind who trades in nothing but what has fallen into the void: each buys back only their own. */
    private static final net.minecraft.entity.data.TrackedData<Boolean> LOST = net.minecraft.entity.data.DataTracker.registerData(SandmanEntity.class,
        net.minecraft.entity.data.TrackedDataHandlerRegistry.BOOLEAN);

    /** Whether he has nodded off beside his sack, for once in his life: somebody watches over it, on a chair of the quiet hour. It is not written down: whenever the game is begun again he is awake. */
    private static final net.minecraft.entity.data.TrackedData<Boolean> NAPS = net.minecraft.entity.data.DataTracker.registerData(SandmanEntity.class,
        net.minecraft.entity.data.TrackedDataHandlerRegistry.BOOLEAN);

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(LOST, false);
        this.dataTracker.startTracking(NAPS, false);
    }

    /** (For whoever draws him asleep on an island: his sack stands before him there, and is not on his back.) */
    public boolean without;

    public boolean naps() {
        return this.dataTracker.get(NAPS);
    }

    public void naps(boolean now) {
        if (this.naps() != now) {
            this.dataTracker.set(NAPS, now);
            this.getNavigation().stop();
        }
    }

    /** His sack is empty: he starts up, and is gone. */
    public void robbed() {
        this.vanish();
    }

    public boolean tradesLost() {
        return this.dataTracker.get(LOST);
    }

    public void tradeLost() {
        this.dataTracker.set(LOST, true);
    }

    @Override
    protected net.minecraft.text.Text getDefaultName() {
        return this.tradesLost() ? net.minecraft.text.Text.translatable("entity.dreamrift.lost_trader") : super.getDefaultName();
    }

    public boolean keepsStall() {
        return this.stall != null;
    }

    @Override
    public void writeCustomDataToNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        if (this.stall != null) {
            nbt.putLong("Stall", this.stall.asLong());
        }
        nbt.putBoolean("Lost", this.tradesLost());
    }

    @Override
    public void readCustomDataFromNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("Stall")) {
            this.keepStall(net.minecraft.util.math.BlockPos.fromLong(nbt.getLong("Stall")));
        }
        this.dataTracker.set(LOST, nbt.getBoolean("Lost"));
    }

    public SandmanEntity(EntityType<? extends SandmanEntity> type, World world) {
        super(type, world);
        this.setPersistent();
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 40.0).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.32);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(0, new net.minecraft.entity.ai.goal.Goal() {
            {
                this.setControls(java.util.EnumSet.of(Control.MOVE, Control.LOOK, Control.JUMP));
            }

            @Override
            public boolean canStart() {
                return SandmanEntity.this.naps();
            }
        });
        this.goalSelector.add(1, new StopFollowingCustomerGoal(this));
        this.goalSelector.add(1, new EscapeDangerGoal(this, 1.2));
        this.goalSelector.add(2, new LookAtCustomerGoal(this));
        this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.6));
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
    }

    @Override
    protected void fillRecipes() {
        TradeOfferList offers = this.getOffers();
        offers.add(new TradeOffer(new ItemStack(ModItems.DREAM_POLLEN, 6), new ItemStack(ModItems.SLEEPY_SAND, 3), 8, 2, 0.0F));
        offers.add(new TradeOffer(new ItemStack(ModItems.DREAM_POLLEN, 12), new ItemStack(ModItems.SONNIK_PAGE), 2, 6, 0.0F));
        offers.add(new TradeOffer(new ItemStack(ModItems.DREAM_POLLEN, 16), new ItemStack(ModItems.POTION_PAGE), 1, 8, 0.0F));
        offers.add(new TradeOffer(new ItemStack(ModItems.DREAM_POLLEN, 24), new ItemStack(ModItems.NIGHT_CANDLE), 1, 10, 0.0F));
    }

    @Override
    protected void afterUsing(TradeOffer offer) {
        if (this.tradesLost() && this.getCustomer() instanceof ServerPlayerEntity buyer) {
            com.windykindy49.dreamrift.plane.PlanePlaces.reclaimed(buyer, offer);
        } else if (this.stall != null && this.getCustomer() instanceof ServerPlayerEntity buyer) {
            com.windykindy49.dreamrift.plane.SandmanShop.bought(buyer, offer);
        }
        if (this.getWorld() instanceof ServerWorld world) {
            world.spawnParticles(ModParticles.SAND_CLOUD, this.getX(), this.getBodyY(0.7), this.getZ(), 8, 0.3, 0.3, 0.3, 0.01);
        }
    }

    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (this.naps()) {
            return ActionResult.PASS;
        }
        if (this.isAlive() && !this.hasCustomer()) {
            if (!this.getWorld().isClient() && this.tradesLost()) {
                // he lays out what this one has let fall, and nothing else
                this.offers = com.windykindy49.dreamrift.plane.PlanePlaces.lostOffers((ServerPlayerEntity)player);
                if (this.offers.isEmpty()) {
                    player.sendMessage(net.minecraft.text.Text.translatable("message.dreamrift.lost_trader.nothing"), true);
                    return ActionResult.SUCCESS;
                }
                this.setCustomer(player);
                this.sendOffers(player, this.getDisplayName(), 1);
                return ActionResult.SUCCESS;
            }
            if (!this.getWorld().isClient() && this.stall != null) {
                // at his stall the goods are laid out anew for each who comes, by how he stands with them
                this.offers = com.windykindy49.dreamrift.plane.SandmanShop.offers((ServerPlayerEntity)player);
                Sonnik.learn((ServerPlayerEntity)player, "shop");
            }
            if (!this.getWorld().isClient() && !this.getOffers().isEmpty()) {
                this.setCustomer(player);
                this.sendOffers(player, this.getDisplayName(), 1);
                Sonnik.learn((ServerPlayerEntity)player, "sandman");
            }
            return ActionResult.success(this.getWorld().isClient());
        }
        return super.interactMob(player, hand);
    }

    @Override
    public boolean isLeveledMerchant() {
        return false;
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        if (this.naps()) {
            return;
        }
        // he belongs to the night; on the plane of dreams it is always night
        if (this.stall != null) {
            if (this.age % 20 == 0 && this.getCommandTags().contains("dreamrift.fair") && !com.windykindy49.dreamrift.plane.Fair.up()) {
                this.vanish();                                               // the game was closed while the fair stood, and there is none now: his stall is gone
                return;
            }
            if (!this.hasCustomer() && this.age % 40 == 0 && !this.stall.isWithinDistance(this.getPos(), 3.5)) {
                this.getNavigation().startMovingTo(this.stall.getX() + 0.5, this.stall.getY(), this.stall.getZ() + 0.5, 0.6);
            }
            return;
        }
        if (!DreamWorld.isDreamWorld(this.getWorld()) && this.getWorld().isDay() && !this.hasCustomer() && this.age > 100) {
            this.vanish();
        }
    }

    private void vanish() {
        if (this.getWorld() instanceof ServerWorld world) {
            world.spawnParticles(ModParticles.SAND_CLOUD, this.getX(), this.getBodyY(0.5), this.getZ(), 40, 0.4, 0.8, 0.4, 0.03);
            this.playSound(ModSounds.SANDMAN_LEAVE, 1.0F, 1.0F);
        }
        this.discard();
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        boolean hurt = super.damage(source, amount);
        if (hurt && !this.getWorld().isClient() && this.isAlive() && source.getAttacker() instanceof LivingEntity by) {
            // two handfuls: the first makes drowsy, the second lays down. One who is asleep already cannot be laid down again: from them he only goes
            if (this.stall == null) {
                Slumber.sand(by);
                Slumber.sand(by);
            }
            this.vanish();
        }
        return hurt;
    }

    @Override
    public boolean canHaveStatusEffect(net.minecraft.entity.effect.StatusEffectInstance effect) {
        return effect.getEffectType() != ModEffects.SLEEP && effect.getEffectType() != ModEffects.DROWSINESS && super.canHaveStatusEffect(effect);
    }

    @Override
    public PassiveEntity createChild(ServerWorld world, PassiveEntity entity) {
        return null;
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.hasCustomer() ? null : this.tradesLost() ? ModSounds.TRADER_AMBIENT : ModSounds.SANDMAN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.SANDMAN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.SANDMAN_LEAVE;
    }

    @Override
    protected SoundEvent getTradingSound(boolean sold) {
        return this.tradesLost() ? sold ? ModSounds.TRADER_YES : ModSounds.TRADER_NO : sold ? ModSounds.SANDMAN_YES : ModSounds.SANDMAN_NO;
    }

    @Override
    public SoundEvent getYesSound() {
        return this.tradesLost() ? ModSounds.TRADER_YES : ModSounds.SANDMAN_YES;
    }

    @Override
    protected void playStepSound(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        this.playSound(ModSounds.SANDMAN_STEP, 0.2F, 0.95F + this.random.nextFloat() * 0.1F);
    }
}
