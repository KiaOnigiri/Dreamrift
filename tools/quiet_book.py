# The section of the dream book about the quiet hour. It stands in the book from the day one has seen somebody who sleeps badly, or holds a bottle of night; each chapter opens when what it is about has been met.
# What the chapters say stands in book/<language>/quiet.txt; here is which there are, what belongs to them and how their pages lie. Run from gen_data.py after book.py, by the same words (bcat, bch, tx, craft, mob).
bcat('quiet', 'quiet_chair')
BOOK_CATS[-1]['apart'] = True

def _quiet(cid, icon, *items):
    bch('quiet_' + cid, 'quiet', icon, items=list(items))

# ---------------------------------------------------------------- how one comes there, and how it is there
_quiet('restless', 'minecraft:blue_bed'); tx()
_quiet('chair', 'quiet_chair', 'quiet_chair'); tx(); craft('quiet_chair', True)
for _c, _i in (('island', 'minecraft:grass_block'), ('sleep', 'minecraft:note_block'), ('noise', 'minecraft:sculk_sensor'), ('hands', 'minecraft:white_wool'), ('pillow', 'quiet_pillow'), ('light', 'quiet_moonlight'), ('clock', 'minecraft:clock')):
    _quiet(_c, _i); tx()

# ---------------------------------------------------------------- who comes
for _c, _i, _s in (('sleepless', 'sleepless_spawn_egg', 30), ('mosquito', 'minecraft:spider_eye', 44), ('drop', 'minecraft:water_bucket', 44), ('creak', 'minecraft:oak_planks', 28), ('draught', 'minecraft:paper', 40), ('shadow', 'minecraft:black_carpet', 34),
        ('thought', 'minecraft:ink_sac', 44), ('alarm', 'alarm_clock', 46), ('cat', 'minecraft:cod', 50)):
    _quiet(_c, _i); mob('quiet_' + _c, scale=_s)
_quiet('cockerel', 'cockerel_trophy', 'cockerel_trophy'); mob('quiet_cockerel', scale=12); tx()

# ---------------------------------------------------------------- whose sleep, and what else needs a quiet night
_quiet('sleepers', 'minecraft:red_bed'); tx()
_quiet('things', 'minecraft:candle'); tx()
_quiet('candle', 'quiet_unfading_candle', 'quiet_unfading_candle'); tx()
_quiet('egg', 'quiet_egg', 'quiet_egg'); tx(); tx(); 
_quiet('garden', 'minecraft:carrot'); tx()
for _c, _i, _s in (('chill', 'minecraft:ice', 28), ('moth', 'minecraft:wheat', 40), ('snail', 'minecraft:brick', 38)):
    _quiet(_c, _i); mob('quiet_' + _c, scale=_s)

# ---------------------------------------------------------------- what one has of it
_quiet('pay', 'quiet_silver_hour', 'quiet_silver_hour'); tx()
_quiet('watchman', 'quiet_night_light', 'quiet_night_light', 'quiet_felt_soles', 'quiet_moon_feed', 'quiet_owl_lens'); tx()
_quiet('gear', 'quiet_nightcap', 'quiet_nightcap', 'quiet_earplugs', 'quiet_sleep_mask', 'quiet_rattle')
_quiet('service', 'quiet_folding_chair', 'quiet_folding_chair'); tx()
_quiet('thrower', 'quiet_pillow_thrower', 'quiet_pillow_thrower', 'quiet_plan_thrower'); tx(); craft('quiet_pillow_thrower', True)
_quiet('box', 'quiet_lullaby_box', 'quiet_lullaby_box', 'quiet_plan_box'); tx(); craft('quiet_lullaby_box', True)
_quiet('watch_cat', 'quiet_cat_cushion', 'quiet_cat_cushion'); tx()
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'quiet2_book.py'), encoding='utf-8').read())      # and of its second part
