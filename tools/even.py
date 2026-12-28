"""Even: what the boards, the pages and the plates of the screens have for unevenness, as those of the game's own screens have it. One tone all over, and here and there a short stroke along the grain."""
import numpy as np


def strokes(w, h, seed, many=0.006, lengths=(4, 12), up=0.5):
    """h by w: 0 where it is even, 1 on a stroke that is a tone lighter, -1 on one that is darker. many: how much of it all is strokes; up: how many of them are the lighter ones. None touches another."""
    r = np.random.default_rng(seed)
    v = np.zeros((h, w))
    left = int(w * h * many)
    while left > 0:
        n = int(r.integers(lengths[0], lengths[1] + 1)); x, y = int(r.integers(0, max(1, w - n))), int(r.integers(0, h))
        if not v[max(0, y - 1):y + 2, max(0, x - 1):x + n + 1].any():
            v[y, x:x + n] = 1 if r.random() < up else -1
        left -= n
    return v
