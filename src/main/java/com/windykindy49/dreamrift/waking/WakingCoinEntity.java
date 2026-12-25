package com.windykindy49.dreamrift.waking;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** The coin where it can be seen: on its edge on a pillow, its rim showing from under one, in the air, or lying where it fell. It is never saved: where the coin is, the dreamer's record says. */
public class WakingCoinEntity extends Entity {
    public static final int PILLOW = 0, UNDER = 1, FLYING = 2, HEADS = 3, TAILS = 4, EDGE = 5;
    /** Not a coin at all: something else that lies under a pillow; a sheet of paper on a table. */
    public static final int THING = 6, NOTE = 7;
    private static final TrackedData<Integer> POSE = DataTracker.registerData(WakingCoinEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Optional<UUID>> OWNER = DataTracker.registerData(WakingCoinEntity.class, TrackedDataHandlerRegistry.OPTIONAL_UUID);
    private static final TrackedData<ItemStack> SHOWS = DataTracker.registerData(WakingCoinEntity.class, TrackedDataHandlerRegistry.ITEM_STACK);
    /** How long it lies where it fell before it is back in the hand it was tossed from, in ticks. */
    static final int LIES = 44;
    private ItemStack stack = ItemStack.EMPTY;
    /** How it will fall: settled as it is tossed. */
    private int falls = HEADS;
    private int lain;
    /** How far it has turned over, for whoever draws it: now and a tick ago. */
    public float turn, turnBefore;

    public WakingCoinEntity(EntityType<? extends WakingCoinEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(POSE, PILLOW);
        this.dataTracker.startTracking(OWNER, Optional.empty());
        this.dataTracker.startTracking(SHOWS, ItemStack.EMPTY);
    }

    public int pose() {
        return this.dataTracker.get(POSE);
    }

    void pose(int pose) {
        this.dataTracker.set(POSE, pose);
    }

    UUID owner() {
        return this.dataTracker.get(OWNER).orElse(null);
    }

    void owner(UUID owner) {
        this.dataTracker.set(OWNER, Optional.ofNullable(owner));
    }

    /** What it is that lies there, if it is no coin. */
    public ItemStack shows() {
        return this.dataTracker.get(SHOWS);
    }

    void shows(ItemStack thing) {
        this.pose(THING);
        this.dataTracker.set(SHOWS, WakingDoubleEntity.copy(thing));
    }

    private boolean lies() {
        int pose = this.pose();
        return pose >= HEADS && pose <= EDGE;
    }

    /** Sends it up out of the hand. */
    void fly(ItemStack stack, int falls, Vec3d way) {
        this.stack = stack;
        this.falls = falls;
        this.pose(FLYING);
        this.setVelocity(way);
        this.velocityModified = true;
    }

    @Override
    public void tick() {
        super.tick();
        int pose = this.pose();
        this.turnBefore = this.turn;
        if (pose == FLYING) {
            this.turn += 47.0F;
            this.setVelocity(this.getVelocity().add(0.0, -0.045, 0.0));
            this.move(MovementType.SELF, this.getVelocity());
            this.setVelocity(this.getVelocity().multiply(0.96, 0.98, 0.96));
            if (!this.getWorld().isClient() && (this.isOnGround() || this.age > 100)) {
                this.pose(this.falls);
                this.setVelocity(Vec3d.ZERO);
                this.playSound(this.falls == EDGE ? WakingThings.COIN_EDGE : WakingThings.COIN_FALL, 0.7F, this.falls == TAILS ? 0.92F : 1.0F);
                ServerPlayerEntity player = Waking.player(this.getServer(), this.owner());
                if (player != null) {
                    Coin.fallen(player, this.falls);
                }
            }
        } else if (pose == EDGE) {
            // it turns about itself, slower and slower, and does not fall
            this.turn += Math.max(1.5F, 24.0F - this.lain * 0.6F);
        } else if (pose == PILLOW) {
            this.turn += 0.8F;
        }
        if (this.lies()) {
            this.lain++;
        }
        if (!this.getWorld().isClient() && this.lies() && this.lain >= LIES) {
            this.home();
        }
    }

    /** Back into the hand it was tossed from; or, if there is no such hand any more, it stays there as a thing. */
    private void home() {
        ServerPlayerEntity player = Waking.player(this.getServer(), this.owner());
        ItemStack coin = this.stack;
        this.stack = ItemStack.EMPTY;
        if (!coin.isEmpty()) {
            if (player != null && player.isAlive() && player.getWorld() == this.getWorld() && player.squaredDistanceTo(this) < 32.0 * 32.0) {
                if (player.getMainHandStack().isEmpty()) {
                    player.getInventory().setStack(player.getInventory().selectedSlot, coin);
                } else if (!player.getInventory().insertStack(coin)) {
                    player.dropItem(coin, false);
                }
                this.getWorld().playSound(null, player.getBlockPos(), net.minecraft.sound.SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.PLAYERS, 0.2F, 1.6F);
            } else {
                this.dropStack(coin);
            }
        }
        this.discard();
    }

    /** What it carries is not lost with it. */
    @Override
    public void remove(RemovalReason reason) {
        if (!this.getWorld().isClient() && !this.stack.isEmpty() && reason.shouldDestroy() && !WakingWorld.is(this.getWorld())) {
            ItemStack coin = this.stack;
            this.stack = ItemStack.EMPTY;
            this.dropStack(coin);
        }
        super.remove(reason);
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (!this.canHit()) {
            return ActionResult.PASS;
        }
        if (player instanceof ServerPlayerEntity sp && hand == Hand.MAIN_HAND) {
            switch (this.pose()) {
                case THING -> Errand.take(sp, this);
                case NOTE -> Note.read(sp, this);
                default -> Coin.take(sp, this);
            }
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    @Override
    public boolean canHit() {
        return this.pose() <= UNDER || this.pose() >= THING;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean shouldSave() {
        return false;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
    }
}
