package com.windykindy49.dreamrift.deep.entity;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepDeeds;
import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.block.DeepBlocks;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/** What a diver had gathered when they forgot the way, tied up in their own coat: it lies on the bottom, glows a little, and waits. */
public class BundleEntity extends Entity {
    private static final TrackedData<String> WHOSE = DataTracker.registerData(BundleEntity.class, TrackedDataHandlerRegistry.STRING);
    private UUID owner;
    /** The night of its owner's in which it is gone. */
    private int until;
    private final List<ItemStack> things = new ArrayList<>();

    public BundleEntity(EntityType<? extends BundleEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(WHOSE, "");
    }

    public void fill(ServerPlayerEntity player, int until, List<ItemStack> found) {
        this.owner = player.getUuid();
        this.until = until;
        this.dataTracker.set(WHOSE, player.getGameProfile().getName());
        this.things.addAll(found);
    }

    public String whose() {
        return this.dataTracker.get(WHOSE);
    }

    public int count() {
        return this.things.size();
    }

    /** All that is in it; it is there no longer. */
    public List<ItemStack> empty() {
        List<ItemStack> all = new ArrayList<>(this.things);
        this.things.clear();
        this.discard();
        return all;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld() instanceof ServerWorld world && this.age % 20 == 0) {
            if (Deep.is(world)) {
                DeepBlocks.Glow.light(world, this.getBlockPos().up(), 8, 30);
            }
            if (this.age % 240 == 120) {
                world.playSound(null, this.getBlockPos(), DeepSounds.BUNDLE, SoundCategory.NEUTRAL, 1.4F, 0.97F + this.random.nextFloat() * 0.06F);
            }
            if (this.age % 200 == 0 && this.owner != null) {
                Dreamer d = DreamerState.peek(world.getServer(), this.owner);
                if (d != null && d.memory.getCompound("deep").getInt("nights") > this.until) {
                    this.discard();
                }
            }
        } else if (this.getWorld().isClient() && this.random.nextInt(12) == 0) {
            this.getWorld().addParticle(DeepThings.MOTE, this.getX() + this.random.nextDouble() - 0.5, this.getY() + 0.7, this.getZ() + this.random.nextDouble() - 0.5, 0.0, 0.02, 0.0);
        }
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (player instanceof ServerPlayerEntity sp) {
            for (ItemStack s : this.empty()) {
                sp.getInventory().offerOrDrop(s);
            }
            this.getWorld().playSound(null, this.getBlockPos(), DeepSounds.PICK, SoundCategory.PLAYERS, 1.0F, 0.8F);
            DeepDeeds.give(sp, "bundle");
            if (sp.getUuid().equals(this.owner)) {
                com.windykindy49.dreamrift.deep.Lost.found(DreamerState.of(sp));
            }
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    @Override
    public boolean canHit() {
        return !this.isRemoved();
    }

    @Override
    public boolean shouldRender(double distance) {
        return distance < 96.0 * 96.0;
    }

    @Override
    public boolean isPushedByFluids() {
        return false;
    }

    @Override
    protected Text getDefaultName() {
        return this.whose().isEmpty() ? super.getDefaultName() : Text.translatable("entity.dreamrift.deep_bundle.of", this.whose());
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        this.owner = nbt.containsUuid("Owner") ? nbt.getUuid("Owner") : null;
        this.until = nbt.getInt("Until");
        this.dataTracker.set(WHOSE, nbt.getString("Whose"));
        this.things.clear();
        for (NbtElement e : nbt.getList("Things", NbtElement.COMPOUND_TYPE)) {
            this.things.add(ItemStack.fromNbt((NbtCompound)e));
        }
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        if (this.owner != null) {
            nbt.putUuid("Owner", this.owner);
        }
        nbt.putInt("Until", this.until);
        nbt.putString("Whose", this.whose());
        NbtList all = new NbtList();
        this.things.forEach(s -> all.add(s.writeNbt(new NbtCompound())));
        nbt.put("Things", all);
    }

    @Override
    public Packet<ClientPlayPacketListener> createSpawnPacket() {
        return new EntitySpawnS2CPacket(this);
    }
}
