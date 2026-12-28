package com.windykindy49.dreamrift.deep.client;

import com.windykindy49.dreamrift.deep.entity.LettersEntity;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * Letter fish. Each is a letter of the reader's own alphabet cut out of something with scales, with an eye, a tail and two fins. They swim about one another
 * as small fish do, each on a round of its own; and when they have something to say they come up side by side and turn to whoever looks.
 */
final class LettersRenderer extends EntityRenderer<LettersEntity> {
    private static final Identifier SKIN = DeepClient.picture("entity/deep/letters");
    private static final Map<Character, int[]> SHAPES = new HashMap<>();
    private static final String LATIN = "ABCDEFGHIJKLMNOPQRSTUVWXYZ", CYRILLIC = "АБВГДЕЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯ";
    /** Each letter, five rows of five: only the shape, large enough to be read far off. */
    private static final String[] CUT = {
        "A.###.#...#######...##...#", "B####.#...#####.#...#####.", "C.#####....#....#.....####", "D####.#...##...##...#####.", "E######....####.#....#####", "F######....####.#....#....", "G.#####....#..###...#.####",
        "H#...##...#######...##...#", "I#####..#....#....#..#####", "J..###...#....#.#..#..##..", "K#..###.#..##...#.#..#..##", "L#....#....#....#....#####", "M#...###.###.#.##...##...#", "N#...###..##.#.##..###...#",
        "O.###.#...##...##...#.###.", "P####.#...#####.#....#....", "Q.###.#...##.#.##..#..##.#", "R####.#...#####.#..#.#...#", "S.#####.....###.....#####.", "T#####..#....#....#....#..", "U#...##...##...##...#.###.",
        "V#...##...##...#.#.#...#..", "W#...##...##.#.###.###...#", "X#...#.#.#...#...#.#.#...#", "Y#...#.#.#...#....#....#..", "Z#####...#...#...#...#####",
        "А.###.#...#######...##...#", "Б######....####.#...#####.", "В####.#...#####.#...#####.", "Г######....#....#....#....", "Д.###..#.#..#.#.######...#", "Е######....####.#....#####", "Ж#.#.#.###...#...###.#.#.#",
        "З####.....#.###.....#####.", "И#...##..###.#.###..##...#", "Й#.#.##..###.#.###..##...#", "К#..###.#..##...#.#..#..##", "Л.####.#..#.#..#.#..###..#", "М#...###.###.#.##...##...#", "Н#...##...#######...##...#",
        "О.###.#...##...##...#.###.", "П######...##...##...##...#", "Р####.#...#####.#....#....", "С.#####....#....#.....####", "Т#####..#....#....#....#..", "У#...##...#.####....#####.", "Ф.###.#.#.##.#.#.###...#..",
        "Х#...#.#.#...#...#.#.#...#", "Ц#..#.#..#.#..#.#####....#", "Ч#...##...#.####....#....#", "Ш#.#.##.#.##.#.##.#.######", "Щ#.#.##.#.##.#.######....#", "Ъ##....#....###..#..#.###.", "Ы#...##...####.##.#.####.#",
        "Ь#....#....####.#...#####.", "Э####.....#..###....#####.", "Ю#.####.#.####.##.#.##.###", "Я.#####...#.####.#..##...#", "?.###.#...#..##.......#..", "'..#....#................"};

    static {
        for (String s : CUT) {
            int[] on = new int[25];
            for (int i = 0; i < 25; i++) {
                on[i] = i + 1 < s.length() && s.charAt(i + 1) == '#' ? 1 : 0;
            }
            SHAPES.put(s.charAt(0), on);
        }
        SHAPES.put('Ё', SHAPES.get('Е'));
    }

    LettersRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public Identifier getTexture(LettersEntity entity) {
        return SKIN;
    }

    private static boolean cyrillic() {
        return switch (MinecraftClient.getInstance().getLanguageManager().getLanguage()) {
            case "ru_ru", "uk_ua", "be_by", "bg_bg", "kk_kz", "mk_mk", "rpr", "tt_ru", "ba_ru", "sah_sah", "mn_mn" -> true;
            default -> false;
        };
    }

    @Override
    public void render(LettersEntity school, float yaw, float delta, MatrixStack matrices, VertexConsumerProvider to, int light) {
        int n = school.count(), word = school.word();
        float t = school.age + delta, since = t - school.since, k = MathHelper.clamp(since / 26.0F, 0.0F, 1.0F);
        k = k * k * (3.0F - 2.0F * k);
        float formed = word >= 0 ? k : 0.0F;
        String said = word >= 0 ? Text.translatable(LettersEntity.key(word)).getString().toUpperCase(Locale.ROOT) : "";
        String own = cyrillic() ? CYRILLIC : LATIN;
        VertexConsumer v = to.getBuffer(RenderLayer.getEntityCutoutNoCull(SKIN));
        light = Math.max(light & 0xFFFF, 0xA0) | light & 0xFFFF0000;
        // which way the one who looks stands
        double cx = this.dispatcher.camera.getPos().x - MathHelper.lerp(delta, school.prevX, school.getX()), cz = this.dispatcher.camera.getPos().z - MathHelper.lerp(delta, school.prevZ, school.getZ());
        float face = (float)Math.atan2(cx, cz), rx = MathHelper.cos(face), rz = -MathHelper.sin(face);
        boolean threat = word >= 100;
        int written = 0;
        for (int i = 0; i < said.length(); i++) {
            written += SHAPES.containsKey(said.charAt(i)) ? 1 : 0;
        }
        int at = 0;
        for (int i = 0; i < n; i++) {
            float p = i * 2.399F + school.getId() * 0.7F, w = 0.040F + i % 3 * 0.006F;
            float sx = MathHelper.sin(t * w + p) * (0.8F + i % 4 * 0.22F), sy = 0.85F + MathHelper.sin(t * w * 0.7F + p * 1.7F) * 0.55F, sz = MathHelper.cos(t * w + p) * (0.8F + i % 3 * 0.26F);
            // along its round: which way it goes there
            float heading = (float)Math.atan2(-MathHelper.sin(t * w + p) * (0.8F + i % 3 * 0.26F), MathHelper.cos(t * w + p) * (0.8F + i % 4 * 0.22F));
            char c = own.charAt((int)((school.getUuid().getLeastSignificantBits() >>> i * 3 & 0xFFFF) % own.length()));
            float x = sx, y = sy, z = sz, turn = heading, big = 1.0F;
            int lit = light;
            if (formed > 0.0F && i < written) {
                while (at < said.length() && !SHAPES.containsKey(said.charAt(at))) {
                    at++;
                }
                if (at < said.length()) {
                    float along = (at - (said.length() - 1) / 2.0F) * 0.57F, up = 1.0F + MathHelper.sin(t * 0.09F + at * 0.8F) * 0.035F;
                    float shake = threat ? MathHelper.sin(t * 1.9F + at * 2.0F) * 0.012F : 0.0F;
                    x = MathHelper.lerp(formed, sx, rx * along + shake);
                    y = MathHelper.lerp(formed, sy, up);
                    z = MathHelper.lerp(formed, sz, rz * along);
                    turn = MathHelper.lerpAngleDegrees(formed, heading * 57.29578F, face * 57.29578F) * 0.017453292F;
                    big = 1.0F + 0.12F * formed;
                    if (formed > 0.45F) {
                        c = said.charAt(at);
                        lit = 0xF000F0;                                      // a word shines, so that it can be read
                    }
                    at++;
                }
            } else if (formed > 0.0F) {
                // those there is no place for in the word make room for it, below and all round
                x *= 1.0F + formed * 1.2F;
                z *= 1.0F + formed * 1.2F;
                y -= formed * 1.5F;
            }
            matrices.push();
            matrices.translate(x, y, z);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotation(turn));
            // a letter is broad side on when it is read; as a fish it goes edge on, its right side foremost
            float swim = 1.0F - (i < written ? formed : 0.0F);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-90.0F * swim + MathHelper.sin(t * 0.22F + p) * 9.0F * (0.35F + 0.65F * swim)));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(MathHelper.sin(t * 0.11F + p) * 6.0F));
            matrices.scale(big / 24.0F, big / 24.0F, big / 24.0F);
            fish(matrices, v, SHAPES.getOrDefault(c, SHAPES.get('?')), (int)(p * 10.0F) & 3, t, p, lit, threat && i < written ? formed : 0.0F, i < written ? formed : 0.0F);
            matrices.pop();
        }
        super.render(school, yaw, delta, matrices, to, light);
    }

    /** One of them, ten by ten and two thick, its middle in the middle: five cells by five, each of one tone. */
    private static void fish(MatrixStack matrices, VertexConsumer v, int[] shape, int kind, float t, float p, int light, float angry, float read) {
        Matrix4f m = matrices.peek().getPositionMatrix();
        Matrix3f n = matrices.peek().getNormalMatrix();
        float u0 = kind * 16.0F, r = 1.0F, g = 1.0F - angry * 0.45F, b = 1.0F - angry * 0.5F;
        int eye = -1, tail = -1;
        for (int row = 0; row < 5; row++) {
            for (int c = 0; c < 5; c++) {
                if (shape[row * 5 + c] == 0) {
                    continue;
                }
                if (eye < 0 || row < 2 && c > eye % 5 && eye / 5 == row) {
                    eye = row * 5 + c;
                }
                if (c == 0 && (tail < 0 || Math.abs(row - 2) < Math.abs(tail - 2))) {
                    tail = row;
                }
                float x0 = c * 2 - 5, x1 = x0 + 2, y1 = 5 - row * 2, y0 = y1 - 2, a0 = u0 + c * 2, a1 = a0 + 2, b0 = row * 2, b1 = b0 + 2;
                face(v, m, n, x0, y1, 1, x0, y0, 1, x1, y0, 1, x1, y1, 1, a0, b0, a1, b1, 0, 0, 1, r, g, b, light);
                face(v, m, n, x1, y1, -1, x1, y0, -1, x0, y0, -1, x0, y1, -1, a1, b0, a0, b1, 0, 0, -1, r, g, b, light);
                float s0 = u0 + 12, s1 = s0 + 2;
                if (row == 0 || shape[(row - 1) * 5 + c] == 0) {
                    face(v, m, n, x0, y1, -1, x0, y1, 1, x1, y1, 1, x1, y1, -1, s0, 0, s1, 2, 0, 1, 0, r, g, b, light);
                }
                if (row == 4 || shape[(row + 1) * 5 + c] == 0) {
                    face(v, m, n, x0, y0, 1, x0, y0, -1, x1, y0, -1, x1, y0, 1, s0, 8, s1, 10, 0, -1, 0, r, g, b, light);
                }
                if (c == 0 || shape[row * 5 + c - 1] == 0) {
                    face(v, m, n, x0, y1, -1, x0, y0, -1, x0, y0, 1, x0, y1, 1, s0, b0, s1, b1, -1, 0, 0, r, g, b, light);
                }
                if (c == 4 || shape[row * 5 + c + 1] == 0) {
                    face(v, m, n, x1, y1, 1, x1, y0, 1, x1, y0, -1, x1, y1, -1, s0, b0, s1, b1, 1, 0, 0, r, g, b, light);
                }
            }
        }
        if (eye >= 0) {
            float x0 = eye % 5 * 2 - 5, y1 = 5 - eye / 5 * 2, e0 = u0 + 12, e1 = e0 + 2;
            face(v, m, n, x0, y1, 1.12F, x0, y1 - 2, 1.12F, x0 + 2, y1 - 2, 1.12F, x0 + 2, y1, 1.12F, e0, 12, e1, 14, 0, 0, 1, 1, 1, 1, 0xF000F0);
            face(v, m, n, x0 + 2, y1, -1.12F, x0 + 2, y1 - 2, -1.12F, x0, y1 - 2, -1.12F, x0, y1, -1.12F, e0, 12, e1, 14, 0, 0, -1, 1, 1, 1, 0xF000F0);
        }
        // the tail beats at the back, where the letter begins; in a word it is drawn in, and so are the fins, or no one could read it
        float ty = 5 - Math.max(0, tail) * 2 - 1, long_ = 6.0F - 4.4F * read, high = 4.0F - 1.8F * read, beat = MathHelper.sin(t * 0.45F + p) * 0.75F, tx = MathHelper.cos(beat) * long_, tz = MathHelper.sin(beat) * long_;
        face(v, m, n, -5 - tx, ty + high, tz, -5 - tx, ty - high, tz, -5, ty - high, 0, -5, ty + high, 0, u0, 16, u0 + 6, 24, 0, 0, 1, r, g, b, light);
        float fin = MathHelper.sin(t * 0.3F + p * 2.0F) * 1.2F, up = 4.0F - 2.9F * read, down = 2.0F - 0.9F * read;
        face(v, m, n, -2, 5 + up, fin, -2, 5, 0, 2, 5, 0, 2, 5 + up, fin, u0 + 6, 16, u0 + 10, 20, 0, 0, 1, r, g, b, light);
        face(v, m, n, -2, -5, 0, -2, -5 - down, -fin, 2, -5 - down, -fin, 2, -5, 0, u0 + 6, 20, u0 + 10, 22, 0, 0, 1, r, g, b, light);
    }

    private static void face(VertexConsumer v, Matrix4f m, Matrix3f n, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz, float u0, float v0, float u1, float v1, float nx, float ny,
                             float nz, float r, float g, float b, int light) {
        v.vertex(m, ax, ay, az).color(r, g, b, 1.0F).texture(u0 / 64.0F, v0 / 32.0F).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(n, nx, ny, nz).next();
        v.vertex(m, bx, by, bz).color(r, g, b, 1.0F).texture(u0 / 64.0F, v1 / 32.0F).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(n, nx, ny, nz).next();
        v.vertex(m, cx, cy, cz).color(r, g, b, 1.0F).texture(u1 / 64.0F, v1 / 32.0F).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(n, nx, ny, nz).next();
        v.vertex(m, dx, dy, dz).color(r, g, b, 1.0F).texture(u1 / 64.0F, v0 / 32.0F).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(n, nx, ny, nz).next();
    }
}
