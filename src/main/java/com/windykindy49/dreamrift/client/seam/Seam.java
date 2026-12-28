package com.windykindy49.dreamrift.client.seam;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.client.ClientDream;
import com.windykindy49.dreamrift.client.sound.Hearing;
import com.windykindy49.dreamrift.core.Passage;
import com.windykindy49.dreamrift.waking.client.Blink;
import com.windykindy49.dreamrift.waking.client.HeldFrame;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.DownloadingTerrainScreen;
import net.minecraft.client.gui.screen.ProgressScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * There is no seam between waking and sleep. No screen says that a world is being loaded: what was before one's eyes stays there until the other world is ready.
 * One lies in bed and the lids grow heavy; they fall shut in the one room and open in the other, and it is the same room, seen from the same pillow. One wakes,
 * and the dream hangs before the true room a while yet and pales; or one falls out of it, and lands in bed.
 */
public final class Seam {
    private static final MinecraftClient CLIENT = MinecraftClient.getInstance();

    /** Nothing goes on; the lids are heavy; one is between the worlds; one comes to. */
    private enum Stage {
        NONE, HEAVY, UNDER, COMING
    }

    private static Stage stage = Stage.NONE;
    private static Passage way = Passage.ASLEEP;
    private static int ticks, heavyFor, there;
    private static float lids, lidsBefore, tint, tintBefore, up = 1.0F, upBefore = 1.0F, over, overBefore, sink, sinkBefore;
    private static int colour;
    /** Where the eye is while one lies, or null. */
    private static Vec3d pillow;
    /** The world this passage began in; and for how long one has been standing somewhere else than by that pillow. */
    private static RegistryKey<World> from;
    private static int astray;
    /** A false morning has been seen through: the picture comes apart by itself, and nothing else is to be seen of the change. */
    private static boolean sewn, keys, lay;
    /** One is lying down on the ground, where there is no bed: the eye goes down to it. */
    private static boolean down;
    /** Sleep has come, and the lids stay shut till the dream is laid out; and for how long they have been waiting for it. */
    private static boolean sure;
    private static int sureFor;
    /** How far the hearing has sunk. It goes down once, while the lids still rise and fall, and comes up as they open. */
    private static float deaf;
    private static boolean crossing;

    private Seam() {
    }

    public static void init() {
        ClientPlayNetworking.registerGlobalReceiver(Passage.PACKET, (client, handler, buf, sender) -> {
            Passage p = Passage.values()[MathHelper.clamp(buf.readByte(), 0, Passage.values().length - 1)];
            int n = buf.readVarInt();
            Vec3d at = buf.readBoolean() ? new Vec3d(buf.readDouble(), buf.readDouble(), buf.readDouble()) : null;
            client.execute(() -> begin(p, at, n));
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(Seam::drop));
        ClientTickEvents.END_CLIENT_TICK.register(Seam::tick);
        HudRenderCallback.EVENT.register((context, delta) -> {
            if (!loading(CLIENT.currentScreen)) {
                draw(context, delta);
            }
        });
        // (the lids fall over the button that gets one out of bed too)
        net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof net.minecraft.client.gui.screen.SleepingChatScreen) {
                net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.afterRender(screen).register((s, context, x, y, delta) -> lids(context, CLIENT.getTickDelta()));
            }
        });
    }

    private static void drop() {
        stage = Stage.NONE;
        lids = lidsBefore = tint = tintBefore = over = overBefore = sink = sinkBefore = 0.0F;
        down = sure = false;
        up = upBefore = 1.0F;
        pillow = null;
        keys = false;
        deaf = 0.0F;
        Hearing.sink(0.0F);
    }

    /** Whether something is still to be seen of a passage, so that whatever has to be read waits for it. */
    public static boolean busy() {
        return stage == Stage.UNDER || stage == Stage.COMING && ticks < 20 || HeldFrame.holding();
    }

    /** One lies in bed and is about to sleep: the game's own dusk does not fall over the picture then. */
    public static boolean heavy() {
        return stage == Stage.HEAVY;
    }

    /** The eye is on the pillow, or on its way up from it: there are no hands before it. */
    public static boolean lying() {
        return stage != Stage.NONE && stage != Stage.HEAVY && pillow != null && up < 0.9F || sink > 0.3F;
    }

    public static boolean loading(Screen screen) {
        return screen instanceof DownloadingTerrainScreen || screen instanceof ProgressScreen;
    }

    private static final List<BooleanSupplier> OTHERS = new ArrayList<>();

    /** Something covers its passages in a way of its own: for as long as it does no picture is held here. */
    public static void covers(BooleanSupplier now) {
        OTHERS.add(now);
    }

    private static boolean covered() {
        for (BooleanSupplier other : OTHERS) {
            if (other.getAsBoolean()) {
                return true;
            }
        }
        return false;
    }

    /** Whether this part of the world has been drawn up. (The game keeps as much as lies within sight, and asked for what lies beyond that it answers for some other part.) */
    private static boolean drawn(BlockPos at) {
        Vec3d eye = CLIENT.gameRenderer.getCamera().getPos();
        int far = CLIENT.options.getClampedViewDistance() * 16;
        return Math.abs(at.getX() - eye.x) < far && Math.abs(at.getZ() - eye.z) < far && CLIENT.worldRenderer.isRenderingReady(at);
    }

    private static boolean ours(RegistryKey<World> world) {
        return world.getValue().getNamespace().equals(Dreamrift.ID);
    }

    /** Whether the game is on its way from one world into another, and one of the two is of the mod. */
    public static boolean crossing() {
        return crossing;
    }

    /** Whether what sounds is to be heard a while yet when the world is changed now: with the lids shut, or behind the crack of a rift. (Whoever falls or is struck is torn out of it.) */
    public static boolean carries() {
        if (com.windykindy49.dreamrift.hotel.own.client.Beyond.passing()) {
            return true;                                                     // (through a door one hears what one has heard)
        }
        return crossing && (stage == Stage.UNDER && !sewn && (way == Passage.ASLEEP || way == Passage.AWAKE) || stage == Stage.NONE && ClientDream.fold > 0);
    }

    /** The game is told to go to another world. */
    public static void leaving(RegistryKey<World> to) {
        crossing = CLIENT.world != null && CLIENT.world.getRegistryKey() != to && (ours(to) || ours(CLIENT.world.getRegistryKey()));
        if (CLIENT.world != null && CLIENT.player != null && !HeldFrame.holding() && !covered() && CLIENT.world.getRegistryKey() != to && (ours(to) || ours(CLIENT.world.getRegistryKey()))) {
            HeldFrame.take(false, true);
        }
    }

    /** One is set down elsewhere in the same world: if that is so far off that nothing of it is there yet, it is as if it were another. */
    public static void moved(double x, double y, double z) {
        ClientPlayerEntity p = CLIENT.player;
        if (CLIENT.world != null && p != null && !HeldFrame.holding() && !covered() && ours(CLIENT.world.getRegistryKey()) && p.squaredDistanceTo(x, y, z) > 40.0 * 40.0 && !loading(CLIENT.currentScreen)
            && !drawn(BlockPos.ofFloored(x, y, z))) {
            HeldFrame.take(false, true);
        }
    }

    public static void begin(Passage p, Vec3d at, int n) {
        if (p == Passage.DROWSY && n < 0) {
            if (stage != Stage.HEAVY && stage != Stage.UNDER) {
                // (by a draught, or by sand thrown into one's eyes: they fall shut where one stands)
                stage = Stage.HEAVY;
                way = p;
                ticks = 0;
                heavyFor = 1;
                down = false;
                pillow = null;
            }
            sure = stage == Stage.HEAVY;
            sureFor = 0;
            return;
        }
        ticks = 0;
        way = p;
        sure = false;
        if (p == Passage.DROWSY && n == 0) {
            // sleep has not come after all
            if (stage == Stage.HEAVY) {
                stage = Stage.COMING;
                pillow = null;
            }
            return;
        }
        if (p == Passage.DROWSY) {
            stage = Stage.HEAVY;
            heavyFor = Math.max(1, n);
            lay = false;
            down = at != null;
            pillow = null;
            return;
        }
        sewn = HeldFrame.sewn();
        if (!sewn) {
            // (behind lids that are shut any picture will do; and what something covers just now is not to be uncovered for the last of them)
            HeldFrame.take(false, lids < 0.99F && !covered());
        }
        ClientDream.fade = 0;
        ClientDream.fold = 0;
        if (p == Passage.FALL && !sewn) {
            HeldFrame.nearer(0.016F);
        }
        stage = Stage.UNDER;
        sink = sinkBefore = 0.0F;
        from = CLIENT.world == null ? null : CLIENT.world.getRegistryKey();
        astray = 0;
        pillow = at;
        up = upBefore = at == null ? 1.0F : 0.0F;
        over = overBefore = 0.0F;
        colour = p == Passage.AWAKE ? 0xFFF1C9 : p == Passage.START ? 0x7A0F14 : 0x05030C;
    }

    private static float smooth(float x) {
        x = MathHelper.clamp(x, 0.0F, 1.0F);
        return x * x * (3.0F - 2.0F * x);
    }

    private static float to(float now, float want, float by) {
        return now < want ? Math.min(want, now + by) : Math.max(want, now - by);
    }

    /** How far the lids are shut when one has lain for this part of the time: they fall, and are lifted again, twice; then they stay down. */
    private static float falling(float u) {
        float a = bump((u - 0.30F) / 0.13F) * 0.42F, b = bump((u - 0.57F) / 0.13F) * 0.80F, c = smooth((u - 0.76F) / 0.20F);
        return Math.max(Math.max(a, b), c) * 0.94F + 0.06F * smooth(u * 1.6F);
    }

    private static float bump(float x) {
        return Math.abs(x) >= 1.0F ? 0.0F : smooth(1.0F - Math.abs(x));
    }

    /** How far they are shut so long after they have begun to open: a little, down again, and then all the way. */
    private static float opening(float t, float whole) {
        float u = t / whole;
        return u < 0.22F ? MathHelper.lerp(smooth(u / 0.22F), 1.0F, 0.66F) : u < 0.42F ? MathHelper.lerp(smooth((u - 0.22F) / 0.20F), 0.66F, 0.90F) : MathHelper.lerp(smooth((u - 0.42F) / 0.58F), 0.90F, 0.0F);
    }

    /** Whether the other world is there to be seen: not only the ground one stands on, but, if that does not take long, what is about it. Asked once a tick. */
    public static boolean ready() {
        if (CLIENT.world == null || CLIENT.player == null || loading(CLIENT.currentScreen)) {
            there = 0;
            return false;
        }
        BlockPos at = CLIENT.player.getBlockPos();
        if (!drawn(at)) {
            there = 0;
            return false;
        }
        there++;
        // (whoever is being struck does not wait for the view)
        int most = stage == Stage.UNDER && way == Passage.START ? 0 : 12;
        double turn = Math.toRadians(CLIENT.gameRenderer.getCamera().getYaw()), lx = -Math.sin(turn), lz = Math.cos(turn);
        for (int dx = -1; dx <= 1 && there <= most; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                // (what is behind one is not laid out before one turns round)
                if (dx * lx + dz * lz > 0.5 && !drawn(at.add(dx * 16, 0, dz * 16))) {
                    return false;
                }
            }
        }
        return true;
    }

    private static void tick(MinecraftClient client) {
        lidsBefore = lids;
        tintBefore = tint;
        upBefore = up;
        overBefore = over;
        sinkBefore = sink;
        boolean held = HeldFrame.holding();
        crossing &= loading(client.currentScreen);
        // (a dream that hangs before the true room a while yet is heard a while yet too, as from under a pillow)
        Hearing.carries(held || stage == Stage.UNDER || stage == Stage.COMING && way == Passage.AWAKE && ticks < 44);
        if (held) {
            // (what is pressed is not to walk one off an edge that is not to be seen yet)
            KeyBinding.unpressAll();
            keys = true;
        } else if (keys) {
            keys = false;
            if (client.currentScreen == null && client.isWindowFocused()) {
                KeyBinding.updatePressedStates();
            }
        }
        if (stage == Stage.NONE) {
            // (through a rift one hears no more than one sees; nor while one's eyes close for a moment in a false morning)
            Hearing.sink(deaf = 0.9F * Math.max(folded(0.0F), com.windykindy49.dreamrift.waking.client.Blink.closed()));
            return;
        }
        ticks++;
        switch (stage) {
            case HEAVY -> {
                // (whoever was woken roughly and lies down again at once takes none of that along)
                tint = to(tint, 0.0F, 0.06F);
                over = to(over, 0.0F, 0.2F);
                if (sure) {
                    lids = to(lids, 1.0F, 0.2F);
                    if (++sureFor > 300) {
                        // no word of a dream for a quarter of a minute: something has gone wrong with it
                        sure = false;
                        stage = Stage.COMING;
                        way = Passage.DROWSY;
                        ticks = 0;
                        pillow = null;
                        up = upBefore = 1.0F;
                    }
                    break;
                }
                boolean lies = client.player != null && (client.player.isSleeping() || down && client.player.isUsingItem() || client.player.getVehicle() instanceof com.windykindy49.dreamrift.quiet.entity.SeatEntity);
                sink = down ? to(sink, 1.0F, 2.4F / heavyFor) : 0.0F;
                lay |= lies;
                // (that one lies is told a moment after; and once the lids are down they stay so while the dream is being laid out)
                if (!lies && (lay || ticks > 30) && ticks < heavyFor - 1 || ticks > heavyFor + 160) {
                    // got up again, or sleep did not come
                    stage = Stage.COMING;
                    way = Passage.DROWSY;
                    ticks = 0;
                    pillow = null;
                    up = upBefore = 1.0F;
                } else {
                    lids = falling(ticks / (float)heavyFor);
                    if (lies && ticks > heavyFor * 0.36F && ticks % 2 == 0) {
                        // when the lids lift again there is already something in the room that was not there
                        Vec3d eye = client.gameRenderer.getCamera().getPos();
                        double turn = Math.toRadians(client.gameRenderer.getCamera().getYaw()), away = 1.6 + client.world.random.nextDouble() * 3.4, side = (client.world.random.nextDouble() - 0.5) * away * 1.1;
                        client.world.addParticle(com.windykindy49.dreamrift.registry.ModParticles.DREAM_DUST, eye.x - Math.sin(turn) * away + Math.cos(turn) * side, eye.y - 0.5 + client.world.random.nextDouble() * 1.5,
                            eye.z + Math.cos(turn) * away + Math.sin(turn) * side, 0.0, 0.012, 0.0);
                    }
                }
            }
            case UNDER -> between(held);
            case COMING -> comingTo(client);
            default -> {
            }
        }
        if (stage != Stage.NONE) {
            Hearing.sink(deaf = hears());
        }
    }

    private static float hears() {
        if (sewn && stage != Stage.HEAVY) {
            return 0.0F;
        }
        return switch (stage) {
            case HEAVY -> sure ? to(deaf, 1.0F, 0.12F) : Math.max(deaf, smooth((ticks / (float)heavyFor - 0.12F) / 0.82F));
            case UNDER -> way == Passage.START || way == Passage.FALL ? to(deaf, 0.0F, 0.25F) : to(deaf, 1.0F, way == Passage.AWAKE ? 0.11F : 0.2F);
            case COMING -> switch (way) {
                case ASLEEP -> Math.min(deaf, 1.0F - smooth(ticks / 46.0F));
                case AWAKE -> Math.min(deaf, 1.0F - smooth(ticks / 34.0F));
                case DROWSY -> to(deaf, 0.0F, 0.08F);
                // (one's head has struck the pillow)
                case FALL -> 0.75F * (1.0F - smooth(ticks / 14.0F));
                case START -> 0.0F;
            };
            default -> 0.0F;
        };
    }

    /** Whether one has been taken on at once, away from where one was to come to. For as long as the eye is kept on that pillow nothing is laid out about where one stands, and the lids would wait for it in vain. */
    private static boolean taken() {
        ClientPlayerEntity p = CLIENT.player;
        boolean arrived = p != null && CLIENT.world != null && (CLIENT.world.getRegistryKey() != from || ticks > 100);
        astray = arrived && p.getEyePos().squaredDistanceTo(pillow) > 5.0 * 5.0 ? astray + 1 : 0;
        return astray > 4;
    }

    private static void between(boolean held) {
        if (held && pillow != null && taken()) {
            pillow = null;
            up = upBefore = 1.0F;
        }
        if (sewn) {
            lids = tint = 0.0F;
        } else {
            switch (way) {
                case AWAKE -> {
                    tint = smooth(ticks / 11.0F) * 0.94F;
                    lids = ticks > 7 ? to(lids, 1.0F, 0.2F) : to(lids, 0.0F, 0.25F);
                }
                case START -> {
                    lids = to(lids, 1.0F, 0.5F);
                    tint = 0.6F;
                }
                case FALL -> tint = to(tint, 0.35F, 0.12F);
                default -> lids = to(lids, 1.0F, 0.3F);
            }
        }
        int least = way == Passage.AWAKE ? 14 : way == Passage.ASLEEP ? 9 : 3;
        if (held || ticks < least && !sewn) {
            return;
        }
        // the other world is there
        stage = Stage.COMING;
        ticks = 0;
        ClientPlayerEntity p = CLIENT.player;
        if (pillow != null && (p == null || p.getEyePos().squaredDistanceTo(pillow) > 5.0 * 5.0)) {
            // one was taken farther at once: there is no pillow to rise from
            pillow = null;
            up = upBefore = 1.0F;
        }
        if (sewn) {
            return;
        }
        if (way == Passage.AWAKE) {
            HeldFrame.linger(0.55F, 86.0F);
        } else {
            HeldFrame.drop();
        }
        if (way == Passage.FALL) {
            tint = tintBefore = 0.92F;
            lids = lidsBefore = 0.0F;
            over = overBefore = 1.45F;
        }
    }

    private static void comingTo(MinecraftClient client) {
        int lie = 0, rise = 1;
        if (sewn) {
            lie = 74;
            rise = 30;
        } else {
            switch (way) {
                case DROWSY -> {
                    lids = to(lids, 0.0F, 0.16F);
                    sink = to(sink, 0.0F, 0.09F);
                    tint = 0.0F;
                }
                case ASLEEP -> {
                    lids = opening(ticks, pillow == null ? 24.0F : 34.0F);
                    tint = to(tint, 0.0F, 0.06F);
                    lie = 44;
                    rise = 36;
                }
                case AWAKE -> {
                    lids = opening(ticks, 30.0F);
                    tint = 0.94F * (1.0F - smooth(ticks / 34.0F));
                    lie = 46;
                    rise = 32;
                }
                case START -> {
                    lids = to(lids, 0.0F, 0.3F);
                    tint = 0.6F * (1.0F - smooth(ticks / 18.0F));
                    lie = 4;
                    rise = 12;
                }
                case FALL -> {
                    tint = 0.92F * (1.0F - smooth(ticks / 9.0F));
                    // down on the mattress, and a little up again
                    float f = ticks / 6.0F;
                    over = f < 1.0F ? 1.45F * (1.0F - f * f) : f < 2.2F ? 0.16F * MathHelper.sin((f - 1.0F) / 1.2F * 3.1416F) : 0.0F;
                    lie = 24;
                    rise = 24;
                }
            }
        }
        if (way != Passage.FALL) {
            over = to(over, 0.0F, 0.2F);
        }
        if (pillow != null) {
            ClientPlayerEntity p = client.player;
            // whoever wants to be up is up sooner
            boolean hurry = p != null && client.currentScreen == null && (p.input.movementForward != 0.0F || p.input.movementSideways != 0.0F || p.input.jumping || p.hurtTime > 0);
            up = Math.min(1.0F, up + (hurry ? Math.max(0.09F, 1.0F / rise) : ticks > lie ? 1.0F / rise : 0.0F));
        }
        if (sink <= 0.0F && sinkBefore <= 0.0F && up >= 1.0F && upBefore >= 1.0F && lids <= 0.0F && lidsBefore <= 0.0F && tint <= 0.0F && tintBefore <= 0.0F && over <= 0.0F && overBefore <= 0.0F) {
            drop();
        }
    }

    /** Where the eye of the one who plays is, while that is not where it stands: on the pillow, over it, or on the way up. Null when it is. */
    public static Vec3d eye(Vec3d stands, float delta) {
        if (stage == Stage.NONE) {
            return null;
        }
        float low = MathHelper.lerp(delta, sinkBefore, sink);
        if (low > 0.0F && CLIENT.player != null) {
            return stands.add(0.0, -(CLIENT.player.getStandingEyeHeight() - Passage.LOW) * smooth(low), 0.0);
        }
        if (stage == Stage.HEAVY) {
            return null;
        }
        float above = MathHelper.lerp(delta, overBefore, over);
        if (pillow == null) {
            return above > 0.0F ? stands.add(0.0, above * 0.6, 0.0) : null;
        }
        float u = MathHelper.lerp(delta, upBefore, up);
        if (u >= 1.0F) {
            return null;
        }
        // first one sits up, then one's legs are over the edge
        float high = smooth(Math.min(1.0F, u * 1.45F)), aside = smooth((u - 0.18F) / 0.82F);
        return new Vec3d(MathHelper.lerp(aside, pillow.x, stands.x), MathHelper.lerp(high, pillow.y, stands.y) + above, MathHelper.lerp(aside, pillow.z, stands.z));
    }

    /** Everything that lies over the picture of the world while one goes from one into another. */
    public static void draw(DrawContext context, float delta) {
        HeldFrame.show(context, delta);
        // (over the words in the corner as well, which lie a little nearer than the rest)
        context.draw();
        context.getMatrices().push();
        context.getMatrices().translate(0.0F, 0.0F, 2000.0F);
        float t = MathHelper.lerp(delta, tintBefore, tint);
        if (t > 0.004F) {
            context.fill(0, 0, context.getScaledWindowWidth(), context.getScaledWindowHeight(), (int)(t * 255.0F) << 24 | colour);
        }
        fold(context, delta);
        context.draw();
        context.getMatrices().pop();
        if (!(CLIENT.currentScreen instanceof net.minecraft.client.gui.screen.SleepingChatScreen)) {
            lids(context, delta);
        }
    }

    private static void lids(DrawContext context, float delta) {
        float shut = MathHelper.lerp(delta, lidsBefore, lids);
        if (shut > 0.004F) {
            Blink.lids(context, shut);
        }
    }

    /** How far the sight is folded now, 0 to 1. */
    private static float folded(float delta) {
        if (ClientDream.fold <= 0) {
            return 0.0F;
        }
        float t = 1.0F - (ClientDream.fold - (ClientDream.foldStands() ? 0.0F : delta)) / ClientDream.FOLD;
        return smooth(t < ClientDream.SHUT ? t / ClientDream.SHUT : 1.0F - (t - ClientDream.SHUT) / (1.0F - ClientDream.SHUT));
    }

    /** Through a rift: the sight folds from both sides to a crack of light, stays so until the other side is there, and opens again. */
    private static void fold(DrawContext context, float delta) {
        if (ClientDream.fold <= 0) {
            return;
        }
        int w = context.getScaledWindowWidth(), h = context.getScaledWindowHeight();
        float shut = folded(delta);
        int half = (int)(w / 2.0F * shut);
        if (half <= 0) {
            return;
        }
        context.fill(0, 0, half, h, 0xFF0B0820);
        context.fill(w - half, 0, w, h, 0xFF0B0820);
        int glow = (int)(shut * 150.0F);
        context.fillGradient(half, 0, Math.min(w / 2, half + 10), h, glow << 24 | 0xFFE9B0, glow << 24 | 0xC9B8F4);
        context.fillGradient(Math.max(w / 2, w - half - 10), 0, w - half, h, glow << 24 | 0xC9B8F4, glow << 24 | 0xFFE9B0);
        if (shut > 0.9F) {
            // the crack itself, and its light on what the sight is folded into: it breathes for as long as one is on the way through
            float in = (shut - 0.9F) * 10.0F, breath = 0.5F + 0.5F * MathHelper.sin((ClientDream.folded + delta) * 0.21F);
            int line = (int)(in * (205.0F + 50.0F * breath)), soft = (int)(in * (52.0F + 46.0F * breath)), wide = (int)(w * (0.05F + 0.035F * breath));
            for (int k = 0; k < wide; k += 2) {
                float f = 1.0F - k / (float)wide;
                int a = (int)(soft * f * f);
                if (a > 1) {
                    context.fillGradient(w / 2 + k, 0, w / 2 + k + 2, h, a << 24 | 0xFFDFA6, a << 24 | 0xB9A2F0);
                    context.fillGradient(w / 2 - k - 2, 0, w / 2 - k, h, a << 24 | 0xFFDFA6, a << 24 | 0xB9A2F0);
                }
            }
            context.fillGradient(w / 2 - 1, 0, w / 2 + 1, h, line << 24 | 0xFFF3D6, line << 24 | 0xD9CCFF);
        }
    }

    /** For whoever stages pictures. */
    public static String state() {
        return stage + " " + way + " " + ticks + String.format(java.util.Locale.ROOT, " lids %.2f tint %.2f up %.2f over %.2f deaf %.2f held %s", lids, tint, up, over, deaf, HeldFrame.holding());
    }
}
