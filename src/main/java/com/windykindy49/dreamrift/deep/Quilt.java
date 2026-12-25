package com.windykindy49.dreamrift.deep;

import com.windykindy49.dreamrift.Dreamrift;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.BiomeTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.biome.source.util.MultiNoiseUtil;

/**
 * The quilt of the one who sleeps. It is knitted, and whoever looks at it long enough knows it: it is a map of the waking world about the bed of the one whose ocean this is, a stitch to every eight blocks,
 * and where that bed stands there is a small red house. Nothing is laid in the waking world for it: only its lie is asked for.
 */
public final class Quilt {
    /** How many blocks of the world go into one stitch; how far the map reaches from the middle of the face to either side, and where on the quilt the house is sewn. */
    public static final int SCALE = 8, HALF = 232, FROM = 60, DEEP = 176, HOME_V = 128;
    static final int GRASS = 0, WOOD = 1, DARK_WOOD = 2, TAIGA = 3, SNOW = 4, SAND = 5, SAVANNA = 6, BADLANDS = 7, SWAMP = 8, RIVER = 9, SEA = 10, DEEP_SEA = 11, ROCK = 12, BEACH = 13, FLOWERS = 14, HOUSE = 15;
    private static final int WIDE = HALF * 2 + 1;
    private static volatile MinecraftServer server;
    private static final String[] SMALL_HOUSE = {"..#..", ".###.", "#####", ".#.#.", ".###."};

    private Quilt() {
    }

    static int size() {
        return WIDE * DEEP;
    }

    static void begin(MinecraftServer s) {
        server = s;
    }

    /** Which patch is sewn here. */
    static int at(Ocean ocean, int u, int v) {
        int i = v - HOME_V + 2, j = u + 2;
        if (i >= 0 && i < 5 && j >= 0 && j < 5 && SMALL_HOUSE[i].charAt(j) == '#') {
            return HOUSE;
        }
        byte[] map = map(ocean);
        int row = v - FROM, col = u + HALF;
        return row < 0 || row >= DEEP || col < 0 || col >= WIDE ? GRASS : map[row * WIDE + col];
    }

    private static byte[] map(Ocean ocean) {
        byte[] map = ocean.quilt;
        if (map == null) {
            synchronized (ocean) {
                map = ocean.quilt;
                if (map == null) {
                    map = sew(ocean);
                    ocean.quilt = map;
                    Ocean.dirty();
                }
            }
        }
        return map;
    }

    private static byte[] sew(Ocean ocean) {
        byte[] map = new byte[WIDE * DEEP];
        ServerWorld world = server == null ? null : server.getOverworld();
        if (world == null) {
            return map;
        }
        BiomeSource source = world.getChunkManager().getChunkGenerator().getBiomeSource();
        MultiNoiseUtil.MultiNoiseSampler noise = world.getChunkManager().getNoiseConfig().getMultiNoiseSampler();
        BlockPos home = ocean.home == null ? world.getSpawnPos() : ocean.home;
        try {
            for (int row = 0; row < DEEP; row++) {
                for (int col = 0; col < WIDE; col++) {
                    int x = home.getX() + (col - HALF) * SCALE, z = home.getZ() + (row + FROM - HOME_V) * SCALE;
                    map[row * WIDE + col] = (byte)patch(source.getBiome(x >> 2, 17, z >> 2, noise));
                }
            }
        } catch (RuntimeException e) {
            Dreamrift.LOG.warn("The quilt of an ocean of deep sleep could not be sewn after the world: it stays plain", e);
        }
        return map;
    }

    /** What a sort of country looks like on it. */
    private static int patch(RegistryEntry<Biome> b) {
        String name = b.getKey().map(k -> k.getValue().getPath()).orElse("");
        if (b.isIn(BiomeTags.IS_DEEP_OCEAN)) {
            return DEEP_SEA;
        }
        if (b.isIn(BiomeTags.IS_OCEAN)) {
            return SEA;
        }
        if (b.isIn(BiomeTags.IS_RIVER)) {
            return RIVER;
        }
        if (b.isIn(BiomeTags.IS_BEACH)) {
            return BEACH;
        }
        if (name.contains("snow") || name.contains("frozen") || name.contains("ice") || name.contains("grove")) {
            return SNOW;
        }
        if (b.isIn(BiomeTags.IS_BADLANDS)) {
            return BADLANDS;
        }
        if (b.isIn(BiomeTags.IS_SAVANNA)) {
            return SAVANNA;
        }
        if (name.contains("desert") || name.contains("dune") || name.contains("sand")) {
            return SAND;
        }
        if (name.contains("swamp") || name.contains("marsh") || name.contains("bog")) {
            return SWAMP;
        }
        if (name.contains("flower") || name.contains("cherry") || name.contains("sunflower") || name.contains("lavender") || name.contains("mushroom")) {
            return FLOWERS;
        }
        if (name.contains("peak") || name.contains("stony") || name.contains("windswept") || name.contains("slope")) {
            return ROCK;
        }
        if (b.isIn(BiomeTags.IS_TAIGA)) {
            return TAIGA;
        }
        if (name.contains("dark_forest") || b.isIn(BiomeTags.IS_JUNGLE)) {
            return DARK_WOOD;
        }
        return b.isIn(BiomeTags.IS_FOREST) ? WOOD : GRASS;
    }
}
