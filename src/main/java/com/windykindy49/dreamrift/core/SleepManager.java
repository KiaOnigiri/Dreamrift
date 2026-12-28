package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.block.SleepHourglassBlock;
import com.windykindy49.dreamrift.entity.SleepingBodyEntity;
import com.windykindy49.dreamrift.item.DreamVialItem;
import com.windykindy49.dreamrift.mixin.ShoulderAccessor;
import com.windykindy49.dreamrift.net.Net;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModSounds;
import com.windykindy49.dreamrift.registry.ModTags;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.stat.Stats;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Falling asleep into a dream and waking out of it: the body left behind, the two inventories, and every way a sleep can end. */
public final class SleepManager {
    public enum Wake {
        /** Chose to wake. Brings the morning if everybody was dreaming. */
        SELF(true),
        /** The hourglass ran out. */
        HOURGLASS(true),
        /** Slept a whole day round. */
        TIMEOUT(true),
        /** The body was hurt. */
        DAMAGE(false),
        /** Woken by a bell, an alarm clock or one of the Sleepless. */
        WOKEN(false),
        /** Fell out of the dream. */
        FALL(false),
        /** Died in the dream. */
        DEATH(false),
        /** The one whose dream it was has woken, and the dream went out. */
        ENDED(false),
        /** Left the game, or the dream was taken away from under the dreamer. */
        LEFT(false),
        /** Has nodded off on a chair, and gets up from it. */
        RISEN(false);

        public final boolean own;

        Wake(boolean own) {
            this.own = own;
        }

        /** Whether one comes to by oneself, and not with a start. */
        public boolean soft() {
            return this.own || this == RISEN;
        }
    }

    public static int FALLING_ASLEEP = 60;
    /** For the first five seconds one cannot wake by will. */
    public static int LOCK = 100;
    public static int FULL_SLEEP = 6000;
    public static int MAX_SLEEP = 24000;
    private static final Map<UUID, Integer> LYING = new HashMap<>();
    private static final Map<UUID, SleepingBodyEntity> BODIES = new HashMap<>();
    private static boolean moving;

    private SleepManager() {
    }

    public static void init() {
        EntitySleepEvents.START_SLEEPING.register((entity, pos) -> {
            if (entity instanceof ServerPlayerEntity player && !player.hasStatusEffect(ModEffects.WEARINESS) && headboardNear(player.getWorld(), pos)) {
                LYING.put(player.getUuid(), 0);
                player.getWorld().playSound(null, pos, ModSounds.HEADBOARD_HUM, SoundCategory.BLOCKS, 0.7F, 1.0F);
                Passage.DROWSY.send(player, null, FALLING_ASLEEP);
                Dreamer d = DreamerState.of(player);
                DreamWorld.ahead(player.getServer(), d, player.getUuid());
                com.windykindy49.dreamrift.plane.Plane.thought(pos.getX(), pos.getZ());
                if (com.windykindy49.dreamrift.plane.Anchor.at(d) != null) {
                    // (they are not going to stay in their own dream, but come out by their anchor)
                    com.windykindy49.dreamrift.plane.Plane.ahead(player, d, true);
                }
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(SleepManager::tick);
        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> {
            if (entity instanceof ServerPlayerEntity player && isDreaming(player)) {
                if (System.getProperty("dreamrift.selftest") != null) {
                    com.windykindy49.dreamrift.Dreamrift.LOG.info("SELFTEST note: dies in a dream of " + source.getName() + " by " + source.getAttacker() + " through " + source.getSource() + ", " + amount);
                }
                player.setHealth(1.0F);
                wake(player, Wake.DEATH, 0.0F, null);
                return false;
            }
            return true;
        });
        Leaving.tell((player, server) -> {
            LYING.remove(player.getUuid());
            DreamWorld.notAhead(player.getUuid());
            if (isAsleep(player)) {
                wake(player, Wake.LEFT, 0.0F, null);
            }
        });
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            // a dream cut short by a crash: the dreamer comes back to the body with everything that was on it. (At the end of this tick: the game is
            // still putting them into the world they were in, and one who is sent to another in the middle of that is in both)
            if (isAsleep(handler.player) || stray(handler.player)) {
                Slumber.later(() -> {
                    if (handler.player.isDisconnected()) {
                        return;
                    }
                    if (stray(handler.player)) {
                        back(handler.player);
                    }
                    if (isAsleep(handler.player)) {
                        wake(handler.player, Wake.LEFT, 0.0F, null);
                    }
                    looked(handler.player);
                });
            } else {
                looked(handler.player);
            }
        });
        Leaving.stopping(server -> {
            if (server.getPlayerManager() == null) {
                return;                                                      // it did not come up at all: its port was taken, or its world could not be read
            }
            for (ServerPlayerEntity player : new ArrayList<>(server.getPlayerManager().getPlayerList())) {
                if (isAsleep(player)) {
                    wake(player, Wake.LEFT, 0.0F, null);
                }
            }
            DreamWorld.forgetHolds();
            BODIES.clear();
            LYING.clear();
        });
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, from, to) -> {
            if (!moving && isAsleep(player) && !DreamWorld.isDreamWorld(to) && !com.windykindy49.dreamrift.plane.Plane.is(to) && !com.windykindy49.dreamrift.deep.Deep.is(to) && !com.windykindy49.dreamrift.hotel.Hotel.is(to) && !com.windykindy49.dreamrift.hotel.own.Own.is(to) && !com.windykindy49.dreamrift.bed.Rooms.is(to)) {
                finish(player, DreamerState.of(player), Wake.LEFT, false);
            }
        });
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) ->
            !(entity instanceof ServerPlayerEntity hurt && source.getAttacker() instanceof ServerPlayerEntity by && hurt != by && DreamWorld.isDreamWorld(hurt.getWorld()) && allies(hurt, by)));
        net.fabricmc.fabric.api.event.player.UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (!world.isClient() && hand == net.minecraft.util.Hand.MAIN_HAND && entity instanceof ServerPlayerEntity other && player instanceof ServerPlayerEntity self && player.isSneaking()
                && player.getMainHandStack().isEmpty() && !DreamWorld.isDreamWorld(world) && isAwakened(self) && isAwakened(other)) {
                offer(self, other);
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
        // the dreamer of a dream stands in it; spoken to, a villager hands over a token, once
        net.fabricmc.fabric.api.event.player.UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient() || !DreamWorld.isDreamWorld(world) || !entity.getCommandTags().contains(DreamWorld.DREAM_KEEPER)) {
                return ActionResult.PASS;
            }
            if (hand == net.minecraft.util.Hand.MAIN_HAND && player instanceof ServerPlayerEntity sp && VillageStory.speak(sp, DreamerState.of(sp), entity)) {
                return ActionResult.SUCCESS;
            }
            if (hand == net.minecraft.util.Hand.MAIN_HAND && entity.getCommandTags().add("dreamrift.token_given")) {
                ItemStack token = com.windykindy49.dreamrift.item.SimpleItems.VillagerToken.of(entity);
                if (!player.getInventory().insertStack(token)) {
                    player.dropItem(token, false);
                }
                world.playSound(null, entity.getBlockPos(), net.minecraft.sound.SoundEvents.ENTITY_VILLAGER_TRADE, SoundCategory.NEUTRAL, 1.0F, 1.0F);
                Sonnik.learn((ServerPlayerEntity)player, "token");
            }
            return ActionResult.SUCCESS;
        });
        // a shade that came out of the diary of the day leaves the scrap of the dream of the creature it stood for
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (entity instanceof com.windykindy49.dreamrift.entity.ShadeEntity shade && shade.isFromDiary() && source.getAttacker() instanceof ServerPlayerEntity) {
                shade.dropStack(com.windykindy49.dreamrift.item.DreamFragmentItem.of(shade.getSource()));
            }
        });
        // a Sleeper changes nothing in a dream: only the lodes of dreams give way
        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, be) ->
            !DreamWorld.isDreamWorld(world) || player.isCreative() || state.isOf(ModBlocks.DREAM_LODE)
                || player instanceof ServerPlayerEntity sp && lucid(sp, DreamerState.of(sp)) && !state.isOf(ModBlocks.DREAM_GAP));
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            // what is kept in an End chest is the same everywhere, but it is of the waking world: in a dream one stands before it with other pockets, and it stays shut
            if (player instanceof ServerPlayerEntity sp && !player.isCreative() && world.getBlockState(hit.getBlockPos()).isOf(net.minecraft.block.Blocks.ENDER_CHEST) && isDreaming(sp)) {
                if (hand == net.minecraft.util.Hand.MAIN_HAND) {
                    world.playSound(null, hit.getBlockPos(), net.minecraft.sound.SoundEvents.BLOCK_CHEST_LOCKED, net.minecraft.sound.SoundCategory.BLOCKS, 0.7F, 1.0F);
                    player.sendMessage(Text.translatable("message.dreamrift.ender_chest"), true);
                }
                return ActionResult.FAIL;
            }
            if (world.isClient() || !DreamWorld.isDreamWorld(world) || !(player instanceof ServerPlayerEntity sp)) {
                return ActionResult.PASS;
            }
            if (world.getBlockState(hit.getBlockPos()).getBlock() instanceof BedBlock) {
                if (isDreaming(sp)) {
                    tryWake(sp);
                }
                return ActionResult.SUCCESS;
            }
            if (!player.isCreative() && !lucid(sp, DreamerState.of(sp)) && player.getStackInHand(hand).getItem() instanceof BlockItem) {
                return ActionResult.FAIL;
            }
            return ActionResult.PASS;
        });
    }

    public static int rank(net.minecraft.entity.player.PlayerEntity player) {
        Dreamer d = player.getServer() == null ? null : DreamerState.peek(player.getServer(), player.getUuid());
        return d == null ? Dreamer.RANK_NONE : d.rank;
    }

    /**
     * Before 1.3.1 a game that was left asleep could be written down with its player still in the dream, and with their sleep at an end: there nothing wakes them. What had lain beside their bed was lost in that;
     * they themselves are not, and wake when they come in again.
     */
    private static boolean stray(ServerPlayerEntity player) {
        Dreamer d = DreamerState.peek(player.getServer(), player.getUuid());
        World in = player.getWorld();
        return d != null && !d.whole && !d.asleep && d.sleepStart > 0L && player.interactionManager.isSurvivalLike() && (DreamWorld.isDreamWorld(in) || com.windykindy49.dreamrift.plane.Plane.is(in)
            || com.windykindy49.dreamrift.deep.Deep.is(in) || com.windykindy49.dreamrift.hotel.Hotel.is(in) || com.windykindy49.dreamrift.bed.Rooms.is(in));
    }

    /** (once: whoever is awake in a dream after that has been sent there by somebody, with their own things on them) */
    private static void looked(ServerPlayerEntity player) {
        Dreamer d = DreamerState.peek(player.getServer(), player.getUuid());
        if (d != null && !d.whole) {
            DreamerState.of(player).whole = true;
        }
    }

    /** Such a one sleeps again, for a moment. What they have on them are the pockets of the dream; only in the room under the bed it is what one has there, and that stays there. */
    private static void back(ServerPlayerEntity player) {
        Dreamer d = DreamerState.of(player);
        com.windykindy49.dreamrift.Dreamrift.LOG.info("{} was left awake in a dream by an older version, and is woken now", player.getEntityName());
        if (com.windykindy49.dreamrift.bed.Rooms.is(player.getWorld())) {
            player.getInventory().clear();
            player.getInventory().readNbt(d.dreamInventory);
        }
        d.asleep = true;
    }

    public static boolean isAsleep(ServerPlayerEntity player) {
        Dreamer d = DreamerState.peek(player.getServer(), player.getUuid());
        return d != null && d.asleep;
    }

    public static boolean isDreaming(ServerPlayerEntity player) {
        return (DreamWorld.isDreamWorld(player.getWorld()) || com.windykindy49.dreamrift.plane.Plane.is(player.getWorld()) || com.windykindy49.dreamrift.deep.Deep.is(player.getWorld()) || com.windykindy49.dreamrift.hotel.Hotel.is(player.getWorld()) || com.windykindy49.dreamrift.hotel.own.Own.is(player.getWorld()) || com.windykindy49.dreamrift.bed.Rooms.is(player.getWorld())) && isAsleep(player);
    }

    public static boolean isAwakened(ServerPlayerEntity player) {
        Dreamer d = DreamerState.peek(player.getServer(), player.getUuid());
        return d != null && d.awakened;
    }

    public static SleepingBodyEntity body(UUID owner) {
        SleepingBodyEntity b = BODIES.get(owner);
        return b != null && !b.isRemoved() ? b : null;
    }

    public static boolean headboardNear(World world, BlockPos bed) {
        for (BlockPos p : BlockPos.iterate(bed.add(-2, -1, -2), bed.add(2, 1, 2))) {
            if (world.getBlockState(p).isOf(ModBlocks.DREAMER_HEADBOARD)) {
                return true;
            }
        }
        return false;
    }

    private static void tick(MinecraftServer server) {
        DreamWorld.tickHolds();
        for (Iterator<Map.Entry<UUID, Integer>> it = LYING.entrySet().iterator(); it.hasNext();) {
            Map.Entry<UUID, Integer> e = it.next();
            ServerPlayerEntity player = server.getPlayerManager().getPlayer(e.getKey());
            if (player == null || !player.isSleeping()) {
                it.remove();
                DreamWorld.notAhead(e.getKey());
            } else if (e.getValue() >= FALLING_ASLEEP) {
                it.remove();
                if (!fallAsleep(player, true)) {
                    Passage.DROWSY.send(player, null, 0);
                }
                // (whoever has come into another dream than their own, or into none, holds nothing of it)
                DreamWorld.notAhead(e.getKey());
            } else {
                e.setValue(e.getValue() + 1);
            }
        }
        for (ServerPlayerEntity player : new ArrayList<>(server.getPlayerManager().getPlayerList())) {
            if (!isDreaming(player) || !player.isAlive()) {
                continue;
            }
            Dreamer d = DreamerState.of(player);
            long slept = server.getOverworld().getTime() - d.sleepStart;
            // (out of the room under the bed nobody falls, nor in the ocean, nor out of the hotel, which takes care of its guests itself)
            if (!com.windykindy49.dreamrift.hotel.Hotel.is(player.getWorld()) && !com.windykindy49.dreamrift.hotel.own.Own.is(player.getWorld()) && !com.windykindy49.dreamrift.deep.Deep.is(player.getWorld()) && !com.windykindy49.dreamrift.bed.Rooms.is(player.getWorld()) && player.getY() < (com.windykindy49.dreamrift.plane.PlaneField.relief && com.windykindy49.dreamrift.plane.Plane.is(player.getWorld()) ? com.windykindy49.dreamrift.plane.PlaneField.fallBelow(player.getBlockX(), player.getBlockZ()) + 4 : DreamWorld.FALL_BELOW)) {
                // the mantle of the weaver catches its wearer, on the plane, as often in a sleep as it has it in it
                if (!Nightmares.onFall(player) && !com.windykindy49.dreamrift.item.EaterItems.caught(player, null)) {
                    wake(player, Wake.FALL, 0.0F, null);
                }
                continue;
            }
            flight(player, d);
            // in one's own dream one who has the first star of the Guardian strikes harder
            if (server.getTicks() % 40 == 0 && Stars.has(d, "guardian", 1) && Garden.inOwn(player, d)) {
                player.addStatusEffect(new StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.STRENGTH, 100, 0, true, false, false));
            }
            // (the hotel has a dawn of its own, and it may be a late one: mornings are for sale there, nights are poured out, and none goes by while its master is fought)
            if (slept >= MAX_SLEEP && !com.windykindy49.dreamrift.hotel.Hotel.is(player.getWorld())) {
                wake(player, Wake.TIMEOUT, 0.0F, null);
                continue;
            }
            if (d.wakeAfter > 0 && slept >= d.wakeAfter) {
                wake(player, Wake.HOURGLASS, 0.0F, null);
                continue;
            }
            if (d.hostUuid != null && server.getTicks() % 10 == 0) {
                ServerWorld where = server.getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(d.bodyWorld)));
                net.minecraft.entity.Entity host = where == null ? null : where.getEntity(d.hostUuid);
                if (host == null || !host.isAlive() || !(Slumber.sleeps(host) || host instanceof net.minecraft.entity.mob.WardenEntity)) {
                    if (d.hostGone == 0) {
                        player.sendMessage(Text.translatable("message.dreamrift.dream_fading"), true);
                    }
                    d.hostGone += 10;
                    if (d.hostGone >= 100) {
                        // whoever came by the plane is put back on the plane; whoever came from the waking world wakes
                        if (!com.windykindy49.dreamrift.plane.Plane.thrownOut(player, d)) {
                            wake(player, Wake.ENDED, 0.0F, null);
                        }
                        continue;
                    }
                } else {
                    d.hostGone = 0;
                }
            }
            if (d.guestOf != null && server.getTicks() % 10 == 0 && !PlayerDreams.fading(d.guestOf)) {
                ServerPlayerEntity host = server.getPlayerManager().getPlayer(d.guestOf);
                if (host == null || !isAsleep(host) || DreamerState.of(host).home() != d.guestPlot) {
                    PlayerDreams.expel(player);
                    continue;
                }
            }
            BlockPos o = DreamWorld.origin(plotOf(d));
            double dx = player.getX() - (o.getX() + 0.5), dz = player.getZ() - (o.getZ() + 0.5);
            double far = Math.sqrt(dx * dx + dz * dz);
            // a dream has an edge; the common plane has none
            if (far > DreamWorld.EDGE && DreamWorld.isDreamWorld(player.getWorld())) {
                // the edge of the dream gives like a skin and throws the dreamer back
                double k = (DreamWorld.EDGE - 1.5) / far;
                player.teleport(player.getServerWorld(), o.getX() + 0.5 + dx * k, player.getY(), o.getZ() + 0.5 + dz * k, player.getYaw(), player.getPitch());
                player.setVelocity(-dx / far * 0.6, 0.25, -dz / far * 0.6);
                player.velocityModified = true;
                player.getServerWorld().playSound(null, player.getBlockPos(), ModSounds.EDGE_HUM, SoundCategory.AMBIENT, 1.0F, 1.0F);
                Net.edge(player);
                Sonnik.learn(player, "edge");
            }
            if (server.getTicks() % 100 == 0) {
                player.getHungerManager().setFoodLevel(20);
            }
            if (server.getTicks() % 40 == 0 && body(player.getUuid()) == null) {
                spawnBody(server, player, d);
            }
        }
    }

    /**
     * A dreamer who is already asleep goes into the dream of a sleeping creature: what the spindle does from the plane. The dream is built
     * on the plot the dreamer has at this moment. Returns false if the creature is not asleep any more.
     */
    public static boolean visit(ServerPlayerEntity player, Dreamer d, net.minecraft.entity.LivingEntity host) {
        MinecraftServer server = player.getServer();
        if (!d.asleep || !Slumber.sleeps(host) || !host.isAlive()) {
            return false;
        }
        d.hostType = net.minecraft.registry.Registries.ENTITY_TYPE.getId(host.getType()).toString();
        d.hostUuid = host.getUuid();
        d.hostGone = 0;
        d.guestOf = null;
        d.guestPlot = -1;
        d.terror = null;
        d.bedroom = null;
        d.place = "";
        d.placeKey = "";
        d.placeReady = false;
        d.placeDone = false;
        d.template = null;
        d.story = 0;
        d.great = "";
        d.freeFlight = false;
        d.nightmare = host instanceof net.minecraft.entity.mob.MobEntity mob && Healing.troubled(mob) ? Healing.rule(mob).id : "";
        if (host instanceof net.minecraft.entity.passive.VillagerEntity villager) {
            d.story = VillageStory.enter(player, d, villager);
        }
        String great = GreatDreams.of(host);
        if (great != null) {
            d.great = great;
            d.template = GreatDreams.template(great);
            d.hostType = GreatDreams.mob(great);
            d.freeFlight = great.equals(GreatDreams.EGG);
        }
        long seed = player.getUuid().getLeastSignificantBits() ^ server.getOverworld().getTime();
        boolean scrap = !d.known.contains("fragment." + d.hostType) || player.getRandom().nextInt(4) == 0;
        net.minecraft.nbt.NbtCompound data = host instanceof net.minecraft.entity.passive.MerchantEntity ? host.writeNbt(new net.minecraft.nbt.NbtCompound()) : null;
        DreamWorld.Built built = DreamWorld.buildMobDream(server, d, seed, host.getType(), data, scrap, player);
        d.stormy = built.stormy();
        DreamWorld.holdAway(server, player.getUuid(), d.plot);
        move(player, DreamWorld.world(server), built.spawn().x, built.spawn().y, built.spawn().z, player.getYaw(), 0.0F);
        Net.storm(player, built.stormy());
        Nightmares.Session nightmare = Nightmares.of(player.getUuid());
        if (nightmare != null) {
            Nightmares.begin(player, nightmare);
        }
        Sonnik.learn(player, "mob_dreams");
        return true;
    }

    /** Turns one of a thing the player carries into another thing. Returns false if they carry none. */
    public static boolean swap(ServerPlayerEntity player, net.minecraft.item.Item from, net.minecraft.item.Item to) {
        PlayerInventory inv = player.getInventory();
        for (int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getStack(i);
            if (stack.isOf(from)) {
                stack.decrement(1);
                ItemStack made = new ItemStack(to);
                if (!inv.insertStack(made)) {
                    player.dropItem(made, false);
                }
                return true;
            }
        }
        return false;
    }

    private static boolean ours(World world) {
        return world.getRegistryKey().getValue().getNamespace().equals(com.windykindy49.dreamrift.Dreamrift.ID);
    }

    /** A bird on their shoulder stays where they lie or sit: in a dream it would be off at the first leap, and gone for good when the dream is over. */
    private static void letsDown(ServerPlayerEntity player) {
        ShoulderAccessor on = (ShoulderAccessor)player;
        if (!player.getShoulderEntityLeft().isEmpty()) {
            on.dreamrift$letsDown(player.getShoulderEntityLeft());
            on.dreamrift$left(new net.minecraft.nbt.NbtCompound());
        }
        if (!player.getShoulderEntityRight().isEmpty()) {
            on.dreamrift$letsDown(player.getShoulderEntityRight());
            on.dreamrift$right(new net.minecraft.nbt.NbtCompound());
        }
    }

    /** Takes somebody from one world to another without that counting as leaving sleep: into a dream, from one layer of sleep to another, and back to their bed. Whoever goes from world to world goes this way. */
    public static void move(ServerPlayerEntity player, ServerWorld to, double x, double y, double z, float yaw, float pitch) {
        boolean over = player.getWorld() != to;
        if (over && ours(to) && !ours(player.getWorld())) {
            letsDown(player);
        }
        // (what one has stood on stays behind: else it would be looked for in this world, at the place where it was in the other, and the whole server would wait till the ground there is made)
        player.supportingBlockPos = java.util.Optional.empty();
        moving = true;
        try {
            player.teleport(to, x, y, z, yaw, pitch);
            // (a game that answers before the next tick would be taken for one that has leapt here from where it was, and be set back by a step)
            player.networkHandler.syncWithPlayerPosition();
        } finally {
            moving = false;
        }
        if (over) {
            // the game has made itself another body for this world, and only a portal tells it all of what one brings along: what one can do, what one is under and how much one knows
            player.sendAbilitiesUpdate();
            for (StatusEffectInstance e : player.getStatusEffects()) {
                player.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.EntityStatusEffectS2CPacket(player.getId(), e));
            }
            player.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.ExperienceBarUpdateS2CPacket(player.experienceProgress, player.totalExperience, player.experienceLevel));
        }
    }

    /**
     * What somebody has in hand over an open board, or has laid out to make something of, goes back into their pockets before these are changed for the others. The game does so itself, but not before they
     * are taken out of the one world: then it falls to the ground there, in a dream that is taken down or beside a body that cannot pick it up, and a board writes down what lay on it after the reckoning.
     */
    private static void shut(ServerPlayerEntity player) {
        net.minecraft.screen.ScreenHandler board = player.currentScreenHandler;
        ItemStack held = board.getCursorStack();
        if (!held.isEmpty()) {
            board.setCursorStack(ItemStack.EMPTY);
            player.getInventory().offerOrDrop(held);
        }
        if (board != player.playerScreenHandler) {
            player.closeHandledScreen();
        }
        player.playerScreenHandler.onClosed(player);
    }

    /** The plot of the dream this dreamer is in: their own, or their host's when they sleep as someone's guest. */
    public static int plotOf(Dreamer d) {
        return (d.guestOf != null || d.terror != null) && d.guestPlot >= 0 ? d.guestPlot : d.plot;
    }

    /** The player whose dream this dreamer is a guest in, or null. */
    public static UUID hostPlayer(Dreamer d) {
        return d.guestOf;
    }

    // two who have agreed to share a dream: each has touched the other, crouching, with an empty hand
    private static final Map<UUID, long[]> ASKED = new HashMap<>();
    private static final Map<UUID, UUID> ASKED_WHOM = new HashMap<>();
    /** Kept of one who has woken by their own will before. */
    private static final String WOKE = "woke";
    private static final Map<UUID, UUID> AGREED = new HashMap<>();
    private static final Map<UUID, Long> AGREED_UNTIL = new HashMap<>();
    public static int AGREEMENT = 2400;

    /** One player offers another to share a dream; when both have offered, it is agreed for two minutes. */
    public static void offer(ServerPlayerEntity from, ServerPlayerEntity to) {
        long now = from.getServer().getOverworld().getTime();
        if (from.getUuid().equals(ASKED_WHOM.get(to.getUuid())) && ASKED.containsKey(to.getUuid()) && ASKED.get(to.getUuid())[0] > now) {
            AGREED.put(from.getUuid(), to.getUuid());
            AGREED.put(to.getUuid(), from.getUuid());
            AGREED_UNTIL.put(from.getUuid(), now + AGREEMENT);
            AGREED_UNTIL.put(to.getUuid(), now + AGREEMENT);
            ASKED.remove(to.getUuid());
            for (ServerPlayerEntity p : new ServerPlayerEntity[]{from, to}) {
                p.sendMessage(Text.translatable("message.dreamrift.together.agreed", (p == from ? to : from).getDisplayName()), true);
                Sonnik.learn(p, "together");
            }
        } else {
            ASKED.put(from.getUuid(), new long[]{now + AGREEMENT});
            ASKED_WHOM.put(from.getUuid(), to.getUuid());
            from.sendMessage(Text.translatable("message.dreamrift.together.offered", to.getDisplayName()), true);
            to.sendMessage(Text.translatable("message.dreamrift.together.asked", from.getDisplayName()), true);
        }
    }

    /**
     * Whose dream someone falling asleep here joins as an ally: the dream of one they have agreed with, whose body lies within four blocks,
     * or of anyone who sleeps in the same circle of dreamers. Null when the sleep is one's own.
     */
    private static ServerPlayerEntity partner(ServerPlayerEntity player, ServerWorld from, BlockPos at) {
        if (beside != null) {
            return beside;
        }
        long now = player.getServer().getOverworld().getTime();
        boolean circle = Places.inCircle(from, at);
        for (SleepingBodyEntity body : from.getEntitiesByClass(SleepingBodyEntity.class, new net.minecraft.util.math.Box(at).expand(circle ? 9.0 : 4.0, 3.0, circle ? 9.0 : 4.0), e -> !e.isRemoved())) {
            UUID owner = body.getOwner();
            ServerPlayerEntity host = owner == null ? null : player.getServer().getPlayerManager().getPlayer(owner);
            if (host == null || host == player || !isDreaming(host)) {
                continue;
            }
            Dreamer hd = DreamerState.of(host);
            if (!hd.hostType.isEmpty() || hd.guestOf != null) {
                continue;
            }
            boolean agreed = owner.equals(AGREED.get(player.getUuid())) && AGREED_UNTIL.getOrDefault(player.getUuid(), 0L) > now;
            if (agreed || circle && Places.inCircle(from, body.getBlockPos())) {
                return host;
            }
        }
        return null;
    }

    /** Set for the length of one falling asleep: the sleeper whose dream is to be gone into, whatever else is near. */
    private static ServerPlayerEntity beside;

    /** Whether these two have agreed to share a dream, and the agreement still holds. */
    public static boolean agreed(ServerPlayerEntity a, ServerPlayerEntity b) {
        long now = a.getServer().getOverworld().getTime();
        return b.getUuid().equals(AGREED.get(a.getUuid())) && AGREED_UNTIL.getOrDefault(a.getUuid(), 0L) > now;
    }

    /** The player lies down by the body of a sleeping player and goes into that player's dream, asked or not. */
    public static boolean fallAsleepBeside(ServerPlayerEntity guest, ServerPlayerEntity host) {
        beside = host;
        try {
            return fallAsleep(guest, false);
        } finally {
            beside = null;
        }
    }

    /** Whether these two share a dream as allies: host and guest, or two guests of one host. */
    public static boolean allies(ServerPlayerEntity a, ServerPlayerEntity b) {
        Dreamer da = DreamerState.peek(a.getServer(), a.getUuid()), db = DreamerState.peek(b.getServer(), b.getUuid());
        if (da == null || db == null || !da.asleep || !db.asleep) {
            return false;
        }
        // whoever came unasked is nobody's ally
        if (da.intruder || db.intruder) {
            return false;
        }
        return b.getUuid().equals(da.guestOf) || a.getUuid().equals(db.guestOf) || da.guestOf != null && da.guestOf.equals(db.guestOf) || TerrorFight.together(da, db);
    }

    /** Whether this dreamer is master of the dream they are in: Lucid by rank, or by a potion, and the dream is their own. */
    public static boolean lucid(ServerPlayerEntity player, Dreamer d) {
        return d.hostType.isEmpty() && (d.rank >= Dreamer.RANK_LUCID || player.hasStatusEffect(ModEffects.LUCIDITY));
    }

    private static final Map<UUID, int[]> FLIGHT = new HashMap<>();
    /** How long a Lucid dreamer stays in the air at a stretch, in ticks. */
    public static int FLIGHT_TICKS = 200;

    /** Flight in one's own dream: it lasts a while and comes back on the ground. */
    private static void flight(ServerPlayerEntity player, Dreamer d) {
        if (player.isCreative() || player.isSpectator()) {
            return;
        }
        net.minecraft.entity.player.PlayerAbilities ab = player.getAbilities();
        boolean allow = false;
        if (!DreamWorld.isDreamWorld(player.getWorld())) {
            // there is no flying on the common plane: one walks its streams
            allow = false;
        } else if (d.within) {
            // nor in a dream within a dream, where weight runs the other way
            allow = false;
        } else if (d.freeFlight) {
            allow = true;
        } else if (lucid(player, d)) {
            int[] f = FLIGHT.computeIfAbsent(player.getUuid(), k -> new int[1]);
            int budget = d.known.contains("star.wanderer.1") ? FLIGHT_TICKS * 2 : FLIGHT_TICKS;
            if (ab.flying) {
                f[0]++;
            } else if (player.isOnGround()) {
                f[0] = Math.max(0, f[0] - 2);
            }
            allow = f[0] < budget;
            if (!allow && player.isOnGround() && f[0] < budget / 2) {
                allow = true;
            }
        }
        if (ab.allowFlying != allow || !allow && ab.flying) {
            ab.allowFlying = allow;
            if (!allow) {
                ab.flying = false;
            }
            player.sendAbilitiesUpdate();
        }
    }

    private static String special = "";

    /** Lies down with the travel pillow: inside a building whose dream has not been gone through, the dream is that of the place. */
    public static boolean fallAsleepWithPillow(ServerPlayerEntity player) {
        special = "pillow";
        try {
            return fallAsleep(player, false, null);
        } finally {
            special = "";
        }
    }

    /** Steps into the dream of the dragon's egg. */
    public static boolean fallAsleepByEgg(ServerPlayerEntity player) {
        special = GreatDreams.EGG;
        try {
            return fallAsleep(player, false, null);
        } finally {
            special = "";
        }
    }

    /** Who gets out of their bed only to be elsewhere a moment later: those about them are not told that they got up. */
    public static ServerPlayerEntity slippingOff;

    /** Puts the player to sleep where they are: in the bed they lie in, or on the ground. */
    public static boolean fallAsleep(ServerPlayerEntity player, boolean viaBed) {
        return fallAsleep(player, viaBed, null);
    }

    /** As above, but into the dream of {@code host}, a sleeping creature the player has lain down beside; null for the player's own dream. */
    public static boolean fallAsleep(ServerPlayerEntity player, boolean viaBed, net.minecraft.entity.LivingEntity host) {
        MinecraftServer server = player.getServer();
        if (isAsleep(player) || DreamWorld.isDreamWorld(player.getWorld()) || player.hasStatusEffect(ModEffects.WEARINESS) || !player.isAlive()) {
            return false;
        }
        shut(player);
        // (whoever sees themselves got out of bed a moment before the dream is there is not to think that sleep has not come)
        Passage.DROWSY.send(player, null, -1);
        // the dream of the sleep before may still be standing for its last seconds, with guests in it
        PlayerDreams.endLinger(server, player.getUuid());
        Dreamer d = DreamerState.of(player);
        ServerWorld from = player.getServerWorld();
        BlockState bed = null;
        BlockPos at = player.getBlockPos();
        float yaw = player.getYaw();
        if (viaBed && player.getSleepingPosition().isPresent()) {
            at = player.getSleepingPosition().get();
            BlockState st = from.getBlockState(at);
            if (st.getBlock() instanceof BedBlock) {
                bed = st;
                yaw = st.get(BedBlock.FACING).asRotation();
            }
        }
        d.viaBed = bed != null;
        d.bodyWorld = from.getRegistryKey().getValue().toString();
        if (bed != null) {
            d.bodyX = at.getX() + 0.5;
            d.bodyY = at.getY() + 0.5625;
            d.bodyZ = at.getZ() + 0.5;
        } else {
            d.bodyX = player.getX();
            d.bodyY = player.getY();
            d.bodyZ = player.getZ();
        }
        d.bodyYaw = yaw;
        if (player.isSleeping()) {
            // (nobody about is told of it: this one is gone from here when the tick is over, and while the dream is being laid out they would be seen to stand on their pillow)
            slippingOff = player;
            try {
                player.wakeUp(true, true);
            } finally {
                slippingOff = null;
            }
        }
        player.stopRiding();
        if (host == null) {
            d.bedroom = Snapshot.capture(from, at, 5, 1, 5);
            d.hostType = "";
            d.hostUuid = null;
        } else {
            d.hostType = net.minecraft.registry.Registries.ENTITY_TYPE.getId(host.getType()).toString();
            d.hostUuid = host.getUuid();
        }
        d.hostGone = 0;
        // one who falls asleep where the Night Terror is fought does not get to their own dream
        TerrorFight terror = host == null && special.isEmpty() ? TerrorFight.claim(player) : null;
        ServerPlayerEntity sharedWith = host == null && terror == null ? partner(player, from, at) : null;
        d.guestOf = sharedWith == null ? null : sharedWith.getUuid();
        d.guestPlot = sharedWith == null ? -1 : DreamerState.of(sharedWith).home();
        d.intruder = false;
        d.terror = terror == null ? null : terror.boss;
        if (terror != null) {
            d.guestPlot = terror.plot;
            d.hostType = TerrorFight.KIND;
            d.bedroom = null;
        }
        if (sharedWith != null) {
            d.hostType = "minecraft:player";
            d.bedroom = null;
        }
        // deep sleep: by the potion, or in a bed of sleep wood
        d.deep = player.hasStatusEffect(ModEffects.DEEP_SLEEP) || bed != null && bed.isOf(com.windykindy49.dreamrift.registry.ModBlocks.SLEEP_BED);
        d.earned.clear();
        d.gifts.clear();
        d.essence = null;
        d.seeped = 0;
        d.place = "";
        d.placeKey = "";
        d.placeReady = false;
        d.placeDone = false;
        d.template = null;
        d.story = 0;
        d.great = "";
        d.freeFlight = false;
        PlaceDreams.Place place = sharedWith == null && host == null && special.equals("pillow") ? PlaceDreams.find(player, d, from, at) : null;
        // one who has drunk a flask with a dream in it does not come to their own dream this once, but to that one
        Trials.Trial trial = sharedWith == null && terror == null && host == null && place == null && !special.equals(GreatDreams.EGG) ? Trials.take(server, d) : null;
        // whoever has put the card of the hotel under the pillow comes neither to their own dream nor to anyone's, but to its lobby
        boolean hotel = sharedWith == null && terror == null && host == null && place == null && trial == null && special.isEmpty() && com.windykindy49.dreamrift.hotel.Hotel.claims(player, d, from, at);
        if (sharedWith != null || terror != null) {
            d.nightmare = "";
        } else if (hotel) {
            d.hostType = com.windykindy49.dreamrift.hotel.Hotel.HOST;
            d.nightmare = "";
            d.bedroom = null;
        } else if (trial != null) {
            d.hostType = Trials.PREFIX + trial.id;
            d.nightmare = String.join("+", trial.rules);
            d.bedroom = null;
        } else if (place != null) {
            d.place = place.id().toString();
            d.template = place.template();
            d.hostType = "place:" + place.id().getPath();
            d.nightmare = place.rule();
            d.freeFlight = place.reward().equals("end_city");
            d.bedroom = null;
        } else if (special.equals(GreatDreams.EGG)) {
            d.great = GreatDreams.EGG;
            d.template = GreatDreams.template(d.great);
            d.hostType = GreatDreams.mob(d.great);
            d.nightmare = "";
            d.freeFlight = true;
            d.bedroom = null;
        } else if (host == null) {
            d.nightmare = Nightmares.decide(player, d, from, at);
            d.essence = com.windykindy49.dreamrift.block.DreamMobileBlock.essenceOver(from, at);
            d.seeped = Seepage.dreams(from, Seepage.headboard(from, at));
        } else {
            d.nightmare = host instanceof net.minecraft.entity.mob.MobEntity mob && Healing.troubled(mob) ? Healing.rule(mob).id : "";
            if (host instanceof net.minecraft.entity.passive.VillagerEntity villager) {
                d.story = VillageStory.enter(player, d, villager);
            }
            String great = GreatDreams.of(host);
            if (great != null) {
                d.great = great;
                d.template = GreatDreams.template(great);
            }
        }
        d.wakeAfter = hourglass(from, at);
        d.awakened = true;
        if (d.rank < Dreamer.RANK_SLEEPER) {
            d.rank = Dreamer.RANK_SLEEPER;
        }
        d.realHealth = player.getHealth();
        com.windykindy49.dreamrift.net.Net.forged(player, com.windykindy49.dreamrift.forge.Forge.lieDown(player, d));
        d.realFood = player.getHungerManager().getFoodLevel();
        d.realSaturation = player.getHungerManager().getSaturationLevel();

        com.windykindy49.dreamrift.item.EaterItems.onSleep(player, d);
        // the two inventories change places; only what is made to pass between the layers goes along
        PlayerInventory inv = player.getInventory();
        List<ItemStack> carried = takeCrossing(inv, false);
        if (d.plot >= com.windykindy49.dreamrift.plane.Plane.AWAY) {
            // a sleep that was cut short far from home: the dreamer's own plot is the one it always was
            d.plot -= com.windykindy49.dreamrift.plane.Plane.AWAY;
        }
        d.away = false;
        d.rawOnirite = 0;
        for (ItemStack stack : carried) {
            d.rawOnirite += stack.isOf(ModItems.RAW_ONIRITE) ? stack.getCount() : 0;
        }
        d.onPlane = false;
        d.viaPlane = false;
        d.viaAnchor = false;
        d.cameIn = null;
        d.dreamAt = null;
        d.realInventory = inv.writeNbt(new NbtList());
        inv.clear();
        inv.readNbt(d.dreamInventory);
        for (ItemStack stack : carried) {
            DreamVialItem.startSleep(stack);
            inv.insertStack(stack);
        }
        d.asleep = true;
        d.sleepStart = server.getOverworld().getTime();
        d.bump("sleeps_begun", 1);
        d.dreamsThisSleep = 0;
        player.resetStat(Stats.CUSTOM.getOrCreateStat(Stats.TIME_SINCE_REST));

        long seed = player.getUuid().getLeastSignificantBits() ^ d.sleepStart;
        DreamWorld.Built built;
        if (terror != null) {
            built = terror.enter(server, player);
        } else if (hotel) {
            built = com.windykindy49.dreamrift.hotel.Hotel.enter(server, player, d);
        } else if (sharedWith != null) {
            // the dream is already there: one steps into it beside the one who dreams it
            BlockPos door = PlayerDreams.doorstep(server, sharedWith, DreamerState.of(sharedWith));
            built = new DreamWorld.Built(Vec3d.ofBottomCenter(door), DreamerState.of(sharedWith).stormy, 0, 0, 0);
            d.cameIn = Vec3d.ofBottomCenter(door);
            d.intruder = !PlayerDreams.friend(player, sharedWith);
            d.arrivedAt = player.getServer().getOverworld().getTime();
            PlayerDreams.arrived(player, d, sharedWith);
        } else if (trial != null) {
            built = DreamWorld.buildTrial(server, d, seed, trial, player);
            Trials.begun(player, d, trial, built.spawn());
        } else if (place != null || special.equals(GreatDreams.EGG)) {
            built = DreamWorld.buildMobDream(server, d, seed, null, null, false, player);
        } else if (host == null) {
            built = DreamWorld.build(server, d, seed, bed, player);
            com.windykindy49.dreamrift.hotel.own.Own.dreamt(player, d, DreamWorld.origin(d.plot));
            // and this may be a night the Uninvited comes
            Uninvited.onSleep(player, d);
        } else {
            // the scrap of a dream lies there the first time for each kind of creature, and one time in four after that
            boolean scrap = !d.known.contains("fragment." + d.hostType) || player.getRandom().nextInt(4) == 0;
            net.minecraft.nbt.NbtCompound data = host instanceof net.minecraft.entity.passive.MerchantEntity ? host.writeNbt(new net.minecraft.nbt.NbtCompound()) : null;
            built = DreamWorld.buildMobDream(server, d, seed, host.getType(), data, scrap, player);
        }
        d.stormy = built.stormy();
        spawnBody(server, player, d);
        if (player.hasStatusEffect(ModEffects.SLEEPWALKING)) {
            SleepingBodyEntity walker = body(player.getUuid());
            if (walker != null && walker.walk(player.getStatusEffect(ModEffects.SLEEPWALKING).getDuration(), null)) {
                player.removeStatusEffect(ModEffects.SLEEPWALKING);
            }
        }
        com.windykindy49.dreamrift.block.SleepBlocks.WindChimes.heard(from, at);
        from.playSound(null, at, ModSounds.FALL_ASLEEP, SoundCategory.PLAYERS, 0.8F, 1.0F);
        if (!hotel) {
            DreamWorld.hold(server, player.getUuid(), plotOf(d));
        }
        // the dream begins in the room one fell asleep in, on the same pillow, with the same before one's eyes; any other dream one simply finds oneself in
        BlockPos middle = DreamWorld.origin(plotOf(d));
        boolean same = bed != null && d.bedroom != null;
        Passage.ASLEEP.send(player, d.bedroom == null ? null : same ? Passage.pillow(middle) : Passage.ground(Vec3d.ofBottomCenter(middle)), 0);
        move(player, hotel ? com.windykindy49.dreamrift.hotel.Hotel.world(server) : DreamWorld.world(server), built.spawn().x, built.spawn().y, built.spawn().z, same ? Passage.look(bed) : yaw, 0.0F);
        for (ItemStack stack : carried) {
            if (!stack.isEmpty()) {
                player.dropItem(stack, false);
            }
        }
        player.fallDistance = 0.0F;
        player.setHealth(player.getMaxHealth());
        player.getHungerManager().setFoodLevel(20);
        player.extinguish();
        // (how one wakes is said until one has done it once)
        Net.dreamState(player, true, built.stormy(), Wake.SELF, !d.known.contains(WOKE));
        if (hotel) {
            com.windykindy49.dreamrift.hotel.Hotel.arrived(player);
            com.windykindy49.dreamrift.waking.Morning.onSleep(player, d);
            player.playSound(ModSounds.FALL_ASLEEP, SoundCategory.PLAYERS, 0.8F, 1.0F);
            return true;
        }
        Invasion.onSleep(player);
        com.windykindy49.dreamrift.waking.Morning.onSleep(player, d);
        com.windykindy49.dreamrift.plane.Doubles.onSleep(player, d);
        Nightmares.Session nightmare = Nightmares.of(player.getUuid());
        if (nightmare != null) {
            Nightmares.begin(player, nightmare);
            if (nightmare.entry != null) {
                // in the nightmare of doors one stands with one's back to the door one came by
                player.teleport(DreamWorld.world(server), built.spawn().x, built.spawn().y, built.spawn().z,
                    (float)(net.minecraft.util.math.MathHelper.atan2(nightmare.stage.getZ() + 0.5 - built.spawn().z, nightmare.stage.getX() + 0.5 - built.spawn().x) * 180.0 / Math.PI) - 90.0F, 0.0F);
            }
        }
        if (terror != null) {
            // it is a nightmare, and it looks like one
            Net.nightmare(player, true);
        }
        Sonnik.learn(player, terror != null ? "terror" : sharedWith != null ? "together" : trial != null ? "trials" : host == null ? "first_dream" : "mob_dreams");
        if (built.events() > 0) {
            Sonnik.learn(player, "diary");
        }
        player.playSound(ModSounds.FALL_ASLEEP, SoundCategory.PLAYERS, 0.8F, 1.0F);
        if (terror == null && sharedWith == null && host == null && place == null && trial == null && !special.equals(GreatDreams.EGG) && nightmare == null) {
            // one whose anchor stands on the plane is not kept in their own dream: they wake to the dream beside the anchor
            com.windykindy49.dreamrift.plane.Anchor.pull(player, d);
        }
        return true;
    }

    /**
     * Somebody nods off on a chair: their body stays on it, and where they themselves go is for whoever asked for this to say. All that is theirs is noted, and is given back when they wake.
     * It is no night's sleep: nothing is earned by it, and nobody's own dream is built.
     */
    public static boolean nod(ServerPlayerEntity player, Vec3d seat, float yaw, String host) {
        if (isAsleep(player) || !player.isAlive()) {
            return false;
        }
        MinecraftServer server = player.getServer();
        PlayerDreams.endLinger(server, player.getUuid());
        Dreamer d = DreamerState.of(player);
        d.bodyWorld = player.getWorld().getRegistryKey().getValue().toString();
        d.bodyX = seat.x;
        d.bodyY = seat.y;
        d.bodyZ = seat.z;
        d.bodyYaw = yaw;
        d.viaBed = false;
        d.hostType = host;
        d.hostUuid = null;
        d.hostGone = 0;
        d.guestOf = null;
        d.guestPlot = -1;
        d.intruder = false;
        d.terror = null;
        d.deep = false;
        d.earned.clear();
        d.essence = null;
        d.seeped = 0;
        d.place = "";
        d.placeKey = "";
        d.placeReady = false;
        d.placeDone = false;
        d.template = null;
        d.story = 0;
        d.great = "";
        d.freeFlight = false;
        d.nightmare = "";
        d.wakeAfter = 0;
        if (d.plot >= com.windykindy49.dreamrift.plane.Plane.AWAY) {
            d.plot -= com.windykindy49.dreamrift.plane.Plane.AWAY;
        }
        d.away = false;
        d.rawOnirite = 0;
        d.onPlane = false;
        d.viaPlane = false;
        d.viaAnchor = false;
        d.cameIn = null;
        d.dreamAt = null;
        d.realHealth = player.getHealth();
        d.realFood = player.getHungerManager().getFoodLevel();
        d.realSaturation = player.getHungerManager().getSaturationLevel();
        com.windykindy49.dreamrift.net.Net.forged(player, com.windykindy49.dreamrift.forge.Forge.lieDown(player, d));
        d.realInventory = player.getInventory().writeNbt(new NbtList());
        d.asleep = true;
        d.sleepStart = server.getOverworld().getTime();
        d.dreamsThisSleep = 0;
        nodding(player);
        return true;
    }

    /** Sees to it that the body of whoever has nodded off is on its chair. */
    public static void nodding(ServerPlayerEntity player) {
        if (body(player.getUuid()) == null) {
            spawnBody(player.getServer(), player, DreamerState.of(player));
            SleepingBodyEntity body = body(player.getUuid());
            if (body != null) {
                body.sit();
            }
        }
    }

    private static void spawnBody(MinecraftServer server, ServerPlayerEntity player, Dreamer d) {
        ServerWorld world = server.getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(d.bodyWorld)));
        if (world == null) {
            return;
        }
        BlockPos at = BlockPos.ofFloored(d.bodyX, d.bodyY, d.bodyZ);
        SleepingBodyEntity.holdChunk(world, at);
        world.getChunk(at);
        SleepingBodyEntity body = new SleepingBodyEntity(ModEntities.SLEEPING_BODY, world);
        body.setOwner(player.getUuid(), player.getGameProfile().getName());
        body.setInBed(d.viaBed);
        body.refreshPositionAndAngles(d.bodyX, d.bodyY, d.bodyZ, d.bodyYaw, 0.0F);
        world.spawnEntity(body);
        BODIES.put(player.getUuid(), body);
    }

    /** Carries whoever sleeps to another place, bed or no bed: their body, and with it where they are going to wake. */
    public static void carry(ServerPlayerEntity player, ServerWorld to, Vec3d at, float yaw) {
        Dreamer d = DreamerState.of(player);
        SleepingBodyEntity lying = BODIES.remove(player.getUuid());
        if (lying != null) {
            lying.discard();
        }
        d.bodyWorld = to.getRegistryKey().getValue().toString();
        d.bodyX = at.x;
        d.bodyY = at.y;
        d.bodyZ = at.z;
        d.bodyYaw = yaw;
        d.viaBed = false;
        spawnBody(player.getServer(), player, d);
    }

    /** How long the hourglass by the bed lets this sleep last, in ticks; 0 when there is none or it is not turned. */
    private static int hourglass(ServerWorld world, BlockPos bed) {
        for (BlockPos p : BlockPos.iterate(bed.add(-3, -1, -3), bed.add(3, 2, 3))) {
            BlockState st = world.getBlockState(p);
            if (st.isOf(ModBlocks.SLEEP_HOURGLASS) && st.get(SleepHourglassBlock.SETTING) > 0) {
                long tod = world.getTimeOfDay() % 24000L;
                long night = tod >= 12000L ? Math.max(TimeRules.PREDAWN - tod, 1200L) : 9000L;
                int setting = st.get(SleepHourglassBlock.SETTING);
                return (int)(setting == 1 ? night / 3L : setting == 2 ? night / 2L : night);
            }
        }
        return 0;
    }

    public static void tryWake(ServerPlayerEntity player) {
        Dreamer d = DreamerState.of(player);
        if (com.windykindy49.dreamrift.hotel.Hotel.is(player.getWorld())) {
            com.windykindy49.dreamrift.hotel.Hotel.tryWake(player);
        } else if (player.getServer().getOverworld().getTime() - d.sleepStart < LOCK) {
            player.sendMessage(Text.translatable("message.dreamrift.too_deep"), true);
        } else if (com.windykindy49.dreamrift.deep.Deep.mayWake(player)) {
            wake(player, Wake.SELF, 0.0F, null);
        }
    }

    public static void onBodyHit(SleepingBodyEntity body, DamageSource source, float amount) {
        // (behind the door of a permanent guest nobody gets at a sleeper)
        if (com.windykindy49.dreamrift.hotel.own.Own.shields(body) && !source.isOf(net.minecraft.entity.damage.DamageTypes.GENERIC_KILL)) {
            return;
        }
        ServerPlayerEntity owner = body.getServer().getPlayerManager().getPlayer(body.getOwner());
        if (owner != null && isAsleep(owner)) {
            // one put to sleep by another a moment ago, where the server shields such sleepers, cannot be hurt yet
            if (DreamerState.of(owner).shieldUntil > body.getServer().getOverworld().getTime()) {
                return;
            }
            wake(owner, Wake.DAMAGE, amount, source);
        } else {
            body.discard();
        }
    }

    /** Wakes whoever lies there: bell, alarm clock, one of the Sleepless. */
    public static boolean rouse(SleepingBodyEntity body) {
        ServerPlayerEntity owner = body.getServer().getPlayerManager().getPlayer(body.getOwner());
        if (owner != null && isAsleep(owner)) {
            if (DreamerState.of(owner).deep) {
                return false;
            }
            // a cloud sheep by the sleeper takes most of the noise into its wool
            if (Companions.muffles(body.getServer(), owner.getUuid()) && owner.getRandom().nextInt(3) != 0) {
                return false;
            }
            wake(owner, Wake.WOKEN, 0.0F, null);
        } else {
            body.discard();
        }
        return true;
    }

    public static void wake(ServerPlayerEntity player, Wake reason, float damage, DamageSource source) {
        Dreamer d = DreamerState.of(player);
        boolean dash = reason == Wake.DAMAGE && com.windykindy49.dreamrift.forge.ForgeEffects.asleepHas(player.getServer(), player.getUuid(), "waking_dash");
        if (!d.asleep) {
            return;
        }
        shut(player);
        // out of the room under the bed first, with one's own pockets again: whatever one wakes into, nothing of the room goes along
        com.windykindy49.dreamrift.bed.Rooms.beforeWake(player, d, reason);
        com.windykindy49.dreamrift.hotel.own.Own.beforeWake(player, d);
        // with the coin under the pillow one may come to somewhere that is not the waking world, though it looks like it
        if (com.windykindy49.dreamrift.waking.Morning.instead(player, d, reason)) {
            return;
        }
        Gaze.abort(player);
        MinecraftServer server = player.getServer();
        com.windykindy49.dreamrift.Dreamrift.LOG.debug("{} wakes: {}", player.getGameProfile().getName(), reason);
        if (System.getProperty("dreamrift.selftest") != null) {
            com.windykindy49.dreamrift.Dreamrift.LOG.info("SELFTEST note: wake " + reason + " hp=" + player.getHealth() + " at " + player.getPos());
        }
        boolean everybody = TimeRules.everybodyDreams(server);
        ServerWorld to = server.getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(d.bodyWorld)));
        if (to == null) {
            to = server.getOverworld();
        }
        Vec3d at = new Vec3d(d.bodyX, d.bodyY, d.bodyZ);
        SleepingBodyEntity lying = body(player.getUuid());
        if (lying != null && !lying.isInBed()) {
            at = lying.getPos();
            d.bodyYaw = lying.getYaw();
            d.viaBed = false;
        }
        boolean nightmare = !d.nightmare.isEmpty();
        float look = d.bodyYaw;
        Vec3d pillow = Passage.ground(at);
        if (d.viaBed) {
            BlockPos bedPos = BlockPos.ofFloored(d.bodyX, d.bodyY, d.bodyZ);
            BlockState st = to.getBlockState(bedPos);
            if (st.getBlock() instanceof BedBlock) {
                Direction facing = st.get(BedBlock.FACING);
                look = Passage.look(st);
                pillow = Passage.pillow(bedPos);
                Optional<Vec3d> out = BedBlock.findWakeUpPosition(EntityType.PLAYER, to, bedPos, facing, d.bodyYaw);
                if (out.isPresent()) {
                    at = out.get();
                }
            }
        }
        finish(player, d, reason, true);
        if (reason != Wake.LEFT) {
            (reason.soft() ? Passage.AWAKE : reason == Wake.FALL ? Passage.FALL : Passage.START).send(player, lying != null && lying.sits() ? null : pillow, 0);
        }
        move(player, to, at.x, at.y, at.z, look, 0.0F);
        player.fallDistance = 0.0F;
        player.setVelocity(Vec3d.ZERO);
        player.velocityModified = true;
        for (ItemStack stack : PENDING_DROPS) {
            if (!stack.isEmpty() && !player.getInventory().insertStack(stack)) {
                ItemEntity drop = player.dropItem(stack, false);
                if (drop != null) {
                    drop.setPickupDelay(0);
                }
            }
        }
        PENDING_DROPS.clear();
        if (reason == Wake.DAMAGE && damage > 0.0F && source != null) {
            player.timeUntilRegen = 0;
            player.damage(source, damage);
        }
        if (reason == Wake.DAMAGE) {
            // a blow brings one back stunned for a second; out of the middle of a nightmare, unable to move for two
            int stun = nightmare ? 40 : 20;
            boolean dashed = com.windykindy49.dreamrift.forge.ForgeEffects.dash(player, dash);
            if (!dashed) {
                player.addStatusEffect(new StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.SLOWNESS, stun, nightmare ? 9 : 3, true, false, false));
            }
            if (nightmare && !dashed) {
                player.addStatusEffect(new StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.JUMP_BOOST, stun, 128, true, false, false));
                player.addStatusEffect(new StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.MINING_FATIGUE, stun, 4, true, false, false));
            }
        }
        com.windykindy49.dreamrift.block.SleepBlocks.WindChimes.heard(to, player.getBlockPos());
        to.playSound(null, player.getBlockPos(), reason.soft() ? ModSounds.WAKE_UP : ModSounds.WAKE_SHOCK, SoundCategory.PLAYERS, 0.9F, 1.0F);
        com.windykindy49.dreamrift.bed.Rooms.afterWake(player, d);
        TimeRules.onWake(server, player, reason, everybody);
        com.windykindy49.dreamrift.waking.Morning.onWake(player, d, reason);
    }

    private static final List<ItemStack> PENDING_DROPS = new ArrayList<>();

    /** Everything about waking except the journey back: inventories, health, the body, the count of sleeps. */
    private static void finish(ServerPlayerEntity player, Dreamer d, Wake reason, boolean willMove) {
        MinecraftServer server = player.getServer();
        com.windykindy49.dreamrift.waking.Morning.onFinish(player, d);
        com.windykindy49.dreamrift.quiet.Quiet.onFinish(player, d);
        // (for those who do not come here by way of wake: who leave the game, or are taken elsewhere)
        com.windykindy49.dreamrift.bed.Rooms.beforeWake(player, d, reason);
        com.windykindy49.dreamrift.hotel.own.Own.beforeWake(player, d);
        long slept = server.getOverworld().getTime() - d.sleepStart;
        boolean ownDream = d.hostType.isEmpty();
        boolean wasNightmare = !d.nightmare.isEmpty();
        // a dream goes out with the one who dreams it, though not at once: whoever is in it has five seconds yet (see the end of this)
        List<ServerPlayerEntity> guests = new ArrayList<>();
        if (ownDream || d.away) {
            for (ServerPlayerEntity guest : server.getPlayerManager().getPlayerList()) {
                if (guest != player && player.getUuid().equals(DreamerState.of(guest).guestOf) && isAsleep(guest)) {
                    guests.add(guest);
                }
            }
        }
        // what stands on the garden beds of one's own dream is remembered before the dream goes
        Garden.remember(server, player.getUuid(), d);
        d.guestOf = null;
        d.guestPlot = -1;
        d.intruder = false;
        DreamWorld.releaseAway(server, player.getUuid());
        if (d.terror != null) {
            TerrorFight fight = TerrorFight.byBoss(d.terror);
            d.terror = null;
            if (fight != null) {
                fight.leave(server, player.getUuid());
            }
            Net.nightmare(player, false);
        }
        Crypt.onWake(player, d);
        com.windykindy49.dreamrift.hotel.Hotel.onWake(player, d, reason);
        com.windykindy49.dreamrift.deep.Deep.onWake(player, reason);
        com.windykindy49.dreamrift.plane.Plane.onWake(player, d);
        Nightmares.end(player, d);
        FLIGHT.remove(player.getUuid());
        if (!player.isCreative() && !player.isSpectator()) {
            player.interactionManager.getGameMode().setAbilities(player.getAbilities());
            player.sendAbilitiesUpdate();
        }
        d.deep = false;
        PlayerInventory inv = player.getInventory();
        // a run of a bottled dream that is lost costs the flask and nothing else: what was gathered stays gathered
        boolean trialRun = d.hostType.startsWith(Trials.PREFIX);
        if (trialRun) {
            Trials.onWake(player, d);
        }
        boolean lost = (reason == Wake.DEATH || reason == Wake.FALL) && !trialRun;
        // one who has the third star of the Guardian loses half of what the sleep gathered, not all of it
        boolean half = lost && Stars.has(d, "guardian", 3);
        com.windykindy49.dreamrift.waking.Hindrance.tithe(player, d, lost);
        int melted = 0, washed = 0;
        for (int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getStack(i);
            if (stack.isOf(ModItems.DREAM)) {
                melted += stack.getCount();
                inv.setStack(i, ItemStack.EMPTY);
            } else if (stack.getItem() instanceof DreamVialItem) {
                washed += lost ? DreamVialItem.fresh(stack) - (half ? DreamVialItem.fresh(stack) / 2 : 0) : 0;
                DreamVialItem.endSleep(stack, lost, half);
            }
        }
        // what a dreamer of the plane lost by falling or dying there the streams carry down to the shoals of the lost
        if (lost && melted + washed > 0 && com.windykindy49.dreamrift.plane.Plane.is(player.getWorld())) {
            com.windykindy49.dreamrift.plane.PlanePlaces.washUp(server, melted + washed);
        }
        List<ItemStack> carried = takeCrossing(inv, true);
        for (ItemStack stack : carried) {
            if (stack.isOf(ModItems.DREAM_ESSENCE) && !d.great.isEmpty()) {
                d.known.add("great." + d.great);
            }
            String mob = stack.isOf(ModItems.DREAM_FRAGMENT) ? com.windykindy49.dreamrift.item.DreamFragmentItem.mob(stack) : null;
            if (mob != null && d.known.add("fragment." + mob)) {
                int kinds = d.bump("fragment_kinds", 1);
                if (kinds % 10 == 0 && d.known.add("starred.fragments." + kinds / 10)) {
                    Stars.earn(player, "fragments");
                }
                Sonnik.learn(player, "fragments");
            }
        }
        d.hostType = "";
        d.hostUuid = null;
        d.dreamInventory = inv.writeNbt(new NbtList());
        inv.clear();
        inv.readNbt(d.realInventory);
        d.realInventory = new NbtList();
        PENDING_DROPS.clear();
        if (willMove) {
            PENDING_DROPS.addAll(carried);
        } else {
            for (ItemStack stack : carried) {
                if (!inv.insertStack(stack)) {
                    player.dropItem(stack, false);
                }
            }
        }
        d.asleep = false;
        player.setHealth(Math.max(1.0F, Math.min(d.realHealth, player.getMaxHealth())));
        player.getHungerManager().setFoodLevel(d.realFood);
        player.getHungerManager().setSaturationLevel(d.realSaturation);
        player.extinguish();
        SleepingBodyEntity body = BODIES.remove(player.getUuid());
        if (body != null) {
            body.discard();
        }
        long day = server.getOverworld().getTimeOfDay() / 24000L;
        boolean full = slept >= FULL_SLEEP && d.lastFullSleepDay != day;
        if (full) {
            d.lastFullSleepDay = day;
            d.fullSleeps++;
            Companions.onFullSleep(player, d);
            if (d.rawOnirite > 0) {
                // it lay in the pocket for a whole sleep: one sleep ripens one crystal. What was carried may still be on its way back to the pockets
                boolean ripe = swap(player, ModItems.RAW_ONIRITE, ModItems.MATURE_ONIRITE);
                for (int i = 0; i < PENDING_DROPS.size() && !ripe; i++) {
                    if (PENDING_DROPS.get(i).isOf(ModItems.RAW_ONIRITE)) {
                        PENDING_DROPS.get(i).decrement(1);
                        PENDING_DROPS.add(new ItemStack(ModItems.MATURE_ONIRITE));
                        ripe = true;
                    }
                }
                if (ripe) {
                    Sonnik.learn(player, "onirite");
                }
            }
            Sonnik.learn(player, "time");
            if (ownDream) {
                Seepage.onFullSleep(player, d);
            }
        }
        Gifts.onWake(player, d, reason.own, full, ownDream, wasNightmare);
        com.windykindy49.dreamrift.forge.ForgeEffects.sleepEnded(player, d, reason, full, slept, TimeRules.wasLong(player.getUuid()));
        ServerWorld bodyWorld = server.getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(d.bodyWorld)));
        PlaceDreams.onWake(player, d, bodyWorld, BlockPos.ofFloored(d.bodyX, d.bodyY, d.bodyZ));
        d.great = "";
        d.story = 0;
        for (net.minecraft.nbt.NbtElement e : d.pending) {
            ItemStack earned = ItemStack.fromNbt((net.minecraft.nbt.NbtCompound)e);
            if (!earned.isEmpty() && !inv.insertStack(earned)) {
                player.dropItem(earned, false);
            }
        }
        d.pending = new NbtList();
        if (reason == Wake.DAMAGE) {
            Sonnik.learn(player, "body");
        }
        if (trialRun) {
            // (nor does it leave one too broken to sleep)
        } else if (reason == Wake.DEATH) {
            player.addStatusEffect(new StatusEffectInstance(ModEffects.WEARINESS, Stars.has(d, "guardian", 5) ? 1800 : 3600, 0, false, false, true));
        } else if (reason == Wake.FALL) {
            player.addStatusEffect(new StatusEffectInstance(ModEffects.WEARINESS, Stars.has(d, "guardian", 5) ? 900 : 1800, 0, false, false, true));
        }
        Net.dreamState(player, false, false, reason, false);
        if (reason.own) {
            d.known.add(WOKE);
        }
        Uninvited.onWake(player, d);
        Loom.onWake(player, d);
        Inner.onWake(player, d);
        com.windykindy49.dreamrift.plane.NestRun.onWake(player);
        com.windykindy49.dreamrift.plane.Doubles.onWake(player, d, d.dreamsThisSleep);
        PlayerDreams.morning(player, d);
        ServerWorld dreams = DreamWorld.world(server);
        if (!guests.isEmpty() && dreams != null && d.plot >= 0 && reason != Wake.LEFT) {
            // the dream stands while its rift flickers, then the guests are put out and it is taken down
            PlayerDreams.linger(server, player.getUuid(), d.plot, d.built, guests);
            d.built = new int[0];
            return;
        }
        for (ServerPlayerEntity guest : guests) {
            PlayerDreams.expel(guest);
        }
        if (dreams != null && d.plot >= 0) {
            DreamWorld.clear(dreams, d, DreamWorld.origin(d.plot));
        }
        DreamWorld.release(server, player.getUuid());
    }

    /** Takes out of the inventory the things that pass between the layers: both ways always, and on waking also what only passes into the waking world. */
    private static List<ItemStack> takeCrossing(PlayerInventory inv, boolean waking) {
        List<ItemStack> out = new ArrayList<>();
        for (int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getStack(i);
            if (!stack.isEmpty() && (stack.isIn(ModTags.CROSSES_LAYERS) || waking && stack.isIn(ModTags.PASSES_TO_WAKING) || Onirite.carries(inv.player, stack)
                || waking && com.windykindy49.dreamrift.forge.ForgeEffects.found(stack))) {
                if (waking && com.windykindy49.dreamrift.forge.ForgeEffects.found(stack)) {
                    // a loyal thing found where it waited: it waits no longer
                    com.windykindy49.dreamrift.forge.ForgeEffects.carriedOut(DreamerState.of(inv.player), stack);
                }
                out.add(stack);
                inv.setStack(i, ItemStack.EMPTY);
            }
        }
        return out;
    }
}
