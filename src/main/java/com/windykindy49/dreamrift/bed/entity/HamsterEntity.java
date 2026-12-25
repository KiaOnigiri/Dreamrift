package com.windykindy49.dreamrift.bed.entity;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.block.Mats;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.night.BedLearn;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Wardrobe;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.JumpingMount;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.pathing.PathNodeType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ItemStackParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Whoever scratches in the wardrobe. It is a hamster, by light and in the dark alike, as large as a bear to one the size of a thumb, and a great deal more
 * afraid than anybody else here. It runs from whoever comes striding, or with a torch; it stays for one who creeps up with a seed in the hand. After three
 * seeds it lets itself be ridden, and carries things in its cheeks.
 */
public class HamsterEntity extends PathAwareEntity implements Mats.Small, JumpingMount, Friendly, Shone {
    private static final TrackedData<Integer> TRUST = DataTracker.registerData(HamsterEntity.class, TrackedDataHandlerRegistry.INTEGER), FULL = DataTracker.registerData(HamsterEntity.class, TrackedDataHandlerRegistry.INTEGER);
    /** After how many seeds it is one's own; how many things go into its cheeks. */
    public static int SEEDS = 3;
    public static final int CHEEKS = 18;
    /** How much more afraid the child is each time it hears the scratching in the dark and does not know what it is. */
    public static float SCRATCHES = 1.6F;
    /** From how near it runs from one who does not creep, in blocks. */
    public static double SHY = 6.0;
    private static final byte SCRATCH = 90, EAT = 91, WASH = 92;
    private final SimpleInventory cheeks = new SimpleInventory(CHEEKS);
    private int hide, runs, scratch = 60, eats;
    private float jump;
    private boolean jumping;
    /** For the client: how long it scratches yet, eats yet, washes its face yet. */
    public int scratching, eating, washing;
    /** For the client: how full its cheeks look. */
    public float cheek, cheekWas;

    public HamsterEntity(EntityType<? extends HamsterEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 0;
        this.setStepHeight(1.6F);
        this.setPathfindingPenalty(PathNodeType.WATER, 8.0F);
        this.cheeks.addListener(inv -> {
            if (!this.getWorld().isClient()) {
                int n = 0;
                for (int i = 0; i < CHEEKS; i++) {
                    n += this.cheeks.getStack(i).isEmpty() ? 0 : 1;
                }
                this.dataTracker.set(FULL, n);
            }
        });
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 30.0).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.3).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48.0).add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.8);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(TRUST, 0);
        this.dataTracker.startTracking(FULL, 0);
    }

    /** Whether it lets itself be ridden. */
    public boolean tame() {
        return this.dataTracker.get(TRUST) >= SEEDS;
    }

    public int trust() {
        return this.dataTracker.get(TRUST);
    }

    public void trust(int seeds) {
        this.dataTracker.set(TRUST, seeds);
    }

    /** How many different things it has in its cheeks. */
    public int full() {
        return this.dataTracker.get(FULL);
    }

    public SimpleInventory cheeks() {
        return this.cheeks;
    }

    @Override
    public boolean friendOf(Entity who) {
        return true;
    }

    /** Where it sits when a night begins: in one of its holes. */
    public void hides(int which) {
        this.hide = Math.floorMod(which, Wardrobe.HIDES.length);
    }

    // ------------------------------------------------------------------ what it does by itself
    private Vec3d hole(NightRun run) {
        int[] at = Wardrobe.HIDES[this.hide];
        return run.at(at[0] + 0.5, at[1], at[2] + 0.5);
    }

    private PlayerEntity near() {
        return this.getWorld().getClosestPlayer(this.getX(), this.getY(), this.getZ(), 14.0, p -> !p.isSpectator() && p.isAlive());
    }

    private static boolean offers(PlayerEntity p) {
        return p.getMainHandStack().isOf(BedItems.SEED) || p.getOffHandStack().isOf(BedItems.SEED);
    }

    /** The beam of a torch is on it: that is too much. */
    @Override
    public void shoneOn(LivingEntity by) {
        if (!this.tame() && this.runs <= 0) {
            this.flees();
        }
    }

    private void flees() {
        this.runs = 120;
        this.hide = (this.hide + 1 + this.random.nextInt(Wardrobe.HIDES.length - 1)) % Wardrobe.HIDES.length;
        this.playSound(BedSounds.HAMSTER_SQUEAKS, 1.0F, 1.15F + this.random.nextFloat() * 0.1F);
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        if (this.getControllingPassenger() != null) {
            this.getNavigation().stop();
            return;
        }
        if (this.eats > 0) {
            this.eats--;
            this.getNavigation().stop();
            return;
        }
        PlayerEntity p = this.near();
        if (this.tame()) {
            if (p != null && offers(p) && p.squaredDistanceTo(this) > 7.0) {
                this.getLookControl().lookAt(p, 20.0F, 20.0F);
                if (this.age % 10 == 0) {
                    this.getNavigation().startMovingTo(p, 0.9);
                }
                return;
            }
            if (p != null && p.squaredDistanceTo(this) < 49.0) {
                this.getLookControl().lookAt(p, 12.0F, 20.0F);
            }
            if (this.random.nextInt(260) == 0) {
                this.getWorld().sendEntityStatus(this, WASH);
            } else if (this.random.nextInt(240) == 0) {
                // it goes a few steps, and sniffs at whatever is there
                double a = this.random.nextDouble() * Math.PI * 2.0;
                this.getNavigation().startMovingTo(this.getX() + Math.cos(a) * 3.0, this.getY(), this.getZ() + Math.sin(a) * 3.0, 0.6);
            }
            return;
        }
        NightRun run = Rooms.run(this);
        if (run == null) {
            return;
        }
        Vec3d hole = this.hole(run);
        if (this.runs > 0) {
            this.runs--;
            if (hole.squaredDistanceTo(this.getPos()) < 6.0) {
                this.runs = 0;
            } else if (this.age % 10 == 0 || this.getNavigation().isIdle()) {
                this.getNavigation().startMovingTo(hole.x, hole.y, hole.z, 1.55);
            }
            return;
        }
        if (p != null) {
            double far = Math.sqrt(p.squaredDistanceTo(this));
            boolean creeps = p.isSneaking() || p.getVelocity().horizontalLengthSquared() < 1.0E-3 && offers(p);
            if (far < SHY && !creeps || p.isSprinting() && far < SHY * 1.8) {
                this.flees();
                return;
            }
            this.getLookControl().lookAt(p, 20.0F, 20.0F);
            if (offers(p) && far < 9.0) {
                // it comes, a little way at a time, and stops
                if (far > 2.6 && this.age % 30 < 14) {
                    this.getNavigation().startMovingTo(p, 0.42);
                } else {
                    this.getNavigation().stop();
                }
                return;
            }
        } else if (hole.squaredDistanceTo(this.getPos()) > 9.0 && this.age % 40 == 0) {
            this.getNavigation().startMovingTo(hole.x, hole.y, hole.z, 0.8);
        }
        if (--this.scratch <= 0) {
            this.scratch = 130 + this.random.nextInt(120);
            this.getWorld().sendEntityStatus(this, SCRATCH);
            this.playSound(BedSounds.SCRATCHES, 2.4F, 0.95F + this.random.nextFloat() * 0.1F);
            // nobody in the room knows what that is
            run.frighten(run.dark() ? SCRATCHES : 0.0F);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            this.scratching = Math.max(0, this.scratching - 1);
            this.eating = Math.max(0, this.eating - 1);
            this.washing = Math.max(0, this.washing - 1);
            this.cheekWas = this.cheek;
            this.cheek += (this.full() / (float)CHEEKS - this.cheek) * 0.12F;
        }
    }

    @Override
    public void handleStatus(byte status) {
        switch (status) {
            case SCRATCH -> this.scratching = 34;
            case EAT -> this.eating = 40;
            case WASH -> this.washing = 50;
            default -> super.handleStatus(status);
        }
    }

    // ------------------------------------------------------------------ what one does with it
    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        boolean client = this.getWorld().isClient();
        if (stack.isOf(BedItems.SEED)) {
            if (client) {
                return ActionResult.CONSUME;
            }
            if (this.eats <= 0) {
                this.fed((ServerPlayerEntity)player, stack);
            }
            return ActionResult.SUCCESS;
        }
        if (!this.tame() || hand == Hand.OFF_HAND) {
            return super.interactMob(player, hand);
        }
        if (!client) {
            if (player.isSneaking()) {
                player.openHandledScreen(new SimpleNamedScreenHandlerFactory((id, inv, p) -> new GenericContainerScreenHandler(net.minecraft.screen.ScreenHandlerType.GENERIC_9X2, id, inv, this.cheeks, 2) {
                    @Override
                    public boolean canUse(PlayerEntity who) {
                        return HamsterEntity.this.isAlive() && who.squaredDistanceTo(HamsterEntity.this) < 64.0;
                    }
                }, Text.translatable("container.dreamrift.bed.cheeks")));
                this.playSound(BedSounds.HAMSTER_CHEEKS, 0.7F, 1.0F);
            } else if (!this.hasPassengers()) {
                player.setYaw(this.getYaw());
                player.startRiding(this);
            }
        }
        return ActionResult.success(client);
    }

    private void fed(ServerPlayerEntity player, ItemStack seed) {
        if (!player.isCreative()) {
            seed.decrement(1);
        }
        this.eats = 40;
        this.runs = 0;
        this.getNavigation().stop();
        this.getWorld().sendEntityStatus(this, EAT);
        this.playSound(BedSounds.HAMSTER_EATS, 1.0F, 1.0F);
        ServerWorld world = (ServerWorld)this.getWorld();
        Vec3d mouth = this.getPos().add(Vec3d.fromPolar(0.0F, this.bodyYaw).multiply(1.35)).add(0.0, 0.75, 0.0);
        world.spawnParticles(new ItemStackParticleEffect(ParticleTypes.ITEM, new ItemStack(BedItems.SEED)), mouth.x, mouth.y, mouth.z, 6, 0.12, 0.08, 0.12, 0.03);
        this.heal(6.0F);
        BedLearn.learn(player, "bed_hamster");
        if (this.tame()) {
            return;
        }
        this.trust(this.trust() + 1);
        world.spawnParticles(ParticleTypes.HEART, this.getX(), this.getY() + this.getHeight() + 0.3, this.getZ(), 1 + this.trust(), 0.4, 0.2, 0.4, 0.0);
        if (this.tame()) {
            this.playSound(BedSounds.HAMSTER_SQUEAKS, 1.0F, 0.95F);
            BedLearn.grant(player, "hamster");
            NightRun run = Rooms.run(this);
            if (run != null) {
                // now everybody knows who it was
                run.frighten(-15.0F);
                run.closet.keeps(this);
            }
        }
    }

    // ------------------------------------------------------------------ on its back
    @Override
    public LivingEntity getControllingPassenger() {
        return this.tame() && this.getFirstPassenger() instanceof PlayerEntity p ? p : null;
    }

    @Override
    public double getMountedHeightOffset() {
        return this.getHeight() * 0.80 + 0.05 * MathHelper.cos(this.limbAnimator.getPos() * 0.9F) * Math.min(1.0F, this.limbAnimator.getSpeed());
    }

    @Override
    protected void tickControlled(PlayerEntity rider, Vec3d input) {
        super.tickControlled(rider, input);
        Vec2f turn = new Vec2f(rider.getPitch() * 0.5F, rider.getYaw());
        this.setRotation(turn.y, turn.x);
        this.prevYaw = this.bodyYaw = this.headYaw = this.getYaw();
        if (this.isLogicalSideForUpdatingMovement() && this.isOnGround()) {
            this.jumping = false;
            if (this.jump > 0.0F) {
                Vec3d v = this.getVelocity();
                this.setVelocity(v.x, 0.42 + 0.44 * this.jump, v.z);
                this.jumping = true;
                this.velocityDirty = true;
                if (input.z > 0.0) {
                    float a = this.getYaw() * 0.017453292F;
                    this.addVelocity(-0.4 * MathHelper.sin(a) * this.jump, 0.0, 0.4 * MathHelper.cos(a) * this.jump);
                }
                this.jump = 0.0F;
            }
        }
    }

    @Override
    protected Vec3d getControlledMovementInput(PlayerEntity rider, Vec3d input) {
        float side = rider.sidewaysSpeed * 0.5F, on = rider.forwardSpeed;
        return new Vec3d(side, 0.0, on <= 0.0F ? on * 0.4F : on);
    }

    @Override
    protected float getSaddledSpeed(PlayerEntity rider) {
        return (float)this.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED) * (rider.isSprinting() ? 1.25F : 1.0F);
    }

    @Override
    public void setJumpStrength(int strength) {
        this.jump = strength < 0 ? 0.0F : strength >= 90 ? 1.0F : 0.4F + 0.4F * strength / 90.0F;
    }

    @Override
    public boolean canJump() {
        return this.tame();
    }

    @Override
    public void startJumping(int height) {
        this.playSound(BedSounds.HAMSTER_SQUEAKS, 0.4F, 1.3F);
    }

    @Override
    public void stopJumping() {
    }

    /** Its cheeks are soft, and so is where it lands. */
    @Override
    public boolean handleFallDamage(float fallDistance, float damageMultiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        this.jump = 0.0F;
    }

    // ------------------------------------------------------------------ nobody harms it
    @Override
    public boolean damage(DamageSource source, float amount) {
        if (source.isOf(net.minecraft.entity.damage.DamageTypes.GENERIC_KILL) || source.isOf(net.minecraft.entity.damage.DamageTypes.OUT_OF_WORLD)) {
            return super.damage(source, amount);
        }
        if (!this.getWorld().isClient() && source.getAttacker() instanceof PlayerEntity && this.runs <= 0) {
            this.flees();
        }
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
        return this.tame();
    }

    @Override
    protected void playStepSound(BlockPos pos, net.minecraft.block.BlockState state) {
        this.playSound(BedSounds.HAMSTER_STEP, 0.4F, 0.95F + this.random.nextFloat() * 0.1F);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return BedSounds.HAMSTER_SNIFFS;
    }

    @Override
    public int getMinAmbientSoundDelay() {
        return 140;
    }

    // ------------------------------------------------------------------ from one night to the next
    /** What is known of it when nobody is here. */
    public NbtCompound told() {
        NbtCompound n = new NbtCompound();
        n.putInt("trust", this.trust());
        Vec3d at = Rooms.local(this.getPos());
        n.putDouble("x", at.x);
        n.putDouble("y", at.y);
        n.putDouble("z", at.z);
        n.putFloat("yaw", this.getYaw());
        DefaultedList<ItemStack> all = DefaultedList.ofSize(CHEEKS, ItemStack.EMPTY);
        for (int i = 0; i < CHEEKS; i++) {
            all.set(i, this.cheeks.getStack(i));
        }
        Inventories.writeNbt(n, all);
        return n;
    }

    public void from(NbtCompound n) {
        this.trust(n.getInt("trust"));
        DefaultedList<ItemStack> all = DefaultedList.ofSize(CHEEKS, ItemStack.EMPTY);
        Inventories.readNbt(n, all);
        for (int i = 0; i < CHEEKS; i++) {
            this.cheeks.setStack(i, all.get(i));
        }
    }
}
