package com.windykindy49.dreamrift.waking;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeverBlock;
import net.minecraft.block.WallTorchBlock;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;

/**
 * The five ways to find out whether one is asleep. They are true in every dream of the mod: what is written reads otherwise the second time, a clock
 * has jumped when one looks at it again, a lever does not rule the light, a leap hangs in the air, one's hands are not right. Awake each of them is
 * just what it is. One learns them by making them on purpose in a false morning, one a morning, and each that one has learnt is worth one lucid
 * moment a night ({@link Lucid}).
 */
public final class Checks {
    public static final List<String> FIVE = List.of("read", "clock", "lever", "jump", "hands");
    /** The lights that go their own way after a lever has been thrown in a dream: whose eyes see it, which, till when. */
    private record Light(UUID who, BlockPos at, int from, int until, boolean[] out) {
    }

    private static final List<Light> LIGHTS = new ArrayList<>();
    private static final Map<UUID, int[]> THROWN = new HashMap<>();

    private Checks() {
    }

    static void init() {
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            LIGHTS.clear();
            THROWN.clear();
        });
        ServerTickEvents.END_SERVER_TICK.register(Checks::tick);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> server.execute(() -> tell(handler.player)));
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            // (only what they have thrown themselves, where they are: a shadow they have left at home may be at one there)
            if (hand == Hand.MAIN_HAND && player instanceof ServerPlayerEntity sp && sp.getWorld() == world && world.getBlockState(hit.getBlockPos()).getBlock() instanceof LeverBlock && SleepManager.isAsleep(sp) && Waking.open(DreamerState.of(sp))) {
                thrown(sp, hit.getBlockPos());
            }
            return ActionResult.PASS;
        });
    }

    public static boolean knows(Dreamer d, String check) {
        return WakingData.has(d, "checks", check);
    }

    static int learnt(Dreamer d) {
        return WakingData.words(d, "checks").size();
    }

    /** The player has made one of the checks on purpose. */
    static void made(ServerPlayerEntity player, String check) {
        Dreamer d = DreamerState.of(player);
        Morning m = Morning.in(player);
        if (!FIVE.contains(check) || m == null || m.learnt != null || knows(d, check)) {
            return;
        }
        m.learnt = check;
        WakingData.add(d, "checks", check);
        player.getWorld().playSound(null, player.getBlockPos(), WakingThings.CHECK, SoundCategory.PLAYERS, 0.8F, 1.0F);
        tell(player);
    }

    /** Tells the game of the player what it has to know of all this. */
    static void tell(ServerPlayerEntity player) {
        Dreamer d = DreamerState.peek(player.getServer(), player.getUuid());
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBoolean(Waking.open(d));
        buf.writeBoolean(d != null && d.asleep);
        buf.writeCollection(d == null ? List.of() : WakingData.words(d, "checks"), PacketByteBuf::writeString);
        buf.writeVarInt(d == null ? 0 : Lucid.left(d));
        buf.writeBoolean(Waking.passed(d));
        WakingNet.send(player, WakingNet.STATE, buf);
    }

    // ------------------------------------------------------------------------------------------------ the lever

    private static BlockState dark(BlockState st) {
        if (st.isOf(Blocks.TORCH) || st.isOf(Blocks.SOUL_TORCH)) {
            return Blocks.REDSTONE_TORCH.getDefaultState().with(Properties.LIT, false);
        }
        if (st.isOf(Blocks.WALL_TORCH) || st.isOf(Blocks.SOUL_WALL_TORCH)) {
            return Blocks.REDSTONE_WALL_TORCH.getDefaultState().with(Properties.LIT, false).with(Properties.HORIZONTAL_FACING, st.get(WallTorchBlock.FACING));
        }
        if (st.contains(Properties.LIT)) {
            return st.with(Properties.LIT, !st.get(Properties.LIT));
        }
        return null;
    }

    private static void thrown(ServerPlayerEntity player, BlockPos lever) {
        int now = player.getServer().getTicks();
        List<BlockPos> lights = new ArrayList<>();
        for (BlockPos p : BlockPos.iterate(lever.add(-9, -4, -9), lever.add(9, 6, 9))) {
            BlockState st = player.getWorld().getBlockState(p);
            if ((st.getLuminance() > 5 || st.isOf(Blocks.REDSTONE_LAMP)) && dark(st) != null) {
                lights.add(p.toImmutable());
            }
        }
        java.util.Collections.shuffle(lights, new java.util.Random(player.getRandom().nextLong()));
        int at = now + 5 + player.getRandom().nextInt(8);
        for (BlockPos p : lights.subList(0, Math.min(3, lights.size()))) {
            int lasts = 22 + player.getRandom().nextInt(40);
            LIGHTS.add(new Light(player.getUuid(), p, at, at + lasts, new boolean[1]));
            at += lasts / 2 + player.getRandom().nextInt(14);
        }
        // thrown there and back is a check; thrown once is a lever
        int[] last = THROWN.get(player.getUuid());
        if (last != null && now - last[0] < 160 && !lights.isEmpty()) {
            made(player, "lever");
        }
        THROWN.put(player.getUuid(), new int[]{now});
    }

    private static void tick(MinecraftServer server) {
        LIGHTS.removeIf(l -> {
            ServerPlayerEntity player = server.getPlayerManager().getPlayer(l.who);
            if (player == null || !SleepManager.isAsleep(player)) {
                return true;
            }
            int now = server.getTicks();
            if (now >= l.from && !l.out[0]) {
                l.out[0] = true;
                BlockState other = dark(player.getWorld().getBlockState(l.at));
                if (other != null) {
                    player.networkHandler.sendPacket(new BlockUpdateS2CPacket(l.at, other));
                }
            }
            if (now >= l.until) {
                player.networkHandler.sendPacket(new BlockUpdateS2CPacket(player.getWorld(), l.at));
                return true;
            }
            return false;
        });
    }

    /** For checks: how many lights go their own way now. */
    static int astray() {
        return LIGHTS.size();
    }
}
