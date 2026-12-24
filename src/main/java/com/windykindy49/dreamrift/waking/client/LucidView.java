package com.windykindy49.dreamrift.waking.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.waking.Lucid;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** The lucid moment as one sees it: all that moved stands, motes hang where they were, the colours are paler at the rim of one's sight, and what settles a nightmare bears a sign. */
public final class LucidView {
    private static final Identifier SIGNS = Dreamrift.id("textures/misc/waking_signs.png"), RIM = Dreamrift.id("textures/misc/waking_rim.png");
    /** The signs in the order they stand in the picture, four in a row. */
    public static final List<String> ORDER = List.of("eye", "flame", "heart", "back", "fall", "bell", "stand", "sheathe", "still", "shadow", "door", "coat", "return", "knot", "hand", "moon");

    private record Sign(int icon, int whom, Vec3d at) {
    }

    private static Vec3d middle = Vec3d.ZERO;
    private static double reach;
    private static int remains, lasts = 1, own, leftToShow, shownFor;
    private static final List<Sign> MARKS = new ArrayList<>();
    private static float rim, rimBefore;

    private LucidView() {
    }

    static void init() {
        WorldRenderEvents.LAST.register(LucidView::signs);
        HudRenderCallback.EVENT.register(LucidView::hud);
    }

    static void drop() {
        remains = 0;
        MARKS.clear();
        rim = rimBefore = 0.0F;
        shownFor = 0;
    }

    static void receive(MinecraftClient client, ClientPlayNetworkHandler handler, PacketByteBuf buf, PacketSender sender) {
        boolean mine = buf.readBoolean();
        Vec3d at = new Vec3d(buf.readDouble(), buf.readDouble(), buf.readDouble());
        double r = buf.readDouble();
        int t = buf.readVarInt(), left = buf.readVarInt();
        List<Sign> marks = new ArrayList<>();
        for (int n = buf.readVarInt(); n > 0; n--) {
            String icon = buf.readString();
            int whom = buf.readVarInt();
            marks.add(new Sign(Math.max(0, ORDER.indexOf(icon)), whom, new Vec3d(buf.readDouble(), buf.readDouble(), buf.readDouble())));
        }
        client.execute(() -> begin(mine, at, r, t, left, marks));
    }

    private static void begin(boolean mine, Vec3d at, double r, int t, int left, List<Sign> marks) {
        middle = at;
        reach = r;
        remains = t;
        lasts = Math.max(1, t);
        own = mine ? 1 : 0;
        MARKS.clear();
        MARKS.addAll(marks);
        if (mine) {
            WakingClient.left = left;
            leftToShow = left;
            shownFor = 70;
        }
    }

    /** For whoever stages pictures. */
    public static void stage(Vec3d at, int left, List<String> icons, List<Vec3d> where) {
        List<Sign> marks = new ArrayList<>();
        for (int i = 0; i < icons.size(); i++) {
            marks.add(new Sign(Math.max(0, ORDER.indexOf(icons.get(i))), -1, where.get(i)));
        }
        begin(true, at, 48.0, 100, left, marks);
        rim = rimBefore = 1.0F;
    }

    static void tick(MinecraftClient client) {
        rimBefore = rim;
        rim += ((remains > 6 ? 1.0F : 0.0F) - rim) * (remains > 6 ? 0.3F : 0.16F);
        if (remains > 0 && --remains == 0) {
            MARKS.clear();
        }
        if (shownFor > 0) {
            shownFor--;
        }
    }

    public static boolean still() {
        return remains > 0;
    }

    /** Whether this one stands still now, on the screen as on the server. */
    public static boolean holds(Entity e) {
        return remains > 0 && !(e instanceof PlayerEntity) && e.squaredDistanceTo(middle) <= reach * reach && !e.getType().isIn(Lucid.NOT_HELD) && !(e.getControllingPassenger() instanceof PlayerEntity);
    }

    /** For whoever stages pictures: where the signs hang. */
    public static List<Vec3d> marks() {
        MinecraftClient client = MinecraftClient.getInstance();
        return MARKS.stream().map(s -> {
            Entity e = s.whom < 0 || client.world == null ? null : client.world.getEntityById(s.whom);
            return e == null ? s.at : e.getPos().add(0.0, e.getHeight() + 0.7, 0.0);
        }).toList();
    }

    private static void signs(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (MARKS.isEmpty() || client.world == null || context.matrixStack() == null) {
            return;
        }
        Vec3d cam = context.camera().getPos();
        float delta = context.tickDelta();
        float age = lasts - remains + delta, a = MathHelper.clamp(age / 8.0F, 0.0F, 1.0F) * MathHelper.clamp((remains - delta) / 10.0F, 0.0F, 1.0F);
        MatrixStack matrices = context.matrixStack();
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        RenderSystem.setShaderTexture(0, SIGNS);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        // it is seen through walls: one knows it, one does not see it
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        BufferBuilder b = Tessellator.getInstance().getBuffer();
        b.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        for (Sign s : MARKS) {
            Entity e = s.whom < 0 ? null : client.world.getEntityById(s.whom);
            Vec3d at = e == null ? s.at : e.getLerpedPos(1.0F).add(0.0, e.getHeight() + 0.7, 0.0);
            double far = Math.max(1.0, at.distanceTo(cam));
            // no smaller on the screen than one can read
            float size = (float)(0.42 * Math.max(1.0, far / 9.0));
            matrices.push();
            matrices.translate(at.x - cam.x, at.y - cam.y + Math.sin((client.world.getTime() % 1000L + delta) * 0.05) * 0.04, at.z - cam.z);
            matrices.multiply(context.camera().getRotation());
            Matrix4f m = matrices.peek().getPositionMatrix();
            float u = (s.icon % 4) / 4.0F, v = (s.icon / 4) / 4.0F, k = 1.0F / 4.0F;
            b.vertex(m, size, size, 0.0F).texture(u, v).color(1.0F, 1.0F, 1.0F, a).next();
            b.vertex(m, size, -size, 0.0F).texture(u, v + k).color(1.0F, 1.0F, 1.0F, a).next();
            b.vertex(m, -size, -size, 0.0F).texture(u + k, v + k).color(1.0F, 1.0F, 1.0F, a).next();
            b.vertex(m, -size, size, 0.0F).texture(u + k, v).color(1.0F, 1.0F, 1.0F, a).next();
            matrices.pop();
        }
        BufferRenderer.drawWithGlobalProgram(b.end());
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    private static void hud(DrawContext context, float delta) {
        MinecraftClient client = MinecraftClient.getInstance();
        int w = context.getScaledWindowWidth(), h = context.getScaledWindowHeight();
        float r = MathHelper.lerp(delta, rimBefore, rim);
        if (r > 0.01F && WakingOptions.pale()) {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            context.setShaderColor(1.0F, 1.0F, 1.0F, r * 0.85F);
            context.drawTexture(RIM, 0, 0, 0.0F, 0.0F, w, h, w, h);
            context.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
        if (shownFor > 0 && !client.options.hudHidden) {
            // so many stitches as there are moments left tonight, under the middle of the sight, and one that comes undone
            float a = MathHelper.clamp(shownFor / 14.0F, 0.0F, 1.0F);
            int n = leftToShow + 1, x = w / 2 - n * 9 / 2, y = h / 2 + 16;
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            for (int i = 0; i < n; i++) {
                boolean spent = i == leftToShow;
                float gone = spent ? MathHelper.clamp((70 - shownFor + delta) / 22.0F, 0.0F, 1.0F) : 0.0F;
                context.setShaderColor(1.0F, 1.0F, 1.0F, a * (1.0F - gone));
                context.drawTexture(SIGNS, x + i * 9, y + Math.round(gone * 7.0F), 9, 9, 128.0F * 0.75F, 128.0F * 0.75F, 32, 32, 128, 128);
            }
            context.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }
}
