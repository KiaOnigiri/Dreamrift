package com.windykindy49.dreamrift.bed.night;

import com.windykindy49.dreamrift.bed.entity.BedEntities;
import com.windykindy49.dreamrift.bed.entity.BranchEntity;
import com.windykindy49.dreamrift.bed.entity.BrokenEntity;
import com.windykindy49.dreamrift.bed.entity.CaptainEntity;
import com.windykindy49.dreamrift.bed.entity.DollEntity;
import com.windykindy49.dreamrift.bed.entity.DustEntity;
import com.windykindy49.dreamrift.bed.entity.Foe;
import com.windykindy49.dreamrift.bed.entity.HandEntity;
import com.windykindy49.dreamrift.bed.entity.MothEntity;
import com.windykindy49.dreamrift.bed.entity.SockEntity;
import com.windykindy49.dreamrift.bed.entity.TrainEntity;
import com.windykindy49.dreamrift.bed.item.Toys;
import com.windykindy49.dreamrift.bed.room.House;
import com.windykindy49.dreamrift.bed.room.Room;
import com.windykindy49.dreamrift.bed.room.Track;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/**
 * Who is in the room tonight. In the evening each lies where such things lie, and whoever looks for them finds them there, asleep; each has
 * its own hour in the dark at which it gets up. They are laid anew every night; whoever of them has been dealt with tonight stays so,
 * though one goes out and comes in again.
 */
public final class Foes {
    /** How many of each there are in a night, for one who watches alone: the dust of the first night and of the later ones, the socks, the soldiers, the moths. */
    public static int DUST_FIRST = 9, DUST_LATER = 7, SOCKS = 1, SOCKS_LATER = 2, SOLDIERS = 3, MOTHS = 3;
    /** By how much more of them there are for each further one who watches, in hundredths. */
    public static int COMPANY = 40;
    private static final int[][] DUST_AT = {{181, 0, 104}, {186, 0, 69}, {190, 0, 92}, {195, 0, 32}, {150, 0, 5}, {74, 0, 5}, {112, 0, 6}, {163, 0, 240}, {62, 0, 241}, {82, 0, 243}, {20, 0, 60}, {196, 0, 142}, {164, 0, 33}, {100, 0, 29},
        {30, 0, 14}, {196, 0, 219}};
    private static final int[][] SOCK_AT = {{28, 0, 78}, {110, 0, 62}, {185, 0, 146}, {80, 0, 226}};
    /** Where a moth may sit by light: on the shoes and the balls of camphor in the wardrobe, on the edge of its door, on its floor among the hems. */
    private static final int[][] MOTH_AT = {{181, 7, 77}, {195, 7, 84}, {187, 7, 103}, {150, 97, 62}, {165, 0, 82}, {193, 7, 70}, {214, 7, 92}};
    private static final int[][] SOLDIER_AT = {{158, 0, 166}, {168, 0, 54}, {68, 0, 158}, {140, 0, 228}, {60, 0, 44}};
    private final NightRun run;
    private final List<Entity> here = new ArrayList<>();
    private final Map<Integer, Integer> places = new HashMap<>();
    private final Set<Integer> down = new HashSet<>(), placed = new HashSet<>();
    private final TrainEntity[] train = new TrainEntity[TrainEntity.CARS];
    private boolean laid;

    /** Every place where one of them may lie, for whoever wants to know that it is free. */
    public static List<int[]> places() {
        List<int[]> all = new ArrayList<>(List.of(DUST_AT));
        all.addAll(List.of(SOCK_AT));
        all.addAll(List.of(SOLDIER_AT));
        return all;
    }

    Foes(NightRun run) {
        this.run = run;
    }

    /** Lays those who do not lie here yet: all of them when the night begins, and more of them when more have come to watch. */
    void lay() {
        ServerWorld world = this.run.world();
        NbtCompound r = this.run.record();
        boolean first = !this.laid;
        this.laid = true;
        if (r.getInt("foes_night") == this.run.count()) {
            for (int i : r.getIntArray("down")) {
                this.down.add(i);
            }
        } else {
            this.down.clear();
            r.putInt("foes_night", this.run.count());
            r.putInt("foes_heads", 1);
        }
        Random dice = new Random(this.run.count() * 7919L + this.run.plot * 31L);
        int night = this.run.night(), heads = Math.max(Math.max(1, r.getInt("foes_heads")), this.run.watchers());
        r.putInt("foes_heads", heads);
        double more = 1.0 + (heads - 1) * COMPANY / 100.0;
        if (this.run.bogeyman.his()) {
            // when he comes there is nobody else: they are as afraid of him as anybody. There is dust, which does not know any better
            more *= 0.45;
        }
        boolean alone = this.run.bogeyman.his();
        int dust = (int)Math.round((night == 1 ? DUST_FIRST : DUST_LATER) * more);
        for (int i = 0; i < dust; i++) {
            DustEntity d = new DustEntity(BedEntities.DUST, world);
            d.weigh(i % 4 == 3 ? 2 : 1);
            // they come in waves, the later the thicker
            int wave = i * 4 / Math.max(1, dust);
            d.wakes = 60 + wave * (NightRun.DARKNESS / 5) + dice.nextInt(200);
            this.put(d, DUST_AT[(i * 5 + this.run.count() * 3) % DUST_AT.length], i, dice);
        }
        int socks = alone ? 0 : (int)Math.round((night >= 3 ? SOCKS_LATER : SOCKS) * more);
        for (int i = 0; i < socks; i++) {
            SockEntity s = new SockEntity(BedEntities.SOCK, world);
            s.pattern(sockOf(this.run, i));
            s.wakes = NightRun.DARKNESS / 3 + i * NightRun.DARKNESS / 4 + dice.nextInt(200);
            this.put(s, SOCK_AT[(i + this.run.count()) % SOCK_AT.length], 100 + i, dice);
        }
        if (night >= 2 && !alone) {
            int soldiers = (int)Math.round(SOLDIERS * more);
            for (int i = 0; i < soldiers; i++) {
                BrokenEntity b = new BrokenEntity(BedEntities.BROKEN, world);
                b.wakes = 200 + i * NightRun.DARKNESS / 4 + dice.nextInt(300);
                this.put(b, SOLDIER_AT[(i + this.run.count()) % SOLDIER_AT.length], 200 + i, dice);
            }
        }
        if (night >= 5 && !alone && this.run.closet.open()) {
            int moths = (int)Math.round(MOTHS * more);
            for (int i = 0; i < moths; i++) {
                MothEntity m = new MothEntity(BedEntities.MOTH, world);
                m.wakes = 400 + i * NightRun.DARKNESS / 4 + dice.nextInt(400);
                m.perch();
                this.put(m, MOTH_AT[(i * 2 + this.run.count()) % MOTH_AT.length], 500 + i, dice);
            }
        }
        if (!first) {
            return;
        }
        if (night >= 2) {
            CaptainEntity c = new CaptainEntity(BedEntities.CAPTAIN, world);
            Vec3d at = this.run.at(Room.CAMP[0] + 0.5, 0.0, Room.CAMP[2] + 0.5);
            c.refreshPositionAndAngles(at.x, at.y, at.z, 130.0F, 0.0F);
            c.bodyYaw = c.headYaw = 130.0F;
            this.spawn(c);
        }
        if (night >= 3 && !alone) {
            int k = 300;
            if (!this.down.contains(k)) {
                BranchEntity b = new BranchEntity(BedEntities.BRANCH, world);
                b.wakes = 100;
                Vec3d at = this.run.at(1.0, 70.0, 190.0);
                b.refreshPositionAndAngles(at.x, at.y, at.z, 0.0F, 0.0F);
                b.hang(Direction.EAST, 0.0, 70.0, 190.0);
                this.places.put(b.getId(), k);
                this.spawn(b);
            }
        }
        if (night >= 4 && !alone && this.run.house.open() && !this.run.house.sewn() && !this.down.contains(400)) {
            DollEntity d = new DollEntity(BedEntities.DOLL, world);
            d.wakes = NightRun.DARKNESS / 12 + dice.nextInt(200);
            Vec3d at = this.run.at(House.ARMCHAIR[0], House.ARMCHAIR[1], House.ARMCHAIR[2]);
            d.refreshPositionAndAngles(at.x, at.y, at.z, 0.0F, 0.0F);
            d.bodyYaw = d.headYaw = 0.0F;
            d.sit();
            this.places.put(d.getId(), 400);
            this.spawn(d);
        }
        if (night >= 6 && !alone) {
            this.run.chair.lay(this.down.contains(600));
            if (this.run.chair.sitter() != null && !this.down.contains(600)) {
                this.places.put(this.run.chair.sitter().getId(), 600);
                this.spawn(this.run.chair.sitter());
            }
            if (!this.down.contains(601)) {
                HandEntity h = new HandEntity(BedEntities.HAND, world);
                h.wakes = 200 + dice.nextInt(200);
                Vec3d at = this.run.at(Room.BED_X1 + 2.0, 0.0, 180.0);
                h.refreshPositionAndAngles(at.x, at.y, at.z, -90.0F, 0.0F);
                this.places.put(h.getId(), 601);
                this.spawn(h);
                h.lie(58.0 + dice.nextInt(40));
            }
        }
        // the train stands where it stopped
        for (int k = 0; k < this.train.length; k++) {
            TrainEntity t = new TrainEntity(BedEntities.TRAIN, world);
            t.setPosition(this.run.at(100.0, 0.5, 100.0));
            t.place(k, r.contains("train") ? r.getDouble("train") : Track.STOPS[3]);
            if (k == 0) {
                t.restore(r.contains("train") ? r.getDouble("train") : Track.STOPS[3], r.getInt("train_wound"));
            }
            this.train[k] = t;
            this.spawn(t);
        }
    }

    /** He is to be large tonight, and is not one to share: whoever else there is goes back to where they came from. Some of the dust stays, which does not know any better. */
    void makesWay() {
        int dust = 0;
        for (Entity e : new ArrayList<>(this.here)) {
            if (e.isRemoved() || e instanceof CaptainEntity || e instanceof TrainEntity || e instanceof DustEntity && dust++ % 9 < 4) {
                continue;
            }
            if (e instanceof Foe f && !f.thing()) {
                this.run.world().spawnParticles(net.minecraft.particle.ParticleTypes.POOF, e.getX(), e.getBodyY(0.5), e.getZ(), 8, 0.4, 0.4, 0.4, 0.02);
            }
            this.here.remove(e);
            this.places.remove(e.getId());
            e.discard();
        }
    }

    /** The pattern of one of tonight's snakes; its other sock lies somewhere in the room. */
    static int sockOf(NightRun run, int i) {
        return Math.floorMod(run.count() * 2 + i * 3 + run.plot, Toys.Sock.PATTERNS);
    }

    private void put(Foe foe, int[] at, int place, Random dice) {
        // (the dice are thrown for whoever is down too, so that the others lie where they lay)
        double dx = dice.nextDouble() - 0.5, dz = dice.nextDouble() - 0.5;
        float yaw = dice.nextFloat() * 360.0F;
        if (this.down.contains(place) || !this.placed.add(place)) {
            return;
        }
        Vec3d p = this.run.at(at[0] + 0.5 + dx * 2.0, at[1], at[2] + 0.5 + dz * 2.0);
        foe.refreshPositionAndAngles(p.x, p.y, p.z, yaw, 0.0F);
        foe.bodyYaw = foe.headYaw = yaw;
        this.places.put(foe.getId(), place);
        this.spawn(foe);
    }

    private void spawn(Entity e) {
        this.here.add(e);
        this.run.world().spawnEntity(e);
    }

    /** One more, that has come off another. */
    public void add(Foe foe) {
        this.here.add(foe);
    }

    /** This one is done with for tonight. */
    public void down(Entity e) {
        Integer place = this.places.remove(e.getId());
        if (place != null) {
            this.down.add(place);
        }
    }

    void tick() {
        if (this.run.ticks() % 10 != 0) {
            return;
        }
        for (Entity e : new ArrayList<>(this.here)) {
            if (e.isRemoved() || e instanceof SockEntity s && s.paired()) {
                if (e.isRemoved() && (e.getRemovalReason() == null || e.getRemovalReason() != Entity.RemovalReason.UNLOADED_TO_CHUNK) || !e.isRemoved()) {
                    this.down(e);
                }
                if (e.isRemoved()) {
                    this.here.remove(e);
                }
            }
        }
    }

    /** Something was loud somewhere: those who go by their ears turn to it. */
    void hear(Vec3d where, float loud) {
        for (Entity e : this.here) {
            if (e instanceof DollEntity d) {
                d.hears(where, loud);
            }
        }
    }

    /** Whoever of them is up. */
    public List<Foe> up() {
        List<Foe> out = new ArrayList<>();
        for (Entity e : this.here) {
            if (e instanceof Foe f && f.isAlive() && !f.thing()) {
                out.add(f);
            }
        }
        return out;
    }

    public List<Entity> all() {
        return this.here;
    }

    public TrainEntity engine() {
        return this.train[0];
    }

    void save(NbtCompound r) {
        if (!this.laid) {
            return;
        }
        r.putIntArray("down", this.down.stream().mapToInt(Integer::intValue).toArray());
        if (this.train[0] != null) {
            r.putDouble("train", this.train[0].along());
            r.putInt("train_wound", this.train[0].left());
        }
    }

    public void clear() {
        for (Entity e : this.here) {
            e.discard();
        }
        this.here.clear();
        this.places.clear();
        this.placed.clear();
        this.laid = false;
    }
}
