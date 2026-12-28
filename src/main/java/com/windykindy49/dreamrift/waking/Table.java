package com.windykindy49.dreamrift.waking;

import com.windykindy49.dreamrift.core.DreamerState;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.enums.SlabType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * The seventh of them, and the last: the kitchen table. Nothing in the house is wrong. There are two cups on the table, and he sits behind one of them, and says that it is he who is
 * real; and who is to wake, that is easily settled: whoever knows this life better. He asks nine things. For each that is answered as it is he has to give back something of one's own,
 * from the helmet to the face; for each that is not he takes something more: a heart, one's quickness, one's luck. With what he has left he then fights for it, on bare canvas. Whoever
 * has answered everything finds nobody to fight: a shape without a face holds out its hand. And in the end he asks one thing more: what he is to do while one sleeps.
 */
final class Table extends Scene {
    /** What of one he has on him, in the order he gives it back. */
    enum Part {
        HELMET, CHEST, LEGS, BOOTS, WEAPON, SHIELD, VOICE, NAME, FACE;

        int bit() {
            return 1 << this.ordinal();
        }
    }

    enum Phase { WAITS, SPEAKS, ASKS, HEARS, FIGHTS, YIELDS, HAND, LAST, OVER }

    static final int NINE = 9;
    /** How wide the canvas is they fight on, from the middle of it. */
    private static final int WIDE = 26;
    private static final UUID HEART = UUID.fromString("0a1f5a3e-90b4-4c61-8f43-7f0c3c1d9e21"), QUICK = UUID.fromString("6d0f6f1a-3f0c-49a5-9a53-cf31b06f1b77");

    private Home home;
    private BlockPos table, his, own;
    private Direction.Axis axis = Direction.Axis.X;
    private BlockPos arena;
    private WakingDoubleEntity he;
    private WakingSeatEntity hisSeat, ownSeat;
    /** The rugs the three of them stand on, and what shows them there: a spot holds no more than one block. */
    private final Map<BlockPos, BlockState> rugs = new HashMap<>();
    private final List<Entity> shown = new ArrayList<>();
    private Phase phase = Phase.WAITS;
    private List<Questions.Question> asked = new ArrayList<>();
    /** In which order the answers to the question before one are laid out. */
    private List<Integer> order = List.of();
    private int n, line, since, right, sips = 160;
    private boolean called, white, told;
    /** What he has taken: hearts, quickness, luck. */
    final int[] taken = new int[3];
    private final List<Boolean> marks = new ArrayList<>();
    private Duel duel;

    // ------------------------------------------------------------------------------------------------ before it

    @Override
    void bake(Morning m) {
        this.home = m.home;
        this.find(m, m.random);
        for (BlockPos q : List.of(this.table, this.his, this.own)) {
            if (this.home.flat(q)) {
                this.rugs.put(q, this.home.at(q));
            }
            if (lower(this.home.at(q.down()))) {
                m.shot.put(q.down(), Home.whole(this.home.at(q.down())));
            }
        }
        WakingTableBlock.Wood wood = wood(this.home);
        m.shot.put(this.table, WakingThings.TABLE.getDefaultState().with(WakingTableBlock.WOOD, wood).with(WakingTableBlock.AXIS, this.axis));
        Direction to = Direction.from(this.axis, Direction.AxisDirection.POSITIVE);
        BlockState chair = WakingThings.CHAIR.getDefaultState().with(WakingTableBlock.WOOD, wood);
        m.shot.put(this.his, chair.with(WakingTableBlock.Chair.FACING, this.his.equals(this.table.offset(to)) ? to.getOpposite() : to));
        m.shot.put(this.own, chair.with(WakingTableBlock.Chair.FACING, this.own.equals(this.table.offset(to)) ? to.getOpposite() : to));
        // high over the house there is canvas, and nothing on it
        this.arena = new BlockPos(this.home.bed.getX(), Math.min(this.home.high.getY() + 72, 296), this.home.bed.getZ());
        for (int z = -WIDE; z <= WIDE; z++) {
            for (int x = -WIDE; x <= WIDE; x++) {
                int far = x * x + z * z;
                if (far <= WIDE * WIDE) {
                    m.shot.put(this.arena.add(x, -1, z), WakingThings.BLANK.getDefaultState().with(WakingBlankBlock.DRAWN, far <= 121 && far > 81));
                }
            }
        }
    }

    /** The wood of the house: that of its floor, or of its walls, or of its door. */
    static WakingTableBlock.Wood wood(Home h) {
        List<Block> of = new ArrayList<>(List.of(h.floorState().getBlock(), h.wallState().getBlock()));
        h.doors.forEach(d -> of.add(h.at(d.at()).getBlock()));
        for (Block b : of) {
            String name = Registries.BLOCK.getId(b).getPath();
            for (String end : new String[]{"_planks", "_slab", "_door", "_log", "_stem", "_wood"}) {
                if (name.endsWith(end) && b.getDefaultState().isIn(end.equals("_door") ? BlockTags.WOODEN_DOORS : end.equals("_planks") ? BlockTags.PLANKS : end.equals("_slab") ? BlockTags.WOODEN_SLABS : BlockTags.LOGS)) {
                    return WakingTableBlock.Wood.of(name.replace("stripped_", "").substring(0, name.replace("stripped_", "").length() - end.length()));
                }
            }
        }
        return WakingTableBlock.Wood.OAK;
    }

    /** Three spots in a row for a table and two chairs: free, where one can go, under a roof if there is one, in nobody's way, and not right by the bed. */
    private void find(Morning m, Random r) {
        Home h = this.home;
        this.find(r, false);
        if (this.table == null) {
            // no floor in the house but lower slabs: those under the three of them are made whole
            this.find(r, true);
        }
        // nowhere: then it stands out of doors, where one can go if it may be; and if there is no such place either, where the foot of the bed looks
        BlockPos by = this.table == null ? Way.bedside(h, 3) : null;
        Set<BlockPos> yard = by == null ? Set.of() : Way.reach(h, by, q -> q.isWithinDistance(h.bed, 24.0), true, 60).keySet();
        for (int tries = 0; tries < 160 && this.table == null; tries++) {
            BlockPos p = h.ground(r, 3, 16);
            if (p != null && this.clear(p, false) && this.clear(p.east(), false) && this.clear(p.west(), false) && (tries >= 80 || yard.contains(p))) {
                this.set(p, p.east(), p.west(), Direction.Axis.X, h);
            }
        }
        if (this.table == null) {
            BlockPos p = h.bed.offset(h.bedFacing.getOpposite(), 4);
            this.set(p, p.east(), p.west(), Direction.Axis.X, h);
            for (BlockPos q : BlockPos.iterate(p.add(-2, 0, -1), p.add(2, 2, 1))) {
                m.shot.put(q, Blocks.AIR.getDefaultState());
            }
            for (BlockPos q : BlockPos.iterate(p.add(-2, -1, -1), p.add(2, -1, 1))) {
                if (!h.solid(q)) {
                    m.shot.put(q, h.floorState());
                }
            }
        }
    }

    private void find(Random r, boolean slabs) {
        Home h = this.home;
        double best = -1.0E9;
        List<BlockPos> floor = h.housed() ? h.floor : h.open;
        for (BlockPos p : floor) {
            if (!h.afoot().contains(p)) {
                continue;
            }
            for (Direction.Axis a : new Direction.Axis[]{Direction.Axis.X, Direction.Axis.Z}) {
                Direction d = Direction.from(a, Direction.AxisDirection.POSITIVE);
                BlockPos one = p.offset(d), two = p.offset(d.getOpposite());
                if (!this.clear(p, slabs) || !this.clear(one, slabs) || !this.clear(two, slabs)) {
                    continue;
                }
                double score = r.nextDouble() * 0.5, far = Math.sqrt(p.getSquaredDistance(h.bed));
                score -= Math.abs(far - 6.0) * 0.6;
                for (Home.Door door : h.doors) {
                    for (BlockPos q : new BlockPos[]{p, one, two}) {
                        score -= door.at().getManhattanDistance(q) <= 1 ? 6.0 : 0.0;
                    }
                }
                // room to walk about it, and to get up
                for (BlockPos q : new BlockPos[]{p, one, two}) {
                    for (Direction s : new Direction[]{d.rotateYClockwise(), d.rotateYCounterclockwise()}) {
                        score += h.stands(q.offset(s)) ? 0.8 : 0.0;
                    }
                }
                if (score > best) {
                    best = score;
                    this.set(p, one, two, a, h);
                }
            }
        }
    }

    private void set(BlockPos p, BlockPos one, BlockPos two, Direction.Axis a, Home h) {
        this.table = p.toImmutable();
        this.axis = a;
        // he sits where he sees the way one comes from
        boolean near = one.getSquaredDistance(h.bed) < two.getSquaredDistance(h.bed);
        this.own = (near ? one : two).toImmutable();
        this.his = (near ? two : one).toImmutable();
    }

    /** Whether the table or a chair can stand here: on a bare floor, or on a rug. */
    private boolean clear(BlockPos p, boolean slabs) {
        return this.home.clear(p) && this.home.at(p.up()).isAir() && (this.home.bears(p.down()) || slabs && lower(this.home.at(p.down())));
    }

    private static boolean lower(BlockState st) {
        return st.getBlock() instanceof SlabBlock && st.get(SlabBlock.TYPE) == SlabType.BOTTOM;
    }

    @Override
    NbtCompound told(Morning m) {
        NbtCompound n = new NbtCompound();
        n.putBoolean("white", this.white);
        return n;
    }

    // ------------------------------------------------------------------------------------------------ he sits there

    @Override
    void begin(Morning m, ServerPlayerEntity p) {
        ServerWorld w = p.getServerWorld();
        this.duel = new Duel(this, m);
        this.he = WakingDoubleEntity.of(p, w, this.duel);
        this.he.setCustomName(Text.literal(m.name));
        PlayerInventory real = new PlayerInventory(p);
        real.readNbt(DreamerState.of(p).realInventory.copy());
        this.he.wear(real);
        this.he.equipStack(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        this.duel.arms(p, real);
        this.asked = Questions.about(p, m.home, m.random, NINE);
        Vec3d at = Vec3d.ofBottomCenter(m.shot.dreamt(this.his));
        this.he.at(at, this.yaw(this.his), 4.0F);
        w.spawnEntity(this.he);
        this.hisSeat = seat(w, at);
        this.he.startRiding(this.hisSeat, true);
        this.rugs.forEach((q, lay) -> this.rug(w, m.shot.dreamt(q), lay));
    }

    /** The rug that lay here lies here still, under the legs of what stands on it. */
    private void rug(ServerWorld w, BlockPos at, BlockState lay) {
        Entity rug = EntityType.BLOCK_DISPLAY.create(w);
        if (rug != null) {
            NbtCompound n = new NbtCompound();
            n.put("block_state", NbtHelper.fromBlockState(lay));
            rug.readNbt(n);
            rug.refreshPositionAndAngles(at.getX(), at.getY(), at.getZ(), 0.0F, 0.0F);
            w.spawnEntity(rug);
            this.shown.add(rug);
        }
    }

    private float yaw(BlockPos chair) {
        return Way.yaw(Vec3d.ofCenter(chair), Vec3d.ofCenter(this.table));
    }

    private static WakingSeatEntity seat(ServerWorld w, Vec3d chair) {
        WakingSeatEntity s = WakingThings.SEAT.create(w);
        s.setPosition(chair.x, chair.y + 0.27, chair.z);
        w.spawnEntity(s);
        return s;
    }

    /** One sits down opposite him. */
    void sit(Morning m, ServerPlayerEntity p) {
        if (this.phase == Phase.FIGHTS || this.phase == Phase.OVER || this.white) {
            return;
        }
        if (this.ownSeat == null || this.ownSeat.isRemoved() || p.getVehicle() != this.ownSeat) {
            ServerWorld w = p.getServerWorld();
            Vec3d at = Vec3d.ofBottomCenter(m.shot.dreamt(this.own));
            this.ownSeat = seat(w, at);
            BlockPos by = Way.near(this.home, Vec3d.ofCenter(this.own), 2);
            this.ownSeat.beside = by == null ? at.add(0.0, 0.6, 0.0) : Way.stand(this.home, by).add(m.shot.shift, 0.0, 0.0);
            p.networkHandler.requestTeleport(at.x, at.y, at.z, this.yaw(this.own), 6.0F);
            p.startRiding(this.ownSeat, true);
            w.playSound(null, at.x, at.y, at.z, SoundEvents.BLOCK_WOOD_HIT, SoundCategory.BLOCKS, 0.5F, 0.8F);
        }
        if (this.phase == Phase.WAITS) {
            this.phase = this.told ? Phase.ASKS : Phase.SPEAKS;
            this.line = this.told ? this.line : 0;
        }
        this.say(m, p);
    }

    /** He is spoken to, or his hand is taken. */
    @Override
    void touched(Morning m, ServerPlayerEntity p, WakingDoubleEntity whom) {
        if (whom != this.he) {
            return;
        }
        switch (this.phase) {
            case WAITS, SPEAKS, ASKS -> this.sit(m, p);
            case HAND -> {
                this.phase = Phase.LAST;
                this.he.holdsOut(false);
                this.say(m, p);
            }
            case LAST -> this.say(m, p);
            default -> {
            }
        }
    }

    private boolean voice() {
        return !this.he.lost(Part.VOICE);
    }

    private static Text line(String id, Object... with) {
        return Text.translatable("talk.dreamrift." + id, with);
    }

    /** What he says now, and what can be said to it. */
    private void say(Morning m, ServerPlayerEntity p) {
        switch (this.phase) {
            case SPEAKS -> this.send(p, line("begin." + this.line), List.of(line("begin." + this.line + ".reply")));
            case ASKS -> {
                Questions.Question q = this.asked.get(this.n);
                if (this.order.isEmpty()) {
                    this.order = new ArrayList<>(List.of(0, 1, 2, 3));
                    Collections.shuffle(this.order, m.random);
                }
                this.send(p, q.asks(), this.order.stream().map(q.answers()::get).toList());
            }
            case LAST -> this.send(p, line("last"), List.of(line("last.reply")));
            default -> {
            }
        }
    }

    private void send(ServerPlayerEntity p, Text says, List<Text> replies) {
        WakingNet.talk(p, says, replies, this.marks, this.asked.size(), this.voice());
        if (this.voice()) {
            this.murmur(p.getServerWorld(), says);
        }
    }

    /** His voice, as long as he has one: no words in it, but as many as there are. */
    private void murmur(ServerWorld w, Text says) {
        w.playSound(null, this.he.getX(), this.he.getEyeY(), this.he.getZ(), says.getString().length() > 44 ? WakingThings.SAYS_MUCH : WakingThings.SAYS, SoundCategory.PLAYERS, 0.9F, 1.0F);
    }

    /** One has answered: with which of the answers as they lay before one. */
    void answered(Morning m, ServerPlayerEntity p, int which) {
        switch (this.phase) {
            case SPEAKS -> {
                if (++this.line >= 3) {
                    this.told = true;
                    this.phase = Phase.ASKS;
                    this.order = List.of();
                }
                this.say(m, p);
            }
            case ASKS -> {
                if (which < 0 || which >= this.order.size()) {
                    return;
                }
                boolean is = this.order.get(which) == 0;
                this.marks.add(is);
                WakingData.add(DreamerState.of(p), "asked", this.asked.get(this.n).id());
                String says = is ? this.gives(m, p) : this.takes(m, p);
                this.phase = Phase.HEARS;
                this.since = 0;
                this.send(p, line(says), List.of());
            }
            case LAST -> {
                this.phase = Phase.OVER;
                this.since = 0;
                WakingNet.hush(p);
            }
            default -> {
            }
        }
    }

    /** It is so: he has to give something back. */
    private String gives(Morning m, ServerPlayerEntity p) {
        Part part = Part.values()[Math.min(this.right++, Part.values().length - 1)];
        ServerWorld w = p.getServerWorld();
        double up = switch (part) {
            case HELMET, VOICE, NAME, FACE -> 1.25;
            case CHEST, WEAPON, SHIELD -> 0.85;
            default -> 0.4;
        };
        this.he.lose(part);
        this.duel.lost(part);
        w.spawnParticles(WakingThings.STITCH_PARTICLE, this.he.getX(), this.he.getY() + up, this.he.getZ(), 14, 0.22, 0.14, 0.22, 0.0);
        w.playSound(null, this.he.getX(), this.he.getY() + up, this.he.getZ(), WakingThings.UNPICKED, SoundCategory.PLAYERS, 1.0F, 0.9F + 0.03F * this.right);
        return "right." + part.name().toLowerCase(java.util.Locale.ROOT);
    }

    /** It is not so: he takes something of one's own, till the dream is over. */
    private String takes(Morning m, ServerPlayerEntity p) {
        ServerWorld w = p.getServerWorld();
        int what = (this.taken[0] + this.taken[1] + this.taken[2]) % 3;
        this.taken[what]++;
        this.changed(p);
        // it goes from one's own chest, over the table, to him
        Vec3d a = p.getEyePos().add(0.0, -0.75, 0.0), b = this.he.getEyePos().add(0.0, -0.45, 0.0);
        for (int i = 2; i <= 6; i++) {
            Vec3d at = a.lerp(b, i / 7.0);
            m.later(1 + (i - 2) * 3, one -> w.spawnParticles(what == 0 ? net.minecraft.particle.ParticleTypes.HEART : what == 1 ? net.minecraft.particle.ParticleTypes.CLOUD : net.minecraft.particle.ParticleTypes.HAPPY_VILLAGER,
                at.x, at.y, at.z, 1, 0.03, 0.03, 0.03, 0.0));
        }
        w.playSound(null, p.getX(), p.getEyeY(), p.getZ(), WakingThings.TAKEN_AWAY, SoundCategory.PLAYERS, 1.0F, 1.0F);
        return "wrong." + new String[]{"heart", "quick", "luck"}[what] + (this.taken[what] > 1 ? ".more" : "");
    }

    private void changed(ServerPlayerEntity p) {
        EntityAttributeInstance life = p.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH), pace = p.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        if (life != null) {
            life.removeModifier(HEART);
            if (this.taken[0] > 0) {
                life.addTemporaryModifier(new EntityAttributeModifier(HEART, "dreamrift table", -2.0 * this.taken[0], EntityAttributeModifier.Operation.ADDITION));
                p.setHealth(Math.min(p.getHealth(), p.getMaxHealth()));
            }
        }
        if (pace != null) {
            pace.removeModifier(QUICK);
            if (this.taken[1] > 0) {
                pace.addTemporaryModifier(new EntityAttributeModifier(QUICK, "dreamrift table", -0.06 * this.taken[1], EntityAttributeModifier.Operation.MULTIPLY_TOTAL));
            }
        }
    }

    /** What he took is one's own again: whichever way this has ended. */
    static void back(ServerPlayerEntity p) {
        EntityAttributeInstance life = p.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH), pace = p.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        if (life != null) {
            life.removeModifier(HEART);
        }
        if (pace != null) {
            pace.removeModifier(QUICK);
        }
    }

    // ------------------------------------------------------------------------------------------------ what goes on

    @Override
    void tick(Morning m, ServerPlayerEntity p) {
        if (this.he == null || this.he.isRemoved()) {
            return;
        }
        ServerWorld w = p.getServerWorld();
        this.since++;
        boolean sits = p.getVehicle() == this.ownSeat && this.ownSeat != null;
        if (this.phase != Phase.FIGHTS && !this.white) {
            // he looks at one, as far as one can turn one's head at a table
            float yaw = Way.yaw(this.he.getPos(), p.getPos()), body = this.yaw(this.his), off = MathHelper.wrapDegrees(yaw - body);
            Vec3d eye = this.he.getEyePos();
            this.he.setBodyYaw(body);
            float y = Way.turn(this.he.getHeadYaw(), body + MathHelper.clamp(off, -78.0F, 78.0F), 6.0F);
            this.he.setYaw(body);
            this.he.setHeadYaw(y);
            this.he.setPitch(Way.turn(this.he.getPitch(), MathHelper.clamp(Way.pitch(eye, p.getEyePos()), -30.0F, 40.0F), 4.0F));
        }
        switch (this.phase) {
            case WAITS -> {
                if (--this.sips <= 0) {
                    this.sips = 220 + m.random.nextInt(140);
                    this.he.swing();
                    w.playSound(null, this.he.getX(), this.he.getEyeY(), this.he.getZ(), SoundEvents.ENTITY_GENERIC_DRINK, SoundCategory.PLAYERS, 0.4F, 0.9F);
                }
                if (!this.called && m.open(p) > 34 && p.squaredDistanceTo(this.he) < 26.0 && Yesterday.clear(w, this.he.getEyePos(), p.getEyePos(), p)) {
                    this.called = true;
                    WakingNet.says(p, line("sit"));
                    this.murmur(w, line("sit"));
                }
            }
            case SPEAKS, ASKS, HEARS -> {
                if (!sits && this.since > 4) {
                    // one has got up: he waits
                    WakingNet.hush(p);
                    if (this.phase == Phase.HEARS) {
                        this.next();
                    }
                    this.phase = this.phase == Phase.FIGHTS || this.phase == Phase.HAND ? this.phase : Phase.WAITS;
                    this.since = 0;
                } else if (this.phase == Phase.HEARS && this.since > 58) {
                    this.next();
                    if (this.phase == Phase.ASKS) {
                        this.say(m, p);
                    }
                }
            }
            case FIGHTS -> this.fights(m, p, w);
            case YIELDS -> {
                this.he.face(p.getEyePos(), 9.0F);
                this.he.crouch(true);
                if (this.since == 26) {
                    WakingNet.says(p, line(this.he.lost(Part.FACE) ? "yields.faceless" : "yields"));
                    if (this.voice()) {
                        this.murmur(w, line("yields"));
                    }
                }
                if (this.since > 70) {
                    this.he.crouch(false);
                    this.hand(w);
                }
            }
            case HAND, LAST -> {
                if (this.white) {
                    this.he.face(p.getEyePos(), 9.0F);
                    this.he.setBodyYaw(this.he.getYaw());
                }
            }
            case OVER -> {
                if (this.since == 1) {
                    w.playSound(null, this.he.getX(), this.he.getEyeY(), this.he.getZ(), WakingThings.AGREED, SoundCategory.PLAYERS, 1.0F, 1.0F);
                    // what he is given back he is given by one's own hand: a face, and a place to stand
                    this.he.whole();
                    w.spawnParticles(WakingThings.STITCH_PARTICLE, this.he.getX(), this.he.getY() + 1.0, this.he.getZ(), 40, 0.3, 0.6, 0.3, 0.0);
                } else if (this.since == 46) {
                    NbtCompound data = WakingData.of(p);
                    if (!data.getBoolean("passed")) {
                        data.putBoolean("passed", true);
                        data.putInt("answered", this.right);
                    }
                    // (whoever has made peace with themselves can leave themselves at home)
                    com.windykindy49.dreamrift.core.Sonnik.learn(p, "guard_shadow");
                    if (com.windykindy49.dreamrift.block.Keepsakes.due(com.windykindy49.dreamrift.core.DreamerState.of(p), "double", p.getRandom())) {
                        data.putBoolean("teaDue", true);
                    }
                    WakingData.of(p).putInt("best", Math.max(WakingData.of(p).getInt("best"), this.right));
                    m.seenThrough(p);
                }
            }
        }
    }

    /** The next question; and after the last of them it is settled how it goes on. */
    private void next() {
        this.n++;
        this.order = List.of();
        this.since = 0;
        if (this.n < this.asked.size()) {
            this.phase = Phase.ASKS;
            return;
        }
        if (this.right >= this.asked.size()) {
            this.phase = Phase.HAND;
            this.he.holdsOut(true);
            this.he.loseAll();
        } else {
            this.phase = Phase.FIGHTS;
        }
    }

    private void hand(ServerWorld w) {
        this.phase = Phase.HAND;
        this.since = 0;
        this.he.holdsOut(true);
        w.playSound(null, this.he.getX(), this.he.getY() + 1.0, this.he.getZ(), WakingThings.SEW, SoundCategory.PLAYERS, 0.8F, 0.8F);
    }

    /** The room comes apart at its seams, and behind it there is bare canvas, and the two of them on it. */
    private void fights(Morning m, ServerPlayerEntity p, ServerWorld w) {
        if (this.since == 1) {
            this.send(p, line("fight"), List.of());
        } else if (this.since == 50) {
            WakingNet.hush(p);
            WakingNet.seams(p);
            this.white = true;
            p.stopRiding();
            this.he.stopRiding();
            Vec3d mid = Vec3d.ofBottomCenter(m.shot.dreamt(this.arena));
            p.networkHandler.requestTeleport(mid.x - 4.5, mid.y, mid.z, -90.0F, 0.0F);
            p.setVelocity(Vec3d.ZERO);
            p.fallDistance = 0.0F;
            p.setHealth(p.getMaxHealth());
            p.getHungerManager().setFoodLevel(20);
            WakingNet.scene(p, this.told(m));
            this.duel.begins(this.he, mid.add(4.5, 0.0, 0.0));
        }
        if (this.white && p.getY() < this.arena.getY() - 5) {
            // over the rim of it one comes back to the middle
            Vec3d mid = Vec3d.ofBottomCenter(m.shot.dreamt(this.arena));
            WakingNet.blink(p, 3);
            p.networkHandler.requestTeleport(mid.x, mid.y, mid.z, p.getYaw(), p.getPitch());
            p.setVelocity(Vec3d.ZERO);
            p.fallDistance = 0.0F;
        }
    }

    /** He is beaten. */
    void yields(ServerWorld w) {
        this.phase = Phase.YIELDS;
        this.since = 0;
        this.he.equipStack(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        this.he.equipStack(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
        w.playSound(null, this.he.getX(), this.he.getY() + 1.0, this.he.getZ(), WakingThings.UNPICKED, SoundCategory.PLAYERS, 1.0F, 0.8F);
    }

    @Override
    void end(Morning m) {
        for (Entity e : new Entity[]{this.he, this.hisSeat, this.ownSeat}) {
            if (e != null) {
                e.discard();
            }
        }
        this.shown.forEach(Entity::discard);
        this.shown.clear();
        if (this.duel != null) {
            this.duel.ends();
        }
    }

    // ------------------------------------------------------------------------------------------------ for checks

    /** All has been said, and so many of the nine were so; now it comes to blows. */
    void staged(Morning m, ServerPlayerEntity p, int right) {
        ServerWorld w = p.getServerWorld();
        this.end(m);
        java.util.Arrays.fill(this.taken, 0);
        this.begin(m, p);
        this.he.stopRiding();
        this.right = 0;
        for (int i = 0; i < NINE; i++) {
            if (i < right) {
                this.gives(m, p);
            } else {
                this.takes(m, p);
            }
        }
        this.white = true;
        this.phase = Phase.FIGHTS;
        this.since = 100;
        this.duel.begins(this.he, Vec3d.ofBottomCenter(m.shot.dreamt(this.arena)).add(4.5, 0.0, 0.0));
    }

    Phase phase() {
        return this.phase;
    }

    WakingDoubleEntity he() {
        return this.he;
    }

    Duel duel() {
        return this.duel;
    }

    int right() {
        return this.right;
    }

    int asked() {
        return this.asked.size();
    }

    int at() {
        return this.n;
    }

    /** Which of the answers before one is the true one. */
    int truth() {
        return this.order.indexOf(0);
    }

    BlockPos table() {
        return this.table;
    }

    BlockPos own() {
        return this.own;
    }

    BlockPos his() {
        return this.his;
    }

    Map<BlockPos, BlockState> rugs() {
        return this.rugs;
    }

    BlockPos arena() {
        return this.arena;
    }
}
