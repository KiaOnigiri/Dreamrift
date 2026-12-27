"""A tiny pixel-art kit: named colours, sprites drawn as rows of letters, and a few painters for bigger surfaces."""
import os, random, math
from PIL import Image

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources', 'assets', 'dreamrift', 'textures')

def rgb(h, a=255):
    h = h.lstrip('#')
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)

PAL = {
    '.': (0, 0, 0, 0),
    # gold of dreams
    'A': rgb('fff6c8'), 'B': rgb('ffd966'), 'C': rgb('e8a93a'), 'D': rgb('b9742a'), 'E': rgb('7a4a1e'),
    # violet of sleep
    'a': rgb('e9defa'), 'b': rgb('b9a2e8'), 'c': rgb('8c6bd1'), 'd': rgb('5d43a6'), 'e': rgb('37286e'), 'f': rgb('1e1640'),
    # night blue
    'N': rgb('9db7e8'), 'M': rgb('5f7fc4'), 'L': rgb('3a4f96'), 'K': rgb('232f66'),
    # sand
    'S': rgb('f4ecc9'), 's': rgb('dccf9c'), 'T': rgb('b8a66e'), 't': rgb('8a7748'),
    # wood
    'W': rgb('b98a5a'), 'w': rgb('94683e'), 'V': rgb('6e4a2a'), 'v': rgb('4a301b'),
    # stone
    'G': rgb('c9c9d2'), 'H': rgb('9a9aa6'), 'I': rgb('70707c'), 'J': rgb('4b4b57'),
    # cloud white
    'O': rgb('ffffff'), 'o': rgb('e8ecf5'), 'P': rgb('c5cde0'), 'p': rgb('9aa5c0'),
    # nightmare red
    'R': rgb('ff8a7a'), 'r': rgb('d6453f'), 'Q': rgb('8f1f2a'), 'q': rgb('4f0f1c'),
    # paper
    'Y': rgb('f3e9cf'), 'X': rgb('d9c9a0'), 'Z': rgb('a89468'),
    # brew brown
    'U': rgb('c98b52'), 'u': rgb('8a5a2e'),
    # outline, glass
    'k': rgb('1a1326'), 'z': rgb('0d0a14'), 'x': rgb('dff3f5', 150), 'y': rgb('a9d6de', 190), 'h': rgb('ffffff', 220),
    # leaf green and copper
    'F': rgb('9fd67a'), 'j': rgb('5d9a4a'), 'm': rgb('e09a5b'), 'n': rgb('b06a3a'),
}

def sprite(rows, name=None):
    rows = [r for r in rows.strip('\n').split('\n')]
    h = len(rows)
    w = len(rows[0])
    for i, r in enumerate(rows):
        if len(r) != w:
            raise SystemExit(f'sprite {name}: row {i} is {len(r)} wide, not {w}: {r!r}')
    img = Image.new('RGBA', (w, h), (0, 0, 0, 0))
    px = img.load()
    for y, r in enumerate(rows):
        for x, c in enumerate(r):
            if c not in PAL:
                raise SystemExit(f'sprite {name}: no colour {c!r}')
            px[x, y] = PAL[c]
    return img

def save(img, path):
    p = os.path.join(OUT, path)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    calmed(img, p).save(p)


def calmed(img, path):
    """A picture as it is to lie at a place: some skins are to have as few tones as the game's own (tools/plain.py)."""
    from plain import CALM, PLAINER, calm
    name = os.path.relpath(path, OUT).replace(os.sep, '/')
    return calm(img, 1.5) if name in PLAINER else calm(img) if name in CALM else img

def mix(a, b, t):
    return tuple(int(round(a[i] + (b[i] - a[i]) * t)) for i in range(4))

def ramp(colors, t):
    """A colour along a list of colours, t from 0 to 1."""
    t = max(0.0, min(1.0, t)) * (len(colors) - 1)
    i = min(int(t), len(colors) - 2)
    return mix(colors[i], colors[i + 1], t - i)

def noise_grid(w, h, seed, scale=4, octaves=3):
    """Smooth value noise that wraps at the edges, values 0..1."""
    rnd = random.Random(seed)
    out = [[0.0] * w for _ in range(h)]
    total = 0.0
    amp = 1.0
    for o in range(octaves):
        cell = max(1, scale >> o)
        gw, gh = max(1, w // cell), max(1, h // cell)
        g = [[rnd.random() for _ in range(gw)] for _ in range(gh)]
        for y in range(h):
            for x in range(w):
                fx, fy = x / cell, y / cell
                x0, y0 = int(fx) % gw, int(fy) % gh
                x1, y1 = (x0 + 1) % gw, (y0 + 1) % gh
                tx, ty = fx - int(fx), fy - int(fy)
                tx, ty = tx * tx * (3 - 2 * tx), ty * ty * (3 - 2 * ty)
                v = (g[y0][x0] * (1 - tx) + g[y0][x1] * tx) * (1 - ty) + (g[y1][x0] * (1 - tx) + g[y1][x1] * tx) * ty
                out[y][x] += v * amp
        total += amp
        amp *= 0.5
    return [[v / total for v in row] for row in out]

def quantize(v, steps):
    return round(v * (steps - 1)) / (steps - 1)

def surface(w, h, seed, colors, scale=4, steps=5, speck=None, speck_chance=0.0):
    """A block face: noise pushed through a short ramp of colours, with optional specks."""
    n = noise_grid(w, h, seed, scale)
    rnd = random.Random(seed * 7 + 1)
    img = Image.new('RGBA', (w, h))
    px = img.load()
    for y in range(h):
        for x in range(w):
            px[x, y] = ramp(colors, quantize(n[y][x], steps))
            if speck and rnd.random() < speck_chance:
                px[x, y] = speck
    return img

def box_uv(img, u, v, w, h, d, paint):
    """Paints the six faces of a model cuboid whose texture starts at (u, v). paint(face, x, y, fw, fh) gives a colour."""
    faces = {'top': (u + d, v, w, d), 'bottom': (u + d + w, v, w, d), 'right': (u, v + d, d, h), 'front': (u + d, v + d, w, h),
             'left': (u + d + w, v + d, d, h), 'back': (u + d + w + d, v + d, w, h)}
    px = img.load()
    for face, (fx, fy, fw, fh) in faces.items():
        for y in range(fh):
            for x in range(fw):
                c = paint(face, x, y, fw, fh)
                if c is not None and 0 <= fx + x < img.width and 0 <= fy + y < img.height:
                    px[fx + x, fy + y] = c

def sheet(images, cols=8, scale=6, bg=(40, 36, 60, 255)):
    """A contact sheet for looking at the work."""
    cw = max(i.width for i in images) * scale + 6
    ch = max(i.height for i in images) * scale + 6
    rows = (len(images) + cols - 1) // cols
    out = Image.new('RGBA', (cols * cw, rows * ch), bg)
    for k, im in enumerate(images):
        big = im.resize((im.width * scale, im.height * scale), Image.NEAREST)
        out.alpha_composite(big, ((k % cols) * cw + 3, (k // cols) * ch + 3))
    return out
