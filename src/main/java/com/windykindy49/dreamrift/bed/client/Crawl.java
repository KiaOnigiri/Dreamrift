package com.windykindy49.dreamrift.bed.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.bed.BedNet;
import com.windykindy49.dreamrift.bed.entity.UnderlightEntity;
import com.windykindy49.dreamrift.client.seam.Seam;
import com.windykindy49.dreamrift.core.DreamWorld;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * The way under the bed as it is seen. The edge of the blanket comes down over one's sight as one creeps in; and when one looks out on the
 * other side it is lifted, but now it is an edge as high as a house, and everything beyond it grows and grows till it is as large as it is.
 * Going back one is in the dark of the crack at once, and comes out from under one's own bed, whose blanket is a blanket again.
 */
public final class Crawl {
    private static final Identifier HEM = Dreamrift.id("textures/gui/bed_hem.png"), COATS = Dreamrift.id("textures/gui/bed_coats.png"), PAGE = Dreamrift.id("textures/gui/bed_leaf.png");
    /** What it is that comes over one's sight: 0 the edge of the blanket, 1 coats, 2 a leaf of a book. */
    private static int what;
    private static final int CLOSES = 12, RISES = 54, RISES_HOME = 30;
    /** For how long one goes on lying in the dark, when all that is near is there, for what is far off to be there too. */
    private static final int WAITS = 24;
    /** 0: nothing; 1: the edge comes down; 2: dark, and one waits for the room; 3: the edge goes up. */
    private static int state, at;
    private static boolean arrived;
    /** One is on the way back, and grows. */
    private static boolean home;
    private static int crept, asked, there;

    private Crawl() {
    }

    static void hear(int how, int of) {
        if (how == BedNet.IN || state == 0) {
            what = of;
        }
        if (how == BedNet.IN) {
            if (state == 0 || state == 3) {
                state = 1;
                at = 0;
                home = false;
            }
            arrived = false;
        } else {
            arrived = true;
            // (on the way back nothing comes down first: it is dark in the crack)
            if (state == 0 || how == BedNet.BACK) {
                state = 2;
                at = 0;
                home = how == BedNet.BACK;
            }
        }
    }

    static void forget() {
        state = 0;
        crept = 0;
    }

    static void tick(MinecraftClient client) {
        if (client.player == null || client.world == null) {
            return;
        }
        creep(client);
        if (state == 0) {
            return;
        }
        at++;
        if (state == 1 && at >= CLOSES) {
            state = 2;
            at = 0;
        } else if (state == 2) {
            // (the room is large: whoever has the game draw much, or has a slow machine, is not to lie in the dark till the last corner of it is laid out)
            there = arrived && Seam.ready() ? there + 1 : 0;
            if (at > (home ? 8 : 14) && there > 0 && (there > WAITS || client.worldRenderer.isTerrainRenderComplete()) || at > 160) {
                state = 3;
                at = 0;
            }
        } else if (state == 3 && at >= rises()) {
            state = 0;
        }
    }

    private static int rises() {
        return home ? RISES_HOME : RISES;
    }

    /** One who crouches close before a bed with light under it, and looks to it, creeps in. */
    private static void creep(MinecraftClient client) {
        if (asked > 0) {
            asked--;
        }
        if (!DreamWorld.isDreamWorld(client.world) || !client.player.isSneaking() || state != 0) {
            crept = 0;
            return;
        }
        for (UnderlightEntity e : client.world.getEntitiesByClass(UnderlightEntity.class, client.player.getBoundingBox().expand(2.0), e -> true)) {
            Vec3d to = e.getPos().subtract(client.player.getPos()).multiply(1.0, 0.0, 1.0);
            Vec3d look = Vec3d.fromPolar(0.0F, client.player.getYaw());
            if (to.length() < 1.95 && to.normalize().dotProduct(look) > 0.55 && ++crept >= 9 && asked == 0) {
                asked = 30;
                PacketByteBuf buf = PacketByteBufs.create();
                buf.writeVarInt(e.getId());
                ClientPlayNetworking.send(BedNet.CREEP, buf);
            }
            return;
        }
        crept = 0;
    }

    /** Whether the screen the game shows while it loads a world is to be kept from sight. */
    public static boolean hides() {
        return state != 0;
    }

    public static void dark(DrawContext context) {
        context.fill(0, 0, context.getScaledWindowWidth(), context.getScaledWindowHeight(), what == 2 ? 0xFFF1E6CC : 0xFF05040A);
    }

    /** By how much the sight is widened now: what is seen wide looks small, and grows as this goes to one. On the way back it is the other way about. */
    public static double wide(float delta) {
        if (state == 0 || state == 1) {
            return 1.0;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        // (behind coats one does not grow, and it is a page that is small, not oneself)
        double most = what == 1 ? 0.0 : (home ? -0.28 : 0.42) * client.options.getFovEffectScale().getValue();
        if (state == 2) {
            return 1.0 + most;
        }
        double t = MathHelper.clamp((at + delta) / rises(), 0.0, 1.0);
        double left = 1.0 - t * t * (3.0 - 2.0 * t);
        return 1.0 + most * left;
    }

    static void draw(DrawContext context, float delta) {
        if (state == 0) {
            return;
        }
        // (over what is held and over the words above it, which lie nearer than the rest)
        context.draw();
        context.getMatrices().push();
        context.getMatrices().translate(0.0F, 0.0F, 2000.0F);
        edge(context, delta);
        context.draw();
        context.getMatrices().pop();
    }

    private static void edge(DrawContext context, float delta) {
        int w = context.getScaledWindowWidth(), h = context.getScaledWindowHeight();
        if (state == 2) {
            dark(context);
            return;
        }
        float edge, scale;
        if (state == 1) {
            float t = MathHelper.clamp((at + delta) / CLOSES, 0.0F, 1.0F);
            edge = h * 1.12F * t * t;
            scale = 0.75F;
        } else {
            // seen from beneath the edge is far larger, and goes up slowly, the more slowly the higher
            float t = MathHelper.clamp((at + delta) / rises(), 0.0F, 1.0F);
            float left = 1.0F - t;
            scale = home ? 0.75F : 1.6F;
            edge = (h + 128.0F * scale) * left * left * (1.0F + 0.6F * t);
        }
        float high = 64.0F * scale;
        int top = Math.round(edge - high);
        if (top > 0) {
            context.fill(0, 0, w, top, what == 2 ? 0xFFF1E6CC : 0xFF05040A);
        }
        context.draw();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        context.getMatrices().push();
        context.getMatrices().translate(0.0F, top, 0.0F);
        context.getMatrices().scale(scale, scale, 1.0F);
        for (float x = 0.0F; x * scale < w; x += 256.0F) {
            context.drawTexture(what == 1 ? COATS : what == 2 ? PAGE : HEM, (int)x, 0, 0.0F, 0.0F, 256, 64, 256, 64);
        }
        context.getMatrices().pop();
    }
}
