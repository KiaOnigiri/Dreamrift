"""The last word on what a thing is broken by and what one has of it then: for whatever the game itself has a rule (leaves, ore, cloth, the frame of a picture), it is the game's.
Run by gen_data.py after everything else. What DevBreaks writes down (-Ddreamrift.breaks=1) shows whether anything is broken in a way nobody has thought of."""
import json, os

_D = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources', 'data')


def _has(name, add=(), drop=()):
    p = os.path.join(_D, 'minecraft', 'tags', 'blocks', name + '.json')
    t = json.load(open(p, encoding='utf-8')) if os.path.exists(p) else {'replace': False, 'values': []}
    v = [x for x in t['values'] if x not in ['dreamrift:' + d for d in drop]]
    t['values'] = v + ['dreamrift:' + a for a in add if 'dreamrift:' + a not in v]
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, 'w', encoding='utf-8') as f:
        json.dump(t, f, ensure_ascii=False, indent=2); f.write('\n')


# gilded moulding is wood under its gold, a picture hangs in a frame of wood, and what has come down from a ceiling is shovelled away
_has('mineable/pickaxe', drop=('hotel_gilt', 'hotel_rubble'))
_has('mineable/axe', add=('hotel_gilt', 'hotel_picture', 'deep_frame'))
_has('mineable/shovel', add=('hotel_rubble',))
# a weathervane is brass
_has('mineable/pickaxe', add=('cockerel_trophy',))
# cloth by the block goes under the shears as wool does
_has('wool', add=('cloud_wool', 'hotel_velvet', 'hotel_linen', 'hotel_lining', 'hotel_quilted', 'deep_linen', 'deep_flannel', 'deep_hair', 'deep_stitch', 'deep_piping'))

_SILK = {'condition': 'minecraft:match_tool', 'predicate': {'enchantments': [{'enchantment': 'minecraft:silk_touch', 'levels': {'min': 1}}]}}
_SHEARS = {'condition': 'minecraft:match_tool', 'predicate': {'items': ['minecraft:shears']}}


def _first(name, *children):
    with open(os.path.join(_D, 'dreamrift', 'loot_tables', 'blocks', name + '.json'), 'w', encoding='utf-8') as f:
        json.dump({'type': 'minecraft:block', 'pools': [{'rolls': 1, 'bonus_rolls': 0, 'entries': [{'type': 'minecraft:alternatives', 'children': list(children)}]}]}, f, ensure_ascii=False, indent=2)
        f.write('\n')


# leaves: themselves by shears or with a soft touch, and now and then a sapling
_first('sleep_leaves',
       {'type': 'minecraft:item', 'name': 'dreamrift:sleep_leaves', 'conditions': [{'condition': 'minecraft:any_of', 'terms': [_SHEARS, _SILK]}]},
       {'type': 'minecraft:item', 'name': 'dreamrift:sleep_sapling', 'conditions': [{'condition': 'minecraft:survives_explosion'},
           {'condition': 'minecraft:table_bonus', 'enchantment': 'minecraft:fortune', 'chances': [0.07, 0.085, 0.105, 0.13]}]})
# ore: itself with a soft touch; else what is in it, and with luck more of that
_first('onirite_ore',
       {'type': 'minecraft:item', 'name': 'dreamrift:onirite_ore', 'conditions': [_SILK]},
       {'type': 'minecraft:item', 'name': 'dreamrift:raw_onirite', 'functions': [{'function': 'minecraft:apply_bonus', 'enchantment': 'minecraft:fortune', 'formula': 'minecraft:ore_drops'},
           {'function': 'minecraft:explosion_decay'}]})


def _more(name, *pools, functions=None):
    """What there is besides the thing itself: what has gathered in it. functions: what of its state goes along with it."""
    p = os.path.join(_D, 'dreamrift', 'loot_tables', 'blocks', name + '.json')
    t = json.load(open(p, encoding='utf-8'))
    if functions:
        t['pools'][0]['entries'][0]['functions'] = functions
    t['pools'] += pools
    with open(p, 'w', encoding='utf-8') as f:
        json.dump(t, f, ensure_ascii=False, indent=2); f.write('\n')


def _is(name, **props):
    return {'condition': 'minecraft:block_state_property', 'block': 'dreamrift:' + name, 'properties': props}


# whoever takes a lantern down or a clam up has what had gathered in it
_more('moth_lantern', *({'rolls': 1, 'bonus_rolls': 0, 'conditions': [_is('moth_lantern', pollen=str(n))],
                         'entries': [{'type': 'minecraft:item', 'name': 'dreamrift:dream_pollen', 'functions': [{'function': 'minecraft:set_count', 'count': n, 'add': False}]}]} for n in (1, 2, 3)))
_more('deep_clam', {'rolls': 1, 'bonus_rolls': 0, 'conditions': [_is('deep_clam', pearl='true')], 'entries': [{'type': 'minecraft:item', 'name': 'dreamrift:deep_pearl'}]})
# a cone of incense that has burnt halfway down is no new one when it has been taken up
_more('sleep_incense', functions=[{'function': 'minecraft:copy_state', 'block': 'dreamrift:sleep_incense', 'properties': ['burnt'],
                                   'conditions': [{'condition': 'minecraft:inverted', 'term': _is('sleep_incense', burnt='0')}]}])
