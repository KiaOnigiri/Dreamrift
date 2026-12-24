package com.windykindy49.dreamrift.client.wonder;

import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.world.Build;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.VertexBuffer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.fluid.FluidState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.BlockRenderView;
import net.minecraft.world.LightType;
import net.minecraft.world.biome.ColorResolver;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.light.LightingProvider;
import org.joml.Matrix4f;

/**
 * Blocks made into one thing that can be drawn anywhere, at any size and any way up: either a drawing ({@link Build.Sketch}), or a piece of the world as it stands just now.
 * It is baked once, a piece of the world a little at a time so that nothing stutters, and costs next to nothing after that.
 */
final class Miniature {
    /** How many blocks are baked in one go. */
    private static final int AT_ONCE = 700;

    private final Map<RenderLayer, VertexBuffer> done = new LinkedHashMap<>();
    private final Map<RenderLayer, BufferBuilder> open = new HashMap<>();
    private final BlockRenderView view;
    private final List<long[]> todo = new ArrayList<>();
    private final Map<Long, BlockState> states;
    private final BlockPos mid;
    private int next;
    private boolean ready;

    private Miniature(BlockRenderView view, BlockPos mid, Map<Long, BlockState> states) {
        this.view = view;
        this.mid = mid;
        this.states = states;
    }

    /** A drawing, its own middle at (0, 0, 0). */
    static Miniature of(Build.Sketch sketch) {
        Map<Long, BlockState> states = new HashMap<>();
        sketch.each((p, s) -> states.put(p.asLong(), s));
        Miniature m = new Miniature(new Bright(states), BlockPos.ORIGIN, states);
        m.todo.add(states.keySet().stream().sorted().mapToLong(Long::longValue).toArray());
        while (!m.ready) {
            m.more();
        }
        return m;
    }

    /** What stands in the world about {@code mid}, {@code r} blocks to every side. It is not ready at once: ask {@link #more} for more of it, once a tick. */
    static Miniature of(ClientWorld world, BlockPos mid, int r, int down, int up) {
        Miniature m = new Miniature(world, mid, null);
        List<Long> all = new ArrayList<>();
        for (int cx = mid.getX() - r >> 4; cx <= mid.getX() + r >> 4; cx++) {
            for (int cz = mid.getZ() - r >> 4; cz <= mid.getZ() + r >> 4; cz++) {
                WorldChunk chunk = world.getChunkManager().getWorldChunk(cx, cz);
                if (chunk == null) {
                    continue;
                }
                for (int sy = mid.getY() - down >> 4; sy <= mid.getY() + up >> 4; sy++) {
                    int index = chunk.sectionCoordToIndex(sy);
                    if (index < 0 || index >= chunk.getSectionArray().length) {
                        continue;
                    }
                    ChunkSection section = chunk.getSectionArray()[index];
                    if (section.isEmpty()) {
                        continue;
                    }
                    for (int y = 0; y < 16; y++) {
                        for (int z = 0; z < 16; z++) {
                            for (int x = 0; x < 16; x++) {
                                BlockState s = section.getBlockState(x, y, z);
                                int wx = (cx << 4) + x, wy = (sy << 4) + y, wz = (cz << 4) + z, dx = wx - mid.getX(), dz = wz - mid.getZ();
                                if (!s.isAir() && dx * dx + dz * dz <= r * r && wy >= mid.getY() - down && wy <= mid.getY() + up) {
                                    all.add(BlockPos.asLong(wx, wy, wz));
                                }
                            }
                        }
                    }
                }
            }
        }
        m.todo.add(all.stream().mapToLong(Long::longValue).toArray());
        return m;
    }

    boolean ready() {
        return this.ready;
    }

    /** Bakes the next few blocks. */
    void more() {
        if (this.ready) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        BlockRenderManager blocks = client.getBlockRenderManager();
        Random random = Random.create();
        MatrixStack matrices = new MatrixStack();
        long[] all = this.todo.get(0);
        BlockPos.Mutable p = new BlockPos.Mutable();
        for (int n = 0; n < (this.states != null ? 4000 : AT_ONCE) && this.next < all.length; n++, this.next++) {
            p.set(all[this.next]);
            BlockState s = this.view.getBlockState(p);
            FluidState fluid = s.getFluidState();
            if (s.getRenderType() == BlockRenderType.MODEL) {
                RenderLayer layer = RenderLayers.getBlockLayer(s);
                matrices.push();
                matrices.translate(p.getX() - this.mid.getX(), p.getY() - this.mid.getY(), p.getZ() - this.mid.getZ());
                blocks.renderBlock(s, p, this.view, matrices, this.pen(layer), true, random);
                matrices.pop();
            } else if (!fluid.isEmpty()) {
                // water is drawn where it stands within its sixteen blocks: here it is shifted to where it belongs
                int ox = (p.getX() & ~15) - this.mid.getX(), oy = (p.getY() & ~15) - this.mid.getY(), oz = (p.getZ() & ~15) - this.mid.getZ();
                blocks.renderFluid(p, this.view, new Shifted(this.pen(RenderLayers.getFluidLayer(fluid)), ox, oy, oz), s, fluid);
            }
        }
        if (this.next < all.length) {
            return;
        }
        for (Map.Entry<RenderLayer, BufferBuilder> e : this.open.entrySet()) {
            BufferBuilder.BuiltBuffer built = e.getValue().endNullable();
            if (built != null) {
                VertexBuffer vb = new VertexBuffer(VertexBuffer.Usage.STATIC);
                vb.bind();
                vb.upload(built);
                VertexBuffer.unbind();
                this.done.put(e.getKey(), vb);
            }
        }
        this.open.clear();
        this.ready = true;
    }

    private BufferBuilder pen(RenderLayer layer) {
        return this.open.computeIfAbsent(layer, l -> {
            BufferBuilder b = new BufferBuilder(1 << 18);
            b.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR_TEXTURE_LIGHT_NORMAL);
            return b;
        });
    }

    /** Draws it; a block of it is one unit of these matrices. */
    void draw(MatrixStack matrices, Matrix4f projection) {
        if (!this.ready) {
            return;
        }
        Matrix4f at = matrices.peek().getPositionMatrix();
        for (boolean clear : new boolean[]{false, true}) {
            for (Map.Entry<RenderLayer, VertexBuffer> e : this.done.entrySet()) {
                if (clear != (e.getKey() == RenderLayer.getTranslucent())) {
                    continue;
                }
                e.getKey().startDrawing();
                ShaderProgram program = RenderSystem.getShader();
                if (program != null) {
                    if (program.chunkOffset != null) {
                        program.chunkOffset.set(0.0F, 0.0F, 0.0F);
                    }
                    e.getValue().bind();
                    e.getValue().draw(at, projection, program);
                    VertexBuffer.unbind();
                }
                e.getKey().endDrawing();
            }
        }
    }

    void close() {
        this.done.values().forEach(VertexBuffer::close);
        this.done.clear();
        this.open.clear();
        this.ready = false;
        this.next = 0;
    }

    /** A vertex consumer that puts everything a way aside. */
    private record Shifted(net.minecraft.client.render.VertexConsumer to, double x, double y, double z) implements net.minecraft.client.render.VertexConsumer {
        @Override
        public net.minecraft.client.render.VertexConsumer vertex(double vx, double vy, double vz) {
            this.to.vertex(vx + this.x, vy + this.y, vz + this.z);
            return this;
        }

        @Override
        public net.minecraft.client.render.VertexConsumer color(int r, int g, int b, int a) {
            this.to.color(r, g, b, a);
            return this;
        }

        @Override
        public net.minecraft.client.render.VertexConsumer texture(float u, float v) {
            this.to.texture(u, v);
            return this;
        }

        @Override
        public net.minecraft.client.render.VertexConsumer overlay(int u, int v) {
            this.to.overlay(u, v);
            return this;
        }

        @Override
        public net.minecraft.client.render.VertexConsumer light(int u, int v) {
            this.to.light(u, v);
            return this;
        }

        @Override
        public net.minecraft.client.render.VertexConsumer normal(float nx, float ny, float nz) {
            this.to.normal(nx, ny, nz);
            return this;
        }

        @Override
        public void next() {
            this.to.next();
        }

        @Override
        public void fixedColor(int r, int g, int b, int a) {
            this.to.fixedColor(r, g, b, a);
        }

        @Override
        public void unfixColor() {
            this.to.unfixColor();
        }
    }

    /** A drawing seen as a world in full light. */
    private record Bright(Map<Long, BlockState> states) implements BlockRenderView {
        @Override
        public float getBrightness(Direction side, boolean shaded) {
            return !shaded ? 1.0F : switch (side) {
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
            ClientWorld world = MinecraftClient.getInstance().world;
            return colors.getColor(world.getBiome(MinecraftClient.getInstance().gameRenderer.getCamera().getBlockPos()).value(), 0.0, 0.0);
        }

        @Override
        public int getLightLevel(LightType type, BlockPos pos) {
            return type == LightType.SKY ? 15 : 0;
        }

        @Override
        public int getBaseLightLevel(BlockPos pos, int dark) {
            return 15;
        }

        @Override
        public BlockEntity getBlockEntity(BlockPos pos) {
            return null;
        }

        @Override
        public BlockState getBlockState(BlockPos pos) {
            return this.states.getOrDefault(pos.asLong(), Blocks.AIR.getDefaultState());
        }

        @Override
        public FluidState getFluidState(BlockPos pos) {
            return this.getBlockState(pos).getFluidState();
        }

        @Override
        public int getHeight() {
            return 1024;
        }

        @Override
        public int getBottomY() {
            return -512;
        }
    }
}
