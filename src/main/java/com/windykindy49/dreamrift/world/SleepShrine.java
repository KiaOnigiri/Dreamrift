package com.windykindy49.dreamrift.world;

import com.mojang.serialization.Codec;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.block.StoneBedBlock;
import com.windykindy49.dreamrift.registry.ModBlocks;
import java.util.Optional;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LanternBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.enums.SlabType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.structure.ShiftableStructurePiece;
import net.minecraft.structure.StructureContext;
import net.minecraft.structure.StructurePiecesCollector;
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
 * The sleeping shrine: a small ruin with a stone couch. No enemies. In its chest lie a core of sleep and the dream book,
 * and flowers grow around it, so at night moths gather there.
 */
public class SleepShrine extends Structure {
    public static final Codec<SleepShrine> CODEC = createCodec(SleepShrine::new);
    public static final Identifier LOOT = Dreamrift.id("chests/sleep_shrine");

    public SleepShrine(Structure.Config config) {
        super(config);
    }

    @Override
    public Optional<Structure.StructurePosition> getStructurePosition(Structure.Context context) {
        return getStructurePosition(context, Heightmap.Type.WORLD_SURFACE_WG,
            collector -> collector.addPiece(new Piece(context.random(), context.chunkPos().getStartX(), context.chunkPos().getStartZ())));
    }

    @Override
    public StructureType<?> getType() {
        return ModWorldgen.SLEEP_SHRINE;
    }

    public static class Piece extends ShiftableStructurePiece {
        private boolean chest;

        public Piece(Random random, int x, int z) {
            super(ModWorldgen.SLEEP_SHRINE_PIECE, x, 64, z, 9, 8, 9, getRandomHorizontalDirection(random));
        }

        public Piece(NbtCompound nbt) {
            super(ModWorldgen.SLEEP_SHRINE_PIECE, nbt);
            this.chest = nbt.getBoolean("Chest");
        }

        @Override
        protected void writeNbt(StructureContext context, NbtCompound nbt) {
            super.writeNbt(context, nbt);
            nbt.putBoolean("Chest", this.chest);
        }

        private static BlockState brick(Random random) {
            int k = random.nextInt(10);
            return (k < 5 ? Blocks.STONE_BRICKS : k < 8 ? Blocks.MOSSY_STONE_BRICKS : Blocks.CRACKED_STONE_BRICKS).getDefaultState();
        }

        @Override
        public void generate(StructureWorldAccess world, StructureAccessor accessor, ChunkGenerator generator, Random random, BlockBox box, ChunkPos chunkPos, BlockPos pivot) {
            if (!this.adjustToAverageHeight(world, box, -1)) {
                return;
            }
            // the same shrine in every chunk that lays a part of it
            Build.Sketch shrine = Waking.shrine(net.minecraft.util.math.MathHelper.hashCode(this.boundingBox.getMinX(), 7, this.boundingBox.getMinZ()));
            shrine.each((p, state) -> {
                if (p.getY() == 0) {
                    this.fillDownwards(world, Blocks.COBBLESTONE.getDefaultState(), p.getX(), -1, p.getZ(), box);
                    for (int y = 1; y <= 7; y++) {
                        this.addBlock(world, Blocks.AIR.getDefaultState(), p.getX(), y, p.getZ(), box);
                    }
                }
            });
            shrine.each((p, state) -> this.addBlock(world, state, p.getX(), p.getY(), p.getZ(), box));
            if (!this.chest) {
                this.chest = this.addChest(world, box, random, 4, 1, 2, LOOT);
            }
        }
    }
}
