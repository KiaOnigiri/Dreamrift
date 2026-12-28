package com.windykindy49.dreamrift.quiet;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.until;

import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.DevWakingDoor;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.quiet.entity.SeatEntity;
import com.windykindy49.dreamrift.quiet.entity.WardEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Blocks;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.village.VillagerProfession;

/** The checks of the quiet hour. q1: the way in, what is there, how it is heard, how one gets out. q2: the ways to the bed, in five houses. q3: a whole night, two at once, and every way it can break off. q4: how whoever comes can be kept from it by whatever stands in their way. q5: those who come after midnight. q6: he who ends the night. q7: things that need a quiet night. q8: what of it there is in the waking world. q9: that walls are nothing to those who come, and nothing on the island gives way; and that nobody has two nights in one, or anything twice. q10: five minutes more. q11: somebody of iron, a friend, and oneself. q12: him under the sculk. q13: a forge, a sack and a cocoon. q14: what whoever stands guard learns by it. */
public final class DevQuiet {
    static ServerWorld ow;
    private static final java.util.List<ServerPlayerEntity> GUESTS = new java.util.ArrayList<>();

    private DevQuiet() {
    }

    static void note(String words) {
        Dreamrift.LOG.info("SELFTEST note: " + words);
    }

    static void name(String what) {
        after(1, () -> note("gone through " + what));
    }

    public static void script(MinecraftServer server, Set<String> skip) {
        ow = server.getOverworld();
        after(1, () -> {
            Firm.open = true;
            // (that is looked at by itself)
            Duty.FIVE = 0;
        });
        String bot = System.getProperty("dreamrift.quiet.bot");
        if (bot != null) {
            // (no check, but a look at how hard it is)
            DevQuietBot.script(server, bot);
        }
        if (!skip.contains("q1")) {
            DevQuietIn.script(server);
            name("q1");
        }
        if (!skip.contains("q2")) {
            DevQuietWays.script(server);
            name("q2");
        }
        if (!skip.contains("q3")) {
            DevQuietNight.script(server);
            name("q3");
        }
        if (!skip.contains("q4")) {
            DevQuietMinds.script(server);
            name("q4");
        }
        if (!skip.contains("q5")) {
            DevQuietFoes.script(server);
            name("q5");
        }
        if (!skip.contains("q6")) {
            DevQuietCock.script(server);
            name("q6");
        }
        if (!skip.contains("q7")) {
            DevQuietThings.script(server);
            name("q7");
        }
        if (!skip.contains("q8")) {
            DevQuietHome.script(server);
            name("q8");
        }
        if (!skip.contains("q9")) {
            DevQuietFirm.script(server);
            name("q9");
        }
        if (!skip.contains("q10")) {
            DevQuietMore.script(server);
            name("q10");
        }
        if (!skip.contains("q11")) {
            DevQuietFolk.script(server);
            name("q11");
        }
        if (!skip.contains("q12")) {
            DevQuietBelow.script(server);
            name("q12");
        }
        if (!skip.contains("q13")) {
            DevQuietGoods.script(server);
            name("q13");
        }
        if (!skip.contains("q14")) {
            DevQuietStripes.script(server);
            name("q14");
        }
        after(1, () -> {
            Firm.open = false;
            Duty.FIVE = 1;
            GUESTS.forEach(p -> {
                if (!p.isDisconnected() && server.getPlayerManager().getPlayerList().contains(p)) {
                    server.getPlayerManager().remove(p);
                }
            });
        });
    }

    /** Somebody who has slept by a headboard once. */
    static ServerPlayerEntity guest(MinecraftServer server, String name, BlockPos at) {
        ServerPlayerEntity p = DevWakingDoor.fake(server, name);
        GUESTS.add(p);
        Dreamer d = DreamerState.of(p);
        d.awakened = true;
        d.rank = Dreamer.RANK_SLEEPER;
        p.teleport(ow, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 90.0F, 10.0F);
        return p;
    }

    static String pockets(ServerPlayerEntity p) {
        return p.getInventory().writeNbt(new NbtList()).toString();
    }

    static void sit(ServerPlayerEntity p, BlockPos chair) {
        // (here one and the same sleeper has many nights in one)
        Tonight.forgets(ow);
        SeatEntity.sit(p, chair, ow.getBlockState(chair).get(com.windykindy49.dreamrift.quiet.block.ChairBlock.FACING).asRotation());
    }

    static boolean in(ServerPlayerEntity p) {
        return QuietWorld.is(p.getWorld());
    }
}
