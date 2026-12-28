package com.windykindy49.dreamrift.hotel.own.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.VertexSorter;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.VertexBuffer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.decoration.AbstractDecorationEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.BlockRenderView;
import net.minecraft.world.LightType;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.ColorResolver;
import net.minecraft.world.chunk.light.LightingProvider;
import org.joml.Matrix4f;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.hotel.own.InnerDoor;
import com.windykindy49.dreamrift.hotel.own.Sight;

/**
 * A piece of another world as the server has told it, ready to be drawn: walls and floors are put together once, off the thread that draws; what moves, turns or has a
 * picture on it is drawn anew each time. It lies where it lies in its own world, so that whoever goes there finds it in the same place.
 */
final class Scene implements BlockRenderView {
    private static final List<RenderLayer> SOLID = List.of(RenderLayer.getSolid(), RenderLayer.getCutoutMipped(), RenderLayer.getCutout());

    final int id;
    /** How large the number is, or -1 for the world outside of one. */
    final int size;
    final int sky;
    /** The lower half of its door, and the way one looks who comes through it. */
    final BlockPos door;
    final Direction way;
    final Identifier effects;
    final float ambient, rain;
    final long timeOfDay;
    final int fogColor, skyColor;
    final Identifier biomeId;
    private final int[] b;
    private final int sx, sy, sz;
    private final BlockState[] states;
    private final byte[] light;
    private final List<BlockEntity> speaking = new ArrayList<>();
    private final List<NbtCompound> written = new ArrayList<>();
    private final List<Entity> figures = new ArrayList<>();
    private Biome biome;
    /** What lies beyond the door, and what lies about it and behind it: the second is only seen by whoever has gone through. */
    @SuppressWarnings("unchecked")
    private final Map<RenderLayer, VertexBuffer>[] parts = new Map[]{new HashMap<>(), new HashMap<>()};
    private boolean ready, over;

    private Scene(int id, PacketByteBuf buf) throws Exception {
        this.id = id;
        this.size = buf.readByte();
        this.sky = buf.readByte();
        this.way = Direction.fromHorizontal(buf.readByte());
        this.door = buf.readBlockPos();
        this.b = new int[6];
        for (int i = 0; i < 6; i++) {
            this.b[i] = buf.readVarInt();
        }
        this.sx = this.b[3] - this.b[0] + 1;
        this.sy = this.b[4] - this.b[1] + 1;
        this.sz = this.b[5] - this.b[2] + 1;
        int all = Math.multiplyExact(Math.multiplyExact(this.sx, this.sy), this.sz);
        BlockState[] palette = new BlockState[buf.readVarInt()];
        for (int i = 0; i < palette.length; i++) {
            palette[i] = Block.getStateFromRawId(buf.readVarInt());
        }
        byte[] cells = Sight.opened(buf.readByteArray(), all * 2);
        this.states = new BlockState[all];
        for (int i = 0; i < all; i++) {
            int k = (cells[i * 2] & 255) << 8 | cells[i * 2 + 1] & 255;
            this.states[i] = k < palette.length ? palette[k] : Blocks.AIR.getDefaultState();
        }
        this.light = Sight.opened(buf.readByteArray(), all);
        // (when it was looked at the door was shut yet, and no light fell on its threshold)
        for (BlockPos p : new BlockPos[]{this.door, this.door.up()}) {
            int in = this.cell(p), by = this.cell(p.offset(this.way));
            if (in >= 0 && this.states[in].getBlock() instanceof net.minecraft.block.DoorBlock) {
                this.states[in] = this.states[in].with(net.minecraft.block.DoorBlock.OPEN, true);
            }
            if (in >= 0 && by >= 0 && (this.light[in] & 15) < (this.light[by] & 15)) {
                this.light[in] = (byte)(this.light[in] & 240 | this.light[by] & 15);
            }
        }
        this.effects = buf.readIdentifier();
        this.ambient = buf.readFloat();
        this.timeOfDay = buf.readLong();
        this.rain = buf.readFloat();
        this.biomeId = buf.readIdentifier();
        this.fogColor = buf.readInt();
        this.skyColor = buf.readInt();
        for (int n = buf.readVarInt(); n > 0; n--) {
            BlockPos at = buf.readBlockPos();
            BlockEntityType<?> type = Registries.BLOCK_ENTITY_TYPE.get(buf.readVarInt());
            NbtCompound told = buf.readNbt();
            BlockEntity e = type == null || !type.supports(this.getBlockState(at)) ? null : type.instantiate(at, this.getBlockState(at));
            if (e != null) {
                if (told != null) {
                    e.readNbt(told);
                }
                this.speaking.add(e);
            }
        }
        for (int n = buf.readVarInt(); n > 0; n--) {
            this.written.add(buf.readNbt());
        }
    }

    /** Reads what the server has told; null if it cannot be made out. */
    static Scene read(int id, byte[] told) {
        try {
            return new Scene(id, new PacketByteBuf(io.netty.buffer.Unpooled.wrappedBuffer(told)));
        } catch (Exception e) {
            Dreamrift.LOG.warn("What is behind a door could not be made out", e);
            return null;
        }
    }

    // ------------------------------------------------------------------------------------------------ the world it is a piece of

    private int cell(BlockPos p) {
        int x = p.getX() - this.b[0], y = p.getY() - this.b[1], z = p.getZ() - this.b[2];
        return x < 0 || y < 0 || z < 0 || x >= this.sx || y >= this.sy || z >= this.sz ? -1 : x + this.sx * (z + this.sz * y);
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        int i = this.cell(pos);
        return i < 0 ? Blocks.AIR.getDefaultState() : this.states[i];
    }

    @Override
    public FluidState getFluidState(BlockPos pos) {
        return this.getBlockState(pos).getFluidState();
    }

    @Override
    public BlockEntity getBlockEntity(BlockPos pos) {
        for (BlockEntity e : this.speaking) {
            if (e.getPos().equals(pos)) {
                return e;
            }
        }
        return null;
    }

    @Override
    public int getLightLevel(LightType type, BlockPos pos) {
        int i = this.cell(pos);
        return i < 0 ? type == LightType.SKY && this.size < 0 ? 15 : 0 : type == LightType.SKY ? this.light[i] >> 4 & 15 : this.light[i] & 15;
    }

    @Override
    public int getBaseLightLevel(BlockPos pos, int darkness) {
        return Math.max(this.getLightLevel(LightType.BLOCK, pos), this.getLightLevel(LightType.SKY, pos) - darkness);
    }

    @Override
    public float getBrightness(Direction d, boolean shaded) {
        return !shaded ? 1.0F : switch (d) {
            case DOWN -> 0.5F;
            case UP -> 1.0F;
            case NORTH, SOUTH -> 0.8F;
            default -> 0.6F;
        };
    }

    @Override
    public LightingProvider getLightingProvider() {
        return MinecraftClient.getInstance().world.getLightingProvider();
    }

    @Override
    public int getColor(BlockPos pos, ColorResolver colors) {
        return this.biome == null ? 0x79A05A : colors.getColor(this.biome, pos.getX(), pos.getZ());
    }

    @Override
    public int getHeight() {
        return 4064;
    }

    @Override
    public int getBottomY() {
        return -2032;
    }

    int light(BlockPos p) {
        BlockState st = this.getBlockState(p);
        return st.hasEmissiveLighting(this, p) ? LightmapTextureManager.MAX_LIGHT_COORDINATE : LightmapTextureManager.pack(Math.max(this.getLightLevel(LightType.BLOCK, p), st.getLuminance()), this.getLightLevel(LightType.SKY, p));
    }

    /** How far a cell lies before the door, for whoever comes through it: 0 in the doorway, less behind it. */
    private int beyond(BlockPos p) {
        return (p.getX() - this.door.getX()) * this.way.getOffsetX() + (p.getZ() - this.door.getZ()) * this.way.getOffsetZ();
    }

    // ------------------------------------------------------------------------------------------------ put together

    /** Has it put together by one of those who put the ground together; it is there a moment later. */
    void build() {
        ClientWorld world = MinecraftClient.getInstance().world;
        if (world != null) {
            this.biome = world.getRegistryManager().get(RegistryKeys.BIOME).get(RegistryKey.of(RegistryKeys.BIOME, this.biomeId));
        }
        for (NbtCompound n : this.written) {
            if (n != null && world != null) {
                Entity e = null;
                try {
                    e = EntityType.getEntityFromNbt(n, world).orElse(null);
                } catch (RuntimeException x) {
                    // (somebody whom only a server can read, as there may be among those of other mods)
                    Dreamrift.LOG.debug("Somebody behind a door cannot be read here", x);
                }
                if (e != null) {
                    e.resetPosition();
                    e.lastRenderX = e.getX();
                    e.lastRenderY = e.getY();
                    e.lastRenderZ = e.getZ();
                    this.figures.add(e);
                }
            }
        }
        this.written.clear();
        if (world != null) {
            this.speaking.forEach(e -> e.setWorld(world));
        }
        CompletableFuture.supplyAsync(this::compile, Util.getMainWorkerExecutor()).whenComplete((built, wrong) -> RenderSystem.recordRenderCall(() -> {
            if (wrong != null) {
                Dreamrift.LOG.warn("What is behind a door could not be put together", wrong);
                return;
            }
            for (int i = 0; i < 2; i++) {
                for (Map.Entry<RenderLayer, BufferBuilder.BuiltBuffer> e : built.get(i).entrySet()) {
                    if (this.over) {
                        e.getValue().release();
                        continue;
                    }
                    VertexBuffer v = new VertexBuffer(VertexBuffer.Usage.STATIC);
                    v.bind();
                    v.upload(e.getValue());
                    VertexBuffer.unbind();
                    this.parts[i].put(e.getKey(), v);
                }
            }
            this.ready = !this.over;
        }));
    }

    private List<Map<RenderLayer, BufferBuilder.BuiltBuffer>> compile() {
        BlockRenderManager blocks = MinecraftClient.getInstance().getBlockRenderManager();
        Random random = Random.create();
        List<Map<RenderLayer, BufferBuilder>> open = List.of(new LinkedHashMap<>(), new LinkedHashMap<>());
        MatrixStack m = new MatrixStack();
        BlockPos.Mutable p = new BlockPos.Mutable();
        for (int y = 0; y < this.sy; y++) {
            for (int z = 0; z < this.sz; z++) {
                for (int x = 0; x < this.sx; x++) {
                    BlockState st = this.states[x + this.sx * (z + this.sz * y)];
                    FluidState fluid = st.getFluidState();
                    if (st.isAir() || st.getRenderType() != BlockRenderType.MODEL && fluid.isEmpty()) {
                        continue;
                    }
                    p.set(this.b[0] + x, this.b[1] + y, this.b[2] + z);
                    Map<RenderLayer, BufferBuilder> into = open.get(this.beyond(p) >= 1 ? 0 : 1);
                    if (!fluid.isEmpty()) {
                        // (the game reckons water from the corner of the chunk it is in)
                        VertexConsumer to = begun(into, RenderLayers.getFluidLayer(fluid));
                        blocks.renderFluid(p, this, new Shifted(to, x - (p.getX() & 15), y - (p.getY() & 15), z - (p.getZ() & 15)), st, fluid);
                    }
                    if (st.getRenderType() == BlockRenderType.MODEL) {
                        m.push();
                        m.translate(x, y, z);
                        blocks.renderBlock(st, p, this, m, begun(into, RenderLayers.getBlockLayer(st)), true, random);
                        m.pop();
                    }
                }
            }
        }
        List<Map<RenderLayer, BufferBuilder.BuiltBuffer>> out = List.of(new HashMap<>(), new HashMap<>());
        for (int i = 0; i < 2; i++) {
            for (Map.Entry<RenderLayer, BufferBuilder> e : open.get(i).entrySet()) {
                if (e.getKey() == RenderLayer.getTranslucent()) {
                    e.getValue().setSorter(VertexSorter.byDistance(this.door.getX() + 0.5F - this.b[0], this.door.getY() + 1.6F - this.b[1], this.door.getZ() + 0.5F - this.b[2]));
                }
                BufferBuilder.BuiltBuffer built = e.getValue().endNullable();
                if (built != null) {
                    out.get(i).put(e.getKey(), built);
                }
            }
        }
        return out;
    }

    private static BufferBuilder begun(Map<RenderLayer, BufferBuilder> into, RenderLayer layer) {
        return into.computeIfAbsent(layer, l -> {
            BufferBuilder buf = new BufferBuilder(1 << 16);
            buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR_TEXTURE_LIGHT_NORMAL);
            return buf;
        });
    }

    boolean ready() {
        return this.ready;
    }

    void close() {
        this.over = true;
        this.ready = false;
        for (Map<RenderLayer, VertexBuffer> part : this.parts) {
            part.values().forEach(VertexBuffer::close);
            part.clear();
        }
        this.figures.clear();
        this.speaking.clear();
    }

    /** The pictures and creatures in it are as old as they are looked at. */
    void tick() {
        for (Entity e : this.figures) {
            e.age++;
        }
    }

    // ------------------------------------------------------------------------------------------------ drawn

    /** Draws what stands still. {@code view} turns the world before the eye, {@code eye} is where in this piece of a world it is. */
    void ground(Matrix4f view, Matrix4f projection, Vec3d eye, boolean whole, boolean clear, Runnable target) {
        Matrix4f at = new Matrix4f(view).translate((float)(this.b[0] - eye.x), (float)(this.b[1] - eye.y), (float)(this.b[2] - eye.z));
        for (RenderLayer layer : clear ? List.of(RenderLayer.getTranslucent()) : SOLID) {
            boolean any = this.parts[0].containsKey(layer) || whole && this.parts[1].containsKey(layer);
            if (!any) {
                continue;
            }
            layer.startDrawing();
            // (some layers are drawn into a picture of their own when the game is at its finest)
            target.run();
            ShaderProgram program = RenderSystem.getShader();
            if (program != null && program.chunkOffset != null) {
                program.chunkOffset.set(0.0F, 0.0F, 0.0F);
            }
            for (int i = 0; i < (whole ? 2 : 1); i++) {
                VertexBuffer v = this.parts[i].get(layer);
                if (v != null) {
                    v.bind();
                    v.draw(at, projection, program);
                }
            }
            VertexBuffer.unbind();
            layer.endDrawing();
            target.run();
        }
    }

    /** Draws what is drawn by hand: chests and signs, pictures, whoever lies about. */
    void things(MatrixStack m, VertexConsumerProvider to, Vec3d eye, float delta, boolean whole) {
        MinecraftClient client = MinecraftClient.getInstance();
        for (BlockEntity e : this.speaking) {
            BlockPos p = e.getPos();
            if (!whole && this.beyond(p) < 1 || e instanceof InnerDoor.Leaf && !whole) {
                continue;
            }
            m.push();
            m.translate(p.getX() - eye.x, p.getY() - eye.y, p.getZ() - eye.z);
            this.speak(client, e, delta, m, to);
            m.pop();
        }
        EntityRenderDispatcher all = client.getEntityRenderDispatcher();
        all.setRenderShadows(false);
        SEEN = this;
        try {
            for (Entity e : this.figures) {
                BlockPos p = e instanceof AbstractDecorationEntity d ? d.getDecorationBlockPos() : e.getBlockPos();
                if (whole || this.beyond(p) >= 1) {
                    all.render(e, e.getX() - eye.x, e.getY() - eye.y, e.getZ() - eye.z, MathHelper.lerp(delta, e.prevYaw, e.getYaw()), delta, m, to, this.light(BlockPos.ofFloored(e.getX(), e.getEyeY(), e.getZ())));
                }
            }
        } catch (RuntimeException e) {
            Dreamrift.LOG.debug("Somebody behind a door could not be drawn", e);
            this.figures.clear();
        } finally {
            SEEN = null;
            all.setRenderShadows(true);
        }
    }

    /** The piece of a world of which something is drawn just now: what asks the world for light is to ask this one. */
    static Scene SEEN;

    /** The light at a place of whatever is being drawn; -1 if it is the world one is in. */
    public static int lightHere(BlockPos p) {
        return SEEN == null || SEEN.cell(p) < 0 ? -1 : SEEN.light(p);
    }

    private <T extends BlockEntity> void speak(MinecraftClient client, T e, float delta, MatrixStack m, VertexConsumerProvider to) {
        BlockEntityRenderer<T> r = client.getBlockEntityRenderDispatcher().get(e);
        if (r == null) {
            return;
        }
        SEEN = this;
        try {
            r.render(e, delta, m, to, this.light(e.getPos()), OverlayTexture.DEFAULT_UV);
        } catch (RuntimeException x) {
            Dreamrift.LOG.debug("Something behind a door could not be drawn", x);
        } finally {
            SEEN = null;
        }
    }

    /** The corner sections of the piece, by which one can tell whether the world itself is there to be seen. */
    List<BlockPos> sections(Vec3d eye, double within) {
        List<BlockPos> out = new ArrayList<>();
        for (int x = this.b[0] >> 4; x <= this.b[3] >> 4; x++) {
            for (int y = this.b[1] >> 4; y <= this.b[4] >> 4; y++) {
                for (int z = this.b[2] >> 4; z <= this.b[5] >> 4; z++) {
                    BlockPos mid = new BlockPos((x << 4) + 8, (y << 4) + 8, (z << 4) + 8);
                    if (mid.getSquaredDistance(eye) < within * within) {
                        out.add(mid);
                    }
                }
            }
        }
        return out;
    }

    /** Sets down what is drawn into it a little way off. */
    private record Shifted(VertexConsumer to, float x, float y, float z) implements VertexConsumer {
        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            this.to.vertex(x + this.x, y + this.y, z + this.z);
            return this;
        }

        @Override
        public VertexConsumer color(int r, int g, int b, int a) {
            this.to.color(r, g, b, a);
            return this;
        }

        @Override
        public VertexConsumer texture(float u, float v) {
            this.to.texture(u, v);
            return this;
        }

        @Override
        public VertexConsumer overlay(int u, int v) {
            this.to.overlay(u, v);
            return this;
        }

        @Override
        public VertexConsumer light(int u, int v) {
            this.to.light(u, v);
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            this.to.normal(x, y, z);
            return this;
        }

        @Override
        public void next() {
            this.to.next();
        }

        @Override
        public void fixedColor(int r, int g, int b, int a) {
        }

        @Override
        public void unfixColor() {
        }
    }
}
