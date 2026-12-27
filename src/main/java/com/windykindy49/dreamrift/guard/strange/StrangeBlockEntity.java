package com.windykindy49.dreamrift.guard.strange;

import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Rules;
import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.guard.Muster;
import com.windykindy49.dreamrift.guard.watch.Owls;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

/** What the strange ones have in common: whose each of them is, whether it is awake, how far it sees, and its line on the roll. */
abstract class StrangeBlockEntity extends BlockEntity {
    private UUID owner;
    /** It does nothing at all: a boss is about, there is nobody near for it to guard, or this is a nightmare, or a dream that is not its master's own. */
    private boolean sleeps, dozes;
    /** How much farther than others it notices somebody: its master has got the better of the Night Terror. */
    private double keen = 1.0;

    StrangeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public final UUID owner() {
        return this.owner;
    }

    final void setOwner(UUID owner) {
        this.owner = owner;
        this.markDirty();
    }

    public final boolean sleeps() {
        return this.sleeps;
    }

    final double keen() {
        return this.keen;
    }

    /** Where it looks from. */
    abstract Vec3d eyes();

    /** One that nobody has set there, and that lies where it always has: it is no guard, and nothing about guards holds for it. */
    boolean wild() {
        return false;
    }

    /** Puts itself on the roll, if that is its place. Said again and again, it changes nothing. */
    abstract void enroll(ServerWorld world);

    /** It has just fallen asleep: whatever it was at is over. */
    abstract void lies(ServerWorld world);

    /** Once a tick, before anything else: whether it does anything at all. */
    final boolean stirs(ServerWorld world, long now) {
        if (this.wild()) {
            return true;
        }
        boolean hushed = Foes.hushed(world, this.eyes());
        if (!hushed && now % 10 == 0) {
            if (Owls.dreamt(world)) {
                // what one has at home one has in one's dream of it as well; but it has no eyes for a nightmare, and does not wake in anybody else's dream
                ServerPlayerEntity host = Owls.dreamer(world, this.pos);
                this.owner = host == null ? null : host.getUuid();
                this.dozes = host == null || !DreamerState.of(host).nightmare.isEmpty();
            } else {
                this.enroll(world);
                this.dozes = !Muster.attended(world, this.eyes(), this.owner);
            }
            this.keen = Muster.sight(world.getServer(), this.owner);
        }
        boolean sleeps = hushed || this.dozes;
        if (sleeps != this.sleeps) {
            this.sleeps = sleeps;
            if (sleeps) {
                this.lies(world);
            }
            this.tell();
        }
        return !sleeps;
    }

    /** Whether players may be harmed here at all. */
    static boolean fair(MinecraftServer server) {
        return server.isPvpEnabled() && Rules.mode() != Rules.Mode.PEACEFUL;
    }

    /** Has everybody who sees it know how it is. */
    final void tell() {
        this.markDirty();
        if (this.world instanceof ServerWorld w) {
            w.updateListeners(this.pos, this.getCachedState(), this.getCachedState(), Block.NOTIFY_LISTENERS);
        }
    }

    /** Whether it has somebody before its eyes, whole or in part. */
    static boolean sees(ServerWorld world, Vec3d eyes, LivingEntity e) {
        for (double h : new double[]{e.getStandingEyeHeight(), e.getHeight() * 0.4}) {
            if (world.raycast(new RaycastContext(eyes, e.getPos().add(0.0, h, 0.0), RaycastContext.ShapeType.VISUAL, RaycastContext.FluidHandling.NONE, e)).getType() == HitResult.Type.MISS) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        if (this.owner != null) {
            nbt.putUuid("Owner", this.owner);
        }
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.containsUuid("Owner")) {
            this.owner = nbt.getUuid("Owner");
        }
        if (nbt.contains("Sleeps")) {
            this.sleeps = nbt.getBoolean("Sleeps");
        }
    }

    /** What whoever sees it has to know. */
    @Override
    public NbtCompound toInitialChunkDataNbt() {
        NbtCompound n = new NbtCompound();
        n.putBoolean("Sleeps", this.sleeps);
        return n;
    }

    @Override
    public Packet<ClientPlayPacketListener> toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }
}
