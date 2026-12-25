package com.windykindy49.dreamrift.waking;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.PlayerDreams;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Slumber;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * A friend who has come into one's false morning with a spindle. What the friend sees that is wrong there is seen for both. But of two who come one has somebody with them: there are two of
 * the friend, and the other follows one about, a little late in all he does, and when one's back is turned he undoes what one has found. One strike settles which of them it was. If it was
 * the friend, the friend wakes up.
 */
public final class Guest {
    /** One time in so many there are two of the friend; and so many friends there can be in one morning. */
    static int ONE_IN = 2;
    static final int MOST = 3;
    /** The last of the mornings two can be in: in the next one is a cat, and at the table there are two chairs. */
    static final int ALONE_FROM = 6;
    /** How often he undoes something, at the most, and how long he keeps quiet before and between, in ticks. */
    static final int UNDOES = 2, QUIET = 700;
    /** For checks: another quiet than that. */
    static int quiet = QUIET;

    final UUID id;
    Vec3d stood = Vec3d.ZERO;
    int still;
    /** For how long each of the things that are wrong has been looked at by these eyes. */
    final Map<Odd, Float> gaze = new HashMap<>();
    /** The other of the two, as long as he has not been found out. */
    WakingDoubleEntity other;

    private Guest(UUID id) {
        this.id = id;
    }

    static void init() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (!(player instanceof ServerPlayerEntity by) || !WakingWorld.is(world) || !(entity instanceof ServerPlayerEntity struck)) {
                return ActionResult.PASS;
            }
            Morning m = Morning.in(by);
            Guest g = m == null || !by.getUuid().equals(m.owner) ? null : m.guest(struck.getUuid());
            if (g == null || g.other == null || g.other.isRemoved()) {
                return ActionResult.PASS;
            }
            // the wrong one: it was the friend
            WakingDoubleEntity he = g.other;
            g.other = null;
            he.apart();
            // (there is a breath drawn, and nobody where the friend was)
            struck.getServerWorld().spawnParticles(ModParticles.DREAM_DUST, struck.getX(), struck.getY() + 0.9, struck.getZ(), 26, 0.25, 0.5, 0.25, 0.02);
            struck.getServerWorld().playSound(null, struck.getBlockPos(), ModSounds.WAKE_SHOCK, SoundCategory.PLAYERS, 0.8F, 1.1F);
            leaves(m, struck);
            return ActionResult.SUCCESS;
        });
    }

    // ------------------------------------------------------------------------------------------------ in and out

    /** Somebody has laid a spindle on the body of one who is in a false morning. PASS if that one is not; FAIL if nobody else can come there. */
    static ActionResult joins(ServerPlayerEntity guest, ServerPlayerEntity host) {
        Morning m = Morning.of(host.getUuid());
        if (m == null || m.state != Morning.RISEN || !PlayerDreams.friend(guest, host)) {
            return ActionResult.PASS;
        }
        if (m.kind >= ALONE_FROM || m.guests.size() >= MOST) {
            guest.sendMessage(Text.translatable("message.dreamrift.waking.alone"), true);
            return ActionResult.FAIL;
        }
        if (!SleepManager.fallAsleep(guest, false)) {
            return ActionResult.FAIL;
        }
        Guest g = new Guest(guest.getUuid());
        m.guests.add(g);
        List<Vec3d> spots = spots(m, host);
        m.receive(guest, spots.get(0));
        ServerWorld into = guest.getServerWorld();
        if (spots.size() > 1 && ONE_IN > 0 && m.random.nextInt(ONE_IN) == 0) {
            g.other = second(m, guest, into, spots.get(1));
        }
        WakingBook.mark(DreamerState.of(host), "together");
        if (Waking.open(DreamerState.of(guest))) {
            WakingBook.mark(DreamerState.of(guest), "together");
        }
        return ActionResult.SUCCESS;
    }

    /** Where two can come from without one seeing them come: the nearest places in the house that one does not see, then any. */
    private static List<Vec3d> spots(Morning m, ServerPlayerEntity host) {
        List<Vec3d> hidden = new ArrayList<>(), open = new ArrayList<>();
        List<BlockPos> floor = new ArrayList<>(m.home.floor);
        java.util.Collections.shuffle(floor, m.random);
        for (BlockPos p : floor) {
            Vec3d at = Vec3d.ofBottomCenter(m.shot.dreamt(p)).add(0.0, Way.feet(m.home, p) - p.getY(), 0.0);
            double far = at.distanceTo(host.getPos());
            if (far < 3.0 || !Guard.stands(host.getServerWorld(), BlockPos.ofFloored(at))) {
                continue;
            }
            (Noticing.inSight(host, new net.minecraft.util.math.Box(at.x - 0.3, at.y, at.z - 0.3, at.x + 0.3, at.y + 1.8, at.z + 0.3)) ? open : hidden).add(at);
        }
        hidden.addAll(open);
        List<Vec3d> out = new ArrayList<>();
        for (Vec3d at : hidden) {
            if (out.isEmpty() || at.distanceTo(out.get(0)) > 3.0) {
                out.add(at);
            }
            if (out.size() == 2) {
                break;
            }
        }
        if (out.isEmpty()) {
            out.add(host.getPos());
        }
        return out;
    }

    /** One of those who came goes: wakes where their own body is. */
    static void leaves(Morning m, ServerPlayerEntity guest) {
        Guest g = m.guest(guest.getUuid());
        if (g == null) {
            return;
        }
        m.guests.remove(g);
        if (g.other != null && !g.other.isRemoved()) {
            g.other.apart();
        }
        if (SleepManager.isAsleep(guest)) {
            SleepManager.wake(guest, SleepManager.Wake.SELF, 0.0F, null);
        }
    }

    /** The morning is over, and with it for all who are in it. */
    static void over(Morning m, MinecraftServer server) {
        for (Guest g : List.copyOf(m.guests)) {
            ServerPlayerEntity one = server.getPlayerManager().getPlayer(g.id);
            if (one != null) {
                // (at the end of this tick: the one whose morning it is may be on the way out at this moment)
                Slumber.later(() -> {
                    if (SleepManager.isAsleep(one) && WakingWorld.is(one.getWorld())) {
                        SleepManager.wake(one, SleepManager.Wake.SELF, 0.0F, null);
                    }
                });
            }
        }
        m.guests.clear();
    }

    // ------------------------------------------------------------------------------------------------ while it lasts

    static void tick(Morning m, MinecraftServer server) {
        for (Guest g : List.copyOf(m.guests)) {
            ServerPlayerEntity one = server.getPlayerManager().getPlayer(g.id);
            if (one == null || !SleepManager.isAsleep(one) || !WakingWorld.is(one.getWorld())) {
                m.guests.remove(g);
                if (g.other != null) {
                    g.other.apart();
                }
                continue;
            }
            if (one.getY() < one.getWorld().getBottomY() - 8) {
                leaves(m, one);
                continue;
            }
            m.rim(one);
            if (m.ticks % 20 == 0) {
                m.time(one);
            }
            if (m.ticks % 40 == 9) {
                WakingNet.morning(one, m);
            }
            g.still = one.getPos().subtract(g.stood).multiply(1.0, 0.0, 1.0).lengthSquared() < 4.0E-4 ? g.still + 1 : 0;
            g.stood = one.getPos();
            Noticing.tick(m, one, g.still, g.gaze);
        }
    }

    // ------------------------------------------------------------------------------------------------ the other of the two

    private static WakingDoubleEntity second(Morning m, ServerPlayerEntity guest, ServerWorld into, Vec3d at) {
        WakingDoubleEntity he = WakingDoubleEntity.of(guest, into, new Second(m, guest.getUuid()));
        he.setCustomName(Text.literal(Oddities.swapped(guest.getGameProfile().getName(), new java.util.Random(guest.getUuid().getLeastSignificantBits()))));
        he.alive();
        he.goesIndoors();
        he.at(at, into.random.nextFloat() * 360.0F, 0.0F);
        into.spawnEntity(he);
        return he;
    }

    /** He goes where one goes, as a friend does. He stops when one stops, crouches when one has crouched, and is late with all of it. */
    private static final class Second implements WakingDoubleEntity.Mind {
        private static final int LATE = 11;
        private final Morning m;
        private final UUID guest;
        private final ArrayDeque<Vec3d> eyes = new ArrayDeque<>();
        private final ArrayDeque<Boolean> low = new ArrayDeque<>();
        private int age, undone, rests = Guest.quiet;

        Second(Morning m, UUID guest) {
            this.m = m;
            this.guest = guest;
        }

        @Override
        public void tick(WakingDoubleEntity self, ServerWorld world) {
            this.age++;
            ServerPlayerEntity host = world.getServer().getPlayerManager().getPlayer(this.m.owner);
            if (host == null || host.getWorld() != world || this.m.state != Morning.RISEN || self.getY() < world.getBottomY()) {
                self.apart();
                return;
            }
            self.fallDistance = 0.0F;
            this.eyes.add(host.getEyePos());
            this.low.add(host.isSneaking());
            while (this.eyes.size() > LATE) {
                this.eyes.poll();
                self.crouch(this.low.poll());
            }
            double far = self.distanceTo(host);
            if (far > 4.5 && this.age % 12 == 0) {
                self.getNavigation().startMovingTo(host, far > 9.0 ? 0.95 : 0.75);
            } else if (far < 3.0) {
                self.getNavigation().stop();
            }
            if (self.getNavigation().isIdle()) {
                self.face(this.eyes.peek(), 9.0F);
                self.setBodyYaw(self.getYaw());
            }
            this.undo(self, world, host);
        }

        @Override
        public String toString() {
            return "age " + this.age + ", keeps quiet for " + this.rests + ", has undone " + this.undone;
        }

        /** What one has found he takes back, when one does not see him do it. */
        private void undo(WakingDoubleEntity self, ServerWorld world, ServerPlayerEntity host) {
            if (--this.rests > 0 || this.undone >= UNDOES || Noticing.inSight(host, self.getBoundingBox())) {
                return;
            }
            Odd found = null;
            boolean left = false;
            for (Odd o : this.m.odd) {
                found = o.seen && o.what.how == Oddity.How.LOOK ? o : found;
                left |= !o.seen;
            }
            // (the last of them is not taken back: then one is on one's way out)
            if (found == null || !left) {
                this.rests = 40;
                return;
            }
            found.seen = false;
            found.gaze = 0.0F;
            for (Guest g : this.m.guests) {
                g.gaze.remove(found);
            }
            this.undone++;
            this.rests = Guest.quiet;
            self.swing();
            world.playSound(null, self.getX(), self.getY() + 1.0, self.getZ(), WakingThings.UNSEW, SoundCategory.NEUTRAL, 0.9F, 1.0F);
            WakingNet.morning(host, this.m);
        }

        @Override
        public boolean strikes(WakingDoubleEntity self, DamageSource source, float amount) {
            if (source.getAttacker() instanceof ServerPlayerEntity by) {
                found(this.m, this.guest, self, by);
            }
            return false;
        }
    }

    /** It was not the friend. What he was sewn of comes undone, and with it one of the things that were wrong. */
    private static void found(Morning m, UUID guest, WakingDoubleEntity he, ServerPlayerEntity by) {
        Guest g = m.guest(guest);
        if (g != null) {
            g.other = null;
        }
        he.apart();
        for (UUID id : new UUID[]{m.owner, guest}) {
            Dreamer d = DreamerState.peek(by.getServer(), id);
            if (d != null) {
                WakingBook.mark(d, "not_the_one");
            }
        }
        for (Odd o : m.odd) {
            if (!o.seen) {
                m.notice(o, by);
                return;
            }
        }
    }
}
