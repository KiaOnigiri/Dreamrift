package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.entity.DreamMothEntity;
import com.windykindy49.dreamrift.entity.DrowserEntity;
import com.windykindy49.dreamrift.guard.kept.FlowerItems;
import com.windykindy49.dreamrift.registry.ModEntities;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.GameRules;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

/** The creatures of the night that are not born from the biome tables: moths come to flowers and lights, Drowsers hang over sleepers. */
public final class NightSpawns {
    public static int EVERY = 200;
    public static int MOTHS_NEAR = 5;
    public static int DROWSERS_NEAR = 2;

    private NightSpawns() {
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(NightSpawns::tick);
    }

    private static void tick(MinecraftServer server) {
        if (server.getTicks() % EVERY != 0) {
            return;
        }
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            ServerWorld world = player.getServerWorld();
            if (world.getRegistryKey() != World.OVERWORLD || world.isDay() || player.isSpectator() || !world.getGameRules().getBoolean(GameRules.DO_MOB_SPAWNING)) {
                continue;
            }
            moths(world, player.getBlockPos());
            drowsers(world, player.getBlockPos());
        }
    }

    public static int moths(ServerWorld world, BlockPos around) {
        Random random = world.random;
        Box area = new Box(around).expand(48.0, 24.0, 48.0);
        int have = world.getEntitiesByClass(DreamMothEntity.class, area, LivingEntity::isAlive).size();
        int made = 0;
        // on a night of falling stars there are twice as many
        int most = MOTHS_NEAR * (com.windykindy49.dreamrift.plane.Nights.is(world.getServer(), com.windykindy49.dreamrift.plane.Nights.STARFALL) ? 2 : 1);
        // and they come to moonflowers before anything else, the more of them the more flowers stand open
        List<BlockPos> flowers = com.windykindy49.dreamrift.guard.night.MoonflowerEntity.openNear(world, around, 40.0);
        most += Math.min(MOTHS_NEAR, flowers.size());
        for (int tries = 0; tries < 10 * most / MOTHS_NEAR && have + made < most; tries++) {
            BlockPos column = around.add(random.nextInt(49) - 24, 0, random.nextInt(49) - 24);
            BlockPos top = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, column);
            BlockPos lure = null;
            if (!flowers.isEmpty() && random.nextInt(2) == 0) {
                lure = flowers.get(random.nextInt(flowers.size())).up();
                top = lure;
            }
            for (BlockPos p : lure != null ? List.<BlockPos>of() : BlockPos.iterate(top.add(-2, -1, -2), top.add(2, 3, 2))) {
                if (DreamMothEntity.isLure(world, p) || FlowerItems.moonlit(world) && FlowerItems.hides(world, p, world.getBlockState(p))) {
                    lure = p.toImmutable();
                    break;
                }
            }
            if (lure == null || !world.isAir(lure.up(2))) {
                continue;
            }
            int group = 1 + random.nextInt(2);
            for (int i = 0; i < group; i++) {
                DreamMothEntity moth = ModEntities.DREAM_MOTH.create(world);
                if (moth != null) {
                    moth.refreshPositionAndAngles(lure.getX() + 0.5, lure.getY() + 1.5 + random.nextDouble(), lure.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);
                    world.spawnEntity(moth);
                    made++;
                }
            }
        }
        return made;
    }

    public static int drowsers(ServerWorld world, BlockPos around) {
        Box area = new Box(around).expand(48.0, 24.0, 48.0);
        if (world.getEntitiesByClass(DrowserEntity.class, area, LivingEntity::isAlive).size() >= DROWSERS_NEAR || world.random.nextInt(3) != 0) {
            return 0;
        }
        List<LivingEntity> sleepers = world.getEntitiesByClass(LivingEntity.class, area, e -> e instanceof VillagerEntity v && v.isSleeping());
        if (sleepers.isEmpty()) {
            sleepers = world.getEntitiesByClass(LivingEntity.class, new Box(around).expand(32.0, 12.0, 32.0), e -> e instanceof AnimalEntity && e.isAlive() && !e.isBaby());
        }
        if (sleepers.isEmpty()) {
            return 0;
        }
        LivingEntity over = sleepers.get(world.random.nextInt(sleepers.size()));
        BlockPos at = over.getBlockPos();
        if (!world.isAir(at.up(2)) || !world.isAir(at.up(3))) {
            return 0;
        }
        DrowserEntity drowser = ModEntities.DROWSER.create(world);
        if (drowser == null) {
            return 0;
        }
        drowser.setAnchor(at);
        drowser.refreshPositionAndAngles(at.getX() + 0.5, at.getY() + 2.6, at.getZ() + 0.5, world.random.nextFloat() * 360.0F, 0.0F);
        world.spawnEntity(drowser);
        return 1;
    }
}
