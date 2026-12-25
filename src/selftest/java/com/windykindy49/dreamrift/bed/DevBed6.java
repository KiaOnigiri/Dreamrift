package com.windykindy49.dreamrift.bed;

import static com.windykindy49.dreamrift.DevBedDoor.after;
import static com.windykindy49.dreamrift.DevBedDoor.check;
import static com.windykindy49.dreamrift.DevBedDoor.note;
import static com.windykindy49.dreamrift.bed.DevBedTest.*;

import com.windykindy49.dreamrift.DevBedDoor;
import com.windykindy49.dreamrift.bed.block.Bricks;
import com.windykindy49.dreamrift.bed.draw.AlbumItem;
import com.windykindy49.dreamrift.bed.draw.CrayonItem;
import com.windykindy49.dreamrift.bed.draw.CrayonItem.Wax;
import com.windykindy49.dreamrift.bed.draw.DrawNet;
import com.windykindy49.dreamrift.bed.draw.DrawingItem;
import com.windykindy49.dreamrift.bed.draw.FriendEntity;
import com.windykindy49.dreamrift.bed.draw.Holes;
import com.windykindy49.dreamrift.bed.draw.Leaf;
import com.windykindy49.dreamrift.bed.draw.PictureEntity;
import com.windykindy49.dreamrift.bed.draw.Scribbles;
import com.windykindy49.dreamrift.bed.entity.BedEntities;
import com.windykindy49.dreamrift.bed.entity.DustEntity;
import com.windykindy49.dreamrift.bed.entity.FoundEntity;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Room;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Properties;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** b6: eight waxes and what each is good for; holes that shut again; the album, a picture on the wall, a friend cut out of paper; the same awake. */
final class DevBed6 {
    private static PigEntity pig;
    private static DustEntity dust;
    private static double highest;
    private static FriendEntity friend;
    private static float health;
    private static BlockPos drawn;
    private static ItemStack wet;

    private DevBed6() {
    }

    private static final Block RED = Bricks.BLOCKS[0][DyeColor.RED.getId()];

    /** A wall of bricks, a block thick or more, five wide and four high; its south side is at z. */
    private static void wall(ServerWorld world, BlockPos corner, int thick, Block of) {
        for (int x = 0; x < 5; x++) {
            for (int y = 0; y < 4; y++) {
                for (int k = 0; k < thick; k++) {
                    world.setBlockState(corner.add(x, y, -k), of.getDefaultState());
                }
            }
        }
    }

    static byte[] leaf(int main, int size) {
        byte[] l = Leaf.blank();
        // somebody: an outline of black, filled with the wax they are of
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size / 2; x++) {
                boolean edge = x == 0 || y == 0 || x == size / 2 - 1 || y == size - 1;
                l[(4 + y) * Leaf.SIDE + 8 + x] = (byte)(edge ? 6 : main);
            }
        }
        return l;
    }

    private static FriendEntity rise(int main) {
        if (friend != null) {
            friend.discard();
        }
        hold(DrawingItem.of(leaf(main, 24), "Dreamer"));
        put(p, 66.0, 0.0, 154.0, 0.0F, 40.0F);
        click(at(66, -1, 156), Direction.UP);
        friend = FriendEntity.of(p);
        return friend;
    }

    static void script() {
        into(3);
        after(20, () -> {
            check("bed: in the room", inRoom(p) && run().night() == 3);
            quiet();
            p.getInventory().clear();
            // ---- yellow, on the wall by the bed
            boolean yellow = wax(Wax.YELLOW, 3.5, 0.0, 142.5, 90.0F, -10.0F);
            drawn = null;
            for (BlockPos q : BlockPos.iterate(at(0, 0, 141), at(2, 5, 144))) {
                if (rooms().getBlockState(q).isOf(Scribbles.SCRIBBLE)) {
                    drawn = q.toImmutable();
                }
            }
            check("bed: a sun in yellow wax shines from where it is drawn", yellow && drawn != null && rooms().getBlockState(drawn).getLuminance() == 15 && knows("bed_crayons") && deed(p, "drew"));
            // ---- brown: rungs on a wall
            boolean rung = wax(Wax.BROWN, 3.0, 0.0, 144.5, 90.0F, 10.0F);
            BlockPos on = null;
            for (BlockPos q : BlockPos.iterate(at(0, 0, 143), at(2, 5, 146))) {
                if (rooms().getBlockState(q).isOf(Scribbles.RUNG)) {
                    on = q.toImmutable();
                }
            }
            check("bed: brown on a wall is a ladder", rung && on != null && rooms().getBlockState(on).isIn(BlockTags.CLIMBABLE));
            // boards into the air from the edge of the desk, one after another
            int edge = Room.DESK_Z1;
            put(p, 112.5, Room.DESK_TOP, edge + 0.6, 0.0F, 15.0F);
            boolean firm = !state(112, Room.DESK_TOP - 1, edge).getCollisionShape(rooms(), at(112, Room.DESK_TOP - 1, edge)).isEmpty();
            hold(new ItemStack(BedItems.CRAYONS[Wax.BROWN.ordinal()]));
            int laid = 0;
            for (int i = 0; i < 4; i++) {
                laid += wax(Wax.BROWN) ? 1 : 0;
            }
            int there = 0;
            for (int z = edge; z <= edge + 6; z++) {
                there += state(112, Room.DESK_TOP - 1, z).isOf(Scribbles.BOARD) ? 1 : 0;
            }
            check("bed: over an edge it lays boards into the air, one after another", firm && laid == 4 && there == 4);
        });
        after(5, () -> {
            check("bed: what is lit by a drawn sun is a thing", run().lit(Vec3d.ofCenter(drawn).add(1.0, 0.0, 0.0)));
            // ---- blue, green and red on the floor
            boolean blue = wax(Wax.BLUE, 66.5, 0.0, 158.5, 0.0F, 60.0F);
            BlockPos ice = null;
            for (BlockPos q : BlockPos.iterate(at(64, 0, 157), at(69, 0, 163))) {
                if (rooms().getBlockState(q).isOf(Scribbles.SCRIBBLE)) {
                    ice = q.toImmutable();
                }
            }
            if (ice != null) {
                rooms().getBlockState(ice).onEntityCollision(rooms(), ice, p);
            }
            check("bed: blue on the floor is ice to run on", blue && ice != null && p.hasStatusEffect(StatusEffects.SPEED) && p.getStatusEffect(StatusEffects.SPEED).getAmplifier() == 4);
            p.clearStatusEffects();
            check("bed: green is drawn on the floor", wax(Wax.GREEN, 134.5, 0.0, 228.5, 0.0F, 89.0F) && state(134, 0, 228).isOf(Scribbles.SCRIBBLE));
            pig = EntityType.PIG.create(rooms());
            Vec3d at = vec(134.5, 0.6, 228.5);
            pig.refreshPositionAndAngles(at.x, at.y, at.z, 0.0F, 0.0F);
            pig.setAiDisabled(false);
            rooms().spawnEntity(pig);
            highest = 0.0;
        });
        for (int i = 0; i < 30; i++) {
            after(1, () -> highest = Math.max(highest, Rooms.local(pig.getPos()).y));
        }
        after(1, () -> {
            note("green grass threw a pig " + highest + " blocks up");
            check("bed: green grass throws one eight blocks up", highest > 7.2 && highest < 9.6);
            health = pig.getHealth();
        });
        after(60, () -> {
            check("bed: and one comes down on it unhurt", pig.isAlive() && pig.getHealth() == health);
            pig.discard();
            rooms().removeBlock(at(134, 0, 228), false);
            run().set(NightRun.Phase.DARK, 2000, 0.0F);
            // a red line right across the way of something, and another behind it
            Scribbles.RED_HOLDS = 200;
            for (int x = 130; x <= 138; x++) {
                for (int z : new int[]{222, 230}) {
                    if (state(x, 0, z).isAir() && !state(x, -1, z).isAir()) {
                        boolean red = wax(Wax.RED, x + 0.5, 0.0, z + 0.5, 0.0F, 89.0F);
                        if (!red) {
                            note("no red at " + x + " " + z + ": " + state(x, 0, z));
                        }
                    }
                }
            }
            BlockPos line = at(134, 0, 222);
            dust = DevBed2.dust(134.5, 0.0, 226.5, 1);
            check("bed: over a red line nothing goes that got up in the dark, and everybody else does", rooms().getBlockState(line).isOf(Scribbles.SCRIBBLE)
                && !rooms().getBlockState(line).getCollisionShape(rooms(), line, ShapeContext.of(dust)).isEmpty() && rooms().getBlockState(line).getCollisionShape(rooms(), line, ShapeContext.of(p)).isEmpty());
        });
        after(30, () -> check("bed: it is still there after a while", state(134, 0, 222).isOf(Scribbles.SCRIBBLE)));
        after(190, () -> {
            check("bed: and fades when its time is over", !state(134, 0, 222).isOf(Scribbles.SCRIBBLE));
            Scribbles.RED_HOLDS = 600;
            quiet();
            run().set(NightRun.Phase.EVENING, 1000, 0.0F);
            // ---- white
            boolean rubs = false;
            put(p, 3.5, 0.0, 142.5, 90.0F, -10.0F);
            for (int i = 0; i < 3 && !rubs; i++) {
                rubs = wax(Wax.WHITE);
            }
            check("bed: white rubs out what is drawn", rubs && !rooms().getBlockState(drawn).isOf(Scribbles.SCRIBBLE));
            // ---- black: a hole through a wall
            wall(rooms(), at(134, 0, 226), 3, RED);
            put(p, 136.5, 0.0, 228.5, 180.0F, 10.0F);
            int before = Holes.count(server);
            boolean black = wax(Wax.BLACK);
            boolean open = true;
            for (int k = 0; k < 3; k++) {
                for (int y = 0; y < 2; y++) {
                    open &= state(136, y, 226 - k).isOf(Scribbles.HOLE) && state(136, y, 226 - k).getCollisionShape(rooms(), at(136, y, 226 - k)).isEmpty();
                }
            }
            check("bed: black is a hole, as high as one is, right through", black && open && state(136, 2, 226).isOf(RED) && state(135, 0, 226).isOf(RED) && Holes.count(server) == before + 1);
            // whoever is still in it when it shuts is put out
            put(p, 136.5, 0.0, 225.0, 180.0F, 0.0F);
            check("bed: it does not go through what is too thick, nor out of the room", !blackOutside());
            put(p, 136.5, 0.0, 225.5, 180.0F, 0.0F);
        });
        after(30, () -> {
            // no need to wait for it to shut of itself: its hour is put forward
            check("bed: the hole stands open", state(136, 0, 226).isOf(Scribbles.HOLE));
            for (net.minecraft.nbt.NbtElement e : BedState.of(server).room(-1).getList("holes", net.minecraft.nbt.NbtElement.COMPOUND_TYPE)) {
                ((net.minecraft.nbt.NbtCompound)e).putLong("until", server.getOverworld().getTime());
            }
        });
        after(8, () -> {
            boolean whole = true;
            for (int k = 0; k < 3; k++) {
                for (int y = 0; y < 4; y++) {
                    whole &= state(136, y, 226 - k).isOf(RED);
                }
            }
            Vec3d l = Rooms.local(p.getPos());
            check("bed: when its time is up the wall is whole again, and whoever stood in it is outside", whole && Holes.count(server) == 0 && l.z > 227.0 && rooms().isSpaceEmpty(p, p.getBoundingBox().contract(0.05)));
            for (BlockPos q : BlockPos.iterate(at(134, 0, 220), at(138, 4, 226))) {
                rooms().setBlockState(q, Blocks.AIR.getDefaultState(), 2);
            }
            wax(Wax.PINK, 3.5, 0.0, 142.5, 90.0F, -20.0F);
            check("bed: whoever has drawn with all eight has done it", deed(p, "all_waxes") && d().count("bed_waxes") == 8);
            // ---- the album
            p.getInventory().clear();
            ItemStack album = new ItemStack(BedItems.ALBUM);
            hold(album);
            p.getInventory().setStack(3, new ItemStack(BedItems.CRAYONS[Wax.RED.ordinal()]));
            byte[] two = Leaf.blank();
            two[5] = 5;
            two[6] = 3;
            two[7] = 99;
            DrawNet.left(p, Hand.MAIN_HAND, 2, false, two);
            byte[] kept = AlbumItem.leaf(held(), 2);
            check("bed: on a leaf of the album is what was drawn on it, with the waxes one has, and nothing else", kept[5] == 5 && kept[6] == 0 && kept[7] == 0 && Leaf.empty(AlbumItem.leaf(held(), 0)));
            DrawNet.left(p, Hand.MAIN_HAND, 2, false, new byte[7]);
            DrawNet.left(p, Hand.MAIN_HAND, 11, true, two);
            check("bed: what does not fit a leaf is not let in", AlbumItem.leaf(held(), 2)[5] == 5 && count(BedItems.DRAWING) == 0);
            DrawNet.left(p, Hand.MAIN_HAND, 2, true, kept);
            ItemStack torn = ItemStack.EMPTY;
            for (int i = 0; i < p.getInventory().size(); i++) {
                if (p.getInventory().getStack(i).isOf(BedItems.DRAWING)) {
                    torn = p.getInventory().getStack(i);
                }
            }
            check("bed: a leaf torn out is a drawing with a name under it, and the leaf in the album is blank", !torn.isEmpty() && Leaf.of(torn)[5] == 5 && "Dreamer".equals(torn.getNbt().getString("by"))
                && Leaf.empty(AlbumItem.leaf(held(), 2)) && knows("bed_album"));
            // ---- on the wall (where one hangs already: what the child has drawn of tonight)
            List<PictureEntity> tells = about(PictureEntity.class);
            check("bed: by the crack hangs a drawing of what this night is afraid of", tells.size() == 1 && tells.get(0).tells && !Leaf.empty(Leaf.of(tells.get(0).stack())) && Rooms.local(tells.get(0).getPos()).x < 1.0);
            tells.forEach(Entity::discard);
            p.getInventory().clear();
            hold(DrawingItem.of(leaf(4, 20), "Dreamer"));
            put(p, 4.0, 0.0, 142.5, 90.0F, -10.0F);
            click(at(0, 2, 141), Direction.EAST);
            List<PictureEntity> hang = about(PictureEntity.class);
            check("bed: it hangs on a wall, two blocks by two", hang.size() == 1 && held().isEmpty() && hang.get(0).getBoundingBox().getYLength() > 1.9);
            hold(DrawingItem.of(leaf(4, 20), "Dreamer"));
            click(at(0, 2, 141), Direction.EAST);
            boolean one = true;
            for (PictureEntity a : about(PictureEntity.class)) {
                for (PictureEntity b : about(PictureEntity.class)) {
                    one &= a == b || !a.getBoundingBox().contract(0.05).intersects(b.getBoundingBox().contract(0.05));
                }
            }
            check("bed: two never hang one over the other", one);
            int n = about(PictureEntity.class).size();
            p.attack(about(PictureEntity.class).get(0));
            check("bed: a touch takes it down", about(PictureEntity.class).size() == n - 1 && about(ItemEntity.class).stream().anyMatch(i -> i.getStack().isOf(BedItems.DRAWING)));
            about(PictureEntity.class).forEach(Entity::discard);
            about(ItemEntity.class).forEach(Entity::discard);
            // ---- a friend
            rise(5);
            check("bed: laid on the floor whoever was drawn on it stands up", friend != null && held().isEmpty() && friend.temper() == FriendEntity.Temper.FIGHTS && deed(p, "friend") && knows("bed_friend"));
            hold(DrawingItem.of(leaf(1, 24), "Dreamer"));
            click(at(68, -1, 158), Direction.UP);
            check("bed: one friend at a time", held().getCount() == 1 && about(FriendEntity.class).size() == 1);
            hold(ItemStack.EMPTY);
            put(p, 66.0, 0.0, 150.0, 0.0F, 0.0F);
            run().set(NightRun.Phase.DARK, 2000, 0.0F);
            dust = DevBed2.dust(66.0, 0.0, 160.0, 2);
            health = dust.getHealth();
            LIVE.add(p);
        });
        after(100, () -> {
            check("bed: a red one goes for whatever goes for one", !dust.isAlive() || dust.getHealth() < health);
            quiet();
            p.setHealth(20.0F);
            rise(1);
        });
        after(30, () -> {
            check("bed: a yellow one shines", friend != null && friend.temper() == FriendEntity.Temper.SHINES && rooms().getLightLevel(net.minecraft.world.LightType.BLOCK, friend.getBlockPos().up()) >= 11);
            BlockPos was = friend.getBlockPos();
            friend.discard();
            boolean dark = true;
            for (BlockPos q : BlockPos.iterate(was.add(-3, -1, -3), was.add(3, 4, 3))) {
                dark &= !rooms().getBlockState(q).isOf(Blocks.LIGHT);
            }
            check("bed: and leaves no light behind", dark);
            friend = null;
            // ---- blue fetches
            about(FoundEntity.class).stream().filter(f -> f.squaredDistanceTo(p) < 900.0).forEach(Entity::discard);
            FoundEntity coin = new FoundEntity(BedEntities.FOUND, rooms());
            Vec3d at = vec(72.0, 0.0, 154.0);
            coin.refreshPositionAndAngles(at.x, at.y, at.z, 0.0F, 0.0F);
            coin.lie(new ItemStack(BedItems.COIN, 3), false, run().count());
            rooms().spawnEntity(coin);
            rise(3);
            put(p, 64.0, 0.0, 154.0, 0.0F, 0.0F);
        });
        after(160, () -> {
            check("bed: a blue one fetches what lies about", friend != null && friend.temper() == FriendEntity.Temper.FETCHES && count(BedItems.COIN) == 3);
            rise(7);
            p.setHealth(10.0F);
            run().set(NightRun.Phase.DARK, 2000, 40.0F);
        });
        after(140, () -> {
            check("bed: a pink one is good to have near", friend != null && friend.temper() == FriendEntity.Temper.COMFORTS && p.getHealth() >= 12.0F);
            check("bed: and one of another colour plays", rise(4) != null && friend.temper() == FriendEntity.Temper.PLAYS);
            // ---- water
            p.getInventory().clear();
            friend.wash(p);
            ItemEntity left = about(ItemEntity.class).stream().filter(i -> i.getStack().isOf(BedItems.DRAWING)).findFirst().orElse(null);
            wet = left == null ? ItemStack.EMPTY : left.getStack().copy();
            check("bed: water washes a friend off, and the leaf stays", friend.isRemoved() && !wet.isEmpty());
            about(ItemEntity.class).forEach(Entity::discard);
            hold(wet.copy());
            click(at(66, -1, 156), Direction.UP);
            check("bed: tonight nobody stands up from it again", FriendEntity.of(p) == null && held().getCount() == 1);
            friend = null;
            rise(4);
            p.setSneaking(true);
            hold(ItemStack.EMPTY);
            touch(friend);
            p.setSneaking(false);
            check("bed: a friend is folded up again", friend.isRemoved() && count(BedItems.DRAWING) == 1);
            friend = null;
            LIVE.clear();
            // what is drawn is gone with the night
            p.getInventory().clear();
            p.getInventory().setStack(5, wet.copy());
            wax(Wax.YELLOW, 3.5, 0.0, 142.5, 90.0F, -10.0F);
            wax(Wax.BROWN, 3.0, 0.0, 144.5, 90.0F, 10.0F);
            int n = scribbles();
            check("bed: there is something drawn on the wall", n >= 2);
            up();
            sleep(p);
            Rooms.crawl(p, d().home());
        });
        after(330, () -> {
            check("bed: the next evening nothing of it is left", inRoom(p) && scribbles() == 0);
            hold(wet.copy());
            put(p, 66.0, 0.0, 154.0, 0.0F, 40.0F);
            click(at(66, -1, 156), Direction.UP);
            check("bed: and a friend who was washed off stands up again", FriendEntity.of(p) != null);
            about(FriendEntity.class).forEach(Entity::discard);
            up();
        });
        // ---- awake
        after(10, () -> {
            ServerWorld ow = DevBedDoor.overworld();
            p.getInventory().clear();
            BlockPos g = new BlockPos(14, DevBedDoor.ground(), 14);
            for (BlockPos q : BlockPos.iterate(g.add(-10, 0, -10), g.add(10, 6, 10))) {
                ow.setBlockState(q, Blocks.AIR.getDefaultState(), 2);
            }
            wall(ow, g.add(-2, 0, 0), 3, Blocks.STONE);
            stand(p, ow, g.getX() + 0.5, g.getY(), g.getZ() + 2.5, 180.0F, 10.0F);
            boolean three = wax(Wax.BLACK);
            boolean open = ow.getBlockState(g).isOf(Scribbles.HOLE) && ow.getBlockState(g.add(0, 1, -2)).isOf(Scribbles.HOLE);
            for (net.minecraft.nbt.NbtElement e : BedState.of(server).room(-1).getList("holes", net.minecraft.nbt.NbtElement.COMPOUND_TYPE)) {
                net.minecraft.nbt.NbtCompound h = (net.minecraft.nbt.NbtCompound)e;
                open &= h.getLong("until") - server.getOverworld().getTime() == Holes.LASTS_AWAKE;
                h.putLong("until", server.getOverworld().getTime());
            }
            check("bed: awake black goes three blocks deep and stays ten seconds", three && open && Holes.LASTS_AWAKE == 200 && Holes.DEEP_AWAKE == 3);
        });
        after(8, () -> {
            ServerWorld ow = DevBedDoor.overworld();
            BlockPos g = new BlockPos(14, DevBedDoor.ground(), 14);
            boolean whole = ow.getBlockState(g).isOf(Blocks.STONE) && ow.getBlockState(g.add(0, 1, -2)).isOf(Blocks.STONE);
            // a fourth block, and it is too thick
            wall(ow, g.add(-2, 0, 0), 4, Blocks.STONE);
            boolean four = wax(Wax.BLACK);
            wall(ow, g.add(-2, 0, 0), 4, Blocks.AIR);
            // a chest is not to be drawn away
            wall(ow, g.add(-2, 0, 0), 1, Blocks.STONE);
            ow.setBlockState(g.up(), Blocks.CHEST.getDefaultState());
            if (ow.getBlockEntity(g.up()) instanceof ChestBlockEntity c) {
                c.setStack(0, new ItemStack(Items.DIAMOND, 7));
            }
            boolean chest = wax(Wax.BLACK);
            check("bed: the wall comes back; four blocks are too many; and nothing that keeps something in it is ever drawn away", whole && !four && !chest && ow.getBlockState(g.up()).isOf(Blocks.CHEST)
                && ow.getBlockEntity(g.up()) instanceof ChestBlockEntity c && c.getStack(0).getCount() == 7);
            ow.setBlockState(g.up(), Blocks.OBSIDIAN.getDefaultState());
            ow.setBlockState(g, Blocks.BEDROCK.getDefaultState());
            check("bed: nor what cannot be broken", !wax(Wax.BLACK));
            wall(ow, g.add(-2, 0, 0), 1, Blocks.STONE);
            Scribbles.AWAKE = 100;
            check("bed: awake one draws too", wax(Wax.YELLOW, 0, 0, 0, 0, 0) | drawAwake(g));
            // who has been drawn stands up here too
            hold(DrawingItem.of(leaf(5, 24), "Dreamer"));
            stand(p, ow, g.getX() + 4.5, g.getY(), g.getZ() + 4.5, 0.0F, 40.0F);
            click(g.add(4, -1, 6), Direction.UP);
            check("bed: and a friend stands up", FriendEntity.of(p) != null);
        });
        after(130, () -> {
            ServerWorld ow = DevBedDoor.overworld();
            BlockPos g = new BlockPos(14, DevBedDoor.ground(), 14);
            int n = 0;
            for (BlockPos q : BlockPos.iterate(g.add(-6, 0, -6), g.add(6, 6, 6))) {
                n += ow.getBlockState(q).isOf(Scribbles.SCRIBBLE) ? 1 : 0;
            }
            check("bed: there what is drawn fades", n == 0);
            Scribbles.AWAKE = 3600;
            near(ow, FriendEntity.class, p.getPos(), 20.0).forEach(Entity::discard);
            wall(ow, g.add(-2, 0, 0), 4, Blocks.AIR);
        });
    }

    private static boolean drawAwake(BlockPos g) {
        ServerWorld ow = DevBedDoor.overworld();
        stand(p, ow, g.getX() + 0.5, g.getY(), g.getZ() + 3.0, 180.0F, 5.0F);
        boolean done = wax(Wax.YELLOW);
        int n = 0;
        for (BlockPos q : BlockPos.iterate(g.add(-6, 0, -6), g.add(6, 6, 6))) {
            n += ow.getBlockState(q).isOf(Scribbles.SCRIBBLE) ? 1 : 0;
        }
        return done && n == 1;
    }

    /** Tries to draw a hole out through the wall of the room, and through seven blocks of brick. True if either went. */
    private static boolean blackOutside() {
        boolean out = wax(Wax.BLACK, 3.0, 0.0, 142.5, 90.0F, 10.0F) && state(-1, 1, 142).isOf(Scribbles.HOLE);
        List<BlockPos> put = new ArrayList<>();
        for (BlockPos q : BlockPos.iterate(at(124, 0, 222), at(127, 2, 228))) {
            if (rooms().getBlockState(q).isAir()) {
                rooms().setBlockState(q, RED.getDefaultState());
                put.add(q.toImmutable());
            }
        }
        boolean thick = wax(Wax.BLACK, 125.5, 0.0, 230.5, 180.0F, 10.0F) && state(125, 0, 228).isOf(Scribbles.HOLE);
        put.forEach(q -> rooms().setBlockState(q, Blocks.AIR.getDefaultState(), 2));
        return out || thick;
    }

    private static int scribbles() {
        int n = 0;
        for (BlockPos q : BlockPos.iterate(at(0, 0, 136), at(2, 8, 147))) {
            BlockState s = rooms().getBlockState(q);
            n += Scribbles.isDrawn(s) ? 1 : 0;
        }
        return n;
    }
}
