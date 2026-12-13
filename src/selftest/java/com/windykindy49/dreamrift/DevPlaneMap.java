package com.windykindy49.dreamrift;

import com.windykindy49.dreamrift.plane.PlaneField;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.Vec3d;

/** Draws the lie of the plane as a picture, to be looked at: streams, the way they run, islands by kind. Run with -Ddreamrift.selftest=planemap. */
final class DevPlaneMap {
    private DevPlaneMap() {
    }

    static void run(MinecraftServer server) {
        try {
            PlaneField.salt = 4242L;
            int size = 1200, x0 = -200, z0 = -200;
            BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
            int streamCells = 0;
            for (int z = 0; z < size; z++) {
                for (int x = 0; x < size; x++) {
                    int wx = x0 + x, wz = z0 + z;
                    int c = 0x0B0C22;
                    if (PlaneField.stream(wx, wz)) {
                        streamCells++;
                        Vec3d f = PlaneField.flow(wx + 0.5, wz + 0.5);
                        // the colour says which way it runs
                        double a = Math.atan2(f.z, f.x);
                        c = java.awt.Color.HSBtoRGB((float)((a + Math.PI) / (Math.PI * 2.0)), 0.55F, f.lengthSquared() < 1.0e-8 ? 0.3F : 1.0F) & 0xFFFFFF;
                    }
                    img.setRGB(x, z, c);
                }
            }
            int islands = 0, apart = 0;
            for (PlaneField.Island i : PlaneField.islands(x0, z0, x0 + size, z0 + size)) {
                islands++;
                boolean touches = false;
                for (int dz = -i.radius() - 2; dz <= i.radius() + 2; dz++) {
                    for (int dx = -i.radius() - 2; dx <= i.radius() + 2; dx++) {
                        int wx = i.x() + dx, wz = i.z() + dz;
                        if (!i.covers(wx, wz)) {
                            continue;
                        }
                        touches |= PlaneField.stream(wx + 1, wz) || PlaneField.stream(wx - 1, wz) || PlaneField.stream(wx, wz + 1) || PlaneField.stream(wx, wz - 1) || PlaneField.stream(wx, wz);
                        int px = wx - x0, pz = wz - z0;
                        if (px >= 0 && pz >= 0 && px < size && pz < size && !PlaneField.stream(wx, wz)) {
                            img.setRGB(px, pz, new int[]{0x3FA34D, 0x9A8FD0, 0x77708A, 0xE0C060}[i.kind()]);
                        }
                    }
                }
                if (!touches) {
                    apart++;
                }
            }
            File out = new File("plane_map.png");
            ImageIO.write(img, "png", out);
            Dreamrift.LOG.info("PLANEMAP written " + out.getAbsolutePath() + " stream share " + streamCells * 100.0 / (size * size) + "% islands " + islands + " not touching a stream " + apart);
        } catch (Exception e) {
            Dreamrift.LOG.error("PLANEMAP failed", e);
        }
        server.stop(false);
    }
}
