package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.entity.RiftEntity;
import com.windykindy49.dreamrift.item.DreamFragmentItem;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * A dream within a dream. Once in a while the dream of a creature has a second rift in it, turned on its head. Behind it hangs a small
 * dream where weight runs the other way: the ground is overhead, one falls up to it and walks under it, and whoever steps off its edge
 * or into one of its holes falls on up, out of the dream. There are twice the dreams there, and things that are not found outside.
 */
public final class Inner {
    /** One creature's dream in so many has a second rift. */
    public static int ONE_IN = 8;
    /** How far above the ground of the outer dream the ground of the inner one hangs, and how wide the inner dream is. */
    public static final int UP = 84, RADIUS = 10;
    /** How far above its ground one has to fall to be out of it, and how far below it one is no longer in it. */
    public static final int FALLS_OUT = 26, BELOW = 14;
    /** How many holes its ground has. */
    public static final int HOLES = 2;
    /** For the tests: 1 every creature's dream has one, 0 none has, -1 as chance has it. */
    public static int forced = -1;
    private static final Map<UUID, Integer> STEPPED = new HashMap<>();

    private Inner() {
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(Inner::tick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> STEPPED.clear());
    }

    /** Whether weight runs the other way for this one now. */
    public static boolean inverted(net.minecraft.entity.LivingEntity entity) {
        return entity.hasStatusEffect(ModEffects.INVERSION);
    }

    /** The dream of a creature has been built: one time in eight a second rift is set at its far end, and the dream behind it hung above. */
    static void furnish(DreamWorld.Plan plan, ServerPlayerEntity player, Dreamer d, BlockPos o, BlockPos lying, BlockPos stand, EntityType<?> host, MobDreams.Template t) {
        d.inner = null;
        d.innerBack = null;
        d.within = false;
        // only the plain dream of a creature: not a nightmare, not one of the great dreams, not a dream that tells a story, not the dream of the Uninvited
        if (host == null || player == null || !d.nightmare.isEmpty() || !d.great.isEmpty() || d.story != 0 || d.template != null || host == ModEntities.UNINVITED || forced == 0
            || forced < 0 && plan.random.nextInt(ONE_IN) != 0) {
            return;
        }
        ServerWorld world = plan.world;
        // the second rift hangs as far from the way in as there is room, but not over what lies or stands in the dream already
        BlockPos far = null;
        double best = -1.0;
        for (BlockPos s : plan.spots) {
            double from = s.getSquaredDistance(stand);
            if (from > best && s.getSquaredDistance(lying) >= 12.0 && world.getOtherEntities(null, new net.minecraft.util.math.Box(s).expand(1.6, 1.0, 1.6)).isEmpty()) {
                best = from;
                far = s;
            }
        }
        if (far == null || best < 36.0) {
            return;
        }
        BlockPos c = o.up(UP);
        java.util.Random random = plan.random;
        int r = RADIUS;
        // where one comes in and goes out, and where the best of it hangs
        BlockPos in = c.add(0, -1, -r + 3), out = c.add(0, -1, -r + 2), prize = c.add(0, -1, r - 3);
        List<int[]> holes = new ArrayList<>();
        for (int tries = 0; tries < 40 && holes.size() < HOLES; tries++) {
            int hx = random.nextInt(r * 2 - 7) - r + 4, hz = random.nextInt(r * 2 - 7) - r + 4;
            if (hx * hx + hz * hz > (r - 4) * (r - 4) || Math.abs(hx) < 3 && (hz < -r + 7 || hz > r - 7)) {
                continue;
            }
            boolean apart = true;
            for (int[] h : holes) {
                apart &= (h[0] - hx) * (h[0] - hx) + (h[1] - hz) * (h[1] - hz) > 25;
            }
            if (apart) {
                holes.add(new int[]{hx, hz});
            }
        }
        // turf shows its green only from above: seen from under, it would be bare earth, so what is overhead here is moss
        BlockState surface = t.ground().isOf(Blocks.GRASS_BLOCK) || t.ground().isOf(Blocks.PODZOL) || t.ground().isOf(Blocks.DIRT_PATH) ? Blocks.MOSS_BLOCK.getDefaultState() : t.ground();
        boolean[][] ground = new boolean[r * 2 + 1][r * 2 + 1], taken = new boolean[r * 2 + 1][r * 2 + 1];
        for (int dz = -r; dz <= r; dz++) {
            for (int dx = -r; dx <= r; dx++) {
                double dist = Math.sqrt(dx * dx + dz * dz);
                if (dist > r + 0.3) {
                    continue;
                }
                boolean hole = false;
                for (int[] h : holes) {
                    hole |= (h[0] - dx) * (h[0] - dx) + (h[1] - dz) * (h[1] - dz) <= 3;
                }
                if (hole) {
                    continue;
                }
                // the same earth as below, the other way up: what was underfoot is overhead, and the roots of it go up into the dark
                plan.set(c.add(dx, 0, dz), surface);
                int depth = 2 + (int)Math.round((r - dist) * 0.7);
                for (int k = 1; k < depth; k++) {
                    boolean rim = k == depth - 1 && dist > r - 1.6;
                    plan.set(c.add(dx, k, dz), rim ? ModBlocks.CLOUD_WOOL.getDefaultState() : k <= 2 ? t.soil() : ModBlocks.DREAMSTONE.getDefaultState());
                }
                ground[dx + r][dz + r] = true;
            }
        }
        plan.box(c.add(-r, -9, -r), c.add(r, r + 3, r));
        // what grows there grows down
        for (int dz = -r + 1; dz < r; dz++) {
            for (int dx = -r + 1; dx < r; dx++) {
                if (!ground[dx + r][dz + r] || dx * dx + dz * dz > (r - 1) * (r - 1) || Math.abs(dx) <= 1 && (dz <= -r + 5 || dz >= r - 4)) {
                    continue;
                }
                float roll = random.nextFloat();
                BlockState hang = roll < 0.03F ? Blocks.SPORE_BLOSSOM.getDefaultState() : roll < 0.09F ? Blocks.HANGING_ROOTS.getDefaultState()
                    : roll < 0.12F ? Blocks.CAVE_VINES.getDefaultState().with(net.minecraft.block.CaveVines.BERRIES, true) : null;
                if (hang != null) {
                    plan.set(c.add(dx, -1, dz), hang);
                    taken[dx + r][dz + r] = hang.isOf(Blocks.CAVE_VINES);
                }
            }
        }
        for (int i = 0; i < 4; i++) {
            int dx = random.nextInt(r * 2 - 5) - r + 3, dz = random.nextInt(r * 2 - 5) - r + 3;
            if (dx * dx + dz * dz > (r - 3) * (r - 3) || !ground[dx + r][dz + r] || taken[dx + r][dz + r] || Math.abs(dx) <= 2 && (dz <= -r + 6 || dz >= r - 5)) {
                continue;
            }
            int h = 3 + random.nextInt(3);
            BlockState trunk = t.log() != null ? t.log() : ModBlocks.DREAMSTONE.getDefaultState();
            for (int y = 1; y <= h; y++) {
                plan.set(c.add(dx, -y, dz), trunk);
            }
            if (t.log() != null && t.leaves() != null) {
                BlockState leaf = t.leaves().contains(net.minecraft.block.LeavesBlock.PERSISTENT) ? t.leaves().with(net.minecraft.block.LeavesBlock.PERSISTENT, true) : t.leaves();
                for (int ly = h - 2; ly <= h + 1; ly++) {
                    int lr = ly >= h ? 1 : 2;
                    for (int lx = -lr; lx <= lr; lx++) {
                        for (int lz = -lr; lz <= lr; lz++) {
                            BlockPos at = c.add(dx + lx, -ly, dz + lz);
                            if ((Math.abs(lx) != lr || Math.abs(lz) != lr || random.nextBoolean()) && world.getBlockState(at).isAir() && !at.equals(in) && !at.equals(in.down())) {
                                plan.set(at, leaf);
                                if (ly <= 2 && dx + lx + r >= 0 && dx + lx + r <= r * 2 && dz + lz + r >= 0 && dz + lz + r <= r * 2) {
                                    taken[dx + lx + r][dz + lz + r] = true;
                                }
                            }
                        }
                    }
                }
            } else {
                plan.set(c.add(dx, -h - 1, dz), Blocks.AMETHYST_CLUSTER.getDefaultState().with(net.minecraft.block.AmethystClusterBlock.FACING, net.minecraft.util.math.Direction.DOWN));
            }
            taken[dx + r][dz + r] = true;
        }
        // twice the dreams of the dream below, hung where one who walks under the ground passes through them
        List<BlockPos> spots = new ArrayList<>();
        for (int dz = -r + 1; dz < r; dz++) {
            for (int dx = -r + 1; dx < r; dx++) {
                BlockPos under = c.add(dx, -1, dz);
                if (ground[dx + r][dz + r] && !taken[dx + r][dz + r] && dx * dx + dz * dz <= (r - 1) * (r - 1) && world.getBlockState(under).getCollisionShape(world, under).isEmpty()
                    && world.getBlockState(under.down()).isAir()) {
                    spots.add(under);
                }
            }
        }
        for (int i = 0; i < t.motes() * 2 && !spots.isEmpty(); i++) {
            DreamWorld.mote(plan, Vec3d.ofBottomCenter(spots.get(random.nextInt(spots.size()))).add(0.0, -0.5 + random.nextDouble() * 0.9, 0.0));
        }
        // and at its far end what is not found outside: the scrap of this creature's dream, always, and a loose page of the dream book
        hang(world, prize, DreamFragmentItem.of(host), -0.35);
        hang(world, prize, new ItemStack(ModItems.SONNIK_PAGE), 0.45);
        RiftEntity back = ModEntities.RIFT.create(world);
        back.setup(player.getUuid(), player.getGameProfile().getName(), RiftEntity.SHALLOWER);
        back.refreshPositionAndAngles(out.getX() + 0.5, out.getY() - 1.6, out.getZ() + 0.5, 0.0F, 0.0F);
        world.spawnEntity(back);
        // the second rift, in the dream below
        RiftEntity deeper = ModEntities.RIFT.create(world);
        deeper.setup(player.getUuid(), player.getGameProfile().getName(), RiftEntity.DEEPER);
        deeper.refreshPositionAndAngles(far.getX() + 0.5, far.getY(), far.getZ() + 0.5, 0.0F, 0.0F);
        world.spawnEntity(deeper);
        d.inner = c;
        // one comes back out beside the second rift, a step towards the middle of the dream
        double bx = o.getX() + 0.5 - (far.getX() + 0.5), bz = o.getZ() + 0.5 - (far.getZ() + 0.5), bl = Math.max(0.5, Math.sqrt(bx * bx + bz * bz));
        d.innerBack = new Vec3d(far.getX() + 0.5 + bx / bl * 2.2, far.getY(), far.getZ() + 0.5 + bz / bl * 2.2);
        // (the ground of a dream rises and falls: the nearest spot there with ground under it and room above is taken)
        search:
        for (double way : new double[] {2.2, 1.6, 2.8, 1.0, 3.4}) {
            for (int dy : new int[] {0, -1, 1, -2, 2}) {
                BlockPos at = BlockPos.ofFloored(far.getX() + 0.5 + bx / bl * way, far.getY() + dy, far.getZ() + 0.5 + bz / bl * way);
                if (world.getBlockState(at.down()).isSideSolidFullSquare(world, at.down(), net.minecraft.util.math.Direction.UP)
                    && world.getBlockState(at).getCollisionShape(world, at).isEmpty() && world.getBlockState(at.up()).getCollisionShape(world, at.up()).isEmpty()) {
                    d.innerBack = new Vec3d(far.getX() + 0.5 + bx / bl * way, at.getY(), far.getZ() + 0.5 + bz / bl * way);
                    break search;
                }
            }
        }
    }

    private static void hang(ServerWorld world, BlockPos under, ItemStack stack, double aside) {
        ItemEntity item = new ItemEntity(world, under.getX() + 0.5 + aside, under.getY() + 0.1, under.getZ() + 0.5, stack, 0.0, 0.0, 0.0);
        item.setNoGravity(true);
        item.setNeverDespawn();
        item.setPickupDelay(10);
        world.spawnEntity(item);
    }

    /** Where one stands on coming into the inner dream: under its ground, a little below it. */
    public static Vec3d entry(Dreamer d) {
        return new Vec3d(d.inner.getX() + 0.5, d.inner.getY() - 2.4, d.inner.getZ() - RADIUS + 3.5);
    }

    private static void turn(ServerPlayerEntity player, boolean on) {
        if (on) {
            player.addStatusEffect(new StatusEffectInstance(ModEffects.INVERSION, 200, 0, true, false, true));
        } else {
            player.removeStatusEffect(ModEffects.INVERSION);
        }
        player.fallDistance = 0.0F;
    }

    /** Someone has stepped into a rift that leads deeper, or back out. */
    public static void step(ServerPlayerEntity player, RiftEntity rift) {
        MinecraftServer server = player.getServer();
        Integer until = STEPPED.get(player.getUuid());
        Dreamer d = DreamerState.of(player);
        if (until != null && server.getTicks() < until || !SleepManager.isAsleep(player) || d.inner == null || !player.getUuid().equals(rift.getOwner())) {
            return;
        }
        ServerWorld world = player.getServerWorld();
        STEPPED.put(player.getUuid(), server.getTicks() + 60);
        world.spawnParticles(ModParticles.DREAM_DUST, player.getX(), player.getY() + 1.0, player.getZ(), 30, 0.4, 0.8, 0.4, 0.03);
        if (rift.getKind() == RiftEntity.DEEPER && !d.within) {
            Vec3d at = entry(d);
            d.within = true;
            turn(player, true);
            player.teleport(world, at.x, at.y, at.z, 0.0F, 0.0F);
            player.sendMessage(Text.translatable("message.dreamrift.inner.enter").formatted(Formatting.AQUA), true);
            world.playSound(null, player.getBlockPos(), ModSounds.INNER_ENTER, SoundCategory.PLAYERS, 0.9F, 1.0F);
            d.bump("inner_dreams", 1);
            Sonnik.learn(player, "inner_dream");
        } else if (rift.getKind() == RiftEntity.SHALLOWER && d.within) {
            leave(player, d, true);
        }
    }

    /** Back into the dream below, beside its second rift. */
    private static void leave(ServerPlayerEntity player, Dreamer d, boolean byRift) {
        ServerWorld world = player.getServerWorld();
        d.within = false;
        turn(player, false);
        if (byRift && d.innerBack != null) {
            player.setVelocity(Vec3d.ZERO);
            player.velocityModified = true;
            player.teleport(world, d.innerBack.x, d.innerBack.y, d.innerBack.z, player.getYaw(), 0.0F);
            world.playSound(null, player.getBlockPos(), ModSounds.INNER_LEAVE, SoundCategory.PLAYERS, 0.9F, 1.0F);
        } else {
            // weight is the right way round again, and it is a long way down: one comes down as lightly as one does in dreams
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 300, 0, true, false, true));
        }
    }

    private static void tick(MinecraftServer server) {
        for (ServerPlayerEntity player : new ArrayList<>(server.getPlayerManager().getPlayerList())) {
            Dreamer d = DreamerState.peek(server, player.getUuid());
            boolean within = d != null && d.within && d.inner != null && SleepManager.isAsleep(player) && DreamWorld.isDreamWorld(player.getWorld());
            if (!within) {
                // nowhere else does weight run the other way, whatever was left on one
                if (player.hasStatusEffect(ModEffects.INVERSION)) {
                    player.removeStatusEffect(ModEffects.INVERSION);
                }
                if (d != null) {
                    d.within = false;
                }
                continue;
            }
            StatusEffectInstance has = player.getStatusEffect(ModEffects.INVERSION);
            if (has == null || has.getDuration() < 100) {
                player.addStatusEffect(new StatusEffectInstance(ModEffects.INVERSION, 200, 0, true, false, true));
            }
            player.fallDistance = 0.0F;
            if (player.getY() > d.inner.getY() + FALLS_OUT) {
                // up past its ground and on: out of the dream, as off any edge
                turn(player, false);
                d.within = false;
                player.sendMessage(Text.translatable("message.dreamrift.inner.fell").formatted(Formatting.GRAY), false);
                SleepManager.wake(player, SleepManager.Wake.FALL, 0.0F, null);
            } else if (player.getY() < d.inner.getY() - BELOW) {
                leave(player, d, false);
            }
        }
    }

    /** The sleeper wakes: nothing of the inner dream goes with them. */
    public static void onWake(ServerPlayerEntity player, Dreamer d) {
        d.within = false;
        d.inner = null;
        d.innerBack = null;
        player.removeStatusEffect(ModEffects.INVERSION);
        STEPPED.remove(player.getUuid());
    }
}
