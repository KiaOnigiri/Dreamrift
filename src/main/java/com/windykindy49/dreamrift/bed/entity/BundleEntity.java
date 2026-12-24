package com.windykindy49.dreamrift.bed.entity;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.block.BedThings;
import java.util.ArrayList;
import java.util.List;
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
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/** Several things tied up together: a bundle, left in the room where one fell, or a parcel, found under one's bed in the morning. */
public class BundleEntity extends Entity {
    private static final TrackedData<Boolean> PARCEL = DataTracker.registerData(BundleEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private final List<ItemStack> in = new ArrayList<>();
    private UUID whose;

    public BundleEntity(EntityType<? extends BundleEntity> type, World world) {
        super(type, world);
    }

    public void of(List<ItemStack> in, UUID whose, boolean parcel) {
        this.in.addAll(in);
        this.whose = whose;
        this.dataTracker.set(PARCEL, parcel);
    }

    public boolean parcel() {
        return this.dataTracker.get(PARCEL);
    }

    public List<ItemStack> in() {
        return this.in;
    }

    public UUID whose() {
        return this.whose;
    }

    /** The name of the one it belongs to, whether they are here or not. */
    private String owner() {
        net.minecraft.server.MinecraftServer server = this.getServer();
        ServerPlayerEntity here = server.getPlayerManager().getPlayer(this.whose);
        return here != null ? here.getGameProfile().getName() : server.getUserCache() == null ? "?" : server.getUserCache().getByUuid(this.whose).map(com.mojang.authlib.GameProfile::getName).orElse("?");
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(PARCEL, false);
    }

    @Override
    public boolean canHit() {
        return !this.isRemoved();
    }

    @Override
    public boolean isFireImmune() {
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.isOnGround()) {
            this.setVelocity(0.0, Math.max(-0.6, this.getVelocity().y - 0.04), 0.0);
            this.move(MovementType.SELF, this.getVelocity());
        }
        if (!this.getWorld().isClient() && this.in.isEmpty() && this.age > 5) {
            this.discard();
        }
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (hand == Hand.OFF_HAND) {
            return ActionResult.PASS;
        }
        if (this.getWorld() instanceof ServerWorld world && !this.isRemoved()) {
            if (this.whose != null && !this.whose.equals(player.getUuid()) && !player.isCreative()) {
                player.sendMessage(Text.translatable(this.parcel() ? "message.dreamrift.bed.parcel_of" : "message.dreamrift.bed.bundle_of", this.owner()), true);
                return ActionResult.CONSUME;
            }
            this.discard();
            for (ItemStack s : this.in) {
                BedThings.give(player, s.copy());
            }
            this.in.clear();
            world.playSound(null, this.getX(), this.getY(), this.getZ(), this.parcel() ? BedSounds.GIFT : BedSounds.BUNDLE, SoundCategory.PLAYERS, 0.9F, 1.0F);
            world.spawnParticles(com.windykindy49.dreamrift.registry.ModParticles.DREAM_DUST, this.getX(), this.getY() + 0.3, this.getZ(), 16, 0.25, 0.2, 0.25, 0.02);
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        this.in.clear();
        for (NbtElement e : nbt.getList("in", NbtElement.COMPOUND_TYPE)) {
            this.in.add(ItemStack.fromNbt((NbtCompound)e));
        }
        this.whose = nbt.containsUuid("whose") ? nbt.getUuid("whose") : null;
        this.dataTracker.set(PARCEL, nbt.getBoolean("parcel"));
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        NbtList l = new NbtList();
        for (ItemStack s : this.in) {
            l.add(s.writeNbt(new NbtCompound()));
        }
        nbt.put("in", l);
        if (this.whose != null) {
            nbt.putUuid("whose", this.whose);
        }
        nbt.putBoolean("parcel", this.parcel());
    }
}
