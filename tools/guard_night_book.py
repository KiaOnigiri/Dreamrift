# The two chapters of the dream book about those who stand guard by night, in the section they share with the other two. The words stand in book/<language>/guard.txt. Run from gen_data.py after the other chapters.
if not any(_c['id'] == 'guard' for _c in BOOK_CATS):
    bcat('guard', 'moonflower')
    # it belongs with what one makes oneself, before the nightmares
    BOOK_CATS.insert(next(_k for _k, _c in enumerate(BOOK_CATS) if _c['id'] == 'nightmares'), BOOK_CATS.pop())
bch('guard_moonflower', 'guard', 'moonflower', items=['moonflower', 'moon_bulb', 'moon_petal', 'moon_tea', 'moon_tub'])
tx(); tx(); tx(); tx(); craft('moon_bulb'); craft('moon_tub'); craft('moon_tea')
bch('guard_spindle', 'guard', 'sentinel_spindle', items=['sentinel_spindle'])
tx(); tx(); tx(); tx(); craft('sentinel_spindle')
