package com.windykindy49.dreamrift.bed.entity;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.block.BedThings;
import com.windykindy49.dreamrift.bed.item.BedItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CropBlock;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.block.FluidFillable;
import net.minecraft.block.PlantBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** A dinosaur with three horns, of tin, that goes by clockwork, straight on. Before him the grass gives way, and behind him lies ploughed land three wide; and ripe corn he cuts and sows again. */
public class PloughEntity extends Entity {
    private static final TrackedData<Integer> WOUND = DataTracker.registerData(PloughEntity.class, TrackedDataHandlerRegistry.INTEGER);
    /** How far he goes when he is wound to the end, in ticks; and how fast. */
    public static int WINDS = 420;
    static final double PACE = 0.11;
    public float legs, legsWas, key, keyWas;
    private int steps;
    private double toX, toY, toZ;
    private net.minecraft.util.math.BlockPos last;
    private java.util.UUID by;

    public PloughEntity(EntityType<? extends PloughEntity> type, World world) {
        super(type, world);
        this.setStepHeight(1.05F);
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(WOUND, 0);
    }

    public int wound() {
        return this.dataTracker.get(WOUND);
    }

    @Override
    public boolean canHit() {
        return !this.isRemoved();
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (hand == Hand.OFF_HAND) {
            return ActionResult.PASS;
        }
        if (!this.getWorld().isClient()) {
            if (player.isSneaking()) {
                this.taken(player);
            } else {
                this.by = player.getUuid();
                this.dataTracker.set(WOUND, Math.min(WINDS, this.wound() + WINDS / 3));
                this.setYaw(player.getHorizontalFacing().asRotation());
                this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(), BedSounds.WIND_UP, SoundCategory.PLAYERS, 0.9F, 0.9F + this.wound() / (float)WINDS * 0.3F);
            }
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    private void taken(PlayerEntity player) {
        if (!this.isRemoved()) {
            this.discard();
            BedThings.give(player, new ItemStack(BedItems.PLOUGH));
        }
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (!this.getWorld().isClient() && source.getAttacker() instanceof PlayerEntity player) {
            this.taken(player);
            return true;
        }
        return false;
    }

    @Override
    public void updateTrackedPositionAndAngles(double x, double y, double z, float yaw, float pitch, int steps, boolean interpolate) {
        this.toX = x;
        this.toY = y;
        this.toZ = z;
        this.setYaw(yaw);
        this.steps = 4;
    }

    @Override
    public void tick() {
        super.tick();
        this.legsWas = this.legs;
        this.keyWas = this.key;
        boolean goes = this.wound() > 0;
        if (goes) {
            this.legs += 0.55F;
            this.key -= 14.0F;
        }
        if (this.getWorld().isClient()) {
            if (this.steps > 0) {
                this.setPosition(this.getX() + (this.toX - this.getX()) / this.steps, this.getY() + (this.toY - this.getY()) / this.steps, this.getZ() + (this.toZ - this.getZ()) / this.steps);
                this.steps--;
            }
            return;
        }
        Vec3d ahead = Vec3d.fromPolar(0.0F, this.getYaw());
        this.setVelocity(goes ? ahead.x * PACE : 0.0, this.getVelocity().y - 0.06, goes ? ahead.z * PACE : 0.0);
        this.move(MovementType.SELF, this.getVelocity());
        if (this.isOnGround()) {
            this.setVelocity(this.getVelocity().multiply(1.0, 0.0, 1.0));
        }
        if (!goes) {
            return;
        }
        this.dataTracker.set(WOUND, this.horizontalCollision ? 0 : this.wound() - 1);
        if (this.age % 9 == 0) {
            this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(), BedSounds.PLOUGH, SoundCategory.NEUTRAL, 0.5F, 0.9F + this.random.nextFloat() * 0.1F);
        }
        BlockPos under = BlockPos.ofFloored(this.getX(), this.getY() - 0.2, this.getZ());
        if (!under.equals(this.last)) {
            this.last = under;
            Direction way = Direction.fromRotation(this.getYaw()), side = way.rotateYClockwise();
            for (int k = -1; k <= 1; k++) {
                this.ploughs((ServerWorld)this.getWorld(), under.offset(side, k).offset(way));
            }
        }
        // whoever stands in the way is put aside, and those who mean harm not gently
        for (LivingEntity e : this.getWorld().getEntitiesByClass(LivingEntity.class, this.getBoundingBox().offset(ahead.multiply(0.5)).expand(0.1), e -> e.isAlive() && !(e instanceof PlayerEntity))) {
            Vec3d push = e.getPos().subtract(this.getPos()).multiply(1.0, 0.0, 1.0);
            push = push.lengthSquared() < 0.01 ? ahead : push.normalize();
            if (e instanceof HostileEntity) {
                e.damage(this.getDamageSources().generic(), 5.0F);
            }
            e.addVelocity(push.x * 0.45, 0.25, push.z * 0.45);
            e.velocityModified = true;
        }
    }

    private void ploughs(ServerWorld world, BlockPos at) {
        PlayerEntity who = this.by == null ? null : world.getPlayerByUuid(this.by);
        if (who == null || !world.canPlayerModifyAt(who, at) || !who.canModifyBlocks() || who instanceof net.minecraft.server.network.ServerPlayerEntity sp && com.windykindy49.dreamrift.core.Compat.guarded(world, at, sp)) {
            return;
        }
        BlockPos over = at.up();
        BlockState s = world.getBlockState(over);
        if (s.getBlock() instanceof CropBlock crop) {
            if (crop.isMature(s)) {
                // cut, and sown again out of what has fallen
                Block.dropStacks(s, world, over, null, this, ItemStack.EMPTY);
                world.setBlockState(over, crop.withAge(0));
                world.syncWorldEvent(2001, over, Block.getRawIdFromState(s));
            }
            return;
        }
        if (s.getBlock() instanceof PlantBlock && !(s.getBlock() instanceof FluidFillable) && !s.isIn(BlockTags.SAPLINGS) && !sown(s)) {
            world.breakBlock(over, true, this);
            s = world.getBlockState(over);
        }
        BlockState ground = world.getBlockState(at);
        if (s.isAir() && (ground.isOf(Blocks.GRASS_BLOCK) || ground.isOf(Blocks.DIRT) || ground.isOf(Blocks.DIRT_PATH) || ground.isOf(Blocks.COARSE_DIRT))) {
            world.setBlockState(at, Blocks.FARMLAND.getDefaultState().with(FarmlandBlock.MOISTURE, 0));
            world.playSound(null, at, net.minecraft.sound.SoundEvents.ITEM_HOE_TILL, SoundCategory.BLOCKS, 0.4F, 0.9F + MathHelper.nextFloat(world.random, 0.0F, 0.2F));
        }
    }

    /** Whether somebody has planted it: grass and flowers are in his way, and melons and berries are not. */
    private static boolean sown(BlockState s) {
        return s.isIn(BlockTags.CROPS) || s.isIn(BlockTags.MAINTAINS_FARMLAND) || s.isOf(Blocks.SWEET_BERRY_BUSH) || s.isOf(Blocks.NETHER_WART);
    }

    @Override
    protected void fall(double heightDifference, boolean onGround, BlockState state, BlockPos landedPosition) {
        this.fallDistance = 0.0F;
    }

    @Override
    public ItemStack getPickBlockStack() {
        return new ItemStack(BedItems.PLOUGH);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        this.dataTracker.set(WOUND, nbt.getInt("wound"));
        if (nbt.containsUuid("by")) {
            this.by = nbt.getUuid("by");
        }
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.putInt("wound", this.wound());
        if (this.by != null) {
            nbt.putUuid("by", this.by);
        }
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    /** (He is of tin, and whoever pushes him only pushes.) */
    @Override
    public void pushAwayFrom(Entity entity) {
    }
}
