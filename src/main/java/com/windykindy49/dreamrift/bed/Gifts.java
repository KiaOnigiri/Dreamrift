package com.windykindy49.dreamrift.bed;

import com.windykindy49.dreamrift.bed.block.BedThings;
import com.windykindy49.dreamrift.bed.block.Bricks;
import com.windykindy49.dreamrift.bed.entity.BedEntities;
import com.windykindy49.dreamrift.bed.entity.BundleEntity;
import com.windykindy49.dreamrift.bed.entity.CaptainEntity;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.item.Toys;
import com.windykindy49.dreamrift.bed.night.BedLearn;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Room;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.Ground;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** What passes between the room and the waking world: the shoe box, the bundle one leaves where one fell, the gift for a night watched through; and what of the waking world stands in the room. */
public final class Gifts {
    /** How many things one can lay in the shoe box in a night. */
    public static int A_NIGHT = 3;
    /** The three hollows of the shoe box, from its middle. */
    private static final int[] NESTS = {-3, 0, 3};

    private Gifts() {
    }

    public static BlockPos nest(NightRun run, int i) {
        return run.pos(Room.SHOEBOX[0] + NESTS[i], Room.SHOEBOX[1], Room.SHOEBOX[2]);
    }

    private static int sent(Dreamer d) {
        return d.memory.getLong("bed_sent_sleep") == d.sleepStart ? d.memory.getInt("bed_sent") : 0;
    }

    /** Whether this one may lay another thing in the box tonight. */
    public static boolean mayLay(ServerPlayerEntity player, ItemStack stack) {
        NightRun run = Rooms.run(player);
        if (run == null) {
            return false;
        }
        int now = sent(com.windykindy49.dreamrift.core.DreamerState.of(player));
        for (int i = 0; i < NESTS.length; i++) {
            if (run.world().getBlockEntity(nest(run, i)) instanceof BedThings.HolderEntity h && !h.stack.isEmpty() && player.getUuid().equals(h.by)) {
                now++;
            }
        }
        if (now >= A_NIGHT) {
            player.sendMessage(Text.translatable("message.dreamrift.bed.box_full"), true);
            return false;
        }
        return true;
    }

    /** One goes, and what they laid in the box is theirs in the morning. */
    public static void collect(NightRun run, ServerPlayerEntity player) {
        Dreamer d = com.windykindy49.dreamrift.core.DreamerState.of(player);
        NbtList waits = d.memory.getList("bed_parcel", NbtElement.COMPOUND_TYPE);
        int n = sent(d);
        for (int i = 0; i < NESTS.length; i++) {
            if (run.world().getBlockEntity(nest(run, i)) instanceof BedThings.HolderEntity h) {
                ItemStack s = h.take(player.getUuid());
                if (!s.isEmpty()) {
                    waits.add(s.writeNbt(new NbtCompound()));
                    n++;
                }
            }
        }
        d.memory.putLong("bed_sent_sleep", d.sleepStart);
        d.memory.putInt("bed_sent", n);
        d.memory.put("bed_parcel", waits);
    }

    public static void wait(Dreamer d, ItemStack... all) {
        NbtList waits = d.memory.getList("bed_parcel", NbtElement.COMPOUND_TYPE);
        for (ItemStack s : all) {
            waits.add(s.writeNbt(new NbtCompound()));
        }
        d.memory.put("bed_parcel", waits);
    }

    /** What was found tonight stays where one fell, tied up in a bundle. */
    public static void bundle(NightRun run, ServerPlayerEntity player, Dreamer d) {
        List<ItemStack> found = Pockets.foundTonight(player, d);
        if (!found.isEmpty()) {
            BundleEntity b = new BundleEntity(BedEntities.BUNDLE, run.world());
            Vec3d at = Rooms.local(player.getPos());
            Vec3d in = run.at(Math.max(1.0, Math.min(com.windykindy49.dreamrift.bed.night.Closet.wood(player.getPos()) ? 262.0 : Room.W - 1.0, at.x)), Math.max(0.1, Math.min(Room.H - 2.0, at.y)), Math.max(1.0, Math.min(Room.L - 1.0, at.z)));
            b.refreshPositionAndAngles(in.x, in.y, in.z, player.getYaw(), 0.0F);
            b.of(found, player.getUuid(), false);
            run.world().spawnEntity(b);
        }
    }

    /** The child has woken: everybody is carried out of the room, and what they found lies where they stood. */
    public static void leaveFound(NightRun run, ServerPlayerEntity player, Dreamer d) {
        bundle(run, player, d);
    }

    /** A night has been watched through till morning: it counts, and there is a gift for it. */
    public static void lived(NightRun run, ServerPlayerEntity player, Dreamer d) {
        CaptainEntity.calm(run, player);
        // (as long as he who comes in the seventh night has not been laughed small, that night is still to come)
        boolean his = run.bogeyman.first();
        int n = his ? 0 : Bed.lived(d);
        if (his) {
            d.bump("bed_nights", 1);
        }
        player.playSound(BedSounds.BADGE, net.minecraft.sound.SoundCategory.PLAYERS, 0.8F, 1.0F);
        BedLearn.learn(player, "bed_badges");
        if (d.home() != run.plot) {
            // (one has watched by a friend's bed)
            com.windykindy49.dreamrift.bed.other.Stickers.give(player, d, com.windykindy49.dreamrift.bed.other.Stickers.FRIEND);
        }
        int prize = run.bogeyman.prize();
        if (prize > 0) {
            // he has played at being large, and somebody has laughed him small: buttons for the seamstress, and a crayon for the one that is on his face now
            wait(d, new ItemStack(BedItems.BUTTON, Math.min(64, prize)), new ItemStack(BedItems.CRAYONS[player.getRandom().nextInt(BedItems.CRAYONS.length)]));
        }
        if (d.memory.getBoolean("bogey_horns")) {
            // (who has been there when he was laughed small has something to show for it)
            d.memory.remove("bogey_horns");
            wait(d, new ItemStack(com.windykindy49.dreamrift.registry.ModItems.BOGEY_TROPHY));
        }
        if (n > 0) {
            wait(d, new ItemStack(BedItems.BADGES[n - 1]));
            BedLearn.grant(player, "bed_night_" + n);
        }
        switch (n) {
            case 1 -> {
                wait(d, new ItemStack(BedItems.TRAVEL_FORT));
                BedLearn.learn(player, "bed_travel_fort");
            }
            case 2 -> {
                wait(d, new ItemStack(BedItems.SOLDIER, 3), Bricks.handful(player.getRandom()), Bricks.handful(player.getRandom()), Bricks.handful(player.getRandom()));
                BedLearn.learn(player, "bed_squad");
                BedLearn.learn(player, "bed_bricks");
            }
            case 3 -> {
                wait(d, new ItemStack(BedItems.CRAYONS[com.windykindy49.dreamrift.bed.draw.CrayonItem.Wax.BLACK.ordinal()]), new ItemStack(BedItems.ALBUM));
                BedLearn.learn(player, "bed_door");
            }
            case 4 -> {
                wait(d, new ItemStack(BedItems.COCOA), new ItemStack(BedItems.COCOA), new ItemStack(BedItems.RAPIER));
                BedLearn.learn(player, "bed_rapier");
            }
            case 5 -> {
                wait(d, new ItemStack(BedItems.GRAPPLE));
                BedLearn.learn(player, "bed_grapple");
            }
            case 6 -> {
                wait(d, new ItemStack(BedItems.VIAL));
                BedLearn.learn(player, "bed_vial");
            }
            case 7 -> {
                wait(d, new ItemStack(BedItems.STAR_LAMP));
                BedLearn.learn(player, "bed_star_lamp");
            }
            default -> {
                // a night like others: something small, and not always the same
                ItemStack[] some = {Bricks.handful(player.getRandom()), new ItemStack(BedItems.MARBLE, 8), new ItemStack(BedItems.PLANE, 2), new ItemStack(BedItems.CRAYONS[player.getRandom().nextInt(BedItems.CRAYONS.length)]), new ItemStack(BedItems.SOLDIER),
                    new ItemStack(BedItems.DOMINO, 12)};
                wait(d, some[player.getRandom().nextInt(some.length)], Bricks.handful(player.getRandom()));
            }
        }
    }

    /** After waking: all that waits lies under the bed, in a parcel; or, where there is no bed, beside where one lay. */
    static void deliver(ServerPlayerEntity player, Dreamer d) {
        NbtList waits = d.memory.getList("bed_parcel", NbtElement.COMPOUND_TYPE);
        if (waits.isEmpty()) {
            return;
        }
        List<ItemStack> all = new ArrayList<>();
        for (NbtElement e : waits) {
            ItemStack s = ItemStack.fromNbt((NbtCompound)e);
            if (!s.isEmpty()) {
                all.add(s);
            }
        }
        d.memory.remove("bed_parcel");
        ServerWorld world = player.getServerWorld();
        BlockPos bed = BlockPos.ofFloored(d.bodyX, d.bodyY, d.bodyZ);
        BlockState st = world.getBlockState(bed);
        Vec3d at = player.getPos();
        float yaw = player.getYaw();
        if (st.getBlock() instanceof BedBlock) {
            // half under it, on the side where there is room
            Direction foot = st.get(BedBlock.FACING).getOpposite();
            BlockPos end = bed.offset(foot);
            boolean room = false;
            for (Direction side : new Direction[]{foot.rotateYClockwise(), foot.rotateYCounterclockwise(), foot}) {
                BlockPos p = end.offset(side);
                if (Ground.open(world, p) && !Ground.open(world, p.down())) {
                    at = Vec3d.ofBottomCenter(p).add(side.getOffsetX() * -0.28, Ground.over(world, p), side.getOffsetZ() * -0.28);
                    yaw = side.asRotation();
                    room = true;
                    break;
                }
            }
            if (!room) {
                // (not on the pillow, as long as there is any floor near)
                BlockPos p = DreamWorld.standNear(world, end);
                at = p.equals(end) ? at : Vec3d.ofBottomCenter(p).add(0.0, Ground.over(world, p), 0.0);
            }
        }
        BundleEntity b = new BundleEntity(BedEntities.BUNDLE, world);
        b.refreshPositionAndAngles(at.x, at.y + 0.02, at.z, yaw, 0.0F);
        b.of(all, player.getUuid(), true);
        world.spawnEntity(b);
        BedLearn.learn(player, "bed_shoebox");
    }

    // ------------------------------------------------------------------ what in the room is one's own
    /** Sets up what of the dreamer's own is in the room: their house, as small as such houses are, on the carpet. */
    public static void own(NightRun run) {
        java.util.Map.Entry<java.util.UUID, Dreamer> host = Rooms.owner(run.server, run.plot);
        if (host == null) {
            return;
        }
        LittleHouse.lay(run, host.getKey(), host.getValue().bedroom);
    }

    /** The likenesses of the dreamer's pets stand on their shelf. */
    public static void pets(NightRun run) {
        java.util.Map.Entry<java.util.UUID, Dreamer> host = Rooms.owner(run.server, run.plot);
        if (host != null) {
            PetShelf.fill(run, host.getKey(), host.getValue());
        }
    }
}
