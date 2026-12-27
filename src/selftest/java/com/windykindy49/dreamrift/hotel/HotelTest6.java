package com.windykindy49.dreamrift.hotel;

import static com.windykindy49.dreamrift.DevSelfTest.Y;
import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.ow;
import static com.windykindy49.dreamrift.DevSelfTest.until;
import static com.windykindy49.dreamrift.hotel.HotelTests.guest;
import static com.windykindy49.dreamrift.hotel.HotelTests.hold;
import static com.windykindy49.dreamrift.hotel.HotelTests.server;

import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Slumber;
import com.windykindy49.dreamrift.hotel.block.Fittings;
import com.windykindy49.dreamrift.hotel.block.Furniture;
import com.windykindy49.dreamrift.hotel.block.HotelDoorBlock;
import com.windykindy49.dreamrift.hotel.block.HotelLamp;
import com.windykindy49.dreamrift.hotel.entity.HotelSeatEntity;
import com.windykindy49.dreamrift.hotel.waking.Bell;
import com.windykindy49.dreamrift.hotel.waking.Locks;
import com.windykindy49.dreamrift.hotel.waking.QuietRooms;
import com.windykindy49.dreamrift.hotel.waking.Waking;
import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.recipe.CraftingRecipe;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.RecipeType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.state.property.Properties;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** What comes home from the hotel, in the waking world: each thing and each block that does something, does it. */
final class HotelTest6 {
    private static final BlockPos O = new BlockPos(0, Y, -40);
    private static HotelBot nora;
    private static ZombieEntity zombie;
    private static SheepEntity sheep;
    private static BlockPos door, at;
    private static int was;

    private HotelTest6() {
    }

    private static Block b(String name) {
        return Registries.BLOCK.get(Dreamrift.id("hotel_" + name));
    }

    private static void set(BlockPos p, BlockState s) {
        ow.setBlockState(p, s, Block.NOTIFY_ALL);
    }

    /** A clean stone floor with nothing on it. */
    private static void clean() {
        // (the blocks first: a chest that is taken away spills what was in it)
        for (BlockPos p : BlockPos.iterate(O.add(-9, -1, -9), O.add(9, 6, 9))) {
            ow.setBlockState(p, p.getY() < O.getY() ? Blocks.STONE.getDefaultState() : Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
        }
        for (Entity e : ow.getEntitiesByClass(Entity.class, new Box(O).expand(16.0), e -> !(e instanceof net.minecraft.entity.player.PlayerEntity))) {
            e.discard();
        }
        nora.p.stopRiding();
        nora.p.setSneaking(false);
        nora.p.getInventory().clear();
        nora.p.clearStatusEffects();
        nora.p.setHealth(20.0F);
        nora.moveTo(Vec3d.ofBottomCenter(O), 0.0F, 0.0F);
    }

    /** A right click on the north side of a block, at a place on it. */
    private static boolean poke(BlockPos p, Direction side, double x, double y, double z) {
        BlockHitResult hit = new BlockHitResult(new Vec3d(p.getX() + x, p.getY() + y, p.getZ() + z), side, p, false);
        return nora.p.interactionManager.interactBlock(nora.p, ow, nora.p.getMainHandStack(), Hand.MAIN_HAND, hit).isAccepted();
    }

    private static void number(BlockPos p, String n) {
        PacketByteBuf all = new PacketByteBuf(Unpooled.buffer());
        all.writeBlockPos(p);
        all.writeString(n);
        nora.p.networkHandler.onCustomPayload(new CustomPayloadC2SPacket(HotelNet.NUMBER_SET, all));
    }

    private static List<ItemStack> lying() {
        List<ItemStack> out = new ArrayList<>();
        for (ItemEntity e : ow.getEntitiesByClass(ItemEntity.class, new Box(O).expand(12.0), e -> true)) {
            out.add(e.getStack());
        }
        return out;
    }

    private static ZombieEntity zombie(BlockPos p) {
        ZombieEntity z = EntityType.ZOMBIE.create(ow);
        z.refreshPositionAndAngles(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0.0F, 0.0F);
        z.setPersistent();
        z.equipStack(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
        z.setAttacker(null);
        ow.spawnEntity(z);
        return z;
    }

    static void script() {
        after(2, () -> {
            nora = guest("Nora", false);
            DevSelfTest.night();
            clean();
        });

        // ------------------------------------------------------------------------------------------------ the bell
        after(5, () -> {
            at = O.add(2, 0, 0);
            set(at, HotelBlocks.BELL.getDefaultState());
            zombie = zombie(O.add(5, 0, 2));
            zombie.setTarget(nora.p);
            sheep = EntityType.SHEEP.create(ow);
            sheep.refreshPositionAndAngles(O.getX() - 2.5, Y, O.getZ() + 2.5, 0.0F, 0.0F);
            ow.spawnEntity(sheep);
            Slumber.sleep(sheep, 2000);
        });
        after(3, () -> {
            check("a sheep sleeps and a zombie is after somebody", Slumber.sleeps(sheep) && zombie.getTarget() == nora.p);
            nora.use(at);
            check("rung, the bell makes the zombie forget whom it was after", zombie.getTarget() == null && Bell.minds(zombie));
            check("and wakes the sheep", !Slumber.sleeps(sheep));
        });
        after(40, () -> check("for as long as it listens it has no mind for a quarry", zombie.getTarget() == null && Waking.blind(zombie, nora.p)));
        until("four seconds, and it remembers what it is", 400, () -> !Bell.minds(zombie) && zombie.getTarget() == nora.p);
        after(1, () -> {
            // (while it had no mind for anybody it may have strolled out of earshot)
            zombie.refreshPositionAndAngles(at.getX() + 3.5, Y, at.getZ() + 1.5, 0.0F, 0.0F);
            zombie.setTarget(nora.p);
            set(at.east(), Blocks.REDSTONE_BLOCK.getDefaultState());
            check("redstone rings it too", ow.getBlockState(at).get(Fittings.DeskBell.POWERED) && zombie.getTarget() == null);
        });

        // ------------------------------------------------------------------------------------------------ signs
        after(2, () -> {
            clean();
            // a room of stone, five by five within, with a door to the north
            for (BlockPos p : BlockPos.iterate(O.add(-3, 0, 2), O.add(3, 3, 8))) {
                boolean wall = p.getX() == O.getX() - 3 || p.getX() == O.getX() + 3 || p.getZ() == O.getZ() + 2 || p.getZ() == O.getZ() + 8 || p.getY() == O.getY() + 3;
                set(p.toImmutable(), wall ? Blocks.STONE_BRICKS.getDefaultState() : Blocks.AIR.getDefaultState());
            }
            door = O.add(0, 0, 2);
            BlockState d = Blocks.OAK_DOOR.getDefaultState().with(DoorBlock.FACING, Direction.SOUTH);
            ow.setBlockState(door, d, Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            ow.setBlockState(door.up(), d.with(DoorBlock.HALF, DoubleBlockHalf.UPPER), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            hold(nora, new ItemStack(HotelItems.SIGN, 2));
            nora.moveTo(Vec3d.ofBottomCenter(door.north(2)), 0.0F, 0.0F);
            nora.use(door.up());
            check("a sign hangs on an oak door", !ow.getEntitiesByType(HotelEntities.SIGN, e -> e.door().equals(door)).isEmpty() && nora.count(HotelItems.SIGN) == 1);
            nora.use(door);
            check("and no second one beside it", ow.getEntitiesByType(HotelEntities.SIGN, e -> true).size() == 1 && nora.count(HotelItems.SIGN) == 1);
            nora.moveTo(Vec3d.ofBottomCenter(O.add(0, 0, 5)), 0.0F, 0.0F);
            zombie = zombie(O.add(0, 0, -2));
            zombie.setTarget(nora.p);
        });
        after(60, () -> {
            Dreamrift.LOG.info("SELFTEST note: behind the sign: unseen {}, after {}, quiet {} {}, the zombie at {} for {}, Nora at {}", QuietRooms.undisturbed(nora.p, zombie), zombie.getTarget(), QuietRooms.quiet(ow, door),
                QuietRooms.quiet(ow, door.up()), zombie.getPos(), zombie.age, nora.p.getPos());
            check("behind \"Do not disturb\" nobody is looked for from outside", QuietRooms.undisturbed(nora.p, zombie) && zombie.getTarget() == null && QuietRooms.quiet(ow, door) && QuietRooms.quiet(ow, door.up()));
            zombie.refreshPositionAndAngles(O.getX() + 1.5, Y, O.getZ() + 6.5, 0.0F, 0.0F);
        });
        after(3, () -> {
            check("but whoever is in the room himself sees one", !QuietRooms.undisturbed(nora.p, zombie));
            zombie.discard();
            set(O.add(2, 0, 7), Blocks.CHEST.getDefaultState());
            // turned over: "please make up the room"
            Entity sign = ow.getEntitiesByType(HotelEntities.SIGN, e -> true).get(0);
            hold(nora, ItemStack.EMPTY);
            nora.p.getInventory().clear();
            sign.interact(nora.p, Hand.MAIN_HAND);
            check("a hand takes the sign off", ow.getEntitiesByType(HotelEntities.SIGN, Entity::isAlive).isEmpty() && nora.count(HotelItems.SIGN) == 1);
            HotelTests.take(nora, HotelItems.SIGN);
            nora.p.getMainHandStack().use(ow, nora.p, Hand.MAIN_HAND);
            check("in the hand it is turned over", Things.Sign.tidy(nora.p.getMainHandStack()));
            nora.moveTo(Vec3d.ofBottomCenter(door.north(2)), 0.0F, 0.0F);
            nora.use(door.up());
            for (int i = 0; i < 3; i++) {
                ItemEntity e = new ItemEntity(ow, O.getX() + 0.5 - i, Y + 0.2, O.getZ() + 5.5, new ItemStack(Items.COBBLESTONE, 40));
                e.setVelocity(0.0, 0.0, 0.0);
                ow.spawnEntity(e);
            }
        });
        until("a room is made up", 300, () -> lying().isEmpty());
        after(1, () -> {
            check("all of it is in the chest", ow.getBlockEntity(O.add(2, 0, 7)) instanceof ChestBlockEntity c && c.count(Items.COBBLESTONE) == 120);
            // a hole in the wall: this is no room
            set(O.add(3, 1, 5), Blocks.AIR.getDefaultState());
            QuietRooms.changed(ow, door);
            ItemEntity e = new ItemEntity(ow, O.getX() + 0.5, Y + 0.2, O.getZ() + 5.5, new ItemStack(Items.DIRT, 3));
            e.setVelocity(0.0, 0.0, 0.0);
            ow.spawnEntity(e);
        });
        after(120, () -> check("what is not shut off is no room, and nobody makes it up", lying().size() == 1));

        // ------------------------------------------------------------------------------------------------ numbers
        after(2, () -> {
            clean();
            at = O.add(3, 0, 0);
            BlockState d = HotelBlocks.DOOR_NAVY.getDefaultState().with(DoorBlock.FACING, Direction.EAST);
            ow.setBlockState(at, d, Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            ow.setBlockState(at.up(), d.with(DoorBlock.HALF, DoubleBlockHalf.UPPER), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            hold(nora, new ItemStack(HotelItems.DIGIT, 10));
            nora.heard.remove("hotel_number");
            nora.use(at);
            check("digits held to a door ask for a number", nora.word("hotel_number") != null);
            number(at, "13x07");
        });
        after(2, () -> {
            check("four of them, and what is no digit is left out", ow.getBlockEntity(at) instanceof HotelDoorBlock.Entity e && e.number.equals("1307") && nora.count(HotelItems.DIGIT) == 6);
            hold(nora, ItemStack.EMPTY);
            nora.use(at);
            check("an empty hand opens it as any door", ow.getBlockState(at).get(DoorBlock.OPEN) && ow.getBlockState(at.up()).get(DoorBlock.OPEN));
            ow.breakBlock(at, true);
            ItemStack s = lying().stream().filter(x -> x.getItem() instanceof BlockItem).findFirst().orElse(ItemStack.EMPTY);
            check("broken, it keeps its number", s.isOf(HotelBlocks.DOOR_NAVY.asItem()) && BlockItem.getBlockEntityNbt(s) != null && BlockItem.getBlockEntityNbt(s).getString("Number").equals("1307") && lying().stream().filter(x -> x.isOf(s.getItem())).count() == 1);
            clean();
            hold(nora, s.copy());
            set(O.add(3, -1, 0), Blocks.STONE.getDefaultState());
            nora.moveTo(Vec3d.ofBottomCenter(O.add(1, 0, 0)), -90.0F, 0.0F);
            poke(O.add(3, -1, 0), Direction.UP, 0.5, 1.0, 0.5);
            check("and has it when it is set down again", ow.getBlockEntity(O.add(3, 0, 0)) instanceof HotelDoorBlock.Entity e && e.number.equals("1307"));
            ItemStack plain = new ItemStack(HotelBlocks.DOOR_CREAM);
            ow.setBlockState(O.add(-3, 0, 0), HotelBlocks.DOOR_CREAM.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            ow.breakBlock(O.add(-3, 0, 0), true);
            check("one without a number lies in a heap with new ones", lying().stream().anyMatch(x -> ItemStack.canCombine(x, plain)));
        });

        // ------------------------------------------------------------------------------------------------ the lamp that knows
        after(2, () -> {
            clean();
            for (BlockPos p : BlockPos.iterate(O.add(-2, 0, 2), O.add(2, 3, 2))) {
                set(p.toImmutable(), Blocks.STONE_BRICKS.getDefaultState());
            }
            BlockState d = HotelBlocks.DOOR_MAHOGANY.getDefaultState().with(DoorBlock.FACING, Direction.SOUTH);
            ow.setBlockState(O.add(0, 0, 2), d, Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            ow.setBlockState(O.add(0, 1, 2), d.with(DoorBlock.HALF, DoubleBlockHalf.UPPER), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            at = O.add(0, 2, 1);
            set(at, HotelBlocks.DOOR_LAMP.getDefaultState().with(Furniture.FACING, Direction.NORTH));
        });
        after(30, () -> {
            check("the lamp over a door is dark while there is nobody behind it", !ow.getBlockState(at).get(HotelLamp.LIT) && ow.getEmittedRedstonePower(at, Direction.UP) == 0);
            sheep = EntityType.SHEEP.create(ow);
            sheep.setAiDisabled(true);
            sheep.refreshPositionAndAngles(O.getX() + 0.5, Y, O.getZ() + 5.5, 0.0F, 0.0F);
            ow.spawnEntity(sheep);
        });
        after(30, () -> {
            check("and burns, and gives a signal, when there is", ow.getBlockState(at).get(HotelLamp.LIT) && ow.getEmittedRedstonePower(at, Direction.UP) == 15);
            sheep.discard();
        });
        after(30, () -> check("until they are gone", !ow.getBlockState(at).get(HotelLamp.LIT)));

        // ------------------------------------------------------------------------------------------------ paper, lamps, cloth
        after(2, () -> {
            clean();
            at = O.add(2, 0, 0);
            Block paper = HotelBlocks.WALLPAPERS.get("moth_purple");
            set(at, paper.getDefaultState());
            hold(nora, new ItemStack(Items.SHEARS));
            nora.use(at);
            check("shears tear wallpaper", ow.getBlockState(at).get(Fittings.Wallpaper.TORN));
            hold(nora, new ItemStack(Items.PAPER, 2));
            nora.use(at);
            check("and a sheet of paper mends it", !ow.getBlockState(at).get(Fittings.Wallpaper.TORN) && nora.p.getMainHandStack().getCount() == 1);
            set(at, HotelBlocks.TABLE_LAMP.getDefaultState());
            hold(nora, new ItemStack(Items.CYAN_DYE, 1));
            nora.use(at);
            check("a lamp takes a dye", ow.getBlockState(at).get(Furniture.COLOR) == DyeColor.CYAN && nora.p.getMainHandStack().isEmpty());
            nora.use(at);
            check("and is put out by hand", !ow.getBlockState(at).get(HotelLamp.LIT) && ow.getBlockState(at).getLuminance() == 0);
            ItemStack picked = ow.getBlockState(at).getBlock().getPickStack(ow, at, ow.getBlockState(at));
            check("its colour is known in the pocket", Furniture.Coloured.color(picked) == DyeColor.CYAN && Furniture.Coloured.color(new ItemStack(HotelBlocks.TABLE_LAMP)) == DyeColor.WHITE
                && Furniture.Coloured.color(Furniture.Coloured.dyed(new ItemStack(HotelBlocks.TABLE_LAMP), DyeColor.RED)) == DyeColor.RED);
            ow.breakBlock(at, true);
            check("and keeps it when it is broken", lying().stream().anyMatch(s -> s.isOf(HotelBlocks.TABLE_LAMP.asItem()) && Furniture.Coloured.color(s) == DyeColor.CYAN));
            clean();
            // six pieces of curtain are one curtain
            for (BlockPos p : BlockPos.iterate(O.add(-1, 0, 2), O.add(1, 1, 2))) {
                set(p.toImmutable().south(), Blocks.GLASS.getDefaultState());
                set(p.toImmutable(), HotelBlocks.CURTAIN.getDefaultState().with(Furniture.FACING, Direction.NORTH));
            }
            boolean open = ow.getBlockState(O.add(0, 0, 2)).get(Furniture.OPEN);
            hold(nora, ItemStack.EMPTY);
            nora.use(O.add(1, 1, 2));
            check("a curtain is drawn whole", BlockPos.stream(O.add(-1, 0, 2), O.add(1, 1, 2)).allMatch(p -> ow.getBlockState(p).get(Furniture.OPEN) != open));
            hold(nora, new ItemStack(Items.LIME_DYE));
            nora.use(O.add(-1, 0, 2));
            check("and dyed whole", BlockPos.stream(O.add(-1, 0, 2), O.add(1, 1, 2)).allMatch(p -> ow.getBlockState(p).get(Furniture.COLOR) == DyeColor.LIME) && nora.p.getMainHandStack().isEmpty());
            check("steps on a runner are not heard", HotelBlocks.RUNNERS.get(DyeColor.RED).getDefaultState().isIn(BlockTags.DAMPENS_VIBRATIONS));
        });

        // ------------------------------------------------------------------------------------------------ to sit, to hide, to keep
        after(2, () -> {
            clean();
            at = O.add(2, 0, 0);
            set(at, HotelBlocks.ARMCHAIR.getDefaultState().with(Furniture.FACING, Direction.WEST));
            hold(nora, new ItemStack(Items.RED_CARPET));
            nora.use(at);
            check("a red carpet over an armchair is a blanket", ow.getBlockState(at).get(Furniture.Armchair.PLAID) && nora.p.getMainHandStack().isEmpty());
            nora.use(at);
            check("one sits down in it", nora.p.getVehicle() instanceof HotelSeatEntity s && s.blanket() && s.kind() == HotelSeatEntity.CHAIR);
        });
        after(5, () -> {
            nora.p.stopRiding();
            ow.breakBlock(at, true);
            check("broken, it gives back the blanket as well", lying().stream().anyMatch(s -> s.isOf(Items.RED_CARPET)) && lying().stream().anyMatch(s -> ItemStack.canCombine(s, new ItemStack(HotelBlocks.ARMCHAIR))));
        });
        after(20, () -> {
            check("nobody's seat is left behind", ow.getEntitiesByType(HotelEntities.SEAT, Entity::isAlive).isEmpty());
            clean();
            at = O.add(2, 0, 0);
            BlockState w = HotelBlocks.WARDROBE.getDefaultState().with(Furniture.FACING, Direction.WEST);
            ow.setBlockState(at, w, Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            ow.setBlockState(at.up(), w.with(Furniture.HALF, DoubleBlockHalf.UPPER), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            zombie = zombie(O.add(-6, 0, 0));
            nora.p.setSneaking(true);
            hold(nora, ItemStack.EMPTY);
            nora.use(at);
        });
        after(30, () -> {
            check("crouching one steps into a wardrobe", nora.p.getVehicle() instanceof HotelSeatEntity s && s.kind() == HotelSeatEntity.WARDROBE && Waking.hidden(nora.p));
            check("and is not seen in it", Waking.blind(zombie, nora.p) && zombie.getTarget() == null);
            nora.p.stopRiding();
            nora.p.setSneaking(false);
            zombie.discard();
            check("upright one looks what is in it", nora.use(at) && nora.p.currentScreenHandler != nora.p.playerScreenHandler);
            nora.p.closeHandledScreen();
            int[] rows = {9, 18, 9, 18, 27};
            Block[] keeps = {HotelBlocks.NIGHTSTAND, HotelBlocks.DRESSER, HotelBlocks.SUITCASE_SMALL, HotelBlocks.SUITCASE_MEDIUM, HotelBlocks.SUITCASE_LARGE};
            boolean all = ow.getBlockEntity(at) instanceof Inventory i && i.size() == 27;
            for (int k = 0; k < keeps.length; k++) {
                set(O.add(-4 + k, 0, -4), keeps[k].getDefaultState());
                all &= ow.getBlockEntity(O.add(-4 + k, 0, -4)) instanceof Inventory i && i.size() == rows[k];
            }
            check("everything that keeps things keeps as many as the book says", all);
            set(O.add(-4, 1, -4), Blocks.HOPPER.getDefaultState());
            ((Inventory)ow.getBlockEntity(O.add(-4, 1, -4))).setStack(0, new ItemStack(Items.STICK, 3));
        });
        until("a hopper finds its way into a nightstand", 80, () -> ((Inventory)ow.getBlockEntity(O.add(-4, 0, -4))).count(new HashSet<>(Set.of(Items.STICK)).iterator().next()) == 3);
        after(1, () -> {
            clean();
            at = O.add(0, 1, 2);
            set(at.south(), Blocks.STONE.getDefaultState());
            set(at, HotelBlocks.KEY_RACK.getDefaultState().with(Furniture.FACING, Direction.NORTH));
            hold(nora, new ItemStack(Items.TRIPWIRE_HOOK, 5));
            poke(at, Direction.NORTH, 0.9, 0.9, 0.95);
            poke(at, Direction.NORTH, 0.1, 0.1, 0.95);
            Fittings.Hooks h = (Fittings.Hooks)ow.getBlockEntity(at);
            check("on a key rack each hook takes one", h.items.get(0).getCount() == 1 && h.items.get(8).getCount() == 1 && h.items.stream().filter(s -> !s.isEmpty()).count() == 2 && nora.p.getMainHandStack().getCount() == 3);
            hold(nora, ItemStack.EMPTY);
            poke(at, Direction.NORTH, 0.9, 0.9, 0.95);
            check("and gives it back to an empty hand", h.items.get(0).isEmpty() && nora.count(Items.TRIPWIRE_HOOK) == 4);
        });

        // ------------------------------------------------------------------------------------------------ drinks, music, weather
        after(2, () -> {
            clean();
            at = O.add(2, 0, 0);
            BlockState v = HotelBlocks.VENDING.getDefaultState().with(Furniture.FACING, Direction.WEST);
            ow.setBlockState(at, v, Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            ow.setBlockState(at.up(), v.with(Furniture.HALF, DoubleBlockHalf.UPPER), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            hold(nora, new ItemStack(Items.GOLD_NUGGET, 2));
            nora.use(at);
        });
        after(2, () -> {
            check("the machine pours a cup for a nugget", nora.p.getMainHandStack().getCount() == 1 && lying().stream().filter(s -> s.isOf(HotelItems.TEA) || s.isOf(HotelItems.COCOA)).count() == 1);
            clean();
            nora.p.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(StatusEffects.DARKNESS, 200));
            new ItemStack(HotelItems.COCOA).finishUsing(ow, nora.p);
            check("cocoa clears the sight and heals a little", !nora.p.hasStatusEffect(StatusEffects.DARKNESS) && nora.p.hasStatusEffect(StatusEffects.REGENERATION));
            at = O.add(2, 0, 0);
            set(at, HotelBlocks.TEA_SET.getDefaultState());
            nora.p.getHungerManager().setFoodLevel(10);
            nora.use(at);
            check("a cup of tea from the service", nora.p.getHungerManager().getFoodLevel() == 12 && !ow.getBlockState(at).get(Fittings.TeaSet.FULL));
            ow.getBlockState(at).randomTick(ow, at, ow.random);
            check("which is filled again after a while", ow.getBlockState(at).get(Fittings.TeaSet.FULL));
            BlockState piano = HotelBlocks.PIANO.getDefaultState().with(Furniture.FACING, Direction.NORTH);
            check("a piano has twenty-four keys, the lowest on the left", Fittings.Piano.key(piano.with(Furniture.PART, Furniture.Part.LEFT), BlockPos.ORIGIN, new Vec3d(0.99, 0.8, 0.1)) == 0
                && Fittings.Piano.key(piano.with(Furniture.PART, Furniture.Part.RIGHT), BlockPos.ORIGIN, new Vec3d(0.01, 0.8, 0.1)) == 23);
        });

        // ------------------------------------------------------------------------------------------------ what is worn and carried
        after(2, () -> {
            clean();
            check("one is noticed as anybody is", Waking.noticed(nora.p) == 1.0);
            nora.p.getInventory().insertStack(new ItemStack(HotelItems.LIGHTER));
            check("with the lighter from twice as far", Waking.noticed(nora.p) == 2.0);
            nora.p.getInventory().clear();
            nora.p.equipStack(EquipmentSlot.FEET, new ItemStack(HotelItems.SLIPPERS));
            check("in slippers from a fifth less far, and one's steps give no sign", Waking.noticed(nora.p) == 0.8 && Things.Worn.quiet(nora.p));
            at = O.add(2, 0, 0);
            set(at, Blocks.CAMPFIRE.getDefaultState().with(Properties.LIT, false));
            hold(nora, new ItemStack(HotelItems.LIGHTER));
            nora.use(at);
            check("the lighter lights a campfire, and does not wear out", ow.getBlockState(at).get(Properties.LIT) && nora.count(HotelItems.LIGHTER) == 1 && !new ItemStack(HotelItems.LIGHTER).isDamageable());
            BlockState iron = Blocks.IRON_DOOR.getDefaultState().with(DoorBlock.FACING, Direction.EAST);
            set(at, Blocks.AIR.getDefaultState());
            ow.setBlockState(at, iron, Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            ow.setBlockState(at.up(), iron.with(DoorBlock.HALF, DoubleBlockHalf.UPPER), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            sheep = EntityType.SHEEP.create(ow);
            sheep.refreshPositionAndAngles(O.getX() - 6.5, Y, O.getZ() + 6.5, 0.0F, 0.0F);
            ow.spawnEntity(sheep);
            Slumber.sleep(sheep, 2000);
            hold(nora, new ItemStack(HotelItems.HAIRPIN));
            nora.use(at);
            check("a hairpin opens an iron door, and stays whole", ow.getBlockState(at).get(DoorBlock.OPEN) && nora.count(HotelItems.HAIRPIN) == 1);
        });
        after(3, () -> {
            check("but it is heard, and the sheep wakes", !Slumber.sleeps(sheep));
            nora.p.getItemCooldownManager().remove(HotelItems.HAIRPIN);
            at = O.add(0, 0, 3);
            set(at, Blocks.CHEST.getDefaultState());
            net.minecraft.nbt.NbtCompound n = ow.getBlockEntity(at).createNbt();
            n.putString("Lock", "nobody");
            ow.getBlockEntity(at).readNbt(n);
            ChestBlockEntity c = (ChestBlockEntity)ow.getBlockEntity(at);
            boolean before = Locks.locked(c);
            nora.use(at);
            check("and it opens a locked chest", before && !Locks.locked(c));
            // from ten blocks up under an umbrella
            nora.p.getInventory().clear();
            hold(nora, new ItemStack(HotelItems.UMBRELLA));
            nora.p.refreshPositionAndAngles(O.getX() + 0.5, Y + 30.0, O.getZ() + 0.5, 0.0F, 0.0F);
            nora.p.setOnGround(false);
            nora.p.setSprinting(true);
        });
        until("an umbrella lets one down gently", 60, () -> {
            nora.p.setVelocity(0.0, -0.5, 0.0);
            nora.p.setOnGround(false);
            nora.p.age += 0;
            nora.p.getMainHandStack().inventoryTick(ow, nora.p, 8, true);
            return nora.p.hasStatusEffect(StatusEffects.SLOW_FALLING);
        });
        after(1, () -> {
            check("and nobody runs with one", !nora.p.isSprinting());
            clean();
        });

        // ------------------------------------------------------------------------------------------------ recipes
        after(2, () -> {
            int n = 0;
            List<String> bad = new ArrayList<>();
            for (CraftingRecipe r : server.getRecipeManager().listAllOfType(RecipeType.CRAFTING)) {
                if (!r.getId().getNamespace().equals("dreamrift") || !r.getId().getPath().startsWith("hotel_")) {
                    continue;
                }
                n++;
                CraftingInventory grid = new CraftingInventory(new PlayerScreenHandler(new net.minecraft.entity.player.PlayerInventory(nora.p), false, nora.p), 3, 3);
                List<Ingredient> all = r.getIngredients();
                int wide = r instanceof net.minecraft.recipe.ShapedRecipe s ? s.getWidth() : 3;
                ItemStack plan = ItemStack.EMPTY;
                for (int i = 0; i < all.size(); i++) {
                    ItemStack[] can = all.get(i).getMatchingStacks();
                    if (can.length > 0) {
                        ItemStack one = can[0].copy();
                        grid.setStack(i / wide * 3 + i % wide, one);
                        plan = one.getItem() instanceof Things.Plan ? one : plan;
                    }
                }
                ItemStack wanted = plan;
                // (three suitcases one upon another are a pile of luggage without a drawing)
                boolean without = r.getId().getPath().equals("hotel_luggage");
                if (plan.isEmpty() != without || !r.matches(grid, ow) || r.craft(grid, ow.getRegistryManager()).isEmpty()) {
                    bad.add(r.getId().getPath() + " is not made");
                } else if (!without && r.getRemainder(grid).stream().noneMatch(s -> s.isOf(wanted.getItem()))) {
                    bad.add(r.getId().getPath() + " uses up its drawing");
                }
                List<CraftingRecipe> same = server.getRecipeManager().getAllMatches(RecipeType.CRAFTING, grid, ow);
                if (same.size() != 1) {
                    bad.add(r.getId().getPath() + " is made of the same as " + same.stream().map(q -> q.getId().toString()).toList());
                }
            }
            bad.forEach(t -> Dreamrift.LOG.error("SELFTEST note: " + t));
            check("each of the " + n + " recipes of the hotel makes its thing, and gives the drawing back if it takes one", n > 150 && bad.isEmpty());
            // what stands in a room can be had at home, but for what belongs to the dream alone
            Set<Item> made = new HashSet<>();
            server.getRecipeManager().listAllOfType(RecipeType.CRAFTING).forEach(r -> made.add(r.getOutput(ow.getRegistryManager()).getItem()));
            List<String> none = new ArrayList<>();
            HotelItems.BLOCKS.forEach((block, item) -> {
                if (!made.contains(item)) {
                    none.add(Registries.ITEM.getId(item).getPath());
                }
            });
            Dreamrift.LOG.info("SELFTEST note: blocks of the hotel without a recipe: " + none);
            check("every block one can hold can be made", none.isEmpty());
        });
        after(1, () -> {
            nora.p.getInventory().clear();
            nora.leaveGame();
        });
    }
}
