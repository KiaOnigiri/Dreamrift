"""The list of what is made, and the hand that makes it. A maker is written once and gives as many takes as it is asked for:

    @sound('wood_step', 6, STEP)
    def wood_step(name, i): ...

makes wood_step1 … wood_step6; `name` is the name of the take (its chance), `i` its number from 0. With one take there is no number in the name.
"""
import os, subprocess, sys, tempfile, time, wave
import numpy as np
from .kit import SR, finish

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'src', 'main', 'resources', 'assets', 'dreamrift', 'sounds')
MADE = {}                                                                # file name -> (maker, name, number, how it is finished)
FAMILY = {}                                                              # the name it was written under -> its files

# how loud things are (LUFS, their loudest four tenths of a second), measured on the game's own sounds
STEP, DIG, TINY, SMALL, THING, WORK, VOICE, HURT, CALL, BIG, HUGE, AIR, TUNE = -31, -27, -31, -26, -22, -24, -22, -19, -18, -14, -10.5, -25, -20

def sound(family, takes=1, loud=THING, **how):
    """how: keep=True leaves its silence; quality of the ogg q=3; tail softness fade; loop=seconds laid over the seam; rate=samples in a second, for what is kept in memory whole."""
    def deco(f):
        files = [family] if takes == 1 else [f'{family}{i + 1}' for i in range(takes)]
        FAMILY[family] = files
        for i, n in enumerate(files):
            assert n not in MADE, n
            MADE[n] = (f, n, i, dict(how, loud=loud))
        return f
    return deco

def write(name, x, q, rate=SR):
    x = np.atleast_2d(np.asarray(x, float)); os.makedirs(OUT, exist_ok=True)
    with tempfile.NamedTemporaryFile(suffix='.wav', delete=False) as f: path = f.name
    r = np.random.default_rng(1); y = np.clip(x.T * 32767 + r.uniform(-0.5, 0.5, x.T.shape) + 0, -32767, 32767).round().astype('<i2')
    with wave.open(path, 'wb') as w:
        w.setnchannels(x.shape[0]); w.setsampwidth(2); w.setframerate(SR); w.writeframes(y.tobytes())
    r = subprocess.run(['ffmpeg', '-loglevel', 'error', '-y', '-i', path, '-map_metadata', '-1', '-fflags', '+bitexact', '-flags:a', '+bitexact', '-serial_offset', '1', *(['-ar', str(rate)] if rate != SR else []), '-c:a', 'libvorbis', '-q:a', str(q), os.path.join(OUT, name + '.ogg')]); os.unlink(path)
    if r.returncode: sys.exit('ffmpeg failed on ' + name)

def quiet_start(x, k=0):
    """A line that goes round is cut where it is softest: what the ogg changes at its ends is then heard least. k is the next softest place, half a second away from those before it."""
    e = np.sum(np.atleast_2d(x) ** 2, axis=0); n = 441; c = np.convolve(np.r_[e[-n:], e, e[:n]], np.ones(2 * n + 1), 'valid')[:len(e)] + 40 * n * e
    for _ in range(k): a = int(np.argmin(c)); c[max(0, a - SR // 2):a + SR // 2] = np.inf
    return np.roll(x, -int(np.argmin(c)), axis=-1)

def step(name):
    """How far the end of what was written lies from its beginning."""
    b = subprocess.run(['ffmpeg', '-loglevel', 'error', '-i', os.path.join(OUT, name + '.ogg'), '-ac', '2', '-f', 'f32le', '-'], capture_output=True).stdout; y = np.frombuffer(b, '<f4').reshape(-1, 2); return float(np.max(np.abs(y[0] - y[-1])))

def make(name):
    f, n, i, how = MADE[name]; how = dict(how); t = time.time(); q = how.pop('q', 3); loop = how.pop('loop', 0); rate = how.pop('rate', SR); x = f(n, i)
    if np.isnan(x).any(): sys.exit('not a number in ' + name)
    if loop:
        from .kit import seamless
        x = seamless(x, loop); how['keep'] = True; how.setdefault('low', 24.0); steps = []
        while len(steps) < 6 and (not steps or steps[-1] > 0.002): write(name, finish(quiet_start(x, len(steps)), **how), q); steps.append(step(name))
        if steps[-1] > min(steps): write(name, finish(quiet_start(x, int(np.argmin(steps))), **how), q)
    else: write(name, finish(x, **how), q, rate)
    return name, time.time() - t

def run(names, workers=2):
    from multiprocessing import Pool
    names = [n for a in names for n in (FAMILY.get(a) or [a])]; bad = [n for n in names if n not in MADE]
    if bad: sys.exit('no maker for ' + ', '.join(bad))
    if len(names) < 4 or workers < 2: return [make(n) for n in names]
    with Pool(workers) as p: return p.map(make, names, chunksize=2)
