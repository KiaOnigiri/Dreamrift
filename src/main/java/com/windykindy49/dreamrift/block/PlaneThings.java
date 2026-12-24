package com.windykindy49.dreamrift.block;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.plane.Rapids;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** The things one makes for the plane and leaves standing on it, and the things the plane hides. */
public final class PlaneThings {
    public static final BooleanProperty REVEALED = BooleanProperty.of("revealed");

    private PlaneThings() {
    }

    /** A block that is not there until the light of a moon lantern falls on it, and goes again a while after the light has gone. */
    public interface Hides {
    }

    /** A hidden thread: dense light that leads off an island, to be seen and walked on only by lantern light. */
    public static class HiddenGlaze extends Block implements Hides {
        public HiddenGlaze(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(REVEALED, false).with(PlaneBlocks.Glaze.PART, 0));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(REVEALED, PlaneBlocks.Glaze.PART);
        }

        @Override
        public BlockRenderType getRenderType(BlockState state) {
            return state.get(REVEALED) ? BlockRenderType.MODEL : BlockRenderType.INVISIBLE;
        }

        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return state.get(REVEALED) ? VoxelShapes.fullCube() : VoxelShapes.empty();
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return state.get(REVEALED) ? VoxelShapes.fullCube() : VoxelShapes.empty();
        }

        @Override
        public void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
            if (state.get(REVEALED)) {
                world.setBlockState(pos, state.with(REVEALED, false), 3);
            }
        }
    }

    /** A cache of the plane: it looks like the dreamstone it lies in until lantern light shows it. Opened once, by the first to find it. */
    public static class Cache extends Block implements Hides {
        public static final Identifier LOOT = Dreamrift.id("gameplay/plane_cache");

        public Cache(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(REVEALED, false));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(REVEALED);
        }

        @Override
        public void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
            if (state.get(REVEALED)) {
                world.setBlockState(pos, state.with(REVEALED, false), 3);
            }
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (!state.get(REVEALED)) {
                return ActionResult.PASS;
            }
            if (world instanceof ServerWorld sw && player instanceof ServerPlayerEntity sp) {
                LootTable table = sw.getServer().getLootManager().getLootTable(LOOT);
                for (ItemStack stack : table.generateLoot(new LootContextParameterSet.Builder(sw).add(LootContextParameters.ORIGIN, Vec3d.ofCenter(pos)).add(LootContextParameters.THIS_ENTITY, sp)
                    .luck(sp.getLuck()).build(LootContextTypes.GIFT))) {
                    ItemEntity item = new ItemEntity(sw, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, stack);
                    item.setPickupDelay(5);
                    sw.spawnEntity(item);
                }
                sw.setBlockState(pos, ModBlocks.DREAMSTONE.getDefaultState(), 3);
                sw.spawnParticles(ModParticles.DREAM_DUST, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 24, 0.3, 0.3, 0.3, 0.03);
                sw.playSound(null, pos, ModSounds.CACHE_OPEN, SoundCategory.BLOCKS, 1.0F, 1.0F);
                DreamerState.of(sp).bump("caches_found", 1);
                Sonnik.learn(sp, "moon_lantern");
            }
            return ActionResult.success(world.isClient());
        }
    }

    /** A bridge woven of moon thread. It melts five minutes after it is woven. */
    public static class MoonBridge extends Block {
        public static int LASTS = 6000;
        private static final VoxelShape SHAPE = Block.createCuboidShape(0.0, 13.0, 0.0, 16.0, 16.0, 16.0);

        public MoonBridge(Settings settings) {
            super(settings);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        /**
         * It is ground to whatever finds its way on foot: a walker's path lies over it as over stone. (Left as the thin thing it is, it was
         * no ground to them at all: one that hunted a dreamer over a bridge stood at its end, or stepped out beside it and was gone into the void.)
         */
        @Override
        public boolean canPathfindThrough(BlockState state, BlockView world, BlockPos pos, net.minecraft.entity.ai.pathing.NavigationType type) {
            return false;
        }

        @Override
        public void onBlockAdded(BlockState state, World world, BlockPos pos, BlockState old, boolean notify) {
            if (!world.isClient()) {
                world.scheduleBlockTick(pos, this, LASTS);
            }
        }

        @Override
        public void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
            world.setBlockState(pos, Blocks.AIR.getDefaultState(), 3);
            world.spawnParticles(ModParticles.DREAM_DUST, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 6, 0.3, 0.3, 0.3, 0.01);
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            if (random.nextInt(12) == 0) {
                world.addParticle(ModParticles.DREAM_DUST, pos.getX() + random.nextDouble(), pos.getY() + 1.05, pos.getZ() + random.nextDouble(), 0.0, 0.01, 0.0);
            }
        }
    }

    /**
     * A waypost: a post one sets up on a stream or an island of the plane, with a name. It shows on the moon compass of whoever set
     * it up, and of anyone who has been brought to it and touched it.
     */
    public static class Waypost extends Block {
        private static final VoxelShape SHAPE = Block.createCuboidShape(6.0, 0.0, 6.0, 10.0, 16.0, 10.0);
        public static final int MOST = 12, CHARTED = 14;
        /** The one place a compass never lets go of: the last pier, written on it by the twelve pages. */
        public static final String PINNED = "@last_pier";

        public Waypost(Settings settings) {
            super(settings);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        /** A compass holds so many wayposts and so many places a lighthouse has charted (those are called "@what"); of each, the oldest is let go first. */
        public static void trim(NbtList list) {
            for (int charted = 0; charted <= 1; charted++) {
                int most = charted == 1 ? CHARTED : MOST, have = 0;
                for (NbtElement e : list) {
                    have += ((NbtCompound)e).getString("name").startsWith("@") == (charted == 1) && !PINNED.equals(((NbtCompound)e).getString("name")) ? 1 : 0;
                }
                for (int i = 0; i < list.size() && have > most; i++) {
                    if (list.getCompound(i).getString("name").startsWith("@") == (charted == 1) && !PINNED.equals(list.getCompound(i).getString("name"))) {
                        list.remove(i--);
                        have--;
                    }
                }
            }
        }

        public static NbtList known(Dreamer d) {
            return d.memory.getList("wayposts", NbtElement.COMPOUND_TYPE);
        }

        private static void learn(Dreamer d, BlockPos pos, String name) {
            NbtList list = known(d);
            for (NbtElement e : list) {
                if (((NbtCompound)e).getLong("pos") == pos.asLong()) {
                    return;
                }
            }
            NbtCompound w = new NbtCompound();
            w.putLong("pos", pos.asLong());
            w.putString("name", name);
            list.add(w);
            trim(list);
            d.memory.put("wayposts", list);
        }

        /** Whoever set a waypost up gives it a name: on every compass that knows the waypost it is called so from now on. */
        public static boolean rename(ServerPlayerEntity player, BlockPos pos, String name) {
            name = name.strip();
            if (name.isEmpty() || name.length() > 24 || player.getBlockPos().getSquaredDistance(pos) > 100.0 || !player.getWorld().getBlockState(pos).isOf(ModBlocks.WAYPOST)) {
                return false;
            }
            Dreamer own = DreamerState.of(player);
            boolean mine = false;
            for (NbtElement e : own.memory.getList("waypost_names", NbtElement.COMPOUND_TYPE)) {
                if (((NbtCompound)e).getLong("pos") == pos.asLong()) {
                    ((NbtCompound)e).putString("name", name);
                    mine = true;
                }
            }
            if (!mine) {
                return false;
            }
            for (Dreamer d : DreamerState.of(player.getServer()).all().values()) {
                for (NbtElement e : d.memory.getList("wayposts", NbtElement.COMPOUND_TYPE)) {
                    if (((NbtCompound)e).getLong("pos") == pos.asLong()) {
                        ((NbtCompound)e).putString("name", name);
                    }
                }
            }
            player.sendMessage(Text.translatable("message.dreamrift.waypost.set", name).formatted(Formatting.LIGHT_PURPLE), true);
            return true;
        }

        public static void forget(Dreamer d, BlockPos pos) {
            NbtList list = known(d);
            list.removeIf(e -> ((NbtCompound)e).getLong("pos") == pos.asLong());
            d.memory.put("wayposts", list);
        }

        /** The name of the waypost that stands here, as whoever set it up called it; null if none is remembered. */
        public static String nameAt(net.minecraft.server.MinecraftServer server, BlockPos pos) {
            for (Dreamer d : DreamerState.of(server).all().values()) {
                for (NbtElement e : d.memory.getList("waypost_names", NbtElement.COMPOUND_TYPE)) {
                    if (((NbtCompound)e).getLong("pos") == pos.asLong()) {
                        return ((NbtCompound)e).getString("name");
                    }
                }
            }
            return null;
        }

        @Override
        public void onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
            if (world.isClient() || !(placer instanceof ServerPlayerEntity player)) {
                return;
            }
            Dreamer d = DreamerState.of(player);
            int n = d.bump("wayposts_set", 1);
            String name = stack.hasCustomName() ? stack.getName().getString() : player.getGameProfile().getName() + " " + n;
            NbtList names = d.memory.getList("waypost_names", NbtElement.COMPOUND_TYPE);
            NbtCompound w = new NbtCompound();
            w.putLong("pos", pos.asLong());
            w.putString("name", name);
            names.add(w);
            while (names.size() > MOST) {
                names.remove(0);
            }
            d.memory.put("waypost_names", names);
            learn(d, pos, name);
            com.windykindy49.dreamrift.net.Net.waypost(player, pos, name);
            player.sendMessage(Text.translatable("message.dreamrift.waypost.set", name).formatted(Formatting.LIGHT_PURPLE), true);
            world.playSound(null, pos, ModSounds.WAYPOST_SET, SoundCategory.BLOCKS, 1.0F, 1.0F);
            Sonnik.learn(player, "waypost");
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (!world.isClient() && hand == Hand.MAIN_HAND && player instanceof ServerPlayerEntity sp) {
                String name = nameAt(sp.getServer(), pos);
                if (name == null) {
                    name = "?";
                }
                if (sp.isSneaking()) {
                    // its maker, crouching, is asked for a new name
                    for (NbtElement e : DreamerState.of(sp).memory.getList("waypost_names", NbtElement.COMPOUND_TYPE)) {
                        if (((NbtCompound)e).getLong("pos") == pos.asLong()) {
                            com.windykindy49.dreamrift.net.Net.waypost(sp, pos, name);
                            return ActionResult.SUCCESS;
                        }
                    }
                }
                learn(DreamerState.of(sp), pos, name);
                sp.sendMessage(Text.translatable("message.dreamrift.waypost.known", name).formatted(Formatting.LIGHT_PURPLE), true);
                Sonnik.learn(sp, "waypost");
            }
            return ActionResult.success(world.isClient());
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            if (random.nextInt(3) == 0) {
                world.addParticle(ModParticles.DREAM_DUST, pos.getX() + 0.5, pos.getY() + 1.1 + random.nextDouble() * 0.3, pos.getZ() + 0.5, 0.0, 0.01, 0.0);
            }
        }
    }

    /**
     * The anchor of a dream: a block of lodestone bound in onirite, set down on the plane. See {@link com.windykindy49.dreamrift.plane.Anchor}.
     */
    public static class DreamAnchor extends Block {
        private static final VoxelShape SHAPE = net.minecraft.util.shape.VoxelShapes.union(Block.createCuboidShape(2.0, 0.0, 2.0, 14.0, 3.0, 14.0),
            Block.createCuboidShape(4.0, 3.0, 4.0, 12.0, 11.0, 12.0), Block.createCuboidShape(6.0, 11.0, 6.0, 10.0, 16.0, 10.0));

        public DreamAnchor(Settings settings) {
            super(settings);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public void onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
            if (!world.isClient() && placer instanceof ServerPlayerEntity player) {
                com.windykindy49.dreamrift.plane.Anchor.set(player, pos);
            }
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (!world.isClient() && hand == Hand.MAIN_HAND && player instanceof ServerPlayerEntity sp) {
                com.windykindy49.dreamrift.plane.Anchor.use(sp, pos);
            }
            return ActionResult.success(world.isClient());
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            // a thread of light goes up from it, as from something that holds a thing in place
            for (int n = 0; n < 2; n++) {
                world.addParticle(ModParticles.DREAM_DUST, pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.2, pos.getY() + 1.0 + random.nextDouble() * 2.5, pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.2,
                    0.0, 0.03, 0.0);
            }
        }
    }

    /** One of the two gates of a run of rapids: the start, or the finish. Reading it tells the time to beat and one's own best. */
    public static class RapidsGate extends Block {
        public static final BooleanProperty FINISH = BooleanProperty.of("finish");
        private static final VoxelShape SHAPE = Block.createCuboidShape(5.0, 0.0, 5.0, 11.0, 16.0, 11.0);

        public RapidsGate(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(FINISH, false));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FINISH);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (!world.isClient() && hand == Hand.MAIN_HAND && player instanceof ServerPlayerEntity sp && Plane.is(world)) {
                Rapids.read(sp, pos);
            }
            return ActionResult.success(world.isClient());
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            world.addParticle(ModParticles.DREAM_DUST, pos.getX() + 0.5, pos.getY() + 1.2 + random.nextDouble() * 0.6, pos.getZ() + 0.5, 0.0, 0.02, 0.0);
        }
    }

    /** The chest at the foot of a run of rapids. It holds nothing of its own: it pays whoever has just run the course well. */
    public static class RapidsChest extends Block {
        private static final VoxelShape SHAPE = Block.createCuboidShape(1.0, 0.0, 1.0, 15.0, 13.0, 15.0);

        public RapidsChest(Settings settings) {
            super(settings);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (!world.isClient() && hand == Hand.MAIN_HAND && player instanceof ServerPlayerEntity sp && Plane.is(world)) {
                Rapids.open(sp, pos);
            }
            return ActionResult.success(world.isClient());
        }
    }

    /** The head of a memory fastener, left standing on an island of one's own dream: that place will not fade from it. Pulled out, the place is let go again. */
    public static class MemoryPin extends Block {
        private static final VoxelShape SHAPE = Block.createCuboidShape(6.0, 0.0, 6.0, 10.0, 11.0, 10.0);

        public MemoryPin(Settings settings) {
            super(settings);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public void onBreak(World world, BlockPos pos, BlockState state, PlayerEntity player) {
            super.onBreak(world, pos, state, player);
            if (!world.isClient() && player instanceof ServerPlayerEntity sp) {
                com.windykindy49.dreamrift.core.Onirite.unpin(sp, pos);
            }
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            if (random.nextInt(4) == 0) {
                world.addParticle(ModParticles.DREAM_DUST, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, 0.0, 0.015, 0.0);
            }
        }
    }
}
