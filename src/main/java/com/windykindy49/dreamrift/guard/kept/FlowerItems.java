package com.windykindy49.dreamrift.guard.kept;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.guard.night.Grounds;
import com.windykindy49.dreamrift.registry.ModEffects;
import java.util.HashSet;
import java.util.Set;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.advancement.criterion.Criteria;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AliasedBlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsage;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.stat.Stats;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;

/** What one has of the flower: its seed, and what is in it. */
public final class FlowerItems {
    /** Under a full moon there is a seed in one tuft of grass out of so many; 0 and there never is. Moths know in which. */
    public static int SEED_ONE_IN = 240;
    /** For how many sleeps whoever has drunk a bottle of it has quiet dreams. */
    public static int QUIET = 5;
    private static final String CALM = "calm_sleeps", NOW = "calm_now";

    private FlowerItems() {
    }

    static void init() {
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, be) -> {
            if (world instanceof ServerWorld w && player instanceof ServerPlayerEntity p && !p.isCreative() && moonlit(w) && hides(w, pos, state)) {
                Dreamer d = DreamerState.peek(w.getServer(), p.getUuid());
                if (d != null && d.awakened) {
                    Found.of(w).add(root(pos, state));
                    Block.dropStack(w, pos, new ItemStack(KeptThings.SEED));
                    w.playSound(null, pos, KeptThings.FLOWER_PICKED, SoundCategory.BLOCKS, 0.7F, 1.2F);
                }
            }
        });
    }

    /** Whether it is such a night in this world as they are found in. */
    public static boolean moonlit(World world) {
        long tod = world.getTimeOfDay() % 24000L;
        return SEED_ONE_IN > 0 && world.getRegistryKey() == World.OVERWORLD && world.getMoonPhase() == 0 && tod >= 13000L && tod < 23000L;
    }

    /** Whether there is a seed in what grows here, on such a night. It is another tuft every month. */
    public static boolean hides(ServerWorld world, BlockPos pos, BlockState state) {
        if (!state.isIn(KeptThings.HIDES_SEED)) {
            return false;
        }
        BlockPos root = root(pos, state);
        long h = (root.asLong() ^ world.getSeed()) * 0x9E3779B97F4A7C15L + month(world) * 0x2545F4914F6CDD1DL;
        return Math.floorMod((h ^ h >>> 29) * 0xBF58476D1CE4E5B9L >>> 17, (long)SEED_ONE_IN) == 0L && !Found.of(world).has(root);
    }

    private static BlockPos root(BlockPos pos, BlockState state) {
        return state.contains(Properties.DOUBLE_BLOCK_HALF) && state.get(Properties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER ? pos.down() : pos;
    }

    private static long month(ServerWorld world) {
        return world.getTimeOfDay() / 192000L;
    }

    /** Where a seed has been found this month. Grass can be set there again, and there is nothing in it. */
    private static final class Found extends PersistentState {
        private final Set<Long> where = new HashSet<>();
        private long month;

        static Found of(ServerWorld w) {
            Found f = w.getPersistentStateManager().getOrCreate(Found::read, Found::new, "dreamrift_found_seeds");
            if (f.month != month(w)) {
                f.month = month(w);
                f.where.clear();
                f.markDirty();
            }
            return f;
        }

        private static Found read(NbtCompound n) {
            Found f = new Found();
            f.month = n.getLong("month");
            for (long at : n.getLongArray("where")) {
                f.where.add(at);
            }
            return f;
        }

        @Override
        public NbtCompound writeNbt(NbtCompound n) {
            n.putLong("month", this.month);
            n.putLongArray("where", this.where.stream().mapToLong(Long::longValue).toArray());
            return n;
        }

        boolean has(BlockPos root) {
            return this.where.contains(root.asLong());
        }

        void add(BlockPos root) {
            this.where.add(root.asLong());
            this.markDirty();
        }
    }

    /** Somebody falls asleep: whether this sleep is to be a quiet one. Each of them is one less; and a nightmare that was sent to them is gone with it. */
    public static boolean calms(Dreamer d) {
        int n = d.memory.getInt(CALM);
        if (n <= 0) {
            d.memory.remove(NOW);
            return false;
        }
        d.memory.putInt(CALM, n - 1);
        d.memory.putBoolean(NOW, true);
        d.badDream = false;
        return true;
    }

    /** Whether the sleep they are in is a quiet one: nobody comes into it unasked either. */
    public static boolean calm(Dreamer d) {
        return d.memory.getBoolean(NOW);
    }

    /** How many quiet sleeps they still have before them. */
    static int left(Dreamer d) {
        return d.memory.getInt(CALM);
    }

    static final class Seed extends AliasedBlockItem {
        Seed(Settings settings) {
            super(KeptThings.FLOWER, settings);
        }

        @Override
        public ActionResult place(ItemPlacementContext ctx) {
            if (ctx.canPlace() && this.getPlacementState(ctx) != null) {
                if (Grounds.refused(ctx.getWorld(), ctx.getBlockPos(), ctx.getPlayer())) {
                    return ActionResult.FAIL;
                }
                if (OneNightFlowerEntity.crowded(ctx.getWorld(), ctx.getBlockPos())) {
                    if (ctx.getPlayer() instanceof ServerPlayerEntity p) {
                        p.sendMessage(Text.translatable("message.dreamrift.one_night_flower.near"), true);
                        p.currentScreenHandler.syncState();
                    }
                    return ActionResult.FAIL;
                }
            }
            return super.place(ctx);
        }
    }

    /** Whoever drinks it sleeps quietly for some nights: no nightmare comes to them, and one that was sent is gone. */
    static final class Nectar extends Item {
        Nectar(Settings settings) {
            super(settings);
        }

        @Override
        public int getMaxUseTime(ItemStack stack) {
            return 40;
        }

        @Override
        public UseAction getUseAction(ItemStack stack) {
            return UseAction.DRINK;
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            return ItemUsage.consumeHeldItem(world, user, hand);
        }

        @Override
        public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
            if (!(user instanceof ServerPlayerEntity p)) {
                return stack;
            }
            Criteria.CONSUME_ITEM.trigger(p, stack);
            p.incrementStat(Stats.USED.getOrCreateStat(this));
            Dreamer d = DreamerState.of(p);
            d.memory.putInt(CALM, Math.max(d.memory.getInt(CALM), QUIET));
            d.badDream = false;
            p.removeStatusEffect(ModEffects.BAD_DREAM);
            if (!p.getAbilities().creativeMode) {
                stack.decrement(1);
                if (stack.isEmpty()) {
                    return new ItemStack(Items.GLASS_BOTTLE);
                }
                p.getInventory().offerOrDrop(new ItemStack(Items.GLASS_BOTTLE));
            }
            return stack;
        }
    }
}
