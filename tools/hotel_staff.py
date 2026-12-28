"""The staff of the house: the Porter, the bellhop, the Liftman, the cart, the Paperer. hotel_mobs.py runs this file; each is painted as one body on its model in
hotel/client/HotelModels.java, the light and the folds running on from one box into the next."""
import numpy as np
from form import noise3
from tone import tones, at, blend
from skin import _smooth

NIGHTBLUE = Stuff(('04050c', '080b1b', '0e142c', '161e40', '1f2b55', '2d3b6b', '435487', '6b7fab'), n=22, round=0.55, contrast=1.0, grain=(3.0, 0.045), rise=0.12, shade=0.34, lift=-0.05, rim=0.03)
BELL = Stuff(('1d0d03', '46260a', '774812', 'a9741e', 'd4a238', 'efc95e', 'fbe69a', 'fffce6'), n=26, round=0.92, contrast=1.22, grain=None, rise=0.0, shade=0.30, lift=-0.02)
GILT = Stuff(('2a1404', '5c360a', '91611a', 'bd8c2c', 'dfb548', 'f4d97e', 'fff4c4'), n=20, round=0.6, contrast=1.2, grain=None, rise=0.03, shade=0.26, lift=0.02)
KID = Stuff(('6e6878', '98929e', 'bdb8bf', 'dad6d8', 'eeebe8', 'fbf9f4'), n=18, round=0.70, contrast=1.0, grain=(2.0, 0.02), rise=0.04, shade=0.28, lift=0.08)
LACQUER = Stuff(('020204', '07070b', '101016', '1d1d26', '33333f', '56566a', '9090a8'), n=20, round=0.55, contrast=1.3, grain=None, rise=0.04, shade=0.25, lift=0.0)
VOID = Stuff(('000001', '030207', '07050c'), n=5, round=0.2, contrast=0.4, grain=None, rise=0.0, shade=0.2, lift=-0.1, solid=False)
IVORY = ('5a3f22', '96713e', 'c9a668', 'e8d3a0', 'f8eecb', 'fffcee')
PLUM_ = Stuff(('12020a', '2a0814', '4a1122', '6e1d30', '943245', 'b8545f', 'd88a88'), n=22, round=0.5, contrast=1.05, grain=(3.0, 0.045), rise=0.12, shade=0.32, lift=0.0, rim=0.03)
HIDE_ = Stuff(('170904', '321a0b', '542f16', '784822', '9c6635', 'bf8a54', 'dfb685'), n=22, round=0.32, contrast=1.05, grain=(2.4, 0.07), rise=0.10, shade=0.34, lift=0.0, rim=0.04)
MOSSY = HIDE_.but(ramp=('04100b', '0b2217', '153a28', '225540', '38745a', '5b987c', '90c0a8'), n=22)
WINEHIDE = HIDE_.but(ramp=('14030a', '300a14', '521420', '762330', '9a3c44', 'bc6462', 'dc9a8e'), n=22)
BLUEHIDE = HIDE_.but(ramp=('060a18', '101b36', '1c3056', '2c4a78', '466a9a', '6f92ba', 'a6c0d8'), n=22)

G_ = lambda t: tone(BRASS, max(0, min(9.5, t)))
TEETH = Stuff(IVORY, n=16, round=0.3, contrast=0.6, grain=None, rise=0, shade=0.12, solid=False)

def ivory(f):
    """Teeth: one even run of colour from the gum to the point, and nothing else."""
    A = tones(*IVORY, n=24)
    def one(t):
        n = int((t.part.split('.') + ['0'])[1]) % 2; up = t.part.startswith('low')
        k = (t.fh - 1 - t.fy if up else t.fy) if t.face not in ('top', 'bottom') else 0
        return at(A, min(1.0, 0.46 + 0.30 * n + 0.16 * k + (0.04 if t.face in ('front', 'top') else 0.0)))
    f.over(one, [n for n in f.geo if 'teeth' in n])


def dome(f, names, c, r, ramp):
    """What is round is lit as one round thing, whatever steps it is built of: c its middle (in the part), r its half sizes; and a window is seen in it."""
    A = tones(*ramp, n=30); L = np.array([-0.42, -0.80, -0.43]); L = L / np.linalg.norm(L); H = np.array([-0.40, -0.55, -0.73]); H = H / np.linalg.norm(H)
    def one(t):
        n = np.array([(t.lx - c[0]) / r[0] ** 2, (t.ly - c[1]) / r[1] ** 2, (t.lz - c[2]) / r[2] ** 2]); n = n / max(1e-6, np.linalg.norm(n))
        v = 0.44 + 0.42 * float(n @ L) + 0.50 * max(0.0, float(n @ H)) ** 26 + 0.16 * max(0.0, float(n @ np.array([0.80, 0.18, -0.57]))) ** 6
        return at(A, max(0.0, min(1.0, v + (0.035 if t.face == 'top' else 0.0))))
    f.over(one, names)

# ------------------------------------------------------------------------------------------------ the Porter
@mob
def porter():
    f = Form.read(J, 'Porter')
    f.lay('.*', NIGHTBLUE)
    f.lay(['left_hand', 'right_hand', 'left_finger', 'right_finger', 'left_tip', 'right_tip', 'left_thumb', 'right_thumb'], KID); f.lay(['left_fore.2', 'right_fore.2'], KID.but(round=0.4)); f.lay(r'neck\.1', KID.but(round=0.35, lift=0.10)); f.lay('neck$', VOID)
    f.lay('bow', PLUM_.but(lift=0.06, round=0.7)); f.lay(['left_epaulette', 'right_epaulette', 'cord', 'keys', 'key', 'watch', 'medals', r'torso\.3', r'torso\.4'], GILT); f.lay([r'left_fore\.1', r'right_fore\.1'], NIGHTBLUE.but(lift=0.03))
    f.lay(['left_foot', 'right_foot'], LACQUER.but(lift=0.03)); f.lay([r'left_shin\.1', r'right_shin\.1'], KID.but(lift=-0.06, round=0.4)); f.lay(['left_leg', 'right_leg', 'left_shin$', 'right_shin$'], NIGHTBLUE.but(lift=-0.06))
    f.lay(['head$', r'head\.1$'], LACQUER); f.lay(r'head\.2$', VOID); f.lay([r'head\.[3-9]', r'head\.1\d', 'knob'], BELL); f.lay('eyes', Stuff(('ffd070', 'fff2c0'), n=3, round=0, contrast=0, grain=None, rise=0, shade=0, solid=False))
    f.paint()
    shirt = tones('8e8a9c', 'c4c0ca', 'e9e5e2', 'fbf8f0', n=12)
    def dress(t):
        p = t.part.split('.')[0]; side = t.face not in ('top', 'bottom')
        if t.part in ('torso', 'torso.1') and t.face == 'front':
            x, v = abs(t.lx), (t.ly + 13.0) / 7.0                                       # 0 at the top of the chest, 1 where the coat shuts
            if t.part == 'torso.1' and x < 2.6 - v * 2.4:
                return at(shirt, 0.86 - v * 0.25 - (0.18 if x < 0.6 and t.fy % 2 else 0.0))
            if t.part == 'torso.1' and x < 0.9 and v > 0.85:
                return G_(7.0)
            if v > 1.0 and 1.4 < x < 2.6 and t.fy % 2 == 0:
                return G_(8.8 if t.lx < 0 else 7.2)                                     # two rows of buttons
            if v > 1.0 and x < 0.6:
                return -0.10
        if t.part == 'torso.3':
            return G_(5.5 if t.fy == 0 else 3.8) if side else None                      # the belt
        if p in ('left_lapel', 'right_lapel'):
            if t.face == 'front':
                inner = t.fx == (0 if p.startswith('left') else t.fw - 1)
                return at(tones('24060e', '521420', '86283a', 'b65866', n=12), 0.70 - t.fy * 0.05) if not inner else G_(7.0 - t.fy * 0.3)
        if p in ('left_leg', 'left_shin') and t.face == 'left' and t.fx in (1,) or p in ('right_leg', 'right_shin') and t.face == 'right' and t.fx in (1,):
            return G_(6.0 - t.y * 0.06) if not t.part.endswith('.1') else None           # braid down the seam
        if t.part in ('left_shin.1', 'right_shin.1') and t.face in ('left', 'right') and t.fx == 1:
            return (40, 36, 48, 255)                                                    # the buttons of the spats
        if t.part in ('left_fore.1', 'right_fore.1') and side:
            if t.fy in (0, 2):
                return G_(7.5 if t.fy == 0 else 4.8)
            return at(tones('24060e', '521420', '86283a', n=8), 0.6)
        if p in ('left_tail', 'right_tail', 'left_tail_b', 'right_tail_b', 'left_skirt', 'right_skirt'):
            last = p.endswith('_b') or p.endswith('skirt')
            if side and last and t.fy == t.fh - 1:
                return G_(5.6)
            if t.face == 'front' or p.endswith('skirt') and t.face == ('right' if p.startswith('left') else 'left'):
                return at(tones('1c040c', '46101e', '742434', '98434e', n=12), 0.66 - t.fy * 0.04)      # wine red inside
            if t.face == 'back' and p in ('left_tail', 'right_tail') and t.fy == 1 and t.fx == 2:
                return G_(8.0)
        if t.part in ('left_epaulette.1', 'right_epaulette.1') and side:
            return G_(7.4 - t.fy * 1.6) if t.fx % 2 == 0 else G_(3.4 - t.fy)             # the fringe
        if t.part in ('left_epaulette', 'right_epaulette') and t.face == 'top':
            return G_(8.8 if 0 < t.fx < t.fw - 1 and 0 < t.fy < t.fh - 1 and (t.fx + t.fy) % 2 == 0 else 6.2)
        if t.part.startswith('cord') and side:
            return G_(8.0 if (t.fy + t.fx) % 2 == 0 else 4.4)
        if t.part.startswith('medals') and t.face in ('front', 'left', 'right'):
            if t.part == 'medals':
                return (tone(DYE['red'], 6), tone(PAPER, 9), tone(DYE['light_blue'], 5))[t.fx % 3]
            return G_(8.5 if t.fy == 0 else 6.0)
        if p == 'keys':
            return 'clear' if t.fx == 1 and t.fy == 1 and t.face in ('front', 'back') else None      # a ring
        return None
    f.over(dress)
    # the bell: lit as one dome; a dark lip, a line cut round it, and the light of a window on its shoulder
    dome(f, [n for n in f.names(r'head\.\d') if int(n.split('.')[1]) >= 3], (0, -2.4, 0), (5.2, 6.4, 5.2), ('1d0d03', '46260a', '774812', 'a9741e', 'd4a238', 'efc95e', 'fbe69a', 'fffce6'))
    dome(f, ['knob.1', 'knob.2'], (0, -2.0, 0), (1.7, 1.4, 1.7), ('3a1c06', '774812', 'b8842a', 'e6bc50', 'fbe69a', 'fffce6'))
    def bell(t):
        side = t.face not in ('top', 'bottom')
        if t.part == 'head.2':
            return (3, 2, 5, 255) if side else None
        if t.part in ('head.3', 'head.4', 'head.5'):
            if t.face == 'bottom':
                return (12, 7, 4, 255)
            if side and t.fy == t.fh - 1:
                return -0.15                                                             # the lip
        if t.part in ('head.6', 'head.7', 'head.8') and side and t.fy == t.fh - 1:
            return -0.055                                                                # the line
        return None
    f.over(bell)
    flat_on(f, 'watch', 'front', [(x, y) for x in range(3) for y in range(3)], (244, 238, 220, 255)); flat_on(f, 'watch', 'front', [(1, 1), (1, 0), (2, 1)], (34, 22, 28, 255))
    f.save('entity/hotel_porter.png')
    g = Image.new('RGBA', (f.w, f.h), (0, 0, 0, 0))
    for n in ('eyes', 'eyes.1'):
        for face in FACES_:
            x0, y0, w, h = f.faces(n)[face]
            for y in range(h):
                for x in range(w):
                    g.putpixel((x0 + x, y0 + y), (214, 150, 62, 255))
    save(g, 'entity/hotel_porter_eyes.png')

FACES_ = ('front', 'back', 'left', 'right', 'top', 'bottom')

# ------------------------------------------------------------------------------------------------ brass on the corners of a case
def corners(f, name, faces=('front', 'back', 'right', 'left')):
    for face in faces:
        x0, y0, w, h = f.faces(name)[face]
        for x, y, t in ((0, 0, 8), (1, 0, 7), (0, 1, 7), (w - 1, 0, 7), (w - 2, 0, 6), (w - 1, 1, 5), (0, h - 1, 5), (1, h - 1, 4), (0, h - 2, 6), (w - 1, h - 1, 3), (w - 2, h - 1, 4), (w - 1, h - 2, 4)):
            f.px[x0 + x, y0 + y] = G_(t)

# ------------------------------------------------------------------------------------------------ the bellhop
def label(f, n, face, x, y, rows_, pal):
    """A label stuck on a case, drawn row by row."""
    x0, y0, w, h = f.faces(n)[face]
    for j, row in enumerate(rows_):
        for i, ch in enumerate(row):
            if ch != '.' and x + i < w and y + j < h:
                f.px[x0 + x + i, y0 + y + j] = pal[ch]

def seam(f, n, y):
    """Where a case opens: a dark line all round, and a light one under it."""
    for face in ('front', 'back', 'left', 'right'):
        x0, y0, w, h = f.faces(n)[face]
        for x in range(w):
            f.px[x0 + x, y0 + y] = moved(f.px[x0 + x, y0 + y], -0.16)
            if y + 1 < h:
                f.px[x0 + x, y0 + y + 1] = moved(f.px[x0 + x, y0 + y + 1], 0.06)

B_, C_, Y_, R_, N_ = tone(DYE['light_blue'], 6), tone(PAPER, 9), tone(BRASS, 8), tone(DYE['red'], 6), tone(DYE['cyan'], 5)

@mob
def bellhop():
    f = Form.read(J, 'Bellhop')
    f.lay('.*', NIGHTBLUE)
    f.lay('low$', HIDE_); f.lay('mid$', MOSSY); f.lay(['top$', 'lid$'], WINEHIDE)
    f.lay([r'low\.[1-8]$', r'mid\.[1-8]$', 'low_locks', 'mid_locks', r'lid\.1', r'cap\.2'], GILT); f.lay([r'low\.(9|10)$', r'mid\.(9|10)$'], HIDE_.but(ramp=('0c0503', '1f0f07', '38200f', '55351b', '78502c', '9c7244'), n=16, round=0.3))
    f.lay([r'top\.1'], VOID); f.lay(['low_teeth', 'high_teeth'], TEETH)
    f.lay('eyes', Stuff(('c87a14', 'f4b434', 'ffe27a', 'fffad0'), n=8, round=0.2, contrast=0.3, grain=None, rise=0, shade=0, lift=0.25, solid=False))
    f.lay(['tie'], NIGHTBLUE.but(lift=0.05, round=0.5)); f.lay(['cap$', r'cap\.1'], PLUM_.but(lift=0.03)); f.lay(['left_arm', 'right_arm', 'left_fore$', 'right_fore$'], PLUM_)
    f.lay([r'left_fore\.1', r'right_fore\.1'], GILT); f.lay(['left_hand', 'right_hand', 'left_finger', 'right_finger', 'left_thumb', 'right_thumb'], KID)
    f.lay(['left_foot$', 'right_foot$'], LACQUER.but(lift=0.04)); f.lay([r'left_foot\.1', r'right_foot\.1'], KID.but(lift=-0.05)); f.lay(['left_leg', 'right_leg', 'left_shin', 'right_shin'], NIGHTBLUE.but(lift=0.0))
    f.lay(['sleeve'], KID.but(lift=-0.03, grain=(1.4, 0.09))); f.lay('tag', Stuff(('8a6a3a', 'c0a068', 'e2cc98', 'f6e9c4'), n=10, round=0.3, grain=None, rise=0, shade=0.2, lift=0.05))
    f.lay('umbrella', LACQUER.but(lift=0.04, round=0.8)); f.lay([r'umbrella\.[345]'], HIDE_.but(lift=0.10, round=0.8)); f.lay([r'umbrella\.1', r'umbrella\.2'], GILT)
    f.paint()
    seam(f, 'low', 3); seam(f, 'mid', 2)
    # labels of other houses: a moon over the sea, a star, a door that stands open
    label(f, 'low', 'right', 2, 1, ['BBBB', 'BCCB', 'BCBB', 'GGGG'], {'B': tone(DYE['blue'], 5), 'C': C_, 'G': N_}); label(f, 'low', 'back', 7, 3, ['CCC', 'CRC', 'CCC'], {'C': C_, 'R': R_}); label(f, 'low', 'left', 3, 3, ['YYY', 'YRY', 'YYY'], {'Y': tone(DYE['yellow'], 7), 'R': R_})
    label(f, 'low', 'front', 9, 4, ['PP', 'PK'], {'P': tone(DYE['pink'], 7), 'K': tone(DYE['purple'], 4)})
    label(f, 'mid', 'right', 2, 2, ['CCC', 'CYC', 'CCC'], {'C': tone(DYE['pink'], 7), 'Y': Y_}); label(f, 'mid', 'left', 2, 2, ['CCC', 'CBC', 'CCC'], {'C': C_, 'B': tone(DYE['blue'], 4)}); label(f, 'top', 'back', 3, 1, ['CCCC', 'CGGC'], {'C': C_, 'G': N_})
    label(f, 'mid', 'front', 7, 3, ['YYY', 'YOY'], {'Y': tone(DYE['light_blue'], 7), 'O': tone(DYE['blue'], 3)})
    ivory(f)
    navy, gold = tones('0a1230', '1c2c62', '35509a', n=10), tones('7a5414', 'c89a38', 'f2d47c', n=10)
    def trim(t):
        side = t.face not in ('top', 'bottom')
        if t.part == 'lid':
            if t.face == 'bottom':
                return (4, 2, 6, 255)                                                  # the roof of a mouth, and nothing red in it
            if side and t.fy == t.fh - 1:
                return G_(6.8 - (t.fx % 3) * 0.7)
            if t.face == 'top' and (t.fx in (0, t.fw - 1) or t.fy in (0, t.fh - 1)):
                return 0.05
        if t.part == 'top' and side and t.fy == 0:
            return G_(5.6 - (t.fx % 3) * 0.6)
        if t.part == 'top.1':
            return (4, 2, 6, 255)
        if t.part == 'cap.1' and side:
            return G_(7.8 - (t.fx % 5) * 0.7)
        if t.part == 'cap' and side and t.fy == 0:
            return 0.06
        if t.part.split('.')[0] in ('tie', 'tie_b') and t.face in ('front', 'back', 'left', 'right'):
            k = (t.fx + t.fy + (4 if t.part.startswith('tie_b') else 0)) % 4
            return at(gold, 0.75 - t.fy * 0.06) if k == 0 else at(navy, 0.75 - t.fy * 0.05)
        if t.part == 'sleeve_b' and side and t.fy == 0:
            return -0.10
        if t.part == 'sleeve_b' and t.face == 'bottom':
            return (8, 6, 12, 255)
        if t.part == 'tag.1' and t.face == 'front':
            return (118, 40, 48, 255) if t.fy == 1 and t.fx == 0 else ((92, 66, 40, 255) if t.fy == 2 else None)
        if t.part.split('.')[0] in ('left_leg', 'left_shin') and t.face == 'left' and t.fx == 0 or t.part.split('.')[0] in ('right_leg', 'right_shin') and t.face == 'right' and t.fx == 1:
            return G_(6.0)
        if t.part == 'umbrella' and side:
            return -0.08 if t.fx % 2 else 0.05
        return None
    f.over(trim)
    for n, at_ in (('eyes', 1), ('eyes.1', 0)):
        flat_on(f, n, 'front', [(at_, 1), (at_, 0)], (20, 9, 6, 255))
    f.save('entity/hotel_bellhop.png')
    g = Image.new('RGBA', (f.w, f.h), (0, 0, 0, 0))
    for n in ('eyes', 'eyes.1'):
        x0, y0, w, h = f.faces(n)['front']
        for y in range(h):
            for x in range(w):
                c = f.px[x0 + x, y0 + y]
                g.putpixel((x0 + x, y0 + y), (c[0], c[1], c[2], 255) if c[0] > 60 else (24, 10, 6, 255))
    save(g, 'entity/hotel_bellhop_eyes.png')

# ------------------------------------------------------------------------------------------------ the cart
@mob
def cart():
    f = Form.read(J, 'Cart')
    f.lay('.*', GILT.but(round=0.7)); f.lay('body$', PLUM_.but(round=0.1)); f.lay(r'body\.1', GILT.but(round=0.3, contrast=1.0))
    f.lay([r'wheel\d$', r'wheel\d\.1'], LACQUER.but(lift=0.05)); f.lay('lantern', GILT.but(lift=-0.06))
    glow = Stuff(('9a4a0c', 'd9862a', 'f8bf52', 'ffe89c', 'fffbe4'), n=12, round=0.5, grain=None, rise=0, shade=0, lift=0.2)
    f.lay(r'lantern\.3', glow); f.lay('flame', glow.but(lift=0.35, solid=False))
    f.lay(['trunk$', 'trunk_lid$'], BLUEHIDE); f.lay([r'trunk\.[23]', r'trunk_lid\.[12]'], HIDE_.but(ramp=('0c0503', '1f0f07', '38200f', '55351b', '78502c', '9c7244'), n=16)); f.lay(r'trunk\.1', VOID)
    f.lay(['low_teeth', 'high_teeth'], TEETH); f.lay(r'trunk_lid\.3', GILT); f.lay(['tongue'], KID.but(ramp=('3a4058', '626a88', '96a0b8', 'c8cfd8', 'eceef0'), n=14, round=0.4, grain=(1.6, 0.08)))
    f.lay('load$', MOSSY); f.lay('case', HIDE_); f.lay('hatbox$', Stuff(('7c4c58', 'ac7a84', 'd4a8ac', 'eed0cc', 'fcebe4'), n=14, round=0.5, grain=(2.0, 0.03), rise=0.05, shade=0.3)); f.lay(r'hatbox\.1', Stuff(('562a3a', '844a60', 'b07288', 'd4a0ac'), n=12, round=0.5, grain=None, rise=0.05, shade=0.3))
    f.lay('bag', PLUM_.but(ramp=('120818', '271532', '40284e', '5f446c', '84688e', 'ac94b0'), n=18))
    f.lay(['coat', 'left_flap', 'right_flap', 'left_sleeve', 'right_sleeve', 'left_cuff', 'right_cuff'], NIGHTBLUE.but(ramp=('050406', '0f0c10', '1c171c', '2d262b', '43393f', '605359', '8a7a7e'), n=22, grain=(3.0, 0.07))); f.lay('coat$', GILT)
    f.lay('hat', LACQUER.but(contrast=1.0, round=0.7, lift=0.03)); f.lay('scarf', PLUM_.but(lift=0.06, grain=(1.6, 0.08)))
    f.paint()
    seam(f, 'load', 3); seam(f, 'case', 1)
    label(f, 'load', 'right', 2, 5, ['CCC', 'CRC', 'CCC'], {'C': C_, 'R': R_}); label(f, 'load', 'back', 3, 4, ['BBBB', 'BYYB', 'GGGG'], {'B': tone(DYE['blue'], 5), 'Y': Y_, 'G': N_}); label(f, 'load', 'left', 2, 5, ['YYY', 'YKY'], {'Y': tone(DYE['yellow'], 7), 'K': tone(DYE['purple'], 4)})
    label(f, 'trunk', 'left', 3, 2, ['CCC', 'CBC', 'CCC'], {'C': C_, 'B': tone(DYE['green'], 5)}); label(f, 'trunk', 'right', 3, 2, ['YYYY', 'YRRY', 'YYYY'], {'Y': tone(DYE['pink'], 7), 'R': tone(DYE['purple'], 4)})
    ivory(f)
    for n in ('load', 'case'):
        corners(f, n)
    def deck(t):
        p = t.part.split('.')[0]; side = t.face not in ('top', 'bottom')
        if t.part == 'body':
            if t.face == 'top':
                e = min(t.fx, t.fw - 1 - t.fx, t.fy, t.fh - 1 - t.fy)
                if e == 1:
                    return G_(6.0)
                if (t.fx + t.fy) % 6 == 0 and (t.fx - t.fy) % 6 == 0 and e > 2:
                    return tone(DYE['red'], 7.5)
            elif side and t.fy == 1:
                return G_(6.5 if t.fx % 2 else 3.5)                                     # the fringe of the carpet
        if t.part in ('trunk', 'trunk_lid'):
            if t.face == ('top' if t.part == 'trunk' else 'bottom'):
                return (4, 2, 6, 255)
            if side and t.fy == (0 if t.part == 'trunk' else t.fh - 1):
                return G_(6.4 - (t.fx % 3) * 0.7)
            if side and t.fy in (2, 4) and t.fx % 3 == 1 and t.part == 'trunk':
                return G_(6.0)                                                         # nails
        if t.part == 'trunk.1':
            return (4, 2, 6, 255)
        if t.part == 'trunk_lid.3':
            return G_(8.5 if t.fy == 0 else 6.0) if not (t.fx == 0 and t.fy == 2) else (20, 10, 8, 255)
        if p in ('tongue', 'tongue_b') and side:                                        # a shirt tail, striped
            return -0.12 if t.fx == 1 else None
        if t.part == 'hatbox' and side and t.fx % 2:
            return tone(DYE['pink'], 5.5 - t.fy * 0.3)
        if t.part == 'bag' and side:
            return G_(6.0) if t.fy == 0 else (tone(DYE['yellow'], 5.0 - t.fy * 0.4) if (t.fx + t.fy) % 3 == 0 else None)
        if t.part in ('coat.1', 'coat.2') and t.face in ('front', 'back'):
            x = abs(t.lx)
            if x < 0.6:
                return -0.12
            if t.face == 'front' and 1.0 < x < 2.1 and t.fy % 3 == 1:
                return (150, 128, 96, 255) if t.lx < 0 else (112, 92, 68, 255)          # horn buttons
        if t.part == 'coat.3':
            return None if side else (6, 4, 8, 255)                                    # there is no neck in the collar
        if t.part in ('left_cuff.1', 'right_cuff.1'):
            return (5, 3, 8, 255) if t.face == 'bottom' else (0.05 if side and t.fy == 0 else None)
        if t.part == 'hat' and t.face == 'bottom':
            return (5, 3, 8, 255)
        if t.part == 'hat.1' and side and t.fy >= t.fh - 1:
            return tone(DYE['red'], 5.0 - (t.fx % 5) * 0.25)
        if p in ('scarf', 'scarf_b') and side:
            if (t.fy + (6 if p == 'scarf_b' else 0)) % 4 == 0:
                return G_(6.0)
            if t.part == 'scarf_b.1':
                return 'clear' if t.fx % 2 else G_(5.0)
        if p.startswith('wheel') and not t.part.endswith('.2') and t.face in ('left', 'right'):
            d = math.hypot(t.lz, t.ly)
            if d < 2.2:
                return G_(6.5 - d) if (abs(t.lz) < 0.6 or abs(t.ly) < 0.6 or d < 1.2) else (18, 12, 18, 255)
        return None
    f.over(deck)
    for n in ('front', 'back', 'left', 'right'):                                       # the frame of the lantern
        x0, y0, w, h = f.faces('lantern.3')[n]
        for y in range(h):
            f.px[x0, y0 + y] = G_(5.5); f.px[x0 + w - 1, y0 + y] = G_(3.0)
        for x in range(1, w - 1):
            f.px[x0 + x, y0 + 2] = at(tones('9a4a0c', 'd9862a', n=4), 0.7) if x in (1, w - 2) else f.px[x0 + x, y0 + 2]
    f.save('entity/hotel_cart.png')
    g = Image.new('RGBA', (f.w, f.h), (0, 0, 0, 0))
    for n in ('lantern.3', 'flame', 'flame.1'):
        for face in ('front', 'back', 'left', 'right'):
            x0, y0, w, h = f.faces(n)[face]
            for y in range(h):
                for x in range(w):
                    if n.startswith('flame') or 0 < x < w - 1:
                        c = f.px[x0 + x, y0 + y]
                        g.putpixel((x0 + x, y0 + y), (c[0], c[1], c[2], 255))
    save(g, 'entity/hotel_cart_light.png')

# ------------------------------------------------------------------------------------------------ the Liftman
@mob
def liftman():
    f = Form.read(J, 'Liftman')
    f.lay('.*', PLUM_); f.lay('cap', PLUM_.but(round=0.6)); f.lay('peak', LACQUER.but(lift=0.06)); f.lay(['badge', 'button', 'left_epaulette', 'right_epaulette', 'whistle'], GILT)
    f.lay('collar', PLUM_.but(lift=0.05, round=0.3)); f.lay('bow', LACQUER.but(lift=0.05, round=0.6))
    f.lay(['left_hand', 'right_hand', 'left_finger', 'right_finger', 'left_tip', 'right_tip', 'left_thumb', 'right_thumb'], KID); f.lay(['left_shoe', 'right_shoe'], LACQUER.but(lift=0.04))
    f.paint()
    lining = tones('020104', '0a0610', '160d1e', '24162e', n=12)
    def trim(t):
        p = t.part.split('.')[0]; side = t.face not in ('top', 'bottom')
        if t.part == 'cap' and t.face == 'bottom':
            return (3, 2, 6, 255)                                                      # nothing under it
        if t.part == 'cap.2':
            return (G_(7.8 - (t.fx % 4) * 0.8) if side else 'clear')
        if t.part == 'cap.1' and side and t.fy == 1:
            return G_(5.4 - (t.fx % 5) * 0.2)
        if t.part == 'cap.1' and t.face == 'top' and (t.fx in (0, t.fw - 1) or t.fy in (0, t.fh - 1)):
            return 0.05
        if p == 'jacket':
            inner = {'jacket': 'back', 'jacket.1': 'front', 'jacket.2': 'left', 'jacket.3': 'right'}
            if t.face == ('left' if t.lx < 0 else 'right') and t.part in ('jacket.2', 'jacket.3') or t.part in ('jacket', 'jacket.1') and t.face == inner[t.part]:
                return at(lining, 0.95 - t.fy * 0.07)                                   # the lining: dark, and nobody in it
            if t.part == 'jacket' and t.face == 'front':
                x = abs(t.lx)
                if x < 0.6:
                    return -0.13
                if t.fy == t.fh - 1:
                    return G_(5.8)
            elif side and t.fy == t.fh - 1:
                return G_(5.0)
            if t.face in ('top', 'bottom'):
                return -0.12
        if p == 'collar':
            if t.part in ('collar', 'collar.1', 'collar.2', 'collar.3'):
                out = {'collar': 'front', 'collar.1': 'back', 'collar.2': 'right', 'collar.3': 'left'}[t.part]
                if t.face != out and side:
                    return at(lining, 0.7)
                if side and t.fy == 0:
                    return G_(7.0)
            elif t.face == 'top' and min(t.fx, t.fw - 1 - t.fx, t.fy, t.fh - 1 - t.fy) == 0:
                return -0.05
        if p in ('left_epaulette', 'right_epaulette') and t.part.endswith('.1') and side:
            return G_(7.4 - t.fy * 1.6) if t.fx % 2 == 0 else G_(3.4 - t.fy)
        if t.part in ('left_epaulette', 'right_epaulette') and t.face == 'top':
            return G_(8.6 if 0 < t.fx < t.fw - 1 and 0 < t.fy < t.fh - 1 and (t.fx + t.fy) % 2 == 0 else 6.0)
        if t.part in ('left_cuff', 'right_cuff', 'left_cuff.1', 'right_cuff.1') and t.face == 'bottom' or t.part in ('left_sleeve', 'right_sleeve') and t.face == 'top':
            return at(lining, 0.3)
        if t.part in ('left_cuff.1', 'right_cuff.1') and side:
            return G_(7.0 - (t.fx % 3) * 0.6)
        if t.part in ('left_cuff', 'right_cuff') and side and t.fy == t.fh - 1:
            return G_(4.6)
        if t.part in ('right_hand', 'left_hand') and t.face == 'front' and t.fx == 1 and t.fy in (0, 1):
            return -0.05                                                               # the seam on the back of a glove
        if t.part in ('right_hand.1', 'left_hand.1'):
            if t.face == 'top':
                return (6, 4, 9, 255)                                                  # and nothing in them
            if t.face == 'back' and t.fx == 1 and t.fy == 1:
                return G_(8.0)
        if t.part in ('left_shoe.1', 'right_shoe.1') and t.face == 'top':
            return (6, 4, 9, 255)
        return None
    f.over(trim)
    f.save('entity/hotel_liftman.png')

# ------------------------------------------------------------------------------------------------ the Paperer
@mob
def paperer():
    """His skin is the paper of the wall he comes out of. hotel_paperer.png holds what is always the same (black, teeth, torn edges, the plain back of the paper) and,
    where the pattern comes, a sample of it; hotel_paperer_map.png says for each such texel which one of the wallpaper it is (red, green) and how light it is (blue)."""
    f = Form.read(J, 'Paperer')
    GREY = tones('101010', 'f8f8f8', n=60)
    paper = Stuff(GREY, round=0.50, contrast=1.05, grain=hanging(0.05, 1.8, 0.10, 2.4), rise=0.10, shade=0.40, lift=0.02, rim=0.05)
    f.lay('.*', paper)
    f.lay(['strand', 'eyes', 'hole', 'burst', 'rag', 'left_shred', 'right_shred'], paper.but(solid=False, grain=None, shade=0.0, round=0.0))
    f.lay(['low_teeth', 'high_teeth'], TEETH)
    f.paint()
    light = {}
    for n in f.geo:
        t = f.texels(n)
        for i in range(len(t.u)):
            light[int(t.u[i]), int(t.v[i])] = f.px[int(t.u[i]), int(t.v[i])][0] / 255.0
    wall = Image.open(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources', 'assets', 'dreamrift', 'textures', 'block', 'hotel_wallpaper_damask_red.png')).convert('RGBA')
    back_ = tones('4a3d2c', '7d6a4d', 'ab9672', 'd0be98', 'ebdfc0', 'faf4e2', n=24)                    # the back of the paper, where the paste has dried
    where = Image.new('RGBA', (f.w, f.h), (0, 0, 0, 0))
    ivory(f)
    BLACK_ = (3, 2, 5, 255)
    def dress(t):
        p = t.part.split('.')[0]; side = t.face not in ('top', 'bottom'); L = light[t.u, t.v]
        def plain(d=0.0):
            stain = 0.10 * (_smooth(int(t.lx * 1.4) + 60, int(t.ly * 1.1 + t.lz) + 60, 17, 4) - 0.5)
            return at(back_, max(0.0, min(1.0, 0.16 + 0.80 * L + stain + d)))
        def printed(d=0.0):
            b = f.geo[t.part]; lo, hi = b.at, b.at + np.array(b.size)
            if t.face in ('front', 'top', 'bottom'):
                u = t.x
            elif t.face == 'left':
                u = t.x + (t.lz - lo[2])
            elif t.face == 'right':
                u = t.x - (t.lz - lo[2])
            else:
                u = hi[0] + (hi[2] - lo[2]) + (hi[0] - t.lx)
            v = t.y + (t.lz if not side else 0)
            u, v = int(math.floor(u)) % 16, int(math.floor(v)) % 16
            s = max(0.12, min(1.5, 0.34 + 1.05 * L + d))
            where.putpixel((t.u, t.v), (u, v, int(min(255, s * 160)), 255))
            c = wall.getpixel((u, v))
            return tuple(int(min(255, q * s)) for q in c[:3]) + (255,)
        if 'teeth' in t.part:
            return None
        if p == 'eyes':
            return (255, 236, 176, 255)
        if p == 'strand':
            return at(back_, 0.62)
        if p == 'hole':
            r = math.hypot(t.lx / 7.4, t.ly / 10.4)
            return BLACK_ if r < 0.90 + 0.12 * _hash(int(t.lx * 2) + 40, int(t.ly * 2) + 40, 7) else 'clear'
        if p.startswith('burst'):
            # a torn tongue of paper: wide at its foot, ragged at its point; the wall's pattern on one side, on the other its back
            w = (1.0 - t.fy / 6.2) * 2.9 + 0.5 * _hash(t.fy, 3, 9)
            if abs(t.fx - 2) > w:
                return 'clear'
            edge = abs(t.fx - 2) > w - 1.0
            return plain(0.20 if edge else -0.05) if t.face == 'back' else (plain(0.25) if edge else printed(0.05))
        if p.startswith('rag') or 'shred' in p:
            far = t.fh - 1 - t.fy
            if far < 3 and _hash(t.fx, 5, len(p) + ord(p[-1])) * 3.2 > far + 0.5:
                return 'clear'                                                       # torn off
            if far < 4 and _hash(t.fx, 5, len(p) + ord(p[-1])) * 3.2 > far - 0.6:
                return plain(0.16)
            if t.face == 'back' or 'shred' in p and t.face in ('left', 'top'):
                return plain(-0.10)
            return printed(-0.06 if t.fx % 3 == 1 else 0.02)
        if p == 'jaw':
            if t.part == 'jaw.2' or t.face == 'top':
                return BLACK_
            if side and t.fy == 0 and t.part == 'jaw':
                return plain(0.12)                                                   # the cut edge
            return printed()
        if t.part == 'head.1' or t.part == 'head' and (t.face == 'bottom' or t.face == 'front'):
            return BLACK_ if t.part == 'head' else (BLACK_ if t.face in ('front', 'bottom') else printed(-0.1))
        if t.part in ('head.2', 'head.3', 'head.4', 'head.5', 'head.6'):
            if t.face != 'front':
                inner = t.face in ('left', 'right') and abs(t.lx) < 3.9 or t.face == 'bottom' and t.part == 'head.2' or t.face == 'top' and t.part == 'head.3' or t.face == 'back'
                return plain(-0.45) if inner else (plain(0.12) if t.face == 'bottom' else printed(-0.04))
            hx, hy = abs(t.lx) - 2.0, t.ly + 6.4
            near = max(0.0, 1.0 - math.hypot(hx / 2.3, hy / 3.2))
            if t.part in ('head.6', 'head.4', 'head.5') or near > 0.34:
                return printed(-0.16 * near) if t.part == 'head.6' and abs(t.lx) < 0.6 else plain(0.10 - 0.30 * near)       # the paper is torn off about the eyes
            if t.part == 'head.3' and t.fy == t.fh - 1 and _hash(t.fx, 9, 4) > 0.3:
                return plain(0.04)
            return printed(-0.05 if t.fy else 0.0)
        if p in ('left_brow', 'right_brow'):
            return printed(0.06 if t.face == 'top' else (-0.30 if t.face == 'bottom' else -0.05))
        if p in ('left_fold', 'right_fold'):                                          # the hat: folded, with its white edges
            inner = t.face == 'right'                                                  # (the other side is the mirror of this one, on the same place of the sheet)
            return plain(-0.3) if inner else (plain(0.14) if t.face in ('top', 'front', 'back') or t.fy == 0 else printed(0.05 if t.fy < 5 else -0.03))
        if p == 'peak':
            w = (t.fy + 1.0) / 6.0 * 5.0
            x = abs(t.fx - 4.5)
            return 'clear' if x > w else (plain(0.14) if x > w - 1.0 else printed(-0.06 if t.fx == 4 else 0.0))
        if p == 'brim':                                                               # turned up: the back of the paper, a hem of print along it
            outer = {'brim': 'front', 'brim.1': 'back', 'brim.2': 'right', 'brim.3': 'left'}[t.part]
            return plain(0.12 if t.fy == 0 else 0.02 if t.fy == 1 else -0.08) if t.face == outer else plain(0.14 if t.face == 'top' else -0.35)
        if p.startswith('roll'):
            if t.face == 'top':
                return plain(-0.30) if t.fx == 1 and t.fy == 1 else plain(0.10)       # a roll seen from its end
            return plain(0.05) if side and t.fy < 1 else printed(-0.10 if t.fx == 2 else 0.0)
        if 'tip' in p or p.endswith('thumb_b'):
            return plain(0.14 if t.fy > 0 else 0.0)                                  # the points of the fingers are worn to the white
        if 'mid' in p:
            return plain(0.02) if t.fy == t.fh - 1 else printed(0.04)
        if t.part in ('left_fore.1', 'right_fore.1') or t.part == 'neck.1':
            return plain(0.06 if t.fy == 0 else -0.08) if side else plain(-0.2)       # where one strip ends over another
        if t.part in ('left_arm.1', 'right_arm.1') and side and t.fy == t.fh - 1:
            return plain(0.12) if _hash(t.fx, 3, 5) > 0.35 else printed()
        if t.part in ('chest.2', 'chest.3'):
            return plain(0.10) if side and t.fy == t.fh - 1 else printed(0.05)
        if p in ('chest', 'spine', 'left_arm', 'right_arm', 'left_fore', 'right_fore') and side and int(math.floor(t.x)) % 6 == 3:
            return printed(-0.13)                                                    # seams between the strips
        return printed()
    f.over(dress)
    # the plain texels are read again by the game as they are; those of the pattern from the map
    f.save('entity/hotel_paperer.png')
    save(where, 'entity/hotel_paperer_map.png')
    g = Image.new('RGBA', (f.w, f.h), (0, 0, 0, 0))
    for n in ('eyes', 'eyes.1'):
        for face in FACES_:
            x0, y0, w, h = f.faces(n)[face]
            for y in range(h):
                for x in range(w):
                    g.putpixel((x0 + x, y0 + y), (226, 204, 150, 255))
    save(g, 'entity/hotel_paperer_eyes.png')

# ------------------------------------------------------------------------------------------------ the livery, for a guest to put on
@mob
def livery():
    f = Form.read('hotel/client/HotelWorn.java', 'Cap')
    f.lay('head', PLUM_); f.lay('peak', LACQUER.but(lift=0.06)); f.lay('badge', GILT)
    f.paint()
    def cap(t):
        side = t.face not in ('top', 'bottom')
        if t.part == 'head':
            return (G_(7.6 - (t.fx % 4) * 0.8) if t.fy == 2 else None) if side else ('clear' if t.face == 'bottom' else None)
        if t.part == 'head.1':
            if side and t.fy == 1:
                return G_(5.4 - (t.fx % 5) * 0.2)
            if t.face == 'top' and (t.fx in (0, t.fw - 1) or t.fy in (0, t.fh - 1)):
                return 0.05
        return None
    f.over(cap)
    f.save('entity/hotel_livery_cap.png')
    f = Form.read('hotel/client/HotelWorn.java', 'Coat')
    f.lay('.*', PLUM_); f.lay(['belt', 'right_epaulette', 'left_epaulette'], GILT); f.lay('belt$', PLUM_.but(ramp=('0c0503', '1f0f07', '38200f', '55351b', '78502c', '9c7244'), n=16))
    f.paint()
    def coat(t):
        side = t.face not in ('top', 'bottom')
        if t.part == 'body' and t.face == 'front':
            x = abs(t.lx)
            if x < 0.6:
                return -0.12
            if 1.4 < x < 2.6 and t.fy % 3 == 1:
                return G_(8.6 if t.lx < 0 else 7.2)
        if t.part in ('body', 'collar', 'right_arm', 'left_arm', 'right_cuff', 'left_cuff') and not side:
            return 'clear' if not (t.part.endswith('arm') and t.face == 'top') else None
        if t.part == 'collar' and side:
            return G_(6.8) if t.fy == 0 else None
        if t.part in ('right_cuff', 'left_cuff') and side and t.fy == 0:
            return G_(7.2 - (t.fx % 3) * 0.5)
        if t.part in ('right_epaulette.1', 'left_epaulette.1') and side:
            return G_(7.4 - t.fy * 1.6) if t.fx % 2 == 0 else G_(3.4 - t.fy)
        if t.part in ('right_epaulette', 'left_epaulette') and t.face == 'top':
            return G_(8.6 if 0 < t.fx < t.fw - 1 and 0 < t.fy < t.fh - 1 and (t.fx + t.fy) % 2 == 0 else 6.0)
        if t.part in ('right_tail', 'left_tail'):
            if side and t.fy == t.fh - 1:
                return G_(5.6)
            if t.face == 'back' and t.fy == 1 and t.fx in (1, 2):
                return G_(8.0) if t.fx == 1 else None
            if t.face == 'front':
                return -0.20
        return None
    f.over(coat)
    f.save('entity/hotel_livery_coat.png')

# ------------------------------------------------------------------------------------------------ on doors
@mob
def door_eye():
    """An eye behind a spy hole, 10 by 8 each: shut, half open, open and looking straight, aside and to the other side, wide open."""
    img = Image.new('RGBA', (32, 32), (0, 0, 0, 0))
    white, iris = tones('8a7a6a', 'c8bba4', 'eee6d2', 'fbf8ea', n=8), tones('1c1008', '5e3a14', 'a87428', 'dca84c', n=8)
    for row in range(4):
        for look in range(3):
            if row < 2 and look:
                continue
            gap = (0.0, 0.42, 0.80, 1.0)[row]
            for y in range(8):
                for x in range(10):
                    u, v = (x - 4.5) / 4.9, (y - 3.5) / 3.9
                    r = math.hypot(u, v)
                    if r > 1.02:
                        continue
                    if r > 0.78:
                        c = G_(8.4 - (x + y) * 0.42) if r < 0.98 else G_(3.6)
                    else:
                        lid = 0.64 * gap * math.sqrt(max(0.0, 1.0 - (u / 0.80) ** 2))
                        if abs(v) > lid + 0.02:
                            c = at(tones('2a1a1a', '5c4038', '8c6a5a', 'b08c78', n=8), 0.62 - v * 0.35 + (0.12 if v < 0 else 0))
                            if abs(abs(v) - lid) < 0.16:
                                c = (30, 16, 18, 255)
                        else:
                            px = u - (0.0, -0.30, 0.30)[look]
                            q = math.hypot(px, v * 0.95)
                            c = (6, 4, 8, 255) if q < (0.17 if row < 3 else 0.10) else at(iris, 0.95 - q * 1.6) if q < 0.40 else at(white, 0.95 - r * 0.7)
                            if abs(px + 0.13) < 0.12 and abs(v + 0.13) < 0.12 and q < 0.36:
                                c = (255, 255, 250, 255)
                    img.putpixel((look * 10 + x, row * 8 + y), tuple(c[:3]) + (255,))
    save(img, 'entity/hotel_door_eye.png')

@mob
def beyond():
    """A doorway behind a doorway: on the left the frame of one with the paper of a corridor in it, on the right the end of it all, dark, with a lamp. 32 by 64 each."""
    img = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    wood, paper_ = tones('120806', '2c160c', '4a2816', '6e4226', '94603a', 'ba8a5c', n=16), tones('1c0a12', '3a1622', '5a2632', '783844', n=12)
    for y in range(64):
        for x in range(32):
            e = min(x, 31 - x); top = y
            if e < 4 or top < 5:
                d = min(e, top) if top < 5 else e
                v = (0.90, 0.62, 0.70, 0.30)[min(3, int(d))] if e < 4 and top >= min(4, e) else (0.96, 0.66, 0.74, 0.60, 0.26)[min(4, top)]
                img.putpixel((x, y), at(wood, max(0.0, v - (0.10 if x > 15 else 0.0) - 0.08 * _smooth(x + 9, y // 3 + 9, 5, 2))))
            elif y > 60:
                img.putpixel((x, y), at(tones('30080e', '641622', '8e2a34', n=8), 0.85 - (y - 61) * 0.2) if 8 <= x < 24 else at(wood, 0.35))
            elif e < 6 and (y < 40 or True):
                img.putpixel((x, y), at(paper_, 0.62 - 0.25 * (e - 4) + (0.16 if (y // 2 + e) % 4 == 0 else 0.0)) if y < 44 else at(wood, 0.42 - 0.1 * (e - 4)))
    for y in range(64):
        for x in range(32):
            d = math.hypot((x - 15.5) / 9.0, (y - 26.0) / 15.0)
            c = blend((5, 3, 9, 255), (150, 92, 38, 255), max(0.0, 1.0 - d) ** 1.7)
            if math.hypot(x - 15.5, (y - 25.5) * 0.8) < 1.8:
                c = (255, 236, 176, 255)
            if y > 50 and abs(x - 15.5) < 7 + (y - 50) * 0.5:
                c = blend(c, (120, 36, 40, 255), 0.35)
            img.putpixel((32 + x, y), tuple(c[:3]) + (255,))
    save(img, 'entity/hotel_beyond.png')
