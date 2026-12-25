package com.windykindy49.dreamrift.bed.entity;

import com.windykindy49.dreamrift.bed.Bed;
import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.night.BedLearn;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.House;
import com.windykindy49.dreamrift.core.DreamerState;
import net.minecraft.block.BlockState;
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
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.village.Merchant;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOfferList;
import net.minecraft.world.World;

/**
 * The same doll with both her eyes. She sits at her machine on the second floor and sews; a toy that has worn thin she makes as good as new, and for
 * buttons she parts with whatever has gathered in her drawers. As long as she is there her lamps burn all night.
 */
public class SeamstressEntity extends PathAwareEntity implements Friendly, Merchant, Speech.Speaks {
    private static final TrackedData<Boolean> SITS = DataTracker.registerData(SeamstressEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<java.util.Optional<Text>> SAYS = DataTracker.registerData(SeamstressEntity.class, TrackedDataHandlerRegistry.OPTIONAL_TEXT_COMPONENT);
    /** How many buttons she takes for making a worn toy as good as new. */
    public static int MENDS = 3;
    private final Speech speech = new Speech(this, SAYS);
    private PlayerEntity customer;
    private TradeOfferList offers;
    private int offered = -1, late;

    public SeamstressEntity(EntityType<? extends SeamstressEntity> type, World world) {
        super(type, world);
        this.setInvulnerable(true);
        this.setStepHeight(1.05F);
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 100.0).add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.24).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 72.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(SITS, false);
        this.dataTracker.startTracking(SAYS, java.util.Optional.empty());
    }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        // (the first of these come before she is quite there)
        if (this.speech != null) {
            this.speech.heard(data);
        }
    }

    @Override
    public Speech speech() {
        return this.speech;
    }

    /** Whether she is at her machine. */
    public boolean sits() {
        return this.dataTracker.get(SITS);
    }

    /** She sits down to her work, as if she had never been anywhere else. */
    public void home(NightRun run) {
        Vec3d at = run.at(House.SEWING[0], House.SEWING[1], House.SEWING[2]);
        this.getNavigation().stop();
        this.refreshPositionAndAngles(at.x, at.y, at.z, 0.0F, 0.0F);
        this.bodyYaw = this.headYaw = 0.0F;
        this.setNoGravity(true);
        this.setVelocity(Vec3d.ZERO);
        this.dataTracker.set(SITS, true);
    }

    @Override
    public boolean friendOf(Entity who) {
        return true;
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        this.speech.tick();
        NightRun run = Rooms.run(this);
        if (run == null) {
            return;
        }
        if (this.sits()) {
            this.setVelocity(Vec3d.ZERO);
            this.setYaw(0.0F);
            this.bodyYaw = 0.0F;
            PlayerEntity near = this.getWorld().getClosestPlayer(this, 7.0);
            float to = near == null ? 0.0F : MathHelper.clamp(MathHelper.wrapDegrees((float)(MathHelper.atan2(near.getZ() - this.getZ(), near.getX() - this.getX()) * 57.2957763671875) - 90.0F), -70.0F, 70.0F);
            this.setHeadYaw(MathHelper.stepUnwrappedAngleTowards(this.headYaw, to, 7.0F));
            if (near == null && this.age % 90 == 0) {
                this.playSound(BedSounds.SEWS, 0.6F, 1.0F);
            }
            return;
        }
        // home, through rooms and over stairs; and when nobody looks she is there already
        Vec3d home = run.at(House.SEWING[0] - 1.0, House.SEWING[1], House.SEWING[2]);
        if (this.squaredDistanceTo(home) < 4.0) {
            this.home(run);
            return;
        }
        if (this.customer == null && this.age % 20 == 0) {
            this.getNavigation().startMovingTo(home.x, home.y, home.z, 1.0);
        }
        if (++this.late > 160 && this.age % 10 == 0) {
            boolean seen = false;
            for (PlayerEntity p : run.players()) {
                seen |= p.squaredDistanceTo(this) < 48.0 * 48.0 && Foe.sees(p, this) && p.canSee(this) || p.squaredDistanceTo(home) < 24.0 * 24.0 && Foe.sees(p, this);
            }
            if (!seen) {
                this.home(run);
            }
        }
    }

    public void say(Text what) {
        this.speech.say(what);
        this.playSound(BedSounds.SEAMSTRESS, 0.8F, 1.0F);
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand == Hand.OFF_HAND) {
            return ActionResult.PASS;
        }
        if (this.getWorld().isClient() || !(player instanceof ServerPlayerEntity sp)) {
            return ActionResult.success(this.getWorld().isClient());
        }
        BedLearn.learn(sp, "bed_seamstress");
        ItemStack held = player.getStackInHand(hand);
        if (held.isDamaged()) {
            this.mends(sp, held);
            return ActionResult.CONSUME;
        }
        if (this.customer == null && !this.getOffers().isEmpty()) {
            this.setCustomer(player);
            this.sendOffers(player, this.getDisplayName(), 1);
        }
        return ActionResult.CONSUME;
    }

    /** What is worn thin she makes whole again, for a few buttons. */
    private void mends(ServerPlayerEntity player, ItemStack worn) {
        int has = player.isCreative() ? MENDS : player.getInventory().count(BedItems.BUTTON);
        if (has < MENDS) {
            player.sendMessage(Text.translatable("message.dreamrift.bed.no_buttons"), true);
            this.playSound(BedSounds.DOLL_NO, 0.6F, 1.25F);
            return;
        }
        if (!player.isCreative()) {
            int left = MENDS;
            for (int i = 0; i < player.getInventory().size() && left > 0; i++) {
                ItemStack s = player.getInventory().getStack(i);
                if (s.isOf(BedItems.BUTTON)) {
                    int n = Math.min(left, s.getCount());
                    s.decrement(n);
                    left -= n;
                }
            }
        }
        worn.setDamage(0);
        this.playSound(BedSounds.MENDED, 0.9F, 1.0F);
        ((ServerWorld)this.getWorld()).spawnParticles(ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getBodyY(0.7), this.getZ(), 6, 0.4, 0.3, 0.4, 0.0);
        BedLearn.grant(player, "seamstress_mended");
    }

    // ------------------------------------------------------------------ what is in her drawers
    private static void sells(TradeOfferList all, int buttons, Item what, int many, int times) {
        all.add(new TradeOffer(new ItemStack(BedItems.BUTTON, buttons), new ItemStack(what, many), times, 0, 0.0F));
    }

    private static void takes(TradeOfferList all, Item what, int many, int buttons, int times) {
        all.add(new TradeOffer(new ItemStack(what, many), new ItemStack(BedItems.BUTTON, buttons), times, 0, 0.0F));
    }

    /** What she sews, of what, and for how many buttons; {@code fur}: of what comes out of the wardrobe. */
    public record Sewn(int buttons, Item of, int many, Item what, boolean fur) {
    }

    public static final java.util.List<Sewn> SEWS = java.util.List.of(new Sewn(6, BedItems.SCRAP, 4, BedItems.BLANKET, false), new Sewn(5, BedItems.FUR, 3, BedItems.SLIPPERS, true), new Sewn(5, BedItems.SILK, 4, BedItems.PARACHUTE, true));

    private static void sews(TradeOfferList all, boolean fur) {
        for (Sewn s : SEWS) {
            if (s.fur == fur) {
                all.add(new TradeOffer(new ItemStack(BedItems.BUTTON, s.buttons), new ItemStack(s.of, s.many), new ItemStack(s.what), 2, 0, 0.0F));
            }
        }
    }

    @Override
    public TradeOfferList getOffers() {
        NightRun run = Rooms.run(this);
        int night = run == null ? 0 : run.count();
        if (this.offers == null || this.offered != night) {
            this.offered = night;
            TradeOfferList o = new TradeOfferList();
            sells(o, 2, BedItems.THREAD, 3, 8);
            sells(o, 3, BedItems.COTTON, 3, 6);
            sells(o, 4, BedItems.SCRAP, 2, 6);
            sells(o, 5, BedItems.NEEDLE, 1, 3);
            sells(o, 6, BedItems.PEG, 4, 3);
            sews(o, false);
            if (run != null && run.closet.open()) {
                sews(o, true);
                sells(o, 4, BedItems.LAVENDER, 1, 3);
                sells(o, 3, BedItems.CANDLE, 1, 4);
            }
            takes(o, BedItems.CUP, 2, 3, 4);
            takes(o, BedItems.SPOOL, 2, 3, 4);
            this.offers = o;
        }
        return this.offers;
    }

    @Override
    public void setOffersFromServer(TradeOfferList offers) {
        this.offers = offers;
    }

    @Override
    public void setCustomer(PlayerEntity customer) {
        this.customer = customer;
    }

    @Override
    public PlayerEntity getCustomer() {
        return this.customer;
    }

    @Override
    public void trade(TradeOffer offer) {
        offer.use();
        this.playSound(BedSounds.SEAMSTRESS, 0.7F, 1.1F);
        if (this.customer instanceof ServerPlayerEntity sp) {
            BedLearn.grant(sp, "seamstress_trade");
        }
    }

    @Override
    public void onSellingItem(ItemStack stack) {
    }

    @Override
    public int getExperience() {
        return 0;
    }

    @Override
    public void setExperienceFromServer(int experience) {
    }

    @Override
    public boolean isLeveledMerchant() {
        return false;
    }

    @Override
    public SoundEvent getYesSound() {
        return BedSounds.SEAMSTRESS;
    }

    @Override
    public boolean isClient() {
        return this.getWorld().isClient();
    }

    // ------------------------------------------------------------------ she is not to be harmed, and does not go away
    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(BedSounds.DOLL_STEP, 0.45F, 1.05F);
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        return source.isOf(net.minecraft.entity.damage.DamageTypes.GENERIC_KILL) && super.damage(source, amount);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }

    @Override
    public boolean shouldSave() {
        return false;
    }

    @Override
    public boolean canBeLeashedBy(PlayerEntity player) {
        return false;
    }
}
