# Two stranger ones that stand guard (1.5.0): one's own shadow and the teller of tales. Run from gen_data.py after guard_night_data.py.
imodel('shadow_pin', parent='minecraft:item/handheld')
tag('blocks', M, 'shadow_presses', ['#minecraft:buttons', 'minecraft:lever', '#minecraft:wooden_doors', '#minecraft:wooden_trapdoors', '#minecraft:fence_gates', 'minecraft:note_block', 'minecraft:bell'])
w(f'{D}/{M}/damage_type/pinned_shadow.json', {'message_id': f'{M}.pinned_shadow', 'exhaustion': 0.1, 'scaling': 'never'})
# made after the cup from the table of one's double, which stays with its owner (item/KeepsTrophyRecipe)
shaped('shadow_pin', [' T ', 'SIS', ' N '], {'T': f'#{M}:trophies/double', 'S': f'{M}:nightmare_scrap', 'I': 'minecraft:iron_ingot', 'N': 'minecraft:iron_nugget'}, 'shadow_pin', 2)
_p = f'{D}/{M}/recipes/shadow_pin.json'
_r = json.load(open(_p, encoding='utf-8'))
_r['type'] = f'{M}:keeps_trophy'
w(_p, _r)

from sound import events as _events
_events.NEW.update({
    'entity.pinned_shadow.pin': ('shadow_pin', 'Отходит тень', 'Shadow comes off'),
    'entity.pinned_shadow.strike': ('shadow_strike', 'Тень бьёт', 'Shadow strikes'),
    'entity.pinned_shadow.shoot': ('shadow_shoot', 'Тень стреляет', 'Shadow shoots'),
    'entity.pinned_shadow.press': ('shadow_press', 'Тень нажимает', 'Shadow presses'),
    'entity.pinned_shadow.fade': ('shadow_fade', 'Тень тает на свету', 'Shadow melts in the light'),
    'entity.pinned_shadow.back': ('shadow_back', 'Тень возвращается', 'Shadow returns'),
})
