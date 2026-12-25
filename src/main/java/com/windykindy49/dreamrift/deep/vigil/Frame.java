package com.windykindy49.dreamrift.deep.vigil;

import com.windykindy49.dreamrift.deep.Ocean;
import com.windykindy49.dreamrift.deep.Sleeper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * The three places where one meets the sleepless one. The first is the face as it lies at the bottom. Then he turns his head, and the same face stands on its side like a wall: his eyes one over the other, his
 * lashes like trunks over the dark. The third is inside the eye that has been forced half open. A spot of the face is told as {@link Sleeper} tells it, u and v and how high over it; this says where that is.
 */
public final class Frame {
    public static final int FACE = 0, WALL = 1, WITHIN = 2;
    /** Where the wall stands, told from the chain: where the skin of it would be if it were flat; and how high the middle of the face is there. How low and how high that wall is laid. */
    public static final int WALL_X = 900, WALL_Y = -432, WALL_Z = 0, WALL_LOW = -480, WALL_HIGH = -373;
    /** The middle of the eye, told from the chain, and how wide it is inside, half of it. */
    public static final int EYE_X = 1300, EYE_Y = -424, EYE_Z = 0;
    public static final double EYE_R = 27.0;
    /** The eye it is about: the one nearer to the chain. In u, as Sleeper.EYE_U is for either. */
    public static final double U = -Sleeper.EYE_U, V = Sleeper.EYE_V;

    private Frame() {
    }

    /** Which of the three a place is in, by how far it is from the chain. */
    public static int at(Ocean ocean, double x) {
        double dx = x - ocean.x();
        return dx > (WALL_X + EYE_X) / 2.0 ? WITHIN : dx > 520.0 ? WALL : FACE;
    }

    /** The outermost corner of the skin at a spot of the face, h blocks over the bed. In the eye the spot is told from the middle of the pupil, and h goes inwards. */
    public static Vec3d spot(Ocean ocean, int frame, double u, double v, double h) {
        return switch (frame) {
            case FACE -> new Vec3d(ocean.x() + Sleeper.X + u + 0.5, Sleeper.BED + h + 1.0, ocean.z() + Sleeper.Z + v + 0.5);
            case WALL -> new Vec3d(ocean.x() + WALL_X - h, WALL_Y - u + 0.5, ocean.z() + WALL_Z - v + 0.5);
            default -> new Vec3d(ocean.x() + EYE_X + 0.5 - EYE_R + h, EYE_Y - u + 0.5, ocean.z() + EYE_Z + v + 0.5);
        };
    }

    /** The same for a way and not a spot. */
    public static Vec3d way(int frame, double du, double dv, double dh) {
        return switch (frame) {
            case FACE -> new Vec3d(du, dh, dv);
            case WALL -> new Vec3d(-dh, -du, -dv);
            default -> new Vec3d(dh, -du, dv);
        };
    }

    /** The block of a column of the face that is so many blocks over the bed. */
    public static BlockPos block(Ocean ocean, int frame, int u, int v, int h) {
        return frame == FACE ? new BlockPos(ocean.x() + Sleeper.X + u, Sleeper.BED + h, ocean.z() + Sleeper.Z + v) : new BlockPos(ocean.x() + WALL_X - h, WALL_Y - u, ocean.z() + WALL_Z - v);
    }

    /** The middle of the eye the whole is about: on the lid, or in the eye in its middle. */
    public static Vec3d middle(Ocean ocean, int frame) {
        return frame == WITHIN ? new Vec3d(ocean.x() + EYE_X + 0.5, EYE_Y + 0.5, ocean.z() + EYE_Z + 0.5) : spot(ocean, frame, U, V, TOP);
    }

    /** How high the middle of a lid stands over the bed. */
    public static final double TOP = Sleeper.face(U, V, 0.0);

    /** Where whoever comes there comes out, the first, the second and so on of them; and which way they look, in degrees. */
    public static Vec3d comes(Ocean ocean, int frame, int number) {
        double off = (number + 1) / 2 * 3.0 * (number % 2 == 0 ? 1 : -1);
        return switch (frame) {
            case FACE -> spot(ocean, FACE, U + 4.0 + off, V + 30.0, 30.0);
            case WALL -> spot(ocean, WALL, U + off, V + 13.0, TOP + 14.0);
            default -> middle(ocean, WITHIN).add(14.0, -4.0, off);
        };
    }

    public static float looks(int frame) {
        return frame == FACE ? 180.0F : frame == WALL ? -90.0F : 90.0F;
    }
}
