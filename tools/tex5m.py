#!/usr/bin/env python3
"""The textures of the letters in bottles: the bottle of moon glass, empty and with a letter rolled up in it, and the scrap of paper
the letter is written on."""
import math, random, sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from even import strokes
from px import save, mix, ramp, noise_grid, quantize, sheet, rgb, sprite, PAL

T = (0, 0, 0, 0)
MISC = {}
# moon glass: pale, a little blue, lit from the upper left; the cork; the rolled paper and its thread
PAL.update({'1': rgb('eaf6ff', 235), '2': rgb('b9dcf2', 215), '3': rgb('86b5dc', 215), '4': rgb('587fb8', 230), '5': rgb('2f4578'), '6': rgb('ffffff'),
            '7': rgb('d6f0ff', 120), '8': rgb('a9cdea', 150)})

MISC['item/letter_bottle'] = sprite('''
................
.........WW.....
........vWUw....
........5215....
........5215....
.......531725...
......53177825..
.....5317777825.
....531777778825
....531777778835
....532777788835
....532877888345
.....5433888345.
......55555555..
................
................
''', 'letter_bottle')

MISC['item/letter_bottle_written'] = sprite('''
................
.........WW.....
........vWUw....
........5215....
........5YX5....
.......53YX25...
......531YXZ25..
.....5317YXZ825.
....53177YXZ7825
....53177rrZ7835
....53277YXZ8835
....53287YXZ8345
.....543XXZ8345.
......55555555..
................
................
''', 'letter_bottle_written')

def paper():
    """The scrap the letter is written on: 196 by 104 on a sheet of 256 by 128, torn at the edges, with faint ruled lines."""
    W, H = 196, 104
    img = Image.new('RGBA', (256, 128), T)
    px = img.load()
    n = noise_grid(256, 128, 733, scale=5)
    fibre = strokes(W, H, 734, 0.004, (2, 5), 0.5)
    tone = [rgb('b9a27a'), rgb('d8c69c'), rgb('eadbb4'), rgb('f4e9cb')]
    rnd = random.Random(733)
    top = [2 + int(2.5 * n[3][x]) + (1 if rnd.random() < 0.12 else 0) for x in range(W)]
    bottom = [2 + int(3.5 * n[90][x]) + (1 if rnd.random() < 0.15 else 0) for x in range(W)]
    left = [2 + int(2.5 * n[y][5]) for y in range(H)]
    right = [2 + int(3.0 * n[y][200]) + (1 if rnd.random() < 0.1 else 0) for y in range(H)]
    for y in range(H):
        for x in range(W):
            if y < top[x] or y >= H - bottom[x] or x < left[y] or x >= W - right[y]:
                continue
            edge = min(y - top[x], H - bottom[x] - 1 - y, x - left[y], W - right[y] - 1 - x)
            v = 0.75 + fibre[y][x] * 0.125
            if edge < 5:
                v -= (5 - edge) * 0.09
            c = ramp(tone, quantize(v, 9))
            if edge == 0:
                c = mix(c, rgb('6e5a38'), 0.55)
            # ruled lines, where the words go
            if 20 <= x < W - 20 and y >= 28 and (y - 28) % 11 == 0 and y < 28 + 6 * 11:
                c = mix(c, rgb('8f7a52'), 0.22)
            px[x, y] = c
    # a fold across the middle, and a stain of a wet glass in a corner
    for x in range(8, W - 8):
        y = H // 2 + int(1.5 * math.sin(x * 0.05))
        if px[x, y][3]:
            px[x, y] = mix(px[x, y], rgb('8f7a52'), 0.18)
            px[x, y + 1] = mix(px[x, y + 1], rgb('fff8e0'), 0.25)
    for y in range(H):
        for x in range(W):
            d = math.hypot(x - 164, y - 80)
            if px[x, y][3] and 9.0 <= d <= 10.6:
                px[x, y] = mix(px[x, y], rgb('7e94b0'), 0.28)
    return img
MISC['gui/letter'] = paper()

def great():
    """The Great Nightmare: the wanderer's hide gone darker and split, with what burns inside it showing through the splits. The second
    picture is the part of it that shines in the dark: its eyes, and the fire in the cracks."""
    from px import OUT
    base = Image.open(os.path.join(OUT, 'entity', 'wandering_nightmare.png')).convert('RGBA')
    eyes = Image.open(os.path.join(OUT, 'entity', 'wandering_nightmare_eyes.png')).convert('RGBA')
    W, H = base.size
    n = noise_grid(W, H, 977, scale=9, octaves=2)
    m = noise_grid(W, H, 978, scale=14, octaves=1)
    hide, glow = base.copy(), Image.new('RGBA', (W, H), T)
    hp, gp, bp, ep = hide.load(), glow.load(), base.load(), eyes.load()
    ember = [rgb('5a0f6e'), rgb('b02a8a'), rgb('ff5a6a'), rgb('ffd9a0')]
    for y in range(H):
        for x in range(W):
            if bp[x, y][3] == 0:
                continue
            c = mix(bp[x, y], rgb('0a0612'), 0.38)
            # a crack runs where the noise crosses its middle: thin, branching, the same on every face it crosses
            ridge = abs(n[y][x] - 0.5)
            if ridge < 0.028 and m[y][x] > 0.3:
                heat = 1.0 - ridge / 0.028
                c = ramp(ember, 0.35 + 0.65 * heat)
                gp[x, y] = ramp(ember, 0.25 + 0.75 * heat)
            elif ridge < 0.06 and m[y][x] > 0.3:
                c = mix(c, rgb('3a0a3e'), 0.6)
            hp[x, y] = c
            if ep[x, y][3] > 0:
                # its eyes are not red any more: they are white-hot
                gp[x, y] = mix(ep[x, y], rgb('fff0d0'), 0.6)
                hp[x, y] = mix(ep[x, y], rgb('fff0d0'), 0.6)
    return hide, glow
MISC['entity/great_nightmare'], MISC['entity/great_nightmare_eyes'] = great()

MISC['mob_effect/inversion'] = sprite('''
..................
..kkkkkkkkkkkkkk..
.kjjFjjjFjjjjFjjk.
.kVVwVVVVwVVVVwVk.
..kkkkkkkkkkkkkk..
........kk........
.......kNNk.......
......kNNNNk......
.....kNNMMNNk.....
....kkkNMMNkkk....
.......kMMk.......
.......kMMk.......
.......kLLk.......
.......kLLk.......
.......kLLk.......
........kk........
..................
..................
''', 'inversion')

for name, img in MISC.items():
    save(img, f'{name}.png')
out = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'build', 'sheets')
os.makedirs(out, exist_ok=True)
sheet([MISC['item/letter_bottle'], MISC['item/letter_bottle_written']], cols=2, scale=16).save(os.path.join(out, 'sheet5m.png'))
MISC['gui/letter'].resize((512, 256), Image.NEAREST).save(os.path.join(out, 'sheet5m_paper.png'))
sheet([MISC['entity/great_nightmare'], MISC['entity/great_nightmare_eyes']], cols=2, scale=8).save(os.path.join(out, 'sheet5m_great.png'))
print('textures 5m:', len(MISC))
