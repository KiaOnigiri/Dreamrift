"""Draws a place built of blocks as one who stands in it sees it, without the game: in perspective, with the light of its lamps, in a second or two. Not part of the mod.

    from scene import Scene, look
    s = Scene([(x, y, z, 'ns:id[prop=value]'), ...])                    # what is not told of a state is taken as the game would have it by itself, nearly
    s.creature('/tmp/dream_eater.json', [texture, glow], (x, y, z), yaw, scale)
    s.photo('out.png', eye=(..), at=(..), size=(1280, 720), sky='plane')
From the command line: python3 tools/preview/scene.py blocks.txt out.png ex ey ez ax ay az   (blocks.txt: x y z state, a line each)
VANILLA: the assets of the game's own jar, unpacked; without it they are looked for in a folder (or a link) called vanilla beside this file."""
import ctypes, math, os, re, subprocess, sys
import numpy as np
os.environ.setdefault('VANILLA', os.path.join(os.path.dirname(os.path.abspath(__file__)), 'vanilla'))
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import blocks as B
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
SO = os.path.join('/tmp', 'raster_%d.so' % int(os.path.getmtime(os.path.join(HERE, 'raster.c'))))
if not os.path.exists(SO):
    subprocess.check_call(['gcc', '-O3', '-march=native', '-ffast-math', '-shared', '-fPIC', os.path.join(HERE, 'raster.c'), '-o', SO, '-lm'])
RASTER = ctypes.CDLL(SO)

# what shines, and how much
SHINES = {'lantern': 15, 'soul_lantern': 10, 'shroomlight': 15, 'glowstone': 15, 'sea_lantern': 15, 'moth_lantern': 14, 'night_candle': 9, 'candle_cake': 3, 'candle': 6, 'torch': 14, 'wall_torch': 14, 'campfire': 15, 'end_rod': 14, 'froglight': 15,
          'redstone_lamp': 15, 'dream_flame': 12, 'night_light': 9, 'dream_glaze': 9, 'dream_mobile': 7, 'dream_globe': 8, 'belly_wall': 4, 'belly_seam': 11, 'jack_o_lantern': 15, 'magma_block': 3, 'fire': 15, 'moon_glass': 6, 'crying_obsidian': 10}
NOT_WHOLE = ('glass', 'glaze', 'leaves', 'bridge', 'water', 'ice', 'gap', 'snare', 'loop', 'cloud_wool', 'nest_twigs', 'spawner', 'fang')
SIDES = {'up': (0, 1, 0), 'down': (0, -1, 0), 'north': (0, 0, -1), 'south': (0, 0, 1), 'west': (-1, 0, 0), 'east': (1, 0, 0)}
# states the preview has no model for: what the game draws with code
STAND_INS = {'bed': None}


def _hash(x, y, z):
    h = (x * 3129871) ^ (z * 116129781) ^ y
    h = (h * h * 42317861 + h * 11) & 0xFFFFFFFFFFFF
    return (h >> 16) & 0xFFFF


def choices(spec, _memo={}):
    """[(weight, [(model, x turn, y turn), ...]), ...]: the ways a state may look; and the name of its block."""
    if spec in _memo:
        return _memo[spec]
    m = re.match(r'([a-z0-9_:./]+)(?:\[(.*)\])?$', spec)
    ident = m.group(1) if ':' in m.group(1) else 'minecraft:' + m.group(1)
    props = dict(kv.split('=') for kv in m.group(2).split(',')) if m.group(2) else {}
    bs = B.load_json('blockstates', ident)
    out = []
    def ways(v):
        v = v if isinstance(v, list) else [v]
        return [(q.get('weight', 1), (q['model'], q.get('x', 0), q.get('y', 0))) for q in v]
    if bs and 'variants' in bs:
        best = None
        for key, v in bs['variants'].items():
            kv = dict(p.split('=') for p in key.split(',')) if key else {}
            if any(k in props and props[k] != q for k, q in kv.items()):
                continue
            # of what is not told: no water in it, not lit, not open, the lower half, looking north
            odd = sum(1 for k, q in kv.items() if k not in props and q not in ('false', 'lower', 'bottom', 'north', '0', '1', 'straight', 'y', 'none', 'floor', 'left', 'single', 'foot'))
            if best is None or odd < best[0]:
                best = (odd, v)
        if best:
            out = [(w_, [q]) for w_, q in ways(best[1])]
    elif bs and 'multipart' in bs:
        parts = []
        for part in bs['multipart']:
            when = part.get('when')
            full = dict({'up': 'false', 'north': 'false', 'south': 'false', 'east': 'false', 'west': 'false', 'waterlogged': 'false'}, **props)
            if ident.endswith('_wall'):
                full = dict({'up': 'true', 'north': 'none', 'south': 'none', 'east': 'none', 'west': 'none'}, **props)
            if when is None or B._matches(when, full):
                parts.append(ways(part['apply'])[0][1])
        out = [(1, parts)]
    _memo[spec] = (out, ident)
    return _memo[spec]


# beds are drawn by code in the game: a mattress, a pillow and four legs will do here
def _bed(colour, part, facing):
    pass


class Scene:
    def __init__(self, blocks):
        self.blocks = [(int(x), int(y), int(z), s) for x, y, z, s in blocks if not s.endswith(':air')]
        p = np.array([b[:3] for b in self.blocks], dtype=int)
        self.lo = p.min(0) - 3
        self.size = p.max(0) - self.lo + 4
        self.solid = np.zeros(self.size, bool)
        self.kind = {}
        shine = np.zeros(self.size, np.float32)
        self.pics, self.at, self.px, self.total = {}, [], [], 0
        groups = {}
        for x, y, z, spec in self.blocks:
            ways, ident = choices(spec)
            if not ways:
                if 'bed' in ident:
                    self.kind[(x, y, z)] = spec
                continue
            total = sum(w for w, _ in ways)
            r = _hash(x, y, z) % total
            for k, (w, models) in enumerate(ways):
                r -= w
                if r < 0:
                    break
            short = ident.split(':')[1]
            whole = len(models) == 1 and B.model(models[0][0])[1] and not any(q in ident for q in NOT_WHOLE)
            i = tuple(np.array((x, y, z)) - self.lo)
            if whole:
                self.solid[i] = True
            lum = SHINES.get(short, 13 if 'froglight' in short else 0)
            if 'lit=false' in spec or short in ('candle', 'night_candle', 'campfire', 'candle_cake', 'redstone_lamp') and 'lit=true' not in spec:
                lum = 0
            shine[i] = max(shine[i], lum)
            groups.setdefault((spec, k), [models, ident, []])[2].append((x, y, z))
        # light: from the lamps, a step darker with every block; and from above
        light = shine.copy(); free = ~self.solid | (shine > 0)
        for _ in range(15):
            m = light
            for ax in range(3):
                for d in (1, -1):
                    m = np.maximum(m, np.roll(light, d, ax) - 1.0)
            light = np.where(free, np.maximum(m, shine), shine)
        sky = np.zeros(self.size, np.float32)
        open_ = np.ones((self.size[0], self.size[2]), bool)
        for y in range(self.size[1] - 1, -1, -1):
            open_ &= ~self.solid[:, y, :]
            sky[:, y, :] = np.where(open_, 15.0, 0.0)
        for _ in range(15):
            m = sky
            for ax in range(3):
                for d in (1, -1):
                    m = np.maximum(m, np.roll(sky, d, ax) - 1.0)
            sky = np.where(~self.solid, m, 0.0)
        self.light, self.sky = light, sky
        P, UV, L, T = [], [], [], []
        for (spec, k), (models, ident, places) in groups.items():
            pos = np.array(places, dtype=int); n = len(pos)
            glows = SHINES.get(ident.split(':')[1], 0) >= 9
            glass = 'glass' in ident
            for name, tx, ty in models:
                quads, _ = B.model(name)
                for p, uv, t, side, cull in quads:
                    q = B._turn(p, tx, ty) if (tx or ty) else p
                    quad = np.array([q[0], q[1], q[1] + q[2] - q[0], q[2]]); quv = np.array([uv[0], uv[1], uv[1] + uv[2] - uv[0], uv[2]])
                    nrm = np.cross(q[1] - q[0], q[2] - q[0]); nn = np.linalg.norm(nrm)
                    if nn < 1e-9:
                        continue
                    nrm = nrm / nn
                    if np.dot(np.cross(p[1] - p[0], p[2] - p[0]), SIDES[side]) < 0:
                        nrm = -nrm
                    ax = int(np.argmax(np.abs(nrm))); d = np.zeros(3, int); d[ax] = 1 if nrm[ax] > 0 else -1
                    face = 1.0 if d[1] > 0 else 0.5 if d[1] < 0 else 0.8 if d[2] else 0.6
                    here = pos - self.lo
                    if cull:
                        front = here + d
                        keep = ~self.solid[front[:, 0], front[:, 1], front[:, 2]]
                        if glass:
                            pass
                        here = here[keep]
                        if not len(here):
                            continue
                        front = here + d
                    else:
                        front = here
                    m = len(here)
                    lit = np.zeros((m, 4), np.float32); ski = np.zeros((m, 4), np.float32); ao = np.ones((m, 4), np.float32)
                    for c in range(4):
                        if cull:
                            axes = [a for a in range(3) if a != ax]
                            t1, t2 = np.zeros(3, int), np.zeros(3, int)
                            t1[axes[0]] = 1 if quad[c][axes[0]] > 0.5 else -1; t2[axes[1]] = 1 if quad[c][axes[1]] > 0.5 else -1
                            cells = [front, front + t1, front + t2, front + t1 + t2]
                            S = [self.solid[q_[:, 0], q_[:, 1], q_[:, 2]] for q_ in cells]
                            S[3] = S[3] | (S[1] & S[2])
                            ao[:, c] = sum(np.where(s_, 0.2, 1.0) for s_ in S) / 4.0
                            K = [self.light[q_[:, 0], q_[:, 1], q_[:, 2]] for q_ in cells]; G = [self.sky[q_[:, 0], q_[:, 1], q_[:, 2]] for q_ in cells]
                            w = sum(np.where(s_, 0.0, 1.0) for s_ in S); w = np.maximum(w, 1.0)
                            lit[:, c] = sum(np.where(s_, 0.0, k_) for s_, k_ in zip(S, K)) / w; ski[:, c] = sum(np.where(s_, 0.0, g_) for s_, g_ in zip(S, G)) / w
                        else:
                            lit[:, c] = self.light[front[:, 0], front[:, 1], front[:, 2]]; ski[:, c] = self.sky[front[:, 0], front[:, 1], front[:, 2]]
                    P.append((here[:, None, :] + self.lo + quad[None]).astype(np.float32)); UV.append(np.broadcast_to(quv, (m, 4, 2)).astype(np.float32))
                    L.append(self._shade(np.full_like(lit, 15.0) if glows else lit, ski, ao * face)); T.append(np.full(m, self._pic(t), np.int32))
        for (x, y, z), spec in self.kind.items():
            self._bed(x, y, z, spec, P, UV, L, T)
        self.P, self.UV, self.L, self.T = [np.concatenate(q) for q in (P, UV, L, T)]

    @staticmethod
    def _shade(block, sky, by, ambient=0.34, night=0.62):
        """As the plane is lit: its own dusk, the sky's share of it, and what the lamps add, which is warm."""
        f = np.clip(block / 15.0, 0, 1); b = f / (4.0 - 3.0 * f); s = np.clip(sky / 15.0, 0, 1); s = s / (4.0 - 3.0 * s) * night
        b = b * 1.25
        r, g, bl = b, b * ((b * 0.6 + 0.4) * 0.6 + 0.4), b * (b * b * 0.6 + 0.4)
        base = ambient + (1 - ambient) * s * 0.75
        c = np.stack([np.minimum(1.0, base * 0.97 + r * (1 - ambient)), np.minimum(1.0, base * 0.96 + g * (1 - ambient)), np.minimum(1.0, base * 1.04 + bl * (1 - ambient))], -1)
        return (c * by[..., None]).astype(np.float32)

    def _pic(self, t):
        k = id(t)
        if k not in self.pics:
            a = (np.asarray(t) * 255 + 0.5).astype(np.uint8) if np.asarray(t).dtype != np.uint8 else np.asarray(t)
            self.pics[k] = len(self.at); self.at.append((self.total, a.shape[1], a.shape[0])); self.px.append(a.reshape(-1)); self.total += a.size
            self._keep = getattr(self, '_keep', []) + [t]
        return self.pics[k]

    def _box(self, a, b, colour, light, P, UV, L, T):
        a, b = np.array(a, float), np.array(b, float); pic = self._flat(colour)
        for side, d in SIDES.items():
            ax = [i for i in range(3) if d[i]][0]; o = [i for i in range(3) if i != ax]; v = (b if d[ax] > 0 else a)[ax]
            q = np.zeros((4, 3)); q[:, ax] = v
            q[0, o[0]], q[0, o[1]], q[1, o[0]], q[1, o[1]], q[2, o[0]], q[2, o[1]], q[3, o[0]], q[3, o[1]] = a[o[0]], a[o[1]], b[o[0]], a[o[1]], b[o[0]], b[o[1]], a[o[0]], b[o[1]]
            face = 1.0 if d[1] > 0 else 0.5 if d[1] < 0 else 0.8 if d[2] else 0.6
            P.append(q[None].astype(np.float32)); UV.append(np.zeros((1, 4, 2), np.float32)); L.append(np.broadcast_to(np.asarray(light, np.float32) * face, (1, 4, 3)).copy()); T.append(np.array([pic], np.int32))

    def _flat(self, colour, _memo={}):
        if colour not in _memo:
            c = tuple(int(colour[i:i + 2], 16) for i in (0, 2, 4)); _memo[colour] = np.array([[c + (255,)]], np.uint8)
        return self._pic(_memo[colour])

    def _bed(self, x, y, z, spec, P, UV, L, T):
        colour = {'purple': '7a2f9e', 'red': 'a12722', 'white': 'e0e4e4', 'light_blue': '3aafd9', 'blue': '35399d', 'yellow': 'f8c527', 'magenta': 'bd44b3', 'cyan': '158991', 'lime': '70b919'}
        ident = spec.split('[')[0].split(':')[1]; c = colour.get(ident[:-4], '8a7ab8')
        head = 'part=head' in spec; way = (re.search(r'facing=(\w+)', spec) or [0, 'north'])[1]; dx, _, dz = SIDES[way]
        i = tuple(np.array((x, y, z)) - self.lo); l = self._shade(np.array([self.light[i]]), np.array([self.sky[i]]), np.array([1.0]))[0]
        self._box((x, y + 0.19, z), (x + 1, y + 0.56, z + 1), c, l, P, UV, L, T)
        if head:
            cx, cz = x + 0.5 + dx * 0.25, z + 0.5 + dz * 0.25; hx, hz = (0.25, 0.44) if dx else (0.44, 0.25)
            self._box((cx - hx, y + 0.56, cz - hz), (cx + hx, y + 0.63, cz + hz), 'e8e8ee', l, P, UV, L, T)
        self._box((x + 0.02, y, z + 0.02), (x + 0.2, y + 0.19, z + 0.2), '6b4a2a', l, P, UV, L, T); self._box((x + 0.8, y, z + 0.8), (x + 0.98, y + 0.19, z + 0.98), '6b4a2a', l, P, UV, L, T)

    def creature(self, dumped, textures, at, yaw=0.0, scale=1.0, pose=None):
        """A creature out of tools/preview/Dump.java: its model at a spot, turned as the game turns one with this yaw."""
        import json, render as R
        d = json.load(open(dumped)) if isinstance(dumped, str) else dumped
        qs = R.quads(d['model'], None if pose is None else d['poses'][pose] if not isinstance(d['poses'], list) or isinstance(pose, int) else pose)
        a = math.radians(180.0 - yaw); c, s = math.cos(a), math.sin(a)
        P, UV, L, T = [self.P], [self.UV], [self.L], [self.T]
        for k, tex in enumerate(textures):
            t = np.asarray(tex.convert('RGBA')); pic = self._pic(t)
            for p, uv in qs:
                q = p * scale / 16.0
                w = np.c_[-q[:, 0], 1.501 * scale - q[:, 1], q[:, 2]]
                w = np.c_[w[:, 0] * c + w[:, 2] * s, w[:, 1], -w[:, 0] * s + w[:, 2] * c] + np.array(at)
                n = np.cross(w[1] - w[0], w[2] - w[0]); n = n / (np.linalg.norm(n) + 1e-9)
                l = 1.0 if k else min(1.0, 0.62 + 0.24 * abs(n[1]) + 0.14 * abs(n[0]))
                P.append((w + n * 0.002 * k)[None].astype(np.float32)); UV.append(uv[None].astype(np.float32)); L.append(np.full((1, 4, 3), l * (0.80 if not k else 1.0), np.float32)); T.append(np.array([pic], np.int32))
        self.P, self.UV, self.L, self.T = [np.concatenate(q) for q in (P, UV, L, T)]

    def photo(self, path, eye, at, size=(1280, 720), fov=56.0, sky='plane', ss=2):
        W, H = size[0] * ss, size[1] * ss
        eye, at = np.array(eye, float), np.array(at, float)
        z = at - eye; z /= np.linalg.norm(z); x = np.cross(z, (0, 1, 0)); x /= np.linalg.norm(x); y = np.cross(x, z); M = np.stack([x, y, z])
        f = H * 0.5 / math.tan(math.radians(fov) / 2)
        col = _sky(W, H, M, f, sky); zb = np.full(W * H, 1e9, np.float32)
        V = ((self.P - eye.astype(np.float32)) @ M.T.astype(np.float32)).astype(np.float32)
        px = np.concatenate(self.px); info = np.array(self.at, np.int64) * np.array([1, 1, 1])
        far = V[:, :, 2].mean(1)
        args = lambda q: (ctypes.c_void_p(q.ctypes.data))
        for pas, order in ((0, np.argsort(far)), (1, np.argsort(-far))):
            v, u, l, t = [np.ascontiguousarray(q[order]) for q in (V, self.UV, self.L, self.T)]
            RASTER.fill(W, H, args(zb), args(col), len(t), args(v), args(u), args(l), args(t), args(px), args(info), ctypes.c_float(f), pas)
        im = np.clip(col.reshape(H, W, 3), 0, 255).astype(np.uint8)
        im = Image.fromarray(im)
        if ss > 1:
            im = im.resize(size, Image.BOX)
        if path:
            im.save(path)
        return im


def _sky(W, H, M, f, kind):
    gx, gy = np.meshgrid((np.arange(W) + 0.5 - W / 2) / f, (H / 2 - np.arange(H) - 0.5) / f)
    d = np.stack([gx, gy, np.ones_like(gx)], -1) @ M; d /= np.linalg.norm(d, axis=-1, keepdims=True)
    e = np.degrees(np.arcsin(np.clip(d[..., 1], -1, 1)))
    stops = {'plane': ((-90, '0c0628'), (-20, '1c0f50'), (-4, '3a1c86'), (2, '6a35b0'), (14, '4a2aa0'), (40, '241a72'), (90, '161250')), 'dark': ((-90, '050409'), (90, '0a0812'))}[kind]
    xs = [s[0] for s in stops]; cs = np.array([[int(s[1][i:i + 2], 16) for i in (0, 2, 4)] for s in stops], float)
    c = np.stack([np.interp(e, xs, cs[:, i]) for i in range(3)], -1)
    if kind == 'plane':
        m = np.array([0.45, 0.62, 0.64]); m /= np.linalg.norm(m); a = np.degrees(np.arccos(np.clip(d @ m, -1, 1)))
        c += np.clip(1 - a / 60, 0, 1)[..., None] ** 2 * np.array([70, 60, 90]); c = np.where((a < 14)[..., None], np.array([243, 238, 214.0]), c)
    return c.astype(np.float32).reshape(-1).copy()


def read(path):
    out = []
    for line in open(path):
        p = line.split(None, 3)
        if len(p) == 4:
            out.append((int(p[0]), int(p[1]), int(p[2]), p[3].strip()))
    return out


if __name__ == '__main__':
    v = [float(q) for q in sys.argv[3:9]]
    Scene(read(sys.argv[1])).photo(sys.argv[2], v[:3], v[3:])
