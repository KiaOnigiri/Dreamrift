package com.windykindy49.dreamrift.hotel.own;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.Deflater;

import io.netty.buffer.Unpooled;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.AbstractDecorationEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.LightType;
import net.minecraft.world.chunk.ChunkNibbleArray;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.light.ChunkLightingView;

/**
 * What is to be seen through an open door that leads into another world: a piece of that world as it stands at this moment, block by block with the light that
 * falls on each, its signs and banners, its pictures and whoever lies by the fire. It is told to those before the door, and they see it as if they looked in.
 */
public final class Sight {
    /** How far one sees out of one's number: before the door, to each side, behind the door, down and up. */
    static int AHEAD = 28, ASIDE = 20, BEHIND = 5, BELOW = 6, ABOVE = 14;
    /** The most of its creatures and pictures that are told, and the most that may be said of one, in signs. */
    private static final int FIGURES = 64, WORDS = 6000;
    /** So much is told of what the blocks have to say, and so much of the creatures, in bytes: the game puts no more than a million into a letter, and whoever tries stops the server. */
    static int MOST = 600000, MOST_OF_THEM = 250000;
    private static int next = 1;

    /** By what it is called between the server and those who look. */
    public final int id = next++;
    final byte[] told;

    private Sight(byte[] told) {
        this.told = told;
    }

    /** The number as one sees it from its door. */
    static Sight room(ServerWorld world, Suite s) {
        return take(world, s.shell(Math.max(0, s.laid)), s.door(), Direction.SOUTH, Own.sky(world.getServer(), s), Math.max(0, s.laid));
    }

    /** The world before a door, as one sees it who comes out: {@code out} is the way out of it. */
    static Sight yard(ServerWorld world, BlockPos door, Direction out) {
        Direction right = out.rotateYClockwise();
        BlockPos a = door.offset(out, AHEAD).offset(right, ASIDE).up(ABOVE), b = door.offset(out, -BEHIND).offset(right, -ASIDE).down(BELOW);
        int top = world.getTopY() - 1, foot = world.getBottomY();
        return take(world, new int[]{Math.min(a.getX(), b.getX()), Math.max(foot, Math.min(a.getY(), b.getY())), Math.min(a.getZ(), b.getZ()), Math.max(a.getX(), b.getX()), Math.min(top, Math.max(a.getY(), b.getY())),
            Math.max(a.getZ(), b.getZ())}, door, out, 0, -1);
    }

    /** What lies before a wall, for a window that hangs elsewhere: so many blocks ahead of this cell, to each side of it, below and above. */
    public static int[] before(ServerWorld world, BlockPos cell, Direction out, int ahead, int aside, int below, int above) {
        Direction right = out.rotateYClockwise();
        BlockPos a = cell.offset(out, ahead).offset(right, aside), b = cell.offset(right, -aside);
        return new int[]{Math.min(a.getX(), b.getX()), Math.max(world.getBottomY(), cell.getY() - below), Math.min(a.getZ(), b.getZ()), Math.max(a.getX(), b.getX()), Math.min(world.getTopY() - 1, cell.getY() + above), Math.max(a.getZ(), b.getZ())};
    }

    public static boolean stands(ServerWorld world, int[] b) {
        return there(world, b);
    }

    /** What is in such a box, as one sees it who looks this way out of a window that hangs before this cell. */
    public static Sight view(ServerWorld world, int[] b, BlockPos cell, Direction out) {
        return take(world, b, cell, out, 0, -1);
    }

    /** Tells somebody of it. */
    public void tell(net.minecraft.server.network.ServerPlayerEntity p) {
        OwnNet.sight(p, this);
    }

    /** {@code size} is that of the number, -1 for the world outside; {@code sky} what hangs outside of its windows; {@code way} the way one looks who comes through the door. */
    private static Sight take(ServerWorld world, int[] b, BlockPos door, Direction way, int sky, int size) {
        int sx = b[3] - b[0] + 1, sy = b[4] - b[1] + 1, sz = b[5] - b[2] + 1, all = sx * sy * sz;
        List<BlockState> palette = new ArrayList<>();
        Map<BlockState, Integer> index = new HashMap<>();
        byte[] cells = new byte[all * 2], light = new byte[all];
        BlockPos.Mutable p = new BlockPos.Mutable();
        List<BlockEntity> speaking = new ArrayList<>();
        BlockState air = Blocks.AIR.getDefaultState(), last = air;
        int k = 0;
        palette.add(air);
        index.put(air, 0);
        ChunkLightingView above = world.getLightingProvider().get(LightType.SKY), about = world.getLightingProvider().get(LightType.BLOCK);
        for (int cx = b[0] >> 4; cx <= b[3] >> 4; cx++) {
            for (int cz = b[2] >> 4; cz <= b[5] >> 4; cz++) {
                WorldChunk chunk = world.getChunkManager().getWorldChunk(cx, cz);
                int x0 = Math.max(b[0], cx << 4), x1 = Math.min(b[3], (cx << 4) + 15), z0 = Math.max(b[2], cz << 4), z1 = Math.min(b[5], (cz << 4) + 15);
                // (piece by piece, as the ground is kept: a look takes in a hundred thousand cells, and most of them are air)
                for (int cy = b[1] >> 4; cy <= b[4] >> 4; cy++) {
                    ChunkSection part = chunk == null ? null : chunk.getSection(chunk.sectionCoordToIndex(cy));
                    boolean empty = part == null || part.isEmpty();
                    ChunkSectionPos where = ChunkSectionPos.from(cx, cy, cz);
                    ChunkNibbleArray sun = chunk == null ? null : above.getLightSection(where), lamps = chunk == null ? null : about.getLightSection(where);
                    int y0 = Math.max(b[1], cy << 4), y1 = Math.min(b[4], (cy << 4) + 15);
                    for (int z = z0; z <= z1; z++) {
                        for (int x = x0; x <= x1; x++) {
                            // (where no light of the sky is written down it is the same from the top of the piece to its foot)
                            int plain = chunk == null ? 15 : sun == null ? world.getLightLevel(LightType.SKY, p.set(x, y0, z)) : 0;
                            for (int y = y0; y <= y1; y++) {
                                int i = x - b[0] + sx * (z - b[2] + sz * (y - b[1]));
                                BlockState st = empty ? air : part.getBlockState(x & 15, y & 15, z & 15);
                                if (st != last) {
                                    last = st;
                                    Integer known = index.get(st);
                                    if (known == null) {
                                        known = palette.size();
                                        palette.add(st);
                                        index.put(st, known);
                                    }
                                    k = known;
                                }
                                cells[i * 2] = (byte)(k >> 8);
                                cells[i * 2 + 1] = (byte)k;
                                light[i] = (byte)((sun == null ? plain : sun.get(x & 15, y & 15, z & 15)) << 4 | (lamps == null ? 0 : lamps.get(x & 15, y & 15, z & 15)));
                            }
                        }
                    }
                }
                if (chunk != null) {
                    for (Map.Entry<BlockPos, BlockEntity> e : chunk.getBlockEntities().entrySet()) {
                        BlockPos q = e.getKey();
                        if (q.getX() >= b[0] && q.getX() <= b[3] && q.getY() >= b[1] && q.getY() <= b[4] && q.getZ() >= b[2] && q.getZ() <= b[5]) {
                            speaking.add(e.getValue());
                        }
                    }
                }
            }
        }
        PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer(all / 2));
        buf.writeByte(size);
        buf.writeByte(sky);
        buf.writeByte(way.getHorizontal());
        buf.writeBlockPos(door);
        for (int v : b) {
            buf.writeVarInt(v);
        }
        buf.writeVarInt(palette.size());
        palette.forEach(st -> buf.writeVarInt(Block.getRawIdFromState(st)));
        buf.writeByteArray(pressed(cells));
        buf.writeByteArray(pressed(light));
        // the air of the place: what world it is, what hour, what weather, what the grass is like
        buf.writeIdentifier(world.getDimensionEntry().value().effects());
        buf.writeFloat(world.getDimension().ambientLight());
        buf.writeLong(world.getDimension().fixedTime().orElse(world.getTimeOfDay()));
        buf.writeFloat(world.getRainGradient(1.0F));
        var biome = world.getBiome(door);
        buf.writeIdentifier(biome.getKey().map(key -> key.getValue()).orElse(new net.minecraft.util.Identifier("plains")));
        buf.writeInt(biome.value().getFogColor());
        buf.writeInt(biome.value().getSkyColor());
        PacketByteBuf said = new PacketByteBuf(Unpooled.buffer()), figures = new PacketByteBuf(Unpooled.buffer());
        int spoke = 0, many = 0;
        for (BlockEntity e : speaking) {
            if (said.readableBytes() > MOST) {
                break;
            }
            said.writeBlockPos(e.getPos());
            said.writeVarInt(Registries.BLOCK_ENTITY_TYPE.getRawId((BlockEntityType<?>)e.getType()));
            NbtCompound n = e.toInitialChunkDataNbt();
            said.writeNbt(n.toString().length() > WORDS ? new NbtCompound() : n);
            spoke++;
        }
        buf.writeVarInt(spoke);
        buf.writeBytes(said);
        for (Entity e : world.getOtherEntities(null, new Box(b[0], b[1], b[2], b[3] + 1.0, b[4] + 1.0, b[5] + 1.0), Sight::shown)) {
            if (e instanceof com.windykindy49.dreamrift.hotel.wing.ViewEntity v && v.getDecorationBlockPos().equals(door) && v.getHorizontalFacing() == way) {
                // (the very window one looks out of: one would see nothing but the back of its panes)
                continue;
            }
            NbtCompound n = new NbtCompound();
            n.putString("id", EntityType.getId(e.getType()).toString());
            e.writeNbt(n);
            n.remove("Items");
            n.remove("Inventory");
            if (n.toString().length() <= WORDS) {
                figures.writeNbt(n);
                many++;
            }
            if (many >= FIGURES || figures.readableBytes() > MOST_OF_THEM) {
                break;
            }
        }
        buf.writeVarInt(many);
        buf.writeBytes(figures);
        byte[] told = new byte[buf.readableBytes()];
        buf.readBytes(told);
        return new Sight(told);
    }

    /** Pictures, stands and creatures; nobody who plays, for they do not stand still. */
    private static boolean shown(Entity e) {
        return !(e instanceof PlayerEntity) && !e.isInvisible() && !e.hasVehicle() && (e instanceof AbstractDecorationEntity || e instanceof LivingEntity || e instanceof OwnPlateEntity || e instanceof net.minecraft.entity.ItemEntity
            || e instanceof net.minecraft.entity.decoration.DisplayEntity || e instanceof net.minecraft.entity.vehicle.AbstractMinecartEntity || e instanceof net.minecraft.entity.vehicle.BoatEntity);
    }

    private static byte[] pressed(byte[] raw) {
        Deflater d = new Deflater(Deflater.BEST_SPEED);
        d.setInput(raw);
        d.finish();
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream(raw.length / 8 + 64);
        byte[] part = new byte[8192];
        while (!d.finished()) {
            out.write(part, 0, d.deflate(part));
        }
        d.end();
        return out.toByteArray();
    }

    /** The other way about; the size is known to both. */
    public static byte[] opened(byte[] pressed, int size) throws java.util.zip.DataFormatException {
        java.util.zip.Inflater in = new java.util.zip.Inflater();
        in.setInput(pressed);
        byte[] raw = new byte[size];
        int at = 0;
        while (at < size && !in.finished()) {
            int n = in.inflate(raw, at, size - at);
            if (n == 0 && (in.needsInput() || in.needsDictionary())) {
                break;
            }
            at += n;
        }
        in.end();
        return raw;
    }

    /** Whether all the ground a sight takes in is there. */
    static boolean there(ServerWorld world, int[] b) {
        boolean all = true;
        for (int cx = b[0] >> 4; cx <= b[3] >> 4; cx++) {
            for (int cz = b[2] >> 4; cz <= b[5] >> 4; cz++) {
                all &= world.getChunkManager().getWorldChunk(cx, cz) != null && world.isChunkLoaded(ChunkPos.toLong(cx, cz));
            }
        }
        return all;
    }
}
