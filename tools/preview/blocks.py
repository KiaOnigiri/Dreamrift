"""Draws a thing built of blocks without the game: reads block states, their models and textures (the mod's and the game's own) and paints
them from a corner, above. Not part of the mod; a way to look at what the builders build.
    python3 tools/preview/blocks.py structure.json out.png [yaw] [pitch] [px]
structure.json: {"name": ..., "blocks": [[x, y, z, "ns:id[prop=value,...]"], ...]}"""
import json, math, os, re, sys
import numpy as np
from PIL import Image

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..')
MOD = os.path.join(ROOT, 'src', 'main', 'resources', 'assets')
VANILLA = os.environ.get('VANILLA', os.path.join(ROOT, 'build', 'vanilla', 'assets'))      # the assets of the game's own jar, unpacked
_json, _tex, _model, _state = {}, {}, {}, {}
SEE_THROUGH = ('glass', 'glaze', 'leaves', 'bridge', 'water', 'ice', 'gap', 'snare', 'loop')

def _path(kind, ident, ext):
    ns, name = ident.split(':') if ':' in ident else ('minecraft', ident)
    for base in (MOD, VANILLA):
        p = os.path.join(base, ns, kind, name + ext)
        if os.path.exists(p):
            return p
    return None

def load_json(kind, ident):
    key = (kind, ident)
    if key not in _json:
        p = _path(kind, ident, '.json')
        _json[key] = json.load(open(p)) if p else None
    return _json[key]

def texture(ident):
    if ident not in _tex:
        p = _path('textures', ident, '.png')
        if p is None:
            _tex[ident] = None
        else:
            im = Image.open(p).convert('RGBA')
            if im.height > im.width:
                im = im.crop((0, 0, im.width, im.width))                 # the first frame of a moving picture
            _tex[ident] = np.asarray(im, dtype=np.float64) / 255.0
    return _tex[ident]

def model(ident):
    if ident in _model:
        return _model[ident]
    textures, elements, name = {}, None, ident
    while name:
        m = load_json('models', name)
        if m is None:
            break
        for k, v in m.get('textures', {}).items():
            textures.setdefault(k, v)
        if elements is None and 'elements' in m:
            elements = m['elements']
        name = m.get('parent')
    def tex(v):
        seen = 0
        while v and v.startswith('#') and seen < 8:
            v = textures.get(v[1:]); seen += 1
        return v
    quads = []
    for el in elements or []:
        x1, y1, z1 = el['from']; x2, y2, z2 = el['to']
        corners = {'up': [(x1, y2, z1), (x2, y2, z1), (x1, y2, z2)], 'down': [(x1, y1, z2), (x2, y1, z2), (x1, y1, z1)],
                   'north': [(x2, y2, z1), (x1, y2, z1), (x2, y1, z1)], 'south': [(x1, y2, z2), (x2, y2, z2), (x1, y1, z2)],
                   'west': [(x1, y2, z1), (x1, y2, z2), (x1, y1, z1)], 'east': [(x2, y2, z2), (x2, y2, z1), (x2, y1, z2)]}
        default = {'up': [x1, z1, x2, z2], 'down': [x1, 16 - z2, x2, 16 - z1], 'north': [16 - x2, 16 - y2, 16 - x1, 16 - y1], 'south': [x1, 16 - y2, x2, 16 - y1],
                   'west': [z1, 16 - y2, z2, 16 - y1], 'east': [16 - z2, 16 - y2, 16 - z1, 16 - y1]}
        rot = el.get('rotation')
        for side, face in el.get('faces', {}).items():
            t = tex(face.get('texture'))
            t = texture(t) if t else None
            if t is None:
                continue
            u1, v1, u2, v2 = face.get('uv', default[side])
            uv = [(u1, v1), (u2, v1), (u1, v2), (u2, v2)]
            r = face.get('rotation', 0) // 90
            order = [[0, 1, 2], [2, 0, 3], [3, 2, 1], [1, 3, 0]][r % 4]       # the picture turned on the face
            p = np.array(corners[side], dtype=np.float64)
            if rot:
                a = math.radians(rot['angle']); o = np.array(rot['origin'], dtype=np.float64); c, s = math.cos(a), math.sin(a)
                q = p - o
                if rot['axis'] == 'y':
                    q = np.c_[q[:, 0] * c + q[:, 2] * s, q[:, 1], -q[:, 0] * s + q[:, 2] * c]
                elif rot['axis'] == 'x':
                    q = np.c_[q[:, 0], q[:, 1] * c - q[:, 2] * s, q[:, 1] * s + q[:, 2] * c]
                else:
                    q = np.c_[q[:, 0] * c - q[:, 1] * s, q[:, 0] * s + q[:, 1] * c, q[:, 2]]
                p = q + o
            quads.append((p / 16.0, np.array([uv[i] for i in order]) / 16.0, t, side, 'cullface' in face and (x1, y1, z1, x2, y2, z2) == (0, 0, 0, 16, 16, 16)))
    full = bool(elements) and len(elements) == 1 and elements[0]['from'] == [0, 0, 0] and elements[0]['to'] == [16, 16, 16]
    _model[ident] = (quads, full)
    return _model[ident]

def _matches(when, props):
    if 'OR' in when:
        return any(_matches(w, props) for w in when['OR'])
    if 'AND' in when:
        return all(_matches(w, props) for w in when['AND'])
    return all(str(props.get(k, '')) in str(v).split('|') for k, v in when.items())

def state(spec):
    """The models a block state is drawn with: [(model, x turn, y turn)]."""
    if spec in _state:
        return _state[spec]
    m = re.match(r'([a-z0-9_:./]+)(?:\[(.*)\])?$', spec)
    ident, props = m.group(1), dict(kv.split('=') for kv in m.group(2).split(',')) if m and m.group(2) else {}
    bs = load_json('blockstates', ident)
    out = []
    def take(v):
        v = v[0] if isinstance(v, list) else v
        out.append((v['model'], v.get('x', 0), v.get('y', 0)))
    if bs and 'variants' in bs:
        for key, v in bs['variants'].items():
            if key == '' or all(props.get(kv.split('=')[0]) == kv.split('=')[1] for kv in key.split(',')):
                take(v)
                break
    elif bs and 'multipart' in bs:
        for part in bs['multipart']:
            if 'when' not in part or _matches(part['when'], props):
                take(part['apply'])
    _state[spec] = (out, ident)
    return _state[spec]

def _turn(p, x, y):
    q = p - 0.5
    if x:
        a = math.radians(-x); c, s = math.cos(a), math.sin(a)
        q = np.c_[q[:, 0], q[:, 1] * c - q[:, 2] * s, q[:, 1] * s + q[:, 2] * c]
    if y:
        a = math.radians(-y); c, s = math.cos(a), math.sin(a)
        q = np.c_[q[:, 0] * c + q[:, 2] * s, q[:, 1], -q[:, 0] * s + q[:, 2] * c]
    return q + 0.5

NEXT = {'up': (0, 1, 0), 'down': (0, -1, 0), 'north': (0, 0, -1), 'south': (0, 0, 1), 'west': (-1, 0, 0), 'east': (1, 0, 0)}

def draw(blocks, yaw=35.0, pitch=32.0, px=12, bg=(46, 42, 66, 255), limit=None):
    solid = set()
    resolved = []
    for x, y, z, spec in blocks:
        models, ident = state(spec)
        full = len(models) == 1 and model(models[0][0])[1] and not any(k in ident for k in SEE_THROUGH)
        if full:
            solid.add((x, y, z))
        resolved.append((x, y, z, models, full))
    a, b = math.radians(-yaw), math.radians(-pitch)     # a positive pitch looks down from above
    view = np.array([[1, 0, 0], [0, math.cos(b), -math.sin(b)], [0, math.sin(b), math.cos(b)]]) @ np.array([[math.cos(a), 0, math.sin(a)], [0, 1, 0], [-math.sin(a), 0, math.cos(a)]])
    faces = []
    for x, y, z, models, full in resolved:
        for name, tx, ty in models:
            for p, uv, t, side, _ in model(name)[0]:
                if full and not tx and not ty:
                    d = NEXT[side]
                    if (x + d[0], y + d[1], z + d[2]) in solid:
                        continue
                q = _turn(p, tx, ty) if (tx or ty) else p
                w = (view @ (q + np.array([x, y, z])).T).T
                n = np.cross(w[1] - w[0], w[2] - w[0])
                normal = np.cross(q[1] - q[0], q[2] - q[0]); nn = np.linalg.norm(normal)
                if np.dot(np.cross(p[1] - p[0], p[2] - p[0]), NEXT[side]) < 0:
                    normal = -normal                                           # outwards, whichever way the picture lies
                if nn > 1e-9 and (view @ normal)[2] >= -1e-9:
                    continue                                                   # a side seen from behind is not drawn, as in the game
                light = 1.0
                if nn > 1e-9:
                    normal = normal / nn
                    light = 0.5 + 0.5 * abs(normal[1]) if normal[1] < -0.5 else 1.0 if normal[1] > 0.5 else 0.8 if abs(normal[2]) > abs(normal[0]) else 0.62
                faces.append((w, uv, t, light))
    if not faces:
        return Image.new('RGBA', (64, 64), bg)
    allp = np.concatenate([np.vstack([w, w[1] + w[2] - w[0]]) for w, _, _, _ in faces])
    lo, hi = allp.min(0), allp.max(0)
    if limit:
        px = max(2, min(px, int(limit / max(hi[0] - lo[0], hi[1] - lo[1], 1))))
    W, H = int((hi[0] - lo[0]) * px) + 2 * px, int((hi[1] - lo[1]) * px) + 2 * px
    col = np.zeros((H, W, 3)); col[:, :] = np.array(bg[:3]) / 255.0
    zb = np.full((H, W), 1e9)
    for w, uv, t, light in faces:
        s = np.empty((3, 2))
        s[:, 0] = (hi[0] - w[:, 0]) * px + px                     # (looking along z with y up, x runs to the left)
        s[:, 1] = (hi[1] - w[:, 1]) * px + px
        e1, e2 = s[1] - s[0], s[2] - s[0]
        det = e1[0] * e2[1] - e1[1] * e2[0]
        if abs(det) < 1e-6:
            continue
        c4 = s[1] + s[2] - s[0]
        xs, ys = [s[0, 0], s[1, 0], s[2, 0], c4[0]], [s[0, 1], s[1, 1], s[2, 1], c4[1]]
        x0, x1 = int(max(0, math.floor(min(xs)))), int(min(W, math.ceil(max(xs)) + 1))
        y0, y1 = int(max(0, math.floor(min(ys)))), int(min(H, math.ceil(max(ys)) + 1))
        if x0 >= x1 or y0 >= y1:
            continue
        gx, gy = np.meshgrid(np.arange(x0, x1) + 0.5, np.arange(y0, y1) + 0.5)
        dx, dy = gx - s[0, 0], gy - s[0, 1]
        fa = (dx * e2[1] - dy * e2[0]) / det
        fb = (dy * e1[0] - dx * e1[1]) / det
        inside = (fa >= 0) & (fa <= 1) & (fb >= 0) & (fb <= 1)
        zz = w[0, 2] + fa * (w[1, 2] - w[0, 2]) + fb * (w[2, 2] - w[0, 2])
        u = uv[0, 0] + fa * (uv[1, 0] - uv[0, 0]) + fb * (uv[2, 0] - uv[0, 0])
        v = uv[0, 1] + fa * (uv[1, 1] - uv[0, 1]) + fb * (uv[2, 1] - uv[0, 1])
        th, tw = t.shape[:2]
        c = t[np.clip((v * th).astype(int), 0, th - 1), np.clip((u * tw).astype(int), 0, tw - 1)]
        sz, sc = zb[y0:y1, x0:x1], col[y0:y1, x0:x1]
        ok = inside & (c[..., 3] > 0.1) & (zz < sz)
        al = c[..., 3:4]
        new = sc * (1 - al) + c[..., :3] * light * al
        sc[ok] = new[ok]
        hard = ok & (c[..., 3] > 0.6)
        sz[hard] = zz[hard]
    return Image.fromarray((np.clip(col, 0, 1) * 255).astype(np.uint8), 'RGB')

def clean(spec):
    """Block{dreamrift:dreamstone}[a=b] as the game prints a state -> dreamrift:dreamstone[a=b]"""
    m = re.match(r'Block\{([^}]+)\}(\[.*\])?', spec)
    return (m.group(1) + (m.group(2) or '')) if m else spec

if __name__ == '__main__':
    d = json.load(open(sys.argv[1]))
    blocks = [(b[0], b[1], b[2], clean(b[3])) for b in d['blocks']]
    yaw = float(sys.argv[3]) if len(sys.argv) > 3 else 35.0
    pitch = float(sys.argv[4]) if len(sys.argv) > 4 else 32.0
    draw(blocks, yaw, pitch, int(sys.argv[5]) if len(sys.argv) > 5 else 12).save(sys.argv[2])
