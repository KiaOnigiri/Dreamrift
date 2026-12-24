"""Looks through the finished files: python3 -W ignore tools/listen_sounds.py. What is too loud or too soft for its kind, clicks at its ends, breaks at its seam, is silent or cut off."""
import os, subprocess, sys
import numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gen_sounds
from sound import made, kit
S = made.OUT; bad = 0

def read(f):
    n = 2 if subprocess.run(['ffprobe', '-v', 'error', '-show_entries', 'stream=channels', '-of', 'csv=p=0', f], capture_output=True, text=True).stdout.strip() == '2' else 1
    return np.frombuffer(subprocess.run(['ffmpeg', '-loglevel', 'error', '-i', f, '-f', 'f32le', '-'], capture_output=True).stdout, '<f4').astype(float).reshape(-1, n).T
total = 0
for l in open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'sound_files.txt')).read().split():
    f = os.path.join(S, l + '.ogg')
    if not os.path.exists(f): print('no file', l); bad += 1; continue
    if l not in made.MADE: continue
    x = read(f); how = made.MADE[l][3]; w = []; total += x.shape[-1] / kit.SR
    if x.shape[-1] < 200: print('empty', l); bad += 1; continue
    want = how['loud']; have = kit.loudness(x); peak = np.max(np.abs(x)); e = np.max(np.abs(x), axis=0)
    if abs(have - want) > 2.5 and not (have < want and peak > 0.6): w.append(f'loudness {have:.1f}, wanted {want}')
    if peak > 1.02: w.append(f'peak {peak:.2f}')
    if how.get('loop'):
        a, b = x[:, :2048], x[:, -2048:]; s = np.max(np.abs(x[:, 0] - x[:, -1])); u = np.max(np.abs(np.diff(x, axis=1)))
        if s > max(u, 0.004): w.append(f'a step of {s:.4f} at the seam (largest inside {u:.4f})')
        r = [np.sqrt(np.mean(q ** 2)) for q in (x[:, -22050:], x[:, :22050])]
        if max(r) / (min(r) + 1e-9) > 2.6: w.append('the seam is heard: %.4f against %.4f' % tuple(r))
    else:
        if e[0] > 0.06: w.append(f'starts with a click {e[0]:.3f}')
        if e[-1] > 0.02: w.append(f'ends with a click {e[-1]:.3f}')
        q = np.sqrt(np.mean(x[:, -int(kit.SR * 0.02):] ** 2))
        if q > 0.025 and q > 0.25 * np.sqrt(np.mean(x ** 2)): w.append(f'is cut off ({q:.3f})')
    if abs(np.mean(x)) > 0.01: w.append('leans to one side')
    if w: bad += 1; print(l + ':', '; '.join(w))
print(f'{bad} to look at; {total / 60:.0f} minutes of sound')
