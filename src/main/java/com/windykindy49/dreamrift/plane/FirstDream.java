package com.windykindy49.dreamrift.plane;

import com.windykindy49.dreamrift.block.FirstBlocks;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.FirstDreamer;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.entity.FirstDreamerEntity;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * The first dream: the island the story of the First Dreamer ends on. It lies far up, where the streams begin, off every stream:
 * he cut his own thread. On the bank across from it is the last pier, and on the pier a reading stand. Whoever has read all twelve
 * pages lays their book on the stand, and a bridge is woven to the island out of what they have read. Anyone else the island turns
 * back: it lets in only those who know whose it is.
 *
 * <p>There is one such island in a world. Where it lies is worked out from the world's number, like everything else on the plane.
 */
public final class FirstDream {
    /** How far the island reaches, how far it lies from the pier, how deep and wide the pier is, and how near the island one may come unread. */
    public static final int RADIUS = 8, GAP = 9, PIER = 3, VEIL = RADIUS + 4;
    /** How far from the middle of the plane it is looked for. */
    public static final int FAR = 7000;
    /** How many things the First Dreamer has to say; he says them in turn. */
    public static final int SAYS = 6;

    /** Where it all is: the middle of the island, the block of the pier one stands on before the bridge, and the way from the pier to the island. */
    public record Spot(BlockPos island, BlockPos pier, Direction out) {
        public boolean covers(int x, int z) {
            double dx = x - this.island.getX(), dz = z - this.island.getZ(), a = Math.atan2(dz, dx);
            double reach = RADIUS * (0.93 + 0.07 * Math.sin(a * 4.0 + (PlaneField.salt & 15)));
            return dx * dx + dz * dz <= reach * reach;
        }

        public int depth(int x, int z) {
            double dx = x - this.island.getX(), dz = z - this.island.getZ();
            double q = (dx * dx + dz * dz) / (double)(RADIUS * RADIUS);
            return q > 1.0 ? 1 : 1 + (int)Math.round((1.0 - q) * 6.0);
        }

        /** The block the reading stand is on. */
        public BlockPos stand() {
            return this.pier.offset(this.out.rotateYClockwise()).up();
        }

        /** The tree he sits under. */
        public BlockPos tree() {
            return this.island.offset(this.out, 3).up();
        }

        /** Where the First Dreamer sits: at the foot of the tree, his back to it, looking the way one comes. */
        public Vec3d seat() {
            return Vec3d.ofBottomCenter(this.tree().offset(this.out, -1));
        }

        public boolean near(double x, double z, double within) {
            double dx = x - (this.island.getX() + 0.5), dz = z - (this.island.getZ() + 0.5);
            return dx * dx + dz * dz <= within * within;
        }
    }

    private static volatile Spot SPOT;
    private static volatile long SPOT_FOR;
    private static volatile boolean SOUGHT;
    private static volatile List<Hidden.Put> PUTS;

    private FirstDream() {
    }

    /** Where the first dream lies in this world; null if nowhere could be found for it, which does not happen. */
    public static Spot spot() {
        if (!SOUGHT || SPOT_FOR != PlaneField.salt) {
            synchronized (FirstDream.class) {
                if (!SOUGHT || SPOT_FOR != PlaneField.salt) {
                    SPOT = think();
                    PUTS = null;
                    SPOT_FOR = PlaneField.salt;
                    SOUGHT = true;
                }
            }
        }
        return SPOT;
    }

    private static Spot think() {
        long h = PlaneField.hash(PlaneField.salt + 911, 3, 7);
        double turn = (h >>> 12 & 0xFFFF) / 65536.0 * Math.PI * 2.0;
        for (int n = 0; n < 4000; n++) {
            double a = turn + n * 0.0131, far = FAR + (n * 53) % 900;
            double[] c = PlaneField.centre(Math.cos(a) * far, Math.sin(a) * far);
            if (c == null) {
                continue;
            }
            int cx = MathHelper.floor(c[0]), cz = MathHelper.floor(c[1]);
            // the last pier stands on a stream that can be walked to: not on one that lies adrift
            if (PlaneField.adrift(cx, cz) || PlaneField.tearNear(cx, cz, PlaneField.FLAT_FROM_TEAR) != null) {
                continue;
            }
            for (Direction out : Direction.Type.HORIZONTAL) {
                // out of the stream, straight across its bank
                int steps = 0;
                while (steps < 7 && PlaneField.stream(cx + out.getOffsetX() * steps, cz + out.getOffsetZ() * steps)) {
                    steps++;
                }
                if (steps == 0 || steps >= 7) {
                    continue;
                }
                // the pier starts on the first block that is not stream and is PIER blocks deep; one stands on its last block, in the middle
                // the pier, the bridge and the island all lie at the one height: that of the plane where the pier stands
                int px = cx + out.getOffsetX() * (steps + PIER - 1), pz = cz + out.getOffsetZ() * (steps + PIER - 1);
                int level = PlaneField.relief ? (int)Math.round(PlaneField.lie(px + 0.5, pz + 0.5)) : PlaneField.LEVEL;
                BlockPos pier = new BlockPos(px, level, pz);
                BlockPos island = pier.offset(out, GAP + RADIUS);
                if (free(pier, island, out)) {
                    return new Spot(island, pier, out);
                }
            }
        }
        return null;
    }

    /** Nothing else may be where the pier, the bridge and the island are to be, nor near enough to step over from. */
    private static boolean free(BlockPos pier, BlockPos island, Direction out) {
        Direction side = out.rotateYClockwise();
        // the pier itself: its three rows across are off the stream, and the row before them is on it
        for (int back = 0; back < PIER; back++) {
            for (int across = -1; across <= 1; across++) {
                BlockPos p = pier.offset(out, -back).offset(side, across);
                if (PlaneField.stream(p.getX(), p.getZ())) {
                    return false;
                }
            }
        }
        BlockPos foot = pier.offset(out, -PIER);
        if (!PlaneField.stream(foot.getX(), foot.getZ())) {
            return false;
        }
        // from the end of the pier on, void: no stream within a long leap of the bridge or of the island
        int clear = RADIUS + 14;
        for (int dz = -clear; dz <= clear; dz++) {
            for (int dx = -clear; dx <= clear; dx++) {
                if (dx * dx + dz * dz <= clear * clear && PlaneField.stream(island.getX() + dx, island.getZ() + dz)) {
                    // the stream the pier stands on may come as near as the pier does, and no nearer
                    int along = (island.getX() + dx - pier.getX()) * out.getOffsetX() + (island.getZ() + dz - pier.getZ()) * out.getOffsetZ();
                    if (along > -PIER + 1) {
                        return false;
                    }
                }
            }
        }
        int reach = RADIUS + 40;
        return PlaneField.islands(island.getX() - reach, island.getZ() - reach, island.getX() + reach, island.getZ() + reach).isEmpty()
            && PlaneField.backwaterNear(island.getX(), island.getZ(), reach) == null && PlaneField.backwaterNear(pier.getX(), pier.getZ(), 12.0) == null;
    }

    /**
     * Whether the straight way from one spot to another comes within a margin of the island or of the pier. A whale does not swim
     * through the first dream.
     */
    public static boolean crosses(int ax, int az, int bx, int bz, double margin) {
        if (Math.hypot(ax, az) < FAR - 300 && Math.hypot(bx, bz) < FAR - 300) {
            return false;
        }
        Spot spot = spot();
        if (spot == null) {
            return false;
        }
        int steps = Math.max(1, Math.max(Math.abs(bx - ax), Math.abs(bz - az)));
        for (int n = 0; n <= steps; n++) {
            double x = ax + (bx - ax) * (double)n / steps + 0.5, z = az + (bz - az) * (double)n / steps + 0.5;
            if (spot.near(x, z, RADIUS + margin) || Math.hypot(x - (spot.pier().getX() + 0.5), z - (spot.pier().getZ() + 0.5)) <= PIER + margin) {
                return true;
            }
        }
        return false;
    }

    /** Everything of the first dream that the generator lays: the island, what stands on it, and the pier. */
    public static List<Hidden.Put> puts() {
        Spot spot = spot();
        if (spot == null) {
            return List.of();
        }
        List<Hidden.Put> puts = PUTS;
        if (puts == null) {
            puts = build(spot);
            PUTS = puts;
        }
        return puts;
    }

    /** The same, for one chunk. */
    public static List<Hidden.Put> blocks(int chunkX, int chunkZ) {
        // it lies far up: nearer the middle of the plane there is nothing to look for
        double far = Math.hypot((chunkX << 4) + 8.0, (chunkZ << 4) + 8.0);
        if (far < FAR - 80 || far > FAR + 1000) {
            return List.of();
        }
        Spot spot = spot();
        if (spot == null || Math.abs((chunkX << 4) + 8 - spot.island().getX()) > 64 || Math.abs((chunkZ << 4) + 8 - spot.island().getZ()) > 64) {
            return List.of();
        }
        List<Hidden.Put> out = new ArrayList<>();
        for (Hidden.Put p : puts()) {
            if (p.x() >> 4 == chunkX && p.z() >> 4 == chunkZ) {
                out.add(p);
            }
        }
        return out;
    }

    private static List<Hidden.Put> build(Spot spot) {
        List<Hidden.Put> puts = new ArrayList<>();
        int level = spot.pier().getY(), top = level + 1, ix = spot.island().getX(), iz = spot.island().getZ();
        Direction out = spot.out(), side = out.rotateYClockwise();
        BlockState stone = ModBlocks.DREAMSTONE.getDefaultState();
        // the pier: dreamstone off the bank, a mooring post with a lantern on either side, and the reading stand
        for (int back = 0; back < PIER; back++) {
            for (int across = -1; across <= 1; across++) {
                BlockPos p = spot.pier().offset(out, -back).offset(side, across);
                puts.add(new Hidden.Put(p.getX(), level, p.getZ(), back == 0 ? Blocks.SMOOTH_QUARTZ.getDefaultState() : stone));
                puts.add(new Hidden.Put(p.getX(), level - 1, p.getZ(), stone));
            }
        }
        for (int across = -1; across <= 1; across += 2) {
            BlockPos post = spot.pier().offset(out, -(PIER - 1)).offset(side, across * 2);
            if (!PlaneField.stream(post.getX(), post.getZ())) {
                puts.add(new Hidden.Put(post.getX(), level, post.getZ(), stone));
                puts.add(new Hidden.Put(post.getX(), top, post.getZ(), ModBlocks.SLEEP_LOG.getDefaultState()));
                puts.add(new Hidden.Put(post.getX(), top + 1, post.getZ(), ModBlocks.MOTH_LANTERN.getDefaultState()));
            }
        }
        BlockPos stand = spot.stand();
        puts.add(new Hidden.Put(stand.getX(), stand.getY(), stand.getZ(), ModBlocks.FIRST_LECTERN.getDefaultState().with(HorizontalFacingBlock.FACING, out.getOpposite())));
        // the island: pale stone, and in its middle what is left of a room: a floor, a stone bed, a headboard, one old tree
        for (int dz = -RADIUS - 1; dz <= RADIUS + 1; dz++) {
            for (int dx = -RADIUS - 1; dx <= RADIUS + 1; dx++) {
                int x = ix + dx, z = iz + dz;
                if (!spot.covers(x, z)) {
                    continue;
                }
                int depth = spot.depth(x, z);
                for (int d = 0; d < depth; d++) {
                    puts.add(new Hidden.Put(x, level - d, z, d == 2 && depth >= 5 ? Blocks.CALCITE.getDefaultState() : stone));
                }
                int far = Math.max(Math.abs(dx), Math.abs(dz));
                long h = PlaneField.hash(PlaneField.salt + 919, x, z);
                // under it: roots of stone, some tipped with a crystal, and cloud caught under the rim
                if ((h >>> 9 & 15) == 0 && depth >= 3) {
                    int more = 2 + (int)(h >>> 13 & 3);
                    for (int d = 0; d < more; d++) {
                        puts.add(new Hidden.Put(x, level - depth - d, z, stone));
                    }
                    if ((h >>> 15 & 1) == 0) {
                        puts.add(new Hidden.Put(x, level - depth - more, z, Blocks.AMETHYST_CLUSTER.getDefaultState().with(net.minecraft.state.property.Properties.FACING, Direction.DOWN)));
                    }
                } else if (depth <= 2 && (h >>> 9 & 3) != 0) {
                    puts.add(new Hidden.Put(x, level - depth, z, ModBlocks.CLOUD_WOOL.getDefaultState()));
                    if ((h >>> 11 & 3) == 0) {
                        puts.add(new Hidden.Put(x, level - depth - 1, z, ModBlocks.CLOUD_WOOL.getDefaultState()));
                    }
                }
                if (far <= 3) {
                    puts.add(new Hidden.Put(x, level, z, (far == 3 && (h & 3) == 0 ? Blocks.SPRUCE_PLANKS : Blocks.OAK_PLANKS).getDefaultState()));
                } else if ((h >>> 5 & 3) == 0) {
                    puts.add(new Hidden.Put(x, top, z, ModBlocks.SLEEP_GRASS.getDefaultState()));
                }
            }
        }
        // the bed lies across the way one comes by: it is the bed of the crypt, as he remembers it
        BlockPos bed = spot.island().up();
        puts.add(new Hidden.Put(bed.getX(), top, bed.getZ(), ModBlocks.STONE_BED.getDefaultState().with(HorizontalFacingBlock.FACING, side)));
        BlockPos foot = bed.offset(side);
        puts.add(new Hidden.Put(foot.getX(), top, foot.getZ(), ModBlocks.STONE_BED.getDefaultState().with(HorizontalFacingBlock.FACING, side.getOpposite())));
        BlockPos head = bed.offset(side, -1);
        puts.add(new Hidden.Put(head.getX(), top, head.getZ(), ModBlocks.DREAMER_HEADBOARD.getDefaultState()));
        for (int across = -1; across <= 1; across += 2) {
            BlockPos lamp = bed.offset(side, -1).offset(out, across * 2);
            puts.add(new Hidden.Put(lamp.getX(), top, lamp.getZ(), ModBlocks.MOTH_LANTERN.getDefaultState()));
        }
        // what stands about them: what is left of his room, and the tree that has grown over it. Drawn looking the way one comes.
        com.windykindy49.dreamrift.world.Build.Sketch room = Sights.firstIsle(PlaneField.salt + 929).turned(out);
        room.each((p, state) -> {
            int x = ix + p.getX(), z = iz + p.getZ();
            // nothing of it stands off the island; what is overhead needs no ground
            if (p.getY() > 2 || spot.covers(x, z)) {
                puts.add(new Hidden.Put(x, top + p.getY(), z, state));
            }
        });
        // and the gate of the pier, if there is room for both its posts
        Direction right = side.getOpposite();
        BlockPos east = spot.pier().offset(right, 2), west = spot.pier().offset(right, -2);
        if (!PlaneField.stream(east.getX(), east.getZ()) && !PlaneField.stream(west.getX(), west.getZ())
            && !PlaneField.stream(spot.pier().offset(right, 3).getX(), spot.pier().offset(right, 3).getZ()) && !PlaneField.stream(spot.pier().offset(right, -3).getX(), spot.pier().offset(right, -3).getZ())) {
            Sights.lastPier().turned(out).each((p, state) -> puts.add(new Hidden.Put(spot.pier().getX() + p.getX(), top + p.getY(), spot.pier().getZ() + p.getZ(), state)));
        }
        return puts;
    }

    // ------------------------------------------------------------------------------------------------ its life

    public static void init() {
        // the pier and the island lie level, and the stream by the pier with them
        PlaneField.FLATS.add((x0, z0, x1, z1, into) -> {
            if (Math.max(Math.max(Math.abs(x0), Math.abs(x1)), Math.max(Math.abs(z0), Math.abs(z1))) < FAR / 2) {
                return;
            }
            Spot spot = spot();
            if (spot != null && spot.island().getX() >= x0 - 64 && spot.island().getX() <= x1 + 64 && spot.island().getZ() >= z0 - 64 && spot.island().getZ() <= z1 + 64) {
                into.add(new PlaneField.Flat(spot.pier().getX() + 0.5, spot.pier().getZ() + 0.5, PIER + 2.0, spot.pier().getY()));
                into.add(new PlaneField.Flat(spot.island().getX() + 0.5, spot.island().getZ() + 0.5, RADIUS + 1.0, spot.pier().getY()));
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(FirstDream::tick);
        // the first dream is not one's own to take apart, and neither is the pier
        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, be) -> {
            if (!Plane.is(world) || player.isCreative()) {
                return true;
            }
            Spot spot = SOUGHT && SPOT_FOR == PlaneField.salt ? SPOT : null;
            if (spot == null || state.isOf(ModBlocks.MOON_BRIDGE)) {
                return true;
            }
            boolean pier = Math.abs(pos.getX() - spot.pier().getX()) <= PIER + 1 && Math.abs(pos.getZ() - spot.pier().getZ()) <= PIER + 1;
            return !pier && !spot.near(pos.getX() + 0.5, pos.getZ() + 0.5, RADIUS + 2.0);
        });
    }

    private static void tick(MinecraftServer server) {
        ServerWorld plane = Plane.world(server);
        if (plane == null || server.getTicks() % 5 != 0 || plane.getPlayers().isEmpty()) {
            return;
        }
        Spot spot = null;
        for (ServerPlayerEntity player : plane.getPlayers()) {
            // the place is only looked for once someone has come far enough up for it to matter
            if (player.getX() * player.getX() + player.getZ() * player.getZ() < (double)(FAR - 600) * (FAR - 600)) {
                continue;
            }
            spot = spot == null ? spot() : spot;
            if (spot == null) {
                return;
            }
            if (!spot.near(player.getX(), player.getZ(), 64.0)) {
                continue;
            }
            Dreamer d = DreamerState.of(player);
            if (spot.near(player.getX(), player.getZ(), VEIL) && !player.isCreative() && !player.isSpectator() && !FirstDreamer.whole(d)) {
                // not for one who has not read it through: they find themselves back on the pier
                BlockPos pier = spot.pier();
                player.teleport(plane, pier.getX() + 0.5, pier.getY() + 1.0, pier.getZ() + 0.5, player.getYaw(), player.getPitch());
                player.setVelocity(Vec3d.ZERO);
                player.velocityModified = true;
                player.sendMessage(Text.translatable("message.dreamrift.first.veil").formatted(Formatting.GRAY), true);
                player.playSound(ModSounds.VEIL_TURN, SoundCategory.AMBIENT, 0.9F, 1.0F);
                continue;
            }
            if (server.getTicks() % 20 == 0) {
                // the veil about the island shows faintly to whoever is near
                for (int n = 0; n < 10; n++) {
                    double a = player.getRandom().nextDouble() * Math.PI * 2.0;
                    plane.spawnParticles(player, ModParticles.DREAM_DUST, true, spot.island().getX() + 0.5 + Math.cos(a) * VEIL, spot.pier().getY() + 1.0 + player.getRandom().nextDouble() * 4.0,
                        spot.island().getZ() + 0.5 + Math.sin(a) * VEIL, 1, 0.1, 0.3, 0.1, 0.0);
                }
            }
        }
        if (spot != null && server.getTicks() % 40 == 0) {
            dreamer(plane, spot);
        }
    }

    /** The First Dreamer sits under his tree whenever anyone is near enough to see him. Returns him, or null while that part of the plane is not there. */
    public static FirstDreamerEntity dreamer(ServerWorld plane, Spot spot) {
        BlockPos bed = spot.island().up();
        if (!plane.isChunkLoaded(bed.getX() >> 4, bed.getZ() >> 4) || !plane.getBlockState(bed).isOf(ModBlocks.STONE_BED)) {
            return null;
        }
        Vec3d at = spot.seat();
        List<FirstDreamerEntity> there = plane.getEntitiesByClass(FirstDreamerEntity.class, new Box(at.x - 6.0, at.y - 2.0, at.z - 6.0, at.x + 6.0, at.y + 3.0, at.z + 6.0), e -> e.isAlive());
        for (int n = 1; n < there.size(); n++) {
            there.get(n).discard();
        }
        if (!there.isEmpty()) {
            return there.get(0);
        }
        FirstDreamerEntity dreamer = new FirstDreamerEntity(ModEntities.FIRST_DREAMER, plane);
        dreamer.refreshPositionAndAngles(at.x, at.y, at.z, spot.out().getOpposite().asRotation(), 0.0F);
        plane.spawnEntity(dreamer);
        return dreamer;
    }

    /** The reading stand on the pier is touched. One who has read the twelve pages lays their book on it, and the bridge is woven. Returns how many blocks of bridge were laid. */
    public static int read(ServerPlayerEntity player, BlockPos stand) {
        Spot spot = spot();
        if (spot == null || !(player.getWorld() instanceof ServerWorld plane) || !SleepManager.isDreaming(player)) {
            return 0;
        }
        Dreamer d = DreamerState.of(player);
        int have = com.windykindy49.dreamrift.item.StoryPageItem.read(d);
        if (have < FirstDreamer.PAGES) {
            player.sendMessage(Text.translatable(have == 0 ? "message.dreamrift.first.stand_blank" : "message.dreamrift.first.stand_short", have, FirstDreamer.PAGES).formatted(Formatting.GRAY), true);
            plane.playSound(null, stand, ModSounds.PAGE_TURN, SoundCategory.BLOCKS, 0.8F, 0.8F);
            return 0;
        }
        Sonnik.learn(player, "last_pier");
        PlanePlaces.pin(d, spot.pier().up(), "last_pier");
        int laid = 0;
        Direction side = spot.out().rotateYClockwise();
        for (int row = -1; row <= 0; row++) {
            for (int k = 1; k <= GAP + 4; k++) {
                BlockPos at = spot.pier().offset(spot.out(), k).offset(side, row);
                if (!plane.getBlockState(at).isAir()) {
                    if (plane.getBlockState(at).isOf(ModBlocks.MOON_BRIDGE)) {
                        continue;
                    }
                    break;
                }
                plane.setBlockState(at, ModBlocks.MOON_BRIDGE.getDefaultState(), 3);
                plane.spawnParticles(ModParticles.DREAM_DUST, at.getX() + 0.5, at.getY() + 1.1, at.getZ() + 0.5, 4, 0.3, 0.1, 0.3, 0.01);
                laid++;
            }
        }
        if (laid > 0) {
            plane.playSound(null, stand, ModSounds.FIRST_BRIDGE, SoundCategory.BLOCKS, 1.2F, 1.0F);
            player.sendMessage(Text.translatable("message.dreamrift.first.bridge").formatted(Formatting.LIGHT_PURPLE), true);
        } else {
            player.sendMessage(Text.translatable("message.dreamrift.first.bridge_stands").formatted(Formatting.GRAY), true);
        }
        return laid;
    }

    /** One speaks to the First Dreamer. He answers; and the first time, he gives away the first dream he ever carried out. */
    public static boolean touch(ServerPlayerEntity player, FirstDreamerEntity dreamer) {
        if (!SleepManager.isDreaming(player) || !(player.getWorld() instanceof ServerWorld plane)) {
            return false;
        }
        Dreamer d = DreamerState.of(player);
        int spoken = d.count("first_spoken");
        d.bump("first_spoken", 1);
        Sonnik.learn(player, "first_island");
        plane.playSound(null, dreamer.getBlockPos(), ModSounds.DREAMER_SPEAK, SoundCategory.NEUTRAL, 0.9F, 0.9F + player.getRandom().nextFloat() * 0.15F);
        player.sendMessage(Text.translatable("message.dreamrift.first.says." + (1 + spoken % SAYS)).formatted(Formatting.ITALIC, Formatting.LIGHT_PURPLE), true);
        if (d.memory.getLong("first_night") != d.sleepStart + 1) {
            d.memory.putLong("first_night", d.sleepStart + 1);
            d.bump("first_visits", 1);
        }
        if (d.known.add("first_dream_given")) {
            ItemStack gift = new ItemStack(ModItems.FIRST_DREAM);
            if (!player.getInventory().insertStack(gift)) {
                player.dropItem(gift, false);
            }
            plane.spawnParticles(ModParticles.DREAM_DUST, dreamer.getX(), dreamer.getY() + 0.8, dreamer.getZ(), 50, 0.4, 0.4, 0.4, 0.05);
            plane.playSound(null, dreamer.getBlockPos(), ModSounds.FIRST_GIFT, SoundCategory.NEUTRAL, 1.0F, 1.0F);
            player.sendMessage(Text.translatable("message.dreamrift.first.gift").formatted(Formatting.GOLD), false);
        }
        return true;
    }

    /** The first dream one was given, set down in one's own dream, is touched: once a sleep it dreams a little for its keeper. */
    public static int dreamFor(ServerPlayerEntity player) {
        Dreamer d = DreamerState.of(player);
        if (!com.windykindy49.dreamrift.core.Garden.inOwn(player, d)) {
            player.sendMessage(Text.translatable("message.dreamrift.first.keep_home").formatted(Formatting.GRAY), true);
            return 0;
        }
        if (d.memory.getLong("first_dream_sleep") == d.sleepStart + 1) {
            player.sendMessage(Text.translatable("message.dreamrift.first.keep_done").formatted(Formatting.GRAY), true);
            return 0;
        }
        d.memory.putLong("first_dream_sleep", d.sleepStart + 1);
        ItemStack dreams = new ItemStack(ModItems.DREAM, FirstBlocks.DREAMS);
        if (!player.getInventory().insertStack(dreams)) {
            player.dropItem(dreams, false);
        }
        player.playSound(ModSounds.FIRST_GIFT, SoundCategory.BLOCKS, 0.8F, 1.2F);
        player.sendMessage(Text.translatable("message.dreamrift.first.keep", FirstBlocks.DREAMS).formatted(Formatting.LIGHT_PURPLE), true);
        return FirstBlocks.DREAMS;
    }
}
