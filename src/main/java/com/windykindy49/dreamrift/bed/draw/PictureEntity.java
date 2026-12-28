package com.windykindy49.dreamrift.bed.draw;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.entity.BedEntities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** A drawing that hangs on a wall, two blocks by two, held at its corners with strips of tape. */
public class PictureEntity extends Entity {
    private static final TrackedData<ItemStack> LEAF = DataTracker.registerData(PictureEntity.class, TrackedDataHandlerRegistry.ITEM_STACK);
    private static final TrackedData<Byte> SIDE = DataTracker.registerData(PictureEntity.class, TrackedDataHandlerRegistry.BYTE);

    public PictureEntity(EntityType<? extends PictureEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
    }

    /**
     * What the child drew before it fell asleep hangs by the crack where one comes in: what this night is afraid of. Yesterday's is not there any more. Says whether it hangs: as long as that wall is
     * not there yet nothing can, and nobody waits for it.
     */
    public static boolean tells(com.windykindy49.dreamrift.bed.night.NightRun run, String by) {
        BlockPos at = run.pos(com.windykindy49.dreamrift.bed.room.Room.HINT[0], com.windykindy49.dreamrift.bed.room.Room.HINT[1], com.windykindy49.dreamrift.bed.room.Room.HINT[2]);
        for (BlockPos q : BlockPos.iterate(at.add(-2, 0, -2), at.add(2, 0, 2))) {
            if (!com.windykindy49.dreamrift.core.Ground.lies(run.world(), q) || !run.world().shouldTickEntity(q)) {
                return false;
            }
        }
        for (PictureEntity p : run.world().getEntitiesByClass(PictureEntity.class, new Box(at).expand(3.0), p -> p.tells)) {
            p.discard();
        }
        // (after the seventh night it is afraid of one of them all, but no more of the last)
        int night = run.night(), of = night <= Fears.count() ? night - 1 : new java.util.Random(run.count() * 31L + run.plot).nextInt(Fears.count() - 1);
        PictureEntity p = hang(run.world(), at, Direction.EAST, DrawingItem.of(Fears.leaf(of), by));
        if (p != null) {
            p.tells = true;
        }
        return true;
    }

    /** It is the one of this evening, and will not be there in the next. */
    public boolean tells;

    static PictureEntity hang(ServerWorld world, BlockPos at, Direction side, ItemStack leaf) {
        // it wants two blocks by two of bare wall: from the block that was looked at to one side or the other, up or down
        Direction right = side.rotateYCounterclockwise();
        for (int up = 0; up >= -1; up--) {
            for (int over = 0; over >= -1; over--) {
                PictureEntity p = new PictureEntity(BedEntities.PICTURE, world);
                BlockPos corner = at.offset(right, over).up(up);
                p.dataTracker.set(SIDE, (byte)side.getId());
                p.dataTracker.set(LEAF, leaf.copyWithCount(1));
                p.setYaw(side.asRotation());
                double mx = corner.getX() + 0.5 + right.getOffsetX() * 0.5, mz = corner.getZ() + 0.5 + right.getOffsetZ() * 0.5;
                p.setPosition(mx - side.getOffsetX() * 0.47, corner.getY() + 1.0, mz - side.getOffsetZ() * 0.47);
                if (p.holds() && world.getOtherEntities(p, p.getBoundingBox().contract(0.02), e -> e instanceof PictureEntity || e instanceof net.minecraft.entity.decoration.AbstractDecorationEntity).isEmpty()) {
                    world.spawnEntity(p);
                    return p;
                }
            }
        }
        return null;
    }

    public ItemStack stack() {
        return this.dataTracker.get(LEAF);
    }

    public Direction side() {
        Direction s = Direction.byId(this.dataTracker.get(SIDE));
        // (called up by a command it is told no side, and that reads as the floor: a picture hangs on a wall)
        return s.getAxis().isHorizontal() ? s : Direction.NORTH;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(LEAF, ItemStack.EMPTY);
        this.dataTracker.startTracking(SIDE, (byte)Direction.NORTH.getId());
    }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (SIDE.equals(data)) {
            this.setBoundingBox(this.calculateBoundingBox());
        }
    }

    @Override
    protected Box calculateBoundingBox() {
        Direction s = this.dataTracker == null ? Direction.NORTH : this.side();
        double x = s.getAxis() == Direction.Axis.X ? 0.04 : 1.0, z = s.getAxis() == Direction.Axis.Z ? 0.04 : 1.0;
        return new Box(this.getX() - x, this.getY() - 1.0, this.getZ() - z, this.getX() + x, this.getY() + 1.0, this.getZ() + z);
    }

    private boolean holds() {
        World world = this.getWorld();
        Direction s = this.side(), right = s.rotateYCounterclockwise();
        for (int k = 0; k < 4; k++) {
            double a = (k & 1) == 0 ? -0.5 : 0.5, b = (k & 2) == 0 ? -0.5 : 0.5;
            BlockPos wall = BlockPos.ofFloored(this.getX() + right.getOffsetX() * a - s.getOffsetX() * 0.5, this.getY() + b, this.getZ() + right.getOffsetZ() * a - s.getOffsetZ() * 0.5);
            if (!world.getBlockState(wall).isSideSolidFullSquare(world, wall, s) || !world.getBlockState(wall.offset(s)).getCollisionShape(world, wall.offset(s)).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void tick() {
        if (!this.getWorld().isClient() && this.age % 60 == 7 && !this.holds()) {
            this.drop();
        }
        this.age++;
    }

    private void drop() {
        if (!this.isRemoved()) {
            this.discard();
            this.dropStack(this.stack());
            this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(), BedSounds.PAPER, SoundCategory.BLOCKS, 0.8F, 0.8F);
        }
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (!this.getWorld().isClient() && !this.isRemoved()) {
            if (source.getAttacker() instanceof PlayerEntity p && p.getAbilities().creativeMode) {
                this.discard();
            } else {
                this.drop();
            }
        }
        return true;
    }

    @Override
    public boolean handleAttack(Entity attacker) {
        return attacker instanceof PlayerEntity p && this.damage(this.getDamageSources().playerAttack(p), 1.0F);
    }

    @Override
    public boolean canHit() {
        return true;
    }

    @Override
    public ItemStack getPickBlockStack() {
        return this.stack().copy();
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        this.dataTracker.set(LEAF, ItemStack.fromNbt(nbt.getCompound("leaf")));
        this.dataTracker.set(SIDE, nbt.getByte("side"));
        this.tells = nbt.getBoolean("tells");
        this.setBoundingBox(this.calculateBoundingBox());
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.put("leaf", this.stack().writeNbt(new NbtCompound()));
        nbt.putByte("side", (byte)this.side().getId());
        nbt.putBoolean("tells", this.tells);
    }

}
