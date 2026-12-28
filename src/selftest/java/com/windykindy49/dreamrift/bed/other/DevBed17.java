package com.windykindy49.dreamrift.bed.other;

import static com.windykindy49.dreamrift.DevBedDoor.after;
import static com.windykindy49.dreamrift.DevBedDoor.note;
import static com.windykindy49.dreamrift.bed.DevBedTest.*;
import static com.windykindy49.dreamrift.bed.other.DevOther.*;

import com.windykindy49.dreamrift.DevBedDoor;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.block.GlowStar;
import com.windykindy49.dreamrift.bed.block.Marks;
import com.windykindy49.dreamrift.bed.entity.BedEntities;
import com.windykindy49.dreamrift.bed.entity.PloughEntity;
import com.windykindy49.dreamrift.bed.entity.ShipEntity;
import com.windykindy49.dreamrift.bed.entity.StickerEntity;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.item.Toys5;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Room;
import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.block.CropBlock;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** b17: what one brings home from there. Stickers on a block and on a helmet; a page read aloud, a bookmark; the ship out of the bottle, stars, the shield that is a wall, the dinosaur that ploughs, jam. */
public final class DevBed17 {
    private static PloughEntity tin;
    private static ShipEntity aground;
    private static BlockPos field;
    private static float fear;

    private DevBed17() {
    }

    private static ServerWorld ow() {
        return DevBedDoor.overworld();
    }

    public static void script() {
        // ---- awake
        after(5, () -> {
            up();
            int y = DevBedDoor.ground();
            stand(p, ow(), 20.5, y, 20.5, 0.0F, 0.0F);
            p.getInventory().clear();
            BlockPos chest = new BlockPos(20, y, 23);
            ow().setBlockState(chest, Blocks.CHEST.getDefaultState());
            hold(Stickers.stack(14));
            // (whoever does not crouch opens it)
            p.setSneaking(true);
            boolean on = click(chest, Direction.NORTH).isAccepted();
            p.setSneaking(false);
            List<StickerEntity> there = near(ow(), StickerEntity.class, Vec3d.ofCenter(chest), 2.0);
            good("a sticker goes on a chest, on the side one means", on && there.size() == 1 && there.get(0).which() == 14 && there.get(0).side() == Direction.NORTH && held().isEmpty());
            hold(ItemStack.EMPTY);
            if (!there.isEmpty()) {
                p.attack(there.get(0));
            }
            good("a touch takes it off again", !there.isEmpty() && there.get(0).isRemoved() && Stickers.which(held()) == 14 && held().isOf(BedItems.STICKER));
            p.setSneaking(true);
            click(chest, Direction.UP);
            p.setSneaking(false);
            ow().setBlockState(chest, Blocks.AIR.getDefaultState());
        });
        after(60, () -> {
            List<ItemEntity> fell = near(ow(), ItemEntity.class, new Vec3d(20.5, DevBedDoor.ground(), 23.5), 4.0).stream().filter(e -> e.getStack().isOf(BedItems.STICKER)).toList();
            good("and when there is nothing under it any more, it falls", fell.size() == 1);
            fell.forEach(ItemEntity::discard);
            // ---- on what one wears
            p.getInventory().clear();
            ItemStack helmet = new ItemStack(Items.IRON_HELMET);
            p.getInventory().setStack(9, helmet);
            var screen = p.playerScreenHandler;
            for (int n : new int[]{3, 7, 21, 9}) {
                screen.setCursorStack(Stickers.stack(n));
                screen.onSlotClick(9, 1, SlotActionType.PICKUP, p);
                if (n != 9) {
                    good("a sticker goes on a helmet in the inventory", screen.getCursorStack().isEmpty());
                }
            }
            // (the fourth has changed places with the helmet, as things do that do not go together)
            ItemStack now = screen.getCursorStack().copy();
            note("on the helmet " + java.util.Arrays.toString(Stickers.on(now)) + ", in its place lies " + p.getInventory().getStack(9));
            good("three of them, and no more", now.isOf(Items.IRON_HELMET) && java.util.Arrays.equals(Stickers.on(now), new int[]{3, 7, 21}) && Stickers.which(p.getInventory().getStack(9)) == 9);
            screen.setCursorStack(ItemStack.EMPTY);
            p.getInventory().clear();
            p.getInventory().setStack(9, now.copy());
            p.getInventory().setStack(10, Stickers.stack(3));
            screen.setCursorStack(p.getInventory().removeStack(9));
            screen.onSlotClick(10, 1, SlotActionType.PICKUP, p);
            good("the last of them comes off again", java.util.Arrays.equals(Stickers.on(screen.getCursorStack()), new int[]{3, 7}) && p.getInventory().containsAny(s -> s.isOf(BedItems.STICKER) && Stickers.which(s) == 21));
            screen.setCursorStack(ItemStack.EMPTY);
            p.getInventory().clear();
            // (things that are worn lie in piles only in other mods)
            ItemStack pile = new ItemStack(Items.LEATHER_HELMET).copyWithCount(5), two = pile.copyWithCount(1);
            good("on one helmet a sticker goes, and on a pile of them it does not: it would be on each", !Stickers.stick(pile, 3) && Stickers.on(pile).length == 0 && Stickers.stick(two, 3) && Stickers.peel(two.copyWithCount(2)).isEmpty() && Stickers.which(Stickers.peel(two)) == 3);
            // ---- the ship
            int y = DevBedDoor.ground();
            for (BlockPos q : BlockPos.iterate(30, y - 2, 30, 40, y - 1, 40)) {
                ow().setBlockState(q, Blocks.WATER.getDefaultState());
            }
            stand(p, ow(), 35.5, y, 29.2, 0.0F, 35.0F);
            hold(new ItemStack(BedItems.SHIP));
            boolean out = use().isAccepted();
            List<ShipEntity> ships = near(ow(), ShipEntity.class, new Vec3d(35.5, y, 33.0), 6.0);
            good("on water the ship comes out of her bottle", out && ships.size() == 1 && held().isEmpty());
            if (!ships.isEmpty()) {
                ShipEntity s = ships.get(0);
                s.setStack(4, new ItemStack(Items.DIAMOND, 5));
                p.setSneaking(true);
                p.interact(s, Hand.MAIN_HAND);
                p.setSneaking(false);
                boolean in = s.isRemoved() && held().isOf(BedItems.SHIP);
                boolean spilt = !near(ow(), ItemEntity.class, s.getPos(), 5.0).isEmpty();
                use();
                ships = near(ow(), ShipEntity.class, new Vec3d(35.5, y, 33.0), 6.0);
                good("she goes back into it with her hold, and is loaded when she comes out again", in && !spilt && ships.size() == 1 && ships.get(0).getStack(4).isOf(Items.DIAMOND) && ships.get(0).getStack(4).getCount() == 5);
                ships.forEach(e -> {
                    e.clear();
                    e.discard();
                });
            }
            // (and one that lies on land for now)
            aground = new ShipEntity(BedEntities.SHIP, ow());
            aground.refreshPositionAndAngles(12.5, y, 12.5, 0.0F, 0.0F);
            ow().spawnEntity(aground);
            // ---- stars
            BlockPos beam = new BlockPos(22, y + 3, 22);
            ow().setBlockState(beam, Blocks.OAK_PLANKS.getDefaultState());
            hold(new ItemStack(BedItems.GLOW_STAR, 2));
            click(beam, Direction.DOWN);
            boolean hangs = ow().getBlockState(beam.down()).isOf(GlowStar.STAR) && ow().getBlockState(beam.down()).get(GlowStar.FACING) == Direction.DOWN && ow().getBlockState(beam.down()).getLuminance() == 7;
            ow().setBlockState(beam, Blocks.AIR.getDefaultState());
            good("a star is stuck to a ceiling and shines; without the ceiling it is gone", hangs && ow().getBlockState(beam.down()).isAir());
            p.getInventory().clear();
            // ---- the shield
            stand(p, ow(), 20.5, y, 20.5, 0.0F, 0.0F);
            p.setSneaking(true);
            double before = p.getAttackDistanceScalingFactor(null);
            hold(new ItemStack(BedItems.SHIELD));
            p.setCurrentHand(Hand.MAIN_HAND);
            double wall = p.getAttackDistanceScalingFactor(null);
            p.setSneaking(false);
            double stands = p.getAttackDistanceScalingFactor(null);
            p.stopUsingItem();
            note("seen from " + before + " crouching, " + wall + " behind the shield, " + stands + " standing with it");
            good("whoever crouches behind the shield is a wall; whoever stands there is not", wall < before * 0.2 && stands > 0.9);
            // ---- jam
            p.getInventory().clear();
            p.getHungerManager().setFoodLevel(2);
            ItemStack jar = new ItemStack(BedItems.JAM);
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 400));
            for (int i = 0; i < Toys5.Jam.SPOONS; i++) {
                jar = jar.finishUsing(ow(), p);
                if (i == 0) {
                    good("a spoon of jam feeds one, mends one, and takes away what one has caught", p.getHungerManager().getFoodLevel() == 7 && p.hasStatusEffect(StatusEffects.REGENERATION) && !p.hasStatusEffect(StatusEffects.POISON) && jar.isOf(BedItems.JAM));
                }
            }
            good("after eight of them the jar is empty", jar.isOf(Items.GLASS_BOTTLE));
            p.clearStatusEffects();
            // ---- he who ploughs
            field = new BlockPos(-30, y - 1, 30);
            for (BlockPos q : BlockPos.iterate(field.add(-3, 0, -3), field.add(3, 0, 30))) {
                ow().setBlockState(q, Blocks.GRASS_BLOCK.getDefaultState());
                ow().setBlockState(q.up(), Blocks.AIR.getDefaultState());
                ow().setBlockState(q.up(2), Blocks.AIR.getDefaultState());
            }
            ow().setBlockState(field.add(0, 1, 5), Blocks.GRASS.getDefaultState());
            for (int k = -1; k <= 1; k++) {
                ow().setBlockState(field.add(k, 0, 9), Blocks.FARMLAND.getDefaultState());
                ow().setBlockState(field.add(k, 1, 9), ((CropBlock)Blocks.WHEAT).withAge(7));
            }
            ow().setBlockState(field.add(1, 0, 13), Blocks.FARMLAND.getDefaultState());
            ow().setBlockState(field.add(1, 1, 13), Blocks.MELON_STEM.getDefaultState());
            for (int cz = field.getZ() - 3 >> 4; cz <= field.getZ() + 30 >> 4; cz++) {
                for (int cx = field.getX() - 3 >> 4; cx <= field.getX() + 3 >> 4; cx++) {
                    ow().setChunkForced(cx, cz, true);
                }
            }
            stand(p, ow(), field.getX() + 0.5, y, field.getZ() - 1.5, 0.0F, 60.0F);
            hold(new ItemStack(BedItems.PLOUGH));
            click(field, Direction.UP);
            List<PloughEntity> all = near(ow(), PloughEntity.class, Vec3d.ofCenter(field.up()), 3.0);
            tin = all.isEmpty() ? null : all.get(0);
            hold(ItemStack.EMPTY);
            if (tin != null) {
                touch(tin);
                touch(tin);
            }
            good("he is set down and wound", tin != null && tin.wound() == PloughEntity.WINDS / 3 * 2);
        });
        after(300, () -> {
            if (tin == null) {
                return;
            }
            int ploughed = 0, wide = 0;
            for (int z = 1; z <= 24; z++) {
                for (int x = -2; x <= 2; x++) {
                    boolean is = ow().getBlockState(field.add(x, 0, z)).isOf(Blocks.FARMLAND) || ow().getBlockState(field.add(x, 0, z)).isOf(Blocks.DIRT);           // (with no water near, some of it has dried up again by now)
                    ploughed += is ? 1 : 0;
                    wide += is && Math.abs(x) > 1 ? 1 : 0;
                }
            }
            aground.fallDistance = 12.0F;
            aground.move(net.minecraft.entity.MovementType.SELF, new Vec3d(0.0, -0.1, 0.0));
            good("a ship that comes down hard on land is whole", !aground.isRemoved() && aground.isOnGround() && aground.fallDistance == 0.0F);
            aground.discard();
            var corn = ow().getBlockState(field.add(0, 1, 9));
            int sheaves = near(ow(), ItemEntity.class, Vec3d.ofCenter(field.add(0, 1, 9)), 5.0).stream().filter(e -> e.getStack().isOf(Items.WHEAT)).mapToInt(e -> e.getStack().getCount()).sum();
            note("ploughed " + ploughed + " places, " + wide + " of them beside the way; he stands " + (tin.getZ() - field.getZ()) + " blocks on; sheaves " + sheaves + ", the corn " + corn);
            good("behind him lies ploughed land three wide", ploughed >= 60 && wide == 0 && tin.getZ() - field.getZ() > 24.0);
            good("and what somebody has planted there he goes over and leaves standing", ow().getBlockState(field.add(1, 1, 13)).isOf(Blocks.MELON_STEM));
            good("the ripe corn he has cut and sown again", corn.getBlock() instanceof CropBlock c && c.getAge(corn) < 7 && sheaves >= 3);
            p.setSneaking(true);
            stand(p, ow(), tin.getX(), tin.getY(), tin.getZ() - 1.5, 0.0F, 0.0F);
            hold(ItemStack.EMPTY);
            touch(tin);
            p.setSneaking(false);
            good("and he is taken up again", tin.isRemoved() && held().isOf(BedItems.PLOUGH));
            for (int cz = field.getZ() - 3 >> 4; cz <= field.getZ() + 30 >> 4; cz++) {
                for (int cx = field.getX() - 3 >> 4; cx <= field.getX() + 3 >> 4; cx++) {
                    ow().setChunkForced(cx, cz, Math.abs(cx) <= 2 && Math.abs(cz) <= 2);
                }
            }
            p.getInventory().clear();
        });
        // ---- under the bed
        into(8);
        after(20, () -> {
            quiet();
            run().set(NightRun.Phase.DARK, 1200, 50.0F);
            put(p, Room.BED_X1 + 5.0, 0.0, Room.BED_Z0 + 20.0, 90.0F, 0.0F);
            hold(new ItemStack(BedItems.PAGE, 2));
            good("by the bed one begins to read", use().isAccepted() && p.isUsingItem());
            fear = run().fear();
            held().finishUsing(rooms(), p);
            note("read: fear " + fear + " -> " + run().fear());
            good("a page read aloud by the bed takes some of the fear away, and is worn out", fear - run().fear() > Toys5.TAKES - 1.0F && held().getCount() == 1 && deed(p, "read_aloud"));
            p.stopUsingItem();
            put(p, 150.0, 0.0, 100.0, 90.0F, 0.0F);
            good("a long way off nobody would hear it", !use().isAccepted() && !p.isUsingItem());
            bare(118, 0, 48, 124, 3, 54);
            put(p, 121.5, 0.0, 49.5, 0.0F, 60.0F);
            hold(new ItemStack(BedItems.BOOKMARK));
            boolean laid = click(at(121, -1, 51), Direction.UP).isAccepted();
            good("a bookmark is laid on the floor", laid && state(121, 0, 51).isOf(Marks.MARK) && held().isEmpty());
            Rooms.leave(p);
        });
        after(20, () -> {
            good("one goes out", !inRoom(p));
            Rooms.crawl(p, d().home());
        });
        till("in again", () -> inRoom(p));
        after(10, () -> {
            Vec3d l = Rooms.local(p.getPos());
            note("in by the bookmark at " + l);
            good("and comes in where the bookmark lies", l.distanceTo(new Vec3d(121.5, 0.0, 51.5)) < 1.0);
            rooms().breakBlock(at(121, 0, 51), true, p);
            Marks.MARK.onBreak(rooms(), at(121, 0, 51), Marks.MARK.getDefaultState(), p);
            Rooms.leave(p);
        });
        after(20, () -> Rooms.crawl(p, d().home()));
        till("in once more", () -> inRoom(p));
        after(10, () -> {
            Vec3d l = Rooms.local(p.getPos());
            good("without it one comes in where everybody does", l.distanceTo(new Vec3d(Room.ENTRY[0], Room.ENTRY[1], Room.ENTRY[2])) < 1.0);
        });
    }
}
