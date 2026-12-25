package com.windykindy49.dreamrift.deep;

import static com.windykindy49.dreamrift.DevDeepDoor.after;
import static com.windykindy49.dreamrift.DevDeepDoor.check;
import static com.windykindy49.dreamrift.DevDeepDoor.note;

import com.windykindy49.dreamrift.DevDeepDoor;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.deep.entity.BellEntity;
import com.windykindy49.dreamrift.deep.entity.BundleEntity;
import com.windykindy49.dreamrift.deep.entity.DiverEntity;
import com.windykindy49.dreamrift.deep.entity.FerrywomanEntity;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.WorldSavePath;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

/** The fourth sitting: the server has been shut down with a diver out in the water, and started again on the same world (KEEPWORLD=1). Without that there is nothing for it to look at. */
public final class DevDeep4 {
    private DevDeep4() {
    }

    private static Path mark(MinecraftServer server) {
        return server.getSavePath(WorldSavePath.ROOT).resolve("deep_check.dat");
    }

    /** What the third sitting leaves behind it: a diver out in the water, with this and that of their own about. */
    static void leave(MinecraftServer server) {
        BlockPos[] at = new BlockPos[1];
        after(5, () -> {
            DevDeep3.p.clearStatusEffects();
            DeepCommands.set(DevDeep3.p, 0);
            DevDeep3.put(DevDeep3.p, 44.5, 400, -52.5);
            Diver d = Diver.of(DevDeep3.p);
            d.parts = Diver.HULL | Diver.SHELF;
            d.buoys[0] = 390;
            ItemStack photo = new ItemStack(DeepThings.PHOTO);
            photo.getOrCreateNbt().putInt("Photo", 5);
            photo.getNbt().putInt("Holds", Memory.NAMES);
            d.shelf[4] = photo;
            d.memory = 62.0F;
            d.holes.put("deep_street", 3);
            DevDeep3.p.getInventory().clear();
            DevDeep3.p.getInventory().insertStack(new ItemStack(DeepThings.BRASS, 7));
            BundleEntity b = Lost.sink(DevDeep3.p);
            at[0] = b.getBlockPos();
            DevDeep3.p.getInventory().insertStack(new ItemStack(DeepThings.PEARL, 6));
            for (Domes.Dome dome : DevDeep3.ocean.domes) {
                DevDeep3.deep.setBlockState(dome.at.east(2), Blocks.JUKEBOX.getDefaultState(), Block.NOTIFY_ALL);
            }
            DeepLife.bell(DevDeep3.deep, DevDeep3.ocean).setPosition(DevDeep3.ocean.x() + 0.5, 401.0, DevDeep3.ocean.z() + 0.5);
        });
        after(3, () -> {
            NbtCompound n = new NbtCompound();
            n.putLong("bundle", at[0].asLong());
            n.putLong("dome", DevDeep3.ocean.domes.get(0).at.asLong());
            n.putInt("index", DevDeep3.ocean.index);
            n.putLong("seed", DevDeep3.ocean.seed);
            n.putInt("deeds", Diver.of(DevDeep3.p).deeds);
            n.putInt("nights", Diver.of(DevDeep3.p).nights);
            try {
                NbtIo.writeCompressed(n, mark(server).toFile());
            } catch (IOException e) {
                note("could not leave a mark: " + e);
            }
            check("the server is shut down with a diver out in the water", () -> Files.exists(mark(server)) && SleepManager.isAsleep(DevDeep3.p) && Deep.is(DevDeep3.p.getWorld()) && DevDeep3.ocean.domes.size() == 1);
        });
    }

    public static void script(MinecraftServer server) {
        if (!Files.exists(mark(server))) {
            note("this world was not left by the third sitting: nothing for the fourth");
            return;
        }
        NbtCompound n;
        try {
            n = NbtIo.readCompressed(mark(server).toFile());
        } catch (IOException e) {
            check("the mark of the third sitting can be read", () -> false);
            return;
        }
        after(5, () -> {
            DevDeep3.p = DevDeepDoor.player();
            DevDeep3.deep = Deep.world(server);
            DevDeep3.ocean = Ocean.ofOwner(DevDeep3.p.getUuid());
            Ocean ocean = DevDeep3.ocean;
            Dreamer me = DreamerState.of(DevDeep3.p);
            check("after the server has been started again the diver is awake where their body lay", () -> !SleepManager.isAsleep(DevDeep3.p) && DevDeep3.p.getWorld() == DevDeepDoor.overworld() && !DevDeep3.p.hasNoGravity());
            check("the ocean is the same, with its dome, its named diver and the garden of the whale", () -> ocean != null && ocean.index == n.getInt("index") && ocean.seed == n.getLong("seed") && ocean.domes.size() == 1 && ocean.domes.get(0).at.asLong() == n.getLong("dome")
                && ocean.domes.get(0).owner.equals(DevDeep3.p.getUuid()) && Arrays.stream(ocean.named).filter(x -> x != null).count() == 1 && ocean.sang && ocean.sings() && ocean.places.size() == 1);
            Diver d = Diver.of(DevDeep3.p);
            check("the chapter remembers the diver: deeds, parts, buoys, the shelf, the holes in the log", () -> d.met && d.deeds == n.getInt("deeds") && d.nights == n.getInt("nights") && d.parts == (Diver.HULL | Diver.SHELF) && d.buoys[0] == 390 && d.shelf[4].isOf(DeepThings.PHOTO)
                && Photos.holds(d.shelf[4]) == Memory.NAMES && d.holes.get("deep_street") == 3);
            check("memory is whole again, for one has woken", () -> d.memory == d.most() && d.bits == 0);
            DevDeep3.p.clearStatusEffects();
            check("one can fall asleep, and what was gathered is there", () -> SleepManager.fallAsleep(DevDeep3.p, false) && DevDeep3.p.getInventory().count(DeepThings.PEARL) == 6);
            Deep.arrive(DevDeep3.p);
            check("and down again one's own pier is the same", () -> Ocean.at(DevDeep3.p.getX()) == ocean && me.asleep);
            DevDeep3.awake(6);
        });
        after(20, () -> DevDeep3.put(DevDeep3.p, 30.5, Deep.SURFACE + 2, 0.5));
        after(300, () -> {
            Ocean ocean = DevDeep3.ocean;
            ServerWorld deep = DevDeep3.deep;
            List<BellEntity> bells = deep.getEntitiesByClass(BellEntity.class, new Box(ocean.x() - 60, 0, ocean.z() - 60, ocean.x() + 60, 512, ocean.z() + 60), e -> !e.isRemoved());
            List<FerrywomanEntity> her = deep.getEntitiesByClass(FerrywomanEntity.class, new Box(ocean.x() - 60, 400, ocean.z() - 60, ocean.x() + 60, 512, ocean.z() + 60), e -> !e.isRemoved());
            note("bells " + bells + ", ferrywomen " + her);
            check("there is one bell and one ferrywoman, as there were", () -> bells.size() == 1 && her.size() == 1);
            BlockPos dome = ocean.domes.get(0).at;
            check("the dome stands, dry, with what was built in it", () -> deep.getBlockState(dome).isOf(Blocks.CAVE_AIR) && deep.getBlockState(dome.up(3)).isOf(DeepThings.DOME_HEART) && deep.getBlockState(dome.east(2)).isOf(Blocks.JUKEBOX)
                && deep.getBlockState(dome.west(5)).isSolid());
            BlockPos bundle = BlockPos.fromLong(n.getLong("bundle"));
            deep.getChunk(bundle);
            DevDeep3.put(DevDeep3.p, bundle.getX() - ocean.x() + 0.5, bundle.getY() + 1, bundle.getZ() - ocean.z() + 0.5);
        });
        after(200, () -> {
            List<BundleEntity> lie = DevDeep3.deep.getEntitiesByClass(BundleEntity.class, DevDeep3.p.getBoundingBox().expand(8.0), e -> !e.isRemoved());
            check("the bundle lies where it was left, with what was in it", () -> lie.size() == 1 && lie.get(0).count() == 1 && lie.get(0).whose().equals("Dreamer"));
            check("nobody has two of anybody", () -> DevDeep3.deep.getEntitiesByType(DeepThings.DIVER, d -> !d.isRemoved() && d.named() && Ocean.at(d.getX()) == DevDeep3.ocean).size() == 1);
            for (Entity e : lie) {
                e.interact(DevDeep3.p, net.minecraft.util.Hand.MAIN_HAND);
            }
            check("and can be picked up", () -> DevDeep3.p.getInventory().count(DeepThings.BRASS) == 7);
            SleepManager.wake(DevDeep3.p, SleepManager.Wake.WOKEN, 0.0F, null);
        });
        after(5, () -> {
            try {
                Files.deleteIfExists(mark(server));
            } catch (IOException e) {
                note("the mark is still there");
            }
        });
    }
}
