"""Voices that say something in no language. The throat is Piper, a small synthesizer of speech (pip install piper-tts), with two voices taught on readings that belong to
everyone (LibriVox, public domain: en_US-norman-medium and en_US-kristin-medium, from huggingface.co/rhasspy/piper-voices). What they say is made up here, sound by sound;
how old, how large, how near and how awake the speaker is, is made here as well. The folder with the two voices is named in VOICES; it is tools/sound/voices if nothing else is said."""
import json, os
import numpy as np
from .kit import *

VOICES = os.environ.get('VOICES', os.path.join(os.path.dirname(os.path.abspath(__file__)), 'voices'))
_V = {}

def _voice(who):
    if who not in _V:
        import onnxruntime as o
        n = {'he': 'en_US-norman-medium', 'she': 'en_US-kristin-medium'}[who]; s = o.SessionOptions(); s.intra_op_num_threads = 1; s.log_severity_level = 3
        _V[who] = (o.InferenceSession(f'{VOICES}/{n}.onnx', s, providers=['CPUExecutionProvider']), json.load(open(f'{VOICES}/{n}.onnx.json')))
    return _V[who]

def utter(ipa, who='he', slow=1.0, loose=0.8, name='utter'):
    """The bare voice for a string of sounds. slow above 1 drawls; loose is how freely each sound is timed. The model's own chance is fed from the name, so a take is always the same."""
    s, c = _voice(who); ids = c['phoneme_id_map']; line_ = list(ids['^'])
    for ch in ipa:
        if ch in ids: line_ += ids['_'] + ids[ch]
    line_ += ids['_'] + ids['$']; import onnxruntime as o; o.set_seed(int(seed(name).integers(1, 2 ** 31 - 1)))
    x = s.run(None, {'input': np.array([line_], np.int64), 'input_lengths': np.array([len(line_)], np.int64), 'scales': np.array([0.55, slow, loose], np.float32)})[0].squeeze()
    return signal.resample_poly(x.astype(float), SR, c['audio']['sample_rate'])

KIND = dict(                                                                             # the sounds a tongue is made of: what a syllable begins with, its vowels, what it may end with
    soft=('m n l v w j ɹ', 'o ʊ ɑ ʌ ə ɔ aɪ', 'm n l'), old=('h m n v w l ɹ', 'ɔ ɑ ʌ ʊ oʊ ə', 'm n l ɹ'), harsh=('k ɡ ɹ s t z', 'ɑ ʌ ə ɪ ɛ', 'k s t x'),
    small=('m p b t j n l d', 'i ɪ ɛ u ʌ', 'p n'), sleepy=('m n w l h', 'ʊ ə ɔ ʌ', 'm n m'), sly=('s ʃ v l j tʃ', 'ɛ ɪ ə aɪ', 's n'), trade=('b ɡ d m v ɹ', 'ɑ ʌ oʊ ə ɔ', 'm n ɡ'))

def words(name, n=7, kind='soft', pause=0.25):
    r = seed((name, 'words')); a, v, z = [k.split() for k in KIND[kind]]; out = ''; done = 0
    while done < n:
        k = int(r.integers(1, 4)); lean = int(r.integers(0, k))
        for i in range(k): out += ('ˈ' if i == lean else '') + (a[r.integers(0, len(a))] if r.uniform() < 0.88 else '') + v[r.integers(0, len(v))] + (z[r.integers(0, len(z))] if r.uniform() < 0.3 else '')
        done += k; out += ', ' if r.uniform() < pause else ' '
    return out.rstrip(' ,') + '.'

def parted(x, gap=0.09, floor=0.045):
    """Where the voice is: (from, to) of every stretch of it that has no silence longer than gap within."""
    k = int(SR * 0.01); e = np.sqrt(np.convolve(x * x, np.ones(k) / k, 'same')); on = np.flatnonzero(e > floor * np.max(e))
    if len(on) == 0: return [(0, len(x))]
    cut = np.flatnonzero(np.diff(on) > int(SR * gap)); a = np.r_[on[0], on[cut + 1]]; b = np.r_[on[cut], on[-1]]; return [(int(max(0, p - k)), int(min(len(x), q + 2 * k))) for p, q in zip(a, b)]

def once(x, gap=0.07):
    """One cry only: the strongest stretch of what was uttered (a short word makes the synthesizer stammer)."""
    p = parted(x, gap); a, b = max(p, key=lambda q: np.sum(x[q[0]:q[1]] ** 2)); return shaped(x[a:b], 0.006, 0.05)

def upto(x, d):
    """No longer than d seconds, and ended between words."""
    p = parted(x); a = p[0][0]; b = max([q for _, q in p if q - a <= SR * d] or [min(len(x), a + int(SR * d))]); return shaped(x[a:b], 0.004, 0.06)

def babble(name, n=7, kind='soft', who='he', deeper=1.0, slow=1.0, pause=0.25, shut=0.0, ipa=None):
    """Speech in no language. deeper above 1 is a larger, older throat (and slower with it); shut is how nearly the mouth is closed: 0 speaks, 1 only hums."""
    x = utter(ipa or words(name, n, kind, pause), who, slow / deeper, 0.8, name); x = faster(x, 1.0 / deeper); x = once(x) if ipa and n == 1 else upto(x, 0.34 * n * slow + 0.5)
    if shut: x = eq(lp(x, 6000 - 5200 * shut, 1), ('peak', 280, 6 * shut, 1.0), ('peak', 900, -8 * shut, 1.0))
    return x

def whispered(x, dry=0.0, name='whispered'):
    """The same words without a voice: the shape of the mouth is kept, and air put through it."""
    n = 1024; hop = 256; w = np.hanning(n + 1)[:-1]; r = seed(name); y = np.concatenate([np.zeros(n), x, np.zeros(n * 2)]); out = np.zeros(len(y)); q = 26
    for i in range(0, len(y) - n, hop):
        m = np.log(np.abs(np.fft.rfft(y[i:i + n] * w)) + 1e-7); c = np.fft.irfft(m); c[q:-q] = 0; e = np.exp(np.fft.rfft(c).real); f = np.fft.rfft(r.standard_normal(n) * w) * e
        out[i:i + n] += np.fft.irfft(f, n) * w
    out = out[n:n + len(x)] / 18; out = eq(hp(out, 350), ('high', 2500, 5)); return out + dry * x

def hummed(notes, who='he', name='hummed', breath=0.02):
    """A tune with a shut mouth. Notes are (hertz, seconds)."""
    m = utter('mˈʌmmmmmmmm.', who, 2.4, 0.3, name); e = np.abs(m); a = np.flatnonzero(e > 0.25 * np.max(e)); m = m[a[0]:a[-1]]; m = m[int(len(m) * 0.25):int(len(m) * 0.75)]
    f = np.fft.rfft((m - m.mean()) * np.hanning(len(m)), 1 << 18); q = np.fft.rfftfreq(1 << 18, 1 / SR); k = (q > 60) & (q < 340); base = q[k][np.argmax(np.abs(f[k]))]; parts = []; t = 0.0
    for i, (h, d) in enumerate(notes):
        x = T(d + 0.10); g = h / base * (1 + 0.010 * np.sin(TAU * 5.0 * x) * np.minimum(1, x / 0.35) + 0.05 * np.exp(-x / 0.05) * (-1 if i % 2 else 1)); need = int(np.sum(g)) + 10
        loop = m if len(m) > need else np.concatenate([seamless(m, 0.05)] * (need // max(1, len(m) - int(SR * 0.05)) + 2)); y = np.interp(np.cumsum(g), np.arange(len(loop)), loop); parts.append((y * swell(d + 0.10, 0.06, 0.12), t, 1.0)); t += d
    y = mix(*parts); return y + fit(noise(len(y) / SR, (name, "b"), 400, 3000), len(y)) * breath * np.max(np.abs(y))
