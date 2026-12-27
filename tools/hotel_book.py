# The section of the dream book about the hotel. It stands in the book from the night its door has stood in one's dream; each chapter opens when what it is about
# has been met. What the chapters say stands in book/<language>/hotel.txt; here is which there are, what belongs to them and how their pages lie. Run from gen_data.py after book.py,
# by the same words (bcat, bch, tx, craft, mob).
bcat('hotel', 'hotel_card')
BOOK_CATS[-1]['apart'] = True

def _hotel(cid, icon, *items):
    """A chapter of the hotel with one page after its first words."""
    bch('hotel_' + cid, 'hotel', icon, items=list(items))

def _hotel_plain(*rows):
    """Chapters of words alone."""
    for cid, icon, *items in rows:
        _hotel(cid, icon, *items)
        tx()

# ---------------------------------------------------------------- how one comes there, and what is where
_hotel_plain(('door', 'hotel_door_mahogany'), ('card', 'hotel_card', 'hotel_card'))
_hotel('lobby', 'hotel_bell', 'hotel_booklet', 'hotel_booklets', 'hotel_guest_book'); mob('hotel_porter', scale=30); tx()
_hotel_plain(
    ('numbers', 'hotel_plate', 'hotel_key'), ('landing', 'hotel_vending'), ('out', 'hotel_suitcase_medium'), ('cloakroom', 'hotel_suitcase_large'),
    ('guest_card', 'hotel_guest_card', 'hotel_guest_card'), ('tips', 'hotel_tip', 'hotel_tip'), ('tremble', 'hotel_tea', 'hotel_tea', 'hotel_cocoa'), ('cozy', 'hotel_armchair'))

# ---------------------------------------------------------------- the floors
_hotel('linen', 'hotel_sheet', 'hotel_sheet'); tx(); craft('hotel_sheet', True); craft('hotel_linen', True)
_hotel_plain(
    ('flood', 'hotel_bath'), ('upside', 'hotel_chandelier'), ('garden', 'hotel_ivy', 'hotel_ivy', 'hotel_garden_glass'), ('night', 'hotel_sconce'), ('fears', 'minecraft:writable_book'),
    ('luggage', 'hotel_luggage', 'hotel_luggage', 'hotel_leather_tan'), ('yesterday', 'hotel_clock'), ('yours', 'minecraft:oak_planks'), ('hall', 'hotel_marble', 'hotel_marble', 'hotel_crystal'))

# ---------------------------------------------------------------- the staff and the guests
_hotel('bellhop', 'hotel_bellhop_spawn_egg', 'hotel_supper'); mob('hotel_bellhop', scale=34); tx()
_hotel('cart', 'hotel_suitcase_small'); mob('hotel_cart', scale=26); tx()
_hotel_plain(('paperer', 'hotel_wallpaper_damask_red'))
_hotel('liftman', 'minecraft:iron_door'); mob('hotel_liftman', scale=30)
_hotel('cat', 'hotel_cat_spawn_egg'); mob('hotel_cat', scale=52)
_hotel('matron', 'hotel_matron_spawn_egg', 'hotel_mint'); mob('hotel_matron', scale=24); tx()
_hotel('oversleeper', 'hotel_oversleeper_spawn_egg'); mob('hotel_oversleeper', scale=28); tx()
_hotel_plain(('neighbour', 'hotel_wallpaper_stripe_blue'), ('echo', 'minecraft:amethyst_shard'))
_hotel('manager', 'hotel_grand_clock', 'hotel_cane'); mob('hotel_manager', scale=19); tx(); tx(); tx(); tx()

# ---------------------------------------------------------------- rooms that cannot be
_hotel_plain(
    ('room_long', 'hotel_runner_red'), ('room_stairs', 'hotel_banquette'), ('room_two_doors', 'hotel_door_navy'), ('room_behind', 'hotel_mirror'), ('room_dollhouse', 'hotel_table'),
    ('room_falling', 'hotel_chandelier'))
_hotel('room_asleep', 'hotel_bed'); mob('hotel_sleeper', scale=30); tx()
_hotel('room_party', 'hotel_piano'); mob('hotel_dancer', scale=28); tx()
_hotel_plain(
    ('room_wrong_lift', 'hotel_radiator'), ('room_void', 'hotel_plate'), ('room_thirteen', 'hotel_clock'), ('room_breathing', 'hotel_wallpaper_fan_red'), ('room_mirror', 'hotel_mirror'),
    ('room_downpour', 'hotel_clock'), ('room_flip', 'hotel_runner_blue'), ('room_painting', 'hotel_picture'), ('room_door_tree', 'hotel_watering_can'), ('room_giant', 'hotel_slippers'),
    ('room_own', 'minecraft:red_bed'), ('room_one_lamp', 'hotel_table_lamp'), ('room_lights_out', 'hotel_bed'), ('room_cases', 'hotel_leather_oxblood'), ('room_nested', 'hotel_suitcase_large'),
    ('room_watchers', 'hotel_suitcase_medium'), ('room_two_times', 'hotel_clock'), ('room_cords', 'hotel_cord', 'hotel_cord'), ('room_echo_hall', 'hotel_marble_dark'),
    ('room_misplaced', 'minecraft:flower_pot'), ('room_selves', 'hotel_armchair'))

# ---------------------------------------------------------------- what comes home
_hotel('curios', 'hotel_umbrella', 'hotel_umbrella', 'hotel_lighter', 'hotel_hairpin')
_hotel_plain(
    ('bell', 'hotel_bell', 'hotel_bell'), ('sign', 'hotel_sign', 'hotel_sign'), ('robe', 'hotel_robe', 'hotel_robe', 'hotel_slippers'),
    ('livery', 'hotel_livery_cap', 'hotel_livery_cap', 'hotel_livery_coat', 'hotel_livery_trousers', 'hotel_livery_shoes'))
_hotel('through_door', 'hotel_through_door', 'hotel_through_door'); tx(); craft('hotel_through_door', True)
_hotel_plain(
    ('watering_can', 'hotel_watering_can', 'hotel_watering_can'), ('phone', 'hotel_phone', 'hotel_phone'), ('luggage_cart', 'hotel_luggage_cart', 'hotel_luggage_cart'),
    ('strange_key', 'hotel_strange_key', 'hotel_strange_key'), ('watch', 'hotel_watch', 'hotel_watch'))

# ---------------------------------------------------------------- the six drawings: how the hotel is built at home
def _family(names, *shown):
    """All of these belong to the chapter; of their recipes only some are drawn, the others go the same way."""
    c = BOOK_CH[-1]
    for n in names:
        i = f'{M}:{n}'
        if i not in c['items']:
            c['items'].append(i)
    c.setdefault('_shown', set()).update(n for n in names if n not in shown)
_DY = ('white', 'orange', 'magenta', 'light_blue', 'yellow', 'lime', 'pink', 'gray', 'light_gray', 'cyan', 'purple', 'blue', 'brown', 'green', 'red', 'black')
_WD = ('mahogany', 'walnut', 'cream', 'navy')

_hotel('plan_doors', 'hotel_plan_doors', 'hotel_plan_doors', 'hotel_plate', 'hotel_digit'); tx()
craft('hotel_door_mahogany', True)
_family([f'hotel_door_{x}' for x in _WD], 'hotel_door_mahogany')

_hotel('plan_walls', 'hotel_plan_walls', 'hotel_plan_walls', 'hotel_parquet_light', 'hotel_parquet_dark', 'hotel_parquet_star', 'hotel_tiles', 'hotel_tiles_green', 'hotel_plaster', 'hotel_ceiling', 'hotel_column',
       'hotel_velvet', 'hotel_rain_pane', 'hotel_mantel', 'hotel_lining', 'hotel_boards', 'hotel_rubble', 'hotel_marble', 'hotel_marble_dark', 'hotel_marble_column', 'hotel_balustrade', 'hotel_brass'); tx()
craft('hotel_wallpaper_damask_red')
craft('hotel_runner_red')
craft('hotel_panel_mahogany', True)
craft('hotel_skirting_mahogany')
craft('hotel_cornice_mahogany')
_family([f'hotel_wallpaper_{p}_{c}' for p in ('damask', 'stripe', 'sprig', 'lozenge', 'fan', 'moth') for c in _DY], 'hotel_wallpaper_damask_red')
_family([f'hotel_runner_{c}' for c in _DY], 'hotel_runner_red')
for _k in ('panel', 'skirting', 'cornice'):
    _family([f'hotel_{_k}_{x}' for x in _WD], f'hotel_{_k}_mahogany')
craft('hotel_leather_tan', True)
_family([f'hotel_leather_{x}' for x in ('tan', 'oxblood', 'green', 'navy', 'black')], 'hotel_leather_tan')

_hotel('plan_lights', 'hotel_plan_lights', 'hotel_plan_lights', 'hotel_door_lamp', 'hotel_sconce', 'hotel_table_lamp', 'hotel_chandelier', 'hotel_hearth', 'hotel_crystal'); tx()

_hotel('plan_furniture', 'hotel_plan_furniture', 'hotel_plan_furniture', 'hotel_armchair', 'hotel_banquette', 'hotel_bed', 'hotel_nightstand', 'hotel_dresser', 'hotel_wardrobe', 'hotel_table', 'hotel_tea_set',
       'hotel_suitcase_small', 'hotel_suitcase_medium', 'hotel_suitcase_large', 'hotel_curtain', 'hotel_portiere', 'hotel_radiator', 'hotel_mirror', 'hotel_picture', 'hotel_plant', 'hotel_coat_rack',
       'hotel_umbrella_stand', 'hotel_bath', 'hotel_basin', 'hotel_piano', 'hotel_luggage', 'hotel_coats', 'hotel_latch', 'hotel_shelf', 'hotel_quilted'); tx()

_hotel('plan_service', 'hotel_plan_service', 'hotel_plan_service', 'hotel_key_rack', 'hotel_vending', 'hotel_radio', 'hotel_clock', 'hotel_grand_clock', 'hotel_cord', 'hotel_wire'); tx()
craft('hotel_counter_mahogany', True)
_family([f'hotel_counter_{x}' for x in _WD], 'hotel_counter_mahogany')

_hotel('plan_lift', 'hotel_plan_lift', 'hotel_plan_lift', 'hotel_lift_panel', 'hotel_lift_door', 'hotel_lift_dial'); tx()
craft('hotel_lift_panel')
craft('hotel_lift_door')
craft('hotel_lift_dial')
