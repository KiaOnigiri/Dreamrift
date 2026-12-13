package com.windykindy49.dreamrift.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.block.StoneBedBlock;
import com.windykindy49.dreamrift.entity.SleepwalkerEntity;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEntities;
import java.util.Optional;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LanternBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.enums.SlabType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.structure.ShiftableStructurePiece;
import net.minecraft.structure.StructureContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.structure.Structure;
import net.minecraft.world.gen.structure.StructureType;

/**
 * The structures of the mod that are laid block by block: the special places of the waking world and the abode of sleepwalkers.
 * One type serves them all; which one a given structure is, its own file says.
 */
public class BuiltStructure extends Structure {
    public static final Codec<BuiltStructure> CODEC = RecordCodecBuilder.create(i -> i.group(configCodecBuilder(i), Codec.STRING.fieldOf("kind").forGetter(s -> s.kind))
        .apply(i, BuiltStructure::new));
    public static final Identifier ABODE_LOOT = Dreamrift.id("chests/abode");
    private final String kind;

    public BuiltStructure(Structure.Config config, String kind) {
        super(config);
        this.kind = kind;
    }

    @Override
    public Optional<Structure.StructurePosition> getStructurePosition(Structure.Context context) {
        Piece piece = new Piece(this.kind, context.random(), context.chunkPos().getStartX(), context.chunkPos().getStartZ());
        if (this.kind.equals("black_crypt")) {
            // the house over the stair is not built in water, nor on the side of a cliff: there the crypt is simply not
            BlockPos house = piece.houseAt();
            int low = Integer.MAX_VALUE, high = Integer.MIN_VALUE;
            for (int[] d : new int[][]{{0, 0}, {-5, -5}, {5, -5}, {-5, 5}, {5, 5}}) {
                int surface = context.chunkGenerator().getHeight(house.getX() + d[0], house.getZ() + d[1], Heightmap.Type.WORLD_SURFACE_WG, context.world(), context.noiseConfig());
                int floor = context.chunkGenerator().getHeight(house.getX() + d[0], house.getZ() + d[1], Heightmap.Type.OCEAN_FLOOR_WG, context.world(), context.noiseConfig());
                if (surface != floor) {
                    return Optional.empty();
                }
                low = Math.min(low, surface);
                high = Math.max(high, surface);
            }
            if (high - low > 5 || low - 30 < context.world().getBottomY()) {
                return Optional.empty();
            }
        }
        return getStructurePosition(context, Heightmap.Type.WORLD_SURFACE_WG, collector -> {
            collector.addPiece(piece);
            // and what lies about it, on the ground round the place; the crypt is all under the ground and has nothing about it
            if (!this.kind.equals("black_crypt")) {
                collector.addPiece(new Around(this.kind, piece.getBoundingBox(), this.kind.equals("abode") ? 6 : 5));
            }
        });
    }

    @Override
    public StructureType<?> getType() {
        return ModWorldgen.BUILT;
    }

    private static int[] size(String kind) {
        return switch (kind) {
            case "moon_glade" -> new int[]{13, 5, 13};
            case "sleepy_well" -> new int[]{7, 8, 7};
            case "dreamers_circle" -> new int[]{15, 8, 15};
            case "thin_place" -> new int[]{9, 8, 9};
            case "abode" -> new int[]{31, 14, 25};
            case "black_crypt" -> new int[]{31, 40, 66};
            default -> new int[]{5, 5, 5};
        };
    }

    /**
     * What lies about a place: small things on the ground round it, a band of a few blocks on every side. Each lies on a spot of
     * its own, on the ground as it is there, so the band needs no levelling and nothing of it hangs or is buried. It is a piece of
     * its own and not part of the place: whoever stands in the band is not yet at the place.
     */
    public static class Around extends net.minecraft.structure.StructurePiece {
        private final String kind;
        private final int margin;

        public Around(String kind, BlockBox place, int margin) {
            super(ModWorldgen.AROUND_PIECE, 0, new BlockBox(place.getMinX() - margin, place.getMinY(), place.getMinZ() - margin, place.getMaxX() + margin, place.getMaxY(), place.getMaxZ() + margin));
            this.kind = kind;
            this.margin = margin;
        }

        public Around(NbtCompound nbt) {
            super(ModWorldgen.AROUND_PIECE, nbt);
            this.kind = nbt.getString("Kind");
            this.margin = nbt.getInt("Margin");
        }

        @Override
        protected void writeNbt(StructureContext context, NbtCompound nbt) {
            nbt.putString("Kind", this.kind);
            nbt.putInt("Margin", this.margin);
        }

        /** The things of this band, the same in every chunk that lays a part of it. */
        public java.util.List<Waking.Lies> things() {
            return Waking.around(this.kind, net.minecraft.util.math.MathHelper.hashCode(this.boundingBox.getMinX(), this.kind.hashCode(), this.boundingBox.getMinZ()),
                this.boundingBox.getBlockCountX(), this.boundingBox.getBlockCountZ(), this.margin);
        }

        @Override
        public void generate(StructureWorldAccess world, StructureAccessor accessor, ChunkGenerator generator, Random random, BlockBox box, ChunkPos chunkPos, BlockPos pivot) {
            for (Waking.Lies thing : this.things()) {
                int x = this.boundingBox.getMinX() + thing.x(), z = this.boundingBox.getMinZ() + thing.z();
                if (x < box.getMinX() || x > box.getMaxX() || z < box.getMinZ() || z > box.getMaxZ()) {
                    continue;
                }
                // it stands on the ground as the ground is: on something whole and firm, in the open air, not under water; what grows wants earth
                BlockPos at = new BlockPos(x, world.getTopY(Heightmap.Type.OCEAN_FLOOR_WG, x, z), z);
                BlockState ground = world.getBlockState(at.down());
                boolean room = at.getY() + thing.column().length < world.getTopY();
                for (int k = 0; k < thing.column().length && room; k++) {
                    BlockState there = world.getBlockState(at.up(k));
                    room = there.getFluidState().isEmpty() && (there.isAir() || there.isReplaceable());
                }
                if (!room || !ground.isOpaqueFullCube(world, at.down()) || ground.isIn(net.minecraft.registry.tag.BlockTags.LEAVES) || ground.isIn(net.minecraft.registry.tag.BlockTags.LOGS)
                    || thing.rooted() && !ground.isIn(net.minecraft.registry.tag.BlockTags.DIRT)) {
                    continue;
                }
                for (int k = 0; k < thing.column().length; k++) {
                    world.setBlockState(at.up(k), thing.column()[k], 2);
                }
            }
        }
    }

    public static class Piece extends ShiftableStructurePiece {
        private final String kind;
        private boolean chest;
        private boolean guard;
        private boolean settled;

        public Piece(String kind, Random random, int x, int z) {
            super(ModWorldgen.BUILT_PIECE, x, 64, z, size(kind)[0], size(kind)[1], size(kind)[2], getRandomHorizontalDirection(random));
            this.kind = kind;
        }

        public Piece(NbtCompound nbt) {
            super(ModWorldgen.BUILT_PIECE, nbt);
            this.kind = nbt.getString("Kind");
            this.chest = nbt.getBoolean("Chest");
            this.guard = nbt.getBoolean("Guard");
            this.settled = nbt.getBoolean("Settled");
        }

        @Override
        protected void writeNbt(StructureContext context, NbtCompound nbt) {
            super.writeNbt(context, nbt);
            nbt.putString("Kind", this.kind);
            nbt.putBoolean("Chest", this.chest);
            nbt.putBoolean("Guard", this.guard);
            nbt.putBoolean("Settled", this.settled);
        }

        /** Where the middle of the house of the crypt will stand, whichever way the crypt is turned. */
        public BlockPos houseAt() {
            return this.offsetPos(15, 0, 4);
        }

        @Override
        protected boolean adjustToAverageHeight(net.minecraft.world.WorldAccess world, BlockBox boundingBox, int deltaY) {
            if (!this.kind.equals("black_crypt")) {
                return super.adjustToAverageHeight(world, boundingBox, deltaY);
            }
            // the crypt is set by the ground under its house, not by whatever part of it a chunk happens to hold: it is long, and the land over its far end may lie higher or lower
            if (this.settled) {
                return true;
            }
            BlockPos house = this.houseAt();
            int ground = world.getTopY(Heightmap.Type.OCEAN_FLOOR, house.getX(), house.getZ());
            this.boundingBox.move(0, ground - this.boundingBox.getMinY() + deltaY, 0);
            this.settled = true;
            return true;
        }

        private static BlockState brick(Random random) {
            int k = random.nextInt(10);
            return (k < 5 ? Blocks.STONE_BRICKS : k < 8 ? Blocks.MOSSY_STONE_BRICKS : Blocks.CRACKED_STONE_BRICKS).getDefaultState();
        }

        private static BlockState cobble(Random random) {
            return (random.nextInt(3) == 0 ? Blocks.MOSSY_COBBLESTONE : Blocks.COBBLESTONE).getDefaultState();
        }

        private void set(StructureWorldAccess world, BlockBox box, int x, int y, int z, BlockState state) {
            this.addBlock(world, state, x, y, z, box);
        }

        /** A number of this piece's own, the same in every chunk that lays a part of it: what is drawn from it is drawn alike each time. */
        private long seed() {
            return net.minecraft.util.math.MathHelper.hashCode(this.boundingBox.getMinX(), this.kind.hashCode(), this.boundingBox.getMinZ());
        }

        /**
         * Sets a drawing down in the measure of the piece: under every block of its ground the earth is made up, over it the air is
         * cleared as high as the place stands, and then the drawing itself is laid.
         */
        private void lay(StructureWorldAccess world, BlockBox box, Build.Sketch sketch, BlockState under, int clear) {
            sketch.each((p, state) -> {
                if (p.getY() == 0) {
                    this.fillDownwards(world, under, p.getX(), -1, p.getZ(), box);
                    this.air(world, box, p.getX(), 1, clear, p.getZ());
                }
            });
            sketch.each((p, state) -> this.set(world, box, p.getX(), p.getY(), p.getZ(), state));
        }

        private void air(StructureWorldAccess world, BlockBox box, int x, int y0, int y1, int z) {
            for (int y = y0; y <= y1; y++) {
                this.addBlock(world, Blocks.AIR.getDefaultState(), x, y, z, box);
            }
        }

        @Override
        public void generate(StructureWorldAccess world, StructureAccessor accessor, ChunkGenerator generator, Random random, BlockBox box, ChunkPos chunkPos, BlockPos pivot) {
            if (this.kind.equals("black_crypt")) {
                // the crypt goes deep: where the world has no depth for it, there is no crypt
                if (!this.adjustToAverageHeight(world, box, -1 - CRYPT_GROUND) || this.boundingBox.getMinY() < world.getBottomY() + 2) {
                    return;
                }
                this.crypt(world, random, box);
                return;
            }
            if (!this.adjustToAverageHeight(world, box, -1)) {
                return;
            }
            switch (this.kind) {
                case "moon_glade" -> this.glade(world, random, box);
                case "sleepy_well" -> this.well(world, random, box);
                case "dreamers_circle" -> this.circle(world, random, box);
                case "thin_place" -> this.thin(world, random, box);
                case "abode" -> this.abode(world, random, box);
                default -> {
                }
            }
        }

        // ------------------------------------------------------------------------------------------------ the Black Crypt

        /** How high above the lowest stone of the crypt the ground lies, and its floors. */
        private static final int CRYPT_GROUND = 26, CRYPT_FLOOR = 7;

        private static BlockState dark(Random random) {
            int k = random.nextInt(12);
            return (k < 7 ? Blocks.DEEPSLATE_BRICKS : k < 10 ? Blocks.CRACKED_DEEPSLATE_BRICKS : Blocks.DEEPSLATE_TILES).getDefaultState();
        }

        private void solid(StructureWorldAccess world, Random random, BlockBox box, int x0, int y0, int z0, int x1, int y1, int z1) {
            for (int y = y0; y <= y1; y++) {
                for (int z = z0; z <= z1; z++) {
                    for (int x = x0; x <= x1; x++) {
                        this.set(world, box, x, y, z, dark(random));
                    }
                }
            }
        }

        private void hollow(StructureWorldAccess world, BlockBox box, int x0, int y0, int z0, int x1, int y1, int z1) {
            for (int z = z0; z <= z1; z++) {
                for (int x = x0; x <= x1; x++) {
                    this.air(world, box, x, y0, y1, z);
                }
            }
        }

        /**
         * A small black house over a stair; at the bottom of the stair the room of the guard and a sealed door; behind the door a passage
         * of the dead and the round hall with the altar and its six braziers. Everything under the ground is walled in stone of its own,
         * so no cave and no water breaks into it.
         */
        private void crypt(StructureWorldAccess world, Random random, BlockBox box) {
            final int G = CRYPT_GROUND, F = CRYPT_FLOOR, CX = 15, HZ = 52, HR = 11;
            BlockState brick = Blocks.POLISHED_BLACKSTONE_BRICKS.getDefaultState(), tile = Blocks.DEEPSLATE_TILES.getDefaultState();
            // first the stone that everything is cut out of
            for (int i = 1; i <= G - F; i++) {
                this.solid(world, random, box, CX - 3, G - i - 1, 4 + i, CX + 3, Math.min(G - i + 5, i >= 5 ? G : G - 1), 4 + i);
            }
            this.solid(world, random, box, CX - 6, F - 1, 23, CX + 6, F + 6, 33);
            this.solid(world, random, box, CX - 4, F - 1, 33, CX + 4, F + 5, 41);
            for (int z = HZ - HR - 2; z <= HZ + HR + 2; z++) {
                for (int x = CX - HR - 2; x <= CX + HR + 2; x++) {
                    double r = Math.sqrt((x - CX) * (x - CX) + (z - HZ) * (z - HZ));
                    if (r <= HR + 1.6) {
                        for (int y = F - 1; y <= F + 11; y++) {
                            this.set(world, box, x, y, z, dark(random));
                        }
                    }
                }
            }
            // the house above the stair
            for (int z = 0; z <= 8; z++) {
                for (int x = CX - 4; x <= CX + 4; x++) {
                    this.fillDownwards(world, Blocks.DEEPSLATE_BRICKS.getDefaultState(), x, G - 1, z, box);
                }
            }
            Waking.cryptHouse(this.seed()).each((p, state) -> this.set(world, box, CX + p.getX(), G + p.getY(), p.getZ(), state));
            // the stair: nineteen steps down
            for (int i = 1; i <= G - F; i++) {
                for (int x = CX - 1; x <= CX + 1; x++) {
                    this.set(world, box, x, G - i, 4 + i, Blocks.DEEPSLATE_BRICK_STAIRS.getDefaultState().with(net.minecraft.block.StairsBlock.FACING, Direction.NORTH));
                    this.air(world, box, x, G - i + 1, G - i + 4, 4 + i);
                }
            }
            // the room of the guard
            this.hollow(world, box, CX - 5, F + 1, 24, CX + 5, F + 5, 32);
            for (int z = 24; z <= 32; z++) {
                for (int x = CX - 5; x <= CX + 5; x++) {
                    this.set(world, box, x, F, z, (x + z) % 2 == 0 ? tile : Blocks.POLISHED_DEEPSLATE.getDefaultState());
                }
            }
            for (int[] c : new int[][]{{CX - 5, 24}, {CX + 5, 24}, {CX - 5, 32}, {CX + 5, 32}, {CX - 5, 28}, {CX + 5, 28}}) {
                for (int y = F + 1; y <= F + 5; y++) {
                    this.set(world, box, c[0], y, c[1], y == F + 3 ? Blocks.CHISELED_POLISHED_BLACKSTONE.getDefaultState() : Blocks.POLISHED_BLACKSTONE.getDefaultState());
                }
            }
            BlockState candles = Blocks.BLACK_CANDLE.getDefaultState().with(net.minecraft.block.CandleBlock.LIT, true);
            this.set(world, box, CX - 4, F + 1, 31, candles.with(net.minecraft.block.CandleBlock.CANDLES, 4));
            this.set(world, box, CX + 4, F + 1, 31, candles.with(net.minecraft.block.CandleBlock.CANDLES, 3));
            this.set(world, box, CX - 4, F + 1, 25, candles.with(net.minecraft.block.CandleBlock.CANDLES, 2));
            this.set(world, box, CX + 4, F + 1, 25, candles.with(net.minecraft.block.CandleBlock.CANDLES, 4));
            // black candles in niches down the stair: the only light the crypt keeps
            for (int i = 3; i <= G - F; i += 4) {
                int side = i % 8 == 3 ? -2 : 2;
                this.air(world, box, CX + side, G - i + 2, G - i + 3, 4 + i);
                this.set(world, box, CX + side, G - i + 2, 4 + i, candles.with(net.minecraft.block.CandleBlock.CANDLES, 3));
            }
            this.set(world, box, CX - 4, F + 5, 25, Blocks.COBWEB.getDefaultState());
            this.set(world, box, CX + 3, F + 5, 30, Blocks.COBWEB.getDefaultState());
            this.set(world, box, CX, F + 5, 28, Blocks.CHAIN.getDefaultState());
            this.set(world, box, CX, F + 4, 28, Blocks.CHAIN.getDefaultState());
            // the sealed door, three wide and three high, in a frame
            for (int x = CX - 2; x <= CX + 2; x++) {
                for (int y = F + 1; y <= F + 4; y++) {
                    boolean door = Math.abs(x - CX) <= 1 && y <= F + 3;
                    this.set(world, box, x, y, 33, door ? ModBlocks.CRYPT_SEAL.getDefaultState() : Blocks.GILDED_BLACKSTONE.getDefaultState());
                }
            }
            // the passage of the dead
            this.hollow(world, box, CX - 1, F + 1, 34, CX + 1, F + 4, 40);
            for (int z = 34; z <= 40; z++) {
                for (int x = CX - 1; x <= CX + 1; x++) {
                    this.set(world, box, x, F, z, brick);
                }
            }
            for (int z = 35; z <= 39; z += 2) {
                for (int side = -1; side <= 1; side += 2) {
                    this.air(world, box, CX + side * 2, F + 1, F + 2, z);
                    this.air(world, box, CX + side * 3, F + 1, F + 2, z);
                    this.set(world, box, CX + side * 3, F + 1, z, Blocks.DEEPSLATE_TILE_SLAB.getDefaultState());
                    if (z == 37) {
                        this.set(world, box, CX + side * 2, F + 1, z, Blocks.BLACK_CANDLE.getDefaultState().with(net.minecraft.block.CandleBlock.LIT, true).with(net.minecraft.block.CandleBlock.CANDLES, 2));
                    }
                    if (random.nextInt(3) != 0) {
                        this.set(world, box, CX + side * 3, F + 2, z, Blocks.SKELETON_SKULL.getDefaultState().with(net.minecraft.block.SkullBlock.ROTATION, side < 0 ? 4 : 12));
                    }
                }
            }
            // the hall
            for (int z = HZ - HR; z <= HZ + HR; z++) {
                for (int x = CX - HR; x <= CX + HR; x++) {
                    double r = Math.sqrt((x - CX) * (x - CX) + (z - HZ) * (z - HZ));
                    if (r > HR + 0.3) {
                        continue;
                    }
                    this.air(world, box, x, F + 1, r < 5.0 ? F + 10 : r < 8.5 ? F + 9 : F + 8, z);
                    boolean ring = Math.abs(r - 8.0) < 0.6 || Math.abs(r - 3.0) < 0.6;
                    this.set(world, box, x, F, z, ring ? Blocks.GILDED_BLACKSTONE.getDefaultState() : brick);
                    if (r > HR - 0.7 && (x + z) % 4 == 0) {
                        for (int y = F + 1; y <= F + 8; y++) {
                            this.set(world, box, x, y, z, Blocks.POLISHED_BLACKSTONE_WALL.getDefaultState());
                        }
                    }
                }
            }
            this.hollow(world, box, CX - 1, F + 1, 41, CX + 1, F + 4, HZ - HR + 1);
            this.set(world, box, CX, F + 1, HZ, ModBlocks.BLACK_ALTAR.getDefaultState());
            for (int i = 0; i < 6; i++) {
                double a = Math.PI / 6.0 + i * Math.PI / 3.0;
                int x = CX + (int)Math.round(Math.cos(a) * 8.0), z = HZ + (int)Math.round(Math.sin(a) * 8.0);
                this.set(world, box, x, F + 1, z, Blocks.POLISHED_BLACKSTONE.getDefaultState());
                this.set(world, box, x, F + 2, z, ModBlocks.VIGIL_BRAZIER.getDefaultState());
            }
            // the guard, before the door, facing the stair
            BlockPos post = this.offsetPos(CX, F + 1, 30);
            if (!this.guard && box.contains(post)) {
                this.guard = true;
                com.windykindy49.dreamrift.entity.CryptGuardEntity keeper = ModEntities.CRYPT_GUARD.create(world.toServerWorld());
                if (keeper != null) {
                    BlockPos stair = this.offsetPos(CX, F + 1, 24);
                    float yaw = (float)(Math.atan2(stair.getZ() - post.getZ(), stair.getX() - post.getX()) * 180.0 / Math.PI) - 90.0F;
                    keeper.refreshPositionAndAngles(post.getX() + 0.5, post.getY(), post.getZ() + 0.5, yaw, 0.0F);
                    keeper.setPost(post, yaw);
                    keeper.initialize(world, world.getLocalDifficulty(post), net.minecraft.entity.SpawnReason.STRUCTURE, null, null);
                    world.spawnEntityAndPassengers(keeper);
                }
            }
        }

        /** A round lawn with a ring of white flowers: at night the moths keep to it. */
        private void glade(StructureWorldAccess world, Random random, BlockBox box) {
            this.lay(world, box, Waking.glade(this.seed()), Blocks.DIRT.getDefaultState(), 4);
        }

        /** An old well under a broken roof. Its water is moon water at night. */
        private void well(StructureWorldAccess world, Random random, BlockBox box) {
            this.lay(world, box, Waking.well(this.seed()), Blocks.COBBLESTONE.getDefaultState(), 7);
        }

        /** A ring of standing stones with a couch in the middle. Those who fall asleep inside it share one dream. */
        private void circle(StructureWorldAccess world, Random random, BlockBox box) {
            this.lay(world, box, Waking.circle(this.seed()), Blocks.DIRT.getDefaultState(), 7);
        }

        /** A thin place: a small ring of pale stone with crystals in it. At night the air over it trembles. */
        private void thin(StructureWorldAccess world, Random random, BlockBox box) {
            this.lay(world, box, Waking.thin(this.seed()), Blocks.DIRT.getDefaultState(), 7);
        }

        /** The abode of sleepwalkers: a deserted cloister. Its keepers still walk it, asleep. */
        private void abode(StructureWorldAccess world, Random random, BlockBox box) {
            this.lay(world, box, Waking.abode(this.seed()), Blocks.COBBLESTONE.getDefaultState(), 13);
            if (!this.chest) {
                this.chest = this.addChest(world, box, random, 15, 2, 1, ABODE_LOOT);
            }
            // those who keep the place
            int[][] keepers = {{8, 5}, {22, 5}, {8, 20}, {22, 20}, {15, 7}, {3, 10}, {27, 16}};
            for (int[] k : keepers) {
                BlockPos at = this.offsetPos(k[0], 1, k[1]);
                if (box.contains(at)) {
                    SleepwalkerEntity keeper = ModEntities.SLEEPWALKER.create(world.toServerWorld());
                    if (keeper != null) {
                        keeper.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);
                        keeper.setPersistent();
                        keeper.initialize(world, world.getLocalDifficulty(at), net.minecraft.entity.SpawnReason.STRUCTURE, null, null);
                        world.spawnEntityAndPassengers(keeper);
                    }
                }
            }
        }
    }
}
