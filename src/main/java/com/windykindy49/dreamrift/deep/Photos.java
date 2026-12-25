package com.windykindy49.dreamrift.deep;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.deep.block.DeepBlocks;
import com.windykindy49.dreamrift.deep.net.DeepNet;
import com.windykindy49.dreamrift.plane.Plane;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.Blocks;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.WorldSavePath;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.PersistentState;
import net.minecraft.world.RaycastContext;

/**
 * Photographs. The picture is what the one who took it saw, taken off their own screen and made small; what is on it, and so what it keeps in the deep, is
 * settled by the server, which looks where they looked. Pictures lie in the world's folder dreamrift_photos, a small file each. A photographer has so many;
 * after that the oldest go, but never one that hangs in a frame or lies in an album.
 */
public final class Photos {
    /** How many loose photographs of one photographer the world keeps, and how many that are framed or in albums. */
    public static int LOOSE = 64, KEPT = 256;
    public static final int WIDE = 128, HIGH = 96, BYTES = 8192;
    /** One photograph in so many taken in a dream shows somebody who was not there. */
    public static int STRANGER_ONE_IN = 6;
    private static final int COLUMNS = 17, ROWS = 13, FAR = 28;
    private static final double TALL = Math.tan(Math.toRadians(28.0)), BROAD = TALL * 4.0 / 3.0;

    /** A photograph asked for and not yet sent. */
    private record Shot(int number, int holds, List<String> words, boolean stranger, long until) {
    }

    private static final Map<UUID, Shot> WAITING = new HashMap<>();
    private static Index index;
    private static int numbers;

    private Photos() {
    }

    static void init() {
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            WAITING.clear();
            index = null;
        });
    }

    // ---- what is in the picture
    /** What stands before a player's eyes, as a photograph would have it: what it keeps, and what is written on its back. */
    public static int look(ServerPlayerEntity player, List<String> words, List<Vec3d> floor) {
        Vec3d eye = player.getEyePos(), ahead = player.getRotationVec(1.0F), side = ahead.crossProduct(new Vec3d(0.0, 1.0, 0.0));
        side = side.lengthSquared() < 1.0E-4 ? new Vec3d(1.0, 0.0, 0.0) : side.normalize();
        Vec3d up = side.crossProduct(ahead);
        int holds = 0, books = 0, flowers = 0;
        Set<Integer> colours = new HashSet<>();
        Set<BlockPos> seen = new HashSet<>();
        for (int c = 0; c < COLUMNS; c++) {
            for (int r = 0; r < ROWS; r++) {
                double x = (c / (COLUMNS - 1.0) * 2.0 - 1.0) * BROAD, y = (r / (ROWS - 1.0) * 2.0 - 1.0) * TALL;
                Vec3d to = eye.add(ahead.add(side.multiply(x)).add(up.multiply(y)).normalize().multiply(FAR));
                BlockHitResult hit = player.getWorld().raycast(new RaycastContext(eye, to, RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, player));
                if (hit.getType() != HitResult.Type.BLOCK) {
                    continue;
                }
                double far = hit.getPos().distanceTo(eye);
                if (hit.getSide() == net.minecraft.util.math.Direction.UP && far > 4.5 && far < 16.0 && (c < 5 || c > 11)) {
                    floor.add(hit.getPos());
                }
                BlockPos at = hit.getBlockPos();
                if (!seen.add(at)) {
                    continue;
                }
                BlockState s = player.getWorld().getBlockState(at);
                if (s.isIn(BlockTags.ALL_SIGNS) || s.isOf(Blocks.LECTERN) || s.isOf(DeepThings.LOST) && s.get(DeepBlocks.Lost.KIND) == 1) {
                    holds |= Memory.NAMES;
                } else if (s.isOf(Blocks.BOOKSHELF) || s.isOf(Blocks.CHISELED_BOOKSHELF)) {
                    books++;
                } else if (s.getBlock() instanceof BlockWithEntity && player.getWorld().getBlockEntity(at) instanceof Inventory) {
                    holds |= Memory.NUMBERS;
                } else if (s.getBlock() instanceof BedBlock && ownBed(player, at)) {
                    holds |= Memory.WAY;
                }
                if (s.isIn(BlockTags.FLOWERS)) {
                    flowers++;
                }
                if (s.isIn(BlockTags.FLOWERS) || s.isIn(BlockTags.WOOL) || s.isIn(BlockTags.WOOL_CARPETS) || s.isIn(BlockTags.TERRACOTTA) || s.isIn(BlockTags.CANDLES) || s.isIn(BlockTags.BEDS)
                    || s.isIn(BlockTags.IMPERMEABLE)) {
                    colours.add(s.isIn(BlockTags.FLOWERS) ? 1000 + net.minecraft.registry.Registries.BLOCK.getRawId(s.getBlock()) : s.getMapColor(player.getWorld(), at).id);
                }
            }
        }
        holds |= books >= 3 ? Memory.NAMES : 0;
        holds |= colours.size() >= 4 || flowers >= 4 && colours.size() >= 2 ? Memory.COLOURS : 0;
        for (LivingEntity e : player.getWorld().getEntitiesByClass(LivingEntity.class, new Box(eye, eye).expand(24.0), e -> e != player && e.isAlive() && !e.isInvisible())) {
            Vec3d v = e.getPos().add(0.0, e.getHeight() * 0.7, 0.0).subtract(eye);
            double deep = v.dotProduct(ahead);
            if (deep < 0.8 || Math.abs(v.dotProduct(side)) > deep * BROAD || Math.abs(v.dotProduct(up)) > deep * TALL || !player.canSee(e)) {
                continue;
            }
            if (e instanceof PlayerEntity || e instanceof TameableEntity pet && pet.isOwner(player) || e instanceof net.minecraft.entity.Ownable o && o.getOwner() == player) {
                holds |= Memory.FACES;
            }
            if (words.size() < 3) {
                words.add(e instanceof PlayerEntity p ? "=" + p.getGameProfile().getName() : e.getType().getTranslationKey());
            }
        }
        return holds;
    }

    /** One's own bed: where one wakes in the world, where one lies now, or the dreamed copy of it in the middle of one's own dream. */
    private static boolean ownBed(ServerPlayerEntity player, BlockPos at) {
        BlockPos spawn = player.getSpawnPointPosition();
        if (spawn != null && player.getSpawnPointDimension() == player.getWorld().getRegistryKey() && spawn.isWithinDistance(at, 2.0)) {
            return true;
        }
        Dreamer d = DreamerState.of(player);
        if (DreamWorld.isDreamWorld(player.getWorld())) {
            return d.plot >= 0 && DreamWorld.origin(d.plot).isWithinDistance(at, 8.0);
        }
        return player.getWorld().getRegistryKey().getValue().toString().equals(d.bodyWorld) && at.isWithinDistance(new Vec3d(d.bodyX, d.bodyY, d.bodyZ), 2.5);
    }

    // ---- taking one
    /** The shutter has been pressed: the server looks, and tells the photographer's game to take the picture. */
    public static void shoot(ServerPlayerEntity player) {
        ItemStack camera = player.getMainHandStack().isOf(DeepThings.CAMERA) ? player.getMainHandStack() : player.getOffHandStack();
        if (!camera.isOf(DeepThings.CAMERA) || player.getItemCooldownManager().isCoolingDown(DeepThings.CAMERA)) {
            return;
        }
        player.getItemCooldownManager().set(DeepThings.CAMERA, 30);
        List<String> words = new ArrayList<>();
        List<Vec3d> floor = new ArrayList<>();
        int holds = look(player, words, floor);
        Vec3d stranger = null;
        boolean dream = SleepManager.isAsleep(player);
        if (dream && !floor.isEmpty() && player.getRandom().nextInt(Math.max(1, STRANGER_ONE_IN)) == 0) {
            stranger = floor.get(player.getRandom().nextInt(floor.size()));
        }
        Shot shot = new Shot(++numbers, holds, words, stranger != null, player.getServer().getTicks() + 200L);
        WAITING.put(player.getUuid(), shot);
        player.getWorld().playSound(null, player.getBlockPos(), DeepSounds.SHUTTER, SoundCategory.PLAYERS, 0.9F, 1.0F);
        DeepNet.expose(player, shot.number, stranger);
    }

    /** The picture has come: it is put away, and the photograph is in the photographer's hands. */
    public static ItemStack receive(ServerPlayerEntity player, int number, byte[] picture) {
        Shot shot = WAITING.get(player.getUuid());
        if (shot == null || shot.number != number || shot.until < player.getServer().getTicks() || picture.length == 0 || picture.length > BYTES) {
            return ItemStack.EMPTY;
        }
        WAITING.remove(player.getUuid());
        Index ix = index(player.getServer());
        int id = ix.next++;
        NbtCompound note = new NbtCompound();
        note.putUuid("by", player.getUuid());
        note.putBoolean("kept", false);
        ix.all.put(id, note);
        ix.markDirty();
        try {
            Files.createDirectories(folder(player.getServer()));
            Files.write(file(player.getServer(), id), picture);
        } catch (IOException e) {
            Dreamrift.LOG.warn("A photograph could not be put away", e);
            return ItemStack.EMPTY;
        }
        thin(player.getServer(), player.getUuid());
        ItemStack photo = new ItemStack(DeepThings.PHOTO);
        NbtCompound n = photo.getOrCreateNbt();
        n.putInt("Photo", id);
        n.putString("By", player.getGameProfile().getName());
        n.putInt("Day", (int)(player.getServer().getOverworld().getTimeOfDay() / 24000L));
        n.putInt("Holds", shot.holds);
        n.putString("Where", where(player));
        NbtList on = new NbtList();
        shot.words.forEach(w -> on.add(NbtString.of(w)));
        n.put("On", on);
        player.getInventory().offerOrDrop(photo.copy());
        Diver.log(player, "deep_photos");
        DeepDeeds.give(player, "photo");
        if (shot.stranger) {
            DeepDeeds.give(player, "stranger");
        }
        return photo;
    }

    private static String where(ServerPlayerEntity player) {
        if (Deep.is(player.getWorld())) {
            int layer = Deep.layer(player.getY());
            return layer < 0 ? "pier" : "layer" + Math.min(Deep.LAYERS - 1, layer);
        }
        return DreamWorld.isDreamWorld(player.getWorld()) ? "dream" : Plane.is(player.getWorld()) ? "plane" : "waking";
    }

    // ---- where they are kept
    private static Path folder(MinecraftServer server) {
        return server.getSavePath(WorldSavePath.ROOT).resolve("dreamrift_photos");
    }

    private static Path file(MinecraftServer server, int id) {
        return folder(server).resolve(id + ".dat");
    }

    public static byte[] picture(MinecraftServer server, int id) {
        try {
            Path f = file(server, id);
            return Files.exists(f) ? Files.readAllBytes(f) : new byte[0];
        } catch (IOException e) {
            return new byte[0];
        }
    }

    private static void thin(MinecraftServer server, UUID by) {
        Index ix = index(server);
        for (boolean kept : new boolean[]{false, true}) {
            List<Integer> own = new ArrayList<>();
            ix.all.forEach((id, n) -> {
                if (n.getUuid("by").equals(by) && n.getBoolean("kept") == kept) {
                    own.add(id);
                }
            });
            own.sort(Integer::compare);
            for (int i = 0; i < own.size() - (kept ? KEPT : LOOSE); i++) {
                ix.all.remove(own.get(i));
                try {
                    Files.deleteIfExists(file(server, own.get(i)));
                } catch (IOException e) {
                    Dreamrift.LOG.warn("An old photograph could not be thrown away", e);
                }
            }
        }
        ix.markDirty();
    }

    /** A photograph is framed, or laid in an album, or set on the shelf of the bell: it is not one of those that go. */
    public static void keep(MinecraftServer server, ItemStack photo) {
        if (server != null && photo.hasNbt()) {
            NbtCompound n = index(server).all.get(photo.getNbt().getInt("Photo"));
            if (n != null && !n.getBoolean("kept")) {
                n.putBoolean("kept", true);
                index(server).markDirty();
                thin(server, n.getUuid("by"));
            }
        }
    }

    public static int count(MinecraftServer server) {
        return index(server).all.size();
    }

    public static int holds(ItemStack photo) {
        return photo.hasNbt() ? photo.getNbt().getInt("Holds") : 0;
    }

    /** Brings a faded photograph out anew. False if it had not faded. */
    public static boolean freshen(ItemStack photo) {
        if (photo.hasNbt() && photo.getNbt().getInt("Faded") > 0) {
            photo.getNbt().remove("Faded");
            return true;
        }
        return false;
    }

    /** A look at a photograph in the open water: some memory comes back, and the photograph pays for it. */
    public static void gaze(ServerPlayerEntity player, ItemStack photo) {
        if (!Deep.is(player.getWorld()) || Memory.sheltered(player)) {
            return;
        }
        int faded = photo.getOrCreateNbt().getInt("Faded");
        if (faded >= Diver.PHOTO_HOLDS) {
            return;
        }
        photo.getNbt().putInt("Faded", MathHelper.clamp(faded + Diver.PHOTO_HOLDS / 3, 0, Diver.PHOTO_HOLDS));
        Memory.give(player, Memory.LOOK_GIVES);
    }

    private static Index index(MinecraftServer server) {
        if (index == null) {
            index = server.getOverworld().getPersistentStateManager().getOrCreate(Index::read, Index::new, "dreamrift_photos");
        }
        return index;
    }

    private static final class Index extends PersistentState {
        final Map<Integer, NbtCompound> all = new HashMap<>();
        int next = 1;

        static Index read(NbtCompound n) {
            Index ix = new Index();
            ix.next = Math.max(1, n.getInt("next"));
            for (NbtElement e : n.getList("all", NbtElement.COMPOUND_TYPE)) {
                NbtCompound one = (NbtCompound)e;
                ix.all.put(one.getInt("id"), one);
            }
            return ix;
        }

        @Override
        public NbtCompound writeNbt(NbtCompound n) {
            n.putInt("next", this.next);
            NbtList l = new NbtList();
            this.all.forEach((id, one) -> {
                one.putInt("id", id);
                l.add(one);
            });
            n.put("all", l);
            return n;
        }
    }
}
