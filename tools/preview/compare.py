"""Before and after, side by side, for every creature: python3 tools/preview/compare.py <old textures> <old dumps> <new dumps> <out prefix>"""
import sys, json, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import all as A, render
from render import turnaround
from PIL import Image, ImageDraw, ImageFont

OLD, PVOLD, PV, OUT = sys.argv[1:5]
f = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf', 14)
fb = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf', 15)
NAMES = [('sandman', 'Песочный человек'), ('lost_trader', 'Торговец потерянным'), ('sleepless', 'Бессонный'), ('drowser', 'Дрёма'), ('dream_moth', 'Мотылёк снов'),
         ('sleepwalker', 'Лунатик'), ('crypt_guard', 'Страж склепа'), ('uninvited', 'Незваный'), ('first_dreamer', 'Первый сновидец'), ('passerby', 'Прохожий'),
         ('woven_guardian', 'Тканый страж'), ('rag_guardian', 'Тряпичный страж'), ('nightmare', 'Ночной кошмар'), ('night_terror', 'Ночной ужас'),
         ('wandering_nightmare', 'Блуждающий кошмар'), ('great_nightmare', 'Большой кошмар'), ('dream_eater', 'Пожиратель снов'), ('sky_whale', 'Небесный кит'),
         ('sky_whale_withered', 'Увядший кит'), ('cloud_sheep', 'Облачная овца')]
CW, CH = 330, 250

def fit(path, tex, hide=(), half=False):
    render.HIDE = set(hide)
    d = json.load(open(path))
    if half:
        d['model']['children'][0]['scale'] = [0.5, 0.5, 0.5]
    for px in (7, 6, 5, 4, 3, 2.4, 1.8, 1.3, 1.0):
        im = turnaround(d, tex, px=px * (2 if half else 1), views=((-35, 18), (145, 18)))
        if im.width <= CW and im.height <= CH - 6:
            break
    render.HIDE = set()
    return im

def tex(n, base):
    return [(Image.open(os.path.join(base, t + '.png')), i > 0) for i, t in enumerate(A.SPEC[n][2]) if os.path.exists(os.path.join(base, t + '.png'))]

pairs = []
for n, ru in NAMES:
    hide = ('jacket', 'right_sleeve', 'left_sleeve', 'right_pants', 'left_pants') if n in ('sleepwalker', 'crypt_guard', 'passerby') else ()
    pairs.append((ru, fit(os.path.join(PVOLD, n + '.json'), tex(n, OLD), hide), fit(os.path.join(PV, n + '.json'), tex(n, A.TEX))))

def page(sub, path):
    cols = 2
    rows = (len(sub) + 1) // 2
    W, H = cols * (2 * CW + 30), rows * (CH + 26) + 34
    o = Image.new('RGB', (W, H), (46, 42, 66))
    d = ImageDraw.Draw(o)
    for c in range(cols):
        d.text((c * (2 * CW + 30) + CW // 2 - 20, 8), 'было', fill=(200, 190, 230), font=fb)
        d.text((c * (2 * CW + 30) + CW + CW // 2 - 20, 8), 'стало', fill=(255, 226, 140), font=fb)
    for i, (ru, a, b) in enumerate(sub):
        x, y = (i % cols) * (2 * CW + 30), 34 + (i // cols) * (CH + 26)
        d.text((x + 8, y), ru, fill=(235, 230, 250), font=f)
        o.paste(a.convert('RGB'), (x + (CW - a.width) // 2, y + 20 + (CH - a.height) // 2))
        o.paste(b.convert('RGB'), (x + CW + (CW - b.width) // 2, y + 20 + (CH - b.height) // 2))
        d.line((x + CW, y + 24, x + CW, y + CH + 16), fill=(70, 64, 96))
    o.save(path)

page(pairs[:10], OUT + '_1.png')
page(pairs[10:], OUT + '_2.png')
