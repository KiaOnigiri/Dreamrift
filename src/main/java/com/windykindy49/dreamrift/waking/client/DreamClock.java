package com.windykindy49.dreamrift.waking.client;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.item.ClampedModelPredicateProvider;
import net.minecraft.client.item.ModelPredicateProvider;
import net.minecraft.client.item.ModelPredicateProviderRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.MathHelper;

/**
 * Clocks in a dream. While one looks at one it goes as a clock goes; look away and back, and it is quite another time. In a false morning one clock may
 * go backwards, and fast, which is another matter. Awake every clock tells what the game tells.
 */
public final class DreamClock {
    private static final class Dial {
        float time;
        int away, looked, turns;
        boolean at;
    }

    private static final Map<Integer, Dial> DIALS = new HashMap<>();
    private static final Random RANDOM = new Random();
    /** The clock in one's hand has no number of its own. */
    private static final int HELD = -1;

    private DreamClock() {
    }

    static void init() {
        Identifier time = new Identifier("time");
        ModelPredicateProvider usual = ModelPredicateProviderRegistry.get(Items.CLOCK, time);
        ModelPredicateProviderRegistry.register(Items.CLOCK, time, (ClampedModelPredicateProvider)(stack, world, entity, seed) -> {
            Entity holder = entity != null ? entity : stack.getHolder();
            Float own = holder == null ? null : told(holder);
            return own != null ? own : usual == null ? 0.0F : usual.call(stack, world, entity, seed);
        });
    }

    /** What a clock on this holder shows in a dream; null if it shows the time. */
    private static Float told(Entity holder) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (holder instanceof ItemFrameEntity && WakingClient.isAbout("clock_back", holder)) {
            return MathHelper.floorMod(1.0F - (client.world.getTime() % 400L + client.getTickDelta()) / 400.0F, 1.0F);
        }
        if (!WakingClient.dreamt() || !(holder instanceof ItemFrameEntity) && holder != client.player) {
            return null;
        }
        Dial d = DIALS.get(holder == client.player ? HELD : holder.getId());
        return d == null || d.turns == 0 && holder.getWorld().getDimension().natural() ? null : d.time;
    }

    private static boolean clock(LivingEntity who) {
        return who.getMainHandStack().isOf(Items.CLOCK) || who.getOffHandStack().isOf(Items.CLOCK);
    }

    static void tick(MinecraftClient client) {
        if (!WakingClient.dreamt()) {
            DIALS.clear();
            return;
        }
        look(HELD, clock(client.player), client);
        int at = client.crosshairTarget instanceof EntityHitResult hit && hit.getEntity() instanceof ItemFrameEntity frame && frame.getHeldItemStack().isOf(Items.CLOCK) ? frame.getId() : 0;
        if (at != 0) {
            look(at, true, client);
        }
        for (Integer id : DIALS.keySet().toArray(new Integer[0])) {
            if (id != HELD && id != at) {
                look(id, false, client);
            }
        }
    }

    private static void look(int id, boolean now, MinecraftClient client) {
        Dial d = DIALS.get(id);
        if (d == null) {
            if (!now) {
                return;
            }
            d = new Dial();
            d.time = client.world.getDimension().natural() ? client.world.getSkyAngle(1.0F) : RANDOM.nextFloat();
            DIALS.put(id, d);
        }
        if (now) {
            if (!d.at && d.away > 14 && d.looked >= 8) {
                d.time = MathHelper.floorMod(d.time + 0.22F + RANDOM.nextFloat() * 0.56F, 1.0F);
                d.turns++;
                d.looked = 0;
            }
            d.away = 0;
            d.looked++;
            // (a day in twenty minutes, as anywhere)
            d.time = MathHelper.floorMod(d.time + 1.0F / 24000.0F, 1.0F);
            if (d.turns > 0 && d.looked == 12) {
                WakingClient.checked("clock");
            }
        } else {
            d.away++;
        }
        d.at = now;
    }

    /** For whoever stages pictures. */
    public static void stage(int frame, float time) {
        Dial d = new Dial();
        d.time = time;
        d.turns = 1;
        DIALS.put(frame, d);
    }
}
