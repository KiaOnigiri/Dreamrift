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
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector4f;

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
    /** The world the moment is of. */
    private static net.minecraft.registry.RegistryKey<net.minecraft.world.World> where;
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
        SEEN.clear();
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
        MinecraftClient client = MinecraftClient.getInstance();
        where = client.world == null ? null : client.world.getRegistryKey();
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
        if (remains > 0 && (client.world == null || client.world.getRegistryKey() != where)) {
            // it was a moment of the dream one has left
            drop();
        }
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

    /** Where a sign is on the screen: from 0 to 1 across and down; and whether one looks at the spot, or it lies aside and is shown at the rim of one's sight. */
    private record Seen(int icon, float x, float y, boolean before) {
    }

    private static final List<Seen> SEEN = new ArrayList<>();
    /** How near the rim of the screen a sign comes that hangs beyond it, as a part of the half of it. */
    private static final float EDGE = 0.86F;

    /**
     * Finds where the signs are on the screen. They are not drawn in the world but over it, with what one has in one's pockets: a nightmare takes the colour out of
     * everything it is made of, and a sign is not of its making. One sees them through walls, for one knows it and does not see it.
     */
    private static void signs(WorldRenderContext context) {
        SEEN.clear();
        MinecraftClient client = MinecraftClient.getInstance();
        if (MARKS.isEmpty() || client.world == null || context.matrixStack() == null) {
            return;
        }
        Vec3d cam = context.camera().getPos();
        Matrix4f turn = context.matrixStack().peek().getPositionMatrix(), shape = context.projectionMatrix();
        for (Sign s : MARKS) {
            Entity e = s.whom < 0 ? null : client.world.getEntityById(s.whom);
            Vec3d at = (e == null ? s.at : e.getLerpedPos(1.0F).add(0.0, e.getHeight() + 0.7, 0.0)).subtract(cam);
            Vector4f v = new Vector4f((float)at.x, (float)at.y, (float)at.z, 1.0F).mul(turn);
            float behind = v.z;
            v.mul(shape);
            float w = Math.max(0.05F, Math.abs(v.w)), x = v.x / w, y = v.y / w;
            boolean before = behind < 0.0F && Math.abs(x) <= EDGE && Math.abs(y) <= EDGE;
            if (!before) {
                // aside, or behind one's back: at the rim, on the side one has to turn to
                float most = Math.max(Math.abs(x), Math.abs(y));
                if (most < 0.001F) {
                    x = most = 1.0F;
                }
                x = x / most * EDGE;
                y = y / most * EDGE;
            }
            SEEN.add(new Seen(s.icon, 0.5F + x * 0.5F, 0.5F - y * 0.5F, before));
        }
    }

    private static void overlay(DrawContext context, MinecraftClient client, float delta) {
        if (SEEN.isEmpty() || remains <= 0) {
            return;
        }
        float age = lasts - remains + delta, a = MathHelper.clamp(age / 8.0F, 0.0F, 1.0F) * MathHelper.clamp((remains - delta) / 10.0F, 0.0F, 1.0F);
        // a stitch of the sign is one dot of the screen, or two, or three: never a dot and a half
        int dots = Math.max(1, Math.round(client.getWindow().getFramebufferHeight() / 620.0F));
        float size = (float)(dots / client.getWindow().getScaleFactor());
        MatrixStack matrices = context.getMatrices();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        for (Seen s : SEEN) {
            float beat = s.before ? 1.0F : 0.72F + 0.2F * MathHelper.sin(age * 0.35F);
            context.setShaderColor(1.0F, 1.0F, 1.0F, a * beat);
            matrices.push();
            matrices.translate(Math.round(s.x * context.getScaledWindowWidth()), Math.round(s.y * context.getScaledWindowHeight() + MathHelper.sin(age * 0.09F) * 1.5F), 0.0F);
            matrices.scale(size, size, 1.0F);
            context.drawTexture(SIGNS, -16, -16, 32, 32, s.icon % 4 * 32.0F, s.icon / 4 * 32.0F, 32, 32, 128, 128);
            matrices.pop();
        }
        context.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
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
        overlay(context, client, delta);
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
