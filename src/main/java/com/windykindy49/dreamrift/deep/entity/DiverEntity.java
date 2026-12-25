package com.windykindy49.dreamrift.deep.entity;

import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepDeeds;
import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.Diver;
import com.windykindy49.dreamrift.deep.Ocean;
import com.windykindy49.dreamrift.deep.block.DeepBlocks;
import com.windykindy49.dreamrift.deep.item.DeepItems;
import com.windykindy49.dreamrift.deep.wakeful.Wake;
import java.util.List;
import java.util.UUID;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * A diver without a name: an empty copper suit with water in it and a small flame behind the glass. It roams the Street and does whatever it sees somebody do,
 * as a mirror would. Given a tag with a name on it, it remembers itself, gives a piece of its suit away and stays by whoever named it: it carries a light,
 * brings what lies about, opens clams and keeps the scissor-fish off.
 */
public class DiverEntity extends Drifter {
    private static final TrackedData<Integer> WHICH = DataTracker.registerData(DiverEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Boolean> NAMED = DataTracker.registerData(DiverEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    /** Told to those who look on: it is showing its tag. */
    private static final byte SHOWS = 90;
    /** How far it has its tag held out, for those who draw it. */
    public float shown, prevShown;
    private int shows;
    private BlockPos home;
    private UUID whose;
    private Vec3d seen, to;
    private UUID seenWhom;
    private int step, busy;

    public DiverEntity(EntityType<? extends DiverEntity> type, World world) {
        super(type, world);
        this.setPersistent();
        this.setStepHeight(1.1F);
        this.glides = 0.82;
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 40.0).add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.8);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(WHICH, 0);
        this.dataTracker.startTracking(NAMED, false);
    }

    /** Which of the four of an ocean it is; so too what piece of the suit it has to give. */
    public int which() {
        return this.dataTracker.get(WHICH);
    }

    public boolean named() {
        return this.dataTracker.get(NAMED);
    }

    public UUID whose() {
        return this.whose;
    }

    public void stand(int which, BlockPos home) {
        this.dataTracker.set(WHICH, which);
        this.home = home;
    }

    /** One that has been named already, come again. */
    public void remember(int which, NbtCompound named) {
        this.dataTracker.set(WHICH, which);
        this.dataTracker.set(NAMED, true);
        this.whose = named.getUuid("owner");
        this.setCustomName(Text.literal(named.getString("name")));
    }

    public static Item piece(int which) {
        return switch (which) {
            case 0 -> DeepThings.SUIT_BOOTS;
            case 1 -> DeepThings.SUIT_TROUSERS;
            case 2 -> DeepThings.SUIT_JACKET;
            default -> DeepThings.SUIT_HELMET;
        };
    }

    // ---- a name
    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            this.prevShown = this.shown;
            this.shown += ((this.shows > 0 ? 1.0F : 0.0F) - this.shown) * 0.18F;
            this.shows = Math.max(0, this.shows - 1);
        }
    }

    @Override
    public void handleStatus(byte status) {
        if (status == SHOWS) {
            this.shows = 60;
        } else {
            super.handleStatus(status);
        }
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        String name = stack.isOf(DeepThings.TAG) ? DeepItems.Tag.name(stack) : stack.isOf(Items.NAME_TAG) && stack.hasCustomName() ? stack.getName().getString() : "";
        if (this.named() || hand != Hand.MAIN_HAND) {
            return ActionResult.PASS;
        }
        if (name.isEmpty()) {
            if (!this.getWorld().isClient()) {
                if (stack.isOf(DeepThings.TAG)) {
                    player.sendMessage(Text.translatable("message.dreamrift.deep.diver.blank"), true);
                }
                this.getWorld().sendEntityStatus(this, SHOWS);
                this.playSound(DeepSounds.DIVER_BREATH, 1.0F, 0.9F);
            }
            return ActionResult.success(this.getWorld().isClient());
        }
        if (player instanceof ServerPlayerEntity sp) {
            this.name(sp, name);
            if (!player.isCreative()) {
                stack.decrement(1);
            }
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    public void name(ServerPlayerEntity player, String name) {
        Ocean ocean = Ocean.at(this.getX());
        NbtCompound n = new NbtCompound();
        n.putUuid("owner", player.getUuid());
        n.putString("name", name);
        if (Deep.is(this.getWorld()) && ocean != null) {
            ocean.named[this.which()] = n;
            Ocean.dirty();
        }
        this.remember(this.which(), n);
        this.getWorld().playSound(null, this.getBlockPos(), DeepSounds.DIVER_NAMED, SoundCategory.NEUTRAL, 1.2F, 1.0F);
        ((ServerWorld)this.getWorld()).spawnParticles(DeepThings.MOTE, this.getX(), this.getY() + 1.6, this.getZ(), 30, 0.5, 0.6, 0.5, 0.02);
        player.getInventory().offerOrDrop(new ItemStack(piece(this.which())));
        Diver.log(player, "deep_street");
        if (ocean != null && java.util.Arrays.stream(ocean.named).allMatch(java.util.Objects::nonNull)) {
            DeepDeeds.give(player, "named");
        }
        Diver.of(player).done(player, 1);
    }

    // ---- what it does
    @Override
    protected void mobTick() {
        ServerWorld world = (ServerWorld)this.getWorld();
        boolean floats = this.named() && this.follow(world);
        if (!this.named()) {
            this.mirror(world);
        }
        if (!floats && !this.isOnGround()) {
            this.addVelocity(0.0, -0.022, 0.0);
        }
        double vx = this.getVelocity().x, vz = this.getVelocity().z;
        if (this.isOnGround() && vx * vx + vz * vz > 0.0012 && ++this.step % 14 == 0) {
            this.playSound(DeepSounds.DIVER_STEP, 0.6F, 0.85F + this.random.nextFloat() * 0.2F);
        }
        if (this.age % 110 == this.getId() % 110) {
            this.playSound(DeepSounds.DIVER_BREATH, 0.5F, 0.95F + this.random.nextFloat() * 0.1F);
            world.spawnParticles(ParticleTypes.BUBBLE, this.getX(), this.getEyeY() + 0.4, this.getZ(), 6, 0.15, 0.1, 0.15, 0.04);
        }
        if (this.named() && this.age % 10 == 0 && Deep.is(world)) {
            DeepBlocks.Glow.light(world, BlockPos.ofFloored(this.getX(), this.getY() + 1.7, this.getZ()), 12, 14);
        }
    }

    /** Whatever somebody before it does, it does the other way about: it steps as they step, looks as they look, lifts a hand as they lift theirs. */
    private void mirror(ServerWorld world) {
        PlayerEntity p = world.getClosestPlayer(this.getX(), this.getY(), this.getZ(), 11.0, e -> !e.isSpectator() && !e.hasVehicle());
        if (p == null || !this.canSee(p)) {
            this.seenWhom = null;
            this.setSneaking(false);
            this.setPose(EntityPose.STANDING);
            this.roam();
            return;
        }
        Vec3d n = new Vec3d(p.getX() - this.getX(), 0.0, p.getZ() - this.getZ());
        n = n.lengthSquared() < 1.0E-4 ? new Vec3d(0.0, 0.0, 1.0) : n.normalize();
        Vec3d moved = p.getUuid().equals(this.seenWhom) && this.seen != null ? p.getPos().subtract(this.seen) : Vec3d.ZERO;
        this.seen = p.getPos();
        this.seenWhom = p.getUuid();
        double in = moved.x * n.x + moved.z * n.z;
        Vec3d back = new Vec3d(moved.x - 2.0 * in * n.x, 0.0, moved.z - 2.0 * in * n.z);
        double l = back.length();
        if (l > 0.02 && l < 2.0) {
            back = back.multiply(Math.min(0.16, l) / l);
            this.setVelocity(MathHelper.lerp(0.35, this.getVelocity().x, back.x), this.getVelocity().y, MathHelper.lerp(0.35, this.getVelocity().z, back.z));
            if (this.horizontalCollision && this.isOnGround()) {
                this.addVelocity(0.0, 0.16, 0.0);
            }
        }
        Vec3d look = p.getRotationVec(1.0F);
        double lin = look.x * n.x + look.z * n.z;
        double lx = look.x - 2.0 * lin * n.x, lz = look.z - 2.0 * lin * n.z;
        float yaw = (float)(MathHelper.atan2(lz, lx) * 180.0 / Math.PI) - 90.0F;
        this.headYaw += MathHelper.wrapDegrees(yaw - this.headYaw) * 0.4F;
        this.bodyYaw += MathHelper.wrapDegrees(this.headYaw - this.bodyYaw) * 0.12F;
        this.setYaw(this.bodyYaw);
        this.setPitch(this.getPitch() + (p.getPitch() - this.getPitch()) * 0.4F);
        this.setSneaking(p.isSneaking());
        this.setPose(p.isSneaking() ? EntityPose.CROUCHING : EntityPose.STANDING);
        if (p.handSwinging && !this.handSwinging) {
            this.swingHand(p.preferredHand == Hand.MAIN_HAND ? Hand.OFF_HAND : Hand.MAIN_HAND, true);
        }
        if (p instanceof ServerPlayerEntity sp && this.age % 40 == 0) {
            Diver.log(sp, "deep_street");
        }
    }

    private void roam() {
        if (this.home == null) {
            this.home = this.getBlockPos();
        }
        if (this.to != null && this.busy-- > 0 && this.squaredDistanceTo(this.to.x, this.getY(), this.to.z) > 1.0) {
            Vec3d v = new Vec3d(this.to.x - this.getX(), 0.0, this.to.z - this.getZ()).normalize().multiply(0.012);
            this.addVelocity(v.x, 0.0, v.z);
            this.heed(new Vec3d(this.getVelocity().x, 0.0, this.getVelocity().z), 5.0F);
            if (this.horizontalCollision && this.isOnGround()) {
                this.addVelocity(0.0, 0.16, 0.0);
            }
        } else if (this.random.nextInt(120) == 0) {
            this.to = new Vec3d(this.home.getX() + this.random.nextInt(15) - 7, this.home.getY(), this.home.getZ() + this.random.nextInt(9) - 4);
            this.busy = 220;
        }
    }

    /** Named, it goes where its friend goes. True while it swims. */
    private boolean follow(ServerWorld world) {
        ServerPlayerEntity p = this.whose == null ? null : world.getServer().getPlayerManager().getPlayer(this.whose);
        if (p == null || p.getWorld() != world || p.isSpectator() || Ocean.at(p.getX()) != Ocean.at(this.getX())) {
            this.roam();
            return false;
        }
        boolean out = !p.hasVehicle() && p.getY() < Deep.SURFACE - 3 || !Deep.is(world);
        double far = this.squaredDistanceTo(p);
        if (out && far > 40 * 40) {
            Vec3d at = p.getPos().subtract(p.getRotationVec(1.0F).multiply(5.0));
            if (this.water(at)) {
                this.refreshPositionAfterTeleport(at);
                world.spawnParticles(ParticleTypes.BUBBLE, at.x, at.y + 1.0, at.z, 20, 0.4, 0.8, 0.4, 0.05);
            }
            return true;
        }
        if (!out) {
            this.heed(p.getPos().subtract(this.getPos()), 6.0F);
            return false;
        }
        // something lying about, a clam that stands open, a fish with scissors: it sees to that first
        if (this.age % 10 == 0) {
            this.to = null;
            List<TailorFishEntity> cut = world.getEntitiesByClass(TailorFishEntity.class, p.getBoundingBox().expand(8.0), e -> e.isAlive());
            // (what one has put down oneself is meant to lie there, and a thing that is awake is waiting for its owner)
            List<ItemEntity> lie = world.getEntitiesByClass(ItemEntity.class, p.getBoundingBox().expand(9.0), e -> e.isAlive() && !e.cannotPickup() && !(e.getOwner() instanceof PlayerEntity) && !Wake.awake(e.getStack()));
            if (!cut.isEmpty()) {
                TailorFishEntity f = cut.get(0);
                this.to = f.getPos();
                if (this.squaredDistanceTo(f) < 6.0) {
                    this.swingHand(Hand.MAIN_HAND, true);
                    f.damage(this.getDamageSources().mobAttack(this), 4.0F);
                }
            } else if (!lie.isEmpty()) {
                ItemEntity item = lie.get(0);
                this.to = item.getPos();
                if (this.squaredDistanceTo(item) < 5.0 && p.getInventory().insertStack(item.getStack())) {
                    this.swingHand(Hand.MAIN_HAND, true);
                    this.playSound(DeepSounds.PICK, 0.7F, 1.0F);
                    if (item.getStack().isEmpty()) {
                        item.discard();
                    }
                }
            } else {
                this.clams(world, p);
            }
        }
        Vec3d goal = this.to != null ? this.to : p.getPos().add(-Math.sin(Math.toRadians(p.bodyYaw + 130.0)) * 2.6, 0.2, Math.cos(Math.toRadians(p.bodyYaw + 130.0)) * 2.6);
        double left = Math.sqrt(this.squaredDistanceTo(goal));
        if (left > (this.to != null ? 1.2 : 1.8)) {
            this.push(goal, Math.min(0.06, 0.012 + left * 0.006));
            this.heed(this.getVelocity(), 9.0F);
        } else {
            this.heed(p.getEyePos().subtract(this.getEyePos()), 5.0F);
        }
        return !p.isOnGround() || left > 5.0 || Math.abs(goal.y - this.getY()) > 1.2;
    }

    private void clams(ServerWorld world, ServerPlayerEntity p) {
        if (this.age % 40 != 0) {
            return;
        }
        for (BlockPos at : BlockPos.iterateOutwards(p.getBlockPos(), 7, 3, 7)) {
            BlockState s = world.getBlockState(at);
            if (s.isOf(DeepThings.CLAM) && s.get(DeepBlocks.Clam.PEARL) && s.get(DeepBlocks.Clam.OPEN)) {
                this.to = Vec3d.ofCenter(at);
                if (this.squaredDistanceTo(this.to) < 8.0) {
                    world.setBlockState(at, s.with(DeepBlocks.Clam.PEARL, false));
                    p.getInventory().offerOrDrop(new ItemStack(DeepThings.PEARL));
                    this.playSound(DeepSounds.PEARL, 0.9F, 1.0F);
                }
                return;
            }
        }
    }

    // ---- the rest
    @Override
    public boolean damage(DamageSource source, float amount) {
        if (ends(source)) {
            return super.damage(source, amount);
        }
        if (!this.getWorld().isClient() && source.getAttacker() != null) {
            this.playSound(DeepSounds.DIVER_HURT, 0.8F, 0.9F + this.random.nextFloat() * 0.2F);
        }
        return false;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return DeepSounds.DIVER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return DeepSounds.DIVER_DEATH;
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("Which", this.which());
        nbt.putBoolean("Named", this.named());
        if (this.home != null) {
            nbt.put("Home", NbtHelper.fromBlockPos(this.home));
        }
        if (this.whose != null) {
            nbt.putUuid("Whose", this.whose);
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.dataTracker.set(WHICH, nbt.getInt("Which"));
        this.dataTracker.set(NAMED, nbt.getBoolean("Named"));
        this.home = nbt.contains("Home") ? NbtHelper.toBlockPos(nbt.getCompound("Home")) : null;
        this.whose = nbt.containsUuid("Whose") ? nbt.getUuid("Whose") : null;
    }
}
