package com.windykindy49.dreamrift.bed.other;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.block.BedBlocks;
import com.windykindy49.dreamrift.bed.block.Mats;
import com.windykindy49.dreamrift.bed.entity.BedEntities;
import com.windykindy49.dreamrift.bed.entity.PaperEntity;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.night.BedLearn;
import com.windykindy49.dreamrift.bed.room.Sheet;
import com.windykindy49.dreamrift.bed.room.Story;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** A book one has gone into. Each has a rule of its own that it does not say, and an end; whoever reads it to the end has something out of it. Nobody comes to harm in a book: one is only sent back some pages. */
public abstract class Tale extends Away {
    /** Which of the three it is: 1, 2, 3. */
    public final int which;
    protected Story story;
    /** Up to where each has come, for whoever is sent back or has fallen off the page. */
    private final Map<UUID, double[]> reached = new HashMap<>();
    protected int ended = -1;

    protected Tale(MinecraftServer server, int plot, long sleep, int which) {
        super(server, plot, Elsewhere.BOOK, sleep);
        this.which = which;
    }

    static Tale of(MinecraftServer server, int plot, long sleep, int which) {
        return switch (which) {
            case 1 -> new Folded(server, plot, sleep);
            case 2 -> new Flaps(server, plot, sleep);
            default -> new Outlines(server, plot, sleep);
        };
    }

    @Override
    protected Sheet draw() {
        this.story = Story.of(this.which);
        return this.story.sheet();
    }

    @Override
    protected double[] entry() {
        return Story.entry(this.which);
    }

    @Override
    public int kind() {
        return 1 + this.which;
    }

    @Override
    public int[] lasts() {
        return new int[]{1000000, 1, 1};
    }

    @Override
    protected void joins(ServerPlayerEntity player) {
        BedLearn.learn(player, "bed_books");
        BedLearn.learn(player, "bed_book_" + this.which);
    }

    protected PaperEntity paper(PaperEntity.Kind kind, int look, double x, double y, double z, float yaw) {
        return this.keep(new PaperEntity(BedEntities.PAPER, this.world()).of(kind, look), x, y, z, yaw);
    }

    /** Prints a spot, or takes the paper away from it (with null). Nobody is shut into it. */
    protected final boolean print(int x, int y, int z, String ink) {
        BlockPos p = this.pos(x, y, z);
        BlockState want = ink == null ? Blocks.AIR.getDefaultState() : ink.startsWith(Story.PUFF) ? BedBlocks.CLOUD.getDefaultState().with(Mats.PUFF, ink.substring(Story.PUFF.length())) : BedBlocks.PRINT.getDefaultState().with(Mats.PRINTED, ink);
        if (this.world().getBlockState(p) == want) {
            return true;
        }
        if (ink != null && !this.world().getOtherEntities(null, new net.minecraft.util.math.Box(p).contract(0.05), e -> e instanceof ServerPlayerEntity).isEmpty()) {
            return false;
        }
        this.world().setBlockState(p, want, Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
        return true;
    }

    /** Up to here one is not sent back any more. */
    protected final void reaches(ServerPlayerEntity p, double x, double y, double z) {
        double[] had = this.reached.get(p.getUuid());
        if (had == null || had[0] < x) {
            this.reached.put(p.getUuid(), new double[]{x, y, z});
        }
    }

    protected final void sendBack(ServerPlayerEntity p) {
        double[] in = this.reached.getOrDefault(p.getUuid(), this.entry());
        Vec3d to = this.at(in[0], in[1], in[2]);
        p.stopRiding();
        p.networkHandler.requestTeleport(to.x, to.y, to.z, -90.0F, 0.0F);
        p.setVelocity(Vec3d.ZERO);
        p.velocityModified = true;
        p.fallDistance = 0.0F;
        p.getWorld().playSound(null, to.x, to.y, to.z, BedSounds.PAGE_TURNS, net.minecraft.sound.SoundCategory.PLAYERS, 0.8F, 1.2F);
    }

    @Override
    protected final void goes(List<ServerPlayerEntity> in) {
        for (ServerPlayerEntity p : in) {
            // (it is soft to fall on a page)
            p.fallDistance = Math.min(p.fallDistance, 2.0F);
            if (com.windykindy49.dreamrift.bed.Rooms.local(p.getPos()).y < -9.0) {
                this.sendBack(p);
            }
        }
        if (this.ended >= 0) {
            if (++this.ended > 90) {
                this.over(in);
            }
            return;
        }
        this.reads(in);
    }

    /** What goes on in it while it is read. */
    protected abstract void reads(List<ServerPlayerEntity> in);

    /** Somebody has laid hands on something in it. */
    public abstract void touched(PaperEntity what, ServerPlayerEntity by);

    /** It has come to its end: a moment, and one looks up from the page. */
    protected final void end() {
        if (this.ended < 0) {
            this.ended = 0;
            this.sound(BedSounds.TALE_ENDS, this.at(this.which == 2 ? Story.FRONT - 6 : 140, 8, Story.MID), 9.0F, 1.0F);
        }
    }

    public final boolean ended() {
        return this.ended >= 0;
    }

    private void over(List<ServerPlayerEntity> in) {
        this.ends();
        for (ServerPlayerEntity p : in) {
            Dreamer d = DreamerState.of(p);
            Stickers.give(p, d, Stickers.BOOK + this.which - 1);
            // leaves out of it, once in a sleep: more do not come loose
            int read = d.memory.getLong("bed_read_sleep") == d.sleepStart ? d.memory.getInt("bed_read") : 0;
            if ((read & 1 << this.which) == 0) {
                com.windykindy49.dreamrift.bed.block.BedThings.give(p, new ItemStack(BedItems.PAGE, 3));
                if ((d.memory.getInt("bed_books") & 1 << this.which) == 0) {
                    com.windykindy49.dreamrift.bed.block.BedThings.give(p, new ItemStack(BedItems.BOOKMARK));
                }
            }
            d.memory.putLong("bed_read_sleep", d.sleepStart);
            d.memory.putInt("bed_read", read | 1 << this.which);
            d.memory.putInt("bed_books", d.memory.getInt("bed_books") | 1 << this.which);
            BedLearn.learn(p, "bed_pages");
            BedLearn.grant(p, "bed_read_" + this.which);
            if (Integer.bitCount(d.memory.getInt("bed_books")) >= 3) {
                BedLearn.grant(p, "bed_read_all");
            }
            p.playSound(BedSounds.BADGE, net.minecraft.sound.SoundCategory.PLAYERS, 0.8F, 1.2F);
            Elsewhere.home(p);
        }
    }

    @Override
    protected void write(PacketByteBuf buf) {
        buf.writeVarInt(this.ended);
    }
}
