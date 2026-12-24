package com.windykindy49.dreamrift.waking;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** A stretch of somebody's doings, tick after tick: where they are, which way they look, and what they do with their hands. In the coordinates of the home. */
final class Track {
    static final int SNEAKS = 1, RUNS = 2, SWINGS = 4, USES = 8, AIR = 16;

    /** One thing done at one tick. */
    record Act(Kind kind, BlockPos at, BlockState state, ItemStack with) {
    }

    enum Kind {
        /** A chest, a barrel or the like is opened, and shut. */
        OPEN, SHUT,
        /** A door, a gate or a trapdoor goes from one to the other. */
        LEAF,
        /** A lever, a button, a workbench: something one lays a hand on. */
        TOUCH, BREAK, PLACE,
        /** Something is in the hand now, or in the other. */
        HOLD, HOLD_OTHER,
        EAT,
        /** A beast is stroked, or fed; somebody is spoken to; somebody is struck. */
        PET, FEED, TALK, HIT
    }

    final List<Vec3d> pos = new ArrayList<>();
    final List<float[]> look = new ArrayList<>();
    final List<Byte> how = new ArrayList<>();
    final Map<Integer, List<Act>> acts = new HashMap<>();

    int ticks() {
        return this.pos.size();
    }

    void add(Vec3d at, float yaw, float pitch, int how) {
        this.pos.add(at);
        this.look.add(new float[]{yaw, pitch});
        this.how.add((byte)how);
    }

    void act(int tick, Act act) {
        this.acts.computeIfAbsent(tick, k -> new ArrayList<>()).add(act);
    }

    void act(int tick, Kind kind, BlockPos at) {
        this.act(tick, new Act(kind, at, Blocks.AIR.getDefaultState(), ItemStack.EMPTY));
    }

    Vec3d last() {
        return this.pos.get(this.pos.size() - 1);
    }

    float yaw(int tick) {
        return this.look.get(tick)[0];
    }

    float pitch(int tick) {
        return this.look.get(tick)[1];
    }

    /** One stands for a while, and turns to look at this. */
    void stay(int ticks, Vec3d at) {
        Vec3d here = this.last();
        float yaw = this.yaw(this.ticks() - 1), pitch = this.pitch(this.ticks() - 1);
        for (int i = 0; i < ticks; i++) {
            if (at != null) {
                Vec3d eye = here.add(0.0, 1.62, 0.0);
                yaw = Way.turn(yaw, Way.yaw(eye, at), 14.0F);
                pitch = Way.turn(pitch, Way.pitch(eye, at), 9.0F);
            }
            this.add(here, yaw, pitch, 0);
        }
    }

    /** One goes along these spots, looking where one goes. */
    void go(Home h, List<BlockPos> way, double pace) {
        List<Vec3d> steps = Way.walk(h, way, pace);
        float yaw = this.ticks() == 0 ? steps.size() < 2 ? 0.0F : Way.yaw(steps.get(0), steps.get(1)) : this.yaw(this.ticks() - 1), pitch = this.ticks() == 0 ? 0.0F : this.pitch(this.ticks() - 1);
        for (int i = 0; i < steps.size(); i++) {
            // one looks a few steps ahead of one's feet
            Vec3d ahead = steps.get(Math.min(steps.size() - 1, i + 7));
            if (ahead.subtract(steps.get(i)).horizontalLengthSquared() > 0.04) {
                yaw = Way.turn(yaw, Way.yaw(steps.get(i), ahead), 11.0F);
            }
            pitch = Way.turn(pitch, 6.0F, 3.0F);
            this.add(steps.get(i), yaw, pitch, 0);
        }
    }
}
