package com.windykindy49.dreamrift.guard.strange;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.guard.night.DevGuardShots;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** Words for pictures of the two stranger guards. Never shipped. */
public final class DevStrangeShots {
    private DevStrangeShots() {
    }

    public static boolean act(MinecraftClient client, String[] a, String whole) {
        switch (a[0]) {
            // gpin dx dz: the shadow of whoever plays is pinned there, turned as they are
            case "gpin" -> DevGuardShots.server(client, (s, p) -> {
                Dreamer d = DreamerState.of(p);
                NbtCompound n = d.memory.getCompound("waking");
                n.putBoolean("passed", true);
                d.memory.put("waking", n);
                ServerWorld w = s.getOverworld();
                Vec3d at = Vec3d.ofBottomCenter(DevGuardShots.base()).add(Double.parseDouble(a[1]), 0.0, Double.parseDouble(a[2]));
                PinnedShadowEntity shadow = new PinnedShadowEntity(w, at, p, com.windykindy49.dreamrift.guard.night.Grounds.day(w));
                Shadows.pinned(p, shadow, com.windykindy49.dreamrift.guard.night.Grounds.day(w));
                w.spawnEntity(shadow);
                shadow.enters(w);
            });
            // gswing: a blow of theirs
            case "gswing" -> DevGuardShots.server(client, (s, p) -> p.swingHand(net.minecraft.util.Hand.MAIN_HAND, true));
            // gtale dx dy dz <facing> <pages|0>: a stand with a story of so many pages on it
            case "gtale" -> DevGuardShots.server(client, (s, p) -> {
                ServerWorld w = s.getOverworld();
                BlockPos q = DevGuardShots.base().add(Integer.parseInt(a[1]), Integer.parseInt(a[2]), Integer.parseInt(a[3]));
                w.setBlockState(q, StrangeGuards.STORYTELLER.getDefaultState().with(Storyteller.FACING, Direction.byName(a[4])));
                if (w.getBlockEntity(q) instanceof StorytellerEntity e) {
                    e.belongs(p);
                    if (!a[5].equals("0")) {
                        e.takes(DevStrangeGuards.tale("hen", Integer.parseInt(a[5])));
                    }
                }
            });
            default -> {
                return false;
            }
        }
        return true;
    }
}
