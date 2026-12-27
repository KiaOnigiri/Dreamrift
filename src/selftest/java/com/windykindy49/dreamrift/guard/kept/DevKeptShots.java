package com.windykindy49.dreamrift.guard.kept;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.guard.night.DevGuardShots;
import net.minecraft.client.MinecraftClient;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

/** Words for pictures of what has to be kept for one night. Never shipped. */
public final class DevKeptShots {
    private DevKeptShots() {
    }

    public static boolean act(MinecraftClient client, String[] a, String whole) {
        switch (a[0]) {
            // gfall dx dz yaw: a star comes down there, out of that quarter of the sky
            case "gfall" -> DevGuardShots.server(client, (s, p) -> {
                ServerWorld w = s.getOverworld();
                DreamerState.of(p).awakened = true;
                FallenStar.FIRST = 1000000;
                FallenStar star = FallenStar.of(s);
                star.falls(w, DevGuardShots.base().add(Integer.parseInt(a[1]), -1, Integer.parseInt(a[2])));
                if (star.seen() != null) {
                    star.seen().setYaw(Float.parseFloat(a[3]));
                    star.seen().prevYaw = star.seen().getYaw();
                }
            });
            // gleft n: so much of it is left; gcomes n: a lot of those who come so late, for the star or, "flower", for that
            case "gleft" -> DevGuardShots.server(client, (s, p) -> {
                FallenStar star = FallenStar.of(s);
                star.takes(Math.max(0, star.left() - Integer.parseInt(a[1])));
            });
            case "gcomes" -> DevGuardShots.server(client, (s, p) -> {
                ServerWorld w = s.getOverworld();
                if (whole.contains(" flower")) {
                    for (BlockPos q : BlockPos.iterate(DevGuardShots.base().add(-12, -3, -12), DevGuardShots.base().add(12, 6, 12))) {
                        if (w.getBlockEntity(q) instanceof OneNightFlowerEntity e && e.blooms()) {
                            e.comes(w, Integer.parseInt(a[1]));
                        }
                    }
                } else {
                    FallenStar.of(s).comes(w, Integer.parseInt(a[1]));
                }
            });
            // gbloom dx dy dz stage: the flower of one night
            case "gbloom" -> DevGuardShots.server(client, (s, p) -> {
                ServerWorld w = s.getOverworld();
                DreamerState.of(p).awakened = true;
                OneNightFlowerEntity.FIRST = 1000000;
                BlockPos q = DevGuardShots.base().add(Integer.parseInt(a[1]), Integer.parseInt(a[2]), Integer.parseInt(a[3]));
                w.setBlockState(q, KeptThings.FLOWER.getDefaultState().with(OneNightFlower.STAGE, Integer.parseInt(a[4])));
                if (w.getBlockEntity(q) instanceof OneNightFlowerEntity e) {
                    e.planted(p);
                }
            });
            // gloaded: every thief about has something in its sack
            case "gloaded" -> DevGuardShots.server(client, (s, p) -> s.getOverworld().getEntitiesByClass(SackThiefEntity.class, new net.minecraft.util.math.Box(DevGuardShots.base()).expand(60.0), e -> true).forEach(e -> e.loads(true)));
            case "gkept" -> DevGuardShots.server(client, (s, p) -> {
                FallenStar star = FallenStar.of(s);
                Dreamrift.LOG.info("DEEPSHOT the star: phase " + star.phase() + ", left " + star.left() + ", those who come " + (star.comers() == null ? "-" : star.comers().here()) + ", at " + star.ground());
            });
            default -> {
                return false;
            }
        }
        return true;
    }
}
