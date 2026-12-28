package com.windykindy49.dreamrift.quiet;

import com.windykindy49.dreamrift.core.Compat;
import com.windykindy49.dreamrift.quiet.entity.WardEntity;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** A thing that needs a quiet night: a candle that is to burn till morning, an egg out of a dream, a bed of plants. It has no ears, and nobody need tread softly by it; but there are other ways to lose each of them. */
public abstract class Thing extends Ward {
    /** How well it stands with it when a watch begins, out of a hundred. */
    public static double BEGINS = 74.0;

    /** What stands there in the waking world. */
    final BlockState was;
    /** Whoever has stood by it to the end first of all. */
    UUID by;
    float has = (float)BEGINS;
    int calm;

    Thing(ServerWorld from, BlockPos home) {
        this(id(from, home), from, home);
    }

    /** What stands there is known by where it stands. */
    static UUID id(ServerWorld from, BlockPos home) {
        return UUID.nameUUIDFromBytes((from.getRegistryKey().getValue() + " " + home.asLong()).getBytes(StandardCharsets.UTF_8));
    }

    Thing(UUID id, ServerWorld from, BlockPos home) {
        super(id, from, home);
        this.was = from.getBlockState(home);
        this.name = this.was.getBlock().getName();
    }

    /** The nearest thing about a chair that one may sit by: an egg before a cocoon, a forge that waits before a candle, and a candle before a bed of plants; and if there is nothing of the kind, a sack that somebody sleeps on. */
    static Thing by(ServerWorld world, BlockPos chair, ServerPlayerEntity who) {
        BlockPos best = null;
        double least = Double.MAX_VALUE;
        int kind = -1;
        for (BlockPos p : BlockPos.iterate(chair.add(-BY, -1, -BY), chair.add(BY, 2, BY))) {
            BlockState s = world.getBlockState(p);
            int is = s.isAir() ? -1 : Egg.is(s) ? 0 : Silk.is(s) ? 1 : Heat.is(world, p, s, who) ? 2 : Flame.is(s) ? 3 : Patch.is(s) ? 4 : -1;
            double far = p.getSquaredDistance(chair) + is * 1000.0;
            if (is >= 0 && far < least && !Compat.guarded(world, p, who)) {
                least = far;
                best = p.toImmutable();
                kind = is;
            }
        }
        return switch (kind) {
            case 0 -> new Egg(world, best);
            case 1 -> new Silk(world, best);
            case 2 -> new Heat(world, best);
            case 3 -> new Flame(world, best);
            case 4 -> Patch.about(world, best, chair, who);
            default -> Sack.by(world, chair, who);
        };
    }

    @Override
    int stage() {
        return 1;
    }

    @Override
    void gives(ServerPlayerEntity to, com.windykindy49.dreamrift.core.Dreamer d) {
        if (this.by == null) {
            this.by = to.getUuid();
        }
    }

    /** Whose it is, what comes out of it in the morning. */
    UUID whose() {
        return this.by != null ? this.by : this.duty.stayer;
    }

    /** What it is on the island: only its shape, and its light. The thing itself is drawn by whoever looks, since it changes. */
    @Override
    void prepare(Island land, ServerWorld from) {
        land.put(this.home, QuietThings.VIGIL.getDefaultState());
    }

    /** All round it: on the floor, if it stands on something that is no higher than a table. */
    @Override
    int[] goals(Island land) {
        List<Integer> out = new ArrayList<>(), air = new ArrayList<>();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                for (int dy = 0; dy >= -2; dy--) {
                    int at = land.index(land.here.add(dx, dy, dz));
                    if (at < Field.LAYER || (land.ground[at] & Field.PASS) == 0) {
                        break;
                    }
                    if (dy == 0) {
                        air.add(at);
                    }
                    if ((land.ground[at] & Field.SELF) != 0 || (land.ground[at - Field.LAYER] & Field.TOP) != 0) {
                        out.add(at);
                        break;
                    }
                }
            }
        }
        List<Integer> all = !out.isEmpty() ? out : !air.isEmpty() ? air : List.of(land.index(land.here));
        return all.stream().mapToInt(Integer::intValue).toArray();
    }

    /** What it looks like, for whoever draws it; and which way it faces. */
    NbtCompound looks() {
        NbtCompound looks = new NbtCompound();
        looks.put("state", NbtHelper.fromBlockState(this.was));
        return looks;
    }

    Direction side() {
        return Direction.NORTH;
    }

    /** As much light as it gives, so light it is about it. */
    void shines() {
        BlockPos here = this.duty.island.here;
        BlockState s = this.duty.world.getBlockState(here);
        int now = this.has > 60.0F ? 3 : this.has > 34.0F ? 2 : this.has > 12.0F ? 1 : 0;
        if (s.isOf(QuietThings.VIGIL) && s.get(com.windykindy49.dreamrift.quiet.block.VigilBlock.BRIGHT) != now) {
            this.duty.world.setBlockState(here, s.with(com.windykindy49.dreamrift.quiet.block.VigilBlock.BRIGHT, now));
        }
    }

    /** Something that has been carried off from it is brought back, if this one has any: one handful after another. True while they are at it. */
    boolean returns(ServerPlayerEntity by, net.minecraft.item.Item what, int ticks, double much) {
        int had = by.getInventory().count(what);
        if (had == 0) {
            return false;
        }
        if (ticks % 8 != 2) {
            return ticks % 8 > 2;
        }
        by.getInventory().remove(s -> s.isOf(what), 1, by.playerScreenHandler.getCraftingInput());
        this.lose(-much);
        QuietLearn.grant(by, "returned");
        return true;
    }

    /** What a thief has let fall is there for whoever comes to where it lies, however full their pockets are: what is of the least use there makes room for it. */
    void lifts(net.minecraft.item.Item what) {
        if (this.duty.ticks % 4 != 0) {
            return;
        }
        for (ServerPlayerEntity p : this.duty.inside()) {
            if (p.getInventory().getEmptySlot() >= 0 || p.getInventory().getOccupiedSlotWithRoomForStack(new net.minecraft.item.ItemStack(what)) >= 0) {
                // (then they pick it up like anything else)
                continue;
            }
            for (net.minecraft.entity.ItemEntity e : this.duty.world.getEntitiesByClass(net.minecraft.entity.ItemEntity.class, p.getBoundingBox().expand(1.0, 0.5, 1.0), e -> e.isAlive() && !e.cannotPickup() && e.getStack().isOf(what))) {
                net.minecraft.item.ItemStack s = e.getStack().copy();
                Pockets.gives(p, s);
                if (s.isEmpty()) {
                    p.sendPickup(e, e.getStack().getCount());
                    e.discard();
                }
            }
        }
    }

    /** It is set down, of this kind. */
    void shows(ServerWorld into, int kind) {
        Vec3d at = Vec3d.ofBottomCenter(this.duty.island.here);
        this.shown = new WardEntity(QuietThings.WARD, into);
        this.shown.is(kind, this.looks(), -1, this.side());
        this.shown.refreshPositionAndAngles(at.x, at.y, at.z, 0.0F, 0.0F);
        this.shown.ward = this;
        into.spawnEntity(this.shown);
        this.shown.depth(this.left());
    }

    void lose(double much) {
        this.has = (float)MathHelper.clamp(this.has - much, 0.0, 100.0);
    }

    @Override
    void soothed(float much) {
        this.lose(-much);
    }

    @Override
    public void beset(float harm) {
        this.calm = 0;
        this.lose(harm);
    }

    @Override
    void crowed(int time, int of) {
        this.calm = 0;
        this.has = time >= of ? 0.0F : MathHelper.clamp(Math.min(this.has - 18.0F, 100.0F * (of - time) / of - 6.0F), 5.0F, 100.0F);
        this.shown.stir();
    }

    @Override
    float left() {
        return this.has / 100.0F;
    }
}
