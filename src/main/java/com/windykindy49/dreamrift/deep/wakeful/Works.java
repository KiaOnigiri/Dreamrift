package com.windykindy49.dreamrift.deep.wakeful;

import com.windykindy49.dreamrift.deep.wakeful.Wake.Kind;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CropBlock;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.block.NetherWartBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.LightType;
import net.minecraft.world.World;

/** What is dug, cut and tilled with a woken tool. */
public final class Works {
    /** Whoever is breaking something at this moment: what lies in a block is asked for before the breaking of it is over. */
    private static ServerPlayerEntity digs;
    private static final List<Tilled> TILLED = new ArrayList<>();

    private record Tilled(UUID who, ServerWorld world, BlockPos at, ItemStack with, boolean hoe) {
    }

    private Works() {
    }

    static void init() {
        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, entity) -> {
            digs = player instanceof ServerPlayerEntity p ? p : null;
            return true;
        });
        PlayerBlockBreakEvents.CANCELED.register((world, player, pos, state, entity) -> digs = null);
        // (what was in the block falls out of it only after this, so who has dug it is not forgotten before the tick is over)
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, entity) -> {
            if (player instanceof ServerPlayerEntity p && world instanceof ServerWorld server && !p.isCreative()) {
                broken(p, server, pos, state);
            }
        });
        // whether the ground has been turned is known a moment later
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            ItemStack held = player.getStackInHand(hand);
            if (player instanceof ServerPlayerEntity p && world instanceof ServerWorld server && Wake.awake(held)) {
                Kind kind = Kind.of(held);
                BlockState is = world.getBlockState(hit.getBlockPos());
                if (kind == Kind.HOE && !is.isOf(Blocks.FARMLAND) || kind == Kind.SHOVEL && !is.isOf(Blocks.DIRT_PATH)) {
                    TILLED.add(new Tilled(p.getUuid(), server, hit.getBlockPos().toImmutable(), held, kind == Kind.HOE));
                }
            }
            return ActionResult.PASS;
        });
    }

    static void leave() {
        digs = null;
        TILLED.clear();
    }

    static void tick(MinecraftServer server) {
        digs = null;
        if (TILLED.isEmpty()) {
            return;
        }
        List<Tilled> all = new ArrayList<>(TILLED);
        TILLED.clear();
        for (Tilled t : all) {
            ServerPlayerEntity p = server.getPlayerManager().getPlayer(t.who);
            if (p != null && t.world.getBlockState(t.at).isOf(t.hoe ? Blocks.FARMLAND : Blocks.DIRT_PATH)) {
                Things.lived(p, t.with, t.hoe ? "tilled" : "paths", 1, 50);
                Things.lived(p, t.with, "soaked", t.hoe && t.world.hasRain(t.at.up()) ? 1 : 0, 0);
                if (t.hoe && Wake.has(p, t.with, "downpour")) {
                    t.world.setBlockState(t.at, t.world.getBlockState(t.at).with(FarmlandBlock.MOISTURE, FarmlandBlock.MAX_MOISTURE), Block.NOTIFY_LISTENERS);
                }
            }
        }
    }

    // ---- how fast
    static boolean ore(BlockState s) {
        return s.isIn(BlockTags.COAL_ORES) || s.isIn(BlockTags.IRON_ORES) || s.isIn(BlockTags.COPPER_ORES) || s.isIn(BlockTags.GOLD_ORES) || s.isIn(BlockTags.REDSTONE_ORES) || s.isIn(BlockTags.EMERALD_ORES) || s.isIn(BlockTags.LAPIS_ORES)
            || s.isIn(BlockTags.DIAMOND_ORES) || s.isOf(Blocks.NETHER_QUARTZ_ORE) || s.isOf(Blocks.ANCIENT_DEBRIS) || Registries.BLOCK.getId(s.getBlock()).getPath().endsWith("_ore");
    }

    static boolean shore(BlockState s) {
        return s.isIn(BlockTags.SAND) || s.isOf(Blocks.GRAVEL) || s.isOf(Blocks.CLAY) || s.isOf(Blocks.MUD);
    }

    private static boolean dark(World world, BlockPos at) {
        return world.getLightLevel(LightType.BLOCK, at) == 0 && (!world.getDimension().hasSkyLight() || world.getLightLevel(LightType.SKY, at) == 0);
    }

    /** By how much faster this one breaks such a block with what is in the hand. Asked on both sides. */
    public static float faster(PlayerEntity player, BlockState state) {
        ItemStack tool = player.getMainHandStack();
        if (!Wake.awake(tool) || !tool.isSuitableFor(state) && tool.getMiningSpeedMultiplier(state) <= 1.0F) {
            return 1.0F;
        }
        float k = 1.0F;
        k += state.isIn(BlockTags.LOGS) && Wake.has(player, tool, "grove") ? Worth.GROVE / 100.0F : 0.0F;
        k += player.getY() < 0.0 && Wake.has(player, tool, "depth") ? Worth.DEPTH / 100.0F : 0.0F;
        k += (state.isOf(Blocks.OBSIDIAN) || state.isOf(Blocks.CRYING_OBSIDIAN)) && Wake.has(player, tool, "obsidian") ? Worth.OBSIDIAN / 100.0F : 0.0F;
        k += shore(state) && Wake.has(player, tool, "shore") ? Worth.SHORE / 100.0F : 0.0F;
        k += Wake.has(player, tool, "dark") && dark(player.getWorld(), player.getBlockPos().up()) ? Worth.DARK / 100.0F : 0.0F;
        return k;
    }

    // ---- what comes of it
    private static void broken(ServerPlayerEntity p, ServerWorld world, BlockPos pos, BlockState state) {
        ItemStack tool = p.getMainHandStack();
        Kind kind = Wake.awake(tool) ? Kind.of(tool) : null;
        if (kind == null) {
            return;
        }
        boolean dark = dark(world, p.getBlockPos().up());
        Named.broke(p, world, pos, state, tool, kind);
        switch (kind) {
            case PICKAXE -> {
                if (state.isIn(BlockTags.PICKAXE_MINEABLE)) {
                    boolean ore = ore(state), glass = state.isOf(Blocks.OBSIDIAN) || state.isOf(Blocks.CRYING_OBSIDIAN);
                    Things.lived(p, tool, "depth", pos.getY() < 0 ? 1 : 0, ore || glass ? 100 : 25);
                    Things.lived(p, tool, "ores", ore ? 1 : 0, 0);
                    Things.lived(p, tool, "obsidian", glass ? 1 : 0, 0);
                    Things.lived(p, tool, "dark", dark ? 1 : 0, 0);
                    Things.lived(p, tool, "lava", BlockPos.findClosest(pos, 3, 3, q -> world.getFluidState(q).isIn(FluidTags.LAVA)).isPresent() ? 1 : 0, 0);
                    if (state.isIn(BlockTags.DIAMOND_ORES)) {
                        Things.place(p, tool, "found");
                    }
                }
            }
            case SHOVEL -> {
                if (state.isIn(BlockTags.SHOVEL_MINEABLE)) {
                    Things.lived(p, tool, "dug", 1, 25);
                    Things.lived(p, tool, "shore", shore(state) ? 1 : 0, 0);
                    Things.lived(p, tool, "dark", dark ? 1 : 0, 0);
                    if (Wake.has(p, tool, "hoard") && world.getRandom().nextInt(Math.max(1, Worth.HOARD)) == 0) {
                        Block.dropStack(world, pos, find(world.getRandom()));
                        world.playSound(null, pos, com.windykindy49.dreamrift.deep.DeepSounds.PICK, net.minecraft.sound.SoundCategory.BLOCKS, 0.8F, 1.1F);
                    }
                }
            }
            case AXE -> {
                if (state.isIn(BlockTags.LOGS)) {
                    boolean foot = world.getBlockState(pos.down()).isIn(BlockTags.DIRT);
                    Things.lived(p, tool, "logs", 1, 40);
                    Things.lived(p, tool, "stumps", foot ? 1 : 0, 0);
                    if (foot && Wake.has(p, tool, "stump")) {
                        BlockState young = sapling(state);
                        if (young != null && world.getBlockState(pos).isAir() && young.canPlaceAt(world, pos)) {
                            world.setBlockState(pos, young);
                        }
                    }
                }
            }
            case HOE -> {
                BlockState again = ripe(state);
                if (again != null) {
                    Things.lived(p, tool, "harvest", 1, 40);
                    Named.reaped(p, world, pos, tool);
                    if (Wake.has(p, tool, "harvest") && world.getBlockState(pos).isAir() && again.canPlaceAt(world, pos)) {
                        world.setBlockState(pos, again);
                    }
                } else if (state.isIn(BlockTags.HOE_MINEABLE)) {
                    Things.lived(p, tool, null, 0, 15);
                }
            }
            default -> {
            }
        }
    }

    /** If this has been a ripe crop: what it is once it is sown again. */
    static BlockState ripe(BlockState s) {
        if (s.getBlock() instanceof CropBlock crop) {
            return crop.isMature(s) ? crop.withAge(0) : null;
        }
        return s.getBlock() instanceof NetherWartBlock && s.get(NetherWartBlock.AGE) >= 3 ? Blocks.NETHER_WART.getDefaultState() : null;
    }

    /** The sapling of the tree this trunk was: found by its name, so that the trees of other mods have theirs. */
    static BlockState sapling(BlockState log) {
        Identifier id = Registries.BLOCK.getId(log.getBlock());
        String wood = id.getPath().replace("stripped_", "").replaceAll("_(log|wood|stem|hyphae)$", "");
        for (String tail : wood.equals("mangrove") ? new String[]{"_propagule"} : new String[]{"_sapling", "_fungus"}) {
            Block b = Registries.BLOCK.getOrEmpty(new Identifier(id.getNamespace(), wood + tail)).orElse(null);
            if (b != null) {
                return b.getDefaultState();
            }
        }
        return null;
    }

    private static ItemStack find(Random random) {
        int n = random.nextInt(20);
        Item what = n < 6 ? Items.IRON_NUGGET : n < 11 ? Items.GOLD_NUGGET : n < 14 ? Items.BONE : n < 16 ? Items.LAPIS_LAZULI : n < 18 ? Items.AMETHYST_SHARD : n < 19 ? Items.EMERALD : Items.NAUTILUS_SHELL;
        return new ItemStack(what, n < 11 ? 2 + random.nextInt(4) : n < 18 ? 1 + random.nextInt(2) : 1);
    }

    /** How much more there is in an ore for whoever has dug so many of them; nothing if this one has not, or nobody digs. */
    public static int vein(ItemStack tool, int experience) {
        return digs != null && experience > 0 && Wake.has(digs, tool, "vein") ? Math.max(1, Math.round(experience * Worth.VEIN / 100.0F)) : 0;
    }

    /** Whether the field is safe under these feet. */
    public static boolean lightly(Entity who) {
        if (who instanceof PlayerEntity p) {
            for (int i = 0; i < 9; i++) {
                if (Wake.has(p, p.getInventory().getStack(i), "field")) {
                    return true;
                }
            }
            return Wake.has(p, p.getOffHandStack(), "field");
        }
        return false;
    }
}
