package com.windykindy49.dreamrift.guard.night;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.BorrowedNight;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.DreamerState;
import java.util.function.BiConsumer;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;

/** Pictures of the two that stand guard by night, out of the real game: more words for the lists of pictures. Everything is told from a spot of open grass that is looked for first. Never shipped. */
public final class DevGuardShots {
    private static BlockPos base = BlockPos.ORIGIN;

    private DevGuardShots() {
    }

    /** From where everything is told. */
    public static BlockPos base() {
        return base;
    }

    private static void say(String words) {
        Dreamrift.LOG.info("DEEPSHOT " + words);
    }

    public static void server(MinecraftClient client, BiConsumer<MinecraftServer, ServerPlayerEntity> what) {
        MinecraftServer server = client.getServer();
        server.execute(() -> {
            try {
                what.accept(server, server.getPlayerManager().getPlayer(client.player.getUuid()));
            } catch (RuntimeException e) {
                Dreamrift.LOG.error("DEEPSHOT threw on the server", e);
            }
        });
    }

    private static double d(String s) {
        return Double.parseDouble(s);
    }

    private static BlockPos at(String[] a, int from) {
        return base.add(Integer.parseInt(a[from]), Integer.parseInt(a[from + 1]), Integer.parseInt(a[from + 2]));
    }

    /** The eyes there, looking at that. */
    private static void stands(ServerPlayerEntity p, ServerWorld world, Vec3d eye, Vec3d at) {
        Vec3d v = at.subtract(eye);
        p.stopRiding();
        p.getAbilities().allowFlying = true;
        p.getAbilities().flying = true;
        p.sendAbilitiesUpdate();
        p.teleport(world, eye.x, eye.y - p.getStandingEyeHeight(), eye.z, (float)Math.toDegrees(Math.atan2(-v.x, v.z)), (float)-Math.toDegrees(Math.atan2(v.y, Math.hypot(v.x, v.z))));
    }

    static ServerWorld where(MinecraftServer s, ServerPlayerEntity p) {
        return p.getServerWorld();
    }

    private static void clear(ServerWorld w, int r, int tall) {
        for (Entity e : w.getOtherEntities(null, new Box(base).expand(r + 30.0, 30.0, r + 30.0), e -> !(e instanceof ServerPlayerEntity))) {
            e.discard();
        }
        for (BlockPos q : BlockPos.iterate(base.add(-r, 0, -r), base.add(r, tall, r))) {
            if (!w.getBlockState(q).isAir()) {
                w.setBlockState(q, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
            }
        }
    }

    public static boolean act(MinecraftClient client, String[] a, String whole) {
        switch (a[0]) {
            // gbase [r]: the flattest grass about, and it is made quite flat
            case "gbase" -> server(client, (s, p) -> {
                ServerWorld w = s.getOverworld();
                int r = a.length > 1 ? Integer.parseInt(a[1]) : 12;
                BlockPos spawn = w.getSpawnPos();
                double least = 1.0E9;
                for (int x = -64; x <= 64; x += 8) {
                    for (int z = -64; z <= 64; z += 8) {
                        double sum = 0.0, two = 0.0, wet = 0.0;
                        int n = 0;
                        for (int dx = -r; dx <= r; dx += 4) {
                            for (int dz = -r; dz <= r; dz += 4) {
                                BlockPos q = w.getTopPosition(Heightmap.Type.MOTION_BLOCKING, spawn.add(x + dx, 0, z + dz));
                                sum += q.getY();
                                two += (double)q.getY() * q.getY();
                                wet += w.getBlockState(q.down()).isOf(Blocks.GRASS_BLOCK) ? 0.0 : 6.0;
                                n++;
                            }
                        }
                        double off = two / n - sum / n * (sum / n) + wet / n;
                        if (off < least) {
                            least = off;
                            base = w.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, spawn.add(x, 0, z));
                        }
                    }
                }
                clear(w, r, 24);
                for (BlockPos q : BlockPos.iterate(base.add(-r, -3, -r), base.add(r, -1, r))) {
                    w.setBlockState(q, (q.getY() == base.getY() - 1 ? Blocks.GRASS_BLOCK : Blocks.DIRT).getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                }
                s.getGameRules().get(net.minecraft.world.GameRules.DO_DAYLIGHT_CYCLE).set(false, s);
                s.getGameRules().get(net.minecraft.world.GameRules.DO_MOB_SPAWNING).set(false, s);
                s.getGameRules().get(net.minecraft.world.GameRules.DO_WEATHER_CYCLE).set(false, s);
                w.setWeather(1000000, 0, false, false);
                stands(p, w, Vec3d.ofCenter(base).add(0.0, 3.0, 8.0), Vec3d.ofCenter(base));
                say("the base is at " + base.toShortString() + ", uneven by " + least + ", in " + w.getBiome(base).getKey().map(k -> k.getValue().toString()).orElse("?"));
            });
            case "ghere" -> server(client, (s, p) -> base = p.getBlockPos());
            case "gclear" -> server(client, (s, p) -> clear(where(s, p), a.length > 1 ? Integer.parseInt(a[1]) : 12, 10));
            case "gtime" -> server(client, (s, p) -> {
                s.getOverworld().setTimeOfDay(Long.parseLong(a[1]));
                s.getPlayerManager().sendToAll(new net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket(s.getOverworld().getTime(), Long.parseLong(a[1]), false));
            });
            // gtell: the hour goes on, or stands
            case "gclock" -> server(client, (s, p) -> s.getGameRules().get(net.minecraft.world.GameRules.DO_DAYLIGHT_CYCLE).set(a[1].equals("on"), s));
            case "geye" -> server(client, (s, p) -> stands(p, where(s, p), Vec3d.of(base).add(d(a[1]), d(a[2]), d(a[3])), Vec3d.of(base).add(d(a[4]), d(a[5]), d(a[6]))));
            // gstand dx dy dz yaw pitch: to stand there on one's own feet
            case "gstand" -> server(client, (s, p) -> {
                p.getAbilities().flying = false;
                p.sendAbilitiesUpdate();
                p.teleport(where(s, p), base.getX() + d(a[1]), base.getY() + d(a[2]), base.getZ() + d(a[3]), Float.parseFloat(a[4]), Float.parseFloat(a[5]));
            });
            // gwave: the Sleepless come now; gdrop <what> dx dy dz: it lies there
            case "gwave" -> server(client, (s, p) -> BorrowedNight.hurry = true);
            case "gdrop" -> server(client, (s, p) -> {
                net.minecraft.entity.ItemEntity e = new net.minecraft.entity.ItemEntity(where(s, p), base.getX() + d(a[2]), base.getY() + d(a[3]), base.getZ() + d(a[4]), new ItemStack(Registries.ITEM.get(new Identifier(a[1].contains(":") ? a[1] : "dreamrift:" + a[1]))), 0.0, 0.0, 0.0);
                e.setPickupDelayInfinite();
                where(s, p).spawnEntity(e);
            });
            // gflower dx dy dz age open [tub] [water] [bare]
            case "gflower" -> server(client, (s, p) -> {
                ServerWorld w = where(s, p);
                BlockPos q = at(a, 1);
                boolean tub = whole.contains(" tub");
                if (!tub && !w.getBlockState(q.down()).isIn(NightGuards.SOIL)) {
                    w.setBlockState(q.down(), Blocks.GRASS_BLOCK.getDefaultState());
                }
                Moonflower.set(w, q, Integer.parseInt(a[4]), tub);
                if (Integer.parseInt(a[4]) >= 2) {
                    w.setBlockState(q.up(), w.getBlockState(q.up()).with(Moonflower.OPEN, Integer.parseInt(a[5])));
                }
                MoonflowerEntity e = (MoonflowerEntity)w.getBlockEntity(q);
                e.belongs(p);
                if (whole.contains(" water")) {
                    e.water();
                }
                if (whole.contains(" bare")) {
                    NbtCompound n = e.createNbt();
                    n.putInt("Bare", Integer.parseInt(whole.substring(whole.indexOf(" bare") + 5).strip().split(" ")[0]));
                    e.readNbt(n);
                    w.getChunkManager().markForUpdate(q);
                }
            });
            // gspindle dx dy dz <facing> <bead> <thread: d8,m4,...|->
            case "gspindle" -> server(client, (s, p) -> {
                ServerWorld w = where(s, p);
                BlockPos q = at(a, 1);
                w.setBlockState(q, NightGuards.SPINDLE.getDefaultState().with(Spindle.FACING, Direction.byName(a[4])));
                SpindleEntity e = (SpindleEntity)w.getBlockEntity(q);
                e.belongs(p);
                e.turnBead(Integer.parseInt(a[5]));
                if (!a[6].equals("-")) {
                    for (String t : a[6].split(",")) {
                        e.wind(t.charAt(0) == 'm' ? SpindleEntity.MOON : SpindleEntity.DREAM, Integer.parseInt(t.substring(1)), 1);
                    }
                }
            });
            // gblock dx dy dz <what>: a plant that is two blocks tall comes whole
            case "gblock" -> server(client, (s, p) -> {
                BlockState b = Registries.BLOCK.get(new Identifier(a[4].contains(":") ? a[4] : "dreamrift:" + a[4])).getDefaultState();
                if (b.getBlock() instanceof net.minecraft.block.TallPlantBlock) {
                    net.minecraft.block.TallPlantBlock.placeAt(where(s, p), b, at(a, 1), Block.NOTIFY_ALL);
                } else {
                    where(s, p).setBlockState(at(a, 1), b);
                }
            });
            // gmob <type> dx dy dz yaw [ai]
            case "gmob" -> server(client, (s, p) -> {
                ServerWorld w = where(s, p);
                Entity e = Registries.ENTITY_TYPE.get(new Identifier(a[1].contains(":") ? a[1] : "dreamrift:" + a[1])).create(w);
                e.refreshPositionAndAngles(base.getX() + d(a[2]), base.getY() + d(a[3]), base.getZ() + d(a[4]), Float.parseFloat(a[5]), 0.0F);
                e.setHeadYaw(Float.parseFloat(a[5]));
                e.setBodyYaw(Float.parseFloat(a[5]));
                if (e instanceof MobEntity m) {
                    m.setAiDisabled(a.length < 7);
                    m.setPersistent();
                }
                w.spawnEntity(e);
            });
            case "ggone" -> server(client, (s, p) -> where(s, p).getOtherEntities(p, new Box(base).expand(60.0), e -> e instanceof MobEntity || e instanceof MoonSeedEntity).forEach(Entity::discard));
            // gnail dx dy dz <which> <blows>
            case "gnail" -> server(client, (s, p) -> {
                ServerWorld w = where(s, p);
                w.setBlockState(at(a, 1), Registries.BLOCK.get(Dreamrift.id(a[4] + "_nail")).getDefaultState());
                for (int i = 0; i < Integer.parseInt(a[5]); i++) {
                    BorrowedNight.strike(w, at(a, 1), w.getBlockState(at(a, 1)), p);
                }
                say("nailed: " + BorrowedNight.nailed(s));
            });
            // gstrike dx dy dz: one blow more
            case "gstrike" -> server(client, (s, p) -> {
                BorrowedNight.strike(where(s, p), at(a, 1), where(s, p).getBlockState(at(a, 1)), p);
                say("nailed: " + BorrowedNight.nailed(s));
            });
            // gthings: all that the two of them have, in the pockets; gput <slot> <what> [n]
            case "gthings" -> server(client, (s, p) -> {
                p.getInventory().clear();
                ItemStack[] all = {new ItemStack(NightGuards.BULB, 5), new ItemStack(NightGuards.MOONFLOWER_ITEM), new ItemStack(NightGuards.PETAL, 9), new ItemStack(NightGuards.TEA), new ItemStack(NightGuards.TUB_ITEM), new ItemStack(NightGuards.SPINDLE_ITEM),
                    Spindle.wound(SpindleEntity.DREAM), Spindle.wound(SpindleEntity.MOON)};
                for (int i = 0; i < all.length; i++) {
                    p.getInventory().setStack(i, all[i]);
                    p.getInventory().setStack(9 + i, all[i].copy());
                }
            });
            case "gput" -> server(client, (s, p) -> p.getInventory().setStack(Integer.parseInt(a[1]), new ItemStack(Registries.ITEM.get(new Identifier(a[2].contains(":") ? a[2] : "dreamrift:" + a[2])), a.length > 3 ? Integer.parseInt(a[3]) : 1)));
            // gwon <0|1>: whether everybody has been beaten; gblast dx dy dz <power>: something goes off there
            case "gwon" -> server(client, (s, p) -> DevNightGuards.beaten(DreamerState.of(p), a[1].equals("1")));
            case "gblast" -> server(client, (s, p) -> where(s, p).createExplosion(null, base.getX() + d(a[1]), base.getY() + d(a[2]), base.getZ() + d(a[3]), Float.parseFloat(a[4]), net.minecraft.world.World.ExplosionSourceType.TNT));
            case "gdrink" -> server(client, (s, p) -> new ItemStack(NightGuards.TEA).finishUsing(p.getWorld(), p));
            // gdream: where the bed of the dream is, everything is told from there from now on
            case "gdream" -> server(client, (s, p) -> {
                base = DreamWorld.origin(DreamerState.of(p).plot);
                ServerWorld w = DreamWorld.world(s);
                for (BlockPos q : BlockPos.iterate(base.add(-10, -6, -10), base.add(10, 9, 10))) {
                    BlockState t = w.getBlockState(q);
                    if (t.isOf(NightGuards.MOONFLOWER) || t.isOf(NightGuards.SPINDLE) || t.isIn(net.minecraft.registry.tag.BlockTags.BEDS)) {
                        say("in the dream there is " + t + " at " + q.subtract(base).toShortString());
                    }
                }
                say("the dream is at " + base.toShortString() + ", and one is at " + p.getPos().subtract(Vec3d.of(base)));
            });
            case "gstate" -> server(client, (s, p) -> {
                ServerWorld w = where(s, p);
                for (BlockPos q : BlockPos.iterate(base.add(-12, -4, -12), base.add(12, 8, 12))) {
                    if (w.getBlockEntity(q) instanceof SpindleEntity e) {
                        say("a spindle at " + q.subtract(base).toShortString() + ": " + e.state() + " since " + e.since() + ", at " + e.target() + ", left " + e.left());
                    } else if (w.getBlockEntity(q) instanceof MoonflowerEntity e) {
                        say("a flower at " + q.subtract(base).toShortString() + ": " + w.getBlockState(q.up()) + ", at " + e.target());
                    }
                }
            });
            default -> {
                return com.windykindy49.dreamrift.guard.strange.DevStrangeShots.act(client, a, whole) || com.windykindy49.dreamrift.guard.kept.DevKeptShots.act(client, a, whole);
            }
        }
        return true;
    }
}
