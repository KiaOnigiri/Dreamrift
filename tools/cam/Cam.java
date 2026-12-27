import com.google.gson.*;
import com.windykindy49.dreamrift.bed.room.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.IntStream;
import javax.imageio.ImageIO;

/**
 * A camera that looks at the child's room without the game: the same drawing of the room, the same models and pictures of blocks, the same map
 * of light. java Cam <resources dir> <vanilla assets dir> <out.png> x y z yaw pitch [fov] [evening dark dawn fear lamp] [open 0..1] [WxH]
 * Many pictures at once: a file of such lines, given as @file. yaw as in the game: 0 looks south, 90 west, 180 north, -90 east.
 */
public final class Cam {
    /** (the picture reaches farther east than the room does: some of what comes open lies beyond its wall) */
    static final int X = Sheet.X + Integer.getInteger("beyond", 0), Y = Sheet.Y, Z = Sheet.Z, P = Sheet.PAD, B = Sheet.BELOW;
    /** Which places of the room stand open (see Opened): -Dopened=1. */
    static final int OPENED = Integer.getInteger("opened", 0);
    /** Another room than one's own, or null. */
    static Sheet OTHER;
    static short[] id = new short[X * Y * Z];
    static byte[] sky = new byte[X * Y * Z], lamp = new byte[X * Y * Z];
    static List<String> names;
    static Kind[] kinds;
    static File res, vanilla;

    static final class Tex {
        int w, h;
        int[] px;
        boolean clear, glass;
    }

    /** One box of a model: corners in 0..1, and a picture for each side (down up north south west east). */
    static final class Part {
        double[] a = new double[3], b = new double[3];
        Tex[] tex = new Tex[6];
        double[][] uv = new double[6][];
        int[] rot = new int[6];
        double[] mid;
        int axis = -1;
        double angle;
        boolean shade = true;
    }

    static final class Kind {
        String name;
        boolean air, full, opaque;
        Part[] parts = new Part[0];
        int light, filter;
        /** Turned about the upright axis (and tipped) as the blockstate says: 0..3 quarter turns. */
        int rx, ry;
        int flat;
        boolean plain;
    }

    static final Map<String, Tex> TEX = new HashMap<>();

    static File find(String path) {
        int c = path.indexOf(':');
        String ns = c < 0 ? "minecraft" : path.substring(0, c), rest = c < 0 ? path : path.substring(c + 1);
        return new File(ns.equals("minecraft") ? vanilla : res, ns + "/" + rest);
    }

    static File in(String ref, String folder, String ext) {
        int c = ref.indexOf(':');
        String ns = c < 0 ? "minecraft" : ref.substring(0, c), rest = c < 0 ? ref : ref.substring(c + 1);
        return find(ns + ":" + folder + "/" + rest + ext);
    }

    static Tex tex(String ref) throws IOException {
        Tex t = TEX.get(ref);
        if (t == null) {
            t = new Tex();
            File f = in(ref, "textures", ".png");
            if (!f.exists()) {
                t.w = t.h = 1;
                t.px = new int[]{0xFFFF00FF};
                System.out.println("no picture " + ref);
            } else {
                BufferedImage i = ImageIO.read(f);
                t.w = i.getWidth();
                t.h = Math.min(i.getHeight(), i.getWidth());
                t.px = i.getRGB(0, 0, t.w, t.h, null, 0, t.w);
                for (int p : t.px) {
                    int a = p >>> 24;
                    t.clear |= a < 255;
                    t.glass |= a > 8 && a < 250;
                }
            }
            TEX.put(ref, t);
        }
        return t;
    }

    static JsonObject json(File f) throws IOException {
        try (Reader r = new FileReader(f)) {
            return JsonParser.parseReader(r).getAsJsonObject();
        }
    }

    static final String[] SIDES = {"down", "up", "north", "south", "west", "east"};

    static void model(Kind k, String ref) throws IOException {
        Map<String, String> tex = new HashMap<>();
        JsonArray elements = null;
        String at = ref;
        while (at != null) {
            File f = in(at, "models", ".json");
            if (!f.exists()) {
                break;
            }
            JsonObject m = json(f);
            if (m.has("textures")) {
                for (Map.Entry<String, JsonElement> e : m.getAsJsonObject("textures").entrySet()) {
                    tex.putIfAbsent(e.getKey(), e.getValue().getAsString());
                }
            }
            if (elements == null && m.has("elements")) {
                elements = m.getAsJsonArray("elements");
            }
            at = m.has("parent") ? m.get("parent").getAsString() : null;
        }
        if (elements == null) {
            return;
        }
        List<Part> parts = new ArrayList<>(Arrays.asList(k.parts));
        for (JsonElement el : elements) {
            JsonObject o = el.getAsJsonObject();
            Part p = new Part();
            for (int i = 0; i < 3; i++) {
                p.a[i] = o.getAsJsonArray("from").get(i).getAsDouble() / 16.0;
                p.b[i] = o.getAsJsonArray("to").get(i).getAsDouble() / 16.0;
            }
            if (o.has("shade")) {
                p.shade = o.get("shade").getAsBoolean();
            }
            if (o.has("rotation")) {
                JsonObject r = o.getAsJsonObject("rotation");
                p.axis = "xyz".indexOf(r.get("axis").getAsString());
                p.angle = Math.toRadians(r.get("angle").getAsDouble());
                p.mid = new double[3];
                for (int i = 0; i < 3; i++) {
                    p.mid[i] = r.getAsJsonArray("origin").get(i).getAsDouble() / 16.0;
                }
            }
            JsonObject faces = o.getAsJsonObject("faces");
            for (int s = 0; s < 6; s++) {
                if (!faces.has(SIDES[s])) {
                    continue;
                }
                JsonObject f = faces.getAsJsonObject(SIDES[s]);
                String t = f.get("texture").getAsString();
                for (int g = 0; g < 8 && t.startsWith("#"); g++) {
                    String next = tex.get(t.substring(1));
                    if (next == null) {
                        break;
                    }
                    t = next;
                }
                p.tex[s] = t.startsWith("#") ? null : tex(t);
                p.rot[s] = f.has("rotation") ? f.get("rotation").getAsInt() / 90 : 0;
                double[] uv = new double[4];
                if (f.has("uv")) {
                    for (int i = 0; i < 4; i++) {
                        uv[i] = f.getAsJsonArray("uv").get(i).getAsDouble() / 16.0;
                    }
                } else {
                    double[] a = p.a, b = p.b;
                    uv = switch (s) {
                        case 0 -> new double[]{a[0], 1 - b[2], b[0], 1 - a[2]};
                        case 1 -> new double[]{a[0], a[2], b[0], b[2]};
                        case 2 -> new double[]{1 - b[0], 1 - b[1], 1 - a[0], 1 - a[1]};
                        case 3 -> new double[]{a[0], 1 - b[1], b[0], 1 - a[1]};
                        case 4 -> new double[]{a[2], 1 - b[1], b[2], 1 - a[1]};
                        default -> new double[]{1 - b[2], 1 - b[1], 1 - a[2], 1 - a[1]};
                    };
                }
                p.uv[s] = uv;
            }
            parts.add(p);
        }
        k.parts = parts.toArray(new Part[0]);
    }

    static JsonObject pick(JsonElement e) {
        return e.isJsonArray() ? e.getAsJsonArray().get(0).getAsJsonObject() : e.getAsJsonObject();
    }

    static Kind kind(String name) throws IOException {
        Kind k = new Kind();
        k.name = name;
        k.light = Lumen.of(name);
        int br = name.indexOf('[');
        String block = br < 0 ? name : name.substring(0, br), ns = block.substring(0, block.indexOf(':')), path = block.substring(block.indexOf(':') + 1);
        if (path.equals("air") || path.equals("barrier") || path.equals("light")) {
            k.air = true;
            return k;
        }
        Map<String, String> props = new TreeMap<>();
        if (br >= 0) {
            for (String p : name.substring(br + 1, name.length() - 1).split(",")) {
                props.put(p.substring(0, p.indexOf('=')), p.substring(p.indexOf('=') + 1));
            }
        }
        File f = find(ns + ":blockstates/" + path + ".json");
        if (f.exists()) {
            JsonObject st = json(f);
            if (st.has("variants")) {
                for (Map.Entry<String, JsonElement> v : st.getAsJsonObject("variants").entrySet()) {
                    boolean ok = true;
                    for (String c : v.getKey().split(",")) {
                        if (c.isEmpty()) {
                            continue;
                        }
                        String key = c.substring(0, c.indexOf('=')), val = c.substring(c.indexOf('=') + 1);
                        if (props.containsKey(key) && !props.get(key).equals(val)) {
                            ok = false;
                            break;
                        }
                    }
                    if (ok) {
                        JsonObject m = pick(v.getValue());
                        k.rx = m.has("x") ? m.get("x").getAsInt() / 90 : 0;
                        k.ry = m.has("y") ? m.get("y").getAsInt() / 90 : 0;
                        model(k, m.get("model").getAsString());
                        break;
                    }
                }
            } else if (st.has("multipart")) {
                for (JsonElement part : st.getAsJsonArray("multipart")) {
                    JsonObject o = part.getAsJsonObject();
                    boolean ok = true;
                    if (o.has("when")) {
                        for (Map.Entry<String, JsonElement> c : o.getAsJsonObject("when").entrySet()) {
                            ok &= props.containsKey(c.getKey()) && Arrays.asList(c.getValue().getAsString().split("\\|")).contains(props.get(c.getKey()));
                        }
                    }
                    if (ok) {
                        model(k, pick(o.get("apply")).get("model").getAsString());
                    }
                }
            }
        }
        if (k.parts.length == 0) {
            k.flat = guess(name);
            k.plain = true;
            k.full = true;
        } else if (k.parts.length == 1 && k.parts[0].axis < 0) {
            Part p = k.parts[0];
            k.full = p.a[0] <= 0 && p.a[1] <= 0 && p.a[2] <= 0 && p.b[0] >= 1 && p.b[1] >= 1 && p.b[2] >= 1;
        }
        k.opaque = k.full;
        for (Part p : k.parts) {
            for (Tex t : p.tex) {
                k.opaque &= t == null || !t.clear;
            }
        }
        // what the light of the sky goes through though it cannot be seen through
        k.filter = name.contains("bed_plaster") || name.contains("bed_ceiling") ? 0 : k.opaque ? 15 : 0;
        return k;
    }

    static final String[] DYE = {"white:f0ece2", "orange:e8933f", "magenta:c86ab0", "light_blue:9cc6de", "yellow:f0cf5e", "lime:9cc862", "pink:ecaab8", "light_gray:b8b6b2", "gray:6a6c74", "cyan:4f9ea4", "purple:8a6cb4", "blue:4666a8",
        "brown:8a5c38", "green:5a8a4c", "red:c4483e", "black:2c2a32", "burgundy:7e2a3c", "cream:ead9b4", "navy:27345e", "gold:d8a942", "teal:2f7e80", "pine:dcb87c", "honey:c48c4c", "walnut:6e4628", "cherry:8c4430"};

    static int guess(String name) {
        for (String d : DYE) {
            int c = d.indexOf(':');
            if (name.contains("=" + d.substring(0, c) + ",") || name.contains("=" + d.substring(0, c) + "]")) {
                int rgb = Integer.parseInt(d.substring(c + 1), 16);
                return 0xFF000000 | rgb;
            }
        }
        if (name.contains("minecraft:water")) {
            return 0xFF4E86C6;
        }
        if (name.contains("bed_boards")) {
            int t = name.contains("tone=0") ? 0xB98A54 : name.contains("tone=1") ? 0xAD7D49 : 0xC4965F;
            return 0xFF000000 | (name.contains("seam=none") ? t : t - 0x181410);
        }
        if (name.contains("bed_wallpaper")) {
            return 0xFF000000 | (name.contains("plain") ? 0xEFE4CC : name.contains("stripe") ? 0xD4DDD6 : name.contains("gold") ? 0xDDB256 : name.contains("rose") ? 0xD07A74 : name.contains("ink=blue") ? 0x7E9CB8 : 0xF8F4EA);
        }
        if (name.contains("bed_plaster") || name.contains("bed_ceiling")) {
            return name.contains("true") ? 0xFFF4F0B8 : 0xFFEDE6D8;
        }
        if (name.contains("bed_glow")) {
            return name.contains("moon") ? 0xFFFFE9A8 : 0xFFFFE2A0;
        }
        if (name.contains("bed_dark")) {
            return 0xFF14101A;
        }
        if (name.contains("bed_card") || name.contains("wicker")) {
            return 0xFFB98F5C;
        }
        if (name.contains("pages") || name.contains("sheet") || name.contains("crumple") || name.contains("shade")) {
            return 0xFFF2E8D0;
        }
        if (name.contains("brass")) {
            return 0xFFC9A04A;
        }
        if (name.contains("steel")) {
            return 0xFFA9AEBA;
        }
        if (name.contains("pane")) {
            return 0xFFBFD8E8;
        }
        return 0xFF9A8FA8;
    }

    static int spot(int x, int y, int z) {
        return ((y + B) * Z + z + P) * X + x + P;
    }

    static boolean in(int x, int y, int z) {
        return x >= -P && y >= -B && z >= -P && x < X - P && y < Y - B && z < Z - P;
    }

    static void light() {
        int[] q = new int[X * Y * Z];
        int head = 0, tail = 0;
        for (int z = -P; z < Z - P; z++) {
            for (int x = -P; x < X - P; x++) {
                for (int y = Y - B - 1; y >= -B; y--) {
                    int i = spot(x, y, z);
                    if (kinds[id[i] & 0xFFFF].filter > 0) {
                        break;
                    }
                    sky[i] = 15;
                    q[tail++] = i;
                }
            }
        }
        spread(sky, q, head, tail);
        tail = 0;
        for (int i = 0; i < id.length; i++) {
            int l = kinds[id[i] & 0xFFFF].light;
            if (l > 0) {
                lamp[i] = (byte)l;
                q[tail++] = i;
            }
        }
        spread(lamp, q, 0, tail);
    }

    static void spread(byte[] l, int[] q0, int head, int tail) {
        IntQueue q = new IntQueue(q0, tail);
        int[] step = {1, -1, X, -X, X * Z, -X * Z};
        while (!q.empty()) {
            int i = q.pop(), v = l[i] - 1;
            if (v <= 0) {
                continue;
            }
            int x = i % X, z = i / X % Z, y = i / (X * Z);
            for (int d = 0; d < 6; d++) {
                if (d == 0 && x == X - 1 || d == 1 && x == 0 || d == 2 && z == Z - 1 || d == 3 && z == 0 || d == 4 && y == Y - 1 || d == 5 && y == 0) {
                    continue;
                }
                int j = i + step[d];
                if (l[j] < v && kinds[id[j] & 0xFFFF].filter == 0) {
                    l[j] = (byte)v;
                    q.push(j);
                }
            }
        }
    }

    static final class IntQueue {
        int[] a;
        int h, t, n;

        IntQueue(int[] a, int n) {
            this.a = a;
            this.t = n % a.length;
            this.n = n;
        }

        boolean empty() {
            return this.n == 0;
        }

        int pop() {
            int v = this.a[this.h];
            this.h = (this.h + 1) % this.a.length;
            this.n--;
            return v;
        }

        void push(int v) {
            if (this.n == this.a.length) {
                int[] b = new int[this.a.length * 2];
                for (int i = 0; i < this.n; i++) {
                    b[i] = this.a[(this.h + i) % this.a.length];
                }
                this.a = b;
                this.h = 0;
                this.t = this.n;
            }
            this.a[this.t] = v;
            this.t = (this.t + 1) % this.a.length;
            this.n++;
        }
    }

    static final int[][] N = {{0, -1, 0}, {0, 1, 0}, {0, 0, -1}, {0, 0, 1}, {-1, 0, 0}, {1, 0, 0}};
    static final float[] SHADE = {0.5F, 1.0F, 0.8F, 0.8F, 0.6F, 0.6F};
    // for each side, the two ways along it
    static final int[][] U = {{1, 0, 0}, {1, 0, 0}, {1, 0, 0}, {1, 0, 0}, {0, 0, 1}, {0, 0, 1}}, V = {{0, 0, 1}, {0, 0, 1}, {0, 1, 0}, {0, 1, 0}, {0, 1, 0}, {0, 1, 0}};

    static float[] lookup = new float[256 * 3];

    static void lit(int x, int y, int z, int side, double hx, double hy, double hz, float[] out) {
        // the light of a point of a side, smoothed between its corners as the game does it, with the corners darkened by what stands about them
        int[] n = N[side], u = U[side], v = V[side];
        double a = u[0] * hx + u[1] * hy + u[2] * hz, b = v[0] * hx + v[1] * hy + v[2] * hz;
        float s = 0, l = 0, ao = 0;
        int bx = x + n[0], by = y + n[1], bz = z + n[2];
        for (int c = 0; c < 4; c++) {
            int du = (c & 1) == 0 ? -1 : 1, dv = (c & 2) == 0 ? -1 : 1;
            double w = (du < 0 ? 1 - a : a) * (dv < 0 ? 1 - b : b);
            if (w <= 0) {
                continue;
            }
            float sum = 0, sumL = 0, open = 0;
            int best = 0, bestL = 0;
            int[][] near = {{0, 0}, {du, 0}, {0, dv}, {du, dv}};
            boolean s1 = solid(bx + u[0] * du, by + u[1] * du, bz + u[2] * du), s2 = solid(bx + v[0] * dv, by + v[1] * dv, bz + v[2] * dv);
            int own = value(sky, bx, by, bz), ownL = value(lamp, bx, by, bz);
            for (int k = 0; k < 4; k++) {
                int px = bx + u[0] * near[k][0] + v[0] * near[k][1], py = by + u[1] * near[k][0] + v[1] * near[k][1], pz = bz + u[2] * near[k][0] + v[2] * near[k][1];
                boolean shut = k == 3 && s1 && s2 || solid(px, py, pz);
                if (shut) {
                    sum += own;
                    sumL += ownL;
                    open += 0.2F;
                } else {
                    sum += value(sky, px, py, pz);
                    sumL += value(lamp, px, py, pz);
                    open += 1.0F;
                }
            }
            s += w * sum / 4;
            l += w * sumL / 4;
            ao += w * open / 4;
        }
        out[0] = l;
        out[1] = s;
        out[2] = ao;
    }

    static boolean solid(int x, int y, int z) {
        return in(x, y, z) && kinds[id[spot(x, y, z)] & 0xFFFF].opaque;
    }

    static int value(byte[] l, int x, int y, int z) {
        return in(x, y, z) ? l[spot(x, y, z)] : 0;
    }

    static void colour(float block, float s, float[] rgb) {
        int b0 = Math.min(14, (int)block), s0 = Math.min(14, (int)s);
        float fb = block - b0, fs = s - s0;
        for (int i = 0; i < 3; i++) {
            float a = lookup[(s0 * 16 + b0) * 3 + i], b = lookup[(s0 * 16 + b0 + 1) * 3 + i], c = lookup[((s0 + 1) * 16 + b0) * 3 + i], d = lookup[((s0 + 1) * 16 + b0 + 1) * 3 + i];
            rgb[i] = (a + (b - a) * fb) * (1 - fs) + (c + (d - c) * fb) * fs;
        }
    }

    static double[] turn(double[] p, int rx, int ry, boolean dir) {
        // from the turned block back into the model: undo y, then x
        double o = dir ? 0 : 0.5;
        double x = p[0] - o, y = p[1] - o, z = p[2] - o;
        for (int i = 0; i < ry; i++) {
            double t = x;
            x = z;
            z = -t;
        }
        for (int i = 0; i < rx; i++) {
            double t = y;
            y = -z;
            z = t;
        }
        return new double[]{x + o, y + o, z + o};
    }

    static double[] spin(double[] p, int axis, double angle, double[] mid) {
        double x = p[0] - mid[0], y = p[1] - mid[1], z = p[2] - mid[2], c = Math.cos(-angle), s = Math.sin(-angle);
        double[] o = switch (axis) {
            case 0 -> new double[]{x, y * c - z * s, y * s + z * c};
            case 1 -> new double[]{x * c + z * s, y, -x * s + z * c};
            default -> new double[]{x * c - y * s, x * s + y * c, z};
        };
        o[0] += mid[0];
        o[1] += mid[1];
        o[2] += mid[2];
        return o;
    }

    static int sample(Part p, int s, double[] h) {
        if (p.tex[s] == null) {
            return 0;
        }
        double[] a = p.a, b = p.b, uv = p.uv[s];
        double fx = (h[0] - a[0]) / Math.max(1e-9, b[0] - a[0]), fy = (h[1] - a[1]) / Math.max(1e-9, b[1] - a[1]), fz = (h[2] - a[2]) / Math.max(1e-9, b[2] - a[2]);
        double u, v;
        switch (s) {
            case 0 -> { u = fx; v = 1 - fz; }
            case 1 -> { u = fx; v = fz; }
            case 2 -> { u = 1 - fx; v = 1 - fy; }
            case 3 -> { u = fx; v = 1 - fy; }
            case 4 -> { u = fz; v = 1 - fy; }
            default -> { u = 1 - fz; v = 1 - fy; }
        }
        for (int i = 0; i < p.rot[s]; i++) {
            double t = u;
            u = v;
            v = 1 - t;
        }
        double tu = uv[0] + (uv[2] - uv[0]) * u, tv = uv[1] + (uv[3] - uv[1]) * v;
        Tex t = p.tex[s];
        int px = Math.max(0, Math.min(t.w - 1, (int)Math.floor(tu * t.w))), py = Math.max(0, Math.min(t.h - 1, (int)Math.floor(tv * t.h)));
        return t.px[py * t.w + px];
    }

    static double[] hit(Part p, double[] o, double[] d) {
        double t0 = -1e9, t1 = 1e9;
        int side = -1;
        for (int i = 0; i < 3; i++) {
            if (Math.abs(d[i]) < 1e-12) {
                if (o[i] < p.a[i] || o[i] > p.b[i]) {
                    return null;
                }
                continue;
            }
            double a = (p.a[i] - o[i]) / d[i], b = (p.b[i] - o[i]) / d[i];
            int s = i == 0 ? d[i] > 0 ? 4 : 5 : i == 1 ? d[i] > 0 ? 0 : 1 : d[i] > 0 ? 2 : 3;
            if (a > b) {
                double x = a;
                a = b;
                b = x;
            }
            if (a > t0) {
                t0 = a;
                side = s;
            }
            t1 = Math.min(t1, b);
        }
        if (t0 > t1 + 1e-9 || t1 < 0 || side < 0) {
            return null;
        }
        return new double[]{t0, side, t1};
    }

    static double[] norm(double x, double y, double z) {
        double l = Math.sqrt(x * x + y * y + z * z);
        return new double[]{x / l, y / l, z / l};
    }

    static void trace(double ox, double oy, double oz, double[] d, float[] out) {
        int x = (int)Math.floor(ox), y = (int)Math.floor(oy), z = (int)Math.floor(oz);
        int sx = d[0] > 0 ? 1 : -1, sy = d[1] > 0 ? 1 : -1, sz = d[2] > 0 ? 1 : -1;
        double ix = 1 / Math.max(1e-12, Math.abs(d[0])), iy = 1 / Math.max(1e-12, Math.abs(d[1])), iz = 1 / Math.max(1e-12, Math.abs(d[2]));
        double tx = (d[0] > 0 ? x + 1 - ox : ox - x) * ix, ty = (d[1] > 0 ? y + 1 - oy : oy - y) * iy, tz = (d[2] > 0 ? z + 1 - oz : oz - z) * iz;
        double t = 0;
        int side = 1;
        float left = 1;
        float r = 0, g = 0, b = 0;
        float[] li = new float[3], rgb = new float[3];
        int before = -1;
        while (left > 0.02F) {
            if (!in(x, y, z)) {
                boolean window = oz + d[2] * t < 0;
                float[] c = window ? new float[]{0.05F, 0.07F, 0.16F} : new float[]{0.02F, 0.02F, 0.03F};
                r += left * c[0];
                g += left * c[1];
                b += left * c[2];
                break;
            }
            int i = id[spot(x, y, z)] & 0xFFFF;
            Kind k = kinds[i];
            if (!k.air) {
                if (k.full && k.plain) {
                    double hx = ox + d[0] * t - x, hy = oy + d[1] * t - y, hz = oz + d[2] * t - z;
                    lit(x, y, z, side, clamp(hx), clamp(hy), clamp(hz), li);
                    colour(Math.max(li[0], k.light), li[1], rgb);
                    float s = SHADE[side] * li[2];
                    if (k.light > 0) {
                        s = 1;
                    }
                    r += left * rgb[0] * s * (k.flat >> 16 & 255) / 255F;
                    g += left * rgb[1] * s * (k.flat >> 8 & 255) / 255F;
                    b += left * rgb[2] * s * (k.flat & 255) / 255F;
                    left = 0;
                    break;
                }
                double[] o2 = turn(new double[]{ox - x, oy - y, oz - z}, k.rx, k.ry, false), d2 = turn(d, k.rx, k.ry, true);
                List<double[]> hits = new ArrayList<>(2);
                for (int n = 0; n < k.parts.length; n++) {
                    Part p = k.parts[n];
                    double[] po = o2, pd = d2;
                    if (p.axis >= 0) {
                        po = spin(o2, p.axis, p.angle, p.mid);
                        pd = spin(d2, p.axis, p.angle, new double[3]);
                    }
                    double[] h = hit(p, po, pd);
                    if (h == null) {
                        continue;
                    }
                    for (int pass = 0; pass < 2; pass++) {
                        double at = pass == 0 ? h[0] : h[2];
                        if (at < t - 1e-6 || at < 0) {
                            continue;
                        }
                        int s;
                        double[] q = {po[0] + pd[0] * at, po[1] + pd[1] * at, po[2] + pd[2] * at};
                        if (pass == 0) {
                            s = (int)h[1];
                        } else {
                            s = -1;
                            double e = 1e-6;
                            for (int c = 0; c < 3; c++) {
                                if (Math.abs(q[c] - p.a[c]) < e && pd[c] < 0) {
                                    s = c == 0 ? 4 : c == 1 ? 0 : 2;
                                }
                                if (Math.abs(q[c] - p.b[c]) < e && pd[c] > 0) {
                                    s = c == 0 ? 5 : c == 1 ? 1 : 3;
                                }
                            }
                            // seen from within: the far side of a thin sheet is drawn too, if it is one
                            if (s < 0 || Math.abs(h[2] - h[0]) > 1e-6) {
                                continue;
                            }
                        }
                        int c = sample(p, s, q);
                        if ((c >>> 24) > 20) {
                            hits.add(new double[]{at, s, c, p.shade ? 1 : 0, p.axis});
                            break;
                        }
                    }
                }
                hits.sort(Comparator.comparingDouble(h -> h[0]));
                for (double[] h : hits) {
                    int c = (int)(long)h[2], s = (int)h[1];
                    float a = (c >>> 24) / 255F;
                    if (k.full && before == i && a < 0.99F) {
                        continue;
                    }
                    // the side as it stands in the world
                    double[] nn = {N[s][0], N[s][1], N[s][2]};
                    for (int m = 0; m < (4 - k.rx) % 4; m++) {
                        double tt = nn[1];
                        nn[1] = -nn[2];
                        nn[2] = tt;
                    }
                    for (int m = 0; m < (4 - k.ry) % 4; m++) {
                        double tt = nn[0];
                        nn[0] = nn[2];
                        nn[2] = -tt;
                    }
                    int ws = 0;
                    for (int m = 0; m < 6; m++) {
                        if (nn[0] * N[m][0] + nn[1] * N[m][1] + nn[2] * N[m][2] > 0.9) {
                            ws = m;
                        }
                    }
                    double hx = clamp(ox + d[0] * h[0] - x), hy = clamp(oy + d[1] * h[0] - y), hz = clamp(oz + d[2] * h[0] - z);
                    boolean flush = k.full || ws == 0 && hy < 0.002 || ws == 1 && hy > 0.998 || ws == 2 && hz < 0.002 || ws == 3 && hz > 0.998 || ws == 4 && hx < 0.002 || ws == 5 && hx > 0.998;
                    if (flush) {
                        lit(x, y, z, ws, hx, hy, hz, li);
                    } else {
                        li[0] = value(lamp, x, y, z);
                        li[1] = value(sky, x, y, z);
                        li[2] = 1;
                    }
                    colour(Math.max(li[0], k.light), li[1], rgb);
                    float sh = (h[3] > 0 ? SHADE[ws] : 1) * li[2];
                    if (k.light >= 9) {
                        sh = Math.max(sh, 0.95F);
                    }
                    r += left * a * rgb[0] * sh * (c >> 16 & 255) / 255F;
                    g += left * a * rgb[1] * sh * (c >> 8 & 255) / 255F;
                    b += left * a * rgb[2] * sh * (c & 255) / 255F;
                    left *= 1 - a;
                    if (left < 0.02F) {
                        break;
                    }
                }
            }
            before = i;
            if (tx < ty && tx < tz) {
                t = tx;
                tx += ix;
                x += sx;
                side = sx > 0 ? 4 : 5;
            } else if (ty < tz) {
                t = ty;
                ty += iy;
                y += sy;
                side = sy > 0 ? 0 : 1;
            } else {
                t = tz;
                tz += iz;
                z += sz;
                side = sz > 0 ? 2 : 3;
            }
        }
        out[0] = r;
        out[1] = g;
        out[2] = b;
    }

    static double clamp(double v) {
        return v < 0 ? 0 : v > 1 ? 1 : v;
    }

    static double lastOpen = -1;

    static void open(double open) {
        if (open == lastOpen) {
            return;
        }
        lastOpen = open;
        if (OTHER != null) {
            return;
        }
        Sheet s = Room.sheet();
        Map<Integer, Integer> lit = new HashMap<>();
        for (int y = -1; y < 6; y++) {
            for (int z = 0; z < Room.L; z++) {
                for (int x = 0; x < Room.W; x++) {
                    int i = id[spot(x, y, z)] & 0xFFFF;
                    String n = s.names().get(i).replace("lit=true", "lit=false");
                    i = s.of(n);
                    if (Room.takesLight(n)) {
                        boolean on = Strip.in(x + 0.5, z + 0.5, open);
                        if (on) {
                            i = s.of(n.replace("lit=false", "lit=true"));
                        }
                        id[spot(x, y, z)] = (short)i;
                    }
                }
            }
        }
    }

    static void shot(String[] a) throws IOException {
        String out = a[0];
        double x = Double.parseDouble(a[1]), y = Double.parseDouble(a[2]), z = Double.parseDouble(a[3]), yaw = Math.toRadians(Double.parseDouble(a[4])), pitch = Math.toRadians(Double.parseDouble(a[5]));
        double fov = a.length > 6 ? Double.parseDouble(a[6]) : 70;
        RoomLight l = new RoomLight();
        if (a.length > 11) {
            l.evening = Float.parseFloat(a[7]);
            l.dark = Float.parseFloat(a[8]);
            l.dawn = Float.parseFloat(a[9]);
            l.fear = Float.parseFloat(a[10]);
            l.lamp = Float.parseFloat(a[11]);
        }
        double open = a.length > 12 ? Double.parseDouble(a[12]) : 1.0;
        int w = 960, h = 540;
        if (a.length > 13) {
            w = Integer.parseInt(a[13].split("x")[0]);
            h = Integer.parseInt(a[13].split("x")[1]);
        }
        double was = lastOpen;
        open(open);
        if (was != open) {
            kindsAgain();
            Arrays.fill(sky, (byte)0);
            Arrays.fill(lamp, (byte)0);
            light();
        }
        float[] c = new float[3];
        for (int s = 0; s < 16; s++) {
            for (int b = 0; b < 16; b++) {
                l.at(b, s, 0.5F, c);
                System.arraycopy(c, 0, lookup, (s * 16 + b) * 3, 3);
            }
        }
        double[] f = {-Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch)}, r = {-Math.cos(yaw), 0, -Math.sin(yaw)},
            u = {r[1] * f[2] - r[2] * f[1], r[2] * f[0] - r[0] * f[2], r[0] * f[1] - r[1] * f[0]};
        double k = Math.tan(Math.toRadians(fov) / 2);
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        int[] px = new int[w * h];
        final int fw = w, fh = h;
        IntStream.range(0, h).parallel().forEach(j -> {
            float[] rgb = new float[3];
            for (int i = 0; i < fw; i++) {
                double a1 = (i + 0.5 - fw / 2.0) / (fh / 2.0) * k, b1 = -(j + 0.5 - fh / 2.0) / (fh / 2.0) * k;
                double[] d = norm(f[0] + r[0] * a1 + u[0] * b1, f[1] + r[1] * a1 + u[1] * b1, f[2] + r[2] * a1 + u[2] * b1);
                trace(x, y, z, d, rgb);
                px[j * fw + i] = (int)(Math.min(1, rgb[0]) * 255) << 16 | (int)(Math.min(1, rgb[1]) * 255) << 8 | (int)(Math.min(1, rgb[2]) * 255);
            }
        });
        img.setRGB(0, 0, w, h, px, 0, w);
        new File(out).getAbsoluteFile().getParentFile().mkdirs();
        ImageIO.write(img, "png", new File(out));
        System.out.println(out);
    }

    static void kindsAgain() throws IOException {
        int had = kinds == null ? 0 : kinds.length;
        Kind[] k = new Kind[names.size()];
        for (int i = 0; i < k.length; i++) {
            k[i] = i < had ? kinds[i] : kind(names.get(i));
        }
        kinds = k;
    }

    public static void main(String[] a) throws Exception {
        long t0 = System.currentTimeMillis();
        res = new File(a[0]);
        vanilla = new File(a[1]);
        String other = System.getProperty("nursery", "");
        if (!other.isEmpty()) {
            // -Dnursery=pirates,storm,7: what it is about, what it fears, which of them
            String[] o = other.split(",");
            Nursery n = Nursery.of(Theme.valueOf(o[0].toUpperCase()), Dread.valueOf(o[1].toUpperCase()), Long.parseLong(o[2]));
            System.out.println("pieces " + n.pieces + ", free " + n.spots.size() + ", ledges " + n.ledges.size());
            OTHER = n.sheet();
        }
        int story = Integer.getInteger("story", 0);
        if (story > 0) {
            // -Dstory=1..3, -Dtold=1: with all that stands up standing, and all that is to be coloured coloured
            Story t = Story.of(story);
            OTHER = t.sheet();
            if (Boolean.getBoolean("told")) {
                for (Story.Layer l : t.layers) {
                    for (int z = 0; z < l.wide(); z++) {
                        for (int y = 0; y < l.high(); y++) {
                            String ink = l.ink(Story.Z0 + z, y);
                            if (ink != null) {
                                OTHER.set(l.x, y, Story.Z0 + z, "bed_print[ink=" + ink + "]");
                            }
                        }
                    }
                }
                for (Story.Thing one : t.things.values()) {
                    for (int i = 0; i < one.spots.size(); i++) {
                        int[] p = one.spots.get(i);
                        OTHER.set(p[0], p[1], p[2], "bed_print[ink=" + one.inks.get(i) + "]");
                    }
                }
            }
        }
        Sheet s = OTHER != null ? OTHER : Room.sheet();
        names = s.names();
        int full = 0;
        for (int y = -B; y < Y - B; y++) {
            for (int z = -P; z < Z - P; z++) {
                for (int x = -P; x < X - P; x++) {
                    id[spot(x, y, z)] = (short)s.get(x, y, z);
                    full += s.get(x, y, z) != 0 ? 1 : 0;
                }
            }
        }
        for (int place : Opened.ALL) {
            if ((OPENED & place) != 0) {
                Sheet o = Opened.sheet(place);
                int laid = 0;
                for (int y = o.y0; y <= o.y1; y++) {
                    for (int z = o.z0; z <= o.z1; z++) {
                        for (int x = o.x0; x <= o.x1; x++) {
                            if (in(x, y, z)) {
                                int n = s.of(o.name(x, y, z));
                                laid += (id[spot(x, y, z)] & 0xFFFF) != n ? 1 : 0;
                                id[spot(x, y, z)] = (short)n;
                            }
                        }
                    }
                }
                System.out.println("place " + place + ": " + laid + " blocks to lay");
            }
        }
        long t1 = System.currentTimeMillis();
        kindsAgain();
        System.out.println("the room: " + (t1 - t0) + " ms, " + names.size() + " kinds, " + full + " blocks");
        List<String[]> all = new ArrayList<>();
        if (a[2].startsWith("@")) {
            for (String line : Files.readAllLines(Path.of(a[2].substring(1)))) {
                if (!line.isBlank() && !line.startsWith("#")) {
                    all.add(line.trim().split("\\s+"));
                }
            }
        } else {
            all.add(Arrays.copyOfRange(a, 2, a.length));
        }
        for (String[] one : all) {
            shot(one);
        }
        System.out.println("in all " + (System.currentTimeMillis() - t0) + " ms");
    }
}
