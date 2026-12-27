package com.windykindy49.dreamrift.quiet.client;

import com.windykindy49.dreamrift.client.sound.DreamAir;
import com.windykindy49.dreamrift.client.sound.Place;
import com.windykindy49.dreamrift.quiet.Firm;
import com.windykindy49.dreamrift.quiet.QuietNet;
import com.windykindy49.dreamrift.quiet.QuietThings;
import com.windykindy49.dreamrift.quiet.QuietWorld;
import com.windykindy49.dreamrift.quiet.entity.CockerelEntity;
import com.windykindy49.dreamrift.quiet.entity.MosquitoEntity;
import com.windykindy49.dreamrift.quiet.entity.SeatEntity;
import com.windykindy49.dreamrift.quiet.entity.WardEntity;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;

/**
 * What the game of one who watches knows of the night, and what it shows of it: the clock in the sky, how deep the sleep is that is watched over, where the dark comes up. Nothing of it
 * is written anywhere, and nothing is measured out on the screen: one listens, and looks at the sleeper and at the sky.
 */
public final class QuietClient {
    /** What the clock says, in minutes after ten, now and a tick ago; how much later it gets in a tick; how many hours the night has. */
    static float minutes = -60.0F, minutesBefore = -60.0F, rate;
    static int hours = 8;
    /** How it has ended: 0 not yet, 1 well, 2 they are awake; and how many ticks ago. */
    static int ended, endedFor;
    /** How long ago the clock last struck. */
    static int stroke = 1000;
    /** How deep the sleep is, 0 to 1; and how much whoever sleeps has just started. */
    static float depth = 0.74F, depthBefore = 0.74F, start, startBefore;
    /** How dark it is where they come from. */
    private static float dark;
    private static final List<Vec3d> GATES = new ArrayList<>();
    private static float gatesFrom;
    private static boolean told;
    private static WardEntity ward;
    private static CockerelEntity cock;
    /** How far he has brought on the morning, 0 to 1. */
    static float dawn, dawnBefore;
    private static final Map<Integer, Whine> WHINES = new HashMap<>();
    /** For whoever stages pictures: it is so and so late, and one is there, wherever one is. */
    public static float staged = Float.NaN;

    /** Out there at night: hardly any air, and nothing plays but what plays for whoever sleeps. */
    private static final Place NIGHT = new Place("quiet").air(QuietThings.AIR, 0.42F).quiet().echo(new Place.Echo(0.7F, 0.5F, 0.10F, 0.22F, 0.30F, 0.010F, 1.0F, 0.0F));

    private QuietClient() {
    }

    public static void init() {
        ClientPlayNetworking.registerGlobalReceiver(QuietNet.CLOCK, (client, handler, buf, sender) -> {
            float now = buf.readFloat(), by = buf.readFloat();
            int h = buf.readVarInt(), end = buf.readByte();
            buf.readVarInt();
            buf.readBlockPos();
            byte may = buf.readByte();
            client.execute(() -> {
                clock(now, by, h, end);
                Firm.told = may;
            });
        });
        ClientPlayNetworking.registerGlobalReceiver(QuietNet.STROKE, (client, handler, buf, sender) -> client.execute(() -> stroke = 0));
        ClientPlayNetworking.registerGlobalReceiver(QuietNet.GATES, (client, handler, buf, sender) -> {
            List<Vec3d> at = new ArrayList<>();
            for (int n = buf.readVarInt(); n > 0; n--) {
                at.add(new Vec3d(buf.readDouble(), buf.readDouble(), buf.readDouble()));
            }
            client.execute(() -> gates(at));
        });
        ClientPlayNetworking.registerGlobalReceiver(QuietNet.OVER, (client, handler, buf, sender) -> client.execute(QuietClient::over));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(() -> {
            gone();
            Lullaby.drop();
        }));
        ClientTickEvents.END_CLIENT_TICK.register(QuietClient::tick);
        ClientTickEvents.END_CLIENT_TICK.register(client -> plugged = client.player != null && com.windykindy49.dreamrift.quiet.QuietGear.plugged(client.player));
        net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback.EVENT.register((stack, context, lines) -> com.windykindy49.dreamrift.quiet.QuietGear.tooltip(stack, lines));
        BlockRenderLayerMap.INSTANCE.putBlock(QuietThings.CHAIR, RenderLayer.getCutout());
        // (in one's hand the pillow is a picture, as all things are; where it flies or sticks it is as thick as pillows are)
        net.minecraft.client.item.ModelPredicateProviderRegistry.register(QuietThings.PILLOW, com.windykindy49.dreamrift.Dreamrift.id("soft"), (stack, world, entity, seed) -> stack == QuietRenderers.SOFT ? 1.0F : 0.0F);
        BlockRenderLayerMap.INSTANCE.putBlock(QuietThings.UNFADING, RenderLayer.getCutout());
        BlockRenderLayerMap.INSTANCE.putBlock(QuietThings.EGG, RenderLayer.getCutout());
        DreamAir.GUESTS.add(client -> here(client) ? NIGHT : null);
        Firm.shows = QuietClient::firm;
        LogbookScreen.listen();
        QuietSky.init();
        QuietParticle.init();
        QuietRenderers.init();
        Rings.init();
    }

    private static int struck;

    /** Somebody has struck something there that does not give way: a ring runs over it, and it sounds as if it were wrapped in a blanket. */
    private static void firm(BlockPos at) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null || client.player.age - struck < 7 && client.player.age >= struck || !(client.crosshairTarget instanceof net.minecraft.util.hit.BlockHitResult hit)) {
            return;
        }
        struck = client.player.age;
        Vec3d p = hit.getPos();
        client.world.addParticle(QuietThings.RIPPLE, p.x, p.y, p.z, hit.getSide().getId(), 1.0, 0.0);
        client.world.playSound(p.x, p.y, p.z, QuietThings.FIRM, SoundCategory.BLOCKS, 0.35F, 0.9F + client.world.random.nextFloat() * 0.2F, false);
    }

    private static boolean plugged;

    /** Whether whoever plays here has plugs in their ears. */
    public static boolean plugged() {
        return plugged;
    }

    /** How much of a sound is left to be heard near a heart that sleeps. The heart itself is heard as it is, and so is whatever is said into one's ear. */
    public static float deadened(net.minecraft.client.sound.SoundInstance s) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null || s.isRelative() || s.getId().getPath().startsWith("block.quiet_sleeping_heart")) {
            return 1.0F;
        }
        return com.windykindy49.dreamrift.quiet.block.SleepingHeartBlock.near(client.world, new Vec3d(s.getX(), s.getY(), s.getZ())) || com.windykindy49.dreamrift.quiet.block.SleepingHeartBlock.near(client.world, client.player.getEyePos())
            ? (float)com.windykindy49.dreamrift.quiet.block.SleepingHeartBlock.SOFTENS : 1.0F;
    }

    static boolean here(MinecraftClient client) {
        return client.world != null && QuietWorld.is(client.world);
    }

    private static void clock(float now, float by, int h, int end) {
        if (!told) {
            gone();
            minutes = minutesBefore = now;
            depth = depthBefore = 0.74F;
            told = true;
        } else if (Math.abs(minutes - now) > 1.5F) {
            minutes = minutesBefore = now;
        }
        rate = by;
        hours = h;
        if (end != ended) {
            ended = end;
            endedFor = 0;
        }
    }

    private static void gates(List<Vec3d> at) {
        GATES.clear();
        GATES.addAll(at);
        // (they are told a little before the hour begins, or in the middle of it to whoever has come late)
        float into = MathHelper.floorMod(minutes, 60.0F);
        gatesFrom = into > 30.0F ? minutes - into + 60.0F : minutes - into;
    }

    /** The watch is over for whoever plays here. (What is seen of it stays as it is till the island is out of sight.) */
    private static void over() {
        told = false;
        rate = 0.0F;
        GATES.clear();
    }

    private static void gone() {
        told = false;
        Firm.told = Firm.NOTHING;
        ended = 0;
        endedFor = 0;
        rate = 0.0F;
        stroke = 1000;
        start = startBefore = 0.0F;
        GATES.clear();
        dark = 0.0F;
        ward = null;
        cock = null;
        dawn = dawnBefore = 0.0F;
        WHINES.clear();
    }

    /** For whoever stages pictures. */
    public static void stage(float now, float deep, int end, int since) {
        staged = now;
        minutes = minutesBefore = now;
        depth = depthBefore = deep;
        ended = end;
        endedFor = since;
        told = !Float.isNaN(now);
    }

    static float minutes(float delta) {
        return MathHelper.lerp(delta, minutesBefore, minutes);
    }

    /** By what the sky goes. (Where it strikes seven and it is night still, the morning has thought better of it, and it is as dark as at half past three.) */
    static float late(float delta) {
        float m = minutes(delta);
        return m > 480.5F && ended == 0 ? MathHelper.lerp(MathHelper.clamp((m - 480.5F) / 9.0F, 0.0F, 1.0F), 480.0F, 330.0F) : m;
    }

    /** Whoever is watched over, as far as they are to be seen from here. */
    static WardEntity ward() {
        return ward;
    }

    /** The First Cockerel, if he is there. */
    static CockerelEntity cock() {
        return cock;
    }

    static boolean fights() {
        return cock != null && cock.state() != CockerelEntity.BEATEN;
    }

    static float dawn(float delta) {
        return MathHelper.lerp(delta, dawnBefore, dawn);
    }

    /** By which the light of the world goes: the game's own time for what the clock says. The night over, morning comes quickly; and when somebody lights a lamp it is light at once. */
    private static long time() {
        // (before ten the last of the day goes, and quicker than it does elsewhere)
        float late = late(1.0F), at = MathHelper.lerp(dawn, 16000.0F + late * (late < 0.0F ? 46.0F : 1000.0F / 60.0F), 24300.0F);
        if (ended == 1) {
            float u = MathHelper.clamp(endedFor / 92.0F, 0.0F, 1.0F);
            at = MathHelper.lerp(u * u * (3.0F - 2.0F * u), Math.max(at, 22200.0F), 24700.0F);
        } else if (ended == 2) {
            float u = MathHelper.clamp((endedFor - 6) / 26.0F, 0.0F, 1.0F);
            at = u <= 0.0F ? at : MathHelper.lerp(u, 22600.0F, 26000.0F);
        }
        return (long)at % 24000L;
    }

    // ------------------------------------------------------------------------------------------------ as time goes by

    private static void tick(MinecraftClient client) {
        if (!here(client) || client.player == null) {
            Lullaby.tick(client, false);
            if (client.world != null && !told && ward != null) {
                gone();
            }
            return;
        }
        if (client.player.getVehicle() instanceof SeatEntity seat && seat.age < 4) {
            // (nobody has sat down here: one has been set down, and need not be told how one gets up)
            client.inGameHud.setOverlayMessage(Text.empty(), false);
        }
        if (client.isPaused()) {
            return;
        }
        ClientWorld world = client.world;
        minutesBefore = minutes;
        startBefore = start;
        depthBefore = depth;
        stroke++;
        if (ended != 0) {
            endedFor++;
        } else if (Float.isNaN(staged)) {
            minutes = Math.min(minutes + rate, hours * 60.0F);
        }
        if (ward == null || ward.isRemoved() || ward.getWorld() != world) {
            ward = null;
            if (world.getTime() % 5 == 0) {
                List<WardEntity> all = world.getEntitiesByClass(WardEntity.class, client.player.getBoundingBox().expand(64.0), e -> true);
                ward = all.isEmpty() ? null : all.get(0);
            }
        }
        if (ward != null && Float.isNaN(staged)) {
            float is = ward.depth(), fell = depth - is;
            if (fell > 0.012F) {
                start = Math.min(1.0F, start + fell * 5.0F);
            }
            depth += (is - depth) * 0.14F;
        }
        if (cock == null || cock.isRemoved() || cock.getWorld() != world) {
            cock = null;
            if (world.getTime() % 5 == 1) {
                List<CockerelEntity> all = world.getEntitiesByClass(CockerelEntity.class, client.player.getBoundingBox().expand(110.0), e -> true);
                cock = all.isEmpty() ? null : all.get(0);
            }
        }
        // (with every crow it is lighter, and when the sun is out of him it is day)
        dawnBefore = dawn;
        float light = cock == null ? ended == 1 ? dawn : 0.0F : cock.state() == CockerelEntity.BEATEN ? MathHelper.clamp((cock.since - CockerelEntity.SUN) / 66.0F, 0.28F * cock.crowed(), 1.0F)
            : 0.05F + 0.28F * cock.crowed() + (cock.state() == CockerelEntity.CROWS && cock.since > 20 ? 0.14F : 0.0F);
        dawn = MathHelper.stepTowards(dawn, light, cock != null && cock.state() == CockerelEntity.CROWS ? 0.03F : 0.012F);
        BothHands.tick(client);
        start *= 0.94F;
        // (the light of the island goes by the clock over it)
        world.setTimeOfDay(-Math.max(1L, time()));
        if (told) {
            gates(world, client.player.getEyePos());
        }
        if (ward != null) {
            Sleep.tick(world, ward, ended);
        }
        whines(client, world);
        Lullaby.tick(client, told);
    }

    /** Where they come from it grows dark, and the dark stands up from the ground like mist. */
    private static void gates(ClientWorld world, Vec3d eye) {
        float into = minutes - gatesFrom;
        boolean open = ended == 0 && !GATES.isEmpty() && into > -14.0F && into < 32.0F;
        dark = MathHelper.stepTowards(dark, open ? 1.0F : 0.0F, 0.012F);
        if (dark <= 0.02F) {
            return;
        }
        Random r = world.random;
        for (Vec3d g : GATES) {
            if (g.squaredDistanceTo(eye) > 60.0 * 60.0) {
                continue;
            }
            float many = dark * 4.2F;
            for (int n = (int)many + (r.nextFloat() < many % 1.0F ? 1 : 0); n > 0; n--) {
                double a = r.nextDouble() * Math.PI * 2.0, far = Math.sqrt(r.nextDouble()) * 1.45 * dark;
                world.addParticle(QuietThings.MIST, g.x + Math.cos(a) * far, g.y + 0.05 + r.nextDouble() * 0.4, g.z + Math.sin(a) * far, -Math.sin(a) * 0.012, 0.022 + r.nextDouble() * 0.05 * dark, Math.cos(a) * 0.012);
            }
        }
    }

    /** Every mosquito rings by itself, and one can tell from which side. */
    private static void whines(MinecraftClient client, ClientWorld world) {
        WHINES.values().removeIf(Whine::isDone);
        if (world.getTime() % 4 != 0) {
            return;
        }
        for (MosquitoEntity e : world.getEntitiesByClass(MosquitoEntity.class, new Box(client.player.getBlockPos()).expand(34.0), e -> e.isAlive())) {
            if (!WHINES.containsKey(e.getId()) && WHINES.size() < 6) {
                Whine w = new Whine(e);
                WHINES.put(e.getId(), w);
                client.getSoundManager().play(w);
            }
        }
    }

    /** Something is heard there, by this game alone. */
    static void sound(ClientWorld world, Vec3d at, SoundEvent what, SoundCategory of, float volume, float pitch) {
        world.playSound(at.x, at.y, at.z, what, of, volume, pitch, false);
    }

    static BlockPos at(Vec3d p) {
        return BlockPos.ofFloored(p);
    }
}
