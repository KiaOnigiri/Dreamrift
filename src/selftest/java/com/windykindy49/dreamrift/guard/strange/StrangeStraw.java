package com.windykindy49.dreamrift.guard.strange;

import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** What the pictures and the sittings need to know of a scarecrow. */
public final class StrangeStraw {
    private StrangeStraw() {
    }

    /** One that is set up here by somebody. */
    public static void stand(ServerWorld w, BlockPos pos, Direction facing, UUID by) {
        ScarecrowBlock.stand(w, pos, facing).put(w, by);
    }

    /** It has waited long enough, and goes for the next. */
    public static void ready(ServerWorld w, BlockPos pos) {
        write(w, pos, n -> n.putLong("Ready", 0L));
    }

    /** On its poles, in such a way. */
    public static void rests(ServerWorld w, BlockPos pos, int pose, float head) {
        ScarecrowEntity s = ScarecrowBlock.entity(w, pos);
        write(w, pos, n -> n.put("Look", new ScarecrowEntity.Look(false, Vec3d.ofBottomCenter(pos), s.getCachedState().get(ScarecrowBlock.FACING).asRotation(), pose, head).write()));
    }

    /** Off them, on that spot, with straw about it or without. */
    public static void goes(ServerWorld w, BlockPos pos, Vec3d at, float yaw, int pose, boolean straw) {
        write(w, pos, n -> {
            n.put("Look", new ScarecrowEntity.Look(true, at, yaw, pose, 0.0F).write());
            if (straw) {
                n.putDouble("StrawX", at.x);
                n.putDouble("StrawY", at.y);
                n.putDouble("StrawZ", at.z);
            }
        });
    }

    private static void write(ServerWorld w, BlockPos pos, java.util.function.Consumer<NbtCompound> what) {
        ScarecrowEntity s = ScarecrowBlock.entity(w, pos);
        NbtCompound n = s.createNbt();
        what.accept(n);
        s.readNbt(n);
        s.tell();
    }

    public static boolean out(ServerWorld w, BlockPos pos) {
        return ScarecrowBlock.entity(w, pos).out();
    }

    public static Vec3d where(ServerWorld w, BlockPos pos) {
        return ScarecrowBlock.entity(w, pos).look().at();
    }

    public static boolean wild(ServerWorld w, BlockPos pos) {
        return ScarecrowBlock.entity(w, pos).wild();
    }
}
