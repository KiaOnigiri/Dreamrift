package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.item.MidnightItems;
import com.windykindy49.dreamrift.net.Net;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.plane.PlaneField;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;

/**
 * The constellations: what a dreamer becomes better at. Deeds on the plane and in dreams earn stars; stars light skills in the dream
 * book. There are three constellations of five stars each, lit in order, and the n-th star of a constellation costs n stars: fifteen
 * for the whole of one.
 */
public final class Stars {
    public static final String[] CONSTELLATIONS = {"wanderer", "interpreter", "guardian"};
    public static final int EACH = 5;
    /** How near onirite shows through stone to one who has the last star of the Interpreter. */
    public static final int ORE_REACH = 9;
    /** What each player was last told of the onirite about them, so that it is told again only when it changes. */
    private static final Map<UUID, Integer> ORES_TOLD = new HashMap<>();
    /** On a client: the stars of the one playing, as the server last told them. Bit (constellation * 5 + n - 1) for a lit star. */
    public static int clientMask;

    private Stars() {
    }

    public static void init() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity player = handler.player;
            Dreamer d = DreamerState.peek(server, player.getUuid());
            if (d == null || !d.awakened) {
                return;
            }
            // what was done before there were stars to be had for it
            if (d.count(MidnightItems.WINS) > 0 && d.known.add("starred.boss.terror")) {
                earn(player, "boss");
            }
            for (int k = 1; k <= d.count("fragment_kinds") / 10; k++) {
                if (d.known.add("starred.fragments." + k)) {
                    earn(player, "fragments");
                }
            }
            sync(player);
        });
        // to one who has the first star of the Interpreter a lode of dreams gives a fifth more: every other one, one dream over
        net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, be) -> {
            if (world instanceof ServerWorld sw && state.isOf(ModBlocks.DREAM_LODE) && !player.isCreative() && has(player, "interpreter", 1) && sw.random.nextBoolean()) {
                net.minecraft.block.Block.dropStack(sw, pos, new net.minecraft.item.ItemStack(com.windykindy49.dreamrift.registry.ModItems.DREAM));
            }
        });
        // one who has the last star of the Wanderer calls a whale: crouching, an empty hand laid on the stream
        net.fabricmc.fabric.api.event.player.UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (hand == net.minecraft.util.Hand.MAIN_HAND && player instanceof ServerPlayerEntity sp && player.isSneaking() && player.getMainHandStack().isEmpty()
                && Plane.is(world) && world.getBlockState(hit.getBlockPos()).isOf(ModBlocks.DREAM_GLAZE) && has(sp, "wanderer", 5)) {
                return com.windykindy49.dreamrift.plane.PlaneLife.call(sp) ? net.minecraft.util.ActionResult.SUCCESS : net.minecraft.util.ActionResult.PASS;
            }
            return net.minecraft.util.ActionResult.PASS;
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> ORES_TOLD.remove(handler.player.getUuid()));
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            ServerWorld plane = Plane.world(server);
            if (plane == null || server.getTicks() % 20 != 0) {
                return;
            }
            for (ServerPlayerEntity player : plane.getPlayers()) {
                if (!SleepManager.isDreaming(player)) {
                    continue;
                }
                Dreamer d = DreamerState.of(player);
                // a star for each stretch of the plane one comes to for the first time
                int zone = PlaneField.zone(player.getX(), player.getZ());
                for (int z = 1; z <= zone; z++) {
                    // the Source is a new reach of the streams only to one who is let into it
                    if (z == 3 && !Weaver.is(d)) {
                        continue;
                    }
                    if (d.known.add("starred.zone." + z)) {
                        earn(player, "zone");
                    }
                }
                if (has(d, "interpreter", 5)) {
                    ores(player);
                }
            }
        });
    }

    /** The onirite that lies near a player: what one with the last star of the Interpreter sees through stone. */
    public static List<BlockPos> oresNear(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        List<BlockPos> found = new ArrayList<>();
        BlockPos at = player.getBlockPos();
        for (BlockPos pos : BlockPos.iterate(at.add(-ORE_REACH, -ORE_REACH - 6, -ORE_REACH), at.add(ORE_REACH, 3, ORE_REACH))) {
            if (found.size() < 24 && world.getBlockState(pos).isOf(ModBlocks.ONIRITE_ORE)) {
                found.add(pos.toImmutable());
            }
        }
        return found;
    }

    /** Tells one who has the last star of the Interpreter where onirite lies about them. */
    private static void ores(ServerPlayerEntity player) {
        List<BlockPos> found = oresNear(player);
        int sum = found.hashCode();
        Integer told = ORES_TOLD.put(player.getUuid(), sum);
        if (told == null || told != sum || player.age % 100 < 20) {
            Net.ores(player, found);
        }
    }

    public static boolean has(Dreamer d, String constellation, int n) {
        return d != null && d.known.contains("star." + constellation + "." + n);
    }

    /** Whether this player has lit a star. On a client it is known of the one playing only. */
    public static boolean has(PlayerEntity player, String constellation, int n) {
        if (player instanceof ServerPlayerEntity sp) {
            return has(DreamerState.peek(sp.getServer(), sp.getUuid()), constellation, n);
        }
        if (player == null || !player.getWorld().isClient() || !player.isMainPlayer()) {
            return false;
        }
        for (int c = 0; c < CONSTELLATIONS.length; c++) {
            if (CONSTELLATIONS[c].equals(constellation)) {
                return (clientMask >> c * EACH + n - 1 & 1) != 0;
            }
        }
        return false;
    }

    /** How many stars of a constellation are lit. */
    public static int lit(Dreamer d, int constellation) {
        int n = 0;
        while (n < EACH && has(d, CONSTELLATIONS[constellation], n + 1)) {
            n++;
        }
        return n;
    }

    public static int mask(Dreamer d) {
        int mask = 0;
        for (int c = 0; c < CONSTELLATIONS.length; c++) {
            for (int n = 1; n <= EACH; n++) {
                mask |= has(d, CONSTELLATIONS[c], n) ? 1 << c * EACH + n - 1 : 0;
            }
        }
        return mask;
    }

    /** What the n-th star of a constellation costs. */
    public static int cost(int n) {
        return n;
    }

    /** How many stars a dreamer has to light skills with. */
    public static int stars(Dreamer d) {
        return d.count("stars");
    }

    /** A dreamer has earned a star. */
    public static void earn(ServerPlayerEntity player, String why) {
        Dreamer d = DreamerState.of(player);
        d.bump("stars", 1);
        d.bump("stars_earned", 1);
        player.sendMessage(Text.translatable("message.dreamrift.star." + why).formatted(Formatting.GOLD), false);
        player.playSound(ModSounds.STAR_EARNED, SoundCategory.PLAYERS, 0.9F, 1.0F);
        Sonnik.learn(player, "constellations");
        sync(player);
    }

    /** Lights the next star of a constellation, if the dreamer has the stars for it. Returns which star was lit, or 0. */
    public static int light(ServerPlayerEntity player, int constellation) {
        if (constellation < 0 || constellation >= CONSTELLATIONS.length) {
            return 0;
        }
        Dreamer d = DreamerState.of(player);
        int next = lit(d, constellation) + 1;
        if (next > EACH || stars(d) < cost(next)) {
            return 0;
        }
        d.counters.put("stars", stars(d) - cost(next));
        d.known.add("star." + CONSTELLATIONS[constellation] + "." + next);
        player.playSound(ModSounds.STAR_LIT, SoundCategory.PLAYERS, 1.0F, 0.85F + 0.07F * next);
        player.sendMessage(Text.translatable("message.dreamrift.star.lit", Text.translatable("star.dreamrift." + CONSTELLATIONS[constellation] + "." + next),
            Text.translatable("constellation.dreamrift." + CONSTELLATIONS[constellation])).formatted(Formatting.LIGHT_PURPLE), true);
        sync(player);
        return next;
    }

    public static void sync(ServerPlayerEntity player) {
        Dreamer d = DreamerState.peek(player.getServer(), player.getUuid());
        Net.stars(player, d == null ? 0 : stars(d), d == null ? 0 : mask(d));
    }
}
