package com.windykindy49.dreamrift.entity;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

/**
 * The float of the dreamer's rod, lying on a stream. After a while something takes it: it dips and rings, and whoever reels in during
 * that moment has a catch. Reeled in too soon or too late, there is nothing on the hook.
 */
public class DreamBobberEntity extends Entity {
    public static final Identifier LOOT = Dreamrift.id("gameplay/dream_fishing");
    /** How long a bite lasts: the moment in which reeling in lands the catch. */
    public static final int BITE = 30;
    private static final TrackedData<Optional<UUID>> OWNER = DataTracker.registerData(DreamBobberEntity.class, TrackedDataHandlerRegistry.OPTIONAL_UUID);
    private static final TrackedData<Boolean> BITING = DataTracker.registerData(DreamBobberEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private int wait = -1, biting;

    public DreamBobberEntity(EntityType<? extends DreamBobberEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(OWNER, Optional.empty());
        this.dataTracker.startTracking(BITING, false);
    }

    public void setOwner(UUID owner) {
        this.dataTracker.set(OWNER, Optional.ofNullable(owner));
    }

    public UUID getOwner() {
        return this.dataTracker.get(OWNER).orElse(null);
    }

    public boolean isBiting() {
        return this.dataTracker.get(BITING);
    }

    /** For checks: how long until something takes the float. */
    public void setWait(int ticks) {
        this.wait = ticks;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.getWorld() instanceof ServerWorld world)) {
            return;
        }
        ServerPlayerEntity owner = this.getOwner() == null ? null : world.getServer().getPlayerManager().getPlayer(this.getOwner());
        if (owner == null || owner.getWorld() != world || owner.squaredDistanceTo(this) > 24.0 * 24.0 || !owner.isHolding(ModItems.DREAMER_ROD) || this.age > 2400) {
            this.discard();
            return;
        }
        // to one who has the fourth star of the Interpreter the bite comes twice as soon
        int patience = com.windykindy49.dreamrift.core.Stars.has(owner, "interpreter", 4) ? 2 : 1;
        if (this.wait < 0) {
            this.wait = (100 + this.random.nextInt(140)) / patience;
        }
        if (this.biting > 0) {
            if (--this.biting == 0) {
                // it got away
                this.dataTracker.set(BITING, false);
                this.wait = (100 + this.random.nextInt(140)) / patience;
            }
        } else if (--this.wait <= 0) {
            this.biting = BITE;
            this.dataTracker.set(BITING, true);
            world.playSound(null, this.getBlockPos(), ModSounds.ROD_BITE, SoundCategory.NEUTRAL, 0.9F, 1.0F);
            world.spawnParticles(ModParticles.DREAM_DUST, this.getX(), this.getY() + 0.2, this.getZ(), 10, 0.2, 0.1, 0.2, 0.03);
        } else if (this.age % 15 == 0) {
            world.spawnParticles(ModParticles.DREAM_DUST, this.getX(), this.getY() + 0.1, this.getZ(), 1, 0.3, 0.0, 0.3, 0.0);
        }
    }

    /** The line is reeled in. Returns what came up with it; empty if nothing was on the hook. */
    public List<ItemStack> reel(ServerPlayerEntity player) {
        List<ItemStack> catchOf = List.of();
        if (this.isBiting() && this.getWorld() instanceof ServerWorld world) {
            LootTable table = world.getServer().getLootManager().getLootTable(LOOT);
            catchOf = table.generateLoot(new LootContextParameterSet.Builder(world).add(LootContextParameters.ORIGIN, this.getPos()).add(LootContextParameters.THIS_ENTITY, player)
                .luck(player.getLuck()).build(LootContextTypes.GIFT));
            for (ItemStack stack : catchOf) {
                ItemEntity item = new ItemEntity(world, this.getX(), this.getY() + 0.3, this.getZ(), stack.copy());
                double dx = player.getX() - this.getX(), dy = player.getY() - this.getY(), dz = player.getZ() - this.getZ();
                double far = Math.sqrt(dx * dx + dy * dy + dz * dz);
                item.setVelocity(dx * 0.1, dy * 0.1 + Math.sqrt(far) * 0.08, dz * 0.1);
                item.setPickupDelay(0);
                world.spawnEntity(item);
            }
            DreamerState.of(player).bump("fish_caught", 1);
            world.playSound(null, this.getBlockPos(), ModSounds.ROD_CATCH, SoundCategory.NEUTRAL, 0.9F, 1.0F);
            Sonnik.learn(player, "fishing");
        }
        this.discard();
        return catchOf;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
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

    @Override
    public Packet<ClientPlayPacketListener> createSpawnPacket() {
        return new EntitySpawnS2CPacket(this);
    }
}
