package com.windykindy49.dreamrift.bed.night;

import com.windykindy49.dreamrift.bed.Bed;
import com.windykindy49.dreamrift.bed.BedNet;
import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.BedState;
import com.windykindy49.dreamrift.bed.Gifts;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.room.Room;
import com.windykindy49.dreamrift.bed.room.Strip;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.waking.Lucid;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LightType;

/**
 * One night in one room, from the moment the door is set ajar till the child wakes of itself, or of fright. The evening is for finding and
 * building; then the light goes out, what was lost under the furniture gets up, and it all goes to the bed; and then it is morning.
 *
 * <p>The room has a clock of its own. A night that was begun is gone on with if one comes back in the same sleep, and a room nobody is in
 * stands still.
 */
public final class NightRun {
    /** How long the evening lasts, while the door stands ajar, in ticks. */
    public static int EVENING = 4800;
    /** How long the dark lasts, in ticks. */
    public static int DARKNESS = 6000;
    /** How long the morning takes to come, in ticks. */
    public static int DAWN = 220;
    /** How long the light under the ceiling stays on after the child has woken and cried, in ticks. */
    public static int CRYING = 100;
    /** How long the door takes to be set ajar when one comes in. */
    public static final int OPENS = 50;
    /** The nights that have something of their own: the later ones are like the last of them. */
    public static final int TOLD = 7;

    public enum Phase {
        EVENING, DARK, DAWN, CRY, OVER
    }

    public final int plot;
    public final MinecraftServer server;
    private final NbtCompound save;
    private Phase phase = Phase.EVENING;
    private int ticks, night;
    private float fear;
    private int alone;
    private final Set<UUID> watched = new HashSet<>();
    private final StripLight strip;
    public final Finds finds;
    public final Foes foes;
    public final Child child;
    public final Field field;
    public final DollHouse house;
    public final Closet closet;
    public final Chair chair;
    public final Bogeyman bogeyman;
    public final Ways ways;

    private NightRun(MinecraftServer server, int plot) {
        this.server = server;
        this.plot = plot;
        this.save = BedState.of(server).room(plot);
        this.strip = new StripLight(this);
        this.finds = new Finds(this);
        this.foes = new Foes(this);
        this.child = new Child(this);
        this.field = new Field(this);
        this.house = new DollHouse(this);
        this.closet = new Closet(this);
        this.chair = new Chair(this);
        this.bogeyman = new Bogeyman(this);
        this.ways = new Ways(this);
    }

    /** Begins the night of a room, or goes on with the one that was left in this same sleep. */
    public static NightRun begin(MinecraftServer server, int plot) {
        NightRun run = new NightRun(server, plot);
        Map.Entry<UUID, Dreamer> host = Rooms.owner(server, plot);
        long sleep = host == null ? 0L : host.getValue().sleepStart;
        run.night = Math.min(TOLD, (host == null ? 0 : Bed.story(host.getValue())) + 1);
        if (run.save.getLong("sleep") == sleep && run.save.contains("phase") && !run.save.getBoolean("over")) {
            run.phase = Phase.values()[Math.max(0, Math.min(1, run.save.getInt("phase")))];
            run.ticks = run.save.getInt("ticks");
            run.fear = run.save.getFloat("fear");
            run.night = Math.max(1, run.save.getInt("night"));
            run.strip.from(run.save.getInt("strip"));
        } else {
            int strip = run.save.getInt("strip");
            run.save.putLong("sleep", sleep);
            run.save.putBoolean("over", false);
            run.save.putInt("version", Room.VERSION);
            run.save.putInt("nights", run.save.getInt("nights") + 1);
            run.strip.from(strip);
            run.fresh = true;
        }
        run.save();
        return run;
    }

    private boolean fresh, laid;
    /** Who has come in first tonight, till the drawing of this evening hangs by the crack. */
    private String drew;

    public ServerWorld world() {
        return Rooms.world(this.server);
    }

    public Phase phase() {
        return this.phase;
    }

    public int ticks() {
        return this.ticks;
    }

    /** Which night of the dreamer's this is: 1, 2, 3 and so on. */
    public int night() {
        return this.night;
    }

    /** How many nights have been begun in this room, whatever came of them. */
    public int count() {
        return this.save.getInt("nights");
    }

    /** Which places of the room stand open: see {@link com.windykindy49.dreamrift.bed.room.Opened}. */
    public int opened() {
        return this.save.getInt("opened");
    }

    public NbtCompound record() {
        return this.save;
    }

    public float fear() {
        return this.fear;
    }

    /** The child grows more afraid, or, by less than nothing, less. */
    public void frighten(float by) {
        if (this.phase == Phase.DARK || by < 0.0F) {
            this.fear = Math.max(0.0F, Math.min(100.0F, this.fear + by));
        }
    }

    /** How far open the door is, 0 to 1. */
    public double open() {
        return this.phase != Phase.EVENING ? 0.0 : openAt(this.ticks);
    }

    /** The same for a time of the evening: it is set ajar first, and then closes. Both sides of the game reckon by this. */
    public static double openAt(double ticks) {
        if (ticks < OPENS) {
            double t = Math.max(0.0, ticks / OPENS);
            return t * t * (3.0 - 2.0 * t);
        }
        return Strip.open((ticks - OPENS) / Math.max(1.0, EVENING - OPENS));
    }

    public List<ServerPlayerEntity> players() {
        ServerWorld world = this.world();
        List<ServerPlayerEntity> in = new ArrayList<>();
        if (world != null) {
            for (ServerPlayerEntity p : world.getPlayers()) {
                if (Rooms.plotAt(p.getX()) == this.plot && Rooms.strip(p.getZ()) == 0 && p.isAlive()) {
                    in.add(p);
                }
            }
        }
        return in;
    }

    /** Whether this is the night of a sleep that is over: whoever's room it is has woken since, and fallen asleep again. */
    public boolean old() {
        Map.Entry<UUID, Dreamer> host = Rooms.owner(this.server, this.plot);
        return host != null && host.getValue().sleepStart != this.save.getLong("sleep");
    }

    /** Whether nobody has been in the room for a while. */
    public boolean empty() {
        return this.alone > 40;
    }

    public BlockPos pos(int x, int y, int z) {
        return Rooms.pos(this.plot, x, y, z);
    }

    public Vec3d at(double x, double y, double z) {
        return Rooms.at(this.plot, x, y, z);
    }

    /** Whether light lies on a place: that of the door, or of a lamp near by. What lies in light is a thing; what stands in the dark may be something else. */
    public boolean lit(Vec3d where) {
        Vec3d p = Rooms.local(where);
        if (this.phase == Phase.EVENING && p.y < Strip.HIGH && Strip.in(p.x, p.z, this.open())) {
            return true;
        }
        return this.house.shines(p) || this.world().getLightLevel(LightType.BLOCK, BlockPos.ofFloored(where.x, where.y + 0.4, where.z)) >= LIGHT;
    }

    /** From how bright a lamp what stands in its light is a thing and no more. */
    public static int LIGHT = 10;

    /** Whether what gets up in the dark may be up now. */
    public boolean dark() {
        return this.phase == Phase.DARK;
    }

    public void join(ServerPlayerEntity player) {
        this.alone = 0;
        this.watched.add(player.getUuid());
        if (!this.laid) {
            this.laid = true;
            this.child.lay();
            this.foes.lay();
            this.house.lay();
            this.closet.lay();
            this.bogeyman.lay();
            this.ways.lay();
            this.unrolls();
            Gifts.pets(this);
            if (this.fresh) {
                com.windykindy49.dreamrift.bed.draw.Scribbles.morning(this);
                this.finds.scatter();
                com.windykindy49.dreamrift.guard.strange.RugFind.lies(this);
                this.bogeyman.strews();
                this.drew = player.getGameProfile().getName();
                Gifts.own(this);
            } else {
                com.windykindy49.dreamrift.bed.draw.Scribbles.recall(this);
            }
        } else {
            this.foes.lay();
        }
        BedNet.night(player, this);
        BedLearn.entered(player, this);
    }

    /** How many have watched here tonight, whether they still do or not. */
    public int watchers() {
        return this.watched.size();
    }

    /** One goes out of the room, awake or not. What they put in the shoe box goes with them. */
    public void part(ServerPlayerEntity player) {
        Gifts.collect(this, player);
        this.save();
    }

    /** One has fallen here: what they found tonight stays lying in a bundle where they fell. */
    public void fell(ServerPlayerEntity player, Dreamer d) {
        Gifts.bundle(this, player, d);
        for (ServerPlayerEntity p : this.players()) {
            this.play(p, BedSounds.STIR, 0.7F, 1.0F);
        }
    }

    /** Whether somebody here stands still in the middle of the dream and knows it for one. For so long the night stands still with them: it gets no later, and the child is not frightened. */
    private boolean stands(List<ServerPlayerEntity> in) {
        for (ServerPlayerEntity p : in) {
            if (Lucid.active(p)) {
                return true;
            }
        }
        return false;
    }

    private int stood;

    public void tick() {
        List<ServerPlayerEntity> in = this.players();
        if (in.isEmpty()) {
            this.alone++;
            return;
        }
        this.alone = 0;
        if (this.drew != null && com.windykindy49.dreamrift.bed.draw.PictureEntity.tells(this, this.drew)) {
            this.drew = null;
        }
        if (this.stands(in)) {
            // (what they see goes by itself between two words of the server, so it is told all the same)
            if (++this.stood % 10 == 0) {
                this.tell();
            }
            return;
        }
        this.ticks++;
        ServerWorld world = this.world();
        switch (this.phase) {
            case EVENING -> {
                this.strip.to(this.open());
                if (this.ticks == 2) {
                    this.sound(BedSounds.DOOR_OPENS, this.at(Room.W - 2, 40, 196), 6.0F, 1.0F);
                }
                if (this.ticks == EVENING - 600) {
                    this.sound(BedSounds.DOOR_CREAKS, this.at(Room.W - 2, 40, 196), 5.0F, 0.9F);
                }
                if (this.ticks >= EVENING) {
                    this.phase = Phase.DARK;
                    this.ticks = 0;
                    this.sound(BedSounds.DOOR_SHUTS, this.at(Room.W - 2, 40, 196), 6.0F, 1.0F);
                    this.tell();
                    this.save();
                    BedLearn.all(this, "dark");
                }
            }
            case DARK -> {
                this.strip.to(0.0);
                this.child.tick();
                if (this.fear >= 100.0F) {
                    this.cry();
                } else if (this.ticks >= this.darkness()) {
                    this.dawns();
                }
            }
            case DAWN -> {
                this.fear = Math.max(0.0F, this.fear - 1.0F);
                if (this.ticks >= DAWN) {
                    this.over(true);
                    return;
                }
            }
            case CRY -> {
                if (this.ticks >= CRYING) {
                    this.over(false);
                    return;
                }
            }
            default -> {
            }
        }
        if (this.ticks % 5 == 0) {
            this.under(in);
        }
        this.strip.tick(world);
        this.field.tick();
        this.foes.tick();
        this.finds.tick();
        this.house.tick();
        this.bogeyman.tick();
        this.child.always();
        if (this.ticks % 30 == 0) {
            this.ways.tick();
        }
        if (this.ticks % 10 == 0) {
            this.tell();
        }
        if (this.ticks % 200 == 0) {
            this.save();
        }
    }

    /** How far in under the bed one comes before one is going out again, in blocks from where its shadow begins. */
    private static final double UNDER = 13.0;

    /**
     * Under the great bed it is dark, and there is no other side: whoever goes on far enough finds that they are walking towards the place
     * they went in by.
     */
    private void under(List<ServerPlayerEntity> in) {
        if ((this.opened() & com.windykindy49.dreamrift.bed.room.Opened.BELOW) != 0) {
            // (from the seventh night on there is)
            return;
        }
        for (ServerPlayerEntity p : in) {
            Vec3d at = Rooms.local(p.getPos());
            if (at.y > Room.BED_UNDER || at.x < Room.BED_X0 || at.x > Room.BED_X1 || at.z < Room.BED_Z0 || at.z > Room.BED_Z1 || p.isSpectator()) {
                continue;
            }
            double east = Room.BED_X1 - at.x, north = at.z - Room.BED_Z0;
            if (Math.min(east, north) > UNDER) {
                double x = east < north ? Room.BED_X1 - UNDER + 1.0 : at.x, z = east < north ? at.z : Room.BED_Z0 + UNDER - 1.0;
                float out = east < north ? -90.0F : 180.0F;
                Vec3d to = this.at(x, at.y, z);
                p.networkHandler.requestTeleport(to.x, to.y, to.z, out, p.getPitch());
                p.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.DARKNESS, 45, 0, false, false, false));
                this.play(p, BedSounds.STIR, 0.35F, 0.7F);
            }
        }
    }

    /** How long the dark lasts tonight, in ticks. */
    public int darkness() {
        return this.bogeyman.lasts(DARKNESS);
    }

    /** He is asked to be large in the middle of the dark: then the dark begins anew. */
    void anew() {
        if (this.phase == Phase.DARK) {
            this.ticks = 0;
        }
        this.tell();
        this.save();
    }

    /** It grows light: the night has been watched through. */
    void dawns() {
        this.phase = Phase.DAWN;
        this.ticks = 0;
        this.sound(BedSounds.DAWN, this.at(100, 40, 125), 8.0F, 1.0F);
        this.tell();
    }

    /** The child has woken, and cries; the light goes on under the ceiling, and by it there is nothing there. */
    private void cry() {
        this.phase = Phase.CRY;
        this.ticks = 0;
        this.sound(BedSounds.CHILD_CRIES, this.at(Room.HEAD[0], Room.HEAD[1], Room.HEAD[2]), 9.0F, 1.0F);
        this.sound(BedSounds.LAMP_ON, this.at(100, 100, 118), 9.0F, 1.0F);
        this.child.lamp(true);
        this.tell();
        BedLearn.all(this, "fear");
    }

    /** The night is at its end: all who are here wake. A night watched through till morning counts, and has its gift. */
    private void over(boolean morning) {
        this.phase = Phase.OVER;
        this.save.putBoolean("over", true);
        if (!morning) {
            this.child.lamp(false);
        }
        List<ServerPlayerEntity> in = this.players();
        Map.Entry<UUID, Dreamer> host = Rooms.owner(this.server, this.plot);
        // the host last: with them the dream goes out
        in.sort((a, b) -> Boolean.compare(host != null && a.getUuid().equals(host.getKey()), host != null && b.getUuid().equals(host.getKey())));
        for (ServerPlayerEntity player : in) {
            Dreamer d = DreamerState.of(player);
            if (morning) {
                Gifts.lived(this, player, d);
            } else {
                Gifts.leaveFound(this, player, d);
            }
        }
        this.save();
        for (ServerPlayerEntity player : in) {
            SleepManager.wake(player, morning ? SleepManager.Wake.SELF : SleepManager.Wake.ENDED, 0.0F, null);
        }
    }

    public void save() {
        this.save.putInt("phase", this.phase.ordinal());
        this.save.putInt("ticks", this.ticks);
        this.save.putFloat("fear", this.fear);
        this.save.putInt("night", this.night);
        this.save.putInt("strip", this.strip.step());
        this.foes.save(this.save);
        this.closet.save(this.save);
        BedState.of(this.server).markDirty();
    }

    private final List<net.minecraft.entity.Entity> kept = new ArrayList<>();

    /** This one belongs to the night, and goes with it. */
    public void keep(net.minecraft.entity.Entity e) {
        this.kept.add(e);
    }

    /** Nobody is here any more: what was up lies down, and the room waits. */
    public void close() {
        this.bogeyman.left();
        this.save();
        com.windykindy49.dreamrift.bed.draw.Holes.shutIn(this);
        this.kept.forEach(net.minecraft.entity.Entity::discard);
        this.kept.clear();
        this.foes.clear();
        this.child.gone();
    }

    /** Tells everybody here how the night stands. */
    public void tell() {
        for (ServerPlayerEntity p : this.players()) {
            BedNet.night(p, this);
        }
    }

    public void sound(SoundEvent what, Vec3d where, float loud, float pitch) {
        this.world().playSound(null, where.x, where.y, where.z, what, SoundCategory.AMBIENT, loud, pitch);
    }

    private void play(ServerPlayerEntity to, SoundEvent what, float loud, float pitch) {
        to.playSound(what, SoundCategory.AMBIENT, loud, pitch);
    }

    /** One has lain down in the bed of a matchbox. When all who are here have, the evening goes by without their noticing. */
    public void rest(ServerPlayerEntity player, BlockPos bed) {
        if (this.phase != Phase.EVENING || this.ticks < OPENS || this.ticks > EVENING - 400) {
            player.sendMessage(net.minecraft.text.Text.translatable("message.dreamrift.bed.no_rest"), true);
            return;
        }
        this.resting.put(player.getUuid(), this.world().getTime());
        List<ServerPlayerEntity> in = this.players();
        int lie = 0;
        // (the others hear that somebody has lain down)
        this.sound(BedSounds.CLOTH, Vec3d.ofCenter(bed), 2.0F, 1.25F);
        for (ServerPlayerEntity p : in) {
            lie += this.world().getTime() - this.resting.getOrDefault(p.getUuid(), -1000L) < 200L ? 1 : 0;
        }
        if (lie < in.size()) {
            this.world().spawnParticles(com.windykindy49.dreamrift.registry.ModParticles.DREAM_DUST, bed.getX() + 0.5, bed.getY() + 0.7, bed.getZ() + 0.5, 5, 0.3, 0.1, 0.3, 0.01);
            return;
        }
        this.resting.clear();
        this.ticks = EVENING - 300;
        for (ServerPlayerEntity p : in) {
            BedNet.crawl(p, BedNet.IN);
            BedNet.crawl(p, BedNet.THERE);
        }
        this.tell();
    }

    private final Map<UUID, Long> resting = new java.util.HashMap<>();

    /** For those who stage pictures of a night, and for its tests: the night stands at once where it is told to. */
    public void set(Phase phase, int ticks, float fear) {
        this.phase = phase;
        this.ticks = ticks;
        this.fear = fear;
        this.strip.to(this.open());
        this.tell();
    }

    /** From the night of the desk on the tailor's tape hangs down from it to the floor, and one can climb it. */
    private void unrolls() {
        if (this.night() < 3) {
            return;
        }
        int[] t = com.windykindy49.dreamrift.bed.room.Room.TAPE;
        int top = com.windykindy49.dreamrift.bed.room.Room.DESK_TOP;
        net.minecraft.block.BlockState hangs = com.windykindy49.dreamrift.bed.block.BedBlocks.TAPE.getDefaultState().with(com.windykindy49.dreamrift.bed.block.Mats.FACING, net.minecraft.util.math.Direction.SOUTH),
            lies = com.windykindy49.dreamrift.bed.block.BedBlocks.TAPE_FLAT.getDefaultState();
        for (int x = t[0]; x <= t[0] + 1; x++) {
            for (int y = t[1]; y < top; y++) {
                BlockPos p = this.pos(x, y, t[2]);
                // (what somebody has built there stays)
                if (this.world().getBlockState(p).isAir()) {
                    this.world().setBlockState(p, hangs, net.minecraft.block.Block.NOTIFY_LISTENERS | net.minecraft.block.Block.FORCE_STATE);
                }
            }
            for (int z = t[2] - 2; z < t[2]; z++) {
                BlockPos p = this.pos(x, top, z);
                if (this.world().getBlockState(p).isAir()) {
                    this.world().setBlockState(p, lies, net.minecraft.block.Block.NOTIFY_LISTENERS | net.minecraft.block.Block.FORCE_STATE);
                }
            }
        }
    }

    public void setNight(int night) {
        this.night = night;
        com.windykindy49.dreamrift.bed.Openings.now(this.server, this.plot, com.windykindy49.dreamrift.bed.room.Opened.by(night));
        this.foes.clear();
        this.foes.lay();
        this.house.lay();
        this.closet.lay();
        this.bogeyman.lay();
        this.ways.lay();
        this.unrolls();
        this.tell();
    }
}
