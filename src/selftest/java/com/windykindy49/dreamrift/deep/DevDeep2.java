package com.windykindy49.dreamrift.deep;

import static com.windykindy49.dreamrift.DevDeepDoor.after;
import static com.windykindy49.dreamrift.DevDeepDoor.check;
import static com.windykindy49.dreamrift.DevDeepDoor.note;

import com.windykindy49.dreamrift.DevDeepDoor;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.deep.block.DeepBlocks;
import com.windykindy49.dreamrift.deep.entity.BellEntity;
import com.windykindy49.dreamrift.deep.entity.BundleEntity;
import com.windykindy49.dreamrift.deep.entity.DiverEntity;
import com.windykindy49.dreamrift.deep.entity.LettersEntity;
import com.windykindy49.dreamrift.deep.item.DeepItems;
import com.windykindy49.dreamrift.plane.Nest;
import com.windykindy49.dreamrift.registry.ModEffects;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Hand;
import net.minecraft.util.WorldSavePath;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** The second sitting: photographs and what they keep, the album, the frame, the table, the shelf; domes and passages; the net, tags, the suit, the shell; the arm and the lantern of the bell; the gifts. */
public final class DevDeep2 {
    static ServerPlayerEntity p;
    static ServerWorld ow, deep;
    static Ocean ocean;
    private static int blinks;
    static BellEntity bell;
    private static BlockPos stage, dome, other, find;
    private static int loose, jellies;
    private static float before;

    private DevDeep2() {
    }

    private static boolean knows(String chapter) {
        return com.windykindy49.dreamrift.core.Sonnik.knows(DreamerState.of(p), chapter);
    }

    private static int look(List<String> words) {
        p.refreshPositionAndAngles(stage.getX() + 0.5, stage.getY(), stage.getZ() + 0.5, 0.0F, 0.0F);
        p.setHeadYaw(0.0F);
        return Photos.look(p, words, new ArrayList<>());
    }

    private static int with(BlockPos at, BlockState... states) {
        for (int i = 0; i < states.length; i++) {
            ow.setBlockState(at.east(i - states.length / 2), states[i]);
        }
        int holds = look(new ArrayList<>());
        for (int i = 0; i < states.length; i++) {
            ow.setBlockState(at.east(i - states.length / 2), Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
        }
        return holds;
    }

    /** Presses the shutter and sends this for a picture; what comes of it is the photograph. */
    private static ItemStack take(byte[] picture) {
        p.getInventory().selectedSlot = 0;
        p.getInventory().setStack(0, new ItemStack(DeepThings.CAMERA));
        p.getItemCooldownManager().remove(DeepThings.CAMERA);
        Photos.shoot(p);
        for (int n = 1; n < 4000; n++) {
            ItemStack photo = Photos.receive(p, n, picture);
            if (!photo.isEmpty()) {
                return photo;
            }
        }
        return ItemStack.EMPTY;
    }

    private static boolean uses(ServerWorld w, BlockPos at, ItemStack held) {
        p.setStackInHand(Hand.MAIN_HAND, held);
        return w.getBlockState(at).onUse(w, p, Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(at), Direction.UP, at, false)).isAccepted();
    }

    private static boolean sets(BlockPos on, Direction side, ItemStack held) {
        p.setStackInHand(Hand.MAIN_HAND, held);
        return p.interactionManager.interactBlock(p, deep, held, Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(on).add(Vec3d.of(side.getVector()).multiply(0.5)), side, on, false)).isAccepted();
    }

    private static void put(double dx, double y, double dz) {
        deep.getChunk(BlockPos.ofFloored(ocean.x() + dx, y, ocean.z() + dz));
        p.stopRiding();
        p.teleport(deep, ocean.x() + dx, y, ocean.z() + dz, 0.0F, 0.0F);
    }

    public static void script(MinecraftServer server) {
        after(5, () -> {
            p = DevDeepDoor.player();
            ow = DevDeepDoor.overworld();
            deep = Deep.world(server);
            if (SleepManager.isAsleep(p)) {
                SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            p.getInventory().clear();
            p.clearStatusEffects();
            // a stage in the air with nothing about it
            stage = new BlockPos(24, Math.min(250, DevDeepDoor.ground() + 60), 24);
            for (BlockPos b : BlockPos.iterate(stage.add(-6, -1, -4), stage.add(6, -1, 9))) {
                ow.setBlockState(b, Blocks.STONE.getDefaultState());
            }
            p.teleport(ow, stage.getX() + 0.5, stage.getY(), stage.getZ() + 0.5, 0.0F, 0.0F);
        });
        after(5, () -> {
            // ---- what a photograph keeps
            BlockPos at = stage.south(5);
            check("a photograph of nothing keeps nothing", () -> look(new ArrayList<>()) == 0);
            check("a sign on it keeps names", () -> with(at, Blocks.OAK_SIGN.getDefaultState()) == Memory.NAMES);
            check("so do three bookshelves, and one does not", () -> with(at, Blocks.BOOKSHELF.getDefaultState(), Blocks.BOOKSHELF.getDefaultState(), Blocks.BOOKSHELF.getDefaultState()) == Memory.NAMES
                && with(at, Blocks.BOOKSHELF.getDefaultState()) == 0);
            check("a chest keeps numbers", () -> with(at, Blocks.CHEST.getDefaultState()) == Memory.NUMBERS);
            check("four colours at once keep colours, three do not", () -> with(at, Blocks.RED_WOOL.getDefaultState(), Blocks.LIME_WOOL.getDefaultState(), Blocks.BLUE_WOOL.getDefaultState(), Blocks.YELLOW_WOOL.getDefaultState()) == Memory.COLOURS
                && with(at, Blocks.RED_WOOL.getDefaultState(), Blocks.LIME_WOOL.getDefaultState(), Blocks.BLUE_WOOL.getDefaultState()) == 0);
            check("one photograph keeps several things", () -> with(at, Blocks.CHEST.getDefaultState(), Blocks.OAK_SIGN.getDefaultState()) == (Memory.NAMES | Memory.NUMBERS));
            BlockState foot = Blocks.WHITE_BED.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.SOUTH);
            check("somebody's bed is only a bed, one's own is the way home", () -> {
                boolean strange = with(at, foot) == 0;
                p.setSpawnPoint(ow.getRegistryKey(), at, 0.0F, true, false);
                boolean own = with(at, foot) == Memory.WAY;
                p.setSpawnPoint(net.minecraft.world.World.OVERWORLD, null, 0.0F, false, false);
                return strange && own;
            });
            CowEntity cow = EntityType.COW.create(ow);
            cow.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0.0F, 0.0F);
            cow.setAiDisabled(true);
            ow.spawnEntity(cow);
            WolfEntity wolf = EntityType.WOLF.create(ow);
            wolf.refreshPositionAndAngles(at.getX() + 2.5, at.getY(), at.getZ() + 0.5, 0.0F, 0.0F);
            wolf.setAiDisabled(true);
            ow.spawnEntity(wolf);
            check("a strange cow is told of on the back of it and keeps no face", () -> {
                List<String> words = new ArrayList<>();
                int holds = look(words);
                return holds == 0 && words.contains("entity.minecraft.cow") && words.contains("entity.minecraft.wolf");
            });
            wolf.setOwner(p);
            check("a pet of one's own keeps faces", () -> look(new ArrayList<>()) == Memory.FACES);
            cow.discard();
            wolf.discard();
            ServerPlayerEntity friend = DevDeepDoor.fake(server, "Friend");
            friend.teleport(ow, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 180.0F, 0.0F);
            check("so does a friend, and the name is on the back", () -> {
                List<String> words = new ArrayList<>();
                return look(words) == Memory.FACES && words.equals(List.of("=Friend"));
            });
            server.getPlayerManager().remove(friend);
            check("what is behind one's back is not on it", () -> {
                ow.setBlockState(stage.north(3), Blocks.CHEST.getDefaultState());
                int holds = look(new ArrayList<>());
                ow.setBlockState(stage.north(3), Blocks.AIR.getDefaultState());
                return holds == 0;
            });
        });
        after(5, () -> {
            // ---- taking one, and where it is kept
            BlockPos at = stage.south(5);
            ow.setBlockState(at, Blocks.CHEST.getDefaultState());
            look(new ArrayList<>());
            byte[] picture = new byte[600];
            new java.util.Random(5).nextBytes(picture);
            check("a picture nobody was asked for is not taken in", () -> Photos.receive(p, 1, picture).isEmpty());
            check("nor one that is too big", () -> take(new byte[Photos.BYTES + 1]).isEmpty());
            check("awake a photograph is taken as well, and it keeps the chest", () -> {
                take(picture);
                ItemStack photo = p.getInventory().getStack(p.getInventory().indexOf(find(DeepThings.PHOTO)));
                var n = photo.getNbt();
                note("a photograph: " + n);
                return photo.isOf(DeepThings.PHOTO) && Photos.holds(photo) == Memory.NUMBERS && n.getString("By").equals("Dreamer") && n.getString("Where").equals("waking")
                    && java.util.Arrays.equals(Photos.picture(server, n.getInt("Photo")), picture) && knows("deep_photos");
            });
            check("the shutter wants a moment before it can be pressed again", () -> p.getItemCooldownManager().isCoolingDown(DeepThings.CAMERA));
            ow.setBlockState(at, Blocks.AIR.getDefaultState());
            // ---- the album
            ItemStack photo = p.getInventory().getStack(p.getInventory().indexOf(find(DeepThings.PHOTO))), album = new ItemStack(DeepThings.ALBUM);
            int id = photo.getNbt().getInt("Photo");
            check("an album takes it in and gives it back", () -> {
                boolean in = DeepItems.Album.add(album, photo, p) && photo.isEmpty() && DeepItems.Album.photos(album).size() == 1;
                return in && DeepItems.Album.photos(album).get(0).getNbt().getInt("Photo") == id;
            });
            loose = Photos.LOOSE;
            Photos.LOOSE = 4;
            int[] ids = new int[7];
            for (int i = 0; i < ids.length; i++) {
                ids[i] = take(picture).getNbt().getInt("Photo");
            }
            check("of loose ones the world keeps so many, the oldest go; the one in the album is not among them", () -> Photos.picture(server, ids[0]).length == 0 && Photos.picture(server, ids[2]).length == 0
                && Photos.picture(server, ids[3]).length == picture.length && Photos.picture(server, ids[6]).length == picture.length && Photos.picture(server, id).length == picture.length);
            Photos.LOOSE = loose;
            check("each is a small file in the world's folder", () -> Files.exists(server.getSavePath(WorldSavePath.ROOT).resolve("dreamrift_photos").resolve(ids[6] + ".dat")));
            check("an album holds two and thirty", () -> {
                ItemStack full = new ItemStack(DeepThings.ALBUM);
                int in = 0;
                for (int i = 0; i < 40; i++) {
                    ItemStack one = new ItemStack(DeepThings.PHOTO);
                    one.getOrCreateNbt().putInt("Photo", ids[6]);
                    in += DeepItems.Album.add(full, one, p) ? 1 : 0;
                }
                return in == DeepItems.Album.HOLDS && DeepItems.Album.take(full, 0).isOf(DeepThings.PHOTO) && DeepItems.Album.photos(full).size() == DeepItems.Album.HOLDS - 1;
            });
            // ---- the frame and the table
            ow.setBlockState(at, Blocks.STONE.getDefaultState());
            BlockPos hung = at.north();
            ow.setBlockState(hung, DeepThings.FRAME.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.NORTH));
            ItemStack one = new ItemStack(DeepThings.PHOTO);
            one.getOrCreateNbt().putInt("Photo", ids[6]);
            check("a frame takes a photograph, and gives it to an empty hand", () -> uses(ow, hung, one) && ((DeepBlocks.Holder)ow.getBlockEntity(hung)).photo.isOf(DeepThings.PHOTO) && uses(ow, hung, ItemStack.EMPTY)
                && p.getMainHandStack().isOf(DeepThings.PHOTO) && ((DeepBlocks.Holder)ow.getBlockEntity(hung)).photo.isEmpty());
            uses(ow, hung, p.getMainHandStack());
            ow.setBlockState(at, Blocks.AIR.getDefaultState());
            check("with its wall gone it falls, and the photograph with it", () -> ow.getBlockState(hung).isAir()
                && ow.getEntitiesByClass(net.minecraft.entity.ItemEntity.class, new Box(hung).expand(3.0), e -> e.getStack().isOf(DeepThings.PHOTO)).size() == 1);
            BlockPos table = stage.south(3);
            ow.setBlockState(table, DeepThings.PHOTO_TABLE.getDefaultState());
            ItemStack white = new ItemStack(DeepThings.PHOTO);
            white.getOrCreateNbt().putInt("Photo", ids[6]);
            white.getNbt().putInt("Faded", Diver.PHOTO_HOLDS);
            DeepBlocks.Holder tray = (DeepBlocks.Holder)ow.getBlockEntity(table);
            check("on the table a photograph is laid in the tray, and a pearl brings a faded one out again", () -> uses(ow, table, white) && tray.photo.isOf(DeepThings.PHOTO) && uses(ow, table, new ItemStack(DeepThings.PEARL, 2))
                && p.getMainHandStack().getCount() == 1 && !tray.photo.getNbt().contains("Faded"));
            check("a pearl is not wasted on one that has not faded", () -> {
                int has = count(DeepThings.PHOTO);
                uses(ow, table, new ItemStack(DeepThings.PEARL, 2));
                boolean kept = p.getMainHandStack().getCount() == 2 && tray.photo.isEmpty() && count(DeepThings.PHOTO) == has + 1;
                uses(ow, table, new ItemStack(DeepThings.PHOTO));
                ItemStack again = new ItemStack(DeepThings.PHOTO);
                again.getOrCreateNbt().putInt("Photo", ids[6]);
                tray.set(again);
                return kept;
            });
            check("paper gives a second one like it", () -> {
                int has = count(DeepThings.PHOTO);
                return uses(ow, table, new ItemStack(Items.PAPER, 3)) && p.getMainHandStack().getCount() == 2 && count(DeepThings.PHOTO) == has + 1 && tray.photo.isOf(DeepThings.PHOTO);
            });
            ow.breakBlock(table, false);
            check("what lies in the tray is not lost with the table", () -> ow.getEntitiesByClass(net.minecraft.entity.ItemEntity.class, new Box(table).expand(3.0), e -> e.getStack().isOf(DeepThings.PHOTO)).size() >= 1);
            p.getInventory().clear();
        });
        after(5, () -> {
            // ---- the suit, awake
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                p.equipStack(slot, new ItemStack(slot == EquipmentSlot.HEAD ? DeepThings.SUIT_HELMET : slot == EquipmentSlot.CHEST ? DeepThings.SUIT_JACKET : slot == EquipmentSlot.LEGS ? DeepThings.SUIT_TROUSERS : DeepThings.SUIT_BOOTS));
            }
            DevDeepDoor.pockets(p, 1);
            check("in the suit one breathes in any water, works in it as on land and walks in it", () -> p.canBreatheInWater() && EnchantmentHelper.hasAquaAffinity(p) && EnchantmentHelper.getDepthStrider(p) == 3);
            ItemStack off = p.getEquippedStack(EquipmentSlot.HEAD).copy();
            p.equipStack(EquipmentSlot.HEAD, ItemStack.EMPTY);
            check("without the helmet one does not", () -> !p.canBreatheInWater());
            p.equipStack(EquipmentSlot.HEAD, off);
            check("it does not wear out", () -> {
                for (int i = 0; i < 40; i++) {
                    p.getInventory().damageArmor(p.getDamageSources().generic(), 40.0F, net.minecraft.entity.player.PlayerInventory.ARMOR_SLOTS);
                }
                return DeepItems.Suit.worn(p) == 4;
            });
            Dreamer d = DreamerState.of(p);
            if (d.count(Nest.WINS) == 0) {
                d.bump(Nest.WINS, 1);
            }
        });
        after(45, () -> {
            // ---- down
            p.clearStatusEffects();
            SleepManager.fallAsleep(p, false);
        });
        after(10, () -> {
            DevDeepDoor.pockets(p, 1);
            check("what one fell asleep in is on one in the dream", () -> SleepManager.isAsleep(p) && DeepItems.Suit.worn(p) == 4);
            Deep.arrive(p);
            ocean = Ocean.at(p.getX());
            for (int cx = -7; cx <= 7; cx++) {
                for (int cz = -6; cz <= 6; cz++) {
                    deep.setChunkForced((ocean.x() >> 4) + cx, (ocean.z() >> 4) + cz, true);
                }
            }
            put(40.5, 400, 60.5);
            Diver.of(p).memory = Diver.of(p).most();
            before = Diver.of(p).memory;
        });
        for (int i = 0; i < 30; i++) {
            // (what swims by there and touches one takes some of it too: that is not what is looked at here)
            after(20, () -> deep.getEntitiesByClass(net.minecraft.entity.mob.MobEntity.class, p.getBoundingBox().expand(40.0), e -> true).forEach(net.minecraft.entity.Entity::discard));
        }
        after(0, () -> {
            float took = before - Diver.of(p).memory;
            note("in the suit half a minute of the Twilight took " + took);
            check("in the whole suit the water takes half as much", () -> Math.abs(took - Memory.TWILIGHT_TAKES / 4.0F) < 0.3F);
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                p.equipStack(slot, ItemStack.EMPTY);
            }
            // ---- a look at a photograph
            Diver.of(p).memory = 50.0F;
            ItemStack photo = new ItemStack(DeepThings.PHOTO);
            photo.getOrCreateNbt().putInt("Photo", 1);
            Photos.gaze(p, photo);
            check("a look at a photograph in the open water gives a tenth back, and it fades by a third for it", () -> Math.abs(Diver.of(p).memory - 50.0F - Diver.of(p).most() * 0.1F) < 0.1F && photo.getNbt().getInt("Faded") == Diver.PHOTO_HOLDS / 3);
            Photos.gaze(p, photo);
            Photos.gaze(p, photo);
            float has = Diver.of(p).memory;
            Photos.gaze(p, photo);
            check("white, it gives nothing more", () -> photo.getNbt().getInt("Faded") >= Diver.PHOTO_HOLDS - 2 && Diver.of(p).memory <= has + Diver.of(p).most() * 0.1F + 0.1F);
            // ---- one's own bed on the shelf
            p.getInventory().clear();
            p.getInventory().setStack(3, new ItemStack(DeepThings.PEARL, 7));
            ItemStack bed = new ItemStack(DeepThings.PHOTO);
            bed.getOrCreateNbt().putInt("Photo", 1);
            bed.getNbt().putInt("Holds", Memory.WAY);
            Diver.of(p).shelf[0] = bed;
            Diver.of(p).memory = 0.02F;
        });
        after(110, () -> {
            check("with one's own bed on the shelf one wakes with all one has gathered", () -> !SleepManager.isAsleep(p)
                && deep.getEntitiesByClass(BundleEntity.class, new Box(ocean.x() - 300, 0, ocean.z() - 300, ocean.x() + 300, 480, ocean.z() + 300), e -> !e.isRemoved()).isEmpty());
            Diver.of(p).shelf[0] = ItemStack.EMPTY;
            p.clearStatusEffects();
            SleepManager.fallAsleep(p, false);
            check("and there it is in the next dream", () -> count(DeepThings.PEARL) == 7);
            DeepCommands.set(p, 0);
            put(30.5, Deep.SURFACE + 2, 0.5);
        });
        after(60, () -> {
            // ---- the shelf
            bell = DeepLife.bell(deep, ocean);
            p.getInventory().clear();
            ItemStack photo = new ItemStack(DeepThings.PHOTO);
            photo.getOrCreateNbt().putInt("Photo", 1);
            photo.getNbt().putInt("Holds", Memory.NAMES);
            p.getInventory().setStack(9, photo);
            p.getInventory().setStack(10, new ItemStack(Items.STONE));
            p.startRiding(bell, true);
            BellPanel.open(p, bell);
            check("the board of the bell opens to one who sits in it", () -> p.currentScreenHandler instanceof BellPanel panel && panel.open == 3);
            BellPanel panel = (BellPanel)p.currentScreenHandler;
            panel.quickMove(p, Diver.SLOTS);
            panel.quickMove(p, Diver.SLOTS + 1);
            check("a photograph goes onto the shelf, a stone does not", () -> Diver.of(p).shelf[0].isOf(DeepThings.PHOTO) && Diver.of(p).shelf[1].isEmpty() && p.getInventory().getStack(10).isOf(Items.STONE));
            check("a fourth place is boarded up until there is a shelf", () -> !panel.getSlot(3).canInsert(photo.copy()) && panel.getSlot(2).canInsert(new ItemStack(DeepThings.PHOTO)));
            panel.quickMove(p, 0);
            check("and comes back from it", () -> Diver.of(p).shelf[0].isEmpty() && count(DeepThings.PHOTO) == 1);
            p.closeHandledScreen();
            p.stopRiding();
            p.getInventory().clear();
            put(70.5, 372, 30.5);
        });
        after(40, () -> {
            // ---- the ground, and a dome on it
            BlockPos g = ground(70, 30);
            check("the ground of the deep can be dug, and comes to hand", () -> {
                Block was = deep.getBlockState(g).getBlock();
                p.setPosition(g.getX() + 1.5, g.getY() + 1, g.getZ() + 0.5);
                boolean dug = p.interactionManager.tryBreakBlock(g);
                note("dug " + was + " there is now " + deep.getBlockState(g));
                return dug && deep.getBlockState(g).isAir() && Deep.wet(deep, g);
            });
            // a place for one, with a place for another near enough to be led to
            dome = null;
            other = null;
            String[] why = {""};
            for (int r = 40; r < 110 && dome == null; r += 4) {
                for (int a = 0; a < 24 && dome == null; a++) {
                    BlockPos b = floor((int)(Math.cos(a * Math.PI / 12.0) * r), (int)(Math.sin(a * Math.PI / 12.0) * r));
                    if (b == null) {
                        continue;
                    }
                    p.setPosition(b.getX() + 7.5, b.getY(), b.getZ() + 0.5);
                    why[0] = Domes.raise(p, b);
                    if (why[0] != null) {
                        continue;
                    }
                    Domes.finish();
                    other = second(b);
                    if (other != null) {
                        dome = b;
                    }
                    p.setSneaking(true);
                    Domes.touch(p, b.up(3));
                    p.setSneaking(false);
                }
            }
            p.getInventory().clear();
            if (dome != null) {
                p.setPosition(dome.getX() + 7.5, dome.getY(), dome.getZ() + 0.5);
                why[0] = Domes.raise(p, dome);
            }
            note("a dome at " + dome + " " + why[0]);
            check("on the bottom a dome opens", () -> dome != null);
        });
        after(45, () -> {
            check("in it there is a room with air, a lamp, a way in on the side one stood, and memory comes back", () -> {
                p.setPosition(dome.getX() + 0.5, dome.getY(), dome.getZ() + 0.5);
                return deep.getBlockState(dome).isOf(Blocks.CAVE_AIR) && deep.getBlockState(dome.up(3)).isOf(DeepThings.DOME_HEART) && deep.getBlockState(dome.east(4)).isAir() && deep.getBlockState(dome.east(5)).isOf(DeepThings.FILM)
                    && deep.getBlockState(dome.west(5)).isSolid() && Memory.restores(p) && Memory.sheltered(p) && !Deep.wet(deep, dome.up());
            });
            check("in one's own dome one builds, outside it one does not, and its glass is not to be broken", () -> {
                boolean in = sets(dome.add(2, -1, 0), Direction.UP, new ItemStack(Blocks.OAK_PLANKS)) && deep.getBlockState(dome.east(2)).isOf(Blocks.OAK_PLANKS);
                BlockPos out = null;
                for (Direction way : Direction.Type.HORIZONTAL) {
                    BlockPos b = dome.offset(way, 8);
                    out = out == null && floor(b.getX() - ocean.x(), b.getZ() - ocean.z()) != null ? floor(b.getX() - ocean.x(), b.getZ() - ocean.z()).down() : out;
                }
                deep.setBlockState(out.up(), Blocks.AIR.getDefaultState());
                boolean no = !sets(out, Direction.UP, new ItemStack(Blocks.OAK_PLANKS)) && !deep.getBlockState(out.up()).isOf(Blocks.OAK_PLANKS);
                boolean glass = !p.interactionManager.tryBreakBlock(dome.west(5)) && deep.getBlockState(dome.west(5)).isSolid();
                note("builds " + in + " not outside " + no + " glass " + glass);
                return in && no && glass;
            });
            check("a second one does not fit right by it", () -> "message.dreamrift.deep.dome.near".equals(Domes.raise(p, dome.east(6))));
            check("while something stands in it, it does not fold up", () -> {
                p.setSneaking(true);
                Domes.touch(p, dome.up(3));
                return ocean.domes.size() == 1 && count(DeepThings.DOME) == 0;
            });
            check("one's own planks can be taken away again, and air is left there", () -> p.interactionManager.tryBreakBlock(dome.east(2)) && deep.getBlockState(dome.east(2)).isOf(Blocks.CAVE_AIR));
            // ---- another one, and a passage
            p.setPosition(other.getX() + 0.5, other.getY(), other.getZ() + 7.5);
            String no = Domes.raise(p, other);
            note("the second: " + no);
            note("another at " + other);
            check("another one stands some way off", () -> other != null && ocean.domes.size() == 2);
        });
        after(45, () -> {
            p.setSneaking(false);
            Vec3d way = Vec3d.of(other.subtract(dome));
            p.refreshPositionAndAngles(dome.getX() + 0.5, dome.getY(), dome.getZ() + 0.5, (float)(Math.toDegrees(Math.atan2(-way.x, way.z))), 0.0F);
            p.setHeadYaw(p.getYaw());
            // (straight through a corner of the wall a line may slip between two panes that meet by their edges: then a hair to the side)
            BlockPos wall = null;
            for (double aside = 0.0; aside < 0.5 && wall == null; aside += 0.12) {
                Vec3d line = way.normalize().rotateY((float)aside);
                for (double t = 3.0; t < 7.0 && wall == null; t += 0.25) {
                    BlockPos b = BlockPos.ofFloored(Vec3d.ofCenter(dome.up()).add(line.multiply(t)));
                    wall = deep.getBlockState(b).isAir() ? null : b;
                }
            }
            BlockPos glass = wall;
            String led = glass == null ? "no glass" : Domes.lead(p, glass);
            note("from " + dome + " to " + other + " by the glass at " + glass + ": " + led);
            check("a passage set against the glass leads to the other one", () -> led == null);
            BlockPos mid = new BlockPos((dome.getX() + other.getX()) / 2, Math.round((dome.getY() + other.getY()) / 2.0F) + 1, (dome.getZ() + other.getZ()) / 2);
            check("one goes through it dry-shod, and memory comes back in it too", () -> {
                // all along it, on whatever step of it one stands
                int steps = 0;
                for (double t = 0.0; t <= 1.0; t += 0.02) {
                    Vec3d at = Vec3d.of(dome).add(way.multiply(t));
                    BlockPos floor = BlockPos.ofFloored(at.x + 0.5, Math.min(dome.getY(), other.getY()) - 1, at.z + 0.5);
                    while (!deep.getBlockState(floor).isOf(Blocks.CAVE_AIR) && floor.getY() < Math.max(dome.getY(), other.getY()) + 4) {
                        floor = floor.up();
                    }
                    p.setPosition(floor.getX() + 0.5, floor.getY(), floor.getZ() + 0.5);
                    if (!deep.getBlockState(floor.up()).isOf(Blocks.CAVE_AIR) && !deep.getBlockState(floor.up()).isOf(DeepThings.DOME_HEART) || !Domes.inside(p) || !Memory.restores(p)) {
                        note("at " + t + " of the way one stands in " + deep.getBlockState(floor) + " under " + deep.getBlockState(floor.up()) + ", inside " + Domes.inside(p));
                        return false;
                    }
                    steps++;
                }
                return steps > 40 && deep.getBlockState(mid).isOf(Blocks.CAVE_AIR);
            });
            BlockPos before0 = p.getBlockPos();
            p.refreshPositionAndAngles(dome.getX() + 0.5, dome.getY(), dome.getZ() + 0.5, (float)(Math.toDegrees(Math.atan2(-way.x, way.z))), 0.0F);
            check("where one is and is whole, a second is not wasted", () -> "message.dreamrift.deep.passage.whole".equals(Domes.lead(p, glass)));
            p.setPosition(Vec3d.ofBottomCenter(before0));
            BlockPos pane = Domes.glassNear(deep, mid, 30);
            check("scissors get at its glass, and water comes in", () -> pane != null && Domes.snip(deep, pane) && Deep.wet(deep, pane));
            p.refreshPositionAndAngles(dome.getX() + 0.5, dome.getY(), dome.getZ() + 0.5, (float)(Math.toDegrees(Math.atan2(-way.x, way.z))), 0.0F);
            check("another passage mends it", () -> Domes.lead(p, glass) == null && deep.getBlockState(pane).isOf(DeepThings.GLASS) && deep.getBlockState(mid).isOf(Blocks.CAVE_AIR));
            check("an ocean is written down with its domes and passages, and read again", () -> ocean.domes.size() == 2 && ocean.domes.get(0).ways.size() == 1 && ocean.domes.get(1).ways.size() == 1);
            p.setSneaking(true);
            p.getInventory().clear();
            Domes.touch(p, other.up(3));
            Domes.touch(p, dome.up(3));
            check("empty, both fold up into one's hands, and nothing is left of them or of the passage", () -> count(DeepThings.DOME) == 2 && ocean.domes.isEmpty() && Deep.wet(deep, dome.up()) && Deep.wet(deep, mid)
                && !deep.getBlockState(dome.west(5)).isSolid());
            p.setSneaking(false);
            check("three stand at the most", () -> {
                for (int i = 0; i < Domes.MOST; i++) {
                    ocean.domes.add(new Domes.Dome(p.getUuid(), new BlockPos(ocean.x() + 1500 + i * 40, 60, ocean.z())));
                }
                String no = Domes.raise(p, dome);
                ocean.domes.clear();
                return "message.dreamrift.deep.dome.many".equals(no);
            });
            // ---- letters and the net
            p.getInventory().clear();
            put(60.5, 420, 60.5);
            LettersEntity school = DeepThings.LETTERS.create(deep);
            school.refreshPositionAndAngles(p.getX() + 1.0, p.getY() + 1.0, p.getZ() + 1.0, 0.0F, 0.0F);
            deep.spawnEntity(school);
            p.getInventory().selectedSlot = 2;
            p.getInventory().setStack(2, new ItemStack(Items.DIAMOND));
            check("a school eats the name of what one holds, and only the name", () -> school.bite(p) && Diver.of(p).stolenSlot == 2 && p.getInventory().getStack(2).isOf(Items.DIAMOND) && !p.getInventory().getStack(2).hasNbt());
            check("one name at a time", () -> !school.bite(p));
            int letters = school.count();
            check("in the net the letter gives it back", () -> school.net(p) && Diver.of(p).stolenSlot == -1 && school.count() == letters - 1 && school.word() == -1);
            int tags = 0;
            for (int i = 0; i < 8 && !school.isRemoved(); i++) {
                school.net(p);
            }
            tags = count(DeepThings.TAG);
            note("of eight letters " + tags + " were blank tags");
            check("a letter with nobody's name in it is a blank tag now and then", () -> count(DeepThings.TAG) >= 1);
            school.discard();
            // ---- a tag and a name
            p.getInventory().clear();
            p.getInventory().selectedSlot = 0;
            p.getInventory().setStack(0, new ItemStack(DeepThings.TAG, 3));
            DeepItems.Tag.write(p, Hand.MAIN_HAND, "  ");
            check("no name is not a name", () -> p.getInventory().getStack(0).getCount() == 3);
            DeepItems.Tag.write(p, Hand.MAIN_HAND, "Agatha");
            check("a name is scratched into one tag of them", () -> p.getInventory().getStack(0).getCount() == 2 && inventory(DeepThings.TAG).stream().anyMatch(s -> DeepItems.Tag.name(s).equals("Agatha") && s.getCount() == 1));
        });
        after(5, () -> {
            put(34.5, DeepField.GROUND[1] + 3, DeepField.street(34) + 2.5);
        });
        after(60, () -> {
            List<DiverEntity> near = deep.getEntitiesByClass(DiverEntity.class, p.getBoundingBox().expand(24.0), e -> true);
            check("a diver without a name walks there", () -> near.size() == 1 && !near.get(0).named() && near.get(0).which() == 0);
            DiverEntity diver = near.get(0);
            p.getInventory().selectedSlot = 8;
            p.getInventory().setStack(8, ItemStack.EMPTY);
            List<String> said = new java.util.ArrayList<>(), heard = new java.util.ArrayList<>();
            DevDeepDoor.told(p);
            diver.interact(p, Hand.MAIN_HAND);
            DevDeepDoor.sent(p, said, heard);
            check("touched with nothing in the hand he shows his own tag, and nobody says what it is for", () -> !diver.named() && said.isEmpty() && heard.contains("status 90") && heard.contains("dreamrift:entity.deep_diver.breath"));
            p.getInventory().selectedSlot = 0;
            check("a blank tag is not enough", () -> diver.interact(p, Hand.MAIN_HAND).isAccepted() && !diver.named() && p.getMainHandStack().getCount() == 2);
            int slot = p.getInventory().indexOf(inventory(DeepThings.TAG).stream().filter(s -> !DeepItems.Tag.name(s).isEmpty()).findFirst().orElse(ItemStack.EMPTY));
            ItemStack named = p.getInventory().removeStack(slot);
            p.getInventory().setStack(0, named);
            float most = Diver.of(p).most();
            check("with a name on it he remembers himself, gives up a piece of his suit, and the gift of the Street is given", () -> diver.interact(p, Hand.MAIN_HAND).isAccepted() && diver.named() && diver.getCustomName().getString().equals("Agatha")
                && count(DeepThings.SUIT_BOOTS) == 1 && Diver.of(p).gift(1) && Diver.of(p).most() == most + Diver.LAYER_ADDS && ocean.named[0] != null && knows("deep_gifts"));
            said.clear();
            heard.clear();
            DevDeepDoor.sent(p, said, heard);
            note("after the gift: said " + said + ", heard " + heard.stream().distinct().toList());
            check("a gift is heard and seen, and not told of", () -> said.stream().noneMatch(s -> !s.startsWith("over the hotbar: ")) && heard.contains("dreamrift:deep.gift") && heard.contains("particles dreamrift:deep_trail"));
            // ---- he helps
            deep.spawnEntity(new net.minecraft.entity.ItemEntity(deep, p.getX() + 3.0, p.getY() + 0.5, p.getZ() + 2.0, new ItemStack(Items.EMERALD)));
        });
        after(160, () -> {
            check("he brings what lies about", () -> count(Items.EMERALD) == 1);
            // ---- the gift of the Street
            check("once in a sleep the way can be called to mind", () -> Gifts.way(p) && Diver.of(p).wayUsed && !Gifts.way(p));
            // ---- the arm of the bell; no jellyfish about, for they shine too
            jellies = DeepLife.JELLIES;
            DeepLife.JELLIES = 0;
            int[] f = DeepBuild.find(ocean.seed, 0, 0);
            find = null;
            put(f[0] + 0.5, f[2] + 6, f[1] + 0.5);
        });
        after(60, () -> {
            int[] f = DeepBuild.find(ocean.seed, 0, 0);
            for (BlockPos b : BlockPos.iterate(ocean.x() + f[0] - 4, f[2] - 3, ocean.z() + f[1] - 4, ocean.x() + f[0] + 4, f[2] + 5, ocean.z() + f[1] + 4)) {
                if (deep.getBlockState(b).getBlock() instanceof DeepBlocks.Find) {
                    find = b.toImmutable();
                }
            }
            check("where it is said to be, a thing too big for hands lies on the bottom", () -> find != null && deep.getBlockState(find).get(DeepBlocks.Find.SUNK));
            check("hands cannot lift it", () -> !p.interactionManager.tryBreakBlock(find) && deep.getBlockState(find).getBlock() instanceof DeepBlocks.Find);
            p.getInventory().clear();
            Diver.of(p).parts = Diver.HULL | Diver.HULL_2 | Diver.ARM | Diver.LANTERN | Diver.SCREW | Diver.SHELF;
            bell = DeepLife.bell(deep, ocean);
            p.startRiding(bell, true);
            bell.setPosition(find.getX() + 3.5, find.getY() + 3.0, find.getZ() + 0.5);
            bell.reachFor(find);
        });
        after(40, () -> {
            note("the arm brought " + inventory(null));
            check("the arm of the bell does, and there was more under it", () -> !(deep.getBlockState(find).getBlock() instanceof DeepBlocks.Find) && inventory(null).stream().anyMatch(s -> s.getItem() instanceof net.minecraft.item.BlockItem b && b.getBlock() instanceof DeepBlocks.Find)
                && count(DeepThings.BRASS) >= 3 && count(DeepThings.PEARL) >= 1);
            check("with a shelf there are six places", () -> Diver.of(p).slots() == 6);
            // ---- the lantern
            deep.getEntitiesByClass(com.windykindy49.dreamrift.deep.entity.LampJellyEntity.class, bell.getBoundingBox().expand(90.0), e -> true).forEach(net.minecraft.entity.Entity::discard);
            p.setPitch(0.0F);
            // out over the shaft, where there is nothing in the way of the light
            bell.setPosition(ocean.x() + 3.5, DeepField.GROUND[0] + 24.0, ocean.z() + 0.5);
            // (it looks where the head is turned, and nobody plays this one: both are told; first straight at the chain it hangs on)
            p.setYaw(90.0F);
            p.setHeadYaw(90.0F);
        });
        after(24, () -> {
            int past = 0;
            for (BlockPos b : BlockPos.iterate(ocean.x() - 25, bell.getBlockY() + 1, ocean.z() - 2, ocean.x() - 1, bell.getBlockY() + 3, ocean.z() + 2)) {
                past += deep.getBlockState(b).isOf(DeepThings.GLOW) ? 1 : 0;
            }
            int beyond = past;
            note("straight at the chain the lantern lights " + beyond + " spots on the other side of it");
            check("a chain in the way of the light does not swallow it", () -> bell.lit() && deep.getBlockState(new BlockPos(ocean.x(), bell.getBlockY() + 2, ocean.z())).isOf(DeepThings.CHAIN) && beyond >= 3);
            p.setYaw(0.0F);
            p.setHeadYaw(0.0F);
        });
        after(24, () -> {
            check("its lantern lights the water ahead", () -> bell.lit() && glows(bell) > 1);
            blinks = 0;
        });
        for (int i = 0; i < 26; i++) {
            after(1, () -> blinks += deep.getBlockState(BlockPos.ofFloored(bell.getX(), bell.getY() + 2.0, bell.getZ())).isOf(DeepThings.GLOW) ? 0 : 1);
        }
        after(1, () -> {
            note("ticks without light at the window in more than a second: " + blinks);
            check("and burns without a blink", () -> blinks == 0);
            bell.use(p);
            check("and can be put out", () -> !bell.lit());
        });
        after(40, () -> {
            note("spots of light left about the bell: " + glows(bell));
            check("then only the light of its window is left", () -> glows(bell) <= 1);
            DeepLife.JELLIES = jellies;
            p.stopRiding();
            Diver.of(p).parts = 0;
            // ---- the shell
            p.getInventory().clear();
            p.setHealth(6.0F);
            p.addStatusEffect(new StatusEffectInstance(ModEffects.WEARINESS, 2000));
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 2000));
            Diver.of(p).memory = 30.0F;
            Diver.of(p).shellDay = -1L;
            ItemStack shell = new ItemStack(DeepThings.SHELL);
            p.setStackInHand(Hand.MAIN_HAND, shell);
            check("the whale shell is raised by the server", () -> shell.use(deep, p, Hand.MAIN_HAND).getResult() == net.minecraft.util.ActionResult.CONSUME && p.isUsingItem());
            p.clearActiveItem();
            shell.finishUsing(deep, p);
            check("the whale shell takes weariness away, heals, and in the deep brings memory back", () -> !p.hasStatusEffect(ModEffects.WEARINESS) && !p.hasStatusEffect(StatusEffects.WEAKNESS) && p.getHealth() >= 14.0F && p.hasStatusEffect(StatusEffects.REGENERATION)
                && Diver.of(p).memory > 60.0F);
            p.setHealth(6.0F);
            shell.finishUsing(deep, p);
            check("once a day: after that it is not even raised, and so is not heard", () -> p.getHealth() < 7.0F && shell.use(deep, p, Hand.MAIN_HAND).getResult() == net.minecraft.util.ActionResult.FAIL && !p.isUsingItem());
            p.getInventory().clear();
            p.setHealth(p.getMaxHealth());
            p.clearStatusEffects();
            // ---- the gift of the whales
            Diver.of(p).deeds |= 4;
            put(30.5, Deep.SURFACE + 2, 0.5);
        });
        after(5, () -> {
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            SleepManager.fallAsleep(p, false);
            p.setPosition(p.getX(), p.getY() + 40.0, p.getZ());
            p.setOnGround(false);                                              // (the checks before these may have left them standing)
            p.fallDistance = 6.0F;
            p.setVelocity(0.0, -1.4, 0.0);
        });
        for (int i = 0; i < 12; i++) {
            after(1, () -> p.fallDistance += 1.4F);
        }
        after(0, () -> {
            note("falling in a dream: dreaming " + SleepManager.isDreaming(p) + ", on the ground " + p.isOnGround() + ", has fallen " + p.fallDistance + ", at " + p.getY() + ", " + p.getStatusEffects());
            check("with the gift of the whales one falls slowly in every dream", () -> p.hasStatusEffect(StatusEffects.SLOW_FALLING) && !Deep.is(p.getWorld()));
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            p.clearStatusEffects();
            p.setSneaking(false);
            p.getInventory().clear();
            // ---- the other way about: put on in a dream, it is on one awake
            SleepManager.fallAsleep(p, false);
            p.equipStack(EquipmentSlot.FEET, new ItemStack(DeepThings.SUIT_BOOTS));
            DevDeepDoor.pockets(p, 1);
        });
        after(10, () -> SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null));
        after(10, () -> {
            DevDeepDoor.pockets(p, 1);
            check("what was put on in a dream is on one in the morning", () -> !SleepManager.isAsleep(p) && p.getEquippedStack(EquipmentSlot.FEET).isOf(DeepThings.SUIT_BOOTS));
            p.getInventory().clear();
            for (BlockPos b : BlockPos.iterate(stage.add(-6, -1, -4), stage.add(6, 1, 9))) {
                ow.setBlockState(b, Blocks.AIR.getDefaultState());
            }
        });
    }

    private static int glows(BellEntity bell) {
        int n = 0;
        BlockPos c = bell.getBlockPos();
        for (BlockPos b : BlockPos.iterate(c.add(-28, -12, -28), c.add(28, 14, 28))) {
            n += deep.getBlockState(b).isOf(DeepThings.GLOW) ? 1 : 0;
        }
        return n;
    }

    /** The place over the ground of the first layer there, if there is ground and it is awake. */
    private static BlockPos floor(int dx, int dz) {
        int[] at = DeepField.ground(ocean.seed, 0, dx, dz);
        return at == null || !deep.isChunkLoaded(ocean.x() + dx >> 4, ocean.z() + dz >> 4) ? null : new BlockPos(ocean.x() + dx, at[0] + 1, ocean.z() + dz);
    }

    /** Where a second dome would stand that a passage from the first reaches: tried, and folded up again. */
    private static BlockPos second(BlockPos first) {
        for (int r = 13; r < 27; r += 2) {
            for (int a = 0; a < 24; a++) {
                BlockPos b = floor(first.getX() - ocean.x() + (int)Math.round(Math.cos(a * Math.PI / 12.0) * r), first.getZ() - ocean.z() + (int)Math.round(Math.sin(a * Math.PI / 12.0) * r));
                if (b == null || Math.abs(b.getY() - first.getY()) > r / 4) {
                    continue;
                }
                p.setPosition(b.getX() + 0.5, b.getY(), b.getZ() + 7.5);
                if (Domes.raise(p, b) == null) {
                    Domes.finish();
                    Vec3d way = Vec3d.of(b.subtract(first)).normalize();
                    p.refreshPositionAndAngles(first.getX() + 0.5, first.getY(), first.getZ() + 0.5, (float)Math.toDegrees(Math.atan2(-way.x, way.z)), 0.0F);
                    p.setHeadYaw(p.getYaw());
                    boolean led = Domes.lead(p, first.up(3)) == null;
                    p.setSneaking(true);
                    Domes.touch(p, b.up(3));
                    p.setSneaking(false);
                    if (led) {
                        return b;
                    }
                }
            }
        }
        return null;
    }

    private static BlockPos ground(int dx, int dz) {
        for (int r = 0; r < 40; r++) {
            int[] at = DeepField.ground(ocean.seed, 0, dx + r, dz);
            BlockPos b = at == null ? null : new BlockPos(ocean.x() + dx + r, at[0], ocean.z() + dz);
            if (b != null && deep.getBlockState(b).isIn(DeepThings.DIGS)) {
                return b;
            }
        }
        throw new IllegalStateException("no ground there");
    }

    private static List<ItemStack> inventory(net.minecraft.item.Item kind) {
        List<ItemStack> all = new ArrayList<>();
        for (int i = 0; i < p.getInventory().size(); i++) {
            ItemStack s = p.getInventory().getStack(i);
            if (!s.isEmpty() && (kind == null || s.isOf(kind))) {
                all.add(s);
            }
        }
        return all;
    }

    private static ItemStack find(net.minecraft.item.Item kind) {
        List<ItemStack> all = inventory(kind);
        return all.isEmpty() ? ItemStack.EMPTY : all.get(0);
    }

    private static int count(net.minecraft.item.Item kind) {
        return inventory(kind).stream().mapToInt(ItemStack::getCount).sum();
    }
}
