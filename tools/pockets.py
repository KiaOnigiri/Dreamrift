"""How the things that are shown as blocks lie in a slot: a small one as large as the slot allows and in its middle, turned so that its best side is seen. Called at the
end of gen_data.py; reads the boxes of the models, writes only the turn, the place and the size for the slot, and leaves alone what has a display of its own."""
import glob, json, math, os

YAW = {'spinning_wheel': 135}
WIDE, MOST = 15.2, 1.1                                                             # how many of the sixteen pixels it takes at most; the largest scale (the game's own is 0.625)


def _elements(models, name):
    while name and name.startswith('dreamrift:'):
        p = os.path.join(models, name.split(':')[1] + '.json')
        if not os.path.exists(p):
            return None
        m = json.load(open(p, encoding='utf-8'))
        if 'elements' in m:
            return m['elements']
        name = m.get('parent')
    return None


def _corners(el):
    a, b, r = el['from'], el['to'], el.get('rotation')
    for x in (a[0], b[0]):
        for y in (a[1], b[1]):
            for z in (a[2], b[2]):
                p = [x, y, z]
                if r:
                    o, t = r['origin'], math.radians(r['angle'])
                    c, s = math.cos(t), math.sin(t)
                    q = [p[i] - o[i] for i in range(3)]
                    q = {'x': [q[0], q[1] * c - q[2] * s, q[1] * s + q[2] * c], 'y': [q[0] * c + q[2] * s, q[1], -q[0] * s + q[2] * c],
                         'z': [q[0] * c - q[1] * s, q[0] * s + q[1] * c, q[2]]}[r['axis']]
                    p = [q[i] + o[i] for i in range(3)]
                yield p


def _seen(points, yaw):
    """Where the points of a model come on the slot: turned about, then tipped towards the one who looks."""
    a, t = math.radians(yaw), math.radians(30)
    out = []
    for x, y, z in points:
        x, y, z = x - 8, y - 8, z - 8
        x, z = x * math.cos(a) + z * math.sin(a), -x * math.sin(a) + z * math.cos(a)
        out.append((x, y * math.cos(t) - z * math.sin(t)))
    return out


def fit(assets):
    models, n = os.path.join(assets, 'models'), 0
    for path in sorted(glob.glob(os.path.join(models, 'item', '*.json'))):
        m = json.load(open(path, encoding='utf-8'))
        if set(m) - {'parent'} or not m.get('parent', '').startswith('dreamrift:block/'):
            continue
        els = _elements(models, m['parent'])
        if not els:
            continue
        name = os.path.basename(path)[:-5]
        yaw = YAW.get(name, 225)
        pts = _seen([p for el in els for p in _corners(el)], yaw)
        x0, x1, y0, y1 = min(p[0] for p in pts), max(p[0] for p in pts), min(p[1] for p in pts), max(p[1] for p in pts)
        k = min(MOST, WIDE / max(x1 - x0, y1 - y0))
        if k < 0.66 and yaw == 225:
            continue                                                               # it fills its slot as it is
        m['display'] = {'gui': {'rotation': [30, yaw, 0], 'translation': [round(-(x0 + x1) / 2 * k, 2), round(-(y0 + y1) / 2 * k, 2), 0], 'scale': [round(k, 3)] * 3}}
        json.dump(m, open(path, 'w', encoding='utf-8'), indent=2, ensure_ascii=False)
        n += 1
    return n


if __name__ == '__main__':
    print(fit(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources', 'assets', 'dreamrift')), 'things laid in their slots')
