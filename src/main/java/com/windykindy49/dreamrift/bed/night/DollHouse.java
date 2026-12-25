package com.windykindy49.dreamrift.bed.night;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.block.Doll;
import com.windykindy49.dreamrift.bed.block.SewnButton;
import com.windykindy49.dreamrift.bed.entity.BedEntities;
import com.windykindy49.dreamrift.bed.entity.DollEntity;
import com.windykindy49.dreamrift.bed.entity.SeamstressEntity;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.room.House;
import com.windykindy49.dreamrift.bed.room.Opened;
import com.windykindy49.dreamrift.bed.room.Sheet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** The doll's house, from the fourth night on: what burns in it and when, who sits by its fire, and where the button is that she lacks. */
public final class DollHouse {
    private static List<int[]> burns;
    private final NightRun run;
    private final ArrayDeque<int[]> todo = new ArrayDeque<>();
    private SeamstressEntity seamstress;
    private boolean lit = true;

    DollHouse(NightRun run) {
        this.run = run;
    }

    /** Has the lamps of it counted before they are asked for. */
    public static void known() {
        burns();
    }

    /** Whatever gives light in it: every lamp, every candle, the paper fire, the windows of the smallest house. */
    private static synchronized List<int[]> burns() {
        if (burns == null) {
            List<int[]> all = new ArrayList<>();
            Sheet s = Opened.sheet(Opened.HOUSE);
            for (int y = s.y0; y <= s.y1; y++) {
                for (int z = s.z0; z <= s.z1; z++) {
                    for (int x = s.x0; x <= s.x1; x++) {
                        String n = s.name(x, y, z);
                        if (n.contains("bed_doll_") && n.contains("lit=true")) {
                            all.add(new int[]{x, y, z});
                        }
                    }
                }
            }
            burns = all;
        }
        return burns;
    }

    public boolean open() {
        return (this.run.opened() & Opened.HOUSE) != 0 && this.run.night() >= 4;
    }

    /** Whether the mistress of the house has both her eyes. */
    public boolean sewn() {
        return this.run.record().getBoolean("seamstress");
    }

    /** Whether a place, in the measure of the room, is in the light of her lamps: once she sees they burn in every room, and no corner is left out. */
    boolean shines(net.minecraft.util.math.Vec3d p) {
        return this.lit && p.x > House.X0 && p.x < House.X1 + 1 && p.z > House.Z0 && p.z < House.Z1 && p.y > 1.0 && p.y < 34.0 && this.open() && this.sewn();
    }

    public SeamstressEntity seamstress() {
        return this.seamstress;
    }

    void lay() {
        if (!this.open()) {
            return;
        }
        if (this.sewn()) {
            this.seamstress = new SeamstressEntity(BedEntities.SEAMSTRESS, this.run.world());
            this.seamstress.home(this.run);
            this.run.world().spawnEntity(this.seamstress);
            this.run.keep(this.seamstress);
        } else {
            this.button();
        }
        this.lamps(!this.run.dark() || this.sewn(), true);
    }

    /** Her button is sewn to the sleeve that was caught in the door of the wardrobe; and when that is open, to a coat within. It is there as long as nobody has brought it to her. */
    private void button() {
        for (ServerPlayerEntity p : this.run.players()) {
            if (p.getInventory().count(BedItems.BLACK_BUTTON) > 0) {
                return;
            }
        }
        int[] at = SewnButton.place(this.run.opened());
        BlockPos p = this.run.pos(at[0], at[1], at[2]);
        if (this.run.world().getBlockState(p).isAir()) {
            this.run.world().setBlockState(p, Doll.SEWN.getDefaultState().with(com.windykindy49.dreamrift.bed.block.Mats.FACING, Direction.byId(at[3])), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
        }
    }

    private void lamps(boolean on, boolean anew) {
        if (this.lit == on && !anew) {
            return;
        }
        this.lit = on;
        this.todo.clear();
        this.todo.addAll(burns());
    }

    void tick() {
        if (!this.open()) {
            return;
        }
        boolean dark = this.run.phase() == NightRun.Phase.DARK;
        this.lamps(!dark || this.sewn(), false);
        // one after another, as if somebody went round and put them out
        for (int i = 0; i < (this.run.ticks() < 5 ? 12 : 2) && !this.todo.isEmpty(); i++) {
            int[] at = this.todo.poll();
            BlockPos p = this.run.pos(at[0], at[1], at[2]);
            BlockState s = this.run.world().getBlockState(p);
            if (s.contains(Properties.LIT) && s.get(Properties.LIT) != this.lit) {
                this.run.world().setBlockState(p, s.with(Properties.LIT, this.lit), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            }
        }
    }

    /** She has been given the button that was hers. She holds it to her face, and is somebody else from then on. */
    public void sees(DollEntity doll, ServerPlayerEntity by) {
        ServerWorld world = this.run.world();
        this.run.record().putBoolean("seamstress", true);
        this.seamstress = new SeamstressEntity(BedEntities.SEAMSTRESS, world);
        this.seamstress.refreshPositionAndAngles(doll.getX(), doll.getY(), doll.getZ(), doll.getYaw(), 0.0F);
        this.seamstress.bodyYaw = this.seamstress.headYaw = doll.bodyYaw;
        this.run.foes.down(doll);
        doll.discard();
        world.spawnEntity(this.seamstress);
        this.run.keep(this.seamstress);
        Vec3d at = this.seamstress.getEyePos();
        world.spawnParticles(ParticleTypes.HAPPY_VILLAGER, at.x, at.y, at.z, 10, 0.35, 0.25, 0.35, 0.0);
        world.playSound(null, at.x, at.y, at.z, BedSounds.MENDED, net.minecraft.sound.SoundCategory.NEUTRAL, 1.0F, 0.9F);
        this.seamstress.say(by, Text.translatable("message.dreamrift.bed.seamstress.sees"));
        this.run.frighten(-12.0F);
        for (ServerPlayerEntity p : this.run.players()) {
            BedLearn.learn(p, "bed_seamstress");
        }
        this.lamps(true, true);
        this.run.save();
    }
}
