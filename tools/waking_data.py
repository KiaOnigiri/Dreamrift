# The chapter of false awakenings: its world, its things, its sounds. Run from gen_data.py after the data of the mod itself.
# ---------------------------------------------------------------- the world of false mornings: the upper world to the last figure, and nothing in it
w(f'{D}/{M}/dimension_type/waking.json', {'ultrawarm': False, 'natural': True, 'coordinate_scale': 1.0, 'has_skylight': True, 'has_ceiling': False, 'ambient_light': 0.0,
    'monster_spawn_light_level': 0, 'monster_spawn_block_light_limit': 0, 'piglin_safe': False, 'bed_works': True, 'respawn_anchor_works': False, 'has_raids': False,
    'logical_height': 384, 'min_y': -64, 'height': 384, 'infiniburn': '#minecraft:infiniburn_overworld', 'effects': f'{M}:waking'})
w(f'{D}/{M}/dimension/waking.json', {'type': f'{M}:waking', 'generator': {'type': f'{M}:waking', 'biome_source': {'type': 'minecraft:fixed', 'biome': 'minecraft:the_void'}}})
# whom one mind cannot hold still, however lucid
tag('entity_types', M, 'waking_not_held', [f'{M}:night_terror', f'{M}:dream_eater', f'{M}:sky_whale', f'{M}:sleeping_body', f'{M}:waking_coin'])

# ---------------------------------------------------------------- things
def _held(name, first, third, ground):
    """A flat thing that is held as what it is, by its own size, and shows its face to whoever holds it: a coin is not as large as a shield."""
    show = lambda turn, move, size: {'rotation': turn, 'translation': move, 'scale': [size] * 3}
    left = lambda turn, move, size: show([turn[0], -turn[1], -turn[2]], move, size)
    w(f'{A}/models/item/{name}.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{M}:item/{name}'}, 'display': {
        'firstperson_righthand': show(*first), 'firstperson_lefthand': left(*first), 'thirdperson_righthand': show(*third), 'thirdperson_lefthand': left(*third), 'ground': show(*ground)}})


_held('waking_coin', ([0, -28, 8], [-0.5, 3.4, -0.6], 0.32), ([0, 0, 0], [0, 2.4, 0.8], 0.3), ([0, 0, 0], [0, 2, 0], 0.34))
_held('waking_face', ([0, -24, 6], [-0.8, 3.9, -0.4], 0.56), ([0, 0, 0], [0, 3, 1], 0.5), ([0, 0, 0], [0, 2, 0], 0.5))

# ---------------------------------------------------------------- sounds
# (one file of a family is named: the family in tools/sound/waking.py says how many takes there are)
SOUNDS.update({
    'waking.stitch': (['waking_stitch1'], False), 'waking.seams': (['waking_seams'], False), 'waking.rooster': (['waking_rooster1'], False), 'waking.check': (['waking_check1'], False),
    'waking.lucid': (['waking_lucid'], False), 'waking.lucid_end': (['waking_lucid_end'], False),
    'item.waking_coin.toss': (['waking_coin_toss1'], False), 'item.waking_coin.fall': (['waking_coin_fall1'], False),
    'item.waking_coin.edge': (['waking_coin_edge1'], False), 'item.waking_coin.pillow': (['waking_coin_pillow1'], False),
    'waking.wary': (['waking_wary1'], False), 'waking.seen': (['waking_seen1'], False), 'waking.held': (['waking_held1'], False), 'waking.apart': (['waking_apart1'], False),
    'waking.hall': (['air_waking_hall'], True), 'waking.hall_far': (['waking_hall_far1'], False),
    'item.waking_face.throw': (['waking_face_throw1'], False), 'item.waking_face.stand': (['waking_face_stand1'], False),
})

# ---------------------------------------------------------------- what is seen in the air
for name, n in (('waking_stitch', 2), ('waking_leaf', 3)):
    w(f'{A}/particles/{name}.json', {'textures': [f'{M}:{name}_{k}' for k in range(n)]})
