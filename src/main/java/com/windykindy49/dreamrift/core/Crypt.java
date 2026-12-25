package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.entity.SandmanEntity;
import com.windykindy49.dreamrift.item.MidnightItems;
import com.windykindy49.dreamrift.net.Net;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.structure.StructureStart;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.Structure;

/**
 * The Black Crypt and the way to it: the omen that shows where it lies, the dark that grows with every room, the lights that die in it,
 * the key in the dream of its guard, the third night candle in the dream of a villager, and the Sandman who sells another.
 */
public final class Crypt {
    public static final RegistryKey<Structure> STRUCTURE = RegistryKey.of(RegistryKeys.STRUCTURE, Dreamrift.id("black_crypt"));
    public static final TagKey<Structure> OMEN = TagKey.of(RegistryKeys.STRUCTURE, Dreamrift.id("omen/crypt"));
    public static final String CANDLE_TAKEN = "dreamrift.candle_taken";
    /** One night in this many the Sandman comes to a dreamer. */
    public static int sandmanOdds = 4;
    private static final Map<UUID, Integer> GLOOM = new HashMap<>();

    private Crypt() {
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(Crypt::tick);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            GLOOM.clear();
            TerrorFight.forgetAll();
        });
    }

    /** The crypt this spot is inside, or null. */
    public static BlockBox boxAt(ServerWorld world, BlockPos pos) {
        Structure s = world.getRegistryManager().get(RegistryKeys.STRUCTURE).get(STRUCTURE);
        StructureStart start = s == null ? null : Places.startAt(world, pos, s);
        return start == null ? null : Places.boxOf(start);
    }

    private static void tick(MinecraftServer server) {
        if (server.getTicks() % 20 == 0) {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                ServerWorld world = player.getServerWorld();
                BlockBox box = world.getRegistryKey() == World.OVERWORLD ? boxAt(world, player.getBlockPos()) : null;
                int gloom = 0;
                if (box != null) {
                    // the deeper, the darker: the stair, the room of the guard, and what lies behind the door
                    int depth = box.getMaxY() - 7 - player.getBlockY();
                    gloom = depth < 3 ? 0 : depth < 14 ? 1 : world.getBlockState(player.getBlockPos().down()).isOf(Blocks.POLISHED_BLACKSTONE_BRICKS) ? 3 : 2;
                    if (server.getTicks() % 40 == 0 && gloom > 0) {
                        snuff(world, player.getBlockPos(), 7);
                    }
                    if (gloom > 0) {
                        Sonnik.learn(player, "crypt");
                    }
                }
                if (com.windykindy49.dreamrift.bed.Badges.has(player, 5)) {
                    // whoever has watched five nights through sees half as much of it
                    gloom -= gloom / 2;
                }
                Integer was = GLOOM.put(player.getUuid(), gloom);
                if (was == null || was != gloom) {
                    Net.gloom(player, gloom);
                }
            }
            GLOOM.keySet().removeIf(id -> server.getPlayerManager().getPlayer(id) == null);
        }
        ServerWorld overworld = server.getOverworld();
        if (overworld.getTimeOfDay() % 24000L == 13600L) {
            for (ServerPlayerEntity player : overworld.getPlayers()) {
                if (SleepManager.isAwakened(player) && !player.isSpectator() && overworld.random.nextInt(Math.max(1, sandmanOdds)) == 0) {
                    sandman(overworld, player);
                }
            }
        }
    }

    /** The Sandman comes: somewhere near the player, on the ground under the sky. Returns him, or null if there was no room or he is already about. */
    public static SandmanEntity sandman(ServerWorld world, ServerPlayerEntity player) {
        if (!world.getEntitiesByClass(SandmanEntity.class, player.getBoundingBox().expand(96.0), e -> true).isEmpty()) {
            return null;
        }
        for (int tries = 0; tries < 12; tries++) {
            double a = world.random.nextDouble() * Math.PI * 2.0, r = 10.0 + world.random.nextDouble() * 8.0;
            int x = (int)Math.floor(player.getX() + Math.cos(a) * r), z = (int)Math.floor(player.getZ() + Math.sin(a) * r);
            BlockPos at = new BlockPos(x, world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z), z);
            if (Math.abs(at.getY() - player.getBlockY()) > 10 || !world.getBlockState(at.down()).isSolidBlock(world, at.down()) || !world.getFluidState(at).isEmpty()
                || !world.getBlockState(at).getCollisionShape(world, at).isEmpty() || !world.getBlockState(at.up()).getCollisionShape(world, at.up()).isEmpty()) {
                continue;
            }
            SandmanEntity s = ModEntities.SANDMAN.create(world);
            s.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, world.random.nextFloat() * 360.0F, 0.0F);
            world.spawnEntity(s);
            world.playSound(null, at, ModSounds.SANDMAN_AMBIENT, SoundCategory.NEUTRAL, 2.0F, 1.0F);
            world.spawnParticles(com.windykindy49.dreamrift.registry.ModParticles.SAND_CLOUD, s.getX(), s.getBodyY(0.5), s.getZ(), 30, 0.4, 0.8, 0.4, 0.02);
            player.sendMessage(Text.translatable("message.dreamrift.sandman.near"), true);
            return s;
        }
        return null;
    }

    private static boolean ownLight(BlockState state) {
        return state.isOf(ModBlocks.NIGHT_CANDLE) || state.isOf(ModBlocks.VIGIL_BRAZIER) || state.isOf(ModBlocks.BLACK_ALTAR) || state.isOf(Blocks.BLACK_CANDLE);
    }

    /** No light that is carried into the crypt lasts: torches drop from the walls, lanterns go dark and fall. Only its own braziers and black candles burn here. */
    public static int snuff(ServerWorld world, BlockPos around, int reach) {
        int n = 0;
        for (BlockPos p : BlockPos.iterate(around.add(-reach, -4, -reach), around.add(reach, 5, reach))) {
            BlockState state = world.getBlockState(p);
            if (state.getLuminance() > 0 && !ownLight(state) && state.getFluidState().isEmpty() && state.getHardness(world, p) >= 0.0F) {
                world.breakBlock(p, true);
                world.spawnParticles(ParticleTypes.SMOKE, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 6, 0.15, 0.15, 0.15, 0.01);
                n++;
            }
        }
        if (n > 0) {
            world.playSound(null, around, ModSounds.LIGHT_DIES, SoundCategory.BLOCKS, 0.8F, 1.2F);
        }
        return n;
    }

    // ------------------------------------------------------------------------------------------------ the omen

    /** Whether the crypt still calls this dreamer: one who is Lucid and has not yet beaten what sleeps in it. */
    public static boolean calls(ServerPlayerEntity player, Dreamer d) {
        return d.rank >= Dreamer.RANK_LUCID && d.count(MidnightItems.WINS) == 0;
    }

    /**
     * What an omen says of the crypt, or null if this omen is about something else. Only the Lucid are shown it. The first omen a Lucid
     * dreamer reads is always this one; after that, every other one, until the Terror is beaten.
     */
    public static Text omen(ServerPlayerEntity player, Dreamer d, ServerWorld world, BlockPos body) {
        if (!calls(player, d) || d.known.contains("omen.crypt") && world.random.nextBoolean()) {
            return null;
        }
        return tell(player, d, body, world.locateStructure(OMEN, body, 100, false));
    }

    /** The omen of a crypt that lies at {@code at}; null if there is none to tell of. */
    public static Text tell(ServerPlayerEntity player, Dreamer d, BlockPos body, BlockPos at) {
        if (at == null) {
            return null;
        }
        d.known.add("omen.crypt");
        Sonnik.learn(player, "crypt_omen");
        return Text.translatable("omen.dreamrift.crypt", Places.whereabouts(body, at));
    }

    // ------------------------------------------------------------------------------------------------ what lies in dreams

    /** What the way to the crypt puts into the dream of a creature: the key in the dream of the guard, a night candle in the dream of a villager. */
    static void furnish(DreamWorld.Plan plan, ServerPlayerEntity player, Dreamer d, BlockPos o, BlockPos far) {
        d.candle = null;
        if (d.hostType.equals("dreamrift:crypt_guard")) {
            lay(plan, far, new ItemStack(ModItems.CRYPT_KEY));
            player.sendMessage(Text.translatable("message.dreamrift.guard.dream"), false);
            return;
        }
        ServerWorld where = player.getServer().getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(d.bodyWorld)));
        Entity host = where == null || d.hostUuid == null ? null : where.getEntity(d.hostUuid);
        if (host instanceof VillagerEntity villager && d.rank >= Dreamer.RANK_LUCID && !villager.getCommandTags().contains(CANDLE_TAKEN) && !plan.spots.isEmpty()) {
            // not where the story of the villager has laid what it lost
            BlockPos at = null;
            for (BlockPos s : plan.spots) {
                if (s.getSquaredDistance(far) > 25.0 && s.getSquaredDistance(o) > 9.0 && (at == null || s.getSquaredDistance(o.add(o.getX() - far.getX(), 0, o.getZ() - far.getZ())) < at.getSquaredDistance(
                    o.add(o.getX() - far.getX(), 0, o.getZ() - far.getZ()))) && plan.world.getBlockState(s).isAir()) {
                    at = s;
                }
            }
            if (at != null) {
                d.candle = lay(plan, at, new ItemStack(ModItems.NIGHT_CANDLE)).getUuid();
                player.sendMessage(Text.translatable("message.dreamrift.candle.dream"), false);
            }
        }
    }

    private static ItemEntity lay(DreamWorld.Plan plan, BlockPos at, ItemStack stack) {
        ItemEntity item = new ItemEntity(plan.world, at.getX() + 0.5, at.getY() + 0.4, at.getZ() + 0.5, stack, 0.0, 0.0, 0.0);
        item.setNeverDespawn();
        item.setPickupDelay(10);
        item.setGlowing(true);
        plan.world.spawnEntity(item);
        return item;
    }

    /** The dreamer wakes: if the candle that lay in the villager's dream was taken, that villager has no other. */
    static void onWake(ServerPlayerEntity player, Dreamer d) {
        if (d.candle == null) {
            return;
        }
        MinecraftServer server = player.getServer();
        Entity lying = DreamWorld.world(server).getEntity(d.candle);
        d.candle = null;
        if (lying != null && lying.isAlive()) {
            return;
        }
        ServerWorld where = server.getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(d.bodyWorld)));
        Entity host = where == null || d.hostUuid == null ? null : where.getEntity(d.hostUuid);
        if (host instanceof VillagerEntity villager) {
            villager.addCommandTag(CANDLE_TAKEN);
            Sonnik.learn(player, "candles");
        }
    }
}
