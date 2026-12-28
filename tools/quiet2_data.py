# The second part of the quiet hour: what one can make and hold of it, and its sounds. Pictures: quiet_tex.py, quiet_mobs.py. Run from quiet_data.py, by the same words.
# ---------------------------------------------------------------- five minutes more, and the book of watches
imodel('quiet_logbook')
shapeless('quiet_logbook', ['minecraft:book', 'minecraft:feather', f'{M}:quiet_silver_hour'], 'quiet_logbook')
_Q2 = {'quiet.ticks_back': 'quiet_ticks_back'}
SOUNDS.update({k: ([v], False) for k, v in _Q2.items()})

# ---------------------------------------------------------------- the plush giant
imodel('quiet_plush_giant')
_add_tag('items', M, 'guards', [f'{M}:quiet_plush_giant'])
_add_tag('entity_types', M, 'guards', [f'{M}:quiet_plush_giant'])
_Q2 = {'quiet.golem.nod': 'quiet_iron_nods', 'quiet.golem.groan': 'quiet_iron_groans1', 'quiet.golem.turn': 'quiet_iron_turns1', 'quiet.golem.rust': 'quiet_rusts1', 'quiet.golem.polish': 'quiet_polishes1',
    'entity.quiet_plush_giant.sigh': 'quiet_plush_sighs1', 'entity.quiet_plush_giant.seam': 'quiet_plush_seams1', 'entity.quiet_plush_giant.hug': 'quiet_plush_hugs1', 'entity.quiet_plush_giant.step': 'quiet_plush_steps1'}
SOUNDS.update({k: ([v], False) for k, v in _Q2.items()})


# ---------------------------------------------------------------- he under the sculk, and his heart
imodel('quiet_sleeping_heart')
# (its cage comes with its picture, from quiet2_things_tex.py, and so do all the cocoons)
w(f'{A}/blockstates/quiet_sleeping_heart.json', {'variants': {'': {'model': f'{M}:block/quiet_sleeping_heart'}}})
block_self('quiet_sleeping_heart')
_add_tag('blocks', 'minecraft', 'mineable/hoe', [f'{M}:quiet_sleeping_heart'])
_Q2 = {'quiet.warden.breath': 'quiet_warden_breath1', 'quiet.warden.turn': 'quiet_warden_turns1', 'quiet.warden.purr': 'quiet_warden_purrs1', 'quiet.warden.sink': 'quiet_warden_sinks',
    'block.quiet_sleeping_heart.beat': 'quiet_heart_beats1', 'block.quiet_sleeping_heart.sleep': 'quiet_heart_sleeps', 'block.quiet_sleeping_heart.wake': 'quiet_heart_wakes'}
SOUNDS.update({k: ([v], False) for k, v in _Q2.items()})


# ---------------------------------------------------------------- a cocoon, and who comes out of it
w(f'{A}/models/item/quiet_cocoon.json', {'parent': f'{M}:block/quiet_cocoon'})
w(f'{A}/blockstates/quiet_cocoon.json', {'variants': {'hanging=false': {'model': f'{M}:block/quiet_cocoon'}, 'hanging=true': {'model': f'{M}:block/quiet_cocoon_hanging'}}})
block_self('quiet_cocoon')
shapeless('quiet_cocoon', [f'{M}:moth_lantern'] + ['minecraft:string'] * 4 + [f'{M}:dream_thread'] * 2, 'quiet_cocoon')
for _n in ('tongs', 'tongs_full', 'spoon', 'spoon_full'): imodel(f'quiet_{_n}', parent='minecraft:item/handheld')
imodel('quiet_ember'); imodel('quiet_spoonful')
# what glitters, to a magpie; and what somebody with such wings likes to sip
tag('items', M, 'quiet_shiny', [f'{M}:quiet_moonlight', f'{M}:quiet_silver_hour', 'minecraft:gold_nugget', 'minecraft:iron_nugget', 'minecraft:gold_ingot', 'minecraft:diamond', 'minecraft:emerald', 'minecraft:glowstone_dust', 'minecraft:amethyst_shard'])
tag('items', M, 'quiet_moon_moth_food', [f'{M}:dream_pollen', 'minecraft:honey_bottle', 'minecraft:sugar', 'minecraft:glow_berries', '#minecraft:small_flowers'])
_add_tag('entity_types', 'minecraft', 'fall_damage_immune', [f'{M}:quiet_moon_moth'])
_Q2 = {'entity.quiet_thief.step': 'quiet_thief_steps1', 'entity.quiet_thief.laugh': 'quiet_thief_laughs1', 'entity.quiet_thief.hurt': 'quiet_thief_squeaks1', 'entity.quiet_thief.death': 'quiet_thief_gone1',
    'quiet.forge.taken': 'quiet_ember_taken1', 'quiet.forge.back': 'quiet_ember_back1', 'quiet.forge.bellows': 'quiet_bellows1', 'quiet.forge.flare': 'quiet_forge_flares1', 'quiet.sack.scoop': 'quiet_sand_scooped1', 'quiet.sack.pour': 'quiet_sand_back1',
    'entity.quiet_magpie.ambient': 'quiet_magpie_chatters1', 'entity.quiet_magpie.peck': 'quiet_magpie_pecks1', 'entity.quiet_magpie.hurt': 'quiet_magpie_hurt1',
    'block.quiet_cocoon.stir': 'quiet_cocoon_stirs1', 'block.quiet_cocoon.tear': 'quiet_cocoon_tears1', 'block.quiet_cocoon.spin': 'quiet_cocoon_spun1', 'block.quiet_cocoon.open': 'quiet_cocoon_opens',
    'entity.quiet_moon_moth.wings': 'quiet_moon_moth_wings1', 'entity.quiet_moon_moth.ambient': 'quiet_moon_moth_rustles1', 'entity.quiet_moon_moth.hurt': 'quiet_moon_moth_hurt1', 'entity.quiet_moon_moth.sip': 'quiet_moon_moth_sips1', 'entity.quiet_moon_moth.tire': 'quiet_moon_moth_tires'}
SOUNDS.update({k: ([v], False) for k, v in _Q2.items()})
SOUNDS.update({'quiet.stripe': (['quiet_stripe'], False)})
_add_tag('entity_types', M, 'quiet_cat_prey', [f'{M}:quiet_magpie'])

# ---------------------------------------------------------------- stripes: what a guard does that is no fighter, when it goes about it grimly
w(f'{D}/{M}/damage_type/quiet_grim.json', {'message_id': f'{M}.quiet_grim', 'exhaustion': 0.0, 'scaling': 'never'})
for _t in ('bypasses_armor', 'no_impact', 'no_anger'):
    _add_tag('damage_type', 'minecraft', _t, [f'{M}:quiet_grim'])
