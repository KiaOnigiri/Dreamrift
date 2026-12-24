package com.windykindy49.dreamrift.waking;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.enums.BedPart;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * The coin that stands on its edge: the one way into a false morning. It stands on the pillow of whoever has beaten the Night Terror, once, and waits.
 * One takes it or leaves it; one lays it under a pillow with a dreamer's headboard by it, and the next waking is false; one takes it out again, and the
 * chapter is silent where it stopped. Lost, it is found where it was found the first time: one feels under one's pillow for it.
 *
 * Tossed, it tells whether one is awake. Awake it falls on a side, and the side is a little luck or a little bad luck for a minute. In a dream it
 * stands on its edge.
 */
public final class Coin {
    /** For how long a toss gives luck, or takes it, in ticks. */
    static int LUCK = 1200;
    /** The coins that can be seen lying by a bed, by whose they are. */
    private static final Map<UUID, WakingCoinEntity> SHOWN = new HashMap<>();
    static final String SERIAL = "Serial";

    private Coin() {
    }

    static void init() {
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> SHOWN.clear());
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            BlockState state = world.getBlockState(hit.getBlockPos());
            if (!(state.getBlock() instanceof BedBlock) || player.isSpectator() || WakingWorld.is(world)) {
                return ActionResult.PASS;
            }
            ItemStack held = player.getStackInHand(hand);
            BlockPos pillow = pillow(state, hit.getBlockPos());
            if (held.isOf(WakingThings.COIN)) {
                if (player instanceof ServerPlayerEntity sp) {
                    if (!lay(sp, held, pillow)) {
                        // this bed is not one it can be laid in: it is a coin like another there, and the bed is a bed
                        return ActionResult.PASS;
                    }
                    sp.swingHand(hand, true);
                    return ActionResult.SUCCESS;
                }
                return SleepManager.headboardNear(world, pillow) ? ActionResult.SUCCESS : ActionResult.PASS;
            }
            if (hand == Hand.MAIN_HAND && held.isEmpty() && player.isSneaking() && player instanceof ServerPlayerEntity sp && feel(sp, pillow)) {
                sp.swingHand(hand, true);
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
    }

    static BlockPos pillow(BlockState bed, BlockPos at) {
        return bed.get(BedBlock.PART) == BedPart.HEAD ? at.toImmutable() : at.offset(bed.get(BedBlock.FACING)).toImmutable();
    }

    static ItemStack stack(Dreamer d) {
        ItemStack coin = new ItemStack(WakingThings.COIN);
        coin.getOrCreateNbt().putInt(SERIAL, WakingData.serial(d));
        return coin;
    }

    /** Whether this is the coin that counts for this dreamer. One out of the box of a creative player is taken for it. */
    static boolean counts(Dreamer d, ItemStack coin) {
        return !coin.hasNbt() || !coin.getNbt().contains(SERIAL) || coin.getNbt().getInt(SERIAL) == WakingData.serial(d);
    }

    /** One has woken in earnest. On the first morning after the Night Terror has been beaten the coin is there. */
    static void onWake(ServerPlayerEntity player, Dreamer d) {
        if (!Waking.open(d) || WakingData.coin(d) != WakingData.NONE || !d.viaBed) {
            return;
        }
        BlockPos pillow = BlockPos.ofFloored(d.bodyX, d.bodyY, d.bodyZ);
        ServerWorld world = player.getServer().getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(d.bodyWorld)));
        if (world == null || !(world.getBlockState(pillow).getBlock() instanceof BedBlock) || !SleepManager.headboardNear(world, pillow)) {
            return;
        }
        WakingData.of(d).putInt("serial", WakingData.serial(d) + 1);
        WakingData.coin(d, WakingData.ON_PILLOW, pillow, d.bodyWorld);
        show(player.getServer(), player.getUuid(), d);
        Sonnik.learn(player, "waking_coin");
    }

    /** Lays it under the pillow. */
    private static boolean lay(ServerPlayerEntity player, ItemStack held, BlockPos pillow) {
        Dreamer d = DreamerState.of(player);
        World world = player.getWorld();
        if (!Waking.open(d) || SleepManager.isAsleep(player) || !SleepManager.headboardNear(world, pillow) || !counts(d, held)) {
            return false;
        }
        // one that was still lying somewhere else is this one
        WakingData.coin(d, WakingData.UNDER, pillow, world.getRegistryKey().getValue().toString());
        held.decrement(1);
        hide(player.getUuid());
        show(player.getServer(), player.getUuid(), d);
        world.playSound(null, pillow, WakingThings.COIN_PILLOW, SoundCategory.BLOCKS, 0.7F, 1.0F);
        Sonnik.learn(player, "waking_coin");
        WakingBook.mark(d, "laid");
        return true;
    }

    /** Feels under the pillow with an empty hand: takes out the coin that lies there; or finds the one that was lost. */
    private static boolean feel(ServerPlayerEntity player, BlockPos pillow) {
        Dreamer d = DreamerState.of(player);
        String world = player.getWorld().getRegistryKey().getValue().toString();
        if (!Waking.open(d) || SleepManager.isAsleep(player)) {
            return false;
        }
        if (pillow.equals(WakingData.coinBed(d)) && world.equals(WakingData.coinWorld(d))) {
            give(player, d);
            return true;
        }
        if (WakingData.coin(d) != WakingData.TAKEN || !SleepManager.headboardNear(player.getWorld(), pillow) || carries(player, d)) {
            return false;
        }
        // the lost one is from now on a piece of metal
        WakingData.of(d).putInt("serial", WakingData.serial(d) + 1);
        give(player, d);
        return true;
    }

    private static boolean carries(ServerPlayerEntity player, Dreamer d) {
        for (net.minecraft.inventory.Inventory inv : new net.minecraft.inventory.Inventory[]{player.getInventory(), player.getEnderChestInventory()}) {
            for (int i = 0; i < inv.size(); i++) {
                if (inv.getStack(i).isOf(WakingThings.COIN) && counts(d, inv.getStack(i))) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void give(ServerPlayerEntity player, Dreamer d) {
        ItemStack coin = stack(d);
        WakingData.coin(d, WakingData.TAKEN, null, null);
        hide(player.getUuid());
        if (player.getMainHandStack().isEmpty()) {
            player.getInventory().setStack(player.getInventory().selectedSlot, coin);
        } else if (!player.getInventory().insertStack(coin)) {
            player.dropItem(coin, false);
        }
        player.getWorld().playSound(null, player.getBlockPos(), WakingThings.COIN_PILLOW, SoundCategory.PLAYERS, 0.7F, 1.15F);
    }

    /** Somebody reaches for the coin on a pillow or under it. */
    static void take(ServerPlayerEntity player, WakingCoinEntity coin) {
        Dreamer d = DreamerState.of(player);
        if (!player.getUuid().equals(coin.owner())) {
            return;
        }
        if (WakingWorld.is(player.getWorld())) {
            // in a dream one takes the coin of the dream
            coin.discard();
            player.getInventory().offerOrDrop(stack(d));
        } else {
            give(player, d);
        }
    }

    // ------------------------------------------------------------------------------------------------ seen by the bed

    static void hide(UUID owner) {
        WakingCoinEntity shown = SHOWN.remove(owner);
        if (shown != null) {
            shown.discard();
        }
    }

    private static WakingCoinEntity show(MinecraftServer server, UUID owner, Dreamer d) {
        BlockPos pillow = WakingData.coinBed(d);
        ServerWorld world = pillow == null ? null : server.getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(WakingData.coinWorld(d))));
        if (world == null || !world.shouldTickEntity(pillow)) {
            return null;
        }
        WakingCoinEntity coin = put(world, pillow, owner, WakingData.coin(d) == WakingData.UNDER);
        SHOWN.put(owner, coin);
        return coin;
    }

    /** Sets a coin on a pillow, or under it, with its rim out. */
    static WakingCoinEntity put(ServerWorld world, BlockPos pillow, UUID owner, boolean under) {
        BlockState bed = world.getBlockState(pillow);
        Direction to = bed.getBlock() instanceof BedBlock ? bed.get(BedBlock.FACING) : Direction.NORTH, side = to.rotateYClockwise();
        WakingCoinEntity coin = new WakingCoinEntity(WakingThings.COIN_ENTITY, world);
        double a = under ? 0.16 : 0.12, b = under ? 0.3 : 0.0;
        Vec3d at = Vec3d.ofBottomCenter(pillow).add(to.getOffsetX() * a + side.getOffsetX() * b, under ? 0.40 : 0.5625, to.getOffsetZ() * a + side.getOffsetZ() * b);
        coin.refreshPositionAndAngles(at.x, at.y, at.z, to.asRotation(), 0.0F);
        coin.owner(owner);
        coin.pose(under ? WakingCoinEntity.UNDER : WakingCoinEntity.PILLOW);
        coin.setNoGravity(true);
        world.spawnEntity(coin);
        return coin;
    }

    static void tick(MinecraftServer server) {
        if (server.getTicks() % 20 != 7) {
            return;
        }
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            Dreamer d = DreamerState.peek(server, player.getUuid());
            BlockPos pillow = d == null ? null : WakingData.coinBed(d);
            WakingCoinEntity shown = SHOWN.get(player.getUuid());
            if (pillow == null || Waking.ON == 0) {
                if (shown != null) {
                    hide(player.getUuid());
                }
                continue;
            }
            ServerWorld world = server.getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(WakingData.coinWorld(d))));
            if (world == null || !world.shouldTickEntity(pillow)) {
                continue;
            }
            if (!(world.getBlockState(pillow).getBlock() instanceof BedBlock)) {
                // the bed is gone: the coin lies where it was
                hide(player.getUuid());
                ItemEntity coin = new ItemEntity(world, pillow.getX() + 0.5, pillow.getY() + 0.3, pillow.getZ() + 0.5, stack(d));
                coin.setNeverDespawn();
                world.spawnEntity(coin);
                WakingData.coin(d, WakingData.TAKEN, null, null);
            } else if (shown == null || shown.isRemoved() || shown.getWorld() != world || shown.squaredDistanceTo(Vec3d.ofCenter(pillow)) > 1.5) {
                hide(player.getUuid());
                show(server, player.getUuid(), d);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ tossed

    static void toss(ServerPlayerEntity player, ItemStack held) {
        ServerWorld world = player.getServerWorld();
        WakingCoinEntity coin = new WakingCoinEntity(WakingThings.COIN_ENTITY, world);
        Vec3d way = Vec3d.fromPolar(0.0F, player.getYaw());
        coin.refreshPositionAndAngles(player.getX() + way.x * 0.45, player.getEyeY() - 0.35, player.getZ() + way.z * 0.45, player.getYaw(), 0.0F);
        coin.owner(player.getUuid());
        int falls = SleepManager.isAsleep(player) ? WakingCoinEntity.EDGE : world.random.nextBoolean() ? WakingCoinEntity.HEADS : WakingCoinEntity.TAILS;
        coin.fly(held.split(1), falls, new Vec3d(way.x * 0.05, 0.34, way.z * 0.05));
        world.spawnEntity(coin);
        world.playSound(null, player.getBlockPos(), WakingThings.COIN_TOSS, SoundCategory.PLAYERS, 0.8F, 1.0F);
    }

    static void fallen(ServerPlayerEntity player, int side) {
        if (side == WakingCoinEntity.EDGE) {
            Sonnik.learn(player, "waking_coin");
            return;
        }
        // the one side takes back what the other gave
        player.removeStatusEffect(side == WakingCoinEntity.HEADS ? StatusEffects.UNLUCK : StatusEffects.LUCK);
        player.addStatusEffect(new StatusEffectInstance(side == WakingCoinEntity.HEADS ? StatusEffects.LUCK : StatusEffects.UNLUCK, LUCK, 0, false, false, true));
    }
}
