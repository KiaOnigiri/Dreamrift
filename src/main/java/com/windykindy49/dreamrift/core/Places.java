package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.entity.DreamMothEntity;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.structure.StructureStart;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.Structure;

/**
 * The special places of the waking world. They are not dungeons: no enemies, no chests. A place can do something of its own, and it is used on the spot.
 * To a player without devices a glade is only a glade.
 */
public final class Places {
    public static final RegistryKey<Structure> MOON_GLADE = RegistryKey.of(RegistryKeys.STRUCTURE, Dreamrift.id("moon_glade"));
    public static final RegistryKey<Structure> SLEEPY_WELL = RegistryKey.of(RegistryKeys.STRUCTURE, Dreamrift.id("sleepy_well"));
    public static final RegistryKey<Structure> DREAMERS_CIRCLE = RegistryKey.of(RegistryKeys.STRUCTURE, Dreamrift.id("dreamers_circle"));
    public static final RegistryKey<Structure> THIN_PLACE = RegistryKey.of(RegistryKeys.STRUCTURE, Dreamrift.id("thin_place"));

    private Places() {
    }

    /** Whether {@code pos} lies inside a structure of this kind. */
    public static boolean inside(World world, BlockPos pos, RegistryKey<Structure> key) {
        if (!(world instanceof ServerWorld sw)) {
            return false;
        }
        Structure structure = sw.getRegistryManager().get(RegistryKeys.STRUCTURE).get(key);
        if (structure == null) {
            return false;
        }
        return startAt(sw, pos, structure) != null;
    }

    /**
     * The structure of this kind that {@code pos} lies in, or null. It is asked of the pieces and not of the whole: a piece knows where it
     * really stands, while the box of the whole is reckoned before the pieces settle onto the ground.
     */
    public static StructureStart startAt(ServerWorld world, BlockPos pos, Structure structure) {
        for (StructureStart start : world.getStructureAccessor().getStructureStarts(net.minecraft.util.math.ChunkSectionPos.from(pos), structure)) {
            for (net.minecraft.structure.StructurePiece piece : start.getChildren()) {
                // the band of small things about a place is not the place
                if (piece instanceof com.windykindy49.dreamrift.world.BuiltStructure.Around) {
                    continue;
                }
                net.minecraft.util.math.BlockBox b = piece.getBoundingBox();
                if (pos.getX() >= b.getMinX() - 1 && pos.getX() <= b.getMaxX() + 1 && pos.getZ() >= b.getMinZ() - 1 && pos.getZ() <= b.getMaxZ() + 1
                    && pos.getY() >= b.getMinY() - 6 && pos.getY() <= b.getMaxY() + 4) {
                    return start;
                }
            }
        }
        return null;
    }

    /** The box that really holds a structure: the pieces as they stand. */
    public static net.minecraft.util.math.BlockBox boxOf(StructureStart start) {
        net.minecraft.util.math.BlockBox box = null;
        for (net.minecraft.structure.StructurePiece piece : start.getChildren()) {
            if (piece instanceof com.windykindy49.dreamrift.world.BuiltStructure.Around) {
                continue;
            }
            box = box == null ? new net.minecraft.util.math.BlockBox(piece.getBoundingBox().getMinX(), piece.getBoundingBox().getMinY(), piece.getBoundingBox().getMinZ(),
                piece.getBoundingBox().getMaxX(), piece.getBoundingBox().getMaxY(), piece.getBoundingBox().getMaxZ()) : box.encompass(piece.getBoundingBox());
        }
        return box == null ? start.getBoundingBox() : box;
    }

    public static boolean inGlade(World world, BlockPos pos) {
        return inside(world, pos, MOON_GLADE);
    }

    public static boolean inCircle(World world, BlockPos pos) {
        return inside(world, pos, DREAMERS_CIRCLE);
    }

    public static boolean inThinPlace(World world, BlockPos pos) {
        return inside(world, pos, THIN_PLACE);
    }

    private static String compass(double dx, double dz) {
        double a = Math.toDegrees(Math.atan2(-dx, dz));
        String[] names = {"south", "south_west", "west", "north_west", "north", "north_east", "east", "south_east"};
        return names[(int)Math.floor(((a + 360.0 + 22.5) % 360.0) / 45.0)];
    }

    /** "to the north-east, some 300 blocks away": where something lies from where one stands. */
    public static Text whereabouts(BlockPos from, BlockPos to) {
        int dist = (int)Math.sqrt(from.getSquaredDistance(to.getX(), from.getY(), to.getZ()));
        return Text.translatable("message.dreamrift.whereabouts", Text.translatable("compass.dreamrift." + compass(to.getX() - from.getX(), to.getZ() - from.getZ())), Math.max(10, dist / 10 * 10));
    }

    public static void init() {
        // the water of a sleepy well is moon water at night, with no basin
        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack held = player.getStackInHand(hand);
            if (world.isClient() || !(held.isOf(Items.GLASS_BOTTLE) || held.isIn(com.windykindy49.dreamrift.registry.ModTags.DREAMS)) || world.isDay()) {
                return TypedActionResult.pass(held);
            }
            BlockHitResult hit = raycastWater(world, player);
            if (hit.getType() != HitResult.Type.BLOCK || !world.getFluidState(hit.getBlockPos()).isIn(net.minecraft.registry.tag.FluidTags.WATER) || !inside(world, hit.getBlockPos(), SLEEPY_WELL)) {
                return TypedActionResult.pass(held);
            }
            ServerPlayerEntity sp = (ServerPlayerEntity)player;
            if (!SleepManager.isAwakened(sp)) {
                return TypedActionResult.pass(held);
            }
            ServerWorld sw = (ServerWorld)world;
            if (held.isOf(Items.GLASS_BOTTLE)) {
                if (!player.getAbilities().creativeMode) {
                    held.decrement(1);
                }
                ItemStack water = new ItemStack(ModItems.MOON_WATER);
                if (!player.getInventory().insertStack(water)) {
                    player.dropItem(water, false);
                }
                world.playSound(null, player.getBlockPos(), SoundEvents.ITEM_BOTTLE_FILL, SoundCategory.PLAYERS, 1.0F, 1.2F);
                Sonnik.learn(sp, "places");
                return TypedActionResult.success(held);
            }
            // pollen thrown into the well: a whisper names the side where the nearest place of dreams lies
            BlockPos place = sw.locateStructure(Interpreter.ON_DREAM_MAPS, player.getBlockPos().add(64, 0, 64), 100, false);
            BlockPos other = sw.locateStructure(Interpreter.ON_DREAM_MAPS, player.getBlockPos().add(-64, 0, -64), 100, false);
            BlockPos here = hit.getBlockPos();
            BlockPos best = null;
            for (BlockPos c : new BlockPos[]{place, other}) {
                if (c != null && c.getSquaredDistance(here.getX(), c.getY(), here.getZ()) > 48.0 * 48.0
                    && (best == null || c.getSquaredDistance(here.getX(), c.getY(), here.getZ()) < best.getSquaredDistance(here.getX(), best.getY(), here.getZ()))) {
                    best = c;
                }
            }
            if (!player.getAbilities().creativeMode) {
                held.decrement(1);
            }
            sw.spawnParticles(ModParticles.DREAM_DUST, here.getX() + 0.5, here.getY() + 1.0, here.getZ() + 0.5, 24, 0.4, 0.5, 0.4, 0.02);
            world.playSound(null, here, com.windykindy49.dreamrift.registry.ModSounds.NIGHTMARE_FADE, SoundCategory.BLOCKS, 0.8F, 1.3F);
            sp.sendMessage(best == null ? Text.translatable("message.dreamrift.well.silent").formatted(Formatting.GRAY)
                : Text.translatable("message.dreamrift.well.whisper", whereabouts(here, best)).formatted(Formatting.LIGHT_PURPLE), false);
            Sonnik.learn(sp, "places");
            return TypedActionResult.success(held);
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 40 != 0) {
                return;
            }
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                ServerWorld world = player.getServerWorld();
                if (DreamWorld.isDreamWorld(world) || world.isDay() || !world.getDimension().hasSkyLight() || !SleepManager.isAwakened(player)) {
                    continue;
                }
                BlockPos at = player.getBlockPos();
                // over a thin place the air trembles at night, and the streams of the plane show through
                BlockPos thin = nearest(world, at, THIN_PLACE);
                if (thin != null) {
                    for (int i = 0; i < 24; i++) {
                        world.spawnParticles(player, ModParticles.EDGE_SHARD, false, thin.getX() + (world.random.nextDouble() - 0.5) * 6.0, thin.getY() + 0.5 + world.random.nextDouble() * 5.0,
                            thin.getZ() + (world.random.nextDouble() - 0.5) * 6.0, 1, 0.0, 0.0, 0.0, 0.0);
                    }
                    world.spawnParticles(player, ModParticles.DREAM_DUST, false, thin.getX(), thin.getY() + 6.0, thin.getZ(), 6, 3.0, 0.3, 3.0, 0.0);
                    Sonnik.learn(player, "places");
                }
                // on a moon glade the moths keep the whole night
                BlockPos glade = nearest(world, at, MOON_GLADE);
                if (glade != null) {
                    Sonnik.learn(player, "places");
                    if (server.getTicks() % 200 == 0 && world.getEntitiesByClass(DreamMothEntity.class, new Box(glade).expand(10.0), e -> true).size() < 6) {
                        DreamMothEntity moth = ModEntities.DREAM_MOTH.create(world);
                        if (moth != null) {
                            moth.refreshPositionAndAngles(glade.getX() + (world.random.nextDouble() - 0.5) * 8.0, glade.getY() + 1.5 + world.random.nextDouble() * 2.0,
                                glade.getZ() + (world.random.nextDouble() - 0.5) * 8.0, world.random.nextFloat() * 360.0F, 0.0F);
                            world.spawnEntity(moth);
                        }
                    }
                }
                if (nearest(world, at, SLEEPY_WELL) != null || nearest(world, at, DREAMERS_CIRCLE) != null) {
                    Sonnik.learn(player, "places");
                }
            }
        });
    }

    /** The middle of a structure of this kind that the player stands in or right by, or null. */
    public static BlockPos nearest(ServerWorld world, BlockPos at, RegistryKey<Structure> key) {
        Structure structure = world.getRegistryManager().get(RegistryKeys.STRUCTURE).get(key);
        if (structure == null) {
            return null;
        }
        for (BlockPos p : new BlockPos[]{at, at.add(8, 0, 0), at.add(-8, 0, 0), at.add(0, 0, 8), at.add(0, 0, -8)}) {
            StructureStart start = startAt(world, p, structure);
            if (start != null) {
                net.minecraft.util.math.BlockBox box = boxOf(start);
                return new BlockPos(box.getCenter().getX(), box.getMinY() + 1, box.getCenter().getZ());
            }
        }
        return null;
    }

    private static BlockHitResult raycastWater(World world, PlayerEntity player) {
        net.minecraft.util.math.Vec3d from = player.getEyePos();
        net.minecraft.util.math.Vec3d to = from.add(player.getRotationVec(1.0F).multiply(5.0));
        return world.raycast(new RaycastContext(from, to, RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.SOURCE_ONLY, player));
    }
}
