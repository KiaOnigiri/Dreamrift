package com.windykindy49.dreamrift.waking;

import net.minecraft.block.AbstractFurnaceBlock;
import net.minecraft.block.BarrelBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ButtonBlock;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.EnderChestBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.LeverBlock;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.CatEntity;
import net.minecraft.entity.passive.MerchantEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** The things a hand does about a house, done by somebody who is not a player: lids go up, doors go to and fro, a cat is stroked. */
final class Doings {
    private Doings() {
    }

    static void sound(ServerWorld world, BlockPos at, SoundEvent sound, SoundCategory whose, float volume, float pitch) {
        world.playSound(null, at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, sound, whose, volume, pitch);
    }

    /** Lifts the lid of what stands there, or lets it down. */
    static void lid(ServerWorld world, BlockPos at, boolean up) {
        BlockState st = world.getBlockState(at);
        Block b = st.getBlock();
        float pitch = 0.9F + world.random.nextFloat() * 0.1F;
        if (b instanceof BarrelBlock) {
            world.setBlockState(at, st.with(BarrelBlock.OPEN, up), Block.NOTIFY_LISTENERS);
            sound(world, at, up ? SoundEvents.BLOCK_BARREL_OPEN : SoundEvents.BLOCK_BARREL_CLOSE, SoundCategory.BLOCKS, 0.5F, pitch);
        } else if (b instanceof ChestBlock || b instanceof EnderChestBlock || b instanceof ShulkerBoxBlock) {
            world.addSyncedBlockEvent(at, b, 1, up ? 1 : 0);
            SoundEvent says = b instanceof ShulkerBoxBlock ? up ? SoundEvents.BLOCK_SHULKER_BOX_OPEN : SoundEvents.BLOCK_SHULKER_BOX_CLOSE : b instanceof EnderChestBlock ? up ? SoundEvents.BLOCK_ENDER_CHEST_OPEN : SoundEvents.BLOCK_ENDER_CHEST_CLOSE
                : up ? SoundEvents.BLOCK_CHEST_OPEN : SoundEvents.BLOCK_CHEST_CLOSE;
            sound(world, at, says, SoundCategory.BLOCKS, 0.5F, pitch);
        }
    }

    static boolean isOpen(ServerWorld world, BlockPos at) {
        BlockState st = world.getBlockState(at);
        return st.contains(Properties.OPEN) && st.get(Properties.OPEN);
    }

    /** Opens or shuts what turns on hinges there. */
    static void leaf(ServerWorld world, BlockPos at, boolean open) {
        BlockState st = world.getBlockState(at);
        if (!st.contains(Properties.OPEN) || st.get(Properties.OPEN) == open) {
            return;
        }
        if (st.getBlock() instanceof DoorBlock door) {
            door.setOpen(null, world, st, at, open);
        } else if (st.getBlock() instanceof FenceGateBlock) {
            world.setBlockState(at, st.with(FenceGateBlock.OPEN, open), Block.NOTIFY_ALL);
            sound(world, at, open ? SoundEvents.BLOCK_FENCE_GATE_OPEN : SoundEvents.BLOCK_FENCE_GATE_CLOSE, SoundCategory.BLOCKS, 1.0F, 0.95F + world.random.nextFloat() * 0.1F);
        } else if (st.getBlock() instanceof TrapdoorBlock) {
            world.setBlockState(at, st.with(TrapdoorBlock.OPEN, open), Block.NOTIFY_LISTENERS);
            sound(world, at, open ? SoundEvents.BLOCK_WOODEN_TRAPDOOR_OPEN : SoundEvents.BLOCK_WOODEN_TRAPDOOR_CLOSE, SoundCategory.BLOCKS, 1.0F, 0.95F + world.random.nextFloat() * 0.1F);
        }
    }

    /** Does what was done, in a world that lies so far aside from where it was done. */
    static void act(ServerWorld world, int shift, Track.Act act, WakingDoubleEntity self) {
        BlockPos at = act.at().add(shift, 0, 0);
        BlockState st = world.getBlockState(at);
        switch (act.kind()) {
            case OPEN -> {
                self.swing();
                lid(world, at, true);
            }
            case SHUT -> lid(world, at, false);
            case LEAF -> {
                self.swing();
                leaf(world, at, act.state().contains(Properties.OPEN) ? act.state().get(Properties.OPEN) : !isOpen(world, at));
            }
            case TOUCH -> {
                self.swing();
                if (st.getBlock() instanceof LeverBlock lever) {
                    BlockState now = lever.togglePower(st, world, at);
                    sound(world, at, SoundEvents.BLOCK_LEVER_CLICK, SoundCategory.BLOCKS, 0.3F, now.get(LeverBlock.POWERED) ? 0.6F : 0.5F);
                } else if (st.getBlock() instanceof ButtonBlock button && !st.get(ButtonBlock.POWERED)) {
                    button.powerOn(st, world, at);
                    sound(world, at, SoundEvents.BLOCK_STONE_BUTTON_CLICK_ON, SoundCategory.BLOCKS, 0.3F, 0.6F);
                } else if (st.getBlock() instanceof AbstractFurnaceBlock) {
                    sound(world, at, SoundEvents.BLOCK_FURNACE_FIRE_CRACKLE, SoundCategory.BLOCKS, 0.4F, 1.0F);
                }
            }
            case BREAK -> {
                self.swing();
                if (!st.isAir() && !st.hasBlockEntity()) {
                    world.breakBlock(at, false, self);
                }
            }
            case PLACE -> {
                self.swing();
                if (st.isReplaceable() && !act.state().isAir()) {
                    world.setBlockState(at, act.state(), Block.NOTIFY_ALL);
                    BlockSoundGroup g = act.state().getSoundGroup();
                    sound(world, at, g.getPlaceSound(), SoundCategory.BLOCKS, (g.getVolume() + 1.0F) / 2.0F, g.getPitch() * 0.8F);
                }
            }
            case HOLD -> self.equipStack(EquipmentSlot.MAINHAND, act.with().copy());
            case HOLD_OTHER -> self.equipStack(EquipmentSlot.OFFHAND, act.with().copy());
            case PET, FEED, TALK, HIT -> {
                self.swing();
                Vec3d by = Vec3d.ofCenter(at);
                LivingEntity near = world.getEntitiesByClass(LivingEntity.class, new Box(self.getBlockPos()).expand(5.0), e -> e != self && !(e instanceof net.minecraft.entity.player.PlayerEntity) && fits(act.kind(), e)).stream()
                    .min(java.util.Comparator.comparingDouble(e -> e.squaredDistanceTo(by))).orElse(null);
                if (near != null) {
                    answer(world, act.kind(), near);
                }
            }
            default -> {
            }
        }
    }

    private static boolean fits(Track.Kind kind, LivingEntity e) {
        return switch (kind) {
            case TALK -> e instanceof MerchantEntity;
            case PET -> e instanceof net.minecraft.entity.passive.TameableEntity;
            case FEED -> e instanceof AnimalEntity;
            default -> true;
        };
    }

    /** What a beast has to say to being stroked, or fed, or struck. */
    static void answer(ServerWorld world, Track.Kind kind, LivingEntity e) {
        Vec3d at = e.getPos().add(0.0, e.getHeight() + 0.2, 0.0);
        switch (kind) {
            case PET -> {
                world.spawnParticles(ParticleTypes.HEART, at.x, at.y, at.z, 3, 0.25, 0.15, 0.25, 0.0);
                world.playSound(null, at.x, at.y, at.z, e instanceof CatEntity ? SoundEvents.ENTITY_CAT_PURREOW : e instanceof WolfEntity ? SoundEvents.ENTITY_WOLF_PANT : SoundEvents.ENTITY_PARROT_AMBIENT, SoundCategory.NEUTRAL, 0.8F, 1.0F);
            }
            case FEED -> world.spawnParticles(ParticleTypes.HAPPY_VILLAGER, at.x, at.y, at.z, 6, 0.3, 0.2, 0.3, 0.0);
            case TALK -> world.playSound(null, at.x, at.y, at.z, SoundEvents.ENTITY_VILLAGER_AMBIENT, SoundCategory.NEUTRAL, 1.0F, 1.0F);
            case HIT -> {
                world.sendEntityDamage(e, world.getDamageSources().generic());
                e.playSound(e instanceof net.minecraft.entity.mob.MobEntity ? SoundEvents.ENTITY_GENERIC_HURT : SoundEvents.ENTITY_ARMOR_STAND_HIT, 0.8F, 1.0F);
            }
            default -> {
            }
        }
    }
}
