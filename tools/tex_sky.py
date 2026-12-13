#!/usr/bin/env python3
"""The textures of the sky of dreams: clouds of light, the mist under the islands, the far streams, islands that drift past, the ink of a nightmare.
Everything is computed; run from the project root: python3 tools/tex_sky.py"""
import os
import numpy as np
from PIL import Image

OUT = 'src/main/resources/assets/dreamrift/textures'
os.makedirs(OUT + '/environment', exist_ok=True)
os.makedirs(OUT + '/misc', exist_ok=True)


def tile_noise(n, seed, power=1.8):
    """Noise that repeats at its edges: white noise with its fine detail taken down in the frequency domain."""
    rng = np.random.default_rng(seed)
    f = np.fft.fft2(rng.standard_normal((n, n)))
    ky = np.fft.fftfreq(n)[:, None] * n
    kx = np.fft.fftfreq(n)[None, :] * n
    k = np.sqrt(kx * kx + ky * ky)
    k[0, 0] = 1.0
    f = f / k ** power
    f[0, 0] = 0.0
    a = np.real(np.fft.ifft2(f))
    a -= a.min()
    return a / a.max()


def save(name, rgba):
    Image.fromarray(np.clip(rgba, 0, 255).astype(np.uint8), 'RGBA').save(f'{OUT}/{name}.png')


def white_alpha(alpha):
    h, w = alpha.shape
    img = np.zeros((h, w, 4))
    img[..., :3] = 255
    img[..., 3] = alpha * 255
    return img


# clouds of light: soft, uneven, fading to nothing at the rim
for i, seed in enumerate((11, 23, 37)):
    n = 128
    a = tile_noise(n, seed, 2.1)
    b = tile_noise(n, seed + 100, 1.4)
    y, x = np.mgrid[0:n, 0:n]
    r = np.sqrt((x - n / 2 + 0.5) ** 2 + (y - n / 2 + 0.5) ** 2) / (n / 2)
    fall = np.clip(1.0 - r, 0, 1) ** 1.3
    alpha = np.clip((a * 0.8 + b * 0.2 - 0.22) * 1.25, 0, 1) ** 1.6 * np.clip(1.0 - r, 0, 1) ** 1.7
    save(f'environment/nebula_{i}', white_alpha(alpha))

# the mist under the islands: repeats in both directions
a = tile_noise(128, 5, 2.0)
b = tile_noise(128, 6, 1.3)
save('environment/mist', white_alpha(np.clip((a * 0.8 + b * 0.2 - 0.25) * 1.6, 0, 1) ** 1.2))

# a far stream: a band of light that repeats along its length, brighter in the middle, with stars drifting in its depth
w, h = 128, 32
n = tile_noise(128, 9, 1.7)[:h, :]
along = tile_noise(128, 10, 2.2)[0:1, :]
v = (np.arange(h) - (h - 1) / 2) / (h / 2)
across = np.exp(-(v * 2.2) ** 2)[:, None]
core = np.exp(-(v * 6.0) ** 2)[:, None]
alpha = across * (0.35 + 0.45 * along + 0.2 * n) + core * 0.35
rng = np.random.default_rng(4)
for _ in range(34):
    sx, sy = rng.integers(0, w), rng.integers(8, h - 8)
    alpha[sy, sx] = 1.0
    alpha[sy, (sx + 1) % w] = max(alpha[sy, (sx + 1) % w], 0.6)
    alpha[sy, (sx - 1) % w] = max(alpha[sy, (sx - 1) % w], 0.6)
save('environment/ribbon', white_alpha(np.clip(alpha, 0, 1)))

# a bright star: a core and a cross of rays
n = 16
y, x = np.mgrid[0:n, 0:n]
dx, dy = x - 7.5, y - 7.5
r = np.sqrt(dx * dx + dy * dy)
alpha = np.exp(-(r / 1.6) ** 2) + 0.75 * np.exp(-(np.abs(dx) / 0.7) ** 2) * np.exp(-(np.abs(dy) / 4.2) ** 2) + 0.75 * np.exp(-(np.abs(dy) / 0.7) ** 2) * np.exp(-(np.abs(dx) / 4.2) ** 2)
save('environment/star_glint', white_alpha(np.clip(alpha, 0, 1)))

# what a star turns into when the dream goes bad: an eye
w, h = 16, 8
img = np.zeros((h, w, 4))
for yy in range(h):
    for xx in range(w):
        u, vv = (xx - 7.5) / 7.5, (yy - 3.5) / 3.5
        lid = 1.0 - u * u
        if abs(vv) <= lid:
            edge = abs(vv) > lid - 0.45
            pupil = abs(u) < 0.16 and abs(vv) < 0.85
            iris = u * u + vv * vv * 0.5 < 0.42
            if pupil:
                c = (20, 4, 6)
            elif iris:
                c = (255, 96, 40) if abs(u) < 0.32 else (214, 40, 32)
            else:
                c = (120, 16, 20)
            if edge:
                c = (70, 8, 12)
            img[yy, xx] = (*c, 255)
save('environment/eye', img)

# islands that drift past far away: a dark shape with a rim of light on top and a window or two
def island(seed, w=64, h=48):
    rng = np.random.default_rng(seed)
    img = np.zeros((h, w, 4))
    top = 20 + rng.integers(-2, 3)
    half = rng.integers(20, 27)
    cx = w // 2 + rng.integers(-3, 4)
    body = (30, 20, 54)
    dark = (20, 13, 40)
    rim = (236, 182, 104)
    prof = tile_noise(64, seed + 50, 1.5)[0]
    for x in range(w):
        d = abs(x - cx) / half
        if d >= 1.0:
            continue
        depth = int((1.0 - d ** 1.6) * (14 + rng.integers(0, 3)) + prof[x] * 6)
        bump = int(prof[(x * 3) % 64] * 2.5 * (1.0 - d))
        y0 = top - bump
        for y in range(y0, min(h, top + depth)):
            img[y, x] = (*(body if y < top + depth * 0.45 else dark), 255)
        img[y0, x] = (*rim, 255)
        # roots and stones that hang under it
        if rng.random() < 0.16 and d < 0.8:
            for y in range(top + depth, min(h, top + depth + rng.integers(2, 6))):
                img[y, x] = (*dark, 255)
    kind = seed % 3
    if kind == 0:
        # a few trees
        for tx in rng.choice(np.arange(cx - half + 6, cx + half - 6), 3, replace=False):
            th = rng.integers(5, 9)
            for y in range(top - th, top):
                if img[min(y, h - 1), tx, 3] == 0 or y < top - 2:
                    img[y, tx] = (*dark, 255)
            for yy in range(-3, 2):
                for xx in range(-2, 3):
                    if abs(xx) + abs(yy) <= 3 and 0 <= tx + xx < w:
                        img[top - th + yy, tx + xx] = (*body, 255)
            img[top - th - 3, tx] = (*rim, 255)
    elif kind == 1:
        # a tower with a lit window
        tx = cx + rng.integers(-6, 7)
        for y in range(top - 13, top):
            for xx in range(-2, 3):
                img[y, tx + xx] = (*body, 255)
        for xx in range(-3, 4):
            img[top - 14, tx + xx] = (*rim, 255)
        img[top - 9, tx] = (255, 214, 120, 255)
        img[top - 8, tx] = (255, 190, 90, 255)
    else:
        # a ruin: broken pillars
        for i, tx in enumerate(range(cx - 12, cx + 13, 6)):
            th = [9, 5, 11, 4, 7][i % 5]
            for y in range(top - th, top):
                img[y, tx] = (*body, 255)
                img[y, tx + 1] = (*dark, 255)
            img[top - th - 1, tx] = (*rim, 255)
            img[top - th - 1, tx + 1] = (*rim, 255)
        img[top - 2, cx + 3] = (255, 200, 110, 255)
    return img


for i in range(3):
    save(f'environment/far_island_{i}', island(100 + i))

# ink in water: four blots, each soft at the rim and with arms that reach out
n = 64
atlas = np.zeros((n * 2, n * 2, 4))
for i in range(4):
    a = tile_noise(n, 70 + i, 2.0)
    b = tile_noise(n, 80 + i, 1.2)
    y, x = np.mgrid[0:n, 0:n]
    dx, dy = x - n / 2 + 0.5, y - n / 2 + 0.5
    r = np.sqrt(dx * dx + dy * dy) / (n / 2)
    ang = np.arctan2(dy, dx)
    arms = 0.5 + 0.5 * np.sin(ang * (3 + i) + a * 6.0)
    reach = 0.55 + 0.35 * arms * b + 0.2 * a
    alpha = np.clip((reach - r) * 4.0, 0, 1) ** 0.8
    alpha *= np.clip(1.15 - r, 0, 1)
    cell = np.zeros((n, n, 4))
    cell[..., 0] = 8
    cell[..., 1] = 4
    cell[..., 2] = 10
    cell[..., 3] = np.clip(alpha, 0, 1) * 255
    atlas[(i // 2) * n:(i // 2 + 1) * n, (i % 2) * n:(i % 2 + 1) * n] = cell
save('misc/nightmare_ink', atlas)
print('sky textures written')
