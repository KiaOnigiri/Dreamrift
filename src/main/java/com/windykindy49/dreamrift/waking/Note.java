package com.windykindy49.dreamrift.waking;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.CartographyTableBlock;
import net.minecraft.block.CraftingTableBlock;
import net.minecraft.block.FletchingTableBlock;
import net.minecraft.block.LecternBlock;
import net.minecraft.block.SmithingTableBlock;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/**
 * A sheet of paper on the table nearest to the bed, or on the blanket if there is no table: what was done in the night, and who came. It is written in one's own hand. It lies there until
 * the next one is written, or until it is crumpled up.
 */
final class Note {
    private static final Map<UUID, WakingCoinEntity> SHOWN = new HashMap<>();

    private Note() {
    }

    static void init() {
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> SHOWN.clear());
    }

    // ------------------------------------------------------------------------------------------------ written

    /** One wakes. If there is anything to say of this night, it is written down. */
    static void write(ServerPlayerEntity p, Dreamer d, ServerWorld world, Guard g) {
        List<Text> lines = new ArrayList<>();
        if (g.errand != null) {
            g.errand.tell(lines);
        }
        if (!g.beaten.isEmpty()) {
            lines.add(Text.translatable("note.dreamrift.night.came", Errand.list(g.beaten)));
        } else if (!lines.isEmpty()) {
            lines.add(Text.translatable("note.dreamrift.night.quiet"));
        }
        if (lines.isEmpty() || !d.viaBed) {
            return;
        }
        BlockPos bed = BlockPos.ofFloored(d.bodyX, d.bodyY, d.bodyZ);
        Vec3d at = place(world, bed, p);
        if (at == null) {
            return;
        }
        NbtCompound n = new NbtCompound();
        n.putDouble("x", at.x);
        n.putDouble("y", at.y);
        n.putDouble("z", at.z);
        n.putFloat("yaw", Way.yaw(Vec3d.ofCenter(bed), at) + world.random.nextInt(40) - 20.0F);
        n.putString("world", world.getRegistryKey().getValue().toString());
        NbtList all = new NbtList();
        lines.forEach(line -> all.add(NbtString.of(Text.Serializer.toJson(line))));
        n.put("lines", all);
        WakingData.of(d).put("note", n);
        hide(p.getUuid());
        show(p.getServer(), p.getUuid(), n);
        com.windykindy49.dreamrift.core.Sonnik.learn(p, "waking_errands");
    }

    private static boolean table(BlockState st) {
        Block b = st.getBlock();
        return b instanceof CraftingTableBlock || b instanceof CartographyTableBlock || b instanceof FletchingTableBlock || b instanceof SmithingTableBlock;
    }

    /** Where it lies: on a table near the bed; or on anything as high as a table that is flat and has nothing on it; or at the foot of the bed. */
    static Vec3d place(ServerWorld world, BlockPos bed, net.minecraft.entity.Entity who) {
        Vec3d best = null, eye = Vec3d.ofBottomCenter(bed).add(0.0, 1.4, 0.0);
        double least = 1.0E9;
        for (BlockPos q : BlockPos.iterate(bed.add(-6, -1, -6), bed.add(6, 1, 6))) {
            BlockState st = world.getBlockState(q);
            if (st.isAir() || st.getBlock() instanceof BedBlock || !world.getBlockState(q.up()).isAir() || !world.getFluidState(q.up()).isEmpty()) {
                continue;
            }
            double top = st.getCollisionShape(world, q).getMax(Direction.Axis.Y), high = q.getY() + top - bed.getY();
            boolean table = table(st), flat = Block.isFaceFullSquare(st.getCollisionShape(world, q), Direction.UP);
            // what is as low as the floor is the floor; what opens upwards has to open
            if (!flat || high < 0.4 || high > 1.6 || st.hasBlockEntity() || st.getBlock() instanceof LecternBlock) {
                continue;
            }
            Vec3d at = new Vec3d(q.getX() + 0.5, q.getY() + top + 0.012, q.getZ() + 0.5);
            // it has something under it that is not wall: one side of it at least is open to the room
            boolean open = false;
            for (Direction side : Direction.Type.HORIZONTAL) {
                open |= world.getBlockState(q.offset(side)).getCollisionShape(world, q.offset(side)).isEmpty() && Guard.stands(world, q.offset(side));
            }
            double far = Math.sqrt(q.getSquaredDistance(bed)) + (table ? 0.0 : 4.0) + Math.abs(high - 1.0) * 1.5;
            if (open && far < least && Guard.clear(world, eye, at.add(0.0, 0.2, 0.0), who)) {
                least = far;
                best = at;
            }
        }
        BlockState lies = world.getBlockState(bed);
        if (best != null || !(lies.getBlock() instanceof BedBlock)) {
            return best;
        }
        return Vec3d.ofBottomCenter(bed.offset(lies.get(BedBlock.FACING).getOpposite())).add(0.0, 0.5725, 0.0);
    }

    // ------------------------------------------------------------------------------------------------ lies there

    private static void hide(UUID owner) {
        WakingCoinEntity shown = SHOWN.remove(owner);
        if (shown != null) {
            shown.discard();
        }
    }

    private static void show(MinecraftServer server, UUID owner, NbtCompound n) {
        ServerWorld world = server.getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(n.getString("world"))));
        BlockPos at = BlockPos.ofFloored(n.getDouble("x"), n.getDouble("y"), n.getDouble("z"));
        if (world == null || !world.shouldTickEntity(at)) {
            return;
        }
        WakingCoinEntity sheet = new WakingCoinEntity(WakingThings.COIN_ENTITY, world);
        sheet.refreshPositionAndAngles(n.getDouble("x"), n.getDouble("y"), n.getDouble("z"), n.getFloat("yaw"), 0.0F);
        sheet.owner(owner);
        sheet.pose(WakingCoinEntity.NOTE);
        sheet.setNoGravity(true);
        world.spawnEntity(sheet);
        SHOWN.put(owner, sheet);
    }

    static void tick(MinecraftServer server) {
        if (server.getTicks() % 20 != 15) {
            return;
        }
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            Dreamer d = DreamerState.peek(server, player.getUuid());
            NbtCompound n = d == null ? null : WakingData.peek(d).getCompound("note");
            WakingCoinEntity shown = SHOWN.get(player.getUuid());
            if (n == null || n.isEmpty() || Waking.ON == 0) {
                hide(player.getUuid());
                continue;
            }
            ServerWorld world = server.getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(n.getString("world"))));
            BlockPos at = BlockPos.ofFloored(n.getDouble("x"), n.getDouble("y") - 0.1, n.getDouble("z"));
            if (world == null || !world.shouldTickEntity(at)) {
                continue;
            }
            if (world.getBlockState(at).getCollisionShape(world, at).isEmpty()) {
                // what it lay on is gone, and so is the sheet
                hide(player.getUuid());
                WakingData.of(d).remove("note");
            } else if (shown == null || shown.isRemoved() || shown.getWorld() != world || shown.squaredDistanceTo(n.getDouble("x"), n.getDouble("y"), n.getDouble("z")) > 0.01) {
                hide(player.getUuid());
                show(server, player.getUuid(), n);
            }
        }
    }

    /** Somebody has picked it up to read; or crumples it. */
    static void read(ServerPlayerEntity player, WakingCoinEntity sheet) {
        Dreamer d = DreamerState.peek(player.getServer(), sheet.owner());
        NbtList lines = d == null ? new NbtList() : WakingData.peek(d).getCompound("note").getList("lines", NbtElement.STRING_TYPE);
        if (player.isSneaking() && player.getUuid().equals(sheet.owner())) {
            WakingData.of(d).remove("note");
            hide(player.getUuid());
            player.getWorld().playSound(null, sheet.getX(), sheet.getY(), sheet.getZ(), SoundEvents.ITEM_BOOK_PAGE_TURN, SoundCategory.PLAYERS, 0.8F, 0.6F);
            return;
        }
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeCollection(lines, (to, line) -> {
            Text text = Text.Serializer.fromJson(line.asString());
            to.writeText(text == null ? Text.empty() : text);
        });
        WakingNet.send(player, WakingNet.NOTE, buf);
        player.getWorld().playSound(null, sheet.getX(), sheet.getY(), sheet.getZ(), SoundEvents.ITEM_BOOK_PAGE_TURN, SoundCategory.PLAYERS, 0.8F, 1.0F);
        if (player.getUuid().equals(sheet.owner())) {
            WakingBook.mark(d, "note");
        }
    }
}
