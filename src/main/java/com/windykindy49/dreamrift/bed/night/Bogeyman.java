package com.windykindy49.dreamrift.bed.night;

import com.windykindy49.dreamrift.bed.Bed;
import com.windykindy49.dreamrift.bed.BedNet;
import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.block.BedBlocks;
import com.windykindy49.dreamrift.bed.block.BedThings;
import com.windykindy49.dreamrift.bed.block.Switches;
import com.windykindy49.dreamrift.bed.entity.BedEntities;
import com.windykindy49.dreamrift.bed.entity.BogeyEntity;
import com.windykindy49.dreamrift.bed.room.Below;
import com.windykindy49.dreamrift.bed.room.Opened;
import com.windykindy49.dreamrift.bed.room.Room;
import com.windykindy49.dreamrift.bed.room.Sheet;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/**
 * The seventh night: he who has lived under the bed all the while comes out from there. He is as large as the child is afraid. While it is much afraid he stands
 * over the bed, and what makes him smaller is light: the moon in its socket, the lamp on the desk, the coloured lights over the bed, the real moon behind the curtain. When
 * he is no higher than a cupboard he claps the lights out again, and what makes him smaller is that he is funny: he can be climbed, and drawn on. And when he is no
 * larger than anybody else he runs away under the bed, and what is needed there is one who makes a face at him.
 */
public final class Bogeyman {
    /** The four lights. */
    public static final int MOON = 0, DESK = 1, FAIRY = 2, WINDOW = 3, LAMPS = 4;
    /** What is known of him: nothing yet; he went with whoever made him laugh; he stayed under the bed, and watches. */
    public static final int LOOSE = 0, WITH = 1, GUARDS = 2;
    /** How afraid the child is when he comes; below what he is no higher than a cupboard, and below what no larger than anybody. */
    public static float COMES = 74.0F, CUPBOARD = 70.0F, ANYBODY = 30.0F;
    /** How much more afraid the child is each second while he stands over the bed, while he goes about (for each light that is out), and under it; how much less for each light that burns. */
    public static float VAST = 0.24F, OUT = 0.10F, HIDES = 0.05F, BURNS = 0.09F;
    /** What a light that is lit takes off, at once; a drawing on him; what one that he has clapped out puts on; and a blow. */
    public static float LIT = 5.0F, DRAWN = 13.0F, CLAPPED = 4.0F, STRUCK = 3.0F;
    /** For how long one has to make a face at him, in ticks; how long the dark of this night lasts at the most. */
    public static int LAUGHS = 46, LASTS = 9600;
    /** Once he has been laughed small it is a game to be as large as he was. How many times over he tries a little harder; and how many buttons there are for it in the morning, one more each time he tried harder. */
    public static int HARDER = 5, PRIZE = 8;
    /** What one can answer when one is asked what is to become of him: he stays under the bed, he comes along, he is large again for tonight. */
    public static final int STAYS = 0, COMES_ALONG = 1, PLAYS = 2;
    /** Where the switches are: x, y, z, which way they look, and of what kind. */
    private static final int[][] SWITCH = {{1, 2, 128}, {134, 39, 11}, {54, 0, 229}, {142, 39, 9}};
    private static final Direction[] LOOKS = {Direction.EAST, Direction.SOUTH, Direction.NORTH, Direction.SOUTH};
    private static final String[] KIND = {"rocker", "button", "box", "tassel"};
    /** Where each light is, for whoever looks at it; and where he sets his feet before it. */
    private static final double[][] AT = {{1.0, 13.0, 128.0}, {123.0, 60.0, 13.0}, {1.0, 60.0, 197.0}, {114.0, 78.0, 2.0}}, BEFORE = {{17.0, 134.0}, {122.0, 42.0}, {57.0, 197.0}, {104.0, 44.0}};
    /** Where he lies once nobody is afraid of him: by the edge of the bed, where one can see him from above. */
    private static final double[] LIES = {Room.BED_X1 + 3.0, 0.0, 214.0};
    private static List<int[]> moon, bulb, fairy, curtain;
    private final NightRun run;
    private BogeyEntity him;
    private final boolean[] on = new boolean[LAMPS];
    private final ArrayDeque<Object[]> todo = new ArrayDeque<>();
    private int came;
    private boolean laid;
    private UUID asked;
    /** Whether he plays at being large tonight, for how many times over he has got harder, and how afraid the child was before; and whether he has been laughed small in it. */
    private boolean plays, won;
    private int step;
    private float before;

    Bogeyman(NightRun run) {
        this.run = run;
    }

    /** Whether he is to be reckoned with tonight. */
    public boolean open() {
        return (this.run.opened() & Opened.BELOW) != 0 && this.run.night() >= 7;
    }

    public int known() {
        Map.Entry<UUID, Dreamer> host = Rooms.owner(this.run.server, this.run.plot);
        if (host == null) {
            return this.run.record().getInt("bogey");
        }
        // (whoever has let him go for another companion finds him where he always was)
        String is = host.getValue().memory.getString("bogey");
        return is.equals("with") ? WITH : is.equals("guards") ? GUARDS : LOOSE;
    }

    /** Whether this is the night in which he comes: nobody has laughed him small yet, or somebody has asked him to be large once more. */
    public boolean his() {
        return this.first() || this.plays && this.open();
    }

    /** Whether nobody has laughed him small yet: the seventh night is still to be watched through. */
    public boolean first() {
        return this.open() && this.known() == LOOSE;
    }

    /** Whether he is large tonight only because he was asked to be. */
    public boolean plays() {
        return this.plays;
    }

    /** Whether he plays with this one: then he does not go along with them. */
    public boolean playsWith(ServerPlayerEntity player) {
        Map.Entry<UUID, Dreamer> host = this.plays ? Rooms.owner(this.run.server, this.run.plot) : null;
        return host != null && host.getKey().equals(player.getUuid());
    }

    /** How many times over he has got harder since it is a game; 0 in the night in which he comes by himself. */
    public int step() {
        return this.plays ? this.step : 0;
    }

    /** How many buttons are due in the morning for tonight's game, or 0. */
    public int prize() {
        return this.won ? PRIZE + this.step : 0;
    }

    public BogeyEntity him() {
        return this.him;
    }

    public boolean on(int lamp) {
        return this.on[lamp];
    }

    // ------------------------------------------------------------------ the lights
    private static synchronized void look() {
        if (moon != null) {
            return;
        }
        Sheet s = Room.sheet();
        List<int[]> m = new ArrayList<>(), b = new ArrayList<>(), f = new ArrayList<>(), c = new ArrayList<>();
        for (int y = 8; y <= 18; y++) {
            for (int z = 122; z <= 133; z++) {
                for (int x = 0; x <= 3; x++) {
                    if (s.name(x, y, z).contains("kind=moon")) {
                        m.add(new int[]{x, y, z});
                    }
                }
            }
        }
        for (int y = 56; y <= 66; y++) {
            for (int z = 8; z <= 20; z++) {
                for (int x = 116; x <= 130; x++) {
                    if (s.name(x, y, z).contains("kind=bulb")) {
                        b.add(new int[]{x, y, z});
                    }
                }
            }
        }
        // the cord of the coloured lights hangs in three bows over the long side of the bed
        for (int z = 150; z <= 247; z++) {
            double t = (z - 150) % 32 / 32.0;
            int y = 64 - (int)Math.round(Math.sin(t * Math.PI) * 9.0);
            if (s.get(1, y, z) == 0) {
                f.add(new int[]{1, y, z});
            }
        }
        // the curtains, drawn from both sides to the middle of the window
        for (int k = 0; k < 27; k++) {
            for (int x : new int[]{88 + k, 140 - k}) {
                for (int y = 42; y <= 113; y++) {
                    int z = 3 + (int)Math.round(0.6 + 0.6 * Math.sin(x * 1.15));
                    if (s.get(x, y, z) == 0) {
                        c.add(new int[]{x, y, z});
                    }
                }
            }
        }
        moon = m;
        bulb = b;
        fairy = f;
        curtain = c;
    }

    private static List<int[]> of(int lamp) {
        look();
        return lamp == MOON ? moon : lamp == DESK ? bulb : lamp == FAIRY ? fairy : curtain;
    }

    /** One of the blocks of a light as it is when it burns, and when it does not. */
    private static BlockState as(int lamp, int[] p, boolean on) {
        return switch (lamp) {
            case MOON -> glow(on ? "moon" : "moon_off");
            case DESK -> glow(on ? "bulb" : "bulb_off");
            case FAIRY -> Switches.FAIRY.getDefaultState().with(Properties.LIT, on).with(Switches.HUE, Math.floorMod(p[2] / 2, 6)).with(Switches.BULB, p[2] % 2 == 0);
            default -> on ? Blocks.AIR.getDefaultState() : com.windykindy49.dreamrift.bed.block.Mats.state("dreamrift:bed_cloth[color=" + (Math.floorMod(p[0] * 5 + p[1] * 3, 37) == 0 || p[1] >= 61 && p[1] <= 63 ? "yellow" : "blue") + "]");
        };
    }

    private static BlockState glow(String kind) {
        return com.windykindy49.dreamrift.bed.block.Mats.state("dreamrift:bed_glow[kind=" + kind + "]");
    }

    /** Lights one, or puts it out. {@code by}: whoever did, or null. */
    public void set(int lamp, boolean on, ServerPlayerEntity by) {
        if (this.on[lamp] == on) {
            return;
        }
        this.on[lamp] = on;
        this.todo.removeIf(t -> (Integer)t[0] == lamp);
        for (int[] p : of(lamp)) {
            this.todo.add(new Object[]{lamp, p, on});
        }
        BlockPos s = this.run.pos(SWITCH[lamp][0], SWITCH[lamp][1], SWITCH[lamp][2]);
        BlockState is = this.run.world().getBlockState(s);
        if (is.isOf(Switches.SWITCH)) {
            this.run.world().setBlockState(s, is.with(Properties.LIT, on), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
        }
        Vec3d at = this.lamp(lamp);
        this.run.sound(lamp == WINDOW ? BedSounds.CLOTH : on ? BedSounds.LAMP_ON : BedSounds.TORCH_OFF, at, lamp == WINDOW ? 5.0F : 3.0F, lamp == WINDOW ? 0.7F : 1.2F);
        if (this.him != null && this.run.dark()) {
            if (on) {
                this.run.frighten(-LIT);
            } else {
                this.run.frighten(CLAPPED);
            }
        }
        if (by != null) {
            BedLearn.learn(by, "bed_bogey");
        }
    }

    /** One has touched a switch. */
    public void touched(ServerPlayerEntity by, String kind) {
        for (int i = 0; i < LAMPS; i++) {
            if (KIND[i].equals(kind) && this.laid) {
                this.set(i, !this.on[i], by);
            }
        }
    }

    /** The cords that lead from each light to where it is switched: one who follows them needs no telling. */
    private void cords() {
        this.cord(Direction.EAST, "down", "white", 1, 4, 128, 1, 8, 128);
        // the coloured lights: down behind the foot of the bed, along the wall, and out to the leg of the little cupboard
        this.cord(Direction.EAST, "start", "green", 1, 63, 248, 1, 63, 248);
        this.cord(Direction.EAST, "down", "green", 1, 1, 248, 1, 62, 248);
        this.cord(Direction.EAST, "foot", "green", 1, 0, 248, 1, 0, 248);
        this.cord(Direction.EAST, "floor", "green", 2, 0, 248, 51, 0, 248);
        this.cord(Direction.SOUTH, "turn", "green", 52, 0, 248, 52, 0, 248);
        this.cord(Direction.NORTH, "floor", "green", 52, 0, 230, 52, 0, 247);
        this.cord(Direction.NORTH, "turn", "green", 52, 0, 229, 52, 0, 229);
        // the curtain is drawn with a rope
        this.cord(Direction.SOUTH, "hang", "gold", 142, 41, 9, 142, 113, 9);
    }

    private void cord(Direction looks, String runs, String tone, int x0, int y0, int z0, int x1, int y1, int z1) {
        ServerWorld world = this.run.world();
        BlockState s = Switches.WIRE.getDefaultState().with(com.windykindy49.dreamrift.bed.block.Mats.FACING, looks).with(Switches.RUN, runs).with(Switches.TONE, tone);
        for (BlockPos p : BlockPos.iterate(this.run.pos(x0, y0, z0), this.run.pos(x1, y1, z1))) {
            BlockState is = world.getBlockState(p);
            // (it lies on the dust, and what somebody has built there stays)
            if (is.isAir() || is.isOf(com.windykindy49.dreamrift.bed.block.BedBlocks.DUST)) {
                world.setBlockState(p, s, Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            }
        }
    }

    public Vec3d lamp(int lamp) {
        return this.run.at(AT[lamp][0], AT[lamp][1], AT[lamp][2]);
    }

    public Vec3d before(int lamp) {
        return this.run.at(BEFORE[lamp][0], 0.0, BEFORE[lamp][1]);
    }

    /** The light that burns nearest to a place, or -1. */
    public int nearest(Vec3d from) {
        int best = -1;
        double far = Double.MAX_VALUE;
        for (int i = 0; i < LAMPS; i++) {
            double q = this.before(i).squaredDistanceTo(from);
            if (this.on[i] && q < far) {
                far = q;
                best = i;
            }
        }
        return best;
    }

    public int burning() {
        int n = 0;
        for (boolean b : this.on) {
            n += b ? 1 : 0;
        }
        return n;
    }

    // ------------------------------------------------------------------ the night
    void lay() {
        if (!this.open()) {
            return;
        }
        ServerWorld world = this.run.world();
        look();
        if (!this.laid) {
            this.laid = true;
            this.cords();
            for (int i = 0; i < LAMPS; i++) {
                Switches.whole(this.run.pos(SWITCH[i][0], SWITCH[i][1], SWITCH[i][2]), LOOKS[i], KIND[i], true).forEach((at, s) -> {
                    if (world.getBlockState(at).isAir() || world.getBlockState(at).isOf(Switches.SWITCH) || world.getBlockState(at).isOf(com.windykindy49.dreamrift.bed.block.BedBlocks.DUST)) {
                        world.setBlockState(at, s, Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                    }
                });
                // in the evening everything is lit
                this.on[i] = false;
                this.set(i, true, null);
            }
        }
        if (this.known() == GUARDS) {
            this.lump(this.run.at(LIES[0], LIES[1], LIES[2]));
        }
    }

    private void lump(Vec3d at) {
        if (this.him != null) {
            this.him.discard();
        }
        BogeyEntity b = new BogeyEntity(BedEntities.BOGEY, this.run.world());
        b.refreshPositionAndAngles(at.x, at.y, at.z, -90.0F, 0.0F);
        b.at(BogeyEntity.LUMP);
        this.run.world().spawnEntity(b);
        this.run.keep(b);
        this.him = b;
    }

    /** How long the dark lasts tonight. */
    int lasts(int usual) {
        return this.his() ? Math.max(usual, LASTS) : usual;
    }

    void tick() {
        ServerWorld world = this.run.world();
        for (int i = 0; i < 170 && !this.todo.isEmpty(); i++) {
            Object[] t = this.todo.poll();
            int[] p = (int[])t[1];
            BlockPos at = this.run.pos(p[0], p[1], p[2]);
            BlockState is = world.getBlockState(at), to = as((Integer)t[0], p, (Boolean)t[2]);
            if (is != to && (is.isAir() || is.getHardness(world, at) < 0.0F)) {
                world.setBlockState(at, to, Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
            }
        }
        if (this.plays && this.run.phase() != NightRun.Phase.EVENING && !this.run.dark()) {
            // (it has grown light, or the child has woken: that was it for tonight)
            this.ends();
        }
        if (!this.his() || !this.run.dark()) {
            return;
        }
        if (this.him == null || this.him.isRemoved()) {
            this.comes();
            return;
        }
        if (this.him.stage() == BogeyEntity.LUMP) {
            return;
        }
        if (this.run.ticks() % 10 == 0) {
            float fear = this.run.fear();
            int is = this.him.stage(), to = is;
            // (a little must happen before he changes back, or he would not know himself how large he is)
            if (is == BogeyEntity.VAST) {
                to = fear < CUPBOARD && this.burning() >= LAMPS - 1 || fear < CUPBOARD - 8.0F ? BogeyEntity.LARGE : is;
            } else if (is == BogeyEntity.LARGE) {
                to = fear >= CUPBOARD + 7.0F ? BogeyEntity.VAST : fear < ANYBODY ? BogeyEntity.SMALL : is;
            } else if (is == BogeyEntity.SMALL) {
                to = fear >= ANYBODY + 8.0F ? BogeyEntity.LARGE : is;
            }
            if (to != is) {
                this.him.becomes(to);
                if (to == BogeyEntity.SMALL) {
                    this.under();
                }
            }
        }
    }

    /** The door has shut, and for a while nothing happens at all. Then the lights go out, all four. */
    private void comes() {
        this.came++;
        if (this.came == 40) {
            for (int i = 0; i < LAMPS; i++) {
                this.set(i, false, null);
            }
            this.run.sound(BedSounds.BOGEY_CLAPS, this.run.at(100.0, 30.0, 150.0), 9.0F, 0.7F);
        }
        if (this.came >= 100) {
            BogeyEntity b = new BogeyEntity(BedEntities.BOGEY, this.run.world());
            Vec3d at = this.run.at(150.0, 0.0, 128.0);
            b.refreshPositionAndAngles(at.x, at.y, at.z, 110.0F, 0.0F);
            b.bodyYaw = b.headYaw = 110.0F;
            this.run.world().spawnEntity(b);
            this.run.keep(b);
            this.him = b;
            this.run.frighten(Math.max(0.0F, Math.min(96.0F, COMES + 2.0F * this.step()) - this.run.fear()));
            this.run.sound(BedSounds.BOGEY_COMES, at.add(0.0, 40.0, 0.0), 10.0F, 1.0F);
            for (ServerPlayerEntity p : this.run.players()) {
                BedLearn.learn(p, "bed_bogey");
            }
        }
    }

    /** He is no larger than anybody now, and is gone from where he stood: under the bed, if one looks. */
    private void under() {
        Vec3d at = Rooms.local(this.him.getPos());
        if (at.x > Room.BED_X1 - 2 || at.z < Room.BED_Z0 + 2) {
            Vec3d to = this.run.at(Room.BED_X1 - 4.0, 0.0, 176.0);
            this.him.refreshPositionAndAngles(to.x, to.y, to.z, 90.0F, 0.0F);
        }
        this.him.setVelocity(Vec3d.ZERO);
        this.him.hides();
    }

    /** What he does to the child in a second, for {@link Child}. Instead of what else the dark does to it: next to him nothing else counts. */
    boolean fears(Map<String, Float> why) {
        if (!this.his() || this.him == null || this.him.isRemoved()) {
            return false;
        }
        why.clear();
        int out = LAMPS - this.burning();
        float hard = 1.0F + 0.08F * this.step();
        switch (this.him.stage()) {
            case BogeyEntity.VAST -> why.put("bogey", VAST * hard);
            case BogeyEntity.LARGE -> why.put("bogey", this.him.does() == BogeyEntity.SHRINKS ? -0.6F : OUT * out * hard);
            case BogeyEntity.SMALL -> why.put("bogey", HIDES * hard);
            default -> why.put("bogey", -1.0F);
        }
        why.put("lamps", -BURNS * this.burning());
        return true;
    }

    public void drew(int which) {
        this.run.frighten(-DRAWN);
    }

    /** Somebody has struck him. */
    public void struck(boolean small) {
        this.run.frighten(small ? STRUCK * 3.0F : STRUCK);
    }

    /** He has set his foot down: whatever stood on the edge of a shelf comes down. */
    public void shakes(BogeyEntity b, boolean vast) {
        ServerWorld world = this.run.world();
        BedNet.shakes(this.run, vast ? 1.0F : 0.45F, b.getPos());
        if (!vast) {
            return;
        }
        for (ServerPlayerEntity p : this.run.players()) {
            Vec3d l = Rooms.local(p.getPos());
            if (l.y > 45.0 || l.x > Room.W || l.y < Room.BED_UNDER && l.x < Room.BED_X1 && l.z > Room.BED_Z0 || world.random.nextInt(3) == 0) {
                continue;
            }
            double a = world.random.nextDouble() * Math.PI * 2.0, r = 1.5 + world.random.nextDouble() * 4.0;
            BlockPos at = BlockPos.ofFloored(p.getX() + Math.cos(a) * r, p.getY() + 19.0, p.getZ() + Math.sin(a) * r);
            if (!world.getBlockState(at).isAir()) {
                continue;
            }
            FallingBlockEntity book = FallingBlockEntity.spawnFromBlock(world, at, BedThings.BOOK_PILE.getDefaultState());
            book.setHurtEntities(0.35F, 7);
            book.setDestroyedOnLanding();
            book.dropItem = false;
            world.playSound(null, at, BedSounds.PAPER, SoundCategory.BLOCKS, 1.2F, 0.6F);
        }
    }

    // ------------------------------------------------------------------ the end of it
    /** Somebody has made a face at him, and he could not help it. What is left of him is black, and soft, and is afraid of the dark itself. */
    public void laughed(BogeyEntity b, ServerPlayerEntity by) {
        b.becomes(BogeyEntity.LUMP);
        this.run.sound(BedSounds.BOGEY_LAUGHS, b.getPos(), 2.0F, 1.5F);
        this.run.frighten(-100.0F);
        for (int i = 0; i < LAMPS; i++) {
            this.set(i, true, null);
        }
        for (ServerPlayerEntity p : this.run.players()) {
            BedLearn.grant(p, "bogey_laughed");
            BedLearn.learn(p, "bed_bogey_after");
            Dreamer with = DreamerState.of(p);
            if (com.windykindy49.dreamrift.block.Keepsakes.due(with, "bogey", p.getRandom())) {
                with.memory.putBoolean("bogey_horns", true);
            }
        }
        if (this.plays) {
            // it was a game: he is again what he was before it, and there is nothing to be decided
            Map.Entry<UUID, Dreamer> host = Rooms.owner(this.run.server, this.run.plot);
            if (host != null) {
                host.getValue().bump("bogey_games", 1);
            }
            this.won = true;
            this.world().spawnParticles(net.minecraft.particle.ParticleTypes.HEART, b.getX(), b.getY() + 1.2, b.getZ(), 5, 0.4, 0.3, 0.4, 0.0);
            this.ends();
            this.run.dawns();
            return;
        }
        this.asks(by);
    }

    private ServerWorld world() {
        return this.run.world();
    }

    /** Whether one can ask him to be large tonight: he is known, and it is not yet morning. */
    public boolean ready() {
        return this.open() && this.known() != LOOSE && !this.plays && (this.run.phase() == NightRun.Phase.EVENING || this.run.dark());
    }

    /** He has missed how large he was. Tonight he is that large once more: whoever else would have come makes way for him, and as soon as it is dark he claps his hands. If it is dark already, the dark begins anew. */
    private void begins(ServerPlayerEntity by, Dreamer d) {
        this.step = Math.max(0, Math.min(HARDER, d.count("bogey_games")));
        this.before = this.run.fear();
        this.plays = true;
        this.won = false;
        this.came = 0;
        Vec3d at = this.him == null || this.him.isRemoved() ? by.getPos() : this.him.getPos();
        if (this.him != null) {
            this.him.discard();
            this.him = null;
        }
        this.world().spawnParticles(net.minecraft.particle.ParticleTypes.SQUID_INK, at.x, at.y + 0.6, at.z, 24, 0.5, 0.5, 0.5, 0.05);
        this.run.sound(BedSounds.BOGEY_LAUGHS, at, 1.6F, 0.9F);
        this.run.foes.makesWay();
        this.run.anew();
    }

    /** The game is over, however it went: he is as small as he was, and with whom, or where, he was. */
    private void ends() {
        this.plays = false;
        BogeyEntity b = this.him;
        boolean there = b != null && !b.isRemoved(), stays = this.known() == GUARDS;
        if (there && stays && b.stage() == BogeyEntity.LUMP) {
            return;
        }
        this.him = null;
        if (there) {
            this.world().spawnParticles(net.minecraft.particle.ParticleTypes.SQUID_INK, b.getX(), b.getY() + 1.0, b.getZ(), 30, 1.0, 1.0, 1.0, 0.05);
            b.discard();
        }
        if (stays) {
            this.lump(this.run.at(LIES[0], LIES[1], LIES[2]));
        }
    }

    /** Nobody is here any more: if they left in the middle of the game, that is the end of it, and the child is no more afraid than it was before. */
    void left() {
        if (this.plays) {
            this.plays = false;
            this.run.frighten(Math.min(0.0F, this.before - this.run.fear()));
        }
    }

    /** Whether he can be asked to come, or to stay: nobody is afraid of him any more. */
    private boolean tame() {
        return this.open() && !this.plays && (this.known() == WITH || this.him != null && !this.him.isRemoved() && this.him.stage() == BogeyEntity.LUMP);
    }

    /** Whoever's room it is, or, the first time, whoever is there while they are not, is asked what is to become of him. Later nobody but they can ask him anything: a guest may stroke him. */
    public void asks(ServerPlayerEntity player) {
        if (!this.tame()) {
            return;
        }
        Map.Entry<UUID, Dreamer> host = Rooms.owner(this.run.server, this.run.plot);
        ServerPlayerEntity whose = player;
        if (host != null && !host.getKey().equals(player.getUuid())) {
            if (this.known() != LOOSE) {
                if (this.him != null) {
                    this.world().spawnParticles(net.minecraft.particle.ParticleTypes.HEART, this.him.getX(), this.him.getY() + 1.2, this.him.getZ(), 1, 0.2, 0.1, 0.2, 0.0);
                    this.run.sound(BedSounds.BOGEY_LAUGHS, this.him.getPos(), 0.6F, 1.8F);
                }
                return;
            }
            ServerPlayerEntity own = this.run.server.getPlayerManager().getPlayer(host.getKey());
            whose = own != null && this.run.players().contains(own) ? own : player;
        }
        this.asked = whose.getUuid();
        BedNet.choice(whose, this.known(), this.ready());
    }

    /** His dreamer has touched him who goes with them. In their own room they can think again. */
    public static boolean asked(ServerPlayerEntity player) {
        NightRun run = Rooms.run(player);
        if (run == null || run.bogeyman.known() != WITH || !run.bogeyman.tame()) {
            return false;
        }
        Map.Entry<UUID, Dreamer> host = Rooms.owner(run.server, run.plot);
        if (host == null || !host.getKey().equals(player.getUuid())) {
            return false;
        }
        run.bogeyman.asks(player);
        return true;
    }

    /** What has been chosen: {@link #STAYS}, {@link #COMES_ALONG} or {@link #PLAYS}. The first time, the night is over with it. */
    public void chosen(ServerPlayerEntity by, int what) {
        int was = this.known();
        if (!by.getUuid().equals(this.asked) || !this.tame()) {
            return;
        }
        this.asked = null;
        Map.Entry<UUID, Dreamer> host = Rooms.owner(this.run.server, this.run.plot);
        Dreamer d = host == null ? DreamerState.of(by) : host.getValue();
        if (what == PLAYS) {
            if (this.ready()) {
                this.begins(by, d);
            }
            return;
        }
        boolean with = what == COMES_ALONG;
        if (was == (with ? WITH : GUARDS)) {
            return;
        }
        ServerPlayerEntity whose = host == null ? by : this.run.server.getPlayerManager().getPlayer(host.getKey());
        this.run.record().putInt("bogey", with ? WITH : GUARDS);
        d.memory.putString("bogey", with ? "with" : "guards");
        ServerWorld world = this.run.world();
        Vec3d at = this.him == null || this.him.isRemoved() ? by.getPos() : this.him.getPos();
        world.spawnParticles(net.minecraft.particle.ParticleTypes.HEART, at.x, at.y + 1.2, at.z, 5, 0.4, 0.3, 0.4, 0.0);
        this.run.sound(BedSounds.BOGEY_LAUGHS, at, 1.2F, 1.7F);
        if (with) {
            com.windykindy49.dreamrift.core.Companions.joins(whose, d, "bogey");
            if (this.him != null) {
                this.him.discard();
                this.him = null;
            }
        } else {
            com.windykindy49.dreamrift.bed.Bogle.leaves(d);
            if (this.him == null || this.him.isRemoved()) {
                this.lump(this.run.at(LIES[0], LIES[1], LIES[2]));
            }
        }
        this.run.save();
        if (was == LOOSE) {
            this.run.dawns();
        }
    }

    /** Whether the dreamer whose dream this is has him under their bed: then nightmares come half as often. */
    public static boolean guards(Dreamer d) {
        return Bed.OPEN > 0 && d.memory.getString("bogey").equals("guards");
    }

    /** The evening begins: one of the things its dreamer has lost awake lies under the bed. */
    void strews() {
        Map.Entry<UUID, Dreamer> host = Rooms.owner(this.run.server, this.run.plot);
        if (host != null && (this.run.opened() & Opened.BELOW) != 0) {
            com.windykindy49.dreamrift.bed.Lost.lay(this.run, host.getValue());
        }
    }

    /** The places where he may hide, for whoever wants to know that one can get there. */
    public static int[][] hides() {
        return Below.HIDES;
    }

    /** Where the switches are, in the measure of the room. */
    public static int[][] switches() {
        return SWITCH;
    }
}
