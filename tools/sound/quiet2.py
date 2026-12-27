"""The sounds of the second part of the quiet hour: a clock that is put back, somebody of iron who sleeps for the first time in his life, somebody under the sculk who hears everything."""
from .foley import *
from .speech import *
from .made import *
from .bed import kid, room, small, paint_, groan, spring, tin
from .life import dust, heart
from .things import shimmer, click, clink
from .dreams import notes, chord, out_of
from .air import S, both, gale, bed_ as still, strewn, spread
from .music import box, cel, hrp, bow, sing, bwl, gls, flt
from .quiet import low, hush_, env_

# ------------------------------------------------------------------------------------------------------------------ five minutes more

@sound('quiet_ticks_back', 1, THING, fade=1.0)
def _(n, i):
    """A long way up somebody lays a finger on the great hand and pushes it back: five teeth of the wheel, each a little lower, the works groan, and it stands."""
    parts = [(lev(add(tick((n, k), 620 - 34 * k, 2600, 0.006), knock((n, k, 'w'), 190 - 8 * k, 0.12, 0.10, 'wood', 0.7) * 0.8), -24), 0.10 + 0.19 * k + 0.012 * k * k) for k in range(5)]
    f = hz('E3'); hum_ = bell(f * 0.9994, 2.6, 'church', 2.2, 0.35, 0.0016, 0.03, (n, 'b'))
    return inside(mix(*parts, (lev(creak(n, 1.05, 46, 30, ((230, 9), (540, 8), (1180, 7)), 0.2), -31), 0.05), (lev(low((n, 'l'), 0.7, 52), -30), 1.18), (lev(hum_, -30), 1.16)), 'sky', 0.34)
