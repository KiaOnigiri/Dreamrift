package com.windykindy49.dreamrift.hotel.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.client.seam.Seam;
import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelNet;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Tremble;
import com.windykindy49.dreamrift.hotel.block.Fittings;
import com.windykindy49.dreamrift.hotel.entity.HotelSeatEntity;
import com.windykindy49.dreamrift.hotel.entity.PapererEntity;
import com.windykindy49.dreamrift.waking.client.HeldFrame;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

/**
 * What a guest of the hotel sees with their own eyes and no other: the cloth that closes over them between one place and the next, the brass tag with the number,
 * the hands that shake, the arms of the Paperer, the slit between the doors of a wardrobe.
 */
public final class HotelEyes {
    private static final Identifier CURTAIN = Dreamrift.id("textures/gui/hotel_curtain.png"), SHEET = Dreamrift.id("textures/gui/hotel_sheet.png"), TAG = Dreamrift.id("textures/gui/hotel_tag.png"),
        DIGITS = Dreamrift.id("textures/gui/hotel_digits.png"), HELD = Dreamrift.id("textures/gui/hotel_held.png"), VIGNETTE = Dreamrift.id("textures/gui/drowsy_vignette.png");
    /** For how long a cloth waits for the word to open before it opens by itself, in ticks; and for how long, once it may, for what is behind it to be there to be seen. */
    private static final int LONGEST = 600, WAITS = 100;

    // ---- the cloth
    private static int cloth = -1, clothFor, waited;
    /** Whether it is to be shut; and whether it has been, altogether, since it was told to. */
    private static boolean shut, fell;
    private static float closed, closedBefore;
    // ---- the tag
    private static String number = "", was = "";
    private static float tagDown, tagDownBefore, swing, swingBefore, swingSpeed;
    private static int turned = 99;
    // ---- the hands
    private static int tremble;
    private static float shakes, shakesBefore;
    private static int heart;
    private static double swayAt;
    // ---- held at a wall
    private static int struggle = -1;
    private static float holds, holdsBefore, tornShown;
    // ---- hidden
    private static float hidden, hiddenBefore;
    /** What was last told of how wide one looks. */
    private static float toldFov, toldAspect;
    private static int toldFrom = -1, toldAge;

    private HotelEyes() {
    }

    // ------------------------------------------------------------------------------------------------ what one is told

    static void wipe(int how, boolean close) {
        if (close) {
            cloth = how;
            shut = true;
            fell = false;
            clothFor = 0;
        } else {
            if (cloth < 0) {
                // it had closed before one could be told: it opens from shut
                cloth = how;
                closed = closedBefore = 1.0F;
                fell = true;
            }
            shut = false;
            waited = 0;
        }
    }

    /** Whether a cloth is before the eyes, or on its way: nothing else has to hide what goes on behind it. (With everything put away that is drawn over the world there is no cloth either.) */
    static boolean covers() {
        return cloth >= 0 && !MinecraftClient.getInstance().options.hudHidden;
    }

    static void tag(String now) {
        if (!now.equals(number)) {
            was = number;
            number = now;
            turned = 0;
            swingSpeed += now.isEmpty() ? 0.0F : 9.0F;
        }
    }

    static void tremble(int how) {
        tremble = how;
    }

    static void struggle(int done) {
        if (done > struggle && struggle >= 0) {
            tornShown = 1.0F;
        }
        struggle = done;
    }

    /** Out of the game, or out of the dream. */
    static void forget() {
        cloth = -1;
        shut = false;
        closed = closedBefore = 0.0F;
        number = was = "";
        tremble = 0;
        struggle = -1;
        toldFrom = -1;
        HotelSky.tell(HotelNet.NOTHING);
    }

    /** How the hands shake, 0 to 1, as it is shown. */
    public static float shaking(float delta) {
        return MathHelper.lerp(delta, shakesBefore, shakes);
    }

    // ------------------------------------------------------------------------------------------------ the tick

    static void tick(MinecraftClient client) {
        closedBefore = closed;
        tagDownBefore = tagDown;
        swingBefore = swing;
        shakesBefore = shakes;
        holdsBefore = holds;
        hiddenBefore = hidden;
        ClientPlayerEntity p = client.player;
        if (p == null || client.world == null) {
            return;
        }
        if (client.isPaused()) {
            return;
        }
        boolean here = Hotel.is(client.world);
        if (cloth >= 0 && !here) {
            // one has woken behind it, and it stays where one was
            cloth = -1;
            shut = false;
            closed = closedBefore = 0.0F;
        }
        if (cloth >= 0) {
            if (shut && ++clothFor > LONGEST) {
                shut = false;
                waited = 0;
            }
            if (!fell) {
                // (all the way, even if the word to open has come meanwhile: what is behind it has changed by then)
                closed = Math.min(1.0F, closed + 0.27F);
                fell = closed >= 1.0F;
            } else if (!shut) {
                if (closed >= 1.0F && waited < WAITS && (HeldFrame.holding() || !Seam.ready())) {
                    waited++;
                } else {
                    closed = Math.max(0.0F, closed - (cloth == HotelNet.SHEET ? 0.07F : 0.10F));
                    if (closed <= 0.0F) {
                        cloth = -1;
                    }
                }
            }
        }
        boolean shown = here && !number.isEmpty();
        tagDown += ((shown ? 1.0F : 0.0F) - tagDown) * 0.18F;
        if (!shown && tagDown < 0.01F) {
            tagDown = 0.0F;
        }
        // it hangs on a chain, and swings when it has been turned over or when one runs
        swingSpeed += -swing * 0.09F - swingSpeed * 0.07F + (float)(p.getVelocity().horizontalLength() * MathHelper.sin(p.age * 0.55F)) * 0.9F;
        swing += swingSpeed;
        if (turned < 99) {
            turned++;
            if (turned == 5 && shown && !number.equals("*")) {
                p.playSound(HotelSounds.KEYS, SoundCategory.PLAYERS, 0.18F, 1.7F);
            }
        }
        float to = here ? tremble / 100.0F : 0.0F;
        shakes += (to - shakes) * 0.08F;
        if (here && tremble >= Tremble.MUCH) {
            // the heart is heard, and the more one shakes the faster it goes
            if (--heart <= 0) {
                heart = tremble >= Tremble.BADLY ? 13 : 20;
                p.playSound(HotelSounds.HEART, SoundCategory.AMBIENT, 0.25F + (tremble - Tremble.MUCH) / 100.0F, tremble >= Tremble.BADLY ? 1.08F : 1.0F);
            }
        } else {
            heart = 0;
        }
        float sway = (float)(client.options.getDistortionEffectScale().getValue() * MathHelper.clamp((shakes * 100.0F - Tremble.LITTLE) / 75.0F, 0.0F, 1.0F));
        if (here && sway > 0.0F && client.currentScreen == null && !p.isSpectator()) {
            // the aim wanders: slowly, never by a jolt, and never far
            swayAt += 0.11;
            p.changeLookDirection((Math.sin(swayAt * 1.7) + Math.sin(swayAt * 0.63 + 1.0) * 0.8) * sway * 1.1, (Math.sin(swayAt * 1.31 + 2.0) + Math.sin(swayAt * 0.47)) * sway * 0.7);
        }
        holds += ((struggle >= 0 ? 1.0F : 0.0F) - holds) * (struggle >= 0 ? 0.35F : 0.25F);
        if (struggle < 0 && holds < 0.02F) {
            holds = 0.0F;
        }
        tornShown *= 0.8F;
        boolean inside = p.getVehicle() instanceof HotelSeatEntity s && s.kind() == HotelSeatEntity.WARDROBE;
        hidden += ((inside ? 1.0F : 0.0F) - hidden) * 0.3F;
        if (!inside && hidden < 0.02F) {
            hidden = 0.0F;
        }
        if (here) {
            tell(client);
        } else {
            toldFrom = -1;
        }
    }

    /** The house has to know what is looked at: how wide one looks, and from where. Told when it changes, and now and then in any case. */
    private static void tell(MinecraftClient client) {
        float fov = client.options.getFov().getValue() * MathHelper.clamp(client.player.getFovMultiplier(), 0.1F, 1.5F);
        float aspect = client.getWindow().getFramebufferWidth() / (float)Math.max(1, client.getWindow().getFramebufferHeight());
        int from = client.options.getPerspective().ordinal();
        if (from != toldFrom || Math.abs(fov - toldFov) > 2.0F || Math.abs(aspect - toldAspect) > 0.05F || ++toldAge > 100) {
            toldFrom = from;
            toldFov = fov;
            toldAspect = aspect;
            toldAge = 0;
            if (ClientPlayNetworking.canSend(HotelNet.VIEW)) {
                PacketByteBuf buf = PacketByteBufs.create();
                buf.writeFloat(fov);
                buf.writeFloat(aspect);
                buf.writeByte(from);
                ClientPlayNetworking.send(HotelNet.VIEW, buf);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ the drawing

    static void render(DrawContext context, float delta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            return;
        }
        int w = context.getScaledWindowWidth(), h = context.getScaledWindowHeight();
        float t = client.player.age + delta;
        float dark = MathHelper.lerp(delta, hiddenBefore, hidden);
        if (dark > 0.0F && client.options.getPerspective().isFirstPerson()) {
            wardrobe(context, w, h, dark, t);
        }
        float shake = shaking(delta);
        if (shake > 0.18F) {
            // the edge of sight grows dark, in time with the heart
            float a = MathHelper.clamp((shake - 0.18F) / 0.7F, 0.0F, 1.0F) * (0.85F + 0.15F * MathHelper.sin(t * (shake > 0.7F ? 0.48F : 0.31F)));
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            context.setShaderColor(0.10F, 0.04F, 0.14F, a);
            context.drawTexture(VIGNETTE, 0, 0, 0.0F, 0.0F, w, h, w, h);
            context.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
        float held = MathHelper.lerp(delta, holdsBefore, holds);
        if (held > 0.0F) {
            arms(client, context, w, h, held, t);
        }
        float down = MathHelper.lerp(delta, tagDownBefore, tagDown);
        if (down > 0.0F && !client.options.hudHidden && !client.options.debugEnabled) {
            tag(client, context, down, delta);
        }
        if (cloth >= 0) {
            cloth(context, w, h, MathHelper.lerp(delta, closedBefore, closed), t);
        }
    }

    private static float soft(float f) {
        return f * f * (3.0F - 2.0F * f);
    }

    /** Shut over the eyes altogether: nothing is seen, and what is moved now is not seen to move. */
    public static boolean blind() {
        return cloth >= 0 && closed >= 1.0F;
    }

    /** How wide the strips are that a cloth is drawn in, in dots of the screen: narrow enough for its edges and its folds to run on without a break. */
    private static final int STRIP = 2;

    private static BufferBuilder cut(DrawContext context, Identifier from) {
        context.draw();
        RenderSystem.setShader(GameRenderer::getPositionTexProgram);
        RenderSystem.setShaderTexture(0, from);
        BufferBuilder b = Tessellator.getInstance().getBuffer();
        b.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
        return b;
    }

    private static void strip(BufferBuilder b, Matrix4f m, float x0, float y0, float x1, float y1, float u0, float v0, float u1, float v1) {
        b.vertex(m, x0, y1, 0.0F).texture(u0, v1).next();
        b.vertex(m, x1, y1, 0.0F).texture(u1, v1).next();
        b.vertex(m, x1, y0, 0.0F).texture(u1, v0).next();
        b.vertex(m, x0, y0, 0.0F).texture(u0, v0).next();
    }

    private static BufferBuilder shades() {
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        BufferBuilder b = Tessellator.getInstance().getBuffer();
        b.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        return b;
    }

    /** A shade as thick as it is told at each corner: above on the left, above on the right, below on the right, below on the left. */
    private static void shade(BufferBuilder b, Matrix4f m, float x0, float y0, float x1, float y1, float al, float ar, float br, float bl) {
        b.vertex(m, x0, y1, 0.0F).color(0.05F, 0.01F, 0.04F, bl).next();
        b.vertex(m, x1, y1, 0.0F).color(0.05F, 0.01F, 0.04F, br).next();
        b.vertex(m, x1, y0, 0.0F).color(0.05F, 0.01F, 0.04F, ar).next();
        b.vertex(m, x0, y0, 0.0F).color(0.05F, 0.01F, 0.04F, al).next();
    }

    private static void cloth(DrawContext context, int w, int h, float k, float t) {
        MatrixStack m = context.getMatrices();
        m.push();
        m.translate(0.0F, 0.0F, 300.0F);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        if (cloth == HotelNet.DARK) {
            // the lamp goes out: the dark comes at once, the wire of the lamp glows a moment longer
            int a = (int)(MathHelper.clamp(k * 1.5F, 0.0F, 1.0F) * 255.0F);
            context.fill(0, 0, w, h, a << 24 | 0x050308);
            float wire = MathHelper.clamp(1.0F - Math.abs(k - 0.75F) * 4.0F, 0.0F, 1.0F);
            if (wire > 0.02F) {
                int g = (int)(wire * 200.0F), half = (int)(10 + 24 * wire);
                context.fillGradient(w / 2 - half, h / 2 - 1, w / 2 + half, h / 2, g << 24 | 0xFFB648, g / 2 << 24 | 0xC45A18);
                context.fillGradient(w / 2 - half / 2, h / 2, w / 2 + half / 2, h / 2 + 1, g << 24 | 0xFFE9A8, g << 24 | 0xFFB648);
            }
        } else if (cloth == HotelNet.SHEET) {
            // the dust sheet of the cart is thrown over one from above, and drawn off again upwards
            float f = soft(k);
            int tall = h + 24;
            Matrix4f at = m.peek().getPositionMatrix();
            int[] hem = new int[w / STRIP + 1];
            BufferBuilder b = cut(context, SHEET);
            for (int i = 0; i < hem.length; i++) {
                float n = i * STRIP * 24.0F / w;
                float lag = MathHelper.sin(n * 0.9F + t * 0.1F) * 0.07F * (1.0F - f) + MathHelper.sin(n * 0.37F) * 0.05F * (1.0F - f);
                int x = i * STRIP, bottom = hem[i] = (int)(tall * MathHelper.clamp(f * 1.1F + lag - 0.05F, 0.0F, 1.0F));
                if (bottom > 0) {
                    strip(b, at, x, bottom - tall, x + STRIP, bottom, x * 3.0F / w, 0.0F, (x + STRIP) * 3.0F / w, 1.0F);
                }
            }
            BufferRenderer.drawWithGlobalProgram(b.end());
            b = shades();
            for (int i = 0; i < hem.length; i++) {
                int x = i * STRIP;
                if (hem[i] > 0 && hem[i] < h + 12) {
                    // it is turned in at its edge, and throws a shadow on what is not covered yet
                    shade(b, at, x, hem[i] - 7, x + STRIP, hem[i], 0.0F, 0.0F, 0.45F, 0.45F);
                    shade(b, at, x, hem[i], x + STRIP, hem[i] + 11, 0.42F, 0.42F, 0.0F, 0.0F);
                }
            }
            BufferRenderer.drawWithGlobalProgram(b.end());
        } else {
            // two halves of velvet run together from the sides; drawn open they gather into close folds
            float f = soft(k);
            int tall = h + 20;
            Matrix4f at = m.peek().getPositionMatrix();
            int[] wide = new int[tall / STRIP + 1];
            BufferBuilder b = cut(context, CURTAIN);
            for (int i = 0; i < wide.length; i++) {
                int y = i * STRIP;
                // the hem is behind the rings above
                float lag = y / (float)tall * 0.10F * (fell ? -0.6F : 1.0F) * MathHelper.sin(k * 3.1415927F);
                float reach = MathHelper.clamp(f - lag, 0.0F, 1.0F);
                wide[i] = (int)(reach * (w / 2 + 6) + MathHelper.sin(y * 12.0F / tall + t * 0.12F) * 2.0F * (1.0F - f));
                if (wide[i] > 0) {
                    float v0 = y / (float)tall, v1 = (y + STRIP) / (float)tall;
                    strip(b, at, 0, y, wide[i], y + STRIP, 0.0F, v0, 2.0F, v1);
                    strip(b, at, w - wide[i], y, w, y + STRIP, 0.3125F, v0, 2.3125F, v1);
                }
            }
            BufferRenderer.drawWithGlobalProgram(b.end());
            b = shades();
            for (int i = 0; i < wide.length; i++) {
                int y = i * STRIP, x = wide[i];
                if (x > 0) {
                    // the last fold turns away, and its shadow falls on what is behind
                    shade(b, at, x - 5, y, x, y + STRIP, 0.0F, 0.50F, 0.50F, 0.0F);
                    shade(b, at, x, y, x + 9, y + STRIP, 0.45F, 0.0F, 0.0F, 0.45F);
                    shade(b, at, w - x, y, w - x + 5, y + STRIP, 0.50F, 0.0F, 0.0F, 0.50F);
                    shade(b, at, w - x - 9, y, w - x, y + STRIP, 0.0F, 0.45F, 0.45F, 0.0F);
                }
            }
            BufferRenderer.drawWithGlobalProgram(b.end());
            int a = (int)(f * f * 90.0F);
            context.fill(0, 0, w, h, a << 24 | 0x12040A);
        }
        context.draw();
        m.pop();
    }

    private static void tag(MinecraftClient client, DrawContext context, float down, float delta) {
        MatrixStack m = context.getMatrices();
        m.push();
        // it hangs from the upper edge of sight, a little to the right of the corner
        m.translate(30.0F, -52.0F + soft(down) * 52.0F, 0.0F);
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(MathHelper.clamp(MathHelper.lerp(delta, swingBefore, swing), -24.0F, 24.0F)));
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        context.drawTexture(TAG, -2, -10, 84.0F, 0.0F, 5, 18, 128, 64);
        // a new number: the tag turns over, edge on and round
        float turn = turned + delta;
        boolean old = turn < 5.0F;
        float wide = turned >= 10 ? 1.0F : Math.abs(MathHelper.cos(turn / 10.0F * 3.1415927F));
        String shown = old ? was : number;
        m.translate(0.0F, 4.0F, 0.0F);
        m.scale(Math.max(0.04F, wide), 1.0F, 1.0F);
        boolean bell = shown.equals("*") || shown.isEmpty();
        context.drawTexture(TAG, -17, 0, bell ? 40.0F : 0.0F, 0.0F, 34, 46, 128, 64);
        if (!bell) {
            int n = shown.length();
            float big = n <= 2 ? 2.0F : n == 3 ? 1.5F : 1.15F;
            m.push();
            m.translate(0.0F, 27.0F, 0.0F);
            m.scale(big, big, 1.0F);
            digits(context, shown, 1, -(n * 6 - 1) / 2, -5);
            m.pop();
        }
        m.pop();
    }

    /** Draws a number out of the brass digits: row 0 cast, 1 struck in, 2 white. */
    static void digits(DrawContext context, String number, int row, int x, int y) {
        for (int i = 0; i < number.length(); i++) {
            int d = number.charAt(i) - '0';
            if (d >= 0 && d <= 9) {
                context.drawTexture(DIGITS, x + i * 6, y, d * 8 + 1, row * 10, 5, row == 1 ? 9 : 8, 128, 32);
            }
        }
    }

    /** The colour of the paper on the wall one is held to. */
    private static int paper(MinecraftClient client) {
        for (PapererEntity e : client.world.getEntitiesByClass(PapererEntity.class, client.player.getBoundingBox().expand(2.0), e -> true)) {
            BlockState st = client.world.getBlockState(net.minecraft.util.math.BlockPos.ofFloored(e.getPos().add(e.face().getOffsetX() * -0.5, 0.5, e.face().getOffsetZ() * -0.5)));
            if (st.getBlock() instanceof Fittings.Wallpaper) {
                return st.getMapColor(client.world, e.getBlockPos()).color;
            }
        }
        return 0x99333F;
    }

    private static void arms(MinecraftClient client, DrawContext context, int w, int h, float held, float t) {
        int c = paper(client);
        float lit = net.minecraft.client.render.LightmapTextureManager.getBrightness(client.world.getDimension(), client.world.getLightLevel(client.player.getBlockPos().up()));
        lit = MathHelper.clamp(0.42F + lit * 0.75F, 0.45F, 1.0F);
        float r = (0.20F + (c >> 16 & 255) / 255.0F * 0.95F) * lit, g = (0.20F + (c >> 8 & 255) / 255.0F * 0.95F) * lit, b = (0.20F + (c & 255) / 255.0F * 0.95F) * lit;
        // the more is torn, the farther they slip
        float slip = Math.max(0, struggle) / 100.0F;
        float in = soft(held) * (1.0F - slip * 0.45F);
        MatrixStack m = context.getMatrices();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        // (the left arm is the right one in a mirror, and a mirrored picture is seen from its back)
        RenderSystem.disableCull();
        float size = h / 150.0F;
        for (int k = 0; k < 2; k++) {
            m.push();
            float jerk = tornShown * MathHelper.sin(t * 2.4F + k * 2.0F) * 3.0F;
            m.translate(k == 0 ? w : 0.0F, h * (k == 0 ? 0.70F : 0.82F) + MathHelper.sin(t * 0.13F + k * 1.9F) * 3.0F + jerk, 0.0F);
            m.scale(k == 0 ? size : -size, size, 1.0F);
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((k == 0 ? 7.0F : 11.0F) + MathHelper.sin(t * 0.09F + k) * 1.5F));
            m.translate(-128.0F * in + 4.0F, 0.0F, 0.0F);
            context.setShaderColor(Math.min(1.0F, r), Math.min(1.0F, g), Math.min(1.0F, b), 1.0F);
            context.drawTexture(HELD, 0, -32, 128, 64, 0.0F, 0.0F, 128, 64, 128, 64);
            m.pop();
        }
        RenderSystem.enableCull();
        context.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        if (struggle >= 0 && !client.options.hudHidden) {
            // a strip of paper that is being torn along
            int strip = 122, x = w / 2 - strip / 2, y = h - 68;
            int done = (int)(strip * Math.max(0.0F, slip));
            int paper = 0xFF000000 | (int)(Math.min(1.0F, r) * 230.0F) << 16 | (int)(Math.min(1.0F, g) * 230.0F) << 8 | (int)(Math.min(1.0F, b) * 230.0F);
            context.fill(x - 1, y - 1, x + strip + 1, y + 8, 0xC0120A10);
            for (int i = done; i < strip; i++) {
                boolean spot = (i + 2) % 8 < 3;
                context.fill(x + i, y, x + i + 1, y + 7, paper);
                if (spot) {
                    context.fill(x + i, y + 2, x + i + 1, y + 5, 0x30200010);
                }
            }
            for (int i = 0; i < done; i++) {
                int e = (i * 7 + i / 3) % 3;
                context.fill(x + i, y, x + i + 1, y + 2 + e - 1, paper);
                context.fill(x + i, y + 5 + e - 1, x + i + 1, y + 7, paper);
            }
            Text say = Text.translatable("screen.dreamrift.hotel_struggle", Text.keybind("key.sneak"), Text.keybind("key.attack"));
            context.drawCenteredTextWithShadow(client.textRenderer, say, w / 2, y - 13, 0xF2E6C0);
        }
    }

    /** Among the coats: two dark doors, and between them as much of the room as a finger is wide. */
    private static void wardrobe(DrawContext context, int w, int h, float k, float t) {
        float slit = MathHelper.lerp(soft(k), 0.5F, 0.055F + 0.004F * MathHelper.sin(t * 0.06F));
        int left = (int)(w * (0.5F - slit)), right = (int)(w * (0.5F + slit));
        int c = 0xF60C0504;
        context.fill(0, 0, left, h, c);
        context.fill(right, 0, w, h, c);
        // the grain of the boards, as far as any light falls on them
        for (int side = 0; side < 2; side++) {
            for (int i = 0; i < 26; i++) {
                float a = (1.0F - i / 26.0F) * (1.0F - i / 26.0F);
                int x = side == 0 ? left - 1 - i * 2 : right + i * 2;
                int shade = (int)(a * 90.0F) << 24 | 0x7A3E22;
                context.fill(x - (side == 0 ? 1 : 0), 0, x + (side == 0 ? 1 : 2), h, shade);
            }
        }
        context.fill(left - 1, 0, left + 1, h, 0xFF2A120A);
        context.fill(right - 1, 0, right + 1, h, 0xFF2A120A);
        int coat = (int)(Math.min(1.0F, k) * 200.0F);
        context.fillGradient(0, 0, w, h / 5, coat << 24 | 0x0A0406, 0x000A0406);
    }

    static void rustle(MinecraftClient client) {
        client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.ITEM_BOOK_PAGE_TURN, 1.0F));
    }
}
