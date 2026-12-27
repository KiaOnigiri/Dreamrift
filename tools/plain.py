"""Plain: a skin in as few tones as the game's own have.

What is lit by reckoning (tools/form.py) comes out with hundreds of tones, a hair apart; the game paints a creature with a dozen or two. Tones that lie nearer
to each other than the eye steps are made one, and a texel that differs a little from everything about it, which is dirt and not light, takes the tone of
what is about it. The skins named here go through it as they are saved (px.save)."""
import numpy as np
from PIL import Image

STEP, HUE, LONE = 0.05, 0.022, 1.6
CALM = {f'entity/{n}.png' for n in '''
    hotel_giant hotel_giant_arm hotel_paperer hotel_great_dial hotel_oversleeper_0 hotel_oversleeper_1 hotel_oversleeper_2 hotel_oversleeper_3 hotel_matron hotel_porter hotel_manager
    hotel_dancer_0 hotel_dancer_1 hotel_dancer_2 hotel_dancer_3 hotel_bellhop hotel_cart hotel_luggage_cart hotel_beyond hotel_service_passage hotel_liftman hotel_ghost_dial
    bed/hamster bed/sitter bed/moth bed/doll_0 bed/doll_1 bed/lug_face bed/hush bed/pike
    stone_owl wonder_swing sky_whale sky_whale_withered wing_door wing_door_light lost_trader woven_guardian sandman nightmare sleepwalker sleepwalker_awake crypt_guard'''.split()}
# those who are to have fewer still: as many tones as a villager has
PLAINER = {f'entity/deep/{n}.png' for n in '''
    ferrywoman diver diver_named goldfish lamp_jelly_0 lamp_jelly_1 lamp_jelly_2 tailor_fish bundle thought stranger harpoon hook swing train
    statue_fisher statue_girl statue_lamplighter statue_postman statue_woman statue_kite'''.split()}
_M1 = np.array([[0.4122214708, 0.5363325363, 0.0514459929], [0.2119034982, 0.6806995451, 0.1073969566], [0.0883024619, 0.2817188376, 0.6299787005]])
_M2 = np.array([[0.2104542553, 0.7936177850, -0.0040720468], [1.9779984951, -2.4285922050, 0.4505937099], [0.0259040371, 0.7827717662, -0.8086757660]])


def _seen(colours, wide=1.0):
    """As the eye sees them (OKLab), in steps. wide: how much wider than the common one a step is."""
    c = colours.astype(np.float64) / 255.0
    c = np.where(c <= 0.04045, c / 12.92, ((c + 0.055) / 1.055) ** 2.4)
    return np.cbrt(c @ _M1.T) @ _M2.T / np.array([STEP, HUE, HUE]) / wide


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
