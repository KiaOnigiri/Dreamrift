# Two that stand guard and have hardly a body (1.5.0): one's own shadow and the teller of tales. Run from gen_data.py after guard_strange_data.py.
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

# ---------------------------------------------------------------- the teller of tales: a chair, drawn with its book by guard/shade/client/StorytellerRenderer.java; its models come with its picture, from storyteller_tex.py
w(f'{A}/blockstates/storyteller.json', {'variants': {'': {'model': f'{M}:block/storyteller'}}})
_at = lambda r, t, s: {'rotation': r, 'translation': t, 'scale': [s, s, s]}
w(f'{A}/models/item/storyteller.json', {'parent': f'{M}:block/storyteller_book', 'display': {'gui': _at([22, 30, 0], [0.4, -0.2, 0], 0.64), 'ground': _at([0, 0, 0], [0, 2, 0], 0.30), 'fixed': _at([0, 180, 0], [0, -0.6, 0], 0.60),
    'thirdperson_righthand': _at([70, 45, 0], [0, 2.4, 1.4], 0.36), 'firstperson_righthand': _at([0, 135, 0], [0, 0.6, 0], 0.38), 'firstperson_lefthand': _at([0, 225, 0], [0, 0.6, 0], 0.38)}})
_add_tag('blocks', 'minecraft', 'mineable/axe', [f'{M}:storyteller'])
_add_tag('blocks', M, 'guards', [f'{M}:storyteller'])
# (whether the book goes with it, the stand itself says)
block_self('storyteller')
shaped('storyteller', [' E ', 'SLS', ' P '], {'E': f'{M}:dream_essence', 'S': f'{M}:sonnik_page', 'L': 'minecraft:lectern', 'P': f'{M}:sleep_planks'}, 'storyteller')

_events.NEW.update({
    'block.storyteller.put': ('story_put', 'Ложится книга', 'Book is laid down'),
    'block.storyteller.open': ('story_open', 'Сказочник откашливается', 'Storyteller clears its throat'),
    'block.storyteller.voice': ('story_voice', 'Сказочник рассказывает', 'Storyteller reads aloud'),
    'block.storyteller.page': ('story_page', 'Шуршит страница', 'Page turns'),
    'block.storyteller.shut': ('story_shut', 'Сказочник закрывает книгу', 'Storyteller closes the book'),
    'block.storyteller.broken': ('story_broken', 'Захлопывается книга', 'Book slams shut'),
    'block.storyteller.sit': ('story_sit', 'Садится слушатель', 'Listener sits down'),
    'block.storyteller.gone': ('story_gone', 'Слушатель уходит домой', 'Listener goes home'),
})
