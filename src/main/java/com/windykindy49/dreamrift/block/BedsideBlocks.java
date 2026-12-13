package com.windykindy49.dreamrift.block;

import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Gaze;
import com.windykindy49.dreamrift.core.PlayerDreams;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.entity.SleepingBodyEntity;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** The things that are put by a bed, or about the house, against what comes through dreams, and for what can be had through them. */
public final class BedsideBlocks {
    private BedsideBlocks() {
    }

    /** Whether a block of this kind stands within four blocks of where someone sleeps. */
    public static boolean near(World world, BlockPos bed, Class<? extends Block> kind) {
        for (BlockPos p : BlockPos.iterate(bed.add(-4, -1, -4), bed.add(4, 3, 4))) {
            if (kind.isInstance(world.getBlockState(p).getBlock())) {
                return true;
            }
        }
        return false;
    }

    private static VoxelShape plate(Direction facing) {
        return switch (facing) {
            case NORTH -> Block.createCuboidShape(2.0, 1.0, 14.0, 14.0, 16.0, 16.0);
            case SOUTH -> Block.createCuboidShape(2.0, 1.0, 0.0, 14.0, 16.0, 2.0);
            case WEST -> Block.createCuboidShape(14.0, 1.0, 2.0, 16.0, 16.0, 14.0);
            default -> Block.createCuboidShape(0.0, 1.0, 2.0, 2.0, 16.0, 14.0);
        };
    }

    /**
     * A dream catcher by the bed: the rift of whoever sleeps beside it is sealed on the plane, and no one without their key comes in
     * that way. It glows softly; when someone has come into the sleeper's dream unasked, it darkens and trembles.
     */
    public static class DreamCatcher extends HorizontalFacingBlock {
        public static final BooleanProperty DISTURBED = BooleanProperty.of("disturbed");

        public DreamCatcher(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH).with(DISTURBED, false));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, DISTURBED);
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            Direction side = ctx.getSide();
            return this.getDefaultState().with(FACING, side.getAxis().isHorizontal() ? side : ctx.getHorizontalPlayerFacing().getOpposite());
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return plate(state.get(FACING));
        }

        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return net.minecraft.util.shape.VoxelShapes.empty();
        }

        @Override
        public void onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
            if (!world.isClient()) {
                world.scheduleBlockTick(pos, this, 40);
                if (placer instanceof ServerPlayerEntity player) {
                    Sonnik.learn(player, "catcher");
                }
            }
        }

        @Override
        public void onBlockAdded(BlockState state, World world, BlockPos pos, BlockState old, boolean notify) {
            if (!world.isClient()) {
                world.scheduleBlockTick(pos, this, 40);
            }
        }

        @Override
        public void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
            world.scheduleBlockTick(pos, this, 40);
            boolean stranger = false;
            for (SleepingBodyEntity body : world.getEntitiesByClass(SleepingBodyEntity.class, new net.minecraft.util.math.Box(pos).expand(4.5), b -> !b.isRemoved())) {
                UUID owner = body.getOwner();
                stranger |= owner != null && com.windykindy49.dreamrift.core.Uninvited.inDreamOf(owner);
                for (ServerPlayerEntity p : world.getServer().getPlayerManager().getPlayerList()) {
                    Dreamer d = DreamerState.peek(world.getServer(), p.getUuid());
                    stranger |= owner != null && d != null && d.asleep && d.intruder && owner.equals(d.guestOf);
                }
            }
            if (state.get(DISTURBED) != stranger) {
                world.setBlockState(pos, state.with(DISTURBED, stranger), Block.NOTIFY_ALL);
                if (stranger) {
                    world.playSound(null, pos, ModSounds.CATCHER_TREMBLE, SoundCategory.BLOCKS, 0.7F, 1.0F);
                }
            }
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            boolean night = !world.isDay();
            if (state.get(DISTURBED) || night && random.nextInt(5) == 0) {
                world.addParticle(state.get(DISTURBED) ? ModParticles.NIGHTMARE_DUST : ModParticles.DREAM_DUST, pos.getX() + 0.2 + random.nextDouble() * 0.6, pos.getY() + 0.2 + random.nextDouble() * 0.7,
                    pos.getZ() + 0.2 + random.nextDouble() * 0.6, 0.0, state.get(DISTURBED) ? -0.01 : 0.004, 0.0);
            }
        }
    }

    /** The rag guardian as it sits by the bed. In its owner's dream it walks. */
    public static class RagGuardian extends HorizontalFacingBlock {
        private static final VoxelShape SHAPE = Block.createCuboidShape(4.0, 0.0, 4.0, 12.0, 11.0, 12.0);

        public RagGuardian(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING);
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            return this.getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public void onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
            if (placer instanceof ServerPlayerEntity player) {
                Sonnik.learn(player, "guardian");
            }
        }
    }

    /**
     * A watching mirror on a wall of the waking world. Whoever hung it finds its reflection standing in their own dream, and looking
     * into that sees the room where the mirror hangs: a still look into the waking world, with no thread needed. One has three at most.
     */
    public static class WatchMirror extends HorizontalFacingBlock {
        /** In a dream it is the reflection of one of the dreamer's mirrors: which one. */
        public static final IntProperty REFLECTS = IntProperty.of("reflects", 0, 3);
        public static final int MOST = 3;

        public WatchMirror(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH).with(REFLECTS, 0));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, REFLECTS);
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            Direction side = ctx.getSide();
            return this.getDefaultState().with(FACING, side.getAxis().isHorizontal() ? side : ctx.getHorizontalPlayerFacing().getOpposite());
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return plate(state.get(FACING));
        }

        @Override
        public void onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
            if (world.isClient() || !(placer instanceof ServerPlayerEntity player) || DreamWorld.isDreamWorld(world) || com.windykindy49.dreamrift.plane.Plane.is(world)) {
                return;
            }
            Dreamer d = DreamerState.of(player);
            NbtList mirrors = mirrors(d);
            NbtCompound m = new NbtCompound();
            m.putString("world", world.getRegistryKey().getValue().toString());
            m.putLong("pos", pos.asLong());
            mirrors.add(m);
            while (mirrors.size() > MOST) {
                mirrors.remove(0);
            }
            d.memory.put("mirrors", mirrors);
            player.sendMessage(Text.translatable("message.dreamrift.mirror.hung", mirrors.size(), MOST).formatted(Formatting.LIGHT_PURPLE), true);
            Sonnik.learn(player, "watch_mirror");
        }

        public static NbtList mirrors(Dreamer d) {
            return d.memory.getList("mirrors", NbtElement.COMPOUND_TYPE);
        }

        /** The dreamer's mirrors that still hang where they were hung; the others are forgotten. */
        public static NbtList standing(ServerPlayerEntity player, Dreamer d) {
            NbtList mirrors = mirrors(d), still = new NbtList();
            for (NbtElement e : mirrors) {
                NbtCompound m = (NbtCompound)e;
                ServerWorld world = player.getServer().getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(m.getString("world"))));
                BlockPos pos = BlockPos.fromLong(m.getLong("pos"));
                // a mirror in a part of the world that is asleep is taken on trust
                if (world != null && (!world.isChunkLoaded(pos.getX() >> 4, pos.getZ() >> 4) || world.getBlockState(pos).getBlock() instanceof WatchMirror)) {
                    still.add(m);
                }
            }
            d.memory.put("mirrors", still);
            return still;
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (world.isClient() || hand != Hand.MAIN_HAND) {
                return ActionResult.success(world.isClient());
            }
            ServerPlayerEntity sp = (ServerPlayerEntity)player;
            int which = state.get(REFLECTS);
            if (which == 0 || !SleepManager.isDreaming(sp)) {
                sp.sendMessage(Text.translatable("message.dreamrift.mirror.waking").formatted(Formatting.GRAY), true);
                return ActionResult.SUCCESS;
            }
            Dreamer d = DreamerState.of(sp);
            NbtList mirrors = mirrors(d);
            if (which > mirrors.size()) {
                sp.sendMessage(Text.translatable("message.dreamrift.mirror.gone").formatted(Formatting.GRAY), true);
                return ActionResult.SUCCESS;
            }
            NbtCompound m = mirrors.getCompound(which - 1);
            ServerWorld there = sp.getServer().getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(m.getString("world"))));
            BlockPos at = BlockPos.fromLong(m.getLong("pos"));
            if (there == null) {
                return ActionResult.SUCCESS;
            }
            there.getChunk(at);
            BlockState real = there.getBlockState(at);
            if (!(real.getBlock() instanceof WatchMirror)) {
                sp.sendMessage(Text.translatable("message.dreamrift.mirror.gone").formatted(Formatting.GRAY), true);
                return ActionResult.SUCCESS;
            }
            if (Gaze.resting(sp) > 0) {
                sp.sendMessage(Text.translatable("message.dreamrift.gaze.rest", (Gaze.resting(sp) + 19) / 20).formatted(Formatting.GRAY), true);
                return ActionResult.SUCCESS;
            }
            Direction out = real.get(FACING);
            Vec3d eye = Vec3d.ofCenter(at).add(out.getOffsetX() * 0.6, -1.1, out.getOffsetZ() * 0.6);
            Gaze.at(sp, there, eye, out.asRotation(), 10.0F);
            return ActionResult.SUCCESS;
        }

        /** In the dreamer's own dream the reflections of their mirrors stand in the room with the bed. */
        public static void reflect(ServerWorld dreams, ServerPlayerEntity player, Dreamer d, java.util.List<BlockPos> centre, java.util.Random random) {
            NbtList mirrors = standing(player, d);
            int put = 0;
            for (int tries = 0; tries < 40 && put < mirrors.size(); tries++) {
                BlockPos at = centre.get(random.nextInt(centre.size()));
                if (dreams.getBlockState(at).isAir() && dreams.getBlockState(at.up()).isAir() && !dreams.getBlockState(at.down()).isAir() && at.getSquaredDistance(DreamWorld.origin(d.plot)) > 3.0) {
                    put++;
                    dreams.setBlockState(at, ModBlocks.WATCH_MIRROR.getDefaultState().with(FACING, Direction.fromHorizontal(random.nextInt(4))).with(REFLECTS, put), 3);
                }
            }
        }
    }

    /**
     * The post of dreams, by a house in the waking world. A written book dropped in goes to the player its title names: they find it
     * in their next dream of their own. Words are carried, not things.
     */
    public static class DreamMail extends HorizontalFacingBlock {
        public DreamMail(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING);
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            return this.getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (world.isClient() || hand != Hand.MAIN_HAND) {
                return ActionResult.success(world.isClient());
            }
            ServerPlayerEntity sp = (ServerPlayerEntity)player;
            ItemStack held = sp.getMainHandStack();
            Sonnik.learn(sp, "mail");
            if (!held.isOf(Items.WRITTEN_BOOK) || !held.hasNbt()) {
                sp.sendMessage(Text.translatable("message.dreamrift.mail.how").formatted(Formatting.GRAY), true);
                return ActionResult.SUCCESS;
            }
            String to = held.getNbt().getString("title").trim();
            UUID id = null;
            ServerPlayerEntity online = sp.getServer().getPlayerManager().getPlayer(to);
            if (online != null) {
                id = online.getUuid();
            } else if (sp.getServer().getUserCache() != null) {
                id = sp.getServer().getUserCache().findByName(to).map(com.mojang.authlib.GameProfile::getId).orElse(null);
            }
            ItemStack letter = held.copyWithCount(1);
            if (id == null || !PlayerDreams.post(sp.getServer(), id, letter)) {
                sp.sendMessage(Text.translatable("message.dreamrift.mail.unknown", to).formatted(Formatting.GRAY), true);
                return ActionResult.SUCCESS;
            }
            held.decrement(1);
            com.windykindy49.dreamrift.core.Figures.remember(DreamerState.peek(sp.getServer(), id), sp, com.windykindy49.dreamrift.core.Figures.WROTE);
            world.playSound(null, pos, ModSounds.MAIL_DROP, SoundCategory.BLOCKS, 1.0F, 1.0F);
            ((ServerWorld)world).spawnParticles(ModParticles.DREAM_DUST, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 10, 0.2, 0.2, 0.2, 0.01);
            sp.sendMessage(Text.translatable("message.dreamrift.mail.sent", to).formatted(Formatting.LIGHT_PURPLE), true);
            return ActionResult.SUCCESS;
        }
    }
}
