package com.windykindy49.dreamrift.waking;

import com.windykindy49.dreamrift.core.DreamerState;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import net.minecraft.block.AbstractBannerBlock;
import net.minecraft.block.AbstractFurnaceBlock;
import net.minecraft.block.BarrelBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CandleBlock;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.CraftingTableBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FlowerPotBlock;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtLongArray;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.property.Properties;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

/**
 * The sixth of them: through other eyes. One wakes by one's own bed, and the bed is large, and the ceiling is far off: one is one's own cat; or the dog, or the parrot, or, where
 * there is no beast in the house, the mouse. And about the house goes a man with one's face, does what one does there, and hums. He has the key at his belt, and the door is locked.
 *
 * It can be taken from him while he does not see it: while he has his head in a chest, or from behind. Whoever calls him is looked at, and stroked if that is what one does, and then
 * he turns his back. A moment after it is gone he feels for it, and then he comes. Whoever has it between their teeth goes to the door, and it opens; and outside one is awake.
 */
public final class OtherEyes extends Scene {
    /** How far he sees, and how wide: the cosine of half his sight. */
    static double SIGHT = 9.0;
    private static final double WIDE = Math.cos(Math.toRadians(62.0));
    /** How long it takes him to feel for the key once it is gone, in ticks; how long the lock takes. */
    static int FEELS = 46;
    static final int LOCK = 14;
    /** How fast he goes about, and how fast after whoever has the key; in blocks a tick. */
    static final double PACE = 0.165, HUNTS = 0.245;
    /** From how near the key can be snatched; and from how near he snatches it back. */
    static final double REACH = 2.1, GRASP = 1.15, STOOPS = 2.25;

    enum Does { GOES, WORKS, HEARS, COMES, STROKES, LOOKS, FEELS, HUNTS, TAKES }

    /** Something he does about the house: where he stands for it, what he looks at, and what kind of thing it is. */
    private record Stop(BlockPos stand, BlockPos at, char kind) {
    }

    private Home home;
    private Passage door;
    private final List<Stop> stops = new ArrayList<>();
    private Beast.Kind kind = Beast.Kind.MOUSE;
    private NbtCompound looks = new NbtCompound();
    private UUID self;
    private WakingDoubleEntity he;
    private Does does = Does.GOES;
    private int since, step, next, hums, doubts, taken, lost, lock, saidAt = -100, inReach, waits;
    private List<Vec3d> way = List.of();
    private BlockPos here;
    private Vec3d heard;
    private boolean knowsPets, key = true, out, called;
    private double stride;
    private Stop at;
    /** Wherever he can get to at all: found out while the home was looked over. */
    private Set<BlockPos> ground = Set.of();

    // ------------------------------------------------------------------------------------------------ before it

    @Override
    void bake(Morning m) {
        this.home = m.home;
        this.whoOneIs(m);
        BlockPos from = Way.near(this.home, Vec3d.ofCenter(this.home.bed).add(0.0, 0.6, 0.0), 3);
        this.door = from == null ? null : Passage.find(this.home, from, m.random);
        if (from != null) {
            this.stops(m, from);
            this.ground = Way.reach(this.home, from, q -> true, true, 96).keySet();
        }
        // within the house every door stands open: a cat opens none. The way out is shut, and stays so
        for (Home.Door d : this.home.doors) {
            BlockState low = this.home.at(d.at()), up = this.home.at(d.at().up());
            boolean way = !d.outer();
            if (low.contains(Properties.OPEN) && low.get(Properties.OPEN) != way) {
                m.shot.put(d.at(), low.with(Properties.OPEN, way));
                if (up.contains(Properties.OPEN)) {
                    m.shot.put(d.at().up(), up.with(Properties.OPEN, way));
                }
            }
        }
    }

    /** One's own cat; if there is none, one's dog; or the parrot; or the mouse that lives in every house. */
    private void whoOneIs(Morning m) {
        String[] names = {"cat", "wolf", "parrot"};
        for (int i = 0; i < names.length; i++) {
            for (Home.Soul s : this.home.folk(names[i])) {
                if (s.n().containsUuid("Owner") && s.n().getUuid("Owner").equals(m.owner)) {
                    this.kind = Beast.Kind.values()[i];
                    this.self = s.id();
                    for (String k : new String[]{"variant", "Variant", "CollarColor", "CustomName"}) {
                        if (s.n().contains(k)) {
                            this.looks.put(k, s.n().get(k).copy());
                        }
                    }
                    return;
                }
            }
        }
    }

    /** What he has to do about the house: first the chests one goes to oneself, in the order one goes to them; then the hearth, the bench, the shelves, the windows. */
    private void stops(Morning m, BlockPos from) {
        Home h = this.home;
        Random r = m.random;
        List<BlockPos> goals = new ArrayList<>();
        if (m.day != null && m.day.bed.equals(m.shot.bed)) {
            goals.addAll(m.day.chests());
        }
        List<BlockPos> any = new ArrayList<>(h.furniture);
        any.addAll(h.windows.keySet());
        java.util.Collections.shuffle(any, r);
        any.forEach(p -> {
            if (!goals.contains(p)) {
                goals.add(p);
            }
        });
        java.util.Map<Character, Integer> had = new java.util.HashMap<>();
        Set<BlockPos> stood = new HashSet<>();
        for (BlockPos goal : goals) {
            char kind = kind(h, goal);
            if (kind == ' ' || had.getOrDefault(kind, 0) >= (kind == 'c' ? 4 : 2) || this.stops.size() >= 10) {
                continue;
            }
            List<BlockPos> way = Way.find(h, from, q -> h.stands(q) && Math.abs(q.getX() - goal.getX()) + Math.abs(q.getZ() - goal.getZ()) == 1 && Math.abs(q.getY() - goal.getY()) <= 1,
                q -> !h.housed() || h.room(q) || Way.leaf(h.at(q)), false, 4000);
            if (!way.isEmpty() && stood.add(way.get(way.size() - 1))) {
                had.merge(kind, 1, Integer::sum);
                this.stops.add(new Stop(way.get(way.size() - 1), goal, kind));
            }
        }
        // and where there is nothing to do he goes to and fro and looks at the bed
        List<BlockPos> far = new ArrayList<>(Way.reach(h, from, q -> !h.housed() || h.room(q) || Way.leaf(h.at(q)), true, h.housed() ? 24 : 8).keySet());
        far.removeIf(q -> !h.stands(q));
        while (this.stops.size() < 3 && !far.isEmpty()) {
            this.stops.add(new Stop(far.remove(r.nextInt(far.size())), h.bed, 'b'));
        }
    }

    private static char kind(Home h, BlockPos at) {
        BlockState st = h.at(at);
        return st.getBlock() instanceof ChestBlock || st.getBlock() instanceof BarrelBlock ? 'c' : st.getBlock() instanceof AbstractFurnaceBlock ? 'f' : st.getBlock() instanceof CraftingTableBlock ? 't'
            : st.isOf(Blocks.BOOKSHELF) ? 's' : h.windows.containsKey(at) ? 'w' : ' ';
    }

    @Override
    boolean brings(Morning m, UUID id, NbtCompound one) {
        return !id.equals(this.self);
    }

    /** A cat has no pockets. */
    @Override
    boolean pockets() {
        return false;
    }

    @Override
    NbtCompound told(Morning m) {
        NbtCompound n = new NbtCompound();
        List<Long> held = new ArrayList<>();
        if (!this.out) {
            for (Home.Door d : this.home.doors) {
                if (d.outer()) {
                    held.add(m.shot.dreamt(d.at()).asLong());
                    held.add(m.shot.dreamt(d.at().up()).asLong());
                }
            }
        }
        n.put("held", new NbtLongArray(held));
        return n;
    }

    @Override
    boolean holds(Morning m, BlockPos at) {
        return !this.out;
    }

    // ------------------------------------------------------------------------------------------------ he

    /** A neighbour neither opens what is locked nor shuts it after himself once it has been opened: he goes round. */
    @Override
    void comes(Morning m, net.minecraft.entity.Entity one) {
        if (one instanceof net.minecraft.entity.mob.MobEntity mob && mob.getNavigation() instanceof net.minecraft.entity.ai.pathing.MobNavigation nav) {
            nav.setCanPathThroughDoors(false);
            nav.setCanEnterOpenDoors(false);
        }
    }

    @Override
    void begin(Morning m, ServerPlayerEntity p) {
        ServerWorld w = p.getServerWorld();
        Beast.turn(p, new Beast.Shape(this.kind, this.looks, false));
        WakingData.of(p).putString("beast", this.kind.name());
        this.knowsPets = WakingData.has(DreamerState.of(p), "deeds", "pet") || p.getAdvancementTracker() != null && Yesterday.tamed(p);
        if (this.stops.isEmpty()) {
            // there is nowhere for him to stand, and so he is not there: the key is between one's teeth from the first
            this.key = false;
            Beast.turn(p, new Beast.Shape(this.kind, this.looks, true));
            return;
        }
        // as far off as there is anything to do
        Stop first = this.stops.get(0);
        Vec3d one = p.getPos().add(-m.shot.shift, 0.0, 0.0);
        for (int i = 0; i < this.stops.size(); i++) {
            if (Vec3d.ofCenter(this.stops.get(i).stand).squaredDistanceTo(one) > Vec3d.ofCenter(first.stand).squaredDistanceTo(one)) {
                first = this.stops.get(i);
                this.next = i;
            }
        }
        this.he = WakingDoubleEntity.of(p, w, (self, world) -> {
        });
        // he is so nearly oneself by now that his name is spelt as it should be
        this.he.setCustomName(net.minecraft.text.Text.literal(m.name));
        PlayerInventory real = new PlayerInventory(p);
        real.readNbt(DreamerState.of(p).realInventory.copy());
        this.he.wear(real);
        this.he.key(true);
        this.here = first.stand;
        this.at = first;
        Vec3d stand = Way.stand(this.home, first.stand).add(m.shot.shift, 0.0, 0.0);
        this.he.at(stand, Way.yaw(stand, Vec3d.ofCenter(m.shot.dreamt(first.at))), 20.0F);
        this.does(Does.WORKS);
        w.spawnEntity(this.he);
    }

    private void does(Does what) {
        this.does = what;
        this.since = this.waits = 0;
        this.he.holdsOut(false);
    }

    private Vec3d dreamt(Morning m, Vec3d home) {
        return home.add(m.shot.shift, 0.0, 0.0);
    }

    /** Sets out for this spot; false if there is no way there. */
    private boolean goes(Morning m, BlockPos to, double pace) {
        if (!this.ground.contains(to)) {
            // under the roof, on a cupboard: it is known without looking all about the house for a way
            return false;
        }
        List<BlockPos> way = Way.find(this.home, this.here, to, true, 4000);
        if (way.isEmpty()) {
            return false;
        }
        // (from where he is, or he would start back a little each time he thinks again)
        this.way = Way.walk(this.home, this.he.getPos().add(-m.shot.shift, 0.0, 0.0), way, pace);
        this.step = Math.min(1, this.way.size() - 1);
        return true;
    }

    /** One step of the way; true when he is there. */
    private boolean walks(Morning m, ServerWorld w) {
        if (this.step >= this.way.size()) {
            return true;
        }
        Vec3d to = this.way.get(this.step++), ahead = this.way.get(Math.min(this.way.size() - 1, this.step + 6)), was = this.he.getPos(), now = this.dreamt(m, to);
        float yaw = this.he.getYaw();
        if (ahead.subtract(to).horizontalLengthSquared() > 0.04) {
            yaw = Way.turn(yaw, Way.yaw(to, ahead), 13.0F);
        }
        this.he.at(now, yaw, Way.turn(this.he.getPitch(), 8.0F, 3.0F));
        // (on a rug and in a doorway too: whoever thinks his way anew there would else start back each time, and never be across)
        BlockPos in = Way.spot(this.home, to);
        this.here = in == null ? this.here : in;
        this.stride += now.subtract(was).horizontalLength();
        if (this.stride > 1.7) {
            this.stride = 0.0;
            this.he.step(now, 0.42F);
            if (this.key) {
                w.playSound(null, now.x, now.y + 0.8, now.z, WakingThings.KEY_JINGLE, SoundCategory.PLAYERS, 0.32F, 0.94F + w.random.nextFloat() * 0.12F);
            }
        }
        return this.step >= this.way.size();
    }

    /** He goes on with what he has to do. */
    private void on(Morning m) {
        for (int i = 0; i < this.stops.size(); i++) {
            Stop s = this.stops.get(this.next++ % this.stops.size());
            if (s != this.at && this.goes(m, s.stand, PACE)) {
                this.at = s;
                this.does(Does.GOES);
                return;
            }
        }
        this.does(Does.WORKS);
    }

    /** Where the key hangs: at his belt, on the right and a little behind. */
    Vec3d keyAt() {
        Vec3d side = Vec3d.fromPolar(0.0F, this.he.bodyYaw + 118.0F);
        return this.he.getPos().add(side.x * 0.3, this.he.isInSneakingPose() ? 0.62 : 0.82, side.z * 0.3);
    }

    private boolean sees(ServerWorld w, ServerPlayerEntity p, double far) {
        Vec3d eye = this.he.getEyePos(), to = p.getEyePos().subtract(eye), flat = to.multiply(1.0, 0.0, 1.0);
        if (to.length() > far) {
            return false;
        }
        Vec3d ahead = Vec3d.fromPolar(0.0F, this.he.getHeadYaw());
        return (flat.lengthSquared() < 0.05 || ahead.dotProduct(flat.normalize()) > WIDE) && Yesterday.clear(w, eye, p.getEyePos(), p);
    }

    /** Whether he is so taken up with what he does that he sees nothing. */
    private boolean busy() {
        return this.does == Does.WORKS && this.since > 8 && this.at.kind != 'b' && this.at.kind != 'w';
    }

    @Override
    void tick(Morning m, ServerPlayerEntity p) {
        ServerWorld w = p.getServerWorld();
        if (this.he == null || this.he.isRemoved()) {
            this.lock(m, p, w);
            return;
        }
        this.since++;
        switch (this.does) {
            case GOES -> {
                if (this.walks(m, w)) {
                    this.does(Does.WORKS);
                }
            }
            case WORKS -> this.works(m, w);
            case HEARS -> {
                // he turns his head, and then he comes to see
                this.he.face(this.heard, 9.0F);
                if (this.since >= 26) {
                    BlockPos by = Way.near(this.home, this.heard.add(-m.shot.shift, 0.0, 0.0), 2);
                    if (by != null && this.goes(m, by, PACE)) {
                        this.does(Does.COMES);
                    } else {
                        this.does(Does.LOOKS);
                    }
                }
            }
            case COMES -> {
                boolean there = this.walks(m, w);
                Vec3d to = this.called ? p.getPos() : this.heard;
                double far = this.he.getPos().subtract(to).horizontalLength();
                if (far < 1.35 || there) {
                    this.does(this.called && far < 2.4 && this.sees(w, p, SIGHT) ? Does.STROKES : Does.LOOKS);
                }
            }
            case STROKES -> this.strokes(m, p, w);
            case LOOKS -> {
                this.he.face(this.called ? p.getEyePos() : this.heard, 8.0F);
                if (this.since > 40) {
                    this.on(m);
                }
            }
            case FEELS -> this.feels(m, w);
            case HUNTS -> this.hunts(m, p, w);
            case TAKES -> this.takes(m, p, w);
        }
        if (this.does == Does.GOES || this.does == Does.WORKS) {
            if (m.open(p) > 24 && --this.hums <= 0) {
                // he hums at his work, and it is the tune one hums oneself
                this.hums = 200 + m.random.nextInt(160);
                w.playSoundFromEntity(null, this.he, WakingThings.HUMS, SoundCategory.PLAYERS, 0.75F, 1.0F);
            }
        }
        if (this.key && m.ticks % 26 == 0 && this.he.squaredDistanceTo(p) < 100.0) {
            Vec3d k = this.keyAt();
            w.spawnParticles(p, WakingThings.STITCH_PARTICLE, false, k.x, k.y, k.z, 1, 0.03, 0.03, 0.03, 0.0);
        }
        if (!this.key && this.does != Does.FEELS && this.does != Does.HUNTS && this.does != Does.TAKES && ++this.lost >= FEELS) {
            this.leaves(m, w);
            this.does(Does.FEELS);
        }
        this.lock(m, p, w);
    }

    private void works(Morning m, ServerWorld w) {
        Vec3d at = Vec3d.ofCenter(m.shot.dreamt(this.at.at));
        BlockPos there = m.shot.dreamt(this.at.at);
        this.he.face(this.at.kind == 'w' ? at.add(at.subtract(this.he.getPos()).multiply(6.0, 0.0, 6.0)) : at, 11.0F);
        int t = this.since, lasts = switch (this.at.kind) {
            case 'c' -> 104;
            case 's' -> 96;
            case 'w' -> 90;
            case 'b' -> 60;
            default -> 80;
        };
        switch (this.at.kind) {
            case 'c' -> {
                if (t == 12 || t == lasts - 10) {
                    this.he.swing();
                    Doings.lid(w, there, t == 12);
                } else if (t == 40 || t == 66) {
                    this.he.swing();
                }
            }
            case 'f', 't' -> {
                if (t == 12 || t == 30 || t == 44) {
                    this.he.swing();
                    if (t == 12 && this.at.kind == 'f') {
                        Doings.sound(w, there, net.minecraft.sound.SoundEvents.BLOCK_FURNACE_FIRE_CRACKLE, SoundCategory.BLOCKS, 0.5F, 1.0F);
                    }
                }
            }
            case 's' -> {
                if (t == 12) {
                    this.held = this.he.getMainHandStack();
                    this.he.equipStack(net.minecraft.entity.EquipmentSlot.MAINHAND, new ItemStack(Items.BOOK));
                    this.he.swing();
                } else if (t == lasts - 10) {
                    this.back();
                    this.he.swing();
                } else if (t == 36 || t == 64) {
                    Doings.sound(w, there, net.minecraft.sound.SoundEvents.ITEM_BOOK_PAGE_TURN, SoundCategory.PLAYERS, 0.7F, 1.0F);
                }
            }
            default -> {
            }
        }
        if (t >= lasts) {
            this.on(m);
        }
    }

    /** What he had in his hand before he took a book in it; null as long as there is no book in it. */
    private ItemStack held;

    /** Whatever he was at, he leaves it: the lid falls to, the book goes back. */
    private void leaves(Morning m, ServerWorld w) {
        if (this.does == Does.WORKS && this.at.kind == 'c' && this.since > 12 && this.since < 94) {
            Doings.lid(w, m.shot.dreamt(this.at.at), false);
        }
        this.back();
        this.he.crouch(false);
    }

    /** The book he has taken from a shelf goes back, and he has in his hand what he had there. */
    private void back() {
        if (this.held != null) {
            this.he.equipStack(net.minecraft.entity.EquipmentSlot.MAINHAND, this.held);
            this.held = null;
        }
    }

    /** He bends down to whoever has called him: strokes them, if one has ever stroked a beast; and if not, does not know what a cat is for, and looks at it from one side and from the other. */
    private void strokes(Morning m, ServerPlayerEntity p, ServerWorld w) {
        int t = this.since, lasts = this.knowsPets ? 74 : 104;
        this.he.crouch(t > 5 && t < lasts - 8);
        if (this.knowsPets) {
            this.he.face(p.getEyePos(), 14.0F);
            if (t == 18 || t == 36 || t == 54) {
                this.he.swing();
                Vec3d at = p.getPos().add(0.0, p.getHeight() + 0.15, 0.0);
                w.spawnParticles(net.minecraft.particle.ParticleTypes.HEART, at.x, at.y, at.z, 1, 0.2, 0.1, 0.2, 0.0);
                if (t == 18) {
                    Beast.say(w, p, Beast.content(this.kind), 0.7F);
                }
            }
        } else {
            Vec3d to = p.getEyePos().subtract(this.he.getEyePos()), side = new Vec3d(-to.z, 0.0, to.x).normalize();
            this.he.face(p.getEyePos().add(side.multiply(Math.sin(t * 0.14) * 0.7)), 6.0F);
        }
        if (t >= lasts || this.he.squaredDistanceTo(p) > 12.0) {
            this.he.crouch(false);
            // and he turns his back, and goes to what he was at
            this.on(m);
        }
    }

    /** It is not at his belt. */
    private void feels(Morning m, ServerWorld w) {
        int t = this.since;
        if (t == 1) {
            this.he.crouch(false);
            w.playSound(null, this.he.getX(), this.he.getEyeY(), this.he.getZ(), WakingThings.WARY, SoundCategory.PLAYERS, 0.9F, 1.0F);
        }
        if (t == 6 || t == 13) {
            this.he.swing();
            w.playSound(null, this.he.getX(), this.he.getY() + 0.8, this.he.getZ(), net.minecraft.sound.SoundEvents.ITEM_ARMOR_EQUIP_LEATHER, SoundCategory.PLAYERS, 0.6F, 1.0F);
        }
        this.he.look(this.he.getYaw() + (t < 16 ? 0.0F : t < 26 ? 8.0F : t < 44 ? -8.0F : 0.0F), t < 16 ? 52.0F : 14.0F);
        if (t >= 48) {
            this.does(Does.HUNTS);
        }
    }

    /** He goes after whoever has it, and where he cannot follow he stands and waits with his hand held out. */
    private void hunts(Morning m, ServerPlayerEntity p, ServerWorld w) {
        if (this.key) {
            this.on(m);
            return;
        }
        if (this.since % 7 == 1) {
            BlockPos by = Way.near(this.home, p.getPos().add(-m.shot.shift, 0.0, 0.0), 1);
            if (by == null || by.equals(this.here) || !this.goes(m, by, HUNTS)) {
                this.way = List.of();
            }
        }
        if (this.way.isEmpty() || this.step >= this.way.size()) {
            this.he.face(p.getEyePos(), 18.0F);
            this.waits++;
        } else {
            this.walks(m, w);
            this.waits = 0;
        }
        this.he.holdsOut(this.waits > 12);
        double far = this.he.getPos().subtract(p.getPos()).horizontalLength(), up = p.getY() - this.he.getY();
        boolean near = up > -0.8 && (far < GRASP && up < 1.2 || this.he.getEyePos().add(0.0, -0.3, 0.0).distanceTo(p.getEyePos()) < STOOPS && up >= 0.4 && up < 2.4);
        this.inReach = near && Yesterday.clear(w, this.he.getEyePos(), p.getEyePos(), p) ? this.inReach + 1 : 0;
        // on the floor he has it at once; from a shelf he has to reach for it
        if (this.inReach > (up >= 0.4 ? 14 : 3)) {
            this.does(Does.TAKES);
        }
    }

    /** He has it back. One is picked up, and set down on the bed, as one does with a cat. */
    private void takes(Morning m, ServerPlayerEntity p, ServerWorld w) {
        if (this.since == 1) {
            this.he.face(p.getEyePos(), 60.0F);
            this.he.swing();
            w.playSound(null, this.he.getX(), this.he.getEyeY(), this.he.getZ(), WakingThings.SEEN, SoundCategory.PLAYERS, 0.8F, 1.0F);
            WakingNet.blink(p, 6);
        } else if (this.since == 7) {
            this.taken++;
            this.doubts = 0;
            this.lost = 0;
            this.inReach = 0;
            this.has(p, true);
            BlockPos bed = m.shot.dreamt(this.home.bed);
            p.networkHandler.requestTeleport(bed.getX() + 0.5, bed.getY() + 0.6, bed.getZ() + 0.5, p.getYaw(), 0.0F);
            p.setVelocity(Vec3d.ZERO);
            p.fallDistance = 0.0F;
            Beast.say(w, p, Beast.voice(this.kind), 0.7F);
        } else if (this.since >= 16) {
            this.on(m);
        }
    }

    /** Whether it is he who has the key. If not, it is between one's teeth. */
    private void has(ServerPlayerEntity p, boolean he) {
        this.key = he;
        this.he.key(he);
        Beast.turn(p, new Beast.Shape(this.kind, this.looks, !he));
    }

    // ------------------------------------------------------------------------------------------------ what a cat can do

    /** One has called: a mew, a bark, a squeak. */
    void says(Morning m, ServerPlayerEntity p) {
        if (m.ticks - this.saidAt < 24 || this.he == null) {
            return;
        }
        this.saidAt = m.ticks;
        ServerWorld w = p.getServerWorld();
        Beast.say(w, p, Beast.voice(this.kind), 0.9F);
        if ((this.does == Does.GOES || this.does == Does.WORKS || this.does == Does.LOOKS) && this.he.squaredDistanceTo(p) < 196.0) {
            this.leaves(m, w);
            this.called = true;
            this.heard = p.getEyePos();
            this.does(Does.HEARS);
        }
    }

    /** One has struck out with a paw: at the key, or at something that stands on a shelf and has so far not fallen down. */
    void paws(Morning m, ServerPlayerEntity p) {
        ServerWorld w = p.getServerWorld();
        Vec3d eye = p.getEyePos(), way = p.getRotationVec(1.0F);
        if (this.he != null && this.key && this.does != Does.TAKES) {
            Vec3d k = this.keyAt(), to = k.subtract(eye);
            if (to.length() < REACH && (to.length() < 0.8 || way.dotProduct(to.normalize()) > 0.55) && Yesterday.clear(w, eye, k, p)) {
                if (this.busy() || !this.sees(w, p, SIGHT)) {
                    this.has(p, false);
                    this.lost = 0;
                    w.playSound(null, k.x, k.y, k.z, WakingThings.KEY_TAKEN, SoundCategory.PLAYERS, 0.9F, 1.0F);
                    WakingNet.stitch(p, 1, List.of(), new int[0], null);
                } else if (this.does != Does.HUNTS) {
                    // he has seen it, and lays his hand on it
                    this.leaves(m, w);
                    w.playSound(null, this.he.getX(), this.he.getEyeY(), this.he.getZ(), WakingThings.WARY, SoundCategory.PLAYERS, 0.8F, 1.0F);
                    this.he.swing();
                    this.called = true;
                    this.heard = eye;
                    this.does(++this.doubts >= 3 ? Does.TAKES : Does.LOOKS);
                }
                return;
            }
        }
        BlockHitResult hit = w.raycast(new RaycastContext(eye, eye.add(way.multiply(2.4)), RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, p));
        if (hit.getType() == HitResult.Type.BLOCK) {
            BlockState st = w.getBlockState(hit.getBlockPos());
            if (st.getBlock() instanceof FlowerPotBlock || st.getBlock() instanceof CandleBlock || st.isOf(Blocks.LANTERN) || st.isOf(Blocks.SOUL_LANTERN) || st.getBlock() instanceof net.minecraft.block.SkullBlock
                || st.isOf(Blocks.DECORATED_POT) || st.getBlock() instanceof AbstractBannerBlock && st.getHardness(w, hit.getBlockPos()) < 0.0F) {
                w.breakBlock(hit.getBlockPos(), false, p);
                w.playSound(null, hit.getBlockPos(), net.minecraft.sound.SoundEvents.BLOCK_DECORATED_POT_SHATTER, SoundCategory.BLOCKS, 0.9F, 1.0F);
                if (this.he != null && (this.does == Does.GOES || this.does == Does.WORKS || this.does == Does.LOOKS)) {
                    this.leaves(m, w);
                    this.called = false;
                    this.heard = Vec3d.ofCenter(hit.getBlockPos());
                    this.does(Does.HEARS);
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ out of it

    /** Whoever comes to the door with the key opens it, and whoever goes out by it is awake. Where there is no way out the key goes under one's own pillow. */
    private void lock(Morning m, ServerPlayerEntity p, ServerWorld w) {
        if (this.key && !this.out || this.does == Does.TAKES) {
            this.lock = 0;
            return;
        }
        Vec3d here = p.getPos().add(-m.shot.shift, 0.0, 0.0);
        if (this.door == null) {
            Vec3d bed = Vec3d.ofCenter(this.home.bed);
            if (Math.abs(here.x - bed.x) < 0.9 && Math.abs(here.z - bed.z) < 0.9 && here.y - bed.y > -0.6 && here.y - bed.y < 1.0 && ++this.lock == LOCK) {
                w.playSound(null, p.getBlockPos(), WakingThings.KEY_TURNS, SoundCategory.BLOCKS, 0.9F, 1.0F);
                m.later(8, m::seenThrough);
            }
            return;
        }
        double depth = this.door.depth(here), aside = this.door.aside(here), up = here.y - this.door.at().getY();
        boolean by = aside < 1.5 && up > -1.2 && up < 1.8;
        boolean leaf = this.door.leaf(), shut = leaf && !Doings.isOpen(w, m.shot.dreamt(this.door.at()));
        if (!this.out || shut) {
            // (and once more, should anything have shut it again)
            this.lock = by && depth < 0.0 && depth > -1.9 ? this.lock + 1 : 0;
            if (this.lock == 2 && leaf) {
                w.playSound(null, m.shot.dreamt(this.door.at()), WakingThings.KEY_TURNS, SoundCategory.BLOCKS, 0.9F, 1.0F);
            }
            if (this.lock >= (leaf ? LOCK : 1)) {
                this.lock = 0;
                if (!this.out) {
                    this.out = true;
                    WakingNet.scene(p, this.told(m));
                }
                if (leaf) {
                    Doings.leaf(w, m.shot.dreamt(this.door.at()), true);
                }
            }
        }
        if (this.out && this.over == 0 && by && depth > 0.3 && depth < 3.5) {
            this.over = 1;
            m.later(5, m::seenThrough);
        }
    }

    private int over;

    @Override
    void end(Morning m) {
        if (this.he != null) {
            this.he.discard();
        }
    }

    // ------------------------------------------------------------------------------------------------ for checks

    WakingDoubleEntity he() {
        return this.he;
    }

    Does does() {
        return this.does;
    }

    String hunt() {
        return this.does + " " + this.since + ", at " + this.he.getPos() + ", step " + this.step + " of " + this.way.size() + ", within reach " + this.inReach;
    }

    /** The key is between one's teeth, and he knows it. */
    void hunted(Morning m, ServerPlayerEntity p) {
        this.leaves(m, p.getServerWorld());
        this.has(p, false);
        this.does(Does.HUNTS);
    }

    int since() {
        return this.since;
    }

    Home home() {
        return this.home;
    }

    /** By which spot of the floor at home he is now. */
    BlockPos here() {
        return this.here;
    }

    char at() {
        return this.at == null ? ' ' : this.at.kind;
    }

    Beast.Kind kind() {
        return this.kind;
    }

    int taken() {
        return this.taken;
    }

    boolean key() {
        return this.key;
    }

    boolean out() {
        return this.out;
    }

    int stops() {
        return this.stops.size();
    }

    Passage door() {
        return this.door;
    }
}
