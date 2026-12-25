package com.windykindy49.dreamrift.bed.entity;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.block.BedThings;
import com.windykindy49.dreamrift.bed.night.BedLearn;
import com.windykindy49.dreamrift.bed.night.NightRun;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.damage.DamageSource;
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

/** A thing that lies in the room: lost there and to be found, or laid down by whoever likes the look of it. It is as large as such things are to one the size of a thumb. */
public class FoundEntity extends Entity {
    private static final TrackedData<ItemStack> WHAT = DataTracker.registerData(FoundEntity.class, TrackedDataHandlerRegistry.ITEM_STACK);
    private static final TrackedData<Boolean> LOST = DataTracker.registerData(FoundEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    /** The night it was strewn for; what nobody picked up is gone when the next begins. 0: it was laid down by a hand and stays. */
    private int night;
    /** It is no thing of the room but one that somebody lost while they were awake. */
    private boolean own;

    public FoundEntity(EntityType<? extends FoundEntity> type, World world) {
        super(type, world);
    }

    public void lie(ItemStack what, boolean laid, int night) {
        this.dataTracker.set(WHAT, what);
        this.dataTracker.set(LOST, !laid);
        this.night = night;
    }

    public void own(boolean own) {
        this.own = own;
    }

    public ItemStack stack() {
        return this.dataTracker.get(WHAT);
    }

    /** Nobody has found it yet: it glints a little, so that it can be. */
    public boolean lost() {
        return this.dataTracker.get(LOST);
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(WHAT, ItemStack.EMPTY);
        this.dataTracker.startTracking(LOST, false);
    }

    @Override
    public boolean canHit() {
        return !this.isRemoved();
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.isOnGround()) {
            this.setVelocity(this.getVelocity().multiply(0.9).add(0.0, -0.04, 0.0));
            this.move(MovementType.SELF, this.getVelocity());
        } else if (this.age % 20 == 0) {
            // (is there still something under it?)
            this.setVelocity(Vec3d.ZERO);
            this.move(MovementType.SELF, new Vec3d(0.0, -0.05, 0.0));
        }
        if (!this.getWorld().isClient()) {
            if (this.stack().isEmpty()) {
                this.discard();
            } else if (this.night > 0 && this.age % 40 == 0) {
                NightRun run = Rooms.run(this);
                if (run != null && run.count() != this.night) {
                    this.discard();
                }
            }
        }
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (hand == Hand.OFF_HAND) {
            return ActionResult.PASS;
        }
        if (!this.getWorld().isClient() && !this.isRemoved()) {
            this.taken(player);
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    private void taken(PlayerEntity player) {
        ItemStack s = this.stack().copy();
        boolean lost = this.lost();
        if (this.own) {
            this.finds(player, s);
            return;
        }
        this.discard();
        BedThings.give(player, s.copy());
        this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(), BedSounds.PICK, SoundCategory.PLAYERS, 0.7F, 0.95F + this.random.nextFloat() * 0.15F);
        if (lost && player instanceof ServerPlayerEntity sp) {
            BedLearn.found(sp, s);
        }
    }

    /** Whoever lost it has it again: not here, where one has other pockets, but in the morning, under their own bed. */
    private void finds(PlayerEntity player, ItemStack s) {
        NightRun run = Rooms.run(this);
        java.util.Map.Entry<java.util.UUID, com.windykindy49.dreamrift.core.Dreamer> host = run == null ? null : Rooms.owner(this.getWorld().getServer(), run.plot);
        this.discard();
        if (host == null) {
            return;
        }
        com.windykindy49.dreamrift.bed.Lost.found(host.getValue(), s);
        this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(), BedSounds.PICK, SoundCategory.PLAYERS, 0.8F, 0.9F);
        ((net.minecraft.server.world.ServerWorld)this.getWorld()).spawnParticles(com.windykindy49.dreamrift.registry.ModParticles.DREAM_DUST, this.getX(), this.getY() + 0.3, this.getZ(), 22, 0.3, 0.3, 0.3, 0.03);
        ((net.minecraft.server.world.ServerWorld)this.getWorld()).spawnParticles(new net.minecraft.particle.ItemStackParticleEffect(net.minecraft.particle.ParticleTypes.ITEM, s.copy()), this.getX(), this.getY() + 0.3, this.getZ(), 10, 0.2, 0.2, 0.2, 0.05);
        if (player instanceof ServerPlayerEntity sp) {
            BedLearn.learn(sp, "bed_below");
        }
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (!this.getWorld().isClient() && !this.isRemoved() && source.getAttacker() instanceof PlayerEntity player) {
            this.taken(player);
            return true;
        }
        return false;
    }

    @Override
    public ItemStack getPickBlockStack() {
        return this.stack().copy();
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        this.lie(ItemStack.fromNbt(nbt.getCompound("item")), !nbt.getBoolean("lost"), nbt.getInt("night"));
        this.own = nbt.getBoolean("own");
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.put("item", this.stack().writeNbt(new NbtCompound()));
        nbt.putBoolean("lost", this.lost());
        nbt.putInt("night", this.night);
        nbt.putBoolean("own", this.own);
    }
}
