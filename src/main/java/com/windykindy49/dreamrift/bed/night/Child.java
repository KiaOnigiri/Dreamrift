package com.windykindy49.dreamrift.bed.night;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.block.BedBlocks;
import com.windykindy49.dreamrift.bed.block.BedThings;
import com.windykindy49.dreamrift.bed.draw.Scribbles;
import com.windykindy49.dreamrift.bed.entity.BearEntity;
import com.windykindy49.dreamrift.bed.entity.BedEntities;
import com.windykindy49.dreamrift.bed.entity.BranchEntity;
import com.windykindy49.dreamrift.bed.entity.ChildEntity;
import com.windykindy49.dreamrift.bed.entity.Foe;
import com.windykindy49.dreamrift.bed.room.Room;
import com.windykindy49.dreamrift.core.Dreamer;
import java.util.Map;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LightType;

/**
 * The one who sleeps in the great bed, and how afraid they are. The dark frightens them a little and what comes near the bed a great deal;
 * a light by the bed, the music box, a bear that sits by them and smiles drawn on the wall make it better. Nothing says how it stands but
 * the room itself.
 */
public final class Child {
    /** How much more afraid the child grows each second in the dark, of a hundred: for the dark itself, and again when no light burns by the bed. */
    public static float DARK = 0.10F, NO_LIGHT = 0.30F;
    /** How much each of what gets up counts when it is by the bed, and how much all of them together at the most, each second. */
    public static float FOE = 1.0F, FOES_MOST = 4.0F;
    /** How much each second the music box, a bear by the bed, each smile and a light by the bed take away. */
    public static float LULLS = 0.9F, BEAR = 0.45F, SMILE = 0.2F, LAMP = 0.12F;
    /** How much of a noise by the bed counts, and how much all the noise of one second at the most. */
    public static float NOISE = 1.0F, NOISE_MOST = 1.5F;
    /** How many smiles count. */
    public static int SMILES = 3;
    /** How near the bed is near, in blocks. */
    private static final double NEAR = 15.0;
    private final NightRun run;
    private ChildEntity sleeper;
    private int breath;
    private float worst;
    private int nextCar = CAR_EVERY * 9 / 13;
    private float noise;

    Child(NightRun run) {
        this.run = run;
    }

    void lay() {
        ServerWorld world = this.run.world();
        this.sleeper = new ChildEntity(BedEntities.CHILD, world);
        Vec3d at = this.run.at(Room.HEAD[0], Room.HEAD[1], Room.HEAD[2]);
        this.sleeper.refreshPositionAndAngles(at.x, at.y, at.z, 0.0F, 0.0F);
        Map.Entry<UUID, Dreamer> host = Rooms.owner(this.run.server, this.run.plot);
        if (host != null) {
            ServerPlayerEntity p = this.run.server.getPlayerManager().getPlayer(host.getKey());
            this.sleeper.of(host.getKey(), p == null ? "" : p.getGameProfile().getName());
        }
        world.spawnEntity(this.sleeper);
        this.lamp(false);
    }

    void gone() {
        if (this.sleeper != null) {
            this.sleeper.discard();
        }
    }

    /** What the music box has left to play, in ticks, or nothing. */
    public int lullaby() {
        BlockEntity be = this.run.world().getBlockEntity(this.run.pos(Room.MUSIC_BOX[0], Room.MUSIC_BOX[1], Room.MUSIC_BOX[2]));
        return be instanceof BedThings.MusicBoxEntity m && m.plays() ? m.wound : 0;
    }

    /** The places by the bed where a light is looked for: along its two open sides, below and above, and over the pillow. */
    private static final int[][] BY_BED = byBed();

    private static int[][] byBed() {
        java.util.List<int[]> out = new java.util.ArrayList<>();
        for (int x = 5; x < Room.BED_X1; x += 8) {
            out.add(new int[]{x, 1, Room.BED_Z0 - 3});
        }
        for (int z = Room.BED_Z0 + 2; z < Room.BED_Z1; z += 9) {
            out.add(new int[]{Room.BED_X1 + 3, 1, z});
            out.add(new int[]{Room.BED_X1 + 3, Room.BED_TOP + 3, z});
        }
        out.add(new int[]{24, Room.BED_TOP + 9, 212});
        return out.toArray(new int[0][]);
    }

    /** Whether a light burns by the bed: at its foot, along its side, or on it. */
    public boolean lamped() {
        ServerWorld world = this.run.world();
        for (int[] p : BY_BED) {
            if (world.getLightLevel(LightType.BLOCK, this.run.pos(p[0], p[1], p[2])) >= 7) {
                return true;
            }
        }
        return false;
    }

    /** Something is loud here: a rifle, a whistle, clockwork, feet that run. By the bed it frightens the one who sleeps, the farther off the less. */
    public void noise(Vec3d where, float loud) {
        this.run.foes.hear(where, loud);
        double far = fromBed(Rooms.local(where));
        if (far < 24.0 && this.run.phase() == NightRun.Phase.DARK) {
            this.noise += loud * (float)(1.0 - far / 24.0);
        }
    }

    /** The same from wherever it happens: nothing outside the room is heard in it. */
    public static void loud(net.minecraft.entity.Entity who, float loud) {
        NightRun run = who.getWorld().isClient() ? null : Rooms.run(who);
        if (run != null) {
            run.child.noise(who.getPos(), loud);
        }
    }

    /** How near this place is to the bed: to its open sides and to what lies on it. */
    public static double fromBed(Vec3d local) {
        double dx = Math.max(0.0, Math.max(Room.BED_X0 - local.x, local.x - Room.BED_X1)), dz = Math.max(0.0, Math.max(Room.BED_Z0 - local.z, local.z - Room.BED_Z1));
        return Math.sqrt(dx * dx + dz * dz);
    }

    /** What the last second in the dark did to the child, for whoever wants to know what counts for what: by name. */
    public final Map<String, Float> why = new java.util.LinkedHashMap<>();

    void tick() {
        if (this.run.ticks() % 20 != 0) {
            return;
        }
        ServerWorld world = this.run.world();
        this.why.clear();
        this.why.put("dark", DARK);
        if (this.lamped()) {
            this.why.put("lamp", -LAMP);
        } else {
            this.why.put("no_light", NO_LIGHT);
        }
        float foes = 0.0F;
        for (Foe f : this.run.foes.up()) {
            Vec3d p = Rooms.local(f.getPos());
            double far = f instanceof BranchEntity ? new Vec3d(p.x, p.y, p.z).distanceTo(new Vec3d(0.0, Room.HEAD[1] + 8.0, Room.HEAD[2])) * 0.8 : fromBed(p);
            if (far < NEAR) {
                foes += f.dread() * FOE * (float)(1.0 - 0.5 * far / NEAR) * (f.funny() ? 0.25F : 1.0F);
            }
        }
        if (foes > 0.0F) {
            this.why.put("foes", Math.min(FOES_MOST, foes));
        }
        for (ServerPlayerEntity p : this.run.players()) {
            if (p.isSprinting() && p.isOnGround() && !com.windykindy49.dreamrift.bed.item.Toys3.Slippers.on(p)) {
                this.noise(p.getPos(), 0.4F);
            }
        }
        if (this.noise > 0.0F) {
            this.why.put("noise", Math.min(NOISE_MOST, this.noise * NOISE));
            this.noise = 0.0F;
        }
        if (this.lullaby() > 0) {
            this.why.put("music", -LULLS);
        }
        Box bed = new Box(this.run.at(Room.BED_X0 - 8, 0, Room.BED_Z0 - 10), this.run.at(Room.BED_X1 + 10, 45, Room.BED_Z1));
        if (!world.getEntitiesByClass(BearEntity.class, bed, BearEntity::isAlive).isEmpty()) {
            this.why.put("bear", -BEAR);
        }
        int smiles = Math.min(SMILES, Scribbles.smiles(this.run));
        if (smiles > 0) {
            this.why.put("smiles", -SMILE * smiles);
        }
        this.run.bogeyman.fears(this.why);
        float sum = 0.0F;
        for (float f : this.why.values()) {
            sum += f;
        }
        this.run.frighten(sum);
        this.worst = Math.max(this.worst, this.run.fear());
        this.run.record().putFloat("worst", this.worst);
    }

    /** How far through a breath the child is, 0 to 1: in till somewhat before the middle, then out. */
    public float breathing() {
        return Math.min(1.0F, this.breath / Math.max(1.0F, 88.0F - 46.0F * this.run.fear() / 100.0F));
    }

    /** The breath that goes through the room, the later in fear the shorter; and what is to be heard from outside: a board, a car. */
    void always() {
        ServerWorld world = this.run.world();
        NightRun.Phase phase = this.run.phase();
        if (phase == NightRun.Phase.CRY) {
            return;
        }
        float fear = this.run.fear() / 100.0F;
        int whole = (int)(88.0F - 46.0F * fear);
        this.breath++;
        Vec3d head = this.run.at(Room.HEAD[0], Room.HEAD[1] + 4.0, Room.HEAD[2]);
        if (this.breath == 1) {
            this.run.sound(BedSounds.BREATH_IN, head, 5.0F, 0.92F + fear * 0.35F);
        } else if (this.breath == whole * 45 / 100) {
            this.run.sound(world.random.nextInt(14) == 0 && fear < 0.3F ? BedSounds.SIGH : BedSounds.BREATH_OUT, head, 5.0F, 0.92F + fear * 0.35F);
        } else if (this.breath >= whole) {
            this.breath = 0;
        }
        if (this.run.ticks() % 20 == 0) {
            // the clock in the square of the toy town
            this.run.sound(BedSounds.CLOCK, this.run.at(Room.CLOCK[0], Room.CLOCK[1], Room.CLOCK[2]), 1.6F, this.run.ticks() % 40 == 0 ? 1.0F : 0.92F);
        }
        if (phase == NightRun.Phase.DARK) {
            if (this.run.ticks() % 700 == 350 && world.random.nextInt(2) == 0) {
                this.run.sound(BedSounds.FLOORBOARD, this.run.at(Room.W + 2, 2, 195), 4.0F, 0.9F + world.random.nextFloat() * 0.2F);
            }
            if (--this.nextCar <= 0) {
                // a car goes by outside: its lights go over the ceiling, and for as long as they do everything is a thing
                this.nextCar = CAR_EVERY + world.random.nextInt(600);
                this.car();
            }
        }
    }

    /** How long it is at least from one car in the street to the next, in ticks. */
    public static int CAR_EVERY = 1300;
    /** How long its lights take to go over the ceiling. */
    public static final int CAR_TAKES = 70;

    public void car() {
        this.run.sound(BedSounds.CAR, this.run.at(114, 60, 2), 7.0F, 1.0F);
        for (ServerPlayerEntity p : this.run.players()) {
            com.windykindy49.dreamrift.bed.BedNet.car(p);
        }
        for (Foe f : this.run.foes.up()) {
            if (!(f instanceof BranchEntity)) {
                f.shoneFor(CAR_TAKES);
            }
        }
    }

    /** The paper moon under the ceiling, on or off. */
    void lamp(boolean on) {
        ServerWorld world = this.run.world();
        for (BlockPos p : BlockPos.iterate(this.run.pos(85, 90, 103), this.run.pos(115, 119, 133))) {
            BlockState s = world.getBlockState(p);
            if (s.isOf(BedBlocks.SHADE) && s.get(Properties.LIT) != on) {
                world.setBlockState(p, s.with(Properties.LIT, on), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            }
        }
    }
}
