"""Plain: a skin in as few tones as the game's own have.

What is lit by reckoning (tools/form.py) comes out with hundreds of tones, a hair apart; the game paints a creature with a dozen or two. Tones that lie nearer
to each other than the eye steps are made one, and a texel that differs a little from everything about it, which is dirt and not light, takes the tone of
what is about it. The skins named here go through it as they are saved (px.save). And a block that is half clear is so in three depths at the most, as the game's own glass."""
import numpy as np
from PIL import Image

STEP, HUE, LONE = 0.05, 0.022, 1.6
CALM = {f'entity/{n}.png' for n in '''
    underbed/doll_0 underbed/doll_1 underbed/paper_folk underbed/paper_flaps underbed/paper_behind underbed/paper_door
    stone_owl wonder_swing sky_whale sky_whale_withered wing_door wing_door_light lost_trader woven_guardian sandman nightmare sleepwalker sleepwalker_awake crypt_guard
    great_nightmare wandering_nightmare sleepless drowser uninvited first_dreamer rag_guardian dream_moth raft worn_cloak'''.split()}
# those who are to have fewer still: as many tones as a villager has
PLAINER = {f'entity/deep/{n}.png' for n in '''
    ferrywoman diver diver_named goldfish lamp_jelly_0 lamp_jelly_1 lamp_jelly_2 tailor_fish bundle thought stranger harpoon hook swing train
    statue_fisher statue_girl statue_lamplighter statue_postman statue_woman statue_kite'''.split()} | {'models/armor/deep_suit.png'}
# blocks and things that came out with more tones than a block or a thing of the game has
_WOOL = 'white orange magenta light_blue yellow lime pink gray light_gray cyan purple blue brown green red black'.split()
THINGS = {f'block/{n}.png' for n in '''
    belly_wall belly_seam bed_quilt bed_quilt_under hotel_rain_pane_night_0 hotel_rain_pane_night_1 hotel_rain_pane_night_2 hotel_rain_pane_night_3 nest_wattle nest_wattle_1 nest_wattle_2 nest_twigs
    twin_chest_side oniric_forge_side oniric_forge_front workbench_top workbench_top_on dream_loom_front trial_chest_front trial_chest_side rapids_chest_front memory_seam interpreter_top garden_bed_top
    lighthouse_lamp_lit offering_bowl_inside dream_gap hotel_table_lamp_lit music_box_inside bed_switch_box
    eater_trophy eater_trophy_1 rag_guardian dream_glaze_side deep_film nail_cracks trace_shadow hotel_rain_pane
    first_dream_orb moon_bridge dream_globe_glass deep_dream_glass moon_glass deep_paper_ice deep_glass'''.split()} | {
    f'block/bed_wax_{c}_body.png' for c in _WOOL} | {f'block/hotel_wallpaper_{k}_{c}_torn.png' for k in ('lozenge', 'stripe', 'damask', 'fan', 'sprig', 'moth') for c in _WOOL} | {f'item/{n}.png' for n in '''
    bed_fur hotel_through_door bed_broken_car dream_mobile bed_broken_soldier hotel_watch bed_travel_fort hotel_livery_trousers hotel_umbrella bed_broken_bear wind_chimes bed_sticker_pirates_water sleep_fish
    wing_postcard_4 hotel_hairpin'''.split()} | {f'misc/wonder_{n}.png' for n in ('lantern', 'feather', 'paper')}
# creatures and lights that are half clear in more depths than three
SHEER = {f'entity/{n}.png' for n in ('passerby', 'underbed/swirl', 'underbed/stream')}
# how wide a step is, for each
WIDE = {**dict.fromkeys(CALM, 1.0), **dict.fromkeys(PLAINER, 1.5), **dict.fromkeys(THINGS, 1.0), 'gui/deep_pearl_table.png': 0.8, 'block/bed_wax_white_body.png': 0.3,
    'entity/great_nightmare.png': 1.3, 'entity/rag_guardian.png': 1.3, 'entity/sleepless.png': 0.8, 'entity/drowser.png': 0.8, 'entity/worn_cloak.png': 0.8}
_M1 = np.array([[0.4122214708, 0.5363325363, 0.0514459929], [0.2119034982, 0.6806995451, 0.1073969566], [0.0883024619, 0.2817188376, 0.6299787005]])
_M2 = np.array([[0.2104542553, 0.7936177850, -0.0040720468], [1.9779984951, -2.4285922050, 0.4505937099], [0.0259040371, 0.7827717662, -0.8086757660]])


def _seen(colours, wide=1.0):
    """As the eye sees them (OKLab), in steps. wide: how much wider than the common one a step is."""
    c = colours.astype(np.float64) / 255.0
    c = np.where(c <= 0.04045, c / 12.92, ((c + 0.055) / 1.055) ** 2.4)
    return np.cbrt(c @ _M1.T) @ _M2.T / np.array([STEP, HUE, HUE]) / wide


def sheer(a, most=3):
    """How clear each texel is: whole, gone, or one of a few depths between."""
    half = (a > 0) & (a < 255)
    depths, often = np.unique(a[half], return_counts=True)
    if len(depths) <= most:
        return a
    mid = np.interp((np.arange(most) + 0.5) / most, (np.cumsum(often) - often / 2) / often.sum(), depths)
    for _ in range(12):
        k = np.abs(depths[:, None] - mid[None]).argmin(1)
        mid = np.array([np.average(depths[k == j], weights=often[k == j]) if (k == j).any() else mid[j] for j in range(most)])
    out = a.copy()
    out[half] = np.round(mid)[np.abs(a[half][:, None] - mid[None]).argmin(1)]
    return out


def calm(img, wide=1.0):
    a = np.asarray(img.convert('RGBA')).copy()
    h, w = a.shape[:2]
    on = a[..., 3] > 0
    if not on.any():
        return img
    tones, which, often = np.unique(a[on][:, :3], axis=0, return_inverse=True, return_counts=True)
    s = _seen(tones, wide); which = which.reshape(-1)
    lead = []
    for i in np.argsort(-often, kind='stable'):
        if not lead or np.min(np.linalg.norm(s[lead] - s[i], axis=1)) > 1.0:
            lead.append(i)
    mid = s[lead].copy()
    for _ in range(12):
        k = ((s[:, None] - mid[None]) ** 2).sum(2).argmin(1)
        for j in range(len(mid)):
            if (k == j).any():
                mid[j] = np.average(s[k == j], axis=0, weights=often[k == j])
    # each group is shown by that tone of its own which lies nearest its middle and is seen often
    shown = np.zeros((len(mid), 3), np.uint8)
    for j in range(len(mid)):
        m = np.where(k == j)[0]
        if len(m):
            shown[j] = tones[m[(np.linalg.norm(s[m] - mid[j], axis=1) - 0.05 * np.log1p(often[m])).argmin()]]
    idx = np.full((h, w), -1); idx[on] = k[which]
    steps = _seen(shown, wide)
    for _ in range(2):
        near = np.full((4, h, w), -1)
        near[0, 1:] = idx[:-1]; near[1, :-1] = idx[1:]; near[2, :, 1:] = idx[:, :-1]; near[3, :, :-1] = idx[:, 1:]
        same = (near[:, None] == near[None]) & (near[None] >= 0)
        votes = same.sum(1)                                               # how many of the four are of the tone of the i-th
        best = votes.argmax(0)
        to = np.take_along_axis(near, best[None], 0)[0]
        lone = on & ((near >= 0).sum(0) >= 3) & ~(near == idx[None]).any(0) & (votes.max(0) >= 2)
        lone &= np.linalg.norm(steps[to] - steps[idx], axis=2) < LONE
        idx = np.where(lone, to, idx)
    a[on, :3] = shown[idx[on]]
    return Image.fromarray(a)


def _tones(img):
    a = np.asarray(img.convert('RGBA')).reshape(-1, 4)
    return len(np.unique(a[a[:, 3] > 0], axis=0))


def settled(img, name):
    """As this pass leaves the picture of that name: it goes through till it loses hardly any more, and one that has been through is left as it is. Whoever draws with the picture of a block before
    this pass has come to it asks here (the screens of the stations: tex13.py)."""
    for _ in range(6 if name in THINGS else 0):
        now = calm(img, WIDE[name])
        if _tones(img) <= _tones(now) + 3:
            break
        img = now
    if name in THINGS or name in SHEER:
        a = np.asarray(img.convert('RGBA')).copy(); depth = sheer(a[..., 3])
        if (depth != a[..., 3]).any():
            a[..., 3] = depth; img = Image.fromarray(a)
    return img


if __name__ == '__main__':
    # blocks and things some of the passes save by themselves, without asking px.save
    import os
    from px import OUT
    done, there = 0, [n for n in sorted(THINGS | SHEER) if os.path.exists(os.path.join(OUT, n))]
    for name in there:
        p = os.path.join(OUT, name)
        was = Image.open(p).convert('RGBA'); img = settled(was, name)
        if img is not was:
            img.save(p); done += 1
    print('%d of %d pictures in fewer tones' % (done, len(there)))
