package com.windykindy49.dreamrift.waking;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.item.MidnightItems;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;

/**
 * False awakenings: a large side chapter of the mod. It opens to whoever has beaten the Night Terror, and it opens by one thing only: in the
 * morning after, a coin stands on its edge on their pillow. Whoever puts it under the pillow wakes the next time into a morning that is not one,
 * in their own house. Whoever does not is never brought there, however many nights go by. Until the chapter has been gone through somebody with the
 * dreamer's own face knows of them and makes himself felt, quietly ({@link Hindrance}); after it he is on their side.
 */
public final class Waking {
    /** Whether there is such a chapter on this server at all: 1 or 0. Without it there is no coin, nobody with one's face, and nothing to gain. */
    public static int ON = 1;
    /** How many of the seven false mornings there are to go through so far. */
    static final int MORNINGS = 7;

    /** On the side of the one who plays: the doors that do not open this morning. */
    public static volatile java.util.Set<BlockPos> held = java.util.Set.of();
    /** On the same side: whether somebody stands by this one while they sleep, and may be asked for something. */
    public static volatile boolean stands;

    private Waking() {
    }

    /** Whether the chapter is there for this dreamer. */
    public static boolean open(Dreamer d) {
        return ON != 0 && d != null && d.count(MidnightItems.WINS) >= 1;
    }

    /** Whether they have been through it, and have come to terms with their double. */
    public static boolean passed(Dreamer d) {
        return open(d) && WakingData.passed(d);
    }

    public static void init() {
        Registry.register(Registries.CHUNK_GENERATOR, Dreamrift.id("waking"), WakingGenerator.CODEC);
        WakingThings.init();
        WakingNet.initServer();
        // (what lies under a pillow is felt before what might be found there)
        Errand.init();
        Coin.init();
        Checks.init();
        Lucid.init();
        DayLog.init();
        Hindrance.init();
        SecondFace.init();
        Questions.init();
        Note.init();
        Guest.init();
        net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback.EVENT.register((dispatcher, access, env) -> dispatcher.register(
            CommandManager.literal("dreamrift").requires(s -> s.hasPermissionLevel(2)).then(CommandManager.literal("waking").executes(c -> {
                c.getSource().sendFeedback(() -> Text.translatable(ON != 0 ? "command.dreamrift.waking.on" : "command.dreamrift.waking.off"), false);
                return ON;
            }).then(CommandManager.literal("on").executes(c -> {
                turn(c.getSource().getServer(), true);
                c.getSource().sendFeedback(() -> Text.translatable("command.dreamrift.waking.on"), true);
                return 1;
            })).then(CommandManager.literal("off").executes(c -> {
                turn(c.getSource().getServer(), false);
                c.getSource().sendFeedback(() -> Text.translatable("command.dreamrift.waking.off"), true);
                return 1;
            })))));
        ServerTickEvents.END_SERVER_TICK.register(Waking::tick);
        ServerChunkEvents.CHUNK_UNLOAD.register(Morning::leaves);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> Morning.stop());
        // whoever dies in a false morning wakes from it, and has lost nothing
        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> {
            if (entity instanceof ServerPlayerEntity player && WakingWorld.is(player.getWorld()) && SleepManager.isAsleep(player)) {
                player.setHealth(1.0F);
                Morning m = Morning.of(player.getUuid());
                if (m != null) {
                    m.leave(player);
                } else {
                    SleepManager.wake(player, SleepManager.Wake.LEFT, 0.0F, null);
                }
                return false;
            }
            return true;
        });
        // one who has nothing to do there is not there: whoever comes back to a game that broke off in a false morning wakes at once, as from any dream
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (WakingWorld.is(handler.player.getWorld()) && !SleepManager.isAsleep(handler.player)) {
                // (at the end of this tick: the game is still putting them into the world they were in)
                com.windykindy49.dreamrift.core.Slumber.later(() -> {
                    if (!handler.player.isDisconnected() && WakingWorld.is(handler.player.getWorld()) && !SleepManager.isAsleep(handler.player)) {
                        BlockPos to = server.getOverworld().getSpawnPos();
                        SleepManager.move(handler.player, server.getOverworld(), to.getX() + 0.5, to.getY(), to.getZ() + 0.5, 0.0F, 0.0F);
                    }
                });
            }
        });
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (!WakingWorld.is(world) || player.isSpectator()) {
                return ActionResult.PASS;
            }
            BlockState state = world.getBlockState(hit.getBlockPos());
            if (state.getBlock() instanceof BedBlock) {
                // to lie down again is to give this morning up
                if (!world.isClient() && player instanceof ServerPlayerEntity sp && Morning.in(sp) != null) {
                    Morning.in(sp).leave(sp);
                }
                return ActionResult.SUCCESS;
            }
            if (state.getBlock() instanceof WakingTableBlock || state.getBlock() instanceof WakingTableBlock.Chair) {
                if (!world.isClient() && player instanceof ServerPlayerEntity sp && Morning.in(sp) != null && Morning.in(sp).scene instanceof Table t) {
                    t.sit(Morning.in(sp), sp);
                }
                return ActionResult.SUCCESS;
            }
            // yesterday nobody else opened this door
            if (state.getBlock() instanceof DoorBlock && (world.isClient() ? held.contains(hit.getBlockPos()) : player instanceof ServerPlayerEntity p && Morning.in(p) != null && Morning.in(p).scene.holds(Morning.in(p), hit.getBlockPos()))) {
                if (!world.isClient()) {
                    world.playSound(null, hit.getBlockPos(), WakingThings.HELD, net.minecraft.sound.SoundCategory.BLOCKS, 0.8F, 0.95F + world.random.nextFloat() * 0.1F);
                }
                return ActionResult.SUCCESS;
            }
            // (whoever stands in the field is nobody's, and a hand may be laid on them)
            if (state.getBlock() instanceof com.windykindy49.dreamrift.guard.strange.ScarecrowBlock) {
                return com.windykindy49.dreamrift.guard.strange.ScarecrowBlock.touch(world, hit.getBlockPos(), player);
            }
            // what the mod's own things do is done for good, wherever they are; here they are only pictures of themselves
            if (own(state) && !(state.getBlock() instanceof DoorBlock)) {
                return player.isSneaking() && !player.getStackInHand(hand).isEmpty() && !own(player.getStackInHand(hand)) ? ActionResult.PASS : ActionResult.SUCCESS;
            }
            ItemStack held = player.getStackInHand(hand);
            return held.getItem() instanceof FilledMapItem || own(held) && !allowed(held) ? ActionResult.FAIL : ActionResult.PASS;
        });
        net.fabricmc.fabric.api.event.player.UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (!WakingWorld.is(world) || !(entity instanceof WakingDoubleEntity he) || player.isSpectator()) {
                return ActionResult.PASS;
            }
            if (hand == Hand.MAIN_HAND && player instanceof ServerPlayerEntity sp && Morning.in(sp) != null) {
                Morning.in(sp).scene.touched(Morning.in(sp), sp, he);
            }
            return ActionResult.SUCCESS;
        });
        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack held = player.getStackInHand(hand);
            return WakingWorld.is(world) && !player.isSpectator() && own(held) && !allowed(held) ? TypedActionResult.fail(held) : TypedActionResult.pass(held);
        });
    }

    /** Somebody comes with a spindle to one who may be in a false morning. */
    public static ActionResult joins(ServerPlayerEntity guest, ServerPlayerEntity host) {
        return ON == 0 ? ActionResult.PASS : Guest.joins(guest, host);
    }

    /** Whoever keeps the server switches the whole chapter on or off. Off, whoever is in a false morning wakes from it, and what is made ready is taken down. */
    public static void turn(MinecraftServer server, boolean on) {
        ON = on ? 1 : 0;
        com.windykindy49.dreamrift.core.Rules.save();
        if (!on) {
            for (Morning m : Morning.all()) {
                ServerPlayerEntity player = player(server, m.owner);
                if (player != null && m.state == Morning.RISEN) {
                    m.leave(player);
                } else {
                    Morning.drop(server, m.owner);
                }
            }
            server.getPlayerManager().getPlayerList().forEach(Hindrance::forget);
        }
        server.getPlayerManager().getPlayerList().forEach(Checks::tell);
    }

    private static boolean own(BlockState state) {
        return Registries.BLOCK.getId(state.getBlock()).getNamespace().equals(Dreamrift.ID);
    }

    private static boolean own(ItemStack stack) {
        return !stack.isEmpty() && Registries.ITEM.getId(stack.getItem()).getNamespace().equals(Dreamrift.ID);
    }

    /** Which of the mod's things do in a false morning what they do elsewhere: the book, the coin and the mask. */
    private static boolean allowed(ItemStack stack) {
        return stack.isOf(com.windykindy49.dreamrift.registry.ModItems.SONNIK) || stack.isOf(WakingThings.COIN) || stack.isOf(WakingThings.FACE);
    }

    private static void tick(MinecraftServer server) {
        int were = Morning.all().size();
        long t = Morning.clock.getAsLong();
        Morning.tick(server);
        Coin.tick(server);
        Lucid.tick(server);
        Hindrance.tick(server);
        SecondFace.tick(server);
        Beast.tick(server);
        Questions.tick(server);
        Guard.tick(server);
        Errand.tick(server);
        Note.tick(server);
        WakingBook.tick(server);
        t = (Morning.clock.getAsLong() - t) / 1000L;
        Morning.spent += t;
        if (Morning.all().size() < were) {
            // (one has gone out of it into another world, and the game lays that world about him)
            Morning.left = Math.max(Morning.left, t);
        } else if (t > Morning.longest) {
            Morning.longest = t;
            Morning.longestAt = Morning.all().stream().map(m -> "state " + m.state + " tick " + m.ticks).toList().toString();
        }
        Morning.counted++;
        if (Morning.slow != null && t > 4000L) {
            Morning.slow.add(t / 1000L + " ms at " + (Morning.all().size() < were ? "one's going, " : "") + Morning.all().stream().map(m -> (m.scene == null ? "none" : m.scene.getClass().getSimpleName()) + " " + m.state + "/" + m.ticks).toList());
        }
    }

    /** Whether the dream of this one may know what is kept there: what stands by their bed, what they have opened with their own hands, and, where they play alone, everything. */
    static boolean mayLookInto(MinecraftServer server, Dreamer d, BlockPos bed, BlockPos at) {
        if (server.isSingleplayer() || at.isWithinDistance(bed, 10.0)) {
            return true;
        }
        for (long p : WakingData.peek(d).getLongArray("opened")) {
            if (p == at.asLong()) {
                return true;
            }
        }
        return false;
    }

    /** A false morning has been seen through. */
    static void seenThrough(ServerPlayerEntity player, Dreamer d, Morning m) {
        if (m.kind == WakingData.stage(d) + 1) {
            WakingData.stage(d, m.kind);
        }
        d.bump("false_mornings", 1);
        SecondFace.won(d, m.kind);
        if (m.tonight > 1) {
            WakingBook.mark(d, "twice");
        }
    }

    static ServerPlayerEntity player(MinecraftServer server, UUID id) {
        return id == null ? null : server.getPlayerManager().getPlayer(id);
    }

    static Dreamer dreamer(ServerPlayerEntity player) {
        return DreamerState.peek(player.getServer(), player.getUuid());
    }
}
