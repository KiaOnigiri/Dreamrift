# «Under the bed»: the section of the dream book about the child's room. Its pictures are drawn in wax, by a hand that is five years old
# (bed_draw.py), and under each stands what that hand would say. The rest is said as the whole book says it. The words stand in
# book/<language>/bed.txt; here is which chapters there are, what belongs to them and how their pages lie. Run from gen_data.py after book.py.
bcat('bed', 'bed_flashlight')
BOOK_CATS[-1]['apart'] = True

def draw(name, high):
    """A page with a drawing on it, and what the one who drew it says of it."""
    _cur[0]['pages'].append({'t': 'draw', 'img': f'{M}:textures/gui/bed/{name}.png', 'h': high, 'k': _key()})

def _bed(cid, icon, *items):
    bch('bed_' + cid, 'bed', icon, items=list(items))

def _drawn(*rows):
    """Chapters that begin with a drawing: name, icon, drawing, its height, how many pages of words come after it, the things that belong to it."""
    for cid, icon, name, high, pages, *items in rows:
        _bed(cid, icon, *items)
        draw(name, high)
        for _ in range(pages):
            tx()

# ================================================================ the room and its night
_drawn(
    ('light', mc('red_bed'), 'light', 76, 2), ('room', 'bed_spool_table', 'room', 80, 3), ('night', mc('clock'), 'night', 72, 2), ('child', 'bed_garland', 'child', 76, 2),
    ('shoebox', 'bed_paper', 'shoebox', 66, 1), ('badges', 'bed_badge_1', 'badges', 64, 1, *[f'bed_badge_{n}' for n in range(1, 8)]), ('carpet', 'bed_thread', 'carpet', 70, 1),
    ('town', 'bed_key', 'town', 72, 1, 'bed_key'), ('desk', 'bed_clip', 'desk', 74, 1))
_bed('finds', 'bed_button', *['bed_' + n for n in ('button', 'thread', 'spring', 'cog', 'rubber_band', 'cotton', 'bead', 'marble', 'coin', 'clip', 'paper', 'matchbox', 'spool')])
spot(['bed_button', 'bed_thread', 'bed_spring']); tx()

# ================================================================ toys, and what one does with them
_drawn(
    ('mending', 'bed_broken_yoyo', 'mending', 66, 2, *['bed_broken_' + n for n in ('yoyo', 'slingshot', 'water_pistol', 'top', 'car', 'bear', 'soldier')]),
    ('flashlight', 'bed_flashlight', 'torch', 66, 1, 'bed_flashlight'), ('yoyo', 'bed_yoyo', 'yoyo', 56, 1, 'bed_yoyo'), ('slingshot', 'bed_slingshot', 'sling', 56, 1, 'bed_slingshot'),
    ('water_pistol', 'bed_water_pistol', 'pistol', 56, 1, 'bed_water_pistol'), ('top', 'bed_top', 'top', 56, 1, 'bed_top'), ('paper_plane', 'bed_paper_plane', 'plane', 50, 1, 'bed_paper_plane'),
    ('car', 'bed_car', 'car', 56, 1, 'bed_car'), ('bear', 'bed_bear', 'bear', 70, 1, 'bed_bear'), ('squad', 'bed_soldier', 'squad', 66, 2, 'bed_soldier'), ('captain', 'bed_coin', 'captain', 72, 1),
    ('fort', 'bed_blanket', 'fort', 72, 3, 'bed_peg', 'bed_blanket', 'bed_matchbox_bed', 'bed_spool_table', 'bed_pencil_case'))
_bed('bricks', 'bed_brick_cube_red', *[f'bed_brick_{f}_{c}' for f in ('cube', 'plate', 'slope', 'half', 'pillar', 'clear')
                                       for c in ('white', 'orange', 'magenta', 'light_blue', 'yellow', 'lime', 'pink', 'gray', 'light_gray', 'cyan', 'purple', 'blue', 'brown', 'green', 'red', 'black')])
spot(['bed_brick_cube_red', 'bed_brick_slope_yellow', 'bed_brick_clear_light_blue']); craft('bed_brick_cube_red', True); craft('bed_brick_clear_light_blue', True)
_cur[0]['_shown'] |= {n for n in _RECIPES if n.startswith('bed_brick_')}
_drawn(
    ('defence', 'bed_domino', 'defence', 66, 2, 'bed_book_pile', 'bed_caltrops', 'bed_domino', 'bed_garland'),
    ('crayons', 'bed_crayon_yellow', 'crayons', 76, 3, *['bed_crayon_' + n for n in ('yellow', 'brown', 'blue', 'green', 'red', 'black', 'pink', 'white')]))
_bed('album', 'bed_album', 'bed_album', 'bed_drawing'); spot(['bed_album', 'bed_drawing']); tx()
_drawn(('friend', 'bed_drawing', 'friend', 74, 2))

# ================================================================ who gets up in the dark
_drawn(('dust', 'bed_cotton', 'dust', 72, 0)); mob('bed_dust_bunny', scale=34)
_drawn(('sock_snake', 'bed_sock', 'sock', 66, 0, 'bed_sock')); mob('bed_sock_snake', scale=24)
_drawn(('broken', 'bed_spring', 'broken', 72, 0)); mob('bed_broken_soldier', scale=26)
_drawn(('branch', mc('dead_bush'), 'branch', 72, 1))
_bed('travel_fort', 'bed_travel_fort', 'bed_travel_fort'); spot(['bed_travel_fort'])
_drawn(
    ('door', 'bed_door_wax', 'door', 70, 1, 'bed_door_wax'),
    # the fourth night and those after it
    ('doll_house', 'bed_cup', 'house', 82, 1, 'bed_cup', 'bed_needle', 'bed_scrap', 'bed_cocoa'), ('doll', 'bed_black_button', 'doll', 76, 2, 'bed_black_button'),
    ('seamstress', 'bed_needle', 'seamstress', 72, 2, 'bed_needle', 'bed_scrap', 'bed_slippers', 'bed_parachute'))
_bed('rapier', 'bed_rapier', 'bed_rapier'); spot(['bed_rapier'])
_drawn(
    ('wardrobe', 'bed_fur', 'wardrobe', 82, 2, 'bed_fur', 'bed_silk', 'bed_hook', 'bed_lavender', 'bed_candle'), ('moth', 'bed_lavender', 'moth', 72, 1, 'bed_lavender', 'bed_candle'),
    ('hamster', 'bed_seed', 'hamster', 72, 1, 'bed_seed'), ('grapple', 'bed_grapple', 'grapple', 60, 1, 'bed_grapple'),
    ('sitter', 'bed_wear_hat', 'sitter', 86, 2, *['bed_wear_' + n for n in ('hat', 'scarf', 'robe', 'jumper', 'shirt', 'belt', 'trousers')]), ('hand', 'bed_wear_scarf', 'hand', 70, 1),
    ('vial', 'bed_vial', 'vial', 58, 1, 'bed_vial'), ('below', 'bed_coin', 'below', 66, 1), ('bogey', 'bed_crayon_white', 'bogey', 92, 3), ('bogey_after', 'bed_cotton', 'bogey_after', 66, 2))
draw('bogey_again', 84); tx()
_drawn(('star_lamp', 'bed_star_lamp', 'star_lamp', 66, 1, 'bed_star_lamp'))

# ================================================================ behind the back of the wardrobe
_drawn(('others', 'bed_pillow', 'others', 78, 3, 'bed_pillow'), *[('others_' + r, 'bed_lost_' + r, r, 74, 1, 'bed_lost_' + r) for r in ('pirates', 'space', 'castle', 'dinos', 'dacha')])
_drawn(
    ('dread_height', 'bed_pillow', 'height', 78, 1), ('dread_water', mc('water_bucket'), 'water', 72, 1), ('dread_storm', mc('lightning_rod'), 'storm', 74, 1), ('dread_silence', mc('note_block'), 'silence', 72, 1))
for _r, _i in (('pirates', 'bed_ship_bottle'), ('space', 'bed_glow_star'), ('castle', 'bed_shield'), ('dinos', 'bed_plough'), ('dacha', 'bed_jam')):
    _bed('gift_' + _r, _i, _i); spot([_i])
_drawn(('books', 'bed_page', 'books', 70, 1), ('book_1', mc('paper'), 'book_1', 72, 1), ('book_2', mc('oak_trapdoor'), 'book_2', 76, 1), ('book_3', 'bed_book_wax', 'book_3', 74, 1, 'bed_book_wax'))
_bed('pages', 'bed_mark', 'bed_page', 'bed_mark'); spot(['bed_page']); spot(['bed_mark'])
_drawn(('stickers', 'bed_sticker', 'stickers', 66, 1, 'bed_sticker'))
