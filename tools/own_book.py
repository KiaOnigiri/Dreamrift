# What the dream book says of a number of one's own and of the wing beyond the hundredth. Two chapters stand among those of the hotel, for one may come upon them on the first floor or
# on the plane; the rest have a section of their own, which is there from the night the Porter offers a key without a number. The words stand in book/<language>/own.txt (those of the two
# in hotel.txt); here is which chapters there are, what belongs to them and how their pages lie. Run from gen_data.py after hotel_book.py.

def _wing(cid, cat, icon, items='', pages=1):
    bch(cid, cat, icon, items=items.split())
    for _ in range(pages):
        tx()


# ---- among the chapters of the hotel
_wing('wing_postcards', 'hotel', 'wing_postcard', 'wing_postcard')
_wing('wing_door', 'hotel', 'hotel_door_lamp')

# ---- a section of its own
bcat('own', 'own_key')
BOOK_CATS[-1]['apart'] = True
_wing('own_key', 'own', 'own_key', 'own_key', 2)
_wing('own_door', 'own', 'own_plate', 'own_plate', 2)
_wing('own_room', 'own', 'own_window', 'own_window', 3)
craft('own_window', True)
_wing('own_second', 'own', 'own_key_second', 'own_key_second')
_wing('wing_beyond', 'own', 'hotel_door_navy', pages=2)
_wing('wing_two', 'own', 'hotel_door_walnut')
_wing('wing_waltz', 'own', 'hotel_piano', pages=0)
mob('hotel_dancer', scale=26); tx()
_wing('wing_steps', 'own', 'hotel_slippers')
_wing('wing_clock', 'own', 'hotel_clock')
_wing('wing_dark', 'own', 'hotel_sconce')
_wing('wing_feather', 'own', 'minecraft:feather')
_wing('wing_liar', 'own', 'hotel_door_cream')
_wing('wing_gifts', 'own', 'wing_case', 'wing_case wing_view wing_chain wing_exit')
for _thing, _after in (('wing_case', 200), ('wing_view', 300), ('wing_chain', 500), ('wing_exit', 1000)):
    # (of a parcel nothing is said before it has been opened)
    spot([_thing])
    BOOK_BY['wing_gifts']['pages'][-1]['if'] = f'wing_gift_{_after}'
_wing('wing_staff', 'own', 'wing_exit')
_wing('wing_thirteen', 'own', 'hotel_plate')
_wing('wing_tag', 'own', 'wing_tag', 'wing_tag')
_wing('wing_cat', 'own', 'hotel_cat_spawn_egg', pages=0)
mob('wing_cat', scale=46); tx()
