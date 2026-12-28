package com.windykindy49.dreamrift.quiet;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.guard.Still;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.AreaEffectCloudEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.AbstractDecorationEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.decoration.DisplayEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.property.Properties;
import net.minecraft.state.property.Property;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * What can be changed on an island, and when. The place is as it is: nothing it is made of is ever broken there, and nothing is built. Before the first stroke of ten there is time to set down what one has brought to keep watch
 * with, guards, carpets and lamps, and to take it up again; in the quiet between two hours, guards only; and while they come, nothing. Doors open, lamps are put out and lit, keys are turned: what does that is the same thing
 * afterwards. And whatever the night itself does there is done.
 *
 * <p>Walls are nothing to those who come, so nobody is the worse for it.
 */
public final class Firm implements Still.Keeper {
    /** Nothing can be set now, or taken up; guards can; all three can. */
    public static final byte NOTHING = 0, GUARDS = 1, ALL = 2;
    /** What can be set on an island at all; and what of it is a guard, or something for one to stand in. */
    public static final TagKey<Block> SETS = TagKey.of(RegistryKeys.BLOCK, Dreamrift.id("quiet_sets")), POSTS = TagKey.of(RegistryKeys.BLOCK, Dreamrift.id("quiet_posts"));
    /** What a thing can do and be the same thing afterwards. */
    private static final Set<Property<?>> TURNS = Set.of(Properties.OPEN, Properties.POWERED, Properties.POWER, Properties.LIT, Properties.SIGNAL_FIRE, Properties.ENABLED, Properties.TRIGGERED, Properties.OCCUPIED,
        Properties.HAS_RECORD, Properties.HAS_BOOK, Properties.NOTE, Properties.INVERTED, Properties.COMPARATOR_MODE, Properties.DELAY, Properties.LOCKED, Properties.ATTACHED, Properties.DISARMED,
        Properties.SCULK_SENSOR_PHASE, Properties.SHRIEKING, Properties.TILT, Properties.HONEY_LEVEL, Properties.LEVEL_8);
    /** What time it is for this, as the server has told the game of whoever watches. */
    public static byte told;
    /** What this one sees of it when they strike something that does not give way: set by their game. */
    public static java.util.function.Consumer<BlockPos> shows = p -> { };
    /** (for checks: everything can be changed) */
    static boolean open;
    private static int own;

    private Firm() {
    }

    static void init() {
        Still.by(new Firm());
    }

    /** Something the night does there itself. (On the thread of the server.) */
    public static void own(Runnable what) {
        own++;
        try {
            what.run();
        } finally {
            own--;
        }
    }

    /** What can be set and taken up at this place now. */
    public static byte time(World world, double x) {
        if (world.isClient()) {
            return told;
        }
        Duty duty = Duty.at(world, x);
        return duty == null ? NOTHING : duty.time();
    }

    /** Whether what stands here has stood here from the first, and nobody has brought it along. */
    public static boolean first(World world, BlockPos pos) {
        Duty duty = Duty.at(world, pos.getX());
        BlockState is = world.getBlockState(pos);
        return duty != null && !is.isAir() && duty.island.state(pos).isOf(is.getBlock());
    }

    private static boolean may(BlockState what, byte time) {
        return time != NOTHING && what.isIn(time == ALL ? SETS : POSTS);
    }

    /** Whether something is still the thing it was, only turned, lit, or put out. */
    private static boolean turned(BlockState was, BlockState now) {
        if (Registries.BLOCK.getId(was.getBlock()).getNamespace().equals(Dreamrift.ID)) {
            return !was.contains(Properties.CANDLES) || was.get(Properties.CANDLES).equals(now.get(Properties.CANDLES));
        }
        for (Property<?> p : was.getProperties()) {
            if (!was.get(p).equals(now.get(p)) && !TURNS.contains(p)) {
                return false;
            }
        }
        return true;
    }

    /** Whether this may become that. Asked of everything that would change a block there, whoever or whatever it is. */
    public static boolean may(World world, BlockPos pos, BlockState was, BlockState now) {
        if (was == now || !world.isClient() && (own > 0 || open)) {
            return true;
        }
        if (was.isOf(now.getBlock()) && turned(was, now)) {
            return true;
        }
        byte time = time(world, pos.getX());
        boolean takes = may(was, time), sets = may(now, time);
        return takes && (now.isAir() || now.isOf(Blocks.WATER)) || sets && (takes || was.isAir() || was.isReplaceable());
    }

    // ------------------------------------------------------------------------------------------------ what whoever watches wants to do with their hands

    @Override
    public String keeps(World world, BlockPos pos, BlockState what, boolean set) {
        if (!QuietWorld.is(world) || !world.isClient() && open) {
            return null;
        }
        byte time = time(world, pos.getX());
        return (set ? time != NOTHING : may(what, time)) ? null : "";
    }

    @Override
    public String keeps(World world, BlockPos pos, BlockState what, boolean set, ItemStack with) {
        if (!QuietWorld.is(world) || !world.isClient() && open) {
            return null;
        }
        Block is = Block.getBlockFromItem(with.getItem());
        return is != Blocks.AIR && may(is.getDefaultState(), time(world, pos.getX())) ? null : "";
    }

    @Override
    public void refused(PlayerEntity player, World world, BlockPos pos, boolean set) {
        if (world.isClient() && !set && QuietWorld.is(world)) {
            shows.accept(pos);
        }
    }

    /** How far one blow gets with something there: all the way, or nowhere. */
    public static float blow(World world, BlockPos pos, BlockState what) {
        return may(what, time(world, pos.getX())) ? 1.0F : 0.0F;
    }

    /** Somebody takes something up: it goes straight into their pockets, with whatever it keeps. What is two blocks high is one thing, wherever one takes hold of it, and what it keeps is in its foot. */
    static void takes(ServerPlayerEntity player, BlockPos pos, BlockState state, BlockEntity keeps) {
        ServerWorld world = player.getServerWorld();
        if (state.contains(Properties.DOUBLE_BLOCK_HALF) && state.get(Properties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER && world.getBlockState(pos.down()).isOf(state.getBlock())) {
            takes(player, pos.down(), world.getBlockState(pos.down()), world.getBlockEntity(pos.down()));
            return;
        }
        List<ItemStack> all = Block.getDroppedStacks(state, world, pos, keeps, player, ItemStack.EMPTY);
        if (all.isEmpty() && state.getBlock().asItem() != net.minecraft.item.Items.AIR) {
            all = List.of(new ItemStack(state.getBlock()));
        }
        Duty duty = Duty.at(world, pos.getX());
        boolean guard = state.isIn(POSTS), home = duty != null && duty.island.state(pos).isOf(state.getBlock());
        state.getBlock().onBreak(world, pos, state, player);
        world.setBlockState(pos, state.getFluidState().isOf(Fluids.WATER) ? Blocks.WATER.getDefaultState() : Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL | Block.SKIP_DROPS);
        if (!player.getAbilities().creativeMode) {
            for (ItemStack s : all) {
                boolean post = s.isIn(QuietThings.GUARDS);
                int many = s.getCount();
                player.getInventory().insertStack(s);
                if (post && !home) {
                    // (the light that was in it is one's own again; in what stood there from the first there was none)
                    player.getInventory().insertStack(new ItemStack(QuietThings.MOONLIGHT, Math.min(64, Guards.PRICE * many)));
                }
            }
        }
        world.playSound(null, pos, guard ? QuietThings.LIT : QuietThings.PUFF, SoundCategory.BLOCKS, 0.6F, guard ? 0.8F : 1.1F);
        world.spawnParticles(guard ? QuietThings.MOON : QuietThings.FLUFF, pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5, 8, 0.25, 0.2, 0.25, 0.02);
    }

    /** Where something has been taken up that stood in the grass there is grass again. */
    static void gone(ServerWorld world, BlockPos pos, BlockState was) {
        Duty duty = Duty.at(world, pos.getX());
        BlockState grew = duty == null ? null : duty.island.state(pos);
        if (grew != null && !grew.isAir() && grew != was && !grew.isIn(SETS) && world.getBlockState(pos).isAir()) {
            own(() -> world.setBlockState(pos, grew, Block.NOTIFY_ALL));
        }
    }

    // ------------------------------------------------------------------------------------------------ and who can be there

    /** Whether something can come to be on an island: whoever watches, whoever is of the night, whoever stands guard, and what one throws. No carts, no boats, nothing that falls or goes off, no other beasts. */
    public static boolean lives(Entity e) {
        return own > 0 || open || e instanceof PlayerEntity || e.getType().isIn(QuietThings.GUARD_FOLK) || Registries.ENTITY_TYPE.getId(e.getType()).getNamespace().equals(Dreamrift.ID) || e instanceof ItemEntity
            || e instanceof ProjectileEntity && !(e instanceof FishingBobberEntity) || e instanceof AreaEffectCloudEntity || e instanceof DisplayEntity || e instanceof ArmorStandEntity && time(e.getWorld(), e.getX()) != NOTHING;
    }

    /** What hangs and stands in the rooms there, and is no more to be had than the walls. */
    static boolean hangs(Entity e) {
        return e instanceof AbstractDecorationEntity || e instanceof ArmorStandEntity && time(e.getWorld(), e.getX()) == NOTHING;
    }
}
