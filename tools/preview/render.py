"""Draws an entity model with its texture without the game: tools/preview/Dump.java gives the geometry, this paints it.
Not part of the mod; a way to look at textures and poses quickly."""
import json, math, sys
import numpy as np
from PIL import Image

def rx(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[1, 0, 0, 0], [0, c, -s, 0], [0, s, c, 0], [0, 0, 0, 1.0]])
def ry(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[c, 0, s, 0], [0, 1, 0, 0], [-s, 0, c, 0], [0, 0, 0, 1.0]])
def rz(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[c, -s, 0, 0], [s, c, 0, 0], [0, 0, 1, 0], [0, 0, 0, 1.0]])
def tr(x, y, z):
    m = np.eye(4); m[0, 3], m[1, 3], m[2, 3] = x, y, z
    return m
def sc(x, y, z):
    return np.diag([x, y, z, 1.0])

HIDE = set()        # names of parts not to draw, beside a player's ear and cloak

def quads(model, pose=None, m=None, out=None):
    """All quads of the model in model space, each as (4x3 positions, 4x2 uv)."""
    if m is None:
        m = np.eye(4); out = []
    p = pose if pose is not None else model
    if not p['visible'] or model['name'] in ('ear', 'cloak') or model['name'] in HIDE:      # a player's model has these, and does not draw them itself
        return out
    m = m @ tr(*p['pivot']) @ rz(p['rot'][2]) @ ry(p['rot'][1]) @ rx(p['rot'][0]) @ sc(*p['scale'])
    for q in model['quads']:
        a = np.array(q)
        pos = (m @ np.c_[a[:, :3], np.ones(len(a))].T).T[:, :3]
        out.append((pos, a[:, 3:5]))
    for i, c in enumerate(model['children']):
        quads(c, pose['children'][i] if pose is not None else None, m, out)
    return out

def draw(qs, textures, yaw=-35.0, pitch=18.0, px=6, size=None, centre=None, bg=(46, 42, 66, 255), extra=None, light=True):
    """textures: list of (image, fullbright). Returns an RGBA image."""
    view = rx(math.radians(-pitch)) @ ry(math.radians(-yaw)) @ np.diag([-1.0, -1.0, 1.0, 1.0]) @ tr(0, -24.0, 0)
    pts = [((view @ np.c_[p, np.ones(4)].T).T[:, :3], uv) for p, uv in qs]
    allp = np.concatenate([p for p, _ in pts]) if pts else np.zeros((1, 3))
    lo, hi = allp.min(0), allp.max(0)
    if centre is None:
        centre = ((lo[0] + hi[0]) / 2, (lo[1] + hi[1]) / 2)
    if size is None:
        size = (int((hi[0] - lo[0]) * px + 4 * px), int((hi[1] - lo[1]) * px + 4 * px))
    W, H = size
    col = np.zeros((H, W, 4), dtype=np.float64); col[:, :] = np.array(bg) / 255.0
    zb = np.full((H, W), 1e9)
    lightdir = np.array([-0.35, 0.8, -0.5]); lightdir /= np.linalg.norm(lightdir)
    # the skin first, what is solid in it before what is clear, and the clear from the far to the near, as the game sorts it (both hide what is drawn later behind
    # them); then the layers that shine,
    # whose light is added to what lies under them
    jobs = []
    for ti, (tex, bright) in enumerate(textures):
        t = np.asarray(tex.convert('RGBA'), dtype=np.float64) / 255.0
        if bright:
            jobs.append((t, pts, 'glow'))
            continue
        jobs.append((t, pts, 'solid'))
        if ((t[..., 3] > 0.1) & (t[..., 3] < 0.97)).any():
            jobs.append((t, sorted(pts, key=lambda q: -q[0][:, 2].mean()), 'clear'))
    for t, some, how in jobs:
        th, tw = t.shape[:2]
        for p, uv in some:
            s = np.empty((4, 2))
            s[:, 0] = (centre[0] - p[:, 0]) * px + W / 2              # (looking along z with y up, x runs to the left)
            s[:, 1] = -(p[:, 1] - centre[1]) * px + H / 2
            e1, e2 = s[1] - s[0], s[3] - s[0]
            det = e1[0] * e2[1] - e1[1] * e2[0]
            if abs(det) < 1e-6:
                continue
            x0, x1 = int(max(0, math.floor(s[:, 0].min()))), int(min(W, math.ceil(s[:, 0].max()) + 1))
            y0, y1 = int(max(0, math.floor(s[:, 1].min()))), int(min(H, math.ceil(s[:, 1].max()) + 1))
            if x0 >= x1 or y0 >= y1:
                continue
            gx, gy = np.meshgrid(np.arange(x0, x1) + 0.5, np.arange(y0, y1) + 0.5)
            dx, dy = gx - s[0, 0], gy - s[0, 1]
            a = (dx * e2[1] - dy * e2[0]) / det
            b = (dy * e1[0] - dx * e1[1]) / det
            inside = (a >= 0) & (a <= 1) & (b >= 0) & (b <= 1)
            z = p[0, 2] + a * (p[1, 2] - p[0, 2]) + b * (p[3, 2] - p[0, 2])
            u = uv[0, 0] + a * (uv[1, 0] - uv[0, 0]) + b * (uv[3, 0] - uv[0, 0])
            v = uv[0, 1] + a * (uv[1, 1] - uv[0, 1]) + b * (uv[3, 1] - uv[0, 1])
            ui = np.clip((u * tw).astype(int), 0, tw - 1); vi = np.clip((v * th).astype(int), 0, th - 1)
            c = t[vi, ui]
            n = np.cross(p[1] - p[0], p[3] - p[0]); nn = np.linalg.norm(n)
            shade = 1.0
            if light and how != 'glow' and nn > 1e-9:
                n = n / nn
                if n[2] > 0:
                    n = -n
                shade = 0.62 + 0.38 * max(0.0, float(n @ lightdir)) + 0.12 * max(0.0, float(n[1]))
                shade = min(1.0, shade)
            sub_z = zb[y0:y1, x0:x1]; sub_c = col[y0:y1, x0:x1]
            al = c[..., 3:4]
            if how == 'glow':
                ok = inside & (z < sub_z + 1e-3)
                sub_c[ok] = np.concatenate([np.minimum(1.0, sub_c[..., :3] + c[..., :3]), np.ones_like(al)], -1)[ok]
                continue
            clear = (c[..., 3] <= 0.97)
            ok = inside & (c[..., 3] > 0.1) & (z < sub_z - 1e-6) & (clear if how == 'clear' else ~clear)
            new = np.concatenate([sub_c[..., :3] * (1 - al) + c[..., :3] * shade * al, np.ones_like(al)], -1)
            sub_c[ok] = new[ok]
            sub_z[ok] = z[ok]
    return Image.fromarray((np.clip(col, 0, 1) * 255).astype(np.uint8), 'RGBA')

def turnaround(model_json, textures, pose=None, px=6, views=((-35, 18), (145, 18)), bg=(46, 42, 66, 255)):
    d = json.load(open(model_json)) if isinstance(model_json, str) else model_json
    p = d['poses'][pose] if pose is not None else None
    qs = quads(d['model'], p)
    ims = [draw(qs, textures, yaw=y, pitch=pt, px=px, bg=bg) for y, pt in views]
    W = sum(i.width for i in ims); H = max(i.height for i in ims)
    out = Image.new('RGBA', (W, H), bg)
    x = 0
    for i in ims:
        out.paste(i, (x, (H - i.height) // 2)); x += i.width
    return out

def strip(model_json, textures, poses=None, px=5, yaw=-35, pitch=14, bg=(46, 42, 66, 255), cols=None):
    """The same model in several poses, drawn to one scale in one row (or rows of cols)."""
    d = json.load(open(model_json)) if isinstance(model_json, str) else model_json
    poses = range(len(d['poses'])) if poses is None else poses
    sets = [quads(d['model'], d['poses'][i]) for i in poses]
    view = rx(math.radians(-pitch)) @ ry(math.radians(-yaw)) @ np.diag([-1.0, -1.0, 1.0, 1.0]) @ tr(0, -24.0, 0)
    allp = np.concatenate([(view @ np.c_[p, np.ones(4)].T).T[:, :3] for qs in sets for p, _ in qs])
    lo, hi = allp.min(0), allp.max(0)
    size = (int((hi[0] - lo[0]) * px) + 2 * px, int((hi[1] - lo[1]) * px) + 2 * px)
    centre = ((lo[0] + hi[0]) / 2, (lo[1] + hi[1]) / 2)
    ims = [draw(qs, textures, yaw=yaw, pitch=pitch, px=px, size=size, centre=centre, bg=bg) for qs in sets]
    cols = cols or len(ims)
    rows = (len(ims) + cols - 1) // cols
    out = Image.new('RGBA', (size[0] * cols, size[1] * rows), bg)
    for k, i in enumerate(ims):
        out.paste(i, ((k % cols) * size[0], (k // cols) * size[1]))
    return out

if __name__ == '__main__':
    # render.py model.json out.png texture.png [glow.png ...]
    tex = [(Image.open(sys.argv[3]), False)] + [(Image.open(a), True) for a in sys.argv[4:]]
    turnaround(sys.argv[1], tex).save(sys.argv[2])
