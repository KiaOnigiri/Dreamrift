package com.windykindy49.dreamrift.bed.other;

import com.windykindy49.dreamrift.bed.BedNet;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.block.BedBlocks;
import com.windykindy49.dreamrift.bed.item.Toys5;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Sheet;
import com.windykindy49.dreamrift.waking.Lucid;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.WorldChunk;

/**
 * A place one gets to out of one's own room, and what goes on there: the room of another child, or a book. It is drawn anew each time, aside of the game, and laid out while whoever goes there
 * still has the dark of the way before their eyes. While nobody is in it, it stands still; and when one wakes it is gone.
 */
public abstract class Away {
    public final MinecraftServer server;
    /** Whose room it is reached from, and which of the places by that room this is. */
    public final int plot, strip;
    /** The sleep it belongs to. */
    public final long sleep;
    protected NightRun.Phase phase = NightRun.Phase.EVENING;
    protected int ticks;
    protected float fear;
    private CompletableFuture<Sheet> drawing;
    private Laying laying;
    private boolean laid, set, gone;
    private int alone, breath;
    private final List<Entity> kept = new ArrayList<>();
    /** Those of them whose corner of the place is not awake yet: they are set down there as soon as it is, for what is set down where nobody looks is gone the next moment. */
    private final List<Entity> late = new ArrayList<>();

    protected Away(MinecraftServer server, int plot, int strip, long sleep) {
        this.server = server;
        this.plot = plot;
        this.strip = strip;
        this.sleep = sleep;
    }

    // ------------------------------------------------------------------ what each of them is
    /** Draws it. It is done aside of the game. */
    protected abstract Sheet draw();

    /** Where one comes in: x, y, z, and which way one looks. */
    protected abstract double[] entry();

    /** All of it is laid: what moves in it is set up. */
    protected abstract void set();

    /** What goes on, each tick somebody is there. */
    protected abstract void goes(List<ServerPlayerEntity> in);

    /** What those who see it are told, beyond how it stands. */
    protected abstract void write(PacketByteBuf buf);

    /** Which it is, for those who see it: 1 the room of another child, 2 and on the books. */
    public abstract int kind();

    /** How long the evening, the dark and the morning last here, in ticks. */
    public abstract int[] lasts();

    protected void joins(ServerPlayerEntity player) {
    }

    // ------------------------------------------------------------------ getting ready
    /** Goes on with it, till one can go in. */
    final boolean ready() {
        Rooms.holds(this.server, this.plot, this.strip, 100);
        if (this.laid) {
            return Rooms.there(this.server, this.plot, this.strip);
        }
        if (this.drawing == null) {
            this.drawing = CompletableFuture.supplyAsync(this::draw);
        }
        if (this.laying == null) {
            if (!this.drawing.isDone()) {
                return false;
            }
            for (Entity e : this.world().getOtherEntities(null, this.box(), e -> !(e instanceof PlayerEntity))) {
                e.discard();
            }
            double[] in = this.entry();
            this.laying = new Laying(this.world(), this.plot, this.strip, this.drawing.join(), in[0], in[2]);
        }
        if (this.laying.tick()) {
            this.laid = true;
            // (the sheet itself is let go of: it is a great piece of paper)
            this.laying = null;
            this.drawing = null;
        }
        return false;
    }

    final Box box() {
        return new Box(this.at(-6.0, -16.0, 80.0), this.at(260.0, 140.0, 300.0)).union(new Box(this.at(-6.0, -16.0, -6.0), this.at(260.0, 140.0, 80.0)));
    }

    // ------------------------------------------------------------------ where things are
    public final ServerWorld world() {
        return Rooms.world(this.server);
    }

    public final BlockPos pos(int x, int y, int z) {
        return Rooms.pos(this.plot, this.strip, x, y, z);
    }

    public final Vec3d at(double x, double y, double z) {
        return Rooms.at(this.plot, this.strip, x, y, z);
    }

    public final List<ServerPlayerEntity> players() {
        List<ServerPlayerEntity> in = new ArrayList<>();
        for (ServerPlayerEntity p : this.world().getPlayers()) {
            if (Rooms.plotAt(p.getX()) == this.plot && Rooms.strip(p.getZ()) == this.strip && p.isAlive()) {
                in.add(p);
            }
        }
        return in;
    }

    public final NightRun.Phase phase() {
        return this.phase;
    }

    public final int ticks() {
        return this.ticks;
    }

    public final float fear() {
        return this.fear;
    }

    public final void frighten(float by) {
        if (this.phase == NightRun.Phase.DARK || by < 0.0F) {
            this.fear = Math.max(0.0F, Math.min(100.0F, this.fear + by));
        }
    }

    /** It belongs to the place, and goes with it. */
    public final <T extends Entity> T keep(T e, double x, double y, double z, float yaw) {
        Vec3d p = this.at(x, y, z);
        e.refreshPositionAndAngles(p.x, p.y, p.z, yaw, 0.0F);
        this.kept.add(e);
        if (!this.wakes(e)) {
            this.late.add(e);
        }
        return e;
    }

    private boolean wakes(Entity e) {
        return e.isRemoved() || this.world().shouldTickEntity(e.getBlockPos()) && this.world().spawnEntity(e);
    }

    /** Whether everything that belongs to the place is there. */
    public final boolean whole() {
        return this.set && this.late.isEmpty();
    }

    /** What somebody has thrown here goes with the place as well. */
    public final void adopt(Entity e) {
        this.kept.add(e);
    }

    // ------------------------------------------------------------------ in and out
    final void join(ServerPlayerEntity player) {
        this.alone = 0;
        if (!this.set) {
            this.set = true;
            this.set();
        }
        this.tell(player);
        this.joins(player);
    }

    /** Whether nobody has been here for a while. */
    final boolean empty() {
        return this.alone > 100;
    }

    /** It is over, and nobody comes here again in this sleep. */
    public final boolean gone() {
        return this.gone;
    }

    protected final void ends() {
        this.gone = true;
    }

    void close() {
        this.kept.forEach(Entity::discard);
        this.kept.clear();
        this.late.clear();
        this.set = false;
    }

    /** What lies about here belongs to somebody, and so does what has been set up: whoever goes last takes it along. The next time all of this is drawn anew. */
    final void sweeps(ServerPlayerEntity player) {
        ServerWorld world = this.world();
        Box all = this.box();
        // what has been built comes down first, and lies there with what was in it
        for (int cx = MathHelper.floor(all.minX) >> 4; cx <= MathHelper.floor(all.maxX) >> 4; cx++) {
            for (int cz = MathHelper.floor(all.minZ) >> 4; cz <= MathHelper.floor(all.maxZ) >> 4; cz++) {
                WorldChunk c = world.getChunkManager().getWorldChunk(cx, cz);
                for (int i = 0; c != null && i < c.countVerticalSections(); i++) {
                    if (!c.getSection(i).isEmpty() && c.getSection(i).hasAny(Away::built)) {
                        BlockPos o = new BlockPos(cx << 4, c.sectionIndexToCoord(i) << 4, cz << 4);
                        for (BlockPos p : BlockPos.iterate(o, o.add(15, 15, 15))) {
                            if (built(world.getBlockState(p))) {
                                world.breakBlock(p.toImmutable(), true, player);
                            }
                        }
                    }
                }
            }
        }
        for (Entity e : world.getOtherEntities(null, all, e -> !(e instanceof PlayerEntity) && !e.isRemoved() && !this.kept.contains(e))) {
            List<ItemStack> was = Toys5.up(e);
            if (!was.isEmpty()) {
                e.discard();
                was.forEach(s -> this.gives(player, s.copy()));
            }
        }
    }

    /** Whether this is somebody's own: nothing of the place itself can be broken. */
    private static boolean built(BlockState s) {
        return !s.isAir() && s.getBlock().getHardness() >= 0.0F && !s.isOf(BedBlocks.TIDE);
    }

    /** Into their pockets; and if those are full it lies in the room they come from, where they went out of it. */
    private void gives(ServerPlayerEntity player, ItemStack what) {
        if (!what.isEmpty() && !player.getInventory().insertStack(what)) {
            double[] to = Elsewhere.stood(player, this.plot);
            Vec3d at = Rooms.at(this.plot, to[0], to[1] + 0.2, to[2]);
            this.world().spawnEntity(new ItemEntity(this.world(), at.x, at.y, at.z, what, 0.0, 0.0, 0.0));
        }
    }

    private int stood;

    final void tick() {
        if (this.set && !this.gone) {
            // (all of it stays awake, to its farthest corner, and also while one has gone back for a moment)
            Rooms.holds(this.server, this.plot, this.strip, 100);
            this.late.removeIf(this::wakes);
        }
        List<ServerPlayerEntity> in = this.players();
        if (in.isEmpty()) {
            this.alone++;
            return;
        }
        this.alone = 0;
        Rooms.keep(this.server, this.plot, 100);
        for (ServerPlayerEntity p : in) {
            if (Lucid.active(p)) {
                // somebody stands still in the middle of the dream and knows it for one: so does the night
                if (++this.stood % 10 == 0) {
                    this.tell();
                }
                return;
            }
        }
        this.ticks++;
        this.goes(in);
        if (!this.gone && this.ticks % 10 == 0) {
            this.tell();
        }
    }

    /** Breath, the shorter the more afraid. Gives how far through one it is, 0 to 1. */
    protected final float breathes(SoundEvent in, SoundEvent out, Vec3d where) {
        int whole = (int)(88.0F - 46.0F * this.fear / 100.0F);
        this.breath++;
        if (this.breath == 1 && in != null) {
            this.sound(in, where, 5.0F, 1.0F + this.fear * 0.0035F);
        } else if (this.breath == whole * 45 / 100 && out != null) {
            this.sound(out, where, 5.0F, 1.0F + this.fear * 0.0035F);
        } else if (this.breath >= whole) {
            this.breath = 0;
        }
        return this.breathing();
    }

    public final float breathing() {
        return Math.min(1.0F, this.breath / Math.max(1.0F, 88.0F - 46.0F * this.fear / 100.0F));
    }

    public final void tell() {
        for (ServerPlayerEntity p : this.players()) {
            this.tell(p);
        }
    }

    final void tell(ServerPlayerEntity player) {
        BedNet.away(player, this);
    }

    /** What is told to those who see it, of its own. */
    public final void told(PacketByteBuf buf) {
        this.write(buf);
    }

    public final void sound(SoundEvent what, Vec3d where, float loud, float pitch) {
        this.world().playSound(null, where.x, where.y, where.z, what, SoundCategory.AMBIENT, loud, pitch);
    }

    /** For whoever stages a picture of it, and for the tests. */
    public void stand(NightRun.Phase phase, int ticks, float fear) {
        this.phase = phase;
        this.ticks = ticks;
        this.fear = fear;
        this.tell();
    }
}
