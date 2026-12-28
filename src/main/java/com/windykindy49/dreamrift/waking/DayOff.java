package com.windykindy49.dreamrift.waking;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * The second of them: a day off. Everybody who lives by the house is about, and everybody goes round in a ring: when a minute is over the rooster crows
 * and all of it is done again, step for step and word for word. One of them slips. He is half a second late; he stops, and looks; he turns back where
 * he went on a minute ago. Whoever has looked him in the eye sees him leave the ring, and he goes away behind the house, and waits if one falls back.
 * There he stands with his face to the wall, and when he turns it is one's own.
 */
final class DayOff extends Scene {
    /** How long a round is, in ticks. */
    static final int MINUTE = 1200;
    /** How many there must be to make a ring; if fewer live here, there are some more this morning, and it seems they always were. */
    static final int FEWEST = 5;
    /** So many of them walk; the others stand where they stand. */
    private static final int WALK = 22;
    static final int RINGS = 0, LEADS = 1, WAITS = 2, TURNS = 3;
    /** How far one may fall back before he waits, and how far and how long before he gives one up. */
    private static final double NEAR = 7.0, LOST = 22.0;
    private static final int GIVES_UP = 200;

    enum Cue { SAY, OTHER, GRAZE, SIT, UP, OPEN, SHUT }

    /** What one of them does in the course of a minute. */
    static final class Round {
        /** Who it is in the waking world, or null if they are nowhere but here; and what is written of them. */
        final UUID home;
        final String kind;
        final Vec3d stood;
        UUID here;
        final double[] x = new double[MINUTE], y = new double[MINUTE], z = new double[MINUTE];
        final float[] yaw = new float[MINUTE], head = new float[MINUTE], pitch = new float[MINUTE];
        final Map<Integer, List<Object[]>> cues = new HashMap<>();
        boolean walks;
        /** How far behind the others he is, in ticks: only one of them ever is. */
        double lag;

        Round(UUID home, String kind, Vec3d stood) {
            this.home = home;
            this.kind = kind;
            this.stood = stood;
        }

        void cue(int at, Cue cue, Object with) {
            this.cues.computeIfAbsent(Math.floorMod(at, MINUTE), k -> new ArrayList<>()).add(new Object[]{cue, with});
        }

        Vec3d at(double c) {
            int i = Math.floorMod((int)Math.floor(c), MINUTE), j = (i + 1) % MINUTE;
            double f = c - Math.floor(c);
            return new Vec3d(MathHelper.lerp(f, this.x[i], this.x[j]), MathHelper.lerp(f, this.y[i], this.y[j]), MathHelper.lerp(f, this.z[i], this.z[j]));
        }
    }

    final List<Round> rounds = new ArrayList<>();
    /** The one who slips. */
    Round odd;
    private BlockPos behind;
    int phase = RINGS;
    private int start, slip, slipKind, slipUntil, seenFor, step, waited, lost, arrived, turned;
    private float gaze;
    private boolean slipped, swapped, blinked;
    private List<Vec3d> path = List.of();
    private WakingDoubleEntity he;
    private Random random;

    // ------------------------------------------------------------------------------------------------ before anybody is there

    private static double pace(String kind) {
        return switch (kind) {
            case "villager", "wandering_trader" -> 0.105;
            case "cat", "wolf", "fox" -> 0.11;
            case "horse", "donkey", "mule", "llama", "camel" -> 0.095;
            case "iron_golem" -> 0.06;
            case "rabbit" -> 0.09;
            default -> 0.07;
        };
    }

    private static boolean goes(String kind) {
        return !java.util.Set.of("bee", "bat", "parrot", "allay", "cod", "salmon", "squid", "glow_squid", "tropical_fish", "pufferfish", "dolphin", "axolotl", "turtle", "tadpole", "shulker", "strider").contains(kind);
    }

    @Override
    void bake(Morning m) {
        Home h = m.home;
        Random r = this.random = m.random;
        List<Home.Soul> all = new ArrayList<>(h.folk);
        all.removeIf(s -> !mob(s.n().getString("id")) || !h.near(s));
        all.sort(Comparator.comparingDouble(s -> s.pos().squaredDistanceTo(Vec3d.ofCenter(h.bed))));
        for (Home.Soul s : all) {
            m.change(s.id(), n -> {
                n.putBoolean("NoAI", true);
                n.putBoolean("Silent", true);
                n.putBoolean("PersistenceRequired", true);
                n.putInt("EggLayTime", 1000000);
                n.putBoolean("Sitting", false);
            });
            this.rounds.add(new Round(s.id(), s.n().getString("id").substring(10), s.pos()));
        }
        List<BlockPos> room = new ArrayList<>(h.open);
        room.removeIf(p -> p.getSquaredDistance(h.bed) > 15 * 15 || Math.abs(p.getY() - h.bed.getY()) > 6 || !h.stands(p));
        if (room.size() < 30) {
            room.addAll(h.floor);
        }
        String[] more = {"villager", "villager", "chicken", "cat", "villager", "sheep"};
        for (int k = 0; this.rounds.size() < FEWEST && k < more.length && !room.isEmpty(); k++) {
            this.rounds.add(new Round(null, more[k], Way.stand(h, room.get(r.nextInt(room.size())))));
        }
        Passage door = Passage.find(h, h.floor.isEmpty() ? h.bed.up() : h.floor.get(0), new Random(r.nextLong()));
        int walkers = 0;
        boolean called = false;
        for (Round one : this.rounds) {
            BlockPos from = goes(one.kind) && walkers < WALK ? Way.near(h, one.stood, 2) : null;
            boolean house = !called && one.kind.equals("villager") && door != null && door.leaf() && !h.shot.altered(door.at());
            if (from == null || !this.ring(h, one, from, r, house ? door : null)) {
                this.stand(one, r);
            } else {
                walkers++;
                called |= house;
            }
        }
        // (fish in a pond and cows in a narrow pen go nowhere, however many there are: then a neighbour comes who does)
        for (int tries = 0; walkers == 0 && tries < 16 && !room.isEmpty(); tries++) {
            BlockPos at = room.get(r.nextInt(room.size()));
            Round one = new Round(null, "villager", Way.stand(h, at));
            if (this.ring(h, one, at, r, door != null && door.leaf() && !h.shot.altered(door.at()) ? door : null)) {
                this.rounds.add(one);
                walkers++;
            }
        }
        // who slips: a man rather than a beast, and one who goes about
        List<Round> fit = new ArrayList<>(this.rounds);
        fit.removeIf(o -> !o.walks);
        List<Round> men = new ArrayList<>(fit);
        men.removeIf(o -> !o.kind.equals("villager") && !o.kind.equals("wandering_trader"));
        this.odd = men.isEmpty() ? fit.isEmpty() ? null : fit.get(r.nextInt(fit.size())) : men.get(r.nextInt(men.size()));
        this.behind = this.odd == null ? null : behind(h, door, BlockPos.ofFloored(this.odd.stood.x, this.odd.stood.y + 0.2, this.odd.stood.z));
    }

    /** Somebody has to go about, or nobody can be out of step. */
    @Override
    boolean shows() {
        return this.odd != null;
    }

    private static boolean mob(String id) {
        EntityType<?> type = net.minecraft.registry.Registries.ENTITY_TYPE.get(new net.minecraft.util.Identifier(id));
        return id.startsWith("minecraft:") && (type.getSpawnGroup() != net.minecraft.entity.SpawnGroup.MISC || type == EntityType.VILLAGER || type == EntityType.IRON_GOLEM || type == EntityType.SNOW_GOLEM || type == EntityType.WANDERING_TRADER);
    }

    /** One who stays where he is, turns his head now and then and says what he says. */
    private void stand(Round one, Random r) {
        float yaw = r.nextFloat() * 360.0F;
        for (int i = 0; i < MINUTE; i++) {
            one.x[i] = one.stood.x;
            one.y[i] = one.stood.y;
            one.z[i] = one.stood.z;
            one.yaw[i] = yaw;
            one.head[i] = yaw + (float)Math.sin(i * Math.PI * 2.0 * 3.0 / MINUTE) * 35.0F;
        }
        one.cue(100 + r.nextInt(900), Cue.SAY, null);
    }

    /** Lays out a round on foot: three or four spots, a while at each, and back to where it began when the minute is over. */
    private boolean ring(Home h, Round one, BlockPos from, Random r, Passage door) {
        double pace = pace(one.kind);
        boolean in = h.room(from);
        boolean wide = one.kind.equals("cow") || one.kind.equals("horse") || one.kind.equals("iron_golem") || one.kind.equals("mooshroom") || one.kind.equals("llama");
        Map<BlockPos, Integer> far = Way.reach(h, from, q -> h.room(q) == in && (!wide || roomy(h, q)), false, one.kind.equals("chicken") || one.kind.equals("rabbit") ? 6 : 10);
        List<BlockPos> spots = new ArrayList<>(far.keySet());
        spots.removeIf(p -> far.get(p) < 2);
        if (spots.size() < 4) {
            return false;
        }
        for (int stops = 4; stops >= 1; stops--) {
            List<BlockPos> goals = new ArrayList<>();
            if (door != null) {
                goals.add(door.outer());
            }
            while (goals.size() < stops) {
                goals.add(spots.get(r.nextInt(spots.size())));
            }
            goals.add(from);
            List<List<Vec3d>> ways = new ArrayList<>();
            BlockPos here = from;
            int walk = 0;
            boolean ok = true;
            for (BlockPos g : goals) {
                List<BlockPos> way = Way.find(h, here, g, false, 1500);
                if (way.isEmpty()) {
                    ok = false;
                    break;
                }
                List<Vec3d> steps = Way.walk(h, way, pace);
                ways.add(steps);
                walk += steps.size();
                here = g;
            }
            if (!ok || walk > MINUTE * 0.72) {
                if (!ok) {
                    door = null;
                }
                continue;
            }
            int rest = MINUTE - walk, n = 0;
            float yaw = r.nextFloat() * 360.0F;
            int[] share = new int[ways.size()];
            int sum = 0;
            for (int k = 0; k < share.length; k++) {
                share[k] = 2 + r.nextInt(5);
                sum += share[k];
            }
            for (int k = 0; k < ways.size(); k++) {
                List<Vec3d> steps = ways.get(k);
                for (int i = 0; i < steps.size() && n < MINUTE; i++, n++) {
                    Vec3d at = steps.get(i), ahead = steps.get(Math.min(steps.size() - 1, i + 10));
                    if (ahead.subtract(at).horizontalLengthSquared() > 0.04) {
                        yaw = Way.turn(yaw, Way.yaw(at, ahead), 9.0F);
                    }
                    set(one, n, at, yaw, yaw + (float)Math.sin(n * 0.05) * 6.0F, 4.0F);
                }
                Vec3d at = steps.get(steps.size() - 1);
                int stays = k == ways.size() - 1 ? MINUTE - n : rest * share[k] / sum;
                boolean calls = door != null && k == 0;
                this.stay(one, n, Math.min(stays, MINUTE - n), at, yaw, r, calls ? door : null);
                yaw = one.yaw[Math.min(MINUTE - 1, n + Math.max(0, stays - 1))];
                n = Math.min(MINUTE, n + stays);
            }
            one.walks = true;
            return true;
        }
        return false;
    }

    private static boolean roomy(Home h, BlockPos p) {
        for (net.minecraft.util.math.Direction d : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
            if (!h.free(p.offset(d))) {
                return false;
            }
        }
        return true;
    }

    private static void set(Round one, int n, Vec3d at, float yaw, float head, float pitch) {
        one.x[n] = at.x;
        one.y[n] = at.y;
        one.z[n] = at.z;
        one.yaw[n] = yaw;
        one.head[n] = head;
        one.pitch[n] = pitch;
    }

    /** What one does who has come to where he was going, for so long. */
    private void stay(Round one, int from, int ticks, Vec3d at, float yaw, Random r, Passage door) {
        float want = door != null ? Way.yaw(at, Vec3d.ofBottomCenter(door.at())) : yaw + (r.nextFloat() - 0.5F) * 120.0F, side = 0.0F, down = 6.0F;
        int turns = 0;
        for (int i = 0; i < ticks; i++) {
            yaw = Way.turn(yaw, want, 6.0F);
            if (door == null && --turns <= 0) {
                turns = 28 + r.nextInt(46);
                side = (r.nextFloat() - 0.5F) * 100.0F;
                down = r.nextFloat() * 24.0F - 8.0F;
            }
            float head = i == 0 ? yaw : one.head[from + i - 1], pitch = i == 0 ? 4.0F : one.pitch[from + i - 1];
            set(one, from + i, at, yaw, Way.turn(head, yaw + side, 7.0F), Way.turn(pitch, down, 3.0F));
        }
        if (door != null && ticks > 70) {
            // he looks in at the door, every minute
            one.cue(from + 14, Cue.OPEN, door.at());
            one.cue(from + 24, Cue.SAY, null);
            one.cue(from + 56, Cue.SHUT, door.at());
            return;
        }
        if (ticks > 60) {
            switch (one.kind) {
                case "sheep" -> {
                    one.cue(from + 12 + r.nextInt(ticks - 56), Cue.GRAZE, null);
                    one.cue(from + ticks - 8, Cue.SAY, null);
                }
                case "cat", "wolf" -> {
                    one.cue(from + 10, Cue.SIT, null);
                    one.cue(from + ticks - 6, Cue.UP, null);
                    one.cue(from + 16 + r.nextInt(ticks - 30), Cue.SAY, null);
                }
                default -> one.cue(from + 8 + r.nextInt(ticks - 16), Cue.SAY, null);
            }
        } else if (ticks > 10 && r.nextInt(2) == 0) {
            one.cue(from + ticks / 2, Cue.SAY, null);
        }
    }

    /** A spot at the back of the house, as far from its door as one can get and still be by the wall; or, with no house, some way off. */
    static BlockPos behind(Home h, Passage door, BlockPos from) {
        BlockPos start = door != null && h.stands(door.outer()) ? door.outer() : from;
        Map<BlockPos, Integer> far = Way.reach(h, start, q -> !h.room(q), false, 110);
        BlockPos best = null;
        double worth = -1.0;
        Vec3d mid = h.middle();
        for (Map.Entry<BlockPos, Integer> e : far.entrySet()) {
            BlockPos p = e.getKey();
            if (!h.stands(p) || e.getValue() < 6) {
                continue;
            }
            double dx = Math.max(Math.max(h.low.getX() - p.getX(), p.getX() - h.high.getX()), 0), dz = Math.max(Math.max(h.low.getZ() - p.getZ(), p.getZ() - h.high.getZ()), 0), by = Math.max(dx, dz);
            if (h.housed() ? by < 2 || by > 4 || h.covered(p) && h.top(p.getX(), p.getZ()) - p.getY() > 12 : p.getSquaredDistance(h.bed) > 20 * 20) {
                continue;
            }
            // over against the door: the house stands between
            double away = door == null ? Math.sqrt(p.getSquaredDistance(start)) : -((p.getX() - mid.x) * door.out().getOffsetX() + (p.getZ() - mid.z) * door.out().getOffsetZ()) * 1.5 + e.getValue() * 0.1 - by * 0.4;
            if (away > worth) {
                worth = away;
                best = p;
            }
        }
        return best;
    }

    // ------------------------------------------------------------------------------------------------ while it goes round

    @Override
    void begin(Morning m, ServerPlayerEntity p) {
        ServerWorld world = p.getServerWorld();
        this.start = m.ticks + 20;
        this.slip = 260 + this.random.nextInt(160);
        for (Round one : this.rounds) {
            one.here = one.home != null ? m.folk.get(one.home) : this.bring(world, m, one);
        }
        if (this.odd != null && world.getEntity(this.odd.here) instanceof LivingEntity e) {
            e.setInvulnerable(true);
        }
    }

    /** One who lives nowhere but in this morning. */
    private UUID bring(ServerWorld world, Morning m, Round one) {
        EntityType<?> type = net.minecraft.registry.Registries.ENTITY_TYPE.get(new net.minecraft.util.Identifier("minecraft", one.kind));
        if (!(type.create(world) instanceof MobEntity mob)) {
            return null;
        }
        mob.refreshPositionAndAngles(one.x[0] + m.shot.shift, one.y[0], one.z[0], one.yaw[0], 0.0F);
        mob.initialize(world, world.getLocalDifficulty(mob.getBlockPos()), SpawnReason.EVENT, null, null);
        mob.setAiDisabled(true);
        mob.setSilent(true);
        mob.setPersistent();
        mob.setBaby(false);
        mob.addCommandTag(Morning.FOLK);
        world.spawnEntity(mob);
        return mob.getUuid();
    }

    @Override
    void tick(Morning m, ServerPlayerEntity p) {
        ServerWorld world = p.getServerWorld();
        int c = m.ticks - this.start;
        if (c < 0) {
            c = 0;
        } else if (c > 0 && c % MINUTE == 0 && this.phase != TURNS) {
            // and from the beginning
            m.crow(p);
        }
        if (this.phase != TURNS) {
            for (Round one : this.rounds) {
                if (one != this.odd || this.phase == RINGS) {
                    this.go(m, world, one, c, p);
                }
            }
        }
        if (this.odd == null) {
            return;
        }
        switch (this.phase) {
            case RINGS -> this.slips(m, p, world, c);
            case LEADS -> this.leads(m, p, world);
            default -> this.face(m, p, world);
        }
    }

    private void go(Morning m, ServerWorld world, Round one, int c, ServerPlayerEntity p) {
        if (one.here == null) {
            return;
        }
        Entity e = world.getEntity(one.here);
        if (!(e instanceof LivingEntity who) || !who.isAlive()) {
            // whoever has come to harm is there again when the minute begins anew
            if (c % MINUTE == 1 && one.home == null) {
                one.here = this.bring(world, m, one);
            }
            return;
        }
        double at = c - one.lag;
        int i = Math.floorMod((int)Math.floor(at), MINUTE);
        Vec3d pos = one.at(at);
        who.setPosition(pos.x + m.shot.shift, pos.y, pos.z);
        who.setVelocity(Vec3d.ZERO);
        who.setOnGround(true);
        boolean looks = one == this.odd && this.slipKind == 1 && m.ticks < this.slipUntil, back = one == this.odd && this.slipKind == 2 && m.ticks < this.slipUntil;
        if (looks) {
            Vec3d eye = who.getEyePos();
            float yaw = Way.yaw(eye, p.getEyePos());
            who.setHeadYaw(Way.turn(who.getHeadYaw(), yaw, 9.0F));
            who.setPitch(Way.turn(who.getPitch(), Way.pitch(eye, p.getEyePos()), 6.0F));
            who.setBodyYaw(Way.turn(who.bodyYaw, yaw, 5.0F));
            who.setYaw(who.bodyYaw);
        } else {
            float yaw = one.yaw[i] + (back ? 180.0F : 0.0F);
            who.setYaw(Way.turn(who.getYaw(), yaw, 12.0F));
            who.setBodyYaw(who.getYaw());
            who.setHeadYaw(Way.turn(who.getHeadYaw(), one.head[i] + (back ? 180.0F : 0.0F), 12.0F));
            who.setPitch(one.pitch[i]);
        }
        if (looks || back) {
            return;
        }
        for (Object[] cue : one.cues.getOrDefault(i, List.of())) {
            this.does(world, m, one, who, (Cue)cue[0], cue[1]);
        }
    }

    private void does(ServerWorld world, Morning m, Round one, LivingEntity who, Cue cue, Object with) {
        switch (cue) {
            case SAY -> this.say(world, one, who, false);
            case OTHER -> this.say(world, one, who, true);
            case GRAZE -> {
                world.sendEntityStatus(who, (byte)10);
                m.later(36, p -> world.playSound(null, who.getX(), who.getY(), who.getZ(), SoundEvents.BLOCK_GRASS_BREAK, SoundCategory.NEUTRAL, 0.5F, 1.0F));
            }
            case SIT, UP -> {
                if (who instanceof TameableEntity pet) {
                    pet.setInSittingPose(cue == Cue.SIT);
                }
            }
            case OPEN, SHUT -> Doings.leaf(world, m.shot.dreamt((BlockPos)with), cue == Cue.OPEN);
        }
    }

    private void say(ServerWorld world, Round one, LivingEntity who, boolean other) {
        SoundEvent says = switch (one.kind) {
            case "villager" -> other ? SoundEvents.ENTITY_VILLAGER_NO : SoundEvents.ENTITY_VILLAGER_AMBIENT;
            case "wandering_trader" -> other ? SoundEvents.ENTITY_WANDERING_TRADER_NO : SoundEvents.ENTITY_WANDERING_TRADER_AMBIENT;
            case "cow", "mooshroom" -> SoundEvents.ENTITY_COW_AMBIENT;
            case "sheep" -> SoundEvents.ENTITY_SHEEP_AMBIENT;
            case "pig" -> SoundEvents.ENTITY_PIG_AMBIENT;
            case "chicken" -> SoundEvents.ENTITY_CHICKEN_AMBIENT;
            case "cat" -> SoundEvents.ENTITY_CAT_AMBIENT;
            case "wolf" -> SoundEvents.ENTITY_WOLF_AMBIENT;
            case "horse" -> SoundEvents.ENTITY_HORSE_AMBIENT;
            case "donkey", "mule" -> SoundEvents.ENTITY_DONKEY_AMBIENT;
            case "goat" -> SoundEvents.ENTITY_GOAT_AMBIENT;
            case "rabbit" -> SoundEvents.ENTITY_RABBIT_AMBIENT;
            case "fox" -> SoundEvents.ENTITY_FOX_AMBIENT;
            case "llama", "trader_llama" -> SoundEvents.ENTITY_LLAMA_AMBIENT;
            case "camel" -> SoundEvents.ENTITY_CAMEL_AMBIENT;
            case "bee" -> SoundEvents.ENTITY_BEE_LOOP;
            case "parrot" -> SoundEvents.ENTITY_PARROT_AMBIENT;
            case "iron_golem" -> SoundEvents.ENTITY_IRON_GOLEM_STEP;
            default -> null;
        };
        if (says != null) {
            // the same voice at the same height each time: each has his own
            world.playSound(null, who.getX(), who.getEyeY(), who.getZ(), says, SoundCategory.NEUTRAL, 0.9F, (0.92F + (one.kind.hashCode() * 31 + (int)(one.stood.x * 7.0) & 15) * 0.01F) * (other ? Morning.LOWER : 1.0F));
        }
    }

    // ------------------------------------------------------------------------------------------------ the one who slips

    /** Three or four times a minute he does something he did not do a minute ago. */
    private void slips(Morning m, ServerPlayerEntity p, ServerWorld world, int c) {
        Entity e = this.odd.here == null ? null : world.getEntity(this.odd.here);
        if (!(e instanceof LivingEntity who) || !who.isAlive()) {
            return;
        }
        if (m.ticks < this.slipUntil) {
            this.odd.lag += this.slipKind == 1 ? 1.0 : 2.0;
        } else {
            // half a second late is as well as he can do it
            this.odd.lag += MathHelper.clamp(10.0 - this.odd.lag, -0.6, 0.4);
        }
        if (c >= MINUTE * 0.35 && --this.slip <= 0) {
            this.slip = 210 + this.random.nextInt(200);
            this.slipKind = this.slipped && this.random.nextInt(3) == 0 ? 2 : 1;
            this.slipUntil = m.ticks + (this.slipKind == 1 ? 64 : 34);
            this.slipped = true;
            if (this.random.nextInt(2) == 0) {
                this.say(world, this.odd, who, true);
            }
        }
        // one has caught him at it: one stands and looks at him while he does it, or straight after
        boolean may = this.slipped && m.ticks < this.slipUntil + 60;
        boolean looks = may && m.still >= Noticing.STILL && p.distanceTo(who) < 14.0 && eyes(p, who, 14.0);
        this.gaze = looks ? this.gaze + 1.0F : Math.max(0.0F, this.gaze - 0.5F);
        if (this.gaze >= Noticing.LOOK) {
            this.found(m, p, world, who);
        }
    }

    static boolean eyes(ServerPlayerEntity p, Entity who, double reach) {
        Vec3d eye = p.getEyePos(), end = eye.add(p.getRotationVec(1.0F).multiply(reach));
        return who.getBoundingBox().expand(0.3).raycast(eye, end).isPresent() && Yesterday.clear(p.getServerWorld(), eye, who.getBoundingBox().getCenter(), p);
    }

    private static final Oddity SLIPS = new Oddity("one_slips", Oddity.How.LOOK, 14.0) {
        @Override
        Odd make(Morning m, Home h, Random r) {
            return null;
        }
    };

    private void found(Morning m, ServerPlayerEntity p, ServerWorld world, LivingEntity who) {
        Odd o = new Odd(SLIPS);
        o.whom.add(who.getUuid());
        WakingNet.stitch(p, m, o, 1);
        this.phase = LEADS;
        this.seenFor = 24;
        BlockPos from = Way.near(m.home, who.getPos().add(-m.shot.shift, 0.0, 0.0), 2);
        this.path = from == null || this.behind == null ? List.of() : Way.walk(m.home, Way.find(m.home, from, this.behind, true, 9000), 0.125);
        this.step = this.waited = this.lost = this.arrived = 0;
        this.say(world, this.odd, who, true);
    }

    private void leads(Morning m, ServerPlayerEntity p, ServerWorld world) {
        LivingEntity who = this.he != null ? this.he : world.getEntity(this.odd.here) instanceof LivingEntity e ? e : null;
        if (who == null) {
            this.phase = RINGS;
            return;
        }
        if (this.seenFor > 0) {
            // he has been caught, and looks one in the eye
            this.seenFor--;
            this.look(who, p.getEyePos(), 10.0F);
            return;
        }
        double far = who.squaredDistanceTo(p);
        if (this.step < this.path.size()) {
            if (far > NEAR * NEAR && this.step > 12) {
                // he waits, half turned
                this.look(who, p.getEyePos(), 8.0F);
                this.lost = far > LOST * LOST ? this.lost + 1 : 0;
                if (this.lost > GIVES_UP && this.he == null) {
                    // nobody came after him: he goes back to where he was in the ring
                    this.phase = RINGS;
                    this.odd.lag = 10.0;
                    this.gaze = 0.0F;
                    this.slip = 200;
                }
                return;
            }
            Vec3d at = this.path.get(this.step).add(m.shot.shift, 0.0, 0.0), ahead = this.path.get(Math.min(this.path.size() - 1, this.step + 8)).add(m.shot.shift, 0.0, 0.0);
            this.step++;
            for (int k = 0; k < 9 && this.step + k < this.path.size(); k += 4) {
                BlockPos q = BlockPos.ofFloored(this.path.get(this.step + k)).add(m.shot.shift, 0, 0);
                if (Way.leaf(world.getBlockState(q))) {
                    Doings.leaf(world, q, true);
                }
            }
            float yaw = ahead.subtract(at).horizontalLengthSquared() > 0.01 ? Way.turn(who.getYaw(), Way.yaw(at, ahead), 12.0F) : who.getYaw();
            this.put(who, at, yaw, yaw, 4.0F);
            // round the corner he is somebody else
            if (this.he == null && this.path.size() - this.step < 40 && !Noticing.inSight(p, who.getBoundingBox())) {
                this.swap(p, world, who);
            }
            return;
        }
        this.arrived++;
        if (this.he == null) {
            if (!Noticing.inSight(p, who.getBoundingBox())) {
                this.swap(p, world, who);
            } else if (this.arrived > 50 && !this.blinked) {
                this.blinked = true;
                WakingNet.blink(p, 2);
                m.later(5, q -> {
                    if (this.he == null) {
                        this.swap(q, q.getServerWorld(), who);
                    }
                });
            }
        }
        // with his face to the wall
        Vec3d wall = Vec3d.ofCenter(m.home.low).add(Vec3d.ofCenter(m.home.high)).multiply(0.5).add(m.shot.shift, 0.0, 0.0);
        if (this.he != null) {
            float yaw = Way.turn(this.he.getYaw(), Way.yaw(this.he.getPos(), wall), 8.0F);
            this.put(this.he, this.he.getPos(), yaw, yaw, 12.0F);
            if (this.arrived > 16 && this.he.squaredDistanceTo(p) < 4.6 * 4.6 && Noticing.inSight(p, this.he.getBoundingBox())) {
                this.phase = WAITS;
                this.turned = 0;
            }
        }
    }

    private void look(LivingEntity who, Vec3d at, float most) {
        float yaw = Way.yaw(who.getEyePos(), at);
        who.setHeadYaw(Way.turn(who.getHeadYaw(), yaw, most));
        who.setPitch(Way.turn(who.getPitch(), Way.pitch(who.getEyePos(), at), most));
        who.setBodyYaw(Way.turn(who.bodyYaw, yaw, most * 0.6F));
        who.setYaw(who.bodyYaw);
    }

    private void put(LivingEntity who, Vec3d at, float yaw, float head, float pitch) {
        if (who instanceof WakingDoubleEntity d) {
            d.at(at, yaw, pitch);
        } else {
            who.setPosition(at.x, at.y, at.z);
            who.setYaw(yaw);
            who.setBodyYaw(yaw);
            who.setHeadYaw(head);
            who.setPitch(pitch);
            who.setOnGround(true);
        }
    }

    /** Where he was there is somebody who is dressed as one is dressed. */
    private void swap(ServerPlayerEntity p, ServerWorld world, LivingEntity who) {
        this.he = WakingDoubleEntity.of(p, world, (self, w) -> { });
        this.he.setCustomNameVisible(false);
        this.he.at(who.getPos(), who.getYaw(), 8.0F);
        who.discard();
        world.spawnEntity(this.he);
        this.swapped = true;
    }

    /** He turns round. Everybody else has stopped. */
    private void face(Morning m, ServerPlayerEntity p, ServerWorld world) {
        if (this.he == null || this.he.isRemoved()) {
            this.phase = RINGS;
            return;
        }
        this.phase = TURNS;
        this.turned++;
        if (this.turned == 12) {
            world.playSound(null, this.he.getX(), this.he.getEyeY(), this.he.getZ(), WakingThings.WARY, SoundCategory.PLAYERS, 1.0F, 0.9F);
        }
        if (this.turned == 46) {
            this.he.setCustomNameVisible(true);
        }
        if (this.turned > 14) {
            // slowly: first the head, then all of him
            Vec3d at = p.getEyePos();
            float yaw = Way.yaw(this.he.getEyePos(), at);
            float head = Way.turn(this.he.getHeadYaw(), yaw, 5.5F), body = this.turned > 26 ? Way.turn(this.he.bodyYaw, yaw, 7.0F) : this.he.bodyYaw;
            this.he.setYaw(body);
            this.he.setBodyYaw(body);
            this.he.setHeadYaw(head);
            this.he.setPitch(Way.turn(this.he.getPitch(), Way.pitch(this.he.getEyePos(), at), 4.0F));
        }
        if (this.turned == 84) {
            world.playSound(null, this.he.getX(), this.he.getEyeY(), this.he.getZ(), WakingThings.SEEN, SoundCategory.PLAYERS, 0.8F, 1.0F);
        }
        if (this.turned >= 104) {
            m.seenThrough(p);
        }
    }

    /** For checks. */
    WakingDoubleEntity he() {
        return this.he;
    }

    float gaze() {
        return this.gaze;
    }

    int arrivedFor() {
        return this.arrived;
    }

    void findNow(Morning m, ServerPlayerEntity p) {
        if (p.getServerWorld().getEntity(this.odd.here) instanceof LivingEntity who) {
            this.found(m, p, p.getServerWorld(), who);
        }
    }

    BlockPos behindAt() {
        return this.behind;
    }

    boolean swapped() {
        return this.swapped;
    }

    int startAt() {
        return this.start;
    }

    void slipNow() {
        this.slip = 0;
        this.slipped = true;
    }

    /** Everything he stood for is gone with the morning. */
    @Override
    void end(Morning m) {
        if (this.he != null) {
            this.he.discard();
        }
    }

    static Box about(Vec3d at) {
        return new Box(at, at).expand(0.6);
    }
}
