package com.windykindy49.dreamrift.block;

import com.windykindy49.dreamrift.core.TerrorFight;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** What the Black Crypt is made of besides stone: the seal on its door, the braziers of its hall, and the altar the Night Terror is called at. */
public final class CryptBlocks {
    private CryptBlocks() {
    }

    /** The seal of the crypt's door. Nothing breaks it; the key from the dream of the guard opens it, and the whole door with it. */
    public static class Seal extends Block {
        public Seal(Settings settings) {
            super(settings);
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            ItemStack held = player.getStackInHand(hand);
            if (!held.isOf(ModItems.CRYPT_KEY)) {
                if (!world.isClient() && hand == Hand.MAIN_HAND) {
                    player.sendMessage(Text.translatable("message.dreamrift.seal.locked").formatted(Formatting.GRAY), true);
                    world.playSound(null, pos, SoundEvents.BLOCK_CHEST_LOCKED, SoundCategory.BLOCKS, 0.8F, 0.6F);
                }
                return ActionResult.CONSUME;
            }
            if (world instanceof ServerWorld sw) {
                if (!player.getAbilities().creativeMode) {
                    held.decrement(1);
                }
                open(sw, pos);
                com.windykindy49.dreamrift.core.Sonnik.learn((ServerPlayerEntity)player, "crypt");
            }
            return ActionResult.success(world.isClient());
        }

        /** Takes away every block of the seal that touches this one. */
        public static int open(ServerWorld world, BlockPos start) {
            Set<BlockPos> seen = new HashSet<>();
            ArrayDeque<BlockPos> queue = new ArrayDeque<>();
            queue.add(start);
            seen.add(start);
            while (!queue.isEmpty() && seen.size() < 64) {
                BlockPos p = queue.poll();
                for (Direction dir : Direction.values()) {
                    BlockPos q = p.offset(dir);
                    if (world.getBlockState(q).isOf(ModBlocks.CRYPT_SEAL) && seen.add(q)) {
                        queue.add(q);
                    }
                }
            }
            for (BlockPos p : seen) {
                world.setBlockState(p, Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL);
                world.spawnParticles(ModParticles.NIGHTMARE_DUST, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 10, 0.3, 0.3, 0.3, 0.02);
                world.spawnParticles(ParticleTypes.LARGE_SMOKE, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 3, 0.3, 0.3, 0.3, 0.01);
            }
            world.playSound(null, start, ModSounds.SEAL_OPEN, SoundCategory.BLOCKS, 1.6F, 1.0F);
            return seen.size();
        }
    }

    private static boolean lighter(ItemStack held) {
        return held.isOf(Items.FLINT_AND_STEEL) || held.isOf(Items.FIRE_CHARGE) || held.isOf(Items.TORCH) || held.isOf(Items.SOUL_TORCH);
    }

    private static void spend(PlayerEntity player, Hand hand, ItemStack held) {
        if (player.getAbilities().creativeMode) {
            return;
        }
        if (held.isOf(Items.FLINT_AND_STEEL)) {
            held.damage(1, player, p -> p.sendToolBreakStatus(hand));
        } else if (held.isOf(Items.FIRE_CHARGE)) {
            held.decrement(1);
        }
    }

    /** A brazier of the hall. The Night Terror can only be wounded where there is light, and it puts these out; they are lit again with fire brought to them. */
    public static class Brazier extends Block {
        public static final BooleanProperty LIT = Properties.LIT;
        private static final VoxelShape SHAPE = VoxelShapes.union(Block.createCuboidShape(5.0, 0.0, 5.0, 11.0, 2.0, 11.0), Block.createCuboidShape(7.0, 2.0, 7.0, 9.0, 8.0, 9.0),
            Block.createCuboidShape(3.0, 8.0, 3.0, 13.0, 13.0, 13.0));

        public Brazier(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(LIT, false));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(LIT);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            ItemStack held = player.getStackInHand(hand);
            if (state.get(LIT) || !lighter(held)) {
                return ActionResult.PASS;
            }
            if (!world.isClient()) {
                spend(player, hand, held);
                light((ServerWorld)world, pos, true);
            }
            return ActionResult.success(world.isClient());
        }

        public static void light(ServerWorld world, BlockPos pos, boolean lit) {
            BlockState state = world.getBlockState(pos);
            if (!state.isOf(ModBlocks.VIGIL_BRAZIER) || state.get(LIT) == lit) {
                return;
            }
            world.setBlockState(pos, state.with(LIT, lit), Block.NOTIFY_ALL);
            if (lit) {
                world.playSound(null, pos, SoundEvents.ITEM_FIRECHARGE_USE, SoundCategory.BLOCKS, 0.9F, 0.8F);
                world.spawnParticles(ParticleTypes.FLAME, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 12, 0.2, 0.15, 0.2, 0.02);
            } else {
                world.playSound(null, pos, ModSounds.LIGHT_DIES, SoundCategory.BLOCKS, 1.0F, 0.9F + world.random.nextFloat() * 0.2F);
                world.spawnParticles(ParticleTypes.LARGE_SMOKE, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 10, 0.2, 0.2, 0.2, 0.01);
            }
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            if (state.get(LIT)) {
                world.addParticle(ParticleTypes.FLAME, pos.getX() + 0.3 + random.nextDouble() * 0.4, pos.getY() + 0.9, pos.getZ() + 0.3 + random.nextDouble() * 0.4, 0.0, 0.02, 0.0);
                if (random.nextInt(3) == 0) {
                    world.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 0.0, 0.03, 0.0);
                }
                if (random.nextInt(12) == 0) {
                    world.playSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.BLOCK_CAMPFIRE_CRACKLE, SoundCategory.BLOCKS, 0.5F, 0.8F, false);
                }
            }
        }
    }

    /**
     * The altar of the crypt. Three night candles are set on it; lit at midnight, they call the Night Terror. The candles burn away in the
     * calling: to call it again, three more are needed.
     */
    public static class Altar extends Block {
        public static final IntProperty CANDLES = IntProperty.of("candles", 0, 3);
        public static final BooleanProperty LIT = Properties.LIT;
        private static final VoxelShape SHAPE = VoxelShapes.union(Block.createCuboidShape(1.0, 0.0, 1.0, 15.0, 3.0, 15.0), Block.createCuboidShape(3.0, 3.0, 3.0, 13.0, 9.0, 13.0),
            Block.createCuboidShape(0.0, 9.0, 0.0, 16.0, 12.0, 16.0));

        public Altar(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(CANDLES, 0).with(LIT, false));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(CANDLES, LIT);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        /** Midnight, give or take the time it takes to strike a light. */
        public static boolean midnight(World world) {
            long t = world.getTimeOfDay() % 24000L;
            return t >= 17000L && t <= 19000L;
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            ItemStack held = player.getStackInHand(hand);
            int candles = state.get(CANDLES);
            if (state.get(LIT)) {
                return ActionResult.CONSUME;
            }
            if (held.isOf(ModItems.NIGHT_CANDLE) && candles < 3) {
                if (!world.isClient()) {
                    if (!player.getAbilities().creativeMode) {
                        held.decrement(1);
                    }
                    world.setBlockState(pos, state.with(CANDLES, candles + 1), Block.NOTIFY_ALL);
                    world.playSound(null, pos, SoundEvents.BLOCK_CANDLE_PLACE, SoundCategory.BLOCKS, 1.0F, 0.7F);
                    com.windykindy49.dreamrift.core.Sonnik.learn((ServerPlayerEntity)player, "altar");
                }
                return ActionResult.success(world.isClient());
            }
            if (lighter(held) && candles > 0) {
                if (world instanceof ServerWorld sw) {
                    if (candles < 3) {
                        player.sendMessage(Text.translatable("message.dreamrift.altar.few", candles).formatted(Formatting.GRAY), true);
                    } else if (!midnight(world)) {
                        player.sendMessage(Text.translatable("message.dreamrift.altar.not_midnight").formatted(Formatting.GRAY), true);
                        world.playSound(null, pos, SoundEvents.BLOCK_CANDLE_EXTINGUISH, SoundCategory.BLOCKS, 1.0F, 0.6F);
                    } else if (TerrorFight.summon(sw, pos, (ServerPlayerEntity)player)) {
                        spend(player, hand, held);
                    }
                }
                return ActionResult.success(world.isClient());
            }
            if (held.isEmpty() && candles > 0 && hand == Hand.MAIN_HAND) {
                if (!world.isClient()) {
                    world.setBlockState(pos, state.with(CANDLES, candles - 1), Block.NOTIFY_ALL);
                    ItemStack back = new ItemStack(ModItems.NIGHT_CANDLE);
                    if (!player.getInventory().insertStack(back)) {
                        player.dropItem(back, false);
                    }
                    world.playSound(null, pos, SoundEvents.BLOCK_CANDLE_BREAK, SoundCategory.BLOCKS, 1.0F, 0.7F);
                }
                return ActionResult.success(world.isClient());
            }
            return ActionResult.PASS;
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            if (state.get(LIT)) {
                // the flames of the three candles lean down, into the stone
                for (int i = 0; i < 3; i++) {
                    double a = i * 2.094 + 0.5;
                    world.addParticle(ModParticles.NIGHTMARE_DUST, pos.getX() + 0.5 + Math.cos(a) * 0.3, pos.getY() + 1.2, pos.getZ() + 0.5 + Math.sin(a) * 0.3, 0.0, -0.04, 0.0);
                }
            }
        }
    }

    /** A trophy of one of the great ones: it faces whoever set it down. The Terror's has its five candles burning still. */
    public static class Trophy extends net.minecraft.block.HorizontalFacingBlock {
        private final VoxelShape shape;
        private final float[][] flames;

        public Trophy(Settings settings, VoxelShape shape, float[][] flames) {
            super(settings);
            this.shape = shape;
            this.flames = flames;
            this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING);
        }

        @Override
        public BlockState getPlacementState(net.minecraft.item.ItemPlacementContext context) {
            return this.getDefaultState().with(FACING, context.getHorizontalPlayerFacing().getOpposite());
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return this.shape;
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            if (this.flames.length == 0 || random.nextInt(3) != 0) {
                return;
            }
            // where the flame stands is told for a trophy that faces north
            float[] f = this.flames[random.nextInt(this.flames.length)];
            double x = f[0] - 0.5, z = f[2] - 0.5;
            Direction facing = state.get(FACING);
            double dx = facing == Direction.NORTH ? x : facing == Direction.SOUTH ? -x : facing == Direction.EAST ? -z : z;
            double dz = facing == Direction.NORTH ? z : facing == Direction.SOUTH ? -z : facing == Direction.EAST ? x : -x;
            world.addParticle(random.nextInt(4) == 0 ? net.minecraft.particle.ParticleTypes.SMALL_FLAME : net.minecraft.particle.ParticleTypes.SMOKE, pos.getX() + 0.5 + dx, pos.getY() + f[1],
                pos.getZ() + 0.5 + dz, 0.0, 0.004, 0.0);
        }
    }
}
