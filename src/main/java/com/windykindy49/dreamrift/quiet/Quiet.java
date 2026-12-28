package com.windykindy49.dreamrift.quiet;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Slumber;
import com.windykindy49.dreamrift.item.MidnightItems;
import com.windykindy49.dreamrift.plane.Nest;
import com.windykindy49.dreamrift.quiet.entity.CockerelEntity;
import com.windykindy49.dreamrift.quiet.entity.SnailEntity;
import com.windykindy49.dreamrift.quiet.entity.WardEntity;
import com.windykindy49.dreamrift.waking.Stash;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * The quiet hour: a side chapter of the mod. Whoever sets a chair by the bed of one who sleeps, and sits down on it by night, nods off and watches over them from within: against everything
 * that keeps people from sleeping, from ten in the evening till morning. Nobody is ever brought there who has not sat down.
 */
public final class Quiet {
    /** Whether there is such a chapter on this server at all: 1 or 0. Without it the chair is a chair. */
    public static int ON = 1;
    /** What is kept of a player for this chapter, among what the mod remembers of them. */
    private static final String DATA = "quiet";
    /** How often they have seen a child through the night; and, among what the mod counts of every dreamer, how many watches they have stood to the end: by that the room for guards grows as well. */
    static final String CRADLES = "cradles", WATCHES = "quiet_watches";
    /** How often they have got the better of the First Cockerel. */
    static final String COCKERELS = "wins.first_cockerel";
    /** What one can throw about his neck, and what over his head. */
    static final TagKey<Item> NOOSES = TagKey.of(RegistryKeys.ITEM, Dreamrift.id("quiet_nooses")), CLOTHS = TagKey.of(RegistryKeys.ITEM, Dreamrift.id("quiet_cloths"));
    /** After so many watches one may sit even by the Warden. */
    public static int OLD_HAND = 10;
    /** And after so many their chair folds up. */
    public static int VETERAN = 100;

    private Quiet() {
    }

    static NbtCompound data(Dreamer d) {
        if (!d.memory.contains(DATA, NbtElement.COMPOUND_TYPE)) {
            d.memory.put(DATA, new NbtCompound());
        }
        return d.memory.getCompound(DATA);
    }

    static NbtCompound peek(Dreamer d) {
        return d == null ? new NbtCompound() : d.memory.getCompound(DATA);
    }

    /**
     * Whom one may watch over. A child in its cradle from the first (0); once a child has slept through a whole night by one, grown people, cats, and things that need a quiet night (1); once
     * the Night Terror is beaten, the golem, a friend, the forge, the sack of the Sandman (2); once the Eater of Dreams is, oneself and the cocoon (3); and an old hand, the Warden (4).
     */
    static boolean open(MinecraftServer server, UUID who, int stage) {
        if (stage <= 0) {
            return true;
        }
        Dreamer d = who == null ? null : DreamerState.peek(server, who);
        if (d == null) {
            return false;
        }
        return switch (stage) {
            case 1 -> peek(d).getInt(CRADLES) > 0;
            case 2 -> peek(d).getInt(CRADLES) > 0 && d.count(MidnightItems.WINS) > 0;
            case 3 -> peek(d).getInt(CRADLES) > 0 && d.count(Nest.WINS) > 0;
            default -> d.count(WATCHES) >= OLD_HAND;
        };
    }

    /** Whether the Sleepless give the bed of this one a wide berth: they have met before, and not to their advantage. */
    public static boolean shunned(MinecraftServer server, UUID who) {
        Dreamer d = ON == 0 || who == null || server == null ? null : DreamerState.peek(server, who);
        return d != null && d.count(WATCHES) >= OLD_HAND;
    }

    /** Whether somebody watches over the sleep of this player just now. */
    public static boolean watched(UUID who) {
        return ON != 0 && Duty.over(who);
    }

    /** From now on they are not weary for a day and a night, whatever they have dreamt, and nothing comes down out of the sky for want of sleep. */
    static void unwearied(MinecraftServer server, UUID who) {
        Dreamer d = DreamerState.peek(server, who);
        if (d != null) {
            data(d).putLong("unwearied", server.getOverworld().getTime() + 24000L);
            DreamerState.of(server).markDirty();
        }
    }

    /** Whether the Sandman has not forgotten yet that they have watched over his sack. */
    static boolean favoured(ServerPlayerEntity player) {
        return peek(DreamerState.peek(player.getServer(), player.getUuid())).getLong("favour") > player.getServer().getOverworld().getTime();
    }

    /** What he asks of them at his stall then. */
    public static void favours(ServerPlayerEntity player, net.minecraft.village.TradeOfferList goods) {
        Sack.cheaper(player, goods);
    }

    /** Whether they still are so. */
    static boolean fresh(ServerPlayerEntity player) {
        return peek(DreamerState.peek(player.getServer(), player.getUuid())).getLong("unwearied") > player.getServer().getOverworld().getTime();
    }

    /** Once a second. */
    private static void freshens(MinecraftServer server) {
        if (ON == 0 || server.getTicks() % 20 != 9) {
            return;
        }
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            if (fresh(p)) {
                p.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
                p.resetStat(net.minecraft.stat.Stats.CUSTOM.getOrCreateStat(net.minecraft.stat.Stats.TIME_SINCE_REST));
            }
            Sack.pays(p);
        }
    }

    /** Whether this one has stood so many watches that their chair folds up. */
    public static boolean veteran(ServerPlayerEntity player) {
        return ON != 0 && DreamerState.of(player).count(WATCHES) >= VETERAN;
    }

    public static void init() {
        Registry.register(Registries.CHUNK_GENERATOR, Dreamrift.id("quiet"), QuietGenerator.CODEC);
        QuietThings.init();
        Firm.init();
        Restless.init();
        QuietLearn.init();
        Stripes.init();
        ServerTickEvents.END_SERVER_TICK.register(Duty::tick);
        ServerTickEvents.END_SERVER_TICK.register(Quiet::freshens);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> Duty.stop());
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> QuietWorld.forget());
        // whoever is struck down there starts up on their chair, and has lost nothing
        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> {
            if (entity instanceof ServerPlayerEntity player && QuietWorld.is(player.getWorld())) {
                player.setHealth(1.0F);
                Duty duty = Duty.of(player);
                Slumber.later(() -> {
                    if (player.isDisconnected() || !QuietWorld.is(player.getWorld())) {
                        return;
                    }
                    if (duty != null) {
                        duty.torn(player);
                    } else {
                        away(player);
                    }
                });
                return false;
            }
            return true;
        });
        // those who watch together do each other no harm
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> !(entity instanceof ServerPlayerEntity hurt && QuietWorld.is(hurt.getWorld()) && !source.isOf(DamageTypes.GENERIC_KILL)
            && source.getAttacker() instanceof ServerPlayerEntity by && by != hurt));
        // one who has nothing to do there is not there: whoever comes back to a game that broke off in a watch wakes at once, as from any dream
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            Slumber.later(() -> pays(handler.player));
            if (QuietWorld.is(handler.player.getWorld()) && !SleepManager.isAsleep(handler.player)) {
                Slumber.later(() -> {
                    if (!handler.player.isDisconnected() && QuietWorld.is(handler.player.getWorld()) && !SleepManager.isAsleep(handler.player)) {
                        away(handler.player);
                    }
                });
            }
        });
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (!QuietWorld.is(world) || player.isSpectator()) {
                return ActionResult.PASS;
            }
            if (throwsSnail(player)) {
                return ActionResult.SUCCESS;
            }
            BlockState state = world.getBlockState(hit.getBlockPos());
            // (nobody lies down there; and an anchor, which does not give way there, would go off again and again)
            if (state.getBlock() instanceof BedBlock || state.isOf(Blocks.RESPAWN_ANCHOR)) {
                return ActionResult.SUCCESS;
            }
            // on one's knees by a bed of plants: a leaf is put to rights
            if (hand == net.minecraft.util.Hand.MAIN_HAND && Patch.is(state) && (player.getMainHandStack().isEmpty() || player.getMainHandStack().isOf(QuietThings.PILLOW) || player.getMainHandStack().isOf(net.minecraft.item.Items.BONE_MEAL))) {
                if (player instanceof ServerPlayerEntity sp) {
                    Duty.plants(sp, hit.getBlockPos());
                }
                return ActionResult.CONSUME;
            }
            if (player instanceof ServerPlayerEntity sp && Duty.busy(sp)) {
                return ActionResult.FAIL;
            }
            // a light that has been blown out is lit again by a touch
            if (hand == net.minecraft.util.Hand.MAIN_HAND && !player.isSneaking() && (state.isOf(QuietThings.SPENT) || state.isIn(QuietThings.FLAMES) && state.contains(net.minecraft.state.property.Properties.LIT) && !state.get(net.minecraft.state.property.Properties.LIT))) {
                return world instanceof net.minecraft.server.world.ServerWorld w ? com.windykindy49.dreamrift.quiet.block.SpentLightBlock.lights(w, hit.getBlockPos()) ? ActionResult.SUCCESS : ActionResult.PASS : ActionResult.SUCCESS;
            }
            // what is kept in an End chest is the same everywhere, and what the mod's own things do is done for good, wherever they are
            if (state.isOf(Blocks.ENDER_CHEST) || own(state) && !state.isIn(QuietThings.WORKS)) {
                return player.isSneaking() && !player.getStackInHand(hand).isEmpty() && Pockets.works(player.getStackInHand(hand)) ? ActionResult.PASS : ActionResult.SUCCESS;
            }
            if (!Pockets.works(player.getStackInHand(hand))) {
                return ActionResult.FAIL;
            }
            return Guards.sets(player, world, hand, hit.getPos());
        });
        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack held = player.getStackInHand(hand);
            if (!QuietWorld.is(world) || player.isSpectator()) {
                return TypedActionResult.pass(held);
            }
            if (throwsAt(player, held) || throwsSnail(player)) {
                return TypedActionResult.success(held);
            }
            return player instanceof ServerPlayerEntity sp && Duty.busy(sp) || !Pockets.works(held) ? TypedActionResult.fail(held) : TypedActionResult.pass(held);
        });
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (player.isSpectator()) {
                return ActionResult.PASS;
            }
            if (QuietWorld.is(world) && throwsSnail(player)) {
                return ActionResult.SUCCESS;
            }
            if (player instanceof ServerPlayerEntity sp && Duty.busy(sp) || QuietWorld.is(world) && Firm.hangs(entity)) {
                return ActionResult.FAIL;
            }
            if (player.getStackInHand(hand).isOf(QuietThings.PILLOW) && !(entity instanceof WardEntity)) {
                if (player instanceof ServerPlayerEntity sp) {
                    PillowItem.strike(sp, entity);
                }
                return world.isClient() ? ActionResult.PASS : ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
        // a drop of moonlight held out to a guard that lives: it is mended by it
        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (QuietWorld.is(world) && !player.isSpectator() && entity instanceof CockerelEntity && throwsAt(player, player.getStackInHand(hand))) {
                return ActionResult.SUCCESS;
            }
            if (QuietWorld.is(world) && !player.isSpectator() && entity instanceof net.minecraft.entity.decoration.ArmorStandEntity && player.getStackInHand(hand).isIn(QuietThings.GUARDS)) {
                return Guards.sets(player, world, hand, entity.getPos());
            }
            if (QuietWorld.is(world) && !player.isSpectator() && !(entity instanceof WardEntity) && !Pockets.works(player.getStackInHand(hand))) {
                return ActionResult.FAIL;
            }
            if (!QuietWorld.is(world) || player.isSpectator() || !player.getStackInHand(hand).isOf(QuietThings.MOONLIGHT) || !(entity instanceof LivingEntity guard) || !Guards.is(guard)) {
                return ActionResult.PASS;
            }
            return player instanceof ServerPlayerEntity sp ? Guards.mends(sp, guard, sp.getStackInHand(hand)) ? ActionResult.SUCCESS : ActionResult.CONSUME : ActionResult.SUCCESS;
        });
        // what one has set down there one takes up again: into one's pockets, and it does not lie about
        net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, keeps) -> {
            if (!QuietWorld.is(world) || !(player instanceof ServerPlayerEntity sp)) {
                return true;
            }
            Firm.takes(sp, pos, state, keeps);
            return false;
        });
        // (before anybody asks whether something there gives way: whoever has a snail in their arms throws it at whatever it is)
        net.minecraft.util.Identifier first = Dreamrift.id("quiet_first");
        AttackBlockCallback.EVENT.addPhaseOrdering(first, net.fabricmc.fabric.api.event.Event.DEFAULT_PHASE);
        AttackBlockCallback.EVENT.register(first, (player, world, hand, pos, direction) -> !QuietWorld.is(world) ? ActionResult.PASS : throwsSnail(player) ? ActionResult.SUCCESS : player instanceof ServerPlayerEntity sp && Duty.busy(sp) ? ActionResult.FAIL : ActionResult.PASS);
        net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback.EVENT.register((dispatcher, access, env) -> dispatcher.register(
            CommandManager.literal("dreamrift").requires(s -> s.hasPermissionLevel(2)).then(CommandManager.literal("quiet").executes(c -> {
                c.getSource().sendFeedback(() -> Text.translatable(ON != 0 ? "command.dreamrift.quiet.on" : "command.dreamrift.quiet.off"), false);
                return ON;
            }).then(CommandManager.literal("on").executes(c -> {
                turn(true);
                c.getSource().sendFeedback(() -> Text.translatable("command.dreamrift.quiet.on"), true);
                return 1;
            })).then(CommandManager.literal("off").executes(c -> {
                turn(false);
                c.getSource().sendFeedback(() -> Text.translatable("command.dreamrift.quiet.off"), true);
                return 1;
            })))));
    }

    /** Whoever is there and keeps no watch goes from there: they wake, and if they are awake (somebody has sent them there), they are where everybody begins. */
    static void away(ServerPlayerEntity player) {
        if (SleepManager.isAsleep(player)) {
            SleepManager.wake(player, SleepManager.Wake.WOKEN, 0.0F, null);
            return;
        }
        net.minecraft.server.world.ServerWorld world = player.getServer().getOverworld();
        BlockPos to = world.getSpawnPos();
        SleepManager.move(player, world, to.getX() + 0.5, to.getY(), to.getZ() + 0.5, 0.0F, 0.0F);
        player.fallDistance = 0.0F;
    }

    /** Whoever keeps the server switches the chapter on or off. Off, whoever keeps a watch wakes from it with all that is theirs. */
    public static void turn(boolean on) {
        ON = on ? 1 : 0;
        com.windykindy49.dreamrift.core.Rules.save();
        if (!on) {
            Duty.stop();
        }
    }

    /** Somebody has a thread in their hand, or a cloth, and looks at the First Cockerel, who is about to crow: over his head with it. A thread that is about his neck already is pulled. */
    private static boolean throwsAt(PlayerEntity player, ItemStack held) {
        boolean thread = held.isIn(NOOSES), cloth = held.isIn(CLOTHS);
        CockerelEntity cock = null;
        for (CockerelEntity c : player.getWorld().getEntitiesByClass(CockerelEntity.class, player.getBoundingBox().expand(24.0), e -> e.isAlive())) {
            cock = c;
        }
        if (cock == null) {
            return false;
        }
        if (cock.puller() == player) {
            if (player instanceof ServerPlayerEntity p) {
                cock.pulls(p);
            }
            return true;
        }
        if (!thread && !cloth || !cock.crowing()) {
            return false;
        }
        // (it need not be thrown to a hair)
        Vec3d off = cock.getPos().add(0.0, 3.4, 0.0).subtract(player.getEyePos()), look = player.getRotationVec(1.0F);
        double far = off.length();
        if (far > (cloth ? 7.0 : 19.0) || far > 3.0 && off.normalize().dotProduct(look) < (cloth ? 0.6 : Math.cos(Math.atan2(2.4, far)))) {
            return false;
        }
        if (player instanceof ServerPlayerEntity p) {
            boolean there = cloth ? cock.covers(p, held.getItem() instanceof BlockItem b && b.getBlock() instanceof net.minecraft.block.DyedCarpetBlock d ? d.getDyeColor().getId() : 0) : cock.noose(p);
            if (there && !p.getAbilities().creativeMode) {
                held.decrement(1);
            }
        }
        return true;
    }

    /** Whoever has a snail in their arms has no hand free for anything else: whatever they do, it flies. */
    private static boolean throwsSnail(PlayerEntity player) {
        SnailEntity borne = SnailEntity.in(player);
        if (borne != null) {
            borne.thrown(player);
        }
        return borne != null;
    }

    /** What the last cat of theirs looked like that has gone on duty: so looks the one that is dreamt of. */
    public static void cat(ServerPlayerEntity player, NbtCompound looks) {
        data(DreamerState.of(player)).put("cat", looks);
        DreamerState.of(player.getServer()).markDirty();
    }

    public static NbtCompound cat(ServerPlayerEntity player) {
        NbtCompound own = peek(DreamerState.of(player));
        return own.contains("cat", NbtElement.COMPOUND_TYPE) ? own.getCompound("cat").copy() : new NbtCompound();
    }

    /** Something is due to somebody: they have it in their hands when they have woken, and if they are awake, in a moment. It is written down till they have it. */
    static void owes(ServerPlayerEntity player, ItemStack what) {
        NbtCompound own = data(DreamerState.of(player));
        NbtList all = own.getList("owed", NbtElement.COMPOUND_TYPE);
        all.add(what.writeNbt(new NbtCompound()));
        own.put("owed", all);
        DreamerState.of(player.getServer()).markDirty();
        if (!SleepManager.isAsleep(player)) {
            Slumber.later(() -> pays(player));
        }
    }

    /** Whoever is awake is given what is due to them; what does not go into their pockets lies at their feet. */
    private static void pays(ServerPlayerEntity player) {
        NbtCompound own = peek(DreamerState.peek(player.getServer(), player.getUuid()));
        NbtList all = own.getList("owed", NbtElement.COMPOUND_TYPE);
        if (all.isEmpty() || player.isDisconnected() || !player.isAlive() || SleepManager.isAsleep(player)) {
            return;
        }
        own.remove("owed");
        for (NbtElement e : all) {
            player.getInventory().offerOrDrop(ItemStack.fromNbt((NbtCompound)e));
        }
        DreamerState.of(player.getServer()).markDirty();
    }

    private static boolean own(BlockState state) {
        return Registries.BLOCK.getId(state.getBlock()).getNamespace().equals(Dreamrift.ID);
    }

    /** The key one wakes by has been pressed. */
    public static void rises(ServerPlayerEntity player) {
        Duty duty = QuietWorld.is(player.getWorld()) ? Duty.of(player) : null;
        if (duty != null) {
            duty.rises(player);
        }
    }

    /** Something has been built or broken on an island. */
    public static void changed(net.minecraft.server.world.ServerWorld world, BlockPos at, BlockState was, BlockState now) {
        Duty.changed(world, at, now);
        if (now.isAir() && was.isIn(Firm.SETS)) {
            Slumber.later(() -> Firm.gone(world, at.toImmutable(), was));
        }
    }

    /** Somebody keeps a watch for the first time, or again. */
    static void first(ServerPlayerEntity player, Duty duty) {
        QuietLearn.entered(player, duty);
        data(DreamerState.of(player)).putInt("begun", data(DreamerState.of(player)).getInt("begun") + 1);
    }

    /** Somebody has stood a watch to its end. */
    static void stood(ServerPlayerEntity player, Ward ward, boolean calm) {
        Dreamer d = DreamerState.of(player);
        d.bump(WATCHES, 1);
        if (ward.cradle()) {
            data(d).putInt(CRADLES, data(d).getInt(CRADLES) + 1);
        }
        ward.gives(player, d);
        QuietLearn.stood(player, d, ward, calm);
        DreamerState.of(player.getServer()).markDirty();
    }

    /** The first thing in every waking: what was put by for a watch is given back. Called before the pockets of the dream are written down. */
    public static void onFinish(ServerPlayerEntity player, Dreamer d) {
        NbtCompound own = peek(d);
        if (!own.contains("stash", NbtElement.COMPOUND_TYPE)) {
            return;
        }
        player.closeHandledScreen();
        player.stopRiding();
        Duty.earned(player);
        Duty.pockets(player);
        Stash.give(player, own.getCompound("stash"));
        own.remove("stash");
        // what is due to them they have now; what does not go into their pockets stays written down till they are on their feet, or, if they are just leaving the game, till they are back in it
        NbtList left = new NbtList();
        for (NbtElement e : own.getList("owed", NbtElement.COMPOUND_TYPE)) {
            ItemStack due = ItemStack.fromNbt((NbtCompound)e);
            player.getInventory().insertStack(due);
            if (!due.isEmpty()) {
                left.add(due.writeNbt(new NbtCompound()));
            }
        }
        own.remove("owed");
        if (!left.isEmpty()) {
            own.put("owed", left);
            Slumber.later(() -> pays(player));
        }
        // (whoever has kept a watch has not slept, and their dreams are as they left them)
        d.realInventory = player.getInventory().writeNbt(new NbtList());
        player.getInventory().clear();
        player.getInventory().readNbt(d.dreamInventory.copy());
        d.sleepStart = player.getServer().getOverworld().getTime();
        DreamerState.of(player.getServer()).markDirty();
        Duty.woken(player);
        QuietNet.over(player);
    }
}
